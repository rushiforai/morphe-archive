package io.github.jibrilfr.truequeue.extension.search;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.view.MotionEvent;

import org.junit.Test;

public class ListTouchTest {

    private static final int DOWN = MotionEvent.ACTION_DOWN, MOVE = MotionEvent.ACTION_MOVE;
    private static final int UP = MotionEvent.ACTION_UP, CANCEL = MotionEvent.ACTION_CANCEL;

    private final ListTouch touch = new ListTouch(10, 100);

    @Test
    public void aBackGestureKeepsTheKeyboard() {
        assertFalse(touch.endsTyping(DOWN, 1000, 500));
        assertFalse(touch.endsTyping(MOVE, 960, 505));
        assertFalse(touch.endsTyping(MOVE, 700, 530));
        assertFalse(touch.endsTyping(CANCEL, 700, 530));
    }

    @Test
    public void aScrollClosesTheKeyboardOnce() {
        touch.endsTyping(DOWN, 500, 500);
        assertFalse(touch.endsTyping(MOVE, 500, 440));
        assertTrue(touch.endsTyping(MOVE, 510, 400));
        assertFalse(touch.endsTyping(MOVE, 510, 300));
        assertFalse(touch.endsTyping(UP, 510, 300));
    }

    @Test
    public void aSmallOrSidewaysMoveKeepsTheKeyboard() {
        touch.endsTyping(DOWN, 500, 500);
        assertFalse(touch.endsTyping(MOVE, 500, 550));
        assertFalse(touch.endsTyping(UP, 500, 550));

        touch.endsTyping(DOWN, 100, 500);
        assertFalse(touch.endsTyping(MOVE, 400, 610));
        assertFalse(touch.endsTyping(UP, 400, 610));
    }

    @Test
    public void aTapClosesTheKeyboard() {
        touch.endsTyping(DOWN, 500, 500);
        touch.endsTyping(MOVE, 503, 498);
        assertTrue(touch.endsTyping(UP, 503, 498));
    }

    @Test
    public void eachTouchStartsAgain() {
        touch.endsTyping(DOWN, 500, 500);
        assertTrue(touch.endsTyping(MOVE, 500, 700));
        touch.endsTyping(DOWN, 500, 700);
        assertFalse(touch.endsTyping(MOVE, 500, 720));
        assertTrue(touch.endsTyping(MOVE, 500, 900));
    }
}
