/*
 * Sherpa-ONNX 1.13.8 offline/online ASR + Silero VAD engine wrapper (Parakeet / Zipformer / SenseVoice / Whisper).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;

import com.k2fsa.sherpa.onnx.FeatureConfig;
import com.k2fsa.sherpa.onnx.OfflineModelConfig;
import com.k2fsa.sherpa.onnx.OfflineRecognizer;
import com.k2fsa.sherpa.onnx.OfflineRecognizerConfig;
import com.k2fsa.sherpa.onnx.OfflineRecognizerResult;
import com.k2fsa.sherpa.onnx.OfflineSenseVoiceModelConfig;
import com.k2fsa.sherpa.onnx.OfflineStream;
import com.k2fsa.sherpa.onnx.OfflineWhisperModelConfig;
import com.k2fsa.sherpa.onnx.OnlineModelConfig;
import com.k2fsa.sherpa.onnx.OnlineRecognizer;
import com.k2fsa.sherpa.onnx.OnlineRecognizerConfig;
import com.k2fsa.sherpa.onnx.OnlineRecognizerResult;
import com.k2fsa.sherpa.onnx.OnlineStream;
import com.k2fsa.sherpa.onnx.OnlineTransducerModelConfig;
import com.k2fsa.sherpa.onnx.SileroVadModelConfig;
import com.k2fsa.sherpa.onnx.SpeechSegment;
import com.k2fsa.sherpa.onnx.Vad;
import com.k2fsa.sherpa.onnx.VadModelConfig;

import java.io.BufferedReader;
import java.io.Closeable;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.Arrays;
import java.util.Locale;

/**
 * Wraps {@link OfflineRecognizer}, {@link OnlineRecognizer} (streaming Zipformer transducers),
 * and optional {@link Vad} (Silero VAD) using the pinned {@code sherpa-onnx 1.13.8} native runtime
 * loaded by {@link RamblerOfflineNativeLoader}, enforcing RMS/VAD/hallucination gates.
 */
public final class RamblerSherpaAsrEngine implements Closeable {
    public static final int SAMPLE_RATE = 16_000;
    private static final float VAD_MIN_SILENCE_S = 0.4f;
    private static final int VAD_WINDOW_SIZE = 512;

    private final OfflineRecognizer recognizer;
    private final OnlineRecognizer onlineRecognizer;
    private final String packId;
    private final String engineType;
    private Vad vad;

    private RamblerSherpaAsrEngine(
            OfflineRecognizer recognizer,
            OnlineRecognizer onlineRecognizer,
            Vad vad,
            String packId,
            String engineType) {
        this.recognizer = recognizer;
        this.onlineRecognizer = onlineRecognizer;
        this.vad = vad;
        this.packId = packId;
        this.engineType = engineType;
    }

    public String getPackId() { return packId; }
    public String getEngineType() { return engineType; }

