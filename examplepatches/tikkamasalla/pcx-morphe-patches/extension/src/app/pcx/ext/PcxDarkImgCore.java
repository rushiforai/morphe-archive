package app.pcx.ext;

/**
 * Night-mode treatment of PC Express product photos (opaque near-white background, product in the middle) as pure int[] code, so it can be
 * tested off the phone. Edge-connected flood fill from the border over near-white pixels; the filled region becomes transparent so the tile's
 * own dark surface shows through. Images that do not look like a packshot on white are reported back and the caller dims them instead.
 */
final class PcxDarkImgCore {
    private PcxDarkImgCore() {}

    static final int DONE = 0, SKIP_ALPHA = 1, FALLBACK_BORDER = 2, FALLBACK_FILL = 3, FALLBACK_CENTER = 4;

    /** Near white: every channel within WHITE_DIST of 255 and a chroma of at most WHITE_CHROMA. */
    static final int WHITE_DIST = 14, WHITE_CHROMA = 10;
    /** The fill does not cross a luminance step above STEP_Y between neighbours, nor a pixel whose 3x3 Sobel magnitude exceeds SOBEL. */
    static final int STEP_Y = 4, SOBEL = 18;
    /** The border frame (pixels wide) and the share of it that must be near white. */
    static final int BORDER = 4, BORDER_PCT = 75;
    /** Abort when the fill covers more than FILL_PCT of the image or reaches the central box (CENTER_PCT percent of each side). */
    static final int FILL_PCT = 85, CENTER_PCT = 10;
    /** Already transparent: this many percent of the pixels (alpha below 250) and the image is left alone. */
    static final int ALPHA_PCT = 3;
    /** Soft edge ring around the filled region: width and the whiteness band that is turned into a soft edge. */
    static final int RING = 2, GROW = 1, SOFT_MAX = 45;

    /** Reusable work arrays (one set per thread). */
    static final class Work {
        int[] queue = new int[0];
        byte[] mark = new byte[0];
        byte[] lum = new byte[0];
        void fit(int n) {
            if (queue.length < n) {
                queue = new int[n];
                mark = new byte[n];
                lum = new byte[n];
            }
        }
    }

    private static boolean nearWhite(int c) {
        int r = (c >> 16) & 255, g = (c >> 8) & 255, b = c & 255;
        int mx = Math.max(r, Math.max(g, b)), mn = Math.min(r, Math.min(g, b));
        return 255 - mn <= WHITE_DIST && mx - mn <= WHITE_CHROMA;
    }

