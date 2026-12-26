package app.aqua.extension.facebook.update;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicBoolean;

import app.aqua.extension.facebook.settings.FacebookPrefs;
import app.aqua.extension.facebook.shared.FacebookEnv;
import app.aqua.extension.facebook.shared.FacebookUi;

/**
 * Checks Aqua's per-app updates manifest on GitHub and notifies the user inside Facebook only
 * when a newer Aqua Patches release includes changes for Facebook.
 */
@SuppressWarnings("unused")
public final class FacebookPatchUpdateChecker {
    private static final String TAG = "AquaFbUpdate";
    private static final String APP_KEY = "facebook";
    private static final String UPDATES_URL =
        "https://raw.githubusercontent.com/anhtuan1402/aqua-patches/main/app-updates.json";
    private static final String RELEASES_BASE_URL =
        "https://github.com/anhtuan1402/aqua-patches/releases";
    private static final long CHECK_INTERVAL_MS = 6L * 60L * 60L * 1000L;
    private static final int TIMEOUT_MS = 8000;

    private static final AtomicBoolean CHECKING = new AtomicBoolean(false);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static volatile boolean shownThisSession;

    private FacebookPatchUpdateChecker() { }

    // Replaced at patch time with the exact Aqua Patches bundle version.
    public static String currentVersion() {
        return "";
    }

    public static void checkOnActivityResume(Activity activity) {
        if (activity == null || shownThisSession) return;
        try {
            if (!FacebookPrefs.bool(
                activity,
                FacebookPrefs.CHECK_PATCH_UPDATES,
                FacebookPrefs.DEFAULT_CHECK_PATCH_UPDATES
            )) {
                return;
            }
            String local = normalizeVersion(currentVersion());
            if (local.isEmpty()) return;

            SharedPreferences prefs = FacebookPrefs.of(activity);
            if (prefs == null) return;
            long lastCheck = prefs.getLong(FacebookPrefs.LAST_UPDATE_CHECK_TS, 0L);
            if (System.currentTimeMillis() - lastCheck < CHECK_INTERVAL_MS) return;

            startCheck(activity, false);
        } catch (Throwable failure) {
            Log.d(TAG, "Auto update check skipped", failure);
        }
    }

