/*
 * Unified Offline Voice Typing Controller (Hex UX + Humming VAD Streaming + Shobdo/ONNX Hook).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.Manifest;
import android.annotation.TargetApi;
import android.app.Dialog;
import android.content.*;
import android.content.pm.PackageManager;
import android.inputmethodservice.InputMethodService;
import android.media.*;
import android.os.*;
import android.util.Log;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.Toast;
import com.akshaykadam.pixelboard.extension.rambler.*;
import java.lang.ref.WeakReference;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

/** Coordinates 100% offline voice typing across Keyboard Mic, Floating Orb/Toolbar, and Spacebar. */
public final class RamblerOfflineVoiceController {
    private static final String TAG = "RamblerOfflineVoice";
    private static final int SAMPLE_RATE_HZ = 16_000, READ_CHUNK_SAMPLES = 640, MAX_CAPTURE_SECONDS = 120,
            MIN_PARTIAL_SAMPLE_DELTA = 3_200, INITIAL_CALIBRATION_FRAMES = 5;
    private static final long MIN_PARTIAL_CAPTURE_ELAPSED_MS = 250L, CORRECTION_WINDOW_MS = 15_000L;
    static final int SILENCED_MIN_ZERO_SAMPLES = 24_000, START_CUE_MUTE_SAMPLES = 960, SPEECH_TRIM_PADDING_MS = 300;
    static final String MIC_MUTED_BANNER = "Mic is muted or in use by another app";
    static final float DEFAULT_AMBIENT_FLOOR = 0.14f, MIN_AMBIENT_FLOOR = 0.12f, MAX_AMBIENT_FLOOR = 0.45f,
            MIN_SPEECH_THRESHOLD = 0.18f, MAX_SPEECH_THRESHOLD = 0.56f, SPEECH_MARGIN_ABOVE_FLOOR = 0.10f;
    private static final float IMMEDIATE_SPEECH_GUARD = 0.55f;

    public interface OfflineSpeechBackend {
        boolean isReady(Context ctx, String engineId, String languageCode);
        String getMissingModelMessage(Context ctx, String engineId, String languageCode);
        String transcribePartial(Context ctx, short[] pcm16, int count, String engineId, String languageCode) throws Exception;
        String transcribeFinal(Context ctx, short[] pcm16, int count, String engineId, String languageCode) throws Exception;
    }

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Object SESSION_LOCK = new Object(), CORRECTION_TOKEN = new Object();
    private static final ExecutorService WORKER = newDaemonPool("rambler-offline-voice"), PARTIAL_WORKER = newDaemonPool("rambler-offline-partial");
    private static final RamblerOfflineHeaderBarHost HEADER_HOST = new RamblerOfflineHeaderBarHost();
    private static WeakReference<InputMethodService> serviceRef = new WeakReference<>(null);
    private static volatile boolean backendExplicitlySetForTesting;
    private static volatile OfflineSpeechBackend speechBackend;
    private static volatile RamblerDirectAsrEngine.AudioRecorderFactory recorderFactoryOverride;
    private static volatile Boolean recordAudioPermissionOverrideForTesting;
    private static volatile ActiveSession currentSession;
    private static volatile PendingCommitObservation pendingCommit;

    private static ExecutorService newDaemonPool(String n) {
        return Executors.newSingleThreadExecutor(r -> { Thread t = new Thread(r, n); t.setDaemon(true); return t; });
    }

    private static final class ActiveSession {
        final Context appCtx; final InputMethodService service; final EditorInfo startInfo;
        final HexOfflineSettings.Snapshot hexCfg; final String effectiveLanguage, effectiveEngine;
        final long startUptimeMs = SystemClock.uptimeMillis();
        final AtomicBoolean stopRequested = new AtomicBoolean(false), cancelled = new AtomicBoolean(false), partialInFlight = new AtomicBoolean(false);
        volatile boolean startCuePlayed, wrotePartialComposing, processing; volatile String lastPartialText = "", lastAppliedPartialText = "";
        short[] pcmBuffer = new short[SAMPLE_RATE_HZ * 10]; int sampleCount;

        ActiveSession(Context appCtx, InputMethodService service, EditorInfo startInfo, HexOfflineSettings.Snapshot hexCfg) {
            this(appCtx, service, startInfo, hexCfg, hexCfg != null ? hexCfg.language : HexOfflineSettings.LANG_AUTO);
        }
        ActiveSession(Context c, InputMethodService s, EditorInfo ei, HexOfflineSettings.Snapshot cfg, String lang) {
            this(c, s, ei, cfg, lang, cfg != null ? cfg.engine : HexOfflineSettings.ENGINE_AUTO);
        }
        ActiveSession(Context c, InputMethodService s, EditorInfo ei, HexOfflineSettings.Snapshot cfg, String lang, String eng) {
            appCtx = c; service = s; startInfo = ei; hexCfg = cfg;
            effectiveLanguage = (lang == null || lang.trim().isEmpty()) ? HexOfflineSettings.LANG_AUTO : lang.trim();
            effectiveEngine = (eng == null || eng.trim().isEmpty()) ? HexOfflineSettings.ENGINE_AUTO : HexOfflineSettings.normalizeEngine(eng);
        }
        synchronized void appendSamples(short[] chunk, int read) {
            if (read <= 0) return;
            if (sampleCount + read > pcmBuffer.length) pcmBuffer = Arrays.copyOf(pcmBuffer, Math.max(sampleCount + read, pcmBuffer.length * 2));
            System.arraycopy(chunk, 0, pcmBuffer, sampleCount, read); sampleCount += read;
        }
        synchronized short[] snapshotSamples() { return Arrays.copyOf(pcmBuffer, sampleCount); }
    }

    private static final class PendingCommitObservation {
        final Context appCtx; final InputMethodService service; final EditorInfo editorInfo;
        final String rawTranscript, formattedText, anchorBefore; final long committedUptimeMs;
        PendingCommitObservation(Context c, InputMethodService s, EditorInfo ei, String raw, String fmt, String anc, long ts) {
            appCtx = c; service = s; editorInfo = ei; rawTranscript = raw; formattedText = fmt;
            anchorBefore = anc == null ? "" : anc; committedUptimeMs = ts;
        }
    }

    static final class AdaptiveVadTracker {
        private float ambientFloor = DEFAULT_AMBIENT_FLOOR, calibrationSum; private int calibrationFrames;
        boolean updateAndDetectSpeech(float rms) {
            float clean = Float.isFinite(rms) ? Math.max(0f, Math.min(1f, rms)) : 0f;
            if (calibrationFrames < INITIAL_CALIBRATION_FRAMES && clean < IMMEDIATE_SPEECH_GUARD) {
                calibrationSum += clean; ambientFloor = clampAmbientFloor(calibrationSum / ++calibrationFrames);
            }
            boolean isSpeech = clean >= computeSpeechThreshold(ambientFloor);
            if (!isSpeech && calibrationFrames >= INITIAL_CALIBRATION_FRAMES) ambientFloor = clampAmbientFloor(ambientFloor * 0.92f + clean * 0.08f);
            return isSpeech;
        }
        float currentAmbientFloor() { return ambientFloor; }
        float currentThreshold() { return computeSpeechThreshold(ambientFloor); }
    }

