package me.toidicakhia.extension.tdtu;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;

import java.util.Locale;

import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsModels;

class TdtuTodayScheduleEngineTest {

    @BeforeEach
    void setUp() {
        TdtuRuntimeConfig.resetDefaults();
    }

    @AfterEach
    void tearDown() {
        TdtuRuntimeConfig.resetDefaults();
    }

    @Test
    @ResourceLock(Resources.LOCALE)
    void scheduleDatesStayGregorianWithABuddhistCalendarLocale() {
        Locale original = Locale.getDefault(Locale.Category.FORMAT);
        try {
            Locale.setDefault(Locale.Category.FORMAT, Locale.forLanguageTag("th-TH-u-ca-buddhist"));
            assertEquals(2, TdtuTodayScheduleEngine.isoDateToTdtuThu("2025-08-18"));
            assertEquals("2024-02-29", TdtuM3eModels.addDaysToIsoDate("2024-02-28", 1));
            assertEquals(0L, TdtuSkillsModels.parseDateMillis("1970-01-01T00:00:00Z"));
        } finally {
            Locale.setDefault(Locale.Category.FORMAT, original);
        }
    }

    @Test
    void parseTdtuDateHandlesIsoDmySentinelsAndInvalidDates() {
        assertEquals("2025-09-08", TdtuTodayScheduleEngine.parseTdtuDate("2025-09-08T00:00:00"));
        assertEquals("2025-09-08", TdtuTodayScheduleEngine.parseTdtuDate("2025-09-08"));
        assertEquals("2025-09-08", TdtuTodayScheduleEngine.parseTdtuDate("2025/9/8 07:30:00"));
        assertEquals("2025-08-18", TdtuTodayScheduleEngine.parseTdtuDate("18/08/2025"));
        assertEquals("2025-08-05", TdtuTodayScheduleEngine.parseTdtuDate("5-8-2025"));
        assertEquals("2024-02-29", TdtuTodayScheduleEngine.parseTdtuDate("29/02/2024"));

        assertNull(TdtuTodayScheduleEngine.parseTdtuDate("0001-01-01T00:00:00"));
        assertNull(TdtuTodayScheduleEngine.parseTdtuDate("0001-01-01"));
        assertNull(TdtuTodayScheduleEngine.parseTdtuDate("2025-02-29"));
        assertNull(TdtuTodayScheduleEngine.parseTdtuDate("31/04/2025"));
        assertNull(TdtuTodayScheduleEngine.parseTdtuDate(""));
        assertNull(TdtuTodayScheduleEngine.parseTdtuDate(null));
        assertNull(TdtuTodayScheduleEngine.parseTdtuDate("not-a-date"));
    }

    @Test
    void isoDateToTdtuThuMapsMonday2ThroughSunday8() {
        // 2025-08-18 is Monday
        assertEquals(2, TdtuTodayScheduleEngine.isoDateToTdtuThu("2025-08-18"));
        assertEquals(3, TdtuTodayScheduleEngine.isoDateToTdtuThu("2025-08-19"));
        assertEquals(4, TdtuTodayScheduleEngine.isoDateToTdtuThu("2025-08-20"));
        assertEquals(5, TdtuTodayScheduleEngine.isoDateToTdtuThu("2025-08-21"));
        assertEquals(6, TdtuTodayScheduleEngine.isoDateToTdtuThu("2025-08-22"));
        assertEquals(7, TdtuTodayScheduleEngine.isoDateToTdtuThu("2025-08-23"));
        assertEquals(8, TdtuTodayScheduleEngine.isoDateToTdtuThu("2025-08-24"));
        assertEquals(-1, TdtuTodayScheduleEngine.isoDateToTdtuThu("invalid"));
    }

    @Test
    void todayIsoDateVietnamReturnsValidIsoDate() {
        String today = TdtuTodayScheduleEngine.todayIsoDateVietnam();
        assertNotNull(today);
        assertEquals(today, TdtuTodayScheduleEngine.parseTdtuDate(today));
    }

    @Test
    void periodRangeToTimesMatchesAllSixteenTdtuPeriodsAndRejectsOutOfRange() {
        assertArrayEquals(new String[]{"06:50", "07:40"}, TdtuTodayScheduleEngine.periodRangeToTimes(1, 1));
        assertArrayEquals(new String[]{"06:50", "09:20"}, TdtuTodayScheduleEngine.periodRangeToTimes(1, 3));
        assertArrayEquals(new String[]{"09:30", "12:00"}, TdtuTodayScheduleEngine.periodRangeToTimes(4, 3));
        assertArrayEquals(new String[]{"12:45", "15:15"}, TdtuTodayScheduleEngine.periodRangeToTimes(7, 3));
        assertArrayEquals(new String[]{"15:25", "17:55"}, TdtuTodayScheduleEngine.periodRangeToTimes(10, 3));
        assertArrayEquals(new String[]{"18:00", "19:40"}, TdtuTodayScheduleEngine.periodRangeToTimes(13, 2));
        assertArrayEquals(new String[]{"19:50", "21:30"}, TdtuTodayScheduleEngine.periodRangeToTimes(15, 2));
        assertArrayEquals(new String[]{"20:40", "21:30"}, TdtuTodayScheduleEngine.periodRangeToTimes(16, 1));

        assertNull(TdtuTodayScheduleEngine.periodRangeToTimes(0, 2));
        assertNull(TdtuTodayScheduleEngine.periodRangeToTimes(1, 0));
        assertNull(TdtuTodayScheduleEngine.periodRangeToTimes(17, 1));
        assertNull(TdtuTodayScheduleEngine.periodRangeToTimes(15, 3));
        assertNull(TdtuTodayScheduleEngine.periodRangeToTimes(1, Integer.MAX_VALUE));
    }

    @Test
    void normalizeVietnameseStripsDiacriticsAndMapsDStroke() {
        assertEquals("", TdtuTodayScheduleEngine.normalizeVietnamese(null));
        assertEquals("diem ren luyen", TdtuTodayScheduleEngine.normalizeVietnamese("  Điểm rèn luyện  "));
        assertEquals("thoi khoa bieu", TdtuTodayScheduleEngine.normalizeVietnamese("THỜI KHÓA BIỂU"));
    }

    @Test
    void classifyStatusDetectsAbsentMakeupAndRegular() {
        assertEquals("absent", TdtuTodayScheduleEngine.classifyStatus("true", "Regular", "", "", ""));
        assertEquals("absent", TdtuTodayScheduleEngine.classifyStatus("false", "BaoVang", "", "", ""));
        assertEquals("absent", TdtuTodayScheduleEngine.classifyStatus("", "", "GV báo vắng", "", ""));
        assertEquals("absent", TdtuTodayScheduleEngine.classifyStatus("", "", "", "Phòng máy", "GV báo vắng", "Toán"));
        assertEquals("makeup", TdtuTodayScheduleEngine.classifyStatus("false", "GV dạy bù", "", "", ""));
        assertEquals("makeup", TdtuTodayScheduleEngine.classifyStatus("", "", "", "Học bù", ""));
        assertEquals("regular", TdtuTodayScheduleEngine.classifyStatus("false", "Regular", "", "", "Công nghệ phần mềm"));
    }
}
