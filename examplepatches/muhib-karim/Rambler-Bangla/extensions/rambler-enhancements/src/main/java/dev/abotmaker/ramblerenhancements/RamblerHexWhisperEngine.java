/*
 * On-device whisper.cpp GGML speech engine adapted from Anomaly Hex (MIT) with silence/VAD/hallucination guards.
 *
 * Copyright (C) 2025-2026 Anomaly / Hex contributors (MIT License)
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the MIT / GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;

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
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Pattern;

/**
 * Thread-safe lifecycle wrapper around {@link RamblerHexWhisperNative} ({@code libhexspeech.so})
 * supporting big-core CPU affinity pinning, lock-free job abortion, 99-language Whisper allowlist
 * validation, RMS/peak silence rejection, optional Silero VAD gating, and hallucination filtering.
 */
public final class RamblerHexWhisperEngine implements Closeable {
    public static final int SAMPLE_RATE = 16_000;
    public static final float MIN_SPEECH_RMS = 0.004f;
    public static final float MIN_SPEECH_PEAK = 0.015f;
    private static final float LOW_ENERGY_HALLUCINATION_RMS = 0.015f;
    private static final int VAD_WINDOW_SIZE = 512;
    private static final float VAD_MIN_SILENCE_S = 0.4f;
    private static final int MAX_PROMPT_CHARS = 400;

