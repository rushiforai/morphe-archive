package app.morphe.extension.chmate;

import android.os.SystemClock;
import android.util.LruCache;

/** Retains the displayed catalogue and claims each explicit next-page request once. */
final class BakusaiBoardPages {
    private final LruCache<String, State> boards = new LruCache<>(16);

    static final class State {
        BakusaiCatalogue.Page page;
        long queuedUntil;
        boolean busy;
    }

    static final class Read {
        final State state;
        final BakusaiCatalogue.Page previous;
        final boolean cachedOnly;

        Read(State state, BakusaiCatalogue.Page previous, boolean cachedOnly) {
            this.state = state;
            this.previous = previous;
            this.cachedOnly = cachedOnly;
        }
    }

    synchronized boolean queueNext(String key) {
        State state = boards.get(key);
        long now = SystemClock.elapsedRealtime();
        if (state == null || state.busy || state.page == null || state.page.next == null
                || state.queuedUntil > now) return false;
        state.queuedUntil = now + 3000;
        return true;
    }

    synchronized void cancelNext(String key) {
        State state = boards.get(key);
        if (state != null) state.queuedUntil = 0;
    }

    synchronized Read begin(String key) {
        State state = boards.get(key);
        if (state != null && state.busy && state.page != null)
            return new Read(state, state.page, true);
        if (state != null && state.queuedUntil > SystemClock.elapsedRealtime()) {
            state.queuedUntil = 0;
            state.busy = true;
            return new Read(state, state.page, false);
        }
        // A manual refresh starts a new catalogue. An older request may still
        // return to its caller, but it can no longer update this catalogue.
        state = new State();
        state.busy = true;
        boards.put(key, state);
        return new Read(state, null, false);
    }

    synchronized void finish(String key, Read read, BakusaiCatalogue.Page page) {
        if (boards.get(key) != read.state) return;
        read.state.page = page;
        read.state.busy = false;
    }
}
