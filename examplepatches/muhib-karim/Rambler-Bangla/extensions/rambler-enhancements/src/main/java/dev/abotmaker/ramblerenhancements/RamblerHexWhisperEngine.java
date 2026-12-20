/*
 * On-device whisper.cpp GGML speech engine adapted from Anomaly Hex (MIT) with silence/VAD/hallucination guards.
 *
 * Copyright (C) 2025-2026 Anomaly / Hex contributors (MIT License)
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the MIT / GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import com.k2fsa.sherpa.onnx.Vad;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.regex.Pattern;

/** Thread-safe lifecycle wrapper around {@link RamblerHexWhisperNative} ({@code libhexspeech.so}). */
public final class RamblerHexWhisperEngine implements Closeable {
    public static final int SAMPLE_RATE = 16_000;
    public static final float MIN_SPEECH_RMS = 0.004f, MIN_SPEECH_PEAK = 0.015f;
    private static final float LOW_ENERGY_HALLUCINATION_RMS = 0.015f;
    private static final int MAX_PROMPT_CHARS = 400;

    /** Exact 99-language Whisper allowlist supported by whisper.cpp (plus {@code "auto"}). */
    public static final Set<String> WHISPER_LANGUAGES = Set.of((
            "en,zh,de,es,ru,ko,fr,ja,pt,tr,pl,ca,nl,ar,sv,it,id,hi,fi,vi,he,uk,el,ms,cs,ro,da,hu,ta,no,"
            + "th,ur,hr,bg,lt,la,mi,ml,cy,sk,te,fa,lv,bn,sr,az,sl,kn,et,mk,br,eu,is,hy,ne,mn,bs,kk,sq,sw,"
            + "gl,mr,pa,si,km,sn,yo,so,af,oc,ka,be,tg,sd,gu,am,yi,lo,uz,fo,ht,ps,tk,nn,mt,sa,lb,my,bo,tl,"
            + "mg,as,tt,haw,ln,ha,ba,jw,su").split(","));

    private static final Set<String> SILENCE_HALLUCINATIONS = Set.of(
            "you", "thank you", "thanks", "thanks for watching", "thank you for watching",
            "thanks for listening", "thank you for listening", "please subscribe", "subscribe",
            "like and subscribe", "see you next time", "bye", "bye bye", "goodbye",
            "mbc", "mbc news", "subtitles by", "amara org", "the end",
            "hmm", "hm", "uh", "um", "mhm", "huh", "ah", "oh", "eh");

    private static final Pattern BRACKET_TAG_RE = Pattern.compile("\\[[^\\]]{1,48}\\]"),
            ANGLE_TAG_RE = Pattern.compile("<\\|[^|>]{1,48}\\|>"),
            PAREN_NOISE_RE = Pattern.compile("\\((?i:[^)]*(?:noise|music|silence|applause|laughter|inaudible|blank[ _]?audio|sound|cough|sigh|breath(?:ing)?|static|buzz(?:ing)?|clicking|humming|wind|rain|bell|ringing|beeping|panting|groan(?:ing)?|foreign)[^)]*)\\)"),
            STAR_ACTION_RE = Pattern.compile("\\*(?i:[^*]*(?:noise|music|silence|cough|sigh|laugh|applause|breath)[^*]*)\\*"),
            MUSIC_NOTE_RE = Pattern.compile("[\\u266A\\u266B\\u266C\\uD83C\\uDFB5\\uD83C\\uDFB6]+"),
            WHITESPACE_RE = Pattern.compile("\\s+"), STRIP_PUNCT_RE = Pattern.compile("[\\p{P}\\p{S}\\s]+");

    private static final AtomicLong JOB_SEQ = new AtomicLong(1L);
    private static final AtomicReference<RamblerHexWhisperEngine> ACTIVE_ENGINE = new AtomicReference<>();

    private final Object engineLock = new Object();
    private final AtomicLong activeJobId = new AtomicLong(0L), lastAbortedJobId = new AtomicLong(0L);
    private final String packId; private final boolean smallModel; private final int threads; private final long fastCoreMask;
    private long ctxHandle; private Vad vad; private volatile boolean closed;

    private RamblerHexWhisperEngine(long h, Vad vad, String id, boolean small, int th, long mask) {
        ctxHandle = h; this.vad = vad; packId = id; smallModel = small; threads = th; fastCoreMask = mask;
    }

    public String getPackId() { return packId; }
    public boolean isSmallModel() { return smallModel; }
    public int getThreads() { return threads; }
    public long getFastCoreMask() { return fastCoreMask; }

