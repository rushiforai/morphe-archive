/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixWaveRStudio.java
package app.zaxor.extension.netflix;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.Window;
import android.widget.Toast;

import java.io.File;
import java.nio.file.Files;
import java.util.Locale;

/**
 * Wave R Widevine-L1-safe browse wellness & maintenance studio for Netflix:
 * <ul>
 *     <li>{@code GRAYSCALE_BROWSE_MODE}: GPU monochrome decor filter strictly skipped on {@code PlayerActivity}
 *         so cinema playback colors and Widevine DRM video surfaces are never touched.</li>
 *     <li>{@code CUSTOM_BROWSE_FONT_SCALE}: Browse typography scale (85%–125%), strictly skipped on {@code PlayerActivity}.</li>
 *     <li>{@code STORAGE_ARTWORK_CLEANER}: Symlink-safe temp artwork cache cleaner preserving DRM, offline downloads, and login state.</li>
 * </ul>
 */
public final class NetflixWaveRStudio {

    public static final int MIN_FONT_SCALE_PCT = 85;
    public static final int MAX_FONT_SCALE_PCT = 125;
    public static final int DEFAULT_FONT_SCALE_PCT = 100;

    private static final String[] PROTECTED_SEGMENTS = {
            "offline", "download", "drm", "widevine", "mediadrm",
            "database", "shared_prefs", "crypto", "license", "auth", "cookie",
            "account", "profile"
    };

    private static final String[] STUCK_METADATA_DIR_TOKENS = {
            "volley", "graphql", "image_cache", "fresco", "okhttp", "exo", "http_cache", "falcor", "metadata_cache"
    };

    private static final Paint GRAYSCALE_PAINT = createGrayscalePaint();

    private NetflixWaveRStudio() {
    }

    private static Paint createGrayscalePaint() {
        try {
            ColorMatrix cm = new ColorMatrix();
            cm.setSaturation(0f);
            Paint p = new Paint();
            p.setColorFilter(new ColorMatrixColorFilter(cm));
            return p;
        } catch (Throwable ignored) {
            // Pure-JVM unit tests stub android.graphics.*
            return null;
        }
    }

    public static int clampFontScalePct(int pct) {
        if (pct < MIN_FONT_SCALE_PCT) return MIN_FONT_SCALE_PCT;
        if (pct > MAX_FONT_SCALE_PCT) return MAX_FONT_SCALE_PCT;
        return pct;
    }

    public static float resolveEffectiveFontScale(boolean featureActive, boolean isPlayerActivity, int configuredPct) {
        if (!featureActive || isPlayerActivity) {
            return 1.0f;
        }
        return clampFontScalePct(configuredPct) / 100.0f;
    }

    public static boolean shouldApplyGrayscale(boolean featureActive, boolean isPlayerActivity) {
        return featureActive && !isPlayerActivity;
    }

    /** Applies or clears non-player Wave R browse window enhancements safely without touching DRM player surfaces. */
    public static void applyBrowseWindowTweaks(Activity activity) {
        if (activity == null) {
            return;
        }
        boolean isPlayer = NetflixLifecycleController.isPlayerActivity(activity);
        applyGrayscaleInternal(activity, isPlayer);
        applyBrowseFontScaleInternal(activity, isPlayer);
    }

    private static void applyGrayscaleInternal(Activity activity, boolean isPlayer) {
        try {
            Window window = activity.getWindow();
            if (window == null) return;
            View decor = window.getDecorView();
            if (decor == null) return;
            boolean want = shouldApplyGrayscale(
                    NetflixSettings.isActive(NetflixPatchFeature.GRAYSCALE_BROWSE_MODE),
                    isPlayer
            );
            if (want && GRAYSCALE_PAINT != null) {
                decor.setLayerType(View.LAYER_TYPE_HARDWARE, GRAYSCALE_PAINT);
            } else {
                decor.setLayerType(View.LAYER_TYPE_NONE, null);
            }
        } catch (Throwable ignored) {
        }
    }

