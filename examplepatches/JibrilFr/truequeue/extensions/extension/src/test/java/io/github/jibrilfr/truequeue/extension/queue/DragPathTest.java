package io.github.jibrilfr.truequeue.extension.queue;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class DragPathTest {

    private final DragPath path = new DragPath();

    @Test
    public void comingBackFromBelowChangesNothing() {
        path.move(3, 4);
        assertFalse(path.isBack(4));
        path.move(4, 3);
        assertTrue(path.isBack(3));
    }

    @Test
    public void comingBackFromAboveIsADrag() {
        path.move(3, 2);
        path.move(2, 3);
        assertFalse(path.isBack(3));
    }

    @Test
    public void eachDragStartsAgain() {
        path.move(3, 2);
        path.end();
        path.move(5, 6);
        path.move(6, 5);
        assertTrue(path.isBack(5));
    }
}
