package me.toidicakhia.extension.tdtu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuScheduleAnalytics;

class TdtuScheduleAnalyticsTest {

    private static TdtuM3eModels.ScheduleClassItem cls(
            String code,
            String name,
            String room,
            int startPeriod,
            int periodCount,
            String startTime,
            String endTime,
            String dateIso,
            int thu,
            String status
    ) {
        return new TdtuM3eModels.ScheduleClassItem(
                code, name, "01", "", room,
                startPeriod, periodCount, startTime, endTime,
                dateIso, thu, status, "", ""
        );
    }

    private static TdtuM3eModels.ExamItem exam(
            String code,
            String name,
            String dateIso,
            String startTime,
            int durationMin,
            String endTime,
            String examType,
            String note
    ) {
        return new TdtuM3eModels.ExamItem(
                "1", code, name, "01", "",
                dateIso, "", 2, startTime, durationMin, endTime,
                "A301", examType, note, 0
        );
    }

    @Test
    void shiftMappingCoversAll16PeriodsAndRejectsOutOfRange() {
        assertEquals(1, TdtuScheduleAnalytics.shiftForPeriod(1));
        assertEquals(1, TdtuScheduleAnalytics.shiftForPeriod(2));
        assertEquals(1, TdtuScheduleAnalytics.shiftForPeriod(3));
        assertEquals(2, TdtuScheduleAnalytics.shiftForPeriod(4));
        assertEquals(2, TdtuScheduleAnalytics.shiftForPeriod(5));
        assertEquals(2, TdtuScheduleAnalytics.shiftForPeriod(6));
        assertEquals(3, TdtuScheduleAnalytics.shiftForPeriod(7));
        assertEquals(3, TdtuScheduleAnalytics.shiftForPeriod(8));
        assertEquals(3, TdtuScheduleAnalytics.shiftForPeriod(9));
        assertEquals(4, TdtuScheduleAnalytics.shiftForPeriod(10));
        assertEquals(4, TdtuScheduleAnalytics.shiftForPeriod(11));
        assertEquals(4, TdtuScheduleAnalytics.shiftForPeriod(12));
        assertEquals(5, TdtuScheduleAnalytics.shiftForPeriod(13));
        assertEquals(5, TdtuScheduleAnalytics.shiftForPeriod(14));
        assertEquals(5, TdtuScheduleAnalytics.shiftForPeriod(15));
        assertEquals(5, TdtuScheduleAnalytics.shiftForPeriod(16));

        assertEquals(-1, TdtuScheduleAnalytics.shiftForPeriod(0));
        assertEquals(-1, TdtuScheduleAnalytics.shiftForPeriod(-3));
        assertEquals(-1, TdtuScheduleAnalytics.shiftForPeriod(17));

        assertEquals(1, TdtuScheduleAnalytics.shiftStartPeriod(1));
        assertEquals(3, TdtuScheduleAnalytics.shiftEndPeriod(1));
        assertEquals(13, TdtuScheduleAnalytics.shiftStartPeriod(5));
        assertEquals(16, TdtuScheduleAnalytics.shiftEndPeriod(5));
        assertEquals(-1, TdtuScheduleAnalytics.shiftStartPeriod(0));
        assertEquals(-1, TdtuScheduleAnalytics.shiftEndPeriod(6));

        assertEquals("06:50", TdtuScheduleAnalytics.shiftStartTime(1));
        assertEquals("09:20", TdtuScheduleAnalytics.shiftEndTime(1));
        assertEquals("09:30", TdtuScheduleAnalytics.shiftStartTime(2));
        assertEquals("12:00", TdtuScheduleAnalytics.shiftEndTime(2));
        assertEquals("12:45", TdtuScheduleAnalytics.shiftStartTime(3));
        assertEquals("15:15", TdtuScheduleAnalytics.shiftEndTime(3));
        assertEquals("15:25", TdtuScheduleAnalytics.shiftStartTime(4));
        assertEquals("17:55", TdtuScheduleAnalytics.shiftEndTime(4));
        assertEquals("18:00", TdtuScheduleAnalytics.shiftStartTime(5));
        assertEquals("21:30", TdtuScheduleAnalytics.shiftEndTime(5));
        assertEquals("", TdtuScheduleAnalytics.shiftStartTime(9));
        assertEquals("", TdtuScheduleAnalytics.shiftEndTime(0));
        assertEquals(5, TdtuScheduleAnalytics.SHIFT_COUNT);
    }

