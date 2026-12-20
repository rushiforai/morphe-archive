package app.zen.extension.cache;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Process;
import android.util.Log;

import java.io.File;
import java.io.FileInputStream;

/**
 * Патч «Auto clear cache»: кэш «Дзена» не разрастается.
 *
 * <ul>
 *   <li>Лимиты самих кэшей (видео, картинки) уменьшает байткод патча.</li>
 *   <li>Здесь: если кэш (cache и внешний cache) больше {@link #LIMIT_BYTES} или с прошлой очистки прошло
 *       {@link #MAX_AGE_MS}, при следующем запуске он очищается целиком. Очистка — до того, как приложение
 *       откроет свои кэши: файлы мгновенно переносятся в служебную папку и удаляются в фоне, поэтому запуск
 *       не замедляется и открытые кэши не ломаются.</li>
 *   <li>Размер проверяется в фоне через 30 секунд после запуска и когда приложение уходит в фон.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class CacheCleaner {
    private static final String TAG = "ZenCacheCleaner";
    private static final String PREFS = "zen_cache_cleaner";
    private static final String KEY_PENDING = "pending";
    private static final String KEY_LAST_CLEAN = "last_clean";
    private static final String TRASH = ".zen_trash";
    static final long LIMIT_BYTES = 150L * 1024 * 1024;
    static final long MAX_AGE_MS = 3L * 24 * 60 * 60 * 1000;

    private static boolean installed;
    private static int started;

    private CacheCleaner() {}

    /** Из начала ZenApp.onCreate. */
    public static void onAppCreate(final Application app) {
        if (installed) return;
        installed = true;
        try {
            if (!isMainProcess(app)) return;
            final SharedPreferences prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            long now = System.currentTimeMillis();
            if (!prefs.contains(KEY_LAST_CLEAN)) prefs.edit().putLong(KEY_LAST_CLEAN, now).apply();
            if (prefs.getBoolean(KEY_PENDING, false)) {
                int moved = moveToTrash(app.getCacheDir()) + moveToTrash(app.getExternalCacheDir());
                prefs.edit().putBoolean(KEY_PENDING, false).putLong(KEY_LAST_CLEAN, now).apply();
                Log.i(TAG, "cache cleared on start, entries: " + moved);
            }
            background(app, 30_000);
            app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override public void onActivityStarted(Activity activity) { started++; }
                @Override public void onActivityStopped(Activity activity) {
                    started = Math.max(0, started - 1);
                    if (started == 0) background(app, 2_000); // приложение ушло в фон
                }
                @Override public void onActivityCreated(Activity activity, Bundle savedInstanceState) {}
                @Override public void onActivityResumed(Activity activity) {}
                @Override public void onActivityPaused(Activity activity) {}
                @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}
                @Override public void onActivityDestroyed(Activity activity) {}
            });
        } catch (Throwable t) {
            Log.e(TAG, "init", t);
        }
    }

    /** Удалить перенесённое и проверить размер (в фоне, с низким приоритетом). */
    private static void background(final Context app, final long delayMs) {
        Thread thread = new Thread(new Runnable() {
            @Override public void run() {
                try {
                    Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND);
                    Thread.sleep(delayMs);
                    deleteTrash(app.getCacheDir());
                    deleteTrash(app.getExternalCacheDir());
                    SharedPreferences prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
                    long size = size(app.getCacheDir(), 0) + size(app.getExternalCacheDir(), 0);
                    long age = System.currentTimeMillis() - prefs.getLong(KEY_LAST_CLEAN, System.currentTimeMillis());
                    boolean pending = size > LIMIT_BYTES || age > MAX_AGE_MS;
                    if (pending != prefs.getBoolean(KEY_PENDING, false)) prefs.edit().putBoolean(KEY_PENDING, pending).apply();
                    Log.i(TAG, "cache " + (size >> 20) + " MB, clean on next start: " + pending);
                } catch (Throwable t) {
                    Log.w(TAG, "check", t);
                }
            }
        }, "ZenCacheCleaner");
        thread.setDaemon(true);
        thread.start();
    }

    private static int moveToTrash(File dir) {
        if (dir == null) return 0;
        File[] children = dir.listFiles();
        if (children == null) return 0;
        File trash = new File(dir, TRASH);
        if (!trash.isDirectory() && !trash.mkdirs()) return 0;
        int moved = 0;
        long stamp = System.nanoTime();
        for (File child : children) {
            if (child.getName().equals(TRASH)) continue;
            if (child.renameTo(new File(trash, child.getName() + "." + stamp))) moved++;
        }
        return moved;
    }

    private static void deleteTrash(File dir) {
        if (dir == null) return;
        File trash = new File(dir, TRASH);
        if (trash.exists()) delete(trash, 0);
    }

    private static void delete(File f, int depth) {
        if (depth < 64 && f.isDirectory()) {
            File[] children = f.listFiles();
            if (children != null) for (File c : children) delete(c, depth + 1);
        }
        //noinspection ResultOfMethodCallIgnored
        f.delete();
    }

    private static long size(File f, int depth) {
        if (f == null || depth > 64) return 0;
        if (f.isFile()) return f.length();
        File[] children = f.listFiles();
        if (children == null) return 0;
        long total = 0;
        for (File c : children) total += size(c, depth + 1);
        return total;
    }

    private static boolean isMainProcess(Context c) {
        try {
            FileInputStream in = new FileInputStream("/proc/self/cmdline");
            byte[] buf = new byte[256];
            int n;
            try {
                n = in.read(buf);
            } finally {
                in.close();
            }
            int len = 0;
            while (len < n && buf[len] != 0) len++;
            return new String(buf, 0, len, "UTF-8").equals(c.getPackageName());
        } catch (Throwable t) {
            return true;
        }
    }
}
