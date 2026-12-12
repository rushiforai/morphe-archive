/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketDisplayRefresh.java
// Java / Android API 26+ / High Refresh Rate (120Hz / Max Display Mode) & Standalone Recents Privacy controller

package app.zaxor.extension.locket;

import android.app.Activity;
import android.content.Intent;
import android.os.Build;
import android.view.Display;
import android.view.Window;
import android.view.WindowManager;

import java.lang.reflect.Method;

/**
 * Controls two live display/window customizations on {@code MainActivity}:
 *
 * <ol>
 *   <li><b>High Refresh Rate Lock</b> ({@link LocketPatchFeature#HIGH_REFRESH_RATE}): selects the
 *       optimal {@link Display.Mode} matching the active physical resolution so Android OEMs
 *       (HyperOS / MIUI / OneUI) run Locket at 120Hz / max Hz instead of throttling to 60Hz.</li>
 *   <li><b>Standalone Recents Privacy Shield</b> ({@link LocketPatchFeature#RECENTS_PRIVACY_SHIELD}):
 *       uses Android 13+ {@code Activity.setRecentsScreenshotEnabled(false)} so the Recent Apps
 *       switcher card stays blank without disabling in-app screenshots, with pause-time
 *       {@code FLAG_SECURE} fallback on Android 8–12.</li>
 * </ol>
 */
@SuppressWarnings("unused")
public final class LocketDisplayRefresh {

    public static final String MODE_MAX = "max";
    public static final String MODE_90 = "hz90";
    public static final String MODE_60 = "hz60";

    private static volatile boolean recentsMethodLookedUp;
    private static volatile Method setRecentsScreenshotEnabledMethod;
    private static volatile boolean addedPauseFlagSecure;

    private LocketDisplayRefresh() {
    }

    /** Pure deterministic mode selector shared by live window hooks and JVM unit tests. */
    public static int selectBestDisplayModeId(
            int[] modeIds,
            int[] widths,
            int[] heights,
            float[] refreshRates,
            int currentWidth,
            int currentHeight,
            String targetMode
    ) {
        if (modeIds == null || widths == null || heights == null || refreshRates == null) {
            return 0;
        }
        int len = Math.min(Math.min(modeIds.length, widths.length), Math.min(heights.length, refreshRates.length));
        if (len <= 0) {
            return 0;
        }
        float ceilingHz;
        if (MODE_60.equals(targetMode)) {
            ceilingHz = 61.5f;
        } else if (MODE_90.equals(targetMode)) {
            ceilingHz = 91.5f;
        } else {
            ceilingHz = Float.MAX_VALUE;
        }

        int bestId = 0;
        float bestHz = -1f;
        for (int i = 0; i < len; i++) {
            if (currentWidth > 0 && currentHeight > 0
                    && (widths[i] != currentWidth || heights[i] != currentHeight)) {
                continue;
            }
            float hz = refreshRates[i];
            if (hz <= ceilingHz && hz > bestHz) {
                bestHz = hz;
                bestId = modeIds[i];
            }
        }
        // If a cap mode (e.g. 60Hz/90Hz) had no mode <= ceiling, pick the lowest matching mode.
        if (bestId == 0) {
            float lowestHz = Float.MAX_VALUE;
            for (int i = 0; i < len; i++) {
                if (currentWidth > 0 && currentHeight > 0
                        && (widths[i] != currentWidth || heights[i] != currentHeight)) {
                    continue;
                }
                if (refreshRates[i] < lowestHz) {
                    lowestHz = refreshRates[i];
                    bestId = modeIds[i];
                }
            }
        }
        return bestId;
    }

    /** Applies (or resets) the preferred display refresh rate on {@code activity}'s window. */
    public static void applyRefreshRate(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        if (!LocketPatchesSettings.isApplied(LocketPatchFeature.HIGH_REFRESH_RATE)) {
            return;
        }
        try {
            Window window = activity.getWindow();
            if (window == null) {
                return;
            }
            WindowManager.LayoutParams lp = window.getAttributes();
            if (lp == null) {
                return;
            }
            if (!LocketPatchesSettings.isActive(LocketPatchFeature.HIGH_REFRESH_RATE)) {
                if (lp.preferredDisplayModeId != 0 || lp.preferredRefreshRate != 0f) {
                    lp.preferredDisplayModeId = 0;
                    lp.preferredRefreshRate = 0f;
                    window.setAttributes(lp);
                    LocketPatchesLogger.debug("DisplayRefresh", "Restored stock display refresh rate");
                }
                return;
            }

            Display display = resolveDisplay(activity);
            if (display == null) {
                return;
            }
            Display.Mode active = display.getMode();
            Display.Mode[] supported = display.getSupportedModes();
            if (supported == null || supported.length == 0) {
                return;
            }
            int[] ids = new int[supported.length];
            int[] widths = new int[supported.length];
            int[] heights = new int[supported.length];
            float[] rates = new float[supported.length];
            for (int i = 0; i < supported.length; i++) {
                ids[i] = supported[i].getModeId();
                widths[i] = supported[i].getPhysicalWidth();
                heights[i] = supported[i].getPhysicalHeight();
                rates[i] = supported[i].getRefreshRate();
            }
            String modePref = LocketPatchesSettings.getOptionString(LocketPatchOption.DISPLAY_REFRESH_MODE);
            int curW = active != null ? active.getPhysicalWidth() : 0;
            int curH = active != null ? active.getPhysicalHeight() : 0;
            int targetModeId = selectBestDisplayModeId(ids, widths, heights, rates, curW, curH, modePref);

            float targetHz = 0f;
            for (int i = 0; i < ids.length; i++) {
                if (ids[i] == targetModeId) {
                    targetHz = rates[i];
                    break;
                }
            }
            if (targetModeId != 0
                    && (lp.preferredDisplayModeId != targetModeId || lp.preferredRefreshRate != targetHz)) {
                lp.preferredDisplayModeId = targetModeId;
                lp.preferredRefreshRate = targetHz;
                window.setAttributes(lp);
                LocketPatchesLogger.info("DisplayRefresh",
                        "Requested display modeId=" + targetModeId + " (" + Math.round(targetHz) + "Hz, pref=" + modePref + ")");
            }
        } catch (Throwable ex) {
            LocketPatchesLogger.warn("DisplayRefresh", "Failed applying refresh rate: " + ex.getMessage());
        }
    }

