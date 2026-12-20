/*
 * Ported from southstar21-patches (https://github.com/southstar21dev/southstar21-patches)
 * for Melo. See the included NOTICE and LICENSES/AndroidLiquidGlass-Apache-2.0.txt files.
 */
package app.morphe.extension.instagram.patches.navigation.liquidglass;

import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

/**
 * A view Instagram pins to the bottom corner of a page, kept above the glass bar. With content
 * behind the bar, pages reach down to the bottom of the screen, and so does what they pin there:
 * the DM inbox's Instants stack ended up half under the bar and its blur. Its wrapper's bottom
 * margin is raised just enough to clear them, and given back when the bar isn't shown.
 */
final class FloatingAboveBar {
    /** Passed as the limit when there is no bar to keep clear of. */
    static final int NO_LIMIT = Integer.MIN_VALUE;
    private static final long LOOKUP_MS = 500;
    /** How long after a tab switch it's looked for on every frame. */
    private static final long EAGER_LOOKUP_MS = 1500;
    /** Tracks [baseMargin, appliedMargin] per wrapper so re-attaches never mistake our lift for Instagram's margin. */
    private static final WeakHashMap<View, int[]> WRAPPER_MARGINS = new WeakHashMap<>();

    private final View root;
    private final int id;
    private final int[] location = new int[2];
    private WeakReference<View> found;
    private long lookedUpAt;
    private long eagerUntil;

    /** @param id the pinned view; its parent, a bottom aligned child of the page, is what moves */
    FloatingAboveBar(View root, int id) {
        this.root = root;
        this.id = id;
    }

    /**
     * Keeps the pinned view's bottom at or above {@code limitY} (window coordinates).
     *
     * @return whether the layout changed, so the frame about to be drawn is stale
     */
    boolean enforce(int limitY) {
        View wrapper = wrapper();
        if (wrapper == null) return false;
        View parent = (View) wrapper.getParent();
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) wrapper.getLayoutParams();
        int[] state = WRAPPER_MARGINS.get(wrapper);
        if (state == null) {
            state = new int[]{lp.bottomMargin, Integer.MIN_VALUE};
            WRAPPER_MARGINS.put(wrapper, state);
        } else if (lp.bottomMargin != state[1]) {
            // A margin we didn't set is Instagram's own: lift from there.
            state[0] = lp.bottomMargin;
        }
        int baseMargin = state[0];
        int lift = 0;
        if (limitY != NO_LIMIT) {
            // Not while hidden or while the wrapper or its container still has a pending layout pass.
            if (!wrapper.isShown() || wrapper.isLayoutRequested() || parent.isLayoutRequested()) {
                return false;
            }
            // Layout positions, so the bar shrinking and the wrapper's own animations don't
            // move it: where its bottom would be without our lift.
            parent.getLocationInWindow(location);
            int bottom = location[1] + wrapper.getBottom() + (lp.bottomMargin - baseMargin);
            lift = Math.max(0, bottom - limitY);
        }
        int margin = baseMargin + lift;
        state[1] = margin;
        if (lp.bottomMargin == margin) return false;
        lp.bottomMargin = margin;
        wrapper.setLayoutParams(lp);
        return true;
    }

    /**
     * A new page is coming in: look for the pinned view on every frame for a while. Found up to
     * a lookup interval late, a page's new Instants stack showed under the bar for a moment
     * before jumping up above it.
     */
    void lookSoon() {
        eagerUntil = SystemClock.uptimeMillis() + EAGER_LOOKUP_MS;
    }

    /** The pinned view's wrapper, when it is a bottom aligned child of a FrameLayout page. */
    private View wrapper() {
        View view = found != null ? found.get() : null;
        if (view == null || !view.isAttachedToWindow()) {
            long now = SystemClock.uptimeMillis();
            if (id == 0 || (now - lookedUpAt < LOOKUP_MS && now > eagerUntil)) return null;
            lookedUpAt = now;
            view = root.findViewById(id);
            found = view != null ? new WeakReference<>(view) : null;
            if (view == null) return null;
        }
        if (!(view.getParent() instanceof View)) return null;
        View wrapper = (View) view.getParent();
        if (!(wrapper.getParent() instanceof FrameLayout)
                || !(wrapper.getLayoutParams() instanceof FrameLayout.LayoutParams)) {
            return null;
        }
        int gravity = ((FrameLayout.LayoutParams) wrapper.getLayoutParams()).gravity;
        if (gravity == FrameLayout.LayoutParams.UNSPECIFIED_GRAVITY
                || (gravity & Gravity.VERTICAL_GRAVITY_MASK) != Gravity.BOTTOM) {
            return null;
        }
        return wrapper;
    }
}
