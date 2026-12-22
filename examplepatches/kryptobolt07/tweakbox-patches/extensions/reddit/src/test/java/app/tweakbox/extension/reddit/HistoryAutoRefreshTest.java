package app.tweakbox.extension.reddit;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class HistoryAutoRefreshTest {
    private enum FakeFeedType {
        HISTORY,
        HOME,
        SUBREDDIT
    }

    private enum FakeSortType {
        RECENT,
        UPVOTED,
        DOWNVOTED,
        HIDDEN
    }

    @Before
    public void setUp() {
        HistoryAutoRefresh.reset();
        OwnProfileLists.clearBindingsForTest();
        HistoryAutoRefresh.setEnabledForTest(Boolean.TRUE);
    }

    @After
    public void tearDown() {
        HistoryAutoRefresh.reset();
        OwnProfileLists.clearBindingsForTest();
        HistoryAutoRefresh.setEnabledForTest(null);
    }

    @Test
    public void refreshesOnceAfterVisitThenSkipsRepeatShow() {
        final Object vm = new Object();
        final Object nativeSortProvider = new Object();

        // Initial load seeds the viewModel without triggering a refresh.
        assertFalse(HistoryAutoRefresh.shouldRefresh(
                vm, nativeSortProvider, FakeFeedType.HISTORY, "RECENT", false));
        assertFalse(HistoryAutoRefresh.shouldRefresh(
                vm, nativeSortProvider, FakeFeedType.HISTORY, "RECENT", true));

        // Confirmed visit triggers exactly one refresh on next show.
        HistoryAutoRefresh.recordVisit();
        assertTrue(HistoryAutoRefresh.shouldRefresh(
                vm, nativeSortProvider, FakeFeedType.HISTORY, "RECENT", true));
        assertFalse(HistoryAutoRefresh.shouldRefresh(
                vm, nativeSortProvider, FakeFeedType.HISTORY, "RECENT", true));
    }

    @Test
    public void reopeningAPostRedditAlreadyMarkedCountsAgain() {
        // The viewer only marks posts that are not read yet; answering "not read" lets History move one to the top.
        assertFalse(HistoryAutoRefresh.alreadyRead(true));
        assertFalse(HistoryAutoRefresh.alreadyRead(false));
        HistoryAutoRefresh.setEnabledForTest(Boolean.FALSE);
        assertTrue("off leaves Reddit's own check alone", HistoryAutoRefresh.alreadyRead(true));
    }

    @Test
    public void refreshesOffscreenPreComposedTabWhenVisitOccurredAfterLoad() {
        final Object dataSource = new Object();
        final Object vm = new Object();
        final Object nativeSortProvider = new Object();

        // History page 1 loaded offscreen while user was on Saved.
        HistoryAutoRefresh.markLoaded(dataSource, FakeSortType.RECENT);
        // User opens a post from Saved before ever switching to History.
        HistoryAutoRefresh.recordVisit();

        // First visible check on History has no prior SEEN entry, so baseline comes from markLoaded.
        assertTrue(HistoryAutoRefresh.shouldRefresh(
                vm, nativeSortProvider, FakeFeedType.HISTORY, "RECENT", true));
        assertFalse(HistoryAutoRefresh.shouldRefresh(
                vm, nativeSortProvider, FakeFeedType.HISTORY, "RECENT", true));
    }

    @Test
    public void offscreenPreComposedTabDoesNotRefreshWithoutNewVisit() {
        final Object dataSource = new Object();
        final Object vm = new Object();
        final Object nativeSortProvider = new Object();

        HistoryAutoRefresh.recordVisit();
        HistoryAutoRefresh.markLoaded(dataSource, FakeSortType.RECENT);

        assertFalse(HistoryAutoRefresh.shouldRefresh(
                vm, nativeSortProvider, FakeFeedType.HISTORY, "RECENT", true));
    }

    @Test
    public void pinnedDataSourceAndNonRecentLoadDoNotAdvanceLoadBaseline() {
        final Object pinnedDataSource = new Object();
        final Object nativeDataSource = new Object();
        final Object vm = new Object();
        final Object nativeSortProvider = new Object();
        OwnProfileLists.bindDataSourceWithSort(pinnedDataSource, "UPVOTED");

        HistoryAutoRefresh.markLoaded(nativeDataSource, FakeSortType.RECENT);
        HistoryAutoRefresh.recordVisit();
        // Neither a pinned tab load nor a non-RECENT sort load should consume the pending visit.
        HistoryAutoRefresh.markLoaded(pinnedDataSource, FakeSortType.RECENT);
        HistoryAutoRefresh.markLoaded(nativeDataSource, FakeSortType.UPVOTED);

        assertTrue(HistoryAutoRefresh.shouldRefresh(
                vm, nativeSortProvider, FakeFeedType.HISTORY, "RECENT", true));
    }

    @Test
    public void initialLoadSeedsSeenAndDoesNotDoubleRefresh() {
        final Object vm = new Object();
        final Object nativeSortProvider = new Object();

        HistoryAutoRefresh.recordVisit();
        assertFalse(HistoryAutoRefresh.shouldRefresh(
                vm, nativeSortProvider, FakeFeedType.HISTORY, "RECENT", false));
        assertFalse(HistoryAutoRefresh.shouldRefresh(
                vm, nativeSortProvider, FakeFeedType.HISTORY, "RECENT", true));
    }

    @Test
    public void pinnedTabNeverRefreshesEvenAfterVisit() {
        final Object vm = new Object();
        final Object pinnedSortProvider = new Object();
        OwnProfileLists.bindSortProviderWithSort(pinnedSortProvider, "UPVOTED");

        assertFalse(HistoryAutoRefresh.shouldRefresh(
                vm, pinnedSortProvider, FakeFeedType.HISTORY, "RECENT", false));
        HistoryAutoRefresh.recordVisit();
        assertFalse(HistoryAutoRefresh.shouldRefresh(
                vm, pinnedSortProvider, FakeFeedType.HISTORY, "RECENT", true));
    }

    @Test
    public void nonRecentSortNeverRefreshes() {
        final Object vm = new Object();
        final Object nativeSortProvider = new Object();

        assertFalse(HistoryAutoRefresh.shouldRefresh(
                vm, nativeSortProvider, FakeFeedType.HISTORY, "UPVOTED", false));
        HistoryAutoRefresh.recordVisit();
        assertFalse(HistoryAutoRefresh.shouldRefresh(
                vm, nativeSortProvider, FakeFeedType.HISTORY, "UPVOTED", true));
        assertFalse(HistoryAutoRefresh.shouldRefresh(
                vm, nativeSortProvider, FakeFeedType.HISTORY, "DOWNVOTED", true));
        assertFalse(HistoryAutoRefresh.shouldRefresh(
                vm, nativeSortProvider, FakeFeedType.HISTORY, "HIDDEN", true));
        assertFalse(HistoryAutoRefresh.shouldRefresh(
                vm, nativeSortProvider, FakeFeedType.HISTORY, null, true));
    }

    @Test
    public void nonHistoryFeedTypeNeverRefreshes() {
        final Object vm = new Object();
        final Object nativeSortProvider = new Object();

        HistoryAutoRefresh.recordVisit();
        assertFalse(HistoryAutoRefresh.shouldRefresh(
                vm, nativeSortProvider, FakeFeedType.HOME, "RECENT", true));
        assertFalse(HistoryAutoRefresh.shouldRefresh(
                vm, nativeSortProvider, FakeFeedType.SUBREDDIT, "RECENT", true));
        assertFalse(HistoryAutoRefresh.shouldRefresh(
                vm, nativeSortProvider, null, "RECENT", true));
        assertFalse(HistoryAutoRefresh.shouldRefresh(
                null, nativeSortProvider, FakeFeedType.HISTORY, "RECENT", true));
    }

    @Test
    public void disabledToggleIgnoresVisitsLoadsAndRefreshes() {
        final Object dataSource = new Object();
        final Object vm = new Object();
        final Object nativeSortProvider = new Object();

        HistoryAutoRefresh.setEnabledForTest(Boolean.FALSE);
        HistoryAutoRefresh.markLoaded(dataSource, FakeSortType.RECENT);
        HistoryAutoRefresh.recordVisit();
        assertFalse(HistoryAutoRefresh.shouldRefresh(
                vm, nativeSortProvider, FakeFeedType.HISTORY, "RECENT", true));

        // Re-enabling must not replay visits recorded while disabled.
        HistoryAutoRefresh.setEnabledForTest(Boolean.TRUE);
        assertFalse(HistoryAutoRefresh.shouldRefresh(
                vm, nativeSortProvider, FakeFeedType.HISTORY, "RECENT", true));
    }

    @Test
    public void resetClearsVisitSequenceLoadBaselineAndSeenState() {
        final Object dataSource = new Object();
        final Object vm = new Object();
        final Object nativeSortProvider = new Object();

        HistoryAutoRefresh.markLoaded(dataSource, FakeSortType.RECENT);
        HistoryAutoRefresh.recordVisit();
        HistoryAutoRefresh.reset();

        assertFalse(HistoryAutoRefresh.shouldRefresh(
                vm, nativeSortProvider, FakeFeedType.HISTORY, "RECENT", true));
    }
}
