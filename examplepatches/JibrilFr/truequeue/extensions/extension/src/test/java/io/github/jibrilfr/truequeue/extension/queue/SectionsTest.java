package io.github.jibrilfr.truequeue.extension.queue;

import static org.junit.Assert.assertEquals;

import io.github.jibrilfr.truequeue.extension.queue.QueueSections.Sections;

import org.junit.Test;

import java.util.List;

public class SectionsTest {

    @Test
    public void theTitlesAreAboveTheFirstSongOfEachPart() {
        assertEquals(new Sections(8L, 2L, 2, false), Sections.of(List.of(8L, 9L, 2L, 3L), 2, false, null));
        assertEquals("nothing after", new Sections(8L, null, 1, false), Sections.of(List.of(8L), 1, false, 5L));
    }

    @Test
    public void thePlaylistNeedsNoTitleWhenItIsAlone() {
        assertEquals(Sections.NONE, Sections.of(List.of(2L, 3L), 0, false, null));
        assertEquals(Sections.NONE, Sections.of(List.of(), 0, false, 5L));
    }

    @Test
    public void theButtonToUndoIsAboveTheNextSong() {
        assertEquals(new Sections(null, 2L, 0, true), Sections.of(List.of(2L, 3L), 0, true, 5L));
        assertEquals(new Sections(null, 5L, 0, true), Sections.of(List.of(), 0, true, 5L));
    }
}
