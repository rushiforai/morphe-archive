package app.hushmessenger.extension;

import android.content.Context;
import java.io.File;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/**
 * Keeps Messenger's own analytics folder small while `Stop analytics uploads` is on. Messenger deletes each batch of
 * usage statistics once its upload goes through, so with every upload skipped the folder only grew: 408 MB in 14218
 * files on one phone (#427). Each skipped upload start lets this trim it back to the newest batches, at most every few
 * hours, on a background thread.
 */
final class AnalyticsStore {
    static final String FOLDER = "app_analytics";
    /** What stays after a trim: the newest batches, enough to upload once the switch goes off. */
    static final long KEEP_BYTES = 16L << 20;
    /** A batch written more recently than this may still be open, so it's never deleted. */
    static final long SETTLED_MS = 10 * 60_000L;
    static final long EVERY_MS = 6 * 60 * 60_000L;
    /** The most files one trim looks at, so a folder loop or a runaway store can't hold the thread. */
    static final int MAX_FILES = 200_000;

    private static final Object LOCK = new Object();
    private static long lastTrim;
    private static boolean running;

    private AnalyticsStore() {}

    /** Starts a trim of this app's analytics folder unless one ran in the last few hours or is running now. */
    static void trimSoon(Context context) {
        if (context == null) return;
        long now = System.currentTimeMillis();
        synchronized (LOCK) {
            if (running || (lastTrim != 0 && now - lastTrim < EVERY_MS)) return;
            running = true;
            lastTrim = now;
        }
        Thread thread = new Thread(() -> {
            try {
                String data = context.getApplicationInfo().dataDir;
                if (data != null) {
                    int deleted = trim(new File(data, FOLDER), KEEP_BYTES, System.currentTimeMillis());
                    if (deleted > 0) android.util.Log.i("HushMessenger", "analytics_uploads: trimmed " + deleted + " old analytics files");
                }
            } catch (RuntimeException error) {
                Settings.hookFailedPrivately("analytics_uploads", "Couldn't trim the analytics folder", error);
            } finally {
                synchronized (LOCK) { running = false; }
            }
        }, "HushAnalyticsTrim");
        thread.setDaemon(true);
        thread.setPriority(Thread.MIN_PRIORITY);
        thread.start();
    }

    static void resetForTests() {
        synchronized (LOCK) {
            lastTrim = 0;
            running = false;
        }
    }

    /**
     * Deletes the oldest settled files under [dir] until what's left comes to [keep] bytes or less. Files changed in the
     * last [SETTLED_MS] always stay and count toward [keep]. Folders and links are never deleted or followed. Returns how
     * many files went.
     */
    static int trim(File dir, long keep, long now) {
        List<File> files = new ArrayList<>();
        ArrayDeque<File> folders = new ArrayDeque<>();
        folders.add(dir);
        while (!folders.isEmpty() && files.size() < MAX_FILES) {
            File[] entries = folders.poll().listFiles();
            if (entries == null) continue;
            for (File entry : entries) {
                if (java.nio.file.Files.isSymbolicLink(entry.toPath())) continue;
                if (entry.isDirectory()) folders.add(entry);
                else if (entry.isFile()) files.add(entry);
            }
        }
        int count = files.size();
        long[] modified = new long[count], size = new long[count];
        Integer[] order = new Integer[count];
        for (int i = 0; i < count; i++) {
            modified[i] = files.get(i).lastModified();
            size[i] = files.get(i).length();
            order[i] = i;
        }
        java.util.Arrays.sort(order, (a, b) -> Long.compare(modified[b], modified[a]));
        long kept = 0;
        int deleted = 0;
        for (int i : order) {
            boolean settled = now - modified[i] >= SETTLED_MS;
            if (!settled || kept + size[i] <= keep) {
                kept += size[i];
                continue;
            }
            if (files.get(i).delete()) deleted++;
            else kept += size[i];
        }
        return deleted;
    }
}
