// Adapted from gusruben/swiftkey-mods, GPL-3.0. See THIRD_PARTY_NOTICES.md.
package app.morphe.extension.swiftkey.mods.settings;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

/**
 * Settings for the mod patches, shown on the "Mods" screen ({@link ModsSettingsScreen}).
 * Stored in device-protected storage so the keyboard can read them before the first unlock.
 * Values are cached and refreshed by a change listener, so the keyboard picks up edits live.
 */
@SuppressWarnings("unused")
public final class ModSettings {
    private static final String TAG = "SwiftKeyMods";

    // Shared with CapitalIPatch, which keeps its own copy of the "Capital I" toggle.
    public static final String PREFERENCES_NAME = "revanced_swiftkey";

    public static final String RAINBOW_TRAIL = "revanced_rainbow_trail";
    public static final String KEY_RIPPLE = "revanced_key_ripple";
    /** Percent. */
    public static final String RIPPLE_OVER_KEYS_OPACITY = "revanced_ripple_over_keys_opacity";
    public static final String WATERMARK_HINTS = "revanced_watermark_hints";
    /** Percent. */
    public static final String WATERMARK_OPACITY = "revanced_watermark_opacity";
    /** Percent of the stock hint size. */
    public static final String WATERMARK_SIZE = "revanced_watermark_size";
    /** Percent of the key width, in from the right edge. Temporary tuning knob. */
    public static final String WATERMARK_OFFSET_X = "revanced_watermark_offset_x";
    /** Percent of the key height, down from the top edge. Temporary tuning knob. */
    public static final String WATERMARK_OFFSET_Y = "revanced_watermark_offset_y";
    public static final String CAPITALIZE_I = "revanced_capitalize_i";
    /** Two-finger swipe mode: Nintype's input model on every letter key (toolbar button + Mods). */
    public static final String TWO_THUMB_MODE = "revanced_two_thumb_mode";
    /** 5x6 text editing overlay opened by swiping down on the spacebar. */
    public static final String TEXT_EDIT_PANEL = "revanced_text_edit_panel";
    /** Keys Cafe style touch/swipe effects overlay. */
    public static final String KEYS_CAFE_ENABLED = "revanced_keys_cafe_enabled";
    public static final String KEYS_CAFE_EFFECT = "revanced_keys_cafe_effect";
    public static final String KEYS_CAFE_PALETTE = "revanced_keys_cafe_palette";
    public static final String KEYS_CAFE_INTENSITY = "revanced_keys_cafe_intensity";
    /** Liquid Glass key surface. */
    public static final String LIQUID_GLASS_ENABLED = "revanced_liquid_glass_enabled";
    public static final String GLASS_STRIP_PILLS = "revanced_liquid_glass_strip_pills";
    public static final String GLASS_LENS = "revanced_liquid_glass_lens";
    public static final String GLASS_JELLY = "revanced_liquid_glass_jelly";
    public static final String GLASS_TILT_LIGHT = "revanced_liquid_glass_tilt_light";
    public static final String GLASS_FROST = "revanced_liquid_glass_frost";
    public static final String GLASS_BACKDROP = "revanced_liquid_glass_backdrop";
    public static final String GLASS_THICKNESS = "revanced_liquid_glass_thickness";
    public static final String GLASS_DEPTH = "revanced_liquid_glass_depth";
    public static final String GLASS_REFRACTION = "revanced_liquid_glass_refraction";
    public static final String GLASS_PRESS_SQUISH = "revanced_liquid_glass_press_squish";
    public static final String GLASS_EDGE = "revanced_liquid_glass_edge";
    public static final String GLASS_TINT = "revanced_liquid_glass_tint";
    public static final String GLASS_DISPERSION = "revanced_liquid_glass_dispersion";
    /** Top bar sizing (percent, 100 = stock). */
    public static final String SHOW_CANDIDATE_STRIP = "revanced_show_candidate_strip";
    public static final String CANDIDATE_STRIP_HEIGHT = "revanced_candidate_strip_height";
    public static final String CANDIDATE_FONT_SIZE = "revanced_candidate_font_size";
    public static final String TOOLBAR_HEIGHT = "revanced_toolbar_height";
    public static final String TOOLBAR_ICON_SIZE = "revanced_toolbar_icon_size";
    /** Spacebar swipe controls. */
    public static final String SPACE_SWIPE_THRESHOLD = "revanced_space_swipe_threshold";
    public static final String SPACE_SWIPE_ANGLE_LOCK = "revanced_space_swipe_angle_lock";
    /** Log lines under SwiftKeyMods (they can contain what you type). */
    public static final String DEBUG_LOGGING = "revanced_debug_logging";
    /** Whether the Quick Start onboarding card is collapsed on Mod Settings. */
    public static final String QUICK_START_HIDDEN = "revanced_quick_start_hidden";

