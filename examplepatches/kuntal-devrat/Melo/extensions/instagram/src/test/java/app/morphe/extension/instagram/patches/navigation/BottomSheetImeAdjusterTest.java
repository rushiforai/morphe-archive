package app.morphe.extension.instagram.patches.navigation;

import static org.junit.Assert.assertEquals;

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
}
