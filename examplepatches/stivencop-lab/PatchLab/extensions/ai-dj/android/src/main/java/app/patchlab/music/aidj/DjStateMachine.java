package app.patchlab.music.aidj;

import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Thread-safe finite state machine for PatchLab AI DJ with cooperative cancellation tokens.
 */
public final class DjStateMachine {

    public enum State {
        DISABLED,
        IDLE,
        WAITING_FOR_CONTEXT,
        GENERATING_SCRIPT,
        GENERATING_AUDIO,
        AUDIO_READY,
        SCHEDULED,
        DUCKING,
        SPEAKING,
        RESTORING_VOLUME,
        CANCELLED,
        ERROR
    }

    public interface StateListener {
        void onStateChanged(State previous, State current, String detail);
    }

    private final AtomicReference<State> state = new AtomicReference<>(State.DISABLED);
    private final AtomicLong generationToken = new AtomicLong(0L);
    private final CopyOnWriteArrayList<StateListener> listeners = new CopyOnWriteArrayList<>();
    private volatile String lastDetail = "";

    public State getState() {
        return state.get();
    }

    public String getLastDetail() {
        return lastDetail;
    }

    public long currentToken() {
        return generationToken.get();
    }

    public long bumpToken() {
        return generationToken.incrementAndGet();
    }

    public boolean isTokenValid(long token) {
        return token == generationToken.get() && state.get() != State.DISABLED;
    }

    public void addListener(StateListener listener) {
        if (listener != null) {
            listeners.addIfAbsent(listener);
        }
    }

    public void removeListener(StateListener listener) {
        if (listener != null) {
            listeners.remove(listener);
        }
    }

    public State transition(State next, String detail) {
        if (next == null) return state.get();
        State prev = state.getAndSet(next);
        lastDetail = detail != null ? detail : "";
        if (prev != next || (detail != null && !detail.isEmpty())) {
            for (StateListener l : listeners) {
                try {
                    l.onStateChanged(prev, next, lastDetail);
                } catch (Throwable ignored) {}
            }
        }
        return prev;
    }

    public boolean compareAndTransition(State expected, State next, String detail) {
        if (state.compareAndSet(expected, next)) {
            lastDetail = detail != null ? detail : "";
            for (StateListener l : listeners) {
                try {
                    l.onStateChanged(expected, next, lastDetail);
                } catch (Throwable ignored) {}
            }
            return true;
        }
        return false;
    }

    public boolean isSpeakingOrDucking() {
        State s = state.get();
        return s == State.DUCKING || s == State.SPEAKING || s == State.RESTORING_VOLUME;
    }
}
