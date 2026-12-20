package dev.jason.gboardpatches.extension.calculator;

import static org.junit.Assert.*;
import org.junit.Test;

public final class GboardCalculatorSessionStateTest {
    @Test public void acceptsOnlyCollapsedSelectionFromTheCurrentInputViewSession() {
        GboardCalculatorSessionState state = new GboardCalculatorSessionState();
        long s1 = state.beginInputView();
        assertFalse(state.canAccept(s1));
        state.updateSelection(true); assertTrue(state.canAccept(s1));
        state.updateSelection(false); assertFalse(state.canAccept(s1));
        long s2 = state.beginInputView();
        state.updateSelection(true);
        assertFalse(state.canAccept(s1)); assertTrue(state.canAccept(s2));
        state.endInputView();
        assertFalse(state.canAccept(s2));
    }
}
