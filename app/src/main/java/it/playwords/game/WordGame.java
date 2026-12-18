package it.playwords.game;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

/** Logica del gioco: punteggi, generazione della griglia, ricerca delle soluzioni. */
public class WordGame {

    private static final String LETTERS = "aeionrltscdupmvghbfzq";
    // Frequenze approssimative delle lettere in italiano
    private static final double[] FREQ = {
            11.7, 11.8, 11.3, 9.8, 6.9, 6.4, 6.5, 5.6, 5.0, 4.5, 3.7,
            3.0, 3.0, 2.5, 2.1, 1.6, 1.0, 0.9, 1.0, 1.0, 0.3};

    /** Valore delle lettere (come in Ruzzle in italiano). */
    public static int letterPoints(char ch) {
        switch (ch) {
            case 'a': case 'e': case 'i': case 'o': return 1;
            case 'c': case 'r': case 's': case 't': return 2;
            case 'l': case 'm': case 'n': case 'u': return 3;
            case 'b': case 'd': case 'f': case 'p': case 'v': return 5;
            case 'g': case 'h': case 'z': return 8;
            case 'q': return 10;
            default: return 4;
        }
    }

    public static int tilePoints(String tile) {
        return letterPoints(tile.charAt(0)); // "qu" vale come la Q
    }

    /** Punti di una parola: somma delle tessere + bonus lunghezza. */
    public static int wordPoints(String[] tiles, java.util.List<Integer> path) {
        int p = 0;
        for (int i : path) p += tilePoints(tiles[i]);
        return p + lengthBonus(wordLength(tiles, path));
    }

    public static int wordLength(String[] tiles, java.util.List<Integer> path) {
        int n = 0;
        for (int i : path) n += tiles[i].length();
        return n;
    }

    public static int lengthBonus(int len) {
        if (len >= 8) return 20;
        if (len == 7) return 15;
        if (len == 6) return 10;
        if (len == 5) return 5;
        return 0;
    }

    private final Random rnd = new Random();

    private String randomTile() {
        double total = 0;
        for (double f : FREQ) total += f;
        double x = rnd.nextDouble() * total;
        for (int i = 0; i < FREQ.length; i++) {
            x -= FREQ[i];
            if (x <= 0) {
                char c = LETTERS.charAt(i);
                return c == 'q' ? "qu" : String.valueOf(c);
            }
        }
        return "e";
    }

    /** Genera una griglia size×size con almeno minWords parole possibili. */
    public String[] newBoard(Dictionary dict, int size, int minWords, Set<String> outSolutions) {
        String[] best = null;
        Set<String> bestSol = null;
        int attempts = size <= 4 ? 60 : (size == 5 ? 30 : 15);
        for (int attempt = 0; attempt < attempts; attempt++) {
            String[] t = new String[size * size];
            for (int i = 0; i < t.length; i++) t[i] = randomTile();
            Set<String> sol = solve(dict, t);
            if (bestSol == null || sol.size() > bestSol.size()) {
                best = t;
                bestSol = sol;
            }
            if (sol.size() >= minWords) break;
        }
        outSolutions.clear();
        outSolutions.addAll(bestSol);
        return best;
    }

    /** Tutte le parole (3+ lettere) che si possono formare nella griglia. */
    public static Set<String> solve(Dictionary dict, String[] tiles) {
        Set<String> found = new HashSet<>();
        boolean[] used = new boolean[tiles.length];
        StringBuilder sb = new StringBuilder();
        int size = (int) Math.round(Math.sqrt(tiles.length));
        for (int i = 0; i < tiles.length; i++) dfs(dict, tiles, size, i, used, sb, found);
        return found;
    }

    /** Punti di una parola scritta (la "u" dopo la "q" sta sulla stessa tessera). */
    public static int wordPoints(String w) {
        int p = 0;
        for (int i = 0; i < w.length(); i++) {
            if (w.charAt(i) == 'u' && i > 0 && w.charAt(i - 1) == 'q') continue;
            p += letterPoints(w.charAt(i));
        }
        return p + lengthBonus(w.length());
    }

    private static void dfs(Dictionary dict, String[] tiles, int size, int i, boolean[] used,
                            StringBuilder sb, Set<String> found) {
        int before = sb.length();
        sb.append(tiles[i]);
        String s = sb.toString();
        if (dict.hasPrefix(s)) {
            if (s.length() >= 3 && dict.contains(s)) found.add(s);
            used[i] = true;
            int r = i / size, c = i % size;
            for (int dr = -1; dr <= 1; dr++) {
                for (int dc = -1; dc <= 1; dc++) {
                    int rr = r + dr, cc = c + dc;
                    if (rr < 0 || cc < 0 || rr >= size || cc >= size) continue;
                    int j = rr * size + cc;
                    if (!used[j]) dfs(dict, tiles, size, j, used, sb, found);
                }
            }
            used[i] = false;
        }
        sb.setLength(before);
    }
}
