package app.southstar21.extension.instagram.mascot;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.graphics.RectF;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.Choreographer;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.widget.FrameLayout;

import java.lang.ref.WeakReference;
import java.util.Random;

import app.southstar21.extension.instagram.InstagramHooks;
import app.southstar21.extension.instagram.consciousgate.ConsciousGatePatch;

/**
 * The mascot on screen: a {@link MascotView} added on top of the main activity's decor view,
 * only as big as the mascot, so every touch elsewhere goes straight to Instagram. It lives in
 * its home (the bar, a bubble or the edges), reacts to {@link MascotSignals}, and handles its
 * own touches: tap to pet, drag and throw, long press for its menu, push off the bar to tuck.
 * <p>
 * It moves by translation only, stepped by one frame callback that runs while something
 * moves and stops once it settles. Asleep or hidden, nothing ticks.
 * <p>
 * With no tab bar on screen (a chat, the camera, a full screen page), a mascot that lives on
 * the bar fades away and comes back with the bar, so it never covers a composer or a button.
 * <p>
 * The bubble rests tucked into its side edge, a slice of it showing (on the left in Reels,
 * whose buttons are on the right); a tap brings it out, and it tucks back in after a few
 * seconds. Tucked in, a touch on one of Instagram's buttons under it goes through, and when
 * it settles with a button under it, it steps aside along the edge. The mascot on the bar
 * does the same along the rim, sits down into the bar where it can't, and lets touches on
 * buttons in front of it through.
 * <p>
 * CONTRACT (owned by the overlay work): keep the public methods; the patch and the sheets call them.
 */
@SuppressLint("ClickableViewAccessibility")
public final class MascotOverlay implements MascotSignals.Listener {
    private static final String TAG = InstagramHooks.TAG;
    private static final long HOUR_MS = 60 * 60 * 1000L;
    /** Sits this far into the glass, so it reads as standing on the rim. */
    private static final float RIM_DP = 1.5f;
    /** Taps in a quick run that unlock the secret form. */
    private static final int SECRET_TAPS = 5;
    /** Its size in Reels, where it's smaller and dimmer. */
    private static final float REELS_SCALE = 0.8f;
    /** In Reels, on the bar, at most this much of it (dp) shows above the bar: under the seek line. */
    private static final float REELS_ABOVE_BAR_DP = 18f;

    /** At rest the bubble tucks into its side edge with only this share of its width showing. */
    private static final float BUBBLE_PEEK = 0.4f;
    /** Out of its edge (tapped, dragged), it tucks back in after this long without a touch. */
    private static final long DOCK_AFTER_MS = 4000;
    /**
     * The bubble's first spot (a share of the window height), clear of the profile's tabs and
     * the Messages list's "See more". MascotPatch.bubbleY() starts from the same value.
     */
    private static final float DEFAULT_BUBBLE_Y = 0.72f;
    /** In Reels the bubble (on the left edge) stays above this share of the window: the reel's account and caption. */
    private static final float REELS_BUBBLE_BOTTOM = 0.74f;

    // What to do once the current move arrives.
    private static final int THEN_NOTHING = 0;
    private static final int THEN_SETTLE = 1;
    private static final int THEN_TUCK = 2;
    private static final int THEN_LOOK = 3;
    private static final int THEN_RECOVER = 4;
    private static final int THEN_HOME = 5;
    private static final int THEN_WALK_ON = 6;

    private static MascotOverlay current;

    private final WeakReference<Activity> activity;
    private final ViewGroup decor;
    private final Stage view;
    private final Body body;
    private final MascotMotion motion;
    private final float density;
    private final int touchSlop;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random random = new Random();
    private MascotSignals signals;
    private MascotBits.Bubble bubble;
    private MascotBits.Heart heart;
    private MascotBits.Speech speech;
    private MascotBits.Close close;
    private MascotBits.Handle handle;
    private boolean destroyed;

    // Settings, read by reload().
    private Mascot.Home home;
    private float size, bodyHeight, bubbleRadius;
    private boolean followsFinger, runsWhileScrolling, reactsToLikes, inReels, yawns, reducedMotion;
    private float followRange;
    private float chattiness = Float.NaN;
    private long napAfterMs = 20_000;

    // The world around it.
    private final RectF bar = new RectF();
    private boolean hasBar;
    private float tabX = Float.NaN;
    private Mascot.Screen screen = Mascot.Screen.OTHER;
    private boolean covered;
    private int topInset, bottomInset;
    private boolean windowShown = true;
    /** The main window has focus (no sheet, menu or dialog of ours or anyone's on top). */
    private boolean focused = true;
    /** Covered, unfocused or in the background: time doesn't count toward its nap. */
    private boolean away;
    /** It fell asleep while out of sight: it wakes as it comes back into view. */
    private boolean sleptUnseen;
    private int width, height;

    // Its state.
    private boolean placed;
    private long hiddenUntil;
    private int tucked;
    /** Where it went to look at a tap, NaN while at home. */
    private float awayX = Float.NaN;
    private int then;
    /** The current move heads for its home, so it follows the bar moving underneath. */
    private boolean headingHome;
    private boolean walking;
    private int walkDirection = 1;
    private boolean scrollRunning;
    private int runDirection = 1;
    private float bubbleSideNow = 1, bubbleYNow = DEFAULT_BUBBLE_Y;
    /** The bubble is all the way out of its edge (tapped or dragged), not tucked in. */
    private boolean bubbleOut;
    /** Stepped aside from a button: the docked bubble along its edge (px), the mascot on the bar along the rim (x, NaN at its tab). */
    private float dodgeY;
    private float dodgeX = Float.NaN;
    /** On the bar with buttons just above it wherever it could stand: sat down into the bar's top edge. */
    private boolean rimSunk;
    // Along the edges.
    private int edgeSide = 1;
    private float edgeY = Float.NaN;
    private boolean edgeUp = true;
    private boolean edgeOnBar;
    private float edgeBarX = Float.NaN;

    // Looks, eased in the frame loop.
    private float alpha, alphaTarget, scale = 1f, scaleTarget = 1f, rotation, rotationTarget;

    // The window's touches.
    private boolean ownGesture, scrolled, secondTap;
    /** The down time of the touch that last woke it, to tell a waking tap from a pet. */
    private long wokeDownTime = -1;
    private float downX, downY;
    private long downTime, lastUpTime;
    private long lastTouchMs = SystemClock.uptimeMillis();
    private boolean napPending;
    private float tapX, tapY;

    // Its own touches.
    private boolean grabbing, dragging, longPressed, wokeOnDown;
    private final int[] decorOnScreen = new int[2];
    private float fingerX, fingerY, pressX, pressY, grabDx, grabDy, flingX, flingY;
    private long lastMoveTime;
    private boolean closeHot, closeShown;
    private float handleDownX;

    // The heart on its way.
    private float heartT = -1f, heartX0, heartY0;

    // Its line: measured size, and whether it opens to the right of its head.
    private int speechW, speechH;
    private boolean speechRight;

    private final RectF ownRect = new RectF();
    private final RectF sentRect = new RectF();
    private int decorChildren = -1;

    private boolean looping;
    private long lastFrameNanos;
    private final Choreographer.FrameCallback frame = this::onFrame;

    private MascotOverlay(Activity activity, ViewGroup decor) {
        this.activity = new WeakReference<>(activity);
        this.decor = decor;
        density = activity.getResources().getDisplayMetrics().density;
        touchSlop = ViewConfiguration.get(activity).getScaledTouchSlop();
        view = new Stage(activity, this);
        body = view.body();
        motion = new MascotMotion(density);
    }

    // region Public API

    /** Shows the mascot on {@code activity} (once; later calls refresh it). */
    public static void attach(Activity activity) {
        try {
            // A destroyed activity isn't always finishing (a configuration change), and its
            // window is gone: nothing to show on, and keeping it would leak it.
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
            MascotOverlay overlay = current;
            if (overlay != null && !overlay.destroyed && overlay.activity.get() == activity
                    && overlay.view.isAttachedToWindow()) {
                // This runs on every focus change, also when the app loses focus to its own
                // menu: only focus coming back means the menu (if it was open) is gone.
                if (!activity.hasWindowFocus()) return;
                if (overlay.signals != null) overlay.signals.setOwnWindowShowing(false);
                overlay.reload(false);
                return;
            }
            if (overlay != null) overlay.destroy();
            if (!(activity.getWindow().getDecorView() instanceof ViewGroup)) return;
            if (!activity.getWindow().getDecorView().isAttachedToWindow()) return;
            overlay = new MascotOverlay(activity, (ViewGroup) activity.getWindow().getDecorView());
            if (overlay.body == null) {
                Log.w(TAG, "Mascot has no body to show");
                return;
            }
            current = overlay;
            overlay.install(activity);
        } catch (Throwable t) {
            Log.e(TAG, "Mascot failed to attach", t);
            detach();
        }
    }

    /** Takes it off the screen and stops watching. */
    public static void detach() {
        try {
            MascotOverlay overlay = current;
            current = null;
            if (overlay != null) overlay.destroy();
        } catch (Throwable t) {
            Log.e(TAG, "Mascot failed to detach", t);
        }
    }

    /** The one on screen, or null. */
    public static MascotOverlay current() {
        MascotOverlay overlay = current;
        return overlay == null || overlay.destroyed ? null : overlay;
    }

    /** Reads the settings again (look, size, home, moves), e.g. after the studio applied. */
    public void refresh() {
        try {
            reload(true);
            if (destroyed) return;
            // Changing it in the settings is asking to see it, so it comes back if hidden or tucked.
            if (hiddenUntil != 0 || tucked != 0) comeBack();
            // A change from the studio or the menu wakes it to show itself off, and counts as a touch.
            lastTouchMs = SystemClock.uptimeMillis();
            if (body.isAsleep()) wake();
            else handler.removeCallbacks(fallAsleep);
            scheduleNap();
        } catch (Throwable t) {
            Log.e(TAG, "Mascot failed to refresh", t);
        }
    }

    public void pet() {
        try {
            if (destroyed) return;
            handler.removeCallbacks(fallAsleep);
            // A sleeping one only wakes up.
            body.pet();
            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            view.wakeFrames();
        } catch (Throwable t) {
            Log.e(TAG, "Mascot failed to purr", t);
        }
    }

    /** Naps until the next touch. */
    public void nap() {
        try {
            if (destroyed) return;
            handler.removeCallbacks(bout);
            handler.removeCallbacks(fallAsleep);
            hideSpeech();
            stopScrollRun();
            if (walking && then == THEN_WALK_ON) {
                // Asleep it doesn't glide on along the wall.
                motion.stop();
                stopWalking();
                then = THEN_NOTHING;
                edgeY = motion.y;
            }
            sleptUnseen = false;
            body.sleep();
            view.wakeFrames();
        } catch (Throwable t) {
            Log.e(TAG, "Mascot failed to nap", t);
        }
    }

    /**
     * Its menu closed, however it closed. Call before running what was picked: the app
     * losing focus from here on (to the studio, say) is something covering it again.
     */
    public void menuClosed() {
        try {
            if (destroyed) return;
            if (signals != null) signals.setOwnWindowShowing(false);
            if (home == Mascot.Home.BUBBLE && bubbleOut) scheduleDock(DOCK_AFTER_MS);
        } catch (Throwable t) {
            Log.e(TAG, "Mascot failed to close its menu", t);
        }
    }

