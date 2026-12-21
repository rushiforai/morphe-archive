package app.southstar21.extension.instagram.look;

import android.graphics.Bitmap;
import android.graphics.Color;
import app.southstar21.extension.shared.settings.ColorMath;

/**
 * A soft light around a rectangle, in the colors of the 16 points {@link PostGlow#sample} read from
 * a picture. Each texel takes the color of the picture's point nearest to it (the 4x4 colors
 * stretched smoothly over the rectangle) and fades with its distance from the rectangle. Reels and
 * chats draw it stretched over its area; the texture is small, so it is built once, kept and
 * filled again in place when it has to change.
 * Main thread only.
 */
final class GlowHalo {
    private GlowHalo() {
    }

    private static final int GRID = PostGlow.GRID;
    private static final int MAX_W = 96;
    private static final int MAX_H = 192;
    /** A capped color ends this close under its cap, as a part of it. */
    private static final float CLOSE = 0.002f;
    // Scratch, main thread only.
    private static final int[] SATURATED = new int[GRID * GRID];
    private static int[] texels = new int[MAX_W * MAX_H];

    /**
     * @param colors the 16 sampled colors, row by row
     * @param l the lit rectangle (the picture) inside the area, [r] and [b] its right and bottom
     * @param areaW the area the texture is drawn over, in px
     * @param step the size of one texel in px, at least; the texture never goes past 96 by 192
     * @param reach how far the light fades out from the rectangle, in px
     * @param peak alpha next to the rectangle, 0 to 1
     * @param tail alpha beyond the reach as a part of the peak (0: the light ends there)
     * @param cap the most luminance a color may have (text drawn over the light stays readable)
     * @param reuse a texture of an earlier call, filled again when it has the size needed, or null
     */
    static Bitmap make(int[] colors, float l, float t, float r, float b, int areaW, int areaH, float step,
                       float reach, float peak, float tail, float cap, Bitmap reuse) {
        return make(colors, l, t, r, b, areaW, areaH, step, reach, reach, reach, reach, peak, tail, cap, reuse);
    }

    /** As above, with a reach of its own on each side (left, top, right, bottom); 0 lights no side. */
    static Bitmap make(int[] colors, float l, float t, float r, float b, int areaW, int areaH, float step,
                       float reachL, float reachT, float reachR, float reachB, float peak, float tail, float cap,
                       Bitmap reuse) {
        int tw = Math.max(2, Math.min(MAX_W, (int) Math.ceil(areaW / step)));
        int th = Math.max(2, Math.min(MAX_H, (int) Math.ceil(areaH / step)));
        for (int i = 0; i < SATURATED.length; i++) SATURATED[i] = PostGlow.saturate(colors[i]);
        float w = Math.max(1, r - l), h = Math.max(1, b - t);
        for (int j = 0; j < th; j++) {
            keep = 1;
            float y = (j + 0.5f) / th * areaH;
            // How far out of the rectangle, as a part of that side's reach.
            float ny = y < t ? part(t - y, reachT) : y > b ? part(y - b, reachB) : 0;
            float v = Math.max(0, Math.min(1, (y - t) / h));
            for (int i = 0; i < tw; i++) {
                float x = (i + 0.5f) / tw * areaW;
                float nx = x < l ? part(l - x, reachL) : x > r ? part(x - r, reachR) : 0;
                float u = Math.max(0, Math.min(1, (x - l) / w));
                float dist = (float) Math.sqrt(nx * nx + ny * ny);
                float a = dist <= 0 ? peak : peak * (1 - (1 - tail) * smooth(dist));
                texels[j * tw + i] = (Math.round(Math.max(0, Math.min(1, a)) * 255) << 24) | capped(color(u, v), cap);
            }
        }
        Bitmap bm = reuse != null && !reuse.isRecycled() && reuse.isMutable() && reuse.getWidth() == tw
                && reuse.getHeight() == th ? reuse : Bitmap.createBitmap(tw, th, Bitmap.Config.ARGB_8888);
        bm.setPixels(texels, 0, tw, 0, 0, tw, th);
        return bm;
    }

