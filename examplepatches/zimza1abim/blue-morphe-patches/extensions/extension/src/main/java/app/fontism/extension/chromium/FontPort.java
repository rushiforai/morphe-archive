package app.fontism.extension.chromium;

/**
 * What differs between the Chromium browsers that share this font code. The directory,
 * preference and library names hold users' saved fonts and must not change.
 */
final class FontPort {
    static final FontPort CURRENT = forKey(key());

    final String browser;
    final String screenTitle;
    final String directory;
    final String preferences;
    final String library;
    final String logTag;
    /** Titanium loads a bundled extension that keeps web-font logos readable. */
    final boolean ligatureExtension;

    private FontPort(String browser, String screenTitle, String directory, String preferences,
                     String library, String logTag, boolean ligatureExtension) {
        this.browser = browser;
        this.screenTitle = screenTitle;
        this.directory = directory;
        this.preferences = preferences;
        this.library = library;
        this.logTag = logTag;
        this.ligatureExtension = ligatureExtension;
    }

    /** The patch replaces this body with the key of the browser being patched. */
    private static String key() {
        return "";
    }

    private static FontPort forKey(String key) {
        switch (key) {
            case "brave":
                return new FontPort("Brave", "Font", "brave-font", "brave_custom_font",
                        "fontism_brave_233", "BraveFontNative", false);
            case "bare":
                return new FontPort("Bare", "Custom\nfont", "bare-font", "bare_custom_font",
                        "fontism_bare_233", "BareFontNative", false);
            case "titanium":
                return new FontPort("Titanium", "Custom\nfont", "titanium-font", "titanium_custom_font",
                        "fontism_hook_233", "FontismNative", true);
            default:
                throw new IllegalStateException("Font port not set by the patch: " + key);
        }
    }
}
