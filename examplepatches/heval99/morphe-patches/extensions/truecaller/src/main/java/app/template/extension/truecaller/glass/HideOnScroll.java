package app.template.extension.truecaller.glass;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.graphics.Rect;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.Window;
import android.view.accessibility.AccessibilityManager;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;
import android.webkit.WebView;

/**
 * "Hide on scroll" (#279): slides the floating bar below the screen edge while the page scrolls down
 * and back while it scrolls up. Only the bar's translation changes, so the page keeps its bottom
 * padding and nothing jumps. The page's lists are the scrolling views BottomSpace pads; each window
 * scroll event compares their content offset (ScrollHiding.contentOffset) with the last one. The bar
 * comes back at the top of the list, on a tab change, when the list leaves the screen or can no longer
 * scroll, when the bar is hidden with the stock bar, and when it is detached. Decisions: ScrollHiding.
 *
 * <p>A Compose page (#260: Truecaller's Messages and newer Calls) has no such list: it draws its rows itself,
 * so no child view moves and no window scroll event is sent. There the bar follows the finger instead
 * (TouchWatch, FingerScroll), and the page is asked whether it is scrolled at all before the bar goes.
 */
final class HideOnScroll {

    private static final long SLIDE_MS = 300;

    /** How often a page that hid the bar by finger is asked whether it is back at its top. */
    private static final long TOP_CHECK_MS = 200;

    /**
     * Moves early and settles late. An accelerating exit spent most of its time barely moving and then left
     * within a few frames, which looked like the bar just vanished (#279).
     */
    private static final Interpolator SLIDE = new PathInterpolator(0.4f, 0f, 0.2f, 1f);

    /** Per list: a child whose top tracks the content, and the content offset seen last. */
    private static final class Track {
        /** Weak: the list is a weak key, and a strong child would keep the list (and its page) alive. */
        WeakReference<View> anchor;

        int offset;
    }

    private final FloatingNavigationView bar;

    private final ScrollHiding hiding;

    private final int hiddenExtra;

    private final Map<View, Track> lists = new WeakHashMap<>();

    private final Rect visible = new Rect();

    private WeakReference<View> active;

    private boolean enabled;

    /** Whether the bar is out (or sliding out). */
    private boolean out;

    /**
     * Whether the bar's slide is not yet back at 0. Showing only undoes our own slide, so with the
     * setting off nothing here touches a translation the app may set.
     */
    private boolean moved;

    /** How far the bar is slid down now, in pixels. */
    private float position;

    private ValueAnimator sliding;

    private final FingerScroll finger;

    private final Runnable topCheck = this::checkTopLater;

    /** The part of the screen whose drags count; null in the settings preview. */
    private ViewGroup page;

    private boolean attached;

    /** The window whose touches are watched, and the watch; both null while there is none. */
    private Window window;

    private TouchWatch watch;

    /** The page under the current drag. */
    private WeakReference<View> dragged;

    /** Whether the active list is a page that hid the bar by finger. */
    private boolean byFinger;

    private long lastTopCheck;

    private boolean topCheckPosted;

    HideOnScroll(FloatingNavigationView bar) {
        this.bar = bar;
        this.finger = new FingerScroll(ViewConfiguration.get(bar.getContext()).getScaledTouchSlop(),
                GlassUnits.dp(bar.getContext(), ScrollHiding.THRESHOLD_DP));
        this.hiding = new ScrollHiding(GlassUnits.dp(bar.getContext(), ScrollHiding.THRESHOLD_DP));
        this.hiddenExtra = GlassUnits.dp(bar.getContext(), ScrollHiding.HIDDEN_EXTRA_DP);
    }

    /** The bar is out or on its way out, so it takes no touches. */
    boolean isOut() {
        return this.out;
    }

    /** The bar is out and at rest: nothing of it is on screen. */
    boolean isGone() {
        return this.out && this.sliding == null;
    }