    /**
     * Treats px (non-premultiplied ARGB, w*h) in place. Returns DONE (background made transparent), or a reason code and the pixels untouched.
     * fillOut[0] receives the filled share in percent.
     */
    static int process(int[] px, int w, int h, Work wk, int[] fillOut) {
        int n = w * h;
        if (w < 16 || h < 16) return FALLBACK_BORDER;
        int clear = 0;
        for (int i = 0; i < n; i++) if ((px[i] >>> 24) < 250) clear++;
        if (clear * 100L > (long) n * ALPHA_PCT) return SKIP_ALPHA;

        int bw = Math.min(BORDER, Math.min(w, h) / 4);
        int frame = 0, white = 0;
        for (int y = 0; y < h; y++) {
            boolean edgeRow = y < bw || y >= h - bw;
            for (int x = 0; x < w; x++) {
                if (edgeRow || x < bw || x >= w - bw) {
                    frame++;
                    if (nearWhite(px[y * w + x])) white++;
                }
            }
        }
        if (white * 100L < (long) frame * BORDER_PCT) return FALLBACK_BORDER;

        wk.fit(n);
        byte[] mark = wk.mark, lum = wk.lum;
        int[] q = wk.queue;
        java.util.Arrays.fill(mark, 0, n, (byte) 0);
        for (int i = 0; i < n; i++) {
            int c = px[i];
            lum[i] = (byte) ((((c >> 16) & 255) * 77 + ((c >> 8) & 255) * 150 + (c & 255) * 29) >> 8);
        }
        int cx0 = w * (100 - CENTER_PCT) / 200, cx1 = w - cx0, cy0 = h * (100 - CENTER_PCT) / 200, cy1 = h - cy0;

        int head = 0, tail = 0;
        for (int x = 0; x < w; x++) {
            int a = x, b = (h - 1) * w + x;
            if (mark[a] == 0 && nearWhite(px[a])) { mark[a] = 1; q[tail++] = a; }
            if (mark[b] == 0 && nearWhite(px[b])) { mark[b] = 1; q[tail++] = b; }
        }
        for (int y = 1; y < h - 1; y++) {
            int a = y * w, b = y * w + w - 1;
            if (mark[a] == 0 && nearWhite(px[a])) { mark[a] = 1; q[tail++] = a; }
            if (mark[b] == 0 && nearWhite(px[b])) { mark[b] = 1; q[tail++] = b; }
        }
        int limit = (int) ((long) n * FILL_PCT / 100);
        while (head < tail) {
            int p = q[head++];
            int px0 = p % w, py0 = p / w;
            int yp = lum[p] & 255;
            for (int d = 0; d < 4; d++) {
                int x = px0 + (d == 0 ? -1 : d == 1 ? 1 : 0), y = py0 + (d == 2 ? -1 : d == 3 ? 1 : 0);
                if (x < 0 || y < 0 || x >= w || y >= h) continue;
                int i = y * w + x;
                if (mark[i] != 0 || !nearWhite(px[i])) continue;
                if (Math.abs((lum[i] & 255) - yp) > STEP_Y || sobel(lum, w, h, x, y)) continue;
                if (x >= cx0 && x < cx1 && y >= cy0 && y < cy1) return FALLBACK_CENTER;
                mark[i] = 1;
                q[tail++] = i;
                if (tail > limit) return FALLBACK_FILL;
            }
        }
        fillOut[0] = (int) ((long) tail * 100 / n);

        // 1. The fill never enters a pixel next to a strong edge (its Sobel window contains the product), which leaves a one pixel white line around
        //    the product. Grow the filled region by GROW pixels, through near-white pixels only (a white cap loses that much of its rim, no more).
        for (int it = 0; it < GROW; it++) {
            int added = 0;
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    int i = y * w + x;
                    if (mark[i] != 0 || !nearWhite(px[i])) continue;
                    if ((x > 0 && mark[i - 1] == 1) || (x < w - 1 && mark[i + 1] == 1) || (y > 0 && mark[i - w] == 1) || (y < h - 1 && mark[i + w] == 1)) {
                        mark[i] = 3;   // joins the region after the pass, so one pass grows one pixel
                        added++;
                    }
                }
            }
            for (int i = 0; i < n && added > 0; i++) if (mark[i] == 3) mark[i] = 1;
        }
        // 1b. Pockets: light, unfilled pixels that are mostly surrounded by the filled region (the ragged rim of a translucent jug, 241 versus 240 on the
        //     near-white threshold) join it. Only light pixels can be added, so thin dark product details never disappear.
        for (int it = 0; it < 2; it++) {
            int added = 0;
            for (int y = 1; y < h - 1; y++) {
                for (int x = 1; x < w - 1; x++) {
                    int i = y * w + x;
                    if (mark[i] != 0 || 255 - Math.min((px[i] >> 16) & 255, Math.min((px[i] >> 8) & 255, px[i] & 255)) > SOFT_MAX) continue;
                    int k = (mark[i - 1] == 1 ? 1 : 0) + (mark[i + 1] == 1 ? 1 : 0) + (mark[i - w] == 1 ? 1 : 0) + (mark[i + w] == 1 ? 1 : 0)
                        + (mark[i - w - 1] == 1 ? 1 : 0) + (mark[i - w + 1] == 1 ? 1 : 0) + (mark[i + w - 1] == 1 ? 1 : 0) + (mark[i + w + 1] == 1 ? 1 : 0);
                    if (k >= 5) { mark[i] = 3; added++; }
                }
            }
            for (int i = 0; i < n && added > 0; i++) if (mark[i] == 3) mark[i] = 1;
        }
        // 2. Edge ring: the unfilled pixels within RING of the region carry a share of white from the background. Their colour is estimated from the
        //    untouched pixels around (7x7, outside the ring); with F that colour, alpha = projection of (pixel - white) on (F - white) and the output
        //    colour is the pixel with the white removed. Where no estimate is possible, greys become a soft shadow and the rest is left as it is.
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int i = y * w + x;
                if (mark[i] == 0 && px[i] >>> 24 == 255 && touches(mark, w, h, x, y)) mark[i] = 2;
            }
        }
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int i = y * w + x;
                if (mark[i] != 2) continue;
                int c = px[i];
                int r = (c >> 16) & 255, g = (c >> 8) & 255, b = c & 255;
                int mn = Math.min(r, Math.min(g, b)), mx = Math.max(r, Math.max(g, b));
                int dist = 255 - mn;
                if (dist <= WHITE_DIST) { px[i] = 0; continue; }
                int fr = 0, fg = 0, fb = 0, cnt = 0;
                for (int yy = Math.max(0, y - 3); yy <= Math.min(h - 1, y + 3); yy++) {
                    for (int xx = Math.max(0, x - 3); xx <= Math.min(w - 1, x + 3); xx++) {
                        int j = yy * w + xx;
                        if (mark[j] != 0) continue;
                        int cc = px[j];
                        fr += (cc >> 16) & 255; fg += (cc >> 8) & 255; fb += cc & 255; cnt++;
                    }
                }
                int al = -1, nr = 0, ng = 0, nb = 0;
                if (cnt >= 4) {
                    fr /= cnt; fg /= cnt; fb /= cnt;
                    int dr = 255 - fr, dg = 255 - fg, db = 255 - fb;
                    int den = dr * dr + dg * dg + db * db;
                    if (den > 6000) {
                        int num = (255 - r) * dr + (255 - g) * dg + (255 - b) * db;
                        al = Math.max(0, Math.min(255, (int) ((long) num * 255 / den)));
                        if (al >= 250) continue;   // already the product's own colour
                        if (al < 12) al = 12;
                        nr = clamp(255 - (255 - r) * 255 / al); ng = clamp(255 - (255 - g) * 255 / al); nb = clamp(255 - (255 - b) * 255 / al);
                    }
                }
                if (al < 0) {
                    if (dist > SOFT_MAX) continue;
                    if (mx - mn <= WHITE_CHROMA) { nr = 0; ng = 0; nb = 0; al = Math.min(255, dist * 4); }
                    else {
                        al = Math.min(255, (dist - WHITE_DIST) * 255 / (SOFT_MAX - WHITE_DIST));
                        nr = clamp(255 - (255 - r) * 255 / Math.max(al, 1)); ng = clamp(255 - (255 - g) * 255 / Math.max(al, 1)); nb = clamp(255 - (255 - b) * 255 / Math.max(al, 1));
                    }
                }
                px[i] = (al << 24) | (nr << 16) | (ng << 8) | nb;
            }
        }
        for (int i = 0; i < n; i++) if (mark[i] == 1) px[i] = 0;
        return DONE;
    }

    private static int clamp(int v) { return v < 0 ? 0 : Math.min(v, 255); }

    /** True when a filled pixel (mark 1) lies within RING pixels (Chebyshev) of x,y. */
    private static boolean touches(byte[] mark, int w, int h, int x, int y) {
        int x0 = Math.max(0, x - RING), x1 = Math.min(w - 1, x + RING), y0 = Math.max(0, y - RING), y1 = Math.min(h - 1, y + RING);
        for (int yy = y0; yy <= y1; yy++) for (int xx = x0; xx <= x1; xx++) if (mark[yy * w + xx] == 1) return true;
        return false;
    }

    /** True when the 3x3 Sobel magnitude on luminance at x,y exceeds SOBEL (edges clamped). */
    private static boolean sobel(byte[] lum, int w, int h, int x, int y) {
        int xm = x > 0 ? x - 1 : x, xp = x < w - 1 ? x + 1 : x, ym = y > 0 ? y - 1 : y, yp = y < h - 1 ? y + 1 : y;
        int a = lum[ym * w + xm] & 255, b = lum[ym * w + x] & 255, c = lum[ym * w + xp] & 255;
        int d = lum[y * w + xm] & 255, f = lum[y * w + xp] & 255;
        int g = lum[yp * w + xm] & 255, hh = lum[yp * w + x] & 255, i = lum[yp * w + xp] & 255;
        int gx = (c + 2 * f + i) - (a + 2 * d + g);
        int gy = (g + 2 * hh + i) - (a + 2 * b + c);
        return gx * gx + gy * gy > SOBEL * SOBEL;
    }
}
