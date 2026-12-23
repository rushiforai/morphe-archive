package app.tikkamasalla.stremio.oneahead;

/**
 * Pure-Java port of Chromaprint's default algorithm (the algorithm {@code fpcalc 1.5.1}
 * uses by default, https://github.com/acoustid/chromaprint, default = TEST2).
 * Input is 11025 Hz mono 16-bit PCM of any length (15 s clip to 600 s head);
 * output is one 32-bit code per frame. Chain: 4096-sample frames, hop 1365;
 * Hamming window; magnitude-squared spectrum; 12-class chroma 28-3520 Hz, no
 * interpolation; 5-tap chroma filter; Euclidean normaliser (floor 0.01); the 16
 * TEST2 classifiers with quantizers (Gray-coded 2 bits each). No I/O.
 */
public final class ChromaPrint {
    public static final int SAMPLE_RATE = 11025;
    public static final int FRAME_SIZE = 4096;
    public static final int HOP = 1365;
    public static final int OVERLAP = FRAME_SIZE - HOP;
    public static final int MIN_FREQ = 28;
    public static final int MAX_FREQ = 3520;
    /** Nominal seconds per code (hop / rate). Measured fpcalc rate 600/4825 = 0.12435. */
    public static final double SECONDS_PER_CODE = HOP / (double) SAMPLE_RATE;
    /** Silence threshold: -50 dBFS re 32768 (RMS below ~103.6 counts). */
    public static final double SILENCE_DBFS = -50.0;
    /** A silent run shorter than this many frames does not count as silence. */
    public static final int SILENCE_MIN_FRAMES = 3;
    /** PAL speed ratios for declared-rate encode (DIAG-P: 25 fps vs 24 fps). */
    public static final double PAL_R_UP = 1.04271;
    public static final double PAL_R_DOWN = 0.95904;
    public static final double[] FILTER_COEFFS = {0.25, 0.75, 1.0, 0.75, 0.25};
    static final int FILTER_LEN = 5;
    static final int MAX_FILTER_WIDTH = 16;

    // Filter types mirror chromaprint filter.h (0..5).
    private static final int[] F_TYPE = {0, 4, 1, 3, 3, 4, 1, 2, 2, 2, 5, 3, 2, 3, 1, 3};
    private static final int[] F_Y = {4, 4, 0, 8, 4, 0, 2, 7, 6, 1, 10, 6, 1, 5, 9, 4};
    private static final int[] F_H = {3, 6, 4, 2, 4, 3, 2, 3, 2, 3, 1, 2, 1, 6, 2, 2};
    private static final int[] F_W = {15, 15, 16, 12, 8, 5, 9, 4, 16, 2, 15, 10, 14, 4, 12, 14};
    private static final double[] Q0 = {1.98215, -1.03809, -0.298702, -0.105439, -0.142891, -0.826319,
            -0.557409, -0.0646826, -0.192387, -0.0397818, -0.53823, -0.124877, -0.101475, -0.0799915,
            -0.272556, -0.164292};
    private static final double[] Q1 = {2.35817, -0.651211, 0.119262, 0.0153946, 0.0258736, -0.590612,
            -0.233035, 0.00620476, -0.029699, -0.00568076, -0.369934, 0.0296483, 0.0225617, -0.00729616,
            0.019424, -0.0321188};
    private static final double[] Q2 = {2.63523, -0.282167, 0.558497, 0.135898, 0.200632, -0.368214,
            0.0534525, 0.0784847, 0.215855, 0.0292026, -0.190235, 0.139239, 0.231971, 0.063262,
            0.302559, 0.0846339};
    private static final int[] GRAY = {0, 1, 3, 2};

    private static final float[] WINDOW = window();
    private static final int[] NOTES = new int[FRAME_SIZE / 2 + 1];
    private static final int MIN_INDEX = Math.max(1, (int) Math.round((double) FRAME_SIZE * MIN_FREQ / SAMPLE_RATE));
    private static final int MAX_INDEX = Math.min(FRAME_SIZE / 2,
            (int) Math.round((double) FRAME_SIZE * MAX_FREQ / SAMPLE_RATE));

