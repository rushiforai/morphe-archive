package app.southstar21.extension.youtubemusic.library;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class FilterWaitTest {
    @Test
    public void waitsWhileTheFilterIsComing() {
        assertFalse(FilterWait.over(1000, 1000, 0, true));
        assertFalse(FilterWait.over(1000, 1500, 0, true));
    }

    @Test
    public void showsOnceTheOldListIsGone() {
        assertFalse(FilterWait.over(1000, 1100, 1100, true));
        assertTrue(FilterWait.over(1000, 1100 + FilterWait.FADE_MS, 1100, true));
    }

    @Test
    public void showsAtOnceWhenTheFilterWontCome() {
        assertTrue(FilterWait.over(1000, 1001, 0, false));
    }

    @Test
    public void neverLongerThanAMoment() {
        assertTrue(FilterWait.MAX_MS <= 1500);
        assertTrue(FilterWait.over(1000, 1000 + FilterWait.MAX_MS, 0, true));
        // Nor for a filter that shows late.
        assertTrue(FilterWait.over(1000, 1000 + FilterWait.MAX_MS, 1000 + FilterWait.MAX_MS - 1, true));
        // A clock that went back doesn't hold it either.
        assertTrue(FilterWait.over(1000, 900, 0, true));
    }
}