    static final class SilencedTracker {
        private final int thresholdSamples; private boolean live; private int zeros;
        SilencedTracker() { this(SILENCED_MIN_ZERO_SAMPLES); }
        SilencedTracker(int t) { thresholdSamples = Math.max(1, t); }
        boolean update(short[] chunk, int from, int to) {
            if (live || chunk == null) return false;
            for (int i = Math.max(0, from), end = Math.min(chunk.length, to); i < end; i++) {
                if (chunk[i] != 0) { live = true; zeros = 0; return false; } zeros++;
            }
            return zeros >= thresholdSamples;
        }
        boolean isLive() { return live; }
    }

    static final class SpeechEdgesTracker {
        static final float EDGE_RMS_THRESHOLD = 0.004f;
        int firstSpeechSample = -1, lastSpeechSample = -1;
        void update(int off, int cnt, boolean voiced) {
            if (!voiced || cnt <= 0) return; if (firstSpeechSample < 0) firstSpeechSample = off; lastSpeechSample = off + cnt - 1;
        }
        static short[] trimSilenceWithPadding(short[] pcm, int first, int last, int hz, int padMs) {
            if (pcm == null || pcm.length == 0 || hz <= 0 || pcm.length <= hz || first < 0 || last < first || first >= pcm.length) return pcm;
            int pad = Math.max(0, (hz * Math.max(0, padMs)) / 1000), s = Math.max(0, first - pad), e = Math.min(pcm.length, last + 1 + pad);
            return (e <= s || (s == 0 && e == pcm.length)) ? pcm : Arrays.copyOfRange(pcm, s, e);
        }
    }

    @TargetApi(Build.VERSION_CODES.S)
    private static final class Api31CommDeviceHelper {
        static boolean routeBluetooth(AudioManager am) {
            try {
                List<AudioDeviceInfo> devs = am.getAvailableCommunicationDevices(); if (devs == null) return false;
                AudioDeviceInfo sco = null, ha = null;
                for (AudioDeviceInfo d : devs) {
                    if (d == null) continue; int t = d.getType();
                    if (t == RamblerBluetoothAudioRuntime.TYPE_BLE_HEADSET_COMPAT) return am.setCommunicationDevice(d);
                    if (t == AudioDeviceInfo.TYPE_BLUETOOTH_SCO && sco == null) sco = d;
                    else if (t == RamblerBluetoothAudioRuntime.TYPE_HEARING_AID_COMPAT && ha == null) ha = d;
                }
                AudioDeviceInfo tgt = sco != null ? sco : ha; return tgt != null && am.setCommunicationDevice(tgt);
            } catch (Throwable ignored) { return false; }
        }
    }

    static final class AudioRoutingLease {
        private final AudioManager am; private final AudioFocusRequest focusReq; private final boolean usedComm, startedSco; private boolean released;
        AudioRoutingLease(AudioManager am, AudioFocusRequest req, boolean comm, boolean sco) {
            this.am = am; focusReq = req; usedComm = comm; startedSco = sco;
        }
        void release() {
            if (released || am == null) { released = true; return; }
            released = true;
            if (usedComm) try { RamblerBluetoothAudioRuntime.handleClearCommunicationDevice(am); } catch (Throwable ignored) {}
            if (startedSco) { try { am.setBluetoothScoOn(false); } catch (Throwable ignored) {} try { am.stopBluetoothSco(); } catch (Throwable ignored) {} }
            if (focusReq != null) try { am.abandonAudioFocusRequest(focusReq); } catch (Throwable ignored) {}
        }
    }

    private RamblerOfflineVoiceController() {}

    public static void setSpeechBackend(OfflineSpeechBackend b) { backendExplicitlySetForTesting = true; speechBackend = b; }
    static void resetBackendToDefault() { backendExplicitlySetForTesting = false; speechBackend = null; }
    public static OfflineSpeechBackend getSpeechBackend() {
        return (!backendExplicitlySetForTesting && speechBackend == null) ? RamblerOfflineVoiceBackendClient.getInstance() : speechBackend;
    }
    static void setRecorderFactoryForTesting(RamblerDirectAsrEngine.AudioRecorderFactory f) { recorderFactoryOverride = f; }
    static void setRecordAudioPermissionForTesting(Boolean g) { recordAudioPermissionOverrideForTesting = g; }
    static void observePendingCorrectionNowForTesting(InputMethodService s) { observePendingCorrection(s); }

    static void resetForTesting() {
        resetBackendToDefault(); recorderFactoryOverride = null; recordAudioPermissionOverrideForTesting = null;
        pendingCommit = null; cancelDelayedCorrectionChecks(); cancelActive();
        runOnMain(HEADER_HOST::detach); serviceRef = new WeakReference<>(null);
    }

    static boolean hasRecordAudioPermission(Context ctx) {
        Boolean ov = recordAudioPermissionOverrideForTesting; if (ov != null) return ov;
        try { return ctx != null && ctx.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED; }
        catch (Throwable ignored) { return false; }
    }

    static float clampAmbientFloor(float r) { return Float.isFinite(r) ? Math.max(MIN_AMBIENT_FLOOR, Math.min(MAX_AMBIENT_FLOOR, r)) : DEFAULT_AMBIENT_FLOOR; }
    static float computeSpeechThreshold(float fl) {
        return Math.max(MIN_SPEECH_THRESHOLD, Math.min(MAX_SPEECH_THRESHOLD, Math.max(MIN_SPEECH_THRESHOLD, clampAmbientFloor(fl) + SPEECH_MARGIN_ABOVE_FLOOR)));
    }
    public static boolean isSessionActive() { ActiveSession s = currentSession; return s != null && !s.cancelled.get(); }
    static Context getActiveContext() { InputMethodService l = serviceRef.get(); return l == null ? null : appCtxOf(l); }
    private static Context appCtxOf(Context c) { Context a = c.getApplicationContext(); return a != null ? a : c; }

    public static void onInputViewStarted(InputMethodService s) {
        if (s == null) return;
        serviceRef = new WeakReference<>(s); Context app = appCtxOf(s);
        if (RamblerEnhancementsSettings.isOfflineVoiceMode(app)) RamblerOfflineVoiceBackendClient.prewarmAsync(app);
        observePendingCorrection(s);
    }

