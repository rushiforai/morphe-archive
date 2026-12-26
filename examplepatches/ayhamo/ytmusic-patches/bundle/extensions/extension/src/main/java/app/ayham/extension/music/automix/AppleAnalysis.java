package app.ayham.extension.music.automix;

import android.util.Log;

import app.ayham.extension.music.addons.TrackMatcher;

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Apple Music's own audio analysis in place of the beat and vocal models (spec/automix/apple-analysis.md,
 * the extension's apple-analysis.js and bg-apple-analysis.js): the song found on Apple, its analysis
 * fetched, its beats checked against our copy's onsets and mapped into our analysis. Times in seconds
 * of the song's YouTube copy unless named otherwise.
 */
public final class AppleAnalysis {
    private static final String TAG = Automix.TAG;

    // rule 3: the onset envelope
    static final double ENV_STEP_SEC = 0.01, ENV_FRAME_SEC = 0.046, ENV_MEAN_SEC = 0.5;
    /** The flux peaks this much before a beat as Apple and Spotify place it (the bench). */
    static final double ENV_LATE_SEC = 0.011;
    /** The beat model's input rate: the envelope is read at it. */
    static final int ENV_RATE = 22050;
    // rule 4: the offset check
    static final double NEAR_SEC = 0.02, SHIFT_RATIO = 1.7, AGREE_SEC = 0.05, EDGE_SEC = 60, MAX_DURATION_GAP_SEC = 2.5;
    static final int MIN_BEATS = 16;
    // rule 5: the mapping
    static final double BEAT_WINDOW_SEC = Analyzer.BEAT_WINDOW_SEC, GRID_TOL_BEATS = 0.1, MAX_CONFIDENCE = 0.95, KEY_CONFIDENCE = 0.8;
    static final int VOCAL_FPS = 10;
    private static final String[] NAMES = {"C", "C#", "D", "Eb", "E", "F", "F#", "G", "Ab", "A", "Bb", "B"};
    private static final Pattern TONIC = Pattern.compile("^([A-Ga-g])([#♯b♭]*)$");
    /**
     * rule 6: an analysis Apple's data made is saved under this version. +apple2 since rule 5.8 (a
     * field Apple doesn't give keeps ours): the +apple1 ones are no longer read, so they are redone.
     * +apple3 since 2026-12-09 (rule 5.1's 0.6 floor: a weak grid is the first 59 s' or none); an
     * +apple2 one is kept when both its grids are 0.6 or more ({@link #keptApple2}).
     */
    public static final String VERSION = Analysis.OLD_VERSION + "+apple3";   // (stays ayham.4: analysis-cases.md "A beat window kept" rule 3)
    static final String APPLE2 = Analysis.OLD_VERSION + "+apple2";
    /** rule 5.1: a grid under this gives way to the first 59 s' grid, else is none. */
    static final double HEAD_GRID_WEAK = 0.6;

    /** rule 6: an +apple2 analysis the 0.6 floor changes nothing in (both grids 0.6 or more) is kept. */
    static boolean keptApple2(Analysis a) {
        return APPLE2.equals(a.analysisVersion) && a.gridConfidence >= HEAD_GRID_WEAK
                && (a.tailGrid == null || a.tailGrid.gridConfidence >= HEAD_GRID_WEAK);
    }

    private AppleAnalysis() {
    }

