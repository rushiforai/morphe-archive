package app.brokenn.extension.oxford;

import java.util.HashMap;
import java.util.Map;

/**
 * Forces an active premium entitlement into the map the Qonversion plugin hands to Flutter.
 *
 * The plugin converts the SDK result into {@code Map<entitlementId, Map<field, value>>}, so adding
 * entries here is indistinguishable from a real subscription as far as the Dart side can tell.
 */
public final class PremiumInject {
    /** Entitlement ids seen in dictionary builds; extra ids are harmless. */
    private static final String[] ENTITLEMENT_IDS = {
            "premium", "oxford_premium", "full_access", "pro", "lifetime", "thesaurus",
    };

    private static final String[] PRODUCT_IDS = {
            "oxford.dictionary.of.english.premium.yearly20promo",
            "oxford.dictionary.of.english.premium.quarterly",
            "oxford.dictionary.of.english.premium.onemonth.promo",
    };

    private static final long TEN_YEARS_MS = 10L * 365L * 24L * 60L * 60L * 1000L;

    private PremiumInject() {
    }

    public static void forcePremium(Map<?, ?> entitlements) {
        if (entitlements == null) return;
        try {
            @SuppressWarnings("unchecked")
            Map<Object, Object> target = (Map<Object, Object>) entitlements;
            long now = System.currentTimeMillis();
            for (int i = 0; i < ENTITLEMENT_IDS.length; i++) {
                String id = ENTITLEMENT_IDS[i];
                if (isActive(target.get(id))) continue;
                target.put(id, entitlement(id, PRODUCT_IDS[i % PRODUCT_IDS.length], now));
            }
        } catch (Throwable ignored) {
            // never break the purchase flow
        }
    }

    private static boolean isActive(Object existing) {
        if (!(existing instanceof Map)) return false;
        Object active = ((Map<?, ?>) existing).get("active");
        return Boolean.TRUE.equals(active);
    }

    private static Map<String, Object> entitlement(String id, String productId, long now) {
        Map<String, Object> entry = new HashMap<String, Object>();
        entry.put("id", id);
        entry.put("productId", productId);
        entry.put("active", Boolean.TRUE);
        entry.put("renewState", "active");
        entry.put("source", "appStore");
        entry.put("grantType", "subscription");
        entry.put("type", "subscription");
        entry.put("environment", "production");
        entry.put("ownershipType", "purchased");
        entry.put("renewsCount", 1);
        entry.put("startedTimestamp", now - TEN_YEARS_MS / 2);
        entry.put("firstPurchaseTimestamp", now - TEN_YEARS_MS / 2);
        entry.put("lastPurchaseTimestamp", now);
        entry.put("expirationTimestamp", now + TEN_YEARS_MS);
        return entry;
    }
}
