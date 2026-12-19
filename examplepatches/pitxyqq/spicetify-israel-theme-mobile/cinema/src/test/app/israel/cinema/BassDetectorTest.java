package app.israel.cinema;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Plain-JVM checks on synthetic songs: {@code java app.israel.cinema.BassDetectorTest}. */
public final class BassDetectorTest {
    private static int failures;

    /** Bass level of decaying kicks at the given times and strengths, over a quiet noise bed. */
    private static double level(double t, double[][] kicks, double decay, Random noise) {
        double power = 0.0004 + noise.nextDouble() * 0.0004;
        for (double[] kick : kicks) {
            double age = t - kick[0];
            if (age >= 0 && age < 1500) power += kick[1] * Math.min(1, (age + 10) / 25) * Math.exp(-age / decay);
        }
        return Math.sqrt(Math.min(1, power));
    }

    private static List<BassDetector.Hit> run(BassDetector detector, double[][] kicks, double decay, int length) {
        Random noise = new Random(7);
        List<BassDetector.Hit> hits = new ArrayList<>();
        // Uneven steps, as a phone's polling thread gives.
        for (double t = 0; t < length; t += 18 + noise.nextInt(7)) {
            BassDetector.Hit hit = detector.push((long) t, level(t, kicks, decay, noise), 0.1);
            if (hit != null) hits.add(hit);
        }
        return hits;
    }

    private static double[][] beat(int from, int to, double every, double strength) {
        List<double[]> kicks = new ArrayList<>();
        for (double t = from; t < to; t += every) kicks.add(new double[] {t, strength});
        return kicks.toArray(new double[0][]);
    }

    private static int matched(double[][] kicks, List<BassDetector.Hit> hits, long tolerance) {
        int found = 0;
        for (double[] kick : kicks) {
            for (BassDetector.Hit hit : hits) {
                if (hit.time >= kick[0] - 10 && hit.time <= kick[0] + tolerance) {
                    found++;
                    break;
                }
            }
        }
        return found;
    }

    /** The whole path from sound: a 55 Hz kick under a melody, as 8-bit captures at a phone volume. */
    private static void sound(double volume, boolean scaled) {
        int size = 1024;
        int rate = 48_000;
        Spectrum spectrum = new Spectrum(size, rate, new float[24]);
        BassDetector detector = new BassDetector();
        Random noise = new Random(3);
        double[][] kicks = beat(0, 22_000, 600, 1);
        List<BassDetector.Hit> hits = new ArrayList<>();
        byte[] wave = new byte[size];
        double[] heard = new double[size];
        for (double at = 100; at < 22_000; at += 18 + noise.nextInt(7)) {
            for (int i = 0; i < size; i++) {
                double t = at / 1000 + (i - size) / (double) rate;
                double value = 0.06 * Math.sin(2 * Math.PI * 660 * t) + 0.04 * Math.sin(2 * Math.PI * 1500 * t);
                double age = t < 0 ? 9 : t % 0.6;
                value += 0.6 * Math.min(1, age / 0.004) * Math.exp(-age / 0.11) * Math.sin(2 * Math.PI * 55 * age);
                heard[i] = value * volume;
            }
            // Android's scaled capture stretches each block it mixes to its own peak.
            for (int block = 0; block < size; block += 256) {
                double peak = 0;
                for (int i = block; i < block + 256; i++) peak = Math.max(peak, Math.abs(heard[i]));
                for (int i = block; i < block + 256; i++) {
                    wave[i] = (byte) (128 + Math.round(heard[i] * 127 / (scaled && peak > 0 ? peak : 1)));
                }
            }
            spectrum.read(wave);
            BassDetector.Hit hit = detector.push((long) at, spectrum.bass, spectrum.mid);
            if (hit != null) hits.add(hit);
        }
        int found = matched(kicks, hits, 130);
        check("sound at " + volume * 100 + "% volume" + (scaled ? ", scaled" : ""), found >= kicks.length * 0.9 && hits.size() <= kicks.length * 1.1,
                found + "/" + kicks.length + " caught, " + hits.size() + " fired");
    }

    private static void check(String name, boolean ok, String detail) {
        System.out.println((ok ? "ok    " : "FAIL  ") + name + "  (" + detail + ")");
        if (!ok) failures++;
    }

    public static void main(String[] args) {
        for (int bpm : new int[] {75, 100, 128, 150}) {
            double[][] kicks = beat(500, 60_000, 60_000.0 / bpm, 0.3);
            List<BassDetector.Hit> hits = run(new BassDetector(), kicks, 90, 60_000);
            int found = matched(kicks, hits, 90);
            check(bpm + " BPM kicks", found >= kicks.length * 0.95 && hits.size() <= kicks.length * 1.05,
                    found + "/" + kicks.length + " caught, " + hits.size() + " fired");
        }

        double[][] eights = beat(500, 60_000, 800, 0.35);
        List<BassDetector.Hit> held = run(new BassDetector(), eights, 320, 60_000);
        check("long 808s", matched(eights, held, 110) >= eights.length * 0.93 && held.size() <= eights.length * 1.08,
                matched(eights, held, 110) + "/" + eights.length + ", " + held.size() + " fired");

        check("silence", run(new BassDetector(), new double[0][], 90, 30_000).isEmpty(), "nothing fires");

        BassDetector swell = new BassDetector();
        int fired = 0;
        for (int t = 0; t < 30_000; t += 20) {
            if (swell.push(t, 0.4 + 0.2 * Math.sin(t / 1000.0 * Math.PI), 0.1) != null) fired++;
        }
        check("slow swells", fired == 0, fired + " fired");

        // One kick in twelve is three times as strong: those should own the cinema layer.
        double[][] accents = beat(500, 90_000, 500, 0.12);
        for (int i = 0; i < accents.length; i += 12) accents[i][1] = 0.4;
        List<BassDetector.Hit> graded = run(new BassDetector(), accents, 90, 90_000);
        int cinema = 0;
        int right = 0;
        for (BassDetector.Hit hit : graded) {
            if (!hit.cinema || hit.time < 15_000) continue;
            cinema++;
            for (int i = 0; i < accents.length; i += 12) {
                if (Math.abs(hit.time - accents[i][0] - 30) < 70) right++;
            }
        }
        check("cinema lands on the accents", cinema >= 8 && right >= cinema * 0.85, right + " of " + cinema);

        // A 4 s break, then the beat returns.
        double[][] first = beat(500, 30_000, 480, 0.3);
        double[][] second = beat(34_000, 60_000, 480, 0.3);
        double[][] song = new double[first.length + second.length][];
        System.arraycopy(first, 0, song, 0, first.length);
        System.arraycopy(second, 0, song, first.length, second.length);
        int drops = 0;
        long dropAt = 0;
        for (BassDetector.Hit hit : run(new BassDetector(), song, 90, 60_000)) {
            if (hit.drop) {
                drops++;
                dropAt = hit.time;
            }
        }
        check("one drop after the break", drops == 1 && Math.abs(dropAt - 34_000) < 120, drops + " drop at " + dropAt + " ms");

        for (double volume : new double[] {1, 0.3, 0.08, 0.03, 0.02}) sound(volume, false);
        sound(0.002, true);

        if (failures > 0) {
            System.out.println(failures + " failed");
            System.exit(1);
        }
        System.out.println("All passed");
    }
}
