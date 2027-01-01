package com.zboard.extension.theme;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.PowerManager;
import android.os.UserManager;
import android.provider.Settings;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Direct-Boot-safe settings store for Z-Board Gboard UI & Motion.
 * Exposes immutable Config snapshots so per-frame draw hooks never touch SharedPreferences locks.
 */
public final class ZBoardPrefs {
    public static final String PREFS_NAME = "zboard_gboard_prefs";

    public static final int TIER_FULL = 0;
    public static final int TIER_BALANCED = 1;
    public static final int TIER_SOLID = 2;

    public static final int THEME_AUTO = 0;
    public static final int THEME_DARK = 1;
    public static final int THEME_LIGHT = 2;

    public static final int ACCENT_MONET = 0;
    public static final int ACCENT_COUI_BLUE = 1;
    public static final int ACCENT_ROSE_PINK = 2;
    public static final int ACCENT_EMERALD = 3;
    public static final int ACCENT_AMBER = 4;
    public static final int ACCENT_CUSTOM = 5;
    public static final int ACCENT_MATCH_KEYS = 6;

    public static final int SPRING_SUBTLE = 0;
    public static final int SPRING_NORMAL = 1;
    public static final int SPRING_BOUNCY = 2;

    public static final int POPUP_GLASS = 0;
    public static final int POPUP_STOCK = 1;

    public static final String KEY_ENABLED = "enabled";
    public static final String KEY_VISUAL_TIER = "visual_tier";
    public static final String KEY_THEME_MODE = "theme_mode";
    public static final String KEY_BLUR_RADIUS = "blur_radius_px";
    public static final String KEY_PANEL_OPACITY = "panel_opacity";
    public static final String KEY_KEY_OPACITY = "key_opacity";
    public static final String KEY_PANEL_CORNER_DP = "panel_corner_dp";
    public static final String KEY_KEY_CORNER_DP = "key_corner_dp";
    public static final String KEY_CONTOUR_ENABLED = "contour_enabled";
    public static final String KEY_CONTOUR_INTENSITY = "contour_intensity";
    public static final String KEY_PANEL_TOP_GLOW = "panel_top_glow";
    public static final String KEY_KEY_CONTOUR = "key_contour";
    public static final String KEY_ENTER_ACCENT_MODE = "enter_accent_mode";
    public static final String KEY_ENTER_CUSTOM_COLOR = "enter_custom_color";
    public static final String KEY_ENTER_MONET_BOOST = "enter_monet_boost";
    public static final String KEY_SPRING_PRESS = "spring_press_enabled";
    public static final String KEY_SPRING_STRENGTH = "spring_strength";
    public static final String KEY_SPOTLIGHT = "spotlight_enabled";
    public static final String KEY_NEIGHBOR_GLOW = "neighbor_glow_enabled";
    public static final String KEY_POPUP_MODE = "popup_mode";
    public static final String KEY_GLASS_POPUPS = "glass_popups_enabled"; // legacy key
    public static final String KEY_SEAMLESS_NAV = "seamless_nav_bar";
    public static final String KEY_OPLUS_HAPTICS = "oplus_haptics_enabled";
    public static final String KEY_RESPECT_POWER_MODE = "respect_power_mode";
    public static final String KEY_HIDE_SUB_LABELS = "hide_sub_labels";
    public static final String KEY_OPPO_ICONS = "oppo_icons_enabled";
    public static final String KEY_SPACEBAR_WAVEFORM = "spacebar_waveform_enabled";
    public static final String KEY_OPPO_FONT = "oppo_font_enabled";
    public static final String KEY_RIGHT_ALIGN_TOOLBAR = "right_align_toolbar";
    public static final String KEY_SIDE_PADDING_DP = "side_padding_dp";
    public static final String KEY_FONT_SCALE_PCT = "key_font_scale_pct";
    public static final String KEY_WRITING_TOOLS_GRADIENT = "writing_tools_gradient_enabled";
    public static final String KEY_WALLPAPER_PATH = "custom_wallpaper_path";
    public static final String KEY_WALLPAPER_BLUR = "wallpaper_blur_radius";
    public static final String KEY_WALLPAPER_OPACITY = "wallpaper_opacity";
    public static final String KEY_WALLPAPER_DIM = "wallpaper_dim";
    public static final String KEY_NEIGHBOR_GLOW_INTENSITY = "neighbor_glow_intensity";
    public static final String KEY_Z_RAMBLER_ENABLED = "z_rambler_enabled";
    public static final String KEY_Z_RAMBLER_WAVEFORM_STYLE = "z_rambler_waveform_style";
    public static final String KEY_Z_RAMBLER_AUTO_SPACE = "z_rambler_auto_space";
    public static final String KEY_Z_RAMBLER_COMPACT_BAR = "z_rambler_compact_bar";
    public static final String KEY_AI_WRITER_ENABLED = "ai_writer_enabled";
    public static final String KEY_AI_WRITER_ALL_KEYBOARDS = "ai_writer_all_keyboards";
    public static final String KEY_AI_WRITER_BACKEND = "ai_writer_backend";

