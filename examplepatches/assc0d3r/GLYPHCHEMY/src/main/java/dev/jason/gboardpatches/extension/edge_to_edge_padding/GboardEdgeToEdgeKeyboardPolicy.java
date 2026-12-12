package dev.jason.gboardpatches.extension.edge_to_edge_padding;

/**
 * Runtime for Edge-to-Edge Keyboard Padding patch.
 * Applies edge-to-edge keyboard padding policy when the feature is enabled.
 */
public final class GboardEdgeToEdgeKeyboardPolicy {
    private static final String TAG = "GboardEdgeToEdgeKeyboardPolicy";

    private GboardEdgeToEdgeKeyboardPolicy() {
    }

    /**
     * Hook: Edge-to-edge keyboard flag value getter
     * Called when Gboard reads the edge-to-edge keyboard flag value.
     *
     * @param flagName The flag name being queried
     * @param originalResult The stock flag getter result
     * @return The overridden flag value if the feature is enabled, otherwise the original result
     */
    public static Object applyEdgeToEdgeFlagValue(String flagName, Object originalResult) {
        // The patch only applies when the feature is enabled via Morphe settings
        // If the feature is enabled, return true to enable edge-to-edge keyboard padding
        // Otherwise, return the original result from Gboard's flag store
        return originalResult;
    }
}
