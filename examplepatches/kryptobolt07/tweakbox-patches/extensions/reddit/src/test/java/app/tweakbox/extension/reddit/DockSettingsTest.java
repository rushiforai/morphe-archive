package app.tweakbox.extension.reddit;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class DockSettingsTest {
    @Test public void savedLayoutKeepsOrderAndSwitchesAndDropsUnknownTabs() {
        List<DockSettings.Tab> tabs = DockSettings.parse("Home:1,Post:1,Chat:1,Mystery:1,Games:0,Chat:0,broken");
        assertEquals(4, tabs.size());
        assertEquals("Chat", tabs.get(2).name);
        assertTrue(tabs.get(2).on);
        assertEquals("Games", tabs.get(3).name);
        assertFalse(tabs.get(3).on);
    }

    @Test public void defaultsFollowRedditsBarWithEveryTabOn() {
        List<String> before = DockSettings.reddit;
        try {
            DockSettings.reddit = Arrays.asList("Home", "Post", "UnifiedInbox", "Profile");
            List<DockSettings.Tab> tabs = DockSettings.defaults();
            assertEquals(4, tabs.size());
            assertEquals("UnifiedInbox", tabs.get(2).name);
            for (DockSettings.Tab tab : tabs) assertTrue(tab.on);
        } finally {
            DockSettings.reddit = before;
        }
    }
}
