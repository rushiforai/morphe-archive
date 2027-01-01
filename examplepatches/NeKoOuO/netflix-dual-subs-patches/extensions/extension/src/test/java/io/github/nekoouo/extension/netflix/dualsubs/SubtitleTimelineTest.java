package io.github.nekoouo.extension.netflix.dualsubs;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertEquals;

public class SubtitleTimelineTest {

    @Test
    public void resolvesOverlappingCuesAndSortsInput() {
        SubtitleTimeline tl = new SubtitleTimeline(Arrays.asList(
                new SubtitleCue(3000L, 6000L, "B"),
                new SubtitleCue(1000L, 8000L, "A"),
                new SubtitleCue(4000L, 5000L, "C"),
                new SubtitleCue(5000L, 5000L, "ZERO"),
                new SubtitleCue(6000L, 2000L, "INVALID")
        ));

        assertEquals(3, tl.size());
        assertEquals("", tl.getTextAt(999L));
        assertEquals("A", tl.getTextAt(1000L));
        assertEquals("A\nB", tl.getTextAt(3500L));
        assertEquals("A\nB\nC", tl.getTextAt(4500L));
        assertEquals("A\nB", tl.getTextAt(5000L));
        assertEquals("A", tl.getTextAt(6000L));
        assertEquals("", tl.getTextAt(8000L));
    }

    @Test
    public void appliesPositiveAndNegativeOffsets() {
        SubtitleTimeline tl = new SubtitleTimeline(Collections.singletonList(
                new SubtitleCue(2000L, 4000L, "Hello")
        ));

        assertEquals("", tl.getTextAt(1750L, 0L));
        assertEquals("Hello", tl.getTextAt(1750L, 250L));
        assertEquals("", tl.getTextAt(2000L, -250L));
        assertEquals("Hello", tl.getTextAt(2250L, -250L));
    }
}