    public static void onInputViewFinished() {
        InputMethodService svc = serviceRef.get();
        observePendingCorrection(svc); cancelDelayedCorrectionChecks(); cancelActive(); HexInlineMenuView.dismiss();
        runOnMain(() -> { setKeepScreenOnMain(svc, false); HEADER_HOST.detach(); });
        if (!backendExplicitlySetForTesting) try { RamblerOfflineVoiceBackendClient.getInstance().unbindIfIdle(); } catch (Throwable ignored) {}
        serviceRef = new WeakReference<>(null);
    }

    public static void onFloatingModeExitedMidSession() {
        runOnMain(() -> {
            ActiveSession s = currentSession;
            InputMethodService svc = (s == null || s.cancelled.get() || RamblerVoiceOrbRuntime.isFloatingModeActive())
                    ? null : (s.service != null ? s.service : serviceRef.get());
            if (svc == null) return;
            HEADER_HOST.attach(svc, createHeaderListener(svc));
            if (s.processing) HEADER_HOST.setProcessing(true);
            else if (s.lastPartialText != null && !s.lastPartialText.isEmpty()) HEADER_HOST.setPartialText(s.lastPartialText);
        });
    }

    public static boolean toggleOrStartFromMic(Context ctx) {
        InputMethodService live = RamblerVoiceOrbRuntime.getActiveInputMethodService();
        if (live == null) live = serviceRef.get();
        if (live == null) live = RamblerAtMentionStripRuntime.getActiveService();
        if (live == null && ctx instanceof InputMethodService ims) live = ims;
        return toggleOrStart(ctx, live) || (ctx != null && RamblerEnhancementsSettings.isOfflineVoiceMode(ctx));
    }

    public static boolean toggleOrStart(Context ctx, InputMethodService s) {
        ActiveSession ex = currentSession; if (ex != null && !ex.cancelled.get()) { finishActive(); return true; }
        return startSession(ctx, s);
    }

    public static boolean startSession(Context ctx, InputMethodService service) {
        if (service == null) return false;
        Context appCtx = appCtxOf(ctx != null ? ctx : service); observePendingCorrection(service);
        EditorInfo ei = service.getCurrentInputEditorInfo();
        if (RamblerTextPipeline.isSensitiveOrIncognitoField(ei)) {
            pendingCommit = null; runOnMain(() -> showSensitiveFieldNotice(appCtx)); return true;
        }
        if (!hasRecordAudioPermission(appCtx)) {
            currentSession = null;
            runOnMain(() -> surfacePromptBannerOnMain(service, "Mic permission needed", "Grant Mic",
                    () -> { dismissUiOnMain(); launchOfflineStudio(appCtx, true); }));
            return true;
        }
        HexOfflineSettings.Snapshot cfg = HexOfflineSettings.snapshot(appCtx);
        String effLang = resolveEffectiveLanguage(appCtx, cfg), effEngine = resolveEffectiveEngine(cfg, effLang);
        OfflineSpeechBackend backend = getSpeechBackend();
        if (backend == null || !backend.isReady(appCtx, effEngine, effLang)) {
            currentSession = null;
            String rawMsg = backend != null ? backend.getMissingModelMessage(appCtx, effEngine, effLang) : null;
            runOnMain(() -> surfacePromptBannerOnMain(service, compactMissingModelPrompt(rawMsg), "Download Model",
                    () -> { dismissUiOnMain(); launchOfflineStudio(appCtx, false); }));
            return true;
        }
        ActiveSession session;
        synchronized (SESSION_LOCK) {
            ActiveSession ex = currentSession; if (ex != null && !ex.cancelled.get()) { ex.stopRequested.set(true); return true; }
            currentSession = session = new ActiveSession(appCtx, service, ei, cfg, effLang, effEngine);
        }
        postSessionUi(session, () -> { setKeepScreenOnMain(session.service, true); HEADER_HOST.detach(); RamblerVoiceOrbRuntime.onVoiceSessionStart(); },
                () -> { setKeepScreenOnMain(session.service, true); HEADER_HOST.attach(session.service, createHeaderListener(session.service)); });
        if (cfg.soundsEnabled) { session.startCuePlayed = true; playOfflineCue(appCtx, RamblerDictationSounds.Cue.START); }
        WORKER.execute(() -> runCaptureAndAsr(session, backend));
        return true;
    }

    public static void finishActive() { ActiveSession s = currentSession; if (s != null) s.stopRequested.set(true); }

    public static void cancelActive() {
        ActiveSession s;
        synchronized (SESSION_LOCK) { if ((s = currentSession) != null) { s.cancelled.set(true); s.stopRequested.set(true); currentSession = null; } }
        if (!backendExplicitlySetForTesting) try { RamblerOfflineVoiceBackendClient.getInstance().abortActiveJob(); } catch (Throwable ignored) {}
        runOnMain(() -> {
            if (s != null) { setKeepScreenOnMain(s.service, false); clearComposingSafely(s); if (RamblerVoiceOrbRuntime.isFloatingModeActive()) RamblerVoiceOrbRuntime.onVoiceStop(); }
            HEADER_HOST.detach();
        });
    }

    private static void postSessionUi(ActiveSession s, Runnable floatingUi, Runnable headerUi) {
        MAIN.post(() -> {
            if (s.cancelled.get() || currentSession != s) return;
            if (RamblerVoiceOrbRuntime.isFloatingModeActive()) floatingUi.run(); else headerUi.run();
        });
    }

