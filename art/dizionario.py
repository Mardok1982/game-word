"""Costruisce app/src/main/assets/parole.txt, il dizionario di "Play with the words".

Unisce (tutte con licenza che permette l'uso nell'app):
  - il dizionario precedente dell'app (app/src/main/assets/parole.txt)
  - 280000_parole_italiane.txt di napolux/paroleitaliane (MIT): parole con le forme flesse
    (plurali, femminili, coniugazioni dei verbi)
  - an-array-of-italian-words (MIT): 123.000 parole in ordine di frequenza

Regole del gioco:
  - solo lettere a-z: gli accenti si tolgono (città -> citta, perché -> perche), come sulle tessere
  - almeno 3 lettere; niente nomi propri (le liste sono in minuscolo)
  - le parole "comuni" (senza punto finale) sono quelle che il gioco può mostrare a fine partita
    tra le parole non trovate: quelle già comuni prima più le 40.000 più frequenti.
    Le parolacce restano valide ma non vengono mai suggerite.

Uso: python3 art/dizionario.py CARTELLA_CON_I_FILE_SCARICATI
  (280000_parole_italiane.txt, lista_badwords.txt, words.json di an-array-of-italian-words)
"""
import json
import os
import sys
import unicodedata

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DEST = os.path.join(ROOT, 'app', 'src', 'main', 'assets', 'parole.txt')


def normalizza(w):
    w = unicodedata.normalize('NFD', w.strip().lower())
    w = ''.join(c for c in w if unicodedata.category(c) != 'Mn')
    return w if w.isascii() and w.isalpha() and len(w) >= 3 else None


def main(cartella):
    comuni, rare = set(), set()
    for riga in open(DEST, encoding='utf-8'):
        riga = riga.strip()
        if riga:
            (rare if riga.endswith('.') else comuni).add(riga.rstrip('.'))
    prima = len(comuni) + len(rare)

    for riga in open(os.path.join(cartella, '280000_parole_italiane.txt'), encoding='utf-8'):
        w = normalizza(riga)
        if w:
            rare.add(w)

    frequenti = json.load(open(os.path.join(cartella, 'words.json'), encoding='utf-8'))
    for i, parola in enumerate(frequenti):
        w = normalizza(parola)
        if not w:
            continue
        (comuni if i < 40000 else rare).add(w)

    brutte = {normalizza(r) for r in open(os.path.join(cartella, 'lista_badwords.txt'), encoding='utf-8')}
    comuni -= brutte
    rare |= brutte - {None}
    rare -= comuni

    tutte = sorted(comuni | rare)
    with open(DEST, 'w', encoding='utf-8', newline='\n') as f:
        for w in tutte:
            f.write(w + ('' if w in comuni else '.') + '\n')
    print(f'parole: {prima} -> {len(tutte)} (comuni {len(comuni)})')


if __name__ == '__main__':
    main(sys.argv[1])
