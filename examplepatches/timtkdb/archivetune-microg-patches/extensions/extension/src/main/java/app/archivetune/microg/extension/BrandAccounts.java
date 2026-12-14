package app.archivetune.microg.extension;

/**
 * Support for the "Show all brand accounts" patch.
 *
 * ArchiveTune drops every account-list entry whose {@code hasChannel} flag is false, which hides most
 * music-only brand accounts. It reads that flag through {@code YouTube.booleanValue(json, key)} and treats a
 * missing value as true. Swapping the key for one that never exists makes the lookup come back empty, so the
 * app's own default applies. Every other key passes through unchanged.
 */
public final class BrandAccounts {
    private static final String HAS_CHANNEL = "hasChannel";

    /** A key no YouTube response contains. */
    private static final String ABSENT_KEY = "\u0000archivetune.ignored.hasChannel";

    private BrandAccounts() {
    }

    /** Injected at the top of YouTube.booleanValue(JsonObject, String), applied to the key. Must never throw. */
    public static String mapKey(String key) {
        return HAS_CHANNEL.equals(key) ? ABSENT_KEY : key;
    }
}
