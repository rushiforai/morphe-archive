package me.toidicakhia.extension.tdtu.m3e.data;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import me.toidicakhia.extension.tdtu.TdtuTodayScheduleEngine;

/**
 * Pure-Java TDTU Shift 1-5 timetable model, room parser, conflict &amp; exam-clash detectors,
 * 5-shift grid layout solver, diacritic-insensitive search matchers, and WCAG-verified 10-color subject palette.
 *
 * <p>Zero Android UI dependencies so JVM JUnit 5 tests run without Robolectric.
 */
@SuppressWarnings("unused")
public final class TdtuScheduleAnalytics {

    public static final int SHIFT_COUNT = 5;
    public static final int MAX_SUBJECT_COLOR_OVERRIDES = 100;

    private static final int MIN_PERIOD = 1;
    private static final int MAX_PERIOD = 16;

    private static final int[] SHIFT_START_PERIODS = {-1, 1, 4, 7, 10, 13};
    private static final int[] SHIFT_END_PERIODS = {-1, 3, 6, 9, 12, 16};

    private static final String EN_DASH = "\u2013";
    private static final String MIDDLE_DOT = " \u00B7 ";

    private static final Pattern ROOM_PREFIX_PATTERN =
            Pattern.compile("^(?:phong|p\\.|room)\\s+", Pattern.CASE_INSENSITIVE);
    private static final Pattern ROOM_CODE_PATTERN =
            Pattern.compile("^([A-Za-z])[\\s._-]?(\\d{3,4})(?:$|[^0-9].*)");
    private static final Pattern TIME_HM_PATTERN =
            Pattern.compile("(\\d{1,2})\\s*[:hHgG]\\s*(\\d{2})");
    private static final Pattern COLOR_KEY_PATTERN =
            Pattern.compile("^[A-Za-z0-9._-]+$");
    private static final Pattern SECOND_FINAL_PATTERN =
            Pattern.compile("\\b(?:lan\\s*2|lan2|ck\\s*2|ck2|second[-\\s]?final|2nd\\s*final|2nd|retake|thi\\s*lai)\\b");
    private static final Pattern MIDTERM_PATTERN =
            Pattern.compile("\\b(?:giua\\s*k[yi]|mid[-\\s]?term|gk)\\b");
    private static final Pattern NUMERIC_CODE_PATTERN = Pattern.compile("^\\d+$");

    private static final List<SubjectColorSpec> SUBJECT_COLORS = Collections.unmodifiableList(Arrays.asList(
            new SubjectColorSpec("cobalt", "Xanh d\u01B0\u01A1ng", "Cobalt",
                    0xFF1A2D4F, 0xFFD6E4FF, 0xFFDCE7FF, 0xFF0B2E6B, 0xFF4C8DFF),
            new SubjectColorSpec("teal", "Xanh ng\u1ECDc", "Teal",
                    0xFF12363B, 0xFFC5F4F8, 0xFFD3F2F5, 0xFF08424A, 0xFF14B8C4),
            new SubjectColorSpec("emerald", "L\u1EE5c b\u1EA3o", "Emerald",
                    0xFF143828, 0xFFC8F5DC, 0xFFD5F3E2, 0xFF0A472A, 0xFF2EB872),
            new SubjectColorSpec("amber", "H\u1ED5 ph\u00E1ch", "Amber",
                    0xFF3E2D0F, 0xFFFFE5A8, 0xFFFFECC2, 0xFF573B00, 0xFFF2B632),
            new SubjectColorSpec("coral", "San h\u00F4", "Coral",
                    0xFF47201B, 0xFFFFDAD4, 0xFFFFE0DB, 0xFF6B1E14, 0xFFFF6D5A),
            new SubjectColorSpec("violet", "T\u00EDm", "Violet",
                    0xFF2D204D, 0xFFE5DBFF, 0xFFE9E0FF, 0xFF3A1E7A, 0xFF9B7BFF),
            new SubjectColorSpec("rose", "H\u1ED3ng", "Rose",
                    0xFF471C31, 0xFFFFD8E8, 0xFFFFDCEB, 0xFF6B143D, 0xFFF06292),
            new SubjectColorSpec("sky", "Xanh tr\u1EDDi", "Sky",
                    0xFF13324A, 0xFFCDE9FF, 0xFFD6EEFF, 0xFF093E66, 0xFF38BDF8),
            new SubjectColorSpec("lime", "Xanh chanh", "Lime",
                    0xFF2B3813, 0xFFE4F7B7, 0xFFE9F6C4, 0xFF334707, 0xFF9CCC3B),
            new SubjectColorSpec("slate", "X\u00E1m xanh", "Slate",
                    0xFF2A2F38, 0xFFE0E5EE, 0xFFE5EAF2, 0xFF232B38, 0xFF8B98AD)
    ));

    private static final Map<String, SubjectColorSpec> SUBJECT_COLOR_BY_ID;

    static {
        Map<String, SubjectColorSpec> byId = new LinkedHashMap<>();
        for (SubjectColorSpec spec : SUBJECT_COLORS) {
            byId.put(spec.id, spec);
        }
        SUBJECT_COLOR_BY_ID = Collections.unmodifiableMap(byId);
    }

    private TdtuScheduleAnalytics() {
    }

    // -------------------------------------------------------------------------
    // Shift 1-5 Mapping
    // -------------------------------------------------------------------------

    /**
     * Maps a TDTU period ({@code 1..16}) to its shift ({@code 1..5}), or {@code -1} if out of range.
     */
    public static int shiftForPeriod(int period) {
        if (period >= 1 && period <= 3) {
            return 1;
        }
        if (period >= 4 && period <= 6) {
            return 2;
        }
        if (period >= 7 && period <= 9) {
            return 3;
        }
        if (period >= 10 && period <= 12) {
            return 4;
        }
        if (period >= 13 && period <= 16) {
            return 5;
        }
        return -1;
    }

    public static int shiftStartPeriod(int shift) {
        return (shift >= 1 && shift <= SHIFT_COUNT) ? SHIFT_START_PERIODS[shift] : -1;
    }

    public static int shiftEndPeriod(int shift) {
        return (shift >= 1 && shift <= SHIFT_COUNT) ? SHIFT_END_PERIODS[shift] : -1;
    }

    public static String shiftStartTime(int shift) {
        String[] times = shiftTimes(shift);
        return times != null ? times[0] : "";
    }

