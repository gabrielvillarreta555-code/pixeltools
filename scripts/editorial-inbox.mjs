// BLS-ED-002 · Bandeja editorial: artículos que ChatGPT deposita en editorial/pendientes/<AAAA-MM-DD>/.
//
//   npm run editorial:check               valida todos los lotes pendientes (no publica nada)
//   npm run editorial:check -- 2026-12-02 valida un lote concreto
//   npm run editorial:import -- 2026-12-02
//       vuelve a validar, copia los artículos a content/juegos/<id>.md, retira el lote de
//       pendientes y lo anota en editorial/integrados.json para evitar duplicados.
//
// La validación usa el mismo parseArticle que el build: lo que pasa aquí compila.
import { readdir, readFile, writeFile, rm, access } from 'node:fs/promises';
import { parseArticle } from './editorial/content.mjs';
import { themes } from './editorial/themes.mjs';

const root = new URL('../', import.meta.url);
const inbox = new URL('editorial/pendientes/', root);
const content = new URL('content/juegos/', root);
const registryUrl = new URL('editorial/integrados.json', root);
const [command = 'check', only] = process.argv.slice(2);
if (!['check', 'import'].includes(command)) throw new Error('Uso: editorial-inbox.mjs check|import [AAAA-MM-DD]');
if (command === 'import' && !only) throw new Error('import requiere el lote: npm run editorial:import -- AAAA-MM-DD');

const isBatch = name => /^\d{4}-\d{2}-\d{2}(?:-[a-z0-9]+)?$/.test(name);
const batches = (await readdir(inbox, { withFileTypes: true })).filter(d => d.isDirectory() && isBatch(d.name)).map(d => d.name).sort();
const selected = only ? batches.filter(b => b === only) : batches;
if (only && !selected.length) throw new Error(`No existe el lote editorial/pendientes/${only}/`);

const registry = JSON.parse(await readFile(registryUrl, 'utf8'));
const integratedIds = new Set(registry.lotes.flatMap(l => l.ids));
const published = await Promise.all((await readdir(content)).filter(n => n.endsWith('.md')).sort()
  .map(async n => parseArticle(await readFile(new URL(n, content), 'utf8'), n)));

const errors = [];
const incoming = [];
for (const batch of selected) {
  const dir = new URL(`${batch}/`, inbox);
  const files = (await readdir(dir)).filter(n => n.endsWith('.md')).sort();
  if (!files.length) errors.push(`${batch}: lote sin artículos .md`);
  for (const file of files) {
    const where = `${batch}/${file}`;
    try {
      const article = parseArticle(await readFile(new URL(file, dir), 'utf8'), where);
      if (file !== `${article.id}.md`) errors.push(`${where}: el archivo debe llamarse ${article.id}.md`);
      if (!article.game && !article.section) errors.push(`${where}: requiere game o section`);
      incoming.push({ ...article, batch, file });
    } catch (error) {
      errors.push(error.message);
    }
  }
}

// Duplicados: contra lo publicado, contra los lotes ya integrados y dentro de la propia bandeja.
for (const key of ['id', 'path', 'title', 'description']) {
  const seen = new Map(published.map(a => [a[key], `content/juegos/${a.id}.md`]));
  for (const a of incoming) {
    if (seen.has(a[key])) errors.push(`${a.batch}/${a.file}: ${key} duplicado con ${seen.get(a[key])}`);
    else seen.set(a[key], `${a.batch}/${a.file}`);
  }
}
for (const a of incoming) if (integratedIds.has(a.id)) errors.push(`${a.batch}/${a.file}: el id ${a.id} ya figura en editorial/integrados.json`);

// Relacionados: deben existir ya publicados o llegar en la misma bandeja.
const knownIds = new Set([...published.map(a => a.id), ...incoming.map(a => a.id)]);
for (const a of incoming) for (const id of a.related) if (!knownIds.has(id)) errors.push(`${a.batch}/${a.file}: relacionado inexistente ${id}`);

for (const a of incoming) console.log(`${errors.some(e => e.startsWith(`${a.batch}/${a.file}`)) ? '✗' : '✓'} ${a.batch}/${a.file} → ${a.path} (${themes[a.game]?.name ?? a.section}, ${a.status})`);
if (errors.length) {
  console.error(`\n${errors.length} problema(s):\n- ${errors.join('\n- ')}`);
  process.exit(1);
}
if (!incoming.length) {
  console.log('Bandeja vacía: no hay lotes pendientes.');
  process.exit(0);
}
console.log(`\n${incoming.length} artículo(s) válidos en ${selected.length} lote(s).`);

if (command === 'import') {
  for (const a of incoming) {
    const target = new URL(`${a.id}.md`, content);
    if (await access(target).then(() => true, () => false)) throw new Error(`Ya existe content/juegos/${a.id}.md`);
    await writeFile(target, await readFile(new URL(`${a.batch}/${a.file}`, inbox)));
  }
  registry.lotes.push({ lote: only, integrado: new Date().toISOString().slice(0, 10), ids: incoming.map(a => a.id) });
  await writeFile(registryUrl, JSON.stringify(registry, null, 2) + '\n');
  await rm(new URL(`${only}/`, inbox), { recursive: true });
  console.log(`Lote ${only} integrado en content/juegos/ y registrado. Siguiente paso: npm test, npm run build y npm run test:seo.`);
}
