package app.template.extension.xswipe;

import android.app.Activity;
import android.app.Application;
import android.content.ComponentCallbacks;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.MotionEvent;
import android.view.PixelCopy;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewGroupOverlay;
import android.view.ViewParent;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.view.animation.AccelerateInterpolator;
import android.widget.ImageView;
import android.view.animation.DecelerateInterpolator;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

/**
 * One-finger vertical swipe in the X video viewer (the video follows the finger):
 *   portrait  + swipe up   -> same action as the fullscreen button (enter landscape)
 *   landscape + swipe down -> same action as the fullscreen button (back to portrait)
 *   portrait  + swipe down -> the video shrinks away quickly and the viewer closes
 * Exception: a long-press hold (finger still for the long-press time) followed by a slide down is
 * left to X (2x speed lock); every normal swipe keeps priority.
 * System bars are hidden while the video is fullscreen in landscape.
 *
 * The gestures only work while the full-screen viewer is on screen (see ViewerRules): not on the
 * tweet / tweet detail screen, where the video is still small and inline.
 *
 * Called from bytecode injected by XPatches.kt. Never throws into the app.
 */
@SuppressWarnings("unused")
public final class SwipeFullscreenPatch {

    private static volatile WeakReference<Object> handlerRef;
    private static volatile Object handlerStrong;
    private static volatile Object fullscreenEvent;
    private static volatile Object closeEvent;
    /** True while X's video viewer is open, from its own handler lifecycle. */
    private static volatile boolean viewerOpen;
    private static volatile long viewerClosedAt;
    /** True only when the swipe patch is applied; it is what maintains viewerOpen. */
    private static volatile boolean viewerTrackingInstalled;
    static boolean isViewerOpen() { return viewerOpen; }
    static boolean isViewerTrackingInstalled() { return viewerTrackingInstalled; }
    private static Method function1Invoke;

    private static WeakReference<Activity> currentActivity = new WeakReference<>(null);
    private static boolean barsHiddenByUs;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static final String TAG = "XSwipe";

    private static void dbg(String msg) {
        try { android.util.Log.d(TAG, msg); } catch (Throwable ignored) { }
    }

    // ---- called from injected smali ----

    /** XApplication.onCreate start. */
    private static Object pipFlow;

    /**
     * One shared always-true StateFlow for the PiP gate. Creating a new flow on every
     * recomposition restarted PiP registration repeatedly and made the PiP window
     * oscillate between portrait and landscape aspect ratios.
     */
    public static Object pipFlow() {
        if (pipFlow == null) {
            try {
                Class<?> factory = Class.forName("kotlinx.coroutines.flow.h3");
                pipFlow = factory.getMethod("c", Object.class).invoke(null, Boolean.TRUE);
            } catch (Throwable t) {
                return null;
            }
        }
        return pipFlow;
    }

    private static Object pipSize;
    private static long pipSizeArea;
    private static long pipSizeAt;
    private static Float pipAspect;
    private static long pipAspectAt;

    /**
     * The PiP source rect is built from the composition size. Once PiP opens, that size
     * becomes the PiP window itself, so the rect feeds back and the window oscillates
     * between portrait and landscape. Keep the first full-size value while it is fresh;
     * a much smaller size is the PiP window talking, not the viewer.
     */
    public static Object pipSize(Object size) {
        if (size == null) return null;
        try {
            long w = ((Number) size.getClass().getMethod("h").invoke(size)).longValue();
            long h = ((Number) size.getClass().getMethod("e").invoke(size)).longValue();
            long area = w * h;
            long now = System.currentTimeMillis();
            if (pipSize == null || now - pipSizeAt > 15000 || area >= pipSizeArea * 0.5) {
                pipSize = size;
                pipSizeArea = area;
                pipSizeAt = now;
            }
            return pipSize;
        } catch (Throwable t) {
            return size;
        }
    }

    public static Float pipAspect(Float aspect) {
        long now = System.currentTimeMillis();
        if (aspect != null && (pipAspect == null || now - pipAspectAt > 15000)) {
            pipAspect = aspect;
            pipAspectAt = now;
        }
        return pipAspect != null && now - pipAspectAt <= 15000 ? pipAspect : aspect;
    }

    public static void install(Application app) {
        viewerTrackingInstalled = true;
        try {
            app.registerActivityLifecycleCallbacks(new Lifecycle());
        } catch (Throwable ignored) {
        }
        try {
            app.registerComponentCallbacks(new ComponentCallbacks() {
                @Override public void onConfigurationChanged(Configuration c) {
                    onOrientationChanged(c.orientation == Configuration.ORIENTATION_LANDSCAPE);
                }
                @Override public void onLowMemory() { }
            });
        } catch (Throwable ignored) {
        }
    }

