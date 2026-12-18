package app.packpatches.extension.deliveries;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class AmazonTrackingPatchTest {

    // As found on the order details page in December 2026 (after "/progress-tracker/").
    private static final String NEW_LINK = "package?orderId=403-1111111-2222222&amp;_encoding=UTF8"
            + "&amp;shipmentId=TJ5HfdwcV&amp;packageIndex=0&amp;vt=NOTIFICATIONS&amp;noPtRedirect=1";

    private static final String APP_LINK_PREFIX =
            "https://www.amazon.fr/progress-tracker/package/?itemId=";

    @Test
    public void packageWithItemIdKeepsIt() {
        assertEquals("jlmqmqpqnnsoqo", AmazonTrackingPatch.packageId(
                "package/ref=x?_encoding=UTF8&itemId=jlmqmqpqnnsoqo&orderId=1&shipmentId=S", "jlmqmqpqnnsoqo"));
    }

    @Test
    public void packageWithoutItemIdIsKeyedByShipment() {
        assertEquals("TJ5HfdwcV", AmazonTrackingPatch.packageId(NEW_LINK, ""));
        assertEquals("TJ5HfdwcV", AmazonTrackingPatch.packageId(NEW_LINK, null));
        assertEquals("TJ5HfdwcV-2", AmazonTrackingPatch.packageId(NEW_LINK.replace("packageIndex=0", "packageIndex=2"), ""));
    }

    @Test
    public void linkWithoutShipmentIsLeftAlone() {
        assertEquals("", AmazonTrackingPatch.packageId("package?orderId=1", ""));
        assertNull(AmazonTrackingPatch.packageId(null, null));
    }

    @Test
    public void trackingLinkOfShipmentKeyedPackageUsesNewParameters() {
        assertEquals(
                "https://www.amazon.fr/progress-tracker/package?orderId=403-1&shipmentId=TJ5HfdwcV&packageIndex=0",
                AmazonTrackingPatch.trackingLink(APP_LINK_PREFIX + "TJ5HfdwcV&orderId=403-1&shipmentId=TJ5HfdwcV"));
        assertEquals(
                "https://www.amazon.fr/progress-tracker/package?orderId=403-1&shipmentId=TJ5HfdwcV&packageIndex=2",
                AmazonTrackingPatch.trackingLink(APP_LINK_PREFIX + "TJ5HfdwcV-2&orderId=403-1&shipmentId=TJ5HfdwcV"));
    }

    @Test
    public void trackingLinkOfItemIdPackageIsUnchanged() {
        String link = APP_LINK_PREFIX + "jlmqmqpqnnsoqo&orderId=403-1&shipmentId=TJ5HfdwcV";
        assertEquals(link, AmazonTrackingPatch.trackingLink(link));
        String withoutShipment = APP_LINK_PREFIX + "TJ5HfdwcV&orderId=403-1";
        assertEquals(withoutShipment, AmazonTrackingPatch.trackingLink(withoutShipment));
    }

    @Test
    public void parameterDoesNotMatchTheEndOfAnotherName() {
        assertEquals("1", AmazonTrackingPatch.parameter("a?xorderId=2&orderId=1", "orderId"));
    }
}
