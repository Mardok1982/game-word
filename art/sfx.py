"""Effetti sonori e ambienti in loop, sintetizzati da zero.
Uso: python3 sfx.py <cartella_output_wav>"""
import os
import sys
import wave

import numpy as np

SR = 22050
rng = np.random.default_rng(7)


def save(path, x, peak=0.9):
    x = np.asarray(x, dtype=np.float64)
    m = np.max(np.abs(x)) or 1
    x = x / m * peak
    with wave.open(path, 'wb') as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(SR)
        w.writeframes((x * 32767).astype(np.int16).tobytes())


def t_of(dur):
    return np.arange(int(SR * dur)) / SR


def env_ad(n, a=0.005, d=0.1):
    t = np.arange(n) / SR
    return np.minimum(1, t / max(a, 1e-4)) * np.exp(-t / d)


# ------------------------------------------------------------------ effetti brevi
def tap():
    t = t_of(0.09)
    f = 700 * np.exp(-t * 9) + 420           # "plop" che scende
    ph = 2 * np.pi * np.cumsum(f) / SR
    x = np.sin(ph) * env_ad(len(t), 0.002, 0.025)
    x += 0.25 * np.sin(2 * ph) * env_ad(len(t), 0.001, 0.012)
    return x


def ok():
    out = np.zeros(int(SR * 0.45))
    for k, (f, st) in enumerate([(1318.5, 0.0), (1975.5, 0.08)]):
        t = t_of(0.37)
        s = (np.sin(2 * np.pi * f * t) + 0.3 * np.sin(2 * np.pi * 2 * f * t)) * env_ad(len(t), 0.003, 0.12)
        i = int(st * SR)
        out[i:i + len(s)] += s
    return out


def bad():
    t = t_of(0.22)
    f = 210 * np.exp(-t * 2) + 0
    ph = 2 * np.pi * np.cumsum(f) / SR
    x = (np.sin(ph) + 0.35 * np.sin(3 * ph)) * env_ad(len(t), 0.004, 0.07)
    return x


def dup():
    out = np.zeros(int(SR * 0.2))
    for st in (0, 0.09):
        s = tap()[: int(SR * 0.08)]
        i = int(st * SR)
        out[i:i + len(s)] += 0.7 * s
    return out


# ------------------------------------------------------------------ ambienti (loop perfetti)
L = 24.0                    # durata del loop in secondi
N = int(SR * L)
tt = np.arange(N) / SR


def shaped_noise(lo, hi, tilt=0.0, seed=None):
    """Rumore filtrato in frequenza (FFT): è periodico, quindi il loop non si sente."""
    r = np.random.default_rng(seed)
    spec = np.fft.rfft(r.standard_normal(N))
    fr = np.fft.rfftfreq(N, 1 / SR)
    g = ((fr >= lo) & (fr <= hi)).astype(float)
    # bordi morbidi
    g *= 1 / (1 + np.exp(-(fr - lo) / max(lo * 0.15, 5))) * 1 / (1 + np.exp((fr - hi) / max(hi * 0.15, 20)))
    g *= np.where(fr > 0, (np.maximum(fr, 1) / 100.0) ** tilt, 0)
    x = np.fft.irfft(spec * g, N)
    return x / (np.std(x) + 1e-9)


def lfo(period, phase=0.0):
    """Modulazione lenta (0..1) con periodo che divide il loop."""
    return 0.5 + 0.5 * np.sin(2 * np.pi * tt / period + phase)


def snapf(f):
    """Arrotonda una frequenza così che faccia cicli interi nel loop."""
    return round(f * L) / L


def place(track, sig, start):
    """Somma un evento nel loop, facendolo 'girare' oltre la fine."""
    i = int(start * SR) % N
    n = len(sig)
    end = i + n
    if end <= N:
        track[i:end] += sig
    else:
        k = N - i
        track[i:] += sig[:k]
        track[:n - k] += sig[k:]


def lowpass_fft(x, cutoff):
    spec = np.fft.rfft(x)
    fr = np.fft.rfftfreq(len(x), 1 / SR)
    spec *= 1 / (1 + (fr / cutoff) ** 4)
    return np.fft.irfft(spec, len(x))


def echo(x, delays=((0.11, 0.35), (0.23, 0.2), (0.41, 0.1))):
    y = x.copy()
    for d, g in delays:
        k = int(d * SR)
        y[k:] += g * x[:-k]
    return y


