package io.github.jibrilfr.truequeue.extension.queue;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import io.github.jibrilfr.truequeue.extension.queue.PersonalQueue.Drag;

import org.junit.Test;

import java.util.List;

public class PersonalQueueTest {

    // Entries of the user.
    private static final long A = 101, B = 102, C = 103;
    // Entries of the playlist.
    private static final long P = 1, Q = 2, R = 3, S = 4;

    private final PersonalQueue queue = new PersonalQueue();

    @Test
    public void addedSongsKeepTheOrderTheyWereAddedIn() {
        queue.addLast(List.of(A));
        queue.addLast(List.of(B));
        queue.addLast(List.of(C));
        assertEquals(List.of(A, B, C), queue.ids());
    }

    @Test
    public void playNextGoesBeforeTheOtherSongs() {
        queue.addLast(List.of(A, B));
        queue.addFirst(List.of(C));
        assertEquals(List.of(C, A, B), queue.ids());
    }

    @Test
    public void anAlbumIsAddedInItsOwnOrder() {
        queue.addLast(List.of(A));
        queue.addLast(List.of(B, C));
        assertEquals(List.of(A, B, C), queue.ids());

        queue.addFirst(List.of(P, Q));
        assertEquals(List.of(P, Q, A, B, C), queue.ids());
    }

    @Test
    public void anEntryIsNeverInTheQueueTwice() {
        queue.addLast(List.of(A, A, B));
        queue.addLast(List.of(B, C));
        assertEquals(List.of(A, B, C), queue.ids());
    }

    @Test
    public void aSongLeavesWhenItStarts() {
        queue.addLast(List.of(A, B));
        queue.playing(A, B);
        assertEquals(List.of(B), queue.ids());
    }

    @Test
    public void startingALaterSongOfTheQueueSkipsTheOnesBefore() {
        queue.addLast(List.of(A, B, C));
        queue.playing(B, C);
        assertEquals(List.of(C), queue.ids());
    }

    @Test
    public void jumpingInThePlaylistKeepsTheQueue() {
        queue.addLast(List.of(A, B));
        queue.playing(R, null);
        assertEquals(List.of(A, B), queue.ids());
    }

    @Test
    public void goingBackFromASongOfTheQueueMakesItTheNextOneAgain() {
        queue.addLast(List.of(A, B));
        queue.playing(A, B);
        assertEquals(List.of(B), queue.ids());

        queue.playing(P, A);
        assertEquals(List.of(A, B), queue.ids());
    }

    @Test
    public void leavingASongOfTheQueueForAnotherOneDoesNotBringItBack() {
        queue.addLast(List.of(A, B));
        queue.playing(A, B);
        queue.playing(R, S);
        assertEquals(List.of(B), queue.ids());

        // Only the song that was just playing can come back.
        queue.playing(P, A);
        assertEquals(List.of(B), queue.ids());
    }

    @Test
    public void aSongThatStartedCanBeAddedAgain() {
        queue.addLast(List.of(A));
        queue.playing(A, P);
        queue.playing(A, P);
        assertTrue(queue.isEmpty());

        queue.addLast(List.of(A));
        assertEquals(List.of(A), queue.ids());
    }

    @Test
    public void aRemovedSongLeaves() {
        queue.addLast(List.of(A, B, C));
        assertTrue(queue.remove(B));
        assertFalse(queue.remove(P));
        assertEquals(List.of(A, C), queue.ids());
    }

    @Test
    public void clearForgetsEverything() {
        queue.addLast(List.of(A, B));
        queue.clear();
        assertTrue(queue.isEmpty());
        assertEquals(0, queue.size());
        assertFalse(queue.contains(A));
    }

    @Test
    public void draggingInsideTheQueueChangesItsOrderAndTheNextSongStillGoesLast() {
        queue.addLast(List.of(A, B));
        assertEquals(Drag.STAYED, queue.drag(List.of(P, B, A, Q), 0, B));
        assertEquals(List.of(B, A), queue.ids());

        queue.addLast(List.of(C));
        assertEquals(List.of(B, A, C), queue.ids());
    }

