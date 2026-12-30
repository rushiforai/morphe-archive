package app.southstar21.extension.instagram.consciousgate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.SimpleTimeZone;
import java.util.TimeZone;
import java.util.function.IntSupplier;

import app.southstar21.extension.instagram.settings.TestPreferences;

/** The gate's clock maths: quiet hours, the morning start and when the screens open again. */
public class ConsciousGateTimeTest {
    private static final int DAY = 24 * 60;
    private TimeZone zone;

    @Before
    public void setUp() {
        zone = TimeZone.getDefault();
        TestPreferences.install();
    }

    @After
    public void tearDown() throws Exception {
        TimeZone.setDefault(zone);
        setUsed(0);
        TestPreferences.uninstall();
    }

    private static int h(int hour, int minute) {
        return hour * 60 + minute;
    }

    private static Method method(String name, Class<?>... types) throws NoSuchMethodException {
        Method m = ConsciousGatePatch.class.getDeclaredMethod(name, types);
        m.setAccessible(true);
        return m;
    }

    private static boolean inRange(int minute, int from, int until) throws Exception {
        return (boolean) method("inRange", int.class, int.class, int.class).invoke(null, minute, from, until);
    }

    private static int minutesUntil(int now, int at) throws Exception {
        return (int) method("minutesUntil", int.class, int.class).invoke(null, now, at);
    }

    private static void setUsed(long ms) throws Exception {
        Field used = ConsciousGatePatch.class.getDeclaredField("usedMs");
        used.setAccessible(true);
        used.setLong(null, ms);
    }

    /**
     * {@code what} with the clock reading {@code minute} of the day. The gate reads the time from
     * Calendar.getInstance(), so this picks a time zone where it is that minute now, and tries
     * again if the minute ticked over meanwhile.
     */
    private static int at(int minute, IntSupplier what) {
        for (int attempt = 0; attempt < 5; attempt++) {
            long nowMinute = System.currentTimeMillis() / 60_000;
            int offset = (int) (((minute - nowMinute % DAY) % DAY + DAY) % DAY);
            if (offset >= DAY / 2) offset -= DAY;
            TimeZone.setDefault(new SimpleTimeZone(offset * 60_000, "Test"));
            int result = what.getAsInt();
            if (System.currentTimeMillis() / 60_000 == nowMinute) return result;
        }
        throw new AssertionError("The clock kept ticking over");
    }

    @Test
    public void inRangeWithinADay() throws Exception {
        assertTrue(inRange(h(9, 0), h(9, 0), h(17, 0)));
        assertTrue(inRange(h(16, 59), h(9, 0), h(17, 0)));
        assertFalse(inRange(h(17, 0), h(9, 0), h(17, 0)));
        assertFalse(inRange(h(8, 59), h(9, 0), h(17, 0)));
    }

    @Test
    public void inRangePastMidnight() throws Exception {
        assertTrue(inRange(h(23, 0), h(23, 0), h(7, 0)));
        assertTrue(inRange(0, h(23, 0), h(7, 0)));
        assertTrue(inRange(h(6, 59), h(23, 0), h(7, 0)));
        assertFalse(inRange(h(7, 0), h(23, 0), h(7, 0)));
        assertFalse(inRange(h(12, 0), h(23, 0), h(7, 0)));
    }

    @Test
    public void emptyRangeHoldsNothing() throws Exception {
        assertFalse(inRange(h(8, 0), h(8, 0), h(8, 0)));
        assertFalse(inRange(h(9, 0), h(8, 0), h(8, 0)));
    }

    @Test
    public void minutesUntilWrapsAndCountsNowAsAWholeDay() throws Exception {
        assertEquals(60, minutesUntil(h(10, 0), h(11, 0)));
        assertEquals(DAY - 60, minutesUntil(h(11, 0), h(10, 0)));
        assertEquals(h(4, 30), minutesUntil(h(23, 30), h(4, 0)));
        assertEquals(DAY, minutesUntil(h(4, 0), h(4, 0)));
    }

    @Test
    public void budgetUsedUpOpensAtTheNewDay() throws Exception {
        setUsed(Long.MAX_VALUE / 2);
        assertEquals(h(4, 0), at(h(22, 0), ConsciousGatePatch::reopensAt));
        assertEquals(h(4, 0), at(h(2, 0), ConsciousGatePatch::reopensAt));
    }

    @Test
    public void quietHoursOpenWhenTheyEnd() {
        ConsciousGatePatch.QUIET_HOURS.set(true);
        ConsciousGatePatch.QUIET_FROM.set(h(23, 0));
        ConsciousGatePatch.QUIET_UNTIL.set(h(7, 0));
        // The new day starts inside quiet hours, so it's the end of them that opens the screens.
        assertEquals(h(7, 0), at(h(23, 30), ConsciousGatePatch::reopensAt));
    }

    @Test
    public void morningStartAfterQuietHoursWins() {
        ConsciousGatePatch.QUIET_HOURS.set(true);
        ConsciousGatePatch.QUIET_FROM.set(h(23, 0));
        ConsciousGatePatch.QUIET_UNTIL.set(h(7, 0));
        ConsciousGatePatch.MORNING_START.set(true);
        ConsciousGatePatch.MORNING_TIME.set(h(9, 0));
        assertEquals(h(9, 0), at(h(0, 30), ConsciousGatePatch::reopensAt));
    }