    /** rule 5.5: Apple's strengths as our vocal mask (sung from 0.25, the planner's VOCAL_SUNG). */
    static double vocalLevel(String strength) {
        if (strength == null) return 0;
        switch (strength) {
            case "very-low": return 0.05;
            case "low": return 0.3;
            case "medium": return 0.4;
            case "high": return 0.7;
            case "very-high": return 0.9;
            default: return 0;
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Apple's attributes, as much of them as is read (rule 2)

    public static final class Span {
        public double startMs, endMs;
        public String strength;
    }

    public static final class Attrs {
        public double[] beatsMs = new double[0], barsMs = new double[0];
        /** key.main; null when Apple gives none. */
        public String tonic, mode;
        public List<Span> vocals;
        /** The whole attributes object (bpm, loudness, energy: Best Mix reads them, best-mix.md). */
        public Map<String, Object> raw;

        @SuppressWarnings("unchecked")
        static Attrs of(Map<String, Object> m) {
            Attrs a = new Attrs();
            a.raw = m;
            if (m.get("beats") instanceof Map) {
                Map<String, Object> b = (Map<String, Object>) m.get("beats");
                double[] beats = Json.nums(b.get("beatsInMilliseconds")), bars = Json.nums(b.get("barsInMilliseconds"));
                if (beats != null) a.beatsMs = beats;
                if (bars != null) a.barsMs = bars;
            }
            if (m.get("key") instanceof Map && ((Map<String, Object>) m.get("key")).get("main") instanceof Map) {
                Map<String, Object> k = (Map<String, Object>) ((Map<String, Object>) m.get("key")).get("main");
                a.tonic = k.get("tonic") instanceof String ? (String) k.get("tonic") : null;
                a.mode = k.get("mode") instanceof String ? (String) k.get("mode") : null;
            }
            if (m.get("vocalActivity") instanceof List) {
                a.vocals = new ArrayList<>();
                for (Object o : (List<Object>) m.get("vocalActivity")) {
                    if (!(o instanceof Map)) continue;
                    Map<String, Object> s = (Map<String, Object>) o;
                    Span sp = new Span();
                    sp.startMs = Json.num(s, "startInMilliseconds");
                    sp.endMs = Json.num(s, "endInMilliseconds");
                    sp.strength = s.get("strength") instanceof String ? (String) s.get("strength") : null;
                    a.vocals.add(sp);
                }
            }
            return a;
        }
    }

    /** The song on Apple: its id, its length and its analysis. */
    public static final class Song {
        public String id;
        public double durationSec = Double.NaN;
        public Attrs attrs;
        /**
         * What the lookup chose from, kept to choose again once our copy's length is known (a song
         * not playing is looked up without one): its video id, Apple's rows, whether they came by
         * ISRC, and what was looked for.
         */
        String videoId;
        List<TrackMatcher.Candidate> rows;
        boolean byIsrc;
        TrackMatcher.Target target;
    }

    // ---------------------------------------------------------------------------------------------
    // rule 3: our copy's onset envelope

    /** Values every [step] seconds; value i stands for start + i * step. */
    static final class Envelope {
        double start, step;
        float[] values;
    }

    /**
     * Spectral flux (the rise of log magnitude, summed over the bins) every 10 ms over Hann frames of
     * the power of two at or over 46 ms, its 0.5 s moving mean taken off, floored at 0, divided by its mean.
     */
    static Envelope onsetEnvelope(float[] mono, int length, int sr) {
        int n = 1;
        while (n < ENV_FRAME_SEC * sr) n <<= 1;
        int hop = (int) Math.round(ENV_STEP_SEC * sr);
        int frames = Math.max(0, (length - n) / hop + 1);
        if (length < n) frames = 0;
        int bins = n / 2 + 1;
        double[] win = new double[n];
        for (int i = 0; i < n; i++) win[i] = 0.5 - 0.5 * Math.cos(2 * Math.PI * i / n);
        Fft fft = new Fft(n);
        double[] re = new double[n], im = new double[n];
        float[] prev = new float[bins], cur = new float[bins], flux = new float[frames];
        for (int f = 0; f < frames; f++) {
            int o = f * hop;
            for (int i = 0; i < n; i++) {
                re[i] = mono[o + i] * win[i];
                im[i] = 0;
            }
            fft.run(re, im);
            double s = 0;
            for (int k = 0; k < bins; k++) {
                cur[k] = (float) Math.log1p(1000 * Math.sqrt(re[k] * re[k] + im[k] * im[k]));
                if (f > 0) {
                    double d = cur[k] - prev[k];
                    if (d > 0) s += d;
                }
            }
            flux[f] = (float) s;
            float[] t = prev;
            prev = cur;
            cur = t;
        }
        int k = (int) Math.round(ENV_MEAN_SEC / ENV_STEP_SEC), half = k >> 1;
        float[] out = new float[frames];
        double acc = 0, sum = 0;
        for (int i = 0; i < Math.min(frames, half); i++) acc += flux[i];
        for (int i = 0; i < frames; i++) {
            if (i + half < frames) acc += flux[i + half];
            if (i - half - 1 >= 0) acc -= flux[i - half - 1];
            float v = (float) Math.max(0, flux[i] - acc / k);
            out[i] = v;
            sum += v;
        }
        double mean = sum / Math.max(1, frames);
        if (!(mean > 0)) mean = 1;
        for (int i = 0; i < frames; i++) out[i] = (float) (out[i] / mean);
        Envelope e = new Envelope();
        e.start = (n / 2.0 - hop / 2.0) / sr + ENV_LATE_SEC;
        e.step = hop / (double) sr;
        e.values = out;
        return e;
    }

    /** In-place radix-2 FFT with its twiddles worked out once. */
    private static final class Fft {
        final int n;
        final double[] cos, sin;

        Fft(int n) {
            this.n = n;
            cos = new double[n / 2];
            sin = new double[n / 2];
            for (int i = 0; i < n / 2; i++) {
                cos[i] = Math.cos(-2 * Math.PI * i / n);
                sin[i] = Math.sin(-2 * Math.PI * i / n);
            }
        }

        void run(double[] re, double[] im) {
            for (int i = 1, j = 0; i < n; i++) {
                int bit = n >> 1;
                for (; (j & bit) != 0; bit >>= 1) j ^= bit;
                j ^= bit;
                if (i < j) {
                    double t = re[i]; re[i] = re[j]; re[j] = t;
                    t = im[i]; im[i] = im[j]; im[j] = t;
                }
            }
            for (int len = 2; len <= n; len <<= 1) {
                int halfLen = len / 2, step = n / len;
                for (int i = 0; i < n; i += len) {
                    for (int q = 0; q < halfLen; q++) {
                        double wr = cos[q * step], wi = sin[q * step];
                        int a = i + q, b = a + halfLen;
                        double tr = re[b] * wr - im[b] * wi, ti = re[b] * wi + im[b] * wr;
                        re[b] = re[a] - tr;
                        im[b] = im[a] - ti;
                        re[a] += tr;
                        im[a] += ti;
                    }
                }
            }
        }
    }

    // ---------------------------------------------------------------------------------------------
    // rule 4: the offset check

    static final class Check {
        boolean ok;
        /** YouTube time = Apple time + offsetSec; NaN when refused. */
        double offsetSec = Double.NaN;
        String why;
        double peakSec = Double.NaN, peakScore = Double.NaN, ownScore = Double.NaN;

        static Check refused(String why) {
            Check c = new Check();
            c.why = why;
            return c;
        }
    }

    /** The mean envelope at the beats moved by lag (the strongest of the three nearest values); NaN under 8 beats. */
    static double comb(Envelope env, double[] beats, double lag) {
        float[] v = env.values;
        double s = 0;
        int c = 0;
        for (double b : beats) {
            long i = Math.round((b + lag - env.start) / env.step);
            if (i < 1 || i >= v.length - 1) continue;
            s += Math.max(v[(int) i - 1], Math.max(v[(int) i], v[(int) i + 1]));
            c++;
        }
        return c >= 8 ? s / c : Double.NaN;
    }

    /** {lag, score}: the best lag from -halfSpan to +halfSpan in 5 ms steps; a flat top's middle. */
    static double[] peak(Envelope env, double[] beats, double halfSpan) {
        int steps = (int) Math.floor(2 * halfSpan / 0.005 + 1e-9);
        double[] lags = new double[steps + 1], scores = new double[steps + 1];
        double best = Double.NEGATIVE_INFINITY, at = 0;
        for (int k = 0; k <= steps; k++) {
            double lag = -halfSpan + k * 0.005, s = comb(env, beats, lag);
            lags[k] = lag;
            scores[k] = s;
            if (s > best) {
                best = s;
                at = lag;
            }
        }
        double sum = 0;
        int n = 0;
        for (int k = 0; k < lags.length; k++)
            if (Math.abs(lags[k] - at) <= 0.015 + 1e-9 && scores[k] >= 0.99 * best) {
                sum += lags[k];
                n++;
            }
        return new double[]{Math.round((n > 0 ? sum / n : at) * 1000) / 1000.0, best};
    }

    /** Apple's times in seconds: finite, not negative, each once, in order. */
    static double[] seconds(double[] ms) {
        TreeSet<Double> s = new TreeSet<>();
        for (double t : ms) if (!Double.isNaN(t) && !Double.isInfinite(t) && t >= 0) s.add(t);
        double[] out = new double[s.size()];
        int i = 0;
        for (double t : s) out[i++] = t / 1000;
        return out;
    }

    static double median(double[] xs, int n) {
        if (n == 0) return Double.NaN;
        double[] s = Arrays.copyOf(xs, n);
        Arrays.sort(s);
        return n % 2 == 1 ? s[(n - 1) / 2] : (s[n / 2 - 1] + s[n / 2]) / 2;
    }

    /** The median beat gap, gaps more than 20% off the rough median left out. */
    static double interval(double[] beats) {
        int g = Math.max(0, beats.length - 1);
        double[] gaps = new double[g];
        for (int i = 1; i < beats.length; i++) gaps[i - 1] = beats[i] - beats[i - 1];
        double rough = median(gaps, g);
        double[] kept = new double[g];
        int n = 0;
        for (double x : gaps) if (Math.abs(x - rough) <= rough * 0.2) kept[n++] = x;
        return n >= 4 ? median(kept, n) : median(gaps, g);
    }

    private static double[] within(double[] xs, double from, double to, boolean open) {
        double[] out = new double[xs.length];
        int n = 0;
        for (double x : xs) if (open ? x > from && x < to : x >= from && x <= to) out[n++] = x;
        return Arrays.copyOf(out, n);
    }

    /** Where Apple's times sit on our copy (rule 4); refused: our models are used instead. */
    static Check checkOffset(Attrs attrs, Envelope env, double durationSec, double appleDurationSec) {
        double[] beats = seconds(attrs.beatsMs);
        if (beats.length < MIN_BEATS) return Check.refused("Apple has no beat grid");
        double ib = interval(beats);
        if (!(ib > 0) || 60 / ib < 40 || 60 / ib > 220) return Check.refused("Apple tempo out of range");
        if (finite(durationSec) && finite(appleDurationSec) && Math.abs(durationSec - appleDurationSec) > MAX_DURATION_GAP_SEC)
            return Check.refused(String.format(Locale.US, "another length (%.1f s, Apple %.1f s)", durationSec, appleDurationSec));
        double half = ib / 2;
        double[] best = peak(env, beats, half);
        double s0 = comb(env, beats, 0);
        Check c = new Check();
        c.peakSec = best[0];
        c.peakScore = best[1];
        c.ownScore = s0;
        if (!finite(best[1])) return found(c, Double.NaN, "our copy is too short");
        // a silent copy scores 0 at every lag: its flat top's middle would pass below as a move of
        // about half a beat, and both edges would "agree" on it
        if (!(best[1] > 0)) return found(c, Double.NaN, "our copy has no onsets");
        if (Math.abs(best[0]) <= NEAR_SEC) return found(c, best[0], "on Apple's times");
        double end = env.values.length * env.step + env.start;
        double[] head = within(beats, Double.NEGATIVE_INFINITY, EDGE_SEC, true), tail = within(beats, end - EDGE_SEC, Double.POSITIVE_INFINITY, true);
        if (best[1] >= SHIFT_RATIO * s0 && head.length >= MIN_BEATS && tail.length >= MIN_BEATS) {
            double h = peak(env, head, half)[0], t = peak(env, tail, half)[0];
            double d = Math.abs(h - t) % ib;
            d = Math.min(d, ib - d);
            if (d <= AGREE_SEC) return found(c, best[0], "moved");
        }
        if (s0 >= comb(env, beats, half)) return found(c, 0, "Apple's own times");
        return found(c, Double.NaN, "Apple's beats are not on our copy");
    }

    private static Check found(Check c, double offsetSec, String why) {
        c.ok = !Double.isNaN(offsetSec);
        c.offsetSec = offsetSec;
        c.why = why;
        return c;
    }

    private static boolean finite(double x) {
        return !Double.isNaN(x) && !Double.isInfinite(x);
    }

    // ---------------------------------------------------------------------------------------------
    // rule 5: into our analysis

    private static double r3(double x) {
        return Math.round(x * 1000) / 1000.0;
    }

    /** rule 5.1: a constant grid through the beats (least squares over their indices), phased by Apple's bars. */
    static Analysis.LocalGrid fitGrid(double[] beats, double[] bars) {
        int n = beats.length;
        if (n < MIN_BEATS) return null;
        double rough = interval(beats);
        long[] idx = new long[n];
        for (int i = 1; i < n; i++) idx[i] = idx[i - 1] + Math.max(1, Math.round((beats[i] - beats[i - 1]) / rough));
        double mx = 0, my = 0;
        for (int i = 0; i < n; i++) {
            mx += idx[i];
            my += beats[i];
        }
        mx /= n;
        my /= n;
        double sxy = 0, sxx = 0;
        for (int i = 0; i < n; i++) {
            sxy += (idx[i] - mx) * (beats[i] - my);
            sxx += (idx[i] - mx) * (idx[i] - mx);
        }
        double ib = sxx > 0 ? sxy / sxx : rough, a = my - ib * mx;
        int fits = 0;
        for (int i = 0; i < n; i++) if (Math.abs(beats[i] - (a + ib * idx[i])) <= GRID_TOL_BEATS * ib) fits++;
        // the bar phase: the beat index (mod 4) most of Apple's bars fall on
        int[] votes = new int[4];
        for (double bar : bars) {
            if (bar < beats[0] - ib / 2 || bar > beats[n - 1] + ib / 2) continue;
            long k = Math.round((bar - a) / ib);
            votes[(int) (((k % 4) + 4) % 4)]++;
        }
        int phase = 0;
        for (int p = 1; p < 4; p++) if (votes[p] > votes[phase]) phase = p;
        long k0 = (long) Math.ceil((beats[0] - a) / ib - 0.5);
        while (((k0 % 4) + 4) % 4 != phase) k0++;
        Analysis.LocalGrid g = new Analysis.LocalGrid();
        g.bpm = 60 / ib;
        g.beatIntervalSec = ib;
        g.firstDownbeatSec = a + ib * k0;
        g.gridConfidence = Math.min(1, fits / (double) n);
        return g;
    }

    /** rule 5.2: Apple's beats and bars over a window as a beat track (each bar on its nearest beat, within half a beat). */
    static Analysis.BeatSide track(double[] beats, double[] bars, double from, double to) {
        double[] b = within(beats, from, to, false);
        if (b.length < 8) return null;
        double ib = interval(b);
        Set<Double> downs = new LinkedHashSet<>();
        for (double bar : bars) {
            double best = b[0];
            for (double t : b) if (Math.abs(t - bar) < Math.abs(best - bar)) best = t;
            // a bar counts only when a beat of the window is within half a beat of it: one just
            // outside the window would otherwise land on the edge beat as a false downbeat
            if (Math.abs(best - bar) <= ib / 2) downs.add(best);
        }
        int regular = 0;
        for (int i = 1; i < b.length; i++) if (Math.abs(b[i] - b[i - 1] - ib) <= ib * 0.1) regular++;
        Analysis.BeatSide s = new Analysis.BeatSide();
        s.beats = new double[b.length];
        for (int i = 0; i < b.length; i++) s.beats[i] = r3(b[i]);
        s.downbeats = new double[downs.size()];
        int i = 0;
        for (double d : downs) s.downbeats[i++] = r3(d);
        s.bpm = 60 / ib;
        s.confidence = Math.min(MAX_CONFIDENCE, 0.35 + 0.6 * regular / (double) (b.length - 1));
        return s;
    }

    /** rule 5.4: Apple's main key ({tonic "F#", mode "major"}) as our key fields; none: no key. */
    static void key(Attrs attrs, Analysis a) {
        a.keyName = null;
        a.keyConfidence = 0;
        a.camelotNum = 0;
        a.camelotLetter = 0;
        if (attrs.tonic == null || !("major".equals(attrs.mode) || "minor".equals(attrs.mode))) return;
        Matcher m = TONIC.matcher(attrs.tonic.trim());
        if (!m.matches()) return;
        int base = "C D EF G A B".indexOf(Character.toUpperCase(m.group(1).charAt(0)));
        int shift = 0;
        for (char c : m.group(2).toCharArray()) shift += c == '#' || c == '♯' ? 1 : -1;
        int pc = ((base + shift) % 12 + 12) % 12;
        String name = NAMES[pc] + " " + attrs.mode;
        if (!BeatGrid.camelot(name, a)) return;
        a.keyName = name;
        a.keyConfidence = KEY_CONFIDENCE;
    }

    /** rule 5.5: Apple's vocal activity as our vocal mask over the windows given ({startSec, lengthSec}). */
    static List<Analysis.VocalWindow> vocals(Attrs attrs, double offsetSec, List<double[]> windows) {
        List<Analysis.VocalWindow> out = new ArrayList<>();
        if (attrs.vocals == null) return out;
        List<double[]> spans = new ArrayList<>();
        for (Span s : attrs.vocals) {
            double a = s.startMs / 1000 + offsetSec, b = s.endMs / 1000 + offsetSec;
            if (b > a) spans.add(new double[]{a, b, vocalLevel(s.strength)});
        }
        for (double[] w : windows) {
            int n = (int) Math.floor(w[1] * VOCAL_FPS) + 1;
            float[] curve = new float[n];
            for (int i = 0; i < n; i++) {
                double t = w[0] + i / (double) VOCAL_FPS, v = 0;
                for (double[] s : spans) if (t >= s[0] && t < s[1] && s[2] > v) v = s[2];
                curve[i] = (float) v;
            }
            Analysis.VocalWindow vw = new Analysis.VocalWindow();
            vw.startSec = w[0];
            vw.fps = VOCAL_FPS;
            vw.curve = curve;
            out.add(vw);
        }
        return out;
    }

    /**
     * rule 5: Apple's analysis, moved by offsetSec, into [a]: the grids, the beat tracks, the key, the
     * vocal mask. False (and [a] untouched): no beat grid on our copy's span.
     */
    static boolean into(Analysis a, Attrs attrs, double offsetSec, double durationSec, List<double[]> vocalWindows) {
        double[] apple = seconds(attrs.beatsMs), beats = new double[apple.length];
        int n = 0;
        for (double t : apple) {
            double y = t + offsetSec;
            if (y >= 0 && y <= durationSec) beats[n++] = y;
        }
        beats = Arrays.copyOf(beats, n);
        double[] bars = seconds(attrs.barsMs);
        for (int i = 0; i < bars.length; i++) bars[i] += offsetSec;
        Analysis.LocalGrid whole = fitGrid(beats, bars);
        if (whole == null) return false;
        // rule 5.1: a song whose tempo moves (I Like To Move It: 127.4 BPM at the start, 130 at the end)
        // fits no one grid; the grid the next song comes in on is then the first 59 s' (the beat model's
        // head window). A grid still under HEAD_GRID_WEAK is none: its fields and beat track stay none,
        // so the beat model gives them (rule 5.8); the same for the end
        double headTo = Math.min(durationSec, BEAT_WINDOW_SEC);
        Analysis.LocalGrid head = whole.gridConfidence < HEAD_GRID_WEAK
                ? fitGrid(within(beats, Double.NEGATIVE_INFINITY, headTo, false), within(bars, Double.NEGATIVE_INFINITY, headTo, false)) : null;
        Analysis.LocalGrid grid = head != null && head.gridConfidence >= HEAD_GRID_WEAK ? head : whole;
        boolean weak = grid.gridConfidence < HEAD_GRID_WEAK;
        if (weak) {
            a.bpm = a.beatIntervalSec = a.firstDownbeatSec = Double.NaN;
            a.gridConfidence = 0;
        } else {
            a.bpm = grid.bpm;
            a.beatIntervalSec = grid.beatIntervalSec;
            a.firstDownbeatSec = grid.firstDownbeatSec;
            a.gridConfidence = grid.gridConfidence;
        }
        double tailFrom = Math.max(0, durationSec - BEAT_WINDOW_SEC);
        Analysis.LocalGrid tail = fitGrid(within(beats, tailFrom, Double.POSITIVE_INFINITY, false), within(bars, tailFrom, Double.POSITIVE_INFINITY, false));
        a.tailGrid = tail != null && tail.gridConfidence >= HEAD_GRID_WEAK ? tail : null;
        a.tailGridKnown = true;
        a.headBeats = weak ? null : track(beats, bars, 0, headTo);
        a.tailBeats = durationSec > BEAT_WINDOW_SEC && a.tailGrid != null ? track(beats, bars, tailFrom, durationSec) : null;
        key(attrs, a);
        a.vocals = vocals(attrs, offsetSec, vocalWindows);
        return true;
    }

    /**
     * rule 5.8: which of our models still run on an analysis Apple's data made: {beats, vocals}. The
     * beat model when there is no head beat track, or (a song over 59 s) no end grid or end beat
     * track; the vocal model when Apple gave no vocal activity (no vocal windows from it).
     */
    static boolean[] missing(Analysis fromApple, double durationSec) {
        boolean longSong = durationSec > BEAT_WINDOW_SEC;
        return new boolean[]{
                fromApple.headBeats == null || (longSong && (fromApple.tailGrid == null || fromApple.tailBeats == null)),
                fromApple.vocals == null || fromApple.vocals.isEmpty()};
    }

    /**
     * rule 5.8: our model's fields into [fromApple] where Apple gives none, Apple's kept everywhere
     * else. The key's three fields go together, so Apple's name is never paired with our Camelot.
     * A field neither gives stays none. appleAnalysis stays: the grid is Apple's. A song of
     * [durationSec] 59 s or less gets no end beat track from ours (that is its opening's; Apple gives none).
     */
    static void merge(Analysis ours, Analysis fromApple, double durationSec) {
        if (Double.isNaN(fromApple.bpm) && !Double.isNaN(ours.bpm)) {
            // rule 5.1: Apple's grid was under 0.6 everywhere, so the whole-song grid is ours
            fromApple.bpm = ours.bpm;
            fromApple.beatIntervalSec = ours.beatIntervalSec;
            fromApple.firstDownbeatSec = ours.firstDownbeatSec;
            fromApple.gridConfidence = ours.gridConfidence;
        }
        if (fromApple.headBeats == null) fromApple.headBeats = ours.headBeats;
        if (fromApple.tailBeats == null && durationSec > BEAT_WINDOW_SEC) fromApple.tailBeats = ours.tailBeats;
        if (fromApple.tailGrid == null && ours.tailGrid != null) {
            fromApple.tailGrid = ours.tailGrid;
            fromApple.tailGridKnown = true;
        }
        if (fromApple.keyName == null && ours.keyName != null) {
            fromApple.keyName = ours.keyName;
            fromApple.keyConfidence = ours.keyConfidence;
            fromApple.camelotNum = ours.camelotNum;
            fromApple.camelotLetter = ours.camelotLetter;
        }
        if ((fromApple.vocals == null || fromApple.vocals.isEmpty()) && ours.vocals != null && !ours.vocals.isEmpty()) {
            fromApple.vocals = new ArrayList<>(ours.vocals);
            fromApple.vocalModel = ours.vocalModel;
        }
    }

    // ---------------------------------------------------------------------------------------------
    // rule 2: finding the song on Apple

    private static final String STOREFRONT = "us";
    private static final int KEEP = 200;
    /** Answers by video id (a Song, or the why of a definite miss); a network failure is not kept. */
    private static final Map<String, Object> answers = new LinkedHashMap<String, Object>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Object> e) {
            return size() > KEEP;
        }
    };

