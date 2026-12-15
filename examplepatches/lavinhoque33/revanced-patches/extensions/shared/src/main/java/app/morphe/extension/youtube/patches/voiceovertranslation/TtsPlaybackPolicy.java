/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.voiceovertranslation;

/** Video-time decisions shared by both synthesis engines. All times are in milliseconds. */
final class TtsPlaybackPolicy {
    enum Action { HOLD, PLAY, DISCARD }

    record Start(long offsetMs, float rate) {}

    private static final long NATIVE_SEEK_CONFIRMATION_MS = 2_000;
    private static final long CLOCK_TOLERANCE_MS = 100;

    private int dispatchedThrough = -1;
    private boolean awaitingSeekSample;
    private long nativeSeekTarget = -1;
    private long nativeSeekDeadline;
    private boolean nativeSeekWasPlaying;

    void reset() {
        dispatchedThrough = -1;
        awaitingSeekSample = false;
        nativeSeekTarget = -1;
    }

    void seek() {
        reset();
        awaitingSeekSample = true;
    }

    void requestNativeSeek(long target, long now, boolean playing) {
        if (awaitingSeekSample || target < 0) return;
        nativeSeekTarget = target;
        nativeSeekDeadline = now + NATIVE_SEEK_CONFIRMATION_MS;
        nativeSeekWasPlaying = playing;
    }

    /**
     * A request can be rejected (e.g. during ads). Confirm only if the content clock
     * actually jumps to the target, not if ordinary playback progresses through it.
     */
    boolean confirmNativeSeek(long previous, long time, long sampleInterval, long now, float speed) {
        long target = nativeSeekTarget;
        if (target < 0) return false;
        if (now > nativeSeekDeadline) {
            nativeSeekTarget = -1;
            return false;
        }
        long advance = time - previous;
        float expectedAdvance = nativeSeekWasPlaying ? sampleInterval * speed : 0;
        boolean jumped = advance < 0 || advance > expectedAdvance + CLOCK_TOLERANCE_MS;
        if (previous < 0 || !jumped || time < target || time - target > 1_000 * Math.max(1.0f, speed)) {
            return false;
        }
        nativeSeekTarget = -1;
        return true;
    }

    boolean onClockSample() {
        boolean sought = awaitingSeekSample;
        awaitingSeekSample = false;
        return sought;
    }

    boolean awaitingSeek() {
        return awaitingSeekSample;
    }

    boolean canDispatch(int index) {
        return !awaitingSeekSample && index > dispatchedThrough;
    }

    void dispatched(int index) {
        dispatchedThrough = index;
    }

    Action action(boolean playing, long time, long start, long end) {
        if (awaitingSeekSample || time >= end) return Action.DISCARD;
        return playing && time >= start ? Action.PLAY : Action.HOLD;
    }

    /**
     * Fit using the decoder's actual duration and the clock at start, not at synthesis request.
     * Preserve the decoder's position if the remainder still fits. Otherwise seek forward, never back.
     * A null plan means there is no audio left on the slot's timeline.
     */
    static Start start(long time, long start, long end, long duration, long position,
                       boolean resuming, boolean maySeek, float maxRate) {
        long available = end - time;
        if (available <= 0 || duration <= position) return null;

        long offset = position;
        if (maySeek && (!resuming || duration - position > available * maxRate)) {
            float plannedRate = fit(duration, end - start, maxRate);
            offset = Math.max(position, (long) ((time - start) * (double) plannedRate));
        }
        if (offset >= duration) return null;
        return new Start(offset, fit(duration - offset, available, maxRate));
    }

    private static float fit(long duration, long available, float maxRate) {
        return Math.max(1.0f, Math.min(maxRate, duration / (float) available));
    }
}
