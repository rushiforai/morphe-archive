package app.template.extension.zalo.modernui;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class SearchBoxStyleTest {
    @Test
    public void onlyAWhiteHeaderWithTheHeaderOnIsRestyled() {
        assertTrue(SearchBoxStyle.shouldRestyle(true, 1));
        assertFalse(SearchBoxStyle.shouldRestyle(true, 0));
        assertFalse(SearchBoxStyle.shouldRestyle(false, 1));
    }

    @Test
    public void fallbackTextIsReadableOnItsBox() {
        for (boolean dark : new boolean[] {false, true}) {
            int box = luma(SearchBoxStyle.boxFallback(dark));
            assertTrue(Math.abs(luma(SearchBoxStyle.textFallback(dark)) - box) > 0x60);
            assertTrue(Math.abs(luma(SearchBoxStyle.iconFallback(dark)) - box) > 0x60);
            assertTrue(Math.abs(luma(SearchBoxStyle.hintFallback(dark)) - box) > 0x30);
            assertTrue(Math.abs(luma(SearchBoxStyle.clearFallback(dark)) - box) > 0x30);
            assertTrue(Math.abs(luma(SearchBoxStyle.caretFallback(dark)) - box) > 0x30);
        }
    }

    /** Rough brightness of an ARGB color composited over black (alpha-weighted). */
    private static int luma(int argb) {
        int a = argb >>> 24, r = (argb >> 16) & 0xFF, g = (argb >> 8) & 0xFF, b = argb & 0xFF;
        return ((r * 30 + g * 59 + b * 11) / 100) * a / 255;
    }
}
