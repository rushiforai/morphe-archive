package app.voidhack.extension.applemusic.playback;

import java.util.WeakHashMap;

final class BackgroundPlaybackPolicy {
    // Both Apple players report 1 for buffering or ready with playWhenReady set.
    private static final int PLAYING = 1;
    static final long START_TIMEOUT_MS = 10_000L;

    private static final class State {
        boolean playing;
        boolean cancelled;
        boolean resuming;
        long pendingUntil;
    }

    // Commands, player callbacks and task removal can run on different threads.
    private final WeakHashMap<Object, State> controllers = new WeakHashMap<>();

    synchronized void playRequested(Object controller, long now) {
        State state = controllers.computeIfAbsent(controller, key -> new State());
        state.cancelled = false;
        state.pendingUntil = Math.max(state.pendingUntil, now + START_TIMEOUT_MS);
    }

    void prepare(Object controller, Object provider, boolean playWhenReady, long now) {
        if (provider == null) return;
        if (playWhenReady) playRequested(controller, now);
        else clear(controller);
    }

    synchronized void focusLost(Object controller) {
        State state = controllers.get(controller);
        if (state == null) return;
        state.resuming = false;
        state.playing = false;
        state.pendingUntil = 0;
    }

    synchronized void resumingOnFocusGain(Object controller) {
        controllers.computeIfAbsent(controller, key -> new State()).resuming = true;
    }

    synchronized void focusResult(Object controller, boolean granted, long now) {
        State state = controllers.computeIfAbsent(controller, key -> new State());
        boolean resume = state.resuming;
        state.resuming = false;
        if (!granted) {
            state.pendingUntil = 0;
            return;
        }
        if (resume) state.cancelled = false;
        if (!state.cancelled) state.pendingUntil = Math.max(state.pendingUntil, now + START_TIMEOUT_MS);
    }

    synchronized void stateChanged(Object controller, Object source, Object active,
                                   int reported, int current) {
        if (source != active || reported != current) return;
        State state = controllers.computeIfAbsent(controller, key -> new State());
        if (state.cancelled) return;
        // Keep the short start window alive across stale old-queue callbacks during async prepare.
        state.playing = current == PLAYING;
    }

    synchronized void restart(Object controller, long now) {
        State state = controllers.computeIfAbsent(controller, key -> new State());
        if (!state.cancelled) state.pendingUntil = Math.max(state.pendingUntil, now + START_TIMEOUT_MS);
    }

    synchronized void playerError(Object controller, int current, boolean fatal) {
        State state = controllers.computeIfAbsent(controller, key -> new State());
        if (state.cancelled) return;
        // A queue replacement confirmation can leave the previous song playing, while
        // fatal lease/account errors stop playback immediately after notifying listeners.
        state.playing = !fatal && current == PLAYING;
        state.pendingUntil = 0;
    }

    synchronized void clear(Object controller) {
        // Already posted commands will still be delivered by the controller.
        State state = controllers.computeIfAbsent(controller, key -> new State());
        state.cancelled = true;
        state.resuming = false;
        state.playing = false;
        state.pendingUntil = 0;
    }

    synchronized boolean keepPlaying(boolean enabled, Object controller, long now) {
        if (!enabled) return false;
        State state = controllers.get(controller);
        return state != null && (state.playing || now < state.pendingUntil);
    }
}
