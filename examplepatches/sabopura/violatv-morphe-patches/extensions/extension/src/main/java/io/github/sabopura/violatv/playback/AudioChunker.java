package io.github.sabopura.violatv.playback;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Splits incoming 16 kHz mono PCM16 audio into crisp speech phrases using streaming Silero VAD v6.2
 * probabilities (with adaptive AC-RMS + crest/voice-band fallback when unavailable) while continuously
 * keeping the last 30 seconds in a ring buffer for instant recap.
 */
final class AudioChunker {
    static final int SAMPLE_RATE = 16_000;
    static final int FRAME_SIZE = SAMPLE_RATE / 50; // 20 ms = 320 samples
    static final int PRE_ROLL_SAMPLES = SAMPLE_RATE / 5; // 200 ms
    static final int MIN_SPEECH_SAMPLES = (int) (SAMPLE_RATE * 0.45f); // 450 ms
    static final int PARTIAL_FIRST_SAMPLES = (int) (SAMPLE_RATE * 1.6f);
    static final int PARTIAL_INTERVAL_SAMPLES = (int) (SAMPLE_RATE * 1.6f);
    static final int PARTIAL_MIN_NEW_SAMPLES = 6_400; // 400 ms minimum new audio between partials
    static final int PARTIAL_END_GUARD_SAMPLES = 4_800; // 300 ms guard before MAX_UTTERANCE_SAMPLES
    static final int MAX_UTTERANCE_SAMPLES = (int) (SAMPLE_RATE * 4.2f);
    private static final int SPLIT_SEARCH_START = (int) (SAMPLE_RATE * 2.8f);
    private static final int OVERLAP_KEEP_SAMPLES = (int) (SAMPLE_RATE * 0.25f);
    private static final int SILENCE_HANGOVER_FRAMES = 20; // 400 ms

    static final float VAD_START_PROB = 0.48f;
    static final float VAD_KEEP_PROB = 0.33f;

    interface SpeechDetector {
        /**
         * Returns speech probability in [0..1] for judged frames, -1f when accumulating (< 512 samples
         * since last Silero VAD frame), or < -1.5f when neural VAD is unavailable.
         */
        float detect(float[] samples, int offset, int length);
    }

    static final class Chunk {
        final float[] samples;
        final boolean isFinal;

        Chunk(float[] samples, boolean isFinal) {
            this.samples = samples;
            this.isFinal = isFinal;
        }
    }

    private final int recapCapacity;
    private final float[] recapRing;
    private final SpeechDetector detector;
    private int recapWritePos;
    private int recapFilled;

    private final float[] preRollRing = new float[PRE_ROLL_SAMPLES];
    private int preRollPos;
    private int preRollFilled;

    private final float[] speechBuf = new float[MAX_UTTERANCE_SAMPLES + FRAME_SIZE * 4];
    private int speechLen;
    private boolean inSpeech;
    private int silenceFrames;
    private int lastPartialAt;
    private int newSpeechSamples;
    private float lastVadProb;

    private final float[] frameAccum = new float[FRAME_SIZE];
    private int frameAccumLen;

    private float noiseFloor = 0.004f;
    private volatile boolean emitPartials;

    AudioChunker(int recapSeconds) {
        this(recapSeconds, null);
    }

    AudioChunker(int recapSeconds, SpeechDetector detector) {
        this.recapCapacity = SAMPLE_RATE * recapSeconds;
        this.recapRing = new float[recapCapacity];
        this.detector = detector;
    }

    void setEmitPartials(boolean emit) {
        this.emitPartials = emit;
    }

    synchronized void reset() {
        recapWritePos = 0;
        recapFilled = 0;
        preRollPos = 0;
        preRollFilled = 0;
        speechLen = 0;
        inSpeech = false;
        silenceFrames = 0;
        lastPartialAt = 0;
        newSpeechSamples = 0;
        lastVadProb = 0f;
        frameAccumLen = 0;
        noiseFloor = 0.004f;
    }

    synchronized List<Chunk> feedPcm16Le(byte[] bytes, int length) {
        int count = length / 2;
        if (count <= 0) return java.util.Collections.emptyList();
        float[] floats = new float[count];
        for (int i = 0, b = 0; i < count; i++, b += 2) {
            int lo = bytes[b] & 0xFF;
            int hi = bytes[b + 1];
            floats[i] = ((hi << 8) | lo) / 32768f;
        }
        return feedFloats(floats);
    }

