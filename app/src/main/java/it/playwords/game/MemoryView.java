package it.playwords.game;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

/** Tavolo del Memory: carte che si girano con un'animazione. */
public class MemoryView extends View {

    public interface Listener {
        void onCardTapped(int index);
    }

    public static final int HIDDEN = 0, SHOWN = 1, MATCHED = 2;

    private String[] faces = new String[0];
    private int[] state = new int[0];
    private float[] flip = new float[0];     // 0 = dorso, 1 = figura
    private float[] shake = new float[0];    // secondi rimanenti di "scossa" (coppia sbagliata)
    private float[] pop = new float[0];      // secondi rimanenti di "salto" (coppia giusta)
    private int cols = 4, rows = 3;
    private Listener listener;
    private boolean locked;
    private long lastNs;

    private final Paint cardPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint emojiPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private float cardW, cardH, gap, offX;
    private LinearGradient backShader;
    private final float d;

    public MemoryView(Context c) {
        this(c, null);
    }

    public MemoryView(Context c, AttributeSet a) {
        super(c, a);
        d = getResources().getDisplayMetrics().density;
        borderPaint.setStyle(Paint.Style.STROKE);
        emojiPaint.setTextAlign(Paint.Align.CENTER);
        mPaint.setTextAlign(Paint.Align.CENTER);
        mPaint.setColor(0xFFFFD54F);
        try {
            mPaint.setTypeface(Typeface.createFromAsset(c.getAssets(), "fonts/bangers.ttf"));
        } catch (Exception e) {
            mPaint.setFakeBoldText(true);
        }
    }

    public void setListener(Listener l) {
        listener = l;
    }

    public void setCards(String[] f, int cols, int rows) {
        faces = f;
        this.cols = cols;
        this.rows = rows;
        state = new int[f.length];
        flip = new float[f.length];
        shake = new float[f.length];
        pop = new float[f.length];
        backShader = null;
        requestLayout();
        invalidate();
    }

    public void setLocked(boolean l) {
        locked = l;
    }

    public void setState(int i, int s) {
        state[i] = s;
        if (s == MATCHED) pop[i] = 0.35f;
        startAnim();
    }

    public int getState(int i) {
        return state[i];
    }

    public void shake(int i) {
        shake[i] = 0.35f;
        startAnim();
    }

    /** Mostra o nasconde tutte le carte non ancora trovate (anteprima iniziale). */
    public void showAll(boolean show) {
        for (int i = 0; i < state.length; i++) {
            if (state[i] != MATCHED) state[i] = show ? SHOWN : HIDDEN;
        }
        startAnim();
    }

    private void startAnim() {
        lastNs = System.nanoTime();
        invalidate();
    }

