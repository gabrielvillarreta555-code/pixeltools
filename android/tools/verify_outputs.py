"""Verificación externa de las salidas del motor (engine/build/test-outputs).

1. Pillow decodifica cada salida y sus píxeles son idénticos a los del original.
2. c2pa-python (biblioteca oficial) informa del estado de la credencial.
Uso: python verify_outputs.py FIXTURES_DIR OUTPUTS_DIR
"""
import io, json, sys, pathlib
from PIL import Image
import c2pa

fixtures, outputs = map(pathlib.Path, sys.argv[1:3])
mime = {'.jpg': 'image/jpeg', '.png': 'image/png', '.webp': 'image/webp'}
ok = True
for out in sorted(outputs.iterdir()):
    prefix, _, original_name = out.name.partition('-')
    original = fixtures / original_name
    if not original.exists():
        original_name = out.name.split('-', 2)[-1]
        original = fixtures / original_name
    data = out.read_bytes()
    img = Image.open(io.BytesIO(data)); img.load()
    line = f'{out.name:38} decodifica {img.format} {img.size}'
    if original.exists() and prefix != 'minimal':
        a = Image.open(original).convert('RGBA').tobytes(); b = img.convert('RGBA').tobytes()
        same = a == b
        ok &= same
        line += ' | píxeles idénticos' if same else ' | PÍXELES DISTINTOS'
    try:
        j = json.loads(c2pa.Reader(mime[out.suffix], io.BytesIO(data)).json())
        codes = sorted({s['code'] for s in j.get('validation_status') or []})
        line += f" | C2PA {j.get('validation_state')} {codes}"
    except Exception as e:
        line += ' | sin credencial C2PA' if 'ManifestNotFound' in str(e) or 'JUMBF' in str(e) else f' | C2PA error {str(e)[:60]}'
    print(line)
print('RESULTADO:', 'correcto' if ok else 'FALLO')
sys.exit(0 if ok else 1)
