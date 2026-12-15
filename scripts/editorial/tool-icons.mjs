// Iconos e ilustración de Vélix Herramientas: SVG propios en línea, sin peticiones externas.
// Las plataformas (YouTube, Twitch…) usan figuras genéricas, no sus logotipos: Vélix no está afiliado a ellas.

const glyph = {
  shield: '<path d="M12 2.5 4.5 5.5v5.6c0 4.6 3.1 8.6 7.5 9.9 4.4-1.3 7.5-5.3 7.5-9.9V5.5L12 2.5Z" fill="none" stroke="#fff" stroke-width="1.8" stroke-linejoin="round"/><rect x="9" y="10.5" width="6" height="5" rx="1" fill="#fff"/><path d="M10.2 10.5V9a1.8 1.8 0 0 1 3.6 0v1.5" fill="none" stroke="#fff" stroke-width="1.5"/>',
  compress: '<rect x="3" y="4" width="18" height="16" rx="2.5" fill="none" stroke="#fff" stroke-width="1.8"/><path d="m5 17 4.5-5 3.2 3.4 2.3-2.4L19 17Z" fill="#fff"/><circle cx="15.5" cy="8.5" r="1.6" fill="#fff"/>',
  convert: '<path d="M19 8.5A7.5 7.5 0 0 0 5.6 7M5 15.5A7.5 7.5 0 0 0 18.4 17" fill="none" stroke="#fff" stroke-width="2" stroke-linecap="round"/><path d="M5 3.5V7.5h4M19 20.5v-4h-4" fill="none" stroke="#fff" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>',
  resize: '<path d="M14 4h6v6M10 20H4v-6M20 4l-6.5 6.5M4 20l6.5-6.5" fill="none" stroke="#fff" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>',
  crop: '<path d="M6.5 2.5V17.5H21.5M2.5 6.5H17.5V21.5" fill="none" stroke="#fff" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"/>',
  video: '<rect x="2.5" y="5" width="19" height="13" rx="3" fill="none" stroke="#fff" stroke-width="1.8"/><path d="M10 8.8v5.4l4.6-2.7Z" fill="#fff"/><path d="M8 21h8" stroke="#fff" stroke-width="1.8" stroke-linecap="round"/>',
  live: '<path d="M4 4.5h16v11h-6l-4 4v-4H4Z" fill="none" stroke="#fff" stroke-width="1.8" stroke-linejoin="round"/><circle cx="8.5" cy="10" r="1.3" fill="#fff"/><circle cx="12" cy="10" r="1.3" fill="#fff"/><circle cx="15.5" cy="10" r="1.3" fill="#fff"/>',
  headset: '<path d="M4.5 14v-2a7.5 7.5 0 0 1 15 0v2" fill="none" stroke="#fff" stroke-width="1.8"/><rect x="3" y="13" width="4.5" height="6.5" rx="1.6" fill="#fff"/><rect x="16.5" y="13" width="4.5" height="6.5" rx="1.6" fill="#fff"/><path d="M19 19.5c0 1.5-2 2-4.5 2" fill="none" stroke="#fff" stroke-width="1.5" stroke-linecap="round"/>',
  camera: '<path d="M3 8.5A2.5 2.5 0 0 1 5.5 6h2l1.6-2h5.8l1.6 2h2A2.5 2.5 0 0 1 21 8.5v9a2.5 2.5 0 0 1-2.5 2.5h-13A2.5 2.5 0 0 1 3 17.5Z" fill="none" stroke="#fff" stroke-width="1.8" stroke-linejoin="round"/><circle cx="12" cy="13" r="3.6" fill="none" stroke="#fff" stroke-width="1.8"/>',
  people: '<circle cx="9" cy="8.5" r="3.2" fill="#fff"/><path d="M3 19.5c.5-3.4 3-5.5 6-5.5s5.5 2.1 6 5.5Z" fill="#fff"/><circle cx="17" cy="9.5" r="2.4" fill="none" stroke="#fff" stroke-width="1.6"/><path d="M16.5 14.2c2.4.2 4 1.9 4.5 4.8" fill="none" stroke="#fff" stroke-width="1.6" stroke-linecap="round"/>',
  note: '<path d="M9.5 17V5.5l10-2V15" fill="none" stroke="#fff" stroke-width="1.9" stroke-linejoin="round"/><circle cx="7" cy="17.3" r="2.7" fill="#fff"/><circle cx="17" cy="15.3" r="2.7" fill="#fff"/>',
  text: '<path d="M3 8V4.5A1.5 1.5 0 0 1 4.5 3H8M16 3h3.5A1.5 1.5 0 0 1 21 4.5V8M21 16v3.5a1.5 1.5 0 0 1-1.5 1.5H16M8 21H4.5A1.5 1.5 0 0 1 3 19.5V16" fill="none" stroke="#fff" stroke-width="1.9" stroke-linecap="round"/><path d="m8.2 16.5 3.8-9.5 3.8 9.5M9.6 13.2h4.8" fill="none" stroke="#fff" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"/>',
};
const file = label => `<path d="M4.5 1.5h10L20 7v15.5H4.5Z" fill="#fff" opacity=".22" stroke="#fff" stroke-width="1.2" stroke-linejoin="round"/><path d="M14.5 1.5V7H20" fill="none" stroke="#fff" stroke-width="1.2" stroke-linejoin="round"/><text x="12.2" y="17.2" text-anchor="middle" font-family="Jakarta,Arial,sans-serif" font-weight="800" font-size="${label.length > 3 ? 6 : 7.2}" letter-spacing="-.2" fill="#fff">${label}</text>`;

