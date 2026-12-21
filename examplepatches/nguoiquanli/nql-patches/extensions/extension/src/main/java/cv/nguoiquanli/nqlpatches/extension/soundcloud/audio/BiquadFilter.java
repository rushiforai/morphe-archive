package cv.nguoiquanli.nqlpatches.extension.soundcloud.audio;

import java.util.Arrays;

/**
 * Direct-Form II Transposed biquad filter with click-free coefficient gliding.
 */
final class BiquadFilter {

    private static final double QUIET_EPS = 1e-7;

    private double b0 = 1.0, b1, b2, a1, a2;
    private double tb0 = 1.0, tb1, tb2, ta1, ta2;
    private double db0, db1, db2, da1, da2;
    private int glideLeft;
    private double[] z1 = new double[0];
    private double[] z2 = new double[0];

    void setChannels(int channels) {
        int ch = Math.max(1, channels);
        if (z1.length != ch) {
            z1 = new double[ch];
            z2 = new double[ch];
        } else {
            clear();
        }
    }

    void clear() {
        Arrays.fill(z1, 0.0);
        Arrays.fill(z2, 0.0);
    }

    boolean peaking(double centerHz, double gainDb, double octaves, double sampleRate) {
        if (!usable(centerHz, sampleRate)) {
            passThrough();
            return false;
        }
        double a = Math.pow(10.0, gainDb / 40.0);
        double w0 = 2.0 * Math.PI * centerHz / sampleRate;
        double sin = Math.sin(w0);
        double cos = Math.cos(w0);
        double alpha = sin * Math.sinh((Math.log(2.0) * 0.5) * octaves * (w0 / Math.max(1e-9, sin)));
        set(
                1.0 + alpha * a, -2.0 * cos, 1.0 - alpha * a,
                1.0 + alpha / a, -2.0 * cos, 1.0 - alpha / a
        );
        return true;
    }

    boolean lowShelf(double cornerHz, double gainDb, double sampleRate) {
        if (!usable(cornerHz, sampleRate)) {
            passThrough();
            return false;
        }
        double a = Math.pow(10.0, gainDb / 40.0);
        double w0 = 2.0 * Math.PI * cornerHz / sampleRate;
        double sin = Math.sin(w0);
        double cos = Math.cos(w0);
        double alpha = sin * 0.5 * Math.sqrt(2.0);
        double twoSqrtAAlpha = 2.0 * Math.sqrt(a) * alpha;
        set(
                a * ((a + 1.0) - (a - 1.0) * cos + twoSqrtAAlpha),
                2.0 * a * ((a - 1.0) - (a + 1.0) * cos),
                a * ((a + 1.0) - (a - 1.0) * cos - twoSqrtAAlpha),
                (a + 1.0) + (a - 1.0) * cos + twoSqrtAAlpha,
                -2.0 * ((a - 1.0) + (a + 1.0) * cos),
                (a + 1.0) + (a - 1.0) * cos - twoSqrtAAlpha
        );
        return true;
    }

    void lowPass(double cutoffHz, double q, double sampleRate) {
        if (!usable(cutoffHz, sampleRate)) {
            passThrough();
            return;
        }
        double w0 = 2.0 * Math.PI * cutoffHz / sampleRate;
        double sin = Math.sin(w0);
        double cos = Math.cos(w0);
        double alpha = sin / (2.0 * Math.max(0.1, q));
        set(
                (1.0 - cos) * 0.5, 1.0 - cos, (1.0 - cos) * 0.5,
                1.0 + alpha, -2.0 * cos, 1.0 - alpha
        );
    }

    void highPass(double cutoffHz, double q, double sampleRate) {
        if (!usable(cutoffHz, sampleRate)) {
            passThrough();
            return;
        }
        double w0 = 2.0 * Math.PI * cutoffHz / sampleRate;
        double sin = Math.sin(w0);
        double cos = Math.cos(w0);
        double alpha = sin / (2.0 * Math.max(0.1, q));
        set(
                (1.0 + cos) * 0.5, -(1.0 + cos), (1.0 + cos) * 0.5,
                1.0 + alpha, -2.0 * cos, 1.0 - alpha
        );
    }

    void passThrough() {
        b0 = 1.0;
        b1 = b2 = a1 = a2 = 0.0;
        glideLeft = 0;
    }

    private static boolean usable(double hz, double sampleRate) {
        return sampleRate > 0.0 && hz > 0.0 && hz < sampleRate * 0.45;
    }

    private void set(double nb0, double nb1, double nb2, double na0, double na1, double na2) {
        b0 = nb0 / na0;
        b1 = nb1 / na0;
        b2 = nb2 / na0;
        a1 = na1 / na0;
        a2 = na2 / na0;
        glideLeft = 0;
    }

    void copyCoefficients(BiquadFilter other) {
        b0 = other.b0;
        b1 = other.b1;
        b2 = other.b2;
        a1 = other.a1;
        a2 = other.a2;
        glideLeft = 0;
    }

    void glideTo(BiquadFilter other, int frames) {
        if (frames <= 0) {
            copyCoefficients(other);
            return;
        }
        tb0 = other.b0;
        tb1 = other.b1;
        tb2 = other.b2;
        ta1 = other.a1;
        ta2 = other.a2;
        db0 = (tb0 - b0) / frames;
        db1 = (tb1 - b1) / frames;
        db2 = (tb2 - b2) / frames;
        da1 = (ta1 - a1) / frames;
        da2 = (ta2 - a2) / frames;
        glideLeft = frames;
    }

    void advance() {
        if (glideLeft == 0) return;
        if (--glideLeft == 0) {
            b0 = tb0;
            b1 = tb1;
            b2 = tb2;
            a1 = ta1;
            a2 = ta2;
        } else {
            b0 += db0;
            b1 += db1;
            b2 += db2;
            a1 += da1;
            a2 += da2;
        }
    }

    boolean isGliding() {
        return glideLeft > 0;
    }

    boolean isQuiet() {
        for (int i = 0; i < z1.length; i++) {
            if (Math.abs(z1[i]) > QUIET_EPS || Math.abs(z2[i]) > QUIET_EPS) {
                return false;
            }
        }
        return true;
    }

    double process(int channel, double x) {
        double y = b0 * x + z1[channel];
        double nz1 = b1 * x - a1 * y + z2[channel];
        double nz2 = b2 * x - a2 * y;
        if (!Double.isFinite(y) || !Double.isFinite(nz1) || !Double.isFinite(nz2)) {
            z1[channel] = 0.0;
            z2[channel] = 0.0;
            return x;
        }
        z1[channel] = nz1;
        z2[channel] = nz2;
        return y;
    }
}
