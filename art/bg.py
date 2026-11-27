"""Genera i 10 sfondi dei livelli come SVG (1080x2160)."""
import math
import random

W, H = 1080, 2160


def svg(defs, body):
    return (f'<svg xmlns="http://www.w3.org/2000/svg" width="{W}" height="{H}" '
            f'viewBox="0 0 {W} {H}"><defs>{defs}</defs>{body}</svg>')


def lin(id_, stops, x1=0, y1=0, x2=0, y2=1):
    s = ''.join(f'<stop offset="{o}" stop-color="{c}"/>' for o, c in stops)
    return f'<linearGradient id="{id_}" x1="{x1}" y1="{y1}" x2="{x2}" y2="{y2}">{s}</linearGradient>'


def rad(id_, stops):
    s = ''.join(f'<stop offset="{o}" stop-color="{c}" stop-opacity="{a}"/>' for o, c, a in stops)
    return f'<radialGradient id="{id_}">{s}</radialGradient>'


def hills(y, amp, n, color, seed, wl=1.0, op=1.0):
    """Profilo collinare morbido che riempie fino in fondo."""
    r = random.Random(seed)
    phases = [r.uniform(0, 6.28) for _ in range(3)]
    pts = []
    for i in range(0, W + 21, 20):
        t = i / W
        v = (math.sin(t * 6.28 * n * wl + phases[0]) * 0.6 +
             math.sin(t * 6.28 * n * 2.3 * wl + phases[1]) * 0.3 +
             math.sin(t * 6.28 * n * 4.1 * wl + phases[2]) * 0.1)
        pts.append(f'{i},{y - v * amp:.1f}')
    return (f'<polygon points="0,{H} ' + ' '.join(pts) + f' {W},{H}" fill="{color}" '
            f'opacity="{op}"/>')


def cloud(x, y, s, color='#ffffff', op=0.9):
    return (f'<g fill="{color}" opacity="{op}">'
            f'<ellipse cx="{x}" cy="{y}" rx="{90*s}" ry="{34*s}"/>'
            f'<circle cx="{x-35*s}" cy="{y-20*s}" r="{38*s}"/>'
            f'<circle cx="{x+20*s}" cy="{y-34*s}" r="{48*s}"/></g>')


def stars(n, seed, ymax, color='#ffffff'):
    r = random.Random(seed)
    out = []
    for _ in range(n):
        x, y = r.uniform(0, W), r.uniform(0, ymax)
        rr = r.choice([1.5, 2, 2.5, 3.5])
        out.append(f'<circle cx="{x:.0f}" cy="{y:.0f}" r="{rr}" fill="{color}" '
                   f'opacity="{r.uniform(0.4, 1):.2f}"/>')
    return ''.join(out)


# ---------------------------------------------------------------- 1 spiaggia
def palm(x, y, h, lean, s=1.0):
    tx, ty = x + lean, y - h
    trunk = (f'<path d="M{x-14*s},{y} Q{x+lean*0.3},{y-h*0.5} {tx-6*s},{ty} '
             f'L{tx+6*s},{ty} Q{x+lean*0.3+22*s},{y-h*0.5} {x+14*s},{y} Z" fill="#8d6e63"/>')
    rings = ''.join(
        f'<path d="M{x + lean*(k/8)**1.4 - 12*s},{y - h*k/8} q12,-6 24,0" stroke="#6d4c41" '
        f'stroke-width="{3*s}" fill="none"/>' for k in range(1, 8))
    leaves = ''
    for ang, ln in [(-160, 190), (-125, 170), (-60, 175), (-20, 190), (-95, 140), (15, 150), (-195, 150)]:
        a = math.radians(ang)
        ex, ey = tx + math.cos(a) * ln * s, ty + math.sin(a) * ln * s + 60 * s
        cx, cy = tx + math.cos(a) * ln * 0.5 * s, ty + math.sin(a) * ln * 0.5 * s - 50 * s
        # foglia larga: due curve con controllo spostato in perpendicolare
        dx, dy = ex - tx, ey - ty
        ln2 = math.hypot(dx, dy) or 1
        nx, ny = -dy / ln2 * 42 * s, dx / ln2 * 42 * s
        leaves += (f'<path d="M{tx},{ty} Q{cx+nx},{cy+ny} {ex},{ey} Q{cx-nx*0.6},{cy-ny*0.6} {tx},{ty}" '
                   f'fill="#2e7d32"/>'
                   f'<path d="M{tx},{ty} Q{cx+nx*0.2},{cy+ny*0.2} {ex},{ey}" stroke="#66bb6a" '
                   f'stroke-width="{4*s}" fill="none"/>')
    coco = ''.join(f'<circle cx="{tx+dx*s}" cy="{ty+12*s}" r="{11*s}" fill="#5d4037"/>' for dx in (-12, 6, 0))
    return trunk + rings + leaves + coco