    @Test
    void multiShiftAndPartialShiftFormatting() {
        TdtuM3eModels.ScheduleClassItem spanTwo = cls(
                "502045", "Lab", "A301", 1, 6, "06:50", "12:00", "2026-12-21", 2, "regular");
        TdtuM3eModels.ScheduleClassItem straddle = cls(
                "502046", "Seminar", "B201", 3, 2, "08:30", "10:20", "2026-12-21", 2, "regular");
        TdtuM3eModels.ScheduleClassItem partial = cls(
                "502047", "Tutorial", "C102", 2, 2, "07:40", "09:20", "2026-12-21", 2, "regular");
        TdtuM3eModels.ScheduleClassItem invalid = cls(
                "BAD", "Invalid", "A101", 0, 2, "", "", "2026-12-21", 2, "regular");
        TdtuM3eModels.ScheduleClassItem overflow = cls(
                "OVR", "Overflow", "A101", 16, 2, "", "", "2026-12-21", 2, "regular");

        int[] spanRange = TdtuScheduleAnalytics.shiftRangeForClass(spanTwo);
        assertNotNull(spanRange);
        assertEquals(1, spanRange[0]);
        assertEquals(2, spanRange[1]);
        assertEquals("Ca 1\u20132", TdtuScheduleAnalytics.formatShiftLabel(1, 2, true));
        assertEquals("Shift 1\u20132", TdtuScheduleAnalytics.formatShiftLabel(1, 2, false));
        assertEquals("C1\u20132", TdtuScheduleAnalytics.formatShiftCompact(1, 2, true));
        assertEquals("S1\u20132", TdtuScheduleAnalytics.formatShiftCompact(1, 2, false));
        assertEquals("Ca 1\u20132 \u00B7 Ti\u1EBFt 1\u20136",
                TdtuScheduleAnalytics.formatShiftAndPeriod(spanTwo, true));
        assertEquals("Shift 1\u20132 \u00B7 P1\u20136",
                TdtuScheduleAnalytics.formatShiftAndPeriod(spanTwo, false));

        int[] straddleRange = TdtuScheduleAnalytics.shiftRangeForClass(straddle);
        assertNotNull(straddleRange);
        assertEquals(1, straddleRange[0]);
        assertEquals(2, straddleRange[1]);

        int[] partialRange = TdtuScheduleAnalytics.shiftRangeForClass(partial);
        assertNotNull(partialRange);
        assertEquals(1, partialRange[0]);
        assertEquals(1, partialRange[1]);
        assertEquals("Ca 1", TdtuScheduleAnalytics.formatShiftLabel(1, 1, true));
        assertEquals("Shift 1", TdtuScheduleAnalytics.formatShiftLabel(1, 1, false));
        assertEquals("C1", TdtuScheduleAnalytics.formatShiftCompact(1, 1, true));
        assertEquals("S1", TdtuScheduleAnalytics.formatShiftCompact(1, 1, false));

        assertNull(TdtuScheduleAnalytics.shiftRangeForClass(invalid));
        assertNull(TdtuScheduleAnalytics.shiftRangeForClass(overflow));
        assertNull(TdtuScheduleAnalytics.shiftRangeForClass(null));
        assertEquals("", TdtuScheduleAnalytics.formatShiftAndPeriod(invalid, true));
    }

