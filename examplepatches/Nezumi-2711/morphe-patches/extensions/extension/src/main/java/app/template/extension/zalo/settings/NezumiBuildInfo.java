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
}
