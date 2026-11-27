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
    private final boolean rankingMode;
    private final List<Player> items = new ArrayList<>();

    public PlayerAdapter(Context ctx, boolean rankingMode) {
        this.ctx = ctx;
        this.rankingMode = rankingMode;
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

        if (rankingMode) {
            rank.setVisibility(View.VISIBLE);
            String[] medals = {"🥇", "🥈", "🥉"};
            rank.setText(position < 3 ? medals[position] : String.valueOf(position + 1));
            int best = Math.min(p.bestRound, Levels.TOTAL_ROUNDS - 1);
            info.setText((p.wins > 0 ? "Gioco completato " : "Arrivato a liv. " + Levels.level(best)
                    + " · prova " + Levels.roundInLevel(best)) + (crowns.isEmpty() ? "" : "  " + crowns));
            right.setText(p.bestScore + "\npunti");
        } else {
            rank.setVisibility(View.GONE);
            info.setText(p.progressLabel() + (crowns.isEmpty() ? "" : "  " + crowns));
            right.setText(p.runScore + " pt ▶");
        }
        return v;
    }
}
