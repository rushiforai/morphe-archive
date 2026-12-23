package app.ayham.extension.music.features;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class SwipePagesTest {
    @Test
    public void thePagesInViewAreDrawnAndTheNeighboursAtRestAreNot() {
        assertTrue(SwipePages.onScreen(0, 1080));
        assertTrue(SwipePages.onScreen(-600, 1080));
        assertTrue(SwipePages.onScreen(1000, 1080));
        assertFalse(SwipePages.onScreen(1080, 1080));
        assertFalse(SwipePages.onScreen(-1080, 1080));
    }

    @Test
    public void aPagerThatIsNotThereIsNoSwipe() {
        assertFalse(SwipePages.read(null, 1080, false));
        assertFalse(SwipePages.any());
        assertTrue(Float.isNaN(SwipePages.homeOffset()));
    }
}