    void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (!enabled) {
            show(false);
        }
        watchTouches();
    }

    /** The page behind the bar, where drags count. */
    void setPage(ViewGroup page) {
        this.page = page;
        watchTouches();
    }

    void onAttached() {
        this.attached = true;
        watchTouches();
    }

    /** The bar left its window or failed: back in place, and the window has its own callback again. */
    void onDetached() {
        this.attached = false;
        try {
            stop();
        } finally {
            watchTouches();
        }
    }

    /** Watches the window's touches only while the switch is on and the bar is on screen over a page. */
    private void watchTouches() {
        final boolean wanted = this.enabled && this.attached && this.page != null;
        if (wanted == (this.watch != null)) {
            return;
        }
        if (wanted) {
            this.window = this.bar.hostWindow();
            this.watch = (this.window != null) ? TouchWatch.start(this.window, this.bar) : null;
        } else {
            final TouchWatch running = this.watch;
            this.watch = null;
            this.finger.cancel();
            running.stop(this.window);
            this.window = null;
        }
    }

    /** A scrolling view of the page (BottomSpace found and padded it). */
    void track(View list) {
        if (list instanceof ViewGroup && !this.lists.containsKey(list)) {
            this.lists.put(list, new Track());
        }
    }

    /** A window scroll event: hide or show the bar by the list that moved the most. */
    void onScrolled(boolean touchingBar) {
        if (!this.enabled) {
            return;
        }
        View moved = null;
        int movedBy = 0;
        for (Map.Entry<View, Track> entry : this.lists.entrySet()) {
            final View list = entry.getKey();
            if (list == null) {
                continue;
            }
            final Track track = entry.getValue();
            if (!isOnScreen(list)) {
                track.anchor = null;
                continue;
            }
            final int dy = step((ViewGroup) list, track);
            if (Math.abs(dy) > Math.abs(movedBy)) {
                moved = list;
                movedBy = dy;
            }
        }
        if (moved == null) {
            return;
        }
        this.active = new WeakReference<>(moved);
        this.byFinger = false;
        final boolean hide = this.hiding.onScroll(movedBy, !moved.canScrollVertically(-1), touchingBar,
                moved.getHeight() / 2);
        if (hide && !this.out && !touchExploration()) {
            slide(true, true);
        } else if (!hide && this.out) {
            slide(false, true);
        }
    }

    /** A touch the app has already handled: follows a drag on a page that moves no views (#260). */
    void onTouch(MotionEvent event) {
        if (this.bar.getVisibility() != View.VISIBLE) {
            this.finger.cancel();
            return;
        }
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                if (!this.out && contains(this.bar, event.getX(), event.getY())) {
                    this.finger.cancel();
                } else {
                    this.finger.start(event.getX(), event.getY());
                }
                break;
            case MotionEvent.ACTION_MOVE:
                drag(event);
                break;
            case MotionEvent.ACTION_UP:
                drag(event);
                this.finger.lift(SystemClock.uptimeMillis());
                break;
            default: // a second finger, or the system took the gesture
                this.finger.cancel();
                break;
        }
    }

    private void drag(MotionEvent event) {
        if (this.finger.move(event.getX(), event.getY())) {
            final View scroller = scrollerAt(this.page, this.finger.startX(), this.finger.startY());
            if (scroller == null || !drawsItsOwnScroll(scroller)) {
                this.finger.cancel(); // nothing scrolls here, or its scroll events drive the bar
                return;
            }
            this.dragged = new WeakReference<>(scroller);
            this.finger.setPage(canScroll(scroller, 1), canScroll(scroller, -1));
        }
        followFinger();
    }

    /** Carries out what the finger asked for: on its touches, and before each frame as the page may move later. */
    private void followFinger() {
        final long now = SystemClock.uptimeMillis();
        if (this.out) {
            if (this.finger.wantsShow(now)) {
                show(true);
            }
            return;
        }
        if (!this.finger.wantsHide(now)) {
            return;
        }
        final View scroller = (this.dragged != null) ? this.dragged.get() : null;
        if (scroller == null || !isOnScreen(scroller) || touchExploration()) {
            this.finger.cancel();
            return;
        }
        if (!canScroll(scroller, -1)) {
            return; // still at its top: the page has not moved (yet)
        }
        this.finger.forget();
        this.hiding.hide();
        this.active = this.dragged;
        this.byFinger = true;
        this.lastTopCheck = now;
        slide(true, true);
    }

    /** The outermost view under the point that can scroll vertically there, searched as BottomSpace does. */
    private View scrollerAt(View view, float x, float y) {
        if (view == this.bar || view.getVisibility() != View.VISIBLE || !contains(view, x, y)) {
            return null;
        }
        if (canScroll(view, 1) || canScroll(view, -1)) {
            return view;
        }
        if (view instanceof ViewGroup group) {
            for (int index = group.getChildCount() - 1; index >= 0; index--) { // the topmost view first
                final View child = group.getChildAt(index);
                final View found = (child != null) ? scrollerAt(child, x, y) : null;
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    /** A page that fails to answer counts as one that cannot scroll, so the bar stays. */
    private static boolean canScroll(View view, int direction) {
        try {
            return view.canScrollVertically(direction);
        } catch (RuntimeException unknown) {
            return false;
        }
    }

    private boolean contains(View view, float x, float y) {
        return view.getGlobalVisibleRect(this.visible) && this.visible.contains((int) x, (int) y);
    }

    /**
     * Whether the view scrolls content that is not made of its child views. Such a view (Compose's, whose class
     * name is obfuscated) has to answer canScrollVertically itself; lists and scroll views leave that to View.
     * Web views leave the bar alone, as before.
     */
    private static boolean drawsItsOwnScroll(View scroller) {
        if (scroller instanceof WebView) {
            return false;
        }
        try {
            return scroller.getClass().getMethod("canScrollVertically", int.class).getDeclaringClass() != View.class;
        } catch (NoSuchMethodException | LinkageError unreadable) {
            return false;
        }
    }

    /**
     * Before each frame: brings a hidden bar back when the list that hid it is no longer on screen
     * or can no longer scroll up (another page, a page that cannot scroll, the list reset to its top).
     */
    void check() {
        if (this.watch != null) {
            followFinger();
        }
        if (!this.out) {
            return;
        }
        final View list = (this.active != null) ? this.active.get() : null;
        if (!this.enabled || list == null || !isOnScreen(list) || isAtTop(list)
                || touchExploration()) {
            show(true);
        }
    }

    /**
     * Whether the list that hid the bar cannot scroll up. A Compose page walks its whole content to answer,
     * so it is not asked on every frame, and once more when the frames stop.
     */
    private boolean isAtTop(View list) {
        if (this.byFinger) {
            final long now = SystemClock.uptimeMillis();
            if (now - this.lastTopCheck < TOP_CHECK_MS) {
                if (!this.topCheckPosted) {
                    this.topCheckPosted = this.bar.postDelayed(this.topCheck, TOP_CHECK_MS);
                }
                return false;
            }
            this.lastTopCheck = now;
            return !canScroll(list, -1);
        }
        return !list.canScrollVertically(-1);
    }

    private void checkTopLater() {
        this.topCheckPosted = false;
        this.bar.checkHideOnScroll();
    }

    /** Shows the bar (tab change, bar hidden or detached, setting off). */
    void show(boolean animate) {
        this.hiding.reset();
        this.finger.forget();
        if (this.out || this.moved) {
            slide(false, animate);
        }
    }

    /** Puts the bar back at once, without animation (failure fallback, detach). */
    void stop() {
        this.hiding.reset();
        this.finger.cancel();
        if (this.topCheckPosted) {
            this.topCheckPosted = false;
            this.bar.removeCallbacks(this.topCheck);
        }
        if (this.out || this.moved) {
            this.out = false;
            this.moved = false;
            stopSliding();
            place(0f);
        }
    }

    private void slide(boolean hide, boolean animate) {
        this.out = hide;
        final float target = hide ? ScrollHiding.hiddenOffset(this.bar.getHeight(), bottomMargin(this.bar),
                this.hiddenExtra) : 0f;
        this.moved = true;
        stopSliding();
        if (!animate || !this.bar.isAttachedToWindow()) {
            place(target);
            this.moved = hide;
            return;
        }
        final ValueAnimator animator = ValueAnimator.ofFloat(this.position, target);
        animator.setDuration(SLIDE_MS);
        animator.setInterpolator(SLIDE);
        animator.addUpdateListener((frame) -> place((float) frame.getAnimatedValue()));
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator ended) {
                if (HideOnScroll.this.sliding == ended) { // not one that a newer slide replaced
                    HideOnScroll.this.sliding = null;
                    HideOnScroll.this.moved = hide;
                }
            }
        });
        this.sliding = animator;
        animator.start();
    }

    private void stopSliding() {
        final ValueAnimator running = this.sliding;
        this.sliding = null;
        if (running != null) {
            running.cancel();
        }
    }

    private void place(float position) {
        this.position = position;
        this.bar.setSlide(position);
    }

    /** How far the list's content moved since the last event, 0 when unknown (new anchor). */
    private static int step(ViewGroup list, Track track) {
        final View anchor = (track.anchor != null) ? track.anchor.get() : null;
        if (anchor == null || anchor.getParent() != list) {
            // A middle child: the least likely to be recycled before the next event.
            final int count = list.getChildCount();
            final View child = (count > 0) ? list.getChildAt(count / 2) : null;
            track.anchor = (child != null) ? new WeakReference<>(child) : null;
            track.offset = offset(list, child);
            return 0;
        }
        final int now = offset(list, anchor);
        final int dy = now - track.offset;
        track.offset = now;
        return dy;
    }

    private static int offset(ViewGroup list, View anchor) {
        return ScrollHiding.contentOffset(list.getScrollY(), (anchor != null) ? anchor.getTop() : 0);
    }

    /** Attached, shown and at least partly on screen (a ViewPager page swiped away is not). */
    private boolean isOnScreen(View view) {
        return view.isAttachedToWindow() && view.isShown() && view.getGlobalVisibleRect(this.visible);
    }

    /** With TalkBack exploring by touch the bar stays, so it can always be found. */
    private boolean touchExploration() {
        try {
            final AccessibilityManager accessibility = this.bar.getContext()
                    .getSystemService(AccessibilityManager.class);
            return accessibility != null && accessibility.isTouchExplorationEnabled();
        } catch (RuntimeException unavailable) {
            return false;
        }
    }

    private static int bottomMargin(View view) {
        return (view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams margins) ? margins.bottomMargin : 0;
    }
}
