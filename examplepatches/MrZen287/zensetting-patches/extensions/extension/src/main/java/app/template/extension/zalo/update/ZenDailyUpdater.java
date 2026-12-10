package app.template.extension.zalo.update;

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
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.buglog.ZenLog;
import app.template.extension.zalo.settings.RestartPrompt;
import app.template.extension.zalo.settings.ZenPrefs;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.ZaloUi;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Calendar;
import java.util.Locale;

/**
 * First-open-of-day update checker & dual-track popup:
 * - Track 1 (Hotfix): lightweight DEX OTA (~500 KB), no APK reinstall or Morphe needed.
 * - Track 2 (Big Update): full APK update via ZenUpdatePanel / ZenApkUpdate.
 */
public final class ZenDailyUpdater {
    private static final String TAG = "ZenDailyUpdater";
    private static final String PREF_LAST_CHECK_DAY = "zen_daily_update_check_day";
    private static final String MANIFEST_URL =
        "https://raw.githubusercontent.com/" + ZenReleaseCheck.REPO + "/main/update-manifest.json";
    private static final String ALLOWED_DOWNLOAD_PREFIX =
        "https://github.com/" + ZenReleaseCheck.REPO + "/releases/download/";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static volatile boolean checkedThisProcess;

    private ZenDailyUpdater() {}

    public static final class HotfixInfo {
        public final String version;
        public final String minBaseVersion;
        public final String maxBaseVersion;
        public final String dexUrl;
        public final String sha256;
        public final long size;
        public final String notes;

        HotfixInfo(String version, String minBaseVersion, String maxBaseVersion,
                String dexUrl, String sha256, long size, String notes) {
            this.version = version;
            this.minBaseVersion = minBaseVersion;
            this.maxBaseVersion = maxBaseVersion;
            this.dexUrl = dexUrl;
            this.sha256 = sha256;
            this.size = Math.max(0L, size);
            this.notes = notes == null ? "" : notes;
        }
    }

    /** Called once MainTabView attaches. Confirms hotfix boot stability & runs 1x/day check. */
    public static void onMainScreenAttached(View hostView) {
        if (hostView == null) return;
        Context context = hostView.getContext();
        if (context == null) return;

        // Mark active hotfix as stable 3s after reaching MainTabView
        hostView.postDelayed(() -> ZenHotfixLoader.markBootStable(context.getApplicationContext()), 3000L);

        if (checkedThisProcess) return;
        SharedPreferences prefs = ZenPrefs.of(context);
        String today = todayKey();
        if (today.equals(prefs.getString(PREF_LAST_CHECK_DAY, ""))) return;

        checkedThisProcess = true;
        prefs.edit().putString(PREF_LAST_CHECK_DAY, today).apply();

        // Delay 1.8s so Zalo's cold-start UI settles smoothly before checking/showing popup
        hostView.postDelayed(() -> runDualTrackCheck(hostView), 1800L);
    }

