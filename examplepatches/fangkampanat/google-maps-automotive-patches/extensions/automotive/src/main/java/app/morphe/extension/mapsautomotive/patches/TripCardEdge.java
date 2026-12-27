package app.morphe.extension.mapsautomotive.patches;

import android.app.Activity;
import android.app.Application;
import android.graphics.Rect;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;

import org.json.JSONException;
import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/**
 * Maps' trip card (distance, arrival time and its row of buttons) at the edge of the map while the zoom buttons are
 * hidden: they were the buttons beside it. Part of "Zoom buttons", chosen in its Settings row.
 * <p>
 * Maps (26.11.300005.E) keeps a strip free beside its cards for the button column: {@code overlay_main_view_holder}, which
 * holds every card, ends where the strip starts, and the column lies over the strip from top to bottom. The two are in
 * different branches of the window, under one view a few levels up ({@link #screen}). Maps' layout stays as it is. The card alone is drawn the strip's width further out, so it keeps Maps' own distance to the edge:
 * <ul>
 * <li>its parents no longer clip it where they end;</li>
 * <li>a touch on the part beyond them reaches the column's view, which passes it on to the card.</li>
 * </ul>
 * The card is in Maps' place while a button of the column reaches down to it, a menu of the card is open, or the card is
 * not beside the strip (Maps' cards on the other side). Checked before each frame Maps draws, so the card never shows in
 * the wrong place first. One per MapsActivity window. Main thread only, except what the problem report reads.
 */
final class TripCardEdge implements ViewTreeObserver.OnPreDrawListener, ViewTreeObserver.OnGlobalLayoutListener, View.OnTouchListener {
    private static final String TAG = "MorpheZoomButtons";
    private static final String MAPS_ACTIVITY = "com.google.android.maps.MapsActivity";
    /** Maps' ids: the trip card, the place of the menus its buttons open, the button column. */
    private static final String CARD = "status_card_view", MENU = "menu_frame_view", COLUMN = "map_interaction_buttons_view";
    /** The free space above the card, and the widest strip that is the button column's (63 dp). */
    private static final float CLEAR_DP = 8, MAX_STRIP_DP = 110;

    /** Why the card is where it is, for the log and the report. */
    private static final String AT_EDGE = "at_edge", OFF = "off", NO_CARD = "no_card", NO_ID = "no_id", NO_STRIP = "no_strip",
            NOT_BESIDE = "not_beside", MENU_OPEN = "menu_open", BUTTONS = "buttons_beside", NO_COLUMN = "no_column",
            NO_TOUCH = "no_touch";
    private static boolean installed;
    private static volatile WeakReference<TripCardEdge> current = new WeakReference<>(null);
    private static volatile String state = NO_CARD;
    private static volatile int shiftPx, moves, touches;
    private static volatile boolean failed;

    private final Activity activity;
    private final View decor;
    private final int cardId, menuId, columnId;
    private final float dp;
    private View card, menu, column, touched;
    /** The nearest view that holds both the cards and the column; places are in its coordinates. */
    private ViewGroup screen;
    /** Maps' views that clipped the card at their edge, to set back. */
    private final List<ViewGroup> unclipped = new ArrayList<>();
    private boolean search = true, searchColumn = true;
    /** How far the card is moved, below 0 to the left. */
    private int moved;
    private final Rect at = new Rect(), target = new Rect(), area = new Rect(), spot = new Rect();
    private final int[] from = new int[2], to = new int[2];

    private TripCardEdge(Activity activity, View decor) {
        this.activity = activity;
        this.decor = decor;
        dp = activity.getResources().getDisplayMetrics().density;
        cardId = MapLayer.id(activity, CARD);
        menuId = MapLayer.id(activity, MENU);
        columnId = MapLayer.id(activity, COLUMN);
    }

    /** At the start of MapsActivity's onCreate: follows Maps' screens from then on. */
    static void install(Activity activity) {
        if (installed || !SafeMode.on(activity, SafeMode.ZOOM_BUTTONS)) return;
        installed = true;
        activity.getApplication().registerActivityLifecycleCallbacks(new Lifecycle());
    }

    private static final class Lifecycle implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityResumed(Activity activity) {
            if (!MAPS_ACTIVITY.equals(activity.getClass().getName())) return;
            try {
                View decor = activity.getWindow().peekDecorView();
                TripCardEdge known = current.get();
                if (decor == null || known != null && known.decor == decor) return;
                TripCardEdge edge = new TripCardEdge(activity, decor);
                if (edge.cardId == 0 || edge.menuId == 0 || edge.columnId == 0) {
                    state = NO_ID;
                    ReportLog.w(TAG, "trip card stays in Maps' place: Maps has no " + (edge.cardId == 0 ? CARD : edge.menuId == 0 ? MENU : COLUMN));
                    return;
                }
                // The window's views hold it through these listeners.
                decor.getViewTreeObserver().addOnGlobalLayoutListener(edge);
                decor.getViewTreeObserver().addOnPreDrawListener(edge);
                current = new WeakReference<>(edge);
            } catch (Throwable error) {
                ReportLog.w(TAG, "trip card not followed", error);
            }
        }

