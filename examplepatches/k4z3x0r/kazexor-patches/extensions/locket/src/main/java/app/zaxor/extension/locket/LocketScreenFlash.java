/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketScreenFlash.java
// Java / Android API 26+ / Peak screen brightness boost & guaranteed restore for front-camera selfie flash

package app.zaxor.extension.locket;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.view.Window;
import android.view.WindowManager;

import java.lang.ref.WeakReference;
import java.util.Locale;

/**
 * Temporarily boosts {@link WindowManager.LayoutParams#screenBrightness} (configurable 60%–100%)
 * while Locket's front-camera {@code HomeFauxFlash} overlay is active, with 12 Studio RGB tones +
 * custom {@code #RRGGBB} hex support and guaranteed idempotent restore back to the prior window
 * brightness on {@code locket:flash:0}, {@code onActivityPaused}, camera {@code detach}, and a 3.5 s watchdog.
 */
@SuppressWarnings("unused")
public final class LocketScreenFlash {

    public static final class TonePreset {
        public final String id;
        public final String hex;
        public final String viName;
        public final String enName;

        TonePreset(String id, String hex, String viName, String enName) {
            this.id = id;
            this.hex = hex;
            this.viName = viName;
            this.enName = enName;
        }
    }

    public static final String TONE_WHITE = "white";
    public static final String TONE_WARM = "warm";
    public static final String TONE_ROSE = "rose";
    public static final String TONE_GOLD = "gold";
    public static final String TONE_PEACH_GLOW = "peach_glow";
    public static final String TONE_LAVENDER = "lavender";
    public static final String TONE_CYBER_CYAN = "cyber_cyan";
    public static final String TONE_NEON_PINK = "neon_pink";
    public static final String TONE_SUNSET_CORAL = "sunset_coral";
    public static final String TONE_MINT_STUDIO = "mint_studio";
    public static final String TONE_ICE_BLUE = "ice_blue";
    public static final String TONE_CRIMSON_NOIR = "crimson_noir";
    public static final String TONE_CUSTOM = "custom";

    public static final String HEX_WHITE = "#FFFFFF";
    public static final String HEX_WARM = "#FFF3DC";
    public static final String HEX_ROSE = "#FFE6EE";
    public static final String HEX_GOLD = "#FFE0B2";
    public static final String HEX_PEACH_GLOW = "#FFD4C4";
    public static final String HEX_LAVENDER = "#E8D6FF";
    public static final String HEX_CYBER_CYAN = "#C4F7FF";
    public static final String HEX_NEON_PINK = "#FFB8DE";
    public static final String HEX_SUNSET_CORAL = "#FFCAB8";
    public static final String HEX_MINT_STUDIO = "#C8FFE8";
    public static final String HEX_ICE_BLUE = "#D4ECFF";
    public static final String HEX_CRIMSON_NOIR = "#FF9CAE";

    public static final TonePreset[] STUDIO_TONES = new TonePreset[]{
            new TonePreset(TONE_WHITE, HEX_WHITE, "Trắng Tinh", "Pure White"),
            new TonePreset(TONE_WARM, HEX_WARM, "Softbox Ấm", "Warm Softbox"),
            new TonePreset(TONE_ROSE, HEX_ROSE, "Hồng Nhẹ", "Rose Tint"),
            new TonePreset(TONE_GOLD, HEX_GOLD, "Hoàng Hôn", "Golden Hour"),
            new TonePreset(TONE_PEACH_GLOW, HEX_PEACH_GLOW, "Đào Dịu", "Peach Glow"),
            new TonePreset(TONE_LAVENDER, HEX_LAVENDER, "Tím Oải Hương", "Lavender"),
            new TonePreset(TONE_CYBER_CYAN, HEX_CYBER_CYAN, "Cyber Cyan", "Cyber Cyan"),
            new TonePreset(TONE_NEON_PINK, HEX_NEON_PINK, "Hồng Neon", "Neon Pink"),
            new TonePreset(TONE_SUNSET_CORAL, HEX_SUNSET_CORAL, "San Hô", "Sunset Coral"),
            new TonePreset(TONE_MINT_STUDIO, HEX_MINT_STUDIO, "Bạc Hà Mint", "Mint Studio"),
            new TonePreset(TONE_ICE_BLUE, HEX_ICE_BLUE, "Xanh Băng", "Ice Blue"),
            new TonePreset(TONE_CRIMSON_NOIR, HEX_CRIMSON_NOIR, "Đỏ Rượu", "Crimson Noir"),
    };

