package dev.mozkey.bridge;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Where the keys of Gboard's keyboard begin, under its rows of icons and candidates: geometry only,
 * no Android.
 *
 * Gboard's emoji row (a setting of its own) lies over the row of icons and pushes it down, so no
 * fixed height under the keyboard's top tells icons from keys. The first row of keys is measured,
 * and remembered as its distance from the keyboard's bottom, which the emoji row does not change:
 * while the list of candidates is open the keys are gone or have made room for it, and it lies
 * where they were.
 */
final class GlassRows {
    /** A thing Gboard takes for a key. */
    static final class Box {
        final float left, top, width, height;
        final boolean candidate;            // of the row, or the opened list, of candidates
        final boolean keytop;               // it has the shape of a key

        Box(float left, float top, float width, float height, boolean candidate, boolean keytop) {
            this.left = left;
            this.top = top;
            this.width = width;
            this.height = height;
            this.candidate = candidate;
            this.keytop = keytop;
        }
    }

    private float body = -1, width = -1;    // from the first row of keys to the bottom; not known: -1

    /** What begins above this lies on the ground: icons, and the row of candidates. */
    float edge;
    /** The top of the first row of keys, also while they are away; -1: never seen. */
    float row = -1;
    /** How many candidates lie where the keys are: the list is open. */
    int listed;

    /** Looks at [all] of the keyboard in ([left], [top], [right], [bottom]); [dp]: the density. */
    void look(List<Box> all, float left, float top, float right, float bottom, float dp) {
        float wide = right - left;
        if (Math.abs(wide - width) > 1) body = -1;  // turned, or floating now: another keyboard
        width = wide;
        float keys = first(all, top, wide, Math.min(160 * dp, (bottom - top) * .6f), dp);
        if (keys >= 0) {
            int under = 0, candidates = 0;
            float high = Float.MAX_VALUE, low = -1;
            for (Box b : all) {
                if (!b.candidate) {
                    if (b.top >= keys - 6 * dp) under++;
                } else if (b.top < bottom) {
                    candidates++;
                    high = Math.min(high, b.top);
                    low = Math.max(low, b.top);
                }
            }
            float is = bottom - keys;
            // The keys slide away under an opening list: what is measured then is not their place.
            // One row of candidates is no list, but the measure is taken from it only if it has to
            // be, or if the keys begin higher (a row of digits more).
            boolean calm = candidates == 0 || low - high <= 12 * dp && (body < 0 || is > body);
            if (under >= 8 && calm && Math.abs(is - body) > dp) body = is;
        }
        row = body < 0 ? -1 : bottom - body;
        edge = row < 0 ? top + 34 * dp : row - 6 * dp;
        listed = 0;
        // By their middles: the list's second row may begin a little above the keys' place.
        for (Box b : all) if (b.candidate && b.top + b.height / 2 >= edge && b.top < bottom) listed++;
    }

    /** The top of the highest row that looks like keys, at most [deep] under [top]; -1: none. */
    private static float first(List<Box> all, float top, float wide, float deep, float dp) {
        List<Box> in = new ArrayList<>();
        for (Box b : all) if (!b.candidate && b.top >= top - 2 * dp && b.top <= top + deep) in.add(b);
        in.sort((a, b) -> Float.compare(a.top, b.top));
        float found = -1;
        for (int i = 0; i < in.size(); ) {
            int to = i;
            float sum = 0;
            boolean shaped = false;
            while (to < in.size() && in.get(to).top - in.get(i).top <= 12 * dp) {
                sum += in.get(to).width;
                shaped |= in.get(to).keytop;
                to++;
            }
            if (to - i >= 3 && sum >= wide * .5f) {
                float[] tops = new float[to - i];
                for (int k = i; k < to; k++) tops[k - i] = in.get(k).top;
                Arrays.sort(tops);
                float at = tops[tops.length / 2];  // a key pulled by the finger does not count
                if (shaped) return at;
                if (found < 0) found = at;         // a row of many icons, if there is one with shapes below
            }
            i = to;
        }
        return found;
    }
}
