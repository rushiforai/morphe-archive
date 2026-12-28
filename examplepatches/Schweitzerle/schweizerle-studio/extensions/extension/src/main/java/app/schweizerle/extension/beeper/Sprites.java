package app.schweizerle.extension.beeper;

import android.graphics.Bitmap;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Pictures of petals, bubbles, stars, fireflies, sparks and snow, computed once pixel by pixel.
 * One bitmap holds four variants and below them the same four out of focus.
 */
final class Sprites {
    static final int CELL = 72, VARIANTS = 4;
    private static final int BLUR = 6, LENS = 100;
    /** Pictures out of focus are smaller in their cell, because they need room for the blur. */
    static final float ROOM = 1.45f;
    private static final Map<String, Bitmap> READY = new HashMap<>();
    private static final Map<String, List<Runnable>> WAITING = new HashMap<>();

    private Sprites() {
    }

    /** The sheet of a decor, or null as long as {@link #isReady} says no. */
    static Bitmap sheet(String kind, boolean day) {
        synchronized (WAITING) {
            return READY.get(kind + day);
        }
    }

    /**
     * Whether a sheet can be drawn. If not, it is computed away from the main thread, which can take
     * a second right after an installation. Then the given action runs on that other thread.
     */
    static boolean isReady(String kind, boolean day, Runnable then) {
        String key = kind + day;
        synchronized (WAITING) {
            if (READY.containsKey(key)) return true;
            List<Runnable> queue = WAITING.get(key);
            if (queue == null) {
                queue = new ArrayList<>();
                WAITING.put(key, queue);
                new Thread(() -> compute(kind, day, key), "Studio sprites").start();
            }
            queue.add(then);
        }
        return false;
    }

    private static void compute(String kind, boolean day, String key) {
        Bitmap sheet = Bitmap.createBitmap(pixels(kind, day), CELL * VARIANTS, CELL * 2, Bitmap.Config.ARGB_8888);
        List<Runnable> queue;
        synchronized (WAITING) {
            READY.put(key, sheet);
            queue = WAITING.remove(key);
        }
        for (Runnable then : queue) then.run();
    }

    static int[] pixels(String kind, boolean day) {
        int width = CELL * VARIANTS;
        int[] out = new int[width * CELL * 2];
        for (int variant = 0; variant < VARIANTS; variant++) {
            store(cell(kind, day, variant, 1), out, width, variant * CELL, 0);
            boolean light = InboxFinish.ASTRAL.equals(kind) || InboxFinish.FIREFLY.equals(kind) || InboxFinish.EMBER.equals(kind);
            float[] soft = light ? cell(kind, day, LENS + variant, 1) : blurred(blurred(cell(kind, day, variant, ROOM)));
            store(soft, out, width, variant * CELL, CELL);
        }
        return out;
    }

    private static float[] cell(String kind, boolean day, int variant, float shrink) {
        float[] cell = new float[CELL * CELL * 4], rgba = new float[4];
        for (int i = 0; i < CELL * CELL; i++) {
            float x = (((i % CELL) + .5f) / CELL * 2 - 1) * shrink, y = (1 - ((i / CELL) + .5f) / CELL * 2) * shrink;
            float edge = Math.max(Math.abs(x), Math.abs(y));
            if (edge > 1) continue;
            rgba[3] = 0;
            paint(kind, day, variant, x, y, rgba);
            // Nothing may touch the border of its cell, or neighbours would bleed into each other.
            float a = clamp(rgba[3]) * clamp((1 - edge) * 9 - .3f);
            for (int k = 0; k < 3; k++) cell[i * 4 + k] = clamp(rgba[k]) * a;
            cell[i * 4 + 3] = a;
        }
        return cell;
    }

    private static void store(float[] cell, int[] out, int width, int left, int top) {
        for (int i = 0; i < CELL * CELL; i++) {
            float a = cell[i * 4 + 3];
            if (a < .002f) continue;
            int argb = Math.round(255 * a) << 24;
            for (int k = 0; k < 3; k++) argb |= Math.round(255 * clamp(cell[i * 4 + k] / a)) << 16 - 8 * k;
            out[(top + i / CELL) * width + left + i % CELL] = argb;
        }
    }

    /** One pass of a box blur in both directions, on colours that already carry their opacity. */
    private static float[] blurred(float[] cell) {
        float[] once = new float[cell.length], twice = new float[cell.length];
        for (int turn = 0; turn < 2; turn++) {
            float[] from = turn == 0 ? cell : once, to = turn == 0 ? once : twice;
            int step = turn == 0 ? 1 : CELL, other = turn == 0 ? CELL : 1;
            for (int line = 0; line < CELL; line++) {
                for (int k = 0; k < 4; k++) {
                    float sum = 0;
                    for (int at = -BLUR; at < CELL; at++) {
                        if (at + BLUR < CELL) sum += from[(line * other + (at + BLUR) * step) * 4 + k];
                        if (at - BLUR - 1 >= 0) sum -= from[(line * other + (at - BLUR - 1) * step) * 4 + k];
                        if (at >= 0) to[(line * other + at * step) * 4 + k] = Math.max(0, sum / (2 * BLUR + 1));
                    }
                }
            }
        }
        return twice;
    }

