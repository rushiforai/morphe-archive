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
import java.util.function.Consumer;

/**
 * Coordinates Tier 4 Direct Bangladeshi Audio ASR sessions: privacy/permission checks, 16kHz mono
 * capture (capped at 60s), transcription via {@link RamblerDirectAsrEngine}, text post-processing,
 * and main-thread commit with optional post-commit BYOK refinement.
 */
public final class RamblerDirectAsrController {
    private static final String TAG = "RamblerDirectAsrCtrl";

    public static final int MAX_RECORDING_SECONDS = 60;
    public static final int MIN_RECORDING_SECONDS = 1;
    private static final int READ_CHUNK_SAMPLES = 1600; // 100ms at 16kHz

    private static final int STATE_IDLE = 0;
    private static final int STATE_LISTENING = 1;
    private static final int STATE_TRANSCRIBING = 2;

    public static final class Config {
        public final RamblerDirectAsrEngine.AsrConfig asrConfig;
        public final int maxDurationSeconds;
        public final boolean driveVoiceOrb;
        public final RamblerByokCleanupEngine.Config postCommitByokConfig;

        public Config(RamblerDirectAsrEngine.AsrConfig asrConfig) {
            this(asrConfig, MAX_RECORDING_SECONDS, true, null);
        }

        public Config(RamblerDirectAsrEngine.AsrConfig asrConfig, int maxDurationSeconds, boolean driveVoiceOrb) {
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
    private static final AtomicReference<ActiveSession> ACTIVE_SESSION = new AtomicReference<>();
    private static final AtomicReference<ActiveSession> LAST_SESSION = new AtomicReference<>();
    private static final Object STATE_LOCK = new Object();

    private static volatile RamblerDirectAsrEngine.AudioRecorderFactory recorderFactoryForTesting;
    private static volatile Handler cachedMainHandler;

    private RamblerDirectAsrController() {}

    static void setRecorderFactoryForTesting(RamblerDirectAsrEngine.AudioRecorderFactory factory) {
        recorderFactoryForTesting = factory;
    }

    static boolean awaitWorkerFinishedForTesting(long timeoutMs) {
        ActiveSession session = LAST_SESSION.get();
        if (session == null) return true;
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

    public static boolean isListening() { return STATE.get() == STATE_LISTENING; }
    public static boolean isTranscribing() { return STATE.get() == STATE_TRANSCRIBING; }
    public static boolean isActive() { return STATE.get() != STATE_IDLE; }

    public static boolean hasRecordAudioPermission(Context ctx) {
        if (ctx == null) return false;
        try {
            return ctx.checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                    == PackageManager.PERMISSION_GRANTED;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean toggleOrStart(Context ctx, InputMethodService ims, Config cfg) {
        return toggleOrStart(ctx, ims, cfg, null);
    }

    private static Handler mainHandler() {
        Looper mainLooper = Looper.getMainLooper();
        Handler h = cachedMainHandler;
        if (h == null || h.getLooper() != mainLooper) {
            h = new Handler(mainLooper);
            cachedMainHandler = h;
        }
        return h;
    }

    public static boolean toggleOrStart(
            Context ctx, InputMethodService ims, Config cfg, Listener listener) {
        if (STATE.get() == STATE_LISTENING) return stopAndTranscribe();
        if (STATE.get() == STATE_TRANSCRIBING) return false;
        Handler mainHandler = mainHandler();
        if (ctx == null || ims == null || cfg == null || cfg.asrConfig == null) {
            postListener(mainHandler, listener, l -> l.onError("Direct ASR configuration unavailable."));
            return false;
        }
        if (RamblerDirectAsrEngine.MODE_ON_DEVICE_SHERPA.equals(cfg.asrConfig.mode)
                && !RamblerEnhancementsSettings.isOfflineVoiceAvailable(ctx)) {
            postListener(mainHandler, listener, l -> l.onError("Offline on-device voice is coming soon."));
            return false;
        }
        EditorInfo startInfo = ims.getCurrentInputEditorInfo();
        if (RamblerTextPipeline.isSensitiveOrIncognitoField(startInfo)) {
            postListener(mainHandler, listener, l -> l.onError(
                    "Direct audio dictation is disabled in password or incognito fields."));
            return false;
        }
        if (!hasRecordAudioPermission(ctx)) {
            postListener(mainHandler, listener,
                    l -> l.onError("Microphone permission (RECORD_AUDIO) is required."));
            return false;
        }

        ActiveSession session = new ActiveSession(cfg.driveVoiceOrb, listener);
        synchronized (STATE_LOCK) {
            if (STATE.get() != STATE_IDLE || ACTIVE_SESSION.get() != null) return false;
            STATE.set(STATE_LISTENING);
            ACTIVE_SESSION.set(session);
            LAST_SESSION.set(session);
        }

        GboardRamblerLoanSpell.preload();
        GboardRamblerLoanRepair.preload();
        postListener(mainHandler, listener, Listener::onListeningStarted);

        Context appCtx = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        var factory = recorderFactoryForTesting != null
                ? recorderFactoryForTesting
                : RamblerDirectAsrEngine.defaultRecorderFactory();

        Thread worker = new Thread(
                () -> runSession(appCtx, ims, startInfo, cfg, session, factory, mainHandler),
                "rambler-direct-asr-session");
        worker.setDaemon(true);
        worker.start();
        return true;
    }

    public static boolean stopAndTranscribe() {
        synchronized (STATE_LOCK) {
            ActiveSession session = ACTIVE_SESSION.get();
            if (session == null || STATE.get() != STATE_LISTENING) return false;
            session.stopRequested.set(true);
            return true;
        }
    }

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
        if (session != null) postListener(mainHandler(), session.listener, Listener::onStopped);
    }

    private static void runSession(
            Context appCtx, InputMethodService ims, EditorInfo startInfo, Config cfg,
            ActiveSession session, RamblerDirectAsrEngine.AudioRecorderFactory factory,
            Handler mainHandler) {
        try {
            byte[] capturedPcm = capturePcm(cfg, session, factory, mainHandler);
            if (capturedPcm == null || session.cancelled.get()) return;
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
            postListener(mainHandler, session.listener, Listener::onTranscribing);

            try {
                String rawTranscript = RamblerDirectAsrEngine.transcribe(
                        appCtx, capturedPcm, RamblerDirectAsrEngine.SAMPLE_RATE_HZ, cfg.asrConfig);
                if (session.cancelled.get()) return;
                if (rawTranscript == null || rawTranscript.trim().isEmpty()) {
                    finishCleanlyWithoutCommit(session, mainHandler);
                    return;
                }
                // Re-verify target field privacy BEFORE text pipeline/history/learning.
                EditorInfo prePipelineInfo = ims.getCurrentInputEditorInfo();
                if (!isValidTargetField(startInfo, prePipelineInfo)) {
                    finishWithError(session, mainHandler,
                            "Skipped commit because target field changed or became private.");
                    return;
                }
                String processed = RamblerTextPipeline.processCommitTextWithEditorInfo(
                        prePipelineInfo, rawTranscript);
                if (session.cancelled.get()) return;
                if (processed == null || processed.trim().isEmpty()) {
                    finishCleanlyWithoutCommit(session, mainHandler);
                    return;
                }
                int activeLayoutMode = GboardRamblerScriptFix.currentLayout3();
                mainHandler.post(() -> commitOnMainThread(
                        appCtx, ims, startInfo, cfg, session, rawTranscript, processed, activeLayoutMode));
            } catch (Throwable asrErr) {
                if (!session.cancelled.get()) {
                    Log.w(TAG, "Direct ASR transcription failed (" + asrErr.getClass().getSimpleName() + ")");
                    String msg = (asrErr.getMessage() == null || asrErr.getMessage().trim().isEmpty())
                            ? "Direct ASR transcription failed." : asrErr.getMessage();
                    finishWithError(session, mainHandler, msg);
                }
            }
        } finally {
            session.workerDoneLatch.countDown();
        }
    }

    private static byte[] capturePcm(
            Config cfg, ActiveSession session, RamblerDirectAsrEngine.AudioRecorderFactory factory,
            Handler mainHandler) {
        RamblerDirectAsrEngine.AudioRecorder recorder = null;
        ByteArrayOutputStream pcmBuffer = new ByteArrayOutputStream(RamblerDirectAsrEngine.SAMPLE_RATE_HZ * 2);
        try {
            recorder = factory.create();
            if (recorder == null || !recorder.start(RamblerDirectAsrEngine.SAMPLE_RATE_HZ)) {
                finishWithError(session, mainHandler, "Unable to open microphone.");
                return null;
            }
            int maxSamples = RamblerDirectAsrEngine.SAMPLE_RATE_HZ * cfg.maxDurationSeconds;
            int totalSamples = 0;
            short[] chunk = new short[READ_CHUNK_SAMPLES];
            while (!session.stopRequested.get() && !session.cancelled.get() && totalSamples < maxSamples) {
                int read = recorder.read(chunk, 0, Math.min(chunk.length, maxSamples - totalSamples));
                if (read < 0) break;
                if (read == 0) continue;
                totalSamples += read;
                byte[] pcmChunk = RamblerDirectAsrEngine.shortsToPcm16Le(chunk, read);
                pcmBuffer.write(pcmChunk, 0, pcmChunk.length);
                float level = RamblerDirectAsrEngine.computeRmsLevel(chunk, read);
                postListener(mainHandler, session.listener, l -> l.onAudioLevel(level));
            }
            return pcmBuffer.toByteArray();
        } catch (Throwable recordErr) {
            if (!session.cancelled.get()) {
                Log.w(TAG, "Direct ASR audio capture failed (" + recordErr.getClass().getSimpleName() + ")");
                finishWithError(session, mainHandler, "Audio capture failed.");
            }
            return null;
        } finally {
            if (recorder != null) {
                try { recorder.stopAndRelease(); } catch (Throwable ignored) {}
            }
        }
    }

    private static void commitOnMainThread(
            Context appCtx, InputMethodService ims, EditorInfo startInfo, Config cfg,
            ActiveSession session, String rawTranscript, String processed, int activeLayoutMode) {
        boolean wasCancelled = session.cancelled.get();
        try {
            if (wasCancelled) return;
            EditorInfo liveInfo = ims.getCurrentInputEditorInfo();
            if (!isValidTargetField(startInfo, liveInfo)) {
                notifyDirect(session.listener,
                        l -> l.onError("Skipped commit because target field changed or became private."));
                return;
            }
            InputConnection ic = ims.getCurrentInputConnection();
            if (ic == null) {
                notifyDirect(session.listener, l -> l.onError("No active input connection."));
                return;
            }
            ic.commitText(processed, 1);
            notifyDirect(session.listener, l -> l.onTranscriptCommitted(rawTranscript, processed));
            if (cfg.postCommitByokConfig != null && cfg.postCommitByokConfig.enabled) {
                RamblerByokCleanupEngine.schedulePostCommitRefine(
                        appCtx, ims, liveInfo, processed, activeLayoutMode, cfg.postCommitByokConfig);
            }
        } finally {
            boolean owned = completeSessionState(session);
            if (!wasCancelled && !session.cancelled.get() && owned) {
                notifyDirect(session.listener, Listener::onStopped);
            }
        }
    }

    private static boolean isValidTargetField(EditorInfo startInfo, EditorInfo liveInfo) {
        return liveInfo != null
                && !RamblerTextPipeline.isSensitiveOrIncognitoField(startInfo)
                && !RamblerTextPipeline.isSensitiveOrIncognitoField(liveInfo)
                && RamblerByokCleanupEngine.isSameEditorField(startInfo, liveInfo);
    }

    private static boolean completeSessionState(ActiveSession session) {
        synchronized (STATE_LOCK) {
            if (!ACTIVE_SESSION.compareAndSet(session, null)) return false;
            STATE.set(STATE_IDLE);
        }
        return true;
    }

    private static void finishCleanlyWithoutCommit(ActiveSession session, Handler mainHandler) {
        if (completeSessionState(session)) postListener(mainHandler, session.listener, Listener::onStopped);
    }

    private static void finishWithError(ActiveSession session, Handler mainHandler, String message) {
        boolean owned = completeSessionState(session);
        postListener(mainHandler, session.listener, l -> l.onError(message));
        if (owned) postListener(mainHandler, session.listener, Listener::onStopped);
    }

    private static int clampDurationSeconds(int seconds) {
        return seconds <= 0 ? MAX_RECORDING_SECONDS
                : Math.max(MIN_RECORDING_SECONDS, Math.min(MAX_RECORDING_SECONDS, seconds));
    }

    private static void notifyDirect(Listener listener, Consumer<Listener> action) {
        if (listener == null) return;
        try { action.accept(listener); } catch (Throwable ignored) {}
    }

    private static void postListener(Handler mainHandler, Listener listener, Consumer<Listener> action) {
        if (listener != null) mainHandler.post(() -> notifyDirect(listener, action));
    }
}
