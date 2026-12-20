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
import android.os.*;
import android.util.Log;
import android.view.inputmethod.*;
import com.akshaykadam.pixelboard.extension.rambler.*;
import java.io.ByteArrayOutputStream;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.function.Consumer;

/** Coordinates Tier 4 Direct Bangladeshi Audio ASR capture, pipeline formatting, and main-thread commit. */
public final class RamblerDirectAsrController {
    private static final String TAG = "RamblerDirectAsrCtrl";
    public static final int MAX_RECORDING_SECONDS = 60, MIN_RECORDING_SECONDS = 1;
    private static final int READ_CHUNK_SAMPLES = 1600, STATE_IDLE = 0, STATE_LISTENING = 1, STATE_TRANSCRIBING = 2;

    public static final class Config {
        public final RamblerDirectAsrEngine.AsrConfig asrConfig;
        public final int maxDurationSeconds;
        public final boolean driveVoiceOrb;
        public final RamblerByokCleanupEngine.Config postCommitByokConfig;
        public Config(RamblerDirectAsrEngine.AsrConfig asrConfig) { this(asrConfig, MAX_RECORDING_SECONDS, true, null); }
        public Config(RamblerDirectAsrEngine.AsrConfig asrConfig, int maxDurationSeconds, boolean driveVoiceOrb) {
            this(asrConfig, maxDurationSeconds, driveVoiceOrb, null);
        }
        public Config(RamblerDirectAsrEngine.AsrConfig asrConfig, int maxDurationSeconds, boolean driveVoiceOrb,
                RamblerByokCleanupEngine.Config postCommitByokConfig) {
            this.asrConfig = asrConfig;
            this.maxDurationSeconds = maxDurationSeconds <= 0 ? MAX_RECORDING_SECONDS
                    : Math.max(MIN_RECORDING_SECONDS, Math.min(MAX_RECORDING_SECONDS, maxDurationSeconds));
            this.driveVoiceOrb = driveVoiceOrb; this.postCommitByokConfig = postCommitByokConfig;
        }
    }

    public interface Listener {
        void onListeningStarted(); void onAudioLevel(float level); void onTranscribing();
        void onTranscriptCommitted(String rawTranscript, String committedText);
        void onError(String message); void onStopped();
    }

    private static final class ActiveSession {
        final AtomicBoolean stopRequested = new AtomicBoolean(false), cancelled = new AtomicBoolean(false);
        final CountDownLatch workerDoneLatch = new CountDownLatch(1);
        final Listener listener;
        ActiveSession(Listener listener) { this.listener = listener; }
    }

    private static final AtomicInteger STATE = new AtomicInteger(STATE_IDLE);
    private static final AtomicReference<ActiveSession> ACTIVE_SESSION = new AtomicReference<>(), LAST_SESSION = new AtomicReference<>();
    private static final Object STATE_LOCK = new Object();
    private static volatile RamblerDirectAsrEngine.AudioRecorderFactory recorderFactoryForTesting;
    private static volatile Handler cachedMainHandler;

    private RamblerDirectAsrController() {}

    static void setRecorderFactoryForTesting(RamblerDirectAsrEngine.AudioRecorderFactory f) { recorderFactoryForTesting = f; }
    static boolean awaitWorkerFinishedForTesting(long timeoutMs) {
        ActiveSession s = LAST_SESSION.get();
        if (s == null) return true;
        try { return s.workerDoneLatch.await(Math.max(1L, timeoutMs), TimeUnit.MILLISECONDS); }
        catch (InterruptedException ignored) { Thread.currentThread().interrupt(); return false; }
    }
    static void resetForTesting() { cancel(); recorderFactoryForTesting = null; LAST_SESSION.set(null); ACTIVE_SESSION.set(null); STATE.set(STATE_IDLE); }
    public static boolean isListening() { return STATE.get() == STATE_LISTENING; }
    public static boolean isTranscribing() { return STATE.get() == STATE_TRANSCRIBING; }
    public static boolean isActive() { return STATE.get() != STATE_IDLE; }

    public static boolean hasRecordAudioPermission(Context ctx) {
        try { return ctx != null && ctx.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED; }
        catch (Throwable ignored) { return false; }
    }

    public static boolean toggleOrStart(Context ctx, InputMethodService ims, Config cfg) { return toggleOrStart(ctx, ims, cfg, null); }

    private static Handler mainHandler() {
        Looper ml = Looper.getMainLooper();
        Handler h = cachedMainHandler;
        if (h == null || h.getLooper() != ml) cachedMainHandler = h = new Handler(ml);
        return h;
    }

