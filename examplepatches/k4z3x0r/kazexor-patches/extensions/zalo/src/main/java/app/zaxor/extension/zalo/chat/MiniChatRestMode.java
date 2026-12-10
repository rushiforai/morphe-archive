/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.chat;

import android.annotation.TargetApi;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.PixelCopy;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowManager;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;

/**
 * Lets taps reach other apps around a collapsed Mini Chat bubble.
 *
 * <p>Zalo draws the collapsed bubble in a full-screen, not-touchable overlay window
 * ({@code HostFrameLayout}) and keeps a small touchable window exactly over the bubble to catch its
 * taps. Android marks every touch on another app under a visible window of a different app as
 * obscured ({@code MotionEvent.FLAG_WINDOW_IS_OBSCURED}) unless that window is not touchable and
 * fully transparent, and apps that filter obscured touches (GitHub, banking apps) then ignore every
 * tap anywhere on the screen. Capping the window's alpha below the untrusted-touch limit cannot
 * help there: only alpha 0 does.
 *
 * <p>So while the bubble sits still, this copies its pixels into the small touch window and sets
 * the full-screen window's alpha to 0. The touch window shows the copy first, at the alpha the
 * full-screen window had, so the bubble neither disappears nor changes how it looks. Any change to what the full-screen window draws, a move, a new badge, the chat
 * opening, makes Zalo's own window visible again before the copy is removed, and the bubble rests
 * again once it has been still for {@link #IDLE_MS}. Without {@code PixelCopy} for windows (before
 * Android 14), or when anything does not match exactly, nothing changes.
 */
final class MiniChatRestMode {
    private static final String TAG = "ChatHeadAction";
    private static final String HOST_CLASS_SUFFIX = ".HostFrameLayout";
    private static final String BUBBLE_CLASS_SUFFIX = ".ChatHead";

    /** How long the bubble must stay unchanged before it rests. */
    static final long IDLE_MS = 150;
    /** Longest a window swap may take to reach the screen; both copies show meanwhile. */
    static final long HANDOVER_MS = 100;
    /** Time the system needs after a window's frame to apply its new window alpha. */
    static final long FRAME_SETTLE_MS = 32;
    /** How often a resting bubble re-checks windows no frame of the host reports on. */
    static final long WATCHDOG_MS = 1000;
    private static final float SLOP_PX = 2.0f;
    private static final int MAX_CAPTURE_FAILURES = 5;

    /** Copies part of a window. */
    interface SnapshotSource {
        /**
         * Copies {@code rect}, in window coordinates, of the window {@code host} is the root of, and
         * calls {@code callback} on the main thread with the pixels, or with null on failure.
         */
        void capture(View host, Rect rect, SnapshotCallback callback);
    }

    interface SnapshotCallback {
        void onSnapshot(Bitmap bitmap);
    }

    private static SnapshotSource snapshotSource =
        Build.VERSION.SDK_INT >= 34 ? new PixelCopySource() : null;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static WeakReference<View> hostRef = new WeakReference<>(null);
    private static ViewTreeObserver.OnPreDrawListener hostListener;

    /** Bumped by every change; a capture or handover started under an older value is dropped. */
    private static int generation;
    private static boolean capturing;
    private static boolean resting;
    private static boolean disabled;
    private static int captureFailures;
    private static String lastSkip;

    /** What the host drew when its pixels were copied. */
    private static List<Drawn> restSignature;
    private static Rect restProxyRect;

    private static WeakReference<View> proxyRef = new WeakReference<>(null);
    private static ViewTreeObserver.OnPreDrawListener proxyListener;
    private static SnapshotDrawable snapshot;
    private static Drawable proxyOriginalBackground;

    private static final Runnable ENTER = MiniChatRestMode::tryEnter;
    private static final Runnable CLEAR_SNAPSHOT = MiniChatRestMode::clearStaleSnapshot;
    private static final Runnable WATCHDOG = MiniChatRestMode::watchdog;

    private MiniChatRestMode() { }

    // ---- hooks from ChatHeadAction -----------------------------------------------------------

    /** Zalo added or updated an overlay window. */
    static void onWindowTracked(View view) {
        if (view == null || !isHost(view)) return;
        if (!onMainThread()) {
            MAIN.post(() -> onWindowTracked(view));
            return;
        }
        try {
            attach(view);
        } catch (Throwable error) {
            fail("attach", error);
        }
    }

