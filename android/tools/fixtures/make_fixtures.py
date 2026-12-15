"""Genera imágenes de prueba reales (EXIF, GPS, XMP, IPTC IA) y versiones firmadas con C2PA.

Solo para pruebas: el certificado es de prueba, no es de confianza.
Uso: python make_fixtures.py OUT_DIR
"""
import io, json, sys, pathlib
from PIL import Image
import c2pa

out = pathlib.Path(sys.argv[1]); out.mkdir(parents=True, exist_ok=True)
certs = pathlib.Path(__file__).parent / 'certs'

def base_image():
    img = Image.new('RGB', (64, 48))
    px = img.load()
    for x in range(64):
        for y in range(48):
            px[x, y] = (x * 4, y * 5, 128)
    return img

def exif():
    e = Image.Exif()
    e[0x010f] = 'Google'; e[0x0110] = 'Pixel 9 Pro'; e[0x0112] = 6
    e[0x013b] = 'Ana Pérez'; e[0x8298] = '© 2026 Blue Lab Studios'; e[0x0131] = 'Prueba 1.0'
    e[0x0132] = '2026:12:01 10:20:30'
    ex = e.get_ifd(0x8769); ex[0x9003] = '2026:12:01 10:20:30'; ex[0xa431] = 'SN-123456'
    gps = e.get_ifd(0x8825)
    gps[1] = 'N'; gps[2] = (8.0, 58.0, 59.52); gps[3] = 'W'; gps[4] = (79.0, 31.0, 9.84)
    return e

XMP = ('<x:xmpmeta xmlns:x="adobe:ns:meta/"><rdf:RDF xmlns:rdf="http://www.w3.org/1999/02/22-rdf-syntax-ns#">'
       '<rdf:Description rdf:about="" xmlns:dc="http://purl.org/dc/elements/1.1/" '
       'xmlns:exif="http://ns.adobe.com/exif/1.0/" xmlns:xmp="http://ns.adobe.com/xap/1.0/" '
       'xmlns:Iptc4xmpExt="http://iptc.org/std/Iptc4xmpExt/2008-02-29/" '
       'xmlns:photoshop="http://ns.adobe.com/photoshop/1.0/" '
       'exif:GPSLatitude="8,58.992N" exif:GPSLongitude="79,31.164W" xmp:CreatorTool="Generador IA de prueba" '
       'Iptc4xmpExt:DigitalSourceType="http://cv.iptc.org/newscodes/digitalsourcetype/trainedAlgorithmicMedia" '
       'photoshop:City="Ciudad de Panamá">'
       '<dc:creator><rdf:Seq><rdf:li>Ana Pérez</rdf:li></rdf:Seq></dc:creator>'
       '<dc:rights><rdf:Alt><rdf:li xml:lang="x-default">© 2026 Blue Lab Studios</rdf:li></rdf:Alt></dc:rights>'
       '</rdf:Description></rdf:RDF></x:xmpmeta>')

def save(img, fmt, **kw):
    buf = io.BytesIO(); img.save(buf, fmt, **kw); return buf.getvalue()

from PIL.PngImagePlugin import PngInfo
png_info = PngInfo()
png_info.add_text('parameters', 'retrato de un gato astronauta, Steps: 30, Seed: 1234, Model: prueba')
png_info.add_text('Author', 'Ana Pérez')
png_info.add_itxt('XML:com.adobe.xmp', XMP)

files = {
    'photo.jpg': save(base_image(), 'JPEG', quality=90, exif=exif(), xmp=XMP.encode()),
    'photo.png': save(base_image(), 'PNG', exif=exif(), pnginfo=png_info),
    'photo.webp': save(base_image(), 'WEBP', quality=90, exif=exif(), xmp=XMP.encode()),
}
for name, data in files.items():
    (out / name).write_bytes(data)
e1 = exif(); e1[0x0112] = 1
rgba = base_image().convert('RGBA'); rgba.putpixel((0, 0), (0, 0, 0, 0))
e3 = exif(); e3[0x0112] = 3
extra = {
    'progressive.jpg': save(base_image(), 'JPEG', quality=85, progressive=True, exif=e1),
    'alpha-lossless.webp': save(rgba, 'WEBP', lossless=True, exif=e3),
    'plain.webp': save(base_image(), 'WEBP', quality=80),
    'plain.jpg': save(base_image(), 'JPEG', quality=80),
}
for name, data in extra.items():
    (out / name).write_bytes(data)

manifest = {
    'claim_generator_info': [{'name': 'Blue Pixel Studio pruebas', 'version': '0.1'}],
    'title': 'Imagen de prueba IA',
    'assertions': [
        {'label': 'c2pa.actions', 'data': {'actions': [{
            'action': 'c2pa.created',
            'digitalSourceType': 'http://cv.iptc.org/newscodes/digitalsourcetype/trainedAlgorithmicMedia',
            'softwareAgent': {'name': 'Generador IA de prueba'}}]}},
    ],
}
info = c2pa.C2paSignerInfo(b'es256', (certs / 'chain.pem').read_bytes(), (certs / 'leaf.pk8').read_bytes(), None)
mime = {'jpg': 'image/jpeg', 'png': 'image/png', 'webp': 'image/webp'}
report = {}
for name, data in files.items():
    ext = name.rsplit('.', 1)[1]
    signer = c2pa.Signer.from_info(info)
    builder = c2pa.Builder(json.dumps(manifest))
    dest = io.BytesIO()
    builder.sign(signer, mime[ext], io.BytesIO(data), dest)
    signed = dest.getvalue()
    target = out / f'c2pa-{name}'
    target.write_bytes(signed)
    reader = c2pa.Reader(mime[ext], io.BytesIO(signed))
    report[target.name] = json.loads(reader.json()).get('validation_state')
print(json.dumps(report, indent=1))
