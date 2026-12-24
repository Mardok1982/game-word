package it.playwords.game;

import org.json.JSONException;
import org.json.JSONObject;

/** Un giocatore con i suoi progressi. */
public class Player {
    public String id;
    public String name = "";
    public String photoPath;      // file PNG rotondo nella cartella dell'app, oppure null
    public int round;             // prova corrente: 0..99
    public int runScore;          // punti accumulati nella partita in corso
    public int bestScore;         // miglior punteggio di sempre in una partita
    public int bestRound;         // prova più avanzata mai raggiunta
    public int wins;              // quante volte ha completato tutti i 10 livelli
    public int wsLevel = 1;       // crucipuzzle: prossimo livello da giocare
    public int wsDone;            // crucipuzzle: quadri completati in totale
    public int quizLevel = 1;     // quiz film: prossimo livello
    public int quizCorrect;       // quiz film: risposte giuste in totale
    public int quizRounds;        // quiz film: volte che ha finito tutti i livelli
    public int memLevel = 1;      // memory: prossimo livello
    public int memDone;           // memory: livelli completati in totale
    public int memStars;          // memory: stelle raccolte in totale

    // punti accumulati in ogni gioco
    public int wordsPoints;
    public int wsPoints;
    public int quizPoints;
    public int memPoints;

    public int totalPoints() {
        return wordsPoints + wsPoints + quizPoints + memPoints;
    }

    /** Quanto ha giocato in tutto: serve a scegliere il profilo principale se ce n'è più d'uno. */
    int progress() {
        return totalPoints() + bestRound * 10 + wsDone * 10 + quizCorrect + memDone * 10;
    }

    JSONObject toJson() throws JSONException {
        JSONObject o = new JSONObject();
        o.put("id", id);
        o.put("name", name);
        if (photoPath != null) o.put("photo", photoPath);
        o.put("round", round);
        o.put("runScore", runScore);
        o.put("bestScore", bestScore);
        o.put("bestRound", bestRound);
        o.put("wins", wins);
        o.put("wsLevel", wsLevel);
        o.put("wsDone", wsDone);
        o.put("quizLevel", quizLevel);
        o.put("quizVersion", 2);
        o.put("quizCorrect", quizCorrect);
        o.put("quizRounds", quizRounds);
        o.put("memLevel", memLevel);
        o.put("memDone", memDone);
        o.put("memStars", memStars);
        o.put("wordsPoints", wordsPoints);
        o.put("wsPoints", wsPoints);
        o.put("quizPoints", quizPoints);
        o.put("memPoints", memPoints);
        return o;
    }

    static Player fromJson(JSONObject o) {
        Player p = new Player();
        p.id = o.optString("id");
        p.name = o.optString("name");
        p.photoPath = o.has("photo") ? o.optString("photo") : null;
        p.round = o.optInt("round");
        p.runScore = o.optInt("runScore");
        p.bestScore = o.optInt("bestScore");
        p.bestRound = o.optInt("bestRound");
        p.wins = o.optInt("wins");
        p.wsLevel = Math.max(1, o.optInt("wsLevel", 1));
        p.wsDone = o.optInt("wsDone");
        p.quizLevel = Math.max(1, o.optInt("quizLevel", 1));
        // versione 2: il quiz è diventato "Quiz Attori" (anni '40-'60), si riparte dal livello 1
        if (o.optInt("quizVersion", 1) < 2) p.quizLevel = 1;
        p.quizCorrect = o.optInt("quizCorrect");
        p.quizRounds = o.optInt("quizRounds");
        p.memLevel = Math.max(1, o.optInt("memLevel", 1));
        p.memDone = o.optInt("memDone");
        p.memStars = o.optInt("memStars");
        // punti per gioco: se mancano (versioni precedenti) li stimiamo dai progressi già fatti
        p.wordsPoints = o.has("wordsPoints") ? o.optInt("wordsPoints") : Math.max(p.bestScore, p.runScore);
        p.wsPoints = o.has("wsPoints") ? o.optInt("wsPoints") : p.wsDone * 100;
        p.quizPoints = o.has("quizPoints") ? o.optInt("quizPoints") : p.quizCorrect * 10;
        p.memPoints = o.optInt("memPoints");
        return p;
    }

    public String progressLabel() {
        return "Livello " + Levels.level(round) + " · Prova " + Levels.roundInLevel(round) + "/10";
    }
}
