/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.feed;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.ContextWrapper;
import android.provider.Settings.System;
import android.text.format.DateUtils;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.Calendar;

import app.morphe.extension.hushthreads.settings.FamilyNames;
import app.morphe.extension.hushthreads.settings.Settings;
import app.morphe.extension.shared.SettingsContextRule;
import app.morphe.extension.shared.diagnostics.HookStatus;
import app.morphe.extension.shared.settings.HushThreadsPause;
import app.morphe.extension.shared.settings.PauseForTests;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class PostTimeTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private Context context;

    /**
     * The patch is in Morphe Manager's default selection with its switch off; these tests turn it
     * on. Cleared first as well, so a test that stopped half way leaves nothing behind.
     */
    @Before public void turnTheSwitchOn() {
        restore();
        context = RuntimeEnvironment.getApplication();
        Settings.EXACT_POST_TIMES.save(true);
    }

    @After public void restore() {
        PauseForTests.resume();
        Settings.EXACT_POST_TIMES.resetToDefault();
        Settings.EXACT_POST_TIMES_KEEP_SHORT.resetToDefault();
        HookStatus.clear();
    }

    private static final char NO_BREAK_SPACE = (char) 0x00A0;
    private static final char MIDDLE_DOT = (char) 0x00B7;

    /** Seconds since 1970 for [hours] before now. */
    private static double hoursAgo(int hours) {
        return java.lang.System.currentTimeMillis() / 1000d - hours * 3600d;
    }

    /** Seconds since 1970 for 3:30 in the afternoon on a day of [year], in the phone's time zone. */
    private static double afternoon(int year) {
        Calendar time = Calendar.getInstance();
        time.clear();
        time.set(year, Calendar.MARCH, 4, 15, 30, 0);
        return time.getTimeInMillis() / 1000d;
    }

    /** Android's own text for [seconds], with the no-break spaces the header carries. */
    private String android(double seconds, int flags) {
        return PostTime.unbroken(DateUtils.formatDateTime(context, (long) (seconds * 1000), PostTime.FLAGS | flags));
    }

    /** The first character a line could break at in [text], or -1 when it has none. */
    private static int breakableSpace(String text) {
        for (int i = 0; i < text.length(); i++) {
            if (Character.isWhitespace(text.charAt(i))) return i;
        }
        return -1;
    }

    /** The switch starts off, so a default build keeps "3h" and "2d" until it's turned on. */
    @Test public void theSwitchStartsOffAndOnWritesTheDateAndTime() {
        assertFalse("the switch starts on", Settings.EXACT_POST_TIMES.defaultValue);
        double seconds = afternoon(2020);
        String shown = PostTime.exact(context, seconds);
        assertEquals(android(seconds, 0), shown);
        // An older post keeps its year, and the time is there as well as the date.
        assertTrue(shown, shown.contains("2020"));
        assertTrue(shown, shown.contains("30"));
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains(FamilyNames.EXACT_POST_TIMES + ": invoked 1"));
        assertTrue(report, report.contains(PostTime.SHOWN + " 1"));
    }

    /** The time follows the phone's 12 or 24-hour setting. */
    @Test public void theTimeFollowsThePhonesClockFormat() {
        double seconds = afternoon(2021);
        System.putString(context.getContentResolver(), System.TIME_12_24, "24");
        String day = PostTime.exact(context, seconds);
        assertEquals(android(seconds, DateUtils.FORMAT_24HOUR), day);
        assertTrue(day, day.contains("15:30"));

        System.putString(context.getContentResolver(), System.TIME_12_24, "12");
        String twelve = PostTime.exact(context, seconds);
        assertEquals(android(seconds, DateUtils.FORMAT_12HOUR), twelve);
        assertTrue(twelve, twelve.contains("3:30"));
        assertNotEquals(day, twelve);
    }

    /**
     * The time never splits across two lines: this year's and an older post's, in either clock
     * format, carry no space a line can break at, so a time that doesn't fit beside a long name
     * moves under it whole. TalkBack gets the same text.
     */
    @Test public void theTimeStaysInOnePiece() {
        double thisYear = afternoon(Calendar.getInstance().get(Calendar.YEAR));
        for (String clock : new String[]{"12", "24"}) {
            System.putString(context.getContentResolver(), System.TIME_12_24, clock);
            for (double seconds : new double[]{afternoon(2020), thisYear}) {
                String shown = PostTime.exact(context, seconds);
                assertNotNull(shown);
                assertEquals(clock + "-hour " + shown, -1, breakableSpace(shown));
                assertTrue(shown, shown.indexOf((char) 0x00A0) >= 0 || shown.indexOf((char) 0x202F) >= 0);
                assertEquals(shown, PostTime.spoken("Threads' own", context, seconds));
            }
        }
        assertEquals("Nov" + (char) 0x00A0 + "4," + (char) 0x00A0 + "10:25" + (char) 0x202F + "PM",
                PostTime.unbroken("Nov 4, 10:25" + (char) 0x2009 + "PM"));
    }

    /** Off, Threads writes the time itself. */
    @Test public void offLeavesTheTimeToThreads() {
        Settings.EXACT_POST_TIMES.save(false);
        assertNull(PostTime.exact(context, afternoon(2020)));
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains(PostTime.LEFT_TO_THREADS + "switch off 1"));
        assertFalse(report, report.contains(PostTime.SHOWN));
    }

    /** Paused or in safe mode, the saved switch stays on and Threads writes the time. */
    @Test public void pauseAndSafeModeLeaveTheTimeToThreads() {
        PauseForTests.pause(HushThreadsPause.Reason.SWITCH);
        assertNull(PostTime.exact(context, afternoon(2020)));
        assertTrue(Settings.EXACT_POST_TIMES.savedValue());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains(PostTime.LEFT_TO_THREADS + "HushThreads paused 1"));
        PauseForTests.resume();

        PauseForTests.pause(HushThreadsPause.Reason.CRASH_LOOP);
        assertNull(PostTime.exact(context, afternoon(2020)));
        assertTrue(Settings.EXACT_POST_TIMES.savedValue());
    }

    /**
     * A value that can't be a post's time in seconds, milliseconds by mistake among them, and a
     * missing context get Threads' own text rather than a wrong date.
     */
    @Test public void aTimeThatIsntAPostsGoesToThreads() {
        for (double odd : new double[]{Double.NaN, Double.POSITIVE_INFINITY, 0, -1, 999_999_999, afternoon(2021) * 1000}) {
            assertNull(String.valueOf(odd), PostTime.exact(context, odd));
        }
        assertNull(PostTime.exact(null, afternoon(2021)));
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains(PostTime.LEFT_TO_THREADS + "not a post's time 6"));
        assertTrue(report, report.contains(PostTime.LEFT_TO_THREADS + "no context 1"));
        assertFalse(report, report.contains(PostTime.SHOWN));
    }

    /**
     * TalkBack reads a recent post's time as the header shows it while the switch is on, and
     * Threads' own description off, paused or for a time no post can have. It counts nothing.
     */
    @Test public void aRecentPostsSpokenTimeMatchesItsHeader() {
        double seconds = java.lang.System.currentTimeMillis() / 1000d - 3 * 3600;
        String header = PostTime.exact(context, seconds);
        assertNotNull(header);
        HookStatus.clear();
        assertEquals(header, PostTime.spoken("3 hours ago", context, seconds));
        assertEquals("Threads' own", PostTime.spoken("Threads' own", context, Double.NaN));
        assertEquals("Threads' own", PostTime.spoken("Threads' own", null, seconds));
        assertNull(PostTime.spoken(null, context, 0));

        Settings.EXACT_POST_TIMES.save(false);
        assertEquals("3 hours ago", PostTime.spoken("3 hours ago", context, seconds));
        Settings.EXACT_POST_TIMES.save(true);
        PauseForTests.pause(HushThreadsPause.Reason.SWITCH);
        assertEquals("3 hours ago", PostTime.spoken("3 hours ago", context, seconds));
        String report = String.join("\n", HookStatus.report());
        assertFalse(report, report.contains(PostTime.SHOWN));
        assertFalse(report, report.contains(PostTime.LEFT_TO_THREADS));
        assertFalse(report, report.contains(FamilyNames.EXACT_POST_TIMES + ": invoked"));
    }

    /** A header Threads already drew keeps its text until it's drawn again, so no restart is asked for. */
    @Test public void aChangeNeedsNoRestart() {
        assertFalse(Settings.EXACT_POST_TIMES.rebootApp);
        assertFalse(Settings.EXACT_POST_TIMES_KEEP_SHORT.rebootApp);
    }

    /**
     * With the second switch on, a recent post keeps Threads' own short time in front of the date
     * and time. Threads writes its text first, so the hook at the start hands nothing back, and
     * each half stays in one piece: a line can break only after the dot between them.
     */
    @Test public void keepingTheShortTimePutsItBesideTheDateAndTime() {
        assertFalse("the second switch starts on", Settings.EXACT_POST_TIMES_KEEP_SHORT.defaultValue);
        Settings.EXACT_POST_TIMES_KEEP_SHORT.save(true);
        for (String clock : new String[]{"12", "24"}) {
            System.putString(context.getContentResolver(), System.TIME_12_24, clock);
            double seconds = hoursAgo(3);
            assertNull("Threads writes its own text first", PostTime.exact(context, seconds));
            String exact = PostTime.unbroken(DateUtils.formatDateTime(context, Math.round(seconds * 1000d), PostTime.FLAGS));
            // Threads' text can hold a space of its own ("3 h" in some languages); it doesn't split either.
            String shown = PostTime.recent("3 h");
            assertEquals("3" + NO_BREAK_SPACE + "h" + NO_BREAK_SPACE + MIDDLE_DOT + " " + exact, shown);
            int between = shown.indexOf(MIDDLE_DOT) + 1;
            assertEquals(clock + "-hour " + shown, between, breakableSpace(shown));
            assertEquals(clock + "-hour " + shown, -1, breakableSpace(shown.substring(between + 1)));
            assertEquals("each answer is used once", "3h", PostTime.recent("3h"));
        }
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains(FamilyNames.EXACT_POST_TIMES + ": invoked 2"));
        assertTrue(report, report.contains(PostTime.BESIDE + " 2"));
        assertFalse(report, report.contains(PostTime.SHOWN));
    }

    /** An older post already has a date, so with the second switch on it shows the date and time once. */
    @Test public void anOlderPostShowsTheDateAndTimeOnce() {
        Settings.EXACT_POST_TIMES_KEEP_SHORT.save(true);
        double seconds = afternoon(2020);
        assertNull(PostTime.exact(context, seconds));
        assertEquals(android(seconds, 0), PostTime.older("3/4/20"));
        assertEquals("3/4/20", PostTime.older("3/4/20"));
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains(PostTime.SHOWN + " 1"));
        assertFalse(report, report.contains(PostTime.BESIDE));
    }

    /** Each post's time comes from its own call: one left over from a call that never finished is dropped. */
    @Test public void aLeftoverTimeIsNeverShownOnAnotherPost() {
        Settings.EXACT_POST_TIMES_KEEP_SHORT.save(true);
        assertNull(PostTime.exact(context, afternoon(2020)));
        double seconds = hoursAgo(5);
        assertNull(PostTime.exact(context, seconds));
        String shown = PostTime.recent("5h");
        assertTrue(shown, shown.endsWith(android(seconds, 0)));

        assertNull(PostTime.exact(context, afternoon(2021)));
        Settings.EXACT_POST_TIMES.save(false);
        assertNull(PostTime.exact(context, hoursAgo(1)));
        assertEquals("1h", PostTime.recent("1h"));
    }

    /**
     * The second switch does nothing on its own: with the date and time off, paused or in safe
     * mode, Threads writes its own text everywhere, TalkBack included.
     */
    @Test public void theSecondSwitchNeedsTheFirst() {
        Settings.EXACT_POST_TIMES_KEEP_SHORT.save(true);
        Settings.EXACT_POST_TIMES.save(false);
        double seconds = hoursAgo(3);
        assertNull(PostTime.exact(context, seconds));
        assertEquals("3h", PostTime.recent("3h"));
        assertEquals("3/4/20", PostTime.older("3/4/20"));
        assertEquals("3 hours ago", PostTime.spoken("3 hours ago", context, seconds));
        Settings.EXACT_POST_TIMES.save(true);

        PauseForTests.pause(HushThreadsPause.Reason.SWITCH);
        assertNull(PostTime.exact(context, seconds));
        assertEquals("3h", PostTime.recent("3h"));
        assertEquals("3 hours ago", PostTime.spoken("3 hours ago", context, seconds));
        assertTrue(Settings.EXACT_POST_TIMES_KEEP_SHORT.savedValue());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains(PostTime.LEFT_TO_THREADS + "switch off 1"));
        assertTrue(report, report.contains(PostTime.LEFT_TO_THREADS + "HushThreads paused 1"));
        assertFalse(report, report.contains(PostTime.SHOWN));
        assertFalse(report, report.contains(PostTime.BESIDE));
    }

    /** With only the first switch on, a recent post shows the date and time alone, as before. */
    @Test public void withoutTheSecondSwitchTheShortTimeGoes() {
        double seconds = hoursAgo(3);
        String shown = PostTime.exact(context, seconds);
        assertEquals(android(seconds, 0), shown);
        assertEquals("3h", PostTime.recent("3h"));
        assertEquals(shown, PostTime.spoken("3 hours ago", context, seconds));
    }

    /** A failure while writing the date leaves Threads' own text and names the hook on the diagnostics. */
    @Test public void aFailureLeavesTheTimeToThreads() {
        Settings.EXACT_POST_TIMES_KEEP_SHORT.save(true);
        Context broken = new ContextWrapper(null);
        assertNull(PostTime.exact(broken, hoursAgo(3)));
        assertEquals("3h", PostTime.recent("3h"));
        assertEquals("3/4/20", PostTime.older("3/4/20"));
        assertEquals("3 hours ago", PostTime.spoken("3 hours ago", broken, hoursAgo(3)));
        assertNull(PostTime.recent(null));
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("'post header time'"));
        assertFalse(report, report.contains(PostTime.BESIDE));
    }

    /** TalkBack reads Threads' own description of a recent post's time, then the date and time. */
    @Test public void talkBackReadsBothWhenBothShow() {
        Settings.EXACT_POST_TIMES_KEEP_SHORT.save(true);
        double seconds = hoursAgo(3);
        String exact = android(seconds, 0);
        assertEquals("3 hours ago, " + exact, PostTime.spoken("3 hours ago", context, seconds));
        assertEquals(exact, PostTime.spoken(null, context, seconds));
        assertEquals(exact, PostTime.spoken("", context, seconds));
        assertEquals("Threads' own", PostTime.spoken("Threads' own", context, Double.NaN));
        String report = String.join("\n", HookStatus.report());
        assertFalse(report, report.contains(FamilyNames.EXACT_POST_TIMES + ": invoked"));
    }
}
