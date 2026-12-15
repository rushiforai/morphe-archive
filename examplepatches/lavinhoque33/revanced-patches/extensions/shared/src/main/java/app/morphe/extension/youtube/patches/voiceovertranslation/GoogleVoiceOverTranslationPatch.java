/*
 * Copyright (C) 2026 anddea
 * https://github.com/anddea/revanced-patches
 *
 * Original author(s):
 * - Morphe (https://github.com/MorpheApp)
 * - anddea (https://github.com/anddea)
 * - COOLak (https://github.com/COOLak)
 * - kondratjev (https://github.com/kondratjev)
 *
 * Modified by lavin33, 2026-12-04.
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.morphe.extension.youtube.patches.voiceovertranslation;

import static app.morphe.extension.shared.utils.StringRef.str;
import static app.morphe.extension.shared.settings.BaseSettings.DEBUG;
import static app.morphe.extension.youtube.patches.voiceovertranslation.TranscriptTranslator.TRANSLATION_SERVICE_MY_MEMORY;
import static app.morphe.extension.youtube.patches.voiceovertranslation.TranscriptTranslator.TRANSLATION_SERVICE_CUSTOM;
import static app.morphe.extension.youtube.patches.voiceovertranslation.TranscriptTranslator.TRANSLATION_SERVICE_OPENROUTER;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.net.Uri;
import android.os.Bundle;
import android.os.SystemClock;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.util.Pair;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;

import java.io.File;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.shared.ui.CustomDialog;
import app.morphe.extension.youtube.shared.VideoInformation;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.PlayerType;
import app.morphe.extension.youtube.shared.RootView;
import app.morphe.extension.youtube.shared.VideoState;
import app.morphe.extension.youtube.utils.GeminiManager;

/**
 * Orchestrator for the voice-over translation feature: reacts to video time/state changes,
 * fetches and translates captions, prefetches TTS audio, and dispatches each segment to
 * either the Edge or System TTS engine.
 *
 * <p>Collaborators:
 * <ul>
 *   <li>{@link TranscriptFetcher} / {@link TranscriptTranslator} - caption pipeline</li>
 *   <li>{@link TtsPrefetcher} - background synthesis into {@link TtsCache}</li>
 *   <li>{@link TtsEngine} - Edge TTS WebSocket + MediaPlayer playback</li>
 *   <li>{@link GoogleVotOriginalVolumePatch} - ducks the original audio while TTS speaks</li>
 * </ul>
 *
 * <p>State is touched only on the main thread; the few cross-thread reads use volatile fields.
 */
@SuppressWarnings({"unused", "deprecation", "RedundantSuppression", "ResultOfMethodCallIgnored"})
public class GoogleVoiceOverTranslationPatch {

    public static final Setting.ImportExportCallback VOT_IMPORT_EXPORT_CALLBACK = new Setting.ImportExportCallback() {
        @Override
        public void settingsImported(@Nullable Context context) {}

        @Override
        public void settingsExported(@Nullable Context context) {
            Activity activity = context instanceof Activity ? (Activity) context : Utils.getActivity();
            showExportWarningIfNeeded(activity);
        }
    };

    private static void showExportWarningIfNeeded(@Nullable Activity activity) {
        Utils.verifyOnMainThread();
        if (activity == null) return;
        if (Settings.GOOGLE_VOT_OPENROUTER_API_KEY.get().trim().isEmpty()
                && Settings.GOOGLE_VOT_CUSTOM_API_KEY.get().trim().isEmpty()) return;
        if (Settings.GOOGLE_VOT_HIDE_EXPORT_WARNING.get()) return;
        Pair<Dialog, LinearLayout> dialogPair = CustomDialog.create(
                activity,
                null,
                str("morphe_vot_export_api_key_warning"),
                null,
                null,
                () -> {},
                null,
                str("revanced_sb_settings_revanced_export_user_id_warning_dismiss"),
                () -> Settings.GOOGLE_VOT_HIDE_EXPORT_WARNING.save(true),
                true
        );
        Utils.showDialog(activity, dialogPair.first, false, null);
    }

    public static class MyMemoryServiceAvailability implements Setting.Availability {
        @Override
        public boolean isAvailable() {
            return Settings.GOOGLE_VOT_TRANSLATION_SERVICE.get().equals(TRANSLATION_SERVICE_MY_MEMORY);
        }

        @Override
        public List<Setting<?>> getParentSettings() {
            return List.of(Settings.GOOGLE_VOT_TRANSLATION_SERVICE);
        }
    }

    public static class OpenRouterServiceAvailability implements Setting.Availability {
        @Override
        public boolean isAvailable() {
            return Settings.GOOGLE_VOT_TRANSLATION_SERVICE.get().equals(TRANSLATION_SERVICE_OPENROUTER);
        }

        @Override
        public List<Setting<?>> getParentSettings() {
            return List.of(Settings.GOOGLE_VOT_TRANSLATION_SERVICE);
        }
    }

    /** The custom provider settings are used by the voice over translation and by the captions. */
    public static class CustomServiceAvailability implements Setting.Availability {
        @Override
        public boolean isAvailable() {
            return Settings.GOOGLE_VOT_TRANSLATION_SERVICE.get().equals(TRANSLATION_SERVICE_CUSTOM)
                    || Settings.CAPTION_CUSTOM_PROVIDER.get();
        }

        @Override
        public List<Setting<?>> getParentSettings() {
            return List.of(Settings.GOOGLE_VOT_TRANSLATION_SERVICE, Settings.CAPTION_CUSTOM_PROVIDER);
        }
    }

    // Long server error messages would fill the screen as a toast.
    private static final int CUSTOM_ERROR_DETAIL_MAX_CHARS = 150;

    // Tick-over-tick time jump above this triggers seek handling.
    private static final long SEEK_JUMP_THRESHOLD_MS = 2_900;

    private static final int NATIVE_LOOKAHEAD = 3;
    private static final String NATIVE_CLIP_ID_PREFIX = "vot_clip_";

