package app.larptok.extension.custom;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.SweepGradient;
import android.graphics.drawable.Drawable;

/**
 * Animated decorations around a round avatar, drawn in code (no assets, so no licence questions).
 * Every style is a pure function of the time, so the Hub preview and the profile show the same.
 */
public final class AvatarDecor {
    public static final String[] STYLES = {"none", "rainbow", "neon", "fire", "sparkles", "hearts", "crown", "orbit", "file"};
    public static final String[] LABELS = {"Aus", "Regenbogen-Ring", "Neon-Puls", "Feuer", "Glitzer", "Herzen",
            "Krone", "Orbit", "Eigene Datei (GIF/WebP)"};

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF rect = new RectF();
    private final Matrix matrix = new Matrix();
    private SweepGradient rainbow;
    private float rainbowCx = Float.NaN;
    private float rainbowCy = Float.NaN;

    private static final int[] RAINBOW = {0xFFFE2C55, 0xFFFF8A00, 0xFFFFD23F, 0xFF3BE37A, 0xFF25F4EE, 0xFF7B2FF7, 0xFFFE2C55};
    private static final int[] HEARTS = {0xFFFE2C55, 0xFFFF6B9A, 0xFFFF3B6B};

    /** Draws [style] around the avatar circle at [cx]/[cy] with radius [r] at time [t] (seconds). */
    public void draw(Canvas canvas, String style, float cx, float cy, float r, float t, Drawable file) {
        paint.setShader(null);
        paint.setAlpha(255);
        switch (style) {
            case "rainbow": rainbow(canvas, cx, cy, r, t); break;
            case "neon": neon(canvas, cx, cy, r, t); break;
            case "fire": fire(canvas, cx, cy, r, t); break;
            case "sparkles": sparkles(canvas, cx, cy, r, t); break;
            case "hearts": hearts(canvas, cx, cy, r, t); break;
            case "crown": crown(canvas, cx, cy, r, t); break;
            case "orbit": orbit(canvas, cx, cy, r, t); break;
            case "file": file(canvas, cx, cy, r, file); break;
            default: break;
        }
    }

    /** Whether [style] moves (and so needs a new frame). */
    public static boolean animated(String style) {
        return !"none".equals(style);
    }

    private void rainbow(Canvas canvas, float cx, float cy, float r, float t) {
        if (rainbow == null || cx != rainbowCx || cy != rainbowCy) {
            rainbow = new SweepGradient(cx, cy, RAINBOW, null);
            rainbowCx = cx;
            rainbowCy = cy;
        }
        matrix.setRotate((t * 120) % 360, cx, cy);
        rainbow.setLocalMatrix(matrix);
        paint.setShader(rainbow);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(r * 0.13f);
        canvas.drawCircle(cx, cy, r * 1.07f, paint);
        paint.setShader(null);
    }

    private void neon(Canvas canvas, float cx, float cy, float r, float t) {
        float pulse = 0.5f + 0.5f * (float) Math.sin(t * 3.2f);
        int color = blend(0xFF25F4EE, 0xFFFE2C55, (float) (0.5 + 0.5 * Math.sin(t * 0.9)));
        paint.setStyle(Paint.Style.STROKE);
        for (int i = 4; i >= 0; i--) {
            paint.setColor(color);
            paint.setAlpha((int) ((i == 0 ? 255 : 60 - i * 10) * (0.6f + 0.4f * pulse)));
            paint.setStrokeWidth(r * (0.05f + i * 0.06f * (0.7f + 0.3f * pulse)));
            canvas.drawCircle(cx, cy, r * 1.06f, paint);
        }
    }

    private void fire(Canvas canvas, float cx, float cy, float r, float t) {
        paint.setStyle(Paint.Style.FILL);
        int flames = 26;
        for (int i = 0; i < flames; i++) {
            float seed = i * 12.9898f;
            float life = (t * (0.9f + (i % 5) * 0.12f) + frac(seed)) % 1f;
            double angle = 2 * Math.PI * i / flames + Math.sin(t + i) * 0.05;
            float base = r * 1.02f;
            float x = cx + (float) Math.cos(angle) * base;
            float y = cy + (float) Math.sin(angle) * base - life * r * 0.45f;
            float size = r * 0.16f * (1 - life);
            paint.setColor(blend(0xFFFFE066, 0xFFFF3B00, life));
            paint.setAlpha((int) (230 * (1 - life)));
            canvas.drawCircle(x, y, size, paint);
        }
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(r * 0.06f);
        paint.setColor(0xFFFF6A00);
        paint.setAlpha(200);
        canvas.drawCircle(cx, cy, r * 1.03f, paint);
    }

    private void sparkles(Canvas canvas, float cx, float cy, float r, float t) {
        paint.setStyle(Paint.Style.FILL);
        int count = 10;
        for (int i = 0; i < count; i++) {
            double angle = 2 * Math.PI * i / count + t * 0.5;
            float orbit = r * (1.12f + 0.08f * (float) Math.sin(t * 2 + i));
            float x = cx + (float) Math.cos(angle) * orbit;
            float y = cy + (float) Math.sin(angle) * orbit;
            float twinkle = 0.5f + 0.5f * (float) Math.sin(t * 4 + i * 1.7f);
            paint.setColor(0xFFFFF1A8);
            paint.setAlpha((int) (90 + 165 * twinkle));
            star(canvas, x, y, r * (0.07f + 0.07f * twinkle));
        }
    }

