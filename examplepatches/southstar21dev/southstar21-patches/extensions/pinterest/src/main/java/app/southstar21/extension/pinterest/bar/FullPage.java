package app.southstar21.extension.pinterest.bar;

import android.annotation.TargetApi;
import android.graphics.Rect;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import app.southstar21.extension.pinterest.PinterestHooks;
import app.southstar21.extension.pinterest.Res;
import app.southstar21.extension.shared.bar.FloatingBar;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Lets the pins go on to the screen's edges while the floating bar is there. Pinterest ends its pages at the
 * status bar and at the gesture hint, and paints a strip of the page's color over both.
 * <p>
 * Only a page's list grows, by exactly those strips, and gets as much more padding: everything on the page, and
 * the list at rest, stays where Pinterest put it. A list with something fixed over it (a toolbar, tabs) keeps
 * its top. The strip at the bottom is see-through while the bar is over it, and the bar's blur covers it.
 * Anything it doesn't know stays as it is, and {@link #stop} puts all of it back.
 */
@TargetApi(29) // The oldest Android this Pinterest runs on.
final class FullPage {
    private static final String LIST = "androidx.recyclerview.widget.RecyclerView";
    private static final String[] SHEETS = {"ModalContainer", "AlertContainer"};
    private static final Rect FROM_ITS_START = new Rect(0, 0, 100_000, 100_000);
    private static final int MAX_DEPTH = 40, MAX_SKIPPED = 3;
    /** How far below the status bar something fixed counts as over the list's start. */
    private static final int HEADER_DP = 24;

    private final PageHost host;
    private final List<Grown> lists = new ArrayList<>();
    /** What was unclipped for them, and what it clipped before. */
    private final Map<ViewGroup, Boolean> clippedChildren = new WeakHashMap<>(), clippedPadding = new WeakHashMap<>();
    /** Around them, and no longer clipped by what they're in: whether we end them at their own start. */
    private final Map<ViewGroup, Boolean> around = new WeakHashMap<>();
    private final ViewTreeObserver.OnGlobalLayoutListener laidOut = () -> look = true;
    private final int[] at = new int[2];
    /** Something was laid out since the pages were last looked through. */
    private boolean look = true;
    private boolean stopped;
    private int skipped;
    private ViewGroup pages;
    private View statusStrip, gestureStrip, windowStrip;
    private boolean relaid;

    /** A list that goes further than Pinterest lets it, and by how much. */
    private static final class Grown {
        final WeakReference<ViewGroup> list;
        final WeakReference<View> page;
        final boolean clipToPadding;
        int top, bottom;
        /** The padding it was left with: any other by now is Pinterest's. */
        int paddingTop, paddingBottom;
        /** Its parent doesn't let it out: it stays as it was. */
        boolean refused;

        Grown(ViewGroup list, View page) {
            this.list = new WeakReference<>(list);
            this.page = new WeakReference<>(page);
            clipToPadding = list.getClipToPadding();
            paddingTop = list.getPaddingTop();
            paddingBottom = list.getPaddingBottom();
        }
    }

    FullPage(PageHost host) {
        this.host = host;
        host.getViewTreeObserver().addOnGlobalLayoutListener(laidOut);
    }

    /**
     * Before each frame.
     *
     * @param barThere the floating bar is on this page, not only out of the way
     * @return whether a list has another place now, so this frame would still show the old one
     */
    boolean frame(FloatingBar bar, boolean barThere) {
        if (stopped) return false;
        try {
            relaid = false;
            if (look) {
                look = false;
                lookThrough();
            }
            for (int i = 0; i < lists.size(); i++) keep(lists.get(i));
            boolean clear = barThere && !sheetOpen();
            veil(gestureStrip, clear);
            veil(windowStrip, clear);
            bar.setTopEdge(barThere && pinsAtTop() ? statusStrip.getHeight() : 0);
        } catch (Throwable t) {
            Log.e(PinterestHooks.TAG, "The pages end where Pinterest ends them", t);
            bar.setTopEdge(0);
            stop();
            return false;
        }
        skipped = relaid ? skipped + 1 : 0;
        return relaid && skipped <= MAX_SKIPPED;
    }

