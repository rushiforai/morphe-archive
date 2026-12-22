/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.downloads;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.TimeoutException;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;

import app.morphe.extension.music.patches.smartshuffle.SmartShuffleNative.Item;
import app.morphe.extension.music.patches.smartshuffle.SmartShuffleNative.Snapshot;

public class AppQueueTest {
    /** A queue that takes the rows right after the given item, as the app's does. Only pauses move its clock. */
    private static class Queue implements AppQueue.Host {
        final List<Item> items = new ArrayList<>();
        final List<List<String>> requests = new ArrayList<>();
        int current = -1;
        long generation = 1;
        boolean local = true;
        long time;
        long nextId = 100;
        /** Runs before each read with the number of reads so far: the app changing the queue meanwhile. */
        IntConsumer beforeRead = reads -> {};
        /** Decides the failure of a request by its number, or null to take it. */
        IntFunction<Throwable> failure = request -> null;
        /** The songs the server has no row for. */
        final Set<String> unknown = new HashSet<>();
        int reads;

        void play(Item... queue) {
            items.clear();
            items.addAll(List.of(queue));
            current = 0;
            generation++;
        }

        List<String> songs() {
            List<String> songs = new ArrayList<>();
            for (Item item : items) songs.add(item.videoId());
            return songs;
        }

        @Override
        public Snapshot read() {
            beforeRead.accept(reads++);
            return new Snapshot(generation, current, items.toArray(new Item[0]), local, "");
        }

        @Override
        public AppQueue.Reply insert(long expected, long anchor, List<String> songs) {
            requests.add(List.copyOf(songs));
            Throwable error = failure.apply(requests.size());
            if (error != null) return new AppQueue.Reply(new Item[0], error);
            if (expected != generation) return new AppQueue.Reply(new Item[0], new CancellationException());

            int index = -1;
            for (int i = 0; i < items.size(); i++) {
                if (items.get(i).occurrenceId() == anchor) index = i;
            }
            if (index < current) return new AppQueue.Reply(new Item[0], new CancellationException());

            List<Item> rows = new ArrayList<>();
            for (String song : songs) {
                if (!unknown.contains(song)) rows.add(new Item(nextId++, song));
            }
            items.addAll(index + 1, rows);
            return new AppQueue.Reply(rows.toArray(new Item[0]), null);
        }

        @Override
        public long now() {
            return time;
        }

        @Override
        public void pause(long millis) {
            time += millis;
        }

        @Override
        public void log(String message) {}
    }

    private static Item item(long id, String song) {
        return new Item(id, song);
    }

    private static List<String> songs(int count) {
        List<String> songs = new ArrayList<>();
        for (int i = 1; i <= count; i++) songs.add("s" + i);
        return songs;
    }

    @Test public void songsGoBetweenTheStartedSongAndItsRadioInOrder() throws Exception {
        Queue queue = new Queue();
        queue.play(item(1, "tapped"), item(2, "radio1"), item(3, "radio2"));

        assertTrue(AppQueue.insertAfter(queue, "tapped", AppQueue.NONE, List.of("b", "c", "d"), () -> true));

        assertEquals(List.of("tapped", "b", "c", "d", "radio1", "radio2"), queue.songs());
        assertEquals(List.of(List.of("b", "c", "d")), queue.requests);
    }

    @Test public void aLongListGoesInFromItsEndAndKeepsItsOrder() throws Exception {
        // Each request lands right after the playing song, as Play next does on the server too.
        Queue queue = new Queue();
        queue.play(item(1, "tapped"), item(2, "radio"));
        int chunk = AppQueue.CHUNK;
        List<String> following = songs(2 * chunk + 5);

        AppQueue.insertAfter(queue, "tapped", AppQueue.NONE, following, () -> true);

        List<String> expected = new ArrayList<>(List.of("tapped"));
        expected.addAll(following);
        expected.add("radio");
        assertEquals(expected, queue.songs());
        assertEquals(List.of(following.subList(chunk + 5, 2 * chunk + 5), following.subList(5, chunk + 5),
                following.subList(0, 5)), queue.requests);
    }

    @Test public void aQueueTheServerSendsBackWithTheSongsGetsThemOnce() throws Exception {
        // Next: the app replaces the rows after the playing song with new rows of the server's queue.
        Queue queue = new Queue();
        queue.play(item(1, "tapped"), item(2, "radio"));
        queue.beforeRead = reads -> {
            if (queue.requests.size() == 1 && queue.items.get(1).occurrenceId() != 50) {
                queue.play(item(1, "tapped"), item(50, "b"), item(51, "c"), item(52, "radio"));
            }
        };

        AppQueue.insertAfter(queue, "tapped", AppQueue.NONE, List.of("b", "c"), () -> true);

        assertEquals(List.of("tapped", "b", "c", "radio"), queue.songs());
        assertEquals(1, queue.requests.size());
    }

