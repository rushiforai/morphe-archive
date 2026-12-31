package app.ayham.extension.music.automix;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Where a blend sits that nobody placed (versions.md "Where the blend sits"): every exit of the playing
 * song, entry of the next one and length, scored together. The result is kept per pair, so a tick
 * only looks through a sorted list.
 */
final class BlendSearch {
    private BlendSearch() {
    }

    /** One place for a blend, on the playing song's end grid and the next song's grid. */
    static final class Spot {
        final int bars;
        final double mixOut, mixIn, clash, gap, score;

        Spot(int bars, double mixOut, double mixIn, double clash, double gap, double score) {
            this.bars = bars;
            this.mixOut = mixOut;
            this.mixIn = mixIn;
            this.clash = clash;
            this.gap = gap;
            this.score = score;
        }

        @Override
        public String toString() {
            return String.format(java.util.Locale.US, "score %.2f, both sing %d%%, %.1f s without bass", score, Math.round(clash * 100), gap);
        }
    }

    /** The lengths Auto tries (never 16 bars: only a length the user set or picked is that long). */
    static final int[] LENGTHS = {8, 4};
    /** What each of LENGTHS is worth: as usual, both songs calm there (or a long intro), keys or sub-bass styles clashing. */
    private static final double[] USUAL = {1.2, 0.7}, CALM = {1.2, 0.6}, CLASHING = {0.6, 0.8};
    /** The playing song's exit lies in its last 30%. */
    private static final double LATE = 0.7;
    /** Keys this many scale steps apart: each second both songs are above FULL of their usual level costs BOTH_FULL. */
    private static final int KEYS_APART = 2;
    private static final double BOTH_FULL = 0.2, FULL = 0.6;
    private static final double MAX_SEC = 34, MAX_LOST_SEC = 24, MAX_IN_SEC = 60, PAST_END_SEC = 0.25;
    private static final double SECTION_START = 0.6, SECTION_END = 0.4, ON_FULL_ENERGY = 0.4, ON_FIRST_DOWNBEAT = 0.3;
    private static final double BOTH_SING = 5, NO_BASS = 0.2, NO_BASS_FREE_SEC = 2, AFTER_SEC = 8, BASS = 0.3;
    private static final double LOST = 0.03, LOST_FREE_SEC = 6, SKIPPED = 0.03, SKIPPED_FREE_SEC = 16, FAR = 0.1, FAR_SEC = 30, CUT_VOICE = 0.6;
    /** The next song's singing before the mix-in, lost: each second after the first. */
    private static final double SINGING_SKIPPED = 0.06, SINGING_FREE_SEC = 1;
    private static final double STEP = 0.1;

    static final Planner.Memo<List<Spot>> KEPT = new Planner.Memo<>();

    /** Both songs have the curves the search reads. */
    static boolean canRun(Analysis cur, Analysis next) {
        return has(cur.loudnessCurve) && has(next.loudnessCurve) && has(cur.bassCurve) && has(next.bassCurve);
    }

    private static boolean has(Analysis.Curve c) {
        return c != null && c.values != null && c.values.length > 0;
    }

    /**
     * The best place starting at [lo] or later, or null. [bars]: the one length allowed (the
     * user's, or a picked preset's), else 0.
     * [clashing]: the keys or the sub-bass styles clash. [inPerOut]: the next song's seconds per
     * second of the playing one.
     */
    static Spot best(Analysis cur, Analysis next, Planner.Grid g, Planner.Grid tg, double inPerOut, double lo, boolean clashing, int bars, Planner.Sung sung) {
        boolean apart = keysApart(cur, next);
        List<Object> key = Arrays.asList(cur.loudnessCurve, cur.bassCurve, cur.vocals, cur.durationSec, cur.contentEndSec, cur.gridConfidence,
                next.loudnessCurve, next.bassCurve, next.vocals, next.durationSec, next.introEndSec, next.gridConfidence,
                g.downbeatSec, g.barSec, tg.downbeatSec, tg.barSec, inPerOut, clashing, apart, bars, new Planner.Deep(sung.out), new Planner.Deep(sung.in));
        List<Spot> spots = KEPT.get(key);
        if (spots == null) KEPT.put(key, spots = search(cur, next, g, tg, inPerOut, clashing, apart, bars, sung));
        for (Spot s : spots) if (s.mixOut >= lo) return s;
        return null;
    }

