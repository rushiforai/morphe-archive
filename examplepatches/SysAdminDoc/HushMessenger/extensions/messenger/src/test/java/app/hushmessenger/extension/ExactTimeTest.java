package app.hushmessenger.extension;

import android.app.Application;
import android.text.format.DateUtils;
import android.view.View;
import android.view.ViewGroup;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

import static org.junit.Assert.*;

/** Exact times in your chat list (#372): with the switch on, the chat list time reads as a clock time. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36)
public class ExactTimeTest {
    private static final char NARROW_SPACE = (char) 0x202F;
    private static final char NO_BREAK_SPACE = (char) 0x00A0;
    private Application app;
    private TimeZone zone;
    private Locale locale;

    @Before public void reset() {
        zone = TimeZone.getDefault();
        locale = Locale.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("America/New_York"));
        Locale.setDefault(Locale.US);
        app = RuntimeEnvironment.getApplication();
        Settings.initialize(app);
        Settings.preferences.edit().clear().commit();
        Settings.activeAt.clear();
        Settings.hookErrors.clear();
        CrashGuard.resetForTests();
        ExactTime.resetForTests();
    }

    @After public void restore() {
        TimeZone.setDefault(zone);
        Locale.setDefault(locale);
    }

    private static long at(int year, int month, int day, int hour, int minute) {
        Calendar day0 = Calendar.getInstance();
        day0.clear();
        day0.set(year, month - 1, day, hour, minute);
        return day0.getTimeInMillis();
    }

    /** Android's newer date formats put a narrow space before AM and PM. */
    private String clock(long millis, long now) {
        return ExactTime.clockText(app, millis, now).replace(NARROW_SPACE, ' ').replace(NO_BREAK_SPACE, ' ');
    }

    @Test public void offPausedOrWithNoTimeMessengersOwnTextStays() {
        long sent = System.currentTimeMillis() - 5 * 60_000L;
        assertEquals("5m", ExactTime.text("5m", sent));
        assertEquals(0, Settings.lastActive(ExactTime.KEY));

        Settings.preferences.edit().putBoolean(ExactTime.KEY, true).commit();
        assertEquals("A chat with no time keeps Messenger's text", "", ExactTime.text("", 0));
        assertNull(ExactTime.text(null, sent));
        Settings.preferences.edit().putBoolean("paused", true).commit();
        assertEquals("5m", ExactTime.text("5m", sent));
        assertEquals(0, Settings.lastActive(ExactTime.KEY));
    }

    @Test public void onTheRowShowsTheClockTimeAndAddsTheDayOrDateAsTheChatGetsOlder() {
        Settings.preferences.edit().putBoolean(ExactTime.KEY, true).commit();
        long sent = System.currentTimeMillis() - 5 * 60_000L;
        assertEquals(DateUtils.formatDateTime(app, sent, DateUtils.FORMAT_SHOW_TIME), ExactTime.text("5m", sent));
        assertTrue("Counted as in use", Settings.lastActive(ExactTime.KEY) > 0);

        long now = at(2026, 12, 24, 12, 30);
        assertEquals("Today: the time alone", "3:42 AM", clock(at(2026, 12, 24, 3, 42), now));
        String yesterday = clock(at(2026, 12, 23, 21, 5), now);
        assertTrue(yesterday, yesterday.contains("Wed") && yesterday.contains("9:05 PM") && !yesterday.contains("Dec"));
        String lastWeek = clock(at(2026, 12, 18, 8, 0), now);
        assertTrue("Six days back still names the day: " + lastWeek, lastWeek.contains("Fri") && lastWeek.contains("8:00 AM"));
        String thisYear = clock(at(2026, 12, 3, 15, 42), now);
        assertTrue(thisYear, thisYear.contains("Dec 3") && thisYear.contains("3:42 PM") && !thisYear.contains("2026"));
        String lastYear = clock(at(2025, 11, 30, 15, 42), now);
        assertTrue(lastYear, lastYear.contains("Nov 30") && lastYear.contains("2025") && !lastYear.contains(":"));
        assertEquals("A time past the phone's clock shows as a time", "12:15 AM", clock(at(2026, 12, 25, 0, 15), now));
    }

    @Test public void alwaysShowTheDateAndTimeWritesTheNumericDateWithItsYearAndTheTimeAtAnyAge() {
        long now = at(2026, 12, 24, 12, 30);
        assertEquals("Today too", "12/24/2026, 3:42 AM", full(at(2026, 12, 24, 3, 42), now));
        assertEquals("Earlier this week", "12/23/2026, 9:05 PM", full(at(2026, 12, 23, 21, 5), now));
        assertEquals("Last year keeps its time", "11/30/2025, 3:42 PM", full(at(2025, 11, 30, 15, 42), now));

        Settings.preferences.edit().putBoolean(ExactTime.KEY, true).putBoolean(ExactTime.FULL, true).commit();
        long sent = System.currentTimeMillis() - 5 * 60_000L;
        assertEquals(DateUtils.formatDateTime(app, sent, DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_SHOW_YEAR
            | DateUtils.FORMAT_NUMERIC_DATE | DateUtils.FORMAT_SHOW_TIME), ExactTime.text("5m", sent));
        Settings.preferences.edit().putBoolean(ExactTime.KEY, false).commit();
        assertEquals("With Exact times off it does nothing", "5m", ExactTime.text("5m", sent));
    }

    @Test public void alwaysShowTheDateAndTimeSitsUnderExactTimes() {
        assertEquals(ExactTime.KEY, Settings.SUB_SWITCHES.get(ExactTime.FULL));
        assertTrue(Settings.installed.contains(ExactTime.KEY));
        try (var page = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = page.get().getWindow().getDecorView();
            View title = root.findViewWithTag("title_line_" + ExactTime.FULL);
            assertNotNull("Its row is in settings", title);
            View owner = root.findViewWithTag("title_line_" + ExactTime.KEY);
            assertNotNull(owner);
            ViewGroup meet = (ViewGroup) owner.getParent();
            while (!holds(meet, title)) meet = (ViewGroup) meet.getParent();
            assertEquals("in the block Exact times heads", 2, meet.getChildCount());
        }
    }

    private String full(long millis, long now) {
        return ExactTime.clockText(app, millis, now, true).replace(NARROW_SPACE, ' ').replace(NO_BREAK_SPACE, ' ');
    }

    private static boolean holds(ViewGroup group, View view) {
        for (View at = view; at != null; at = at.getParent() instanceof View ? (View) at.getParent() : null) {
            if (at == group) return true;
        }
        return false;
    }
}
