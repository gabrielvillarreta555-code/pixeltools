import { defineConfig } from 'vite';
// VLX-TOOLS-002: cada motor de Vélix Herramientas es una entrada propia que solo se carga en sus páginas.
// pdf-lib y Tesseract se importan de forma diferida y solo al usarlos.
const tools = ['imagen', 'recortar', 'pdf', 'ocr'];
export default defineConfig({
  build: {
    target: 'es2022',
    sourcemap: false,
    rollupOptions: {
      input: { index: 'index.html', ...Object.fromEntries(tools.map(name => [`herramienta-${name}`, `src/tools/${name}.ts`])) },
      // Nombres estables: «index-» es solo la entrada editorial; el resto de fragmentos lleva el prefijo «parte-».
      output: { chunkFileNames: 'assets/parte-[name]-[hash].js' },
    },
  },
  preview: { headers: { 'Cross-Origin-Opener-Policy': 'same-origin', 'Cross-Origin-Embedder-Policy': 'require-corp' } },
});
