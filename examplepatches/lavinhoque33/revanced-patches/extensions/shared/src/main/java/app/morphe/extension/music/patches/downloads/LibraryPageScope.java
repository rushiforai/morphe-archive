/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-01.
 */
package app.morphe.extension.music.patches.downloads;

import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import androidx.annotation.Nullable;

import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceUtils;

/**
 * Tells whether a bound row or card is on the Library page, so that the check of a stream-downloaded playlist is
 * not also drawn on that playlist in Home, Search or other pages. The page is the Library fragment of the app
 * ({@code library_browse_fragment}): a coordinator whose app bar holds a plain support Toolbar and whose content
 * holds a {@code tabbed_view_container}. Home's fragment has the Toolbar and no such container, and the other
 * browse pages have the container and a different toolbar. Main thread only.
 */
final class LibraryPageScope {
    private static final String LIBRARY_TOOLBAR_CLASS = "android.support.v7.widget.Toolbar";
    private static final int MAX_ANCESTORS = 48;

    /** The views that already have the attach listener; it is installed once per view. */
    private static final Map<View, Boolean> watched = new WeakHashMap<>();

    private LibraryPageScope() {}

    /**
     * Whether the view is on the Library page. A view that is not attached yet (a new or recycled one) has no page
     * to look at: it is not in the Library for now, and {@code recheck} runs each time it attaches to a window.
     */
    static boolean contains(View view, Runnable recheck) {
        if (!view.isAttachedToWindow()) {
            watchAttach(view, recheck);
            return false;
        }

        ViewParent parent = view.getParent();
        int content = ResourceUtils.getIdIdentifier("browse_content");
        for (int depth = 0; content != 0 && depth < MAX_ANCESTORS && parent instanceof View ancestor; depth++) {
            if (ancestor.getId() == content) return isLibraryContent(ancestor);

            parent = ancestor.getParent();
        }
        return false;
    }

    private static void watchAttach(View view, Runnable recheck) {
        if (watched.put(view, Boolean.TRUE) != null) return;

        view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View attached) {
                try {
                    recheck.run();
                } catch (Exception ex) {
                    Logger.printException(() -> "Could not check a Library item when it attached", ex);
                }
            }

            @Override
            public void onViewDetachedFromWindow(View detached) {}
        });
    }

    private static boolean isLibraryContent(View content) {
        if (!(content instanceof ViewGroup contentGroup) || childWithId(contentGroup, "tabbed_view_container") == null
                || !(content.getParent() instanceof ViewGroup page)) {
            return false;
        }

        View appBar = childWithId(page, "app_bar");
        View toolbar = appBar instanceof ViewGroup bar ? childWithId(bar, "toolbar") : null;
        return toolbar != null && LIBRARY_TOOLBAR_CLASS.equals(toolbar.getClass().getName());
    }

    @Nullable
    private static View childWithId(ViewGroup parent, String idName) {
        int id = ResourceUtils.getIdIdentifier(idName);
        if (id == 0) return null;

        for (int index = 0; index < parent.getChildCount(); index++) {
            View child = parent.getChildAt(index);
            if (child.getId() == id) return child;
        }
        return null;
    }
}