    public static final String TTS_ENGINE_SYSTEM = "system";
    private static final String VOT_TEST_ID_PREFIX = "vot_test_";

    // Includes paused samples so translation can start at the playhead.
    static volatile long videoPositionHint;
    private static String clockVideoId = "";
    private static long lastVideoTimeMs = -1;
    private static long lastClockSampleUptimeMs;
    private static boolean playbackCheckScheduled;
    private static float currentTtsBaseRate = 1.0f;
    private static final TtsPlaybackPolicy playbackPolicy = new TtsPlaybackPolicy();

    private static List<TranscriptSegment> segments = new ArrayList<>();
    private record Slot(int index, long startMs, long endMs) {}
    private static Slot activeSlot;
    /** Protect the active decoder's window from the Edge timeline adjustment. */
    static int getActiveIndex() {
        return activeSlot == null ? -1 : activeSlot.index;
    }

    private static String currentVideoId = "";
    private static boolean isLoading;
    private static long transcriptGeneration;
    private static final List<NativeClip> nativeClips = new ArrayList<>(NATIVE_LOOKAHEAD);
    private static NativeClip nativeSynthesis;
    private static NativeClipFiles nativeClipFiles;

    private static final class NativeClip {
        final String utteranceId = NATIVE_CLIP_ID_PREFIX + System.nanoTime();
        final int index;
        final String text;
        final String lang;
        File file;

        NativeClip(int index, String text, String lang) {
            this.index = index;
            this.text = text;
            this.lang = lang;
        }

        boolean matches(int index, String text, String lang) {
            return this.index == index && this.text.equals(text) && this.lang.equals(lang);
        }

        void deleteFile() {
            if (file == null) return;
            file.delete();
            file = null;
        }
    }

    static void suspendTranslation() {
        sessionEnabled = false;
        Settings.GOOGLE_VOT_SESSION_ENABLED.save(false);
        TranscriptTranslator.requestAbort();
        transcriptGeneration++;
        stopTts();
        TtsPrefetcher.clear();
        TranslationPlaybackController.failed(TranslationPlaybackState.GOOGLE, currentVideoId);
        notifyStateChanged();
    }

    static void startAutomaticTranslation() {
        if (!Settings.GOOGLE_VOT_ENABLED.get()) return;
        sessionEnabled = true;
        Settings.GOOGLE_VOT_SESSION_ENABLED.save(true);
        TranslationPlaybackController.select(TranslationPlaybackState.GOOGLE, currentVideoId);
        primeTts();
        if (segments.isEmpty() && !isLoading) loadTranscript(currentVideoId, false);
        refreshPlayback();
        notifyStateChanged();
    }

    private static void clearNativeClips() {
        cancelNativeSynthesis();
        for (NativeClip clip : nativeClips) clip.deleteFile();
        nativeClips.clear();
    }

    private static void cancelNativeSynthesis() {
        if (nativeSynthesis == null) return;
        tts.stop();
        nativeSynthesis.deleteFile();
        nativeSynthesis = null;
    }

    private static NativeClip nativeClip(int index, String text, String lang) {
        for (NativeClip clip : nativeClips) {
            if (clip.matches(index, text, lang)) return clip;
        }
        return null;
    }

    private static void prefetchNative(int firstIndex, String lang) {
        int count = activeSlot == null ? NATIVE_LOOKAHEAD : NATIVE_LOOKAHEAD - 1;
        int limit = Math.min(segments.size(), firstIndex + count);
        if (nativeSynthesis != null && !inNativeWindow(nativeSynthesis, firstIndex, limit, lang)) {
            cancelNativeSynthesis();
        }
        for (int i = nativeClips.size() - 1; i >= 0; i--) {
            NativeClip clip = nativeClips.get(i);
            if (!inNativeWindow(clip, firstIndex, limit, lang)) {
                clip.deleteFile();
                nativeClips.remove(i);
            }
        }
        if (!ttsReady || nativeSynthesis != null || firstIndex >= limit) return;

        for (int i = firstIndex; i < limit; i++) {
            TranscriptSegment segment = segments.get(i);
            if (!playbackPolicy.canDispatch(i) || !translationReady(i, segment, lang)
                    || nativeClip(i, segment.text, lang) != null) continue;

            NativeClip clip = new NativeClip(i, segment.text, lang);
            nativeSynthesis = clip;
            try {
                if (nativeClipFiles == null) {
                    nativeClipFiles = new NativeClipFiles(Utils.getContext().getCacheDir());
                }
                clip.file = nativeClipFiles.create();
                updateTtsLanguage();
                tts.setSpeechRate(1.0f);
                if (tts.synthesizeToFile(segment.text, new Bundle(), clip.file, clip.utteranceId)
                        == TextToSpeech.SUCCESS) return;
            } catch (Exception ex) {
                logError(() -> "System TTS could not create segment " + clip.index, ex);
            }
            finishNativeClip(clip.utteranceId, false);
            return;
        }
    }

    private static boolean inNativeWindow(NativeClip clip, int firstIndex, int limit, String lang) {
        return clip.index >= firstIndex && clip.index < limit
                && clip.matches(clip.index, segments.get(clip.index).text, lang);
    }

    private static void finishNativeClip(String utteranceId, boolean success) {
        Utils.runOnMainThread(() -> {
            NativeClip clip = nativeSynthesis;
            if (clip == null || !clip.utteranceId.equals(utteranceId)) return;
            nativeSynthesis = null;
            if (!success || clip.file.length() == 0) {
                logError(() -> "Skipping failed System TTS segment " + clip.index, null);
                clip.deleteFile();
            }
            nativeClips.add(clip);
            refreshPlayback();
        });
    }

    private static volatile boolean sessionEnabled = Settings.GOOGLE_VOT_SESSION_ENABLED.get();
    // Cached result of isTranslationActive() for safe off-main-thread reads.
    // Updated on the main thread whenever any of its constituent state changes.
    private static volatile boolean translationActiveCache;
    private static volatile boolean httpErrorDialogShownThisVideo;

    private static Runnable onStateChangeCallback;

