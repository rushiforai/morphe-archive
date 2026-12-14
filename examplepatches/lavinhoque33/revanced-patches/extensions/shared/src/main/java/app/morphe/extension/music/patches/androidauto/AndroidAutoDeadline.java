/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/6138
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04
 */
package app.morphe.extension.music.patches.androidauto;

/** Lets the first answer arrive slowly, then bounds the wait for the remainder. */
final class AndroidAutoDeadline {
    private static final long STALLED_MS = 30_000;
    private static final long COLLECT_MS = 8_000;

    interface Timer {
        void post(Runnable task, long delayMs);
        void remove(Runnable task);
    }

    interface NetworkWatch {
        boolean watch(AndroidAutoDeadline deadline);
        void unwatch(AndroidAutoDeadline deadline);
    }

    private final Timer timer;
    private final NetworkWatch network;
    private final Runnable expire;
    private Alarm alarm;
    private boolean answered;
    private boolean disconnected;
    private boolean ended;

    /** A null network watch lets cached or local results answer without a connection. */
    AndroidAutoDeadline(Timer timer, NetworkWatch network, Runnable expire) {
        this.timer = timer;
        this.network = network;
        this.expire = expire;
    }

    /** Returns false when no work needs to start: expiry is queued or the request already ended. */
    synchronized boolean start() {
        if (ended || alarm != null) return false;
        if (network != null && !network.watch(this)) {
            disconnected = true;
            schedule(0);
            return false;
        }
        schedule(STALLED_MS);
        return true;
    }

    synchronized void answerArrived() {
        if (alarm == null || disconnected || answered) return;
        answered = true;
        schedule(COLLECT_MS);
    }

    synchronized void networkLost() {
        if (alarm == null || disconnected) return;
        disconnected = true;
        schedule(0);
    }

    synchronized void cancel() {
        if (ended) return;
        stop();
    }

    private void schedule(long delayMs) {
        if (alarm != null) timer.remove(alarm);
        alarm = new Alarm();
        timer.post(alarm, delayMs);
    }

    private void stop() {
        ended = true;
        if (alarm != null) timer.remove(alarm);
        alarm = null;
        if (network != null) network.unwatch(this);
    }

    private final class Alarm implements Runnable {
        @Override
        public void run() {
            synchronized (AndroidAutoDeadline.this) {
                // A callback already dequeued when its alarm was replaced must not end the request.
                if (alarm != this) return;
                stop();
            }
            expire.run();
        }
    }
}
