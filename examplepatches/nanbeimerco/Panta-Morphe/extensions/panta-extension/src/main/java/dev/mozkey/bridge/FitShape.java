package dev.mozkey.bridge;

import java.util.ArrayList;
import java.util.List;

/**
 * The 12-key keyboard shaped to a finger (FitKeyboard draws it): its geometry only, no Android.
 *
 * A key is a small tilted box where the finger tapped. Every point of the keyboard belongs to the
 * nearest box, so a key is its box grown until it meets the others: the keys themselves change
 * shape, and there is no spot without a key. The unit is the keyboard's width / {@link #W}.
 */
final class FitShape {
    static final float W = 390f;
    /** The height the samples are made for; a layout is stretched to the keyboard it is shown on. */
    static final float H = 236f;
    static final float GAP = 4.6f;
    /** 0-11: Gboard's kana keys, row by row; then the left and the right column, top to bottom. */
    static final int KANA = 12, KEYS = 20, SMALL = 9, PUNCT = 11;
    static final int LEFT = 0, UP = 1, RIGHT = 2, DOWN = 3;
    static final float[] BASE = {180, -90, 0, 90};
    /** What each key types: a tap, then a flick to the left, up, to the right, down (Gboard's). */
    static final String[] ROWS = {"あいうえお", "かきくけこ", "さしすせそ", "たちつてと", "なにぬねの", "はひふへほ",
        "まみむめも", "や（ゆ）よ", "らりるれろ", "　゛小゜", "わをんー〜", "、。？！…"};

    static final class Key {
        float x, y, t;          // the box's middle and its tilt (degrees)
        float w, h;             // the box
        /** The finger's own directions (degrees) for a flick to the left, up, right, down; NaN: none. */
        final float[] a = {Float.NaN, Float.NaN, Float.NaN, Float.NaN};

        Key copy() {
            Key k = new Key();
            k.x = x;
            k.y = y;
            k.t = t;
            k.w = w;
            k.h = h;
            System.arraycopy(a, 0, k.a, 0, 4);
            return k;
        }
    }

    static final class Outline {
        /** The key's border: x, y by turns; its corners are rounded. */
        float[] p;
        float left, top, right, bottom;
        float mx, my;           // the middle of its border

        boolean contains(float x, float y) {
            boolean in = false;
            for (int i = 0, j = p.length - 2; i < p.length; j = i, i += 2) {
                if (p[i + 1] > y != p[j + 1] > y
                    && x < (p[j] - p[i]) * (y - p[i + 1]) / (p[j + 1] - p[i + 1]) + p[i]) in = !in;
            }
            return in;
        }
    }

    private FitShape() {}

    static double rad(double d) {
        return d * Math.PI / 180;
    }

    /** An angle between -180 and 180. */
    static float norm(double d) {
        return (float) (((d + 180) % 360 + 360) % 360 - 180);
    }

    static float angle(float dx, float dy) {
        return (float) (Math.atan2(dy, dx) * 180 / Math.PI);
    }

    // ------------------------------------------------------------------ boxes

    private static final class Box {
        final double x, y, c, s, hw, hh, r;

        Box(Key k) {
            x = k.x;
            y = k.y;
            c = Math.cos(rad(k.t));
            s = Math.sin(rad(k.t));
            hw = k.w / 2;
            hh = k.h / 2;
            r = Math.hypot(hw, hh);
        }

        double dist(double px, double py) {
            double dx = px - x, dy = py - y;
            double u = Math.abs(dx * c + dy * s) - hw, v = Math.abs(dy * c - dx * s) - hh;
            return u > 0 && v > 0 ? Math.sqrt(u * u + v * v) : Math.max(u, v);
        }
    }

    /** The key a touch at (x, y) is for: always one. */
    static int hit(Key[] keys, float x, float y) {
        int best = 0;
        double d = Double.MAX_VALUE;
        for (int i = 0; i < keys.length; i++) {
            double e = new Box(keys[i]).dist(x, y);
            if (e < d) {
                d = e;
                best = i;
            }
        }
        return best;
    }

    /** The flick direction (LEFT..DOWN) of a finger moving by [deg] on [k], or -1. */
    static int pick(Key k, float deg) {
        int best = -1;
        float m = 68;
        for (int i = 0; i < 4; i++) {
            float to = Float.isNaN(k.a[i]) ? BASE[i] + k.t : k.a[i];
            float e = Math.abs(norm(deg - to));
            if (e <= m) {
                m = e;
                best = i;
            }
        }
        return best;
    }

