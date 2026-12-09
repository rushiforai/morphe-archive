package app.zaxor.extension.maps;

/**
 * Runtime gates for native Google Maps 26.47.00 UI & Navigation unlocks:
 * - Always show map scale bar (bypass ScalebarView fade-out)
 * - Hide Live View / Lens AR camera button in search bar
 * - Unlock native Speed Limits setting in Navigation Settings
 * - Unlock 3D Buildings during Turn-by-Turn Navigation
 */
public final class MapsMapUiTweaks {
    private MapsMapUiTweaks() {}

    public static boolean shouldAlwaysShowScalebar() {
        if (!ZaxorMapsPrefs.alwaysScalebarPatched() || ZaxorMapsPrefs.isMasterPaused() || !ZaxorMapsPrefs.ALWAYS_SCALEBAR) {
            return false;
        }
        ZaxorMapsPrefs.recordHit("scalebar.always");
        return true;
    }

    public static boolean overrideScalebarAlways(boolean stockAlways) {
        if (shouldAlwaysShowScalebar()) return true;
        return stockAlways;
    }

    public static boolean shouldHideLiveViewButton() {
        if (!ZaxorMapsPrefs.hideLiveViewPatched() || ZaxorMapsPrefs.isMasterPaused() || !ZaxorMapsPrefs.HIDE_LIVE_VIEW) {
            return false;
        }
        ZaxorMapsPrefs.recordHit("live_view.hidden");
        return true;
    }

    public static boolean overrideSpeedLimitsEverShown(boolean stockValue) {
        if (ZaxorMapsPrefs.unlockSpeedLimitsPatched() && !ZaxorMapsPrefs.isMasterPaused() && ZaxorMapsPrefs.UNLOCK_SPEED_LIMITS) {
            ZaxorMapsPrefs.recordHit("speed_limits.unlocked");
            return true;
        }
        return stockValue;
    }

    public static boolean override3dNavBuildingsFlag(boolean stockValue) {
        if (ZaxorMapsPrefs.unlock3dNavPatched() && !ZaxorMapsPrefs.isMasterPaused() && ZaxorMapsPrefs.UNLOCK_3D_NAV) {
            ZaxorMapsPrefs.recordHit("nav_3d_buildings.unlocked");
            return true;
        }
        return stockValue;
    }

    /** Clamps custom UI font scale percentage (0 = Auto/System, or 75..160; UI presets offer 85..145). */
    public static int clampFontScalePct(int pct) {
        if (pct <= 0) return 0;
        if (pct < 75) return 75;
        if (pct > 160) return 160;
        return pct;
    }

    /** Returns custom fontScale float (> 0) or 0f when Auto / paused / unpatched. */
    public static float effectiveFontScale() {
        if (!ZaxorMapsPrefs.fontScalePatched() || ZaxorMapsPrefs.isMasterPaused()) return 0f;
        int pct = clampFontScalePct(ZaxorMapsPrefs.FONT_SCALE_PCT);
        if (pct <= 0) return 0f;
        ZaxorMapsPrefs.recordHit("font_scale.applied");
        return pct / 100f;
    }

    /** Clamps custom UI display density scale percentage (0 = Auto, or 80..125). */
    public static int clampDensityScalePct(int pct) {
        if (pct <= 0) return 0;
        if (pct < 80) return 80;
        if (pct > 125) return 125;
        return pct;
    }

    /** Pure-Java DPI scaling helper (returns scaled densityDpi clamped to 120..800, or 0 for Auto/100%). */
    public static int scaleDensityDpi(int baseDpi, int rawPct) {
        if (baseDpi <= 0) return 0;
        int pct = clampDensityScalePct(rawPct);
        if (pct <= 0 || pct == 100) return 0;
        int scaled = Math.round(baseDpi * (pct / 100f));
        if (scaled < 120) scaled = 120;
        if (scaled > 800) scaled = 800;
        return scaled;
    }

    /** Computes scaled Configuration.densityDpi (> 0) or 0 when Auto / paused / unpatched. */
    public static int effectiveDensityDpi(int baseDpi) {
        if (baseDpi <= 0 || !ZaxorMapsPrefs.customDensityPatched() || ZaxorMapsPrefs.isMasterPaused()) return 0;
        int scaled = scaleDensityDpi(baseDpi, ZaxorMapsPrefs.DENSITY_SCALE_PCT);
        if (scaled <= 0) return 0;
        ZaxorMapsPrefs.recordHit("display_density.applied");
        return scaled;
    }

