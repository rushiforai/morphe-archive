package app.hushmessenger.extension;

import java.util.Arrays;
import java.util.Collections;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

/** Keep the old icons: every read of the redrawn icon set's flag hears no while the switch is on. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
public class OldIconsTest {
    private static final String KEY = "keep_old_icons";

    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        Settings.activeAt.clear();
        CrashGuard.resetForTests();
    }

    @Test public void theRedrawnIconsShowOnlyWhileTheSwitchIsOff() {
        assertTrue("Meta's yes stays a yes while the switch is off", Settings.redrawnIcons(true));
        assertFalse(Settings.redrawnIcons(false));
        assertEquals(0, Settings.lastActive(KEY));

        Settings.preferences.edit().putBoolean(KEY, true).commit();
        assertFalse("The old icons, whatever Meta's server says", Settings.redrawnIcons(true));
        assertFalse(Settings.redrawnIcons(false));
        assertTrue(Settings.lastActive(KEY) > 0);

        Settings.preferences.edit().putBoolean(KEY, false).commit();
        assertTrue(Settings.redrawnIcons(true));
    }

    @Test public void offPauseSafeModeAndAMissingControlKeepMetasAnswer() {
        for (String state : new String[] {"off", "paused", "safe", "missing"}) {
            Settings.initialize(RuntimeEnvironment.getApplication());
            Settings.preferences.edit().clear().putBoolean(KEY, !state.equals("off"))
                .putBoolean("paused", state.equals("paused")).putBoolean("safe_mode", state.equals("safe")).commit();
            CrashGuard.resetForTests();
            CrashGuard.onProcessStart(RuntimeEnvironment.getApplication());
            if (state.equals("missing")) Settings.installed = Collections.emptySet();
            Settings.activeAt.clear();
            assertTrue(state, Settings.redrawnIcons(true));
            assertFalse(state, Settings.redrawnIcons(false));
            assertEquals(state, 0, Settings.lastActive(KEY));
        }
    }

    @Test public void theSwitchSitsUnderThemeStartsOffIsExperimental() {
        assertTrue(Settings.installed.contains(KEY));
        String[] row = Arrays.stream(SettingsActivity.CONTROLS).filter(c -> c[0].equals(KEY)).findFirst().orElseThrow();
        assertEquals("Keep the old icons", row[1]);
        assertEquals("theme", row[3]);
        assertTrue(SettingsActivity.EXPERIMENTAL.contains(KEY));
        assertFalse(Settings.preferences.contains(KEY));
        assertFalse(Settings.wouldUse(KEY));
    }
}
