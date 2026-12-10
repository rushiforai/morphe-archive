package app.zaxor.extension.zalo.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import app.zaxor.extension.zalo.ui.VietnameseLunarCalendar.LunarDate;

public class VietnameseLunarCalendarTest {
    @Test
    public void convertsKnownTetDatesAccurately() {
        // Tết Giáp Thìn: 2024-02-10 -> 1/1/2024
        LunarDate tet2024 = VietnameseLunarCalendar.fromSolar(10, 2, 2024);
        assertEquals(1, tet2024.day);
        assertEquals(1, tet2024.month);
        assertEquals(2024, tet2024.year);
        assertFalse(tet2024.leap);
        assertEquals("Gi\u00e1p Th\u00ecn", tet2024.canChiYear());
        assertEquals("Gi\u00eang", tet2024.monthName());
        assertTrue(tet2024.isKeyLunarDay());
        assertEquals("1/1", tet2024.shortCellLabel());

        // Tết Ất Tỵ: 2025-01-29 -> 1/1/2025
        LunarDate tet2025 = VietnameseLunarCalendar.fromSolar(29, 1, 2025);
        assertEquals(1, tet2025.day);
        assertEquals(1, tet2025.month);
        assertEquals(2025, tet2025.year);
        assertEquals("\u1ea4t T\u1ef5", tet2025.canChiYear());

        // Tết Bính Ngọ: 2026-02-17 -> 1/1/2026
        LunarDate tet2026 = VietnameseLunarCalendar.fromSolar(17, 2, 2026);
        assertEquals(1, tet2026.day);
        assertEquals(1, tet2026.month);
        assertEquals(2026, tet2026.year);
        assertEquals("B\u00ednh Ng\u1ecd", tet2026.canChiYear());
    }

    @Test
    public void detectsLeapMonthIn2025() {
        // 2025 has a leap 6th lunar month (tháng 6 nhuận): 2025-07-25 is 1/6 nhuận
        LunarDate leapFirst = VietnameseLunarCalendar.fromSolar(25, 7, 2025);
        assertEquals(1, leapFirst.day);
        assertEquals(6, leapFirst.month);
        assertEquals(2025, leapFirst.year);
        assertTrue(leapFirst.leap);
        assertEquals("1/6N", leapFirst.shortCellLabel());
        assertTrue(leapFirst.fullLabel(true).contains("nhu\u1eadn"));
    }

    @Test
    public void formatsFullLabelsAndMonthRangeHeaders() {
        // 2026-03-03 is Rằm tháng Giêng (15/1/2026 Bính Ngọ)
        LunarDate ramThangGieng = VietnameseLunarCalendar.fromSolar(3, 3, 2026);
        assertEquals(15, ramThangGieng.day);
        assertEquals(1, ramThangGieng.month);
        assertTrue(ramThangGieng.isKeyLunarDay());
        assertEquals("15", ramThangGieng.shortCellLabel());
        assertTrue(ramThangGieng.fullLabel(true).contains("15 th\u00e1ng Gi\u00eang"));
        assertTrue(ramThangGieng.fullLabel(false).contains("Lunar"));

        String header = VietnameseLunarCalendar.monthRangeHeader(2026, 12, 31, true);
        assertTrue(header.startsWith("\u00c2m l\u1ecbch"));
        assertTrue(header.contains("B\u00ednh Ng\u1ecd"));
    }
}
