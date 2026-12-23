package app.ayham.extension.music.automix;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Edits of a build-up (editor.md §7 "The build-up", versions.md "Auto's tools" rule 10; automix.js
 * isRoll, rollEdit; automix-overview.js autoLanes, thin): its first edit keeps it whole, the roll moves
 * with the playing song, and another length or an Auto window gives the pair back to Auto.
 */
public final class RollEdit {
    /** At most this many points a line (half of the 128 a line takes: room to add). */
    private static final int MAX_POINTS = 64;

    private RollEdit() {
    }

    /** The roll among A's cue jumps: one spot of the song again and again, each loop half the one before. */
    public static boolean isRoll(double[][] cues) {
        if (cues == null || cues.length < 2) return false;
        for (int i = 0; i < cues.length; i++) {
            double[] q = cues[i];
            if (q.length < 3 || !(q[2] > 0) || Math.abs(q[1] - cues[0][1]) >= 0.005) return false;
            if (i > 0 && Math.abs(q[2] * 2 - cues[i - 1][2]) >= 0.005) return false;
        }
        return true;
    }

    /**
     * Whether a saved roll still plays as saved on the plan [p] (automix.js rollFits): from its own mix-out, as a
     * plain blend, its last repeats ending with the window (each stretch is as long as the rest after it).
     */
    static boolean fits(MixOverride o, Planner.Plan p) {
        if (p.fallback || p.handoff || p.bridge || p.shape != null || p.glide != null
                || !("blend".equals(p.style) || "crossfade".equals(p.style))) return false;
        if (o.out != null && !Double.isNaN(o.out.sec) && Math.abs(p.mixOutTrackTime - o.out.sec) > 0.05) return false;
        double[][] c = o.cuesOut;
        int n = c.length;
        return Math.abs(c[n - 1][0] + (c[n - 1][0] - c[n - 2][0]) - p.durationSec) < 0.1;
    }

    /** Whether an edit of [o] is the first one of Auto's own build-up: seed() before it. */
    public static boolean fresh(MixOverride o, Planner.Plan m) {
        return m != null && m.tools != null && m.tools.build && isRoll(m.cuesOut) && m.curves != null
                && (o == null || o.preset == null && o.cuesOut == null);
    }

    /**
     * Auto's build-up as a pick: its lanes as drawings, its window ([out], [in]: where the plan has them),
     * its length and its roll. Null when its curves can't be read back.
     */
    public static MixOverride seed(MixOverride o, Planner.Plan m, double D, double beatSec, String unit,
                                   MixOverride.Position out, MixOverride.Position in) {
        MixOverride c = o != null ? o.copy() : new MixOverride();
        MixOverride.Drawing[] drawn = new MixOverride.Drawing[MixOverride.LANE_COUNT];
        for (int k = 0; k < MixOverride.LANE_COUNT; k++) {
            Object d = lane(k, m, D, beatSec, unit);
            if (d instanceof MixOverride.Drawing) drawn[k] = (MixOverride.Drawing) d;
            else if (k == 0) return null;
        }
        c.family = null;
        c.retiredPreset = null;
        c.preset = "custom";
        c.drawn = drawn;
        for (int k = 0; k < MixOverride.LANE_COUNT; k++) c.setLane(k, drawn[k] != null ? MixOverride.DRAW : "none");
        c.setLane(MixOverride.LOOPING, "none");
        if (c.bars == 0) c.bars = m.bars;
        if (c.out == null) c.out = out;
        if (c.in == null) c.in = in;
        c.cuesOut = new double[m.cuesOut.length][];
        for (int i = 0; i < c.cuesOut.length; i++) c.cuesOut[i] = m.cuesOut[i].clone();
        return c;
    }

    /** A's window moved by [by] seconds of the song: the roll goes with it. */
    public static void move(MixOverride o, double by) {
        if (!isRoll(o.cuesOut) || Math.abs(by) <= 1e-6) return;
        double[][] c = new double[o.cuesOut.length][];
        for (int i = 0; i < c.length; i++) {
            c[i] = o.cuesOut[i].clone();
            c[i][1] = Math.round(Math.max(0, c[i][1] + by) * 1e3) / 1e3;
        }
        o.cuesOut = c;
    }

    /** A preset picked, not Custom: the roll goes; Auto ([auto]) places its window itself again too. */
    public static void presetPicked(MixOverride o, boolean auto) {
        if (!isRoll(o.cuesOut)) return;
        o.cuesOut = o.cuesIn = null;
        if (auto) o.out = o.in = null;
    }

