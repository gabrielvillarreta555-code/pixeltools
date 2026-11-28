// VX-DESIGN-003 · Extrae de cada portada registrada tres colores intensos para la barra y los acentos.
// Uso: npm run palettes (requiere public/media). Resultado versionado en scripts/editorial/palettes.json,
// para que el build no dependa de un navegador. Volver a ejecutarlo al añadir o cambiar una imagen.
import { readFile, writeFile } from 'node:fs/promises';
import { chromium } from 'playwright';
import { officialMedia } from './official-media.mjs';

const browser = await chromium.launch();
const page = await browser.newPage();
const result = {};
try {
  for (const id of Object.keys(officialMedia).sort()) {
    const data = (await readFile(new URL(`../../public/media/${id}-480.webp`, import.meta.url))).toString('base64');
    result[id] = await page.evaluate(async src => {
      const img = new Image(); img.src = src; await img.decode();
      const canvas = new OffscreenCanvas(160, 90); const ctx = canvas.getContext('2d');
      ctx.drawImage(img, 0, 0, 160, 90);
      const px = ctx.getImageData(0, 0, 160, 90).data;
      // Histograma de tonos ponderado por saturación y luminosidad útil: ignora grises, negros y blancos.
      const bins = Array.from({ length: 36 }, () => ({ w: 0, x: 0, y: 0 }));
      for (let i = 0; i < px.length; i += 4) {
        const r = px[i] / 255, g = px[i + 1] / 255, b = px[i + 2] / 255;
        const max = Math.max(r, g, b), min = Math.min(r, g, b), l = (max + min) / 2, d = max - min;
        if (d < 0.12 || l < 0.12 || l > 0.92) continue;
        const s = d / (1 - Math.abs(2 * l - 1));
        let h = max === r ? ((g - b) / d) % 6 : max === g ? (b - r) / d + 2 : (r - g) / d + 4;
        h = (h * 60 + 360) % 360;
        const w = s * s * (1 - Math.abs(l - 0.5));
        const bin = bins[Math.floor(h / 10)];
        bin.w += w; bin.x += Math.cos(h * Math.PI / 180) * w; bin.y += Math.sin(h * Math.PI / 180) * w;
      }
      // Suaviza el histograma (ventanas de 30°) y elige hasta tres tonos separados al menos 40°.
      const scored = bins.map((_, i) => {
        const group = [-1, 0, 1].map(k => bins[(i + k + 36) % 36]);
        const w = group.reduce((t, b) => t + b.w, 0), x = group.reduce((t, b) => t + b.x, 0), y = group.reduce((t, b) => t + b.y, 0);
        return { w, h: (Math.atan2(y, x) * 180 / Math.PI + 360) % 360 };
      }).sort((a, b) => b.w - a.w);
      const total = scored.reduce((t, b) => t + b.w, 0) || 1;
      const picked = [];
      for (const c of scored) {
        if (picked.length === 3 || c.w / total < 0.02) break;
        if (picked.every(p => Math.min(Math.abs(p.h - c.h), 360 - Math.abs(p.h - c.h)) >= 40)) picked.push(c);
      }
      // Si la imagen tiene un solo tono dominante, se completa con tonos análogos (±35°) del mismo.
      const base = picked[0]?.h ?? 0;
      for (const step of [35, -35]) if (picked.length < 3) picked.push({ h: (base + step + 360) % 360 });
      // Colores puros: saturación al 100 % y luminosidad media, nunca pastel.
      const hex = h => {
        const f = n => { const k = (n + h / 30) % 12, a = 1 * Math.min(0.55, 0.45); return Math.round(255 * (0.55 - a * Math.max(-1, Math.min(k - 3, 9 - k, 1)))); };
        return '#' + [f(0), f(8), f(4)].map(v => v.toString(16).padStart(2, '0')).join('');
      };
      // Orden: recorre el círculo cromático empezando tras el hueco mayor, para transiciones suaves.
      const hues = picked.map(p => p.h).sort((a, b) => a - b);
      if (hues.length > 1) {
        let gap = -1, at = 0;
        hues.forEach((h, i) => { const next = i === hues.length - 1 ? hues[0] + 360 : hues[i + 1]; if (next - h > gap) { gap = next - h; at = (i + 1) % hues.length; } });
        hues.push(...hues.splice(0, at));
      }
      return hues.map(hex);
    }, `data:image/webp;base64,${data}`);
  }
} finally { await browser.close(); }
await writeFile(new URL('./palettes.json', import.meta.url), JSON.stringify(result, null, 1) + '\n');
console.log(result);