// [figura, color inicial, color final]
const icons = {
  '/quitar-metadatos': [glyph.shield, '#8b5cf6', '#5b21b6'],
  '/comprimir-imagen': [glyph.compress, '#22c55e', '#0f766e'],
  '/convertir-imagen': [glyph.convert, '#38bdf8', '#2563eb'],
  '/convertir-webp-a-jpg': [file('WEBP'), '#c026d3', '#7e22ce'],
  '/convertir-webp-a-png': [file('WEBP'), '#0ea5e9', '#1d4ed8'],
  '/convertir-png-a-jpg': [file('PNG'), '#fb923c', '#ea580c'],
  '/convertir-jpg-a-png': [file('JPG'), '#f472b6', '#db2777'],
  '/redimensionar-imagen': [glyph.resize, '#22d3ee', '#2563eb'],
  '/recortar-imagen': [glyph.crop, '#a855f7', '#6d28d9'],
  '/redimensionar-imagen-youtube': [glyph.video, '#f43f5e', '#be123c'],
  '/redimensionar-imagen-twitch': [glyph.live, '#a78bfa', '#6d28d9'],
  '/redimensionar-imagen-discord': [glyph.headset, '#818cf8', '#4338ca'],
  '/redimensionar-imagen-instagram': [glyph.camera, '#f59e0b', '#db2777'],
  '/redimensionar-imagen-facebook': [glyph.people, '#60a5fa', '#1d4ed8'],
  '/redimensionar-imagen-tiktok': [glyph.note, '#2dd4bf', '#e11d48'],
  '/imagenes-a-pdf': [file('PDF'), '#f87171', '#b91c1c'],
  '/extraer-texto': [glyph.text, '#3b82f6', '#1e3a8a'],
};

export function toolIcon(path) {
  const icon = icons[path];
  if (!icon) throw new Error(`Herramienta sin icono: ${path}`);
  const [g, from, to] = icon, id = 'ti' + path.replace(/[^a-z]/g, '');
  return `<svg class="tool-icon" viewBox="0 0 48 48" aria-hidden="true" focusable="false"><defs><linearGradient id="${id}" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="${from}"/><stop offset="1" stop-color="${to}"/></linearGradient></defs><rect width="48" height="48" rx="12" fill="url(#${id})"/><g transform="translate(9 9) scale(1.25)">${g}</g></svg>`;
}
export const iconPaths = Object.keys(icons);

