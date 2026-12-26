package me.toidicakhia.extension.tdtu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.json.JSONObject;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import me.toidicakhia.extension.tdtu.m3e.M3eShapes.SegPos;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eApiClient.ScheduleSnapshot;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels;
import me.toidicakhia.extension.tdtu.widget.TdtuWidgetLogic;
import me.toidicakhia.extension.tdtu.widget.TdtuWidgetLogic.Countdown;
import me.toidicakhia.extension.tdtu.widget.TdtuWidgetLogic.Event;
import me.toidicakhia.extension.tdtu.widget.TdtuWidgetLogic.Row;
import me.toidicakhia.extension.tdtu.widget.TdtuWidgetLogic.Unit;
import me.toidicakhia.extension.tdtu.widget.TdtuWidgetOptions;

class TdtuWidgetLogicTest {

    /** A Monday. */
    private static final String MON = "2027-03-01";
    private static final String TUE = "2027-03-02";
    private static final String WED = "2027-03-03";

    private static TdtuM3eModels.ScheduleClassItem cls(
            String code, String dateIso, String startTime, String endTime, String status
    ) {
        // The start time doubles as the period so same-day classes are not deduplicated.
        return new TdtuM3eModels.ScheduleClassItem(
                code, "Course " + code, "01", "", "A101",
                TdtuM3eModels.parseMinutesOfDay(startTime), 1, startTime, endTime,
                dateIso, TdtuTodayScheduleEngine.isoDateToTdtuThu(dateIso), status, "", ""
        );
    }

    private static TdtuM3eModels.ScheduleClassItem cls(
            String code, String dateIso, String startTime, String endTime
    ) {
        return cls(code, dateIso, startTime, endTime, "regular");
    }

    private static TdtuM3eModels.ExamItem exam(
            String code, String name, String dateIso, String startTime, int durationMin, String endTime
    ) {
        return new TdtuM3eModels.ExamItem(
                "1", code, name, "01", "", dateIso, "", 2,
                startTime, durationMin, endTime, "C301", "", "", 0
        );
    }

    private static ScheduleSnapshot snapshot(Object... items) {
        List<TdtuM3eModels.ScheduleClassItem> classes = new ArrayList<>();
        List<TdtuM3eModels.ExamItem> exams = new ArrayList<>();
        for (Object item : items) {
            if (item instanceof TdtuM3eModels.ExamItem) {
                exams.add((TdtuM3eModels.ExamItem) item);
            } else {
                classes.add((TdtuM3eModels.ScheduleClassItem) item);
            }
        }
        return new ScheduleSnapshot(true,
                new TdtuM3eModels.TimetableBundle(null, null, classes, null, -1), exams);
    }

    private static TdtuWidgetOptions options() {
        TdtuWidgetOptions o = new TdtuWidgetOptions();
        o.hideAbsent = false;
        return o;
    }

    /** One token per row: {@code TYPE day-of-month code}. */
    private static List<String> describe(List<Row> rows) {
        List<String> out = new ArrayList<>();
        for (Row r : rows) {
            out.add(r.type + " " + r.dateIso.substring(8) + (r.event != null ? " " + r.event.code : ""));
        }
        return out;
    }

    private static List<String> codes(List<Event> events) {
        List<String> out = new ArrayList<>();
        for (Event e : events) {
            out.add(e.code);
        }
        return out;
    }

    private static Event only(ScheduleSnapshot snapshot, String iso) {
        List<Event> events = TdtuWidgetLogic.eventsOn(snapshot, iso, options());
        assertEquals(1, events.size());
        return events.get(0);
    }

    private static void assertCountdown(
            Countdown c, boolean running, Unit unit, int amount, String targetIso, int targetMin
    ) {
        assertEquals(running, c.running);
        assertEquals(unit, c.unit);
        assertEquals(amount, c.amount);
        assertEquals(targetIso, c.targetIso);
        assertEquals(targetMin, c.targetMin);
    }

    // ---- options ----