    private static void runCaptureAndAsr(ActiveSession s, OfflineSpeechBackend backend) {
        RamblerDirectAsrEngine.AudioRecorderFactory factory = recorderFactoryOverride != null ? recorderFactoryOverride : RamblerDirectAsrEngine.defaultRecorderFactory();
        RamblerDirectAsrEngine.AudioRecorder rec = null; AdaptiveVadTracker vad = new AdaptiveVadTracker();
        SilencedTracker silTracker = new SilencedTracker(); SpeechEdgesTracker edges = new SpeechEdgesTracker();
        AudioRoutingLease lease = null; long lastSpeechMs = SystemClock.uptimeMillis(), lastPartialAtMs = 0L;
        int lastPartialSamples = 0, muteSamples = (recorderFactoryOverride == null && s.hexCfg.soundsEnabled && s.startCuePlayed) ? START_CUE_MUTE_SAMPLES : 0;
        boolean sawSpeech = false, silenced = false;
        try {
            lease = acquireAudioFocusAndBt(s.appCtx); rec = factory.create();
            if (rec == null || !rec.start(SAMPLE_RATE_HZ)) { finishWithBanner(s, "Unable to open mic", "Retry", () -> startSession(s.appCtx, s.service)); return; }
            short[] chunk = new short[READ_CHUNK_SAMPLES];
            for (int maxS = SAMPLE_RATE_HZ * MAX_CAPTURE_SECONDS; !s.stopRequested.get() && !s.cancelled.get() && s.sampleCount < maxS; ) {
                int read = rec.read(chunk, 0, Math.min(chunk.length, maxS - s.sampleCount));
                if (read < 0) break; if (read == 0) continue;
                int offBefore = s.sampleCount, heardOff = Math.max(0, muteSamples - offBefore);
                muteStartCueBleed(chunk, 0, read, offBefore, muteSamples);
                if (heardOff < read && !sawSpeech && silTracker.update(chunk, heardOff, read)) { silenced = true; break; }
                s.appendSamples(chunk, read); float rms = RamblerDirectAsrEngine.computeRmsLevel(chunk, read); long now = SystemClock.uptimeMillis();
                boolean voiced = vad.updateAndDetectSpeech(rms); if (voiced) { sawSpeech = true; lastSpeechMs = now; }
                edges.update(offBefore, read, voiced || rms > SpeechEdgesTracker.EDGE_RMS_THRESHOLD);
                int lvl = Math.max(0, Math.min(100, Math.round(rms * 100f)));
                postSessionUi(s, () -> RamblerVoiceOrbRuntime.onVoiceSpeechLevel(lvl), () -> HEADER_HOST.setAudioLevel(rms));
                if (s.hexCfg.vadStreaming && sawSpeech && (now - s.startUptimeMs) >= MIN_PARTIAL_CAPTURE_ELAPSED_MS
                        && !s.stopRequested.get() && !s.cancelled.get() && (now - lastSpeechMs) >= s.hexCfg.vadPauseMs
                        && (now - lastPartialAtMs) >= Math.max(350L, s.hexCfg.vadPauseMs)
                        && s.sampleCount > lastPartialSamples + MIN_PARTIAL_SAMPLE_DELTA && s.partialInFlight.compareAndSet(false, true)) {
                    lastPartialAtMs = now; lastPartialSamples = s.sampleCount; short[] snap = s.snapshotSamples();
                    PARTIAL_WORKER.execute(() -> runPartialDecode(s, backend, snap));
                }
                if (sawSpeech && s.hexCfg.silenceAutoStopMs > 0 && (now - lastSpeechMs) >= s.hexCfg.silenceAutoStopMs) break;
            }
        } catch (Throwable err) {
            Log.w(TAG, "Offline microphone capture failed", err);
            if (isPermissionFailure(err)) finishWithBanner(s, "Mic permission needed", "Grant Mic", () -> launchOfflineStudio(s.appCtx, true));
            else finishWithBanner(s, "Mic capture failed", "Retry", () -> startSession(s.appCtx, s.service));
            return;
        } finally { if (rec != null) try { rec.stopAndRelease(); } catch (Throwable ignored) {} if (lease != null) lease.release(); }
        if (s.cancelled.get()) return;
        if (silenced && !sawSpeech) { finishWithBanner(s, MIC_MUTED_BANNER, "Retry", () -> startSession(s.appCtx, s.service)); return; }
        s.processing = true;
        postSessionUi(s, RamblerVoiceOrbRuntime::onVoiceProcessing, () -> HEADER_HOST.setProcessing(true));
        long capMs = Math.max(1L, SystemClock.uptimeMillis() - s.startUptimeMs); short[] audio = s.snapshotSamples();
        if (audio.length == 0) { finishCleanNoText(s); return; }
        audio = SpeechEdgesTracker.trimSilenceWithPadding(audio, edges.firstSpeechSample, edges.lastSpeechSample, SAMPLE_RATE_HZ, SPEECH_TRIM_PADDING_MS);
        long asrStart = SystemClock.uptimeMillis(); String raw;
        try { raw = backend.transcribeFinal(s.appCtx, audio, audio.length, s.effectiveEngine, s.effectiveLanguage); }
        catch (Throwable err) {
            Log.w(TAG, "Offline final transcription failed: " + err.getMessage(), err);
            if (isMissingModelFailure(err)) finishWithBanner(s, compactMissingModelPrompt(err.getMessage()), "Download Model", () -> launchOfflineStudio(s.appCtx, false));
            else if (isNativeRuntimeFailure(err)) finishWithBanner(s, "Native runtime error", "Retry", () -> startSession(s.appCtx, s.service));
            else finishWithBanner(s, "Transcription failed", "Retry", () -> startSession(s.appCtx, s.service));
            return;
        }
        long asrMs = Math.max(1L, SystemClock.uptimeMillis() - asrStart);
        if (s.cancelled.get() || raw == null || raw.trim().isEmpty()) { finishCleanNoText(s); return; }
        formatAndCommitOnMain(s, raw, capMs, asrMs, audio.length);
    }

    private static void runPartialDecode(ActiveSession s, OfflineSpeechBackend backend, short[] snap) {
        try {
            if (s.cancelled.get() || s.stopRequested.get()) return;
            String p = backend.transcribePartial(s.appCtx, snap, snap.length, s.effectiveEngine, s.effectiveLanguage);
            if (p != null && !p.trim().isEmpty() && !s.cancelled.get() && !s.stopRequested.get()) {
                String tr = p.trim(); MAIN.post(() -> applyStreamingPartialOnMain(s, tr));
            }
        } catch (Throwable err) { Log.w(TAG, "Partial offline transcription failed", err); }
        finally { s.partialInFlight.set(false); }
    }

    static final class FormattedOfflineResult {
        final String rawText, postBnText, formattedText;
        final boolean clearedAll;
        final int deletePrecedingWords, imeAction;
        FormattedOfflineResult(String rawText, String postBnText, String formattedText, boolean clearedAll, int deletePrecedingWords, int imeAction) {
            this.rawText = rawText; this.postBnText = postBnText; this.formattedText = formattedText;
            this.clearedAll = clearedAll; this.deletePrecedingWords = deletePrecedingWords; this.imeAction = imeAction;
        }
    }

    static FormattedOfflineResult formatOfflineTranscript(Context appCtx, EditorInfo info, HexOfflineSettings.Snapshot cfg, String effLang, String raw) {
        return formatOfflineTranscript(appCtx, info, cfg, effLang, raw, true);
    }

