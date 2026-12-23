package app.ayham.extension.music.automix;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;

/** playback.md "With other features", best-mix.md rule 9.6: the rules that only show when two features meet. */
public class WithOtherFeaturesTest {
    @Test
    public void nothingIsSkippedDuringAMixNorWhereItBroughtTheSongIn() {
        assertTrue("during a mix", Automix.heldPart(true, false, 0, Double.NaN, 100, 110));
        // brought in at 2.8 s, left at 16 s
        assertTrue("the part it came in at", Automix.heldPart(false, true, 2.8, 16, 0, 10));
        assertTrue("the part it was left in", Automix.heldPart(false, true, 2.8, 16, 12, 20));
        assertFalse("a later part", Automix.heldPart(false, true, 2.8, 16, 60, 70));
        assertFalse("a part before it", Automix.heldPart(false, true, 20, 34, 0, 10));
        assertFalse("a song no mix brought in", Automix.heldPart(false, false, 2.8, 16, 0, 10));
    }

    @Test
    public void aSkippedEndIsWhereTheSongEnds() {
        assertEquals(180, Automix.endBefore(200, 180, 199.5, Double.NaN), 0);
        assertEquals("not to the end", 200, Automix.endBefore(200, 150, 170, Double.NaN), 0);
        assertEquals("most of the song", 200, Automix.endBefore(200, 60, 200, Double.NaN), 0);
        assertEquals("a saved mix going out later keeps its place", 200, Automix.endBefore(200, 180, 200, 185), 0);
        assertEquals("a saved mix before it", 180, Automix.endBefore(200, 180, 200, 150), 0);
    }

    @Test
    public void pressedAgainThePlaylistsOrderIsTheFirstPress() {
        assertEquals(Arrays.asList("a", "b", "c", "d", "new"),
                BestMix.inOrderOf(Arrays.asList("a", "b", "c", "d"), Arrays.asList("c", "a", "new", "d", "b")));
    }
}
