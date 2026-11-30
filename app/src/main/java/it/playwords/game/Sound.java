package it.playwords.game;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.os.Handler;
import android.os.Looper;

/** Effetti sonori (tessere, parole giuste/sbagliate) e suoni d'ambiente dei paesaggi. */
public final class Sound {

    private static final float AMBIENT_VOLUME = 0.35f;
    private static final int[] AMBIENTS = {
            R.raw.amb01, R.raw.amb02, R.raw.amb03, R.raw.amb04, R.raw.amb05,
            R.raw.amb06, R.raw.amb07, R.raw.amb08, R.raw.amb09, R.raw.amb10};

    private static SoundPool pool;
    private static int sTap, sOk, sBad, sDup;
    private static Boolean enabled;

    private static MediaPlayer ambient;
    private static int ambientScene = -1;
    private static final Handler HANDLER = new Handler(Looper.getMainLooper());
    private static final Runnable STOP = Sound::stopAmbientNow;

    private Sound() {
    }

    // ------------------------------------------------------------------ preferenza

    private static SharedPreferences prefs(Context c) {
        return c.getApplicationContext().getSharedPreferences("impostazioni", Context.MODE_PRIVATE);
    }

    public static boolean isEnabled(Context c) {
        if (enabled == null) enabled = prefs(c).getBoolean("suoni", true);
        return enabled;
    }

    public static void setEnabled(Context c, boolean on) {
        enabled = on;
        prefs(c).edit().putBoolean("suoni", on).apply();
        if (!on) stopAmbientNow();
    }

    // ------------------------------------------------------------------ effetti

    private static void initPool(Context c) {
        if (pool != null) return;
        pool = new SoundPool.Builder()
                .setMaxStreams(6)
                .setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build())
                .build();
        Context a = c.getApplicationContext();
        sTap = pool.load(a, R.raw.sfx_tap, 1);
        sOk = pool.load(a, R.raw.sfx_ok, 1);
        sBad = pool.load(a, R.raw.sfx_bad, 1);
        sDup = pool.load(a, R.raw.sfx_dup, 1);
    }

    /** Da chiamare all'apertura delle schermate di gioco, così i suoni sono già pronti. */
    public static void preload(Context c) {
        initPool(c);
    }

    /** "Plop" della tessera: più lunga è la parola, più acuto il suono (come in Ruzzle). */
    public static void tap(Context c, int length) {
        if (!isEnabled(c)) return;
        initPool(c);
        float rate = Math.min(2f, 0.85f + 0.09f * (length - 1));
        pool.play(sTap, 0.7f, 0.7f, 1, 0, rate);
    }

    public static void ok(Context c) {
        play(c, sOk, 0.8f);
    }

    public static void bad(Context c) {
        play(c, sBad, 0.6f);
    }

    public static void dup(Context c) {
        play(c, sDup, 0.6f);
    }

    private static void play(Context c, int id, float vol) {
        if (!isEnabled(c)) return;
        initPool(c);
        pool.play(id, vol, vol, 1, 0, 1f);
    }

    // ------------------------------------------------------------------ ambiente

    /** Avvia (o continua) il suono d'ambiente del paesaggio 1..10. */
    public static void ambient(Context c, int scene) {
        HANDLER.removeCallbacks(STOP);
        if (!isEnabled(c)) return;
        if (ambient != null && ambientScene == scene) {
            if (!ambient.isPlaying()) ambient.start();
            return;
        }
        stopAmbientNow();
        try {
            MediaPlayer mp = MediaPlayer.create(c.getApplicationContext(),
                    AMBIENTS[Math.max(0, Math.min(AMBIENTS.length - 1, scene - 1))]);
            if (mp == null) return;
            mp.setLooping(true);
            mp.setVolume(AMBIENT_VOLUME, AMBIENT_VOLUME);
            mp.start();
            ambient = mp;
            ambientScene = scene;
        } catch (Exception ignored) {
        }
    }

    /**
     * Ferma l'ambiente con un attimo di ritardo: se la schermata successiva
     * usa lo stesso paesaggio, il suono continua senza interrompersi.
     */
    public static void stopAmbient() {
        HANDLER.removeCallbacks(STOP);
        HANDLER.postDelayed(STOP, 600);
    }

    private static void stopAmbientNow() {
        if (ambient != null) {
            try {
                ambient.stop();
            } catch (Exception ignored) {
            }
            ambient.release();
            ambient = null;
        }
        ambientScene = -1;
    }
}
