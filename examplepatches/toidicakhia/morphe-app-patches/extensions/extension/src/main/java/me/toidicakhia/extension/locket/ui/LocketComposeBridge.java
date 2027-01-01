/*
 * Copyright (C) 2026 toidicakhia
 * Copyright (C) 2026 RyuuseiAkira
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Java / Android API 27+ / Native Jetpack Compose reflection bridge for Locket 2.6.2-688

package me.toidicakhia.extension.locket.ui;

import android.app.Activity;
import android.app.Application;
import android.graphics.Canvas;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import java.lang.ref.WeakReference;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectConstructor;
import me.toidicakhia.extension.shared.reflect.ReflectField;
import me.toidicakhia.extension.shared.reflect.ReflectMethod;

/**
 * Zero-polling, cached-reflection Jetpack Compose bridge targeting Locket {@code 2.6.2-688}.
 *
 * <p>All obfuscated DEX symbols are verified against {@code base.apk} of Locket {@code 2.6.2-688}
 * and resolved once into an immutable {@link Handles} holder so 120fps {@code drawBehind} /
 * recomposition hot paths perform zero per-frame class or method lookups.</p>
 */
@SuppressWarnings("unused")
public final class LocketComposeBridge {

    private static final String TAG = "LocketComposeBridge";
    private static final int MAX_CACHE_ENTRIES = 64;
    private static final float DEFAULT_VISIBILITY_THRESHOLD = 0.01f;

    /**
     * Hardware-accelerated draw callback invoked inside Compose's {@code Modifier.drawBehind} or
     * {@code Canvas} RenderNode recording pass.
     */
    @FunctionalInterface
    public interface DrawCallback {
        void draw(Canvas nativeCanvas, float widthPx, float heightPx, float density);
    }

    /**
     * Immutable bundle of cached reflection handles resolved once against Locket 2.6.2-688 DEX.
     */
    static final class Handles {
        final Object kotlinUnit;

        // Composer (Lso6;)
        final ReflectMethod composerStartReplaceGroup; // Lso6;->h0(I)V
        final ReflectMethod composerEndGroup; // Lso6;->r(Z)V

        // Snapshot mutable int state (Lc5b;)
        final ReflectConstructor snapshotIntCtor; // Lc5b;-><init>(I)V
        final ReflectMethod snapshotIntGet; // Lc5b;->h()I
        final ReflectMethod snapshotIntSet; // Lc5b;->i(I)V

        // Modifier & BoxScope (Lx4a;, La5a;, Lcq1;, Ldq1;, Leq1;, Ldu;, Leu;)
        final Object modifierCompanion; // Lx4a;->a:Lx4a;
        final Object boxScopeInstance; // Ldq1;->a:Ldq1;
        final Class<?> lp1Class; // Lcq1; (BoxScope)
        final Class<?> np1Class; // Leq1; (BoxWithConstraintsScopeImpl)
        final ReflectMethod lp1Align; // Lcq1;->a(La5a;Leu;)La5a;
        final ReflectMethod mp1Align; // Ldq1;->a(La5a;Leu;)La5a;
        final ReflectMethod mp1MatchParentSize; // Ldq1;->b(La5a;)La5a;
        final ReflectMethod np1Align; // Leq1;->a(La5a;Leu;)La5a;
        final ReflectMethod np1MaxHeight; // Leq1;->c()F
        final ReflectMethod np1MaxWidth; // Leq1;->d()F

        // Alignment singletons (Ldu;)
        final Object alignTopCenter; // Ldu;->c:Lpi1; ( 0, -1)
        final Object alignCenter; // Ldu;->f:Lpi1; ( 0,  0)
        final Object alignBottomStart; // Ldu;->v:Lpi1; (-1,  1)
        final Object alignBottomEnd; // Ldu;->X:Lpi1; ( 1,  1)

        // Padding, Size, Shape, Clip, DrawBehind (Lo0h;, Lpme;, Lupd;, Lkod;, Lzs2;)
        final ReflectMethod padding; // Lo0h;->L(La5a;FFFF)La5a;
        final ReflectMethod sizeWh; // Lpme;->n(La5a;FF)La5a;
        final ReflectMethod sizeSquare; // Lpme;->m(La5a;F)La5a;
        final Object circleShape; // Lupd;->a:Ltpd;
        final ReflectMethod roundedCornerShape; // Lupd;->a(F)Ltpd;
        final ReflectMethod clip; // Lkod;->n(La5a;Lcfe;)La5a;
        final ReflectMethod drawBehind; // Lzs2;->B(La5a;Lkotlin/jvm/functions/Function1;)La5a;

        // Clickable & CombinedClickable (Landroidx/compose/foundation/b;)
        final ReflectMethod clickable; // b;->c(La5a;ZLjava/lang/String;Llad;Function0;I)La5a;
        final ReflectMethod clickableNoIndication; // b;->a(La5a;Lqda;Lq88;ZLjava/lang/String;Llad;Function0;)La5a;
        final ReflectMethod combinedClickable; // b;->d(La5a;Lqda;ZLjava/lang/String;Function0;Function0;Function0;I)La5a;

        // Composables & DrawScope (Lqp1;, Lmq4;, Ldq0;, Lyb2;, Ldx;, Lza4;)
        final ReflectMethod emitBox; // Lqp1;->a(La5a;Lso6;I)V
        final ReflectMethod drawScopeContext; // Lmq4;->B0()Ldq0;
        final ReflectMethod drawContextCanvas; // Ldq0;->B()Lyb2;
        final ReflectMethod drawContextSize; // Ldq0;->L()J (packed widthPx|heightPx; NOT Lxp4.L0 center!)
        final ReflectMethod nativeCanvas; // Ldx;->b(Lyb2;)Landroid/graphics/Canvas;
        final ReflectMethod density; // Lza4;->d()F

        // Animation (Ld60;, Ledh;, Leu4;, Lrve;)
        final ReflectMethod animateFloatAsState; // Ld60;->b(FLr60;FLjava/lang/String;Function1;Lso6;II)Lb60;
        final ReflectMethod tween; // Ledh;->n0(IILnt4;I)Lkzf;
        final Object cubicEaseOut; // Leu4;->b:Lfs3; CubicBezierEasing(0, 0, 0.2, 1)
        final ReflectMethod stateGetValue; // Lrve;->getValue()Ljava/lang/Object;

        // GraphicsLayer draw-phase alpha (Ljf8;, Lk4d;) — optional, falls back to null
        final ReflectMethod graphicsLayer; // Ljf8;->L(La5a;Lkotlin/jvm/functions/Function1;)La5a;
        final ReflectMethod graphicsLayerSetAlpha; // Lk4d;->b(F)V

