package app.southstar21.extension.shared.bar;

import android.animation.LayoutTransition;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Animatable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.widget.EdgeEffect;

import app.southstar21.extension.shared.liquidglass.Siblings;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.WeakHashMap;

/**
 * Tells whether anything drawn in one part of a view tree changed since its last frame, from the
 * views' dirty flags. A glass records what's behind it again only when that part changed, instead
 * of on every frame something elsewhere on the page redraws: a video playing further up the
 * page redraws the window at the video's frame rate, and the blurs and the bar's glass were
 * recorded and rendered again on each of those frames for nothing.
 * <p>
 * Only dirty branches are walked. A dirty view with no dirty children changed as a whole. A dirty
 * group whose children moved, came, went or changed their alpha or transform since it was last
 * looked at (a list scrolling, a view sliding) changed as a whole too. Otherwise its dirty children
 * changed, and the group itself may have redrawn as well: a dirty flag doesn't say which. Where it
 * may have (it draws something of its own: drawables it hosts, a list's overscroll stretch, a
 * running drawable or layout transition), it counts as changed as a whole. A plain container only
 * changes through its children. Anything still missed is caught by counting a page that keeps
 * redrawing as changed once every {@link #STALE_MS}.
 */
final class ChangeWatch {
    private static final int MAX_DEPTH = 48;
    /** Longest a dirty page goes without counting as changed. */
    private static final long STALE_MS = 1000;

    /** Per group looked into: its children's layout and transforms when it was last looked at. */
    private final WeakHashMap<View, long[]> states = new WeakHashMap<>();
    private final RectF[] regions = new RectF[MAX_DEPTH + 1];
    private final Matrix inverse = new Matrix();
    private final Rect clip = new Rect();
    private long changedAt;
    private int surfaces = -1;

    ChangeWatch() {
        for (int i = 0; i < regions.length; i++) regions[i] = new RectF();
    }

    /** Counts this frame as a change (forced redraws), which also restarts the stale timer. */
    void markChanged() {
        changedAt = SystemClock.uptimeMillis();
    }

    /**
     * Whether something {@code group}'s children {@code from} to {@code to} (exclusive) draw
     * inside {@code region}, in {@code group}'s coordinates, changed since the last frame. Our own
     * views ({@link EdgeBlurView}s) and {@code skip} are left out: they ask for their own frames.
     */
    boolean changed(ViewGroup group, int from, int to, RectF region, View skip) {
        boolean dirty = false;
        boolean changed = groupMoved(group, from, to);
        // A video that starts or stops anywhere on the page (see Siblings).
        int videos = Siblings.surfaceChanges(group);
        if (videos != surfaces) changed = true;
        surfaces = videos;
        for (int i = from; i < to && !changed; i++) {
            View child = group.getChildAt(i);
            if (child == skip || child instanceof EdgeBlurView || !child.isDirty()) continue;
            dirty = true;
            changed = visit(child, group, region, 0);
        }
        long now = SystemClock.uptimeMillis();
        if (!changed && dirty && now - changedAt >= STALE_MS) changed = true;
        if (changed) changedAt = now;
        return changed;
    }

    /** {@code region} is in {@code parent}'s coordinates. */
    private boolean visit(View v, ViewGroup parent, RectF region, int depth) {
        if (v.getVisibility() != View.VISIBLE) return false;
        if (depth >= MAX_DEPTH) return true;
        RectF local = regions[depth];
        local.set(region);
        local.offset(parent.getScrollX() - v.getLeft(), parent.getScrollY() - v.getTop());
        Matrix matrix = v.getMatrix();
        if (!matrix.isIdentity()) {
            // Scaled, rotated or slid: back through its transform.
            if (!matrix.invert(inverse)) return true;
            inverse.mapRect(local);
        }
        if (!(v instanceof ViewGroup)) return touches(v, local);
        ViewGroup g = (ViewGroup) v;
        int n = g.getChildCount();
        boolean moved = groupMoved(g, 0, n);
        boolean dirtyChild = false;
        if (!moved) {
            for (int i = 0; i < n; i++) {
                View child = g.getChildAt(i);
                if (!child.isDirty()) continue;
                dirtyChild = true;
                if (visit(child, g, local, depth + 1)) return true;
            }
        }
        // Redrawn as a whole (or its children moved): whatever it covers changed. Content it lets
        // spill past its bounds may be anywhere.
        if (moved || !dirtyChild) return !g.getClipChildren() || touches(g, local);
        return mayHaveRedrawn(g) && touches(g, local);
    }

    private static boolean touches(View v, RectF local) {
        return local.intersects(0, 0, v.getWidth(), v.getHeight());
    }

