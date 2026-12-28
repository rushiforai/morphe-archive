package dev.coloros17.gboard.extension.theme;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.PowerManager;
import android.os.UserManager;
import android.provider.Settings;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Direct-Boot-safe settings store for ColorOS 17 Gboard UI & Motion.
 * Exposes immutable Config snapshots so per-frame draw hooks never touch SharedPreferences locks.
 */
public final class ColorOs17Prefs {
    public static final String PREFS_NAME = "coloros17_gboard_prefs";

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
    public static final String KEY_CLIPBOARD_LIMIT_ENABLED = "aqua_clipboard_limit_enabled";
    public static final String KEY_CLIPBOARD_CHAR_LIMIT = "aqua_clipboard_char_limit";
    public static final String KEY_CLIPBOARD_ENHANCE_ENABLED = "aqua_clipboard_enhance_enabled";
    public static final String KEY_CLIPBOARD_PREVIEW_LINES = "aqua_clipboard_preview_lines";
    public static final String KEY_CLIPBOARD_RETENTION_HOURS = "aqua_clipboard_retention_hours";
    public static final String KEY_CUSTOM_THEME_ENABLED = "aqua_custom_theme_enabled";

    public static final int DEFAULT_BLUR_RADIUS = 56;
    public static final int DEFAULT_PANEL_OPACITY_AUTO = -1;
    public static final int DEFAULT_KEY_OPACITY_AUTO = -1;
    public static final int DEFAULT_PANEL_CORNER_DP = 28;
    public static final int DEFAULT_KEY_CORNER_DP = 11;
    public static final int DEFAULT_CONTOUR_INTENSITY = 80;
    public static final int DEFAULT_CUSTOM_ENTER_COLOR = 0xFFFF2E93;
    public static final int DEFAULT_SIDE_PADDING_DP = 5;
    public static final int DEFAULT_FONT_SCALE_PCT = 100;
    public static final int DEFAULT_CLIPBOARD_CHAR_LIMIT = 20000;
    public static final int DEFAULT_CLIPBOARD_PREVIEW_LINES = 8;
    public static final int DEFAULT_CLIPBOARD_RETENTION_HOURS = 24;

    private static final AtomicInteger VERSION = new AtomicInteger(1);
    private static volatile Config cachedConfig;
    private static volatile int cachedVersion = -1;

    private ColorOs17Prefs() {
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
            dev.coloros17.gboard.extension.runtime.ColorOs17KeyboardRuntime.onConfigChanged();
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
                false,
                DEFAULT_CLIPBOARD_CHAR_LIMIT,
                false,
                DEFAULT_CLIPBOARD_PREVIEW_LINES,
                DEFAULT_CLIPBOARD_RETENTION_HOURS,
                false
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
        public final boolean clipboardLimitEnabled;
        public final int clipboardCharLimit;
        public final boolean clipboardEnhanceEnabled;
        public final int clipboardPreviewLines;
        public final int clipboardRetentionHours;
        public final boolean customThemeEnabled;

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
                boolean clipboardLimitEnabled,
                int clipboardCharLimit,
                boolean clipboardEnhanceEnabled,
                int clipboardPreviewLines,
                int clipboardRetentionHours,
                boolean customThemeEnabled) {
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
            this.clipboardLimitEnabled = clipboardLimitEnabled;
            this.clipboardCharLimit = clipboardCharLimit;
            this.clipboardEnhanceEnabled = clipboardEnhanceEnabled;
            this.clipboardPreviewLines = clipboardPreviewLines;
            this.clipboardRetentionHours = clipboardRetentionHours;
            this.customThemeEnabled = customThemeEnabled;
        }

