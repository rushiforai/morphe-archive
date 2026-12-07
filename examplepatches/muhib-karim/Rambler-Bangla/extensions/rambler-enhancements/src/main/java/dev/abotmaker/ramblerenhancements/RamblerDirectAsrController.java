/*
 * Tier 4 direct audio capture controller bridging microphone -> Direct ASR -> RamblerTextPipeline -> InputConnection.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;

import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLoanRepair;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLoanSpell;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFix;

import java.io.ByteArrayOutputStream;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Coordinates Tier 4 Direct Bangladeshi Audio ASR sessions:
 * <ol>
 *   <li>Verifies non-sensitive/non-incognito {@link EditorInfo} (fail-closed) and
 *       {@link Manifest.permission#RECORD_AUDIO} permission.</li>
 *   <li>Captures 16kHz mono PCM16 audio (capped at 60 seconds) while driving
 *       {@link RamblerVoiceOrbRuntime} live speech amplitude.</li>
 *   <li>Transcribes via {@link RamblerDirectAsrEngine}.</li>
 *   <li>Post-processes raw transcript through
 *       {@link RamblerTextPipeline#processCommitText(Object, String)} (Bangla phonetic, ITN,
 *       spoken edit commands, auto-punctuation, snippets, replace rules).</li>
 *   <li>Commits the final text on the main thread via
 *       {@link InputConnection#commitText(CharSequence, int)}, optionally scheduling Tier 3B
 *       {@link RamblerByokCleanupEngine#schedulePostCommitRefine}.</li>
 * </ol>
 */
public final class RamblerDirectAsrController {
    private static final String TAG = "RamblerDirectAsrCtrl";

    public static final int MAX_RECORDING_SECONDS = 60;
    public static final int MIN_RECORDING_SECONDS = 1;
    private static final int READ_CHUNK_SAMPLES = 1600; // 100ms at 16kHz

    private static final int STATE_IDLE = 0;
    private static final int STATE_LISTENING = 1;
    private static final int STATE_TRANSCRIBING = 2;

    /** Immutable session configuration for {@link RamblerDirectAsrController}. */
    public static final class Config {
        public final RamblerDirectAsrEngine.AsrConfig asrConfig;
        public final int maxDurationSeconds;
        public final boolean driveVoiceOrb;
        public final RamblerByokCleanupEngine.Config postCommitByokConfig;

        public Config(RamblerDirectAsrEngine.AsrConfig asrConfig) {
            this(asrConfig, MAX_RECORDING_SECONDS, true, null);
        }

        public Config(
                RamblerDirectAsrEngine.AsrConfig asrConfig,
                int maxDurationSeconds,
                boolean driveVoiceOrb) {
            this(asrConfig, maxDurationSeconds, driveVoiceOrb, null);
        }

        public Config(
                RamblerDirectAsrEngine.AsrConfig asrConfig,
                int maxDurationSeconds,
                boolean driveVoiceOrb,
                RamblerByokCleanupEngine.Config postCommitByokConfig) {
            this.asrConfig = asrConfig;
            this.maxDurationSeconds = clampDurationSeconds(maxDurationSeconds);
            this.driveVoiceOrb = driveVoiceOrb;
            this.postCommitByokConfig = postCommitByokConfig;
        }
    }

    /** Optional UI/lifecycle observer for direct ASR sessions (always invoked on main thread). */
    public interface Listener {
        void onListeningStarted();
        void onAudioLevel(float level);
        void onTranscribing();
        void onTranscriptCommitted(String rawTranscript, String committedText);
        void onError(String message);
        void onStopped();
    }

    private static final class ActiveSession {
        final AtomicBoolean stopRequested = new AtomicBoolean(false);
        final AtomicBoolean cancelled = new AtomicBoolean(false);
        final CountDownLatch workerDoneLatch = new CountDownLatch(1);
        final boolean driveVoiceOrb;
        final Listener listener;

