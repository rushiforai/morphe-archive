/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * Copyright (C) 2026 anddea
 * https://github.com/anddea/revanced-patches
 *
 * Original author(s):
 * - Morphe (https://github.com/MorpheApp)
 * - anddea (https://github.com/anddea)
 * - COOLak (https://github.com/COOLak)
 *
 * Modified by lavin33, 2026-12-04.
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.morphe.extension.youtube.patches.voiceovertranslation;

import androidx.annotation.GuardedBy;
import androidx.annotation.Nullable;

import java.util.List;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;

/**
 * Background prefetcher that synthesizes upcoming TTS audio into {@link TtsCache} ahead of
 * playback. The playhead slot or next slot comes first; speculative requests stay within
 * the next minute and yield to a fresh playhead or transcript snapshot.
 */
final class TtsPrefetcher {

    // Adaptive delay tiers based on segment distance (time) from play head.
    private static final int DISTANCE_IMMEDIATE_MS = 30_000;
    private static final int DISTANCE_NEAR_MS      = 60_000;

    private static final int DELAY_IMMEDIATE_MS  = 200;
    private static final int DELAY_NEAR_MS       = 1_000;
    private static final int DELAY_BACKGROUND_MS = 4_000;
    private static final int DELAY_IDLE_MS       = 60_000;

    // Backoff constants for handling server-side rate limits/errors.
    private static final int BACKOFF_MIN_MS      = 5_000;
    private static final int BACKOFF_MAX_MS      = 60_000; // Cap at 1 minute.
    private static final float BACKOFF_FACTOR    = 1.5f;

    private static final Object lock = new Object();

    @GuardedBy("lock")
    private static String currentVideoId = "";
    @GuardedBy("lock")
    private static List<TranscriptSegment> currentSegments = List.of();
    @GuardedBy("lock")
    private static long currentVideoTimeMs;
    @GuardedBy("lock")
    private static boolean running;
    @GuardedBy("lock")
    private static long revision;
    private static final TtsEngine engine = TtsEngine.INSTANCE;

    private record NextFetch(int index, TranscriptSegment segment) {}

    static void updateVideo(String videoId, List<TranscriptSegment> segments) {
        if (Settings.GOOGLE_VOT_USE_NATIVE_TTS.get()) {
            clear();
            return;
        }
        synchronized (lock) {
            currentVideoId = videoId;
            currentSegments = segments;
            currentVideoTimeMs = Math.max(0, GoogleVoiceOverTranslationPatch.videoPositionHint);
            signalUpdate();
            if (!running) startBackgroundThread();
        }
    }

    static void clear() {
        synchronized (lock) {
            currentVideoId = "";
            currentSegments = List.of();
            currentVideoTimeMs = 0;
            signalUpdate();
        }
    }

    static void updateTime(long timeMs) {
        synchronized (lock) {
            if (currentVideoId.isEmpty() || currentVideoTimeMs == timeMs) return;
            currentVideoTimeMs = timeMs;
            signalUpdate();
        }
    }

    static void triggerRescan() {
        synchronized (lock) {
            if (running) signalUpdate();
        }
    }

    @GuardedBy("lock")
    private static void signalUpdate() {
        revision++;
        lock.notifyAll();
    }

    @GuardedBy("lock")
    private static void startBackgroundThread() {
        running = true;
        Utils.runOnBackgroundThread(() -> {
            try {
                runPrefetchLoop();
            } finally {
                synchronized (lock) {
                    running = false;
                }
            }
        });
    }

    private static void runPrefetchLoop() {
        long lastFetchTimeMs = 0;
        String lastVideoId = "";
        int currentBackoffMs = 0;

        while (!Thread.currentThread().isInterrupted()) {
            String videoId;
            List<TranscriptSegment> segments;
            final long timeMs;
            final long snapshotRevision;
            synchronized (lock) {
                videoId = currentVideoId;
                segments = currentSegments;
                timeMs = currentVideoTimeMs;
                snapshotRevision = revision;
            }

            if (!videoId.equals(lastVideoId)) {
                lastVideoId = videoId;
                lastFetchTimeMs = 0;
                currentBackoffMs = 0;
            }

            if (videoId.isEmpty() || segments.isEmpty()
                    || !Settings.GOOGLE_VOT_ENABLED.get()
                    || !Settings.GOOGLE_VOT_SESSION_ENABLED.get()
                    || Settings.GOOGLE_VOT_USE_NATIVE_TTS.get()) {
                if (waitOnLock(DELAY_IDLE_MS, snapshotRevision)) return;
                continue;
            }

            String voiceLang = GoogleVoiceOverTranslationPatch.resolveTargetLang();
            String voice = VoiceCatalog.resolve(voiceLang, Settings.GOOGLE_VOT_TTS_VOICE_TYPE.get());

            if (voice == null) {
                if (waitOnLock(DELAY_IDLE_MS, snapshotRevision)) return;
                continue;
            }

            NextFetch next = findNextToFetch(videoId, segments, timeMs, voice, voiceLang);
            if (next == null) {
                if (waitOnLock(DELAY_IDLE_MS, snapshotRevision)) return;
            } else {
                long distanceMs = Math.max(0, next.segment.playbackStartMs - timeMs);
                int delay = currentBackoffMs > 0 ? currentBackoffMs : prefetchDelay(distanceMs);

                final long now = System.currentTimeMillis();
                final long elapsed = now - lastFetchTimeMs;

                if (elapsed < delay) {
                    if (waitOnLock(delay - elapsed, snapshotRevision)) return;
                    continue;
                }

                if (!isCurrentRevision(snapshotRevision)) continue;
                final boolean success = fetch(videoId, segments, next.segment, next.index, voice, voiceLang);
                lastFetchTimeMs = System.currentTimeMillis();

                synchronized (lock) {
                    if (!isCurrentSnapshot(videoId, segments)) continue;
                    if (success) {
                        currentBackoffMs = Math.max(0, currentBackoffMs - 500);
                    } else {
                        if (currentBackoffMs == 0) currentBackoffMs = BACKOFF_MIN_MS;
                        else currentBackoffMs = (int) Math.min(BACKOFF_MAX_MS, currentBackoffMs * BACKOFF_FACTOR);
                    }
                }
            }
        }
    }


    private static int prefetchDelay(long distanceMs) {
        if (distanceMs <= DISTANCE_IMMEDIATE_MS) return DELAY_IMMEDIATE_MS;
        if (distanceMs <= DISTANCE_NEAR_MS) return DELAY_NEAR_MS;
        return DELAY_BACKGROUND_MS;
    }

    private static boolean isCurrentRevision(long snapshotRevision) {
        synchronized (lock) {
            return revision == snapshotRevision;
        }
    }

    /** @return true if interrupted (caller should stop the loop). */
    private static boolean waitOnLock(long millis, long snapshotRevision) {
        synchronized (lock) {
            if (revision != snapshotRevision) return false;
            try {
                lock.wait(millis);
                return false;
            } catch (InterruptedException ex) {
                GoogleVoiceOverTranslationPatch.logError(() -> "Prefetch thread interrupted", ex);
                Thread.currentThread().interrupt();
                return true;
            }
        }
    }

    @Nullable
    private static NextFetch findNextToFetch(String videoId, List<TranscriptSegment> segments,
                                             long timeMs, String voice, String lang) {
        boolean foundUpcoming = false;
        for (int i = 0; i < segments.size(); i++) {
            TranscriptSegment segment = segments.get(i);
            if (segment.playbackEndMs <= timeMs) continue;
            if (foundUpcoming && segment.playbackStartMs - timeMs > DISTANCE_NEAR_MS) break;

            // Failed translations retain source text, so never send them to the selected voice.
            if (TranscriptFetcher.isSpokenLanguageDifferent(lang, segment.lang)
                    || TranscriptTranslator.isAwaitingTranslationAt(i, segment.startMs, segment.text)) continue;
            foundUpcoming = true;
            if (TtsCache.notCached(videoId, i, voice, lang, segment.text)) {
                return new NextFetch(i, segment);
            }
        }
        return null;
    }

    @GuardedBy("lock")
    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    private static boolean isCurrentSnapshot(String videoId, List<TranscriptSegment> segments) {
        return videoId.equals(currentVideoId) && segments == currentSegments;
    }

    private static boolean fetch(String videoId, List<TranscriptSegment> segments,
                                 TranscriptSegment seg, int index, String voice, String lang) {
        try {
            final long start = System.currentTimeMillis();
            final byte[] data = engine.prefetch(seg.text, voice, lang);
            if (data.length > 0) {
                // Keyed by text: another batch publication cannot invalidate identical audio.
                TtsCache.put(videoId, index, voice, lang, seg.text, data);
                final int textSubstringLength = 30;
                Logger.printDebug(() -> "prefetched TTS: " + videoId
                        + " segment: " + index + "/" + segments.size() + " fetchTime: "
                        + (System.currentTimeMillis() - start) + "ms text: "
                        + (seg.text.length() > textSubstringLength ? seg.text
                        .substring(0, textSubstringLength).concat("...") : seg.text));
                Utils.runOnMainThread(() -> audioReady(videoId, segments, seg, index, voice, lang, data.length));
                return true;
            }
            return false;
        } catch (Exception ex) {
            GoogleVoiceOverTranslationPatch.logError(() -> "Prefetch failed for segment " + index, ex);
            return false;
        }
    }

    private static void audioReady(String videoId, List<TranscriptSegment> segments, TranscriptSegment segment,
                                   int index, String voice, String lang, int bytes) {
        long position;
        boolean current;
        synchronized (lock) {
            if (!videoId.equals(currentVideoId)) return;
            current = isCurrentSnapshot(videoId, segments);
            position = currentVideoTimeMs;
        }
        if (current && segment.playbackStartMs > position && !Settings.GOOGLE_VOT_USE_NATIVE_TTS.get()
                && lang.equals(GoogleVoiceOverTranslationPatch.resolveTargetLang())
                && voice.equals(VoiceCatalog.resolve(lang, Settings.GOOGLE_VOT_TTS_VOICE_TYPE.get()))) {
            segment.durationMs = TtsEngine.mp3DurationMs(bytes);
            engine.adjustPlaybackTimes(segments, index, GoogleVoiceOverTranslationPatch.getActiveIndex(),
                    videoId, voice, lang, position);
        }
        GoogleVoiceOverTranslationPatch.refreshPlayback();
    }
}
