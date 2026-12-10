package app.template.extension.zalo.messages;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import java.util.Random;
import org.junit.Test;

public class VietnameseLunarCalendarTest {

    @Test
    public void knownVietnameseTetDatesMatchExactly() {
        // Tết Giáp Thìn 2024: 10/02/2024
        VietnameseLunarCalendar.LunarDate tet2024 = VietnameseLunarCalendar.fromSolar(10, 2, 2024);
        assertEquals(1, tet2024.day);
        assertEquals(1, tet2024.month);
        assertEquals(2024, tet2024.year);
        assertFalse(tet2024.leap);
        assertEquals("Giáp Thìn", tet2024.canChiYear());
        assertEquals("1/1", tet2024.shortCellLabel());

        // Tết Ất Tỵ 2025: 29/01/2025
        VietnameseLunarCalendar.LunarDate tet2025 = VietnameseLunarCalendar.fromSolar(29, 1, 2025);
        assertEquals(1, tet2025.day);
        assertEquals(1, tet2025.month);
        assertEquals(2025, tet2025.year);
        assertFalse(tet2025.leap);
        assertEquals("Ất Tỵ", tet2025.canChiYear());

        // Tết Bính Ngọ 2026: 17/02/2026
        VietnameseLunarCalendar.LunarDate tet2026 = VietnameseLunarCalendar.fromSolar(17, 2, 2026);
        assertEquals(1, tet2026.day);
        assertEquals(1, tet2026.month);
        assertEquals(2026, tet2026.year);
        assertFalse(tet2026.leap);
        assertEquals("Bính Ngọ", tet2026.canChiYear());
        assertTrue(tet2026.fullLabel().contains("Mùng 1 tháng Giêng"));
        assertTrue(tet2026.fullLabel().contains("Bính Ngọ"));

        // Tết Đinh Mùi 2027: 06/02/2027
        VietnameseLunarCalendar.LunarDate tet2027 = VietnameseLunarCalendar.fromSolar(6, 2, 2027);
        assertEquals(1, tet2027.day);
        assertEquals(1, tet2027.month);
        assertEquals(2027, tet2027.year);
        assertFalse(tet2027.leap);
        assertEquals("Đinh Mùi", tet2027.canChiYear());
    }

    @Test
    public void leapMonth2025AndFormattingWork() {
        // 25/07/2025 is 1/6 (nhuận) Ất Tỵ in Vietnam (UTC+7)
        VietnameseLunarCalendar.LunarDate leapSixth = VietnameseLunarCalendar.fromSolar(25, 7, 2025);
        assertEquals(1, leapSixth.day);
        assertEquals(6, leapSixth.month);
        assertEquals(2025, leapSixth.year);
        assertTrue(leapSixth.leap);
        assertEquals("1/6N", leapSixth.shortCellLabel());
        assertTrue(leapSixth.fullLabel().contains("(nhuận)"));

        // Mid-Autumn Festival 2025: 06/10/2025 -> 15/8 Ất Tỵ
        VietnameseLunarCalendar.LunarDate midAutumn = VietnameseLunarCalendar.fromSolar(6, 10, 2025);
        assertEquals(15, midAutumn.day);
        assertEquals(8, midAutumn.month);
        assertEquals(2025, midAutumn.year);
        assertFalse(midAutumn.leap);
        assertEquals("15", midAutumn.shortCellLabel());

        String header = VietnameseLunarCalendar.monthRangeHeader(2026, 2, 28);
        assertTrue(header.contains("Chạp"));
        assertTrue(header.contains("Giêng"));
    }

    @Test
    public void ambientModesAndQuotesAreValidAndNonRepeating() {
        assertEquals(FoldAmbientWhisperView.MODE_COUNT, FoldAmbientWhisperView.MODE_LABELS.length);
        for (String label : FoldAmbientWhisperView.MODE_LABELS) {
            assertTrue(label != null && !label.trim().isEmpty());
        }
        assertEquals(0, FoldAmbientWhisperView.clampMode(-3));
        assertEquals(4, FoldAmbientWhisperView.clampMode(99));

        assertTrue(FoldAmbientWhisperView.QUOTES.length >= 35);
        for (FoldAmbientWhisperView.Quote quote : FoldAmbientWhisperView.QUOTES) {
            assertTrue(quote.text != null && !quote.text.trim().isEmpty());
            assertTrue(quote.author != null && !quote.author.trim().isEmpty());
        }

        Random rng = new Random(42L);
        int current = 0;
        for (int i = 0; i < 200; i++) {
            int next = FoldAmbientWhisperView.nextRandomQuoteIndex(current, rng);
            assertTrue(next >= 0 && next < FoldAmbientWhisperView.QUOTES.length);
            assertNotEquals(current, next);
            current = next;
        }
    }
}
