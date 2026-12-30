package app.southstar21.extension.x.navbar;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.os.Build;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.widget.LinearLayout;

import app.southstar21.extension.shared.bar.BarHost;

/**
 * What stands in X's page where its bar was: as wide as the page and as high as our bar, which is in it, and X's
 * line about an upload above it.
 */
@SuppressLint("ViewConstructor")
final class BarPlace extends LinearLayout implements ViewTreeObserver.OnPreDrawListener {
    final BarHost host;
    final UploadStrip strip;
    private final LiveBar bar;
    /** The bar asked for a frame since the last one. */
    private boolean asked;
    /**
     * What of the page's width is left free at its end, in px: X's post button gets the touches there, over which
     * the bar draws its own. Compose gives a touch to the topmost thing under it alone, so this has to be narrower.
     */
    private int free;
    /** The same as this view is measured for now. */
    private int laid;
    private WindowInsets insets;
    private int nav;

    BarPlace(Context context, LiveBar bar) {
        super(context);
        this.bar = bar;
        setOrientation(VERTICAL);
        setClipChildren(false);
        setClipToPadding(false);
        strip = new UploadStrip(context);
        // Over the blur, which reaches out of the bar below it.
        strip.setTranslationZ(1f);
        addView(strip, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        host = new BarHost(context);
        addView(host, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
    }

    void show(BarState now, int free) {
        // Compose measures this view for it right after.
        this.free = free;
        bar.show(now);
    }

    @Override
    public void onDescendantInvalidated(View child, View target) {
        asked = true;
        super.onDescendantInvalidated(child, target);
    }

    // What Android asks of the bar while X draws, measures and hands out touches: nothing in it may throw there.

    @Override
    protected void dispatchDraw(Canvas canvas) {
        int save = canvas.save();
        try {
            // Ends where the page ends, wherever X slides that: its side drawer lies beside it.
            canvas.clipRect(-freeLeft(), -FAR, wide() - freeLeft(), FAR);
            super.dispatchDraw(canvas);
            canvas.restoreToCount(save);
        } catch (Throwable t) {
            canvas.restoreToCount(save);
            NavBar.stopped("Drawing the bar", t);
        }
    }

    @Override
    protected void onMeasure(int width, int height) {
        try {
            // A pass of Android's own may come between, with the width from before: that one is no wider than the
            // page either.
            int room = getRootView().getWidth() - MeasureSpec.getSize(width);
            if (free <= room || laid > room) laid = Math.min(free, Math.max(0, room));
            super.onMeasure(laid == 0 ? width
                    : MeasureSpec.makeMeasureSpec(MeasureSpec.getSize(width) + laid, MeasureSpec.EXACTLY), height);
            if (laid != 0) setMeasuredDimension(getMeasuredWidth() - laid, getMeasuredHeight());
        } catch (Throwable t) {
            setMeasuredDimension(getDefaultSize(0, width), 0);
            NavBar.stopped("Measuring the bar", t);
        }
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        try {
            super.onLayout(changed, left, top, right + laid, bottom);
            holdStill();
        } catch (Throwable t) {
            NavBar.stopped("Placing the bar", t);
        }
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        try {
            return super.dispatchTouchEvent(event);
        } catch (Throwable t) {
            NavBar.stopped("Touching the bar", t);
            return false;
        }
    }

    /** Before the views in it, so this hears of a frame before the bar does. */
    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        getViewTreeObserver().addOnPreDrawListener(this);
        bar.standsIn(this);
    }

    @Override
    protected void onDetachedFromWindow() {
        getViewTreeObserver().removeOnPreDrawListener(this);
        bar.left(this);
        super.onDetachedFromWindow();
    }

    private static final int FAR = 1 << 16;

    /** As wide as the page: this view and what it leaves free. */
    private int wide() {
        return getWidth() + laid;
    }

    /** The end of the page is on the left in right to left languages. */
    private int freeLeft() {
        return getLayoutDirection() == LAYOUT_DIRECTION_RTL ? laid : 0;
    }

    /**
     * X slides its page aside for the drawer and moves it when another one opens, and lays our view out anew for
     * every step. The bar keeps clear of what is at the window's edges by where its host is laid out, and would
     * shrink away from an edge the page only slid to. So the host stays laid out where it is at rest, and its
     * translation takes it along.
     */
    private void holdStill() {
        int x = 0, y = 0;
        for (View v = this; v != null; ) {
            x += v.getLeft();
            y += v.getTop();
            ViewParent up = v.getParent();
            v = up instanceof View ? (View) up : null;
        }
        View root = getRootView();
        // At rest a page as wide as the window begins at its side. How far above its end X has the bar then is
        // noted for when the page isn't there; before that, it's the navigation bar.
        x -= freeLeft();
        int slidX = wide() == root.getWidth() ? x : 0, below = root.getHeight() - y - getHeight();
        if (slidX == 0) bar.below = below;
        int slidY = slidX == 0 ? 0 : (bar.below < 0 ? navigation() : bar.below) - below;
        moved = slidY != 0;
        int left = -slidX - freeLeft(), top = strip.getBottom() - slidY;
        if (strip.getLeft() != -freeLeft()) strip.offsetLeftAndRight(-freeLeft() - strip.getLeft());
        if (host.getLeft() != left) host.offsetLeftAndRight(left - host.getLeft());
        if (host.getTop() != top) host.offsetTopAndBottom(top - host.getTop());
        if (host.getTranslationX() != slidX) host.setTranslationX(slidX);
        if (host.getTranslationY() != slidY) host.setTranslationY(slidY);
    }

    /** The page is somewhere else than beside where it rests, as when X makes it smaller. */
    boolean moved;

    private int navigation() {
        WindowInsets now = getRootWindowInsets();
        // The same object until something about them changes.
        if (now != insets) {
            insets = now;
            nav = now == null ? 0 : Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                    ? now.getInsets(WindowInsets.Type.navigationBars()).bottom : now.getStableInsetBottom();
        }
        return nav;
    }

    @Override
    public boolean onPreDraw() {
        boolean own = asked;
        asked = false;
        try {
            holdStill();
        } catch (Throwable t) {
            NavBar.stopped("Following the page", t);
        }
        bar.beforeFrame(this, own);
        return true;
    }
}
