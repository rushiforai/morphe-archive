package app.ayham.extension.music.automix;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What each deck does over a transition: spec/automix/plan.schema.json "curves", a port of the
 * extension's automix.js blendCurves and loopCurves (checked against its golden plans by
 * SpecFixturesTest). The overview draws these without knowing how the mix was planned.
 *
 * <p>Each curve is a list of [t, v] points, t in seconds from the transition's start (0: the
 * mix-out, or the outgoing loop's start; negative: the outgoing speed-up before a blend). A value
 * holds before the first point and after the last, runs linear between points (Hz: geometric),
 * and two points at one t are a step. An absent curve stays neutral.
 */
public final class Curves {
    public double durationSec;
    /**
     * Curve name (gain, lowpassHz, highpassHz, bassDb, midDb, highDb, noise, echoSend, reverbSend,
     * delaySend, rate) → its [t, v] points.
     */
    public final Map<String, double[][]> out = new LinkedHashMap<>(), in = new LinkedHashMap<>();
    /** The echo's and the delay's time in seconds, set at the window's start (editor.md §12), {echoSec, delaySec}; null: no Effects lane. */
    public double[] fxTime;
    /** The Looping lane's length in beats (editor.md §13), 0: none. */
    public int loopBeats;


    /** A blend, filter mix or crossfade plan's curves (automix.js blendCurves). */
    static Curves blend(Planner.Plan m) {
        Curves c = new Curves();
        double D = m.durationSec;
        String style = m.style;
        c.durationSec = D;
        if (!style.equals("crossfade")) {
            // a late entry: A's trim from B's heard gain, as the engine plays it (Mix.planned)
            double late = m.inDelaySec > 0 && m.shape == null ? Math.min(m.inDelaySec, D) : 0;
            float[][] s = late > 0 ? Mix.djShape(m, D, samples(D), late) : Mix.djShape(m, D, samples(D));
            float[][] g = trimmed(m, s[0], s[1]);
            c.out.put("gain", points(g[1], D));
            c.in.put("gain", points(g[0], D));
            c.out.put("lowpassHz", points(s[4], D));
            c.out.put("highpassHz", points(s[3], D));
            c.in.put("highpassHz", points(s[2], D));
        } else {
            float[][] g = fades(m, D);
            c.out.put("gain", points(g[1], D));
            c.in.put("gain", points(g[0], D));
        }
        // tempo: the playing song speeds up beat by beat before the mix-out (blend only)
        if (style.equals("blend") && m.outRate > 1.0001 && m.rampBeats > 0) {
            double R = m.outRate, b = m.beatSec;
            int n = m.rampBeats;
            double t = 0;
            for (int k = 1; k <= n; k++) t -= b / (1 + ((R - 1) * k) / n);
            List<double[]> pts = new ArrayList<>();
            pts.add(new double[]{t, 1});
            for (int k = 1; k <= n; k++) {
                double r = 1 + ((R - 1) * k) / n, prev = pts.get(pts.size() - 1)[1];
                pts.add(new double[]{t, prev});
                pts.add(new double[]{t, r});
                t += b / r;
            }
            pts.add(new double[]{D, R});
            // repeated points dropped (the first step's [t, 1] twice)
            List<double[]> kept = new ArrayList<>();
            for (int i = 0; i < pts.size(); i++) {
                double[] p = pts.get(i);
                if (i == 0 || p[0] != pts.get(i - 1)[0] || p[1] != pts.get(i - 1)[1]) kept.add(p);
            }
            c.out.put("rate", kept.toArray(new double[0][]));
        }
        // each song's playlist speed (spotify-mixes.md rule 10): A at speedOut, B at speedIn, both held
        boolean speeds = !Double.isNaN(m.speedIn);
        if (speeds) {
            if (Math.abs(m.outRate - 1) > 1e-9) c.out.put("rate", new double[][]{{0, m.outRate}, {D, m.outRate}});
            // B: a blend's rate glides back to its own speed after the mix, as the engine plays it
            // (Mix's home), even from x1 (automix.js blendCurves, extension audit 2026-11-27 L2)
            double sIn = m.speedIn, r = m.rate;
            if (style.equals("blend") && Math.abs(r - sIn) > 1e-9) c.in.put("rate", new double[][]{{0, r}, {D, r}, {D + glideSec(r, sIn, m.glideBackPerSec), sIn}});
            else if (Math.abs(r - 1) > 1e-9) c.in.put("rate", new double[][]{{0, r}, {D, r}});
            return c;
        }
        double rate = style.equals("blend") ? m.rate : 1;
        if (style.equals("blend") && m.glide != null) {
            // Automix v2's glide: both songs step once per beat, the next one ends at x1.0
            Planner.GlideSteps G = Planner.glideSteps(m.glide.q, m.glide.beats, m.glide.beatOutSec);
            List<double[]> o = rateSteps(G.outRate, G.at), i = rateSteps(G.inRate, G.at);
            o.add(new double[]{D, G.outRate[G.outRate.length - 1]});
            i.add(new double[]{D, G.inRate[G.inRate.length - 1]});
            i.add(new double[]{D, 1});
            c.out.put("rate", o.toArray(new double[0][]));
            c.in.put("rate", i.toArray(new double[0][]));
        } else if (Math.abs(rate - 1) > 1e-9) {
            c.in.put("rate", new double[][]{{0, rate}, {D, rate}, {D + glideSec(rate, 1, m.glideBackPerSec), 1}});
        }
        return c;
    }