    /** Exact 99-language Whisper allowlist supported by whisper.cpp (plus {@code "auto"}). */
    public static final Set<String> WHISPER_LANGUAGES = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "en", "zh", "de", "es", "ru", "ko", "fr", "ja", "pt", "tr",
            "pl", "ca", "nl", "ar", "sv", "it", "id", "hi", "fi", "vi",
            "he", "uk", "el", "ms", "cs", "ro", "da", "hu", "ta", "no",
            "th", "ur", "hr", "bg", "lt", "la", "mi", "ml", "cy", "sk",
            "te", "fa", "lv", "bn", "sr", "az", "sl", "kn", "et", "mk",
            "br", "eu", "is", "hy", "ne", "mn", "bs", "kk", "sq", "sw",
            "gl", "mr", "pa", "si", "km", "sn", "yo", "so", "af", "oc",
            "ka", "be", "tg", "sd", "gu", "am", "yi", "lo", "uz", "fo",
            "ht", "ps", "tk", "nn", "mt", "sa", "lb", "my", "bo", "tl",
            "mg", "as", "tt", "haw", "ln", "ha", "ba", "jw", "su")));

    private static final Set<String> SILENCE_HALLUCINATIONS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "you", "thank you", "thanks", "thanks for watching", "thank you for watching",
            "thanks for listening", "thank you for listening", "please subscribe", "subscribe",
            "like and subscribe", "see you next time", "bye", "bye bye", "goodbye",
            "mbc", "mbc news", "subtitles by", "amara org", "the end",
            "hmm", "hm", "uh", "um", "mhm", "huh", "ah", "oh", "eh")));

    private static final Pattern BRACKET_TAG_RE = Pattern.compile("\\[[^\\]]{1,48}\\]");
    private static final Pattern ANGLE_TAG_RE = Pattern.compile("<\\|[^|>]{1,48}\\|>");
    private static final Pattern PAREN_NOISE_RE = Pattern.compile(
            "\\((?i:[^)]*(?:noise|music|silence|applause|laughter|inaudible|blank[ _]?audio|"
                    + "sound|cough|sigh|breath(?:ing)?|static|buzz(?:ing)?|clicking|humming|"
                    + "wind|rain|bell|ringing|beeping|panting|groan(?:ing)?|foreign)[^)]*)\\)");
    private static final Pattern STAR_ACTION_RE = Pattern.compile(
            "\\*(?i:[^*]*(?:noise|music|silence|cough|sigh|laugh|applause|breath)[^*]*)\\*");
    private static final Pattern MUSIC_NOTE_RE = Pattern.compile("[\\u266A\\u266B\\u266C\\uD83C\\uDFB5\\uD83C\\uDFB6]+");
    private static final Pattern WHITESPACE_RE = Pattern.compile("\\s+");
    private static final Pattern STRIP_PUNCT_RE = Pattern.compile("[\\p{P}\\p{S}\\s]+");

    private static final AtomicLong JOB_SEQ = new AtomicLong(1L);
    private static final AtomicReference<RamblerHexWhisperEngine> ACTIVE_ENGINE = new AtomicReference<>();

    private final Object engineLock = new Object();
    private final AtomicLong activeJobId = new AtomicLong(0L);
    private final AtomicLong lastAbortedJobId = new AtomicLong(0L);

    private final String packId;
    private final boolean smallModel;
    private final int threads;
    private final long fastCoreMask;
    private long ctxHandle;
    private Vad vad;
    private volatile boolean closed;

    private RamblerHexWhisperEngine(
            long ctxHandle,
            Vad vad,
            String packId,
            boolean smallModel,
            int threads,
            long fastCoreMask) {
        this.ctxHandle = ctxHandle;
        this.vad = vad;
        this.packId = packId;
        this.smallModel = smallModel;
        this.threads = threads;
        this.fastCoreMask = fastCoreMask;
    }

    public String getPackId() { return packId; }
    public boolean isSmallModel() { return smallModel; }
    public int getThreads() { return threads; }
    public long getFastCoreMask() { return fastCoreMask; }

    /** Detects performance cores from {@code /sys/devices/system/cpu/cpuN/cpufreq/cpuinfo_max_freq}. */
    public static long detectFastCoreMask() {
        int cores = Math.min(63, Math.max(1, Runtime.getRuntime().availableProcessors()));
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
                    if (freq > 0L) {
                        freqs[i] = freq;
                        valid++;
                        if (freq > top) top = freq;
                    }
                }
            } catch (Throwable ignored) {}
        }
        if (valid < 2 || top <= 0L) {
            return 0L;
        }
        long thresh = (top * 3L) / 4L;
        long mask = 0L;
        boolean allEqual = true;
        long first = -1L;
        for (int i = 0; i < cores; i++) {
            if (freqs[i] > 0L) {
                if (first < 0L) first = freqs[i];
                else if (freqs[i] != first) allEqual = false;
                if (freqs[i] >= thresh) {
                    mask |= (1L << i);
                }
            }
        }
        return allEqual ? 0L : mask;
    }

    public static int resolveThreads(long fastCoreMask) {
        if (fastCoreMask != 0L) {
            return Math.max(2, Math.min(4, Long.bitCount(fastCoreMask)));
        }
        return RamblerSherpaAsrEngine.resolvePerformanceThreads();
    }

    /** Enforces the Whisper 99-language allowlist; unknown/invalid codes map safely to {@code "auto"}. */
    public static String normalizeWhisperLanguage(String rawLang) {
        if (rawLang == null) return "auto";
        String clean = rawLang.trim().toLowerCase(Locale.US).replace('_', '-');
        if (clean.isEmpty() || "auto".equals(clean) || "detect".equals(clean)) {
            return "auto";
        }
        if (WHISPER_LANGUAGES.contains(clean)) {
            return clean;
        }
        int dash = clean.indexOf('-');
        String base = dash > 0 ? clean.substring(0, dash) : clean;
        switch (base) {
            case "iw" -> base = "he";
            case "in" -> base = "id";
            case "ji" -> base = "yi";
            case "jv" -> base = "jw";
            case "nb" -> base = "no";
            default -> {}
        }
        return WHISPER_LANGUAGES.contains(base) ? base : "auto";
    }

    public static RamblerHexWhisperEngine open(
            Context ctx,
            RamblerDirectAsrModelManager.ModelPackDescriptor pack,
            File packDir,
            File sileroVadOnnx) {
        if (!RamblerOfflineNativeLoader.ensureHexSpeechLoaded(ctx)) {
            throw new IllegalStateException(
                    "HexSpeech native runtime unavailable: " + RamblerOfflineNativeLoader.getLastError());
        }
        if (pack == null || packDir == null || !packDir.isDirectory()) {
            throw new IllegalArgumentException("Hex Whisper pack directory is unavailable.");
        }
        File modelFile;
        try {
            modelFile = resolveModelFile(pack, packDir);
        } catch (FileNotFoundException missing) {
            throw new IllegalStateException(missing.getMessage(), missing);
        }

        long fastMask = detectFastCoreMask();
        int threads = resolveThreads(fastMask);
        long handle = RamblerHexWhisperNative.load(null, modelFile.getAbsolutePath());
        if (handle == 0L) {
            throw new IllegalStateException("Failed to load Hex Whisper GGML model: " + modelFile.getName());
        }
        try {
            RamblerHexWhisperNative.threadPool(handle, threads, fastMask);
        } catch (Throwable ignored) {}

        Vad vad = openVadIfAvailable(ctx, sileroVadOnnx);
        boolean isSmall = pack.id.contains("small") || modelFile.getName().contains("small");
        return new RamblerHexWhisperEngine(handle, vad, pack.id, isSmall, threads, fastMask);
    }

    private static File resolveModelFile(
            RamblerDirectAsrModelManager.ModelPackDescriptor pack, File dir) throws FileNotFoundException {
        if (pack.requiredFiles != null) {
            for (String rel : pack.requiredFiles) {
                if (rel == null || rel.trim().isEmpty()) continue;
                File candidate = new File(dir, rel);
                if (candidate.isFile() && candidate.length() > 0L) {
                    return candidate;
                }
            }
        }
        String path = RamblerSherpaAsrEngine.resolveFirstExisting(
                dir, "ggml-tiny-q5_1.bin", "ggml-base-q5_1.bin", "ggml-small-q5_1.bin", "model.bin");
        return new File(path);
    }

    private static Vad openVadIfAvailable(Context ctx, File sileroVadOnnx) {
        if (sileroVadOnnx == null || !sileroVadOnnx.isFile() || sileroVadOnnx.length() <= 0L) {
            return null;
        }
        if (!RamblerOfflineNativeLoader.ensureLoaded(ctx)) {
            return null;
        }
        try {
            VadModelConfig vc = new VadModelConfig();
            SileroVadModelConfig svc = new SileroVadModelConfig(
                    sileroVadOnnx.getAbsolutePath(), 0.5f, VAD_MIN_SILENCE_S, 0.25f, VAD_WINDOW_SIZE, 20.0f);
            vc.setSileroVadModelConfig(svc);
            vc.setSampleRate(SAMPLE_RATE);
            vc.setNumThreads(1);
            vc.setProvider("cpu");
            return new Vad(vc);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public String transcribePcm16(
            short[] pcm16, int count, String language, boolean translate, String vocabPrompt, boolean useVad) {
        if (closed || pcm16 == null || count <= 0) return "";
        int n = Math.min(count, pcm16.length);
        if (n < 1600) return "";

        float[] stats = computeRmsAndPeak(pcm16, n);
        float rms = stats[0];
        float peak = stats[1];
        if (rms < MIN_SPEECH_RMS || peak < MIN_SPEECH_PEAK) {
            return "";
        }

        final long jobId = JOB_SEQ.getAndIncrement();
        activeJobId.set(jobId);
        ACTIVE_ENGINE.set(this);
        try {
            String safeLang = normalizeWhisperLanguage(language);
            String safePrompt = sanitizePrompt(vocabPrompt);
            short[] decodeSamples = pcm16;
            int decodeCount = n;
            boolean vadSawSpeech = rms >= LOW_ENERGY_HALLUCINATION_RMS;

            synchronized (engineLock) {
                if (closed || ctxHandle == 0L || lastAbortedJobId.get() == jobId) {
                    return "";
                }
                if (useVad && vad != null && n >= VAD_WINDOW_SIZE) {
                    VadClipResult vadRes = filterWithVadLocked(pcm16, n);
                    vadSawSpeech = vadRes.sawSpeech;
                    if (!vadRes.sawSpeech) {
                        if (rms < 0.025f) {
                            return "";
                        }
                    } else if (vadRes.samples != null && vadRes.samples.length >= 800) {
                        decodeSamples = vadRes.samples;
                        decodeCount = vadRes.samples.length;
                    }
                }
                if (closed || ctxHandle == 0L || lastAbortedJobId.get() == jobId) {
                    return "";
                }
                byte[] rawBytes = RamblerHexWhisperNative.decode(
                        ctxHandle,
                        smallModel,
                        decodeSamples,
                        decodeCount,
                        threads,
                        safeLang,
                        translate,
                        safePrompt,
                        jobId);
                if (rawBytes == null || rawBytes.length == 0 || lastAbortedJobId.get() == jobId) {
                    return "";
                }
                String rawText = new String(rawBytes, StandardCharsets.UTF_8);
                return filterHallucinations(rawText, rms, vadSawSpeech);
            }
        } finally {
            activeJobId.compareAndSet(jobId, 0L);
            ACTIVE_ENGINE.compareAndSet(this, null);
        }
    }

    private VadClipResult filterWithVadLocked(short[] pcm16, int count) {
        float[] floats = new float[count];
        for (int i = 0; i < count; i++) {
            floats[i] = pcm16[i] / 32768.0f;
        }
        vad.reset();
        float[] win = new float[VAD_WINDOW_SIZE];
        int offset = 0;
        while (offset + VAD_WINDOW_SIZE <= floats.length) {
            System.arraycopy(floats, offset, win, 0, VAD_WINDOW_SIZE);
            vad.acceptWaveform(win);
            offset += VAD_WINDOW_SIZE;
        }
        if (offset < floats.length) {
            float[] tail = new float[VAD_WINDOW_SIZE];
            System.arraycopy(floats, offset, tail, 0, floats.length - offset);
            vad.acceptWaveform(tail);
        }
        vad.flush();

        int totalSegSamples = 0;
        java.util.ArrayList<float[]> segs = new java.util.ArrayList<>();
        while (!vad.empty()) {
            SpeechSegment seg = vad.front();
            vad.pop();
            if (seg != null && seg.getSamples().length >= 800) {
                segs.add(seg.getSamples());
                totalSegSamples += seg.getSamples().length;
            }
        }
        if (segs.isEmpty() || totalSegSamples <= 0) {
            return new VadClipResult(false, null);
        }
        short[] joined = new short[totalSegSamples];
        int dst = 0;
        for (float[] seg : segs) {
            for (float s : seg) {
                int v = Math.round(s * 32768.0f);
                if (v > Short.MAX_VALUE) v = Short.MAX_VALUE;
                else if (v < Short.MIN_VALUE) v = Short.MIN_VALUE;
                joined[dst++] = (short) v;
            }
        }
        return new VadClipResult(true, joined);
    }

    private static final class VadClipResult {
        final boolean sawSpeech;
        final short[] samples;

        VadClipResult(boolean sawSpeech, short[] samples) {
            this.sawSpeech = sawSpeech;
            this.samples = samples;
        }
    }

    /** Aborts the active decode job on this engine without acquiring the decode lock. */
    public void abortActiveJob() {
        long job = activeJobId.get();
        if (job != 0L) {
            lastAbortedJobId.set(job);
            if (RamblerOfflineNativeLoader.isHexSpeechLoaded()) {
                try {
                    RamblerHexWhisperNative.abort(job);
                } catch (Throwable ignored) {}
            }
        }
    }

    /** Lock-free static abort helper for IPC cancellation paths. */
    public static void abortActive() {
        RamblerHexWhisperEngine active = ACTIVE_ENGINE.get();
        if (active != null) {
            active.abortActiveJob();
        }
    }

    public boolean reconfigureThreadPool(int requestedThreads) {
        synchronized (engineLock) {
            if (closed || ctxHandle == 0L) return false;
            int safeThreads = Math.max(1, Math.min(8, requestedThreads));
            return RamblerHexWhisperNative.threadPool(ctxHandle, safeThreads, fastCoreMask);
        }
    }

    public long[] getTimings() {
        if (!RamblerOfflineNativeLoader.isHexSpeechLoaded()) return new long[0];
        try {
            long[] t = RamblerHexWhisperNative.timings();
            return t != null ? t : new long[0];
        } catch (Throwable ignored) {
            return new long[0];
        }
    }

    @Override
    public void close() {
        closed = true;
        abortActiveJob();
        synchronized (engineLock) {
            ACTIVE_ENGINE.compareAndSet(this, null);
            try {
                if (vad != null) {
                    vad.release();
                    vad = null;
                }
            } finally {
                if (ctxHandle != 0L) {
                    long h = ctxHandle;
                    ctxHandle = 0L;
                    try {
                        RamblerHexWhisperNative.free(h);
                    } catch (Throwable ignored) {}
                }
            }
        }
    }

    /** Computes normalized {@code [rms, peak]} in {@code [0, 1]} from PCM-16 samples. */
    public static float[] computeRmsAndPeak(short[] samples, int count) {
        if (samples == null || count <= 0) return new float[] {0.0f, 0.0f};
        int n = Math.min(count, samples.length);
        if (n <= 0) return new float[] {0.0f, 0.0f};
        double sumSq = 0.0;
        float peak = 0.0f;
        for (int i = 0; i < n; i++) {
            float norm = samples[i] / 32768.0f;
            float abs = Math.abs(norm);
            if (abs > peak) peak = abs;
            sumSq += norm * norm;
        }
        float rms = (float) Math.sqrt(sumSq / n);
        if (!Float.isFinite(rms)) rms = 0.0f;
        if (!Float.isFinite(peak)) peak = 0.0f;
        return new float[] {rms, peak};
    }

    /** Computes normalized {@code [rms, peak]} from float PCM samples. */
    public static float[] computeRmsAndPeak(float[] samples) {
        if (samples == null || samples.length == 0) return new float[] {0.0f, 0.0f};
        double sumSq = 0.0;
        float peak = 0.0f;
        for (float s : samples) {
            if (!Float.isFinite(s)) continue;
            float abs = Math.abs(s);
            if (abs > peak) peak = abs;
            sumSq += s * s;
        }
        float rms = (float) Math.sqrt(sumSq / samples.length);
        if (!Float.isFinite(rms)) rms = 0.0f;
        if (!Float.isFinite(peak)) peak = 0.0f;
        return new float[] {rms, peak};
    }

    /**
     * Strips Whisper non-speech bracket/paren tags and suppresses empty punctuation or
     * low-energy / no-speech Whisper silence hallucinations ({@code "you"}, {@code "thank you"},
     * {@code "thanks for watching"}, {@code "mbc"}, etc.).
     */
    public static String filterHallucinations(String raw, float rms, boolean vadSawSpeech) {
        if (raw == null) return "";
        String s = Normalizer.normalize(raw, Normalizer.Form.NFC);
        s = ANGLE_TAG_RE.matcher(s).replaceAll(" ");
        s = BRACKET_TAG_RE.matcher(s).replaceAll(" ");
        s = PAREN_NOISE_RE.matcher(s).replaceAll(" ");
        s = STAR_ACTION_RE.matcher(s).replaceAll(" ");
        s = MUSIC_NOTE_RE.matcher(s).replaceAll(" ");
        s = WHITESPACE_RE.matcher(s).replaceAll(" ").trim();
        if (s.isEmpty()) return "";

        boolean hasLetterOrDigit = false;
        for (int i = 0; i < s.length(); ) {
            int cp = s.codePointAt(i);
            if (Character.isLetterOrDigit(cp)) {
                hasLetterOrDigit = true;
                break;
            }
            i += Character.charCount(cp);
        }
        if (!hasLetterOrDigit) return "";

        String normalizedPhrase = STRIP_PUNCT_RE.matcher(s).replaceAll(" ").trim().toLowerCase(Locale.ROOT);
        if (normalizedPhrase.isEmpty()) return "";

        boolean lowEnergyOrNoSpeech = !vadSawSpeech || rms < LOW_ENERGY_HALLUCINATION_RMS;
        if (lowEnergyOrNoSpeech) {
            if (SILENCE_HALLUCINATIONS.contains(normalizedPhrase)) {
                return "";
            }
            if (normalizedPhrase.startsWith("subtitles by ")
                    || normalizedPhrase.startsWith("captions by ")
                    || normalizedPhrase.startsWith("translated by ")
                    || normalizedPhrase.contains("amara org")) {
                return "";
            }
            if (!vadSawSpeech && rms < 0.008f) {
                int words = normalizedPhrase.split(" ").length;
                if (words <= 2) {
                    return "";
                }
            }
        }
        return s;
    }

    static String sanitizePrompt(String vocabPrompt) {
        if (vocabPrompt == null) return "";
        String clean = vocabPrompt.replace('\r', ' ').replace('\n', ' ').trim();
        if (clean.length() > MAX_PROMPT_CHARS) {
            clean = clean.substring(0, MAX_PROMPT_CHARS);
        }
        return clean;
    }
}
