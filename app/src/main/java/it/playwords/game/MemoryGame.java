package it.playwords.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Memory: livelli, temi delle carte, stelle e punti. */
public final class MemoryGame {

    public static final int LEVELS = 30;

    /** Emoji compatibili anche con Android 7 (niente simboli che richiedono varianti). */
    static final String[] THEME_NAMES = {
            "Animali", "Frutta e verdura", "Dolci e cibo", "Il mare", "Cielo e spazio",
            "Sport", "Cinema e musica", "In viaggio", "Fiori e piante", "Sorprese"};

    static final String[][] THEMES = {
            {"🐶", "🐱", "🐭", "🐰", "🦊", "🐻", "🐼", "🐨", "🐯", "🦁", "🐮", "🐷", "🐸", "🐵", "🐔", "🐧"},
            {"🍎", "🍐", "🍊", "🍋", "🍌", "🍉", "🍇", "🍓", "🍒", "🍑", "🍍", "🥝", "🍈", "🍅", "🥕", "🌽"},
            {"🍕", "🍝", "🍦", "🍩", "🍪", "🎂", "🍰", "🍫", "🍬", "🍭", "🍔", "🍟", "🌭", "🥐", "🧀", "🍿"},
            {"🐳", "🐬", "🐟", "🐠", "🐡", "🦀", "🐙", "🐚", "🌊", "🦈", "🐢", "🦑", "🐋", "🦐", "⛵", "⚓"},
            {"🌍", "🌎", "🌕", "🌙", "⭐", "🌟", "🚀", "🛸", "🌈", "⚡", "🔥", "💫", "🌠", "🌞", "🌛", "🌜"},
            {"⚽", "🏀", "🏈", "⚾", "🎾", "🏐", "🏉", "🎱", "🏓", "🏸", "🥊", "🥅", "⛳", "🏆", "🥇", "🎳"},
            {"🎬", "🎥", "🍿", "🎭", "🎤", "🎧", "🎸", "🎹", "🎺", "🎻", "🥁", "🎷", "🎵", "🎶", "🎫", "📺"},
            {"🚗", "🚕", "🚙", "🚌", "🚎", "🛴", "🚓", "🚑", "🚒", "🚐", "🚚", "🚜", "🚲", "🛵", "🚂", "🚁"},
            {"🌸", "🌹", "🌻", "🌼", "🌷", "🌺", "🍀", "🍁", "🍂", "🌲", "🌳", "🌴", "🌵", "🍄", "🌾", "🌿"},
            {"👑", "💎", "🎁", "🎈", "🎉", "🔑", "💡", "📚", "🎨", "🎀", "🔮", "⏰", "🎃", "🎄", "🎲", "🦄"},
    };

    private MemoryGame() {
    }

    public static int pairs(int level) {
        if (level <= 5) return 6;    // 4 x 3
        if (level <= 12) return 8;   // 4 x 4
        if (level <= 20) return 10;  // 4 x 5
        return 12;                   // 4 x 6
    }

    public static int cols(int level) {
        return 4;
    }

    public static int rows(int level) {
        return pairs(level) * 2 / cols(level);
    }

    public static String themeName(int level) {
        return THEME_NAMES[(level - 1) % THEMES.length];
    }

    public static int sceneFor(int level) {
        return ((level - 1) / 3) % 10 + 1;
    }

    /** Millisecondi in cui all'inizio si vedono tutte le carte (aiuto che sparisce coi livelli). */
    public static long previewMs(int level) {
        if (level <= 5) return 2500;
        if (level <= 12) return 1800;
        if (level <= 20) return 1100;
        return 0;
    }

    /** Carte mescolate per una partita: ogni emoji compare due volte. */
    public static String[] deal(int level, Random rnd) {
        List<String> theme = new ArrayList<>();
        Collections.addAll(theme, THEMES[(level - 1) % THEMES.length]);
        Collections.shuffle(theme, rnd);
        List<String> cards = new ArrayList<>();
        for (int i = 0; i < pairs(level); i++) {
            cards.add(theme.get(i));
            cards.add(theme.get(i));
        }
        Collections.shuffle(cards, rnd);
        return cards.toArray(new String[0]);
    }

    /** Stelle in base ai tentativi: meno coppie sbagliate, più stelle. */
    public static int stars(int level, int moves) {
        int p = pairs(level);
        if (moves <= p + p / 2) return 3;
        if (moves <= p * 2) return 2;
        return 1;
    }

    public static int points(int level, int stars) {
        return 50 + pairs(level) * 10 + stars * 20;
    }
}
