/*
 * Copyright (C) 2026 anddea
 *
 * This file is part of the revanced-patches project:
 * https://github.com/anddea/revanced-patches
 *
 * Original author(s) (based on contributions):
 * - Jav1x (https://github.com/Jav1x)
 * - anddea (https://github.com/anddea)
 *
 * Ported to morphe-patches: https://github.com/MorpheApp/morphe-patches
 * Modified by: Jav1x (https://github.com/Jav1x)
 *
 * Licensed under the GNU General Public License v3.0.
 *
 * ------------------------------------------------------------------------
 * GPLv3 Section 7 – Attribution Notice
 * ------------------------------------------------------------------------
 *
 * This file contains substantial original work by the author(s) listed above.
 *
 * In accordance with Section 7 of the GNU General Public License v3.0,
 * the following additional terms apply to this file:
 *
 * 1. Attribution (Section 7(b)): This specific copyright notice and the
 *    list of original authors above must be preserved in any copy or
 *    derivative work. You may add your own copyright notice below it,
 *    but you may not remove the original one.
 *
 * 2. Origin (Section 7(c)): Modified versions must be clearly marked as
 *    such (e.g., by adding a "Modified by" line or a new copyright notice).
 *    They must not be misrepresented as the original work.
 *
 * ------------------------------------------------------------------------
 * Version Control Acknowledgement (Non-binding Request)
 * ------------------------------------------------------------------------
 *
 * While not a legal requirement of the GPLv3, the original author(s)
 * respectfully request that ports or substantial modifications retain
 * historical authorship credit in version control systems (e.g., Git),
 * listing original author(s) appropriately and modifiers as committers
 * or co-authors.
 */

/* Modified for Dual VoT Patches: namespaced to coexist with the official Morphe engine. */

package app.morphe.extension.youtube.patches.voiceovertranslation.yandex;

import app.morphe.extension.youtube.patches.PlayerVolumePatch;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.PlaybackParams;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;


import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.youtube.settings.YandexVoTSettings;
import app.morphe.extension.youtube.patches.VideoInformation;
import app.morphe.extension.youtube.shared.VideoState;

import static app.morphe.extension.shared.StringRef.str;
import static app.morphe.extension.shared.Utils.showToastShort;

@SuppressWarnings("unused")
public class YandexVoiceOverTranslationPatch {

    private static final String TAG = "VOT";

    private static final long PAUSE_DETECTION_TIMEOUT_MS = 1500;
    private static final long PROXY_PREPARE_TIMEOUT_MS = 15000;
    private static final long ERROR_INDICATOR_DURATION_MS = 1800;
    private static final String PROXY_USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
            "(KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36";
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    private static final AtomicReference<MediaPlayer> mediaPlayer = new AtomicReference<>(null);
    private static final AtomicBoolean isTranslating = new AtomicBoolean(false);
    private static final AtomicReference<String> currentTranslatedVideoId = new AtomicReference<>("");
    private static volatile boolean isPaused = false;
    private static volatile long lastVideoTimeMs = -1;
    private static final long SEEK_DRIFT_THRESHOLD_MS = 20000;
    private static final long USER_SEEK_JUMP_MS = 3000;

    private static final Runnable pauseCheckRunnable = () -> {
        if (!isPaused) {
            pauseAudio();
        }
    };

    private static Runnable proxyPrepareTimeoutRunnable = () -> {};
    private static final Set<Runnable> translationStateChangeCallbacks =
            new CopyOnWriteArraySet<>();
    private static volatile long translationErrorUntilMs = -1;
    private static final Runnable errorIndicatorExpired =
            YandexVoiceOverTranslationPatch::notifyTranslationStateChanged;

    public static void addOnTranslationStateChangeCallback(Runnable callback) {
        if (callback != null) translationStateChangeCallbacks.add(callback);
    }

    private static void notifyTranslationStateChanged() {
        for (Runnable callback : translationStateChangeCallbacks) {
            Utils.runOnMainThread(callback);
        }
    }

    private static void showTranslationErrorToast(String message) {
        translationErrorUntilMs =
                SystemClock.elapsedRealtime() + ERROR_INDICATOR_DURATION_MS;
        notifyTranslationStateChanged();
        mainHandler.removeCallbacks(errorIndicatorExpired);
        mainHandler.postDelayed(errorIndicatorExpired, ERROR_INDICATOR_DURATION_MS);
        showToastShort(message);
    }

    public static boolean isTranslationErrorVisible() {
        return SystemClock.elapsedRealtime() < translationErrorUntilMs;
    }

    /** Runs a Runnable on the main thread only if translation generation hasn't changed. */
    private static void runOnUiIfCurrentGen(long gen, Runnable r) {
        Utils.runOnMainThread(() -> {
            if (translationGeneration == gen) {
                r.run();
            } else {
                YandexVotDiagnostics.lifecycle("stale-generation-discarded");
            }
        });
    }

    private static volatile String tempProxyFile = null;

    private static volatile String pendingVideoId = "";
    private static volatile String pendingVideoTitle = "";
    private static volatile long pendingVideoLength = 0L;
    private static volatile boolean pendingIsLive = false;

    /** True when user started translation and original audio should be ducked before translated audio starts. */
    public static volatile boolean translationStarting = false;

    /** Remaining seconds while waiting for translation. -1 when not waiting. Updated for BottomSheet countdown. */
    public static volatile int waitingTimeSeconds = -1;
    private static volatile long waitingDeadlineMs = -1;
    private static volatile int audioUploadPart = -1;
    private static volatile int audioUploadTotalParts = -1;
    private static volatile String lastAudioDownloadAttemptKey = "";
    private static volatile String lastSuccessfulAudioUploadKey = "";
    /** Request key for which the failed-audio abort was already sent to Yandex. */
    private static volatile String lastFailedAudioRequestKey = "";

    private static void setWaitingTimeSeconds(int seconds) {
        waitingTimeSeconds = seconds;
        waitingDeadlineMs = seconds < 0
                ? -1
                : SystemClock.elapsedRealtime() + seconds * 1000L;
        if (seconds >= 0) {
            audioUploadPart = -1;
            audioUploadTotalParts = -1;
        }
    }

    private static void beginWaitingEstimate(long generation, int seconds) {
        runOnUiIfCurrentGen(generation, () -> {
            setWaitingTimeSeconds(seconds);
            notifyTranslationStateChanged();
        });
    }