    /** Constructor of the viewer's event handler lambda (androidx.compose.material3.m3). */
    public static void register(Object handler) {
        handlerStrong = handler;
        handlerRef = new WeakReference<>(handler);
        viewerOpen = true;
        dbg("viewer: handler registered, viewer open");
    }

    /** Every event the viewer's handler receives; close events mark the viewer closed. */
    public static void onViewerEvent(Object handler, Object event) {
        if (handler != handlerStrong || event == null) return;
        String name = event.getClass().getName();
        if (name.endsWith(".q8") || name.endsWith(".s8")) {
            viewerOpen = false;
            viewerClosedAt = android.os.SystemClock.uptimeMillis();
            dbg("viewer: close event " + name + ", viewer closed");
        } else if (!viewerOpen
                && android.os.SystemClock.uptimeMillis() - viewerClosedAt > 1000) {
            viewerOpen = true;
            dbg("viewer: event " + name + ", viewer open");
        }
    }

    /**
     * X 12.53.0: the viewer's handler is one lambda of a merged lambda class. R8 gives each of its
     * lambdas a byte tag, and the viewer's event handler has tag 7. The class constructor calls this
     * for every lambda it builds; only the viewer's one is kept.
     */
    private static final int VIEWER_HANDLER_TAG = 7;

    public static void register(Object handler, int tag) {
        if (tag == VIEWER_HANDLER_TAG) register(handler);
    }

    /** The "orientation toggled" (fullscreen button) event singleton (com.x.video.tab.w8.a). */
    public static void setEvent(Object event) {
        fullscreenEvent = event;
    }

    /** The "close clicked" event singleton (com.x.video.tab.q8.a in X 12.53.0). */
    public static void setCloseEvent(Object event) {
        closeEvent = event;
    }


    // ---- internals ----

    private static boolean toggleFullscreen() {
        return sendViewerEvent(fullscreenEvent);
    }

