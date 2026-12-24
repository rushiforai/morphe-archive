package app.template.extension.zalo.ui;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Shader;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.BooleanSupplier;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;

/** Round profile pictures: fetched off the main thread and cached by URL, with initials for when there is none. */
public final class Avatars {
    private Avatars() { }

    /**
     * Initials of a name: the first character of the first word and, for several words, of the last word
     * (Vietnamese given name). Works on whole code points, so an emoji is never cut in half. Empty for a blank name.
     */
    public static String initials(String name) {
        if (name == null) return "";
        String[] words = name.trim().split("\\s+");
        if (words.length == 0 || words[0].isEmpty()) return "";
        String first = firstCodePoint(words[0]);
        if (words.length == 1) return first;
        return first + firstCodePoint(words[words.length - 1]);
    }

    private static String firstCodePoint(String word) {
        int point = word.codePointAt(0);
        return new String(Character.toChars(point)).toUpperCase(Locale.ROOT);
    }

    /** Power-of-two subsample factor that keeps the decoded image at least {@code target} px on both sides. */
    static int sampleSize(int width, int height, int target) {
        int sample = 1;
        if (width <= 0 || height <= 0 || target <= 0) return sample;
        while (width / (sample * 2) >= target && height / (sample * 2) >= target) sample *= 2;
        return sample;
    }

    public interface Callback { void onLoaded(Bitmap bitmap); }

    private static final LruCache<String, Bitmap> CACHE = new LruCache<String, Bitmap>(8 * 1024 * 1024) {
        @Override protected int sizeOf(String key, Bitmap bitmap) {
            return bitmap.getByteCount();
        }
    };
    private static final ExecutorService IO = Executors.newFixedThreadPool(3, runnable -> {
        Thread thread = new Thread(runnable, "nezumi-avatar");
        thread.setDaemon(true);
        return thread;
    });
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final int MAX_BYTES = 2 * 1024 * 1024;

    /** Main thread. {@code wanted} is asked again before the download, so rows scrolled past cost nothing. */
    public static void load(Patch patch, String url, int sizePx, BooleanSupplier wanted, Callback callback) {
        if (!url.startsWith("http://") && !url.startsWith("https://")) return;
        String key = url + "@" + sizePx;
        Bitmap hit = CACHE.get(key);
        if (hit != null) {
            callback.onLoaded(hit);
            return;
        }
        IO.execute(() -> {
            if (!wanted.getAsBoolean()) return;
            try {
                Bitmap bitmap = fetch(url, sizePx);
                if (bitmap == null) return;
                CACHE.put(key, bitmap);
                MAIN.post(() -> callback.onLoaded(bitmap));
            } catch (Throwable failure) {
                NezumiLog.swallowedOnce(patch, "Avatars", "avatar not loaded, initials stay", failure);
            }
        });
    }

    private static Bitmap fetch(String address, int sizePx) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(5000);
        try (InputStream in = connection.getInputStream()) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) > 0) {
                out.write(buffer, 0, read);
                if (out.size() > MAX_BYTES) return null;
            }
            byte[] data = out.toByteArray();
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(data, 0, data.length, bounds);
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight, sizePx * 2);
            Bitmap decoded = BitmapFactory.decodeByteArray(data, 0, data.length, options);
            return decoded == null ? null : circle(decoded, sizePx);
        } finally {
            connection.disconnect();
        }
    }

    private static Bitmap circle(Bitmap source, int size) {
        Bitmap out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        paint.setShader(new BitmapShader(source, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
        float scale = size / (float) Math.min(source.getWidth(), source.getHeight());
        android.graphics.Matrix matrix = new android.graphics.Matrix();
        matrix.setScale(scale, scale);
        matrix.postTranslate((size - source.getWidth() * scale) / 2f, (size - source.getHeight() * scale) / 2f);
        paint.getShader().setLocalMatrix(matrix);
        canvas.drawCircle(size / 2f, size / 2f, size / 2f, paint);
        return out;
    }
}
