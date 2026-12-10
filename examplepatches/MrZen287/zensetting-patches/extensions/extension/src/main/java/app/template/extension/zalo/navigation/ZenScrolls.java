package app.template.extension.zalo.navigation;

import android.view.View;
import android.view.ViewGroup;

import java.lang.reflect.Method;
import java.util.WeakHashMap;

/**
 * Finds the scrollable container a floating overlay should follow and reports its vertical offset.
 *
 * <p>{@link View#computeVerticalScrollOffset()} is {@code protected}; RecyclerView and AbsListView
 * expose a public or protected override, so reflection (cached per view) keeps the extension free of
 * androidx dependencies while still tracking the real list.
 */
final class ZenScrolls {
    private ZenScrolls() { }

    private static final WeakHashMap<View, Method> OFFSET_METHODS = new WeakHashMap<>();

    /** Picks the scrollable container currently on screen with the largest visible area. */
    static View findScrollable(View root) {
        View best = null;
        int bestArea = 0;
        java.util.ArrayDeque<View> pending = new java.util.ArrayDeque<>();
        if (root != null) pending.add(root);
        while (!pending.isEmpty()) {
            View view = pending.poll();
            if (view == null || !view.isShown()) continue;
            if (isScrollableContainer(view)) {
                int area = visibleArea(view);
                if (area > bestArea) {
                    bestArea = area;
                    best = view;
                }
                continue;
            }
            if (view instanceof ViewGroup group) {
                for (int i = 0; i < group.getChildCount(); i++) {
                    pending.add(group.getChildAt(i));
                }
            }
        }
        return best;
    }

    static int offsetOf(View list) {
        if (list == null) return -1;
        Method method = OFFSET_METHODS.get(list);
        if (method == null) {
            method = resolveOffsetMethod(list);
            if (method == null) return list.getScrollY();
            OFFSET_METHODS.put(list, method);
        }
        try {
            Object value = method.invoke(list);
            return value instanceof Integer offset ? offset : -1;
        } catch (Throwable failure) {
            OFFSET_METHODS.remove(list);
            return -1;
        }
    }

    static boolean isScrollableContainer(View view) {
        if (view instanceof android.widget.AbsListView || view instanceof android.widget.ScrollView) {
            return true;
        }
        for (Class<?> type = view.getClass(); type != null && type != View.class; type = type.getSuperclass()) {
            String name = type.getName();
            if (name.contains("RecyclerView") || name.contains("ListView")
                || name.contains("NestedScrollView")) {
                return true;
            }
        }
        return false;
    }

    static int visibleArea(View view) {
        android.graphics.Rect bounds = new android.graphics.Rect();
        if (!view.getGlobalVisibleRect(bounds)) return 0;
        return bounds.width() * bounds.height();
    }

    private static Method resolveOffsetMethod(View list) {
        try {
            return list.getClass().getMethod("computeVerticalScrollOffset");
        } catch (Throwable ignored) { }
        for (Class<?> type = list.getClass(); type != null && type != View.class; type = type.getSuperclass()) {
            try {
                Method candidate = type.getDeclaredMethod("computeVerticalScrollOffset");
                candidate.setAccessible(true);
                return candidate;
            } catch (Throwable ignored) { }
        }
        return null;
    }
}
