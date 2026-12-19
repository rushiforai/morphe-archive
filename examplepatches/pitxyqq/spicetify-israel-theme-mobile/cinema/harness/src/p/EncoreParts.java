package p;

import androidx.compose.ui.graphics.Brush;

/** Encore's icon and the page header's scrim, reduced to what the patch changes about them. */
public final class EncoreParts {
    public static long iconTint;
    public static float scrimTop;

    public static final void icon(Object icon, String description, Object modifier, long tint, long activeTint, boolean active,
            Object composer, int changed, int defaults) {
        draw(icon, icon, description, modifier, tint, activeTint, active, composer, changed);
    }

    public static final void draw(Object icon, Object activeIcon, String description, Object modifier, long tint, long activeTint,
            boolean active, Object composer, int changed) {
        iconTint = active ? activeTint : tint;
    }

    public static final void header(Object modifier, float top, float bottom, Object content, Object composer, int changed, int defaults) {
        if (RawColors.all.d.a == 0) return;
        Brush brush = Brush.vertical(top, bottom);
        scrimTop = brush == null ? -1 : top;
    }
}
