package cv.nguoiquanli.nqlpatches.extension.soundcloud.audio;

import java.util.Arrays;

/**
 * Lightweight PCM ring tap & pure-logarithmic 4096-pt FFT spectrum analyzer.
 * Captures audio ONLY while the Equalizer tab is open -> 0% CPU overhead otherwise.
 * Frequency scale is pure log2 aligned exactly with the 10 EQ slider center frequencies
 * (31.25 Hz .. 16000 Hz).
 */
public final class FftSpectrumTap {

    public static final int SPECTRUM_POINTS = 64;
    private static final int N_FFT = 4096;
    private static final int RING_SIZE = 16384;
    private static final int RING_MASK = RING_SIZE - 1;

    private static final float[] HANN = new float[N_FFT];
    private static final float[] RING = new float[RING_SIZE];
    private static final Object LOCK = new Object();

    private static volatile boolean visualizerVisible;
    private static volatile int sampleRate = 48000;
    private static long written;
    private static long lastFeedTimeMs;

    private static final float[] RE = new float[N_FFT];
    private static final float[] IM = new float[N_FFT];
    private static final float[] MAG = new float[N_FFT / 2 + 1];
    private static final float[] SMOOTH = new float[SPECTRUM_POINTS];
    private static long lastComputeNanos;

    // Normalized x in [-0.05 .. 1.05] spanning ~22 Hz .. 22.6 kHz around 31.25..16000 Hz
    public static final double LOG_START_U = -0.05;
    public static final double LOG_END_U = 1.05;

    static {
        for (int i = 0; i < N_FFT; i++) {
            HANN[i] = (float) (0.5 * (1.0 - Math.cos((2.0 * Math.PI * i) / (N_FFT - 1))));
        }
    }

    private FftSpectrumTap() {
    }

    public static void setVisualizerVisible(boolean visible) {
        visualizerVisible = visible;
        if (!visible) {
            Arrays.fill(SMOOTH, 0f);
            lastComputeNanos = 0L;
        }
    }

    public static boolean isVisualizerVisible() {
        return visualizerVisible;
    }

    static void feed(double[] interleaved, int frames, int channels, int sr) {
        if (!visualizerVisible || frames <= 0 || channels <= 0) return;
        synchronized (LOCK) {
            sampleRate = Math.max(8000, sr);
            for (int f = 0; f < frames; f++) {
                int base = f * channels;
                double sum = 0.0;
                for (int c = 0; c < channels; c++) {
                    sum += interleaved[base + c];
                }
                RING[(int) (written & RING_MASK)] = (float) (sum / channels);
                written++;
            }
            lastFeedTimeMs = android.os.SystemClock.uptimeMillis();
        }
    }

    static void clear() {
        synchronized (LOCK) {
            written = 0L;
            Arrays.fill(RING, 0f);
            Arrays.fill(SMOOTH, 0f);
        }
    }

