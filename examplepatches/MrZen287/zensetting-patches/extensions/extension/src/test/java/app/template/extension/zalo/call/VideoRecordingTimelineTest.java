package app.template.extension.zalo.call;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class VideoRecordingTimelineTest {
    private static final long S = 1_000_000_000L;

    @Test
    public void pausesAreRemovedFromRecordedTime() {
        PauseTimeline timeline = new PauseTimeline(100 * S, false);
        timeline.pause(102 * S);
        assertTrue(timeline.isPaused());
        timeline.resume(105 * S);
        assertFalse(timeline.isPaused());
        assertEquals(7 * S, timeline.recordedNs(110 * S));
        assertEquals(0, timeline.pausedBefore(1 * S));
        assertEquals(1 * S, timeline.pausedBefore(3 * S));
        assertEquals(3 * S, timeline.pausedBefore(6 * S));
        assertArrayEquals(new long[] { 2 * S, 5 * S }, timeline.cuts());
    }

    @Test
    public void startingPausedCutsTheBeginningAndAnOpenPauseRunsToTheEnd() {
        PauseTimeline timeline = new PauseTimeline(0, true);
        timeline.resume(4 * S);
        timeline.pause(9 * S);
        assertEquals(5 * S, timeline.recordedNs(20 * S));
        assertArrayEquals(new long[] { 0, 4 * S, 9 * S, Long.MAX_VALUE }, timeline.cuts());
    }

    @Test
    public void keptSegmentsSkipCutRanges() {
        // 16 kHz mono 16-bit: 32000 bytes per second, 10 s of data.
        long[] kept = VideoRecordingSaver.keptSegments(320_000, 2, 32_000, new long[] { 2 * S, 5 * S });
        assertArrayEquals(new long[] { 0, 64_000, 160_000, 160_000 }, kept);
    }

    @Test
    public void keptSegmentsHandleOpenEndAndNoCuts() {
        assertArrayEquals(new long[] { 0, 320_000 }, VideoRecordingSaver.keptSegments(320_000, 2, 32_000, null));
        assertArrayEquals(new long[] { 32_000, 96_000 },
            VideoRecordingSaver.keptSegments(320_000, 2, 32_000, new long[] { 0, 1 * S, 4 * S, Long.MAX_VALUE }));
    }

    @Test
    public void keptSegmentsAlignToSampleFrames() {
        // Stereo 16-bit: 4-byte frames; 0.5 s at 44.1 kHz = 88200 bytes, already aligned.
        long[] kept = VideoRecordingSaver.keptSegments(176_400 * 2, 4, 176_400, new long[] { S / 2, S });
        assertEquals(0, kept[0]);
        assertEquals(88_200, kept[1]);
        assertEquals(176_400, kept[2]);
        assertEquals(0, kept[1] % 4);
    }
}