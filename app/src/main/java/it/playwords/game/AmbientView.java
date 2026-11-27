package it.playwords.game;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import java.util.Random;

/**
 * Animazioni leggere sopra lo sfondo di ogni livello:
 * nuvole, stelle, petali, foglie, bolle, uccelli, neve...
 * Tutto lento e trasparente per non distrarre dalle parole.
 */
public class AmbientView extends View {

    // tipi di particella
    private static final int CLOUD = 0, TWINKLE = 1, PETAL = 2, LEAF = 3, BUBBLE = 4,
            FISH = 5, BIRD = 6, SNOW = 7, PIXEL_STAR = 8, PIXEL_CLOUD = 9, SPARKLE = 10;

    private static final int MAX = 70;

    private final int[] type = new int[MAX];
    private final float[] x = new float[MAX], y = new float[MAX], vx = new float[MAX],
            vy = new float[MAX], size = new float[MAX], phase = new float[MAX],
            rot = new float[MAX], vrot = new float[MAX];
    private final int[] color = new int[MAX];
    private int count;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint trail = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF rect = new RectF();
    private final Random rnd = new Random();

    private int level = 1;
    private boolean built;
    private long lastNs;
    private float time;
    private float d; // densità schermo

    // stella cadente (livelli notturni)
    private boolean shootingEnabled;
    private float shootX, shootY, shootT = -1, nextShoot = 4f;

    public AmbientView(Context c) {
        this(c, null);
    }

    public AmbientView(Context c, AttributeSet a) {
        super(c, a);
        d = getResources().getDisplayMetrics().density;
        stroke.setStyle(Paint.Style.STROKE);
        trail.setStrokeCap(Paint.Cap.ROUND);
        Object tag = getTag();
        if (tag != null) {
            try {
                level = Integer.parseInt(tag.toString());
            } catch (NumberFormatException ignored) {
            }
        }
    }

    /** Cambia scena in base al livello (1..10). */
    public void setLevel(int level) {
        this.level = level;
        built = false;
        invalidate();
    }

    // ------------------------------------------------------------------ costruzione scene