    private static void paint(String kind, boolean day, int variant, float x, float y, float[] c) {
        if (variant >= LENS) {
            lens(kind, day, variant - LENS, x, y, c);
            return;
        }
        switch (kind) {
            case InboxFinish.SAKURA:
                petal(day, variant, x, y, c);
                break;
            case InboxFinish.REEF:
                bubble(day, variant, x, y, c);
                break;
            case InboxFinish.ASTRAL:
                star(day, variant, x, y, c);
                break;
            case InboxFinish.FIREFLY:
                firefly(day, x, y, c);
                break;
            case InboxFinish.EMBER:
                spark(day, variant, x, y, c);
                break;
            case InboxFinish.SNOW:
                if (variant < 2) crystal(day, variant, x, y, c);
                else flake(day, variant, x, y, c);
                break;
            default:
                break;
        }
    }

    /** A point of light out of focus becomes a disc with a brighter rim, as in a photograph. */
    private static void lens(String kind, boolean day, int variant, float x, float y, float[] c) {
        double turn = Math.atan2(y, x) + variant * .7, sector = Math.PI / 3;
        // The blades of the aperture leave a hint of six corners.
        turn = Math.abs(turn - sector * Math.round(turn / sector));
        float r = (float) (Math.hypot(x, y) * (.55 + .45 * Math.cos(turn) / .93));
        int color = InboxFinish.FIREFLY.equals(kind) ? (day ? 0x9DA508 : 0xCFF45C)
                : InboxFinish.EMBER.equals(kind) ? (day ? 0xDA5410 : 0xFF7A26) : day ? 0xA9670F : 0xFFD08A;
        mix(c, color, 0xFFFFFF, day ? 0 : .18f, 1);
        c[3] = smooth(.70f, .60f, r) * (.38f + .34f * smooth(.25f, .62f, r)) + .10f * smooth(.95f, .55f, r);
    }

    /** A cherry petal: deep at the stem, pale and translucent at the notched tip, one side rolled up. */
    private static void petal(boolean day, int variant, float x, float y, float[] c) {
        float bend = (variant - 1.5f) * .13f;
        x += bend * (y * y - .3f);
        float t = clamp((y + .9f) / 1.72f);
        float half = .64f * (float) Math.pow(Math.max(0, Math.sin(Math.PI * Math.pow(t, 1.22))), .72);
        float notch = x / (.10f + .02f * variant), tip = .84f - .24f * (float) Math.exp(-notch * notch) - .30f * x * x;
        float inside = Math.min(half - Math.abs(x), tip - y);
        float side = x / Math.max(half, .05f), roll = variant % 2 == 0 ? side : -side;
        float vein = .05f * (float) Math.cos(Math.atan2(x, y + 1.15) * 44) * (1 - t);
        float light = 1.02f - .10f * side - .26f * smooth(.30f, 1.05f, roll) + .12f * smooth(.72f, 1f, -roll) + vein;
        mix(c, day ? 0xC9497A : 0xD4628C, day ? 0xF7A9C4 : 0xFFE4EC, smooth(.02f, .62f, t), light);
        c[3] = smooth(0, .055f, inside) * (.90f + .10f * t);
    }

    /** A bubble is almost nothing in the middle. Its rim shimmers and the light sits on it twice. */
    private static void bubble(boolean day, int variant, float x, float y, float[] c) {
        float r = (float) Math.hypot(x, y) / .84f;
        double angle = Math.atan2(y, x) + variant * 1.3;
        float rim = (float) Math.pow(clamp(r), 5.5f) * smooth(1.03f, .97f, r);
        for (int k = 0; k < 3; k++) {
            float film = .5f + .5f * (float) Math.cos(angle * 1.5 + r * 5 + k * 2.1);
            float sea = (k == 0 ? (day ? .02f : .52f) : k == 1 ? (day ? .50f : .97f) : (day ? .58f : .96f));
            c[k] = sea + (film - .5f) * (day ? .34f : .42f);
        }
        float u = .8f * x + .6f * y, v = .8f * y - .6f * x;
        float shine = (float) Math.exp(-(u + .02f) * (u + .02f) / .035f - (v - .56f) * (v - .56f) / .009f);
        float back = .42f * smooth(.10f, .02f, Math.abs(r - .76f)) * (float) Math.pow(Math.max(0, -v / .84f / Math.max(r, .1f)), 6);
        float glint = clamp(shine * 1.25f + back);
        float a = .78f * rim + (r < 1 ? .055f : 0);
        for (int k = 0; k < 3; k++) c[k] = c[k] * (1 - glint) + (day ? .96f : 1f) * glint;
        c[3] = a + glint * (1 - a) * (day ? .8f : .95f);
    }

