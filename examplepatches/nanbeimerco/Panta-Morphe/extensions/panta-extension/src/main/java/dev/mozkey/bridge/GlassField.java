package dev.mozkey.bridge;

import android.graphics.Bitmap;

/**
 * For keys of any shape (12キーの形): how deep each point lies in its key and which way out is, as a
 * bitmap the glass shader reads. Red: the depth, 0 to RANGE dp; green and blue: the way out, -1 to 1.
 */
final class GlassField {
    /** One step of the bitmap, px. */
    static final int STEP = 4;
    static final float RANGE = 30;

    private GlassField() {}

    /**
     * [w] x [h] px, for [keys] (borders as x, y by turns) enlarged by [unit]; [dp] px a dp.
     */
    static Bitmap make(float[][] keys, float unit, int w, int h, float dp) {
        int gw = w / STEP + 2, gh = h / STEP + 2;
        return Bitmap.createBitmap(pixels(keys, unit, gw, gh, dp), gw, gh, Bitmap.Config.ARGB_8888);
    }

    static int[] pixels(float[][] keys, float unit, int gw, int gh, float dp) {
        float[] depth = new float[gw * gh];
        float[] gx = new float[gw * gh], gy = new float[gw * gh];
        java.util.Arrays.fill(depth, -1e6f);
        for (float[] k : keys) one(k, unit / STEP, gw, gh, dp / STEP, depth, gx, gy);
        int[] px = new int[gw * gh];
        float range = RANGE * dp / STEP;
        for (int i = 0; i < px.length; i++) {
            px[i] = 0xFF000000 | Math.round(Math.max(0, Math.min(1, depth[i] / range)) * 255) << 16
                | Math.round((Math.max(-1, Math.min(1, gx[i])) * .5f + .5f) * 255) << 8
                | Math.round((Math.max(-1, Math.min(1, gy[i])) * .5f + .5f) * 255);
        }
        return px;
    }

    /** One key into the three; [s]: grid steps for one unit of [k]; [dp]: grid steps for one dp. */
    private static void one(float[] k, float s, int gw, int gh, float dp, float[] depth, float[] gx, float[] gy) {
        int n = k.length / 2;
        float l = 1e9f, t = 1e9f, r = -1e9f, b = -1e9f;
        float[] x = new float[n], y = new float[n];
        for (int i = 0; i < n; i++) {
            x[i] = k[2 * i] * s;
            y[i] = k[2 * i + 1] * s;
            l = Math.min(l, x[i]);
            r = Math.max(r, x[i]);
            t = Math.min(t, y[i]);
            b = Math.max(b, y[i]);
        }
        int soft = Math.max(1, Math.round(3.5f * dp)), m = soft + 2;
        int x0 = (int) Math.floor(l) - m, y0 = (int) Math.floor(t) - m;
        int w = (int) Math.ceil(r) + m - x0 + 1, h = (int) Math.ceil(b) + m - y0 + 1;
        if (w <= 0 || h <= 0 || w > 4096 || h > 4096) return;
        float[] d = new float[w * h];
        for (int j = 0; j < h; j++) {
            for (int i = 0; i < w; i++) {
                float px = x0 + i, py = y0 + j, best = 1e12f;
                boolean in = false;
                for (int a = 0, z = n - 1; a < n; z = a++) {
                    float ex = x[z] - x[a], ey = y[z] - y[a], vx = px - x[a], vy = py - y[a];
                    float len = ex * ex + ey * ey, u = len > 0 ? (vx * ex + vy * ey) / len : 0;
                    u = u < 0 ? 0 : u > 1 ? 1 : u;
                    float cx = vx - ex * u, cy = vy - ey * u, q = cx * cx + cy * cy;
                    if (q < best) best = q;
                    if (y[a] > py != y[z] > py && px < ex * (py - y[a]) / ey + x[a]) in = !in;
                }
                float e = (float) Math.sqrt(best);
                d[j * w + i] = in ? e : -e;
            }
        }
        // The way out is read off a softened copy: no step where two sides meet.
        float[] f = d.clone(), g = new float[d.length];
        for (int i = 0; i < 2; i++) {
            soften(f, g, w, h, soft);
            soften(g, f, h, w, soft);
        }
        for (int j = 1; j < h - 1; j++) {
            for (int i = 1; i < w - 1; i++) {
                int X = x0 + i, Y = y0 + j;
                if (X < 0 || Y < 0 || X >= gw || Y >= gh) continue;
                int o = j * w + i, at = Y * gw + X;
                if (d[o] <= depth[at]) continue;  // another key is nearer
                depth[at] = d[o];
                gx[at] = (f[o - 1] - f[o + 1]) / 2;
                gy[at] = (f[o - w] - f[o + w]) / 2;
            }
        }
    }

    /** A box blur along the rows of [a] into [b], turned by a quarter. */
    private static void soften(float[] a, float[] b, int w, int h, int r) {
        for (int y = 0; y < h; y++) {
            int o = y * w;
            float sum = 0;
            for (int i = -r; i <= r; i++) sum += a[o + Math.max(0, Math.min(w - 1, i))];
            for (int x = 0; x < w; x++) {
                b[x * h + y] = sum / (2 * r + 1);
                sum += a[o + Math.min(w - 1, x + r + 1)] - a[o + Math.max(0, x - r)];
            }
        }
    }
}
