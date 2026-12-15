import assert from 'node:assert/strict';
import { readFile,access,readdir,stat } from 'node:fs/promises';
import { gzipSync } from 'node:zlib';
import { loadArticles,escapeHtml,needsHumanReview } from './editorial/content.mjs';
import { officialMedia as registeredMedia, pendingRights } from './editorial/official-media.mjs';
import { themes,retired,restoredTools } from './editorial/themes.mjs';
import { tools,toolHub } from './editorial/tools.mjs';
const routes=JSON.parse(await readFile('dist/editorial/routes.json','utf8'));
const drafts=process.env.INCLUDE_DRAFTS==='1';const robots=await readFile('dist/robots.txt','utf8'),prod=robots.includes('Allow: /');
const articles=await loadArticles(undefined,{includeDrafts:drafts,production:prod});
const file=p=>'dist'+(p==='/'?'/index.html':p.endsWith('/')?p+'index.html':p+'.html');
const titles=new Set(),descriptions=new Set();
// Rutas: portada, /juegos/, universos con artículos, 4 listados, 4 páginas legales, secciones con contenido y artículos.
const liveHubs=['rendimiento','tecnologia'].filter(h=>articles.some(a=>a.section===h));
// VLX-TOOLS-002: índice de herramientas + una página por herramienta.
const toolRoutes=[toolHub.path,...tools.map(t=>t.path)];
// VX-HOME-001: un universo solo se publica si tiene artículos en este modo (en producción, sin los retenidos).
const liveThemes=Object.keys(themes).filter(id=>articles.some(a=>a.game===id));
assert.equal(routes.length,10+liveThemes.length+liveHubs.length+articles.length+toolRoutes.length);
for(const path of [...toolRoutes,...restoredTools])assert.ok(routes.some(r=>r.path===path),`herramienta sin página: ${path}`);
for(const id of Object.keys(themes))assert.equal(routes.some(r=>r.path===`/juegos/${id}/`),liveThemes.includes(id),`universo ${id}`);
// Los 30 artículos originales (01–30) siguen publicados en cualquier modo.
for(const n of Array.from({length:30},(_,i)=>String(i+1).padStart(2,'0')))assert.ok(articles.some(a=>a.id.startsWith(n+'-')),`artículo original ${n} ausente`);
if(prod){const held=(await loadArticles()).filter(needsHumanReview);for(const a of held){assert.ok(!routes.some(r=>r.path===a.path),`pendiente de revisión humana en producción: ${a.path}`);for(const r of routes)assert.ok(!(await readFile(file(r.path),'utf8')).includes(`href="${a.path}"`),`enlace a artículo retenido en ${r.path}`);}}
if(prod)assert.ok(!drafts&&!articles.some(a=>a.status!=='published'),'borradores en producción');
assert.equal(new Set(articles.map(a=>a.body)).size,articles.length);
// En producción no se sirven las imágenes con permiso de uso pendiente.
const officialMedia = prod ? Object.fromEntries(Object.entries(registeredMedia).filter(([id]) => !pendingRights.includes(id))) : registeredMedia;
const allowedMedia = Object.keys(officialMedia).flatMap(cover => [480,960,1600].map(size => `${cover}-${size}.webp`));
for(const route of routes){
 const html=await readFile(file(route.path),'utf8');
 assert.equal((html.match(/<h1[ >]/g)||[]).length,1,route.path);
 // VEL-ADS-001: una sola metaetiqueta de AdSense en el <head> y ningún script ni bloque publicitario.
 assert.equal((html.match(/<meta name="google-adsense-account" content="ca-pub-2150093744862116">/g)||[]).length,1,`adsense meta ${route.path}`);
 assert.ok(html.indexOf('google-adsense-account')<html.indexOf('</head>'),`adsense meta fuera del head ${route.path}`);
 assert.doesNotMatch(html,/adsbygoogle|pagead2\.googlesyndication|googlesyndication\.com/,`script publicitario ${route.path}`);
 const title=html.match(/<title>(.*?)<\/title>/)?.[1],desc=html.match(/name="description" content="([^"]+)"/)?.[1];
 assert.ok(title&&desc&&!titles.has(title)&&!descriptions.has(desc),route.path);titles.add(title);descriptions.add(desc);
 const canonical=html.match(/rel="canonical" href="([^"]+)"/)?.[1];assert.ok(new URL(canonical));
 if(prod){assert.equal(canonical,'https://velixblue.com'+route.path);assert.ok(!/name="robots" content="noindex/.test(html));}else assert.match(html,/name="robots" content="noindex/);
 for(const[,href]of html.matchAll(/(?:href|src)="(\/[^"#]*)(?:#[^"]*)?"/g)){
  assert.ok(!retired.includes(href),`retired link ${route.path}: ${href}`);
  if(/\.[a-z0-9]+$/.test(href))await access('dist'+href);else assert.ok(routes.some(r=>r.path===href),`broken ${href}`);
 }
 // El fondo sigue retirado (410) y no se enlaza; los motores pesados solo se cargan desde sus módulos.
 assert.ok(!/onnx|u2netp|href="\/eliminar-fondo"/i.test(html),`eliminar fondo ${route.path}`);
 if(!toolRoutes.includes(route.path))assert.doesNotMatch(html,/herramienta-(imagen|recortar|pdf|ocr)-/,`módulo de herramienta fuera de su página ${route.path}`);
 for(const [match,name] of html.matchAll(/\/media\/([a-z0-9-]+\.webp)/g)) assert.ok(allowedMedia.includes(name), `${route.path}: ${match}`);
 const a=articles.find(a=>a.path===route.path);
 if(a){assert.ok(html.includes(escapeHtml(a.answer))&&html.includes(a.html));const ld=JSON.parse(html.match(/<script type="application\/ld\+json">(.*?)<\/script>/s)[1]);assert.ok(['Article','NewsArticle'].includes(ld['@graph'][0]['@type']));assert.equal(ld['@graph'][0].headline,a.title);const expectedImage = '/media/'+a.cover+'-1600.webp';
 if(Object.hasOwn(officialMedia,a.cover)) {
  assert.ok(ld['@graph'][0].image[0].endsWith(expectedImage));
  if(officialMedia[a.cover].owner==='Supercell')assert.match(html,/This material is unofficial and is not endorsed by Supercell/);
  else assert.doesNotMatch(html,/This material is unofficial and is not endorsed by Supercell/);
  if(officialMedia[a.cover].kind==='ia')assert.ok(html.includes('generada con IA'),`${route.path}: falta la identificación de imagen IA`);
 } else {
  assert.equal(ld['@graph'][0].image, undefined);
  assert.doesNotMatch(html, /property="og:image"/);
 }}
}
// SEO-2026-12-15: ads.txt autoriza solo la cuenta de la metaetiqueta; no activa anuncios.
assert.equal(await readFile('dist/ads.txt','utf8'),'google.com, pub-2150093744862116, DIRECT, f08c47fec0942fa0\n','ads.txt');
let sitemapLocs=[];if(prod){const xml=await readFile('dist/sitemap.xml','utf8');sitemapLocs=[...xml.matchAll(/<loc>(.*?)<\/loc>/g)].map(m=>m[1]);assert.deepEqual([...sitemapLocs].sort(),routes.map(r=>'https://velixblue.com'+r.path).sort());assert.ok(!(await readFile('dist/_headers','utf8')).includes('X-Robots-Tag'));}else{await assert.rejects(access('dist/sitemap.xml'));assert.match(await readFile('dist/_headers','utf8'),/X-Robots-Tag: noindex/);}
for(const path of retired)assert.match(await readFile(file(path),'utf8'),/name="robots" content="noindex/);
for(const dir of ['models','ort','ocr'])await assert.rejects(access('dist/'+dir));
const middleware=await readFile('functions/_middleware.ts','utf8');
for(const path of restoredTools){
 const html=await readFile(file(path),'utf8');
 assert.ok(!retired.includes(path)&&!middleware.includes(`'${path}'`),`herramienta restaurada aún retirada: ${path}`);
 if(prod){assert.doesNotMatch(html,/name="robots" content="noindex/,`herramienta restaurada con noindex ${path}`);assert.ok(sitemapLocs.includes('https://velixblue.com'+path),`herramienta restaurada fuera del sitemap ${path}`);}
}
// VX-STR-001: una sección solo existe si tiene artículos; nunca se reabre /herramientas.
const hubRoutes=routes.filter(r=>['/rendimiento/','/tecnologia/'].includes(r.path)).map(r=>r.path);
// VLX-TOOLS-002: cada herramienta tiene su módulo, su formulario, sus instrucciones y datos estructurados.
for(const t of tools){const html=await readFile(file(t.path),'utf8');assert.match(html,new RegExp(`/assets/herramienta-${t.config.engine}-[\\w-]+\\.js`),t.path);assert.match(html,/id="tool-config"/);assert.match(html,/<h2>Cómo usarla<\/h2>/);assert.match(html,/"@type":"WebApplication"/);assert.match(html,/href="\/herramientas"/);assert.match(html,/no se suben a ningún servidor/i);}
const hubHtml=await readFile(file(toolHub.path),'utf8');for(const t of tools)assert.ok(hubHtml.includes(`href="${t.path}"`),`índice sin ${t.path}`);
assert.match(await readFile('dist/index.html','utf8'),/href="\/herramientas"/);
// Anuncios: desactivados. Sin ADS_PREVIEW no hay ni siquiera el marcador vacío.
if(process.env.ADS_PREVIEW!=='1')for(const r of routes)assert.doesNotMatch(await readFile(file(r.path),'utf8'),/class="ad-slot"/,`espacio publicitario visible ${r.path}`);
for(const name of ['worker.min.js','core/tesseract-core-simd-lstm.wasm.js','lang/spa.traineddata.gz','lang/eng.traineddata.gz'])await access('dist/motor/ocr/'+name);
for(const hub of ['rendimiento','tecnologia']){const items=articles.filter(a=>a.section===hub);if(items.length){assert.ok(hubRoutes.includes(`/${hub}/`));const html=await readFile(file(`/${hub}/`),'utf8');for(const a of items)assert.ok(html.includes(`href="${a.path}"`),`${hub}: ${a.path}`);assert.match(await readFile('dist/index.html','utf8'),new RegExp(`href="/${hub}/"`));}else{await assert.rejects(access(file(`/${hub}/`)));assert.doesNotMatch(await readFile('dist/index.html','utf8'),new RegExp(`href="/${hub}/"`));}}
assert.ok(!routes.some(r=>r.path.startsWith('/herramientas/')&&!articles.some(a=>a.path===r.path)),'ruta /herramientas/ sin guía');
const sw=await readFile('dist/sw.js','utf8');assert.ok(sw.includes('registration.unregister()'));assert.ok(!sw.includes('fetch('));
const media=await readdir('dist/media');assert.deepEqual(media.sort(),allowedMedia.sort());
for(const name of media)assert.ok((await stat('dist/media/'+name)).size<400000,`image budget ${name}`);
// Presupuesto JS de las páginas editoriales (sin cambios): entrada index + buscador < 10 KB gzip.
const assetsJs=(await readdir('dist/assets')).filter(n=>n.endsWith('.js'));const gz=async name=>gzipSync(await readFile('dist/assets/'+name)).length;
const staticImports=async name=>{const code=await readFile('dist/assets/'+name,'utf8');const deps=[...code.matchAll(/(?:^|[;}\s])import\s*(?:[\w${}*,\s]+from\s*)?["']\.\/([\w.-]+\.js)["']/g)].map(m=>m[1]);const all=new Set(deps);for(const d of deps)for(const x of await staticImports(d))all.add(x);return [...all];};
let bytes=0;for(const name of assetsJs.filter(n=>/^index-/.test(n)))bytes+=await gz(name);for(const d of new Set((await Promise.all(assetsJs.filter(n=>/^index-/.test(n)).map(staticImports))).flat()))bytes+=await gz(d);
bytes+=gzipSync(await readFile('dist/editorial/search.js')).length;assert.ok(bytes<10000,`presupuesto JS editorial ${bytes}`);
// VLX-TOOLS-002: presupuesto inicial de cada herramienta (entrada + importaciones estáticas) < 20 KB gzip.
// pdf-lib y Tesseract se cargan de forma diferida al pulsar el botón y no cuentan aquí (ver docs/vlx-tools-002).
const toolBytes={};for(const name of assetsJs.filter(n=>/^herramienta-/.test(n))){let total=await gz(name);for(const d of await staticImports(name))total+=await gz(d);toolBytes[name.replace(/-[\w-]{8}\.js$/,'')]=total;assert.ok(total<20000,`presupuesto JS de ${name}: ${total}`);}
console.log(JSON.stringify({mode:prod?'production':'preview',routes:routes.length,articles:articles.length,tools:tools.length,themes:liveThemes.length,responsiveImages:media.length,jsGzipBytes:bytes,toolJsGzipBytes:toolBytes}));
console.log('HTML, SEO, enlaces, retiro, imágenes y presupuesto JS: OK');
