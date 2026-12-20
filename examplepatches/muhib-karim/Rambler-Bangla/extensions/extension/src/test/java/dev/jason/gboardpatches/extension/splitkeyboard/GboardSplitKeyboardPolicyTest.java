package dev.jason.gboardpatches.extension.splitkeyboard;
import java.util.*;
import org.junit.*;
import static org.junit.Assert.*;
public final class GboardSplitKeyboardPolicyTest {
    @Test public void promotesOnlyUnavailableSplitAccessPointWhenEnabled() {
        assertEquals(2, GboardSplitKeyboardPolicy.forceAccessPointState("split", 5, true));
        assertEquals(5, GboardSplitKeyboardPolicy.forceAccessPointState("split", 5, false));
        assertEquals(3, GboardSplitKeyboardPolicy.forceAccessPointState("split", 3, true));
        assertEquals(5, GboardSplitKeyboardPolicy.forceAccessPointState("clipboard", 5, true));
    }
    @Test public void appendsSplitToOrderWithoutDuplicatesOnlyWhenEnabled() {
        assertEquals(Arrays.asList("clipboard", "split"), GboardSplitKeyboardPolicy.appendSplitAccessPoint(Collections.singletonList("clipboard"), true));
        assertEquals(Collections.singletonList("clipboard"), GboardSplitKeyboardPolicy.appendSplitAccessPoint(Collections.singletonList("clipboard"), false));
        assertEquals(Arrays.asList("clipboard", "split"), GboardSplitKeyboardPolicy.appendSplitAccessPoint(Arrays.asList("clipboard", "split", "split"), true));
    }
    @Test public void autoSplitRequiresBothSettingsStockEligibilityAndNonSplitMode() {
        assertTrue(GboardSplitKeyboardPolicy.shouldSwitchToSplit(true, true, true, 1));
        assertFalse(GboardSplitKeyboardPolicy.shouldSwitchToSplit(false, true, true, 1));
        assertFalse(GboardSplitKeyboardPolicy.shouldSwitchToSplit(true, false, true, 1));
        assertFalse(GboardSplitKeyboardPolicy.shouldSwitchToSplit(true, true, false, 1));
        assertFalse(GboardSplitKeyboardPolicy.shouldSwitchToSplit(true, true, true, GboardSplitKeyboardPolicy.SPLIT_KEYBOARD_MODE));
    }
    @Test public void splitActionRedirectsOnlyWhenMasterIsEnabledAndAlreadySplit() {
        assertTrue(GboardSplitKeyboardPolicy.shouldRedirectSplitActionToRestore(true, GboardSplitKeyboardPolicy.SPLIT_KEYBOARD_MODE));
        assertFalse(GboardSplitKeyboardPolicy.shouldRedirectSplitActionToRestore(false, GboardSplitKeyboardPolicy.SPLIT_KEYBOARD_MODE));
        assertFalse(GboardSplitKeyboardPolicy.shouldRedirectSplitActionToRestore(true, 1));
    }
}
