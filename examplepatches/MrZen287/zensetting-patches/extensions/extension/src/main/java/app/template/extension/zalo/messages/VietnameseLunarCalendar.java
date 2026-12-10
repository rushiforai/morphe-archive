package app.template.extension.zalo.messages;

/**
 * Offline Vietnamese Lunar Calendar (Âm lịch Việt Nam, UTC+7) conversion using
 * the standard astronomical algorithm (Ho Ngoc Duc / Jean Meeus).
 */
public final class VietnameseLunarCalendar {
    public static final double VIETNAM_TIME_ZONE = 7.0;

    private static final String[] CAN = {
        "Giáp", "Ất", "Bính", "Đinh", "Mậu", "Kỷ", "Canh", "Tân", "Nhâm", "Quý"
    };
    private static final String[] CHI = {
        "Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi"
    };

    private VietnameseLunarCalendar() { }

    public static final class LunarDate {
        public final int day;
        public final int month;
        public final int year;
        public final boolean leap;

        public LunarDate(int day, int month, int year, boolean leap) {
            this.day = day;
            this.month = month;
            this.year = year;
            this.leap = leap;
        }

        /** Returns the traditional Can-Chi year name (e.g., "Bính Ngọ"). */
        public String canChiYear() {
            int canIndex = Math.floorMod(year + 6, 10);
            int chiIndex = Math.floorMod(year + 8, 12);
            return CAN[canIndex] + " " + CHI[chiIndex];
        }

        /** Returns Vietnamese lunar month display name ("Giêng", "2".."11", "Chạp"). */
        public String monthName() {
            if (month == 1) return "Giêng";
            if (month == 12) return "Chạp";
            return String.valueOf(month);
        }

        /** Compact cell label for monthly calendar grids ("1/11" on mùng 1, else day number). */
        public String shortCellLabel() {
            if (day == 1) {
                return "1/" + month + (leap ? "N" : "");
            }
            return String.valueOf(day);
        }

        /** Elegant full Vietnamese label shown under the engraved clock. */
        public String fullLabel() {
            String dayText = day <= 10 ? "Mùng " + day : String.valueOf(day);
            String leapText = leap ? " (nhuận)" : "";
            return "Âm lịch · " + dayText + " tháng " + monthName() + leapText + " · " + canChiYear();
        }
    }

    /** Converts a Gregorian date (1..31, 1..12, year) to Vietnamese Lunar date (UTC+7). */
    public static LunarDate fromSolar(int dd, int mm, int yy) {
        return fromSolar(dd, mm, yy, VIETNAM_TIME_ZONE);
    }

    public static LunarDate fromSolar(int dd, int mm, int yy, double timeZone) {
        int dayNumber = jdFromDate(dd, mm, yy);
        int k = (int) Math.floor((dayNumber - 2415021.076998695) / 29.530588853);
        int monthStart = getNewMoonDay(k + 1, timeZone);
        if (monthStart > dayNumber) {
            monthStart = getNewMoonDay(k, timeZone);
        }
        int a11 = getLunarMonth11(yy, timeZone);
        int b11 = a11;
        int lunarYear;
        if (a11 >= monthStart) {
            lunarYear = yy;
            a11 = getLunarMonth11(yy - 1, timeZone);
        } else {
            lunarYear = yy + 1;
            b11 = getLunarMonth11(yy + 1, timeZone);
        }
        int lunarDay = dayNumber - monthStart + 1;
        int diff = (int) Math.floor((monthStart - a11) / 29.0);
        boolean lunarLeap = false;
        int lunarMonth = diff + 11;
        if (b11 - a11 > 365) {
            int leapMonthDiff = getLeapMonthOffset(a11, timeZone);
            if (diff >= leapMonthDiff) {
                lunarMonth = diff + 10;
                if (diff == leapMonthDiff) {
                    lunarLeap = true;
                }
            }
        }
        if (lunarMonth > 12) {
            lunarMonth -= 12;
        }
        if (lunarMonth >= 11 && diff < 4) {
            lunarYear -= 1;
        }
        return new LunarDate(lunarDay, lunarMonth, lunarYear, lunarLeap);
    }

    /** Formats a lunar month range header for a solar month (e.g., "Âm lịch · Tháng 10 – 11 · Bính Ngọ"). */
    public static String monthRangeHeader(int solarYear, int solarMonth, int daysInMonth) {
        LunarDate first = fromSolar(1, solarMonth, solarYear);
        LunarDate last = fromSolar(daysInMonth, solarMonth, solarYear);
        if (first.month == last.month && first.leap == last.leap) {
            return "Âm lịch · Tháng " + first.monthName() + (first.leap ? " nhuận" : "")
                + " · " + first.canChiYear();
        }
        if (first.year == last.year) {
            return "Âm lịch · Tháng " + first.monthName() + " – " + last.monthName()
                + " · " + last.canChiYear();
        }
        return "Âm lịch · Tháng " + first.monthName() + " " + first.canChiYear()
            + " – " + last.monthName() + " " + last.canChiYear();
    }

