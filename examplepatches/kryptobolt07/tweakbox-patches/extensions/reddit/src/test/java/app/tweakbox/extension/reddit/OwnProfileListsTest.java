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
}