    private static void runDualTrackCheck(View hostView) {
        Context app = hostView.getContext().getApplicationContext();
        new Thread(() -> {
            try {
                String baseVerStr = ZenLog.bundleVersion();
                Version baseVer = Version.parse(baseVerStr);
                Version effectiveVer = Version.parse(ZenHotfixLoader.effectiveVersion());
                if (baseVer == null || effectiveVer == null) return;

                JSONObject manifest = fetchManifest();
                HotfixInfo eligibleHotfix = null;
                boolean manifestHasBigUpdate = false;

                if (manifest != null) {
                    JSONObject big = manifest.optJSONObject("big_update");
                    if (big != null) {
                        Version bigVer = Version.parse(big.optString("version", ""));
                        if (bigVer != null && bigVer.compareTo(baseVer) > 0) {
                            manifestHasBigUpdate = true;
                        }
                    }
                    if (!manifestHasBigUpdate) {
                        eligibleHotfix = parseEligibleHotfix(manifest.optJSONObject("hotfix"), baseVer, effectiveVer);
                    }
                }

                if (eligibleHotfix != null) {
                    final HotfixInfo hotfix = eligibleHotfix;
                    MAIN.post(() -> showHotfixPopup(hostView, hotfix));
                    return;
                }

                // Track 2: Big Update via ZenReleaseCheck (GitHub Releases APK)
                MAIN.post(() -> ZenReleaseCheck.check(app, false, (release, success) -> {
                    if (release == null || !hostView.isAttachedToWindow()) return;
                    Activity activity = ZaloEnv.activityOf(hostView.getContext());
                    if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
                    boolean dark = ZaloUi.isDarkMode(activity, hostView);
                    boolean vi = ZaloEnv.isVietnamese(Patch.CORE, activity);
                    ZenUpdatePanel.showUpdateDialog(activity, dark, vi, release);
                }));
            } catch (RuntimeException failure) {
                Log.w(TAG, "Daily update check failed", failure);
            }
        }, "zen-daily-update").start();
    }

    private static HotfixInfo parseEligibleHotfix(JSONObject obj, Version baseVer, Version effectiveVer) {
        if (obj == null) return null;
        String verStr = obj.optString("version", "").trim();
        Version hotfixVer = Version.parse(verStr);
        if (hotfixVer == null || hotfixVer.compareTo(effectiveVer) <= 0) return null;

        String minBase = obj.optString("min_base_version", "").trim();
        String maxBase = obj.optString("max_base_version", "").trim();
        if (!minBase.isEmpty()) {
            Version minV = Version.parse(minBase);
            if (minV == null || baseVer.compareTo(minV) < 0) return null;
        }
        if (!maxBase.isEmpty()) {
            Version maxV = Version.parse(maxBase);
            if (maxV == null || baseVer.compareTo(maxV) > 0) return null;
        }

        String dexUrl = obj.optString("dex_url", "").trim();
        String sha256 = obj.optString("sha256", "").trim();
        long size = obj.optLong("size", 0L);
        String notes = obj.optString("notes", "").trim();
        if (!dexUrl.startsWith(ALLOWED_DOWNLOAD_PREFIX) || sha256.length() != 64) return null;

        return new HotfixInfo(verStr, minBase, maxBase, dexUrl, sha256, size, notes);
    }

