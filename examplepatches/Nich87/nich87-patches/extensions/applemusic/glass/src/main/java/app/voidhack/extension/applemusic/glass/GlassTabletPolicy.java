package app.voidhack.extension.applemusic.glass;

/** Pure-JVM policy helpers for tablet Liquid Glass top navigation color and swipe guards. */
final class GlassTabletPolicy {
    private static final float SWIPE_EPSILON = 1e-4f;

    private GlassTabletPolicy() {}

    static boolean isHazeControl(float blurDp, float widthDp, float heightDp) {
        return (blurDp == 16f || blurDp == 20f) && Float.isFinite(widthDp)
                && heightDp >= 24f && heightDp <= 72f && widthDp >= heightDp - 1f;
    }

    /**
     * Unpacks a Jetpack Compose sRGB {@code Color} value (6-bit ColorSpace id == 0, ARGB in
     * upper 32 bits) into an Android ARGB int. Returns {@code 0} for transparent, unspecified,
     * or non-sRGB values.
     */
    static int unpackComposeColor(long composeColor) {
        if ((composeColor & 63L) != 0L) return 0;
        int argb = (int) (composeColor >>> 32);
        return (argb & 0xff000000) == 0 ? 0 : argb;
    }

    /** Returns {@code true} when a row swipe displacement is zero/non-finite and should not draw. */
    static boolean shouldSkipSwipeDraw(float swipeDelta) {
        return !Float.isFinite(swipeDelta) || Math.abs(swipeDelta) < SWIPE_EPSILON;
    }

    /**
     * Returns {@code true} when the glass surface and its blur target belong to different Android
     * windows (e.g. a Compose {@code DropdownMenu} {@code PopupLayout} floating over the activity
     * {@code BlurTarget}).
     */
    static boolean isCrossWindowHost(Object surfaceRoot, Object targetRoot) {
        return surfaceRoot != null && targetRoot != null && surfaceRoot != targetRoot;
    }
}
