package app.tweakbox.extension.reddit;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class SearchTabScrollTest {
    @Test
    public void firstTabStaysAtStart() {
        assertEquals(0, SearchTabScroll.centeredOffset(0, 200, 2000, 1000));
        assertEquals(0, SearchTabScroll.centeredOffset(150, 200, 2000, 1000));
    }

    @Test
    public void offScreenRightTabClampsToMaxScroll() {
        assertEquals(1000, SearchTabScroll.centeredOffset(1800, 200, 2000, 1000));
        assertEquals(1000, SearchTabScroll.centeredOffset(2500, 200, 2000, 1000));
    }

    @Test
    public void middleTabCentersInViewport() {
        assertEquals(500, SearchTabScroll.centeredOffset(900, 200, 2000, 1000));
        assertEquals(650, SearchTabScroll.centeredOffset(1050, 200, 2000, 1000));
        assertEquals(400, SearchTabScroll.centeredOffset(900, 100, 2000, 900));
    }

    @Test
    public void nonScrollableStripReturnsZero() {
        assertEquals(0, SearchTabScroll.centeredOffset(900, 200, 1000, 0));
        assertEquals(0, SearchTabScroll.centeredOffset(900, 200, 1000, -50));
    }

    @Test
    public void negativeAndDegenerateWidthsAreClampedSafely() {
        assertEquals(0, SearchTabScroll.centeredOffset(500, 200, 0, 500));
        assertEquals(0, SearchTabScroll.centeredOffset(500, 200, -100, 500));
        assertEquals(0, SearchTabScroll.centeredOffset(500, 200, 400, 500));
        assertEquals(0, SearchTabScroll.centeredOffset(500, 200, 400, 400));
        assertEquals(400, SearchTabScroll.centeredOffset(900, -50, 2000, 1000));
        assertEquals(0, SearchTabScroll.centeredOffset(-300, 200, 2000, 1000));
    }
}