    private static TextToSpeech tts;
    private static boolean ttsReady;
    private static boolean ttsInitFailed;
    private static String primedVideoId = "";
    private static String primedVoice = "";

    private static boolean isTestSpeaking;
    private static long currentTestId;
    private static String lastTestVoiceId = "";

    private static final TtsEngine ttsEngine = TtsEngine.INSTANCE;

    static {
        PlayerType.getOnChange().addObserver(playerType -> {
            if (!isWatchPlayer(playerType)) {
                Logger.printDebug(() -> "Stopping TTS for player type: " + playerType);
                stopAudio();
                if (playerType == PlayerType.NONE) {
                    playbackPolicy.reset();
                    GeminiManager.getInstance().hideAllSubtitles();
                    currentVideoId = "";
                    segments = new ArrayList<>();
                    updateTranslationActiveCache();
                    TtsPrefetcher.clear();
                }
            }
            return kotlin.Unit.INSTANCE;
        });

        VideoState.getOnChange().addObserver(state -> {
            if (state == VideoState.PLAYING) {
                TranslationPlaybackController.enforcePause();
                refreshPlayback();
            } else if (state == VideoState.ENDED) {
                stopTts();
                TtsPrefetcher.clear();
            } else {
                onPlaybackPaused();
            }
            return kotlin.Unit.INSTANCE;
        });
    }

    static void onPlaybackPaused() {
        Utils.verifyOnMainThread();
        // Silent preparation is allowed to finish; keep the active decoder and its position.
        ttsEngine.pauseVideo();
        if (!isTestSpeaking) GoogleVotOriginalVolumePatch.clearAudioMultiplier();
    }

    /**
     * Injection point.
     */
    public static void newVideoLoaded(String videoId) {
        TranslationPlaybackController.metadataLoaded(videoId);
        if (videoId.equals(currentVideoId)) return;
        videoPositionHint = videoId.equals(clockVideoId) ? Math.max(0, lastVideoTimeMs) : 0;
        transcriptGeneration++;
        sessionEnabled = Settings.GOOGLE_VOT_AUTO_TRANSLATE.get() && TranslationPlaybackController.usesGoogle();
        Settings.GOOGLE_VOT_SESSION_ENABLED.save(sessionEnabled);

        Logger.printDebug(() -> "preloadTranslations newVideoLoaded");
        TranscriptTranslator.requestAbort();
        stopTts();
        currentVideoId = videoId;
        segments = new ArrayList<>();
        updateTranslationActiveCache();
        httpErrorDialogShownThisVideo = false;

        if (!Settings.GOOGLE_VOT_ENABLED.get() || !sessionEnabled) return;
        if (PlayerType.getCurrent() == PlayerType.INLINE_MINIMAL) return;
        TranslationPlaybackController.select(TranslationPlaybackState.GOOGLE, videoId);
        primeTts();
        TtsPrefetcher.updateVideo(videoId, segments);
        loadTranscript(videoId, false);
    }

    private static void primeTts() {
        String lang = resolveTargetLang();
        String voice = resolveVoice(lang);
        if (currentVideoId.equals(primedVideoId) && voice.equals(primedVoice)) return;
        primedVideoId = currentVideoId;
        primedVoice = voice;

        if (TTS_ENGINE_SYSTEM.equals(voice)) ensureTts();
        if (!Settings.GOOGLE_VOT_USE_NATIVE_TTS.get()) {
            String videoId = currentVideoId;
            EdgeTtsVoiceRepository.load(Utils.getContext(), () -> {
                if (videoId.equals(currentVideoId) && sessionEnabled
                        && !TTS_ENGINE_SYSTEM.equals(resolveVoice(resolveTargetLang()))) {
                    primeTts();
                    TtsPrefetcher.triggerRescan();
                    refreshPlayback();
                }
            });
        }
        if (!TTS_ENGINE_SYSTEM.equals(voice)) {
            Utils.runOnBackgroundThread(() -> {
                try {
                    ttsEngine.warmConnection();
                } catch (Exception ex) {
                    Logger.printDebug(() -> "Edge warm-up failed: " + ex);
                }
            });
        }
    }

    /** Injection point: a real video-clock sample, unlike a decoder or translation callback. */
    public static void videoTimeChanged(long timeMs) {
        String videoId = VideoInformation.getVideoId();
        long previous = videoId.equals(clockVideoId) ? lastVideoTimeMs : -1;
        long now = SystemClock.uptimeMillis();
        long sampleInterval = now - lastClockSampleUptimeMs;
        clockVideoId = videoId;
        lastVideoTimeMs = timeMs;
        lastClockSampleUptimeMs = now;
        if (!videoId.equals(currentVideoId)) return;
        videoPositionHint = timeMs;
        if (!Settings.GOOGLE_VOT_ENABLED.get() || !sessionEnabled) return;

        // Fallback for discontinuities which do not go through the local director (e.g. casting).
        float videoSpeed = VideoInformation.getPlaybackSpeed();
        long threshold = (long) (SEEK_JUMP_THRESHOLD_MS * Math.max(1.0f, videoSpeed));
        boolean nativeSeek = playbackPolicy.confirmNativeSeek(previous, timeMs, sampleInterval, now, videoSpeed);
        if (nativeSeek || (!playbackPolicy.awaitingSeek() && previous >= 0 && Math.abs(timeMs - previous) > threshold)) {
            invalidateForSeek();
        }
        if (playbackPolicy.onClockSample()) TranscriptTranslator.onSeek(timeMs);
        refreshPlayback(timeMs);
    }

    /** Called by transcript updates, synthesis, and decoder callbacks, including during startup hold. */
    static void refreshPlayback() {
        refreshPlayback(clockVideoId.equals(currentVideoId) ? Math.max(0, lastVideoTimeMs) : 0);
    }

