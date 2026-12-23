package app.tikkamasalla.stremio.oneahead;

/**
 * Streaming anti-aliased resampler to 11025 Hz mono 16-bit PCM (the rate
 * {@link ChromaPrint} encodes). Windowed-sinc (Kaiser) polyphase kernel:
 * 128 taps, cutoff 4.5 kHz, about 70 dB stopband, so the stopband starts at
 * about 5.3 kHz, below the 5.5 kHz output Nyquist. The chroma band the
 * encoder uses (28-3520 Hz) sits well inside the flat passband.
 *
 * <p>Output sample j sits exactly at input time j * inRate / 11025, so the
 * filter adds no delay to the file clock. Feeding the same samples in
 * different chunk sizes yields bit-identical output: every output value
 * depends only on the input samples, never on chunk boundaries.
 *
 * <p>After construction, {@link #feed} allocates nothing except geometric
 * growth of the output queue (amortized, not per sample); use small reuse
 * buffers on the caller side for the inputs.
 */
public final class ChromaResampler {
    /** Output rate, the {@link ChromaPrint} input rate. */
    public static final int OUT_RATE = 11025;
    /** Quantized fractional phases of the sinc table. */
    static final int PHASES = 2048;
    /** Half the taps per output sample (2 * HALF taps). */
    static final int HALF = 64;
    /** Low-pass cutoff in Hz: pass to ~3.7 kHz, stop from ~5.3 kHz. */
    static final double CUTOFF_HZ = 4500.0;
    /** Kaiser beta for about 70 dB sidelobes. */
    static final double BETA = 6.76;
    /** Largest single feed processed without splitting ( ring headroom ). */
    private static final int CHUNK = 1 << 16;
    /** Extra history kept across compactions (covers the largest step). */
    private static final int HEAD = 64;

    private final double inRate;
    private final double step;
    private final float[][] table;
    private final float[] buf;
    private int fill;
    private long bufStart;
    private long consumed;
    private long produced;
    private short[] out;
    private int outFill;

    /**
     * @param inputRate source sample rate in Hz (48000, 44100, or a declared
     *                  rate such as 11025 / r for PAL; must be finite and at
     *                  least twice the cutoff, i.e. >= 9000).
     */
    public ChromaResampler(double inputRate) {
        if (!(inputRate >= 9000.0) || !Double.isFinite(inputRate) || inputRate > 192000.0) {
            throw new IllegalArgumentException("rate " + inputRate);
        }
        inRate = inputRate;
        step = inRate / OUT_RATE;
        if (inputRate == OUT_RATE) {
            table = null;
        } else {
            table = build(inputRate);
        }
        buf = new float[2 * HALF + HEAD + CHUNK];
        fill = 2 * HALF; // silence before the first sample
        bufStart = -2 * HALF;
        out = new short[16384];
        outFill = 0;
    }

    private static float[][] build(double rate) {
        double alpha = CUTOFF_HZ / rate;
        double i0b = bessel(BETA);
        float[][] t = new float[PHASES][2 * HALF];
        for (int p = 0; p < PHASES; p++) {
            double frac = p / (double) PHASES;
            double sum = 0.0;
            for (int m = 0; m < 2 * HALF; m++) {
                double d = (m - HALF + 1) - frac;
                double r = d / HALF;
                double w = Math.abs(r) >= 1.0 ? 0.0 : bessel(BETA * Math.sqrt(1.0 - r * r)) / i0b;
                double h = (d == 0.0 ? 2.0 * alpha
                        : Math.sin(2.0 * Math.PI * alpha * d) / (Math.PI * d)) * w;
                t[p][m] = (float) h;
                sum += h;
            }
            float g = (float) (1.0 / sum);
            for (int m = 0; m < 2 * HALF; m++) t[p][m] *= g;
        }
        return t;
    }

    private static double bessel(double x) {
        double s = 1.0, t = 1.0;
        for (int k = 1; k < 40; k++) {
            t *= (x / (2 * k)) * (x / (2 * k));
            s += t;
        }
        return s;
    }

    /**
     * Feeds mono 16-bit samples. May be called with any chunk sizes; output
     * values do not depend on chunking.
     */
    public void feed(short[] pcm, int off, int len) {
        if (pcm == null || off < 0 || len < 0 || off + len > pcm.length) {
            throw new IllegalArgumentException("feed " + off + "+" + len);
        }
        int end = off + len;
        while (off < end) {
            int n = Math.min(CHUNK, end - off);
            for (int i = 0; i < n; i++) push(pcm[off + i] / 32768.0f);
            off += n;
        }
    }

    private void push(float v) {
        if (fill == buf.length) {
            System.arraycopy(buf, fill - 2 * HALF - HEAD, buf, 0, 2 * HALF + HEAD);
            bufStart += fill - 2 * HALF - HEAD;
            fill = 2 * HALF + HEAD;
        }
        buf[fill++] = v;
        consumed++;
        if (table == null) {
            append(v);
            return;
        }
        while ((double) produced * step + HALF + 1 <= (double) consumed) emit();
    }

    private void emit() {
        double t = produced * step;
        long base = (long) Math.floor(t);
        double frac = t - base;
        float[] k = table[(int) (frac * PHASES) % PHASES];
        int p = (int) (base - HALF + 1 - bufStart);
        double acc = 0.0;
        for (int m = 0; m < 2 * HALF; m++) acc += k[m] * buf[p + m];
        append((float) acc);
        produced++;
    }

    private void append(float v) {
        if (outFill == out.length) {
            short[] bigger = new short[out.length + out.length / 4 + 1024];
            System.arraycopy(out, 0, bigger, 0, outFill);
            out = bigger;
        }
        int s = (int) Math.round(v * 32768.0);
        if (s > 32767) s = 32767;
        else if (s < -32768) s = -32768;
        out[outFill++] = (short) s;
    }

    /**
     * Flushes the filter (zero-padding the tail) and returns every output
     * sample. The instance is spent: feed/drain/finish again is an error.
     */
    public short[] finish() {
        if (out == null) throw new IllegalStateException("spent");
        if (table != null) {
            long want = consumed == 0 ? 0 : (long) ((consumed - 1) / step) + 1;
            while (produced < want) {
                if (fill == buf.length) {
                    System.arraycopy(buf, fill - 2 * HALF - HEAD, buf, 0, 2 * HALF + HEAD);
                    bufStart += fill - 2 * HALF - HEAD;
                    fill = 2 * HALF + HEAD;
                }
                buf[fill++] = 0.0f;
                consumed++;
                emit();
            }
        }
        short[] r = new short[outFill];
        System.arraycopy(out, 0, r, 0, outFill);
        out = null;
        return r;
    }

    /** One-shot convenience: converts the whole array (allocates). Not a tempo
     * path (duration-preserving sample-rate conversion); tempo factors are
     * guarded by the caller (e.g. {@link ChromaPrint#encodeDeclaredRate}). */
    public static short[] convert(double inputRate, short[] pcm) {
        ChromaResampler r = new ChromaResampler(inputRate);
        if (pcm != null && pcm.length > 0) r.feed(pcm, 0, pcm.length);
        return r.finish();
    }
}
