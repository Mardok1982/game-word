# Mary Game

Raccolta di giochi di parole e di cinema per Android, tutta in italiano.

## I giochi
- **Play with the words**: griglia stile Ruzzle, 10 livelli × 10 prove. La griglia cresce (4×4 nei livelli 1-3, 5×5 nei livelli 4-7, 6×6 negli ultimi tre) e a ogni prova le lettere permettono più parole; il tempo scende da 4 minuti a 1, l'obiettivo sale da 15 a 89 punti. Il dizionario ha circa 340.000 parole, con plurali, femminili e verbi coniugati (gli accenti si ignorano: CITTA vale per città). Alla fine c'è la corona con **YOU WIN**.
- **Crucipuzzle**: 140 livelli su 28 temi (animali, cucina italiana, città, cinema...). Si parte con griglie 8×8 e parole solo → e ↓, si arriva a 12×12 con parole in tutte le direzioni. 3 aiuti per quadro.
- **Memory**: 30 livelli con carte a tema (animali, frutta, dolci, mare, spazio, sport, cinema e musica, viaggi, fiori, sorprese). Si parte da 6 coppie con anteprima e si arriva a 12 coppie senza aiuti. Fino a 3 stelle in base ai tentativi.
- **Quiz Attori**: 155 domande sugli attori del cinema dagli anni '40 agli anni '60, italiani e di Hollywood (chi interpreta chi, chi ha vinto l'Oscar), divise in 16 livelli da 10 domande. Le risposte sbagliate sono attori della stessa epoca, spesso dello stesso film. Il tempo per rispondere scende da 15 a 8 secondi e le risposte giuste necessarie salgono da 7 a 9. Le domande si generano con `art/quiz_attori.py`.

Quando superi un livello la scritta esplode dal centro (font Bangers) con la raggiera che gira, coriandoli e musichetta: a caso tra "Daje!", "Annamo!", "Forza Marì!" e "Alla grandissima!".

**Suoni:** "plop" delle tessere che sale di tono come in Ruzzle, suoni per parola giusta/sbagliata e un ambiente sonoro per ogni paesaggio (onde e gabbiani, città, uccelli e campanacci, cicale, vento del deserto, bolle, foglie, campanelle, spazio, aurora). Si spengono dal menu con "Suoni: sì/no".

L'app è per una sola persona: al primo avvio si sceglie nome e foto. Nel **Profilo** si possono cambiare e si vedono i punti accumulati in ogni gioco.

## Scaricare l'APK
Ogni push su `main` compila l'app e la pubblica qui:
https://github.com/Mardok1982/game-word/releases/download/ultima/MaryGame.apk

## Crediti
- Dizionario di "Play with the words" (costruito con `art/dizionario.py`): [an-array-of-italian-words](https://www.npmjs.com/package/an-array-of-italian-words) (MIT), [italian-words-dict](https://www.npmjs.com/package/italian-words-dict) (morph-it, CC BY-SA) e [napolux/paroleitaliane](https://github.com/napolux/paroleitaliane) (MIT).
- Sfondi, icona, musichetta, effetti e ambienti sonori, temi del crucipuzzle e domande del quiz: creati per questo progetto (sorgenti in `art/`).
- Font [Bangers](https://fonts.google.com/specimen/Bangers) di Vernon Adams, licenza SIL Open Font License 1.1 (`art/BANGERS-OFL.txt`).