    @Test
    void optionsDefaults() {
        TdtuWidgetOptions o = TdtuWidgetOptions.fromJson("{}");
        assertEquals("tinted", o.background);
        assertEquals(100, o.opacity);
        assertEquals("app", o.theme);
        assertEquals("both", o.content);
        assertTrue(o.showMonth);
        assertEquals("s", o.textSize);
        assertEquals("dim", o.past);
        assertEquals("cards", o.style);
        assertEquals("side", o.dayLabels);
        assertEquals("comfortable", o.density);
        assertEquals("month", o.range);
        assertTrue(o.showToday);
        assertFalse(o.emptyDays);
        assertEquals("top", o.header);
        assertFalse(o.invertText);
        assertEquals("", o.target);
    }

    @Test
    void optionsRoundTripEveryField() throws Exception {
        String json = "{\"background\":\"solid\",\"opacity\":40,\"theme\":\"dark\",\"content\":\"exams\","
                + "\"hideAbsent\":true,\"showMonth\":false,\"textSize\":\"xl\",\"past\":\"hide\","
                + "\"style\":\"classic\",\"dayLabels\":\"inline\",\"density\":\"compact\","
                + "\"range\":\"this_week\",\"showToday\":false,\"emptyDays\":true,"
                + "\"header\":\"hidden\",\"invertText\":true,\"target\":\"501001\"}";
        TdtuWidgetOptions o = TdtuWidgetOptions.fromJson(json);
        assertEquals("solid", o.background);
        assertEquals(40, o.opacity);
        assertEquals("501001", o.target);
        JSONObject expected = new JSONObject(json);
        JSONObject actual = new JSONObject(o.toJson());
        assertEquals(17, expected.length());
        assertEquals(expected.length(), actual.length());
        for (Iterator<String> keys = expected.keys(); keys.hasNext(); ) {
            String key = keys.next();
            assertEquals(expected.get(key), actual.get(key), key);
        }
    }

    @Test
    void optionsGarbageFallsBackPerField() {
        for (String raw : new String[]{null, "", "not json", "[1,2]", "{\"opacity\":"}) {
            TdtuWidgetOptions o = TdtuWidgetOptions.fromJson(raw);
            assertEquals("tinted", o.background);
            assertEquals(100, o.opacity);
        }
        TdtuWidgetOptions o = TdtuWidgetOptions.fromJson("{\"background\":\"plaid\",\"theme\":7,"
                + "\"showMonth\":\"no\",\"emptyDays\":null,\"target\":{},\"range\":\"week\"}");
        assertEquals("tinted", o.background);
        assertEquals("app", o.theme);
        assertTrue(o.showMonth);
        assertFalse(o.emptyDays);
        assertEquals("", o.target);
        assertEquals("week", o.range);

        for (String bad : new String[]{"10", "110", "55", "-20", "\"80\"", "true", "80.5"}) {
            assertEquals(100, TdtuWidgetOptions.fromJson("{\"opacity\":" + bad + "}").opacity, bad);
        }
        assertEquals(20, TdtuWidgetOptions.fromJson("{\"opacity\":20}").opacity);
    }

    @Test
    void optionsHideAbsentDefaultsToAppSetting() {
        boolean before = TdtuRuntimeConfig.m3eScheduleHideAbsent;
        try {
            TdtuRuntimeConfig.m3eScheduleHideAbsent = true;
            assertTrue(TdtuWidgetOptions.fromJson("{}").hideAbsent);
            assertFalse(TdtuWidgetOptions.fromJson("{\"hideAbsent\":false}").hideAbsent);
        } finally {
            TdtuRuntimeConfig.m3eScheduleHideAbsent = before;
        }
    }

    @Test
    void nothingFoundWithAnUnavailableRequestedFeedSaysNoData() {
        TdtuM3eModels.TimetableBundle empty =
                new TdtuM3eModels.TimetableBundle(null, null, new ArrayList<>(), null, -1);
        ScheduleSnapshot failed = new ScheduleSnapshot(true, empty, null);
        ScheduleSnapshot missingClasses = new ScheduleSnapshot(true, null, new ArrayList<>());
        ScheduleSnapshot loaded = new ScheduleSnapshot(true, empty, new ArrayList<>());
        assertEquals("widget_no_data", TdtuWidgetLogic.emptyKey(failed, "both", true, true));
        assertEquals("widget_no_data", TdtuWidgetLogic.emptyKey(missingClasses, "both", true, true));
        assertEquals("widget_empty", TdtuWidgetLogic.emptyKey(missingClasses, "exams", true, true));
        // A placeholder row would still say that nothing is left.
        assertEquals("widget_no_data", TdtuWidgetLogic.emptyKey(failed, "both", true, false));
        assertEquals("widget_empty", TdtuWidgetLogic.emptyKey(failed, "classes", true, true));
        assertEquals("widget_empty", TdtuWidgetLogic.emptyKey(loaded, "both", true, true));
        assertNull(TdtuWidgetLogic.emptyKey(failed, "both", false, false));
    }

