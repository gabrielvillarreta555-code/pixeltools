// VLX-TOOLS-002: motor OCR servido desde el mismo origen en /motor/ocr/ (la ruta /ocr sigue retirada con 410).
// Se copia a dist después de Vite para no versionar binarios en public/.
import { copyFile, mkdir, rm } from 'node:fs/promises';
const root = new URL('../', import.meta.url), dist = new URL('dist/motor/ocr/', root);
await rm(dist, { recursive: true, force: true });
await mkdir(new URL('core/', dist), { recursive: true });
await mkdir(new URL('lang/', dist), { recursive: true });
await copyFile(new URL('node_modules/tesseract.js/dist/worker.min.js', root), new URL('worker.min.js', dist));
for (const name of ['tesseract-core-lstm.wasm.js', 'tesseract-core-simd-lstm.wasm.js', 'tesseract-core-relaxedsimd-lstm.wasm.js']) await copyFile(new URL(`node_modules/tesseract.js-core/${name}`, root), new URL(`core/${name}`, dist));
for (const code of ['spa', 'eng']) await copyFile(new URL(`node_modules/@tesseract.js-data/${code}/4.0.0_best_int/${code}.traineddata.gz`, root), new URL(`lang/${code}.traineddata.gz`, dist));
console.log('OCR: motor y modelos de español e inglés copiados a dist/motor/ocr/.');