    synchronized List<Chunk> feedFloats(float[] samples) {
        List<Chunk> out = new ArrayList<>();
        for (float s : samples) {
            recapRing[recapWritePos] = s;
            recapWritePos = (recapWritePos + 1) % recapCapacity;
            if (recapFilled < recapCapacity) recapFilled++;

            frameAccum[frameAccumLen++] = s;
            if (frameAccumLen == FRAME_SIZE) {
                processFrame(frameAccum, out);
                frameAccumLen = 0;
            }
        }
        return out;
    }

    synchronized Chunk flushPending() {
        if (!inSpeech || speechLen < MIN_SPEECH_SAMPLES) {
            clearUtterance();
            return null;
        }
        float[] copy = Arrays.copyOf(speechBuf, speechLen);
        clearUtterance();
        return new Chunk(copy, true);
    }

    private void clearUtterance() {
        speechLen = 0;
        inSpeech = false;
        silenceFrames = 0;
        lastPartialAt = 0;
        newSpeechSamples = 0;
        lastVadProb = 0f;
    }

    synchronized float[] snapshotRecap(int seconds) {
        int want = Math.min(recapFilled, SAMPLE_RATE * seconds);
        if (want < MIN_SPEECH_SAMPLES) return new float[0];
        float[] out = new float[want];
        int start = (recapWritePos - want + recapCapacity) % recapCapacity;
        int first = Math.min(want, recapCapacity - start);
        System.arraycopy(recapRing, start, out, 0, first);
        if (first < want) {
            System.arraycopy(recapRing, 0, out, first, want - first);
        }
        return out;
    }

    private void processFrame(float[] frame, List<Chunk> emitted) {
        float vadProb = detector != null ? detector.detect(frame, 0, frame.length) : -2.0f;
        if (vadProb >= -1.5f) {
            if (!inSpeech) {
                if (vadProb >= VAD_START_PROB) {
                    lastVadProb = vadProb;
                    enterSpeech(frame);
                } else {
                    if (vadProb >= 0f) lastVadProb = vadProb;
                    pushPreRoll(frame);
                }
                return;
            }
            if (vadProb >= 0f) {
                lastVadProb = vadProb;
            }
            advanceSpeech(frame, lastVadProb >= VAD_KEEP_PROB, emitted);
            return;
        }

        // Fallback when Silero VAD model is unavailable: AC-coupled RMS + crest factor + voice-band ZCR
        double meanSum = 0.0;
        for (float v : frame) meanSum += v;
        float mean = (float) (meanSum / frame.length);

        double sqSum = 0.0;
        float peak = 0f;
        int crossings = 0;
        float prev = frame[0] - mean;
        for (int i = 0; i < frame.length; i++) {
            float centered = frame[i] - mean;
            sqSum += (double) centered * (double) centered;
            float abs = Math.abs(centered);
            if (abs > peak) peak = abs;
            if (i > 0 && ((centered >= 0f && prev < 0f) || (centered < 0f && prev >= 0f))) {
                crossings++;
            }
            prev = centered;
        }
        float rms = (float) Math.sqrt(sqSum / frame.length);
        float crest = rms > 1e-6f ? (peak / rms) : 0f;
        float zcr = crossings / (float) frame.length;
        boolean voiceLike = rms > 1e-5f && crest <= 10.0f && zcr >= 0.005f && zcr <= 0.75f;

        float startThreshold = Math.max(0.011f, noiseFloor * 2.6f);
        float keepThreshold = Math.max(0.007f, noiseFloor * 1.85f);

        if (!inSpeech) {
            noiseFloor = noiseFloor * 0.97f + Math.min(rms, 0.03f) * 0.03f;
            if (voiceLike && rms >= startThreshold) {
                enterSpeech(frame);
            } else {
                pushPreRoll(frame);
            }
            return;
        }

        boolean speechNow = voiceLike && rms >= keepThreshold;
        if (!speechNow) {
            noiseFloor = noiseFloor * 0.992f + Math.min(rms, 0.03f) * 0.008f;
        }
        advanceSpeech(frame, speechNow, emitted);
    }

    private void enterSpeech(float[] frame) {
        inSpeech = true;
        silenceFrames = 0;
        speechLen = 0;
        lastPartialAt = 0;
        newSpeechSamples = frame.length;
        copyPreRollIntoSpeech();
        appendToSpeech(frame);
    }

