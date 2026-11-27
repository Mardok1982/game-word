"""Corona e raggiera per la schermata finale YOU WIN."""
import math

crown = '''<svg xmlns="http://www.w3.org/2000/svg" width="600" height="480" viewBox="0 0 600 480">
<defs>
 <linearGradient id="g" x1="0" y1="0" x2="0" y2="1">
  <stop offset="0" stop-color="#fff59d"/><stop offset="0.45" stop-color="#ffca28"/><stop offset="1" stop-color="#ef8f00"/>
 </linearGradient>
 <linearGradient id="band" x1="0" y1="0" x2="0" y2="1">
  <stop offset="0" stop-color="#ffd54f"/><stop offset="1" stop-color="#e65100"/>
 </linearGradient>
 <radialGradient id="ruby" cx="0.35" cy="0.35"><stop offset="0" stop-color="#ff8a80"/><stop offset="1" stop-color="#c62828"/></radialGradient>
 <radialGradient id="saph" cx="0.35" cy="0.35"><stop offset="0" stop-color="#82b1ff"/><stop offset="1" stop-color="#1a47b8"/></radialGradient>
 <radialGradient id="emer" cx="0.35" cy="0.35"><stop offset="0" stop-color="#b9f6ca"/><stop offset="1" stop-color="#1b8a4a"/></radialGradient>
 <radialGradient id="pearl" cx="0.35" cy="0.35"><stop offset="0" stop-color="#ffffff"/><stop offset="1" stop-color="#ffd180"/></radialGradient>
</defs>
<ellipse cx="300" cy="440" rx="230" ry="22" fill="#000" opacity="0.18"/>
<path d="M70,380 L40,130 L170,250 L300,70 L430,250 L560,130 L530,380 Z" fill="url(#g)" stroke="#b26a00" stroke-width="10" stroke-linejoin="round"/>
<path d="M95,350 L75,190 L170,280 L300,120 L430,280 L525,190 L505,350 Z" fill="#fff59d" opacity="0.35"/>
<rect x="60" y="360" width="480" height="70" rx="20" fill="url(#band)" stroke="#b26a00" stroke-width="10"/>
<circle cx="40" cy="130" r="30" fill="url(#pearl)" stroke="#b26a00" stroke-width="6"/>
<circle cx="300" cy="70" r="36" fill="url(#pearl)" stroke="#b26a00" stroke-width="6"/>
<circle cx="560" cy="130" r="30" fill="url(#pearl)" stroke="#b26a00" stroke-width="6"/>
<path d="M300,215 L335,260 L300,305 L265,260 Z" fill="url(#ruby)" stroke="#b26a00" stroke-width="6"/>
<circle cx="170" cy="310" r="26" fill="url(#saph)" stroke="#b26a00" stroke-width="6"/>
<circle cx="430" cy="310" r="26" fill="url(#saph)" stroke="#b26a00" stroke-width="6"/>
<circle cx="150" cy="395" r="18" fill="url(#emer)" stroke="#b26a00" stroke-width="5"/>
<circle cx="300" cy="395" r="22" fill="url(#ruby)" stroke="#b26a00" stroke-width="5"/>
<circle cx="450" cy="395" r="18" fill="url(#emer)" stroke="#b26a00" stroke-width="5"/>
<path d="M120,150 l8,-22 l8,22 l22,8 l-22,8 l-8,22 l-8,-22 l-22,-8z" fill="#fff" opacity="0.9"/>
<path d="M465,95 l6,-16 l6,16 l16,6 l-16,6 l-6,16 l-6,-16 l-16,-6z" fill="#fff" opacity="0.9"/>
</svg>'''

N = 18
R = 1000
rays = ''
for i in range(N):
    a0 = 2 * math.pi * i / N
    a1 = a0 + math.pi / N
    rays += (f'<polygon points="{R},{R} {R + R*math.cos(a0):.1f},{R + R*math.sin(a0):.1f} '
             f'{R + R*math.cos(a1):.1f},{R + R*math.sin(a1):.1f}"/>')
burst = f'''<svg xmlns="http://www.w3.org/2000/svg" width="{2*R}" height="{2*R}" viewBox="0 0 {2*R} {2*R}">
<defs><radialGradient id="f" cx="0.5" cy="0.5" r="0.5">
<stop offset="0" stop-color="#fff59d" stop-opacity="1"/><stop offset="0.55" stop-color="#ffca28" stop-opacity="0.75"/>
<stop offset="1" stop-color="#ff9800" stop-opacity="0"/></radialGradient></defs>
<g fill="url(#f)">{rays}</g>
<circle cx="{R}" cy="{R}" r="{R*0.32}" fill="url(#f)" opacity="0.9"/>
</svg>'''

open('svg/crown.svg', 'w').write(crown)
open('svg/burst.svg', 'w').write(burst)
print('ok')