    /** Applies standalone Recents Privacy Shield state on resume or live toggle change. */
    public static void applyRecentsPrivacy(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        if (!LocketPatchesSettings.isApplied(LocketPatchFeature.RECENTS_PRIVACY_SHIELD)) {
            return;
        }
        boolean active = LocketPatchesSettings.isActive(LocketPatchFeature.RECENTS_PRIVACY_SHIELD);
        if (Build.VERSION.SDK_INT >= 33) {
            invokeSetRecentsScreenshotEnabled(activity, !active);
            return;
        }
        // API 26-32: clear pause-time FLAG_SECURE on resume if we added it and neither AppLock nor PanicShield holds it.
        if (addedPauseFlagSecure && !LocketAppLock.isLocked() && !LocketPanicShield.isShieldActive()) {
            addedPauseFlagSecure = false;
            try {
                Window window = activity.getWindow();
                if (window != null) {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
                }
            } catch (RuntimeException ignored) {
                // Ignore window teardown races.
            }
        }
    }

    /** Clears FLAG_SECURE while Locket is active when screenshot unblock is enabled and no lock shield holds it. */
    public static void applyScreenshotPrivacy(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        if (!LocketPatchesSettings.isApplied(LocketPatchFeature.SCREENSHOT_PRIVACY_UNBLOCK)
                || !LocketPatchesSettings.isActive(LocketPatchFeature.SCREENSHOT_PRIVACY_UNBLOCK)) {
            return;
        }
        if (LocketAppLock.isLocked() || LocketPanicShield.isShieldActive()) {
            return;
        }
        try {
            Window window = activity.getWindow();
            if (window != null) {
                window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
            }
        } catch (RuntimeException ignored) {
            // Ignore window teardown races.
        }
    }

    /** Pause-time fallback for API 26-32 where {@code setRecentsScreenshotEnabled} does not exist. */
    public static void onActivityPaused(Activity activity) {
        if (activity == null || Build.VERSION.SDK_INT >= 33 || LocketResultActivity.isInFlightOrRecentlyCompleted()) {
            return;
        }
        if (!LocketPatchesSettings.isApplied(LocketPatchFeature.RECENTS_PRIVACY_SHIELD)
                || !LocketPatchesSettings.isActive(LocketPatchFeature.RECENTS_PRIVACY_SHIELD)) {
            return;
        }
        try {
            Window window = activity.getWindow();
            if (window != null) {
                WindowManager.LayoutParams attrs = window.getAttributes();
                boolean alreadySecure = attrs != null
                        && (attrs.flags & WindowManager.LayoutParams.FLAG_SECURE) != 0;
                if (!alreadySecure) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
                    addedPauseFlagSecure = true;
                }
            }
        } catch (RuntimeException ignored) {
            // Best-effort pause shield.
        }
    }

    /** Resets pause-time FLAG_SECURE ownership state when the host Activity is destroyed. */
    public static void onActivityDestroyed(Activity activity) {
        if (activity != null) {
            addedPauseFlagSecure = false;
        }
    }

    public static void onCropActivityCreate(Activity activity) {
        if (activity == null) {
            return;
        }
        boolean hq = (LocketPatchesSettings.isApplied(LocketPatchFeature.NO_CROP_GALLERY_FIT)
                && LocketPatchesSettings.isActive(LocketPatchFeature.NO_CROP_GALLERY_FIT))
                || (LocketPatchesSettings.isApplied(LocketPatchFeature.HIGH_QUALITY_MEDIA)
                && LocketPatchesSettings.isActive(LocketPatchFeature.HIGH_QUALITY_MEDIA));
        if (!hq) {
            return;
        }
        Intent intent = activity.getIntent();
        if (intent != null) {
            intent.putExtra("com.yalantis.ucrop.CompressionQuality", 95);
            intent.putExtra("quality", 95);
        }
    }

    private static void invokeSetRecentsScreenshotEnabled(Activity activity, boolean enabled) {
        try {
            if (!recentsMethodLookedUp) {
                recentsMethodLookedUp = true;
                setRecentsScreenshotEnabledMethod = Activity.class.getMethod(
                        "setRecentsScreenshotEnabled", boolean.class);
            }
            Method m = setRecentsScreenshotEnabledMethod;
            if (m != null) {
                m.invoke(activity, Boolean.valueOf(enabled));
                LocketPatchesLogger.debug("RecentsPrivacy", "setRecentsScreenshotEnabled(" + enabled + ")");
            }
        } catch (Throwable ex) {
            LocketPatchesLogger.warn("RecentsPrivacy", "setRecentsScreenshotEnabled failed: " + ex.getMessage());
        }
    }

    private static final class Api30Display {
        static Display getDisplay(Activity activity) {
            return activity.getDisplay();
        }
    }

    @SuppressWarnings("deprecation")
    private static Display resolveDisplay(Activity activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Display d = Api30Display.getDisplay(activity);
            if (d != null) {
                return d;
            }
        }
        WindowManager wm = activity.getWindowManager();
        return wm != null ? wm.getDefaultDisplay() : null;
    }
}
