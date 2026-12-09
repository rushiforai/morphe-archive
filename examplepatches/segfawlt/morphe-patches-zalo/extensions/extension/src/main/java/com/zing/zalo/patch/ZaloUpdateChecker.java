package com.zing.zalo.patch;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.widget.Toast;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicBoolean;
import org.json.JSONObject;

/**
 * Checks raw GitHub patches-bundle.json for newer versions (24h auto-check + manual trigger).
 */
public final class ZaloUpdateChecker {
    public static final String KEY_AUTO_CHECK_UPDATES = "auto_check_updates";
    private static final String KEY_LAST_CHECK_MS = "last_update_check_ms";
    private static final String KEY_SKIPPED_VERSION = "skipped_update_version";

    private static final String REPO = "segfawlt/morphe-patches-zalo";
    private static final String BUNDLE_URL = "https://raw.githubusercontent.com/" + REPO + "/main/patches-bundle.json";
    private static final String RELEASE_URL_PREFIX = "https://github.com/" + REPO + "/releases/tag/v";
    private static final long CHECK_INTERVAL_MS = 24L * 60 * 60 * 1000;
    private static final long SHOW_DELAY_MS = 3000L;
    private static final int MAX_BYTES = 512 * 1024;

    private static final AtomicBoolean INSTALLED = new AtomicBoolean(false);
    private static final AtomicBoolean MANUAL_RUNNING = new AtomicBoolean(false);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static volatile Context sAppContext;
    private static volatile boolean sShownThisSession;
    private static volatile long sFirstResumeAt;
    private static volatile Release sPendingAutoRelease;
    private static WeakReference<Activity> sResumedActivity = new WeakReference<Activity>(null);

    static final class Release {
        final String version;
        final String notes;
        final String downloadUrl;
        final String releaseUrl;

        Release(String version, String notes, String downloadUrl) {
            this.version = version;
            this.notes = notes != null ? notes : "";
            this.downloadUrl = downloadUrl != null ? downloadUrl : "";
            this.releaseUrl = RELEASE_URL_PREFIX + version;
        }
    }

    private ZaloUpdateChecker() {
    }

    public static void install(Context ctx) {
        if (ctx == null || !INSTALLED.compareAndSet(false, true)) {
            return;
        }
        try {
            if (!isMainProcess(ctx)) {
                return;
            }
            Context appCtx = ctx.getApplicationContext();
            sAppContext = appCtx != null ? appCtx : ctx;
            Application app = ctx instanceof Application
                ? (Application) ctx
                : (appCtx instanceof Application ? (Application) appCtx : null);
            if (app != null) {
                registerLifecycle(app);
            }

            if (!isAutoCheckEnabled(sAppContext)) {
                return;
            }
            SharedPreferences prefs = sAppContext.getSharedPreferences(ZaloTweaks.PREFS_NAME, Context.MODE_PRIVATE);
            long lastCheck = prefs.getLong(KEY_LAST_CHECK_MS, 0L);
            if (System.currentTimeMillis() - lastCheck < CHECK_INTERVAL_MS) {
                return;
            }
            startAutoCheck(sAppContext);
        } catch (Throwable t) {
            ZaloBugLog.e("ZaloUpdateChecker", "install failed", t);
        }
    }

