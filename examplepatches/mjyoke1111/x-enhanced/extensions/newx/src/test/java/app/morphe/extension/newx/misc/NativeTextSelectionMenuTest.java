package app.morphe.extension.newx.misc;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class NativeTextSelectionMenuTest {
    private static long packRange(int start, int end) {
        return (((long) start) << 32) | (end & 0xFFFFFFFFL);
    }

    @Test
    public void extractsForwardAndReversedSelectionRanges() {
        assertEquals("world", NativeTextSelectionMenu.extractSelectedText("hello world", packRange(6, 11)));
        assertEquals("world", NativeTextSelectionMenu.extractSelectedText("hello world", packRange(11, 6)));
    }

    @Test
    public void returnsNullForCollapsedEmptyOrOutOfBoundsRanges() {
        assertNull(NativeTextSelectionMenu.extractSelectedText(null, packRange(0, 1)));
        assertNull(NativeTextSelectionMenu.extractSelectedText("", packRange(0, 0)));
        assertNull(NativeTextSelectionMenu.extractSelectedText("hello", packRange(2, 2)));
        assertNull(NativeTextSelectionMenu.extractSelectedText("hello", packRange(-1, 3)));
        assertNull(NativeTextSelectionMenu.extractSelectedText("hello", packRange(0, 10)));
    }

    @Test
    public void allowsAllProcessTextAppsWhenSettingIsUnset() {
        assertTrue(NativeTextSelectionMenu.isAllowedByProcessTextManager(
                null,
                "com.deepl.mobiletranslator.MiniTranslatorActivity"
        ));
    }

    @Test
    public void filtersProcessTextAppsUsingSamsungSettingList() {
        String setting = "com.google.android.apps.translate#"
                + "com.deepl.mobiletranslator.MiniTranslatorActivity#";
        assertTrue(NativeTextSelectionMenu.isAllowedByProcessTextManager(
                setting,
                "com.deepl.mobiletranslator.MiniTranslatorActivity"
        ));
        assertFalse(NativeTextSelectionMenu.isAllowedByProcessTextManager(
                setting,
                "org.example.DisabledProcessTextActivity"
        ));
        assertFalse(NativeTextSelectionMenu.isAllowedByProcessTextManager(
                "",
                "com.deepl.mobiletranslator.MiniTranslatorActivity"
        ));
        assertFalse(NativeTextSelectionMenu.isAllowedByProcessTextManager(setting, null));
        assertFalse(NativeTextSelectionMenu.isAllowedByProcessTextManager(setting, ""));
    }

    @Test
    public void matchesOnlyExactSamsungSettingEntries() {
        String setting = "com.deepl.mobiletranslator.MiniTranslatorActivity#";
        assertFalse(NativeTextSelectionMenu.isAllowedByProcessTextManager(
                setting,
                "com.deepl.mobiletranslator.MiniTranslator"
        ));
        assertFalse(NativeTextSelectionMenu.isAllowedByProcessTextManager(
                setting,
                "MiniTranslatorActivity"
        ));
        assertTrue(NativeTextSelectionMenu.isAllowedByProcessTextManager(
                "#org.example.First##com.deepl.mobiletranslator.MiniTranslatorActivity",
                "com.deepl.mobiletranslator.MiniTranslatorActivity"
        ));
    }

    @Test
    public void identifiesSamsungPriorityTranslatorPackages() {
        assertTrue(NativeTextSelectionMenu.isSamsungPriorityTranslator("com.sec.android.app.translator"));
        assertTrue(NativeTextSelectionMenu.isSamsungPriorityTranslator("com.google.android.apps.translate"));
        assertFalse(NativeTextSelectionMenu.isSamsungPriorityTranslator("com.deepl.mobiletranslator"));
        assertFalse(NativeTextSelectionMenu.isSamsungPriorityTranslator(null));
    }

    @Test
    public void normalizesWebSearchQueryAndRejectsBlankSelections() {
        assertNull(NativeTextSelectionMenu.normalizeWebSearchQuery(null));
        assertNull(NativeTextSelectionMenu.normalizeWebSearchQuery(""));
        assertNull(NativeTextSelectionMenu.normalizeWebSearchQuery("   \n\t  "));
        assertEquals("hello world", NativeTextSelectionMenu.normalizeWebSearchQuery("  hello world \n"));
    }

    @Test
    public void buildsSearchUrlsForAllConfiguredEngines() {
        assertEquals(
                "https://www.google.com/search?q=hello+world+%26+more",
                NativeTextSelectionMenu.buildSearchUrl("google", "", " hello world & more ")
        );
        assertEquals(
                "https://www.google.com/search?q=hello+world",
                NativeTextSelectionMenu.buildSearchUrl("system", "", "hello world")
        );
        assertEquals(
                "https://duckduckgo.com/?q=hello+world",
                NativeTextSelectionMenu.buildSearchUrl("duckduckgo", "", "hello world")
        );
        assertEquals(
                "https://www.perplexity.ai/search?q=hello+world",
                NativeTextSelectionMenu.buildSearchUrl("perplexity", "", "hello world")
        );
        assertEquals(
                "https://kagi.com/search?q=hello+world",
                NativeTextSelectionMenu.buildSearchUrl("kagi", "", "hello world")
        );
        assertEquals(
                "https://x.com/search?q=hello+world",
                NativeTextSelectionMenu.buildSearchUrl("x_search", "", "hello world")
        );
        assertEquals(
                "https://search.example.org/?query=hello+world&lang=en",
                NativeTextSelectionMenu.buildSearchUrl(
                        "custom",
                        "https://search.example.org/?query=%s&lang=en",
                        "hello world"
                )
        );
        // Invalid or empty custom template falls back cleanly to Google browser search.
        assertEquals(
                "https://www.google.com/search?q=hello+world",
                NativeTextSelectionMenu.buildSearchUrl("custom", "", "hello world")
        );
        assertEquals(
                "https://www.google.com/search?q=hello+world",
                NativeTextSelectionMenu.buildSearchUrl("custom", "javascript:%s", "hello world")
        );
        assertNull(NativeTextSelectionMenu.buildSearchUrl("google", "", "   "));
    }

    @Test
    public void validatesCustomSearchUrlTemplates() {
        assertTrue(NativeTextSelectionMenu.isValidCustomSearchUrl(null));
        assertTrue(NativeTextSelectionMenu.isValidCustomSearchUrl(""));
        assertTrue(NativeTextSelectionMenu.isValidCustomSearchUrl("https://searx.example.com/search?q=%s"));
        assertTrue(NativeTextSelectionMenu.isValidCustomSearchUrl("http://localhost:8080/search?q=%s"));
        assertFalse(NativeTextSelectionMenu.isValidCustomSearchUrl("https://searx.example.com/search"));
        assertFalse(NativeTextSelectionMenu.isValidCustomSearchUrl("javascript:alert(%s)"));
        assertFalse(NativeTextSelectionMenu.isValidCustomSearchUrl("https:///search?q=%s"));
    }
}
