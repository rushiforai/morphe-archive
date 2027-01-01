package io.github.jibrilfr.truequeue.extension.search;

import android.view.MotionEvent;

/**
 * Tells when a touch on the results means that the user is done typing: a tap on a result, or a real scroll.
 *
 * <p>The back gesture of Android also starts with a touch, that is cancelled once Android knows what it is.
 */
final class ListTouch {

    private final float tapDistance;
    private final float scrollDistance;
    private float startX;
    private float startY;
    private boolean moved;
    private boolean scrolled;

    /**
     * @param tapDistance    How far the finger can move during a tap, in pixels.
     * @param scrollDistance How far it has to go up or down for a scroll that is not an accident, in pixels.
     */
    ListTouch(float tapDistance, float scrollDistance) {
        this.tapDistance = tapDistance;
        this.scrollDistance = scrollDistance;
    }

    /** @return If the keyboard has to close now. It is only told once by touch. */
    boolean endsTyping(int action, float x, float y) {
        final float sideways = Math.abs(x - startX);
        final float along = Math.abs(y - startY);
        switch (action) {
            case MotionEvent.ACTION_DOWN -> {
                startX = x;
                startY = y;
                moved = false;
                scrolled = false;
            }
            case MotionEvent.ACTION_MOVE -> {
                moved |= Math.max(sideways, along) > tapDistance;
                if (!scrolled && along >= scrollDistance && along > sideways) {
                    scrolled = true;
                    return true;
                }
            }
            case MotionEvent.ACTION_UP -> {
                return !moved;
            }
            default -> {
            }
        }
        return false;
    }
}
