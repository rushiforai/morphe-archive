package app.w0nderh0y.extension;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

@SuppressWarnings("unused")
public final class FlickerMeterExtension {

    private static final String[] ENTITLEMENT_IDENTIFIERS = {
        "pro", "Full Access", "full_access", "premium", "lifetime"
    };

    private static final String[] PRODUCT_IDENTIFIERS = {
        "iapfel", "iapfel1", "iapfel2", "iapfel3", "lifetime"
    };

    private static final String[] LIFETIME_PRODUCT_IDENTIFIERS = {
        "iapfel", "lifetime"
    };

    private static final String EXPIRATION_DATE = "2100-01-01T00:00:00.000Z";
    private static final long EXPIRATION_MILLIS = 4102444800000L;
    private static final String DATE_PATTERN = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'";

    private FlickerMeterExtension() {
    }

    public static Object patchCustomerInfo(Object value) {
        if (!(value instanceof Map)) {
            return value;
        }

        long now = System.currentTimeMillis();
        String nowString = formatIso(now);
        LinkedHashMap<Object, Object> root = copyMap(value);

        LinkedHashMap<Object, Object> entitlements = copyMap(root.get("entitlements"));
        LinkedHashMap<Object, Object> allEntitlements = copyMap(entitlements.get("all"));
        LinkedHashMap<Object, Object> activeEntitlements = copyMap(entitlements.get("active"));

        for (int i = 0; i < ENTITLEMENT_IDENTIFIERS.length; i++) {
            String identifier = ENTITLEMENT_IDENTIFIERS[i];
            String productIdentifier = productForEntitlement(i, identifier);
            boolean renews = !"lifetime".equals(identifier);
            Map<Object, Object> entitlement = buildEntitlement(
                identifier,
                productIdentifier,
                now,
                nowString,
                renews
            );
            allEntitlements.put(identifier, entitlement);
            activeEntitlements.put(identifier, entitlement);
        }
        entitlements.put("all", allEntitlements);
        entitlements.put("active", activeEntitlements);
        entitlements.put("verification", "VERIFIED");
        root.put("entitlements", entitlements);

        LinkedHashSet<Object> activeSubscriptions = copySet(root.get("activeSubscriptions"));
        LinkedHashSet<Object> purchasedProductIdentifiers = copySet(root.get("allPurchasedProductIdentifiers"));
        LinkedHashMap<Object, Object> subscriptions = copyMap(root.get("subscriptionsByProductIdentifier"));
        LinkedHashMap<Object, Object> allPurchaseDates = copyMap(root.get("allPurchaseDates"));
        LinkedHashMap<Object, Object> allExpirationDates = copyMap(root.get("allExpirationDates"));
        LinkedHashMap<Object, Object> allPurchaseDatesMillis = copyMap(root.get("allPurchaseDatesMillis"));
        LinkedHashMap<Object, Object> allExpirationDatesMillis = copyMap(root.get("allExpirationDatesMillis"));

        for (String productIdentifier : PRODUCT_IDENTIFIERS) {
            boolean renews = !isLifetimeProduct(productIdentifier);
            activeSubscriptions.add(productIdentifier);
            purchasedProductIdentifiers.add(productIdentifier);
            subscriptions.put(
                productIdentifier,
                buildSubscription(productIdentifier, nowString, renews)
            );
            allPurchaseDates.put(productIdentifier, nowString);
            allPurchaseDatesMillis.put(productIdentifier, now);
            allExpirationDates.put(productIdentifier, EXPIRATION_DATE);
            allExpirationDatesMillis.put(productIdentifier, EXPIRATION_MILLIS);
        }

        root.put("activeSubscriptions", new ArrayList<Object>(activeSubscriptions));
        root.put("allPurchasedProductIdentifiers", new ArrayList<Object>(purchasedProductIdentifiers));
        root.put("subscriptionsByProductIdentifier", subscriptions);
        root.put("allPurchaseDates", allPurchaseDates);
        root.put("allExpirationDates", allExpirationDates);
        root.put("allPurchaseDatesMillis", allPurchaseDatesMillis);
        root.put("allExpirationDatesMillis", allExpirationDatesMillis);
        root.put("latestExpirationDate", EXPIRATION_DATE);
        root.put("latestExpirationDateMillis", EXPIRATION_MILLIS);

        if (root.get("originalPurchaseDate") == null) {
            root.put("originalPurchaseDate", nowString);
        }
        if (root.get("originalPurchaseDateMillis") == null) {
            root.put("originalPurchaseDateMillis", now);
        }
        if (root.get("originalAppUserId") == null) {
            root.put("originalAppUserId", "morphe-flicker-meter");
        }

        List<Object> transactions = copyList(root.get("nonSubscriptionTransactions"));
        for (String productIdentifier : LIFETIME_PRODUCT_IDENTIFIERS) {
            if (!containsProduct(transactions, productIdentifier)) {
                transactions.add(buildTransaction(productIdentifier, now, nowString));
            }
        }
        root.put("nonSubscriptionTransactions", transactions);

        return root;
    }

