package app.morphe.extension.sabp.read

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Narration.decide: where Narrate skipped passages cuts out, and where it must not start again. */
class NarrationTest {
    private val stop = 100_000L

    @Test
    fun armsShortlyBeforeTheCutOut() {
        assertEquals(Narration.NONE, Narration.decide(stop - 3_000, stop, stop + 20_000, 1f))
        assertEquals(Narration.ARM, Narration.decide(stop - 2_000, stop, stop + 20_000, 1f))
        // Faster playback arms earlier, so the fine watch is running before the cut-out.
        assertEquals(Narration.ARM, Narration.decide(stop - 4_000, stop, stop + 20_000, 2f))
    }

    @Test
    fun playingFromInsideTheGapStartsAtOnce() {
        assertEquals(Narration.START, Narration.decide(stop + 300, stop, stop + 13_000, 1f))
        assertEquals(Narration.START, Narration.decide(stop + 12_000, stop, stop + 13_000, 1f))
    }

    @Test
    fun thePickUpIsNeverAStart() {
        // After the clip, SABP plays on from the pick-up: that mustn't start the same clip again,
        // also where the pick-up is the cut-out itself (common: the narration's own pause is cut).
        assertEquals(Narration.NONE, Narration.decide(stop + 13_000, stop, stop + 13_000, 1f))
        assertEquals(Narration.NONE, Narration.decide(stop, stop, stop, 1f))
        assertEquals(Narration.NONE, Narration.decide(stop + 800, stop, stop, 1f))
    }

    @Test
    fun farAfterIsNothing() {
        assertEquals(Narration.NONE, Narration.decide(stop + 60_000, stop, stop + 13_000, 1f))
    }

    @Test
    fun aCrossingFromTheCutOutIsThePickUp() {
        // Under a clip SABP sits at the cut-out in whole seconds, so it can read up to a second before it.
        assertTrue(Narration.afterCut(stop - 999, stop))
        assertTrue(Narration.afterCut(stop + 13_000, stop))
        // Playing from earlier than that ran into the passage again.
        assertFalse(Narration.afterCut(stop - 1_500, stop))
    }
}
