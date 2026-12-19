package app.larptok.extension.custom;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

import java.util.Random;

/** The particles of one effect (snow, rain, ...): spawns, moves and draws them in an area. */
public final class Particles {
    private static final int MAX = 220;

    private final Random random = new Random();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF rect = new RectF();
    private final float density;

    // One slot per particle.
    private final float[] x = new float[MAX];
    private final float[] y = new float[MAX];
    private final float[] vx = new float[MAX];
    private final float[] vy = new float[MAX];
    private final float[] size = new float[MAX];
    private final float[] angle = new float[MAX];
    private final float[] spin = new float[MAX];
    private final float[] phase = new float[MAX];
    private final int[] color = new int[MAX];

    private String type = "none";
    private int count;
    private float speed = 1f;
    private long lastFrame;
    private int width;
    private int height;

    private static final int[] CONFETTI = {0xFFFE2C55, 0xFF25F4EE, 0xFFFFD23F, 0xFF7B2FF7, 0xFF3BE37A, 0xFFFF8A00};
    private static final int[] HEARTS = {0xFFFE2C55, 0xFFFF6B9A, 0xFFFF3B6B, 0xFFFFA3C4};
    private static final int[] LEAVES = {0xFFE07A1F, 0xFFC2410C, 0xFFF59E0B, 0xFF9A3412, 0xFFB45309};

    public Particles(float density) {
        this.density = density;
    }

    /** Starts [type] over with [amount] (1-3) and [speedPercent] (50-200). */
    public void reload(String type, int amount, int speedPercent, int w, int h) {
        this.type = type == null ? "none" : type;
        speed = speedPercent / 100f;
        int base;
        switch (this.type) {
            case "rain": base = 70; break;
            case "sparkles": base = 30; break;
            case "stars": base = 3; break;
            case "hearts": base = 14; break;
            case "bubbles": base = 16; break;
            case "leaves": base = 14; break;
            case "confetti": base = 45; break;
            case "snow": base = 45; break;
            default: base = 0;
        }
        count = Math.min(MAX, base * Math.max(1, Math.min(3, amount)));
        resize(Math.max(1, w), Math.max(1, h));
        lastFrame = 0;
    }

    private void resize(int w, int h) {
        width = w;
        height = h;
        for (int i = 0; i < count; i++) spawn(i, w, h, true);
    }

    private float dp(float value) {
        return value * density;
    }

    private float rand(float min, float max) {
        return min + random.nextFloat() * (max - min);
    }

    /** A new particle; [anywhere] spreads them over the screen, otherwise it enters at its edge. */
    private void spawn(int i, int w, int h, boolean anywhere) {
        phase[i] = rand(0, 6.283f);
        angle[i] = rand(0, 360);
        spin[i] = rand(-180, 180);
        x[i] = rand(0, w);
        switch (type) {
            case "snow":
                size[i] = dp(rand(1.5f, 4.5f));
                vy[i] = dp(rand(25, 70));
                vx[i] = dp(rand(-12, 12));
                y[i] = anywhere ? rand(0, h) : -size[i] * 2;
                color[i] = 0xFFFFFFFF;
                break;
            case "rain":
                size[i] = dp(rand(10, 22));
                vy[i] = dp(rand(700, 1000));
                vx[i] = dp(-70);
                y[i] = anywhere ? rand(0, h) : -size[i];
                x[i] = rand(0, w + dp(80));
                color[i] = 0x66D6EAFF;
                break;
            case "confetti":
                size[i] = dp(rand(4, 7));
                vy[i] = dp(rand(70, 150));
                vx[i] = dp(rand(-25, 25));
                y[i] = anywhere ? rand(0, h) : -dp(12);
                color[i] = CONFETTI[random.nextInt(CONFETTI.length)];
                break;
            case "hearts":
                size[i] = dp(rand(8, 16));
                vy[i] = -dp(rand(40, 90));
                vx[i] = dp(rand(-10, 10));
                y[i] = anywhere ? rand(0, h) : h + size[i] * 2;
                color[i] = HEARTS[random.nextInt(HEARTS.length)];
                break;
            case "sparkles":
                size[i] = dp(rand(3, 8));
                vy[i] = 0;
                vx[i] = 0;
                y[i] = rand(0, h);
                phase[i] = rand(0, 1);
                spin[i] = rand(0.4f, 1.2f); // Twinkles per second.
                color[i] = 0xFFFFF4C2;
                break;
            case "stars":
                size[i] = dp(rand(60, 120));
                vy[i] = dp(rand(500, 800));
                vx[i] = -vy[i] * 0.6f;
                x[i] = rand(w * 0.3f, w * 1.3f);
                y[i] = anywhere ? rand(-h, 0) : rand(-h * 1.5f, -dp(40));
                color[i] = 0xFFFFFFFF;
                break;
            case "leaves":
                size[i] = dp(rand(8, 14));
                vy[i] = dp(rand(50, 100));
                vx[i] = dp(rand(-20, 20));
                y[i] = anywhere ? rand(0, h) : -dp(20);
                color[i] = LEAVES[random.nextInt(LEAVES.length)];
                break;
            case "bubbles":
                size[i] = dp(rand(6, 18));
                vy[i] = -dp(rand(30, 70));
                vx[i] = 0;
                y[i] = anywhere ? rand(0, h) : h + size[i] * 2;
                color[i] = 0x99FFFFFF;
                break;
            default:
                break;
        }
    }