    /** Fades out for an hour (stored, so a restart keeps it hidden); it comes back on its own. */
    public void hideForAnHour() {
        try {
            if (destroyed) return;
            hiddenUntil = System.currentTimeMillis() + HOUR_MS;
            MascotPatch.setHiddenUntil(hiddenUntil);
            handler.removeCallbacks(hiddenCheck);
            handler.postDelayed(hiddenCheck, HOUR_MS);
            hideSpeech();
            showClose(false);
            updatePresence();
            updateHandle();
        } catch (Throwable t) {
            Log.e(TAG, "Mascot failed to hide", t);
        }
    }

    /** Brings it back from being tucked or hidden. */
    public void comeBack() {
        try {
            if (destroyed) return;
            handler.removeCallbacks(hiddenCheck);
            if (hiddenUntil != 0) {
                hiddenUntil = 0;
                MascotPatch.setHiddenUntil(0);
            }
            int side = tucked;
            if (side != 0) {
                tucked = 0;
                MascotPatch.setTucked(0);
                showHandle(false);
                if (placed && width > 0) {
                    // Slides back in from the side it went out of.
                    motion.jumpTo(side < 0 ? -size : width + size, homeY());
                    alpha = 1f;
                    view.setAlpha(1f);
                }
            }
            updatePresence();
            if (side != 0 && placed && shown()) {
                view.setVisibility(View.VISIBLE);
                walkTo(homeX(), homeY(), THEN_SETTLE, true);
            }
            if (body.isAsleep()) body.wake();
            body.express(Mascot.Expression.HAPPY, 1200);
            view.wakeFrames();
        } catch (Throwable t) {
            Log.e(TAG, "Mascot failed to come back", t);
        }
    }

    /** Where it is on screen in window px, e.g. to open its menu above it. */
    public RectF bounds() {
        RectF out = new RectF();
        if (!destroyed && placed) bodyRect(out);
        return out;
    }

    // endregion

    // region Setting up and tearing down

    private void install(Activity activity) {
        view.setTag(MascotSignals.OURS);
        view.setTapToPet(false);
        view.setOutlineProvider(null);
        // Above Instagram's content and the glass bar (plain children of the decor), below
        // anything of ours with a real elevation (banners, the restart screen).
        view.setElevation(2 * density);
        view.setOnTouchListener(this::onOwnTouch);
        view.setAlpha(0f);
        view.setVisibility(View.INVISIBLE);
        width = decor.getWidth();
        height = decor.getHeight();
        readInsets();
        reload(false);
        decor.addView(view, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.START));
        view.addOnLayoutChangeListener(viewLayout);
        view.addOnAttachStateChangeListener(attachState);
        decor.addOnLayoutChangeListener(decorLayout);
        decor.getViewTreeObserver().addOnGlobalLayoutListener(keepOnTop);
        decor.getViewTreeObserver().addOnWindowFocusChangeListener(focusChange);
        focused = decor.hasWindowFocus();

