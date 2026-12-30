package app.southstar21.extension.youtubemusic.liquidglass;

import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import app.southstar21.extension.shared.liquidglass.Siblings;

/**
 * Whether anything a glass's recording of what's under it keeps as it was recorded changed.
 * <p>
 * A recording ({@link Siblings}) keeps only a few things as they were: where the views it draws
 * one by one are and how faded, which children each of the others draws, and what those draw
 * themselves. Every view further down is drawn by reference, so its own changes (album art
 * loading, text, a list scrolling, Litho updating) show through the glass without recording
 * again. So the glass records again only when one of the kept things changed. That's checked
 * on every frame, a few dozen views, rather than after layout passes: YouTube Music, and other
 * patches with it (Morphe Patches' glass mini player lays the page out on every frame it draws),
 * run layout passes that change nothing under the glass, and recording again for each of them
 * redrew the glass on every frame; while a view going invisible or fading needs no layout pass.
 */
final class LayoutWatch {
    private static final int MAX_DEPTH = 12;
    private static final int MAX_VIEWS = 400;
    private static final long SEED = 1469598103934665603L;

    private final int[] location = new int[2];
    private long last;
    private boolean primed;
    private int views;

    /**
     * Whether the views of {@code parent} under {@code area} (window coordinates), {@code skip}
     * and its subtree left out, changed since the last call in a way a recording keeps. True on
     * the first call.
     */
    boolean changed(ViewGroup parent, View skip, Rect area) {
        parent.getLocationInWindow(location);
        views = 0;
        long signature = walk(parent, skip, location[0], location[1], area, 0, SEED);
        boolean changed = !primed || signature != last;
        primed = true;
        last = signature;
        return changed;
    }

    /**
     * The children of a group the recording draws one by one: the glass's parent, or one holding
     * a video surface (see {@link Siblings}).
     */
    private long walk(ViewGroup group, View skip, float x, float y, Rect area, int depth, long signature) {
        float originX = x - group.getScrollX(), originY = y - group.getScrollY();
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child == skip || child.getVisibility() != View.VISIBLE) continue;
            if (++views > MAX_VIEWS) return mix(signature, views);
            float left = originX + child.getLeft() + child.getTranslationX();
            float top = originY + child.getTop() + child.getTranslationY();
            int width = child.getWidth(), height = child.getHeight();
            if (left >= area.right || top >= area.bottom || left + width <= area.left || top + height <= area.top) {
                continue;
            }
            signature = mix(signature, System.identityHashCode(child));
            signature = mix(signature, Math.round(left));
            signature = mix(signature, Math.round(top));
            signature = mix(signature, width);
            signature = mix(signature, height);
            signature = mix(signature, Float.floatToIntBits(child.getAlpha()));
            signature = own(child, signature);
            if (!(child instanceof ViewGroup)) continue;
            ViewGroup childGroup = (ViewGroup) child;
            if (depth < MAX_DEPTH && Siblings.holdsSurface(childGroup)) {
                signature = walk(childGroup, skip, left, top, area, depth + 1, signature);
                continue;
            }
            // Drawn whole: which children it draws is kept, the children themselves aren't.
            for (int j = 0; j < childGroup.getChildCount(); j++) {
                View grandchild = childGroup.getChildAt(j);
                if (++views > MAX_VIEWS) return mix(signature, views);
                signature = mix(signature, System.identityHashCode(grandchild));
                signature = mix(signature, grandchild.getVisibility());
            }
        }
        return signature;
    }

    /** What {@code view} draws itself, which a recording keeps as it was. */
    private static long own(View view, long signature) {
        Drawable background = view.getBackground();
        signature = mix(signature, System.identityHashCode(background));
        if (background instanceof ColorDrawable) signature = mix(signature, ((ColorDrawable) background).getColor());
        if (view instanceof ImageView) {
            signature = mix(signature, System.identityHashCode(((ImageView) view).getDrawable()));
        } else if (view instanceof TextView) {
            TextView text = (TextView) view;
            signature = mix(signature, String.valueOf(text.getText()).hashCode());
            signature = mix(signature, text.getCurrentTextColor());
        }
        return signature;
    }

    private static long mix(long signature, int value) {
        return (signature ^ value) * 1099511628211L;
    }
}