    /** A lookup's answer: the song, or why there is none. */
    public static final class Answer {
        public Song song;
        public String why;
    }

    /** Apple's rows a lookup found, and the one it picked. */
    private static final class Found {
        List<TrackMatcher.Candidate> rows;
        boolean byIsrc;
        TrackMatcher.Candidate pick;
    }

    /**
     * Off the main thread. The song on Apple and its analysis (rule 2), or why not. [durationSec] and
     * [isrc] may be null. Never throws; never logs a link or the token.
     */
    public static Answer lookup(String videoId, String title, String artist, Double durationSec, String isrc) {
        Answer ans = new Answer();
        if (videoId == null || videoId.isEmpty()) {
            ans.why = "no video id";
            return ans;
        }
        synchronized (answers) {
            Object kept = answers.get(videoId);
            if (kept instanceof Song) {
                ans.song = (Song) kept;
                return ans;
            }
            if (kept instanceof String) {
                ans.why = (String) kept;
                return ans;
            }
        }
        // not kept: the queue may not have given the song's title yet (the extension's appleAnalysisOf)
        if (blank(title) && blank(isrc)) {
            ans.why = "no title to look for";
            return ans;
        }
        TrackMatcher.Target target = target(title, artist, durationSec);
        Found found;
        try {
            found = findSong(target, isrc);
        } catch (Throwable t) {
            ans.why = "Apple lookup failed: " + reason(t);
            return ans;
        }
        if (found == null) return keep(videoId, ans, "not on Apple Music");
        Map<String, Object> attrs;
        try {
            attrs = analysisOf(found.pick.id);
        } catch (Throwable t) {
            ans.why = "Apple analysis request failed: " + reason(t);
            return ans;
        }
        if (attrs == null) return keep(videoId, ans, "Apple has no analysis for " + found.pick.id);
        Song s = song(videoId, found.pick, attrs, found, target);
        synchronized (answers) {
            answers.put(videoId, s);
        }
        ans.song = s;
        return ans;
    }