    // ---- events ----

    @Test
    void eventsAreFilteredAndSortedWithUnknownStartLast() {
        ScheduleSnapshot s = snapshot(
                cls("LATE", MON, "13:00", "15:30"),
                cls("GONE", MON, "09:30", "11:10", "absent"),
                exam("NOTIME", "", MON, "", 60, ""),
                exam("EXAM", "Final", MON, "07:30", 90, "09:00"),
                cls("OTHER", TUE, "06:50", "08:30"));
        TdtuWidgetOptions o = options();
        List<Event> all = TdtuWidgetLogic.eventsOn(s, MON, o);
        assertEquals(Arrays.asList("EXAM", "GONE", "LATE", "NOTIME"), codes(all));
        assertTrue(all.get(0).exam);
        assertEquals("Final", all.get(0).title);
        assertEquals(450, all.get(0).startMin);
        assertEquals(540, all.get(0).endMin);
        assertEquals("NOTIME", all.get(3).title);
        assertEquals(-1, all.get(3).startMin);

        o.hideAbsent = true;
        assertEquals(Arrays.asList("EXAM", "LATE", "NOTIME"), codes(TdtuWidgetLogic.eventsOn(s, MON, o)));
        o.content = "classes";
        assertEquals(Collections.singletonList("LATE"), codes(TdtuWidgetLogic.eventsOn(s, MON, o)));
        o.content = "exams";
        assertEquals(Arrays.asList("EXAM", "NOTIME"), codes(TdtuWidgetLogic.eventsOn(s, MON, o)));
    }

    @Test
    void eventsWithoutTimetableStillShowExams() {
        ScheduleSnapshot s = new ScheduleSnapshot(true, null,
                Collections.singletonList(exam("E", "", MON, "08:00", 45, "")));
        assertEquals(Collections.singletonList("E"), codes(TdtuWidgetLogic.eventsOn(s, MON, options())));
    }

    @Test
    void examEndFallsBackToDuration() {
        Event timed = only(snapshot(exam("E", "", MON, "08:00", 45, "")), MON);
        assertEquals(525, timed.endMin);
        assertEquals("08:45", timed.endTime);
        assertEquals(540, only(snapshot(exam("E", "", MON, "08:00", 0, "")), MON).endMin);
        // The parser wraps an end past midnight to 00:30; the event must not look already ended.
        assertEquals(1440, only(snapshot(exam("E", "", MON, "23:00", 90, "00:30")), MON).endMin);
    }

    @Test
    void endedNeedsAPastDateOrAKnownPastEnd() {
        Event e = only(snapshot(cls("A", MON, "07:40", "10:20")), MON);
        assertFalse(TdtuWidgetLogic.ended(e, MON, 619));
        assertTrue(TdtuWidgetLogic.ended(e, MON, 620));
        assertTrue(TdtuWidgetLogic.ended(e, TUE, 0));
        assertFalse(TdtuWidgetLogic.ended(e, "2027-02-28", 1439));

        Event noEnd = only(snapshot(cls("B", MON, "07:40", "")), MON);
        assertFalse(TdtuWidgetLogic.ended(noEnd, MON, 1439));
        assertTrue(TdtuWidgetLogic.ended(noEnd, TUE, 0));
    }

    // ---- agenda ----

