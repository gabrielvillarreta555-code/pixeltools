// VLX-TOOLS-002: catálogo, rutas restauradas, guías y anuncios desactivados.
import { describe, it, expect } from 'vitest';
import { tools, platforms, platformSources, toolHub } from '../scripts/editorial/tools.mjs';
import { toolBody, toolHubBody, toolTitle } from '../scripts/editorial/tool-template.mjs';
import { adSlot, ADS_ENABLED } from '../scripts/editorial/ads.mjs';
import { retired, restoredTools } from '../scripts/editorial/themes.mjs';
import { loadArticles, parseArticle } from '../scripts/editorial/content.mjs';
import { onRequest } from '../functions/_middleware';

const ctx = (url: string) => ({ request: new Request(url), next: async () => new Response('normal'), env: { ASSETS: { fetch: async () => new Response('<h1>Retirado</h1>') } } });

describe('catálogo de Vélix Herramientas', () => {
  it('restaura las ocho URL originales salvo /eliminar-fondo, que sigue en 410', () => {
    const paths = [toolHub.path, ...tools.map((t) => t.path)];
    for (const path of restoredTools) expect(paths).toContain(path);
    expect(retired).toEqual(['/eliminar-fondo']);
    expect(paths).not.toContain('/eliminar-fondo');
  });
  it('cada página tiene URL, título y descripción únicos, instrucciones y preguntas frecuentes', () => {
    for (const key of ['path', 'title', 'description', 'h1'] as const) expect(new Set(tools.map((t) => t[key])).size).toBe(tools.length);
    for (const t of tools) {
      expect(toolTitle(t).length, t.path).toBeLessThanOrEqual(60);
      expect(t.description.length, t.path).toBeGreaterThan(110);
      expect(t.how.length).toBeGreaterThanOrEqual(3);
      expect(t.faq.length).toBeGreaterThanOrEqual(1);
      for (const p of t.related) expect(tools.some((x) => x.path === p), `${t.path} → ${p}`).toBe(true);
    }
  });
  it('tiene páginas de conversión y de redes pedidas, cada una con un ajuste distinto', () => {
    for (const p of ['/convertir-png-a-jpg', '/convertir-jpg-a-png', '/convertir-webp-a-jpg', '/convertir-webp-a-png']) expect(tools.some((t) => t.path === p)).toBe(true);
    for (const p of ['youtube', 'tiktok', 'twitch', 'discord', 'instagram', 'facebook']) expect(tools.some((t) => t.path === `/redimensionar-imagen-${p}`)).toBe(true);
    const conversions = tools.filter((t) => t.config.mode === 'convert' && !t.config.choose).map((t) => `${t.config.accept}>${t.config.to}`);
    expect(new Set(conversions).size).toBe(conversions.length);
  });
  it('cada medida de plataforma declara su fuente, que es consulta asistida', () => {
    for (const p of Object.values(platforms)) for (const preset of p.presets) {
      const source = platformSources[preset.source as keyof typeof platformSources];
      expect(source, preset.id).toBeDefined();
      expect(source.url).toMatch(/^https:\/\//);
      expect(source.note).toMatch(/^Consulta asistida/);
    }
  });
  it('las páginas de plataforma muestran la tabla con la fuente de cada medida', () => {
    const html = toolBody(tools.find((t) => t.path === '/redimensionar-imagen-discord')!);
    expect(html).toContain('960 × 540 px');
    expect(html).toContain('Fuente oficial');
    expect(html).toContain('Guías de terceros');
    expect(html).toContain('support.discord.com');
  });
});

describe('rutas y middleware', () => {
  it.each(restoredTools)('ya no devuelve 410 para %s', async (path) => {
    const response = await onRequest(ctx(`https://velixblue.com${path}`));
    expect(response.status).toBe(200);
    expect(await response.text()).toBe('normal');
  });
  it('mantiene retirados el fondo y los motores antiguos', async () => {
    for (const path of ['/eliminar-fondo', '/models/u2netp.onnx', '/ort/runtime.wasm', '/ocr/worker.js']) expect((await onRequest(ctx('https://velixblue.com' + path))).status).toBe(410);
    expect((await onRequest(ctx('https://velixblue.com/motor/ocr/worker.min.js'))).status).toBe(200);
  });
});

describe('guías de herramientas', () => {
  it('viven en /herramientas/{slug}, enlazan a herramientas existentes y solo se publican con verificación documentada', async () => {
    const all = await loadArticles();
    const guides = all.filter((a) => a.section === 'herramientas');
    expect(guides.length).toBeGreaterThanOrEqual(6);
    for (const g of guides) {
      expect(g.path).toMatch(/^\/herramientas\/[a-z0-9-]+$/);
      for (const t of g.tools) expect(g.html, g.id).toContain(`href="${t}"`);
    }
    // Verificación asistida independiente del 15/12/2026 (docs/vlx-tools-002/VERIFICACION-GUIAS.md).
    const production = await loadArticles(undefined, { production: true });
    const live = production.filter((a) => a.section === 'herramientas');
    expect(live.length).toBe(guides.length);
    for (const g of live) expect(g.assistedReview?.status ?? g.humanReview, g.id).toBe('done');
  });
  it('rechaza una guía de herramientas sin herramientas válidas', () => {
    const fm = { id: 'x', slug: 'x', title: 't', description: 'd', answer: 'a', reviewedAt: '2026-12-15', status: 'published', scope: 's', kind: 'guia', publishedAt: '2026-12-15', cover: 'c', coverAlt: 'c', section: 'herramientas', tools: ['/no-existe'], sources: [{ label: 'l', url: 'https://example.org', supports: 's' }], related: ['y'] };
    expect(() => parseArticle(`---\n${JSON.stringify(fm)}\n---\n## Hola\n\ntexto`, 'x', { today: '2026-12-15' })).toThrow(/tools/);
  });
});

describe('anuncios desactivados', () => {
  it('no se muestran ni siquiera vacíos fuera de la vista previa', () => {
    expect(ADS_ENABLED).toBe(false);
    expect(adSlot('herramienta-contenido')).toBe('');
    expect(adSlot('herramienta-contenido', { preview: true })).toContain('Publicidad');
    expect(() => adSlot('herramienta-contenido', { enabled: true })).toThrow(/desactivados/);
    for (const t of tools) expect(toolBody(t)).not.toContain('ad-slot');
    expect(toolHubBody()).not.toContain('ad-slot');
  });
  it('en la vista previa ningún espacio queda dentro del bloque de la herramienta', () => {
    for (const t of tools) {
      const html = toolBody(t, { ads: { preview: true } });
      const app = html.slice(html.indexOf('<section class="tool-app"'), html.indexOf('</section>', html.indexOf('<noscript>')));
      expect(app).not.toContain('ad-slot');
      expect(html.indexOf('ad-slot')).toBeGreaterThan(html.indexOf('Cómo usarla'));
    }
  });
});

describe('figuras de Vélix Herramientas', () => {
  it('cada herramienta tiene su icono propio en SVG, sin imágenes externas', async () => {
    const { iconPaths, toolIcon, heroArt } = await import('../scripts/editorial/tool-icons.mjs');
    const { toolPaths } = await import('../scripts/editorial/tools.mjs');
    expect([...iconPaths].sort()).toEqual([...toolPaths].sort());
    for (const p of toolPaths) {
      const svg = toolIcon(p);
      expect(svg).toMatch(/^<svg class="tool-icon"[^>]*aria-hidden="true"/);
      expect(svg).not.toMatch(/href=|<image|https?:/);
    }
    expect(heroArt).not.toMatch(/href=|<image|https?:\/\/(?!www\.w3)/);
  });
});