    @Override
    protected void onMeasure(int wSpec, int hSpec) {
        int w = MeasureSpec.getSize(wSpec);
        int hMax = MeasureSpec.getMode(hSpec) == MeasureSpec.UNSPECIFIED ? Integer.MAX_VALUE
                : MeasureSpec.getSize(hSpec);
        gap = 8 * d;
        float cw = (w - gap * (cols + 1)) / cols;
        float ch = cw * 1.2f;
        float totalH = ch * rows + gap * (rows + 1);
        if (totalH > hMax) { // rimpiccioliamo per stare nello spazio disponibile
            ch = (hMax - gap * (rows + 1)) / rows;
            cw = ch / 1.2f;
            totalH = hMax;
        }
        cardW = cw;
        cardH = ch;
        offX = (w - (cw * cols + gap * (cols + 1))) / 2f;
        setMeasuredDimension(w, (int) totalH);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        long now = System.nanoTime();
        float dt = lastNs == 0 ? 0 : Math.min(0.05f, (now - lastNs) / 1e9f);
        lastNs = now;
        boolean animating = false;

        if (backShader == null) {
            backShader = new LinearGradient(0, 0, 0, cardH, 0xFF7E57C2, 0xFF4527A0, Shader.TileMode.CLAMP);
        }
        emojiPaint.setTextSize(cardW * 0.55f);
        mPaint.setTextSize(cardW * 0.5f);

        for (int i = 0; i < faces.length; i++) {
            float target = state[i] == HIDDEN ? 0f : 1f;
            if (flip[i] != target) {
                float step = dt * 4.5f;
                flip[i] = target > flip[i] ? Math.min(target, flip[i] + step) : Math.max(target, flip[i] - step);
                animating = true;
            }
            float sx = 0, sc = 1;
            if (shake[i] > 0) {
                shake[i] = Math.max(0, shake[i] - dt);
                sx = (float) Math.sin(shake[i] * 60) * 6 * d * (shake[i] / 0.35f);
                animating = true;
            }
            if (pop[i] > 0) {
                pop[i] = Math.max(0, pop[i] - dt);
                sc = 1 + 0.12f * (float) Math.sin(Math.PI * (1 - pop[i] / 0.35f));
                animating = true;
            }

            int c = i % cols, r = i / cols;
            float x = offX + gap + c * (cardW + gap), y = gap + r * (cardH + gap);
            float cx = x + cardW / 2 + sx, cy = y + cardH / 2;
            float squash = Math.abs((float) Math.cos(flip[i] * Math.PI)); // si "chiude" a metà giro
            boolean front = flip[i] > 0.5f;

            canvas.save();
            canvas.translate(cx, cy);
            canvas.scale(squash * sc, sc);
            rect.set(-cardW / 2, -cardH / 2, cardW / 2, cardH / 2);
            float rad = cardW * 0.16f;

            // ombra
            cardPaint.setShader(null);
            cardPaint.setColor(0x44000000);
            rect.offset(0, 3 * d);
            canvas.drawRoundRect(rect, rad, rad, cardPaint);
            rect.offset(0, -3 * d);

            if (front) {
                cardPaint.setColor(state[i] == MATCHED ? 0xFFF1F8E9 : 0xFFFFF8E1);
                canvas.drawRoundRect(rect, rad, rad, cardPaint);
                borderPaint.setStrokeWidth(3 * d);
                borderPaint.setColor(state[i] == MATCHED ? 0xFF66BB6A : 0xFFFFB74D);
                canvas.drawRoundRect(rect, rad, rad, borderPaint);
                float off = -(emojiPaint.descent() + emojiPaint.ascent()) / 2;
                emojiPaint.setAlpha(255);
                canvas.drawText(faces[i], 0, off, emojiPaint);
            } else {
                canvas.save();
                canvas.translate(-cardW / 2, -cardH / 2);
                cardPaint.setShader(backShader);
                rect.set(0, 0, cardW, cardH);
                canvas.drawRoundRect(rect, rad, rad, cardPaint);
                cardPaint.setShader(null);
                canvas.restore();
                rect.set(-cardW / 2, -cardH / 2, cardW / 2, cardH / 2);
                borderPaint.setStrokeWidth(3 * d);
                borderPaint.setColor(0xFFFFD54F);
                RectF inner = new RectF(rect);
                inner.inset(5 * d, 5 * d);
                canvas.drawRoundRect(inner, rad * 0.7f, rad * 0.7f, borderPaint);
                float off = -(mPaint.descent() + mPaint.ascent()) / 2;
                canvas.drawText("M", 0, off, mPaint);
            }
            canvas.restore();
        }
        if (animating) postInvalidateOnAnimation();
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (e.getActionMasked() != MotionEvent.ACTION_UP) return true;
        if (locked || listener == null) return true;
        float x = e.getX() - offX - gap / 2, y = e.getY() - gap / 2;
        int c = (int) (x / (cardW + gap)), r = (int) (y / (cardH + gap));
        if (c < 0 || r < 0 || c >= cols || r >= rows) return true;
        int i = r * cols + c;
        if (i < faces.length) listener.onCardTapped(i);
        return true;
    }
}