    private static void refreshPlayback(long timeMs) {
        Utils.verifyOnMainThread();
        if (!Settings.GOOGLE_VOT_ENABLED.get() || !sessionEnabled || currentVideoId.isEmpty()
                || VideoState.getCurrent() == VideoState.ENDED || isTestSpeaking || playbackPolicy.awaitingSeek()) {
            return;
        }

        PlayerType playerType = PlayerType.getCurrent();
        if (playerType == PlayerType.INLINE_MINIMAL) return;

        boolean waiting = TranslationPlaybackController.isWaiting(TranslationPlaybackState.GOOGLE, currentVideoId);
        boolean hasClock = clockVideoId.equals(currentVideoId) && lastVideoTimeMs >= 0;
        boolean playing = hasClock && !waiting && isWatchPlayer(playerType) && VideoInformation.isPlayerPlaying();
        TtsPrefetcher.updateTime(timeMs);

        if (activeSlot != null && playbackPolicy.action(playing, timeMs, activeSlot.startMs, activeSlot.endMs)
                == TtsPlaybackPolicy.Action.DISCARD) {
            Logger.printDebug(() -> "VOT slot expired: " + activeSlot.index + " videoTime: " + timeMs);
            discardActiveSlot();
        }
        if (activeSlot == null) prepareNextSlot(timeMs, waiting);

        if (activeSlot != null) {
            String lang = resolveTargetLang();
            if (TTS_ENGINE_SYSTEM.equals(resolveVoice(lang))) prefetchNative(activeSlot.index + 1, lang);
            if (waiting && ttsEngine.isVideoReady()) {
                TranslationPlaybackController.ready(TranslationPlaybackState.GOOGLE, currentVideoId);
                return;
            }
            updateActiveSlot(timeMs, playing);
        }
        if (!isTestSpeaking && !ttsEngine.isVideoAdvancing()) GoogleVotOriginalVolumePatch.clearAudioMultiplier();
    }

    private static void prepareNextSlot(long timeMs, boolean waiting) {
        String lang = resolveTargetLang();
        String voice = resolveVoice(lang);
        boolean nativeVoice = TTS_ENGINE_SYSTEM.equals(voice);
        if (!nativeVoice) clearNativeClips();
        if (nativeVoice && ttsInitFailed) {
            if (waiting) TranslationPlaybackController.failed(TranslationPlaybackState.GOOGLE, currentVideoId);
            return;
        }

        for (int i = 0; i < segments.size(); i++) {
            TranscriptSegment segment = segments.get(i);
            if (timeMs >= segment.playbackEndMs || !playbackPolicy.canDispatch(i)) continue;
            if (TranscriptTranslator.isAwaitingTranslationAt(i, segment.startMs, segment.text)) {
                if (nativeVoice) prefetchNative(i, lang);
                return;
            }
            if (TranscriptFetcher.isSpokenLanguageDifferent(lang, segment.lang)) continue;

            if (nativeVoice) {
                ensureTts();
                prefetchNative(i, lang);
                NativeClip clip = nativeClip(i, segment.text, lang);
                if (clip == null) return;
                nativeClips.remove(clip);
                if (clip.file == null) {
                    playbackPolicy.dispatched(i);
                    continue;
                }

                try {
                    prepareSlot(i, segment, null, clip.file);
                } finally {
                    clip.deleteFile();
                }
            } else {
                byte[] audio = TtsCache.get(currentVideoId, i, voice, lang, segment.text);
                if (audio != null) prepareSlot(i, segment, audio, null);
            }
            return;
        }
        if (nativeVoice) prefetchNative(segments.size(), lang);
        if (waiting && !isLoading) TranslationPlaybackController.failed(TranslationPlaybackState.GOOGLE, currentVideoId);
    }

    private static boolean translationReady(int index, TranscriptSegment segment, String lang) {
        return !TranscriptFetcher.isSpokenLanguageDifferent(lang, segment.lang)
                && !TranscriptTranslator.isAwaitingTranslationAt(index, segment.startMs, segment.text);
    }

    private static void prepareSlot(int index, TranscriptSegment segment, @Nullable byte[] audio, @Nullable File file) {
        Slot slot = new Slot(index, segment.playbackStartMs, segment.playbackEndMs);
        activeSlot = slot;
        playbackPolicy.dispatched(index);
        ttsEngine.prepareVideo(audio, file, Settings.GOOGLE_VOT_TRANSLATION_VOLUME.get() / 100.0f,
                GoogleVoiceOverTranslationPatch::refreshPlayback, () -> {
                    if (activeSlot != slot) return;
                    discardActiveSlot();
                    refreshPlayback();
                });
    }

    private static void updateActiveSlot(long timeMs, boolean playing) {
        Slot slot = activeSlot;
        if (playbackPolicy.action(playing, timeMs, slot.startMs, slot.endMs) != TtsPlaybackPolicy.Action.PLAY) {
            ttsEngine.pauseVideo();
            return;
        }
        if (!ttsEngine.isVideoReady()) return;

        float videoSpeed = VideoInformation.getPlaybackSpeed();
        if (ttsEngine.isVideoAdvancing()) {
            ttsEngine.setVideoRate(currentTtsBaseRate * videoSpeed);
        } else {
            int position = ttsEngine.position();
            boolean resuming = ttsEngine.hasStarted();
            TtsPlaybackPolicy.Start plan = TtsPlaybackPolicy.start(timeMs, slot.startMs, slot.endMs,
                    ttsEngine.duration(), position, resuming, ttsEngine.mayAlign(),
                    Settings.GOOGLE_VOT_MAX_SPEECH_RATE.get());
            if (plan == null) {
                discardActiveSlot();
                return;
            }
            if (plan.offsetMs() > position) {
                ttsEngine.align(plan.offsetMs(), position);
                return;
            }

            currentTtsBaseRate = plan.rate();
            GoogleVotOriginalVolumePatch.setAudioMultiplier(Settings.GOOGLE_VOT_ORIGINAL_AUDIO_VOLUME.get() / 100.0f);
            if (ttsEngine.startVideo(currentTtsBaseRate * videoSpeed)) {
                Logger.printDebug(() -> (resuming ? "VOT resume" : "VOT start")
                        + " segment: " + slot.index + " slot: " + slot.startMs + "-" + slot.endMs
                        + " videoTime: " + timeMs + " clipPosition: " + position + " rate: " + plan.rate());
            }
        }
        schedulePlaybackCheck();
    }

