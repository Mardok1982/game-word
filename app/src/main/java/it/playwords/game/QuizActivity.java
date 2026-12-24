package it.playwords.game;

import android.animation.ObjectAnimator;
import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Quiz Film sugli attori dagli anni '40 agli anni '60: livelli da 10 domande.
 * Più si va avanti, meno tempo c'è per rispondere e più risposte giuste servono.
 */
public class QuizActivity extends Activity {

    public static final String EXTRA_PLAYER = "player";
    private static final int PER_LEVEL = 10;
    /** Risposte giuste per passare: 7 nei primi livelli, poi 8, negli ultimi 9. */
    private int toPass() {
        int l = level();
        return l <= 5 ? 7 : (l <= 10 ? 8 : 9);
    }

    /** Secondi per rispondere: da 15 al primo livello fino a 8 all'ultimo. */
    private long timeMs() {
        int l = level();
        return Math.max(8, 15 - (l - 1) / 2) * 1000L;
    }

    static class Question {
        String decade, text;
        String[] answers; // answers[0] = giusta
    }

    private static List<Question> bank; // in ordine di livello

    private PlayerStore store;
    private Player player;
    private Overlay overlay;
    private TextView levelLabel, decadeLabel, scoreView, qNumber, questionView;
    private ProgressBar timeBar;
    private final Button[] buttons = new Button[4];
    private ImageView bg;
    private AmbientView ambient;

