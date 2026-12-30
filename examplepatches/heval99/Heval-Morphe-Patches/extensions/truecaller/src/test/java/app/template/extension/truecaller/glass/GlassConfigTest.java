package app.template.extension.truecaller.glass;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class GlassConfigTest {

    @Test
    public void firstFoundPrefersThePrimaryId() {
        assertEquals(0x7f0a0d03, GlassConfig.firstFound(0x7f0a0d03, 0x7f0a08ea));
    }

    @Test
    public void firstFoundFallsBackWhenThePrimaryIsMissing() {
        assertEquals(0x7f0a08ea, GlassConfig.firstFound(0, 0x7f0a08ea));
    }

    @Test
    public void firstFoundIsZeroWhenNothingWasFound() {
        assertEquals(0, GlassConfig.firstFound(0, 0));
        assertEquals(0, GlassConfig.firstFound());
        assertEquals(0, GlassConfig.firstFound((int[]) null));
    }

    @Test
    public void barNeedsAtLeastTwoVisibleTabs() {
        assertFalse(GlassConfig.showsBar(0));
        // Hide Messages tab leaves only Calls and collapses the stock bar.
        assertFalse(GlassConfig.showsBar(1));
        assertTrue(GlassConfig.showsBar(2));
        assertTrue(GlassConfig.showsBar(5));
    }

    @Test
    public void shownBarReservesItsHeightAndMargin() {
        assertEquals(160 + 72, GlassConfig.reservedSpace(true, 160, 72, 48));
    }

    @Test
    public void hiddenBarReservesTheSystemNavigationBar() {
        assertEquals(48, GlassConfig.reservedSpace(false, 160, 72, 48));
        assertEquals(0, GlassConfig.reservedSpace(false, 160, 72, -1));
    }

    @Test
    public void barMarginSitsAboveGestureAndButtonNavigation() {
        // Gesture navigation: a small inset for the handle.
        assertEquals(63 + 21, GlassConfig.barMargin(63, 21));
        // Three-button navigation: the full button bar.
        assertEquals(126 + 21, GlassConfig.barMargin(126, 21));
        // No bottom system bar (landscape side buttons, or none).
        assertEquals(21, GlassConfig.barMargin(0, 21));
    }

    @Test
    public void defaultsAreTheUpstreamOnes() {
        assertEquals(7, GlassConfig.BLUR_STRENGTH_DP);
        assertEquals(150, GlassConfig.TINT_ALPHA);
        assertEquals(100, GlassConfig.HEIGHT_PERCENT);
        assertEquals(0, GlassConfig.WIDTH_STEP);
        assertEquals(0, GlassConfig.BUTTON_SPACING_DP);
        assertEquals(0, GlassConfig.BOTTOM_MARGIN_DP);
        assertEquals(100, GlassConfig.EDGE_PERCENT);
        assertTrue(GlassConfig.GLASS_LENS);
        assertTrue(GlassConfig.SWIPE_BETWEEN_TABS);
        assertFalse(GlassConfig.SWITCH_WHILE_DRAGGING);
        assertTrue(GlassConfig.HAPTIC_FEEDBACK);
        assertTrue(GlassConfig.SHOW_LABELS);
        assertEquals(1f, GlassConfig.fraction(GlassConfig.HEIGHT_PERCENT), 0f);
    }

    @Test
    public void idNamesMatchTruecallerAndMaterial() {
        assertEquals("truecaller.floating_navigation_bar", FloatingNavigationBar.FEATURE);
        assertEquals("activity_truecaller_ui", FloatingNavigationBar.MAIN_LAYOUT);
        assertEquals("navigation_bar_item_icon_view", FloatingNavigationBar.ICON_ID);
        assertEquals("navigation_bar_item_labels_group", FloatingNavigationBar.LABEL_ID);
        assertEquals("main_coordinator_layout", FloatingNavigationBar.SOURCE_ID);
        assertEquals("fragment_container", FloatingNavigationBar.SOURCE_FALLBACK_ID);
        assertArrayEquals(
                new String[] { "floating_action_button", "toastTextView", "floatingToolbarGroup", "container" },
                FloatingNavigationBar.LIFTED_IDS);
        assertArrayEquals(
                new String[] { "bottom_bar_revamp_divider", "floatingToolbarGradient" },
                FloatingNavigationBar.HIDDEN_IDS);
    }

    @Test
    public void tabWidthIgnoresHiddenLabels() {
        // Labels on: the Material item (label included) as before.
        assertEquals(210, GlassConfig.tabContentWidth(true, 210, 63));
        // Labels off: only the icon.
        assertEquals(63, GlassConfig.tabContentWidth(false, 210, 63));
        // No measured icon: fall back to the item.
        assertEquals(210, GlassConfig.tabContentWidth(false, 210, 0));
    }

    @Test
    public void labelledContentHeightIsUnchanged() {
        // The pre-2026-12-18 formula: max(min(row, base), touch).
        for (int row : new int[] { 100, 168, 210, 260 }) {
            for (int base : new int[] { 120, 168, 210 }) {
                assertEquals(Math.max(Math.min(row, base), 126),
                        GlassConfig.contentHeight(true, row, base, 63, 32, 126));
            }
        }
    }

    @Test
    public void unlabelledContentHeightFollowsTheIcon() {
        // Icon 63 + 2 x 30 padding = 123, below the touch minimum 126.
        assertEquals(126, GlassConfig.contentHeight(false, 210, 210, 63, 30, 126));
        // A taller icon needs more room, still below the stock row.
        assertEquals(144, GlassConfig.contentHeight(false, 210, 210, 84, 30, 126));
        // No measured icon: the stock row as with labels.
        assertEquals(210, GlassConfig.contentHeight(false, 210, 210, 0, 30, 126));
    }

    @Test
    public void materialIconOnlyLayoutCountsAsCentred() {
        assertTrue(GlassConfig.centeredIcon(0x11, 31, 31));
        assertTrue(GlassConfig.centeredIcon(0x11, 0, 0));
        // Material's labelled layout: TOP | CENTER_HORIZONTAL with a top margin.
        assertFalse(GlassConfig.centeredIcon(0x31, 31, 0));
        assertFalse(GlassConfig.centeredIcon(0x11, 31, 0));
        assertEquals(2, GlassConfig.LABEL_VISIBILITY_UNLABELED);
    }

    @Test
    public void barIsSolidOnlyBeforeAndroid12() {
        for (int sdk = FloatingNavigationBar.MIN_SDK; sdk <= 40; sdk++) {
            assertEquals("API " + sdk, sdk <= 30, GlassConfig.drawsSolid(sdk));
        }
        // The extension's own minSdk: the bar has no Android version of its own any more (#278).
        assertEquals(23, FloatingNavigationBar.MIN_SDK);
    }

    @Test
    public void systemBarInsetLeavesOutTheKeyboardAndHiddenBars() {
        // Navigation buttons; the same with the keyboard open; bars hidden; no bar on this side.
        assertEquals(126, GlassConfig.systemBarInset(126, 126));
        assertEquals(126, GlassConfig.systemBarInset(900, 126));
        assertEquals(0, GlassConfig.systemBarInset(0, 126));
        assertEquals(0, GlassConfig.systemBarInset(0, 0));
    }

    @Test
    public void widthStepsGoFromCompactThroughNaturalToFull() {
        // 0 is the natural fit; positive steps are the upstream range (unchanged).
        assertEquals(400, GlassConfig.barWidth(0, 288, 400, 480));
        assertEquals(440, GlassConfig.barWidth(25, 288, 400, 480));
        assertEquals(480, GlassConfig.barWidth(GlassConfig.WIDTH_STEPS, 288, 400, 480));
        // A natural fit above the cap never shrinks for positive steps.
        assertEquals(488, GlassConfig.barWidth(GlassConfig.WIDTH_STEPS, 288, 488, 480));
        // Negative steps shrink towards the compact bar (#279: the bar could not get narrower).
        assertEquals(288, GlassConfig.barWidth(-GlassConfig.WIDTH_NARROW_STEPS, 288, 488, 480));
        assertEquals(408, GlassConfig.barWidth(-10, 288, 488, 480));
        assertEquals(288, GlassConfig.barWidth(-99, 288, 488, 480));
    }

    @Test
    public void iconPillHugsTheIconInsideTheBar() {
        assertEquals(40f, GlassConfig.iconPillHeight(64f, 40f), 0f);
        assertEquals(40f, GlassConfig.iconPillHeight(40f, 64f), 0f);
        // Centred icon, off-centre icon (followed), icon near the edge (moved, not cut).
        assertEquals(16f, GlassConfig.iconPillTop(4f, 68f, 36f, 40f), 0f);
        assertEquals(24f, GlassConfig.iconPillTop(4f, 68f, 44f, 40f), 0f);
        assertEquals(28f, GlassConfig.iconPillTop(4f, 68f, 70f, 40f), 0f);
        assertEquals(4f, GlassConfig.iconPillTop(4f, 44f, 20f, 40f), 0f);
    }
}