    public static String shiftEndTime(int shift) {
        String[] times = shiftTimes(shift);
        return times != null ? times[1] : "";
    }

    private static String[] shiftTimes(int shift) {
        int start = shiftStartPeriod(shift);
        int end = shiftEndPeriod(shift);
        if (start < 0 || end < start) {
            return null;
        }
        return TdtuTodayScheduleEngine.periodRangeToTimes(start, end - start + 1);
    }

    /**
     * Returns {@code [startShift, endShift]} for a class item, or {@code null} when invalid.
     */
    public static int[] shiftRangeForClass(TdtuM3eModels.ScheduleClassItem item) {
        if (item == null) {
            return null;
        }
        int startShift = shiftForPeriod(item.startPeriod);
        int endShift = shiftForPeriod(item.endPeriod());
        if (startShift < 1 || endShift < 1 || endShift < startShift) {
            return null;
        }
        return new int[]{startShift, endShift};
    }

    public static String formatShiftLabel(int startShift, int endShift, boolean vi) {
        if (startShift < 1 || startShift > SHIFT_COUNT) {
            return "";
        }
        int end = (endShift >= startShift && endShift <= SHIFT_COUNT) ? endShift : startShift;
        String prefix = vi ? "Ca " : "Shift ";
        if (end == startShift) {
            return prefix + startShift;
        }
        return prefix + startShift + EN_DASH + end;
    }

    public static String formatShiftCompact(int startShift, int endShift, boolean vi) {
        if (startShift < 1 || startShift > SHIFT_COUNT) {
            return "";
        }
        int end = (endShift >= startShift && endShift <= SHIFT_COUNT) ? endShift : startShift;
        String prefix = vi ? "C" : "S";
        if (end == startShift) {
            return prefix + startShift;
        }
        return prefix + startShift + EN_DASH + end;
    }

    public static String formatShiftAndPeriod(TdtuM3eModels.ScheduleClassItem item, boolean vi) {
        int[] range = shiftRangeForClass(item);
        if (range == null) {
            return "";
        }
        String shiftLabel = formatShiftLabel(range[0], range[1], vi);
        int pStart = item.startPeriod;
        int pEnd = item.endPeriod();
        String periodRange = (pStart == pEnd)
                ? String.valueOf(pStart)
                : pStart + EN_DASH + pEnd;
        String periodPrefix = vi ? "Ti\u1EBFt " : "P";
        return shiftLabel + MIDDLE_DOT + periodPrefix + periodRange;
    }

    // -------------------------------------------------------------------------
    // Room Info Parser
    // -------------------------------------------------------------------------

    public static final class RoomInfo {
        public final String building;
        public final String floor;
        public final String labelVi;
        public final String labelEn;
        public final boolean online;

        public RoomInfo(String building, String floor, String labelVi, String labelEn, boolean online) {
            this.building = safe(building);
            this.floor = safe(floor);
            this.labelVi = safe(labelVi);
            this.labelEn = safe(labelEn);
            this.online = online;
        }

        public String label(boolean vi) {
            return vi ? labelVi : labelEn;
        }
    }

