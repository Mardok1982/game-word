package it.playwords.game;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;

import java.util.List;

/** Classifica dei giocatori di questo telefono. */
public class LeaderboardActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);

        List<Player> ranking = new PlayerStore(this).ranking();
        PlayerAdapter adapter = new PlayerAdapter(this, true);
        adapter.setItems(ranking);
        ListView list = findViewById(R.id.list);
        list.setAdapter(adapter);
        findViewById(R.id.empty).setVisibility(ranking.isEmpty() ? View.VISIBLE : View.GONE);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }
}
