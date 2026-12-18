package hooman.morphe.extension.swiftkey.gigaam;

import android.content.Intent;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.os.Bundle;
import android.os.RemoteException;
import android.speech.RecognitionService;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.util.Log;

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
        activeInstance = this;
        GigaAmVoiceConfig.init(this);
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
        if (GigaAmVoiceConfig.ENGINE_UKRAINIAN.equals(configured)) {
            sessionEngine = GigaAmVoiceConfig.ENGINE_UKRAINIAN;
        } else if (GigaAmVoiceConfig.isAutoUkByLayout(this)
                && "uk".equals(activeLanguage)
                && GigaAmVoiceConfig.findUkrainianModelDirectory(this) != null) {
            sessionEngine = GigaAmVoiceConfig.ENGINE_UKRAINIAN;
        } else {
            sessionEngine = configured;
        }
        Log.i(TAG, "onStartListening lang=" + activeLanguage + " (extra=" + langExtra + ", kbLang=" + kbLang + ") sessionEngine=" + sessionEngine);
        recording.set(true);
        cancelled.set(false);
        stopRequested.set(false);
        cancelSeen.set(false);
        partialBusy.set(false);
        executor.execute(() -> runSession(listener));
    }

    @Override
    protected void onStopListening(Callback listener) {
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
                    if (streaming && speechStarted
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
                                        Log.i(TAG, "Continuous chunk commit: " + phrase);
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
            Log.i(TAG, "Sending final results: " + text);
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

    private synchronized String decodeAudio(byte[] raw) {
        float[] samples = pcm16ToFloat(raw);
        String text;
        if (GigaAmVoiceConfig.ENGINE_GGUF.equals(sessionEngine)) {
            text = decodeGgufBatch(samples);
            if (text == null) return null;
        } else {
            OfflineRecognizer recognizer = ensureRecognizer();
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
        return text == null ? "" : text.trim();
    }

    private synchronized String decodeGgufBatch(float[] samples) {
        if (!GigaAmGgufNative.ensureLoaded()) {
            Log.e(TAG, "libtranscribe_jni.so failed to load");
            return null;
        }
        File gguf = GigaAmVoiceConfig.findGgufModelFile(this);
        if (gguf == null) {
            Log.e(TAG, "GigaAM-Dev GGUF model not found");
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
        return GigaAmGgufNative.nativeRunBatch(sharedGgufHandle, samples, activeLanguage);
    }

    private synchronized OfflineRecognizer ensureRecognizer() {
        if (GigaAmVoiceConfig.ENGINE_UKRAINIAN.equals(sessionEngine)) {
            return ensureUkrainianRecognizer();
        }
        File dir = GigaAmVoiceConfig.findModelDirectory(this);
        if (dir == null) {
            Log.e(TAG, "GigaAM v4 model directory not found");
            return null;
        }
        String path = dir.getAbsolutePath();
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
        Log.i(TAG, "Loaded GigaAM v4 from " + path);
        return sharedRecognizer;
    }

    private synchronized OfflineRecognizer ensureUkrainianRecognizer() {
        File dir = GigaAmVoiceConfig.findUkrainianModelDirectory(this);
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
        return (float) Math.max(0.0, 20.0 * Math.log10(rms / 300.0));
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
        try { l.error(code); } catch (RemoteException ignored) {}
    }
}