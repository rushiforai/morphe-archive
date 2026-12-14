package arpit.morphe.extension.macrofactor.premium;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

import app.morphe.extension.shared.Logger;

/**
 * Runtime hook injected by the "Unlock Premium (Root)" patch into RevenueCat's
 * {@code CustomerInfoFactory.buildCustomerInfo} overload.
 *
 * <p>Rewrites the subscriber JSON so the SDK parses an active premium entitlement, while
 * leaving anything the backend genuinely reports intact: real subscriber dates, products
 * bought through another product id and active genuine entitlements are never overwritten.
 * Only missing keys, our own fake product/entitlement and expired entitlements are
 * (re)filled. This keeps a legitimate subscriber's purchase history untouched.
 *
 * <p>Context-free on purpose: it may run before the activity hook sets the context.
 */
@SuppressWarnings("unused")
public class UnlockPremiumPatch {

    /**
     * The workouts subscription product. Zero occurrences in the app's DEX/binaries means
     * the id is not validated client-side (it is a RevenueCat dashboard/server-side id).
     */
    private static final String PRODUCT_ID = "com.sbs.train.subscription.1";

    /**
     * Entitlement ids to activate. {@code subscription_workouts} is the app-specific id
     * found in the app binary; {@code subscription} is added for parity with the upstream
     * implementation.
     */
    private static final String[] ENTITLEMENT_IDS = {
            "subscription_workouts",
            "subscription"
    };

    private static final String DATE_PATTERN = "yyyy-MM-dd'T'HH:mm:ss'Z'";

    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");

    /**
     * Injection point. Called with the raw parsed customer-info body before the SDK
     * validates or reads it.
     *
     * @param json the {@code subscriber}-containing customer info JSON, may be null
     *             (the SDK's own null check runs after this hook).
     */
    public static void updateCustomerInfo(JSONObject json) {
        if (json == null) {
            return;
        }

        try {
            JSONObject subscriber = json.optJSONObject("subscriber");
            if (subscriber == null) {
                return;
            }

            String pastDate = pastDateFromSeed(subscriber.optString("original_app_user_id", ""));
            String futureDate = oneYearFuture();

            // `first_seen` is read with getString() by the SDK and must be present and
            // ISO8601-parseable, but a genuine value must survive untouched. Fill these
            // only when the backend omitted them (missing, JSON null or empty string).
            putIfBlank(subscriber, "first_seen", pastDate);
            putIfBlank(subscriber, "original_purchase_date", pastDate);

            JSONObject subscriptions = subscriber.optJSONObject("subscriptions");
            if (subscriptions == null) {
                subscriptions = new JSONObject();
                subscriber.put("subscriptions", subscriptions);
            }

            // A product with this id is either ours or a genuine purchase of the same
            // product: roll its expiry forward and keep the recorded purchase dates.
            JSONObject product = subscriptions.optJSONObject(PRODUCT_ID);
            if (product == null) {
                subscriptions.put(PRODUCT_ID, newFakeProduct(pastDate, futureDate));
            } else {
                product.put("expires_date", futureDate);
            }

            JSONObject entitlements = subscriber.optJSONObject("entitlements");
            if (entitlements == null) {
                entitlements = new JSONObject();
                subscriber.put("entitlements", entitlements);
            }
            for (String entitlementId : ENTITLEMENT_IDS) {
                JSONObject entitlement = entitlements.optJSONObject(entitlementId);
                if (entitlement == null) {
                    // Missing: inject the fake entitlement.
                    entitlements.put(entitlementId, newFakeEntitlement(pastDate, futureDate));
                } else if (PRODUCT_ID.equals(entitlement.optString("product_identifier"))) {
                    // Ours: refresh the expiry only; the purchase date stays.
                    entitlement.put("expires_date", futureDate);
                } else if (!isActive(entitlement)) {
                    // A genuine entitlement from another product that has expired: replace it.
                    entitlements.put(entitlementId, newFakeEntitlement(pastDate, futureDate));
                }
                // Otherwise: an active genuine purchase — leave it untouched.
            }
        } catch (Exception ex) {
            // This hook runs before the SDK's own validation; never break the parse.
            Logger.printException(
                    () -> "Failed to unlock MacroFactor Workouts premium", ex);
        }
    }