    /**
     * Computes 64 pure-logarithmic normalized levels in [0..1] for the UI spectrum graph.
     * Returns true if animation should keep running.
     */
    public static boolean sampleLogSpectrum(float[] outPoints) {
        if (!visualizerVisible || outPoints == null || outPoints.length < SPECTRUM_POINTS) return false;

        long nowNanos = System.nanoTime();
        double dtSec = lastComputeNanos == 0L
                ? 0.016
                : Math.min(0.15, Math.max(0.001, (nowNanos - lastComputeNanos) / 1e9));
        lastComputeNanos = nowNanos;

        long nowMs = android.os.SystemClock.uptimeMillis();
        int sr;
        boolean fresh;
        synchronized (LOCK) {
            sr = sampleRate;
            fresh = written >= 256 && (nowMs - lastFeedTimeMs) < 350L;
            if (fresh) {
                long start = written - N_FFT;
                for (int i = 0; i < N_FFT; i++) {
                    long idx = start + i;
                    float s = idx >= 0 ? RING[(int) (idx & RING_MASK)] : 0f;
                    RE[i] = s * HANN[i];
                    IM[i] = 0f;
                }
            }
        }

        if (!fresh) {
            float decay = (float) Math.exp(-dtSec / 0.14);
            boolean any = false;
            for (int i = 0; i < SPECTRUM_POINTS; i++) {
                SMOOTH[i] *= decay;
                if (SMOOTH[i] < 0.004f) SMOOTH[i] = 0f;
                else any = true;
                outPoints[i] = SMOOTH[i];
            }
            return any;
        }

        fftRadix2(RE, IM);

        int nBins = N_FFT / 2;
        double binHz = (double) sr / N_FFT;
        // Hann window coherent gain compensation = 0.5 -> divide by (N_FFT * 0.25)
        double scale = 4.0 / N_FFT;
        for (int k = 0; k <= nBins; k++) {
            float m = (float) (Math.hypot(RE[k], IM[k]) * scale);
            MAG[k] = m;
        }

        float attack = (float) (1.0 - Math.exp(-dtSec / 0.048));
        float release = (float) (1.0 - Math.exp(-dtSec / 0.145));

        for (int p = 0; p < SPECTRUM_POINTS; p++) {
            double u = LOG_START_U + (p / (double) (SPECTRUM_POINTS - 1)) * (LOG_END_U - LOG_START_U);
            double uPrev = p == 0 ? u : LOG_START_U + ((p - 0.5) / (SPECTRUM_POINTS - 1)) * (LOG_END_U - LOG_START_U);
            double uNext = p == SPECTRUM_POINTS - 1 ? u : LOG_START_U + ((p + 0.5) / (SPECTRUM_POINTS - 1)) * (LOG_END_U - LOG_START_U);

            double fCenter = 31.25 * Math.pow(2.0, u * 9.0);
            double fLow = 31.25 * Math.pow(2.0, uPrev * 9.0);
            double fHigh = 31.25 * Math.pow(2.0, uNext * 9.0);

            double val;
            if (fCenter >= sr * 0.49) {
                val = 0.0;
            } else {
                double exactBin = fCenter / binHz;
                int bLo = Math.max(1, (int) Math.floor(fLow / binHz));
                int bHi = Math.min(nBins - 1, (int) Math.ceil(fHigh / binHz));
                if (bHi <= bLo + 1) {
                    // Low-frequency bins: interpolate smoothly between adjacent FFT bins
                    int idx0 = Math.max(1, Math.min(nBins - 1, (int) Math.floor(exactBin)));
                    int idx1 = Math.min(nBins, idx0 + 1);
                    double frac = Math.max(0.0, Math.min(1.0, exactBin - idx0));
                    val = MAG[idx0] * (1.0 - frac) + MAG[idx1] * frac;
                } else {
                    // High-frequency octaves: RMS energy across bin range
                    double sumSq = 0.0;
                    int cnt = 0;
                    for (int b = bLo; b <= bHi; b++) {
                        sumSq += MAG[b] * MAG[b];
                        cnt++;
                    }
                    val = cnt > 0 ? Math.sqrt(sumSq / cnt) : 0.0;
                }
            }

            // Gentle pink-noise perceptual tilt (+3 dB/oct from 100 Hz upward) for balanced visual curve
            double tilt = Math.pow(Math.max(1.0, fCenter / 120.0), 0.30);
            double db = 20.0 * Math.log10(Math.max(1e-6, val * tilt));
            // Map [-62 dB .. -6 dB] -> [0 .. 1]
            float norm = (float) ((db + 62.0) / 56.0);
            if (norm < 0f) norm = 0f;
            else if (norm > 1f) norm = 1f;

            float cur = SMOOTH[p];
            float alpha = norm >= cur ? attack : release;
            SMOOTH[p] = cur + (norm - cur) * alpha;
            outPoints[p] = SMOOTH[p];
        }
        return true;
    }

    private static void fftRadix2(float[] re, float[] im) {
        int n = re.length;
        int j = 0;
        for (int i = 1; i < n; i++) {
            int bit = n >> 1;
            while (j >= bit) {
                j -= bit;
                bit >>= 1;
            }
            j += bit;
            if (i < j) {
                float tr = re[i];
                float ti = im[i];
                re[i] = re[j];
                im[i] = im[j];
                re[j] = tr;
                im[j] = ti;
            }
        }
        for (int len = 2; len <= n; len <<= 1) {
            int half = len >> 1;
            double ang = -2.0 * Math.PI / len;
            float wStepR = (float) Math.cos(ang);
            float wStepI = (float) Math.sin(ang);
            for (int i = 0; i < n; i += len) {
                float wR = 1f;
                float wI = 0f;
                for (int k = 0; k < half; k++) {
                    int even = i + k;
                    int odd = even + half;
                    float oR = re[odd] * wR - im[odd] * wI;
                    float oI = re[odd] * wI + im[odd] * wR;
                    re[odd] = re[even] - oR;
                    im[odd] = im[even] - oI;
                    re[even] += oR;
                    im[even] += oI;
                    float nextWR = wR * wStepR - wI * wStepI;
                    wI = wR * wStepI + wI * wStepR;
                    wR = nextWR;
                }
            }
        }
    }
}
