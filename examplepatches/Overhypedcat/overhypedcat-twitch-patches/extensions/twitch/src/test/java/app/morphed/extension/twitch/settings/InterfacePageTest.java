package app.morphed.extension.twitch.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.HashSet;
import java.util.Set;

/** The Interface page: a switch for each change, all off until switched on; its Settings row counts them. */
public class InterfacePageTest {
    @Test
    public void everyChangeHasOneRow() {
        Set<String> keys = new HashSet<>();
        for (String[] row : InterfacePage.ROWS) {
            assertTrue("one row each: " + row[0], keys.add(row[0]));
            assertFalse(row[1].isEmpty());
            assertTrue("says what it does: " + row[0], row.length == 3 && row[2].endsWith("."));
        }
        assertEquals(new HashSet<>(PatchSettings.INTERFACE), keys);
    }

    @Test
    public void offUntilSwitchedOnAndCounted() {
        PatchSettings.setForTest(true, false);
        try {
            for (String key : PatchSettings.INTERFACE) assertFalse(key, PatchSettings.get(key));
            assertEquals("All off", InterfacePage.summary());
            PatchSettings.set(PatchSettings.OPEN_FOLLOWING, true);
            PatchSettings.set(PatchSettings.HIDE_CHAT_TOP, true);
            assertTrue(PatchSettings.get(PatchSettings.OPEN_FOLLOWING));
            assertEquals("2 of 6 on", InterfacePage.summary());
            PatchSettings.set(PatchSettings.OPEN_FOLLOWING, false);
            assertFalse(PatchSettings.get(PatchSettings.OPEN_FOLLOWING));
            assertEquals("1 of 6 on", InterfacePage.summary());
        } finally {
            PatchSettings.setForTest(true, false);
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void anUnknownSwitchIsRefused() {
        PatchSettings.get("hide_everything");
    }
}
