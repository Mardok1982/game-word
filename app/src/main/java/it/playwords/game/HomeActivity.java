package it.playwords.game;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

/** Menu del giocatore: scegli tra Play with the words, Crucipuzzle e Quiz Film. */
public class HomeActivity extends Activity {

    public static final String EXTRA_PLAYER = "player";

    private String playerId;
    private int homeScene = 1;

    private void refreshSoundButton() {
        ((android.widget.Button) findViewById(R.id.btnSound))
                .setText(Sound.isEnabled(this) ? "🔊 Suoni: sì" : "🔇 Suoni: no");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Sound.stopAmbient();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        playerId = getIntent().getStringExtra(EXTRA_PLAYER);

        findViewById(R.id.cardWords).setOnClickListener(v -> open(GameActivity.class, GameActivity.EXTRA_PLAYER));
        findViewById(R.id.cardSearch).setOnClickListener(v -> open(WordSearchActivity.class, WordSearchActivity.EXTRA_PLAYER));
        findViewById(R.id.cardQuiz).setOnClickListener(v -> open(QuizActivity.class, QuizActivity.EXTRA_PLAYER));
        findViewById(R.id.btnRanking).setOnClickListener(v ->
                startActivity(new Intent(this, LeaderboardActivity.class)));
        findViewById(R.id.btnChange).setOnClickListener(v -> finish());
        findViewById(R.id.btnSound).setOnClickListener(v -> {
            Sound.setEnabled(this, !Sound.isEnabled(this));
            if (Sound.isEnabled(this)) Sound.ambient(this, homeScene);
            refreshSoundButton();
        });
    }

    private void open(Class<?> cls, String extra) {
        Intent i = new Intent(this, cls);
        i.putExtra(extra, playerId);
        startActivity(i);
    }

    @Override
    protected void onResume() {
        super.onResume();
        Player p = new PlayerStore(this).get(playerId);
        if (p == null) {
            finish();
            return;
        }
        ImageUtil.showAvatar((ImageView) findViewById(R.id.avatar), p);
        ((TextView) findViewById(R.id.hello)).setText("Ciao " + p.name + "!");

        ((TextView) findViewById(R.id.infoWords)).setText(p.progressLabel()
                + (p.wins > 0 ? "  👑 x" + p.wins : ""));
        ((TextView) findViewById(R.id.infoSearch)).setText("Livello " + p.wsLevel + "/" + WordSearch.LEVELS
                + " · " + WordSearch.themeName(p.wsLevel));
        ((TextView) findViewById(R.id.infoQuiz)).setText("Livello " + p.quizLevel + "/" + QuizActivity.levels()
                + " · " + p.quizCorrect + " risposte giuste");

        int scene = Levels.level(p.round);
        ((ImageView) findViewById(R.id.bg)).setImageResource(Levels.background(scene));
        ((AmbientView) findViewById(R.id.ambient)).setLevel(scene);
        homeScene = scene;
        Sound.ambient(this, scene);
        refreshSoundButton();
        View card = findViewById(R.id.cardWords);
        card.setScaleX(0.96f);
        card.animate().scaleX(1f).setDuration(200).start();
    }
}