    // ------------------------------------------------------------------ outlines

    /**
     * Rays leave the box square to its edge, fanned at its corners: along each, the box itself is
     * exactly t away, so the key ends where another box is t + GAP away. {x, y, nx, ny} by turns.
     */
    private static List<double[]> rays(double hw, double hh) {
        List<double[]> o = new ArrayList<>();
        double[][] c = {{-hw, -hh, 0, -1}, {hw, -hh, 1, 0}, {hw, hh, 0, 1}, {-hw, hh, -1, 0}};
        for (int i = 0; i < 4; i++) {
            double[] a = c[i], b = c[(i + 1) % 4];
            int n = Math.max(1, (int) Math.ceil(Math.hypot(b[0] - a[0], b[1] - a[1]) / 6));
            for (int q = 0; q <= n; q++) {
                o.add(new double[] {a[0] + (b[0] - a[0]) * q / n, a[1] + (b[1] - a[1]) * q / n, a[2], a[3]});
            }
            for (int q = 1; q < 9; q++) {
                double r = rad(-90 + 90 * i + q * 10);
                o.add(new double[] {b[0], b[1], Math.cos(r), Math.sin(r)});
            }
        }
        return o;
    }

    /**
     * The borders of all [keys] on a keyboard [h] high. [round]: how round each key's corners are
     * (0: as cut); [grow]: how far a key may reach from its box.
     */
    static Outline[] outlines(Key[] keys, float h, float[] round, float grow) {
        Box[] b = new Box[keys.length];
        for (int i = 0; i < b.length; i++) b[i] = new Box(keys[i]);
        Outline[] o = new Outline[b.length];
        for (int i = 0; i < b.length; i++) o[i] = outline(b, i, h, round[i], grow);
        return o;
    }

    private static Outline outline(Box[] all, int own, float h, float round, float grow) {
        Box b = all[own];
        List<Box> near = new ArrayList<>();
        for (int i = 0; i < all.length; i++) if (i != own) near.add(all[i]);
        near.sort((p, q) -> Double.compare(Math.hypot(p.x - b.x, p.y - b.y), Math.hypot(q.x - b.x, q.y - b.y)));
        List<double[]> rays = rays(b.hw, b.hh);
        double[] p = new double[rays.size() * 2];
        Box hint = near.get(0);
        int at = 0;
        for (double[] ray : rays) {
            double x = b.x + ray[0] * b.c - ray[1] * b.s, y = b.y + ray[0] * b.s + ray[1] * b.c;
            double nx = ray[2] * b.c - ray[3] * b.s, ny = ray[2] * b.s + ray[3] * b.c;
            double max = grow, t = 0;
            if (nx > 1e-6) max = Math.min(max, (W - x) / nx);
            else if (nx < -1e-6) max = Math.min(max, -x / nx);
            if (ny > 1e-6) max = Math.min(max, (h - y) / ny);
            else if (ny < -1e-6) max = Math.min(max, -y / ny);
            for (int n = 0; n < 14; n++) {
                double px = x + t * nx, py = y + t * ny, d = hint.dist(px, py);
                for (Box q : near) {
                    double dx = px - q.x, dy = py - q.y, far = d + q.r;
                    if (far > 0 && dx * dx + dy * dy >= far * far) continue;
                    double e = q.dist(px, py);
                    if (e < d) {
                        d = e;
                        hint = q;
                    }
                }
                double g = (d - t - GAP) / 2;
                if (n == 0 && g < 0) {
                    t = Math.max(-5, g);
                    break;
                }
                t += g;
                if (t >= max) {
                    t = max;
                    break;
                }
                if (g < .2) break;
            }
            t = Math.min(t, max);
            p[at++] = x + t * nx;
            p[at++] = y + t * ny;
        }
        return smooth(p, round);
    }

