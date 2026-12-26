/*
 * The widget set, per-widget options and row/countdown rules follow Calendula by Jean-Luc Makiola
 * (https://codeberg.org/jlmakiola/calendula, GPL-3.0-or-later), reimplemented in Java for TDTU.
 */
package me.toidicakhia.extension.tdtu.widget;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import me.toidicakhia.extension.tdtu.TdtuTodayScheduleEngine;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes.SegPos;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eApiClient.ScheduleSnapshot;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels;

/**
 * What the widgets show, free of Android types. Dates are {@code YYYY-MM-DD}; times are Vietnam
 * minutes of the day. The caller always passes today and now.
 */
public final class TdtuWidgetLogic {

    private static final int DAY_MIN = 24 * 60;
    private static final int MAX_ROWS = 100;
    static final int COUNTDOWN_DAYS = 180;

    private TdtuWidgetLogic() {
    }

    // ---- events ----

    public static final class Event {
        public final boolean exam;
        public final String code;
        public final String title;
        public final String room;
        public final String dateIso;
        public final String startTime;
        public final String endTime;
        /** {@code regular}, {@code makeup} or {@code absent}; exams are always {@code regular}. */
        public final String status;
        /** -1 = unknown. */
        public final int startMin;
        /** -1 = unknown; at most 1440. */
        public final int endMin;

        private Event(boolean exam, String code, String title, String room, String dateIso,
                      String startTime, String endTime, String status, int startMin, int endMin) {
            this.exam = exam;
            this.code = code;
            this.title = title.isEmpty() ? code : title;
            this.room = room;
            this.dateIso = dateIso;
            this.startTime = startTime;
            this.endTime = endTime;
            this.status = status;
            this.startMin = startMin;
            this.endMin = endMin;
        }

        private boolean absent() {
            return "absent".equalsIgnoreCase(status);
        }
    }

    private static final Comparator<Event> BY_START = new Comparator<Event>() {
        @Override
        public int compare(Event a, Event b) {
            if ((a.startMin < 0) != (b.startMin < 0)) {
                return a.startMin < 0 ? 1 : -1;
            }
            return Integer.compare(a.startMin, b.startMin);
        }
    };

    /** Classes and exams of one day, by start time; unknown start times come last. */
    public static List<Event> eventsOn(ScheduleSnapshot snapshot, String iso, TdtuWidgetOptions options) {
        List<Event> events = new ArrayList<>();
        if (!"exams".equals(options.content)) {
            for (TdtuM3eModels.ScheduleClassItem c
                    : TdtuM3eModels.expandClassesForDate(snapshot.timetable, iso)) {
                Event event = new Event(false, c.courseCode, c.courseName, c.room, iso,
                        c.startTime, c.endTime, c.status,
                        TdtuM3eModels.parseMinutesOfDay(c.startTime),
                        TdtuM3eModels.parseMinutesOfDay(c.endTime));
                if (!options.hideAbsent || !event.absent()) {
                    events.add(event);
                }
            }
        }
        if (!"classes".equals(options.content)) {
            for (TdtuM3eModels.ExamItem x : snapshot.exams) {
                if (x.dateIso.equals(iso)) {
                    events.add(examEvent(x));
                }
            }
        }
        Collections.sort(events, BY_START);
        return events;
    }

    private static Event examEvent(TdtuM3eModels.ExamItem x) {
        int start = TdtuM3eModels.parseMinutesOfDay(x.startTime);
        int end = TdtuM3eModels.parseMinutesOfDay(x.endTime);
        String endTime = x.endTime;
        // An end before the start has wrapped past midnight.
        if (start >= 0 && end <= start) {
            end = Math.min(DAY_MIN, start + (x.durationMin > 0 ? x.durationMin : 60));
            if (endTime.isEmpty()) {
                endTime = String.format(Locale.US, "%02d:%02d", end / 60 % 24, end % 60);
            }
        }
        return new Event(true, x.courseCode, x.courseName, x.room, x.dateIso,
                x.startTime, endTime, "regular", start, end);
    }

    public static boolean ended(Event event, String todayIso, int nowMin) {
        int day = event.dateIso.compareTo(todayIso);
        return day < 0 || (day == 0 && event.endMin >= 0 && event.endMin <= nowMin);
    }

