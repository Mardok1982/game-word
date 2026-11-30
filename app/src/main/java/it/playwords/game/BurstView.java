package it.playwords.game;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

import java.util.Random;

/** Esplosione dal centro: onda d'urto, coriandoli e stelline che volano via e ricadono. */
public class BurstView extends View {

    private static final int N = 110;
    private static final int[] COLORS = {0xFFFFD54F, 0xFFFF7043, 0xFF66BB6A, 0xFF42A5F5,
            0xFFAB47BC, 0xFFEC407A, 0xFFFFFFFF, 0xFFFFEB3B};

    private final float[] x = new float[N], y = new float[N], vx = new float[N], vy = new float[N],
            rot = new float[N], vr = new float[N], size = new float[N];
    private final int[] color = new int[N];
    private final boolean[] star = new boolean[N];
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path starPath = new Path();
    private final Random rnd = new Random();
    private long startNs, lastNs;
    private boolean started;
    private final float d;

    public BurstView(Context c) {
        super(c);
        d = getResources().getDisplayMetrics().density;
        ring.setStyle(Paint.Style.STROKE);
        // stellina a 5 punte di raggio 1
        for (int i = 0; i < 10; i++) {
            double a = -Math.PI / 2 + i * Math.PI / 5;
            float r = i % 2 == 0 ? 1f : 0.45f;
            float px = (float) Math.cos(a) * r, py = (float) Math.sin(a) * r;
            if (i == 0) starPath.moveTo(px, py);
            else starPath.lineTo(px, py);
        }
        starPath.close();
    }

    private void init() {
        float cx = getWidth() / 2f, cy = getHeight() / 2f;
        for (int i = 0; i < N; i++) {
            double a = rnd.nextDouble() * Math.PI * 2;
            float speed = (350 + rnd.nextFloat() * 750) * d;
            x[i] = cx;
            y[i] = cy;
            vx[i] = (float) Math.cos(a) * speed;
            vy[i] = (float) Math.sin(a) * speed - 150 * d;
            rot[i] = rnd.nextFloat() * 360;
            vr[i] = (rnd.nextFloat() - 0.5f) * 720;
            size[i] = (5 + rnd.nextFloat() * 7) * d;
            color[i] = COLORS[rnd.nextInt(COLORS.length)];
            star[i] = rnd.nextFloat() < 0.3f;
        }
        startNs = lastNs = System.nanoTime();
        started = true;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (getWidth() == 0) return;
        if (!started) init();
        long now = System.nanoTime();
        float dt = Math.min(0.05f, (now - lastNs) / 1e9f);
        float age = (now - startNs) / 1e9f;
        lastNs = now;

        // onda d'urto
        if (age < 0.6f) {
            float p = age / 0.6f;
            ring.setColor(0xFFFFFFFF);
            ring.setAlpha((int) (200 * (1 - p)));
            ring.setStrokeWidth((18 - 14 * p) * d);
            canvas.drawCircle(getWidth() / 2f, getHeight() / 2f, p * getWidth() * 0.75f, ring);
        }

        float gravity = 900 * d;
        for (int i = 0; i < N; i++) {
            vx[i] *= (1 - 1.6f * dt);           // l'aria rallenta
            vy[i] = vy[i] * (1 - 1.6f * dt) + gravity * dt;
            x[i] += vx[i] * dt;
            y[i] += vy[i] * dt;
            rot[i] += vr[i] * dt;
            paint.setColor(color[i]);
            canvas.save();
            canvas.translate(x[i], y[i]);
            canvas.rotate(rot[i]);
            if (star[i]) {
                canvas.scale(size[i] * 1.3f, size[i] * 1.3f);
                canvas.drawPath(starPath, paint);
            } else {
                canvas.drawRect(-size[i], -size[i] * 0.45f, size[i], size[i] * 0.45f, paint);
            }
            canvas.restore();
        }
        postInvalidateOnAnimation();
    }
}