        public static Config from(SharedPreferences sp, int version) {
            int resolvedPopupMode;
            if (sp.contains(KEY_POPUP_MODE)) {
                int raw = sp.getInt(KEY_POPUP_MODE, POPUP_GLASS);
                resolvedPopupMode = raw == POPUP_STOCK ? POPUP_STOCK : POPUP_GLASS;
            } else {
                resolvedPopupMode = sp.getBoolean(KEY_GLASS_POPUPS, true) ? POPUP_GLASS : POPUP_STOCK;
            }
            return new Config(
                    version,
                    sp.getBoolean(KEY_ENABLED, true),
                    clamp(sp.getInt(KEY_VISUAL_TIER, TIER_FULL), TIER_FULL, TIER_SOLID),
                    clamp(sp.getInt(KEY_THEME_MODE, THEME_AUTO), THEME_AUTO, THEME_LIGHT),
                    clamp(sp.getInt(KEY_BLUR_RADIUS, DEFAULT_BLUR_RADIUS), 0, 120),
                    clampAutoOrRange(sp.getInt(KEY_PANEL_OPACITY, DEFAULT_PANEL_OPACITY_AUTO), 10, 100),
                    clampAutoOrRange(sp.getInt(KEY_KEY_OPACITY, DEFAULT_KEY_OPACITY_AUTO), 5, 100),
                    clamp(sp.getInt(KEY_PANEL_CORNER_DP, DEFAULT_PANEL_CORNER_DP), 0, 36),
                    clamp(sp.getInt(KEY_KEY_CORNER_DP, DEFAULT_KEY_CORNER_DP), 4, 18),
                    sp.getBoolean(KEY_CONTOUR_ENABLED, true),
                    clamp(sp.getInt(KEY_CONTOUR_INTENSITY, DEFAULT_CONTOUR_INTENSITY), 0, 100),
                    sp.getBoolean(KEY_PANEL_TOP_GLOW, true),
                    sp.getBoolean(KEY_KEY_CONTOUR, true),
                    clamp(sp.getInt(KEY_ENTER_ACCENT_MODE, ACCENT_MONET), ACCENT_MONET, ACCENT_MATCH_KEYS),
                    sp.getInt(KEY_ENTER_CUSTOM_COLOR, DEFAULT_CUSTOM_ENTER_COLOR) | 0xFF000000,
                    sp.getBoolean(KEY_ENTER_MONET_BOOST, true),
                    sp.getBoolean(KEY_SPRING_PRESS, true),
                    clamp(sp.getInt(KEY_SPRING_STRENGTH, SPRING_NORMAL), SPRING_SUBTLE, SPRING_BOUNCY),
                    sp.getBoolean(KEY_SPOTLIGHT, true),
                    sp.getBoolean(KEY_NEIGHBOR_GLOW, true),
                    resolvedPopupMode,
                    sp.getBoolean(KEY_SEAMLESS_NAV, true),
                    sp.getBoolean(KEY_OPLUS_HAPTICS, false),
                    sp.getBoolean(KEY_RESPECT_POWER_MODE, true),
                    sp.getBoolean(KEY_HIDE_SUB_LABELS, true),
                    sp.getBoolean(KEY_OPPO_ICONS, true),
                    sp.getBoolean(KEY_SPACEBAR_WAVEFORM, true),
                    sp.getBoolean(KEY_OPPO_FONT, true),
                    sp.getBoolean(KEY_RIGHT_ALIGN_TOOLBAR, true),
                    clamp(sp.getInt(KEY_SIDE_PADDING_DP, DEFAULT_SIDE_PADDING_DP), 0, 24),
                    clamp(sp.getInt(KEY_FONT_SCALE_PCT, DEFAULT_FONT_SCALE_PCT), 80, 130),
                    sp.getBoolean(KEY_WRITING_TOOLS_GRADIENT, true),
                    sp.getBoolean(KEY_CLIPBOARD_LIMIT_ENABLED, false),
                    clamp(sp.getInt(KEY_CLIPBOARD_CHAR_LIMIT, DEFAULT_CLIPBOARD_CHAR_LIMIT), 500, 100000),
                    sp.getBoolean(KEY_CLIPBOARD_ENHANCE_ENABLED, false),
                    clamp(sp.getInt(KEY_CLIPBOARD_PREVIEW_LINES, DEFAULT_CLIPBOARD_PREVIEW_LINES), 3, 20),
                    clamp(sp.getInt(KEY_CLIPBOARD_RETENTION_HOURS, DEFAULT_CLIPBOARD_RETENTION_HOURS), 0, 8760),
                    sp.getBoolean(KEY_CUSTOM_THEME_ENABLED, false)
            );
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