    private static final String PREFS_NAME = "locket_patches_prefs";
    private static final String PREF_CUSTOM_FLASH_HEX = "lp_selfie_flash_custom_hex";
    private static final String DEFAULT_CUSTOM_HEX = "#FFD4EC";

    static final long WATCHDOG_TIMEOUT_MS = 3500L;
    static final long FADE_TAIL_RESTORE_DELAY_MS = 150L;
    static final float MAX_SAVABLE_BRIGHTNESS = 0.99f;

    private static final Object LOCK = new Object();
    private static volatile Handler mainHandler;
    private static volatile String cachedCustomHex = DEFAULT_CUSTOM_HEX;
    private static boolean boosted;
    private static float savedBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
    private static WeakReference<Activity> boostedActivityRef = new WeakReference<>(null);
    private static Runnable watchdogTask;
    private static Runnable delayedRestoreTask;

    private LocketScreenFlash() {
    }

    /** Validates and uppercases a {@code #RRGGBB} hex string, or returns {@code null} if invalid. */
    public static String normalizeHexOrNull(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim().toUpperCase(Locale.ROOT);
        if (trimmed.length() == 6) {
            trimmed = "#" + trimmed;
        }
        if (trimmed.length() != 7 || trimmed.charAt(0) != '#') {
            return null;
        }
        for (int i = 1; i < 7; i++) {
            char c = trimmed.charAt(i);
            boolean hex = (c >= '0' && c <= '9') || (c >= 'A' && c <= 'F');
            if (!hex) {
                return null;
            }
        }
        return trimmed;
    }

    public static String getCustomHex(Context context) {
        SharedPreferences prefs = null;
        if (context != null) {
            try {
                prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            } catch (Throwable ignored) {
            }
        }
        if (prefs == null) {
            try {
                prefs = LocketPatchesSettings.getSharedPreferencesForBackup();
            } catch (Throwable ignored) {
            }
        }
        if (prefs != null) {
            try {
                String stored = prefs.getString(PREF_CUSTOM_FLASH_HEX, null);
                if (stored == null) {
                    cachedCustomHex = DEFAULT_CUSTOM_HEX;
                    return DEFAULT_CUSTOM_HEX;
                }
                String norm = normalizeHexOrNull(stored);
                if (norm != null) {
                    cachedCustomHex = norm;
                    return norm;
                }
            } catch (Throwable ignored) {
            }
        }
        return cachedCustomHex;
    }

    /** Resets in-memory custom flash hex cache back to default (called on reset/import). */
    public static void resetCustomHexCache() {
        cachedCustomHex = DEFAULT_CUSTOM_HEX;
    }

    public static String getCustomHex() {
        Context ctx = LocketPatchesEntry.getCurrentActivity();
        if (ctx == null) {
            ctx = LocketPatchesSettings.getAppContext();
        }
        return getCustomHex(ctx);
    }

    public static void setCustomHex(Context context, String rawHex) {
        String norm = normalizeHexOrNull(rawHex);
        if (norm == null) {
            return;
        }
        cachedCustomHex = norm;
        Context targetCtx = context != null ? context : LocketPatchesSettings.getAppContext();
        if (targetCtx != null) {
            try {
                targetCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                        .edit()
                        .putString(PREF_CUSTOM_FLASH_HEX, norm)
                        .commit();
            } catch (Throwable ignored) {
            }
        }
    }

    /**
     * Sanitizes a captured or restored window brightness value so a boosted {@code 1.0f}
     * (for example, written earlier by stock {@code ExpoBrightness.setBrightnessAsync(1)})
     * can never be saved as the "original" brightness and permanently lock the screen at max.
     */
    static float sanitizeSavedBrightness(float rawBrightness) {
        if (Float.isNaN(rawBrightness) || rawBrightness < 0.0f || rawBrightness >= MAX_SAVABLE_BRIGHTNESS) {
            return WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
        }
        return rawBrightness;
    }

    /** Resolves a persisted tone preset ID (or custom #HEX) to its RGB hex string for {@code HomeFauxFlash}. */
    public static String resolveToneHex(String toneId) {
        return resolveToneHex(toneId, getCustomHex());
    }