    /**
     * The glide back from [from] to [to] after a blend: 0 (a step) under 0.2%, else [perSec] a second
     * (Sync's), or GLIDE_STEP, every GLIDE_STEP_SEC, as Mix plays it (PC audit 2026-12-16).
     */
    static double glideSec(double from, double to, double perSec) {
        double d = Math.abs(from - to);
        double step = perSec > 0 ? perSec * Mix.GLIDE_STEP_SEC : Mix.GLIDE_STEP;
        return d < 0.002 ? 0 : Math.ceil(d / step) * Mix.GLIDE_STEP_SEC;
    }

    private static List<double[]> rateSteps(double[] rates, double[] at) {
        List<double[]> pts = new ArrayList<>();
        for (int k = 0; k < rates.length; k++) {
            if (k == 0) {
                pts.add(new double[]{0, rates[0]});
            } else {
                pts.add(new double[]{at[k], rates[k - 1]});
                pts.add(new double[]{at[k], rates[k]});
            }
        }
        return pts;
    }

    /** A blend's fader with its loudness trim: the playing song from 1 to its trim, the next from its trim to 1 (automix.js trimmed). */
    static float[][] trimmed(Planner.Plan m, float[] gIn, float[] gOut) {
        Planner.Trim t = m.trim;
        if (t == null || (t.outDb == 0 && t.inDb == 0)) return new float[][]{gIn, gOut};
        double gi = Math.pow(10, t.inDb / 20), go = Math.pow(10, t.outDb / 20);
        float[] in = new float[gIn.length], out = new float[gOut.length];
        for (int i = 0; i < in.length; i++) {
            double x = in.length > 1 ? i / (double) (in.length - 1) : 1, ss = x * x * (3 - 2 * x);
            in[i] = (float) (gIn[i] * (gi + (1 - gi) * ss));
        }
        for (int i = 0; i < out.length; i++) {
            double x = out.length > 1 ? i / (double) (out.length - 1) : 1, ss = x * x * (3 - 2 * x);
            out[i] = (float) (gOut[i] * (1 + (go - 1) * ss));
        }
        return new float[][]{in, out};
    }

    /**
     * The faders of a change without a beat match, {in, out}, planned and played: equal power, or (a change
     * as radio does it) the next song at full level from its start, a sample at least every 12 ms so that
     * rise stays that short; the playing one stays at full level for its lead, if it has one, then fades.
     */
    static float[][] fades(Planner.Plan m, double D) {
        if (!m.segue) return trimmed(m, equalPower(65, true), equalPower(65, false));
        int n = Math.max(256, (int) Math.ceil(D / 0.012));
        double lead = Math.max(0, Math.min(m.leadSec, D - Planner.SEGUE_FADE_MIN_SEC));
        float[] in = new float[n + 1], out = new float[n + 1];
        for (int i = 0; i <= n; i++) {
            double t = i / (double) n * D;
            in[i] = (float) Math.min(1, t / 0.01);
            out[i] = (float) Math.cos(Planner.clamp((t - lead) / (D - lead), 0, 1) * Math.PI / 2);
        }
        return trimmed(m, in, out);
    }

    /** A loop mix's curves, from its schedule (automix.js loopCurves). */
    static Curves loop(Planner.LoopPlan plan) {
        Planner.LoopSchedule x = Planner.loopSchedule(plan, 0);
        double half = x.bar / 2;
        Curves c = new Curves();
        c.durationSec = x.releaseAt;
        c.out.put("gain", new double[][]{{0, 1}, {x.enterEnd, 1}, {x.rampEnd, 0.6}, {x.releaseAt, 0}});
        c.out.put("bassDb", new double[][]{{x.mid - half, 0}, {x.mid + half, Planner.BASS_CUT_DB}});
        c.out.put("highpassHz", new double[][]{{x.rampEnd, 20}, {x.releaseAt, 1500}});
        List<Planner.Change> active = new ArrayList<>();
        for (Planner.Change ch : x.outChanges) if (ch.active) active.add(ch);
        c.out.put("rate", steps(active, x.releaseAt));
        c.in.put("gain", new double[][]{{0, 0}, {x.enterEnd, 0.55}, {x.rampEnd, 1}});
        c.in.put("bassDb", new double[][]{{0, Planner.BASS_CUT_DB}, {x.mid - half, Planner.BASS_CUT_DB}, {x.mid + half, 0}});
        c.in.put("rate", steps(x.inChanges, x.releaseAt));
        return c;
    }

    /** A deck's speed changes as steps, up to [until]. */
    private static double[][] steps(List<Planner.Change> changes, double until) {
        List<double[]> pts = new ArrayList<>();
        for (Planner.Change ch : changes) {
            if (ch.output > until) break;
            if (pts.isEmpty()) {
                pts.add(new double[]{ch.output, ch.rate});
            } else {
                double prev = pts.get(pts.size() - 1)[1];
                if (Math.abs(prev - ch.rate) > 1e-9) {
                    pts.add(new double[]{ch.output, prev});
                    pts.add(new double[]{ch.output, ch.rate});
                }
            }
        }
        return pts.toArray(new double[0][]);
    }

    /** A sampled shape as points over 0..D. */
    private static double[][] points(float[] v, double D) {
        double[][] p = new double[v.length][];
        for (int i = 0; i < v.length; i++) p[i] = new double[]{D * i / (v.length - 1), v[i]};
        return p;
    }

    /** About 8 points a second, at least 65. */
    static int samples(double D) {
        return (int) Math.max(65, Math.ceil(D * 8) + 1);
    }

    private static float[] equalPower(int n, boolean rising) {
        float[] c = new float[n];
        for (int i = 0; i < n; i++) {
            double a = (i / (double) (n - 1)) * Math.PI / 2;
            c[i] = (float) (rising ? Math.sin(a) : Math.cos(a));
        }
        return c;
    }
}
