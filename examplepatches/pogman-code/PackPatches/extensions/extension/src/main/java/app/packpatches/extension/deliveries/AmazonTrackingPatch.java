package app.packpatches.extension.deliveries;

/**
 * Amazon removed the itemId parameter from its package tracking links. They now identify a package
 * by orderId, shipmentId and packageIndex. The app keys each package of an order by its itemId,
 * so it no longer created the packages, and their tracking was never updated.
 * The patch keys such packages by shipmentId (with "-packageIndex" after the first package),
 * and builds their tracking link with the new parameters.
 */
@SuppressWarnings("unused")
public final class AmazonTrackingPatch {

    private static final String PACKAGE_INDEX_SEPARATOR = "-";

    /**
     * Injected after the app reads the itemId of a tracking link on the order details page.
     *
     * @param trackingLink tracking link, as written in the HTML.
     * @param itemId       itemId the app found in it.
     * @return the key of the package.
     */
    public static String packageId(String trackingLink, String itemId) {
        if (!isEmpty(itemId)) return itemId;

        String shipmentId = parameter(trackingLink, "shipmentId");
        if (isEmpty(shipmentId)) return itemId;

        String packageIndex = parameter(trackingLink, "packageIndex");
        if (isEmpty(packageIndex) || packageIndex.equals("0")) return shipmentId;
        return shipmentId + PACKAGE_INDEX_SEPARATOR + packageIndex;
    }

    /**
     * Injected before the app returns the tracking link of a package.
     *
     * @param trackingLink link built by the app: .../progress-tracker/package/?itemId=..&orderId=..[&shipmentId=..]
     * @return the link with the new parameters, for packages keyed by {@link #packageId}.
     */
    public static String trackingLink(String trackingLink) {
        if (trackingLink == null) return null;

        String itemId = parameter(trackingLink, "itemId");
        String orderId = parameter(trackingLink, "orderId");
        String shipmentId = parameter(trackingLink, "shipmentId");
        if (isEmpty(itemId) || isEmpty(orderId) || isEmpty(shipmentId)) return trackingLink;

        String packageIndex;
        if (itemId.equals(shipmentId)) {
            packageIndex = "0";
        } else if (itemId.startsWith(shipmentId + PACKAGE_INDEX_SEPARATOR)) {
            packageIndex = itemId.substring(shipmentId.length() + PACKAGE_INDEX_SEPARATOR.length());
        } else {
            // A real itemId: keep the link of the app.
            return trackingLink;
        }

        int path = trackingLink.indexOf("/progress-tracker/");
        if (path < 0) return trackingLink;
        return trackingLink.substring(0, path) + "/progress-tracker/package?orderId=" + orderId
                + "&shipmentId=" + shipmentId + "&packageIndex=" + packageIndex;
    }

    /** @return the value of a query parameter, also when the link is HTML escaped (&amp;). */
    static String parameter(String link, String name) {
        if (link == null) return null;
        String unescaped = link.replace("&amp;", "&");
        int start = 0;
        while (true) {
            int index = unescaped.indexOf(name + "=", start);
            if (index < 0) return null;
            char before = index == 0 ? '?' : unescaped.charAt(index - 1);
            if (before == '?' || before == '&') {
                int valueStart = index + name.length() + 1;
                int end = unescaped.indexOf('&', valueStart);
                return unescaped.substring(valueStart, end < 0 ? unescaped.length() : end);
            }
            start = index + 1;
        }
    }

    private static boolean isEmpty(String value) {
        return value == null || value.isEmpty();
    }
}
