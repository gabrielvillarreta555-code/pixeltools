// Piezas compartidas de Vélix Herramientas (VLX-TOOLS-002). Sin dependencias: cada página carga solo su motor.
import { formatBytes } from '../lib/files';

export interface ToolConfig {
  engine: 'imagen' | 'recortar' | 'pdf' | 'ocr';
  mode?: 'compress' | 'convert' | 'resize' | 'metadata';
  accept: string;
  to?: string;
  choose?: boolean;
  background?: boolean;
  platforms?: string[];
  action: string;
}

export const $ = <T extends HTMLElement = HTMLElement>(selector: string, root: ParentNode = document) => root.querySelector<T>(selector);

export function readConfig(): ToolConfig {
  const node = document.getElementById('tool-config');
  if (!node?.textContent) throw new Error('Falta la configuración de la herramienta');
  return JSON.parse(node.textContent) as ToolConfig;
}

export const ui = {
  input: () => $<HTMLInputElement>('#tool-input')!,
  run: () => $<HTMLButtonElement>('#tool-run')!,
  reset: () => $<HTMLButtonElement>('#tool-reset')!,
  status: () => $('#tool-status')!,
  files: () => $<HTMLUListElement>('#tool-files')!,
  results: () => $('#tool-results')!,
  form: () => $<HTMLFormElement>('#tool-options')!,
};

export function setStatus(message: string, kind: 'info' | 'error' | 'ok' = 'info') {
  const node = ui.status();
  node.textContent = message;
  node.dataset.kind = kind;
}

export function errorMessage(error: unknown) {
  if (error instanceof DOMException && error.name === 'AbortError') return 'Operación cancelada.';
  return error instanceof Error && error.message ? error.message : 'No se pudo procesar la imagen.';
}

/** Selector de archivos y zona para soltar. Filtra por el atributo accept del input. */
export function onFiles(handler: (files: File[]) => void) {
  const input = ui.input();
  const drop = $('[data-drop]')!;
  const accepted = input.accept.split(',');
  const take = (list: FileList | null) => {
    const files = Array.from(list ?? []);
    const valid = files.filter((file) => accepted.includes(file.type));
    if (files.length && !valid.length) { setStatus(`Formato no compatible. Usa ${input.accept.includes('webp') && accepted.length === 1 ? 'WebP' : 'JPG, PNG o WebP'}.`, 'error'); return; }
    if (valid.length < files.length) setStatus(`${files.length - valid.length} archivo(s) ignorado(s) por su formato.`, 'error');
    if (valid.length) handler(input.multiple ? valid : valid.slice(0, 1));
  };
  input.addEventListener('change', () => { take(input.files); input.value = ''; });
  drop.addEventListener('dragover', (event) => { event.preventDefault(); drop.dataset.over = 'true'; });
  drop.addEventListener('dragleave', () => { delete drop.dataset.over; });
  drop.addEventListener('drop', (event) => { event.preventDefault(); delete drop.dataset.over; take(event.dataTransfer?.files ?? null); });
}

/** Enlaces de descarga: se revocan al empezar de nuevo para no retener memoria. */
const urls: string[] = [];
export function downloadLink(blob: Blob, name: string, label = 'Descargar') {
  const url = URL.createObjectURL(blob);
  urls.push(url);
  const link = document.createElement('a');
  link.className = 'tool-download';
  link.href = url;
  link.download = name;
  link.textContent = label;
  return link;
}
export function releaseLinks() { while (urls.length) URL.revokeObjectURL(urls.pop()!); }

export function fileRow(name: string, detail: string) {
  const li = document.createElement('li');
  const title = document.createElement('strong');
  title.textContent = name;
  const info = document.createElement('span');
  info.textContent = detail;
  li.append(title, info);
  return li;
}

export const size = formatBytes;

/** Actualiza los controles que dependen del formato o del encaje (data-when). */
export function bindConditional(form: HTMLFormElement, state: () => Record<string, boolean>) {
  const update = () => {
    const flags = state();
    for (const node of form.querySelectorAll<HTMLElement>('[data-when]')) node.hidden = !flags[node.dataset.when!];
    for (const output of form.querySelectorAll<HTMLOutputElement>('output[data-for]')) {
      const input = form.elements.namedItem(output.dataset.for!) as HTMLInputElement | null;
      if (input) output.textContent = `${input.value} %`;
    }
  };
  form.addEventListener('input', update);
  form.addEventListener('change', update);
  update();
  return update;
}