    static {
        for (int i = 0; i < NOTES.length; i++) NOTES[i] = -1;
        for (int i = MIN_INDEX; i < MAX_INDEX; i++) {
            double freq = i * (double) SAMPLE_RATE / FRAME_SIZE;
            double octave = Math.log(freq / (440.0 / 16.0)) / Math.log(2.0);
            double note = 12.0 * (octave - Math.floor(octave));
            NOTES[i] = (int) note;
        }
    }

    private ChromaPrint() {}

    private static float[] window() {
        float[] w = new float[FRAME_SIZE];
        for (int i = 0; i < FRAME_SIZE; i++) {
            w[i] = (float) ((0.54 - 0.46 * Math.cos(i * 2.0 * Math.PI / (FRAME_SIZE - 1))) / 32767.0);
        }
        return w;
    }

    /** Mixes interleaved multi-channel 16-bit PCM down to mono (plain average, like AudioProcessor). */
    public static short[] toMono(short[] interleaved, int channels) {
        if (channels <= 1) return interleaved;
        int frames = interleaved.length / channels;
        short[] mono = new short[frames];
        for (int i = 0; i < frames; i++) {
            int sum = 0;
            for (int c = 0; c < channels; c++) sum += interleaved[i * channels + c];
            mono[i] = (short) (sum / channels);
        }
        return mono;
    }

    /**
     * Encodes 11025 Hz mono 16-bit PCM of any length (15 s clip to 600 s head).
     * Returns one 32-bit code per frame; empty when shorter than one frame.
     * Delegates to {@link StreamingEncoder}, so one-shot and streaming codes
     * are identical.
     */
    public static int[] encode(short[] pcm) {
        if (pcm == null || pcm.length < FRAME_SIZE) return new int[0];
        StreamingEncoder e = new StreamingEncoder();
        e.feed(pcm, 0, pcm.length);
        return e.finish();
    }

    /**
     * Streaming encoder: feed PCM in any chunk sizes; the preallocated FFT,
     * chroma, filter and classifier ring buffers are reused across frames, so
     * per-frame work allocates nothing and only the output code array grows
     * (geometrically, amortized). {@link #finish} returns the codes, identical
     * to {@link #encode} on the same samples.
     */
    public static final class StreamingEncoder {
        private final Rfft fft = new Rfft(FRAME_SIZE);
        private final float[] z = new float[FRAME_SIZE];
        private final double[] power = new double[FRAME_SIZE / 2 + 1];
        private final double[] past = new double[FILTER_LEN * 12];
        private final double[] scratch = new double[12];
        private final double[] rowOut = new double[12];
        private int nChroma;
        private final double[][] acc = new double[MAX_FILTER_WIDTH + 1][12];
        private int nFilt;
        private final short[] tail = new short[FRAME_SIZE];
        private int tailFill;
        private int[] codes = new int[512];
        private int nCodes;

        /** Feeds mono 11025 Hz samples (any chunk size, chunking-independent). */
        public void feed(short[] pcm, int off, int len) {
            if (pcm == null || off < 0 || len < 0 || off + len > pcm.length) {
                throw new IllegalArgumentException("feed " + off + "+" + len);
            }
            int end = off + len;
            while (off < end) {
                int n = Math.min(tail.length - tailFill, end - off);
                System.arraycopy(pcm, off, tail, tailFill, n);
                tailFill += n;
                off += n;
                while (tailFill >= FRAME_SIZE) {
                    frame(tail, 0);
                    int keep = tailFill - HOP;
                    System.arraycopy(tail, HOP, tail, 0, keep);
                    tailFill = keep;
                }
            }
        }

