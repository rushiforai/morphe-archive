package app.template.extension.xswipe;

/**
 * Helper for the "Force progressive blur" patch.
 *
 * The blur level itself is forced in X's device-clustering decision
 * (see BlurLevelFingerprint in XPatches.kt). This helper covers the one
 * remaining gate: the Haze backdrop-blur renderer only runs when the
 * Haze blur feature switch reads true, and a server-side opt-out would
 * drop the glass surfaces back to an opaque fallback even with the blur
 * level forced. The patch hooks
 * FeatureSwitchesRepositoryImpl.getBoolean/peekBoolean and asks here
 * whether the key being read is that switch; every other key is left
 * exactly as X would have read it.
 *
 * The key is assembled from fragments at runtime so no full switch name
 * appears as a literal in this file.
 */
public final class ForceBlur {
    private static final String FORCED_KEY =
            String.join("_", "x", "lite", "infra", "haze", "blur", "enabled");

    private ForceBlur() {
    }

    /** True when this feature-switch key must read as enabled. */
    public static boolean isForced(String key) {
        return FORCED_KEY.equals(key);
    }
}