    /**
     * Audio was accepted by Yandex, but that response can predate the upload and therefore is
     * not a processing ETA.  Keep the shared button/sheet state indeterminate until a fresh
     * post-upload status supplies a positive server estimate.
     */
    private static void ensurePostUploadWaiting(long generation) {
        runOnUiIfCurrentGen(generation, () -> {
            if (waitingDeadlineMs < 0) {
                setWaitingTimeSeconds(-1);
                clearAudioUploadProgress();
                notifyTranslationStateChanged();
            }
        });
    }

    private static void beginWaitingFromServerEstimate(long generation, int serverRemainingSeconds) {
        int serverEstimate = YandexVotTiming.serverEstimateOrNone(serverRemainingSeconds);
        if (serverEstimate > 0) {
            beginWaitingEstimate(generation, serverEstimate);
        } else {
            ensurePostUploadWaiting(generation);
        }
    }

    private static void updateWaitingFromServerEstimate(long generation, int serverRemainingSeconds) {
        int serverEstimate = YandexVotTiming.serverEstimateOrNone(serverRemainingSeconds);
        if (serverEstimate > 0) {
            updateWaitingEstimate(generation, serverEstimate);
        } else {
            // Do not reset an already-running server countdown when a later poll omits ETA.
            ensurePostUploadWaiting(generation);
        }
    }

    private static void updateWaitingEstimate(long generation, int seconds) {
        runOnUiIfCurrentGen(generation, () -> {
            final long nowMs = SystemClock.elapsedRealtime();
            final long updatedDeadlineMs = YandexVotTiming.tightenDeadlineMs(
                    nowMs,
                    waitingDeadlineMs,
                    seconds
            );
            if (waitingDeadlineMs < 0) {
                waitingTimeSeconds = Math.max(1, seconds);
                waitingDeadlineMs = updatedDeadlineMs;
            } else if (updatedDeadlineMs < waitingDeadlineMs) {
                // Keep the original duration as the ring denominator so a more optimistic
                // server estimate can only advance the ring, never refill it.
                waitingDeadlineMs = updatedDeadlineMs;
            }
            clearAudioUploadProgress();
            notifyTranslationStateChanged();
        });
    }

    public static int getWaitingTimeSeconds() {
        if (waitingTimeSeconds < 0 || waitingDeadlineMs < 0) return -1;
        final long remainingMs = waitingDeadlineMs - SystemClock.elapsedRealtime();
        return (int) Math.max(0, (remainingMs + 999L) / 1000L);
    }

    public static float getWaitingProgressFraction() {
        if (waitingTimeSeconds <= 0 || waitingDeadlineMs < 0) return -1.0f;
        final long remainingMs = waitingDeadlineMs - SystemClock.elapsedRealtime();
        return Math.max(0.0f, Math.min(
                1.0f,
                remainingMs / (waitingTimeSeconds * 1000.0f)
        ));
    }

    public static String getTranslationRequestStatusText() {
        if (!translationStarting) return "";
        if (audioUploadPart == 0) {
            return str("dualvot_yandex_audio_preparing");
        }
        if (audioUploadPart > 0 && audioUploadTotalParts > 0) {
            return str(
                    "dualvot_yandex_audio_uploading",
                    audioUploadPart,
                    audioUploadTotalParts
            );
        }
        int seconds = getWaitingTimeSeconds();
        return seconds > 0
                ? str("dualvot_yandex_stream_waiting", formatRemainingTime(seconds))
                : str("dualvot_yandex_stream_waiting_status");
    }

    public static boolean isWaitingCountdownActive() {
        return translationStarting && getWaitingTimeSeconds() > 0;
    }

    private static void setAudioUploadProgress(long generation, int part, int totalParts) {
        runOnUiIfCurrentGen(generation, () -> {
            waitingTimeSeconds = -1;
            waitingDeadlineMs = -1;
            audioUploadPart = part;
            audioUploadTotalParts = totalParts;
            notifyTranslationStateChanged();
        });
    }

    private static void clearAudioUploadProgress() {
        audioUploadPart = -1;
        audioUploadTotalParts = -1;
    }

    private static void resetAudioUploadRequestState() {
        clearAudioUploadProgress();
        lastAudioDownloadAttemptKey = "";
        lastSuccessfulAudioUploadKey = "";
        lastFailedAudioRequestKey = "";
    }

    private static void beginTranslationRequestState() {
        resetAudioUploadRequestState();
        setWaitingTimeSeconds(-1);
        translationStarting = true;
        refreshOriginalAudioVolume();
        notifyTranslationStateChanged();
    }

    /** Incremented on every new video or stop, invalidates in-flight async translation chains. */
    private static volatile long translationGeneration = 0;

    public static void initialize(@SuppressWarnings("unused") VideoInformation.PlaybackController controller) {
        YandexPlayerEvents.<VideoState>observe(VideoState.getOnChange(),
                YandexVoiceOverTranslationPatch::onVideoStateChanged);
    }

    private static void onVideoStateChanged(VideoState state) {
        if (state == VideoState.PLAYING) {
            Utils.runOnMainThread(() -> resumeAudio(-1));
        } else {
            Utils.runOnMainThread(() -> {
                mainHandler.removeCallbacks(pauseCheckRunnable);
                pauseAudio();
            });
        }
    }

    public static void onVideoIdChanged(String videoId) {
        if (videoId == null || videoId.isEmpty()) return;
        long videoLength = VideoInformation.getVideoLength();
        boolean isLive = videoLength <= 0 || videoLength == Long.MAX_VALUE;
        // Current Morphe no longer exposes the video title here. The Yandex
        // endpoint accepts an empty title, while the id and duration remain
        // sufficient to request a translation.
        newVideoStarted(videoId, "", videoLength, isLive);
    }

    public static void newVideoStarted(
            String videoId, String videoTitle,
            long videoLength, boolean isLive
    ) {
        if (!YandexVoTSettings.DUAL_VOT_YANDEX_ENABLED.get()) return;
        String newId = videoId != null ? videoId : "";
        if (!newId.equals(pendingVideoId)) {
            YandexVotDiagnostics.lifecycle("video-changed");
            translationStarting = false;
            setWaitingTimeSeconds(-1);
            resetAudioUploadRequestState();
        }
        if (!newId.equals(currentTranslatedVideoId.get())) {
            stopAudioPlayback();
        }
        pendingVideoId = newId;
        pendingVideoTitle = videoTitle != null ? videoTitle : "";
        pendingVideoLength = videoLength;
        pendingIsLive = isLive;
        if (!newId.equals(currentTranslatedVideoId.get())) {
            translationGeneration++;
        }
    }

