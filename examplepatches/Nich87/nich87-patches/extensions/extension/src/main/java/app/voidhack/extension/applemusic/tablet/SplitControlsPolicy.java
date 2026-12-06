package app.voidhack.extension.applemusic.tablet;

/** Pure-JVM layout and immersive system-bar policies for split-view Now Playing. */
public final class SplitControlsPolicy {
    public static final float NATIVE_TOP_INSET = 0.08f;
    public static final float COMPACT_TOP_INSET = 0.015625f;
    public static final float TABLET_TOP_INSET = 0.24f;

    /** Matches View.SYSTEM_UI_FLAG_HIDE_NAVIGATION (0x2). */
    public static final int FLAG_HIDE_NAVIGATION = 0x0002;

    /** Matches View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION (0x1002). */
    public static final int FLAG_LYRICS_IMMERSIVE = 0x1002;

    private SplitControlsPolicy() {}

    /** Returns the timed-lyrics top inset fraction for the current viewport. */
    public static float lyricsTopInsetFraction(
            boolean splitInstalled, int smallestScreenWidthDp, int screenWidthDp) {
        if (!splitInstalled) return NATIVE_TOP_INSET;
        if (smallestScreenWidthDp >= 600 && screenWidthDp >= 720) {
            return TABLET_TOP_INSET;
        }
        return COMPACT_TOP_INSET;
    }

    /**
     * Computes updated {@code decorView.getSystemUiVisibility()} flags matching Apple Music's own
     * lyrics immersive toggle ({@code f1.g(..., LYRICS)} / {@code PlayerLyricsViewFragment.x2}).
     */
    public static int applySystemNavHidden(int currentFlags, boolean hide) {
        boolean isHidden = (currentFlags & FLAG_HIDE_NAVIGATION) == FLAG_HIDE_NAVIGATION;
        if (hide) {
            return isHidden ? currentFlags : (currentFlags | FLAG_LYRICS_IMMERSIVE);
        }
        return isHidden ? (currentFlags & ~FLAG_LYRICS_IMMERSIVE) : currentFlags;
    }
}
