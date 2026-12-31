package app.template.extension.zalo.chat;

import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.Point;
import android.graphics.Rect;
import android.os.Build;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.WindowInsets;

import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * "Compact mini chat": insets Zalo's overlay mini chat from the screen's sides and bottom and rounds its corners.
 * The frame is Zalo's {@code UpArrowLayout}, which fills the overlay window; its children are the chat screens.
 * Landscape keeps Zalo's layout. While the keyboard shows, the frame reaches the bottom of the window, because the
 * chat places its input bar as if it did.
 */
@SuppressWarnings("unused")
public final class CompactMiniChat {
    private CompactMiniChat() { }

    private static final String FRAME = "com.zing.zalo.comm.chathead.minichat.ui.UpArrowLayout";
    private static final float SIDE_DP = 8;
    private static final float RADIUS_DP = 28;
    private static final float BOTTOM_FRACTION = 0.08f;

    /** Replaces the frame's {@code child.measure}. */
    public static void measureChild(View child, int widthSpec, int heightSpec) {
        View frame = (View) child.getParent();
        if (isCompact(frame)) {
            widthSpec = shrink(widthSpec, 2 * side(frame));
            heightSpec = shrink(heightSpec, bottomGap(frame));
        }
        child.measure(widthSpec, heightSpec);
    }

    /** Replaces the frame's {@code child.layout}. */
    public static void layoutChild(View child, int left, int top, int right, int bottom) {
        View frame = (View) child.getParent();
        if (isCompact(frame)) {
            left += side(frame);
            right = left + child.getMeasuredWidth();
            bottom = top + child.getMeasuredHeight();
        }
        child.layout(left, top, right, bottom);
    }

    /** Start of the frame's drawChild; Zalo then clips the top corners to its own smaller radius. */
    public static void clip(View frame, Canvas canvas, View child) {
        if (!isCompact(frame)) return;
        float radius = ZaloUi.px(frame.getContext(), RADIUS_DP);
        Path path = new Path();
        path.addRoundRect(child.getLeft(), child.getTop(), child.getRight(), child.getBottom(), radius, radius,
            Path.Direction.CW);
        canvas.clipPath(path);
    }

    /** Start of the frame's onTouchEvent: true lets a tap beside or below the chat collapse it, as one above does. */
    public static boolean isOutsideTap(ViewGroup frame, MotionEvent event) {
        if (event == null || event.getAction() != MotionEvent.ACTION_UP || !isCompact(frame)) return false;
        Rect bounds = new Rect();
        for (int index = 0; index < frame.getChildCount(); index++) {
            View child = frame.getChildAt(index);
            if (child.getVisibility() == View.GONE) continue;
            child.getHitRect(bounds);
            if (bounds.contains((int) event.getX(), (int) event.getY())) return false;
        }
        return true;
    }

    /**
     * Applied to the frame's getPointTo. Zalo's screens subtract its y from the window's height to get their own,
     * so it includes the gap below the frame.
     */
    public static Point pointTo(View frame, Point point) {
        return isCompact(frame) ? new Point(point.x, point.y + bottomGap(frame)) : point;
    }

    /**
     * Start of onMeasure of the screens that size themselves from the window (media picker, photo viewer): the
     * height spec that fits them in the compact frame, or 0 to keep Zalo's size.
     */
    public static int fitHeight(View screen, int widthSpec, int heightSpec) {
        View frame = frameOf(screen);
        if (frame == null || !isCompact(frame) || View.MeasureSpec.getMode(widthSpec) != View.MeasureSpec.EXACTLY
            || View.MeasureSpec.getMode(heightSpec) != View.MeasureSpec.EXACTLY) return 0;
        return shrink(heightSpec, navigationOverlap(navigationBar(frame), bottomGap(frame)));
    }

    private static View frameOf(View view) {
        for (ViewParent parent = view.getParent(); parent instanceof View; parent = parent.getParent()) {
            if (FRAME.equals(parent.getClass().getName())) return (View) parent;
        }
        return null;
    }

    private static boolean isCompact(View frame) {
        return frame.getResources().getConfiguration().orientation != Configuration.ORIENTATION_LANDSCAPE
            && NezumiPrefs.bool(frame.getContext(), NezumiPrefs.COMPACT_MINI_CHAT, false);
    }

    private static int side(View frame) {
        return ZaloUi.px(frame.getContext(), SIDE_DP);
    }

    private static int bottomGap(View frame) {
        return bottomGap(frame.getMeasuredHeight(), keyboardShows(frame));
    }

    static int bottomGap(int frameHeight, boolean keyboard) {
        return keyboard ? 0 : Math.round(frameHeight * BOTTOM_FRACTION);
    }

    /** How much of the navigation bar still covers a frame that ends {@code gap} above the window's bottom. */
    static int navigationOverlap(int navigationBar, int gap) {
        return Math.max(0, navigationBar - gap);
    }

    @SuppressWarnings("deprecation")
    private static boolean keyboardShows(View frame) {
        WindowInsets insets = frame.getRootWindowInsets();
        if (insets == null) return false;
        if (Build.VERSION.SDK_INT >= 30) return insets.isVisible(WindowInsets.Type.ime());
        // The overlay may get no keyboard insets here; Zalo also reads the visible frame.
        Rect visible = new Rect();
        frame.getWindowVisibleDisplayFrame(visible);
        int height = frame.getRootView().getHeight();
        return height - insets.getStableInsetBottom() - visible.bottom > height * 0.15f;
    }

    @SuppressWarnings("deprecation")
    private static int navigationBar(View frame) {
        WindowInsets insets = frame.getRootWindowInsets();
        if (insets == null) return 0;
        return Build.VERSION.SDK_INT >= 30
            ? insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout()).bottom
            : insets.getStableInsetBottom();
    }

    private static int shrink(int spec, int by) {
        return View.MeasureSpec.makeMeasureSpec(Math.max(0, View.MeasureSpec.getSize(spec) - by),
            View.MeasureSpec.getMode(spec));
    }
}
