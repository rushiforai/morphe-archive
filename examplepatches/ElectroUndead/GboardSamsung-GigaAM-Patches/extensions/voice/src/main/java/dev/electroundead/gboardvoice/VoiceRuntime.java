package dev.electroundead.gboardvoice;

import android.Manifest;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.inputmethodservice.InputMethodService;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputConnection;
import android.widget.Toast;

import java.io.File;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

public final class VoiceRuntime {
    private static final String TAG = "GboardVoice";
    private static final int SAMPLE_RATE = 16000;
    private static final int MAX_RECORD_SECONDS = 300; // 5 min safety cap
    private static final long STREAM_PARTIAL_INTERVAL_MS = 1200L;
    private static final long STREAM_MAX_PARTIAL_INTERVAL_MS = 3500L;
    private static final int STREAM_MIN_NEW_SAMPLES = SAMPLE_RATE / 2; // 0.5 s
    private static final double STREAM_SPEECH_RMS_THRESHOLD = 220.0;

    private static volatile Context sAppContext;
    private static volatile WeakReference<InputMethodService> sImsRef = new WeakReference<>(null);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "gboard-voice-worker");
        t.setDaemon(true);
        return t;
    });

    private static final AtomicBoolean sRecording = new AtomicBoolean(false);
    private static final AtomicBoolean sPaused = new AtomicBoolean(false);
    private static final AtomicBoolean sDiscard = new AtomicBoolean(false);
    private static final AtomicLong sSessionSeq = new AtomicLong(0L);
    private static final AtomicBoolean sSmartDictationIntercept = new AtomicBoolean(false);
    private static final AtomicBoolean sPreloadQueued = new AtomicBoolean(false);
    private static volatile Thread sRecordThread;
    private static volatile long sRecordStartedAt;
    private static volatile long sElapsedMs = 0L;
    private static volatile String sLastCommittedText = "";
    private static volatile long sLastCommitAt = 0L;
    private static volatile String sStopReason = "unknown";
    private static StreamingTranscriptBuffer sWorkerStreamBuffer; // WORKER thread only
    private static long sWorkerStreamSessionId = -1L; // WORKER thread only

    private VoiceRuntime() {}

    public static void seedAppContext(Context ctx) {
        if (ctx != null && sAppContext == null) {
            sAppContext = ctx.getApplicationContext();
        }
    }

    public static Context getAppContext() {
        InputMethodService ims = sImsRef.get();
        if (ims != null) {
            seedAppContext(ims);
            return ims.getApplicationContext();
        }
        return sAppContext;
    }

    public static InputMethodService getActiveIms() {
        return sImsRef.get();
    }

    public static boolean isRecording() {
        return sRecording.get();
    }

    public static boolean isPaused() {
        return sPaused.get();
    }

    // ---- Bytecode hook entry points ----

    public static void onInputViewStarted(Object imsObj) {
        if (imsObj instanceof InputMethodService) {
            InputMethodService ims = (InputMethodService) imsObj;
            sImsRef = new WeakReference<>(ims);
            seedAppContext(ims);
            preloadModelIfNeeded(ims.getApplicationContext());
        }
    }

    private static void preloadModelIfNeeded(Context ctx) {
        if (ctx == null || sRecording.get()) return;
        if (!VoiceSettings.PROVIDER_GIGAAM_DEV.equals(VoiceSettings.getProvider(ctx))) return;
        final File model = VoiceModelManager.resolveActiveModelFile(ctx);
        if (model == null) return;
        final int threads = VoiceSettings.getThreads(ctx);
        if (TranscribeNative.isModelLoaded(model, threads)) return;
        if (!sPreloadQueued.compareAndSet(false, true)) return;
        WORKER.execute(() -> {
            try {
                if (!TranscribeNative.isModelLoaded(model, threads)) {
                    TranscribeNative.preload(model, threads);
                }
            } catch (Throwable t) {
                Log.w(TAG, "Model preload failed", t);
            } finally {
                sPreloadQueued.set(false);
            }
        });
    }

    public static void onInputWindowHidden() {
        if (sRecording.get()) {
            // Keyboard hidden by app (e.g. scrolling chat in Telegram):
            // finalize and keep the spoken text instead of discarding it.
            // Explicit Collapse (⌄) and Cancel buttons already stop with discard=true before hiding.
            stopAndTranscribe(false, "window_hidden");
        }
    }

    public static boolean onStartRecognition(Object p1, Object p2, Object p3) {
        Context ctx = getAppContext();
        if (ctx == null || !VoiceSettings.isInterceptEnabled(ctx)) {
            return false;
        }
        toggleOrStart(ctx, false);
        return true;
    }

    public static void onStopRecognition() {
        if (sRecording.get()) {
            stopAndTranscribe(false, "stop_recognition");
        }
    }

    /** Handles the Gboard mic button directly, bypassing stock Smart Dictation. */
    public static boolean onVoiceButtonPressed() {
        Context ctx = getAppContext();
        if (ctx == null || !VoiceSettings.isInterceptEnabled(ctx)) {
            return false;
        }
        if (sRecording.get()) {
            stopAndTranscribe(false, "voice_button");
        } else {
            startRecording(ctx);
        }
        return true;
    }

    public static void togglePauseFromOverlay() {
        if (!sRecording.get()) return;
        boolean nowPaused = !sPaused.get();
        sPaused.set(nowPaused);
        InputMethodService ims = sImsRef.get();
        if (ims != null) {
            VoiceDictationOverlay.setPaused(ims, nowPaused, sElapsedMs);
        }
    }

    public static void stopDictationFromOverlay() {
        InputMethodService ims = sImsRef.get();
        if (sRecording.get()) {
            if (ims != null) VoiceDictationOverlay.setStatus(ims, "Распознаю…");
            stopAndTranscribe(false, "overlay_done");
        } else if (ims != null) {
            VoiceDictationOverlay.setStatus(ims, "Распознаю…");
        }
    }

    public static void cancelDictationFromOverlay() {
        InputMethodService ims = sImsRef.get();
        stopAndTranscribe(true, "overlay_cancel");
        if (ims != null) VoiceDictationOverlay.dismiss(ims);
    }

    public static boolean onSmartDictationStart(Object dictation) {
        Context ctx = getAppContext();
        if (ctx == null || !VoiceSettings.isInterceptEnabled(ctx)) {
            sSmartDictationIntercept.set(false);
            return false;
        }
        sSmartDictationIntercept.set(true);
        toggleOrStart(ctx, false);
        return true;
    }

    public static void onSmartDictationStop(Object dictation) {
        sSmartDictationIntercept.set(false);
        // Do not let Gboard's internal Smart Dictation idle/failsafe timers abort an active
        // GigaAM overlay recording; explicit Done/Cancel, mic toggle, spacebar release, or
        // hiding the keyboard will stop the session cleanly.
        if (sRecording.get()) {
            Log.i(TAG, "Ignoring stock smart_dictation_stop while GigaAM recording is active");
        }
    }

    public static boolean isSmartDictationActive() {
        Context ctx = getAppContext();
        if (ctx == null || !VoiceSettings.isInterceptEnabled(ctx)) {
            return true; // let stock Smart Dictation run
        }
        return !sSmartDictationIntercept.get();
    }

    // Gboard binds collapse_keyboard to this shared header slot in voice mode.
    private static boolean hitsVoiceCollapse(View view, MotionEvent event) {
        if (view == null) return false;
        int id = view.getResources().getIdentifier("key_pos_header_end_extra_key", "id",
                view.getContext().getPackageName());
        View key = id == 0 ? null : view.getRootView().findViewById(id);
        if (key == null || !key.isShown() || !key.isEnabled()) return false;
        int[] xy = new int[2];
        key.getLocationOnScreen(xy);
        float x = event.getRawX() - xy[0], y = event.getRawY() - xy[1];
        return x >= 0 && x < key.getWidth() && y >= 0 && y < key.getHeight();
    }

    private static final android.os.Handler sGigaTileHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private static volatile boolean sGigaTileLongPressConsumed = false;
    private static volatile boolean sGigaTileTracking = false;
    private static volatile boolean sGigaTileDispatchingCancel = false;
    private static float sGigaTileDownX = 0f;
    private static float sGigaTileDownY = 0f;
    private static java.lang.ref.WeakReference<View> sGigaTileHostRef = new java.lang.ref.WeakReference<>(null);
    private static final Runnable sGigaTileLongPressTask = () -> {
        if (!sGigaTileTracking) return;
        sGigaTileTracking = false;
        sGigaTileLongPressConsumed = true;
        View host = sGigaTileHostRef.get();
        if (host != null) {
            try {
                host.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
                long now = android.os.SystemClock.uptimeMillis();
                MotionEvent cancel = MotionEvent.obtain(now, now, MotionEvent.ACTION_CANCEL, sGigaTileDownX, sGigaTileDownY, 0);
                sGigaTileDispatchingCancel = true;
                try {
                    host.dispatchTouchEvent(cancel);
                } finally {
                    sGigaTileDispatchingCancel = false;
                    cancel.recycle();
                }
            } catch (Throwable ignored) {}
            openQuickMenu(host.getContext());
        }
    };

    private static void openQuickMenu(Context ctx) {
        if (ctx == null) return;
        try {
            android.content.Intent intent = new android.content.Intent(ctx, VoiceSettingsActivity.class);
            intent.putExtra("quick_menu", true);
            intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(intent);
        } catch (Throwable ignored) {}
    }

    private static boolean hitsGigaTile(View root, MotionEvent event) {
        if (root == null || event == null) return false;
        int[] rootLoc = new int[2];
        root.getLocationOnScreen(rootLoc);
        float rx = rootLoc[0] + event.getX();
        float ry = rootLoc[1] + event.getY();
        return findGigaTileAt(root, rx, ry);
    }

    private static boolean findGigaTileAt(View v, float rx, float ry) {
        if (v == null || v.getVisibility() != View.VISIBLE) return false;
        int[] loc = new int[2];
        v.getLocationOnScreen(loc);
        if (rx < loc[0] || rx > loc[0] + v.getWidth() || ry < loc[1] || ry > loc[1] + v.getHeight()) {
            return false;
        }
        CharSequence cd = v.getContentDescription();
        if (cd != null && "GigaAM".contentEquals(cd)) return true;
        if (v instanceof android.widget.TextView tv) {
            CharSequence t = tv.getText();
            if (t != null && "GigaAM".contentEquals(t)) return true;
        }
        if (v instanceof android.view.ViewGroup vg) {
            for (int i = vg.getChildCount() - 1; i >= 0; i--) {
                if (findGigaTileAt(vg.getChildAt(i), rx, ry)) return true;
            }
        }
        return false;
    }

    public static boolean onSoftKeyboardTouch(View view, MotionEvent event) {
        if (view != null) seedAppContext(view.getContext());
        if (sGigaTileDispatchingCancel) return false;
        if (sRecording.get() && event != null && event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            InputMethodService ims = sImsRef.get();
            if (ims != null && hitsVoiceCollapse(view, event)) {
                stopAndTranscribe(true, "voice_header_collapse");
                ims.requestHideSelf(0);
                return true;
            }
            if (System.currentTimeMillis() - sRecordStartedAt > 350L) {
                stopAndTranscribe(false, "keyboard_touch");
                return true;
            }
        }
        if (!sRecording.get() && view != null && event != null) {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                sGigaTileLongPressConsumed = false;
                sGigaTileHandler.removeCallbacks(sGigaTileLongPressTask);
                if (hitsGigaTile(view, event)) {
                    sGigaTileTracking = true;
                    sGigaTileDownX = event.getX();
                    sGigaTileDownY = event.getY();
                    sGigaTileHostRef = new java.lang.ref.WeakReference<>(view);
                    sGigaTileHandler.postDelayed(sGigaTileLongPressTask, 500L);
                } else {
                    sGigaTileTracking = false;
                }
            } else if (action == MotionEvent.ACTION_MOVE && sGigaTileTracking) {
                int slop = android.view.ViewConfiguration.get(view.getContext()).getScaledTouchSlop();
                float dx = event.getX() - sGigaTileDownX;
                float dy = event.getY() - sGigaTileDownY;
                if (dx * dx + dy * dy > slop * slop) {
                    sGigaTileTracking = false;
                    sGigaTileHandler.removeCallbacks(sGigaTileLongPressTask);
                }
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                sGigaTileTracking = false;
                sGigaTileHandler.removeCallbacks(sGigaTileLongPressTask);
                if (sGigaTileLongPressConsumed) {
                    sGigaTileLongPressConsumed = false;
                    return true;
                }
            }
        }
        return false;
    }

    // ---- Public triggers (spacebar / test) ----

    public static void startFromSpacebar(Context ctx) {
        seedAppContext(ctx);
        if (!sRecording.get()) {
            startRecording(ctx, true);
        }
    }

    public static void stopFromSpacebar() {
        if (sRecording.get()) {
            InputMethodService ims = sImsRef.get();
            if (ims != null) VoiceDictationOverlay.setStatus(ims, "Распознаю…");
            stopAndTranscribe(false, "spacebar_release");
        }
    }

    public static void toggleOrStart(Context ctx, boolean forceStart) {
        seedAppContext(ctx);
        if (sRecording.get()) {
            if (!forceStart) stopAndTranscribe(false, "toggle");
            return;
        }
        startRecording(ctx);
    }

    private static void startRecording(Context ctx) {
        startRecording(ctx, false);
    }

    private static void startRecording(Context ctx, boolean pushToTalk) {
        if (ctx.checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            toast(ctx, "Нужен доступ к микрофону");
            launchSetup(ctx);
            return;
        }
        String provider = VoiceSettings.getProvider(ctx);
        if (VoiceSettings.PROVIDER_GIGAAM_DEV.equals(provider)) {
            File model = VoiceModelManager.resolveActiveModelFile(ctx);
            if (model == null) {
                toast(ctx, "Модель GigaAM-Dev не скачана. Откройте настройки GigaAM-Dev.");
                openSettings(ctx);
                return;
            }
        } else if (VoiceSettings.PROVIDER_ELEVENLABS.equals(provider) && VoiceSettings.getElevenLabsKey(ctx).isEmpty()) {
            toast(ctx, "Укажите API-ключ ElevenLabs в настройках");
            openSettings(ctx);
            return;
        } else if (VoiceSettings.PROVIDER_DEEPGRAM.equals(provider) && VoiceSettings.getDeepgramKey(ctx).isEmpty()) {
            toast(ctx, "Укажите API-ключ Deepgram в настройках");
            openSettings(ctx);
            return;
        } else if (VoiceSettings.PROVIDER_GROQ.equals(provider) && VoiceSettings.getGroqKey(ctx).isEmpty()) {
            toast(ctx, "Укажите API-ключ Groq в настройках");
            openSettings(ctx);
            return;
        }

        if (!sRecording.compareAndSet(false, true)) return;
        sDiscard.set(false);
        sPaused.set(false);
        sElapsedMs = 0L;
        sStopReason = "max_duration";
        final boolean streamMode = VoiceSettings.isStreamMode(ctx);
        final boolean localStreamSupported = streamMode && VoiceSettings.PROVIDER_GIGAAM_DEV.equals(provider);
        final long sessionId = sSessionSeq.incrementAndGet();
        sRecordStartedAt = System.currentTimeMillis();
        Log.i(TAG, "[s=" + sessionId + "] start mode=" + (streamMode ? "stream" : "modal")
                + " ptt=" + pushToTalk
                + " localStream=" + localStreamSupported + " provider=" + provider);
        final InputMethodService activeIms = sImsRef.get();
        if (activeIms != null) {
            VoiceDictationOverlay.show(activeIms, streamMode, localStreamSupported, pushToTalk);
        } else {
            toast(ctx, "Слушаю… (нажмите ещё раз для вставки)");
        }

        final Context appCtx = ctx.getApplicationContext();
        Thread t = new Thread(() -> recordLoop(appCtx, sessionId, localStreamSupported), "gboard-voice-rec");
        sRecordThread = t;
        t.start();
    }

    private static void stopAndTranscribe(boolean discard, String reason) {
        sStopReason = reason == null ? "unknown" : reason;
        if (discard) {
            sDiscard.set(true);
            sSessionSeq.incrementAndGet();
        }
        sPaused.set(false);
        sRecording.set(false);
        if (discard) {
            InputMethodService ims = sImsRef.get();
            if (ims != null) VoiceDictationOverlay.dismiss(ims);
        }
    }

    private static AudioRecord openRecorder(int bufSize) {
        AudioRecord recorder = new AudioRecord(
                MediaRecorder.AudioSource.VOICE_RECOGNITION,
                SAMPLE_RATE,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                bufSize);
        if (recorder.getState() != AudioRecord.STATE_INITIALIZED) {
            try { recorder.release(); } catch (Throwable ignored) {}
            throw new IllegalStateException("AudioRecord не инициализирован");
        }
        try {
            recorder.startRecording();
        } catch (Throwable t) {
            try { recorder.release(); } catch (Throwable ignored) {}
            throw t;
        }
        return recorder;
    }

    private static void releaseRecorder(AudioRecord recorder) {
        if (recorder == null) return;
        try { recorder.stop(); } catch (Throwable ignored) {}
        try { recorder.release(); } catch (Throwable ignored) {}
    }

    private static void recordLoop(Context ctx, long sessionId, boolean localStreamEnabled) {
        int minBuf = AudioRecord.getMinBufferSize(
                SAMPLE_RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);
        int bufSize = Math.max(minBuf * 2, SAMPLE_RATE / 2);
        AudioRecord recorder = null;
        List<short[]> chunks = new ArrayList<>();
        int totalSamples = 0;
        int maxSamples = SAMPLE_RATE * MAX_RECORD_SECONDS;
        double peakRms = 0.0;
        boolean speechSeen = false;
        long lastPartialAt = 0L;
        int lastPartialSamples = 0;
        final AtomicBoolean partialQueued = new AtomicBoolean(false);
        final AtomicLong adaptiveIntervalMs = new AtomicLong(STREAM_PARTIAL_INTERVAL_MS);

        try {
            short[] buf = new short[2048];
            InputMethodService overlayIms = sImsRef.get();
            long elapsedMs = 0L;
            long lastTickAt = SystemClock.elapsedRealtime();
            long lastLevelAt = 0L;
            while (sRecording.get() && totalSamples < maxSamples) {
                if (sPaused.get()) {
                    releaseRecorder(recorder);
                    recorder = null;
                    while (sRecording.get() && sPaused.get() && totalSamples < maxSamples) {
                        try {
                            Thread.sleep(25L);
                        } catch (InterruptedException ignored) {
                            break;
                        }
                    }
                    lastTickAt = SystemClock.elapsedRealtime();
                    continue;
                }
                if (recorder == null) {
                    recorder = openRecorder(bufSize);
                    lastTickAt = SystemClock.elapsedRealtime();
                }
                int read = recorder.read(buf, 0, buf.length);
                long now = SystemClock.elapsedRealtime();
                if (read > 0) {
                    elapsedMs += now - lastTickAt;
                    lastTickAt = now;
                    sElapsedMs = elapsedMs;
                    short[] copy = new short[read];
                    System.arraycopy(buf, 0, copy, 0, read);
                    chunks.add(copy);
                    totalSamples += read;

                    double sumSquares = 0.0;
                    for (short s : copy) sumSquares += (double) s * (double) s;
                    double rms = Math.sqrt(sumSquares / read);
                    if (rms > peakRms) peakRms = rms;
                    if (rms >= STREAM_SPEECH_RMS_THRESHOLD) speechSeen = true;

                    if (overlayIms != null && now - lastLevelAt >= 100L) {
                        lastLevelAt = now;
                        int level = (int) Math.min(100L, Math.round(rms / 8.0));
                        VoiceDictationOverlay.updateLevel(overlayIms, level, elapsedMs);
                    }

                    if (localStreamEnabled
                            && speechSeen
                            && !partialQueued.get()
                            && totalSamples - lastPartialSamples >= STREAM_MIN_NEW_SAMPLES
                            && now - lastPartialAt >= adaptiveIntervalMs.get()) {
                        lastPartialAt = now;
                        lastPartialSamples = totalSamples;
                        final float[] snapshot = flattenPcm(chunks, totalSamples);
                        partialQueued.set(true);
                        WORKER.execute(() -> {
                            File modelFile = VoiceModelManager.resolveActiveModelFile(ctx);
                            int threads = VoiceSettings.getThreads(ctx);
                            boolean wasModelWarm = modelFile != null && TranscribeNative.isModelLoaded(modelFile, threads);
                            long pt0 = SystemClock.elapsedRealtime();
                            try {
                                if (!sRecording.get() || sDiscard.get() || sSessionSeq.get() != sessionId) {
                                    return;
                                }
                                StreamingTranscriptBuffer streamBuf = getOrCreateStreamBuffer(sessionId);
                                String preview = streamBuf.decodeFull(
                                        snapshot,
                                        snapshot.length,
                                        slice -> transcribeWithGigaAmLocal(ctx, slice),
                                        (idx, from, to, rawChars, totalChars, ms) -> Log.i(
                                                TAG,
                                                "[s=" + sessionId + "] chunk#" + idx
                                                        + " [" + formatSec(from) + ".." + formatSec(to) + "s]"
                                                        + " rawChars=" + rawChars + " totalChars=" + totalChars
                                                        + " ms=" + ms));
                                if (sRecording.get() && !sDiscard.get() && sSessionSeq.get() == sessionId) {
                                    InputMethodService ims = sImsRef.get();
                                    if (ims != null && preview != null && !preview.isEmpty()) {
                                        VoiceDictationOverlay.updateTranscript(ims, preview);
                                    }
                                }
                            } catch (Throwable t) {
                                Log.w(TAG, "[s=" + sessionId + "] stream partial failed ("
                                        + formatSec(snapshot.length) + "s)", t);
                            } finally {
                                if (wasModelWarm) {
                                    long spent = SystemClock.elapsedRealtime() - pt0;
                                    long next = Math.max(STREAM_PARTIAL_INTERVAL_MS,
                                            Math.min(STREAM_MAX_PARTIAL_INTERVAL_MS, (spent * 3L) / 2L));
                                    adaptiveIntervalMs.set(next);
                                } else {
                                    adaptiveIntervalMs.set(STREAM_PARTIAL_INTERVAL_MS);
                                }
                                partialQueued.set(false);
                            }
                        });
                    }
                } else {
                    lastTickAt = now;
                }
            }
        } catch (Throwable t) {
            Log.e(TAG, "[s=" + sessionId + "] Recording failed", t);
            toast(ctx, "Ошибка записи: " + t.getMessage());
            sRecording.set(false);
            InputMethodService ims = sImsRef.get();
            if (ims != null) VoiceDictationOverlay.dismiss(ims);
            return;
        } finally {
            sRecording.set(false);
            sPaused.set(false);
            releaseRecorder(recorder);
        }

        final String stopReason = sStopReason;
        final double sessionPeakRms = peakRms;
        if (sDiscard.get() || sSessionSeq.get() != sessionId || totalSamples < SAMPLE_RATE / 5) {
            Log.i(TAG, "[s=" + sessionId + "] aborted reason=" + stopReason
                    + " discard=" + sDiscard.get() + " dur=" + formatSec(totalSamples)
                    + "s peakRms=" + Math.round(sessionPeakRms));
            if (!sDiscard.get() && sSessionSeq.get() == sessionId) {
                toast(ctx, "Речь не распознана");
                InputMethodService ims = sImsRef.get();
                if (ims != null) VoiceDictationOverlay.dismiss(ims);
            }
            return;
        }

        final float[] finalPcm = flattenPcm(chunks, totalSamples);
        WORKER.execute(() -> {
            try {
                if (sDiscard.get() || sSessionSeq.get() != sessionId) return;
                long t0 = System.currentTimeMillis();
                String rawText;
                int chunkCount = 0;
                if (localStreamEnabled) {
                    StreamingTranscriptBuffer streamBuf = getOrCreateStreamBuffer(sessionId);
                    rawText = streamBuf.decodeFull(
                            finalPcm,
                            finalPcm.length,
                            slice -> transcribeWithGigaAmLocal(ctx, slice),
                            (idx, from, to, rawChars, totalChars, ms) -> Log.i(
                                    TAG,
                                    "[s=" + sessionId + "] chunk#" + idx
                                            + " [" + formatSec(from) + ".." + formatSec(to) + "s]"
                                            + " rawChars=" + rawChars + " totalChars=" + totalChars
                                            + " ms=" + ms));
                    chunkCount = streamBuf.getChunkCount();
                    clearStreamBuffer(sessionId);
                } else {
                    rawText = transcribeWithConfiguredProvider(ctx, finalPcm);
                }
                String text = deduplicatePhrase(rawText);
                long ms = System.currentTimeMillis() - t0;
                Log.i(TAG, "[s=" + sessionId + "] final mode=" + (localStreamEnabled ? "stream" : "modal")
                        + " reason=" + stopReason
                        + " dur=" + formatSec(finalPcm.length) + "s"
                        + " peakRms=" + Math.round(sessionPeakRms)
                        + " chunks=" + chunkCount
                        + " rawChars=" + (rawText == null ? 0 : rawText.length())
                        + " outChars=" + text.length()
                        + " ms=" + ms);
                if (sDiscard.get() || sSessionSeq.get() != sessionId) return;
                if (!text.isEmpty()) {
                    commitTextToEditor(sessionId, text);
                } else {
                    toast(ctx, "Речь не распознана");
                    InputMethodService ims = sImsRef.get();
                    if (ims != null) VoiceDictationOverlay.dismiss(ims);
                }
            } catch (Throwable t) {
                Log.e(TAG, "[s=" + sessionId + "] Transcription failed", t);
                toast(ctx, "Ошибка распознавания: " + t.getMessage());
                InputMethodService ims = sImsRef.get();
                if (ims != null) VoiceDictationOverlay.dismiss(ims);
            }
        });
    }

    private static float[] flattenPcm(List<short[]> chunks, int totalSamples) {
        float[] pcm = new float[totalSamples];
        int pos = 0;
        for (short[] c : chunks) {
            for (short s : c) {
                pcm[pos++] = s / 32768.0f;
            }
        }
        return pcm;
    }

    private static StreamingTranscriptBuffer getOrCreateStreamBuffer(long sessionId) {
        if (sWorkerStreamBuffer == null || sWorkerStreamSessionId != sessionId) {
            sWorkerStreamBuffer = new StreamingTranscriptBuffer();
            sWorkerStreamSessionId = sessionId;
        }
        return sWorkerStreamBuffer;
    }

    private static void clearStreamBuffer(long sessionId) {
        if (sWorkerStreamSessionId == sessionId) {
            sWorkerStreamBuffer = null;
            sWorkerStreamSessionId = -1L;
        }
    }

    private static String transcribeWithGigaAmLocal(Context ctx, float[] pcm) {
        File model = VoiceModelManager.resolveActiveModelFile(ctx);
        if (model == null) {
            throw new IllegalStateException("Модель GigaAM-Dev не скачана");
        }
        return TranscribeNative.transcribe(model, pcm, VoiceSettings.getLanguage(ctx), VoiceSettings.getThreads(ctx));
    }

    private static String formatSec(int samples) {
        return String.format(java.util.Locale.US, "%.1f", samples / (double) SAMPLE_RATE);
    }

    static String deduplicatePhrase(String raw) {
        if (raw == null) return "";
        String t = raw.trim().replaceAll("\\s+", " ");
        if (t.length() < 6) return t;
        String[] words = t.split(" ");
        if (words.length >= 2 && words.length % 2 == 0) {
            int half = words.length / 2;
            boolean same = true;
            for (int i = 0; i < half; i++) {
                if (!words[i].equalsIgnoreCase(words[i + half])) {
                    same = false;
                    break;
                }
            }
            if (same) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < half; i++) {
                    if (i > 0) sb.append(' ');
                    sb.append(words[i]);
                }
                return sb.toString();
            }
        }
        return t;
    }

    public static String transcribeWithConfiguredProvider(Context ctx, float[] pcm) throws Exception {
        String provider = VoiceSettings.getProvider(ctx);
        String lang = VoiceSettings.getLanguage(ctx);
        if (VoiceSettings.PROVIDER_ELEVENLABS.equals(provider)) {
            return CloudAsrClient.transcribeElevenLabs(VoiceSettings.getElevenLabsKey(ctx), pcm, lang);
        }
        if (VoiceSettings.PROVIDER_DEEPGRAM.equals(provider)) {
            return CloudAsrClient.transcribeDeepgram(VoiceSettings.getDeepgramKey(ctx), pcm, lang);
        }
        if (VoiceSettings.PROVIDER_GROQ.equals(provider)) {
            return CloudAsrClient.transcribeGroq(VoiceSettings.getGroqKey(ctx), pcm, lang);
        }
        File model = VoiceModelManager.resolveActiveModelFile(ctx);
        if (model == null) {
            throw new IllegalStateException("Модель GigaAM-Dev не скачана");
        }
        return TranscribeNative.transcribe(model, pcm, lang, VoiceSettings.getThreads(ctx));
    }

    private static void commitTextToEditor(long sessionId, String rawText) {
        MAIN.post(() -> {
            String trimmed = rawText.trim();
            if (trimmed.isEmpty()) return;

            InputMethodService ims = sImsRef.get();
            if (ims == null) {
                Log.w(TAG, "[s=" + sessionId + "] commit skipped: no active IMS");
                copyToClipboardFallback(getAppContext(), trimmed, true);
                return;
            }
            InputConnection ic = ims.getCurrentInputConnection();
            if (ic == null) {
                Log.w(TAG, "[s=" + sessionId + "] commit skipped: no InputConnection");
                VoiceDictationOverlay.dismiss(ims);
                copyToClipboardFallback(ims, trimmed, true);
                return;
            }

            long now = System.currentTimeMillis();
            if (trimmed.equalsIgnoreCase(sLastCommittedText) && (now - sLastCommitAt) < 2500L) {
                Log.w(TAG, "[s=" + sessionId + "] Skipped duplicate commit within 2.5s: " + trimmed);
                return;
            }

            CharSequence before = ic.getTextBeforeCursor(Math.max(2, trimmed.length() + 4), 0);
            if (before != null) {
                String beforeTrim = before.toString().trim();
                if (beforeTrim.endsWith(trimmed) && (now - sLastCommitAt) < 5000L) {
                    Log.w(TAG, "[s=" + sessionId + "] Skipped duplicate commit already present before cursor");
                    return;
                }
            }

            String out = trimmed;
            if (before != null && before.length() > 0) {
                char last = before.charAt(before.length() - 1);
                if (!Character.isWhitespace(last) && last != '(' && last != '[' && last != '"') {
                    out = " " + out;
                }
            }
            boolean committed = ic.commitText(out, 1);
            Log.i(TAG, "[s=" + sessionId + "] commitText ok=" + committed + " chars=" + out.length());
            VoiceDictationOverlay.dismiss(ims);
            if (!committed) {
                copyToClipboardFallback(ims, trimmed, true);
                return;
            }
            sLastCommittedText = trimmed;
            sLastCommitAt = now;
            VoiceSettings.addHistoryEntry(ims, trimmed);
            if (VoiceSettings.isCopyToClipboard(ims)) {
                copyToClipboardFallback(ims, trimmed, false);
            }
        });
    }

    private static void copyToClipboardFallback(Context ctx, String trimmed, boolean notify) {
        if (ctx == null) return;
        if (notify) VoiceSettings.addHistoryEntry(ctx, trimmed);
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("GigaAM", trimmed));
                if (notify) toast(ctx, "Клавиатура скрыта — текст скопирован в буфер");
            }
        } catch (Throwable t) {
            Log.w(TAG, "Clipboard copy failed", t);
        }
    }

    private static void launchSetup(Context ctx) {
        try {
            Intent i = new Intent(ctx, VoiceSetupActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(i);
        } catch (Throwable t) {
            Log.e(TAG, "launchSetup failed", t);
        }
    }

    private static void openSettings(Context ctx) {
        try {
            Intent i = new Intent(ctx, VoiceSettingsActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(i);
        } catch (Throwable t) {
            Log.e(TAG, "openSettings failed", t);
        }
    }

    private static void toast(Context ctx, String msg) {
        if (ctx == null) return;
        MAIN.post(() -> Toast.makeText(ctx.getApplicationContext(), msg, Toast.LENGTH_SHORT).show());
    }
}