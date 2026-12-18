package app.morphe.extension.miuicamera;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;

/**
 * Public-API stand-ins for MIUI's hidden Canvas methods, which the camera UI calls by
 * reflection from the SideFading layouts' {@code dispatchDraw} and which do not exist on
 * stock Android:
 * <ul>
 *   <li>{@code saveUnclippedLayer(l,t,r,b) -> saveCount}: an offscreen layer over the rect,
 *       approximated with the public {@code Canvas.saveLayer(RectF, Paint)}.</li>
 *   <li>{@code restoreUnclippedLayer(count, paint)}: MIUI draws {@code paint} (a DST_OUT
 *       gradient in SideFadingLayout) into the layer, then restores/composites it. The public
 *       equivalent is drawing the paint over the current clip bounds, then
 *       {@code restoreToCount(count)}.</li>
 * </ul>
 * The patch replaces each reflective {@code Method.invoke(canvas, args)} call site with a
 * direct call here, so the arguments arrive as the same boxed {@code Object[]} the reflective
 * call would have received. Both return {@code Object} (the boxed save count / null) to match
 * the {@code move-result-object} that follows the original invoke.
 */
public final class CanvasCompat {
    private CanvasCompat() {
    }

    /**
     * Replacement for the reflective Method getters ({@code com.android.camera.ui.b$b.a()/b()}):
     * evaluating them triggers the lazy lookup of the hidden Canvas methods, which throws on
     * stock Android before the call site is even reached. The patched call sites no longer use
     * the Method object, so a null placeholder (consumed by the existing move-result-object)
     * is enough.
     */
    public static Object unusedMethod() {
        return null;
    }

    public static Object saveUnclippedLayer(Canvas canvas, Object[] args) {
        int left = (Integer) args[0];
        int top = (Integer) args[1];
        int right = (Integer) args[2];
        int bottom = (Integer) args[3];
        return Integer.valueOf(canvas.saveLayer(new RectF(left, top, right, bottom), null));
    }

    public static Object restoreUnclippedLayer(Canvas canvas, Object[] args) {
        int count = (Integer) args[0];
        Paint paint = (Paint) args[1];
        if (paint != null) {
            Rect bounds = new Rect();
            canvas.getClipBounds(bounds);
            canvas.drawRect(bounds, paint);
        }
        canvas.restoreToCount(count);
        return null;
    }
}