    @Test
    void agendaPastModes() {
        ScheduleSnapshot s = snapshot(
                cls("A", MON, "06:50", "08:30"), cls("B", MON, "09:30", "11:10"));
        TdtuWidgetOptions o = options();
        List<Row> rows = TdtuWidgetLogic.agendaRows(s, MON, 540, o);
        assertEquals(Arrays.asList("EVENT 01 A", "EVENT 01 B"), describe(rows));
        assertTrue(rows.get(0).dimmed);
        assertFalse(rows.get(1).dimmed);

        o.past = "show";
        rows = TdtuWidgetLogic.agendaRows(s, MON, 540, o);
        assertEquals(2, rows.size());
        assertFalse(rows.get(0).dimmed);

        o.past = "hide";
        rows = TdtuWidgetLogic.agendaRows(s, MON, 540, o);
        assertEquals(Collections.singletonList("EVENT 01 B"), describe(rows));
        assertEquals(SegPos.SINGLE, rows.get(0).pos);
        assertTrue(rows.get(0).firstOfDay);
    }

    @Test
    void agendaPlaceholderAndEmptyDays() {
        ScheduleSnapshot s = snapshot(cls("A", WED, "06:50", "08:30"));
        TdtuWidgetOptions o = options();
        o.range = "this_week";
        assertEquals(Arrays.asList("PLACEHOLDER 01", "EVENT 03 A"),
                describe(TdtuWidgetLogic.agendaRows(s, MON, 540, o)));

        o.emptyDays = true;
        assertEquals(Arrays.asList("PLACEHOLDER 01", "EMPTY 02", "EVENT 03 A",
                        "EMPTY 04", "EMPTY 05", "EMPTY 06", "EMPTY 07"),
                describe(TdtuWidgetLogic.agendaRows(s, MON, 540, o)));

        o.showToday = false;
        o.emptyDays = false;
        assertEquals(Collections.singletonList("EVENT 03 A"),
                describe(TdtuWidgetLogic.agendaRows(s, MON, 540, o)));

        // A today whose events all ended and are hidden is eventless too.
        o.showToday = true;
        o.past = "hide";
        assertEquals(Collections.singletonList("PLACEHOLDER 03"),
                describe(TdtuWidgetLogic.agendaRows(s, WED, 600, o)));
    }

    @Test
    void agendaRanges() {
        TdtuWidgetOptions o = options();
        o.emptyDays = true;
        String[] ranges = {"day", "week", "two_weeks", "month", "this_week", "this_month"};
        // From Friday 2027-03-26.
        int[] days = {1, 7, 14, 30, 3, 6};
        for (int i = 0; i < ranges.length; i++) {
            o.range = ranges[i];
            assertEquals(days[i],
                    TdtuWidgetLogic.agendaRows(snapshot(), "2027-03-26", 0, o).size(), ranges[i]);
        }
        o.range = "this_week";
        assertEquals(1, TdtuWidgetLogic.agendaRows(snapshot(), "2027-03-07", 0, o).size());
    }

    @Test
    void agendaLabelsAndPositions() {
        ScheduleSnapshot s = snapshot(
                cls("A", MON, "06:50", "08:30"), cls("B", MON, "09:30", "11:10"),
                cls("C", MON, "13:00", "14:40"), cls("D", TUE, "06:50", "08:30"),
                cls("E", TUE, "09:30", "11:10"));
        TdtuWidgetOptions o = options();
        List<Row> rows = TdtuWidgetLogic.agendaRows(s, MON, 0, o);
        SegPos[] pos = {SegPos.TOP, SegPos.MIDDLE, SegPos.BOTTOM, SegPos.TOP, SegPos.BOTTOM};
        boolean[] first = {true, false, false, true, false};
        assertEquals(5, rows.size());
        for (int i = 0; i < 5; i++) {
            assertEquals(pos[i], rows.get(i).pos);
            assertEquals(first[i], rows.get(i).firstOfDay);
        }

        List<String> labelled = Arrays.asList("LABEL 01", "EVENT 01 A", "EVENT 01 B", "EVENT 01 C",
                "LABEL 02", "EVENT 02 D", "EVENT 02 E");
        o.dayLabels = "inline";
        rows = TdtuWidgetLogic.agendaRows(s, MON, 0, o);
        assertEquals(labelled, describe(rows));
        assertEquals(SegPos.TOP, rows.get(1).pos);
        o.dayLabels = "side";
        o.style = "classic";
        assertEquals(labelled, describe(TdtuWidgetLogic.agendaRows(s, MON, 0, o)));
    }