    /** Whether {@code g}'s children in [from, to) moved, came, went or changed since last time. */
    private boolean groupMoved(ViewGroup g, int from, int to) {
        long state = 17L * (to - from) + g.getScrollX() * 31L + g.getScrollY();
        boolean animating = false;
        for (int i = from; i < to; i++) {
            View c = g.getChildAt(i);
            state = state * 31 + System.identityHashCode(c);
            state = state * 31 + c.getVisibility();
            state = state * 31 + c.getLeft();
            state = state * 31 + c.getTop();
            state = state * 31 + c.getRight();
            state = state * 31 + c.getBottom();
            state = state * 31 + Float.floatToIntBits(c.getTranslationX());
            state = state * 31 + Float.floatToIntBits(c.getTranslationY());
            state = state * 31 + Float.floatToIntBits(c.getZ());
            state = state * 31 + Float.floatToIntBits(c.getAlpha());
            state = state * 31 + Float.floatToIntBits(c.getScaleX());
            state = state * 31 + Float.floatToIntBits(c.getScaleY());
            state = state * 31 + Float.floatToIntBits(c.getRotation());
            state = state * 31 + Float.floatToIntBits(c.getRotationX());
            state = state * 31 + Float.floatToIntBits(c.getRotationY());
            state = state * 31 + Float.floatToIntBits(c.getPivotX());
            state = state * 31 + Float.floatToIntBits(c.getPivotY());
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                state = state * 31 + Float.floatToIntBits(c.getTransitionAlpha());
            }
            if (c.getClipBounds(clip)) state = state * 31 + clip.hashCode();
            // A view animation moves it in its parent's drawing, with none of the above changing.
            Animation a = c.getAnimation();
            if (a != null && !a.hasEnded()) animating = true;
        }
        long[] last = states.get(g);
        if (last == null) {
            states.put(g, new long[]{state});
            return true;
        }
        boolean same = last[0] == state;
        last[0] = state;
        return animating || !same;
    }

    /**
     * Whether a dirty group with dirty children may have redrawn something of its own too. Its
     * dirty flag doesn't tell an invalidation of its own from one of its children's.
     */
    private static boolean mayHaveRedrawn(ViewGroup g) {
        // Children fading in or out, some of them no longer among its children.
        LayoutTransition transition = g.getLayoutTransition();
        if (transition != null && transition.isRunning()) return true;
        if (g.willNotDraw()) return false;
        if (mayAnimate(g.getBackground()) || mayAnimate(g.getForeground())) return true;
        Kind kind = kind(g.getClass());
        if (kind.edges != null) return stretching(g, kind.edges);
        return kind.draws;
    }

    /** A drawable that may have changed on its own: a running animation, or one of the app's own. */
    private static boolean mayAnimate(Drawable d) {
        if (d == null) return false;
        if (d instanceof Animatable) return ((Animatable) d).isRunning();
        return !d.getClass().getName().startsWith("android.");
    }

    /** Whether a list's edge effect (its overscroll stretch or glow) is showing. */
    private static boolean stretching(ViewGroup g, Field[] edges) {
        try {
            for (Field f : edges) {
                Object e = f.get(g);
                if (e instanceof EdgeEffect && !((EdgeEffect) e).isFinished()) return true;
            }
            return false;
        } catch (Throwable t) {
            return true;
        }
    }

    /** What a view class draws of its own, besides its background and its children. */
    private static final class Kind {
        /** Has drawing code of its own (beyond the framework's containers). */
        boolean draws;
        /**
         * For a list whose only drawing of its own is its edge effects: the fields holding them.
         * Null otherwise.
         */
        Field[] edges;
    }

    private static final HashMap<Class<?>, Kind> kinds = new HashMap<>();

    private static Kind kind(Class<?> cls) {
        Kind kind = kinds.get(cls);
        if (kind != null) return kind;
        kind = new Kind();
        // The app's classes with drawing code, the most derived first, and the edge effects.
        ArrayList<Class<?>> drawing = new ArrayList<>();
        ArrayList<Field> edges = new ArrayList<>();
        Class<?> edgesIn = null;
        for (Class<?> c = cls; c != null && !c.getName().startsWith("android."); c = c.getSuperclass()) {
            if (declaresDrawing(c)) drawing.add(c);
            try {
                for (Field f : c.getDeclaredFields()) {
                    if (EdgeEffect.class.isAssignableFrom(f.getType())) {
                        f.setAccessible(true);
                        edges.add(f);
                        edgesIn = c;
                    }
                }
            } catch (Throwable ignored) {
                // Unreadable fields: treated as drawing of its own below.
                drawing.add(c);
            }
        }
        kind.draws = !drawing.isEmpty();
        // A list (RecyclerView) draws its edge effects and decorations: only the first changes on
        // its own. A subclass drawing something more is drawing of its own.
        if (kind.draws && edgesIn != null && drawing.size() == 1 && drawing.get(0) == edgesIn) {
            kind.edges = edges.toArray(new Field[0]);
        }
        kinds.put(cls, kind);
        return kind;
    }

    private static boolean declaresDrawing(Class<?> c) {
        for (String name : new String[]{"draw", "onDraw", "dispatchDraw", "onDrawForeground"}) {
            try {
                c.getDeclaredMethod(name, Canvas.class);
                return true;
            } catch (NoSuchMethodException ignored) {
                // Not this one.
            } catch (Throwable t) {
                return true;
            }
        }
        return false;
    }
}
