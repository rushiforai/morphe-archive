// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/dsp/Biquad.java
// Java / Pure JVM DSP / Robert Bristow-Johnson Audio EQ Cookbook biquad filter with click-free gliding
// Derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.extension.soundcloud.dsp;

import java.util.Arrays;

public final class Biquad {
    private static final double QUIET = 1e-6;

    private double b0 = 1, b1, b2, a1, a2;
    private double tb0 = 1, tb1, tb2, ta1, ta2;
    private double db0, db1, db2, da1, da2;
    private int glideLeft;
    private double[] z1 = new double[0];
    private double[] z2 = new double[0];

    public void setChannels(int channels) {
        z1 = new double[channels];
        z2 = new double[channels];
    }

    public void clear() {
        Arrays.fill(z1, 0);
        Arrays.fill(z2, 0);
    }

    public boolean peaking(double centerHz, double gainDb, double octaves, double sampleRate) {
        if (!usable(centerHz, sampleRate)) {
            passThrough();
            return false;
        }
        double a = Math.pow(10, gainDb / 40.0);
        double w0 = 2.0 * Math.PI * centerHz / sampleRate;
        double sin = Math.sin(w0);
        double cos = Math.cos(w0);
        double alpha = sin * Math.sinh(Math.log(2.0) / 2.0 * octaves * w0 / sin);
        set(1.0 + alpha * a, -2.0 * cos, 1.0 - alpha * a, 1.0 + alpha / a, -2.0 * cos, 1.0 - alpha / a);
        return true;
    }

    public boolean lowShelf(double cornerHz, double gainDb, double sampleRate) {
        if (!usable(cornerHz, sampleRate)) {
            passThrough();
            return false;
        }
        double a = Math.pow(10, gainDb / 40.0);
        double w0 = 2.0 * Math.PI * cornerHz / sampleRate;
        double sin = Math.sin(w0);
        double cos = Math.cos(w0);
        double alpha = sin / 2.0 * Math.sqrt(2.0);
        double root = 2.0 * Math.sqrt(a) * alpha;
        set(
                a * ((a + 1.0) - (a - 1.0) * cos + root),
                2.0 * a * ((a - 1.0) - (a + 1.0) * cos),
                a * ((a + 1.0) - (a - 1.0) * cos - root),
                (a + 1.0) + (a - 1.0) * cos + root,
                -2.0 * ((a - 1.0) + (a + 1.0) * cos),
                (a + 1.0) + (a - 1.0) * cos - root
        );
        return true;
    }

    private static boolean usable(double hz, double sampleRate) {
        return sampleRate > 0 && hz > 0 && hz < sampleRate * 0.45;
    }

    public void passThrough() {
        b0 = 1;
        b1 = b2 = a1 = a2 = 0;
        glideLeft = 0;
    }

    private void set(double nb0, double nb1, double nb2, double na0, double na1, double na2) {
        b0 = nb0 / na0;
        b1 = nb1 / na0;
        b2 = nb2 / na0;
        a1 = na1 / na0;
        a2 = na2 / na0;
        glideLeft = 0;
    }

    public void copyCoefficients(Biquad other) {
        b0 = other.b0;
        b1 = other.b1;
        b2 = other.b2;
        a1 = other.a1;
        a2 = other.a2;
        glideLeft = 0;
    }

    public void glideTo(Biquad other, int frames) {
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

    public void advance() {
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

    public boolean isGliding() {
        return glideLeft > 0;
    }

    public boolean isQuiet() {
        for (int i = 0; i < z1.length; i++) {
            if (Math.abs(z1[i]) > QUIET || Math.abs(z2[i]) > QUIET) {
                return false;
            }
        }
        return true;
    }

    public double process(int channel, double x) {
        double y = b0 * x + z1[channel];
        z1[channel] = b1 * x - a1 * y + z2[channel];
        z2[channel] = b2 * x - a2 * y;
        return y;
    }

    public double magnitudeAt(double hz, double sampleRate) {
        double w = 2.0 * Math.PI * hz / sampleRate;
        double cos1 = Math.cos(w), sin1 = Math.sin(w);
        double cos2 = Math.cos(2.0 * w), sin2 = Math.sin(2.0 * w);
        double numRe = b0 + b1 * cos1 + b2 * cos2, numIm = -(b1 * sin1 + b2 * sin2);
        double denRe = 1.0 + a1 * cos1 + a2 * cos2, denIm = -(a1 * sin1 + a2 * sin2);
        return Math.hypot(numRe, numIm) / Math.hypot(denRe, denIm);
    }
}
