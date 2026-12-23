package app.tikkamasalla.stremio.creditstext;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/**
 * DB-head post-processing ported from rapidocr_onnxruntime 1.2.3
 * (ch_ppocr_v3_det/utils.py DBPostProcess + TextDetector.filter_tag_det_res),
 * with the bench3 operating point: thresh 0.3, box_thresh 0.5, max 1000 candidates,
 * unclip_ratio 1.6, dilation on, score_mode fast.
 *
 * <p>Approximation (measured in parity (a)): axis-aligned boxes throughout instead of
 * rotated min-area rects + pyclipper unclip. Connected components use 8-connectivity;
 * dilation uses a 2x2 all-ones kernel expanding down-right by one pixel; unclip expands
 * the AABB by d = area*1.6/perimeter on every side.
 */
public final class DbPost {
    public static final float THRESH = 0.3f;
    public static final float BOX_THRESH = 0.5f;
    public static final int MAX_CANDIDATES = 1000;
    public static final float UNCLIP_RATIO = 1.6f;

    private DbPost() {
    }

    /** Probability map (H x W row-major) -> boxes in normalized 0..1 coords of dest W/H. */
    public static List<Box> decode(float[] prob, int pw, int ph, int destW, int destH) {
        boolean[] mask = dilate2x2(prob, pw, ph);
        List<Comp> comps = components8(mask, pw, ph, MAX_CANDIDATES);
        List<Box> out = new ArrayList<>();
        for (Comp cp : comps) {
            int[] bb = cp.bb;
            if (Math.min(bb[2] - bb[0] + 1, bb[3] - bb[1] + 1) < 3) {
                continue;
            }
            RotRect r = RotRect.minArea(cp.px);
            if (r == null || Math.min(r.w, r.h) < 3) {
                continue;
            }
            double score = scoreRot(prob, pw, ph, r, bb);
            if (score <= BOX_THRESH) {
                continue;
            }
            double d = r.w * r.h * UNCLIP_RATIO / (2.0 * (r.w + r.h));
            RotRect e = new RotRect(r.cx, r.cy, r.w + 2 * d, r.h + 2 * d, r.ang);
            if (Math.min(e.w, e.h) < 5) {
                continue;
            }
            // Scale rotated corners to dest size (pred map == det input here).
            double[][] cs = e.corners();
            int ix0 = destW, ix1 = -1, iy0 = destH, iy1 = -1;
            boolean bad = false;
            for (double[] p : cs) {
                double sx = p[0] / pw * destW;
                double sy = p[1] / ph * destH;
                int qx = (int) Math.round(sx);
                int qy = (int) Math.round(sy);
                qx = Math.max(0, Math.min(destW - 1, qx));
                qy = Math.max(0, Math.min(destH - 1, qy));
                if (qx < ix0) ix0 = qx;
                if (qx > ix1) ix1 = qx;
                if (qy < iy0) iy0 = qy;
                if (qy > iy1) iy1 = qy;
                if (Double.isNaN(sx) || Double.isNaN(sy)) {
                    bad = true;
                }
            }
            if (bad || ix1 - ix0 <= 3 || iy1 - iy0 <= 3) {
                continue;
            }
            out.add(new Box(ix0 / (double) destW, iy0 / (double) destH,
                    ix1 / (double) destW, iy1 / (double) destH, score));
        }
        return out;
    }

    /** Binarise at THRESH then 2x2 all-ones dilation expanding down-right by one pixel
     *  (matches cv2 default anchor, PROVEN micro-test). */
    static boolean[] dilate2x2(float[] prob, int w, int h) {
        boolean[] o = new boolean[w * h];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                boolean v = prob[y * w + x] > THRESH;
                if (x > 0) {
                    v |= prob[y * w + x - 1] > THRESH;
                }
                if (y > 0) {
                    v |= prob[(y - 1) * w + x] > THRESH;
                }
                if (x > 0 && y > 0) {
                    v |= prob[(y - 1) * w + x - 1] > THRESH;
                }
                o[y * w + x] = v;
            }
        }
        return o;
    }

    /** Connected component: AABB [x0,y0,x1,y1] (inclusive) + member pixels. */
    static final class Comp {
        final int[] bb;
        final List<int[]> px;

        Comp(int[] bb, List<int[]> px) {
            this.bb = bb;
            this.px = px;
        }
    }

    /** 8-connected components with pixels, capped at cap boxes. */
    static List<Comp> components8(boolean[] m, int w, int h, int cap) {
        int[] lab = new int[w * h];
        List<Comp> boxes = new ArrayList<>();
        ArrayDeque<Integer> q = new ArrayDeque<>();
        for (int i = 0; i < m.length && boxes.size() < cap; i++) {
            if (!m[i] || lab[i] != 0) {
                continue;
            }
            int x0 = w, y0 = h, x1 = -1, y1 = -1;
            List<int[]> px = new ArrayList<>();
            lab[i] = 1;
            q.add(i);
            while (!q.isEmpty()) {
                int p = q.remove();
                int x = p % w, y = p / w;
                if (x < x0) x0 = x;
                if (x > x1) x1 = x;
                if (y < y0) y0 = y;
                if (y > y1) y1 = y;
                px.add(new int[] { x, y });
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dx = -1; dx <= 1; dx++) {
                        if (dx == 0 && dy == 0) {
                            continue;
                        }
                        int nx = x + dx, ny = y + dy;
                        if (nx < 0 || nx >= w || ny < 0 || ny >= h) {
                            continue;
                        }
                        int np = ny * w + nx;
                        if (m[np] && lab[np] == 0) {
                            lab[np] = 1;
                            q.add(np);
                        }
                    }
                }
            }
            boxes.add(new Comp(new int[] { x0, y0, x1, y1 }, px));
            if (boxes.size() >= cap) {
                break;
            }
        }
        return boxes;
    }

    /** Mean probability inside the rotated rect (fast score on the mini-box). */
    static double scoreRot(float[] prob, int w, int h, RotRect r, int[] bb) {
        double s = 0;
        int n = 0;
        for (int y = bb[1]; y <= bb[3]; y++) {
            for (int x = bb[0]; x <= bb[2]; x++) {
                if (r.contains(x, y)) {
                    s += prob[y * w + x];
                    n++;
                }
            }
        }
        return n == 0 ? 0 : s / n;
    }
}
