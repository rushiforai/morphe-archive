package app.southstar21.extension.youtubemusic.liquidglass;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class CoverBlendTest {
    /** The page's wash over the blurred cover leaves this of it. */
    private static final float WASHED = 1f - 0x8C / 255f;

    @Test
    public void fadesFromNothingToAll() {
        assertEquals(0f, CoverBlend.smooth(-1f), 0f);
        assertEquals(0f, CoverBlend.smooth(0f), 0f);
        assertEquals(0.5f, CoverBlend.smooth(0.5f), 0.001f);
        assertEquals(1f, CoverBlend.smooth(1f), 0f);
        assertEquals(1f, CoverBlend.smooth(3f), 0f);
        for (float t = 0f; t < 1f; t += 0.01f) assertTrue(CoverBlend.smooth(t + 0.01f) >= CoverBlend.smooth(t));
    }

    @Test
    public void contrastIsTheStandardOne() {
        assertEquals(21f, CoverBlend.contrast(1f, 0f), 0.01f);
        assertEquals(1f, CoverBlend.contrast(0.4f, 0.4f), 0.001f);
        assertEquals(4.54f, CoverBlend.contrast(1f, 0x76 / 255f), 0.01f);
    }

    @Test
    public void textReadsOverEveryCover() {
        float artistMax = CoverBlend.brightestBehind(CoverBlend.ARTIST_ALPHA);
        float timeMax = CoverBlend.brightestUnder(CoverBlend.TIME_GREY);
        for (int g = 0; g <= 255; g++) {
            float cover = g / 255f * WASHED;
            float behindArtist = cover * CoverBlend.dim(cover, artistMax);
            float a = CoverBlend.ARTIST_ALPHA;
            assertTrue(CoverBlend.contrast(a + (1 - a) * behindArtist, behindArtist) >= 4.49f);
            assertTrue(CoverBlend.contrast(1f, behindArtist) >= 4.49f);
            float behindTimes = cover * CoverBlend.dim(cover, timeMax);
            assertTrue(CoverBlend.contrast(CoverBlend.TIME_GREY, behindTimes) >= 4.49f);
        }
    }

    @Test
    public void darkCoversStayAsTheyAre() {
        assertEquals(1f, CoverBlend.dim(0.1f, 0.25f), 0f);
        assertEquals(0f, CoverBlend.shade(0.1f, 0.25f), 0f);
        assertEquals(0.5f, CoverBlend.dim(0.5f, 0.25f), 0.001f);
    }

    @Test
    public void greyIsAsBrightAsTheColor() {
        assertEquals(1f, CoverBlend.grey(0xFFFFFFFF), 0.001f);
        assertEquals(0f, CoverBlend.grey(0xFF000000), 0f);
        assertEquals(0x80 / 255f, CoverBlend.grey(0xFF808080), 0.001f);
        assertTrue(CoverBlend.grey(0xFF00FF00) > CoverBlend.grey(0xFF0000FF));
    }

    @Test
    public void aPagerLeftOnACoverRests() {
        // The second frame at 0 with no finger.
        assertTrue(CoverBlend.rests(false, true, 0f, 0f, false));
        // It goes on resting with a finger down that hasn't moved it.
        assertTrue(CoverBlend.rests(true, true, 0f, 0f, true));
    }

    @Test
    public void aSwipedPagerDoesNotRest() {
        // The first frame at 0, a finger holding it there, a page that's still moving, another page.
        assertFalse(CoverBlend.rests(false, true, 0f, 30f, false));
        assertFalse(CoverBlend.rests(false, true, 0f, 0f, true));
        assertFalse(CoverBlend.rests(true, true, -3f, 0f, true));
        assertFalse(CoverBlend.rests(true, false, 0f, 0f, false));
        assertFalse(CoverBlend.rests(false, true, 1080f, 1080f, false));
    }

    @Test
    public void theRowsShadeNeverEndsInAButton() {
        // The phone: the row down to 303, 24 dp of 3.5 px each.
        float rowEnd = 303f, reach = 84f;
        for (float y = 0f; y <= rowEnd + reach; y++) assertEquals(1f, CoverBlend.rowShade(y, rowEnd, reach), 0f);
        for (float y = rowEnd; y < rowEnd + 3 * reach; y++) {
            float step = CoverBlend.rowShade(y, rowEnd, reach) - CoverBlend.rowShade(y + 1, rowEnd, reach);
            assertTrue(step >= 0f && step < 0.03f);
        }
        assertEquals(0f, CoverBlend.rowShade(rowEnd + 2 * reach, rowEnd, reach), 0f);
    }

    @Test
    public void everyRowHasItsBrightest() {
        float[] rows = CoverBlend.rows(new int[]{0xFF000000, 0xFF333333, 0xFFFFFFFF, 0xFF000000, 0xFF101010, 0xFF808080}, 2, 0);
        assertEquals(3, rows.length);
        assertEquals(0x33 / 255f, rows[0], 0.001f);
        assertEquals(1f, rows[1], 0.001f);
        assertEquals(0x80 / 255f, rows[2], 0.001f);
        assertEquals(0x33 / 255f, CoverBlend.brightest(rows, 0f, 0.33f), 0.001f);
        assertEquals(1f, CoverBlend.brightest(rows, 0f, 1f), 0.001f);
        assertEquals(0x80 / 255f, CoverBlend.brightest(rows, 0.67f, 1f), 0.001f);
        assertEquals(0x33 / 255f, CoverBlend.rows(new int[]{0xFFFFFFFF, 0xFF333333, 0xFFFFFFFF}, 3, 1)[0], 0.001f);
        // Off the picture: its nearest row.
        assertEquals(0x33 / 255f, CoverBlend.brightest(rows, -2f, -1f), 0.001f);
        assertEquals(0x80 / 255f, CoverBlend.brightest(rows, 1.5f, 2f), 0.001f);
    }

    @Test
    public void crossfadeKeepsTheMask() {
        for (float mask = 0f; mask <= 1f; mask += 0.05f) {
            for (float t = 0f; t < 1f; t += 0.05f) {
                float old = CoverBlend.before(mask, t), now = mask * t;
                assertEquals(1f - mask, (1f - old) * (1f - now), 0.001f);
            }
            assertEquals(mask, CoverBlend.before(mask, 0f), 0.001f);
            if (mask < 0.99f) assertEquals(0f, CoverBlend.before(mask, 1f), 0.001f);
        }
    }
}
