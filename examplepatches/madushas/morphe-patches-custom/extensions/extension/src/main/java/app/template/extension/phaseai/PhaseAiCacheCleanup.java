package app.template.extension.phaseai;

import android.content.Context;
import android.content.SharedPreferences;

import java.io.File;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * "Clear old cached images" from the shared Phase AI runtime: on app start, at most once
 * per day, deletes only image/media cache files older than the chosen age inside the app's
 * own cache directories. Never touches files outside cache, never follows symlinks and
 * never deletes the directories themselves.
 */
public final class PhaseAiCacheCleanup {
    private static final String PREFS = "morphe_phaseai_cache";
    private static final String LAST_RUN = "last_run_day";
    private static final int MAX_VISITED = 8_000;
    private static final Set<String> IMAGE_EXTENSIONS = new HashSet<>(Arrays.asList(
            "png", "jpg", "jpeg", "webp", "gif", "bmp", "heic", "heif", "avif", "svg"));
    private static final long DAY_MS = 24L * 60L * 60L * 1000L;

    private PhaseAiCacheCleanup() {}

    /** Schedules the cleanup on a daemon worker thread; called from the init provider. */
    public static void schedule(final Context context) {
        try {
            final Context app = context.getApplicationContext() != null
                    ? context.getApplicationContext() : context;
            if (app == null || !PhaseAiSettings.safeEffectiveBoolean(PhaseAiSettings.CACHE_CLEANUP, false)) {
                return;
            }
            final int days = parseDays(PhaseAiSettings.safeString(
                    PhaseAiSettings.CACHE_CLEANUP_DAYS, "7 days"));
            final SharedPreferences prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            long today = System.currentTimeMillis() / DAY_MS;
            if (prefs.getLong(LAST_RUN, -1L) == today) return;
            prefs.edit().putLong(LAST_RUN, today).apply();
            Thread worker = new Thread(() -> {
                try {
                    long cutoff = System.currentTimeMillis() - days * DAY_MS;
                    deleteOldImages(app.getCacheDir(), cutoff);
                    deleteOldImages(app.getExternalCacheDir(), cutoff);
                } catch (Throwable ignored) {
                    // Fail open: cache cleanup is best effort.
                }
            }, "morphe-cache-cleanup");
            worker.setDaemon(true);
            worker.start();
        } catch (Throwable ignored) {
            // Fail open.
        }
    }

    static int parseDays(String value) {
        if (value == null) return 7;
        String trimmed = value.trim().toLowerCase(Locale.US);
        try {
            int parsed = Integer.parseInt(trimmed.replace(" days", "").replace(" day", "").trim());
            if (parsed == 3 || parsed == 7 || parsed == 30) return parsed;
        } catch (NumberFormatException ignored) {
        }
        return 7;
    }

    /** Deletes image files older than [cutoff] under [root]; returns the deleted count. */
    static int deleteOldImages(File root, long cutoff) {
        if (root == null || !root.isDirectory()) return 0;
        int deleted = 0;
        int visited = 0;
        ArrayDeque<File> queue = new ArrayDeque<>();
        queue.add(root);
        String canonicalRoot;
        try {
            canonicalRoot = root.getCanonicalPath();
        } catch (Throwable failure) {
            canonicalRoot = root.getAbsolutePath();
        }
        while (!queue.isEmpty() && visited < MAX_VISITED) {
            File dir = queue.poll();
            File[] children = dir.listFiles();
            if (children == null) continue;
            for (File child : children) {
                if (++visited > MAX_VISITED) break;
                try {
                    String canonical = child.getCanonicalPath();
                    if (!canonical.startsWith(canonicalRoot + File.separator)) continue;
                    if (child.isDirectory()) {
                        queue.add(child);
                        continue;
                    }
                    if (!child.isFile() || !isImage(child.getName())) continue;
                    if (child.lastModified() < cutoff && child.delete()) deleted++;
                } catch (Throwable ignored) {
                    // Skip unreadable/vanishing entries.
                }
            }
        }
        return deleted;
    }

    private static boolean isImage(String name) {
        int dot = name.lastIndexOf('.');
        if (dot < 0 || dot + 1 >= name.length()) return false;
        return IMAGE_EXTENSIONS.contains(name.substring(dot + 1).toLowerCase(Locale.US));
    }
}
