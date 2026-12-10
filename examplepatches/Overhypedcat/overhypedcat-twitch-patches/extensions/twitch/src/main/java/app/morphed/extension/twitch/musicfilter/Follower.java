package app.morphed.extension.twitch.musicfilter;

import static app.morphed.extension.twitch.musicfilter.Canceller.BINS;
import static app.morphed.extension.twitch.musicfilter.Canceller.HOP;
import static app.morphed.extension.twitch.musicfilter.Canceller.SIZE;
import static app.morphed.extension.twitch.musicfilter.Canceller.TAPS;

/**
 * Keeps the song's copy in step with the stream, to a fraction of a sample, while it's taken out.
 * <p>
 * The streamer's PC plays the song by one clock and sends the stream by another, so the song in the stream runs a
 * little faster or slower than its copy (199 parts in a million measured on one stream: 9.5 samples a second). The
 * cancellers learn the streamer's EQ far slower than that, so the copy is read at the stream's own speed instead:
 * from where the song is ({@link #pos}, a song sample, fractional) moving on by 1 + {@link #rate} song samples per
 * stream sample, through a windowed-sinc interpolator ({@link #read}).
 * <p>
 * Every BLOCK slices, how far the stream is from the copy is measured from what the cancellers already have (the
 * stream's and the copy's spectra where the song is what's heard, weighted by how steady their phase difference
 * stays: a cross-correlation whose peak says the gap). A gap moves the place part of the way (KP) and the speed a
 * little (KI): a loop that settles on the stream's speed, then holds it through talking. The speed learned belongs to
 * the streamer's setup, so it outlasts songs and jumps. A port of Mor's follow.py (twin: its worklet's Follower).
 */
final class Follower {
    static final int HALF = 16; // samples each side the interpolator reads (32 taps): flat to about 18 kHz
    static final int PHASES = 512; // fractions of a sample the interpolator has taps for
    static final int BLOCK = 4; // slices measured together before the place and speed are moved (about 43 ms)
    static final int MAX_GAP = 64; // samples either way a gap is looked for
    static final double KP = 0.4; // share of a measured gap the place moves by
    static final double KI = 0.05; // share of a measured gap (per block's samples) the speed moves by
    static final double MAX_RATE = 1e-3; // the speed is never thought further off than this (1000 ppm)
    static final double SURE = 0.25; // how clear the peak must stand (against a perfect one) for a gap to count
    static final int LOW_BIN = 5, HIGH_BIN = 700; // the bins measured: about 120 Hz to 16 kHz

    /** SINC[phase * 2 * HALF + j] weighs copy sample i - HALF + 1 + j for a read at i + phase / PHASES. */
    static final double[] SINC = new double[PHASES * 2 * HALF];

    static {
        int width = 2 * HALF;
        for (int p = 0; p < PHASES; p++) {
            double f = (double) p / PHASES;
            double total = 0;
            for (int j = 0; j < width; j++) {
                double x = (j - HALF + 1) - f;
                double window = 0.42 + 0.5 * Math.cos(Math.PI * x / HALF) + 0.08 * Math.cos(2 * Math.PI * x / HALF);
                double sinc = x == 0 ? 1 : Math.sin(Math.PI * x) / (Math.PI * x);
                SINC[p * width + j] = sinc * window;
                total += SINC[p * width + j];
            }
            for (int j = 0; j < width; j++) SINC[p * width + j] /= total;
        }
    }

    /**
     * length samples of a 16-bit sound read from song position start (fractional) on, each the next 1 + rate on,
     * into out: floats in -1..1, zeros where the song has none.
     */
    static void read(short[] sound, double start, double rate, int length, float[] out) {
        int width = 2 * HALF, n = sound.length;
        for (int i = 0; i < length; i++) {
            double pos = start + (1.0 + rate) * i;
            double whole = Math.floor(pos);
            int phase = (int) Math.floor((pos - whole) * PHASES + 0.5);
            if (phase == PHASES) {
                whole += 1;
                phase = 0;
            }
            long first = (long) whole - HALF + 1;
            double acc = 0;
            int base = phase * width;
            for (int j = 0; j < width; j++) {
                long at = first + j;
                if (at >= 0 && at < n) acc += sound[(int) at] * SINC[base + j];
            }
            out[i] = (float) (acc / 32768.0);
        }
    }

