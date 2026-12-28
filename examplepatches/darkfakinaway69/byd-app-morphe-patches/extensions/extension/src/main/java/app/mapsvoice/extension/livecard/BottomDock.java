package app.mapsvoice.extension.livecard;

import java.util.ArrayList;
import java.util.List;

/**
 * Portrait (owner, 2026-12-26: the cards looked bad there): where the open Live cards go at the bottom of Maps' screen.
 * Only the sums, without anything of Android's, so they can be tried on a computer: every place it gives is clear of
 * everything it was told about. Pixels, on Maps' screen; a rectangle is {left, top, right, bottom}.
 */
public final class BottomDock {
    private BottomDock() {
    }

    /**
     * The lowest place for cards [height] tall and at least [least] wide, [edge] from the screen's edges and [gap] from
     * everything in [taken] (Maps' panels, lists and buttons): beside what is there if that leaves them wide enough,
     * else above it. Never higher than [highest]. {left, top, width}, or null when they fit nowhere.
     */
    public static int[] place(int screenW, int screenH, int edge, int gap, int highest, int height, int least,
                              List<int[]> taken) {
        if (height <= 0 || least <= 0) return null;
        List<Integer> bottoms = new ArrayList<>();
        bottoms.add(screenH - edge);
        for (int[] t : taken) if (t[1] - gap < screenH - edge) bottoms.add(t[1] - gap);
        bottoms.sort((a, b) -> Integer.compare(b, a));   // the lowest first
        for (int bottom : bottoms) {
            int top = bottom - height;
            if (top < highest) return null;              // the rest are higher still
            int[] free = widest(edge, screenW - edge, top - gap, bottom + gap, gap, taken);
            if (free[1] - free[0] >= least) return new int[]{free[0], top, free[1] - free[0]};
        }
        return null;
    }

    /** {left, right} of the widest part of [from]..[to] that nothing in [taken] reaches between [top] and [bottom]. */
    private static int[] widest(int from, int to, int top, int bottom, int gap, List<int[]> taken) {
        List<int[]> across = new ArrayList<>();
        for (int[] t : taken) if (t[1] < bottom && t[3] > top && t[2] > t[0] && t[3] > t[1]) across.add(t);
        across.sort((a, b) -> Integer.compare(a[0], b[0]));
        int bestL = from, bestR = from, at = from;
        for (int[] t : across) {
            int end = Math.min(to, t[0] - gap);
            if (end - at > bestR - bestL) {
                bestL = at;
                bestR = end;
            }
            at = Math.max(at, t[2] + gap);
        }
        if (to - at > bestR - bestL) {
            bestL = at;
            bestR = to;
        }
        return new int[]{bestL, bestR};
    }

    /** Everything in [now] lies within something in [taken]. */
    public static boolean within(List<int[]> now, List<int[]> taken) {
        for (int[] n : now) {
            boolean in = false;
            for (int[] t : taken) in |= n[0] >= t[0] - 1 && n[1] >= t[1] - 1 && n[2] <= t[2] + 1 && n[3] <= t[3] + 1;
            if (!in) return false;
        }
        return true;
    }

    /** The same places, or less than 2 px apart (Maps' panels settle on fractions). */
    public static boolean same(List<int[]> a, List<int[]> b) {
        if (a == null || b == null) return a == b;
        if (a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++) {
            for (int side = 0; side < 4; side++) if (Math.abs(a.get(i)[side] - b.get(i)[side]) >= 2) return false;
        }
        return true;
    }
}
