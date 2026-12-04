package dev.jason.gboardpatches.extension.clipboard;

import org.junit.Assert;
import org.junit.Test;

public final class GboardClipboardTrackingUrlCleanerTest {
    @Test
    public void removesTrackingParametersAndKeepsUsefulQueryAndFragment() {
        Assert.assertEquals(
                "https://www.youtube.com/watch?v=abc#start",
                GboardClipboardTrackingUrlCleaner.clean(
                        "https://www.youtube.com/watch?v=abc&si=share&utm_source=copy#start"));
        Assert.assertEquals(
                "https://example.com/?q=a%2Bb",
                GboardClipboardTrackingUrlCleaner.clean(
                        "https://example.com/?utm_campaign=spring&q=a%2Bb"));
        Assert.assertEquals(
                "https://example.com/path#part",
                GboardClipboardTrackingUrlCleaner.clean(
                        "https://example.com/path?utm_medium=email#part"));
    }

    @Test
    public void recognizesEncodedAndHostSpecificTrackingParameters() {
        Assert.assertEquals(
                "https://example.com/?q=1",
                GboardClipboardTrackingUrlCleaner.clean(
                        "https://example.com/?%75tm_source=mail&q=1"));
        Assert.assertEquals(
                "https://x.com/user/status/1",
                GboardClipboardTrackingUrlCleaner.clean(
                        "https://x.com/user/status/1?s=20&t=share"));
        Assert.assertEquals(
                "https://www.amazon.com/dp/item?color=blue",
                GboardClipboardTrackingUrlCleaner.clean(
                        "https://www.amazon.com/dp/item?ref_=share&color=blue"));
    }

    @Test
    public void leavesNonLinksAndNonTrackingQueriesUnchanged() {
        String[] unchanged = {
                "plain text",
                "https://example.com/path?chapter=2",
                "mailto:user@example.com?utm_source=mail",
                "https://[malformed",
        };
        for (String value : unchanged) {
            Assert.assertEquals(value, GboardClipboardTrackingUrlCleaner.clean(value));
        }
    }

    @Test
    public void preservesWhitespaceAroundTheCopiedUrl() {
        Assert.assertEquals(
                "  https://example.com/?id=4  ",
                GboardClipboardTrackingUrlCleaner.clean(
                        "  https://example.com/?utm_source=copy&id=4  "));
    }
}