    public static boolean isAutoCheckEnabled(Context ctx) {
        Context target = ctx != null ? ctx : sAppContext;
        if (target == null) {
            return true;
        }
        try {
            return target.getSharedPreferences(ZaloTweaks.PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_AUTO_CHECK_UPDATES, true);
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static void setAutoCheckEnabled(Context ctx, boolean enabled) {
        Context target = ctx != null ? ctx : sAppContext;
        if (target != null) {
            try {
                target.getSharedPreferences(ZaloTweaks.PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean(KEY_AUTO_CHECK_UPDATES, enabled)
                    .apply();
            } catch (Throwable ignored) {
            }
        }
    }

    public static void skipVersion(Context ctx, String version) {
        Context target = ctx != null ? ctx : sAppContext;
        if (target != null && version != null) {
            try {
                target.getSharedPreferences(ZaloTweaks.PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putString(KEY_SKIPPED_VERSION, normalizeVersion(version))
                    .apply();
            } catch (Throwable ignored) {
            }
        }
    }

    public static void checkNow(final Context ctx) {
        if (ctx == null) {
            return;
        }
        final Context appCtx = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        sAppContext = appCtx;
        final boolean vi = ZaloTweaksUI.isVietnamese(ctx);
        if (!MANUAL_RUNNING.compareAndSet(false, true)) {
            Toast.makeText(
                ctx,
                vi ? "Đang kiểm tra cập nhật..." : "Already checking for updates...",
                Toast.LENGTH_SHORT
            ).show();
            return;
        }

        Toast.makeText(
            ctx,
            vi ? "Đang kiểm tra cập nhật..." : "Checking for updates...",
            Toast.LENGTH_SHORT
        ).show();

        Thread t = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    final Release remote = fetchRemoteRelease();
                    recordCheckTimestamp(appCtx);
                    final String installed = ZaloBuildInfo.version();
                    MAIN.post(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                Activity host = pickActivity(ctx);
                                if (remote == null) {
                                    Toast.makeText(
                                        appCtx,
                                        vi ? "Không thể kiểm tra cập nhật" : "Could not check for updates",
                                        Toast.LENGTH_SHORT
                                    ).show();
                                    return;
                                }
                                if (isNewer(remote.version, installed)) {
                                    if (host != null && !host.isFinishing() && !host.isDestroyed()) {
                                        sShownThisSession = true;
                                        ZaloUpdateDialog.show(host, installed, remote);
                                    } else {
                                        Toast.makeText(
                                            appCtx,
                                            vi ? "Có bản vá mới: v" + remote.version : "New patch version available: v" + remote.version,
                                            Toast.LENGTH_LONG
                                        ).show();
                                    }
                                } else {
                                    Toast.makeText(
                                        appCtx,
                                        vi
                                            ? "Bạn đang dùng phiên bản mới nhất (v" + installed + ")"
                                            : "You are on the latest version (v" + installed + ")",
                                        Toast.LENGTH_SHORT
                                    ).show();
                                }
                            } finally {
                                MANUAL_RUNNING.set(false);
                            }
                        }
                    });
                } catch (Throwable err) {
                    ZaloBugLog.e("ZaloUpdateChecker", "manual check failed", err);
                    MAIN.post(new Runnable() {
                        @Override
                        public void run() {
                            MANUAL_RUNNING.set(false);
                            Toast.makeText(
                                appCtx,
                                vi ? "Không thể kiểm tra cập nhật" : "Could not check for updates",
                                Toast.LENGTH_SHORT
                            ).show();
                        }
                    });
                }
            }
        }, "ZaloTweaks-ManualUpdateCheck");
        t.setDaemon(true);
        t.start();
    }

    private static void startAutoCheck(final Context appCtx) {
        Thread t = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    Release remote = fetchRemoteRelease();
                    recordCheckTimestamp(appCtx);
                    if (remote == null) {
                        return;
                    }
                    String installed = ZaloBuildInfo.version();
                    if (!isNewer(remote.version, installed)) {
                        return;
                    }
                    String skipped = appCtx.getSharedPreferences(ZaloTweaks.PREFS_NAME, Context.MODE_PRIVATE)
                        .getString(KEY_SKIPPED_VERSION, "");
                    if (normalizeVersion(remote.version).equals(normalizeVersion(skipped))) {
                        return;
                    }
                    synchronized (ZaloUpdateChecker.class) {
                        sPendingAutoRelease = remote;
                    }
                    schedulePendingShow();
                } catch (Throwable err) {
                    ZaloBugLog.e("ZaloUpdateChecker", "auto check failed", err);
                }
            }
        }, "ZaloTweaks-AutoUpdateCheck");
        t.setDaemon(true);
        t.start();
    }

    private static void registerLifecycle(Application app) {
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
            }

            @Override
            public void onActivityStarted(Activity activity) {
            }

            @Override
            public void onActivityResumed(Activity activity) {
                sResumedActivity = new WeakReference<Activity>(activity);
                if (sFirstResumeAt == 0L) {
                    sFirstResumeAt = SystemClock.uptimeMillis();
                }
                schedulePendingShow();
            }

            @Override
            public void onActivityPaused(Activity activity) {
                Activity cur = sResumedActivity.get();
                if (cur == activity) {
                    sResumedActivity.clear();
                }
            }

            @Override
            public void onActivityStopped(Activity activity) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
            }
        });
    }

    private static void schedulePendingShow() {
        final Release pending;
        synchronized (ZaloUpdateChecker.class) {
            pending = sPendingAutoRelease;
        }
        if (pending == null || sShownThisSession || sFirstResumeAt == 0L) {
            return;
        }
        long elapsed = SystemClock.uptimeMillis() - sFirstResumeAt;
        long delay = Math.max(0L, SHOW_DELAY_MS - elapsed);
        MAIN.postDelayed(new Runnable() {
            @Override
            public void run() {
                Release rel;
                synchronized (ZaloUpdateChecker.class) {
                    if (sShownThisSession || sPendingAutoRelease == null) {
                        return;
                    }
                    Activity act = sResumedActivity.get();
                    if (act == null || act.isFinishing() || act.isDestroyed()) {
                        return;
                    }
                    rel = sPendingAutoRelease;
                    sPendingAutoRelease = null;
                    sShownThisSession = true;
                    ZaloUpdateDialog.show(act, ZaloBuildInfo.version(), rel);
                }
            }
        }, delay);
    }

    private static Release fetchRemoteRelease() throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(BUNDLE_URL).openConnection();
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(10000);
        conn.setInstanceFollowRedirects(true);
        conn.setRequestProperty("Accept", "application/json");
        conn.setRequestProperty("User-Agent", "ZaloTweaks-UpdateChecker");
        try {
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                throw new IllegalStateException("HTTP " + code);
            }
            InputStream is = conn.getInputStream();
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int total = 0;
            int n;
            while ((n = is.read(buf)) != -1) {
                total += n;
                if (total > MAX_BYTES) {
                    throw new IllegalStateException("Response exceeds max bytes");
                }
                bos.write(buf, 0, n);
            }
            JSONObject obj = new JSONObject(new String(bos.toByteArray(), StandardCharsets.UTF_8));
            String version = obj.optString("version", "").trim();
            if (version.isEmpty()) {
                return null;
            }
            return new Release(
                normalizeVersion(version),
                obj.optString("description", ""),
                obj.optString("download_url", "")
            );
        } finally {
            conn.disconnect();
        }
    }

    private static void recordCheckTimestamp(Context appCtx) {
        try {
            appCtx.getSharedPreferences(ZaloTweaks.PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putLong(KEY_LAST_CHECK_MS, System.currentTimeMillis())
                .apply();
        } catch (Throwable ignored) {
        }
    }

    private static Activity pickActivity(Context ctx) {
        Activity fromCtx = ZaloRestartTracker.activityOf(ctx);
        if (fromCtx != null && !fromCtx.isFinishing() && !fromCtx.isDestroyed()) {
            return fromCtx;
        }
        return sResumedActivity.get();
    }

    private static boolean isMainProcess(Context ctx) {
        String pkg = ctx.getPackageName();
        String proc = currentProcessName();
        return proc == null || proc.isEmpty() || pkg.equals(proc);
    }

    private static String currentProcessName() {
        if (Build.VERSION.SDK_INT >= 28) {
            try {
                return Application.getProcessName();
            } catch (Throwable ignored) {
            }
        }
        FileInputStream fis = null;
        try {
            fis = new FileInputStream("/proc/self/cmdline");
            byte[] buf = new byte[256];
            int n = fis.read(buf);
            if (n > 0) {
                int len = 0;
                while (len < n && buf[len] != 0) {
                    len++;
                }
                return new String(buf, 0, len, StandardCharsets.UTF_8).trim();
            }
        } catch (Throwable ignored) {
        } finally {
            if (fis != null) {
                try {
                    fis.close();
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }

    static String normalizeVersion(String raw) {
        if (raw == null) {
            return "";
        }
        String s = raw.trim();
        if (s.startsWith("v") || s.startsWith("V")) {
            s = s.substring(1).trim();
        }
        return s;
    }

    static boolean isNewer(String remoteRaw, String installedRaw) {
        String r = normalizeVersion(remoteRaw);
        String i = normalizeVersion(installedRaw);
        if (r.isEmpty() || i.isEmpty() || "unknown".equalsIgnoreCase(i)) {
            return false;
        }
        return compareVersions(r, i) > 0;
    }

    static int compareVersions(String a, String b) {
        String[] partsA = a.split("-", 2);
        String[] partsB = b.split("-", 2);
        String[] numsA = partsA[0].split("\\.");
        String[] numsB = partsB[0].split("\\.");
        int max = Math.max(numsA.length, numsB.length);
        for (int idx = 0; idx < max; idx++) {
            int va = idx < numsA.length ? parseIntSafe(numsA[idx]) : 0;
            int vb = idx < numsB.length ? parseIntSafe(numsB[idx]) : 0;
            if (va != vb) {
                return va < vb ? -1 : 1;
            }
        }
        String preA = partsA.length > 1 ? partsA[1] : "";
        String preB = partsB.length > 1 ? partsB[1] : "";
        if (preA.isEmpty() && preB.isEmpty()) {
            return 0;
        }
        if (preA.isEmpty()) {
            return 1;
        }
        if (preB.isEmpty()) {
            return -1;
        }
        String[] tokA = preA.split("\\.");
        String[] tokB = preB.split("\\.");
        int tokMax = Math.max(tokA.length, tokB.length);
        for (int idx = 0; idx < tokMax; idx++) {
            if (idx >= tokA.length) return -1;
            if (idx >= tokB.length) return 1;
            int na = parseIntStrict(tokA[idx]);
            int nb = parseIntStrict(tokB[idx]);
            if (na >= 0 && nb >= 0) {
                if (na != nb) return na < nb ? -1 : 1;
            } else {
                int cmp = tokA[idx].compareToIgnoreCase(tokB[idx]);
                if (cmp != 0) return cmp;
            }
        }
        return 0;
    }

    private static int parseIntSafe(String s) {
        try {
            return Integer.parseInt(s.replaceAll("[^0-9]", ""));
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static int parseIntStrict(String s) {
        try {
            return Integer.parseInt(s);
        } catch (Throwable ignored) {
            return -1;
        }
    }
}
