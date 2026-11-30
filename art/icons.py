"""Proposte icona 3D a tutto campo (1024x1024).
Ogni proposta produce: full (sfondo+primo piano), bg (solo sfondo), fg (solo primo piano, trasparente).
Il contenuto importante sta nel cerchio sicuro centrale (66/108 del lato)."""
import math

S = 1024
FONT = "Poppins"


def wrap(defs, body):
    return (f'<svg xmlns="http://www.w3.org/2000/svg" width="{S}" height="{S}" viewBox="0 0 {S} {S}">'
            f'<defs>{defs}</defs>{body}</svg>')


COMMON_DEFS = '''
<filter id="drop" x="-30%" y="-30%" width="160%" height="170%">
  <feGaussianBlur in="SourceAlpha" stdDeviation="14"/><feOffset dy="22" result="b"/>
  <feComponentTransfer><feFuncA type="linear" slope="0.45"/></feComponentTransfer>
  <feMerge><feMergeNode/><feMergeNode in="SourceGraphic"/></feMerge>
</filter>
<filter id="soft" x="-20%" y="-20%" width="140%" height="140%"><feGaussianBlur stdDeviation="6"/></filter>
<linearGradient id="tileTop" x1="0" y1="0" x2="0" y2="1">
  <stop offset="0" stop-color="#FFFDF4"/><stop offset="1" stop-color="#FFE7B0"/></linearGradient>
<linearGradient id="tileSide" x1="0" y1="0" x2="0" y2="1">
  <stop offset="0" stop-color="#E9A24A"/><stop offset="1" stop-color="#B8641C"/></linearGradient>
<linearGradient id="gloss" x1="0" y1="0" x2="0" y2="1">
  <stop offset="0" stop-color="#FFFFFF" stop-opacity="0.95"/><stop offset="1" stop-color="#FFFFFF" stop-opacity="0"/></linearGradient>
<linearGradient id="orTop" x1="0" y1="0" x2="0" y2="1">
  <stop offset="0" stop-color="#FFD27A"/><stop offset="1" stop-color="#FF9A1F"/></linearGradient>
<linearGradient id="orSide" x1="0" y1="0" x2="0" y2="1">
  <stop offset="0" stop-color="#E06A00"/><stop offset="1" stop-color="#A84400"/></linearGradient>
'''


def tile(x, y, w, letter, top='url(#tileTop)', side='url(#tileSide)', depth=None,
         ink='#4A2A8C', fs=None, pts=None, rx=None):
    """Tessera 3D: faccia, spessore sotto, lucido, lettera in rilievo."""
    depth = depth or w * 0.13
    rx = rx or w * 0.2
    fs = fs or w * 0.62
    g = f'<g filter="url(#drop)">'
    g += f'<rect x="{x}" y="{y + depth}" width="{w}" height="{w}" rx="{rx}" fill="{side}"/>'
    g += f'<rect x="{x}" y="{y}" width="{w}" height="{w}" rx="{rx}" fill="{top}"/>'
    g += (f'<rect x="{x + w*0.07}" y="{y + w*0.05}" width="{w*0.86}" height="{w*0.4}" rx="{rx*0.8}" '
          f'fill="url(#gloss)" opacity="0.55"/>')
    g += '</g>'
    tx, ty = x + w / 2, y + w * 0.5 + fs * 0.36
    # lettera: ombra scura sotto + lettera
    g += (f'<text x="{tx}" y="{ty + fs*0.05}" font-family="{FONT}" font-weight="bold" font-size="{fs}" '
          f'text-anchor="middle" fill="#000" opacity="0.18">{letter}</text>')
    g += (f'<text x="{tx}" y="{ty}" font-family="{FONT}" font-weight="bold" font-size="{fs}" '
          f'text-anchor="middle" fill="{ink}">{letter}</text>')
    if pts:
        g += (f'<text x="{x + w*0.86}" y="{y + w*0.24}" font-family="{FONT}" font-weight="bold" '
              f'font-size="{w*0.15}" text-anchor="end" fill="{ink}" opacity="0.7">{pts}</text>')
    return g