    private void build() {
        count = 0;
        shootingEnabled = false;
        float w = getWidth(), h = getHeight();
        switch (level) {
            case 1: // spiaggia: nuvole, gabbiani, luccichii sul mare
                clouds(4, 0.05f, 0.35f, 0xFFFFFFFF);
                birds(3, 0.08f, 0.3f, 0xFF455A64);
                for (int i = 0; i < 14; i++) add(SPARKLE, rnd.nextFloat() * w,
                        h * (0.56f + rnd.nextFloat() * 0.2f), 0, 0, 3 * d, 0xFFFFFFFF);
                break;
            case 2: // città pixel: stelline pixel che brillano, nuvole pixel lente
                for (int i = 0; i < 26; i++) add(PIXEL_STAR, rnd.nextFloat() * w,
                        rnd.nextFloat() * h * 0.4f, 0, 0, 5 * d, 0xFFFFFFFF);
                for (int i = 0; i < 3; i++) add(PIXEL_CLOUD, rnd.nextFloat() * w,
                        h * (0.08f + rnd.nextFloat() * 0.3f), (4 + rnd.nextFloat() * 4) * d, 0,
                        10 * d, 0xCCF8BBD0);
                break;
            case 3: // montagne: nuvole e uccelli
                clouds(4, 0.05f, 0.3f, 0xFFFFFFFF);
                birds(4, 0.12f, 0.35f, 0xFF37474F);
                break;
            case 4: // colline toscane: nuvole calde e uccelli
                clouds(3, 0.06f, 0.3f, 0xFFFFF8E1);
                birds(3, 0.1f, 0.3f, 0xFF5D4037);
                break;
            case 5: // deserto: polvere che vola e uccelli
                birds(3, 0.1f, 0.28f, 0xFF5D4037);
                for (int i = 0; i < 30; i++) add(SNOW, rnd.nextFloat() * w, h * (0.5f + rnd.nextFloat() * 0.5f),
                        (18 + rnd.nextFloat() * 25) * d, (-2 + rnd.nextFloat() * 4) * d,
                        (1.2f + rnd.nextFloat() * 1.8f) * d, 0x99FFE0B2);
                break;
            case 6: // fondale: bolle che salgono e pesci
                for (int i = 0; i < 26; i++) add(BUBBLE, rnd.nextFloat() * w, rnd.nextFloat() * h,
                        0, -(18 + rnd.nextFloat() * 30) * d, (3 + rnd.nextFloat() * 7) * d, 0xB3E0F7FA);
                int[] fc = {0xFFFFB74D, 0xFFF06292, 0xFFFFF176, 0xFF4FC3F7, 0xFFAED581};
                for (int i = 0; i < 5; i++) {
                    float dir = rnd.nextBoolean() ? 1 : -1;
                    add(FISH, rnd.nextFloat() * w, h * (0.1f + rnd.nextFloat() * 0.75f),
                            dir * (14 + rnd.nextFloat() * 18) * d, 0, (9 + rnd.nextFloat() * 7) * d,
                            fc[i % fc.length]);
                }
                break;
            case 7: // bosco d'autunno: foglie che cadono
                int[] lc = {0xFFEF6C00, 0xFFF9A825, 0xFFD84315, 0xFFFF8F00, 0xFFC62828};
                for (int i = 0; i < 26; i++) add(LEAF, rnd.nextFloat() * w, rnd.nextFloat() * h,
                        (6 + rnd.nextFloat() * 10) * d, (22 + rnd.nextFloat() * 22) * d,
                        (6 + rnd.nextFloat() * 4) * d, lc[rnd.nextInt(lc.length)]);
                break;
            case 8: // giardino dei ciliegi: petali che cadono
                int[] pc = {0xFFF8BBD0, 0xFFF48FB1, 0xFFFCE4EC};
                for (int i = 0; i < 40; i++) add(PETAL, rnd.nextFloat() * w, rnd.nextFloat() * h,
                        (8 + rnd.nextFloat() * 12) * d, (18 + rnd.nextFloat() * 20) * d,
                        (4 + rnd.nextFloat() * 3) * d, pc[rnd.nextInt(pc.length)]);
                break;
            case 9: // spazio: stelle che brillano e si muovono piano, stelle cadenti
                for (int i = 0; i < 55; i++) add(TWINKLE, rnd.nextFloat() * w, rnd.nextFloat() * h,
                        -(1 + rnd.nextFloat() * 4) * d, (0.5f + rnd.nextFloat() * 2) * d,
                        (1 + rnd.nextFloat() * 2.2f) * d, 0xFFFFFFFF);
                shootingEnabled = true;
                break;
            default: // aurora boreale: stelle che brillano, neve, stelle cadenti
                for (int i = 0; i < 30; i++) add(TWINKLE, rnd.nextFloat() * w, rnd.nextFloat() * h * 0.6f,
                        0, 0, (1 + rnd.nextFloat() * 1.8f) * d, 0xFFFFFFFF);
                for (int i = 0; i < 35; i++) add(SNOW, rnd.nextFloat() * w, rnd.nextFloat() * h,
                        (-4 + rnd.nextFloat() * 8) * d, (14 + rnd.nextFloat() * 22) * d,
                        (1.5f + rnd.nextFloat() * 2.5f) * d, 0xDDFFFFFF);
                shootingEnabled = true;
                break;
        }
        built = true;
    }

    private void clouds(int n, float ymin, float ymax, int col) {
        for (int i = 0; i < n; i++) add(CLOUD, rnd.nextFloat() * getWidth(),
                getHeight() * (ymin + rnd.nextFloat() * (ymax - ymin)),
                (5 + rnd.nextFloat() * 7) * d, 0, (22 + rnd.nextFloat() * 16) * d, col);
    }

    private void birds(int n, float ymin, float ymax, int col) {
        for (int i = 0; i < n; i++) add(BIRD, rnd.nextFloat() * getWidth(),
                getHeight() * (ymin + rnd.nextFloat() * (ymax - ymin)),
                (16 + rnd.nextFloat() * 14) * d, 0, (7 + rnd.nextFloat() * 4) * d, col);
    }

    private void add(int t, float px, float py, float pvx, float pvy, float s, int c) {
        if (count >= MAX) return;
        int i = count++;
        type[i] = t;
        x[i] = px;
        y[i] = py;
        vx[i] = pvx;
        vy[i] = pvy;
        size[i] = s;
        color[i] = c;
        phase[i] = rnd.nextFloat() * 6.28f;
        rot[i] = rnd.nextFloat() * 360f;
        vrot[i] = (rnd.nextFloat() - 0.5f) * 120f;
    }

    // ------------------------------------------------------------------ disegno

