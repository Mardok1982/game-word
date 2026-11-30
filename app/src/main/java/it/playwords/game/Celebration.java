package it.playwords.game;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.media.MediaPlayer;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.animation.LinearInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.Random;

/**
 * Festa di vittoria: la scritta esplode dal centro (font Bangers con contorno e ombra),
 * dietro gira la raggiera dell'icona, volano coriandoli e parte la musichetta.
 * Si chiude da sola dopo un paio di secondi (o toccando lo schermo).
 */
public final class Celebration {

    private static final String[] PHRASES = {"Daje!", "Annamo!", "Forza Marì!", "Alla grandissima!"};
    private static final Random RND = new Random();
    private static int lastPhrase = -1;
    private static Typeface bangers;

    private Celebration() {
    }

    static Typeface font(Activity act) {
        if (bangers == null) {
            try {
                bangers = Typeface.createFromAsset(act.getAssets(), "fonts/bangers.ttf");
            } catch (Exception e) {
                bangers = Typeface.DEFAULT_BOLD;
            }
        }
        return bangers;
    }

    public static void show(Activity act, Runnable after) {
        ViewGroup root = act.findViewById(android.R.id.content);
        float dp = act.getResources().getDisplayMetrics().density;
        int screenW = root.getWidth() > 0 ? root.getWidth() : act.getResources().getDisplayMetrics().widthPixels;

        FrameLayout layer = new FrameLayout(act);
        layer.setBackgroundColor(0x66000000);
        layer.setClickable(true);
        layer.setClipChildren(false);

        // raggiera rotante (la stessa dell'icona)
        ImageView rays = new ImageView(act);
        rays.setImageResource(R.drawable.win_burst);
        int raySize = (int) (screenW * 1.7f);
        layer.addView(rays, new FrameLayout.LayoutParams(raySize, raySize, Gravity.CENTER));

        // esplosione di coriandoli e stelline
        layer.addView(new BurstView(act), new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // scritta: contorno viola + riempimento giallo, con ombra sotto
        int idx;
        do {
            idx = RND.nextInt(PHRASES.length);
        } while (idx == lastPhrase);
        lastPhrase = idx;
        String phrase = PHRASES[idx];
        Typeface tf = font(act);
        float sizeSp = phrase.length() > 12 ? 62 : 80;

        FrameLayout textBox = new FrameLayout(act);
        TextView outline = makeText(act, phrase, tf, sizeSp, dp);
        outline.setTextColor(0xFF4A148C);
        outline.getPaint().setStyle(Paint.Style.STROKE);
        outline.getPaint().setStrokeJoin(Paint.Join.ROUND);
        outline.getPaint().setStrokeWidth(9 * dp);
        outline.setShadowLayer(10 * dp, 0, 7 * dp, 0xAA1A0033);
        TextView fill = makeText(act, phrase, tf, sizeSp, dp);
        fill.setTextColor(0xFFFFEB3B);
        textBox.addView(outline);
        textBox.addView(fill);
        layer.addView(textBox, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));

        root.addView(layer, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        playJingle(act);

        // animazioni
        layer.setAlpha(0f);
        layer.animate().alpha(1f).setDuration(120).start();

        rays.setScaleX(0f);
        rays.setScaleY(0f);
        rays.setAlpha(0f);
        rays.animate().scaleX(1f).scaleY(1f).alpha(0.9f).setDuration(500)
                .setInterpolator(new OvershootInterpolator(1.5f)).start();
        ObjectAnimator spin = ObjectAnimator.ofFloat(rays, "rotation", 0f, 360f);
        spin.setDuration(9000);
        spin.setRepeatCount(ValueAnimator.INFINITE);
        spin.setInterpolator(new LinearInterpolator());
        spin.start();

        // "esplosione": parte piccolissima dal centro, supera la misura e rimbalza
        textBox.setScaleX(0.05f);
        textBox.setScaleY(0.05f);
        textBox.setRotation(-14f);
        textBox.animate().scaleX(1f).scaleY(1f).rotation(0f).setDuration(600)
                .setInterpolator(new OvershootInterpolator(4.5f))
                .withEndAction(() -> {
                    ObjectAnimator pulse = ObjectAnimator.ofFloat(textBox, "scaleX", 1f, 1.06f);
                    pulse.setDuration(380);
                    pulse.setRepeatMode(ValueAnimator.REVERSE);
                    pulse.setRepeatCount(ValueAnimator.INFINITE);
                    pulse.addUpdateListener(a -> textBox.setScaleY((float) a.getAnimatedValue()));
                    pulse.start();
                    textBox.setTag(pulse);
                }).start();

        final boolean[] closed = {false};
        Runnable close = () -> {
            if (closed[0]) return;
            closed[0] = true;
            layer.animate().alpha(0f).setDuration(260).withEndAction(() -> {
                spin.cancel();
                Object p = textBox.getTag();
                if (p instanceof ValueAnimator) ((ValueAnimator) p).cancel();
                root.removeView(layer);
                if (after != null && !act.isFinishing()) after.run();
            }).start();
        };
        layer.setOnClickListener(v -> close.run());
        layer.postDelayed(close, 2500);
    }

    private static TextView makeText(Activity act, String s, Typeface tf, float sp, float dp) {
        TextView t = new TextView(act);
        t.setText(s);
        t.setTypeface(tf);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setGravity(Gravity.CENTER);
        t.setLetterSpacing(0.03f);
        int pad = (int) (20 * dp);
        t.setPadding(pad, pad, pad, pad);
        t.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        return t;
    }

    private static void playJingle(Activity act) {
        if (!Sound.isEnabled(act)) return;
        try {
            MediaPlayer mp = MediaPlayer.create(act, R.raw.vittoria);
            if (mp == null) return;
            mp.setOnCompletionListener(MediaPlayer::release);
            mp.start();
        } catch (Exception ignored) {
        }
    }
}
