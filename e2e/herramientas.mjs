// VLX-TOOLS-002: prueba en navegador real de Vélix Herramientas (Chromium por defecto; E2E_BROWSER=firefox).
// Requiere el sitio servido con Pages Functions: npx wrangler@4.156.0 pages dev dist --port 4333
import assert from 'node:assert/strict';
import { mkdir, readFile, writeFile } from 'node:fs/promises';
import { chromium, firefox } from 'playwright';
import { tools, toolHub } from '../scripts/editorial/tools.mjs';
import { retired, restoredTools } from '../scripts/editorial/themes.mjs';

const base = process.env.E2E_BASE_URL || 'http://localhost:4333';
const out = process.env.E2E_CAPTURE_DIR || 'docs/vlx-tools-002';
const fixture = name => new URL(`./fixtures/${name}`, import.meta.url).pathname;
const engine = process.env.E2E_BROWSER === 'firefox' ? firefox : chromium;
const browser = await engine.launch(process.env.E2E_PROXY ? { proxy: { server: process.env.E2E_PROXY } } : {});
const origin = new URL(base).origin;
const results = {};
await mkdir(`${out}/capturas`, { recursive: true });

// Lee un resultado descargado y devuelve sus bytes.
async function download(page, locator) {
  const [file] = await Promise.all([page.waitForEvent('download'), locator.click()]);
  return { name: file.suggestedFilename(), bytes: await readFile(await file.path()) };
}
// Dimensiones de la imagen de un enlace de descarga, medidas en el propio navegador.
const linkSize = (page, locator) => locator.evaluate(async a => { const bitmap = await createImageBitmap(await (await fetch(a.href)).blob()); return [bitmap.width, bitmap.height]; });
const has = (bytes, text) => bytes.includes(Buffer.from(text, 'latin1')) || bytes.includes(Buffer.from(text, 'utf8'));

