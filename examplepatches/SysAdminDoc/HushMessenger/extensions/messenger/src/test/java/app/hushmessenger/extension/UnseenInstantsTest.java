package app.hushmessenger.extension;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLog;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36)
public class UnseenInstantsTest {
    private Set<String> installed;

    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        Settings.activeAt.clear();
        Settings.hookErrors.clear();
        installed = Settings.installed;
        Set<String> with = new HashSet<>(installed);
        with.add(UnseenInstants.KEY);
        Settings.installed = with;
        ShadowLog.clear();
    }

    @After public void restore() {
        Settings.installed = installed;
    }

    @Test public void theSeenJobGetsNoInstantsWhileStoriesAreViewedAnonymously() {
        List<String> ids = Arrays.asList("1234567890123456", "6543210987654321");
        assertSame("off, Messenger sends its seen", ids, UnseenInstants.toMark(ids));
        assertEquals(0, Settings.lastActive(UnseenInstants.KEY));

        Settings.preferences.edit().putBoolean(UnseenInstants.KEY, true).commit();
        List<?> sent = UnseenInstants.toMark(ids);
        assertTrue("on, the job has nothing to send", sent.isEmpty());
        assertEquals("Messenger's own list is left as it was", 2, ids.size());
        assertTrue(Settings.lastActive(UnseenInstants.KEY) > 0);
        assertTrue(ShadowLog.getLogsForTag("HushMessenger").stream()
            .anyMatch(item -> item.msg.equals("Instants: kept the seen back for 2")));
    }

    @Test public void pausedOrNothingToSendLeavesTheJobAlone() {
        Settings.preferences.edit().putBoolean(UnseenInstants.KEY, true).putBoolean("paused", true).commit();
        List<String> ids = Collections.singletonList("1234567890123456");
        assertSame(ids, UnseenInstants.toMark(ids));

        Settings.preferences.edit().putBoolean("paused", false).commit();
        List<String> none = Collections.emptyList();
        assertSame(none, UnseenInstants.toMark(none));
        assertNull(UnseenInstants.toMark(null));
        assertEquals("an empty job holds nothing back", 0, Settings.lastActive(UnseenInstants.KEY));
        assertTrue(Settings.hookErrors.isEmpty());
    }
}
