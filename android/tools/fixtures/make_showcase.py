"""Imágenes de muestra para las capturas de la app (1200×900), con metadatos reales.

- paisaje.jpg: foto con GPS, dispositivo, número de serie, fecha y autor.
- arte-ia.png: ilustración con parámetros de generación IA y aviso IPTC.
- credencial-ia.jpg: imagen firmada con C2PA (certificado de prueba) como generada por IA.
Uso: python make_showcase.py OUT_DIR CERTS_DIR
"""
import io, json, math, sys, pathlib
from PIL import Image, ImageDraw, ImageFilter
from PIL.PngImagePlugin import PngInfo
import c2pa

out = pathlib.Path(sys.argv[1]); out.mkdir(parents=True, exist_ok=True)
certs = pathlib.Path(sys.argv[2])
W, H = 1200, 900

def landscape(sky_top, sky_bottom, sun, layers):
    img = Image.new('RGB', (W, H))
    d = ImageDraw.Draw(img)
    for y in range(H):
        t = y / H
        d.line([(0, y), (W, y)], fill=tuple(int(a + (b - a) * t) for a, b in zip(sky_top, sky_bottom)))
    d.ellipse([W * 0.68, H * 0.18, W * 0.68 + 160, H * 0.18 + 160], fill=sun)
    for i, (color, base, amp, freq) in enumerate(layers):
        pts = [(0, H)]
        for x in range(0, W + 20, 20):
            y = base + amp * math.sin(x / freq + i * 1.7) + amp * 0.5 * math.sin(x / (freq / 2.3) + i)
            pts.append((x, y))
        pts.append((W, H))
        d.polygon(pts, fill=color)
    return img.filter(ImageFilter.GaussianBlur(1.2))

def exif():
    e = Image.Exif()
    e[0x010f] = 'Google'; e[0x0110] = 'Pixel 9 Pro'; e[0x0112] = 1
    e[0x013b] = 'Ana Pérez'.encode('latin-1'); e[0x8298] = '© 2026 Blue Lab Studios'.encode('latin-1'); e[0x0131] = 'HDR+ 1.0'
    ex = e.get_ifd(0x8769); ex[0x9003] = '2026:12:01 17:42:10'; ex[0xa431] = '2A1B3C4D5E'
    gps = e.get_ifd(0x8825)
    gps[1] = 'N'; gps[2] = (8.0, 58.0, 59.52); gps[3] = 'W'; gps[4] = (79.0, 31.0, 9.84); gps[5] = b'\x00'; gps[6] = 12.0
    return e

XMP = ('<x:xmpmeta xmlns:x="adobe:ns:meta/"><rdf:RDF xmlns:rdf="http://www.w3.org/1999/02/22-rdf-syntax-ns#">'
       '<rdf:Description rdf:about="" xmlns:dc="http://purl.org/dc/elements/1.1/" xmlns:xmp="http://ns.adobe.com/xap/1.0/" '
       'xmlns:Iptc4xmpExt="http://iptc.org/std/Iptc4xmpExt/2008-02-29/" xmp:CreatorTool="Estudio de ilustración IA" '
       'Iptc4xmpExt:DigitalSourceType="http://cv.iptc.org/newscodes/digitalsourcetype/trainedAlgorithmicMedia">'
       '<dc:creator><rdf:Seq><rdf:li>Blue Lab Studios</rdf:li></rdf:Seq></dc:creator>'
       '<dc:rights><rdf:Alt><rdf:li xml:lang="x-default">© 2026 Blue Lab Studios</rdf:li></rdf:Alt></dc:rights>'
       '</rdf:Description></rdf:RDF></x:xmpmeta>')

photo = landscape((52, 62, 104), (229, 154, 110), (255, 226, 176), [((96, 92, 128), 520, 60, 140), ((58, 58, 80), 640, 50, 110), ((28, 29, 38), 760, 35, 90)])
photo.save(out / 'paisaje.jpg', 'JPEG', quality=88, exif=exif())

art = landscape((30, 58, 110), (156, 194, 240), (255, 240, 200), [((60, 100, 170), 560, 70, 160), ((35, 70, 130), 680, 45, 120), ((18, 36, 72), 790, 30, 80)])
info = PngInfo()
info.add_text('parameters', 'montañas al atardecer, estilo acuarela, Steps: 28, Seed: 4021, Model: modelo-de-prueba')
info.add_itxt('XML:com.adobe.xmp', XMP)
art.save(out / 'arte-ia.png', 'PNG', pnginfo=info)

base = landscape((60, 30, 90), (240, 140, 120), (255, 210, 160), [((120, 70, 120), 540, 65, 150), ((70, 40, 80), 660, 45, 100), ((30, 18, 40), 780, 30, 70)])
buf = io.BytesIO(); base.save(buf, 'JPEG', quality=90)
manifest = {
    'claim_generator_info': [{'name': 'Estudio de ilustración IA', 'version': '2.1'}],
    'title': 'Atardecer generado',
    'assertions': [{'label': 'c2pa.actions', 'data': {'actions': [{'action': 'c2pa.created',
        'digitalSourceType': 'http://cv.iptc.org/newscodes/digitalsourcetype/trainedAlgorithmicMedia',
        'softwareAgent': {'name': 'Estudio de ilustración IA'}}]}}],
}
signer = c2pa.Signer.from_info(c2pa.C2paSignerInfo(b'es256', (certs / 'chain.pem').read_bytes(), (certs / 'leaf.pk8').read_bytes(), None))
dest = io.BytesIO()
c2pa.Builder(json.dumps(manifest)).sign(signer, 'image/jpeg', io.BytesIO(buf.getvalue()), dest)
(out / 'credencial-ia.jpg').write_bytes(dest.getvalue())
print(sorted(p.name for p in out.iterdir()))