    @Test
    void agendaMonthLabelOnlyWhereTheMonthChanges() {
        ScheduleSnapshot s = snapshot(
                cls("A", "2027-03-30", "06:50", "08:30"),
                cls("B", "2027-04-02", "06:50", "08:30"), cls("C", "2027-04-02", "09:30", "11:10"),
                cls("D", "2027-04-05", "06:50", "08:30"));
        TdtuWidgetOptions o = options();
        List<Row> rows = TdtuWidgetLogic.agendaRows(s, "2027-03-30", 0, o);
        assertEquals(4, rows.size());
        assertNull(rows.get(0).monthLabelIso);
        assertEquals("2027-04-02", rows.get(1).monthLabelIso);
        assertNull(rows.get(2).monthLabelIso);
        assertNull(rows.get(3).monthLabelIso);

        // With day labels, the label row carries it.
        o.dayLabels = "inline";
        rows = TdtuWidgetLogic.agendaRows(s, "2027-03-30", 0, o);
        assertEquals("LABEL 02", describe(rows).get(2));
        assertEquals("2027-04-02", rows.get(2).monthLabelIso);
        assertNull(rows.get(3).monthLabelIso);

        o.showMonth = false;
        for (Row r : TdtuWidgetLogic.agendaRows(s, "2027-03-30", 0, o)) {
            assertNull(r.monthLabelIso);
        }
    }

    private static ScheduleSnapshot busyDays(int perDay) {
        List<Object> items = new ArrayList<>();
        for (int d = 0; d < 30; d++) {
            for (int i = 0; i < perDay; i++) {
                items.add(cls("C" + i, TdtuM3eModels.addDaysToIsoDate(MON, d),
                        "1" + i + ":00", "1" + i + ":50"));
            }
        }
        return snapshot(items.toArray());
    }

    @Test
    void agendaCapsAtHundredRows() {
        TdtuWidgetOptions o = options();
        List<Row> rows = TdtuWidgetLogic.agendaRows(busyDays(7), MON, 0, o);
        assertEquals(100, rows.size());
        // Day 15 is cut to two events, so its group must still close.
        assertEquals(SegPos.TOP, rows.get(98).pos);
        assertEquals(SegPos.BOTTOM, rows.get(99).pos);

        // 11 days of label + 8 events fill 99 rows; row 100 would be a lone label.
        o.dayLabels = "inline";
        rows = TdtuWidgetLogic.agendaRows(busyDays(8), MON, 0, o);
        assertEquals(99, rows.size());
        assertEquals(Row.Type.EVENT, rows.get(98).type);
    }

    // ---- today ----

    @Test
    void todayRowsLookAheadOnlyWhenNothingIsLeft() {
        ScheduleSnapshot s = snapshot(
                cls("A", MON, "06:50", "08:30"), cls("B", MON, "09:30", "11:10"),
                cls("C", TUE, "06:50", "08:30"), cls("D", TUE, "09:30", "11:10"),
                cls("E", TUE, "13:00", "14:40"));
        TdtuWidgetOptions o = options();
        List<Row> rows = TdtuWidgetLogic.todayRows(s, MON, 669, o);
        assertEquals(Arrays.asList("EVENT 01 A", "EVENT 01 B"), describe(rows));
        assertTrue(rows.get(0).dimmed);
        assertFalse(rows.get(1).dimmed);
        assertFalse(rows.get(1).quiet);

        rows = TdtuWidgetLogic.todayRows(s, MON, 670, o);
        assertEquals(Arrays.asList("EVENT 01 A", "EVENT 01 B", "LABEL 01", "EVENT 02 C", "EVENT 02 D"),
                describe(rows));
        assertTrue(rows.get(1).dimmed);
        assertTrue(rows.get(3).quiet);
        assertFalse(rows.get(3).dimmed);
        assertTrue(rows.get(3).firstOfDay);
        assertEquals(SegPos.TOP, rows.get(3).pos);
        assertEquals(SegPos.BOTTOM, rows.get(4).pos);

        o.past = "hide";
        assertEquals(Arrays.asList("LABEL 01", "EVENT 02 C", "EVENT 02 D"),
                describe(TdtuWidgetLogic.todayRows(s, MON, 670, o)));
        assertEquals(Collections.singletonList("EVENT 01 B"),
                describe(TdtuWidgetLogic.todayRows(s, MON, 600, o)));
        // Nothing today, nothing tomorrow.
        assertEquals(Collections.singletonList("LABEL 03"),
                describe(TdtuWidgetLogic.todayRows(s, WED, 0, o)));
    }

