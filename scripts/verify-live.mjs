// Verificación del sitio publicado (velixblue.com). Solo lee; no envía datos.
// Uso: npm run verify:live [-- --base https://velixblue.com] [--json salida.json]
import { writeFileSync } from 'node:fs';
import { restoredTools, retired } from './editorial/themes.mjs';
import { tools } from './editorial/tools.mjs';
const args = process.argv.slice(2);
const opt = (k, d) => { const i = args.indexOf(k); return i >= 0 ? args[i + 1] : d; };
const base = opt('--base', 'https://velixblue.com').replace(/\/$/, '');
const ua = { 'user-agent': 'velix-verify-live/1.0' };
const paths = [...new Set([...restoredTools, ...tools.map((t) => t.path)])];
const sitemapRes = await fetch(base + '/sitemap.xml', { headers: ua });
const sitemap = sitemapRes.ok ? [...(await sitemapRes.text()).matchAll(/<loc>(.*?)<\/loc>/g)].map((m) => m[1]) : [];
const guides = sitemap.filter((u) => u.startsWith(base + '/herramientas/')).map((u) => u.slice(base.length));
const robots = await (await fetch(base + '/robots.txt', { headers: ua })).text();
const rows = [];
for (const path of [...paths, ...guides]) {
  const r = await fetch(base + path, { headers: ua, redirect: 'manual' });
  const html = r.status === 200 ? await r.text() : '';
  const robotsMeta = html.match(/<meta name="robots" content="([^"]*)"/)?.[1] ?? null;
  const canonical = html.match(/<link rel="canonical" href="([^"]*)"/)?.[1] ?? null;
  const row = {
    path, status: r.status, xRobotsTag: r.headers.get('x-robots-tag'), robotsMeta, canonical,
    inSitemap: sitemap.includes(base + path),
    adsenseMeta: (html.match(/google-adsense-account" content="ca-pub-2150093744862116"/g) || []).length,
    adScripts: /adsbygoogle|pagead2\.googlesyndication/.test(html),
    adSlots: /class="ad-slot/.test(html),
  };
  row.ok = row.status === 200 && !row.xRobotsTag && /^index/.test(robotsMeta || '') && canonical === base + path && row.inSitemap && row.adsenseMeta === 1 && !row.adScripts && !row.adSlots;
  rows.push(row);
}
const retiredRows = [];
for (const path of retired) { const r = await fetch(base + path, { headers: ua, redirect: 'manual' }); retiredRows.push({ path, status: r.status, ok: r.status === 410 }); }
const result = { base, checkedAt: new Date().toISOString(), sitemapStatus: sitemapRes.status, sitemapUrls: sitemap.length, robotsAllows: /Allow: \//.test(robots) && !/Disallow: \/\s*$/m.test(robots), pages: rows, retired: retiredRows };
result.ok = result.sitemapStatus === 200 && result.robotsAllows && rows.every((r) => r.ok) && retiredRows.every((r) => r.ok) && guides.length > 0;
if (opt('--json')) writeFileSync(opt('--json'), JSON.stringify(result, null, 2) + '\n');
for (const r of [...rows, ...retiredRows]) console.log(`${r.ok ? 'OK ' : 'MAL'} ${r.status} ${r.path}${r.ok ? '' : ' ' + JSON.stringify(r)}`);
console.log(`Sitemap ${result.sitemapStatus} (${result.sitemapUrls} URL), robots ${result.robotsAllows ? 'permite' : 'NO permite'}, guías en sitemap: ${guides.length}. Resultado: ${result.ok ? 'OK' : 'FALLA'}`);
process.exit(result.ok ? 0 : 1);
