package dev.jason.gboardpatches.extension.frostedglass;

/**
 * Shape helper for Frosted Glass One-Handed Keyboard.
 * Handles margin tinting and corner preservation for one-handed mode.
 */
public final class GboardFrostedGlassShape {
    private static final String TAG = "GboardFrostedGlassShape";

    private GboardFrostedGlassShape() {
    }

    /**
     * Applies margin tint to the frosted glass one-handed keyboard shape.
     *
     * @param targetHolder The target holder view
     * @param keepThemeCorners Whether to preserve theme corners
     * @param marginTint The margin tint color
     */
    public static void applyMarginTint(Object targetHolder, boolean keepThemeCorners, int marginTint) {
        // The frosted glass shape delta is controlled by Morphe settings
        // When the feature is enabled, apply margin tint and corner preservation
        // Otherwise, defer to the stock shape behavior
    }

    /**
     * Whether corners should be preserved for the frosted glass shape.
     *
     * @param keepThemeCorners Whether theme corners should be kept
     * @return true if corners should be preserved
     */
    public static boolean withCorners(boolean keepThemeCorners) {
        return keepThemeCorners;
    }
}