    // ---- availability and refresh ----

    /** Whether what {@code content} asks for was available; a valid empty feed counts. */
    public static boolean hasData(ScheduleSnapshot snapshot, String content) {
        boolean classes = snapshot.timetable != null;
        boolean exams = snapshot.examsAvailable;
        return snapshot.signedIn && ("classes".equals(content) ? classes
                : "exams".equals(content) ? exams : classes || exams);
    }

    /**
     * The message for a widget with nothing to show, or null to draw it.
     *
     * @param noEvent a list or countdown found no event
     * @param blank   it would also have nothing to draw
     */
    public static String emptyKey(ScheduleSnapshot snapshot, String content, boolean noEvent, boolean blank) {
        if (noEvent && !hasAllRequestedData(snapshot, content)) {
            return "widget_no_data";
        }
        return blank ? "widget_empty" : null;
    }

    static boolean hasAllRequestedData(ScheduleSnapshot snapshot, String content) {
        return ("exams".equals(content) || snapshot.timetable != null)
                && ("classes".equals(content) || snapshot.examsAvailable);
    }

    /** Where Manual only adds a refresh: a header row below the content, or a column beside it. */
    public enum Refresh {NONE, ROW, END}

    public static Refresh refreshPlacement(
            boolean manual, boolean populated, boolean headerHasIt, boolean rowFits) {
        if (!manual || !populated || headerHasIt) {
            return Refresh.NONE;
        }
        return rowFits ? Refresh.ROW : Refresh.END;
    }

    /** A Month header stays away from the current month, being the only way back. */
    public static boolean monthHasHeader(boolean manual, int heightDp, int weeks, boolean away) {
        // 80dp of padding, weekday names and header; Manual only trades 2dp a row for its refresh.
        return away || (heightDp - 80) / weeks >= (manual ? 20 : 22);
    }

    public static int weekTileGapDp(int contentWidthDp, float fontScale) {
        int slotDp = (contentWidthDp - 12) / 7; // The frame insets content by 6dp on each side.
        // ponytail: Reserve 32dp at 10sp for “Thg 12”; measure text if labels get longer.
        return slotDp - 4 >= 32 * fontScale ? 4 : 2; // Calendula uses a 4dp gap.
    }

    // ---- list rows ----

    public static final class Row {
        public enum Type {LABEL, EVENT, EMPTY, PLACEHOLDER}

        public final Type type;
        public final String dateIso;
        /** Only for {@link Type#EVENT}. */
        public final Event event;
        /** First row of its day, not counting the label. */
        public final boolean firstOfDay;
        /** Place among the consecutive events of the same day. */
        public SegPos pos = SegPos.SINGLE;
        public final boolean dimmed;
        /** A look-ahead event in the Today widget. */
        public final boolean quiet;
        /** This row's date when a new month starts here, else null. */
        public final String monthLabelIso;

        private Row(Type type, String dateIso, Event event, boolean firstOfDay,
                    boolean dimmed, boolean quiet, String monthLabelIso) {
            this.type = type;
            this.dateIso = dateIso;
            this.event = event;
            this.firstOfDay = firstOfDay;
            this.dimmed = dimmed;
            this.quiet = quiet;
            this.monthLabelIso = monthLabelIso;
        }
    }

    public static List<Row> agendaRows(
            ScheduleSnapshot snapshot, String todayIso, int nowMin, TdtuWidgetOptions options
    ) {
        return agendaRows(snapshot, todayIso, nowMin, options,
                !"classic".equals(options.style) && "side".equals(options.dayLabels));
    }