    private static boolean sendViewerEvent(Object event) {
        try {
            Object handler = handlerRef == null ? null : handlerRef.get();
            if (handler == null || event == null) return false;
            if (function1Invoke == null) {
                function1Invoke = Class.forName("kotlin.jvm.functions.Function1")
                        .getMethod("invoke", Object.class);
            }
            function1Invoke.invoke(handler, event);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private static final class Lifecycle implements Application.ActivityLifecycleCallbacks {
        @Override public void onActivityResumed(Activity a) {
            currentActivity = new WeakReference<>(a);
            wrap(a);
            if (barsHiddenByUs) setBarsHidden(a, true); // the system may have shown them again
        }
        @Override public void onActivityCreated(Activity a, Bundle b) { }
        @Override public void onActivityStarted(Activity a) { }
        @Override public void onActivityPaused(Activity a) { }
        @Override public void onActivityStopped(Activity a) { }
        @Override public void onActivitySaveInstanceState(Activity a, Bundle b) { }
        @Override public void onActivityDestroyed(Activity a) { }
    }

    private static void wrap(Activity activity) {
        try {
            Window w = activity.getWindow();
            Window.Callback cb = w.getCallback();
            if (cb == null) return;
            if (Proxy.isProxyClass(cb.getClass())
                    && Proxy.getInvocationHandler(cb) instanceof Interceptor) return;
            Interceptor i = new Interceptor(activity, cb);
            w.setCallback((Window.Callback) Proxy.newProxyInstance(
                    Window.Callback.class.getClassLoader(),
                    new Class<?>[]{Window.Callback.class}, i));
        } catch (Throwable ignored) {
        }
    }

    // ------------------------------------------------------------------ system bars

    private static void onOrientationChanged(final boolean landscape) {
        MAIN.removeCallbacksAndMessages(BARS_TOKEN);
        if (!landscape) {
            Activity a = currentActivity.get();
            if (a != null && barsHiddenByUs) setBarsHidden(a, false);
            return;
        }
        attemptHideBars(0);
    }

    private static final Object BARS_TOKEN = new Object();

    /** Hide the bars once the viewer's video is on screen in landscape (retries while it lays out). */
    private static void attemptHideBars(final int tries) {
        Runnable r = new Runnable() {
            @Override public void run() {
                try {
                    Activity a = currentActivity.get();
                    if (a == null) return;
                    boolean landscape = a.getResources().getConfiguration().orientation
                            == Configuration.ORIENTATION_LANDSCAPE;
                    if (!landscape) return;
                    boolean viewer = handlerRef != null && handlerRef.get() != null
                            && findViewerSurfaces(a.getWindow().getDecorView()) != null;
                    if (viewer) setBarsHidden(a, true);
                    else if (tries < 6) attemptHideBars(tries + 1);
                } catch (Throwable ignored) {
                }
            }
        };
        android.os.Message m = android.os.Message.obtain(MAIN, r);
        m.obj = BARS_TOKEN;
        MAIN.sendMessageDelayed(m, tries == 0 ? 120 : 250);
    }

    @SuppressWarnings("deprecation")
    private static void setBarsHidden(Activity a, boolean hide) {
        try {
            Window w = a.getWindow();
            if (Build.VERSION.SDK_INT >= 30) {
                WindowInsetsController c = w.getInsetsController();
                if (c == null) return;
                if (hide) {
                    c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                    c.hide(WindowInsets.Type.systemBars());
                } else {
                    c.show(WindowInsets.Type.systemBars());
                }
            } else {
                View d = w.getDecorView();
                if (hide) {
                    d.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
                } else {
                    d.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
                }
            }
            barsHiddenByUs = hide;
        } catch (Throwable ignored) {
        }
    }

    // ------------------------------------------------------------------ haptics

    private static final int H_TICK = 0, H_CLICK = 1, H_HEAVY = 2;

    private static void haptic(Context c, int kind) {
        try {
            if (!SwipeSettings.enabled(SwipeSettings.HAPTIC)) return;
            Vibrator v = (Vibrator) c.getSystemService(Context.VIBRATOR_SERVICE);
            if (v == null || !v.hasVibrator()) return;
            VibrationEffect fx;
            if (Build.VERSION.SDK_INT >= 29) {
                fx = VibrationEffect.createPredefined(kind == H_TICK ? VibrationEffect.EFFECT_TICK
                        : kind == H_CLICK ? VibrationEffect.EFFECT_CLICK
                        : VibrationEffect.EFFECT_HEAVY_CLICK);
            } else {
                fx = VibrationEffect.createOneShot(kind == H_TICK ? 8 : kind == H_CLICK ? 15 : 25,
                        kind == H_TICK ? 40 : kind == H_CLICK ? 110 : 220);
            }
            v.vibrate(fx);
        } catch (Throwable ignored) {
        }
    }

    // ------------------------------------------------------------------ video surfaces

    /** Remembers and restores clipChildren of a surface's ancestors so a moving video is not clipped. */
    private static final class ClipState {
        final ArrayList<ViewGroup> groups = new ArrayList<>();
        final ArrayList<Boolean> old = new ArrayList<>();

        ClipState(View v) {
            ViewParent p = v.getParent();
            while (p instanceof ViewGroup) {
                ViewGroup g = (ViewGroup) p;
                groups.add(g);
                old.add(g.getClipChildren());
                g.setClipChildren(false);
                if (g.getClass().getName().contains("AndroidComposeView")) break;
                p = g.getParent();
            }
        }

        void restore() {
            for (int i = 0; i < groups.size(); i++) {
                try { groups.get(i).setClipChildren(old.get(i)); } catch (Throwable ignored) { }
            }
        }
    }

    /** Every large video surface of the viewer, moved together so no copy stays behind. */
    private static final class Group {
        final ArrayList<View> views = new ArrayList<>();
        final ArrayList<ClipState> clips = new ArrayList<>();
        View primary;

        void set(float ty, float scale, float alpha) {
            for (View v : views) {
                v.setTranslationY(ty);
                v.setScaleX(scale);
                v.setScaleY(scale);
                v.setAlpha(alpha);
            }
        }

        void restoreClips() {
            for (ClipState c : clips) c.restore();
        }

        void animateBack(int ms) {
            for (int i = 0; i < views.size(); i++) {
                final boolean last = i == views.size() - 1;
                views.get(i).animate().translationY(0f).scaleX(1f).scaleY(1f).alpha(1f).setDuration(ms)
                        .setInterpolator(new DecelerateInterpolator())
                        .withEndAction(last ? new Runnable() {
                            @Override public void run() { restoreClips(); }
                        } : null).start();
            }
        }

        void cancelAnimations() {
            for (View v : views) v.animate().cancel();
        }
    }

    /**
     * Quick exit: the viewer closes right away so the timeline shows behind, while a copy of the
     * current video frame shrinks away on top of it. Falls back to shrinking the real video first.
     */
    private static void closeQuickly(final Activity a, final Group g, final float height) {
        haptic(a, H_CLICK);
        try {
            final View s = g.primary;
            final int w = s.getWidth(), h = s.getHeight();
            if (w <= 0 || h <= 0) { closeFallback(a, g, height); return; }

            // Untransformed position of the surface (the drag moved/scaled it).
            final float ty = s.getTranslationY(), sc = s.getScaleX(), al = s.getAlpha();
            g.set(0f, 1f, 1f);
            int[] loc = new int[2];
            s.getLocationInWindow(loc);
            g.set(ty, sc, al);
            final int left = loc[0], top = loc[1];
            final Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);

            final Runnable ok = new Runnable() {
                @Override public void run() { showFrameAndClose(a, g, bmp, left, top, ty, sc, al, height); }
            };
            final Runnable bad = new Runnable() {
                @Override public void run() { closeFallback(a, g, height); }
            };

            if (s instanceof TextureView) {
                ((TextureView) s).getBitmap(bmp);
                ok.run();
            } else if (s instanceof SurfaceView && s.isAttachedToWindow()
                    && ((SurfaceView) s).getHolder().getSurface().isValid()) {
                PixelCopy.request((SurfaceView) s, bmp, new PixelCopy.OnPixelCopyFinishedListener() {
                    @Override public void onPixelCopyFinished(int result) {
                        if (result == PixelCopy.SUCCESS) ok.run(); else bad.run();
                    }
                }, MAIN);
            } else {
                bad.run();
            }
        } catch (Throwable t) {
            closeFallback(a, g, height);
        }
    }

    private static void showFrameAndClose(final Activity a, final Group g, Bitmap bmp, int left, int top,
                                          float ty, float sc, float al, float height) {
        try {
            final ViewGroup decor = (ViewGroup) a.getWindow().getDecorView();
            final ImageView iv = new ImageView(a);
            iv.setImageBitmap(bmp);
            iv.setScaleType(ImageView.ScaleType.FIT_XY);
            ViewGroupOverlay overlay = decor.getOverlay();
            overlay.add(iv);
            iv.layout(left, top, left + bmp.getWidth(), top + bmp.getHeight());
            iv.setTranslationY(ty);
            iv.setScaleX(sc);
            iv.setScaleY(sc);
            iv.setAlpha(al);

            // The real video goes away with the viewer; the frame takes over.
            g.set(0f, 1f, 0f);

            closeViewer(a);   // close the viewer now: the timeline appears behind the frame

            iv.animate().translationY(ty + height * 0.05f).scaleX(0f).scaleY(0f).alpha(0f)
                    .setDuration(170).setInterpolator(new AccelerateInterpolator())
                    .withEndAction(new Runnable() {
                        @Override public void run() {
                            haptic(a, H_HEAVY);
                            try { decor.getOverlay().remove(iv); } catch (Throwable ignored) { }
                        }
                    }).start();

            MAIN.postDelayed(new Runnable() {
                @Override public void run() {
                    g.set(0f, 1f, 1f);
                    g.restoreClips();
                }
            }, 700);
        } catch (Throwable t) {
            closeFallback(a, g, height);
        }
    }

    /**
     * Closes the viewer with Back, then verifies. When X's controls were hidden, the first Back
     * only brings the controls back and the viewer stays open, so a second Back is needed. Guessing
     * that from the pixels below the video proved unreliable for square and wider videos (caption
     * and actions stay lit there even with the controls hidden, so the throw came back), and a
     * tall video fills that area anyway. So always check: if a viewer surface is still on screen
     * after the first Back, press Back once more. If the viewer really closed, no full-width
     * centred surface remains (an inline video in the timeline does not pass ViewerRules).
     */
    private static void closeViewer(final Activity a) {
        // X's own close event first: the viewer handler turns CloseClicked into
        // FeedDismissed(Back) plus its close callback, so the viewer closes directly whether
        // the overlay is shown or hidden. No Back press, no waiting, and no second Back that
        // could leak into the timeline and exit the app. Back below is only a fallback for
        // when the handler or event was not captured.
        if (sendViewerEvent(closeEvent)) {
            dbg("close: sent CloseClicked event");
            return;
        }
        dbg("close: no close event captured, falling back to Back");
        final long start = android.os.SystemClock.uptimeMillis();
        try { a.onBackPressed(); } catch (Throwable ignored) { }
        // Poll from 70 ms, but only decide at 350 ms. Deciding at 160 ms (v1.6.3) was too
        // early: X's exit animation still holds the viewer surface then, so a normal close was
        // mistaken for "overlay was hidden" and the second Back exited the app. 350 ms is the
        // timing that was safe before. Each poll is logged so the exact moment the surface
        // disappears on a real close can be read from the log and the decision moved earlier
        // on evidence instead of a guess.
        MAIN.postDelayed(new Runnable() {
            @Override public void run() {
                try {
                    long elapsed = android.os.SystemClock.uptimeMillis() - start;
                    Group g = a.isFinishing() ? null
                            : findViewerSurfaces(a.getWindow().getDecorView());
                    dbg("close poll " + elapsed + " ms present=" + (g != null)
                            + (g == null ? "" : " alpha=" + g.primary.getAlpha()
                            + " shown=" + g.primary.isShown()
                            + " attached=" + g.primary.isAttachedToWindow()));
                    if (g == null) {
                        dbg("close: viewer gone after Back (" + elapsed + " ms)");
                        return;
                    }
                    if (elapsed >= 350) {
                        dbg("close: viewer still open after Back (" + elapsed
                                + " ms, overlay was hidden), pressing Back again");
                        a.onBackPressed();
                        return;
                    }
                    MAIN.postDelayed(this, 30);
                } catch (Throwable ignored) { }
            }
        }, 70);
    }

    /** Fallback when no frame could be captured: shrink the real video, then close. */
    private static void closeFallback(final Activity a, final Group g, float height) {
        for (int i = 0; i < g.views.size(); i++) {
            final boolean last = i == g.views.size() - 1;
            View v = g.views.get(i);
            v.animate().translationY(v.getTranslationY() + height * 0.05f)
                    .scaleX(0f).scaleY(0f).alpha(0f).setDuration(170)
                    .setInterpolator(new AccelerateInterpolator())
                    .withEndAction(last ? new Runnable() {
                        @Override public void run() {
                            g.set(0f, 1f, 0f);
                            closeViewer(a);
                            haptic(a, H_HEAVY);
                            MAIN.postDelayed(new Runnable() {
                                @Override public void run() {
                                    g.set(0f, 1f, 1f);
                                    g.restoreClips();
                                }
                            }, 700);
                        }
                    } : null).start();
        }
    }

    // ------------------------------------------------------------------ popup / menu guard

    /**
     * True while a popup or dialog window (for example the viewer's three-dot menu) is shown above
     * the activity: the activity window has lost focus, or an extra window of the app is on screen.
     * The swipe gestures stay off then, so a swipe next to the menu only dismisses it.
     */
    private static boolean overlayShowing(Activity a) {
        try {
            if (!a.hasWindowFocus()) {
                dbg("overlay: activity window has no focus");
                return true;
            }
        } catch (Throwable ignored) { }
        try {
            View decor = a.getWindow().getDecorView();
            Object wmg = Class.forName("android.view.WindowManagerGlobal")
                    .getMethod("getInstance").invoke(null);
            Field f = wmg.getClass().getDeclaredField("mViews");
            f.setAccessible(true);
            Object roots = f.get(wmg);
            View[] views;
            if (roots instanceof List) views = ((List<?>) roots).toArray(new View[0]);
            else if (roots instanceof View[]) views = (View[]) roots;
            else return false;
            for (View v : views) {
                if (v == null || v == decor || !v.isAttachedToWindow()
                        || v.getVisibility() != View.VISIBLE
                        || v.getWindowVisibility() != View.VISIBLE
                        || v.getWidth() <= 0 || v.getHeight() <= 0) continue;
                if (!(v.getLayoutParams() instanceof WindowManager.LayoutParams)) continue;
                int t = ((WindowManager.LayoutParams) v.getLayoutParams()).type;
                if (t == WindowManager.LayoutParams.TYPE_APPLICATION
                        || (t >= WindowManager.LayoutParams.FIRST_SUB_WINDOW
                        && t <= WindowManager.LayoutParams.LAST_SUB_WINDOW)) {
                    dbg("overlay: extra window " + v.getClass().getName() + " type=" + t);
                    return true;
                }
            }
        } catch (Throwable ignored) { }
        return false;
    }

    // ------------------------------------------------------------------ touch handling

    private static final int NONE = 0, ENTER = 1, EXIT = 2, DISMISS = 3;

    private static final class Interceptor implements InvocationHandler {
        private final WeakReference<Activity> activity;
        private final Window.Callback original;

        private float downX, downY;
        private boolean tracking;
        private boolean dragging;
        private int mode = NONE;
        private Group group;
        private float height, need;
        private int tickStep;
        private boolean thresholdFelt;
        private VelocityTracker vt;
        private long downTime, lastUpTime;
        private float lastUpX, lastUpY;
        private boolean doubleTapGesture;
        private long zoomGuardUntil;   // after a double-tap zoom, leave swipes to X for a while
        private boolean canToggle;
        private long firstMoveTime;   // when the finger first left the touch slop (0 = not yet)
        private int gestureId;
        private volatile int menuProbe;   // 0 = unknown yet, 1 = menu sheet open, 2 = no menu

        Interceptor(Activity a, Window.Callback original) {
            this.activity = new WeakReference<>(a);
            this.original = original;
        }

        @Override
        public Object invoke(Object proxy, Method m, Object[] args) throws Throwable {
            if ("dispatchTouchEvent".equals(m.getName()) && args != null && args.length == 1
                    && args[0] instanceof MotionEvent && SwipeSettings.enabled(SwipeSettings.SWIPE)) {
                try {
                    if (onTouch((MotionEvent) args[0])) return Boolean.TRUE;
                } catch (Throwable t) {
                    abort();
                }
            }
            try {
                return m.invoke(original, args);
            } catch (InvocationTargetException e) {
                throw e.getCause() != null ? e.getCause() : e;
            }
        }

        private void abort() {
            try {
                if (group != null) { group.set(0f, 1f, 1f); group.restoreClips(); }
            } catch (Throwable ignored) { }
            cleanup();
        }

        private void cleanup() {
            if (ViewerRules.dragHold) ViewerRules.dragEnded();
            tracking = false;
            dragging = false;
            mode = NONE;
            group = null;
            if (vt != null) { vt.recycle(); vt = null; }
        }

        private boolean onTouch(MotionEvent e) {
            Activity a = activity.get();
            if (a == null) return false;

            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    cleanup();
                    canToggle = handlerRef != null && handlerRef.get() != null && fullscreenEvent != null;
                    if (!canToggle) {
                        dbg("down: no handler (ref=" + (handlerRef != null)
                                + " alive=" + (handlerRef != null && handlerRef.get() != null)
                                + " event=" + (fullscreenEvent != null) + ")");
                    }
                    downX = e.getX();
                    downY = e.getY();
                    downTime = e.getEventTime();
                    firstMoveTime = 0;
                    doubleTapGesture = (downTime - lastUpTime) <= ViewConfiguration.getDoubleTapTimeout()
                            && Math.hypot(downX - lastUpX, downY - lastUpY)
                            <= ViewConfiguration.get(a).getScaledDoubleTapSlop();
                    lastUpTime = 0;
                    if (doubleTapGesture) {
                        dbg("down: treated as double-tap, swipe ignored");
                        zoomGuardUntil = downTime + 4000;
                    }
                    // Outside the viewer there is no swipe to track: skip the popup
                    // reflection check and the PixelCopy menu probe entirely, so a
                    // timeline touch (e.g. the first scroll right after closing a
                    // video) costs nothing. The move handler already refuses to
                    // start a drag while the viewer is closed.
                    boolean menuOpen = viewerOpen && overlayShowing(a);   // popup / dialog open: leave the touch to it
                    if (menuOpen) dbg("down: menu/popup open, swipe ignored");
                    tracking = viewerOpen && !doubleTapGesture && !menuOpen;
                    menuProbe = tracking ? 0 : 2;
                    gestureId++;
                    if (tracking) probeMenu(a);   // the three-dot bottom sheet is drawn inside the window
                    vt = VelocityTracker.obtain();
                    vt.addMovement(e);
                    return false;

                case MotionEvent.ACTION_POINTER_DOWN:
                    // A second finger means pinch zoom, not our swipe: restore the
                    // surface exactly and hand the whole gesture back to X.
                    if (dragging) abort();
                    else cleanup();
                    zoomGuardUntil = e.getEventTime() + 4000;
                    return false;

                case MotionEvent.ACTION_MOVE: {
                    if (vt != null) vt.addMovement(e);
                    if (dragging) {
                        applyDrag(a, e.getY() - downY);
                        return true;
                    }
                    if (!tracking || e.getPointerCount() != 1) return false;

                    View decor = a.getWindow().getDecorView();
                    float dy = e.getY() - downY;
                    float dx = e.getX() - downX;
                    int slop = ViewConfiguration.get(a).getScaledTouchSlop();
                    if (firstMoveTime == 0 && Math.hypot(dx, dy) > slop) {
                        firstMoveTime = e.getEventTime();
                        // Exception to the swipe-down: the finger rested still for a full long-press
                        // before moving = X's "hold, then slide down to lock 2x speed". Leave it to X.
                        // Any swipe that starts moving earlier (the normal throw) keeps priority.
                        if (dy > 0 && firstMoveTime - downTime >= ViewConfiguration.getLongPressTimeout()) {
                            dbg("hold-then-slide: left to X (2x speed lock)");
                            tracking = false;
                            return false;
                        }
                    }
                    if (Math.abs(dy) < slop * 2f || Math.abs(dy) < Math.abs(dx) * 1.5f) return false;
                    if (menuProbe == 1) {
                        dbg("move: menu sheet open, swipe ignored");
                        tracking = false;
                        return false;
                    }
                    if (menuProbe == 0 && e.getEventTime() - downTime < 300) return false;   // wait for the probe

                    boolean landscape = a.getResources().getConfiguration().orientation
                            == Configuration.ORIENTATION_LANDSCAPE;
                    int m;
                    if (!landscape) m = dy < 0 ? ENTER : DISMISS;
                    else m = dy > 0 ? EXIT : NONE;
                    if (m == NONE) { cleanup(); return false; }
                    if (!viewerOpen) {
                        dbg("move: viewer not open, swipe left to X");
                        cleanup();
                        return false;
                    }
                    // Zoom guard blocks only the fullscreen-enter swipe over a zoomed
                    // video; swipe-down dismiss must keep working right after zooming.
                    if (m == ENTER && downTime <= zoomGuardUntil) {
                        dbg("move: zoom guard, enter swipe ignored");
                        cleanup();
                        return false;
                    }
                    if (handlerRef == null || handlerRef.get() == null) {
                        // the video viewer was never opened in this session: this is not the viewer
                        cleanup();
                        return false;
                    }
                    if (m != DISMISS && !canToggle) {
                        dbg("move: fullscreen swipe ignored, no handler");
                        cleanup();
                        return false;
                    }

                    Group g = findViewerSurfaces(decor);
                    if (g == null) {
                        dbg("move: no viewer video surface (decor " + decor.getWidth() + "x" + decor.getHeight() + ")");
                        ViewerRules.dump(decor, decor.getWidth(), decor.getHeight(), new int[]{4000});
                        cleanup();
                        return false;
                    }
                    // In landscape without true fullscreen (post UI still around the
                    // video), a downward swipe is X's own scrolling, not our exit swipe.
                    if (m == EXIT && g.primary.getHeight() < decor.getHeight() * 0.9f) {
                        dbg("move: landscape but not fullscreen, scroll left to X");
                        cleanup();
                        return false;
                    }
                    dbg("drag start mode=" + m + " surface=" + g.primary.getClass().getSimpleName()
                            + " " + g.primary.getWidth() + "x" + g.primary.getHeight());
                    mode = m;
                    group = g;
                    height = Math.max(1f, decor.getHeight());
                    need = height * (mode == DISMISS ? 0.12f : 0.10f);
                    tickStep = 0;
                    thresholdFelt = false;
                    tracking = false;
                    dragging = true;
                    g.cancelAnimations();
                    for (View v : g.views) g.clips.add(new ClipState(v));

                    // Stop whatever was scrolling/dragging underneath.
                    MotionEvent cancel = MotionEvent.obtain(e);
                    cancel.setAction(MotionEvent.ACTION_CANCEL);
                    try { original.dispatchTouchEvent(cancel); } finally { cancel.recycle(); }

                    applyDrag(a, dy);
                    return true;
                }

                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL: {
                    if (!dragging) {
                        if (e.getActionMasked() == MotionEvent.ACTION_UP && !doubleTapGesture
                                && e.getEventTime() - downTime <= ViewConfiguration.getTapTimeout()
                                && Math.hypot(e.getX() - downX, e.getY() - downY)
                                <= ViewConfiguration.get(a).getScaledTouchSlop()) {
                            lastUpTime = e.getEventTime();
                            lastUpX = e.getX();
                            lastUpY = e.getY();
                        }
                        cleanup();
                        return false;
                    }
                    boolean canceled = e.getActionMasked() == MotionEvent.ACTION_CANCEL;
                    float vy = 0f;
                    if (vt != null) {
                        vt.addMovement(e);
                        vt.computeCurrentVelocity(1000);
                        vy = vt.getYVelocity();
                    }
                    finishDrag(a, e.getY() - downY, vy, canceled);
                    cleanup();
                    return true;
                }
                default:
                    return dragging;
            }
        }

        /**
         * Looks (asynchronously) at a thin strip on the left edge of the lower screen, left of the menu's
         * rows. Open sheet = a lit, uniform strip there; the plain black viewer = black. Portrait only.
         */
        private void probeMenu(Activity a) {
            final int gid = ++gestureId;
            menuProbe = 0;
            try {
                View decor = a.getWindow().getDecorView();
                int w = decor.getWidth(), h = decor.getHeight();
                if (Build.VERSION.SDK_INT < 26 || w <= 0 || h <= w) { menuProbe = 2; return; }
                int x0 = (int) (w * 0.032f), x1 = Math.max(x0 + 2, (int) (w * 0.055f));
                int y0 = (int) (h * 0.85f), y1 = (int) (h * 0.95f);
                final Bitmap bmp = Bitmap.createBitmap(x1 - x0, y1 - y0, Bitmap.Config.ARGB_8888);
                PixelCopy.request(a.getWindow(), new Rect(x0, y0, x1, y1), bmp,
                        new PixelCopy.OnPixelCopyFinishedListener() {
                            @Override public void onPixelCopyFinished(int result) {
                                if (gid != gestureId) return;
                                if (result != PixelCopy.SUCCESS) { menuProbe = 2; return; }
                                int min = 255, max = 0;
                                for (int y = 0; y < bmp.getHeight(); y += 6) {
                                    for (int x = 0; x < bmp.getWidth(); x += 4) {
                                        int c = bmp.getPixel(x, y);
                                        int m = Math.max((c >> 16) & 255, Math.max((c >> 8) & 255, c & 255));
                                        if (m < min) min = m;
                                        if (m > max) max = m;
                                    }
                                }
                                // The sheet's background is a flat dark grey, so the strip is lit AND
                                // uniform. Lit alone also matches the caption/actions area and the
                                // ambient glow below a square or wider video, which blocked the
                                // dismiss swipe on exactly those videos.
                                boolean open = min >= 10 && max - min <= 32;
                                dbg("menu probe: min=" + min + " max=" + max + " open=" + open);
                                menuProbe = open ? 1 : 2;
                            }
                        }, MAIN);
            } catch (Throwable t) {
                menuProbe = 2;
            }
        }

        private void applyDrag(Context c, float dy) {
            if (group == null) return;
            ViewerRules.dragHold = true;
            float dist = mode == ENTER ? Math.max(-dy, 0f) : Math.max(dy, 0f);
            float p = Math.min(1f, dist / (height * 0.25f));
            float move = Math.min(dist * 0.4f, height * 0.12f);

            if (mode == ENTER) group.set(-move, 1f + 0.12f * p, 1f);          // rises and zooms in
            else if (mode == EXIT) group.set(move, 1f - 0.10f * p, 1f);       // sinks and zooms out
            else group.set(Math.min(dist * 0.5f, height * 0.25f), 1f - 0.08f * p, 1f - 0.4f * p);

            // Haptics: ticks on the way, a click when the threshold is reached.
            int step = (int) Math.min(4f, dist / (need / 4f));
            if (step > tickStep) {
                tickStep = step;
                if (step >= 4) { if (!thresholdFelt) { thresholdFelt = true; haptic(c, H_CLICK); } }
                else haptic(c, H_TICK);
            } else if (step < tickStep) {
                tickStep = step;
                if (step < 4) thresholdFelt = false;
            }
        }

        private void finishDrag(Activity a, float dy, float vy, boolean canceled) {
            final Group g = group;
            if (g == null) return;

            boolean passed;
            if (mode == ENTER) passed = !canceled && (-dy >= need || -vy >= 1200f);
            else passed = !canceled && (dy >= need || vy >= 1200f);

            if (mode == DISMISS) {
                dbg("dismiss finish dy=" + (int) dy + " vy=" + (int) vy + " need=" + (int) need
                        + " passed=" + passed + " canceled=" + canceled
                        + " surface=" + g.primary.getWidth() + "x" + g.primary.getHeight());
                if (passed) closeQuickly(a, g, height);
                else g.animateBack(200);
                return;
            }

            if (passed) {
                haptic(a, H_HEAVY);
                if (mode == ENTER) OrientationFollow.beforeEnter(a);   // right side down -> reverse landscape
                toggleFullscreen();
            }
            g.animateBack(passed ? 300 : 200);
        }
    }

    // ------------------------------------------------------------------ finding the video

    /**
     * Collects every large, visible video surface (the viewer can hold more than one, for example
     * when the controls are hidden) and picks the biggest one as the primary.
     */
    private static Group findViewerSurfaces(View decor) {
        int dw = decor.getWidth(), dh = decor.getHeight();
        ArrayList<View> found = new ArrayList<>();
        collect(decor, dw, dh, found, new int[]{4000});
        if (found.isEmpty()) return null;

        View primary = null;
        long best = -1;
        for (View v : found) {
            long area = (long) v.getWidth() * v.getHeight();
            if (area >= best) { best = area; primary = v; }
        }
        if (primary == null) return null;

        Group g = new Group();
        g.primary = primary;
        for (View v : found) {
            if ((long) v.getWidth() * v.getHeight() >= best / 2) g.views.add(v);
        }
        return g;
    }

    private static void collect(View v, int dw, int dh, ArrayList<View> out, int[] budget) {
        if (v == null || budget[0]-- <= 0 || v.getVisibility() != View.VISIBLE) return;
        if (ViewerRules.isViewerSurface(v, dw, dh)) out.add(v);
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) collect(g.getChildAt(i), dw, dh, out, budget);
        }
    }
}
