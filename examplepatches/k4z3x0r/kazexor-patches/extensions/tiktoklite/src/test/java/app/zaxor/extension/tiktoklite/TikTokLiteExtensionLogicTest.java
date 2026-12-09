// extensions/tiktoklite/src/test/java/app/zaxor/extension/tiktoklite/TikTokLiteExtensionLogicTest.java
package app.zaxor.extension.tiktoklite;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class TikTokLiteExtensionLogicTest {
    @Before public void setUp() { TikTokLiteSettings.clearForTests(); }
    @After public void tearDown() { TikTokLiteSettings.clearForTests(); }

    @Test
    public void stripTrackingUrlRemovesBoilerplateAndTrackers() {
        String raw = "Check out this video! https://www.tiktok.com/@creator/video/7400123456?_t=8abc&_r=1&utm_source=copy&lang=en";
        String clean = TikTokLiteHooks.stripTrackingFromUrl(raw);
        assertEquals("https://www.tiktok.com/@creator/video/7400123456?lang=en", clean);
        assertFalse(clean.contains("_t="));
        assertFalse(clean.contains("utm_source"));
    }

    @Test
    public void exactCountFormatsLargeNumbersCleanly() {
        String out = TikTokLiteHooks.formatExactCount(1234567L);
        assertTrue(out.contains("1") && out.contains("234") && out.contains("567"));
    }
}