    public static void toggleTranslation() {
        YandexVotDiagnostics.buttonPressed();
        if (!YandexVoTSettings.DUAL_VOT_YANDEX_ENABLED.get()) {
            YandexVotDiagnostics.failure("button", "disabled");
            return;
        }

        if (isTranslationActive()) {
            YandexVotDiagnostics.lifecycle("stop-requested");
            translationStarting = false;
            setWaitingTimeSeconds(-1);
            stopAudioPlayback();
            isTranslating.set(false);
            notifyTranslationStateChanged();
            showToastShort(str("dualvot_yandex_stopped"));
            refreshOriginalAudioVolume();
            return;
        }

        if (pendingIsLive) {
            YandexVotDiagnostics.failure("attempt", "live-video-unavailable");
            showTranslationErrorToast(str("dualvot_yandex_unavailable_live"));
            return;
        }
        if (pendingVideoLength > 4 * 60 * 60 * 1000L) {
            YandexVotDiagnostics.failure("attempt", "video-too-long");
            showTranslationErrorToast(str("dualvot_yandex_unavailable_too_long"));
            return;
        }
        String sourceLang = normalizeLanguageCode(YandexVoTSettings.DUAL_VOT_YANDEX_SOURCE_LANGUAGE.get());
        String targetLang = normalizeLanguageCode(YandexVoTSettings.DUAL_VOT_YANDEX_TARGET_LANGUAGE.get());
        if (!sourceLang.isEmpty() && !"auto".equalsIgnoreCase(sourceLang) && sourceLang.equals(targetLang)) {
            YandexVotDiagnostics.failure("attempt", "same-language");
            showTranslationErrorToast(str("dualvot_yandex_unavailable_same_language"));
            return;
        }
        if (pendingVideoId == null || pendingVideoId.isEmpty()) {
            YandexVotDiagnostics.failure("attempt", "no-current-video");
            return;
        }

        final String videoId = pendingVideoId;
        final String videoTitle = pendingVideoTitle;
        final double durationSeconds = pendingVideoLength / 1000.0;
        beginTranslationRequestState();
        Utils.runOnBackgroundThread(() -> requestTranslation(
                videoId, videoTitle,
                sourceLang, targetLang,
                durationSeconds
        ));
    }

    /**
     * Cancels playback and invalidates every in-flight network callback.
     * The coordinator uses this before another voice-over engine starts.
     */
    public static void cancelTranslation() {
        YandexVotDiagnostics.lifecycle("cancelled");
        translationGeneration++;
        translationStarting = false;
        setWaitingTimeSeconds(-1);
        resetAudioUploadRequestState();
        stopAudioPlayback();
        isTranslating.set(false);
        PlayerVolumePatch.clearDuckMultiplier();
        notifyTranslationStateChanged();
    }

    public static boolean isTranslationActive() {
        MediaPlayer mp = mediaPlayer.get();
        if (mp == null) return translationStarting;
        // A paused translated track is still the selected, ready session.
        // Treating pause as inactive makes the coordinator clear the Yandex
        // engine and leaves the player button gray after preparation finishes.
        return currentTranslatedVideoId.get() != null && !currentTranslatedVideoId.get().isEmpty();
    }

    /**
     * Whether a cached (ready-to-play) translation exists for the current video and voice style.
     * Uses pendingVideoId so it works immediately when the BottomSheet opens, before user presses translate.
     * @param useLiveVoices true = live, false = standard
     */
    public static boolean isCachedForCurrentVideo(boolean useLiveVoices) {
        String videoId = pendingVideoId;
        if (videoId == null || videoId.isEmpty()) return false;
        String sourceLang = normalizeLanguageCode(YandexVoTSettings.DUAL_VOT_YANDEX_SOURCE_LANGUAGE.get());
        String targetLang = normalizeLanguageCode(YandexVoTSettings.DUAL_VOT_YANDEX_TARGET_LANGUAGE.get());
        String url = "https://youtu.be/" + videoId;
        return YandexVotApiClient.hasCachedTranslation(url, sourceLang, targetLang, useLiveVoices);
    }

    /**
     * Re-applies the current player volume so VOT original-audio multiplier takes effect immediately
     * without reloading the video.
     */
    public static void refreshOriginalAudioVolumeIfActive() {
        if (!YandexVoTSettings.DUAL_VOT_YANDEX_ENABLED.get()) return;
        if (mediaPlayer.get() == null || translationStarting) return;
        refreshOriginalAudioVolume();
    }

    /**
     * Re-applies the player volume with the given original-audio volume percent,
     * so the multiplier takes effect immediately.
     *
     * @param volumePercent original audio volume in percent (0-100)
     */
    public static void refreshOriginalAudioVolumeIfActive(int volumePercent) {
        if (!YandexVoTSettings.DUAL_VOT_YANDEX_ENABLED.get()) return;
        if (mediaPlayer.get() == null || translationStarting) return;
        refreshOriginalAudioVolume(volumePercent);
    }

    /**
     * Forces the player to re-apply volume so AudioTrack.setVolume hook runs immediately.
     */
    public static void refreshOriginalAudioVolume() {
        refreshOriginalAudioVolume(YandexVoTSettings.DUAL_VOT_YANDEX_ORIGINAL_AUDIO_VOLUME.get());
    }

    /**
     * Forces the player to re-apply volume with the given percent so AudioTrack.setVolume hook runs immediately.
     * @param volumePercent original audio volume in percent (0-100)
     */
    public static void refreshOriginalAudioVolume(int volumePercent) {
        // A request being active is not the same as translated audio being
        // playable. Keep the original video at its normal volume until the
        // translation MediaPlayer has completed prepareAsync().
        if (translationStarting || mediaPlayer.get() == null) {
            PlayerVolumePatch.clearDuckMultiplier();
            return;
        }
        float multiplier = Math.max(0f, Math.min(1f, volumePercent / 100.0f));
        PlayerVolumePatch.setDuckMultiplier(multiplier);
    }

