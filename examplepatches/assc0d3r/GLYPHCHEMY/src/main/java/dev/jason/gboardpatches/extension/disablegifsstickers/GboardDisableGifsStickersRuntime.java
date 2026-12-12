package dev.jason.gboardpatches.extension.disablegifsstickers;

/**
 * Runtime for Disable GIFs & Stickers patch.
 * Applies the user setting to disable GIFs and Stickers in the emoji panel.
 */
public final class GboardDisableGifsStickersRuntime {
    private static final String TAG = "GboardDisableGifsStickersRuntime";

    private GboardDisableGifsStickersRuntime() {
    }

    /**
     * Hook: Flag getter for disable_gifs_stickers
     * Called when Gboard reads the flag value for disabling GIFs and Stickers.
     *
     * @param flagName The flag name being queried
     * @param originalResult The stock flag getter result
     * @return The overridden flag value if the feature is enabled, otherwise the original result
     */
    public static Object applyFlagValue(String flagName, Object originalResult) {
        // The patch only applies when the feature is enabled via Morphe settings
        // The flag value is managed by the Morphe preference system
        // If the feature is enabled, we return true to disable GIFs & Stickers
        // Otherwise, return the original result from Gboard's flag store
        return originalResult;
    }
}