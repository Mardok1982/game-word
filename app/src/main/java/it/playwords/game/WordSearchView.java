package it.playwords.game;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

/** Griglia del crucipuzzle: si trascina il dito in linea retta sopra una parola. */
public class WordSearchView extends View {

    public interface Listener {
        void onFound(WordSearch.Placed p);

        void onMiss();
    }

    private static final int[] COLORS = {0x99FFB74D, 0x9981C784, 0x9964B5F6, 0x99F06292, 0x99BA68C8,
            0x994DD0E1, 0x99FFF176, 0x99FF8A65, 0x99A1887F, 0x999575CD, 0x99AED581, 0x99F48FB1};

    private WordSearch puzzle;
    private Listener listener;
    private final List<int[]> foundLines = new ArrayList<>(); // r0,c0,r1,c1,color

    private int selR0 = -1, selC0, selR1, selC1;
    private int hintR = -1, hintC;
    private boolean enabledGrid = true;
    private int missFlash = 0;

    private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint letterPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    public WordSearchView(Context c) {
        this(c, null);
    }

    public WordSearchView(Context c, AttributeSet a) {
        super(c, a);
        bgPaint.setColor(Color.parseColor("#FFF8E1"));
        letterPaint.setColor(Color.parseColor("#3E2723"));
        letterPaint.setTextAlign(Paint.Align.CENTER);
        letterPaint.setFakeBoldText(true);
        linePaint.setStrokeCap(Paint.Cap.ROUND);
        linePaint.setStyle(Paint.Style.STROKE);
    }

    public void setPuzzle(WordSearch p) {
        puzzle = p;
        foundLines.clear();
        selR0 = -1;
        hintR = -1;
        requestLayout();
        invalidate();
    }

    public void setListener(Listener l) {
        listener = l;
    }

    public void setGridEnabled(boolean e) {
        enabledGrid = e;
    }

    /** Fa lampeggiare la prima lettera di una parola (aiuto). */
    public void showHint(WordSearch.Placed p) {
        hintR = p.r0;
        hintC = p.c0;
        invalidate();
        postDelayed(() -> {
            hintR = -1;
            invalidate();
        }, 2500);
    }

    public void markFound(WordSearch.Placed p) {
        foundLines.add(new int[]{p.r0, p.c0, p.r1, p.c1, COLORS[foundLines.size() % COLORS.length]});
        invalidate();
    }

    @Override
    protected void onMeasure(int wSpec, int hSpec) {
        int w = MeasureSpec.getSize(wSpec);
        int h = MeasureSpec.getSize(hSpec);
        int s = MeasureSpec.getMode(hSpec) == MeasureSpec.UNSPECIFIED ? w : Math.min(w, h);
        setMeasuredDimension(s, s);
    }

    private float cell() {
        return puzzle == null ? 1 : getWidth() / (float) puzzle.size;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (puzzle == null) return;
        float cs = cell();
        float w = getWidth();
        rect.set(0, 0, w, w);
        canvas.drawRoundRect(rect, cs * 0.4f, cs * 0.4f, bgPaint);

        linePaint.setStrokeWidth(cs * 0.78f);
        for (int[] f : foundLines) {
            linePaint.setColor(f[4]);
            canvas.drawLine((f[1] + 0.5f) * cs, (f[0] + 0.5f) * cs, (f[3] + 0.5f) * cs, (f[2] + 0.5f) * cs, linePaint);
        }
        if (hintR >= 0) {
            bgPaint.setColor(0xFFFFD54F);
            canvas.drawCircle((hintC + 0.5f) * cs, (hintR + 0.5f) * cs, cs * 0.46f, bgPaint);
            bgPaint.setColor(Color.parseColor("#FFF8E1"));
        }
        if (selR0 >= 0) {
            linePaint.setColor(missFlash != 0 ? missFlash : 0x88FF9800);
            canvas.drawLine((selC0 + 0.5f) * cs, (selR0 + 0.5f) * cs, (selC1 + 0.5f) * cs, (selR1 + 0.5f) * cs, linePaint);
        }

        letterPaint.setTextSize(cs * 0.56f);
        float off = -(letterPaint.descent() + letterPaint.ascent()) / 2;
        for (int r = 0; r < puzzle.size; r++) {
            for (int c = 0; c < puzzle.size; c++) {
                canvas.drawText(String.valueOf(puzzle.grid[r][c]), (c + 0.5f) * cs, (r + 0.5f) * cs + off, letterPaint);
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (puzzle == null || !enabledGrid) return false;
        float cs = cell();
        int c = clamp((int) (e.getX() / cs)), r = clamp((int) (e.getY() / cs));
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                removeCallbacks(clearSel);
                missFlash = 0;
                selR0 = r;
                selC0 = c;
                selR1 = r;
                selC1 = c;
                Sound.tap(getContext(), 1);
                getParent().requestDisallowInterceptTouchEvent(true);
                invalidate();
                return true;
            case MotionEvent.ACTION_MOVE:
                if (selR0 < 0) return true;
                int before = Math.max(Math.abs(selR1 - selR0), Math.abs(selC1 - selC0));
                snap(e.getX() / cs - 0.5f, e.getY() / cs - 0.5f);
                int after = Math.max(Math.abs(selR1 - selR0), Math.abs(selC1 - selC0));
                if (after != before) Sound.tap(getContext(), after + 1);
                invalidate();
                return true;
            case MotionEvent.ACTION_UP:
                if (selR0 < 0) return true;
                WordSearch.Placed p = (selR0 == selR1 && selC0 == selC1) ? null
                        : puzzle.check(selR0, selC0, selR1, selC1);
                if (p != null) {
                    p.found = true;
                    markFound(p);
                    selR0 = -1;
                    Sound.ok(getContext());
                    if (listener != null) listener.onFound(p);
                } else if (selR0 != selR1 || selC0 != selC1) {
                    missFlash = 0x88E53935;
                    postDelayed(clearSel, 300);
                    Sound.bad(getContext());
                    if (listener != null) listener.onMiss();
                } else {
                    selR0 = -1;
                }
                invalidate();
                return true;
            case MotionEvent.ACTION_CANCEL:
                selR0 = -1;
                invalidate();
                return true;
        }
        return super.onTouchEvent(e);
    }

    private final Runnable clearSel = () -> {
        selR0 = -1;
        missFlash = 0;
        invalidate();
    };

    /** Aggancia la selezione alla direzione più vicina tra le 8 possibili. */
    private void snap(float fx, float fy) {
        float dx = fx - selC0, dy = fy - selR0;
        double ang = Math.atan2(dy, dx);
        int oct = (int) Math.round(ang / (Math.PI / 4));
        int sc = (int) Math.round(Math.cos(oct * Math.PI / 4));
        int sr = (int) Math.round(Math.sin(oct * Math.PI / 4));
        float len = (sc != 0 && sr != 0)
                ? (Math.abs(dx) + Math.abs(dy)) / 2f
                : Math.max(Math.abs(dx), Math.abs(dy));
        int n = Math.round(len);
        // non uscire dalla griglia
        while (n > 0 && (selR0 + sr * n < 0 || selR0 + sr * n >= puzzle.size
                || selC0 + sc * n < 0 || selC0 + sc * n >= puzzle.size)) n--;
        selR1 = selR0 + sr * n;
        selC1 = selC0 + sc * n;
    }

    private int clamp(int v) {
        return Math.max(0, Math.min(puzzle.size - 1, v));
    }
}