        private void frame(short[] pcm, int base) {
            for (int i = 0; i < FRAME_SIZE; i++) z[i] = pcm[base + i] * WINDOW[i];
            fft.forward(z);
            power[0] = (double) z[0] * z[0];
            power[FRAME_SIZE / 2] = (double) z[1] * z[1];
            for (int k = 1; k < FRAME_SIZE / 2; k++) {
                double re = z[2 * k], im = z[2 * k + 1];
                power[k] = re * re + im * im;
            }
            java.util.Arrays.fill(scratch, 0.0);
            for (int i = MIN_INDEX; i < MAX_INDEX; i++) scratch[NOTES[i]] += power[i];
            int slot = (nChroma % FILTER_LEN) * 12;
            for (int b = 0; b < 12; b++) past[slot + b] = scratch[b];
            nChroma++;
            if (nChroma < FILTER_LEN) return;
            java.util.Arrays.fill(rowOut, 0.0);
            for (int j = 0; j < FILTER_LEN; j++) {
                int s = ((nChroma - FILTER_LEN + j) % FILTER_LEN) * 12;
                double c = FILTER_COEFFS[j];
                for (int b = 0; b < 12; b++) rowOut[b] += past[s + b] * c;
            }
            double norm = 0;
            for (int b = 0; b < 12; b++) norm += rowOut[b] * rowOut[b];
            norm = Math.sqrt(norm);
            if (norm < 0.01) {
                java.util.Arrays.fill(rowOut, 0.0);
            } else {
                for (int b = 0; b < 12; b++) rowOut[b] /= norm;
            }
            double[] prev = acc[nFilt % acc.length];
            double[] next = acc[(nFilt + 1) % acc.length];
            for (int b = 0; b < 12; b++) next[b] = prev[b] + rowOut[b];
            nFilt++;
            while (nCodes + MAX_FILTER_WIDTH <= nFilt) {
                if (nCodes == codes.length) {
                    codes = java.util.Arrays.copyOf(codes, codes.length * 2);
                }
                codes[nCodes] = classify(nCodes);
                nCodes++;
            }
        }

        private int classify(int o) {
            int bits = 0;
            for (int i = 0; i < 16; i++) {
                double v = ringApply(F_TYPE[i], F_Y[i], F_H[i], F_W[i], o);
                int q;
                if (v < Q1[i]) q = v < Q0[i] ? 0 : 1;
                else q = v < Q2[i] ? 2 : 3;
                bits = (bits << 2) | GRAY[q];
            }
            return bits;
        }

        private double ringArea(int r1, int c1, int r2, int c2) {
            if (r1 == r2 || c1 == c2) return 0.0;
            double s = 0;
            double[] hi = acc[r2 % acc.length], lo = acc[r1 % acc.length];
            for (int c = c1; c < c2; c++) s += hi[c] - lo[c];
            return s;
        }

        private double ringApply(int type, int y, int h, int w, int x) {
            double a, b;
            switch (type) {
                case 0:
                    a = ringArea(x, y, x + w, y + h);
                    b = 0;
                    break;
                case 1: {
                    int h2 = h / 2;
                    a = ringArea(x, y + h2, x + w, y + h);
                    b = ringArea(x, y, x + w, y + h2);
                    break;
                }
                case 2: {
                    int w2 = w / 2;
                    a = ringArea(x + w2, y, x + w, y + h);
                    b = ringArea(x, y, x + w2, y + h);
                    break;
                }
                case 3: {
                    int w2 = w / 2, h2 = h / 2;
                    a = ringArea(x, y + h2, x + w2, y + h) + ringArea(x + w2, y, x + w, y + h2);
                    b = ringArea(x, y, x + w2, y + h2) + ringArea(x + w2, y + h2, x + w, y + h);
                    break;
                }
                case 4: {
                    int h3 = h / 3;
                    a = ringArea(x, y + h3, x + w, y + 2 * h3);
                    b = ringArea(x, y, x + w, y + h3) + ringArea(x, y + 2 * h3, x + w, y + h);
                    break;
                }
                default: {
                    int w3 = w / 3;
                    a = ringArea(x + w3, y, x + 2 * w3, y + h);
                    b = ringArea(x, y, x + w3, y + h) + ringArea(x + 2 * w3, y, x + w, y + h);
                    break;
                }
            }
            return Math.log((1.0 + a) / (1.0 + b));
        }

