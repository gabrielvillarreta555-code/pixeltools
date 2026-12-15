// Extraer texto (OCR) con Tesseract.js (VLX-TOOLS-002). El motor y el idioma se descargan
// desde /motor/ocr/ en este mismo sitio y solo al pulsar «Extraer texto».
import { recognizeText, type OcrLanguage } from '../lib/ocr';
import { validateImageFile } from '../lib/files';
import { errorMessage, fileRow, onFiles, setStatus, size, ui, $ } from './common';

const form = ui.form();
const output = $('#ocr-output')!;
const text = $<HTMLTextAreaElement>('#ocr-text')!;
let file: File | undefined;
let controller: AbortController | undefined;

onFiles(([chosen]) => {
  if (!chosen) return;
  const problem = validateImageFile(chosen, { maxBytes: 30 * 1024 * 1024 });
  if (problem) { setStatus(problem, 'error'); return; }
  file = chosen;
  ui.files().replaceChildren(fileRow(chosen.name, size(chosen.size)));
  ui.run().disabled = false;
  setStatus('Elige el idioma y pulsa «Extraer texto».');
});

ui.run().addEventListener('click', async () => {
  if (!file) return;
  controller?.abort();
  controller = new AbortController();
  ui.run().disabled = true;
  try {
    const language = (form.elements.namedItem('language') as HTMLSelectElement).value as OcrLanguage;
    const result = await recognizeText(file, language, controller.signal, ({ status, progress }) => setStatus(`${status} ${Math.round(progress * 100)} %`));
    text.value = result;
    output.hidden = false;
    ui.reset().hidden = false;
    setStatus(result ? 'Listo. Revisa el texto: el reconocimiento puede cometer errores.' : 'No se encontró texto legible. Prueba a recortar la zona del texto o con una imagen más nítida.', result ? 'ok' : 'error');
  } catch (error) { setStatus(errorMessage(error), 'error'); }
  ui.run().disabled = false;
});

$('#ocr-copy')!.addEventListener('click', async () => {
  try { await navigator.clipboard.writeText(text.value); setStatus('Texto copiado.', 'ok'); }
  catch { text.select(); setStatus('Selecciona el texto y cópialo con el menú del navegador.'); }
});
$('#ocr-download')!.addEventListener('click', () => {
  const url = URL.createObjectURL(new Blob([text.value], { type: 'text/plain;charset=utf-8' }));
  const link = document.createElement('a');
  link.href = url; link.download = 'texto-extraido.txt'; link.click();
  setTimeout(() => URL.revokeObjectURL(url), 10_000);
});
ui.reset().addEventListener('click', () => { controller?.abort(); file = undefined; text.value = ''; output.hidden = true; ui.files().replaceChildren(); ui.reset().hidden = true; ui.run().disabled = true; setStatus(''); });