    /** Performance-core count heuristic mirroring Humming's {@code CoreLoader.threads()}. */
    public static int resolvePerformanceThreads() {
        int cores = Math.max(1, Runtime.getRuntime().availableProcessors());
        long[] freqs = new long[cores];
        int valid = 0;
        long top = 0L;
        for (int i = 0; i < cores; i++) {
            File f = new File("/sys/devices/system/cpu/cpu" + i + "/cpufreq/cpuinfo_max_freq");
            if (!f.isFile()) continue;
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
                String line = br.readLine();
                if (line != null) {
                    long freq = Long.parseLong(line.trim());
                    freqs[i] = freq;
                    valid++;
                    if (freq > top) top = freq;
                }
            } catch (Throwable ignored) {}
        }
        if (valid < 2 || top <= 0L) {
            return Math.max(1, Math.min(4, cores));
        }
        long thresh = (top * 3L) / 4L;
        int big = 0;
        boolean allEqual = true;
        long first = -1L;
        for (int i = 0; i < cores; i++) {
            if (freqs[i] > 0L) {
                if (first < 0L) first = freqs[i];
                else if (freqs[i] != first) allEqual = false;
                if (freqs[i] >= thresh) big++;
            }
        }
        if (allEqual) return Math.max(1, Math.min(4, cores));
        return Math.max(2, Math.min(4, big));
    }

    public static RamblerSherpaAsrEngine open(
            Context ctx,
            RamblerDirectAsrModelManager.ModelPackDescriptor pack,
            File packDir,
            File sileroVadOnnx,
            String languageCode) {
        if (!RamblerOfflineNativeLoader.ensureLoaded(ctx)) {
            throw new IllegalStateException(
                    "Native sherpa-onnx runtime unavailable: " + RamblerOfflineNativeLoader.getLastError());
        }
        if (pack == null || packDir == null || !packDir.isDirectory()) {
            throw new IllegalArgumentException("Model pack directory is unavailable.");
        }
        int threads = resolvePerformanceThreads();

        OfflineRecognizer offlineRec = null;
        OnlineRecognizer onlineRec = null;
        if (RamblerOfflineModelCatalog.ENGINE_TYPE_SHERPA_ONLINE_TRANSDUCER.equals(pack.engineType)) {
            OnlineModelConfig omc;
            try {
                omc = buildOnlineModelConfig(packDir, threads);
            } catch (FileNotFoundException missing) {
                throw new IllegalStateException(missing.getMessage(), missing);
            }
            OnlineRecognizerConfig orc = new OnlineRecognizerConfig();
            orc.setFeatConfig(new FeatureConfig(SAMPLE_RATE, 80, 0.0f));
            orc.setModelConfig(omc);
            orc.setDecodingMethod("greedy_search");
            orc.setEnableEndpoint(false);
            onlineRec = new OnlineRecognizer(orc);
        } else {
            OfflineModelConfig mc;
            try {
                mc = buildModelConfig(pack, packDir, threads, languageCode);
            } catch (FileNotFoundException missing) {
                throw new IllegalStateException(missing.getMessage(), missing);
            }
            OfflineRecognizerConfig rc = new OfflineRecognizerConfig();
            rc.setFeatConfig(new FeatureConfig(SAMPLE_RATE, 80, 0.0f));
            rc.setModelConfig(mc);
            rc.setDecodingMethod("greedy_search");
            offlineRec = new OfflineRecognizer(rc);
        }

        Vad vad = null;
        if (sileroVadOnnx != null && sileroVadOnnx.isFile() && sileroVadOnnx.length() > 0L) {
            try {
                VadModelConfig vc = new VadModelConfig();
                SileroVadModelConfig svc = new SileroVadModelConfig(
                        sileroVadOnnx.getAbsolutePath(), 0.5f, VAD_MIN_SILENCE_S, 0.25f, VAD_WINDOW_SIZE, 20.0f);
                vc.setSileroVadModelConfig(svc);
                vc.setSampleRate(SAMPLE_RATE);
                vc.setNumThreads(1);
                vc.setProvider("cpu");
                vad = new Vad(vc);
            } catch (Throwable ignored) {
                vad = null;
            }
        }
        return new RamblerSherpaAsrEngine(offlineRec, onlineRec, vad, pack.id, pack.engineType);
    }

    private static OnlineModelConfig buildOnlineModelConfig(File dir, int threads) throws FileNotFoundException {
        OnlineModelConfig omc = new OnlineModelConfig();
        omc.setNumThreads(threads);
        omc.setProvider("cpu");
        OnlineTransducerModelConfig otc = omc.getTransducer();
        otc.setEncoder(resolveFirstExisting(dir, "encoder.onnx", "encoder.int8.onnx"));
        otc.setDecoder(resolveFirstExisting(dir, "decoder.onnx", "decoder.int8.onnx"));
        otc.setJoiner(resolveFirstExisting(dir, "joiner.onnx", "joiner.int8.onnx"));
        omc.setTokens(resolveFirstExisting(dir, "tokens.txt"));
        return omc;
    }

    private static OfflineModelConfig buildModelConfig(
            RamblerDirectAsrModelManager.ModelPackDescriptor pack,
            File dir,
            int threads,
            String languageCode) throws FileNotFoundException {
        OfflineModelConfig mc = new OfflineModelConfig();
        mc.setNumThreads(threads);
        mc.setProvider("cpu");

        String validatedWhisperLang = RamblerHexWhisperEngine.normalizeWhisperLanguage(languageCode);
        String whisperLang = "auto".equals(validatedWhisperLang) ? "" : validatedWhisperLang;

        switch (pack.engineType) {
            case RamblerOfflineModelCatalog.ENGINE_TYPE_SHERPA_NEMO_CTC -> {
                mc.getNemo().setModel(resolveFirstExisting(dir, "model.int8.onnx", "model.onnx"));
                mc.setTokens(resolveFirstExisting(dir, "tokens.txt"));
            }
            case RamblerOfflineModelCatalog.ENGINE_TYPE_SHERPA_NEMO_TRANSDUCER -> {
                mc.getTransducer().setEncoder(resolveFirstExisting(dir, "encoder.int8.onnx", "encoder.onnx"));
                mc.getTransducer().setDecoder(resolveFirstExisting(dir, "decoder.int8.onnx", "decoder.onnx"));
                mc.getTransducer().setJoiner(resolveFirstExisting(dir, "joiner.int8.onnx", "joiner.onnx"));
                mc.setModelType("nemo_transducer");
                mc.setTokens(resolveFirstExisting(dir, "tokens.txt"));
            }
            case RamblerOfflineModelCatalog.ENGINE_TYPE_SHERPA_SENSEVOICE -> {
                OfflineSenseVoiceModelConfig sv = mc.getSenseVoice();
                sv.setModel(resolveFirstExisting(dir, "model.int8.onnx", "model.onnx"));
                sv.setLanguage(clampSenseVoiceLanguage(languageCode));
                sv.setUseInverseTextNormalization(true);
                mc.setTokens(resolveFirstExisting(dir, "tokens.txt"));
            }
            case RamblerOfflineModelCatalog.ENGINE_TYPE_SHERPA_WHISPER,
                 RamblerDirectAsrModelManager.ENGINE_SHERPA_ONNX_WHISPER_BN -> {
                OfflineWhisperModelConfig wh = mc.getWhisper();
                wh.setEncoder(resolveFirstExisting(dir, "tiny-encoder.int8.onnx", "base-encoder.int8.onnx", "encoder.int8.onnx"));
                wh.setDecoder(resolveFirstExisting(dir, "tiny-decoder.int8.onnx", "base-decoder.int8.onnx", "decoder.int8.onnx"));
                wh.setLanguage(whisperLang);
                wh.setTask("transcribe");
                mc.setTokens(resolveFirstExisting(dir, "tiny-tokens.txt", "base-tokens.txt", "tokens.txt"));
            }
            default -> throw new IllegalArgumentException("Unsupported sherpa engine type: " + pack.engineType);
        }
        return mc;
    }

    static String clampSenseVoiceLanguage(String rawLang) {
        if (rawLang == null) return "auto";
        String clean = rawLang.trim().toLowerCase(Locale.US);
        if (clean.isEmpty() || "auto".equals(clean)) return "auto";
        if ("en".equals(clean) || clean.startsWith("en-") || clean.startsWith("en_")) return "en";
        if ("zh".equals(clean) || clean.startsWith("zh-") || clean.startsWith("zh_")) return "zh";
        if ("yue".equals(clean) || "ja".equals(clean) || "ko".equals(clean)) return clean;
        return "auto";
    }

    public synchronized String transcribePcm16(short[] pcm16, int count, boolean useVadSegmentation) {
        if (pcm16 == null || count <= 0) return "";
        int n = Math.min(count, pcm16.length);
        float[] floats = new float[n];
        for (int i = 0; i < n; i++) {
            floats[i] = pcm16[i] / 32768.0f;
        }
        return transcribeFloatPcm(floats, useVadSegmentation);
    }

    public synchronized String transcribeFloatPcm(float[] samples, boolean useVadSegmentation) {
        if (samples == null || samples.length < 1600) return "";
        float[] stats = RamblerHexWhisperEngine.computeRmsAndPeak(samples);
        float rms = stats[0];
        float peak = stats[1];
        if (rms < RamblerHexWhisperEngine.MIN_SPEECH_RMS || peak < RamblerHexWhisperEngine.MIN_SPEECH_PEAK) {
            return "";
        }
        if (useVadSegmentation && vad != null && samples.length >= VAD_WINDOW_SIZE) {
            VadDecodeResult vadRes = decodeWithVad(samples);
            if (!vadRes.sawSpeech) {
                if (rms < 0.025f) {
                    return "";
                }
                String rawFallback = decodeSingleSegment(samples);
                return RamblerHexWhisperEngine.filterHallucinations(rawFallback, rms, false);
            }
            return RamblerHexWhisperEngine.filterHallucinations(vadRes.text, rms, true);
        }
        String raw = decodeSingleSegment(samples);
        return RamblerHexWhisperEngine.filterHallucinations(raw, rms, rms >= 0.012f);
    }

    private static final class VadDecodeResult {
        final boolean sawSpeech;
        final String text;

        VadDecodeResult(boolean sawSpeech, String text) {
            this.sawSpeech = sawSpeech;
            this.text = text;
        }
    }

    private VadDecodeResult decodeWithVad(float[] samples) {
        vad.reset();
        int offset = 0;
        float[] win = new float[VAD_WINDOW_SIZE];
        while (offset + VAD_WINDOW_SIZE <= samples.length) {
            System.arraycopy(samples, offset, win, 0, VAD_WINDOW_SIZE);
            vad.acceptWaveform(win);
            offset += VAD_WINDOW_SIZE;
        }
        if (offset < samples.length) {
            float[] tail = new float[VAD_WINDOW_SIZE];
            System.arraycopy(samples, offset, tail, 0, samples.length - offset);
            vad.acceptWaveform(tail);
        }
        vad.flush();

        boolean sawSpeech = false;
        StringBuilder joined = new StringBuilder();
        while (!vad.empty()) {
            SpeechSegment seg = vad.front();
            vad.pop();
            if (seg != null && seg.getSamples().length >= 800) {
                sawSpeech = true;
                String piece = decodeSingleSegment(seg.getSamples());
                if (!piece.isEmpty()) {
                    if (joined.length() > 0) joined.append(' ');
                    joined.append(piece);
                }
            }
        }
        return new VadDecodeResult(sawSpeech, normalizeText(joined.toString()));
    }

    private String decodeSingleSegment(float[] samples) {
        if (onlineRecognizer != null) {
            OnlineStream stream = onlineRecognizer.createStream();
            try {
                if (stream.getPtr() == 0L) {
                    throw new IllegalStateException("Sherpa OnlineStream pointer is 0");
                }
                stream.acceptWaveform(samples, SAMPLE_RATE);
                stream.acceptWaveform(new float[SAMPLE_RATE / 3], SAMPLE_RATE);
                stream.inputFinished();
                while (onlineRecognizer.isReady(stream)) {
                    onlineRecognizer.decode(stream);
                }
                OnlineRecognizerResult res = onlineRecognizer.getResult(stream);
                return res == null ? "" : normalizeText(res.getText());
            } finally {
                stream.release();
            }
        }
        if (recognizer == null) {
            throw new IllegalStateException("Sherpa recognizer is not initialized");
        }
        OfflineStream stream = recognizer.createStream();
        try {
            if (stream.getPtr() == 0L) {
                throw new IllegalStateException("Sherpa OfflineStream pointer is 0");
            }
            stream.acceptWaveform(samples, SAMPLE_RATE);
            recognizer.decode(stream);
            OfflineRecognizerResult res = recognizer.getResult(stream);
            return res == null ? "" : normalizeText(res.getText());
        } finally {
            stream.release();
        }
    }

    private static String normalizeText(String raw) {
        if (raw == null) return "";
        String t = raw.trim();
        return t.isEmpty() ? "" : Normalizer.normalize(t, Normalizer.Form.NFC);
    }

    static String resolveFirstExisting(File dir, String... candidates) throws FileNotFoundException {
        if (dir == null || candidates == null || candidates.length == 0) {
            throw new FileNotFoundException("Model directory or candidate list is empty.");
        }
        for (String name : candidates) {
            if (name == null || name.trim().isEmpty()) continue;
            File f = new File(dir, name);
            if (f.isFile() && f.length() > 0L) {
                return f.getAbsolutePath();
            }
        }
        for (String name : candidates) {
            if (name == null || name.trim().isEmpty()) continue;
            File nested = findNestedFile(dir, new File(name).getName(), 4);
            if (nested != null && nested.isFile() && nested.length() > 0L) {
                return nested.getAbsolutePath();
            }
        }
        throw new FileNotFoundException(
                "Missing required ASR model file in " + dir.getAbsolutePath()
                        + "; expected one of " + Arrays.toString(candidates));
    }

    private static File findNestedFile(File dir, String targetName, int depth) {
        if (depth <= 0 || dir == null || !dir.isDirectory()) return null;
        File[] children = dir.listFiles();
        if (children == null) return null;
        for (File child : children) {
            if (child.isFile() && targetName.equals(child.getName()) && child.length() > 0L) {
                return child;
            }
        }
        for (File child : children) {
            if (child.isDirectory() && !child.getName().startsWith(".")) {
                File hit = findNestedFile(child, targetName, depth - 1);
                if (hit != null) return hit;
            }
        }
        return null;
    }

    @Override
    public synchronized void close() {
        try {
            if (vad != null) {
                vad.release();
                vad = null;
            }
        } finally {
            try {
                if (recognizer != null) {
                    recognizer.release();
                }
            } finally {
                if (onlineRecognizer != null) {
                    onlineRecognizer.release();
                }
            }
        }
    }
}
