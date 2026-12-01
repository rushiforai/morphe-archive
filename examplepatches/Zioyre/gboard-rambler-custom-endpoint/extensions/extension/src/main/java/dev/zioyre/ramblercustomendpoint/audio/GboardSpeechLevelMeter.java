package dev.zioyre.ramblercustomendpoint.audio;

/**
 * Matches Gboard's own {@code SpeechLevelGenerator} ({@code Lshi;} in 18.5.4) so the native
 * Rambler light bar and Rambler Enhancements' Hex waveforms react with identical sensitivity
 * to stock Google Rambler.
 *
 * <p>Computes DC-removed PCM16 RMS, tracks an adaptive noise floor initialized at {@code 75.0f}
 * (rising slowly at 0.1%/frame during speech, falling faster at 5%/frame in silence), converts
 * {@code 10 * log10(rms / noiseLevel)} to dB, and maps {@code [-2 dB, +10 dB]} linearly onto
 * {@code 0..100}.</p>
 */
public final class GboardSpeechLevelMeter {
    public static final float INITIAL_NOISE_LEVEL = 75.0f;
    private static final float RISE_OLD = 0.999f;
    private static final float RISE_NEW = 0.001f;
    private static final float FALL_OLD = 0.95f;
    private static final float FALL_NEW = 0.05f;
    private static final float MIN_SNR_DB = -2.0f;
    private static final float MAX_SNR_DB = 10.0f;
    private static final float SNR_RANGE_DB = MAX_SNR_DB - MIN_SNR_DB;

    private float noiseLevel = INITIAL_NOISE_LEVEL;

    public int update(byte[] pcm, int offset, int length) {
        if (pcm == null || length < 2) {
            return 0;
        }
        float rms = dcRemovedRms(pcm, offset, length);
        if (noiseLevel < rms) {
            noiseLevel = RISE_OLD * noiseLevel + RISE_NEW * rms;
        } else {
            noiseLevel = FALL_OLD * noiseLevel + FALL_NEW * rms;
        }
        float snrDb = -120.0f;
        if (noiseLevel > 0.0f) {
            double ratio = (double) rms / (double) noiseLevel;
            if (ratio > 1e-6) {
                snrDb = 10.0f * (float) Math.log10(ratio);
            }
        }
        float clamped = Math.min(MAX_SNR_DB, Math.max(MIN_SNR_DB, snrDb));
        int level = (int) ((clamped - MIN_SNR_DB) * 100.0f / SNR_RANGE_DB);
        return Math.max(0, Math.min(100, level));
    }

    /** Feeds an 80 ms frame in two 40 ms halves and returns the peak so syllable transients stay crisp. */
    public int updateFrame(byte[] pcm, int offset, int length) {
        if (pcm == null || length < 4) {
            return update(pcm, offset, length);
        }
        int half = (length / 2) & ~1;
        int first = update(pcm, offset, half);
        int second = update(pcm, offset + half, length - half);
        return Math.max(first, second);
    }

    static float dcRemovedRms(byte[] pcm, int offset, int length) {
        int samples = length / 2;
        if (samples <= 0) {
            return 0.0f;
        }
        long sum = 0L;
        long sumSq = 0L;
        for (int i = 0; i < samples; i++) {
            int lo = pcm[offset + 2 * i] & 0xFF;
            int hi = pcm[offset + 2 * i + 1];
            int s = (hi << 8) | lo;
            sum += s;
            sumSq += (long) s * (long) s;
        }
        double n = samples;
        double variance = (sumSq * n - (double) (sum * sum)) / (n * n);
        return variance <= 0.0 ? 0.0f : (float) Math.sqrt(variance);
    }
}