    public static final boolean RAINBOW_TRAIL_DEFAULT = true;
    public static final boolean KEY_RIPPLE_DEFAULT = false;
    public static final int RIPPLE_OVER_KEYS_OPACITY_DEFAULT = 55;
    public static final boolean WATERMARK_HINTS_DEFAULT = false;
    public static final int WATERMARK_OPACITY_DEFAULT = 20;
    public static final int WATERMARK_SIZE_DEFAULT = 400;
    public static final int WATERMARK_OFFSET_X_DEFAULT = 0;
    public static final int WATERMARK_OFFSET_Y_DEFAULT = 10;
    public static final boolean CAPITALIZE_I_DEFAULT = true;
    public static final boolean TWO_THUMB_MODE_DEFAULT = false;
    public static final boolean TEXT_EDIT_PANEL_DEFAULT = true;
    public static final boolean KEYS_CAFE_ENABLED_DEFAULT = true;
    public static final String KEYS_CAFE_EFFECT_DEFAULT = "NEON_GLOW";
    public static final String KEYS_CAFE_PALETTE_DEFAULT = "NEON";
    public static final int KEYS_CAFE_INTENSITY_DEFAULT = 100;
    public static final boolean LIQUID_GLASS_ENABLED_DEFAULT = false;
    public static final boolean GLASS_STRIP_PILLS_DEFAULT = true;
    public static final boolean GLASS_LENS_DEFAULT = true;
    public static final boolean GLASS_JELLY_DEFAULT = true;
    public static final boolean GLASS_TILT_LIGHT_DEFAULT = false;
    public static final int GLASS_FROST_DEFAULT = 45;
    public static final int GLASS_BACKDROP_DEFAULT = 52;
    public static final int GLASS_THICKNESS_DEFAULT = 58;
    public static final int GLASS_DEPTH_DEFAULT = 52;
    public static final int GLASS_REFRACTION_DEFAULT = 48;
    public static final int GLASS_PRESS_SQUISH_DEFAULT = 60;
    public static final int GLASS_EDGE_DEFAULT = 92;
    public static final int GLASS_TINT_DEFAULT = 78;
    public static final int GLASS_DISPERSION_DEFAULT = 64;
    public static final boolean SHOW_CANDIDATE_STRIP_DEFAULT = true;
    public static final int CANDIDATE_STRIP_HEIGHT_DEFAULT = 100;
    public static final int CANDIDATE_FONT_SIZE_DEFAULT = 100;
    public static final int TOOLBAR_HEIGHT_DEFAULT = 100;
    public static final int TOOLBAR_ICON_SIZE_DEFAULT = 100;
    public static final int SPACE_SWIPE_THRESHOLD_DEFAULT = 25;
    public static final boolean SPACE_SWIPE_ANGLE_LOCK_DEFAULT = false;
    public static final boolean DEBUG_LOGGING_DEFAULT = false;

    private static SharedPreferences preferences;
    private static Context appContext;

    // Held statically: SharedPreferences only keeps weak references to its listeners.
    private static final SharedPreferences.OnSharedPreferenceChangeListener listener =
            (changed, key) -> load(changed);

