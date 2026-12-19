package app.template.extension.extension;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;
import android.widget.ImageView;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Thumbnails for the ranked sheet: a small bounded cache, three background threads, bitmaps
 * decoded at about the size they are shown. No library: the extension is merged into the app.
 */
final class ImageLoader {

    private ImageLoader() {}

    private static final int MAX_BYTES = 2 * 1024 * 1024;
    /** Android state lives apart so the pure helpers below load on a plain JVM (unit tests). */
    private static final class Holder {
        static final ExecutorService POOL = Executors.newFixedThreadPool(3);
        static final Handler MAIN = new Handler(Looper.getMainLooper());
        static final LruCache<String, Bitmap> CACHE =
            new LruCache<String, Bitmap>((int) Math.max(2 * 1024 * 1024, Runtime.getRuntime().maxMemory() / 16)) {
                @Override
                protected int sizeOf(String key, Bitmap value) {
                    return value.getByteCount();
                }
            };
    }

    /** Shows {@code url} in {@code view} when it has loaded; the view keeps its placeholder until then and on failure. */
    static void load(final ImageView view, final String url, final int targetW, final int targetH) {
        view.setTag(url);
        Bitmap hit = url == null ? null : Holder.CACHE.get(url);
        if (hit != null) {
            view.setImageBitmap(hit);
            return;
        }
        view.setImageDrawable(null);
        if (url == null) return;
        Holder.POOL.execute(new Runnable() {
            @Override public void run() {
                // Skip the download when the row was recycled while this waited in the queue.
                if (!url.equals(view.getTag())) return;
                final Bitmap bitmap = fetch(url, targetW, targetH);
                if (bitmap == null) return;
                Holder.CACHE.put(url, bitmap);
                Holder.MAIN.post(new Runnable() {
                    @Override public void run() {
                        // The row may have been recycled for another product meanwhile.
                        if (url.equals(view.getTag())) view.setImageBitmap(bitmap);
                    }
                });
            }
        });
    }

    private static Bitmap fetch(String url, int targetW, int targetH) {
        HttpURLConnection conn = null;
        try {
            String current = url;
            for (int hop = 0; hop < 4; hop++) {
                conn = (HttpURLConnection) new URL(current).openConnection();
                conn.setConnectTimeout(8000);
                conn.setReadTimeout(8000);
                conn.setInstanceFollowRedirects(false);
                conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36");
                int code = conn.getResponseCode();
                if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                    String next = conn.getHeaderField("Location");
                    conn.disconnect();
                    conn = null;
                    if (next == null || next.isEmpty()) return null;
                    current = new URL(new URL(current), next).toString();
                    continue;
                }
                if (code != 200) return null;
                byte[] data = read(conn.getInputStream());
                if (data == null) return null;
                BitmapFactory.Options bounds = new BitmapFactory.Options();
                bounds.inJustDecodeBounds = true;
                BitmapFactory.decodeByteArray(data, 0, data.length, bounds);
                BitmapFactory.Options opts = new BitmapFactory.Options();
                opts.inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight, targetW, targetH);
                return BitmapFactory.decodeByteArray(data, 0, data.length, opts);
            }
            return null;
        } catch (Throwable t) {
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static byte[] read(InputStream in) throws java.io.IOException {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream(16384);
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) {
                if (out.size() + n > MAX_BYTES) return null;
                out.write(buf, 0, n);
            }
            return out.toByteArray();
        } finally {
            in.close();
        }
    }

    /** The largest power-of-two shrink that leaves both dimensions >= target, capping extreme aspect ratios. */
    static int sampleSize(int width, int height, int targetW, int heightTarget) {
        int sample = 1;
        if (width <= 0 || height <= 0 || targetW <= 0 || heightTarget <= 0) return sample;
        int maxCap = Math.max(targetW, heightTarget) * 4;
        while ((width / (sample * 2) >= targetW && height / (sample * 2) >= heightTarget)
            || width / sample > maxCap || height / sample > maxCap) {
            sample *= 2;
        }
        return sample;
    }
}