    /** Clock delivery can stop during buffering; poll only while a clip can produce sound. */
    private static void schedulePlaybackCheck() {
        if (playbackCheckScheduled || !ttsEngine.isVideoAdvancing()) return;
        playbackCheckScheduled = true;
        Utils.runOnMainThreadDelayed(() -> {
            playbackCheckScheduled = false;
            if (ttsEngine.isVideoAdvancing() && !VideoInformation.isPlayerPlaying()) {
                onPlaybackPaused();
            }
            schedulePlaybackCheck();
        }, 50);
    }

    private static void discardActiveSlot() {
        activeSlot = null;
        ttsEngine.stop();
    }

    /**
     * Updates the volatile cache used by {@link #isTranslationActive()}.
     * Must be called on the main thread whenever enabled/session/segments state changes.
     */
    private static void updateTranslationActiveCache() {
        translationActiveCache = Settings.GOOGLE_VOT_ENABLED.get() && sessionEnabled && !segments.isEmpty();
    }

    /**
     * @return true when VoT is enabled, the session is on, and a transcript is loaded.
     * Safe to call from any thread. Reads the volatile {@code translationActiveCache} updated
     * on the main thread so a stale-by-one-tick read is the worst case (never a crash).
     */
    public static boolean isTranslationActive() {
        return translationActiveCache;
    }

    /** @return Per-session enabled flag (toggleable via the player button) - not the global setting. */
    public static boolean isSessionEnabled() {
        return sessionEnabled;
    }

    /** Flips the session enabled flag and either stops TTS or kicks off transcript loading. */
    @SuppressWarnings("NonAtomicOperationOnVolatileField")
    public static void toggleTranslation() {
        Utils.verifyOnMainThread();
        if (Settings.GOOGLE_VOT_ENABLED.get()) {
            sessionEnabled = !sessionEnabled;
            Settings.GOOGLE_VOT_SESSION_ENABLED.save(sessionEnabled);
            if (!sessionEnabled) {
                stopTts();
                TtsPrefetcher.clear();
                TranslationPlaybackController.cancelAndResume(TranslationPlaybackState.GOOGLE, currentVideoId);
            } else {
                TranslationPlaybackController.select(TranslationPlaybackState.GOOGLE, currentVideoId);
                primeTts();
                if (!currentVideoId.isEmpty() && segments.isEmpty() && !isLoading) {
                    loadTranscript(currentVideoId, true);
                }
                TtsPrefetcher.updateVideo(currentVideoId, segments);
                refreshPlayback();
            }
            notifyStateChanged();
        }
    }

    /** Re-prepare the selected engine at the current position without reopening the video. */
    public static void onVoiceChanged() {
        Utils.verifyOnMainThread();
        stopTts();
        resetPlaybackState();
        if (!sessionEnabled || currentVideoId.isEmpty()) return;
        TranslationPlaybackController.select(TranslationPlaybackState.GOOGLE, currentVideoId);
        primeTts();
        TtsPrefetcher.updateVideo(currentVideoId, segments);
        refreshPlayback();
        notifyStateChanged();
    }

    /** Stops any in-progress TTS without changing session state. */
    public static void interruptSpeech() {
        Utils.verifyOnMainThread();
        stopAudio();
    }

    /**
     * Resets every segment's playback window to its original caption timing and asks the
     * prefetcher to re-evaluate. Used by the bottom-sheet "reset" action.
     */
    public static void resetPlaybackState() {
        Utils.verifyOnMainThread();
        for (TranscriptSegment seg : segments) {
            seg.playbackStartMs = seg.startMs;
            seg.playbackEndMs = seg.endMs;
            seg.durationMs = -1;
        }
        TtsPrefetcher.triggerRescan();
    }

    /** Applies the current voice volume setting to the active playback. */
    public static void updatePlaybackVolume() {
        Utils.verifyOnMainThread();
        ttsEngine.setVolume(Settings.GOOGLE_VOT_TRANSLATION_VOLUME.get() / 100.0f);
    }

    /** Re-applies the ducking multiplier so a Settings change takes effect immediately. */
    public static void updateOriginalAudioMultiplier() {
        Utils.verifyOnMainThread();
        if (ttsEngine.isVideoAdvancing() || isTestSpeaking) {
            GoogleVotOriginalVolumePatch.setAudioMultiplier(Settings.GOOGLE_VOT_ORIGINAL_AUDIO_VOLUME.get() / 100.0f);
        }
    }

    /** Discards the current transcript and TTS state and re-fetches for the current video. */
    public static void reloadTranscript() {
        Utils.verifyOnMainThread();
        if (currentVideoId.isEmpty()) return;
        transcriptGeneration++;
        stopTts();
        TtsPrefetcher.clear();
        if (sessionEnabled) TranslationPlaybackController.select(TranslationPlaybackState.GOOGLE, currentVideoId);
        segments = new ArrayList<>();
        updateTranslationActiveCache();
        // Without this, in-flight onUpdate callbacks for the old language would restore
        // stale segments after we cleared them.
        TranscriptTranslator.requestAbort();
        if (sessionEnabled && !isLoading) {
            loadTranscript(currentVideoId, false);
        }
        notifyStateChanged();
    }

    /** Registers a callback fired whenever toggle/load state changes (used by the player button UI). */
    public static void setOnTranslationStateChangeCallback(Runnable callback) {
        Utils.verifyOnMainThread();
        onStateChangeCallback = callback;
    }

    private static void notifyStateChanged() {
        Logger.printDebug(() -> "notifyStateChanged");
        Utils.verifyOnMainThread();
        updateTranslationActiveCache();
        if (onStateChangeCallback != null) onStateChangeCallback.run();
    }

