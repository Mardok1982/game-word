package it.playwords.game;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import java.util.Random;

/** Coriandoli che cadono, per la festa finale. */
public class ConfettiView extends View {

    private static final int N = 90;
    private static final int[] COLORS = {0xFFFFD54F, 0xFFFF7043, 0xFF66BB6A, 0xFF42A5F5,
            0xFFAB47BC, 0xFFEC407A, 0xFFFFFFFF};

    private final float[] x = new float[N], y = new float[N], vy = new float[N],
            vx = new float[N], rot = new float[N], vr = new float[N], size = new float[N];
    private final int[] color = new int[N];
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random rnd = new Random();
    private boolean started;
    private long last;

    public ConfettiView(Context c) {
        this(c, null);
    }

    public ConfettiView(Context c, AttributeSet a) {
        super(c, a);
    }

    private void init() {
        float d = getResources().getDisplayMetrics().density;
        for (int i = 0; i < N; i++) {
            x[i] = rnd.nextFloat() * getWidth();
            y[i] = -rnd.nextFloat() * getHeight();
            vy[i] = (120 + rnd.nextFloat() * 180) * d;
            vx[i] = (rnd.nextFloat() - 0.5f) * 60 * d;
            rot[i] = rnd.nextFloat() * 360;
            vr[i] = (rnd.nextFloat() - 0.5f) * 400;
            size[i] = (5 + rnd.nextFloat() * 6) * d;
            color[i] = COLORS[rnd.nextInt(COLORS.length)];
        }
        started = true;
        last = System.nanoTime();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (getWidth() == 0) return;
        if (!started) init();
        long now = System.nanoTime();
        float dt = Math.min(0.05f, (now - last) / 1e9f);
        last = now;
        for (int i = 0; i < N; i++) {
            y[i] += vy[i] * dt;
            x[i] += vx[i] * dt;
            rot[i] += vr[i] * dt;
            if (y[i] > getHeight() + 20) {
                y[i] = -20;
                x[i] = rnd.nextFloat() * getWidth();
            }
            paint.setColor(color[i]);
            canvas.save();
            canvas.translate(x[i], y[i]);
            canvas.rotate(rot[i]);
            canvas.drawRect(-size[i], -size[i] * 0.45f, size[i], size[i] * 0.45f, paint);
            canvas.restore();
        }
        postInvalidateOnAnimation();
    }
}