    /**
     * Stops current translation and restarts it (e.g. when audio proxy setting changes).
     * No-op if translation is not active.
     */
    public static void restartTranslationIfActive() {
        if (!YandexVoTSettings.DUAL_VOT_YANDEX_ENABLED.get()) return;
        if (!isTranslationActive()) return;
        String videoId = currentTranslatedVideoId.get();
        if (videoId == null || videoId.isEmpty()) return;
        if (pendingIsLive) return;
        if (pendingVideoLength > 4 * 60 * 60 * 1000L) return;
        String sourceLang = normalizeLanguageCode(YandexVoTSettings.DUAL_VOT_YANDEX_SOURCE_LANGUAGE.get());
        String targetLang = normalizeLanguageCode(YandexVoTSettings.DUAL_VOT_YANDEX_TARGET_LANGUAGE.get());
        if (!sourceLang.isEmpty() && !"auto".equalsIgnoreCase(sourceLang) && sourceLang.equals(targetLang)) return;

        stopAudioPlayback();
        YandexVotApiClient.clearTranslationCache(); // force fresh request after settings change
        beginTranslationRequestState();
        double durationSeconds = pendingVideoLength / 1000.0;
        Utils.runOnBackgroundThread(() -> requestTranslation(
                videoId, pendingVideoTitle,
                sourceLang, targetLang,
                durationSeconds
        ));
    }

    public static void setVideoTime(long videoTimeMillis) {
        if (!YandexVoTSettings.DUAL_VOT_YANDEX_ENABLED.get()) return;
        if (isPaused) {
            final long time = videoTimeMillis;
            mainHandler.postDelayed(() -> resumeAudio(time), 80);
        }
        mainHandler.removeCallbacks(pauseCheckRunnable);
        mainHandler.postDelayed(pauseCheckRunnable, PAUSE_DETECTION_TIMEOUT_MS);
        MediaPlayer mp = mediaPlayer.get();
        if (mp == null || !mp.isPlaying()) return;
        final long time = videoTimeMillis;
        Utils.runOnMainThread(() -> {
            MediaPlayer p = mediaPlayer.get();
            if (p == null || !p.isPlaying()) return;
            applyPlaybackSpeedToPlayer(p);
            try {
                int audioPos = p.getCurrentPosition();
                long drift = Math.abs(audioPos - time);
                long prev = lastVideoTimeMs;
                lastVideoTimeMs = time;
                boolean userSeeked = prev >= 0 && (time < prev - 500 || time > prev + USER_SEEK_JUMP_MS);
                if (userSeeked || drift > SEEK_DRIFT_THRESHOLD_MS) {
                    p.seekTo((int) time);
                    applyPlaybackSpeedToPlayer(p);
                }
            } catch (IllegalStateException ignored) { }
        });
    }

    static String formatRemainingTime(int seconds) {
        if (seconds < 60) {
            return str("dualvot_yandex_time_sec", Math.max(1, seconds));
        }
        int minutes = YandexVotTiming.roundedDisplayMinutes(seconds);
        return str("dualvot_yandex_time_min", minutes);
    }

    /**
     * Normalizes language codes from morphe's format (uppercase, DEFAULT=auto)
     * to the format expected by the VOT API (lowercase).
     */
    private static String normalizeLanguageCode(String code) {
        if (code == null || code.isEmpty() || "DEFAULT".equalsIgnoreCase(code) || "auto".equalsIgnoreCase(code)) {
            return "auto";
        }
        return code.toLowerCase(java.util.Locale.US);
    }

    private static boolean isProxyUrl(String url) {
        if (url == null || url.isEmpty()) return false;
        try {
            String path = new URI(url).getRawPath();
            return path != null && path.contains("/audio-proxy/");
        } catch (URISyntaxException e) {
            return false;
        }
    }

    private static void requestTranslation(
            String videoId, String videoTitle,
            String sourceLang, String targetLang,
            double durationSeconds
    ) {
        requestTranslation(videoId, videoTitle, sourceLang, targetLang,
                durationSeconds, YandexVoTSettings.DUAL_VOT_YANDEX_USE_LIVE_VOICES.get());
    }