    /** Both keys are trusted and lie KEYS_APART steps or more from each other. */
    private static boolean keysApart(Analysis cur, Analysis next) {
        return Planner.harmonicEvidence(cur, next).confidence >= Planner.TRUSTED_KEY
                && scaleSteps(Planner.parsedKey(cur.keyName), Planner.parsedKey(next.keyName)) >= KEYS_APART;
    }

    /** How far apart two keys are on the circle of fifths, a minor key as its relative major; 0 when one isn't known. */
    static int scaleSteps(int[] a, int[] b) {
        if (a == null || b == null) return 0;
        int d = Math.floorMod(((a[0] + 3 * a[1]) - (b[0] + 3 * b[1])) * 7, 12);
        return Math.min(d, 12 - d);
    }

    private static List<Spot> search(Analysis cur, Analysis next, Planner.Grid g, Planner.Grid tg, double inPerOut, boolean clashing, boolean apart, int set, Planner.Sung sung) {
        List<Spot> spots = new ArrayList<>();
        double level = Planner.usualLevel(cur);
        if (!(level > 0)) return spots;
        double dur = cur.durationSec, end = Planner.audibleEnd(cur, level), lastIn = Math.min(next.durationSec * Planner.MAX_IN_SKIP, MAX_IN_SEC) + 1e-6;
        Song a = new Song(cur, sung.out, dur, level), b = new Song(next, sung.in, Math.min(next.durationSec, lastIn + 90), Planner.usualLevel(next));
        double first = tg.downbeatSec, full = Planner.fullEnergyPhrase(next, tg);
        double window = Planner.ENERGY_WINDOW_BEATS * g.beatSec;
        boolean calm = Planner.energyShare(cur, dur - g.barSec - window, dur - g.barSec) < Planner.CALM_ENERGY
                && Planner.energyShare(next, first, first + window) < Planner.CALM_ENERGY
                || Planner.or0(next.introEndSec) - first >= Planner.LONG_INTRO_BARS * tg.barSec;
        double[] worth = clashing ? CLASHING : calm ? CALM : USUAL;
        int grid = Planner.effectiveBlendBars(Integer.MAX_VALUE, cur.gridConfidence, next.gridConfidence);
        int[] lengths = set > 0 ? new int[]{Math.min(set, grid)} : LENGTHS;
        Map<Long, Double> sections = new java.util.HashMap<>();
        for (int l = 0; l < lengths.length; l++) {
            int bars = lengths[l];
            double span = bars * g.barSec;
            // (a length the user set is only bound by the songs' ends)
            if (set <= 0 && (bars > grid || span > MAX_SEC || span > next.durationSec * Planner.MAX_NEXT_SHARE)) continue;
            Map<Double, Double> entries = new LinkedHashMap<>();
            // (the blend ends before the next song does: a long length set doesn't fit every entry of a short one)
            double cap = Math.min(lastIn, next.durationSec - 0.3 - span * inPerOut);
            double landing = full - span * inPerOut;
            entry(entries, landing, ON_FULL_ENERGY, first, cap);
            entry(entries, first, ON_FIRST_DOWNBEAT, first, cap);
            for (int j : new int[]{-8, -4, 4, 8}) {
                entry(entries, landing + j * tg.barSec, 0, first, cap);
                entry(entries, first + Math.abs(j) * tg.barSec, 0, first, cap);
            }
            double last = g.downbeatSec + Math.floor((Math.min(end + PAST_END_SEC, dur - 0.3) - span - g.downbeatSec) / g.barSec) * g.barSec;
            // (a length the user set that is too long for that starts as late as it fits)
            double earliest = set > 0 ? Math.max(dur / 2, Math.min(dur * LATE, last)) : dur * LATE;
            for (double out = last; out >= earliest && end - out - span <= MAX_LOST_SEC; out -= g.barSec) {
                double exit = (set > 0 ? 0 : worth[l]) + SECTION_START * section(cur, out, level, sections) + SECTION_END * section(cur, out + span, level, sections)
                        - LOST * Math.max(0, end - out - span - LOST_FREE_SEC)
                        - CUT_VOICE * Planner.or0(Planner.voiceRisk(cur, out + span - 1.5, out + span, sung.out));
                for (Map.Entry<Double, Double> e : entries.entrySet()) {
                    Spot s = scored(a, b, bars, span, out, e.getKey(), inPerOut, exit + e.getValue(), first, apart);
                    if (s != null) spots.add(s);
                }
            }
        }
        // (equal scores: the first one tried)
        spots.sort((x, y) -> Double.compare(y.score, x.score));
        return spots;
    }

