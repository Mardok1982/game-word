package it.playwords.game;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import java.util.List;

/** Classifica dei giocatori di questo telefono, una scheda per ogni gioco. */
public class LeaderboardActivity extends Activity {

    private PlayerAdapter adapter;
    private Button[] tabs;
    private TextView subtitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);
        adapter = new PlayerAdapter(this, PlayerAdapter.MODE_WORDS);
        ((ListView) findViewById(R.id.list)).setAdapter(adapter);
        subtitle = findViewById(R.id.subtitle);
        tabs = new Button[]{findViewById(R.id.tabWords), findViewById(R.id.tabSearch), findViewById(R.id.tabQuiz)};
        for (int i = 0; i < tabs.length; i++) {
            final int mode = i + 1;
            tabs[i].setOnClickListener(v -> show(mode));
        }
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        show(PlayerAdapter.MODE_WORDS);
    }

    private void show(int mode) {
        List<Player> ranking = new PlayerStore(this).ranking(mode);
        adapter.setMode(mode);
        adapter.setItems(ranking);
        findViewById(R.id.empty).setVisibility(ranking.isEmpty() ? View.VISIBLE : View.GONE);
        for (int i = 0; i < tabs.length; i++) {
            boolean on = i + 1 == mode;
            tabs[i].setBackgroundResource(on ? R.drawable.btn_orange : R.drawable.btn_purple);
            tabs[i].setAlpha(on ? 1f : 0.8f);
        }
        subtitle.setText(mode == PlayerAdapter.MODE_SEARCH ? "Quadri del crucipuzzle completati"
                : mode == PlayerAdapter.MODE_QUIZ ? "Risposte giuste al quiz sui film"
                : "Miglior punteggio in una partita");
    }
}