    private List<Question> levelQs;
    private int index, correct;
    private String[] shown;      // risposte nell'ordine mostrato
    private int correctPos;
    private boolean answering;
    private CountDownTimer timer;
    private ObjectAnimator barAnim;
    private final Random rnd = new Random();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);
        store = new PlayerStore(this);
        player = store.get(getIntent().getStringExtra(EXTRA_PLAYER));
        if (player == null) {
            finish();
            return;
        }
        overlay = new Overlay(this);
        levelLabel = findViewById(R.id.levelLabel);
        decadeLabel = findViewById(R.id.decadeLabel);
        scoreView = findViewById(R.id.score);
        qNumber = findViewById(R.id.qNumber);
        questionView = findViewById(R.id.question);
        timeBar = findViewById(R.id.timeBar);
        bg = findViewById(R.id.bg);
        ambient = findViewById(R.id.ambient);
        int[] ids = {R.id.a0, R.id.a1, R.id.a2, R.id.a3};
        for (int i = 0; i < 4; i++) {
            final int pos = i;
            buttons[i] = findViewById(ids[i]);
            buttons[i].setOnClickListener(v -> answer(pos));
        }
        ImageUtil.showAvatar((ImageView) findViewById(R.id.avatar), player);

        try {
            loadBank();
        } catch (Exception e) {
            overlay.show("Ops!", "", "Non riesco a caricare le domande.", "Esci", this::finish, null, null);
            return;
        }
        showIntro();
    }

    public static int levels() {
        return bank == null ? 16 : (bank.size() + PER_LEVEL - 1) / PER_LEVEL;
    }

    /** Legge quiz.json e mescola le domande di ogni decennio (sempre allo stesso modo). */
    private void loadBank() throws Exception {
        if (bank != null) return;
        InputStream in = getAssets().open("quiz.json");
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int r;
        while ((r = in.read(buf)) != -1) out.write(buf, 0, r);
        in.close();
        JSONArray arr = new JSONArray(new String(out.toByteArray(), StandardCharsets.UTF_8));
        Map<String, List<Question>> byDecade = new LinkedHashMap<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.getJSONObject(i);
            Question q = new Question();
            q.decade = o.getString("d");
            q.text = o.getString("q");
            JSONArray a = o.getJSONArray("a");
            q.answers = new String[a.length()];
            for (int k = 0; k < a.length(); k++) q.answers[k] = a.getString(k);
            List<Question> l = byDecade.get(q.decade);
            if (l == null) {
                l = new ArrayList<>();
                byDecade.put(q.decade, l);
            }
            l.add(q);
        }
        List<Question> all = new ArrayList<>();
        Random fixed = new Random(2026);
        for (List<Question> l : byDecade.values()) {
            Collections.shuffle(l, fixed);
            all.addAll(l);
        }
        bank = all;
    }

    private int level() {
        return Math.max(1, Math.min(player.quizLevel, levels()));
    }

    private void showIntro() {
        int level = level();
        int from = (level - 1) * PER_LEVEL;
        levelQs = new ArrayList<>(bank.subList(from, Math.min(bank.size(), from + PER_LEVEL)));
        Collections.shuffle(levelQs, rnd);
        index = 0;
        correct = 0;

        int scene = (level - 1) % 10 + 1;
        bg.setImageResource(Levels.background(scene));
        ambient.setLevel(scene);
        currentScene = scene;
        Sound.ambient(this, scene);
        String decade = levelQs.get(0).decade;
        levelLabel.setText(player.name + " · Quiz Attori · Livello " + level + "/" + levels());
        decadeLabel.setText("🎬 " + decade);
        updateScore();
        questionView.setText("");
        qNumber.setText("");
        for (Button b : buttons) b.setVisibility(View.INVISIBLE);

        overlay.show("Quiz Attori", "Livello " + level + " · " + decade,
                PER_LEVEL + " domande sugli attori, " + timeMs() / 1000 + " secondi ciascuna.\nNe servono almeno " + toPass() + " giuste per passare!",
                "Via! ▶", () -> {
                    overlay.hide();
                    showQuestion();
                }, "Menu", this::finish);
    }

    private void showQuestion() {
        Question q = levelQs.get(index);
        qNumber.setText("Domanda " + (index + 1) + " di " + levelQs.size());
        questionView.setText(q.text);
        List<String> opts = new ArrayList<>();
        Collections.addAll(opts, q.answers);
        Collections.shuffle(opts, rnd);
        shown = opts.toArray(new String[0]);
        correctPos = opts.indexOf(q.answers[0]);
        for (int i = 0; i < 4; i++) {
            buttons[i].setVisibility(View.VISIBLE);
            buttons[i].setText(shown[i]);
            buttons[i].setBackgroundResource(R.drawable.btn_answer);
            buttons[i].setTextColor(0xFF311B92);
            buttons[i].setEnabled(true);
            buttons[i].setAlpha(0f);
            buttons[i].setTranslationY(30f);
            buttons[i].animate().alpha(1f).translationY(0f).setStartDelay(60L * i).setDuration(220).start();
        }
        questionView.setAlpha(0f);
        questionView.animate().alpha(1f).setDuration(200).start();
        answering = true;
        startTimer();
    }

    private void startTimer() {
        stopTimer();
        timeBar.setProgress(1000);
        barAnim = ObjectAnimator.ofInt(timeBar, "progress", 1000, 0);
        barAnim.setDuration(timeMs());
        barAnim.setInterpolator(new LinearInterpolator());
        barAnim.start();
        timer = new CountDownTimer(timeMs(), 1000) {
            @Override
            public void onTick(long ms) {
            }

            @Override
            public void onFinish() {
                answer(-1); // tempo scaduto
            }
        }.start();
    }

    private void stopTimer() {
        if (timer != null) timer.cancel();
        if (barAnim != null) barAnim.cancel();
    }

    private void answer(int pos) {
        if (!answering) return;
        answering = false;
        stopTimer();
        for (Button b : buttons) b.setEnabled(false);
        boolean ok = pos == correctPos;
        if (ok) Sound.ok(this);
        else Sound.bad(this);
        if (ok) {
            correct++;
            player.quizCorrect++;
        }
        buttons[correctPos].setBackgroundResource(R.drawable.btn_answer_ok);
        buttons[correctPos].setTextColor(0xFFFFFFFF);
        if (!ok && pos >= 0) {
            buttons[pos].setBackgroundResource(R.drawable.btn_answer_bad);
            buttons[pos].setTextColor(0xFFFFFFFF);
        }
        if (pos < 0) qNumber.setText("⏰ Tempo scaduto!");
        View target = buttons[ok ? pos : correctPos];
        target.animate().scaleX(1.05f).scaleY(1.05f).setDuration(140)
                .withEndAction(() -> target.animate().scaleX(1f).scaleY(1f).setDuration(140).start()).start();
        updateScore();
        questionView.postDelayed(this::next, ok ? 900 : 1600);
    }

    private void next() {
        if (isFinishing()) return;
        index++;
        if (index < levelQs.size()) {
            showQuestion();
            return;
        }
        finishLevel();
    }

    private void finishLevel() {
        for (Button b : buttons) b.setVisibility(View.INVISIBLE);
        int level = level();
        player.quizPoints += correct * 10 + (correct >= toPass() ? 50 : 0);
        if (correct >= toPass()) {
            boolean last = level >= levels();
            player.quizLevel = last ? 1 : level + 1;
            if (last) player.quizRounds++;
            store.save(player);
            Celebration.show(this, () -> {
                if (last) {
                    overlay.show("Quiz completato! 👑", "Tutti i " + levels() + " livelli superati",
                            "Hai risposto giusto a " + correct + " domande su " + levelQs.size()
                                    + ".\nUn vero mito del cinema! Si ricomincia dal primo livello.",
                            "Ricomincia ▶", this::showIntro, "Menu", this::finish);
                } else {
                    overlay.show("Livello superato!", correct + " risposte giuste su " + levelQs.size(),
                            "Prossimo: livello " + player.quizLevel,
                            "Avanti ▶", this::showIntro, "Menu", this::finish);
                }
            });
        } else {
            store.save(player);
            overlay.show("Quasi!", correct + " risposte giuste su " + levelQs.size(),
                    "Ne servono almeno " + toPass() + ". Riprova il livello!",
                    "Riprova ▶", this::showIntro, "Menu", this::finish);
        }
    }

    private void updateScore() {
        scoreView.setText("✔ " + correct);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (!answering) {
            super.onBackPressed();
            return;
        }
        stopTimer();
        answering = false;
        new AlertDialog.Builder(this)
                .setTitle("Uscire dal quiz?")
                .setMessage("Il livello in corso andrà perso.")
                .setPositiveButton("Esci", (d, w) -> finish())
                .setNegativeButton("Continua", (d, w) -> showQuestion())
                .setOnCancelListener(d -> showQuestion())
                .show();
    }

    @Override
    protected void onPause() {
        super.onPause();
        Sound.stopAmbient();
        // se l'app va in pausa durante una domanda, alla ripresa la domanda riparte
        if (answering) {
            stopTimer();
            answering = false;
            pausedMidQuestion = true;
        }
    }

    private boolean pausedMidQuestion;
    private int currentScene = 1;

    @Override
    protected void onResume() {
        super.onResume();
        Sound.ambient(this, currentScene);
        if (pausedMidQuestion) {
            pausedMidQuestion = false;
            showQuestion();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopTimer();
    }
}
