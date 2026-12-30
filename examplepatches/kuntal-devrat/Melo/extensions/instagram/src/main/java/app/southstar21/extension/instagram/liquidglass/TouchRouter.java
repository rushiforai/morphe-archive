package app.southstar21.extension.instagram.liquidglass;

import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.Window;
import app.southstar21.extension.shared.liquidglass.GlassTouchRouter;

/**
 * Instagram's swipe navigation (feed / camera / DMs) intercepts horizontal drags at the
 * activity level and ignores requestDisallowInterceptTouchEvent, so a drag on the tab bar
 * would page the whole app instead of gliding the lens (see {@link GlassTouchRouter}).
 * <p>
 * With Switch after the glide on, a quick tap on another tab is cancelled for Instagram too, and
 * the lens opens that tab with a click (its click listener only) once the drop has glided there.
 * Finger travel shrinks or hides the bar only once something under the finger really scrolled.
 */
final class TouchRouter extends GlassTouchRouter<LiquidGlassLens> {
    private final int[] location = new int[2];
    /**
     * Something in the window scrolled since the travel was last counted. Finger travel alone
     * also came from pages that don't scroll, the end of a list, carousels and pinches.
     */
    private boolean scrolled;
    /**
     * The views under the point the gesture started on, and where each was on screen when the
     * travel was last counted. Pages that scroll by moving their views (Profile's header and
     * grid) don't report a scroll; one of those views moving with the finger counts as one.
     */
    private final java.util.ArrayList<View> touched = new java.util.ArrayList<>();
    private int[] touchedY = new int[0];
    /** Compose draws a whole page in one view, which neither moves nor reports its scrolls. */
    private boolean touchedCompose;
    /**
     * The gesture started on a bottom sheet (comments, share) or on the dim area around it.
     * Scrolling a sheet's list moves the sheet, not the page, so it never shrinks or hides the bar.
     */
    private boolean touchedSheet;
    /** Instagram's bottom sheet ids, resolved once: its container, panel and dimmer. 0 when missing. */
    private int sheetHost = -1, sheetPanel, sheetDimmer;

    private TouchRouter(Window.Callback window, LiquidGlassLens lens) {
        super(window, lens);
    }

    /**
     * A router for a view (the settings preview) rather than a window: the view calls
     * {@link #dispatchTouchEvent} from its own, with {@code original} its super method.
     */
    TouchRouter(Dispatch original, LiquidGlassLens lens) {
        super(original, lens);
    }

    /** Routes {@code window}'s touches through {@code lens}, once per window. */
    static void install(Window window, LiquidGlassLens lens) {
        TouchRouter router = install(window, lens, original -> new TouchRouter(original, lens));
        if (router == null) return;
        // Told on the frame after anything in the window scrolled (a list, a feed, a page).
        window.getDecorView().getViewTreeObserver().addOnScrollChangedListener(() -> router.scrolled = true);
    }

    @Override
    protected void onGestureStart(MotionEvent event) {
        scrolled = false;
        findTouched(event.getRawX(), event.getRawY());
    }

    /**
     * A quick tap on another tab: Instagram sees the press cancelled and the lens opens the tab
     * once the drop has glided there. A press held past the long press time may already have done
     * something in Instagram, so its lift goes through.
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
        noteTouchedPlaces();
        return true;
    }

    /** A view under the gesture's start moved on screen since the travel was last counted. */
    private boolean touchedMoved() {
        // In Compose the finger's travel counts as it is.
        if (touchedCompose) return true;
        float slop = 2 * lens.getResources().getDisplayMetrics().density;
        for (int i = 0; i < touched.size(); i++) {
            View view = touched.get(i);
            if (!view.isAttachedToWindow()) continue;
            view.getLocationOnScreen(location);
            if (Math.abs(location[1] - touchedY[i]) > slop) return true;
        }
        return false;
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
        touchedSheet = false;
        android.content.Context context = lens.getContext();
        while (!(context instanceof android.app.Activity) && context instanceof android.content.ContextWrapper) {
            context = ((android.content.ContextWrapper) context).getBaseContext();
        }
        if (sheetHost == -1 && context instanceof android.app.Activity) {
            android.app.Activity activity = (android.app.Activity) context;
            sheetHost = app.southstar21.extension.instagram.IgIds.find(activity, "bottom_sheet_container");
            sheetPanel = app.southstar21.extension.instagram.IgIds.find(activity, "layout_container_bottom_sheet");
            sheetDimmer = app.southstar21.extension.instagram.IgIds.find(activity, "background_dimmer");
        }
        if (window != null && lens.isAttachedToWindow()) collectTouched(lens.getRootView(), x, y);
        noteTouchedPlaces();
    }

    private void collectTouched(View view, float x, float y) {
        // Our own layers over the page (the selection, the bands behind the bar and the header)
        // don't move with it, and the bar moves on its own.
        if (touched.size() >= 64 || !view.isShown() || view instanceof LiquidGlassLens
                || view instanceof EdgeBlurView || view == lens.barView()) {
            return;
        }
        view.getLocationOnScreen(location);
        if (x < location[0] || y < location[1] || x >= location[0] + view.getWidth()
                || y >= location[1] + view.getHeight()) {
            return;
        }
        touched.add(view);
        if (view.getClass().getName().contains("ComposeView")) touchedCompose = true;
        if (isSheet(view)) touchedSheet = true;
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = group.getChildCount() - 1; i >= 0; i--) collectTouched(group.getChildAt(i), x, y);
        }
    }

    /** A sheet's panel or dimmer, or any other child of the sheet container (the panel under another id). */
    private boolean isSheet(View view) {
        int id = view.getId();
        if (id == View.NO_ID) return false;
        if ((sheetPanel != 0 && id == sheetPanel) || (sheetDimmer != 0 && id == sheetDimmer)) return true;
        android.view.ViewParent parent = view.getParent();
        return sheetHost > 0 && parent instanceof View && ((View) parent).getId() == sheetHost;
    }
}
