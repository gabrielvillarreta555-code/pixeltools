// Imágenes a PDF (VLX-TOOLS-002). pdf-lib se descarga solo al pulsar «Crear PDF».
import { imagesToPdf, validatePdfImages, type PaperSize } from '../lib/imagePdf';
import { downloadLink, errorMessage, fileRow, onFiles, releaseLinks, setStatus, size, ui } from './common';

const form = ui.form();
let files: File[] = [];
let controller: AbortController | undefined;

function render() {
  const list = ui.files();
  list.replaceChildren();
  files.forEach((file, index) => {
    const row = fileRow(`${index + 1}. ${file.name}`, size(file.size));
    const tools = document.createElement('div');
    tools.className = 'tool-buttons';
    const button = (label: string, text: string, action: () => void, disabled = false) => {
      const b = document.createElement('button');
      b.type = 'button'; b.textContent = text; b.setAttribute('aria-label', `${label}: ${file.name}`); b.disabled = disabled;
      b.addEventListener('click', () => { action(); render(); });
      tools.append(b);
    };
    button('Subir', '↑', () => { [files[index - 1], files[index]] = [files[index]!, files[index - 1]!]; }, index === 0);
    button('Bajar', '↓', () => { [files[index + 1], files[index]] = [files[index]!, files[index + 1]!]; }, index === files.length - 1);
    button('Quitar', 'Quitar', () => { files.splice(index, 1); });
    row.append(tools);
    list.append(row);
  });
  const problem = files.length ? validatePdfImages(files) : null;
  ui.run().disabled = !files.length || Boolean(problem);
  setStatus(problem ?? (files.length ? `${files.length} ${files.length === 1 ? 'imagen' : 'imágenes'} en el PDF.` : ''), problem ? 'error' : 'info');
}

onFiles((chosen) => { files = [...files, ...chosen]; ui.results().hidden = true; render(); });

ui.run().addEventListener('click', async () => {
  controller?.abort();
  controller = new AbortController();
  releaseLinks();
  ui.run().disabled = true;
  try {
    setStatus('Preparando el PDF…');
    const paper = (form.elements.namedItem('paper') as HTMLSelectElement).value as PaperSize;
    const pdf = await imagesToPdf(files, paper, controller.signal, (done, total) => setStatus(`Página ${done} de ${total}…`));
    const results = ui.results();
    const row = fileRow('velix-imagenes.pdf', `${files.length} ${files.length === 1 ? 'página' : 'páginas'} · ${size(pdf.size)}`);
    row.append(downloadLink(pdf, 'velix-imagenes.pdf', 'Descargar PDF'));
    const list = document.createElement('ul');
    list.className = 'tool-files';
    list.append(row);
    results.replaceChildren(list);
    results.hidden = false;
    ui.reset().hidden = false;
    setStatus('Listo. El PDF se ha creado en tu dispositivo.', 'ok');
  } catch (error) { setStatus(errorMessage(error), 'error'); }
  ui.run().disabled = false;
});

ui.reset().addEventListener('click', () => { controller?.abort(); releaseLinks(); files = []; ui.results().hidden = true; ui.reset().hidden = true; render(); });
