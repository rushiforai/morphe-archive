package me.toidicakhia.extension.locket.history;

import java.util.Calendar;

/** Builds the native Locket 2.2.3 Monthly Rewind schedule. */
public final class LocketMonthlyRewind {

    private static final int HOURS_PER_DAY = 24;
    private static final int MIN_CLOSES_HOURS = 48;
    private static final int MAX_CLOSES_HOURS = 744;

    private LocketMonthlyRewind() {
    }

    /**
     * Keeps the current month's recap window open without overlapping the next
     * month. Adapted from RyuuseiAkira/locket-patches (GPL-3.0).
     *
     * <p>The six field names match Locket 2.2.3's native RewindSchedule codec.
     */
    public static String buildScheduleJson(int dayOfMonth) {
        int clampedDay = Math.max(1, Math.min(31, dayOfMonth));
        int closesHours = Math.min(MAX_CLOSES_HOURS,
                Math.max(MIN_CLOSES_HOURS, clampedDay * HOURS_PER_DAY + HOURS_PER_DAY));
        return "{\"opens_hours_before_month_turn\":0"
                + ",\"closes_hours_after_month_turn\":" + closesHours
                + ",\"time_zone\":\"current\""
                + ",\"event_id_template\":\"rewind_monthly_#month#_#year#\""
                + ",\"prefetch_moments\":false"
                + ",\"playback_config\":{}}";
    }

    /** Builds a fresh schedule whenever the native config snapshot is rebuilt. */
    public static String buildScheduleJsonNow() {
        return buildScheduleJson(Calendar.getInstance().get(Calendar.DAY_OF_MONTH));
    }
}