const small = (d, color) => `<svg class="group-icon" viewBox="0 0 24 24" aria-hidden="true" focusable="false" style="color:${color}">${d}</svg>`;
export const groupIcons = {
  'Privacidad': small('<path d="M12 2.5 4.5 5.5v5.6c0 4.6 3.1 8.6 7.5 9.9 4.4-1.3 7.5-5.3 7.5-9.9V5.5Z" fill="currentColor" opacity=".35"/><path d="M12 2.5 4.5 5.5v5.6c0 4.6 3.1 8.6 7.5 9.9 4.4-1.3 7.5-5.3 7.5-9.9V5.5Z" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linejoin="round"/>', '#a5b4fc'),
  'Peso y formato': small('<path d="m12 3 9 4.5-9 4.5-9-4.5Z" fill="currentColor"/><path d="m3 12 9 4.5 9-4.5M3 16.5 12 21l9-4.5" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linejoin="round"/>', '#c084fc'),
  'Tamaño y encuadre': small('<path d="M6.5 2.5V17.5H21.5M2.5 6.5H17.5V21.5" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"/>', '#e879f9'),
  'Para creadores y jugadores': small('<path d="M7 7h10a5 5 0 0 1 4.9 6l-.6 3.2a2.5 2.5 0 0 1-4.3 1.2L14.5 15h-5L7 17.4a2.5 2.5 0 0 1-4.3-1.2L2.1 13A5 5 0 0 1 7 7Z" fill="currentColor"/><path d="M7.5 10v4M5.5 12h4" stroke="#0b0b10" stroke-width="1.6" stroke-linecap="round"/><circle cx="16" cy="11" r="1.1" fill="#0b0b10"/><circle cx="18" cy="13" r="1.1" fill="#0b0b10"/>', '#a78bfa'),
  'Documentos': small('<path d="M6 2.5h8.5L19 7v14.5H6Z" fill="currentColor" opacity=".35"/><path d="M6 2.5h8.5L19 7v14.5H6ZM14.5 2.5V7H19M9 12h7M9 15.5h7" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linejoin="round"/>', '#93c5fd'),
  'Guías': small('<path d="M4 4.5A1.5 1.5 0 0 1 5.5 3H11v17H5.5A1.5 1.5 0 0 1 4 18.5ZM13 3h5.5A1.5 1.5 0 0 1 20 4.5v14a1.5 1.5 0 0 1-1.5 1.5H13Z" fill="none" stroke="currentColor" stroke-width="1.7"/>', '#e9f868'),
  'Próximamente': small('<circle cx="12" cy="12" r="8.5" fill="none" stroke="currentColor" stroke-width="1.8"/><path d="M12 7.5V12l3 2" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"/>', '#94a3b8'),
};

export const chipIcons = {
  gratis: '<svg viewBox="0 0 24 24" aria-hidden="true" focusable="false"><path d="M13 2 4.5 13.5H11L10 22l8.5-11.5H12Z" fill="#facc15"/></svg>',
  privadas: '<svg viewBox="0 0 24 24" aria-hidden="true" focusable="false"><path d="M12 2.5 4.5 5.5v5.6c0 4.6 3.1 8.6 7.5 9.9 4.4-1.3 7.5-5.3 7.5-9.9V5.5Z" fill="#22c55e"/><path d="m8.8 12 2.3 2.3 4.2-4.6" fill="none" stroke="#0b0b10" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/></svg>',
  registro: '<svg viewBox="0 0 24 24" aria-hidden="true" focusable="false"><circle cx="12" cy="8" r="4" fill="#38bdf8"/><path d="M4 21c.6-4.2 3.8-7 8-7s7.4 2.8 8 7Z" fill="#38bdf8"/><path d="M4 4l16 16" stroke="#0b0b10" stroke-width="3.4" stroke-linecap="round"/><path d="M4 4l16 16" stroke="#38bdf8" stroke-width="1.6" stroke-linecap="round"/></svg>',
};

