package app.schweizerle.extension.beeper;

import java.util.Calendar;

/** The colour of the sky and the place of sun and moon at a minute of the day. */
public final class Sky {
    static final int DAY_MINUTES = 24 * 60;
    static final int UNKNOWN = -1;
    private static final int SUNRISE = 6 * 60, SUNSET = 18 * 60, DUSK = 50;

    /** Hour, colour in the dark theme, colour in the light theme. */
    private static final int[][] HOURS = {
            {0, 0xFF6474F2, 0xFF4B58C8},
            {4, 0xFF7C74F5, 0xFF6058CC},
            {6, 0xFFF08FB4, 0xFFC9567F},
            {8, 0xFFFFC078, 0xFFC97A1E},
            // Between gold and blue lies grey. The morning takes the way through cream and mint.
            {9, 0xFFFFE3A6, 0xFFBE8E1C},
            {10, 0xFFB6ECD9, 0xFF2F9C8A},
            {12, 0xFF6FCBFF, 0xFF1F86C4},
            {15, 0xFF86D6F0, 0xFF2D8DB8},
            {16, 0xFFC3E9D2, 0xFF3F9A86},
            {17, 0xFFFFDC96, 0xFFC08A1C},
            {18, 0xFFFFB45E, 0xFFC56A12},
            {20, 0xFFFF7F78, 0xFFC4483F},
            {22, 0xFF9D7BF6, 0xFF7550CB},
            {24, 0xFF6474F2, 0xFF4B58C8},
    };

    private Sky() {
    }

    public static int color(float minutes, boolean dark) {
        float hour = wrap(minutes) / 60f;
        int next = 1;
        while (next < HOURS.length - 1 && HOURS[next][0] <= hour) next++;
        int[] from = HOURS[next - 1], to = HOURS[next];
        int column = dark ? 1 : 2;
        return mix(from[column], to[column], (hour - from[0]) / (to[0] - from[0]));
    }

    /** Free of Android classes, so the clock can be checked on the build machine. */
    private static int mix(int from, int to, float amount) {
        int color = 0xFF;
        for (int shift = 16; shift >= 0; shift -= 8) {
            int a = (from >> shift) & 0xFF, b = (to >> shift) & 0xFF;
            color = (color << 8) | Math.round(a + (b - a) * amount);
        }
        return color;
    }

    /** The sun is gold at noon and orange near the horizon. The moon keeps its cool light. */
    static int glow(float minutes, boolean dark) {
        if (!isSun(minutes)) return dark ? 0xFFB9C4FF : 0xFF6A70C8;
        float height = (float) Math.sin(Math.PI * path(minutes));
        return dark ? mix(0xFFFF9A5C, 0xFFFFD873, height) : mix(0xFFEF6C2E, 0xFFF0A81C, height);
    }

    static boolean isSun(float minutes) {
        float m = wrap(minutes);
        return m >= SUNRISE && m < SUNSET;
    }

    /** 0 while the sun is well up, 1 while it is well down. */
    static float night(float minutes) {
        float m = wrap(minutes);
        float up = Math.min(m - SUNRISE, SUNSET - m);
        return Math.max(0f, Math.min(1f, .5f - up / (2f * DUSK)));
    }

    /** 0 where sun or moon rises, 1 where it sets. */
    static float path(float minutes) {
        float m = wrap(minutes);
        float since = isSun(m) ? m - SUNRISE : m >= SUNSET ? m - SUNSET : m + DAY_MINUTES - SUNSET;
        return since / (DAY_MINUTES / 2f);
    }

    static float wrap(float minutes) {
        float m = minutes % DAY_MINUTES;
        return m < 0 ? m + DAY_MINUTES : m;
    }

    /** The shorter way around the clock from one minute to another. */
    static float distance(float from, float to) {
        float d = wrap(to - from);
        return d > DAY_MINUTES / 2f ? d - DAY_MINUTES : d;
    }

    static int minutes(long epochMillis) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(epochMillis);
        return calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE);
    }

    /** Reads "14:32", "14.32" or "2:32 PM". Anything else is unknown. */
    static int parse(String time) {
        if (time == null) return UNKNOWN;
        int hour = -1, minute = -1, value = -1;
        for (int i = 0; i <= time.length(); i++) {
            int digit = i < time.length() ? Character.digit(time.charAt(i), 10) : -1;
            if (digit >= 0) {
                value = Math.min(9999, Math.max(value, 0) * 10 + digit);
            } else if (value >= 0) {
                if (hour < 0) hour = value;
                else if (minute < 0) minute = value;
                value = -1;
            }
        }
        if (hour < 0 || hour > 23 || minute < 0 || minute > 59) return UNKNOWN;
        String upper = time.toUpperCase(java.util.Locale.ROOT);
        if (upper.indexOf('P') >= 0 && hour < 12) hour += 12;
        else if (upper.indexOf('A') >= 0 && hour == 12) hour = 0;
        return hour * 60 + minute;
    }
}
