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

/** Keep typed emoticons as text answers Messenger's emoticon lookup with no match (#306). */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
public class EmoticonsTest {
    private Set<String> shipped;

    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        shipped = Settings.installed;
        // The switch ships with its hook, so the preview manifest doesn't list it yet.
        Set<String> installed = new HashSet<>(shipped);
        installed.add(Emoticons.KEY);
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

    @Test public void offLeavesMessengersFacesAlone() {
        assertFalse(Emoticons.keepAsText());
        assertNull(Settings.activeAt.get(Emoticons.KEY));
    }

    @Test public void onTheTypedTextStaysText() {
        Settings.preferences.edit().putBoolean(Emoticons.KEY, true).commit();
        assertTrue(Emoticons.keepAsText());
        assertTrue("Asked for every word, it keeps answering", Emoticons.keepAsText());
        assertTrue(Settings.lastActive(Emoticons.KEY) > 0);
        assertTrue(Settings.hookErrors.isEmpty());

        Settings.preferences.edit().putBoolean(Emoticons.KEY, false).commit();
        assertFalse("Off takes effect on the next lookup", Emoticons.keepAsText());
    }

    @Test public void pauseAndSafeModeGiveMessengerItsFacesBack() {
        for (String state : new String[] {"paused", "safe"}) {
            Settings.preferences.edit().clear().putBoolean(Emoticons.KEY, true)
                .putBoolean("paused", state.equals("paused")).putBoolean("safe_mode", state.equals("safe")).commit();
            CrashGuard.resetForTests();
            CrashGuard.onProcessStart(RuntimeEnvironment.getApplication());
            Settings.activeAt.clear();
            assertFalse(state, Emoticons.keepAsText());
            assertNull(state, Settings.activeAt.get(Emoticons.KEY));
            assertTrue(state, Settings.hookErrors.isEmpty());
        }
    }

    @Test public void aFailureIsRecordedAndMessengerKeepsItsLookup() {
        Settings.preferences.edit().putBoolean(Emoticons.KEY, true).commit();
        Settings.installed = null;
        assertFalse(Emoticons.keepAsText());
        assertNotNull(Settings.hookErrors.get(Emoticons.KEY));
    }
}