    private static void requestTranslation(
            String videoId, String videoTitle,
            String sourceLang, String targetLang,
            double durationSeconds, boolean useLiveVoices
    ) {
        if (isTranslating.getAndSet(true)) {
            YandexVotDiagnostics.failure("attempt", "deduplicated");
            return;
        }
        final long generation = translationGeneration;
        YandexVotDiagnostics.attemptStarted(useLiveVoices);
        try {
            String youtubeUrl = "https://youtu.be/" + videoId;
            YandexVotApiClient.TranslationResult result = YandexVotApiClient.requestTranslation(
                    youtubeUrl, durationSeconds, sourceLang, targetLang, videoTitle, useLiveVoices);
            YandexVotDiagnostics.apiResult("initial", result, useLiveVoices);
            if (result == null) {
                runOnUiIfCurrentGen(generation, () -> {
                    setWaitingTimeSeconds(-1);
                    translationStarting = false;
                    refreshOriginalAudioVolume();
                    showTranslationErrorToast(str("dualvot_yandex_network_error"));
                });
                return;
            }
            int status = result.status();
            if (status == YandexVotApiClient.STATUS_FINISHED || status == YandexVotApiClient.STATUS_PART_CONTENT) {
                if (result.audioUrl() != null && !result.audioUrl().isEmpty()) {
                    playAudioWithProxyFallback(videoId, result.audioUrl(), generation);
                } else {
                    runOnUiIfCurrentGen(generation, () -> {
                        setWaitingTimeSeconds(-1);
                        translationStarting = false;
                        refreshOriginalAudioVolume();
                        showTranslationErrorToast(str("dualvot_yandex_response_error"));
                    });
                }
            } else if (status == YandexVotApiClient.STATUS_FAILED || status == YandexVotProtobuf.STATUS_MISSING) {
                if (useLiveVoices && YandexVotApiClient.isLivelyVoiceUnavailableError(result.message())) {
                    // Live voices unavailable for this language pair – fallback to standard voices.
                    Logger.printDebug(() -> "VOT live voices unavailable, retrying with standard voices");
                    isTranslating.set(false);
                    Utils.runOnBackgroundThread(() -> {
                        if (translationGeneration != generation) return;
                        requestTranslation(videoId, videoTitle, sourceLang, targetLang, durationSeconds, false);
                    });
                    return;
                }
                showTranslationStatusError(status, generation);
            } else if (status == YandexVotApiClient.STATUS_SESSION_REQUIRED) {
                if (useLiveVoices) {
                    String oauthToken = YandexVoTSettings.DUAL_VOT_YANDEX_OAUTH_TOKEN.get();
                    if (oauthToken == null || oauthToken.isEmpty()) {
                        // No OAuth token configured for live voices — tell user to add one.
                        runOnUiIfCurrentGen(generation, () -> {
                            setWaitingTimeSeconds(-1);
                            translationStarting = false;
                            refreshOriginalAudioVolume();
                            showToastShort(str("dualvot_yandex_auth_required"));
                        });
                        return;
                    }
                    // Token is set but live voices session still failed — fallback to standard voices.
                    Logger.printDebug(() -> "Yandex VoT live voices session failed, retrying with standard voices");
                    isTranslating.set(false);
                    Utils.runOnBackgroundThread(() -> {
                        if (translationGeneration != generation) return;
                        requestTranslation(videoId, videoTitle, sourceLang, targetLang, durationSeconds, false);
                    });
                    return;
                }
                // Standard voices session failed — cannot proceed.
                runOnUiIfCurrentGen(generation, () -> {
                    setWaitingTimeSeconds(-1);
                    translationStarting = false;
                    refreshOriginalAudioVolume();
                    showTranslationErrorToast(str("dualvot_yandex_session_error"));
                });
            } else if (status == YandexVotApiClient.STATUS_AUDIO_REQUESTED) {
                String translationId = result.translationId();
                YandexVotAudioResult audioResult = sendAudioRequestedAudio(
                        videoId,
                        youtubeUrl,
                        translationId,
                        generation
                );
                if (translationGeneration != generation) return;
                if (!audioResult.isSuccess()) {
                    // Without the complete original audio Yandex cannot produce the
                    // translation; do not start a waiting countdown that can never finish.
                    handleAudioAcquisitionFailure(generation, audioResult);
                    return;
                }
                // `result` was received before the original track was uploaded.  Its ETA is
                // stale (and often absent), so do not turn it into a countdown.  Poll once
                // immediately for a post-upload status; only that response may start the ETA.
                ensurePostUploadWaiting(generation);
                pollTranslation(videoId, videoTitle, youtubeUrl, durationSeconds, sourceLang, targetLang,
                        0,
                        useLiveVoices, generation, 0);
            } else {
                int serverEstimate = YandexVotTiming.serverEstimateOrNone(result.remainingTime());
                beginWaitingFromServerEstimate(generation, result.remainingTime());
                if (serverEstimate > 0) {
                    runOnUiIfCurrentGen(generation, () -> Utils.showToastLong(str(
                            "dualvot_yandex_stream_waiting",
                            formatRemainingTime(serverEstimate)
                    )));
                }
                pollTranslation(videoId, videoTitle, youtubeUrl, durationSeconds, sourceLang, targetLang,
                        YandexVotTiming.pollDelaySeconds(result.remainingTime()),
                        useLiveVoices, generation, 0);
            }
        } catch (Exception e) {
            YandexVotDiagnostics.failure("api", "initial-exception");
            runOnUiIfCurrentGen(generation, () -> {
                translationStarting = false;
                refreshOriginalAudioVolume();
                showTranslationErrorToast(str("dualvot_yandex_network_error"));
            });
        } finally {
            isTranslating.set(false);
        }
    }

    private static void showTranslationStatusError(int status, long generation) {
        runOnUiIfCurrentGen(generation, () -> {
            setWaitingTimeSeconds(-1);
            translationStarting = false;
            refreshOriginalAudioVolume();
            showTranslationErrorToast(str(status == YandexVotApiClient.STATUS_FAILED
                    ? "dualvot_yandex_server_error" : "dualvot_yandex_response_error"));
        });
    }

    private static void playAudioWithProxyFallback(String videoId, String directAudioUrl, long generation) {
        boolean useProxy = YandexVoTSettings.DUAL_VOT_YANDEX_AUDIO_PROXY_ENABLED.get();
        String url = useProxy ? YandexVotApiClient.toProxyAudioUrl(directAudioUrl) : directAudioUrl;
        String fallback = useProxy ? directAudioUrl : null;
        runOnUiIfCurrentGen(generation, () -> startAudioPlayback(videoId, url, fallback));
    }

