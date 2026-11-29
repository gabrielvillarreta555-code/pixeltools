# VX-LAUNCH-001 · Analítica y monetización

28/11/2026. **No se ha contratado ningún servicio, no se ha creado ninguna cuenta y no se ha activado publicidad.**

## Analítica

| Herramienta | Estado | Qué falta |
|---|---|---|
| **Cloudflare Web Analytics** | **PENDIENTE.** El código está preparado y `npm run test:analytics` comprueba la baliza en velixblue.com, pero no se puede ejecutar desde aquí porque el dominio está bloqueado | El CEO activa Web Analytics en el panel de Cloudflare Pages. Después se ejecuta `test:analytics` desde una red con acceso |
| **Google Search Console** | Sin acceso | Verificar la propiedad de velixblue.com (registro DNS en Cloudflare). Enviar `https://velixblue.com/sitemap.xml`. Conceder acceso de lectura a quien analice los datos |
| Google Trends | Bloqueado en este entorno | Puede consultarse desde un navegador normal. No se ha usado ningún dato de Trends |

**Primeras acciones tras el despliegue:**
1. Enviar el sitemap.
2. Solicitar la indexación de la portada, de `/rendimiento/`, de `/tecnologia/` y de las 5 piezas más recientes.
3. Revisar la cobertura a los 7 días.

**Meta de 1.000 visitas orgánicas al mes:** es un objetivo, no una previsión. Hoy no hay datos de tráfico para estimar cuándo se alcanzaría.

## AdSense: preparación

Requisitos oficiales consultados (ayuda de AdSense, vía búsqueda web):
- contenido propio, original y de calidad;
- ser mayor de 18 años;
- acceso al HTML del sitio;
- superar la revisión del sitio.

**No se encontró ningún mínimo oficial de tráfico.**

| Punto | Estado |
|---|---|
| Contenido original suficiente | 42 artículos en producción, todos con fuentes |
| Navegación clara, sin páginas vacías | Sí. Las secciones sin artículos no se publican |
| Privacidad, términos y contacto | Existen, pero **son borradores pendientes de revisión legal. Bloquea la solicitud** |
| Política de cookies y consentimiento | Hoy no hay cookies publicitarias. **Con AdSense en el EEE y el Reino Unido hará falta una CMP certificada por Google**, y actualizar la página de privacidad |
| `ads.txt` | No existe. Se crea solo cuando AdSense dé el ID de editor |
| Política editorial pública | Recomendable: publicar una página «Cómo trabajamos» con fuentes, uso de IA en imágenes, revisión humana y precios. **No creada:** necesita la aprobación del CEO |
| Presupuesto de JS y rendimiento | Hoy está en 99–100. Los anuncios lo reducirán; hay que reservar espacio para no empeorar el CLS |

## Afiliados

| Programa | Estado |
|---|---|
| Amazon Afiliados (México, España y otros mercados) | Sin cuenta. Según fuentes de terceros no verificadas, la cuenta se cierra si no hay 3 ventas cualificadas en 180 días |
| Requisitos de Vélix | Cada precio ya exige producto, importe, moneda, mercado, tienda, enlace y fecha. Los enlaces de afiliado deberían llevar `rel="sponsored"` y un aviso visible al inicio del artículo |

**Recomendación:** no abrir afiliados hasta que existan las guías de compra con precios observados. Sin ellas no hay dónde colocar los enlaces de forma honesta.

## Decisiones que corresponden al CEO

1. Activar Cloudflare Web Analytics.
2. Verificar Search Console.
3. Encargar la revisión legal de privacidad, términos y cookies.
4. Aprobar la página de política editorial.
5. Solicitar AdSense, después de los puntos 3 y 4.
6. Dar de alta la cuenta de afiliados.
