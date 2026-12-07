// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketDisplayRefresh.java
// Java / Android API 26+ / High Refresh Rate (120Hz / Max Display Mode) controller

package io.github.ryuuseiakira.locket.extension;

import android.app.Activity;
import android.os.Build;
import android.os.Looper;
import android.view.Display;
import android.view.Window;
import android.view.WindowManager;

import java.util.Locale;

/**
 * Controls live display refresh rate preferences on {@code MainActivity} when
 * {@link LocketPatchFeature#HIGH_REFRESH_RATE} is applied.
 *
 * <p>Selects the optimal {@link Display.Mode} matching the active physical resolution so Android
 * OEM skins (HyperOS, MIUI, OneUI, ColorOS) run Locket at 120Hz / max Hz instead of throttling
 * React Native surfaces to 60Hz, with optional 120Hz, 90Hz, or System default modes.
 *
 * <p>Adapted from {@code k4z3x0r/kazexor-patches} (GPL-3.0).
 */
@SuppressWarnings("unused")
public final class LocketDisplayRefresh {

    public static final String MODE_MAX = "max";
    public static final String MODE_120 = "120";
    public static final String MODE_90 = "90";
    public static final String MODE_SYSTEM = "system";

    private LocketDisplayRefresh() {
    }

    /** Pure deterministic mode normalizer shared by runtime hooks and JVM unit tests. */
    public static String normalizeMode(String raw) {
        if (raw == null) {
            return MODE_MAX;
        }
        String norm = raw.trim().toLowerCase(Locale.US);
        if (MODE_SYSTEM.equals(norm)) {
            return MODE_SYSTEM;
        }
        if (MODE_120.equals(norm) || "hz120".equals(norm)) {
            return MODE_120;
        }
        if (MODE_90.equals(norm) || "hz90".equals(norm)) {
            return MODE_90;
        }
        return MODE_MAX;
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
        String mode = normalizeMode(targetMode);
        if (MODE_SYSTEM.equals(mode)) {
            return 0;
        }
        if (modeIds == null || widths == null || heights == null || refreshRates == null) {
            return 0;
        }
        int len = Math.min(Math.min(modeIds.length, widths.length), Math.min(heights.length, refreshRates.length));
        if (len <= 0) {
            return 0;
        }
        float ceilingHz;
        if (MODE_90.equals(mode)) {
            ceilingHz = 91.5f;
        } else if (MODE_120.equals(mode)) {
            ceilingHz = 121.5f;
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
        // If a cap mode (e.g. 90Hz/120Hz) had no mode <= ceiling, pick the lowest matching mode.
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
    public static void applyTo(Activity activity) {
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
            String modePref = normalizeMode(
                    LocketPatchesSettings.getOptionString(LocketPatchOption.HIGH_REFRESH_RATE_MODE));
            if (!LocketPatchesSettings.isActive(LocketPatchFeature.HIGH_REFRESH_RATE)
                    || MODE_SYSTEM.equals(modePref)) {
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
            int curW = active != null ? active.getPhysicalWidth() : 0;
            int curH = active != null ? active.getPhysicalHeight() : 0;
            int targetModeId = selectBestDisplayModeId(ids, widths, heights, rates, curW, curH, modePref);

            if (targetModeId == 0) {
                if (lp.preferredDisplayModeId != 0 || lp.preferredRefreshRate != 0f) {
                    lp.preferredDisplayModeId = 0;
                    lp.preferredRefreshRate = 0f;
                    window.setAttributes(lp);
                    LocketPatchesLogger.debug("DisplayRefresh", "Reset display refresh preference (no matching mode)");
                }
                return;
            }

            float targetHz = 0f;
            for (int i = 0; i < ids.length; i++) {
                if (ids[i] == targetModeId) {
                    targetHz = rates[i];
                    break;
                }
            }
            if (lp.preferredDisplayModeId != targetModeId || lp.preferredRefreshRate != targetHz) {
                lp.preferredDisplayModeId = targetModeId;
                lp.preferredRefreshRate = targetHz;
                window.setAttributes(lp);
                LocketPatchesLogger.info("DisplayRefresh",
                        "Requested display modeId=" + targetModeId
                                + " (" + Math.round(targetHz) + "Hz, pref=" + modePref + ")");
            }
        } catch (Throwable ex) {
            LocketPatchesLogger.warn("DisplayRefresh", "Failed applying refresh rate: " + ex.getMessage());
        }
    }

    /** Alias for {@link #applyTo(Activity)}. */
    public static void applyRefreshRate(Activity activity) {
        applyTo(activity);
    }

    /** Re-applies the configured display refresh rate live on the currently resumed host activity. */
    public static void refreshActiveActivity() {
        final Activity activity = LocketLifecycle.getResumedActivity();
        if (activity == null) {
            return;
        }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            applyTo(activity);
        } else {
            activity.runOnUiThread(() -> applyTo(activity));
        }
    }

    @SuppressWarnings("deprecation")
    private static Display resolveDisplay(Activity activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Display d = activity.getDisplay();
            if (d != null) {
                return d;
            }
        }
        WindowManager wm = activity.getWindowManager();
        return wm != null ? wm.getDefaultDisplay() : null;
    }
}