    private static void star(boolean day, int variant, float x, float y, float[] c) {
        float r = (float) Math.hypot(x, y), core = (float) Math.exp(-r * r / .008f);
        float reach = variant == 1 ? 3.4f : variant == 3 ? 5.2f : 11f;
        float ray = ray(x, y, reach) + ray(y, x, reach);
        if (variant == 3) ray += .5f * (ray((x + y) * .7f, (x - y) * .7f, 9f) + ray((x - y) * .7f, (x + y) * .7f, 9f));
        float halo = .30f * (float) Math.exp(-r * 6.5f);
        float a = core + halo + .85f * ray;
        mix(c, day ? 0xA9670F : 0xFFC46B, day ? 0x8A4E06 : 0xFFF8EA, clamp(core + .8f * ray), 1);
        c[3] = a * smooth(1, .7f, r);
    }

    /** Light along the first axis that gets thinner and weaker towards its end. */
    private static float ray(float along, float across, float reach) {
        float far = Math.abs(along), thin = .030f * (1 - .75f * Math.min(1, far));
        return (float) (Math.exp(-far * reach) * Math.exp(-across * across / (thin * thin)));
    }

    private static void firefly(boolean day, float x, float y, float[] c) {
        float r = (float) Math.hypot(x, y * 1.12f);
        float core = smooth(.155f, .055f, r), halo = .72f * (float) Math.exp(-r * 6.2f) + .20f * (float) Math.exp(-r * 2.3f);
        mix(c, day ? 0x9DA508 : 0xC9F24E, day ? 0x6F7600 : 0xFFFFE2, core, 1);
        c[3] = (core + halo) * smooth(1, .35f, r);
    }

    private static void spark(boolean day, int variant, float x, float y, float[] c) {
        double turn = variant * .8;
        float u = (float) (x * Math.cos(turn) + y * Math.sin(turn)), v = (float) (y * Math.cos(turn) - x * Math.sin(turn));
        float rough = .06f * (float) (Math.sin(u * 9 + variant) + Math.sin(v * 13 + variant * 2));
        float r = (float) Math.hypot(u * (1.35f + .25f * variant), v) + rough;
        float body = smooth(.36f, .20f, r), heat = smooth(.32f, .02f, r);
        mix(c, day ? 0xCF3A08 : 0xE0400E, day ? 0xF08A1C : 0xFFE9A8, heat, 1);
        c[3] = (body + .52f * (float) Math.exp(-Math.max(0, r - .1f) * 5.2f)) * smooth(1, .45f, (float) Math.hypot(x, y));
    }

    /** Six equal arms, folded into one, with side branches that shorten towards the tip. */
    private static void crystal(boolean day, int variant, float x, float y, float[] c) {
        float r = (float) Math.hypot(x, y);
        double sixth = Math.PI / 3, angle = Math.atan2(y, x);
        angle = Math.abs(angle - sixth * Math.round(angle / sixth));
        float u = (float) (r * Math.cos(angle)), v = (float) (r * Math.sin(angle));
        float line = u < .82f ? Math.abs(v) : 1;
        for (int i = 0; i < 3; i++) {
            float at = variant == 0 ? .26f + .20f * i : .34f + .17f * i, size = variant == 0 ? .24f - .055f * i : .13f + .04f * i;
            // A branch leaves its arm at 60 degrees.
            float along = (u - at) * .5f + v * .866f, across = Math.abs((u - at) * .866f - v * .5f);
            if (along > 0 && along < size) line = Math.min(line, across);
        }
        if (variant == 1) line = Math.min(line, Math.abs(u - .24f) + (v < .15f ? 0 : 1));
        float a = smooth(.062f, .022f, line) + .25f * smooth(.20f, .02f, line);
        mix(c, day ? 0x7FA3CF : 0xBFD8FF, day ? 0x5F88BC : 0xFFFFFF, smooth(.07f, .02f, line), 1);
        c[3] = a + .20f * (float) Math.exp(-r * 4);
    }

    private static void flake(boolean day, int variant, float x, float y, float[] c) {
        float lump = .05f * (float) (Math.sin(x * 7 + variant * 2) + Math.cos(y * 8 + variant));
        float r = (float) Math.hypot(x, y) + lump;
        mix(c, day ? 0x86A8D2 : 0xC4DAFB, day ? 0xA9C3E4 : 0xFFFFFF, clamp(.55f + .8f * (y - .3f * x)), 1);
        c[3] = smooth(.52f, .22f, r) + .22f * smooth(.95f, .2f, r);
    }

    private static void mix(float[] c, int from, int to, float amount, float light) {
        for (int k = 0; k < 3; k++) {
            int shift = 16 - 8 * k;
            float a = (from >> shift & 255) / 255f, b = (to >> shift & 255) / 255f;
            c[k] = (a + (b - a) * amount) * light;
        }
    }

    private static float clamp(float v) {
        return Math.max(0, Math.min(1, v));
    }

    private static float smooth(float from, float to, float v) {
        float t = clamp((v - from) / (to - from));
        return t * t * (3 - 2 * t);
    }
}
