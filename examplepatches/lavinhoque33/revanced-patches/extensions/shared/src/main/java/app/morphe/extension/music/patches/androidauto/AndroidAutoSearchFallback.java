/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Written by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.androidauto;

import androidx.annotation.Nullable;

import java.util.List;

/**
 * One Android Auto search request and the songs downloaded to this device. Offline, the downloaded songs answer at
 * once and YTM's own library search (which covers YTM's native downloads) is only waited for briefly. Online, they
 * answer only when the server search failed. A successful server answer, or a native answer that has matches, is
 * never changed. Android-free: the host supplies connectivity, workers and the timer.
 */
final class AndroidAutoSearchFallback<I> {
    /** How long an offline search without local matches waits for YTM's native library search. */
    static final long NATIVE_WAIT_MS = 3_000;

    interface Host<I> {
        boolean offline();

        /** Called on a worker. Never null; empty when nothing downloaded matches. */
        List<I> localResults();

        void background(Runnable task);

        /** The final answer. Null reports a failed search, an empty list one without matches. */
        void deliver(@Nullable List<I> items);
    }

    /** What to deliver now. Its items may be null, which is a failed search. */
    private record Answer<I>(@Nullable List<I> items) {}

    private final Host<I> host;
    private final AndroidAutoDeadline.Timer timer;
    private final Runnable nativeWaitOver = this::onNativeWaitOver;
    private boolean started;
    private boolean offline;
    private boolean finished;
    private boolean localRequested;
    @Nullable
    private List<I> local;
    /** Set when the search has no answer of its own and only the local songs can still supply one. */
    private boolean answerHeld;
    @Nullable
    private List<I> heldItems;

    AndroidAutoSearchFallback(Host<I> host, AndroidAutoDeadline.Timer timer) {
        this.host = host;
        this.timer = timer;
    }

    /** The request arrived. Offline, the local songs are looked up now, before YTM's native search answers. */
    void start() {
        synchronized (this) {
            if (started) return;
            started = true;
            offline = host.offline();
            if (!offline) return;

            timer.post(nativeWaitOver, NATIVE_WAIT_MS);
        }
        requestLocal();
    }

    /**
     * YTM's native search answered.
     * @return true when that answer may go to the car as it is; false when it is held back for the local songs,
     * or is a late repeat.
     */
    boolean nativeAnswer(@Nullable List<I> items) {
        Answer<I> answer;
        synchronized (this) {
            if (finished) return false;
            if (nativeAnswerStands(items)) {
                finish();
                return true;
            }
            answer = hold(items);
        }
        afterHold(answer);
        return false;
    }

    /** The server search failed or ran out of time: the answer is the local songs, else the failure. */
    void serverFailed() {
        Answer<I> answer;
        synchronized (this) {
            if (finished) return;
            answer = hold(offline ? List.of() : null);
        }
        afterHold(answer);
    }

    /** Matches stand. Without them, only a successful online search stands; a failure or an offline miss falls back. */
    private boolean nativeAnswerStands(@Nullable List<I> items) {
        if (items != null && !items.isEmpty()) return true;
        if (!offline && items != null) return true;
        return local != null && local.isEmpty();
    }

    private void onNativeWaitOver() {
        Answer<I> answer;
        synchronized (this) {
            if (finished) return;
            answer = hold(List.of());
        }
        afterHold(answer);
    }

    /** Under the lock. Remembers what to deliver if the local songs have nothing. */
    @Nullable
    private Answer<I> hold(@Nullable List<I> items) {
        answerHeld = true;
        heldItems = items;
        return settle();
    }

    private void afterHold(@Nullable Answer<I> answer) {
        requestLocal();
        if (answer != null) host.deliver(answer.items());
    }

    private void requestLocal() {
        synchronized (this) {
            if (localRequested) return;
            localRequested = true;
        }
        host.background(() -> localArrived(host.localResults()));
    }

    private void localArrived(List<I> results) {
        Answer<I> answer;
        synchronized (this) {
            local = results;
            if (finished) return;
            // Offline the songs answer at once; they need not wait for the native search to come back empty.
            if (offline && !results.isEmpty()) {
                finish();
                answer = new Answer<>(results);
            } else {
                answer = settle();
            }
        }
        if (answer != null) host.deliver(answer.items());
    }

    /** Under the lock. Ready once the local songs are known and an answer is waiting for them. */
    @Nullable
    private Answer<I> settle() {
        if (!answerHeld || local == null) return null;

        finish();
        return new Answer<>(local.isEmpty() ? heldItems : local);
    }

    private void finish() {
        finished = true;
        timer.remove(nativeWaitOver);
    }
}
