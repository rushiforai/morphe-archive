/*
 * Forked from https://github.com/SysAdminDoc/HushThreads at b23e5e6 (GPL-3.0),
 * modified for HushPinterest (Pinterest), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at 837bac40e (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 */
package app.hushpinterest.extension.pinterest.settings;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityManager;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;

/**
 * The settings screen's column: the bar, then the header, the search and the view toggle over the
 * list, which is its last child. HushGram's header and search are rows of its list and scroll away
 * with it. This list's rows are counted and placed by position, so here they sit over it, and the
 * column scrolls them up under the bar first, the way a collapsing app bar does: a drag on the list
 * moves the column until the top has gone, then the list, and a drag down at the top of the list
 * brings the top back. The first {@link #pin pinned} children, the bar and its divider, stay put
 * and draw over what slides under them. The list takes the height below the bar, so with the top
 * gone it reaches the bottom of the screen.
 */
final class HeaderColumn extends LinearLayout {
    private final int touchSlop;
    /** How many children, from the first, stay put while the rest scroll. */
    private int pinned;
    /** Where a drag that started on the top last was, or NaN while there's none. */
    private float dragY = Float.NaN;
    private float downY;
    private boolean dragging;
    /** The top is all the way up, and stays up when it grows or shrinks. */
    private boolean collapsed;
    /**
     * The child right over the list that stays in view under the bar once the rest of the top has
     * scrolled away (a category page's chips), or null for none.
     */
    private View sticky;
    /** The row the screen itself made the list's selection, or none once a key moved it on. */
    private int placed = AdapterView.INVALID_POSITION;
    /** The settings list. The column's last child is the container the page puts it in. */
    private ListView rows;
    /** Which of the list's rows a screen reader is on, or none while it's somewhere else. */
    private int read = AdapterView.INVALID_POSITION;

    HeaderColumn(Context context) {
        super(context);
        setOrientation(VERTICAL);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        // The pinned children draw last, so they cover what scrolls under them and get a touch first.
        setChildrenDrawingOrderEnabled(true);
    }

    /**
     * Keeps the first [count] children in place. A touch on one of them that none of its buttons
     * takes stays there, rather than reaching a row that slid under it.
     */
    void pin(int count) {
        pinned = count;
        for (int index = 0; index < count && index < getChildCount(); index++) {
            getChildAt(index).setOnTouchListener((view, event) -> true);
        }
    }

    /**
     * Keeps [child], the last child over the list, in view under the bar once everything above it
     * has scrolled away. Null lets the whole top scroll away again.
     */
    void stick(View child) {
        if (sticky == child) return;
        sticky = child;
        requestLayout();
    }

    /** How tall the child kept under the bar is, or 0 while there's none or it's gone. */
    private int stickyHeight() {
        if (sticky == null || sticky.getVisibility() == GONE || sticky.getParent() != this) return 0;
        LayoutParams place = (LayoutParams) sticky.getLayoutParams();
        return sticky.getMeasuredHeight() + place.topMargin + place.bottomMargin;
    }

    /** Whether the top has scrolled as far as it goes, so the child kept under the bar sits there. */
    boolean stuck() {
        int range = range();
        return range > 0 && getScrollY() >= range;
    }

    /** Where the pinned children end, in the column's own coordinates. */
    int pinnedBottom() {
        if (pinned == 0 || getChildCount() < pinned) return getPaddingTop();
        View last = getChildAt(pinned - 1);
        return last.getBottom() + ((LayoutParams) last.getLayoutParams()).bottomMargin;
    }

    /** How far the column scrolls: the height of everything between the bar and the list. */
    int range() {
        View list = list();
        return list == null ? 0 : Math.max(0, list.getTop() - pinnedBottom() - stickyHeight());
    }

    /** Scrolls the top [offset] px up under the bar, held to {@link #range()}. */
    void setOffset(int offset) {
        int range = range();
        int clamped = Math.max(0, Math.min(range, offset));
        collapsed = range > 0 && clamped == range;
        if (clamped != getScrollY()) scrollTo(0, clamped);
    }

