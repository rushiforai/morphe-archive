package app.israel.cinema;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

/**
 * Finds and grades bass hits live. It is the desktop theme's bass map made causal: desktop reads a
 * song's whole waveform ahead of time, while Android only hears the music as it plays, so every rank
 * here is against what the song has played so far.
 *
 * <p>Feed it one bass and one mid level (0..1, square-rooted) about every 20 ms. No Android classes,
 * so it runs in a plain JVM test.
 */
final class BassDetector {
    /** One graded hit. Levels: 0 light, 1 kick, 2 heavy, 3 massive. */
    static final class Hit {
        final long time;
        final float energy;
        final int level;
        final boolean drop;
        /** Among the song's biggest so far, so it gets the cinema layer. */
        final boolean cinema;
        /** Where it sits among the cinema hits: 0 just made it, 1 the very biggest. */
        final float cinemaRank;

        Hit(long time, float energy, int level, boolean drop, boolean cinema, float cinemaRank) {
            this.time = time;
            this.energy = energy;
            this.level = level;
            this.drop = drop;
            this.cinema = cinema;
            this.cinemaRank = cinemaRank;
        }
    }

    private static final class Peak {
        final long time;
        final double prominence;
        final double weight;

        Peak(long time, double prominence, double weight) {
            this.time = time;
            this.prominence = prominence;
            this.weight = weight;
        }
    }

    // The desktop map's tuned values.
    private static final double K = 0.35;
    private static final double REF_PERCENTILE = 0.7;
    private static final double FLOOR = 0.2;
    private static final double WOBBLE = 0.12;
    private static final double HELD = 0.35;
    private static final double STEEP = 0.6;
    private static final double SLOW = 0.25;
    private static final double MIN_PROMINENCE = 0.04;
    private static final long BACK_MS = 260;
    private static final long STEEP_MS = 120;
    private static final long LOCAL_MS = 8000;
    private static final long SONG_MS = 45_000;
    private static final long GAP_MS = 140;
    private static final int MAX_IN_2S = 8;
    private static final long CINEMA_SPACING_MS = 1000;
    private static final long DROP_SPACING_MS = 12_000;
    private static final int HISTORY = 400;

    private static final int RING = 64;
    private final long[] times = new long[RING];
    private final double[] lows = new double[RING];
    private final double[] mids = new double[RING];
    private int samples;
    private double loud;

    private final Deque<Peak> peaks = new ArrayDeque<>();
    private final Deque<Peak> hits = new ArrayDeque<>();
    private long lastHit = Long.MIN_VALUE / 2;
    private long lastCinema = Long.MIN_VALUE / 2;
    private long lastDrop = Long.MIN_VALUE / 2;

    /** 0.35 hears more hits, 0.65 only the heaviest. */
    volatile float strict = 0.5f;
    /** The share of a song's hits that get the cinema layer. */
    volatile float cinemaTop = 0.08f;

    /** Forgets the song; call it when the track changes. */
    void reset() {
        samples = 0;
        loud = 0;
        peaks.clear();
        hits.clear();
        lastHit = lastCinema = lastDrop = Long.MIN_VALUE / 2;
    }

    /** Takes one reading and returns the hit that has just peaked, or null. */
    Hit push(long time, double low, double mid) {
        int i = samples++;
        times[i % RING] = time;
        // Averaging three readings kills sub-bass ripple and keeps the dips between hits.
        lows[i % RING] = i < 2 ? low : (low + raw(i - 1) + raw(i - 2)) / 3;
        raws[i % RING] = low;
        mids[i % RING] = mid;
        loud = Math.max(loud * 0.9996, lows[i % RING]);
        if (i < 4) return null;

        int p = i - 1;
        if (!(low(p) >= low(p - 1) && low(p) > low(i))) return null;
        return peak(p);
    }

    private final double[] raws = new double[RING];

    private double raw(int i) { return raws[i % RING]; }
    private double low(int i) { return lows[i % RING]; }