# ------------------------------------------------------------------ A: PLAY 2x2
def icon_a():
    bg_defs = '''<radialGradient id="bgA" cx="0.5" cy="0.35" r="0.85">
      <stop offset="0" stop-color="#8E5CF0"/><stop offset="0.6" stop-color="#5B2DC4"/><stop offset="1" stop-color="#2E1270"/></radialGradient>'''
    bg = f'<rect width="{S}" height="{S}" fill="url(#bgA)"/>'
    for i, (cx, cy, r) in enumerate([(170, 180, 70), (870, 230, 45), (880, 860, 80), (140, 850, 40)]):
        bg += f'<circle cx="{cx}" cy="{cy}" r="{r}" fill="#FFFFFF" opacity="0.07"/>'
    w, gap = 196, 26
    x0 = (S - 2 * w - gap) / 2
    y0 = (S - 2 * w - gap) / 2 - 18
    fg = ''
    for i, (ch, p) in enumerate([('P', 5), ('L', 3), ('A', 1), ('Y', 8)]):
        cx, cy = x0 + (i % 2) * (w + gap), y0 + (i // 2) * (w + gap)
        if ch == 'Y':
            fg += tile(cx, cy, w, ch, top='url(#orTop)', side='url(#orSide)', ink='#FFFFFF', pts=p)
        else:
            fg += tile(cx, cy, w, ch, pts=p)
    return bg_defs, bg, fg


# ------------------------------------------------------------------ B: tessera W con corona
def crown(cx, cy, w):
    h = w * 0.62
    x0, y0 = cx - w / 2, cy - h / 2
    pts = [(0, 1), (-0.04, 0.25), (0.25, 0.55), (0.5, 0.0), (0.75, 0.55), (1.04, 0.25), (1, 1)]
    poly = ' '.join(f'{x0 + px*w:.1f},{y0 + py*h:.1f}' for px, py in pts)
    g = '<g filter="url(#drop)">'
    g += f'<polygon points="{poly}" fill="url(#gold)" stroke="#A15C00" stroke-width="{w*0.035}" stroke-linejoin="round"/>'
    g += (f'<rect x="{x0 - w*0.02}" y="{y0 + h*0.86}" width="{w*1.04}" height="{h*0.3}" rx="{h*0.1}" '
          f'fill="url(#goldBand)" stroke="#A15C00" stroke-width="{w*0.035}"/>')
    for px, py in [(-0.04, 0.25), (0.5, 0.0), (1.04, 0.25)]:
        g += (f'<circle cx="{x0 + px*w}" cy="{y0 + py*h}" r="{w*0.07}" fill="url(#pearl)" '
              f'stroke="#A15C00" stroke-width="{w*0.025}"/>')
    g += f'<circle cx="{cx}" cy="{y0 + h*1.01}" r="{w*0.065}" fill="url(#ruby)"/>'
    g += f'<circle cx="{cx - w*0.3}" cy="{y0 + h*1.01}" r="{w*0.045}" fill="url(#saph)"/>'
    g += f'<circle cx="{cx + w*0.3}" cy="{y0 + h*1.01}" r="{w*0.045}" fill="url(#saph)"/>'
    g += '</g>'
    return g


GOLD_DEFS = '''
<linearGradient id="gold" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#FFF59D"/>
  <stop offset="0.5" stop-color="#FFCA28"/><stop offset="1" stop-color="#F08C00"/></linearGradient>
<linearGradient id="goldBand" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#FFD54F"/>
  <stop offset="1" stop-color="#E65100"/></linearGradient>
<radialGradient id="pearl" cx="0.35" cy="0.35"><stop offset="0" stop-color="#FFFFFF"/><stop offset="1" stop-color="#FFD180"/></radialGradient>
<radialGradient id="ruby" cx="0.35" cy="0.35"><stop offset="0" stop-color="#FF8A80"/><stop offset="1" stop-color="#C62828"/></radialGradient>
<radialGradient id="saph" cx="0.35" cy="0.35"><stop offset="0" stop-color="#82B1FF"/><stop offset="1" stop-color="#1A47B8"/></radialGradient>
'''


def icon_b():
    n = 16
    rays = ''
    for i in range(n):
        a0 = 2 * math.pi * i / n
        a1 = a0 + math.pi / n
        R = S
        rays += (f'<polygon points="{S/2},{S/2} {S/2 + R*math.cos(a0):.0f},{S/2 + R*math.sin(a0):.0f} '
                 f'{S/2 + R*math.cos(a1):.0f},{S/2 + R*math.sin(a1):.0f}"/>')
    bg_defs = '''<radialGradient id="bgB" cx="0.5" cy="0.5" r="0.75">
      <stop offset="0" stop-color="#FFB547"/><stop offset="1" stop-color="#E8530E"/></radialGradient>
      <radialGradient id="rayF" cx="0.5" cy="0.5" r="0.5"><stop offset="0" stop-color="#FFF3B0" stop-opacity="0.65"/>
      <stop offset="1" stop-color="#FFF3B0" stop-opacity="0"/></radialGradient>'''
    bg = f'<rect width="{S}" height="{S}" fill="url(#bgB)"/><g fill="url(#rayF)">{rays}</g>'
    w = 320
    fg = tile((S - w) / 2, 418, w, 'M', ink='#5B2DC4', pts=None, fs=w * 0.66)
    fg += crown(S / 2, 352, 240)
    return bg_defs + GOLD_DEFS, bg, fg


# ------------------------------------------------------------------ C: griglia con percorso luminoso
def icon_c():
    bg_defs = '''<linearGradient id="bgC" x1="0" y1="0" x2="1" y2="1">
      <stop offset="0" stop-color="#16C6C9"/><stop offset="0.55" stop-color="#1477D6"/><stop offset="1" stop-color="#4527A0"/></linearGradient>
      <filter id="glow" x="-50%" y="-50%" width="200%" height="200%"><feGaussianBlur stdDeviation="10" result="g"/>
      <feMerge><feMergeNode in="g"/><feMergeNode in="g"/><feMergeNode in="SourceGraphic"/></feMerge></filter>'''
    bg = f'<rect width="{S}" height="{S}" fill="url(#bgC)"/>'
    bg += f'<circle cx="512" cy="512" r="430" fill="#FFFFFF" opacity="0.06"/>'
    w, gap = 150, 22
    x0 = (S - 3 * w - 2 * gap) / 2
    y0 = x0 - 15
    letters = ['G', 'I', 'O', 'A', 'C', 'E', 'R', 'S', 'T']
    path_idx = [0, 1, 2, 4, 3]  # G-I-O-C-A
    fg = ''
    centers = []
    for i, ch in enumerate(letters):
        cx, cy = x0 + (i % 3) * (w + gap), y0 + (i // 3) * (w + gap)
        centers.append((cx + w / 2, cy + w / 2))
        on = i in path_idx
        fg += tile(cx, cy, w, '' if on else ch,
                   top='url(#orTop)' if on else 'url(#tileTop)',
                   side='url(#orSide)' if on else 'url(#tileSide)',
                   ink='#4A2A8C', fs=w * 0.6)
    pts = ' '.join(f'{centers[i][0]:.0f},{centers[i][1]:.0f}' for i in path_idx)
    fg += (f'<polyline points="{pts}" fill="none" stroke="#FFF59D" stroke-width="16" stroke-linecap="round" '
           f'stroke-linejoin="round" opacity="0.75" filter="url(#glow)"/>')
    fs = w * 0.6
    for i in path_idx:
        cx, cy = centers[i]
        fg += (f'<text x="{cx}" y="{cy + fs*0.36 + 4}" font-family="{FONT}" font-weight="bold" font-size="{fs}" '
               f'text-anchor="middle" fill="#A84400">{letters[i]}</text>')
        fg += (f'<text x="{cx}" y="{cy + fs*0.36}" font-family="{FONT}" font-weight="bold" font-size="{fs}" '
               f'text-anchor="middle" fill="#FFFFFF">{letters[i]}</text>')
    return bg_defs, bg, fg


# ------------------------------------------------------------------ D: fumetto 3D con "Aa" e stelline
def icon_d():
    bg_defs = '''<linearGradient id="bgD" x1="0" y1="0" x2="0" y2="1">
      <stop offset="0" stop-color="#FF6FA8"/><stop offset="1" stop-color="#7B2FF7"/></linearGradient>
      <linearGradient id="bub" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#FFFFFF"/><stop offset="1" stop-color="#E3E8FF"/></linearGradient>
      <linearGradient id="bubSide" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#9FA8DA"/><stop offset="1" stop-color="#5C6BC0"/></linearGradient>
      <linearGradient id="txtG" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#FFB547"/><stop offset="1" stop-color="#F0630E"/></linearGradient>'''
    bg = f'<rect width="{S}" height="{S}" fill="url(#bgD)"/>'
    for cx, cy, r in [(160, 170, 60), (880, 190, 35), (860, 880, 90), (150, 880, 45)]:
        bg += f'<circle cx="{cx}" cy="{cy}" r="{r}" fill="#FFFFFF" opacity="0.1"/>'
    bub = 'M262,330 Q262,250 342,250 L682,250 Q762,250 762,330 L762,590 Q762,670 682,670 L470,670 L380,760 L392,670 L342,670 Q262,670 262,590 Z'
    fg = '<g transform="translate(61,50) scale(0.88)"><g filter="url(#drop)">'
    fg += f'<path d="{bub}" fill="url(#bubSide)" transform="translate(0,36)"/>'
    fg += f'<path d="{bub}" fill="url(#bub)"/>'
    fg += '<rect x="300" y="275" width="420" height="120" rx="60" fill="url(#gloss)" opacity="0.6"/>'
    fg += '</g>'
    fg += (f'<text x="512" y="560" font-family="{FONT}" font-weight="bold" font-size="250" text-anchor="middle" '
           f'fill="#B84400">Aa</text>')
    fg += (f'<text x="512" y="545" font-family="{FONT}" font-weight="bold" font-size="250" text-anchor="middle" '
           f'fill="url(#txtG)">Aa</text>')
    for (x, y, s) in [(770, 260, 1.0), (240, 720, 0.7), (800, 640, 0.55)]:
        p = f'M0,-60 L15,-15 L60,0 L15,15 L0,60 L-15,15 L-60,0 L-15,-15 Z'
        fg += f'<path d="{p}" fill="#FFF59D" transform="translate({x},{y}) scale({s})" filter="url(#drop)"/>'
    fg += '</g>'
    return bg_defs, bg, fg


ICONS = [('A', icon_a), ('B', icon_b), ('C', icon_c), ('D', icon_d)]

if __name__ == '__main__':
    import os
    os.makedirs('icons', exist_ok=True)
    for name, fn in ICONS:
        d, bg, fg = fn()
        defs = COMMON_DEFS + d
        open(f'icons/{name}_full.svg', 'w').write(wrap(defs, bg + fg))
        open(f'icons/{name}_bg.svg', 'w').write(wrap(defs, bg))
        open(f'icons/{name}_fg.svg', 'w').write(wrap(defs, fg))
    print('ok')
