package io.github.jibrilfr.truequeue.extension.queue;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import io.github.jibrilfr.truequeue.extension.queue.QueueOrder.Move;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class QueueOrderTest {

    private static final long NONE = -1;

    @Test
    public void theUsersSongsComeRightAfterThePlayingOne() {
        assertEquals(List.of(1L, 8L, 9L, 2L, 3L), QueueOrder.arrange(List.of(1L, 2L, 3L, 9L, 8L), 0, List.of(8L, 9L)));
        assertEquals(List.of(1L, 2L, 9L, 3L), QueueOrder.arrange(List.of(9L, 1L, 2L, 3L), 2, List.of(9L)));
    }

    @Test
    public void withoutAPlayingSongTheyComeFirst() {
        assertEquals(List.of(9L, 1L, 2L), QueueOrder.arrange(List.of(1L, 2L, 9L), -1, List.of(9L)));
    }

    @Test
    public void thePlayingSongNeverMoves() {
        assertEquals(List.of(1L, 9L, 2L), QueueOrder.arrange(List.of(1L, 9L, 2L), 1, List.of(9L)));
    }

    @Test
    public void entriesTheAppDoesNotHaveAreIgnored() {
        assertEquals(List.of(1L, 9L, 2L), QueueOrder.arrange(List.of(1L, 2L, 9L), 0, List.of(7L, 9L)));
    }

    @Test
    public void anAddedSongNeedsASingleMove() {
        assertEquals(List.of(new Move(4, 1)), QueueOrder.moves(List.of(1L, 2L, 3L, 4L, 9L), List.of(1L, 9L, 2L, 3L, 4L)));
        assertEquals(List.of(new Move(1, 4)), QueueOrder.moves(List.of(1L, 9L, 2L, 3L, 4L), List.of(1L, 2L, 3L, 4L, 9L)));
        assertTrue(QueueOrder.moves(List.of(1L, 2L), List.of(1L, 2L)).isEmpty());
    }

    @Test
    public void differentEntriesAreRefused() {
        assertThrows(IllegalArgumentException.class, () -> QueueOrder.moves(List.of(1L, 2L), List.of(1L, 3L)));
        assertThrows(IllegalArgumentException.class, () -> QueueOrder.moves(List.of(1L), List.of(1L, 2L)));
    }

    @Test
    public void clearedEntriesAndExtraCopiesAreUnwanted() {
        assertEquals(List.of(4, 1), QueueOrder.unwanted(List.of(1L, 9L, 2L, 3L, 2L), 0, Set.of(9L)));
        assertEquals("the playing entry stays", List.of(0), QueueOrder.unwanted(List.of(1L, 2L, 1L), 2, Set.of(1L)));
        assertTrue(QueueOrder.unwanted(List.of(1L, 2L, 3L), -1, Set.of()).isEmpty());
    }

    @Test
    public void anotherPlaylistIsNotTheSameAsARemoval() {
        List<Long> rest = QueueOrder.rest(List.of(1L, 9L, 2L, 3L), 0, List.of(9L));
        assertEquals(List.of(2L, 3L), rest);
        assertFalse(QueueOrder.wasReplaced(rest, List.of(1L, 2L, 3L)));
        assertFalse("shuffled", QueueOrder.wasReplaced(rest, List.of(1L, 3L, 2L)));
        assertTrue(QueueOrder.wasReplaced(rest, List.of(5L, 6L, 7L)));
        assertTrue("radio of the same song", QueueOrder.wasReplaced(rest, List.of(1L, 6L, 7L)));
        assertTrue("nothing to compare", QueueOrder.wasReplaced(List.of(), List.of(1L)));
    }

    /** Applies moves the way the app does: the entry is removed, then inserted at the new index. */
    private static List<Long> apply(List<Long> list, List<Move> moves) {
        List<Long> result = new ArrayList<>(list);
        for (Move move : moves) result.add(move.to(), result.remove(move.from()));
        return result;
    }

    /**
     * Plays long random sessions on a simulated list of the app. The seeds are fixed, so a failure can be repeated.
     */
    @Test
    public void longSessionsNeverLoseCopyOrMisplaceASong() {
        for (int seed = 0; seed < 300; seed++) {
            Random random = new Random(seed);
            PersonalQueue mine = new PersonalQueue();
            List<Long> list = new ArrayList<>();
            long nextId = 1;
            for (int index = 0; index < 12; index++) list.add(nextId++);
            int current = 0;
            // The playing song, if it was in the user's queue until it started.
            long started = NONE;

            for (int step = 0; step < 200; step++) {
                String where = "seed " + seed + ", step " + step;
                List<Long> expected = mine.ids();
                long playing = list.get(current);

                switch (random.nextInt(8)) {
                    case 0 -> { // Add to queue. The app puts the songs at the end of its list.
                        List<Long> added = new ArrayList<>();
                        for (int count = random.nextInt(3); count >= 0; count--) added.add(nextId++);
                        list.addAll(added);
                        mine.addLast(added);
                        expected.addAll(added);
                    }
                    case 1 -> { // Play next. The app puts the song after the playing one.
                        long added = nextId++;
                        list.add(current + 1, added);
                        mine.addFirst(List.of(added));
                        expected.add(0, added);
                    }
                    case 2 -> { // Next song.
                        if (current + 1 < list.size()) current++;
                        if (!expected.isEmpty()) expected.remove(0);
                    }
                    case 3 -> { // Jump to any song.
                        current = random.nextInt(list.size());
                        int index = expected.indexOf(list.get(current));
                        if (index >= 0) expected.subList(0, index + 1).clear();
                    }
                    case 4 -> { // Shuffle everything but the playing song.
                        list.remove(current);
                        Collections.shuffle(list, random);
                        list.add(0, playing);
                        current = 0;
                    }
                    case 5 -> { // Remove a song that is not playing.
                        int index = random.nextInt(list.size());
                        if (index != current) {
                            long removed = list.remove(index);
                            expected.remove((Long) removed);
                            mine.remove(removed);
                            if (index < current) current--;
                        }
                    }
                    case 6 -> { // Drag inside the user's songs.
                        if (expected.size() > 1) {
                            int from = random.nextInt(expected.size());
                            int to = random.nextInt(expected.size());
                            expected.add(to, expected.remove(from));
                            list.add(current + 1 + to, list.remove(current + 1 + from));
                            mine.drag(list, current, expected.get(to));
                        }
                    }
                    default -> { // Drag a playlist song into the user's songs.
                        int first = current + 1 + expected.size();
                        if (first < list.size() && !expected.isEmpty()) {
                            int from = first + random.nextInt(list.size() - first);
                            int to = random.nextInt(expected.size() + 1);
                            Long dragged = list.remove(from);
                            list.add(current + 1 + to, dragged);
                            expected.add(to, dragged);
                            assertEquals(where, PersonalQueue.Drag.JOINED,
                                    mine.drag(list, current, dragged));
                        }
                    }
                }

                long now = list.get(current);
                Long next = current + 1 < list.size() ? list.get(current + 1) : null;
                if (started != now) {
                    // Going back to the previous song makes the one that had started the next one again.
                    if (next != null && next == started) expected.add(0, started);
                    started = NONE;
                }
                if (mine.contains(now)) started = now;
                mine.playing(now, next);
                List<Long> arranged = QueueOrder.arrange(list, current, mine.ids());
                assertEquals(where, arranged, apply(list, QueueOrder.moves(list, arranged)));
                assertEquals(where, new HashSet<>(list), new HashSet<>(arranged));
                assertEquals(where, list.size(), arranged.size());

                List<Long> others = new ArrayList<>(list);
                others.removeAll(expected);
                List<Long> arrangedOthers = new ArrayList<>(arranged);
                arrangedOthers.removeAll(expected);
                assertEquals(where + ", the rest changed", others, arrangedOthers);

                long stillPlaying = list.get(current);
                list = arranged;
                current = list.indexOf(stillPlaying);
                assertEquals(where, expected, mine.ids());
                assertEquals(where, expected, list.subList(current + 1, current + 1 + expected.size()));
            }
        }
    }
}