    private static Song song(String videoId, TrackMatcher.Candidate row, Map<String, Object> attrs, Found found, TrackMatcher.Target target) {
        Song s = new Song();
        s.id = row.id;
        s.durationSec = row.durationSec == null ? Double.NaN : row.durationSec;
        s.attrs = Attrs.of(attrs);
        s.videoId = videoId;
        s.rows = found.rows;
        s.byIsrc = found.byIsrc;
        s.target = target;
        return s;
    }

    /** Apple's analysis attributes of song [id], or null when Apple has none; throws on a network failure. */
    private static Map<String, Object> analysisOf(String id) throws Exception {
        Map<String, Object> r = catalog(STOREFRONT + "/audio-analysis?ids=" + enc(id));
        Map<String, Object> attrs = null;
        for (Map<String, Object> d : list(r.get("data")))
            if (id.equals(String.valueOf(d.get("id"))) && d.get("attributes") instanceof Map) attrs = map(d.get("attributes"));
        return attrs;
    }

    /**
     * Rule 2 again with our copy's real length, once its check refused "another length": a song not
     * playing is looked up with no length, and the matcher may have picked another cut (a radio edit,
     * a video). Another of the rows the lookup found, within the length rule, with its analysis; null:
     * none (then the refusal stands). Kept for the video id in its place. Never throws.
     */
    static Song otherLength(Song song, double durationSec) {
        if (song == null || song.rows == null || song.rows.size() < 2 || song.target == null || !finite(durationSec)) return null;
        TrackMatcher.Target t = song.target.copy();
        t.durationSec = durationSec;
        TrackMatcher.Candidate row = pick(song.rows, song.byIsrc, t);
        if (row == null || row.id.equals(song.id) || !(Math.abs(length(row) - durationSec) <= MAX_DURATION_GAP_SEC)) return null;
        Map<String, Object> attrs;
        try {
            attrs = analysisOf(row.id);
        } catch (Throwable e) {
            return null;
        }
        if (attrs == null) return null;
        Found f = new Found();
        f.rows = song.rows;
        f.byIsrc = song.byIsrc;
        Song s = song(song.videoId, row, attrs, f, song.target);
        if (song.videoId != null)
            synchronized (answers) {
                answers.put(song.videoId, s);
            }
        return s;
    }

