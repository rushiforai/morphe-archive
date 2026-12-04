/*
 * Copyright (C) 2026 lavinhoque33
 *
 * This program is free software: you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 *
 * Written by lavinhoque33, 2026-12-02.
 */
package app.morphe.extension.music.patches.crossfade;

import app.morphe.extension.music.patches.CrossfadeManager.FadeCurve;

/** Timing and curve math of the pause, resume and seek fades; free of Android types. */
final class FadeShape {
    /** Audio the platform may still mix between a volume command and the matching pause, in milliseconds. */
    static final long SAFETY_MS = 40;
    /** Shorter fades are inaudible as a fade, so the track is paused at once instead. */
    static final long MIN_FADE_MS = 30;
    /** Ramp back to full volume after a fade-out was interrupted, even with fades turned off meanwhile. */
    static final long RESTORE_MS = 60;
    /** Curve points per ramp; the platform accepts at most 16. */
    static final int POINTS = 12;
    /** How often the player's loop wakes to feed a track that fades out after a pause. */
    static final long FEED_INTERVAL_MS = 10;
    /** The loop is kept awake this much past the end of a fade-out, so its pause is never starved. */
    static final long HOLD_MARGIN_MS = 150;
    /** A fading track is checked this often for audio running out. */
    static final long WATCH_MS = 15;
    /** Less queued audio than this means the player is not feeding the track fast enough. */
    static final long GUARD_MS = 60;
    static final long MIN_SHORT_FADE_MS = 15;
    static final long SHORT_FADE_MARGIN_MS = 15;

    private FadeShape() { }

    /**
     * The longest fade-out of a seek that the audio already queued in the old track can carry.
     *
     * <p>A seek replaces the track, so the old one is never fed again and may fade only as long as it
     * still holds audio. Returns 0 when the queue is unknown or too short for an audible fade.
     */
    static long fadeOutBudgetMs(long requestedMs, long queuedMs) {
        if (requestedMs <= 0 || queuedMs < 0) return 0;
        long usable = queuedMs - SAFETY_MS;
        return usable < MIN_FADE_MS ? 0 : Math.min(requestedMs, usable);
    }

    /**
     * The fade-out of a pause. The player's loop keeps feeding the same track while it fades, so the
     * requested time is granted whole; only a track with too little audio to start from is paused at once.
     */
    static long pauseFadeMs(long requestedMs, long queuedMs) {
        if (requestedMs <= 0 || queuedMs < 0) return 0;
        return queuedMs - SAFETY_MS < MIN_FADE_MS ? 0 : requestedMs;
    }

    /** The fade is shortened to this once the feed falls behind, so it ends before the audio does. */
    static long shortFadeMs(long queuedMs) {
        return Math.max(MIN_SHORT_FADE_MS, queuedMs - SHORT_FADE_MARGIN_MS);
    }

    /** The player's next wake-up delay; short while a pause fades out so the track keeps being fed. */
    static long wakeIntervalMs(long intervalMs, long nowMs, long holdUntilMs) {
        return nowMs < holdUntilMs ? Math.min(intervalMs, FEED_INTERVAL_MS) : intervalMs;
    }

    /** Queued audio in milliseconds, never more than the track can hold; -1 when the rate is unknown. */
    static long queuedMs(long submittedFrames, long playedFrames, long capacityFrames, int sampleRate) {
        if (sampleRate <= 0) return -1;
        long queued = Math.max(0, submittedFrames - playedFrames);
        if (capacityFrames > 0) queued = Math.min(queued, capacityFrames);
        return queued * 1000 / sampleRate;
    }

    /** Evenly spaced curve positions from 0 to 1. */
    static float[] times() {
        float[] times = new float[POINTS];
        for (int index = 0; index < POINTS; index++) times[index] = index / (float) (POINTS - 1);
        return times;
    }

    /** Volumes of a fade-in or fade-out; the endpoints are exact so a ramp never ends at a stray level. */
    static float[] volumes(FadeCurve curve, boolean fadeIn) {
        float[] volumes = new float[POINTS];
        for (int index = 0; index < POINTS; index++) {
            float t = index / (float) (POINTS - 1);
            volumes[index] = clamp(fadeIn ? curve.in(t) : curve.out(t));
        }
        volumes[0] = fadeIn ? 0f : 1f;
        volumes[POINTS - 1] = fadeIn ? 1f : 0f;
        return volumes;
    }

    private static float clamp(float volume) {
        return Math.max(0f, Math.min(1f, volume));
    }
}
