package app.template.extension.xswipe;

import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;

/**
 * Decides whether a video surface belongs to the full-screen video viewer, as opposed to the small
 * inline video of a tweet / tweet detail screen.
 *
 * The inline video is inset (side margins) and sits near the top, under the tweet header. The viewer's
 * video spans the full window width (or the full height in landscape) and is centred in the window.
 * The position is computed without the drag transform, so the answer does not change while the video
 * is being dragged.
 */
final class ViewerRules {
    private ViewerRules() { }

    private static final float FULL_WIDTH = 0.97f;    // portrait viewer: video spans the window width
    private static final float FULL_HEIGHT = 0.90f;   // landscape viewer / tall video: spans the height
    private static final float CENTER_TOL = 0.07f;    // allowed distance of the video centre from the window centre
    // A square or wider video does not fill the portrait window, so X can sit it above the exact
    // centre (caption and actions below it, and it shifts again when the controls come back).
    // Full width already separates it from an inline video, which is inset, so allow more
    // vertical offset for those; an inline video near the top is still far outside this.
    private static final float CENTER_TOL_Y_WIDE = 0.16f;

    /** True while the swipe patch itself is moving the video (drag + its settle animation). */
    static volatile boolean dragHold;
    static volatile long dragUntil;

    static boolean patchMoving() {
        return dragHold || android.os.SystemClock.uptimeMillis() < dragUntil;
    }

    static void dragEnded() {
        dragHold = false;
        dragUntil = android.os.SystemClock.uptimeMillis() + 900;
    }

    static boolean isViewerSurface(View v, int dw, int dh) {
        if (!(v instanceof SurfaceView || v instanceof TextureView)) return false;
        if (dw <= 0 || dh <= 0 || !v.isShown()) return false;
        int w = v.getWidth(), h = v.getHeight();
        if (w <= 0 || h <= 0) return false;
        // Full height alone also matches a tall inline video on the post page
        // (device log 2026-12-19: 1163x2513 inset in a 1220x2712 window), where
        // the swipe must not run at all. Height only counts in landscape.
        if (!(w >= dw * FULL_WIDTH || (dh < dw && h >= dh * FULL_HEIGHT))) return false;

        int[] loc = new int[2];
        v.getLocationInWindow(loc);
        // centre of the video without the drag's translation (scale is around the centre, so it keeps it)
        float cx = loc[0] + w * v.getScaleX() / 2f - v.getTranslationX();
        float cy = loc[1] + h * v.getScaleY() / 2f - v.getTranslationY();
        float tolY = (dh > dw && w >= dw * FULL_WIDTH && h < dh * FULL_HEIGHT)
                ? CENTER_TOL_Y_WIDE : CENTER_TOL;
        // A zoomed video is wider than the window and its centre sits off-axis
        // (device log 2026-12-18: 1399 wide in a 1220 window, centre 89px off,
        // just past the 7% tolerance), which made swipe-down dismiss dead after zoom.
        float tolX = w > dw ? CENTER_TOL_Y_WIDE : CENTER_TOL;
        return Math.abs(cx - dw / 2f) <= dw * tolX && Math.abs(cy - dh / 2f) <= dh * tolY;
    }

    /** Debug: one log line per surface of the window, to see why none was accepted. */
    static void dump(View v, int dw, int dh, int[] budget) {
        try {
            if (v == null || budget[0]-- <= 0) return;
            if (v instanceof SurfaceView || v instanceof TextureView) {
                int[] loc = new int[2];
                v.getLocationInWindow(loc);
                android.util.Log.d("XSwipe", "surface " + v.getClass().getSimpleName() + " " + v.getWidth() + "x"
                        + v.getHeight() + " at " + loc[0] + "," + loc[1] + " shown=" + v.isShown()
                        + " window=" + dw + "x" + dh + " accepted=" + isViewerSurface(v, dw, dh));
            }
            if (v instanceof android.view.ViewGroup) {
                android.view.ViewGroup g = (android.view.ViewGroup) v;
                for (int i = 0; i < g.getChildCount(); i++) dump(g.getChildAt(i), dw, dh, budget);
            }
        } catch (Throwable ignored) { }
    }
}
