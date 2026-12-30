package app.southstar21.extension.instagram.mascot;

import android.app.Activity;
import android.content.res.Resources;
import android.graphics.Outline;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.ImageView;

import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

import app.southstar21.extension.instagram.IgIds;
import app.southstar21.extension.instagram.InstagramHooks;
import app.southstar21.extension.instagram.liquidglass.LiquidGlassNavBarPatch;
import app.southstar21.extension.instagram.Health;

/**
 * What's happening in Instagram, as the mascot needs it: touches (observed, never consumed),
 * scrolling, flings, double taps, the tab bar and its selected tab, which screen is showing,
 * and when something covers the screen. Built only from views and the window, no app hooks.
 * <p>
 * CONTRACT (owned by the signals work): keep the Listener and the public methods. All
 * callbacks come on the main thread. Coordinates are window coordinates in px.
 * <p>
 * How it stays cheap: touches are seen on their way through the window callback. Every frame
 * only the tab bar's own position, size and tabs are compared with the last frame (a few field
 * reads, no allocation). Anything that needs a search (finding the bar again, telling which
 * screen is up) runs at most a few times a second, and only after the view tree changed.
 */
public final class MascotSignals {
    public interface Listener {
        /** Every touch event on the window, before Instagram sees it. Never consume or keep it. */
        void onTouch(MotionEvent event);

        /**
         * A double tap that likely liked something: on a post's photo or video in the feed or
         * a list of posts, or on a reel (not its buttons or text), and not on the mascot.
         */
        void onDoubleTap(float x, float y);

        /** Content scrolling: signed vertical speed in px/s (positive = content moving up), 0 once it stops. */
        void onScroll(float velocity);

        /** A hard fling just ended in a fast scroll, px/s (signed like onScroll). */
        void onFling(float velocity);

        /**
         * The tab bar moved, resized, showed, hid or changed tab. {@code bar} is its visible
         * pill or strip in window px (null when there is none on screen), {@code tabCenterX}
         * the selected tab's center, NaN when unknown.
         * <p>
         * {@code bar} is reused for the next call: copy it to keep it.
         */
        void onBar(RectF bar, float tabCenterX);

        /** The selected tab changed; {@code fromX} and {@code toX} are tab centers in px. */
        void onTabChanged(float fromX, float toX);

        void onScreen(Mascot.Screen screen);

        /** The keyboard, a full screen video, the camera or a dialog covers the app, or stopped covering it. */
        void onCovered(boolean covered);

        /** Reels has been on screen for {@code minutes} in one run (called once per run when it passes the setting). */
        void onLongReels(int minutes);

        /** Pull to refresh started ({@code true}) or the new content arrived ({@code false}). */
        void onRefresh(boolean refreshing);
    }

    private static final String IG = "com.instagram.android";
    private static final String RECYCLER_VIEW = "androidx.recyclerview.widget.RecyclerView";

    /** The slow check (screen, cover, keyboard, Reels time) runs this often after a change... */
    private static final long CHECK_MS = 250;
    /** ...and this often otherwise, while the window draws. */
    private static final long IDLE_CHECK_MS = 1000;
    /** The view tree is walked for the screen at most this often after a layout... */
    static final long WALK_AFTER_LAYOUT_MS = 400;
    /** ...and after scrolling only (lists scroll without changing screens). */
    private static final long WALK_AFTER_SCROLL_MS = 1000;
    /** While the tab bar is missing it's looked for at most this often. */
    static final long BAR_LOOKUP_MS = 500;
    /** A fragment covering at least this much of the window counts as the screen. */
    private static final float SCREEN_AREA = 0.4f;
    /** Most views one search visits; Instagram's tree is a few thousand at most. */
    private static final int MAX_WALK = 6000;

    /** Scrolling has stopped once nothing scrolled for this long. */
    private static final long SCROLL_STOP_MS = 120;
    /** onScroll is sent at most this often while the speed changes. */
    private static final long SCROLL_EMIT_MS = 50;
    /** A hard release only counts as a fling if the content is seen moving this soon after it. */
    private static final long FLING_CONFIRM_MS = 200;
    /**
     * After a release the content's speed is modeled as decaying with this time constant (s).
     * Android's fling loses most of its speed early: this follows it closely enough for a
     * mascot's run, and the real scroll events still decide when it stops.
     */
    private static final float FLING_DECAY_S = 0.45f;
    /**
     * A hard fling: at least 3x the system's minimum fling speed, and never less than this
     * (dp/s). 3x the minimum alone is about 150dp/s, which every flick passes.
     */
    private static final float HARD_FLING_DP = 1000f;

    private static final long COVER_DEBOUNCE_MS = 250;

    /** A Reels run ends after this long away from Reels. */
    private static final long REELS_GAP_MS = 2 * 60_000L;
    private static final long REELS_TICK_MS = 15_000L;

    /** How far a finger pulls the top of the feed down before Instagram refreshes it. */
    private static final float PULL_DP = 80f;
    private static final long REFRESH_SETTLE_MS = 600;
    private static final long REFRESH_TIMEOUT_MS = 3000;
    private static final long REFRESH_POLL_MS = 150;

    /** The one watching now, so a second start() can't leave two hooks reporting. */
    private static WeakReference<MascotSignals> current = new WeakReference<>(null);
    private static final Map<Class<?>, Boolean> recyclerClasses = new HashMap<>();

    // The Reels run, kept across restarts of the signals (the overlay refreshing, say).
    private static long reelsRunMs;
    /** When the current stretch in Reels started (elapsed realtime), -1 when not in Reels. */
    private static long reelsSince = -1;
    /** When Reels was last left, 0 if never. */
    private static long reelsLeftAt;
    private static boolean reelsFired;