    @Override
    protected void onDraw(Canvas canvas) {
        if (getWidth() == 0) return;
        if (!built) {
            build();
            lastNs = System.nanoTime();
        }
        long now = System.nanoTime();
        float dt = Math.min(0.05f, (now - lastNs) / 1e9f);
        lastNs = now;
        time += dt;
        float w = getWidth(), h = getHeight();

        for (int i = 0; i < count; i++) {
            float s = size[i];
            float ph = phase[i];
            switch (type[i]) {
                case CLOUD: {
                    x[i] += vx[i] * dt;
                    if (x[i] - s * 4 > w) x[i] = -s * 4;
                    paint.setColor(color[i]);
                    paint.setAlpha(150);
                    float cx = x[i], cy = y[i];
                    rect.set(cx - s * 2.6f, cy - s * 0.6f, cx + s * 2.6f, cy + s * 0.9f);
                    canvas.drawRoundRect(rect, s, s, paint);
                    canvas.drawCircle(cx - s, cy - s * 0.4f, s * 1.1f, paint);
                    canvas.drawCircle(cx + s * 0.7f, cy - s * 0.7f, s * 1.4f, paint);
                    break;
                }
                case PIXEL_CLOUD: {
                    x[i] += vx[i] * dt;
                    if (x[i] - s * 8 > w) x[i] = -s * 8;
                    paint.setColor(color[i]);
                    canvas.drawRect(x[i], y[i], x[i] + s * 8, y[i] + s, paint);
                    canvas.drawRect(x[i] + s * 2, y[i] - s, x[i] + s * 6, y[i], paint);
                    break;
                }
                case TWINKLE: {
                    x[i] += vx[i] * dt;
                    y[i] += vy[i] * dt;
                    if (x[i] < -5) x[i] = w + 5;
                    if (y[i] > h + 5) y[i] = -5;
                    float a = 0.35f + 0.65f * (0.5f + 0.5f * (float) Math.sin(time * 2.2f + ph * 3));
                    paint.setColor(color[i]);
                    paint.setAlpha((int) (255 * a));
                    canvas.drawCircle(x[i], y[i], s, paint);
                    if (s > 2.4f * d && a > 0.8f) { // stelle grandi: piccola croce di luce
                        stroke.setColor(color[i]);
                        stroke.setAlpha((int) (160 * a));
                        stroke.setStrokeWidth(d);
                        canvas.drawLine(x[i] - s * 3, y[i], x[i] + s * 3, y[i], stroke);
                        canvas.drawLine(x[i], y[i] - s * 3, x[i], y[i] + s * 3, stroke);
                    }
                    break;
                }
                case PIXEL_STAR: {
                    float a = (float) Math.sin(time * 1.6f + ph * 3);
                    if (a > 0) {
                        paint.setColor(color[i]);
                        paint.setAlpha((int) (230 * a));
                        float ps = s * (a > 0.7f ? 1f : 0.6f);
                        canvas.drawRect(x[i], y[i], x[i] + ps, y[i] + ps, paint);
                    }
                    break;
                }
                case SPARKLE: {
                    float a = (float) Math.sin(time * 1.8f + ph * 3);
                    if (a > 0.3f) {
                        stroke.setColor(color[i]);
                        stroke.setAlpha((int) (220 * (a - 0.3f) / 0.7f));
                        stroke.setStrokeWidth(1.6f * d);
                        float r = s * 2 * a;
                        canvas.drawLine(x[i] - r, y[i], x[i] + r, y[i], stroke);
                        canvas.drawLine(x[i], y[i] - r * 0.7f, x[i], y[i] + r * 0.7f, stroke);
                    }
                    break;
                }
                case PETAL:
                case LEAF: {
                    y[i] += vy[i] * dt;
                    x[i] += (vx[i] + (float) Math.sin(time * 1.3f + ph) * 18 * d) * dt;
                    rot[i] += vrot[i] * dt;
                    if (y[i] > h + 20) {
                        y[i] = -20;
                        x[i] = rnd.nextFloat() * w;
                    }
                    if (x[i] > w + 20) x[i] = -20;
                    paint.setColor(color[i]);
                    paint.setAlpha(type[i] == PETAL ? 215 : 230);
                    canvas.save();
                    canvas.translate(x[i], y[i]);
                    canvas.rotate(rot[i]);
                    // il "giro" della foglia: si schiaccia mentre ruota su se stessa
                    float flip = 0.35f + 0.65f * Math.abs((float) Math.sin(time * 2 + ph));
                    if (type[i] == PETAL) {
                        rect.set(-s, -s * 0.6f * flip, s, s * 0.6f * flip);
                        canvas.drawOval(rect, paint);
                    } else {
                        path.reset();
                        path.moveTo(-s * 1.4f, 0);
                        path.quadTo(0, -s * 1.1f * flip, s * 1.4f, 0);
                        path.quadTo(0, s * 1.1f * flip, -s * 1.4f, 0);
                        canvas.drawPath(path, paint);
                    }
                    canvas.restore();
                    break;
                }
                case BUBBLE: {
                    y[i] += vy[i] * dt;
                    float bx = x[i] + (float) Math.sin(time * 1.5f + ph) * 6 * d;
                    if (y[i] < -20) {
                        y[i] = h + 20;
                        x[i] = rnd.nextFloat() * w;
                    }
                    stroke.setColor(color[i]);
                    stroke.setStrokeWidth(1.5f * d);
                    canvas.drawCircle(bx, y[i], s, stroke);
                    paint.setColor(0x99FFFFFF);
                    canvas.drawCircle(bx - s * 0.35f, y[i] - s * 0.35f, s * 0.25f, paint);
                    break;
                }
                case FISH: {
                    x[i] += vx[i] * dt;
                    float fy = y[i] + (float) Math.sin(time * 0.8f + ph) * 10 * d;
                    float dir = vx[i] >= 0 ? 1 : -1;
                    if (dir > 0 && x[i] > w + s * 5) x[i] = -s * 5;
                    if (dir < 0 && x[i] < -s * 5) x[i] = w + s * 5;
                    paint.setColor(color[i]);
                    paint.setAlpha(220);
                    canvas.save();
                    canvas.translate(x[i], fy);
                    canvas.scale(dir, 1);
                    rect.set(-s * 1.8f, -s, s * 1.8f, s);
                    canvas.drawOval(rect, paint);
                    float wag = (float) Math.sin(time * 8 + ph) * s * 0.3f;
                    path.reset();
                    path.moveTo(-s * 1.5f, 0);
                    path.lineTo(-s * 3f, -s + wag);
                    path.lineTo(-s * 3f, s + wag);
                    path.close();
                    canvas.drawPath(path, paint);
                    paint.setColor(0xFFFFFFFF);
                    canvas.drawCircle(s * 1.05f, -s * 0.25f, s * 0.28f, paint);
                    paint.setColor(0xFF263238);
                    canvas.drawCircle(s * 1.1f, -s * 0.25f, s * 0.14f, paint);
                    canvas.restore();
                    break;
                }
                case BIRD: {
                    x[i] += vx[i] * dt;
                    float by = y[i] + (float) Math.sin(time * 0.7f + ph) * 8 * d;
                    if (x[i] > w + s * 3) {
                        x[i] = -s * 3;
                        y[i] = h * (0.06f + rnd.nextFloat() * 0.3f);
                    }
                    float flap = (float) Math.sin(time * 7 + ph) * s * 0.7f;
                    stroke.setColor(color[i]);
                    stroke.setAlpha(200);
                    stroke.setStrokeWidth(2f * d);
                    stroke.setStrokeCap(Paint.Cap.ROUND);
                    path.reset();
                    path.moveTo(x[i] - s * 1.5f, by - flap);
                    path.quadTo(x[i] - s * 0.6f, by - s * 0.5f, x[i], by);
                    path.quadTo(x[i] + s * 0.6f, by - s * 0.5f, x[i] + s * 1.5f, by - flap);
                    canvas.drawPath(path, stroke);
                    break;
                }
                case SNOW: {
                    y[i] += vy[i] * dt;
                    x[i] += (vx[i] + (float) Math.sin(time + ph) * 6 * d) * dt;
                    if (y[i] > h + 10) {
                        y[i] = -10;
                        x[i] = rnd.nextFloat() * w;
                    }
                    if (y[i] < -10) y[i] = h + 10;
                    if (x[i] > w + 10) x[i] = -10;
                    if (x[i] < -10) x[i] = w + 10;
                    paint.setColor(color[i]);
                    canvas.drawCircle(x[i], y[i], s, paint);
                    break;
                }
            }
        }

        if (shootingEnabled) drawShootingStar(canvas, dt, w, h);
        postInvalidateOnAnimation();
    }

