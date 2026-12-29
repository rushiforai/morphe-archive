package hooman.morphe.extension.swiftkey.gigaam;

import app.morphe.extension.swiftkey.mods.settings.ModJournal;
import app.morphe.extension.swiftkey.mods.settings.ModSettings;

import android.content.Intent;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.RemoteException;
import android.speech.RecognitionService;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.util.Log;
import android.widget.Toast;

import dev.jason.gboardpatches.extension.gigaam.GigaAmGgufNative;
import com.k2fsa.sherpa.onnx.FeatureConfig;
import com.k2fsa.sherpa.onnx.OfflineModelConfig;
import com.k2fsa.sherpa.onnx.OfflineNemoEncDecCtcModelConfig;
import com.k2fsa.sherpa.onnx.OfflineRecognizer;
import com.k2fsa.sherpa.onnx.OfflineRecognizerConfig;
import com.k2fsa.sherpa.onnx.OfflineStream;
import com.k2fsa.sherpa.onnx.OfflineTransducerModelConfig;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public final class GigaAmRecognitionService extends RecognitionService {
    private static final String TAG = "SwiftKeyGigaAM";
    private static final int SAMPLE_RATE = 16000;
    private static final long CHUNK_FLUSH_SILENCE_MS = 1800L;
    private static final int CHUNK_MAX_BYTES = 25 * SAMPLE_RATE * 2;
    private static final long MAX_RECORD_MS = 600000L;
    private static final long STREAM_INTERVAL_MS = 1200L;

    private static volatile OfflineRecognizer sharedRecognizer;
    private static volatile String loadedModelPath;
    private static volatile long sharedGgufHandle;
    private static volatile String loadedGgufPath;
    private static volatile long sharedTinyAsrHandle;
    private static volatile String loadedTinyAsrPath;
    private static volatile String loadedTinyAsrLangs;
    private static final AtomicInteger activeTinyAsrSessions = new AtomicInteger(0);
    private static volatile GigaAmRecognitionService activeInstance;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final ExecutorService partialExecutor = Executors.newSingleThreadExecutor();
    private final AtomicBoolean recording = new AtomicBoolean(false);
    private final AtomicBoolean cancelled = new AtomicBoolean(false);
    private final AtomicBoolean stopRequested = new AtomicBoolean(false);
    private final AtomicBoolean cancelSeen = new AtomicBoolean(false);
    private volatile String activeLanguage = "ru";
    private volatile String sessionEngine = GigaAmVoiceConfig.ENGINE_GIGAAM;
    private final AtomicBoolean partialBusy = new AtomicBoolean(false);

    @Override
    protected void onStartListening(Intent recognizerIntent, Callback listener) {
        ModSettings.preferences(this);
        activeInstance = this;
        GigaAmVoiceConfig.init(this);
        if (GigaAmVoiceConfig.isVoiceOverlayEnabled(this)) {
            android.inputmethodservice.InputMethodService ims = GigaAmVoiceHook.getActiveInputMethodService();
            if (ims != null && !GigaAmVoiceOverlay.isVisible() && GigaAmVoiceOverlay.start(ims)) {
                Log.i(TAG, "Redirected RecognitionService.onStartListening -> GigaAmVoiceOverlay");
                safeError(listener, SpeechRecognizer.ERROR_NO_MATCH);
                return;
            }
        }
        GigaAmVoiceHook.finishComposingOnStart();
        String langExtra = recognizerIntent != null ? recognizerIntent.getStringExtra(RecognizerIntent.EXTRA_LANGUAGE) : null;
        String kbLang = GigaAmVoiceHook.detectActiveKeyboardLanguage(this);
        if ((langExtra != null && langExtra.toLowerCase().startsWith("uk")) || "uk".equals(kbLang)) {
            activeLanguage = "uk";
        } else if ((langExtra != null && langExtra.toLowerCase().startsWith("en")) || "en".equals(kbLang)) {
            activeLanguage = "en";
        } else {
            activeLanguage = "ru";
        }
        String configured = GigaAmVoiceConfig.getEngine(this);
        if (GigaAmVoiceConfig.isCloudEngine(configured)) {
            sessionEngine = configured;
        } else if (GigaAmVoiceConfig.ENGINE_UKRAINIAN.equals(configured)) {
            sessionEngine = GigaAmVoiceConfig.ENGINE_UKRAINIAN;
        } else if (GigaAmVoiceConfig.isAutoUkByLayout(this)
                && "uk".equals(activeLanguage)
                && GigaAmVoiceConfig.findUkrainianModelDirectory(this) != null) {
            sessionEngine = GigaAmVoiceConfig.ENGINE_UKRAINIAN;
        } else {
            sessionEngine = configured;
        }
        ModJournal.record(GigaAmVoiceConfig.isCloudEngine(sessionEngine)
                ? ModJournal.Event.VOICE_CLOUD
                : (GigaAmVoiceConfig.ENGINE_GGUF.equals(sessionEngine)
                        ? ModJournal.Event.VOICE_GGUF
                        : ModJournal.Event.VOICE_ONNX));
        recording.set(true);
        cancelled.set(false);
        stopRequested.set(false);
        cancelSeen.set(false);
        partialBusy.set(false);
        executor.execute(() -> runSession(listener));
    }

    @Override
    protected void onStopListening(Callback listener) {
        ModJournal.record(ModJournal.Event.VOICE_STOP);
        Log.i(TAG, "onStopListening called");
        stopRequested.set(true);
        recording.set(false);
    }

    public static void requestHoldStop() {
        GigaAmRecognitionService inst = activeInstance;
        if (inst != null && inst.recording.get()) {
            Log.i(TAG, "Hold-to-talk release: stopping and committing");
            inst.stopRequested.set(true);
            inst.cancelSeen.set(true);
            inst.recording.set(false);
        }
    }

    @Override
    protected void onCancel(Callback listener) {
        ModJournal.record(ModJournal.Event.VOICE_CANCEL);
        boolean onStopMode = !GigaAmVoiceConfig.isStreamingMode(this);
        Log.i(TAG, "onCancel called (onStopMode=" + onStopMode + ", recording=" + recording.get() + ")");
        if (recording.get() || stopRequested.get()) {
            cancelSeen.set(true);
            // SwiftKey calls cancel() when tapping the mic button to stop dictation.
            // In on-stop mode, treat it as stopListening so we decode and return the text.
            recording.set(false);
        } else {
            cancelled.set(true);
            recording.set(false);
        }
    }

    private void runSession(Callback listener) {
        boolean streaming = GigaAmVoiceConfig.isStreamingMode(this);
        boolean isCloud = GigaAmVoiceConfig.isCloudEngine(sessionEngine);
        long silenceTimeoutMs = GigaAmVoiceConfig.getSilenceTimeoutMs(this);
        int minBuf = AudioRecord.getMinBufferSize(
                SAMPLE_RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);
        int bufSize = Math.max(minBuf * 2, SAMPLE_RATE);
        AudioRecord record = null;
        ByteArrayOutputStream pcm = new ByteArrayOutputStream(SAMPLE_RATE * 4);
        try {
            record = new AudioRecord(
                    MediaRecorder.AudioSource.VOICE_RECOGNITION,
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    bufSize);
            if (record.getState() != AudioRecord.STATE_INITIALIZED) {
                safeError(listener, SpeechRecognizer.ERROR_AUDIO);
                return;
            }
            record.startRecording();
            safeReady(listener);

            byte[] chunk = new byte[1600];
            boolean speechStarted = false;
            long startMs = System.currentTimeMillis();
            long lastVoiceMs = startMs;
            long lastPartialMs = startMs;
            int lastPartialBytes = 0;
            final AtomicInteger chunkEpoch = new AtomicInteger(0);
            final AtomicBoolean hasComposing = new AtomicBoolean(false);

            while (recording.get() && !cancelled.get()) {
                int read = record.read(chunk, 0, chunk.length);
                if (read > 0) {
                    pcm.write(chunk, 0, read);
                    float rms = computeRmsDb(chunk, read);
                    safeRms(listener, rms);
                    long now = System.currentTimeMillis();
                    if (rms > 2.5f) {
                        if (!speechStarted) {
                            speechStarted = true;
                            safeBeginning(listener);
                        }
                        lastVoiceMs = now;
                    }
                    if (!isCloud && streaming && speechStarted
                            && (now - lastPartialMs) >= STREAM_INTERVAL_MS
                            && (pcm.size() - lastPartialBytes) >= 16000
                            && partialBusy.compareAndSet(false, true)) {
                        lastPartialMs = now;
                        lastPartialBytes = pcm.size();
                        final byte[] snap = pcm.toByteArray();
                        final int myEpoch = chunkEpoch.get();
                        partialExecutor.execute(() -> {
                            try {
                                if (myEpoch != chunkEpoch.get() || !recording.get() || cancelled.get()) return;
                                String partial = decodeAudio(snap);
                                if (partial != null && !partial.isEmpty()
                                        && myEpoch == chunkEpoch.get()
                                        && recording.get() && !cancelled.get()) {
                                    hasComposing.set(true);
                                    GigaAmVoiceHook.setComposingDirect(partial);
                                }
                            } catch (Throwable ignored) {
                            } finally {
                                partialBusy.set(false);
                            }
                        });
                    }
                    if (streaming && speechStarted) {
                        if (silenceTimeoutMs > 0L && (now - lastVoiceMs) >= silenceTimeoutMs) {
                            break;
                        }
                        if (silenceTimeoutMs == 0L
                                && ((now - lastVoiceMs) >= CHUNK_FLUSH_SILENCE_MS || pcm.size() >= CHUNK_MAX_BYTES)
                                && pcm.size() >= 16000) {
                            final byte[] phraseSnap = pcm.toByteArray();
                            pcm.reset();
                            speechStarted = false;
                            lastPartialBytes = 0;
                            lastPartialMs = now;
                            lastVoiceMs = now;
                            chunkEpoch.incrementAndGet();
                            partialExecutor.execute(() -> {
                                try {
                                    String phrase = decodeAudio(phraseSnap);
                                    if (phrase != null && !phrase.isEmpty()) {
                                        hasComposing.set(false);
                                        GigaAmVoiceHook.commitStreamingFinal(phrase);
                                    } else if (hasComposing.getAndSet(false)) {
                                        GigaAmVoiceHook.setComposingDirect("");
                                    }
                                } catch (Throwable ignored) {}
                            });
                        }
                    }
                    if ((now - startMs) >= MAX_RECORD_MS) {
                        break;
                    }
                }
            }
            chunkEpoch.incrementAndGet();
        } catch (SecurityException e) {
            Log.e(TAG, "Missing RECORD_AUDIO permission", e);
            safeError(listener, SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS);
            return;
        } catch (Throwable t) {
            Log.e(TAG, "Audio capture error", t);
            safeError(listener, SpeechRecognizer.ERROR_AUDIO);
            return;
        } finally {
            recording.set(false);
            if (record != null) {
                try { record.stop(); } catch (Throwable ignored) {}
                try { record.release(); } catch (Throwable ignored) {}
            }
        }

        if (cancelled.get()) {
            if (streaming) {
                GigaAmVoiceHook.setComposingDirect("");
            }
            return;
        }
        safeEnd(listener);

        byte[] raw = pcm.toByteArray();
        if (raw.length < 3200) {
            if (streaming) {
                GigaAmVoiceHook.setComposingDirect("");
            }
            safeError(listener, SpeechRecognizer.ERROR_NO_MATCH);
            return;
        }

        try {
            String text = decodeAudio(raw);
            if (text == null) {
                if (streaming) {
                    GigaAmVoiceHook.setComposingDirect("");
                }
                safeError(listener, SpeechRecognizer.ERROR_CLIENT);
                return;
            }
            if (text.isEmpty()) {
                if (streaming) {
                    GigaAmVoiceHook.setComposingDirect("");
                }
                safeError(listener, SpeechRecognizer.ERROR_NO_MATCH);
                return;
            }
            ModJournal.record(ModJournal.Event.VOICE_RESULT);
            if (streaming) {
                GigaAmVoiceHook.commitStreamingFinal(text);
                if (!cancelSeen.get()) {
                    // Close SwiftKey voice UI without inserting a second copy of text.
                    safeError(listener, SpeechRecognizer.ERROR_NO_MATCH);
                }
            } else if (cancelSeen.get()) {
                GigaAmVoiceHook.commitTextDirect(text);
            } else {
                Bundle bundle = new Bundle();
                ArrayList<String> list = new ArrayList<>(1);
                list.add(text);
                bundle.putStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION, list);
                listener.results(bundle);
            }
        } catch (Throwable t) {
            Log.e(TAG, "GigaAM decode failed", t);
            safeError(listener, SpeechRecognizer.ERROR_SERVER);
        }
    }

    private static final Object DECODE_LOCK = new Object();

    public static float computeRmsDbStatic(byte[] bytes, int len) {
        return computeRmsDb(bytes, len);
    }

    public static String decodeAudioStatic(android.content.Context ctx, String engine, String lang, byte[] raw) {
        synchronized (DECODE_LOCK) {
            boolean filterHallucinations = GigaAmVoiceConfig.isSilenceHallucinationFilterEnabled(ctx);
            int vadLevel = GigaAmVoiceConfig.getVadNoiseGateLevel(ctx);
            if (vadLevel > 0 && !hasRealSpeechEnergy(raw, vadLevel)) {
                return "";
            }
            if (GigaAmVoiceConfig.isCloudEngine(engine)) {
                try {
                    String apiKey = GigaAmVoiceConfig.getCloudApiKey(ctx, engine);
                    String cloudLang = GigaAmVoiceConfig.getCloudLanguage(ctx);
                    Log.i(TAG, "Cloud ASR request: engine=" + engine + " lang=" + cloudLang + " bytes=" + raw.length);
                    String text = CloudAsrClient.transcribe(engine, apiKey, raw, cloudLang);
                    String cleaned = text == null ? "" : text.trim();
                    return filterHallucinations ? stripSilenceHallucination(cleaned, raw) : cleaned;
                } catch (Throwable t) {
                    Log.e(TAG, "Cloud ASR failed (" + engine + "): " + t.getMessage(), t);
                    final String msg = t.getMessage();
                    if (ctx != null && msg != null && !msg.isEmpty()) {
                        new Handler(Looper.getMainLooper()).post(() -> {
                            try { Toast.makeText(ctx.getApplicationContext(), msg, Toast.LENGTH_LONG).show(); } catch (Throwable ignored) {}
                        });
                    }
                    return null;
                }
            }
            float[] samples = pcm16ToFloat(raw);
            String text;
            if (GigaAmVoiceConfig.ENGINE_GGUF.equals(engine)) {
                text = decodeGgufBatchFor(ctx, lang, samples);
                if (text == null) return null;
            } else if (GigaAmVoiceConfig.ENGINE_MULTILINGUAL.equals(engine)
                    && GigaAmVoiceConfig.isMultilingualGgufVariant(GigaAmVoiceConfig.resolveActiveMultilingualVariant(ctx))) {
                String variant = GigaAmVoiceConfig.resolveActiveMultilingualVariant(ctx);
                File multiGguf = GigaAmVoiceConfig.findMultilingualGgufFile(ctx, variant);
                String multiLang = GigaAmVoiceConfig.getMultilingualNativeLangOrNull(ctx);
                text = decodeGgufBatchForFile(ctx, multiGguf, multiLang, samples);
                if (text == null) return null;
            } else if (GigaAmVoiceConfig.ENGINE_TINYASR.equals(engine)) {
                text = decodeTinyAsrBatchFor(ctx, lang, samples);
                if (text == null) return null;
            } else {
                OfflineRecognizer recognizer = ensureRecognizerFor(ctx, engine);
                if (recognizer == null) return null;
                OfflineStream stream = recognizer.createStream();
                try {
                    stream.acceptWaveform(samples, SAMPLE_RATE);
                    recognizer.decode(stream);
                    text = recognizer.getResult(stream).getText();
                } finally {
                    stream.release();
                }
            }
            String cleaned = text == null ? "" : text.trim();
            return filterHallucinations ? stripSilenceHallucination(cleaned, raw) : cleaned;
        }
    }

    /** Returns true if the PCM16 buffer exceeds the user-configured VAD noise gate level (1..10). */
    public static boolean hasRealSpeechEnergy(byte[] pcm, int vadLevel) {
        if (vadLevel <= 0) return true;
        if (pcm == null || pcm.length < 3200) return false;
        final int winBytes = 1600; // 50 ms at 16kHz PCM16
        float minDb = 2.0f + vadLevel * 0.45f;      // level 1 -> 2.45 dB, level 5 -> 4.25 dB, level 10 -> 6.5 dB
        float minPeakDb = 2.5f + vadLevel * 0.55f;  // level 1 -> 3.05 dB, level 5 -> 5.25 dB, level 10 -> 8.0 dB
        int minWindows = vadLevel >= 5 ? 3 : 2;
        int voiceWindows = 0;
        float peakDb = 0f;
        for (int off = 0; off + winBytes <= pcm.length; off += winBytes) {
            long sum = 0;
            int n = winBytes / 2;
            for (int i = 0; i < n; i++) {
                short s = (short) ((pcm[off + i * 2] & 0xFF) | (pcm[off + i * 2 + 1] << 8));
                sum += (long) s * s;
            }
            double rms = Math.sqrt((double) sum / n);
            float db = rms < 1.0 ? 0f : (float) Math.max(0.0, 20.0 * Math.log10(rms / 300.0));
            if (db > peakDb) peakDb = db;
            if (db >= minDb) voiceWindows++;
        }
        return voiceWindows >= minWindows && peakDb >= minPeakDb;
    }

    /** Drops typical ASR silence/breath hallucination artifacts (Mm-hmm, Ohhh, Uh-huh, Hmm, stray single letters). */
    public static String stripSilenceHallucination(String text, byte[] pcm) {
        if (text == null || text.isEmpty()) return "";
        String norm = text.toLowerCase(java.util.Locale.ROOT)
                .replaceAll("[\\p{Punct}\\s—–…]+", "");
        if (norm.isEmpty()) return "";
        if (norm.matches("^(m+h+m+|uh+huh+|u+h+|u+m+|o+h+|a+h+|h+m+|e+h+|e+r+|h+u+h+|m+m+|y|о+х+|м+м+|х+м+|э+э+)$")) {
            Log.i(TAG, "Filtered silence hallucination: '" + text + "'");
            return "";
        }
        return text;
    }

    private String decodeAudio(byte[] raw) {
        return decodeAudioStatic(this, sessionEngine, activeLanguage, raw);
    }

    private void showToast(final String message) {
        if (message == null || message.isEmpty()) return;
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                Toast.makeText(getApplicationContext(), message, Toast.LENGTH_LONG).show();
            } catch (Throwable ignored) {}
        });
    }

    private static String decodeGgufBatchFor(android.content.Context ctx, String lang, float[] samples) {
        return decodeGgufBatchForFile(ctx, GigaAmVoiceConfig.findGgufModelFile(ctx), lang, samples);
    }

    private static String decodeGgufBatchForFile(android.content.Context ctx, File gguf, String lang, float[] samples) {
        if (!GigaAmGgufNative.ensureLoaded()) {
            Log.e(TAG, "libtranscribe_jni.so failed to load");
            return null;
        }
        if (gguf == null) {
            Log.e(TAG, "GGUF model not found");
            return null;
        }
        String path = gguf.getAbsolutePath();
        if (sharedGgufHandle == 0L || !path.equals(loadedGgufPath)) {
            if (sharedGgufHandle != 0L) {
                GigaAmGgufNative.nativeClose(sharedGgufHandle);
                sharedGgufHandle = 0L;
            }
            int threads = Math.max(2, Math.min(4, Runtime.getRuntime().availableProcessors() / 2));
            sharedGgufHandle = GigaAmGgufNative.nativeOpen(path, threads, true);
            loadedGgufPath = sharedGgufHandle != 0L ? path : null;
            if (sharedGgufHandle == 0L) {
                Log.e(TAG, "nativeOpen failed for " + path + " err=" + GigaAmGgufNative.nativeLastError());
                return null;
            }
            Log.i(TAG, "Loaded GGUF model from " + path);
        }
        return GigaAmGgufNative.nativeRunBatch(sharedGgufHandle, samples, lang);
    }

    private static String ensureTinyAsrLoadedLocked(android.content.Context ctx, String lang) {
        if (!TinyAsrNative.ensureLoaded()) {
            Log.e(TAG, "libtinyasr_jni.so failed to load");
            return null;
        }
        File asrFile = GigaAmVoiceConfig.findTinyAsrModelFile(ctx);
        File vadFile = GigaAmVoiceConfig.findTinyAsrVadFile(ctx);
        if (asrFile == null || vadFile == null) {
            Log.e(TAG, "TinyASR model or silero_vad.onnx not found");
            return null;
        }
        String key = asrFile.getAbsolutePath() + "|" + vadFile.getAbsolutePath();
        if (sharedTinyAsrHandle == 0L || (!key.equals(loadedTinyAsrPath) && activeTinyAsrSessions.get() == 0)) {
            if (sharedTinyAsrHandle != 0L) {
                TinyAsrNative.nativeFree(sharedTinyAsrHandle);
                sharedTinyAsrHandle = 0L;
            }
            sharedTinyAsrHandle = TinyAsrNative.nativeLoad(asrFile.getAbsolutePath(), vadFile.getAbsolutePath(), 0);
            loadedTinyAsrPath = sharedTinyAsrHandle != 0L ? key : null;
            if (sharedTinyAsrHandle == 0L) {
                Log.e(TAG, "TinyASR load failed: " + TinyAsrNative.nativeLastError());
                return null;
            }
            loadedTinyAsrLangs = TinyAsrNative.nativeLangs(sharedTinyAsrHandle);
            Log.i(TAG, "Loaded TinyASR from " + asrFile.getAbsolutePath() + " langs=" + loadedTinyAsrLangs);
        }
        String prefLang = GigaAmVoiceConfig.getTinyAsrLang(ctx);
        String targetLang = "auto".equalsIgnoreCase(prefLang) ? lang : prefLang;
        return TinyAsrNative.pickSupportedLang(loadedTinyAsrLangs, targetLang);
    }

    /** Opens a native TinyASR streaming session using the shared loaded model handle. */
    public static long openTinyAsrSession(android.content.Context ctx, String lang) {
        synchronized (DECODE_LOCK) {
            String resolvedLang = ensureTinyAsrLoadedLocked(ctx, lang);
            if (resolvedLang == null || sharedTinyAsrHandle == 0L) return 0L;
            long session = TinyAsrNative.nativeSessionNew(sharedTinyAsrHandle, resolvedLang, 0, 0);
            if (session == 0L) {
                Log.e(TAG, "TinyASR session open failed: " + TinyAsrNative.nativeLastError());
                return 0L;
            }
            activeTinyAsrSessions.incrementAndGet();
            Log.i(TAG, "Opened TinyASR streaming session lang=" + resolvedLang);
            return session;
        }
    }

    /** Frees a native TinyASR streaming session previously opened via {@link #openTinyAsrSession}. */
    public static void closeTinyAsrSession(long sessionHandle) {
        if (sessionHandle == 0L) return;
        try {
            TinyAsrNative.nativeSessionFree(sessionHandle);
        } finally {
            activeTinyAsrSessions.decrementAndGet();
        }
    }

    public static float[] pcm16ToFloatStatic(byte[] bytes) {
        return pcm16ToFloat(bytes);
    }

    private static String decodeTinyAsrBatchFor(android.content.Context ctx, String lang, float[] samples) {
        String resolvedLang = ensureTinyAsrLoadedLocked(ctx, lang);
        if (resolvedLang == null || sharedTinyAsrHandle == 0L) return null;
        String json = TinyAsrNative.nativeTranscribeBatch(sharedTinyAsrHandle, resolvedLang, samples, 0);
        if (json == null) {
            Log.e(TAG, "TinyASR decode failed: " + TinyAsrNative.nativeLastError());
            return null;
        }
        return TinyAsrNative.extractBatchText(json);
    }

    private static OfflineRecognizer ensureRecognizerFor(android.content.Context ctx, String engine) {
        if (GigaAmVoiceConfig.ENGINE_UKRAINIAN.equals(engine)) {
            return ensureUkrainianRecognizerFor(ctx);
        }
        boolean isMultilingual = GigaAmVoiceConfig.ENGINE_MULTILINGUAL.equals(engine);
        File dir = isMultilingual
                ? GigaAmVoiceConfig.findMultilingualModelDirectory(ctx)
                : GigaAmVoiceConfig.findModelDirectory(ctx);
        if (dir == null) {
            Log.e(TAG, (isMultilingual ? "GigaAM Multilingual v2" : "GigaAM v4") + " model directory not found");
            return null;
        }
        String path = dir.getAbsolutePath() + (isMultilingual ? "#multi_v2" : "");
        if (sharedRecognizer != null && path.equals(loadedModelPath)) {
            return sharedRecognizer;
        }
        if (sharedRecognizer != null) {
            try { sharedRecognizer.release(); } catch (Throwable ignored) {}
            sharedRecognizer = null;
            loadedModelPath = null;
        }
        File enc = GigaAmVoiceConfig.findFile(dir, "encoder");
        File dec = GigaAmVoiceConfig.findFile(dir, "decoder");
        File joi = GigaAmVoiceConfig.findFile(dir, "joiner");
        File tok = new File(dir, "tokens.txt");
        if (enc == null || dec == null || joi == null || !tok.isFile()) {
            return null;
        }

        OfflineTransducerModelConfig transducer = new OfflineTransducerModelConfig();
        transducer.setEncoder(enc.getAbsolutePath());
        transducer.setDecoder(dec.getAbsolutePath());
        transducer.setJoiner(joi.getAbsolutePath());

        OfflineModelConfig model = new OfflineModelConfig();
        model.setTransducer(transducer);
        model.setTokens(tok.getAbsolutePath());
        model.setNumThreads(Math.max(2, Math.min(4, Runtime.getRuntime().availableProcessors() / 2)));
        model.setModelType("nemo_transducer");
        model.setProvider("cpu");

        FeatureConfig feat = new FeatureConfig();
        feat.setSampleRate(SAMPLE_RATE);
        feat.setFeatureDim(80);

        OfflineRecognizerConfig config = new OfflineRecognizerConfig();
        config.setModelConfig(model);
        config.setFeatConfig(feat);

        sharedRecognizer = new OfflineRecognizer(null, config);
        loadedModelPath = path;
        Log.i(TAG, "Loaded " + (isMultilingual ? "GigaAM Multilingual v2" : "GigaAM v4") + " from " + path);
        return sharedRecognizer;
    }

    private static OfflineRecognizer ensureUkrainianRecognizerFor(android.content.Context ctx) {
        File dir = GigaAmVoiceConfig.findUkrainianModelDirectory(ctx);
        if (dir == null) {
            Log.e(TAG, "GigaAM Ukrainian model directory not found");
            return null;
        }
        String path = dir.getAbsolutePath() + "#uk";
        if (sharedRecognizer != null && path.equals(loadedModelPath)) {
            return sharedRecognizer;
        }
        if (sharedRecognizer != null) {
            try { sharedRecognizer.release(); } catch (Throwable ignored) {}
            sharedRecognizer = null;
            loadedModelPath = null;
        }
        File modelFile = GigaAmVoiceConfig.findUkrainianModelFile(dir);
        File tok = new File(dir, "tokens.txt");
        if (modelFile == null || !tok.isFile()) {
            Log.e(TAG, "GigaAM Ukrainian model files incomplete in " + dir.getAbsolutePath());
            return null;
        }

        OfflineNemoEncDecCtcModelConfig nemo = new OfflineNemoEncDecCtcModelConfig();
        nemo.setModel(modelFile.getAbsolutePath());

        OfflineModelConfig model = new OfflineModelConfig();
        model.setNemo(nemo);
        model.setTokens(tok.getAbsolutePath());
        model.setNumThreads(Math.max(2, Math.min(4, Runtime.getRuntime().availableProcessors() / 2)));
        model.setModelType("nemo_ctc");
        model.setProvider("cpu");

        FeatureConfig feat = new FeatureConfig();
        feat.setSampleRate(SAMPLE_RATE);
        feat.setFeatureDim(80);

        OfflineRecognizerConfig config = new OfflineRecognizerConfig();
        config.setModelConfig(model);
        config.setFeatConfig(feat);

        sharedRecognizer = new OfflineRecognizer(null, config);
        loadedModelPath = path;
        Log.i(TAG, "Loaded GigaAM Ukrainian from " + modelFile.getAbsolutePath());
        return sharedRecognizer;
    }

    private static float[] pcm16ToFloat(byte[] bytes) {
        int n = bytes.length / 2;
        float[] out = new float[n];
        for (int i = 0; i < n; i++) {
            short s = (short) ((bytes[i * 2] & 0xFF) | (bytes[i * 2 + 1] << 8));
            out[i] = s / 32768.0f;
        }
        return out;
    }

    private static float computeRmsDb(byte[] bytes, int len) {
        long sum = 0;
        int n = len / 2;
        if (n <= 0) return 0f;
        for (int i = 0; i < n; i++) {
            short s = (short) ((bytes[i * 2] & 0xFF) | (bytes[i * 2 + 1] << 8));
            sum += (long) s * s;
        }
        double rms = Math.sqrt((double) sum / n);
        if (rms < 1.0) return 0f;
        return (float) Math.max(0.0, 20.0 * Math.log10(rms / 100.0));
    }

    private static void safeReady(Callback l) {
        try { l.readyForSpeech(new Bundle()); } catch (RemoteException ignored) {}
    }

    private static void safeBeginning(Callback l) {
        try { l.beginningOfSpeech(); } catch (RemoteException ignored) {}
    }

    private static void safeEnd(Callback l) {
        try { l.endOfSpeech(); } catch (RemoteException ignored) {}
    }

    private static void safeRms(Callback l, float rms) {
        try { l.rmsChanged(rms); } catch (RemoteException ignored) {}
    }

    private static void safePartial(Callback l, String text) {
        try {
            Bundle b = new Bundle();
            ArrayList<String> list = new ArrayList<>(1);
            list.add(text);
            b.putStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION, list);
            l.partialResults(b);
        } catch (RemoteException ignored) {}
    }

    private static void safeError(Callback l, int code) {
        ModJournal.record(ModJournal.Event.VOICE_ERROR);
        try { l.error(code); } catch (RemoteException ignored) {}
    }
}
