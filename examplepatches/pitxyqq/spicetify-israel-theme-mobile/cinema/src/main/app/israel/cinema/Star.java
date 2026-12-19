package app.israel.cinema;

import android.graphics.Bitmap;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.util.Log;
import android.view.View;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** The Star of David, on the desktop theme's grid of -100 to 100. */
final class Star {
    private static final float HALF = 69.3f;

    /** The glows are blurred in software, which is too slow for the thread that draws the screen. */
    private static final Executor PAINTER = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "israel-cinema-star");
        thread.setDaemon(true);
        return thread;
    });

    private Star() {}

    /** Paints in the background, then hands the result over on the screen's thread. */
    static <T> void paint(View host, Supplier<T> painting, Consumer<T> done) {
        PAINTER.execute(() -> {
            try {
                T painted = painting.get();
                host.post(() -> done.accept(painted));
            } catch (RuntimeException | OutOfMemoryError e) {
                Log.w("IsraelCinema", "The star could not be painted", e);
            }
        });
    }

    static Path path(float scale) {
        Path path = new Path();
        for (int sign = -1; sign <= 1; sign += 2) {
            path.moveTo(0, 80 * sign * scale);
            // Both triangles wind the same way, so a filled star has no hole where they cross.
            path.lineTo(HALF * sign * scale, -40 * sign * scale);
            path.lineTo(-HALF * sign * scale, -40 * sign * scale);
            path.close();
        }
        return path;
    }

    static Paint stroke(int color, float width) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setColor(color);
        paint.setStrokeWidth(width);
        return paint;
    }

    /** The big turning star with its glow and orbit rings, painted once so that turning it is cheap. */
    static Bitmap backdrop(int size, Palette palette) {
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.translate(size / 2f, size / 2f);
        float s = size / 220f;
        Path star = path(s);
        Paint glow = stroke(Palette.alpha(palette.accent, 0.75f), 16 * s);
        glow.setMaskFilter(new BlurMaskFilter(11 * s, BlurMaskFilter.Blur.NORMAL));
        canvas.drawPath(star, glow);
        canvas.drawPath(star, stroke(Palette.alpha(palette.accent, 0.35f), 16 * s));
        Paint line = stroke(0xFFFFFFFF, 6 * s);
        line.setShader(new LinearGradient(-70 * s, -80 * s, 70 * s, 80 * s,
                new int[] {palette.hi, palette.bright, palette.accent}, new float[] {0, 0.45f, 1}, Shader.TileMode.CLAMP));
        canvas.drawPath(star, line);
        canvas.drawCircle(0, 0, 93 * s, stroke(Palette.alpha(palette.bright, 0.35f), 1.2f * s));
        Paint dashes = stroke(Palette.alpha(palette.bright, 0.3f), 0.9f * s);
        dashes.setPathEffect(new DashPathEffect(new float[] {2 * s, 6 * s}, 0));
        canvas.drawCircle(0, 0, 99 * s, dashes);
        return bitmap;
    }

    /** Draws the big star, turned and breathing, where it stands on a screen of this size. */
    static void draw(Canvas canvas, Bitmap star, Matrix matrix, Paint paint, float width, float height, float size, float angle) {
        float scale = backdropSize(width, height) * size / star.getWidth();
        matrix.setTranslate(-star.getWidth() / 2f, -star.getHeight() / 2f);
        matrix.postRotate(angle);
        matrix.postScale(scale, scale);
        matrix.postTranslate(width / 2f, height * 0.47f);
        canvas.drawBitmap(star, matrix, paint);
    }

    static int backdropSize(float width, float height) {
        return Math.round(Math.min(width, height) * 1.04f);
    }

    /** The shockwave: a thin star with a glow around it. */
    static Bitmap ring(int size, int color, int glowColor) {
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.translate(size / 2f, size / 2f);
        float s = size / 220f;
        Path star = path(s);
        Paint glow = stroke(Palette.alpha(glowColor, 0.9f), 7 * s);
        glow.setMaskFilter(new BlurMaskFilter(6 * s, BlurMaskFilter.Blur.NORMAL));
        canvas.drawPath(star, glow);
        canvas.drawPath(star, stroke(color, 3 * s));
        return bitmap;
    }
}