    @Test
    void roomInfoParsesBuildingsGroundFloorOnlineAndNull() {
        TdtuScheduleAnalytics.RoomInfo a301 = TdtuScheduleAnalytics.parseRoomInfo("A301");
        assertNotNull(a301);
        assertFalse(a301.online);
        assertEquals("A", a301.building);
        assertEquals("3", a301.floor);
        assertEquals("T\u00F2a A \u00B7 T\u1EA7ng 3", a301.label(true));
        assertEquals("Bldg A \u00B7 Fl 3", a301.label(false));

        TdtuScheduleAnalytics.RoomInfo a001 = TdtuScheduleAnalytics.parseRoomInfo("A001");
        assertNotNull(a001);
        assertFalse(a001.online);
        assertEquals("A", a001.building);
        assertEquals("G", a001.floor);
        assertEquals("T\u00F2a A \u00B7 Tr\u1EC7t", a001.label(true));
        assertEquals("Bldg A \u00B7 Fl G", a001.label(false));

        TdtuScheduleAnalytics.RoomInfo e0512 = TdtuScheduleAnalytics.parseRoomInfo("E0512");
        assertNotNull(e0512);
        assertEquals("E", e0512.building);
        assertEquals("5", e0512.floor);
        assertEquals("T\u00F2a E \u00B7 T\u1EA7ng 5", e0512.label(true));
        assertEquals("Bldg E \u00B7 Fl 5", e0512.label(false));

        TdtuScheduleAnalytics.RoomInfo online = TdtuScheduleAnalytics.parseRoomInfo("Online (Zoom)");
        assertNotNull(online);
        assertTrue(online.online);
        assertEquals("Online", online.label(true));
        assertEquals("Online", online.label(false));

        assertNull(TdtuScheduleAnalytics.parseRoomInfo(""));
        assertNull(TdtuScheduleAnalytics.parseRoomInfo("   "));
        assertNull(TdtuScheduleAnalytics.parseRoomInfo(null));
    }

    @Test
    void classOverlapsAndExamClassClashes() {
        TdtuM3eModels.ScheduleClassItem cn1 = cls(
                "502045", "CN1 Math", "A301", 1, 3, "06:50", "09:20", "2026-12-21", 2, "regular");
        TdtuM3eModels.ScheduleClassItem cn2 = cls(
                "503010", "CN2 Economics", "B204", 2, 2, "07:40", "09:20", "2026-12-21", 2, "regular");
        TdtuM3eModels.ScheduleClassItem disjoint = cls(
                "502050", "Afternoon", "C101", 7, 3, "12:45", "15:15", "2026-12-21", 2, "regular");
        TdtuM3eModels.ScheduleClassItem otherDay = cls(
                "502060", "Tuesday", "A301", 1, 3, "06:50", "09:20", "2026-12-22", 3, "regular");
        TdtuM3eModels.ScheduleClassItem absent = cls(
                "502070", "Absent", "A301", 1, 3, "06:50", "09:20", "2026-12-21", 2, "absent");

        List<TdtuScheduleAnalytics.ClassOverlap> overlaps = TdtuScheduleAnalytics.findClassOverlaps(
                Arrays.asList(cn1, cn2, disjoint, otherDay, absent));
        assertEquals(1, overlaps.size());
        TdtuScheduleAnalytics.ClassOverlap ov = overlaps.get(0);
        assertEquals("2026-12-21", ov.dateIso);
        assertEquals(2, ov.fromPeriod);
        assertEquals(3, ov.toPeriod);

        TdtuM3eModels.ExamItem clashingExam = exam(
                "504001", "Physics", "2026-12-21", "07:30", 90, "09:00", "Cu\u1ED1i k\u1EF3", "");
        TdtuM3eModels.ExamItem adjacentExam = exam(
                "504002", "History", "2026-12-21", "09:20", 60, "10:20", "Cu\u1ED1i k\u1EF3", "");

        List<TdtuScheduleAnalytics.ExamClassClash> clashes = TdtuScheduleAnalytics.findExamClassOverlaps(
                Arrays.asList(clashingExam, adjacentExam),
                Arrays.asList(cn1, disjoint, absent));
        assertEquals(1, clashes.size());
        assertEquals("2026-12-21", clashes.get(0).dateIso);
        assertEquals("07:30", clashes.get(0).fromHm);
        assertEquals("09:00", clashes.get(0).toHm);
        assertEquals("504001", clashes.get(0).exam.courseCode);
        assertEquals("502045", clashes.get(0).cls.courseCode);
    }

