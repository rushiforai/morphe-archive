/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.downloads;

import android.os.SystemClock;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.BooleanSupplier;

import app.morphe.extension.music.patches.smartshuffle.SmartShuffleNative;
import app.morphe.extension.music.patches.smartshuffle.SmartShuffleNative.Item;
import app.morphe.extension.music.patches.smartshuffle.SmartShuffleNative.Snapshot;
import app.morphe.extension.shared.utils.Logger;

/**
 * The app's own queue while online, read and filled through the bridge of Smart Shuffle.
 * <p>
 * A list the server does not know (No Playlist, an offline mix) starts with the app's watch of the tapped song,
 * which builds the song's radio, and the other songs of the list go in front of that radio. One Play next command
 * a song is not reliable for that. Each one asks the server on its own, and its reply names the queue item to
 * insert after: the app puts the song at the end of the queue when that item is not there. A command that arrives
 * while the queue of the new watch is still empty starts its song instead, paused. So here the songs are looked up
 * in a few requests of the app's own queue lookup and put right after the playing song by position, once the queue
 * of the new watch plays that song.
 * <p>
 * The server keeps its own picture of the queue and sends it back when the listener skips to the next song: the
 * app then replaces every row after the playing one with it. So each request is the app's Play next for a list,
 * which tells the server about the rows. Play next puts its rows right after the playing song, in the app and on
 * the server alike, so the list goes in from its end: the last songs first, the first songs on top of them.
 */
final class AppQueue {
    /** No queue item. */
    static final long NONE = Long.MIN_VALUE;
    /** The songs of one lookup request. */
    static final int CHUNK = 50;
    static final int ATTEMPTS = 3;
    static final long POLL_MS = 250;
    static final long START_WAIT_MS = 20_000;
    /** How long the songs wait for the radio of the started song, so they go in front of a complete queue. */
    static final long RADIO_WAIT_MS = 3_000;
    /**
     * How long the queue is watched after the last song went in. The app builds the queue again when the radio of
     * the started song arrives, which can be after the songs: a queue built again without them gets them again.
     * A queue built again from the server's picture holds them as new rows, and is left as it is.
     */
    static final long SETTLE_MS = 6_000;
    static final long SETTLE_POLL_MS = 500;
    private static final long READ_WAIT_MS = 2_000;
    private static final long REPLY_WAIT_MS = 15_000;

    private static final Snapshot EMPTY = new Snapshot(-1, -1, new Item[0], false, "");

    /** The rows a lookup put in the queue, or why it put none. */
    record Reply(Item[] rows, @Nullable Throwable error) {}

    /** The queue and the clock, so the steps can be tested without the app. */
    interface Host {
        Snapshot read() throws InterruptedException;

        Reply insert(long generation, long anchor, List<String> songs) throws InterruptedException;

        long now();

        void pause(long millis) throws InterruptedException;

        void log(String message);
    }

    private static final Host APP = new Host() {
        @Override
        public Snapshot read() throws InterruptedException {
            var reply = new ArrayBlockingQueue<Snapshot>(1);
            SmartShuffleNative.snapshot(reply::offer);
            Snapshot queue = reply.poll(READ_WAIT_MS, TimeUnit.MILLISECONDS);

            return queue == null ? EMPTY : queue;
        }

        @Override
        public Reply insert(long generation, long anchor, List<String> songs) throws InterruptedException {
            var reply = new ArrayBlockingQueue<Reply>(1);
            SmartShuffleNative.queue(generation, anchor, songs, (rows, error) -> reply.offer(new Reply(rows, error)));
            Reply result = reply.poll(REPLY_WAIT_MS, TimeUnit.MILLISECONDS);

            return result == null ? new Reply(new Item[0], new TimeoutException("no reply")) : result;
        }

        @Override
        public long now() {
            return SystemClock.elapsedRealtime();
        }

        @Override
        public void pause(long millis) throws InterruptedException {
            Thread.sleep(millis);
        }

        @Override
        public void log(String message) {
            Logger.printDebug(() -> message);
        }
    };

    private AppQueue() {}

    static boolean supported() {
        return SmartShuffleNative.supported();
    }

    /** The queue item that plays now, or {@link #NONE}. Waits for the app's queue thread: never on the main thread. */
    static long playingItem() {
        Item item = playing();
        return item == null ? NONE : item.occurrenceId();
    }

    /** The song that plays now, or an empty text. Waits for the app's queue thread: never on the main thread. */
    static String playingSong() {
        Item item = playing();
        return item == null ? "" : item.videoId();
    }

    @Nullable
    private static Item playing() {
        if (!supported()) return null;

        try {
            return current(APP.read());
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return null;
        }
    }

    /**
     * Puts the songs after the started one, in their order. Blocks until they are in or no longer wanted.
     *
     * @param previous The item that played before the start, or {@link #NONE}: the same song playing again is a
     *                 new item of a new queue, and the old one must not get the songs.
     * @param wanted   False once another selection replaced this one.
     * @return false when this queue cannot take the songs this way (it plays on another device): the Play next
     * commands serve it.
     */
    static boolean insertAfter(String songId, long previous, List<String> following, BooleanSupplier wanted)
            throws InterruptedException {
        return insertAfter(APP, songId, previous, following, wanted);
    }