    private static boolean blank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static TrackMatcher.Target target(String title, String artist, Double durationSec) {
        TrackMatcher.Target t = new TrackMatcher.Target();
        t.title = title == null ? "" : title;
        t.artist = artist == null ? "" : artist;
        t.album = "";
        t.durationSec = durationSec;
        return t;
    }

    /** A row's length, or NaN when Apple gives none. */
    private static double length(TrackMatcher.Candidate row) {
        return row.durationSec == null ? Double.NaN : row.durationSec;
    }

    /** ISRC rows: the closest in length (a row with no length last), else the first; search rows: the track matcher's pick. */
    private static TrackMatcher.Candidate pick(List<TrackMatcher.Candidate> rows, boolean byIsrc, TrackMatcher.Target target) {
        if (rows.isEmpty()) return null;
        if (!byIsrc) return TrackMatcher.best(rows, target);
        TrackMatcher.Candidate best = rows.get(0);
        if (target.durationSec != null) {
            double want = target.durationSec;
            for (TrackMatcher.Candidate x : rows) if (gap(x, want) < gap(best, want)) best = x;
        }
        return best;
    }

    private static double gap(TrackMatcher.Candidate row, double want) {
        double d = Math.abs(length(row) - want);
        return Double.isNaN(d) ? Double.POSITIVE_INFINITY : d;
    }

