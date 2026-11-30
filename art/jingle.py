"""Musichetta di vittoria sintetizzata (circa 2 secondi)."""
import sys, wave
import numpy as np

SR = 44100

def note(freq, dur, vol=0.5, bright=1.0):
    t = np.arange(int(SR * dur)) / SR
    # timbro tipo "campanella/synth": fondamentale + armoniche
    w = (np.sin(2*np.pi*freq*t) + 0.45*bright*np.sin(2*np.pi*2*freq*t)
         + 0.2*bright*np.sin(2*np.pi*3*freq*t) + 0.08*np.sin(2*np.pi*5*freq*t))
    att = np.minimum(1, t / 0.008)
    env = att * np.exp(-t * 3.2)
    return vol * w * env

def mix(track, sig, start):
    i = int(start * SR)
    end = min(len(track), i + len(sig))
    track[i:end] += sig[:end - i]

f = lambda n: 440 * 2 ** ((n - 69) / 12)   # numero MIDI -> Hz
total = 2.3
tr = np.zeros(int(SR * total))
# arpeggio veloce: Do Mi Sol Do (salita) + Mi Sol
seq = [72, 76, 79, 84, 79, 84]
for k, n in enumerate(seq):
    mix(tr, note(f(n), 0.35, 0.32), k * 0.085)
# piccolo "ta-da": due accordi
mix(tr, sum(note(f(n), 0.25, 0.22) for n in (74, 77, 81)), 0.56)
for n in (72, 76, 79, 84, 88):
    mix(tr, note(f(n), 1.6, 0.2, bright=0.8), 0.74)
mix(tr, note(f(48), 1.4, 0.35, bright=0.5), 0.74)   # basso
# scintillio finale
rng = np.random.default_rng(3)
for k in range(8):
    mix(tr, note(f(96 + rng.integers(0, 8)), 0.18, 0.06), 0.8 + k * 0.08)
tr /= np.max(np.abs(tr)) * 1.05
fade = np.ones_like(tr); fade[-int(SR*0.3):] = np.linspace(1, 0, int(SR*0.3))
tr *= fade
pcm = (tr * 32767).astype(np.int16)
with wave.open(sys.argv[1], 'wb') as w:
    w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR); w.writeframes(pcm.tobytes())
print('ok')
