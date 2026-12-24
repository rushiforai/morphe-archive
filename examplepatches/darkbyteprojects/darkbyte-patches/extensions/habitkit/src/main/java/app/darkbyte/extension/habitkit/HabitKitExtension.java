package app.darkbyte.extension.habitkit;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

/**
 * Injects a fake active RevenueCat entitlement into the map that purchases_flutter
 * sends to the Flutter layer, so free users are treated as premium.
 *
 * The exact entitlement identifier HabitKit checks is case-ambiguous in the AOT
 * snapshot, so we inject under every likely id and match each entry's "identifier"
 * field to its key to keep EntitlementInfo.fromJson valid.
 */
@SuppressWarnings({"unused", "unchecked"})
public class HabitKitExtension {

    private static final String[] ENTITLEMENT_IDS = {
            "pro", "Pro", "premium", "Premium", "plus", "Plus", "rc_premium"
    };

    public static Map<String, Object> injectEntitlement(Map<String, Object> original) {
        HashMap<String, Object> result = new HashMap<>(original);

        HashMap<String, Object> allMap = new HashMap<>();
        Object allObj = result.get("all");
        if (allObj instanceof Map) {
            allMap.putAll((Map<String, Object>) allObj);
        }

        HashMap<String, Object> activeMap = new HashMap<>();
        Object activeObj = result.get("active");
        if (activeObj instanceof Map) {
            activeMap.putAll((Map<String, Object>) activeObj);
        }

        for (String id : ENTITLEMENT_IDS) {
            Map<String, Object> ent = buildEntitlement(id);
            allMap.put(id, ent);
            activeMap.put(id, ent);
        }

        result.put("all", allMap);
        result.put("active", activeMap);
        return result;
    }

    /**
     * Separately forges a lifetime non-subscription transaction record.
     * HabitKit's "hasLifetime"/"ownsLifetime" check appears to read purchase
     * history (non_subscriptions) rather than entitlements.active, so this
     * targets that map independently when the native extension call site
     * passes the full CustomerInfo-shaped map instead of just "entitlements".
     */
    public static Map<String, Object> injectNonSubscriptionTransaction(Map<String, Object> original) {
        HashMap<String, Object> result = new HashMap<>(original);

        java.util.List<Object> txList = new java.util.ArrayList<>();
        Object existing = result.get("nonSubscriptionTransactions");
        if (existing instanceof java.util.List) {
            txList.addAll((java.util.List<Object>) existing);
        }

        txList.add(buildLifetimeTransaction());
        result.put("nonSubscriptionTransactions", txList);
        return result;
    }

    private static Map<String, Object> buildLifetimeTransaction() {
        String now = getCurrentDate();
        long nowMillis = new Date().getTime();

        HashMap<String, Object> tx = new HashMap<>();
        tx.put("productIdentifier", "$rc_lifetime");
        tx.put("purchaseDate", now);
        tx.put("purchaseDateMillis", nowMillis);
        tx.put("transactionIdentifier", "darkbyte_lifetime_" + nowMillis);
        tx.put("store", "PLAY_STORE");
        tx.put("isSandbox", false);
        return tx;
    }

    private static Map<String, Object> buildEntitlement(String identifier) {
        String now = getCurrentDate();
        long nowMillis = new Date().getTime();

        HashMap<String, Object> e = new HashMap<>();
        e.put("identifier", identifier);
        e.put("isActive", true);
        e.put("willRenew", false);
        e.put("periodType", "NORMAL");
        e.put("store", "PLAY_STORE");
        e.put("productIdentifier", "$rc_lifetime");
        e.put("productPlanIdentifier", null);
        e.put("ownershipType", "PURCHASED");
        e.put("verification", "NOT_REQUESTED");
        e.put("latestPurchaseDate", now);
        e.put("latestPurchaseDateMillis", nowMillis);
        e.put("originalPurchaseDate", now);
        e.put("originalPurchaseDateMillis", nowMillis);
        e.put("expirationDate", null);
        e.put("expirationDateMillis", null);
        e.put("unsubscribeDetectedAt", null);
        e.put("unsubscribeDetectedAtMillis", null);
        e.put("billingIssueDetectedAt", null);
        e.put("billingIssueDetectedAtMillis", null);
        e.put("isSandbox", false);
        return e;
    }

    private static String getCurrentDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        return sdf.format(new Date());
    }

    /**
     * Injects a fake lifetime non-subscription transaction directly into the
     * raw backend JSONObject that CustomerInfo stores as subscriberJSONObject.
     * CustomerInfo$allPurchasedSkus$2 (and likely hasLifetime/ownsLifetime in
     * the Dart layer) reads subscriberJSONObject.getJSONObject("non_subscriptions")
     * directly via org.json, not through the Kotlin entitlements map — so this
     * has to target the raw JSON itself, upstream of that parse.
     */
    public static JSONObject injectNonSubscriptionsJson(JSONObject original) {
        try {
            JSONObject nonSubs;
            if (original.has("non_subscriptions")) {
                nonSubs = original.getJSONObject("non_subscriptions");
            } else {
                nonSubs = new JSONObject();
            }

            String now = getCurrentDate();
            long nowMillis = new Date().getTime();

            org.json.JSONArray txArray = new org.json.JSONArray();
            JSONObject tx = new JSONObject();
            tx.put("id", "darkbyte_lifetime_" + nowMillis);
            tx.put("is_sandbox", false);
            tx.put("original_purchase_date", now);
            tx.put("purchase_date", now);
            tx.put("store", "play_store");
            txArray.put(tx);

            nonSubs.put("$rc_lifetime", txArray);
            original.put("non_subscriptions", nonSubs);
        } catch (Exception ignored) {
            // malformed or absent JSON — leave original untouched rather than crash
        }
        return original;
    }
}