    /** Even steps, then averaged with their neighbours: the corners become round. */
    private static Outline smooth(double[] p, float round) {
        int n = p.length / 2;
        double[] at = new double[n + 1];
        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            at[i + 1] = at[i] + Math.hypot(p[2 * j] - p[2 * i], p[2 * j + 1] - p[2 * i + 1]);
        }
        double len = at[n];
        int m = Math.max(16, (int) Math.round(len / 3));
        double[] x = new double[m], y = new double[m];
        for (int i = 0, j = 0; i < m; i++) {
            double d = len * i / m;
            while (j < n - 1 && at[j + 1] < d) j++;
            double f = at[j + 1] > at[j] ? (d - at[j]) / (at[j + 1] - at[j]) : 0;
            int k = (j + 1) % n;
            x[i] = p[2 * j] + (p[2 * k] - p[2 * j]) * f;
            y[i] = p[2 * j + 1] + (p[2 * k + 1] - p[2 * j + 1]) * f;
        }
        // Each pass spreads a corner by about 0.8 of a step more (as the square root).
        double step = len / m;
        int passes = (int) Math.min(m * 2, Math.round(round * round / (step * step) * 1.5));
        for (int z = 0; z < passes; z++) {
            double[] a = new double[m], b = new double[m];
            for (int i = 0; i < m; i++) {
                int q = i > 0 ? i - 1 : m - 1, k = i < m - 1 ? i + 1 : 0;
                a[i] = (x[q] + x[i] + x[k]) / 3;
                b[i] = (y[q] + y[i] + y[k]) / 3;
            }
            x = a;
            y = b;
        }
        Outline o = new Outline();
        o.p = new float[2 * m];
        o.left = o.top = Float.MAX_VALUE;
        o.right = o.bottom = -Float.MAX_VALUE;
        for (int i = 0; i < m; i++) {
            float px = (float) x[i], py = (float) y[i];
            o.p[2 * i] = px;
            o.p[2 * i + 1] = py;
            o.left = Math.min(o.left, px);
            o.right = Math.max(o.right, px);
            o.top = Math.min(o.top, py);
            o.bottom = Math.max(o.bottom, py);
            o.mx += px / m;
            o.my += py / m;
        }
        return o;
    }

    // ------------------------------------------------------------------ layouts

    /** The straight flicks of a key tilted as [k]. */
    static void straight(Key k) {
        for (int i = 0; i < 4; i++) k.a[i] = norm(BASE[i] + k.t);
    }

    /**
     * All the keys, from the 12 measured ones: their boxes, and Gboard's other keys in a column on
     * each side or both on one, whichever moves the measured keys least. [h]: the keyboard's height.
     */
    static Key[] complete(Key[] kana, float h) {
        float lo = Float.MAX_VALUE, hi = 0;
        for (Key k : kana) {
            lo = Math.min(lo, k.x);
            hi = Math.max(hi, k.x);
        }
        // {where the kana may start, and end, and what the plan costs by itself}
        float[][] plans = {{74, W - 74, 0}, {126, W - 24, 6}, {24, W - 126, 6}};
        int plan = 0;
        float least = Float.MAX_VALUE;
        for (int i = 0; i < 3; i++) {
            float cost = Math.max(0, plans[i][0] - lo) + Math.max(0, hi - plans[i][1]) + plans[i][2];
            if (cost < least) {
                least = cost;
                plan = i;
            }
        }
        Key[] out = new Key[KEYS];
        float from = Math.max(lo, plans[plan][0]), to = Math.min(hi, plans[plan][1]);
        float f = least > plans[plan][2] ? (to - from) / Math.max(1, hi - lo) : 1;
        for (int i = 0; i < KANA; i++) {
            out[i] = kana[i].copy();
            if (f != 1) out[i].x = from + (kana[i].x - lo) * f;
        }
        for (int i = 0; i < KANA; i++) {
            double d = Double.MAX_VALUE;
            for (int j = 0; j < KANA; j++) {
                if (j != i) d = Math.min(d, Math.hypot(out[j].x - out[i].x, (out[j].y - out[i].y) * 1.35));
            }
            out[i].w = (float) Math.min(34, d * .6);
            out[i].h = (float) Math.min(17, d * .32);
        }
        for (int i = 0; i < KANA; i++) {
            out[i].x = clamp(out[i].x, 22, W - 22);
            out[i].y = clamp(out[i].y, 20, h - 20);
        }
        float left = plan == 2 ? W - 82 : 28, right = plan == 1 ? 82 : W - 28;
        for (int i = 0; i < 8; i++) {
            Key k = new Key();
            k.x = i < 4 ? left : right;
            k.y = h * (i % 4 * 2 + 1) / 8;
            k.w = 30;
            k.h = 20;
            out[KANA + i] = k;
        }
        return out;
    }

    /**
     * Among one key more than {@link #KEYS} ({left, top, right, bottom}), the two that share the
     * place of one: {the left one, the right one}; null when it is not just two narrow neighbours.
     */
    static int[] halves(float[][] r) {
        float[] widths = new float[r.length];
        for (int i = 0; i < r.length; i++) widths[i] = r[i][2] - r[i][0];
        float[] sorted = widths.clone();
        java.util.Arrays.sort(sorted);
        float usual = sorted[r.length / 2];
        int a = -1, b = -1;
        for (int i = 0; i < r.length; i++) {
            if (widths[i] > usual * .75f) continue;
            if (a < 0) a = i;
            else if (b < 0) b = i;
            else return null;
        }
        if (b < 0) return null;
        if (r[a][0] > r[b][0]) {
            int t = a;
            a = b;
            b = t;
        }
        float high = r[a][3] - r[a][1];
        boolean level = Math.abs(r[a][1] + r[a][3] - r[b][1] - r[b][3]) < high * .6f;
        boolean side = r[b][0] - r[a][2] < usual * .3f && r[b][2] - r[a][0] < usual * 1.3f;
        return level && side ? new int[] {a, b} : null;
    }

    /**
     * The keys with [i] cut in two side by side: its left half in its place, the right one last.
     * Cut where, on a keyboard [h] high, the smaller half is as large as it can be.
     */
    static Key[] split(Key[] keys, int i, float h) {
        Key[] best = null;
        float most = -1;
        for (int at = -2; at <= 2; at++) {
            Key[] out = cut(keys, i, keys[i].w * at / 8);
            Box[] b = new Box[out.length];
            for (int j = 0; j < b.length; j++) b[j] = new Box(out[j]);
            float least = Math.min(area(outline(b, i, h, 4.2f, 999)), area(outline(b, keys.length, h, 4.2f, 999)));
            if (least > most) {
                most = least;
                best = out;
            }
        }
        return best;
    }

    private static Key[] cut(Key[] keys, int i, float mid) {
        Key[] out = java.util.Arrays.copyOf(keys, keys.length + 1);
        Key k = keys[i];
        for (int side = 0; side < 2; side++) {
            float from = side == 0 ? -k.w / 2 : mid + 1, to = side == 0 ? mid - 1 : k.w / 2, at = (from + to) / 2;
            Key p = k.copy();
            p.w = to - from;
            p.x += (float) (at * Math.cos(rad(k.t)));
            p.y += (float) (at * Math.sin(rad(k.t)));
            out[side == 0 ? i : keys.length] = p;
        }
        return out;
    }

    static float area(Outline o) {
        double a = 0;
        for (int i = 0, j = o.p.length - 2; i < o.p.length; j = i, i += 2) a += o.p[j] * o.p[i + 1] - o.p[i] * o.p[j + 1];
        return (float) Math.abs(a / 2);
    }

    static float clamp(float v, float lo, float hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    /** The same layout on a keyboard [to] high, made on one [from] high. */
    static Key[] stretch(Key[] keys, float from, float to) {
        Key[] out = new Key[keys.length];
        float f = to / from;
        for (int i = 0; i < out.length; i++) {
            out[i] = keys[i].copy();
            out[i].y *= f;
            if (f < 1) out[i].h *= f;
        }
        return out;
    }

    // ------------------------------------------------------------------ adjusting

    /** The room a key keeps around its box, to each side: without it the key is too small to hit. */
    private static final float ROOM_X = 10, ROOM_Y = 14, OVER_EDGE = 4;

    /** How far two keys' rooms lie over each other, and the shortest way out for [b]: {far, x, y}. */
    private static void overlap(Key a, Key b, double[] out) {
        double dx = b.x - a.x, dy = b.y - a.y;
        out[0] = Double.MAX_VALUE;
        for (int i = 0; i < 4; i++) {
            double r = rad((i < 2 ? a.t : b.t) + (i % 2 == 0 ? 0 : 90)), nx = Math.cos(r), ny = Math.sin(r);
            double at = dx * nx + dy * ny, far = reach(a, nx, ny) + reach(b, nx, ny) - Math.abs(at);
            if (far >= out[0]) continue;
            out[0] = far;
            out[1] = at < 0 ? -nx : nx;
            out[2] = at < 0 ? -ny : ny;
        }
    }

    /** How far a key's room reaches from its middle along (nx, ny). */
    private static double reach(Key k, double nx, double ny) {
        double c = Math.cos(rad(k.t)), s = Math.sin(rad(k.t));
        return (k.w / 2 + ROOM_X) * Math.abs(nx * c + ny * s) + (k.h / 2 + ROOM_Y) * Math.abs(ny * c - nx * s);
    }

    /**
     * Key [sel] of [was] becomes [now] (moved, turned or sized): the keys in its way give way, as
     * little as they need to, so that none of them is squeezed; with nowhere left for them to go,
     * [sel] itself stays off. Keys that were closer than that before may stay as close as they were.
     */
    static Key[] settle(Key[] was, int sel, Key now, float h) {
        int n = was.length;
        Key[] k = new Key[n];
        for (int i = 0; i < n; i++) k[i] = (i == sel ? now : was[i]).copy();
        double[] o = new double[3];
        double[][] may = new double[n][n];
        float[][] in = new float[n][];
        for (int i = 0; i < n; i++) {
            float ex = (float) reach(k[i], 1, 0) - OVER_EDGE, ey = (float) reach(k[i], 0, 1) - OVER_EDGE;
            ex = Math.min(ex, W / 2);
            ey = Math.min(ey, h / 2);
            in[i] = new float[] {Math.min(ex, was[i].x), Math.max(W - ex, was[i].x),
                Math.min(ey, was[i].y), Math.max(h - ey, was[i].y)};
            for (int j = 0; j < i; j++) {
                overlap(was[j], was[i], o);
                may[i][j] = Math.max(0, o[0]);
            }
        }
        inside(k[sel], in[sel]);
        for (int z = 0; z < 160; z++) {
            boolean held = z < 100;  // [sel] stays where the finger has it, as long as there is a way
            double most = 0;
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < i; j++) {
                    if (Math.abs(k[i].x - k[j].x) > 150 || Math.abs(k[i].y - k[j].y) > 150) continue;
                    overlap(k[j], k[i], o);
                    double far = o[0] - may[i][j];
                    if (far <= .05) continue;
                    most = Math.max(most, far);
                    double f = held && i == sel ? 0 : held && j == sel ? 1 : .5;
                    k[i].x += (float) (o[1] * far * f);
                    k[i].y += (float) (o[2] * far * f);
                    k[j].x -= (float) (o[1] * far * (1 - f));
                    k[j].y -= (float) (o[2] * far * (1 - f));
                    inside(k[i], in[i]);
                    inside(k[j], in[j]);
                }
            }
            if (most < .3) break;
        }
        return k;
    }

    private static void inside(Key k, float[] in) {
        k.x = clamp(k.x, in[0], in[1]);
        k.y = clamp(k.y, in[2], in[3]);
    }

    // ------------------------------------------------------------------ samples

    static final String[] SAMPLES = {"標準", "右手の親指", "左手の親指", "両手の親指", "斜め"};

    static Key[] sample(int which) {
        Key[] k = new Key[KANA];
        for (int i = 0; i < KANA; i++) {
            int r = i / 3, c = i % 3;
            Key q = k[i] = new Key();
            switch (which) {
                case 1:
                case 2: {  // arcs around the thumb's base, under the keyboard's corner
                    double a = 6 + 13 * (which == 1 ? 2 - c : c) * (1 + .06 * r);
                    double far = new double[] {374, 324, 274, 228}[r];
                    double x = 227 - far * Math.sin(rad(a));
                    q.x = (float) (which == 1 ? x : W - x);
                    q.y = (float) (399 - far * Math.cos(rad(a)));
                    q.t = (float) ((which == 1 ? -1 : 1) * a * .8);
                    break;
                }
                case 3:
                    q.x = 122 + 70 * c + new float[] {8, 4, -6, 4}[r];
                    q.y = new float[] {33, 90, 145, 199}[r] + new float[] {0, 5, -3}[c];
                    q.t = new float[] {-3, 2, 5}[c];
                    break;
                case 4: {
                    double a = rad(15), x = (c - 1) * 64, y = (r - 1.5) * 50;
                    q.x = (float) (195 + x * Math.cos(a) - y * Math.sin(a));
                    q.y = (float) (118 + x * Math.sin(a) + y * Math.cos(a));
                    q.t = 15;
                    break;
                }
                default:
                    q.x = 117 + 78 * c;
                    q.y = H * (r * 2 + 1) / 8;
            }
            straight(q);
        }
        return complete(k, H);
    }

    // ------------------------------------------------------------------ measuring

    /** One thing asked for: a tap on a key (dir -1) or a flick on it. */
    static final class Step {
        final int key, dir;

        Step(int key, int dir) {
            this.key = key;
            this.dir = dir;
        }
    }

    /** What the finger did: where it came down, and where it went from there. */
    static final class Touch {
        final float x, y, dx, dy;
        /** Halfway, from where it came down: the bend of the flick. */
        final float hx, hy;

        Touch(float x, float y, float hx, float hy, float dx, float dy) {
            this.x = x;
            this.y = y;
            this.hx = hx;
            this.hy = hy;
            this.dx = dx;
            this.dy = dy;
        }
    }

    static List<Step> steps(boolean flicks) {
        List<Step> s = new ArrayList<>();
        for (int k = 0; k < KANA; k++) {
            s.add(new Step(k, -1));
            for (int d = 0; flicks && d < 4; d++) if (d + 1 < ROWS[k].length()) s.add(new Step(k, d));
        }
        return s;
    }

    /** The character a step types. */
    static String letter(int key, int dir) {
        return ROWS[key].substring(dir + 1, dir + 2);
    }

    /** Why [t] is not what step [n] asks for; null when it is. */
    static String wrong(List<Step> steps, List<Touch> done, Touch t) {
        int n = done.size();
        Step s = steps.get(n);
        double len = Math.hypot(t.dx, t.dy);
        if (s.dir < 0) {
            if (len > 16) return "指が動きました。その場で軽くタップしてください";
            for (int i = 0; i < n; i++) {
                Touch o = done.get(i);
                if (steps.get(i).dir < 0 && Math.hypot(o.x - t.x, o.y - t.y) < 27) {
                    return "「" + name(steps.get(i).key) + "」に近すぎます。少し離してタップしてください";
                }
            }
            return null;
        }
        Touch tap = null;
        for (int i = 0; i < n; i++) if (steps.get(i).key == s.key && steps.get(i).dir < 0) tap = done.get(i);
        if (len < 14) return "短すぎます。" + SAY[s.dir] + "へ指を滑らせてください";
        if (tap != null && Math.hypot(tap.x - t.x, tap.y - t.y) > 48) {
            return "「" + name(s.key) + "」をタップした場所から始めてください";
        }
        if (Math.abs(norm(angle(t.dx, t.dy) - BASE[s.dir])) > 70) {
            return SAY[s.dir] + "ではない向きです。もう一度お願いします";
        }
        return null;
    }

    static final String[] SAY = {"左", "上", "右", "下"};

    static String name(int key) {
        return key == SMALL ? "゛゜大⇔小" : ROWS[key].substring(0, 1);
    }

    /** The 12 keys as measured so far; null for a key without a touch yet. */
    static Key[] measured(List<Step> steps, List<Touch> done) {
        Key[] k = new Key[KANA];
        float[] n = new float[KANA], turn = new float[KANA];
        int[] flicks = new int[KANA];
        for (int i = 0; i < done.size(); i++) {
            Step s = steps.get(i);
            Touch t = done.get(i);
            Key q = k[s.key] == null ? k[s.key] = new Key() : k[s.key];
            float f = s.dir < 0 ? 2 : 1;  // where a flick starts counts too, half as much
            q.x += t.x * f;
            q.y += t.y * f;
            n[s.key] += f;
            if (s.dir >= 0) {
                q.a[s.dir] = angle(t.dx, t.dy);
                turn[s.key] += norm(q.a[s.dir] - BASE[s.dir]);
                flicks[s.key]++;
            }
        }
        for (int i = 0; i < KANA; i++) {
            if (k[i] == null) continue;
            k[i].x /= n[i];
            k[i].y /= n[i];
            if (flicks[i] > 0) k[i].t = clamp(turn[i] / flicks[i], -45, 45);
        }
        return k;
    }

    /** The layout for a finished measuring, on a keyboard [h] high. */
    static Key[] fromTouches(List<Step> steps, List<Touch> done, float h) {
        Key[] k = measured(steps, done);
        for (int i = 0; i < KANA; i++) {
            boolean flicks = false;
            for (float a : k[i].a) flicks |= !Float.isNaN(a);
            if (!flicks) {  // taps only: a key leans as its row does
                Key a = k[Math.max(i - i % 3, i - 1)], b = k[Math.min(i - i % 3 + 2, i + 1)];
                k[i].t = clamp(angle(b.x - a.x, b.y - a.y), -45, 45);
            }
            for (int d = 0; d < 4; d++) if (Float.isNaN(k[i].a[d])) k[i].a[d] = norm(BASE[d] + k[i].t);
        }
        return complete(k, h);
    }
}