    /** Pure-JVM resolver accepting an explicit custom hex override. */
    public static String resolveToneHex(String toneId, String customHexOverride) {
        if (toneId != null) {
            if (TONE_CUSTOM.equals(toneId)) {
                String norm = normalizeHexOrNull(customHexOverride);
                return norm != null ? norm : DEFAULT_CUSTOM_HEX;
            }
            String directHex = normalizeHexOrNull(toneId);
            if (directHex != null) {
                return directHex;
            }
            for (TonePreset p : STUDIO_TONES) {
                if (p.id.equals(toneId)) {
                    return p.hex;
                }
            }
        }
        return HEX_WHITE;
    }

    public static String getToneDisplayName(String toneId, boolean vietnamese) {
        for (TonePreset p : STUDIO_TONES) {
            if (p.id.equals(toneId)) {
                return vietnamese ? p.viName : p.enName;
            }
        }
        return vietnamese ? "Trắng Tinh" : "Pure White";
    }

    static float resolvePeakBrightnessFraction(int pct) {
        int clamped = Math.max(60, Math.min(100, pct));
        return clamped / 100.0f;
    }

    /**
     * Handles {@code locket:flash:1} (faux flash ON) and {@code locket:flash:0} (capture complete)
     * from Hermes {@code Home} capture handlers.
     */
    public static void onFlashSignal(final boolean active) {
        if (active) {
            if (!LocketPatchesSettings.isApplied(LocketPatchFeature.SELFIE_SCREEN_FLASH)
                    || !LocketPatchesSettings.isActive(LocketPatchFeature.SELFIE_SCREEN_FLASH)
                    || !LocketPatchesSettings.getOptionBoolean(LocketPatchOption.SELFIE_FLASH_PEAK_BRIGHTNESS)) {
                return;
            }
            postMain(LocketScreenFlash::applyPeakBrightnessOnUi);
        } else {
            postMain(() -> {
                if (isBoosted()) {
                    scheduleFadeTailRestoreOnUi();
                } else {
                    clearStuckPeakBrightnessIfAnyOnUi();
                }
            });
        }
    }

    /** Reverse hook called from {@link LocketLifecycle#onActivityPaused(Activity)}. */
    public static void onActivityPaused(Activity activity) {
        if (!isBoosted()) {
            return;
        }
        postMain(() -> restoreOnUi(activity, "onActivityPaused"));
    }

    /** Reverse hook called from {@link LocketGridDrawable#detach(android.view.View)} or live toggle OFF. */
    public static void restoreImmediate() {
        if (!isBoosted()) {
            return;
        }
        postMain(() -> restoreOnUi(null, "immediate"));
    }

    public static boolean isBoosted() {
        synchronized (LOCK) {
            return boosted;
        }
    }

    private static void applyPeakBrightnessOnUi() {
        Activity activity = LocketPatchesEntry.getCurrentActivity();
        if (activity == null) {
            return;
        }
        Window window = activity.getWindow();
        if (window == null) {
            return;
        }
        Handler h = resolveMainHandler();
        synchronized (LOCK) {
            cancelPendingTasksLocked(h);
            WindowManager.LayoutParams lp = window.getAttributes();
            if (!boosted) {
                float current = lp != null
                        ? lp.screenBrightness
                        : WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
                savedBrightness = sanitizeSavedBrightness(current);
            }
            int targetPct = LocketPatchesSettings.getOptionInt(LocketPatchOption.SELFIE_FLASH_BRIGHTNESS_PCT);
            float targetFraction = resolvePeakBrightnessFraction(targetPct);
            if (lp != null) {
                lp.screenBrightness = targetFraction;
                try {
                    window.setAttributes(lp);
                } catch (RuntimeException ex) {
                    LocketPatchesLogger.warn("ScreenFlash", "Failed boosting screenBrightness: " + ex.getMessage());
                    return;
                }
            }
            boosted = true;
            boostedActivityRef = new WeakReference<>(activity);
            watchdogTask = () -> restoreOnUi(null, "watchdog");
            if (h != null) {
                h.postDelayed(watchdogTask, WATCHDOG_TIMEOUT_MS);
            }
            LocketPatchesLogger.debug("ScreenFlash",
                    "Boosted window screenBrightness to " + targetFraction + " (" + targetPct + "%)");
        }
    }