    public static void checkNow(Context context) {
        if (context == null) return;
        Activity activity = FacebookEnv.activityOf(context);
        if (activity == null) activity = FacebookEnv.currentActivity();
        if (activity == null) return;
        boolean vi = FacebookEnv.isVietnamese(activity);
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
                        showToast(activityRef.get(), "Không thể kiểm tra cập nhật", "Unable to check for updates");
                    }
                    return;
                }
                SharedPreferences prefs = FacebookPrefs.of(appContext);
                if (prefs != null) {
                    prefs.edit().putLong(FacebookPrefs.LAST_UPDATE_CHECK_TS, System.currentTimeMillis()).apply();
                }

                String local = normalizeVersion(currentVersion());
                String remote = normalizeVersion(info.version);
                boolean hasUpdate = !local.isEmpty() && compareVersions(remote, local) > 0;
                if (!hasUpdate) {
                    if (manual) {
                        String ver = local.isEmpty() ? remote : local;
                        showToast(
                            activityRef.get(),
                            "Bạn đang dùng bản Aqua mới nhất (v" + ver + ")",
                            "You are on the latest Aqua version (v" + ver + ")"
                        );
                    }
                    return;
                }

                String ignored = prefs != null ? prefs.getString(FacebookPrefs.IGNORED_UPDATE_VERSION, "") : "";
                if (!manual && remote.equals(ignored)) return;

                MAIN.post(() -> {
                    Activity host = activityRef.get();
                    if (host == null || host.isFinishing() || host.isDestroyed()) return;
                    shownThisSession = true;
                    showUpdateDialog(host, local, remote, info.description, info.releaseUrl);
                });
            } catch (Throwable failure) {
                Log.w(TAG, "Update check failed", failure);
                if (manual) {
                    showToast(
                        activityRef.get(),
                        "Không thể kết nối máy chủ cập nhật",
                        "Unable to reach update server"
                    );
                }
            } finally {
                CHECKING.set(false);
            }
        }, "aqua-fb-update");
        worker.setDaemon(true);
        worker.start();
    }

    private static void showToast(Activity activity, String viText, String enText) {
        MAIN.post(() -> {
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
            boolean vi = FacebookEnv.isVietnamese(activity);
            Toast.makeText(activity, vi ? viText : enText, Toast.LENGTH_SHORT).show();
        });
    }

    private static void showUpdateDialog(
        Activity activity,
        String local,
        String remote,
        String notes,
        String releaseUrl
    ) {
        boolean dark = FacebookEnv.isDarkMode(activity);
        boolean vi = FacebookEnv.isVietnamese(activity);

        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);

        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(
            FacebookUi.dp(activity, 20),
            FacebookUi.dp(activity, 20),
            FacebookUi.dp(activity, 20),
            FacebookUi.dp(activity, 16)
        );
        card.setBackground(FacebookUi.roundedRect(dark ? 0xFF242526 : 0xFFFFFFFF, FacebookUi.dpF(activity, 20f)));

        card.addView(FacebookUi.label(
            activity,
            vi ? "Đã có Aqua v" + remote : "Aqua v" + remote + " Available",
            17.5f,
            dark ? 0xFFE4E6EB : 0xFF050505,
            true
        ));

        TextView sub = FacebookUi.label(
            activity,
            vi ? ("Phiên bản hiện tại: v" + local + " → v" + remote)
                : ("Current version: v" + local + " → v" + remote),
            13f,
            FacebookUi.accent(dark),
            true
        );
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        subLp.topMargin = FacebookUi.dp(activity, 4);
        subLp.bottomMargin = FacebookUi.dp(activity, 12);
        card.addView(sub, subLp);

        if (notes != null && !notes.isEmpty()) {
            ScrollView scroll = new ScrollView(activity);
            TextView notesView = FacebookUi.label(
                activity,
                notes.length() > 800 ? notes.substring(0, 800) + "..." : notes,
                13f,
                dark ? 0xFFB0B3B8 : 0xFF65676B,
                false
            );
            notesView.setPadding(
                FacebookUi.dp(activity, 12),
                FacebookUi.dp(activity, 10),
                FacebookUi.dp(activity, 12),
                FacebookUi.dp(activity, 10)
            );
            notesView.setBackground(FacebookUi.roundedRect(dark ? 0xFF303134 : 0xFFF0F2F5, FacebookUi.dpF(activity, 12f)));
            scroll.addView(notesView);
            LinearLayout.LayoutParams scLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            );
            scLp.bottomMargin = FacebookUi.dp(activity, 14);
            card.addView(scroll, scLp);
        }

        LinearLayout buttons = new LinearLayout(activity);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setGravity(Gravity.END);

        TextView skipBtn = FacebookUi.label(activity, vi ? "Bỏ qua bản này" : "Skip", 13.5f, dark ? 0xFFB0B3B8 : 0xFF65676B, true);
        skipBtn.setPadding(FacebookUi.dp(activity, 12), FacebookUi.dp(activity, 10), FacebookUi.dp(activity, 12), FacebookUi.dp(activity, 10));
        skipBtn.setOnClickListener(v -> {
            SharedPreferences prefs = FacebookPrefs.of(activity);
            if (prefs != null) {
                prefs.edit().putString(FacebookPrefs.IGNORED_UPDATE_VERSION, remote).apply();
            }
            dialog.dismiss();
        });
        buttons.addView(skipBtn);

        TextView openBtn = FacebookUi.label(activity, vi ? "Tải cập nhật" : "Download", 14f, Color.WHITE, true);
        openBtn.setPadding(FacebookUi.dp(activity, 16), FacebookUi.dp(activity, 10), FacebookUi.dp(activity, 16), FacebookUi.dp(activity, 10));
        openBtn.setBackground(FacebookUi.roundedRect(FacebookUi.accent(dark), FacebookUi.dpF(activity, 10f)));
        openBtn.setOnClickListener(v -> {
            dialog.dismiss();
            try {
                Intent view = new Intent(Intent.ACTION_VIEW, Uri.parse(releaseUrl));
                view.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                activity.startActivity(view);
            } catch (Throwable ignored) {
                // Non-fatal.
            }
        });
        LinearLayout.LayoutParams openLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        openLp.leftMargin = FacebookUi.dp(activity, 8);
        buttons.addView(openBtn, openLp);

        card.addView(buttons);
        dialog.setContentView(card);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int width = Math.min(
                (int) (activity.getResources().getDisplayMetrics().widthPixels * 0.88f),
                FacebookUi.dp(activity, 360)
            );
            window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
    }

    private static ReleaseInfo fetchLatestRelease() {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(UPDATES_URL);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(TIMEOUT_MS);
            conn.setReadTimeout(TIMEOUT_MS);
            conn.setRequestProperty("Accept", "application/json");
            conn.setRequestProperty("User-Agent", "Aqua-Facebook");

            if (conn.getResponseCode() != HttpURLConnection.HTTP_OK) return null;

            StringBuilder body = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8)
            )) {
                String line;
                while ((line = reader.readLine()) != null) {
                    body.append(line).append('\n');
                }
            }
            JSONObject json = new JSONObject(body.toString());
            JSONObject apps = json.optJSONObject("apps");
            JSONObject app = apps != null ? apps.optJSONObject(APP_KEY) : null;
            if (app == null) return null;
            String version = app.optString("version", "").trim();
            if (version.isEmpty()) return null;
            String description = app.optString("notes", "").trim();
            String releaseUrl = RELEASES_BASE_URL + "/tag/v" + normalizeVersion(version);
            return new ReleaseInfo(version, description, releaseUrl);
        } catch (Throwable failure) {
            Log.d(TAG, "app-updates.json fetch failed", failure);
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static String normalizeVersion(String raw) {
        if (raw == null) return "";
        String trimmed = raw.trim();
        if (trimmed.startsWith("v") || trimmed.startsWith("V")) {
            trimmed = trimmed.substring(1);
        }
        int dash = trimmed.indexOf('-');
        if (dash > 0) trimmed = trimmed.substring(0, dash);
        return trimmed.trim();
    }

    private static int compareVersions(String a, String b) {
        String[] pa = a.split("\\.");
        String[] pb = b.split("\\.");
        int len = Math.max(pa.length, pb.length);
        for (int i = 0; i < len; i++) {
            int va = i < pa.length ? parseIntSafe(pa[i]) : 0;
            int vb = i < pb.length ? parseIntSafe(pb[i]) : 0;
            if (va != vb) return Integer.compare(va, vb);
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

    private static final class ReleaseInfo {
        final String version;
        final String description;
        final String releaseUrl;

        ReleaseInfo(String version, String description, String releaseUrl) {
            this.version = version;
            this.description = description;
            this.releaseUrl = releaseUrl;
        }
    }
}