    @Test
    void shiftGridLayoutSpansAndSplitsOverlappingLanes() {
        Map<Integer, List<TdtuM3eModels.ScheduleClassItem>> weekMap = new LinkedHashMap<>();
        // Mon: 1 multi-shift block (Tiết 1-6 -> single block spanning Ca 1-2)
        TdtuM3eModels.ScheduleClassItem monSpan = cls(
                "MON1", "Long Lab", "A301", 1, 6, "06:50", "12:00", "2026-12-21", 2, "regular");
        weekMap.put(2, Collections.singletonList(monSpan));

        // Tue: 2-way overlap on Ca 1
        TdtuM3eModels.ScheduleClassItem tueA = cls(
                "TUE1", "Class A", "A101", 1, 2, "06:50", "08:30", "2026-12-22", 3, "regular");
        TdtuM3eModels.ScheduleClassItem tueB = cls(
                "TUE2", "Class B", "A102", 2, 2, "07:40", "09:20", "2026-12-22", 3, "regular");
        weekMap.put(3, Arrays.asList(tueA, tueB));

        // Wed: 3-way overlap on Ca 3
        TdtuM3eModels.ScheduleClassItem wedA = cls(
                "WED1", "Class 1", "B101", 7, 3, "12:45", "15:15", "2026-12-23", 4, "regular");
        TdtuM3eModels.ScheduleClassItem wedB = cls(
                "WED2", "Class 2", "B102", 7, 2, "12:45", "14:25", "2026-12-23", 4, "regular");
        TdtuM3eModels.ScheduleClassItem wedC = cls(
                "WED3", "Class 3", "B103", 8, 2, "13:35", "15:15", "2026-12-23", 4, "regular");
        weekMap.put(4, Arrays.asList(wedA, wedB, wedC));

        // Thu: evening class Ca 5
        TdtuM3eModels.ScheduleClassItem thuEve = cls(
                "THU1", "Evening", "E0512", 13, 3, "18:00", "20:40", "2026-12-24", 5, "regular");
        weekMap.put(5, Collections.singletonList(thuEve));

        TdtuScheduleAnalytics.ShiftGridLayout layout =
                TdtuScheduleAnalytics.computeShiftGridLayout(weekMap, "2026-12-21");

        assertEquals(7, layout.dayIsos.size());
        assertEquals("2026-12-21", layout.dayIsos.get(0));
        assertEquals("2026-12-27", layout.dayIsos.get(6));
        assertTrue(layout.hasEveningClasses);
        assertEquals(7, layout.blocks.size());

        int monCount = 0;
        int tueMask = 0;
        int wedMask = 0;
        for (TdtuScheduleAnalytics.ShiftGridBlock block : layout.blocks) {
            if (block.dayIndex == 0) {
                monCount++;
                assertEquals(1, block.startShift);
                assertEquals(2, block.endShift);
                assertEquals(0, block.subCol);
                assertEquals(1, block.subCols);
            } else if (block.dayIndex == 1) {
                assertEquals(2, block.subCols);
                assertTrue(block.subCol >= 0 && block.subCol < 2);
                tueMask |= (1 << block.subCol);
            } else if (block.dayIndex == 2) {
                assertEquals(3, block.subCols);
                assertTrue(block.subCol >= 0 && block.subCol < 3);
                wedMask |= (1 << block.subCol);
            } else if (block.dayIndex == 3) {
                assertEquals(5, block.startShift);
                assertEquals(5, block.endShift);
            }
        }
        assertEquals(1, monCount);
        assertEquals(0b11, tueMask);
        assertEquals(0b111, wedMask);
    }

    @Test
    void diacriticInsensitiveSearchAndExamKindClassification() {
        TdtuM3eModels.ScheduleClassItem course = cls(
                "502045", "Ph\u01B0\u01A1ng ph\u00E1p l\u1EADp tr\u00ECnh", "A301",
                1, 3, "06:50", "09:20", "2026-12-21", 2, "regular");
        assertTrue(TdtuScheduleAnalytics.matchesClassQuery(course, "lap trinh"));
        assertTrue(TdtuScheduleAnalytics.matchesClassQuery(course, "phuong phap"));
        assertTrue(TdtuScheduleAnalytics.matchesClassQuery(course, "502045"));
        assertTrue(TdtuScheduleAnalytics.matchesClassQuery(course, "a301"));
        assertTrue(TdtuScheduleAnalytics.matchesClassQuery(course, ""));
        assertFalse(TdtuScheduleAnalytics.matchesClassQuery(course, "kinh te"));

        TdtuM3eModels.ExamItem midterm = exam(
                "502045", "Ph\u01B0\u01A1ng ph\u00E1p l\u1EADp tr\u00ECnh",
                "2026-12-21", "07:30", 60, "08:30", "Gi\u1EEFa k\u1EF3", "");
        TdtuM3eModels.ExamItem secondFinal = exam(
                "502046", "C\u01A1 s\u1EDF d\u1EEF li\u1EC7u",
                "2026-12-22", "09:30", 90, "11:00", "Cu\u1ED1i k\u1EF3 l\u1EA7n 2", "");
        TdtuM3eModels.ExamItem regularFinal = exam(
                "502047", "To\u00E1n r\u1EDDi r\u1EA1c",
                "2026-12-23", "13:00", 90, "14:30", "Thi t\u1EADp trung", "");

        assertTrue(TdtuScheduleAnalytics.matchesExamQuery(midterm, "lap trinh"));
        assertEquals("midterm", TdtuScheduleAnalytics.classifyExamKind(midterm));
        assertEquals("second-final", TdtuScheduleAnalytics.classifyExamKind(secondFinal));
        assertEquals("final", TdtuScheduleAnalytics.classifyExamKind(regularFinal));
    }

