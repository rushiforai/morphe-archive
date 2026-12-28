/*
 * Copyright (C) 2026 lavinhoque33
 *
 * This program is free software: you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 *
 * Modified by lavinhoque33, 2026-12-03.
 * Written by lavinhoque33, 2026-12-02.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.crossfade;

/**
 * What the listener just asked for, as short-lived arms.
 *
 * <p>The player reports a pause or resume request first and touches the audio track a few
 * milliseconds later, on another thread. An arm joins the two and expires quickly, so a track
 * paused for any other reason, such as a rebuffer or a seek inside the player, is never faded.
 * Times are caller-supplied milliseconds from one monotonic clock.
 */
final class FadeIntent {
    /** How long a pause or resume request may wait for the audio track. */
    static final long REQUEST_TTL_MS = 500;
    /** A seek reaches the audio track after the player has stopped its renderers. */
    static final long SEEK_TTL_MS = 1_500;
    /** The native audio/video switch loads and starts a new track; it must stay instant. */
    static final long MODE_SWITCH_MS = 3_000;
    /** Headphones that were just unplugged must be silenced at once. */
    static final long NOISY_MS = 2_000;
    /** A seek right after a track loads restores its position; it is part of the load, not the listener's. */
    static final long LOAD_SEEK_QUIET_MS = 1_500;

    private long pauseUntil;
    private long resumeUntil;
    private long seekUntil;
    private long seekFadeUntil;
    private long suppressedUntil;
    private long loadUntil;
    private long noisyUntil;
    private boolean pausedByRequest;

    /** A pause or resume request; mode switches and other suppressed moments never arm anything. */
    synchronized void onPlayWhenReady(boolean play, long now) {
        if (now < suppressedUntil) return;
        if (play) {
            // Only a track the listener had paused fades back in; a new track starts at full volume.
            // The same request can arrive twice, from the track crossfade and from the player itself:
            // the repeat must keep the arm the first one set.
            boolean armed = now < resumeUntil;
            resumeUntil = pausedByRequest || armed ? now + REQUEST_TTL_MS : 0;
            pauseUntil = 0;
            pausedByRequest = false;
        } else {
            pauseUntil = now + REQUEST_TTL_MS;
            resumeUntil = 0;
            pausedByRequest = true;
        }
    }

    /** A muted pause is immediate, but still counts as a pause for the next audible resume. */
    synchronized void onMutedPause() {
        pauseUntil = resumeUntil = seekUntil = seekFadeUntil = 0;
        pausedByRequest = true;
    }

    /** True once for the audio track pause that follows a pause request. */
    synchronized boolean consumePause(long now) {
        boolean armed = now < pauseUntil && now >= suppressedUntil && now >= noisyUntil;
        pauseUntil = 0;
        return armed;
    }

    /** True once for the audio track start that follows a resume request. */
    synchronized boolean consumeResume(long now) {
        boolean armed = now < resumeUntil && now >= suppressedUntil && now >= noisyUntil;
        resumeUntil = 0;
        return armed;
    }

    /** A seek was requested. It matters only if the audio track is then paused, as it is while audio plays. */
    synchronized void armSeek(long now) {
        if (now >= suppressedUntil && now >= loadUntil) seekUntil = now + SEEK_TTL_MS;
    }

    /**
     * True once for the audio track pause that follows a seek of playing audio, which lets the old audio
     * fade out. It also opens the window in which the audio of the new position fades in, so a seek while
     * paused, which never pauses a track, is never faded.
     */
    synchronized boolean consumeSeekPause(long now) {
        boolean armed = now < seekUntil && now >= suppressedUntil && now >= noisyUntil;
        seekUntil = 0;
        if (armed) seekFadeUntil = now + SEEK_TTL_MS;
        return armed;
    }

    /**
     * True while the audio that replaces the seeked one may fade in. Not consumed: the player can flush
     * its output more than once for one seek, and fading in again before any audio arrives is harmless.
     */
    synchronized boolean seekFadePending(long now) {
        return now < seekFadeUntil && now >= suppressedUntil && now >= noisyUntil;
    }

    /** A new track, a stop or a queue move: whatever was pending belongs to the old track. */
    synchronized void onTrackBoundary(long now) {
        loadUntil = now + LOAD_SEEK_QUIET_MS;
        pauseUntil = 0;
        resumeUntil = 0;
        seekUntil = 0;
        seekFadeUntil = 0;
        pausedByRequest = false;
    }

    /** The native audio/video switch: no fade of any kind until it has loaded. */
    synchronized void onModeSwitch(long now) {
        suppressedUntil = now + MODE_SWITCH_MS;
        onTrackBoundary(now);
    }

    /** The output is about to move to the speaker: stop at once, never fade. */
    synchronized void onNoisy(long now) {
        noisyUntil = now + NOISY_MS;
        pauseUntil = 0;
        seekUntil = 0;
        seekFadeUntil = 0;
    }

    synchronized boolean suppressed(long now) {
        return now < suppressedUntil;
    }
}