    private final WeakReference<Activity> activityRef;
    final WeakReference<Window> windowRef;
    final WeakReference<View> decorRef;
    Listener listener;
    boolean stopped;
    final Handler handler = new Handler(Looper.getMainLooper());
    final float density;
    final int touchSlop, doubleTapSlop, minFling, maxFling;
    private final float hardFling;
    final int tabBarId, fragmentTagId, feedTabId, clipsTabId;
    /** Instagram's bottom sheets, and what they are put in when the first one opens. */
    final int sheetId, sheetParentId;

    final Rect rect = new Rect();
    final RectF work = new RectF();
    final int[] location = new int[2];
    final Outline outline = new Outline();
    private long lastFailLog;

    // region Start and stop

    /** The signals' parts, each in its own class. */
    final SignalsTouches windowTouches = new SignalsTouches(this);
    final SignalsTabBar tabBar = new SignalsTabBar(this);

    private MascotSignals(Activity activity, Listener listener) {
        this.activityRef = new WeakReference<>(activity);
        Window window = activity.getWindow();
        this.windowRef = new WeakReference<>(window);
        this.decorRef = new WeakReference<>(window.getDecorView());
        this.listener = listener;
        Resources res = activity.getResources();
        this.density = res.getDisplayMetrics().density;
        ViewConfiguration config = ViewConfiguration.get(activity);
        this.touchSlop = config.getScaledTouchSlop();
        this.doubleTapSlop = config.getScaledDoubleTapSlop();
        this.minFling = config.getScaledMinimumFlingVelocity();
        this.maxFling = config.getScaledMaximumFlingVelocity();
        this.hardFling = Math.max(3f * minFling, HARD_FLING_DP * density);
        this.tabBarId = IgIds.find(activity, "tab_bar");
        this.sheetId = IgIds.find(activity, "bottom_sheet_container");
        this.sheetParentId = IgIds.find(activity, "activity_and_camera_shared_views_main_container");
        this.fragmentTagId = IgIds.find(activity, "fragment_container_view_tag");
        this.feedTabId = IgIds.find(activity, "feed_tab");
        this.clipsTabId = IgIds.find(activity, "clips_tab");
    }

    /** Starts watching {@code activity}'s window. Call {@link #stop()} when the overlay goes. */
    public static MascotSignals start(Activity activity, Listener listener) {
        MascotSignals previous = current.get();
        if (previous != null) previous.stop();
        MascotSignals signals = new MascotSignals(activity, listener);
        current = new WeakReference<>(signals);
        try {
            signals.begin();
        } catch (Throwable t) {
            Log.e(InstagramHooks.TAG, "Mascot signals failed to start", t);
            Health.report(MascotPatch.FEATURE, t);
        }
        return signals;
    }

    private void begin() {
        Window window = windowRef.get();
        View decor = decorRef.get();
        if (window == null || decor == null) return;
        Window.Callback top = window.getCallback();
        if (top != null) windowTouches.hook(window, top);
        ViewTreeObserver observer = decor.getViewTreeObserver();
        observer.addOnPreDrawListener(preDraw);
        observer.addOnGlobalLayoutListener(globalLayout);
        observer.addOnScrollChangedListener(scrollChanged);
        observer.addOnWindowFocusChangeListener(focusChange);
        focused = decor.hasWindowFocus();
        // Posted, so the overlay holds the returned signals before the first callbacks.
        requestCheck(0);
    }

    /** Stops watching: unhooks the window and the view tree. No callbacks after this. */
    public void stop() {
        if (stopped) return;
        stopped = true;
        try {
            Window window = windowRef.get();
            if (windowTouches.tap != null) {
                windowTouches.tap.owner = null;
                // Still on top: put back what was there. Wrapped by someone since: stay in
                // their chain, passing everything through.
                if (window != null && window.getCallback() == windowTouches.hooked) window.setCallback(windowTouches.tap.base);
            }
            View decor = decorRef.get();
            if (decor != null) {
                ViewTreeObserver observer = decor.getViewTreeObserver();
                if (observer.isAlive()) {
                    observer.removeOnPreDrawListener(preDraw);
                    observer.removeOnGlobalLayoutListener(globalLayout);
                    observer.removeOnScrollChangedListener(scrollChanged);
                    observer.removeOnWindowFocusChangeListener(focusChange);
                }
            }
            tabBar.forgetBarListeners();
            handler.removeCallbacksAndMessages(null);
            // Time from here on isn't watched: close the stretch in Reels.
            leaveReels(SystemClock.elapsedRealtime());
            if (windowTouches.velocity != null) {
                windowTouches.velocity.recycle();
                windowTouches.velocity = null;
            }
        } catch (Throwable t) {
            Log.e(InstagramHooks.TAG, "Mascot signals failed to stop", t);
        }
        listener = null;
        if (current.get() == this) current = new WeakReference<>(null);
    }

    // endregion

    // region Public helpers

    /** The current bar, or null; same values as the last {@link Listener#onBar}. Copy it to keep it. */
    public RectF bar() {
        return tabBar.barShown ? tabBar.reportedBar : null;
    }

    public Mascot.Screen screen() {
        return screen;
    }

    /** Whether something covers the app, as last sent to {@link Listener#onCovered}. */
    public boolean covered() {
        return covered;
    }

    /**
     * Where the mascot is, in window px: double taps there are its own, not likes. Copied;
     * null or empty for none.
     */
    public void setIgnoreRect(RectF r) {
        if (r == null) windowTouches.ignoreRect.setEmpty();
        else windowTouches.ignoreRect.set(r);
    }

