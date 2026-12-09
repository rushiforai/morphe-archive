// extensions/facebooklite/src/test/java/app/zaxor/extension/facebooklite/FacebookLiteExtensionLogicTest.java
package app.zaxor.extension.facebooklite;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class FacebookLiteExtensionLogicTest {

    @Before
    public void setUp() { FacebookLiteCore.clearForTests(); }

    @After
    public void tearDown() { FacebookLiteCore.clearForTests(); }

    @Test
    public void appliedTrackingAndJsonRoundTrip() {
        FacebookLiteCore.markApplied(FacebookLiteCore.Feature.USE_SYSTEM_FONT.featureId);
        assertTrue(FacebookLiteCore.isActive(FacebookLiteCore.Feature.USE_SYSTEM_FONT));
        String json = FacebookLiteCore.exportJson();
        assertTrue(json.contains("zaxor-fblite-v1"));
        assertTrue(FacebookLiteCore.importJson(json));
        assertFalse(FacebookLiteCore.importJson("{\"schema\":\"invalid\"}"));
    }
}
