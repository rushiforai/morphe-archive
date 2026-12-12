package app.voidhack.extension.applemusic.tablet;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SplitControlsPolicyTest {
    @Test
    public void setsAndClearsLyricsImmersiveFlagsMatchingStockAppleMusic() {
        int base = 0x0500; // layout flags without hide-navigation
        int hidden = SplitControlsPolicy.applySystemNavHidden(base, true);
        assertEquals(base | SplitControlsPolicy.FLAG_LYRICS_IMMERSIVE, hidden);

        // Idempotent when already hidden.
        assertEquals(hidden, SplitControlsPolicy.applySystemNavHidden(hidden, true));

        // Restoring clears both HIDE_NAVIGATION and IMMERSIVE_STICKY while preserving other flags.
        int restored = SplitControlsPolicy.applySystemNavHidden(hidden, false);
        assertEquals(base, restored);

        // Idempotent when already visible.
        assertEquals(base, SplitControlsPolicy.applySystemNavHidden(base, false));
    }

    @Test
    public void preservesUnrelatedImmersiveBitWhenNavNotHidden() {
        // Matches PlayerLyricsViewFragment.x2: only clears 0x1002 when HIDE_NAVIGATION bit is set.
        int withOtherSticky = 0x1500;
        assertEquals(withOtherSticky, SplitControlsPolicy.applySystemNavHidden(withOtherSticky, false));
    }

    @Test
    public void selectsLyricsTopInsetFractionByFormFactor() {
        assertEquals(SplitControlsPolicy.NATIVE_TOP_INSET,
                SplitControlsPolicy.lyricsTopInsetFraction(false, 800, 1280), 1e-6f);
        assertEquals(SplitControlsPolicy.TABLET_TOP_INSET,
                SplitControlsPolicy.lyricsTopInsetFraction(true, 600, 720), 1e-6f);
        assertEquals(SplitControlsPolicy.TABLET_TOP_INSET,
                SplitControlsPolicy.lyricsTopInsetFraction(true, 800, 1280), 1e-6f);
        assertEquals(SplitControlsPolicy.COMPACT_TOP_INSET,
                SplitControlsPolicy.lyricsTopInsetFraction(true, 392, 850), 1e-6f);
    }

    @Test
    public void singHitIsProtectedIndependentlyOfTheTabletZone() {
        assertTrue(SplitControlsPolicy.protectsCollapseStart(true, 390, false, () -> false));
        assertTrue(SplitControlsPolicy.protectsCollapseStart(true, 390, true, () -> false));
        assertTrue(SplitControlsPolicy.protectsCollapseStart(true, 800, false, () -> false));
        assertFalse(SplitControlsPolicy.protectsCollapseStart(false, 800, true, () -> false));
    }

    @Test
    public void onlyLandscapeTabletsProtectEmptySpaceBelowTransport() {
        assertFalse(SplitControlsPolicy.protectsCollapseStart(false, 599, true, () -> true));
        assertTrue(SplitControlsPolicy.protectsCollapseStart(false, 600, true, () -> true));
    }

    @Test
    public void nearSquarePortraitWindowAllowsCollapseEvenWhenThePaddedPageIsWide() {
        // An 800 x 820dp portrait window with a bottom inset has an 800 x 788dp player page.
        var zone = new SplitControlsPolicy.CollapseZone(0, 800, 788);
        zone.includeTransportBottom(640);
        assertTrue(zone.contains(400, 700));
        assertFalse(SplitControlsPolicy.protectsCollapseStart(false, 800, false, () -> zone.contains(400, 700)));
    }

    @Test
    public void ltrSplitExtendsToPageStartAndStopsAtTheOtherPane() {
        var zone = new SplitControlsPolicy.CollapseZone(55, 1430, 1848);
        zone.includeSplitColumn(false, 17, 2943, 40, 1480);
        zone.includeTransportBottom(1465);
        zone.includeTransportBottom(1478);
        zone.includeTransportBottom(1470);
        zone.includeActionTop(1650);
        assertTrue(zone.contains(17, 1478));
        assertTrue(zone.contains(1479, 1847));
        assertFalse(zone.contains(16, 1500));
        assertFalse(zone.contains(1480, 1600));
        assertFalse(zone.contains(600, 1477));
        assertFalse(zone.contains(600, 1848));
    }

    @Test
    public void rtlSplitExtendsToPageEndAndLeavesLyricsTouchableOnTheLeft() {
        var zone = new SplitControlsPolicy.CollapseZone(1520, 2900, 1848);
        zone.includeSplitColumn(true, 17, 2943, 1480, 2920);
        zone.includeTransportBottom(1478);
        assertFalse(zone.contains(1479, 1500));
        assertTrue(zone.contains(1480, 1478));
        assertTrue(zone.contains(2942, 1847));
        assertFalse(zone.contains(2943, 1500));
    }

    @Test
    public void songIncludesBothEdgeActionsAndFallsBackToTheHighestAction() {
        var zone = new SplitControlsPolicy.CollapseZone(220, 780, 930);
        zone.includeHorizontalSpan(165, 215);
        zone.includeHorizontalSpan(785, 835);
        assertFalse(zone.contains(300, 920));
        zone.includeActionTop(848);
        zone.includeActionTop(841);
        zone.includeActionTop(844);
        assertFalse(zone.contains(300, 840));
        assertTrue(zone.contains(165, 841));
        assertTrue(zone.contains(834, 929));
        assertFalse(zone.contains(835, 900));
        assertFalse(zone.contains(164, 900));
    }
}