    static FormattedOfflineResult formatOfflineTranscript(Context appCtx, EditorInfo info, HexOfflineSettings.Snapshot cfg, String effLang, String raw, boolean applyTranslation) {
        String safeRaw = raw == null ? "" : raw;
        HexOfflineSettings.Snapshot effCfg = cfg != null ? cfg : HexOfflineSettings.Snapshot.defaults();
        String lang = (effLang == null || effLang.trim().isEmpty()) ? HexOfflineSettings.LANG_AUTO : effLang.trim();
        boolean verbatim = HexOfflineSettings.STYLE_VERBATIM.equals(effCfg.style);
        String work = safeRaw, postBn = safeRaw;
        if (!verbatim && shouldRunBanglaScriptFix(appCtx, lang, safeRaw)) {
            try { String fx = GboardRamblerScriptFix.processVoice(appCtx, work); if (fx != null && !fx.isEmpty()) work = postBn = fx; }
            catch (Throwable err) { Log.w(TAG, "Offline Bangla script processing failed; continuing raw", err); }
        }
        HexVocabularyStore.VocabSnapshot vocab = HexVocabularyStore.snapshot(appCtx);
        List<HexLearnedFixesStore.FixRule> fixes = verbatim ? Collections.emptyList() : HexLearnedFixesStore.readActivePromoted(appCtx);
        HexSpokenText.FormattedOutput fmt = HexSpokenText.format(work, effCfg, vocab, fixes,
                GboardRamblerScriptFixSettings.isBanglaDigitsEnabled(appCtx) && HexSpokenText.containsBengali(safeRaw));
        String fin = fmt.text; int imeAct = 0;
        String pkg = (info != null && info.packageName != null) ? info.packageName : "";
        if (!verbatim && !fmt.clearedAll && !fin.isEmpty()) {
            try { RamblerTextPipeline.ProcessedCommit out = RamblerTextPipeline.transformText(appCtx, fin, info, pkg); if (out != null) { fin = out.text; imeAct = out.imeActionToTrigger; } }
            catch (Throwable err) { Log.w(TAG, "Offline text pipeline failed; continuing", err); }
        }
        if (applyTranslation && !fmt.clearedAll && !fin.isEmpty()) fin = RamblerVoiceTranslateRuntime.translateForOfflineCommit(appCtx, info, fin, effCfg);
        return new FormattedOfflineResult(safeRaw, postBn, fin, fmt.clearedAll, fmt.deletePrecedingWords, imeAct);
    }

    private static void formatAndCommitOnMain(ActiveSession s, String raw, long capMs, long asrMs, int sampleLen) {
        long postNs = System.nanoTime();
        FormattedOfflineResult res = formatOfflineTranscript(s.appCtx, s.startInfo, s.hexCfg, s.effectiveLanguage, raw);
        long postMs = Math.max(0L, (System.nanoTime() - postNs) / 1_000_000L);
        double rtf = (asrMs / 1000.0) / Math.max(0.1, sampleLen / (double) SAMPLE_RATE_HZ);
        HexOfflineSettings.recordLastSessionMetrics(s.appCtx, capMs, asrMs, postMs, rtf, HexOfflineSettings.displayEngineName(s.effectiveEngine), res.formattedText);
        MAIN.post(() -> commitFinalOnMain(s, raw, res.postBnText, res.formattedText, res.clearedAll, res.deletePrecedingWords, res.imeAction));
    }

    private static void applyStreamingPartialOnMain(ActiveSession s, String partial) {
        if (s.cancelled.get() || s.stopRequested.get() || currentSession != s) return;
        s.lastPartialText = partial != null ? partial : "";
        if (!RamblerVoiceOrbRuntime.isFloatingModeActive()) HEADER_HOST.setPartialText(partial);
        EditorInfo live = s.service.getCurrentInputEditorInfo();
        if (!RamblerByokCleanupEngine.isSameEditorField(s.startInfo, live) || RamblerTextPipeline.isSensitiveOrIncognitoField(live)) return;
        InputConnection ic = s.service.getCurrentInputConnection();
        if (ic == null) return;
        ic.beginBatchEdit();
        try {
            clearPreviousPartialSafely(s, ic);
            if (ic.setComposingText(partial, 1)) { s.wrotePartialComposing = true; s.lastAppliedPartialText = partial != null ? partial : ""; }
        } finally { ic.endBatchEdit(); }
    }

    /** Preserved signature used directly by unit tests via reflection. */
    @SuppressWarnings("unused")
    private static void commitFinalOnMain(ActiveSession s, String raw, String committed, boolean clearedAll, int delWords) {
        commitFinalOnMain(s, raw, raw, committed, clearedAll, delWords, 0);
    }

    private static void commitFinalOnMain(ActiveSession s, String raw, String postBn, String committed, boolean clearedAll, int delWords, int imeAct) {
        boolean committedNonEmpty = false, handledCmd = false;
        try {
            if (s.cancelled.get()) return;
            EditorInfo live = s.service.getCurrentInputEditorInfo();
            if (RamblerByokCleanupEngine.isSameEditorField(s.startInfo, live) && !RamblerTextPipeline.isSensitiveOrIncognitoField(live)) {
                InputConnection ic = s.service.getCurrentInputConnection();
                boolean verbatim = HexOfflineSettings.STYLE_VERBATIM.equals(s.hexCfg.style);
                if (!verbatim && !clearedAll && delWords == 0 && RamblerEnhancementsSettings.readVoiceControlCommandsEnabled(s.appCtx)) {
                    clearComposingBatch(s, ic);
                    RamblerVoiceCommandRuntime.CommandResult cmd = RamblerVoiceCommandRuntime.tryExecuteStandaloneCommand(s.appCtx, s.service, null, live, raw, postBn);
                    if (cmd != null && cmd.handled) { handledCmd = true; if (s.hexCfg.soundsEnabled) playOfflineCue(s.appCtx, RamblerDictationSounds.Cue.DONE); return; }
                }
                if (ic != null) {
                    String toCommit = null; ic.beginBatchEdit();
                    try {
                        clearPreviousPartialSafely(s, ic);
                        ic.finishComposingText(); if (delWords > 0) deletePrecedingWords(ic, delWords);
                        if (!clearedAll && committed != null && !committed.isEmpty()) {
                            toCommit = Character.isWhitespace(committed.charAt(committed.length() - 1)) ? committed : (committed + " ");
                            ic.commitText(toCommit, 1);
                        }
                    } finally { ic.endBatchEdit(); }
                    if (!clearedAll && toCommit != null && !committed.isEmpty()) {
                        committedNonEmpty = true; if (s.hexCfg.soundsEnabled) playOfflineCue(s.appCtx, RamblerDictationSounds.Cue.DONE);
                        RamblerVoiceCommandRuntime.recordDictationCommit(live, toCommit);
                        if (RamblerEnhancementsSettings.readStatsEnabled(s.appCtx)) RamblerDictationStats.onDictationCommitted(s.appCtx, committed);
                        String trimmed = committed.trim();
                        if (!trimmed.isEmpty()) RamblerTextPipeline.recordHistory(s.appCtx, live != null && live.packageName != null ? live.packageName : "", trimmed, System.currentTimeMillis());
                        if (imeAct != 0) MAIN.postDelayed(() -> { try { ic.performEditorAction(imeAct); } catch (Throwable ignored) {} }, 35L);
                        RamblerVoiceTranslateRuntime.PendingTranslationUndo undo = RamblerVoiceTranslateRuntime.peekPendingUndo();
                        if (undo != null) RamblerAtMentionStripRuntime.onTranslationCommitted(s.service, undo);
                        if (s.hexCfg.learnFromFixes) recordPendingCommitObservation(s, live, ic, raw, committed, toCommit);
                    }
                }
            }
        } finally {
            setKeepScreenOnMain(s.service, false); synchronized (SESSION_LOCK) { if (currentSession == s) currentSession = null; }
            if (committedNonEmpty || handledCmd) {
                if (RamblerVoiceOrbRuntime.isFloatingModeActive()) {
                    HEADER_HOST.detach(); if (committedNonEmpty) RamblerVoiceOrbRuntime.onDictationCommitted(); else RamblerVoiceOrbRuntime.onVoiceStop();
                } else HEADER_HOST.triggerCommitAndDetach();
            } else { if (RamblerVoiceOrbRuntime.isFloatingModeActive()) RamblerVoiceOrbRuntime.onVoiceStop(); HEADER_HOST.detach(); }
        }
    }

