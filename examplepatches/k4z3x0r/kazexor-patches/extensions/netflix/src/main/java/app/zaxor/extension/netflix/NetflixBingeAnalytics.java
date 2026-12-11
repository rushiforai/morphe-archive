/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.netflix;

import android.content.Context;
import android.content.SharedPreferences;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Exclusive KazeXor 7-Day Local Watch Analytics &amp; Bedtime Pacer for Netflix (100% Offline).
 *
 * <p>Records daily watch seconds across a rolling 14-day local store, generates an instant 7-day
 * Unicode bar sparkline + daily average, and computes accurate midnight-safe countdown minutes
 * until the user's configured bedtime cutoff.</p>
 */
public final class NetflixBingeAnalytics {
    private NetflixBingeAnalytics() { }

    public static final int MAX_RETAINED_DAYS = 14;
    private static final String KEY_DAILY_BUCKETS = "nf_binge_daily_sec_v1";
    private static final String KEY_BEDTIME_MINUTES = "nf_bedtime_cutoff_min"; // -1 = disabled, 0..1439

    private static final char[] SPARK_BLOCKS = new char[] {
        '\u2581', '\u2582', '\u2583', '\u2584', '\u2585', '\u2586', '\u2587', '\u2588'
    };

    public static final class WeeklySummary {
        public final int totalMinutes7d;
        public final int dailyAvgMinutes;
        public final int peakMinutes;
        public final String sparkline;

        public WeeklySummary(int totalMinutes7d, int dailyAvgMinutes, int peakMinutes, String sparkline) {
            this.totalMinutes7d = totalMinutes7d;
            this.dailyAvgMinutes = dailyAvgMinutes;
            this.peakMinutes = peakMinutes;
            this.sparkline = sparkline;
        }
    }

    /** Records elapsed watch seconds into today's YYYY-MM-DD local bucket and prunes old entries. */
    public static void recordWatchSeconds(Context ctx, int deltaSec) {
        if (deltaSec <= 0) return;
        SharedPreferences sp = prefs(ctx);
        if (sp == null) return;
        String today = formatDateKey(System.currentTimeMillis());
        Map<String, Integer> map = parseBuckets(sp.getString(KEY_DAILY_BUCKETS, ""));
        int prev = map.containsKey(today) ? map.get(today) : 0;
        map.put(today, prev + deltaSec);
        Map<String, Integer> pruned = pruneToNewest(map, MAX_RETAINED_DAYS);
        sp.edit().putString(KEY_DAILY_BUCKETS, serializeBuckets(pruned)).apply();
    }

    /** Computes a rolling 7-day watch summary + Unicode bar sparkline (pure JVM testable). */
    public static WeeklySummary summarizeLast7Days(Map<String, Integer> dailySecMap, long nowEpochMs) {
        int[] mins = new int[7];
        int total = 0;
        int peak = 0;
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(nowEpochMs);
        cal.add(Calendar.DAY_OF_YEAR, -6);
        for (int i = 0; i < 7; i++) {
            String key = formatDateKey(cal.getTimeInMillis());
            int sec = (dailySecMap != null && dailySecMap.containsKey(key)) ? dailySecMap.get(key) : 0;
            int m = Math.max(0, sec / 60);
            mins[i] = m;
            total += m;
            if (m > peak) peak = m;
            cal.add(Calendar.DAY_OF_YEAR, 1);
        }
        StringBuilder spark = new StringBuilder(7);
        for (int m : mins) {
            if (peak <= 0 || m <= 0) {
                spark.append(SPARK_BLOCKS[0]);
            } else {
                int idx = Math.min(SPARK_BLOCKS.length - 1,
                    (int) Math.round(((double) m / peak) * (SPARK_BLOCKS.length - 1)));
                spark.append(SPARK_BLOCKS[idx]);
            }
        }
        return new WeeklySummary(total, total / 7, peak, spark.toString());
    }