    /**
     * The overlay opened a window of its own (its menu, a sheet): the app losing focus to it
     * doesn't count as covered. Call with false once it's gone.
     */
    public void setOwnWindowShowing(boolean showing) {
        if (ownWindow == showing) return;
        ownWindow = showing;
        requestCheck(0);
    }

    /** Whole minutes of the Reels run going on now (0 once it ended), e.g. for "That's 40 minutes of Reels". */
    public int reelsMinutes() {
        long now = SystemClock.elapsedRealtime();
        if (reelsSince < 0 && (reelsLeftAt == 0 || now - reelsLeftAt > REELS_GAP_MS)) return 0;
        long ms = reelsRunMs + (reelsSince >= 0 ? now - reelsSince : 0);
        return (int) (ms / 60_000L);
    }

    // endregion

    // region Touches: the window callback

    /** Our wrapper around the window's callback. Pass-through once {@code owner} is null. */
    /** A post's photo or video is at least this share of the window's width... */
    static final float MEDIA_MIN_WIDTH = 0.85f;
    /** ...and at least this tall (dp). */
    static final float MEDIA_MIN_DP = 180f;
    /** A button is at most this share of the window's width... */
    private static final float BUTTON_MAX_WIDTH = 0.6f;
    /** ...and at most this tall (dp): a tab, a link, a Follow button, not a row or a tile. */
    private static final float BUTTON_MAX_DP = 120f;

    /** The overlay's own views carry this as their tag: looking under a point skips them. */
    static final Object OURS = new Object();

    /**
     * What a touch at ({@code x}, {@code y}) in {@code root}'s px lands on: the topmost view
     * there that is a leaf, or a group that draws a background or takes clicks (a see-through
     * container lets the look carry on to what's under it). Views carrying {@link #OURS}, and
     * plain leaves filling the window without taking clicks (an overlay that only draws), are
     * skipped. Translation and scrolling are followed, scale and rotation aren't. Null when
     * nothing is there. Allocates nothing.
     */
    static View viewAt(View root, float x, float y) {
        if (!(root instanceof ViewGroup)) return null;
        return hitIn((ViewGroup) root, x, y, root.getWidth(), root.getHeight(), 0);
    }

    private static View hitIn(ViewGroup group, float x, float y, int windowW, int windowH, int depth) {
        for (int i = group.getChildCount() - 1; i >= 0; i--) {
            View child = group.getChildAt(i);
            if (child == null || child.getVisibility() != View.VISIBLE || child.getAlpha() < 0.05f
                    || child.getTag() == OURS) {
                continue;
            }
            float cx = x + group.getScrollX() - child.getLeft() - child.getTranslationX();
            float cy = y + group.getScrollY() - child.getTop() - child.getTranslationY();
            if (cx < 0 || cy < 0 || cx >= child.getWidth() || cy >= child.getHeight()) continue;
            boolean takes = child.isClickable() || child.isLongClickable();
            if (child instanceof ViewGroup) {
                if (depth < 64) {
                    View inner = hitIn((ViewGroup) child, cx, cy, windowW, windowH, depth + 1);
                    if (inner != null) return inner;
                }
                if (child.getBackground() == null && !takes) continue;
                return child;
            }
            if (!takes && child.getWidth() >= windowW * 0.98f && child.getHeight() >= windowH * 0.9f) continue;
            // The glass bar's blur and lens layers reach well above the bar without taking
            // touches: what's under them (a post's like row) is what a touch there lands on.
            if (!takes && isOwnLayer(child)) continue;
            return child;
        }
        return null;
    }

    /** One of the patches' own views (the glass bar's layers), not Instagram's. */
    private static boolean isOwnLayer(View view) {
        // Class.getName() is cached after the first call: nothing allocated.
        return view.getClass().getName().startsWith(OWN_PACKAGE);
    }

    private static final String OWN_PACKAGE = "app.southstar21.";

    /**
     * One of Instagram's buttons under a touch at ({@code x}, {@code y}) in {@code root}'s px,
     * or null. Looks the way the touch would go: down to the topmost view there taking clicks,
     * passing through views that don't (the touch goes on through those too, like the glass
     * bar's layers reaching above the bar). That view is a button when it's button sized (see
     * {@link #buttonOf}), or, when it's wide (a whole row taking clicks), when the point is on
     * a small icon inside it. Views with one of Instagram's known button ids (a post's like,
     * comment, share and save: Litho draws them inside plain hosts, with a clickable wrapper
     * around each) count whatever takes their clicks. Allocates nothing; for a touch or a
     * settle, never per frame.
     */
    static View buttonAt(View root, float x, float y, float density) {
        if (!(root instanceof ViewGroup)) return null;
        resolveButtonIds(root);
        float maxW = root.getWidth() * BUTTON_MAX_WIDTH, maxH = BUTTON_MAX_DP * density;
        View t = targetIn((ViewGroup) root, x, y, maxW, maxH, 0);
        if (t == null) return null;
        if (isButtonId(t.getId())) return t;
        if (t.isClickable() || t.isLongClickable()) return buttonSized(t, maxW, maxH) ? t : null;
        // A small icon inside a wide view taking clicks.
        return t instanceof ImageView ? t : null;
    }

