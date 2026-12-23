package app.morphed.extension.twitch.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.HashSet;
import java.util.Set;

/** The Interface and Behaviour pages: a switch for each change, all off until switched on; their Settings rows count them. */
public class SwitchesPagesTest {
    @Test
    public void everyChangeHasOneRowOnOnePage() {
        Set<String> keys = new HashSet<>();
        for (SwitchesPage page : new SwitchesPage[]{InterfacePage.PAGE, BehaviourPage.PAGE}) {
            for (String[] row : page.rows) {
                assertTrue("one row each: " + row[0], keys.add(row[0]));
                assertFalse(row[1].isEmpty());
                assertTrue("says what it does: " + row[0], row.length == 3 && row[2].endsWith("."));
            }
        }
        Set<String> all = new HashSet<>(PatchSettings.INTERFACE);
        all.addAll(PatchSettings.BEHAVIOUR);
        assertEquals(all, keys);
        assertEquals(PatchSettings.INTERFACE.size(), InterfacePage.PAGE.rows.length);
    }

    @Test
    public void offUntilSwitchedOnAndCountedOnItsOwnPage() {
        PatchSettings.setForTest(true, false);
        try {
            for (String key : PatchSettings.INTERFACE) assertFalse(key, PatchSettings.get(key));
            for (String key : PatchSettings.BEHAVIOUR) assertFalse(key, PatchSettings.get(key));
            assertEquals("All off", InterfacePage.summary());
            assertEquals("All off", BehaviourPage.summary());
            PatchSettings.set(PatchSettings.OPEN_FOLLOWING, true);
            PatchSettings.set(PatchSettings.HIDE_CHAT_TOP, true);
            assertTrue(PatchSettings.get(PatchSettings.OPEN_FOLLOWING));
            assertEquals("1 of 5 on", InterfacePage.summary());
            assertEquals("1 of 2 on", BehaviourPage.summary());
            PatchSettings.set(PatchSettings.OPEN_FOLLOWING, false);
            assertFalse(PatchSettings.get(PatchSettings.OPEN_FOLLOWING));
            assertEquals("1 of 5 on", InterfacePage.summary());
            assertEquals("All off", BehaviourPage.summary());
        } finally {
            PatchSettings.setForTest(true, false);
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void anUnknownSwitchIsRefused() {
        PatchSettings.get("hide_everything");
    }
}