    // ---- month grid ----

    @Test
    void monthGridIsMondayFirstAndOnlyAsTallAsNeeded() {
        List<String> feb = TdtuWidgetLogic.monthDays(2027 * 12 + 1);
        assertEquals(28, feb.size());
        assertEquals("2027-02-01", feb.get(0));
        assertEquals("2027-02-28", feb.get(27));

        List<String> dec = TdtuWidgetLogic.monthDays(2026 * 12 + 11);
        assertEquals(35, dec.size());
        assertEquals("2026-11-30", dec.get(0));
        assertEquals("2026-12-01", dec.get(1));
        assertEquals("2027-01-03", dec.get(34));

        List<String> may = TdtuWidgetLogic.monthDays(2027 * 12 + 4);
        assertEquals(42, may.size());
        assertEquals("2027-04-26", may.get(0));
        assertEquals("2027-05-01", may.get(5));
        assertEquals("2027-06-06", may.get(41));
    }

    // ---- countdown ----

    @Test
    void countdownUnits() {
        Event tue10 = only(snapshot(cls("A", TUE, "10:00", "11:00")), TUE);
        assertCountdown(TdtuWidgetLogic.countdown(tue10, MON, 540), false, Unit.DAYS, 1, TUE, 600);  // 25 h
        assertCountdown(TdtuWidgetLogic.countdown(tue10, MON, 600), false, Unit.DAYS, 1, TUE, 600);  // 24 h
        assertCountdown(TdtuWidgetLogic.countdown(tue10, MON, 601), false, Unit.HOURS, 23, TUE, 600);
        assertCountdown(TdtuWidgetLogic.countdown(tue10, TUE, 510), false, Unit.HOURS, 2, TUE, 600); // 90 min
        assertCountdown(TdtuWidgetLogic.countdown(tue10, TUE, 511), false, Unit.HOURS, 1, TUE, 600);
        assertCountdown(TdtuWidgetLogic.countdown(tue10, TUE, 540), false, Unit.HOURS, 1, TUE, 600);
        assertCountdown(TdtuWidgetLogic.countdown(tue10, TUE, 541), false, Unit.CLOCK, 59, TUE, 600);
    }

    @Test
    void countdownRunningTargetsTheEnd() {
        Event e = only(snapshot(cls("A", MON, "07:40", "10:20")), MON);
        assertCountdown(TdtuWidgetLogic.countdown(e, MON, 460), true, Unit.HOURS, 3, MON, 620);
        assertCountdown(TdtuWidgetLogic.countdown(e, MON, 600), true, Unit.CLOCK, 20, MON, 620);
    }

    @Test
    void countdownAcrossMidnight() {
        Event early = only(snapshot(exam("E", "", TUE, "00:30", 60, "01:30")), TUE);
        assertCountdown(TdtuWidgetLogic.countdown(early, MON, 1410), false, Unit.HOURS, 1, TUE, 30);
        assertCountdown(TdtuWidgetLogic.countdown(early, MON, 1411), false, Unit.CLOCK, 59, TUE, 30);
        // 33 hours away but two calendar days.
        Event wed8 = only(snapshot(cls("A", WED, "08:00", "09:00")), WED);
        assertCountdown(TdtuWidgetLogic.countdown(wed8, MON, 1380), false, Unit.DAYS, 2, WED, 480);
    }

    @Test
    void countdownEventPicksTheSoonestBoundary() {
        ScheduleSnapshot s = snapshot(
                exam("NOTIME", "", MON, "", 60, ""),
                cls("NOEND", MON, "06:00", ""),
                cls("GONE", MON, "07:00", "07:30", "absent"),
                cls("LONG", MON, "07:40", "10:20"),
                exam("MID", "", MON, "09:00", 30, "09:30"),
                cls("NEXT", TUE, "06:50", "08:30"));
        TdtuWidgetOptions o = options();
        assertEquals("NOEND", TdtuWidgetLogic.countdownEvent(s, MON, 350, o).code);
        // NOEND has started and has no end: no boundary left.
        assertEquals("LONG", TdtuWidgetLogic.countdownEvent(s, MON, 410, o).code);
        assertEquals("MID", TdtuWidgetLogic.countdownEvent(s, MON, 500, o).code);
        assertEquals("LONG", TdtuWidgetLogic.countdownEvent(s, MON, 570, o).code);
        assertEquals("NEXT", TdtuWidgetLogic.countdownEvent(s, MON, 620, o).code);
        assertNull(TdtuWidgetLogic.countdownEvent(s, TUE, 510, o));
    }