    /** Brings the whole top back into view. */
    void expand() {
        setOffset(0);
    }

    /** Takes the whole top up under the bar. */
    void collapse() {
        setOffset(range());
    }

    /** How far the list runs past the bottom of the screen: what's left of the top to scroll away. */
    int hiddenBelow() {
        return Math.max(0, range() - getScrollY());
    }

    /**
     * Follows [list]: drags on it move the column through nested scrolling, and a scroll that
     * leaves its top or a fling that reaches it moves the top to match.
     */
    void follow(ListView list) {
        rows = list;
        read = AdapterView.INVALID_POSITION;
        list.setNestedScrollingEnabled(true);
        list.setAccessibilityDelegate(new ReaderScroll());
        list.setOnScrollListener(new AbsListView.OnScrollListener() {
            private int state = SCROLL_STATE_IDLE;

            @Override
            public void onScrollStateChanged(AbsListView view, int scrollState) {
                state = scrollState;
            }

            @Override
            public void onScroll(AbsListView view, int first, int count, int total) {
                if (!atTop(view)) {
                    // A fling, a jump to a section or a reader moved the list on: the rows own the
                    // screen, so the top can't be halfway. While someone types in the search, only
                    // a fling does that. With a hardware keyboard the list keeps its first switch in
                    // view, so it can be off its top from laying out alone. Then the search box went
                    // out of sight, or the first touch moved the page and landed on another row.
                    if (!collapsed && (state == SCROLL_STATE_FLING || !typing())) collapse();
                } else if (state == SCROLL_STATE_FLING && getScrollY() > 0) {
                    // Flinging back to the first row brings the top with it.
                    expand();
                }
            }
        });
    }

    /** Whether the search box, the column's only text field, has the focus. */
    private boolean typing() {
        return findFocus() instanceof EditText;
    }