    /** [d] px out of a side with [reach]: past the reach (and on a side with none) the light is gone. */
    private static float part(float d, float reach) {
        return reach <= 0 ? 1 : d / reach;
    }

    /** The saturated 4x4 colors at (u, v) of the rectangle, smoothly stretched, as opaque RGB. */
    private static int color(float u, float v) {
        float fx = Math.max(0, Math.min(GRID - 1, u * GRID - 0.5f));
        float fy = Math.max(0, Math.min(GRID - 1, v * GRID - 0.5f));
        int x0 = Math.min(GRID - 2, (int) fx), y0 = Math.min(GRID - 2, (int) fy);
        float tx = smooth(fx - x0), ty = smooth(fy - y0);
        int a = SATURATED[y0 * GRID + x0], b = SATURATED[y0 * GRID + x0 + 1];
        int c = SATURATED[(y0 + 1) * GRID + x0], d = SATURATED[(y0 + 1) * GRID + x0 + 1];
        int r = ColorMath.mixInt(ColorMath.mixInt(Color.red(a), Color.red(b), tx), ColorMath.mixInt(Color.red(c), Color.red(d), tx), ty);
        int g = ColorMath.mixInt(ColorMath.mixInt(Color.green(a), Color.green(b), tx), ColorMath.mixInt(Color.green(c), Color.green(d), tx), ty);
        int bl = ColorMath.mixInt(ColorMath.mixInt(Color.blue(a), Color.blue(b), tx), ColorMath.mixInt(Color.blue(c), Color.blue(d), tx), ty);
        return (r << 16) | (g << 8) | bl;
    }

    /** What the last capped color kept of itself: the next one along the row starts from there. */
    private static float keep;
    private static float grade;

    /**
     * [rgb] darkened, keeping its hue, just enough that its luminance is at most [cap]. The alpha
     * is left alone, so this is smooth across the texture like the colors are.
     */
    private static int capped(int rgb, float cap) {
        int r = (rgb >> 16) & 0xFF, g = (rgb >> 8) & 0xFF, b = rgb & 0xFF;
        if (lum(r, g, b, 1) <= cap) return rgb;
        // Newton steps on the luminance toward a hair under the cap, from the texel before's answer.
        // The luminance only curves up as the color brightens, so a step from below lands above
        // the aim and the steps from there come down to it without passing it.
        float aim = cap * (1 - CLOSE);
        float s = keep < 1 ? keep : 1, best = 0;
        for (int i = 0; i < 12; i++) {
            float l = lum(r, g, b, s);
            if (l <= cap) {
                best = Math.max(best, s);
                if (l >= aim) break;
            }
            if (!(grade > 0)) break;
            s = Math.max(0, Math.min(1, s - (l - aim) / grade));
        }
        s = best;
        keep = s;
        // Rounding down only darkens.
        return ((int) (r * s) << 16) | ((int) (g * s) << 8) | (int) (b * s);
    }

    /** The luminance of the color scaled by [s], and its rate of change with [s] into {@link #grade}. */
    private static float lum(int r, int g, int b, float s) {
        float vr = r * s, vg = g * s, vb = b * s;
        int ir = Math.min(254, (int) vr), ig = Math.min(254, (int) vg), ib = Math.min(254, (int) vb);
        float[] lin = PostGlow.LINEAR;
        float dr = lin[ir + 1] - lin[ir], dg = lin[ig + 1] - lin[ig], db = lin[ib + 1] - lin[ib];
        grade = 0.2126f * dr * r + 0.7152f * dg * g + 0.0722f * db * b;
        return 0.2126f * (lin[ir] + dr * (vr - ir)) + 0.7152f * (lin[ig] + dg * (vg - ig))
                + 0.0722f * (lin[ib] + db * (vb - ib));
    }

    private static float smooth(float x) {
        float t = Math.max(0, Math.min(1, x));
        return t * t * (3 - 2 * t);
    }
}
