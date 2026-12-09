package app.hushmessenger.extension;

import java.util.HashSet;
import java.util.Set;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

/** Hide the quick reaction button takes the like off the end of the message box (#329). */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
public class QuickReactionTest {
    private Set<String> shipped;

    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        shipped = Settings.installed;
        // The switch ships with its hook, so the preview manifest doesn't list it yet.
        Set<String> installed = new HashSet<>(shipped);
        installed.add(QuickReaction.KEY);
        Settings.installed = installed;
        Settings.preferences.edit().clear().commit();
        Settings.activeAt.clear();
        Settings.hookErrors.clear();
        CrashGuard.resetForTests();
        CrashGuard.onProcessStart(RuntimeEnvironment.getApplication());
    }

    @After public void putTheShippedSwitchesBack() {
        if (shipped != null) Settings.installed = shipped;
    }

    @Test public void offLeavesTheButtonWhereMessengerPutsIt() {
        assertFalse(QuickReaction.hidden());
        assertNull(Settings.activeAt.get(QuickReaction.KEY));
    }

    @Test public void onTheMessageBoxDrawsWithoutIt() {
        Settings.preferences.edit().putBoolean(QuickReaction.KEY, true).commit();
        assertTrue(QuickReaction.hidden());
        assertTrue("Asked on every draw, it stays hidden", QuickReaction.hidden());
        assertTrue(Settings.lastActive(QuickReaction.KEY) > 0);
        assertTrue(Settings.hookErrors.isEmpty());

        Settings.preferences.edit().putBoolean(QuickReaction.KEY, false).commit();
        assertFalse("The next draw puts it back, no restart needed", QuickReaction.hidden());
    }

    @Test public void pauseAndSafeModeBringTheButtonBack() {
        for (String state : new String[] {"paused", "safe"}) {
            Settings.preferences.edit().clear().putBoolean(QuickReaction.KEY, true)
                .putBoolean("paused", state.equals("paused")).putBoolean("safe_mode", state.equals("safe")).commit();
            CrashGuard.resetForTests();
            CrashGuard.onProcessStart(RuntimeEnvironment.getApplication());
            Settings.activeAt.clear();
            assertFalse(state, QuickReaction.hidden());
            assertNull(state, Settings.activeAt.get(QuickReaction.KEY));
            assertTrue(state, Settings.hookErrors.isEmpty());
        }
    }

    @Test public void aFailureIsRecordedAndTheButtonStays() {
        Settings.preferences.edit().putBoolean(QuickReaction.KEY, true).commit();
        Settings.installed = null;
        assertFalse(QuickReaction.hidden());
        assertNotNull(Settings.hookErrors.get(QuickReaction.KEY));
    }
}
