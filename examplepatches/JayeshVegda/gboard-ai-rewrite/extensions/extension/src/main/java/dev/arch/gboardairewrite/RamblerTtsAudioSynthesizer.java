package dev.arch.gboardairewrite;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Generates and disk-caches offline 16 kHz, 16-bit signed mono PCM voice commands via Android's
 * {@link TextToSpeech#synthesizeToFile} (zero speaker output, zero microphone access) so Rambler's
 * native {@code NewS3Recognizer} ({@code gboard_gemini_v3_streaming_voice_edit_mul}) can be invoked
 * headlessly in one tap.
 */
public final class RamblerTtsAudioSynthesizer {
    private static final String TAG = "GboardAiRewrite";
    private static final String CACHE_DIR_NAME = "ai_rewrite_tts";
    private static final int MAX_CACHE_FILES = 32;
    private static final int TARGET_SAMPLE_RATE = 16000;
    private static final float SPEECH_RATE = 1.65f;
    private static final long INIT_TIMEOUT_MS = 6000L;
    private static final long SYNTH_TIMEOUT_MS = 8000L;
    private static final int MAX_SPOKEN_INSTRUCTION_CHARS = 140;

    // 60 ms lead + 140 ms trail silence at 16 kHz mono 16-bit keeps VAD fast and clean.
    private static final int LEAD_SILENCE_SAMPLES = 960;
    private static final int TRAIL_SILENCE_SAMPLES = 2240;
    private static final int SILENCE_THRESHOLD_ABS = 180;
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private static final Object TTS_LOCK = new Object();
    private static TextToSpeech cachedTts;
    private static volatile boolean ttsReady = false;
    private static volatile CompletableFuture<Boolean> ttsInitFuture;
    private static final Map<String, CompletableFuture<Void>> IN_FLIGHT_UTTERANCES =
            new ConcurrentHashMap<>();
    private static final ExecutorService PREWARM_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "ai-rewrite-tts-prewarm");
        t.setDaemon(true);
        return t;
    });
    private static final Set<String> QUEUED_PREWARM_KEYS =
            ConcurrentHashMap.newKeySet();

    private RamblerTtsAudioSynthesizer() {
    }

    /**
     * Builds a short, natural voice-edit command spoken to Rambler S3 so ASR+LLM runs quickly.
     * The full custom instruction is always also passed in {@code <custom_instruction>}.
     */
    public static String buildSpokenCommand(String instruction) {
        String clean = instruction == null ? "" : instruction.replaceAll("\\s+", " ").trim();
        if (clean.isEmpty()) {
            return "Rewrite this cleanly.";
        }
        if (clean.length() > MAX_SPOKEN_INSTRUCTION_CHARS) {
            return "Rewrite all existing text using my custom instruction.";
        }
        String lower = clean.toLowerCase(Locale.US);
        boolean startsWithVerb = lower.startsWith("rephrase")
                || lower.startsWith("rewrite")
                || lower.startsWith("translate")
                || lower.startsWith("make ")
                || lower.startsWith("fix ")
                || lower.startsWith("polish")
                || lower.startsWith("convert")
                || lower.startsWith("improve")
                || lower.startsWith("shorten")
                || lower.startsWith("expand")
                || lower.startsWith("sound ")
                || lower.startsWith("change ")
                || lower.startsWith("turn ");
        if (startsWithVerb) {
            boolean mentionsTarget = lower.contains("this")
                    || lower.contains("text")
                    || lower.contains(" it")
                    || lower.contains("message");
            return mentionsTarget ? clean : clean + " the existing text.";
        }
        return "Rewrite the existing text: " + clean;
    }

    /**
     * Quietly warms the on-disk PCM cache when the keyboard opens or a user picks a prompt.
     */
    public static void prewarmActivePromptAsync(Context context) {
        if (context == null) {
            return;
        }
        if (!PromptConfigStore.BACKEND_RAMBLER_TTS.equals(
                PromptConfigStore.readRewriteBackend(context))) {
            return;
        }
        PromptConfigStore.ActivePrompt active = PromptConfigStore.resolveActivePrompt(context);
        prewarmAsync(context, active.instruction);
    }

    /**
     * Quietly warms the active prompt plus all quick presets into the on-disk PCM cache when the
     * keyboard opens so subsequent 1-tap or preset rewrites hit disk with ~0 ms TTS wait.
     */
    public static void prewarmActiveAndPresetsAsync(Context context) {
        if (context == null) {
            return;
        }
        if (!PromptConfigStore.BACKEND_RAMBLER_TTS.equals(
                PromptConfigStore.readRewriteBackend(context))) {
            return;
        }
        List<String> instructions = new ArrayList<>();
        PromptConfigStore.ActivePrompt active = PromptConfigStore.resolveActivePrompt(context);
        if (active != null && active.instruction != null) {
            instructions.add(active.instruction);
        }
        for (PromptConfigStore.PresetPrompt preset : PromptConfigStore.readQuickPresets(context)) {
            if (preset != null && preset.instruction != null) {
                instructions.add(preset.instruction);
            }
        }
        prewarmInstructionsAsync(context, instructions);
    }

    /**
     * Quietly warms the on-disk PCM cache when a user selects or saves a prompt.
     */
    public static void prewarmAsync(Context context, String instruction) {
        if (context == null || instruction == null) {
            return;
        }
        prewarmInstructionsAsync(context, Arrays.asList(instruction));
    }

    private static void prewarmInstructionsAsync(Context context, List<String> instructions) {
        if (context == null || instructions == null || instructions.isEmpty()) {
            return;
        }
        final Context appContext = context.getApplicationContext() != null
                ? context.getApplicationContext()
                : context;
        final float speechRate = PromptConfigStore.readTtsSpeechRate(appContext);
        final Set<String> toWarm = new LinkedHashSet<>();
        for (String instr : instructions) {
            if (instr == null || instr.trim().isEmpty()) {
                continue;
            }
            String spoken = buildSpokenCommand(instr);
            if (!isCached(appContext, speechRate, spoken)) {
                String key = cacheKeyForPhrase(speechRate, spoken);
                if (QUEUED_PREWARM_KEYS.add(key)) {
                    toWarm.add(spoken);
                }
            }
        }
        if (toWarm.isEmpty()) {
            return;
        }
        PREWARM_EXECUTOR.execute(() -> {
            for (String spoken : toWarm) {
                String key = cacheKeyForPhrase(speechRate, spoken);
                try {
                    synthesize16kMonoPcm(appContext, spoken);
                } catch (Throwable ignored) {
                    // Prewarm is best-effort only.
                } finally {
                    QUEUED_PREWARM_KEYS.remove(key);
                }
            }
        });
    }

    static boolean isCached(Context context, String spokenPhrase) {
        return isCached(context, PromptConfigStore.readTtsSpeechRate(context), spokenPhrase);
    }

    static boolean isCached(Context context, float speechRate, String spokenPhrase) {
        if (context == null || spokenPhrase == null) {
            return false;
        }
        String phrase = spokenPhrase.trim();
        if (phrase.isEmpty()) {
            return false;
        }
        File cacheDir = new File(context.getCacheDir(), CACHE_DIR_NAME);
        File pcmFile = new File(cacheDir, cacheKeyForPhrase(speechRate, phrase) + ".pcm");
        return pcmFile.isFile() && pcmFile.length() >= 6400;
    }

    public static int countCachedFiles(Context context) {
        if (context == null) {
            return 0;
        }
        File cacheDir = new File(context.getCacheDir(), CACHE_DIR_NAME);
        File[] files = cacheDir.listFiles((dir, name) -> name.endsWith(".pcm"));
        return files == null ? 0 : files.length;
    }

    public static int clearCache(Context context) {
        if (context == null) {
            return 0;
        }
        File cacheDir = new File(context.getCacheDir(), CACHE_DIR_NAME);
        File[] files = cacheDir.listFiles((dir, name) -> name.endsWith(".pcm"));
        if (files == null) {
            return 0;
        }
        int deleted = 0;
        for (File f : files) {
            if (f.delete()) {
                deleted++;
            }
        }
        QUEUED_PREWARM_KEYS.clear();
        return deleted;
    }

    private static String cacheKeyForPhrase(float speechRate, String phrase) {
        return sha256Hex(String.format(Locale.US, "v2|%.2f|%s", speechRate, phrase));
    }

    /**
     * Returns raw 16 kHz 16-bit signed little-endian mono PCM for {@code spokenPhrase}, serving from
     * disk cache when already synthesized.
     */
    public static byte[] synthesize16kMonoPcm(Context context, String spokenPhrase)
            throws IOException {
        if (context == null) {
            throw new IOException("Context is null");
        }
        String phrase = spokenPhrase == null ? "" : spokenPhrase.trim();
        if (phrase.isEmpty()) {
            throw new IOException("Spoken command is empty");
        }

        File cacheDir = new File(context.getCacheDir(), CACHE_DIR_NAME);
        if (!cacheDir.exists() && !cacheDir.mkdirs() && !cacheDir.isDirectory()) {
            throw new IOException("Failed creating TTS cache directory");
        }

        final float speechRate = PromptConfigStore.readTtsSpeechRate(context);
        String key = cacheKeyForPhrase(speechRate, phrase);
        File pcmFile = new File(cacheDir, key + ".pcm");
        byte[] cached = readExistingPcm(pcmFile);
        if (cached != null && cached.length >= 6400) {
            return cached;
        }

        TextToSpeech tts = ensureTtsReady(context, speechRate);
        File tempWav = File.createTempFile("tts_" + key.substring(0, 8) + "_", ".wav", cacheDir);
        try {
            String utteranceId = "ai_rw_" + UUID.randomUUID();
            CompletableFuture<Void> done = new CompletableFuture<>();
            IN_FLIGHT_UTTERANCES.put(utteranceId, done);

            Bundle params = new Bundle();
            int rc;
            synchronized (TTS_LOCK) {
                configureTts(tts, speechRate);
                rc = tts.synthesizeToFile(phrase, params, tempWav, utteranceId);
            }
            if (rc != TextToSpeech.SUCCESS) {
                throw new IOException("TextToSpeech.synthesizeToFile returned error code " + rc);
            }

            try {
                done.get(SYNTH_TIMEOUT_MS, TimeUnit.MILLISECONDS);
            } catch (Exception err) {
                throw new IOException("TTS synthesis timed out or failed: " + err.getMessage(), err);
            } finally {
                IN_FLIGHT_UTTERANCES.remove(utteranceId);
            }

            byte[] wavBytes = readFileBytes(tempWav);
            byte[] pcmBytes = wavTo16kMonoPcm(wavBytes);
            if (pcmBytes.length < 3200) {
                throw new IOException("Synthesized PCM audio is empty (" + pcmBytes.length + " B)");
            }

            writeCacheAtomically(cacheDir, pcmFile, pcmBytes);
            return pcmBytes;
        } finally {
            if (tempWav.exists()) {
                //noinspection ResultOfMethodCallIgnored
                tempWav.delete();
            }
        }
    }

    /**
     * Parses a standard RIFF PCM WAV buffer, mixes stereo/multi-channel audio down to mono,
     * resamples linearly to 16,000 Hz 16-bit signed LE PCM, and pads clean VAD silence margins.
     */
    static byte[] wavTo16kMonoPcm(byte[] wavBytes) throws IOException {
        if (wavBytes == null || wavBytes.length < 44) {
            throw new IOException("Invalid WAV file (too small)");
        }
        if (wavBytes[0] != 'R' || wavBytes[1] != 'I' || wavBytes[2] != 'F' || wavBytes[3] != 'F'
                || wavBytes[8] != 'W' || wavBytes[9] != 'A' || wavBytes[10] != 'V' || wavBytes[11] != 'E') {
            throw new IOException("Invalid RIFF/WAVE header");
        }

        int channels = 0;
        int sampleRate = 0;
        int bitsPerSample = 0;
        int audioFormat = 0;
        int dataOffset = -1;
        int dataLength = 0;

        int pos = 12;
        while (pos + 8 <= wavBytes.length) {
            String chunkId = new String(wavBytes, pos, 4, StandardCharsets.US_ASCII);
            int chunkSize = readIntLE(wavBytes, pos + 4);
            pos += 8;
            if (chunkSize < 0 || pos + chunkSize > wavBytes.length) {
                if ("data".equals(chunkId) && pos < wavBytes.length) {
                    dataOffset = pos;
                    dataLength = wavBytes.length - pos;
                }
                break;
            }
            if ("fmt ".equals(chunkId) && chunkSize >= 16) {
                audioFormat = readUShortLE(wavBytes, pos);
                channels = readUShortLE(wavBytes, pos + 2);
                sampleRate = readIntLE(wavBytes, pos + 4);
                bitsPerSample = readUShortLE(wavBytes, pos + 14);
            } else if ("data".equals(chunkId)) {
                dataOffset = pos;
                dataLength = chunkSize;
                break;
            }
            pos += chunkSize + (chunkSize & 1);
        }

        if (audioFormat != 1 || channels <= 0 || sampleRate <= 0 || (bitsPerSample != 16 && bitsPerSample != 8)) {
            throw new IOException("Unsupported WAV format: fmt=" + audioFormat
                    + " ch=" + channels + " rate=" + sampleRate + " bits=" + bitsPerSample);
        }
        if (dataOffset < 0 || dataLength <= 0) {
            throw new IOException("WAV missing PCM data chunk");
        }

        int bytesPerSample = bitsPerSample / 8;
        int frameBytes = channels * bytesPerSample;
        int frameCount = dataLength / frameBytes;
        if (frameCount <= 0) {
            return new byte[0];
        }

        short[] mono = new short[frameCount];
        for (int i = 0; i < frameCount; i++) {
            int base = dataOffset + (i * frameBytes);
            int sum = 0;
            for (int c = 0; c < channels; c++) {
                int sOff = base + (c * bytesPerSample);
                int sample;
                if (bitsPerSample == 16) {
                    sample = (short) ((wavBytes[sOff] & 0xFF) | ((wavBytes[sOff + 1] & 0xFF) << 8));
                } else {
                    sample = ((wavBytes[sOff] & 0xFF) - 128) << 8;
                }
                sum += sample;
            }
            mono[i] = (short) (sum / channels);
        }

        short[] resampled = sampleRate == TARGET_SAMPLE_RATE
                ? mono
                : resampleLinear(mono, sampleRate, TARGET_SAMPLE_RATE);

        int firstSpeech = -1;
        int lastSpeech = -1;
        for (int i = 0; i < resampled.length; i++) {
            if (Math.abs((int) resampled[i]) >= SILENCE_THRESHOLD_ABS) {
                if (firstSpeech < 0) {
                    firstSpeech = i;
                }
                lastSpeech = i;
            }
        }
        if (firstSpeech < 0) {
            return new byte[0];
        }

        int coreLen = (lastSpeech - firstSpeech) + 1;
        int totalSamples = LEAD_SILENCE_SAMPLES + coreLen + TRAIL_SILENCE_SAMPLES;
        byte[] pcmOut = new byte[totalSamples * 2];
        for (int i = 0; i < coreLen; i++) {
            short v = resampled[firstSpeech + i];
            int outIdx = (LEAD_SILENCE_SAMPLES + i) * 2;
            pcmOut[outIdx] = (byte) (v & 0xFF);
            pcmOut[outIdx + 1] = (byte) ((v >>> 8) & 0xFF);
        }
        return pcmOut;
    }

    private static short[] resampleLinear(short[] src, int srcRate, int dstRate) {
        int outLen = Math.max(1, (int) Math.round(((long) src.length * (double) dstRate) / (double) srcRate));
        short[] dst = new short[outLen];
        double ratio = (double) (src.length - 1) / Math.max(1, outLen - 1);
        for (int i = 0; i < outLen; i++) {
            double srcPos = i * ratio;
            int idx0 = (int) srcPos;
            int idx1 = Math.min(idx0 + 1, src.length - 1);
            double frac = srcPos - idx0;
            double interp = (src[idx0] * (1.0 - frac)) + (src[idx1] * frac);
            dst[i] = (short) Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, Math.round(interp)));
        }
        return dst;
    }

    private static TextToSpeech ensureTtsReady(Context context, float speechRate) throws IOException {
        CompletableFuture<Boolean> initFuture;
        synchronized (TTS_LOCK) {
            if (cachedTts != null && ttsReady) {
                return cachedTts;
            }
            if (cachedTts == null || (ttsInitFuture != null && ttsInitFuture.isDone() && !ttsReady)) {
                if (cachedTts != null) {
                    try {
                        cachedTts.shutdown();
                    } catch (Throwable ignored) {
                    }
                    cachedTts = null;
                }
                final CompletableFuture<Boolean> pending = new CompletableFuture<>();
                ttsInitFuture = pending;
                final AtomicBoolean resolved = new AtomicBoolean(false);
                final Context appContext = context.getApplicationContext() != null
                        ? context.getApplicationContext()
                        : context;
                final TextToSpeech[] holder = new TextToSpeech[1];
                final UtteranceProgressListener utteranceListener = new UtteranceProgressListener() {
                    @Override
                    public void onStart(String utteranceId) {
                    }

                    @Override
                    public void onDone(String utteranceId) {
                        CompletableFuture<Void> f = IN_FLIGHT_UTTERANCES.remove(utteranceId);
                        if (f != null) {
                            f.complete(null);
                        }
                    }

                    @Override
                    public void onError(String utteranceId) {
                        onError(utteranceId, TextToSpeech.ERROR);
                    }

                    @Override
                    public void onError(String utteranceId, int errorCode) {
                        CompletableFuture<Void> f = IN_FLIGHT_UTTERANCES.remove(utteranceId);
                        if (f != null) {
                            f.completeExceptionally(new IOException("TTS error " + errorCode));
                        }
                    }
                };

                final CompletableFuture<TextToSpeech> createdFuture = new CompletableFuture<>();
                Runnable createTask = () -> {
                    try {
                        TextToSpeech engine = new TextToSpeech(appContext, status -> {
                            boolean ok = (status == TextToSpeech.SUCCESS);
                            ttsReady = ok;
                            if (ok) {
                                synchronized (TTS_LOCK) {
                                    if (cachedTts != null) {
                                        configureTts(cachedTts, speechRate);
                                    }
                                }
                            }
                            if (resolved.compareAndSet(false, true)) {
                                pending.complete(ok);
                            }
                        });
                        engine.setOnUtteranceProgressListener(utteranceListener);
                        holder[0] = engine;
                        createdFuture.complete(engine);
                    } catch (Throwable err) {
                        if (resolved.compareAndSet(false, true)) {
                            pending.complete(false);
                        }
                        createdFuture.completeExceptionally(err);
                    }
                };

                if (Looper.myLooper() == Looper.getMainLooper()) {
                    createTask.run();
                } else {
                    MAIN_HANDLER.post(createTask);
                }
                try {
                    cachedTts = createdFuture.get(INIT_TIMEOUT_MS, TimeUnit.MILLISECONDS);
                } catch (Exception err) {
                    throw new IOException("Failed creating TextToSpeech on main looper", err);
                }
            }
            initFuture = ttsInitFuture;
        }

        try {
            Boolean ok = initFuture.get(INIT_TIMEOUT_MS, TimeUnit.MILLISECONDS);
            if (!Boolean.TRUE.equals(ok)) {
                throw new IOException("Android TextToSpeech initialization failed");
            }
        } catch (IOException e) {
            throw e;
        } catch (Exception e) {
            throw new IOException("Timed out waiting for Android TextToSpeech", e);
        }

        synchronized (TTS_LOCK) {
            if (cachedTts == null || !ttsReady) {
                throw new IOException("Android TextToSpeech unavailable");
            }
            configureTts(cachedTts, speechRate);
            return cachedTts;
        }
    }

    private static void configureTts(TextToSpeech tts, float speechRate) {
        try {
            int langResult = tts.setLanguage(Locale.US);
            if (langResult == TextToSpeech.LANG_MISSING_DATA
                    || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts.setLanguage(Locale.ENGLISH);
            }
            tts.setSpeechRate(speechRate > 0f ? speechRate : SPEECH_RATE);
            tts.setPitch(1.0f);
        } catch (Throwable err) {
            Log.w(TAG, "Unable to configure TTS language/rate", err);
        }
    }

    private static byte[] readExistingPcm(File file) {
        if (!file.isFile() || file.length() <= 0) {
            return null;
        }
        try {
            // Touch mtime for simple LRU cache eviction.
            //noinspection ResultOfMethodCallIgnored
            file.setLastModified(System.currentTimeMillis());
            return readFileBytes(file);
        } catch (IOException ignored) {
            return null;
        }
    }

    private static void writeCacheAtomically(File cacheDir, File target, byte[] pcmBytes) {
        File tmp = new File(cacheDir, target.getName() + ".tmp");
        try (FileOutputStream fos = new FileOutputStream(tmp)) {
            fos.write(pcmBytes);
            fos.flush();
            if (target.exists()) {
                //noinspection ResultOfMethodCallIgnored
                target.delete();
            }
            if (!tmp.renameTo(target)) {
                //noinspection ResultOfMethodCallIgnored
                tmp.delete();
            }
            pruneCache(cacheDir);
        } catch (IOException err) {
            Log.w(TAG, "Failed writing TTS PCM cache", err);
            if (tmp.exists()) {
                //noinspection ResultOfMethodCallIgnored
                tmp.delete();
            }
        }
    }

    private static void pruneCache(File cacheDir) {
        File[] files = cacheDir.listFiles((dir, name) -> name.endsWith(".pcm"));
        if (files == null || files.length <= MAX_CACHE_FILES) {
            return;
        }
        Arrays.sort(files, Comparator.comparingLong(File::lastModified));
        int toRemove = files.length - MAX_CACHE_FILES;
        for (int i = 0; i < toRemove; i++) {
            //noinspection ResultOfMethodCallIgnored
            files[i].delete();
        }
    }

    private static byte[] readFileBytes(File file) throws IOException {
        try (FileInputStream fis = new FileInputStream(file);
                ByteArrayOutputStream bos = new ByteArrayOutputStream((int) Math.max(4096, file.length()))) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = fis.read(buf)) >= 0) {
                bos.write(buf, 0, n);
            }
            return bos.toByteArray();
        }
    }

    private static int readUShortLE(byte[] b, int off) {
        return (b[off] & 0xFF) | ((b[off + 1] & 0xFF) << 8);
    }

    private static int readIntLE(byte[] b, int off) {
        return (b[off] & 0xFF)
                | ((b[off + 1] & 0xFF) << 8)
                | ((b[off + 2] & 0xFF) << 16)
                | ((b[off + 3] & 0xFF) << 24);
    }

    private static String sha256Hex(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte value : digest) {
                sb.append(Character.forDigit((value >>> 4) & 0xF, 16));
                sb.append(Character.forDigit(value & 0xF, 16));
            }
            return sb.toString();
        } catch (Exception err) {
            return Integer.toHexString(input.hashCode());
        }
    }
}
