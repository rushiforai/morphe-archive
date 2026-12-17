/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/instagram/src/main/java/app/zaxor/extension/instagram/InstagramFeedAndUiApexEngine.java
// Java / Android API 26+ / Clean-Room Keyword Shield, Passive Unfollower Diff, Share Domain, Eco & Cache Engine

package app.zaxor.extension.instagram;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.BatteryManager;
import android.os.Build;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Clean-room runtime engine backing Instagram Wave 3 Feed, Social, Share Domain, Theme, Eco & Cache patches.
 */
public final class InstagramFeedAndUiApexEngine {

    private static final CopyOnWriteArrayList<String> BLOCKED_KEYWORDS = new CopyOnWriteArrayList<>();
    private static final String[] BOT_SPAM_SIGNATURES = {
        "check my bio", "link in bio", "dm for promo", "earn $", "crypto signal",
        "free followers", "whatsapp +", "t.me/", "betting", "casino"
    };
    private static volatile String customShareDomain = "vxinstagram.com";
    private static volatile String startupTab = "following";

    private InstagramFeedAndUiApexEngine() {}

    public static void setBlockedKeywords(Collection<String> words) {
        BLOCKED_KEYWORDS.clear();
        if (words == null) return;
        for (String w : words) {
            if (w != null && !w.trim().isEmpty()) {
                BLOCKED_KEYWORDS.add(w.trim().toLowerCase(Locale.ROOT));
            }
        }
    }

    public static List<String> getBlockedKeywords() {
        return new ArrayList<>(BLOCKED_KEYWORDS);
    }

    public static boolean shouldFilterContentText(String text) {
        if (text == null || text.isEmpty()) return false;
        if (!InstagramSettings.isFeatureActive(InstagramPatchFeature.KEYWORD_BOT_COMMENT_FILTER)) {
            return false;
        }
        String lower = text.toLowerCase(Locale.ROOT);
        for (String kw : BLOCKED_KEYWORDS) {
            if (lower.contains(kw)) return true;
        }
        return isLikelyBotSpamComment(lower);
    }

    public static boolean isLikelyBotSpamComment(String rawText) {
        if (rawText == null || rawText.isEmpty()) return false;
        String lower = rawText.toLowerCase(Locale.ROOT);
        for (String sig : BOT_SPAM_SIGNATURES) {
            if (lower.contains(sig)) return true;
        }
        return false;
    }

    /** Formats exact publication timestamps (YYYY-MM-DD HH:mm:ss). */
    public static String formatExactTimestamp(long epochMs) {
        if (epochMs <= 0L) return "";
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
        return fmt.format(new Date(epochMs));
    }

    /** Computes passive offline unfollowers from two local follower snapshots (zero API calls). */
    public static List<String> computePassiveUnfollowers(Collection<String> previousFollowers, Collection<String> currentFollowers) {
        if (previousFollowers == null || previousFollowers.isEmpty()) return Collections.emptyList();
        Set<String> now = new HashSet<>();
        if (currentFollowers != null) {
            for (String u : currentFollowers) {
                if (u != null && !u.trim().isEmpty()) now.add(u.trim().toLowerCase(Locale.ROOT));
            }
        }
        List<String> unfollowed = new ArrayList<>();
        for (String old : previousFollowers) {
            if (old == null || old.trim().isEmpty()) continue;
            String norm = old.trim().toLowerCase(Locale.ROOT);
            if (!now.contains(norm)) {
                unfollowed.add(old.trim());
            }
        }
        return unfollowed;
    }

    public static String getCustomShareDomain() {
        return customShareDomain;
    }

    public static void setCustomShareDomain(String domain) {
        if (domain == null || domain.trim().isEmpty()) {
            customShareDomain = "vxinstagram.com";
            return;
        }
        String clean = domain.trim().toLowerCase(Locale.ROOT)
                .replace("https://", "")
                .replace("http://", "")
                .replace("/", "");
        if (!clean.isEmpty()) {
            customShareDomain = clean;
        }
    }