    /** Everything as Pinterest had it. */
    void stop() {
        if (stopped) return;
        stopped = true;
        host.getViewTreeObserver().removeOnGlobalLayoutListener(laidOut);
        for (Grown one : lists) {
            ViewGroup list = one.list.get();
            if (list == null) continue;
            try {
                grow(one, list, 0, 0);
                list.setClipToPadding(one.clipToPadding);
            } catch (Throwable t) {
                Log.e(PinterestHooks.TAG, "A list kept its place", t);
            }
        }
        lists.clear();
        for (Map.Entry<ViewGroup, Boolean> one : around.entrySet()) {
            if (one.getKey() != null) endAtStart(one.getKey(), one.getValue(), false);
        }
        around.clear();
        for (Map.Entry<ViewGroup, Boolean> one : clippedChildren.entrySet()) {
            if (one.getKey() != null) one.getKey().setClipChildren(one.getValue());
        }
        for (Map.Entry<ViewGroup, Boolean> one : clippedPadding.entrySet()) {
            if (one.getKey() != null) one.getKey().setClipToPadding(one.getValue());
        }
        veil(gestureStrip, false);
        veil(windowStrip, false);
    }

    // region Which lists

    private void lookThrough() {
        View window = host.getRootView();
        statusStrip = Res.find(window, "status_bar_background");
        gestureStrip = Res.find(window, "navigation_bar_background");
        windowStrip = window.findViewById(android.R.id.navigationBarBackground);
        View container = Res.find(host, "main_container");
        pages = container instanceof ViewGroup ? (ViewGroup) container : null;
        for (int i = lists.size() - 1; i >= 0; i--) if (lists.get(i).list.get() == null) lists.remove(i);
        if (pages == null || statusStrip == null || gestureStrip == null) return;
        // Not the whole window: where its edges are isn't the pages' to know.
        if (place(host) != 0 || host.getHeight() != window.getHeight()) return;
        for (int i = 0; i < pages.getChildCount(); i++) {
            View page = pages.getChildAt(i);
            if (page.getVisibility() == View.VISIBLE) find(page, page, 0);
        }
        for (Map.Entry<ViewGroup, Boolean> one : around.entrySet()) {
            ViewGroup group = one.getKey();
            if (group != null) one.setValue(endAtStart(group, one.getValue(), !holdsPinsAtTop(group)));
        }
    }

    /**
     * What scrolls up out of {@code group}, like a board's title, ends where the group starts: unclipped for a
     * list that only goes further at the bottom, it would show behind the status bar.
     *
     * @param ours whether it ends there because of us
     * @return whether it does now
     */
    private static boolean endAtStart(ViewGroup group, boolean ours, boolean end) {
        if (ours == end || !ours && group.getClipBounds() != null) return ours;
        group.setClipBounds(end ? FROM_ITS_START : null);
        return end;
    }

    /** Whether a list in {@code group} goes up under the status bar. */
    private boolean holdsPinsAtTop(ViewGroup group) {
        for (int i = 0; i < lists.size(); i++) {
            Grown one = lists.get(i);
            if (one.top == 0) continue;
            for (Object v = one.list.get(); v instanceof View; v = ((View) v).getParent()) if (v == group) return true;
        }
        return false;
    }