        Handles(Object kotlinUnit, ReflectMethod composerStartReplaceGroup, ReflectMethod composerEndGroup,
                ReflectConstructor snapshotIntCtor, ReflectMethod snapshotIntGet, ReflectMethod snapshotIntSet, Object modifierCompanion,
                Object boxScopeInstance, Class<?> lp1Class, Class<?> np1Class, ReflectMethod lp1Align, ReflectMethod mp1Align,
                ReflectMethod mp1MatchParentSize, ReflectMethod np1Align, ReflectMethod np1MaxHeight, ReflectMethod np1MaxWidth,
                Object alignTopCenter, Object alignCenter, Object alignBottomStart, Object alignBottomEnd,
                ReflectMethod padding, ReflectMethod sizeWh, ReflectMethod sizeSquare, Object circleShape, ReflectMethod roundedCornerShape,
                ReflectMethod clip, ReflectMethod drawBehind, ReflectMethod clickable, ReflectMethod clickableNoIndication,
                ReflectMethod combinedClickable, ReflectMethod emitBox, ReflectMethod drawScopeContext, ReflectMethod drawContextCanvas,
                ReflectMethod drawContextSize, ReflectMethod nativeCanvas, ReflectMethod density, ReflectMethod animateFloatAsState, ReflectMethod tween,
                Object cubicEaseOut, ReflectMethod stateGetValue, ReflectMethod graphicsLayer, ReflectMethod graphicsLayerSetAlpha) {
            this.kotlinUnit = kotlinUnit;
            this.composerStartReplaceGroup = composerStartReplaceGroup;
            this.composerEndGroup = composerEndGroup;
            this.snapshotIntCtor = snapshotIntCtor;
            this.snapshotIntGet = snapshotIntGet;
            this.snapshotIntSet = snapshotIntSet;
            this.modifierCompanion = modifierCompanion;
            this.boxScopeInstance = boxScopeInstance;
            this.lp1Class = lp1Class;
            this.np1Class = np1Class;
            this.lp1Align = lp1Align;
            this.mp1Align = mp1Align;
            this.mp1MatchParentSize = mp1MatchParentSize;
            this.np1Align = np1Align;
            this.np1MaxHeight = np1MaxHeight;
            this.np1MaxWidth = np1MaxWidth;
            this.alignTopCenter = alignTopCenter;
            this.alignCenter = alignCenter;
            this.alignBottomStart = alignBottomStart;
            this.alignBottomEnd = alignBottomEnd;
            this.padding = padding;
            this.sizeWh = sizeWh;
            this.sizeSquare = sizeSquare;
            this.circleShape = circleShape;
            this.roundedCornerShape = roundedCornerShape;
            this.clip = clip;
            this.drawBehind = drawBehind;
            this.clickable = clickable;
            this.clickableNoIndication = clickableNoIndication;
            this.combinedClickable = combinedClickable;
            this.emitBox = emitBox;
            this.drawScopeContext = drawScopeContext;
            this.drawContextCanvas = drawContextCanvas;
            this.drawContextSize = drawContextSize;
            this.nativeCanvas = nativeCanvas;
            this.density = density;
            this.animateFloatAsState = animateFloatAsState;
            this.tween = tween;
            this.cubicEaseOut = cubicEaseOut;
            this.stateGetValue = stateGetValue;
            this.graphicsLayer = graphicsLayer;
            this.graphicsLayerSetAlpha = graphicsLayerSetAlpha;
        }
    }

    /**
     * Adapter factory creating {@code kotlin.jvm.functions.Function0} / {@code Function1}
     * instances. Production uses {@link KotlinAdapters} (direct implementations, zero Proxy
     * overhead at 120fps); unit tests may substitute a pure-JVM factory when {@code kotlin-stdlib}
     * is absent from the test runtime classpath.
     */
    interface CallbackAdapter {
        Object wrapRunnable(Runnable action, Object unitResult);

        Object wrapDraw(DrawCallback callback, Handles handles);

        default Object wrapGraphicsLayerAlpha(Object floatState, Handles handles) {
            return null;
        }
    }

    /**
     * Package-private hook for posting deferred coalesced tick flushes. Production uses
     * {@link Handler#post(Runnable)} on {@link Looper#getMainLooper()}; pure-JVM unit tests may
     * inject a manual queue dispatcher to verify burst coalescing without an Android Looper.
     */
    interface MainThreadPoster {
        boolean post(Runnable action);
    }

    private static final Object INIT_LOCK = new Object();
    private static volatile CallbackAdapter callbackAdapter;

    private static volatile Handles cachedHandles;
    private static volatile boolean handlesInitAttempted;

    // Activity tracking (zero polling)
    private static volatile WeakReference<Activity> trackedActivityRef;
    private static final AtomicBoolean LIFECYCLE_REGISTERED = new AtomicBoolean(false);
    private static volatile Application.ActivityLifecycleCallbacks registeredCallbacks;

    // Zero-polling split snapshot tick channels (Lc5b) + pure-JVM fallbacks
    private static final TickChannel CAMERA_TICK = new TickChannel("camera");
    private static final TickChannel HISTORY_TICK = new TickChannel("history");
    private static final TickChannel SETTINGS_TICK = new TickChannel("settings");
    private static final TickChannel FRIEND_ROWS_TICK = new TickChannel("friend rows");

    private static final class TickChannel {
        final String name;
        final Object lock = new Object();
        volatile Object state;
        volatile ReflectMethod getMethod;
        volatile ReflectMethod setMethod;
        volatile boolean initAttempted;
        final AtomicInteger fallback = new AtomicInteger(0);
        final AtomicBoolean pendingNotify = new AtomicBoolean(false);
        final Runnable flushRunnable = () -> {
            pendingNotify.set(false);
            incrementLocked();
        };

        TickChannel(String name) {
            this.name = name;
        }

        void ensureInit() {
            if (initAttempted) {
                return;
            }
            synchronized (lock) {
                if (initAttempted) {
                    return;
                }
                try {
                    Handles h = ensureHandles();
                    if (h == null || h.snapshotIntCtor == null) {
                        return;
                    }
                    state = h.snapshotIntCtor.newInstance(0);
                    getMethod = h.snapshotIntGet;
                    setMethod = h.snapshotIntSet;
                } catch (Throwable error) {
                    safeLogWarning("Failed to allocate Lc5b " + name + " snapshot tick state", error);
                } finally {
                    initAttempted = true;
                }
            }
        }

        int observe() {
            ensureInit();
            Object currentState = state;
            ReflectMethod getter = getMethod;
            if (currentState != null && getter != null) {
                try {
                    Object result = getter.invoke(currentState);
                    if (result instanceof Integer) {
                        return (Integer) result;
                    }
                } catch (Throwable error) {
                    safeLogWarning("Failed reading Compose " + name + " tick state", error);
                }
            }
            return fallback.get();
        }

        void notifyChanged() {
            ensureInit();
            scheduleTickIncrement(pendingNotify, flushRunnable, this::incrementLocked);
        }

        void incrementLocked() {
            synchronized (lock) {
                Object currentState = state;
                ReflectMethod getter = getMethod;
                ReflectMethod setter = setMethod;
                if (currentState == null || getter == null || setter == null) {
                    fallback.incrementAndGet();
                    return;
                }
                try {
                    int current = ((Integer) getter.invoke(currentState)).intValue();
                    setter.invoke(currentState, current + 1);
                } catch (Throwable error) {
                    safeLogWarning("Failed updating Compose " + name + " tick state", error);
                }
            }
        }

        void setStateForTest(Object testState) {
            synchronized (lock) {
                if (testState == null) {
                    state = null;
                    getMethod = null;
                    setMethod = null;
                    initAttempted = false;
                    return;
                }
                try {
                    ReflectMethod getter = Reflect.method(testState.getClass(), "h");
                    ReflectMethod setter = Reflect.method(testState.getClass(), "i", int.class);
                    state = testState;
                    getMethod = getter;
                    setMethod = setter;
                    initAttempted = true;
                } catch (Throwable e) {
                    throw new IllegalArgumentException(
                            "Test tick state must declare public int h() and public void i(int)", e);
                }
            }
        }

        void resetForTest() {
            synchronized (lock) {
                state = null;
                getMethod = null;
                setMethod = null;
                initAttempted = false;
            }
            fallback.set(0);
            pendingNotify.set(false);
        }
    }

    private static volatile Handler mainHandler;
    private static volatile MainThreadPoster mainThreadPosterForTest;