    /** The song sample under the next slice's first stream sample. */
    double pos;
    /** How much faster the song runs in the stream than in its copy. */
    double rate;
    /** The speed was learned here (not only the tracker's first guess). */
    boolean known;
    /** The last gap measured (samples; positive: the copy is read too early), or NaN: none clear. For the log. */
    double gap = Double.NaN;
    /** Gaps measured clearly so far: the copy is the song playing (a song under talking too). */
    int clear;

    private final double[] crossRe = new double[BINS], crossIm = new double[BINS], size = new double[BINS];
    private final double[] wRe = new double[BINS], wIm = new double[BINS], lags = new double[SIZE];
    private final FrameFft fft = new FrameFft(SIZE);
    private int count;

    /** Starts over at pos (a new song, a jump); a speed from the tracker only while none is learned here. */
    void place(double at, Double guess) {
        pos = at;
        if (guess != null && !known) rate = Math.min(Math.max(guess, -MAX_RATE), MAX_RATE);
        java.util.Arrays.fill(crossRe, 0);
        java.util.Arrays.fill(crossIm, 0);
        java.util.Arrays.fill(size, 0);
        count = 0;
    }

    /** The copy's next slice (both channels) into left/right, and moves on past it. */
    void slice(SongCopy copy, float[] left, float[] right) {
        read(copy.left, pos, rate, HOP, left);
        read(copy.right, pos, rate, HOP, right);
        pos += (1.0 + rate) * HOP;
    }

    /** The cancellers that just took a slice's song out: every BLOCK of them, the gap is measured and followed. */
    void measure(Canceller[] cancellers) {
        for (Canceller c : cancellers) {
            for (int k = 0; k < BINS; k++) {
                double xr = c.histRe[k * TAPS], xi = c.histIm[k * TAPS]; // (the newest song frame)
                double w = c.share[k], yr = c.yr[k], yi = c.yi[k];
                crossRe[k] += w * (yr * xr + yi * xi);
                crossIm[k] += w * (yi * xr - yr * xi);
                size[k] += w * Math.sqrt(yr * yr + yi * yi) * Math.sqrt(xr * xr + xi * xi);
            }
        }
        count += 1;
        if (count < BLOCK) return;
        double found = gap();
        java.util.Arrays.fill(crossRe, 0);
        java.util.Arrays.fill(crossIm, 0);
        java.util.Arrays.fill(size, 0);
        count = 0;
        gap = found;
        if (Double.isNaN(found)) return; // not clear enough (talking, a quiet part): place and speed carry on
        clear += 1;
        pos -= KP * found;
        rate = Math.min(Math.max(rate - KI * found / (BLOCK * HOP), -MAX_RATE), MAX_RATE);
        known = true;
    }

    /** How many samples later the song is in the stream than in the copy, or NaN when it can't be told. */
    private double gap() {
        java.util.Arrays.fill(wRe, 0);
        java.util.Arrays.fill(wIm, 0);
        double total = 0;
        for (int k = LOW_BIN; k < HIGH_BIN; k++) {
            wRe[k] = crossRe[k] / (size[k] + 1e-30);
            wIm[k] = crossIm[k] / (size[k] + 1e-30);
            total += Math.sqrt(wRe[k] * wRe[k] + wIm[k] * wIm[k]);
        }
        if (total <= 1e-12) return Double.NaN;
        fft.irfft(wRe, wIm, lags);
        int peak = 0;
        double best = Double.NEGATIVE_INFINITY;
        for (int i = 0; i <= 2 * MAX_GAP; i++) {
            double v = near(i);
            if (v > best) {
                best = v;
                peak = i;
            }
        }
        if (best < SURE * total || peak == 0 || peak == 2 * MAX_GAP) return Double.NaN;
        double a = near(peak - 1), b = best, c = near(peak + 1);
        double bend = a - 2 * b + c;
        double fine = bend < 0 ? 0.5 * (a - c) / bend : 0.0;
        return peak - MAX_GAP + fine;
    }

    private double near(int i) {
        return lags[(i - MAX_GAP + SIZE) % SIZE] * SIZE / 2;
    }
}
