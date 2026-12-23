package app.tikkamasalla.stremio.creditstext;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * R6 black-background rule ported from text-credits-bench3b/score3b.py.
 * Operates in 320x180 reference space (REF_W/H), identical constants:
 * TOL=19.2, BOT=129.6, row tol 6, cR4 (n>=3, aligned, nrows>=2, !veto,
 * mean<40, std<25), runs gap 24, reach 24, season-median +-20%, anchor |s-(dur-med)|<=15.
 */
public final class R6Rule {
    private R6Rule() {
    }

    public static final double REF_W = 320.0, REF_H = 180.0;
    public static final double TOL = 0.06 * 320.0;
    public static final double BOT = 0.72 * 180.0;

    public static final class F {
        public double t;
        public int n;
        public boolean aligned;
        public int nrows;
        public boolean veto;
        public double mean, std;
    }

    static List<List<double[]>> rowClusters(List<double[]> boxes) {
        List<double[]> s = new ArrayList<>(boxes);
        s.sort((a, b) -> {
            int c = Double.compare((a[1] + a[3]) / 2.0, (b[1] + b[3]) / 2.0);
            return c != 0 ? c : Double.compare(a[0], b[0]);
        });
        List<List<double[]>> rows = new ArrayList<>();
        List<Double> sums = new ArrayList<>();
        for (double[] b : s) {
            double c = (b[1] + b[3]) / 2.0;
            if (!rows.isEmpty() && Math.abs(c - sums.get(sums.size() - 1) / rows.get(rows.size() - 1).size()) <= 6) {
                rows.get(rows.size() - 1).add(b);
                sums.set(sums.size() - 1, sums.get(sums.size() - 1) + c);
            } else {
                List<double[]> r = new ArrayList<>();
                r.add(b);
                rows.add(r);
                sums.add(c);
            }
        }
        return rows;
    }

    static int parts(List<Double> vals, double tol) {
        int n = 0;
        for (int i = 0; i < vals.size(); i++) {
            for (int j = 0; j < vals.size(); j++) {
                if (j != i && Math.abs(vals.get(j) - vals.get(i)) <= tol) {
                    n++;
                    break;
                }
            }
        }
        return n;
    }

    static boolean alignedSpec(List<double[]> boxes) {
        if (boxes.size() < 3) {
            return false;
        }
        List<Double> l = new ArrayList<>(), r = new ArrayList<>(), c = new ArrayList<>();
        for (double[] b : boxes) {
            l.add(b[0]);
            r.add(b[2]);
            c.add((b[0] + b[2]) / 2.0);
        }
        if (parts(l, TOL) >= 3 || parts(r, TOL) >= 3 || parts(c, TOL) >= 3) {
            return rowClusters(boxes).size() >= 2;
        }
        return false;
    }

    static boolean subtitleVeto(List<double[]> boxes) {
        if (boxes.isEmpty()) {
            return false;
        }
        for (double[] b : boxes) {
            if (b[1] < BOT) {
                return false;
            }
        }
        return rowClusters(boxes).size() <= 2;
    }

    static boolean cR4(F f) {
        return f.n >= 3 && f.aligned && f.nrows >= 2 && !f.veto && f.mean < 40 && f.std < 25;
    }

    static List<List<Integer>> runsFor(List<F> feats) {
        List<Integer> idx = new ArrayList<>();
        for (int i = 0; i < feats.size(); i++) {
            if (cR4(feats.get(i))) {
                idx.add(i);
            }
        }
        List<List<Integer>> runs = new ArrayList<>();
        List<Integer> cur = new ArrayList<>();
        for (int i : idx) {
            if (cur.isEmpty()) {
                cur.add(i);
            } else {
                double gap = feats.get(i).t - feats.get(cur.get(cur.size() - 1)).t;
                if (gap <= 24.0 + 1e-6) {
                    cur.add(i);
                } else {
                    runs.add(cur);
                    cur = new ArrayList<>();
                    cur.add(i);
                }
            }
        }
        if (!cur.isEmpty()) {
            runs.add(cur);
        }
        return runs;
    }

