package app.israel.cinema;

/**
 * Splits a short piece of 8-bit sound into bass, mids and the visualizer's bars. A slow automatic
 * gain follows the music's own loudness, so the phone's volume doesn't change what counts as a hit.
 * No Android classes, so it runs in a plain JVM test.
 */
final class Spectrum {
    private static final double BASS_TOP = 160;
    private static final double MID_TOP = 2000;
    /** How slowly the gain comes back up after a loud part: about 20 seconds to double. */
    private static final double GAIN_DECAY = 0.9993;
    /**
     * The quietest tone told from rounding, as a share of full scale. One 8-bit step is 1/128, but a
     * piece of 1024 samples spreads its rounding noise so thin that a tenth of a step still shows.
     */
    private static final double NOISE = 0.1 / 128;

    private final int size;
    private final double bin;
    private final double[] real;
    private final double[] imaginary;
    private final double[] window;
    private final double[] power;
    private double loudest;

    double bass;
    double mid;
    final float[] bars;

    /** {@code size}: samples in each piece, a power of two. */
    Spectrum(int size, double rate, float[] bars) {
        this.size = size;
        this.bars = bars;
        bin = rate / size;
        real = new double[size];
        imaginary = new double[size];
        window = new double[size];
        power = new double[size / 2];
        for (int i = 0; i < size; i++) window[i] = 1 - Math.cos(2 * Math.PI * i / size);
    }

    /** Forgets how loud the music was, when the samples start coming at another scale. */
    void rescale() {
        loudest = 0;
    }

    /** Reads unsigned 8-bit samples around 128, as Android's Visualizer gives them. */
    void read(byte[] wave) {
        double mean = 0;
        for (int i = 0; i < size; i++) mean += wave[i] & 255;
        mean /= size;
        for (int i = 0; i < size; i++) {
            real[i] = ((wave[i] & 255) - mean) / 128 * window[i];
            imaginary[i] = 0;
        }
        transform();

        double low = 0;
        double middle = 0;
        double[] peaks = new double[bars.length];
        for (int k = 1; k < power.length; k++) {
            power[k] = 4 * (real[k] * real[k] + imaginary[k] * imaginary[k]) / ((double) size * size);
            double hertz = k * bin;
            if (hertz <= BASS_TOP) low += power[k];
            else if (hertz <= MID_TOP) middle += power[k];
            if (hertz < 40) continue;
            int bar = (int) (Math.log(hertz / 40) / Math.log(12_000 / 40.0) * bars.length);
            if (bar < bars.length) peaks[bar] = Math.max(peaks[bar], power[k]);
        }
        loudest = Math.max(loudest * GAIN_DECAY, Math.sqrt(low + middle));
        double gain = Math.sqrt(low + middle) < NOISE ? 0 : 1 / Math.max(NOISE * 4, loudest);
        bass = level(low, gain);
        mid = level(middle, gain);
        for (int i = 0; i < bars.length; i++) bars[i] = (float) Math.max(level(peaks[i], gain), bars[i] * 0.86);
    }

    /** Square-rooted, so quiet and loud parts read alike, as in the desktop theme's bass map. */
    private static double level(double power, double gain) {
        return Math.min(1, Math.sqrt(Math.sqrt(power) * gain));
    }

    /** An in-place radix-2 FFT of {@link #real} and {@link #imaginary}. */
    private void transform() {
        for (int i = 1, j = 0; i < size; i++) {
            int bit = size >> 1;
            for (; (j & bit) != 0; bit >>= 1) j ^= bit;
            j ^= bit;
            if (i < j) {
                double swap = real[i];
                real[i] = real[j];
                real[j] = swap;
            }
        }
        for (int length = 2; length <= size; length <<= 1) {
            double step = -2 * Math.PI / length;
            for (int k = 0; k < length / 2; k++) {
                double cos = Math.cos(step * k);
                double sin = Math.sin(step * k);
                for (int i = k; i < size; i += length) {
                    int other = i + length / 2;
                    double re = real[other] * cos - imaginary[other] * sin;
                    double im = real[other] * sin + imaginary[other] * cos;
                    real[other] = real[i] - re;
                    imaginary[other] = imaginary[i] - im;
                    real[i] += re;
                    imaginary[i] += im;
                }
            }
        }
    }
}
