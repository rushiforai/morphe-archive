package app.aqua.extension.zalo.update;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.TypedValue;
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

import app.aqua.extension.zalo.settings.AquaPrefs;
import app.aqua.extension.zalo.shared.Browser;
import app.aqua.extension.zalo.shared.ZaloEnv;
import app.aqua.extension.zalo.ui.ZaloUi;

/**
 * Checks the per-app Aqua updates manifest hosted on GitHub and notifies the user only when
 * a newer release includes changes for Zalo.
 */
@SuppressWarnings("unused")
public final class PatchUpdateChecker {
    private static final String TAG = "AquaUpdate";
    private static final String APP_KEY = "zalo";
    private static final String UPDATES_URL =
        "https://raw.githubusercontent.com/anhtuan1402/aqua-patches/main/app-updates.json";
    private static final String RELEASES_BASE_URL =
        "https://github.com/anhtuan1402/aqua-patches/releases";
    private static final long CHECK_INTERVAL_MS = 6L * 60L * 60L * 1000L; // 6 hours
    private static final int TIMEOUT_MS = 8000;

    private static final AtomicBoolean CHECKING = new AtomicBoolean(false);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static volatile boolean shownThisSession;

    private PatchUpdateChecker() { }

    // Populated at patch time with the exact Aqua patches bundle version.
    public static String currentVersion() {
        return "";
    }

    /** Called from ZaloLauncherActivity.onStart(); runs throttled background check. */
    public static void checkOnActivityStart(Activity activity) {
        if (activity == null || shownThisSession) return;
        try {
            if (!AquaPrefs.bool(
                activity,
                AquaPrefs.CHECK_PATCH_UPDATES,
                AquaPrefs.DEFAULT_CHECK_PATCH_UPDATES
            )) {
                return;
            }
            String local = normalizeVersion(currentVersion());
            if (local.isEmpty()) return;

            SharedPreferences prefs = AquaPrefs.of(activity);
            long lastCheck = prefs.getLong(AquaPrefs.LAST_UPDATE_CHECK_TS, 0L);
            if (System.currentTimeMillis() - lastCheck < CHECK_INTERVAL_MS) return;

            startCheck(activity, false);
        } catch (Throwable failure) {
            Log.w(TAG, "Auto update check skipped", failure);
        }
    }

