package app.southstar21.extension.pinterest.bar;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Test;

public class ListRoomTest {
    /** 54, 76, 96 and 64 dp at 3.5 px each. */
    private static final int[] HEIGHTS = {189, 266, 336, 224};

    @After
    public void gone() {
        ListRoom.set(0);
    }

    @Test
    public void onlyTheBarsHeightsStandForTheBar() {
        assertTrue(ListRoom.isBarHeight(266, HEIGHTS));
        assertTrue(ListRoom.isBarHeight(188, HEIGHTS));
        assertFalse(ListRoom.isBarHeight(0, HEIGHTS));
        assertFalse(ListRoom.isBarHeight(200, HEIGHTS));
        // A height this version of Pinterest doesn't have.
        assertFalse(ListRoom.isBarHeight(0, new int[]{0, 0}));
    }

    @Test
    public void aListNeverGetsLessThanPinterestGaveIt() {
        assertEquals(336, ListRoom.raised(336, 280));
        assertEquals(280, ListRoom.raised(189, 280));
        assertEquals(189, ListRoom.raised(189, 0));
    }

    @Test
    public void withoutTheFloatingBarPagesHearPinterestsOwnHeight() {
        assertEquals(266, ListRoom.reserved(266, 0));
        ListRoom.set(300);
        assertEquals(300, ListRoom.reserved(266, 0));
        // Before Pinterest has laid its bar out it has none.
        assertEquals(0, ListRoom.reserved(0, 0));
    }

    @Test
    public void aBoardsBannerStandsOverTheTallerBar() {
        // 20 dp of gap and 76 dp of bar, which Pinterest adds up.
        float gap = 70, bar = 266;
        assertEquals(336f, ListRoom.bannerGap(gap, 0) + ListRoom.bannerBar(bar, 0), 0f);
        assertEquals(336f, ListRoom.bannerGap(gap, 200) + ListRoom.bannerBar(bar, 200), 0f);
        assertEquals(470f, ListRoom.bannerGap(gap, 400) + ListRoom.bannerBar(bar, 400), 0f);
        // Pinterest's bar went away on its own: ours may still be there.
        assertEquals(470f, ListRoom.bannerGap(gap, 400), 0f);
    }

    @Test
    public void anUploadComesOnTop() {
        ListRoom.set(300);
        assertEquals(500, ListRoom.reserved(700, 200));
    }
}
