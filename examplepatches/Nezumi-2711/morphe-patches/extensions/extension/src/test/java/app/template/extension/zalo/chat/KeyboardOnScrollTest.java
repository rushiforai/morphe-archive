package app.template.extension.zalo.chat;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class KeyboardOnScrollTest {
    private final KeyboardOnScroll.Drag drag = new KeyboardOnScroll.Drag();

    @Test
    public void onlyADragTowardsOlderMessagesCounts() {
        assertFalse(drag.scrolled(-100, 24));
        drag.stateChanged(2);
        assertFalse(drag.scrolled(-100, 24));
        drag.stateChanged(KeyboardOnScroll.Drag.DRAGGING);
        assertFalse(drag.scrolled(100, 24));
        assertFalse(drag.scrolled(-20, 24));
        assertTrue(drag.scrolled(-4, 24));
    }

    @Test
    public void firesOncePerDrag() {
        drag.stateChanged(KeyboardOnScroll.Drag.DRAGGING);
        assertTrue(drag.scrolled(-30, 24));
        assertFalse(drag.scrolled(-30, 24));
        drag.stateChanged(KeyboardOnScroll.Drag.DRAGGING);
        assertTrue(drag.scrolled(-30, 24));
    }

    @Test
    public void turningAroundStartsAgain() {
        drag.stateChanged(KeyboardOnScroll.Drag.DRAGGING);
        assertFalse(drag.scrolled(-20, 24));
        assertFalse(drag.scrolled(5, 24));
        assertFalse(drag.scrolled(-20, 24));
    }
}