    @Test
    public void aPlaylistSongDraggedIntoTheQueueJoinsItWhereItWasDropped() {
        queue.addLast(List.of(A, B));
        assertEquals(Drag.JOINED, queue.drag(List.of(P, A, R, B, Q, S), 0, R));
        assertEquals(List.of(A, R, B), queue.ids());
    }

    @Test
    public void aSongDraggedIntoThePlaylistLeavesTheQueue() {
        queue.addLast(List.of(A, B));
        assertEquals(Drag.LEFT, queue.drag(List.of(P, B, Q, A, R), 0, A));
        assertEquals(List.of(B), queue.ids());
    }

    @Test
    public void draggingInsideThePlaylistChangesNothing() {
        queue.addLast(List.of(A));
        assertEquals(Drag.STAYED, queue.drag(List.of(P, A, Q, S, R), 0, S));
        assertEquals(List.of(A), queue.ids());
    }

    @Test
    public void aSongDroppedRightAfterTheLastOneOfTheQueueIsInTheQueue() {
        queue.addLast(List.of(A));
        assertEquals(Drag.JOINED, queue.drag(List.of(P, A, R, Q), 0, R));
        assertEquals(List.of(A, R), queue.ids());

        // It has to go below the first song of the playlist to leave.
        assertEquals(Drag.STAYED, queue.drag(List.of(P, A, R, Q), 0, R));
        assertEquals(Drag.LEFT, queue.drag(List.of(P, A, Q, R), 0, R));
        assertEquals(List.of(A), queue.ids());
    }

    @Test
    public void draggingThePlaylistDoesNotStartAQueue() {
        assertEquals(Drag.STAYED, queue.drag(List.of(P, R, Q), 0, R));
        assertTrue(queue.isEmpty());
    }

    @Test
    public void theOnlySongOfTheQueueStaysWhenItDoesNotMove() {
        queue.addLast(List.of(A));
        assertEquals(Drag.STAYED, queue.drag(List.of(P, A, Q), 0, A));
        assertEquals(List.of(A), queue.ids());
    }

    @Test
    public void draggingASongBeforeThePlayingOneRemovesItFromTheQueue() {
        queue.addLast(List.of(A, B));
        assertEquals(Drag.LEFT, queue.drag(List.of(A, P, B, Q), 1, A));
        assertEquals(List.of(B), queue.ids());
    }

    @Test
    public void songsKeepTheOrderOfTheUserWhenTheServerAnswersInAnotherOne() {
        queue.addLast(List.of(C), 3);
        queue.addLast(List.of(A), 1);
        queue.addLast(List.of(B), 2);
        assertEquals(List.of(A, B, C), queue.ids());

        // An album keeps its own order, and a song that comes back is not moved by its old request.
        queue.playing(A, B);
        queue.playing(P, A);
        queue.addLast(List.of(R, S), 4);
        assertEquals(List.of(A, B, C, R, S), queue.ids());
    }

    @Test
    public void whatPlaysOrIsRemovedOnAnotherDeviceLeaves() {
        queue.addLast(List.of(A, B, C));
        // A was heard, B was removed, and the user started a song of the playlist.
        queue.follow(List.of(P, A, Q, C, R), 2);
        assertEquals(List.of(C), queue.ids());

        queue.follow(List.of(P, A, Q, C, R), 3);
        assertTrue(queue.isEmpty());
        queue.follow(List.of(P, A, Q, C, R), 4);
        assertTrue(queue.isEmpty());
    }

    @Test
    public void draggingAnUnknownEntryChangesNothing() {
        queue.addLast(List.of(A));
        assertEquals(Drag.STAYED, queue.drag(List.of(P, A), 0, 999));
        assertEquals(List.of(A), queue.ids());
    }
}
