package it.playwords.game;

import android.app.Activity;
import android.media.MediaPlayer;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.util.Random;

/**
 * Festa di vittoria: coriandoli, musichetta e una scritta a caso.
 * Si chiude da sola dopo un paio di secondi (o toccando lo schermo).
 */
public final class Celebration {

    private static final String[] PHRASES = {"Daje!", "Annamo!", "Forza Marì!", "Alla grandissima!"};
    private static final Random RND = new Random();
    private static int lastPhrase = -1;

    private Celebration() {
    }

    public static void show(Activity act, Runnable after) {
        ViewGroup root = act.findViewById(android.R.id.content);
        FrameLayout layer = new FrameLayout(act);
        layer.setBackgroundColor(0x55000000);
        layer.setClickable(true);

        ConfettiView confetti = new ConfettiView(act);
        layer.addView(confetti, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        int idx;
        do {
            idx = RND.nextInt(PHRASES.length);
        } while (idx == lastPhrase);
        lastPhrase = idx;

        TextView text = new TextView(act);
        text.setText(PHRASES[idx]);
        text.setTextColor(0xFFFFEB3B);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 54);
        text.setTypeface(text.getTypeface(), android.graphics.Typeface.BOLD);
        text.setShadowLayer(2, 0, 7, 0xFFC62828);
        text.setGravity(Gravity.CENTER);
        int pad = (int) (24 * act.getResources().getDisplayMetrics().density);
        text.setPadding(pad, pad, pad, pad);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        layer.addView(text, lp);
        root.addView(layer, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        playJingle(act);

        layer.setAlpha(0f);
        layer.animate().alpha(1f).setDuration(150).start();
        text.setScaleX(0.2f);
        text.setScaleY(0.2f);
        text.setRotation(-12f);
        text.animate().scaleX(1f).scaleY(1f).rotation(0f).setDuration(650)
                .setInterpolator(new OvershootInterpolator(3f)).start();

        final boolean[] closed = {false};
        Runnable close = () -> {
            if (closed[0]) return;
            closed[0] = true;
            layer.animate().alpha(0f).setDuration(250).withEndAction(() -> {
                root.removeView(layer);
                if (after != null && !act.isFinishing()) after.run();
            }).start();
        };
        layer.setOnClickListener(v -> close.run());
        layer.postDelayed(close, 2300);
    }

    private static void playJingle(Activity act) {
        try {
            MediaPlayer mp = MediaPlayer.create(act, R.raw.vittoria);
            if (mp == null) return;
            mp.setOnCompletionListener(MediaPlayer::release);
            mp.start();
        } catch (Exception ignored) {
        }
    }
}
