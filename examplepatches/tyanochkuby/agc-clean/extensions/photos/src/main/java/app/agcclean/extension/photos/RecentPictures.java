package app.agcclean.extension.photos;

import android.os.Handler;
import android.os.Looper;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;

/**
 * Keeps the last decoded pictures for a few seconds. Photos asks for the same photo in several sizes when it opens it,
 * so this decodes it once. Requests for a picture that is being decoded wait for it.
 */
final class RecentPictures {

    /** The open photo and its two neighbours. A picture of 12 megapixels takes 25 MB. */
    private static final int LIMIT = 3;
    private static final long KEEP_MS = 10_000;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Runnable FORGET = RecentPictures::forget;

    private static final Map<Object, FutureTask<Picture>> PICTURES = new LinkedHashMap<Object, FutureTask<Picture>>(8, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Entry<Object, FutureTask<Picture>> eldest) {
            return size() > LIMIT;
        }
    };

    /** The key has to identify the content of the photo. */
    static Picture get(Object key, Callable<Picture> decoder) throws IOException {
        FutureTask<Picture> task;
        synchronized (PICTURES) {
            task = PICTURES.computeIfAbsent(key, missing -> new FutureTask<>(decoder));
        }
        MAIN.removeCallbacks(FORGET);
        MAIN.postDelayed(FORGET, KEEP_MS);
        // Only the first call decodes, later ones return at once.
        task.run();
        try {
            return task.get();
        } catch (ExecutionException e) {
            synchronized (PICTURES) {
                PICTURES.remove(key, task);
            }
            throw new IOException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException(e);
        }
    }

    private static void forget() {
        synchronized (PICTURES) {
            PICTURES.clear();
        }
    }
}