def bg_beach():
    d = lin('sky', [(0, '#4fc3f7'), (0.55, '#b3e5fc'), (1, '#fff3e0')]) + \
        lin('sea', [(0, '#29b6f6'), (1, '#00838f')]) + \
        rad('sun', [(0, '#fff59d', 1), (0.45, '#ffee58', 0.9), (1, '#ffee58', 0)])
    b = f'<rect width="{W}" height="{H}" fill="url(#sky)"/>'
    b += f'<circle cx="800" cy="360" r="260" fill="url(#sun)"/><circle cx="800" cy="360" r="95" fill="#fff9c4"/>'
    b += cloud(220, 260, 1.3) + cloud(560, 520, 0.9, op=0.8) + cloud(930, 760, 1.1, op=0.7)
    b += f'<rect y="1180" width="{W}" height="{H-1180}" fill="url(#sea)"/>'
    for i, y in enumerate(range(1220, 1640, 70)):
        b += (f'<path d="M0,{y} ' + ' '.join(f'q45,-14 90,0 t90,0' for _ in range(7)) +
              f'" stroke="#e1f5fe" stroke-width="5" fill="none" opacity="{0.55 - i*0.07:.2f}"/>')
    b += f'<path d="M0,1700 C300,1620 700,1660 {W},1590 L{W},{H} L0,{H} Z" fill="#ffe0b2"/>'
    b += f'<path d="M0,1700 C300,1620 700,1660 {W},1590" stroke="#ffffff" stroke-width="18" fill="none" opacity="0.7"/>'
    b += f'<path d="M0,1860 C350,1800 700,1840 {W},1760 L{W},{H} L0,{H} Z" fill="#ffcc80"/>'
    b += palm(120, 2080, 720, 120, 1.15) + palm(950, 2120, 560, -110, 0.95)
    for x, y in [(420, 1990), (700, 2050), (560, 1930)]:
        b += f'<path d="M{x},{y} l14,-8 l14,8 l-14,8z" fill="#f48fb1" opacity="0.8"/>'
    return svg(d, b)


