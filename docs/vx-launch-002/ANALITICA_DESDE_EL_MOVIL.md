# Configurar la analítica desde el teléfono

Para hacerlo desde el móvil, usa el navegador del teléfono (Chrome o Safari). Si un menú no aparece, activa **«Ver versión de escritorio»** o **«Solicitar sitio de escritorio»** en el menú del navegador. Los nombres de los menús pueden variar un poco según la versión de cada panel.

## A. Cloudflare Web Analytics (unos 5 minutos)

**Nota previa:** en noviembre ya se vio en producción el script de Cloudflare Web Analytics (`docs/revision-privacidad-2026-11.md`). Es posible que ya esté activo. El primer paso sirve para comprobarlo.

1. Entra en **dash.cloudflare.com** e inicia sesión.
2. Abre **Workers y Pages** (Workers & Pages) y toca el proyecto de Vélix.
3. Abre la pestaña **Métricas** (Metrics).
4. En el apartado **Web Analytics**:
   - si aparece **Habilitar** (Enable), tócalo;
   - si ya muestra visitas o «Ver detalles» (View details), ya está activo y no hay que hacer nada más.
5. **No hace falta modificar el sitio:** Cloudflare añade el script automáticamente en el siguiente despliegue.
6. Para ver los datos, ve a **Análisis y registros → Web Analytics** (Analytics & Logs). Las primeras visitas aparecen al cabo de unos minutos.

Cuando esté hecho, avísame. Desde una red con acceso a velixblue.com se ejecuta `npm run test:analytics` para confirmarlo; desde mi entorno no es posible.

## B. Google Search Console (unos 10 minutos)

1. Entra en **search.google.com/search-console** con la cuenta de Google que será la propietaria.
2. Toca **Añadir propiedad** y elige **Dominio**. Escribe `velixblue.com`, sin https ni barra.
3. Google te dará un registro **TXT** que empieza por `google-site-verification=`. Cópialo.
   - Si Google ofrece **verificar automáticamente con Cloudflare**, acepta: inicia sesión en Cloudflare y autoriza. Así no hace falta copiar nada.
4. Si no hay verificación automática:
   1. En otra pestaña, abre **dash.cloudflare.com**, toca el dominio **velixblue.com** y luego **DNS → Registros**.
   2. Toca **Añadir registro** y rellénalo así:
      - Tipo: **TXT**
      - Nombre: **@**
      - Contenido: el texto que copiaste
      - TTL: Automático
   3. Toca **Guardar**.
5. Vuelve a Search Console y toca **Verificar**. Si falla, espera entre 10 y 30 minutos y vuelve a intentarlo.
6. Ya verificado, ve a **Sitemaps** (en el menú, dentro de Indexación). Escribe `sitemap.xml` y toca **Enviar**.
7. **Después del despliegue del PR #21:**
   1. en **Inspección de URLs**, pega `https://velixblue.com/rendimiento/` y toca **Solicitar indexación**;
   2. repite con `/tecnologia/` y con la portada.
8. Para que yo pueda leer los datos más adelante, añade a una persona en **Ajustes → Usuarios y permisos** con permiso **Restringido**. No hace falta darme acceso a mí: basta con que me pases las capturas o el informe exportado.

## Qué no hay que hacer

- No hace falta instalar Google Analytics ni ningún plugin.
- No hace falta pagar nada: Web Analytics y Search Console son gratuitos.
- No cambies los registros DNS que ya existen. Solo hay que **añadir** el TXT.
