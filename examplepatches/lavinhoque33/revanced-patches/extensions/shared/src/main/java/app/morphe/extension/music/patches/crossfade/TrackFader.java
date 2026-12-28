/*
 * Copyright (C) 2026 lavinhoque33
 *
 * This program is free software: you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 *
 * Written by lavinhoque33, 2026-12-02.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.crossfade;

/**
 * Decides what an audio track does when the player pauses, starts, flushes or releases it.
 *
 * <p>A fade-out keeps the track playing while its output ramps to silence, then pauses it. The player
 * has already moved on, so a start or a release that arrives during the fade must neither stack on it
 * nor leave the output quiet. Ramps run in the audio server and need no further volume writes; the
 * only work left on a timer is the final pause. Calls may arrive from the playback thread, the thread
 * that releases tracks and the timer, so every method holds the monitor.
 */
final class TrackFader {
    enum Phase { NEW, PLAYING, FADING_OUT, FADING_IN, PAUSED, RELEASED }

    /** The platform audio track. Implementations never throw. */
    interface Actuator {
        void play();

        void pause();

        void flush();

        void release();

        /**
         * Ramps the output level to silence or to full volume, starting from the current level.
         * Returns false when the device cannot ramp; nothing changed then.
         */
        boolean ramp(boolean fadeIn, long durationMs);

        /** Returns the output level to the track's own volume. */
        void clearRamp();

        /** Milliseconds of audio queued in the track, or -1 when unknown. */
        long queuedMs();
    }

    interface Timer {
        void after(long delayMs, Runnable task);
    }

    /** The server runs a ramp by audio frames; the final pause waits a little past its nominal end. */
    static final long GRACE_MS = 30;

    private final Actuator actuator;
    private final Timer timer;
    private Phase phase;
    private int epoch;
    private boolean releaseRequested;

    TrackFader(Actuator actuator, Timer timer, boolean playing) {
        this.actuator = actuator;
        this.timer = timer;
        this.phase = playing ? Phase.PLAYING : Phase.NEW;
    }

    synchronized Phase phase() {
        return phase;
    }

    /** The player pauses the track; {@code fadeMs} is how long it may keep playing to fade out. */
    synchronized void pause(long fadeMs) {
        pause(fadeMs, false);
    }

    /**
     * The player pauses the track. {@code fed} tells that the player keeps writing audio to it while it
     * fades out, which a pause does and a seek, that replaces the track, does not; a fed fade-out that
     * outlasts the queued audio is shortened.
     */
    synchronized void pause(long fadeMs, boolean fed) {
        switch (phase) {
            case PLAYING:
            case FADING_IN:
                if (fadeMs > 0 && actuator.ramp(false, fadeMs)) {
                    startFade(Phase.FADING_OUT, fadeMs);
                    if (fed) watchFeed(epoch);
                } else {
                    stopNow();
                }
                break;
            case NEW:
            case PAUSED:
                actuator.pause();
                phase = Phase.PAUSED;
                break;
            default:
                break;
        }
    }

    /** The player starts the track; {@code fadeInMs} is 0 for a plain start. */
    synchronized void play(long fadeInMs) {
        if (releaseRequested) return;
        switch (phase) {
            case NEW:
            case PAUSED:
                startOrRestore(fadeInMs);
                break;
            case FADING_OUT:
                // The pause was undone midway: climb back from wherever the fade-out got to.
                startOrRestore(Math.max(FadeShape.RESTORE_MS, fadeInMs));
                break;
            case PLAYING:
            case FADING_IN:
                actuator.play();
                break;
            default:
                break;
        }
    }

    /** The player pauses a playing track right before it discards it, as it does for every seek. */
    synchronized void pauseForFlush() {
        switch (phase) {
            case FADING_OUT:
                break;
            case PLAYING:
            case FADING_IN:
                stopNow();
                break;
            case NEW:
            case PAUSED:
                actuator.pause();
                break;
            default:
                break;
        }
    }

    /** {@code AudioTrack.flush}; a track that is still fading out keeps its audio. */
    synchronized void flush() {
        if (phase != Phase.FADING_OUT && phase != Phase.RELEASED) actuator.flush();
    }

    /** {@code AudioTrack.release}; deferred while the track fades out, so it never ends in a cut. */
    synchronized void release() {
        if (phase == Phase.RELEASED) return;
        if (phase == Phase.FADING_OUT) releaseRequested = true;
        else releaseNow();
    }

    /** Ends a fade-out at once, for output that must fall silent immediately. */
    synchronized void cut() {
        if (phase != Phase.FADING_OUT) return;
        stopNow();
        if (releaseRequested) releaseNow();
    }

    private void startOrRestore(long rampMs) {
        if (rampMs > 0 && actuator.ramp(true, rampMs)) {
            actuator.play();
            startFade(Phase.FADING_IN, rampMs);
        } else {
            epoch++;
            actuator.clearRamp();
            actuator.play();
            phase = Phase.PLAYING;
        }
    }

    private void startFade(Phase next, long durationMs) {
        phase = next;
        int token = ++epoch;
        timer.after(durationMs + GRACE_MS, () -> finishFade(token));
    }

    private void watchFeed(int token) {
        timer.after(FadeShape.WATCH_MS, () -> checkFeed(token));
    }

    /** A fade that outlasts the queued audio ends early through a short ramp, never in a cut. */
    private synchronized void checkFeed(int token) {
        if (token != epoch || phase != Phase.FADING_OUT) return;

        long queuedMs = actuator.queuedMs();
        if (queuedMs < 0 || queuedMs >= FadeShape.GUARD_MS) {
            watchFeed(token);
            return;
        }

        long shortMs = FadeShape.shortFadeMs(queuedMs);
        if (actuator.ramp(false, shortMs)) startFade(Phase.FADING_OUT, shortMs);
        else stopNow();
    }

    private void stopNow() {
        epoch++;
        actuator.pause();
        phase = Phase.PAUSED;
    }

    private void releaseNow() {
        epoch++;
        phase = Phase.RELEASED;
        actuator.release();
    }

    private synchronized void finishFade(int token) {
        if (token != epoch) return;
        if (phase == Phase.FADING_OUT) {
            // The ramp stays at silence while paused, so a later start cannot burst.
            actuator.pause();
            phase = Phase.PAUSED;
            if (releaseRequested) releaseNow();
        } else if (phase == Phase.FADING_IN) {
            actuator.clearRamp();
            phase = Phase.PLAYING;
        }
    }
}