    @Test
    void subjectColorsPassWcagAaAndRoundTripSerialization() {
        List<TdtuScheduleAnalytics.SubjectColorSpec> colors = TdtuScheduleAnalytics.getSubjectColors();
        assertEquals(10, colors.size());

        for (TdtuScheduleAnalytics.SubjectColorSpec spec : colors) {
            double darkRatio = M3eColorScheme.contrastRatio(spec.fg(true), spec.bg(true));
            double lightRatio = M3eColorScheme.contrastRatio(spec.fg(false), spec.bg(false));
            assertTrue(
                    darkRatio >= 4.5,
                    spec.id + " dark contrast " + String.format(Locale.US, "%.2f", darkRatio) + ":1 < 4.5:1"
            );
            assertTrue(
                    lightRatio >= 4.5,
                    spec.id + " light contrast " + String.format(Locale.US, "%.2f", lightRatio) + ":1 < 4.5:1"
            );
            assertNotEquals(0, spec.dotArgb);
        }

        Map<String, String> overrides = TdtuScheduleAnalytics.parseSubjectColorMap(
                "502045=rose;BAD KEY=teal;503010=neon;corrupted;;504001=emerald;"
        );
        assertEquals(2, overrides.size());
        assertEquals("rose", overrides.get("502045"));
        assertEquals("emerald", overrides.get("504001"));

        TdtuScheduleAnalytics.SubjectColorSpec resolved =
                TdtuScheduleAnalytics.resolveSubjectColor("502045", "Programming", overrides);
        assertEquals("rose", resolved.id);

        TdtuScheduleAnalytics.SubjectColorSpec auto1 =
                TdtuScheduleAnalytics.resolveSubjectColor("999001", "Auto Course", Collections.emptyMap());
        TdtuScheduleAnalytics.SubjectColorSpec auto2 =
                TdtuScheduleAnalytics.resolveSubjectColor("999001", "Auto Course", Collections.emptyMap());
        assertEquals(auto1.id, auto2.id);

        String serialized = TdtuScheduleAnalytics.serializeSubjectColorMap(overrides);
        Map<String, String> roundTrip = TdtuScheduleAnalytics.parseSubjectColorMap(serialized);
        assertEquals(overrides, roundTrip);

        // Enforce 100-entry cap on both serialize and parse
        Map<String, String> large = new LinkedHashMap<>();
        StringBuilder largeRaw = new StringBuilder();
        for (int i = 0; i < 120; i++) {
            String key = "CS" + i;
            String val = colors.get(i % colors.size()).id;
            large.put(key, val);
            if (i > 0) {
                largeRaw.append(';');
            }
            largeRaw.append(key).append('=').append(val);
        }
        assertEquals(100, TdtuScheduleAnalytics.parseSubjectColorMap(largeRaw.toString()).size());
        String serializedLarge = TdtuScheduleAnalytics.serializeSubjectColorMap(large);
        assertEquals(100, TdtuScheduleAnalytics.parseSubjectColorMap(serializedLarge).size());
    }

