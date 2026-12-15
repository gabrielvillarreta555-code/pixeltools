// Recorte interactivo con giro y volteo (VLX-TOOLS-002). La vista previa se dibuja reducida;
// el recorte final se aplica sobre la imagen original con cropImage.
import { ASPECT_PRESETS, centeredRect, cropImage, moveRect, resizeRect, rotatedSize, type Handle, type Rect, type Transform } from '../lib/crop';
import { decodeImage } from '../lib/imageProcessing';
import { isSupportedImageType, makeOutputName, type SupportedImageType } from '../lib/files';
import { bindConditional, downloadLink, errorMessage, fileRow, onFiles, releaseLinks, setStatus, size, ui, $ } from './common';

const form = ui.form();
const stage = $('#crop-stage')!;
const canvas = $<HTMLCanvasElement>('#crop-canvas')!;
const box = $('#crop-box')!;
const sizeNote = $('#crop-size')!;
let file: File | undefined;
let source: { bitmap: HTMLCanvasElement; width: number; height: number } | undefined;
let transform: Transform = { quarterTurns: 0, flipHorizontal: false };
let rect: Rect = { x: 0, y: 0, width: 1, height: 1 };
let scale = 1; // píxeles de pantalla por píxel de imagen

bindConditional(form, () => ({}));
const ratio = () => ASPECT_PRESETS.find((p) => p.id === (form.elements.namedItem('aspect') as HTMLSelectElement).value)?.ratio ?? null;
const turned = () => rotatedSize(source!.width, source!.height, transform.quarterTurns);

function drawPreview() {
  if (!source) return;
  const { width, height } = turned();
  const max = Math.min(stage.clientWidth || 800, 1200);
  scale = Math.min(1, max / width, 640 / height);
  canvas.width = Math.round(width * scale);
  canvas.height = Math.round(height * scale);
  const ctx = canvas.getContext('2d')!;
  ctx.save();
  ctx.translate(canvas.width / 2, canvas.height / 2);
  ctx.rotate((transform.quarterTurns * Math.PI) / 2);
  if (transform.flipHorizontal) ctx.scale(transform.quarterTurns % 2 === 0 ? -1 : 1, transform.quarterTurns % 2 === 0 ? 1 : -1);
  ctx.drawImage(source.bitmap, (-source.width * scale) / 2, (-source.height * scale) / 2, source.width * scale, source.height * scale);
  ctx.restore();
  placeBox();
}

function placeBox() {
  box.style.left = `${rect.x * scale}px`;
  box.style.top = `${rect.y * scale}px`;
  box.style.width = `${rect.width * scale}px`;
  box.style.height = `${rect.height * scale}px`;
  sizeNote.textContent = `Recorte: ${Math.round(rect.width)} × ${Math.round(rect.height)} px`;
}

function resetRect() { const { width, height } = turned(); rect = centeredRect(width, height, ratio()); drawPreview(); }

onFiles(async ([chosen]) => {
  if (!chosen) return;
  releaseLinks();
  ui.results().hidden = true;
  setStatus('Abriendo la imagen…');
  try {
    const decoded = await decodeImage(chosen);
    // Copia reducida para la vista previa (lienzo, compatible con todos los navegadores); la original se vuelve a leer al exportar.
    const factor = Math.min(1, 2000 / Math.max(decoded.width, decoded.height));
    const preview = document.createElement('canvas');
    preview.width = Math.max(1, Math.round(decoded.width * factor));
    preview.height = Math.max(1, Math.round(decoded.height * factor));
    preview.getContext('2d')!.drawImage(decoded.source, 0, 0, preview.width, preview.height);
    source = { bitmap: preview, width: decoded.width, height: decoded.height };
    decoded.release();
    file = chosen;
    transform = { quarterTurns: 0, flipHorizontal: false };
    stage.hidden = false;
    ui.files().replaceChildren(fileRow(chosen.name, `${source.width} × ${source.height} px · ${size(chosen.size)}`));
    ui.run().disabled = false;
    setStatus('Mueve el marco o ajusta sus esquinas.');
    resetRect();
  } catch (error) { setStatus(errorMessage(error), 'error'); }
});

