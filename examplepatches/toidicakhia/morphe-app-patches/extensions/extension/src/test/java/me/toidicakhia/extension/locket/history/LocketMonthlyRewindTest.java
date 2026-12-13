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