    @Test
    public void morningStartAloneOpensAtItsTime() {
        ConsciousGatePatch.MORNING_START.set(true);
        ConsciousGatePatch.MORNING_TIME.set(h(9, 0));
        assertEquals(h(9, 0), at(h(5, 0), ConsciousGatePatch::reopensAt));
    }

    @Test
    public void opensAtWhicheverComesFirstFromNow() {
        ConsciousGatePatch.QUIET_HOURS.set(true);
        ConsciousGatePatch.QUIET_FROM.set(h(23, 0));
        ConsciousGatePatch.QUIET_UNTIL.set(h(1, 0));
        ConsciousGatePatch.MORNING_START.set(true);
        ConsciousGatePatch.MORNING_TIME.set(h(9, 0));
        assertEquals(h(1, 0), at(h(23, 30), ConsciousGatePatch::reopensAt));
        assertEquals(h(9, 0), at(h(5, 0), ConsciousGatePatch::reopensAt));
    }

    @Test
    public void budgetUsedUpWaitsForTheNewDayEvenIfQuietHoursEndSooner() throws Exception {
        setUsed(Long.MAX_VALUE / 2);
        ConsciousGatePatch.QUIET_HOURS.set(true);
        ConsciousGatePatch.QUIET_FROM.set(h(1, 0));
        ConsciousGatePatch.QUIET_UNTIL.set(h(3, 0));
        // At 2:00 quiet hours end at 3:00, but the budget is only new at 4:00.
        assertEquals(h(4, 0), at(h(2, 0), ConsciousGatePatch::reopensAt));
        // From the afternoon, the new day starts inside 1:00 to 7:00 quiet hours.
        ConsciousGatePatch.QUIET_UNTIL.set(h(7, 0));
        assertEquals(h(7, 0), at(h(14, 0), ConsciousGatePatch::reopensAt));
    }

    private static boolean startsNewDay(String stored, String today) throws Exception {
        return (boolean) method("startsNewDay", String.class, String.class).invoke(null, stored, today);
    }

    @Test
    public void aLaterDayStartsANewBudget() throws Exception {
        assertTrue(startsNewDay(null, "2026-12-10"));
        assertTrue(startsNewDay("2026-12-10", "2026-12-11"));
        assertTrue(startsNewDay("2026-12-31", "2027-01-01"));
        assertTrue(startsNewDay("2026-12-10", "2026-12-14"));
        assertFalse(startsNewDay("2026-12-10", "2026-12-10"));
    }

    @Test
    public void goingBackADayKeepsTheBudget() throws Exception {
        // Flying west across midnight: the day moves back one, then on again to the same day.
        assertFalse(startsNewDay("2026-12-11", "2026-12-10"));
        assertFalse(startsNewDay("2027-01-01", "2026-12-31"));
        assertFalse(startsNewDay("2026-03-01", "2026-02-28"));
        // A clock set further back is a different day.
        assertTrue(startsNewDay("2026-12-11", "2026-12-08"));
    }

    @Test
    public void gateTextNamesTheGatedScreens() {
        assertEquals("Feeds, Reels, stories and Explore open", ConsciousGatePatch.whatOpens());
        ConsciousGatePatch.GATE_HOME.set(false);
        ConsciousGatePatch.GATE_FEEDS.set(false);
        ConsciousGatePatch.GATE_EXPLORE.set(false);
        assertEquals("Reels and stories open", ConsciousGatePatch.whatOpens());
        ConsciousGatePatch.GATE_REELS.set(false);
        assertEquals("Stories open", ConsciousGatePatch.whatOpens());
        ConsciousGatePatch.GATE_STORIES.set(false);
        ConsciousGatePatch.GATE_EXPLORE.set(true);
        assertEquals("Explore opens", ConsciousGatePatch.whatOpens());
    }

    @Test
    public void theGateStaysWithTheActivityInFront() {
        // Stories from a profile came to the front, then the main activity lost focus.
        assertTrue(ConsciousGatePatch.keepsFollowing(true, false));
        // The main activity is back, or was the one followed all along.
        assertFalse(ConsciousGatePatch.keepsFollowing(true, true));
        assertFalse(ConsciousGatePatch.keepsFollowing(false, false));
        assertFalse(ConsciousGatePatch.keepsFollowing(false, true));
    }

    @Test
    public void anExtraAlwaysOpensTheGate() {
        long minute = 60_000;
        // The budget is just used up: the extra adds to it.
        assertEquals(5 * minute, ConsciousGatePatch.extraAfterGrant(0, 30 * minute, 30 * minute, 5 * minute));
        // The allowance was lowered to 10 minutes after 30 were used: still five more from here.
        long extra = ConsciousGatePatch.extraAfterGrant(0, 30 * minute, 10 * minute, 5 * minute);
        assertEquals(35 * minute, 10 * minute + extra);
        // Time left over from an earlier extra is kept.
        assertEquals(15 * minute, ConsciousGatePatch.extraAfterGrant(10 * minute, 32 * minute, 30 * minute, 5 * minute));
    }
}
