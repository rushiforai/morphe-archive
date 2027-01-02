package app.lowmist.extension.telegramx.hiding;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.BeforeClass;
import org.junit.Test;

import java.util.List;

import app.lowmist.extension.telegramx.TestContext;

public class HiddenWordsTest {

    @BeforeClass
    public static void setUpClass() {
        TestContext.install();
    }

    private static boolean matches(String text, String word) {
        return HiddenWords.containsWord(text, HiddenWords.parse(word));
    }

    @Test
    public void eachLineIsAWord() {
        assertEquals(List.of("ad", "free money"), HiddenWords.parse(" Ad \n\nfree money\nAD\n"));
        assertEquals(List.of(), HiddenWords.parse("\n "));
    }

    @Test
    public void onlyWholeWordsMatch() {
        assertTrue(matches("An AD!", "ad"));
        assertTrue(matches("ad", "ad"));
        assertFalse(matches("Head and adder", "ad"));
        assertTrue(matches("Head, then ad", "ad"));
        assertTrue(matches("Get free money now", "free money"));
        assertFalse(matches("Get free moneys", "free money"));
    }

    @Test
    public void symbolsAndOtherAlphabetsMatch() {
        assertTrue(matches("buy#ad", "#ad"));
        assertTrue(matches("win$$$now", "$$$"));
        assertTrue(matches("این تبلیغ است", "تبلیغ"));
        assertFalse(matches("تبلیغات", "تبلیغ"));
        assertTrue(matches("Это РЕКЛАМА.", "реклама"));
        assertTrue(matches("go 🚀🚀", "🚀"));
    }
}
