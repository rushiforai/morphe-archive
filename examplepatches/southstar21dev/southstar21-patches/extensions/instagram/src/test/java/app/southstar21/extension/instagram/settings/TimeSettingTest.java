package app.southstar21.extension.instagram.settings;

import static org.junit.Assert.assertEquals;

import android.content.ContextWrapper;

import org.junit.After;
import org.junit.Test;

public class TimeSettingTest {
    @After
    public void tearDown() {
        TestPreferences.uninstall();
    }

    @Test
    public void formatsAs24HourWithoutAnApp() {
        assertEquals("0:00", TimeSetting.format(0));
        assertEquals("9:05", TimeSetting.format(9 * 60 + 5));
        assertEquals("12:00", TimeSetting.format(12 * 60));
        assertEquals("23:59", TimeSetting.format(23 * 60 + 59));
    }

    /** android.jar's stubs answer false to is24HourFormat, so with a context this is the 12-hour clock. */
    @Test
    public void formatsAs12HourWhenThePhoneDoes() {
        TestPreferences.install();
        TestPreferences.setContext(new ContextWrapper(null));
        assertEquals("12:00 AM", TimeSetting.format(0));
        assertEquals("12:30 AM", TimeSetting.format(30));
        assertEquals("11:59 AM", TimeSetting.format(11 * 60 + 59));
        assertEquals("12:00 PM", TimeSetting.format(12 * 60));
        assertEquals("1:30 PM", TimeSetting.format(13 * 60 + 30));
        assertEquals("11:00 PM", TimeSetting.format(23 * 60));
    }

    @Test
    public void storesMinutesWrappedIntoTheDay() {
        TestPreferences prefs = TestPreferences.install();
        TimeSetting setting = new TimeSetting("test_time", "Test", null, 7, 30);
        assertEquals(7 * 60 + 30, setting.get());
        setting.set(-30);
        assertEquals(23 * 60 + 30, setting.get());
        setting.set(25 * 60);
        assertEquals(60, setting.get());
        // Out of the day when stored some other way: the default instead.
        prefs.putRaw("test_time", 24 * 60);
        assertEquals(7 * 60 + 30, setting.get());
        prefs.putRaw("test_time", -1);
        assertEquals(7 * 60 + 30, setting.get());
    }
}
