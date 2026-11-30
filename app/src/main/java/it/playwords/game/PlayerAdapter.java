package it.playwords.game;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/** Riga giocatore: usata nella schermata iniziale e nella classifica. */
public class PlayerAdapter extends BaseAdapter {

    private final Context ctx;
    public static final int MODE_PLAYERS = 0, MODE_WORDS = 1, MODE_SEARCH = 2, MODE_QUIZ = 3;
    private int mode;
    private final List<Player> items = new ArrayList<>();

    public PlayerAdapter(Context ctx, int mode) {
        this.ctx = ctx;
        this.mode = mode;
    }

    public void setMode(int mode) {
        this.mode = mode;
    }

    public void setItems(List<Player> list) {
        items.clear();
        items.addAll(list);
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return items.size();
    }

    @Override
    public Player getItem(int position) {
        return items.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View v = convertView != null ? convertView
                : LayoutInflater.from(ctx).inflate(R.layout.item_player, parent, false);
        Player p = items.get(position);
        ImageUtil.showAvatar((ImageView) v.findViewById(R.id.avatar), p);
        ((TextView) v.findViewById(R.id.name)).setText(p.name);

        TextView rank = v.findViewById(R.id.rank);
        TextView info = v.findViewById(R.id.info);
        TextView right = v.findViewById(R.id.right);
        String crowns = p.wins > 0 ? "👑 x" + p.wins : "";

        if (mode != MODE_PLAYERS) {
            rank.setVisibility(View.VISIBLE);
            String[] medals = {"🥇", "🥈", "🥉"};
            rank.setText(position < 3 ? medals[position] : String.valueOf(position + 1));
        }
        if (mode == MODE_SEARCH) {
            info.setText("Arrivato al livello " + p.wsLevel + " di " + WordSearch.LEVELS);
            right.setText(p.wsDone + "\nquadri");
        } else if (mode == MODE_QUIZ) {
            info.setText("Livello " + p.quizLevel + " di " + QuizActivity.levels()
                    + (p.quizRounds > 0 ? "  👑 x" + p.quizRounds : ""));
            right.setText(p.quizCorrect + "\ngiuste");
        } else if (mode == MODE_WORDS) {
            int best = Math.min(p.bestRound, Levels.TOTAL_ROUNDS - 1);
            info.setText((p.wins > 0 ? "Gioco completato " : "Arrivato a liv. " + Levels.level(best)
                    + " · prova " + Levels.roundInLevel(best)) + (crowns.isEmpty() ? "" : "  " + crowns));
            right.setText(p.bestScore + "\npunti");
        } else {
            rank.setVisibility(View.GONE);
            info.setText("Parole liv. " + Levels.level(p.round) + " · Crucipuzzle liv. " + p.wsLevel
                    + " · Quiz liv. " + p.quizLevel + (crowns.isEmpty() ? "" : "  " + crowns));
            right.setText("▶");
        }
        return v;
    }
}
