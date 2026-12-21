package app.southstar21.extension.instagram.liquidglass;

import android.util.Log;

/**
 * Keeps a seek bar under every reel. Instagram gives short reels none, or one hidden until you
 * hold the reel, going by two server settings: the shortest reel that gets a bar, and whether a
 * short reel's bar is the hidden kind. The patch gives each load of either key a read of its own
 * and hands that read's value here, to the method for its key. Reads of anything else (the ads'
 * own values, read in the same place) never come here.
 */
public final class ReelSeekBarConfig {
    private ReelSeekBarConfig() {
    }

    /** The shortest reel that gets a seek bar, in seconds: one, for every reel with a length. */
    @SuppressWarnings("unused")
    public static long minSeconds(long value) {
        try {
            if (on()) return Math.min(value, 1L);
        } catch (Throwable t) {
            Log.e(LiquidGlassNavBarPatch.TAG, "Seek bar setting failed", t);
        }
        return value;
    }

    /** Whether a short reel's seek bar is hidden until a hold: no. */
    @SuppressWarnings("unused")
    public static boolean hidden(boolean value) {
        try {
            if (on()) return false;
        } catch (Throwable t) {
            Log.e(LiquidGlassNavBarPatch.TAG, "Seek bar setting failed", t);
        }
        return value;
    }

    private static boolean on() {
        return LiquidGlassNavBarPatch.EFFECTS.isActive() && LiquidGlassNavBarPatch.REELS_SEEK_ALWAYS.get();
    }
}
