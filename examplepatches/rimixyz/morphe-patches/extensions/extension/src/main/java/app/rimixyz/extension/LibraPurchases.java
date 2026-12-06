package app.rimixyz.extension;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Fabricates an active RevenueCat entitlement map for Libra Weight Manager.
 *
 * <p>The Dart side of the app reads {@code entitlements["pro"]} (and
 * {@code entitlements["remove_ads"]} for ads). The value must be a map shaped
 * like the JSON produced by purchases_flutter's {@code EntitlementInfo.toJson},
 * because {@code EntitlementInfo.fromJson} casts these seven keys to non-null
 * String/bool: identifier, isActive, willRenew, latestPurchaseDate,
 * originalPurchaseDate, productIdentifier, isSandbox.
 *
 * <p>Called at the exit of {@code EntitlementInfosMapperKt.map} with the outer
 * map {"all": ..., "active": ..., "verification": ...}. The values of "all" and
 * "active" are already per-entitlement JSON maps at this point, so no
 * {@code EntitlementInfo} object is constructed.
 */
public final class LibraPurchases {

    private LibraPurchases() {
    }

    public static Map<String, Object> withProEntitlements(final Map<String, ?> source) {
        final Map<String, Object> out = new LinkedHashMap<>();
        if (source != null) {
            out.putAll(source);
        }
        out.put("all", withPro(asMap(out.get("all"))));
        out.put("active", withPro(asMap(out.get("active"))));
        return out;
    }

    private static Map<String, Object> withPro(final Map<String, ?> source) {
        final Map<String, Object> entitlements = new LinkedHashMap<>();
        if (source != null) {
            entitlements.putAll(source);
        }
        final Map<String, Object> pro = proEntitlement();
        entitlements.put("pro", pro);
        entitlements.put("remove_ads", pro);
        return entitlements;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, ?> asMap(final Object value) {
        return value instanceof Map ? (Map<String, ?>) value : null;
    }

    private static Map<String, Object> proEntitlement() {
        final long now = System.currentTimeMillis();
        // Efetivamente vitalício, mas dentro dos limites de java.util.Date e de
        // DateTime do Dart (que satura em ~275760-09-13).
        final long lifetimeMillis = 253402300799000L; // 9999-12-31T23:59:59Z
        final String nowIso = "2026-12-05T00:00:00Z";
        final String futureIso = "9999-12-31T23:59:59Z";

        final Map<String, Object> e = new LinkedHashMap<>();
        e.put("identifier", "pro");
        e.put("isActive", Boolean.TRUE);
        e.put("willRenew", Boolean.TRUE);
        e.put("periodType", "NORMAL");
        e.put("latestPurchaseDateMillis", Long.valueOf(now));
        e.put("latestPurchaseDate", nowIso);
        e.put("originalPurchaseDateMillis", Long.valueOf(now));
        e.put("originalPurchaseDate", nowIso);
        e.put("expirationDateMillis", Long.valueOf(lifetimeMillis));
        e.put("expirationDate", futureIso);
        e.put("store", "PLAY_STORE");
        e.put("productIdentifier", "pro");
        e.put("productPlanIdentifier", null);
        e.put("isSandbox", Boolean.FALSE);
        e.put("unsubscribeDetectedAt", null);
        e.put("unsubscribeDetectedAtMillis", null);
        e.put("billingIssueDetectedAt", null);
        e.put("billingIssueDetectedAtMillis", null);
        e.put("ownershipType", "PURCHASED");
        e.put("verification", "NOT_REQUESTED");
        return e;
    }
}
