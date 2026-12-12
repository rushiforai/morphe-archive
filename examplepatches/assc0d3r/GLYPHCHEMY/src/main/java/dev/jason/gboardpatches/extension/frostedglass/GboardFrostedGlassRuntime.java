package dev.jason.gboardpatches.extension.frostedglass;

/**
 * Runtime for Frosted Glass One-Handed Keyboard delta.
 * Handles TARGET_HOLDER, keepThemeCorners, and applyMarginTint integration.
 */
public final class GboardFrostedGlassRuntime {
    private static final String TAG = "GboardFrostedGlassRuntime";

    private GboardFrostedGlassRuntime() {
    }

    /**
     * Whether the frosted glass one-handed keyboard margin tint should be applied.
     *
     * @param keepThemeCorners Whether theme corners should be preserved
     * @return true if margin tint should be applied
     */
    public static boolean shouldApplyMarginTint(boolean keepThemeCorners) {
        // The frosted glass delta is controlled by Morphe settings
        return keepThemeCorners;
    }
}
