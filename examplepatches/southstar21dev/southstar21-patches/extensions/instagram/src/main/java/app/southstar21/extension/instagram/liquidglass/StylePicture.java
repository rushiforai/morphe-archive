package app.southstar21.extension.instagram.liquidglass;

import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;

import app.southstar21.extension.shared.settings.ColorMath;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * The picture behind the Style page's bars: folds of silk, soft but with edges for glass to bend.
 * Never the user's own page, since people share screenshots of their settings. Made once, off the
 * main thread.
 */
public final class StylePicture {
    /** As the strip of the Style page: a little over half as tall as it's wide. */
    private static final int WIDTH = 540, HEIGHT = 335;
    private static final int[] SILK = {0xFF14213D, 0xFF3A2E8C, 0xFFB5338A, 0xFFFF7A59, 0xFFFFC27A};

    private Bitmap made;
    /** The last one made, while whoever asked for it still has it. */
    private static java.lang.ref.WeakReference<Bitmap> last;
    private List<Consumer<Bitmap>> waiting;

    /** Hands over the picture once it's there: at once if it was made before. */
    public void get(Consumer<Bitmap> then) {
        if (made == null) made = last();
        if (made != null) {
            then.accept(made);
            return;
        }
        if (waiting != null) {
            waiting.add(then);
            return;
        }
        waiting = new ArrayList<>();
        waiting.add(then);
        Handler main = new Handler(Looper.getMainLooper());
        new Thread(() -> {
            Bitmap done = Bitmap.createBitmap(silk(WIDTH, HEIGHT), WIDTH, HEIGHT, Bitmap.Config.ARGB_8888);
            main.post(() -> {
                made = done;
                last = new java.lang.ref.WeakReference<>(done);
                List<Consumer<Bitmap>> all = waiting;
                waiting = null;
                for (Consumer<Bitmap> each : all) each.accept(done);
            });
        }, "southstar21-style-picture").start();
    }

    /** The open menu's picture, or null if there's none yet. */
    static Bitmap last() {
        Bitmap picture = last != null ? last.get() : null;
        return picture == null || picture.isRecycled() ? null : picture;
    }

    /** The one with threads, while something shows it. */
    private static java.lang.ref.WeakReference<Bitmap> threaded;

    /**
     * Hands over the picture with fine bright threads along its folds, so there's something for
     * glass to blur and bend. Until it's made, a while after, {@code then} gets nothing.
     */
    static void detailed(Consumer<Bitmap> then) {
        Bitmap now = detailedNow();
        if (now != null) {
            then.accept(now);
            return;
        }
        Handler main = new Handler(Looper.getMainLooper());
        new Thread(() -> {
            int w = WIDTH * 2, h = HEIGHT * 2;
            Bitmap done = Bitmap.createBitmap(threads(silk(WIDTH, HEIGHT), w, h), w, h, Bitmap.Config.ARGB_8888);
            main.post(() -> {
                // Asked for twice before it was there: both get the first.
                if (detailedNow() == null) threaded = new java.lang.ref.WeakReference<>(done);
                then.accept(detailedNow());
            });
        }, "southstar21-style-picture").start();
    }

    static Bitmap detailedNow() {
        Bitmap picture = threaded != null ? threaded.get() : null;
        return picture == null || picture.isRecycled() ? null : picture;
    }

    /** How far along the folds a point is: the silk's colors go by it. */
    private static float along(float x, float y) {
        float u = 2.6f * x + 0.4f, v = 2.6f * y + 1.1f;
        for (int i = 1; i <= 4; i++) {
            u += 0.62f / i * (float) Math.cos(i * 1.9f * v + 0.7f);
            v += 0.62f / i * (float) Math.cos(i * 1.6f * u + 2.1f);
        }
        return u + v;
    }

    /** {@code small} at twice its size with thin lines where the folds are as far along. */
    private static int[] threads(int[] small, int w, int h) {
        int[] out = new int[w * h];
        float[] above = new float[w + 1], here = new float[w + 1];
        for (int x = 0; x <= w; x++) here[x] = 5.5f * along(x / (float) w, 0);
        for (int y = 0; y < h; y++) {
            float[] next = above;
            above = here;
            here = next;
            for (int x = 0; x <= w; x++) here[x] = 5.5f * along(x / (float) w, (y + 1) / (float) h);
            for (int x = 0; x < w; x++) {
                float at = above[x], dx = above[x + 1] - at, dy = here[x] - at;
                // How far the nearest line is, in pixels.
                float away = Math.abs(at - Math.round(at)) / Math.max(1e-4f, (float) Math.hypot(dx, dy));
                float line = Math.max(0f, Math.min(1f, 1.9f - away));
                // Where the folds lie so close that lines would run together, fewer show.
                line *= Math.max(0f, 1f - (float) Math.hypot(dx, dy) * 6f);
                int c = small[Math.min(h / 2 - 1, y / 2) * (w / 2) + Math.min(w / 2 - 1, x / 2)];
                out[y * w + x] = line <= 0f ? c : ColorMath.mix(c, 0xFFFFF1E0, 0.8f * line) | 0xFF000000;
            }
        }
        return out;
    }

    static int[] silk(int w, int h) {
        int[] out = new int[w * h];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                float u = 2.6f * x / w + 0.4f, v = 2.6f * y / w + 1.1f;
                for (int i = 1; i <= 4; i++) {
                    u += 0.62f / i * (float) Math.cos(i * 1.9f * v + 0.7f);
                    v += 0.62f / i * (float) Math.cos(i * 1.6f * u + 2.1f);
                }
                float fold = 0.5f + 0.5f * (float) Math.sin(u + v);
                float along = fold * (SILK.length - 1);
                int at = Math.min(SILK.length - 2, (int) along);
                int c = ColorMath.mix(SILK[at], SILK[at + 1], along - at);
                // The light on the folds.
                float light = (float) Math.cos(u - 0.6f * v);
                c = light > 0 ? ColorMath.mix(c, 0xFFFFFFFF, 0.16f * light * light)
                        : ColorMath.mix(c, 0xFF0B1026, 0.34f * light * light);
                out[y * w + x] = c | 0xFF000000;
            }
        }
        return out;
    }
}
