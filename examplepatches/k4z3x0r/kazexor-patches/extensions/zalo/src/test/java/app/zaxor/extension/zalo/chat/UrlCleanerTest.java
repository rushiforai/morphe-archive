package app.zaxor.extension.zalo.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class UrlCleanerTest {
    @Test
    public void stripsAllTrackingParamsAndQuestionMark() {
        String dirty = "https://example.com/article?utm_source=zalo&utm_medium=chat&fbclid=IwAR123&zarsrc=30";
        assertEquals("https://example.com/article", UrlCleaner.clean(dirty));
    }

    @Test
    public void preservesFunctionalParamsAndFragmentVerbatim() {
        String dirty = "https://www.youtube.com/watch?v=dQw4w9WgXcQ&si=abc123&t=42&utm_campaign=share#comments";
        assertEquals("https://www.youtube.com/watch?v=dQw4w9WgXcQ&t=42#comments", UrlCleaner.clean(dirty));
    }

    @Test
    public void keepsFragmentWhenAllQueryParamsRemoved() {
        String dirty = "https://shop.example.vn/item/99?gclid=xyz&ttclid=999&spm=a2o4n#reviews";
        assertEquals("https://shop.example.vn/item/99#reviews", UrlCleaner.clean(dirty));
    }

    @Test
    public void caseInsensitiveMatchingAndUntouchedUrlIdentity() {
        String dirty = "HTTPS://Example.com/p?UTM_SOURCE=test&FBCLID=1&id=42%20abc";
        assertEquals("HTTPS://Example.com/p?id=42%20abc", UrlCleaner.clean(dirty));

        String clean = "https://example.com/search?q=zalo+patches&page=2";
        assertEquals(clean, UrlCleaner.clean(clean));
    }

    @Test
    public void leavesNonHttpAndNullUntouched() {
        assertNull(UrlCleaner.clean(null));
        assertEquals("", UrlCleaner.clean(""));
        assertEquals("zalo://conversation?utm_source=x", UrlCleaner.clean("zalo://conversation?utm_source=x"));
        assertEquals("mailto:test@example.com?utm_source=1", UrlCleaner.clean("mailto:test@example.com?utm_source=1"));
        assertEquals("https://example.com/no-query#frag", UrlCleaner.clean("https://example.com/no-query#frag"));
    }

    @Test
    public void trackingParamPredicates() {
        assertTrue(UrlCleaner.isTrackingParam("utm_content"));
        assertTrue(UrlCleaner.isTrackingParam("fbclid"));
        assertTrue(UrlCleaner.isTrackingParam("zarsrc"));
        assertTrue(UrlCleaner.isTrackingParam("igshid"));
        assertTrue(UrlCleaner.isTrackingParam("mtm_campaign"));
        assertFalse(UrlCleaner.isTrackingParam("v"));
        assertFalse(UrlCleaner.isTrackingParam("id"));
        assertFalse(UrlCleaner.isTrackingParam("token"));
    }
}
