package app.mapsvoice.extension.livecard;

import android.view.View;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Portrait (owner, 2026-12-27: Maps' navigation card belongs above our cards): Maps' trip card at the bottom of the screen, and
 * the buttons over it, shown further up, so that the Live cards have the bottom. Only their place on the screen is moved, after
 * Maps has laid them out and before they are drawn; Maps lays them out where it always does, and they go back there when the
 * cards close. Main thread.
 */
public final class MapsLift {
    /** What is moved: how far up it is now, and its top there (another top: Maps laid it out again, at its own place). */
    private static final Map<View, int[]> moved = new LinkedHashMap<>();

    /** Maps laid one out: it is at its own place again, even if that is just where it was shown. */
    private static final View.OnLayoutChangeListener laidOut = (v, l, t, r, b, ol, ot, or, ob) -> {
        int[] at = moved.get(v);
        if (at == null) return;
        at[0] = 0;
        at[1] = t;
    };

    private MapsLift() {
    }

    /** From now on [views] move; those no longer among them go back to their own places. */
    public static void set(List<View> views) {
        for (View v : new ArrayList<>(moved.keySet())) {
            if (views.contains(v)) continue;
            move(v, moved.get(v), 0);
            moved.remove(v);
            v.removeOnLayoutChangeListener(laidOut);
        }
        for (View v : views) {
            if (moved.containsKey(v)) continue;
            moved.put(v, new int[]{0, v.getTop()});
            v.addOnLayoutChangeListener(laidOut);
        }
    }

    /** Shows them [up] px above their own places. Before each drawing: Maps may have laid them out again. */
    public static void apply(int up) {
        for (Map.Entry<View, int[]> m : moved.entrySet()) move(m.getKey(), m.getValue(), up);
    }

    private static void move(View v, int[] at, int up) {
        int now = v.getTop() == at[1] ? at[0] : 0;
        if (now != up) v.offsetTopAndBottom(now - up);
        at[0] = up;
        at[1] = v.getTop();
    }

    /** How far up [v] is shown from its own place, by itself or with what it is in. */
    public static int of(View v) {
        int up = 0;
        for (Object at = v; at instanceof View; at = ((View) at).getParent()) {
            int[] m = moved.get(at);
            if (m != null && ((View) at).getTop() == m[1]) up += m[0];
        }
        return up;
    }
}
