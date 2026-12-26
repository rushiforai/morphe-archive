/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.update;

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

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.settings.ZaxorBuildInfo;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Tells the user when a newer Zaxor patch bundle is published. Reads the public
 * {@code patches-bundle.json} of the stable ({@code main}) channel, plus the preview ({@code dev})
 * channel when preview versions are on, and compares the highest version with the one this APK was
 * patched with. Nothing is sent besides the plain GET of those files.
 *
 * <p>Automatic check: main process only, at most once per 24 hours, and only while "New patch
 * notifications" is on; the dialog appears about 3 seconds after the first Activity resumes, at
 * most once per app session. The manual "Check for updates now" ignores both the 24-hour limit and
 * a skipped version, and reports the result with a toast when there is nothing to show.
 */
public final class UpdateChecker {
    private UpdateChecker() { }

    private static final String TAG = "UpdateChecker";
    private static final String REPOSITORY = "K4Z3X0R/kazexor-patches";
    private static final String STABLE_URL = "https://raw.githubusercontent.com/" + REPOSITORY + "/main/patches-bundle.json";
    private static final String PREVIEW_URL = "https://raw.githubusercontent.com/" + REPOSITORY + "/dev/patches-bundle.json";
    private static final String RELEASE_URL = "https://github.com/" + REPOSITORY + "/releases/tag/v";
    private static final long CHECK_INTERVAL_MS = 24L * 60 * 60 * 1000;
    private static final long SHOW_DELAY_MS = 3000;
    private static final int MAX_BYTES = 512 * 1024;

    private static volatile boolean installed;
    /** The automatic check has been started this session (it runs at most once). */
    private static boolean autoStarted;
    /** The update dialog has been shown this session (by either check). */
    private static boolean shownThisSession;
    /** A manual check is running. */
    private static volatile boolean manualRunning;
    /** Uptime of the first Activity resume; the automatic dialog is not shown before this plus the delay. */
    private static long firstResumeAt;
    /** Release found by the automatic check, waiting for a resumed Activity. */
    private static Release pending;
    private static WeakReference<Activity> resumed = new WeakReference<>(null);

    /** A published bundle: its version and markdown release notes. */
    static final class Release {
        final String version;
        final Version parsed;
        final String notes;
        final boolean preview;

        /** False when nothing in this release, or since the installed one, changed Zalo or the shared core. */
        boolean relevant = true;

        Release(String version, Version parsed, String notes) {
            this.version = version;
            this.parsed = parsed;
            this.notes = notes;
            this.preview = parsed.isPrerelease();
        }
    }

    /** Returned when a channel's bundle metadata has not been published (HTTP 404). */
    private static final class FeedUnavailableException extends IOException {
        FeedUnavailableException() {
            super("HTTP 404");
        }
    }

    /** Outcome of one check. */
    private static final class Result {
        final boolean failed;
        final Release newer;

        Result(boolean failed, Release newer) {
            this.failed = failed;
            this.newer = newer;
        }
    }

    // ==================== public entry points ====================

