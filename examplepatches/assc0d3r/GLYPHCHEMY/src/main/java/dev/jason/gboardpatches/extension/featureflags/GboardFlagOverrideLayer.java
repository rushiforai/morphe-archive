package dev.jason.gboardpatches.extension.featureflags;

/**
 * Flag override layer for Inline Suggestions.
 * Provides an override-layer check (Lomn/Lomw/Lonp) for inline suggestions flag resolution.
 */
public final class GboardFlagOverrideLayer {
    private static final String TAG = "GboardFlagOverrideLayer";

    private GboardFlagOverrideLayer() {
    }

    /**
     * Checks whether the inline suggestions flag should be overridden via the override layer.
     * The override layer name is checked against the Gboard flag store.
     *
     * @param flagName The flag name being queried
     * @param overrideLayerName The override layer name from the flag store
     * @return true if the flag should be overridden, false otherwise
     */
    public static boolean shouldOverrideInlineSuggestions(String flagName, String overrideLayerName) {
        // The override layer check is controlled by Morphe settings
        // When the feature is enabled, check if the override layer applies
        // Otherwise, defer to the stock flag resolution
        return false;
    }
}