    private static void clearPreviousPartialSafely(ActiveSession s, InputConnection ic) {
        if (ic == null || !s.wrotePartialComposing) { s.wrotePartialComposing = false; s.lastAppliedPartialText = ""; return; }
        ic.setComposingText("", 1);
        String prev = s.lastAppliedPartialText;
        if (prev != null && !prev.isEmpty()) {
            CharSequence before = ic.getTextBeforeCursor(prev.length(), 0);
            if (before != null && prev.equals(before.toString())) ic.deleteSurroundingText(prev.length(), 0);
        }
        s.wrotePartialComposing = false; s.lastAppliedPartialText = "";
    }

    private static void clearComposingBatch(ActiveSession s, InputConnection ic) {
        if (!s.wrotePartialComposing || ic == null) { if (s != null) { s.wrotePartialComposing = false; s.lastAppliedPartialText = ""; } return; }
        ic.beginBatchEdit(); try { clearPreviousPartialSafely(s, ic); ic.finishComposingText(); } finally { ic.endBatchEdit(); }
    }

    private static void recordPendingCommitObservation(ActiveSession s, EditorInfo live, InputConnection ic, String raw, String fmt, String committed) {
        String anchor = "";
        try {
            CharSequence cs = ic.getTextBeforeCursor(committed.length() + 48, 0);
            if (cs != null && cs.toString().endsWith(committed)) { int end = cs.length() - committed.length(); anchor = cs.toString().substring(Math.max(0, end - 48), end); }
        } catch (Throwable ignored) {}
        pendingCommit = new PendingCommitObservation(s.appCtx, s.service, live, raw == null ? "" : raw, fmt.trim(), anchor, SystemClock.uptimeMillis());
        cancelDelayedCorrectionChecks(); if (s.service == null) return;
        long now = SystemClock.uptimeMillis();
        MAIN.postAtTime(() -> observePendingCorrection(s.service), CORRECTION_TOKEN, now + 4_000L);
        MAIN.postAtTime(() -> observePendingCorrection(s.service), CORRECTION_TOKEN, now + 11_000L);
    }

    private static void cancelDelayedCorrectionChecks() { try { MAIN.removeCallbacksAndMessages(CORRECTION_TOKEN); } catch (Throwable ignored) {} }

    private static void observePendingCorrection(InputMethodService service) {
        PendingCommitObservation p = pendingCommit; if (p == null) return;
        long elapsed = SystemClock.uptimeMillis() - p.committedUptimeMs;
        if (elapsed < 0L || elapsed > CORRECTION_WINDOW_MS) { pendingCommit = null; return; }
        InputMethodService tgt = service != null ? service : p.service; if (tgt == null) return;
        EditorInfo live = null; try { live = tgt.getCurrentInputEditorInfo(); } catch (Throwable ignored) {}
        if (!RamblerByokCleanupEngine.isSameEditorField(p.editorInfo, live) || RamblerTextPipeline.isSensitiveOrIncognitoField(p.editorInfo)
                || RamblerTextPipeline.isSensitiveOrIncognitoField(live) || !HexOfflineSettings.snapshot(p.appCtx).learnFromFixes) { pendingCommit = null; return; }
        InputConnection ic = null; try { ic = tgt.getCurrentInputConnection(); } catch (Throwable ignored) {}
        if (ic == null) return;
        String win = safeCursorText(ic, true, 320) + safeCursorText(ic, false, 96);
        String slice = (p.anchorBefore != null && !p.anchorBefore.isEmpty())
                ? (win.lastIndexOf(p.anchorBefore) >= 0 ? win.substring(win.lastIndexOf(p.anchorBefore) + p.anchorBefore.length()) : "") : win;
        if (slice.isEmpty()) return;
        List<RamblerLearnedFixes.Word> oldT = RamblerLearnedFixes.tokenizeWords(p.formattedText), newT = RamblerLearnedFixes.tokenizeWords(slice);
        if (oldT.isEmpty() || newT.size() < oldT.size() || (oldT.size() == 1 && newT.size() != 1)) return;
        int diffIdx = -1, diffs = 0;
        for (int i = 0; i < oldT.size(); i++) if (!oldT.get(i).text.equals(newT.get(i).text)) { diffIdx = i; if (++diffs > 1) break; }
        if (diffs == 1 && diffIdx >= 0 && HexLearnedFixesStore.recordCorrection(p.appCtx, live, oldT.get(diffIdx).text, newT.get(diffIdx).text, System.currentTimeMillis()) != null) {
            pendingCommit = null; cancelDelayedCorrectionChecks();
        }
    }

    private static String safeCursorText(InputConnection ic, boolean before, int len) {
        try { CharSequence cs = before ? ic.getTextBeforeCursor(len, 0) : ic.getTextAfterCursor(len, 0); return cs == null ? "" : cs.toString(); } catch (Throwable ignored) { return ""; }
    }

    private static void deletePrecedingWords(InputConnection ic, int words) {
        CharSequence bef = ic.getTextBeforeCursor(256, 0); if (bef == null || bef.length() == 0) return;
        String s = bef.toString(); int idx = s.length();
        for (int w = 0; w < words && idx > 0; w++) { while (idx > 0 && Character.isWhitespace(s.charAt(idx - 1))) idx--; while (idx > 0 && !Character.isWhitespace(s.charAt(idx - 1))) idx--; }
        if (s.length() - idx > 0) ic.deleteSurroundingText(s.length() - idx, 0);
    }

    private static void finishCleanNoText(ActiveSession s) {
        runOnMain(() -> { resetSessionOnMain(s); if (RamblerVoiceOrbRuntime.isFloatingModeActive()) RamblerVoiceOrbRuntime.onVoiceStop(); HEADER_HOST.detach(); });
    }
    private static void finishWithBanner(ActiveSession s, String msg, String lbl, Runnable act) {
        runOnMain(() -> { resetSessionOnMain(s); surfacePromptBannerOnMain(s.service, msg, lbl, act == null ? null : () -> { dismissUiOnMain(); act.run(); }); });
    }
    private static void resetSessionOnMain(ActiveSession s) {
        setKeepScreenOnMain(s.service, false); clearComposingSafely(s); synchronized (SESSION_LOCK) { if (currentSession == s) currentSession = null; }
    }

