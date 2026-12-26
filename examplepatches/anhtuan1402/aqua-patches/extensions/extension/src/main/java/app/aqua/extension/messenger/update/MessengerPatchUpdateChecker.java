package app.aqua.extension.messenger.update;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicBoolean;

import app.aqua.extension.messenger.settings.MessengerPrefs;
import app.aqua.extension.messenger.shared.MessengerEnv;

/**
 * Checks Aqua's per-app updates manifest on GitHub and notifies the user in Messenger only when
 * a newer Aqua patch version includes changes for Messenger.
 */
@SuppressWarnings("unused")
public final class MessengerPatchUpdateChecker {
    private static final String TAG = "AquaMsgUpdate";
    private static final String APP_KEY = "messenger";
    private static final String UPDATES_URL =
        "https://raw.githubusercontent.com/anhtuan1402/aqua-patches/main/app-updates.json";
    private static final String RELEASES_URL =
        "https://github.com/anhtuan1402/aqua-patches/releases";
    private static final long CHECK_INTERVAL_MS = 6L * 60L * 60L * 1000L;
    private static final int TIMEOUT_MS = 8000;

    private static final AtomicBoolean CHECKING = new AtomicBoolean(false);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static volatile boolean shownThisSession;

    private MessengerPatchUpdateChecker() { }

    // Replaced at patch time with the exact Aqua patches bundle version.
    public static String currentVersion() {
        return "";
    }

    public static void checkOnMainActivityCreate(Activity activity) {
        if (activity == null || shownThisSession) return;
        MessengerEnv.init(activity);
        try {
            if (!MessengerPrefs.bool(
                activity,
                MessengerPrefs.CHECK_PATCH_UPDATES,
                MessengerPrefs.DEFAULT_CHECK_PATCH_UPDATES
            )) {
                return;
            }
            String local = normalizeVersion(currentVersion());
            if (local.isEmpty()) return;

            SharedPreferences prefs = MessengerPrefs.of(activity);
            long lastCheck = prefs.getLong(MessengerPrefs.LAST_UPDATE_CHECK_TS, 0L);
            if (System.currentTimeMillis() - lastCheck < CHECK_INTERVAL_MS) return;

            startCheck(activity, false);
        } catch (Throwable failure) {
            Log.w(TAG, "Auto update check skipped", failure);
        }
    }

    public static void checkNow(Context context) {
        Activity activity = MessengerEnv.activityOf(context);
        if (activity == null) activity = MessengerEnv.currentActivity();
        if (activity == null) return;
        boolean vi = MessengerEnv.isVietnamese(activity);
        if (!CHECKING.get()) {
            Toast.makeText(
                activity,
                vi ? "Đang kiểm tra bản cập nhật Aqua..." : "Checking for Aqua updates...",
                Toast.LENGTH_SHORT
            ).show();
        }
        startCheck(activity, true);
    }

    private static void startCheck(Activity activity, boolean manual) {
        if (!CHECKING.compareAndSet(false, true)) return;
        WeakReference<Activity> activityRef = new WeakReference<>(activity);
        Context appContext = activity.getApplicationContext();

        Thread worker = new Thread(() -> {
            try {
                ReleaseInfo info = fetchLatestRelease();
                if (info == null || info.version.isEmpty()) {
                    if (manual) {
                        MAIN.post(() -> toast(
                            activityRef.get(),
                            "Không thể kiểm tra cập nhật",
                            "Unable to check for updates"
                        ));
                    }
                    return;
                }

                SharedPreferences prefs = MessengerPrefs.of(appContext);
                prefs.edit().putLong(MessengerPrefs.LAST_UPDATE_CHECK_TS, System.currentTimeMillis()).apply();

                String local = normalizeVersion(currentVersion());
                if (compareVersions(info.version, local) <= 0) {
                    if (manual) {
                        MAIN.post(() -> toast(
                            activityRef.get(),
                            "Bạn đang dùng phiên bản mới nhất (v" + local + ")",
                            "You are on the latest version (v" + local + ")"
                        ));
                    }
                    return;
                }

                if (!manual) {
                    String ignored = prefs.getString(MessengerPrefs.IGNORED_UPDATE_VERSION, "");
                    if (info.version.equals(ignored)) return;
                }

                MAIN.post(() -> showUpdateDialog(activityRef.get(), local, info));
            } catch (Throwable failure) {
                Log.w(TAG, "Update check failed", failure);
                if (manual) {
                    MAIN.post(() -> toast(
                        activityRef.get(),
                        "Lỗi kiểm tra cập nhật",
                        "Failed to check for updates"
                    ));
                }
            } finally {
                CHECKING.set(false);
            }
        }, "aqua-msg-update");
        worker.setDaemon(true);
        worker.start();
    }