    /** Called from {@code MainApplication.attachBaseContext}, in every process; does nothing outside the main one. */
    public static void install(Context context) {
        try {
            if (installed || !(context instanceof Application)) return;
            installed = true;
            if (!isMainProcess(context)) return;
            ZaloEnv.ensureActivityTracking(context);
            ((Application) context).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override public void onActivityCreated(Activity activity, Bundle state) { }
                @Override public void onActivityStarted(Activity activity) { }
                @Override public void onActivityResumed(Activity activity) { onResumed(activity); }
                @Override public void onActivityPaused(Activity activity) { onPaused(activity); }
                @Override public void onActivityStopped(Activity activity) { }
                @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) { }
                @Override public void onActivityDestroyed(Activity activity) { }
            });
        } catch (Throwable failure) {
            ZaxorLog.swallowed(Patch.CORE, TAG, "install failed", failure);
        }
    }

    /** The version this APK was patched with, or {@code unknown}. */
    public static String installedVersion() {
        try {
            String version = ZaxorBuildInfo.version();
            return version == null || version.trim().isEmpty() ? "unknown" : version.trim();
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CORE, TAG, "bundle version unavailable", failure);
            return "unknown";
        }
    }

    /** True when the installed bundle is a preview (prerelease) build. */
    public static boolean isInstalledPreview() {
        Version version = Version.parse(installedVersion());
        return version != null && version.isPrerelease();
    }

    public static boolean isNotifyEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.UPDATE_NOTIFY, true);
    }

    /** Preview channel: the user's choice once they touched the toggle, else on for an installed preview build. */
    public static boolean isPreviewEnabled(Context context) {
        if (context == null) return false;
        SharedPreferences prefs = ZaxorPrefs.of(context);
        if (prefs.getBoolean(ZaxorPrefs.UPDATE_PREVIEW_USER_SET, false)) {
            return prefs.getBoolean(ZaxorPrefs.UPDATE_PREVIEW, false);
        }
        return isInstalledPreview();
    }

    public static void setPreviewEnabled(Context context, boolean enabled) {
        ZaxorPrefs.of(context).edit()
            .putBoolean(ZaxorPrefs.UPDATE_PREVIEW, enabled)
            .putBoolean(ZaxorPrefs.UPDATE_PREVIEW_USER_SET, true)
            .apply();
    }

    /** Wall-clock millis of the last successful check, 0 when there was none. */
    public static long lastCheck(Context context) {
        if (context == null) return 0;
        try {
            return ZaxorPrefs.of(context).getLong(ZaxorPrefs.UPDATE_LAST_CHECK, 0);
        } catch (ClassCastException wrongType) {
            return 0;
        }
    }

    public static boolean isChecking() {
        return manualRunning;
    }

    /**
     * "Check for updates now": checks both channels in use regardless of the 24-hour limit and the
     * skipped version, then shows the dialog or a toast. {@code done} runs on the main thread afterwards.
     */
    public static void checkNow(Context context, Runnable done) {
        try {
            if (context == null || manualRunning) return;
            manualRunning = true;
            Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
            boolean preview = isPreviewEnabled(context);
            String installed = installedVersion();
            WeakReference<Context> host = new WeakReference<>(context);
            startThread(() -> {
                Result result = check(app, installed, preview);
                postMain(() -> {
                    manualRunning = false;
                    try {
                        if (result.failed) {
                            toast(app, "Không kiểm tra được cập nhật. Hãy thử lại sau.\nCouldn't check for updates. Try again later.");
                        } else if (result.newer == null) {
                            toast(app, "Bạn đang dùng bản mới nhất (" + installed + ")\nYou're on the latest version ("
                                + installed + ")");
                        } else if (!result.newer.relevant) {
                            toast(app, "Bản " + result.newer.version + " không đổi gì cho Zalo, không cần vá lại.\n"
                                + result.newer.version + " has no Zalo changes, no need to patch again.");
                        } else {
                            Context target = host.get();
                            Activity activity = target == null ? null : ZaloEnv.activityOf(target);
                            if (activity == null || !isUsable(activity)) activity = resumed.get();
                            if (activity != null && isUsable(activity)) {
                                shownThisSession = true;
                                UpdateDialog.show(activity, installed, result.newer);
                            }
                        }
                    } catch (Throwable failure) {
                        ZaxorLog.e(Patch.CORE, TAG, "manual check result failed", failure);
                    }
                    if (done != null) runSafely(done);
                });
            }, () -> {
                // A crash in the worker must not leave the row stuck on "Checking…".
                manualRunning = false;
                if (done != null) runSafely(done);
            });
        } catch (Throwable failure) {
            manualRunning = false;
            ZaxorLog.e(Patch.CORE, TAG, "manual check failed to start", failure);
            if (done != null) runSafely(done);
        }
    }

    // ==================== automatic check ====================

    private static void onResumed(Activity activity) {
        try {
            resumed = new WeakReference<>(activity);
            if (!autoStarted) {
                autoStarted = true;
                firstResumeAt = SystemClock.uptimeMillis();
                startAutoCheck(activity.getApplicationContext());
            } else if (pending != null) {
                schedulePendingDialog();
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CORE, TAG, "resume hook failed", failure);
        }
    }

    private static void onPaused(Activity activity) {
        if (resumed.get() == activity) resumed = new WeakReference<>(null);
    }

    private static void startAutoCheck(Context app) {
        if (app == null || !isNotifyEnabled(app)) return;
        long last = lastCheck(app);
        long now = System.currentTimeMillis();
        if (last > 0 && now >= last && now - last < CHECK_INTERVAL_MS) return;
        String installed = installedVersion();
        if (Version.parse(installed) == null) {
            ZaxorLog.i(Patch.CORE, TAG, "automatic check skipped: installed version " + installed);
            return;
        }
        boolean preview = isPreviewEnabled(app);
        startThread(() -> {
            Result result = check(app, installed, preview);
            if (result.failed || result.newer == null || !result.newer.relevant) return;
            String skipped = ZaxorPrefs.of(app).getString(ZaxorPrefs.UPDATE_SKIPPED_VERSION, null);
            if (result.newer.version.equals(skipped)) {
                ZaxorLog.i(Patch.CORE, TAG, "update " + skipped + " was skipped by the user");
                return;
            }
            postMain(() -> {
                pending = result.newer;
                schedulePendingDialog();
            });
        }, null);
    }

    /** Shows the pending release once the delay after the first resume has passed and an Activity is in front. */
    private static void schedulePendingDialog() {
        long wait = Math.max(0, firstResumeAt + SHOW_DELAY_MS - SystemClock.uptimeMillis());
        postMainDelayed(() -> {
            Release release = pending;
            Activity activity = resumed.get();
            if (release == null || activity == null || !isUsable(activity)) return;
            pending = null;
            if (shownThisSession || !isNotifyEnabled(activity)) return;
            shownThisSession = true;
            UpdateDialog.show(activity, installedVersion(), release);
        }, wait);
    }

    // ==================== network ====================

    /** Fetches the channels in use and returns the highest release newer than {@code installed}. Off the main thread. */
    private static Result check(Context app, String installed, boolean preview) {
        Version current = Version.parse(installed);
        if (current == null) {
            ZaxorLog.w(Patch.CORE, TAG, "cannot compare, installed version is " + installed);
            return new Result(true, null);
        }
        Release best = null;
        boolean anySucceeded = false;
        boolean allNotFound = true;
        String[] urls = preview ? new String[] { STABLE_URL, PREVIEW_URL } : new String[] { STABLE_URL };
        for (String url : urls) {
            try {
                Release release = fetch(url);
                anySucceeded = true;
                allNotFound = false;
                if (best == null || release.parsed.compareTo(best.parsed) > 0) best = release;
            } catch (FeedUnavailableException unavailable) {
                ZaxorLog.i(Patch.CORE, TAG, "update feed not published yet (HTTP 404): " + url);
            } catch (Throwable failure) {
                allNotFound = false;
                ZaxorLog.w(Patch.CORE, TAG, "update check failed for " + url, failure);
            }
        }
        if (!anySucceeded && !allNotFound) return new Result(true, null);
        try {
            ZaxorPrefs.of(app).edit().putLong(ZaxorPrefs.UPDATE_LAST_CHECK, System.currentTimeMillis()).apply();
        } catch (RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.CORE, TAG, "saving last check failed", failure);
        }
        if (!anySucceeded) return new Result(false, null);
        Release newer = best != null && best.parsed.compareTo(current) > 0 ? best : null;
        if (newer != null) newer.relevant = changedFor(fetchAppChanges(newer.preview ? PREVIEW_URL : STABLE_URL), current);
        ZaxorLog.i(Patch.CORE, TAG, "checked: installed " + installed + ", latest "
            + (best == null ? "none" : best.version) + (preview ? " (with preview)" : ""));
        return new Result(false, newer);
    }

    /** Whether {@code app-changes.json} lists a Zalo or core change after {@code installed}; true when unreadable. */
    static boolean changedFor(String json, Version installed) {
        if (json == null) return true;
        try {
            JSONObject apps = new JSONObject(json);
            Version zalo = Version.parse(apps.getString("zalo"));
            Version core = Version.parse(apps.getString("core"));
            return zalo == null || core == null || zalo.compareTo(installed) > 0 || core.compareTo(installed) > 0;
        } catch (org.json.JSONException unreadable) {
            return true;
        }
    }

    private static String fetchAppChanges(String bundleUrl) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(
                bundleUrl.replace("patches-bundle.json", "app-changes.json")).openConnection();
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(15000);
            connection.setUseCaches(false);
            if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) return null;
            try (InputStream in = connection.getInputStream()) {
                return readLimited(in);
            }
        } catch (IOException | RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.CORE, TAG, "app change list unavailable", failure);
            return null;
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private static Release fetch(String address) throws IOException, org.json.JSONException {
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        try {
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(15000);
            connection.setUseCaches(false);
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Cache-Control", "no-cache");
            int code = connection.getResponseCode();
            if (code == HttpURLConnection.HTTP_NOT_FOUND) throw new FeedUnavailableException();
            if (code != HttpURLConnection.HTTP_OK) throw new IOException("HTTP " + code);
            String body;
            try (InputStream in = connection.getInputStream()) {
                body = readLimited(in);
            }
            JSONObject json = new JSONObject(body);
            String version = json.optString("version", "").trim();
            if (version.startsWith("v")) version = version.substring(1);
            Version parsed = Version.parse(version);
            if (parsed == null) throw new IOException("bad version \"" + version + "\"");
            return new Release(version, parsed, json.optString("description", ""));
        } finally {
            connection.disconnect();
        }
    }

    private static String readLimited(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int read;
        while ((read = in.read(buffer)) != -1) {
            out.write(buffer, 0, read);
            if (out.size() > MAX_BYTES) throw new IOException("response too large");
        }
        return new String(out.toByteArray(), StandardCharsets.UTF_8);
    }

    // ==================== helpers ====================

    /** Release page of {@code version} on GitHub. */
    static String releaseUrl(String version) {
        return RELEASE_URL + version;
    }

    /** Remembers {@code version} as skipped: the automatic check no longer offers it. */
    static void skip(Context context, String version) {
        ZaxorPrefs.of(context).edit().putString(ZaxorPrefs.UPDATE_SKIPPED_VERSION, version).apply();
    }

    static boolean isUsable(Activity activity) {
        return !activity.isFinishing() && !activity.isDestroyed();
    }

    /** Runs {@code work} on a new daemon thread; {@code onCrash} (main thread, may be null) runs if it throws. */
    private static void startThread(Runnable work, Runnable onCrash) {
        Thread thread = new Thread(() -> {
            try {
                work.run();
            } catch (Throwable failure) {
                ZaxorLog.e(Patch.CORE, TAG, "update check crashed", failure);
                if (onCrash != null) postMain(onCrash);
            }
        }, "zaxor-update-check");
        thread.setDaemon(true);
        thread.start();
    }

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static void postMain(Runnable action) {
        postMainDelayed(action, 0);
    }

    private static void postMainDelayed(Runnable action, long delay) {
        MAIN.postDelayed(() -> runSafely(action), delay);
    }

    private static void runSafely(Runnable action) {
        try {
            action.run();
        } catch (Throwable failure) {
            ZaxorLog.e(Patch.CORE, TAG, "update UI step failed", failure);
        }
    }

    static void toast(Context context, String message) {
        try {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
        } catch (RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.CORE, TAG, "toast failed", failure);
        }
    }

    private static boolean isMainProcess(Context context) {
        String process = null;
        if (Build.VERSION.SDK_INT >= 28) {
            process = Application.getProcessName();
        } else {
            try (FileInputStream in = new FileInputStream("/proc/self/cmdline")) {
                byte[] buffer = new byte[256];
                int length = in.read(buffer);
                int end = 0;
                while (end < length && buffer[end] != 0) end++;
                if (end > 0) process = new String(buffer, 0, end, StandardCharsets.UTF_8);
            } catch (IOException | RuntimeException failure) {
                ZaxorLog.swallowedOnce(Patch.CORE, TAG, "process name unavailable", failure);
            }
        }
        return process == null || process.equals(context.getPackageName());
    }
}
