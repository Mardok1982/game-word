package it.playwords.game;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

/** Schermata iniziale: i quattro giochi, il profilo e i suoni. L'app è per una sola persona. */
public class HomeActivity extends Activity {

    private PlayerStore store;
    private Player player;
    private int homeScene = 1;
    private boolean askedProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        store = new PlayerStore(this);
        ((TextView) findViewById(R.id.appTitle)).setTypeface(Celebration.font(this));

        findViewById(R.id.cardWords).setOnClickListener(v -> open(GameActivity.class, GameActivity.EXTRA_PLAYER));
        findViewById(R.id.cardSearch).setOnClickListener(v -> open(WordSearchActivity.class, WordSearchActivity.EXTRA_PLAYER));
        findViewById(R.id.cardQuiz).setOnClickListener(v -> open(QuizActivity.class, QuizActivity.EXTRA_PLAYER));
        findViewById(R.id.cardMemory).setOnClickListener(v -> open(MemoryActivity.class, MemoryActivity.EXTRA_PLAYER));
        findViewById(R.id.btnProfile).setOnClickListener(v -> openProfile());
        findViewById(R.id.avatar).setOnClickListener(v -> openProfile());
        findViewById(R.id.btnSound).setOnClickListener(v -> {
            Sound.setEnabled(this, !Sound.isEnabled(this));
            if (Sound.isEnabled(this)) Sound.ambient(this, homeScene);
            refreshSoundButton();
        });
    }

    private void open(Class<?> cls, String extra) {
        if (player == null) return;
        Intent i = new Intent(this, cls);
        i.putExtra(extra, player.id);
        startActivity(i);
    }

    private void openProfile() {
        Intent i = new Intent(this, PlayerActivity.class);
        if (player != null) i.putExtra(PlayerActivity.EXTRA_PLAYER, player.id);
        startActivity(i);
    }

    @Override
    protected void onResume() {
        super.onResume();
        player = store.main();
        if (player == null) {
            // primo avvio: prima si crea il profilo (nome e foto)
            if (askedProfile) {
                finish();
            } else {
                askedProfile = true;
                openProfile();
            }
            return;
        }
        ImageUtil.showAvatar((ImageView) findViewById(R.id.avatar), player);
        ((TextView) findViewById(R.id.hello)).setText("Ciao " + player.name + "!");

        ((TextView) findViewById(R.id.infoWords)).setText(player.progressLabel()
                + (player.wins > 0 ? "  👑 x" + player.wins : ""));
        ((TextView) findViewById(R.id.infoSearch)).setText("Livello " + player.wsLevel + "/" + WordSearch.LEVELS
                + " · " + WordSearch.themeName(player.wsLevel));
        ((TextView) findViewById(R.id.infoQuiz)).setText("Livello " + player.quizLevel + "/" + QuizActivity.levels()
                + " · " + player.quizCorrect + " risposte giuste");
        ((TextView) findViewById(R.id.infoMemory)).setText("Livello " + player.memLevel + "/" + MemoryGame.LEVELS
                + " · " + MemoryGame.themeName(player.memLevel));

        homeScene = Levels.level(player.round);
        ((ImageView) findViewById(R.id.bg)).setImageResource(Levels.background(homeScene));
        ((AmbientView) findViewById(R.id.ambient)).setLevel(homeScene);
        Sound.ambient(this, homeScene);
        refreshSoundButton();
    }

    private void refreshSoundButton() {
        ((Button) findViewById(R.id.btnSound))
                .setText(Sound.isEnabled(this) ? "🔊 Suoni: sì" : "🔇 Suoni: no");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Sound.stopAmbient();
    }
}
