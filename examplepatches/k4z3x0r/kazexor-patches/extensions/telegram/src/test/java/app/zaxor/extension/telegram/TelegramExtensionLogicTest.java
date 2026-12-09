// extensions/telegram/src/test/java/app/zaxor/extension/telegram/TelegramExtensionLogicTest.java
package app.zaxor.extension.telegram;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class TelegramExtensionLogicTest {

    @Before
    public void setUp() {
        TelegramCore.clearForTests();
    }

    @After
    public void tearDown() {
        TelegramCore.clearForTests();
    }

    @Test
    public void requestGateDropsOnlyEnabledPolicyCleanCategories() {
        TelegramCore.markApplied(TelegramCore.Feature.HIDE_ADS.featureId);
        TelegramCore.markApplied(TelegramCore.Feature.DISABLE_ANALYTICS.featureId);
        TelegramCore.markApplied(TelegramCore.Feature.DISABLE_UPDATE_PROMPTS.featureId);

        assertTrue(TelegramCore.shouldDropRequestClassName("org.telegram.tgnet.TLRPC$TL_messages_getSponsoredMessages", null));
        assertTrue(TelegramCore.shouldDropRequestClassName("org.telegram.tgnet.TLRPC$TL_contacts_getSponsoredPeers", null));
        assertTrue(TelegramCore.shouldDropRequestClassName("org.telegram.tgnet.TLRPC$TL_messages_reportReadMetrics", null));
        assertTrue(TelegramCore.shouldDropRequestClassName("org.telegram.tgnet.TLRPC$TL_help_getAppUpdate", null));

        // Normal user messaging and non-applied opt-in features are never dropped
        assertFalse(TelegramCore.shouldDropRequestClassName("org.telegram.tgnet.TLRPC$TL_messages_sendMessage", null));
        assertFalse(TelegramCore.shouldDropRequestClassName("org.telegram.tgnet.tl.TL_stories$TL_stories_getAllStories", null));
    }

    @Test
    public void cleanUrlStripsTrackingParametersSafely() {
        TelegramCore.markApplied(TelegramCore.Feature.STRIP_LINK_TRACKING.featureId);
        String dirty = "https://example.com/article?id=42&utm_source=tg&fbclid=abc123&igsh=xyz&s=search&t=120#top";
        assertEquals("https://example.com/article?id=42&s=search&t=120#top", TelegramCore.cleanUrl(dirty));
        assertEquals("https://example.com/clean", TelegramCore.cleanUrl("https://example.com/clean"));
        assertEquals("javascript:alert(1)?utm_source=x", TelegramCore.cleanUrl("javascript:alert(1)?utm_source=x"));
    }

    @Test
    public void exactNumberFormatterAndJsonRoundTrip() {
        TelegramCore.markApplied(TelegramCore.Feature.EXACT_NUMBERS.featureId);
        assertEquals("12,345", TelegramCore.formatExactNumber(12345));
        int[] rounded = new int[]{12};
        assertEquals("12,345", TelegramCore.formatExactNumber(12345, rounded));
        assertEquals(12345, rounded[0]);
        String json = TelegramCore.exportJson();
        assertTrue(json.contains("zaxor-telegram-v1"));
        assertTrue(TelegramCore.importJson(json));
    }
}