    private static void entry(Map<Double, Double> entries, double at, double bonus, double first, double cap) {
        if (at < first - 1e-6 || at > cap) return;
        entries.merge(Math.max(0, at), bonus, Math::max);
    }

    /** Null: both sing over V2_CLASH_MAX of it. */
    private static Spot scored(Song a, Song b, int bars, double span, double out, double in, double inPerOut, double score, double first, boolean apart) {
        int both = 0, known = 0, full = 0;
        double run = 0, gap = 0;
        for (double t = 0; t < span + AFTER_SEC; t += STEP) {
            int i = (int) Math.floor((out + t) / STEP), j = (int) Math.floor((in + t * inPerOut) / STEP);
            boolean inside = t < span;
            if (inside && a.known(i) && b.known(j)) {
                known++;
                if (a.sung(i) && b.sung(j)) both++;
            }
            if (inside && a.full(i) && b.full(j)) full++;
            // the bass changes hands halfway
            if (t < span / 2 ? a.bass(i) : b.bass(j)) run = 0;
            else gap = Math.max(gap, run += STEP);
        }
        double clash = known >= span / STEP / 2 ? both / (double) known : 0;
        if (clash > Planner.V2_CLASH_MAX) return null;
        double total = score - BOTH_SING * clash - NO_BASS * Math.max(0, gap - NO_BASS_FREE_SEC) - (apart ? BOTH_FULL * full * STEP : 0)
                - SKIPPED * Math.max(0, in - first - SKIPPED_FREE_SEC) - FAR * Math.max(0, in - FAR_SEC)
                - SINGING_SKIPPED * Math.max(0, b.sungBefore(in) - SINGING_FREE_SEC);
        return new Spot(bars, out, in, clash, gap, Math.round(total * 1e6) / 1e6);
    }

    /** How much the song changes at [t], 0 to 1: its level and bass over the 2 s after against the 2 s before. */
    private static double section(Analysis a, double t, double level, Map<Long, Double> kept) {
        return kept.computeIfAbsent(Math.round(t * 100), k -> {
            double loud = Math.abs(loud(a, t, level) - loud(a, t - 2, level)), low = Math.abs(low(a, t) - low(a, t - 2));
            return Math.min(1, (loud / 1.5 * 0.65 + low / 1.5 * 0.35) / 0.3);
        });
    }

    private static double loud(Analysis a, double t, double level) {
        return Math.min(1.5, Planner.or0(Planner.ampMean(a, t, t + 2)) / level);
    }

    private static double low(Analysis a, double t) {
        return Math.min(1.5, Planner.or0(Planner.bassMean(a, t, t + 2)));
    }

    /** A song in steps of 0.1 s: sung or not, or not known, whether it has bass and whether it is near its usual level. */
    private static final class Song {
        private final byte[] voice;
        /** The seconds sung before each step. */
        private final float[] sungSec;
        private final boolean[] bass, full;

        Song(Analysis a, double[][] spans, double sec, double level) {
            int n = (int) Math.ceil(sec / STEP) + 2;
            voice = new byte[n];
            bass = new boolean[n];
            full = new boolean[n];
            for (int i = 0; i < n; i++) {
                double v = Planner.vocalAt(a, i * STEP, spans);
                voice[i] = (byte) (Double.isNaN(v) ? -1 : v >= Planner.VOCAL_SUNG ? 1 : 0);
                bass[i] = Planner.or0(Planner.bassMean(a, i * STEP, i * STEP + STEP)) >= BASS;
                full[i] = Planner.or0(Planner.ampMean(a, i * STEP, i * STEP + STEP)) > FULL * level;
            }
            sungSec = new float[n + 1];
            for (int i = 0; i < n; i++) sungSec[i + 1] = (float) (sungSec[i] + (voice[i] > 0 ? STEP : 0));
        }

        double sungBefore(double t) {
            return sungSec[(int) Planner.clamp(Math.round(t / STEP), 0, voice.length)];
        }

        /** (past the song's end it is silent, and known to be) */
        boolean known(int i) {
            return i >= voice.length || voice[i] >= 0;
        }

        boolean sung(int i) {
            return i < voice.length && voice[i] > 0;
        }

        boolean bass(int i) {
            return i < bass.length && bass[i];
        }

        boolean full(int i) {
            return i < full.length && full[i];
        }
    }
}