    /** Zalo is removing an overlay window. */
    static void onWindowReleased(View view) {
        if (view == null) return;
        if (!onMainThread()) {
            MAIN.post(() -> onWindowReleased(view));
            return;
        }
        try {
            if (view == hostRef.get()) {
                detach();
            } else if (view == proxyRef.get()) {
                exit("touch window removed", true);
            }
        } catch (Throwable error) {
            fail("release", error);
        }
    }

    /** True while {@code view}'s window must stay at alpha 0 because its copy is shown instead. */
    static boolean keepsTransparent(View view) {
        return resting && view != null && view == hostRef.get();
    }

    // ---- state machine -----------------------------------------------------------------------

    private static void attach(View host) {
        if (host == hostRef.get()) {
            if (!resting && !capturing) scheduleEnter();
            return;
        }
        detach();
        hostRef = new WeakReference<>(host);
        hostListener = () -> {
            onHostPreDraw();
            return true;
        };
        host.getViewTreeObserver().addOnPreDrawListener(hostListener);
        scheduleEnter();
    }

    private static void detach() {
        View host = hostRef.get();
        exit("window removed", true);
        clearSnapshotNow();
        MAIN.removeCallbacks(ENTER);
        if (host != null && hostListener != null) {
            ViewTreeObserver observer = host.getViewTreeObserver();
            if (observer.isAlive()) observer.removeOnPreDrawListener(hostListener);
        }
        hostListener = null;
        hostRef = new WeakReference<>(null);
    }

    private static void onHostPreDraw() {
        try {
            View host = hostRef.get();
            if (host == null || disabled) return;
            if (resting || capturing) {
                String change = changeSince(host);
                if (change != null) exit(change, false);
            } else {
                scheduleEnter();
            }
        } catch (Throwable error) {
            fail("frame check", error);
        }
    }

    private static void scheduleEnter() {
        MAIN.removeCallbacks(ENTER);
        if (!disabled && snapshotSource != null) MAIN.postDelayed(ENTER, IDLE_MS);
    }

    private static void tryEnter() {
        try {
            View host = hostRef.get();
            if (host == null || disabled || resting || capturing || snapshotSource == null) return;
            Plan plan = new Plan();
            String skip = evaluate(host, plan);
            if (skip != null) {
                if (!skip.equals(lastSkip)) {
                    lastSkip = skip;
                    ZaxorLog.d(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG, "Mini Chat bubble not resting: " + skip);
                }
                return;
            }
            lastSkip = null;
            // Zalo's window has been visible for IDLE_MS: a copy left from the last rest can go.
            clearSnapshotNow();
            capturing = true;
            restSignature = plan.drawn;
            restProxyRect = plan.proxyRect;
            final int captureGeneration = ++generation;
            snapshotSource.capture(host, plan.captureRect,
                bitmap -> onSnapshot(captureGeneration, plan, bitmap));
        } catch (Throwable error) {
            fail("capture", error);
        }
    }

    private static void onSnapshot(int captureGeneration, Plan plan, Bitmap bitmap) {
        try {
            if (captureGeneration != generation || !capturing) return;
            View host = hostRef.get();
            if (host == null || host != plan.host) return;
            if (bitmap == null) {
                capturing = false;
                restSignature = null;
                restProxyRect = null;
                captureFailures++;
                if (captureFailures >= MAX_CAPTURE_FAILURES) {
                    disabled = true;
                    ZaxorLog.w(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG,
                        "Mini Chat bubble copy failed " + captureFailures + " times; bubble rest mode is off");
                } else {
                    scheduleEnter();
                }
                return;
            }
            captureFailures = 0;
            String change = changeSince(host);
            if (change != null) {
                exit(change, true);
                return;
            }
            showSnapshot(plan, bitmap);
            final boolean[] done = { false };
            Runnable handover = () -> {
                if (done[0]) return;
                done[0] = true;
                finishEnter(captureGeneration);
            };
            afterNextFrame(plan.proxy, handover);
            MAIN.postDelayed(handover, HANDOVER_MS);
        } catch (Throwable error) {
            fail("snapshot", error);
        }
    }

    /** The copy is on screen: hide Zalo's own window. */
    private static void finishEnter(int captureGeneration) {
        try {
            if (captureGeneration != generation || !capturing) return;
            View host = hostRef.get();
            if (host == null) return;
            String change = changeSince(host);
            if (change != null) {
                exit(change, false);
                return;
            }
            capturing = false;
            resting = true;
            ChatHeadAction.onRestModeChanged(host);
            MAIN.removeCallbacks(WATCHDOG);
            MAIN.postDelayed(WATCHDOG, WATCHDOG_MS);
            Rect r = restProxyRect;
            ZaxorLog.d(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG,
                "Mini Chat bubble resting at " + r.left + "," + r.top + " " + r.width() + "x" + r.height()
                    + ": full-screen window alpha 0");
        } catch (Throwable error) {
            fail("rest", error);
        }
    }