form.addEventListener('change', (event) => { if ((event.target as HTMLElement).getAttribute('name') === 'aspect' && source) resetRect(); });
form.addEventListener('click', (event) => {
  const button = (event.target as HTMLElement).closest('button');
  if (!button || !source) return;
  if (button.dataset.turn) transform = { ...transform, quarterTurns: (transform.quarterTurns + Number(button.dataset.turn) + 4) % 4 };
  if (button.hasAttribute('data-flip')) { transform = { ...transform, flipHorizontal: !transform.flipHorizontal }; button.setAttribute('aria-pressed', String(transform.flipHorizontal)); }
  resetRect();
});

// Arrastre con puntero: el marco se mueve; las esquinas lo redimensionan manteniendo la proporción elegida.
let drag: { handle: Handle | null; x: number; y: number; start: Rect } | undefined;
box.addEventListener('pointerdown', (event) => {
  if (!source) return;
  box.setPointerCapture(event.pointerId);
  drag = { handle: ((event.target as HTMLElement).dataset.handle as Handle) ?? null, x: event.clientX, y: event.clientY, start: rect };
  event.preventDefault();
});
box.addEventListener('pointermove', (event) => {
  if (!drag || !source) return;
  const dx = (event.clientX - drag.x) / scale;
  const dy = (event.clientY - drag.y) / scale;
  const { width, height } = turned();
  rect = drag.handle ? resizeRect(drag.start, drag.handle, dx, dy, ratio(), width, height) : moveRect(drag.start, dx, dy, width, height);
  placeBox();
});
box.addEventListener('pointerup', () => { drag = undefined; });
box.addEventListener('keydown', (event) => {
  if (!source) return;
  const step = event.shiftKey ? 1 : 10;
  const moves: Record<string, [number, number]> = { ArrowLeft: [-step, 0], ArrowRight: [step, 0], ArrowUp: [0, -step], ArrowDown: [0, step] };
  const move = moves[event.key];
  if (!move) return;
  event.preventDefault();
  const { width, height } = turned();
  rect = moveRect(rect, move[0], move[1], width, height);
  placeBox();
});
window.addEventListener('resize', () => drawPreview());

ui.run().addEventListener('click', async () => {
  if (!file || !source) return;
  const chosen = (form.elements.namedItem('format') as HTMLSelectElement).value;
  const type: SupportedImageType = chosen !== 'same' && isSupportedImageType(chosen) ? chosen : isSupportedImageType(file.type) ? file.type : 'image/jpeg';
  ui.run().disabled = true;
  setStatus('Recortando…');
  try {
    releaseLinks();
    const out = await cropImage(file, rect, transform, type);
    const name = makeOutputName(file.name, type, 'recortada');
    const results = ui.results();
    const row = fileRow(name, `${out.width} × ${out.height} px · ${size(out.blob.size)}`);
    row.append(downloadLink(out.blob, name));
    const list = document.createElement('ul');
    list.className = 'tool-files';
    list.append(row);
    results.replaceChildren(list);
    results.hidden = false;
    ui.reset().hidden = false;
    setStatus('Listo. La imagen se ha recortado en tu dispositivo.', 'ok');
  } catch (error) { setStatus(errorMessage(error), 'error'); }
  ui.run().disabled = false;
});

ui.reset().addEventListener('click', () => {
  releaseLinks();
  file = undefined;
  if (source) { source.bitmap.width = 0; source.bitmap.height = 0; }
  source = undefined;
  stage.hidden = true;
  ui.files().replaceChildren();
  ui.results().hidden = true;
  ui.reset().hidden = true;
  ui.run().disabled = true;
  setStatus('');
});