    /**
     * Complete fake product object. `original_purchase_date`, `is_sandbox` and `store`
     * are required by EntitlementInfoFactoriesKt.buildEntitlementInfo; a missing key
     * makes the SDK throw while parsing.
     */
    private static JSONObject newFakeProduct(String pastDate, String futureDate) throws JSONException {
        JSONObject product = new JSONObject();
        product.put("original_purchase_date", pastDate);
        product.put("purchase_date", pastDate);
        product.put("expires_date", futureDate);
        product.put("is_sandbox", false);
        product.put("period_type", "normal");
        product.put("ownership_type", "PURCHASED");
        product.put("store", "play_store");
        product.put("refunded_at", JSONObject.NULL);
        product.put("unsubscribe_detected_at", JSONObject.NULL);
        product.put("grace_period_expires_date", JSONObject.NULL);
        product.put("billing_issues_detected_at", JSONObject.NULL);
        product.put("auto_resume_date", JSONObject.NULL);
        return product;
    }

    /**
     * Fake entitlement pointing at the fake product. `product_identifier` must match a key
     * in `subscriptions` or the SDK silently drops the entitlement; `purchase_date` is
     * required.
     */
    private static JSONObject newFakeEntitlement(String pastDate, String futureDate) throws JSONException {
        JSONObject entitlement = new JSONObject();
        entitlement.put("product_identifier", PRODUCT_ID);
        entitlement.put("purchase_date", pastDate);
        entitlement.put("expires_date", futureDate);
        entitlement.put("grace_period_expires_date", JSONObject.NULL);
        return entitlement;
    }

    /**
     * Writes {@code value} only when the key is missing, JSON null or an empty string, so a
     * genuine backend value is preserved.
     */
    private static void putIfBlank(JSONObject object, String key, String value) throws JSONException {
        Object existing = object.opt(key);
        if (existing == null
                || JSONObject.NULL.equals(existing)
                || (existing instanceof String && ((String) existing).isEmpty())) {
            object.put(key, value);
        }
    }

    /**
     * Whether an entitlement is currently active. A missing, JSON-null or empty
     * `expires_date` means a lifetime purchase; an unparseable date is treated as active
     * so a genuine purchase is never overwritten.
     */
    private static boolean isActive(JSONObject entitlement) {
        Object expires = entitlement.opt("expires_date");
        if (expires == null || JSONObject.NULL.equals(expires)) {
            return true;
        }

        String expiresDate = expires.toString();
        if (expiresDate.isEmpty()) {
            return true;
        }

        try {
            return parse(expiresDate).after(new Date());
        } catch (ParseException ex) {
            return true;
        }
    }

    private static Date parse(String value) throws ParseException {
        SimpleDateFormat format = new SimpleDateFormat(DATE_PATTERN, Locale.US);
        format.setTimeZone(UTC);
        return format.parse(value);
    }

    private static String oneYearFuture() {
        Calendar calendar = Calendar.getInstance(UTC, Locale.US);
        calendar.add(Calendar.YEAR, 1);
        return format(calendar.getTime());
    }

    /**
     * Deterministic past date in 2025 seeded from the user id, so the fake purchase date
     * stays stable across launches for a given install.
     */
    private static String pastDateFromSeed(String seed) {
        Calendar calendar = Calendar.getInstance(UTC, Locale.US);
        calendar.set(Calendar.YEAR, 2025);
        calendar.set(Calendar.MONTH, Calendar.JANUARY);
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        calendar.add(Calendar.DAY_OF_YEAR, Math.floorMod(seed.hashCode(), 365));
        return format(calendar.getTime());
    }

    private static String format(Date date) {
        SimpleDateFormat format = new SimpleDateFormat(DATE_PATTERN, Locale.US);
        format.setTimeZone(UTC);
        return format.format(date);
    }
}