    /** Rewrites instagram.com URLs to the configured custom preview domain after stripping tracking params. */
    public static String rewriteShareDomain(String rawUrl) {
        if (rawUrl == null || rawUrl.isEmpty()) return rawUrl;
        if (!InstagramSettings.isFeatureActive(InstagramPatchFeature.EXTERNAL_BROWSER_SHARE_DOMAIN)) {
            return rawUrl;
        }
        String cleaned = InstagramHooks.stripTrackingParams(rawUrl);
        String target = customShareDomain;
        if (target == null || target.isEmpty()) return cleaned;
        return cleaned
                .replace("https://www.instagram.com/", "https://" + target + "/")
                .replace("https://instagram.com/", "https://" + target + "/")
                .replace("http://www.instagram.com/", "https://" + target + "/")
                .replace("http://instagram.com/", "https://" + target + "/");
    }

    public static String getStartupTab() {
        return startupTab;
    }

    public static void setStartupTab(String tab) {
        if ("following".equals(tab) || "dm".equals(tab) || "profile".equals(tab) || "home".equals(tab)) {
            startupTab = tab;
        }
    }

    private static final int TAG_M3_GLASS_WATCHER = 0x5A309142;

    /**
     * Resolves Android 12+ Material You dynamic wallpaper accent color (falling back to Aurora
     * violet on API 26–30 or when system resources are unavailable).
     */
    public static int resolveMaterial3AccentColor(Context ctx) {
        int fallback = 0xFF8B7BFF;
        if (ctx == null || Build.VERSION.SDK_INT < 31) return fallback;
        try {
            int id = ctx.getResources().getIdentifier("system_accent1_200", "color", "android");
            if (id != 0) {
                int c = ctx.getResources().getColor(id, ctx.getTheme());
                if (Color.alpha(c) > 0) return c;
            }
        } catch (Throwable ignored) {}
        return fallback;
    }