    /** Another length or beat match, or the window set back to Auto: Auto builds it again (its window is where B drops). */
    public static void toAuto(MixOverride o) {
        if (!isRoll(o.cuesOut)) return;
        o.cuesOut = o.cuesIn = null;
        o.out = o.in = null;
        o.preset = null;
        for (int k = 0; k <= MixOverride.LOOPING; k++) o.setLane(k, null);
        o.drawn = new MixOverride.Drawing[MixOverride.LANE_COUNT];
    }

    /** One lane of the plan's curves as a drawing ("none": the plan has none of its curves). */
    private static Object lane(int k, Planner.Plan m, double D, double beatSec, String unit) {
        Map<String, Object> d = new LinkedHashMap<>();
        d.put("unit", unit);
        for (int side = 0; side < 2; side++) {
            Map<String, double[][]> from = side == 0 ? m.curves.out : m.curves.in;
            Map<String, Object> deck = new LinkedHashMap<>();
            Object volume = null;
            for (int j = 0; j < MixOverride.DRAW_KEYS[k].length; j++) {
                String key = MixOverride.DRAW_KEYS[k][j];
                double[][] c = from.get(key);
                if (c == null) continue;
                List<double[]> pts = new ArrayList<>();
                for (double[] q : c) {
                    // (the curves' times are rounded to 0.1 ms: the last point can lie that far past the end)
                    if (q[0] < -1e-3 || q[0] > D + 1e-3) continue;
                    double v = key.endsWith("Hz") ? Math.round(q[1]) : r3(key.equals("gain") ? Math.min(1, q[1]) : q[1]);
                    pts.add(new double[]{r3(MixOverride.drawX(Math.max(0, Math.min(D, q[0])), unit, beatSec, m.glide)), v});
                }
                if (pts.isEmpty()) continue;
                List<Object> json = new ArrayList<>();
                for (double[] q : thin(pts, key)) json.add(java.util.Arrays.asList((Object) q[0], q[1]));
                if (k == 0) volume = json;
                else deck.put(MixOverride.DRAW_NAMES[k][j], json);
            }
            d.put(side == 0 ? "out" : "in", k == 0 ? volume : deck);
        }
        double[] fx = m.curves.fxTime;
        if (k == MixOverride.FX && fx != null) {
            // (the times as the plan has them, in A's beats: 1, ¾ or ½)
            double beat = m.beatSec > 0 ? m.beatSec : beatSec;
            if (fx[0] > 0) d.put("echoBeats", near(fx[0] / beat, 1, 0.75, 0.5));
            if (fx[1] > 0) d.put("delayBeats", near(fx[1] / beat, 0.75, 0.5));
        }
        return MixOverride.normalizeDrawing(MixOverride.LANES[k], d);
    }

    private static double near(double b, double... options) {
        double best = options[0];
        for (double o : options) if (Math.abs(o - b) < Math.abs(best - b)) best = o;
        return best;
    }

    private static double r3(double v) {
        return Math.round(v * 1e3) / 1e3;
    }

    /** A line's points, as few as draw it within half a percent of its lane's height; a step is kept whole. */
    static List<double[]> thin(List<double[]> pts, String key) {
        return thin(pts, key, 0.005);
    }

    /** ... within [from] of its height. */
    static List<double[]> thin(List<double[]> pts, String key, double from) {
        int n = pts.size();
        if (n <= 2) return pts;
        double x0 = pts.get(0)[0], span = Math.max(1e-6, pts.get(n - 1)[0] - x0);
        double[] X = new double[n], y = new double[n];
        for (int i = 0; i < n; i++) {
            X[i] = (pts.get(i)[0] - x0) / span;
            y[i] = DrawEdit.norm(key, pts.get(i)[1]);
        }
        for (double tol = from; ; tol *= 1.5) {
            boolean[] keep = new boolean[n];
            keep[0] = keep[n - 1] = true;
            java.util.ArrayDeque<int[]> stack = new java.util.ArrayDeque<>();
            stack.push(new int[]{0, n - 1});
            while (!stack.isEmpty()) {
                int[] s = stack.pop();
                int a = s[0], b = s[1], best = -1;
                double bd = tol;
                for (int i = a + 1; i < b; i++) {
                    double f = X[b] - X[a] > 1e-9 ? (X[i] - X[a]) / (X[b] - X[a]) : 0;
                    double dist = X[i] == X[i - 1] || X[i] == X[i + 1] ? Double.POSITIVE_INFINITY : Math.abs(y[i] - (y[a] + (y[b] - y[a]) * f));
                    if (dist > bd) {
                        bd = dist;
                        best = i;
                    }
                }
                if (best > 0) {
                    keep[best] = true;
                    stack.push(new int[]{a, best});
                    stack.push(new int[]{best, b});
                }
            }
            List<double[]> out = new ArrayList<>();
            for (int i = 0; i < n; i++) if (keep[i]) out.add(pts.get(i));
            if (out.size() <= MAX_POINTS || tol > 1) return out;
        }
    }
}
