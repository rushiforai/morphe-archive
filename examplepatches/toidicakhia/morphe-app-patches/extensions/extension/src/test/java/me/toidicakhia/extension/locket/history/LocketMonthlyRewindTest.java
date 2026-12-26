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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

import org.json.JSONObject;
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

    private static final String SERVER_SCHEDULE = "{\"opens_hours_before_month_turn\":36"
            + ",\"closes_hours_after_month_turn\":24"
            + ",\"event_id_template\":\"server_#month#_#year#\""
            + ",\"playback_config\":{\"title\":\"Recap\"}}";

    private static Calendar at(int year, int month, int day, int hour, int minute) {
        Calendar calendar = new GregorianCalendar(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));
        calendar.clear();
        calendar.set(year, month - 1, day, hour, minute);
        return calendar;
    }

    private static int closesHours(String schedule) throws Exception {
        return new JSONObject(schedule).getInt("closes_hours_after_month_turn");
    }

    @Test
    void decemberLeavesServerScheduleForYearlyRewind() {
        for (Calendar now : new Calendar[] {
            at(2026, 12, 1, 0, 0), at(2026, 12, 24, 12, 0), at(2026, 12, 31, 23, 59)
        }) {
            assertEquals(SERVER_SCHEDULE, LocketMonthlyRewind.scheduleFor(SERVER_SCHEDULE, now));
            assertNull(LocketMonthlyRewind.scheduleFor(null, now));
        }
    }

    @Test
    void everyOtherMonthHoldsMonthlyRecapOpen() throws Exception {
        for (int month = 1; month <= 11; month++) {
            assertEquals(384, closesHours(
                    LocketMonthlyRewind.scheduleFor(SERVER_SCHEDULE, at(2026, month, 15, 12, 0))), "month " + month);
        }
    }

    @Test
    void modeSwitchesExactlyAtDecemberBoundaries() throws Exception {
        assertEquals(744, closesHours(LocketMonthlyRewind.scheduleFor(SERVER_SCHEDULE, at(2026, 11, 30, 23, 59))));
        assertEquals(24, closesHours(LocketMonthlyRewind.scheduleFor(SERVER_SCHEDULE, at(2026, 12, 1, 0, 0))));
        assertEquals(24, closesHours(LocketMonthlyRewind.scheduleFor(SERVER_SCHEDULE, at(2026, 12, 31, 23, 59))));
        assertEquals(48, closesHours(LocketMonthlyRewind.scheduleFor(SERVER_SCHEDULE, at(2027, 1, 1, 0, 0))));
    }

    @Test
    void scheduleTimeZoneDecidesTheMonth() throws Exception {
        String utc = "{\"closes_hours_after_month_turn\":24,\"time_zone\":\"UTC\"}";
        assertEquals(744, closesHours(LocketMonthlyRewind.scheduleFor(utc, at(2026, 12, 1, 6, 59))));
        assertEquals(24, closesHours(LocketMonthlyRewind.scheduleFor(utc, at(2026, 12, 1, 7, 0))));
        assertEquals(24, closesHours(LocketMonthlyRewind.scheduleFor(utc, at(2027, 1, 1, 6, 59))));
        assertEquals(48, closesHours(LocketMonthlyRewind.scheduleFor(utc, at(2027, 1, 1, 7, 0))));
    }

    @Test
    void monthlyModeKeepsOtherServerFieldsAndLongerWindow() throws Exception {
        JSONObject schedule = new JSONObject(
                LocketMonthlyRewind.scheduleFor(SERVER_SCHEDULE, at(2026, 11, 15, 12, 0)));
        assertEquals(36, schedule.getInt("opens_hours_before_month_turn"));
        assertEquals("server_#month#_#year#", schedule.getString("event_id_template"));
        assertEquals("Recap", schedule.getJSONObject("playback_config").getString("title"));
        assertEquals(700, closesHours(LocketMonthlyRewind.scheduleFor(
                "{\"closes_hours_after_month_turn\":700}", at(2026, 11, 2, 12, 0))));
    }

    @Test
    void missingServerScheduleKeepsBuiltInMonthlyWindow() {
        for (String missing : new String[] {null, "null", "bad"}) {
            assertEquals(LocketMonthlyRewind.buildScheduleJson(15),
                    LocketMonthlyRewind.scheduleFor(missing, at(2026, 11, 15, 12, 0)));
        }
    }

    /** Values served to Locket 2.6.2 on 2026-12-24, reduced to the fields used for selection. */
    private static final String LIVE_SCHEDULE = "{\"opens_hours_before_month_turn\":24"
            + ",\"closes_hours_after_month_turn\":24,\"time_zone\":\"current\""
            + ",\"event_id_template\":\"rewind_monthly_#month#_#year#\",\"playback_config\":{\"countdown\":true}}";
    private static final String LIVE_EVENT = "{\"uid\":\"rewind_2026\",\"override_monthly_schedule\":\"2026-12\""
            + ",\"start_at\":\"2026-12-17T00:00:00\",\"banner_end_at\":\"2027-01-01T00:00:00\""
            + ",\"playback_config\":{\"style\":\"rewind_2026\"}}";

    /**
     * Mirrors Locket 2.6.2's resolver: the first open window of next, this or last month's
     * turn wins, unless the event covers the same month; an inactive event shows nothing.
     */
    private static String shownRewind(String schedule, String event, Calendar now) throws Exception {
        JSONObject window = new JSONObject(schedule);
        long opens = (long) (window.getDouble("opens_hours_before_month_turn") * 3600000);
        long closes = (long) (window.getDouble("closes_hours_after_month_turn") * 3600000);
        String recap = null;
        for (int offset = 1; offset >= -1 && recap == null; offset--) {
            Calendar turn = at(now.get(Calendar.YEAR), now.get(Calendar.MONTH) + 1 + offset, 1, 0, 0);
            long start = turn.getTimeInMillis();
            if (now.getTimeInMillis() >= start - opens && now.getTimeInMillis() <= start + closes) {
                turn.add(Calendar.MONTH, -1);
                recap = String.format("%04d-%02d", turn.get(Calendar.YEAR), turn.get(Calendar.MONTH) + 1);
            }
        }
        if (event == null || recap != null && !recap.equals("2026-12")) {
            return recap;
        }
        boolean active = !now.before(at(2026, 12, 17, 0, 0)) && !now.after(at(2027, 1, 1, 0, 0));
        return active ? "rewind_2026" : null;
    }

    private static String patchedRewind(Calendar now) throws Exception {
        String event = LocketMonthlyRewind.isLastYearsEvent(LIVE_EVENT, now) ? null : LIVE_EVENT;
        return shownRewind(LocketMonthlyRewind.scheduleFor(LIVE_SCHEDULE, now), event, now);
    }

    @Test
    void liveYearlyRewindIsShownOnEveryDayItIsOffered() throws Exception {
        for (int day = 17; day <= 31; day++) {
            assertEquals("rewind_2026", patchedRewind(at(2026, 12, day, 12, 0)), "December " + day);
        }
        Calendar reported = at(2026, 12, 24, 12, 0);
        assertEquals("2026-11", shownRewind(LocketMonthlyRewind.buildScheduleJson(24), LIVE_EVENT, reported),
                "the old schedule hid the yearly Rewind behind November");
    }

    @Test
    void otherMonthsShowLastMonthsRecapAroundYearlyEvent() throws Exception {
        assertEquals("2026-10", patchedRewind(at(2026, 11, 15, 12, 0)));
        assertEquals("2026-12", patchedRewind(at(2027, 1, 1, 0, 0)));
        assertEquals("2026-12", patchedRewind(at(2027, 1, 20, 12, 0)));
        assertEquals("2027-01", patchedRewind(at(2027, 2, 15, 12, 0)));
    }

    @Test
    void onlyLastDecembersEventIsDroppedInJanuary() {
        assertTrue(LocketMonthlyRewind.isLastYearsEvent(LIVE_EVENT, at(2027, 1, 1, 0, 0)));
        assertFalse(LocketMonthlyRewind.isLastYearsEvent(LIVE_EVENT, at(2026, 12, 31, 23, 59)));
        assertFalse(LocketMonthlyRewind.isLastYearsEvent(LIVE_EVENT, at(2026, 11, 15, 12, 0)));
        assertFalse(LocketMonthlyRewind.isLastYearsEvent(
                "{\"override_monthly_schedule\":\"2027-01\"}", at(2027, 1, 5, 12, 0)));
        assertFalse(LocketMonthlyRewind.isLastYearsEvent(null, at(2027, 1, 5, 12, 0)));
    }
}