    /**
     * @param announceOutcome true when the user asked for the translation just now. Then a video that
     *                        gives the translation provider nothing to do is explained with a toast,
     *                        instead of looking like the provider was never called.
     */
    private static void loadTranscript(String videoId, boolean announceOutcome) {
        Logger.printDebug(() -> "loadTranscript: " + videoId);
        Utils.verifyOnMainThread();
        if (isLoading) return;
        isLoading = true;
        final long loadGeneration = transcriptGeneration;
        final String loadLang = resolveTargetLang();
        final String loadService = Settings.GOOGLE_VOT_TRANSLATION_SERVICE.get();

        Utils.runOnBackgroundThread(() -> {
            try {
                // Later batches replace text on the same slot indices. Swapping the list
                // therefore does not reset the current playback pass.
                TranscriptFetcher.Transcript transcript = TranscriptFetcher.fetch(
                        videoId,
                        updated -> {
                            Utils.verifyOnMainThread();
                            if (loadGeneration == transcriptGeneration && videoId.equals(currentVideoId)
                                    && loadLang.equals(resolveTargetLang())) {
                                segments = updated;
                                updateTranslationActiveCache();
                                TtsPrefetcher.updateVideo(videoId, segments);
                                refreshPlayback();
                            }
                        },
                        () -> {
                            Utils.verifyOnMainThread();
                            return loadGeneration != transcriptGeneration || !videoId.equals(currentVideoId)
                                    || VideoState.getCurrent() == VideoState.ENDED;
                        });
                List<TranscriptSegment> fetched = transcript.segments;

                Utils.runOnMainThread(() -> {
                    if (loadGeneration == transcriptGeneration && videoId.equals(currentVideoId)
                            && loadLang.equals(resolveTargetLang())) {
                        // With sequential batch execution, cancelCheck.get() ensures every
                        // onUpdate fires before translate() returns, so segments is already
                        // fully translated by the time we arrive here. Only fall back to the
                        // batch-0 snapshot (fetched) if onUpdate never ran (single batch or
                        // no translation needed).
                        if (segments.isEmpty()) segments = fetched;
                        if (announceOutcome) announceTranscriptOutcome(transcript, loadLang);
                        TtsPrefetcher.updateVideo(videoId, segments);
                        Logger.printDebug(() -> "Loaded: " + fetched.size() + " segments for :" + videoId);
                        refreshPlayback();
                        notifyStateChanged();
                    }
                });
            } catch (Exception ex) {
                logError(() -> "Transcript fetch failed", ex);
                Utils.runOnMainThread(() -> {
                    if (loadGeneration == transcriptGeneration) {
                        TranslationPlaybackController.failed(TranslationPlaybackState.GOOGLE, videoId);
                    }
                });
            } finally {
                Utils.runOnMainThread(() -> {
                    isLoading = false;
                    // Restart before checking readiness, so a retired fetch cannot release the new video's pause.
                    if (!currentVideoId.isEmpty() && sessionEnabled && Settings.GOOGLE_VOT_ENABLED.get()
                            && (loadGeneration != transcriptGeneration || !currentVideoId.equals(videoId)
                            || !loadLang.equals(resolveTargetLang())
                            || !loadService.equals(Settings.GOOGLE_VOT_TRANSLATION_SERVICE.get()))) {
                        loadTranscript(currentVideoId, false);
                    }
                    refreshPlayback();
                });
            }
        });
    }
    /** Explains why no translation request is made for a video the user asked to translate. */
    private static void announceTranscriptOutcome(TranscriptFetcher.Transcript transcript, String targetLang) {
        if (transcript.isEmpty()) {
            Utils.showToastLong(str("morphe_vot_no_captions"));
        } else if (!transcript.needsTranslation(targetLang)) {
            Utils.showToastLong(str("morphe_vot_same_language"));
        }
    }

