/*
 * Copyright 2026 lavinhoque33.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Written by lavinhoque33, 2026-12-11
 */

package app.morphe.extension.youtube.patches;

import app.morphe.extension.youtube.settings.Settings;

/**
 * Shifts when caption cues are shown. Applies to every caption track, including stable caption blocks,
 * since the cue schedule of the native player is shifted.
 */
@SuppressWarnings("unused")
public final class CaptionTimingPatch {
    private CaptionTimingPatch() {}

    /**
     * Injection point.
     * Called with the start of each cue of the native caption schedule.
     */
    public static long shiftStart(long sourceStartMs) {
        return CaptionTimingPolicy.shiftStart(sourceStartMs, Settings.CAPTION_TIMING_OFFSET.get());
    }

    /**
     * Injection point.
     * Called with the end of each cue of the native caption schedule.
     */
    public static long shiftEnd(long sourceEndMs) {
        return CaptionTimingPolicy.shiftEnd(sourceEndMs, Settings.CAPTION_TIMING_OFFSET.get());
    }

    /**
     * @param playbackMs The video time, or a negative value if unknown.
     * @return The time of the caption source that is on screen at the video time.
     */
    static long sourceTime(long playbackMs) {
        return CaptionTimingPolicy.toSourceTime(playbackMs, Settings.CAPTION_TIMING_OFFSET.get());
    }
}
