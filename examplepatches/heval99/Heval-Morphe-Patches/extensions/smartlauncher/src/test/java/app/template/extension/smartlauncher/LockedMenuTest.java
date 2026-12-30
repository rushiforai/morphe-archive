package app.template.extension.smartlauncher;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import app.template.extension.hevalcontrols.SettingsOn;

/** The placeholders are not patched here and throw, which is the failure the class has to answer with "locked". */
public class LockedMenuTest {
    private static final LockedMenu.Rows ONLY_DETAILS = new LockedMenu.Rows() {
        @Override
        public boolean isAllowed(Object row) {
            return "details".equals(row);
        }
    };

    @After
    public void reset() {
        SettingsOn.reset();
    }

    @Test
    public void anUnlockedHomeScreenNeverAsks() {
        SettingsOn.start(null, null, LockedMenu.ID);
        assertFalse(LockedMenu.staysLocked(false, new Object()));
    }

    @Test
    public void staysStockWithTheSwitchOff() {
        SettingsOn.start(null, null, "smartlauncher.other");
        assertTrue(LockedMenu.staysLocked(true, new Object()));
        assertNull(LockedMenu.keep(this, Collections.singletonList("details")));
    }

    @Test
    public void aFailureStaysLockedAndKeepsTheStockEmptyList() {
        SettingsOn.start(null, null, LockedMenu.ID);
        assertTrue(LockedMenu.staysLocked(true, new Object()));
        assertNull(LockedMenu.keep(this, Collections.singletonList("details")));
        assertNull(LockedMenu.keep(this, null));
    }

    @Test
    public void keepsOnlyTheAllowedRowsInOrder() {
        assertEquals(Collections.singletonList("details"),
                LockedMenu.filter(Arrays.asList("rename", null, "details", "remove"), ONLY_DETAILS));
        assertEquals(Arrays.asList("details", "details"),
                LockedMenu.filter(Arrays.asList("details", "hide", "details"), ONLY_DETAILS));
        assertTrue(LockedMenu.filter(Collections.emptyList(), ONLY_DETAILS).isEmpty());
    }

    @Test
    public void aMenuWithoutRowsShowsItsTitleIconsAsRows() {
        Object home = new Object();
        List<Object> shown = listOf("details");
        assertEquals(shown, LockedMenu.orLast(home, shown));
        assertEquals(Collections.singletonList("details"), LockedMenu.orLast(home, listOf()));
        // The app fills the rows again when the icon changes while its menu is open.
        assertEquals(Collections.singletonList("details"), LockedMenu.orLast(home, listOf()));
        // Rows of its own stay as they are, and another menu never gets this one's.
        assertEquals(1, shown.size());
        assertEquals(Arrays.asList("rate", "uninstall"), LockedMenu.orLast(home, listOf("rate", "uninstall")));
        assertTrue(LockedMenu.orLast(new Object(), listOf()).isEmpty());
    }

    private static List<Object> listOf(Object... rows) {
        return new ArrayList<>(Arrays.asList(rows));
    }
}
