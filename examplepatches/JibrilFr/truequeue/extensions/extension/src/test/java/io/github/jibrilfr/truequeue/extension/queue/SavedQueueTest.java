package io.github.jibrilfr.truequeue.extension.queue;

import static org.junit.Assert.assertEquals;

import io.github.jibrilfr.truequeue.extension.queue.SavedQueue.Found;

import org.junit.Test;

import java.util.List;

public class SavedQueueTest {

    private static final List<String> SAVED = List.of("a", "b");

    @Test
    public void theSongsOfTheUserAreFoundAgain() {
        assertEquals(new Found(2, List.of()), SavedQueue.find(SAVED, "p", List.of("a", "b", "q")));
        assertEquals(new Found(2, List.of()), SavedQueue.find(SAVED, "p", List.of("a", "b")));
    }

    @Test
    public void songsThatStartedInTheMeantimeAreSkipped() {
        assertEquals(new Found(1, List.of()), SavedQueue.find(SAVED, "a", List.of("b", "p", "q")));
        assertEquals(new Found(0, List.of()), SavedQueue.find(SAVED, "b", List.of("p", "q")));
        assertEquals(new Found(0, List.of("b")), SavedQueue.find(SAVED, "a", List.of("p", "q")));
    }

    @Test
    public void theLastChangesAreAddedAgain() {
        assertEquals(new Found(1, List.of("b")), SavedQueue.find(SAVED, "p", List.of("a", "q")));
        assertEquals(new Found(1, List.of("b")), SavedQueue.find(SAVED, "p", List.of("a")));
    }

    @Test
    public void theSongsAreAddedToAnotherPlaylist() {
        assertEquals(new Found(0, SAVED), SavedQueue.find(SAVED, "p", List.of("q", "r")));
        assertEquals(new Found(0, SAVED), SavedQueue.find(SAVED, "p", List.of()));
    }

    @Test
    public void theSameSongsAreCountedFromTheStart() {
        assertEquals(2, SavedQueue.sameStart(SAVED, List.of("a", "b", "q")));
        assertEquals(1, SavedQueue.sameStart(SAVED, List.of("a", "q", "b")));
        assertEquals(1, SavedQueue.sameStart(SAVED, List.of("a")));
        assertEquals("another place", 0, SavedQueue.sameStart(SAVED, List.of("b", "a")));
        assertEquals(0, SavedQueue.sameStart(List.of(), SAVED));
    }

    @Test
    public void anEmptyQueueRestoresNothing() {
        assertEquals(new Found(0, List.of()), SavedQueue.find(List.of(), "p", List.of("a")));
    }
}
