package it.playwords.game;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ListView;

import java.util.List;

/** Schermata iniziale: scelta del giocatore. */
public class StartActivity extends Activity {

    private PlayerStore store;
    private PlayerAdapter adapter;
    private ListView list;
    private View empty;
    private boolean askedFirstPlayer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_start);
        store = new PlayerStore(this);

        list = findViewById(R.id.players);
        empty = findViewById(R.id.empty);
        adapter = new PlayerAdapter(this, PlayerAdapter.MODE_PLAYERS);
        list.setAdapter(adapter);

        list.setOnItemClickListener((parent, view, position, id) ->
                play(adapter.getItem(position)));
        list.setOnItemLongClickListener((parent, view, position, id) -> {
            playerMenu(adapter.getItem(position));
            return true;
        });

        findViewById(R.id.btnNew).setOnClickListener(v ->
                startActivity(new Intent(this, PlayerActivity.class)));
        findViewById(R.id.btnRanking).setOnClickListener(v ->
                startActivity(new Intent(this, LeaderboardActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        List<Player> players = store.loadAll();
        adapter.setItems(players);
        list.setVisibility(players.isEmpty() ? View.GONE : View.VISIBLE);
        empty.setVisibility(players.isEmpty() ? View.VISIBLE : View.GONE);

        // Sfondo del livello a cui è arrivato l'ultimo giocatore (o la spiaggia)
        int level = players.isEmpty() ? 1 : Levels.level(players.get(players.size() - 1).round);
        ((ImageView) findViewById(R.id.bg)).setImageResource(Levels.background(level));
        ((AmbientView) findViewById(R.id.ambient)).setLevel(level);

        if (players.isEmpty() && !askedFirstPlayer) {
            askedFirstPlayer = true;
            startActivity(new Intent(this, PlayerActivity.class));
        }
    }

    private void play(Player p) {
        Intent i = new Intent(this, HomeActivity.class);
        i.putExtra(HomeActivity.EXTRA_PLAYER, p.id);
        startActivity(i);
    }

    private void playerMenu(Player p) {
        String[] items = {"Gioca", "Modifica nome e foto", "Ricomincia da capo (Play with the words)", "Elimina giocatore"};
        new AlertDialog.Builder(this)
                .setTitle(p.name)
                .setItems(items, (d, which) -> {
                    if (which == 0) {
                        play(p);
                    } else if (which == 1) {
                        Intent i = new Intent(this, PlayerActivity.class);
                        i.putExtra(PlayerActivity.EXTRA_PLAYER, p.id);
                        startActivity(i);
                    } else if (which == 2) {
                        confirm("Ricominciare Play with the words dal livello 1?",
                                "Il record in classifica resta salvato.", () -> {
                                    p.round = 0;
                                    p.runScore = 0;
                                    store.save(p);
                                    onResume();
                                });
                    } else {
                        confirm("Eliminare " + p.name + "?",
                                "Verranno cancellati anche i suoi punteggi.", () -> {
                                    store.delete(p);
                                    onResume();
                                });
                    }
                })
                .show();
    }

    private void confirm(String title, String msg, Runnable ok) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(msg)
                .setPositiveButton("Sì", (d, w) -> ok.run())
                .setNegativeButton("Annulla", null)
                .show();
    }
}
