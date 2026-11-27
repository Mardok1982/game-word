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
        return p;
    }

    public String progressLabel() {
        return "Livello " + Levels.level(round) + " · Prova " + Levels.roundInLevel(round) + "/10";
    }
}
