package dev.jason.gboardpatches.extension.clipboard;

import org.junit.Assert;
import org.junit.Test;

public final class GboardClipboardUrlCleanerTest {
    @Test public void stripsTrackingParamsAndKeepsRealOnes() {
        Assert.assertEquals("https://shop.example/p?id=7#top",
                GboardClipboardUrlCleaner.clean(
                        "https://shop.example/p?utm_source=x&id=7&FBCLID=abc#top"));
    }

    @Test public void dropsQuestionMarkWhenNothingLeft() {
        Assert.assertEquals("see https://a.example/x now",
                GboardClipboardUrlCleaner.clean("see https://a.example/x?gclid=1&utm_medium=y now"));
    }

    @Test public void siOnlyStrippedOnShareHosts() {
        Assert.assertEquals("https://youtu.be/abc?t=5",
                GboardClipboardUrlCleaner.clean("https://youtu.be/abc?si=zz&t=5"));
        Assert.assertEquals("https://other.example/?si=1",
                GboardClipboardUrlCleaner.clean("https://other.example/?si=1"));
    }

    @Test public void leavesPlainTextAndCleanUrlsUntouched() {
        String text = "hello https://a.example/?q=utm_source no tracking";
        Assert.assertSame(text, GboardClipboardUrlCleaner.clean(text));
        Assert.assertEquals("utm_source=1", GboardClipboardUrlCleaner.clean("utm_source=1"));
    }
}
