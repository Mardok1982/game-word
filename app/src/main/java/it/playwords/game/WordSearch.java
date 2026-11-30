package it.playwords.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Crucipuzzle: genera la griglia di un livello (sempre uguale per lo stesso livello). */
public class WordSearch {

    public static final int LEVELS = 140;

    // direzioni: destra, giù, diagonale giù-destra, sinistra, su, diagonale su-destra, ecc.
    private static final int[][] DIRS = {
            {0, 1}, {1, 0}, {1, 1}, {0, -1}, {-1, 0}, {-1, 1}, {1, -1}, {-1, -1}};

    public final int level;
    public final int size;
    public final char[][] grid;
    public final List<Placed> words = new ArrayList<>();
    public final String theme;

    public static class Placed {
        public final String word;
        public final int r0, c0, r1, c1;
        public boolean found;

        Placed(String w, int r0, int c0, int r1, int c1) {
            this.word = w;
            this.r0 = r0;
            this.c0 = c0;
            this.r1 = r1;
            this.c1 = c1;
        }
    }

    public static int sizeFor(int level) {
        if (level <= 10) return 8;
        if (level <= 30) return 9;
        if (level <= 60) return 10;
        if (level <= 100) return 11;
        return 12;
    }

    public static int wordCountFor(int level) {
        return 6 + Math.min(8, (level - 1) / 12);
    }

    /** Quante direzioni sono permesse: si parte facile (→ e ↓) e si arriva a tutte e 8. */
    public static int dirCountFor(int level) {
        if (level <= 10) return 2;
        if (level <= 30) return 3;
        if (level <= 60) return 5;
        return 8;
    }

    public static String themeName(int level) {
        return Themes.NAMES[(level - 1) % Themes.NAMES.length];
    }

    /** Sfondo: i 10 paesaggi del gioco, uno ogni 14 livelli. */
    public static int sceneFor(int level) {
        return ((level - 1) / 14) % 10 + 1;
    }

    public WordSearch(int level) {
        this.level = level;
        this.size = sizeFor(level);
        this.theme = themeName(level);
        this.grid = new char[size][size];
        Random rnd = new Random(level * 7919L + 13);

        List<String> pool = new ArrayList<>();
        for (String w : Themes.WORDS[(level - 1) % Themes.WORDS.length]) {
            if (w.length() <= size) pool.add(w);
        }
        Collections.shuffle(pool, rnd);
        int want = Math.min(wordCountFor(level), pool.size());
        List<String> chosen = new ArrayList<>(pool.subList(0, want));
        Collections.sort(chosen, (a, b) -> b.length() - a.length()); // prima le lunghe

        int dirs = dirCountFor(level);
        for (String w : chosen) {
            place(w, dirs, rnd);
        }
        // eventuali parole che non ci stavano: proviamo con le altre del tema
        for (int k = want; k < pool.size() && words.size() < want; k++) {
            place(pool.get(k), dirs, rnd);
        }

        String fill = "AAAAEEEEIIIIOOOONNNRRRLLLTTTSSCCDDUUPPMMVGBFZH";
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                if (grid[r][c] == 0) grid[r][c] = fill.charAt(rnd.nextInt(fill.length()));
            }
        }
    }

    private boolean place(String w, int dirs, Random rnd) {
        for (int attempt = 0; attempt < 300; attempt++) {
            int[] d = DIRS[rnd.nextInt(dirs)];
            int r0 = rnd.nextInt(size), c0 = rnd.nextInt(size);
            int r1 = r0 + d[0] * (w.length() - 1), c1 = c0 + d[1] * (w.length() - 1);
            if (r1 < 0 || r1 >= size || c1 < 0 || c1 >= size) continue;
            boolean ok = true;
            for (int i = 0; i < w.length() && ok; i++) {
                char g = grid[r0 + d[0] * i][c0 + d[1] * i];
                if (g != 0 && g != w.charAt(i)) ok = false;
            }
            if (!ok) continue;
            for (int i = 0; i < w.length(); i++) grid[r0 + d[0] * i][c0 + d[1] * i] = w.charAt(i);
            words.add(new Placed(w, r0, c0, r1, c1));
            return true;
        }
        return false;
    }

    /** Controlla una selezione: restituisce la parola trovata (in avanti o al contrario) o null. */
    public Placed check(int r0, int c0, int r1, int c1) {
        for (Placed p : words) {
            if (p.found) continue;
            boolean fwd = p.r0 == r0 && p.c0 == c0 && p.r1 == r1 && p.c1 == c1;
            boolean back = p.r0 == r1 && p.c0 == c1 && p.r1 == r0 && p.c1 == c0;
            if (fwd || back) return p;
        }
        // stessa parola in un altro punto della griglia (capita di rado): accettiamola
        String s = read(r0, c0, r1, c1);
        if (s == null) return null;
        String rev = new StringBuilder(s).reverse().toString();
        for (Placed p : words) {
            if (!p.found && (p.word.equals(s) || p.word.equals(rev))) return p;
        }
        return null;
    }

    public String read(int r0, int c0, int r1, int c1) {
        int dr = Integer.signum(r1 - r0), dc = Integer.signum(c1 - c0);
        int len = Math.max(Math.abs(r1 - r0), Math.abs(c1 - c0)) + 1;
        if (r0 != r1 && c0 != c1 && Math.abs(r1 - r0) != Math.abs(c1 - c0)) return null;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < len; i++) sb.append(grid[r0 + dr * i][c0 + dc * i]);
        return sb.toString();
    }

    public int foundCount() {
        int n = 0;
        for (Placed p : words) if (p.found) n++;
        return n;
    }

    public boolean complete() {
        return foundCount() == words.size();
    }
}
