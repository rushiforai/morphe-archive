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

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AndroidAutoDeadlineTest {
    @Test public void slowFirstAnswerGetsAFullCollectionWindowButLaterPagesDoNotExtendIt() {
        FakeTimer timer = new FakeTimer();
        List<String> delivered = new ArrayList<>();
        List<String> collected = new ArrayList<>();
        AndroidAutoDeadline deadline = new AndroidAutoDeadline(timer, null, () -> delivered.addAll(collected));

        assertTrue(deadline.start());
        timer.advanceTo(26_000);
        assertTrue(delivered.isEmpty());
        collected.add("first page");
        deadline.answerArrived();

        timer.advanceTo(31_000);
        collected.add("second page");
        deadline.answerArrived();
        timer.advanceTo(33_999);
        assertTrue(delivered.isEmpty());
        timer.advanceTo(34_000);
        assertEquals(List.of("first page", "second page"), delivered);
    }

    @Test public void oldStallCallbackCannotDiscardAnAnswerWhenAlreadyDequeued() {
        FakeTimer timer = new FakeTimer();
        List<String> delivered = new ArrayList<>();
        AndroidAutoDeadline deadline = new AndroidAutoDeadline(timer, null, () -> delivered.add("partial"));
        deadline.start();
        Runnable staleAlarm = timer.task;

        timer.advanceTo(29_999);
        deadline.answerArrived();
        staleAlarm.run();
        assertTrue(delivered.isEmpty());
        timer.advanceTo(37_999);
        assertEquals(List.of("partial"), delivered);
    }

    @Test public void offlineOnlineOnlyLoadDoesNotWaitOrSubmitButCachedLoadCanAnswerNormally() {
        FakeTimer onlineTimer = new FakeTimer();
        FakeNetwork offline = new FakeNetwork(false);
        List<String> delivered = new ArrayList<>();
        AndroidAutoDeadline remote = new AndroidAutoDeadline(onlineTimer, offline, () -> delivered.add("unavailable"));

        assertFalse(remote.start());
        onlineTimer.advanceTo(0);
        assertEquals(List.of("unavailable"), delivered);
        assertTrue(offline.waiting.isEmpty());

        FakeTimer cacheTimer = new FakeTimer();
        AndroidAutoDeadline cached = new AndroidAutoDeadline(cacheTimer, null, () -> delivered.add("expired cache"));
        assertTrue(cached.start());
        cacheTimer.advanceTo(10_000);
        cached.cancel();
        delivered.add("cached search");
        cacheTimer.advanceTo(30_000);
        assertEquals(List.of("unavailable", "cached search"), delivered);
    }

    @Test public void disconnectReturnsPartialImmediatelyAndIgnoresDuplicateSignals() {
        FakeTimer timer = new FakeTimer();
        FakeNetwork network = new FakeNetwork(true);
        List<String> delivered = new ArrayList<>();
        AndroidAutoDeadline deadline = new AndroidAutoDeadline(timer, network, () -> delivered.add("first page"));
        deadline.start();
        timer.advanceTo(12_000);
        deadline.answerArrived();
        Runnable staleCollection = timer.task;

        network.disconnect();
        deadline.networkLost();
        deadline.answerArrived();
        timer.advanceTo(12_000);
        staleCollection.run();
        assertEquals(List.of("first page"), delivered);
        assertTrue(network.waiting.isEmpty());
    }

    @Test public void canceledRequestCannotBeExpiredByCapturedLossOrTimeoutAfterReplacement() {
        FakeTimer oldTimer = new FakeTimer();
        FakeTimer newTimer = new FakeTimer();
        FakeNetwork network = new FakeNetwork(true);
        List<String> delivered = new ArrayList<>();
        AndroidAutoDeadline old = new AndroidAutoDeadline(oldTimer, network, () -> delivered.add("old"));
        AndroidAutoDeadline next = new AndroidAutoDeadline(newTimer, network, () -> delivered.add("next stalled"));
        old.start();
        Runnable staleAlarm = oldTimer.task;

        old.cancel();
        next.start();
        old.networkLost();
        staleAlarm.run();
        oldTimer.advanceTo(30_000);
        newTimer.advanceTo(10_000);
        assertFalse(next.start());
        newTimer.advanceTo(29_999);
        assertTrue(delivered.isEmpty());
        newTimer.advanceTo(30_000);
        assertEquals(List.of("next stalled"), delivered);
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

        void advanceTo(long time) {
            while (task != null && due <= time) {
                now = due;
                Runnable ready = task;
                task = null;
                ready.run();
            }
            now = time;
        }
    }

    private static final class FakeNetwork implements AndroidAutoDeadline.NetworkWatch {
        private final Set<AndroidAutoDeadline> waiting = new HashSet<>();
        private boolean online;

        FakeNetwork(boolean online) {
            this.online = online;
        }

        @Override public boolean watch(AndroidAutoDeadline deadline) {
            waiting.add(deadline);
            return online;
        }

        @Override public void unwatch(AndroidAutoDeadline deadline) {
            waiting.remove(deadline);
        }

        void disconnect() {
            online = false;
            for (var deadline : List.copyOf(waiting)) deadline.networkLost();
        }
    }
}