    private static void scheduleFadeTailRestoreOnUi() {
        Handler h = resolveMainHandler();
        synchronized (LOCK) {
            if (!boosted) {
                return;
            }
            if (delayedRestoreTask != null && h != null) {
                h.removeCallbacks(delayedRestoreTask);
            }
            delayedRestoreTask = () -> restoreOnUi(null, "flash_end");
            if (h != null) {
                h.postDelayed(delayedRestoreTask, FADE_TAIL_RESTORE_DELAY_MS);
            } else {
                restoreOnUi(null, "flash_end");
            }
        }
    }

    private static void restoreOnUi(Activity preferredActivity, String reason) {
        Activity target;
        float restoreValue;
        Handler h = resolveMainHandler();
        synchronized (LOCK) {
            cancelPendingTasksLocked(h);
            if (!boosted) {
                return;
            }
            boosted = false;
            restoreValue = sanitizeSavedBrightness(savedBrightness);
            savedBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
            target = preferredActivity != null ? preferredActivity : boostedActivityRef.get();
            boostedActivityRef = new WeakReference<>(null);
        }
        if (target == null) {
            target = LocketPatchesEntry.getCurrentActivity();
        }
        if (target == null || target.isDestroyed()) {
            return;
        }
        try {
            Window window = target.getWindow();
            if (window != null) {
                WindowManager.LayoutParams lp = window.getAttributes();
                if (lp != null) {
                    boolean keepBoost = LocketPatchesSettings.isApplied(LocketPatchFeature.CAMERA_BRIGHTNESS_BOOST)
                            && LocketPatchesSettings.isActive(LocketPatchFeature.CAMERA_BRIGHTNESS_BOOST);
                    lp.screenBrightness = keepBoost ? 1.0f : restoreValue;
                    window.setAttributes(lp);
                }
            }
            LocketPatchesLogger.debug("ScreenFlash", "Restored screenBrightness=" + restoreValue + " (" + reason + ")");
        } catch (RuntimeException ex) {
            LocketPatchesLogger.warn("ScreenFlash", "Failed restoring screenBrightness: " + ex.getMessage());
        }
    }

    /**
     * Belt-and-suspenders guard: if {@code locket:flash:0} arrives while {@link #boosted} is false
     * (e.g., peak boost disabled or a stock writer raised brightness), clear any stuck {@code 1.0f}
     * window override back to {@link WindowManager.LayoutParams#BRIGHTNESS_OVERRIDE_NONE} unless
     * Camera Brightness Boost is intentionally enabled.
     */
    private static void clearStuckPeakBrightnessIfAnyOnUi() {
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.CAMERA_BRIGHTNESS_BOOST)
                && LocketPatchesSettings.isActive(LocketPatchFeature.CAMERA_BRIGHTNESS_BOOST)) {
            return;
        }
        Activity target = LocketPatchesEntry.getCurrentActivity();
        if (target == null || target.isDestroyed()) {
            return;
        }
        try {
            Window window = target.getWindow();
            if (window == null) {
                return;
            }
            WindowManager.LayoutParams lp = window.getAttributes();
            if (lp != null && lp.screenBrightness >= MAX_SAVABLE_BRIGHTNESS) {
                lp.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
                window.setAttributes(lp);
                LocketPatchesLogger.debug("ScreenFlash", "Cleared stuck peak screenBrightness to system default");
            }
        } catch (RuntimeException ex) {
            LocketPatchesLogger.warn("ScreenFlash", "Failed clearing stuck screenBrightness: " + ex.getMessage());
        }
    }

    private static void cancelPendingTasksLocked(Handler h) {
        if (watchdogTask != null) {
            if (h != null) {
                h.removeCallbacks(watchdogTask);
            }
            watchdogTask = null;
        }
        if (delayedRestoreTask != null) {
            if (h != null) {
                h.removeCallbacks(delayedRestoreTask);
            }
            delayedRestoreTask = null;
        }
    }

    private static Handler resolveMainHandler() {
        Handler h = mainHandler;
        if (h == null) {
            Looper looper = Looper.getMainLooper();
            if (looper == null) {
                return null;
            }
            h = new Handler(looper);
            mainHandler = h;
        }
        return h;
    }

    private static void postMain(Runnable r) {
        Handler h = resolveMainHandler();
        if (h == null) {
            return;
        }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            r.run();
        } else {
            h.post(r);
        }
    }
}
