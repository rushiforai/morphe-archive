package app.bin0culars.extension.reddit;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Application;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.CornerPathEffect;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewGroupOverlay;
import android.view.Window;
import android.view.animation.LinearInterpolator;
import app.bin0culars.extension.reddit.settings.BinocularsMods;
import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import kotlin.jvm.functions.Function1;

public final class DoubleTapUpvotePatch {

    private static final String SETTING_KEY = "double_tap_upvote";
    private static final int MAX_SCORE_BARS = 200;
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final Map<String, Object> SCORE_BARS = new LinkedHashMap<>(256, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, Object> eldest) {
            return size() > MAX_SCORE_BARS;
        }
    };

    private static volatile WeakReference<Activity> currentActivityRef;
    private static volatile boolean lifecycleRegistered, initDone, initOk;

    private static Field fLinkId, fIdentifier, fUniqueId, fPromoted, fVoteDir;
    private static final List<TapEvent> TAP_EVENTS = new ArrayList<>();
    private static final List<Field> BOUNDS_RECT_FIELDS = new ArrayList<>();
    private static Constructor<?> cOnVoteClicked;
    private static Object voteButtonDirectionUp, voteDirectionNone;

    private static final Map<Window, Boolean> WRAPPED_WINDOWS = new WeakHashMap<>();

    private static String pendingLinkId;
    private static Function1<Object, Object> pendingOrig;
    private static Object pendingEvent;
    private static RectF pendingRect;
    private static long pendingTapTime;
    private static boolean downValid;
    private static float downX, downY;
    private static String swallowLinkId;
    private static long swallowUntil;
    private static ValueAnimator activeAnimator;

    private static final Runnable PENDING_RUNNABLE = () -> {
        Function1<Object, Object> orig = pendingOrig;
        Object event = pendingEvent;
        clearPending();
        if (orig != null && event != null) orig.invoke(event);
    };

    private DoubleTapUpvotePatch() {}
    private static String resolvedNames() { return ""; }

    public static void onActivityResumed(Activity activity) {
        if (activity == null || !BinocularsMods.isEnabled(SETTING_KEY)) return;
        currentActivityRef = new WeakReference<>(activity);
        installWindowCallback(activity);
        if (lifecycleRegistered) return;
        Application app = activity.getApplication();
        if (app == null) return;
        lifecycleRegistered = true;
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityResumed(Activity a) {
                currentActivityRef = new WeakReference<>(a);
                installWindowCallback(a);
            }
            @Override public void onActivityPaused(Activity a) {
                WeakReference<Activity> ref = currentActivityRef;
                if (ref != null && ref.get() == a) currentActivityRef = null;
                if (activeAnimator != null) activeAnimator.cancel();
            }
            @Override public void onActivityCreated(Activity a, Bundle b) {}
            @Override public void onActivityStarted(Activity a) {}
            @Override public void onActivityStopped(Activity a) {}
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
            @Override public void onActivityDestroyed(Activity a) {}
        });
    }

    public static void registerScoreBar(Object bar) {
        if (bar == null || !BinocularsMods.isEnabled(SETTING_KEY)) return;
        try {
            if (!ensureInit()) return;
            Object id = fLinkId.get(bar);
            if (id instanceof String) {
                synchronized (SCORE_BARS) { SCORE_BARS.put((String) id, bar); }
            }
        } catch (Throwable ignored) {}
    }

    @SuppressWarnings("unchecked")
    public static Function1<?, ?> wrapFeedSink(Function1<?, ?> orig) {
        if (orig == null || orig instanceof FeedSinkWrapper) return orig;
        try {
            if (!BinocularsMods.isEnabled(SETTING_KEY) || !ensureInit()) return orig;
            return new FeedSinkWrapper((Function1<Object, Object>) orig);
        } catch (Throwable ignored) {
            return orig;
        }
    }

    private static synchronized boolean ensureInit() {
        if (initDone) return initOk;
        initDone = true;
        try {
            String[] p = resolvedNames().split(",", -1);
            if (p.length < 14) return false;
            Class<?> scoreBarClass = Class.forName(p[0]);
            fLinkId = field(scoreBarClass, p[1]);
            fIdentifier = field(scoreBarClass, p[2]);
            fUniqueId = field(scoreBarClass, p[3]);
            fPromoted = field(scoreBarClass, p[4]);
            fVoteDir = field(scoreBarClass, p[5]);
            TAP_EVENTS.clear();
            TapEvent linkEvent = loadTapEvent("com.reddit.feeds.ui.events.OnClickLink", p[6], p[8], p[7]);
            if (linkEvent == null) return false;
            TAP_EVENTS.add(linkEvent);
            addOptionalTapEvent("com.reddit.feeds.ui.events.OnClickImage", p[10], p[11]);
            addOptionalTapEvent("com.reddit.feeds.ui.events.OnClickGalleryImage", p[12], p[13]);
            BOUNDS_RECT_FIELDS.clear();
            for (Field f : Class.forName(p[9]).getDeclaredFields()) {
                if (!Modifier.isStatic(f.getModifiers()) && f.getType() == RectF.class) {
                    f.setAccessible(true);
                    BOUNDS_RECT_FIELDS.add(f);
                }
            }
            for (Constructor<?> c : Class.forName("com.reddit.feeds.ui.events.OnVoteClicked").getDeclaredConstructors()) {
                if (c.getParameterTypes().length == 6) { c.setAccessible(true); cOnVoteClicked = c; break; }
            }
            voteButtonDirectionUp = enumByName("com.reddit.ui.compose.ds.VoteButtonDirection", "UP");
            voteDirectionNone = enumByName("com.reddit.domain.model.vote.VoteDirection", "NONE");
            initOk = cOnVoteClicked != null
                    && checkVoteFieldTypes(cOnVoteClicked.getParameterTypes())
                    && voteButtonDirectionUp != null
                    && voteDirectionNone != null;
        } catch (Throwable ignored) {
            initOk = false;
        }
        return initOk;
    }

    private static boolean checkVoteFieldTypes(Class<?>[] params) {
        return params.length == 6
                && params[0].isAssignableFrom(fLinkId.getType())
                && params[1].isAssignableFrom(fIdentifier.getType())
                && params[2].isAssignableFrom(fUniqueId.getType())
                && params[3].isAssignableFrom(fPromoted.getType())
                && params[5].isAssignableFrom(fVoteDir.getType());
    }

    private static void addOptionalTapEvent(String clsName, String linkIdField, String boundsField) {
        if (linkIdField.isEmpty() || boundsField.isEmpty()) return;
        TapEvent ev = loadTapEvent(clsName, linkIdField, boundsField, null);
        if (ev != null) TAP_EVENTS.add(ev);
    }

    private static TapEvent loadTapEvent(String clsName, String linkIdField, String boundsField, String locField) {
        try {
            Class<?> cls = Class.forName(clsName);
            return new TapEvent(cls, field(cls, linkIdField), field(cls, boundsField),
                    locField != null ? field(cls, locField) : null);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Field field(Class<?> cls, String name) throws NoSuchFieldException {
        Field f = cls.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }

    private static Object enumByName(String clsName, String target) throws ClassNotFoundException {
        Object[] constants = Class.forName(clsName).getEnumConstants();
        if (constants == null) return null;
        for (Object c : constants) if (target.equalsIgnoreCase(((Enum<?>) c).name())) return c;
        return null;
    }

    private static final class FeedSinkWrapper implements Function1<Object, Object> {
        private final Function1<Object, Object> orig;
        FeedSinkWrapper(Function1<Object, Object> orig) { this.orig = orig; }

        @Override public Object invoke(Object event) {
            if (event == null) return orig.invoke(null);
            if (!BinocularsMods.isEnabled(SETTING_KEY)) return orig.invoke(event);
            String linkId = extractSupportedLinkId(event);
            if (linkId == null) return orig.invoke(event);
            if (swallowLinkId != null && linkId.equals(swallowLinkId)
                    && SystemClock.uptimeMillis() <= swallowUntil) {
                swallowLinkId = null;
                return null;
            }
            swallowLinkId = null;
            if (pendingLinkId != null && linkId.equals(pendingLinkId)) {
                MAIN_HANDLER.removeCallbacks(PENDING_RUNNABLE);
                clearPending();
                handleDoubleTap(orig, linkId, event);
                return null;
            }
            if (pendingLinkId != null) {
                MAIN_HANDLER.removeCallbacks(PENDING_RUNNABLE);
                PENDING_RUNNABLE.run();
            }
            pendingLinkId = linkId;
            pendingOrig = orig;
            pendingEvent = event;
            pendingRect = extractRect(event);
            pendingTapTime = SystemClock.uptimeMillis();
            downValid = false;
            long timeout = "OnClickGalleryImage".equals(event.getClass().getSimpleName())
                    ? 2L * ViewConfiguration.getDoubleTapTimeout()
                    : ViewConfiguration.getDoubleTapTimeout();
            MAIN_HANDLER.postDelayed(PENDING_RUNNABLE, timeout);
            return null;
        }
    }

    private static void clearPending() {
        pendingLinkId = null;
        pendingOrig = null;
        pendingEvent = null;
        pendingRect = null;
        pendingTapTime = 0L;
        downValid = false;
    }

    private static void installWindowCallback(Activity activity) {
        if (activity == null || !BinocularsMods.isEnabled(SETTING_KEY)) return;
        Window window = activity.getWindow();
        if (window == null) return;
        synchronized (WRAPPED_WINDOWS) {
            if (WRAPPED_WINDOWS.containsKey(window)) return;
            Window.Callback orig = window.getCallback();
            if (orig == null) return;
            if (Proxy.isProxyClass(orig.getClass()) && Proxy.getInvocationHandler(orig) instanceof WindowCallbackHandler) {
                WRAPPED_WINDOWS.put(window, Boolean.TRUE);
                return;
            }
            Window.Callback proxy = (Window.Callback) Proxy.newProxyInstance(
                    Window.Callback.class.getClassLoader(),
                    new Class<?>[]{Window.Callback.class},
                    new WindowCallbackHandler(orig));
            window.setCallback(proxy);
            WRAPPED_WINDOWS.put(window, Boolean.TRUE);
        }
    }

    private static final class WindowCallbackHandler implements InvocationHandler {
        private final Window.Callback orig;
        WindowCallbackHandler(Window.Callback orig) { this.orig = orig; }

        @Override public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            String name = method.getName();
            if ("equals".equals(name) && args != null && args.length == 1) return proxy == args[0];
            if ("hashCode".equals(name) && (args == null || args.length == 0)) return System.identityHashCode(proxy);
            if ("dispatchTouchEvent".equals(name) && args != null && args.length == 1 && args[0] instanceof MotionEvent) {
                try {
                    onWindowTouch((MotionEvent) args[0]);
                } catch (Throwable ignored) {}
            }
            try {
                return method.invoke(orig, args);
            } catch (InvocationTargetException e) {
                throw e.getTargetException();
            }
        }
    }

    @SuppressWarnings("deprecation")
    private static int touchSlop() {
        WeakReference<Activity> ref = currentActivityRef;
        Activity activity = ref != null ? ref.get() : null;
        return activity != null
                ? ViewConfiguration.get(activity).getScaledTouchSlop()
                : ViewConfiguration.getTouchSlop();
    }

    private static void onWindowTouch(MotionEvent ev) {
        if (pendingLinkId == null) return;
        int action = ev.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            if (ev.getPointerCount() == 1) {
                downX = ev.getX();
                downY = ev.getY();
                downValid = true;
            } else {
                downValid = false;
            }
            return;
        }
        if (action == MotionEvent.ACTION_POINTER_DOWN || action == MotionEvent.ACTION_CANCEL) {
            downValid = false;
            return;
        }
        if (action == MotionEvent.ACTION_MOVE && downValid) {
            if (Math.hypot(ev.getX() - downX, ev.getY() - downY) >= touchSlop()) downValid = false;
            return;
        }
        if (action == MotionEvent.ACTION_UP && downValid) {
            downValid = false;
            if (SystemClock.uptimeMillis() - pendingTapTime > ViewConfiguration.getDoubleTapTimeout()) return;
            if (Math.hypot(ev.getX() - downX, ev.getY() - downY) >= touchSlop()) return;
            if (pendingRect != null && !pendingRect.contains(ev.getX(), ev.getY())) return;
            Function1<Object, Object> orig = pendingOrig;
            String linkId = pendingLinkId;
            Object event = pendingEvent;
            if (orig == null || linkId == null || event == null) return;
            MAIN_HANDLER.removeCallbacks(PENDING_RUNNABLE);
            clearPending();
            swallowLinkId = linkId;
            swallowUntil = SystemClock.uptimeMillis() + ViewConfiguration.getDoubleTapTimeout();
            handleDoubleTap(orig, linkId, event);
        }
    }

    private static String extractSupportedLinkId(Object event) {
        try {
            for (TapEvent tap : TAP_EVENTS) {
                if (!tap.cls.isInstance(event)) continue;
                if (tap.clickLoc != null) {
                    Object loc = tap.clickLoc.get(event);
                    if (!(loc instanceof Enum<?>)) return null;
                    String n = ((Enum<?>) loc).name();
                    if (!"MEDIA".equals(n) && !"BACKGROUND".equals(n) && !"TITLE".equals(n) && !"BODY".equals(n)) return null;
                }
                Object id = tap.linkId.get(event);
                return id instanceof String ? (String) id : null;
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static void handleDoubleTap(Function1<Object, Object> orig, String linkId, Object event) {
        Object bar;
        synchronized (SCORE_BARS) { bar = SCORE_BARS.get(linkId); }
        if (bar == null) return;
        try {
            Object cur = fVoteDir.get(bar);
            if (!(cur instanceof Enum<?> && "UP".equalsIgnoreCase(((Enum<?>) cur).name()))) {
                Object ev = cOnVoteClicked.newInstance(fLinkId.get(bar), fIdentifier.get(bar),
                        fUniqueId.get(bar), fPromoted.get(bar), voteButtonDirectionUp,
                        cur != null ? cur : voteDirectionNone);
                orig.invoke(ev);
            }
        } catch (Throwable ignored) {
            return;
        }
        playUpvoteAnimation(event);
    }

    private static void playUpvoteAnimation(Object event) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !ValueAnimator.areAnimatorsEnabled()) return;
        WeakReference<Activity> ref = currentActivityRef;
        Activity activity = ref != null ? ref.get() : null;
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || activity.getWindow() == null) return;
        View decor = activity.getWindow().getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) decor;

        float[] center = resolveCenter(event, group);
        float density = group.getResources().getDisplayMetrics().density;
        int size = Math.round(72f * density);
        UpvoteArrowDrawable drawable = new UpvoteArrowDrawable(density);
        drawable.setBounds(Math.round(center[0]) - size / 2, Math.round(center[1]) - size / 2,
                Math.round(center[0]) + size / 2, Math.round(center[1]) + size / 2);
        if (activeAnimator != null) activeAnimator.cancel();
        ViewGroupOverlay overlay = group.getOverlay();
        overlay.add(drawable);

        ValueAnimator anim = ValueAnimator.ofFloat(0f, 630f);
        anim.setDuration(630L);
        anim.setInterpolator(new LinearInterpolator());
        anim.addUpdateListener(a -> {
            float t = (Float) a.getAnimatedValue(), scale = 1f, alpha = 1f;
            if (t <= 180f) {
                float p = t / 180f;
                alpha = 1f - (1f - p) * (1f - p);
                scale = p <= 0.65f ? 0.6f + 0.5f * (1f - (1f - p / 0.65f) * (1f - p / 0.65f)) : 1.1f - 0.1f * ((p - 0.65f) / 0.35f);
            } else if (t > 430f) {
                float p = (t - 430f) / 200f;
                alpha = 1f - p * p;
            }
            drawable.setProgress(scale, alpha);
        });
        anim.addListener(new AnimatorListenerAdapter() {
            private void remove() {
                try { overlay.remove(drawable); } catch (Throwable ignored) {}
                if (activeAnimator == anim) activeAnimator = null;
            }
            @Override public void onAnimationEnd(Animator a) { remove(); }
            @Override public void onAnimationCancel(Animator a) { remove(); }
        });
        activeAnimator = anim;
        anim.start();
    }

    private static float[] resolveCenter(Object event, ViewGroup group) {
        float cx = group.getWidth() / 2f, cy = group.getHeight() / 2f;
        RectF r = extractRect(event);
        if (r != null) {
            RectF vis = new RectF(r);
            boolean hit = vis.intersect(0f, 0f, group.getWidth(), group.getHeight()) && !vis.isEmpty();
            cx = hit ? vis.centerX() : r.centerX();
            cy = hit ? vis.centerY() : r.centerY();
        }
        return new float[]{cx, cy};
    }

    private static RectF extractRect(Object event) {
        try {
            Object bounds = null;
            for (TapEvent tap : TAP_EVENTS) {
                if (tap.cls.isInstance(event)) { bounds = tap.bounds.get(event); break; }
            }
            if (bounds != null) {
                for (Field f : BOUNDS_RECT_FIELDS) {
                    RectF r = (RectF) f.get(bounds);
                    if (r != null && !r.isEmpty()) return new RectF(r);
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static final class TapEvent {
        final Class<?> cls;
        final Field linkId, bounds, clickLoc;
        TapEvent(Class<?> cls, Field linkId, Field bounds, Field clickLoc) {
            this.cls = cls; this.linkId = linkId; this.bounds = bounds; this.clickLoc = clickLoc;
        }
    }

    private static final class UpvoteArrowDrawable extends Drawable {
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path arrowPath = new Path();
        private float scale = 0.6f;
        private int currentAlpha;

        UpvoteArrowDrawable(float density) {
            fillPaint.setStyle(Paint.Style.FILL);
            fillPaint.setColor(0xFFFF4500);
            fillPaint.setPathEffect(new CornerPathEffect(2f * density));
        }
        void setProgress(float scale, float alpha) {
            this.scale = scale;
            this.currentAlpha = Math.max(0, Math.min(255, Math.round(alpha * 255f)));
            invalidateSelf();
        }
        @Override protected void onBoundsChange(Rect bounds) {
            arrowPath.reset();
            arrowPath.moveTo(12f, 2.5f); arrowPath.lineTo(21.5f, 12.5f); arrowPath.lineTo(15.5f, 12.5f);
            arrowPath.lineTo(15.5f, 21f); arrowPath.lineTo(8.5f, 21f); arrowPath.lineTo(8.5f, 12.5f);
            arrowPath.lineTo(2.5f, 12.5f); arrowPath.close();
            Matrix m = new Matrix();
            m.setScale(bounds.width() / 24f, bounds.height() / 24f);
            m.postTranslate(bounds.left, bounds.top);
            arrowPath.transform(m);
        }
        @Override public void draw(Canvas canvas) {
            if (currentAlpha <= 0) return;
            Rect b = getBounds();
            fillPaint.setAlpha(currentAlpha);
            canvas.save();
            canvas.scale(scale, scale, b.exactCenterX(), b.exactCenterY());
            canvas.drawPath(arrowPath, fillPaint);
            canvas.restore();
        }
        @Override public void setAlpha(int alpha) { currentAlpha = alpha; invalidateSelf(); }
        @Override public void setColorFilter(ColorFilter cf) { fillPaint.setColorFilter(cf); invalidateSelf(); }
        @Override @SuppressWarnings("deprecation") public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