    static List<Row> agendaRows(
            ScheduleSnapshot snapshot, String todayIso, int nowMin, TdtuWidgetOptions options,
            boolean sideDates
    ) {
        int days = rangeDays(options.range, todayIso);
        int shownMonth = monthIndex(todayIso);
        List<Row> rows = new ArrayList<>();
        for (int d = 0; d < days && rows.size() < MAX_ROWS; d++) {
            String iso = TdtuM3eModels.addDaysToIsoDate(todayIso, d);
            List<Event> events = visibleEvents(snapshot, iso, todayIso, nowMin, options);
            if (events.isEmpty() && !(d == 0 ? options.showToday : options.emptyDays)) {
                continue;
            }
            int month = monthIndex(iso);
            String monthLabel = options.showMonth && month != shownMonth ? iso : null;
            shownMonth = month;
            if (!sideDates) {
                rows.add(new Row(Row.Type.LABEL, iso, null, false, false, false, monthLabel));
                monthLabel = null;
            }
            if (events.isEmpty()) {
                rows.add(new Row(d == 0 ? Row.Type.PLACEHOLDER : Row.Type.EMPTY,
                        iso, null, true, false, false, monthLabel));
            } else {
                addEvents(rows, events, todayIso, nowMin, options, false, monthLabel);
            }
        }
        if (rows.size() > MAX_ROWS) {
            rows.subList(MAX_ROWS, rows.size()).clear();
        }
        int last = rows.size() - 1;
        if (last >= 0 && rows.get(last).type == Row.Type.LABEL) {
            rows.remove(last);
        }
        assignPositions(rows);
        return rows;
    }

    /** Today's events; once none is left, a "nothing left today" LABEL and a peek at tomorrow. */
    public static List<Row> todayRows(
            ScheduleSnapshot snapshot, String todayIso, int nowMin, TdtuWidgetOptions options
    ) {
        List<Event> today = visibleEvents(snapshot, todayIso, todayIso, nowMin, options);
        List<Row> rows = new ArrayList<>();
        addEvents(rows, today, todayIso, nowMin, options, false, null);
        boolean left = false;
        for (Event event : today) {
            left |= !ended(event, todayIso, nowMin);
        }
        if (!left) {
            rows.add(new Row(Row.Type.LABEL, todayIso, null, false, false, false, null));
            List<Event> tomorrow =
                    eventsOn(snapshot, TdtuM3eModels.addDaysToIsoDate(todayIso, 1), options);
            addEvents(rows, tomorrow.subList(0, Math.min(2, tomorrow.size())),
                    todayIso, nowMin, options, true, null);
        }
        assignPositions(rows);
        return rows;
    }

    private static List<Event> visibleEvents(
            ScheduleSnapshot snapshot, String iso, String todayIso, int nowMin, TdtuWidgetOptions options
    ) {
        List<Event> events = eventsOn(snapshot, iso, options);
        if (!"hide".equals(options.past)) {
            return events;
        }
        List<Event> visible = new ArrayList<>(events.size());
        for (Event event : events) {
            if (!ended(event, todayIso, nowMin)) {
                visible.add(event);
            }
        }
        return visible;
    }

    private static void addEvents(
            List<Row> rows, List<Event> events, String todayIso, int nowMin,
            TdtuWidgetOptions options, boolean quiet, String monthLabel
    ) {
        boolean dimPast = "dim".equals(options.past);
        for (int i = 0; i < events.size(); i++) {
            Event event = events.get(i);
            rows.add(new Row(Row.Type.EVENT, event.dateIso, event, i == 0,
                    dimPast && ended(event, todayIso, nowMin), quiet, i == 0 ? monthLabel : null));
        }
    }

