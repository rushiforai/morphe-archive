package me.toidicakhia.extension.tdtu;

import java.text.Normalizer;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pure-Java TDTU timetable date, period, Vietnamese normalization, and status classification engine.
 * Mirrors the authoritative logic in {@code web/src/lib/scheduleEngine.ts} and {@code web/src/types/tdtu.ts}.
 */
@SuppressWarnings("unused")
public final class TdtuTodayScheduleEngine {

    private static final TimeZone VIETNAM_TZ = TimeZone.getTimeZone("Asia/Ho_Chi_Minh");
    private static final TimeZone UTC_TZ = TimeZone.getTimeZone("UTC");

    private static final Pattern ISO_DATE_PATTERN =
            Pattern.compile("^(\\d{4})[-/](\\d{1,2})[-/](\\d{1,2})(?:[T\\s].*)?$");
    private static final Pattern DMY_DATE_PATTERN =
            Pattern.compile("^(\\d{1,2})[/-](\\d{1,2})[/-](\\d{4})(?:[T\\s].*)?$");
    private static final Pattern COMBINING_MARKS = Pattern.compile("\\p{M}+");
    private static final Pattern WORD_BU_PATTERN = Pattern.compile("\\bbu\\b");

    // Authoritative 16-period TDTU bell schedule from web/src/types/tdtu.ts (DEFAULT_TDTU_PERIODS).
    private static final String[] PERIOD_STARTS = {
            "06:50", "07:40", "08:30", "09:30",
            "10:20", "11:10", "12:45", "13:35",
            "14:25", "15:25", "16:15", "17:05",
            "18:00", "18:50", "19:50", "20:40",
    };

    private static final String[] PERIOD_ENDS = {
            "07:40", "08:30", "09:20", "10:20",
            "11:10", "12:00", "13:35", "14:25",
            "15:15", "16:15", "17:05", "17:55",
            "18:50", "19:40", "20:40", "21:30",
    };

    private TdtuTodayScheduleEngine() {
    }

    private static int daysInMonth(int year, int month) {
        switch (month) {
            case 1:
            case 3:
            case 5:
            case 7:
            case 8:
            case 10:
            case 12:
                return 31;
            case 4:
            case 6:
            case 9:
            case 11:
                return 30;
            case 2:
                return ((year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)) ? 29 : 28;
            default:
                return 0;
        }
    }

    private static String formatIsoDate(int year, int month, int day) {
        if (year < 1900 || year > 2100 || month < 1 || month > 12) {
            return null;
        }
        int maxDay = daysInMonth(year, month);
        if (day < 1 || day > maxDay) {
            return null;
        }
        return String.format(Locale.US, "%04d-%02d-%02d", year, month, day);
    }

    /**
     * Parses TDTU date strings (ISO {@code 2025-09-08T00:00:00}, {@code yyyy-MM-dd},
     * {@code dd/MM/yyyy}) into normalized {@code YYYY-MM-DD}, rejecting {@code 0001-01-01}
     * sentinels and invalid calendar dates.
     */
    public static String parseTdtuDate(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return null;
        }

        Matcher iso = ISO_DATE_PATTERN.matcher(trimmed);
        if (iso.matches()) {
            try {
                int year = Integer.parseInt(iso.group(1));
                int month = Integer.parseInt(iso.group(2));
                int day = Integer.parseInt(iso.group(3));
                return formatIsoDate(year, month, day);
            } catch (NumberFormatException ignored) {
                return null;
            }
        }

        Matcher dmy = DMY_DATE_PATTERN.matcher(trimmed);
        if (dmy.matches()) {
            try {
                int day = Integer.parseInt(dmy.group(1));
                int month = Integer.parseInt(dmy.group(2));
                int year = Integer.parseInt(dmy.group(3));
                return formatIsoDate(year, month, day);
            } catch (NumberFormatException ignored) {
                return null;
            }
        }