    private static volatile boolean rainbowTrail = RAINBOW_TRAIL_DEFAULT;
    private static volatile boolean keyRipple = KEY_RIPPLE_DEFAULT;
    private static volatile int rippleOverKeysOpacity = RIPPLE_OVER_KEYS_OPACITY_DEFAULT;
    private static volatile boolean watermarkHints = WATERMARK_HINTS_DEFAULT;
    private static volatile int watermarkOpacity = WATERMARK_OPACITY_DEFAULT;
    private static volatile int watermarkSize = WATERMARK_SIZE_DEFAULT;
    private static volatile int watermarkOffsetX = WATERMARK_OFFSET_X_DEFAULT;
    private static volatile int watermarkOffsetY = WATERMARK_OFFSET_Y_DEFAULT;
    public static final String FLOW_HIGH_SENSITIVITY = "flow_high_sensitivity";
    private static volatile boolean flowHighSensitivity;
    private static volatile boolean twoThumbMode = TWO_THUMB_MODE_DEFAULT;
    private static volatile boolean textEditPanel = TEXT_EDIT_PANEL_DEFAULT;
    private static volatile boolean keysCafeEnabled = KEYS_CAFE_ENABLED_DEFAULT;
    private static volatile String keysCafeEffect = KEYS_CAFE_EFFECT_DEFAULT;
    private static volatile String keysCafePalette = KEYS_CAFE_PALETTE_DEFAULT;
    private static volatile int keysCafeIntensity = KEYS_CAFE_INTENSITY_DEFAULT;
    private static volatile boolean liquidGlassEnabled = LIQUID_GLASS_ENABLED_DEFAULT;
    private static volatile boolean glassStripPills = GLASS_STRIP_PILLS_DEFAULT;
    private static volatile boolean glassLens = GLASS_LENS_DEFAULT;
    private static volatile boolean glassJelly = GLASS_JELLY_DEFAULT;
    private static volatile boolean glassTiltLight = GLASS_TILT_LIGHT_DEFAULT;
    private static volatile int glassFrost = GLASS_FROST_DEFAULT;
    private static volatile int glassBackdrop = GLASS_BACKDROP_DEFAULT;
    private static volatile int glassThickness = GLASS_THICKNESS_DEFAULT;
    private static volatile int glassDepth = GLASS_DEPTH_DEFAULT;
    private static volatile int glassRefraction = GLASS_REFRACTION_DEFAULT;
    private static volatile int glassPressSquish = GLASS_PRESS_SQUISH_DEFAULT;
    private static volatile int glassEdge = GLASS_EDGE_DEFAULT;
    private static volatile int glassTint = GLASS_TINT_DEFAULT;
    private static volatile int glassDispersion = GLASS_DISPERSION_DEFAULT;
    private static volatile boolean showCandidateStrip = SHOW_CANDIDATE_STRIP_DEFAULT;
    private static volatile int candidateStripHeight = CANDIDATE_STRIP_HEIGHT_DEFAULT;
    private static volatile int candidateFontSize = CANDIDATE_FONT_SIZE_DEFAULT;
    private static volatile int toolbarHeight = TOOLBAR_HEIGHT_DEFAULT;
    private static volatile int toolbarIconSize = TOOLBAR_ICON_SIZE_DEFAULT;
    private static volatile int spaceSwipeThreshold = SPACE_SWIPE_THRESHOLD_DEFAULT;
    private static volatile boolean spaceSwipeAngleLock = SPACE_SWIPE_ANGLE_LOCK_DEFAULT;
    private static volatile boolean debugLogging = DEBUG_LOGGING_DEFAULT;

    private ModSettings() {
    }

    /** Injected at the start of KeyboardService.onCreate. */
    public static void init(Context context) {
        try {
            preferences(context);
        } catch (Throwable t) {
            Log.e(TAG, "Mod settings init failed", t);
        }
    }