    private void hearts(Canvas canvas, float cx, float cy, float r, float t) {
        paint.setStyle(Paint.Style.FILL);
        int count = 7;
        for (int i = 0; i < count; i++) {
            float life = (t * 0.35f + i / (float) count) % 1f;
            double angle = -Math.PI / 2 + (i - count / 2f) * 0.55;
            float x = cx + (float) Math.cos(angle) * r * 1.1f + (float) Math.sin(t * 2 + i) * r * 0.05f;
            float y = cy + (float) Math.sin(angle) * r * 1.1f + r * 0.6f - life * r * 1.1f;
            paint.setColor(HEARTS[i % HEARTS.length]);
            paint.setAlpha((int) (255 * Math.sin(life * Math.PI)));
            heart(canvas, x, y, r * 0.11f);
        }
    }

    private void crown(Canvas canvas, float cx, float cy, float r, float t) {
        float bob = (float) Math.sin(t * 2) * r * 0.04f;
        float w = r * 0.9f;
        float h = r * 0.5f;
        float bottom = cy - r * 0.78f + bob;
        float left = cx - w / 2;
        canvas.save();
        canvas.rotate(-12, cx, bottom);
        path.reset();
        path.moveTo(left, bottom);
        path.lineTo(left, bottom - h * 0.75f);
        path.lineTo(left + w * 0.25f, bottom - h * 0.35f);
        path.lineTo(cx, bottom - h);
        path.lineTo(left + w * 0.75f, bottom - h * 0.35f);
        path.lineTo(left + w, bottom - h * 0.75f);
        path.lineTo(left + w, bottom);
        path.close();
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFFFFC83D);
        canvas.drawPath(path, paint);
        paint.setColor(0xFFE59A00);
        rect.set(left, bottom - h * 0.16f, left + w, bottom);
        canvas.drawRect(rect, paint);
        paint.setColor(0xFFFE2C55);
        canvas.drawCircle(cx, bottom - h * 0.42f, h * 0.11f, paint);
        paint.setColor(0xFF25F4EE);
        canvas.drawCircle(left + w * 0.22f, bottom - h * 0.3f, h * 0.08f, paint);
        canvas.drawCircle(left + w * 0.78f, bottom - h * 0.3f, h * 0.08f, paint);
        float glint = (t * 0.6f) % 1f;
        paint.setColor(Color.WHITE);
        paint.setAlpha((int) (255 * Math.sin(glint * Math.PI)));
        star(canvas, left + w * glint, bottom - h * 0.75f, h * 0.18f);
        canvas.restore();
    }

    private void orbit(Canvas canvas, float cx, float cy, float r, float t) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(r * 0.02f);
        paint.setColor(Color.WHITE);
        paint.setAlpha(90);
        rect.set(cx - r * 1.35f, cy - r * 0.45f, cx + r * 1.35f, cy + r * 0.45f);
        canvas.save();
        canvas.rotate(-20, cx, cy);
        canvas.drawOval(rect, paint);
        paint.setStyle(Paint.Style.FILL);
        int[] colors = {0xFF25F4EE, 0xFFFE2C55, 0xFFFFD23F};
        for (int i = 0; i < 3; i++) {
            double angle = t * (1.2 + i * 0.35) + i * 2.1;
            float x = cx + (float) Math.cos(angle) * r * 1.35f;
            float y = cy + (float) Math.sin(angle) * r * 0.45f;
            // Behind the avatar on the far side: drawn faint, as if passing behind it.
            boolean behind = Math.sin(angle) < 0;
            paint.setColor(colors[i]);
            paint.setAlpha(behind ? 70 : 255);
            canvas.drawCircle(x, y, r * (0.07f + i * 0.02f), paint);
        }
        canvas.restore();
    }

    private void file(Canvas canvas, float cx, float cy, float r, Drawable file) {
        if (file == null) return;
        int half = Math.round(r * 1.35f);
        file.setBounds(Math.round(cx) - half, Math.round(cy) - half, Math.round(cx) + half, Math.round(cy) + half);
        file.draw(canvas);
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

    private static float frac(float value) {
        return (float) (value - Math.floor(value));
    }

    private static int blend(int a, int b, float f) {
        f = Math.max(0, Math.min(1, f));
        int ar = (a >> 16) & 0xFF, ag = (a >> 8) & 0xFF, ab = a & 0xFF;
        int br = (b >> 16) & 0xFF, bg = (b >> 8) & 0xFF, bb = b & 0xFF;
        return 0xFF000000 | ((int) (ar + (br - ar) * f) << 16) | ((int) (ag + (bg - ag) * f) << 8) | (int) (ab + (bb - ab) * f);
    }
}
