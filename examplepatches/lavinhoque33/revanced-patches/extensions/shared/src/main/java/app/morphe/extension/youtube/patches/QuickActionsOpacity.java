/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.patches;

import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;

import com.facebook.litho.ComponentHost;

public final class QuickActionsOpacity {
    private static int containerId;
    private static int opacity = 100;

    private QuickActionsOpacity() {
    }

    // Both player layouts bind the same quick_actions_element_container resource.
    static void bind(ViewGroup container, int percent) {
        containerId = container.getId();
        opacity = percent;
    }

    static boolean hasBackground() {
        return opacity != 0;
    }

    static int glassAlpha(int alpha) {
        return (alpha * opacity + 50) / 100;
    }

    // A pill encloses a button View. Its icon and label do not.
    static boolean isPill(ComponentHost host, Drawable drawable) {
        Rect bounds = drawable.getBounds();
        if (!drawable.isVisible() || bounds.isEmpty()) return false;

        for (int i = 0, count = host.getChildCount(); i < count; i++) {
            View child = host.getChildAt(i);
            if (child.getVisibility() == View.VISIBLE && child.getWidth() > 0 && child.getHeight() > 0
                    && bounds.contains(child.getLeft(), child.getTop(), child.getRight(), child.getBottom())) {
                return true;
            }
        }
        return false;
    }

    /** Injection point. Check the current mount, never mutate a drawable that Litho may recycle. */
    public static void draw(Drawable drawable, Canvas canvas) {
        if (opacity == 100 || !(drawable.getCallback() instanceof ComponentHost host)
                || !(host.getParent() instanceof ViewGroup parent) || parent.getId() != containerId
                || !isPill(host, drawable)) {
            drawable.draw(canvas);
            return;
        }
        if (!hasBackground()) return;

        Rect bounds = drawable.getBounds();
        int save = canvas.saveLayerAlpha(bounds.left, bounds.top, bounds.right, bounds.bottom, glassAlpha(255));
        try {
            drawable.draw(canvas);
        } finally {
            canvas.restoreToCount(save);
        }
    }
}
