/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-08.
 */
package app.morphe.extension.youtube.patches.general.offline;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.app.Dialog;
import android.graphics.Rect;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/** Lays out and reads the downloader's compact sheets the way their tests need it. */
final class OfflineSheetViews {
    static final int WIDTH = 720;

    private OfflineSheetViews() {
    }

    /** Lays the window out like the window manager does for a window that wraps its content. */
    static View layout(Dialog dialog, int availableHeight) {
        View decor = dialog.getWindow().getDecorView();
        decor.measure(View.MeasureSpec.makeMeasureSpec(WIDTH, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(availableHeight, View.MeasureSpec.AT_MOST));
        decor.layout(0, 0, decor.getMeasuredWidth(), decor.getMeasuredHeight());
        assertTrue(decor.getMeasuredHeight() <= availableHeight);
        return decor;
    }

    static void scrollToEnd(View decor) {
        ScrollView scroll = scroll(decor);
        scroll.scrollTo(0, scroll.getChildAt(0).getHeight());
    }

    static Rect rectIn(View ancestor, View view) {
        Rect rect = new Rect(0, 0, view.getWidth(), view.getHeight());
        ((ViewGroup) ancestor).offsetDescendantRectToMyCoords(view, rect);
        return rect;
    }

    static TextView findText(View decor, String text) {
        for (TextView view : all(decor, TextView.class)) if (text.contentEquals(view.getText())) return view;
        throw new AssertionError("No text " + text);
    }

    static ScrollView scroll(View decor) {
        List<ScrollView> scrolls = all(decor, ScrollView.class);
        assertEquals(1, scrolls.size());
        return scrolls.get(0);
    }

    /** The OK button, or null. A radio button or check box is a Button too, so it is the one that is exactly one. */
    static Button confirmButton(View decor) {
        for (Button button : all(decor, Button.class)) if (button.getClass() == Button.class) return button;
        return null;
    }

    static <T extends View> List<T> all(View view, Class<T> type) {
        List<T> found = new ArrayList<>();
        collect(view, type, found);
        return found;
    }

    private static <T extends View> void collect(View view, Class<T> type, List<T> found) {
        if (type.isInstance(view)) found.add(type.cast(view));
        if (!(view instanceof ViewGroup group)) return;

        for (int index = 0; index < group.getChildCount(); index++) collect(group.getChildAt(index), type, found);
    }
}