    private static JSONObject fetchManifest() {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(MANIFEST_URL).openConnection();
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(8000);
            conn.setRequestProperty("Accept", "application/json");
            conn.setRequestProperty("Cache-Control", "no-cache");
            if (conn.getResponseCode() != 200) return null;
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            try (InputStream in = conn.getInputStream()) {
                int read;
                while ((read = in.read(buf)) > 0) out.write(buf, 0, read);
            }
            return new JSONObject(out.toString(StandardCharsets.UTF_8.name()));
        } catch (Exception ignored) {
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    /** Displays a clean Hotfix OTA popup that downloads the DEX and restarts Zalo to apply. */
    public static void showHotfixPopup(View hostView, HotfixInfo hotfix) {
        if (hostView == null || !hostView.isAttachedToWindow() || hotfix == null) return;
        Activity activity = ZaloEnv.activityOf(hostView.getContext());
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;

        boolean dark = ZaloUi.isDarkMode(activity, hostView);
        boolean vi = ZaloEnv.isVietnamese(Patch.CORE, activity);
        float d = activity.getResources().getDisplayMetrics().density;

        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);

        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(dark ? 0xFF1A2029 : 0xFFFFFFFF);
        bg.setCornerRadius(20 * d);
        bg.setStroke(Math.max(1, Math.round(d)), dark ? 0x26FFFFFF : 0x18000000);
        card.setBackground(bg);
        int pad = Math.round(20 * d);
        card.setPadding(pad, pad, pad, pad);

        // Hotfix badge pill
        TextView badge = new TextView(activity);
        badge.setText(vi ? "VÁ NÓNG · KHÔNG CẦN CÀI LẠI APK" : "HOTFIX · NO APK REINSTALL");
        badge.setTextSize(11f);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        badge.setTextColor(dark ? 0xFF69F0AE : 0xFF0B875B);
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setColor(dark ? 0x2469F0AE : 0x1A0B875B);
        badgeBg.setCornerRadius(999 * d);
        badge.setBackground(badgeBg);
        badge.setPadding(Math.round(10 * d), Math.round(4 * d), Math.round(10 * d), Math.round(4 * d));
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        badgeLp.bottomMargin = Math.round(10 * d);
        card.addView(badge, badgeLp);

        TextView title = new TextView(activity);
        title.setText((vi ? "Bản vá nóng mới · Zen " : "New Hotfix · Zen ") + hotfix.version);
        title.setTextSize(18f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(ZaloUi.primaryText(activity, dark));
        card.addView(title);

        TextView sub = new TextView(activity);
        String sizeText = hotfix.size > 0 ? formatSize(hotfix.size) : "~500 KB";
        sub.setText(vi
            ? "Dung lượng " + sizeText + " · Tải xong tự khởi động lại Zalo để áp dụng ngay."
            : "Size " + sizeText + " · Restarts Zalo automatically once downloaded.");
        sub.setTextSize(13f);
        sub.setTextColor(ZaloUi.secondaryText(dark));
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subLp.topMargin = Math.round(4 * d);
        card.addView(sub, subLp);

        if (!hotfix.notes.isEmpty()) {
            ScrollView scroll = new ScrollView(activity);
            TextView notes = new TextView(activity);
            notes.setText(hotfix.notes);
            notes.setTextSize(13.5f);
            notes.setTextColor(ZaloUi.primaryText(activity, dark));
            notes.setLineSpacing(0f, 1.25f);
            scroll.addView(notes);
            LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            scrollLp.topMargin = Math.round(12 * d);
            scrollLp.bottomMargin = Math.round(14 * d);
            card.addView(scroll, scrollLp);
        }

        ProgressBar progress = new ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        progress.setVisibility(View.GONE);
        LinearLayout.LayoutParams progLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        progLp.topMargin = Math.round(8 * d);
        card.addView(progress, progLp);

        TextView status = new TextView(activity);
        status.setTextSize(12.5f);
        status.setTextColor(ZaloUi.secondaryText(dark));
        status.setVisibility(View.GONE);
        card.addView(status);

        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.END);
        LinearLayout.LayoutParams actLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        actLp.topMargin = Math.round(16 * d);

        TextView later = new TextView(activity);
        later.setText(vi ? "Để sau" : "Later");
        later.setTextSize(14f);
        later.setTextColor(ZaloUi.secondaryText(dark));
        later.setPadding(Math.round(14 * d), Math.round(10 * d), Math.round(14 * d), Math.round(10 * d));
        later.setOnClickListener(v -> dialog.dismiss());
        actions.addView(later);

        TextView updateBtn = new TextView(activity);
        updateBtn.setText(vi ? "Cập nhật ngay" : "Update now");
        updateBtn.setTextSize(14f);
        updateBtn.setTypeface(Typeface.DEFAULT_BOLD);
        updateBtn.setTextColor(Color.WHITE);
        GradientDrawable btnBg = new GradientDrawable();
        btnBg.setColor(0xFF0068FF);
        btnBg.setCornerRadius(12 * d);
        updateBtn.setBackground(btnBg);
        updateBtn.setPadding(Math.round(18 * d), Math.round(10 * d), Math.round(18 * d), Math.round(10 * d));
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        btnLp.setMarginStart(Math.round(8 * d));
        actions.addView(updateBtn, btnLp);
        card.addView(actions, actLp);

        updateBtn.setOnClickListener(v -> {
            updateBtn.setEnabled(false);
            later.setEnabled(false);
            dialog.setCancelable(false);
            progress.setVisibility(View.VISIBLE);
            status.setVisibility(View.VISIBLE);
            status.setText(vi ? "Đang tải bản vá nóng..." : "Downloading hotfix...");
            downloadAndApplyHotfix(activity, hotfix, vi, progress, status, () -> {
                dialog.dismiss();
                RestartPrompt.restart(activity);
            }, err -> {
                updateBtn.setEnabled(true);
                later.setEnabled(true);
                dialog.setCancelable(true);
                status.setText(err);
                Toast.makeText(activity, err, Toast.LENGTH_SHORT).show();
            });
        });

        dialog.setContentView(card);
        Window win = dialog.getWindow();
        if (win != null) {
            win.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int maxW = Math.min(Math.round(activity.getResources().getDisplayMetrics().widthPixels * 0.90f),
                Math.round(380 * d));
            win.setLayout(maxW, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
    }

    private static void downloadAndApplyHotfix(Activity activity, HotfixInfo hotfix, boolean vi,
            ProgressBar progress, TextView status, Runnable onSuccess,
            java.util.function.Consumer<String> onError) {
        Context app = activity.getApplicationContext();
        new Thread(() -> {
            File tmp = new File(app.getCacheDir(), "zen-hotfix-download.dex");
            HttpURLConnection conn = null;
            try {
                conn = (HttpURLConnection) new URL(hotfix.dexUrl).openConnection();
                conn.setConnectTimeout(12000);
                conn.setReadTimeout(15000);
                conn.setInstanceFollowRedirects(true);
                if (conn.getResponseCode() != 200) {
                    throw new java.io.IOException("HTTP " + conn.getResponseCode());
                }
                long total = conn.getContentLengthLong();
                if (total <= 0) total = hotfix.size;
                long downloaded = 0L;
                byte[] buf = new byte[16384];
                try (InputStream in = conn.getInputStream();
                     FileOutputStream out = new FileOutputStream(tmp)) {
                    int read;
                    while ((read = in.read(buf)) > 0) {
                        out.write(buf, 0, read);
                        downloaded += read;
                        if (total > 0) {
                            int pct = (int) Math.min(100L, (downloaded * 100L) / total);
                            MAIN.post(() -> {
                                progress.setProgress(pct);
                                status.setText((vi ? "Đang tải bản vá nóng... " : "Downloading hotfix... ") + pct + "%");
                            });
                        }
                    }
                    out.flush();
                }
                MAIN.post(() -> status.setText(vi ? "Đang xác minh toàn vẹn SHA-256..." : "Verifying SHA-256..."));
                boolean ok = ZenHotfixLoader.installDownloadedHotfix(app, tmp, hotfix.version, hotfix.sha256);
                tmp.delete();
                if (!ok) {
                    MAIN.post(() -> onError.accept(vi
                        ? "Bản vá không khớp SHA-256, đã hủy để bảo vệ ứng dụng."
                        : "Hotfix SHA-256 mismatch — aborted for safety."));
                    return;
                }
                MAIN.post(onSuccess);
            } catch (Exception failure) {
                tmp.delete();
                Log.w(TAG, "Hotfix download failed", failure);
                MAIN.post(() -> onError.accept(vi
                    ? "Không tải được bản vá nóng: " + failure.getMessage()
                    : "Hotfix download failed: " + failure.getMessage()));
            } finally {
                if (conn != null) conn.disconnect();
            }
        }, "zen-hotfix-dl").start();
    }

    private static String todayKey() {
        Calendar now = Calendar.getInstance();
        return now.get(Calendar.YEAR) + ":" + now.get(Calendar.DAY_OF_YEAR);
    }

    private static String formatSize(long bytes) {
        if (bytes < 1024L * 1024L) {
            return String.format(Locale.US, "%.0f KB", Math.max(1.0, bytes / 1024.0));
        }
        return String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0));
    }
}
