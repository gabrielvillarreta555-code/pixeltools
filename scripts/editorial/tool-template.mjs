// VLX-TOOLS-002: plantillas de las páginas de Vélix Herramientas.
// El formulario se genera en HTML (visible y rastreable); el módulo de cada motor le añade el comportamiento.
import { escapeHtml as e } from './content.mjs';
import { jsonLd } from './template.mjs';
import { tools, platforms, platformSources, sourceBasis, toolHub, upcoming } from './tools.mjs';
import { adSlot } from './ads.mjs';
import { toolIcon, groupIcons, chipIcons, heroArt } from './tool-icons.mjs';

const byPath = Object.fromEntries(tools.map(t => [t.path, t]));
export const toolTitle = t => t.title.length > 60 ? t.title.replace(/ \| Vélix$/, '') : t.title;
const types = { 'image/jpeg': 'JPG', 'image/png': 'PNG', 'image/webp': 'WebP' };
const acceptLabel = accept => accept.split(',').map(t => types[t]).join(', ').replace(/, ([^,]+)$/, ' o $1');

const qualityField = (value = 85) => `<label class="tool-field" data-when="lossy"><span>Calidad <output data-for="quality">${value} %</output></span><input type="range" name="quality" min="30" max="95" step="1" value="${value}"></label>`;
const formatField = (label = 'Formato de salida', same = true) => `<label class="tool-field"><span>${label}</span><select name="format">${same ? '<option value="same">Mantener el formato</option>' : ''}<option value="image/jpeg">JPG</option><option value="image/webp">WebP</option><option value="image/png">PNG (sin pérdida)</option></select></label>`;
const backgroundField = (when = 'jpeg') => `<label class="tool-field tool-color" data-when="${when}"><span>Color de fondo</span><input type="color" name="background" value="#ffffff"></label>`;

