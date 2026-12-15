// Consulta @mdn/browser-compat-data para las API que usan las herramientas
// y escribe la versión mínima por navegador. No ejecuta navegadores.
import { createRequire } from 'node:module';
import { writeFileSync } from 'node:fs';
const require = createRequire(import.meta.url);
let bcd;
try { bcd = require('@mdn/browser-compat-data'); }
catch { console.error('Falta @mdn/browser-compat-data (npm i --no-save @mdn/browser-compat-data)'); process.exit(2); }

const features = [
  ['createImageBitmap imageOrientation', 'api.createImageBitmap.options_imageOrientation_parameter', 'Con alternativa <img>'],
  ['createImageBitmap resizeWidth', 'api.createImageBitmap.options_resizeWidth_parameter', 'Imagen a PDF (backgroundInput), con alternativa'],
  ['createImageBitmap', 'api.createImageBitmap', 'Con alternativa <img>'],
  ['canvas.toBlob', 'api.HTMLCanvasElement.toBlob'],
  ['imageSmoothingQuality', 'api.CanvasRenderingContext2D.imageSmoothingQuality', 'Opcional: si falta, se usa el suavizado por defecto'],
  ['Blob.arrayBuffer', 'api.Blob.arrayBuffer'],
  ['URL.createObjectURL', 'api.URL.createObjectURL_static'],
  ['TextDecoder', 'api.TextDecoder'],
  ['TextDecoder fatal', 'api.TextDecoder.fatal'],
  ['AbortController', 'api.AbortController'],
  ['Element.setPointerCapture', 'api.Element.setPointerCapture'],
  ['Pointer events', 'api.PointerEvent'],
  ['Element.replaceChildren', 'api.Element.replaceChildren'],
  ['Element.prepend', 'api.Element.prepend'],
  ['Element.closest', 'api.Element.closest'],
  ['HTMLSelectElement.selectedOptions', 'api.HTMLSelectElement.selectedOptions'],
  ['HTMLElement.dataset', 'api.HTMLElement.dataset'],
  ['Clipboard.writeText', 'api.Clipboard.writeText', 'Con alternativa: selección manual del texto'],
  ['Web Workers (OCR)', 'api.Worker'],
  ['WebAssembly (OCR)', 'webassembly.api.Module', 'tesseract.js elige núcleo con o sin SIMD'],
  ['import() dinámico', 'javascript.operators.import'],
  ['Módulos ES (<script type=module>)', 'html.elements.script.type.module'],
  ['CSS color-scheme', 'css.properties.color-scheme'],
  ['CSS accent-color', 'css.properties.accent-color', 'Cosmético'],
];
const browsers = ['chrome', 'chrome_android', 'edge', 'firefox', 'firefox_android', 'safari', 'safari_ios', 'samsunginternet_android'];

const get = (path) => path.split('.').reduce((o, k) => o?.[k], bcd)?.__compat;
const first = (s) => {
  const list = Array.isArray(s) ? s : [s];
  const ok = list.find((x) => x && !x.flags && !x.prefix && !x.alternative_name && !x.partial_implementation) || list.find((x) => x && !x.flags);
  if (!ok || ok.version_added === false || ok.version_added == null) return '✗';
  return String(ok.version_added) + (ok.partial_implementation ? ' (parcial)' : '');
};
const rows = []; const missing = [];
for (const [name, path, note = ''] of features) {
  const c = get(path);
  if (!c) { missing.push(path); continue; }
  rows.push({ name, path, note, v: browsers.map((b) => first(c.support[b])) });
}
const head = `| API | ${browsers.join(' | ')} | Nota |\n|---|${browsers.map(() => '---').join('|')}|---|`;
const table = rows.map((r) => `| ${r.name} | ${r.v.join(' | ')} | ${r.note} |`).join('\n');
const out = `${head}\n${table}\n\nDatos: @mdn/browser-compat-data ${bcd.__meta.version} (${bcd.__meta.timestamp}).${missing.length ? `\nRutas no encontradas: ${missing.join(', ')}` : ''}\n`;
if (process.argv[2]) writeFileSync(process.argv[2], out);
console.log(out);
