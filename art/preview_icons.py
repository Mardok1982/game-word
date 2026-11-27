"""Anteprima delle icone con le maschere dei launcher Android (cerchio, squircle, quadrato arrotondato)."""
import sys
from PIL import Image, ImageDraw, ImageFont

names = sys.argv[1:] or ['A', 'B', 'C', 'D']
CELL = 230
ICON = 170
font = ImageFont.truetype('/usr/share/fonts/truetype/google-fonts/Poppins-Bold.ttf', 34)
small = ImageFont.truetype('/usr/share/fonts/truetype/google-fonts/Poppins-Bold.ttf', 18)


def mask(kind, n):
    m = Image.new('L', (n * 4, n * 4), 0)
    d = ImageDraw.Draw(m)
    N = n * 4
    if kind == 'cerchio':
        d.ellipse([0, 0, N - 1, N - 1], fill=255)
    elif kind == 'squircle':
        import math
        pts = []
        for i in range(720):
            t = 2 * math.pi * i / 720
            c, s = math.cos(t), math.sin(t)
            x = (abs(c) ** (2 / 5)) * (1 if c >= 0 else -1)
            y = (abs(s) ** (2 / 5)) * (1 if s >= 0 else -1)
            pts.append((N / 2 + x * N / 2, N / 2 + y * N / 2))
        d.polygon(pts, fill=255)
    else:
        d.rounded_rectangle([0, 0, N - 1, N - 1], radius=N * 0.22, fill=255)
    return m.resize((n, n), Image.LANCZOS)


kinds = ['cerchio', 'squircle', 'quadrato']
sheet = Image.new('RGB', (CELL * len(kinds) + 90, CELL * len(names) + 50), '#F4F1FA')
d = ImageDraw.Draw(sheet)
for j, k in enumerate(kinds):
    d.text((90 + j * CELL + CELL / 2, 25), k, font=small, fill='#555', anchor='mm')
for i, n in enumerate(names):
    full = Image.open(f'icons/{n}_full.png').convert('RGBA')
    # Android mostra il 72/108 centrale del livello (le parti esterne sono margine per gli effetti)
    side = full.width
    crop = int(side * 18 / 108)
    vis = full.crop((crop, crop, side - crop, side - crop)).resize((ICON, ICON), Image.LANCZOS)
    d.text((45, 50 + i * CELL + CELL / 2), n, font=font, fill='#4527A0', anchor='mm')
    for j, k in enumerate(kinds):
        x = 90 + j * CELL + (CELL - ICON) // 2
        y = 50 + i * CELL + (CELL - ICON) // 2
        sh = Image.new('RGBA', (ICON, ICON), (0, 0, 0, 0))
        sh.paste((0, 0, 0, 60), (0, 0), mask(k, ICON))
        sheet.paste(Image.new('RGB', (ICON, ICON), '#C9C2DA'), (x + 3, y + 6), mask(k, ICON))
        sheet.paste(vis, (x, y), mask(k, ICON))
sheet.save('icons_sheet.png')
print('ok')
