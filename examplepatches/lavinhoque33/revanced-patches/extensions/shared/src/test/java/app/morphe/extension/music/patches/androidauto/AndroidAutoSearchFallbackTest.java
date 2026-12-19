/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Written by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.androidauto;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Queue;

public class AndroidAutoSearchFallbackTest {
    @Test public void offlineDownloadedSongsAnswerAtOnceAndLaterNativeAnswersAreDropped() {
        Fixture fixture = new Fixture(true, List.of("levitating", "houdini"));

        fixture.fallback.start();
        assertTrue(fixture.timer.armed());
        fixture.runWorkers();

        assertEquals(List.of(List.of("levitating", "houdini")), fixture.delivered);
        assertFalse(fixture.timer.armed());
        assertFalse(fixture.fallback.nativeAnswer(List.of()));
        assertFalse(fixture.fallback.nativeAnswer(List.of("native")));
        fixture.timer.advanceTo(AndroidAutoSearchFallback.NATIVE_WAIT_MS);
        assertEquals(1, fixture.delivered.size());
    }

    @Test public void offlineWithoutDownloadedMatchesLeavesYtmsNativeAnswerAlone() {
        Fixture fixture = new Fixture(true, List.of());

        fixture.fallback.start();
        fixture.runWorkers();

        assertTrue(fixture.fallback.nativeAnswer(List.of("ytm download")));
        fixture.timer.advanceTo(AndroidAutoSearchFallback.NATIVE_WAIT_MS);
        assertTrue(fixture.delivered.isEmpty());
    }

    @Test public void offlineNativeAnswerWithoutMatchesPassesOnceNoDownloadedSongMatchesEither() {
        Fixture fixture = new Fixture(true, List.of());

        fixture.fallback.start();
        fixture.runWorkers();

        assertTrue(fixture.fallback.nativeAnswer(List.of()));
        assertTrue(fixture.delivered.isEmpty());
    }

    @Test public void offlineEmptyNativeAnswerIsHeldUntilTheDownloadedSongsAreKnown() {
        Fixture fixture = new Fixture(true, List.of("levitating"));

        fixture.fallback.start();
        assertFalse(fixture.fallback.nativeAnswer(Collections.emptyList()));
        assertTrue(fixture.delivered.isEmpty());
        fixture.runWorkers();

        assertEquals(List.of(List.of("levitating")), fixture.delivered);
    }

    @Test public void offlineSearchNothingAnswersGetsAnEmptyListAfterTheNativeWaitNotAFailure() {
        Fixture fixture = new Fixture(true, List.of());

        fixture.fallback.start();
        fixture.runWorkers();
        fixture.timer.advanceTo(AndroidAutoSearchFallback.NATIVE_WAIT_MS - 1);
        assertTrue(fixture.delivered.isEmpty());
        fixture.timer.advanceTo(AndroidAutoSearchFallback.NATIVE_WAIT_MS);

        assertEquals(1, fixture.delivered.size());
        assertEquals(List.of(), fixture.delivered.get(0));
    }

    @Test public void offlineSlowDiskStillAnswersAfterTheNativeWaitRanOut() {
        Fixture fixture = new Fixture(true, List.of("levitating"));

        fixture.fallback.start();
        fixture.timer.advanceTo(AndroidAutoSearchFallback.NATIVE_WAIT_MS);
        assertTrue(fixture.delivered.isEmpty());
        fixture.runWorkers();

        assertEquals(List.of(List.of("levitating")), fixture.delivered);
    }

    @Test public void offlineWhenTheServerRequestCannotStartTheDownloadedSongsAnswer() {
        Fixture fixture = new Fixture(true, List.of("levitating"));

        fixture.fallback.start();
        fixture.fallback.serverFailed();
        fixture.runWorkers();

        assertEquals(List.of(List.of("levitating")), fixture.delivered);
        assertEquals(1, fixture.localCalls);
    }

    @Test public void onlineFailureFallsBackToTheDownloadedSongs() {
        Fixture fixture = new Fixture(false, List.of("levitating"));

        fixture.fallback.start();
        fixture.runWorkers();
        assertEquals(0, fixture.localCalls);
        fixture.fallback.serverFailed();
        fixture.runWorkers();

        assertEquals(List.of(List.of("levitating")), fixture.delivered);
    }

    @Test public void onlineFailureWithoutDownloadedMatchesStaysAFailure() {
        Fixture fixture = new Fixture(false, List.of());

        fixture.fallback.start();
        fixture.fallback.serverFailed();
        fixture.runWorkers();

        assertEquals(1, fixture.delivered.size());
        assertEquals(null, fixture.delivered.get(0));
    }

    @Test public void onlineNativeFailureFallsBackToo() {
        Fixture fixture = new Fixture(false, List.of("levitating"));

        fixture.fallback.start();
        assertFalse(fixture.fallback.nativeAnswer(null));
        fixture.runWorkers();

        assertEquals(List.of(List.of("levitating")), fixture.delivered);
    }

    @Test public void aSuccessfulOnlineSearchIsNeverMixedWithDownloadedSongs() {
        Fixture fixture = new Fixture(false, List.of("levitating"));

        fixture.fallback.start();
        assertTrue(fixture.fallback.nativeAnswer(List.of("server result")));
        fixture.fallback.serverFailed();
        fixture.runWorkers();

        assertTrue(fixture.delivered.isEmpty());
        assertEquals(0, fixture.localCalls);
    }

    @Test public void anOnlineSearchWithoutMatchesIsASuccessfulAnswerAndKeepsItsEmptyList() {
        Fixture fixture = new Fixture(false, List.of("levitating"));

        fixture.fallback.start();

        assertTrue(fixture.fallback.nativeAnswer(List.of()));
        assertEquals(0, fixture.localCalls);
    }

    @Test public void startingTwiceLooksUpTheDownloadedSongsOnce() {
        Fixture fixture = new Fixture(true, List.of("levitating"));

        fixture.fallback.start();
        fixture.fallback.start();
        fixture.runWorkers();

        assertEquals(1, fixture.localCalls);
        assertEquals(1, fixture.delivered.size());
    }

    private static final class Fixture implements AndroidAutoSearchFallback.Host<String> {
        final boolean offline;
        final List<String> songs;
        final List<List<String>> delivered = new ArrayList<>();
        final Queue<Runnable> workers = new ArrayDeque<>();
        final FakeTimer timer = new FakeTimer();
        final AndroidAutoSearchFallback<String> fallback = new AndroidAutoSearchFallback<>(this, timer);
        int localCalls;

        Fixture(boolean offline, List<String> songs) {
            this.offline = offline;
            this.songs = songs;
        }

        void runWorkers() {
            while (!workers.isEmpty()) workers.remove().run();
        }

        @Override public boolean offline() { return offline; }

        @Override public List<String> localResults() {
            localCalls++;
            return songs;
        }

        @Override public void background(Runnable task) { workers.add(task); }

        @Override public void deliver(List<String> items) { delivered.add(items); }
    }

    private static final class FakeTimer implements AndroidAutoDeadline.Timer {
        private long now;
        private long due;
        private Runnable task;

        @Override public void post(Runnable task, long delayMs) {
            this.task = task;
            due = now + delayMs;
        }

        @Override public void remove(Runnable task) {
            if (this.task == task) this.task = null;
        }

        boolean armed() {
            return task != null;
        }

        void advanceTo(long time) {
            if (task != null && due <= time) {
                now = due;
                Runnable ready = task;
                task = null;
                ready.run();
            }
        }
    }
}
