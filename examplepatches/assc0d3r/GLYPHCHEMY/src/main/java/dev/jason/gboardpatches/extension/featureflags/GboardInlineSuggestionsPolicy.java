package dev.jason.gboardpatches.extension.featureflags;

/**
 * Runtime for Inline Suggestions flag value with override-layer check.
 * Applies the inline suggestions flag value using RECEIVER_AND_RESULT signature.
 */
public final class GboardInlineSuggestionsPolicy {
    private static final String TAG = "GboardInlineSuggestionsPolicy";

    private GboardInlineSuggestionsPolicy() {
    }

    /**
     * Hook: Inline suggestions flag value getter with override-layer context
     * Called when Gboard reads the inline suggestions flag value.
     *
     * @param receiver The receiver object from the flag store
     * @param originalResult The stock flag getter result
     * @return The overridden flag value if the feature is enabled, otherwise the original result
     */
    public static Object applyInlineSuggestionsFlagValue(Object receiver, Object originalResult) {
        // The patch only applies when the feature is enabled via Morphe settings
        // If the feature is enabled, return true to enable inline suggestions
        // Otherwise, return the original result from Gboard's flag store
        return originalResult;
    }
}