    /** Lazily creates the System TTS instance and wires its completion listener. Idempotent. */
    public static void ensureTts() {
        Utils.verifyOnMainThread();
        if (tts != null) return;
        Logger.printDebug(() -> "ensureTts creating tts");

        tts = new TextToSpeech(Utils.getContext(), status -> Utils.runOnMainThread(() -> {
            if (status != TextToSpeech.SUCCESS) {
                Logger.printDebug(() -> "TTS initialization failed: " + status);
                ttsInitFailed = true;
                refreshPlayback();
                return;
            }
            updateTtsLanguage();

            // USAGE_ASSISTANCE_NAVIGATION_GUIDANCE plays TTS on a dedicated audio usage
            // so its volume is controlled independently of YouTube's media stream.
            tts.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build());

            tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                @Override
                public void onStart(String utteranceId) {
                }

                @Override
                public void onDone(String utteranceId) {
                    if (utteranceId.startsWith(NATIVE_CLIP_ID_PREFIX)) {
                        finishNativeClip(utteranceId, true);
                    } else {
                        finishNativePreview(utteranceId);
                    }
                }

                @Override
                public void onError(String utteranceId) {
                    if (utteranceId.startsWith(NATIVE_CLIP_ID_PREFIX)) {
                        finishNativeClip(utteranceId, false);
                    } else {
                        finishNativePreview(utteranceId);
                    }
                }

                @Override
                public void onStop(String utteranceId, boolean interrupted) {
                    onError(utteranceId);
                }
            });

            ttsReady = true;
            refreshPlayback();
        }));
    }

    private static void updateTtsLanguage() {
        Utils.verifyOnMainThread();
        if (tts == null) return;
        Locale locale = Locale.forLanguageTag(resolveTargetLang());
        final int result = tts.setLanguage(locale);
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            tts.setLanguage(Locale.ENGLISH);
        }
    }

    private static void finishNativePreview(String utteranceId) {
        Utils.runOnMainThread(() -> {
            if (!utteranceId.equals(VOT_TEST_ID_PREFIX + currentTestId) || !isTestSpeaking) return;
            updateIsTestSpeaking(currentTestId);
        });
    }

    /** Shared extension seek notification (also covers MDX seeks). */
    public static void onVideoSeeked() {
        if (Settings.GOOGLE_VOT_ENABLED.get() && sessionEnabled && !playbackPolicy.awaitingSeek()) {
            invalidateForSeek();
        }
    }

    /** Native requests must move the content clock before they count as a playback discontinuity. */
    static void onNativeVideoSeekRequested(long targetMs) {
        if (!sessionEnabled || !isWatchPlayer(PlayerType.getCurrent())
                || !currentVideoId.equals(VideoInformation.getVideoId())
                || VideoInformation.lastVideoIdIsShort() || RootView.isShortsActive()) {
            return;
        }
        playbackPolicy.requestNativeSeek(targetMs, SystemClock.uptimeMillis(), VideoInformation.isPlayerPlaying());
    }

    private static boolean isWatchPlayer(PlayerType playerType) {
        return playerType.isMaximizedOrFullscreen() || playerType == PlayerType.WATCH_WHILE_MINIMIZED
                || playerType == PlayerType.WATCH_WHILE_PICTURE_IN_PICTURE
                || playerType == PlayerType.WATCH_WHILE_SLIDING_MINIMIZED_MAXIMIZED;
    }

    private static void invalidateForSeek() {
        Logger.printDebug(() -> "VOT seek invalidates active clip");
        playbackPolicy.seek();
        stopAudio();
    }

    /** @return Short sample sentence in the current target language; used by voice preview. */
    public static String getTestString() {
        Locale locale = Locale.forLanguageTag(resolveTargetLang());
        return ResourceUtils.getStringByLocale("morphe_vot_tts_sample", locale);
    }

    /**
     * Synthesizes and plays a short test phrase with the given voice.
     * If the engine is already speaking the same voice, stops it.
     */
    static void testSpeak(String voiceId) {
        Logger.printDebug(() -> "testSpeak: " + voiceId);
        Utils.verifyOnMainThread();

        final boolean wasSameVoice = isTestSpeaking && voiceId.equals(lastTestVoiceId);
        stopAudio();
        if (wasSameVoice) return;

        final long testId = ++currentTestId;
        isTestSpeaking = true;
        lastTestVoiceId = voiceId;

        final float volume = Settings.GOOGLE_VOT_TRANSLATION_VOLUME.get() / 100.0f;

        if (TTS_ENGINE_SYSTEM.equals(voiceId)) {
            ensureTts();
            if (!ttsReady) {
                isTestSpeaking = false;
                return;
            }
            updateTtsLanguage();
            GoogleVotOriginalVolumePatch.setAudioMultiplier(Settings.GOOGLE_VOT_ORIGINAL_AUDIO_VOLUME.get() / 100.0f);
            Bundle params = new Bundle();
            params.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volume);
            tts.setSpeechRate(1.0f);
            if (tts.speak(getTestString(), TextToSpeech.QUEUE_FLUSH, params, VOT_TEST_ID_PREFIX + testId)
                    != TextToSpeech.SUCCESS) {
                updateIsTestSpeaking(testId);
            }
            return;
        }

        final String lang = resolveTargetLang();
        final String sample = getTestString();
        GoogleVotOriginalVolumePatch.setAudioMultiplier(Settings.GOOGLE_VOT_ORIGINAL_AUDIO_VOLUME.get() / 100.0f);
        ttsEngine.speak(sample, voiceId, lang, volume, () -> updateIsTestSpeaking(testId));
    }

    private static void updateIsTestSpeaking(long testId) {
        Utils.verifyOnMainThread();
        if (testId != currentTestId) return;
        isTestSpeaking = false;
        GoogleVotOriginalVolumePatch.clearAudioMultiplier();
        refreshPlayback();
    }

    private static void stopTts() {
        playbackPolicy.reset();
        stopAudio();
    }

    private static void stopAudio() {
        Utils.verifyOnMainThread();
        if (isTestSpeaking && tts != null) tts.stop();
        isTestSpeaking = false;
        discardActiveSlot();
        clearNativeClips();
        GoogleVotOriginalVolumePatch.clearAudioMultiplier();
    }

    /**
     * @return BCP-47 language code(pt-BR, pt-PT, en-US, etc).
     */
    static String resolveTargetLang() {
        return Settings.GOOGLE_VOT_CAPTION_LANGUAGE.isSetToDefault()
                ? Locale.getDefault().toLanguageTag()
                : Settings.GOOGLE_VOT_CAPTION_LANGUAGE.get();
    }

    /**
     * @param lang ISO 639 (pt) or BCP 47 (pt-BR).
     */
    private static String resolveVoice(String lang) {
        if (Settings.GOOGLE_VOT_USE_NATIVE_TTS.get()) return TTS_ENGINE_SYSTEM;
        String edgeVoice = VoiceCatalog.resolve(lang, Settings.GOOGLE_VOT_TTS_VOICE_TYPE.get());
        // Do not persist the temporary fallback: retain the user's Edge voice choice.
        return edgeVoice != null ? edgeVoice : TTS_ENGINE_SYSTEM;
    }

    static void notifyHttpError(int statusCode) {
        if (statusCode < 400 || statusCode >= 500) return;
        if (!Settings.GOOGLE_VOT_SHOW_HTTP_ERROR_DIALOG.get()) return;
        if (httpErrorDialogShownThisVideo) return;
        httpErrorDialogShownThisVideo = true;
        Utils.runOnMainThread(() -> {
            Activity activity = Utils.getActivity();
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
            showHttpErrorDialog(activity, statusCode);
        });
    }

    static void notifyOpenRouterError(int httpCode, String errorBody) {
        if (httpErrorDialogShownThisVideo) return;
        httpErrorDialogShownThisVideo = true;
        if (TranscriptTranslator.isOpenRouterCreditsError(httpCode, errorBody)) {
            Utils.runOnMainThread(() -> {
                Activity activity = Utils.getActivity();
                if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
                showOpenRouterCreditsDialog(activity);
            });
        } else {
            Utils.showToastLong(str("morphe_vot_openrouter_error", httpCode));
        }
    }

    static void notifyCustomProviderError(int httpCode, String errorBody) {
        if (httpErrorDialogShownThisVideo) return;
        httpErrorDialogShownThisVideo = true;

        String detail = OpenAiChatProtocol.truncate(
                OpenAiChatProtocol.parseErrorMessage(errorBody), CUSTOM_ERROR_DETAIL_MAX_CHARS);
        String message = str("morphe_vot_custom_error", httpCode);
        Utils.showToastLong(detail.isEmpty() ? message : message + ": " + detail);
    }

    /** A custom provider request that got no HTTP answer, or an answer that holds no translation. */
    static void notifyCustomProviderFailure(String reason) {
        notifyProviderFailure("Custom", reason);
    }

    static void notifyOpenRouterFailure(String reason) {
        notifyProviderFailure("OpenRouter", reason);
    }

    private static void notifyProviderFailure(String provider, String reason) {
        if (httpErrorDialogShownThisVideo) return;
        httpErrorDialogShownThisVideo = true;
        Utils.showToastLong(str("morphe_vot_provider_failure", provider, reason));
    }

    /**
     * The custom provider is selected but its base URL or model is missing. No request is sent in
     * that case, so say why.
     *
     * @param problemKey string key from {@link OpenAiChatClient#customConfigProblem()}
     */
    static void notifyCustomProviderNotConfigured(String problemKey) {
        if (httpErrorDialogShownThisVideo) return;
        httpErrorDialogShownThisVideo = true;
        Utils.showToastLong(str(problemKey));
    }

    private static void showOpenRouterCreditsDialog(Activity activity) {
        Utils.verifyOnMainThread();
        try {
            Pair<Dialog, LinearLayout> pair = CustomDialog.create(
                    activity,
                    str("morphe_vot_openrouter_credits_title"),
                    str("morphe_vot_openrouter_credits_message"),
                    null,
                    null,
                    () -> {},
                    null,
                    str("morphe_vot_openrouter_open_website"),
                    () -> {
                        try {
                            activity.startActivity(
                                    new Intent(Intent.ACTION_VIEW, Uri.parse("https://openrouter.ai/credits"))
                                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                        } catch (Exception ex) {
                            logError(() -> "Failed to open openrouter.ai", ex);
                        }
                    },
                    true
            );
            pair.first.show();
        } catch (Exception ex) {
            logError(() -> "showOpenRouterCreditsDialog failure", ex);
        }
    }

    static void notifyMyMemoryError(int responseStatus, @Nullable String details) {
        if (httpErrorDialogShownThisVideo) return;
        httpErrorDialogShownThisVideo = true;
        if (TranscriptTranslator.isMyMemoryQuotaError(responseStatus, details)) {
            final String nextAvailableAt = formatNextAvailableClockTime(
                    TranscriptTranslator.parseMyMemoryNextAvailableMinutes(details));
            Utils.runOnMainThread(() -> {
                Activity activity = Utils.getActivity();
                if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
                showMyMemoryQuotaDialog(activity, nextAvailableAt);
            });
        } else {
            Utils.showToastLong(str("morphe_vot_mymemory_error", responseStatus));
        }
    }

    /**
     * Converts a wait duration to the wall-clock time the quota will reset, formatted as
     * {@code HH:mm} in the device locale. Returns null when the duration is unknown so the
     * dialog can omit the "next available at" line.
     */
    @Nullable
    private static String formatNextAvailableClockTime(@Nullable Long waitMinutes) {
        if (waitMinutes == null) return null;
        Calendar c = Calendar.getInstance();
        c.add(Calendar.MINUTE, waitMinutes.intValue());
        return String.format(Locale.getDefault(), "%02d:%02d",
                c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE));
    }

    private static void showMyMemoryQuotaDialog(Activity activity, @Nullable String nextAvailableAt) {
        Utils.verifyOnMainThread();
        try {
            // Show a different body depending on whether the user already gets the 10x
            // limit via an email - otherwise we'd suggest adding what's already there.
            final boolean emailSet = !Settings.GOOGLE_VOT_MYMEMORY_EMAIL.get().trim().isEmpty();
            String message = emailSet
                    ? str("morphe_vot_mymemory_quota_message_with_email")
                    : str("morphe_vot_mymemory_quota_message_no_email");
            if (nextAvailableAt != null) {
                message = str("morphe_vot_mymemory_quota_next_available", nextAvailableAt)
                        + "\n\n" + message;
            }
            Pair<Dialog, LinearLayout> pair = CustomDialog.create(
                    activity,
                    str("morphe_vot_mymemory_quota_title"),
                    message,
                    null,
                    null,
                    () -> {},
                    null,
                    null,
                    null,
                    true
            );
            pair.first.show();
        } catch (Exception ex) {
            logError(() -> "showMyMemoryQuotaDialog failure", ex);
        }
    }

    private static void showHttpErrorDialog(Activity activity, int statusCode) {
        Utils.verifyOnMainThread();
        try {
            Pair<Dialog, LinearLayout> pair = CustomDialog.create(
                    activity,
                    str("morphe_vot_http_error_title"),
                    str("morphe_vot_http_error_message", statusCode),
                    null,
                    null,
                    () -> { },
                    null,
                    str("revanced_sb_settings_revanced_export_user_id_warning_dismiss"),
                    () -> Settings.GOOGLE_VOT_SHOW_HTTP_ERROR_DIALOG.save(false),
                    true
            );
            pair.first.show();
        } catch (Exception ex) {
            logError(() -> "showHttpErrorDialog failure", ex);
        }
    }

    public static void fetchOpenRouterModelCost(String model, Consumer<Float> onResult) {
        TranscriptTranslator.fetchOpenRouterModelCost(model, onResult);
    }

    public static String formatOpenRouterCostPerHundredHours(float cost) {
        if (cost == 0) {
            return str("morphe_vot_cost_free");
        }

        String costString;
        if (cost < 0.001f) {
            costString = "< $0.001";
        } else {
            String format;
            if (cost < 0.01f) {
                format = "$%.3f";
            } else {
                format = "$%.2f";
            }
            costString = String.format(Locale.US, format, cost);
        }

        return str("morphe_vot_cost_per_hour", costString);
    }

    static void logError(Logger.LogMessage message, @Nullable Exception ex) {
        if (DEBUG.get()) Logger.printException(message, ex);
        else Logger.printInfo(message, ex);
    }
}