    private void find(View view, View page, int depth) {
        if (!(view instanceof ViewGroup) || depth > MAX_DEPTH) return;
        ViewGroup group = (ViewGroup) view;
        if (group.getClass().getName().equals(LIST)) {
            fit(group, page);
            return;
        }
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.getVisibility() == View.VISIBLE) find(child, page, depth + 1);
        }
    }

    private Grown known(ViewGroup list) {
        for (int i = 0; i < lists.size(); i++) if (lists.get(i).list.get() == list) return lists.get(i);
        return null;
    }

    /** Lets {@code list} go as far as it may where it is now. */
    private void fit(ViewGroup list, View page) {
        Grown one = known(list);
        ViewGroup.LayoutParams lp = list.getLayoutParams();
        if (one == null) {
            if (!(list.getParent() instanceof LinearLayout || list.getParent() instanceof FrameLayout)) return;
            if (!(lp instanceof ViewGroup.MarginLayoutParams) || lp.height != ViewGroup.LayoutParams.MATCH_PARENT) return;
            // A pin's own page is laid out around its picture.
            if (((View) list.getParent()).getId() == Res.id(list.getContext(), "closeup_recycler_view", "id")) return;
        } else if (one.refused) {
            return;
        }
        ViewGroup parent = (ViewGroup) list.getParent();
        int window = host.getHeight(), top = place(parent), end = top + parent.getHeight();
        for (View v = parent; v != pages; v = (View) v.getParent()) end = Math.min(end, place(v) + v.getHeight());
        int up = 0, down = 0;
        // Not the rows of pictures inside a page.
        if (parent.getWidth() > host.getWidth() / 2 && end - top > window / 3) {
            if (reaches(top, statusStrip.getHeight()) && !covered(parent, top)) up = top + parent.getPaddingTop();
            if (reaches(window - end, gestureStrip.getHeight())) down = window - end + parent.getPaddingBottom();
        }
        if (one == null) {
            if (up == 0 && down == 0) return;
            one = new Grown(list, page);
            lists.add(one);
        } else if (!list.isLayoutRequested() && list.isLaidOut() && !inPlace(list, one)) {
            one.refused = true;
            up = down = 0;
        }
        if (up > 0 || down > 0) unclip(parent);
        grow(one, list, up, down);
    }

    /** Whether a list {@code gap} px from the screen's edge ends right at Pinterest's strip there. */
    static boolean reaches(int gap, int strip) {
        return strip > 0 && gap == strip;
    }

    private static boolean inPlace(ViewGroup list, Grown one) {
        ViewGroup parent = (ViewGroup) list.getParent();
        return list.getTop() == parent.getPaddingTop() - one.top
                && list.getBottom() == parent.getHeight() - parent.getPaddingBottom() + one.bottom;
    }

    /** Whether something fixed stands over the start of the list in {@code from}: tabs, a header, a toolbar. */
    private boolean covered(View from, int top) {
        int below = top + Math.round(HEADER_DP * host.getResources().getDisplayMetrics().density);
        for (View v = from; v != pages; v = (View) v.getParent()) {
            ViewGroup parent = (ViewGroup) v.getParent();
            if (parent == pages) return false;
            for (int i = 0; i < parent.getChildCount(); i++) {
                View other = parent.getChildAt(i);
                if (other == v || other.getVisibility() != View.VISIBLE || other.getAlpha() == 0f) continue;
                // A whole page, or a button that floats, is no header.
                if (other.getHeight() == 0 || other.getHeight() > host.getHeight() / 2) continue;
                if (other.getWidth() <= host.getWidth() / 2) continue;
                int y = place(other);
                if (y < below && y + other.getHeight() > 0) return true;
            }
        }
        return false;
    }

    /** Where {@code view} is laid out in its window: a page sliding in counts as there. */
    private static int place(View view) {
        int y = 0;
        for (View v = view; ; ) {
            y += v.getTop();
            ViewParent parent = v.getParent();
            if (!(parent instanceof View)) return y;
            v = (View) parent;
            y -= v.getScrollY();
        }
    }

    // endregion

    // region Their place

    private void grow(Grown one, ViewGroup list, int top, int bottom) {
        if (top == one.top && bottom == one.bottom) return;
        int start = own(list.getPaddingTop(), one.paddingTop, one.top);
        int end = own(list.getPaddingBottom(), one.paddingBottom, one.bottom);
        int moved = top - one.top;
        ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) list.getLayoutParams();
        lp.topMargin -= moved;
        lp.bottomMargin -= bottom - one.bottom;
        one.top = top;
        one.bottom = bottom;
        if (top > 0 || bottom > 0) list.setClipToPadding(false);
        // Nothing around it clips any more: under a header its pins still end where it starts.
        list.setClipBounds(top == 0 && bottom > 0 ? FROM_ITS_START : null);
        pad(one, list, start + top, end + bottom);
        // Its start is that much further up: what it shows stays where it was.
        if (moved != 0 && list.getChildCount() > 0) list.scrollBy(0, -moved);
        list.setLayoutParams(lp);
        relaid = true;
    }

    /** The padding Pinterest wants, of {@code now}: {@code added} is in it, unless that one set it since. */
    static int own(int now, int left, int added) {
        return now == left ? now - added : now;
    }

    private static void pad(Grown one, ViewGroup list, int top, int bottom) {
        one.paddingTop = top;
        one.paddingBottom = bottom;
        list.setPadding(list.getPaddingLeft(), top, list.getPaddingRight(), bottom);
    }

    /** Pinterest gave it another padding: ours goes on top again. */
    private void keep(Grown one) {
        if (one.top == 0 && one.bottom == 0) return;
        ViewGroup list = one.list.get();
        if (list == null) return;
        if (list.getClipToPadding()) list.setClipToPadding(false);
        int top = list.getPaddingTop(), bottom = list.getPaddingBottom();
        if (top == one.paddingTop && bottom == one.paddingBottom) return;
        // Laid out with only Pinterest's, a list at its start went up under the status bar with it.
        boolean atStart = top != one.paddingTop && one.top > 0 && list.getChildCount() > 0 && !list.canScrollVertically(-1);
        pad(one, list, own(top, one.paddingTop, one.top) + one.top, own(bottom, one.paddingBottom, one.bottom) + one.bottom);
        if (atStart) list.scrollBy(0, -one.top);
        relaid = true;
    }

    private void unclip(View from) {
        ViewGroup inside = null;
        for (View v = from; v != pages; v = (View) v.getParent()) {
            ViewGroup group = (ViewGroup) v;
            if (group.getClipChildren()) {
                clippedChildren.put(group, true);
                group.setClipChildren(false);
                if (inside != null) around.putIfAbsent(inside, false);
            }
            inside = group;
            if (group.getClipToPadding()) {
                clippedPadding.put(group, true);
                group.setClipToPadding(false);
            }
        }
    }

    // endregion

    // region The edges

    /**
     * Whether pins are under the status bar: the page in front has its list up there, scrolled. At its start
     * there is nothing to blur, and the first pins stay as sharp as Pinterest shows them.
     */
    private boolean pinsAtTop() {
        if (pages == null || statusStrip == null || lists.isEmpty()) return false;
        View front = null;
        for (int i = pages.getChildCount() - 1; i >= 0 && front == null; i--) {
            View page = pages.getChildAt(i);
            if (page.getVisibility() == View.VISIBLE && page.getWidth() > 0 && page.getAlpha() > 0f) front = page;
        }
        if (front == null) return false;
        for (int i = 0; i < lists.size(); i++) {
            Grown one = lists.get(i);
            View list = one.list.get();
            if (list == null || one.top == 0 || one.page.get() != front || !list.isShown()) continue;
            // The page of a pager that's in view.
            list.getLocationInWindow(at);
            if (Math.abs(at[0]) < host.getWidth() / 2) return list.canScrollVertically(-1);
        }
        return false;
    }

    /** Over a sheet the strip is the sheet's end. The containers are always there. */
    private boolean sheetOpen() {
        if (!(host.getParent() instanceof ViewGroup)) return false;
        ViewGroup parent = (ViewGroup) host.getParent();
        for (int i = parent.indexOfChild(host) + 1; i < parent.getChildCount(); i++) {
            View view = parent.getChildAt(i);
            if (!(view instanceof ViewGroup) || view.getVisibility() != View.VISIBLE || !isSheets(view)) continue;
            ViewGroup sheets = (ViewGroup) view;
            for (int k = 0; k < sheets.getChildCount(); k++) {
                View sheet = sheets.getChildAt(k);
                if (sheet.getVisibility() == View.VISIBLE && sheet.getAlpha() > 0f) return true;
            }
        }
        return false;
    }

    private static boolean isSheets(View view) {
        for (String name : SHEETS) if (view.getClass().getSimpleName().equals(name)) return true;
        return false;
    }

    /** Its color, alpha and visibility stay Pinterest's own. */
    private static void veil(View strip, boolean clear) {
        float alpha = clear ? 0f : 1f;
        if (strip != null && strip.getTransitionAlpha() != alpha) strip.setTransitionAlpha(alpha);
    }

    // endregion
}
