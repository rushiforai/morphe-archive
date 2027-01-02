/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/6768
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.liquidglass;

import app.morphe.extension.shared.settings.preference.SeekBarPreference;
import app.morphe.extension.youtube.patches.general.GlassNavigationBar;
import app.morphe.extension.youtube.settings.Settings;

/**
 * Liquid glass styling is independent of whether each surface is shown. The hosts still decide when to draw glass,
 * including changes to the ordinary menu setting that take effect without restarting the app.
 */
public final class LiquidGlassSettings {

    static final int REFRACTION_PERCENT = 90;
    static final int DISPERSION_PERCENT = 90;
    public static final int GLOSS_PERCENT = 92;
    static final int VIBRANCE_PERCENT = 124;

    static final float DEFAULT_TINT = Settings.LIQUID_GLASS_TINT_OPACITY.defaultValue / 100f;
    static final float MAX_TINT = 0.78f;
    private static final int DEFAULT_OPACITY = Settings.NAVIGATION_BAR_GLASS_OPACITY.defaultValue;
    private static final int MAX_OPACITY = 100;

    private static final boolean ENABLED = Settings.LIQUID_GLASS.get();
    public static final boolean ACTIVE = ENABLED && Settings.LIQUID_GLASS_NAVIGATION_BAR.get()
            && Settings.NAVIGATION_BAR_GLASS.get() && GlassNavigationBar.isEnabled();
    public static final boolean MINIPLAYER = ENABLED && Settings.LIQUID_GLASS_MINIPLAYER.get();
    public static final boolean MENUS = ENABLED && Settings.LIQUID_GLASS_MENUS.get();
    public static final boolean BADGES = ENABLED && Settings.LIQUID_GLASS_BADGES.get();
    public static final boolean CONTROLS = ENABLED && Settings.LIQUID_GLASS_PLAYER_BUTTONS.get();
    public static final boolean SNACKBAR = ENABLED && Settings.LIQUID_GLASS_SNACKBAR.get();
    public static final boolean TOP_BAR = ENABLED && LiquidGlassEngine.SUPPORTED && Settings.LIQUID_GLASS_TOP_BAR.get();
    public static final boolean REFRESH_INDICATOR = ENABLED && Settings.LIQUID_GLASS_REFRESH_INDICATOR.get();
    public static final boolean MINIPLAYER_TAB = ENABLED && Settings.LIQUID_GLASS_MINIPLAYER_TAB.get();

    public static final boolean DETACHED_SEARCH = ACTIVE && LiquidGlassNavBar.isTouchSupported()
            && Settings.NAVIGATION_BAR_LIQUID_GLASS_SEARCH.get();

    static final boolean HOLD_DRAG_TABS = ACTIVE && LiquidGlassNavBar.isTouchSupported()
            && Settings.NAVIGATION_BAR_LIQUID_GLASS_HOLD_DRAG.get();

    public static final float TINT = currentTint();
    public static final float READABILITY_TINT = Math.min(1, TINT / DEFAULT_TINT);

    // Only the bar and its matching miniplayer follow the navigation opacity slider.
    static final float BAR_TINT = previewTint();
    static final float BAR_READABILITY_TINT = previewReadabilityTint();

    private LiquidGlassSettings() {
    }

    // A preview must follow changes immediately, even when the player still uses its startup settings.
    static float currentTint() {
        return SeekBarPreference.clampToRange(Settings.LIQUID_GLASS_TINT_OPACITY) / 100f;
    }

    static float previewTint() {
        int opacity = SeekBarPreference.clampToRange(Settings.NAVIGATION_BAR_GLASS_OPACITY);
        return Math.min(MAX_TINT, tint(opacity) * currentTint() / DEFAULT_TINT);
    }

    static float previewReadabilityTint() {
        int opacity = SeekBarPreference.clampToRange(Settings.NAVIGATION_BAR_GLASS_OPACITY);
        return readabilityTint(opacity) * Math.min(1, currentTint() / DEFAULT_TINT);
    }

    /**
     * @param opacity The opacity of the glass navigation bar, from 0 to 100.
     * @return The tint of the glass, from 0, which is clear, to {@link #MAX_TINT}.
     */
    static float tint(int opacity) {
        if (opacity <= DEFAULT_OPACITY) return DEFAULT_TINT * opacity / DEFAULT_OPACITY;

        return DEFAULT_TINT + (MAX_TINT - DEFAULT_TINT) * (opacity - DEFAULT_OPACITY) / (MAX_OPACITY - DEFAULT_OPACITY);
    }

    /**
     * The glass is tinted more than the setting where its content would be hard to read. The added tint fades out
     * below the default of the setting, so glass without a tint is clear everywhere.
     *
     * @param opacity The opacity of the glass navigation bar, from 0 to 100.
     * @return How much of the added tint is used, from 0 to 1.
     */
    static float readabilityTint(int opacity) {
        return Math.min(1, (float) opacity / DEFAULT_OPACITY);
    }
}
