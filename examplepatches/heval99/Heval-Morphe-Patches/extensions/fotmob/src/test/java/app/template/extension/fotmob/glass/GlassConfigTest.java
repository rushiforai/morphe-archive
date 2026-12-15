package app.template.extension.fotmob.glass;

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
        // A bar with a single shown tab is not worth a floating bar.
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
    public void goneStockBarReservesNothing() {
        // FotMob hides the stock bar on wide windows and pads main_fragment itself; BottomSpace then
        // passes 0 for the system bar, so the lists keep their own padding.
        assertEquals(0, GlassConfig.reservedSpace(false, 160, 72, 0));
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
    public void idNamesMatchFotMobAndMaterial() {
        // The feature id is the patch's (FLOATING_NAVIGATION_BAR in the fotmob patches).
        assertEquals("fotmob.floating_navigation_bar", FloatingNavigationBar.FEATURE);
        // activity_main in 245: rootView > linearLayout_listColumn > main_fragment + bottomNavigationView.
        assertEquals("rootView", FloatingNavigationBar.ROOT_ID);
        assertEquals("main_fragment", FloatingNavigationBar.CONTENT_ID);
        assertEquals("navigation_bar_item_icon_view", FloatingNavigationBar.ICON_ID);
        assertEquals("navigation_bar_item_labels_group", FloatingNavigationBar.LABEL_ID);
    }
}