    /** Called when the user taps "Check for updates" in Aqua Settings. */
    public static void checkNow(Context context) {
        if (context == null) return;
        Activity activity = ZaloEnv.activityOf(context);
        if (activity == null) return;
        boolean vietnamese = ZaloEnv.isVietnamese(activity);
        if (!CHECKING.get()) {
            Toast.makeText(
                activity,
                vietnamese ? "Đang kiểm tra bản cập nhật..." : "Checking for patch updates...",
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
                        MAIN.post(() -> showToast(
                            activityRef.get(),
                            "Không thể kiểm tra cập nhật",
                            "Unable to check for updates"
                        ));
                    }
                    return;
                }

                SharedPreferences prefs = AquaPrefs.of(appContext);
                prefs.edit().putLong(AquaPrefs.LAST_UPDATE_CHECK_TS, System.currentTimeMillis()).apply();

                String local = normalizeVersion(currentVersion());
                String remote = normalizeVersion(info.version);
                boolean hasUpdate = !local.isEmpty() && compareVersions(remote, local) > 0;

                if (!hasUpdate) {
                    if (manual) {
                        String versionLabel = local.isEmpty() ? remote : local;
                        MAIN.post(() -> showToast(
                            activityRef.get(),
                            "Bạn đang dùng bản patch mới nhất (v" + versionLabel + ")",
                            "You are on the latest patch version (v" + versionLabel + ")"
                        ));
                    }
                    return;
                }

                String ignored = prefs.getString(AquaPrefs.IGNORED_UPDATE_VERSION, "");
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
                    MAIN.post(() -> showToast(
                        activityRef.get(),
                        "Không thể kết nối để kiểm tra cập nhật",
                        "Unable to reach update server"
                    ));
                }
            } finally {
                CHECKING.set(false);
            }
        }, "AquaUpdateCheck");
        worker.setDaemon(true);
        worker.start();
    }

    private static void showToast(Activity activity, String viText, String enText) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean vi = ZaloEnv.isVietnamese(activity);
        Toast.makeText(activity, vi ? viText : enText, Toast.LENGTH_SHORT).show();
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
            conn.setRequestProperty("User-Agent", "Aqua-Updater");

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
            Log.w(TAG, "Fetching app-updates.json failed", failure);
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static void showUpdateDialog(
        Activity activity,
        String currentVer,
        String latestVer,
        String rawNotes,
        String releaseUrl
    ) {
        try {
            boolean darkMode = ZaloUi.isDarkMode(activity);
            boolean vietnamese = ZaloEnv.isVietnamese(activity);

            Dialog dialog = new Dialog(activity);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCanceledOnTouchOutside(true);

            int bgColor = darkMode ? 0xFF1F2124 : 0xFFFFFFFF;
            int primaryText = darkMode ? 0xFFF2F4F7 : 0xFF1A1D21;
            int secondaryText = darkMode ? 0xFFB0B5BC : 0xFF5E6670;
            int badgeBg = darkMode ? 0xFF1D3354 : 0xFFEBF3FF;
            int badgeText = darkMode ? 0xFF7CB4FF : 0xFF0068FF;
            int notesBg = darkMode ? 0xFF282B30 : 0xFFF5F7FA;
            int neutralBtnBg = darkMode ? 0xFF2D3136 : 0xFFF1F3F6;
            int accentBlue = darkMode ? 0xFF3D8BFF : 0xFF0068FF;

            LinearLayout card = new LinearLayout(activity);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(
                ZaloUi.dp(activity, 22),
                ZaloUi.dp(activity, 22),
                ZaloUi.dp(activity, 22),
                ZaloUi.dp(activity, 16)
            );
            GradientDrawable cardBg = new GradientDrawable();
            cardBg.setColor(bgColor);
            cardBg.setCornerRadius(ZaloUi.dp(activity, 20));
            card.setBackground(cardBg);

            TextView titleView = ZaloUi.label(
                activity,
                vietnamese ? "Có bản cập nhật Aqua mới" : "New Aqua patch available",
                darkMode
            );
            titleView.setTextColor(primaryText);
            titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
            titleView.setTypeface(titleView.getTypeface(), Typeface.BOLD);
            card.addView(titleView);

            TextView versionBadge = new TextView(activity);
            versionBadge.setText("v" + currentVer + "  →  v" + latestVer);
            versionBadge.setTextColor(badgeText);
            versionBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            versionBadge.setTypeface(null, Typeface.BOLD);
            versionBadge.setPadding(
                ZaloUi.dp(activity, 10),
                ZaloUi.dp(activity, 5),
                ZaloUi.dp(activity, 10),
                ZaloUi.dp(activity, 5)
            );
            GradientDrawable badgeDrawable = new GradientDrawable();
            badgeDrawable.setColor(badgeBg);
            badgeDrawable.setCornerRadius(ZaloUi.dp(activity, 10));
            versionBadge.setBackground(badgeDrawable);
            LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            badgeLp.topMargin = ZaloUi.dp(activity, 10);
            card.addView(versionBadge, badgeLp);

            String cleanedNotes = formatChangelog(rawNotes);
            if (!cleanedNotes.isEmpty()) {
                ScrollView notesScroll = new ScrollView(activity);
                GradientDrawable notesDrawable = new GradientDrawable();
                notesDrawable.setColor(notesBg);
                notesDrawable.setCornerRadius(ZaloUi.dp(activity, 12));
                notesScroll.setBackground(notesDrawable);

                TextView notesView = ZaloUi.label(activity, cleanedNotes, darkMode);
                notesView.setTextColor(secondaryText);
                notesView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                notesView.setLineSpacing(0f, 1.25f);
                notesView.setPadding(
                    ZaloUi.dp(activity, 12),
                    ZaloUi.dp(activity, 10),
                    ZaloUi.dp(activity, 12),
                    ZaloUi.dp(activity, 10)
                );
                notesScroll.addView(notesView);

                int notesHeight = cleanedNotes.length() > 180
                    ? ZaloUi.dp(activity, 160)
                    : ViewGroup.LayoutParams.WRAP_CONTENT;
                LinearLayout.LayoutParams notesLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    notesHeight
                );
                notesLp.topMargin = ZaloUi.dp(activity, 14);
                card.addView(notesScroll, notesLp);
            } else {
                TextView fallbackMsg = ZaloUi.label(
                    activity,
                    vietnamese
                        ? "Đã có phiên bản patch Aqua mới trên GitHub. Hãy mở trang phát hành để tải và patch lại."
                        : "A newer Aqua patch bundle is available on GitHub. Open the release page to update.",
                    darkMode
                );
                fallbackMsg.setTextColor(secondaryText);
                fallbackMsg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                LinearLayout.LayoutParams msgLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                msgLp.topMargin = ZaloUi.dp(activity, 12);
                card.addView(fallbackMsg, msgLp);
            }

            LinearLayout buttons = new LinearLayout(activity);
            buttons.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams btnRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            btnRowLp.topMargin = ZaloUi.dp(activity, 18);

            TextView laterBtn = buildButton(
                activity,
                vietnamese ? "Để sau" : "Later",
                neutralBtnBg,
                primaryText
            );
            laterBtn.setOnClickListener(v -> dialog.dismiss());
            LinearLayout.LayoutParams laterLp = new LinearLayout.LayoutParams(
                0, ZaloUi.dp(activity, 44), 1f);
            laterLp.rightMargin = ZaloUi.dp(activity, 10);
            buttons.addView(laterBtn, laterLp);

            TextView openBtn = buildButton(
                activity,
                vietnamese ? "Xem bản mới" : "View release",
                accentBlue,
                Color.WHITE
            );
            openBtn.setOnClickListener(v -> {
                dialog.dismiss();
                Browser.open(activity, releaseUrl);
            });
            LinearLayout.LayoutParams openLp = new LinearLayout.LayoutParams(
                0, ZaloUi.dp(activity, 44), 1.3f);
            buttons.addView(openBtn, openLp);

            card.addView(buttons, btnRowLp);

            TextView skipBtn = new TextView(activity);
            skipBtn.setText(vietnamese ? "Bỏ qua phiên bản này" : "Skip this version");
            skipBtn.setTextColor(secondaryText);
            skipBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            skipBtn.setGravity(Gravity.CENTER);
            skipBtn.setPadding(0, ZaloUi.dp(activity, 12), 0, ZaloUi.dp(activity, 4));
            skipBtn.setOnClickListener(v -> {
                AquaPrefs.of(activity)
                    .edit()
                    .putString(AquaPrefs.IGNORED_UPDATE_VERSION, latestVer)
                    .apply();
                dialog.dismiss();
            });
            card.addView(skipBtn, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            dialog.setContentView(card);
            Window window = dialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                int width = (int) (activity.getResources().getDisplayMetrics().widthPixels * 0.88f);
                window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
            }
            dialog.show();
        } catch (Throwable failure) {
            Log.e(TAG, "Failed to display patch update dialog", failure);
        }
    }

    private static TextView buildButton(Context context, String text, int fillColor, int textColor) {
        TextView btn = new TextView(context);
        btn.setText(text);
        btn.setTextColor(textColor);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        btn.setTypeface(null, Typeface.BOLD);
        btn.setGravity(Gravity.CENTER);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(fillColor);
        bg.setCornerRadius(ZaloUi.dp(context, 12));
        btn.setBackground(bg);
        return btn;
    }

    private static String formatChangelog(String markdown) {
        if (markdown == null || markdown.isEmpty()) return "";
        StringBuilder out = new StringBuilder();
        String[] lines = markdown.split("\\r?\\n");
        for (String raw : lines) {
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("## ")) continue;
            if (line.startsWith("### ")) {
                if (out.length() > 0) out.append('\n');
                out.append(line.substring(4).trim()).append('\n');
                continue;
            }
            if (line.startsWith("* ") || line.startsWith("- ")) {
                String item = line.substring(2).trim();
                // Strip trailing commit link like "([abc1234](https://...))"
                item = item.replaceAll("\\s*\\(\\[[0-9a-fA-F]+]\\([^)]+\\)\\)", "");
                item = item.replace("**", "");
                out.append("• ").append(item).append('\n');
            }
        }
        String result = out.toString().trim();
        if (result.length() > 600) {
            result = result.substring(0, 597).trim() + "...";
        }
        return result;
    }

    private static String normalizeVersion(String raw) {
        if (raw == null) return "";
        String trimmed = raw.trim();
        if (trimmed.startsWith("v") || trimmed.startsWith("V")) {
            trimmed = trimmed.substring(1);
        }
        return trimmed;
    }

    /** Compares semantic versions (e.g. 1.3.0 > 1.2.0, 1.3.0 > 1.3.0-dev.1). */
    static int compareVersions(String a, String b) {
        String[] aMainPre = a.split("-", 2);
        String[] bMainPre = b.split("-", 2);
        String[] aParts = aMainPre[0].split("\\.");
        String[] bParts = bMainPre[0].split("\\.");
        int len = Math.max(aParts.length, bParts.length);
        for (int i = 0; i < len; i++) {
            int ai = i < aParts.length ? parseIntSafe(aParts[i]) : 0;
            int bi = i < bParts.length ? parseIntSafe(bParts[i]) : 0;
            if (ai != bi) return Integer.compare(ai, bi);
        }
        boolean aPre = aMainPre.length > 1;
        boolean bPre = bMainPre.length > 1;
        if (!aPre && bPre) return 1;
        if (aPre && !bPre) return -1;
        if (aPre) return aMainPre[1].compareTo(bMainPre[1]);
        return 0;
    }

    private static int parseIntSafe(String part) {
        try {
            return Integer.parseInt(part.replaceAll("[^0-9]", ""));
        } catch (NumberFormatException ignored) {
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