    /**
     * Parses TDTU room codes (e.g. {@code A301}, {@code A001}, {@code E0512}) or online labels
     * into structured building/floor metadata, returning {@code null} for empty/unrecognized input.
     */
    public static RoomInfo parseRoomInfo(String room) {
        if (isBlank(room)) {
            return null;
        }
        String trimmed = room.trim();
        String norm = TdtuTodayScheduleEngine.normalizeVietnamese(trimmed);
        if (norm.contains("online")
                || norm.contains("zoom")
                || norm.contains("teams")
                || norm.contains("meet")
                || norm.contains("e-learning")
                || norm.contains("elearning")
                || norm.contains("truc tuyen")) {
            return new RoomInfo("", "", "Online", "Online", true);
        }

        String candidate = ROOM_PREFIX_PATTERN.matcher(trimmed).replaceFirst("").trim();
        Matcher m = ROOM_CODE_PATTERN.matcher(candidate);
        if (!m.matches()) {
            return null;
        }
        String building = m.group(1).toUpperCase(Locale.ROOT);
        String digits = m.group(2);
        int floorNum;
        if (digits.length() == 3) {
            floorNum = digits.charAt(0) - '0';
        } else {
            try {
                floorNum = Integer.parseInt(digits.substring(0, 2));
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        if (floorNum == 0) {
            return new RoomInfo(
                    building,
                    "G",
                    "T\u00F2a " + building + MIDDLE_DOT + "Tr\u1EC7t",
                    "Bldg " + building + MIDDLE_DOT + "Fl G",
                    false
            );
        }
        String floorStr = String.valueOf(floorNum);
        return new RoomInfo(
                building,
                floorStr,
                "T\u00F2a " + building + MIDDLE_DOT + "T\u1EA7ng " + floorStr,
                "Bldg " + building + MIDDLE_DOT + "Fl " + floorStr,
                false
        );
    }

    // -------------------------------------------------------------------------
    // Conflict & Exam-Clash Detection
    // -------------------------------------------------------------------------

    public static final class ClassOverlap {
        public final TdtuM3eModels.ScheduleClassItem a;
        public final TdtuM3eModels.ScheduleClassItem b;
        public final String dateIso;
        public final int fromPeriod;
        public final int toPeriod;

        public ClassOverlap(
                TdtuM3eModels.ScheduleClassItem a,
                TdtuM3eModels.ScheduleClassItem b,
                String dateIso,
                int fromPeriod,
                int toPeriod
        ) {
            this.a = a;
            this.b = b;
            this.dateIso = safe(dateIso);
            this.fromPeriod = fromPeriod;
            this.toPeriod = toPeriod;
        }
    }

    /**
     * Finds all overlapping non-absent class pairs occurring on the same date.
     */
    public static List<ClassOverlap> findClassOverlaps(List<TdtuM3eModels.ScheduleClassItem> classes) {
        if (classes == null || classes.size() < 2) {
            return Collections.emptyList();
        }
        Map<String, List<TdtuM3eModels.ScheduleClassItem>> byDate = new LinkedHashMap<>();
        for (TdtuM3eModels.ScheduleClassItem cls : classes) {
            if (cls == null || isAbsent(cls) || !isValidPeriodRange(cls)) {
                continue;
            }
            String iso = TdtuTodayScheduleEngine.parseTdtuDate(cls.dateIso);
            if (iso == null) {
                continue;
            }
            List<TdtuM3eModels.ScheduleClassItem> bucket = byDate.get(iso);
            if (bucket == null) {
                bucket = new ArrayList<>();
                byDate.put(iso, bucket);
            }
            bucket.add(cls);
        }

        List<ClassOverlap> overlaps = new ArrayList<>();
        for (Map.Entry<String, List<TdtuM3eModels.ScheduleClassItem>> entry : byDate.entrySet()) {
            String iso = entry.getKey();
            List<TdtuM3eModels.ScheduleClassItem> dayList = entry.getValue();
            if (dayList.size() < 2) {
                continue;
            }
            for (int i = 0; i < dayList.size(); i++) {
                TdtuM3eModels.ScheduleClassItem a = dayList.get(i);
                int aStart = a.startPeriod;
                int aEnd = a.endPeriod();
                for (int j = i + 1; j < dayList.size(); j++) {
                    TdtuM3eModels.ScheduleClassItem b = dayList.get(j);
                    int bStart = b.startPeriod;
                    int bEnd = b.endPeriod();
                    if (aStart <= bEnd && bStart <= aEnd) {
                        int from = Math.max(aStart, bStart);
                        int to = Math.min(aEnd, bEnd);
                        overlaps.add(new ClassOverlap(a, b, iso, from, to));
                    }
                }
            }
        }

        Collections.sort(overlaps, new Comparator<ClassOverlap>() {
            @Override
            public int compare(ClassOverlap o1, ClassOverlap o2) {
                int cmp = o1.dateIso.compareTo(o2.dateIso);
                if (cmp != 0) {
                    return cmp;
                }
                cmp = Integer.compare(o1.fromPeriod, o2.fromPeriod);
                if (cmp != 0) {
                    return cmp;
                }
                return Integer.compare(o1.toPeriod, o2.toPeriod);
            }
        });
        return Collections.unmodifiableList(overlaps);
    }

    public static final class ExamClassClash {
        public final TdtuM3eModels.ExamItem exam;
        public final TdtuM3eModels.ScheduleClassItem cls;
        public final String dateIso;
        public final String fromHm;
        public final String toHm;

        public ExamClassClash(
                TdtuM3eModels.ExamItem exam,
                TdtuM3eModels.ScheduleClassItem cls,
                String dateIso,
                String fromHm,
                String toHm
        ) {
            this.exam = exam;
            this.cls = cls;
            this.dateIso = safe(dateIso);
            this.fromHm = safe(fromHm);
            this.toHm = safe(toHm);
        }
    }

    /**
     * Detects minute-level overlaps between exams and non-absent classes on the same date.
     */
    public static List<ExamClassClash> findExamClassOverlaps(
            List<TdtuM3eModels.ExamItem> exams,
            List<TdtuM3eModels.ScheduleClassItem> classes
    ) {
        if (exams == null || exams.isEmpty() || classes == null || classes.isEmpty()) {
            return Collections.emptyList();
        }
        Map<String, List<TdtuM3eModels.ScheduleClassItem>> classesByDate = new HashMap<>();
        for (TdtuM3eModels.ScheduleClassItem cls : classes) {
            if (cls == null || isAbsent(cls)) {
                continue;
            }
            String iso = TdtuTodayScheduleEngine.parseTdtuDate(cls.dateIso);
            if (iso == null) {
                continue;
            }
            List<TdtuM3eModels.ScheduleClassItem> bucket = classesByDate.get(iso);
            if (bucket == null) {
                bucket = new ArrayList<>();
                classesByDate.put(iso, bucket);
            }
            bucket.add(cls);
        }

        List<ExamClassClash> clashes = new ArrayList<>();
        for (TdtuM3eModels.ExamItem exam : exams) {
            if (exam == null) {
                continue;
            }
            String iso = TdtuTodayScheduleEngine.parseTdtuDate(exam.dateIso);
            if (iso == null) {
                continue;
            }
            List<TdtuM3eModels.ScheduleClassItem> sameDay = classesByDate.get(iso);
            if (sameDay == null || sameDay.isEmpty()) {
                continue;
            }
            int[] exRange = examTimeRangeMinutes(exam);
            if (exRange == null) {
                continue;
            }
            for (TdtuM3eModels.ScheduleClassItem cls : sameDay) {
                int[] clsRange = classTimeRangeMinutes(cls);
                if (clsRange == null) {
                    continue;
                }
                int lo = Math.max(exRange[0], clsRange[0]);
                int hi = Math.min(exRange[1], clsRange[1]);
                if (lo < hi) {
                    clashes.add(new ExamClassClash(exam, cls, iso, formatMinutesHm(lo), formatMinutesHm(hi)));
                }
            }
        }

        Collections.sort(clashes, new Comparator<ExamClassClash>() {
            @Override
            public int compare(ExamClassClash o1, ExamClassClash o2) {
                int cmp = o1.dateIso.compareTo(o2.dateIso);
                if (cmp != 0) {
                    return cmp;
                }
                cmp = o1.fromHm.compareTo(o2.fromHm);
                if (cmp != 0) {
                    return cmp;
                }
                return o1.toHm.compareTo(o2.toHm);
            }
        });
        return Collections.unmodifiableList(clashes);
    }

    public static final class ExamOverlap {
        public final TdtuM3eModels.ExamItem a;
        public final TdtuM3eModels.ExamItem b;
        public final String dateIso;
        public final String fromHm;
        public final String toHm;

        public ExamOverlap(
                TdtuM3eModels.ExamItem a,
                TdtuM3eModels.ExamItem b,
                String dateIso,
                String fromHm,
                String toHm
        ) {
            this.a = a;
            this.b = b;
            this.dateIso = safe(dateIso);
            this.fromHm = safe(fromHm);
            this.toHm = safe(toHm);
        }
    }

    /**
     * Finds all minute-level overlapping exam pairs occurring on the same date.
     * Adjacent exams (e.g. {@code 07:30-09:00} and {@code 09:00-10:30}) do not overlap.
     */
    public static List<ExamOverlap> findExamOverlaps(List<TdtuM3eModels.ExamItem> exams) {
        if (exams == null || exams.size() < 2) {
            return Collections.emptyList();
        }
        Map<String, List<TdtuM3eModels.ExamItem>> byDate = new LinkedHashMap<>();
        for (TdtuM3eModels.ExamItem exam : exams) {
            if (exam == null) {
                continue;
            }
            String iso = TdtuTodayScheduleEngine.parseTdtuDate(exam.dateIso);
            if (iso == null) {
                continue;
            }
            List<TdtuM3eModels.ExamItem> bucket = byDate.get(iso);
            if (bucket == null) {
                bucket = new ArrayList<>();
                byDate.put(iso, bucket);
            }
            bucket.add(exam);
        }

        List<ExamOverlap> overlaps = new ArrayList<>();
        for (Map.Entry<String, List<TdtuM3eModels.ExamItem>> entry : byDate.entrySet()) {
            String iso = entry.getKey();
            List<TdtuM3eModels.ExamItem> dayList = entry.getValue();
            if (dayList.size() < 2) {
                continue;
            }
            for (int i = 0; i < dayList.size(); i++) {
                TdtuM3eModels.ExamItem a = dayList.get(i);
                int[] aRange = examTimeRangeMinutes(a);
                if (aRange == null) {
                    continue;
                }
                for (int j = i + 1; j < dayList.size(); j++) {
                    TdtuM3eModels.ExamItem b = dayList.get(j);
                    int[] bRange = examTimeRangeMinutes(b);
                    if (bRange == null) {
                        continue;
                    }
                    int lo = Math.max(aRange[0], bRange[0]);
                    int hi = Math.min(aRange[1], bRange[1]);
                    if (lo < hi) {
                        overlaps.add(new ExamOverlap(a, b, iso, formatMinutesHm(lo), formatMinutesHm(hi)));
                    }
                }
            }
        }

        Collections.sort(overlaps, new Comparator<ExamOverlap>() {
            @Override
            public int compare(ExamOverlap o1, ExamOverlap o2) {
                int cmp = o1.dateIso.compareTo(o2.dateIso);
                if (cmp != 0) {
                    return cmp;
                }
                cmp = o1.fromHm.compareTo(o2.fromHm);
                if (cmp != 0) {
                    return cmp;
                }
                return o1.toHm.compareTo(o2.toHm);
            }
        });
        return Collections.unmodifiableList(overlaps);
    }

    // -------------------------------------------------------------------------
    // Exam Time-Grid Layout Solver & Default Exam Week Anchor
    // -------------------------------------------------------------------------

    public static final class ExamGridBlock {
        public final TdtuM3eModels.ExamItem exam;
        public final int dayIndex;
        public final int startMin;
        public final int endMin;
        public final int subCol;
        public final int subCols;
        public final String dateIso;

        public ExamGridBlock(
                TdtuM3eModels.ExamItem exam,
                int dayIndex,
                int startMin,
                int endMin,
                int subCol,
                int subCols,
                String dateIso
        ) {
            this.exam = exam;
            this.dayIndex = dayIndex;
            this.startMin = startMin;
            this.endMin = endMin;
            this.subCol = subCol;
            this.subCols = subCols;
            this.dateIso = safe(dateIso);
        }
    }

    public static final class ExamTimeGridLayout {
        public final List<String> dayIsos;
        public final int startHour;
        public final int endHour;
        public final List<ExamGridBlock> blocks;
        public final List<TdtuM3eModels.ExamItem> datelessExams;

        public ExamTimeGridLayout(
                List<String> dayIsos,
                int startHour,
                int endHour,
                List<ExamGridBlock> blocks,
                List<TdtuM3eModels.ExamItem> datelessExams
        ) {
            this.dayIsos = dayIsos != null
                    ? Collections.unmodifiableList(new ArrayList<>(dayIsos))
                    : Collections.emptyList();
            this.startHour = startHour;
            this.endHour = endHour;
            this.blocks = blocks != null
                    ? Collections.unmodifiableList(new ArrayList<>(blocks))
                    : Collections.emptyList();
            this.datelessExams = datelessExams != null
                    ? Collections.unmodifiableList(new ArrayList<>(datelessExams))
                    : Collections.emptyList();
        }
    }

    private static final class RawExamGridEntry {
        final TdtuM3eModels.ExamItem exam;
        final int startMin;
        final int endMin;

        RawExamGridEntry(TdtuM3eModels.ExamItem exam, int startMin, int endMin) {
            this.exam = exam;
            this.startMin = startMin;
            this.endMin = endMin;
        }
    }

    /**
     * Places a week's exams onto a minute-accurate clock-time grid (Mon-Sun from
     * {@code weekMondayIso}) with greedy overlap lane splitting ({@code subCol}/{@code subCols}),
     * dynamic {@code [startHour, endHour]} clamped to {@code [6, 22]} with minimum span 4 hours
     * (default {@code 7..18} when empty), and separates dateless exams into {@code datelessExams}.
     */
    public static ExamTimeGridLayout computeExamTimeGridLayout(
            List<TdtuM3eModels.ExamItem> exams,
            String weekMondayIso
    ) {
        String mondayIso = TdtuTodayScheduleEngine.parseTdtuDate(weekMondayIso);
        List<String> dayIsos = new ArrayList<>(7);
        Map<String, Integer> dayIndexByIso = new HashMap<>();
        for (int i = 0; i < 7; i++) {
            String iso = mondayIso != null ? TdtuM3eModels.addDaysToIsoDate(mondayIso, i) : null;
            String normalized = iso != null ? iso : "";
            dayIsos.add(normalized);
            if (!normalized.isEmpty()) {
                dayIndexByIso.put(normalized, i);
            }
        }

        List<TdtuM3eModels.ExamItem> dateless = new ArrayList<>();
        if (exams == null || exams.isEmpty()) {
            return new ExamTimeGridLayout(dayIsos, 7, 18, Collections.<ExamGridBlock>emptyList(), dateless);
        }

        Map<Integer, List<RawExamGridEntry>> byDay = new LinkedHashMap<>();
        int minStartMin = Integer.MAX_VALUE;
        int maxEndMin = Integer.MIN_VALUE;

        for (TdtuM3eModels.ExamItem exam : exams) {
            if (exam == null) {
                continue;
            }
            String iso = TdtuTodayScheduleEngine.parseTdtuDate(exam.dateIso);
            if (iso == null) {
                dateless.add(exam);
                continue;
            }
            Integer dayIdxObj = dayIndexByIso.get(iso);
            if (dayIdxObj == null) {
                continue;
            }
            int[] range = examTimeRangeMinutes(exam);
            if (range == null) {
                continue;
            }
            int dayIdx = dayIdxObj;
            List<RawExamGridEntry> bucket = byDay.get(dayIdx);
            if (bucket == null) {
                bucket = new ArrayList<>();
                byDay.put(dayIdx, bucket);
            }
            bucket.add(new RawExamGridEntry(exam, range[0], range[1]));
            if (range[0] < minStartMin) {
                minStartMin = range[0];
            }
            if (range[1] > maxEndMin) {
                maxEndMin = range[1];
            }
        }

        List<ExamGridBlock> blocks = new ArrayList<>();
        for (int dayIndex = 0; dayIndex < 7; dayIndex++) {
            List<RawExamGridEntry> dayEntries = byDay.get(dayIndex);
            if (dayEntries == null || dayEntries.isEmpty()) {
                continue;
            }
            String dayIso = dayIsos.get(dayIndex);
            Collections.sort(dayEntries, new Comparator<RawExamGridEntry>() {
                @Override
                public int compare(RawExamGridEntry a, RawExamGridEntry b) {
                    int cmp = Integer.compare(a.startMin, b.startMin);
                    if (cmp != 0) {
                        return cmp;
                    }
                    cmp = Integer.compare(b.endMin, a.endMin);
                    if (cmp != 0) {
                        return cmp;
                    }
                    return a.exam.courseCode.compareTo(b.exam.courseCode);
                }
            });

            List<RawExamGridEntry> cluster = new ArrayList<>();
            int clusterMaxEnd = -1;
            for (RawExamGridEntry entry : dayEntries) {
                if (cluster.isEmpty() || entry.startMin < clusterMaxEnd) {
                    cluster.add(entry);
                    if (entry.endMin > clusterMaxEnd) {
                        clusterMaxEnd = entry.endMin;
                    }
                } else {
                    flushExamGridCluster(blocks, cluster, dayIndex, dayIso);
                    cluster.clear();
                    cluster.add(entry);
                    clusterMaxEnd = entry.endMin;
                }
            }
            if (!cluster.isEmpty()) {
                flushExamGridCluster(blocks, cluster, dayIndex, dayIso);
            }
        }

        int startHour;
        int endHour;
        if (blocks.isEmpty()) {
            startHour = 7;
            endHour = 18;
        } else {
            startHour = Math.max(6, Math.min(22, minStartMin / 60));
            endHour = Math.max(6, Math.min(22, (maxEndMin + 59) / 60));
            if (endHour - startHour < 4) {
                endHour = Math.min(22, startHour + 4);
            }
            if (endHour - startHour < 4) {
                startHour = Math.max(6, endHour - 4);
            }
        }

        return new ExamTimeGridLayout(dayIsos, startHour, endHour, blocks, dateless);
    }

    private static void flushExamGridCluster(
            List<ExamGridBlock> out,
            List<RawExamGridEntry> cluster,
            int dayIndex,
            String dayIso
    ) {
        List<Integer> laneEndMins = new ArrayList<>();
        int[] assignedSubCol = new int[cluster.size()];

        for (int i = 0; i < cluster.size(); i++) {
            RawExamGridEntry entry = cluster.get(i);
            int chosen = -1;
            for (int lane = 0; lane < laneEndMins.size(); lane++) {
                if (laneEndMins.get(lane) <= entry.startMin) {
                    chosen = lane;
                    laneEndMins.set(lane, entry.endMin);
                    break;
                }
            }
            if (chosen < 0) {
                chosen = laneEndMins.size();
                laneEndMins.add(entry.endMin);
            }
            assignedSubCol[i] = chosen;
        }

        int subCols = laneEndMins.size();
        for (int i = 0; i < cluster.size(); i++) {
            RawExamGridEntry entry = cluster.get(i);
            String blockIso = !dayIso.isEmpty() ? dayIso : entry.exam.dateIso;
            out.add(new ExamGridBlock(
                    entry.exam,
                    dayIndex,
                    entry.startMin,
                    entry.endMin,
                    assignedSubCol[i],
                    subCols,
                    blockIso
            ));
        }
    }

    /**
     * Picks the default exam week Monday: today's week Monday if it contains any exam,
     * else nearest upcoming exam's Monday, else latest past exam's Monday, else today's Monday.
     */
    public static String findDefaultExamWeekMonday(
            List<TdtuM3eModels.ExamItem> exams,
            String todayIso
    ) {
        String today = TdtuTodayScheduleEngine.parseTdtuDate(todayIso);
        String todayMonday = today != null ? mondayOfIso(today) : "";
        if (exams == null || exams.isEmpty()) {
            return todayMonday;
        }

        boolean todayWeekHasExam = false;
        String nearestUpcoming = null;
        String latestPast = null;
        String earliestAny = null;

        for (TdtuM3eModels.ExamItem exam : exams) {
            if (exam == null) {
                continue;
            }
            String iso = TdtuTodayScheduleEngine.parseTdtuDate(exam.dateIso);
            if (iso == null) {
                continue;
            }
            if (earliestAny == null || iso.compareTo(earliestAny) < 0) {
                earliestAny = iso;
            }
            if (today == null) {
                continue;
            }
            if (!todayMonday.isEmpty() && todayMonday.equals(mondayOfIso(iso))) {
                todayWeekHasExam = true;
            }
            if (iso.compareTo(today) >= 0) {
                if (nearestUpcoming == null || iso.compareTo(nearestUpcoming) < 0) {
                    nearestUpcoming = iso;
                }
            } else {
                if (latestPast == null || iso.compareTo(latestPast) > 0) {
                    latestPast = iso;
                }
            }
        }

        if (today == null) {
            return earliestAny != null ? mondayOfIso(earliestAny) : "";
        }
        if (todayWeekHasExam) {
            return todayMonday;
        }
        if (nearestUpcoming != null) {
            return mondayOfIso(nearestUpcoming);
        }
        if (latestPast != null) {
            return mondayOfIso(latestPast);
        }
        return todayMonday;
    }

    private static String mondayOfIso(String normalizedIso) {
        int thu = TdtuTodayScheduleEngine.isoDateToTdtuThu(normalizedIso);
        if (thu < 2 || thu > 8) {
            return "";
        }
        String monday = TdtuM3eModels.addDaysToIsoDate(normalizedIso, -(thu - 2));
        return monday != null ? monday : "";
    }

    // -------------------------------------------------------------------------
    // 5-Shift x 7-Day Grid Layout Solver
    // -------------------------------------------------------------------------

    public static final class ShiftGridBlock {
        public final TdtuM3eModels.ScheduleClassItem cls;
        public final int dayIndex;
        public final int startShift;
        public final int endShift;
        public final int subCol;
        public final int subCols;
        public final String dateIso;

        public ShiftGridBlock(
                TdtuM3eModels.ScheduleClassItem cls,
                int dayIndex,
                int startShift,
                int endShift,
                int subCol,
                int subCols,
                String dateIso
        ) {
            this.cls = cls;
            this.dayIndex = dayIndex;
            this.startShift = startShift;
            this.endShift = endShift;
            this.subCol = subCol;
            this.subCols = subCols;
            this.dateIso = safe(dateIso);
        }
    }

    public static final class ShiftGridLayout {
        public final List<String> dayIsos;
        public final List<ShiftGridBlock> blocks;
        public final boolean hasEveningClasses;

        public ShiftGridLayout(List<String> dayIsos, List<ShiftGridBlock> blocks, boolean hasEveningClasses) {
            this.dayIsos = dayIsos != null
                    ? Collections.unmodifiableList(new ArrayList<>(dayIsos))
                    : Collections.emptyList();
            this.blocks = blocks != null
                    ? Collections.unmodifiableList(new ArrayList<>(blocks))
                    : Collections.emptyList();
            this.hasEveningClasses = hasEveningClasses;
        }
    }

    private static final class RawGridEntry {
        final TdtuM3eModels.ScheduleClassItem cls;
        final int startShift;
        final int endShift;

        RawGridEntry(TdtuM3eModels.ScheduleClassItem cls, int startShift, int endShift) {
            this.cls = cls;
            this.startShift = startShift;
            this.endShift = endShift;
        }
    }

    /**
     * Places a week's classes onto the 5-shift x 7-day grid. Multi-shift classes emit a single
     * spanned block; overlapping classes on the same day ({@code a.startShift <= b.endShift &&
     * b.startShift <= a.endShift}) are clustered and assigned greedy {@code subCol}/{@code subCols} lanes.
     */
    public static ShiftGridLayout computeShiftGridLayout(
            Map<Integer, List<TdtuM3eModels.ScheduleClassItem>> weekMap,
            String weekMondayIso
    ) {
        String mondayIso = TdtuTodayScheduleEngine.parseTdtuDate(weekMondayIso);
        List<String> dayIsos = new ArrayList<>(7);
        for (int i = 0; i < 7; i++) {
            String iso = mondayIso != null ? TdtuM3eModels.addDaysToIsoDate(mondayIso, i) : null;
            dayIsos.add(iso != null ? iso : "");
        }

        if (weekMap == null || weekMap.isEmpty()) {
            return new ShiftGridLayout(dayIsos, Collections.emptyList(), false);
        }

        List<ShiftGridBlock> blocks = new ArrayList<>();
        boolean hasEvening = false;

        for (int dayIndex = 0; dayIndex < 7; dayIndex++) {
            int thu = dayIndex + 2; // 2=Mon .. 8=Sun
            List<TdtuM3eModels.ScheduleClassItem> dayClasses = weekMap.get(thu);
            if (dayClasses == null || dayClasses.isEmpty()) {
                continue;
            }
            String dayIso = dayIsos.get(dayIndex);

            List<RawGridEntry> rawEntries = new ArrayList<>();
            for (TdtuM3eModels.ScheduleClassItem cls : dayClasses) {
                int[] shiftRange = shiftRangeForClass(cls);
                if (shiftRange == null) {
                    continue;
                }
                if (shiftRange[1] >= SHIFT_COUNT) {
                    hasEvening = true;
                }
                rawEntries.add(new RawGridEntry(cls, shiftRange[0], shiftRange[1]));
            }
            if (rawEntries.isEmpty()) {
                continue;
            }

            Collections.sort(rawEntries, new Comparator<RawGridEntry>() {
                @Override
                public int compare(RawGridEntry a, RawGridEntry b) {
                    int cmp = Integer.compare(a.startShift, b.startShift);
                    if (cmp != 0) {
                        return cmp;
                    }
                    cmp = Integer.compare(b.endShift, a.endShift);
                    if (cmp != 0) {
                        return cmp;
                    }
                    cmp = Integer.compare(a.cls.startPeriod, b.cls.startPeriod);
                    if (cmp != 0) {
                        return cmp;
                    }
                    return a.cls.courseCode.compareTo(b.cls.courseCode);
                }
            });

            List<RawGridEntry> cluster = new ArrayList<>();
            int clusterMaxEnd = -1;
            for (RawGridEntry entry : rawEntries) {
                if (cluster.isEmpty() || entry.startShift <= clusterMaxEnd) {
                    cluster.add(entry);
                    if (entry.endShift > clusterMaxEnd) {
                        clusterMaxEnd = entry.endShift;
                    }
                } else {
                    flushGridCluster(blocks, cluster, dayIndex, dayIso);
                    cluster.clear();
                    cluster.add(entry);
                    clusterMaxEnd = entry.endShift;
                }
            }
            if (!cluster.isEmpty()) {
                flushGridCluster(blocks, cluster, dayIndex, dayIso);
            }
        }

        return new ShiftGridLayout(dayIsos, blocks, hasEvening);
    }

    private static void flushGridCluster(
            List<ShiftGridBlock> out,
            List<RawGridEntry> cluster,
            int dayIndex,
            String dayIso
    ) {
        List<Integer> laneEndShifts = new ArrayList<>();
        int[] assignedSubCol = new int[cluster.size()];

        for (int i = 0; i < cluster.size(); i++) {
            RawGridEntry entry = cluster.get(i);
            int chosen = -1;
            for (int lane = 0; lane < laneEndShifts.size(); lane++) {
                if (laneEndShifts.get(lane) < entry.startShift) {
                    chosen = lane;
                    laneEndShifts.set(lane, entry.endShift);
                    break;
                }
            }
            if (chosen < 0) {
                chosen = laneEndShifts.size();
                laneEndShifts.add(entry.endShift);
            }
            assignedSubCol[i] = chosen;
        }

        int subCols = laneEndShifts.size();
        for (int i = 0; i < cluster.size(); i++) {
            RawGridEntry entry = cluster.get(i);
            String blockIso = !dayIso.isEmpty() ? dayIso : entry.cls.dateIso;
            out.add(new ShiftGridBlock(
                    entry.cls,
                    dayIndex,
                    entry.startShift,
                    entry.endShift,
                    assignedSubCol[i],
                    subCols,
                    blockIso
            ));
        }
    }

    // -------------------------------------------------------------------------
    // Search & Exam Classification
    // -------------------------------------------------------------------------

    /**
     * Diacritic-insensitive search matcher for class items.
     */
    public static boolean matchesClassQuery(TdtuM3eModels.ScheduleClassItem item, String query) {
        if (item == null) {
            return false;
        }
        String q = TdtuTodayScheduleEngine.normalizeVietnamese(query);
        if (q.isEmpty()) {
            return true;
        }
        return TdtuTodayScheduleEngine.normalizeVietnamese(item.courseName).contains(q)
                || TdtuTodayScheduleEngine.normalizeVietnamese(item.courseCode).contains(q)
                || TdtuTodayScheduleEngine.normalizeVietnamese(item.room).contains(q)
                || TdtuTodayScheduleEngine.normalizeVietnamese(item.group).contains(q)
                || TdtuTodayScheduleEngine.normalizeVietnamese(item.subGroup).contains(q);
    }

    /**
     * Diacritic-insensitive search matcher for exam items.
     */
    public static boolean matchesExamQuery(TdtuM3eModels.ExamItem item, String query) {
        if (item == null) {
            return false;
        }
        String q = TdtuTodayScheduleEngine.normalizeVietnamese(query);
        if (q.isEmpty()) {
            return true;
        }
        return TdtuTodayScheduleEngine.normalizeVietnamese(item.courseName).contains(q)
                || TdtuTodayScheduleEngine.normalizeVietnamese(item.courseCode).contains(q)
                || TdtuTodayScheduleEngine.normalizeVietnamese(item.room).contains(q)
                || TdtuTodayScheduleEngine.normalizeVietnamese(item.group).contains(q)
                || TdtuTodayScheduleEngine.normalizeVietnamese(item.subGroup).contains(q)
                || TdtuTodayScheduleEngine.normalizeVietnamese(item.examType).contains(q)
                || TdtuTodayScheduleEngine.normalizeVietnamese(item.note).contains(q);
    }

    /**
     * Classifies an exam as {@code "midterm"}, {@code "second-final"}, or {@code "final"}.
     */
    public static String classifyExamKind(TdtuM3eModels.ExamItem item) {
        if (item == null) {
            return "final";
        }
        String text = TdtuTodayScheduleEngine.normalizeVietnamese(item.examType + " " + item.note);
        if (!text.isEmpty()) {
            if (SECOND_FINAL_PATTERN.matcher(text).find()) {
                return "second-final";
            }
            if (MIDTERM_PATTERN.matcher(text).find()) {
                return "midterm";
            }
        }
        return classifyExamKind(item.examType);
    }

    /**
     * Classifies a raw {@code LoaiKyThi} / {@code LoaiKyThiStr} value as
     * {@code "midterm"}, {@code "second-final"}, or {@code "final"}.
     * Numeric code {@code "1"} maps to {@code "final"} (verified against TDTU live API).
     */
    public static String classifyExamKind(String raw) {
        String trimmed = safe(raw);
        if (trimmed.isEmpty()) {
            return "final";
        }
        if ("1".equals(trimmed)) {
            return "final";
        }
        String norm = TdtuTodayScheduleEngine.normalizeVietnamese(trimmed);
        if (!norm.isEmpty()) {
            if (SECOND_FINAL_PATTERN.matcher(norm).find()) {
                return "second-final";
            }
            if (MIDTERM_PATTERN.matcher(norm).find()) {
                return "midterm";
            }
        }
        return "final";
    }

    /**
     * Returns {@code true} when {@code raw} is a purely numeric backend enum code (e.g. {@code "1"}).
     */
    public static boolean isNumericExamType(String raw) {
        String trimmed = safe(raw);
        return !trimmed.isEmpty() && NUMERIC_CODE_PATTERN.matcher(trimmed).matches();
    }

    /**
     * Returns a localized human-readable label for a classified exam kind or raw exam type.
     * Raw numeric codes (such as {@code "1"}) are translated via {@link #classifyExamKind}.
     */
    public static String examKindLabel(String kind) {
        if ("midterm".equals(kind)) {
            return TdtuM3eStrings.get("exams_filter_midterm");
        }
        if ("final".equals(kind)) {
            return TdtuM3eStrings.get("exams_filter_final");
        }
        if ("second-final".equals(kind)) {
            return TdtuM3eStrings.get("exams_filter_second_final");
        }
        return "";
    }

    /**
     * Formats an exam's {@code examType} for UI display and TalkBack so raw numeric codes
     * like {@code "1"} are never spoken or rendered literally.
     */
    public static String formatExamTypeDisplay(TdtuM3eModels.ExamItem item) {
        if (item == null || isBlank(item.examType)) {
            return "";
        }
        String trimmed = item.examType.trim();
        if (isNumericExamType(trimmed)) {
            return examKindLabel(classifyExamKind(item));
        }
        return trimmed;
    }

    // -------------------------------------------------------------------------
    // Subject Color Palette & KV Serialization
    // -------------------------------------------------------------------------

    public static final class SubjectColorSpec {
        public final String id;
        public final String labelVi;
        public final String labelEn;
        public final int darkBg;
        public final int darkFg;
        public final int lightBg;
        public final int lightFg;
        public final int dotArgb;

        public SubjectColorSpec(
                String id,
                String labelVi,
                String labelEn,
                int darkBg,
                int darkFg,
                int lightBg,
                int lightFg,
                int dotArgb
        ) {
            this.id = safe(id);
            this.labelVi = safe(labelVi);
            this.labelEn = safe(labelEn);
            this.darkBg = darkBg;
            this.darkFg = darkFg;
            this.lightBg = lightBg;
            this.lightFg = lightFg;
            this.dotArgb = dotArgb;
        }

        public int bg(boolean dark) {
            return dark ? darkBg : lightBg;
        }

        public int fg(boolean dark) {
            return dark ? darkFg : lightFg;
        }

        public String label(boolean vi) {
            return vi ? labelVi : labelEn;
        }
    }

    public static List<SubjectColorSpec> getSubjectColors() {
        return SUBJECT_COLORS;
    }

    /**
     * Resolves a subject's color spec from explicit overrides first, falling back to a
     * deterministic hash over {@code courseCode} (or normalized {@code courseName}).
     */
    public static SubjectColorSpec resolveSubjectColor(
            String courseCode,
            String courseName,
            Map<String, String> overrides
    ) {
        String code = safe(courseCode);
        if (overrides != null && !overrides.isEmpty() && !code.isEmpty()) {
            String overrideId = overrides.get(code);
            if (overrideId == null) {
                overrideId = overrides.get(code.toUpperCase(Locale.ROOT));
            }
            if (overrideId != null) {
                SubjectColorSpec spec = SUBJECT_COLOR_BY_ID.get(overrideId.trim().toLowerCase(Locale.ROOT));
                if (spec != null) {
                    return spec;
                }
            }
        }

        String seed = !code.isEmpty()
                ? code.toUpperCase(Locale.ROOT)
                : TdtuTodayScheduleEngine.normalizeVietnamese(courseName);
        if (seed.isEmpty()) {
            return SUBJECT_COLORS.get(0);
        }
        int hash = 0x811C9DC5;
        for (int i = 0; i < seed.length(); i++) {
            hash ^= seed.charAt(i);
            hash *= 0x01000193;
        }
        int idx = (int) ((hash & 0xFFFFFFFFL) % SUBJECT_COLORS.size());
        return SUBJECT_COLORS.get(idx);
    }

    /**
     * Parses a compact {@code code=colorId;...} string into a sanitized map capped at
     * {@link #MAX_SUBJECT_COLOR_OVERRIDES} entries.
     */
    public static Map<String, String> parseSubjectColorMap(String raw) {
        Map<String, String> result = new LinkedHashMap<>();
        if (isBlank(raw)) {
            return result;
        }
        String[] entries = raw.split(";");
        for (String entry : entries) {
            if (result.size() >= MAX_SUBJECT_COLOR_OVERRIDES) {
                break;
            }
            int eq = entry.indexOf('=');
            if (eq <= 0 || eq >= entry.length() - 1) {
                continue;
            }
            String key = entry.substring(0, eq).trim();
            String colorId = entry.substring(eq + 1).trim().toLowerCase(Locale.ROOT);
            if (!isValidColorKey(key) || !SUBJECT_COLOR_BY_ID.containsKey(colorId)) {
                continue;
            }
            result.put(key, colorId);
        }
        return result;
    }

    /**
     * Serializes a subject color override map to compact {@code code=colorId;...} format,
     * keeping only sanitized keys and valid palette IDs, capped at {@link #MAX_SUBJECT_COLOR_OVERRIDES}.
     */
    public static String serializeSubjectColorMap(Map<String, String> map) {
        if (map == null || map.isEmpty()) {
            return "";
        }
        Map<String, String> sanitized = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : map.entrySet()) {
            if (sanitized.size() >= MAX_SUBJECT_COLOR_OVERRIDES) {
                break;
            }
            if (entry.getKey() == null || entry.getValue() == null) {
                continue;
            }
            String key = entry.getKey().trim();
            String colorId = entry.getValue().trim().toLowerCase(Locale.ROOT);
            if (!isValidColorKey(key) || !SUBJECT_COLOR_BY_ID.containsKey(colorId)) {
                continue;
            }
            sanitized.put(key, colorId);
        }
        if (sanitized.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (Map.Entry<String, String> entry : sanitized.entrySet()) {
            if (!first) {
                sb.append(';');
            }
            sb.append(entry.getKey()).append('=').append(entry.getValue());
            first = false;
        }
        return sb.toString();
    }

    // -------------------------------------------------------------------------
    // Internal Helpers
    // -------------------------------------------------------------------------

    private static boolean isValidColorKey(String key) {
        return !key.isEmpty() && key.length() <= 64 && COLOR_KEY_PATTERN.matcher(key).matches();
    }

    private static boolean isAbsent(TdtuM3eModels.ScheduleClassItem cls) {
        return "absent".equalsIgnoreCase(cls.status);
    }

    private static boolean isValidPeriodRange(TdtuM3eModels.ScheduleClassItem cls) {
        int end = cls.endPeriod();
        return cls.startPeriod >= MIN_PERIOD && cls.startPeriod <= MAX_PERIOD
                && end >= cls.startPeriod && end <= MAX_PERIOD;
    }

    private static int[] classTimeRangeMinutes(TdtuM3eModels.ScheduleClassItem cls) {
        int start = parseMinutesOfDay(cls.startTime);
        int end = parseMinutesOfDay(cls.endTime);
        if (start >= 0 && end > start) {
            return new int[]{start, end};
        }
        String[] fallback = TdtuTodayScheduleEngine.periodRangeToTimes(
                cls.startPeriod, Math.max(1, cls.periodCount));
        if (fallback == null) {
            return null;
        }
        start = parseMinutesOfDay(fallback[0]);
        end = parseMinutesOfDay(fallback[1]);
        return (start >= 0 && end > start) ? new int[]{start, end} : null;
    }

    private static int[] examTimeRangeMinutes(TdtuM3eModels.ExamItem exam) {
        int start = parseMinutesOfDay(exam.startTime);
        if (start < 0) {
            return null;
        }
        int end = parseMinutesOfDay(exam.endTime);
        if (end <= start && exam.durationMin > 0) {
            end = start + exam.durationMin;
        }
        return end > start ? new int[]{start, end} : null;
    }

    private static int parseMinutesOfDay(String raw) {
        if (isBlank(raw)) {
            return -1;
        }
        Matcher m = TIME_HM_PATTERN.matcher(raw.trim());
        if (!m.find()) {
            return -1;
        }
        try {
            int hour = Integer.parseInt(m.group(1));
            int minute = Integer.parseInt(m.group(2));
            if (hour < 0 || hour > 23 || minute < 0 || minute > 59) {
                return -1;
            }
            return hour * 60 + minute;
        } catch (NumberFormatException ignored) {
            return -1;
        }
    }

    private static String formatMinutesHm(int totalMinutes) {
        int clamped = Math.max(0, totalMinutes);
        return String.format(Locale.US, "%02d:%02d", clamped / 60, clamped % 60);
    }

    private static String safe(String s) {
        return s != null ? s.trim() : "";
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
