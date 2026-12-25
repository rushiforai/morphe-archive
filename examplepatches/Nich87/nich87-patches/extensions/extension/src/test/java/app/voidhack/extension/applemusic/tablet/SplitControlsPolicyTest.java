package app.voidhack.extension.applemusic.tablet;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SplitControlsPolicyTest {
    @Test
    public void switchesAtTheWindowDiagonalRegardlessOfSize() {
        assertTrue(SplitControlsPolicy.useTabletLayout(471, 283));
        assertTrue(SplitControlsPolicy.useTabletLayout(1001, 1000));
        assertFalse(SplitControlsPolicy.useTabletLayout(1000, 1000));
        assertFalse(SplitControlsPolicy.useTabletLayout(999, 1000));
        assertFalse(SplitControlsPolicy.useTabletLayout(1256, 2760));
        assertTrue(SplitControlsPolicy.useTabletLayout(1113, 626));
    }

    @Test
    public void roomyTabletsKeepStockNavigationAndCollectionHeadersAcrossPages() {
        for (int[] display : new int[][]{
                {2960, 1848, 295}, {1920, 1080, 160}, {1920, 1080, 240}, {2560, 1600, 320}}) {
            int width = display[0], height = display[1];
            float density = display[2] / 160f;
            assertFalse(SplitControlsPolicy.compactNavigation(width / density, height / density));
            assertEquals(20f, SplitControlsPolicy.topNavPadding(width / density, 20f), 0f);
            var header = new SplitControlsPolicy.HeaderFit(true, width / density, height / density - 200);
            assertFalse(header.compact);
            assertFalse(header.headerFirst);
            int bar = Math.round(433 * density);
            for (int action : new int[]{38, 40, 0}) {
                var region = navigationRegion(width, density, action);
                var fit = region.fit((width - bar) / 2, bar, Math.round(48 * density),
                        Math.round(64 * density), height);
                assertEquals(1f, fit.scale, 0f);
                assertEquals(0f, fit.offset, 0f);
                assertEquals(0f, fit.offsetY, 0f);
                assertTrue(fit.clearsActions);
            }
        }
    }

    @Test
    public void compactNavigationUsesBothWindowDimensionsAndTheActualTabsHeight() {
        assertTrue(SplitControlsPolicy.compactNavigation(719, 600));
        assertTrue(SplitControlsPolicy.compactNavigation(720, 479));
        assertFalse(SplitControlsPolicy.compactNavigation(720, 480));
        var split = navigationRegion(640, 1, 40).fit(110, 420, 48, 64, 600);
        assertEquals(38f / 48, split.scale, 0f);
        assertEquals(0f, split.offsetY, 0f);
        var crowded = navigationRegion(800, 1, 0).fit(-20, 840, 48, 64, 600);
        assertEquals(638f / 840, crowded.scale, 0f);
        assertEquals(0f, crowded.offsetY, 0f);
        assertTrue(crowded.clearsActions);
        var wide = navigationRegion(1024, 1, 40).fit(300, 424, 48, 56, 500);
        assertEquals(1f, wide.scale, 0f);
        assertEquals(4f, wide.offsetY, 0f);
        var small = navigationRegion(640, 1, 36).fit(110, 420, 48, 56, 400);
        assertEquals(36f / 48, small.scale, 0f);
    }

    @Test
    public void compactPhonePillStaysAtTheSamePositionAndDiameterOnEveryTab() {
        // Width, height, dpi and unscaled pill width. The first two are emulator measurements.
        for (int[] display : new int[][]{
                {1080, 680, 400, 827}, {1256, 999, 476, 978},
                {1012, 759, 257, 675}, {2412, 1080, 560, 1470}}) {
            int width = display[0], height = display[1];
            float density = display[2] / 160f;
            assertTrue(SplitControlsPolicy.compactNavigation(width / density, height / density));
            int bar = display[3], barHeight = Math.round(48 * density);
            int tabsHeight = Math.round(56 * density), diameter = Math.round(38 * density);
            float center = Math.round((tabsHeight - barHeight) / 2f) + barHeight / 2f;
            float expectedCenter = (Math.round(64 * density) - diameter) / 2 + diameter / 2f;
            var reference = navigationRegion(width, density, 0).fit(
                    (width - bar) / 2, bar, barHeight, tabsHeight, height);
            // Home, New, Radio, Library, Search and the album detail page.
            for (int action : new int[]{40, 40, 40, 0, 0, 38}) {
                var fit = navigationRegion(width, density, action).fit(
                        (width - bar) / 2, bar, barHeight, tabsHeight, height);
                assertEquals(diameter, barHeight * fit.scale, .001f);
                assertEquals(expectedCenter, center + fit.offsetY, 0f);
                assertEquals(reference.scale, fit.scale, 0f);
                assertEquals(reference.offset, fit.offset, 0f);
                assertEquals(reference.offsetY, fit.offsetY, 0f);
                assertTrue(fit.clearsActions);
            }
        }
    }

    private static SplitControlsPolicy.NavigationRegion navigationRegion(int width, float density, int action) {
        var region = new SplitControlsPolicy.NavigationRegion(width, 0, 0, density, false);
        if (action > 0) {
            int size = Math.round(action * density);
            float right = width - 10 * density;
            region.includeAction(right - size, right, size);
        }
        return region;
    }

    @Test
    public void keepsRoomyTabsCenteredAndShiftsBeforeShrinking() {
        var roomy = new SplitControlsPolicy.NavigationFit(1113, 231, 882, 0, 0, 1.75f, false);
        assertEquals(1f, roomy.scale, 0f);
        assertEquals(0f, roomy.offset, 0f);

        var shifted = new SplitControlsPolicy.NavigationFit(540, 90, 450, 0, 0, 1f, false);
        assertEquals(1f, shifted.scale, 0f);
        assertEquals(-25f, shifted.offset, 0f);
    }

    @Test
    public void fitsMeasuredTabsBetweenToolbarActionsAcrossDensitiesAndDirections() {
        for (float density : new float[]{1f, 1.5f, 2.75f, 3f, 4f}) {
            for (int dp : new int[]{280, 320, 419, 480, 600, 840, 1200}) {
                for (boolean rtl : new boolean[]{true, false}) {
                    int width = Math.round(dp * density);
                    int left = (width - Math.round(370 * density)) / 2;
                    int right = width - left;
                    var fit = new SplitControlsPolicy.NavigationFit(width, left, right, 12, 8, density, rtl);
                    float center = width * 0.5f + fit.offset;
                    float half = (right - left) * fit.scale * 0.5f;
                    assertTrue(fit.scale > 0 && fit.scale <= 1);
                    assertTrue(center - half >= 12 + (rtl ? 106 : 56) * density - 0.01f);
                    assertTrue(center + half <= width - 8 - (rtl ? 56 : 106) * density + 0.01f);
                }
            }
        }
    }

    @Test
    public void reservesShareBeforeItAppearsAndKeepsItRecoverableAfterResize() {
        for (boolean rtl : new boolean[]{false, true}) {
            var region = new SplitControlsPolicy.NavigationRegion(1256, 0, 0, 3f, rtl);
            region.includeAction(0, 144);
            region.includeAction(1112, 1256);
            var collapsed = new SplitControlsPolicy.NavigationFit(86, 1170, region, 84, 84, 144, 144);
            assertTrue(collapsed.clearsActions);
            assertEquals(770f / 1084f, collapsed.scale, 1e-6f);
            assertEquals(rtl ? 75f : -75f, collapsed.offset, 1e-6f);

            region.includeAction(rtl ? 144 : 968, rtl ? 288 : 1112);
            var restored = new SplitControlsPolicy.NavigationFit(86, 1170, region, 84, 84, 144, 144);
            assertEquals(collapsed.scale, restored.scale, 0f);
            assertEquals(collapsed.offset, restored.offset, 0f);
            var wide = new SplitControlsPolicy.NavigationFit(1800, 358, 1442, 0, 0, 3f, rtl);
            assertEquals(1f, wide.scale, 0f);
            assertEquals(0f, wide.offset, 0f);
            assertTrue(wide.clearsActions);
        }
    }

    @Test
    public void measuredActionsTightenTheReservedRegionWithoutAllowingOverlap() {
        var region = new SplitControlsPolicy.NavigationRegion(600, 10, 20, 1f, false);
        region.includeAction(20, 100);
        region.includeAction(450, 560);
        var fit = new SplitControlsPolicy.NavigationFit(50, 550, region, 32, 32, 48, 48);
        assertEquals((442f - 108f) / 500f, fit.scale, 1e-6f);
        assertEquals(-25f, fit.offset, 1e-6f);
        assertTrue(fit.clearsActions);

        region.includeAction(50, 460);
        var blocked = new SplitControlsPolicy.NavigationFit(50, 550, region, 32, 32, 48, 48);
        assertFalse(blocked.clearsActions);
    }

    @Test
    public void collectionHeadersKeepNativeButtonsAndArtworkInsideTheViewport() {
        for (float width : new float[]{320, 390, 422, 432, 640, 720, 1102}) {
            for (float height : new float[]{112, 150, 220, 340, 360, 420}) {
                var header = new SplitControlsPolicy.HeaderFit(true, width, height);
                assertTrue(header.artwork >= 88 && header.artwork <= 300);
                assertTrue(header.top + header.artwork <= height);
                assertTrue(header.play >= 84 && header.play <= 160);
                assertTrue(header.button * 2 + header.play + 4 * header.gap <= header.column + .01f);
                assertEquals(width, header.edge * 3 + header.artwork + header.column, .01f);
                assertEquals(width < 720 || height < 362, header.compact);
                if (!header.compact) {
                    assertEquals(300, header.artwork, 0f);
                    assertEquals(32, header.edge, 0f);
                    assertEquals(160, header.play, 0f);
                }
            }
        }
    }

    @Test
    public void shortViewportsReserveBothColumnsAboveThePlayer() {
        for (float height : new float[]{76, 96, 112}) {
            for (float width : new float[]{320, 422, 432, 640, 800}) {
                var fit = new SplitControlsPolicy.HeaderFit(true, width, height);
                assertTrue(fit.artwork >= 56);
                if (height <= 96) assertTrue(fit.artwork < 88);
                assertTrue(fit.top + fit.artwork + fit.bottom <= height);
                assertTrue(fit.metadata >= 28);
                assertTrue(fit.button <= 40);
                assertTrue(fit.top + fit.metadata + fit.actionSpacing + fit.button + fit.bottom <= height);
                assertTrue(fit.hideDescription);
            }
        }
    }

    @Test
    public void showingAndDismissingThePlayerChangesTheSnapshotOnlyOnTransitions() {
        int hidden = SplitControlsPolicy.headerViewportHeight(88, 220, 0, Integer.MAX_VALUE);
        int shown = SplitControlsPolicy.headerViewportHeight(88, 220, 0, 220 - 48 - 8);
        var original = new SplitControlsPolicy.HeaderFit(true, 432, hidden);
        var playing = new SplitControlsPolicy.HeaderFit(true, 432, shown);
        assertFalse(original.equals(playing));
        assertTrue(playing.artwork < original.artwork);
        assertTrue(playing.metadata < original.metadata);
        assertEquals(playing, new SplitControlsPolicy.HeaderFit(true, 432, shown));
        assertEquals(original, new SplitControlsPolicy.HeaderFit(true, 432, hidden));
    }

    @Test
    public void portraitTabletHeadersKeepStockDimensionsEvenWithALimitedListHeight() {
        for (int width : new int[]{600, 640, 719}) {
            for (int height : new int[]{width, 900}) {
                var fit = new SplitControlsPolicy.HeaderFit(
                        SplitControlsPolicy.useTabletLayout(width, height), width, 150);
                assertFalse(fit.compact);
                assertFalse(fit.hideDescription);
                assertFalse(fit.headerFirst);
                assertEquals(300, fit.artwork, 0);
                assertEquals(48, fit.button, 0);
                assertEquals(32, fit.edge, 0);
            }
        }
    }

    @Test
    public void navigationUsesOneScaleAndMatchesButtonDiameterWhenThereIsRoom() {
        var fit = new SplitControlsPolicy.NavigationFit(1080, 140, 940, 140, 815, 140, 150, 120, 95);
        assertEquals(95f / 120f, fit.scale, .0001f);
        assertEquals(10, fit.offsetY, 0f);
        assertEquals(-62.5f, fit.offset, 0f);
        var constrained = new SplitControlsPolicy.NavigationFit(1080, 90, 990, 140, 815, 140, 150, 120, 95);
        assertEquals(.75f, constrained.scale, .0001f);
    }

    @Test
    public void headerUsesTheVisibleHeightBelowItsTopAndAboveTheMiniPlayer() {
        assertEquals(635, SplitControlsPolicy.headerViewportHeight(72, 951, 160, 795));
        assertEquals(791, SplitControlsPolicy.headerViewportHeight(72, 951, 160, Integer.MAX_VALUE));
        assertEquals(723, SplitControlsPolicy.headerViewportHeight(72, 951, -30, 795));
        assertEquals(791, SplitControlsPolicy.headerViewportHeight(72, 951, 160, 1020));
    }

    @Test
    public void measuredNavigationFitTracksActualActionBoundsAndVerticalCenter() {
        var aligned = new SplitControlsPolicy.NavigationFit(
                1000, 300, 700, 100, 900, 200, 212, 100, 80);
        assertEquals(0.8f, aligned.scale, 0f);
        assertEquals(0f, aligned.offset, 0f);
        assertEquals(12f, aligned.offsetY, 0f);

        var shifted = new SplitControlsPolicy.NavigationFit(
                1000, 300, 700, 250, 550, 200, 188, 100, 120);
        assertEquals(0.75f, shifted.scale, 0f);
        assertEquals(-100f, shifted.offset, 0f);
        assertEquals(-12f, shifted.offsetY, 0f);
    }

    @Test
    public void measuredNavigationFitUsesThePillBoundsWhenActionsOccupyBothSides() {
        var fit = new SplitControlsPolicy.NavigationFit(
                1256, 350, 1450, 152, 1104, 84, 96);
        assertEquals(952f / 1100f, fit.scale, 1e-6f);
        assertEquals(-272f, fit.offset, 1e-6f);
        assertEquals(12f, fit.offsetY, 1e-6f);
    }

    @Test
    public void measuredNavigationFitKeepsTheUnoccupiedSideOpen() {
        var fit = new SplitControlsPolicy.NavigationFit(
                1000, 300, 700, 152, 992, 200, 200);
        assertEquals(1f, fit.scale, 1e-6f);
        assertEquals(0f, fit.offset, 1e-6f);
        assertEquals(0f, fit.offsetY, 1e-6f);
    }

    @Test
    public void measuredNavigationFitHandlesAnUnmeasuredPill() {
        var fit = new SplitControlsPolicy.NavigationFit(
                1000, 500, 500, 100, 900, 200, 220);
        assertEquals(1f, fit.scale, 0f);
        assertEquals(0f, fit.offset, 0f);
        assertEquals(20f, fit.offsetY, 0f);
    }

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
