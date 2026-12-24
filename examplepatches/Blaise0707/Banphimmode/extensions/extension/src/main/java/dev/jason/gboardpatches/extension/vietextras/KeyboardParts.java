package dev.jason.gboardpatches.extension.vietextras;

import android.content.res.Resources;
import android.view.View;
import android.view.ViewGroup;

import java.util.HashMap;
import java.util.Map;

/**
 * The containers around Gboard's keys. They have the same names in every mode: docked, floating,
 * one-handed, split, upright and sideways. So they tell more than sizes do.
 *
 * <p>The names of the tags and ids are those that Gboard-patches and GinType rely on as well.
 */
public final class KeyboardParts {
    static final int UNKNOWN = 0;
    static final int BODY = 1;
    static final int HEADER = 2;

    private static final String BASE = ".keyboard-base-area";
    /** Only the keyboard at the bottom of the screen has this too. */
    private static final String DOCKED = "keyboard-outline";
    private static final int MAX_DEPTH = 24;

    private static final Map<Integer, Integer> PART_BY_ID = new HashMap<>();
    private static final Map<Class<?>, Boolean> HOLDERS = new HashMap<>();

    private KeyboardParts() {
    }

    /** Whether a key view belongs to the keys or to the toolbar above them. */
    static int part(View view) {
        int part = partByTag(view);
        View up = view;
        for (int i = 0; part == UNKNOWN && i < 6; i++) {
            up = parent(up);
            if (up == null || isHolder(up)) break;
            part = partById(up);
        }
        return part;
    }

    private static int partByTag(View view) {
        String tag = tag(view);
        return tag.contains("keyboard-header-area") ? HEADER
                : tag.contains("keyboard-body-area") ? BODY : UNKNOWN;
    }

    private static int partById(View view) {
        int id = view.getId();
        if (id == View.NO_ID) return UNKNOWN;
        Integer known = PART_BY_ID.get(id);
        if (known != null) return known;
        int part = UNKNOWN;
        try {
            String name = view.getResources().getResourceEntryName(id);
            if ("keyboard_header_view_holder".equals(name)) part = HEADER;
            else if ("keyboard_body_view_holder".equals(name)) part = BODY;
        } catch (Resources.NotFoundException e) {
            part = UNKNOWN; // An id made up at run time.
        }
        PART_BY_ID.put(id, part);
        return part;
    }

    /** What holds toolbar and keys, and nothing else. Null if it is not found. */
    static View holder(View inside) {
        View up = parent(inside);
        for (int i = 0; up != null && i < MAX_DEPTH; i++, up = parent(up)) {
            if (isHolder(up)) return up;
        }
        return null;
    }

    private static boolean isHolder(View view) {
        Class<?> type = view.getClass();
        Boolean known = HOLDERS.get(type);
        if (known == null) {
            known = false;
            for (Class<?> c = type; c != null && c != View.class; c = c.getSuperclass()) {
                if (c.getName().endsWith(".KeyboardHolder")) known = true;
            }
            HOLDERS.put(type, known);
        }
        return known;
    }

    /** The whole surface of the keyboard. Null if it is not found. */
    static View base(View inside) {
        View up = inside;
        for (int i = 0; up != null && i < MAX_DEPTH; i++, up = parent(up)) {
            if (tag(up).contains(BASE)) return up;
        }
        return null;
    }

    static boolean isDocked(View base) {
        return tag(base).contains(DOCKED);
    }

    /** The surface that is on screen in this window, or null. */
    private static View findBase(View view, int depth) {
        if (view.getVisibility() != View.VISIBLE || depth > MAX_DEPTH) return null;
        if (view.getWidth() > 0 && view.getHeight() > 0 && tag(view).contains(BASE)) return view;
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            View found = findBase(group.getChildAt(i), depth + 1);
            if (found != null) return found;
        }
        return null;
    }

    private static View findHolder(View view, int depth) {
        if (view.getVisibility() != View.VISIBLE || depth > MAX_DEPTH) return null;
        if (isHolder(view)) return view.getHeight() > 0 ? view : null;
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            View found = findHolder(group.getChildAt(i), depth + 1);
            if (found != null) return found;
        }
        return null;
    }

    /** The same as {@link #bounds}, but null if the keyboard is not floating. */
    public static int[] floatingBounds(View window) {
        View base = findBase(window, 0);
        return base == null || isDocked(base) ? null : bounds(window);
    }

    /** Left, top, width and height of the keyboard within this view, or null if not found. */
    static int[] bounds(View window) {
        View base = findBase(window, 0);
        if (base == null) return null;
        View holder = findHolder(base, 0);
        View shown = holder == null ? base : holder;
        int[] outer = new int[2];
        int[] place = new int[2];
        window.getLocationInWindow(outer);
        shown.getLocationInWindow(place);
        return new int[]{place[0] - outer[0], place[1] - outer[1],
                Math.round(shown.getWidth() * scaleX(shown)),
                Math.round(shown.getHeight() * scaleY(shown))};
    }

    /** From the top of the toolbar to the top of the keys, or -1 if that is not known. */
    static int above(View keys) {
        View holder = holder(keys);
        if (holder == null) return -1;
        int[] place = new int[2];
        keys.getLocationInWindow(place);
        int top = place[1];
        holder.getLocationInWindow(place);
        int distance = top - place[1] - Math.round(holder.getPaddingTop() * scaleY(holder));
        return distance >= 0 && distance <= KeyboardHost.dp(keys, 200) ? distance : -1;
    }

    /** Sizes of a view are those before scaling, while places in the window are those after. */
    static float scaleX(View view) {
        float scale = 1;
        for (View up = view; up != null; up = parent(up)) scale *= up.getScaleX();
        return scale > 0 ? scale : 1;
    }

    static float scaleY(View view) {
        float scale = 1;
        for (View up = view; up != null; up = parent(up)) scale *= up.getScaleY();
        return scale > 0 ? scale : 1;
    }

    static String tag(View view) {
        Object tag = view.getTag();
        return tag instanceof CharSequence ? tag.toString() : "";
    }

    static View parent(View view) {
        return view.getParent() instanceof View ? (View) view.getParent() : null;
    }
}