    /**
     * What a touch at ({@code x}, {@code y}) in {@code group}'s px goes to: a view with a known
     * button id, the topmost view taking clicks (or, inside a wide one, the small icon at the
     * point), or a see-through-less container drawing over what's under it (not a button).
     * Null when it goes on to what's under {@code group}.
     */
    private static View targetIn(ViewGroup group, float x, float y, float maxW, float maxH, int depth) {
        for (int i = group.getChildCount() - 1; i >= 0; i--) {
            View child = group.getChildAt(i);
            if (child == null || child.getVisibility() != View.VISIBLE || child.getAlpha() < 0.05f
                    || child.getTag() == OURS) {
                continue;
            }
            float cx = x + group.getScrollX() - child.getLeft() - child.getTranslationX();
            float cy = y + group.getScrollY() - child.getTop() - child.getTranslationY();
            if (cx < 0 || cy < 0 || cx >= child.getWidth() || cy >= child.getHeight()) continue;
            if (isButtonId(child.getId()) && buttonSized(child, maxW, maxH)) return child;
            boolean takes = child.isClickable() || child.isLongClickable();
            if (child instanceof ViewGroup) {
                if (depth < 64) {
                    View inner = targetIn((ViewGroup) child, cx, cy, maxW, maxH, depth + 1);
                    if (inner != null) return inner;
                }
                if (takes) {
                    if (buttonSized(child, maxW, maxH)) return child;
                    View icon = iconIn((ViewGroup) child, cx, cy, maxW * 0.5f, maxH, 0);
                    return icon != null ? icon : child;
                }
                // A see-through container lets the touch carry on; one drawing a background
                // hides what's under it, and a list or a pager keeps the touch to scroll.
                if (isOwnLayer(child)) continue;
                if (child.getBackground() != null || scrolls(child)) return child;
                continue;
            }
            if (takes) return child;
            // A leaf taking no clicks: the touch goes on through it.
        }
        return null;
    }

    private static boolean scrolls(View v) {
        return v.canScrollVertically(1) || v.canScrollVertically(-1)
                || v.canScrollHorizontally(1) || v.canScrollHorizontally(-1);
    }

    private static boolean buttonSized(View v, float maxW, float maxH) {
        return v.getWidth() <= maxW && v.getHeight() <= maxH;
    }

    /** The small icon (an image no bigger than {@code maxW} by {@code maxH}) at the point, or null. */
    private static View iconIn(ViewGroup group, float x, float y, float maxW, float maxH, int depth) {
        for (int i = group.getChildCount() - 1; i >= 0; i--) {
            View child = group.getChildAt(i);
            if (child == null || child.getVisibility() != View.VISIBLE || child.getAlpha() < 0.05f) continue;
            float cx = x + group.getScrollX() - child.getLeft() - child.getTranslationX();
            float cy = y + group.getScrollY() - child.getTop() - child.getTranslationY();
            if (cx < 0 || cy < 0 || cx >= child.getWidth() || cy >= child.getHeight()) continue;
            if (child instanceof ViewGroup) {
                return depth < 8 ? iconIn((ViewGroup) child, cx, cy, maxW, maxH, depth + 1) : null;
            }
            return child instanceof ImageView && buttonSized(child, maxW, maxH) ? child : null;
        }
        return null;
    }

    /** Instagram's button ids that Litho draws inside plain hosts taking no clicks themselves. */
    private static final String[] BUTTON_ID_NAMES = {
            "row_feed_button_like", "row_feed_button_comment", "row_feed_button_share",
            "row_feed_button_save", "reposts_ufi_icon",
    };
    private static final int[] buttonIds = new int[BUTTON_ID_NAMES.length];
    private static boolean buttonIdsResolved;

    private static void resolveButtonIds(View root) {
        if (buttonIdsResolved) return;
        buttonIdsResolved = true;
        Resources res = root.getResources();
        String own = root.getContext().getPackageName();
        for (int i = 0; i < BUTTON_ID_NAMES.length; i++) {
            int id = res.getIdentifier(BUTTON_ID_NAMES[i], "id", IG);
            if (id == 0 && !IG.equals(own)) id = res.getIdentifier(BUTTON_ID_NAMES[i], "id", own);
            buttonIds[i] = id;
        }
    }

    private static boolean isButtonId(int id) {
        if (id == View.NO_ID || id == 0) return false;
        for (int known : buttonIds) {
            if (known == id) return true;
        }
        return false;
    }

    /**
     * The button {@code hit} is part of: the first view taking clicks within a few parents,
     * if it's button sized (at most {@link #BUTTON_MAX_WIDTH} of the window's width and
     * {@link #BUTTON_MAX_DP} tall). Null for none, or for a row, a tile or a whole page.
     */
    static View buttonOf(View hit, float windowW, float density) {
        View v = hit;
        for (int i = 0; v != null && i < 5; i++) {
            if (v.isClickable() || v.isLongClickable()) {
                return v.getWidth() <= windowW * BUTTON_MAX_WIDTH && v.getHeight() <= BUTTON_MAX_DP * density ? v : null;
            }
            ViewParent parent = v.getParent();
            v = parent instanceof View ? (View) parent : null;
        }
        return null;
    }

    /**
     * Whether a tap at {@code hit} pressed something: a view taking clicks within a few
     * parents, short of a container filling a good part of the window (a page that swallows
     * touches isn't a button).
     */
    static boolean pressesSomething(View hit, float windowArea) {
        View v = hit;
        for (int i = 0; v != null && i < 5; i++) {
            if (v.getWidth() * (float) v.getHeight() >= windowArea * SCREEN_AREA) return false;
            if (v.isClickable() || v.isLongClickable()) return true;
            ViewParent parent = v.getParent();
            v = parent instanceof View ? (View) parent : null;
        }
        return false;
    }

    // endregion

    // region Scrolling and flings

    /** After a release: the speed it let go with, decaying (see {@link #FLING_DECAY_S}). */
    boolean decaying;
    private float decayFrom;
    private long decayStart;
    /** A hard release waiting for the content to move before it's a fling; 0 for none. */
    float flingPending;
    private long releasedAt;
    private long lastScrollAt;
    private float sentScroll;
    private long sentScrollAt;
    private boolean stopCheckPosted;