    public static boolean shouldHideWatermark() {
        if (!ZaxorMapsPrefs.hideWatermarkPatched() || ZaxorMapsPrefs.isMasterPaused() || !ZaxorMapsPrefs.HIDE_WATERMARK) {
            return false;
        }
        ZaxorMapsPrefs.recordHit("watermark.hidden");
        return true;
    }

    public static boolean filterWatermarkVisible(boolean stockVisible) {
        if (shouldHideWatermark()) return false;
        return stockVisible;
    }

    private static final Object NO_PENDING_WATERMARK = new Object();
    private static final ThreadLocal<java.util.ArrayDeque<Object>> PENDING_WATERMARK_VIEWS =
            new ThreadLocal<java.util.ArrayDeque<Object>>() {
                @Override
                protected java.util.ArrayDeque<Object> initialValue() {
                    return new java.util.ArrayDeque<>(2);
                }
            };

    /** Captures watermarkView at method entry before D8/R8 reuses parameter register p0. */
    public static void pushPendingWatermarkView(android.view.View watermarkView) {
        java.util.ArrayDeque<Object> stack = PENDING_WATERMARK_VIEWS.get();
        if (stack != null) {
            if (stack.size() >= 8) {
                stack.pollFirst();
            }
            stack.addLast(watermarkView != null ? watermarkView : NO_PENDING_WATERMARK);
        }
    }

    /** Zero-arg exit hook called at every return-void label of WatermarkOverlay's visibility updater. */
    public static void applyPendingWatermarkVisibility() {
        java.util.ArrayDeque<Object> stack = PENDING_WATERMARK_VIEWS.get();
        Object entry = (stack != null && !stack.isEmpty()) ? stack.pollLast() : null;
        if (entry instanceof android.view.View) {
            applyWatermarkVisibility((android.view.View) entry);
        }
    }

    /** Straight-line helper called from WatermarkOverlay visibility updater at every return-void label. */
    public static void applyWatermarkVisibility(android.view.View watermarkView) {
        if (watermarkView != null && shouldHideWatermark()) {
            watermarkView.setVisibility(android.view.View.GONE);
        }
    }

    public static boolean shouldDisableVideoAutoplay() {
        if (!ZaxorMapsPrefs.disableVideoAutoplayPatched() || ZaxorMapsPrefs.isMasterPaused() || !ZaxorMapsPrefs.DISABLE_VIDEO_AUTOPLAY) {
            return false;
        }
        ZaxorMapsPrefs.recordHit("video_autoplay.blocked");
        return true;
    }

    public static boolean shouldDisableSurveys() {
        if (!ZaxorMapsPrefs.disableSurveysPatched() || ZaxorMapsPrefs.isMasterPaused() || !ZaxorMapsPrefs.DISABLE_SURVEYS) {
            return false;
        }
        ZaxorMapsPrefs.recordHit("surveys.disabled");
        return true;
    }

    public static boolean shouldDisableShakeFeedback() {
        if (!ZaxorMapsPrefs.disableSurveysPatched() || ZaxorMapsPrefs.isMasterPaused() || !ZaxorMapsPrefs.DISABLE_SURVEYS) {
            return false;
        }
        ZaxorMapsPrefs.recordHit("shake_feedback.disabled");
        return true;
    }

    public static boolean filterShakeFeedbackEnabled(boolean stockEnabled) {
        if (shouldDisableShakeFeedback()) return false;
        return stockEnabled;
    }

    public static boolean overrideOfflineWifiOnly(boolean stockWifiOnly) {
        if (ZaxorMapsPrefs.allowOfflineMobileDataPatched() && !ZaxorMapsPrefs.isMasterPaused() && ZaxorMapsPrefs.ALLOW_OFFLINE_MOBILE) {
            ZaxorMapsPrefs.recordHit("offline_mobile.allowed");
            return false;
        }
        return stockWifiOnly;
    }

    public static boolean overrideSpeedCamAlertsUnlocked(boolean stockVal) {
        if (ZaxorMapsPrefs.unlockSpeedCamAlertsPatched() && !ZaxorMapsPrefs.isMasterPaused() && ZaxorMapsPrefs.UNLOCK_SPEED_CAM_ALERTS) {
            ZaxorMapsPrefs.recordHit("speed_cam_alerts.unlocked");
            return true;
        }
        return stockVal;
    }

    public static boolean shouldHideAskMaps() {
        if (!ZaxorMapsPrefs.hideAskMapsPatched() || ZaxorMapsPrefs.isMasterPaused() || !ZaxorMapsPrefs.HIDE_ASK_MAPS) {
            return false;
        }
        ZaxorMapsPrefs.recordHit("ask_maps.hidden");
        return true;
    }
}
