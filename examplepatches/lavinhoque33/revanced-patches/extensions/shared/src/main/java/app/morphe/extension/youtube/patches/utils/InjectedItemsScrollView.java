/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.patches.utils;

import android.app.Activity;
import android.content.Context;
import android.graphics.Rect;
import android.support.v7.widget.RecyclerView;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.ui.Dim;
import app.morphe.extension.shared.utils.Utils;

/**
 * Holds the items that are injected into a bottom sheet menu.
 * <p>
 * If the app list is a RecyclerView, the list is moved into this view below the injected items
 * and this view takes its place, so the injected items and the app items scroll together
 * as one list, such as in landscape where the menu does not fit.
 * <p>
 * Otherwise this view is placed above the app list and scrolls the injected items on its own
 * when they do not all fit. Its height is then limited by the space that the menu can use
 * in the window, which depends on the orientation and the window size, such as in split
 * screen, minus the space of the other items of the menu, so the whole menu fits.
 */
final class InjectedItemsScrollView extends ScrollView {
    /**
     * Maximum part of the window that the injected items can use, so the app items stay visible.
     */
    private static final float MAX_WINDOW_HEIGHT_RATIO = 0.5f;
    /**
     * Minimum height in items, so a part of the next item is visible when the items scroll.
     */
    private static final float MIN_VISIBLE_ITEMS = 1.5f;

    final LinearLayout itemsContainer;
    private final ViewGroup menuContainer;
    /**
     * App list that scrolls together with the injected items, or null if the injected items scroll on their own.
     */
    @Nullable
    final RecyclerView appList;
    /**
     * Layout of the app list in the menu, which the list gets back when it returns to the menu.
     */
    @Nullable
    private ViewGroup.LayoutParams appListParams;
    /**
     * Divider between the injected items and the app list, or null if it's not added yet.
     */
    @Nullable
    private View divider;
    /**
     * If ScrollView is deciding to take over a touch.
     */
    private boolean interceptingTouch;