function options(t) {
 const c = t.config;
 if (c.engine === 'imagen' && c.mode === 'compress') return `${formatField()}${qualityField(80)}<label class="tool-field"><span>Tamaño máximo por imagen (opcional)</span><span class="tool-unit"><input type="number" name="target" min="10" max="50000" step="1" inputmode="numeric" placeholder="Ej.: 100"> KB</span></label><label class="tool-field"><span>Lado máximo</span><select name="maxSide"><option value="">Mantener las dimensiones</option><option value="3840">3840 px</option><option value="2560">2560 px</option><option value="1920">1920 px</option><option value="1280">1280 px</option><option value="1080">1080 px</option></select></label>`;
 if (c.engine === 'imagen' && c.mode === 'convert') {
  const target = c.choose ? `<label class="tool-field"><span>Convertir a</span><select name="format"><option value="image/jpeg">JPG</option><option value="image/png">PNG</option><option value="image/webp">WebP</option></select></label>` : `<input type="hidden" name="format" value="${c.to}">`;
  return `${target}${c.to !== 'image/png' || c.choose ? qualityField(c.to === 'image/jpeg' ? 85 : 85) : ''}${c.background || c.choose ? backgroundField() : ''}`;
 }
 if (c.engine === 'imagen' && c.mode === 'resize') {
  const groups = c.platforms.map(id => `<optgroup label="${e(platforms[id].name)}">${platforms[id].presets.map(p => `<option value="${p.id}" data-width="${p.width}" data-height="${p.height ?? ''}">${e(p.label)} · ${p.width}${p.height ? ` × ${p.height}` : ' px de ancho'}</option>`).join('')}</optgroup>`).join('');
  const single = c.platforms.length === 1;
  return `<label class="tool-field tool-wide"><span>Medida</span><select name="preset">${single ? '' : '<option value="">Medida personalizada</option>'}${groups}${single ? '<option value="">Medida personalizada</option>' : ''}</select></label><p class="tool-hint tool-wide" id="preset-note" aria-live="polite"></p><label class="tool-field"><span>Ancho (px)</span><input type="number" name="width" min="1" max="8000" inputmode="numeric" value="${single ? platforms[c.platforms[0]].presets[0].width : 1280}"></label><label class="tool-field"><span>Alto (px)</span><input type="number" name="height" min="1" max="8000" inputmode="numeric" value="${single ? platforms[c.platforms[0]].presets[0].height ?? '' : 720}"></label><label class="tool-check"><input type="checkbox" name="keep"> Conservar la proporción (calcula el alto)</label><fieldset class="tool-field tool-wide"><legend>Encaje</legend><label class="tool-check"><input type="radio" name="fit" value="cover" checked> Rellenar (recorta lo que sobra)</label><label class="tool-check"><input type="radio" name="fit" value="contain"> Ajustar (imagen entera con bordes)</label><label class="tool-check"><input type="radio" name="fit" value="stretch"> Estirar</label></fieldset>${backgroundField('contain-or-jpeg')}${formatField()}`;
 }
 if (c.engine === 'imagen' && c.mode === 'metadata') return '<p class="tool-hint tool-wide">Al elegir las fotos verás sus metadatos. La limpieza no cambia los píxeles ni la calidad.</p>';
 if (c.engine === 'recortar') return `<label class="tool-field"><span>Proporción</span><select name="aspect"><option value="libre">Libre</option><option value="1:1">1:1 (cuadrado)</option><option value="4:5">4:5 (vertical)</option><option value="3:4">3:4</option><option value="3:2">3:2</option><option value="16:9">16:9 (horizontal)</option><option value="9:16">9:16 (historia)</option></select></label><div class="tool-field"><span>Girar y voltear</span><div class="tool-buttons"><button type="button" data-turn="-1" aria-label="Girar a la izquierda">⟲ Izquierda</button><button type="button" data-turn="1" aria-label="Girar a la derecha">⟳ Derecha</button><button type="button" data-flip aria-pressed="false">⇋ Voltear</button></div></div>${formatField()}<p class="tool-hint tool-wide" id="crop-size" aria-live="polite"></p>`;
 if (c.engine === 'pdf') return `<label class="tool-field"><span>Tamaño de página</span><select name="paper"><option value="a4">A4</option><option value="carta">Carta</option></select></label>`;
 if (c.engine === 'ocr') return `<label class="tool-field"><span>Idioma del texto</span><select name="language"><option value="spa">Español</option><option value="eng">Inglés</option></select></label>`;
 return '';
}

// Bloque de la herramienta. Los anuncios nunca van dentro de este bloque ni junto a sus botones de descarga.
export function toolApp(t) {
 const multiple = !['recortar', 'ocr'].includes(t.config.engine);
 const config = { ...t.config, action: t.action };
 return `<section class="tool-app" id="herramienta" aria-label="${e(t.name)}"><script type="application/json" id="tool-config">${jsonLd(config)}</script><div class="tool-drop" data-drop><input class="visually-hidden" type="file" id="tool-input" accept="${e(t.config.accept)}"${multiple ? ' multiple' : ''}><label class="tool-pick" for="tool-input">${multiple ? 'Elegir imágenes' : 'Elegir imagen'}</label><p>o ${multiple ? 'arrástralas' : 'arrástrala'} aquí · ${acceptLabel(t.config.accept)}</p></div>${t.config.engine === 'recortar' ? '<div class="crop-stage" id="crop-stage" hidden><canvas id="crop-canvas"></canvas><div class="crop-box" id="crop-box" tabindex="0" role="group" aria-label="Zona de recorte. Usa las flechas para moverla."><span data-handle="nw"></span><span data-handle="ne"></span><span data-handle="sw"></span><span data-handle="se"></span></div></div>' : ''}<ul class="tool-files" id="tool-files" aria-label="Archivos elegidos"></ul><form class="tool-options" id="tool-options">${options(t)}</form><div class="tool-actions"><button class="tool-run" id="tool-run" type="button" disabled>${e(t.action)}</button><button class="tool-reset" id="tool-reset" type="button" hidden>Empezar de nuevo</button></div><p class="tool-status" id="tool-status" role="status" aria-live="polite"></p><div class="tool-results" id="tool-results" hidden></div>${t.config.engine === 'ocr' ? '<div class="ocr-output" id="ocr-output" hidden><label for="ocr-text">Texto reconocido</label><textarea id="ocr-text" rows="12"></textarea><div class="tool-buttons"><button type="button" id="ocr-copy">Copiar</button><button type="button" id="ocr-download">Descargar .txt</button></div></div>' : ''}<noscript><p class="tool-noscript">Esta herramienta funciona en tu navegador y necesita JavaScript. Actívalo para usarla: tus archivos no se envían a ningún servidor.</p></noscript></section>`;
}

