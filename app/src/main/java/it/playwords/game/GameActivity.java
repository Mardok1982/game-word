package it.playwords.game;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Il gioco: 10 livelli da 10 prove, con tempo che scende e obiettivo che sale. */
public class GameActivity extends Activity implements BoardView.Listener {

    public static final String EXTRA_PLAYER = "player";

    private PlayerStore store;
    private Player player;
    private Dictionary dict;
    private final WordGame game = new WordGame();

    private ImageView bg;
    private AmbientView ambient;
    private BoardView board;
    private TextView timerView, scoreView, wordView, statusView, foundView, levelLabel;
    private ProgressBar progress;
    private Button btnNext;
    private View overlay, card;
    private TextView ovTitle, ovSubtitle, ovText;
    private Button ovButton, ovButton2;

    // stato della prova in corso
    private String[] tiles;
    private final Set<String> solutions = new HashSet<>();
    private String[] nextTiles;
    private final Set<String> nextSolutions = new HashSet<>();
    private final Map<String, Integer> found = new LinkedHashMap<>();
    private int score;
    private int target;
    private long remainingMs;
    private CountDownTimer timer;
    private boolean playing;
    private boolean targetReached;
    private int shownLevel = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);
        store = new PlayerStore(this);
        player = store.get(getIntent().getStringExtra(EXTRA_PLAYER));
        if (player == null) {
            finish();
            return;
        }

        bg = findViewById(R.id.bg);
        ambient = findViewById(R.id.ambient);
        board = findViewById(R.id.board);
        timerView = findViewById(R.id.timer);
        scoreView = findViewById(R.id.score);
        wordView = findViewById(R.id.word);
        statusView = findViewById(R.id.status);
        foundView = findViewById(R.id.found);
        levelLabel = findViewById(R.id.levelLabel);
        progress = findViewById(R.id.progress);
        btnNext = findViewById(R.id.btnNext);
        overlay = findViewById(R.id.overlay);
        card = findViewById(R.id.card);
        ovTitle = findViewById(R.id.ovTitle);
        ovSubtitle = findViewById(R.id.ovSubtitle);
        ovText = findViewById(R.id.ovText);
        ovButton = findViewById(R.id.ovButton);
        ovButton2 = findViewById(R.id.ovButton2);

        ImageUtil.showAvatar((ImageView) findViewById(R.id.avatar), player);
        ((TextView) findViewById(R.id.playerName)).setText(player.name);

        board.setListener(this);
        board.setBoardEnabled(false);
        btnNext.setOnClickListener(v -> finishRound(true));

        updateHeader();
        bg.setImageResource(Levels.background(Levels.level(player.round)));
        shownLevel = Levels.level(player.round);
        ambient.setLevel(shownLevel);
        Sound.preload(this);

        showOverlay("Caricamento…", "", "Preparo il dizionario", null, null, null, null);
        new Thread(() -> {
            try {
                Dictionary d = Dictionary.get(getApplicationContext());
                runOnUiThread(() -> {
                    dict = d;
                    showIntro();
                });
            } catch (Exception e) {
                runOnUiThread(() -> showOverlay("Ops!", "", "Non riesco a caricare il dizionario.",
                        "Esci", this::finish, null, null));
            }
        }).start();
    }

    // ------------------------------------------------------------------ flusso

    /** Schermata prima di ogni prova (o del nuovo livello). */
    private void showIntro() {
        int level = Levels.level(player.round);
        int inLevel = Levels.roundInLevel(player.round);
        target = Levels.target(player.round);
        int secs = Levels.seconds(player.round);

        if (level != shownLevel) {
            shownLevel = level;
            crossfadeBackground(Levels.background(level));
            ambient.animate().alpha(0f).setDuration(250).withEndAction(() -> {
                ambient.setLevel(level);
                Sound.ambient(this, level);
                ambient.animate().alpha(1f).setDuration(450).start();
            }).start();
        }
        updateHeader();
        resetRoundViews();
        prepareNextBoard();

        int size = Levels.gridSize(player.round);
        String details = "Griglia " + size + "×" + size + " · Obiettivo: " + target + " punti\nTempo: " + formatTime(secs * 1000L);
        if (inLevel == 1) {
            showOverlay("Livello " + level, Levels.name(level),
                    "Prova 1 di 10\n" + details, "Via! ▶", this::startRound,
                    "Menu", this::finish);
        } else {
            showOverlay("Prova " + inLevel + "/10", "Livello " + level + " · " + Levels.name(level),
                    details, "Via! ▶", this::startRound, "Menu", this::finish);
        }
    }

    /** Genera la griglia in anticipo mentre il giocatore legge la schermata. */
    private void prepareNextBoard() {
        nextTiles = null;
        final int size = Levels.gridSize(player.round);
        final int minWords = Levels.minWords(player.round);
        new Thread(() -> {
            Set<String> sol = new HashSet<>();
            String[] t = game.newBoard(dict, size, minWords, sol);
            runOnUiThread(() -> {
                nextTiles = t;
                nextSolutions.clear();
                nextSolutions.addAll(sol);
            });
        }).start();
    }

    private void startRound() {
        if (nextTiles == null) {
            // la griglia non è ancora pronta: riproviamo tra un attimo
            board.postDelayed(this::startRound, 100);
            return;
        }
        hideOverlay();
        tiles = nextTiles;
        solutions.clear();
        solutions.addAll(nextSolutions);
        found.clear();
        score = 0;
        targetReached = false;
        int available = 0;
        for (String w : solutions) if (dict.isCommon(w)) available += WordGame.wordPoints(w);
        target = Levels.target(player.round, available);
        board.setTiles(tiles);
        board.setBoardEnabled(true);
        playing = true;
        remainingMs = Levels.seconds(player.round) * 1000L;
        statusView.setText("Trascina il dito sulle lettere vicine");
        updateScore();
        startTimer();
    }

    private void finishRound(boolean early) {
        if (!playing) return;
        playing = false;
        if (timer != null) timer.cancel();
        board.setBoardEnabled(false);
        btnNext.setVisibility(View.GONE);
        wordView.setText("");

        String missed = missedWords(6);

        if (score >= target) {
            int bonus = early ? (int) (remainingMs / 1000 / 3) : 0;
            int total = score + bonus;
            player.runScore += total;
            player.wordsPoints += total;
            player.round++;
            player.bestRound = Math.max(player.bestRound, player.round);
            player.bestScore = Math.max(player.bestScore, player.runScore);

            if (player.round >= Levels.TOTAL_ROUNDS) {
                // Tutti i 10 livelli completati!
                int finalScore = player.runScore;
                player.wins++;
                player.round = 0;
                player.runScore = 0;
                store.save(player);
                Intent i = new Intent(this, WinActivity.class);
                i.putExtra(WinActivity.EXTRA_PLAYER, player.id);
                i.putExtra(WinActivity.EXTRA_SCORE, finalScore);
                startActivity(i);
                finish();
                return;
            }
            store.save(player);

            StringBuilder sb = new StringBuilder();
            sb.append("Punti: ").append(score);
            if (bonus > 0) sb.append("\nBonus tempo: +").append(bonus);
            sb.append("\nTotale partita: ").append(player.runScore);
            if (!missed.isEmpty()) sb.append("\n\nTi sono sfuggite: ").append(missed);
            boolean levelDone = Levels.roundInLevel(player.round) == 1;
            Celebration.show(this, () -> showOverlay(levelDone ? "Livello completato! 🎉" : "Prova superata! 🎉",
                    levelDone ? "Si passa al livello " + Levels.level(player.round) : "",
                    sb.toString(), "Avanti ▶", this::showIntro, "Menu", this::finish));
        } else {
            String txt = "Hai fatto " + score + " punti su " + target + ".\nRiprova con una griglia nuova!";
            if (!missed.isEmpty()) txt += "\n\nParole possibili: " + missed;
            showOverlay("Tempo scaduto!", "", txt, "Riprova ▶", this::showIntro, "Menu", this::finish);
        }
    }

    // ------------------------------------------------------------------ timer

    private void startTimer() {
        if (timer != null) timer.cancel();
        timer = new CountDownTimer(remainingMs, 200) {
            @Override
            public void onTick(long ms) {
                remainingMs = ms;
                showTime(ms);
            }

            @Override
            public void onFinish() {
                remainingMs = 0;
                showTime(0);
                finishRound(false);
            }
        }.start();
    }

    private void showTime(long ms) {
        timerView.setText(formatTime(ms));
        timerView.setTextColor(ms <= 10_000 ? 0xFFFF8A80 : 0xFFFFFFFF);
    }

    private static String formatTime(long ms) {
        long s = (ms + 999) / 1000;
        return String.format(Locale.ITALY, "%d:%02d", s / 60, s % 60);
    }

    // ------------------------------------------------------------------ parole

    @Override
    public void onWordChanged(String word) {
        wordView.setText(word.toUpperCase());
    }

    @Override
    public int onWordSubmitted(String word, List<Integer> path) {
        if (!playing) return BoardView.RESULT_INVALID;
        if (word.length() < 3 || !dict.contains(word)) return BoardView.RESULT_INVALID;
        if (found.containsKey(word)) return BoardView.RESULT_ALREADY;

        int pts = WordGame.wordPoints(tiles, path);
        found.put(word, pts);
        score += pts;
        updateScore();

        if (!targetReached && score >= target) {
            targetReached = true;
            statusView.setText("🎯 Obiettivo raggiunto! Continua o vai avanti");
            btnNext.setVisibility(View.VISIBLE);
            btnNext.setScaleX(0.6f);
            btnNext.setScaleY(0.6f);
            btnNext.animate().scaleX(1f).scaleY(1f).setDuration(350)
                    .setInterpolator(new OvershootInterpolator()).start();
        }
        return BoardView.RESULT_NEW;
    }

    private String missedWords(int max) {
        List<String> missed = new ArrayList<>();
        for (String w : solutions) {
            if (!found.containsKey(w) && dict.isCommon(w)) missed.add(w);
        }
        Collections.sort(missed, (a, b) -> b.length() != a.length()
                ? b.length() - a.length() : a.compareTo(b));
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.min(max, missed.size()); i++) {
            if (i > 0) sb.append(", ");
            sb.append(missed.get(i).toUpperCase());
        }
        return sb.toString();
    }

    // ------------------------------------------------------------------ interfaccia

    private void updateHeader() {
        levelLabel.setText(player.progressLabel() + " · " + player.runScore + " pt");
    }

    private void resetRoundViews() {
        found.clear();
        score = 0;
        target = Levels.target(player.round);
        foundView.setText("");
        wordView.setText("");
        statusView.setText("");
        btnNext.setVisibility(View.GONE);
        showTime(Levels.seconds(player.round) * 1000L);
        updateScore();
    }

    private void updateScore() {
        scoreView.setText(score + " / " + target);
        progress.setProgress(Math.min(100, target == 0 ? 100 : score * 100 / target));
        StringBuilder sb = new StringBuilder();
        List<String> list = new ArrayList<>(found.keySet());
        Collections.reverse(list);
        for (String w : list) {
            if (sb.length() > 0) sb.append("   ");
            sb.append(w.toUpperCase()).append(" +").append(found.get(w));
        }
        foundView.setText(sb.length() == 0 ? "Le parole trovate appariranno qui" : sb.toString());
    }

    private void crossfadeBackground(int res) {
        bg.animate().alpha(0f).setDuration(250).withEndAction(() -> {
            bg.setImageResource(res);
            bg.animate().alpha(1f).setDuration(450).start();
        }).start();
    }

    private void showOverlay(String title, String subtitle, String text,
                             String button, Runnable action,
                             String button2, Runnable action2) {
        ovTitle.setText(title);
        ovSubtitle.setText(subtitle);
        ovSubtitle.setVisibility(subtitle.isEmpty() ? View.GONE : View.VISIBLE);
        ovText.setText(text);
        if (button != null) {
            ovButton.setVisibility(View.VISIBLE);
            ovButton.setText(button);
            ovButton.setOnClickListener(v -> action.run());
        } else {
            ovButton.setVisibility(View.GONE);
        }
        if (button2 != null) {
            ovButton2.setVisibility(View.VISIBLE);
            ovButton2.setText(button2);
            ovButton2.setOnClickListener(v -> action2.run());
        } else {
            ovButton2.setVisibility(View.GONE);
        }
        boolean wasVisible = overlay.getVisibility() == View.VISIBLE;
        overlay.setVisibility(View.VISIBLE);
        if (!wasVisible) {
            overlay.setAlpha(0f);
            overlay.animate().alpha(1f).setDuration(200).start();
        }
        card.setScaleX(0.85f);
        card.setScaleY(0.85f);
        card.animate().scaleX(1f).scaleY(1f).setDuration(300)
                .setInterpolator(new OvershootInterpolator()).start();
    }

    private void hideOverlay() {
        overlay.animate().alpha(0f).setDuration(180)
                .withEndAction(() -> overlay.setVisibility(View.GONE)).start();
    }

    // ------------------------------------------------------------------ ciclo di vita

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (!playing) {
            super.onBackPressed();
            return;
        }
        if (timer != null) timer.cancel();
        new AlertDialog.Builder(this)
                .setTitle("Uscire dalla prova?")
                .setMessage("La prova in corso andrà persa (i livelli superati restano salvati).")
                .setPositiveButton("Esci", (d, w) -> {
                    playing = false;
                    finish();
                })
                .setNegativeButton("Continua", (d, w) -> startTimer())
                .setOnCancelListener(d -> startTimer())
                .show();
    }

    @Override
    protected void onPause() {
        super.onPause();
        Sound.stopAmbient();
        if (timer != null) timer.cancel();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (shownLevel > 0) Sound.ambient(this, shownLevel);
        if (playing && remainingMs > 0) startTimer();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) timer.cancel();
    }
}