    /** R4 longest-reach interval [start, last+2], or null. */
    static double[] longestReach(List<F> feats) {
        if (feats.isEmpty()) {
            return null;
        }
        double tlast = feats.get(feats.size() - 1).t;
        List<List<Integer>> reach = new ArrayList<>();
        for (List<Integer> r : runsFor(feats)) {
            if (tlast - feats.get(r.get(r.size() - 1)).t <= 24.0 + 1e-6) {
                reach.add(r);
            }
        }
        if (reach.isEmpty()) {
            return null;
        }
        List<Integer> best = reach.get(0);
        double bestSpan = -1;
        int bestN = -1;
        for (List<Integer> r : reach) {
            double span = feats.get(r.get(r.size() - 1)).t - feats.get(r.get(0)).t;
            if (span > bestSpan || (span == bestSpan && r.size() > bestN)) {
                bestSpan = span;
                bestN = r.size();
                best = r;
            }
        }
        return new double[] { feats.get(best.get(0)).t,
                feats.get(best.get(best.size() - 1)).t + 2.0 };
    }

    /**
     * Full R6: R4 intervals per episode are supplied (computed from the same frames),
     * plus all-episode R4 map for season medians and durations. Mirrors score3b.py.
     */
    public static Map<String, double[]> r6All(Map<String, double[]> r4,
            Map<String, Double> dur, Map<String, String> showOf) {
        Map<String, List<String>> byShow = new HashMap<>();
        for (String ep : r4.keySet()) {
            byShow.computeIfAbsent(showOf.get(ep), k -> new ArrayList<>()).add(ep);
        }
        // season medians of R4 durations (score3b season_med over by_show incl self-show)
        Map<String, double[]> r5 = new HashMap<>();
        for (Map.Entry<String, double[]> e : r4.entrySet()) {
            String ep = e.getKey();
            List<Double> others = new ArrayList<>();
            for (String o : byShow.get(showOf.get(ep))) {
                if (!o.equals(ep) && r4.containsKey(o)) {
                    others.add(r4.get(o)[1] - r4.get(o)[0]);
                }
            }
            if (others.size() < 2) {
                continue;
            }
            others.sort(Double::compare);
            double med = others.size() % 2 == 1 ? others.get(others.size() / 2)
                    : (others.get(others.size() / 2 - 1) + others.get(others.size() / 2)) / 2.0;
            if (med <= 0) {
                continue;
            }
            double d = e.getValue()[1] - e.getValue()[0];
            if (Math.abs(d - med) / med <= 0.20) {
                r5.put(ep, e.getValue());
            }
        }
        Map<String, double[]> r6 = new HashMap<>();
        for (Map.Entry<String, double[]> e : r5.entrySet()) {
            String ep = e.getKey();
            List<Double> others = new ArrayList<>();
            for (String o : byShow.get(showOf.get(ep))) {
                if (!o.equals(ep) && r4.containsKey(o)) {
                    others.add(r4.get(o)[1] - r4.get(o)[0]);
                }
            }
            if (others.size() < 2) {
                continue;
            }
            others.sort(Double::compare);
            double med = others.size() % 2 == 1 ? others.get(others.size() / 2)
                    : (others.get(others.size() / 2 - 1) + others.get(others.size() / 2)) / 2.0;
            if (med <= 0) {
                continue;
            }
            double s = e.getValue()[0];
            double dd = dur.get(ep);
            if (Math.abs(s - (dd - med)) <= 15.0) {
                r6.put(ep, e.getValue());
            }
        }
        return r6;
    }

    /** Build per-frame R6 feats from Java detection outputs (boxes normalized, gray stats). */
    public static List<F> feats(List<Double> ts, List<List<Box>> boxes, List<double[]> grayStats) {
        List<F> out = new ArrayList<>();
        for (int i = 0; i < ts.size(); i++) {
            List<double[]> bbs = new ArrayList<>();
            for (Box b : boxes.get(i)) {
                double x0 = b.x0 * REF_W, y0 = b.y0 * REF_H, x1 = b.x1 * REF_W, y1 = b.y1 * REF_H;
                if (x1 > x0 && y1 > y0) {
                    bbs.add(new double[] { x0, y0, x1, y1 });
                }
            }
            F f = new F();
            f.t = ts.get(i);
            f.n = bbs.size();
            f.mean = grayStats.get(i)[0];
            f.std = grayStats.get(i)[1];
            f.nrows = bbs.isEmpty() ? 0 : rowClusters(bbs).size();
            f.aligned = bbs.size() >= 3 && alignedSpec(bbs);
            f.veto = bbs.isEmpty() ? false : subtitleVeto(bbs);
            out.add(f);
        }
        return out;
    }
}