    /** The finger lifted: how fast it was going decides whether the content glides on. */
    void release() {
        windowTouches.velocity.computeCurrentVelocity(1000, maxFling);
        float vy = windowTouches.velocity.getYVelocity();
        float vx = windowTouches.velocity.getXVelocity();
        if (Math.abs(vx) > Math.abs(vy)) return;
        // Finger moving up moves the content up: positive.
        float speed = -vy;
        long now = SystemClock.uptimeMillis();
        if (Math.abs(vy) >= minFling) {
            decaying = true;
            decayFrom = speed;
            decayStart = now;
        }
        if (Math.abs(vy) >= hardFling) {
            flingPending = speed;
            releasedAt = now;
        }
    }

    /**
     * Something scrolled (the tree observer doesn't say what or by how much). The speed comes
     * from the finger while it's down and from the release afterwards; these events only say
     * the content really is moving, and their stopping says it stopped.
     */
    private void onScrolled() {
        long now = SystemClock.uptimeMillis();
        lastScrollAt = now;
        barDirty = true;
        scrollDirty = true;
        if (flingPending != 0f) {
            float fling = flingPending;
            flingPending = 0f;
            Listener l = listener;
            if (now - releasedAt <= FLING_CONFIRM_MS && l != null) l.onFling(fling);
        }
        sendScroll(speedNow(now), now);
        if (!stopCheckPosted) {
            stopCheckPosted = true;
            handler.postDelayed(scrollStopCheck, SCROLL_STOP_MS);
        }
    }

    private float speedNow(long now) {
        if (windowTouches.fingerDown) {
            if (windowTouches.velocity == null) return 0f;
            windowTouches.velocity.computeCurrentVelocity(1000, maxFling);
            float vy = windowTouches.velocity.getYVelocity();
            // Sideways (paging): not content scrolling for the mascot.
            return Math.abs(windowTouches.velocity.getXVelocity()) > Math.abs(vy) ? 0f : -vy;
        }
        if (!decaying) return 0f;
        float v = decayFrom * (float) Math.exp(-(now - decayStart) / 1000f / FLING_DECAY_S);
        if (Math.abs(v) < minFling) {
            decaying = false;
            return 0f;
        }
        return v;
    }

    private void sendScroll(float speed, long now) {
        if (speed == sentScroll) return;
        float change = Math.abs(speed - sentScroll);
        boolean worth = speed == 0f || (change > Math.max(40f * density, Math.abs(sentScroll) * 0.1f)
                && now - sentScrollAt >= SCROLL_EMIT_MS);
        if (!worth) return;
        sentScroll = speed;
        sentScrollAt = now;
        Listener l = listener;
        if (l != null) l.onScroll(speed);
    }

    private final Runnable scrollStopCheck = new Runnable() {
        @Override
        public void run() {
            stopCheckPosted = false;
            if (stopped) return;
            try {
                long now = SystemClock.uptimeMillis();
                long since = now - lastScrollAt;
                if (since < SCROLL_STOP_MS) {
                    stopCheckPosted = true;
                    handler.postDelayed(this, SCROLL_STOP_MS - since);
                    return;
                }
                decaying = false;
                flingPending = 0f;
                // Always said, even when no speed was worth sending (a short, slow scroll):
                // what's under the mascot moved all the same.
                sentScroll = 0f;
                sentScrollAt = now;
                Listener l = listener;
                if (l != null) l.onScroll(0f);
            } catch (Throwable t) {
                fail("Mascot scroll check failed", t);
            }
        }
    };

    /** Content scrolled within the last moment and hasn't been told stopped yet. */
    boolean scrollingNow() {
        return stopCheckPosted;
    }

    // endregion

    // region Tree observer

    private boolean focused;
    /** The view tree changed (a layout) since the last walk; or only scrolled. */
    boolean layoutDirty = true, scrollDirty;
    /** Something about the bar may have changed that the per-frame look can't see. */
    boolean barDirty = true;
    private long lastCheck, checkAt;
    private boolean checkPending;

    private final ViewTreeObserver.OnPreDrawListener preDraw = () -> {
        if (stopped) return true;
        try {
            onFrame();
        } catch (Throwable t) {
            fail("Mascot frame check failed", t);
        }
        return true;
    };

    private final ViewTreeObserver.OnGlobalLayoutListener globalLayout = () -> layoutDirty = true;

    private final ViewTreeObserver.OnScrollChangedListener scrollChanged = () -> {
        if (stopped) return;
        try {
            onScrolled();
        } catch (Throwable t) {
            fail("Mascot scroll tracking failed", t);
        }
    };

    private final ViewTreeObserver.OnWindowFocusChangeListener focusChange = hasFocus -> {
        if (stopped) return;
        focused = hasFocus;
        layoutDirty = true;
        requestCheck(0);
    };

    private final Runnable slowCheck = () -> {
        checkPending = false;
        if (stopped) return;
        try {
            check();
        } catch (Throwable t) {
            fail("Mascot check failed", t);
        }
    };

    /** Runs {@link #check} in {@code delayMs}, unless it's already due sooner. */
    void requestCheck(long delayMs) {
        long at = SystemClock.uptimeMillis() + Math.max(0, delayMs);
        if (checkPending && checkAt <= at) return;
        handler.removeCallbacks(slowCheck);
        checkPending = true;
        checkAt = at;
        handler.postAtTime(slowCheck, at);
    }

