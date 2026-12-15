/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/4376
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.shared.VideoInformation;

/** Keeps native styled cues and gives each language its own window identifiers. */
final class NativeCaptionPair {
    final UploadedCaptionPair tracks;
    @Nullable private final StableCaptionBlocks.Timeline source;
    private final List<Map<Integer, Integer>> ids = List.of(new HashMap<>(), new HashMap<>());

    NativeCaptionPair(UploadedCaptionPair tracks, @Nullable StableCaptionBlocks.Timeline source) {
        this.tracks = tracks;
        this.source = source;
    }

    synchronized List<?> at(long time, StableCaptionBlocks.State state) {
        List<Object> cues = new ArrayList<>();
        long authoredTime = authoredTime(time, state.automatic);
        append(cues, tracks.first(), authoredTime, state, 0);
        append(cues, tracks.second(), authoredTime, state, 1);
        CaptionSession translation = state.translation;
        if (source == null || translation == null || !translation.isActive()) return cues;

        if (translation.generated) {
            long template = StableCaptionBlocks.templateTime(state, time);
            if (template >= 0 && !appendFallback(cues, time, time, time, state) && template != time) {
                appendFallback(cues, template, time, time, state);
            }
        } else {
            StableCaptionBlockPolicy.Block block = StableCaptionBlockPolicy.at(translation.source, time);
            if (block != null) appendFallback(cues, time, time, block.start, state);
        }
        return cues;
    }

    private static long authoredTime(long time, boolean automatic) {
        if (!automatic) return time;

        // A positive ASR offset can yield the no-sample sentinel even while an uploaded cue is active.
        long playback = time >= 0 ? CaptionTimingPatch.playbackTime(time, true)
                : Utils.isCurrentlyOnMainThread() ? VideoInformation.getVideoTime() : time;
        return CaptionTimingPatch.sampleTime(playback, false);
    }

    private boolean appendFallback(List<Object> cues, long sample, long time, long key,
                                   StableCaptionBlocks.State state) {
        List<?> sampled = source.patch_getOriginalCaptions(sample);
        if (sampled == null) return false;

        for (Object item : sampled) {
            if (!(item instanceof StableCaptionBlocks.Cue cue) || !StableCaptionBlocks.hasVisibleText(cue)) continue;

            int language = tracks.first() == null ? 0 : 1;
            Object copy = cue.patch_copyBlockFrame(new StableCaptionBlocks.Frame(state, time, key, language, false));
            if (copy != null) cues.add(copy);
            return copy != null;
        }
        return false;
    }

    private void append(List<Object> cues, @Nullable StableCaptionBlocks.Timeline timeline, long time,
                        StableCaptionBlocks.State state, int language) {
        if (timeline == null) return;
        Map<Integer, Integer> mapping = ids.get(language);
        for (Object item : timeline.patch_getOriginalCaptions(time)) {
            if (!(item instanceof StableCaptionBlocks.Cue cue)) continue;
            int id = mapping.computeIfAbsent(cue.patch_getCaptionId(), ignored -> mapping.size() * 2 + language);
            Object copy = cue.patch_copyBlockFrame(new StableCaptionBlocks.Frame(state, time, id, language, true));
            if (copy != null) cues.add(copy);
        }
    }

    long nextAuthoredBoundary(long playbackTime) {
        long time = CaptionTimingPatch.sampleTime(playbackTime, false);
        return Math.min(nextBoundary(tracks.first(), time, playbackTime),
                nextBoundary(tracks.second(), time, playbackTime));
    }

    private static long nextBoundary(@Nullable StableCaptionBlocks.Timeline timeline, long time, long playbackTime) {
        if (timeline == null) return Long.MAX_VALUE;
        List<Long> events = timeline.patch_getCaptionEventTimes();
        int index = Collections.binarySearch(events, time);
        for (int next = index < 0 ? -index - 1 : index + 1; next < events.size(); next++) {
            long boundary = CaptionTimingPatch.playbackTime(events.get(next), false);
            if (boundary > playbackTime) return boundary;
        }
        return Long.MAX_VALUE;
    }

    /** The native windows already show uploaded slots; the overlay only draws missing slots. */
    UploadedCaptionPair.Frame fallback(CaptionSession.Snapshot translated) {
        return new UploadedCaptionPair.Frame(tracks.first() == null ? translated.primary : "",
                tracks.second() == null ? translated.secondary : "", translated.firstKey, translated.secondKey);
    }
}