def gull_call(dist=1.0):
    """Verso di gabbiano: 'kyow' discendente con armoniche, ripetuto 2-4 volte."""
    out = []
    reps = rng.integers(2, 5)
    for _ in range(reps):
        d = rng.uniform(0.22, 0.34)
        t = t_of(d)
        f0 = rng.uniform(1500, 1900)
        f = f0 * (1 - 0.35 * (t / d) ** 1.3) * (1 + 0.02 * np.sin(2 * np.pi * 28 * t))
        ph = 2 * np.pi * np.cumsum(f) / SR
        s = np.sin(ph) + 0.5 * np.sin(2 * ph) + 0.3 * np.sin(3 * ph) + 0.15 * np.sin(4 * ph)
        e = np.sin(np.pi * np.clip(t / d, 0, 1)) ** 0.6
        out.append(s * e)
        out.append(np.zeros(int(SR * rng.uniform(0.08, 0.18))))
    x = np.concatenate(out)
    x = lowpass_fft(np.pad(x, (0, SR)), 2400 / dist)
    return echo(x) * 0.25 / dist


def chirp_bird():
    """Cinguettio: 3-6 note veloci che salgono e scendono."""
    out = []
    base = rng.uniform(2800, 4200)
    for _ in range(rng.integers(3, 7)):
        d = rng.uniform(0.04, 0.09)
        t = t_of(d)
        f = base * (1 + rng.uniform(-0.25, 0.25) + 0.3 * np.sin(np.pi * t / d) * rng.choice([-1, 1]))
        ph = 2 * np.pi * np.cumsum(f) / SR
        out.append(np.sin(ph) * np.sin(np.pi * t / d) ** 2)
        out.append(np.zeros(int(SR * rng.uniform(0.02, 0.07))))
    return np.concatenate(out) * 0.18


def bell(f, dur=3.0, vol=0.2):
    t = t_of(dur)
    partials = [(1, 1), (2.76, 0.5), (5.4, 0.25), (8.93, 0.12)]
    x = sum(a * np.sin(2 * np.pi * f * p * t) * np.exp(-t * (1.2 + p * 0.6)) for p, a in partials)
    return x * vol * np.minimum(1, t / 0.003)


def bubble():
    d = rng.uniform(0.04, 0.12)
    t = t_of(d)
    f0 = rng.uniform(350, 900)
    f = f0 * (1 + 2.5 * t / d)
    ph = 2 * np.pi * np.cumsum(f) / SR
    return np.sin(ph) * np.sin(np.pi * t / d) * 0.12


def chip_note(f, d=0.12, vol=0.05):
    t = t_of(d)
    sq = np.sign(np.sin(2 * np.pi * f * t))
    return lowpass_fft(sq * np.exp(-t * 14), 3000) * vol


def pad(freqs, vol=0.1):
    x = np.zeros(N)
    for k, f in enumerate(freqs):
        f = snapf(f)
        x += np.sin(2 * np.pi * f * tt + k) * (0.6 + 0.4 * lfo(L / (k + 1), k))
    return x * vol / len(freqs)


def wind(lo=150, hi=900, amount=1.0, seed=1):
    w = shaped_noise(lo, hi, -0.6, seed)
    m = 0.35 + 0.65 * lfo(L / 2, 0.3) * lfo(L / 3, 1.7)
    return w * m * 0.12 * amount


def amb_beach():
    x = np.zeros(N)
    surf = shaped_noise(60, 1800, -0.9, 11)
    swell = lfo(L / 3, -np.pi / 2) ** 2.2
    x += surf * (0.08 + 0.32 * swell)
    x += shaped_noise(1500, 6000, -0.5, 12) * 0.05 * swell ** 3
    for s in (1.5, 7.2, 12.8, 19.0):
        place(x, gull_call(rng.uniform(1.4, 2.4)), s + rng.uniform(-0.5, 0.5))
    return x


def amb_city():
    x = shaped_noise(30, 260, -1.0, 21) * 0.18 * (0.7 + 0.3 * lfo(L / 2))
    x += shaped_noise(300, 1200, -0.8, 22) * 0.03
    notes = [523.25, 659.25, 783.99, 1046.5, 880.0, 698.46]
    for k, s in enumerate(np.arange(0.5, L, 3.0)):
        for j in range(3):
            place(x, chip_note(notes[(k + j * 2) % len(notes)]), s + j * 0.13)
    return x


