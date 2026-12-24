package app.tweakbox.extension.reddit;

import org.junit.Test;

import java.util.ArrayList;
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

    @Test public void shortcutTabsRoundTripAndRespectMaxShownCap() {
        List<DockSettings.Tab> parsed = DockSettings.parse(
                "Home:1,Settings:1,Search:1,History:1,Chat:1,Profile:1,Drafts:1,CustomFeeds:0");
        List<DockSettings.Tab> normalized = DockSettings.normalize(parsed);
        assertEquals(DockSettings.TABS.size(), normalized.size());

        List<String> enabled = new ArrayList<>();
        for (DockSettings.Tab tab : normalized) {
            if (tab.on) enabled.add(tab.name);
        }
        assertEquals(Arrays.asList("Home", "Settings", "Search", "History", "Chat", "Profile"), enabled);
        assertFalse(DockSettings.find(normalized, "Drafts").on);
        assertFalse(DockSettings.find(normalized, "CustomFeeds").on);
        assertFalse(DockSettings.find(normalized, "Popular").on);
        assertFalse(DockSettings.find(normalized, "Latest").on);
        assertFalse(DockSettings.find(normalized, "News").on);
        assertFalse(DockSettings.find(normalized, "Explore").on);
    }

    @Test public void alwaysKeepOneRouteEvenWhenRestoringAFullBar() {
        List<DockSettings.Tab> tabs = DockSettings.normalize(DockSettings.parse(
                "Chat:1,Post:1,News:1,History:1,Search:1,Home:1,Profile:0"));
        DockSettings.Tab profile = DockSettings.find(tabs, "Profile");
        DockSettings.Tab settings = DockSettings.find(tabs, "Settings");
        assertTrue(profile.on);
        assertTrue(DockSettings.lastRoute(tabs, profile));
        assertFalse(DockSettings.find(tabs, "Search").on);
        assertTrue(DockSettings.find(tabs, "Home").on);
        settings.on = true;
        assertFalse(DockSettings.lastRoute(tabs, profile));
        profile.on = false;
        assertTrue(DockSettings.lastRoute(tabs, settings));
        assertFalse(DockSettings.find(DockSettings.normalize(tabs), "Profile").on);
        assertFalse(DockSettings.lastRoute(tabs, DockSettings.find(tabs, "Chat")));
    }

    @Test public void everyTabHasDisplayMetadataAndShortcutsHaveIconAndAction() {
        List<String> expectedShortcuts = Arrays.asList(
                "Settings", "Search", "Popular", "Latest", "News", "Explore",
                "Saved", "History", "Hidden", "Upvoted", "Downvoted", "CustomFeeds", "Drafts");
        assertEquals(8 + expectedShortcuts.size(), DockSettings.TABS.size());

        for (String name : DockSettings.TABS) {
            DockShortcuts.TabMeta meta = DockShortcuts.meta(name);
            assertNotNull("Missing metadata for " + name, meta);
            assertNotNull("Missing fallback label for " + name, meta.fallbackLabel);
            assertFalse("Blank fallback label for " + name, meta.fallbackLabel.isEmpty());
            assertNotNull("Missing drawable for " + name, meta.drawable);
            assertFalse("Blank drawable for " + name, meta.drawable.isEmpty());

            DockShortcuts.Shortcut shortcut = DockShortcuts.shortcut(name);
            if (expectedShortcuts.contains(name)) {
                assertNotNull("Missing shortcut spec for " + name, shortcut);
                assertNotNull("Missing IconEnum for " + name, shortcut.iconEnum);
                assertFalse("Blank IconEnum for " + name, shortcut.iconEnum.isEmpty());
                if ("Search".equals(name)) {
                    assertTrue(shortcut.search);
                    assertNull(shortcut.screen);
                } else {
                    assertFalse(shortcut.search);
                    assertNotNull("Missing screen spec for " + name, shortcut.screen);
                    assertFalse(shortcut.screen.className.isEmpty());
                    assertTrue(shortcut.screen.candidateCount() > 0);
                }
            } else {
                assertNull("Native tab should not be a shortcut: " + name, shortcut);
            }
        }
    }

    @Test public void shortcutRegistryMapsDistinctModelsIndependently() {
        Object unknown = new Object();
        assertNull(DockTabs.shortcutName(unknown));

        Object settingsModel = new Object();
        Object searchModel = new Object();
        DockTabs.registerShortcut(settingsModel, "Settings");
        DockTabs.registerShortcut(searchModel, "Search");

        assertTrue(DockTabs.hasShortcuts());
        assertEquals("Settings", DockTabs.shortcutName(settingsModel));
        assertEquals("Search", DockTabs.shortcutName(searchModel));
        assertNull(DockTabs.shortcutName(unknown));
        assertNull(DockTabs.shortcutName(null));
        assertNull(DockTabs.shortcutName("different-type"));
    }

    @Test public void shortcutRegistrySurvivesEqualReplacementAfterGc() {
        final class ValueModel {
            final String id;
            ValueModel(String id) { this.id = id; }
            @Override public boolean equals(Object o) {
                return o instanceof ValueModel && id.equals(((ValueModel) o).id);
            }
            @Override public int hashCode() { return id.hashCode(); }
        }
        ValueModel transientCopy = new ValueModel("History");
        ValueModel liveCopy = new ValueModel("History");
        DockTabs.registerShortcut(transientCopy, "History");
        DockTabs.registerShortcut(liveCopy, "History");
        transientCopy = null;
        System.gc();
        assertEquals("History", DockTabs.shortcutName(liveCopy));
    }

    private enum Tab { Home, Chat, UnifiedInbox }

    @Test public void theChatListMovesToTheChatTab() {
        assertSame(Tab.Chat, Dock.named(Tab.UnifiedInbox, "Chat"));
        assertSame(Tab.UnifiedInbox, Dock.named(Tab.UnifiedInbox, "Missing"));
        // Without our Chat tab Reddit's own answer stays.
        assertSame(Tab.UnifiedInbox, Dock.chatTab(Tab.UnifiedInbox));
        assertSame(Tab.UnifiedInbox, Dock.nestedChatTab(Tab.UnifiedInbox));
    }
}