    /** Forgets every answer (tests). */
    static void forget() {
        synchronized (answers) {
            answers.clear();
        }
    }

    /**
     * Best Mix's Apple source (best-mix.md rule 3), with the setting on: the song looked up on Apple
     * by its queue title and artist (an answer from earlier comes from memory). Its misses are logged
     * as Best Mix's, like the extension's appleAnalysisOf(id, true).
     */
    static final BestMix.AppleSource BEST_MIX = (videoId, title, artist) -> {
        if (!Automix.appleAnalysis()) return null;
        Answer ans = lookup(videoId, title, artist, null, null);
        Song s = ans.song;
        if (s == null || s.attrs == null || s.attrs.raw == null || !(s.durationSec > 0)) {
            Log.i(TAG, "Best Mix: no Apple Music analysis for " + videoId + " (" + (s == null ? ans.why : "Apple gives no length") + ")");
            return null;
        }
        return new BestMix.Apple(s.attrs.raw, s.durationSec);
    };

    private static Answer keep(String videoId, Answer ans, String why) {
        ans.why = why;
        synchronized (answers) {
            answers.put(videoId, why);
        }
        return ans;
    }

    /** ISRC first (of several, the closest in length), else a search the track matcher picks from. */
    private static Found findSong(TrackMatcher.Target target, String isrc) throws Exception {
        if (!blank(isrc)) {
            Map<String, Object> r = catalog(STOREFRONT + "/songs?filter%5Bisrc%5D=" + enc(isrc.trim().toUpperCase(Locale.ROOT)));
            Found f = found(rows(list(r.get("data"))), true, target);
            if (f != null) return f;
        }
        if (blank(target.title)) return null;
        String term = (target.title + " " + target.artist).trim();
        Map<String, Object> r = catalog(STOREFRONT + "/search?term=" + enc(term) + "&types=songs&limit=10");
        Map<String, Object> results = map(r.get("results")), songs = results == null ? null : map(results.get("songs"));
        return found(rows(songs == null ? new ArrayList<>() : list(songs.get("data"))), false, target);
    }

