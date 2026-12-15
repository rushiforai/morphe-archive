package app.template.extension.zalo.settings;

/** Facts about the Nezumi patch bundle this APK was built from. */
public final class NezumiBuildInfo {
    private NezumiBuildInfo() { }

    /**
     * Replaced at patch time (by the shared Nezumi's Settings code, whenever any patch with a
     * settings row is applied) with the patch-bundle version, e.g. {@code 1.9.0-dev.3}.
     */
    public static String version() {
        return "unknown";
    }

    /**
     * Replaced at patch time (by the same shared Nezumi's Settings code) with the release notes of
     * {@link #version()}: the markdown of its CHANGELOG.md section. Empty when the bundle has none.
     */
    public static String releaseNotes() {
        return "";
    }

    /**
     * Replaced at patch time (by the same shared Nezumi's Settings code) with the settings features this
     * APK was patched with: the {@link NezumiSettings} attach method names of the applied patches, comma
     * separated, e.g. {@code attachReaction,attachTyping}. Empty means "not baked": {@link SearchIndex}
     * then lists only the always-on rows, never a row whose feature may be missing.
     */
    public static String appliedFeatures() {
        return "";
    }
}
