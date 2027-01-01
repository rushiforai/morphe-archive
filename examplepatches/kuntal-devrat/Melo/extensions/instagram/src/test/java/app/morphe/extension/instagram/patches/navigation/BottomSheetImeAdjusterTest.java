package app.morphe.extension.instagram.patches.navigation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {35}, manifest = Config.NONE)
public class BottomSheetImeAdjusterTest {

    @Test
    public void trimsDuplicateNavInsetWhenParentAlreadyClearsNavBar() {
        // Decor bottom 2408, 3-button nav 116 -> nav top 2292; parent already ends at 2292.
        assertEquals(0, BottomSheetImeAdjuster.computeTrimmedBottomInset(2292, 2408, 116, 116));
        assertEquals(0, BottomSheetImeAdjuster.computeTrimmedBottomInset(2292, 2408, 116, 104));
        // Preserves extra spacing beyond one nav-bar height.
        assertEquals(22, BottomSheetImeAdjuster.computeTrimmedBottomInset(2292, 2408, 116, 138));
    }

    @Test
    public void keepsInsetWhenParentSpansEdgeToEdgeBehindNavBar() {
        // Gesture-nav / edge-to-edge: parent spans down to 2408, still needs full 66px clearance.
        assertEquals(66, BottomSheetImeAdjuster.computeTrimmedBottomInset(2408, 2408, 66, 66));
        assertEquals(88, BottomSheetImeAdjuster.computeTrimmedBottomInset(2408, 2408, 66, 88));
    }

    @Test
    public void trimsOnlyExcessForPartialOverlapAndZeroInputs() {
        // Parent overlaps 50px of a 116px nav bar -> keeps 50px, trims excess 66px.
        assertEquals(50, BottomSheetImeAdjuster.computeTrimmedBottomInset(2342, 2408, 116, 116));
        assertEquals(0, BottomSheetImeAdjuster.computeTrimmedBottomInset(2292, 2408, 116, 0));
        assertEquals(116, BottomSheetImeAdjuster.computeTrimmedBottomInset(2292, 2408, 0, 116));
    }

    @Test
    public void imeExtraBottomMarginStaysIdempotentAcrossPasses() {
        // First pass: container overlaps 116px nav bar with IME open.
        int first = BottomSheetImeAdjuster.computeExtraBottomMargin(2408, 2408, 116, 894, 0);
        assertEquals(116, first);
        // Second pass after margin lifted container bottom from 2408 to 2292.
        assertEquals(116, BottomSheetImeAdjuster.computeExtraBottomMargin(2292, 2408, 116, 894, first));
        // Keyboard closed -> 0 extra margin.
        assertEquals(0, BottomSheetImeAdjuster.computeExtraBottomMargin(2292, 2408, 116, 0, first));
    }

    @Test
    public void closedComposerClearsGestureBarAndStaysIdempotent() {
        // Screen 1 from device: decorBottom=2408, gesture nav=49 -> target 2359, composerBottom=2408.
        int first = BottomSheetImeAdjuster.computeNeededBottomClearance(2408, 2408, 49, 0);
        assertEquals(49, first);
        // Second pass after padding lifted composer bottom from 2408 to 2359.
        assertEquals(49, BottomSheetImeAdjuster.computeNeededBottomClearance(2359, 2408, 49, first));
        // Sheet already clears gesture bar -> 0 extra padding.
        assertEquals(0, BottomSheetImeAdjuster.computeNeededBottomClearance(2310, 2408, 49, 0));
        assertEquals(0, BottomSheetImeAdjuster.computeNeededBottomClearance(2359, 2408, 49, 0));
        assertEquals(0, BottomSheetImeAdjuster.computeNeededBottomClearance(2408, 2408, 0, 0));
    }

    @Test
    public void openComposerClearsStuckImeAndBacksOffWhenInstagramLifts() {
        // Screen 2 from device: decorBottom=2408, IME=910 -> target 1498, composerBottom=2310.
        int first = BottomSheetImeAdjuster.computeNeededBottomClearance(2310, 2408, 910, 0);
        assertEquals(812, first);
        // Second pass after padding lifted composer bottom from 2310 to 1498.
        assertEquals(812, BottomSheetImeAdjuster.computeNeededBottomClearance(1498, 2408, 910, first));
        // If Instagram subsequently lifts the sheet itself (composerBottom drops to 637 while applied=812),
        // unshifted bottom becomes 1449 < 1498 -> drops back to 0 cleanly with no double-lift.
        assertEquals(0, BottomSheetImeAdjuster.computeNeededBottomClearance(637, 2408, 910, first));
    }

    @Test
    public void imeOverlapGraceWaitsForAnimationAndResetsWhenShrinking() {
        // First observation or still within grace window -> wait.
        assertFalse(BottomSheetImeAdjuster.isImeOverlapStuck(812, 910, 0, 0, 0, 180));
        assertFalse(BottomSheetImeAdjuster.isImeOverlapStuck(812, 910, 812, 910, 179, 180));
        // Overlap persists unchanged past grace window -> stuck, lift it.
        assertTrue(BottomSheetImeAdjuster.isImeOverlapStuck(812, 910, 812, 910, 180, 180));
        // IME height changed or overlap is actively shrinking -> wait.
        assertFalse(BottomSheetImeAdjuster.isImeOverlapStuck(812, 910, 812, 700, 300, 180));
        assertFalse(BottomSheetImeAdjuster.isImeOverlapStuck(600, 910, 812, 910, 300, 180));
        // No overlap or IME closed -> false.
        assertFalse(BottomSheetImeAdjuster.isImeOverlapStuck(0, 910, 812, 910, 300, 180));
        assertFalse(BottomSheetImeAdjuster.isImeOverlapStuck(812, 0, 812, 910, 300, 180));
    }

    @Test
    public void restingSheetWithOffsetIsNotTreatedAsDragging() {
        // First observation (NaN previous) -> not moving.
        assertFalse(BottomSheetImeAdjuster.isSheetMotionActive(420f, 0f, Float.NaN, Float.NaN, 120, 120));
        // Stationary compact sheet sitting slid down at 420px past settle window -> NOT dragging.
        assertFalse(BottomSheetImeAdjuster.isSheetMotionActive(420f, 0f, 420f, 0f, 120, 120));
        // Translation actively changing -> dragging.
        assertTrue(BottomSheetImeAdjuster.isSheetMotionActive(435f, 0f, 420f, 0f, 200, 120));
        assertTrue(BottomSheetImeAdjuster.isSheetMotionActive(420f, 12f, 420f, 0f, 200, 120));
        // Recently moved, still inside settle window -> dragging until settled.
        assertTrue(BottomSheetImeAdjuster.isSheetMotionActive(420f, 0f, 420f, 0f, 60, 120));
    }
}