    /** Moves and draws every particle in a [w] x [h] area; true while there is something to animate. */
    public boolean draw(Canvas canvas, int w, int h) {
        if (count == 0) {
            lastFrame = 0;
            return false;
        }
        if (w != width || h != height) resize(w, h);
        long now = System.nanoTime();
        float dt = lastFrame == 0 ? 0 : Math.min(0.05f, (now - lastFrame) / 1e9f) * speed;
        lastFrame = now;
        float seconds = now / 1e9f;
        for (int i = 0; i < count; i++) {
            step(i, dt, seconds, w, h);
            drawParticle(canvas, i, seconds);
        }
        return true;
    }

    /** Pauses the clock, so the next frame doesn't jump. */
    public void pause() {
        lastFrame = 0;
    }

    private void step(int i, float dt, float seconds, int w, int h) {
        switch (type) {
            case "snow":
            case "confetti":
            case "leaves":
                x[i] += (vx[i] + dp(18) * (float) Math.sin(seconds * 1.3f + phase[i])) * dt;
                y[i] += vy[i] * dt;
                angle[i] += spin[i] * dt;
                if (y[i] > h + dp(20)) spawn(i, w, h, false);
                break;
            case "rain":
            case "stars":
                x[i] += vx[i] * dt;
                y[i] += vy[i] * dt;
                if (y[i] > h + size[i] || x[i] < -size[i]) spawn(i, w, h, false);
                break;
            case "hearts":
            case "bubbles":
                x[i] += (vx[i] + dp(14) * (float) Math.sin(seconds * 1.1f + phase[i])) * dt;
                y[i] += vy[i] * dt;
                if (y[i] < -size[i] * 2) spawn(i, w, h, false);
                break;
            case "sparkles":
                phase[i] += spin[i] * dt;
                if (phase[i] > 1) {
                    spawn(i, w, h, true);
                    phase[i] = 0;
                }
                break;
            default:
                break;
        }
    }

    private void drawParticle(Canvas canvas, int i, float seconds) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color[i]);
        switch (type) {
            case "snow":
                paint.setAlpha(200);
                canvas.drawCircle(x[i], y[i], size[i], paint);
                break;
            case "rain":
                paint.setStrokeWidth(dp(1.2f));
                paint.setStrokeCap(Paint.Cap.ROUND);
                canvas.drawLine(x[i], y[i], x[i] + vx[i] * 0.02f, y[i] + size[i], paint);
                break;
            case "confetti":
                canvas.save();
                canvas.rotate(angle[i], x[i], y[i]);
                float squash = (float) Math.abs(Math.cos(seconds * 3 + phase[i]));
                rect.set(x[i] - size[i] / 2, y[i] - size[i] * squash, x[i] + size[i] / 2, y[i] + size[i] * squash);
                canvas.drawRect(rect, paint);
                canvas.restore();
                break;
            case "hearts":
                paint.setAlpha(210);
                heart(canvas, x[i], y[i], size[i]);
                break;
            case "sparkles": {
                float a = (float) Math.sin(phase[i] * Math.PI);
                paint.setAlpha((int) (255 * a));
                star(canvas, x[i], y[i], size[i] * (0.5f + a * 0.5f));
                break;
            }
            case "stars": {
                paint.setStrokeCap(Paint.Cap.ROUND);
                float len = size[i];
                float nx = vx[i] / (float) Math.hypot(vx[i], vy[i]);
                float ny = vy[i] / (float) Math.hypot(vx[i], vy[i]);
                for (int s = 0; s < 6; s++) {
                    paint.setAlpha(220 - s * 35);
                    paint.setStrokeWidth(dp(2.2f - s * 0.3f));
                    float a0 = len * s / 6f;
                    float a1 = len * (s + 1) / 6f;
                    canvas.drawLine(x[i] - nx * a0, y[i] - ny * a0, x[i] - nx * a1, y[i] - ny * a1, paint);
                }
                paint.setAlpha(255);
                canvas.drawCircle(x[i], y[i], dp(2), paint);
                break;
            }
            case "leaves":
                canvas.save();
                canvas.rotate(angle[i], x[i], y[i]);
                rect.set(x[i] - size[i], y[i] - size[i] * 0.45f, x[i] + size[i], y[i] + size[i] * 0.45f);
                canvas.drawOval(rect, paint);
                canvas.restore();
                break;
            case "bubbles":
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(dp(1.2f));
                canvas.drawCircle(x[i], y[i], size[i], paint);
                paint.setStyle(Paint.Style.FILL);
                paint.setAlpha(120);
                canvas.drawCircle(x[i] - size[i] * 0.35f, y[i] - size[i] * 0.35f, size[i] * 0.2f, paint);
                break;
            default:
                break;
        }
    }

    private void heart(Canvas canvas, float cx, float cy, float s) {
        path.reset();
        path.moveTo(cx, cy + s * 0.9f);
        path.cubicTo(cx - s * 1.4f, cy - s * 0.1f, cx - s * 0.7f, cy - s * 1.2f, cx, cy - s * 0.4f);
        path.cubicTo(cx + s * 0.7f, cy - s * 1.2f, cx + s * 1.4f, cy - s * 0.1f, cx, cy + s * 0.9f);
        path.close();
        canvas.drawPath(path, paint);
    }

    private void star(Canvas canvas, float cx, float cy, float s) {
        float inner = s * 0.22f;
        path.reset();
        path.moveTo(cx, cy - s);
        path.quadTo(cx + inner, cy - inner, cx + s, cy);
        path.quadTo(cx + inner, cy + inner, cx, cy + s);
        path.quadTo(cx - inner, cy + inner, cx - s, cy);
        path.quadTo(cx - inner, cy - inner, cx, cy - s);
        path.close();
        canvas.drawPath(path, paint);
    }
}