    private static Map<Object, Object> buildEntitlement(
        String identifier,
        String productIdentifier,
        long now,
        String nowString,
        boolean renews
    ) {
        LinkedHashMap<Object, Object> entitlement = new LinkedHashMap<>();
        entitlement.put("identifier", identifier);
        entitlement.put("isActive", Boolean.TRUE);
        entitlement.put("willRenew", Boolean.valueOf(renews));
        entitlement.put("periodType", "NORMAL");
        entitlement.put("latestPurchaseDateMillis", now);
        entitlement.put("latestPurchaseDate", nowString);
        entitlement.put("originalPurchaseDateMillis", now);
        entitlement.put("originalPurchaseDate", nowString);
        entitlement.put("expirationDateMillis", EXPIRATION_MILLIS);
        entitlement.put("expirationDate", EXPIRATION_DATE);
        entitlement.put("store", "PLAY_STORE");
        entitlement.put("productIdentifier", productIdentifier);
        entitlement.put("productPlanIdentifier", null);
        entitlement.put("isSandbox", Boolean.FALSE);
        entitlement.put("unsubscribeDetectedAt", null);
        entitlement.put("unsubscribeDetectedAtMillis", null);
        entitlement.put("billingIssueDetectedAt", null);
        entitlement.put("billingIssueDetectedAtMillis", null);
        entitlement.put("ownershipType", "PURCHASED");
        entitlement.put("verification", "VERIFIED");
        return entitlement;
    }

    private static Map<Object, Object> buildSubscription(
        String productIdentifier,
        String nowString,
        boolean renews
    ) {
        LinkedHashMap<Object, Object> subscription = new LinkedHashMap<>();
        subscription.put("productIdentifier", productIdentifier);
        subscription.put("purchaseDate", nowString);
        subscription.put("originalPurchaseDate", nowString);
        subscription.put("expiresDate", EXPIRATION_DATE);
        subscription.put("store", "PLAY_STORE");
        subscription.put("unsubscribeDetectedAt", null);
        subscription.put("isSandbox", Boolean.FALSE);
        subscription.put("billingIssuesDetectedAt", null);
        subscription.put("gracePeriodExpiresDate", null);
        subscription.put("ownershipType", "PURCHASED");
        subscription.put("periodType", "NORMAL");
        subscription.put("refundedAt", null);
        subscription.put("storeTransactionId", "morphe-" + productIdentifier);
        subscription.put("isActive", Boolean.TRUE);
        subscription.put("willRenew", Boolean.valueOf(renews));
        subscription.put("autoResumeDate", null);
        subscription.put("displayName", "Full Access");
        subscription.put("managementURL", null);
        subscription.put("productPlanIdentifier", null);
        return subscription;
    }

    private static Map<Object, Object> buildTransaction(
        String productIdentifier,
        long now,
        String nowString
    ) {
        String transactionId = "morphe-" + productIdentifier;
        LinkedHashMap<Object, Object> transaction = new LinkedHashMap<>();
        transaction.put("transactionIdentifier", transactionId);
        transaction.put("revenueCatId", transactionId);
        transaction.put("productIdentifier", productIdentifier);
        transaction.put("productId", productIdentifier);
        transaction.put("purchaseDateMillis", now);
        transaction.put("purchaseDate", nowString);
        return transaction;
    }

    private static String productForEntitlement(int index, String identifier) {
        if ("lifetime".equals(identifier)) {
            return "iapfel";
        }
        switch (index) {
            case 0:
                return "iapfel1";
            case 1:
                return "iapfel1";
            case 2:
                return "iapfel2";
            case 3:
                return "iapfel3";
            default:
                return "iapfel1";
        }
    }

    private static boolean isLifetimeProduct(String productIdentifier) {
        for (String lifetimeProduct : LIFETIME_PRODUCT_IDENTIFIERS) {
            if (lifetimeProduct.equals(productIdentifier)) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsProduct(List<Object> transactions, String productIdentifier) {
        for (Object item : transactions) {
            if (!(item instanceof Map)) {
                continue;
            }
            Map<?, ?> transaction = (Map<?, ?>) item;
            if (productIdentifier.equals(transaction.get("productIdentifier"))
                || productIdentifier.equals(transaction.get("productId"))) {
                return true;
            }
        }
        return false;
    }

    private static String formatIso(long millis) {
        SimpleDateFormat format = new SimpleDateFormat(DATE_PATTERN, Locale.US);
        format.setTimeZone(TimeZone.getTimeZone("UTC"));
        return format.format(new Date(millis));
    }

    private static LinkedHashMap<Object, Object> copyMap(Object value) {
        LinkedHashMap<Object, Object> result = new LinkedHashMap<>();
        if (value instanceof Map) {
            result.putAll((Map<?, ?>) value);
        }
        return result;
    }

    private static LinkedHashSet<Object> copySet(Object value) {
        LinkedHashSet<Object> result = new LinkedHashSet<>();
        if (value instanceof Collection) {
            result.addAll((Collection<?>) value);
        }
        return result;
    }

    private static List<Object> copyList(Object value) {
        List<Object> result = new ArrayList<>();
        if (value instanceof Collection) {
            result.addAll((Collection<?>) value);
        }
        return result;
    }
}
