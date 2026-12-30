package app.southstar21.extension.shared.bar;

import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.Window;
import app.southstar21.extension.shared.liquidglass.GlassTouchRouter;

/**
 * An app with pages side by side may intercept horizontal drags high up in its window and
 * ignore requestDisallowInterceptTouchEvent, so a drag on the tab bar
 * would page the whole app instead of gliding the lens (see {@link GlassTouchRouter}).
 * <p>
 * With Switch after the glide on, a quick tap on another tab is cancelled for the app too, and
 * the lens opens that tab with a click (its click listener only) once the drop has glided there.
 * Finger travel shrinks or hides the bar only once something under the finger really scrolled.
 */
final class TouchRouter extends GlassTouchRouter<GlassLens> {
    private final int[] location = new int[2];
    /**
     * Something in the window scrolled since the travel was last counted. Finger travel alone
     * also came from pages that don't scroll, the end of a list, carousels and pinches.
     */
    private boolean scrolled;
    /**
     * The views under the point the gesture started on, and where each was on screen when the
     * travel was last counted. Pages that scroll by moving their views (a header and
     * grid under it) don't report a scroll; one of those views moving with the finger counts as one.
     */
    private final java.util.ArrayList<View> touched = new java.util.ArrayList<>();
    private int[] touchedY = new int[0];
    /** Compose draws a whole page in one view, which neither moves nor reports its scrolls. */
    private boolean touchedCompose;
    /** Whether anything there can scroll at all: 0 not asked yet in this gesture, 1 yes, -1 no. */
    private int composeScrolls;
    private final Flick flick = new Flick();
    /**
     * The gesture started on a bottom sheet (comments, share) or on the dim area around it.
     * Scrolling a sheet's list moves the sheet, not the page, so it never shrinks or hides the bar.
     */
    private boolean touchedSheet;

    private TouchRouter(Window.Callback window, GlassLens lens) {
        super(window, lens);
    }

    /**
     * A router for a view (the settings preview) rather than a window: the view calls
     * {@link #dispatchTouchEvent} from its own, with {@code original} its super method.
     */
    TouchRouter(Dispatch original, GlassLens lens) {
        super(original, lens);
    }

    /** Routes {@code window}'s touches through {@code lens}, once per window. */
    static void install(Window window, GlassLens lens) {
        TouchRouter router = install(window, lens, original -> new TouchRouter(original, lens));
        if (router == null) return;
        // Told on the frame after anything in the window scrolled (a list, a feed, a page).
        window.getDecorView().getViewTreeObserver().addOnScrollChangedListener(router::pageScrolled);
    }

    private void pageScrolled() {
        scrolled = true;
        float dy = flick.take(android.os.SystemClock.uptimeMillis());
        if (dy != 0f) lens.onContentScroll(dy);
    }

    @Override
    protected void onTouch(MotionEvent event) {
        if (window == null) return;
        lens.touched();
        lens.touchSide(event);
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) flick.down(event.getRawX(), event.getRawY());
        else if (action == MotionEvent.ACTION_POINTER_DOWN || action == MotionEvent.ACTION_CANCEL) flick.settle();
        else if (action == MotionEvent.ACTION_UP) lifted(event);
    }

    /** A quick flick may end before its travel counted (see {@link #countTravel}). */
    private void lifted(MotionEvent event) {
        if (touchedSheet || lens.claimedDown()) return;
        float dy = flick.up(event.getRawX(), event.getRawY(), 24 * lens.getResources().getDisplayMetrics().density);
        if (dy == 0f) return;
        // Back up always brings the bar back: at the top of a list nothing is left to scroll with it.
        if (dy > 0f || scrolled || touchedMoved()) lens.onContentScroll(dy);
        // Compose may have said its page can't scroll a moment before it did.
        else flick.owe(dy, android.os.SystemClock.uptimeMillis());
    }

    @Override
    protected void onGestureStart(MotionEvent event) {
        scrolled = false;
        findTouched(event.getRawX(), event.getRawY());
    }

    /**
     * A quick tap on another tab: the app sees the press cancelled and the lens opens the tab
     * once the drop has glided there. A press held past the long press time may already have done
     * something in the app, so its lift goes through.
     */
    @Override
    protected boolean takeTap(MotionEvent up) {
        return up.getEventTime() - up.getDownTime() < ViewConfiguration.getLongPressTimeout()
                && lens.deferTapOnOtherTab();
    }

    @Override
    protected boolean countTravel() {
        // Only once something really scrolled with it (the settings preview has no window and
        // no list of its own: its drags count as they are).
        if (touchedSheet) return false;
        if (!scrolled && window != null && !touchedMoved()) return false;
        scrolled = false;
        flick.settle();
        noteTouchedPlaces();
        return true;
    }

    /** A view under the gesture's start moved on screen since the travel was last counted. */
    private boolean touchedMoved() {
        // In Compose the finger's travel counts as it is, on a page that can scroll.
        if (touchedCompose && composeCanScroll()) return true;
        float slop = 2 * lens.getResources().getDisplayMetrics().density;
        for (int i = 0; i < touched.size(); i++) {
            View view = touched.get(i);
            if (!view.isAttachedToWindow()) continue;
            view.getLocationOnScreen(location);
            if (Math.abs(location[1] - touchedY[i]) > slop) return true;
        }
        return false;
    }

    /**
     * Asked once a gesture, when the finger has gone far enough: Compose goes through its page for it, and
     * answers for the spot of the last down it was given.
     */
    private boolean composeCanScroll() {
        if (composeScrolls == 0) composeScrolls = findScrolling() ? 1 : -1;
        return composeScrolls > 0;
    }

    private boolean findScrolling() {
        try {
            for (int i = 0; i < touched.size(); i++) {
                View view = touched.get(i);
                if (view.isAttachedToWindow() && BarKit.app().canScroll(view)) return true;
            }
            return false;
        } catch (Throwable t) {
            // No answer: the travel counts.
            return true;
        }
    }

    private void noteTouchedPlaces() {
        if (touchedY.length != touched.size()) touchedY = new int[touched.size()];
        for (int i = 0; i < touched.size(); i++) {
            touched.get(i).getLocationOnScreen(location);
            touchedY[i] = location[1];
        }
    }

    /** Collects the shown views of the window under a point on screen (see {@link #touched}). */
    private void findTouched(float x, float y) {
        touched.clear();
        touchedCompose = false;
        composeScrolls = 0;
        touchedSheet = false;
        if (window != null && lens.isAttachedToWindow()) collectTouched(lens.getRootView(), x, y);
        noteTouchedPlaces();
    }

    private void collectTouched(View view, float x, float y) {
        // Our own layers over the page (the selection, the bands behind the bar and the header)
        // don't move with it, and the bar moves on its own.
        if (touched.size() >= 64 || !view.isShown() || view instanceof GlassLens
                || view instanceof EdgeBlurView || view == lens.barView()) {
            return;
        }
        view.getLocationOnScreen(location);
        if (x < location[0] || y < location[1] || x >= location[0] + view.getWidth()
                || y >= location[1] + view.getHeight()) {
            return;
        }
        touched.add(view);
        if (BarKit.app().scrollsInside(view)) touchedCompose = true;
        if (BarKit.app().isSheet(view)) touchedSheet = true;
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = group.getChildCount() - 1; i >= 0; i--) collectTouched(group.getChildAt(i), x, y);
        }
    }
}
