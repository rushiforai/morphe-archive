/*
 * Sherpa-ONNX 1.13.8 offline/online ASR + Silero VAD engine wrapper (Parakeet / Zipformer / SenseVoice / Whisper).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import com.k2fsa.sherpa.onnx.*;
import java.io.*;
import java.text.Normalizer;
import java.util.*;

/** Wraps Sherpa-ONNX offline/online recognizers and optional Silero VAD. */
public final class RamblerSherpaAsrEngine implements Closeable {
    public static final int SAMPLE_RATE = 16_000;
    static final int VAD_WINDOW_SIZE = 512, MAX_OFFLINE_TRANSDUCER_CHUNK_SAMPLES = SAMPLE_RATE * 18,
            VAD_SEGMENT_PAD_SAMPLES = 1_600, VAD_MERGE_GAP_SAMPLES = 3_840;
    private static final float VAD_MIN_SILENCE_S = 0.4f;

    public static final class TimedWord {
        public final String text;
        public final float startSec, endSec;
        public TimedWord(String text, float startSec, float endSec) {
            this.text = text == null ? "" : text;
            this.startSec = Math.max(0f, startSec);
            this.endSec = Math.max(this.startSec, endSec);
        }
    }

    public static final class TimedTranscript {
        public static final TimedTranscript EMPTY = new TimedTranscript("", Collections.emptyList());
        public final String text;
        public final List<TimedWord> words;
        public TimedTranscript(String text, List<TimedWord> words) {
            this.text = text == null ? "" : text;
            this.words = words == null ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<>(words));
        }
    }

    private final OfflineRecognizer recognizer;
    private final OnlineRecognizer onlineRecognizer;
    private final String packId, engineType;
    private Vad vad;

    private RamblerSherpaAsrEngine(OfflineRecognizer off, OnlineRecognizer on, Vad vad, String id, String type) {
        recognizer = off; onlineRecognizer = on; this.vad = vad; packId = id; engineType = type;
    }

    public String getPackId() { return packId; }
    public String getEngineType() { return engineType; }

    /** Performance-core count heuristic mirroring Humming's {@code CoreLoader.threads()}. */
    public static int resolvePerformanceThreads() {
        long mask = RamblerHexWhisperEngine.detectFastCoreMask();
        return mask != 0L ? Math.max(2, Math.min(4, Long.bitCount(mask))) : Math.max(1, Math.min(4, Runtime.getRuntime().availableProcessors()));
    }

    static Vad openSileroVad(Context ctx, File vadFile, boolean ensureOrtLoaded) {
        if (vadFile == null || !vadFile.isFile() || vadFile.length() <= 0L) return null;
        if (ensureOrtLoaded && !RamblerOfflineNativeLoader.ensureLoaded(ctx)) return null;
        try {
            VadModelConfig vc = new VadModelConfig();
            vc.setSileroVadModelConfig(new SileroVadModelConfig(vadFile.getAbsolutePath(), 0.35f, VAD_MIN_SILENCE_S, 0.15f, VAD_WINDOW_SIZE, 18.0f));
            vc.setSampleRate(SAMPLE_RATE); vc.setNumThreads(1); vc.setProvider("cpu");
            return new Vad(vc);
        } catch (Throwable ignored) { return null; }
    }

    static float[] pcm16ToFloats(short[] pcm16, int count) {
        if (pcm16 == null || count <= 0) return new float[0];
        int n = Math.min(count, pcm16.length);
        float[] f = new float[n]; for (int i = 0; i < n; i++) f[i] = pcm16[i] / 32768.0f;
        return f;
    }

    static List<int[]> extractVadSpeechRanges(Vad vad, float[] floats) {
        if (vad == null || floats == null || floats.length == 0) return Collections.emptyList();
        vad.reset();
        float[] win = new float[VAD_WINDOW_SIZE]; int off = 0;
        while (off + VAD_WINDOW_SIZE <= floats.length) { System.arraycopy(floats, off, win, 0, VAD_WINDOW_SIZE); vad.acceptWaveform(win); off += VAD_WINDOW_SIZE; }
        if (off < floats.length) { float[] tail = new float[VAD_WINDOW_SIZE]; System.arraycopy(floats, off, tail, 0, floats.length - off); vad.acceptWaveform(tail); }
        vad.flush();
        ArrayList<int[]> raw = new ArrayList<>();
        while (!vad.empty()) {
            SpeechSegment s = vad.front(); vad.pop();
            if (s == null || s.getSamples().length < 800) continue;
            int st = Math.max(0, s.getStart()), en = Math.min(floats.length, st + s.getSamples().length);
            if (en <= st) continue;
            raw.add(new int[] {Math.max(0, st - VAD_SEGMENT_PAD_SAMPLES), Math.min(floats.length, en + VAD_SEGMENT_PAD_SAMPLES)});
        }
        if (raw.isEmpty()) return Collections.emptyList();
        raw.sort(Comparator.comparingInt(a -> a[0]));
        ArrayList<int[]> merged = new ArrayList<>(raw.size());
        for (int[] r : raw) {
            if (!merged.isEmpty()) {
                int[] prev = merged.get(merged.size() - 1);
                if (r[0] - prev[1] <= VAD_MERGE_GAP_SAMPLES && r[1] - prev[0] <= MAX_OFFLINE_TRANSDUCER_CHUNK_SAMPLES) {
                    prev[1] = Math.max(prev[1], r[1]);
                    continue;
                }
            }
            merged.add(new int[] {r[0], r[1]});
        }
        return merged;
    }

    static List<float[]> extractVadSpeechSegments(Vad vad, float[] floats) {
        List<int[]> ranges = extractVadSpeechRanges(vad, floats);
        ArrayList<float[]> segs = new ArrayList<>(ranges.size());
        for (int[] r : ranges) segs.add(Arrays.copyOfRange(floats, r[0], r[1]));
        return segs;
    }

    static List<TimedWord> groupTokensToWords(String[] tokens, float[] timestamps, float baseOffsetSec) {
        if (tokens == null || tokens.length == 0) return Collections.emptyList();
        ArrayList<TimedWord> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        float tStart = baseOffsetSec, tEnd = baseOffsetSec;
        for (int i = 0; i < tokens.length; i++) {
            String tok = tokens[i];
            if (tok == null || tok.isEmpty()) continue;
            float ts = (timestamps != null && i < timestamps.length && Float.isFinite(timestamps[i]))
                    ? (baseOffsetSec + Math.max(0f, timestamps[i])) : tEnd;
            boolean isNew = tok.charAt(0) == ' ' || tok.charAt(0) == '\u2581';
            int startIdx = 0;
            while (startIdx < tok.length() && (tok.charAt(startIdx) == ' ' || tok.charAt(startIdx) == '\u2581')) startIdx++;
            String clean = startIdx > 0 ? tok.substring(startIdx) : tok;
            // SentencePiece can emit a boundary by itself, before the next word's first token.
            if (isNew && cur.length() > 0) {
                String w = normalizeText(cur.toString());
                if (!w.isEmpty()) out.add(new TimedWord(w, tStart, tEnd));
                cur.setLength(0);
            }
            if (clean.isEmpty()) continue;
            if (cur.length() == 0) tStart = ts;
            cur.append(clean);
            tEnd = Math.max(tStart, ts);
        }
        if (cur.length() > 0) {
            String w = normalizeText(cur.toString());
            if (!w.isEmpty()) out.add(new TimedWord(w, tStart, tEnd));
        }
        return out;
    }

    public static RamblerSherpaAsrEngine open(Context ctx, RamblerDirectAsrModelManager.ModelPackDescriptor pack, File dir, File vadFile, String lang) {
        return open(ctx, pack, dir, vadFile, lang, resolvePerformanceThreads());
    }

    public static RamblerSherpaAsrEngine open(Context ctx, RamblerDirectAsrModelManager.ModelPackDescriptor pack, File dir, File vadFile, String lang, int threadOverride) {
        if (!RamblerOfflineNativeLoader.ensureLoaded(ctx)) throw new IllegalStateException("Native sherpa-onnx runtime unavailable: " + RamblerOfflineNativeLoader.getLastError());
        if (pack == null || dir == null || !dir.isDirectory()) throw new IllegalArgumentException("Model pack directory is unavailable.");
        int th = threadOverride > 0 ? threadOverride : resolvePerformanceThreads(); OfflineRecognizer off = null; OnlineRecognizer on = null;
        try {
            if (RamblerOfflineModelCatalog.ENGINE_TYPE_SHERPA_ONLINE_TRANSDUCER.equals(pack.engineType)) {
                OnlineRecognizerConfig orc = new OnlineRecognizerConfig();
                orc.setFeatConfig(new FeatureConfig(SAMPLE_RATE, 80, 0.0f)); orc.setModelConfig(buildOnlineModelConfig(dir, th));
                orc.setDecodingMethod("greedy_search"); orc.setEnableEndpoint(false); on = new OnlineRecognizer(orc);
            } else {
                OfflineRecognizerConfig rc = new OfflineRecognizerConfig();
                rc.setFeatConfig(new FeatureConfig(SAMPLE_RATE, 80, 0.0f)); rc.setModelConfig(buildModelConfig(pack, dir, th, lang));
                if (RamblerOfflineModelCatalog.ENGINE_TYPE_SHERPA_OFFLINE_TRANSDUCER.equals(pack.engineType)) {
                    rc.setDecodingMethod("modified_beam_search"); rc.setMaxActivePaths(4);
                } else rc.setDecodingMethod("greedy_search");
                off = new OfflineRecognizer(rc);
            }
        } catch (FileNotFoundException miss) { throw new IllegalStateException(miss.getMessage(), miss); }
        return new RamblerSherpaAsrEngine(off, on, openSileroVad(ctx, vadFile, false), pack.id, pack.engineType);
    }

    private static OnlineModelConfig buildOnlineModelConfig(File dir, int th) throws FileNotFoundException {
        OnlineModelConfig omc = new OnlineModelConfig(); omc.setNumThreads(th); omc.setProvider("cpu");
        OnlineTransducerModelConfig tc = omc.getTransducer();
        tc.setEncoder(resolveFirstExisting(dir, "encoder.onnx", "encoder.int8.onnx"));
        tc.setDecoder(resolveFirstExisting(dir, "decoder.onnx", "decoder.int8.onnx"));
        tc.setJoiner(resolveFirstExisting(dir, "joiner.onnx", "joiner.int8.onnx"));
        omc.setTokens(resolveFirstExisting(dir, "tokens.txt"));
        return omc;
    }

    private static OfflineModelConfig buildModelConfig(RamblerDirectAsrModelManager.ModelPackDescriptor pack, File dir, int th, String lang) throws FileNotFoundException {
        OfflineModelConfig mc = new OfflineModelConfig(); mc.setNumThreads(th); mc.setProvider("cpu");
        String wl = RamblerHexWhisperEngine.normalizeWhisperLanguage(lang);
        switch (pack.engineType) {
            case RamblerOfflineModelCatalog.ENGINE_TYPE_SHERPA_NEMO_CTC -> {
                mc.getNemo().setModel(resolveFirstExisting(dir, "model.int8.onnx", "model.onnx")); mc.setTokens(resolveFirstExisting(dir, "tokens.txt"));
            }
            case RamblerOfflineModelCatalog.ENGINE_TYPE_SHERPA_OFFLINE_TRANSDUCER -> {
                mc.getTransducer().setEncoder(resolveFirstExisting(dir, "encoder.onnx", "encoder.int8.onnx"));
                mc.getTransducer().setDecoder(resolveFirstExisting(dir, "decoder.onnx", "decoder.int8.onnx"));
                mc.getTransducer().setJoiner(resolveFirstExisting(dir, "joiner.onnx", "joiner.int8.onnx"));
                mc.setTokens(resolveFirstExisting(dir, "tokens.txt"));
            }
            case RamblerOfflineModelCatalog.ENGINE_TYPE_SHERPA_NEMO_TRANSDUCER -> {
                mc.getTransducer().setEncoder(resolveFirstExisting(dir, "encoder.int8.onnx", "encoder.onnx"));
                mc.getTransducer().setDecoder(resolveFirstExisting(dir, "decoder.int8.onnx", "decoder.onnx"));
                mc.getTransducer().setJoiner(resolveFirstExisting(dir, "joiner.int8.onnx", "joiner.onnx"));
                mc.setModelType("nemo_transducer"); mc.setTokens(resolveFirstExisting(dir, "tokens.txt"));
            }
            case RamblerOfflineModelCatalog.ENGINE_TYPE_SHERPA_SENSEVOICE -> {
                OfflineSenseVoiceModelConfig sv = mc.getSenseVoice();
                sv.setModel(resolveFirstExisting(dir, "model.int8.onnx", "model.onnx")); sv.setLanguage(clampSenseVoiceLanguage(lang));
                sv.setUseInverseTextNormalization(true); mc.setTokens(resolveFirstExisting(dir, "tokens.txt"));
            }
            case RamblerOfflineModelCatalog.ENGINE_TYPE_SHERPA_WHISPER, RamblerDirectAsrModelManager.ENGINE_SHERPA_ONNX_WHISPER_BN -> {
                OfflineWhisperModelConfig wh = mc.getWhisper();
                wh.setEncoder(resolveFirstExisting(dir, "tiny-encoder.int8.onnx", "base-encoder.int8.onnx", "encoder.int8.onnx"));
                wh.setDecoder(resolveFirstExisting(dir, "tiny-decoder.int8.onnx", "base-decoder.int8.onnx", "decoder.int8.onnx"));
                wh.setLanguage("auto".equals(wl) ? "" : wl); wh.setTask("transcribe");
                mc.setTokens(resolveFirstExisting(dir, "tiny-tokens.txt", "base-tokens.txt", "tokens.txt"));
            }
            default -> throw new IllegalArgumentException("Unsupported sherpa engine type: " + pack.engineType);
        }
        return mc;
    }

    static String clampSenseVoiceLanguage(String rawLang) {
        if (rawLang == null) return "auto";
        String c = rawLang.trim().toLowerCase(Locale.US);
        if (c.isEmpty() || "auto".equals(c)) return "auto";
        if ("en".equals(c) || c.startsWith("en-") || c.startsWith("en_")) return "en";
        if ("zh".equals(c) || c.startsWith("zh-") || c.startsWith("zh_")) return "zh";
        return ("yue".equals(c) || "ja".equals(c) || "ko".equals(c)) ? c : "auto";
    }

    public synchronized String transcribePcm16(short[] pcm16, int count, boolean useVad) {
        return transcribeFloatPcm(pcm16ToFloats(pcm16, count), useVad);
    }

    public synchronized TimedTranscript transcribePcm16Timed(short[] pcm16, int count, boolean useVad) {
        return transcribeFloatPcmTimed(pcm16ToFloats(pcm16, count), useVad);
    }

    public synchronized String transcribeFloatPcm(float[] samples, boolean useVad) {
        return transcribeFloatPcmTimed(samples, useVad).text;
    }

    synchronized List<int[]> extractVadRangesForFloats(float[] samples) {
        if (vad == null || samples == null || samples.length < VAD_WINDOW_SIZE) return null;
        return extractVadSpeechRanges(vad, samples);
    }

    public synchronized TimedTranscript transcribeFloatPcmTimed(float[] samples, boolean useVad) {
        return transcribeFloatPcmTimedWithRanges(samples, null, useVad);
    }

    public synchronized TimedTranscript transcribeFloatPcmTimedWithRanges(float[] samples, List<int[]> precomputedRanges, boolean useVad) {
        if (samples == null || samples.length < 1600) return TimedTranscript.EMPTY;
        float[] stats = RamblerHexWhisperEngine.computeRmsAndPeak(samples); float rms = stats[0], peak = stats[1];
        if (rms < RamblerHexWhisperEngine.MIN_SPEECH_RMS || peak < RamblerHexWhisperEngine.MIN_SPEECH_PEAK) return TimedTranscript.EMPTY;
        if (useVad && (precomputedRanges != null || (vad != null && samples.length >= VAD_WINDOW_SIZE))) {
            List<int[]> ranges = precomputedRanges != null ? precomputedRanges : extractVadSpeechRanges(vad, samples);
            if (ranges.isEmpty()) {
                if (rms < 0.025f) return TimedTranscript.EMPTY;
                TimedTranscript raw = decodeSingleSegmentTimed(samples, 0f);
                String filt = RamblerHexWhisperEngine.filterHallucinations(raw.text, rms, false);
                return filt.isEmpty() ? TimedTranscript.EMPTY : new TimedTranscript(filt, raw.words);
            }
            StringBuilder joined = new StringBuilder();
            ArrayList<TimedWord> words = new ArrayList<>();
            for (int[] r : ranges) {
                float[] seg = Arrays.copyOfRange(samples, r[0], r[1]);
                TimedTranscript part = decodeSingleSegmentTimed(seg, r[0] / (float) SAMPLE_RATE);
                if (!part.text.isEmpty()) {
                    if (joined.length() > 0) joined.append(' ');
                    joined.append(part.text);
                    words.addAll(part.words);
                }
            }
            String filt = RamblerHexWhisperEngine.filterHallucinations(normalizeText(joined.toString()), rms, true);
            return filt.isEmpty() ? TimedTranscript.EMPTY : new TimedTranscript(filt, words);
        }
        TimedTranscript raw = decodeSingleSegmentTimed(samples, 0f);
        String filt = RamblerHexWhisperEngine.filterHallucinations(raw.text, rms, rms >= 0.012f);
        return filt.isEmpty() ? TimedTranscript.EMPTY : new TimedTranscript(filt, raw.words);
    }

    private TimedTranscript decodeSingleSegmentTimed(float[] samples, float baseOffsetSec) {
        if (onlineRecognizer != null) {
            OnlineStream s = onlineRecognizer.createStream();
            try {
                if (s.getPtr() == 0L) throw new IllegalStateException("Sherpa OnlineStream pointer is 0");
                s.acceptWaveform(samples, SAMPLE_RATE); s.acceptWaveform(new float[(SAMPLE_RATE * 2) / 3], SAMPLE_RATE); s.inputFinished();
                while (onlineRecognizer.isReady(s)) onlineRecognizer.decode(s);
                OnlineRecognizerResult r = onlineRecognizer.getResult(s);
                if (r == null) return TimedTranscript.EMPTY;
                String txt = normalizeText(r.getText());
                if (txt.isEmpty()) return TimedTranscript.EMPTY;
                List<TimedWord> words = groupTokensToWords(r.getTokens(), r.getTimestamps(), baseOffsetSec);
                return new TimedTranscript(txt, words.isEmpty() ? fallbackWords(txt, baseOffsetSec, samples.length) : words);
            } finally { s.release(); }
        }
        if (recognizer == null) throw new IllegalStateException("Sherpa recognizer is not initialized");
        if (RamblerOfflineModelCatalog.ENGINE_TYPE_SHERPA_OFFLINE_TRANSDUCER.equals(engineType) && samples.length > MAX_OFFLINE_TRANSDUCER_CHUNK_SAMPLES) {
            StringBuilder joined = new StringBuilder();
            ArrayList<TimedWord> words = new ArrayList<>();
            for (int off = 0; off < samples.length; off += MAX_OFFLINE_TRANSDUCER_CHUNK_SAMPLES) {
                int end = Math.min(samples.length, off + MAX_OFFLINE_TRANSDUCER_CHUNK_SAMPLES);
                if (end - off < 1600) continue;
                TimedTranscript part = decodeOfflineChunkTimed(Arrays.copyOfRange(samples, off, end), baseOffsetSec + off / (float) SAMPLE_RATE);
                if (!part.text.isEmpty()) {
                    if (joined.length() > 0) joined.append(' ');
                    joined.append(part.text);
                    words.addAll(part.words);
                }
            }
            return new TimedTranscript(normalizeText(joined.toString()), words);
        }
        return decodeOfflineChunkTimed(samples, baseOffsetSec);
    }

    private TimedTranscript decodeOfflineChunkTimed(float[] samples, float baseOffsetSec) {
        OfflineStream s = recognizer.createStream();
        try {
            if (s.getPtr() == 0L) throw new IllegalStateException("Sherpa OfflineStream pointer is 0");
            s.acceptWaveform(samples, SAMPLE_RATE); recognizer.decode(s);
            OfflineRecognizerResult r = recognizer.getResult(s);
            if (r == null) return TimedTranscript.EMPTY;
            String txt = normalizeText(r.getText());
            if (txt.isEmpty()) return TimedTranscript.EMPTY;
            List<TimedWord> words = groupTokensToWords(r.getTokens(), r.getTimestamps(), baseOffsetSec);
            return new TimedTranscript(txt, words.isEmpty() ? fallbackWords(txt, baseOffsetSec, samples.length) : words);
        } finally { s.release(); }
    }

    private static List<TimedWord> fallbackWords(String text, float baseOffsetSec, int sampleCount) {
        String[] parts = text.split("\\s+");
        if (parts.length == 0) return Collections.emptyList();
        float dur = Math.max(0.05f, sampleCount / (float) SAMPLE_RATE), step = dur / parts.length;
        ArrayList<TimedWord> out = new ArrayList<>(parts.length);
        for (int i = 0; i < parts.length; i++) {
            String p = parts[i].trim();
            if (!p.isEmpty()) out.add(new TimedWord(p, baseOffsetSec + i * step, baseOffsetSec + (i + 1) * step));
        }
        return out;
    }

    private static String normalizeText(String raw) { String t = raw == null ? "" : raw.trim(); return t.isEmpty() ? "" : Normalizer.normalize(t, Normalizer.Form.NFC); }

    static String resolveFirstExisting(File dir, String... candidates) throws FileNotFoundException {
        if (dir == null || candidates == null || candidates.length == 0) throw new FileNotFoundException("Model directory or candidate list is empty.");
        for (String n : candidates) if (n != null && !n.trim().isEmpty()) { File f = new File(dir, n); if (f.isFile() && f.length() > 0L) return f.getAbsolutePath(); }
        for (String n : candidates) if (n != null && !n.trim().isEmpty()) { File h = findNestedFile(dir, new File(n).getName(), 4); if (h != null && h.isFile() && h.length() > 0L) return h.getAbsolutePath(); }
        throw new FileNotFoundException("Missing required ASR model file in " + dir.getAbsolutePath() + "; expected one of " + Arrays.toString(candidates));
    }

    private static File findNestedFile(File dir, String name, int depth) {
        if (depth <= 0 || dir == null || !dir.isDirectory()) return null;
        File[] children = dir.listFiles(); if (children == null) return null;
        for (File c : children) if (c.isFile() && name.equals(c.getName()) && c.length() > 0L) return c;
        for (File c : children) if (c.isDirectory() && !c.getName().startsWith(".")) { File hit = findNestedFile(c, name, depth - 1); if (hit != null) return hit; }
        return null;
    }

    @Override public synchronized void close() {
        try { if (vad != null) { vad.release(); vad = null; } }
        finally { try { if (recognizer != null) recognizer.release(); } finally { if (onlineRecognizer != null) onlineRecognizer.release(); } }
    }
}
