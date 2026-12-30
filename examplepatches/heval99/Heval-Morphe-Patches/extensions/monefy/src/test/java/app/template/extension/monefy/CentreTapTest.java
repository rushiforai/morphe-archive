package app.template.extension.monefy;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.view.MotionEvent;

import org.junit.Test;

public class CentreTapTest {
    private static final int CANCEL = MotionEvent.ACTION_CANCEL;
    private final CentreTap tap = new CentreTap();

    @Test
    public void usesTheActionsOfMotionEvent() {
        assertEquals(MotionEvent.ACTION_DOWN, CentreTap.DOWN);
        assertEquals(MotionEvent.ACTION_UP, CentreTap.UP);
        assertEquals(MotionEvent.ACTION_MOVE, CentreTap.MOVE);
    }

    @Test
    public void aTapInTheCentreCountsOnceOnUp() {
        assertFalse(tap.touch(CentreTap.DOWN, true));
        assertFalse(tap.touch(CentreTap.MOVE, true));
        assertTrue(tap.touch(CentreTap.UP, true));
        assertFalse(tap.touch(CentreTap.UP, true));
    }

    @Test
    public void aTouchThatStartsOrEndsOutsideIsNoTap() {
        tap.touch(CentreTap.DOWN, false);
        assertFalse(tap.touch(CentreTap.UP, true));
        tap.touch(CentreTap.DOWN, true);
        assertFalse(tap.touch(CentreTap.UP, false));
    }

    @Test
    public void leavingTheCentreOrACancelEndsIt() {
        tap.touch(CentreTap.DOWN, true);
        tap.touch(CentreTap.MOVE, false);
        assertFalse(tap.touch(CentreTap.UP, true));
        tap.touch(CentreTap.DOWN, true);
        tap.touch(CANCEL, true);
        assertFalse(tap.touch(CentreTap.UP, true));
    }
}