    public static final int DEFAULT_BLUR_RADIUS = 56;
    public static final int DEFAULT_PANEL_OPACITY_AUTO = -1;
    public static final int DEFAULT_KEY_OPACITY_AUTO = -1;
    public static final int DEFAULT_PANEL_CORNER_DP = 28;
    public static final int DEFAULT_KEY_CORNER_DP = 11;
    public static final int DEFAULT_CONTOUR_INTENSITY = 80;
    public static final int DEFAULT_CUSTOM_ENTER_COLOR = 0xFFFF2E93;
    public static final int DEFAULT_SIDE_PADDING_DP = 5;
    public static final int DEFAULT_FONT_SCALE_PCT = 100;
    public static final int DEFAULT_WALLPAPER_BLUR = 12;
    public static final int DEFAULT_WALLPAPER_OPACITY = 75;
    public static final int DEFAULT_WALLPAPER_DIM = 25;
    public static final int DEFAULT_NEIGHBOR_GLOW_INTENSITY = 100;

    private static final AtomicInteger VERSION = new AtomicInteger(1);
    private static volatile Config cachedConfig;
    private static volatile int cachedVersion = -1;

    private ZBoardPrefs() {
    }

    public static boolean isUserUnlocked(Context context) {
        if (context == null) {
            return false;
        }
        try {
            UserManager um = context.getSystemService(UserManager.class);
            return um == null || um.isUserUnlocked();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static int version() {
        return VERSION.get();
    }

    public static void notifyChanged() {
        VERSION.incrementAndGet();
        cachedConfig = null;
        try {
            com.zboard.extension.ai.ZBoardAiWritingToolsRuntime.invalidateCache();
        } catch (Throwable ignored) {
        }
    }

    public static SharedPreferences prefs(Context context) {
        if (context == null || !isUserUnlocked(context)) {
            return null;
        }
        try {
            Context app = context.getApplicationContext();
            return (app != null ? app : context).getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static Config snapshot(Context context) {
        int currentVersion = VERSION.get();
        Config local = cachedConfig;
        if (local != null && cachedVersion == currentVersion) {
            return local;
        }
        SharedPreferences sp = prefs(context);
        if (sp == null) {
            return Config.DEFAULTS;
        }
        Config loaded = Config.from(sp, currentVersion);
        cachedConfig = loaded;
        cachedVersion = currentVersion;
        return loaded;
    }

    public static void resetDefaults(Context context) {
        SharedPreferences sp = prefs(context);
        if (sp == null) {
            return;
        }
        sp.edit().clear().commit();
        notifyChanged();
    }

    public static boolean isPowerSaveActive(Context context) {
        if (context == null) return false;
        try {
            PowerManager pm = context.getSystemService(PowerManager.class);
            return pm != null && pm.isPowerSaveMode();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean isReduceMotionActive(Context context) {
        if (context == null) return false;
        try {
            float scale = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                    ? android.animation.ValueAnimator.getDurationScale()
                    : Settings.Global.getFloat(
                            context.getContentResolver(),
                            Settings.Global.ANIMATOR_DURATION_SCALE,
                            1f);
            return scale <= 0.01f;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static final class Config {
        public static final Config DEFAULTS = new Config(
                0,
                true,
                TIER_FULL,
                THEME_AUTO,
                DEFAULT_BLUR_RADIUS,
                DEFAULT_PANEL_OPACITY_AUTO,
                DEFAULT_KEY_OPACITY_AUTO,
                DEFAULT_PANEL_CORNER_DP,
                DEFAULT_KEY_CORNER_DP,
                true,
                DEFAULT_CONTOUR_INTENSITY,
                true,
                true,
                ACCENT_MONET,
                DEFAULT_CUSTOM_ENTER_COLOR,
                true,
                true,
                SPRING_NORMAL,
                true,
                true,
                POPUP_GLASS,
                true,
                false,
                true,
                true,
                true,
                true,
                true,
                true,
                DEFAULT_SIDE_PADDING_DP,
                DEFAULT_FONT_SCALE_PCT,
                true,
                "",
                DEFAULT_WALLPAPER_BLUR,
                DEFAULT_WALLPAPER_OPACITY,
                DEFAULT_WALLPAPER_DIM,
                DEFAULT_NEIGHBOR_GLOW_INTENSITY,
                true,
                0,
                true,
                true,
                true,
                true,
                0
        );

        public final int version;
        public final boolean enabled;
        public final int visualTier;
        public final int themeMode;
        public final int blurRadiusPx;
        public final int panelOpacity;
        public final int keyOpacity;
        public final int panelCornerDp;
        public final int keyCornerDp;
        public final boolean contourEnabled;
        public final int contourIntensity;
        public final boolean panelTopGlowEnabled;
        public final boolean keyContourEnabled;
        public final int enterAccentMode;
        public final int enterCustomColor;
        public final boolean enterMonetBoost;
        public final boolean springPressEnabled;
        public final int springStrength;
        public final boolean spotlightEnabled;
        public final boolean neighborGlowEnabled;
        public final int popupMode;
        public final boolean seamlessNavBar;
        public final boolean oplusHapticsEnabled;
        public final boolean respectPowerMode;
        public final boolean hideSubLabels;
        public final boolean oppoIconsEnabled;
        public final boolean spacebarWaveformEnabled;
        public final boolean oppoFontEnabled;
        public final boolean rightAlignToolbar;
        public final int sidePaddingDp;
        public final int keyFontScalePct;
        public final boolean writingToolsGradientEnabled;
        public final String wallpaperPath;
        public final int wallpaperBlurRadius;
        public final int wallpaperOpacity;
        public final int wallpaperDim;
        public final int neighborGlowIntensity;
        public final boolean zRamblerEnabled;
        public final int zRamblerWaveformStyle;
        public final boolean zRamblerAutoSpace;
        public final boolean zRamblerCompactBar;
        public final boolean aiWriterEnabled;
        public final boolean aiWriterAllKeyboards;
        public final int aiWriterBackend;

        public Config(
                int version,
                boolean enabled,
                int visualTier,
                int themeMode,
                int blurRadiusPx,
                int panelOpacity,
                int keyOpacity,
                int panelCornerDp,
                int keyCornerDp,
                boolean contourEnabled,
                int contourIntensity,
                boolean panelTopGlowEnabled,
                boolean keyContourEnabled,
                int enterAccentMode,
                int enterCustomColor,
                boolean enterMonetBoost,
                boolean springPressEnabled,
                int springStrength,
                boolean spotlightEnabled,
                boolean neighborGlowEnabled,
                int popupMode,
                boolean seamlessNavBar,
                boolean oplusHapticsEnabled,
                boolean respectPowerMode,
                boolean hideSubLabels,
                boolean oppoIconsEnabled,
                boolean spacebarWaveformEnabled,
                boolean oppoFontEnabled,
                boolean rightAlignToolbar,
                int sidePaddingDp,
                int keyFontScalePct,
                boolean writingToolsGradientEnabled,
                String wallpaperPath,
                int wallpaperBlurRadius,
                int wallpaperOpacity,
                int wallpaperDim,
                int neighborGlowIntensity,
                boolean zRamblerEnabled,
                int zRamblerWaveformStyle,
                boolean zRamblerAutoSpace,
                boolean zRamblerCompactBar,
                boolean aiWriterEnabled,
                boolean aiWriterAllKeyboards,
                int aiWriterBackend) {
            this.version = version;
            this.enabled = enabled;
            this.visualTier = visualTier;
            this.themeMode = themeMode;
            this.blurRadiusPx = blurRadiusPx;
            this.panelOpacity = panelOpacity;
            this.keyOpacity = keyOpacity;
            this.panelCornerDp = panelCornerDp;
            this.keyCornerDp = keyCornerDp;
            this.contourEnabled = contourEnabled;
            this.contourIntensity = contourIntensity;
            this.panelTopGlowEnabled = panelTopGlowEnabled;
            this.keyContourEnabled = keyContourEnabled;
            this.enterAccentMode = enterAccentMode;
            this.enterCustomColor = enterCustomColor;
            this.enterMonetBoost = enterMonetBoost;
            this.springPressEnabled = springPressEnabled;
            this.springStrength = springStrength;
            this.spotlightEnabled = spotlightEnabled;
            this.neighborGlowEnabled = neighborGlowEnabled;
            this.popupMode = popupMode;
            this.seamlessNavBar = seamlessNavBar;
            this.oplusHapticsEnabled = oplusHapticsEnabled;
            this.respectPowerMode = respectPowerMode;
            this.hideSubLabels = hideSubLabels;
            this.oppoIconsEnabled = oppoIconsEnabled;
            this.spacebarWaveformEnabled = spacebarWaveformEnabled;
            this.oppoFontEnabled = oppoFontEnabled;
            this.rightAlignToolbar = rightAlignToolbar;
            this.sidePaddingDp = sidePaddingDp;
            this.keyFontScalePct = keyFontScalePct;
            this.writingToolsGradientEnabled = writingToolsGradientEnabled;
            this.wallpaperPath = wallpaperPath != null ? wallpaperPath : "";
            this.wallpaperBlurRadius = wallpaperBlurRadius;
            this.wallpaperOpacity = wallpaperOpacity;
            this.wallpaperDim = wallpaperDim;
            this.neighborGlowIntensity = neighborGlowIntensity;
            this.zRamblerEnabled = zRamblerEnabled;
            this.zRamblerWaveformStyle = zRamblerWaveformStyle;
            this.zRamblerAutoSpace = zRamblerAutoSpace;
            this.zRamblerCompactBar = zRamblerCompactBar;
            this.aiWriterEnabled = aiWriterEnabled;
            this.aiWriterAllKeyboards = aiWriterAllKeyboards;
            this.aiWriterBackend = aiWriterBackend;
        }

        public static Config from(SharedPreferences sp, int version) {
            int resolvedPopupMode;
            if (sp.contains(KEY_POPUP_MODE)) {
                int raw = safeInt(sp, KEY_POPUP_MODE, POPUP_GLASS);
                resolvedPopupMode = raw == POPUP_STOCK ? POPUP_STOCK : POPUP_GLASS;
            } else {
                resolvedPopupMode = safeBool(sp, KEY_GLASS_POPUPS, true) ? POPUP_GLASS : POPUP_STOCK;
            }
            return new Config(
                    version,
                    safeBool(sp, KEY_ENABLED, true),
                    clamp(safeInt(sp, KEY_VISUAL_TIER, TIER_FULL), TIER_FULL, TIER_SOLID),
                    clamp(safeInt(sp, KEY_THEME_MODE, THEME_AUTO), THEME_AUTO, THEME_LIGHT),
                    clamp(safeInt(sp, KEY_BLUR_RADIUS, DEFAULT_BLUR_RADIUS), 0, 120),
                    clampAutoOrRange(safeInt(sp, KEY_PANEL_OPACITY, DEFAULT_PANEL_OPACITY_AUTO), 10, 100),
                    clampAutoOrRange(safeInt(sp, KEY_KEY_OPACITY, DEFAULT_KEY_OPACITY_AUTO), 5, 100),
                    clamp(safeInt(sp, KEY_PANEL_CORNER_DP, DEFAULT_PANEL_CORNER_DP), 0, 36),
                    clamp(safeInt(sp, KEY_KEY_CORNER_DP, DEFAULT_KEY_CORNER_DP), 4, 18),
                    safeBool(sp, KEY_CONTOUR_ENABLED, true),
                    clamp(safeInt(sp, KEY_CONTOUR_INTENSITY, DEFAULT_CONTOUR_INTENSITY), 0, 100),
                    safeBool(sp, KEY_PANEL_TOP_GLOW, true),
                    safeBool(sp, KEY_KEY_CONTOUR, true),
                    clamp(safeInt(sp, KEY_ENTER_ACCENT_MODE, ACCENT_MONET), ACCENT_MONET, ACCENT_MATCH_KEYS),
                    safeInt(sp, KEY_ENTER_CUSTOM_COLOR, DEFAULT_CUSTOM_ENTER_COLOR) | 0xFF000000,
                    safeBool(sp, KEY_ENTER_MONET_BOOST, true),
                    safeBool(sp, KEY_SPRING_PRESS, true),
                    clamp(safeInt(sp, KEY_SPRING_STRENGTH, SPRING_NORMAL), SPRING_SUBTLE, SPRING_BOUNCY),
                    safeBool(sp, KEY_SPOTLIGHT, true),
                    safeBool(sp, KEY_NEIGHBOR_GLOW, true),
                    resolvedPopupMode,
                    safeBool(sp, KEY_SEAMLESS_NAV, true),
                    safeBool(sp, KEY_OPLUS_HAPTICS, false),
                    safeBool(sp, KEY_RESPECT_POWER_MODE, true),
                    safeBool(sp, KEY_HIDE_SUB_LABELS, true),
                    safeBool(sp, KEY_OPPO_ICONS, true),
                    safeBool(sp, KEY_SPACEBAR_WAVEFORM, true),
                    safeBool(sp, KEY_OPPO_FONT, true),
                    safeBool(sp, KEY_RIGHT_ALIGN_TOOLBAR, true),
                    clamp(safeInt(sp, KEY_SIDE_PADDING_DP, DEFAULT_SIDE_PADDING_DP), 0, 24),
                    clamp(safeInt(sp, KEY_FONT_SCALE_PCT, DEFAULT_FONT_SCALE_PCT), 80, 130),
                    safeBool(sp, KEY_WRITING_TOOLS_GRADIENT, true),
                    safeString(sp, KEY_WALLPAPER_PATH, ""),
                    clamp(safeInt(sp, KEY_WALLPAPER_BLUR, DEFAULT_WALLPAPER_BLUR), 0, 25),
                    clamp(safeInt(sp, KEY_WALLPAPER_OPACITY, DEFAULT_WALLPAPER_OPACITY), 0, 100),
                    clamp(safeInt(sp, KEY_WALLPAPER_DIM, DEFAULT_WALLPAPER_DIM), 0, 80),
                    clamp(safeInt(sp, KEY_NEIGHBOR_GLOW_INTENSITY, DEFAULT_NEIGHBOR_GLOW_INTENSITY), 10, 200),
                    safeBool(sp, KEY_Z_RAMBLER_ENABLED, true),
                    clamp(safeInt(sp, KEY_Z_RAMBLER_WAVEFORM_STYLE, 0), 0, 3),
                    safeBool(sp, KEY_Z_RAMBLER_AUTO_SPACE, true),
                    safeBool(sp, KEY_Z_RAMBLER_COMPACT_BAR, true),
                    safeBool(sp, KEY_AI_WRITER_ENABLED, true),
                    safeBool(sp, KEY_AI_WRITER_ALL_KEYBOARDS, true),
                    clamp(safeInt(sp, KEY_AI_WRITER_BACKEND, 0), 0, 2)
            );
        }

        private static boolean safeBool(SharedPreferences sp, String key, boolean fallback) {
            try { return sp.getBoolean(key, fallback); } catch (Throwable ignored) { return fallback; }
        }

        private static int safeInt(SharedPreferences sp, String key, int fallback) {
            try { return sp.getInt(key, fallback); } catch (Throwable ignored) { return fallback; }
        }

        private static String safeString(SharedPreferences sp, String key, String fallback) {
            try {
                String v = sp.getString(key, fallback);
                return v != null ? v : fallback;
            } catch (Throwable ignored) {
                return fallback;
            }
        }

        public boolean hasCustomWallpaper() {
            return wallpaperPath != null && !wallpaperPath.isEmpty() && wallpaperOpacity > 0;
        }

        public int effectiveTier(Context context) {
            if (respectPowerMode && isPowerSaveActive(context)) {
                return TIER_SOLID;
            }
            return visualTier;
        }

        public boolean effectiveSpotlight(Context context) {
            return enabled
                    && spotlightEnabled
                    && effectiveTier(context) == TIER_FULL
                    && (!respectPowerMode || !isReduceMotionActive(context));
        }

        public boolean effectiveNeighborGlow(Context context) {
            return enabled
                    && neighborGlowEnabled
                    && effectiveTier(context) == TIER_FULL
                    && (!respectPowerMode || !isReduceMotionActive(context));
        }

        public boolean effectiveSpring(Context context) {
            return enabled
                    && springPressEnabled
                    && effectiveTier(context) != TIER_SOLID
                    && (!respectPowerMode || !isReduceMotionActive(context));
        }

        public boolean effectiveBlur(Context context) {
            return enabled && blurRadiusPx > 0 && effectiveTier(context) != TIER_SOLID;
        }

        public float contourScale() {
            return contourEnabled ? (contourIntensity / 100f) : 0f;
        }

        private static int clamp(int value, int min, int max) {
            return Math.max(min, Math.min(max, value));
        }

        private static int clampAutoOrRange(int value, int min, int max) {
            return value < 0 ? -1 : clamp(value, min, max);
        }
    }
}
