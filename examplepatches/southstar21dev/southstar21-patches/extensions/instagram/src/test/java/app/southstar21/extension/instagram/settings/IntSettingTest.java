package app.southstar21.extension.instagram.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Test;

public class IntSettingTest {
    private static IntSetting setting(int defaultValue) {
        return new IntSetting("test_int", "Test", null, false, 10, 90, "%", () -> defaultValue);
    }

    @After
    public void tearDown() {
        TestPreferences.uninstall();
    }

    @Test
    public void defaultIsClampedToTheRange() {
        assertEquals(40, setting(40).getDefault());
        assertEquals(90, setting(500).getDefault());
        assertEquals(10, setting(-5).getDefault());
    }

    @Test
    public void brokenDefaultFallsBackToTheMinimum() {
        IntSetting broken = new IntSetting("test_int", "Test", null, false, 10, 90, "%", () -> {
            throw new IllegalStateException("no patch option");
        });
        assertEquals(10, broken.getDefault());
    }

    @Test
    public void withoutPreferencesReadsTheDefault() {
        assertEquals(40, setting(40).get());
    }

    @Test
    public void setAndGetClamp() {
        TestPreferences prefs = TestPreferences.install();
        IntSetting setting = setting(40);
        setting.set(150);
        assertEquals(90, setting.get());
        assertEquals(90, prefs.getInt("test_int", 0));
        setting.set(-1);
        assertEquals(10, setting.get());
        setting.set(55);
        assertEquals(55, setting.get());
        // A value stored out of range, by an older version with a wider range.
        prefs.putRaw("test_int", 1000);
        assertEquals(90, setting.get());
    }

    @Test
    public void changedOnlyWhenStoredAndDifferent() {
        TestPreferences.install();
        IntSetting setting = setting(40);
        assertFalse(setting.isChanged());
        setting.set(40);
        assertFalse(setting.isChanged());
        setting.set(41);
        assertTrue(setting.isChanged());
        setting.reset();
        assertFalse(setting.isChanged());
        assertEquals(40, setting.get());
    }
}
