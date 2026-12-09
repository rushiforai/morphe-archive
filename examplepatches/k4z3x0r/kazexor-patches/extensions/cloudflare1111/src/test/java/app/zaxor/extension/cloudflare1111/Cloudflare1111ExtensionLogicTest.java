// extensions/cloudflare1111/src/test/java/app/zaxor/extension/cloudflare1111/Cloudflare1111ExtensionLogicTest.java
package app.zaxor.extension.cloudflare1111;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class Cloudflare1111ExtensionLogicTest {

    @Before
    public void setUp() { Cloudflare1111Core.clearForTests(); }

    @After
    public void tearDown() { Cloudflare1111Core.clearForTests(); }

    @Test
    public void analyticsGuardAndJsonRoundTrip() {
        Cloudflare1111Core.markApplied(Cloudflare1111Core.Feature.DISABLE_ANALYTICS.featureId);
        assertTrue(Cloudflare1111Core.isDisableAnalyticsActive());
        assertEquals(1, Cloudflare1111Core.getHitCount(Cloudflare1111Core.Feature.DISABLE_ANALYTICS.featureId));
        String json = Cloudflare1111Core.exportJson();
        assertTrue(json.contains("zaxor-1111-v1"));
        assertTrue(Cloudflare1111Core.importJson(json));
    }
}