    private void advanceSpeech(float[] frame, boolean speechNow, List<Chunk> emitted) {
        appendToSpeech(frame);
        newSpeechSamples += frame.length;
        if (speechNow) {
            silenceFrames = 0;
        } else {
            silenceFrames++;
        }

        if (silenceFrames >= SILENCE_HANGOVER_FRAMES) {
            int trim = Math.min(speechLen, (SILENCE_HANGOVER_FRAMES / 2) * FRAME_SIZE);
            int valid = speechLen - trim;
            if (valid >= MIN_SPEECH_SAMPLES) {
                emitted.add(new Chunk(Arrays.copyOf(speechBuf, valid), true));
            }
            clearUtterance();
            preRollFilled = 0;
            preRollPos = 0;
            return;
        }

        if (speechLen >= MAX_UTTERANCE_SAMPLES) {
            int splitAt = findLowEnergySplit(speechBuf, speechLen);
            emitted.add(new Chunk(Arrays.copyOf(speechBuf, splitAt), true));
            int keepStart = Math.max(0, splitAt - OVERLAP_KEEP_SAMPLES);
            int remain = speechLen - keepStart;
            if (remain > 0) {
                System.arraycopy(speechBuf, keepStart, speechBuf, 0, remain);
            }
            speechLen = Math.max(0, remain);
            lastPartialAt = 0;
            newSpeechSamples = 0;
            silenceFrames = 0;
            return;
        }

        if (emitPartials
                && silenceFrames == 0
                && speechLen >= PARTIAL_FIRST_SAMPLES
                && newSpeechSamples >= PARTIAL_MIN_NEW_SAMPLES
                && (lastPartialAt == 0 || speechLen - lastPartialAt >= PARTIAL_INTERVAL_SAMPLES)
                && speechLen <= MAX_UTTERANCE_SAMPLES - PARTIAL_END_GUARD_SAMPLES) {
            emitted.add(new Chunk(Arrays.copyOf(speechBuf, speechLen), false));
            lastPartialAt = speechLen;
            newSpeechSamples = 0;
        }
    }

    private int findLowEnergySplit(float[] buf, int len) {
        int start = Math.min(SPLIT_SEARCH_START, len - FRAME_SIZE);
        int end = len - FRAME_SIZE;
        int bestPos = len;
        float bestEnergy = Float.MAX_VALUE;
        for (int pos = start; pos <= end; pos += FRAME_SIZE) {
            float sum = 0f;
            for (int i = 0; i < FRAME_SIZE; i++) {
                float v = buf[pos + i];
                sum += v * v;
            }
            if (sum < bestEnergy) {
                bestEnergy = sum;
                bestPos = pos + FRAME_SIZE / 2;
            }
        }
        return bestPos;
    }

    private void pushPreRoll(float[] frame) {
        for (float s : frame) {
            preRollRing[preRollPos] = s;
            preRollPos = (preRollPos + 1) % PRE_ROLL_SAMPLES;
            if (preRollFilled < PRE_ROLL_SAMPLES) preRollFilled++;
        }
    }

    private void copyPreRollIntoSpeech() {
        if (preRollFilled <= 0) return;
        int start = (preRollPos - preRollFilled + PRE_ROLL_SAMPLES) % PRE_ROLL_SAMPLES;
        int first = Math.min(preRollFilled, PRE_ROLL_SAMPLES - start);
        System.arraycopy(preRollRing, start, speechBuf, 0, first);
        if (first < preRollFilled) {
            System.arraycopy(preRollRing, 0, speechBuf, first, preRollFilled - first);
        }
        speechLen = preRollFilled;
    }

    private void appendToSpeech(float[] frame) {
        int avail = speechBuf.length - speechLen;
        int copy = Math.min(avail, frame.length);
        if (copy > 0) {
            System.arraycopy(frame, 0, speechBuf, speechLen, copy);
            speechLen += copy;
        }
    }

    /** Strips noise-only hallucinations and collapses pathological repetition loops. */
    static String sanitizeText(String raw) {
        if (raw == null) return "";
        String trimmed = raw.trim().replaceAll("\\s+", " ");
        if (trimmed.isEmpty()) return "";
        String[] words = trimmed.split(" ");
        if (words.length >= 6) {
            int run = 1;
            for (int i = 1; i < words.length; i++) {
                if (words[i].equalsIgnoreCase(words[i - 1])) {
                    run++;
                    if (run >= 5) return "";
                } else {
                    run = 1;
                }
            }
        }
        String lower = trimmed.toLowerCase(Locale.ROOT);
        if (lower.equals("[music]") || lower.equals("(music)") || lower.equals("...")) return "";
        return trimmed;
    }
}