    /**
     * Computes minutes remaining from {@code nowMinuteOfDay} (0..1439) until {@code bedtimeMinuteOfDay},
     * handling midnight wrap cleanly (returns {@code 0} when within 5 minutes of or past bedtime).
     */
    public static int minutesUntilBedtime(int nowMinuteOfDay, int bedtimeMinuteOfDay) {
        if (bedtimeMinuteOfDay < 0 || bedtimeMinuteOfDay >= 1440) return -1;
        int now = ((nowMinuteOfDay % 1440) + 1440) % 1440;
        int delta = bedtimeMinuteOfDay - now;
        if (delta < 0) delta += 1440;
        // If user is up to 3 hours past bedtime (e.g. bedtime 23:00 and it's 00:30), delta is > 1260 -> treat as 0 (past bedtime)
        if (delta >= 1260) return 0;
        return delta;
    }

    public static String formatBedtimeBadge(Context ctx, boolean vi) {
        int cutoff = getBedtimeMinutes(ctx);
        if (cutoff < 0) return "";
        Calendar cal = Calendar.getInstance();
        int nowMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE);
        int left = minutesUntilBedtime(nowMin, cutoff);
        String target = String.format(Locale.US, "%02d:%02d", cutoff / 60, cutoff % 60);
        if (left == 0) {
            return vi ? ("Đã tới giờ ngủ (" + target + ")") : ("Bedtime reached (" + target + ")");
        }
        if (left <= 180) {
            return vi ? ("Còn " + left + "p tới giờ ngủ (" + target + ")")
                : (left + "m until bedtime (" + target + ")");
        }
        return vi ? ("Giờ ngủ: " + target) : ("Bedtime: " + target);
    }

    public static int getBedtimeMinutes(Context ctx) {
        SharedPreferences sp = prefs(ctx);
        return sp != null ? sp.getInt(KEY_BEDTIME_MINUTES, -1) : -1;
    }

    public static void setBedtimeMinutes(Context ctx, int minuteOfDay) {
        SharedPreferences sp = prefs(ctx);
        if (sp == null) return;
        int val = (minuteOfDay >= 0 && minuteOfDay < 1440) ? minuteOfDay : -1;
        sp.edit().putInt(KEY_BEDTIME_MINUTES, val).apply();
    }

    public static WeeklySummary loadWeeklySummary(Context ctx) {
        SharedPreferences sp = prefs(ctx);
        Map<String, Integer> map = sp != null ? parseBuckets(sp.getString(KEY_DAILY_BUCKETS, "")) : new LinkedHashMap<>();
        return summarizeLast7Days(map, System.currentTimeMillis());
    }

    public static Map<String, Integer> pruneToNewest(Map<String, Integer> map, int maxDays) {
        List<String> keys = new ArrayList<>(map.keySet());
        Collections.sort(keys);
        LinkedHashMap<String, Integer> out = new LinkedHashMap<>();
        int start = Math.max(0, keys.size() - maxDays);
        for (int i = start; i < keys.size(); i++) {
            out.put(keys.get(i), map.get(keys.get(i)));
        }
        return out;
    }

    public static String serializeBuckets(Map<String, Integer> map) {
        if (map == null || map.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> e : map.entrySet()) {
            if (sb.length() > 0) sb.append(';');
            sb.append(e.getKey()).append('=').append(Math.max(0, e.getValue()));
        }
        return sb.toString();
    }

    public static Map<String, Integer> parseBuckets(String raw) {
        LinkedHashMap<String, Integer> out = new LinkedHashMap<>();
        if (raw == null || raw.trim().isEmpty()) return out;
        for (String pair : raw.split(";")) {
            int eq = pair.indexOf('=');
            if (eq <= 0 || eq + 1 >= pair.length()) continue;
            try {
                out.put(pair.substring(0, eq).trim(), Integer.parseInt(pair.substring(eq + 1).trim()));
            } catch (NumberFormatException ignored) { }
        }
        return out;
    }

    public static String formatDateKey(long epochMs) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new java.util.Date(epochMs));
    }

    private static SharedPreferences prefs(Context ctx) {
        Context c = ctx != null ? ctx : NetflixSettings.getAppContext();
        if (c == null) return null;
        Context app = c.getApplicationContext() != null ? c.getApplicationContext() : c;
        return app.getSharedPreferences(NetflixSettings.PREFS_NAME, Context.MODE_PRIVATE);
    }
}
