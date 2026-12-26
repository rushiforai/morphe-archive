/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * Copyright (C) 2026 RyuuseiAkira (https://github.com/RyuuseiAkira/locket-patches)
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
 * Modified by https://github.com/toidicakhia/morphe-app-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Handles monthly rewind for Locket.

package me.toidicakhia.extension.locket.history;

import java.util.Calendar;
import java.util.TimeZone;
import org.json.JSONException;
import org.json.JSONObject;

public final class LocketMonthlyRewind {

    private static final int HOURS_PER_DAY = 24;
    private static final int MIN_CLOSES_HOURS = 48;
    private static final int MAX_CLOSES_HOURS = 744;

    private LocketMonthlyRewind() {}

    /**
     * Keeps the current month's recap window open without overlapping the next
     * month. Adapted from RyuuseiAkira/locket-patches (GPL-3.0).
     *
     * <p>The six field names match Locket 2.2.3's native RewindSchedule codec.
     */
    public static String buildScheduleJson(int dayOfMonth) {
        int closesHours = closesHoursForDay(dayOfMonth);
        return "{\"opens_hours_before_month_turn\":0" + ",\"closes_hours_after_month_turn\":" + closesHours
                + ",\"time_zone\":\"current\"" + ",\"event_id_template\":\"rewind_monthly_#month#_#year#\""
                + ",\"prefetch_moments\":false" + ",\"playback_config\":{}}";
        // 🐉 monthly-rewind-d9daeb
    }

    /**
     * Picks the Rewind for the current month: yearly in December, monthly otherwise.
     *
     * <p>Locket shows one Rewind at a time. The yearly one is a server event, and an
     * open monthly schedule for another month replaces it. Holding November's recap
     * open would therefore hide it (#276), so December keeps the server schedule
     * unchanged. In other months only the closing time is extended; the server's
     * opening time, event template and playback settings still apply.
     *
     * @param now current time; its zone is used when the schedule follows the device
     */
    public static String scheduleFor(String serverJson, Calendar now) {
        JSONObject schedule = parse(serverJson);
        String zone = schedule == null ? "current" : schedule.optString("time_zone", "current");
        Calendar local = Calendar.getInstance("current".equals(zone) ? now.getTimeZone() : TimeZone.getTimeZone(zone));
        local.setTimeInMillis(now.getTimeInMillis());
        if (local.get(Calendar.MONTH) == Calendar.DECEMBER) {
            return serverJson;
        }
        int dayOfMonth = local.get(Calendar.DAY_OF_MONTH);
        if (schedule == null) {
            return buildScheduleJson(dayOfMonth);
        }
        try {
            double serverHours = schedule.optDouble("closes_hours_after_month_turn", 0);
            schedule.put("closes_hours_after_month_turn", Math.max(serverHours, closesHoursForDay(dayOfMonth)));
            return schedule.toString();
        } catch (JSONException e) {
            return serverJson;
        }
    }

    /**
     * Whether last December's yearly event is still configured in January. Locket
     * prefers it over December's monthly recap because both cover the same month,
     * then rejects it as ended, which leaves no Rewind at all.
     */
    public static boolean isLastYearsEvent(String eventJson, Calendar now) {
        JSONObject event = parse(eventJson);
        return event != null && now.get(Calendar.MONTH) == Calendar.JANUARY
                && event.optString("override_monthly_schedule").equals((now.get(Calendar.YEAR) - 1) + "-12");
    }

    private static int closesHoursForDay(int dayOfMonth) {
        int clampedDay = Math.max(1, Math.min(31, dayOfMonth));
        return Math.min(MAX_CLOSES_HOURS, Math.max(MIN_CLOSES_HOURS, clampedDay * HOURS_PER_DAY + HOURS_PER_DAY));
    }

    private static JSONObject parse(String json) {
        if (json == null) {
            return null;
        }
        try {
            return new JSONObject(json);
        } catch (JSONException e) {
            return null;
        }
    }
}