    public static synchronized SharedPreferences preferences(Context context) {
        if (preferences == null) {
            Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
            appContext = app;
            preferences = app.createDeviceProtectedStorageContext()
                    .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
            preferences.registerOnSharedPreferenceChangeListener(listener);
            load(preferences);
        }
        return preferences;
    }

    private static void load(SharedPreferences p) {
        boolean previousWatermarkHints = watermarkHints;
        flowHighSensitivity = p.getBoolean(FLOW_HIGH_SENSITIVITY, false);
        rainbowTrail = p.getBoolean(RAINBOW_TRAIL, RAINBOW_TRAIL_DEFAULT);
        keyRipple = p.getBoolean(KEY_RIPPLE, KEY_RIPPLE_DEFAULT);
        rippleOverKeysOpacity = p.getInt(RIPPLE_OVER_KEYS_OPACITY, RIPPLE_OVER_KEYS_OPACITY_DEFAULT);
        watermarkHints = p.getBoolean(WATERMARK_HINTS, WATERMARK_HINTS_DEFAULT);
        watermarkOpacity = p.getInt(WATERMARK_OPACITY, WATERMARK_OPACITY_DEFAULT);
        watermarkSize = p.getInt(WATERMARK_SIZE, WATERMARK_SIZE_DEFAULT);
        watermarkOffsetX = p.getInt(WATERMARK_OFFSET_X, WATERMARK_OFFSET_X_DEFAULT);
        watermarkOffsetY = p.getInt(WATERMARK_OFFSET_Y, WATERMARK_OFFSET_Y_DEFAULT);
        twoThumbMode = p.getBoolean(TWO_THUMB_MODE, TWO_THUMB_MODE_DEFAULT);
        textEditPanel = p.getBoolean(TEXT_EDIT_PANEL, TEXT_EDIT_PANEL_DEFAULT);
        keysCafeEnabled = p.getBoolean(KEYS_CAFE_ENABLED, KEYS_CAFE_ENABLED_DEFAULT);
        keysCafeEffect = p.getString(KEYS_CAFE_EFFECT, KEYS_CAFE_EFFECT_DEFAULT);
        keysCafePalette = p.getString(KEYS_CAFE_PALETTE, KEYS_CAFE_PALETTE_DEFAULT);
        keysCafeIntensity = p.getInt(KEYS_CAFE_INTENSITY, KEYS_CAFE_INTENSITY_DEFAULT);
        liquidGlassEnabled = p.getBoolean(LIQUID_GLASS_ENABLED, LIQUID_GLASS_ENABLED_DEFAULT);
        glassStripPills = p.getBoolean(GLASS_STRIP_PILLS, GLASS_STRIP_PILLS_DEFAULT);
        glassLens = p.getBoolean(GLASS_LENS, GLASS_LENS_DEFAULT);
        glassJelly = p.getBoolean(GLASS_JELLY, GLASS_JELLY_DEFAULT);
        glassTiltLight = p.getBoolean(GLASS_TILT_LIGHT, GLASS_TILT_LIGHT_DEFAULT);
        glassFrost = p.getInt(GLASS_FROST, GLASS_FROST_DEFAULT);
        glassBackdrop = p.getInt(GLASS_BACKDROP, GLASS_BACKDROP_DEFAULT);
        glassThickness = p.getInt(GLASS_THICKNESS, GLASS_THICKNESS_DEFAULT);
        glassDepth = p.getInt(GLASS_DEPTH, GLASS_DEPTH_DEFAULT);
        glassRefraction = p.getInt(GLASS_REFRACTION, GLASS_REFRACTION_DEFAULT);
        glassPressSquish = p.getInt(GLASS_PRESS_SQUISH, GLASS_PRESS_SQUISH_DEFAULT);
        glassEdge = p.getInt(GLASS_EDGE, GLASS_EDGE_DEFAULT);
        glassTint = p.getInt(GLASS_TINT, GLASS_TINT_DEFAULT);
        glassDispersion = p.getInt(GLASS_DISPERSION, GLASS_DISPERSION_DEFAULT);
        boolean prevShowCand = showCandidateStrip;
        int prevCandH = candidateStripHeight;
        int prevCandF = candidateFontSize;
        int prevTbH = toolbarHeight;
        int prevTbI = toolbarIconSize;
        showCandidateStrip = p.getBoolean(SHOW_CANDIDATE_STRIP, SHOW_CANDIDATE_STRIP_DEFAULT);
        candidateStripHeight = p.getInt(CANDIDATE_STRIP_HEIGHT, CANDIDATE_STRIP_HEIGHT_DEFAULT);
        candidateFontSize = p.getInt(CANDIDATE_FONT_SIZE, CANDIDATE_FONT_SIZE_DEFAULT);
        toolbarHeight = p.getInt(TOOLBAR_HEIGHT, TOOLBAR_HEIGHT_DEFAULT);
        toolbarIconSize = p.getInt(TOOLBAR_ICON_SIZE, TOOLBAR_ICON_SIZE_DEFAULT);
        spaceSwipeThreshold = p.getInt(SPACE_SWIPE_THRESHOLD, SPACE_SWIPE_THRESHOLD_DEFAULT);
        spaceSwipeAngleLock = p.getBoolean(SPACE_SWIPE_ANGLE_LOCK, SPACE_SWIPE_ANGLE_LOCK_DEFAULT);
        if (prevShowCand != showCandidateStrip || prevCandH != candidateStripHeight
                || prevCandF != candidateFontSize
                || prevTbH != toolbarHeight || prevTbI != toolbarIconSize) {
            try {
                app.morphe.extension.swiftkey.ToolbarHooks.refreshSizing();
            } catch (Throwable ignored) {
            }
        }
        boolean wasDebugging = debugLogging;
        debugLogging = p.getBoolean(DEBUG_LOGGING, DEBUG_LOGGING_DEFAULT);
        if (wasDebugging != debugLogging) {
            if (debugLogging) ModJournal.record(ModJournal.Event.ENABLED);
            else ModJournal.clear();
        }
        if (previousWatermarkHints != watermarkHints) {
            try {
                app.morphe.extension.swiftkey.CustomLayoutsRuntime.clearLayoutCachesAndReload();
            } catch (Throwable ignored) {
            }
        }
    }

