package app.template.extension.brave;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class FullscreenGestureTest {
    private static final float MIN = 100f;

    @Test
    public void mappingLeavesStockValuesAloneUntilSwitchedOn() {
        BrowserControls.setHidden(false);
        assertEquals(BrowserControls.BOTH, BrowserControls.mapConstraints(BrowserControls.BOTH));
        assertEquals(BrowserControls.SHOWN, BrowserControls.mapConstraints(BrowserControls.SHOWN));
        assertEquals(BrowserControls.HIDDEN, BrowserControls.mapConstraints(BrowserControls.HIDDEN));

        BrowserControls.setHidden(true);
        assertEquals(BrowserControls.HIDDEN, BrowserControls.mapConstraints(BrowserControls.BOTH));
        assertEquals(BrowserControls.SHOWN, BrowserControls.mapConstraints(BrowserControls.SHOWN));

        // Keep toolbar visible applies when fullscreen mode does not hide the toolbars.
        BrowserControls.enableKeepToolbarVisible();
        assertEquals(BrowserControls.HIDDEN, BrowserControls.mapConstraints(BrowserControls.BOTH));
        BrowserControls.setHidden(false);
        assertEquals(BrowserControls.SHOWN, BrowserControls.mapConstraints(BrowserControls.BOTH));
        assertEquals(BrowserControls.HIDDEN, BrowserControls.mapConstraints(BrowserControls.HIDDEN));
    }

    @Test
    public void textBoxPinsTheToolbarsOnlyOutsideFullscreen() {
        BrowserControls.setFullscreen(false);
        assertTrue(BrowserControls.pinsForTextBox(true));
        assertFalse(BrowserControls.pinsForTextBox(false));
        BrowserControls.setFullscreen(true);
        assertFalse(BrowserControls.pinsForTextBox(true));
        // Peeking shows the toolbars for a moment; a text box must not keep them after it.
        BrowserControls.setHidden(false);
        assertFalse(BrowserControls.pinsForTextBox(true));
        BrowserControls.setFullscreen(false);
    }

    @Test
    public void twoFingersDownFireOnce() {
        TwoFingerSwipe swipe = new TwoFingerSwipe();
        assertFalse(swipe.onEvent(TwoFingerSwipe.DOWN, 1, 100, 500, 0, 0, MIN));
        assertFalse(swipe.onEvent(TwoFingerSwipe.POINTER_DOWN, 2, 100, 500, 300, 510, MIN));
        assertFalse(swipe.onEvent(TwoFingerSwipe.MOVE, 2, 100, 550, 300, 560, MIN));
        assertTrue(swipe.onEvent(TwoFingerSwipe.MOVE, 2, 100, 610, 300, 620, MIN));
        assertFalse(swipe.onEvent(TwoFingerSwipe.MOVE, 2, 100, 700, 300, 710, MIN));
        assertFalse(swipe.onEvent(TwoFingerSwipe.UP, 1, 100, 700, 0, 0, MIN));
        // A new gesture fires again.
        swipe.onEvent(TwoFingerSwipe.DOWN, 1, 100, 500, 0, 0, MIN);
        swipe.onEvent(TwoFingerSwipe.POINTER_DOWN, 2, 100, 500, 300, 500, MIN);
        assertTrue(swipe.onEvent(TwoFingerSwipe.MOVE, 2, 100, 620, 300, 620, MIN));
    }

    @Test
    public void pinchUpAndOneFingerDoNotFire() {
        TwoFingerSwipe swipe = new TwoFingerSwipe();
        // Pinch: the fingers spread apart while moving down.
        swipe.onEvent(TwoFingerSwipe.DOWN, 1, 100, 500, 0, 0, MIN);
        swipe.onEvent(TwoFingerSwipe.POINTER_DOWN, 2, 100, 500, 300, 500, MIN);
        assertFalse(swipe.onEvent(TwoFingerSwipe.MOVE, 2, 20, 620, 380, 620, MIN));
        assertFalse(swipe.onEvent(TwoFingerSwipe.MOVE, 2, 100, 700, 300, 700, MIN));
        // Swipe up.
        swipe.onEvent(TwoFingerSwipe.DOWN, 1, 100, 500, 0, 0, MIN);
        swipe.onEvent(TwoFingerSwipe.POINTER_DOWN, 2, 100, 500, 300, 500, MIN);
        assertFalse(swipe.onEvent(TwoFingerSwipe.MOVE, 2, 100, 300, 300, 300, MIN));
        // Only one finger moves far enough.
        swipe.onEvent(TwoFingerSwipe.DOWN, 1, 100, 500, 0, 0, MIN);
        swipe.onEvent(TwoFingerSwipe.POINTER_DOWN, 2, 100, 500, 300, 500, MIN);
        assertFalse(swipe.onEvent(TwoFingerSwipe.MOVE, 2, 100, 650, 300, 540, MIN));
        // Three fingers.
        swipe.onEvent(TwoFingerSwipe.DOWN, 1, 100, 500, 0, 0, MIN);
        swipe.onEvent(TwoFingerSwipe.POINTER_DOWN, 2, 100, 500, 300, 500, MIN);
        swipe.onEvent(TwoFingerSwipe.POINTER_DOWN, 3, 100, 500, 300, 500, MIN);
        assertFalse(swipe.onEvent(TwoFingerSwipe.MOVE, 3, 100, 650, 300, 650, MIN));
    }
}
