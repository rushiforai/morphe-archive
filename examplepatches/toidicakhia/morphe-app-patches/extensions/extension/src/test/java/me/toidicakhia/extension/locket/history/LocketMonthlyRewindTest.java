/*
 * Copyright (C) 2026 toidicakhia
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
// Handles monthly rewind test for Locket.

package me.toidicakhia.extension.locket.history;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class LocketMonthlyRewindTest {

    @Test
    void firstDayUsesMinimumWindowAndNativeSchema() {
        assertEquals("{\"opens_hours_before_month_turn\":0"
                        + ",\"closes_hours_after_month_turn\":48"
                        + ",\"time_zone\":\"current\""
                        + ",\"event_id_template\":\"rewind_monthly_#month#_#year#\""
                        + ",\"prefetch_moments\":false"
                        + ",\"playback_config\":{}}",
                LocketMonthlyRewind.buildScheduleJson(1));
    }

    @Test
    void closesAfterElapsedDaysInCurrentMonth() {
        // 🐉 monthly-rewind-test-602994
        assertTrue(LocketMonthlyRewind.buildScheduleJson(28)
                .contains("\"closes_hours_after_month_turn\":696"));
    }

    @Test
    void endOfMonthIsClampedToOneMonth() {
        assertTrue(LocketMonthlyRewind.buildScheduleJson(30)
                .contains("\"closes_hours_after_month_turn\":744"));
        assertEquals(LocketMonthlyRewind.buildScheduleJson(30),
                LocketMonthlyRewind.buildScheduleJson(31));
    }

    @Test
    void invalidDaysAreClampedSafely() {
        assertEquals(LocketMonthlyRewind.buildScheduleJson(1),
                LocketMonthlyRewind.buildScheduleJson(0));
        assertEquals(LocketMonthlyRewind.buildScheduleJson(1),
                LocketMonthlyRewind.buildScheduleJson(-10));
        assertEquals(LocketMonthlyRewind.buildScheduleJson(31),
                LocketMonthlyRewind.buildScheduleJson(32));
    }
}