    /** Every frame: only the bar's own state, then the slow check if it's due. */
    private void onFrame() {
        ViewGroup bar = tabBar.barRef.get();
        // A sheet slides in without a layout, after the last walk that could have seen it.
        boolean sheet = tabBar.sheetShows();
        if (sheet != tabBar.sheetOpen) {
            tabBar.sheetOpen = sheet;
            layoutDirty = true;
            tabBar.updateBar();
            updateCovered();
        }
        if (bar != null) {
            long signature = tabBar.barSignature(bar);
            if (signature != tabBar.lastBarSignature || barDirty) {
                // It moved without a layout (swiped to the camera, say): the screen may change too.
                if (signature != tabBar.lastBarSignature) layoutDirty = true;
                tabBar.lastBarSignature = signature;
                barDirty = false;
                tabBar.updateBar();
            }
        }
        boolean busy = layoutDirty || scrollDirty || bar == null || refreshing;
        long interval = busy ? CHECK_MS : IDLE_CHECK_MS;
        requestCheck(interval - (SystemClock.uptimeMillis() - lastCheck));
    }

    /**
     * The slow part: the callback is still ours, the bar is found, which screen is up, what
     * covers it and the Reels run. At most a few times a second.
     */
    private void check() {
        long now = SystemClock.uptimeMillis();
        lastCheck = now;
        Activity activity = activityRef.get();
        View decor = decorRef.get();
        if (activity == null || decor == null || activity.isDestroyed()) return;
        windowTouches.checkHook();
        tabBar.glass = LiquidGlassNavBarPatch.barActive();
        tabBar.findBar(activity, now);
        tabBar.findSheets(decor, now);
        boolean walkDue = (layoutDirty && now - lastWalk >= WALK_AFTER_LAYOUT_MS)
                || (scrollDirty && now - lastWalk >= WALK_AFTER_SCROLL_MS);
        if (walkDue) {
            layoutDirty = false;
            scrollDirty = false;
            lastWalk = now;
            walk(decor);
        } else if (layoutDirty || scrollDirty) {
            requestCheck((layoutDirty ? WALK_AFTER_LAYOUT_MS : WALK_AFTER_SCROLL_MS) - (now - lastWalk));
        }
        tabBar.updateBar();
        updateCovered();
        updateReels();
    }

    // endregion

    // region The screen

    Mascot.Screen screen = Mascot.Screen.OTHER;
    /** The screen is a list of posts (the feed's own, or one opened from a profile or a grid). */
    boolean postsScreen;
    /** Stories, the camera or the like are on top: they cover the app for the mascot. */
    private boolean viewerOnTop;
    private long lastWalk;
    private final WeakHashMap<Object, String> modules = new WeakHashMap<>();
    private WeakReference<View> feedRoot = new WeakReference<>(null);

    // Results of one walk.
    private String topModule;
    private View topRoot;
    private boolean topAfterBar;
    private boolean barSeen;
    private int visited;
    private float windowArea;

    /**
     * Instagram's screens are fragments whose root view carries the fragment in a view tag, and
     * each fragment names itself through getModuleName(), which isn't obfuscated: "feed_timeline"
     * for the home feed, "clips_viewer_*" for Reels, "reel_*" for stories. The screen is the
     * last (so topmost) fragment covering a good part of the window. One that comes after the
     * bar in drawing order and overlaps it (stories, a sheet) covers the bar.
     */
    private void walk(View decor) {
        topModule = null;
        topRoot = null;
        topAfterBar = false;
        barSeen = false;
        visited = 0;
        windowArea = decor.getWidth() * (float) decor.getHeight();
        if (fragmentTagId != 0 && windowArea > 0) visit(decor);

        Mascot.Screen next = Mascot.Screen.OTHER;
        boolean viewer = false;
        boolean posts = false;
        String module = topModule;
        if (module != null) {
            // A list of posts opened from a profile, a hashtag or a grid ("feed_contextual_*"):
            // double taps there like too.
            posts = module.startsWith("feed_");
            if (module.equals("feed_timeline")) next = Mascot.Screen.FEED;
            else if (module.startsWith("clips_viewer")) next = Mascot.Screen.REELS;
            else if (module.startsWith("reel_") || module.contains("camera") || module.contains("capture")) viewer = true;
        } else {
            // No fragment found: go by the selected tab.
            View tab = tabBar.selectedRef.get();
            int id = tab != null ? tab.getId() : 0;
            if (id != 0 && id == feedTabId) next = Mascot.Screen.FEED;
            else if (id != 0 && id == clipsTabId) next = Mascot.Screen.REELS;
        }
        View feed = next == Mascot.Screen.FEED ? topRoot : null;
        if (feedRoot.get() != feed) feedRoot = new WeakReference<>(feed);

        // Stories and the camera hide the bar even where they don't overlap it.
        boolean covers = viewer;
        ViewGroup bar = tabBar.barRef.get();
        if (!covers && topRoot != null && topAfterBar && bar != null && bar.isShown()
                && topRoot.getGlobalVisibleRect(rect)) {
            bar.getLocationInWindow(location);
            covers = rect.left < location[0] + bar.getWidth() && rect.right > location[0]
                    && rect.top < location[1] + bar.getHeight() && rect.bottom > location[1];
        }
        topRoot = null;
        viewerOnTop = viewer;
        postsScreen = posts;
        if (covers != tabBar.barCovered) {
            tabBar.barCovered = covers;
            barDirty = true;
        }
        if (next != screen) {
            screen = next;
            if (next != Mascot.Screen.FEED) endRefresh();
            Listener l = listener;
            if (l != null) l.onScreen(next);
        }
    }