function presetTable(id) {
 const p = platforms[id];
 const used = [...new Set(p.presets.map(x => x.source))];
 return `<section><h2>Medidas de ${e(p.name)}</h2><div class="table-scroll"><table class="stack"><thead><tr><th scope="col">Formato</th><th scope="col">Medida</th><th scope="col">Consejo</th><th scope="col">Fuente</th></tr></thead><tbody>${p.presets.map(x => `<tr><td data-label="Formato">${e(x.label)}</td><td data-label="Medida">${x.width}${x.height ? ` × ${x.height}` : ' px de ancho'}${x.height ? ' px' : ''}</td><td data-label="Consejo">${e(x.tip)}</td><td data-label="Fuente">${e(sourceBasis(x.source))}</td></tr>`).join('')}</tbody></table></div><p class="tool-hint">Las plataformas cambian sus formatos sin aviso. Comprueba la vista previa al subir la imagen.</p><h3>De dónde salen estas medidas</h3><ul class="tool-sources">${used.map(s => `<li><a href="${e(platformSources[s].url)}" rel="noopener noreferrer">${e(platformSources[s].label)}</a> (${e(sourceBasis(s).toLowerCase())}). ${e(platformSources[s].note)}</li>`).join('')}</ul></section>`;
}

export function toolBody(t, { guides = [], ads = {} } = {}) {
 const related = t.related.map(p => byPath[p]).filter(Boolean);
 return `<div class="wrap tool-page"><nav class="breadcrumb" aria-label="Ruta"><a href="/herramientas">Herramientas</a> <span aria-hidden="true">/</span> <span>${e(t.name)}</span></nav><header class="tool-head"><div class="kicker">VÉLIX HERRAMIENTAS</div><h1>${e(t.h1)}</h1><p>${e(t.intro)}</p><p class="tool-privacy"><strong>Privado:</strong> ${e(t.privacy)}</p></header>${toolApp(t)}<div class="tool-content prose">${t.platform ? presetTable(t.platform) : ''}<section><h2>Cómo usarla</h2><ol>${t.how.map(s => `<li>${e(s)}</li>`).join('')}</ol></section>${adSlot('herramienta-contenido', ads)}${t.sections.map(([h, html]) => `<section><h2>${e(h)}</h2>${html}</section>`).join('')}<section class="tool-faq"><h2>Preguntas frecuentes</h2>${t.faq.map(([q, a]) => `<details><summary>${e(q)}</summary><p>${e(a)}</p></details>`).join('')}</section></div>${guides.length ? `<section class="tool-related"><h2>Guías relacionadas</h2><ul>${guides.map(g => `<li><a href="${e(g.path)}">${e(g.title)}</a></li>`).join('')}</ul></section>` : ''}<section class="tool-related"><h2>Otras herramientas</h2><div class="tool-grid">${related.map(toolCard).join('')}</div><p><a class="tool-all" href="/herramientas">Ver todas las herramientas →</a></p></section>${adSlot('herramienta-final', ads)}</div>`;
}