    @Test
    void countdownEventHonoursTargetAndHorizon() {
        ScheduleSnapshot s = snapshot(
                cls("PAST", MON, "06:50", "08:30"), cls("OTHER", TUE, "06:50", "08:30"),
                cls("PIN", WED, "06:50", "08:30"),
                cls("EDGE", "2027-08-28", "06:50", "08:30"),    // +180 days
                cls("FAR", "2027-08-29", "06:50", "08:30"));    // +181 days
        TdtuWidgetOptions o = options();
        o.target = "PIN";
        assertEquals("PIN", TdtuWidgetLogic.countdownEvent(s, MON, 600, o).code);
        o.target = "PAST";
        assertNull(TdtuWidgetLogic.countdownEvent(s, MON, 600, o));
        o.target = "EDGE";
        assertNotNull(TdtuWidgetLogic.countdownEvent(s, MON, 600, o));
        o.target = "FAR";
        assertNull(TdtuWidgetLogic.countdownEvent(s, MON, 600, o));
    }

    // ---- next change ----

    private static int next(ScheduleSnapshot s, int now, Event... countdowns) {
        return TdtuWidgetLogic.nextChange(s, MON, now, Arrays.asList(countdowns));
    }

    @Test
    void nextChangeWithoutCountdown() {
        assertEquals(840, next(snapshot(), 600));
        assertEquals(1, next(snapshot(), 1439));
        ScheduleSnapshot s = snapshot(cls("A", MON, "07:40", "10:20"), exam("NOTIME", "", MON, "", 60, ""));
        assertEquals(60, next(s, 400));
        assertEquals(160, next(s, 460));
        assertEquals(820, next(s, 620));
        // An event with an unknown start never counts, even if its end is known.
        assertEquals(840, next(snapshot(cls("A", MON, "", "10:20")), 600));
    }

    @Test
    void nextChangePerCountdownUnit() {
        // Days: Tuesday 23:00 turns into hours once less than 24 h remain, at Monday 23:01.
        ScheduleSnapshot days = snapshot(exam("E", "", TUE, "23:00", 30, "23:30"));
        assertEquals(781, next(days, 600, only(days, TUE)));

        ScheduleSnapshot today = snapshot(cls("A", MON, "20:00", "21:00"));
        Event e = only(today, MON);
        assertEquals(31, next(today, 600, e));   // 10 h, until less than 9.5 h remain
        assertEquals(21, next(today, 1120, e));  // 80 min, until the clock starts at 59
        assertEquals(1, next(today, 1110, e));   // exactly on a boundary
        assertEquals(40, next(today, 1160, e));  // clock, until the start
        assertEquals(15, next(today, 1245, e));  // running clock, until the end

        // A countdown without an event adds nothing; the soonest of several wins.
        assertEquals(600, next(today, 600, (Event) null));
        assertEquals(31, next(today, 600, null, e));
    }

    // ---- availability and refresh ----

    @Test
    void missingExamFeedIsNotAnEmptyOne() {
        TdtuM3eModels.TimetableBundle timetable = snapshot().timetable;
        ScheduleSnapshot noExams = new ScheduleSnapshot(true, timetable, null);
        ScheduleSnapshot emptyExams = new ScheduleSnapshot(true, null, Collections.emptyList());
        ScheduleSnapshot nothing = new ScheduleSnapshot(true, null, null);
        ScheduleSnapshot signedOut = new ScheduleSnapshot(false, timetable, Collections.emptyList());

        assertFalse(TdtuWidgetLogic.hasData(noExams, "exams"));
        assertTrue(TdtuWidgetLogic.hasData(noExams, "classes"));
        assertTrue(TdtuWidgetLogic.hasData(noExams, "both"));
        assertTrue(TdtuWidgetLogic.hasData(emptyExams, "exams"));
        assertFalse(TdtuWidgetLogic.hasData(emptyExams, "classes"));
        assertTrue(TdtuWidgetLogic.hasData(emptyExams, "both"));
        for (String content : TdtuWidgetOptions.CONTENTS) {
            assertFalse(TdtuWidgetLogic.hasData(nothing, content), content);
            assertFalse(TdtuWidgetLogic.hasData(signedOut, content), content);
        }
    }

