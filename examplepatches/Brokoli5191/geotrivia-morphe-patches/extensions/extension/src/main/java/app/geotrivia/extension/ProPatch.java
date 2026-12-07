package app.geotrivia.extension;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Runtime support for the client-side Pro patch.
 *
 * The map passed here is the result of RevenueCat's EntitlementInfosMapperKt.map().
 * It already contains "all", "active" and "verification" keys. We replace the
 * active map with a copy that also contains a synthetic Geotrivia Pro entry.
 *
 * Keeping expirationDate null is intentional: the app's
 * isExpiredSubscriptionSnapshot() treats a missing expiration date as not expired.
 */
public final class ProPatch {
    private ProPatch() {
    }

    public static Map<String, Object> unlock(Map<String, Object> entitlements) {
        Map<String, Object> copy = new LinkedHashMap<>(entitlements);

        Map<String, Object> active = new LinkedHashMap<>();
        Object currentActive = copy.get("active");
        if (currentActive instanceof Map<?, ?>) {
            for (Map.Entry<?, ?> entry : ((Map<?, ?>) currentActive).entrySet()) {
                if (entry.getKey() instanceof String) {
                    active.put((String) entry.getKey(), entry.getValue());
                }
            }
        }

        active.put("Geotrivia Pro", proEntitlement());
        copy.put("active", active);
        return copy;
    }

    private static Map<String, Object> proEntitlement() {
        Map<String, Object> entitlement = new LinkedHashMap<>();
        entitlement.put("identifier", "Geotrivia Pro");
        entitlement.put("isActive", true);
        entitlement.put("willRenew", false);
        entitlement.put("periodType", "NORMAL");
        entitlement.put("latestPurchaseDateMillis", 0L);
        entitlement.put("latestPurchaseDate", "1970-01-01T00:00:00Z");
        entitlement.put("originalPurchaseDateMillis", 0L);
        entitlement.put("originalPurchaseDate", "1970-01-01T00:00:00Z");
        entitlement.put("expirationDateMillis", null);
        entitlement.put("expirationDate", null);
        entitlement.put("store", "PLAY_STORE");
        entitlement.put("productIdentifier", "geotrivia_pro");
        entitlement.put("productPlanIdentifier", null);
        entitlement.put("ownershipType", "PURCHASED");
        entitlement.put("verification", "NOT_REQUESTED");
        entitlement.put("isSandbox", false);
        entitlement.put("unsubscribeDetectedAtMillis", null);
        entitlement.put("unsubscribeDetectedAt", null);
        entitlement.put("billingIssueDetectedAtMillis", null);
        entitlement.put("billingIssueDetectedAt", null);
        return entitlement;
    }
}
