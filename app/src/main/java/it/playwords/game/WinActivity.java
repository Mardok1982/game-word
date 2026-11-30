package it.playwords.game;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.TextView;

/** Festa finale: corona, raggiera che ruota e "YOU WIN". Poi si ricomincia. */
public class WinActivity extends Activity {

    public static final String EXTRA_PLAYER = "player";
    public static final String EXTRA_SCORE = "score";

    private ObjectAnimator spin, floatAnim, pulse;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_win);

        String playerId = getIntent().getStringExtra(EXTRA_PLAYER);
        int score = getIntent().getIntExtra(EXTRA_SCORE, 0);
        Player p = new PlayerStore(this).get(playerId);

        View burst = findViewById(R.id.burst);
        View crown = findViewById(R.id.crown);
        TextView youWin = findViewById(R.id.youWin);
        youWin.setTypeface(Celebration.font(this));
        youWin.setTextSize(78);
        TextView details = findViewById(R.id.details);
        View restart = findViewById(R.id.btnRestart);
        View menu = findViewById(R.id.btnMenu);

        String name = p != null ? p.name : "";
        int wins = p != null ? p.wins : 1;
        details.setText("Bravissimo " + name + "!\nHai completato tutti i 10 livelli\n"
                + "Punteggio: " + score + "   👑 x" + wins);

        // raggiera centrata esattamente dietro la corona
        View root = findViewById(android.R.id.content);
        crown.post(() -> {
            android.graphics.Rect c = new android.graphics.Rect(0, 0, crown.getWidth(), crown.getHeight());
            ((android.view.ViewGroup) root).offsetDescendantRectToMyCoords(crown, c);
            android.graphics.Rect b = new android.graphics.Rect(0, 0, burst.getWidth(), burst.getHeight());
            ((android.view.ViewGroup) root).offsetDescendantRectToMyCoords(burst, b);
            burst.setTranslationX(c.exactCenterX() - b.exactCenterX());
            burst.setTranslationY(c.exactCenterY() - b.exactCenterY());
        });

        // raggiera: compare e gira all'infinito
        burst.animate().alpha(1f).setDuration(800).start();
        spin = ObjectAnimator.ofFloat(burst, View.ROTATION, 0f, 360f);
        spin.setDuration(14000);
        spin.setRepeatCount(ValueAnimator.INFINITE);
        spin.setInterpolator(new LinearInterpolator());
        spin.start();

        // corona: entra con un rimbalzo, poi ondeggia leggermente
        crown.setRotation(-25f);
        crown.animate().scaleX(1f).scaleY(1f).rotation(0f).setStartDelay(300).setDuration(900)
                .setInterpolator(new OvershootInterpolator(2.2f))
                .withEndAction(() -> {
                    floatAnim = ObjectAnimator.ofFloat(crown, View.TRANSLATION_Y, 0f, -18f);
                    floatAnim.setDuration(1100);
                    floatAnim.setRepeatMode(ValueAnimator.REVERSE);
                    floatAnim.setRepeatCount(ValueAnimator.INFINITE);
                    floatAnim.start();
                }).start();

        // scritta YOU WIN: pop e poi pulsa
        youWin.setScaleX(0.3f);
        youWin.setScaleY(0.3f);
        youWin.animate().alpha(1f).scaleX(1f).scaleY(1f).setStartDelay(1000).setDuration(600)
                .setInterpolator(new OvershootInterpolator(3f))
                .withEndAction(() -> {
                    pulse = ObjectAnimator.ofFloat(youWin, View.SCALE_X, 1f, 1.08f);
                    pulse.setDuration(700);
                    pulse.setRepeatMode(ValueAnimator.REVERSE);
                    pulse.setRepeatCount(ValueAnimator.INFINITE);
                    pulse.addUpdateListener(a -> youWin.setScaleY((float) a.getAnimatedValue()));
                    pulse.start();
                }).start();

        details.animate().alpha(1f).setStartDelay(1700).setDuration(600).start();
        restart.animate().alpha(1f).setStartDelay(2300).setDuration(500).start();
        menu.animate().alpha(1f).setStartDelay(2300).setDuration(500).start();

        restart.setOnClickListener(v -> {
            Intent i = new Intent(this, GameActivity.class);
            i.putExtra(GameActivity.EXTRA_PLAYER, playerId);
            startActivity(i);
            finish();
        });
        menu.setOnClickListener(v -> {
            startActivity(new Intent(this, LeaderboardActivity.class));
            finish();
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (spin != null) spin.cancel();
        if (floatAnim != null) floatAnim.cancel();
        if (pulse != null) pulse.cancel();
    }
}