    @SuppressWarnings("deprecation")
    private static void applyBrowseFontScaleInternal(Activity activity, boolean isPlayer) {
        try {
            if (isPlayer) {
                return;
            }
            boolean active = NetflixSettings.isActive(NetflixPatchFeature.CUSTOM_BROWSE_FONT_SCALE);
            int pct = NetflixSettings.getBrowseFontScalePct();
            float targetScale = resolveEffectiveFontScale(active, false, pct);
            Resources res = activity.getResources();
            if (res == null) return;
            Configuration cur = res.getConfiguration();
            if (cur == null || Math.abs(cur.fontScale - targetScale) < 0.005f) {
                return;
            }
            Configuration next = new Configuration(cur);
            next.fontScale = targetScale;
            DisplayMetrics dm = res.getDisplayMetrics();
            res.updateConfiguration(next, dm);
        } catch (Throwable ignored) {
        }
    }

    public static boolean isProtectedCachePath(File file) {
        if (file == null) return true;
        String name = file.getName();
        if (name == null || name.isEmpty()) return true;
        String lower = name.toLowerCase(Locale.ROOT);
        for (String token : PROTECTED_SEGMENTS) {
            if (lower.contains(token)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isSymlinkSafe(File file) {
        if (file == null) return true;
        try {
            if (Build.VERSION.SDK_INT >= 26 || System.getProperty("java.vm.name", "").toLowerCase(Locale.ROOT).contains("hotspot")
                    || System.getProperty("java.vm.name", "").toLowerCase(Locale.ROOT).contains("openjdk")) {
                return Files.isSymbolicLink(file.toPath());
            }
        } catch (Throwable ignored) {
        }
        try {
            File parent = file.getParentFile();
            if (parent == null) return false;
            File canonInParent = new File(parent.getCanonicalFile(), file.getName());
            return !canonInParent.getCanonicalFile().equals(canonInParent.getAbsoluteFile());
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static long measureCleanableCacheBytes(Context context) {
        if (context == null) return 0L;
        return measureCleanableCacheBytes(context.getCacheDir(), context.getExternalCacheDir());
    }

    public static long measureCleanableCacheBytes(File... roots) {
        if (roots == null) return 0L;
        long total = 0L;
        for (File root : roots) {
            if (root == null || !root.isDirectory() || isSymlinkSafe(root)) continue;
            File[] children = root.listFiles();
            if (children == null) continue;
            for (File child : children) {
                total += measureNode(child, 0);
            }
        }
        return total;
    }

    private static long measureNode(File node, int depth) {
        if (node == null || depth > 12 || isSymlinkSafe(node) || isProtectedCachePath(node)) {
            return 0L;
        }
        if (node.isFile()) {
            return Math.max(0L, node.length());
        }
        if (node.isDirectory()) {
            long sum = 0L;
            File[] children = node.listFiles();
            if (children != null) {
                for (File child : children) {
                    sum += measureNode(child, depth + 1);
                }
            }
            return sum;
        }
        return 0L;
    }

    public static long cleanSafeCache(Context context) {
        if (context == null) return 0L;
        return cleanSafeCacheDirs(context.getCacheDir(), context.getExternalCacheDir());
    }

    public static long cleanSafeCacheDirs(File... roots) {
        if (roots == null) return 0L;
        long reclaimed = 0L;
        for (File root : roots) {
            if (root == null || !root.isDirectory() || isSymlinkSafe(root)) continue;
            File[] children = root.listFiles();
            if (children == null) continue;
            for (File child : children) {
                reclaimed += deleteNodeSafely(child, 0);
            }
        }
        return reclaimed;
    }

    private static long deleteNodeSafely(File node, int depth) {
        if (node == null || depth > 12 || isSymlinkSafe(node) || isProtectedCachePath(node)) {
            return 0L;
        }
        if (node.isFile()) {
            long len = Math.max(0L, node.length());
            return node.delete() ? len : 0L;
        }
        if (node.isDirectory()) {
            long reclaimed = 0L;
            File[] children = node.listFiles();
            if (children != null) {
                for (File child : children) {
                    reclaimed += deleteNodeSafely(child, depth + 1);
                }
            }
            File[] remaining = node.listFiles();
            if (remaining == null || remaining.length == 0) {
                //noinspection ResultOfMethodCallIgnored
                node.delete();
            }
            return reclaimed;
        }
        return 0L;
    }

    public static String formatBytes(long bytes) {
        if (bytes < 1024L) return bytes + " B";
        if (bytes < 1024L * 1024L) return String.format(Locale.US, "%.1f KB", bytes / 1024.0);
        return String.format(Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0));
    }

    /** Returns true if a directory name matches volatile network/image/metadata caches safe to wipe on stuck-load recovery. */
    public static boolean isStuckMetadataDir(File dir) {
        if (dir == null || !dir.isDirectory() || isProtectedCachePath(dir) || isSymlinkSafe(dir)) {
            return false;
        }
        String lower = dir.getName().toLowerCase(Locale.ROOT);
        for (String tok : STUCK_METADATA_DIR_TOKENS) {
            if (lower.contains(tok)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Deep-cleans volatile artwork, HTTP, GraphQL &amp; ExoPlayer caches that cause 2026
     * infinite loading / Error 12001 loops while strictly preserving login, DRM &amp; offline downloads.
     */
    public static long cleanStuckCachesForReload(Context context) {
        if (context == null) return 0L;
        long reclaimed = cleanSafeCacheDirs(context.getCacheDir(), context.getExternalCacheDir(), context.getCodeCacheDir());
        try {
            File filesDir = context.getFilesDir();
            if (filesDir != null && filesDir.isDirectory() && !isSymlinkSafe(filesDir)) {
                File[] children = filesDir.listFiles();
                if (children != null) {
                    for (File child : children) {
                        if (isStuckMetadataDir(child)) {
                            reclaimed += deleteNodeSafely(child, 0);
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return reclaimed;
    }

    /** 1-Tap "Reload Netflix" &amp; Stuck-Load Fix: clears stuck volatile caches and restarts cleanly without losing sign-in. */
    public static void performSoftReload(final Activity activity) {
        if (activity == null) return;
        final Context app = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        long freed = cleanStuckCachesForReload(app);
        NetflixHomeFeedGuard.resetDedupeWindow();
        try {
            Toast.makeText(app,
                    NetflixI18n.t(
                            "Đã dọn " + formatBytes(freed) + " cache kẹt • Đang khởi động lại Netflix...",
                            "Cleared " + formatBytes(freed) + " stuck cache • Reloading Netflix..."),
                    Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {
        }
        try {
            Intent launch = app.getPackageManager().getLaunchIntentForPackage(app.getPackageName());
            if (launch != null) {
                Intent root = launch.getComponent() != null
                        ? Intent.makeRestartActivityTask(launch.getComponent())
                        : launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                // Android 14/15 AMS drops to Home if the sole foreground root activity's process exits,
                // but immediately spawns a fresh PID to resume the underlying root activity when a
                // sacrificial top activity exits on top of it. Stack [root, currentActivity] atomically.
                Intent sacrificeTop = new Intent(activity, activity.getClass());
                sacrificeTop.putExtra("x0r_soft_reload_sacrifice", true);
                activity.startActivities(new Intent[]{root, sacrificeTop});
            }
        } catch (Throwable t) {
            NetflixLogger.warn("performSoftReload launch skipped: " + t.getMessage());
        }
        // NOTE: libkxguard.so intercepts libc kill()/SIGKILL for anti-tamper protection, so
        // Process.killProcess(myPid) is intentionally swallowed. Use Runtime.halt(0) (_exit /
        // exit_group) on a short-delay daemon thread so AMS cleanly spawns a fresh PID for the
        // relaunched root activity without triggering Breakpad/Crashpad or anti-tamper hooks.
        Runnable exitTask = new Runnable() {
            @Override
            public void run() {
                try {
                    Thread.sleep(220L);
                } catch (InterruptedException ignored) {
                }
                try {
                    Runtime.getRuntime().halt(0);
                } catch (Throwable ignored) {
                }
                try {
                    System.exit(0);
                } catch (Throwable ignored) {
                }
            }
        };
        try {
            Thread killer = new Thread(exitTask, "x0r-soft-reload");
            killer.setDaemon(true);
            killer.start();
        } catch (Throwable ignored) {
            new Handler(Looper.getMainLooper()).postDelayed(exitTask, 160L);
        }
    }
}