    static boolean insertAfter(Host host, String songId, long previous, List<String> following,
                               BooleanSupplier wanted) throws InterruptedException {
        Snapshot queue = awaitStart(host, songId, previous, wanted);
        if (queue == null) {
            host.log("AppQueue: nothing is queued after " + songId + ": " + (wanted.getAsBoolean()
                    ? "it did not start as a new queue item" : "another selection replaced it"));
            return true;
        }
        if (!queue.local()) {
            host.log("AppQueue: the queue of " + songId + " is not on this device");
            return false;
        }

        long playing = started(queue, songId, previous);
        // The songs before this place are not in yet.
        int left = following.size();
        // The rows that went in, as they follow the playing song.
        List<Item> queued = new ArrayList<>();
        // Whether every request put in all of its songs, so the rows are the end of the list.
        boolean complete = true;
        int setbacks = 0;
        long settledAt = NONE;
        while (wanted.getAsBoolean()) {
            boolean setback = false;
            if (left > 0) {
                int from = Math.max(0, left - CHUNK);
                List<String> chunk = following.subList(from, left);
                Reply reply = host.insert(queue.generation(), playing, chunk);
                Throwable error = reply.error();
                host.log("AppQueue: " + chunk.size() + " songs after " + songId + " from " + from + ": "
                        + (error == null ? reply.rows().length + " rows" : error.getClass().getSimpleName()));

                if (error == null) {
                    left = from;
                    complete &= reply.rows().length == chunk.size();
                    queued.addAll(0, List.of(reply.rows()));
                } else {
                    // A request without a reply may still land later: asking again could queue its songs twice.
                    if (error instanceof TimeoutException) return true;

                    setback = true;
                    host.pause(POLL_MS);
                }
            } else {
                if (settledAt == NONE) settledAt = host.now() + SETTLE_MS;
                if (host.now() >= settledAt) return true;

                host.pause(SETTLE_POLL_MS);
            }

            queue = host.read();
            playing = started(queue, songId, previous);
            if (playing == NONE) {
                host.log("AppQueue: " + songId + " no longer plays, " + (following.size() - left) + " of "
                        + following.size() + " queued");
                return true;
            }
            // A row the listener removed or moved is not a queue built again: that one holds none of the rows.
            if (!queued.isEmpty() && !ahead(queue, queued)) {
                int lost = lost(queue, queued);
                int kept = queued.size() - lost;
                if (lost > 0) {
                    host.log("AppQueue: the queue of " + songId + " was built again after "
                            + (following.size() - left) + " songs, " + kept + " are still there");
                    // Which songs of the list the lost rows were is only known when the rows are its end.
                    if (!complete && kept > 0) return true;

                    setback = true;
                    left = following.size() - kept;
                    complete = true;
                    settledAt = NONE;
                }

                int first = queue.currentIndex() + 1;
                queued = new ArrayList<>(List.of(queue.items()).subList(first, first + kept));
            }
            if (setback && ++setbacks >= ATTEMPTS) return true;
        }
        return true;
    }

    /**
     * How many of the rows, from the first one, a queue built again does not hold. The server's picture of the
     * queue can be older than the last request: then the queue holds the songs of the earlier requests only, which
     * are the lower rows.
     */
    static int lost(Snapshot queue, List<Item> rows) {
        Item[] items = queue.items();
        int first = queue.currentIndex() + 1;
        for (int lost = 0; lost < rows.size(); lost++) {
            int kept = rows.size() - lost;
            if (first + kept > items.length) continue;

            boolean follows = true;
            for (int index = 0; index < kept && follows; index++) {
                follows = rows.get(lost + index).videoId().equals(items[first + index].videoId());
            }
            if (follows) return lost;
        }
        return rows.size();
    }

    /** The queue once it plays the song as a new item and holds its radio, or null when that does not happen. */
    @Nullable
    private static Snapshot awaitStart(Host host, String songId, long previous, BooleanSupplier wanted)
            throws InterruptedException {
        long deadline = host.now() + START_WAIT_MS;
        long startedAt = -1;
        while (wanted.getAsBoolean()) {
            Snapshot queue = host.read();
            long time = host.now();
            if (started(queue, songId, previous) == NONE) {
                startedAt = -1;
                if (time >= deadline) return null;
            } else {
                if (startedAt < 0) startedAt = time;
                boolean hasRadio = queue.items().length > queue.currentIndex() + 1;
                if (hasRadio || time - startedAt >= RADIO_WAIT_MS) return queue;
            }
            host.pause(POLL_MS);
        }
        return null;
    }

    /** The item that plays the song, when it is not the one that played before the start; else {@link #NONE}. */
    static long started(Snapshot queue, String songId, long previous) {
        Item item = current(queue);
        boolean plays = item != null && songId.equals(item.videoId()) && item.occurrenceId() != previous;

        return plays ? item.occurrenceId() : NONE;
    }

    /** Whether one of the rows is still in the queue, after the playing song. */
    static boolean ahead(Snapshot queue, List<Item> rows) {
        Item[] items = queue.items();
        for (int index = queue.currentIndex() + 1; index < items.length; index++) {
            for (Item row : rows) {
                if (items[index].occurrenceId() == row.occurrenceId()) return true;
            }
        }
        return false;
    }

    @Nullable
    private static Item current(Snapshot queue) {
        int index = queue.currentIndex();
        return index >= 0 && index < queue.items().length ? queue.items()[index] : null;
    }
}
