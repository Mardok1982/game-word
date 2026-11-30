package it.playwords.game;

import android.app.Activity;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.TextView;

/** Riquadro sovrapposto (view_overlay.xml) con titolo, testo e due pulsanti. */
public class Overlay {

    private final View overlay, card;
    private final TextView title, subtitle, text;
    private final Button button, button2;

    public Overlay(Activity act) {
        overlay = act.findViewById(R.id.overlay);
        card = act.findViewById(R.id.card);
        title = act.findViewById(R.id.ovTitle);
        subtitle = act.findViewById(R.id.ovSubtitle);
        text = act.findViewById(R.id.ovText);
        button = act.findViewById(R.id.ovButton);
        button2 = act.findViewById(R.id.ovButton2);
    }

    public void show(String t, String sub, String body,
                     String b1, Runnable a1, String b2, Runnable a2) {
        title.setText(t);
        subtitle.setText(sub);
        subtitle.setVisibility(sub.isEmpty() ? View.GONE : View.VISIBLE);
        text.setText(body);
        text.setVisibility(body.isEmpty() ? View.GONE : View.VISIBLE);
        setup(button, b1, a1);
        setup(button2, b2, a2);
        boolean was = overlay.getVisibility() == View.VISIBLE;
        overlay.setVisibility(View.VISIBLE);
        if (!was) {
            overlay.setAlpha(0f);
            overlay.animate().alpha(1f).setDuration(200).start();
        }
        card.setScaleX(0.85f);
        card.setScaleY(0.85f);
        card.animate().scaleX(1f).scaleY(1f).setDuration(300)
                .setInterpolator(new OvershootInterpolator()).start();
    }

    private static void setup(Button b, String label, Runnable action) {
        if (label == null) {
            b.setVisibility(View.GONE);
            return;
        }
        b.setVisibility(View.VISIBLE);
        b.setText(label);
        b.setOnClickListener(v -> action.run());
    }

    public void hide() {
        overlay.animate().alpha(0f).setDuration(180)
                .withEndAction(() -> overlay.setVisibility(View.GONE)).start();
    }

    public boolean isShowing() {
        return overlay.getVisibility() == View.VISIBLE;
    }
}