    /**
     * Shows Zalo's own window again. Its copy stays {@link #HANDOVER_MS} longer when the window was
     * hidden, so the bubble never blinks out, or goes at once when {@code now} is set.
     */
    private static void exit(String reason, boolean now) {
        boolean wasResting = resting;
        boolean wasCapturing = capturing;
        generation++;
        capturing = false;
        resting = false;
        restSignature = null;
        restProxyRect = null;
        MAIN.removeCallbacks(WATCHDOG);
        View host = hostRef.get();
        if (wasResting && host != null) {
            ChatHeadAction.onRestModeChanged(host);
        }
        if (snapshot != null) {
            if (wasResting && !now) {
                // Keep the copy until Zalo's window is back on screen: its next frame plus the
                // time the system takes to apply the window alpha, at most HANDOVER_MS.
                MAIN.removeCallbacks(CLEAR_SNAPSHOT);
                MAIN.postDelayed(CLEAR_SNAPSHOT, HANDOVER_MS);
                if (host != null && host.isAttachedToWindow()) {
                    final int exitGeneration = generation;
                    afterNextFrame(host, () -> {
                        if (exitGeneration != generation) return;
                        MAIN.removeCallbacks(CLEAR_SNAPSHOT);
                        MAIN.postDelayed(CLEAR_SNAPSHOT, FRAME_SETTLE_MS);
                    });
                    host.invalidate();
                }
            } else {
                clearSnapshotNow();
            }
        }
        if (wasResting || wasCapturing) {
            ZaxorLog.d(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG,
                "Mini Chat bubble " + (wasResting ? "woke" : "copy dropped") + ": " + reason);
        }
        if (host != null) scheduleEnter();
    }

    private static void watchdog() {
        try {
            if (!resting) return;
            View host = hostRef.get();
            if (host == null) {
                exit("window gone", true);
                return;
            }
            String change = changeSince(host);
            if (change != null) {
                exit(change, false);
            } else {
                MAIN.postDelayed(WATCHDOG, WATCHDOG_MS);
            }
        } catch (Throwable error) {
            fail("watchdog", error);
        }
    }

    /** Any failure shows Zalo's window again and keeps it that way for this process. */
    private static void fail(String step, Throwable error) {
        disabled = true;
        ZaxorLog.swallowedOnce(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG,
            "Mini Chat bubble rest mode failed at " + step, error);
        try {
            exit("error", true);
        } catch (Throwable ignored) { }
        try {
            clearSnapshotNow();
        } catch (Throwable ignored) { }
    }

    // ---- the copy on the touch window --------------------------------------------------------

    private static void showSnapshot(Plan plan, Bitmap bitmap) {
        MAIN.removeCallbacks(CLEAR_SNAPSHOT);
        View proxy = plan.proxy;
        if (proxy != proxyRef.get()) {
            clearSnapshotNow();
        }
        if (snapshot == null) {
            proxyOriginalBackground = proxy.getBackground();
        }
        bitmap.setDensity(Bitmap.DENSITY_NONE);
        SnapshotDrawable drawable = new SnapshotDrawable(bitmap,
            plan.captureRect.left - plan.proxyRect.left, plan.captureRect.top - plan.proxyRect.top);
        drawable.setAlpha(Math.round(255 * plan.shownAlpha));
        snapshot = drawable;
        proxy.setBackground(drawable);
        if (proxyRef.get() != proxy) {
            proxyRef = new WeakReference<>(proxy);
            proxyListener = () -> {
                onProxyPreDraw();
                return true;
            };
            proxy.getViewTreeObserver().addOnPreDrawListener(proxyListener);
        }
    }

    private static void onProxyPreDraw() {
        try {
            if (!resting && !capturing) return;
            View host = hostRef.get();
            if (host == null) return;
            String change = changeSince(host);
            if (change != null) exit(change, false);
        } catch (Throwable error) {
            fail("touch window check", error);
        }
    }

    private static void clearStaleSnapshot() {
        if (resting || capturing) return;
        clearSnapshotNow();
    }