        ActiveSession(boolean driveVoiceOrb, Listener listener) {
            this.driveVoiceOrb = driveVoiceOrb;
            this.listener = listener;
        }
    }

    private static final AtomicInteger STATE = new AtomicInteger(STATE_IDLE);
    private static final AtomicReference<ActiveSession> ACTIVE_SESSION =
            new AtomicReference<ActiveSession>();
    private static final AtomicReference<ActiveSession> LAST_SESSION =
            new AtomicReference<ActiveSession>();

    private static volatile RamblerDirectAsrEngine.AudioRecorderFactory recorderFactoryForTesting;

    private static final Object STATE_LOCK = new Object();

    private RamblerDirectAsrController() {
    }

    static void setRecorderFactoryForTesting(RamblerDirectAsrEngine.AudioRecorderFactory factory) {
        recorderFactoryForTesting = factory;
    }

    static boolean awaitWorkerFinishedForTesting(long timeoutMs) {
        ActiveSession session = LAST_SESSION.get();
        if (session == null) {
            return true;
        }
        try {
            return session.workerDoneLatch.await(Math.max(1L, timeoutMs), TimeUnit.MILLISECONDS);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    static void resetForTesting() {
        cancel();
        recorderFactoryForTesting = null;
        LAST_SESSION.set(null);
        ACTIVE_SESSION.set(null);
        STATE.set(STATE_IDLE);
    }

    /** Returns {@code true} if the microphone is actively recording a direct ASR session. */
    public static boolean isListening() {
        return STATE.get() == STATE_LISTENING;
    }

    /** Returns {@code true} if captured audio is currently being transcribed. */
    public static boolean isTranscribing() {
        return STATE.get() == STATE_TRANSCRIBING;
    }

    /** Returns {@code true} if a direct ASR session is either listening or transcribing. */
    public static boolean isActive() {
        return STATE.get() != STATE_IDLE;
    }

    /** Safely checks {@link Manifest.permission#RECORD_AUDIO} without AndroidX dependencies. */
    public static boolean hasRecordAudioPermission(Context ctx) {
        if (ctx == null) {
            return false;
        }
        try {
            return ctx.checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                    == PackageManager.PERMISSION_GRANTED;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Toggles direct ASR: if already listening, stops recording and starts transcription;
     * otherwise validates permissions &amp; field privacy and begins listening.
     */
    public static boolean toggleOrStart(Context ctx, InputMethodService ims, Config cfg) {
        return toggleOrStart(ctx, ims, cfg, null);
    }

    /** Toggles or starts direct ASR with an optional lifecycle {@link Listener}. */
    public static boolean toggleOrStart(
            final Context ctx,
            final InputMethodService ims,
            final Config cfg,
            final Listener listener) {
        if (STATE.get() == STATE_LISTENING) {
            return stopAndTranscribe();
        }
        if (STATE.get() == STATE_TRANSCRIBING) {
            return false;
        }
        final Handler mainHandler = new Handler(Looper.getMainLooper());
        if (ctx == null || ims == null || cfg == null || cfg.asrConfig == null) {
            postError(mainHandler, listener, "Direct ASR configuration unavailable.");
            return false;
        }
        final EditorInfo startInfo = ims.getCurrentInputEditorInfo();
        if (RamblerTextPipeline.isSensitiveOrIncognitoField(startInfo)) {
            postError(mainHandler, listener,
                    "Direct audio dictation is disabled in password or incognito fields.");
            return false;
        }
        if (!hasRecordAudioPermission(ctx)) {
            postError(mainHandler, listener, "Microphone permission (RECORD_AUDIO) is required.");
            return false;
        }

        final ActiveSession session = new ActiveSession(cfg.driveVoiceOrb, listener);
        synchronized (STATE_LOCK) {
            if (STATE.get() != STATE_IDLE || ACTIVE_SESSION.get() != null) {
                return false;
            }
            STATE.set(STATE_LISTENING);
            ACTIVE_SESSION.set(session);
            LAST_SESSION.set(session);
        }

        // Preload offline Bangla engines asynchronously without mutating global activeEditorInfo.
        GboardRamblerLoanSpell.preload();
        GboardRamblerLoanRepair.preload();

        if (cfg.driveVoiceOrb) {
            RamblerVoiceOrbRuntime.onVoiceSessionStart();
        }
        postListeningStarted(mainHandler, listener);

        final Context appCtx = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        final RamblerDirectAsrEngine.AudioRecorderFactory factory =
                recorderFactoryForTesting != null
                        ? recorderFactoryForTesting
                        : RamblerDirectAsrEngine.defaultRecorderFactory();

        Thread worker = new Thread(new Runnable() {
            @Override
            public void run() {
                runSession(appCtx, ims, startInfo, cfg, session, factory, mainHandler);
            }
        }, "rambler-direct-asr-session");
        worker.setDaemon(true);
        worker.start();
        return true;
    }

    /** Stops an active listening session and triggers transcription of captured audio. */
    public static boolean stopAndTranscribe() {
        synchronized (STATE_LOCK) {
            ActiveSession session = ACTIVE_SESSION.get();
            if (session == null || STATE.get() != STATE_LISTENING) {
                return false;
            }
            session.stopRequested.set(true);
            return true;
        }
    }

    /** Immediately cancels an active session, discarding captured audio without committing text. */
    public static void cancel() {
        ActiveSession session;
        synchronized (STATE_LOCK) {
            session = ACTIVE_SESSION.getAndSet(null);
            STATE.set(STATE_IDLE);
            if (session != null) {
                session.cancelled.set(true);
                session.stopRequested.set(true);
            }
        }
        if (session != null) {
            if (session.driveVoiceOrb) {
                RamblerVoiceOrbRuntime.onVoiceStop();
            }
            Handler mainHandler = new Handler(Looper.getMainLooper());
            postStopped(mainHandler, session.listener);
        }
    }

    private static void runSession(
            final Context appCtx,
            final InputMethodService ims,
            final EditorInfo startInfo,
            final Config cfg,
            final ActiveSession session,
            final RamblerDirectAsrEngine.AudioRecorderFactory factory,
            final Handler mainHandler) {
        try {
            RamblerDirectAsrEngine.AudioRecorder recorder = null;
            ByteArrayOutputStream pcmBuffer = new ByteArrayOutputStream(
                    RamblerDirectAsrEngine.SAMPLE_RATE_HZ * 2);
            try {
                recorder = factory.create();
                if (recorder == null || !recorder.start(RamblerDirectAsrEngine.SAMPLE_RATE_HZ)) {
                    finishWithError(session, mainHandler, "Unable to open microphone.");
                    return;
                }
                int maxSamples = RamblerDirectAsrEngine.SAMPLE_RATE_HZ * cfg.maxDurationSeconds;
                int totalSamples = 0;
                short[] chunk = new short[READ_CHUNK_SAMPLES];

                while (!session.stopRequested.get()
                        && !session.cancelled.get()
                        && totalSamples < maxSamples) {
                    int remaining = Math.min(chunk.length, maxSamples - totalSamples);
                    int read = recorder.read(chunk, 0, remaining);
                    if (read < 0) {
                        break;
                    }
                    if (read == 0) {
                        continue;
                    }
                    totalSamples += read;
                    byte[] pcmChunk = RamblerDirectAsrEngine.shortsToPcm16Le(chunk, read);
                    pcmBuffer.write(pcmChunk, 0, pcmChunk.length);

                    final float level = RamblerDirectAsrEngine.computeRmsLevel(chunk, read);
                    if (cfg.driveVoiceOrb) {
                        RamblerVoiceOrbRuntime.onVoiceSpeechLevel(Math.round(level * 100.0f));
                    }
                    postAudioLevel(mainHandler, session.listener, level);
                }
            } catch (Throwable recordErr) {
                if (!session.cancelled.get()) {
                    Log.w(TAG, "Direct ASR audio capture failed ("
                            + recordErr.getClass().getSimpleName() + ")");
                    finishWithError(session, mainHandler, "Audio capture failed.");
                }
                return;
            } finally {
                if (recorder != null) {
                    try {
                        recorder.stopAndRelease();
                    } catch (Throwable ignored) {
                    }
                }
            }

            if (session.cancelled.get()) {
                return;
            }

            byte[] capturedPcm = pcmBuffer.toByteArray();
            if (capturedPcm.length < 2) {
                finishCleanlyWithoutCommit(session, mainHandler);
                return;
            }

            synchronized (STATE_LOCK) {
                if (session.cancelled.get() || ACTIVE_SESSION.get() != session || STATE.get() != STATE_LISTENING) {
                    return;
                }
                STATE.set(STATE_TRANSCRIBING);
            }
            if (cfg.driveVoiceOrb) {
                RamblerVoiceOrbRuntime.onVoiceProcessing();
            }
            postTranscribing(mainHandler, session.listener);

            try {
                final String rawTranscript = RamblerDirectAsrEngine.transcribe(
                        appCtx, capturedPcm, RamblerDirectAsrEngine.SAMPLE_RATE_HZ, cfg.asrConfig);
                if (session.cancelled.get()) {
                    return;
                }
                if (rawTranscript == null || rawTranscript.trim().isEmpty()) {
                    finishCleanlyWithoutCommit(session, mainHandler);
                    return;
                }
                // Re-verify target field privacy BEFORE running text pipeline/history/learning,
                // and pass EditorInfo directly without clobbering global activeEditorInfo.
                EditorInfo prePipelineInfo = ims.getCurrentInputEditorInfo();
                if (RamblerTextPipeline.isSensitiveOrIncognitoField(startInfo)
                        || prePipelineInfo == null
                        || RamblerTextPipeline.isSensitiveOrIncognitoField(prePipelineInfo)
                        || !RamblerByokCleanupEngine.isSameEditorField(startInfo, prePipelineInfo)) {
                    finishWithError(
                            session,
                            mainHandler,
                            "Skipped commit because target field changed or became private.");
                    return;
                }
                final String processed = RamblerTextPipeline.processCommitTextWithEditorInfo(
                        prePipelineInfo, rawTranscript);
                if (session.cancelled.get()) {
                    return;
                }
                if (processed == null || processed.trim().isEmpty()) {
                    finishCleanlyWithoutCommit(session, mainHandler);
                    return;
                }
                final int activeLayoutMode = GboardRamblerScriptFix.currentLayout3();
                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        boolean wasCancelled = session.cancelled.get();
                        try {
                            if (wasCancelled) {
                                return;
                            }
                            EditorInfo liveInfo = ims.getCurrentInputEditorInfo();
                            if (RamblerTextPipeline.isSensitiveOrIncognitoField(startInfo)
                                    || liveInfo == null
                                    || RamblerTextPipeline.isSensitiveOrIncognitoField(liveInfo)
                                    || !RamblerByokCleanupEngine.isSameEditorField(
                                            startInfo, liveInfo)) {
                                notifyErrorDirect(
                                        session.listener,
                                        "Skipped commit because target field changed or became private.");
                                return;
                            }
                            InputConnection ic = ims.getCurrentInputConnection();
                            if (ic == null) {
                                notifyErrorDirect(session.listener, "No active input connection.");
                                return;
                            }
                            ic.commitText(processed, 1);
                            notifyTranscriptCommittedDirect(
                                    session.listener, rawTranscript, processed);
                            if (cfg.postCommitByokConfig != null
                                    && cfg.postCommitByokConfig.enabled) {
                                RamblerByokCleanupEngine.schedulePostCommitRefine(
                                        appCtx,
                                        ims,
                                        liveInfo,
                                        processed,
                                        activeLayoutMode,
                                        cfg.postCommitByokConfig);
                            }
                        } finally {
                            boolean owned = completeSessionState(session);
                            if (!wasCancelled && !session.cancelled.get() && owned) {
                                notifyStoppedDirect(session.listener);
                            }
                        }
                    }
                });
            } catch (Throwable asrErr) {
                if (!session.cancelled.get()) {
                    Log.w(TAG, "Direct ASR transcription failed ("
                            + asrErr.getClass().getSimpleName() + ")");
                    String msg = asrErr.getMessage() == null || asrErr.getMessage().trim().isEmpty()
                            ? "Direct ASR transcription failed."
                            : asrErr.getMessage();
                    finishWithError(session, mainHandler, msg);
                }
            }
        } finally {
            session.workerDoneLatch.countDown();
        }
    }

    private static boolean completeSessionState(ActiveSession session) {
        synchronized (STATE_LOCK) {
            if (!ACTIVE_SESSION.compareAndSet(session, null)) {
                return false;
            }
            STATE.set(STATE_IDLE);
        }
        if (session.driveVoiceOrb) {
            RamblerVoiceOrbRuntime.onVoiceStop();
        }
        return true;
    }

    private static void finishCleanlyWithoutCommit(ActiveSession session, Handler mainHandler) {
        if (completeSessionState(session)) {
            postStopped(mainHandler, session.listener);
        }
    }

    private static void finishWithError(
            ActiveSession session, Handler mainHandler, String message) {
        boolean owned = completeSessionState(session);
        postError(mainHandler, session.listener, message);
        if (owned) {
            postStopped(mainHandler, session.listener);
        }
    }

    private static int clampDurationSeconds(int seconds) {
        if (seconds <= 0) {
            return MAX_RECORDING_SECONDS;
        }
        return Math.max(MIN_RECORDING_SECONDS, Math.min(MAX_RECORDING_SECONDS, seconds));
    }

    private static void postListeningStarted(Handler mainHandler, final Listener listener) {
        if (listener == null) {
            return;
        }
        mainHandler.post(new Runnable() {
            @Override
            public void run() {
                try {
                    listener.onListeningStarted();
                } catch (Throwable ignored) {
                }
            }
        });
    }

    private static void postAudioLevel(
            Handler mainHandler, final Listener listener, final float level) {
        if (listener == null) {
            return;
        }
        mainHandler.post(new Runnable() {
            @Override
            public void run() {
                try {
                    listener.onAudioLevel(level);
                } catch (Throwable ignored) {
                }
            }
        });
    }

    private static void postTranscribing(Handler mainHandler, final Listener listener) {
        if (listener == null) {
            return;
        }
        mainHandler.post(new Runnable() {
            @Override
            public void run() {
                try {
                    listener.onTranscribing();
                } catch (Throwable ignored) {
                }
            }
        });
    }

    private static void postError(
            Handler mainHandler, final Listener listener, final String message) {
        if (listener == null) {
            return;
        }
        mainHandler.post(new Runnable() {
            @Override
            public void run() {
                notifyErrorDirect(listener, message);
            }
        });
    }

    private static void postStopped(Handler mainHandler, final Listener listener) {
        if (listener == null) {
            return;
        }
        mainHandler.post(new Runnable() {
            @Override
            public void run() {
                notifyStoppedDirect(listener);
            }
        });
    }

    private static void notifyTranscriptCommittedDirect(
            Listener listener, String rawTranscript, String committedText) {
        if (listener != null) {
            try {
                listener.onTranscriptCommitted(rawTranscript, committedText);
            } catch (Throwable ignored) {
            }
        }
    }

    private static void notifyErrorDirect(Listener listener, String message) {
        if (listener != null) {
            try {
                listener.onError(message);
            } catch (Throwable ignored) {
            }
        }
    }

    private static void notifyStoppedDirect(Listener listener) {
        if (listener != null) {
            try {
                listener.onStopped();
            } catch (Throwable ignored) {
            }
        }
    }
}