    /** Detects performance cores from {@code /sys/devices/system/cpu/cpuN/cpufreq/cpuinfo_max_freq}. */
    public static long detectFastCoreMask() {
        int cores = Math.min(63, Math.max(1, Runtime.getRuntime().availableProcessors())), valid = 0;
        long[] freqs = new long[cores]; long top = 0L;
        for (int i = 0; i < cores; i++) {
            File f = new File("/sys/devices/system/cpu/cpu" + i + "/cpufreq/cpuinfo_max_freq");
            if (!f.isFile()) continue;
            try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
                String line = br.readLine();
                long freq = line != null ? Long.parseLong(line.trim()) : 0L;
                if (freq > 0L) { freqs[i] = freq; valid++; if (freq > top) top = freq; }
            } catch (Throwable ignored) {}
        }
        if (valid < 2 || top <= 0L) return 0L;
        long thresh = (top * 3L) / 4L, mask = 0L, first = -1L; boolean allEq = true;
        for (int i = 0; i < cores; i++) if (freqs[i] > 0L) {
            if (first < 0L) first = freqs[i]; else if (freqs[i] != first) allEq = false;
            if (freqs[i] >= thresh) mask |= (1L << i);
        }
        return allEq ? 0L : mask;
    }

    public static int resolveThreads(long mask) {
        return mask != 0L ? Math.max(2, Math.min(4, Long.bitCount(mask))) : RamblerSherpaAsrEngine.resolvePerformanceThreads();
    }

    /** Enforces the Whisper 99-language allowlist, preserving up to 3 comma-separated valid codes (e.g. {@code "bn,en"}). */
    public static String normalizeWhisperLanguage(String rawLang) {
        if (rawLang == null) return "auto";
        String trimmed = rawLang.trim();
        if (trimmed.isEmpty()) return "auto";
        if (trimmed.indexOf(',') < 0) return normalizeSingleWhisperLanguage(trimmed);
        ArrayList<String> valid = new ArrayList<>(3);
        for (String part : trimmed.split(",")) {
            String single = normalizeSingleWhisperLanguage(part);
            if (!"auto".equals(single) && !valid.contains(single)) {
                valid.add(single);
                if (valid.size() >= 3) break;
            }
        }
        return valid.isEmpty() ? "auto" : String.join(",", valid);
    }

    private static String normalizeSingleWhisperLanguage(String rawLang) {
        if (rawLang == null) return "auto";
        String c = rawLang.trim().toLowerCase(Locale.US).replace('_', '-');
        if (c.isEmpty() || "auto".equals(c) || "detect".equals(c)) return "auto";
        if (WHISPER_LANGUAGES.contains(c)) return c;
        int d = c.indexOf('-'); String base = d > 0 ? c.substring(0, d) : c;
        base = switch (base) { case "iw" -> "he"; case "in" -> "id"; case "ji" -> "yi"; case "jv" -> "jw"; case "nb" -> "no"; default -> base; };
        return WHISPER_LANGUAGES.contains(base) ? base : "auto";
    }

    public static RamblerHexWhisperEngine open(Context ctx, RamblerDirectAsrModelManager.ModelPackDescriptor pack, File packDir, File sileroVadOnnx) {
        if (!RamblerOfflineNativeLoader.ensureHexSpeechLoaded(ctx)) throw new IllegalStateException("HexSpeech native runtime unavailable: " + RamblerOfflineNativeLoader.getLastError());
        if (pack == null || packDir == null || !packDir.isDirectory()) throw new IllegalArgumentException("Hex Whisper pack directory is unavailable.");
        File modelFile;
        try { modelFile = resolveModelFile(pack, packDir); }
        catch (FileNotFoundException miss) { throw new IllegalStateException(miss.getMessage(), miss); }
        long fastMask = detectFastCoreMask(); int th = resolveThreads(fastMask);
        long handle = RamblerHexWhisperNative.load(null, modelFile.getAbsolutePath());
        if (handle == 0L) throw new IllegalStateException("Failed to load Hex Whisper GGML model: " + modelFile.getName());
        try { RamblerHexWhisperNative.threadPool(handle, th, fastMask); } catch (Throwable ignored) {}
        return new RamblerHexWhisperEngine(handle, RamblerSherpaAsrEngine.openSileroVad(ctx, sileroVadOnnx, true),
                pack.id, pack.id.contains("small") || modelFile.getName().contains("small"), th, fastMask);
    }

    private static File resolveModelFile(RamblerDirectAsrModelManager.ModelPackDescriptor pack, File dir) throws FileNotFoundException {
        if (pack.requiredFiles != null) for (String rel : pack.requiredFiles) {
            if (rel == null || rel.trim().isEmpty()) continue;
            File cand = new File(dir, rel); if (cand.isFile() && cand.length() > 0L) return cand;
        }
        return new File(RamblerSherpaAsrEngine.resolveFirstExisting(dir, "ggml-tiny-q5_1.bin", "ggml-base-q5_1.bin", "ggml-small-q5_1.bin", "model.bin"));
    }

    public String transcribePcm16(short[] pcm16, int count, String language, boolean translate, String vocabPrompt, boolean useVad) {
        if (closed || pcm16 == null || count <= 0) return "";
        int n = Math.min(count, pcm16.length); if (n < 1600) return "";
        float[] stats = computeRmsAndPeak(pcm16, n); float rms = stats[0], peak = stats[1];
        if (rms < MIN_SPEECH_RMS || peak < MIN_SPEECH_PEAK) return "";
        long jobId = JOB_SEQ.getAndIncrement(); activeJobId.set(jobId); ACTIVE_ENGINE.set(this);
        try {
            String safeLang = normalizeWhisperLanguage(language), safePrompt = sanitizePrompt(vocabPrompt);
            short[] dec = pcm16; int decCnt = n; boolean vadSaw = rms >= LOW_ENERGY_HALLUCINATION_RMS;
            synchronized (engineLock) {
                if (closed || ctxHandle == 0L || lastAbortedJobId.get() == jobId) return "";
                if (useVad && vad != null && n >= RamblerSherpaAsrEngine.VAD_WINDOW_SIZE) {
                    List<float[]> segs = RamblerSherpaAsrEngine.extractVadSpeechSegments(vad, RamblerSherpaAsrEngine.pcm16ToFloats(pcm16, n));
                    if (segs.isEmpty()) { vadSaw = false; if (rms < 0.025f) return ""; }
                    else { vadSaw = true; short[] j = joinFloatSegmentsToPcm16(segs); if (j.length >= 800) { dec = j; decCnt = j.length; } }
                }
                if (closed || ctxHandle == 0L || lastAbortedJobId.get() == jobId) return "";
                byte[] raw = RamblerHexWhisperNative.decode(ctxHandle, smallModel, dec, decCnt, threads, safeLang, translate, safePrompt, jobId);
                return (raw == null || raw.length == 0 || lastAbortedJobId.get() == jobId) ? ""
                        : filterHallucinations(new String(raw, StandardCharsets.UTF_8), rms, vadSaw);
            }
        } finally { activeJobId.compareAndSet(jobId, 0L); ACTIVE_ENGINE.compareAndSet(this, null); }
    }

    private static short[] joinFloatSegmentsToPcm16(List<float[]> segs) {
        int tot = 0, dst = 0; for (float[] seg : segs) tot += seg.length;
        short[] joined = new short[tot];
        for (float[] seg : segs) for (float s : seg) joined[dst++] = (short) Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, Math.round(s * 32768.0f)));
        return joined;
    }

    /** Aborts the active decode job on this engine without acquiring the decode lock. */
    public void abortActiveJob() {
        long job = activeJobId.get();
        if (job != 0L) { lastAbortedJobId.set(job); if (RamblerOfflineNativeLoader.isHexSpeechLoaded()) try { RamblerHexWhisperNative.abort(job); } catch (Throwable ignored) {} }
    }
    public static void abortActive() { RamblerHexWhisperEngine a = ACTIVE_ENGINE.get(); if (a != null) a.abortActiveJob(); }

    public boolean reconfigureThreadPool(int requestedThreads) {
        synchronized (engineLock) { return !closed && ctxHandle != 0L && RamblerHexWhisperNative.threadPool(ctxHandle, Math.max(1, Math.min(8, requestedThreads)), fastCoreMask); }
    }

    public long[] getTimings() {
        if (!RamblerOfflineNativeLoader.isHexSpeechLoaded()) return new long[0];
        try { long[] t = RamblerHexWhisperNative.timings(); return t != null ? t : new long[0]; } catch (Throwable ignored) { return new long[0]; }
    }

    @Override public void close() {
        closed = true; abortActiveJob();
        synchronized (engineLock) {
            ACTIVE_ENGINE.compareAndSet(this, null);
            try { if (vad != null) { vad.release(); vad = null; } }
            finally { if (ctxHandle != 0L) { long h = ctxHandle; ctxHandle = 0L; try { RamblerHexWhisperNative.free(h); } catch (Throwable ignored) {} } }
        }
    }

    /** Zero-allocation RMS and peak computation on hot capture frames. */
    public static float[] computeRmsAndPeak(short[] samples, int count) {
        if (samples == null || count <= 0) return new float[] {0.0f, 0.0f};
        int n = Math.min(count, samples.length); if (n <= 0) return new float[] {0.0f, 0.0f};
        double sumSq = 0.0; float peak = 0.0f;
        for (int i = 0; i < n; i++) {
            float s = samples[i] / 32768.0f, abs = s < 0f ? -s : s;
            if (abs > peak) peak = abs;
            sumSq += s * s;
        }
        float rms = (float) Math.sqrt(sumSq / n);
        return new float[] {Float.isFinite(rms) ? rms : 0.0f, Float.isFinite(peak) ? peak : 0.0f};
    }

    public static float[] computeRmsAndPeak(float[] samples) {
        if (samples == null || samples.length == 0) return new float[] {0.0f, 0.0f};
        double sumSq = 0.0; float peak = 0.0f;
        for (float s : samples) {
            if (!Float.isFinite(s)) continue;
            float abs = Math.abs(s); if (abs > peak) peak = abs; sumSq += s * s;
        }
        float rms = (float) Math.sqrt(sumSq / samples.length);
        return new float[] {Float.isFinite(rms) ? rms : 0.0f, Float.isFinite(peak) ? peak : 0.0f};
    }

    public static String filterHallucinations(String raw, float rms, boolean vadSawSpeech) {
        if (raw == null) return "";
        String s = Normalizer.normalize(raw, Normalizer.Form.NFC).replace("\uFFFD", "");
        s = ANGLE_TAG_RE.matcher(s).replaceAll(" "); s = BRACKET_TAG_RE.matcher(s).replaceAll(" ");
        s = PAREN_NOISE_RE.matcher(s).replaceAll(" "); s = STAR_ACTION_RE.matcher(s).replaceAll(" ");
        s = MUSIC_NOTE_RE.matcher(s).replaceAll(" "); s = WHITESPACE_RE.matcher(s).replaceAll(" ").trim();
        if (s.isEmpty() || !hasAlnum(s) || isDegenerateRepetitionLoop(s)) return "";
        String phrase = STRIP_PUNCT_RE.matcher(s).replaceAll(" ").trim().toLowerCase(Locale.ROOT);
        if (phrase.isEmpty()) return "";
        if (!vadSawSpeech || rms < LOW_ENERGY_HALLUCINATION_RMS) {
            if (SILENCE_HALLUCINATIONS.contains(phrase) || phrase.startsWith("subtitles by ") || phrase.startsWith("captions by ")
                    || phrase.startsWith("translated by ") || phrase.contains("amara org")) return "";
            if (!vadSawSpeech && rms < 0.008f && phrase.split(" ").length <= 2) return "";
        }
        return s;
    }

    static boolean isDegenerateRepetitionLoop(String s) {
        if (s == null || s.length() < 12) return false;
        int[] cps = s.codePoints().filter(cp -> {
            int t = Character.getType(cp);
            return Character.isLetterOrDigit(cp) || t == Character.NON_SPACING_MARK || t == Character.COMBINING_SPACING_MARK;
        }).toArray();
        int n = cps.length;
        if (n < 12) return false;
        for (int pLen = 1; pLen <= 6; pLen++) {
            for (int start = 0; start <= n - pLen * 6; start++) {
                int reps = 1;
                while (start + (reps + 1) * pLen <= n) {
                    boolean match = true;
                    for (int k = 0; k < pLen; k++) {
                        if (cps[start + k] != cps[start + reps * pLen + k]) { match = false; break; }
                    }
                    if (!match) break;
                    reps++;
                }
                if (reps >= 6 && reps * pLen * 2 >= n) return true;
            }
        }
        return false;
    }

    private static boolean hasAlnum(String s) {
        for (int i = 0, cp; i < s.length(); i += Character.charCount(cp)) { cp = s.codePointAt(i); if (Character.isLetterOrDigit(cp)) return true; }
        return false;
    }

    static String sanitizePrompt(String vocabPrompt) {
        if (vocabPrompt == null) return "";
        String clean = vocabPrompt.replace('\r', ' ').replace('\n', ' ').trim();
        return clean.length() > MAX_PROMPT_CHARS ? clean.substring(0, MAX_PROMPT_CHARS) : clean;
    }
}
