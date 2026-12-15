// Motor de lotes de Vélix Herramientas: comprimir, convertir, redimensionar y quitar metadatos (VLX-TOOLS-002).
import { compressImage, supportsCanvasFormat } from '../lib/imageProcessing';
import { resizeImage, keepAspect, validateTargetSize, type FitMode } from '../lib/resize';
import { readMetadata, stripMetadata, MetadataError, type MetadataReport } from '../lib/metadata';
import { makeOutputName, isSupportedImageType, reductionPercent, type SupportedImageType } from '../lib/files';
import { createZip } from '../lib/zip';
import { bindConditional, downloadLink, errorMessage, fileRow, onFiles, readConfig, releaseLinks, setStatus, size, ui, $ } from './common';

const config = readConfig();
const form = ui.form();
let files: File[] = [];
let controller: AbortController | undefined;

const value = (name: string) => (form.elements.namedItem(name) as HTMLInputElement | HTMLSelectElement | null)?.value ?? '';
const checked = (name: string) => (form.elements.namedItem(name) as HTMLInputElement | null)?.checked ?? false;
const fit = () => (form.querySelector<HTMLInputElement>('input[name="fit"]:checked')?.value ?? 'cover') as FitMode;

/** Formato de salida: el elegido o, con «Mantener», el del archivo original. */
function outputType(file: File): SupportedImageType {
  const chosen = value('format');
  if (chosen && chosen !== 'same' && isSupportedImageType(chosen)) return chosen;
  return isSupportedImageType(file.type) ? file.type : 'image/jpeg';
}
const anyType = (type: string) => files.length ? files.some((f) => outputType(f) === type) : value('format') === type || (value('format') === 'same' && type !== 'image/png');

bindConditional(form, () => ({
  lossy: anyType('image/jpeg') || anyType('image/webp') || (!files.length && value('format') !== 'image/png'),
  jpeg: anyType('image/jpeg'),
  'contain-or-jpeg': fit() === 'contain' || anyType('image/jpeg'),
}));

// ---- Medidas de plataformas (redimensionar)
const preset = form.elements.namedItem('preset') as HTMLSelectElement | null;
const note = $('#preset-note');
const tips: Record<string, string> = {};
if (preset) {
  // Los consejos y fuentes viven en la tabla de la página; aquí basta la medida.
  const applyPreset = () => {
    const option = preset.selectedOptions[0];
    const width = option?.dataset.width;
    const height = option?.dataset.height;
    const widthInput = form.elements.namedItem('width') as HTMLInputElement;
    const heightInput = form.elements.namedItem('height') as HTMLInputElement;
    const keep = form.elements.namedItem('keep') as HTMLInputElement;
    if (width) {
      widthInput.value = width;
      keep.checked = !height;
      heightInput.value = height ?? '';
      heightInput.disabled = !height;
      if (note) note.textContent = height ? `${option!.textContent}. Las medidas y sus fuentes están en la tabla de esta página.` : 'Ancho fijo: el alto se calcula para conservar la proporción de tu imagen.';
    } else {
      heightInput.disabled = keep.checked;
      if (note) note.textContent = tips[''] ?? '';
    }
  };
  preset.addEventListener('change', applyPreset);
  (form.elements.namedItem('keep') as HTMLInputElement).addEventListener('change', (event) => {
    const keep = (event.target as HTMLInputElement).checked;
    (form.elements.namedItem('height') as HTMLInputElement).disabled = keep;
    if (preset.value && (preset.selectedOptions[0]?.dataset.height)) preset.value = '';
  });
  for (const name of ['width', 'height']) (form.elements.namedItem(name) as HTMLInputElement).addEventListener('input', () => { if (preset.value) preset.value = ''; if (note) note.textContent = ''; });
  applyPreset();
}

// ---- Informe de metadatos
function reportList(report: MetadataReport) {
  const box = document.createElement('div');
  box.className = 'meta-report';
  if (report.provenance.c2pa || report.provenance.aiHints.length) {
    const flag = document.createElement('p');
    flag.className = 'meta-flag';
    flag.textContent = [report.provenance.c2pa ? 'Tiene credenciales de contenido (C2PA).' : '', ...report.provenance.aiHints.map((h) => `Indicio de IA: ${h}.`)].filter(Boolean).join(' ') + ' Si la limpias, se pierde esa información de procedencia.';
    box.append(flag);
  }
  if (report.gps) {
    const gps = document.createElement('p');
    gps.className = 'meta-flag';
    gps.textContent = `Incluye la ubicación GPS donde se tomó (${report.gps.latitude.toFixed(4)}, ${report.gps.longitude.toFixed(4)}).`;
    box.append(gps);
  }
  if (!report.entries.length) {
    const none = document.createElement('p');
    none.textContent = 'No encontramos metadatos que eliminar.';
    box.append(none);
    return box;
  }
  const list = document.createElement('dl');
  for (const entry of report.entries) {
    const dt = document.createElement('dt');
    dt.textContent = entry.label + (entry.sensitive ? ' · sensible' : '');
    if (entry.sensitive) dt.className = 'sensitive';
    const dd = document.createElement('dd');
    dd.textContent = entry.value;
    list.append(dt, dd);
  }
  box.append(list);
  return box;
}