    @Test public void aQueueBuiltAgainWithTheEndOfTheListGetsOnlyTheMissingSongs() throws Exception {
        // The server's queue is older than the last request: it holds the songs of the first one only.
        Queue queue = new Queue();
        queue.play(item(1, "tapped"), item(2, "radio"));
        int chunk = AppQueue.CHUNK;
        List<String> following = songs(chunk + 3);
        boolean[] builtAgain = {false};
        queue.beforeRead = reads -> {
            if (queue.requests.size() != 2 || builtAgain[0]) return;

            builtAgain[0] = true;
            List<Item> older = new ArrayList<>(List.of(item(1, "tapped")));
            for (int i = 3; i < following.size(); i++) older.add(item(997 + i, following.get(i)));
            older.add(item(5000, "radio"));
            queue.play(older.toArray(new Item[0]));
        };

        AppQueue.insertAfter(queue, "tapped", AppQueue.NONE, following, () -> true);

        List<String> expected = new ArrayList<>(List.of("tapped"));
        expected.addAll(following);
        expected.add("radio");
        assertEquals(expected, queue.songs());
        assertEquals(following.subList(0, 3), queue.requests.get(2));
        assertEquals(3, queue.requests.size());
    }

    @Test public void aRowTheListenerRemovedIsNotQueuedAgain() throws Exception {
        Queue queue = new Queue();
        queue.play(item(1, "tapped"), item(2, "radio"));
        queue.beforeRead = reads -> {
            if (queue.requests.size() == 1 && queue.items.size() == 5) queue.items.remove(3);
        };

        AppQueue.insertAfter(queue, "tapped", AppQueue.NONE, List.of("b", "c", "d"), () -> true);

        assertEquals(List.of("tapped", "b", "c", "radio"), queue.songs());
        assertEquals(1, queue.requests.size());
    }

    @Test public void aSongTheServerHasNoRowForIsLeftOut() throws Exception {
        Queue queue = new Queue();
        queue.play(item(1, "tapped"), item(2, "radio"));
        queue.unknown.add("gone");

        AppQueue.insertAfter(queue, "tapped", AppQueue.NONE, List.of("b", "gone", "c"), () -> true);

        assertEquals(List.of("tapped", "b", "c", "radio"), queue.songs());
        assertEquals(1, queue.requests.size());
    }

    @Test public void theSameSongPlayingBeforeTheStartDoesNotGetTheSongs() throws Exception {
        // Radio of the current song: the song plays already, and the new watch replaces its queue a moment later.
        Queue queue = new Queue();
        queue.play(item(1, "tapped"), item(2, "old1"), item(3, "old2"));
        queue.beforeRead = reads -> {
            if (reads == 3) queue.play(item(7, "tapped"), item(8, "radio"));
        };

        AppQueue.insertAfter(queue, "tapped", 1, List.of("b", "c"), () -> true);

        assertEquals(List.of("tapped", "b", "c", "radio"), queue.songs());
        assertEquals(1, queue.requests.size());
    }

    @Test public void nothingIsQueuedBeforeTheNewQueuePlaysTheSong() throws Exception {
        Queue queue = new Queue();
        queue.play(item(1, "other"), item(2, "old"));

        assertTrue(AppQueue.insertAfter(queue, "tapped", 1, List.of("b"), () -> true));

        assertTrue(queue.requests.isEmpty());
        assertTrue(queue.time >= AppQueue.START_WAIT_MS);
    }

    @Test public void aSongWithoutRadioGetsTheSongsAfterAShortWait() throws Exception {
        Queue queue = new Queue();
        queue.play(item(1, "tapped"));

        AppQueue.insertAfter(queue, "tapped", AppQueue.NONE, List.of("b", "c"), () -> true);

        assertEquals(List.of("tapped", "b", "c"), queue.songs());
        assertTrue(queue.time >= AppQueue.RADIO_WAIT_MS);
    }