    private static void showUpdateDialog(Activity activity, String localVersion, ReleaseInfo info) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        shownThisSession = true;
        boolean vi = MessengerEnv.isVietnamese(activity);

        String title = vi
            ? "Đã có Aqua v" + info.version
            : "Aqua v" + info.version + " Available";
        StringBuilder msg = new StringBuilder();
        msg.append(vi
            ? "Phiên bản hiện tại: v" + localVersion + "\nPhiên bản mới: v" + info.version
            : "Current version: v" + localVersion + "\nLatest version: v" + info.version);
        if (info.notes != null && !info.notes.isEmpty()) {
            msg.append("\n\n").append(info.notes);
        }

        new AlertDialog.Builder(activity)
            .setTitle(title)
            .setMessage(msg.toString())
            .setPositiveButton(vi ? "Mở GitHub" : "Open GitHub", (d, w) -> openUrl(activity, info.releaseUrl))
            .setNeutralButton(vi ? "Bỏ qua bản này" : "Skip version", (d, w) ->
                MessengerPrefs.of(activity).edit()
                    .putString(MessengerPrefs.IGNORED_UPDATE_VERSION, info.version)
                    .apply()
            )
            .setNegativeButton(vi ? "Để sau" : "Later", null)
            .show();
    }

    private static void openUrl(Context context, String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Throwable ignored) {
            // No browser available.
        }
    }

    private static void toast(Activity activity, String viText, String enText) {
        if (activity == null || activity.isFinishing()) return;
        Toast.makeText(activity, MessengerEnv.isVietnamese(activity) ? viText : enText, Toast.LENGTH_SHORT).show();
    }

    private static ReleaseInfo fetchLatestRelease() throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(UPDATES_URL).openConnection();
        conn.setConnectTimeout(TIMEOUT_MS);
        conn.setReadTimeout(TIMEOUT_MS);
        conn.setRequestProperty("User-Agent", "Aqua-Messenger");
        try {
            if (conn.getResponseCode() != 200) return null;
            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8)
            )) {
                String line;
                while ((line = reader.readLine()) != null) sb.append(line).append('\n');
            }
            JSONObject json = new JSONObject(sb.toString());
            JSONObject apps = json.optJSONObject("apps");
            JSONObject app = apps != null ? apps.optJSONObject(APP_KEY) : null;
            if (app == null) return null;
            String version = normalizeVersion(app.optString("version", ""));
            if (version.isEmpty()) return null;
            String notes = app.optString("notes", "").trim();
            String url = RELEASES_URL + "/tag/v" + version;
            return new ReleaseInfo(version, notes, url);
        } finally {
            conn.disconnect();
        }
    }

    private static String normalizeVersion(String raw) {
        if (raw == null) return "";
        String s = raw.trim();
        if (s.startsWith("v") || s.startsWith("V")) s = s.substring(1);
        return s;
    }

    private static int compareVersions(String a, String b) {
        String[] pa = a.split("[^0-9]+");
        String[] pb = b.split("[^0-9]+");
        int max = Math.max(pa.length, pb.length);
        for (int i = 0; i < max; i++) {
            int va = (i < pa.length && !pa[i].isEmpty()) ? parseSafe(pa[i]) : 0;
            int vb = (i < pb.length && !pb[i].isEmpty()) ? parseSafe(pb[i]) : 0;
            if (va != vb) return Integer.compare(va, vb);
        }
        return 0;
    }

    private static int parseSafe(String s) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static final class ReleaseInfo {
        final String version;
        final String notes;
        final String releaseUrl;

        ReleaseInfo(String version, String notes, String releaseUrl) {
            this.version = version;
            this.notes = notes;
            this.releaseUrl = releaseUrl;
        }
    }
}
