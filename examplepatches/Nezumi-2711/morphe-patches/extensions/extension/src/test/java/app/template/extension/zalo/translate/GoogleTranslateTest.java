package app.template.extension.zalo.translate;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

public class GoogleTranslateTest {
    @Test
    public void onlyRealTextIsWorthTranslating() {
        for (String skipped : Arrays.asList(null, "", "ok", "😂😂😂😂", "0912 345 678", "https://example.com/some/path", "www.example.com 👍", "?!... 12:30")) {
            assertFalse(String.valueOf(skipped), GoogleTranslate.worthTranslating(skipped));
        }
        for (String kept : Arrays.asList("yes", "xin chào", "see https://example.com", "お元気ですか", "😂 haha")) {
            assertTrue(kept, GoogleTranslate.worthTranslating(kept));
        }
    }

    @Test
    public void batchesStayWithinBothLimits() {
        assertTrue(GoogleTranslate.batches(new ArrayList<>()).isEmpty());
        assertRanges(Collections.nCopies(23, "hello"), new int[] { 0, 10 }, new int[] { 10, 20 }, new int[] { 20, 23 });
        String half = String.join("", Collections.nCopies(3000, "a"));
        String tooLong = half + half;
        assertRanges(Arrays.asList(half, half, "hi"), new int[] { 0, 1 }, new int[] { 1, 3 });
        assertRanges(Arrays.asList("hi", tooLong, "hi"), new int[] { 0, 1 }, new int[] { 1, 2 }, new int[] { 2, 3 });
    }

    private static void assertRanges(List<String> texts, int[]... expected) {
        assertArrayEquals(expected, GoogleTranslate.batches(texts).toArray(new int[0][]));
    }

    @Test
    public void chineseCodesAreConvertedBothWays() {
        for (String language : TranslateSettings.LANGUAGES) {
            assertEquals(language, GoogleTranslate.fromGoogle(GoogleTranslate.toGoogle(language)));
        }
        assertEquals("zh-TW", GoogleTranslate.toGoogle("zh-Hant"));
    }
}