    @Test public void aQueueBuiltAgainAfterTheSongsWentInGetsThemAgain() throws Exception {
        Queue queue = new Queue();
        queue.play(item(1, "tapped"));
        queue.beforeRead = reads -> {
            // The radio arrives late and the app builds the queue again, without the rows put in before.
            if (queue.requests.size() == 1 && queue.items.size() == 3) {
                queue.play(item(1, "tapped"), item(2, "radio"));
            }
        };

        AppQueue.insertAfter(queue, "tapped", AppQueue.NONE, List.of("b", "c"), () -> true);

        assertEquals(List.of("tapped", "b", "c", "radio"), queue.songs());
        assertEquals(2, queue.requests.size());
    }

    @Test public void aRadioThatArrivesSecondsAfterTheSongsDoesNotLoseThem() throws Exception {
        Queue queue = new Queue();
        queue.play(item(1, "tapped"));
        queue.beforeRead = reads -> {
            boolean late = queue.time >= AppQueue.RADIO_WAIT_MS + AppQueue.SETTLE_MS - 2 * AppQueue.SETTLE_POLL_MS;
            if (late && queue.requests.size() == 1) queue.play(item(1, "tapped"), item(2, "radio"));
        };

        AppQueue.insertAfter(queue, "tapped", AppQueue.NONE, List.of("b", "c"), () -> true);

        assertEquals(List.of("tapped", "b", "c", "radio"), queue.songs());
    }

    @Test public void aQueueThatStaysAsItIsGetsTheSongsOnce() throws Exception {
        Queue queue = new Queue();
        queue.play(item(1, "tapped"), item(2, "radio"));

        AppQueue.insertAfter(queue, "tapped", AppQueue.NONE, List.of("b", "c"), () -> true);

        assertEquals(1, queue.requests.size());
        assertTrue(queue.time >= AppQueue.SETTLE_MS);
    }

    @Test public void aFailedRequestIsAskedAgainWithoutLosingOrDoublingSongs() throws Exception {
        Queue queue = new Queue();
        queue.play(item(1, "tapped"), item(2, "radio"));
        queue.failure = request -> request == 2 ? new CancellationException() : null;
        List<String> following = songs(AppQueue.CHUNK + 3);

        AppQueue.insertAfter(queue, "tapped", AppQueue.NONE, following, () -> true);

        List<String> expected = new ArrayList<>(List.of("tapped"));
        expected.addAll(following);
        expected.add("radio");
        assertEquals(expected, queue.songs());
        assertEquals(3, queue.requests.size());
    }

    @Test public void requestsThatKeepFailingStop() throws Exception {
        Queue queue = new Queue();
        queue.play(item(1, "tapped"), item(2, "radio"));
        queue.failure = request -> new CancellationException();

        assertTrue(AppQueue.insertAfter(queue, "tapped", AppQueue.NONE, List.of("b"), () -> true));

        assertEquals(AppQueue.ATTEMPTS, queue.requests.size());
        assertEquals(List.of("tapped", "radio"), queue.songs());
    }

    @Test public void aRequestWithoutReplyIsNotAskedAgain() throws Exception {
        Queue queue = new Queue();
        queue.play(item(1, "tapped"), item(2, "radio"));
        queue.failure = request -> new TimeoutException();

        AppQueue.insertAfter(queue, "tapped", AppQueue.NONE, List.of("b"), () -> true);

        assertEquals(1, queue.requests.size());
    }

    @Test public void theSongsStopWhenAnotherSongPlays() throws Exception {
        Queue queue = new Queue();
        queue.play(item(1, "tapped"), item(2, "radio"));
        queue.beforeRead = reads -> {
            if (queue.requests.size() == 1) queue.current = queue.items.size() - 1;
        };

        AppQueue.insertAfter(queue, "tapped", AppQueue.NONE, songs(AppQueue.CHUNK + 1), () -> true);

        assertEquals(1, queue.requests.size());
    }

    @Test public void aReplacedSelectionQueuesNothing() throws Exception {
        Queue queue = new Queue();
        queue.play(item(1, "tapped"), item(2, "radio"));

        assertTrue(AppQueue.insertAfter(queue, "tapped", AppQueue.NONE, List.of("b"), () -> false));

        assertTrue(queue.requests.isEmpty());
    }

    @Test public void aQueueOnAnotherDeviceIsLeftToThePlayNextCommands() throws Exception {
        Queue queue = new Queue();
        queue.play(item(1, "tapped"), item(2, "radio"));
        queue.local = false;

        assertFalse(AppQueue.insertAfter(queue, "tapped", AppQueue.NONE, List.of("b"), () -> true));

        assertTrue(queue.requests.isEmpty());
    }
}
