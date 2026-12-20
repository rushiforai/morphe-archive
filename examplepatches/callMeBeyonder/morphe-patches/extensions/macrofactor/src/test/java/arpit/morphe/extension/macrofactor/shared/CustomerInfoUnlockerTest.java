package arpit.morphe.extension.macrofactor.shared;

import org.json.JSONObject;
import org.junit.Test;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class CustomerInfoUnlockerTest {

    private static final String WORKOUTS_PRODUCT_ID = "com.sbs.train.subscription.1";
    private static final String[] WORKOUTS_ENTITLEMENTS = {
            "subscription_workouts",
            "subscription"
    };

    private static final String DIET_PRODUCT_ID = "com.sbs.diet.1y0599.2w0";
    private static final String[] DIET_ENTITLEMENTS = {
            "subscription",
            "subscription_workouts"
    };

    private static final String DATE_PATTERN = "yyyy-MM-dd'T'HH:mm:ss'Z'";
    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");

    @Test
    public void emptySubscriberCreatesCompleteFakeProductAndEntitlements() throws Exception {
        JSONObject json = new JSONObject().put("subscriber", new JSONObject());

        CustomerInfoUnlocker.updateCustomerInfo(json, WORKOUTS_PRODUCT_ID, WORKOUTS_ENTITLEMENTS);

        JSONObject subscriber = json.getJSONObject("subscriber");
        String pastDate = "2025-01-01T00:00:00Z";
        assertEquals(pastDate, subscriber.getString("first_seen"));
        assertEquals(pastDate, subscriber.getString("original_purchase_date"));

        JSONObject subscriptions = subscriber.getJSONObject("subscriptions");
        assertEquals(1, subscriptions.length());
        JSONObject product = subscriptions.getJSONObject(WORKOUTS_PRODUCT_ID);
        assertFakeProduct(product, pastDate);
        String futureDate = product.getString("expires_date");
        assertTrue(parseDate(futureDate).after(new Date()));

        JSONObject entitlements = subscriber.getJSONObject("entitlements");
        assertEquals(WORKOUTS_ENTITLEMENTS.length, entitlements.length());
        for (String entitlementId : WORKOUTS_ENTITLEMENTS) {
            assertFakeEntitlement(
                    entitlements.getJSONObject(entitlementId),
                    WORKOUTS_PRODUCT_ID,
                    pastDate,
                    futureDate
            );
        }
    }

    @Test
    public void productIdAndEntitlementIdsAreParameterized() throws Exception {
        JSONObject json = new JSONObject().put("subscriber", new JSONObject());

        CustomerInfoUnlocker.updateCustomerInfo(json, DIET_PRODUCT_ID, DIET_ENTITLEMENTS);

        JSONObject subscriber = json.getJSONObject("subscriber");
        JSONObject subscriptions = subscriber.getJSONObject("subscriptions");
        assertEquals(1, subscriptions.length());
        JSONObject product = subscriptions.getJSONObject(DIET_PRODUCT_ID);
        assertEquals("play_store", product.getString("store"));
        String futureDate = product.getString("expires_date");

        JSONObject entitlements = subscriber.getJSONObject("entitlements");
        assertEquals(DIET_ENTITLEMENTS.length, entitlements.length());
        for (String entitlementId : DIET_ENTITLEMENTS) {
            assertFakeEntitlement(
                    entitlements.getJSONObject(entitlementId),
                    DIET_PRODUCT_ID,
                    "2025-01-01T00:00:00Z",
                    futureDate
            );
        }
    }

    @Test
    public void preservesGenuineSubscriberDatesAndExistingMaps() throws Exception {
        JSONObject subscriptions = new JSONObject();
        JSONObject genuineProduct = new JSONObject()
                .put("original_purchase_date", "2020-01-02T03:04:05Z")
                .put("purchase_date", "2020-01-02T03:04:05Z")
                .put("expires_date", "2099-01-01T00:00:00Z")
                .put("store", "app_store");
        subscriptions.put("genuine.product", genuineProduct);

        JSONObject entitlements = new JSONObject();
        JSONObject genuineEntitlement = new JSONObject()
                .put("product_identifier", "genuine.product")
                .put("purchase_date", "2020-01-02T03:04:05Z")
                .put("expires_date", "2099-01-01T00:00:00Z");
        entitlements.put("other_entitlement", genuineEntitlement);

        JSONObject subscriber = new JSONObject()
                .put("original_app_user_id", "user-123")
                .put("first_seen", "2021-02-03T04:05:06Z")
                .put("original_purchase_date", "2021-02-04T05:06:07Z")
                .put("subscriptions", subscriptions)
                .put("entitlements", entitlements);
        JSONObject json = new JSONObject().put("subscriber", subscriber);

        CustomerInfoUnlocker.updateCustomerInfo(json, WORKOUTS_PRODUCT_ID, WORKOUTS_ENTITLEMENTS);

        assertEquals("2021-02-03T04:05:06Z", subscriber.getString("first_seen"));
        assertEquals("2021-02-04T05:06:07Z", subscriber.getString("original_purchase_date"));
        assertSame(subscriptions, subscriber.optJSONObject("subscriptions"));
        assertSame(entitlements, subscriber.optJSONObject("entitlements"));
        assertSame(genuineProduct, subscriptions.optJSONObject("genuine.product"));
        assertEquals("2020-01-02T03:04:05Z", genuineProduct.getString("original_purchase_date"));
        assertEquals("2020-01-02T03:04:05Z", genuineProduct.getString("purchase_date"));
        assertEquals("2099-01-01T00:00:00Z", genuineProduct.getString("expires_date"));
        assertEquals("app_store", genuineProduct.getString("store"));
        assertSame(genuineEntitlement, entitlements.optJSONObject("other_entitlement"));
        assertEquals("genuine.product", genuineEntitlement.getString("product_identifier"));
        assertEquals("2099-01-01T00:00:00Z", genuineEntitlement.getString("expires_date"));
        assertNotNull(subscriptions.optJSONObject(WORKOUTS_PRODUCT_ID));
    }

    @Test
    public void existingMapsNotReplaced() throws Exception {
        JSONObject subscriptions = new JSONObject();
        JSONObject entitlements = new JSONObject();
        JSONObject subscriber = new JSONObject()
                .put("subscriptions", subscriptions)
                .put("entitlements", entitlements);
        JSONObject json = new JSONObject().put("subscriber", subscriber);

        CustomerInfoUnlocker.updateCustomerInfo(json, WORKOUTS_PRODUCT_ID, WORKOUTS_ENTITLEMENTS);

        assertSame(subscriptions, subscriber.optJSONObject("subscriptions"));
        assertSame(entitlements, subscriber.optJSONObject("entitlements"));
        assertTrue(subscriptions.has(WORKOUTS_PRODUCT_ID));
        assertTrue(entitlements.has("subscription_workouts"));
        assertTrue(entitlements.has("subscription"));
    }

    @Test
    public void activeGenuineEntitlementForOtherProductUntouched() throws Exception {
        JSONObject genuineEntitlement = new JSONObject()
                .put("product_identifier", "com.other.product")
                .put("purchase_date", "2020-05-06T07:08:09Z")
                .put("expires_date", "2099-01-01T00:00:00Z")
                .put("grace_period_expires_date", JSONObject.NULL);
        JSONObject entitlements = new JSONObject()
                .put("subscription_workouts", genuineEntitlement);
        JSONObject subscriber = new JSONObject()
                .put("entitlements", entitlements);
        JSONObject json = new JSONObject().put("subscriber", subscriber);

        CustomerInfoUnlocker.updateCustomerInfo(json, WORKOUTS_PRODUCT_ID, WORKOUTS_ENTITLEMENTS);

        assertSame(genuineEntitlement, entitlements.optJSONObject("subscription_workouts"));
        assertEquals("com.other.product", genuineEntitlement.getString("product_identifier"));
        assertEquals("2020-05-06T07:08:09Z", genuineEntitlement.getString("purchase_date"));
        assertEquals("2099-01-01T00:00:00Z", genuineEntitlement.getString("expires_date"));
        assertEquals(JSONObject.NULL, genuineEntitlement.get("grace_period_expires_date"));
        assertNotNull(subscriptionsOf(subscriber).optJSONObject(WORKOUTS_PRODUCT_ID));
    }

    @Test
    public void expiredGenuineEntitlementReplaced() throws Exception {
        JSONObject expiredEntitlement = new JSONObject()
                .put("product_identifier", "com.other.product")
                .put("purchase_date", "2020-05-06T07:08:09Z")
                .put("expires_date", "2021-01-01T00:00:00Z");
        JSONObject entitlements = new JSONObject()
                .put("subscription_workouts", expiredEntitlement);
        JSONObject subscriber = new JSONObject()
                .put("original_app_user_id", "user-abc")
                .put("entitlements", entitlements);
        JSONObject json = new JSONObject().put("subscriber", subscriber);

        CustomerInfoUnlocker.updateCustomerInfo(json, WORKOUTS_PRODUCT_ID, WORKOUTS_ENTITLEMENTS);

        JSONObject replacement = entitlements.getJSONObject("subscription_workouts");
        assertFalse(replacement == expiredEntitlement);
        String pastDate = deterministicDate("user-abc");
        String futureDate = replacement.getString("expires_date");
        assertFakeEntitlement(replacement, WORKOUTS_PRODUCT_ID, pastDate, futureDate);
        assertTrue(parseDate(futureDate).after(new Date()));
    }

    @Test
    public void lifetimeGenuineEntitlementPreserved() throws Exception {
        JSONObject missingExpiry = new JSONObject()
                .put("product_identifier", "com.other.product")
                .put("purchase_date", "2020-05-06T07:08:09Z");
        JSONObject nullExpiry = new JSONObject()
                .put("product_identifier", "com.other.product")
                .put("purchase_date", "2020-05-06T07:08:09Z")
                .put("expires_date", JSONObject.NULL);
        JSONObject entitlements = new JSONObject()
                .put("subscription_workouts", missingExpiry)
                .put("subscription", nullExpiry);
        JSONObject json = new JSONObject()
                .put("subscriber", new JSONObject().put("entitlements", entitlements));

        CustomerInfoUnlocker.updateCustomerInfo(json, WORKOUTS_PRODUCT_ID, WORKOUTS_ENTITLEMENTS);

        assertSame(missingExpiry, entitlements.optJSONObject("subscription_workouts"));
        assertEquals("com.other.product", missingExpiry.getString("product_identifier"));
        assertEquals("2020-05-06T07:08:09Z", missingExpiry.getString("purchase_date"));
        assertFalse(missingExpiry.has("expires_date"));

        assertSame(nullExpiry, entitlements.optJSONObject("subscription"));
        assertEquals("com.other.product", nullExpiry.getString("product_identifier"));
        assertEquals("2020-05-06T07:08:09Z", nullExpiry.getString("purchase_date"));
        assertTrue(nullExpiry.has("expires_date"));
        assertTrue(nullExpiry.isNull("expires_date"));
    }

    @Test
    public void ourExistingEntryRefreshedWithoutChangingPurchaseDatesAndIsIdempotent() throws Exception {
        JSONObject existingProduct = new JSONObject()
                .put("original_purchase_date", "2022-03-04T05:06:07Z")
                .put("purchase_date", "2022-03-04T05:06:07Z")
                .put("expires_date", "2023-03-04T05:06:07Z")
                .put("store", "play_store");
        JSONObject existingEntitlement = new JSONObject()
                .put("product_identifier", WORKOUTS_PRODUCT_ID)
                .put("purchase_date", "2022-03-04T05:06:07Z")
                .put("expires_date", "2023-03-04T05:06:07Z");
        JSONObject subscriptions = new JSONObject().put(WORKOUTS_PRODUCT_ID, existingProduct);
        JSONObject entitlements = new JSONObject()
                .put("subscription_workouts", existingEntitlement);
        JSONObject subscriber = new JSONObject()
                .put("original_app_user_id", "stable-user")
                .put("subscriptions", subscriptions)
                .put("entitlements", entitlements);
        JSONObject json = new JSONObject().put("subscriber", subscriber);

        CustomerInfoUnlocker.updateCustomerInfo(json, WORKOUTS_PRODUCT_ID, WORKOUTS_ENTITLEMENTS);
        String firstProductExpiry = existingProduct.getString("expires_date");
        String firstEntitlementExpiry = existingEntitlement.getString("expires_date");
        assertEquals(firstProductExpiry, firstEntitlementExpiry);

        CustomerInfoUnlocker.updateCustomerInfo(json, WORKOUTS_PRODUCT_ID, WORKOUTS_ENTITLEMENTS);
        String secondProductExpiry = existingProduct.getString("expires_date");
        String secondEntitlementExpiry = existingEntitlement.getString("expires_date");

        assertSame(existingProduct, subscriptions.optJSONObject(WORKOUTS_PRODUCT_ID));
        assertSame(existingEntitlement, entitlements.optJSONObject("subscription_workouts"));
        assertEquals("2022-03-04T05:06:07Z", existingProduct.getString("original_purchase_date"));
        assertEquals("2022-03-04T05:06:07Z", existingProduct.getString("purchase_date"));
        assertEquals("play_store", existingProduct.getString("store"));
        assertEquals("2022-03-04T05:06:07Z", existingEntitlement.getString("purchase_date"));
        assertEquals(secondProductExpiry, secondEntitlementExpiry);
        assertEquals(1, subscriptions.length());
        assertEquals(WORKOUTS_ENTITLEMENTS.length, entitlements.length());

        long delta = Math.abs(
                parseDate(secondProductExpiry).getTime() - parseDate(firstProductExpiry).getTime()
        );
        assertTrue("expiry should be stable across immediate repeat calls", delta <= 2000L);
        assertTrue(parseDate(secondProductExpiry).after(new Date()));
    }

    @Test
    public void lifetimeEntryOnOurProductIdPreservedWithNullExpiry() throws Exception {
        JSONObject product = new JSONObject()
                .put("original_purchase_date", "2022-03-04T05:06:07Z")
                .put("purchase_date", "2022-03-04T05:06:07Z")
                .put("expires_date", JSONObject.NULL);
        JSONObject entitlement = new JSONObject()
                .put("product_identifier", WORKOUTS_PRODUCT_ID)
                .put("purchase_date", "2022-03-04T05:06:07Z");
        JSONObject subscriptions = new JSONObject().put(WORKOUTS_PRODUCT_ID, product);
        JSONObject entitlements = new JSONObject()
                .put("subscription_workouts", entitlement);
        JSONObject json = new JSONObject().put("subscriber", new JSONObject()
                .put("subscriptions", subscriptions)
                .put("entitlements", entitlements));

        CustomerInfoUnlocker.updateCustomerInfo(json, WORKOUTS_PRODUCT_ID, WORKOUTS_ENTITLEMENTS);

        assertSame(product, subscriptions.optJSONObject(WORKOUTS_PRODUCT_ID));
        assertEquals("2022-03-04T05:06:07Z", product.getString("original_purchase_date"));
        assertEquals("2022-03-04T05:06:07Z", product.getString("purchase_date"));
        assertTrue(product.has("expires_date"));
        assertTrue(product.isNull("expires_date"));

        assertSame(entitlement, entitlements.optJSONObject("subscription_workouts"));
        assertEquals("2022-03-04T05:06:07Z", entitlement.getString("purchase_date"));
        assertFalse(entitlement.has("expires_date"));
    }

    @Test
    public void lifetimeEntryOnOurProductIdPreservedWithMissingExpiry() throws Exception {
        JSONObject product = new JSONObject()
                .put("original_purchase_date", "2022-03-04T05:06:07Z")
                .put("purchase_date", "2022-03-04T05:06:07Z");
        JSONObject entitlement = new JSONObject()
                .put("product_identifier", WORKOUTS_PRODUCT_ID)
                .put("purchase_date", "2022-03-04T05:06:07Z")
                .put("expires_date", JSONObject.NULL);
        JSONObject subscriptions = new JSONObject().put(WORKOUTS_PRODUCT_ID, product);
        JSONObject entitlements = new JSONObject()
                .put("subscription_workouts", entitlement);
        JSONObject json = new JSONObject().put("subscriber", new JSONObject()
                .put("subscriptions", subscriptions)
                .put("entitlements", entitlements));

        CustomerInfoUnlocker.updateCustomerInfo(json, WORKOUTS_PRODUCT_ID, WORKOUTS_ENTITLEMENTS);

        assertSame(product, subscriptions.optJSONObject(WORKOUTS_PRODUCT_ID));
        assertEquals("2022-03-04T05:06:07Z", product.getString("original_purchase_date"));
        assertEquals("2022-03-04T05:06:07Z", product.getString("purchase_date"));
        assertFalse(product.has("expires_date"));

        assertSame(entitlement, entitlements.optJSONObject("subscription_workouts"));
        assertEquals("2022-03-04T05:06:07Z", entitlement.getString("purchase_date"));
        assertTrue(entitlement.has("expires_date"));
        assertTrue(entitlement.isNull("expires_date"));
    }

    @Test
    public void malformedDatesHandledSafely() throws Exception {
        JSONObject malformedGenuineEntitlement = new JSONObject()
                .put("product_identifier", "com.other.product")
                .put("purchase_date", "2020-05-06T07:08:09Z")
                .put("expires_date", "not-a-date");
        JSONObject malformedProduct = new JSONObject()
                .put("original_purchase_date", "2022-03-04T05:06:07Z")
                .put("purchase_date", "2022-03-04T05:06:07Z")
                .put("expires_date", "garbage");
        JSONObject malformedOurEntitlement = new JSONObject()
                .put("product_identifier", WORKOUTS_PRODUCT_ID)
                .put("purchase_date", "2022-03-04T05:06:07Z")
                .put("expires_date", "also-garbage");
        JSONObject subscriptions = new JSONObject()
                .put(WORKOUTS_PRODUCT_ID, malformedProduct);
        JSONObject entitlements = new JSONObject()
                .put("subscription", malformedGenuineEntitlement)
                .put("subscription_workouts", malformedOurEntitlement);
        JSONObject json = new JSONObject().put("subscriber", new JSONObject()
                .put("subscriptions", subscriptions)
                .put("entitlements", entitlements));

        CustomerInfoUnlocker.updateCustomerInfo(json, WORKOUTS_PRODUCT_ID, WORKOUTS_ENTITLEMENTS);

        assertSame(malformedGenuineEntitlement, entitlements.optJSONObject("subscription"));
        assertEquals("not-a-date", malformedGenuineEntitlement.getString("expires_date"));

        String refreshedProductExpiry = malformedProduct.getString("expires_date");
        assertEquals(
                refreshedProductExpiry,
                malformedOurEntitlement.getString("expires_date")
        );
        assertTrue(parseDate(refreshedProductExpiry).after(new Date()));
    }

    @Test
    public void nullJsonAndSubscriberAreSafe() throws Exception {
        CustomerInfoUnlocker.updateCustomerInfo(null, WORKOUTS_PRODUCT_ID, WORKOUTS_ENTITLEMENTS);

        JSONObject withoutSubscriber = new JSONObject().put("other", "value");
        CustomerInfoUnlocker.updateCustomerInfo(
                withoutSubscriber, WORKOUTS_PRODUCT_ID, WORKOUTS_ENTITLEMENTS);
        assertEquals("value", withoutSubscriber.getString("other"));
        assertFalse(withoutSubscriber.has("subscriber"));

        JSONObject nullSubscriber = new JSONObject().put("subscriber", JSONObject.NULL);
        CustomerInfoUnlocker.updateCustomerInfo(
                nullSubscriber, WORKOUTS_PRODUCT_ID, WORKOUTS_ENTITLEMENTS);
        assertTrue(nullSubscriber.isNull("subscriber"));

        JSONObject nonObjectSubscriber = new JSONObject().put("subscriber", "not-an-object");
        CustomerInfoUnlocker.updateCustomerInfo(
                nonObjectSubscriber, WORKOUTS_PRODUCT_ID, WORKOUTS_ENTITLEMENTS);
        assertEquals("not-an-object", nonObjectSubscriber.getString("subscriber"));
    }

    @Test
    public void deterministicSeededPastDate() throws Exception {
        String seed = "stable-user-id";
        JSONObject first = new JSONObject().put(
                "subscriber", new JSONObject().put("original_app_user_id", seed));
        JSONObject second = new JSONObject().put(
                "subscriber", new JSONObject().put("original_app_user_id", seed));
        JSONObject otherSeed = new JSONObject().put(
                "subscriber", new JSONObject().put("original_app_user_id", "another-user"));

        CustomerInfoUnlocker.updateCustomerInfo(first, WORKOUTS_PRODUCT_ID, WORKOUTS_ENTITLEMENTS);
        CustomerInfoUnlocker.updateCustomerInfo(second, WORKOUTS_PRODUCT_ID, WORKOUTS_ENTITLEMENTS);
        CustomerInfoUnlocker.updateCustomerInfo(otherSeed, WORKOUTS_PRODUCT_ID, WORKOUTS_ENTITLEMENTS);

        String expected = deterministicDate(seed);
        assertEquals(expected, first.getJSONObject("subscriber").getString("first_seen"));
        assertEquals(expected, first.getJSONObject("subscriber").getString("original_purchase_date"));
        assertEquals(expected, second.getJSONObject("subscriber").getString("first_seen"));
        assertEquals(expected, second.getJSONObject("subscriber").getString("original_purchase_date"));
        assertEquals(
                deterministicDate("another-user"),
                otherSeed.getJSONObject("subscriber").getString("first_seen")
        );

        JSONObject emptySeed = new JSONObject().put("subscriber", new JSONObject());
        CustomerInfoUnlocker.updateCustomerInfo(emptySeed, WORKOUTS_PRODUCT_ID, WORKOUTS_ENTITLEMENTS);
        assertEquals(
                "2025-01-01T00:00:00Z",
                emptySeed.getJSONObject("subscriber").getString("first_seen")
        );
    }

    @Test
    public void expiryIsAboutOneYearInFuture() throws Exception {
        JSONObject json = new JSONObject().put("subscriber", new JSONObject());

        Date before = new Date();
        CustomerInfoUnlocker.updateCustomerInfo(json, WORKOUTS_PRODUCT_ID, WORKOUTS_ENTITLEMENTS);
        Date after = new Date();

        JSONObject subscriber = json.getJSONObject("subscriber");
        String expires = subscriber.getJSONObject("subscriptions")
                .getJSONObject(WORKOUTS_PRODUCT_ID)
                .getString("expires_date");
        Date expiry = parseDate(expires);

        Calendar expectedBefore = Calendar.getInstance(UTC, Locale.US);
        expectedBefore.setTime(before);
        expectedBefore.add(Calendar.YEAR, 1);
        Calendar expectedAfter = Calendar.getInstance(UTC, Locale.US);
        expectedAfter.setTime(after);
        expectedAfter.add(Calendar.YEAR, 1);

        assertFalse(expiry.before(new Date(expectedBefore.getTimeInMillis() - 2000L)));
        assertFalse(expiry.after(new Date(expectedAfter.getTimeInMillis() + 2000L)));

        for (String entitlementId : WORKOUTS_ENTITLEMENTS) {
            assertEquals(
                    expires,
                    subscriber.getJSONObject("entitlements")
                            .getJSONObject(entitlementId)
                            .getString("expires_date")
            );
        }
    }

    private static JSONObject subscriptionsOf(JSONObject subscriber) throws Exception {
        JSONObject subscriptions = subscriber.optJSONObject("subscriptions");
        assertNotNull(subscriptions);
        return subscriptions;
    }

    private static void assertFakeProduct(JSONObject product, String pastDate) throws Exception {
        assertEquals(pastDate, product.getString("original_purchase_date"));
        assertEquals(pastDate, product.getString("purchase_date"));
        assertTrue(product.has("expires_date"));
        assertFalse(product.getBoolean("is_sandbox"));
        assertEquals("normal", product.getString("period_type"));
        assertEquals("PURCHASED", product.getString("ownership_type"));
        assertEquals("play_store", product.getString("store"));
        assertEquals(JSONObject.NULL, product.get("refunded_at"));
        assertEquals(JSONObject.NULL, product.get("unsubscribe_detected_at"));
        assertEquals(JSONObject.NULL, product.get("grace_period_expires_date"));
        assertEquals(JSONObject.NULL, product.get("billing_issues_detected_at"));
        assertEquals(JSONObject.NULL, product.get("auto_resume_date"));
    }

    private static void assertFakeEntitlement(
            JSONObject entitlement,
            String productId,
            String pastDate,
            String futureDate
    ) throws Exception {
        assertEquals(productId, entitlement.getString("product_identifier"));
        assertEquals(pastDate, entitlement.getString("purchase_date"));
        assertEquals(futureDate, entitlement.getString("expires_date"));
        assertEquals(JSONObject.NULL, entitlement.get("grace_period_expires_date"));
    }

    private static String deterministicDate(String seed) {
        Calendar calendar = Calendar.getInstance(UTC, Locale.US);
        calendar.set(Calendar.YEAR, 2025);
        calendar.set(Calendar.MONTH, Calendar.JANUARY);
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        calendar.add(Calendar.DAY_OF_YEAR, Math.floorMod(seed.hashCode(), 365));
        return formatDate(calendar.getTime());
    }

    private static String formatDate(Date date) {
        SimpleDateFormat format = new SimpleDateFormat(DATE_PATTERN, Locale.US);
        format.setTimeZone(UTC);
        return format.format(date);
    }

    private static Date parseDate(String value) throws Exception {
        SimpleDateFormat format = new SimpleDateFormat(DATE_PATTERN, Locale.US);
        format.setTimeZone(UTC);
        return format.parse(value);
    }
}
