/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.subreddit;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.mix.extension.reddit.Diagnostics;

/**
 * A subreddit's highlights in a row above its first post. The row floats over space added to the top of
 * Sync's post list and follows the first post, so the list's own positions, which Sync reads as database
 * rows, stay as they are. Used on the main thread only.
 */
@SuppressLint("ViewConstructor")
@SuppressWarnings("unused")
public final class HighlightsRow extends FrameLayout implements ViewTreeObserver.OnPreDrawListener {
    private static final long CURTAIN_MS = 350;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    /** The subreddit each post screen shows, by its refresh layout. */
    private static final Map<View, String> SCREENS = new WeakHashMap<>();
    private static final String TAG = "mix_highlights";
    private static final String LOG_TAG = "MixHighlights";

    private final View posts;
    private final ViewGroup list;
    private final int height;
    private final int touchSlop;
    private final int[] origin = new int[2];
    private List<Highlight> shown;
    private int padding;
    private boolean reveal;
    /** How much of the row is open. */
    private int fallen;
    /** Whether the posts are there for the opening row to push down. */
    private boolean pushed;
    private ValueAnimator curtain;
    private float downX;
    private float downY;
    private MotionEvent down;
    private boolean scrollingPosts;

    private HighlightsRow(View posts, ViewGroup list, List<Highlight> highlights) {
        super(posts.getContext());
        this.posts = posts;
        this.list = list;
        touchSlop = ViewConfiguration.get(getContext()).getScaledTouchSlop();
        height = HighlightCards.height(getContext());
        setTag(TAG);
        setVisibility(INVISIBLE);
        show(highlights);
    }

    /** Called each time a post screen loads or shows a feed, with the name of its subreddit if it is one. */
    public static void opened(View posts, String feed) {
        if (posts == null) return;
        SCREENS.put(posts, feed == null ? "" : feed);
        update(posts);
    }

    /** Called from any thread when a subreddit's highlights may have changed. */
    static void changed(String subreddit) {
        MAIN.post(() -> {
            for (Map.Entry<View, String> screen : new ArrayList<>(SCREENS.entrySet())) {
                if (screen.getValue().equalsIgnoreCase(subreddit)) update(screen.getKey());
            }
        });
    }

    private static void update(View posts) {
        List<Highlight> highlights = Highlights.of(SCREENS.get(posts));
        // The screen's own frame, which also hides and closes the row with the posts.
        ViewGroup frame = (ViewGroup) posts.getParent();
        if (frame == null) return;
        HighlightsRow row = frame.findViewWithTag(TAG);
        if (row != null && !highlights.isEmpty()) {
            row.show(highlights);
            return;
        }
        if (row != null) {
            row.remove();
            trace("close", 0);
        }
        if (highlights.isEmpty()) return;
        Context context = posts.getContext();
        View list = posts.findViewById(context.getResources().getIdentifier(
                "recyclerView", "id", context.getPackageName()));
        if (!(list instanceof ViewGroup)) return;
        row = new HighlightsRow(posts, (ViewGroup) list, highlights);
        frame.addView(row, new LayoutParams(LayoutParams.MATCH_PARENT, row.height));
        // The list keeps its place when its padding grows, so a list at the top is then moved down.
        View first = row.firstPost();
        row.reveal = first == null || first.getTop() >= list.getPaddingTop();
        if (!row.reveal) row.fallen = row.height;
        row.pushed = first != null && !row.reveal;
        row.reserve();
        trace(row.reveal ? "open" : "open-scrolled", highlights.size());
    }

    private static void trace(String event, int cards) {
        if (Diagnostics.tracing()) Diagnostics.trace(LOG_TAG, "highlights=" + event + " cards=" + cards);
    }

    private void show(List<Highlight> highlights) {
        if (highlights.equals(shown)) return;
        shown = highlights;
        removeAllViews();
        addView(HighlightCards.create(getContext(), highlights));
    }

    private void remove() {
        // Sync's list is about to change, so it is not moved to where the curtain would end.
        if (curtain != null) curtain.cancel();
        curtain = null;
        if (list.getPaddingTop() == padding + height) setTopPadding(padding);
        ((ViewGroup) getParent()).removeView(this);
    }

