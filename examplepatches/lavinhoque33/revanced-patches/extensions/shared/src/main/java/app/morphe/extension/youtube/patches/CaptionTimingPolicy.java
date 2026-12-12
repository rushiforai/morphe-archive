/*
 * Copyright 2026 lavinhoque33.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Written by lavinhoque33, 2026-12-11
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.patches;

/**
 * Pure timing rules of the caption timing offset.
 * <p>
 * A positive offset shows every caption cue later, a negative offset earlier. The offset moves the
 * start and the end of every cue through the same function, so the cues stay back to back, in order, and never
 * overlap.
 * <p>
 * A cue cannot be shown before the video start. With a negative offset the cues of the first seconds would all
 * end at or before 0 if they were only moved by the offset and cut at 0, and the player would flash or skip them.
 * Instead the start of the video is eased in: until {@code 3 * |offset|} the source time is mapped to two thirds
 * of it, which is later than the plain shift. The cues of the first seconds are shown a little earlier and a
 * little shorter, none is lost, and from {@code 3 * |offset|} on the full offset applies.
 */
public final class CaptionTimingPolicy {
    public static final int MIN_OFFSET_MS = -5000;
    public static final int MAX_OFFSET_MS = 2000;
    public static final int OFFSET_STEP_MS = 100;

    /** End of the last cue of a track, which has no following cue. */
    static final long OPEN_END_MS = Long.MAX_VALUE;

    /** Eased start of a negative offset: a source time is shown at this fraction of it. */
    private static final long RAMP_NUMERATOR = 2;
    private static final long RAMP_DENOMINATOR = 3;

    private CaptionTimingPolicy() {}

    static int clampOffset(int offsetMs) {
        return Math.max(MIN_OFFSET_MS, Math.min(MAX_OFFSET_MS, offsetMs));
    }

    /**
     * @return The playback time a cue that starts at the source time is shown from. Never before the video start.
     */
    static long shiftStart(long sourceStartMs, int offsetMs) {
        return shift(sourceStartMs, clampOffset(offsetMs));
    }

    /**
     * @return The playback time a cue that ends at the source time is hidden at.
     * The open end of the last cue stays open.
     */
    static long shiftEnd(long sourceEndMs, int offsetMs) {
        if (sourceEndMs == OPEN_END_MS) return OPEN_END_MS;

        return shift(sourceEndMs, clampOffset(offsetMs));
    }

    /**
     * Maps the playback time to the time of the caption source, for text that is picked from the source
     * by the clock instead of by the native cue schedule. Seeking needs no extra handling,
     * since only the current clock is mapped.
     *
     * @param playbackMs The playback time, or a negative value if the clock is unknown.
     * @return The source time shown at the playback time. An unknown clock stays unknown.
     */
    static long toSourceTime(long playbackMs, int offsetMs) {
        if (playbackMs < 0) return playbackMs;

        int offset = clampOffset(offsetMs);
        long plain = playbackMs - offset;
        if (offset >= 0) return Math.max(0, plain);

        // Inverse of the eased start of a negative offset.
        long eased = (playbackMs * RAMP_DENOMINATOR + RAMP_NUMERATOR - 1) / RAMP_NUMERATOR;
        return Math.min(plain, eased);
    }

    private static long shift(long sourceMs, int offset) {
        long plain = sourceMs + offset;
        if (offset >= 0) return Math.max(0, plain);

        long eased = Math.max(0, sourceMs) * RAMP_NUMERATOR / RAMP_DENOMINATOR;
        return Math.max(plain, eased);
    }
}
