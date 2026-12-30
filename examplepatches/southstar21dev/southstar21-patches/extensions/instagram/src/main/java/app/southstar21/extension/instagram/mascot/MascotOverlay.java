package app.southstar21.extension.instagram.mascot;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.graphics.RectF;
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

import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.Motion;
import java.lang.ref.WeakReference;
import java.util.Random;

import app.southstar21.extension.instagram.InstagramHooks;
import app.southstar21.extension.instagram.consciousgate.ConsciousGatePatch;
import app.southstar21.extension.shared.settings.Tr;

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
    static final String TAG = InstagramHooks.TAG;
    private static final long HOUR_MS = 60 * 60 * 1000L;
    /** Sits this far into the glass, so it reads as standing on the rim. */
    static final float RIM_DP = 1.5f;
    /** Taps in a quick run that unlock the secret form. */
    static final int SECRET_TAPS = 5;
    /** Its size in Reels, where it's smaller and dimmer. */
    static final float REELS_SCALE = 0.8f;
    /** In Reels, on the bar, at most this much of it (dp) shows above the bar: under the seek line. */
    static final float REELS_ABOVE_BAR_DP = 18f;
    /**
     * The tallest thing centred on a tab, dp: the Profile picture with its ring. Sat down into
     * the bar, its feet stay above it, also on a shrunk bar. In Reels it stands on the Reels tab,
     * a plain icon.
     */
    static final float TAB_ICON_DP = 30f, REELS_ICON_DP = 24f;
    /** The long Reels line says the Conscious gate closes soon with this many minutes left or fewer. */
    private static final int GATE_SOON_MINUTES = 5;

    /** At rest the bubble tucks into its side edge with only this share of its width showing. */
    static final float BUBBLE_PEEK = 0.4f;
    /** Out of its edge (tapped, dragged), it tucks back in after this long without a touch. */
    static final long DOCK_AFTER_MS = 4000;
    /**
     * The bubble's first spot (a share of the window height), clear of the profile's tabs and
     * the Messages list's "See more". MascotPatch.bubbleY() starts from the same value.
     */
    static final float DEFAULT_BUBBLE_Y = 0.72f;
    /** In Reels the bubble (on the left edge) stays above this share of the window: the reel's account and caption. */
    static final float REELS_BUBBLE_BOTTOM = 0.74f;

    // What to do once the current move arrives.
    static final int THEN_NOTHING = 0;
    static final int THEN_SETTLE = 1;
    static final int THEN_TUCK = 2;
    private static final int THEN_LOOK = 3;
    private static final int THEN_RECOVER = 4;
    static final int THEN_HOME = 5;
    static final int THEN_WALK_ON = 6;

    private static MascotOverlay current;

    final WeakReference<Activity> activity;
    final ViewGroup decor;
    final Stage view;
    final Body body;
    final MascotMotion motion;
    final float density;
    final int touchSlop;
    final Handler handler = new Handler(Looper.getMainLooper());
    final Random random = new Random();
    MascotSignals signals;
    private MascotBits.Bubble bubble;
    private MascotBits.Heart heart;
    MascotBits.Speech speech;
    MascotBits.Close close;
    MascotBits.Handle handle;
    boolean destroyed;

    // Settings, read by reload().
    Mascot.Home home;
    float size, bodyHeight, bubbleRadius;
    boolean followsFinger, runsWhileScrolling, reactsToLikes, inReels, yawns, reducedMotion;
    private float followRange;
    private float chattiness = Float.NaN;
    private long napAfterMs = 20_000;

    // The world around it.
    final RectF bar = new RectF();
    boolean hasBar;
    float tabX = Float.NaN;
    Mascot.Screen screen = Mascot.Screen.OTHER;
    boolean covered;
    int topInset, bottomInset;
    boolean windowShown = true;
    /** The main window has focus (no sheet, menu or dialog of ours or anyone's on top). */
    private boolean focused = true;
    /** Covered, unfocused or in the background: time doesn't count toward its nap. */
    boolean away;
    /** It fell asleep while out of sight: it wakes as it comes back into view. */
    private boolean sleptUnseen;
    int width, height;

    // Its state.
    boolean placed;
    long hiddenUntil;
    int tucked;
    /** Where it went to look at a tap, NaN while at home. */
    float awayX = Float.NaN;
    int then;
    /** The current move heads for its home, so it follows the bar moving underneath. */
    boolean headingHome;
    boolean walking;
    private int walkDirection = 1;
    private boolean scrollRunning;
    private int runDirection = 1;
    float bubbleSideNow = 1, bubbleYNow = DEFAULT_BUBBLE_Y;
    /** The bubble is all the way out of its edge (tapped or dragged), not tucked in. */
    boolean bubbleOut;
    /** Stepped aside from a button: the docked bubble along its edge (px), the mascot on the bar along the rim (x, NaN at its tab). */
    float dodgeY;
    float dodgeX = Float.NaN;
    /** On the bar with buttons just above it wherever it could stand: sat down into the bar's top edge. */
    boolean rimSunk;
    // Along the edges.
    int edgeSide = 1;
    float edgeY = Float.NaN;
    boolean edgeUp = true;
    boolean edgeOnBar;
    float edgeBarX = Float.NaN;

    // Looks, eased in the frame loop.
    float alpha, alphaTarget, scale = 1f, scaleTarget = 1f, rotation, rotationTarget;

    // The window's touches.
    private boolean ownGesture, scrolled, secondTap;
    /** The down time of the touch that last woke it, to tell a waking tap from a pet. */
    long wokeDownTime = -1;
    private float downX, downY;
    private long downTime, lastUpTime;
    private long lastTouchMs = SystemClock.uptimeMillis();
    private boolean napPending;
    private float tapX, tapY;

    // Its own touches.
    boolean grabbing, dragging, longPressed, wokeOnDown;
    final int[] decorOnScreen = new int[2];
    float fingerX, fingerY, pressX, pressY, grabDx, grabDy, flingX, flingY;
    long lastMoveTime;
    boolean closeHot, closeShown;
    float handleDownX;

    // The heart on its way.
    float heartT = -1f, heartX0, heartY0;

    // Its line: measured size, and whether it opens to the right of its head.
    private int speechW, speechH;
    private boolean speechRight;

    private final RectF ownRect = new RectF();
    private final RectF sentRect = new RectF();
    private int decorChildren = -1;

    private boolean looping;
    private long lastFrameNanos;
    private final Choreographer.FrameCallback frame = this::onFrame;

    /** The mascot's parts, each in its own class. */
    final OverlayHome places = new OverlayHome(this);
    final OverlayEdges edgeWalks = new OverlayEdges(this);
    final OverlayBubble bubbleControl = new OverlayBubble(this);
    final OverlayTouch ownTouches = new OverlayTouch(this);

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
            handler.removeCallbacks(edgeWalks.bout);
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
            if (home == Mascot.Home.BUBBLE && bubbleOut) bubbleControl.scheduleDock(DOCK_AFTER_MS);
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
            handler.removeCallbacks(bubbleControl.hiddenCheck);
            handler.postDelayed(bubbleControl.hiddenCheck, HOUR_MS);
            hideSpeech();
            bubbleControl.showClose(false);
            updatePresence();
            bubbleControl.updateHandle();
        } catch (Throwable t) {
            Log.e(TAG, "Mascot failed to hide", t);
        }
    }

    /** Brings it back from being tucked or hidden. */
    public void comeBack() {
        try {
            if (destroyed) return;
            handler.removeCallbacks(bubbleControl.hiddenCheck);
            if (hiddenUntil != 0) {
                hiddenUntil = 0;
                MascotPatch.setHiddenUntil(0);
            }
            int side = tucked;
            if (side != 0) {
                tucked = 0;
                MascotPatch.setTucked(0);
                bubbleControl.showHandle(false);
                if (placed && width > 0) {
                    // Slides back in from the side it went out of.
                    motion.jumpTo(side < 0 ? -size : width + size, places.homeY());
                    alpha = 1f;
                    view.setAlpha(1f);
                }
            }
            updatePresence();
            if (side != 0 && placed && shown()) {
                view.setVisibility(View.VISIBLE);
                walkTo(places.homeX(), places.homeY(), THEN_SETTLE, true);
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
        view.setOnTouchListener(ownTouches::onOwnTouch);
        view.setAccessibilityDelegate(ownTouches.accessibility);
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
            atHome = Math.abs(motion.x - places.homeX()) < 1f && Math.abs(motion.y - places.homeY()) < 1f;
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
        view.setContentDescription(Tr.t(MascotPatch.name()));
        // On the bar it stands over the selected tab: touch exploration finds the tab there.
        view.setHoverThrough(MascotPatch.home() == Mascot.Home.BAR);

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
        handler.removeCallbacks(bubbleControl.hiddenCheck);
        if (left > 0) {
            hiddenUntil = until;
            handler.postDelayed(bubbleControl.hiddenCheck, left);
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
            handler.removeCallbacks(bubbleControl.dockLater);
            handler.removeCallbacks(bubbleControl.dodge);
            handler.removeCallbacks(bubbleControl.dodgeLate);
            handler.removeCallbacks(edgeWalks.bout);
            handler.removeCallbacks(edgeWalks.climb);
            rotationTarget = home == Mascot.Home.EDGES ? places.wallRotation() : 0f;
            if (placed && !dragging) {
                if (alpha > 0.05f) hopTo(places.homeX(), places.homeY(), home == Mascot.Home.EDGES ? THEN_WALK_ON : THEN_SETTLE);
                else places.placeHome();
            }
        } else if (atHome && !dragging && motion.mode == MascotMotion.REST) {
            // The size or the bubble's spot may have changed. Away from home (looking at a
            // tap, back from a throw) it stays put: its walk home picks up the new spot.
            float x = places.homeX(), y = places.homeY();
            if (x != motion.x || y != motion.y) motion.jumpTo(x, y);
        }
        updatePresence();
        bubbleControl.updateHandle();
        if (home == Mascot.Home.EDGES && !edgeOnBar) edgeWalks.scheduleBout(1500);
        if (squash) body.squash(0.35f);
        view.wakeFrames();
        apply();
    }

    /** The overlay's mascot view: also tells it when the app goes to the background. */
    @SuppressLint("ViewConstructor")
    static final class Stage extends MascotView {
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
                if (edgeOnBar) edgeWalks.scheduleClimb(8000);
                else edgeWalks.scheduleBout(2000);
            }
        } else {
            handler.removeCallbacks(edgeWalks.bout);
            handler.removeCallbacks(edgeWalks.climb);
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
                places.placeHome();
                updatePresence();
                bubbleControl.updateHandle();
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
            if (!dragging) places.placeHome();
            bubbleControl.updateHandle();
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
        int top = Dims.dp(density, 24), bottom = 0;
        WindowInsets insets = decor.getRootWindowInsets();
        if (insets != null) {
            top = insets.getStableInsetTop();
            bottom = insets.getStableInsetBottom();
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

    // region Showing and hiding

    boolean shown() {
        return alphaTarget > 0f;
    }

    /** Works out whether it should be on screen, how opaque and how big, and eases there. */
    void updatePresence() {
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
                places.placeHome();
                scale = s * 0.6f;
                view.setScaleX(scale);
                view.setScaleY(scale);
            }
            view.setVisibility(View.VISIBLE);
            view.wakeFrames();
            if (home == Mascot.Home.EDGES && !edgeOnBar) edgeWalks.scheduleBout(2000);
            // Back in view: a fresh start for its nap.
            if (!away) freshStart();
            bubbleControl.requestDodge(700);
        }
        if (!show) {
            handler.removeCallbacks(drift);
            handler.removeCallbacks(edgeWalks.bout);
            hideSpeech();
            stopScrollRun();
        }
        loop();
    }

    /** Faded all the way out: stop drawing, and wait at home for the next time. */
    void hiddenFully() {
        view.setVisibility(View.INVISIBLE);
        if (dragging) return;
        // It comes back tucked into its edge.
        bubbleOut = false;
        handler.removeCallbacks(bubbleControl.dockLater);
        heartT = -1f;
        if (heart != null) heart.setVisibility(View.GONE);
        awayX = Float.NaN;
        places.placeHome();
    }

    // endregion

    // region Frames

    void loop() {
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
    void apply() {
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
    boolean onBody(float x, float y) {
        float fx = view.feetX(), fy = view.feetY();
        if (home == Mascot.Home.BUBBLE) {
            float dx = x - fx, dy = y - (fy - bodyHeight / 2f);
            return dx * dx + dy * dy <= bubbleRadius * bubbleRadius;
        }
        return Math.abs(x - fx) <= size * 0.65f && y >= fy - bodyHeight * 1.15f && y <= fy + 6 * density;
    }

    // endregion

    // region Moves

    void walkTo(float x, float y, int then, boolean toHome) {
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
    void hopTo(float x, float y, int then) {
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

    void startWalking(int direction, float speed) {
        walking = true;
        walkDirection = direction;
        body.face(direction);
        body.run(speed, direction);
        view.wakeFrames();
    }

    void stopWalking() {
        walking = false;
        body.run(0f, walkDirection);
        view.wakeFrames();
    }

    void stopScrollRun() {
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
                    edgeWalks.scheduleBout(2000);
                }
                // Home again: is one of Instagram's buttons under it there?
                bubbleControl.requestDodge(400);
                break;
            case THEN_TUCK:
                bubbleControl.finishTuck();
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
                    edgeBarX = places.clampToBar(motion.x);
                    edgeWalks.scheduleClimb(8000);
                }
                handler.removeCallbacks(goHome);
                handler.postDelayed(goHome, 250);
                break;
            case THEN_WALK_ON:
                // A rest on the wall before the next stretch of walking.
                edgeY = motion.y;
                edgeWalks.scheduleBout(2500 + random.nextInt(3500));
                break;
            default:
                break;
        }
    }

    /** Back to where it lives, walking. */
    final Runnable goHome = this::goHomeNow;

    private void goHomeNow() {
        try {
            if (destroyed || dragging || !placed || motion.mode != MascotMotion.REST) return;
            awayX = Float.NaN;
            float x = places.homeX(), y = places.homeY();
            if (Math.abs(x - motion.x) + Math.abs(y - motion.y) < 2 * density) return;
            if (!shown() || alpha < 0.05f) {
                places.placeHome();
            } else {
                walkTo(x, y, THEN_SETTLE, true);
            }
        } catch (Throwable t) {
            Log.e(TAG, "Mascot failed to go home", t);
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
                ownGesture = (!ownRect.isEmpty() && ownRect.contains(x, y)) || bubbleControl.onHandle(x, y);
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
                        edgeWalks.scheduleClimb(8000);
                    } else if (alpha > 0.5f && near(x, y, size * 2.5f)) {
                        edgeWalks.dropToBar();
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
                    bubbleControl.dodgeAfterRelease();
                    if (!scrolled && !secondTap
                            && event.getEventTime() - downTime < ViewConfiguration.getLongPressTimeout()) {
                        onTap(x, y);
                    }
                    break;
                case MotionEvent.ACTION_CANCEL:
                    if (followsFinger) handler.postDelayed(loseInterest, 2000);
                    bubbleControl.dodgeAfterRelease();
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
    final Runnable drift = this::driftToTap;

    private void driftToTap() {
        try {
            if (destroyed || dragging || !shown() || motion.mode != MascotMotion.REST || !hasBar) return;
            float base = Float.isNaN(tabX) ? bar.centerX() : places.clampToBar(tabX);
            float toward = tapX - base;
            float target = base + toward * followRange;
            // Beside what was tapped, not on it, and never back past home.
            float beside = target - Math.signum(toward) * size * 0.8f;
            if (Math.signum(beside - base) != Math.signum(toward)) beside = base;
            beside = places.clampToBar(beside);
            // Never stops in front of a button just above the bar: it looks from where it is.
            if (Math.abs(beside - motion.x) < size * 0.5f || !bubbleControl.rimFree(beside)) {
                look(tapX, tapY);
                return;
            }
            awayX = beside;
            handler.removeCallbacks(goHome);
            walkTo(places.homeX(), places.homeY(), THEN_LOOK, true);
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
                bubbleControl.requestDodge(350);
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
            motion.minX = places.clampToBar(-Float.MAX_VALUE);
            motion.maxX = places.clampToBar(Float.MAX_VALUE);
            motion.floorY = places.floorY();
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
            bubbleControl.updateHandle();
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
                float y = places.homeY();
                if (y != motion.y) {
                    motion.jumpTo(motion.x, y);
                    edgeY = y;
                    apply();
                }
            }
            return;
        }
        float x = places.homeX(), y = places.homeY();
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
                motion.floorY = places.floorY();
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
                if (motion.mode == MascotMotion.REST) places.placeHome();
                return;
            }
            if (motion.mode == MascotMotion.HOP && headingHome) {
                motion.retarget(places.homeX(), places.homeY());
                return;
            }
            if (motion.mode == MascotMotion.THROW) return;
            hopTo(places.homeX(), places.homeY(), THEN_NOTHING);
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
            bubbleControl.requestDodge(600);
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
        float x = places.homeX(), y = places.homeY();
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
                walkTo(places.homeX(), places.homeY(), THEN_SETTLE, true);
            }
            updatePresence();
            bubbleControl.updateHandle();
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
            // The gate's line only when its budget for Reels is nearly gone.
            boolean gate = false;
            try {
                int left = ConsciousGatePatch.reelsMinutesLeft();
                gate = left >= 0 && left <= GATE_SOON_MINUTES;
            } catch (Throwable ignored) {
            }
            String line = gate
                    ? "Your gate closes soon. Maybe a stretch first?"
                    : Tr.f("That's %s minutes of Reels. One more, or a stretch?", minutes);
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
            handler.removeCallbacks(edgeWalks.bout);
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
            handler.removeCallbacks(edgeWalks.bout);
            sleptUnseen = !shown() || alpha < 0.05f;
            body.sleep();
            view.wakeFrames();
        } catch (Throwable t) {
            Log.e(TAG, "Mascot failed to fall asleep", t);
        }
    }

    void wake() {
        handler.removeCallbacks(fallAsleep);
        sleptUnseen = false;
        body.wake();
        view.wakeFrames();
        if (home == Mascot.Home.EDGES) {
            if (edgeOnBar) edgeWalks.scheduleClimb(8000);
            else edgeWalks.scheduleBout(1500);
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

    // region The heart and the speech bubble

    private void startHeart(float x, float y) {
        int d = Dims.dp(density, 22);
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
    void speak(String line, long forMs) {
        if (width == 0 || ownRect.isEmpty()) return;
        if (speech == null) {
            speech = new MascotBits.Speech(view.getContext(), density);
            MascotBits.quiet(speech, 2.5f * density);
            speech.setVisibility(View.GONE);
            decor.addView(speech, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.START));
        }
        speech.animate().cancel();
        speech.setText(Tr.t(line));
        int margin = Dims.dp(density, 12);
        int max = Math.min(Dims.dp(density, 240), width - 2 * margin);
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
        // The bubble itself stays out of TalkBack's way (it takes no focus): the line is read out.
        view.announceForAccessibility(Tr.t(line));
        handler.removeCallbacks(hideSpeechLater);
        handler.postDelayed(hideSpeechLater, forMs);
    }

    /** Puts the line above its head, wherever it is now. */
    private void placeSpeech() {
        if (speech == null || speech.getVisibility() != View.VISIBLE || ownRect.isEmpty()) return;
        int margin = Dims.dp(density, 12);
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

    void hideSpeech() {
        handler.removeCallbacks(hideSpeechLater);
        if (speech == null || speech.getVisibility() != View.VISIBLE) return;
        speech.animate().cancel();
        speech.animate().alpha(0f).setDuration(Motion.BASE).withEndAction(() -> speech.setVisibility(View.GONE)).start();
    }

    // endregion
}