    public static boolean toggleOrStart(Context ctx, InputMethodService ims, Config cfg, Listener listener) {
        if (STATE.get() == STATE_LISTENING) return stopAndTranscribe();
        if (STATE.get() == STATE_TRANSCRIBING) return false;
        Handler mh = mainHandler();
        if (ctx == null || ims == null || cfg == null || cfg.asrConfig == null) return failStart(mh, listener, "Direct ASR configuration unavailable.");
        if (RamblerDirectAsrEngine.MODE_ON_DEVICE_SHERPA.equals(cfg.asrConfig.mode) && !RamblerEnhancementsSettings.isOfflineVoiceAvailable(ctx)) {
            return failStart(mh, listener, "Offline on-device voice is coming soon.");
        }
        EditorInfo startInfo = ims.getCurrentInputEditorInfo();
        if (RamblerTextPipeline.isSensitiveOrIncognitoField(startInfo)) return failStart(mh, listener, "Direct audio dictation is disabled in password or incognito fields.");
        if (!hasRecordAudioPermission(ctx)) return failStart(mh, listener, "Microphone permission (RECORD_AUDIO) is required.");
        ActiveSession session = new ActiveSession(listener);
        synchronized (STATE_LOCK) {
            if (STATE.get() != STATE_IDLE || ACTIVE_SESSION.get() != null) return false;
            STATE.set(STATE_LISTENING); ACTIVE_SESSION.set(session); LAST_SESSION.set(session);
        }
        GboardRamblerLoanSpell.preload(); GboardRamblerLoanRepair.preload();
        postListener(mh, listener, Listener::onListeningStarted);
        Context appCtx = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        var factory = recorderFactoryForTesting != null ? recorderFactoryForTesting : RamblerDirectAsrEngine.defaultRecorderFactory();
        Thread t = new Thread(() -> runSession(appCtx, ims, startInfo, cfg, session, factory, mh), "rambler-direct-asr-session");
        t.setDaemon(true); t.start();
        return true;
    }

    private static boolean failStart(Handler mh, Listener l, String msg) { postListener(mh, l, x -> x.onError(msg)); return false; }

    public static boolean stopAndTranscribe() {
        synchronized (STATE_LOCK) {
            ActiveSession s = ACTIVE_SESSION.get();
            if (s == null || STATE.get() != STATE_LISTENING) return false;
            s.stopRequested.set(true);
            return true;
        }
    }

    public static void cancel() {
        ActiveSession s;
        synchronized (STATE_LOCK) {
            s = ACTIVE_SESSION.getAndSet(null); STATE.set(STATE_IDLE);
            if (s != null) { s.cancelled.set(true); s.stopRequested.set(true); }
        }
        if (s != null) postListener(mainHandler(), s.listener, Listener::onStopped);
    }

    private static void runSession(
            Context appCtx, InputMethodService ims, EditorInfo startInfo, Config cfg,
            ActiveSession session, RamblerDirectAsrEngine.AudioRecorderFactory factory, Handler mh) {
        try {
            byte[] pcm = capturePcm(cfg, session, factory, mh);
            if (pcm == null || session.cancelled.get()) return;
            if (pcm.length < 2) { finishCleanly(session, mh); return; }
            synchronized (STATE_LOCK) {
                if (session.cancelled.get() || ACTIVE_SESSION.get() != session || STATE.get() != STATE_LISTENING) return;
                STATE.set(STATE_TRANSCRIBING);
            }
            postListener(mh, session.listener, Listener::onTranscribing);
            try {
                String raw = RamblerDirectAsrEngine.transcribe(appCtx, pcm, RamblerDirectAsrEngine.SAMPLE_RATE_HZ, cfg.asrConfig);
                if (session.cancelled.get()) return;
                if (raw == null || raw.trim().isEmpty()) { finishCleanly(session, mh); return; }
                EditorInfo preInfo = ims.getCurrentInputEditorInfo();
                if (!isValidTargetField(startInfo, preInfo)) { finishWithError(session, mh, "Skipped commit because target field changed or became private."); return; }
                String processed = RamblerTextPipeline.processCommitTextWithEditorInfo(preInfo, raw);
                if (session.cancelled.get()) return;
                if (processed == null || processed.trim().isEmpty()) { finishCleanly(session, mh); return; }
                int layout = GboardRamblerScriptFix.currentLayout3();
                mh.post(() -> commitOnMainThread(appCtx, ims, startInfo, cfg, session, raw, processed, layout));
            } catch (Throwable err) {
                if (!session.cancelled.get()) {
                    Log.w(TAG, "Direct ASR transcription failed (" + err.getClass().getSimpleName() + ")");
                    String msg = (err.getMessage() == null || err.getMessage().trim().isEmpty()) ? "Direct ASR transcription failed." : err.getMessage();
                    finishWithError(session, mh, msg);
                }
            }
        } finally { session.workerDoneLatch.countDown(); }
    }

