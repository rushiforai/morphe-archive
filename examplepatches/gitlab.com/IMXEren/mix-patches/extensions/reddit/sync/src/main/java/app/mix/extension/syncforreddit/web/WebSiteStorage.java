/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.web;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.webkit.WebStorage;

import java.io.File;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import app.morphe.extension.shared.Utils;

/**
 * Keeps the website session's site storage (IndexedDB, service workers, local storage) from
 * growing without end. Reddit's pages rebuild it on their next load. The login lives in cookies,
 * which this never touches.
 */
final class WebSiteStorage {
    private static final String TAG = "MixWebSession";
    // Measured on disk: the quota Android reports leaves out the storage engines' own files.
    private static final long LIMIT_BYTES = 32L * 1024 * 1024;
    private static final String[] SITE_DATA = {"IndexedDB", "Service Worker", "Local Storage", "File System"};
    private static final long WAIT_MS = 10_000;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private WebSiteStorage() {
    }

    /** Callers hold {@link WebViewTransport#SESSION_LOCK}, so no website page is using it meanwhile. */
    static void trimIfLarge() {
        File profile = new File(Utils.getContext().getApplicationInfo().dataDir, "app_webview/Default");
        long used = 0;
        for (String name : SITE_DATA) used += size(new File(profile, name));
        if (used <= LIMIT_BYTES) return;
        CountDownLatch done = new CountDownLatch(1);
        MAIN.post(() -> {
            try {
                WebStorage.getInstance().deleteAllData();
            } catch (RuntimeException error) {
                Log.w(TAG, "website storage clear failed: " + error.getClass().getSimpleName());
            } finally {
                done.countDown();
            }
        });
        try {
            done.await(WAIT_MS, TimeUnit.MILLISECONDS);
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
        }
        Log.i(TAG, "cleared website storage of " + used / (1024 * 1024) + " MB");
    }

    private static long size(File file) {
        if (file.isFile()) return file.length();
        File[] children = file.listFiles();
        long total = 0;
        if (children != null) for (File child : children) total += size(child);
        return total;
    }
}