// Ilustración del índice: portátil con una foto en edición y fotos flotando. Decorativa.
export const heroArt = `<svg class="tool-hero-art" viewBox="0 0 420 300" aria-hidden="true" focusable="false"><defs>
<radialGradient id="hg-glow" cx=".5" cy=".55" r=".55"><stop offset="0" stop-color="#7c3aed" stop-opacity=".55"/><stop offset=".6" stop-color="#2563eb" stop-opacity=".18"/><stop offset="1" stop-color="#0b0b10" stop-opacity="0"/></radialGradient>
<linearGradient id="hg-screen" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="#1e1b4b"/><stop offset="1" stop-color="#0f172a"/></linearGradient>
<linearGradient id="hg-edge" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="#a78bfa"/><stop offset=".5" stop-color="#38bdf8"/><stop offset="1" stop-color="#c026d3"/></linearGradient>
<linearGradient id="hg-photo" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#60a5fa"/><stop offset="1" stop-color="#4f46e5"/></linearGradient>
<linearGradient id="hg-base" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#cbd5e1"/><stop offset="1" stop-color="#64748b"/></linearGradient>
</defs>
<ellipse cx="225" cy="165" rx="200" ry="140" fill="url(#hg-glow)"/>
<path d="M40 250C90 120 300 60 410 140" fill="none" stroke="#c026d3" stroke-width="2" opacity=".55"/>
<path d="M60 275C140 170 330 120 415 190" fill="none" stroke="#38bdf8" stroke-width="1.5" opacity=".45"/>
<g transform="rotate(-8 95 105)"><rect x="40" y="58" width="96" height="78" rx="10" fill="#1e293b" stroke="url(#hg-edge)" stroke-width="2.5"/><rect x="50" y="68" width="76" height="58" rx="5" fill="url(#hg-photo)"/><path d="m54 122 22-26 14 15 10-10 22 21Z" fill="#e0e7ff"/><circle cx="108" cy="82" r="6" fill="#facc15"/></g>
<g transform="rotate(6 80 190)"><rect x="34" y="150" width="82" height="66" rx="9" fill="#1e293b" stroke="#818cf8" stroke-width="2"/><rect x="43" y="159" width="64" height="48" rx="4" fill="#3730a3"/><path d="m46 204 18-21 12 12 8-8 20 17Z" fill="#c7d2fe"/></g>
<path d="M150 228 132 262h276l-18-34Z" fill="url(#hg-base)"/><rect x="132" y="260" width="276" height="9" rx="4.5" fill="#94a3b8"/><rect x="246" y="244" width="48" height="6" rx="3" fill="#475569"/>
<rect x="158" y="64" width="224" height="166" rx="12" fill="#0f172a" stroke="url(#hg-edge)" stroke-width="4"/>
<rect x="170" y="76" width="200" height="142" rx="6" fill="url(#hg-screen)"/>
<rect x="208" y="102" width="124" height="90" rx="10" fill="none" stroke="#38bdf8" stroke-width="4"/>
<rect x="216" y="110" width="108" height="74" rx="5" fill="url(#hg-photo)" opacity=".55"/>
<path d="m220 180 32-38 20 22 14-14 34 30Z" fill="#e0e7ff"/><circle cx="300" cy="128" r="9" fill="#facc15"/>
<g stroke="#e0f2fe" stroke-width="3.5" stroke-linecap="round"><path d="M196 98v-10h10M196 98h-6M344 98v-10h-10M344 98h6M196 196v10h10M196 196h-6M344 196v10h-10M344 196h6"/></g>
<circle cx="392" cy="70" r="3" fill="#e9f868"/><circle cx="150" cy="40" r="2.5" fill="#38bdf8"/><circle cx="30" cy="120" r="2" fill="#c084fc"/>
</svg>`;