    private static byte[] capturePcm(
            Config cfg, ActiveSession session, RamblerDirectAsrEngine.AudioRecorderFactory factory, Handler mh) {
        RamblerDirectAsrEngine.AudioRecorder recorder = null;
        ByteArrayOutputStream pcm = new ByteArrayOutputStream(RamblerDirectAsrEngine.SAMPLE_RATE_HZ * 2);
        try {
            recorder = factory.create();
            if (recorder == null || !recorder.start(RamblerDirectAsrEngine.SAMPLE_RATE_HZ)) { finishWithError(session, mh, "Unable to open microphone."); return null; }
            short[] chunk = new short[READ_CHUNK_SAMPLES];
            for (int maxS = RamblerDirectAsrEngine.SAMPLE_RATE_HZ * cfg.maxDurationSeconds, total = 0;
                 !session.stopRequested.get() && !session.cancelled.get() && total < maxS; ) {
                int read = recorder.read(chunk, 0, Math.min(chunk.length, maxS - total));
                if (read < 0) break;
                if (read == 0) continue;
                total += read;
                byte[] bytes = RamblerDirectAsrEngine.shortsToPcm16Le(chunk, read);
                pcm.write(bytes, 0, bytes.length);
                float level = RamblerDirectAsrEngine.computeRmsLevel(chunk, read);
                postListener(mh, session.listener, l -> l.onAudioLevel(level));
            }
            return pcm.toByteArray();
        } catch (Throwable err) {
            if (!session.cancelled.get()) { Log.w(TAG, "Direct ASR audio capture failed (" + err.getClass().getSimpleName() + ")"); finishWithError(session, mh, "Audio capture failed."); }
            return null;
        } finally { if (recorder != null) try { recorder.stopAndRelease(); } catch (Throwable ignored) {} }
    }

    private static void commitOnMainThread(
            Context appCtx, InputMethodService ims, EditorInfo startInfo, Config cfg,
            ActiveSession session, String raw, String processed, int layout) {
        boolean wasCancelled = session.cancelled.get();
        try {
            if (wasCancelled) return;
            EditorInfo liveInfo = ims.getCurrentInputEditorInfo();
            if (!isValidTargetField(startInfo, liveInfo)) { notifyDirect(session.listener, l -> l.onError("Skipped commit because target field changed or became private.")); return; }
            InputConnection ic = ims.getCurrentInputConnection();
            if (ic == null) { notifyDirect(session.listener, l -> l.onError("No active input connection.")); return; }
            ic.commitText(processed, 1);
            notifyDirect(session.listener, l -> l.onTranscriptCommitted(raw, processed));
            if (cfg.postCommitByokConfig != null && cfg.postCommitByokConfig.enabled) {
                RamblerByokCleanupEngine.schedulePostCommitRefine(appCtx, ims, liveInfo, processed, layout, cfg.postCommitByokConfig);
            }
        } finally {
            if (completeSessionState(session) && !wasCancelled && !session.cancelled.get()) notifyDirect(session.listener, Listener::onStopped);
        }
    }

    private static boolean isValidTargetField(EditorInfo startInfo, EditorInfo liveInfo) {
        return liveInfo != null && !RamblerTextPipeline.isSensitiveOrIncognitoField(startInfo)
                && !RamblerTextPipeline.isSensitiveOrIncognitoField(liveInfo)
                && RamblerByokCleanupEngine.isSameEditorField(startInfo, liveInfo);
    }

    private static boolean completeSessionState(ActiveSession session) {
        synchronized (STATE_LOCK) { if (!ACTIVE_SESSION.compareAndSet(session, null)) return false; STATE.set(STATE_IDLE); }
        return true;
    }

    private static void finishCleanly(ActiveSession s, Handler mh) { if (completeSessionState(s)) postListener(mh, s.listener, Listener::onStopped); }
    private static void finishWithError(ActiveSession s, Handler mh, String msg) {
        boolean owned = completeSessionState(s); postListener(mh, s.listener, l -> l.onError(msg));
        if (owned) postListener(mh, s.listener, Listener::onStopped);
    }
    private static void notifyDirect(Listener l, Consumer<Listener> action) { if (l != null) try { action.accept(l); } catch (Throwable ignored) {} }
    private static void postListener(Handler mh, Listener l, Consumer<Listener> action) { if (l != null) mh.post(() -> notifyDirect(l, action)); }
}
