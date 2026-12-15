# VLX-TOOLS-002: genera las imágenes de prueba de e2e/herramientas.mjs (Pillow). Datos ficticios.
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont
d = Path(__file__).parent
img = Image.new('RGB', (1200, 900), (40, 90, 160)); dr = ImageDraw.Draw(img)
for i in range(0, 1200, 40): dr.line([(i, 0), (1200 - i, 900)], fill=(i % 255, 180, 90), width=6)
exif = Image.Exif(); exif[0x010f] = 'Apple'; exif[0x0110] = 'iPhone 13'; exif[0x013b] = 'Ana Pérez'.encode('latin-1')  # Latin-1 a propósito: prueba la lectura L9
exif[0x8825] = {1: 'N', 2: (8.0, 58.0, 59.52), 3: 'W', 4: (79.0, 31.0, 9.84)}
img.save(d / 'foto-gps.jpg', quality=90, exif=exif)
t = Image.new('RGBA', (800, 600), (0, 0, 0, 0)); ImageDraw.Draw(t).ellipse([100, 100, 700, 500], fill=(255, 80, 40, 255))
t.save(d / 'logo.png'); t.save(d / 'logo.webp', lossless=True)
doc = Image.new('RGB', (1400, 400), 'white')
font = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf', 64)
ImageDraw.Draw(doc).text((60, 150), 'Hola desde Velix Herramientas', fill='black', font=font)
doc.save(d / 'texto.png')
