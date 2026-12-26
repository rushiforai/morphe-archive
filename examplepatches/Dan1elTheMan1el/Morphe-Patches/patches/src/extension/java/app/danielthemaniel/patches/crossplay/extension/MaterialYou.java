package app.danielthemaniel.patches.crossplay.extension;

import android.content.Context;
import android.content.res.Resources;

/**
 * Material You (dark) recolor for Crossplay (NYT Games).
 *
 * Every app colour is built through the sRGB Color(long)/Color(int) builders jpd.g/jpd.e; the
 * patch routes each one's raw 0xAARRGGBB through mapInt() here, so this one class recolors the
 * whole palette.
 *
 * Transform: remap each colour onto the device's Android 12+ dynamic (Monet) ramps — neutrals
 * onto system_neutral1, chromatic colours onto system_accent1/2/3 by hue — at INVERTED
 * lightness, so the app's light palette becomes a dark theme tinted to the wallpaper. If the
 * dynamic palette can't be resolved, it falls back to a plain hue-preserving lightness
 * inversion (still a correct dark theme), so it can never break.
 *
 * Palette resolution is LAZY and Context-free-safe: on the first call it grabs the current
 * Application (via ActivityThread, reflectively) for its wallpaper-themed Resources, falling
 * back to Resources.getSystem(). Both are available before any app colour is built, so there
 * is no onCreate-timing hole (an earlier Context-cached version left early colours un-tinted).
 *
 * IDEMPOTENT via a low-bit marker. jpd.g is Compose's shared Color(long) constructor, so a
 * colour can pass through it more than once; a plain inversion is an involution and reverts on
 * an even number of passes (this left whole screens light until re-navigated). Every output is
 * stamped with a signature in the low 2 bits of R,G,B (<=3/255, imperceptible); a colour that
 * already carries it is returned unchanged, so each colour is processed exactly once no matter
 * how many passes. Cost: ~1/64 of colours carry the signature by chance and are left as-is.
 *
 * Fully defensive: any failure returns the colour unchanged, so it can never crash the app.
 */
public final class MaterialYou {

    private MaterialYou() {}

    // "already processed" signature in the low 2 bits of each of R,G,B.
    private static final int MARK_MASK  = 0x00030303;
    private static final int MARK_VALUE = 0x00010203;

    // Below this chroma (max-min of R,G,B, 0..255) a colour is a neutral/surface and goes to
    // the wallpaper neutral ramp; at or above it, it's an accent and goes to an accent ramp.
    private static final int NEUTRAL_CHROMA = 28;

    private static final String[] TONES = {
        "0", "10", "50", "100", "200", "300", "400", "500", "600", "700", "800", "900", "1000"
    };

    private static volatile boolean ready = false;
    private static int[] n1, a1, a2, a3;        // ramp colours (ARGB), light -> dark
    private static double[] n1L, a1L, a2L, a3L;  // their measured lightness [0..1]

    public static long map(long argb) {
        return ((long) mapInt((int) argb)) & 0xffffffffL;
    }

