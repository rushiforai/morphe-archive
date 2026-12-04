package app.morphed.extension.twitch.musicfilter;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

/** A song is decoded in parts at once; the parts must meet with no packet lost or doubled. */
public class DecoderPartsTest {
    @Test
    public void aFourMinuteSongIsDecodedInFourEqualParts() {
        assertArrayEquals(new long[]{0, 60_000_000L, 120_000_000L, 180_000_000L},
                AndroidDecoder.partStarts(240_000_000L));
    }

    @Test
    public void aShortSongHasFewerPartsEachAtLeastHalfAMinute() {
        assertArrayEquals(new long[]{0, 30_000_000L, 60_000_000L}, AndroidDecoder.partStarts(90_000_000L));
        assertArrayEquals(new long[]{0, 30_000_000L}, AndroidDecoder.partStarts(60_000_000L));
        assertArrayEquals(new long[]{0}, AndroidDecoder.partStarts(59_000_000L));
    }

    @Test
    public void anUnknownLengthIsDecodedInOnePart() {
        assertArrayEquals(new long[]{0}, AndroidDecoder.partStarts(0));
    }

    @Test
    public void aLongSongStillHasAtMostFourParts() {
        assertEquals(AndroidDecoder.MAX_PARTS, AndroidDecoder.partStarts(11 * 60_000_000L).length);
    }

    @Test
    public void thePartsTogetherKeepEveryPacketOnce() {
        // 20 ms Opus packets of a 4 min 3 s song, as both neighbours' decoders see them (the same times)
        long duration = 243_000_000L;
        long[] starts = AndroidDecoder.partStarts(duration);
        List<Long> kept = new ArrayList<>();
        for (int part = 0; part < starts.length; part++) {
            long start = part == 0 ? Long.MIN_VALUE : starts[part];
            long end = part + 1 < starts.length ? starts[part + 1] : Long.MAX_VALUE;
            // each part after the first is fed from the preroll before its start
            long from = part == 0 ? -6_500L : starts[part] - AndroidDecoder.PREROLL_US;
            for (long packet = Math.floorDiv(from, 20_000L) * 20_000L - 6_500L; packet < duration; packet += 20_000L) {
                if (packet < from) continue;
                AndroidDecoder.Take take = AndroidDecoder.take(packet, start, end);
                if (take == AndroidDecoder.Take.END) break;
                if (take == AndroidDecoder.Take.KEEP) kept.add(packet);
            }
        }
        for (int i = 1; i < kept.size(); i++) {
            assertEquals("packets follow one another at " + i, 20_000L, kept.get(i) - kept.get(i - 1));
        }
        assertEquals("the first packet (timed before 0) is kept", -6_500L, (long) kept.get(0));
        assertEquals((duration + 6_500L + 19_999L) / 20_000L, kept.size());
    }

    @Test
    public void aPartGoesAheadOnlyWhenItsReadingStartsBeforeItsPreRollAndNotFarBefore() {
        long preRoll = 60_000_000L - AndroidDecoder.PREROLL_US;
        assertTrue("landed in the margin before", AndroidDecoder.landedWell(preRoll - 990_000L, preRoll));
        assertTrue("exactly on it", AndroidDecoder.landedWell(preRoll, preRoll));
        // Android's WebM reader lands on the first packet at or after the time asked: hence the margin
        assertFalse("after it: the decoder wouldn't have settled", AndroidDecoder.landedWell(preRoll + 6_500L, preRoll));
        assertFalse("nowhere", AndroidDecoder.landedWell(-1, preRoll));
        assertFalse("the seek was ignored (the file's start)", AndroidDecoder.landedWell(0, preRoll));
    }

    @Test
    public void aPacketAtTheSeamBelongsToTheLaterPart() {
        assertEquals(AndroidDecoder.Take.END, AndroidDecoder.take(60_000_000L, 0, 60_000_000L));
        assertEquals(AndroidDecoder.Take.KEEP, AndroidDecoder.take(60_000_000L, 60_000_000L, 120_000_000L));
        assertEquals(AndroidDecoder.Take.SKIP, AndroidDecoder.take(59_980_000L, 60_000_000L, 120_000_000L));
    }
}