    /**
     * Mods "Debug logging". Every Log.v/d/i/w call in the mods runs only while this is on: they can
     * contain what you type. Log.e (real failures, no text) stays unconditional.
     */
    public static boolean debug() {
        return debugLogging;
    }

    /**
     * Reads one of SwiftKey's own boolean preferences (CE first, then DE, then optional bool
     * resource default) so mod features treat SwiftKey's native switches as the single master.
     */
    public static boolean readSwiftKeyBoolPref(String key, String defaultResName, boolean fallback) {
        Context app = appContext;
        if (app == null) {
            try {
                Class<?> at = Class.forName("android.app.ActivityThread");
                app = (Context) at.getMethod("currentApplication").invoke(null);
                if (app != null) appContext = app;
            } catch (Throwable ignored) {
            }
        }
        if (app == null) return fallback;
        try {
            SharedPreferences p = android.preference.PreferenceManager.getDefaultSharedPreferences(app);
            if (p != null && p.contains(key)) return p.getBoolean(key, fallback);
        } catch (Throwable ignored) {
        }
        try {
            Context de = app.createDeviceProtectedStorageContext();
            SharedPreferences d = android.preference.PreferenceManager.getDefaultSharedPreferences(de);
            if (d != null && d.contains(key)) return d.getBoolean(key, fallback);
        } catch (Throwable ignored) {
        }
        if (defaultResName != null && !defaultResName.isEmpty()) {
            try {
                int id = app.getResources().getIdentifier(defaultResName, "bool", app.getPackageName());
                if (id != 0) return app.getResources().getBoolean(id);
            } catch (Throwable ignored) {
            }
        }
        return fallback;
    }

