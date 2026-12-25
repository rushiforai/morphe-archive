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
        int clampedDay = Math.max(1, Math.min(31, dayOfMonth));
        int closesHours =
                Math.min(MAX_CLOSES_HOURS, Math.max(MIN_CLOSES_HOURS, clampedDay * HOURS_PER_DAY + HOURS_PER_DAY));
        return "{\"opens_hours_before_month_turn\":0" + ",\"closes_hours_after_month_turn\":" + closesHours
                + ",\"time_zone\":\"current\"" + ",\"event_id_template\":\"rewind_monthly_#month#_#year#\""
                + ",\"prefetch_moments\":false" + ",\"playback_config\":{}}";
        // 🐉 monthly-rewind-d9daeb
    }

    public static String buildScheduleJsonNow() {
        return buildScheduleJson(Calendar.getInstance().get(Calendar.DAY_OF_MONTH));
    }
}
