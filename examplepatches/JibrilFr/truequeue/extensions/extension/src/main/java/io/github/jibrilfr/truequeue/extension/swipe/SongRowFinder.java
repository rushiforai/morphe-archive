package io.github.jibrilfr.truequeue.extension.swipe;

import android.graphics.Rect;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

import io.github.jibrilfr.truequeue.extension.app.AppResources;

/** Finds the row under the finger that could show a song. */
final class SongRowFinder {

    /** A row is almost as wide as the screen, unlike the covers of a shelf. */
    private static final float MINIMUM_WIDTH_RATIO = 0.6f;
    /** A row is not tall, unlike the header of a page. */
    private static final float MAXIMUM_HEIGHT_RATIO = 0.3f;
    private static final String LIST_CLASS = "android.support.v7.widget.RecyclerView";
    // The app has two kinds of rows of songs, depending on the page. Other rows are ignored, such as the ones of the
    // settings, since a tap on them could do something without sending a command.
    private static final String LITHO_ROW_CLASS = "com.facebook.litho.ComponentHost";
    private static final String NATIVE_ROW_CLASS =
            "com.google.android.libraries.youtube.common.ui.swipelayout.SwipeLayout";

    private SongRowFinder() {
    }

    @Nullable
    static View find(View root, float x, float y) {
        List<View> path = new ArrayList<>();
        addPath(root, Math.round(x), Math.round(y), path);

        final int queueList = AppResources.viewId(root.getContext(), "queue_list");
        View row = null;
        boolean isInList = false;
        for (View view : path) {
            // Swiping a song of the queue removes it.
            if (view.getId() == queueList) return null;
            // A shelf, or pages side by side, that still have something on the left.
            if (view.canScrollHorizontally(-1)) return null;
            isInList |= isList(view);
            if (isInList && isRow(view, root)) row = view;
        }
        return row;
    }

    /** Lists the views under the finger, from the outer one to the inner one. */
    private static boolean addPath(View view, int x, int y, List<View> path) {
        Rect visible = new Rect();
        if (view.getVisibility() != View.VISIBLE || view.getAlpha() == 0
                || !view.getGlobalVisibleRect(visible) || !visible.contains(x, y)) {
            return false;
        }
        path.add(view);
        if (!(view instanceof ViewGroup group)) return receivesTouches(view);

        // The last child is drawn above the others. One that ignores touches lets the ones below receive them.
        for (int index = group.getChildCount() - 1; index >= 0; index--) {
            final int size = path.size();
            if (addPath(group.getChildAt(index), x, y, path)) return true;
            path.subList(size, path.size()).clear();
        }
        return receivesTouches(view) || isList(view);
    }

    private static boolean receivesTouches(View view) {
        return view.isClickable() || view.isLongClickable() || view.hasOnClickListeners() || isNativeRow(view);
    }

    static boolean isNativeRow(View view) {
        return view.getClass().getName().equals(NATIVE_ROW_CLASS);
    }

    private static boolean isLithoRow(View view) {
        return view.hasOnClickListeners() && view.getClass().getName().equals(LITHO_ROW_CLASS);
    }

    private static boolean isList(View view) {
        for (Class<?> type = view.getClass(); type != null; type = type.getSuperclass()) {
            if (type.getName().equals(LIST_CLASS)) return true;
        }
        return false;
    }

    private static boolean isRow(View view, View root) {
        return (isLithoRow(view) || isNativeRow(view))
                && view.getWidth() >= root.getWidth() * MINIMUM_WIDTH_RATIO
                && view.getHeight() <= root.getHeight() * MAXIMUM_HEIGHT_RATIO;
    }
}
