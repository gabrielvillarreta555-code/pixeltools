| API | chrome | chrome_android | edge | firefox | firefox_android | safari | safari_ios | samsunginternet_android | Nota |
|---|---|---|---|---|---|---|---|---|---|
| createImageBitmap imageOrientation | 52 | 52 | 79 | 93 | 93 | 15 | 15 | 6.0 | Con alternativa <img> |
| createImageBitmap resizeWidth | 54 | 54 | 79 | 98 | 98 | 15 | 15 | 6.0 | Imagen a PDF (backgroundInput), con alternativa |
| createImageBitmap | 50 | 50 | 79 | 42 | 42 | 15 | 15 | 5.0 | Con alternativa <img> |
| canvas.toBlob | 50 | 50 | 79 | 18 | 18 | 11 | 11 | 5.0 |  |
| imageSmoothingQuality | 54 | 54 | 79 | ✗ | ✗ | 9.1 | 9.3 | 6.0 | Opcional: si falta, se usa el suavizado por defecto |
| Blob.arrayBuffer | 76 | 76 | 79 | 69 | 79 | 14 | 14.5 | 12.0 |  |
| URL.createObjectURL | 19 | 25 | 12 | 19 | 19 | 6 | 6 | 1.5 |  |
| TextDecoder | 38 | 38 | 79 | 19 | 19 | 10.1 | 10.3 | 3.0 |  |
| TextDecoder fatal | 38 | 38 | 79 | 36 | 36 | 10.1 | 10.3 | 3.0 |  |
| AbortController | 66 | 66 | 16 | 57 | 57 | 12.1 | 12.2 | 9.0 |  |
| Element.setPointerCapture | 55 | 55 | 12 | 59 | 79 | 13 | 13 | 6.0 |  |
| Pointer events | 55 | 55 | 12 | 59 | 79 | 13 | 13 | 6.0 |  |
| Element.replaceChildren | 86 | 86 | 86 | 78 | 79 | 14 | 14 | 14.0 |  |
| Element.prepend | 54 | 54 | 17 | 49 | 49 | 10 | 10 | 6.0 |  |
| Element.closest | 41 | 41 | 15 | 35 | 35 | 6 | 9 | 4.0 |  |
| HTMLSelectElement.selectedOptions | 19 | 25 | 12 | 26 | 26 | 6 | 6 | 1.5 |  |
| HTMLElement.dataset | 7 | 18 | 12 | 6 | 6 | 5.1 | 5 | 1.0 |  |
| Clipboard.writeText | 66 | 66 | 79 | 63 | 63 | 13.1 | 13.4 | 9.0 | Con alternativa: selección manual del texto |
| Web Workers (OCR) | 2 | 18 | 12 | 3.5 | 4 | 4 | 5 | 1.0 |  |
| WebAssembly (OCR) | 57 | 57 | 16 | 52 | 52 | 11 | 11 | 7.0 | tesseract.js elige núcleo con o sin SIMD |
| import() dinámico | 63 | 63 | 79 | 67 | 67 | 11.1 | 11.3 | 8.0 |  |
| Módulos ES (<script type=module>) | 61 | 61 | 79 | 60 | 60 | 10.1 | 10.3 | 8.0 |  |
| CSS color-scheme | 81 | 81 | 81 | 96 | 96 | 13 | 13 | 13.0 |  |
| CSS accent-color | 93 | 93 (parcial) | 93 | 92 | 92 | 26.2 | 26.2 | 17.0 (parcial) | Cosmético |

Datos: @mdn/browser-compat-data 8.1.13 (2026-12-10T14:22:00.510Z).
