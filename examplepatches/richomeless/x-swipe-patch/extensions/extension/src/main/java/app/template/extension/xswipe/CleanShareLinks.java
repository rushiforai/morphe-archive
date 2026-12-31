package app.template.extension.xswipe;

/**
 * Helper for the "Clean share links" patch.
 *
 * X's share attribution rolls out behind a server feature switch: when it
 * is on, copying or sharing a post first asks the server for an attributed
 * link whose token identifies the sharer. The patch hooks
 * FeatureSwitchesRepositoryImpl.getBoolean/peekBoolean and asks here
 * whether the key being read is the attribution switch; if so the read
 * returns false regardless of what the server sent, so X takes its own
 * attribution-off path and never creates the tracked link. Every other
 * key is left exactly as X would have read it.
 *
 * The key is assembled from fragments at runtime so the full switch name
 * does not appear as a literal in this file.
 */
public final class CleanShareLinks {
    private static final String ATTRIBUTION_KEY =
            String.join("_", "x", "lite", "share", "link", "attribution", "enabled");

    private CleanShareLinks() {
    }

    /** True when this feature-switch key must read as disabled. */
    public static boolean isDisabled(String key) {
        return ATTRIBUTION_KEY.equals(key);
    }

    /**
     * Drop-in replacement for X's four-part string concat at the one call
     * site that appends the share-source code ("?" or "&", then "s=", then
     * the destination code) to a copied or shared link. Same signature as
     * the concat it replaces, so the method keeps its exact shape - one
     * return, same instruction sequence - and other bundles that
     * fingerprint that shape (Piko's custom sharing domain rewrites the
     * returned URL) still match and still run on the result. Only the
     * link itself survives; the separator, "s=" and code are discarded.
     */
    public static String withoutSourceCode(
            String link, String separator, String sourceKey, String code) {
        return link;
    }
}
