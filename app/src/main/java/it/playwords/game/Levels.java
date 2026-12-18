package it.playwords.game;

/** 10 livelli da 10 prove: sfondi, tempo e obiettivo di ogni prova. */
public final class Levels {

    public static final int LEVELS = 10;
    public static final int ROUNDS_PER_LEVEL = 10;
    public static final int TOTAL_ROUNDS = LEVELS * ROUNDS_PER_LEVEL;

    private static final int[] BACKGROUNDS = {
            R.drawable.liv01_spiaggia,
            R.drawable.liv02_citta_pixel,
            R.drawable.liv03_montagne,
            R.drawable.liv04_toscana,
            R.drawable.liv05_deserto,
            R.drawable.liv06_fondale,
            R.drawable.liv07_autunno,
            R.drawable.liv08_ciliegi,
            R.drawable.liv09_spazio,
            R.drawable.liv10_aurora,
    };

    private static final String[] NAMES = {
            "Spiaggia tropicale",
            "Città pixel",
            "Lago di montagna",
            "Colline toscane",
            "Deserto al tramonto",
            "Fondale marino",
            "Bosco d'autunno",
            "Giardino dei ciliegi",
            "Viaggio nello spazio",
            "Aurora boreale",
    };

    private Levels() {
    }

    /** round: 0..99 → livello 1..10 */
    public static int level(int round) {
        return round / ROUNDS_PER_LEVEL + 1;
    }

    /** round: 0..99 → prova 1..10 dentro il livello */
    public static int roundInLevel(int round) {
        return round % ROUNDS_PER_LEVEL + 1;
    }

    public static int background(int level) {
        return BACKGROUNDS[Math.max(0, Math.min(LEVELS - 1, level - 1))];
    }

    public static String name(int level) {
        return NAMES[Math.max(0, Math.min(LEVELS - 1, level - 1))];
    }

    /** Tempo a disposizione: da 4 minuti all'inizio fino a 1 minuto all'ultima prova. */
    public static int seconds(int round) {
        double s = 240.0 - round * (180.0 / (TOTAL_ROUNDS - 1));
        return (int) (Math.round(s / 5.0) * 5);
    }

    /** Lato della griglia: 4×4 nei livelli 1-3, 5×5 nei livelli 4-7, 6×6 negli ultimi tre. */
    public static int gridSize(int round) {
        int level = level(round);
        if (level <= 3) return 4;
        if (level <= 7) return 5;
        return 6;
    }

    /**
     * Parole che la griglia deve permettere di formare: crescono a ogni prova,
     * così andando avanti ci sono sempre più combinazioni.
     */
    public static int minWords(int round) {
        int size = gridSize(round);
        int inSize = size == 4 ? round : (size == 5 ? round - 30 : round - 70);
        int base = size == 4 ? 150 : (size == 5 ? 400 : 800);
        int step = size == 4 ? 3 : (size == 5 ? 5 : 10);
        return base + inSize * step;
    }

    /** Punti da raggiungere per superare la prova (salgono con la griglia). */
    public static int target(int round) {
        int size = gridSize(round);
        if (size == 4) return 15 + (int) Math.round(round * 0.55);           // 15 → 31
        if (size == 5) return 32 + (int) Math.round((round - 30) * 0.7);      // 32 → 59
        return 60 + (int) Math.round((round - 70) * 1.0);                    // 60 → 89
    }

    /** Obiettivo della prova per una griglia precisa: mai più di un terzo dei punti possibili. */
    public static int target(int round, int pointsAvailable) {
        int t = target(round);
        if (pointsAvailable <= 0) return t;
        return Math.max(10, Math.min(t, pointsAvailable / 3));
    }
}