    private InjectedItemsScrollView(Context context, ViewGroup menuContainer, @Nullable RecyclerView appList) {
        super(context);
        this.menuContainer = menuContainer;
        this.appList = appList;

        setVerticalScrollBarEnabled(false);
        setOverScrollMode(OVER_SCROLL_IF_CONTENT_SCROLLS);

        itemsContainer = new LinearLayout(context);
        itemsContainer.setOrientation(LinearLayout.VERTICAL);

        if (appList == null) {
            addView(itemsContainer, new ScrollView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));

            // The bottom sheet follows only one nested scrolling child, which must stay the app list.
            setNestedScrollingEnabled(false);
            return;
        }

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.addView(itemsContainer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        content.addView(appList, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        addView(content, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        // The bottom sheet follows the first nested scrolling view it finds, which is now this view,
        // and the app list scrolls inside this view with nested scrolling.
        setNestedScrollingEnabled(true);
    }

    /**
     * @return The injected items of the menu, or null if no item was injected into it.
     */
    @Nullable
    static InjectedItemsScrollView find(ViewGroup menuContainer) {
        for (int i = 0, count = menuContainer.getChildCount(); i < count; i++) {
            if (menuContainer.getChildAt(i) instanceof InjectedItemsScrollView injectedItems) {
                return injectedItems;
            }
        }
        return null;
    }

    /**
     * @return The injected items that hold the view, or null if the view is not inside them.
     */
    @Nullable
    static InjectedItemsScrollView of(View view) {
        ViewParent parent = view.getParent();
        while (parent != null && !(parent instanceof InjectedItemsScrollView)) {
            parent = parent.getParent();
        }
        return (InjectedItemsScrollView) parent;
    }

    /**
     * Adds the view above the item of the menu at the index. If that item is the app list,
     * the list is moved into this view, which takes its place.
     * <p>
     * The drag handle lies over the top of the menu. This view starts below it, so its items are
     * never drawn behind the handle, and a drag that starts on the handle is left to the bottom sheet,
     * which only moves itself for touches outside its scrolling view.
     *
     * @param dragHandleHeight Height of the bottom sheet drag handle, that the injected items must clear.
     */
    static InjectedItemsScrollView addToMenu(Context context, LinearLayout menuContainer, int index,
                                             int dragHandleHeight) {
        if (menuContainer.getChildAt(index) instanceof RecyclerView appList) {
            LinearLayout.LayoutParams appListParams = (LinearLayout.LayoutParams) appList.getLayoutParams();
            menuContainer.removeViewAt(index);

            InjectedItemsScrollView injectedItems = new InjectedItemsScrollView(context, menuContainer, appList);
            injectedItems.appListParams = appListParams;
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(appListParams);
            params.topMargin += dragHandleHeight;
            menuContainer.addView(injectedItems, index, params);
            return injectedItems;
        }

        InjectedItemsScrollView injectedItems = new InjectedItemsScrollView(context, menuContainer, null);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.topMargin = dragHandleHeight;
        menuContainer.addView(injectedItems, Math.min(index, menuContainer.getChildCount()), params);
        return injectedItems;
    }

    /**
     * Adds the divider that separates the injected items from the app list.
     */
    void addDivider(View view) {
        ViewGroup dividerParent = appList == null ? menuContainer : (ViewGroup) itemsContainer.getParent();
        View itemsView = appList == null ? this : itemsContainer;
        dividerParent.addView(view, dividerParent.indexOfChild(itemsView) + 1);
        divider = view;
    }

    /**
     * Removes the injected item. Once no item is left, this view is removed from the menu
     * and the app list is put back in its place.
     *
     * @param item A child of {@link #itemsContainer}.
     */
    void removeItem(View item) {
        itemsContainer.removeView(item);
        if (itemsContainer.getChildCount() > 0) {
            return;
        }

        if (divider != null && divider.getParent() instanceof ViewGroup dividerParent) {
            dividerParent.removeView(divider);
        }
        final int index = menuContainer.indexOfChild(this);
        menuContainer.removeView(this);

        if (appList != null) {
            ((ViewGroup) appList.getParent()).removeView(appList);
            menuContainer.addView(appList, index, appListParams);
        }
    }

    /**
     * The app list cannot show all its items at once, as it only lays out the items that fit.
     * It's limited to the height of this view and scrolls its items itself, while the injected
     * items above it scroll with this view. The nested scrolling methods make both scroll as one list.
     */
    @Override
    protected void measureChildWithMargins(View child, int parentWidthMeasureSpec, int widthUsed,
                                           int parentHeightMeasureSpec, int heightUsed) {
        if (appList == null || MeasureSpec.getMode(parentHeightMeasureSpec) == MeasureSpec.UNSPECIFIED
                || !(child instanceof ViewGroup content)) {
            super.measureChildWithMargins(child, parentWidthMeasureSpec, widthUsed,
                    parentHeightMeasureSpec, heightUsed);
            return;
        }

        final int contentWidthMeasureSpec = getChildMeasureSpec(parentWidthMeasureSpec,
                getPaddingLeft() + getPaddingRight() + widthUsed, child.getLayoutParams().width);
        final int childWidthMeasureSpec = MeasureSpec.makeMeasureSpec(
                MeasureSpec.getSize(contentWidthMeasureSpec), MeasureSpec.EXACTLY);
        final int unspecifiedHeightMeasureSpec = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED);

        int headerHeight = 0;
        for (int i = 0, count = content.getChildCount(); i < count; i++) {
            View contentChild = content.getChildAt(i);
            if (contentChild != appList && contentChild.getVisibility() != GONE) {
                contentChild.measure(childWidthMeasureSpec, getChildMeasureSpec(
                        unspecifiedHeightMeasureSpec, 0, contentChild.getLayoutParams().height));
                headerHeight += contentChild.getMeasuredHeight() + getVerticalMargins(contentChild);
            }
        }

        final int listMaxHeight = MeasureSpec.getSize(parentHeightMeasureSpec)
                - getPaddingTop() - getPaddingBottom() - heightUsed;
        child.measure(contentWidthMeasureSpec, MeasureSpec.makeMeasureSpec(
                headerHeight + Math.max(listMaxHeight, 0), MeasureSpec.AT_MOST));
    }

    /**
     * Scrolling down, the injected items scroll out before the app list scrolls.
     */
    @Override
    public void onNestedPreScroll(View target, int dx, int dy, int[] consumed) {
        // The bottom sheet expands first, as it does with the app list.
        // This is not the touch scroll of this view, so the override below is skipped.
        super.dispatchNestedPreScroll(dx, dy, consumed, null);

        final int remainingY = dy - consumed[1];
        if (remainingY > 0) {
            final int oldScrollY = getScrollY();
            scrollBy(0, remainingY);
            consumed[1] += getScrollY() - oldScrollY;
        }
    }

    /**
     * A fling of the app list scrolls the injected items if they are partly shown,
     * or shows them if the list is at its top.
     */
    @Override
    public boolean onNestedPreFling(View target, float velocityX, float velocityY) {
        if ((velocityY > 0 && canScrollVertically(1))
                || (velocityY < 0 && canScrollVertically(-1) && !target.canScrollVertically(-1))) {
            fling((int) velocityY);
            return true;
        }
        return super.onNestedPreFling(target, velocityX, velocityY);
    }

    /**
     * Called by the touch scroll of this view, when the drag starts on the injected items.
     * Scrolling up, the app list scrolls back to its top before the injected items are shown again.
     */
    @Override
    public boolean dispatchNestedPreScroll(int dx, int dy, @Nullable int[] consumed, @Nullable int[] offsetInWindow) {
        if (appList != null && dy < 0 && appList.canScrollVertically(-1)) {
            appList.scrollBy(0, dy);
            if (consumed != null) {
                consumed[0] = 0;
                consumed[1] = dy;
            }
            if (offsetInWindow != null) {
                offsetInWindow[0] = 0;
                offsetInWindow[1] = 0;
            }
            return true;
        }
        return super.dispatchNestedPreScroll(dx, dy, consumed, offsetInWindow);
    }

    /**
     * Scroll that the app list did not consume. The app list can report that it can still scroll
     * when it cannot, as it estimates its scroll range, so the rest must never be given back to it.
     */
    @Override
    public void onNestedScroll(View target, int dxConsumed, int dyConsumed, int dxUnconsumed, int dyUnconsumed) {
        final int oldScrollY = getScrollY();
        scrollBy(0, dyUnconsumed);
        final int scrolledY = getScrollY() - oldScrollY;
        // This is not the touch scroll of this view, so the override below is skipped.
        super.dispatchNestedScroll(0, scrolledY, 0, dyUnconsumed - scrolledY, null);
    }

    /**
     * Called by the touch scroll of this view, when the drag starts on the injected items.
     * Scrolling down, once the injected items are scrolled out, a drag that started
     * on the injected items scrolls the app list.
     */
    @Override
    public boolean dispatchNestedScroll(int dxConsumed, int dyConsumed, int dxUnconsumed, int dyUnconsumed,
                                        @Nullable int[] offsetInWindow) {
        if (appList != null && dyUnconsumed > 0 && appList.canScrollVertically(1)) {
            appList.scrollBy(0, dyUnconsumed);
            dyConsumed += dyUnconsumed;
            dyUnconsumed = 0;
        }
        return super.dispatchNestedScroll(dxConsumed, dyConsumed, dxUnconsumed, dyUnconsumed, offsetInWindow);
    }

    /**
     * @return The height of the window that the menu can use: the visible frame of the window of the app,
     *         which excludes the system bars and the keyboard, and is the window of the app in split screen.
     */
    private int getWindowHeight() {
        Activity activity = Utils.getActivity();
        View frameView = activity == null ? this : activity.getWindow().getDecorView();
        Rect visibleFrame = new Rect();
        frameView.getWindowVisibleDisplayFrame(visibleFrame);
        return visibleFrame.height() > 0 ? visibleFrame.height() : Dim.getScreenHeight();
    }

    /**
     * @return The height of the other items of the menu as measured in the last layout,
     *         with the paddings of the menu and the margins of the injected items.
     */
    private int getOtherItemsHeight() {
        int height = menuContainer.getPaddingTop() + menuContainer.getPaddingBottom()
                + getVerticalMargins(this);
        for (int i = 0, count = menuContainer.getChildCount(); i < count; i++) {
            View child = menuContainer.getChildAt(i);
            if (child != this && child.getVisibility() != GONE) {
                height += child.getMeasuredHeight() + getVerticalMargins(child);
            }
        }
        return height;
    }

    private static int getVerticalMargins(View view) {
        return view.getLayoutParams() instanceof MarginLayoutParams margins
                ? margins.topMargin + margins.bottomMargin
                : 0;
    }

    /**
     * @return The height of a part of the second item, so the items can be seen to scroll.
     */
    private int getMinHeight() {
        View firstItem = itemsContainer.getChildAt(0);
        return firstItem == null ? 0 : (int) (firstItem.getMeasuredHeight() * MIN_VISIBLE_ITEMS);
    }

    /**
     * @return The maximum height: the space left in the window by the other items of the menu,
     *         up to a part of the window, and at least a part of the second item so the items
     *         can be seen to scroll. The menu is taller than the window only if the other items
     *         take almost all the space.
     */
    private int getMaxHeight() {
        final int windowHeight = getWindowHeight();
        final int maxHeight = Math.min(windowHeight - getOtherItemsHeight(),
                (int) (windowHeight * MAX_WINDOW_HEIGHT_RATIO));
        return Math.max(maxHeight, getMinHeight());
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        // The menu can measure its items again with their measured height as a fixed height,
        // to give all the items the same width, so the measured height is kept.
        // With the app list inside, this view uses the space that the menu gives to the list.
        if (appList != null || (getLayoutParams() != null && getLayoutParams().height >= 0)) {
            super.onMeasure(widthMeasureSpec, heightMeasureSpec);
            return;
        }

        // The items are measured for the first time when the scroll view is measured, and the menu
        // may not measure the scroll view again, so the items are measured before its height is chosen.
        // Otherwise, the minimum height is zero, and the height depends on the space left by the
        // other items, which can be less than one item.
        if (itemsContainer.getMeasuredHeight() == 0) {
            measureChild(itemsContainer, widthMeasureSpec, heightMeasureSpec);
        }

        // The height given by a bottom sheet is ignored, as the bottom sheet can be measured
        // before the injected items are added, and it's resized afterward.
        final int maxHeight = getMaxHeight();
        if (maxHeight > 0) {
            heightMeasureSpec = MeasureSpec.makeMeasureSpec(maxHeight, MeasureSpec.AT_MOST);
        }
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
    }

    /**
     * ScrollView ignores a drag if its content fits, and the bottom sheet leaves the drag to this view.
     * The drag must still start a nested scroll, so dragging the injected items moves the bottom sheet.
     */
    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        if (appList == null) {
            return super.onInterceptTouchEvent(ev);
        }
        interceptingTouch = true;
        try {
            return super.onInterceptTouchEvent(ev);
        } finally {
            interceptingTouch = false;
        }
    }

    /**
     * ScrollView ends the nested scroll only for a drag that it took over. A drag that starts between
     * the items is consumed by the bottom sheet before that, and without the end of the nested scroll
     * the bottom sheet would stay where the finger left it.
     */
    @Override
    public boolean onTouchEvent(MotionEvent ev) {
        final boolean handled = super.onTouchEvent(ev);
        final int action = ev.getActionMasked();
        if (appList != null && (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL)) {
            stopNestedScroll();
        }
        return handled;
    }

    @Override
    public boolean canScrollVertically(int direction) {
        return interceptingTouch || super.canScrollVertically(direction);
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        // Without this the bottom sheet takes a vertical drag over and moves itself
        // instead of letting the injected items scroll. With the app list inside,
        // the bottom sheet follows this view as it follows the app list.
        if (appList == null && ev.getActionMasked() == MotionEvent.ACTION_DOWN
                && (canScrollVertically(1) || canScrollVertically(-1))) {
            ViewParent parent = getParent();
            if (parent != null) {
                parent.requestDisallowInterceptTouchEvent(true);
            }
        }
        return super.dispatchTouchEvent(ev);
    }
}