    private Hit peak(int p) {
        long time = times[p % RING];
        double top = low(p);
        double valley = top;
        int valleyAt = p;
        double steepLow = top;
        int oldest = Math.max(0, samples - RING + 1);
        for (int k = p - 1; k >= oldest && time - times[k % RING] <= BACK_MS && low(k) <= top; k--) {
            if (low(k) < valley) {
                valley = low(k);
                valleyAt = k;
            }
            if (time - times[k % RING] <= STEEP_MS) steepLow = Math.min(steepLow, low(k));
        }
        double prominence = top - valley;
        double midRise = 0;
        for (int k = valleyAt; k <= p; k++) midRise = Math.max(midRise, mids[k % RING] - mids[valleyAt % RING]);

        while (!peaks.isEmpty() && time - peaks.peekFirst().time > SONG_MS) peaks.removeFirst();
        double big = percentile(prominences(Long.MIN_VALUE, 0), 0.9);
        peaks.addLast(new Peak(time, prominence, 0));
        big = Math.max(big, peaks.size() < 4 ? prominence : 0);

        if (prominence < Math.max(MIN_PROMINENCE, big * FLOOR) || top < loud * 0.38) return null;
        double[] local = prominences(time - LOCAL_MS, Math.max(MIN_PROMINENCE, big * 0.3));
        double ref = local.length >= 4 ? percentile(local, REF_PERCENTILE) : big;
        if (prominence < K * (strict / 0.5) * ref) return null;
        double relative = prominence / Math.max(1e-6, top);
        if (relative < WOBBLE && prominence < big * 0.6) return null; // a wobble on a held note
        if (top - steepLow < (relative < HELD ? STEEP : SLOW) * prominence) return null; // a slow swell
        if (midRise > prominence * 1.6 && prominence < ref * 0.8) return null; // a snare or a voice
        if (time - lastHit < GAP_MS) return null;
        int recent = 0;
        double strongest = 0;
        for (Peak hit : hits) {
            if (time - hit.time < 2000) {
                recent++;
                strongest = Math.max(strongest, hit.prominence);
            }
        }
        if (recent >= MAX_IN_2S && prominence <= strongest) return null;
        return grade(time, prominence, top);
    }

    private Hit grade(long time, double prominence, double level) {
        double[] known = new double[hits.size()];
        int n = 0;
        for (Peak hit : hits) known[n++] = hit.prominence;
        double typical = known.length == 0 ? prominence : percentile(known, 0.5);
        double weight = 0.6 * prominence / Math.max(1e-6, typical) + 0.4 * level / Math.max(1e-6, loud);

        int lighter = 0;
        int near = 0;
        double[] around = new double[hits.size()];
        long[] gaps = new long[Math.max(0, hits.size() - 1)];
        int g = 0;
        Peak before = null;
        for (Peak hit : hits) {
            if (hit.weight < weight) lighter++;
            if (time - hit.time <= 3000) around[near++] = hit.weight;
            if (before != null) gaps[g++] = hit.time - before.time;
            before = hit;
        }
        int count = hits.size();
        // With few hits heard yet, lean on "a normal kick" rather than on a rank among three.
        double rank = (lighter + 4 * 0.5) / (count + 4.0);
        double stand = 0.5;
        if (near >= 3) {
            double median = percentile(Arrays.copyOf(around, near), 0.5);
            stand = clamp((weight / Math.max(1e-6, median) - 0.7) / 0.8);
        }
        double energy = clamp(0.7 * rank + 0.3 * stand);
        int grade = energy >= 0.9 ? 3 : energy >= 0.7 ? 2 : energy >= 0.35 ? 1 : 0;

        // A drop: a strong hit after a silence that is long for this song.
        boolean drop = false;
        if (count >= 8) {
            Arrays.sort(gaps);
            long quiet = Math.max(1500, 4 * gaps[gaps.length / 2]);
            drop = time - lastHit >= quiet && prominence >= typical * 0.8 && time - lastDrop >= DROP_SPACING_MS;
        }
        if (drop) {
            lastDrop = time;
            grade = 3;
            energy = 1;
        }

        // Weights, unlike energies, mean the same early in a song as late in it.
        boolean biggest = grade == 3;
        float cinemaRank = 0.5f;
        if (count >= 16) {
            double[] weights = new double[count];
            int w = 0;
            for (Peak hit : hits) weights[w++] = hit.weight;
            double cut = percentile(weights, 1 - Math.max(0.01, Math.min(0.5, cinemaTop)));
            double heaviest = percentile(weights, 1);
            biggest = weight >= cut && energy > 0.5;
            cinemaRank = (float) clamp((weight - cut) / Math.max(0.05, heaviest - cut));
        }
        boolean cinema = drop || (biggest && time - lastCinema >= CINEMA_SPACING_MS);
        if (drop) cinemaRank = 1;
        if (cinema) lastCinema = time;

        hits.addLast(new Peak(time, prominence, weight));
        if (hits.size() > HISTORY) hits.removeFirst();
        lastHit = time;
        return new Hit(time, (float) energy, grade, drop, cinema, cinemaRank);
    }

    private double[] prominences(long since, double atLeast) {
        double[] values = new double[peaks.size()];
        int n = 0;
        for (Peak peak : peaks) {
            if (peak.time >= since && peak.prominence >= atLeast) values[n++] = peak.prominence;
        }
        return Arrays.copyOf(values, n);
    }

    private static double percentile(double[] values, double p) {
        if (values.length == 0) return 0;
        double[] sorted = values.clone();
        Arrays.sort(sorted);
        return sorted[Math.min(sorted.length - 1, (int) (sorted.length * p))];
    }

    private static double clamp(double value) {
        return Math.max(0, Math.min(1, value));
    }
}