    /**
     * SwiftKey's own "Long-press symbols" switch: the master control for every key hint.
     * When it is off, neither corner hints nor hint watermarks are drawn.
     */
    public static boolean stockTopTextEnabled() {
        return readSwiftKeyBoolPref("pref_should_always_show_top_text",
                "pref_should_always_show_top_text_default", false);
    }

    /**
     * SwiftKey's own "Number row" switch: the master control for the top digit row
     * on both stock and custom layouts.
     */
    public static boolean stockNumberRowEnabled() {
        return readSwiftKeyBoolPref("pref_keyboard_show_number_row",
                "pref_keyboard_show_number_row_default", false);
    }

    /**
     * SwiftKey's own "Accented characters" switch (show all diacritics on long press).
     */
    public static boolean stockAllAccentsEnabled() {
        return readSwiftKeyBoolPref("pref_keyboard_show_all_accents",
                "pref_keyboard_show_all_accents_default", false);
    }

    /** Two-finger swipe mode. Off = SwiftKey's stock touch path. */
    public static boolean twoThumbMode() {
        return twoThumbMode;
    }

    /** 5x6 text editing overlay (swipe down on spacebar). */
    public static boolean textEditPanel() {
        return textEditPanel;
    }

    /** Keys Cafe style touch/swipe effects overlay. */
    public static boolean keysCafeEnabled() {
        return keysCafeEnabled;
    }

    public static String keysCafeEffect() {
        return keysCafeEffect != null ? keysCafeEffect : KEYS_CAFE_EFFECT_DEFAULT;
    }

    public static String keysCafePalette() {
        return keysCafePalette != null ? keysCafePalette : KEYS_CAFE_PALETTE_DEFAULT;
    }

    public static float keysCafeIntensity() {
        return Math.max(0.3f, Math.min(1.5f, keysCafeIntensity / 100f));
    }

    /** Liquid Glass key surface. */
    public static boolean liquidGlassEnabled() {
        return liquidGlassEnabled;
    }

    public static boolean glassStripPills() {
        return glassStripPills;
    }

    public static boolean glassLens() { return glassLens; }
    public static boolean glassJelly() { return glassJelly; }
    public static boolean glassTiltLight() { return glassTiltLight; }
    public static float glassFrost() { return glassFrost / 100f; }
    public static float glassBackdrop() { return glassBackdrop / 100f; }
    public static float glassThickness() { return glassThickness / 100f; }
    public static float glassDepth() { return glassDepth / 100f; }
    public static float glassRefraction() { return glassRefraction / 100f; }
    public static float glassPressSquish() { return glassPressSquish / 100f; }
    public static float glassEdge() { return glassEdge / 100f; }
    public static float glassTint() { return glassTint / 100f; }
    public static float glassDispersion() { return glassDispersion / 100f; }

    /** Whether the candidate strip above the keyboard is shown. */
    public static boolean showCandidateStrip() {
        return showCandidateStrip;
    }

    /** Horizontal spacebar swipe threshold in percent of spacebar width (10..60, default 25). */
    public static int spaceSwipeThresholdPercent() {
        return Math.max(10, Math.min(60, spaceSwipeThreshold));
    }

    /** Restricts spacebar swipe angle to ±45° to avoid accidental language switches. */
    public static boolean spaceSwipeAngleLock() {
        return spaceSwipeAngleLock;
    }

    /** Candidate strip height scale (0.6..1.6, 1.0 = stock). */
    public static float candidateStripHeightScale() {
        return Math.max(0.6f, Math.min(1.6f, candidateStripHeight / 100f));
    }

    /** Candidate font size scale (0.7..1.5, 1.0 = stock). */
    public static float candidateFontSizeScale() {
        return Math.max(0.7f, Math.min(1.5f, candidateFontSize / 100f));
    }