        signals = MascotSignals.start(activity, this);
        Mascot.Screen now = signals.screen();
        if (now != null) screen = now;
        covered = signals.covered();
        onBar(signals.bar(), Float.NaN);
        updateAway();
        scheduleNap();
    }

    private void destroy() {
        destroy(true);
    }

    /**
     * Stops everything. {@code removeNow} false is for the view's own detach callback: that
     * runs while the decor walks its children to detach them, and taking children out of the
     * decor right then makes that walk read past the end of its list (a crash in the
     * framework), so the views are taken out on the next message instead.
     */
    private void destroy(boolean removeNow) {
        if (destroyed) return;
        destroyed = true;
        if (current == this) current = null;
        handler.removeCallbacksAndMessages(null);
        Choreographer.getInstance().removeFrameCallback(frame);
        looping = false;
        try {
            if (signals != null) signals.stop();
        } catch (Throwable t) {
            Log.e(TAG, "Mascot signals failed to stop", t);
        }
        signals = null;
        decor.removeOnLayoutChangeListener(decorLayout);
        ViewTreeObserver observer = decor.getViewTreeObserver();
        if (observer.isAlive()) {
            observer.removeOnGlobalLayoutListener(keepOnTop);
            observer.removeOnWindowFocusChangeListener(focusChange);
        }
        view.removeOnLayoutChangeListener(viewLayout);
        view.removeOnAttachStateChangeListener(attachState);
        if (removeNow) {
            removeViews();
        } else {
            handler.post(this::removeViewsLater);
        }
    }

    private void removeViews() {
        remove(view);
        remove(heart);
        remove(speech);
        remove(close);
        remove(handle);
    }

    private void removeViewsLater() {
        try {
            removeViews();
        } catch (Throwable t) {
            Log.e(TAG, "Mascot failed to take its views away", t);
        }
    }

    private static void remove(View child) {
        if (child == null) return;
        child.animate().cancel();
        ViewParent parent = child.getParent();
        if (parent instanceof ViewGroup) ((ViewGroup) parent).removeView(child);
    }

    /** Re-reads the settings and its stored state; {@code squash} gives a little squish to show it took. */
    private void reload(boolean squash) {
        if (destroyed) return;
        // Where home was, to move it along only if it's there and home itself moved.
        boolean atHome = false;
        if (placed && home != null && width > 0 && motion.mode == MascotMotion.REST) {
            atHome = Math.abs(motion.x - homeX()) < 1f && Math.abs(motion.y - homeY()) < 1f;
        }
        Mascot.Character character = MascotPatch.character();
        float newSize = MascotPatch.SIZE.get() * density;
        boolean sizeChanged = newSize != size;
        size = newSize;
        float h = MascotArt.bodyHeight(character, size);
        bodyHeight = h > 0 ? h : size;
        bubbleRadius = size * 0.92f;
        body.setLook(character, MascotPatch.HUE.get(), MascotPatch.wear(), MascotPatch.secretToday());
        body.setBounce(MascotPatch.BOUNCE.get() / 100f);
        // Setting it plans the next glance and fidget anew: only when it changed.
        float newChattiness = MascotPatch.CHATTINESS.get() / 100f;
        if (newChattiness != chattiness) {
            chattiness = newChattiness;
            body.setChattiness(newChattiness);
        }
        followsFinger = MascotPatch.FOLLOWS_FINGER.get();
        runsWhileScrolling = MascotPatch.RUNS_WHILE_SCROLLING.get();
        reactsToLikes = MascotPatch.REACTS_TO_LIKES.get();
        inReels = MascotPatch.IN_REELS.get();
        yawns = MascotPatch.REELS_YAWN.get();
        followRange = MascotPatch.FOLLOW_RANGE.get() / 100f;
        napAfterMs = MascotPatch.NAP_AFTER.get() * 1000L;
        reducedMotion = readReducedMotion();
        view.setContentDescription(MascotPatch.name());

        Mascot.Home newHome = MascotPatch.home();
        boolean homeChanged = newHome != home;
        home = newHome;
        if (sizeChanged) view.setBodySize(size);
        if (home == Mascot.Home.BUBBLE) {
            if (bubble == null) bubble = new MascotBits.Bubble(view.getContext(), density);
            if (view.getBackground() != bubble) view.setBackground(bubble);
            // Room under the feet for the lower half of the bubble.
            view.setBaseInset(bubbleRadius - bodyHeight / 2f + 5 * density);
            if (view.getWidth() > 0) bubble.place(view.feetX(), view.feetY() - bodyHeight / 2f, bubbleRadius);
            bubbleSideNow = MascotPatch.bubbleSide() < 0 ? -1 : 1;
            float y = MascotPatch.bubbleY();
            bubbleYNow = y;
        } else {
            if (view.getBackground() != null) view.setBackground(null);
            view.setBaseInset(0);
        }

        // Hidden for an hour, maybe since before a restart.
        long until = MascotPatch.hiddenUntil();
        long left = until - System.currentTimeMillis();
        handler.removeCallbacks(hiddenCheck);
        if (left > 0) {
            hiddenUntil = until;
            handler.postDelayed(hiddenCheck, left);
        } else {
            if (until != 0) MascotPatch.setHiddenUntil(0);
            hiddenUntil = 0;
        }
        // Only the bar has ends to tuck it past.
        int stored = MascotPatch.tucked();
        if (home != Mascot.Home.BAR && stored != 0) {
            MascotPatch.setTucked(0);
            stored = 0;
        }
        tucked = stored;

        if (homeChanged) {
            awayX = Float.NaN;
            edgeOnBar = false;
            bubbleOut = false;
            dodgeY = 0f;
            dodgeX = Float.NaN;
            rimSunk = false;
            handler.removeCallbacks(dockLater);
            handler.removeCallbacks(dodge);
            handler.removeCallbacks(dodgeLate);
            handler.removeCallbacks(bout);
            handler.removeCallbacks(climb);
            rotationTarget = home == Mascot.Home.EDGES ? wallRotation() : 0f;
            if (placed && !dragging) {
                if (alpha > 0.05f) hopTo(homeX(), homeY(), home == Mascot.Home.EDGES ? THEN_WALK_ON : THEN_SETTLE);
                else placeHome();
            }
        } else if (atHome && !dragging && motion.mode == MascotMotion.REST) {
            // The size or the bubble's spot may have changed. Away from home (looking at a
            // tap, back from a throw) it stays put: its walk home picks up the new spot.
            float x = homeX(), y = homeY();
            if (x != motion.x || y != motion.y) motion.jumpTo(x, y);
        }
        updatePresence();
        updateHandle();
        if (home == Mascot.Home.EDGES && !edgeOnBar) scheduleBout(1500);
        if (squash) body.squash(0.35f);
        view.wakeFrames();
        apply();
    }

    /** The overlay's mascot view: also tells it when the app goes to the background. */
    @SuppressLint("ViewConstructor")
    private static final class Stage extends MascotView {
        private final MascotOverlay overlay;

        Stage(Context context, MascotOverlay overlay) {
            super(context);
            this.overlay = overlay;
        }

        @Override
        protected void onWindowVisibilityChanged(int visibility) {
            super.onWindowVisibilityChanged(visibility);
            try {
                overlay.onWindowShown(visibility == View.VISIBLE);
            } catch (Throwable t) {
                Log.e(TAG, "Mascot failed on window visibility", t);
            }
        }
    }

    /** The app went to the background or came back: nothing walks or moves while unseen. */
    private void onWindowShown(boolean shown) {
        if (windowShown == shown || destroyed) return;
        windowShown = shown;
        if (shown) {
            loop();
            if (home == Mascot.Home.EDGES) {
                if (edgeOnBar) scheduleClimb(8000);
                else scheduleBout(2000);
            }
        } else {
            handler.removeCallbacks(bout);
            handler.removeCallbacks(climb);
        }
        updateAway();
    }

    /** The main window gained or lost focus: a sheet, menu or dialog (ours or not) came or went. */
    private final ViewTreeObserver.OnWindowFocusChangeListener focusChange = this::onFocusChanged;

    private void onFocusChanged(boolean hasFocus) {
        try {
            if (destroyed) return;
            focused = hasFocus;
            updateAway();
        } catch (Throwable t) {
            Log.e(TAG, "Mascot failed to follow the focus", t);
        }
    }

    private final View.OnLayoutChangeListener viewLayout = this::onViewLayout;

    private void onViewLayout(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
        try {
            view.setPivotX(view.feetX());
            view.setPivotY(view.feetY());
            if (bubble != null) bubble.place(view.feetX(), view.feetY() - bodyHeight / 2f, bubbleRadius);
            if (!placed && width > 0 && view.getWidth() > 0) {
                placed = true;
                placeHome();
                updatePresence();
                updateHandle();
            }
            apply();
        } catch (Throwable e) {
            Log.e(TAG, "Mascot layout failed", e);
        }
    }

    private final View.OnLayoutChangeListener decorLayout = this::onDecorLayout;

    private void onDecorLayout(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
        try {
            int w = r - l, h = b - t;
            readInsets();
            if (w == width && h == height) return;
            width = w;
            height = h;
            // Turned or resized: everything is somewhere else now.
            if (!placed && view.getWidth() > 0 && width > 0) placed = true;
            if (!dragging) placeHome();
            updateHandle();
            updatePresence();
        } catch (Throwable e) {
            Log.e(TAG, "Mascot failed to follow the window", e);
        }
    }

    private final View.OnAttachStateChangeListener attachState = new View.OnAttachStateChangeListener() {
        @Override
        public void onViewAttachedToWindow(View v) {
        }

        @Override
        public void onViewDetachedFromWindow(View v) {
            // The activity went (or someone took the view away): let go of everything.
            try {
                destroy(false);
            } catch (Throwable t) {
                Log.e(TAG, "Mascot failed to clean up", t);
            }
        }
    };

    /**
     * Keeps it above whatever Instagram adds to the decor later. Its small elevation already
     * draws it above plain siblings; this puts it last again, checked only when the number of
     * children changes.
     */
    private final ViewTreeObserver.OnGlobalLayoutListener keepOnTop = this::stayOnTop;

    private void stayOnTop() {
        try {
            int count = decor.getChildCount();
            if (count == decorChildren) return;
            decorChildren = count;
            if (count == 0 || isOurs(decor.getChildAt(count - 1))) return;
            if (view.getParent() == decor) view.bringToFront();
            if (heart != null && heart.getParent() == decor) heart.bringToFront();
            if (speech != null && speech.getParent() == decor) speech.bringToFront();
            if (close != null && close.getParent() == decor) close.bringToFront();
            if (handle != null && handle.getParent() == decor) handle.bringToFront();
            decorChildren = decor.getChildCount();
        } catch (Throwable t) {
            Log.e(TAG, "Mascot failed to stay on top", t);
        }
    }

    private boolean isOurs(View child) {
        return child == view || child == heart || child == speech || child == close || child == handle;
    }

    @SuppressWarnings("deprecation")
    private void readInsets() {
        int top = Math.round(24 * density), bottom = 0;
        if (Build.VERSION.SDK_INT >= 23) {
            WindowInsets insets = decor.getRootWindowInsets();
            if (insets != null) {
                top = insets.getStableInsetTop();
                bottom = insets.getStableInsetBottom();
            }
        }
        topInset = top;
        bottomInset = bottom;
    }

    private boolean readReducedMotion() {
        try {
            return android.provider.Settings.Global.getFloat(view.getContext().getContentResolver(),
                    android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f;
        } catch (Throwable t) {
            return false;
        }
    }

    // endregion

    // region Where home is

    private float homeX() {
        switch (home) {
            case BUBBLE: {
                float r = bubbleRadius * scaleTarget;
                if (bubbleOut) return bubbleSide() < 0 ? 8 * density + r : width - 8 * density - r;
                // Tucked into the edge, only a slice showing: the window clips the rest.
                float peek = 2 * r * BUBBLE_PEEK;
                return bubbleSide() < 0 ? peek - r : width - peek + r;
            }
            case EDGES:
                if (edgeOnBar) return clampToBar(Float.isNaN(edgeBarX) ? motion.x : edgeBarX);
                return wallX();
            default:
                if (!Float.isNaN(awayX)) return clampToBar(awayX);
                // Stepped aside along the rim from a button above its tab.
                if (!Float.isNaN(dodgeX)) return clampToBar(dodgeX);
                if (!Float.isNaN(tabX)) return clampToBar(tabX);
                return hasBar ? bar.centerX() : width - size;
        }
    }

    private float homeY() {
        switch (home) {
            case BUBBLE:
                return bubbleCenterY(dodgeY) + bodyHeight / 2f;
            case EDGES:
                if (edgeOnBar) return floorY();
                if (Float.isNaN(edgeY)) edgeY = edgeBottom();
                return MascotMotion.clamp(edgeY, edgeTop(), edgeBottom());
            default:
                return floorY();
        }
    }

    /** The bar's rim, or just above the navigation bar when there is no bar. */
    private float floorY() {
        if (!hasBar) return height - bottomInset - 4 * density;
        float y = bar.top + RIM_DP * density;
        if (home == Mascot.Home.BAR && (screen == Mascot.Screen.REELS || rimSunk)) y += sinkDepth();
        return y;
    }

    /**
     * How far the mascot living on the bar sits down into the bar's top edge, in Reels (the
     * seek line runs just above the bar) or with buttons just above the bar wherever it could
     * stand: its head stays within {@link #REELS_ABOVE_BAR_DP} of the bar, never deeper than a
     * third of the bar (clear of the tab icons) or about half of itself.
     */
    private float sinkDepth() {
        float tall = bodyHeight * (screen == Mascot.Screen.REELS ? REELS_SCALE : 1f);
        float sink = tall - REELS_ABOVE_BAR_DP * density;
        return MascotMotion.clamp(sink, 0f, Math.min(tall * 0.45f, bar.height() * 0.3f));
    }

    /** The bubble's side here: in Reels always the left, away from the reel's buttons on the right. */
    private int bubbleSide() {
        if (screen == Mascot.Screen.REELS) return -1;
        return bubbleSideNow < 0 ? -1 : 1;
    }

    /** The bubble's center y with its spot moved by {@code offset} px, kept on screen and above the bar. */
    private float bubbleCenterY(float offset) {
        float r = bubbleRadius, pad = 8 * density;
        float top = topInset + r + pad;
        float bottom = (hasBar ? bar.top : height - bottomInset) - r - pad;
        if (screen == Mascot.Screen.REELS) bottom = Math.min(bottom, height * REELS_BUBBLE_BOTTOM - r);
        return MascotMotion.clamp(bubbleYNow * height + offset, top, Math.max(top, bottom));
    }

    /** Keeps x on the flat part of the bar's rim, clear of its rounded ends. */
    private float clampToBar(float x) {
        if (!hasBar) return MascotMotion.clamp(x, size, Math.max(size, width - size));
        float inset = Math.max(bar.height() / 2f, size * 0.6f);
        float lo = bar.left + inset, hi = bar.right - inset;
        return hi < lo ? bar.centerX() : MascotMotion.clamp(x, lo, hi);
    }

    private float wallX() {
        return edgeSide > 0 ? width - density : density;
    }

    /** Feet against the wall: turned a quarter so it stands on the screen edge. */
    private float wallRotation() {
        return edgeSide > 0 ? -90f : 90f;
    }

    private float edgeTop() {
        return topInset + 72 * density + size * 0.6f;
    }

    private float edgeBottom() {
        float bottom = (hasBar ? bar.top : height - bottomInset) - size * 1.2f - 16 * density;
        return Math.max(edgeTop(), bottom);
    }

    private void placeHome() {
        if (!placed || width == 0) return;
        if (motion.mode != MascotMotion.REST) motion.stop();
        if (walking) stopWalking();
        then = THEN_NOTHING;
        headingHome = false;
        if (home == Mascot.Home.EDGES && !edgeOnBar) rotationTarget = wallRotation();
        else if (home != Mascot.Home.EDGES) rotationTarget = 0f;
        if (rotation != rotationTarget) {
            rotation = rotationTarget;
            view.setRotation(rotation);
        }
        motion.jumpTo(homeX(), homeY());
        apply();
    }

    // endregion

    // region Showing and hiding

    private boolean shown() {
        return alphaTarget > 0f;
    }

    /** Works out whether it should be on screen, how opaque and how big, and eases there. */
    private void updatePresence() {
        if (destroyed) return;
        boolean reels = screen == Mascot.Screen.REELS;
        boolean show = placed && hiddenUntil == 0 && tucked == 0 && !covered
                && !(reels && !inReels) && (home != Mascot.Home.BAR || hasBar);
        float a = show ? (reels ? 0.7f : 1f) : 0f;
        float s = covered ? 0.5f : (reels ? REELS_SCALE : 1f);
        if (a == alphaTarget && s == scaleTarget) return;
        boolean appearing = a > 0f && alphaTarget == 0f;
        alphaTarget = a;
        scaleTarget = s;
        if (appearing) {
            if (alpha < 0.05f && !dragging) {
                // Comes in where it lives, a bit small, and grows to size.
                placeHome();
                scale = s * 0.6f;
                view.setScaleX(scale);
                view.setScaleY(scale);
            }
            view.setVisibility(View.VISIBLE);
            view.wakeFrames();
            if (home == Mascot.Home.EDGES && !edgeOnBar) scheduleBout(2000);
            // Back in view: a fresh start for its nap.
            if (!away) freshStart();
            requestDodge(700);
        }
        if (!show) {
            handler.removeCallbacks(drift);
            handler.removeCallbacks(bout);
            hideSpeech();
            stopScrollRun();
        }
        loop();
    }

    /** Faded all the way out: stop drawing, and wait at home for the next time. */
    private void hiddenFully() {
        view.setVisibility(View.INVISIBLE);
        if (dragging) return;
        // It comes back tucked into its edge.
        bubbleOut = false;
        handler.removeCallbacks(dockLater);
        heartT = -1f;
        if (heart != null) heart.setVisibility(View.GONE);
        awayX = Float.NaN;
        placeHome();
    }

    // endregion

    // region Frames

    private void loop() {
        if (looping || destroyed || !windowShown) return;
        looping = true;
        lastFrameNanos = 0;
        Choreographer.getInstance().postFrameCallback(frame);
    }

    private void onFrame(long nanos) {
        looping = false;
        if (destroyed) return;
        try {
            float dt = lastFrameNanos == 0 ? 1f / 60f
                    : MascotMotion.clamp((nanos - lastFrameNanos) / 1e9f, 0.001f, 0.05f);
            lastFrameNanos = nanos;
            if (tick(dt) && windowShown) {
                looping = true;
                Choreographer.getInstance().postFrameCallback(frame);
            }
        } catch (Throwable t) {
            Log.e(TAG, "Mascot frame failed", t);
        }
    }

    /** One frame: moves, fades, the heart. Returns whether another frame is needed. */
    private boolean tick(float dt) {
        if (motion.mode != MascotMotion.REST) {
            int events = motion.step(dt);
            if ((events & MascotMotion.TOOK_OFF) != 0) {
                body.stretch(0.6f);
                view.wakeFrames();
            }
            if ((events & (MascotMotion.BOUNCED | MascotMotion.LANDED)) != 0) {
                body.squash(Math.min(1f, 0.2f + motion.impact * 0.6f));
                view.wakeFrames();
            }
            if ((events & MascotMotion.ARRIVED) != 0) arrived();
        }
        boolean more = !motion.settled();

        if (alpha != alphaTarget) {
            alpha = approach(alpha, alphaTarget, dt, 12f, 0.01f);
            view.setAlpha(alpha);
            if (alpha == 0f && alphaTarget == 0f) hiddenFully();
            more |= alpha != alphaTarget;
        }
        if (scale != scaleTarget) {
            scale = approach(scale, scaleTarget, dt, 14f, 0.004f);
            view.setScaleX(scale);
            view.setScaleY(scale);
            more |= scale != scaleTarget;
        }
        if (rotation != rotationTarget) {
            rotation = approach(rotation, rotationTarget, dt, 12f, 0.5f);
            view.setRotation(rotation);
            more |= rotation != rotationTarget;
        }
        if (heartT >= 0f) {
            stepHeart(dt);
            more |= heartT >= 0f;
        }
        apply();
        return more;
    }

    private static float approach(float value, float target, float dt, float rate, float near) {
        float next = value + (target - value) * (1f - (float) Math.exp(-dt * rate));
        return Math.abs(target - next) < near ? target : next;
    }

    /** Moves the view to where the motion says, by translation only, and tells the signals where it is. */
    private void apply() {
        if (view.getWidth() == 0) return;
        float tx = motion.x - view.getLeft() - view.feetX();
        float ty = motion.y - view.getTop() - view.feetY();
        if (view.getTranslationX() != tx) view.setTranslationX(tx);
        if (view.getTranslationY() != ty) view.setTranslationY(ty);
        if ((shown() && alpha > 0.05f) || dragging) bodyRect(ownRect);
        else ownRect.setEmpty();
        if (!ownRect.equals(sentRect)) {
            sentRect.set(ownRect);
            if (signals != null) signals.setIgnoreRect(sentRect);
            // Its line rides along when it hops or the bar moves under it.
            placeSpeech();
        }
    }

    /** The part of it that takes touches, in window px. */
    private void bodyRect(RectF out) {
        float s = scale, x = motion.x, y = motion.y;
        if (home == Mascot.Home.BUBBLE) {
            float r = bubbleRadius * s, cy = y - bodyHeight / 2f * s;
            // Only the part inside the window: tucked in, the rest is past the edge.
            out.set(Math.max(0f, x - r), cy - r, Math.min(width, x + r), cy + r);
            if (out.right <= out.left) out.setEmpty();
            return;
        }
        float half = size * 0.65f * s, up = bodyHeight * 1.15f * s, down = 6 * density * s;
        if (rotation < -45f) out.set(x - up, y - half, x + down, y + half);
        else if (rotation > 45f) out.set(x - down, y - half, x + up, y + half);
        else out.set(x - half, y - up, x + half, y + down);
    }

    /** Whether a point in the view's own coordinates is on the mascot (not the empty room around it). */
    private boolean onBody(float x, float y) {
        float fx = view.feetX(), fy = view.feetY();
        if (home == Mascot.Home.BUBBLE) {
            float dx = x - fx, dy = y - (fy - bodyHeight / 2f);
            return dx * dx + dy * dy <= bubbleRadius * bubbleRadius;
        }
        return Math.abs(x - fx) <= size * 0.65f && y >= fy - bodyHeight * 1.15f && y <= fy + 6 * density;
    }

    // endregion

    // region Moves

    private void walkTo(float x, float y, int then, boolean toHome) {
        float dx = x - motion.x, dy = y - motion.y;
        float distance = (float) Math.hypot(dx, dy);
        stopScrollRun();
        this.then = then;
        headingHome = toHome;
        if (distance < density) {
            motion.jumpTo(x, y);
            apply();
            arrived();
            return;
        }
        int direction = dx >= 0 ? 1 : -1;
        float seconds = MascotMotion.clamp(distance / (150 * density), 0.25f, 1.4f);
        motion.walkTo(x, y, seconds);
        startWalking(direction, 0.35f);
        loop();
    }

    /** A hop along an arc (the body only hops in place): crouch, stretch at take-off, squash on landing. */
    private void hopTo(float x, float y, int then) {
        stopScrollRun();
        if (walking) stopWalking();
        this.then = then;
        headingHome = true;
        float dx = x - motion.x;
        if (reducedMotion) {
            motion.slideTo(x, y, 0.3f);
            loop();
            return;
        }
        float distance = Math.abs(dx) + Math.abs(y - motion.y);
        if (Math.abs(dx) > density) body.face(dx > 0 ? 1 : -1);
        // Anticipation: a crouch before it takes off.
        body.squash(0.35f);
        view.wakeFrames();
        float arc = MascotMotion.clamp(distance * 0.35f, size * 0.6f, size * 1.8f);
        float seconds = MascotMotion.clamp(0.32f + distance / (2400 * density), 0.34f, 0.5f);
        motion.hopTo(x, y, 0.09f, seconds, arc);
        loop();
    }

    private void startWalking(int direction, float speed) {
        walking = true;
        walkDirection = direction;
        body.face(direction);
        body.run(speed, direction);
        view.wakeFrames();
    }

    private void stopWalking() {
        walking = false;
        body.run(0f, walkDirection);
        view.wakeFrames();
    }

    private void stopScrollRun() {
        if (!scrollRunning) return;
        scrollRunning = false;
        body.run(0f, runDirection);
        view.wakeFrames();
    }

    /** The current move got there. */
    private void arrived() {
        int what = then;
        then = THEN_NOTHING;
        headingHome = false;
        if (walking) stopWalking();
        switch (what) {
            case THEN_SETTLE:
                body.squash(0.2f);
                view.wakeFrames();
                if (home == Mascot.Home.EDGES && !edgeOnBar) {
                    edgeY = motion.y;
                    scheduleBout(2000);
                }
                // Home again: is one of Instagram's buttons under it there?
                requestDodge(400);
                break;
            case THEN_TUCK:
                finishTuck();
                break;
            case THEN_LOOK:
                look(tapX, tapY);
                handler.removeCallbacks(loseInterest);
                handler.postDelayed(loseInterest, 2000);
                handler.removeCallbacks(goHome);
                handler.postDelayed(goHome, 4000);
                break;
            case THEN_RECOVER:
                // Catches itself on the rim with a wobble, then heads back.
                body.squash(0.3f);
                view.wakeFrames();
                handler.removeCallbacks(goHome);
                handler.postDelayed(goHome, 500);
                break;
            case THEN_HOME:
                if (home == Mascot.Home.EDGES) {
                    edgeOnBar = true;
                    edgeBarX = clampToBar(motion.x);
                    scheduleClimb(8000);
                }
                handler.removeCallbacks(goHome);
                handler.postDelayed(goHome, 250);
                break;
            case THEN_WALK_ON:
                // A rest on the wall before the next stretch of walking.
                edgeY = motion.y;
                scheduleBout(2500 + random.nextInt(3500));
                break;
            default:
                break;
        }
    }

    /** Back to where it lives, walking. */
    private final Runnable goHome = this::goHomeNow;

    private void goHomeNow() {
        try {
            if (destroyed || dragging || !placed || motion.mode != MascotMotion.REST) return;
            awayX = Float.NaN;
            float x = homeX(), y = homeY();
            if (Math.abs(x - motion.x) + Math.abs(y - motion.y) < 2 * density) return;
            if (!shown() || alpha < 0.05f) {
                placeHome();
            } else {
                walkTo(x, y, THEN_SETTLE, true);
            }
        } catch (Throwable t) {
            Log.e(TAG, "Mascot failed to go home", t);
        }
    }

    // endregion

    // region Edges

    private void scheduleBout(long delay) {
        handler.removeCallbacks(bout);
        if (home == Mascot.Home.EDGES) handler.postDelayed(bout, delay);
    }

    /** One stretch of walking along the wall, then a rest. */
    private final Runnable bout = this::walkABit;

    private void walkABit() {
        try {
            if (destroyed || home != Mascot.Home.EDGES || edgeOnBar) return;
            if (!windowShown || !shown() || body.isAsleep()) return;
            if (dragging || grabbing || motion.mode != MascotMotion.REST || alpha < 0.5f) {
                scheduleBout(3000);
                return;
            }
            float lo = edgeTop(), hi = edgeBottom(), y = motion.y;
            if (edgeUp && y <= lo + 2 * density) edgeUp = false;
            else if (!edgeUp && y >= hi - 2 * density) edgeUp = true;
            float distance = (60 + random.nextFloat() * 160) * density;
            float target = MascotMotion.clamp(y + (edgeUp ? -distance : distance), lo, hi);
            if (Math.abs(target - y) < 4 * density) {
                edgeUp = !edgeUp;
                scheduleBout(1200);
                return;
            }
            // Turned onto the wall, its right is up on the right edge and down on the left.
            int direction = (edgeUp ? 1 : -1) * edgeSide;
            then = THEN_WALK_ON;
            headingHome = false;
            motion.walkTo(wallX(), target, Math.abs(target - y) / (28 * density));
            startWalking(direction, 0.22f);
            loop();
        } catch (Throwable t) {
            Log.e(TAG, "Mascot failed to walk", t);
        }
    }

    /** A touch landed near it on the wall: it lets go and drops onto the bar. */
    private void dropToBar() {
        handler.removeCallbacks(bout);
        if (walking) stopWalking();
        edgeOnBar = true;
        edgeBarX = clampToBar(edgeSide > 0 ? width - size * 1.2f : size * 1.2f);
        rotationTarget = 0f;
        body.startle();
        view.wakeFrames();
        if (reducedMotion) {
            walkTo(homeX(), homeY(), THEN_SETTLE, true);
        } else {
            setThrowLimits();
            motion.x = MascotMotion.clamp(motion.x, motion.minX, motion.maxX);
            motion.throwWith(-edgeSide * 240 * density, -260 * density);
            then = THEN_HOME;
            headingHome = false;
            loop();
        }
        scheduleClimb(8000);
    }

    private void scheduleClimb(long delay) {
        handler.removeCallbacks(climb);
        handler.postDelayed(climb, delay);
    }

    /** After a while on the bar, it goes back to the nearest wall. */
    private final Runnable climb = this::climbBack;

    private void climbBack() {
        try {
            // Asleep or out of sight it stays put; waking up or coming back plans the climb again.
            if (destroyed || home != Mascot.Home.EDGES || !edgeOnBar || body.isAsleep() || !windowShown) return;
            if (dragging || grabbing || motion.mode != MascotMotion.REST) {
                scheduleClimb(4000);
                return;
            }
            edgeOnBar = false;
            edgeSide = motion.x < width / 2f ? -1 : 1;
            edgeY = edgeBottom();
            rotationTarget = wallRotation();
            if (!shown() || alpha < 0.05f) {
                placeHome();
                return;
            }
            hopTo(wallX(), edgeY, THEN_WALK_ON);
        } catch (Throwable t) {
            Log.e(TAG, "Mascot failed to climb", t);
        }
    }

    // endregion

    // region Signals

    @Override
    public void onTouch(MotionEvent event) {
        try {
            if (destroyed) return;
            int action = event.getActionMasked();
            float x = event.getX(), y = event.getY();
            if (action == MotionEvent.ACTION_DOWN) {
                lastTouchMs = SystemClock.uptimeMillis();
                handler.removeCallbacks(fallAsleep);
                scheduleNap();
                ownGesture = (!ownRect.isEmpty() && ownRect.contains(x, y)) || onHandle(x, y);
                downX = x;
                downY = y;
                downTime = event.getEventTime();
                secondTap = downTime - lastUpTime < ViewConfiguration.getDoubleTapTimeout();
                scrolled = false;
                handler.removeCallbacks(loseInterest);
                // Any new touch: the last tap was no single tap after all, or it's moved on.
                handler.removeCallbacks(drift);
                // A tap on a sleeping one only wakes it (see tapped()).
                if (body.isAsleep()) {
                    wake();
                    wokeDownTime = event.getDownTime();
                }
                if (!ownGesture && placed && home == Mascot.Home.EDGES && shown() && !dragging) {
                    if (edgeOnBar) {
                        scheduleClimb(8000);
                    } else if (alpha > 0.5f && near(x, y, size * 2.5f)) {
                        dropToBar();
                    }
                }
            }
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                // A long hold (pausing a reel, a long scroll) counts until the finger lifts.
                lastTouchMs = SystemClock.uptimeMillis();
            }
            if (ownGesture) return;
            if (followsFinger && shown() && !dragging
                    && (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE)) {
                look(x, y);
            }
            switch (action) {
                case MotionEvent.ACTION_MOVE:
                    if (!scrolled && Math.hypot(x - downX, y - downY) > touchSlop) scrolled = true;
                    break;
                case MotionEvent.ACTION_UP:
                    lastUpTime = event.getEventTime();
                    // Only eyes that followed the finger have something to let go of.
                    if (followsFinger) handler.postDelayed(loseInterest, 2000);
                    dodgeAfterRelease();
                    if (!scrolled && !secondTap
                            && event.getEventTime() - downTime < ViewConfiguration.getLongPressTimeout()) {
                        onTap(x, y);
                    }
                    break;
                case MotionEvent.ACTION_CANCEL:
                    if (followsFinger) handler.postDelayed(loseInterest, 2000);
                    dodgeAfterRelease();
                    break;
                default:
                    break;
            }
        } catch (Throwable t) {
            Log.e(TAG, "Mascot touch failed", t);
        }
    }

    private boolean near(float x, float y, float distance) {
        float dx = x - ownRect.centerX(), dy = y - ownRect.centerY();
        return dx * dx + dy * dy < distance * distance;
    }

    /** Eyes toward a point in window px, as a direction relative to itself. */
    private void look(float x, float y) {
        if (body.isAsleep() || ownRect.isEmpty()) return;
        float dx = x - ownRect.centerX(), dy = y - ownRect.centerY();
        float distance = (float) Math.hypot(dx, dy);
        if (distance < 1f) return;
        float amount = Math.min(1f, distance / (size * 3f));
        float lx = dx / distance * amount, ly = dy / distance * amount;
        if (rotation != 0f) {
            // On a wall it's turned: look in its own frame.
            double r = Math.toRadians(-rotation);
            float c = (float) Math.cos(r), s = (float) Math.sin(r);
            float rx = lx * c - ly * s, ry = lx * s + ly * c;
            lx = rx;
            ly = ry;
        }
        body.lookAt(MascotMotion.clamp(lx, -1f, 1f), MascotMotion.clamp(ly, -1f, 1f));
        view.wakeFrames();
    }

    /** A couple of seconds after the finger lifts it loses interest and looks around on its own. */
    private final Runnable loseInterest = this::lookAround;

    private void lookAround() {
        try {
            if (destroyed) return;
            body.lookAt(Float.NaN, Float.NaN);
            view.wakeFrames();
        } catch (Throwable t) {
            Log.e(TAG, "Mascot failed to look away", t);
        }
    }

    /** A plain tap somewhere: once it's clearly not the first half of a double tap, go have a look. */
    private void onTap(float x, float y) {
        if (!followsFinger || home != Mascot.Home.BAR || !shown() || dragging || followRange <= 0f) return;
        if (screen == Mascot.Screen.REELS || !hasBar || y >= bar.top - 4 * density) return;
        // A tap that pressed something (a button, a post, a row) was for Instagram: it only
        // looks at it (its eyes already followed the finger) and stays out of the way.
        View hit = MascotSignals.viewAt(decor, x, y);
        if (hit != null && MascotSignals.pressesSomething(hit, width * (float) height)) return;
        tapX = x;
        tapY = y;
        handler.removeCallbacks(drift);
        handler.postDelayed(drift, ViewConfiguration.getDoubleTapTimeout() + 50);
    }

    /** Drifts along the bar toward the tap, landing beside it, then wanders back after a while. */
    private final Runnable drift = this::driftToTap;

    private void driftToTap() {
        try {
            if (destroyed || dragging || !shown() || motion.mode != MascotMotion.REST || !hasBar) return;
            float base = Float.isNaN(tabX) ? bar.centerX() : clampToBar(tabX);
            float toward = tapX - base;
            float target = base + toward * followRange;
            // Beside what was tapped, not on it, and never back past home.
            float beside = target - Math.signum(toward) * size * 0.8f;
            if (Math.signum(beside - base) != Math.signum(toward)) beside = base;
            beside = clampToBar(beside);
            // Never stops in front of a button just above the bar: it looks from where it is.
            if (Math.abs(beside - motion.x) < size * 0.5f || !rimFree(beside)) {
                look(tapX, tapY);
                return;
            }
            awayX = beside;
            handler.removeCallbacks(goHome);
            walkTo(homeX(), homeY(), THEN_LOOK, true);
        } catch (Throwable t) {
            Log.e(TAG, "Mascot failed to drift", t);
        }
    }

    @Override
    public void onDoubleTap(float x, float y) {
        try {
            if (destroyed) return;
            handler.removeCallbacks(drift);
            if (!reactsToLikes || !shown() || alpha < 0.3f || dragging) return;
            if (body.isAsleep()) wake();
            startHeart(x, y);
        } catch (Throwable t) {
            Log.e(TAG, "Mascot failed to catch a like", t);
        }
    }

    @Override
    public void onScroll(float velocity) {
        try {
            if (destroyed) return;
            if (velocity == 0f) {
                stopScrollRun();
                // What's under it changed while the content moved.
                requestDodge(350);
                return;
            }
            if (!runsWhileScrolling || !shown() || dragging || walking || motion.mode != MascotMotion.REST) return;
            boolean onBar = home == Mascot.Home.BAR || (home == Mascot.Home.EDGES && edgeOnBar);
            if (!onBar || body.isAsleep()) return;
            int direction = velocity > 0 ? 1 : -1;
            float speed = Math.min(1f, Math.abs(velocity) / (3500 * density));
            if (!scrollRunning || direction != runDirection) body.face(direction);
            scrollRunning = true;
            runDirection = direction;
            body.run(speed, direction);
            view.wakeFrames();
        } catch (Throwable t) {
            Log.e(TAG, "Mascot failed to run", t);
        }
    }

    @Override
    public void onFling(float velocity) {
        try {
            if (destroyed || reducedMotion || dragging || tucked != 0 || !hasBar) return;
            if (home != Mascot.Home.BAR || !shown() || alpha < 0.5f || motion.mode != MascotMotion.REST) return;
            if (body.isAsleep()) return;
            float speed = Math.min(Math.abs(velocity) * 0.15f, 900 * density);
            if (speed < 120 * density) return;
            stopScrollRun();
            handler.removeCallbacks(goHome);
            awayX = Float.NaN;
            // Jumps, then skids toward the middle of the bar, where there's room.
            int direction = motion.x < bar.centerX() ? 1 : -1;
            body.startle();
            body.face(direction);
            view.wakeFrames();
            motion.minX = clampToBar(-Float.MAX_VALUE);
            motion.maxX = clampToBar(Float.MAX_VALUE);
            motion.floorY = floorY();
            motion.skid(direction * speed);
            then = THEN_RECOVER;
            headingHome = false;
            loop();
        } catch (Throwable t) {
            Log.e(TAG, "Mascot failed to skid", t);
        }
    }

    @Override
    public void onBar(RectF bar, float tabCenterX) {
        try {
            if (destroyed) return;
            if (bar == null || bar.isEmpty()) {
                hasBar = false;
            } else {
                hasBar = true;
                this.bar.set(bar);
            }
            if (!Float.isNaN(tabCenterX)) tabX = tabCenterX;
            if (placed) followBar();
            updatePresence();
            updateHandle();
        } catch (Throwable t) {
            Log.e(TAG, "Mascot failed to follow the bar", t);
        }
    }

    /** Rides the bar: stays on its rim as it shrinks, slides or changes tab. */
    private void followBar() {
        if (dragging) return;
        boolean onBar = home == Mascot.Home.BAR || (home == Mascot.Home.EDGES && edgeOnBar);
        if (!onBar) {
            if (motion.mode == MascotMotion.REST && home == Mascot.Home.EDGES) {
                float y = homeY();
                if (y != motion.y) {
                    motion.jumpTo(motion.x, y);
                    edgeY = y;
                    apply();
                }
            }
            return;
        }
        float x = homeX(), y = homeY();
        switch (motion.mode) {
            case MascotMotion.REST:
                if (home == Mascot.Home.BAR && Float.isNaN(awayX) && shown() && alpha > 0.05f
                        && Math.abs(x - motion.x) > size * 1.5f) {
                    // The selected tab jumped: hop over rather than teleport.
                    hopTo(x, y, THEN_NOTHING);
                } else if (x != motion.x || y != motion.y) {
                    motion.jumpTo(x, y);
                    apply();
                }
                break;
            case MascotMotion.SLIDE:
            case MascotMotion.HOP:
            case MascotMotion.SPRING:
                if (headingHome) motion.retarget(x, y);
                break;
            case MascotMotion.THROW:
            case MascotMotion.SKID:
                motion.floorY = floorY();
                break;
            default:
                break;
        }
    }

    @Override
    public void onTabChanged(float fromX, float toX) {
        try {
            if (destroyed || home != Mascot.Home.BAR || dragging || tucked != 0) return;
            if (then == THEN_TUCK) {
                // On its way off the end of the bar: it comes back to the new tab later.
                if (!Float.isNaN(toX)) tabX = toX;
                return;
            }
            awayX = Float.NaN;
            dodgeX = Float.NaN;
            rimSunk = false;
            handler.removeCallbacks(goHome);
            handler.removeCallbacks(drift);
            if (!Float.isNaN(toX)) tabX = toX;
            if (!placed) return;
            if (!shown() || alpha < 0.05f) {
                if (motion.mode == MascotMotion.REST) placeHome();
                return;
            }
            if (motion.mode == MascotMotion.HOP && headingHome) {
                motion.retarget(homeX(), homeY());
                return;
            }
            if (motion.mode == MascotMotion.THROW) return;
            hopTo(homeX(), homeY(), THEN_NOTHING);
        } catch (Throwable t) {
            Log.e(TAG, "Mascot failed to follow the tab", t);
        }
    }

    @Override
    public void onScreen(Mascot.Screen screen) {
        try {
            if (destroyed || screen == null) return;
            boolean reelsChanged = (screen == Mascot.Screen.REELS) != (this.screen == Mascot.Screen.REELS);
            this.screen = screen;
            updatePresence();
            if (reelsChanged && placed) moveForReels();
            requestDodge(600);
        } catch (Throwable t) {
            Log.e(TAG, "Mascot failed to follow the screen", t);
        }
    }

    /**
     * Into or out of Reels its spot changes: the bubble goes to the left edge (the reel's
     * buttons are on the right), the mascot on the bar sits down into the bar's top edge.
     */
    private void moveForReels() {
        if (dragging || home == Mascot.Home.EDGES) return;
        int mode = motion.mode;
        if (mode == MascotMotion.THROW || mode == MascotMotion.SKID) return;
        float x = homeX(), y = homeY();
        if (home == Mascot.Home.BUBBLE || !shown() || alpha < 0.05f) {
            // The bubble pops over to its side rather than flying across the reel.
            if (mode != MascotMotion.REST && !headingHome) return;
            if (walking) stopWalking();
            then = THEN_NOTHING;
            headingHome = false;
            motion.jumpTo(x, y);
            apply();
            if (shown()) {
                body.squash(0.3f);
                view.wakeFrames();
            }
            return;
        }
        if (mode == MascotMotion.REST) {
            if (!Float.isNaN(awayX)) return;
            motion.slideTo(x, y, 0.25f);
            then = THEN_NOTHING;
            headingHome = true;
            loop();
        } else if (headingHome) {
            motion.retarget(x, y);
        }
    }

    @Override
    public void onCovered(boolean covered) {
        try {
            if (destroyed || this.covered == covered) return;
            this.covered = covered;
            if (covered && placed && shown() && !dragging && alpha > 0.05f) {
                // Tucks small into the nearest bottom corner while it fades.
                float x = motion.x < width / 2f ? size : width - size;
                float y = height - bottomInset - size * 0.3f;
                if (walking) stopWalking();
                stopScrollRun();
                then = THEN_NOTHING;
                headingHome = false;
                motion.springTo(x, y, 220f, 1f);
            } else if (!covered && placed && alpha > 0.05f && !dragging) {
                walkTo(homeX(), homeY(), THEN_SETTLE, true);
            }
            updatePresence();
            updateHandle();
            updateAway();
        } catch (Throwable t) {
            Log.e(TAG, "Mascot failed to step aside", t);
        }
    }

    @Override
    public void onLongReels(int minutes) {
        try {
            if (destroyed || !yawns || !shown() || alpha < 0.3f) return;
            if (body.isAsleep()) wake();
            body.yawn();
            view.wakeFrames();
            boolean gate = false;
            try {
                gate = ConsciousGatePatch.SETTINGS.isActive();
            } catch (Throwable ignored) {
            }
            String line = gate
                    ? "Your gate closes soon. Maybe a stretch first?"
                    : "That's " + minutes + " minutes of Reels. One more, or a stretch?";
            speak(line, 4000);
        } catch (Throwable t) {
            Log.e(TAG, "Mascot failed to yawn", t);
        }
    }

    @Override
    public void onRefresh(boolean refreshing) {
        try {
            if (destroyed || !shown()) return;
            if (refreshing) {
                if (body.isAsleep()) wake();
                // Looks up at the spinner and ponders while it loads.
                body.ponder(true);
                body.lookAt(0f, -1f);
            } else {
                body.ponder(false);
                body.lookAt(Float.NaN, Float.NaN);
                body.express(Mascot.Expression.HAPPY, 900);
                // A little bounce now the posts are in.
                body.hop(0.3f);
            }
            view.wakeFrames();
        } catch (Throwable t) {
            Log.e(TAG, "Mascot failed to follow the refresh", t);
        }
    }

    // endregion

    // region Napping

    private void scheduleNap() {
        if (napPending || destroyed) return;
        napPending = true;
        handler.postDelayed(napCheck, Math.max(1000, napAfterMs));
    }

    /** Yawns once nothing has been touched for the setting's time, then falls asleep. */
    private final Runnable napCheck = this::checkNap;

    private void checkNap() {
        try {
            napPending = false;
            // Away, the time doesn't count; coming back starts it over (see updateAway).
            if (destroyed || away) return;
            long left = napAfterMs - (SystemClock.uptimeMillis() - lastTouchMs);
            if (left > 100) {
                napPending = true;
                handler.postDelayed(this.napCheck, left);
                return;
            }
            if (grabbing || dragging || motion.mode != MascotMotion.REST || heartT >= 0f) {
                napPending = true;
                handler.postDelayed(this.napCheck, 2000);
                return;
            }
            if (body.isAsleep()) return;
            handler.removeCallbacks(bout);
            stopScrollRun();
            if (shown()) {
                body.yawn();
                view.wakeFrames();
                handler.postDelayed(this.fallAsleep, 1500);
            } else {
                this.fallAsleep.run();
            }
        } catch (Throwable t) {
            Log.e(TAG, "Mascot failed to nap", t);
        }
    }

    private final Runnable fallAsleep = this::fallAsleepNow;

    private void fallAsleepNow() {
        try {
            if (destroyed || away || body.isAsleep() || dragging || grabbing) return;
            handler.removeCallbacks(bout);
            sleptUnseen = !shown() || alpha < 0.05f;
            body.sleep();
            view.wakeFrames();
        } catch (Throwable t) {
            Log.e(TAG, "Mascot failed to fall asleep", t);
        }
    }

    private void wake() {
        handler.removeCallbacks(fallAsleep);
        sleptUnseen = false;
        body.wake();
        view.wakeFrames();
        if (home == Mascot.Home.EDGES) {
            if (edgeOnBar) scheduleClimb(8000);
            else scheduleBout(1500);
        }
    }

    /**
     * Time only counts toward its nap while it's there to be seen: not while something covers
     * the app, the main window lacks focus (the hello, its menu, the studio, the settings, a
     * dialog) or the app is in the background. Coming back is a fresh start.
     */
    private void updateAway() {
        boolean now = covered || !focused || !windowShown;
        if (now == away) return;
        away = now;
        if (now) {
            // A yawn on its way to sleep stops there.
            handler.removeCallbacks(fallAsleep);
            return;
        }
        freshStart();
    }

    /**
     * Back from away, or in view again: idle time starts over, and if it fell asleep unseen it
     * wakes up (once it's actually on screen: hidden still, that waits for it to appear).
     */
    private void freshStart() {
        lastTouchMs = SystemClock.uptimeMillis();
        if (sleptUnseen && shown()) {
            sleptUnseen = false;
            if (body.isAsleep()) wake();
        }
        scheduleNap();
    }

    // endregion

    // region The bubble's edge and stepping aside

    /** The docked bubble comes all the way out (a tap on it); it tucks back in after a few quiet seconds. */
    private void slideOut() {
        bubbleOut = true;
        scheduleDock(DOCK_AFTER_MS);
        if (!placed) return;
        if (!shown() || alpha < 0.05f) {
            placeHome();
            return;
        }
        if (walking) stopWalking();
        body.face(bubbleSide() < 0 ? 1 : -1);
        body.express(Mascot.Expression.HAPPY, 800);
        view.wakeFrames();
        motion.springTo(homeX(), homeY(), 260f, 0.72f);
        then = THEN_NOTHING;
        headingHome = true;
        loop();
    }

    private void scheduleDock(long delay) {
        handler.removeCallbacks(dockLater);
        if (home == Mascot.Home.BUBBLE) handler.postDelayed(dockLater, delay);
    }

    /** Tucks the bubble back into its edge. */
    private final Runnable dockLater = this::dock;

    private void dock() {
        try {
            if (destroyed || home != Mascot.Home.BUBBLE || !bubbleOut) return;
            // Held, moving, catching a heart or talking: a little later.
            if (grabbing || dragging || motion.mode != MascotMotion.REST || heartT >= 0f
                    || (speech != null && speech.getVisibility() == View.VISIBLE)) {
                scheduleDock(1500);
                return;
            }
            bubbleOut = false;
            if (!placed) return;
            if (!shown() || alpha < 0.05f) {
                placeHome();
                return;
            }
            body.face(bubbleSide() < 0 ? 1 : -1);
            view.wakeFrames();
            motion.springTo(homeX(), homeY(), 160f, 0.9f);
            then = THEN_SETTLE;
            headingHome = true;
            loop();
        } catch (Throwable t) {
            Log.e(TAG, "Mascot failed to tuck in", t);
        }
    }

    private void requestDodge(long delay) {
        handler.removeCallbacks(dodge);
        if (home == Mascot.Home.BUBBLE || home == Mascot.Home.BAR) handler.postDelayed(dodge, delay);
    }

    /**
     * A finger lifted off Instagram: whatever it moved may have stopped under the mascot
     * without any scroll event to say so (the profile's header collapsing and its tab row
     * with it are only moved, never scrolled). A look once it has likely settled, and one
     * more after a fling's worth of time.
     */
    private void dodgeAfterRelease() {
        if (home != Mascot.Home.BUBBLE && home != Mascot.Home.BAR) return;
        requestDodge(DODGE_AFTER_UP_MS);
        handler.removeCallbacks(dodgeLate);
        handler.postDelayed(dodgeLate, DODGE_LATE_MS);
    }

    /** After a finger lifts: a first look for buttons under it... */
    private static final long DODGE_AFTER_UP_MS = 400;
    /** ...and one more once a fling has surely ended. */
    private static final long DODGE_LATE_MS = 1600;

    private final Runnable dodgeLate = this::dodgeNow;

    /**
     * Steps aside from Instagram's buttons: the docked bubble slides along its edge, the
     * mascot on the bar along the rim, to the nearest spot with no button under it, and back
     * to its own spot once that's free again. Runs when it settles, when scrolling stops and
     * when the screen changes: a few looks down the view tree, never per frame, and nothing
     * while asleep or out of sight.
     */
    private final Runnable dodge = this::dodgeNow;

    private void dodgeNow() {
        try {
            if (destroyed || !placed || away || !windowShown || !shown() || alpha < 0.5f || dragging
                    || grabbing || motion.mode != MascotMotion.REST || body.isAsleep() || tucked != 0) {
                return;
            }
            // Still moving: the scroll stopping asks again.
            if (signals != null && signals.scrollingNow()) return;
            if (home == Mascot.Home.BUBBLE) dodgeOnEdge();
            else if (home == Mascot.Home.BAR) dodgeOnRim();
        } catch (Throwable t) {
            Log.e(TAG, "Mascot failed to dodge a button", t);
        }
    }

    private void dodgeOnEdge() {
        if (bubbleOut) return;
        float step = 56 * density;
        float chosen = Float.NaN;
        // Its own spot first, then where it stepped to last, then the nearest free one.
        if (edgeFree(0f)) {
            chosen = 0f;
        } else if (dodgeY != 0f && edgeFree(dodgeY)) {
            chosen = dodgeY;
        } else {
            for (int i = 1; i <= 3 && Float.isNaN(chosen); i++) {
                if (edgeFree(-i * step)) chosen = -i * step;
                else if (edgeFree(i * step)) chosen = i * step;
            }
        }
        // Nowhere free: it stays, and a touch on a button under it still goes through.
        if (Float.isNaN(chosen) || chosen == dodgeY) return;
        dodgeY = chosen;
        float y = homeY();
        if (Math.abs(y - motion.y) < density) return;
        motion.springTo(homeX(), y, 140f, 1f);
        then = THEN_NOTHING;
        headingHome = true;
        loop();
    }

    /** Whether the docked bubble's slice, with its spot moved by {@code offset}, is clear of buttons. */
    private boolean edgeFree(float offset) {
        float cy = bubbleCenterY(offset);
        float r = bubbleRadius * scaleTarget;
        float peek = 2 * r * BUBBLE_PEEK;
        float x = bubbleSide() < 0 ? peek / 2f : width - peek / 2f;
        float dy = r * 0.6f;
        return !buttonAt(x, cy - dy) && !buttonAt(x, cy) && !buttonAt(x, cy + dy);
    }

    private void dodgeOnRim() {
        // In Reels it sits down in the bar, under everything; away looking at a tap it goes home first.
        if (screen == Mascot.Screen.REELS || !hasBar || !Float.isNaN(awayX)) return;
        float base = clampToBar(Float.isNaN(tabX) ? bar.centerX() : tabX);
        float chosen = Float.NaN;
        if (rimFree(base)) {
            chosen = base;
        } else if (!Float.isNaN(dodgeX) && rimFree(clampToBar(dodgeX))) {
            chosen = clampToBar(dodgeX);
        } else {
            // The nearest free spot anywhere along the rim it can stand on. A post's like row
            // spans most of the width (like, comment, repost and share with their counts, the
            // save button at the far end): the gap is often well away from its tab, and its tab
            // is usually near one end, where one side has no room at all.
            float step = Math.max(size * 0.5f, 8 * density);
            float lo = clampToBar(0f), hi = clampToBar(width);
            float left = base, right = base;
            while (Float.isNaN(chosen) && (left > lo || right < hi)) {
                float l = Math.max(lo, left - step), r = Math.min(hi, right + step);
                // Never a shuffle smaller than half of itself: that's no way out from a button.
                if (l < left - 1f && base - l > size * 0.45f && rimFree(l)) chosen = l;
                else if (r > right + 1f && r - base > size * 0.45f && rimFree(r)) chosen = r;
                left = l;
                right = r;
            }
        }
        if (Float.isNaN(chosen)) {
            // Buttons just above the bar wherever it could stand (a post's like row): it sits
            // down into the bar's top edge at its tab, showing as little as it can.
            rimSunk = true;
            dodgeX = Float.NaN;
        } else {
            rimSunk = false;
            dodgeX = Math.abs(chosen - base) < 1f ? Float.NaN : chosen;
        }
        float x = homeX(), y = homeY();
        if (Math.abs(x - motion.x) < 2 * density && Math.abs(y - motion.y) < density) return;
        if (Math.abs(x - motion.x) < 2 * density) {
            // Only up or down: it settles rather than walks.
            motion.slideTo(x, y, 0.25f);
            then = THEN_NOTHING;
            headingHome = true;
            loop();
            return;
        }
        walkTo(x, y, THEN_NOTHING, true);
    }

    /**
     * Whether standing on the rim at {@code x} (as it stands normally, not sat down) it would be
     * in front of one of Instagram's buttons: looks low, at the middle and at the top of its
     * head, where a button just ending above the rim (a header's Follow) still meets it.
     */
    private boolean rimFree(float x) {
        float tall = bodyHeight * scaleTarget, half = size * 0.4f * scaleTarget, floor = bar.top + RIM_DP * density;
        for (int row = 0; row < 3; row++) {
            float y = floor - tall * (row == 0 ? 0.25f : row == 1 ? 0.6f : 0.95f);
            if (buttonAt(x - half, y) || buttonAt(x, y) || buttonAt(x + half, y)) return false;
        }
        return true;
    }

    /** One of Instagram's buttons (not a row, a tile or a page) is at (x, y) in window px. */
    private boolean buttonAt(float x, float y) {
        return MascotSignals.buttonAt(decor, x, y, density) != null;
    }

    // endregion

    // region Its own touches

    private boolean onOwnTouch(View v, MotionEvent event) {
        try {
            if (destroyed) return false;
            int action = event.getActionMasked();
            if (action != MotionEvent.ACTION_DOWN && !grabbing) return false;
            decor.getLocationOnScreen(decorOnScreen);
            float x = event.getRawX() - decorOnScreen[0], y = event.getRawY() - decorOnScreen[1];
            switch (action) {
                case MotionEvent.ACTION_DOWN:
                    // Only the mascot itself: the room around it lets touches through.
                    if (!shown() || alpha < 0.3f || !onBody(event.getX(), event.getY())) return false;
                    // Tucked into its edge, the bubble lets a touch on one of Instagram's buttons
                    // under it through: that one was never meant for the mascot.
                    if (home == Mascot.Home.BUBBLE && !bubbleOut && buttonAt(x, y)) return false;
                    // On the bar the same for the part of it standing in front of the content: a
                    // touch on a button there (a post's like count) is Instagram's.
                    if (home == Mascot.Home.BAR && hasBar && y < bar.top && buttonAt(x, y)) return false;
                    handler.removeCallbacks(dockLater);
                    // Woken by this touch on its way through the window, or asleep still.
                    wokeOnDown = wokeDownTime == event.getDownTime() || body.isAsleep();
                    if (body.isAsleep()) wake();
                    grabbing = true;
                    dragging = false;
                    longPressed = false;
                    pressX = fingerX = x;
                    pressY = fingerY = y;
                    flingX = flingY = 0;
                    lastMoveTime = event.getEventTime();
                    grabDx = motion.x - x;
                    grabDy = motion.y - y;
                    handler.postDelayed(longPress, ViewConfiguration.getLongPressTimeout());
                    return true;
                case MotionEvent.ACTION_MOVE: {
                    long time = event.getEventTime();
                    long dt = time - lastMoveTime;
                    if (dt > 0) {
                        // A smoothed finger speed, in px/s.
                        float vx = (x - fingerX) * 1000f / dt, vy = (y - fingerY) * 1000f / dt;
                        flingX = flingX * 0.4f + vx * 0.6f;
                        flingY = flingY * 0.4f + vy * 0.6f;
                        lastMoveTime = time;
                    }
                    fingerX = x;
                    fingerY = y;
                    if (!dragging && !longPressed && Math.hypot(x - pressX, y - pressY) > touchSlop) startDrag();
                    if (dragging) {
                        motion.drag(x + grabDx, y + grabDy);
                        if (home == Mascot.Home.BUBBLE) followClose();
                        loop();
                    }
                    return true;
                }
                case MotionEvent.ACTION_UP:
                    grabbing = false;
                    handler.removeCallbacks(longPress);
                    if (longPressed) return true;
                    if (dragging) {
                        if (event.getEventTime() - lastMoveTime > 80) flingX = flingY = 0;
                        release(flingX, flingY);
                    } else {
                        tapped();
                    }
                    if (home == Mascot.Home.BUBBLE && bubbleOut) scheduleDock(DOCK_AFTER_MS);
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    grabbing = false;
                    handler.removeCallbacks(longPress);
                    if (dragging) release(0f, 0f);
                    if (home == Mascot.Home.BUBBLE && bubbleOut) scheduleDock(DOCK_AFTER_MS);
                    return true;
                default:
                    return true;
            }
        } catch (Throwable t) {
            Log.e(TAG, "Mascot failed to handle its touch", t);
            grabbing = false;
            dragging = false;
            return false;
        }
    }

    private final Runnable longPress = this::openMenu;

    private void openMenu() {
        try {
            if (destroyed || !grabbing || dragging) return;
            longPressed = true;
            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            body.express(Mascot.Expression.HAPPY, 800);
            view.wakeFrames();
            Activity activity = this.activity.get();
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
            // Its own menu taking focus isn't something covering the app.
            if (signals != null) signals.setOwnWindowShowing(true);
            MascotSheets.showMenu(activity, this);
        } catch (Throwable t) {
            Log.e(TAG, "Mascot menu failed", t);
            // No menu: left set, the next real dialog wouldn't count as covering the app.
            try {
                if (signals != null) signals.setOwnWindowShowing(false);
            } catch (Throwable ignored) {
            }
        }
    }

    /** A tap on it: a pet, and a quick run of them unlocks the secret form for the day. */
    private void tapped() {
        // Tucked into its edge, a tap brings the bubble out (and wakes it), it isn't a pet yet.
        if (home == Mascot.Home.BUBBLE && !bubbleOut) {
            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            if (body.isAsleep()) wake();
            slideOut();
            return;
        }
        // The window saw this touch go down first and already woke it: that was the whole tap.
        if (wokeOnDown) {
            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            return;
        }
        boolean wasAsleep = body.isAsleep();
        pet();
        if (wasAsleep || body.petStreak() < SECRET_TAPS || MascotPatch.secretToday()) return;
        MascotPatch.unlockSecretToday();
        body.setLook(MascotPatch.character(), MascotPatch.HUE.get(), MascotPatch.wear(), true);
        body.express(Mascot.Expression.HAPPY, 1600);
        body.hop(0.25f);
        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        view.wakeFrames();
        speak("A secret look, just for today.", 3000);
    }

    /** Picked up: stretches and follows the finger. */
    private void startDrag() {
        dragging = true;
        handler.removeCallbacks(longPress);
        handler.removeCallbacks(drift);
        handler.removeCallbacks(goHome);
        handler.removeCallbacks(bout);
        handler.removeCallbacks(climb);
        handler.removeCallbacks(dockLater);
        handler.removeCallbacks(dodge);
        handler.removeCallbacks(dodgeLate);
        hideSpeech();
        stopScrollRun();
        if (walking) stopWalking();
        then = THEN_NOTHING;
        headingHome = false;
        awayX = Float.NaN;
        rotationTarget = 0f;
        if (home == Mascot.Home.BUBBLE && !bubbleOut) {
            // Pulled from its edge: it glides all the way out under the finger.
            bubbleOut = true;
            float r = bubbleRadius * scale, pad = 8 * density;
            if (bubbleSide() > 0) grabDx = Math.min(grabDx, width - pad - r - fingerX);
            else grabDx = Math.max(grabDx, pad + r - fingerX);
        }
        body.stretch(0.5f);
        body.lookAt(Float.NaN, Float.NaN);
        view.wakeFrames();
        motion.drag(fingerX + grabDx, fingerY + grabDy);
        loop();
    }

    /** Let go: thrown, drifted home, snapped to a side, tucked away or closed, by where and how fast. */
    private void release(float vx, float vy) {
        dragging = false;
        float x = motion.targetX, y = motion.targetY;
        boolean fast = Math.hypot(vx, vy) > 700 * density && !reducedMotion;
        switch (home) {
            case BUBBLE: {
                boolean hot = closeHot;
                showClose(false);
                if (hot) {
                    hideForAnHour();
                    return;
                }
                // Snaps to the side it was heading for, like a chat bubble. In Reels it stays on
                // the left (the reel's buttons are on the right): only its height is kept.
                float projected = x + vx * 0.12f;
                if (screen != Mascot.Screen.REELS) bubbleSideNow = projected < width / 2f ? -1 : 1;
                float cy = (y - bodyHeight / 2f) + vy * 0.08f;
                bubbleYNow = height > 0 ? MascotMotion.clamp(cy / height, 0f, 1f) : DEFAULT_BUBBLE_Y;
                MascotPatch.setBubble((int) bubbleSideNow, bubbleYNow);
                // Out where it was dropped for a moment, then it tucks into the edge there.
                dodgeY = 0f;
                bubbleOut = true;
                scheduleDock(DOCK_AFTER_MS);
                motion.springTo(homeX(), homeY(), 260f, 0.72f);
                if (!reducedMotion) {
                    motion.vx = vx * 0.5f;
                    motion.vy = vy * 0.5f;
                }
                then = THEN_SETTLE;
                headingHome = true;
                break;
            }
            case EDGES:
                if (fast) {
                    edgeOnBar = true;
                    throwWith(vx, vy);
                } else {
                    edgeOnBar = false;
                    edgeSide = x < width / 2f ? -1 : 1;
                    edgeY = MascotMotion.clamp(y, edgeTop(), edgeBottom());
                    rotationTarget = wallRotation();
                    motion.springTo(homeX(), homeY(), 120f, 0.9f);
                    then = THEN_WALK_ON;
                    headingHome = true;
                }
                break;
            default:
                dodgeX = Float.NaN;
                rimSunk = false;
                // Pushed past an end of the bar at the bar's height, not just let go somewhere
                // beside it higher up the screen.
                if (hasBar && (x < bar.left || x > bar.right)
                        && y > bar.top - bodyHeight * 1.5f && y < bar.bottom + size * 0.5f) {
                    tuck(x < bar.centerX() ? -1 : 1);
                    return;
                }
                if (fast) {
                    throwWith(vx, vy);
                } else {
                    // Let go gently: it drifts home.
                    motion.springTo(homeX(), homeY(), 90f, 0.85f);
                    then = THEN_SETTLE;
                    headingHome = true;
                }
                break;
        }
        loop();
    }

    private void setThrowLimits() {
        motion.minX = size * 0.6f;
        motion.maxX = Math.max(motion.minX, width - size * 0.6f);
        motion.minY = topInset + bodyHeight;
        motion.floorY = floorY();
    }

    private void throwWith(float vx, float vy) {
        setThrowLimits();
        motion.x = MascotMotion.clamp(motion.x, motion.minX, motion.maxX);
        motion.y = Math.min(motion.y, motion.floorY);
        body.express(Mascot.Expression.SURPRISED, 700);
        view.wakeFrames();
        motion.throwWith(vx, vy);
        then = THEN_HOME;
        headingHome = false;
    }

    // endregion

    // region Tucked away

    /** Slides off the end of the bar into the side, leaving a handle. */
    private void tuck(int side) {
        handler.removeCallbacks(goHome);
        float x = side < 0 ? -size * 1.2f : width + size * 1.2f;
        then = THEN_TUCK;
        headingHome = false;
        motion.walkTo(x, floorY(), 0.28f);
        startWalking(side, 0.6f);
        loop();
    }

    private void finishTuck() {
        int side = motion.x < width / 2f ? -1 : 1;
        tucked = side;
        MascotPatch.setTucked(side);
        alpha = 0f;
        view.setAlpha(0f);
        updatePresence();
        hiddenFully();
        updateHandle();
    }

    private void updateHandle() {
        // Like the mascot on the bar: gone with the bar (a chat's composer, the camera) and
        // while something covers the app, so it never sits over someone else's button.
        showHandle(tucked != 0 && placed && home == Mascot.Home.BAR && hiddenUntil == 0 && hasBar && !covered);
    }

    private void showHandle(boolean show) {
        if (!show) {
            if (handle != null && handle.getVisibility() != View.GONE) handle.setVisibility(View.GONE);
            return;
        }
        float w = 28 * density, h = 64 * density;
        if (handle == null) {
            handle = new MascotBits.Handle(view.getContext(), density);
            handle.setTag(MascotSignals.OURS);
            handle.setOutlineProvider(null);
            handle.setElevation(2 * density);
            handle.setOnTouchListener(this::onHandleTouch);
            handle.setVisibility(View.GONE);
            decor.addView(handle, new FrameLayout.LayoutParams(Math.round(w), Math.round(h),
                    Gravity.TOP | Gravity.START));
        }
        handle.setSide(tucked);
        float cy = hasBar ? bar.centerY() : height * 0.8f;
        float tx = (tucked < 0 ? 0 : width - w) - handle.getLeft(), ty = cy - h / 2f - handle.getTop();
        if (handle.getTranslationX() != tx) handle.setTranslationX(tx);
        if (handle.getTranslationY() != ty) handle.setTranslationY(ty);
        if (handle.getVisibility() != View.VISIBLE) {
            handle.setAlpha(0f);
            handle.setVisibility(View.VISIBLE);
            handle.animate().alpha(1f).setDuration(200).start();
        }
    }

    private boolean onHandle(float x, float y) {
        if (handle == null || handle.getVisibility() != View.VISIBLE) return false;
        float left = handle.getLeft() + handle.getTranslationX(), top = handle.getTop() + handle.getTranslationY();
        return x >= left && x <= left + handle.getWidth() && y >= top && y <= top + handle.getHeight();
    }

    /** Tap the handle, or pull it out, to bring the mascot back. */
    private boolean onHandleTouch(View v, MotionEvent event) {
        try {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    handleDownX = event.getRawX();
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if (tucked != 0 && (event.getRawX() - handleDownX) * -tucked > touchSlop) {
                        v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                        comeBack();
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                    if (tucked != 0) {
                        v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                        comeBack();
                    }
                    return true;
                default:
                    return true;
            }
        } catch (Throwable t) {
            Log.e(TAG, "Mascot handle failed", t);
            return false;
        }
    }

    /** Hidden for an hour: back once the time is up (checked again on every focus). */
    private final Runnable hiddenCheck = new Runnable() {
        @Override
        public void run() {
            try {
                if (destroyed || hiddenUntil == 0) return;
                long left = hiddenUntil - System.currentTimeMillis();
                if (left > 0) {
                    handler.postDelayed(this, left);
                    return;
                }
                comeBack();
            } catch (Throwable t) {
                Log.e(TAG, "Mascot failed to come back", t);
            }
        }
    };

    // endregion

    // region The bubble's close target

    private void showClose(boolean show) {
        if (show == closeShown) return;
        closeShown = show;
        if (!show) {
            closeHot = false;
            if (close != null) {
                close.animate().cancel();
                close.animate().alpha(0f).scaleX(0.6f).scaleY(0.6f).setDuration(160)
                        .withEndAction(() -> close.setVisibility(View.GONE)).start();
            }
            return;
        }
        int d = Math.round(56 * density);
        if (close == null) {
            close = new MascotBits.Close(view.getContext(), density);
            MascotBits.quiet(close, 2 * density);
            close.setAlpha(0f);
            decor.addView(close, new FrameLayout.LayoutParams(d, d, Gravity.TOP | Gravity.START));
        }
        close.setTranslationX(width / 2f - d / 2f - close.getLeft());
        close.setTranslationY(closeCenterY() - d / 2f - close.getTop());
        close.animate().cancel();
        close.setVisibility(View.VISIBLE);
        close.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(180).start();
    }

    private float closeCenterY() {
        return height - bottomInset - 88 * density;
    }

    /** While the bubble is dragged: the "x" shows near the bottom and lights up when it's over it. */
    private void followClose() {
        float cy = motion.targetY - bodyHeight / 2f;
        if (cy < height * 0.55f) {
            showClose(false);
            return;
        }
        showClose(true);
        float dx = motion.targetX - width / 2f, dy = cy - closeCenterY();
        float reach = 64 * density;
        boolean hot = dx * dx + dy * dy < reach * reach;
        if (hot != closeHot) {
            closeHot = hot;
            if (hot) view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            close.animate().cancel();
            close.animate().alpha(1f).scaleX(hot ? 1.2f : 1f).scaleY(hot ? 1.2f : 1f).setDuration(120).start();
        }
    }

    // endregion

    // region The heart and the speech bubble

    private void startHeart(float x, float y) {
        int d = Math.round(22 * density);
        if (heart == null) {
            heart = new MascotBits.Heart(view.getContext());
            MascotBits.quiet(heart, 2.5f * density);
            heart.setVisibility(View.GONE);
            decor.addView(heart, new FrameLayout.LayoutParams(d, d, Gravity.TOP | Gravity.START));
        }
        heartX0 = x;
        heartY0 = y;
        heartT = 0f;
        heart.setAlpha(0f);
        heart.setVisibility(View.VISIBLE);
        loop();
    }

    /** Floats from the liked post to the mascot on a soft arc; it catches it at the end. */
    private void stepHeart(float dt) {
        heartT = Math.min(1f, heartT + dt / 0.95f);
        float p = heartT < 0.5f ? 2f * heartT * heartT : 1f - 2f * (1f - heartT) * (1f - heartT);
        float tx = ownRect.isEmpty() ? motion.x : ownRect.centerX();
        float ty = ownRect.isEmpty() ? motion.y - bodyHeight / 2f : ownRect.centerY();
        float cx = heartX0 + (tx - heartX0) * 0.3f, cy = Math.min(heartY0, ty) - 48 * density;
        float q = 1f - p;
        float x = q * q * heartX0 + 2f * q * p * cx + p * p * tx;
        float y = q * q * heartY0 + 2f * q * p * cy + p * p * ty;
        float s = heartT < 0.15f ? 0.6f + heartT / 0.15f * 0.4f : 1f - (heartT - 0.15f) * 0.35f;
        float half = 11 * density;
        heart.setTranslationX(x - half - heart.getLeft());
        heart.setTranslationY(y - half - heart.getTop());
        heart.setScaleX(s);
        heart.setScaleY(s);
        heart.setAlpha(Math.min(1f, heartT * 6f));
        if (heartT >= 1f) {
            heartT = -1f;
            heart.setVisibility(View.GONE);
            body.love(true);
            body.squash(0.3f);
            view.wakeFrames();
            MascotPatch.countLike();
        }
    }

    /** One line above its head for {@code forMs}. */
    private void speak(String line, long forMs) {
        if (width == 0 || ownRect.isEmpty()) return;
        if (speech == null) {
            speech = new MascotBits.Speech(view.getContext(), density);
            MascotBits.quiet(speech, 2.5f * density);
            speech.setVisibility(View.GONE);
            decor.addView(speech, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.START));
        }
        speech.animate().cancel();
        speech.setText(line);
        int margin = Math.round(12 * density);
        int max = Math.min(Math.round(240 * density), width - 2 * margin);
        speech.setMaxWidth(max);
        speech.measure(View.MeasureSpec.makeMeasureSpec(max, View.MeasureSpec.AT_MOST),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        speechW = speech.getMeasuredWidth();
        speechH = speech.getMeasuredHeight();
        // Toward the side with more room, the tail near one end, like the mockup. The side
        // stays for the whole line, so it doesn't flip if the mascot crosses the middle.
        speechRight = ownRect.centerX() < width / 2f;
        speech.setAlpha(0f);
        speech.setVisibility(View.VISIBLE);
        placeSpeech();
        speech.animate().alpha(1f).setDuration(200).start();
        handler.removeCallbacks(hideSpeechLater);
        handler.postDelayed(hideSpeechLater, forMs);
    }

    /** Puts the line above its head, wherever it is now. */
    private void placeSpeech() {
        if (speech == null || speech.getVisibility() != View.VISIBLE || ownRect.isEmpty()) return;
        int margin = Math.round(12 * density);
        float anchor = ownRect.centerX();
        float left = speechRight ? anchor - 24 * density : anchor - speechW + 24 * density;
        left = MascotMotion.clamp(left, margin, Math.max(margin, width - speechW - margin));
        float top = Math.max(topInset + margin, ownRect.top - speechH - 4 * density);
        speech.setTail(anchor - left);
        float tx = left - speech.getLeft(), ty = top - speech.getTop();
        if (speech.getTranslationX() != tx) speech.setTranslationX(tx);
        if (speech.getTranslationY() != ty) speech.setTranslationY(ty);
    }

    private final Runnable hideSpeechLater = () -> {
        try {
            hideSpeech();
        } catch (Throwable t) {
            Log.e(TAG, "Mascot failed to stop talking", t);
        }
    };

    private void hideSpeech() {
        handler.removeCallbacks(hideSpeechLater);
        if (speech == null || speech.getVisibility() != View.VISIBLE) return;
        speech.animate().cancel();
        speech.animate().alpha(0f).setDuration(220).withEndAction(() -> speech.setVisibility(View.GONE)).start();
    }

    // endregion
}
