package app.southstar21.extension.x.navbar;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PageWatchTest {
    private final PageWatch watch = new PageWatch();

    @Test
    public void aStillPageIsToldOnce() {
        assertTrue(watch.changed(1, 1, true, false));
        assertFalse(watch.changed(1, 1, true, true));
        assertFalse(watch.changed(1, 1, false, false));
    }

    @Test
    public void ourOwnFramesDontCount() {
        watch.changed(1, 1, true, false);
        for (int i = 0; i < 100; i++) assertFalse(watch.changed(1, 1, true, true));
    }

    @Test
    public void scrollingRecordingAndMovingDo() {
        watch.changed(1, 1, true, false);
        assertTrue("scrolled", watch.changed(1, 1, true, false));
        assertTrue("recorded", watch.changed(2, 1, true, true));
        assertTrue("moved", watch.changed(2, 2, false, true));
    }

    /** Should X record its page because of our frames, that comes to an end. */
    @Test
    public void anEchoStops() {
        int told = 0;
        boolean asked = watch.changed(0, 1, true, false);
        for (int i = 1; asked && i < 1000; i++) {
            told++;
            asked = watch.changed(i, 1, true, true);
        }
        assertEquals(PageWatch.ECHOES, told);
    }

    /** A page that is recorded on every frame (something plays in it) goes on being followed. */
    @Test
    public void aPlayingPageIsFollowed() {
        int told = 0;
        boolean own = false;
        for (int i = 0; i < 1000; i++) {
            own = watch.changed(i, 1, true, own);
            if (own) told++;
        }
        assertTrue("told " + told, told > 850);
    }
}
