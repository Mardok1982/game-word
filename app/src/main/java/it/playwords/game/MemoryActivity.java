package it.playwords.game;

import android.app.Activity;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.Random;

/** Memory: trova tutte le coppie di carte uguali. */
public class MemoryActivity extends Activity implements MemoryView.Listener {

    public static final String EXTRA_PLAYER = "player";

    private PlayerStore store;
    private Player player;
    private MemoryView board;
    private TextView levelLabel, themeLabel, pairsView, movesView, statusView;
    private ImageView bg;
    private AmbientView ambient;
    private Overlay overlay;
    private final Random rnd = new Random();

    private String[] cards;
    private int level, first = -1, second = -1, found, moves;
    private int shownScene = -1;
    private boolean playing;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_memory);
        store = new PlayerStore(this);
        player = store.get(getIntent().getStringExtra(EXTRA_PLAYER));
        if (player == null) {
            finish();
            return;
        }
        board = findViewById(R.id.board);
        levelLabel = findViewById(R.id.levelLabel);
        themeLabel = findViewById(R.id.themeLabel);
        pairsView = findViewById(R.id.pairs);
        movesView = findViewById(R.id.moves);
        statusView = findViewById(R.id.status);
        bg = findViewById(R.id.bg);
        ambient = findViewById(R.id.ambient);
        overlay = new Overlay(this);
        ImageUtil.showAvatar((ImageView) findViewById(R.id.avatar), player);
        board.setListener(this);
        Sound.preload(this);
        showIntro();
    }

    private void showIntro() {
        level = Math.max(1, Math.min(player.memLevel, MemoryGame.LEVELS));
        cards = MemoryGame.deal(level, rnd);
        board.setCards(cards, MemoryGame.cols(level), MemoryGame.rows(level));
        board.setLocked(true);
        first = second = -1;
        found = 0;
        moves = 0;
        playing = false;

        int scene = MemoryGame.sceneFor(level);
        if (scene != shownScene) {
            shownScene = scene;
            bg.setImageResource(Levels.background(scene));
            ambient.setLevel(scene);
            Sound.ambient(this, scene);
        }
        levelLabel.setText("Memory · Livello " + level + "/" + MemoryGame.LEVELS);
        themeLabel.setText("Carte: " + MemoryGame.themeName(level));
        statusView.setText("");
        refresh();

        long preview = MemoryGame.previewMs(level);
        String how = "Trova le " + MemoryGame.pairs(level) + " coppie di carte uguali.\n"
                + (preview > 0 ? "All'inizio le vedrai tutte per un attimo: memorizzale!"
                : "Niente anteprima: solo memoria!")
                + "\nMeno errori fai, più stelle prendi ⭐";
        overlay.show("Memory", "Livello " + level + " · " + MemoryGame.themeName(level), how,
                "Via! ▶", () -> {
                    overlay.hide();
                    start(preview);
                }, "Menu", this::finish);
    }

    private void start(long preview) {
        if (preview > 0) {
            statusView.setText("👀 Memorizza!");
            board.showAll(true);
            board.postDelayed(() -> {
                if (isFinishing()) return;
                board.showAll(false);
                statusView.setText("Tocca due carte per girarle");
                board.setLocked(false);
                playing = true;
            }, preview);
        } else {
            statusView.setText("Tocca due carte per girarle");
            board.setLocked(false);
            playing = true;
        }
    }

    @Override
    public void onCardTapped(int i) {
        if (!playing || board.getState(i) != MemoryView.HIDDEN || second >= 0) return;
        Sound.tap(this, first < 0 ? 1 : 3);
        board.setState(i, MemoryView.SHOWN);
        if (first < 0) {
            first = i;
            return;
        }
        second = i;
        moves++;
        refresh();
        if (cards[first].equals(cards[second])) {
            int a = first, b = second;
            board.postDelayed(() -> {
                board.setState(a, MemoryView.MATCHED);
                board.setState(b, MemoryView.MATCHED);
                Sound.ok(this);
                found++;
                first = second = -1;
                refresh();
                if (found == cards.length / 2) complete();
            }, 350);
        } else {
            int a = first, b = second;
            board.setLocked(true);
            board.postDelayed(() -> {
                Sound.dup(this);
                board.shake(a);
                board.shake(b);
            }, 450);
            board.postDelayed(() -> {
                board.setState(a, MemoryView.HIDDEN);
                board.setState(b, MemoryView.HIDDEN);
                first = second = -1;
                board.setLocked(false);
            }, 1000);
        }
    }

    private void complete() {
        playing = false;
        board.setLocked(true);
        int stars = MemoryGame.stars(level, moves);
        int pts = MemoryGame.points(level, stars);
        player.memDone++;
        player.memStars += stars;
        player.memPoints += pts;
        boolean last = level >= MemoryGame.LEVELS;
        player.memLevel = last ? 1 : level + 1;
        store.save(player);
        String starTxt = stars == 3 ? "⭐⭐⭐" : stars == 2 ? "⭐⭐☆" : "⭐☆☆";
        board.postDelayed(() -> Celebration.show(this, () -> {
            String body = "Coppie trovate in " + moves + " tentativi\n+" + pts + " punti";
            if (last) {
                overlay.show("Memory completato! 👑", starTxt,
                        body + "\n\nHai finito tutti i " + MemoryGame.LEVELS + " livelli: si ricomincia dal primo!",
                        "Ricomincia ▶", this::showIntro, "Menu", this::finish);
            } else {
                overlay.show("Livello completato!", starTxt,
                        body + "\n\nProssimo: livello " + player.memLevel + " · " + MemoryGame.themeName(player.memLevel),
                        "Avanti ▶", this::showIntro, "Menu", this::finish);
            }
        }), 500);
    }

    private void refresh() {
        pairsView.setText(found + "/" + (cards.length / 2));
        movesView.setText(moves + " tentativi");
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (shownScene > 0) Sound.ambient(this, shownScene);
    }

    @Override
    protected void onPause() {
        super.onPause();
        Sound.stopAmbient();
    }
}
