package app.southstar21.extension.shared.liquidglass;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Knows the video surfaces in one window without searching its views on every frame.
 * <p>
 * The whole tree is only walked after a layout ({@link #laidOut}), and only once something asks: a
 * SurfaceView that comes into a window asks the window itself for a layout, also from inside a list
 * that adds its rows while it scrolls, so none arrives without one. A surface can be shown, hidden
 * or taken away with no layout at all. The walk therefore keeps hidden ones too, and each question
 * follows the few known surfaces up to the window: with no video about, that is nothing.
 */
final class SurfaceFinder<V> {
    /** How to get around the views. */
    interface Tree<V> {
        boolean isSurface(V view);

        int childCount(V view);

        V childAt(V view, int index);

        /** The view it's in, or null at the top. */
        V parent(V view);

        boolean isVisible(V view);
    }

    private final Tree<V> tree;
    private final List<WeakReference<V>> known = new ArrayList<>();
    private boolean look = true;
    /** The surfaces that showed when last asked, as one number, and how often that changed. */
    private int showing, changes;
    /** How often the whole tree was walked. */
    int walks;

    SurfaceFinder(Tree<V> tree) {
        this.tree = tree;
    }

    /** A layout ran: there may be other surfaces than before. */
    void laidOut() {
        look = true;
    }

    /** Whether a surface that shows is {@code view} or somewhere in it. */
    boolean holds(V root, V view) {
        refresh(root);
        for (int i = 0; i < known.size(); i++) {
            V surface = known.get(i).get();
            if (surface != null && shows(root, surface) && isIn(surface, view)) return true;
        }
        return false;
    }

    /** How often the surfaces that show changed. */
    int changes(V root) {
        refresh(root);
        int now = 1;
        for (int i = 0; i < known.size(); i++) {
            V surface = known.get(i).get();
            if (surface != null && shows(root, surface)) now = 31 * now + System.identityHashCode(surface);
        }
        if (now != showing) changes++;
        showing = now;
        return changes;
    }

    /** Adds the surfaces that show, and every view they are in, to {@code out}. */
    void holders(V root, Set<V> out) {
        refresh(root);
        for (int i = 0; i < known.size(); i++) {
            V surface = known.get(i).get();
            if (surface == null || !shows(root, surface)) continue;
            for (V v = surface; v != null; v = tree.parent(v)) out.add(v);
        }
    }

    private void refresh(V root) {
        if (!look) return;
        look = false;
        walks++;
        known.clear();
        walk(root);
    }

    private void walk(V view) {
        if (tree.isSurface(view)) {
            known.add(new WeakReference<>(view));
            return;
        }
        int n = tree.childCount(view);
        for (int i = 0; i < n; i++) {
            V child = tree.childAt(view, i);
            if (child != null) walk(child);
        }
    }

    /** Whether it is in the window, with nothing around it hidden. */
    private boolean shows(V root, V surface) {
        for (V v = surface; v != null; v = tree.parent(v)) {
            if (!tree.isVisible(v)) return false;
            if (v == root) return true;
        }
        return false;
    }

    private boolean isIn(V surface, V view) {
        for (V v = surface; v != null; v = tree.parent(v)) {
            if (v == view) return true;
        }
        return false;
    }
}