    @Test
    void examOverlapsDetectPartialConflictsAndIgnoreAdjacentOrDatelessExams() {
        TdtuM3eModels.ExamItem e1 = exam("E1", "Math", "2026-12-21", "07:30", 90, "09:00", "Cu\u1ed1i k\u1ef3", "");
        TdtuM3eModels.ExamItem e2 = exam("E2", "Physics", "2026-12-21", "08:30", 90, "10:00", "Cu\u1ed1i k\u1ef3", "");
        TdtuM3eModels.ExamItem e3Adjacent = exam("E3", "Chem", "2026-12-21", "09:00", 60, "10:00", "Cu\u1ed1i k\u1ef3", "");
        TdtuM3eModels.ExamItem e4OtherDay = exam("E4", "Bio", "2026-12-22", "07:30", 90, "09:00", "Cu\u1ed1i k\u1ef3", "");
        TdtuM3eModels.ExamItem e5Dateless = exam("E5", "Art", "", "07:30", 90, "09:00", "Cu\u1ed1i k\u1ef3", "");

        List<TdtuScheduleAnalytics.ExamOverlap> overlaps = TdtuScheduleAnalytics.findExamOverlaps(
                Arrays.asList(e1, e2, e3Adjacent, e4OtherDay, e5Dateless));
        // (e1, e2): 08:30-09:00; (e2, e3Adjacent): 09:00-10:00; (e1, e3Adjacent) is adjacent (09:00 == 09:00) -> NOT overlapping
        assertEquals(2, overlaps.size());
        assertEquals("2026-12-21", overlaps.get(0).dateIso);
        assertEquals("08:30", overlaps.get(0).fromHm);
        assertEquals("09:00", overlaps.get(0).toHm);
        assertEquals("2026-12-21", overlaps.get(1).dateIso);
        assertEquals("09:00", overlaps.get(1).fromHm);
        assertEquals("10:00", overlaps.get(1).toHm);

        assertTrue(TdtuScheduleAnalytics.findExamOverlaps(Arrays.asList(e1, e3Adjacent, e4OtherDay)).isEmpty());
        assertTrue(TdtuScheduleAnalytics.findExamOverlaps(Collections.<TdtuM3eModels.ExamItem>emptyList()).isEmpty());
    }

    @Test
    void examTimeGridLayoutHandlesOverlapsDynamicBoundsDatelessAndEmpty() {
        String monday = "2026-12-21";

        // Empty list defaults to 7..18 with 7 Mon-Sun dayIsos
        TdtuScheduleAnalytics.ExamTimeGridLayout empty =
                TdtuScheduleAnalytics.computeExamTimeGridLayout(Collections.<TdtuM3eModels.ExamItem>emptyList(), monday);
        assertEquals(7, empty.dayIsos.size());
        assertEquals("2026-12-21", empty.dayIsos.get(0));
        assertEquals("2026-12-27", empty.dayIsos.get(6));
        assertEquals(7, empty.startHour);
        assertEquals(18, empty.endHour);
        assertTrue(empty.blocks.isEmpty());
        assertTrue(empty.datelessExams.isEmpty());

        // Single early exam clamps to [6, 22] with span >= 4
        TdtuM3eModels.ExamItem early = exam("EARLY", "Early", "2026-12-21", "05:30", 60, "06:30", "Final", "");
        TdtuScheduleAnalytics.ExamTimeGridLayout earlyLayout =
                TdtuScheduleAnalytics.computeExamTimeGridLayout(Collections.singletonList(early), monday);
        assertEquals(6, earlyLayout.startHour);
        assertEquals(10, earlyLayout.endHour);

        // Single late exam clamps endHour to 22 and keeps span >= 4
        TdtuM3eModels.ExamItem late = exam("LATE", "Late", "2026-12-21", "20:00", 90, "21:30", "Final", "");
        TdtuScheduleAnalytics.ExamTimeGridLayout lateLayout =
                TdtuScheduleAnalytics.computeExamTimeGridLayout(Collections.singletonList(late), monday);
        assertEquals(18, lateLayout.startHour);
        assertEquals(22, lateLayout.endHour);

        // 2-way overlap (Mon), 3-way overlap (Wed), dateless (empty & sentinel), out-of-week excluded
        TdtuM3eModels.ExamItem monA = exam("M1", "Mon A", "2026-12-21", "07:30", 90, "09:00", "Final", "");
        TdtuM3eModels.ExamItem monB = exam("M2", "Mon B", "2026-12-21", "08:00", 90, "09:30", "Final", "");
        TdtuM3eModels.ExamItem wedA = exam("W1", "Wed A", "2026-12-23", "13:00", 90, "14:30", "Final", "");
        TdtuM3eModels.ExamItem wedB = exam("W2", "Wed B", "2026-12-23", "13:30", 90, "15:00", "Final", "");
        TdtuM3eModels.ExamItem wedC = exam("W3", "Wed C", "2026-12-23", "14:00", 90, "15:30", "Final", "");
        TdtuM3eModels.ExamItem datelessEmpty = exam("D1", "TBD 1", "", "07:30", 60, "08:30", "Final", "");
        TdtuM3eModels.ExamItem datelessSentinel = exam("D2", "TBD 2", "0001-01-01", "07:30", 60, "08:30", "Final", "");
        TdtuM3eModels.ExamItem nextWeek = exam("NW", "Next Week", "2026-12-28", "07:30", 60, "08:30", "Final", "");

        TdtuScheduleAnalytics.ExamTimeGridLayout layout = TdtuScheduleAnalytics.computeExamTimeGridLayout(
                Arrays.asList(monA, monB, wedA, wedB, wedC, datelessEmpty, datelessSentinel, nextWeek),
                monday
        );
        assertEquals(7, layout.startHour);
        assertEquals(16, layout.endHour);
        assertEquals(5, layout.blocks.size());
        assertEquals(2, layout.datelessExams.size());

        int monMask = 0;
        int wedMask = 0;
        for (TdtuScheduleAnalytics.ExamGridBlock block : layout.blocks) {
            if (block.dayIndex == 0) {
                assertEquals(2, block.subCols);
                monMask |= (1 << block.subCol);
            } else if (block.dayIndex == 2) {
                assertEquals(3, block.subCols);
                wedMask |= (1 << block.subCol);
            }
        }
        assertEquals(0b11, monMask);
        assertEquals(0b111, wedMask);
    }