    public static int mapInt(int argb) {
        try {
            if ((argb & MARK_MASK) == MARK_VALUE) return argb; // already processed
            ensureReady();

            int a = (argb >>> 24) & 0xff;
            double r = ((argb >>> 16) & 0xff) / 255.0;
            double g = ((argb >>> 8) & 0xff) / 255.0;
            double b = (argb & 0xff) / 255.0;
            double max = Math.max(r, Math.max(g, b));
            double min = Math.min(r, Math.min(g, b));
            double l = (max + min) / 2.0;
            double delta = max - min;
            double targetL = 1.0 - l; // invert lightness -> dark
            int chroma = (int) Math.round(delta * 255.0);

            int ro, go, bo;
            if (ready) {
                int[] ramp;
                double[] rampL;
                if (chroma < NEUTRAL_CHROMA) {
                    ramp = n1; rampL = n1L;
                } else {
                    double h = hue(r, g, b, max, min, delta);
                    if (h < 60 || h >= 300) { ramp = a1; rampL = a1L; }   // red/orange/magenta
                    else if (h < 180)       { ramp = a3; rampL = a3L; }   // yellow/green/teal
                    else                    { ramp = a2; rampL = a2L; }   // cyan/blue/violet
                }
                int best = 0; double bd = 2.0;
                for (int i = 0; i < ramp.length; i++) {
                    double d = Math.abs(rampL[i] - targetL);
                    if (d < bd) { bd = d; best = i; }
                }
                int rc = ramp[best];
                ro = (rc >>> 16) & 0xff; go = (rc >>> 8) & 0xff; bo = rc & 0xff;
            } else {
                // Fallback: plain hue/saturation-preserving lightness inversion.
                double s = 0.0, h = 0.0;
                if (delta > 1e-6) {
                    s = delta / (1.0 - Math.abs(2.0 * l - 1.0));
                    h = hue(r, g, b, max, min, delta);
                }
                double c = (1.0 - Math.abs(2.0 * targetL - 1.0)) * s;
                double x = c * (1.0 - Math.abs((h / 60.0) % 2.0 - 1.0));
                double mm = targetL - c / 2.0;
                double r2, g2, b2;
                if (h < 60)       { r2 = c; g2 = x; b2 = 0; }
                else if (h < 120) { r2 = x; g2 = c; b2 = 0; }
                else if (h < 180) { r2 = 0; g2 = c; b2 = x; }
                else if (h < 240) { r2 = 0; g2 = x; b2 = c; }
                else if (h < 300) { r2 = x; g2 = 0; b2 = c; }
                else              { r2 = c; g2 = 0; b2 = x; }
                ro = clamp((int) Math.round((r2 + mm) * 255.0));
                go = clamp((int) Math.round((g2 + mm) * 255.0));
                bo = clamp((int) Math.round((b2 + mm) * 255.0));
            }

            // stamp the "already processed" signature
            ro = (ro & 0xFC) | 0x01;
            go = (go & 0xFC) | 0x02;
            bo = (bo & 0xFC) | 0x03;
            return (a << 24) | (ro << 16) | (go << 8) | bo;
        } catch (Throwable t) {
            return argb;
        }
    }

    private static void ensureReady() {
        if (ready) return;
        synchronized (MaterialYou.class) {
            if (ready) return;
            try {
                Resources res = null;
                try {
                    Object app = Class.forName("android.app.ActivityThread")
                        .getMethod("currentApplication").invoke(null);
                    if (app instanceof Context) res = ((Context) app).getResources();
                } catch (Throwable ignore) { /* fall back below */ }
                if (res == null) res = Resources.getSystem();

                int n = TONES.length;
                n1 = new int[n]; a1 = new int[n]; a2 = new int[n]; a3 = new int[n];
                n1L = new double[n]; a1L = new double[n]; a2L = new double[n]; a3L = new double[n];
                boolean ok =
                    load(res, "system_neutral1_", n1, n1L)
                    & load(res, "system_accent1_", a1, a1L)
                    & load(res, "system_accent2_", a2, a2L)
                    & load(res, "system_accent3_", a3, a3L);
                ready = ok;
            } catch (Throwable t) {
                ready = false;
            }
        }
    }

    private static boolean load(Resources res, String prefix, int[] out, double[] outL) {
        boolean any = false;
        for (int i = 0; i < TONES.length; i++) {
            int id = res.getIdentifier(prefix + TONES[i], "color", "android");
            int c = (id != 0) ? res.getColor(id, null) : 0;
            out[i] = c;
            outL[i] = lightness(c);
            if ((c & 0xff000000) != 0) any = true;
        }
        return any;
    }

    private static double lightness(int argb) {
        double r = ((argb >>> 16) & 0xff) / 255.0;
        double g = ((argb >>> 8) & 0xff) / 255.0;
        double b = (argb & 0xff) / 255.0;
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    private static double hue(double r, double g, double b, double max, double min, double delta) {
        if (delta <= 1e-6) return 0.0;
        double h;
        if (max == r)      h = ((g - b) / delta) % 6.0;
        else if (max == g) h = (b - r) / delta + 2.0;
        else               h = (r - g) / delta + 4.0;
        h *= 60.0;
        if (h < 0) h += 360.0;
        return h;
    }

    private static int clamp(int v) {
        return v < 0 ? 0 : (v > 255 ? 255 : v);
    }
}