    /** Toolbar height scale (0.6..1.6, 1.0 = stock). */
    public static float toolbarHeightScale() {
        return Math.max(0.6f, Math.min(1.6f, toolbarHeight / 100f));
    }

    /** Toolbar icon size scale (0.6..1.5, 1.0 = stock). */
    public static float toolbarIconSizeScale() {
        return Math.max(0.6f, Math.min(1.5f, toolbarIconSize / 100f));
    }

    /** True when any top bar sizing slider differs from 100%. */
    public static boolean hasTopBarScaling() {
        return candidateStripHeight != CANDIDATE_STRIP_HEIGHT_DEFAULT
                || candidateFontSize != CANDIDATE_FONT_SIZE_DEFAULT
                || toolbarHeight != TOOLBAR_HEIGHT_DEFAULT
                || toolbarIconSize != TOOLBAR_ICON_SIZE_DEFAULT;
    }

    /** Writes every top bar sizing value back to 100%. */
    public static void resetTopBarSizing(SharedPreferences p) {
        p.edit()
                .putBoolean(SHOW_CANDIDATE_STRIP, SHOW_CANDIDATE_STRIP_DEFAULT)
                .putInt(CANDIDATE_STRIP_HEIGHT, CANDIDATE_STRIP_HEIGHT_DEFAULT)
                .putInt(CANDIDATE_FONT_SIZE, CANDIDATE_FONT_SIZE_DEFAULT)
                .putInt(TOOLBAR_HEIGHT, TOOLBAR_HEIGHT_DEFAULT)
                .putInt(TOOLBAR_ICON_SIZE, TOOLBAR_ICON_SIZE_DEFAULT)
                .apply();
    }

    /** Writes every Liquid Glass tuning value back to its default. */
    public static float flowThreshold(float stockThreshold) {
        return flowHighSensitivity ? stockThreshold * 0.7f : stockThreshold;
    }

    public static void resetLiquidGlass(SharedPreferences p) {
        p.edit()
                .putBoolean(GLASS_LENS, GLASS_LENS_DEFAULT)
                .putBoolean(GLASS_JELLY, GLASS_JELLY_DEFAULT)
                .putBoolean(GLASS_TILT_LIGHT, GLASS_TILT_LIGHT_DEFAULT)
                .putInt(GLASS_FROST, GLASS_FROST_DEFAULT)
                .putInt(GLASS_BACKDROP, GLASS_BACKDROP_DEFAULT)
                .putInt(GLASS_THICKNESS, GLASS_THICKNESS_DEFAULT)
                .putInt(GLASS_DEPTH, GLASS_DEPTH_DEFAULT)
                .putInt(GLASS_REFRACTION, GLASS_REFRACTION_DEFAULT)
                .putInt(GLASS_PRESS_SQUISH, GLASS_PRESS_SQUISH_DEFAULT)
                .putInt(GLASS_EDGE, GLASS_EDGE_DEFAULT)
                .putInt(GLASS_TINT, GLASS_TINT_DEFAULT)
                .putInt(GLASS_DISPERSION, GLASS_DISPERSION_DEFAULT)
                .apply();
    }

    public static boolean rainbowTrail() {
        return rainbowTrail;
    }

    public static boolean keyRipple() {
        return keyRipple;
    }

    /** 0 to 255. */
    public static int rippleOverKeysAlpha() {
        return Math.round(rippleOverKeysOpacity * 255f / 100f);
    }

    public static boolean watermarkHints() {
        return watermarkHints;
    }

    /** 0 to 1. */
    public static float watermarkOpacity() {
        return watermarkOpacity / 100f;
    }

    /** Multiple of the stock hint size. */
    public static float watermarkSize() {
        return watermarkSize / 100f;
    }

    /** Fraction of the key width. */
    public static float watermarkOffsetX() {
        return watermarkOffsetX / 100f;
    }

    /** Fraction of the key height. */
    public static float watermarkOffsetY() {
        return watermarkOffsetY / 100f;
    }
}