export const toolCard = t => `<a class="tool-card" href="${e(t.path)}">${toolIcon(t.path)}<span class="tool-card-text"><strong>${e(t.name)}</strong><span>${e(t.short.charAt(0).toUpperCase() + t.short.slice(1))}</span></span><svg class="tool-chevron" viewBox="0 0 24 24" aria-hidden="true" focusable="false"><path d="m9 5 7 7-7 7" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"/></svg></a>`;
const groupTitle = name => `<h2>${groupIcons[name] || ''}<span>${e(name)}</span></h2>`;

const hubGroups = [
 ['Privacidad', ['/quitar-metadatos']],
 ['Peso y formato', ['/comprimir-imagen', '/convertir-imagen', '/convertir-webp-a-jpg', '/convertir-webp-a-png', '/convertir-png-a-jpg', '/convertir-jpg-a-png']],
 ['Tamaño y encuadre', ['/redimensionar-imagen', '/recortar-imagen']],
 ['Para creadores y jugadores', ['/redimensionar-imagen-youtube', '/redimensionar-imagen-twitch', '/redimensionar-imagen-discord', '/redimensionar-imagen-instagram', '/redimensionar-imagen-facebook', '/redimensionar-imagen-tiktok']],
 ['Documentos', ['/imagenes-a-pdf', '/extraer-texto']],
];

export function toolHubBody({ guides = [], ads = {} } = {}) {
 const listed = hubGroups.flatMap(([, paths]) => paths);
 if (listed.length !== tools.length || tools.some(t => !listed.includes(t.path))) throw new Error('El índice de herramientas no incluye todas las herramientas');
 return `<div class="wrap tool-hero"><div class="tool-hero-text"><div class="kicker">VÉLIX HERRAMIENTAS</div><h1>Edita tus imágenes<br><span class="tool-hero-accent">sin subirlas.</span></h1><p>Herramientas gratuitas que funcionan en tu navegador. Tus fotos no salen de tu dispositivo: no las subimos, no las vemos y no las guardamos.</p><ul class="tool-chips"><li>${chipIcons.gratis}Gratis</li><li>${chipIcons.privadas}Privadas</li><li>${chipIcons.registro}Sin registro</li></ul></div>${heroArt}</div><div class="wrap tool-hub">${hubGroups.map(([name, paths]) => `<section class="tool-group">${groupTitle(name)}<div class="tool-grid">${paths.map(p => toolCard(byPath[p])).join('')}</div></section>`).join('')}${guides.length ? `<section class="tool-group">${groupTitle('Guías')}<ul class="trend-list">${guides.map(g => `<li><a href="${e(g.path)}"><span class="number">→</span><span>${e(g.title)}</span></a></li>`).join('')}</ul></section>` : ''}${adSlot('herramientas-indice', ads)}<section class="tool-group">${groupTitle('Próximamente')}<ul class="tool-upcoming">${upcoming.map(u => `<li><strong>${e(u.name)}</strong> ${e(u.note)}</li>`).join('')}</ul></section><p class="tool-hint">¿Buscas noticias y guías de videojuegos? <a href="/juegos/">Explora Vélix Gaming</a>.</p></div>`;
}

export const toolStructured = (t, siteUrl) => [
 { '@type': 'WebApplication', name: t.name, description: t.description, url: siteUrl + t.path, applicationCategory: 'MultimediaApplication', operatingSystem: 'Cualquiera (navegador web)', browserRequirements: 'Requiere JavaScript', isAccessibleForFree: true, offers: { '@type': 'Offer', price: '0', priceCurrency: 'USD' }, inLanguage: 'es', publisher: { '@type': 'Organization', name: 'Blue Lab Studios' } },
 { '@type': 'BreadcrumbList', itemListElement: [{ '@type': 'ListItem', position: 1, name: 'Inicio', item: siteUrl + '/' }, { '@type': 'ListItem', position: 2, name: 'Herramientas', item: siteUrl + toolHub.path }, { '@type': 'ListItem', position: 3, name: t.name, item: siteUrl + t.path }] },
];