        return null;
    }

    /**
     * Converts a normalized {@code YYYY-MM-DD} date to TDTU {@code Thu}
     * ({@code 2} = Monday .. {@code 7} = Saturday, {@code 8} = Sunday), or {@code -1} if invalid.
     */
    public static int isoDateToTdtuThu(String isoDate) {
        String normalized = parseTdtuDate(isoDate);
        if (normalized == null) {
            return -1;
        }
        int year = Integer.parseInt(normalized.substring(0, 4));
        int month = Integer.parseInt(normalized.substring(5, 7));
        int day = Integer.parseInt(normalized.substring(8, 10));
        Calendar cal = Calendar.getInstance(UTC_TZ, Locale.US);
        cal.clear();
        cal.set(year, month - 1, day);
        int dow = cal.get(Calendar.DAY_OF_WEEK);
        // Calendar.SUNDAY == 1 -> TDTU 8; MONDAY(2)..SATURDAY(7) -> 2..7
        return dow == Calendar.SUNDAY ? 8 : dow;
    }

    /**
     * Returns today's date in {@code YYYY-MM-DD} using Vietnam local time ({@code Asia/Ho_Chi_Minh}).
     */
    public static String todayIsoDateVietnam() {
        Calendar cal = Calendar.getInstance(VIETNAM_TZ, Locale.US);
        return String.format(
                Locale.US,
                "%04d-%02d-%02d",
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH)
        );
    }

    /**
     * Maps {@code (startPeriod, periodCount)} to {@code [startTime, endTime]} using TDTU's
     * 16-period bell schedule, or returns {@code null} when out of range.
     */
    public static String[] periodRangeToTimes(int startPeriod, int periodCount) {
        if (startPeriod < 1 || periodCount < 1
                || startPeriod > PERIOD_STARTS.length
                || periodCount > PERIOD_ENDS.length) {
            return null;
        }
        int endPeriod = startPeriod + periodCount - 1;
        if (endPeriod > PERIOD_ENDS.length) {
            return null;
        }
        return new String[]{
                PERIOD_STARTS[startPeriod - 1],
                PERIOD_ENDS[endPeriod - 1],
        };
    }

    public static String normalizeVietnamese(CharSequence raw) {
        if (raw == null) {
            return "";
        }
        String nfd = Normalizer.normalize(raw.toString(), Normalizer.Form.NFD);
        String stripped = COMBINING_MARKS.matcher(nfd).replaceAll("");
        return stripped
                .replace('\u0111', 'd')
                .replace('\u0110', 'd')
                .toLowerCase(Locale.ROOT)
                .trim();
    }

    private static boolean isAbsentFlag(String baoVang) {
        if (baoVang == null) {
            return false;
        }
        String norm = normalizeVietnamese(baoVang);
        if (norm.isEmpty() || "false".equals(norm) || "0".equals(norm)
                || "no".equals(norm) || "khong".equals(norm)) {
            return false;
        }
        return "true".equals(norm)
                || "1".equals(norm)
                || "yes".equals(norm)
                || "y".equals(norm)
                || "co".equals(norm)
                || norm.contains("vang")
                || norm.contains("absent")
                || norm.contains("nghi");
    }

    /**
     * Classifies a timetable entry as {@code "absent"}, {@code "makeup"}, or {@code "regular"}.
     */
    public static String classifyStatus(
            String baoVang,
            String scheduldeType,
            String trangThai,
            String ghiChu,
            String tenMon
    ) {
        return classifyStatus(baoVang, scheduldeType, trangThai, ghiChu, null, tenMon);
    }

    public static String classifyStatus(
            String baoVang,
            String scheduldeType,
            String trangThai,
            String ghiChu,
            String ghiChuMon,
            String tenMon
    ) {
        if (isAbsentFlag(baoVang)) {
            return "absent";
        }

        String schedType = normalizeVietnamese(scheduldeType);
        if (!schedType.isEmpty() && (schedType.contains("baovang")
                || schedType.contains("bao vang")
                || schedType.contains("vang")
                || schedType.contains("absent")
                || schedType.contains("nghi"))) {
            return "absent";
        }

        if (!schedType.isEmpty() && ("bu".equals(schedType)
                || schedType.contains("daybu")
                || schedType.contains("day bu")
                || schedType.contains("hocbu")
                || schedType.contains("hoc bu")
                || schedType.contains("makeup")
                || schedType.contains("make-up")
                || schedType.contains("make up")
                || WORD_BU_PATTERN.matcher(schedType).find())) {
            return "makeup";
        }

        String[] secondary = {
                normalizeVietnamese(trangThai),
                normalizeVietnamese(ghiChu),
                normalizeVietnamese(ghiChuMon),
                normalizeVietnamese(tenMon),
        };

        for (String text : secondary) {
            if (!text.isEmpty() && (text.contains("bao vang")
                    || text.contains("baovang")
                    || text.contains("gv vang")
                    || text.contains("absent"))) {
                return "absent";
            }
        }

        for (String text : secondary) {
            if (!text.isEmpty() && (text.contains("day bu")
                    || text.contains("daybu")
                    || text.contains("hoc bu")
                    || text.contains("hocbu")
                    || text.contains("makeup")
                    || text.contains("make-up"))) {
                return "makeup";
            }
        }

        return "regular";
    }
}
