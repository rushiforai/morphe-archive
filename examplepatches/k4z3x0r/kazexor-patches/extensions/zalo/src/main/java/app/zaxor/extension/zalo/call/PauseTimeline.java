/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.call;

import java.util.ArrayList;

/**
 * Paused intervals of one video-call recording, in {@link System#nanoTime()} nanoseconds relative
 * to the moment the native WAV recorder started. Used to keep the video timestamps continuous
 * (paused time is removed) and to cut the same ranges out of the WAV when muxing.
 * Thread-safe: the frame clock writes it on the main thread, the encoder drain thread reads it.
 */
final class PauseTimeline {
    private final long startNs;
    /** {start, end} pairs relative to {@link #startNs}; end is -1 while the pause is still open. */
    private final ArrayList<long[]> intervals = new ArrayList<>();

    PauseTimeline(long startNs, boolean startPaused) {
        this.startNs = startNs;
        if (startPaused) intervals.add(new long[] { 0, -1 });
    }

    long startNs() {
        return startNs;
    }

    synchronized boolean isPaused() {
        return !intervals.isEmpty() && intervals.get(intervals.size() - 1)[1] < 0;
    }

    synchronized void pause(long nowNs) {
        if (isPaused()) return;
        intervals.add(new long[] { Math.max(0, nowNs - startNs), -1 });
    }

    synchronized void resume(long nowNs) {
        if (!isPaused()) return;
        long[] open = intervals.get(intervals.size() - 1);
        open[1] = Math.max(open[0], nowNs - startNs);
    }

    /** Total paused time before {@code relativeNs} (an open pause counts up to that point). */
    synchronized long pausedBefore(long relativeNs) {
        long total = 0;
        for (long[] interval : intervals) {
            if (interval[0] >= relativeNs) break;
            long end = interval[1] < 0 ? relativeNs : Math.min(interval[1], relativeNs);
            total += Math.max(0, end - interval[0]);
        }
        return total;
    }

    /** Time actually recorded (not paused) up to {@code nowNs}. */
    synchronized long recordedNs(long nowNs) {
        long relative = Math.max(0, nowNs - startNs);
        return relative - pausedBefore(relative);
    }

    /**
     * Flattened {start, end} pairs of every pause, relative to the start. A pause still open at the
     * end runs to {@link Long#MAX_VALUE}, so the WAV is cut to its end.
     */
    synchronized long[] cuts() {
        long[] flat = new long[intervals.size() * 2];
        for (int index = 0; index < intervals.size(); index++) {
            long[] interval = intervals.get(index);
            flat[index * 2] = interval[0];
            flat[index * 2 + 1] = interval[1] < 0 ? Long.MAX_VALUE : interval[1];
        }
        return flat;
    }
}