    private void visit(View view) {
        if (++visited > MAX_WALK || view.getVisibility() != View.VISIBLE) return;
        if (view == tabBar.barRef.get()) {
            barSeen = true;
            return;
        }
        Object fragment = view.getTag(fragmentTagId);
        if (fragment != null && view.getAlpha() > 0.05f && view.getGlobalVisibleRect(rect)
                && rect.width() * (float) rect.height() >= windowArea * SCREEN_AREA) {
            String module = moduleOf(fragment);
            if (!module.isEmpty()) {
                topModule = module;
                topRoot = view;
                topAfterBar = barSeen;
            }
        }
        if (!(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        // A list's items are posts, not screens; only pages filling it (a pager's) can hold one.
        boolean list = isRecyclerView(view);
        int width = group.getWidth() * 4 / 5;
        int height = group.getHeight() * 4 / 5;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (list && (child.getWidth() < width || child.getHeight() < height)) continue;
            visit(child);
        }
    }

    private String moduleOf(Object fragment) {
        String module = modules.get(fragment);
        if (module == null) {
            try {
                module = String.valueOf(fragment.getClass().getMethod("getModuleName").invoke(fragment));
            } catch (Throwable t) {
                module = "";
            }
            modules.put(fragment, module);
        }
        return module;
    }

    static boolean isRecyclerView(View view) {
        Class<?> type = view.getClass();
        Boolean known = recyclerClasses.get(type);
        if (known != null) return known;
        boolean result = false;
        for (Class<?> c = type; c != null && c != View.class; c = c.getSuperclass()) {
            if (RECYCLER_VIEW.equals(c.getName())) {
                result = true;
                break;
            }
        }
        recyclerClasses.put(type, result);
        return result;
    }

    // endregion

    // region Covered

    private boolean covered;
    /** The covered state waiting out the debounce, and since when (0 for none). */
    private boolean coverWanted;
    private long coverSince;
    private boolean ownWindow;

    private final Runnable coverCheck = () -> {
        if (stopped) return;
        try {
            updateCovered();
        } catch (Throwable t) {
            fail("Mascot cover check failed", t);
        }
    };

    /** Reports a change in what covers the app once it has lasted {@link #COVER_DEBOUNCE_MS}. */
    private void updateCovered() {
        boolean now = isCovered();
        if (now == covered) {
            coverSince = 0;
            return;
        }
        long time = SystemClock.uptimeMillis();
        if (coverSince == 0 || coverWanted != now) {
            coverWanted = now;
            coverSince = time;
            handler.removeCallbacks(coverCheck);
            handler.postDelayed(coverCheck, COVER_DEBOUNCE_MS);
            return;
        }
        if (time - coverSince < COVER_DEBOUNCE_MS) {
            handler.removeCallbacks(coverCheck);
            handler.postDelayed(coverCheck, COVER_DEBOUNCE_MS - (time - coverSince));
            return;
        }
        coverSince = 0;
        covered = now;
        if (now) endRefresh();
        Listener l = listener;
        if (l != null) l.onCovered(now);
    }

    /**
     * The keyboard is up, another window has focus (a dialog, the shade, another activity),
     * stories, the camera or a sheet are on top, or the bar is gone with the status bar hidden (a full
     * screen video or viewer). A page without the bar but with the status bar (a chat) isn't.
     */
    @SuppressWarnings("deprecation")
    private boolean isCovered() {
        View decor = decorRef.get();
        if (decor == null) return false;
        if (!focused && !ownWindow) return true;
        if (viewerOnTop || tabBar.sheetOpen) return true;
        boolean ime;
        boolean statusHidden;
        WindowInsets insets = decor.getRootWindowInsets();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && insets != null) {
            ime = insets.isVisible(WindowInsets.Type.ime());
            statusHidden = !insets.isVisible(WindowInsets.Type.statusBars());
        } else {
            decor.getWindowVisibleDisplayFrame(rect);
            ime = decor.getHeight() - rect.bottom > decor.getHeight() * 0.15f;
            Window window = windowRef.get();
            statusHidden = (decor.getWindowSystemUiVisibility() & View.SYSTEM_UI_FLAG_FULLSCREEN) != 0
                    || (window != null
                    && (window.getAttributes().flags & WindowManager.LayoutParams.FLAG_FULLSCREEN) != 0);
        }
        if (ime) return true;
        return !tabBar.barShown && tabBar.barEverShown && statusHidden;
    }

    // endregion

    // region Long Reels runs

    private boolean reelsTickPosted;

    private final Runnable reelsTick = () -> {
        reelsTickPosted = false;
        if (stopped) return;
        try {
            updateReels();
        } catch (Throwable t) {
            fail("Mascot Reels timer failed", t);
        }
    };

    /**
     * Counts time on Reels while the app has focus. A run carries on through breaks of up to
     * {@link #REELS_GAP_MS} (a profile, a DM) and is reported once when it passes the setting.
     */
    private void updateReels() {
        // Stopped from a listener during a check: stop() already closed the stretch.
        if (stopped) return;
        long now = SystemClock.elapsedRealtime();
        Activity activity = activityRef.get();
        View decor = decorRef.get();
        // Focus alone can outlast the screen going off; a hidden or destroyed window isn't watching.
        boolean in = screen == Mascot.Screen.REELS && focused && decor != null
                && decor.isShown() && decor.getWindowVisibility() == View.VISIBLE
                && activity != null && !activity.isDestroyed();
        if (!in) {
            leaveReels(now);
            if (reelsTickPosted) {
                reelsTickPosted = false;
                handler.removeCallbacks(reelsTick);
            }
            return;
        }
        if (reelsSince < 0) {
            if (reelsLeftAt == 0 || now - reelsLeftAt > REELS_GAP_MS) {
                reelsRunMs = 0;
                reelsFired = false;
            }
            reelsSince = now;
        }
        if (reelsFired || !MascotPatch.REELS_YAWN.get()) return;
        // Videos may play without the window drawing, so the run is also checked on a timer
        // (only while it can still fire: reelsMinutes() needs no timer).
        if (!reelsTickPosted) {
            reelsTickPosted = true;
            handler.postDelayed(reelsTick, REELS_TICK_MS);
        }
        int minutes = reelsMinutes();
        if (minutes < MascotPatch.REELS_MINUTES.get()) return;
        reelsFired = true;
        Listener l = listener;
        if (l != null) l.onLongReels(minutes);
    }

