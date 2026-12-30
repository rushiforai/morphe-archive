package app.morphe.extension.syncforreddit.ui;

import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.os.Build;
import android.view.View;

import java.util.Map;

/**
 * Gives Sync's highlight of a settings row the shape a style draws that row in.
 *
 * <p>Sync marks the row a search or a {@code sync-settings://} link opened at with a plain
 * rectangle of color, set as the row's foreground each time the row is bound. A style that draws
 * its rows as rounded pieces of a group (Glass, Expressive) left that rectangle's square corners
 * standing out past the curve. Asked every frame: a row bound again is handed a new rectangle,
 * and only a plain one is replaced, so a highlight already shaped is left alone.
 */
public final class RoundedHighlight {
    private RoundedHighlight() {
    }

    /** The color of Sync's highlight on each row whose highlight was given a shape. */
    private static final Map<View, Integer> highlights = new ScreenMap<>();
    /**
     * The style that shaped each one. A style that is off gives back only what it shaped itself:
     * taking back the other's had the two undo each other on every frame, for as long as the
     * screen was open, once a style had been changed without a restart.
     */
    private static final Map<View, String> shapedBy = new ScreenMap<>();

    /**
     * @param style The style asking.
     * @param row   A settings row the style has drawn as a rounded piece.
     * @param top   The radius of its top corners.
     * @param foot  The radius of its bottom corners.
     * @param inset How far in from the row's top and bottom the piece is drawn.
     */
    public static void round(String style, View row, float top, float foot, int inset) {
        if (Build.VERSION.SDK_INT < 23) return;
        Drawable over = row.getForeground();
        if (over == null || over.getClass() != ColorDrawable.class) return;
        int color = ((ColorDrawable) over).getColor();
        if ((color >>> 24) == 0) return;
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadii(new float[] {top, top, top, top, foot, foot, foot, foot});
        highlights.put(row, color);
        shapedBy.put(row, style);
        row.setForeground(new Shaped(shape, inset));
    }

    /** Hands the row back Sync's rectangle, where this style gave it a shape and is now off. */
    public static void giveBack(String style, View row) {
        if (!style.equals(shapedBy.get(row))) return;
        shapedBy.remove(row);
        Integer color = highlights.remove(row);
        if (color == null || Build.VERSION.SDK_INT < 23) return;
        if (row.getForeground() instanceof Shaped) row.setForeground(new ColorDrawable(color));
    }

    /** The shaped highlight: inset top and bottom, and adding no padding to the row. */
    private static final class Shaped extends InsetDrawable {
        Shaped(Drawable drawable, int inset) {
            super(drawable, 0, inset, 0, inset);
        }

        @Override
        public boolean getPadding(Rect padding) {
            padding.set(0, 0, 0, 0);
            return false;
        }
    }
}
