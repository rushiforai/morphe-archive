package dev.jason.gboardpatches.extension.spaceswipe;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

public final class GboardSpaceSwipeLanguageRuntimeTest {
    @Test public void shortOrMissingSwipesDoNotSwitch() {
        assertEquals(0, GboardSpaceSwipeLanguageRuntime.direction(null));
        assertEquals(0, GboardSpaceSwipeLanguageRuntime.direction(1));
        assertEquals(0, GboardSpaceSwipeLanguageRuntime.direction(-1));
        assertEquals(0, GboardSpaceSwipeLanguageRuntime.direction("3"));
    }

    @Test public void swipeDirectionFollowsTheStepSign() {
        assertEquals(1, GboardSpaceSwipeLanguageRuntime.direction(2));
        assertEquals(-1, GboardSpaceSwipeLanguageRuntime.direction(-7));
    }

    @Test public void nextLanguageWrapsAround() {
        assertEquals(1, GboardSpaceSwipeLanguageRuntime.next(0, 3, 1));
        assertEquals(0, GboardSpaceSwipeLanguageRuntime.next(2, 3, 1));
        assertEquals(2, GboardSpaceSwipeLanguageRuntime.next(0, 3, -1));
    }

    private static final int START = GboardSpaceSwipeLanguageRuntime.SCRUB_MOVE_START;
    private static final int MOVE = GboardSpaceSwipeLanguageRuntime.SCRUB_MOVE;
    private static final int FINISH = GboardSpaceSwipeLanguageRuntime.SCRUB_MOVE_FINISH;
    private static final int CANCEL = GboardSpaceSwipeLanguageRuntime.SCRUB_MOVE_CANCEL;

    private final List<Integer> switched = new ArrayList<>();

    private boolean send(int code, Object steps, boolean takeOver) {
        return GboardSpaceSwipeLanguageRuntime.handle(code, steps, () -> takeOver,
                switched::add);
    }

    @Test public void takenOverSwipeIsConsumedAndSwitchesAtTheEnd() {
        assertTrue(send(START, null, true));
        assertTrue(send(MOVE, 3, true));
        assertTrue(switched.isEmpty());
        assertTrue(send(FINISH, -3, true));
        assertEquals(List.of(-1), switched);
        // The swipe is over: a later move belongs to nobody here.
        assertFalse(send(MOVE, 3, true));
    }

    @Test public void declinedSwipeStillMovesTheCursor() {
        assertFalse(send(START, null, false));
        assertFalse(send(MOVE, 3, false));
        assertFalse(send(FINISH, 3, false));
        assertTrue(switched.isEmpty());
    }

    @Test public void cancelledOrShortSwipesDoNotSwitch() {
        assertTrue(send(START, null, true));
        assertTrue(send(CANCEL, null, true));
        assertTrue(send(START, null, true));
        assertTrue(send(FINISH, 1, true));
        assertTrue(switched.isEmpty());
        assertFalse(send(62, " ", true));
    }

    @Test public void eventsWithoutAnImeAreIgnored() {
        assertFalse(GboardSpaceSwipeLanguageRuntime.onInput(new Object(), new Object()));
        assertFalse(GboardSpaceSwipeLanguageRuntime.onInput(null, null));
    }
}