# ---------------------------------------------------------------- 2 città pixel
def bg_pixel_city():
    P = 24
    d = lin('sky', [(0, '#4a148c'), (0.45, '#d81b60'), (0.75, '#ff8a65'), (1, '#ffcc80')])
    b = f'<rect width="{W}" height="{H}" fill="url(#sky)"/>'
    # sole pixel
    cx, cy, R = 540, 1250, 230
    for y in range(cy - R, cy + 1, P):
        for x in range(cx - R, cx + R, P):
            if (x + P/2 - cx) ** 2 + (y + P/2 - cy) ** 2 < R * R:
                band = ((cy - y) // P) % 4 == 3 and y > cy - R * 0.6
                if not band:
                    b += f'<rect x="{x}" y="{y}" width="{P}" height="{P}" fill="#ffe082"/>'
    r = random.Random(7)
    b += ''.join(f'<rect x="{r.randrange(0, W, P)}" y="{r.randrange(0, 700, P)}" width="{P//2*1}" '
                 f'height="{P//2}" fill="#fff" opacity="0.8"/>' for _ in range(45))
    # nuvole pixel
    for (x, y, w) in [(120, 520, 8), (700, 380, 10), (380, 860, 7)]:
        b += f'<rect x="{x}" y="{y}" width="{w*P}" height="{P}" fill="#f8bbd0" opacity="0.8"/>'
        b += f'<rect x="{x+2*P}" y="{y-P}" width="{(w-4)*P}" height="{P}" fill="#f8bbd0" opacity="0.8"/>'
    # due file di palazzi
    for layer, (base, col, win, hmin, hmax) in enumerate([
            (1500, '#6a1b9a', '#ce93d8', 6, 16), (1700, '#311b92', '#ffd54f', 8, 26)]):
        x = -P * 2
        while x < W:
            bw = r.choice([4, 5, 6, 7]) * P
            bh = r.randint(hmin, hmax) * P
            top = base - bh + layer * 260
            b += f'<rect x="{x}" y="{top}" width="{bw}" height="{H-top}" fill="{col}"/>'
            if r.random() < 0.3:
                b += f'<rect x="{x+bw//2-P//2}" y="{top-3*P}" width="{P//2}" height="{3*P}" fill="{col}"/>'
            for wy in range(top + P, min(H, top + bh + 400), P * 2):
                for wx in range(x + P, x + bw - P, P * 2):
                    if r.random() < 0.55:
                        b += f'<rect x="{wx}" y="{wy}" width="{P}" height="{P}" fill="{win}" opacity="0.85"/>'
            x += bw + r.choice([0, P])
    b += f'<rect y="{H-160}" width="{W}" height="160" fill="#1a0f3c"/>'
    for x in range(0, W, P * 4):
        b += f'<rect x="{x}" y="{H-90}" width="{P*2}" height="{P//2}" fill="#ffd54f" opacity="0.7"/>'
    return svg(d, b)


# ---------------------------------------------------------------- 3 montagne e lago
def pine(x, y, h, col):
    w = h * 0.42
    return (f'<rect x="{x-5}" y="{y-h*0.15}" width="10" height="{h*0.15}" fill="#4e342e"/>'
            f'<polygon points="{x},{y-h} {x-w*0.6},{y-h*0.45} {x+w*0.6},{y-h*0.45}" fill="{col}"/>'
            f'<polygon points="{x},{y-h*0.75} {x-w},{y-h*0.12} {x+w},{y-h*0.12}" fill="{col}"/>')


def bg_mountains():
    d = lin('sky', [(0, '#81d4fa'), (1, '#e1f5fe')]) + lin('lake', [(0, '#4fc3f7'), (1, '#0277bd')])
    b = f'<rect width="{W}" height="{H}" fill="url(#sky)"/>'
    b += cloud(250, 300, 1.2) + cloud(820, 470, 1.0, op=0.85)
    peaks = [(-100, 1350, 260, 620), (330, 1350, 600, 760), (760, 1350, 1250, 560)]
    for x0, yb, x1, ht in peaks:
        px = (x0 + x1) / 2
        b += f'<polygon points="{x0},{yb} {px},{yb-ht} {x1},{yb}" fill="#90a4ae"/>'
        b += f'<polygon points="{px},{yb-ht} {x1},{yb} {px+40},{yb}" fill="#78909c"/>'
        sc = ht * 0.28
        b += (f'<polygon points="{px},{yb-ht} {px-sc*0.62},{yb-ht+sc} {px-sc*0.25},{yb-ht+sc*0.8} '
              f'{px},{yb-ht+sc*1.05} {px+sc*0.3},{yb-ht+sc*0.8} {px+sc*0.62},{yb-ht+sc}" fill="#ffffff"/>')
    b += hills(1360, 30, 2, '#66bb6a', 3)
    b += f'<rect y="1450" width="{W}" height="{H-1450}" fill="url(#lake)"/>'
    for y in range(1500, 1800, 60):
        b += f'<rect x="{(y*37)%700}" y="{y}" width="{200+(y%3)*60}" height="5" rx="2" fill="#e1f5fe" opacity="0.5"/>'
    b += hills(1880, 40, 1.5, '#43a047', 11)
    r = random.Random(4)
    for i in range(16):
        x = r.uniform(-20, W + 20)
        b += pine(x, 2000 + r.uniform(0, 160), r.uniform(220, 380), r.choice(['#1b5e20', '#2e7d32', '#33691e']))
    return svg(d, b)


# ---------------------------------------------------------------- 4 colline toscane
def cypress(x, y, h):
    return (f'<path d="M{x},{y-h} C{x+h*0.12},{y-h*0.6} {x+h*0.11},{y-h*0.1} {x},{y} '
            f'C{x-h*0.11},{y-h*0.1} {x-h*0.12},{y-h*0.6} {x},{y-h} Z" fill="#33572a"/>')


def bg_tuscany():
    d = lin('sky', [(0, '#ffb74d'), (0.5, '#ffe0b2'), (1, '#fff8e1')]) + \
        rad('sun', [(0, '#fff3e0', 1), (1, '#ffe0b2', 0)])
    b = f'<rect width="{W}" height="{H}" fill="url(#sky)"/>'
    b += f'<circle cx="300" cy="700" r="380" fill="url(#sun)"/><circle cx="300" cy="700" r="110" fill="#fffde7"/>'
    b += cloud(780, 330, 1.1, '#fff8e1', 0.8)
    cols = ['#c5e1a5', '#aed581', '#dce775', '#9ccc65', '#cddc39', '#8bc34a']
    for i, y in enumerate(range(1250, 2200, 160)):
        b += hills(y, 70 - i * 4, 0.8 + i * 0.15, cols[i % len(cols)], 20 + i)
        if i in (1, 3):
            for k in range(6):
                x = 80 + k * 70 + i * 120
                b += cypress(x % W, y + 40 - math.sin(x / 100) * 20, 150 - i * 10)
    b += (f'<g transform="translate(720,1330)"><rect width="150" height="90" fill="#ffccbc"/>'
          f'<polygon points="-15,0 75,-55 165,0" fill="#d84315"/><rect x="25" y="25" width="25" height="30" fill="#6d4c41"/>'
          f'<rect x="95" y="25" width="25" height="30" fill="#6d4c41"/></g>')
    for k in range(5):
        b += cypress(890 + k * 40, 1430, 190)
    # filari
    for i in range(14):
        b += f'<path d="M{-100+i*90},{H} Q{300+i*40},1900 {640+i*25},1820" stroke="#7cb342" stroke-width="10" fill="none" opacity="0.6"/>'
    return svg(d, b)


# ---------------------------------------------------------------- 5 deserto
def cactus(x, y, h):
    w = h * 0.16
    return (f'<g fill="#43a047"><rect x="{x-w/2}" y="{y-h}" width="{w}" height="{h}" rx="{w/2}"/>'
            f'<rect x="{x-w*2}" y="{y-h*0.65}" width="{w*0.8}" height="{h*0.35}" rx="{w*0.4}"/>'
            f'<rect x="{x-w*2}" y="{y-h*0.38}" width="{w*1.8}" height="{w*0.8}" rx="{w*0.4}"/>'
            f'<rect x="{x+w*1.2}" y="{y-h*0.8}" width="{w*0.8}" height="{h*0.4}" rx="{w*0.4}"/>'
            f'<rect x="{x}" y="{y-h*0.48}" width="{w*1.9}" height="{w*0.8}" rx="{w*0.4}"/></g>')


def bg_desert():
    d = lin('sky', [(0, '#ff7043'), (0.5, '#ffab91'), (1, '#ffe0b2')])
    b = f'<rect width="{W}" height="{H}" fill="url(#sky)"/>'
    b += f'<circle cx="540" cy="900" r="300" fill="#ffe082" opacity="0.35"/><circle cx="540" cy="900" r="200" fill="#ffecb3"/>'
    for y in (820, 880, 940):
        b += f'<rect x="300" y="{y}" width="480" height="14" fill="#ffab91" opacity="0.8"/>'
    b += f'<path d="M0,1150 L120,1080 L200,1080 L260,1150 Z M760,1150 L860,1040 L960,1040 L1080,1150Z" fill="#e57373" opacity="0.7"/>'
    b += f'<rect y="1140" width="{W}" height="40" fill="#e57373" opacity="0.6"/>'
    cols = ['#ffcc80', '#ffb74d', '#ffa726', '#fb8c00']
    for i, y in enumerate([1200, 1420, 1680, 1950]):
        b += hills(y, 90, 0.6 + i * 0.2, cols[i], 40 + i, op=1)
    b += cactus(180, 1830, 330) + cactus(880, 1720, 260) + cactus(640, 2080, 200)
    for k in range(3):
        b += f'<path d="M{200+k*60},{420+k*40} q20,-20 40,0 q20,-20 40,0" stroke="#5d4037" stroke-width="5" fill="none"/>'
    return svg(d, b)


# ---------------------------------------------------------------- 6 fondale marino
def fish(x, y, s, col, flip=False):
    t = f'translate({x},{y}) scale({-s if flip else s},{s})'
    return (f'<g transform="{t}"><ellipse cx="0" cy="0" rx="40" ry="22" fill="{col}"/>'
            f'<polygon points="35,0 65,-20 65,20" fill="{col}"/><circle cx="-22" cy="-5" r="5" fill="#fff"/>'
            f'<circle cx="-23" cy="-5" r="2.5" fill="#263238"/></g>')


def bg_underwater():
    d = lin('sea', [(0, '#4dd0e1'), (0.5, '#0097a7'), (1, '#004d61')]) + \
        lin('ray', [(0, '#ffffff'), (1, '#ffffff')])
    b = f'<rect width="{W}" height="{H}" fill="url(#sea)"/>'
    for x in (100, 380, 650, 900):
        b += f'<polygon points="{x},0 {x+120},0 {x+340},1500 {x+120},1500" fill="#e0f7fa" opacity="0.10"/>'
    r = random.Random(9)
    for _ in range(60):
        x, y, rr = r.uniform(0, W), r.uniform(0, H), r.uniform(5, 18)
        b += f'<circle cx="{x:.0f}" cy="{y:.0f}" r="{rr:.0f}" fill="none" stroke="#e0f7fa" stroke-width="3" opacity="0.5"/>'
    b += fish(200, 520, 1.3, '#ffb74d') + fish(820, 760, 1.0, '#f06292', True) + \
         fish(330, 1600, 0.9, '#fff176', True) + fish(900, 1480, 1.2, '#4fc3f7')
    b += hills(1900, 50, 1, '#ffe0b2', 51)
    b += hills(2000, 30, 1.6, '#ffcc80', 52)
    for i in range(12):
        x = 40 + i * 92 + r.uniform(-20, 20)
        h = r.uniform(250, 480)
        col = r.choice(['#26a69a', '#66bb6a', '#00897b'])
        b += (f'<path d="M{x},{H-120} q-40,-{h*0.25} 0,-{h*0.5} q40,-{h*0.25} 0,-{h*0.5}" '
              f'stroke="{col}" stroke-width="18" fill="none" stroke-linecap="round"/>')
    for x, col in [(220, '#ff8a65'), (560, '#f48fb1'), (860, '#ba68c8')]:
        for a in (-40, -15, 10, 35):
            ex = x + math.sin(math.radians(a)) * 170
            ey = 2000 - math.cos(math.radians(a)) * 170
            b += f'<line x1="{x}" y1="2010" x2="{ex:.0f}" y2="{ey:.0f}" stroke="{col}" stroke-width="22" stroke-linecap="round"/>'
            b += f'<circle cx="{ex:.0f}" cy="{ey:.0f}" r="20" fill="{col}"/>'
    b += f'<g transform="translate(700,2080)"><polygon points="0,-40 12,-12 42,-12 18,6 27,36 0,18 -27,36 -18,6 -42,-12 -12,-12" fill="#ffca28"/></g>'
    return svg(d, b)


# ---------------------------------------------------------------- 7 bosco autunnale
def round_tree(x, y, h, col):
    return (f'<rect x="{x-10}" y="{y-h*0.45}" width="20" height="{h*0.45}" fill="#5d4037"/>'
            f'<circle cx="{x}" cy="{y-h*0.65}" r="{h*0.3}" fill="{col}"/>'
            f'<circle cx="{x-h*0.18}" cy="{y-h*0.5}" r="{h*0.2}" fill="{col}"/>'
            f'<circle cx="{x+h*0.18}" cy="{y-h*0.52}" r="{h*0.2}" fill="{col}"/>')


def bg_autumn():
    d = lin('sky', [(0, '#ffcc80'), (1, '#fff3e0')])
    b = f'<rect width="{W}" height="{H}" fill="url(#sky)"/>'
    b += cloud(260, 380, 1.1, '#fff8e1') + cloud(800, 260, 0.9, '#fff8e1')
    b += hills(1300, 60, 0.8, '#d7ccc8', 61)
    r = random.Random(12)
    cols = ['#ef6c00', '#f9a825', '#d84315', '#ff8f00', '#c62828', '#fbc02d']
    for x in range(-40, W + 60, 85):
        b += round_tree(x + r.uniform(-20, 20), 1420, r.uniform(260, 360), r.choice(cols))
    b += hills(1480, 30, 1.2, '#a1887f', 62)
    b += hills(1700, 45, 1, '#bcaaa4', 63)
    for x in range(-60, W + 80, 150):
        b += round_tree(x + r.uniform(-30, 30), 2080 + r.uniform(0, 60), r.uniform(420, 560), r.choice(cols))
    for _ in range(40):
        x, y = r.uniform(0, W), r.uniform(200, 2100)
        rot = r.uniform(0, 360)
        b += (f'<ellipse cx="{x:.0f}" cy="{y:.0f}" rx="14" ry="7" fill="{r.choice(cols)}" '
              f'transform="rotate({rot:.0f} {x:.0f} {y:.0f})" opacity="0.8"/>')
    return svg(d, b)


# ---------------------------------------------------------------- 8 giardino dei ciliegi
def sakura_branch(x, y, s, flip):
    t = f'translate({x},{y}) scale({-s if flip else s},{s})'
    r = random.Random(int(x + y))
    br = ('<path d="M0,0 C120,40 220,20 360,110 M150,40 C200,-30 260,-50 330,-40 '
          'M260,70 C300,150 280,220 330,280" stroke="#5d4037" stroke-width="16" fill="none" stroke-linecap="round"/>')
    fl = ''
    for _ in range(45):
        px, py = r.uniform(40, 380), r.uniform(-70, 300)
        fl += f'<circle cx="{px:.0f}" cy="{py:.0f}" r="{r.uniform(14, 26):.0f}" fill="{r.choice(["#f8bbd0", "#f48fb1", "#fce4ec"])}"/>'
    return f'<g transform="{t}">{br}{fl}</g>'


def bg_sakura():
    d = lin('sky', [(0, '#f8bbd0'), (0.6, '#fce4ec'), (1, '#fff8e1')])
    b = f'<rect width="{W}" height="{H}" fill="url(#sky)"/>'
    b += f'<circle cx="760" cy="650" r="170" fill="#ef5350" opacity="0.85"/>'
    b += f'<polygon points="80,1450 540,880 1000,1450" fill="#b0bec5"/>'
    b += f'<polygon points="540,880 440,1005 490,990 540,1040 590,990 640,1005" fill="#ffffff"/>'
    b += hills(1440, 25, 1.2, '#c5e1a5', 81)
    # pagoda semplice
    b += '<g transform="translate(190,1500)" fill="#c62828">'
    for i, w in enumerate([160, 130, 100]):
        y = -i * 85
        b += f'<rect x="{-w/2+15}" y="{y-60}" width="{w-30}" height="60" fill="#ef9a9a"/>'
        b += f'<polygon points="{-w/2-20},{y-55} {w/2+20},{y-55} {w/2-10},{y-85} {-w/2+10},{y-85}"/>'
    b += '<rect x="-4" y="-330" width="8" height="70"/></g>'
    b += hills(1700, 40, 1, '#aed581', 82) + hills(1950, 30, 1.4, '#9ccc65', 83)
    b += f'<path d="M300,{H} C420,1950 700,1900 1080,1880 L1080,{H} Z" fill="#81d4fa" opacity="0.6"/>'
    b += sakura_branch(-30, 150, 1.4, False) + sakura_branch(W + 30, 1650, 1.2, True)
    r = random.Random(5)
    for _ in range(45):
        x, y = r.uniform(0, W), r.uniform(0, H)
        b += f'<ellipse cx="{x:.0f}" cy="{y:.0f}" rx="10" ry="6" fill="#f48fb1" opacity="0.7" transform="rotate({r.uniform(0,180):.0f} {x:.0f} {y:.0f})"/>'
    return svg(d, b)


# ---------------------------------------------------------------- 9 spazio
def bg_space():
    d = lin('sky', [(0, '#1a237e'), (0.5, '#311b92'), (1, '#4a148c')]) + \
        rad('neb', [(0, '#f06292', 0.45), (1, '#f06292', 0)]) + \
        rad('neb2', [(0, '#4fc3f7', 0.4), (1, '#4fc3f7', 0)]) + \
        lin('pl', [(0, '#ffb74d'), (1, '#e65100')], 0, 0, 1, 1) + \
        lin('pl2', [(0, '#80deea'), (1, '#00838f')], 0, 0, 1, 1)
    b = f'<rect width="{W}" height="{H}" fill="url(#sky)"/>'
    b += f'<circle cx="250" cy="700" r="500" fill="url(#neb)"/><circle cx="850" cy="1500" r="550" fill="url(#neb2)"/>'
    b += stars(260, 91, H)
    b += f'<circle cx="820" cy="420" r="170" fill="url(#pl)"/>'
    b += f'<ellipse cx="820" cy="420" rx="290" ry="55" fill="none" stroke="#ffe0b2" stroke-width="16" opacity="0.8" transform="rotate(-18 820 420)"/>'
    b += f'<path d="M640,460 A170,170 0 0,0 1000,380" fill="none" stroke="#e65100" stroke-width="10" opacity="0.3"/>'
    b += f'<circle cx="170" cy="1900" r="300" fill="url(#pl2)"/>'
    for (x, y, rr) in [(110, 1820, 40), (260, 2000, 55), (60, 2050, 25)]:
        b += f'<circle cx="{x}" cy="{y}" r="{rr}" fill="#006064" opacity="0.35"/>'
    b += f'<circle cx="250" cy="300" r="40" fill="#e0e0e0"/><circle cx="238" cy="290" r="9" fill="#bdbdbd"/>'
    # stella cadente
    b += f'<line x1="600" y1="1000" x2="900" y2="880" stroke="#ffffff" stroke-width="4" opacity="0.6" stroke-linecap="round"/>'
    b += f'<circle cx="900" cy="880" r="7" fill="#fff"/>'
    # razzo
    b += ('<g transform="translate(870,1850) rotate(30)"><path d="M0,-90 C30,-60 30,0 22,40 L-22,40 C-30,0 -30,-60 0,-90Z" fill="#eceff1"/>'
          '<circle cx="0" cy="-25" r="14" fill="#4fc3f7" stroke="#90a4ae" stroke-width="4"/>'
          '<polygon points="-22,10 -45,50 -22,40" fill="#ef5350"/><polygon points="22,10 45,50 22,40" fill="#ef5350"/>'
          '<polygon points="-14,42 0,95 14,42" fill="#ffb300"/></g>')
    return svg(d, b)


# ---------------------------------------------------------------- 10 aurora boreale
def bg_aurora():
    d = lin('sky', [(0, '#0d1b3e'), (0.6, '#1a3a5c'), (1, '#2c5f7c')]) + \
        lin('au1', [(0, '#69f0ae'), (1, '#69f0ae')], 0, 0, 0, 1) + \
        lin('auf', [(0, '#00e5ff'), (0.5, '#69f0ae'), (1, '#b388ff')], 0, 0, 1, 0) + \
        '<filter id="blur"><feGaussianBlur stdDeviation="28"/></filter>'
    b = f'<rect width="{W}" height="{H}" fill="url(#sky)"/>'
    b += stars(180, 101, 1500)
    b += (f'<g filter="url(#blur)" opacity="0.75">'
          f'<path d="M-100,700 C200,300 500,900 800,450 S1150,500 1200,300 L1200,520 C1000,700 850,650 800,700 S300,1100 -100,950Z" fill="url(#auf)"/>'
          f'<path d="M-100,1050 C250,800 600,1200 1200,850 L1200,980 C700,1300 300,950 -100,1180Z" fill="#b388ff" opacity="0.6"/>'
          f'</g>')
    b += f'<circle cx="200" cy="300" r="70" fill="#fffde7"/><circle cx="228" cy="285" r="62" fill="#0d1b3e"/>'
    for x0, x1, ht in [(-100, 500, 450), (300, 900, 600), (650, 1200, 420)]:
        px = (x0 + x1) / 2
        b += f'<polygon points="{x0},1600 {px},{1600-ht} {x1},1600" fill="#cfd8dc"/>'
        b += f'<polygon points="{px},{1600-ht} {x1},1600 {px+60},1600" fill="#90a4ae"/>'
    b += hills(1650, 25, 1, '#e3f2fd', 102)
    b += f'<rect y="1700" width="{W}" height="200" fill="#1e3d59"/>'
    b += f'<path d="M-50,1900 C300,1820 700,1860 1150,1800 L1150,{H} L-50,{H} Z" fill="#eceff1"/>'
    r = random.Random(3)
    for i in range(10):
        b += pine(r.uniform(0, W), 2050 + r.uniform(0, 110), r.uniform(220, 340), '#1b3a2f')
    # baita
    b += ('<g transform="translate(560,1980)"><rect x="-80" y="-90" width="160" height="90" fill="#6d4c41"/>'
          '<polygon points="-105,-85 0,-170 105,-85" fill="#eceff1"/><rect x="-25" y="-60" width="50" height="40" fill="#ffd54f"/></g>')
    return svg(d, b)


SCENES = [
    ('liv01_spiaggia', bg_beach),
    ('liv02_citta_pixel', bg_pixel_city),
    ('liv03_montagne', bg_mountains),
    ('liv04_toscana', bg_tuscany),
    ('liv05_deserto', bg_desert),
    ('liv06_fondale', bg_underwater),
    ('liv07_autunno', bg_autumn),
    ('liv08_ciliegi', bg_sakura),
    ('liv09_spazio', bg_space),
    ('liv10_aurora', bg_aurora),
]

if __name__ == '__main__':
    import os
    import sys
    out = sys.argv[1]
    os.makedirs(out, exist_ok=True)
    for name, fn in SCENES:
        with open(os.path.join(out, name + '.svg'), 'w') as f:
            f.write(fn())
    print('ok', len(SCENES))
