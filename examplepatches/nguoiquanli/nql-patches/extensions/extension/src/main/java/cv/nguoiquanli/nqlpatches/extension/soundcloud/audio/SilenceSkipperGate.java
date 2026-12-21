package cv.nguoiquanli.nqlpatches.extension.soundcloud.audio;

/**
 * Conservative, click-free Silence Skipper.
 *
 * Designed strictly NOT to trim quiet musical intros, acoustic tails, or rhythmic pauses:
 * - Only considers audio "dead silence" below -58 dBFS (~0.00126 linear).
 * - Requires at least 1,200 ms (1.2s) of uninterrupted dead silence before skipping.
 * - Exits skipping IMMEDIATELY at the very first frame > -58 dBFS with a smooth
 *   6 ms cosine fade-in so zero music attack is ever lost or clicked.
 */
final class SilenceSkipperGate {

    private static final double THRESHOLD_LINEAR = 0.00126; // ~ -58 dBFS
    private static final long MIN_SILENCE_MS = 1200L;
    private static final double FADE_IN_MS = 6.0;

    private long holdFrames = 52920L;
    private int fadeInFrames = 264;
    private long silentFrames;
    private boolean skipping;
    private int fadeInPos = 264;

    void configure(int sampleRate) {
        int sr = Math.max(8000, sampleRate);
        holdFrames = (MIN_SILENCE_MS * sr) / 1000L;
        fadeInFrames = Math.max(16, (int) Math.round((FADE_IN_MS / 1000.0) * sr));
        reset();
    }

    void reset() {
        silentFrames = 0L;
        skipping = false;
        fadeInPos = fadeInFrames;
    }

    /**
     * Filters long dead-air silence out of {@code workBuf} and {@code dryBuf} in-place.
     * Returns the number of kept frames (0 .. {@code frames}).
     */
    int process(double[] workBuf, double[] dryBuf, int frames, int channels) {
        int writeFrame = 0;
        for (int f = 0; f < frames; f++) {
            int base = f * channels;
            double peak = 0.0;
            for (int c = 0; c < channels; c++) {
                double a = Math.abs(workBuf[base + c]);
                if (a > peak) peak = a;
            }

            if (peak > THRESHOLD_LINEAR) {
                silentFrames = 0L;
                if (skipping) {
                    skipping = false;
                    fadeInPos = 0;
                }
                double g = 1.0;
                if (fadeInPos < fadeInFrames) {
                    fadeInPos++;
                    g = 0.5 - 0.5 * Math.cos((Math.PI * fadeInPos) / fadeInFrames);
                }
                copyIfNeeded(workBuf, dryBuf, f, writeFrame, channels, g);
                writeFrame++;
            } else {
                silentFrames++;
                if (!skipping) {
                    if (silentFrames >= holdFrames) {
                        skipping = true;
                    } else {
                        double g = 1.0;
                        if (fadeInPos < fadeInFrames) {
                            fadeInPos++;
                            g = 0.5 - 0.5 * Math.cos((Math.PI * fadeInPos) / fadeInFrames);
                        }
                        copyIfNeeded(workBuf, dryBuf, f, writeFrame, channels, g);
                        writeFrame++;
                    }
                }
            }
        }
        return writeFrame;
    }

    private static void copyIfNeeded(
            double[] workBuf, double[] dryBuf, int srcFrame, int dstFrame, int channels, double gain) {
        if (srcFrame == dstFrame && gain >= 0.999999) {
            return;
        }
        int src = srcFrame * channels;
        int dst = dstFrame * channels;
        for (int c = 0; c < channels; c++) {
            workBuf[dst + c] = workBuf[src + c] * gain;
            dryBuf[dst + c] = dryBuf[src + c] * gain;
        }
    }
}