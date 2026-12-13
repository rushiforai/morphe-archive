/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.chat;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.IOException;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Automated Media Cache Janitor with strict allowlist boundaries.
 *
 * <p>Only scans regenerable app cache directories ({@code cacheDir} and {@code externalCacheDir})
 * and hard-excludes databases, vault files, shared preferences, recordings, and user exports.
 * Supports scheduled auto-sweep (Off / 30d / 60d / 90d, 24h rate-limited) plus 1-tap manual cleanup.
 */
public final class AutoCacheJanitor {
    private static final String TAG = "AutoCacheJanitor";
    private static final long ONE_DAY_MS = 24L * 60L * 60L * 1000L;
    private static final int MAX_DEPTH = 12;
    private static final int MAX_SCAN_FILES = 25_000;

    private static final String[] PROTECTED_SUBSTRINGS = {
        ".db", ".sqlite", ".kxv", ".kxbackup", ".jks", ".p12",
        "shared_prefs", "zaxor_", "recalled", "bookmark", "reminder",
        "contact_notes", "biometric", "call_rec", "keystore", "backup"
    };

    private static final ExecutorService IO = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-cache-janitor");
        t.setDaemon(true);
        return t;
    });

    private AutoCacheJanitor() { }

    public static final class SweepReport {
        public final int matchedFiles;
        public final long matchedBytes;
        public final int deletedFiles;
        public final long freedBytes;

        public SweepReport(int matchedFiles, long matchedBytes, int deletedFiles, long freedBytes) {
            this.matchedFiles = matchedFiles;
            this.matchedBytes = matchedBytes;
            this.deletedFiles = deletedFiles;
            this.freedBytes = freedBytes;
        }
    }

    /** Valid retention presets: 0 (Off), 30, 60, or 90 days. */
    public static int clampRetentionDays(int days) {
        if (days <= 0) return 0;
        if (days <= 30) return 30;
        if (days <= 60) return 60;
        return 90;
    }

    public static int retentionDays(Context context) {
        if (context == null) return 0;
        return clampRetentionDays(ZaxorPrefs.integer(context, ZaxorPrefs.AUTO_CACHE_JANITOR_DAYS, 0));
    }

    public static void setRetentionDays(Context context, int days) {
        if (context == null) return;
        ZaxorPrefs.of(context).edit()
            .putInt(ZaxorPrefs.AUTO_CACHE_JANITOR_DAYS, clampRetentionDays(days))
            .apply();
    }

    /** Pure-JVM safety guard: guarantees databases, vaults, prefs, and recordings are NEVER deleted. */
    public static boolean isProtectedFileName(String name) {
        if (name == null || name.isEmpty()) return true;
        String lower = name.toLowerCase(Locale.ROOT);
        for (String marker : PROTECTED_SUBSTRINGS) {
            if (lower.contains(marker)) return true;
        }
        return false;
    }

    /** Pure-JVM dry-run scan returning expired regenerable cache count and bytes. */
    public static SweepReport scanExpiredFiles(long nowMs, int maxAgeDays, File... roots) {
        return walkRoots(nowMs, maxAgeDays, false, roots);
    }

    /** Pure-JVM cleanup deleting expired non-protected regenerable cache files. */
    public static SweepReport cleanExpiredFiles(long nowMs, int maxAgeDays, File... roots) {
        return walkRoots(nowMs, maxAgeDays, true, roots);
    }

    private static SweepReport walkRoots(long nowMs, int maxAgeDays, boolean deleteFiles, File... roots) {
        if (roots == null || roots.length == 0 || maxAgeDays <= 0) {
            return new SweepReport(0, 0L, 0, 0L);
        }
        long cutoffMs = nowMs - (long) maxAgeDays * ONE_DAY_MS;
        int[] stats = new int[3]; // [matchedFiles, deletedFiles, visited]
        long[] byteStats = new long[2]; // [matchedBytes, freedBytes]
        for (File root : roots) {
            if (root == null || !root.isDirectory()) continue;
            String canonicalRoot;
            try {
                canonicalRoot = root.getCanonicalPath();
            } catch (IOException ignored) {
                continue;
            }
            walkDir(root, canonicalRoot, cutoffMs, deleteFiles, 0, stats, byteStats);
        }
        return new SweepReport(stats[0], byteStats[0], stats[1], byteStats[1]);
    }

    private static void walkDir(File dir, String canonicalRoot, long cutoffMs, boolean deleteFiles,
            int depth, int[] stats, long[] byteStats) {
        if (depth > MAX_DEPTH || stats[2] >= MAX_SCAN_FILES) return;
        File[] children = dir.listFiles();
        if (children == null) return;
        for (File child : children) {
            if (stats[2] >= MAX_SCAN_FILES) return;
            stats[2]++;
            String name = child.getName();
            if (isProtectedFileName(name)) continue;
            try {
                String canon = child.getCanonicalPath();
                if (!canon.equals(canonicalRoot) && !canon.startsWith(canonicalRoot + File.separator)) {
                    continue; // Reject symlink escape outside cache root
                }
            } catch (IOException ignored) {
                continue;
            }
            if (child.isDirectory()) {
                walkDir(child, canonicalRoot, cutoffMs, deleteFiles, depth + 1, stats, byteStats);
            } else if (child.isFile()) {
                long lm = child.lastModified();
                if (lm > 0L && lm <= cutoffMs) {
                    long len = Math.max(0L, child.length());
                    stats[0]++;
                    byteStats[0] += len;
                    if (deleteFiles && child.delete()) {
                        stats[1]++;
                        byteStats[1] += len;
                    }
                }
            }
        }
    }

    /** Pure-JVM human-readable MB/KB formatter. */
    public static String formatBytes(long bytes) {
        if (bytes < 1024L) return bytes + " B";
        if (bytes < 1024L * 1024L) return String.format(Locale.US, "%.1f KB", bytes / 1024.0);
        if (bytes < 1024L * 1024L * 1024L) return String.format(Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0));
        return String.format(Locale.US, "%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0));
    }

    /** 24-hour rate-limited startup sweep invoked cleanly off-main-thread from {@link WaveVZaloSuite#install}. */
    public static void runStartupSweepIfDue(Context context) {
        if (context == null) return;
        final int days = retentionDays(context);
        if (days <= 0) return;
        long now = System.currentTimeMillis();
        long last = ZaxorPrefs.of(context).getLong(ZaxorPrefs.AUTO_CACHE_JANITOR_LAST_SWEEP, 0L);
        if (last > 0L && (now - last) < ONE_DAY_MS) return;
        final Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        IO.execute(() -> {
            try {
                SweepReport report = cleanExpiredFiles(System.currentTimeMillis(), days, cacheRoots(appCtx));
                ZaxorPrefs.of(appCtx).edit()
                    .putLong(ZaxorPrefs.AUTO_CACHE_JANITOR_LAST_SWEEP, System.currentTimeMillis())
                    .apply();
                if (report.deletedFiles > 0) {
                    ZaxorLog.i(Patch.CHAT_MEDIA_CACHE_BREAKDOWN, TAG,
                        "AutoCacheJanitor cleaned " + report.deletedFiles + " cache files ("
                            + formatBytes(report.freedBytes) + ", >" + days + "d)");
                }
            } catch (Throwable failure) {
                ZaxorLog.swallowedOnce(Patch.CHAT_MEDIA_CACHE_BREAKDOWN, TAG, "startup sweep failed", failure);
            }
        });
    }

    private static File[] cacheRoots(Context context) {
        File internal = context.getCacheDir();
        File external = null;
        try {
            external = context.getExternalCacheDir();
        } catch (RuntimeException ignored) { }
        return new File[] { internal, external };
    }

    /** Opens the interactive Auto Media Cache Janitor dialog from X0R Settings. */
    public static void showJanitorDialog(Context context, boolean darkMode, boolean vi, Runnable onChanged) {
        Activity activity = ZaloEnv.topActivity(context);
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        final Context appCtx = activity.getApplicationContext();

        Dialog d = new Dialog(activity);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(ZaloUi.px(activity, 20), ZaloUi.px(activity, 18),
            ZaloUi.px(activity, 20), ZaloUi.px(activity, 14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(ZaloUi.dialogColor(activity, darkMode));
        bg.setCornerRadius(ZaloUi.px(activity, 16));
        box.setBackground(bg);

        TextView title = ZaloUi.text(activity,
            vi ? "🧹 Tự dọn bộ nhớ đệm media" : "🧹 Auto media cache janitor", darkMode);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView(title);

        TextView desc = ZaloUi.text(activity,
            vi ? "Chỉ quét thư mục bộ nhớ đệm tạm tái tạo được (cache). Tuyệt đối giữ nguyên tin nhắn, cơ sở dữ liệu, ảnh đã lưu và kho Aurora."
                : "Scans regenerable app cache folders only. Strictly preserves chats, databases, downloads, and Aurora vaults.",
            darkMode);
        desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        desc.setTextColor(ZaloUi.secondaryText(darkMode));
        desc.setPadding(0, ZaloUi.px(activity, 6), 0, ZaloUi.px(activity, 12));
        box.addView(desc);

        TextView preview = ZaloUi.text(activity,
            vi ? "Đang tính dung lượng có thể thu hồi..." : "Scanning reclaimable cache...", darkMode);
        preview.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        preview.setTypeface(Typeface.DEFAULT_BOLD);
        preview.setTextColor(ZaloUi.accentColor(darkMode));
        preview.setPadding(0, 0, 0, ZaloUi.px(activity, 10));
        box.addView(preview);

        final int[] selectedDays = { retentionDays(activity) };
        final int[] presets = { 0, 30, 60, 90 };
        LinearLayout chips = new LinearLayout(activity);
        chips.setOrientation(LinearLayout.HORIZONTAL);
        TextView[] chipViews = new TextView[presets.length];

        Runnable refreshPreview = () -> {
            int scanAge = selectedDays[0] > 0 ? selectedDays[0] : 30;
            preview.setText(vi ? "Đang quét file cũ hơn " + scanAge + " ngày..."
                : "Scanning cache older than " + scanAge + " days...");
            IO.execute(() -> {
                SweepReport rep = scanExpiredFiles(System.currentTimeMillis(), scanAge, cacheRoots(appCtx));
                new Handler(Looper.getMainLooper()).post(() -> {
                    if (!d.isShowing()) return;
                    preview.setText(vi
                        ? "Có thể giải phóng (>" + scanAge + " ngày): " + formatBytes(rep.matchedBytes)
                            + " (" + rep.matchedFiles + " tệp tạm)"
                        : "Reclaimable (>" + scanAge + "d): " + formatBytes(rep.matchedBytes)
                            + " (" + rep.matchedFiles + " temp files)");
                });
            });
        };

        Runnable styleChips = () -> {
            for (int i = 0; i < presets.length; i++) {
                boolean active = presets[i] == selectedDays[0];
                GradientDrawable cbg = new GradientDrawable();
                cbg.setCornerRadius(ZaloUi.px(activity, 10));
                cbg.setColor(active ? ZaloUi.accentColor(darkMode)
                    : (darkMode ? 0xFF232833 : 0xFFEEF2F8));
                chipViews[i].setBackground(cbg);
                chipViews[i].setTextColor(active ? 0xFFFFFFFF : ZaloUi.primaryText(activity, darkMode));
            }
        };

        for (int i = 0; i < presets.length; i++) {
            final int val = presets[i];
            TextView chip = new TextView(activity);
            chip.setText(val == 0 ? (vi ? "Tắt" : "Off") : (val + (vi ? " ngày" : "d")));
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            chip.setTypeface(Typeface.DEFAULT_BOLD);
            chip.setGravity(Gravity.CENTER);
            chip.setPadding(ZaloUi.px(activity, 8), ZaloUi.px(activity, 8),
                ZaloUi.px(activity, 8), ZaloUi.px(activity, 8));
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i < presets.length - 1) clp.setMarginEnd(ZaloUi.px(activity, 6));
            chip.setOnClickListener(v -> {
                selectedDays[0] = val;
                setRetentionDays(appCtx, val);
                styleChips.run();
                refreshPreview.run();
                if (onChanged != null) onChanged.run();
            });
            chipViews[i] = chip;
            chips.addView(chip, clp);
        }
        styleChips.run();
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowLp.bottomMargin = ZaloUi.px(activity, 14);
        box.addView(chips, rowLp);

        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.END);

        TextView closeBtn = ZaloUi.text(activity, vi ? "Đóng" : "Close", darkMode);
        closeBtn.setTextColor(ZaloUi.secondaryText(darkMode));
        closeBtn.setPadding(ZaloUi.px(activity, 14), ZaloUi.px(activity, 10),
            ZaloUi.px(activity, 14), ZaloUi.px(activity, 10));
        closeBtn.setOnClickListener(v -> d.dismiss());

        TextView cleanNow = ZaloUi.text(activity, vi ? "Dọn ngay" : "Clean now", darkMode);
        cleanNow.setTextColor(ZaloUi.accentColor(darkMode));
        cleanNow.setTypeface(Typeface.DEFAULT_BOLD);
        cleanNow.setPadding(ZaloUi.px(activity, 14), ZaloUi.px(activity, 10),
            ZaloUi.px(activity, 10), ZaloUi.px(activity, 10));
        cleanNow.setOnClickListener(v -> {
            int cleanAge = selectedDays[0] > 0 ? selectedDays[0] : 30;
            cleanNow.setEnabled(false);
            IO.execute(() -> {
                SweepReport rep = cleanExpiredFiles(System.currentTimeMillis(), cleanAge, cacheRoots(appCtx));
                ZaxorPrefs.of(appCtx).edit()
                    .putLong(ZaxorPrefs.AUTO_CACHE_JANITOR_LAST_SWEEP, System.currentTimeMillis())
                    .apply();
                new Handler(Looper.getMainLooper()).post(() -> {
                    Toast.makeText(appCtx,
                        vi ? "Đã dọn " + rep.deletedFiles + " tệp tạm (" + formatBytes(rep.freedBytes) + ")"
                            : "Cleaned " + rep.deletedFiles + " temp files (" + formatBytes(rep.freedBytes) + ")",
                        Toast.LENGTH_LONG).show();
                    if (onChanged != null) onChanged.run();
                    if (d.isShowing()) {
                        cleanNow.setEnabled(true);
                        refreshPreview.run();
                    }
                });
            });
        });

        actions.addView(closeBtn);
        actions.addView(cleanNow);
        box.addView(actions);

        d.setContentView(box);
        if (d.getWindow() != null) {
            d.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            d.getWindow().setLayout((int) (activity.getResources().getDisplayMetrics().widthPixels * 0.90f),
                ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        d.show();
        refreshPreview.run();
    }
}
