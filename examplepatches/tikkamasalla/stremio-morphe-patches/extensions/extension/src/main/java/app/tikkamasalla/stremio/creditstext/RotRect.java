package app.tikkamasalla.stremio.creditstext;

import java.util.ArrayList;
import java.util.List;

/**
 * Rotated-rectangle DB post-processing helpers, ported from rapidocr_onnxruntime 1.2.3
 * (ch_ppocr_v3_det/utils.py DBPostProcess.get_mini_boxes/unclip + TextDetector
 * order_points_clockwise/filter_tag_det_res):
 * convex hull (monotone chain) + rotating-calipers minimum-area rectangle,
 * CTC-style score via rotated-rect fill, unclip as rect(w+2d,h+2d) with
 * d = area*1.6/perimeter (exact for round joins on a rectangle by symmetry),
 * corner order, clip, pixel size filter. Output stays axis-aligned envelopes
 * (bench3 cache format).
 */
public final class RotRect {
    public final double cx, cy, w, h, ang;

    RotRect(double cx, double cy, double w, double h, double ang) {
        this.cx = cx;
        this.cy = cy;
        this.w = w;
        this.h = h;
        this.ang = ang;
    }

    /** Four corners in order. */
    public double[][] corners() {
        double c = Math.cos(ang), s = Math.sin(ang);
        double hw = w / 2.0, hh = h / 2.0;
        double[] ux = { -hw, hw, hw, -hw };
        double[] uy = { -hh, -hh, hh, hh };
        double[][] p = new double[4][2];
        for (int i = 0; i < 4; i++) {
            p[i][0] = cx + ux[i] * c - uy[i] * s;
            p[i][1] = cy + ux[i] * s + uy[i] * c;
        }
        return p;
    }

    public boolean contains(double x, double y) {
        double c = Math.cos(ang), s = Math.sin(ang);
        double dx = x - cx, dy = y - cy;
        double u = dx * c + dy * s;
        double v = -dx * s + dy * c;
        return Math.abs(u) <= w / 2.0 && Math.abs(v) <= h / 2.0;
    }

    /** Minimum-area enclosing rectangle of integer pixel coords via hull + calipers. */
    public static RotRect minArea(List<int[]> pts) {
        List<double[]> hull = convexHull(pts);
        int n = hull.size();
        if (n < 3) {
            return null;
        }
        double bestA = Double.POSITIVE_INFINITY;
        RotRect best = null;
        for (int i = 0; i < n; i++) {
            double[] p = hull.get(i);
            double[] q = hull.get((i + 1) % n);
            double ang = Math.atan2(q[1] - p[1], q[0] - p[0]);
            double c = Math.cos(ang), s = Math.sin(ang);
            double x0 = 1e100, x1 = -1e100, y0 = 1e100, y1 = -1e100;
            for (double[] r : hull) {
                double u = r[0] * c + r[1] * s;
                double v = -r[0] * s + r[1] * c;
                if (u < x0) x0 = u;
                if (u > x1) x1 = u;
                if (v < y0) y0 = v;
                if (v > y1) y1 = v;
            }
            double area = (x1 - x0) * (y1 - y0);
            if (area < bestA) {
                bestA = area;
                double uc = (x0 + x1) / 2.0, vc = (y0 + y1) / 2.0;
                double ccx = uc * c - vc * s;
                double ccy = uc * s + vc * c;
                best = new RotRect(ccx, ccy, x1 - x0, y1 - y0, ang);
            }
        }
        return best;
    }

    /** Andrew monotone chain; input int [x,y]; output CCW hull as double. */
    static List<double[]> convexHull(List<int[]> pts) {
        List<int[]> s = new ArrayList<>(pts);
        s.sort((a, b) -> a[0] != b[0] ? a[0] - b[0] : a[1] - b[1]);
        List<double[]> lo = new ArrayList<>(), hi = new ArrayList<>();
        for (int[] p : s) {
            double[] d = new double[] { p[0], p[1] };
            while (lo.size() >= 2 && cross(lo.get(lo.size() - 2), lo.get(lo.size() - 1), d) <= 0) {
                lo.remove(lo.size() - 1);
            }
            lo.add(d);
        }
        for (int i = s.size() - 1; i >= 0; i--) {
            double[] d = new double[] { s.get(i)[0], s.get(i)[1] };
            while (hi.size() >= 2 && cross(hi.get(hi.size() - 2), hi.get(hi.size() - 1), d) <= 0) {
                hi.remove(hi.size() - 1);
            }
            hi.add(d);
        }
        lo.remove(lo.size() - 1);
        hi.remove(hi.size() - 1);
        lo.addAll(hi);
        return lo;
    }

    static double cross(double[] o, double[] a, double[] b) {
        return (a[0] - o[0]) * (b[1] - o[1]) - (a[1] - o[1]) * (b[0] - o[0]);
    }
}
