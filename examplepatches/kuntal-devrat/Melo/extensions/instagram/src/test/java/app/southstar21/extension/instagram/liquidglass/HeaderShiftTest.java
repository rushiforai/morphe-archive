package app.southstar21.extension.instagram.liquidglass;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import app.southstar21.extension.instagram.liquidglass.HeaderBlurController.TopShift;

public class HeaderShiftTest {
    private static final int INSET = 63;

    @Test
    public void movingOnlyTheContainerLeavesTheScrollAlone() {
        assertFalse(TopShift.needsCorrection(0, false, true));
        assertFalse(TopShift.needsCorrection(0, false, false));
        assertFalse(TopShift.needsCorrection(0, true, false));
    }

    @Test
    public void paddingPutBackMidListLeavesTheScrollAlone() {
        assertFalse(TopShift.needsCorrection(INSET, false, false));
    }

    @Test
    public void aNewInsetAndAListAtItsTopAreCorrected() {
        assertTrue(TopShift.needsCorrection(INSET, true, false));
        assertTrue(TopShift.needsCorrection(-INSET, true, false));
        assertTrue(TopShift.needsCorrection(INSET, false, true));
    }

    @Test
    public void thePaddingsOwnDriftIsScrolledBack() {
        assertEquals(-INSET, TopShift.correction(-INSET, INSET, INSET));
        assertEquals(INSET, TopShift.correction(INSET, -INSET, 500));
        assertEquals(0, TopShift.correction(0, INSET, INSET));
    }

    @Test
    public void aSwipeMeanwhileIsNotUndone() {
        assertEquals(-INSET, TopShift.correction(-INSET - 400, INSET, 1000));
        assertEquals(0, TopShift.correction(400, INSET, 1000));
        assertEquals(INSET, TopShift.correction(INSET + 400, -INSET, 1000));
    }

    @Test
    public void theListIsNeverPulledPastItsTop() {
        assertEquals(-20, TopShift.correction(-INSET, INSET, 20));
        assertEquals(0, TopShift.correction(-INSET, INSET, 0));
        // Room that can't be read: the padding's own drift still goes back.
        assertEquals(-INSET, TopShift.correction(-INSET, INSET, -1));
    }
}