    /**
     * Applies live Material 3 Dynamic Accent + Frosted Liquid Glass styling to Instagram's
     * bottom tab bar, top action bar, and DM composer pill (#205), plus anti-smear dark gray
     * (#121212) surface chrome when True Black OLED is off.
     */
    public static void applySurfaceTheme(Activity activity) {
        if (activity == null) return;
        if (!InstagramSettings.isFeatureActive(InstagramPatchFeature.LIQUID_GLASS_M3_THEME)) return;
        Window w = activity.getWindow();
        if (w == null) return;
        final View decor = w.getDecorView();
        if (decor == null) return;
        final boolean oledBlack = InstagramSettings.isFeatureActive(InstagramPatchFeature.TRUE_BLACK_OLED);
        final int accent = resolveMaterial3AccentColor(activity);
        try {
            if (!oledBlack) {
                int antiSmear = Color.rgb(18, 18, 18); // #121212
                decor.setBackgroundColor(antiSmear);
                w.setStatusBarColor(antiSmear);
                w.setNavigationBarColor(antiSmear);
            }
            applyLiveGlassAndM3Pass(activity, decor, accent, oledBlack);
            if (!Boolean.TRUE.equals(decor.getTag(TAG_M3_GLASS_WATCHER))) {
                decor.setTag(TAG_M3_GLASS_WATCHER, Boolean.TRUE);
                final long[] lastRunMs = new long[] { 0L };
                decor.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                    @Override
                    public void onGlobalLayout() {
                        if (activity.isFinishing() || activity.isDestroyed()) return;
                        if (!InstagramSettings.isFeatureActive(InstagramPatchFeature.LIQUID_GLASS_M3_THEME)) return;
                        long now = SystemClock.uptimeMillis();
                        if (now - lastRunMs[0] < 380L) return;
                        lastRunMs[0] = now;
                        applyLiveGlassAndM3Pass(activity, decor, resolveMaterial3AccentColor(activity),
                                InstagramSettings.isFeatureActive(InstagramPatchFeature.TRUE_BLACK_OLED));
                    }
                });
            }
        } catch (Throwable ignored) {
        }
    }

    private static void applyLiveGlassAndM3Pass(Activity activity, View root, int accent, boolean oledBlack) {
        if (root == null) return;
        float density = activity.getResources().getDisplayMetrics().density;
        styleChromeTree(root, accent, oledBlack, density, 0, false);
    }

    private static void styleChromeTree(View node, int accent, boolean oledBlack, float density, int depth, boolean inTabBar) {
        if (node == null || depth > 18 || node.getVisibility() != View.VISIBLE) return;
        String resName = "";
        int id = node.getId();
        if (id != View.NO_ID && id > 0) {
            try {
                resName = node.getResources().getResourceEntryName(id);
            } catch (Throwable ignored) {}
        }
        String low = resName != null ? resName.toLowerCase(Locale.ROOT) : "";
        boolean isTabBar = low.equals("tab_bar")
                || low.equals("tab_bar_container")
                || low.contains("navigation_tab_bar")
                || low.equals("bottom_navigation_bar")
                || low.equals("main_tab_bar");
        boolean isActionBar = low.equals("action_bar_container")
                || low.equals("action_bar")
                || low.equals("action_bar_wrapper");
        boolean isComposer = low.contains("row_thread_composer")
                || low.contains("composer_container")
                || low.contains("direct_composer");

        if (isTabBar || isActionBar || isComposer) {
            GradientDrawable glass = new GradientDrawable();
            int baseBg = oledBlack ? 0xCC0D1018 : 0xD4181D29;
            int blended = blendArgb(baseBg, accent, 0.16f);
            glass.setColor(blended);
            glass.setCornerRadius((isComposer ? 24f : (isTabBar ? 22f : 14f)) * density);
            glass.setStroke(Math.max(1, Math.round(density)), (accent & 0x00FFFFFF) | 0x66000000);
            node.setBackground(glass);
            node.setElevation(6f * density);
        } else if (node instanceof ImageView && node.isSelected() && (inTabBar || low.contains("tab"))) {
            ((ImageView) node).setImageTintList(ColorStateList.valueOf(accent));
        } else if (node instanceof TextView && node.isSelected() && (inTabBar || low.contains("tab"))) {
            ((TextView) node).setTextColor(accent);
        }

        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            boolean nextInTabBar = inTabBar || isTabBar;
            for (int i = 0; i < vg.getChildCount(); i++) {
                styleChromeTree(vg.getChildAt(i), accent, oledBlack, density, depth + 1, nextInTabBar);
            }
        }
    }

    /** Pure-JVM ARGB blend helper for Material 3 tinted frosted glass surfaces. */
    public static int blendArgb(int baseArgb, int accentArgb, float ratio) {
        float r = Math.max(0f, Math.min(1f, ratio));
        int a = (baseArgb >>> 24) & 0xFF;
        int br = (baseArgb >>> 16) & 0xFF;
        int bg = (baseArgb >>> 8) & 0xFF;
        int bb = baseArgb & 0xFF;
        int ar = (accentArgb >>> 16) & 0xFF;
        int ag = (accentArgb >>> 8) & 0xFF;
        int ab = accentArgb & 0xFF;
        int rr = Math.round(br * (1f - r) + ar * r);
        int rg = Math.round(bg * (1f - r) + ag * r);
        int rb = Math.round(bb * (1f - r) + ab * r);
        return (a << 24) | (rr << 16) | (rg << 8) | rb;
    }

    /** Returns true when battery is <= 20% and Auto Eco Mode is active. */
    public static boolean isLowBatteryEcoTriggered(Context ctx) {
        if (ctx == null || !InstagramSettings.isFeatureActive(InstagramPatchFeature.AUTO_ECO_CACHE_PRO_HUD)) {
            return false;
        }
        try {
            Intent status = ctx.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (status == null) return false;
            int level = status.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = status.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
            if (level < 0 || scale <= 0) return false;
            int pct = Math.round((level * 100f) / scale);
            return pct <= 20;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Measures Instagram's local cache directory size in bytes. */
    public static long measureCacheBytes(Context ctx) {
        if (ctx == null) return 0L;
        return dirSize(ctx.getCacheDir()) + dirSize(ctx.getExternalCacheDir());
    }

    /** Clears Instagram's media/ExoPlayer cache directories safely and returns bytes freed. */
    public static long clearMediaCache(Context ctx) {
        if (ctx == null) return 0L;
        long before = measureCacheBytes(ctx);
        deleteChildren(ctx.getCacheDir());
        deleteChildren(ctx.getExternalCacheDir());
        long after = measureCacheBytes(ctx);
        return Math.max(0L, before - after);
    }

    private static long dirSize(File f) {
        if (f == null || !f.exists()) return 0L;
        if (f.isFile()) return f.length();
        long total = 0L;
        File[] children = f.listFiles();
        if (children != null) {
            for (File c : children) total += dirSize(c);
        }
        return total;
    }

    private static void deleteChildren(File dir) {
        if (dir == null || !dir.isDirectory()) return;
        File[] children = dir.listFiles();
        if (children == null) return;
        for (File c : children) {
            if (c.isDirectory()) deleteChildren(c);
            //noinspection ResultOfMethodCallIgnored
            c.delete();
        }
    }

    public static void openKeywordShieldDialog(final Activity activity, final boolean vi) {
        if (activity == null || activity.isFinishing()) return;
        final EditText input = new EditText(activity);
        input.setHint(vi ? "Nhập từ khóa cấm, cách nhau dấu phẩy (vd: shopee, AI, spoiler)" : "Comma-separated keywords (e.g. promo, AI, spoiler)");
        StringBuilder cur = new StringBuilder();
        for (int i = 0; i < BLOCKED_KEYWORDS.size(); i++) {
            if (i > 0) cur.append(", ");
            cur.append(BLOCKED_KEYWORDS.get(i));
        }
        input.setText(cur.toString());
        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Khiên Lọc Từ Khóa & Bot Spam" : "Keyword & Bot Comment Shield")
                .setView(input)
                .setPositiveButton(vi ? "Lưu" : "Save", (d, w) -> {
                    String[] parts = input.getText().toString().split(",");
                    List<String> list = new ArrayList<>();
                    for (String p : parts) {
                        if (!p.trim().isEmpty()) list.add(p.trim());
                    }
                    setBlockedKeywords(list);
                    Toast.makeText(activity, vi ? "Đã lưu " + list.size() + " từ khóa lọc" : "Saved " + list.size() + " filter keywords", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(vi ? "Đóng" : "Close", null)
                .show();
    }

    public static void openCacheCleanerDialog(final Activity activity, final boolean vi) {
        if (activity == null || activity.isFinishing()) return;
        long bytes = measureCacheBytes(activity);
        double mb = bytes / (1024.0 * 1024.0);
        String msg = String.format(Locale.US,
                vi ? "Bộ nhớ đệm hiện tại: %.1f MB\nDọn sạch cache Reels/ExoPlayer & ảnh đệm?"
                        : "Current media cache: %.1f MB\nClear Reels/ExoPlayer and image cache?",
                mb);
        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Dọn Cache Media Instagram" : "Instagram Media Cache Cleaner")
                .setMessage(msg)
                .setPositiveButton(vi ? "Dọn ngay" : "Clear Now", (d, w) -> {
                    long freed = clearMediaCache(activity);
                    double freedMb = freed / (1024.0 * 1024.0);
                    Toast.makeText(activity,
                            String.format(Locale.US, vi ? "Đã giải phóng %.1f MB" : "Freed %.1f MB", freedMb),
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(vi ? "Đóng" : "Close", null)
                .show();
    }

    public static void clearTestState() {
        BLOCKED_KEYWORDS.clear();
        customShareDomain = "vxinstagram.com";
        startupTab = "following";
    }
}