try {
  const context = await browser.newContext({ viewport: { width: 1280, height: 900 }, acceptDownloads: true });
  const page = await context.newPage();
  // El beacon se bloquea: el entorno de prueba no alcanza static.cloudflareinsights.com y aquí solo se prueba el código de Vélix.
  if (process.env.E2E_ALLOW_CF_ANALYTICS === '1') await page.route('https://static.cloudflareinsights.com/**', r => r.abort());
  const errors = [], external = [], uploads = [], analytics = [];
  page.on('pageerror', e => errors.push(e.message));
  page.on('console', m => { if (m.type() === 'error' && !(process.env.E2E_ALLOW_CF_ANALYTICS === '1' && (m.text().includes('static.cloudflareinsights.com') || (m.location().url || '').includes('static.cloudflareinsights.com')))) errors.push(m.text()); });
  // Privacidad: ninguna petición sale del sitio y ninguna envía datos (POST/PUT).
  // E2E_ALLOW_CF_ANALYTICS=1 (solo al probar velixblue.com): Cloudflare inyecta su beacon de Web Analytics.
  // Se permite y se registra aparte; su envío debe ser pequeño y no contener los archivos de prueba.
  const allowCf = process.env.E2E_ALLOW_CF_ANALYTICS === '1';
  const isCf = (u, m) => allowCf && (u.startsWith('https://static.cloudflareinsights.com/beacon.min.js') || (m === 'POST' && u === origin + '/cdn-cgi/rum'));
  page.on('request', r => {
    const u = r.url(), m = r.method();
    if (isCf(u, m)) { const body = r.postDataBuffer(); analytics.push({ method: m, url: u.replace(/\?.*$/, ''), bytes: body ? body.length : 0, keys: body ? Object.keys(JSON.parse(body.toString() || '{}')).sort() : [] }); return; }
    if (!u.startsWith(origin) && !u.startsWith('blob:') && !u.startsWith('data:')) external.push(u);
    if (!['GET', 'HEAD'].includes(m)) uploads.push(`${m} ${u}`);
  });

  // 1. Quitar metadatos: detecta GPS y autor y descarga una copia limpia.
  await page.goto(base + '/quitar-metadatos');
  await page.setInputFiles('#tool-input', fixture('foto-gps.jpg'));
  await page.locator('.meta-report').waitFor();
  const report = await page.locator('.meta-report').innerText();
  assert.match(report, /ubicación GPS/i); assert.match(report, /Ana Pérez/);
  await page.locator('#tool-run').click();
  const clean = await download(page, page.locator('#tool-results .tool-download').first());
  assert.equal(clean.bytes[0], 0xff); assert.ok(!has(clean.bytes, 'Ana P') && !has(clean.bytes, 'iPhone 13'), 'metadatos sin eliminar');
  results.metadatos = { original: (await readFile(fixture('foto-gps.jpg'))).length, limpio: clean.bytes.length };

  // 2. Comprimir hasta 100 KB.
  await page.goto(base + '/comprimir-imagen');
  await page.setInputFiles('#tool-input', fixture('foto-gps.jpg'));
  await page.fill('input[name="target"]', '100');
  await page.locator('#tool-run').click();
  const small = await download(page, page.locator('#tool-results .tool-download').first());
  assert.ok(small.bytes.length <= 100 * 1024, `comprimida: ${small.bytes.length}`);
  results.comprimir = { objetivoKB: 100, resultado: small.bytes.length };

  // 3. Conversiones con su formato de salida y varias a la vez con ZIP.
  for (const [path, input, signature, ext] of [['/convertir-png-a-jpg', 'logo.png', [0xff, 0xd8], 'jpg'], ['/convertir-webp-a-png', 'logo.webp', [0x89, 0x50], 'png'], ['/convertir-webp-a-jpg', 'logo.webp', [0xff, 0xd8], 'jpg'], ['/convertir-jpg-a-png', 'foto-gps.jpg', [0x89, 0x50], 'png']]) {
    await page.goto(base + path);
    await page.setInputFiles('#tool-input', fixture(input));
    await page.locator('#tool-run').click();
    const converted = await download(page, page.locator('#tool-results .tool-download').first());
    assert.deepEqual([...converted.bytes.subarray(0, 2)], signature, path); assert.ok(converted.name.endsWith('.' + ext), converted.name);
  }
  await page.goto(base + '/convertir-imagen');
  await page.setInputFiles('#tool-input', [fixture('logo.png'), fixture('foto-gps.jpg')]);
  await page.selectOption('select[name="format"]', 'image/webp');
  await page.locator('#tool-run').click();
  const zip = await download(page, page.locator('#tool-results .tool-zip'));
  assert.equal(zip.bytes.subarray(0, 2).toString(), 'PK');

  // 4. Redimensionar para YouTube (1280 × 720) y un panel de Twitch (320 px de ancho, proporción conservada).
  await page.goto(base + '/redimensionar-imagen-youtube');
  await page.setInputFiles('#tool-input', fixture('foto-gps.jpg'));
  await page.locator('#tool-run').click();
  assert.deepEqual(await linkSize(page, page.locator('#tool-results .tool-download').first()), [1280, 720]);
  await page.goto(base + '/redimensionar-imagen-twitch');
  await page.selectOption('select[name="preset"]', 'tw-panel');
  await page.setInputFiles('#tool-input', fixture('foto-gps.jpg'));
  await page.locator('#tool-run').click();
  assert.deepEqual(await linkSize(page, page.locator('#tool-results .tool-download').first()), [320, 240]);

  // 5. Recortar en 1:1 tras girar.
  await page.goto(base + '/recortar-imagen');
  await page.setInputFiles('#tool-input', fixture('foto-gps.jpg'));
  await page.locator('#crop-stage').waitFor();
  await page.selectOption('select[name="aspect"]', '1:1');
  await page.getByRole('button', { name: 'Girar a la derecha' }).click();
  await page.locator('#tool-run').click();
  assert.deepEqual(await linkSize(page, page.locator('#tool-results .tool-download').first()), [900, 900]);

  // 6. Imágenes a PDF.
  await page.goto(base + '/imagenes-a-pdf');
  await page.setInputFiles('#tool-input', [fixture('foto-gps.jpg'), fixture('logo.png')]);
  await page.getByRole('button', { name: 'Bajar: foto-gps.jpg' }).click();
  await page.locator('#tool-run').click();
  const pdf = await download(page, page.locator('#tool-results .tool-download').first());
  assert.equal(pdf.bytes.subarray(0, 5).toString(), '%PDF-');
  results.pdf = { bytes: pdf.bytes.length };

  // 7. Extraer texto (descarga el motor desde /motor/ocr/ del mismo sitio).
  await page.goto(base + '/extraer-texto');
  await page.setInputFiles('#tool-input', fixture('texto.png'));
  await page.locator('#tool-run').click();
  await page.locator('#ocr-output').waitFor({ timeout: 120_000 });
  const text = await page.locator('#ocr-text').inputValue();
  assert.match(text, /Hola/i); results.ocr = text;

  assert.deepEqual(external, [], 'peticiones a otros orígenes'); assert.deepEqual(uploads, [], 'envíos de datos');
  for (const a of analytics) assert.ok(a.bytes < 20000, `beacon de analítica demasiado grande: ${a.bytes}`);
  if (analytics.length) results.cloudflareAnalytics = { requests: analytics.length, posts: analytics.filter(a => a.method === 'POST').length, maxPostBytes: Math.max(0, ...analytics.map(a => a.bytes)), keys: [...new Set(analytics.flatMap(a => a.keys))].sort() };
  assert.deepEqual(errors, []);
  await context.close();

  // Capturas y desbordamiento en móvil y escritorio.
  const shots = await browser.newContext();
  const view = await shots.newPage();
  for (const width of [390, 1440]) {
    await view.setViewportSize({ width, height: 900 });
    for (const path of [toolHub.path, ...tools.map(t => t.path)]) {
      const response = await view.goto(base + path);
      assert.equal(response.status(), 200, path);
      assert.equal(await view.locator('h1').count(), 1, path);
      await view.evaluate(() => document.fonts.ready);
      assert.ok(await view.evaluate(() => document.documentElement.scrollWidth <= innerWidth + 1), `overflow ${path} ${width}`);
      if (engine === chromium && (width === 390 || ['/herramientas', '/quitar-metadatos', '/redimensionar-imagen-twitch', '/recortar-imagen'].includes(path))) await view.screenshot({ path: `${out}/capturas/${path.slice(1)}-${width}.jpg`, fullPage: true, type: 'jpeg', quality: 72 });
    }
  }
  await shots.close();

  // Rutas: las herramientas restauradas responden 200; el fondo sigue en 410.
  const status = await browser.newContext();
  for (const path of restoredTools) assert.equal((await status.request.get(base + path)).status(), 200, path);
  for (const path of retired) assert.equal((await status.request.get(base + path)).status(), 410, path);
  await status.close();
  console.log(`${engine === chromium ? 'Chromium' : 'Firefox'}: 8 motores probados con archivos reales, ${tools.length + 1} páginas en 2 anchos, sin peticiones externas ni envíos de datos: OK.`);
  console.log(JSON.stringify(results));
  if (engine === chromium) await writeFile(`${out}/e2e-resultados.json`, JSON.stringify({ entorno: 'Playwright con Chromium, wrangler pages dev local; no son métricas de campo', ...results }, null, 2) + '\n');
} finally { await browser.close(); }
