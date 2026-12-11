package dev.jason.gboardpatches.extension.japaneseconversion;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public final class LiveConversionPolicyTest {
    @Test
    public void convertsReadingsOfTwoOrMoreKanaToADifferentCandidate() {
        assertTrue(LiveConversionPolicy.shouldConvert("きょう", "今日"));
        assertFalse(LiveConversionPolicy.shouldConvert("は", "葉"));
        assertFalse(LiveConversionPolicy.shouldConvert("きょう", "きょう"));
        assertFalse(LiveConversionPolicy.shouldConvert("きょう", null));
        assertFalse(LiveConversionPolicy.shouldConvert("きょう", ""));
        assertFalse(LiveConversionPolicy.shouldConvert("今日", "京"));
    }

    @Test
    public void delayIsClampedToTheSliderSteps() {
        assertEquals(GboardJapaneseConversionSettings.MIN_DELAY_MS,
                GboardJapaneseConversionSettings.clampDelay(0));
        assertEquals(GboardJapaneseConversionSettings.MAX_DELAY_MS,
                GboardJapaneseConversionSettings.clampDelay(99_999));
        assertEquals(300, GboardJapaneseConversionSettings.clampDelay(320));
    }
}