        /** Returns the codes (one allocation: the output array). */
        public int[] finish() {
            return java.util.Arrays.copyOf(codes, nCodes);
        }
    }

    /** Number of codes {@link #encode} returns for PCM of the given length. */
    static int codeCount(int pcmLen) {
        if (pcmLen < FRAME_SIZE) return 0;
        int nFrames = (pcmLen - FRAME_SIZE) / HOP + 1;
        int nCodes = nFrames - FILTER_LEN - MAX_FILTER_WIDTH + 2;
        return Math.max(0, nCodes);
    }

    /**
     * Silence mask with one entry per code (same length as {@link #encode} on
     * the same samples): frame i covers [i * HOP, i * HOP + 4096) and is
     * silent when its RMS is below -50 dBFS re 32768, confirmed by a run of at
     * least {@value #SILENCE_MIN_FRAMES} consecutive below-threshold frames
     * (lone dips stay non-silent). Code o starts at frame o, so mask[o] is
     * the silence of the audio at code o's timestamp.
     */
    public static boolean[] silenceMask(short[] pcm) {
        int nCodes = pcm == null ? 0 : codeCount(pcm.length);
        if (nCodes == 0) return new boolean[0];
        int nFrames = (pcm.length - FRAME_SIZE) / HOP + 1;
        double thr = 32768.0 * Math.pow(10.0, SILENCE_DBFS / 20.0);
        double thrSq = thr * thr * FRAME_SIZE;
        boolean[] below = new boolean[nFrames];
        for (int f = 0; f < nFrames; f++) {
            long sumSq = 0;
            int base = f * HOP;
            for (int i = 0; i < FRAME_SIZE; i++) {
                long v = pcm[base + i];
                sumSq += v * v;
            }
            below[f] = sumSq < thrSq;
        }
        boolean[] sil = new boolean[nFrames];
        int run = 0;
        for (int f = 0; f <= nFrames; f++) {
            if (f < nFrames && below[f]) {
                run++;
            } else {
                if (run >= SILENCE_MIN_FRAMES) {
                    java.util.Arrays.fill(sil, f - run, f, true);
                }
                run = 0;
            }
        }
        return java.util.Arrays.copyOf(sil, nCodes);
    }

    /** Codes plus the time factor of {@link #encodeDeclaredRate}. */
    public static final class DeclaredCodes {
        /** Codes of the stretched audio. */
        public final int[] codes;
        /** Seconds of the original (pre-stretch) audio per code. */
        public final double secondsPerCode;
        DeclaredCodes(int[] codes, double secondsPerCode) {
            this.codes = codes;
            this.secondsPerCode = secondsPerCode;
        }
    }

    /**
     * PAL declared-rate encode (carried item 11): encodes the same 11025 Hz
     * samples as if their sample rate were 11025 / r (r = {@value #PAL_R_UP}
     * or {@value #PAL_R_DOWN}), i.e. resamples from the declared rate to
     * 11025. The factor passes the SP-59c owner guard
     * ({@link Sp59Tempo#rescaleOk}: within +-6% of 1.0, like the theme
     * matcher's 0.95904); anything else returns empty codes and never
     * rescales. Code o then starts at o * {@link #secondsPerCode} seconds of
     * the original audio.
     */
    public static DeclaredCodes encodeDeclaredRate(short[] pcm, double r) {
        if (pcm == null || !Sp59Tempo.rescaleOk(r)) {
            return new DeclaredCodes(new int[0], SECONDS_PER_CODE);
        }
        short[] stretched = ChromaResampler.convert(SAMPLE_RATE / r, pcm);
        return new DeclaredCodes(encode(stretched), SECONDS_PER_CODE / r);
    }
}