    /**
     * The page is putting [list] somewhere itself. Whichever row its next layout selects is no move
     * a screen reader should follow: the page says which row the reader goes to.
     */
    void placing(ListView list) {
        list.addOnLayoutChangeListener(new OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View view, int left, int top, int right, int bottom,
                                       int oldLeft, int oldTop, int oldRight, int oldBottom) {
                view.removeOnLayoutChangeListener(this);
                // The list posts its word about the selection while it lays out, so this is in time.
                placed = ((ListView) view).getSelectedItemPosition();
            }
        });
    }

    /**
     * Moves the top by up to a screen, up under the bar or back down. False when there's nothing of
     * it left to move that way.
     */
    private boolean turnPage(boolean down) {
        int before = getScrollY();
        int page = Math.max(1, getHeight() - getPaddingBottom() - pinnedBottom());
        setOffset(down ? before + page : before - page);
        return getScrollY() != before;
    }

    private static boolean forward(int action) {
        return action == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD || action == android.R.id.accessibilityActionScrollDown;
    }

    private static boolean backward(int action) {
        return action == AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD || action == android.R.id.accessibilityActionScrollUp;
    }

    private static void addScrolls(AccessibilityNodeInfo info, boolean down, boolean up) {
        if (down) {
            info.addAction(AccessibilityAction.ACTION_SCROLL_FORWARD);
            info.addAction(AccessibilityAction.ACTION_SCROLL_DOWN);
        }
        if (up) {
            info.addAction(AccessibilityAction.ACTION_SCROLL_BACKWARD);
            info.addAction(AccessibilityAction.ACTION_SCROLL_UP);
        }
        if (down || up) info.setScrollable(true);
    }

    /** A top taller than the screen, which large text makes it, can be read to its end and back. */
    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        addScrolls(info, hiddenBelow() > 0, getScrollY() > 0 && (rows == null || atTop(rows)));
    }

    @Override
    public boolean performAccessibilityAction(int action, Bundle arguments) {
        if (forward(action) && turnPage(true)) return true;
        if (backward(action) && (rows == null || atTop(rows)) && turnPage(false)) return true;
        return super.performAccessibilityAction(action, arguments);
    }

    /**
     * A screen reader's way through the list. The list is as tall as the screen below the bar, so
     * while the top shows, its last rows lie past the bottom of the screen. Its own scroll moves by
     * its whole height, which took those rows by without reading them, and a list short enough to
     * fit said it doesn't scroll at all. Here the top goes up first and comes back last, as it does
     * under a finger.
     */
    private final class ReaderScroll extends AccessibilityDelegate {
        @Override
        public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
            super.onInitializeAccessibilityNodeInfo(host, info);
            addScrolls(info, hiddenBelow() > 0, getScrollY() > 0 && atTop((AbsListView) host));
        }

        @Override
        public boolean performAccessibilityAction(View host, int action, Bundle arguments) {
            boolean moved = forward(action) ? turnPage(true)
                    : backward(action) && atTop((AbsListView) host) && turnPage(false);
            if (!moved) return super.performAccessibilityAction(host, action, arguments);
            // The reader waits for the list it asked to say that it moved, and the list only says so
            // when its own rows did.
            host.post(() -> tellScrolled(host));
            return true;
        }

        @Override
        public boolean onRequestSendAccessibilityEvent(ViewGroup host, View child, AccessibilityEvent event) {
            if (event.getEventType() == AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED) {
                read = ((ListView) host).getPositionForView(child);
                host.post(() -> select((ListView) host, child));
            } else if (event.getEventType() == AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUS_CLEARED
                    && read == ((ListView) host).getPositionForView(child)) {
                read = AdapterView.INVALID_POSITION;
            }
            return super.onRequestSendAccessibilityEvent(host, child, event);
        }

        /**
         * A reader moves its focus to the row a list says is selected. That's right after a key, and
         * wrong when the selection only followed the reader or the page: after Back, two rows took
         * the focus from each other for as long as the page was open.
         */
        @Override
        public void sendAccessibilityEvent(View host, int eventType) {
            if (eventType == AccessibilityEvent.TYPE_VIEW_SELECTED) {
                if (((ListView) host).getSelectedItemPosition() == placed) return;
                placed = AdapterView.INVALID_POSITION;
            }
            super.sendAccessibilityEvent(host, eventType);
        }
    }

    private static void tellScrolled(View list) {
        AccessibilityManager reader = list.getContext().getSystemService(AccessibilityManager.class);
        if (reader == null || !reader.isEnabled() || list.getParent() == null) return;
        AccessibilityEvent event = AccessibilityEvent.obtain(AccessibilityEvent.TYPE_VIEW_SCROLLED);
        list.onInitializeAccessibilityEvent(event);
        event.setSource(list);
        list.getParent().requestSendAccessibilityEvent(list, event);
    }

    /**
     * Takes the list's selection along to the [row] a screen reader is on, without moving it. Outside
     * touch mode, which a keyboard leaves, a list goes back to its selected row each time it lays out
     * again: the page jumped, the reader's focus landed on another switch, and the next press
     * flipped that one.
     */
    private void select(ListView list, View row) {
        ListAdapter rows = list.getAdapter();
        if (list.isInTouchMode() || rows == null || row.getParent() != list) return;
        int first = list.getFirstVisiblePosition();
        int read = list.indexOfChild(row);
        int count = Math.min(list.getChildCount(), rows.getCount() - first);
        // A page's name can't be selected, so the nearest row that can stands in for it.
        for (int away = 0; away < count; away++) {
            for (int index : new int[]{read + away, read - away}) {
                if (index < 0 || index >= count || !rows.isEnabled(first + index)) continue;
                placed = first + index;
                if (first + index != list.getSelectedItemPosition()) {
                    list.setSelectionFromTop(first + index, list.getChildAt(index).getTop() - list.getListPaddingTop());
                }
                return;
            }
        }
    }

    /**
     * A bar coming up under the page takes its height from the list, which keeps its first row where
     * it is and lets the last ones go. A reader on one of those was put on the last row left, so the
     * next press flipped that one. Here the rows move up with the list's end. False when the list
     * isn't getting shorter under a reader.
     */
    private boolean holdRead() {
        View row = readRow();
        if (row == null || rows.getMeasuredHeight() >= rows.getHeight()) return false;
        int end = rows.getMeasuredHeight() - rows.getPaddingBottom();
        int over = Math.min(row.getBottom() - end, row.getTop() - rows.getPaddingTop());
        // The list lays its rows out again from where they are now.
        for (int index = 0; over > 0 && index < rows.getChildCount(); index++) {
            rows.getChildAt(index).offsetTopAndBottom(-over);
        }
        return true;
    }

    /** The row a screen reader is on, or null while it's somewhere else or the row is out of sight. */
    private View readRow() {
        return rows == null || read < 0 ? null : rows.getChildAt(read - rows.getFirstVisiblePosition());
    }

    /** The list position a screen reader is on, or none while it's somewhere else. */
    int readPosition() {
        return readRow() == null ? AdapterView.INVALID_POSITION : read;
    }

    /** Takes the reader's focus off its row, for a list about to put another row at that position. */
    void leaveRow() {
        View row = readRow();
        if (row != null) row.performAccessibilityAction(AccessibilityNodeInfo.ACTION_CLEAR_ACCESSIBILITY_FOCUS, null);
    }

    /** Whether [list] shows its first row from its first pixel. */
    static boolean atTop(AbsListView list) {
        if (list.getChildCount() == 0) return true;
        return list.getFirstVisiblePosition() == 0 && list.getChildAt(0).getTop() >= list.getPaddingTop();
    }

    private View list() {
        int count = getChildCount();
        return count <= pinned ? null : getChildAt(count - 1);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int height = MeasureSpec.getSize(heightMeasureSpec);
        // Everything over the list takes the height it needs...
        super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(height, MeasureSpec.UNSPECIFIED));
        // ...and the list the height below the bar, which it fills once the top has scrolled away.
        View list = list();
        if (list != null && list.getVisibility() != GONE) {
            int below = height - getPaddingTop() - getPaddingBottom();
            for (int index = 0; index < pinned; index++) {
                View child = getChildAt(index);
                if (child.getVisibility() == GONE) continue;
                LayoutParams place = (LayoutParams) child.getLayoutParams();
                below -= child.getMeasuredHeight() + place.topMargin + place.bottomMargin;
            }
            below -= stickyHeight();
            LayoutParams place = (LayoutParams) list.getLayoutParams();
            int width = getMeasuredWidth() - getPaddingLeft() - getPaddingRight() - place.leftMargin - place.rightMargin;
            list.measure(MeasureSpec.makeMeasureSpec(Math.max(0, width), MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(Math.max(0, below - place.topMargin - place.bottomMargin), MeasureSpec.EXACTLY));
        }
        setMeasuredDimension(getMeasuredWidth(), MeasureSpec.getMode(heightMeasureSpec) == MeasureSpec.UNSPECIFIED
                ? getMeasuredHeight() : height);
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        boolean held = holdRead();
        super.onLayout(changed, left, top, right, bottom);
        // A search line coming or going changes how far the top goes.
        int range = range();
        if (collapsed && getScrollY() != range) scrollTo(0, range);
        else if (getScrollY() > range) scrollTo(0, range);
        View row = held ? readRow() : null;
        if (row == null) return;
        // With the top in view the list runs past the bottom, so the top may have to go up as well.
        Rect shown = new Rect(0, 0, row.getWidth(), row.getHeight());
        offsetDescendantRectToMyCoords(row, shown);
        View list = list();
        shown.offset(-list.getLeft(), -list.getTop());
        requestChildRectangleOnScreen(list, shown, true);
    }

    @Override
    protected void onScrollChanged(int left, int top, int oldLeft, int oldTop) {
        // The pinned children ride along with the scroll, so on screen they don't move.
        for (int index = 0; index < pinned && index < getChildCount(); index++) {
            getChildAt(index).setTranslationY(top);
        }
        super.onScrollChanged(left, top, oldLeft, oldTop);
    }

    @Override
    protected int getChildDrawingOrder(int childCount, int drawingPosition) {
        int shown = Math.min(pinned, childCount);
        int scrolled = childCount - shown;
        return drawingPosition < scrolled ? shown + drawingPosition : drawingPosition - scrolled;
    }

    @Override
    protected boolean drawChild(Canvas canvas, View child, long drawingTime) {
        if (indexOfChild(child) < pinned) return super.drawChild(canvas, child, drawingTime);
        // What slides up stops at the bar's lower edge.
        int saved = canvas.save();
        canvas.clipRect(getScrollX(), getScrollY() + pinnedBottom(), getScrollX() + getWidth(), getScrollY() + getHeight());
        boolean more = super.drawChild(canvas, child, drawingTime);
        canvas.restoreToCount(saved);
        return more;
    }

    /** Keeps whatever asks to be seen in view below the bar: the focused search, a reader's row, a jump. */
    @Override
    public boolean requestChildRectangleOnScreen(View child, Rect rectangle, boolean immediate) {
        if (indexOfChild(child) >= 0 && indexOfChild(child) < pinned) return false;
        int top = child.getTop() + rectangle.top;
        int bottom = child.getTop() + rectangle.bottom;
        int shownTop = getScrollY() + pinnedBottom();
        int shownBottom = getScrollY() + getHeight() - getPaddingBottom();
        int move = 0;
        if (top < shownTop) move = top - shownTop;
        else if (bottom > shownBottom) move = Math.min(bottom - shownBottom, top - shownTop);
        if (move == 0) return false;
        int before = getScrollY();
        setOffset(before + move);
        return getScrollY() != before;
    }

    @Override
    public boolean onStartNestedScroll(View child, View target, int axes) {
        return (axes & SCROLL_AXIS_VERTICAL) != 0;
    }

    @Override
    public void onNestedPreScroll(View target, int dx, int dy, int[] consumed) {
        // Rows moving up take the top with them first.
        if (dy <= 0) return;
        int before = getScrollY();
        setOffset(before + dy);
        consumed[1] = getScrollY() - before;
    }

    @Override
    public void onNestedScroll(View target, int dxConsumed, int dyConsumed, int dxUnconsumed, int dyUnconsumed) {
        // A pull down past the first row brings the top back.
        if (dyUnconsumed < 0) setOffset(getScrollY() + dyUnconsumed);
    }

    @Override
    public boolean onNestedPreFling(View target, float velocityX, float velocityY) {
        return false;
    }

    @Override
    public boolean onNestedFling(View target, float velocityX, float velocityY, boolean consumed) {
        return false;
    }

    /** Whether a press at [y] on screen lands between the bar and the list. */
    private boolean onTheTop(float y) {
        View list = list();
        return y >= pinnedBottom() && (list == null || y + getScrollY() < list.getTop());
    }

    /** A drag that starts on the header or the search moves the column itself. */
    @Override
    public boolean onInterceptTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                dragging = false;
                downY = event.getY();
                // On the bar, its buttons lead; over the list, the list's own scroll does.
                dragY = onTheTop(event.getY()) ? event.getY() : Float.NaN;
                break;
            case MotionEvent.ACTION_MOVE:
                if (!Float.isNaN(dragY) && Math.abs(event.getY() - downY) > touchSlop) {
                    dragging = true;
                    dragY = event.getY();
                    if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                }
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                dragY = Float.NaN;
                dragging = false;
                break;
            default:
                break;
        }
        return dragging;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                // A press on the top's empty space, which nothing on it took.
                if (!onTheTop(event.getY())) return false;
                downY = event.getY();
                dragY = event.getY();
                return true;
            case MotionEvent.ACTION_MOVE:
                if (Float.isNaN(dragY)) return false;
                if (!dragging && Math.abs(event.getY() - downY) <= touchSlop) return true;
                dragging = true;
                setOffset(getScrollY() + Math.round(dragY - event.getY()));
                dragY = event.getY();
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                dragY = Float.NaN;
                dragging = false;
                return true;
            default:
                return true;
        }
    }
}