    /** Runs last so that a group cut by the row cap still closes. */
    private static void assignPositions(List<Row> rows) {
        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            if (row.type != Row.Type.EVENT) {
                continue;
            }
            boolean joinsPrevious = !row.firstOfDay;
            boolean joinsNext = i + 1 < rows.size()
                    && rows.get(i + 1).type == Row.Type.EVENT && !rows.get(i + 1).firstOfDay;
            row.pos = joinsPrevious
                    ? (joinsNext ? SegPos.MIDDLE : SegPos.BOTTOM)
                    : (joinsNext ? SegPos.TOP : SegPos.SINGLE);
        }
    }

    private static int rangeDays(String range, String todayIso) {
        switch (range) {
            case "day":
                return 1;
            case "week":
                return 7;
            case "two_weeks":
                return 14;
            case "this_week":
                return 9 - TdtuTodayScheduleEngine.isoDateToTdtuThu(todayIso);
            case "this_month":
                return TdtuM3eModels.diffDaysIso(todayIso, monthStart(monthIndex(todayIso) + 1));
            default:
                return 30;
        }
    }

    // ---- month grid ----

    /** {@code year*12+month0} of a date. */
    public static int monthIndex(String iso) {
        return Integer.parseInt(iso.substring(0, 4)) * 12 + Integer.parseInt(iso.substring(5, 7)) - 1;
    }

    private static String monthStart(int index) {
        return String.format(Locale.US, "%04d-%02d-01", index / 12, index % 12 + 1);
    }

    /** Monday-first dates of the 4 to 6 weeks that {@code index} ({@link #monthIndex}) touches. */
    public static List<String> monthDays(int index) {
        String first = monthStart(index);
        int lead = TdtuTodayScheduleEngine.isoDateToTdtuThu(first) - 2;
        int weeks = (lead + TdtuM3eModels.diffDaysIso(first, monthStart(index + 1)) + 6) / 7;
        List<String> days = new ArrayList<>(weeks * 7);
        for (int i = 0; i < weeks * 7; i++) {
            days.add(TdtuM3eModels.addDaysToIsoDate(first, i - lead));
        }
        return days;
    }

    // ---- countdown ----

    public enum Unit {DAYS, HOURS, CLOCK}

    public static final class Countdown {
        /** The event has started, so the target is its end. */
        public final boolean running;
        public final Unit unit;
        /** Days, hours, or for {@link Unit#CLOCK} the minutes left. */
        public final int amount;
        public final String targetIso;
        /** Up to 1440 (midnight at the end of {@link #targetIso}). */
        public final int targetMin;

        private Countdown(boolean running, Unit unit, int amount, String targetIso, int targetMin) {
            this.running = running;
            this.unit = unit;
            this.amount = amount;
            this.targetIso = targetIso;
            this.targetMin = targetMin;
        }
    }

    /** The event whose start, or end if it is running, comes soonest; null if there is none. */
    public static Event countdownEvent(
            ScheduleSnapshot snapshot, String todayIso, int nowMin, TdtuWidgetOptions options
    ) {
        for (int d = 0; d <= COUNTDOWN_DAYS; d++) {
            Event best = null;
            int bestBoundary = Integer.MAX_VALUE;
            for (Event event : eventsOn(snapshot, TdtuM3eModels.addDaysToIsoDate(todayIso, d), options)) {
                if (event.absent() || event.startMin < 0
                        || (!options.target.isEmpty() && !options.target.equals(event.code))) {
                    continue;
                }
                int boundary = d == 0 && event.startMin <= nowMin ? event.endMin : event.startMin;
                // On today, a boundary behind us means ended, or started with an unknown end.
                if ((d > 0 || boundary > nowMin) && boundary < bestBoundary) {
                    best = event;
                    bestBoundary = boundary;
                }
            }
            if (best != null) {
                return best; // No event outlasts its day, so later days cannot be sooner.
            }
        }
        return null;
    }

    /** For an event picked by {@link #countdownEvent} at the same moment. */
    public static Countdown countdown(Event event, String todayIso, int nowMin) {
        int days = TdtuM3eModels.diffDaysIso(todayIso, event.dateIso);
        boolean running = days == 0 && event.startMin <= nowMin;
        int target = running ? event.endMin : event.startMin;
        int left = days * DAY_MIN + target - nowMin;
        Unit unit;
        int amount;
        if (left >= DAY_MIN) {
            unit = Unit.DAYS;
            amount = days;
        } else if (left >= 60) {
            unit = Unit.HOURS;
            amount = Math.min(23, (left + 30) / 60);
        } else {
            unit = Unit.CLOCK;
            amount = left;
        }
        return new Countdown(running, unit, amount, event.dateIso, target);
    }

    /**
     * Minutes until any widget may look different, at least 1.
     *
     * @param countdownEvents the {@link #countdownEvent} of each placed countdown; nulls are skipped
     */
    public static int nextChange(
            ScheduleSnapshot snapshot, String todayIso, int nowMin, Collection<Event> countdownEvents
    ) {
        // Widgets filter differently, so watch every event of the day.
        TdtuWidgetOptions everything = new TdtuWidgetOptions();
        everything.hideAbsent = false;
        int next = DAY_MIN - nowMin;
        for (Event event : eventsOn(snapshot, todayIso, everything)) {
            if (event.startMin < 0) {
                continue;
            }
            if (event.startMin > nowMin) {
                next = Math.min(next, event.startMin - nowMin);
            }
            if (event.endMin > nowMin) {
                next = Math.min(next, event.endMin - nowMin);
            }
        }
        for (Event event : countdownEvents) {
            if (event == null) {
                continue;
            }
            Countdown c = countdown(event, todayIso, nowMin);
            int change = TdtuM3eModels.diffDaysIso(todayIso, c.targetIso) * DAY_MIN + c.targetMin - nowMin;
            // These labels still hold at the threshold itself and change one minute later.
            if (c.unit == Unit.DAYS) {
                change -= DAY_MIN - 1;
            } else if (c.unit == Unit.HOURS) {
                change -= Math.max(60, c.amount * 60 - 30) - 1;
            }
            next = Math.min(next, change);
        }
        return Math.max(1, next);
    }

    // ---- sample ----

    /** Fictional data for previews. Laid out relative to today, so today is never empty. */
    public static ScheduleSnapshot sample(String todayIso) {
        int weekCount = 18;
        int currentWeek = 5; // Leaves room for the past days of the current month.
        String monday = TdtuM3eModels.addDaysToIsoDate(todayIso,
                2 - TdtuTodayScheduleEngine.isoDateToTdtuThu(todayIso));
        List<TdtuM3eModels.WeekData> weeks = new ArrayList<>(weekCount);
        StringBuilder mask = new StringBuilder(weekCount);
        for (int w = 0; w < weekCount; w++) {
            String start = TdtuM3eModels.addDaysToIsoDate(monday, (w - currentWeek) * 7);
            weeks.add(new TdtuM3eModels.WeekData(w + 1, start,
                    TdtuM3eModels.addDaysToIsoDate(start, 6),
                    TdtuM3eModels.isoToDmy(start), String.valueOf(w + 1), "", ""));
            mask.append((w + 1) % 10);
        }
        String weekly = mask.toString();
        List<TdtuM3eModels.ScheduleClassItem> classes = Arrays.asList(
                sampleClass("501001", "Creative Coding", "A0101", 2, 3, todayIso, 0, "regular", weekly),
                sampleClass("501002", "Data Storytelling", "B0202", 7, 3, todayIso, 0, "regular", weekly),
                sampleClass("501003", "Urban Ecology", "C0303", 4, 3, todayIso, 1, "regular", weekly),
                sampleClass("501004", "Game Design", "D0404", 10, 3, todayIso, 3, "regular", weekly),
                sampleClass("501003", "Urban Ecology", "C0305", 7, 2, todayIso, 2, "makeup", ""),
                sampleClass("501002", "Data Storytelling", "B0202", 1, 3, todayIso, 4, "absent", ""));
        String examDay = TdtuM3eModels.addDaysToIsoDate(todayIso, 9);
        TdtuM3eModels.ExamItem exam = new TdtuM3eModels.ExamItem(
                "1", "501001", "Creative Coding", "01", "", examDay, TdtuM3eModels.isoToDmy(examDay),
                TdtuTodayScheduleEngine.isoDateToTdtuThu(examDay), "09:30", 90, "11:00",
                "E0505", "", "", 9);
        TdtuM3eModels.TermData term = new TdtuM3eModels.TermData("sample", "", "", true);
        return new ScheduleSnapshot(true,
                new TdtuM3eModels.TimetableBundle(
                        Collections.singletonList(term), weeks, classes, term, currentWeek),
                Collections.singletonList(exam));
    }

    /** {@code weekly} is the week mask; empty means only on that one date. */
    private static TdtuM3eModels.ScheduleClassItem sampleClass(
            String code, String title, String room, int startPeriod, int periodCount,
            String todayIso, int daysAhead, String status, String weekly
    ) {
        String iso = TdtuM3eModels.addDaysToIsoDate(todayIso, daysAhead);
        String[] times = TdtuTodayScheduleEngine.periodRangeToTimes(startPeriod, periodCount);
        return new TdtuM3eModels.ScheduleClassItem(
                code, title, "01", "", room, startPeriod, periodCount, times[0], times[1],
                iso, TdtuTodayScheduleEngine.isoDateToTdtuThu(iso), status, "", weekly);
    }
}