    private static void leaveReels(long now) {
        if (reelsSince < 0) return;
        reelsRunMs += now - reelsSince;
        reelsSince = -1;
        reelsLeftAt = now;
    }

    // endregion

    // region Pull to refresh

    /*
     * Nothing in the views says the feed is refreshing without a bytecode hook (its spinner is
     * drawn by the list's pull to refresh wrapper, which has no public state), so this is a
     * heuristic: a finger that goes down on the feed's list while the list is at its top, drags
     * down at least PULL_DP without first moving up or sideways, and lets go there while the
     * list is still at its top, has pulled to refresh. It ends when the first few items of the
     * list change (count, identity or height) after REFRESH_SETTLE_MS, when the feed is left
     * or covered, or after REFRESH_TIMEOUT_MS at the latest.
     */

    boolean pullCandidate;
    private WeakReference<View> feedList = new WeakReference<>(null);
    private boolean refreshing;
    private long refreshStart;
    private long refreshSnapshot;
    private boolean snapshotTaken;
    private WeakReference<View> refreshList = new WeakReference<>(null);

    void startPull(float x, float y) {
        if (screen != Mascot.Screen.FEED || covered || refreshing) return;
        View list = feedList();
        if (list == null || list.canScrollVertically(-1)) return;
        list.getLocationInWindow(location);
        if (x < location[0] || y < location[1] || x > location[0] + list.getWidth()
                || y > location[1] + list.getHeight()) {
            return;
        }
        pullCandidate = true;
    }

    void endPull(MotionEvent up) {
        if (!pullCandidate) return;
        pullCandidate = false;
        View list = feedList.get();
        if (list == null || up.getY() - windowTouches.downY < PULL_DP * density || list.canScrollVertically(-1)) return;
        refreshing = true;
        refreshStart = SystemClock.uptimeMillis();
        snapshotTaken = false;
        refreshList = new WeakReference<>(list);
        handler.removeCallbacks(refreshCheck);
        handler.postDelayed(refreshCheck, REFRESH_POLL_MS);
        Listener l = listener;
        if (l != null) l.onRefresh(true);
    }

    private final Runnable refreshCheck = () -> {
        if (stopped || !refreshing) return;
        try {
            checkRefresh();
        } catch (Throwable t) {
            fail("Mascot refresh check failed", t);
        }
    };

    private void checkRefresh() {
        long elapsed = SystemClock.uptimeMillis() - refreshStart;
        View list = refreshList.get();
        if (list == null || !list.isAttachedToWindow() || elapsed >= REFRESH_TIMEOUT_MS) {
            endRefresh();
            return;
        }
        if (!snapshotTaken) {
            if (elapsed >= REFRESH_SETTLE_MS) {
                refreshSnapshot = contentOf(list);
                snapshotTaken = true;
            }
        } else if (contentOf(list) != refreshSnapshot) {
            endRefresh();
            return;
        }
        handler.postDelayed(refreshCheck, REFRESH_POLL_MS);
    }

    private void endRefresh() {
        if (!refreshing) return;
        refreshing = false;
        handler.removeCallbacks(refreshCheck);
        refreshList = new WeakReference<>(null);
        Listener l = listener;
        if (l != null) l.onRefresh(false);
    }

    /** The list's first few items, folded into a number that changes when new content arrives. */
    private static long contentOf(View list) {
        if (!(list instanceof ViewGroup)) return 0;
        ViewGroup group = (ViewGroup) list;
        int n = group.getChildCount();
        long h = n;
        for (int i = 0; i < Math.min(3, n); i++) {
            View item = group.getChildAt(i);
            h = h * 31 + System.identityHashCode(item);
            h = h * 31 + item.getHeight();
        }
        return h;
    }

    private View bestList;
    private float bestArea;

    /** The feed's list: its biggest RecyclerView, looked for only when a gesture needs it. */
    private View feedList() {
        View list = feedList.get();
        if (list != null && list.isAttachedToWindow() && list.isShown()) return list;
        View root = feedRoot.get();
        if (root == null || !root.isAttachedToWindow()) return null;
        bestList = null;
        bestArea = 0;
        visited = 0;
        findList(root);
        list = bestList;
        bestList = null;
        feedList = new WeakReference<>(list);
        return list;
    }

    private void findList(View view) {
        if (++visited > MAX_WALK || view.getVisibility() != View.VISIBLE) return;
        if (isRecyclerView(view)) {
            // Vertical lists only (a stories tray scrolls sideways).
            if ((view.canScrollVertically(1) || view.canScrollVertically(-1) || view.getHeight() > view.getWidth())
                    && view.getGlobalVisibleRect(rect)) {
                float area = rect.width() * (float) rect.height();
                if (area > bestArea) {
                    bestArea = area;
                    bestList = view;
                }
            }
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) findList(group.getChildAt(i));
        }
    }

    // endregion

    /** Logs a failure, at most once every 10 s, so a broken check can't flood the log. */
    void fail(String what, Throwable t) {
        long now = SystemClock.uptimeMillis();
        if (lastFailLog != 0 && now - lastFailLog < 10_000) return;
        lastFailLog = now;
        Log.e(InstagramHooks.TAG, what, t);
    }
}