    private static void clearSnapshotNow() {
        MAIN.removeCallbacks(CLEAR_SNAPSHOT);
        View proxy = proxyRef.get();
        if (proxy != null) {
            if (snapshot != null && proxy.getBackground() == snapshot) {
                proxy.setBackground(proxyOriginalBackground);
            }
            if (proxyListener != null) {
                ViewTreeObserver observer = proxy.getViewTreeObserver();
                if (observer.isAlive()) observer.removeOnPreDrawListener(proxyListener);
            }
        }
        proxyListener = null;
        proxyRef = new WeakReference<>(null);
        snapshot = null;
        proxyOriginalBackground = null;
    }

    /** Draws a copied bitmap at a fixed offset, without scaling. */
    static final class SnapshotDrawable extends Drawable {
        final Bitmap bitmap;
        private final float left;
        private final float top;
        private final Paint paint = new Paint();

        SnapshotDrawable(Bitmap bitmap, float left, float top) {
            this.bitmap = bitmap;
            this.left = left;
            this.top = top;
        }

        @Override
        public void draw(Canvas canvas) {
            canvas.drawBitmap(bitmap, left, top, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public int getAlpha() {
            return paint.getAlpha();
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        @SuppressWarnings("deprecation")
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    // ---- what the host draws -----------------------------------------------------------------

    /** Everything one capture needs. */
    private static final class Plan {
        View host;
        View proxy;
        List<Drawn> drawn;
        Rect proxyRect;
        Rect captureRect;
        float shownAlpha;
    }

    /** A view that puts pixels on screen, where it does so in host window coordinates. */
    private static final class Drawn {
        final WeakReference<View> view;
        final RectF rect;
        final float alpha;

        Drawn(View view, RectF rect, float alpha) {
            this.view = new WeakReference<>(view);
            this.rect = rect;
            this.alpha = alpha;
        }
    }

    /** Why {@code host} cannot rest now, or null after filling {@code plan}. */
    private static String evaluate(View host, Plan plan) {
        String hostProblem = hostProblem(host);
        if (hostProblem != null) return hostProblem;
        // The copy keeps the alpha the window shows now, so resting changes nothing on screen.
        float shownAlpha = ((WindowManager.LayoutParams) host.getLayoutParams()).alpha;
        if (!(shownAlpha > 0.0f)) return "bubble window is transparent";
        List<Drawn> drawn = collectDrawn(host);
        if (drawn.isEmpty()) return "nothing drawn";
        RectF union = new RectF();
        boolean bubble = false;
        for (Drawn d : drawn) {
            union.union(d.rect);
            View v = d.view.get();
            if (v != null && v.getClass().getName().endsWith(BUBBLE_CLASS_SUFFIX)) bubble = true;
        }
        if (!bubble) return "no bubble drawn";
        for (Drawn d : drawn) {
            View v = d.view.get();
            if (v != null && v.isDirty()) return "bubble redrawing";
        }
        int[] hostLoc = new int[2];
        host.getLocationOnScreen(hostLoc);
        View proxy = null;
        Rect proxyRect = null;
        for (View candidate : ChatHeadAction.touchableOverlayViews()) {
            if (candidate == host || candidate instanceof ViewGroup) continue;
            if (!candidate.isAttachedToWindow() || candidate.getVisibility() != View.VISIBLE) continue;
            if (candidate.getWidth() <= 0 || candidate.getHeight() <= 0) continue;
            Drawable background = candidate.getBackground();
            if (background != null && !(background instanceof SnapshotDrawable)) continue;
            Rect r = rectInHost(candidate, hostLoc);
            if (!containsWithSlop(r, union)) continue;
            if (proxyRect == null || (long) r.width() * r.height() < (long) proxyRect.width() * proxyRect.height()) {
                proxy = candidate;
                proxyRect = r;
            }
        }
        if (proxy == null) {
            return "no touch window covers everything drawn (" + union.toShortString() + ")";
        }
        Rect capture = new Rect(proxyRect);
        if (!capture.intersect(0, 0, host.getWidth(), host.getHeight())) return "bubble off screen";
        plan.host = host;
        plan.proxy = proxy;
        plan.drawn = drawn;
        plan.proxyRect = proxyRect;
        plan.captureRect = capture;
        plan.shownAlpha = Math.min(1.0f, shownAlpha);
        return null;
    }

    private static String hostProblem(View host) {
        if (!host.isAttachedToWindow()) return "bubble window detached";
        if (host.getVisibility() != View.VISIBLE || host.getAlpha() <= 0.0f) return "bubble window hidden";
        if (host.getWidth() <= 0 || host.getHeight() <= 0) return "bubble window empty";
        ViewGroup.LayoutParams raw = host.getLayoutParams();
        if (!(raw instanceof WindowManager.LayoutParams)) return "bubble window has no window params";
        if ((((WindowManager.LayoutParams) raw).flags & WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE) == 0) {
            return "chat open";
        }
        return null;
    }

    /**
     * What changed since the host's pixels were copied, or null. Checks the windows, every view
     * that draws (position, size, alpha), and whether any of them is about to redraw.
     */
    private static String changeSince(View host) {
        List<Drawn> expected = restSignature;
        if (expected == null) return null;
        String hostProblem = hostProblem(host);
        if (hostProblem != null) return hostProblem;
        View proxy = proxyRef.get();
        if (snapshot != null) {
            if (proxy == null || !proxy.isAttachedToWindow() || proxy.getVisibility() != View.VISIBLE) {
                return "touch window hidden";
            }
            if (proxy.getBackground() != snapshot) return "touch window redrawn";
            int[] hostLoc = new int[2];
            host.getLocationOnScreen(hostLoc);
            if (!rectInHost(proxy, hostLoc).equals(restProxyRect)) return "touch window moved";
        }
        List<Drawn> now = collectDrawn(host);
        if (now.size() != expected.size()) return "views changed";
        for (int i = 0; i < now.size(); i++) {
            Drawn a = now.get(i);
            Drawn b = expected.get(i);
            View v = a.view.get();
            if (v == null || v != b.view.get()) return "views changed";
            if (v.isDirty()) return "bubble redrawn";
            if (!sameRect(a.rect, b.rect)) return "bubble moved";
            if (Math.abs(a.alpha - b.alpha) > 0.01f) return "bubble faded";
        }
        return null;
    }

    private static List<Drawn> collectDrawn(View host) {
        List<Drawn> out = new ArrayList<>();
        RectF bounds = new RectF(0, 0, host.getWidth(), host.getHeight());
        collect(host, new Matrix(), 1.0f, bounds, out);
        return out;
    }

    private static void collect(View view, Matrix toHost, float parentAlpha, RectF bounds, List<Drawn> out) {
        if (view.getVisibility() != View.VISIBLE) return;
        float alpha = parentAlpha * view.getAlpha();
        if (Build.VERSION.SDK_INT >= 29) alpha *= Api29.transitionAlpha(view);
        if (alpha <= 0.0f) return;
        if (drawsOwnContent(view)) {
            RectF r = new RectF(0, 0, view.getWidth(), view.getHeight());
            toHost.mapRect(r);
            if (r.intersect(bounds)) out.add(new Drawn(view, r, alpha));
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0, count = group.getChildCount(); i < count; i++) {
                View child = group.getChildAt(i);
                Matrix m = new Matrix(toHost);
                m.preTranslate(child.getLeft() - group.getScrollX(), child.getTop() - group.getScrollY());
                Matrix own = child.getMatrix();
                if (!own.isIdentity()) m.preConcat(own);
                collect(child, m, alpha, bounds, out);
            }
        }
    }

    private static Rect rectInHost(View view, int[] hostLoc) {
        int[] loc = new int[2];
        view.getLocationOnScreen(loc);
        int left = loc[0] - hostLoc[0];
        int top = loc[1] - hostLoc[1];
        return new Rect(left, top, left + view.getWidth(), top + view.getHeight());
    }

    private static boolean containsWithSlop(Rect outer, RectF inner) {
        return inner.left >= outer.left - SLOP_PX && inner.top >= outer.top - SLOP_PX
            && inner.right <= outer.right + SLOP_PX && inner.bottom <= outer.bottom + SLOP_PX;
    }

    private static boolean sameRect(RectF a, RectF b) {
        return Math.abs(a.left - b.left) < 0.5f && Math.abs(a.top - b.top) < 0.5f
            && Math.abs(a.right - b.right) < 0.5f && Math.abs(a.bottom - b.bottom) < 0.5f;
    }

    // ---- what counts as drawing (shared with ChatHeadAction#drawsNothing) ----------------------

    /**
     * True when {@code view} itself (not its children) may put pixels on screen. Conservative: any
     * view but a plain {@link View} may draw, and so may a container with a visible background or
     * foreground, or whose app class draws itself.
     */
    static boolean drawsOwnContent(View view) {
        if (isVisibleDrawable(view.getBackground())) return true;
        if (Build.VERSION.SDK_INT >= 23 && isVisibleDrawable(view.getForeground())) return true;
        if (view instanceof ViewGroup) return declaresDrawing(view.getClass());
        return view.getClass() != View.class;
    }

    /** False only for a drawable that certainly draws nothing: a fully transparent color. */
    static boolean isVisibleDrawable(Drawable drawable) {
        if (drawable == null) return false;
        if (drawable instanceof ColorDrawable) return ((ColorDrawable) drawable).getAlpha() != 0;
        return true;
    }

    private static final Map<Class<?>, Boolean> DRAWING_CLASSES = new HashMap<>();
    private static final String[] DRAW_METHODS = { "onDraw", "draw", "dispatchDraw", "onDrawForeground" };

    /** True when an app class between {@code cls} and the framework overrides a draw method. */
    static boolean declaresDrawing(Class<?> cls) {
        synchronized (DRAWING_CLASSES) {
            Boolean known = DRAWING_CLASSES.get(cls);
            if (known != null) return known;
        }
        boolean draws = false;
        for (Class<?> c = cls; c != null && !isFrameworkClass(c); c = c.getSuperclass()) {
            for (String name : DRAW_METHODS) {
                try {
                    c.getDeclaredMethod(name, Canvas.class);
                    draws = true;
                    break;
                } catch (NoSuchMethodException ignored) {
                } catch (Throwable unknown) {
                    draws = true;
                    break;
                }
            }
            if (draws) break;
        }
        synchronized (DRAWING_CLASSES) {
            DRAWING_CLASSES.put(cls, draws);
        }
        return draws;
    }

    private static boolean isFrameworkClass(Class<?> cls) {
        String name = cls.getName();
        return name.startsWith("android.") || name.startsWith("java.");
    }

    // ---- helpers -----------------------------------------------------------------------------

    static boolean isHost(View view) {
        return view.getClass().getName().endsWith(HOST_CLASS_SUFFIX);
    }

    private static boolean onMainThread() {
        return Looper.myLooper() == Looper.getMainLooper();
    }

    /** Runs {@code action} on the main thread once {@code view}'s window has submitted its next frame. */
    private static void afterNextFrame(View view, Runnable action) {
        Api29.onFrameCommit(view, () -> {
            if (onMainThread()) {
                action.run();
            } else {
                MAIN.post(action);
            }
        });
    }

    /** Android 10+ view calls, kept apart so older devices never load them. */
    private static final class Api29 {
        static float transitionAlpha(View view) {
            return view.getTransitionAlpha();
        }

        static void onFrameCommit(View view, Runnable callback) {
            view.getViewTreeObserver().registerFrameCommitCallback(callback);
        }
    }

    /** Copies window pixels with {@link PixelCopy} (Android 14+). */
    @TargetApi(34)
    private static final class PixelCopySource implements SnapshotSource {
        @Override
        public void capture(View host, Rect rect, SnapshotCallback callback) {
            Bitmap destination;
            PixelCopy.Request request;
            try {
                destination = Bitmap.createBitmap(rect.width(), rect.height(), Bitmap.Config.ARGB_8888);
                request = PixelCopy.Request.Builder.ofWindow(host)
                    .setSourceRect(rect)
                    .setDestinationBitmap(destination)
                    .build();
            } catch (IllegalArgumentException | IllegalStateException noSurface) {
                MAIN.post(() -> callback.onSnapshot(null));
                return;
            }
            try {
                PixelCopy.request(request, host.getContext().getMainExecutor(), result ->
                    callback.onSnapshot(result.getStatus() == PixelCopy.SUCCESS ? result.getBitmap() : null));
            } catch (RuntimeException failed) {
                MAIN.post(() -> callback.onSnapshot(null));
            }
        }
    }

    // ---- tests -------------------------------------------------------------------------------

    static void setSnapshotSourceForTest(SnapshotSource source) {
        snapshotSource = source;
    }

    static void resetForTest() {
        try {
            detach();
        } catch (Throwable ignored) { }
        clearSnapshotNow();
        MAIN.removeCallbacks(ENTER);
        MAIN.removeCallbacks(WATCHDOG);
        generation = 0;
        capturing = false;
        resting = false;
        disabled = false;
        captureFailures = 0;
        lastSkip = null;
    }

    static boolean isRestingForTest() {
        return resting;
    }

    static boolean isDisabledForTest() {
        return disabled;
    }
}
