// extensions/tiktok/src/test/java/app/zaxor/extension/tiktok/TikTokExtensionLogicTest.java
package app.zaxor.extension.tiktok;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class TikTokExtensionLogicTest {

    @Before
    public void setUp() { TikTokCore.clearForTests(); }

    @After
    public void tearDown() { TikTokCore.clearForTests(); }

    @Test
    public void shareUrlSanitizerRemovesTrackingParams() {
        TikTokCore.markApplied(TikTokCore.Feature.SANITIZE_LINKS.featureId);
        String dirty = "https://www.tiktok.com/@user/video/12345?is_from_webapp=1&sender_device=mobile&_r=1&_t=abc&share_link_id=99&utm_campaign=client_share";
        assertEquals("https://www.tiktok.com/@user/video/12345", TikTokCore.cleanShareUrl(dirty));
    }

    @Test
    public void exactCountAndJsonRoundTrip() {
        TikTokCore.markApplied(TikTokCore.Feature.EXACT_COUNTS.featureId);
        assertEquals("1,250,000", TikTokCore.formatExactCount(1250000L));
        String json = TikTokCore.exportJson();
        assertTrue(json.contains("zaxor-tiktok-v1"));
        assertTrue(TikTokCore.importJson(json));
    }
}