    private static int jdFromDate(int dd, int mm, int yy) {
        int a = (14 - mm) / 12;
        int y = yy + 4800 - a;
        int m = mm + 12 * a - 3;
        int jd = dd + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045;
        if (jd < 2299161) {
            jd = dd + (153 * m + 2) / 5 + 365 * y + y / 4 - 32083;
        }
        return jd;
    }

    private static int getNewMoonDay(int k, double timeZone) {
        double t = k / 1236.85;
        double t2 = t * t;
        double t3 = t2 * t;
        double dr = Math.PI / 180.0;
        double jd1 = 2415020.75933 + 29.53058868 * k + 0.0001178 * t2 - 0.000000155 * t3;
        jd1 += 0.00033 * Math.sin((166.56 + 132.87 * t - 0.009173 * t2) * dr);
        double m = 359.2242 + 29.10535608 * k - 0.0000333 * t2 - 0.00000347 * t3;
        double mpr = 306.0253 + 385.81691806 * k + 0.0107306 * t2 + 0.00001236 * t3;
        double f = 21.2964 + 390.67050646 * k - 0.0016528 * t2 - 0.00000239 * t3;
        double c1 = (0.1734 - 0.000393 * t) * Math.sin(m * dr) + 0.0021 * Math.sin(2 * dr * m);
        c1 = c1 - 0.4068 * Math.sin(mpr * dr) + 0.0161 * Math.sin(dr * 2 * mpr);
        c1 = c1 - 0.0004 * Math.sin(dr * 3 * mpr);
        c1 = c1 + 0.0104 * Math.sin(dr * 2 * f) - 0.0051 * Math.sin(dr * (m + mpr));
        c1 = c1 - 0.0074 * Math.sin(dr * (m - mpr)) + 0.0004 * Math.sin(dr * (2 * f + m));
        c1 = c1 - 0.0004 * Math.sin(dr * (2 * f - m)) - 0.0006 * Math.sin(dr * (2 * f + mpr));
        c1 = c1 + 0.0010 * Math.sin(dr * (2 * f - mpr)) + 0.0005 * Math.sin(dr * (2 * mpr + m));
        double deltat;
        if (t < -11) {
            deltat = 0.001 + 0.000839 * t + 0.0002261 * t2 - 0.00000845 * t3 - 0.000000081 * t * t3;
        } else {
            deltat = -0.000278 + 0.000265 * t + 0.000262 * t2;
        }
        double jdNew = jd1 + c1 - deltat;
        return (int) Math.floor(jdNew + 0.5 + timeZone / 24.0);
    }

    private static int getSunLongitude(int jdn, double timeZone) {
        double t = (jdn - 2451545.5 - timeZone / 24.0) / 36525.0;
        double t2 = t * t;
        double dr = Math.PI / 180.0;
        double m = 357.52910 + 35999.05030 * t - 0.0001559 * t2 - 0.00000048 * t * t2;
        double l0 = 280.46645 + 36000.76983 * t + 0.0003032 * t2;
        double dl = (1.914600 - 0.004817 * t - 0.000014 * t2) * Math.sin(dr * m);
        dl += (0.019993 - 0.000101 * t) * Math.sin(dr * 2 * m) + 0.000290 * Math.sin(dr * 3 * m);
        double l = (l0 + dl) * dr;
        l -= Math.PI * 2 * Math.floor(l / (Math.PI * 2));
        return (int) Math.floor(l / Math.PI * 6);
    }

    private static int getLunarMonth11(int yy, double timeZone) {
        int off = jdFromDate(31, 12, yy) - 2415021;
        int k = (int) Math.floor(off / 29.530588853);
        int nm = getNewMoonDay(k, timeZone);
        int sunLong = getSunLongitude(nm, timeZone);
        if (sunLong >= 9) {
            nm = getNewMoonDay(k - 1, timeZone);
        }
        return nm;
    }

    private static int getLeapMonthOffset(int a11, double timeZone) {
        int k = (int) Math.floor((a11 - 2415021.076998695) / 29.530588853 + 0.5);
        int last;
        int i = 1;
        int arc = getSunLongitude(getNewMoonDay(k + i, timeZone), timeZone);
        do {
            last = arc;
            i++;
            arc = getSunLongitude(getNewMoonDay(k + i, timeZone), timeZone);
        } while (arc != last && i < 14);
        return i - 1;
    }
}
