package oto.audiotools;

import java.util.ArrayList;
import java.util.List;

/** Integrated BS.1770 loudness for mono and stereo, with a separate sample peak. */
final class Loudness {
    private static final double OFFSET = -0.691;
    private static final double ABSOLUTE_GATE = Math.pow(10, (-70 - OFFSET) / 10);

    private final Filter[] shelves;
    private final Filter[] highPasses;
    private final double[] quarters = new double[4];
    private final List<Double> blocks = new ArrayList<>();
    private final int step;
    private int frames;
    private int elapsedSteps;
    private double energy;
    private double frameEnergy;
    private double peak;

    Loudness(int rate, int channels) {
        if (rate < 8000 || channels < 1 || channels > 2) throw new IllegalArgumentException("Mono o stereo richiesto");
        step = Math.round(rate / 10f);
        shelves = new Filter[channels];
        highPasses = new Filter[channels];
        for (int i = 0; i < channels; i++) {
            double k = Math.tan(Math.PI * 1681.974450955533 / rate);
            double q = 0.7071752369554196;
            double v = Math.pow(10, 3.999843853973347 / 20);
            double mid = Math.pow(v, 0.4996667741545416);
            double a = 1 + k / q + k * k;
            shelves[i] = new Filter((v + mid * k / q + k * k) / a,
                    2 * (k * k - v) / a, (v - mid * k / q + k * k) / a,
                    2 * (k * k - 1) / a, (1 - k / q + k * k) / a);
            k = Math.tan(Math.PI * 38.13547087602444 / rate);
            q = 0.5003270373238773;
            a = 1 + k / q + k * k;
            highPasses[i] = new Filter(1, -2, 1, 2 * (k * k - 1) / a, (1 - k / q + k * k) / a);
        }
    }

    void sample(int channel, double value) {
        peak = Math.max(peak, Math.abs(value));
        double weighted = highPasses[channel].apply(shelves[channel].apply(value));
        frameEnergy += weighted * weighted;
        if (channel != shelves.length - 1) return;
        energy += frameEnergy;
        frameEnergy = 0;
        if (++frames != step) return;
        quarters[elapsedSteps++ % 4] = energy;
        frames = 0;
        energy = 0;
        if (elapsedSteps < 4) return;
        double block = (quarters[0] + quarters[1] + quarters[2] + quarters[3]) / (4 * step);
        if (block >= ABSOLUTE_GATE) blocks.add(block);
    }

    double integrated() {
        if (blocks.isEmpty()) return Double.NEGATIVE_INFINITY;
        double sum = 0;
        for (double block : blocks) sum += block;
        double gate = Math.max(ABSOLUTE_GATE, sum / blocks.size() / 10);
        int count = 0;
        sum = 0;
        for (double block : blocks) {
            if (block < gate) continue;
            sum += block;
            count++;
        }
        return OFFSET + 10 * Math.log10(sum / count);
    }

    double peak() {
        return peak;
    }

    private static final class Filter {
        final double b0, b1, b2, a1, a2;
        double z1, z2;

        Filter(double b0, double b1, double b2, double a1, double a2) {
            this.b0 = b0;
            this.b1 = b1;
            this.b2 = b2;
            this.a1 = a1;
            this.a2 = a2;
        }

        double apply(double input) {
            double output = b0 * input + z1;
            z1 = b1 * input - a1 * output + z2;
            z2 = b2 * input - a2 * output;
            return output;
        }
    }
}
