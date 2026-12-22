package app.tweakbox.extension.reddit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class OwnProfileListsTest {

    @Test public void dockListsKeepBackAndProfileTabsNeverDuplicateIt() {
        for (boolean nativeSkip : new boolean[]{false, true}) {
            assertFalse(OwnProfileLists.hideToolbar(true, true, nativeSkip));
            assertFalse(OwnProfileLists.hideToolbar(true, false, nativeSkip));
            assertTrue(OwnProfileLists.hideToolbar(false, true, nativeSkip));
            assertEquals(nativeSkip, OwnProfileLists.hideToolbar(false, false, nativeSkip));
        }
        for (String list : Arrays.asList("Hidden", "Upvoted", "Downvoted")) {
            assertEquals(list.toUpperCase(java.util.Locale.ROOT),
                    OwnProfileLists.sortForPane(DockShortcuts.pinnedPane(list)));
        }
        assertEquals("profile_history", DockShortcuts.pinnedPane("History"));
        assertNull(DockShortcuts.pinnedPane("Saved"));
    }

    @After
    public void tearDown() {
        OwnProfileLists.clearBindingsForTest();
    }

    @Test
    public void sortForPaneMapsCustomPanesAndRejectsOthers() {
        assertEquals("HIDDEN", OwnProfileLists.sortForPane(OwnProfileLists.PANE_HIDDEN));
        assertEquals("UPVOTED", OwnProfileLists.sortForPane(OwnProfileLists.PANE_UPVOTED));
        assertEquals("DOWNVOTED", OwnProfileLists.sortForPane(OwnProfileLists.PANE_DOWNVOTED));

        assertNull(OwnProfileLists.sortForPane("profile_history"));
        assertNull(OwnProfileLists.sortForPane("profile_posts"));
        assertNull(OwnProfileLists.sortForPane("profile_about"));
        assertNull(OwnProfileLists.sortForPane(""));
        assertNull(OwnProfileLists.sortForPane(null));
    }

    @Test
    public void sortProvidersStayIsolatedAcrossCoexistingInstances() {
        final Object nativeHistory = new Object();
        final Object hidden = new Object();
        final Object upvoted = new Object();
        final Object downvoted = new Object();

        OwnProfileLists.bindSortProviderWithSort(nativeHistory, null);
        OwnProfileLists.bindSortProviderWithSort(hidden, "HIDDEN");
        OwnProfileLists.bindSortProviderWithSort(upvoted, "UPVOTED");
        OwnProfileLists.bindSortProviderWithSort(downvoted, "DOWNVOTED");

        assertNull(OwnProfileLists.sortOfProvider(nativeHistory));
        assertNull(OwnProfileLists.overrideSortState(nativeHistory));
        assertEquals("HIDDEN", OwnProfileLists.sortOfProvider(hidden));
        assertEquals("UPVOTED", OwnProfileLists.sortOfProvider(upvoted));
        assertEquals("DOWNVOTED", OwnProfileLists.sortOfProvider(downvoted));
        assertNull(OwnProfileLists.sortOfProvider(new Object()));
        assertNull(OwnProfileLists.sortOfProvider(null));
    }

    @Test
    public void dataSourcesDistinguishPinnedTabsFromNativeHistory() {
        final Object nativeHistory = new Object();
        final Object hidden = new Object();
        final Object upvoted = new Object();
        final Object downvoted = new Object();

        OwnProfileLists.bindDataSourceWithSort(nativeHistory, null);
        OwnProfileLists.bindDataSourceWithSort(hidden, "HIDDEN");
        OwnProfileLists.bindDataSourceWithSort(upvoted, "UPVOTED");
        OwnProfileLists.bindDataSourceWithSort(downvoted, "DOWNVOTED");

        assertFalse(OwnProfileLists.isPinnedDataSource(nativeHistory));
        assertFalse(OwnProfileLists.isPinnedDataSource(new Object()));
        assertFalse(OwnProfileLists.isPinnedDataSource(null));

        assertTrue(OwnProfileLists.isPinnedDataSource(hidden));
        assertTrue(OwnProfileLists.isPinnedDataSource(upvoted));
        assertTrue(OwnProfileLists.isPinnedDataSource(downvoted));
    }

    @Test
    public void parseOrderHandlesDefaultsCustomDuplicatesAndUnknowns() {
        final List<String> expectedDefault = Arrays.asList(
                PersonalLists.SAVED,
                PersonalLists.HISTORY,
                PersonalLists.HIDDEN,
                PersonalLists.UPVOTED,
                PersonalLists.DOWNVOTED
        );
        assertEquals(expectedDefault, PersonalListOptions.parseOrder(null));
        assertEquals(expectedDefault, PersonalListOptions.parseOrder(""));

        final List<String> custom = Arrays.asList(
                PersonalLists.DOWNVOTED,
                PersonalLists.SAVED,
                PersonalLists.UPVOTED,
                PersonalLists.HISTORY,
                PersonalLists.HIDDEN
        );
        assertEquals(custom, PersonalListOptions.parseOrder(
                "downvoted_index,saved_index,upvoted_index,history_index,hidden_index"));

        assertEquals(Arrays.asList(
                PersonalLists.UPVOTED,
                PersonalLists.HIDDEN,
                PersonalLists.SAVED,
                PersonalLists.HISTORY,
                PersonalLists.DOWNVOTED
        ), PersonalListOptions.parseOrder("upvoted_index,bogus,upvoted_index, hidden_index ,"));
    }

    @Test
    public void serializeOrderRoundTripsAndNormalizes() {
        final List<String> custom = Arrays.asList(
                PersonalLists.UPVOTED,
                PersonalLists.HISTORY,
                PersonalLists.DOWNVOTED,
                PersonalLists.SAVED,
                PersonalLists.HIDDEN
        );
        final String serialized = PersonalListOptions.serializeOrder(custom);
        assertEquals("upvoted_index,history_index,downvoted_index,saved_index,hidden_index", serialized);
        assertEquals(custom, PersonalListOptions.parseOrder(serialized));

        assertEquals(
                "downvoted_index,saved_index,history_index,hidden_index,upvoted_index",
                PersonalListOptions.serializeOrder(Arrays.asList(
                        PersonalLists.DOWNVOTED,
                        "unknown_key",
                        PersonalLists.DOWNVOTED,
                        null
                ))
        );
    }

    @Test
    public void profileTabKeysPreservesRelativeOrderAndFiltersOutSearchOnlyLists() {
        assertEquals(Collections.emptyList(), OwnProfileLists.profileTabKeys(null));
        assertEquals(Collections.emptyList(), OwnProfileLists.profileTabKeys(Collections.emptyList()));
        assertEquals(
                Arrays.asList(OwnProfileLists.KEY_DOWNVOTED, OwnProfileLists.KEY_UPVOTED, OwnProfileLists.KEY_HIDDEN),
                OwnProfileLists.profileTabKeys(Arrays.asList(
                        PersonalLists.SAVED,
                        OwnProfileLists.KEY_DOWNVOTED,
                        PersonalLists.HISTORY,
                        OwnProfileLists.KEY_UPVOTED,
                        OwnProfileLists.KEY_DOWNVOTED,
                        "unknown",
                        OwnProfileLists.KEY_HIDDEN
                ))
        );
        assertEquals(
                Arrays.asList(OwnProfileLists.KEY_UPVOTED, OwnProfileLists.KEY_HIDDEN),
                OwnProfileLists.profileTabKeys(Arrays.asList(
                        PersonalLists.HISTORY,
                        OwnProfileLists.KEY_UPVOTED,
                        PersonalLists.SAVED,
                        OwnProfileLists.KEY_HIDDEN
                ))
        );
    }

    @Test
    public void historyIsAddedOnlyWhereRedditLeftItOut() {
        List<String> tabs = new java.util.ArrayList<>(Arrays.asList("profile_post", "profile_saved_posts", "profile_about"));
        assertFalse("off stays as Reddit made it", OwnProfileLists.addHistory(tabs, t -> t, false, () -> "profile_history"));
        assertEquals(3, tabs.size());
        assertFalse(OwnProfileLists.addHistory(tabs, t -> t, true, () -> "profile_history"));
        assertEquals(Arrays.asList("profile_post", "profile_saved_posts", "profile_history", "profile_about"), tabs);
        assertTrue("Reddit's own is never doubled",
                OwnProfileLists.addHistory(tabs, t -> t, true, () -> "profile_history"));
        assertEquals(4, tabs.size());
        // Without the hook the tab is unavailable, and the profile stays usable.
        List<String> bare = new java.util.ArrayList<>(Arrays.asList("profile_post", "profile_about"));
        assertFalse(OwnProfileLists.addHistory(bare, t -> t, true, () -> null));
        assertEquals(2, bare.size());
    }

    @Test
    public void filterHiddenRemovesConfiguredTabsWithoutEmptyingList() {
        List<String> tabs = new java.util.ArrayList<>(Arrays.asList(
                "profile_post", "profile_comment", "profile_about"));
        java.util.Set<String> hidden = new java.util.LinkedHashSet<>(Arrays.asList("comments"));
        assertTrue(OwnProfileLists.filterHidden(tabs, hidden, ProfileTabOrder::profileKey));
        assertEquals(Arrays.asList("profile_post", "profile_about"), tabs);

        // Refuses to empty the list when all remaining tabs are hidden.
        java.util.Set<String> hideAll = new java.util.LinkedHashSet<>(Arrays.asList("posts", "about"));
        assertFalse(OwnProfileLists.filterHidden(tabs, hideAll, ProfileTabOrder::profileKey));
        assertEquals(Arrays.asList("profile_post", "profile_about"), tabs);
    }
}