    private void drawShootingStar(Canvas canvas, float dt, float w, float h) {
        if (shootT < 0) {
            nextShoot -= dt;
            if (nextShoot <= 0) {
                shootT = 0;
                shootX = w * (0.2f + rnd.nextFloat() * 0.7f);
                shootY = h * (0.03f + rnd.nextFloat() * 0.3f);
            }
            return;
        }
        shootT += dt;
        float dur = 0.9f;
        if (shootT > dur) {
            shootT = -1;
            nextShoot = 5 + rnd.nextFloat() * 6;
            return;
        }
        float p = shootT / dur;
        float len = 110 * d;
        float hx = shootX - p * 260 * d, hy = shootY + p * 130 * d;
        float tx = hx + len * 0.9f, ty = hy - len * 0.45f;
        float alpha = p < 0.2f ? p / 0.2f : (1 - p) / 0.8f;
        trail.setStrokeWidth(2.5f * d);
        trail.setShader(new LinearGradient(hx, hy, tx, ty,
                (int) (alpha * 255) << 24 | 0xFFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
        canvas.drawLine(hx, hy, tx, ty, trail);
        paint.setColor(0xFFFFFFFF);
        paint.setAlpha((int) (alpha * 255));
        canvas.drawCircle(hx, hy, 2.5f * d, paint);
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        super.onSizeChanged(w, h, ow, oh);
        built = false;
    }
}