    // Small bounded caches to prevent per-recomposition allocations
    private static final ConcurrentHashMap<Integer, Object> ROUNDED_SHAPE_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Integer, Object> TWEEN_CACHE = new ConcurrentHashMap<>();

    private LocketComposeBridge() {}

    // -------------------------------------------------------------------------
    // 1. Activity tracking (zero polling)
    // -------------------------------------------------------------------------

    /**
     * Tracks the active Locket {@link Activity} via a {@link WeakReference} and registers
     * {@link Application.ActivityLifecycleCallbacks} once to keep the resumed activity current
     * and clear the reference when destroyed.
     */
    public static void trackActivity(Activity activity) {
        if (activity == null) {
            return;
        }
        trackedActivityRef = new WeakReference<>(activity);
        registerLifecycleCallbacksOnce(activity);
    }

    /**
     * Returns the currently tracked {@link Activity}, or {@code null} if none is tracked or if
     * it has been garbage collected or destroyed.
     */
    public static Activity getTrackedActivity() {
        WeakReference<Activity> ref = trackedActivityRef;
        if (ref == null) {
            return null;
        }
        Activity activity = ref.get();
        if (activity == null) {
            return null;
        }
        if (isActivityDestroyedSafe(activity)) {
            if (trackedActivityRef == ref) {
                trackedActivityRef = null;
            }
            return null;
        }
        return activity;
    }

    private static void registerLifecycleCallbacksOnce(Activity activity) {
        if (LIFECYCLE_REGISTERED.get()) {
            return;
        }
        Application app;
        try {
            app = activity.getApplication();
        } catch (Throwable ignored) {
            return;
        }
        if (app == null || !LIFECYCLE_REGISTERED.compareAndSet(false, true)) {
            return;
        }
        Application.ActivityLifecycleCallbacks callbacks = new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity a, Bundle savedInstanceState) {
                if (getTrackedActivity() == null) {
                    trackedActivityRef = new WeakReference<>(a);
                }
            }

            @Override
            public void onActivityStarted(Activity a) {
                if (getTrackedActivity() == null) {
                    trackedActivityRef = new WeakReference<>(a);
                }
            }

            @Override
            public void onActivityResumed(Activity a) {
                trackedActivityRef = new WeakReference<>(a);
            }

            @Override
            public void onActivityPaused(Activity a) {}

            @Override
            public void onActivityStopped(Activity a) {}

            @Override
            public void onActivitySaveInstanceState(Activity a, Bundle outState) {}