    private static void clearComposingSafely(ActiveSession s) {
        if (s == null || !s.wrotePartialComposing) return;
        if (s.service != null) try {
            if (s.startInfo != null) { EditorInfo live = s.service.getCurrentInputEditorInfo(); if (!RamblerByokCleanupEngine.isSameEditorField(s.startInfo, live) || RamblerTextPipeline.isSensitiveOrIncognitoField(live)) return; }
            clearComposingBatch(s, s.service.getCurrentInputConnection());
        } catch (Throwable err) { Log.w(TAG, "Failed to clear composing text safely", err); }
        s.wrotePartialComposing = false; s.lastAppliedPartialText = "";
    }

    private static void surfacePromptBannerOnMain(InputMethodService s, String msg, String lbl, Runnable act) {
        setKeepScreenOnMain(s, false);
        if (RamblerVoiceOrbRuntime.isFloatingModeActive()) { HEADER_HOST.detach(); RamblerVoiceOrbRuntime.onVoiceStop(); RamblerVoiceOrbRuntime.showCommandFeedbackPill(msg, lbl, act); }
        else if (s != null) HEADER_HOST.showBanner(s, msg, lbl, act, createHeaderListener(s));
    }

    private static void showSensitiveFieldNotice(Context appCtx) {
        String msg = "Offline voice disabled in password/incognito fields";
        if (RamblerVoiceOrbRuntime.isFloatingModeActive()) { HEADER_HOST.detach(); RamblerVoiceOrbRuntime.onVoiceStop(); RamblerVoiceOrbRuntime.showCommandFeedbackPill(msg, null); }
        else try { Toast.makeText(appCtx, msg, Toast.LENGTH_SHORT).show(); } catch (Throwable ignored) {}
    }

    private static void dismissUiOnMain() { HEADER_HOST.detach(); if (RamblerVoiceOrbRuntime.isFloatingModeActive()) RamblerVoiceOrbRuntime.onVoiceStop(); }

    private static RamblerOfflineHeaderBarHost.Listener createHeaderListener(InputMethodService svc) {
        return new RamblerOfflineHeaderBarHost.Listener() {
            @Override public void onCancelClicked() { cancelActive(); }
            @Override public void onStopClicked() { finishActive(); }
            @Override public void onMenuClicked() { HexInlineMenuView.show(svc, HEADER_HOST::refreshFromSettings); }
            @Override public void onTranslateChipClicked() { RamblerVoiceTranslateSheet.show(svc); }
        };
    }

    static void muteStartCueBleed(short[] chunk, int off, int read, int streamOff, int muteSamples) {
        if (chunk == null || read <= 0 || muteSamples <= 0 || streamOff >= muteSamples) return;
        for (int i = 0, n = Math.min(Math.min(off + read, chunk.length) - off, muteSamples - streamOff); i < n; i++) chunk[off + i] = 0;
    }

    static String resolveEffectiveEngine(HexOfflineSettings.Snapshot cfg, String effectiveLang) {
        if (cfg == null) return HexOfflineSettings.ENGINE_AUTO;
        String eng = HexOfflineSettings.normalizeEngine(cfg.engine);
        if (HexOfflineSettings.ENGINE_AUTO.equals(eng)) return HexOfflineSettings.ENGINE_AUTO;
        if (HexOfflineSettings.LANG_AUTO.equals(HexOfflineSettings.normalizeLanguage(cfg.language))) {
            String normLang = HexOfflineSettings.normalizeLanguage(effectiveLang);
            boolean isEn = "en".equals(normLang) || normLang.startsWith("en-");
            boolean isBn = "bn".equals(normLang) || normLang.startsWith("bn-");
            if (HexOfflineSettings.ENGINE_PARAKEET_TDT.equals(eng) && !isEn && !HexOfflineSettings.LANG_AUTO.equals(normLang))
                return HexOfflineSettings.ENGINE_AUTO;
            if ((HexOfflineSettings.ENGINE_ZIPFORMER_BN.equals(eng) || HexOfflineSettings.ENGINE_SHOBDO_BANGLA.equals(eng))
                    && !isBn && !HexOfflineSettings.LANG_AUTO.equals(normLang))
                return HexOfflineSettings.ENGINE_AUTO;
        }
        return eng;
    }

    static String resolveEffectiveLanguage(Context appCtx, HexOfflineSettings.Snapshot cfg) {
        if (cfg == null) return HexOfflineSettings.LANG_AUTO;
        String c = cfg.language; if (c != null && !c.trim().isEmpty() && !HexOfflineSettings.LANG_AUTO.equalsIgnoreCase(c.trim())) return HexOfflineSettings.normalizeLanguage(c);
        if (appCtx == null) return HexOfflineSettings.LANG_AUTO;
        try {
            RamblerVoiceOrbLanguageBridge.LanguageOption opt = RamblerVoiceOrbLanguageBridge.getActiveLanguage(appCtx);
            if (opt != null) {
                RamblerVoiceOrbLanguageBridge.syncScriptFix(opt);
                int k = GboardRamblerScriptFix.classifyActiveKeyboard(opt.languageTag, opt.layoutId);
                if (k == 1 || k == 2) return "bn";
                if (k == 3) {
                    String tag = opt.languageTag == null ? "" : opt.languageTag.trim().toLowerCase(Locale.ROOT).replace('_', '-');
                    if (tag.isEmpty() || tag.startsWith("en") || tag.startsWith("bn-xa")) return "en";
                    int dash = tag.indexOf('-');
                    return HexOfflineSettings.normalizeLanguage(dash > 0 ? tag.substring(0, dash) : tag);
                }
            }
        } catch (Throwable ignored) {}
        if (GboardRamblerScriptFix.hasExplicitActiveKeyboard()) {
            int l3 = GboardRamblerScriptFix.currentLayout3();
            if (l3 == 1 || l3 == 2) return "bn";
            if (l3 == 3) return "en";
        }
        try {
            if (appCtx.getSystemService(Context.INPUT_METHOD_SERVICE) instanceof InputMethodManager imm) {
                InputMethodSubtype st = imm.getCurrentInputMethodSubtype();
                if (st != null) { String tag = st.getLanguageTag(), h = classifyHintFromTag((tag == null || tag.trim().isEmpty()) ? st.getLocale() : tag); if (h != null) return h; }
            }
        } catch (Throwable ignored) {}
        return HexOfflineSettings.LANG_AUTO;
    }

