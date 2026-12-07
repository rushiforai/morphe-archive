package app.saurabh.extension.flipkart;

/**
 * Compile-time feature flags.
 * <p>
 * Every method returns {@code false} here. Each ad-block patch rewrites its own method at patch
 * time (see {@code AdFeaturePatches.kt}) so that it returns {@code true}. That way the settings
 * screen only shows switches for the ad types that were actually patched in, and a patch that was
 * not selected in Morphe Manager can never filter anything.
 */
@SuppressWarnings("unused")
public final class AdFeatures {

    /** Patched to return true by the "Block home page ads" patch. */
    public static boolean isHomeAdBlockPatched() {
        return false;
    }

    /** Patched to return true by the "Block product page ads" patch. */
    public static boolean isProductAdBlockPatched() {
        return false;
    }

    /** Patched to return true by the "Block search result ads" patch. */
    public static boolean isSearchAdBlockPatched() {
        return false;
    }

    private AdFeatures() {
    }
}
