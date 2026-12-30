package app.southstar21.extension.instagram.liquidglass;

import app.southstar21.extension.shared.liquidglass.JellyFeel;

/**
 * The share menu and the comments in Jelly mode. Instagram moves the sheet: up in a few frames,
 * stopping dead at full speed. This starts with it but keeps its own time from there: the top edge
 * is domed on the way up, and the glass with all that's on it lands softly a moment after
 * Instagram's sheet and flattens. On the way out it gets rounder by how far down it is, which a
 * finger can do too.
 */
final class SheetRise {
    /** How long the dome takes to come up, seconds. */
    private static final float DOMES = 0.07f;

    private final float dp;
    /** It was below the screen, so the next time it's seen it comes up. */
    private boolean below;
    private boolean opening;
    /** Seconds since it came up from below, since it stopped (less than 0 before that), and it held still. */
    private float age, landed, still;
    private float last = Float.NaN, rest = Float.NaN;
    private float trail, bulge, shut;

    /** @param below whether the sheet was still below the screen a moment ago */
    SheetRise(float dp, boolean below) {
        this.dp = dp;
        this.below = below;
    }

    /**
     * The motion of a page Instagram has just replaced with another one in the same sheet, for that
     * one to go on with: null after a longer break, where the sheet was seen without it already.
     */
    static SheetRise goingOn(SheetRise before, long agoMs) {
        return agoMs < 60 ? before : null;
    }

    /**
     * @param top    where the sheet's top edge is, px down the window
     * @param height the window's height, px
     */
    void step(float dt, float top, float height) {
        if (top >= height - 1f) {
            stop();
            below = true;
            last = height;
            return;
        }
        if (below) {
            below = false;
            opening = true;
            age = still = 0f;
            landed = -1f;
            last = height;
            rest = Float.NaN;
        }
        float up = Float.isNaN(last) ? 0f : last - top;
        last = top;
        still = Math.abs(up) < 1f ? still + dt : 0f;
        if (opening) {
            age += dt;
            if (landed >= 0f) landed += dt;
            // Once it's fully domed, however few frames the sheet took.
            else if (still > 0.02f && age >= DOMES || age > 0.5f) {
                landed = 0f;
                rest = top;
            }
            if (landed < 0f && up > 0f) trail = Math.min(JellyFeel.Sheet.BEHIND * dp, trail + up);
            bulge = smooth(age / DOMES) * (landed < 0f ? 1f : settling(landed));
            if (landed >= JellyFeel.Sheet.SETTLES) {
                opening = false;
                bulge = 0f;
            }
        }
        trail *= (float) Math.exp(-dt / JellyFeel.Sheet.LANDING);
        if (trail < 0.1f) trail = 0f;
        // Held still somewhere else for long enough, that's its place now.
        if (still > 0.4f) rest = top;
        float out = 0f;
        if (!Float.isNaN(rest)) {
            // A keyboard going away moves it down too, no further than this.
            float from = Math.max(rest, height * 0.4f) + height * 0.02f;
            out = smooth((top - from) / (height * 0.16f));
        }
        float most = dt / 0.05f;
        shut += Math.max(-most, Math.min(most, out - shut));
    }

    /** From 1 to 0 on a soft spring that goes past it once, in {@link JellyFeel.Sheet#SETTLES}. */
    private static float settling(float t) {
        float u = Math.min(1f, t / JellyFeel.Sheet.SETTLES);
        float swing = (float) (Math.cos(13.9f * t) + 0.577f * Math.sin(13.9f * t));
        return (float) Math.exp(-8f * t) * swing * (1f - u * u * u * u);
    }

    private static float smooth(float u) {
        float t = Math.max(0f, Math.min(1f, u));
        return t * t * (3f - 2f * t);
    }

    boolean atRest() {
        return !opening && trail == 0f && shut == 0f;
    }

    void stop() {
        opening = false;
        trail = bulge = shut = 0f;
    }

    /** How far the glass is below where Instagram has the sheet, px. */
    float behind() {
        return trail;
    }

    /** How far what's on it is, px: a little further while the edge above it is domed. */
    float contentBehind() {
        return trail + Math.max(0f, bulge) * JellyFeel.Sheet.LAG * dp;
    }

    /** How much lower the top edge is at its sides, px. */
    float sides() {
        return Math.max(0f, Math.max(bulge, shut)) * JellyFeel.Sheet.DOME * dp;
    }

    /** How much rounder its corners are, px. */
    float rounder() {
        return Math.max(0f, Math.max(bulge, shut)) * JellyFeel.Sheet.ROUNDER * dp;
    }

    /** How far the middle of its edge hangs down, px. */
    float dip() {
        return Math.max(0f, -bulge) * JellyFeel.Sheet.DIP * dp;
    }

    /** What a quarter circle's curve takes of its radius to its two control points. */
    private static final float ROUND = 0.5522848f;

    /**
     * The sheet's top edge, {@code in} px inside its outline: highest in the middle and never above
     * the sheet's own top, so nothing of it is cut off. At rest it's the plain edge exactly, a
     * quarter circle of {@code corner} px at each side, so nothing jumps as the plain one takes over.
     *
     * @param out x and y of the left corner's lower end, its two control points and its upper end,
     *            then of the middle's control point. The right side mirrors the left.
     */
    void edge(float[] out, float w, float corner, float in) {
        float mid = w / 2f, r = Math.max(0f, Math.min(mid, corner + rounder()) - in);
        // A curve across the sheet, by how much lower it is at the sides than in the middle, and
        // how steep it is where the corners take over: they go on from it without a break.
        float x = in + r, inner = (mid - x) / mid, lower = sides() - dip();
        float steep = 2f * lower * inner / mid;
        float shoulder = behind() + in + Math.max(0f, lower * inner * inner);
        float low = shoulder + steep * r + r;
        out[0] = in;
        out[1] = low;
        out[2] = in;
        out[3] = low - ROUND * r;
        out[4] = x - ROUND * r;
        out[5] = shoulder + steep * ROUND * r;
        out[6] = x;
        out[7] = shoulder;
        out[8] = mid;
        out[9] = shoulder - steep * (mid - x);
    }
}