    private static Found found(List<TrackMatcher.Candidate> rows, boolean byIsrc, TrackMatcher.Target target) {
        TrackMatcher.Candidate pick = pick(rows, byIsrc, target);
        if (pick == null) return null;
        Found f = new Found();
        f.rows = rows;
        f.byIsrc = byIsrc;
        f.pick = pick;
        return f;
    }

    private static List<TrackMatcher.Candidate> rows(List<Map<String, Object>> data) {
        List<TrackMatcher.Candidate> out = new ArrayList<>();
        for (Map<String, Object> d : data) {
            Map<String, Object> a = map(d.get("attributes"));
            if (a == null || d.get("id") == null) continue;
            TrackMatcher.Candidate r = new TrackMatcher.Candidate();
            r.id = String.valueOf(d.get("id"));
            r.title = str(a.get("name"));
            r.artist = str(a.get("artistName"));
            r.album = str(a.get("albumName"));
            // no length: unknown (NaN), so the length rule (rule 4) is left out rather than failed
            double ms = Json.num(a, "durationInMillis");
            r.durationSec = ms > 0 ? ms / 1000 : Double.NaN;
            r.explicit = "explicit".equals(a.get("contentRating"));
            out.add(r);
        }
        return out;
    }

    private static String str(Object o) {
        return o instanceof String ? (String) o : "";
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> map(Object o) {
        return o instanceof Map ? (Map<String, Object>) o : null;
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> list(Object o) {
        List<Map<String, Object>> out = new ArrayList<>();
        if (o instanceof List) for (Object x : (List<Object>) o) if (x instanceof Map) out.add((Map<String, Object>) x);
        return out;
    }

    private static String enc(String s) throws Exception {
        return URLEncoder.encode(s, "UTF-8");
    }

    /**
     * Apple's catalog at [path] with the web player's token: the animated covers' lookup
     * (AppleCanvas.catalog, its token scrape, backup copy and 401 refresh).
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Object> catalog(String path) throws Exception {
        Object parsed = Json.parse(String.valueOf(catalogSource.text(path)));
        if (!(parsed instanceof Map)) throw new IllegalStateException("not an object");
        return (Map<String, Object>) parsed;
    }

    /** Apple's catalog answer at a path, as text (the tests answer in Apple's place). */
    interface Catalog {
        String text(String path) throws Exception;
    }

    static volatile Catalog catalogSource = path -> app.ayham.extension.music.features.AppleCanvas.catalogText(path);

    private static final Pattern STATUS =Pattern.compile("^http (\\d{3})\\b");

    /** A failure's reason for the log: never a link (the catalog's errors name the address). */
    static String reason(Throwable t) {
        String msg = t.getMessage();
        if (msg == null || msg.isEmpty()) return t.getClass().getSimpleName();
        Matcher m = STATUS.matcher(msg);
        if (m.find()) return "status " + m.group(1);
        String low = msg.toLowerCase(Locale.ROOT);
        if (low.contains("http") || msg.contains("://") || low.contains("bearer")) return t.getClass().getSimpleName();
        return msg;
    }

    // ---------------------------------------------------------------------------------------------
    // The analysis path (the extension's host.js analyzeSong)

    /**
     * Rules 3-5 on a decoded song: true when Apple's analysis is now in [a] (its appleAnalysis set),
     * false when refused (the models run). [why] gets the log's reason either way, and (why[1], when
     * the check got that far) its peak and scores.
     */
    static boolean apply(Analysis a, Song song, float[] mono22, int length, double durationSec, List<double[]> vocalWindows, String[] why) {
        Envelope env = onsetEnvelope(mono22, length, ENV_RATE);
        Check check = checkOffset(song.attrs, env, durationSec, song.durationSec);
        if (!check.ok && check.why != null && check.why.startsWith("another length")) {
            // looked up with no length (not the playing song): another cut Apple has may be ours
            Song other = otherLength(song, durationSec);
            if (other != null) {
                song = other;
                check = checkOffset(song.attrs, env, durationSec, song.durationSec);
            }
        }
        why[0] = check.why;
        if (why.length > 1 && !Double.isNaN(check.peakSec))
            why[1] = String.format(Locale.US, "peak %.3f s, score %.3f, own %.3f", check.peakSec, check.peakScore, check.ownScore);
        if (!check.ok) return false;
        if (!into(a, song.attrs, check.offsetSec, durationSec, vocalWindows)) {
            why[0] = "Apple has no beat grid";
            return false;
        }
        Analysis.AppleRef ref = new Analysis.AppleRef();
        ref.id = song.id;
        ref.offsetSec = check.offsetSec;
        ref.why = check.why;
        a.appleAnalysis = ref;
        a.analysisVersion = VERSION;
        return true;
    }
}
