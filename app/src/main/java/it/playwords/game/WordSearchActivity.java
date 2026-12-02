package it.playwords.game;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StrikethroughSpan;
import android.text.style.StyleSpan;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/** Crucipuzzle: trova tutte le parole nascoste del tema. */
public class WordSearchActivity extends Activity implements WordSearchView.Listener {

    public static final String EXTRA_PLAYER = "player";
    private static final int HINTS = 3;

    private PlayerStore store;
    private Player player;
    private WordSearch puzzle;
    private WordSearchView grid;
    private TextView levelLabel, themeLabel, counter, wordsView;
    private Button btnHint;
    private ImageView bg;
    private AmbientView ambient;
    private Overlay overlay;
    private int hintsLeft;
    private int shownScene = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wordsearch);
        store = new PlayerStore(this);
        player = store.get(getIntent().getStringExtra(EXTRA_PLAYER));
        if (player == null) {
            finish();
            return;
        }
        grid = findViewById(R.id.grid);
        levelLabel = findViewById(R.id.levelLabel);
        themeLabel = findViewById(R.id.themeLabel);
        counter = findViewById(R.id.counter);
        wordsView = findViewById(R.id.words);
        btnHint = findViewById(R.id.btnHint);
        bg = findViewById(R.id.bg);
        ambient = findViewById(R.id.ambient);
        overlay = new Overlay(this);
        ImageUtil.showAvatar((ImageView) findViewById(R.id.avatar), player);

        grid.setListener(this);
        btnHint.setOnClickListener(v -> hint());
        loadLevel(true);
    }

    private void loadLevel(boolean intro) {
        int level = Math.min(player.wsLevel, WordSearch.LEVELS);
        puzzle = new WordSearch(level);
        grid.setPuzzle(puzzle);
        grid.setGridEnabled(true);
        hintsLeft = HINTS;

        int scene = WordSearch.sceneFor(level);
        if (scene != shownScene) {
            shownScene = scene;
            bg.setImageResource(Levels.background(scene));
            ambient.setLevel(scene);
            Sound.ambient(this, scene);
        }
        levelLabel.setText(player.name + " · Livello " + level + "/" + WordSearch.LEVELS);
        themeLabel.setText("Tema: " + puzzle.theme);
        refresh();

        if (intro) {
            String how = WordSearch.dirCountFor(level) <= 2
                    ? "Le parole sono scritte → e ↓"
                    : WordSearch.dirCountFor(level) == 3
                    ? "Le parole vanno →, ↓ e in diagonale ↘"
                    : WordSearch.dirCountFor(level) == 5
                    ? "Ora anche al contrario ← ↑ e in diagonale ↗"
                    : "Le parole vanno in tutte le direzioni!";
            overlay.show("Crucipuzzle", "Livello " + level + " · " + puzzle.theme,
                    "Trova " + puzzle.words.size() + " parole nascoste.\n" + how
                            + "\nTrascina il dito dalla prima all'ultima lettera.",
                    "Inizia ▶", overlay::hide, "Menu", this::finish);
        }
    }

    private void refresh() {
        counter.setText(puzzle.foundCount() + "/" + puzzle.words.size());
        btnHint.setText("💡 Aiuto (" + hintsLeft + ")");
        btnHint.setEnabled(hintsLeft > 0);
        btnHint.setAlpha(hintsLeft > 0 ? 1f : 0.5f);

        List<WordSearch.Placed> sorted = new ArrayList<>(puzzle.words);
        sorted.sort((a, b) -> a.word.compareTo(b.word));
        SpannableStringBuilder sb = new SpannableStringBuilder();
        for (WordSearch.Placed p : sorted) {
            if (sb.length() > 0) sb.append("     ");
            int start = sb.length();
            sb.append(p.word);
            if (p.found) {
                sb.setSpan(new StrikethroughSpan(), start, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                sb.setSpan(new ForegroundColorSpan(Color.parseColor("#A5D6A7")), start, sb.length(),
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            } else {
                sb.setSpan(new StyleSpan(Typeface.BOLD), start, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        }
        wordsView.setText(sb);
    }

    private void hint() {
        if (hintsLeft <= 0) return;
        for (WordSearch.Placed p : puzzle.words) {
            if (!p.found) {
                hintsLeft--;
                grid.showHint(p);
                refresh();
                return;
            }
        }
    }

    @Override
    public void onFound(WordSearch.Placed p) {
        refresh();
        counter.animate().scaleX(1.3f).scaleY(1.3f).setDuration(120)
                .withEndAction(() -> counter.animate().scaleX(1f).scaleY(1f).setDuration(120).start()).start();
        if (puzzle.complete()) {
            grid.setGridEnabled(false);
            int done = puzzle.level;
            player.wsDone++;
            player.wsPoints += puzzle.words.size() * 10 + 50;
            boolean allDone = done >= WordSearch.LEVELS;
            player.wsLevel = allDone ? 1 : done + 1;
            store.save(player);
            Celebration.show(this, () -> {
                if (allDone) {
                    overlay.show("Tutti i quadri completati! 👑", "Fine del crucipuzzle",
                            "Hai finito tutti i " + WordSearch.LEVELS + " livelli del crucipuzzle.\nSi ricomincia dal primo!",
                            "Ricomincia ▶", () -> loadLevel(true), "Menu", this::finish);
                } else {
                    overlay.show("Quadro completato!", "Livello " + done + " · " + puzzle.theme,
                            "Prossimo: livello " + player.wsLevel + " · " + WordSearch.themeName(player.wsLevel),
                            "Avanti ▶", () -> {
                                overlay.hide();
                                loadLevel(false);
                            }, "Menu", this::finish);
                }
            });
        }
    }

    @Override
    public void onMiss() {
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