    /**
     * Polls the Yandex VoT API at intervals, showing remaining wait time.
     * @param generation capture from caller; aborts all actions if it changed
     */
    private static void pollTranslation(
            String videoId, String videoTitle,
            String url, double duration,
            String sourceLang, String targetLang,
            int pollDelaySeconds, boolean useLiveVoices, long generation, int retryCount
    ) {
        try {
            Thread.sleep(pollDelaySeconds * 1000L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }
        if (translationGeneration != generation) return;
        try {
            YandexVotApiClient.TranslationResult result = YandexVotApiClient.requestTranslation(
                    url, duration, sourceLang, targetLang, videoTitle, useLiveVoices, false);
            YandexVotDiagnostics.apiResult("poll", result, useLiveVoices);
            if (result == null) {
                if (retryCount < 1 && translationGeneration == generation) {
                    // Network error — retry once with a short delay
                    pollTranslation(videoId, videoTitle, url, duration, sourceLang, targetLang,
                            Math.min(pollDelaySeconds, 10), useLiveVoices, generation, retryCount + 1);
                } else {
                    runOnUiIfCurrentGen(generation, () -> {
                        translationStarting = false;
                        refreshOriginalAudioVolume();
                        showTranslationErrorToast(str("dualvot_yandex_network_error"));
                    });
                }
                return;
            }
            int status = result.status();
            if (status == YandexVotApiClient.STATUS_FINISHED || status == YandexVotApiClient.STATUS_PART_CONTENT) {
                if (result.audioUrl() != null && !result.audioUrl().isEmpty()) {
                    playAudioWithProxyFallback(videoId, result.audioUrl(), generation);
                    return;
                }
                runOnUiIfCurrentGen(generation, () -> {
                    translationStarting = false;
                    refreshOriginalAudioVolume();
                    showTranslationErrorToast(str("dualvot_yandex_response_error"));
                });
                return;
            } else if (status == YandexVotApiClient.STATUS_FAILED || status == YandexVotProtobuf.STATUS_MISSING) {
                if (useLiveVoices && YandexVotApiClient.isLivelyVoiceUnavailableError(result.message())) {
                    Logger.printDebug(() -> "VOT live voices unavailable (poll), retrying with standard voices");
                    Utils.runOnBackgroundThread(() -> {
                        if (translationGeneration != generation) return;
                        requestTranslation(videoId, videoTitle, sourceLang, targetLang, duration, false);
                    });
                    return;
                }
                showTranslationStatusError(status, generation);
                return;
            } else if (status == YandexVotApiClient.STATUS_SESSION_REQUIRED) {
                if (useLiveVoices) {
                    String oauthToken = YandexVoTSettings.DUAL_VOT_YANDEX_OAUTH_TOKEN.get();
                    if (oauthToken == null || oauthToken.isEmpty()) {
                        runOnUiIfCurrentGen(generation, () -> {
                            translationStarting = false;
                            refreshOriginalAudioVolume();
                            showToastShort(str("dualvot_yandex_auth_required"));
                        });
                        return;
                    }
                    Logger.printDebug(() -> "VOT live voices session failed (poll), retrying with standard voices");
                    Utils.runOnBackgroundThread(() -> {
                        if (translationGeneration != generation) return;
                        requestTranslation(videoId, videoTitle, sourceLang, targetLang, duration, false);
                    });
                    return;
                }
                runOnUiIfCurrentGen(generation, () -> {
                    translationStarting = false;
                    refreshOriginalAudioVolume();
                    showTranslationErrorToast(str("dualvot_yandex_session_error"));
                });
                return;
            } else if (status == YandexVotApiClient.STATUS_AUDIO_REQUESTED) {
                YandexVotAudioResult audioResult = sendAudioRequestedAudio(
                        videoId,
                        url,
                        result.translationId(),
                        generation
                );
                if (translationGeneration != generation) return;
                if (!audioResult.isSuccess()) {
                    handleAudioAcquisitionFailure(generation, audioResult);
                    return;
                }
                int nextPollDelaySeconds = YandexVotTiming.pollDelaySeconds(result.remainingTime());
                Logger.printDebug(() -> "VOT audio requested (poll), next readiness check in "
                        + nextPollDelaySeconds + "s");
                // The server still asks for audio.  The upload is already deduplicated by the
                // request key, so wait without fabricating an ETA until it reports processing.
                ensurePostUploadWaiting(generation);
                pollTranslation(videoId, videoTitle, url, duration, sourceLang, targetLang,
                        nextPollDelaySeconds, useLiveVoices, generation, 0);
                return;
            } else {
                int nextPollDelaySeconds = YandexVotTiming.pollDelaySeconds(result.remainingTime());
                updateWaitingFromServerEstimate(generation, result.remainingTime());
                pollTranslation(videoId, videoTitle, url, duration, sourceLang, targetLang,
                        nextPollDelaySeconds, useLiveVoices, generation, 0);
                return;
            }
        } catch (Exception e) {
            YandexVotDiagnostics.failure("api", "poll-exception");
            if (retryCount < 1 && translationGeneration == generation) {
                // Retry once on exception
                pollTranslation(videoId, videoTitle, url, duration, sourceLang, targetLang,
                        Math.min(pollDelaySeconds, 10), useLiveVoices, generation, retryCount + 1);
            } else {
                runOnUiIfCurrentGen(generation, () -> {
                    translationStarting = false;
                    refreshOriginalAudioVolume();
                    showTranslationErrorToast(str("dualvot_yandex_network_error"));
                });
            }
        }
    }

    private static YandexVotAudioResult sendAudioRequestedAudio(
            String videoId,
            String url,
            String translationId,
            long generation
    ) {
        YandexVotDiagnostics.audioRequest("enter", null);
        if (translationId == null || translationId.isEmpty()) {
            return finishAudioRequest(YandexVotAudioResult.SOURCE_UNAVAILABLE);
        }

        String requestKey = url + "#" + translationId;
        if (requestKey.equals(lastSuccessfulAudioUploadKey)) {
            return finishAudioRequest(YandexVotAudioResult.SUCCESS);
        }

        if (!requestKey.equals(lastAudioDownloadAttemptKey)) {
            lastAudioDownloadAttemptKey = requestKey;
            YandexVotAudioResult result = YandexVotAudioDownloader.downloadAndSend(
                    videoId,
                    url,
                    translationId,
                    new YandexVotAudioDownloader.ProgressListener() {
                        @Override
                        public boolean isCancelled() {
                            return translationGeneration != generation;
                        }

                        @Override
                        public void onPreparing() {
                            setAudioUploadProgress(generation, 0, 0);
                        }

                        @Override
                        public void onUploading(int part, int totalParts) {
                            setAudioUploadProgress(generation, part, totalParts);
                        }
                    }
            );
            if (result.isSuccess()) {
                lastSuccessfulAudioUploadKey = requestKey;
                return finishAudioRequest(YandexVotAudioResult.SUCCESS);
            }
            // A real outcome is surfaced below. Empty audio is never sent as if it were a
            // successful upload, and a failed source/upload never starts the waiting timer.
            if (translationGeneration != generation) return finishAudioRequest(result);
            // Abort a possibly partially uploaded Yandex queue so it does not wait forever.
            if (!requestKey.equals(lastFailedAudioRequestKey) && YandexVotApiClient.sendFailedAudio(url)) {
                lastFailedAudioRequestKey = requestKey;
            }
            return finishAudioRequest(result);
        }

        return finishAudioRequest(YandexVotAudioResult.CANCELLED);
    }

    private static YandexVotAudioResult finishAudioRequest(YandexVotAudioResult result) {
        YandexVotDiagnostics.audioRequest("exit", result);
        return result;
    }

    /**
     * Stops the misleading waiting flow after a failed audio acquisition/upload and shows a
     * distinct error: source problems never surface as translation playback errors.
     */
    private static void handleAudioAcquisitionFailure(long generation, YandexVotAudioResult result) {
        if (result == null || result.isSuccess()) return;
        runOnUiIfCurrentGen(generation, () -> {
            setWaitingTimeSeconds(-1);
            clearAudioUploadProgress();
            translationStarting = false;
            refreshOriginalAudioVolume();
            if (result == YandexVotAudioResult.CANCELLED) {
                // The stop/cancel path already reset the UI state.
                return;
            }
            String message;
            if (result == YandexVotAudioResult.UPLOAD_FAILED) {
                // Only a genuine Yandex upload rejection is an upload error. A deadline
                // exceeded is usually slow/stalled source reads, so it stays an
                // acquisition (source) error like the other SOURCE outcomes.
                message = str("dualvot_yandex_upload_error");
            } else {
                message = str("dualvot_yandex_source_error");
            }
            showTranslationErrorToast(message);
        });
    }


    private static void startAudioPlayback(String videoId, String audioUrl, String fallbackUrl) {
        YandexVotDiagnostics.playback(
                "start",
                isProxyUrl(audioUrl) ? "proxy" : "direct",
                0,
                0);
        stopAudioPlayback();
        setWaitingTimeSeconds(-1);
        mainHandler.removeCallbacks(proxyPrepareTimeoutRunnable);
        if (isProxyUrl(audioUrl)) {
            Context ctx = Utils.getContext();
            if (ctx == null) {
                if (fallbackUrl != null && !fallbackUrl.isEmpty()) {
                    startAudioPlayback(videoId, fallbackUrl, null);
                } else {
                    translationStarting = false;
                    refreshOriginalAudioVolume();
                    showTranslationErrorToast(str("dualvot_yandex_playback_error"));
                }
                return;
            }
            final Context ctxFinal = ctx;
            Utils.runOnBackgroundThread(() -> {
                String localPath = fetchProxyAudioToTemp(audioUrl, ctxFinal);
                Utils.runOnMainThread(() -> {
                    if (localPath != null) {
                        startAudioPlaybackFromFile(videoId, localPath);
                    } else if (fallbackUrl != null && !fallbackUrl.isEmpty()) {
                        startAudioPlayback(videoId, fallbackUrl, null);
                    } else {
                        translationStarting = false;
                        refreshOriginalAudioVolume();
                        showTranslationErrorToast(str("dualvot_yandex_playback_error"));
                    }
                });
            });
            return;
        }
        startAudioPlaybackDirect(videoId, audioUrl, fallbackUrl);
    }

    private static String fetchProxyAudioToTemp(String proxyUrl, Context ctx) {
        String urlToFetch = proxyUrl;
        int maxRedirects = 5;
        for (int redirect = 0; redirect < maxRedirects; redirect++) {
            HttpURLConnection conn = null;
            FileOutputStream fos = null;
            try {
                URL url = new URL(urlToFetch);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("Range", "bytes=0-");
                conn.setRequestProperty("User-Agent", PROXY_USER_AGENT);
                conn.setRequestProperty("Accept", "*/*");
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(60000);
                conn.setInstanceFollowRedirects(false);
                conn.connect();
                int code = conn.getResponseCode();
                if (code == 301 || code == 302 || code == 307 || code == 308) {
                    String location = conn.getHeaderField("Location");
                    conn.disconnect();
                    if (location != null && !location.isEmpty()) {
                        urlToFetch = location.startsWith("http") ? location : url.getProtocol() + "://" + url.getHost() + location;
                        continue;
                    }
                    return null;
                }
                if (code != 200 && code != 206) return null;
                File cacheDir = ctx.getCacheDir();
                File tempFile = File.createTempFile("vot_proxy_", ".mp3", cacheDir);
                long totalBytes = 0;
                try (InputStream is = conn.getInputStream()) {
                    fos = new FileOutputStream(tempFile);
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = is.read(buf)) > 0) {
                        fos.write(buf, 0, n);
                        totalBytes += n;
                    }
                }
                try {
                    fos.close();
                } catch (IOException ignored) {}
                final long bytes = totalBytes;
                if (bytes < 1000) {
                    boolean deleted = tempFile.delete();
                    if (!deleted) {
                        YandexVotDiagnostics.failure("playback", "proxy-temp-delete-failed");
                    }
                    return null;
                }
                return tempFile.getAbsolutePath();
            } catch (Exception e) {
                YandexVotDiagnostics.failure("playback", "proxy-fetch-failed");
                return null;
            } finally {
                if (fos != null) {
                    try { fos.close(); } catch (IOException ignored) { }
                }
                if (conn != null) conn.disconnect();
            }
        }
        return null;
    }

    private static void startAudioPlaybackFromFile(String videoId, String filePath) {
        stopAudioPlayback();
        tempProxyFile = filePath;
        try {
            MediaPlayer mp = new MediaPlayer();
            mp.setAudioAttributes(
                    new AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .build());
            mp.setDataSource(filePath);
            mp.setOnPreparedListener(player -> Utils.runOnMainThread(() -> {
                YandexVotDiagnostics.playback("prepared", "proxy-file", 0, 0);
                translationStarting = false;
                clearAudioUploadProgress();
                float vol = YandexVoTSettings.DUAL_VOT_YANDEX_TRANSLATION_VOLUME.get() / 100.0f;
                player.setVolume(vol, vol);
                long videoTime = VideoInformation.getVideoTime();
                if (videoTime > 0) player.seekTo((int) videoTime);
                if (VideoState.getCurrent() == VideoState.PLAYING) {
                    applyPlaybackSpeedToPlayer(player);
                    player.start();
                } else {
                    isPaused = true;
                }
                // startAudioPlayback() clears the shared multiplier while replacing
                // MediaPlayer instances. Re-apply the selected Yandex ducking level
                // once the translated track is actually ready.
                refreshOriginalAudioVolume();
                notifyTranslationStateChanged();
            }));
            mp.setOnErrorListener((p, what, extra) -> {
                YandexVotDiagnostics.playback("error", "proxy-file", what, extra);
                Utils.runOnMainThread(() -> {
                    stopAudioPlayback();
                    translationStarting = false;
                    refreshOriginalAudioVolume();
                    showTranslationErrorToast(str("dualvot_yandex_playback_error"));
                });
                return true;
            });
            mp.setOnCompletionListener(p -> deleteTempProxyFile());
            mediaPlayer.set(mp);
            currentTranslatedVideoId.set(videoId != null ? videoId : "");
            notifyTranslationStateChanged();
            mp.prepareAsync();
        } catch (IOException e) {
            YandexVotDiagnostics.playback("setup-failed", "proxy-file", 0, 0);
            deleteTempProxyFile();
            translationStarting = false;
            refreshOriginalAudioVolume();
            showTranslationErrorToast(str("dualvot_yandex_playback_error"));
        }
    }

    private static void deleteTempProxyFile() {
        String path = tempProxyFile;
        tempProxyFile = null;
        if (path != null) {
            try {
                File file = new File(path);
                boolean deleted = file.delete();
                if (!deleted) {
                    YandexVotDiagnostics.failure("playback", "proxy-temp-delete-failed");
                }
            } catch (Exception ignored) { }
        }
    }

    private static void startAudioPlaybackDirect(String videoId, String audioUrl, String fallbackUrl) {
        try {
            MediaPlayer mp = new MediaPlayer();
            mp.setAudioAttributes(
                    new AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .build());
            mp.setDataSource(audioUrl);
            final String fallback = fallbackUrl;
            mp.setOnPreparedListener(player -> Utils.runOnMainThread(() -> {
                YandexVotDiagnostics.playback("prepared", "direct", 0, 0);
                translationStarting = false;
                clearAudioUploadProgress();
                mainHandler.removeCallbacks(proxyPrepareTimeoutRunnable);
                float vol = YandexVoTSettings.DUAL_VOT_YANDEX_TRANSLATION_VOLUME.get() / 100.0f;
                player.setVolume(vol, vol);
                long videoTime = VideoInformation.getVideoTime();
                if (videoTime > 0) player.seekTo((int) videoTime);

                if (VideoState.getCurrent() == VideoState.PLAYING) {
                    applyPlaybackSpeedToPlayer(player);
                    player.start();
                } else {
                    isPaused = true;
                }
                refreshOriginalAudioVolume();
                notifyTranslationStateChanged();
            }));
            mp.setOnErrorListener((p, what, extra) -> {
                YandexVotDiagnostics.playback("error", "direct", what, extra);
                Utils.runOnMainThread(() -> {
                    stopAudioPlayback();
                    if (fallback != null && !fallback.isEmpty()) {
                        startAudioPlayback(videoId, fallback, null);
                    } else {
                        translationStarting = false;
                        refreshOriginalAudioVolume();
                        showTranslationErrorToast(str("dualvot_yandex_playback_error"));
                    }
                });
                return true;
            });
            mediaPlayer.set(mp);
            currentTranslatedVideoId.set(videoId != null ? videoId : "");
            notifyTranslationStateChanged();
            if (fallback != null && !fallback.isEmpty()) {
                proxyPrepareTimeoutRunnable = () -> {
                    MediaPlayer p = mediaPlayer.get();
                    if (p != null && p == mp && !p.isPlaying()) {
                        YandexVotDiagnostics.playback("prepare-timeout", "proxy", 0, 0);
                        Utils.runOnMainThread(() -> {
                            stopAudioPlayback();
                            startAudioPlayback(videoId, fallback, null);
                        });
                    }
                };
                mainHandler.postDelayed(proxyPrepareTimeoutRunnable, PROXY_PREPARE_TIMEOUT_MS);
            }
            mp.prepareAsync();
        } catch (IOException e) {
            YandexVotDiagnostics.playback("setup-failed", "direct", 0, 0);
            Utils.runOnMainThread(() -> {
                if (fallbackUrl != null && !fallbackUrl.isEmpty()) {
                    startAudioPlayback(videoId, fallbackUrl, null);
                } else {
                    translationStarting = false;
                    refreshOriginalAudioVolume();
                    showTranslationErrorToast(str("dualvot_yandex_playback_error"));
                }
            });
        }
    }

    public static void stopAudioPlayback() {
        mainHandler.removeCallbacks(pauseCheckRunnable);
        mainHandler.removeCallbacks(proxyPrepareTimeoutRunnable);
        setWaitingTimeSeconds(-1);
        translationGeneration++;
        deleteTempProxyFile();
        MediaPlayer mp = mediaPlayer.getAndSet(null);
        if (mp != null) {
            try {
                if (mp.isPlaying()) mp.stop();
                mp.release();
            } catch (Exception ignored) { }
        }
        currentTranslatedVideoId.set("");
        PlayerVolumePatch.clearDuckMultiplier();
        notifyTranslationStateChanged();
        isPaused = false;
        lastVideoTimeMs = -1;
    }

    public static void pauseAudio() {
        MediaPlayer mp = mediaPlayer.get();
        if (mp != null) {
            try {
                if (mp.isPlaying()) {
                    mp.pause();
                    isPaused = true;
                }
            } catch (Exception ignored) { }
        }
    }

    public static void resumeAudio(long videoTimeMillis) {
        if (VideoState.getCurrent() != VideoState.PLAYING) return;
        MediaPlayer mp = mediaPlayer.get();
        if (mp == null || !isPaused) return;
        try {
            long position = videoTimeMillis >= 0 ? videoTimeMillis : VideoInformation.getVideoTime();
            mp.seekTo((int) position);
            applyPlaybackSpeedToPlayer(mp);
            mp.start();
            isPaused = false;
            // Re-apply VOT volume multiplier because the YouTube player can
            // replace its AudioTrack while playback is paused.
            refreshOriginalAudioVolume();
        } catch (Exception ignored) { }
    }

    /**
     * Applies the current VOT_TRANSLATION_VOLUME setting to the MediaPlayer if translation is playing.
     * Call this when the user changes the volume in the bottom sheet.
     */
    public static void applyVolumeToCurrentPlayer() {
        applyVolumeToCurrentPlayer(YandexVoTSettings.DUAL_VOT_YANDEX_TRANSLATION_VOLUME.get());
    }

    /**
     * Applies the given volume percent (0-100) to the MediaPlayer if translation is playing.
     * @param volumePercent volume in percent (0-100)
     */
    public static void applyVolumeToCurrentPlayer(int volumePercent) {
        MediaPlayer mp = mediaPlayer.get();
        if (mp == null) return;
        float vol = Math.max(0, Math.min(100, volumePercent)) / 100.0f;
        try {
            mp.setVolume(vol, vol);
        } catch (Exception ignored) { }
    }

    private static void applyPlaybackSpeedToPlayer(MediaPlayer mp) {
        if (mp == null) return;
        float speed = VideoInformation.getPlaybackSpeed();
        if (speed <= 0f) speed = 1.0f;
        if (speed < 0.25f) speed = 0.25f;
        final float maxSpeed = VideoInformation.PLAYBACK_SPEED_MAXIMUM;
        if (speed > maxSpeed) speed = maxSpeed;
        try {
            PlaybackParams params = mp.getPlaybackParams();
            if (params.getSpeed() == speed) return;
            params.setSpeed(speed);
            mp.setPlaybackParams(params);
        } catch (Exception ignored) { }
    }
}