    @Test
    void defaultExamWeekMondayAnchorsToCurrentUpcomingPastOrToday() {
        TdtuM3eModels.ExamItem thisWeekTue = exam("T1", "This Week", "2026-12-15", "07:30", 60, "08:30", "Final", "");
        TdtuM3eModels.ExamItem pastDec01 = exam("P1", "Past 1", "2026-12-01", "07:30", 60, "08:30", "Final", "");
        TdtuM3eModels.ExamItem pastDec10 = exam("P2", "Past 2", "2026-12-10", "07:30", 60, "08:30", "Final", "");
        TdtuM3eModels.ExamItem nextDec28 = exam("U1", "Upcoming 1", "2026-12-28", "07:30", 60, "08:30", "Final", "");
        TdtuM3eModels.ExamItem laterJan05 = exam("U2", "Upcoming 2", "2027-01-05", "07:30", 60, "08:30", "Final", "");
        TdtuM3eModels.ExamItem dateless = exam("D1", "TBD", "", "07:30", 60, "08:30", "Final", "");

        // Today is Sun 2026-12-20 -> today's week Monday is 2026-12-14
        assertEquals("2026-12-14", TdtuScheduleAnalytics.findDefaultExamWeekMonday(
                Arrays.asList(thisWeekTue, pastDec01, nextDec28), "2026-12-20"));
        // No exam this week -> nearest upcoming exam's Monday
        assertEquals("2026-12-28", TdtuScheduleAnalytics.findDefaultExamWeekMonday(
                Arrays.asList(pastDec01, laterJan05, nextDec28, dateless), "2026-12-20"));
        // Only past exams -> latest past exam's Monday (2026-12-10 is Thu -> Mon 2026-12-07)
        assertEquals("2026-12-07", TdtuScheduleAnalytics.findDefaultExamWeekMonday(
                Arrays.asList(pastDec01, pastDec10, dateless), "2026-12-20"));
        // Empty or only dateless -> today's Monday
        assertEquals("2026-12-14", TdtuScheduleAnalytics.findDefaultExamWeekMonday(
                Collections.singletonList(dateless), "2026-12-20"));
        assertEquals("2026-12-14", TdtuScheduleAnalytics.findDefaultExamWeekMonday(
                Collections.<TdtuM3eModels.ExamItem>emptyList(), "2026-12-20"));
    }
}