async function showFiles() {
  const list = ui.files();
  list.replaceChildren();
  for (const file of files) {
    const row = fileRow(file.name, size(file.size));
    if (config.mode === 'metadata') {
      try { row.append(reportList(readMetadata(new Uint8Array(await file.arrayBuffer())))); }
      catch (error) { const p = document.createElement('p'); p.className = 'meta-flag'; p.textContent = error instanceof MetadataError ? error.message : 'No se pudo leer el archivo.'; row.append(p); }
    }
    list.append(row);
  }
  ui.run().disabled = !files.length;
  form.dispatchEvent(new Event('change'));
}

onFiles((chosen) => {
  files = [...files, ...chosen];
  ui.results().hidden = true;
  setStatus(`${files.length} ${files.length === 1 ? 'imagen elegida' : 'imágenes elegidas'}.`);
  void showFiles();
});

// ---- Procesamiento
async function processOne(file: File, signal: AbortSignal): Promise<{ blob: Blob; name: string; detail: string }> {
  if (config.mode === 'metadata') {
    const clean = stripMetadata(new Uint8Array(await file.arrayBuffer()));
    const blob = new Blob([clean], { type: file.type });
    return { blob, name: file.name.replace(/(\.[^.]+)?$/, '-sin-metadatos$1'), detail: `${size(file.size)} → ${size(blob.size)} · mismos píxeles` };
  }
  const type = outputType(file);
  if (!supportsCanvasFormat(type)) throw new Error('Tu navegador no puede crear imágenes WebP. Elige JPG o PNG.');
  if (config.mode === 'resize') {
    let width = Number(value('width'));
    let height = Number(value('height'));
    if (checked('keep') || !height) {
      const bitmap = await createImageBitmap(file);
      ({ width, height } = keepAspect(bitmap.width, bitmap.height, 'width', width));
      bitmap.close();
    }
    const problem = validateTargetSize(width, height);
    if (problem) throw new Error(problem);
    const out = await resizeImage(file, { width, height, fit: fit(), mimeType: type, background: fit() === 'contain' || type === 'image/jpeg' ? value('background') || undefined : undefined, signal });
    return { blob: out.blob, name: makeOutputName(file.name, type, `${out.width}x${out.height}`), detail: `${out.originalWidth} × ${out.originalHeight} → ${out.width} × ${out.height} px · ${size(out.blob.size)}` };
  }
  const quality = Number(value('quality') || 85) / 100;
  const targetKb = Number(value('target'));
  const maxSide = Number(value('maxSide')) || undefined;
  const out = await compressImage(file, { mimeType: type, quality, targetBytes: config.mode === 'compress' && targetKb > 0 ? Math.round(targetKb * 1024) : undefined, maxDimension: maxSide, background: value('background') || undefined, signal, onProgress: (message) => setStatus(`${file.name}: ${message}`) });
  const change = reductionPercent(file.size, out.blob.size);
  const parts = [`${size(file.size)} → ${size(out.blob.size)}`, change > 0 ? `${Math.round(change)} % menos` : change < 0 ? `${Math.round(-change)} % más` : 'mismo peso'];
  if (out.resized) parts.push(`${out.width} × ${out.height} px`);
  if (out.targetMet === false) parts.push('no se alcanzó el tamaño objetivo: prueba con un lado máximo menor');
  return { blob: out.blob, name: makeOutputName(file.name, type, config.mode === 'convert' ? 'convertida' : 'comprimida'), detail: parts.join(' · ') };
}

ui.run().addEventListener('click', async () => {
  if (!files.length) return;
  controller?.abort();
  controller = new AbortController();
  releaseLinks();
  const run = ui.run();
  run.disabled = true;
  const results = ui.results();
  results.replaceChildren();
  results.hidden = false;
  const list = document.createElement('ul');
  list.className = 'tool-files';
  results.append(list);
  const done: { name: string; data: Blob }[] = [];
  for (const [index, file] of files.entries()) {
    setStatus(`Procesando ${index + 1} de ${files.length}…`);
    try {
      const out = await processOne(file, controller.signal);
      const row = fileRow(out.name, out.detail);
      row.append(downloadLink(out.blob, out.name));
      list.append(row);
      done.push({ name: out.name, data: out.blob });
    } catch (error) {
      const row = fileRow(file.name, errorMessage(error));
      row.dataset.error = 'true';
      list.append(row);
    }
  }
  if (done.length > 1) {
    const zip = await createZip(done);
    const all = downloadLink(zip, 'velix-imagenes.zip', `Descargar todas (ZIP, ${size(zip.size)})`);
    all.classList.add('tool-zip');
    results.prepend(all);
  }
  setStatus(done.length === files.length ? `Listo: ${done.length} ${done.length === 1 ? 'imagen' : 'imágenes'}. Todo se ha procesado en tu dispositivo.` : `Terminado con ${files.length - done.length} error(es).`, done.length === files.length ? 'ok' : 'error');
  run.disabled = false;
  ui.reset().hidden = false;
});

ui.reset().addEventListener('click', () => {
  controller?.abort();
  releaseLinks();
  files = [];
  ui.files().replaceChildren();
  ui.results().replaceChildren();
  ui.results().hidden = true;
  ui.reset().hidden = true;
  ui.run().disabled = true;
  setStatus('');
  form.dispatchEvent(new Event('change'));
});