def amb_mountains():
    x = wind(200, 1400, 1.0, 31)
    for s in np.sort(rng.uniform(0, L, 7)):
        place(x, chirp_bird(), s)
    for s in (4.0, 15.5):  # campanaccio lontano
        place(x, lowpass_fft(np.pad(bell(rng.uniform(600, 700), 2.5, 0.12), (0, 100)), 1800), s)
        place(x, lowpass_fft(np.pad(bell(rng.uniform(600, 700), 2.5, 0.08), (0, 100)), 1800), s + 0.45)
    return x


def amb_tuscany():
    cic = shaped_noise(4200, 7500, 0, 41)
    puls = (0.5 + 0.5 * np.sin(2 * np.pi * snapf(48) * tt)) ** 3 * (0.3 + 0.7 * lfo(L / 4, 0.5))
    x = cic * puls * 0.022
    x += wind(150, 700, 0.5, 42)
    for s in np.sort(rng.uniform(0, L, 4)):
        place(x, chirp_bird() * 0.8, s)
    return x


def amb_desert():
    x = wind(120, 600, 1.4, 51)
    P = L / 2  # fase calcolata in modo esatto, così il loop resta continuo
    howl = np.sin(2 * np.pi * snapf(280) * tt - 60 * P * np.cos(2 * np.pi * tt / P))
    x += howl * 0.04 * lfo(L / 2, 1.0) ** 2
    x += shaped_noise(3000, 8000, 0, 52) * 0.02 * lfo(L / 3, 0.2)
    return x


def amb_underwater():
    x = shaped_noise(20, 300, -1.2, 61) * 0.25 * (0.7 + 0.3 * lfo(L / 3))
    for s in rng.uniform(0, L, 70):
        place(x, bubble(), s)
    for s in rng.uniform(0, L, 6):  # gruppetti di bolle
        for j in range(rng.integers(4, 9)):
            place(x, bubble(), s + j * rng.uniform(0.04, 0.1))
    return x


def amb_autumn():
    x = wind(180, 1200, 1.1, 71)
    rust = shaped_noise(1500, 6000, -0.3, 72)
    crackle = (rng.random(N) < 0.0025).astype(float)
    crackle = np.convolve(crackle, np.exp(-np.arange(200) / 30), 'same')
    x += rust * crackle * 0.08 * (0.3 + 0.7 * lfo(L / 2, 0.3))
    for s in np.sort(rng.uniform(0, L, 3)):
        place(x, chirp_bird() * 0.7, s)
    return x


def amb_sakura():
    x = wind(200, 900, 0.6, 81)
    penta = [1046.5, 1174.7, 1318.5, 1568.0, 1760.0, 2093.0]
    for s in np.sort(rng.uniform(0, L, 11)):
        place(x, bell(rng.choice(penta), 2.5, 0.045), s)
    for s in np.sort(rng.uniform(0, L, 4)):
        place(x, chirp_bird() * 0.6, s)
    return x


def amb_space():
    x = pad([110.0, 110.4, 164.8, 220.3, 329.6], 0.5)
    shimmer = pad([1318.5, 1760.0, 1975.5, 2637.0], 0.06) * lfo(L / 2, 2.0)
    x += shimmer
    x += shaped_noise(80, 400, -1, 91) * 0.02
    return x


def amb_aurora():
    x = wind(300, 2000, 0.9, 101)
    x += pad([220.0, 277.2, 329.6, 440.0], 0.25) * lfo(L / 2, 0.5)
    for s in np.sort(rng.uniform(0, L, 7)):
        place(x, bell(rng.choice([1318.5, 1568.0, 1975.5, 2349.3]), 3.0, 0.04), s)
    return x


AMBIENTS = [amb_beach, amb_city, amb_mountains, amb_tuscany, amb_desert,
            amb_underwater, amb_autumn, amb_sakura, amb_space, amb_aurora]

if __name__ == '__main__':
    out = sys.argv[1]
    os.makedirs(out, exist_ok=True)
    save(f'{out}/sfx_tap.wav', tap(), 0.8)
    save(f'{out}/sfx_ok.wav', ok(), 0.75)
    save(f'{out}/sfx_bad.wav', bad(), 0.6)
    save(f'{out}/sfx_dup.wav', dup(), 0.6)
    for i, fn in enumerate(AMBIENTS, 1):
        save(f'{out}/amb{i:02d}.wav', fn(), 0.55)
    print('ok')
