// VLX-TOOLS-002: espacios publicitarios preparados y DESACTIVADOS hasta la aprobación de AdSense.
// Activarlos requiere: aprobación de la cuenta (VEL-ADS-001), mensaje de consentimiento de
// «Privacidad y mensajes» publicado, política de privacidad aprobada, cabeceras de las páginas con anuncios
// sin COEP require-corp (ver docs/vlx-tools-002/CABECERAS.md) y orden del CEO.
// Reglas de colocación: solo en páginas con contenido propio (nunca en 404, 410 ni páginas vacías),
// nunca dentro del bloque de la herramienta ni junto a sus botones de subir o descargar, y siempre
// con la etiqueta visible «Publicidad».
export const ADS_ENABLED = false;
export const adSlots = {
 'herramienta-contenido': { label: 'Publicidad', note: 'Tras las instrucciones, lejos de los botones de la herramienta.' },
 'herramienta-final': { label: 'Publicidad', note: 'Al final de la página, después de los enlaces relacionados.' },
 'herramientas-indice': { label: 'Publicidad', note: 'Entre las guías y «Próximamente» en el índice.' },
};

// preview: solo en builds no indexables con ADS_PREVIEW=1, para revisar el diseño con un marcador vacío.
export function adSlot(id, { enabled = ADS_ENABLED, preview = false } = {}) {
 if (!Object.hasOwn(adSlots, id)) throw new Error(`Espacio publicitario desconocido: ${id}`);
 if (enabled) throw new Error('Los anuncios siguen desactivados: falta la aprobación de AdSense y del CEO.');
 if (!preview) return '';
 return `<aside class="ad-slot" data-ad-slot="${id}" aria-label="Espacio publicitario (vista previa)"><span>${adSlots[id].label}</span><p>Espacio reservado · desactivado</p></aside>`;
}