        @Override public void onActivityCreated(Activity activity, Bundle state) { }
        @Override public void onActivityStarted(Activity activity) { }
        @Override public void onActivityPaused(Activity activity) { }
        @Override public void onActivityStopped(Activity activity) { }
        @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) { }
        @Override public void onActivityDestroyed(Activity activity) { }
    }

    /** After a new choice in Settings: the card moves at the next frame, which this asks for. */
    static void refresh() {
        TripCardEdge edge = current.get();
        if (edge != null) edge.decor.postInvalidateOnAnimation();
    }

    /**
     * After each layout Maps measures the card on the screen and centers the map in the room it leaves (26.11.300005.E:
     * {@code hzm.a}, a listener as this one, added later). It finds the card in Maps' place: the shift would move the
     * map. {@link #onPreDraw} puts the shift back before the same frame is drawn.
     */
    @Override
    public void onGlobalLayout() {
        search = searchColumn = true;
        if (card != null && moved != 0) card.setTranslationX(0);
    }

    @Override
    public boolean onPreDraw() {
        if (failed) return true;
        try {
            place();
        } catch (Throwable error) {
            failed = true;
            ReportLog.w(TAG, "trip card not placed, it stays in Maps' place", error);
            back();
        }
        return true;
    }

    private void place() {
        int shift = 0;
        String now = OFF;
        if (ZoomButtons.cardMayMove(activity)) {
            now = check();
            if (now.equals(AT_EDGE)) shift = target.left - at.left;
        }
        if (shift == 0) {
            back();
        } else {
            unclip(shift);
            // Again after each layout: onGlobalLayout and Maps' own rules for its cards set it to none.
            if (card.getTranslationX() != shift) card.setTranslationX(shift);
            moved = shift;
        }
        // Menus and pages open and close with the owner's taps: a line each, none per frame.
        if (now.equals(state) && shift == shiftPx) return;
        if (shift != 0) moves++;
        state = now;
        shiftPx = shift;
        ReportLog.i(TAG, "trip card " + (shift != 0 ? "moved " + shift + " px to the edge" : "in Maps' place: " + now));
    }

    /** Whether the card can go to the edge now ({@link #AT_EDGE}, with {@link #at} and {@link #target} set), or why not. */
    private String check() {
        ViewGroup holder = MapLayer.belowCards(activity);
        if (holder == null || !(holder.getParent() instanceof ViewGroup)) return NO_CARD;
        if (card == null || !card.isShown() || card.getRootView() != decor) {
            // Only after a layout: no search in every frame while there is no guidance.
            if (!search) return NO_CARD;
            search = false;
            View found = shown(holder, cardId);
            if (found != card) back();
            card = found;
            if (card == null) return NO_CARD;
            menu = null;
            for (Object v = card.getParent(); menu == null && v != holder; v = ((View) v).getParent()) menu = ((View) v).findViewById(menuId);
        }
        ViewGroup cards = (ViewGroup) holder.getParent();
        if (card.getHeight() == 0 || !(cards.getParent() instanceof ViewGroup)) return NO_CARD;
        int right = ((View) cards.getParent()).getWidth() - cards.getRight(), left = cards.getLeft(), width = Math.max(right, left);
        if (width <= 0 || width > MAX_STRIP_DP * dp) return NO_STRIP;
        if (!findColumn(cards)) return NO_COLUMN;
        // Places as laid out, in [screen]: Maps' cards and buttons slide and fade while they come and go.
        if (!locate(card, screen, at) || !locate(cards, screen, area)) return NO_CARD;
        int gap = right >= left ? area.right - at.right : at.left - area.left;
        if (gap < 0 || gap > width) return NOT_BESIDE;
        // Laid out over the card's place in Maps, up to the top: it would stand beside the shifted card.
        if (menu != null && draws(menu, 0, 0, null)) return MENU_OPEN;
        target.set(at);
        target.offset(right >= left ? width : -width, 0);
        // Whatever Maps draws over its cards: the column's buttons.
        area.set(target);
        area.top -= Math.round(CLEAR_DP * dp);
        for (View under = cards; under != screen; under = (View) under.getParent()) {
            ViewGroup parent = (ViewGroup) under.getParent();
            for (int i = parent.indexOfChild(under) + 1; i < parent.getChildCount(); i++) {
                View over = parent.getChildAt(i);
                if (locate(over, screen, spot) && draws(over, spot.left, spot.top, area)) return BUTTONS;
            }
        }
        return touchable() ? AT_EDGE : NO_TOUCH;
    }

    /** Finds the shown column and the nearest view that holds it and [cards]; false without one. */
    private boolean findColumn(ViewGroup cards) {
        if (column != null && column.getRootView() == decor && column.isShown() && holds(screen, cards) && holds(screen, column)) return true;
        // Only after a layout, which a view shown again brings too.
        if (!searchColumn) return false;
        searchColumn = false;
        View found = shown(decor, columnId);
        if (found == null) return false;
        ViewParent both = cards.getParent();
        while (both instanceof ViewGroup && !holds((ViewGroup) both, found)) both = both.getParent();
        if (!(both instanceof ViewGroup)) return false;
        // Maps sets no touch listener on this view (26.11.300005.E).
        if (found != column) found.setOnTouchListener(this);
        column = found;
        screen = (ViewGroup) both;
        return true;
    }

    private static boolean holds(ViewGroup outer, View inner) {
        for (ViewParent v = inner.getParent(); v != null; v = v.getParent()) if (v == outer) return true;
        return false;
    }

    /** Whether the column's view covers the part of the card beyond its parents, and passes touches on from there. */
    private boolean touchable() {
        if (!column.isEnabled()) return false;
        // From [start] to [end] a touch reaches the card through its parents.
        int start = target.left, end = target.right;
        for (View parent = (View) card.getParent(); parent != screen; parent = (View) parent.getParent()) {
            if (!locate(parent, screen, area)) return false;
            start = Math.max(start, area.left);
            end = Math.min(end, area.right);
        }
        return locate(column, screen, area) && area.top <= target.top && area.bottom >= target.bottom
                && (end == target.right || area.left <= end && area.right >= target.right)
                && (start == target.left || area.right >= start && area.left <= target.left);
    }

    /** The parents that end before the shifted card no longer cut it off there. */
    private void unclip(int shift) {
        int left = card.getLeft() + shift, right = card.getRight() + shift;
        View child = (View) card.getParent();
        while (child.getParent() instanceof ViewGroup) {
            if (left >= 0 && right <= child.getWidth()) return;
            ViewGroup parent = (ViewGroup) child.getParent();
            if (parent.getClipChildren()) {
                parent.setClipChildren(false);
                unclipped.add(parent);
            }
            left += child.getLeft();
            right += child.getLeft();
            child = parent;
        }
    }

    /** The card in Maps' place, its parents as Maps had them. */
    private void back() {
        if (card != null && moved != 0) card.setTranslationX(0);
        moved = 0;
        for (ViewGroup parent : unclipped) parent.setClipChildren(true);
        unclipped.clear();
    }

    /** A touch in the column's strip that no button took: the shifted card's, when it is on it. */
    @Override
    public boolean onTouch(View view, MotionEvent event) {
        try {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                touched = null;
                if (moved == 0 || card == null || !card.isShown() || card.getRootView() != view.getRootView()) return false;
                view.getLocationInWindow(from);
                card.getLocationInWindow(to);
                float x = event.getX() + from[0] - to[0], y = event.getY() + from[1] - to[1];
                if (x < 0 || y < 0 || x >= card.getWidth() || y >= card.getHeight()) return false;
                touched = card;
            }
            View receiver = touched;
            if (receiver == null) return false;
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) touched = null;
            view.getLocationInWindow(from);
            receiver.getLocationInWindow(to);
            MotionEvent copy = MotionEvent.obtain(event);
            boolean taken;
            try {
                copy.offsetLocation(from[0] - to[0], from[1] - to[1]);
                taken = receiver.dispatchTouchEvent(copy);
            } finally {
                copy.recycle();
            }
            if (action != MotionEvent.ACTION_DOWN) return true;
            // As in Maps: a touch the card does not take goes on to the map.
            if (taken) touches++;
            else touched = null;
            return taken;
        } catch (Throwable error) {
            touched = null;
            ReportLog.w(TAG, "touch not passed to the trip card", error);
            return false;
        }
    }

    /** [view]'s place in [root], which holds it, as laid out, without shifts; false when it is not in there. */
    private static boolean locate(View view, View root, Rect place) {
        int left = 0, top = 0;
        for (View v = view; v != root; v = (View) v.getParent()) {
            if (!(v.getParent() instanceof View)) return false;
            left += v.getLeft() - ((View) v.getParent()).getScrollX();
            top += v.getTop() - ((View) v.getParent()).getScrollY();
        }
        place.set(left, top, left + view.getWidth(), top + view.getHeight());
        return true;
    }

    /** Whether [view], laid out at [left], [top], shows something in [area] (anywhere when null): groups by what they hold. */
    private static boolean draws(View view, int left, int top, Rect area) {
        if (view.getVisibility() != View.VISIBLE) return false;
        boolean inside = view.getWidth() > 0 && view.getHeight() > 0
                && (area == null || area.intersects(left, top, left + view.getWidth(), top + view.getHeight()));
        if (!(view instanceof ViewGroup)) return inside;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (draws(child, left + child.getLeft() - group.getScrollX(), top + child.getTop() - group.getScrollY(), area)) return true;
        }
        return false;
    }

    /** The first shown view with [id] under [view], parents before their children. */
    private static View shown(View view, int id) {
        if (view.getVisibility() != View.VISIBLE) return null;
        if (view.getId() == id) return view;
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            View found = shown(group.getChildAt(i), id);
            if (found != null) return found;
        }
        return null;
    }

    /** For the problem report. */
    static JSONObject report() throws JSONException {
        return new JSONObject()
                .put("state", state)
                .put("shift_px", shiftPx)
                .put("moves", moves)
                .put("touches", touches)
                .put("failed", failed);
    }
}