            @Override
            public void onActivityDestroyed(Activity a) {
                WeakReference<Activity> currentRef = trackedActivityRef;
                if (currentRef != null && currentRef.get() == a) {
                    trackedActivityRef = null;
                }
            }
        };
        try {
            app.registerActivityLifecycleCallbacks(callbacks);
            registeredCallbacks = callbacks;
        } catch (Throwable error) {
            LIFECYCLE_REGISTERED.set(false);
            safeLogWarning("Failed to register ActivityLifecycleCallbacks", error);
        }
    }

    private static boolean isActivityDestroyedSafe(Activity activity) {
        try {
            return activity.isDestroyed();
        } catch (Throwable ignored) {
            // Pure-JVM unit tests use android.jar stubs that throw RuntimeException("Stub!").
            return false;
        }
    }

    // -------------------------------------------------------------------------
    // 2. Zero-polling split Compose state ticks (Camera, History & Settings Lc5b channels)
    // -------------------------------------------------------------------------

    /**
     * Reads the Camera-channel {@code Lc5b} ({@code ParcelableSnapshotMutableIntState}) tick
     * counter so viewfinder Compose scopes ({@code Lxk2.a}) subscribe exclusively to camera-side
     * invalidations without being disturbed by History feed changes.
     */
    public static int observeCameraTick() {
        return CAMERA_TICK.observe();
    }

    /**
     * Reads the History-channel {@code Lc5b} ({@code ParcelableSnapshotMutableIntState}) tick
     * counter so History viewer Compose scopes ({@code Lao7.a}) subscribe exclusively to
     * history-side invalidations without waking Camera viewfinder scopes.
     */
    public static int observeHistoryTick() {
        return HISTORY_TICK.observe();
    }

    /**
     * Reads the Settings-channel {@code Lc5b} ({@code ParcelableSnapshotMutableIntState}) tick
     * counter so Settings row Compose scopes ({@code Liag.c}) subscribe exclusively to
     * settings-privacy invalidations without waking Camera or History scopes.
     */
    public static int observeSettingsTick() {
        return SETTINGS_TICK.observe();
    }

    /** Subscribes the stock friend row to changes in local birthdays. */
    public static void observeFriendRows() {
        FRIEND_ROWS_TICK.observe();
    }

    /** Refreshes friend rows after the local birthday editor saves a change. */
    public static void notifyFriendRowsChanged() {
        FRIEND_ROWS_TICK.notifyChanged();
    }

    /**
     * Schedules a deferred, coalesced increment of the Camera-channel {@code Lc5b} tick on the
     * Android main thread ({@code mainHandler.post}). Never writes {@code Lc5b.i(...)}
     * synchronously on Android so calls from composition or {@code drawBehind} cannot cause
     * re-entrant SnapshotState mutations. Executes synchronously in headless JVM unit tests.
     */
    public static void notifyCameraChanged() {
        CAMERA_TICK.notifyChanged();
    }

    /**
     * Schedules a deferred, coalesced increment of the History-channel {@code Lc5b} tick on the
     * Android main thread ({@code mainHandler.post}). Never writes {@code Lc5b.i(...)}
     * synchronously on Android so calls from composition cannot cause re-entrant SnapshotState
     * mutations. Executes synchronously in headless JVM unit tests.
     */
    public static void notifyHistoryChanged() {
        HISTORY_TICK.notifyChanged();
    }

    /**
     * Schedules a deferred, coalesced increment of the Settings-channel {@code Lc5b} tick on the
     * Android main thread ({@code mainHandler.post}). Never writes {@code Lc5b.i(...)}
     * synchronously on Android so calls from composition cannot cause re-entrant SnapshotState
     * mutations. Executes synchronously in headless JVM unit tests.
     */
    public static void notifySettingsChanged() {
        SETTINGS_TICK.notifyChanged();
    }

    /**
     * Legacy combined notifier invalidating both Camera and History Compose channels via their
     * deferred, coalesced main-thread dispatchers.
     */
    public static void notifyStateChanged() {
        notifyCameraChanged();
        notifyHistoryChanged();
    }

    private static void scheduleTickIncrement(AtomicBoolean pendingFlag,
            Runnable flushRunnable, Runnable directIncrement) {
        MainThreadPoster testPoster = mainThreadPosterForTest;
        if (testPoster != null) {
            if (!pendingFlag.compareAndSet(false, true)) {
                return;
            }
            boolean posted;
            try {
                posted = testPoster.post(flushRunnable);
            } catch (Throwable ignored) {
                posted = false;
            }
            if (!posted) {
                pendingFlag.set(false);
                directIncrement.run();
            }
            return;
        }

        Handler handler = getMainHandlerSafe();
        if (handler != null) {
            if (!pendingFlag.compareAndSet(false, true)) {
                return;
            }
            boolean posted;
            try {
                posted = handler.post(flushRunnable);
            } catch (Throwable ignored) {
                posted = false;
            }
            if (!posted) {
                pendingFlag.set(false);
                directIncrement.run();
            }
            return;
        }

        // Pure-JVM headless unit tests (no Android Looper): increment synchronously.
        directIncrement.run();
    }

    private static Handler getMainHandlerSafe() {
        Handler existing = mainHandler;
        if (existing != null) {
            return existing;
        }
        try {
            Looper main = Looper.getMainLooper();
            if (main == null) {
                return null;
            }
            Handler created = new Handler(main);
            mainHandler = created;
            return created;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Package-private test hook (legacy alias) injecting a {@code Lc5b}-shaped object for the
     * Camera tick channel exposing {@code int h()} and {@code void i(int)}.
     */
    static void setTickStateForTest(Object state) {
        setCameraTickStateForTest(state);
    }

    /**
     * Package-private test hook injecting a {@code Lc5b}-shaped object for the Camera tick channel
     * exposing {@code int h()} and {@code void i(int)}.
     */
    static void setCameraTickStateForTest(Object state) {
        CAMERA_TICK.setStateForTest(state);
    }

    /**
     * Package-private test hook injecting a {@code Lc5b}-shaped object for the History tick channel
     * exposing {@code int h()} and {@code void i(int)}.
     */
    static void setHistoryTickStateForTest(Object state) {
        HISTORY_TICK.setStateForTest(state);
    }

    /**
     * Package-private test hook injecting a {@code Lc5b}-shaped object for the Settings tick
     * channel exposing {@code int h()} and {@code void i(int)}.
     */
    static void setSettingsTickStateForTest(Object state) {
        SETTINGS_TICK.setStateForTest(state);
    }

    /**
     * Package-private test hook installing a custom main-thread poster to verify deferred
     * coalescing in pure-JVM tests.
     */
    static void setMainThreadPosterForTest(MainThreadPoster poster) {
        mainThreadPosterForTest = poster;
    }

    /**
     * Package-private test hook allowing unit tests to inject a custom {@link Handles} bundle.
     */
    static void setHandlesForTest(Handles handles) {
        synchronized (INIT_LOCK) {
            cachedHandles = handles;
            handlesInitAttempted = (handles != null);
        }
    }

    /**
     * Package-private test hook resetting all cached bridge state between unit tests.
     */
    static void resetForTest() {
        synchronized (INIT_LOCK) {
            cachedHandles = null;
            handlesInitAttempted = false;
        }
        CAMERA_TICK.resetForTest();
        HISTORY_TICK.resetForTest();
        SETTINGS_TICK.resetForTest();
        mainHandler = null;
        mainThreadPosterForTest = null;
        trackedActivityRef = null;
        LIFECYCLE_REGISTERED.set(false);
        registeredCallbacks = null;
        callbackAdapter = null;
        ROUNDED_SHAPE_CACHE.clear();
        TWEEN_CACHE.clear();
    }

    static void setCallbackAdapterForTest(CallbackAdapter adapter) {
        callbackAdapter = adapter;
    }

    // -------------------------------------------------------------------------
    // 3. Slot-table safe group helpers
    // -------------------------------------------------------------------------

    /**
     * Returns {@code true} once the one-time cached reflection handles against Locket's Compose
     * runtime have resolved cleanly.
     */
    public static boolean isAvailable() {
        return ensureHandles() != null;
    }

    /**
     * Opens a Compose replace group ({@code Lso6;->h0(I)V}).
     *
     * @return {@code true} if the group was successfully started and MUST be matched with
     * {@link #endGroup(Object)}.
     */
    public static boolean startGroup(Object composer, int key) {
        if (composer == null) {
            return false;
        }
        Handles h = ensureHandles();
        if (h == null || h.composerStartReplaceGroup == null) {
            return false;
        }
        try {
            h.composerStartReplaceGroup.invoke(composer, key);
            return true;
        } catch (Throwable error) {
            safeLogWarning("startGroup(" + key + ") failed", error);
            return false;
        }
    }

    /**
     * Closes a Compose replace group ({@code Lso6;->r(Z)V} with {@code false}).
     */
    public static void endGroup(Object composer) {
        if (composer == null) {
            return;
        }
        Handles h = ensureHandles();
        if (h == null || h.composerEndGroup == null) {
            return;
        }
        try {
            h.composerEndGroup.invoke(composer, Boolean.FALSE);
        } catch (Throwable error) {
            safeLogWarning("endGroup failed", error);
        }
    }

    /**
     * Executes {@code body} inside a balanced Compose replace group. Always invokes
     * {@link #endGroup(Object)} in a {@code finally} block if {@link #startGroup(Object, int)}
     * succeeded, catching and logging any inner {@link Throwable} so Compose's slot table never
     * corrupts.
     */
    public static void composeGroup(Object composer, int key, Runnable body) {
        if (composer == null || body == null) {
            return;
        }
        if (!startGroup(composer, key)) {
            return;
        }
        try {
            body.run();
        } catch (Throwable error) {
            safeLogWarning("composeGroup(" + key + ") body threw", error);
        } finally {
            endGroup(composer);
        }
    }

    // -------------------------------------------------------------------------
    // 4. Cached-reflection Compose builders
    // -------------------------------------------------------------------------

    public static Object modifierCompanion() {
        Handles h = ensureHandles();
        return h != null ? h.modifierCompanion : null;
    }

    /**
     * Applies {@code BoxScope.align(modifier, alignment)}, using {@code Leq1;->a} when
     * {@code boxScopeOrNull} is a {@code BoxWithConstraintsScopeImpl}, {@code Lcq1;->a} for any
     * other {@code BoxScope}, or the {@code Ldq1;->a} singleton when {@code null}.
     */
    public static Object alignInBox(Object boxScopeOrNull, Object modifier, Object alignment) {
        if (modifier == null || alignment == null) {
            return modifier;
        }
        Handles h = ensureHandles();
        if (h == null) {
            return modifier;
        }
        try {
            if (boxScopeOrNull != null) {
                if (h.np1Class != null && h.np1Class.isInstance(boxScopeOrNull) && h.np1Align != null) {
                    return h.np1Align.invoke(boxScopeOrNull, modifier, alignment);
                }
                if (h.lp1Class != null && h.lp1Class.isInstance(boxScopeOrNull) && h.lp1Align != null) {
                    return h.lp1Align.invoke(boxScopeOrNull, modifier, alignment);
                }
            }
            if (h.mp1Align != null && h.boxScopeInstance != null) {
                return h.mp1Align.invoke(h.boxScopeInstance, modifier, alignment);
            }
        } catch (Throwable error) {
            safeLogWarning("alignInBox failed", error);
        }
        return modifier;
    }

    /**
     * Applies {@code BoxScopeInstance.matchParentSize(modifier)} ({@code Ldq1;->b(La5a;)La5a;}).
     */
    public static Object matchParentSize(Object modifier) {
        if (modifier == null) {
            return null;
        }
        Handles h = ensureHandles();
        if (h == null || h.mp1MatchParentSize == null || h.boxScopeInstance == null) {
            return modifier;
        }
        try {
            return h.mp1MatchParentSize.invoke(h.boxScopeInstance, modifier);
        } catch (Throwable error) {
            safeLogWarning("matchParentSize failed", error);
            return modifier;
        }
    }

    public static Object alignmentTopCenter() {
        Handles h = ensureHandles();
        return h != null ? h.alignTopCenter : null;
    }

    public static Object alignmentCenter() {
        Handles h = ensureHandles();
        return h != null ? h.alignCenter : null;
    }

    public static Object alignmentBottomStart() {
        Handles h = ensureHandles();
        return h != null ? h.alignBottomStart : null;
    }

    public static Object alignmentBottomEnd() {
        Handles h = ensureHandles();
        return h != null ? h.alignBottomEnd : null;
    }

    /**
     * Reads {@code BoxWithConstraintsScope.maxWidth} in dp ({@code Leq1;->d()F}).
     */
    public static float boxMaxWidthDp(Object boxWithConstraintsScope) {
        if (boxWithConstraintsScope == null) {
            return 0f;
        }
        Handles h = ensureHandles();
        if (h == null || h.np1MaxWidth == null) {
            return 0f;
        }
        try {
            Object result = h.np1MaxWidth.invoke(boxWithConstraintsScope);
            return result instanceof Number ? ((Number) result).floatValue() : 0f;
        } catch (Throwable error) {
            safeLogWarning("boxMaxWidthDp failed", error);
            return 0f;
        }
    }

    /**
     * Reads {@code BoxWithConstraintsScope.maxHeight} in dp ({@code Leq1;->c()F}).
     */
    public static float boxMaxHeightDp(Object boxWithConstraintsScope) {
        if (boxWithConstraintsScope == null) {
            return 0f;
        }
        Handles h = ensureHandles();
        if (h == null || h.np1MaxHeight == null) {
            return 0f;
        }
        try {
            Object result = h.np1MaxHeight.invoke(boxWithConstraintsScope);
            return result instanceof Number ? ((Number) result).floatValue() : 0f;
        } catch (Throwable error) {
            safeLogWarning("boxMaxHeightDp failed", error);
            return 0f;
        }
    }

    /**
     * Applies {@code Modifier.padding(start, top, end, bottom)} in dp ({@code Lo0h;->L}).
     */
    public static Object padding(Object mod, float startDp, float topDp, float endDp, float bottomDp) {
        if (mod == null) {
            return null;
        }
        Handles h = ensureHandles();
        if (h == null || h.padding == null) {
            return mod;
        }
        try {
            return h.padding.invoke(null, mod, startDp, topDp, endDp, bottomDp);
        } catch (Throwable error) {
            safeLogWarning("padding failed", error);
            return mod;
        }
    }

    /**
     * Applies {@code Modifier.size(widthDp, heightDp)} ({@code Lpme;->m} if square, else
     * {@code Lpme;->n}).
     */
    public static Object size(Object mod, float widthDp, float heightDp) {
        if (mod == null) {
            return null;
        }
        Handles h = ensureHandles();
        if (h == null) {
            return mod;
        }
        try {
            if (Float.compare(widthDp, heightDp) == 0 && h.sizeSquare != null) {
                return h.sizeSquare.invoke(null, mod, widthDp);
            }
            if (h.sizeWh != null) {
                return h.sizeWh.invoke(null, mod, widthDp, heightDp);
            }
        } catch (Throwable error) {
            safeLogWarning("size failed", error);
        }
        return mod;
    }

    /**
     * Applies {@code Modifier.clip(CircleShape)} ({@code Lkod;->n} + {@code Lupd;->a}).
     */
    public static Object clipCircle(Object mod) {
        if (mod == null) {
            return null;
        }
        Handles h = ensureHandles();
        if (h == null || h.clip == null || h.circleShape == null) {
            return mod;
        }
        try {
            return h.clip.invoke(null, mod, h.circleShape);
        } catch (Throwable error) {
            safeLogWarning("clipCircle failed", error);
            return mod;
        }
    }

    /**
     * Applies {@code Modifier.clip(RoundedCornerShape(radiusDp))} ({@code Lkod;->n} +
     * {@code Lupd;->a(F)}).
     */
    public static Object clipRounded(Object mod, float radiusDp) {
        if (mod == null) {
            return null;
        }
        Handles h = ensureHandles();
        if (h == null || h.clip == null) {
            return mod;
        }
        Object shape = getOrCreateRoundedShape(h, radiusDp);
        if (shape == null) {
            return mod;
        }
        try {
            return h.clip.invoke(null, mod, shape);
        } catch (Throwable error) {
            safeLogWarning("clipRounded failed", error);
            return mod;
        }
    }

    /**
     * Applies {@code Modifier.drawBehind(onDraw)} ({@code Lzs2;->B}), wrapping {@code callback}
     * in a cached-handle {@link Function1} that extracts the live hardware {@link Canvas},
     * pixel dimensions ({@code Ldq0;->L()J}), and display density ({@code Lza4;->d()F}) with
     * zero per-frame reflection lookup.
     */
    public static Object drawBehind(Object mod, DrawCallback callback) {
        if (mod == null || callback == null) {
            return mod;
        }
        Handles h = ensureHandles();
        if (h == null || h.drawBehind == null) {
            return mod;
        }
        try {
            return h.drawBehind.invoke(null, mod, adaptDraw(callback, h));
        } catch (Throwable error) {
            safeLogWarning("drawBehind failed", error);
            return mod;
        }
    }

    /**
     * Returns {@code true} when draw-phase {@code Modifier.graphicsLayer { alpha = ... }}
     * ({@code Ljf8;->L} + {@code Lk4d;->b}) and {@code State.getValue()} ({@code Lrve;->getValue})
     * are resolved and ready for zero-recomposition alpha fades.
     */
    public static boolean supportsGraphicsLayerAlpha() {
        Handles h = ensureHandles();
        return h != null && h.graphicsLayer != null && h.graphicsLayerSetAlpha != null && h.stateGetValue != null;
    }

    /**
     * Applies draw-phase {@code Modifier.graphicsLayer { alpha = floatState.value }}
     * ({@code Ljf8;->L} + {@code Lk4d;->b}), reading {@code floatState} only during Compose's
     * RenderNode layer/draw pass so 120Hz animations trigger zero recompositions.
     */
    public static Object graphicsLayerAlpha(Object modifier, Object floatState) {
        if (modifier == null || floatState == null) {
            return modifier;
        }
        Handles h = ensureHandles();
        if (h == null || h.graphicsLayer == null || h.graphicsLayerSetAlpha == null || h.stateGetValue == null) {
            return modifier;
        }
        try {
            Object lambda = adaptGraphicsLayerAlpha(floatState, h);
            if (lambda == null) {
                return modifier;
            }
            return h.graphicsLayer.invoke(null, modifier, lambda);
        } catch (Throwable error) {
            safeLogWarning("graphicsLayerAlpha failed", error);
            return modifier;
        }
    }

    /**
     * Reads a Compose {@code State<Boolean>} via {@code Lrve;->getValue()Ljava/lang/Object;},
     * returning {@code true} strictly when the value is {@link Boolean#TRUE} and {@code false}
     * for {@link Boolean#FALSE}, {@code null}, non-{@link Boolean}, or unavailable handles.
     */
    public static boolean readBooleanState(Object boolState) {
        if (boolState == null) {
            return false;
        }
        Handles h = ensureHandles();
        if (h == null || h.stateGetValue == null) {
            return false;
        }
        try {
            return Boolean.TRUE.equals(h.stateGetValue.invoke(boolState));
        } catch (Throwable error) {
            safeLogWarning("readBooleanState failed", error);
            return false;
        }
    }

    /**
     * Applies {@code Modifier.clickable(enabled, onClickLabel, role = null, onClick)} with
     * Compose's local indication ({@code Landroidx/compose/foundation/b;->c}).
     */
    public static Object clickable(Object mod, String contentDescription, boolean enabled, Runnable onClick) {
        if (mod == null || onClick == null) {
            return mod;
        }
        Handles h = ensureHandles();
        if (h == null || h.clickable == null) {
            return mod;
        }
        try {
            Object action = adaptRunnable(onClick, h.kotlinUnit);
            return h.clickable.invoke(null, mod, enabled, contentDescription, null, action, 0);
        } catch (Throwable error) {
            safeLogWarning("clickable failed", error);
            return mod;
        }
    }

    /**
     * Applies {@code Modifier.clickable(interactionSource = null, indication = null, enabled = true,
     * onClick = onClick)} ({@code Landroidx/compose/foundation/b;->a}) so backdrop dismiss taps
     * never flash a ripple.
     */
    public static Object clickableNoIndication(Object mod, Runnable onClick) {
        if (mod == null || onClick == null) {
            return mod;
        }
        Handles h = ensureHandles();
        if (h == null || h.clickableNoIndication == null) {
            return mod;
        }
        try {
            Object action = adaptRunnable(onClick, h.kotlinUnit);
            return h.clickableNoIndication.invoke(null, mod, null, null, Boolean.TRUE, null, null, action);
        } catch (Throwable error) {
            safeLogWarning("clickableNoIndication failed", error);
            return mod;
        }
    }

    /**
     * Applies {@code Modifier.combinedClickable} supporting enabled state, content description,
     * optional long-press, and click ({@code Landroidx/compose/foundation/b;->d}).
     */
    public static Object combinedClickable(Object mod, String contentDescription, boolean enabled,
            Runnable onLongClick, Runnable onClick) {
        if (mod == null || onClick == null) {
            return mod;
        }
        Handles h = ensureHandles();
        if (h == null || h.combinedClickable == null) {
            return mod;
        }
        try {
            Object longClickFn = onLongClick != null ? adaptRunnable(onLongClick, h.kotlinUnit) : null;
            Object clickFn = adaptRunnable(onClick, h.kotlinUnit);
            return h.combinedClickable.invoke(null, mod, null, enabled, contentDescription, longClickFn, null,
                    clickFn, 0);
        } catch (Throwable error) {
            safeLogWarning("combinedClickable failed", error);
            return mod;
        }
    }

    /**
     * A double tap with no ripple ({@code CombinedClickableElement} with {@code useLocalIndication}
     * off). Scrolling and pinching over it still work, as they do over any clickable.
     */
    public static Object doubleClickable(Object mod, Runnable onDoubleClick) {
        Handles h = mod == null ? null : ensureHandles();
        if (h == null) {
            return mod;
        }
        try {
            Class<?> modifier = h.combinedClickable.getReturnType();
            Class<?> element = Reflect.findClass(
                    "androidx.compose.foundation.CombinedClickableElement",
                    modifier.getClassLoader());
            ReflectConstructor constructor = Reflect.declaredConstructors(element).get(0);
            Object click = adaptRunnable(() -> {}, h.kotlinUnit);
            Object created = constructor.newInstance(null, null, null, null, click, null,
                    adaptRunnable(onDoubleClick, h.kotlinUnit), false, true);
            return Reflect.method(modifier, "H", modifier).invoke(mod, created);
        } catch (Throwable error) {
            safeLogWarning("doubleClickable failed", error);
            return mod;
        }
    }

    /**
     * Emits an empty Compose {@code Box(modifier)} leaf ({@code Lqp1;->a(La5a;Lso6;I)V}).
     */
    public static void emitBox(Object mod, Object composer) {
        if (mod == null || composer == null) {
            return;
        }
        Handles h = ensureHandles();
        if (h == null || h.emitBox == null) {
            return;
        }
        try {
            h.emitBox.invoke(null, mod, composer, 0);
        } catch (Throwable error) {
            safeLogWarning("emitBox failed", error);
        }
    }

    /**
     * Animates a float value inside composition via Compose's {@code animateFloatAsState}
     * ({@code Ld60;->b}) with a cubic ease-out {@code tween} ({@code Ledh;->n0} +
     * {@code Leu4;->b} {@code LinearOutSlowInEasing}) when {@code durationMs > 0}, or returns
     * {@code target} immediately when {@code durationMs <= 0} or Compose is unavailable.
     */
    public static float animateFloat(float target, int durationMs, String label, Object composer) {
        if (durationMs <= 0 || composer == null) {
            return target;
        }
        Handles h = ensureHandles();
        if (h == null || h.animateFloatAsState == null || h.stateGetValue == null) {
            return target;
        }
        try {
            Object tweenSpec = getOrCreateTween(h, durationMs);
            if (tweenSpec == null) {
                return target;
            }
            String safeLabel = label != null ? label : "FloatAnimation";
            Object state = h.animateFloatAsState.invoke(null, target, tweenSpec, DEFAULT_VISIBILITY_THRESHOLD,
                    safeLabel, null, composer, 0, 0);
            if (state == null) {
                return target;
            }
            Object value = h.stateGetValue.invoke(state);
            return value instanceof Number ? ((Number) value).floatValue() : target;
        } catch (Throwable error) {
            safeLogWarning("animateFloat failed", error);
            return target;
        }
    }

    // -------------------------------------------------------------------------
    // 5. Pure-JVM Compose Size long decoding helpers
    // -------------------------------------------------------------------------

    /**
     * Decodes the high 32-bit float (e.g., {@code widthPx} from Compose {@code Size}).
     */
    public static float unpackFloatHigh(long packed) {
        return Float.intBitsToFloat((int) (packed >>> 32));
    }

    /**
     * Decodes the low 32-bit float (e.g., {@code heightPx} from Compose {@code Size}).
     */
    public static float unpackFloatLow(long packed) {
        return Float.intBitsToFloat((int) (packed & 0xFFFFFFFFL));
    }

    // -------------------------------------------------------------------------
    // Internal helpers & one-time reflection resolution
    // -------------------------------------------------------------------------

    private static Object getOrCreateRoundedShape(Handles h, float radiusDp) {
        if (h.roundedCornerShape == null) {
            return null;
        }
        int key = Float.floatToIntBits(radiusDp);
        Object cached = ROUNDED_SHAPE_CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        try {
            Object created = h.roundedCornerShape.invoke(null, radiusDp);
            if (created != null && ROUNDED_SHAPE_CACHE.size() < MAX_CACHE_ENTRIES) {
                ROUNDED_SHAPE_CACHE.putIfAbsent(key, created);
            }
            return created;
        } catch (Throwable error) {
            safeLogWarning("RoundedCornerShape(" + radiusDp + ") failed", error);
            return null;
        }
    }

    private static Object getOrCreateTween(Handles h, int durationMs) {
        if (h.tween == null || h.cubicEaseOut == null) {
            return null;
        }
        Object cached = TWEEN_CACHE.get(durationMs);
        if (cached != null) {
            return cached;
        }
        try {
            Object created = h.tween.invoke(null, durationMs, 0, h.cubicEaseOut, 0);
            if (created != null && TWEEN_CACHE.size() < MAX_CACHE_ENTRIES) {
                TWEEN_CACHE.putIfAbsent(durationMs, created);
            }
            return created;
        } catch (Throwable error) {
            safeLogWarning("tween(" + durationMs + ") failed", error);
            return null;
        }
    }

    private static Handles ensureHandles() {
        Handles h = cachedHandles;
        if (h != null) {
            return h;
        }
        if (handlesInitAttempted) {
            return null;
        }
        synchronized (INIT_LOCK) {
            if (cachedHandles != null) {
                return cachedHandles;
            }
            if (handlesInitAttempted) {
                return null;
            }
            handlesInitAttempted = true;
            try {
                cachedHandles = resolveHandles();
            } catch (Throwable error) {
                safeLogWarning("Compose bridge reflection init unavailable", error);
                cachedHandles = null;
            }
            return cachedHandles;
        }
    }

    private static Handles resolveHandles() throws Exception {
        Object kotlinUnit = resolveKotlinUnit();
        Class<?> fn0Class = Reflect.loadClass("kotlin.jvm.functions.Function0");
        Class<?> fn1Class = Reflect.loadClass("kotlin.jvm.functions.Function1");

        // Composer (Lso6;)
        Class<?> go6Class = Reflect.loadClass("so6");
        ReflectMethod composerStart = Reflect.declaredMethod(go6Class, "h0", int.class);
        ReflectMethod composerEnd = Reflect.declaredMethod(go6Class, "r", boolean.class);

        // SnapshotMutableIntState (Lc5b;)
        Class<?> v3bClass = Reflect.loadClass("c5b");
        ReflectConstructor v3bCtor = Reflect.constructor(v3bClass, int.class);
        ReflectMethod v3bGet = Reflect.declaredMethod(v3bClass, "h");
        ReflectMethod v3bSet = Reflect.declaredMethod(v3bClass, "i", int.class);

        // Modifier & BoxScope (Lx4a;, La5a;, Lcq1;, Ldq1;, Leq1;, Leu;, Ldu;)
        Class<?> u3aClass = Reflect.loadClass("a5a");
        Class<?> r3aClass = Reflect.loadClass("x4a");
        Object modifierCompanion = Reflect.declaredField(r3aClass, "a").get(null);

        Class<?> otClass = Reflect.loadClass("eu");
        Class<?> lp1Class = Reflect.loadClass("cq1");
        Class<?> mp1Class = Reflect.loadClass("dq1");
        Class<?> np1Class = Reflect.loadClass("eq1");
        Object boxScopeInstance = Reflect.declaredField(mp1Class, "a").get(null);
        ReflectMethod lp1Align = Reflect.declaredMethod(lp1Class, "a", u3aClass, otClass);
        ReflectMethod mp1Align = Reflect.declaredMethod(mp1Class, "a", u3aClass, otClass);
        ReflectMethod mp1MatchParentSize = Reflect.declaredMethod(mp1Class, "b", u3aClass);
        ReflectMethod np1Align = Reflect.declaredMethod(np1Class, "a", u3aClass, otClass);
        ReflectMethod np1MaxHeight = Reflect.declaredMethod(np1Class, "c");
        ReflectMethod np1MaxWidth = Reflect.declaredMethod(np1Class, "d");

        Class<?> ntClass = Reflect.loadClass("du");
        Object alignTopCenter = Reflect.declaredField(ntClass, "c").get(null);
        Object alignCenter = Reflect.declaredField(ntClass, "f").get(null);
        Object alignBottomStart = Reflect.declaredField(ntClass, "v").get(null);
        Object alignBottomEnd = Reflect.declaredField(ntClass, "X").get(null);

        // Padding, Size, Shape, Clip, DrawBehind
        Class<?> zxgClass = Reflect.loadClass("o0h");
        ReflectMethod padding = Reflect.declaredMethod(zxgClass, "L", u3aClass, float.class, float.class, float.class, float.class);
        Class<?> zkeClass = Reflect.loadClass("pme");
        ReflectMethod sizeWh = Reflect.declaredMethod(zkeClass, "n", u3aClass, float.class, float.class);
        ReflectMethod sizeSquare = Reflect.declaredMethod(zkeClass, "m", u3aClass, float.class);

        Class<?> hodClass = Reflect.loadClass("upd");
        Object circleShape = Reflect.declaredField(hodClass, "a").get(null);
        ReflectMethod roundedCornerShape = Reflect.declaredMethod(hodClass, "a", float.class);

        Class<?> mdeClass = Reflect.loadClass("cfe");
        Class<?> kodClass = Reflect.loadClass("kod");
        ReflectMethod clip = Reflect.declaredMethod(kodClass, "n", u3aClass, mdeClass);

        Class<?> js2Class = Reflect.loadClass("zs2");
        ReflectMethod drawBehind = Reflect.declaredMethod(js2Class, "B", u3aClass, fn1Class);

        // Clickable & CombinedClickable (Landroidx/compose/foundation/b;)
        Class<?> foundationBClass = Reflect.loadClass("androidx.compose.foundation.b");
        Class<?> kcaClass = Reflect.loadClass("qda");
        Class<?> v78Class = Reflect.loadClass("q88");
        Class<?> z8dClass = Reflect.loadClass("lad");
        ReflectMethod clickable = Reflect.declaredMethod(foundationBClass, "c", u3aClass, boolean.class, String.class, z8dClass,
                fn0Class, int.class);
        ReflectMethod clickableNoIndication = Reflect.declaredMethod(foundationBClass, "a", u3aClass, kcaClass, v78Class,
                boolean.class, String.class, z8dClass, fn0Class);
        ReflectMethod combinedClickable = Reflect.declaredMethod(foundationBClass, "d", u3aClass, kcaClass, boolean.class,
                String.class, fn0Class, fn0Class, fn0Class, int.class);

        // Composables & DrawScope
        Class<?> zo1Class = Reflect.loadClass("qp1");
        ReflectMethod emitBox = Reflect.declaredMethod(zo1Class, "a", u3aClass, go6Class, int.class);

        Class<?> xp4Class = Reflect.loadClass("mq4");
        ReflectMethod drawScopeContext = Reflect.declaredMethod(xp4Class, "B0");

        Class<?> lp0Class = Reflect.loadClass("dq0");
        ReflectMethod drawContextCanvas = Reflect.declaredMethod(lp0Class, "B");
        ReflectMethod drawContextSize = Reflect.declaredMethod(lp0Class, "L");

        Class<?> ib2Class = Reflect.loadClass("yb2");
        Class<?> nwClass = Reflect.loadClass("dx");
        ReflectMethod nativeCanvas = Reflect.declaredMethod(nwClass, "b", ib2Class);

        Class<?> ka4Class = Reflect.loadClass("za4");
        ReflectMethod density = Reflect.declaredMethod(ka4Class, "d");

        // Animation
        Class<?> n50Class = Reflect.loadClass("d60");
        Class<?> r60Class = Reflect.loadClass("j70");
        ReflectMethod animateFloatAsState = Reflect.declaredMethod(n50Class, "b", float.class, r60Class, float.class, String.class,
                fn1Class, go6Class, int.class, int.class);

        Class<?> rahClass = Reflect.loadClass("edh");
        Class<?> nt4Class = Reflect.loadClass("cu4");
        ReflectMethod tween = Reflect.declaredMethod(rahClass, "n0", int.class, int.class, nt4Class, int.class);

        Class<?> pt4Class = Reflect.loadClass("eu4");
        Object cubicEaseOut = Reflect.declaredField(pt4Class, "b").get(null);

        Class<?> yteClass = Reflect.loadClass("rve");
        ReflectMethod stateGetValue = Reflect.declaredMethod(yteClass, "getValue");

        // Optional GraphicsLayer draw-phase alpha (Ljf8;->L, Lk4d;->b)
        ReflectMethod graphicsLayer = null;
        ReflectMethod graphicsLayerSetAlpha = null;
        try {
            Class<?> oe8Class = Reflect.loadClass("jf8");
            ReflectMethod gl = Reflect.declaredMethod(oe8Class, "L", u3aClass, fn1Class);
            Class<?> x2dClass = Reflect.loadClass("k4d");
            ReflectMethod setAlpha = Reflect.declaredMethod(x2dClass, "b", float.class);
            graphicsLayer = gl;
            graphicsLayerSetAlpha = setAlpha;
        } catch (Throwable error) {
            safeLogWarning("Compose graphicsLayer alpha reflection unavailable", error);
        }

        return new Handles(kotlinUnit, composerStart, composerEnd, v3bCtor, v3bGet, v3bSet, modifierCompanion,
                boxScopeInstance, lp1Class, np1Class, lp1Align, mp1Align, mp1MatchParentSize, np1Align, np1MaxHeight,
                np1MaxWidth, alignTopCenter, alignCenter, alignBottomStart, alignBottomEnd, padding, sizeWh, sizeSquare,
                circleShape, roundedCornerShape, clip, drawBehind, clickable, clickableNoIndication, combinedClickable,
                emitBox, drawScopeContext, drawContextCanvas, drawContextSize, nativeCanvas, density,
                animateFloatAsState, tween, cubicEaseOut, stateGetValue, graphicsLayer, graphicsLayerSetAlpha);
    }

    /**
     * Resolves {@code kotlin.Unit} singleton safely. In Locket 2.6.2-688 DEX, R8 renames
     * {@code kotlin.Unit.INSTANCE} to {@code Lkotlin/Unit;->a:Lkotlin/Unit;}, so we must never
     * reference {@code Unit.INSTANCE} directly in bytecode.
     */
    static Object resolveKotlinUnit() {
        try {
            Class<?> unitClass = Reflect.loadClass("kotlin.Unit");
            for (String candidate : new String[] {"a", "INSTANCE"}) {
                try {
                    ReflectField f = Reflect.declaredField(unitClass, candidate);
                    if (f.isStatic() && f.getType() == unitClass) {
                        Object value = f.get(null);
                        if (value != null) {
                            return value;
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
            for (ReflectField f : Reflect.declaredFields(unitClass)) {
                if (f.isStatic() && f.getType() == unitClass) {
                    Object value = f.get(null);
                    if (value != null) {
                        return value;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static void safeLogWarning(String message, Throwable error) {
        try {
            LocketLogger.w(TAG, message, error);
        } catch (Throwable ignored) {
            // Safe in pure-JVM tests where android.util.Log stubs throw.
        }
    }

    private static Object adaptRunnable(Runnable action, Object unitResult) {
        CallbackAdapter adapter = callbackAdapter;
        if (adapter != null) {
            return adapter.wrapRunnable(action, unitResult);
        }
        return KotlinAdapters.wrapRunnable(action, unitResult);
    }

    private static Object adaptDraw(DrawCallback callback, Handles handles) {
        CallbackAdapter adapter = callbackAdapter;
        if (adapter != null) {
            return adapter.wrapDraw(callback, handles);
        }
        return KotlinAdapters.wrapDraw(callback, handles);
    }

    private static Object adaptGraphicsLayerAlpha(Object floatState, Handles handles) {
        CallbackAdapter adapter = callbackAdapter;
        if (adapter != null) {
            return adapter.wrapGraphicsLayerAlpha(floatState, handles);
        }
        return KotlinAdapters.wrapGraphicsLayerAlpha(floatState, handles);
    }

    static Object dispatchRunnable(Runnable action, Object unitResult) {
        try {
            action.run();
        } catch (Throwable error) {
            safeLogWarning("Compose click action threw", error);
            Activity activity = getTrackedActivity();
            if (activity != null) {
                LocketUiKit.toast(activity, LocketStrings.t("locket.action_failed"));
            }
        }
        return unitResult;
    }

    static Object dispatchGraphicsLayerAlpha(Object graphicsLayerScope, Object floatState, Handles handles) {
        if (graphicsLayerScope == null || handles == null || handles.graphicsLayerSetAlpha == null) {
            return handles != null ? handles.kotlinUnit : null;
        }
        float alpha = 1f;
        if (floatState != null && handles.stateGetValue != null) {
            try {
                Object raw = handles.stateGetValue.invoke(floatState);
                if (raw instanceof Number) {
                    float parsed = ((Number) raw).floatValue();
                    if (Float.isFinite(parsed)) {
                        alpha = Math.max(0f, Math.min(1f, parsed));
                    }
                }
            } catch (Throwable error) {
                safeLogWarning("Compose graphicsLayerAlpha state read failed", error);
            }
        }
        try {
            handles.graphicsLayerSetAlpha.invoke(graphicsLayerScope, alpha);
        } catch (Throwable error) {
            safeLogWarning("Compose graphicsLayerAlpha setAlpha failed", error);
        }
        return handles.kotlinUnit;
    }

    static Object dispatchDrawScope(Object drawScope, DrawCallback callback, Handles handles) {
        if (drawScope == null) {
            return handles.kotlinUnit;
        }
        try {
            Object drawContext = handles.drawScopeContext.invoke(drawScope);
            if (drawContext == null) {
                return handles.kotlinUnit;
            }
            Object composeCanvas = handles.drawContextCanvas.invoke(drawContext);
            if (composeCanvas == null) {
                return handles.kotlinUnit;
            }
            Canvas nativeCanvas = (Canvas) handles.nativeCanvas.invoke(null, composeCanvas);
            if (nativeCanvas == null) {
                return handles.kotlinUnit;
            }
            long packedSize = ((Long) handles.drawContextSize.invoke(drawContext)).longValue();
            float widthPx = unpackFloatHigh(packedSize);
            float heightPx = unpackFloatLow(packedSize);
            float density = ((Float) handles.density.invoke(drawScope)).floatValue();
            callback.draw(nativeCanvas, widthPx, heightPx, density);
        } catch (Throwable error) {
            safeLogWarning("Compose drawBehind callback threw", error);
        }
        return handles.kotlinUnit;
    }

    /**
     * Lazily loaded holder isolating {@code kotlin.jvm.functions.*} references from
     * {@link LocketComposeBridge}'s outer bytecode so pure-JVM tests without {@code kotlin-stdlib}
     * on the runtime classpath load cleanly while Android ART gets direct zero-Proxy dispatch.
     */
    private static final class KotlinAdapters {
        private KotlinAdapters() {}

        static Object wrapRunnable(Runnable action, Object unitResult) {
            return new RunnableFunction0(action, unitResult);
        }

        static Object wrapDraw(DrawCallback callback, Handles handles) {
            return new DrawBehindFunction1(callback, handles);
        }

        static Object wrapGraphicsLayerAlpha(Object floatState, Handles handles) {
            return new GraphicsLayerAlphaFunction1(floatState, handles);
        }

        private static final class RunnableFunction0 implements kotlin.jvm.functions.Function0<Object> {
            private final Runnable action;
            private final Object unitResult;

            RunnableFunction0(Runnable action, Object unitResult) {
                this.action = action;
                this.unitResult = unitResult;
            }

            @Override
            public Object invoke() {
                return dispatchRunnable(action, unitResult);
            }
        }

        private static final class DrawBehindFunction1 implements kotlin.jvm.functions.Function1<Object, Object> {
            private final DrawCallback callback;
            private final Handles handles;

            DrawBehindFunction1(DrawCallback callback, Handles handles) {
                this.callback = callback;
                this.handles = handles;
            }

            @Override
            public Object invoke(Object drawScope) {
                return dispatchDrawScope(drawScope, callback, handles);
            }
        }

        private static final class GraphicsLayerAlphaFunction1
                implements kotlin.jvm.functions.Function1<Object, Object> {
            private final Object floatState;
            private final Handles handles;

            GraphicsLayerAlphaFunction1(Object floatState, Handles handles) {
                this.floatState = floatState;
                this.handles = handles;
            }

            @Override
            public Object invoke(Object graphicsLayerScope) {
                return dispatchGraphicsLayerAlpha(graphicsLayerScope, floatState, handles);
            }
        }
    }
}
