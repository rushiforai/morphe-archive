package app.morphe.extension.torquelite;

import android.graphics.Canvas;
import android.graphics.Matrix;
import android.util.Log;
import android.view.MotionEvent;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * Torque places the displays of each dashboard page in pixels, so a page laid out on another screen,
 * or before the screen reached under the system bars, can reach past the edge. Scales each such page
 * down to fit, keeping its layout, and maps touches back.
 */
@SuppressWarnings("unused")
public final class DashboardFit {
    private static final String TAG = "morphe: torque lite";

    /** The display base class, o.bvu, and its members: position, size and zoom. */
    private static final String DISPLAY_CLASS = "o.bvu";
    private static Field zoom;
    private static Method x, y, width, height, draw;
    private static boolean reflectionFailed;

    private static int pageWidth = 1, pageHeight = 1;
    private static float scroll;
    /** Scale of each page that does not fit, by page index. Pages that fit are not listed. */
    private static volatile Map<Integer, Float> pageScales = new HashMap<>();
    private static final Matrix pagesBase = new Matrix();

    private DashboardFit() {
    }

    private static boolean reflect() {
        if (draw != null) return true;
        if (reflectionFailed) return false;
        try {
            Class<?> display = Class.forName(DISPLAY_CLASS);
            zoom = display.getDeclaredField("ˌ");
            x = display.getDeclaredMethod("ⁱ");
            y = display.getDeclaredMethod("ﹶ");
            width = display.getDeclaredMethod("ᵔ");
            height = display.getDeclaredMethod("ᵢ");
            Method d = display.getDeclaredMethod("ˊ", Canvas.class);
            zoom.setAccessible(true);
            for (Method m : new Method[]{x, y, width, height, d}) m.setAccessible(true);
            draw = d;
            return true;
        } catch (Exception ex) {
            reflectionFailed = true;
            Log.e(TAG, "Dashboard pages are not fitted to the screen", ex);
            return false;
        }
    }

    private static int call(Method method, Object display) throws Exception {
        return (int) method.invoke(display);
    }

    /** Injection point. The size the pages lay out in. */
    public static void pageSize(int width, int height) {
        pageWidth = Math.max(1, width);
        pageHeight = Math.max(1, height);
    }

    /** Injection point. Called as the pages start drawing, before they are scrolled. */
    public static void fitPages(Canvas canvas, Object[] displays, float scrollPosition) {
        scroll = scrollPosition;
        canvas.getMatrix(pagesBase);
        if (displays == null || !reflect()) return;
        Map<Integer, Float> right = new HashMap<>(), bottom = new HashMap<>();
        try {
            for (Object display : displays) {
                if (display == null || zoom.getFloat(display) != 1f) continue;
                int left = call(x, display), top = call(y, display);
                int page = Math.floorDiv(left, pageWidth);
                float r = left - page * pageWidth + call(width, display);
                float b = top + call(height, display);
                right.merge(page, r, Math::max);
                bottom.merge(page, b, Math::max);
            }
        } catch (Exception ex) {
            return;
        }
        Map<Integer, Float> scales = new HashMap<>();
        for (Integer page : right.keySet()) {
            float scale = Math.min(pageWidth / right.get(page), pageHeight / bottom.get(page));
            if (scale < 0.99f) scales.put(page, scale);
        }
        pageScales = scales;
    }

    /** Injection point. Replaces the display's draw call while the pages are drawn. */
    public static void drawDisplay(Object display, Canvas canvas) throws Throwable {
        if (!reflect()) return;
        Float scale = null;
        int page = 0;
        if (!pageScales.isEmpty() && zoom.getFloat(display) == 1f) {
            page = Math.floorDiv(call(x, display), pageWidth);
            scale = pageScales.get(page);
        }
        if (scale == null) {
            invoke(display, canvas);
            return;
        }
        // Scale the page in the pages' coordinates: after the base, before the scroll.
        Matrix toPages = new Matrix();
        pagesBase.invert(toPages);
        Matrix local = canvas.getMatrix();
        local.postConcat(toPages);

        float pageLeft = page * pageWidth;
        Matrix fit = new Matrix();
        fit.setTranslate(-(scroll + pageLeft), 0);
        fit.postScale(scale, scale);
        fit.postTranslate(scroll + pageLeft + pageWidth * (1 - scale) / 2, 0);

        Matrix matrix = new Matrix(local);
        matrix.postConcat(fit);
        matrix.postConcat(pagesBase);
        canvas.save();
        canvas.setMatrix(matrix);
        try {
            invoke(display, canvas);
        } finally {
            canvas.restore();
        }
    }

    private static void invoke(Object display, Canvas canvas) throws Throwable {
        try {
            draw.invoke(display, canvas);
        } catch (InvocationTargetException ex) {
            throw ex.getCause();
        }
    }

    /**
     * Maps a touch on a fitted page back to where the layout has it, in surface coordinates.
     * Goes through the pages' coordinates, which the dashboard turns in landscape.
     */
    static void toLayout(MotionEvent event) {
        Map<Integer, Float> scales = pageScales;
        if (scales.isEmpty()) return;
        Matrix toPages = new Matrix();
        if (!pagesBase.invert(toPages)) return;
        float[] point = {event.getX(), event.getY()};
        toPages.mapPoints(point);

        float content = point[0] - scroll;
        int page = (int) Math.floor(content / pageWidth);
        Float scale = scales.get(page);
        if (scale == null) return;
        float pageLeft = page * pageWidth;
        point[0] = scroll + pageLeft + (content - pageLeft - pageWidth * (1 - scale) / 2) / scale;
        point[1] = point[1] / scale;

        pagesBase.mapPoints(point);
        event.setLocation(point[0], point[1]);
    }
}
