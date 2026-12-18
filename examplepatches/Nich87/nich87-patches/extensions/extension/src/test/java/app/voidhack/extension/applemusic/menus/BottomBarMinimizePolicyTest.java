package app.voidhack.extension.applemusic.menus;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static app.voidhack.extension.applemusic.menus.BottomBarMinimizePolicy.State.EXPANDED;
import static app.voidhack.extension.applemusic.menus.BottomBarMinimizePolicy.State.MINIMIZED;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class BottomBarMinimizePolicyTest {
    private enum Tab { HOME, LIBRARY, SEARCH }
    private final List<Runnable> posted = new ArrayList<>();
    private final BottomBarMinimizePolicy<Tab> bar = new BottomBarMinimizePolicy<>(posted::add);

    @Before public void showPlayer() {
        bar.updateTabs(Tab.HOME, null, Tab.SEARCH);
        bar.setMiniPlayerVisible(true);
    }

    @Test public void aReversalSettlesOnlyTheRemainingDistance() {
        int full = BottomBarMinimizePolicy.settleDuration(-2000, 0f);
        assertEquals(full, BottomBarMinimizePolicy.settleDuration(2000, 1f));
        int quarter = BottomBarMinimizePolicy.settleDuration(-500, 0.75f);
        assertEquals(quarter, BottomBarMinimizePolicy.settleDuration(500, 0.25f));
        assertTrue(quarter > 0 && quarter <= 200 && quarter < full);
        assertTrue(BottomBarMinimizePolicy.settleDuration(80, 0.04f) < 100);
        assertEquals(0, BottomBarMinimizePolicy.settleDuration(0, 0.5f));
    }

    @Test public void compactPresentationMatchesTheMeasuredArtworkTravelWithoutOvershooting() {
        int duration = BottomBarMinimizePolicy.settleDuration(-2000, 0f);
        assertEquals(0.50f, BottomBarMinimizePolicy.settleProgress(100f / duration), 0.05f);
        assertEquals(0.65f, BottomBarMinimizePolicy.settleProgress(120f / duration), 0.03f);
        assertEquals(0.90f, BottomBarMinimizePolicy.settleProgress(200f / duration), 0.03f);
        assertEquals(0.90f, BottomBarMinimizePolicy.settleProgress(220f / duration), 0.03f);
        float previous = BottomBarMinimizePolicy.settleProgress(0f);
        assertEquals(0f, previous, 0f);
        for (int ms = 1; ms <= duration; ms++) {
            float progress = BottomBarMinimizePolicy.settleProgress((float) ms / duration);
            assertTrue(progress > previous && progress <= 1f);
            previous = progress;
        }
        assertEquals(1f, previous, 0f);
    }

    @Test public void onlyNetDownwardTravelAwayFromTheTopCounts() {
        bar.onScroll(100f, true);
        bar.onScroll(27.5f, false);
        bar.onScroll(-4f, false);
        bar.onScroll(24f, false);
        assertEquals(EXPANDED, bar.state());
        bar.onScroll(0.5f, false);
        assertEquals(MINIMIZED, bar.state());
    }

    @Test public void pausesAndSmallReversalsKeepTheCompactRow() {
        bar.onScroll(200f, false);
        for (int i = 0; i < 4; i++) {
            bar.onScroll(-20f, false);
            bar.onScroll(21f, false);
        }
        bar.onScroll(0f, false);
        assertEquals(MINIMIZED, bar.state());
    }

    @Test public void openingDetailsKeepsTheCompactRowButRestartsUpwardTravel() {
        bar.onScroll(60f, false);
        bar.onScroll(-25f, false);
        bar.onScrollSourceHidden();
        bar.onScroll(-7f, false);
        assertEquals(MINIMIZED, bar.state());
        bar.onScroll(-25f, false);
        assertEquals(EXPANDED, bar.state());
    }

    @Test public void sustainedUpwardTravelExpandsAwayFromTheTop() {
        bar.onScroll(100f, false);
        bar.onScroll(-31f, false);
        assertEquals(MINIMIZED, bar.state());
        bar.onScroll(-1f, false);
        assertEquals(EXPANDED, bar.state());
    }

    @Test public void settlingAtTheTopAlwaysExpands() {
        bar.onScroll(80f, false);
        bar.onScroll(0f, true);
        assertEquals(EXPANDED, bar.state());
    }

    @Test public void changingTabsClearsPartialTravelButRedrawingDoesNot() {
        bar.onScroll(47f, false);
        bar.updateTabs(Tab.LIBRARY, null, Tab.SEARCH);
        bar.onScroll(1f, false);
        assertEquals(EXPANDED, bar.state());
        assertFalse(bar.updateTabs(Tab.LIBRARY, null, Tab.SEARCH));
        bar.onScroll(47f, false);
        assertEquals(MINIMIZED, bar.state());
        bar.updateTabs(Tab.HOME, null, Tab.SEARCH);
        assertEquals(EXPANDED, bar.state());
        assertSame(Tab.HOME, bar.leftTab());
    }

    @Test public void openingTheSheetResetsTravelAndIgnoresListMotion() {
        bar.onScroll(40f, false);
        bar.setSheetCollapsed(false);
        assertEquals(EXPANDED, bar.state());
        bar.onScroll(90f, false);
        bar.setSheetCollapsed(true);
        bar.onScroll(47f, false);
        assertEquals(EXPANDED, bar.state());
        bar.onScroll(1f, false);
        assertEquals(MINIMIZED, bar.state());
    }

    @Test public void dismissingThePlayerReturnsToTheSameMinimizedRow() {
        bar.onScroll(60f, false);
        bar.onScroll(-25f, false);
        bar.setSheetCollapsed(false);
        bar.setMiniPlayerVisible(false);
        bar.onScroll(-90f, true);
        assertFalse(bar.canMinimize());
        bar.setSheetCollapsed(true);
        bar.setMiniPlayerVisible(true);
        bar.onScroll(-10f, false);
        assertEquals(MINIMIZED, bar.state());
        bar.onScroll(-22f, false);
        assertEquals(EXPANDED, bar.state());
    }

    @Test public void restoringTabsDoesNotRestartTheCollapsedPlayerBackground() {
        assertTrue(bar.shouldPauseBackground(0f, false));
        bar.onScroll(60f, false);
        assertEquals(MINIMIZED, bar.state());
        assertTrue(bar.shouldPauseBackground(0f, true));
        bar.onScroll(-40f, false);
        assertEquals(EXPANDED, bar.state());
        assertTrue(bar.shouldPauseBackground(0f, true));
        bar.updateTabs(Tab.LIBRARY, null, Tab.SEARCH);
        assertTrue(bar.shouldPauseBackground(0f, true));
    }

    @Test public void pauseOnlyWhileThePlayerIsCollapsedAndTheBackgroundTransparent() {
        bar.setSheetCollapsed(false);
        assertFalse(bar.shouldPauseBackground(0f, true));
        bar.setSheetCollapsed(true);
        assertFalse(bar.shouldPauseBackground(0.01f, true));
        assertTrue(bar.shouldPauseBackground(0f, false));
        bar.setMiniPlayerVisible(false);
        assertFalse(bar.shouldPauseBackground(0f, false));
        assertTrue(bar.shouldPauseBackground(0f, true));
        bar.setMiniPlayerVisible(true);
        bar.setEnabled(false);
        assertFalse(bar.shouldPauseBackground(0f, true));
    }

    @Test public void reopeningRunsOnlyTheLatestLyricsTickOnce() {
        List<String> updates = new ArrayList<>();
        assertTrue(bar.deferLyrics(() -> updates.add("old")));
        assertTrue(bar.deferLyrics(() -> updates.add("current")));
        bar.onScroll(60f, false);
        bar.onScroll(-40f, false);
        bar.updateTabs(Tab.LIBRARY, null, Tab.SEARCH);
        assertTrue(updates.isEmpty());
        bar.setSheetCollapsed(false);
        bar.setSheetCollapsed(false);
        assertTrue(updates.isEmpty());
        assertEquals(1, posted.size());
        posted.remove(0).run();
        assertEquals(List.of("current"), updates);
        assertFalse(bar.deferLyrics(() -> updates.add("visible")));
    }

    @Test public void aCancelledDragCanDeferAgainAndDisablingRestoresNativeUpdates() {
        int[] runs = {0};
        Runnable tick = () -> runs[0]++;
        assertTrue(bar.deferLyrics(tick));
        bar.setSheetCollapsed(false);
        posted.remove(0).run();
        assertEquals(1, runs[0]);
        bar.setSheetCollapsed(true);
        assertTrue(bar.deferLyrics(tick));
        bar.setEnabled(false);
        posted.remove(0).run();
        assertEquals(2, runs[0]);
        assertFalse(bar.deferLyrics(tick));
    }

    @Test public void detachedLyricsAreNeverResumedByAnotherPlayer() {
        List<String> updates = new ArrayList<>();
        assertTrue(bar.deferLyrics(() -> updates.add("detached")));
        bar.setSheetCollapsed(false);
        bar.discardLyrics();
        posted.remove(0).run();
        bar.setSheetCollapsed(true);
        bar.setMiniPlayerVisible(false);
        bar.setMiniPlayerVisible(true);
        assertTrue(bar.deferLyrics(() -> updates.add("new")));
        bar.setSheetCollapsed(false);
        posted.remove(0).run();
        assertEquals(List.of("new"), updates);
    }

    @Test public void visibilityFlickerAndCancelledOpenKeepThePendingTick() {
        List<String> updates = new ArrayList<>();
        assertTrue(bar.deferLyrics(() -> updates.add("current")));
        bar.setMiniPlayerVisible(false);
        bar.setMiniPlayerVisible(true);
        assertTrue(posted.isEmpty());
        bar.setSheetCollapsed(false);
        bar.setSheetCollapsed(true);
        posted.remove(0).run();
        assertTrue(updates.isEmpty());
        bar.setSheetCollapsed(false);
        posted.remove(0).run();
        assertEquals(List.of("current"), updates);
    }

    @Test public void nativeUpdateBeforePostedCatchUpPreventsDoubleScheduling() {
        List<String> updates = new ArrayList<>();
        assertTrue(bar.deferLyrics(() -> updates.add("old")));
        bar.setSheetCollapsed(false);
        assertFalse(bar.deferLyrics(() -> updates.add("native")));
        posted.remove(0).run();
        assertTrue(updates.isEmpty());
    }

    @Test public void losingTheQueueRestoresNavigation() {
        bar.onScroll(90f, false);
        bar.setMiniPlayerVisible(false);
        bar.onScroll(90f, false);
        assertEquals(EXPANDED, bar.state());
        bar.setMiniPlayerVisible(true);
        bar.onScroll(1f, false);
        assertEquals(EXPANDED, bar.state());
    }

    @Test public void disablingExpandsAndDiscardsFlings() {
        bar.onScroll(90f, false);
        bar.setEnabled(false);
        bar.onScroll(90f, false);
        assertEquals(EXPANDED, bar.state());
        bar.setEnabled(true);
        bar.onScroll(1f, false);
        assertEquals(EXPANDED, bar.state());
    }

    @Test public void fixedTabSurvivesTabChangesAndFallsBackWhenUnavailable() {
        bar.updateTabs(Tab.HOME, Tab.LIBRARY, Tab.SEARCH);
        assertSame(Tab.LIBRARY, bar.leftTab());
        assertSame(Tab.SEARCH, bar.rightTab());
        bar.updateTabs(Tab.SEARCH, Tab.LIBRARY, Tab.SEARCH);
        assertSame(Tab.LIBRARY, bar.leftTab());
        assertNull(bar.rightTab());
        bar.updateTabs(Tab.SEARCH, null, Tab.SEARCH);
        assertSame(Tab.SEARCH, bar.leftTab());
        assertNull(bar.rightTab());
    }

    @Test public void searchIsNeverDuplicatedOrRestoredWhenHidden() {
        bar.updateTabs(Tab.LIBRARY, Tab.SEARCH, Tab.SEARCH);
        assertSame(Tab.SEARCH, bar.leftTab());
        assertNull(bar.rightTab());
        bar.updateTabs(Tab.LIBRARY, null, null);
        assertSame(Tab.LIBRARY, bar.leftTab());
        assertNull(bar.rightTab());
    }
}
