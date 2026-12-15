// Maqueta estática de VX-BRAND-001 (propuesta, no es el sitio). Genera maqueta.html con los iconos reales.
import { writeFileSync } from 'node:fs';
import { toolIcon, heroArt, chipIcons } from '../../../scripts/editorial/tool-icons.mjs';
import { tools } from '../../../scripts/editorial/tools.mjs';
const byPath = Object.fromEntries(tools.map(t => [t.path, t]));
const cap = s => s.charAt(0).toUpperCase() + s.slice(1);
const chev = '<svg class="chev" viewBox="0 0 24 24"><path d="m9 5 7 7-7 7" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round"/></svg>';
const card = p => `<a class="tcard">${toolIcon(p)}<span><strong>${byPath[p].name}</strong><small>${cap(byPath[p].short)}</small></span>${chev}</a>`;
const news = [
  ['Resident Evil', 'Resident Evil Requiem y Veronica en The Game Awards 2026', '#b91c1c'],
  ['Free Fire', 'Agenda semanal de Free Fire del 2 al 7 de diciembre: Ben 10 y nuevas ruletas', '#ea580c'],
  ['Fortnite', 'Fortnite Infinito: qué es y cuándo comienza la Temporada 1', '#7c3aed'],
];
const bar = active => `<div class="bluebar"><a class="bluelogo"><b>VÉLIX</b><span>BLUE</span></a><nav class="switch"><a class="${active === 'g' ? 'on g' : ''}">Gaming</a><a class="${active === 'h' ? 'on h' : ''}">Herramientas</a></nav></div>`;
const gHead = `<header class="ghead"><a class="gbrand">VÉLIX<span>GAMING</span></a><a class="gsearch">Buscar ⌕</a></header><nav class="gnav"><a class="on">Portada</a><a>Noticias</a><a>Videojuegos</a><a>Actualizaciones</a><a>Estrategias</a><a>Guías</a><a>Rendimiento</a><a>Tecnología</a></nav>`;
const hHead = active => `<header class="hhead"><a class="hbrand"><i></i>VÉLIX<span>HERRAMIENTAS</span></a></header><nav class="hnav">${['Todas', 'Formatos', 'Tamaño', 'Redes sociales', 'Documentos', 'Privacidad', 'Guías'].map(x => `<a class="${x === active ? 'on' : ''}">${x}</a>`).join('')}</nav>`;
const screens = {
  portal: `<div class="page portal">${bar('')}<header class="phead"><a class="bluelogo big"><b>VÉLIX</b><span>BLUE</span></a></header>
<section class="phero"><h1>Videojuegos y herramientas<br><em>gratuitas</em>, en un solo lugar.</h1><p>Dos divisiones independientes de Blue Lab Studios.</p></section>
<section class="divs"><a class="div g"><small>DIVISIÓN</small><strong>VÉLIX<span>GAMING</span></strong><p>Noticias, actualizaciones, estrategias y guías de 10 universos de videojuegos.</p><b>Entrar a Vélix Gaming →</b></a>
<a class="div h"><small>DIVISIÓN</small><strong>VÉLIX<span>HERRAMIENTAS</span></strong><p>17 herramientas para editar imágenes y documentos en tu navegador, sin subirlos.</p><b>Abrir las herramientas →</b></a></section>
<section class="cols"><div><h2>Lo último en Vélix Gaming</h2>${news.map(([g, t, c]) => `<a class="nrow"><i style="background:${c}"></i><span><small>${g}</small>${t}</span></a>`).join('')}</div>
<div><h2>Herramientas para empezar</h2><div class="tgrid">${['/comprimir-imagen', '/convertir-imagen', '/redimensionar-imagen', '/quitar-metadatos'].map(card).join('')}</div></div></section>
<footer class="pfoot"><b>Vélix Blue</b> · © Blue Lab Studios · Privacidad · Términos · Contacto · Créditos</footer></div>`,
  herramientas: `<div class="page tools">${bar('h')}${hHead('Todas')}
<section class="thero"><div><h1>Edita tus imágenes <em>sin subirlas.</em></h1><p>Herramientas gratuitas que funcionan en tu navegador. Tus fotos no salen de tu dispositivo.</p><ul class="chips"><li>${chipIcons.gratis}Gratis</li><li>${chipIcons.privadas}Privadas</li><li>${chipIcons.registro}Sin registro</li></ul></div>${heroArt}</section>
<section class="tsec"><h2>Formatos y peso</h2><div class="tgrid">${['/comprimir-imagen', '/convertir-imagen', '/convertir-webp-a-jpg', '/convertir-webp-a-png', '/convertir-png-a-jpg', '/convertir-jpg-a-png'].map(card).join('')}</div></section>
<section class="tsec"><h2>Redes sociales</h2><div class="tgrid">${['/redimensionar-imagen-youtube', '/redimensionar-imagen-twitch', '/redimensionar-imagen-discord', '/redimensionar-imagen-instagram'].map(card).join('')}</div></section>
<footer class="hfoot"><b>Vélix Herramientas</b> · una división de Vélix Blue · Privacidad · Términos · Contacto</footer></div>`,
  herramienta: `<div class="page tools">${bar('h')}${hHead('Formatos')}
<section class="tpage"><p class="crumb">Herramientas / Formatos / <b>Comprimir imagen</b></p><div class="ttitle">${toolIcon('/comprimir-imagen')}<h1>Comprimir imágenes sin subirlas</h1></div><p>Baja el peso de tus fotos para enviarlas o publicarlas. Elige la calidad o escribe el tamaño máximo.</p>
<div class="tbox"><div class="drop"><b>Elegir imágenes</b><small>o arrástralas aquí · JPG, PNG o WebP</small></div><div class="field"><span>Calidad 80 %</span><i></i></div><div class="btn">Comprimir</div></div><p class="note">Misma herramienta, misma URL (/comprimir-imagen) y mismo funcionamiento: solo cambian la cabecera y el menú.</p></section></div>`,
  gaming: `<div class="page gaming">${bar('g')}${gHead}
<section class="ghero"><div class="gcover"><small>RESIDENT EVIL · NOTICIAS</small><h1>Resident Evil Requiem y Veronica en The Game Awards 2026</h1></div>
<div class="glist">${news.slice(1).map(([g, t]) => `<a><small>${g.toUpperCase()}</small>${t}</a>`).join('')}</div></section>
<footer class="gfoot"><b>VÉLIX GAMING</b> · una división de Vélix Blue · Privacidad · Términos · Contacto · Créditos</footer></div>`,
};
const css = `@font-face{font-family:J;src:url(jakarta.woff2) format('woff2');font-weight:200 800}
*{box-sizing:border-box}body{margin:0;background:#2a2a33;font-family:J,sans-serif;color:#f4f2ec}a{color:inherit;text-decoration:none}h1,h2,p{margin:0}
.page{background:#0b0b10;width:100%;overflow:hidden}
.bluebar{display:flex;align-items:center;justify-content:space-between;gap:12px;padding:8px 18px;background:#05060a;border-bottom:1px solid #ffffff14;font-size:.72rem}
.bluelogo{display:flex;gap:6px;align-items:baseline;font-weight:800;letter-spacing:-.03em}.bluelogo b{font-size:.95rem}.bluelogo span{font-size:.6rem;letter-spacing:.18em;color:#60a5fa}
.bluelogo.big b{font-size:2.4rem}.bluelogo.big span{font-size:.9rem}
.switch{display:flex;gap:4px;background:#ffffff0d;border-radius:999px;padding:3px}.switch a{padding:5px 12px;border-radius:999px;font-weight:700;color:#bab8b0}.switch a.on.g{background:#e9f868;color:#0b0b10}.switch a.on.h{background:linear-gradient(90deg,#7c3aed,#2563eb);color:#fff}
.phead{padding:26px 18px 0}.phero{padding:18px 18px 8px}.phero h1{font-size:clamp(1.9rem,5vw,3.6rem);line-height:1.02;letter-spacing:-.05em}.phero em{font-style:normal;background:linear-gradient(90deg,#60a5fa,#a78bfa);-webkit-background-clip:text;color:transparent}.phero p{color:#bab8b0;margin-top:10px}
.divs{display:grid;grid-template-columns:1fr 1fr;gap:12px;padding:18px}.div{border-radius:18px;padding:18px;display:grid;gap:8px;min-height:190px;align-content:start}.div small{font-size:.6rem;letter-spacing:.16em;opacity:.7}.div strong{font-size:1.6rem;letter-spacing:-.04em;display:flex;gap:6px;align-items:baseline;flex-wrap:wrap}.div strong span{font-size:.65rem;letter-spacing:.2em}.div p{font-size:.85rem;line-height:1.4;opacity:.85}.div b{font-size:.82rem;margin-top:auto}
.div.g{background:#111114;border:1px solid #e9f86855;box-shadow:inset 0 -60px 80px -60px #e9f86833}.div.g strong span,.div.g b{color:#e9f868}
.div.h{background:linear-gradient(135deg,#2e1065,#1e3a8a);border:1px solid #a78bfa66}.div.h strong span,.div.h b{color:#c4b5fd}
.cols{display:grid;grid-template-columns:1fr 1fr;gap:22px;padding:8px 18px 18px}.cols h2,.tsec h2{font-size:1.1rem;margin:10px 0 12px;letter-spacing:-.02em}
.nrow{display:flex;gap:12px;padding:11px 0;border-top:1px solid #ffffff17;font-size:.88rem;line-height:1.35}.nrow i{flex:0 0 6px;border-radius:3px}.nrow small{display:block;font-size:.62rem;letter-spacing:.12em;text-transform:uppercase;color:#e9f868;margin-bottom:3px}
.tgrid{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:10px}.tcard{position:relative;display:flex;flex-direction:column;gap:8px;padding:12px;border-radius:14px;background:linear-gradient(135deg,#181a2a,#12131c);border:1px solid #ffffff1f}.tcard .tool-icon{width:36px;height:36px}.tcard strong{display:block;font-size:.86rem}.tcard small{display:block;font-size:.72rem;color:#bab8b0;line-height:1.35;margin-top:3px}.chev{position:absolute;top:12px;right:10px;width:14px;height:14px;color:#bab8b0}
.pfoot,.hfoot,.gfoot{padding:16px 18px;border-top:1px solid #ffffff17;font-size:.72rem;color:#bab8b0}
.hhead{padding:16px 18px 6px;background:linear-gradient(180deg,#1a1240,#0b0b10)}.hbrand{display:flex;align-items:center;gap:8px;font-weight:800;font-size:1.35rem;letter-spacing:-.04em}.hbrand span{font-size:.62rem;letter-spacing:.2em;color:#c4b5fd}.hbrand i{width:22px;height:22px;border-radius:7px;background:linear-gradient(135deg,#a78bfa,#38bdf8)}
.hnav,.gnav{display:flex;gap:20px;overflow:hidden;padding:0 18px;border-bottom:1px solid #ffffff17;white-space:nowrap;font-size:.76rem;font-weight:700}.hnav a,.gnav a{padding:11px 0;border-bottom:3px solid transparent;color:#d6d3ce}.hnav{background:#0b0b10}.hnav a.on{color:#c4b5fd;border-color:#a78bfa}.gnav a.on{color:#e9f868;border-color:#e9f868}
.thero{display:grid;grid-template-columns:1fr 170px;gap:10px;align-items:center;padding:16px 18px 4px}.thero h1{font-size:1.9rem;line-height:1.02;letter-spacing:-.05em}.thero em{font-style:normal;background:linear-gradient(90deg,#c084fc,#e879f9);-webkit-background-clip:text;color:transparent}.thero p{font-size:.82rem;color:#dedbd3;margin-top:8px;line-height:1.4}.thero .tool-hero-art{width:100%}
.chips{display:flex;gap:6px;flex-wrap:wrap;list-style:none;padding:0;margin:10px 0 0}.chips li{display:flex;gap:5px;align-items:center;font-size:.7rem;font-weight:600;padding:5px 9px;border-radius:999px;background:#ffffff0f;border:1px solid #ffffff1a}.chips svg{width:13px;height:13px}
.tsec{padding:4px 18px 10px}
.tpage{padding:14px 18px 20px}.crumb{font-size:.7rem;color:#bab8b0;margin-bottom:10px}.ttitle{display:flex;gap:12px;align-items:center}.ttitle .tool-icon{width:44px;height:44px;flex:0 0 auto}.ttitle h1{font-size:1.5rem;line-height:1.08;letter-spacing:-.04em}.tpage>p{font-size:.85rem;color:#dedbd3;margin:10px 0 14px;line-height:1.45}
.tbox{background:#f1efe9;color:#16161d;border-radius:18px;padding:14px;display:grid;gap:12px}.drop{border:2px dashed #a8a29e;border-radius:14px;padding:18px;text-align:center;display:grid;gap:6px;justify-items:center}.drop b{background:#16161d;color:#fff;border-radius:999px;padding:9px 18px;font-size:.85rem}.drop small{font-size:.72rem;color:#57534e}.field span{font-size:.75rem;font-weight:700}.field i{display:block;height:6px;border-radius:3px;background:linear-gradient(90deg,#2563eb 78%,#d6d3d1 78%);margin-top:6px}.btn{background:#16161d;color:#fff;text-align:center;border-radius:999px;padding:10px;font-weight:700;font-size:.85rem}.note{font-size:.72rem;color:#a5b4fc;margin-top:14px}
.ghead{display:flex;justify-content:space-between;align-items:center;padding:18px}.gbrand{font-size:2rem;font-weight:800;letter-spacing:-.06em;display:flex;gap:8px;align-items:center}.gbrand span{font-size:.55rem;letter-spacing:.2em;border-left:1px solid #ffffff55;padding-left:8px}.gsearch{border:1px solid #ffffff44;padding:8px 12px;font-size:.78rem}
.ghero{padding:16px 18px;display:grid;gap:14px}.gcover{border-radius:4px;min-height:210px;padding:18px;display:flex;flex-direction:column;justify-content:flex-end;background:linear-gradient(0deg,#0b0b10 5%,transparent 70%),linear-gradient(135deg,#7f1d1d,#1c1917)}.gcover small{font-size:.62rem;letter-spacing:.14em;color:#e9f868}.gcover h1{font-size:1.45rem;line-height:1.1;letter-spacing:-.04em;margin-top:6px}.glist a{display:block;padding:11px 0;border-top:1px solid #ffffff17;font-size:.88rem}.glist small{display:block;font-size:.6rem;letter-spacing:.14em;color:#e9f868;margin-bottom:3px}
@media(max-width:600px){.divs,.cols{grid-template-columns:1fr}.div{min-height:0}}
@media(min-width:900px){.phead,.phero,.divs,.cols,.thero,.tsec,.tpage,.ghero,.hhead,.ghead{padding-inline:64px}.hnav,.gnav,.bluebar,.pfoot,.hfoot,.gfoot{padding-inline:64px}.tgrid{grid-template-columns:repeat(3,minmax(0,1fr))}.thero{grid-template-columns:1fr 380px}.thero h1{font-size:3.4rem}.divs .div{min-height:240px;padding:28px}.ghero{grid-template-columns:1.6fr 1fr}.gcover{min-height:340px}.gcover h1{font-size:2.2rem}.tpage{max-width:900px}}`;
writeFileSync(new URL('./maqueta.html', import.meta.url), `<!doctype html><html lang="es"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>VX-BRAND-001 · maqueta</title><style>${css}</style></head><body>${Object.entries(screens).map(([id, h]) => `<section id="${id}">${h}</section>`).join('')}</body></html>`);
console.log('maqueta.html generada');