    private static String classifyHintFromTag(String rawTag) {
        if (rawTag == null || rawTag.trim().isEmpty()) return null;
        String tag = rawTag.trim().toLowerCase(Locale.ROOT).replace('_', '-');
        if (tag.startsWith("bn")) return "bn";
        if (tag.startsWith("en")) {
            if (GboardRamblerScriptFix.hasExplicitActiveKeyboard()) {
                int l3 = GboardRamblerScriptFix.currentLayout3();
                return l3 == 1 ? "bn" : (l3 == 2 ? HexOfflineSettings.LANG_AUTO : "en");
            }
            return "en";
        }
        int dash = tag.indexOf('-'); String base = dash > 0 ? tag.substring(0, dash) : tag;
        return base.isEmpty() ? null : HexOfflineSettings.normalizeLanguage(base);
    }

    private static boolean shouldRunBanglaScriptFix(Context appCtx, String lang, String raw) {
        if (appCtx == null || raw == null || raw.isEmpty() || !GboardRamblerScriptFixSettings.isEnabled(appCtx)) return false;
        return "bn".equals(lang) || (HexOfflineSettings.LANG_AUTO.equals(lang) && GboardRamblerScriptFix.currentLayout3() != 3)
                || HexSpokenText.containsBengali(raw);
    }

    static AudioRoutingLease acquireAudioFocusAndBt(Context appCtx) {
        AudioManager am = (appCtx != null && appCtx.getSystemService(Context.AUDIO_SERVICE) instanceof AudioManager m) ? m : null;
        if (am == null) return new AudioRoutingLease(null, null, false, false);
        AudioFocusRequest granted = null;
        try {
            RamblerBluetoothAudioRuntime.onAudioFocusRequested();
            AudioFocusRequest req = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE)
                    .setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build())
                    .setOnAudioFocusChangeListener(fc -> {}).build();
            if (am.requestAudioFocus(req) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED) granted = req;
        } catch (Throwable ignored) {}
        boolean usedComm = false, sco = false;
        try {
            String btMode = RamblerEnhancementsSettings.readBluetoothAudioMode(appCtx);
            if ((RamblerEnhancementsSettings.BLUETOOTH_AUDIO_MODE_EARBUDS_FAST.equals(btMode) || RamblerEnhancementsSettings.BLUETOOTH_AUDIO_MODE_STOCK.equals(btMode))
                    && (hasBtDevice(am, AudioManager.GET_DEVICES_INPUTS) || hasBtDevice(am, AudioManager.GET_DEVICES_OUTPUTS))) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) usedComm = Api31CommDeviceHelper.routeBluetooth(am);
                if (!usedComm && am.isBluetoothScoAvailableOffCall() && !am.isBluetoothScoOn()) { am.startBluetoothSco(); am.setBluetoothScoOn(true); sco = true; }
            }
        } catch (Throwable ignored) {}
        return new AudioRoutingLease(am, granted, usedComm, sco);
    }

    private static boolean hasBtDevice(AudioManager am, int flags) {
        try { AudioDeviceInfo[] devs = am.getDevices(flags); if (devs != null) for (AudioDeviceInfo d : devs) if (d != null && RamblerBluetoothAudioRuntime.isBluetoothAudioDevice(d.getType())) return true; }
        catch (Throwable ignored) {}
        return false;
    }

    private static void setKeepScreenOnMain(InputMethodService s, boolean keepOn) {
        if (s == null) return;
        try { Dialog d = s.getWindow(); Window w = d != null ? d.getWindow() : null; if (w != null) { if (keepOn) w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON); else w.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON); } }
        catch (Throwable ignored) {}
    }

    private static void launchOfflineStudio(Context appCtx, boolean reqMic) {
        if (appCtx == null) return;
        Intent i = new Intent(appCtx, RamblerEnhancementsActivity.class)
                .putExtra(RamblerEnhancementsActivity.EXTRA_SECTION, RamblerEnhancementsActivity.SECTION_OFFLINE_VOICE)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        if (reqMic) i.putExtra(RamblerEnhancementsActivity.EXTRA_REQUEST_MIC_PERMISSION, true);
        try { appCtx.startActivity(i); } catch (Throwable err) { Log.w(TAG, "Failed to launch Offline Voice Studio", err); }
    }

    private static void playOfflineCue(Context appCtx, RamblerDictationSounds.Cue cue) {
        if (appCtx == null || cue == null) return;
        try { if (RamblerDictationSounds.shouldPlayLiveCue(appCtx)) RamblerDictationSounds.previewCue(appCtx, RamblerEnhancementsSettings.readDictationSoundsStyle(appCtx), RamblerEnhancementsSettings.readDictationSoundsVolume(appCtx), cue); }
        catch (Throwable err) { Log.w(TAG, "Failed to play offline dictation sound cue", err); }
    }

    private static String compactMissingModelPrompt(String msg) {
        String t = msg == null ? "" : msg.trim();
        return t.isEmpty() ? "Offline model needed" : (t.toLowerCase(Locale.US).contains("native runtime") ? "Native runtime missing" : (t.length() <= 44 ? t : "Offline model needed"));
    }

    private static boolean hasThrowableMessageMatch(Throwable err, boolean checkSec, String a, String b, boolean both) {
        for (Throwable c = err; c != null; c = c.getCause()) {
            if (checkSec && c instanceof SecurityException) return true;
            String m = c.getMessage();
            if (m != null) { String l = m.toLowerCase(Locale.US); if (both ? (l.contains(a) && l.contains(b)) : (l.contains(a) || (b != null && l.contains(b)))) return true; }
        }
        return false;
    }
    private static boolean isPermissionFailure(Throwable err) { return hasThrowableMessageMatch(err, true, "record_audio", "permission", false); }
    private static boolean isMissingModelFailure(Throwable err) {
        return hasThrowableMessageMatch(err, false, "not installed", null, false) || hasThrowableMessageMatch(err, false, "model", "download", true);
    }
    private static boolean isNativeRuntimeFailure(Throwable err) {
        for (Throwable c = err; c != null; c = c.getCause()) {
            if (c instanceof UnsatisfiedLinkError) return true;
            if (c.getClass().getName().toLowerCase(Locale.US).contains("unsatisfiedlinkerror")) return true;
            String m = c.getMessage();
            if (m != null) {
                String l = m.toLowerCase(Locale.US);
                if (l.contains("native runtime") || l.contains("unsatisfiedlinkerror") || l.contains("hexspeech")
                        || l.contains("dlopen") || l.contains("libonnxruntime") || l.contains("libsherpa")) return true;
            }
        }
        return false;
    }

    private static void runOnMain(Runnable action) {
        if (action == null) return; Looper ml = Looper.getMainLooper(); if (ml != null && Looper.myLooper() == ml) action.run(); else MAIN.post(action);
    }
}