    private void reserve() {
        padding = list.getPaddingTop();
        setTopPadding(padding + height);
    }

    private void setTopPadding(int top) {
        list.setPadding(list.getPaddingLeft(), top, list.getPaddingRight(), list.getPaddingBottom());
    }

    @Override
    public boolean onPreDraw() {
        if (list.getPaddingTop() != padding + height) {
            // Sync set the list's padding itself.
            reserve();
            return false;
        }
        View first = firstPost();
        if (list.getChildCount() == 0) {
            // The row can open before the posts are there, which then start out below it.
            pushed = false;
            if (reveal) dropCurtain();
        } else if (!pushed && !list.isLayoutRequested()) {
            pushed = true;
            if (reveal && first != null) dropCurtain();
            reveal = false;
            // Posts just drawn are at rest, however far the row has opened.
            if (first != null && fallen < height && first.getTop() >= padding + height) {
                list.scrollBy(0, height - fallen);
                return false;
            }
        }
        // The first post is gone once scrolled past. An empty list is one being refreshed.
        int bottom = first != null ? first.getTop() - ((MarginLayoutParams) first.getLayoutParams()).topMargin
                : list.getChildCount() == 0 ? padding + fallen : 0;
        int visibility = bottom > 0 ? VISIBLE : INVISIBLE;
        if (getVisibility() != visibility) setVisibility(visibility);
        if (visibility == VISIBLE) setTranslationY(Math.min(bottom, padding + height) - height);
        return true;
    }

    /** Lets the row fall from behind the chips, moving the posts down with it. */
    private void dropCurtain() {
        reveal = false;
        curtain = ValueAnimator.ofInt(0, height);
        curtain.setDuration(CURTAIN_MS);
        curtain.setInterpolator(new DecelerateInterpolator(1.5f));
        curtain.addUpdateListener(animator -> {
            int value = (int) animator.getAnimatedValue();
            if (pushed) list.scrollBy(0, fallen - value);
            fallen = value;
            invalidate();
        });
        curtain.start();
    }

    private View firstPost() {
        for (int i = 0; i < list.getChildCount(); i++) {
            if (position(list, list.getChildAt(i)) == 0) return list.getChildAt(i);
        }
        return null;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        getViewTreeObserver().addOnPreDrawListener(this);
    }

    @Override
    protected void onDetachedFromWindow() {
        getViewTreeObserver().removeOnPreDrawListener(this);
        if (curtain != null) curtain.end();
        super.onDetachedFromWindow();
    }

    /** Hands a vertical drag to the posts below, as if the row were part of the list. */
    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                scrollingPosts = false;
                downX = event.getRawX();
                downY = event.getRawY();
                if (down != null) down.recycle();
                down = MotionEvent.obtain(event);
                super.dispatchTouchEvent(event);
                return true;
            case MotionEvent.ACTION_MOVE:
                float x = Math.abs(event.getRawX() - downX);
                float y = Math.abs(event.getRawY() - downY);
                if (!scrollingPosts && down != null && Math.max(x, y) > touchSlop) {
                    if (y > x) {
                        scrollingPosts = true;
                        MotionEvent cancel = MotionEvent.obtain(event);
                        cancel.setAction(MotionEvent.ACTION_CANCEL);
                        super.dispatchTouchEvent(cancel);
                        cancel.recycle();
                        sendToPosts(down, downX, downY);
                    }
                    down.recycle();
                    down = null;
                }
                break;
            default:
                break;
        }
        if (scrollingPosts) sendToPosts(event, event.getRawX(), event.getRawY());
        else super.dispatchTouchEvent(event);
        return true;
    }

    private void sendToPosts(MotionEvent event, float rawX, float rawY) {
        posts.getLocationOnScreen(origin);
        MotionEvent moved = MotionEvent.obtain(event);
        moved.setLocation(rawX - origin[0], rawY - origin[1]);
        posts.dispatchTouchEvent(moved);
        moved.recycle();
    }

    /** Replaced by the patch: a child's position in Sync's post list. */
    private static int position(ViewGroup list, View child) {
        throw new IllegalStateException();
    }
}