    @Test
    void manualOnlyAlwaysLeavesARefreshOnPopulatedWidgets() {
        assertEquals(TdtuWidgetLogic.Refresh.ROW,
                TdtuWidgetLogic.refreshPlacement(true, true, false, true));
        assertEquals(TdtuWidgetLogic.Refresh.END,
                TdtuWidgetLogic.refreshPlacement(true, true, false, false));
        assertEquals(TdtuWidgetLogic.Refresh.NONE,
                TdtuWidgetLogic.refreshPlacement(true, true, true, true));
        assertEquals(TdtuWidgetLogic.Refresh.NONE,
                TdtuWidgetLogic.refreshPlacement(false, true, false, true));
        // Sign-in and no-data states have their own tap.
        assertEquals(TdtuWidgetLogic.Refresh.NONE,
                TdtuWidgetLogic.refreshPlacement(true, false, false, true));
    }

    @Test
    void manualMonthKeepsItsHeaderWhereTheDayNumbersStillFit() {
        assertFalse(TdtuWidgetLogic.monthHasHeader(false, 200, 6, false));
        assertTrue(TdtuWidgetLogic.monthHasHeader(true, 200, 6, false));
        assertFalse(TdtuWidgetLogic.monthHasHeader(true, 199, 6, false));
        assertTrue(TdtuWidgetLogic.monthHasHeader(false, 100, 6, true));
    }

    @Test
    void weekTilesSpreadOutOnlyWhereTheirTextStillFits() {
        assertEquals(4, TdtuWidgetLogic.weekTileGapDp(365, 1f));
        assertEquals(4, TdtuWidgetLogic.weekTileGapDp(264, 1f));
        assertEquals(2, TdtuWidgetLogic.weekTileGapDp(263, 1f));
        assertEquals(2, TdtuWidgetLogic.weekTileGapDp(250, 1f));
        // Minimum width beside the Manual only refresh column.
        assertEquals(2, TdtuWidgetLogic.weekTileGapDp(180 - 42, 1f));
        assertEquals(2, TdtuWidgetLogic.weekTileGapDp(264, 1.3f));
        assertEquals(4, TdtuWidgetLogic.weekTileGapDp(365, 1.3f));
        assertEquals(2, TdtuWidgetLogic.weekTileGapDp(365, 2f));
    }

    // ---- sample ----

    @Test
    void sampleIsPopulatedWhateverTheWeekday() {
        for (int d = 0; d < 7; d++) {
            String today = TdtuM3eModels.addDaysToIsoDate(MON, d);
            ScheduleSnapshot s = TdtuWidgetLogic.sample(today);
            assertTrue(s.signedIn);
            int makeup = 0;
            int absent = 0;
            int exams = 0;
            int[] regular = new int[4];
            for (int i = 0; i < 28; i++) {
                for (Event e : TdtuWidgetLogic.eventsOn(s, TdtuM3eModels.addDaysToIsoDate(today, i), options())) {
                    assertTrue(e.code.startsWith("5010"));
                    assertTrue(e.startMin >= 0 && e.endMin > e.startMin);
                    if (e.exam) {
                        exams++;
                        assertEquals(9, i);
                    } else if ("makeup".equals(e.status)) {
                        makeup++;
                    } else if ("absent".equals(e.status)) {
                        absent++;
                    } else {
                        regular[i / 7]++;
                    }
                }
            }
            assertEquals(1, makeup);
            assertEquals(1, absent);
            assertEquals(1, exams);
            assertEquals("[4, 4, 4, 4]", Arrays.toString(regular));
            assertFalse(TdtuWidgetLogic.eventsOn(s, today, options()).isEmpty());
        }
    }
}
