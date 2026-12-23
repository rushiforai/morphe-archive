/*
 * Copyright (C) 2026 Jellyfinsta / piko <https://github.com/Sayan201/jellyfinsta-morphe>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.extension.instagram.patches.refresh;

import static app.jellyfinsta.extension.instagram.utils.IgStr.str;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BooleanSupplier;

import app.jellyfinsta.extension.instagram.patches.navigation.LiquidGlassDock;
import app.jellyfinsta.extension.instagram.utils.Pref;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.shared.Utils;

/**
 * Guards accidental pull-to-refresh gestures and tab re-taps on Home and Reels:
 * - Home (off by default): pops a Liquid Glass countdown Undo droplet directly above the
 *   bottom-right of the dock (matching the dock's exact AGSL refraction shader, frost, and rim).
 *   Tapping cancels; otherwise the refresh or Home tab re-tap runs when the user's timer expires.
 * - Reels (on by default): pops a Liquid Glass confirmation flyout menu directly above the
 *   bottom dock with a liquid droplet emergence animation and ZERO blur outside the popup/dock.
 */
@SuppressWarnings("unused")
public final class RefreshPullGuard {
    static final String HOME_SOURCE_ID = "main_feed_fragment_pull_to_refresh";

    private static final String FEED_TAB_ID_NAME = "feed_tab";
    private static final String CLIPS_TAB_ID_NAME = "clips_tab";
    private static final String ROOT_CLIPS_LAYOUT_ID_NAME = "root_clips_layout";
    private static final String CLIPS_SWIPE_REFRESH_CLASS = "ClipsSwipeRefreshLayout";
    private static final String UNDO_BUTTON_TAG = "jellyfinsta_home_refresh_undo_button";
    private static final String UNDO_BLOB_TAG = "jellyfinsta_home_refresh_undo_blob";
    private static final String REELS_OVERLAY_TAG = "jellyfinsta_reels_refresh_overlay";
    private static final String REELS_BLOB_TAG = "jellyfinsta_reels_refresh_blob";
    private static final int CARD_CORNER_RADIUS_DP = 28;
    private static final int DOCK_POPUP_GAP_DP = 12;

    @Nullable
    private static volatile Handler cachedMainHandler;
    @Nullable
    private static volatile Looper cachedMainLooper;

    private static Handler mainHandler() {
        Looper looper = Looper.getMainLooper();
        Handler h = cachedMainHandler;
        if (h == null || cachedMainLooper != looper) {
            h = new Handler(looper);
            cachedMainHandler = h;
            cachedMainLooper = looper;
        }
        return h;
    }

    private static int cachedFeedTabId = -1;
    private static int cachedClipsTabId = -1;
    private static int cachedRootClipsLayoutId = -1;

    @Nullable
    private static PendingHomeRefresh pendingHomeRefresh;
    @Nullable
    private static WeakReference<ViewGroup> activeReelsOverlayRef;
    @Nullable
    private static WeakReference<View> activeReelsCardRef;
    @Nullable
    private static ValueAnimator activeReelsSpringAnimator;
    private static boolean dismissingReelsOverlay;

    // Captured real listeners for reliable Reels refresh trigger from tab re-tap popup
    private static final WeakHashMap<View, Object> SWIPE_LISTENERS = new WeakHashMap<>();
    private static final WeakHashMap<View, Method> SWIPE_ON_REFRESH_METHODS = new WeakHashMap<>();
    private static final WeakHashMap<View, Object> REFRESHABLE_LISTENERS = new WeakHashMap<>();

    // Tab re-tap tracking state (single main-thread touch stream)
    private static boolean tabDownWasSelectedReels;
    private static boolean tabDownWasSelectedHome;
    private static boolean tabTouchMoved;
    private static float tabDownRawX;
    private static float tabDownRawY;
    private static WeakReference<View> tabDownViewRef;
    private static boolean dispatchingSynthetic;
    private static boolean bypassingTabGuard;

    // Optional test seam overrides
    @Nullable
    private static TestBridge testBridge;

    interface TestBridge {
        @Nullable
        String getRefreshSourceId(@Nullable View view);

        void invokeRefreshableListener(@Nullable Object listener);

        void invokeSwipeRefreshListener(@Nullable Object listener);
    }

    private static final class PendingHomeRefresh {
        final WeakReference<View> targetViewRef;
        final WeakReference<ViewGroup> hostRef;
        final WeakReference<UndoDropletButton> buttonRef;
        final WeakReference<LiquidBlobMorphView> morphRef;
        final Runnable fireRunnable;
        final @Nullable ValueAnimator countdownAnimator;
        final @Nullable ViewTreeObserver.OnPreDrawListener preDrawListener;
        final float dropTravelPx;
        final int sizePx;
        final int gapPx;
        final int endMarginPx;
        final int dockTopFromBottomPx;
        @Nullable
        ValueAnimator morphAnimator;
        boolean dismissing;

        PendingHomeRefresh(
                View targetView,
                @Nullable ViewGroup host,
                @Nullable UndoDropletButton button,
                @Nullable LiquidBlobMorphView morphView,
                Runnable fireRunnable,
                @Nullable ValueAnimator countdownAnimator,
                @Nullable ViewTreeObserver.OnPreDrawListener preDrawListener,
                float dropTravelPx,
                int sizePx,
                int gapPx,
                int endMarginPx,
                int dockTopFromBottomPx
        ) {
            this.targetViewRef = new WeakReference<>(targetView);
            this.hostRef = new WeakReference<>(host);
            this.buttonRef = new WeakReference<>(button);
            this.morphRef = new WeakReference<>(morphView);
            this.fireRunnable = fireRunnable;
            this.countdownAnimator = countdownAnimator;
            this.preDrawListener = preDrawListener;
            this.dropTravelPx = dropTravelPx;
            this.sizePx = sizePx;
            this.gapPx = gapPx;
            this.endMarginPx = endMarginPx;
            this.dockTopFromBottomPx = dockTopFromBottomPx;
        }
    }

    private RefreshPullGuard() {
    }

    // -------------------------------------------------------------------------
    // Patched bridge methods (replaced at index 0 by RefreshPullGuardPatch.kt)
    // -------------------------------------------------------------------------

    @Nullable
    public static String getRefreshSourceId(@Nullable View view) {
        if (testBridge != null) {
            return testBridge.getRefreshSourceId(view);
        }
        return null;
    }

    public static void invokeRefreshableListener(@Nullable Object listener) {
        if (testBridge != null) {
            testBridge.invokeRefreshableListener(listener);
        }
    }

    public static void invokeSwipeRefreshListener(@Nullable Object listener) {
        if (testBridge != null) {
            testBridge.invokeSwipeRefreshListener(listener);
        }
    }

    /**
     * Records a RefreshableNestedScrollingParent listener at setListener(...) so Reels tab
     * re-tap confirmation can trigger a full feed refresh directly.
     */
    public static void recordRefreshableListener(@Nullable View refreshView, @Nullable Object listener) {
        if (refreshView == null) return;
        try {
            if (listener == null) {
                REFRESHABLE_LISTENERS.remove(refreshView);
            } else {
                REFRESHABLE_LISTENERS.put(refreshView, listener);
            }
        } catch (Throwable t) {
            Logger.printException(() -> "RefreshPullGuard: recordRefreshableListener failed", t);
        }
    }

    /**
     * Wraps a SwipeRefreshLayout OnRefreshListener in a lightweight dynamic Proxy so every
     * refresh trigger (onAnimationEnd, subclass overrides, lambdas) is intercepted and the
     * real unwrapped listener is saved for Reels tab re-tap confirmation.
     */
    @Nullable
    public static Object wrapSwipeRefreshListener(
            @Nullable View refreshView,
            @Nullable Object listener,
            @Nullable Class<?> listenerInterface
    ) {
        if (refreshView == null || listener == null) {
            if (refreshView != null) {
                SWIPE_LISTENERS.remove(refreshView);
                SWIPE_ON_REFRESH_METHODS.remove(refreshView);
            }
            return listener;
        }
        try {
            if (isOurSwipeProxy(listener)) {
                return listener;
            }
            SWIPE_LISTENERS.put(refreshView, listener);
            if (listenerInterface == null || !listenerInterface.isInterface()) {
                return listener;
            }
            Method onRefreshMethod = findZeroArgVoidMethod(listenerInterface);
            if (onRefreshMethod != null) {
                SWIPE_ON_REFRESH_METHODS.put(refreshView, onRefreshMethod);
            }
            ClassLoader loader = listenerInterface.getClassLoader();
            if (loader == null) {
                loader = listener.getClass().getClassLoader();
            }
            return Proxy.newProxyInstance(
                    loader,
                    new Class<?>[]{listenerInterface},
                    new SwipeRefreshProxyHandler(refreshView, listener, onRefreshMethod)
            );
        } catch (Throwable t) {
            Logger.printException(() -> "RefreshPullGuard: wrapSwipeRefreshListener failed", t);
            return listener;
        }
    }

    private static final class SwipeRefreshProxyHandler implements InvocationHandler {
        private final WeakReference<View> viewRef;
        private final Object realListener;
        @Nullable
        private final Method onRefreshMethod;

        SwipeRefreshProxyHandler(View view, Object realListener, @Nullable Method onRefreshMethod) {
            this.viewRef = new WeakReference<>(view);
            this.realListener = realListener;
            this.onRefreshMethod = onRefreshMethod;
        }

        @Override
        @Nullable
        public Object invoke(Object proxy, Method method, @Nullable Object[] args) throws Throwable {
            String name = method.getName();
            int argCount = args == null ? 0 : args.length;
            if (argCount == 0 && "hashCode".equals(name)) {
                return realListener.hashCode();
            }
            if (argCount == 0 && "toString".equals(name)) {
                return realListener.toString();
            }
            if (argCount == 1 && "equals".equals(name)) {
                Object other = unwrapSwipeProxy(args[0]);
                return realListener == other || realListener.equals(other);
            }
            if (argCount == 0 && method.getReturnType() == Void.TYPE) {
                View view = viewRef.get();
                if (view != null && interceptSwipeRefreshPull(view, realListener, onRefreshMethod)) {
                    return null;
                }
            }
            return method.invoke(realListener, args);
        }
    }

    private static boolean isOurSwipeProxy(@Nullable Object obj) {
        if (obj == null) return false;
        try {
            return Proxy.isProxyClass(obj.getClass())
                    && Proxy.getInvocationHandler(obj) instanceof SwipeRefreshProxyHandler;
        } catch (Throwable ignored) {
            return false;
        }
    }

    @Nullable
    private static Object unwrapSwipeProxy(@Nullable Object obj) {
        if (obj == null) return null;
        try {
            if (Proxy.isProxyClass(obj.getClass())) {
                InvocationHandler h = Proxy.getInvocationHandler(obj);
                if (h instanceof SwipeRefreshProxyHandler) {
                    return ((SwipeRefreshProxyHandler) h).realListener;
                }
            }
        } catch (Throwable ignored) {
        }
        return obj;
    }

    @Nullable
    private static Method findZeroArgVoidMethod(Class<?> iface) {
        for (Method m : iface.getMethods()) {
            if (m.getParameterTypes().length == 0 && m.getReturnType() == Void.TYPE) {
                return m;
            }
        }
        return null;
    }

    // -------------------------------------------------------------------------
    // Hook entry points
    // -------------------------------------------------------------------------

    /**
     * Called right before RefreshableNestedScrollingParent invokes its listener.
     * Returns true if the immediate refresh call should be skipped.
     */
    public static boolean interceptRefreshablePull(@Nullable View refreshView, @Nullable Object listener) {
        try {
            if (refreshView == null || listener == null) return false;
            if (!Pref.refreshPullGuard()) return false;

            String sourceId = getRefreshSourceId(refreshView);
            if (isReelsRefresh(refreshView, sourceId)) {
                REFRESHABLE_LISTENERS.put(refreshView, listener);
                if (!Pref.reelsRefreshConfirm()) return false;
                stopSpinnerAsync(refreshView);
                Activity activity = unwrapActivity(refreshView.getContext());
                if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
                    return false;
                }
                showReelsConfirmOverlay(activity, () -> {
                    setRefreshingSafe(refreshView, true);
                    invokeRefreshableListener(listener);
                });
                return true;
            }

            if (isHomeRefresh(sourceId)) {
                if (!Pref.homeRefreshUndo()) return false;
                stopSpinnerAsync(refreshView);
                final WeakReference<View> viewRef = new WeakReference<>(refreshView);
                final WeakReference<Object> listenerRef = new WeakReference<>(listener);
                scheduleHomeUndo(refreshView, () -> {
                    View savedView = viewRef.get();
                    Object savedListener = listenerRef.get();
                    if (savedView != null && savedListener != null && savedView.isAttachedToWindow()) {
                        setRefreshingSafe(savedView, true);
                        invokeRefreshableListener(savedListener);
                    }
                });
                return true;
            }
            return false;
        } catch (Throwable t) {
            Logger.printException(() -> "RefreshPullGuard: interceptRefreshablePull failed", t);
            return false;
        }
    }

    /**
     * Called right before SwipeRefreshLayout's animation listener invokes OnRefreshListener.
     * Returns true if the immediate refresh call should be skipped.
     */
    public static boolean interceptSwipeRefreshPull(@Nullable View refreshView, @Nullable Object listener) {
        return interceptSwipeRefreshPull(refreshView, listener, null);
    }

    private static boolean interceptSwipeRefreshPull(
            @Nullable View refreshView,
            @Nullable Object listener,
            @Nullable Method onRefreshMethod
    ) {
        try {
            if (refreshView == null || listener == null) return false;
            // If this listener is already our proxy, let the proxy's InvocationHandler
            // intercept once with the real unwrapped listener to avoid double-popups.
            if (isOurSwipeProxy(listener)) return false;
            SWIPE_LISTENERS.put(refreshView, listener);
            if (onRefreshMethod != null) {
                SWIPE_ON_REFRESH_METHODS.put(refreshView, onRefreshMethod);
            }
            if (!Pref.refreshPullGuard() || !Pref.reelsRefreshConfirm()) return false;
            if (!isReelsSwipeRefreshView(refreshView)) return false;

            stopSpinnerAsync(refreshView);
            Activity activity = unwrapActivity(refreshView.getContext());
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
                return false;
            }
            final Method savedMethod = onRefreshMethod != null
                    ? onRefreshMethod
                    : SWIPE_ON_REFRESH_METHODS.get(refreshView);
            showReelsConfirmOverlay(activity, () -> {
                setRefreshingSafe(refreshView, true);
                invokeSwipeListenerDirect(listener, savedMethod);
            });
            return true;
        } catch (Throwable t) {
            Logger.printException(() -> "RefreshPullGuard: interceptSwipeRefreshPull failed", t);
            return false;
        }
    }

    private static void invokeSwipeListenerDirect(@NonNull Object realListener, @Nullable Method onRefreshMethod) {
        if (testBridge != null) {
            invokeSwipeRefreshListener(realListener);
            return;
        }
        if (onRefreshMethod != null) {
            try {
                onRefreshMethod.setAccessible(true);
                onRefreshMethod.invoke(realListener);
                return;
            } catch (Throwable t) {
                Logger.printException(() -> "RefreshPullGuard: reflective swipe refresh failed", t);
            }
        }
        invokeSwipeRefreshListener(realListener);
    }

    /**
     * Triggers a full Reels feed refresh matching pull-to-refresh (shows spinner and invokes the
     * active Reels refresh listener). Only falls back to tab re-tap replay if no Reels refresh
     * view/listener has been observed.
     */
    static boolean triggerReelsRefresh(@Nullable Activity activity, @Nullable View fallbackTabView) {
        View bestSwipe = findActiveReelsView(SWIPE_LISTENERS, true);
        if (bestSwipe != null) {
            Object realListener = SWIPE_LISTENERS.get(bestSwipe);
            Method method = SWIPE_ON_REFRESH_METHODS.get(bestSwipe);
            if (realListener != null) {
                setRefreshingSafe(bestSwipe, true);
                invokeSwipeListenerDirect(realListener, method);
                return true;
            }
        }

        View bestRefreshable = findActiveReelsView(REFRESHABLE_LISTENERS, false);
        if (bestRefreshable != null) {
            Object listener = REFRESHABLE_LISTENERS.get(bestRefreshable);
            if (listener != null) {
                setRefreshingSafe(bestRefreshable, true);
                invokeRefreshableListener(listener);
                return true;
            }
        }

        if (fallbackTabView != null && fallbackTabView.isAttachedToWindow()) {
            replayTabTap(fallbackTabView);
        }
        return false;
    }

    @Nullable
    private static View findActiveReelsView(WeakHashMap<View, Object> map, boolean isSwipe) {
        View best = null;
        int bestScore = -1;
        for (Map.Entry<View, Object> entry : map.entrySet()) {
            View v = entry.getKey();
            Object listener = entry.getValue();
            if (v == null || listener == null || !v.isAttachedToWindow()) continue;
            boolean isReels = isSwipe
                    ? isReelsSwipeRefreshView(v)
                    : isReelsRefresh(v, getRefreshSourceId(v));
            if (!isReels) continue;
            int score = 1;
            if (v.isShown()) {
                score += 10;
            }
            if (v.getWidth() > 0 && v.getHeight() > 0) {
                Rect r = new Rect();
                if (v.getGlobalVisibleRect(r) && r.width() > 0 && r.height() > 0) {
                    score += 100;
                }
            }
            if (isInsideRootClipsLayout(v) || containsRootClipsLayout(v)) {
                score += 20;
            }
            if (score > bestScore) {
                bestScore = score;
                best = v;
            }
        }
        return best;
    }

    public static boolean isReelsOverlayActive() {
        ViewGroup overlay = activeReelsOverlayRef != null ? activeReelsOverlayRef.get() : null;
        return overlay != null && overlay.isAttachedToWindow() && overlay.getVisibility() == View.VISIBLE;
    }

    /**
     * Called at the start of the tab item's onTouch(View, MotionEvent).
     * Intercepts re-taps on already-selected Reels or Home tabs when their respective guard is on.
     */
    public static boolean onTabChildTouch(@Nullable View view, @Nullable MotionEvent event) {
        try {
            if (view == null || event == null) return false;
            if (dispatchingSynthetic || bypassingTabGuard) return false;
            if (!Pref.refreshPullGuard()) return false;

            int action = event.getActionMasked();
            switch (action) {
                case MotionEvent.ACTION_DOWN: {
                    tabTouchMoved = false;
                    // Ignore touches on the top pass-through border reserved for the Reels seekbar
                    if (LiquidGlassDock.isTouchInDockTopGuard(view, event)) {
                        clearTabTouchState();
                        return false;
                    }
                    tabDownRawX = event.getRawX();
                    tabDownRawY = event.getRawY();
                    boolean selected = view.isSelected();
                    tabDownWasSelectedReels = selected && Pref.reelsRefreshConfirm() && isReelsTabView(view);
                    tabDownWasSelectedHome = !tabDownWasSelectedReels
                            && selected
                            && Pref.homeRefreshUndo()
                            && isHomeTabView(view);
                    tabDownViewRef = (tabDownWasSelectedReels || tabDownWasSelectedHome)
                            ? new WeakReference<>(view)
                            : null;
                    return false;
                }
                case MotionEvent.ACTION_MOVE: {
                    if ((tabDownWasSelectedReels || tabDownWasSelectedHome) && !tabTouchMoved) {
                        int slop = ViewConfiguration.get(view.getContext()).getScaledTouchSlop();
                        float dx = event.getRawX() - tabDownRawX;
                        float dy = event.getRawY() - tabDownRawY;
                        if (dx * dx + dy * dy > slop * slop) {
                            tabTouchMoved = true;
                        }
                    }
                    return false;
                }
                case MotionEvent.ACTION_CANCEL: {
                    clearTabTouchState();
                    return false;
                }
                case MotionEvent.ACTION_UP: {
                    boolean isReelsMatch = tabDownWasSelectedReels
                            && !tabTouchMoved
                            && tabDownViewRef != null
                            && tabDownViewRef.get() == view
                            && isPointInsideView(view, event.getX(), event.getY())
                            && view.isSelected()
                            && isReelsTabView(view);
                    boolean isHomeMatch = tabDownWasSelectedHome
                            && !tabTouchMoved
                            && tabDownViewRef != null
                            && tabDownViewRef.get() == view
                            && isPointInsideView(view, event.getX(), event.getY())
                            && view.isSelected()
                            && isHomeTabView(view);
                    clearTabTouchState();

                    if (!isReelsMatch && !isHomeMatch) return false;

                    Activity activity = unwrapActivity(view.getContext());
                    if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
                        return false;
                    }

                    sendSyntheticCancel(view, event);
                    final WeakReference<View> viewRef = new WeakReference<>(view);
                    if (isReelsMatch) {
                        showReelsConfirmOverlay(activity, () -> {
                            View target = viewRef.get();
                            triggerReelsRefresh(activity, target);
                        });
                    } else {
                        scheduleHomeUndo(view, () -> {
                            View target = viewRef.get();
                            if (target != null && target.isAttachedToWindow()) {
                                replayTabTap(target);
                            }
                        });
                    }
                    return true;
                }
                default:
                    return false;
            }
        } catch (Throwable t) {
            clearTabTouchState();
            Logger.printException(() -> "RefreshPullGuard: onTabChildTouch failed", t);
            return false;
        }
    }

    // -------------------------------------------------------------------------
    // Home Liquid Glass droplet Undo button (bottom-right above dock)
    // -------------------------------------------------------------------------

    static void scheduleHomeUndo(View triggerView, Runnable onFire) {
        cancelPendingHomeRefresh(false);

        long timeoutMs = getUndoTimeoutMs();
        Activity activity = unwrapActivity(triggerView.getContext());
        ViewGroup host = findOverlayHost(activity, triggerView);
        Context context = host != null ? host.getContext() : triggerView.getContext();
        float density = context.getResources().getDisplayMetrics().density;
        boolean dark = isNightMode(context);

        UndoDropletButton undoButton = null;
        LiquidBlobMorphView morphView = null;
        ValueAnimator countdownAnimator = null;
        ViewTreeObserver.OnPreDrawListener preDrawListener = null;
        int sizePx = Math.round(52f * density);
        int gapPx = Math.round(12f * density);
        float dropTravelPx = gapPx + sizePx * 0.5f;
        int dockTopFromBottom = LiquidGlassDock.getDockTopFromBottomPx(activity);
        int endMarginPx = computeUndoEndMarginPx(activity, host, density);

        int morphW = 0;
        int morphH = 0;
        int padH = dp(context, 30);
        if (host != null) {
            View staleBtn = host.findViewWithTag(UNDO_BUTTON_TAG);
            if (staleBtn != null) {
                host.removeView(staleBtn);
            }
            View staleBlob = host.findViewWithTag(UNDO_BLOB_TAG);
            if (staleBlob != null) {
                host.removeView(staleBlob);
            }

            // Padded non-interactive morph layer anchored right on the capsule top-right edge
            // so concave liquid fillets & soft shadow NEVER clip into a square bounding box!
            int padTop = dp(context, 28);
            int morphRightMargin = Math.max(0, endMarginPx - padH);
            int actualRightPad = endMarginPx - morphRightMargin;
            morphW = sizePx + padH + actualRightPad;
            morphH = gapPx + sizePx + padTop;
            morphView = new LiquidBlobMorphView(activity, context, dark, false);
            morphView.setTag(UNDO_BLOB_TAG);
            morphView.setClickable(false);
            morphView.setFocusable(false);
            morphView.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            FrameLayout.LayoutParams morphLp = new FrameLayout.LayoutParams(
                    morphW,
                    morphH,
                    Gravity.BOTTOM | Gravity.END
            );
            morphLp.bottomMargin = dockTopFromBottom;
            morphLp.rightMargin = morphRightMargin;
            morphLp.setMarginEnd(morphRightMargin);
            host.addView(morphView, morphLp);

            undoButton = new UndoDropletButton(activity, context, dark);
            undoButton.setTag(UNDO_BUTTON_TAG);
            undoButton.setContentDescription(safeStr("jellyfinsta_refresh_undo_desc", "Undo pending refresh"));
            // Strict circular clip + elevation 0 eliminates HWUI rectangular shadow/corner artifacts
            undoButton.setElevation(0f);
            undoButton.setOutlineProvider(ViewOutlineProvider.BACKGROUND);
            undoButton.setClipToOutline(true);

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    sizePx,
                    sizePx,
                    Gravity.BOTTOM | Gravity.END
            );
            lp.bottomMargin = dockTopFromBottom + gapPx;
            lp.rightMargin = endMarginPx;
            lp.setMarginEnd(endMarginPx);
            undoButton.setLayoutParams(lp);
            undoButton.setPivotX(sizePx * 0.5f);
            undoButton.setPivotY(sizePx * 0.5f);
            // Hidden while the unified metaball blob unfolds from the capsule edge; fades in cleanly
            undoButton.setAlpha(0f);

            host.addView(undoButton);

            final UndoDropletButton finalButton = undoButton;
            final LiquidBlobMorphView finalMorph = morphView;
            countdownAnimator = ValueAnimator.ofFloat(1f, 0f);
            countdownAnimator.setDuration(timeoutMs);
            countdownAnimator.setInterpolator(null); // linear countdown ring
            countdownAnimator.addUpdateListener(anim -> finalButton.setProgress((float) anim.getAnimatedValue()));
            countdownAnimator.start();

            preDrawListener = () -> {
                if (finalButton.isAttachedToWindow()) {
                    finalButton.invalidate();
                }
                if (finalMorph.isAttachedToWindow() && finalMorph.getVisibility() == View.VISIBLE) {
                    finalMorph.invalidate();
                }
                return true;
            };
            host.getViewTreeObserver().addOnPreDrawListener(preDrawListener);

            undoButton.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                cancelPendingHomeRefresh(true);
            });
            final UndoDropletButton btnRef = undoButton;
            undoButton.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(@NonNull View v) {
                }

                @Override
                public void onViewDetachedFromWindow(@NonNull View v) {
                    PendingHomeRefresh current = pendingHomeRefresh;
                    if (current != null && !current.dismissing && current.buttonRef.get() == btnRef) {
                        cancelPendingHomeRefresh(false);
                    }
                }
            });
        }

        final Runnable fireRunnable = () -> {
            PendingHomeRefresh current = pendingHomeRefresh;
            if (current == null || current.targetViewRef.get() != triggerView) {
                return;
            }
            pendingHomeRefresh = null;
            dismissUndoUi(current, true);
            onFire.run();
        };

        PendingHomeRefresh pending = new PendingHomeRefresh(
                triggerView,
                host,
                undoButton,
                morphView,
                fireRunnable,
                countdownAnimator,
                preDrawListener,
                dropTravelPx,
                sizePx,
                gapPx,
                endMarginPx,
                dockTopFromBottom
        );
        pendingHomeRefresh = pending;
        if (undoButton != null && morphView != null) {
            animateUndoBlobUnfold(pending, morphView, undoButton, morphW, morphH, padH, sizePx, gapPx, density);
        }
        mainHandler().postDelayed(fireRunnable, timeoutMs);
    }

    public static void cancelPendingHomeRefresh(boolean showToast) {
        PendingHomeRefresh current = pendingHomeRefresh;
        if (current == null) return;
        pendingHomeRefresh = null;
        mainHandler().removeCallbacks(current.fireRunnable);
        dismissUndoUi(current, true);
        if (showToast) {
            try {
                Utils.showToastShort(safeStr("jellyfinsta_refresh_cancelled", "Refresh cancelled"));
            } catch (Throwable ignored) {
            }
        }
    }

    private static void dismissUndoUi(PendingHomeRefresh pending, boolean animate) {
        pending.dismissing = true;
        if (pending.countdownAnimator != null) {
            pending.countdownAnimator.cancel();
        }
        if (pending.morphAnimator != null) {
            pending.morphAnimator.cancel();
            pending.morphAnimator = null;
        }
        ViewGroup host = pending.hostRef.get();
        if (host != null && pending.preDrawListener != null) {
            try {
                host.getViewTreeObserver().removeOnPreDrawListener(pending.preDrawListener);
            } catch (Throwable ignored) {
            }
        }
        UndoDropletButton button = pending.buttonRef.get();
        LiquidBlobMorphView morph = pending.morphRef.get();
        if (host == null) return;

        if (!animate) {
            if (button != null && button.getParent() == host) {
                host.removeView(button);
            }
            if (morph != null && morph.getParent() == host) {
                host.removeView(morph);
            }
            return;
        }

        if (button != null && button.getParent() == host && morph != null && morph.getParent() == host) {
            button.animate().cancel();
            morph.setVisibility(View.VISIBLE);
            morph.setAlpha(1f);
            float density = host.getResources().getDisplayMetrics().density;
            animateUndoBlobAbsorb(pending, morph, button, pending.sizePx, pending.gapPx, density, () -> {
                if (button.getParent() == host) {
                    host.removeView(button);
                }
                if (morph.getParent() == host) {
                    host.removeView(morph);
                }
            });
        } else {
            if (button != null && button.getParent() == host) {
                button.animate().cancel();
                animateDropletAbsorbOut(button, pending.dropTravelPx, 190L, () -> {
                    if (button.getParent() == host) {
                        host.removeView(button);
                    }
                });
            }
            if (morph != null && morph.getParent() == host) {
                host.removeView(morph);
            }
        }
    }

    private static int computeUndoEndMarginPx(@Nullable Activity activity, ViewGroup host, float density) {
        int endMargin = Math.round(16f * density);
        Rect dockBounds = new Rect();
        if (activity != null && host.getWidth() > 0 && LiquidGlassDock.getDockBoundsInWindow(activity, dockBounds)) {
            int[] hostLoc = new int[2];
            host.getLocationInWindow(hostLoc);
            int hostRight = hostLoc[0] + host.getWidth();
            int dockRightInset = Math.max(0, hostRight - dockBounds.right);
            endMargin = dockRightInset + Math.round(12f * density);
        }
        return endMargin;
    }

    // -------------------------------------------------------------------------
    // Reels Liquid Glass droplet flyout menu (above dock, ZERO outside blur)
    // -------------------------------------------------------------------------

    static void showReelsConfirmOverlay(Activity activity, Runnable onConfirm) {
        ViewGroup existing = activeReelsOverlayRef != null ? activeReelsOverlayRef.get() : null;
        if (existing != null && existing.isAttachedToWindow()) {
            return;
        }
        ViewGroup host = findOverlayHost(activity, null);
        if (host == null) return;

        View stale = host.findViewWithTag(REELS_OVERLAY_TAG);
        if (stale != null) {
            host.removeView(stale);
        }

        boolean dark = isNightMode(activity);
        float density = activity.getResources().getDisplayMetrics().density;
        int gapPx = dp(activity, DOCK_POPUP_GAP_DP);
        int dockTopFromBottom = LiquidGlassDock.getDockTopFromBottomPx(activity);
        int targetRadiusPx = dp(activity, CARD_CORNER_RADIUS_DP);

        // Full-bounds transparent overlay (NO dim blur, NO WindowManager blur-behind!)
        FrameLayout overlay = new FrameLayout(activity);
        overlay.setTag(REELS_OVERLAY_TAG);
        overlay.setBackgroundColor(Color.TRANSPARENT);
        overlay.setClickable(true);
        overlay.setFocusable(true);
        overlay.setFocusableInTouchMode(true);
        overlay.setClipChildren(false);
        overlay.setClipToPadding(false);

        // Match popup width (length) exactly to the bottom capsule dock in capsule mode,
        // or inset cleanly inside screen edges in edge-to-edge dock mode.
        boolean capsuleMode = Pref.liquidGlassDockCapsule();
        Rect dockBounds = new Rect();
        int screenW = activity.getResources().getDisplayMetrics().widthPixels;
        int hostW = host.getWidth() > 0 ? host.getWidth() : screenW;
        int sideInsetPx = dp(activity, 14);
        int widthPx;
        float horizontalOffsetPx = 0f;
        if (capsuleMode && host.getWidth() > 0 && LiquidGlassDock.getDockBoundsInWindow(activity, dockBounds)
                && dockBounds.width() > dp(activity, 180)) {
            int[] hostLoc = new int[2];
            host.getLocationInWindow(hostLoc);
            widthPx = Math.min(dockBounds.width(), hostW);
            int hostCenterX = hostLoc[0] + hostW / 2;
            horizontalOffsetPx = dockBounds.centerX() - hostCenterX;
        } else {
            int fallbackMaxW = Math.max(dp(activity, 240), hostW - sideInsetPx * 2);
            float dockRatio = capsuleMode
                    ? Math.max(0.75f, Math.min(1f, Pref.liquidGlassDockMaxWidthPercent() / 100f))
                    : 1f;
            widthPx = Math.min(hostW - sideInsetPx * 2, Math.round(fallbackMaxW * dockRatio));
        }

        // Unified metaball liquid morph layer anchored directly onto the dock's top edge
        // so the popup pulls straight out with smooth concave fillets (rim = 0).
        int morphPadH = Math.min(dp(activity, 24), Math.max(0, (hostW - widthPx) / 2));
        int morphPadTop = dp(activity, 32);
        LiquidBlobMorphView morphView = new LiquidBlobMorphView(activity, activity, dark, true);
        morphView.setTag(REELS_BLOB_TAG);
        morphView.setClickable(false);
        morphView.setFocusable(false);
        morphView.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);

        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        int hPad = dp(activity, 20);
        int vPad = dp(activity, 18);
        card.setPadding(hPad, vPad, hPad, dp(activity, 16));
        // Elevation 0 + rim 0 + strict rounded outline = zero border rim & zero square artifacts
        card.setElevation(0f);
        LiquidGlassSurfaceDrawable cardGlass = new LiquidGlassSurfaceDrawable(
                activity,
                card,
                overlay,
                dark,
                targetRadiusPx,
                true
        );
        card.setBackground(cardGlass);
        card.setOutlineProvider(ViewOutlineProvider.BACKGROUND);
        card.setClipToOutline(true);
        card.setClickable(true);

        // Separate inner container so text/buttons stagger cleanly without jelly distortion
        LinearLayout contentContainer = new LinearLayout(activity);
        contentContainer.setOrientation(LinearLayout.VERTICAL);
        contentContainer.setGravity(Gravity.CENTER_HORIZONTAL);
        card.addView(contentContainer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        int primaryText = dark ? Color.WHITE : 0xFF0F1115;
        int secondaryText = dark ? 0xE0FFFFFF : 0xD91B1F27;

        TextView titleView = new TextView(activity);
        titleView.setText(safeStr("jellyfinsta_reels_refresh_title", "Refresh Reels?"));
        titleView.setTextColor(primaryText);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16.5f);
        titleView.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        titleView.setGravity(Gravity.CENTER);
        titleView.setIncludeFontPadding(false);
        contentContainer.addView(titleView);

        TextView messageView = new TextView(activity);
        messageView.setText(safeStr(
                "jellyfinsta_reels_refresh_message",
                "Reload your Reels feed and lose your current position?"
        ));
        messageView.setTextColor(secondaryText);
        messageView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.25f);
        messageView.setTypeface(Typeface.DEFAULT);
        messageView.setLineSpacing(0f, 1.15f);
        messageView.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams msgLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        msgLp.topMargin = dp(activity, 6);
        contentContainer.addView(messageView, msgLp);

        LinearLayout buttonsRow = new LinearLayout(activity);
        buttonsRow.setOrientation(LinearLayout.HORIZONTAL);
        buttonsRow.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        rowLp.topMargin = dp(activity, 16);

        TextView cancelBtn = createGlassPillButton(
                activity,
                safeStr("jellyfinsta_cancel", "Cancel"),
                dark ? 0x2EFFFFFF : 0x1A0F172A,
                dark ? 0x4AFFFFFF : 0x2A0F172A,
                primaryText
        );
        TextView refreshBtn = createGlassPillButton(
                activity,
                safeStr("jellyfinsta_reels_refresh_action", "Refresh"),
                dark ? 0xF5FFFFFF : 0xF5111114,
                dark ? 0xFFFFFFFF : 0xFF111114,
                dark ? 0xFF0E1014 : Color.WHITE
        );

        LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(0, dp(activity, 43), 1f);
        cancelLp.setMarginEnd(dp(activity, 6));
        LinearLayout.LayoutParams refreshLp = new LinearLayout.LayoutParams(0, dp(activity, 43), 1f);
        refreshLp.setMarginStart(dp(activity, 6));

        buttonsRow.addView(cancelBtn, cancelLp);
        buttonsRow.addView(refreshBtn, refreshLp);
        contentContainer.addView(buttonsRow, rowLp);

        FrameLayout.LayoutParams cardLp = new FrameLayout.LayoutParams(
                widthPx,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL
        );
        cardLp.bottomMargin = dockTopFromBottom + gapPx;
        overlay.addView(card, cardLp);

        // Pre-measure card so morph blob geometry matches the exact resting card on frame 0
        card.measure(
                View.MeasureSpec.makeMeasureSpec(widthPx, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        );
        int measuredHeight = Math.max(dp(activity, 120), card.getMeasuredHeight());
        card.setPivotX(widthPx * 0.5f);
        card.setPivotY(measuredHeight);
        card.setTranslationX(horizontalOffsetPx);

        // Position padded morphView directly above dockTopFromBottom (no shadow clipping!)
        int morphW = widthPx + morphPadH * 2;
        int morphH = gapPx + measuredHeight + morphPadTop;
        FrameLayout.LayoutParams morphLp = new FrameLayout.LayoutParams(
                morphW,
                morphH,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL
        );
        morphLp.bottomMargin = dockTopFromBottom;
        morphView.setTranslationX(horizontalOffsetPx);
        overlay.addView(morphView, 0, morphLp);

        // Live backdrop invalidation while video plays behind the frosted glass card
        final ViewTreeObserver.OnPreDrawListener preDrawListener = () -> {
            if (card.isAttachedToWindow() && card.getAlpha() > 0.01f) {
                card.invalidate();
            }
            if (morphView.isAttachedToWindow() && morphView.getVisibility() == View.VISIBLE) {
                morphView.invalidate();
            }
            return true;
        };
        host.getViewTreeObserver().addOnPreDrawListener(preDrawListener);

        final Runnable cleanupAndDismiss = () -> dismissReelsOverlay(
                host, overlay, card, contentContainer, morphView, widthPx, measuredHeight, gapPx, targetRadiusPx, preDrawListener
        );

        overlay.setOnClickListener(v -> cleanupAndDismiss.run());
        cancelBtn.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            cleanupAndDismiss.run();
        });
        refreshBtn.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            dismissReelsOverlay(
                    host, overlay, card, contentContainer, morphView, widthPx, measuredHeight, gapPx, targetRadiusPx, preDrawListener
            );
            onConfirm.run();
        });
        overlay.setOnKeyListener((v, keyCode, event) -> {
            if (keyCode == KeyEvent.KEYCODE_BACK && event.getAction() == KeyEvent.ACTION_UP) {
                cleanupAndDismiss.run();
                return true;
            }
            return false;
        });

        // Start with the real card hidden while LiquidBlobMorphView draws the single seamless
        // metaball droplet pulling straight out of the capsule dock's top edge.
        card.setAlpha(0f);
        card.setTranslationY(0f);
        card.setScaleX(1f);
        card.setScaleY(1f);
        cardGlass.setDynamicRadiusPx(-1f);

        contentContainer.setAlpha(0f);
        contentContainer.setTranslationY(dp(activity, 12));
        contentContainer.setScaleX(0.95f);
        contentContainer.setScaleY(0.95f);

        dismissingReelsOverlay = false;
        activeReelsOverlayRef = new WeakReference<>(overlay);
        activeReelsCardRef = new WeakReference<>(card);

        host.addView(overlay, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        overlay.requestFocus();

        animateReelsBlobUnfold(
                card,
                contentContainer,
                morphView,
                morphW,
                morphH,
                widthPx,
                measuredHeight,
                gapPx,
                targetRadiusPx,
                density
        );
    }

    private static void dismissReelsOverlay(
            ViewGroup host,
            ViewGroup overlay,
            View card,
            View contentContainer,
            LiquidBlobMorphView morphView,
            int targetW,
            int targetH,
            int gapPx,
            float targetRadiusPx,
            ViewTreeObserver.OnPreDrawListener preDrawListener
    ) {
        if (dismissingReelsOverlay) return;
        dismissingReelsOverlay = true;
        if (activeReelsSpringAnimator != null) {
            activeReelsSpringAnimator.cancel();
            activeReelsSpringAnimator = null;
        }
        try {
            host.getViewTreeObserver().removeOnPreDrawListener(preDrawListener);
        } catch (Throwable ignored) {
        }
        float density = overlay.getResources().getDisplayMetrics().density;
        contentContainer.animate().cancel();
        contentContainer.animate()
                .alpha(0f)
                .translationY(dp(overlay.getContext(), 8))
                .setDuration(75L)
                .start();

        card.setAlpha(0f);
        morphView.setVisibility(View.VISIBLE);
        morphView.setAlpha(1f);
        animateReelsBlobAbsorb(
                morphView,
                targetW,
                targetH,
                gapPx,
                targetRadiusPx,
                density,
                () -> {
                    if (overlay.getParent() == host) {
                        host.removeView(overlay);
                    }
                    if (activeReelsOverlayRef != null && activeReelsOverlayRef.get() == overlay) {
                        activeReelsOverlayRef = null;
                        activeReelsCardRef = null;
                    }
                    dismissingReelsOverlay = false;
                }
        );
    }

    // -------------------------------------------------------------------------
    // Jelly / liquid-drop unfold physics (inspired by select/dropdown/popover)
    // -------------------------------------------------------------------------

    /**
     * Exact normalized step response of an underdamped harmonic oscillator:
     * starts at 0, overshoots past 1.0, and settles cleanly like jelly on a plate.
     */
    private static float springResponse(float elapsedSec, float omega, float zeta) {
        if (elapsedSec <= 0f) return 0f;
        float clampedZeta = Math.max(0.15f, Math.min(0.99f, zeta));
        float omegaD = omega * (float) Math.sqrt(1.0 - clampedZeta * clampedZeta);
        float decay = (float) Math.exp(-clampedZeta * omega * elapsedSec);
        float cos = (float) Math.cos(omegaD * elapsedSec);
        float sin = (float) Math.sin(omegaD * elapsedSec);
        return 1f - decay * (cos + (clampedZeta * omega / omegaD) * sin);
    }

    private static void startAnimatorOnFirstDraw(
            View view,
            ValueAnimator animator,
            BooleanSupplier shouldStart
    ) {
        if (!view.isAttachedToWindow()) {
            if (shouldStart.getAsBoolean()) {
                animator.start();
            }
            return;
        }
        final boolean[] started = {false};
        final Runnable trigger = () -> {
            if (!started[0]) {
                started[0] = true;
                if (shouldStart.getAsBoolean()) {
                    animator.start();
                }
            }
        };
        try {
            view.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
                @Override
                public boolean onPreDraw() {
                    if (view.getViewTreeObserver().isAlive()) {
                        view.getViewTreeObserver().removeOnPreDrawListener(this);
                    }
                    trigger.run();
                    return true;
                }
            });
        } catch (Throwable ignored) {
            trigger.run();
            return;
        }
        // Fallback if window is headless or preDraw doesn't fire quickly
        view.postDelayed(trigger, 64L);
    }

    private static void animateReelsBlobUnfold(
            View card,
            View contentContainer,
            LiquidBlobMorphView morphView,
            int expectedMorphW,
            int expectedMorphH,
            int targetW,
            int targetH,
            int gapPx,
            float targetRadiusPx,
            float density
    ) {
        if (activeReelsSpringAnimator != null) {
            activeReelsSpringAnimator.cancel();
            activeReelsSpringAnimator = null;
        }
        final long durationMs = 600L;
        final float durationSec = durationMs / 1000f;
        final float attachFilletR = 22f * density;
        final float snapFraction = 0.50f;
        final float handoffStart = 0.78f;

        morphView.setVisibility(View.VISIBLE);
        morphView.setAlpha(1f);

        final java.util.function.Consumer<Float> applyFrame = (Float fractionObj) -> {
            float f = fractionObj;
            float t = f * durationSec;

            // Phase 1 (0..0.28): emerges narrower (~64% of dock width) straight out of the dock
            // edge with generous concave rounded fillets — exact upside-down match to user's ref!
            // Phase 2 (0.28..0.50): pulls taller, waist pinches smoothly, neck snaps at 0.50!
            // Phase 3 (0.50..1.00): detached blob expands to target width with soft jelly overshoot
            // settle, and hands off seamlessly to the rimless frosted card.
            float pWidth = springResponse(Math.max(0f, t - 0.04f), 14.5f, 0.58f);
            float pHeight = springResponse(t, 18.0f, 0.56f);
            float pLift = springResponse(Math.max(0f, t - 0.06f), 16.5f, 0.58f);

            float startW = targetW * 0.64f;
            float blobW = Math.max(targetW * 0.58f, startW + (targetW - startW) * pWidth);
            float startH = targetH * 0.28f;
            float blobH = Math.max(24f * density, startH + (targetH - startH) * pHeight);

            float bottomLift;
            float waistPinch = 0f;
            boolean detached = false;
            float meniscusPhase = 0f;

            if (f < 0.28f) {
                bottomLift = 0f;
                waistPinch = 0f;
            } else if (f < snapFraction) {
                float pull = (f - 0.28f) / (snapFraction - 0.28f);
                float eased = pull * pull;
                bottomLift = gapPx * 0.68f * eased;
                waistPinch = pull;
            } else {
                detached = true;
                float snapStartLift = gapPx * 0.68f;
                bottomLift = snapStartLift + (gapPx - snapStartLift) * pLift;
                if (f < 0.66f) {
                    meniscusPhase = (f - snapFraction) / (0.66f - snapFraction);
                }
            }

            float radiusT = Math.max(0f, Math.min(1f, pWidth));
            float pillR = Math.min(blobW, blobH) * 0.5f;
            float blobR = Math.min(pillR, (pillR * 0.68f) + (targetRadiusPx - pillR * 0.68f) * radiusT);

            float morphW = morphView.getWidth() > 0 ? morphView.getWidth() : expectedMorphW;
            float morphH = morphView.getHeight() > 0 ? morphView.getHeight() : expectedMorphH;
            if (morphW > 0f && morphH > 0f) {
                float cx = morphW * 0.5f;
                float dockLeft = Math.max(0f, cx - targetW * 0.5f);
                float dockRight = Math.min(morphW, cx + targetW * 0.5f);
                float dockTopY = morphH;
                float blobBottomY = dockTopY - bottomLift;
                float blobTopY = blobBottomY - blobH;
                float blobLeft = cx - blobW * 0.5f;
                float blobRight = cx + blobW * 0.5f;

                morphView.updateState(
                        dockLeft,
                        dockRight,
                        dockTopY,
                        blobLeft,
                        blobRight,
                        blobTopY,
                        blobBottomY,
                        blobR,
                        attachFilletR,
                        waistPinch,
                        detached,
                        meniscusPhase
                );
            }

            // Frame-locked content reveal so text never drifts behind the glass unfold
            float contentP = Math.max(0f, Math.min(1f, (f - 0.28f) / 0.36f));
            float contentEased = 1f - (1f - contentP) * (1f - contentP);
            contentContainer.setAlpha(contentEased);
            contentContainer.setTranslationY(dp(contentContainer.getContext(), 10) * (1f - contentEased));
            float cs = 0.95f + 0.05f * contentEased;
            contentContainer.setScaleX(cs);
            contentContainer.setScaleY(cs);

            // Smooth cross-fade into the real rimless card once blob reaches resting geometry
            if (f >= handoffStart) {
                float handoff = (f - handoffStart) / (1f - handoffStart);
                card.setAlpha(handoff);
                morphView.setAlpha(1f - handoff);
            } else {
                card.setAlpha(0f);
                morphView.setAlpha(1f);
            }

            if (f >= 0.999f) {
                card.setAlpha(1f);
                contentContainer.setAlpha(1f);
                contentContainer.setTranslationY(0f);
                contentContainer.setScaleX(1f);
                contentContainer.setScaleY(1f);
                morphView.setAlpha(0f);
                morphView.setVisibility(View.GONE);
                activeReelsSpringAnimator = null;
            }
        };

        // Pre-populate frame 0 immediately so the metaball bud is visible from the very first draw
        applyFrame.accept(0.02f);

        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(durationMs);
        animator.setInterpolator(null);
        animator.addUpdateListener(anim -> applyFrame.accept((float) anim.getAnimatedValue()));
        activeReelsSpringAnimator = animator;
        startAnimatorOnFirstDraw(
                morphView,
                animator,
                () -> !dismissingReelsOverlay && activeReelsSpringAnimator == animator && morphView.isAttachedToWindow()
        );
    }

    private static void animateReelsBlobAbsorb(
            LiquidBlobMorphView morphView,
            int targetW,
            int targetH,
            int gapPx,
            float targetRadiusPx,
            float density,
            Runnable onEnd
    ) {
        final long durationMs = 230L;
        final float attachFilletR = 22f * density;
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(durationMs);
        animator.setInterpolator(new AccelerateInterpolator(1.25f));
        animator.addUpdateListener(anim -> {
            float f = (float) anim.getAnimatedValue();
            float blobW = targetW * (1f - 0.36f * f);
            float blobH = Math.max(18f * density, targetH * (1f - 0.72f * f));
            boolean detached = f < 0.42f;
            float bottomLift;
            float waistPinch = 0f;
            if (detached) {
                float p = f / 0.42f;
                bottomLift = gapPx * (1f - 0.6f * p);
                waistPinch = 1f - 0.6f * p;
            } else {
                float p = (f - 0.42f) / 0.58f;
                bottomLift = gapPx * 0.4f * (1f - p);
                waistPinch = (1f - p) * 0.35f;
            }
            float pillR = Math.min(blobW, blobH) * 0.5f;
            float blobR = Math.min(pillR, targetRadiusPx + (pillR - targetRadiusPx) * f);

            float morphW = morphView.getWidth() > 0
                    ? morphView.getWidth()
                    : (morphView.getLayoutParams() != null ? morphView.getLayoutParams().width : 0f);
            float morphH = morphView.getHeight() > 0
                    ? morphView.getHeight()
                    : (morphView.getLayoutParams() != null ? morphView.getLayoutParams().height : 0f);
            if (morphW > 0f && morphH > 0f) {
                float cx = morphW * 0.5f;
                float dockLeft = Math.max(0f, cx - targetW * 0.5f);
                float dockRight = Math.min(morphW, cx + targetW * 0.5f);
                float dockTopY = morphH;
                float blobBottomY = dockTopY - bottomLift;
                float blobTopY = blobBottomY - blobH;
                morphView.updateState(
                        dockLeft,
                        dockRight,
                        dockTopY,
                        cx - blobW * 0.5f,
                        cx + blobW * 0.5f,
                        blobTopY,
                        blobBottomY,
                        blobR,
                        attachFilletR,
                        waistPinch,
                        detached && f < 0.25f,
                        0f
                );
            }
            morphView.setAlpha(f > 0.72f ? 1f - (f - 0.72f) / 0.28f : 1f);
            if (f >= 0.999f) {
                morphView.setVisibility(View.GONE);
                onEnd.run();
            }
        });
        animator.start();
    }

    private static void animateUndoBlobUnfold(
            PendingHomeRefresh pending,
            LiquidBlobMorphView morphView,
            UndoDropletButton button,
            int expectedMorphW,
            int expectedMorphH,
            int padH,
            int sizePx,
            int gapPx,
            float density
    ) {
        final long durationMs = 520L;
        final float durationSec = durationMs / 1000f;
        final float attachFilletR = 16f * density;
        final float snapFraction = 0.48f;
        final float handoffStart = 0.76f;
        final float blobCenterOffsetFromLeft = padH + sizePx * 0.5f;

        morphView.setVisibility(View.VISIBLE);
        morphView.setAlpha(1f);

        final java.util.function.Consumer<Float> applyFrame = (Float fractionObj) -> {
            if (pending.dismissing) return;
            float f = fractionObj;
            float t = f * durationSec;

            float pSize = springResponse(t, 18.5f, 0.55f);
            float pLift = springResponse(Math.max(0f, t - 0.05f), 17.0f, 0.56f);

            float startSize = sizePx * 0.56f;
            float blobSize = Math.max(sizePx * 0.48f, startSize + (sizePx - startSize) * pSize);
            float bottomLift;
            float waistPinch = 0f;
            boolean detached = false;
            float meniscusPhase = 0f;

            if (f < 0.26f) {
                bottomLift = 0f;
                waistPinch = 0f;
            } else if (f < snapFraction) {
                float pull = (f - 0.26f) / (snapFraction - 0.26f);
                bottomLift = gapPx * 0.72f * (pull * pull);
                waistPinch = pull;
            } else {
                detached = true;
                float snapLift = gapPx * 0.72f;
                bottomLift = snapLift + (gapPx - snapLift) * pLift;
                if (f < 0.65f) {
                    meniscusPhase = (f - snapFraction) / (0.65f - snapFraction);
                }
            }

            float morphW = morphView.getWidth() > 0 ? morphView.getWidth() : expectedMorphW;
            float morphH = morphView.getHeight() > 0 ? morphView.getHeight() : expectedMorphH;
            if (morphW > 0f && morphH > 0f) {
                float cx = blobCenterOffsetFromLeft;
                float dockLeft = 0f;
                float dockRight = morphW;
                float dockTopY = morphH;
                float blobBottomY = dockTopY - bottomLift;
                float blobTopY = blobBottomY - blobSize;
                float half = blobSize * 0.5f;
                morphView.updateState(
                        dockLeft,
                        dockRight,
                        dockTopY,
                        cx - half,
                        cx + half,
                        blobTopY,
                        blobBottomY,
                        half,
                        attachFilletR,
                        waistPinch,
                        detached,
                        meniscusPhase
                );
            }

            // Fade icon/countdown ring in smoothly while circle settles (zero square artifact!)
            if (f >= 0.42f && f < handoffStart) {
                button.setAlpha(((f - 0.42f) / (handoffStart - 0.42f)) * 0.90f);
                morphView.setAlpha(1f);
            } else if (f >= handoffStart) {
                float handoff = (f - handoffStart) / (1f - handoffStart);
                button.setAlpha(0.90f + 0.10f * handoff);
                morphView.setAlpha(1f - handoff);
            } else {
                button.setAlpha(0f);
                morphView.setAlpha(1f);
            }

            if (f >= 0.999f) {
                button.setAlpha(1f);
                morphView.setAlpha(0f);
                morphView.setVisibility(View.GONE);
                pending.morphAnimator = null;
            }
        };

        // Pre-populate frame 0 immediately so the metaball droplet never skips on busy pull-to-refresh frames
        applyFrame.accept(0.02f);

        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(durationMs);
        animator.setInterpolator(null);
        animator.addUpdateListener(anim -> applyFrame.accept((float) anim.getAnimatedValue()));
        pending.morphAnimator = animator;
        startAnimatorOnFirstDraw(
                morphView,
                animator,
                () -> !pending.dismissing && pending.morphAnimator == animator && morphView.isAttachedToWindow()
        );
    }

    private static void animateUndoBlobAbsorb(
            PendingHomeRefresh pending,
            LiquidBlobMorphView morphView,
            UndoDropletButton button,
            int sizePx,
            int gapPx,
            float density,
            Runnable onEnd
    ) {
        final long durationMs = 210L;
        final float attachFilletR = 16f * density;
        final int padH = dp(button.getContext(), 30);
        final float blobCenterOffsetFromLeft = padH + sizePx * 0.5f;
        button.animate().cancel();
        button.animate().alpha(0f).setDuration(80L).start();

        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(durationMs);
        animator.setInterpolator(new AccelerateInterpolator(1.3f));
        animator.addUpdateListener(anim -> {
            float f = (float) anim.getAnimatedValue();
            float blobSize = Math.max(16f * density, sizePx * (1f - 0.56f * f));
            boolean detached = f < 0.28f;
            float bottomLift = gapPx * (1f - f);
            float waistPinch = f < 0.55f ? (1f - f / 0.55f) * 0.85f : 0f;

            float morphW = morphView.getWidth() > 0
                    ? morphView.getWidth()
                    : (morphView.getLayoutParams() != null ? morphView.getLayoutParams().width : 0f);
            float morphH = morphView.getHeight() > 0
                    ? morphView.getHeight()
                    : (morphView.getLayoutParams() != null ? morphView.getLayoutParams().height : 0f);
            if (morphW > 0f && morphH > 0f) {
                float cx = blobCenterOffsetFromLeft;
                float dockTopY = morphH;
                float blobBottomY = dockTopY - bottomLift;
                float blobTopY = blobBottomY - blobSize;
                float half = blobSize * 0.5f;
                morphView.updateState(
                        0f,
                        morphW,
                        dockTopY,
                        cx - half,
                        cx + half,
                        blobTopY,
                        blobBottomY,
                        half,
                        attachFilletR,
                        waistPinch,
                        detached,
                        0f
                );
            }
            morphView.setAlpha(f > 0.72f ? 1f - (f - 0.72f) / 0.28f : 1f);
            if (f >= 0.999f) {
                morphView.setVisibility(View.GONE);
                onEnd.run();
            }
        });
        pending.morphAnimator = animator;
        animator.start();
    }

    private static void animateDropletAbsorbOut(
            View target,
            float endTranslationY,
            long durationMs,
            Runnable onEnd
    ) {
        target.animate()
                .translationY(endTranslationY)
                .scaleX(0.42f)
                .scaleY(0.54f)
                .alpha(0f)
                .setDuration(durationMs)
                .setInterpolator(new AccelerateInterpolator(1.35f))
                .withEndAction(onEnd)
                .start();
    }

    /**
     * Builds a single continuous metaball-style liquid silhouette emerging upward from dockTopY
     * into the rounded box (blobLeft..blobRight, blobTopY..blobBottomY, radius blobR).
     *
     * When merged onto dockTopY, smooth concave cubic Bézier fillets connect the capsule dock's
     * top edge tangentially into the popup sides — matching the organic droplet-from-pill look.
     */
    static void buildMergedDropPath(
            Path out,
            float dockLeft,
            float dockRight,
            float dockTopY,
            float blobLeft,
            float blobRight,
            float blobTopY,
            float blobBottomY,
            float blobR,
            float attachFilletR,
            float waistPinchFactor,
            boolean detached
    ) {
        out.reset();
        float blobW = Math.max(2f, blobRight - blobLeft);
        float blobH = Math.max(2f, blobBottomY - blobTopY);
        float r = Math.max(0f, Math.min(blobR, Math.min(blobW, blobH) * 0.5f));
        float cx = (blobLeft + blobRight) * 0.5f;

        if (detached) {
            out.addRoundRect(blobLeft, blobTopY, blobRight, blobBottomY, r, r, Path.Direction.CW);
            return;
        }

        float maxLeftRoom = Math.max(0f, blobLeft - dockLeft);
        float maxRightRoom = Math.max(0f, dockRight - blobRight);
        float effFillet = Math.min(attachFilletR, Math.min(maxLeftRoom, maxRightRoom));
        float gap = dockTopY - blobBottomY;

        if (gap <= 1f) {
            // FULLY MERGED WITH CAPSULE EDGE (exact smooth concave shoulders left & right!)
            float availableH = Math.max(2f, dockTopY - blobTopY);
            float filletH = Math.min(Math.max(effFillet, 2f), Math.max(2f, availableH - r));
            float leftAttachX = Math.max(dockLeft, blobLeft - effFillet);
            float rightAttachX = Math.min(dockRight, blobRight + effFillet);
            float sideJoinY = Math.max(blobTopY + r, dockTopY - filletH);
            float realFilletH = Math.max(1f, dockTopY - sideJoinY);

            out.moveTo(leftAttachX, dockTopY);
            out.cubicTo(
                    leftAttachX + effFillet * 0.62f, dockTopY,
                    blobLeft, sideJoinY + realFilletH * 0.58f,
                    blobLeft, sideJoinY
            );
            out.lineTo(blobLeft, blobTopY + r);
            out.quadTo(blobLeft, blobTopY, blobLeft + r, blobTopY);
            out.lineTo(blobRight - r, blobTopY);
            out.quadTo(blobRight, blobTopY, blobRight, blobTopY + r);
            out.lineTo(blobRight, sideJoinY);
            out.cubicTo(
                    blobRight, sideJoinY + realFilletH * 0.58f,
                    rightAttachX - effFillet * 0.62f, dockTopY,
                    rightAttachX, dockTopY
            );
            out.close();
        } else {
            // STRETCHING NECK PHASE (smooth concave waist thinning before snap!)
            float halfBlobW = blobW * 0.5f;
            float pinch = Math.max(0f, Math.min(1f, waistPinchFactor));
            float neckHalf = Math.max(1.5f, halfBlobW * (1f - 0.86f * pinch));
            float maxBaseHalf = Math.min(cx - dockLeft, dockRight - cx);
            float desiredBase = halfBlobW * (0.94f - 0.52f * pinch) + effFillet * (1f - 0.68f * pinch);
            float baseHalf = Math.max(neckHalf * 1.15f, Math.min(maxBaseHalf, desiredBase));
            float midY = (blobBottomY + dockTopY) * 0.5f;
            float joinY = Math.max(blobTopY + r, blobBottomY - r * 0.35f);
            float bottomJoinX = Math.min(halfBlobW * 0.96f, Math.max(neckHalf + 1.5f, halfBlobW));

            out.moveTo(cx - baseHalf, dockTopY);
            out.cubicTo(
                    cx - baseHalf * 0.72f, dockTopY,
                    cx - neckHalf, midY + (dockTopY - midY) * 0.28f,
                    cx - neckHalf, midY
            );
            out.cubicTo(
                    cx - neckHalf, midY - (midY - joinY) * 0.28f,
                    cx - bottomJoinX, joinY + (midY - joinY) * 0.35f,
                    cx - bottomJoinX, joinY
            );
            out.lineTo(blobLeft, blobTopY + r);
            out.quadTo(blobLeft, blobTopY, blobLeft + r, blobTopY);
            out.lineTo(blobRight - r, blobTopY);
            out.quadTo(blobRight, blobTopY, blobRight, blobTopY + r);
            out.lineTo(cx + bottomJoinX, joinY);
            out.cubicTo(
                    cx + bottomJoinX, joinY + (midY - joinY) * 0.35f,
                    cx + neckHalf, midY - (midY - joinY) * 0.28f,
                    cx + neckHalf, midY
            );
            out.cubicTo(
                    cx + neckHalf, midY + (dockTopY - midY) * 0.28f,
                    cx + baseHalf * 0.72f, dockTopY,
                    cx + baseHalf, dockTopY
            );
            out.close();
        }
    }

    private static void buildMeniscusPath(
            Path out,
            float cx,
            float dockTopY,
            float halfWidth,
            float heightPx
    ) {
        out.reset();
        if (heightPx <= 0.5f || halfWidth <= 1f) return;
        out.moveTo(cx - halfWidth, dockTopY);
        out.cubicTo(
                cx - halfWidth * 0.45f, dockTopY,
                cx - halfWidth * 0.30f, dockTopY - heightPx,
                cx, dockTopY - heightPx
        );
        out.cubicTo(
                cx + halfWidth * 0.30f, dockTopY - heightPx,
                cx + halfWidth * 0.45f, dockTopY,
                cx + halfWidth, dockTopY
        );
        out.close();
    }

    /**
     * Renders the unified blurred + tinted metaball droplet silhouette during open/close
     * animations with ZERO seams, ZERO square clipping, and rim = 0 for the Reels popup menu.
     */
    static final class LiquidBlobMorphView extends View {
        @Nullable
        private final WeakReference<Activity> activityRef;
        private final boolean dark;
        private final boolean elevatedFrost;
        private final float density;

        private final Path blobPath = new Path();
        private final Path meniscusPath = new Path();
        private final Rect blobBounds = new Rect();
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        @Nullable
        private final Object renderBridge;

        private float dockLeft, dockRight, dockTopY;
        private float blobLeft, blobRight, blobTopY, blobBottomY, blobR;
        private float attachFilletR, waistPinch;
        private boolean detached;
        private float meniscusPhase;
        private boolean hasState;

        LiquidBlobMorphView(@Nullable Activity activity, Context context, boolean dark, boolean elevatedFrost) {
            super(context);
            this.activityRef = new WeakReference<>(activity);
            this.dark = dark;
            this.elevatedFrost = elevatedFrost;
            this.density = context.getResources().getDisplayMetrics().density;
            this.fillPaint.setStyle(Paint.Style.FILL);
            this.sheenPaint.setStyle(Paint.Style.FILL);
            this.shadowPaint.setStyle(Paint.Style.FILL);
            this.shadowPaint.setColor(Color.TRANSPARENT);
            this.renderBridge = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                    ? new Api29SurfaceGlassBridge(density, elevatedFrost)
                    : null;
        }

        void updateState(
                float dockLeft,
                float dockRight,
                float dockTopY,
                float blobLeft,
                float blobRight,
                float blobTopY,
                float blobBottomY,
                float blobR,
                float attachFilletR,
                float waistPinch,
                boolean detached,
                float meniscusPhase
        ) {
            this.dockLeft = dockLeft;
            this.dockRight = dockRight;
            this.dockTopY = dockTopY;
            this.blobLeft = blobLeft;
            this.blobRight = blobRight;
            this.blobTopY = blobTopY;
            this.blobBottomY = blobBottomY;
            this.blobR = blobR;
            this.attachFilletR = attachFilletR;
            this.waistPinch = waistPinch;
            this.detached = detached;
            this.meniscusPhase = meniscusPhase;
            this.hasState = true;
            invalidate();
        }

        @Override
        protected void onDraw(@NonNull Canvas canvas) {
            if (!hasState) return;
            float w = getWidth();
            float h = getHeight();
            if (w <= 1f || h <= 1f) return;

            buildMergedDropPath(
                    blobPath,
                    dockLeft,
                    dockRight,
                    dockTopY,
                    blobLeft,
                    blobRight,
                    blobTopY,
                    blobBottomY,
                    blobR,
                    attachFilletR,
                    waistPinch,
                    detached
            );

            float frost = Pref.liquidGlassDockFrostPercent() / 100f;
            float effectiveFrost = elevatedFrost ? Math.max(0.75f, frost) : frost;
            float effectiveRim = 0f; // Seamless rimless liquid morph (and rim = 0 for Reels popup!)

            // Draw soft ambient shadow inside this generously padded view (never chopped square!)
            if (detached && elevatedFrost) {
                shadowPaint.setShadowLayer(
                        12f * density,
                        0f,
                        4f * density,
                        dark ? 0x55000000 : 0x26000000
                );
                canvas.drawPath(blobPath, shadowPaint);
            }

            // Fill merged silhouette with real Gaussian-blurred live backdrop clipped cleanly to Path
            blobBounds.set(
                    Math.max(0, (int) Math.floor(Math.min(dockLeft, blobLeft))),
                    Math.max(0, (int) Math.floor(blobTopY)),
                    Math.min((int) w, (int) Math.ceil(Math.max(dockRight, blobRight))),
                    Math.min((int) h, (int) Math.ceil(dockTopY))
            );
            boolean drewHardwareGlass = false;
            int save = canvas.save();
            canvas.clipPath(blobPath);
            boolean allowHardwareGlass = !elevatedFrost || Build.VERSION.SDK_INT >= Build.VERSION_CODES.S;
            if (allowHardwareGlass
                    && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                    && canvas.isHardwareAccelerated()
                    && !blobBounds.isEmpty()
                    && renderBridge instanceof Api29SurfaceGlassBridge) {
                Api29SurfaceGlassBridge bridge = (Api29SurfaceGlassBridge) renderBridge;
                drewHardwareGlass = bridge.drawGlass(
                        canvas,
                        activityRef.get(),
                        this,
                        this,
                        blobBounds,
                        0f, // skip SDF inner corner rounding so our metaball Path controls the exact contour!
                        effectiveFrost,
                        effectiveRim,
                        dark,
                        false
                );
            }

            if (elevatedFrost) {
                int alpha = dark
                        ? Math.round((drewHardwareGlass ? (0.60f + 0.16f * frost) : (0.86f + 0.08f * frost)) * 255f)
                        : Math.round((drewHardwareGlass ? (0.72f + 0.14f * frost) : (0.90f + 0.06f * frost)) * 255f);
                fillPaint.setColor(dark
                        ? Color.argb(Math.min(242, alpha), 14, 16, 22)
                        : Color.argb(Math.min(245, alpha), 245, 247, 251));
                canvas.drawRect(0f, 0f, w, h, fillPaint);

                sheenPaint.setShader(new LinearGradient(
                        0f, blobTopY, 0f, Math.max(blobTopY + 1f, blobBottomY),
                        dark ? new int[]{0x1EFFFFFF, 0x06FFFFFF, 0x00FFFFFF}
                                : new int[]{0x66FFFFFF, 0x1EFFFFFF, 0x08FFFFFF},
                        new float[]{0f, 0.45f, 1f},
                        Shader.TileMode.CLAMP
                ));
                canvas.drawRect(0f, 0f, w, h, sheenPaint);
            } else {
                int alpha = drewHardwareGlass
                        ? Color.alpha(LiquidGlassDock.computeDockWashColor(dark, frost, LiquidGlassDock.isPremiumGlassEnabled()))
                        : Math.round((0.58f + 0.30f * frost) * 215f);
                fillPaint.setColor(dark
                        ? Color.argb(alpha, 16, 19, 24)
                        : Color.argb(alpha, 244, 247, 251));
                canvas.drawRect(0f, 0f, w, h, fillPaint);
            }
            canvas.restoreToCount(save);

            // Tiny liquid meniscus recoil wave settling back onto dock top edge after snap
            if (detached && meniscusPhase > 0f && meniscusPhase < 1f) {
                float cx = (blobLeft + blobRight) * 0.5f;
                float mFade = 1f - meniscusPhase;
                float mH = (elevatedFrost ? 8f : 6f) * density * mFade * mFade;
                float mHalfW = (elevatedFrost ? 28f : 18f) * density * (0.65f + 0.35f * mFade);
                buildMeniscusPath(meniscusPath, cx, dockTopY, mHalfW, mH);
                int mAlpha = Math.round((elevatedFrost ? 155f : 120f) * mFade);
                fillPaint.setColor(dark
                        ? Color.argb(mAlpha, 16, 19, 26)
                        : Color.argb(mAlpha, 244, 247, 251));
                canvas.drawPath(meniscusPath, fillPaint);
            }
        }
    }

    private static TextView createGlassPillButton(
            Context context,
            String text,
            int fillColor,
            int strokeColor,
            int textColor
    ) {
        TextView btn = new TextView(context);
        btn.setText(text);
        btn.setTextColor(textColor);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.25f);
        btn.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        btn.setGravity(Gravity.CENTER);
        btn.setIncludeFontPadding(false);
        btn.setClickable(true);
        btn.setFocusable(true);

        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setCornerRadius(dp(context, 22));
        bg.setColor(fillColor);
        bg.setStroke(Math.max(1, dp(context, 1)), strokeColor);
        btn.setBackground(bg);
        return btn;
    }

    // -------------------------------------------------------------------------
    // Helpers: identification, spinner control, synthetic touch replay
    // -------------------------------------------------------------------------

    static long getUndoTimeoutMs() {
        return Pref.refreshUndoTimeoutSeconds() * 1000L;
    }

    static boolean isHomeRefresh(@Nullable String sourceId) {
        return HOME_SOURCE_ID.equals(sourceId);
    }

    static boolean isReelsRefresh(@Nullable View view, @Nullable String sourceId) {
        if (sourceId != null) {
            String lower = sourceId.toLowerCase(Locale.ROOT);
            if (lower.contains("clips") || lower.contains("reel")) {
                return true;
            }
        }
        return view != null && isReelsSwipeRefreshView(view);
    }

    static boolean isReelsSwipeRefreshView(@Nullable View view) {
        if (view == null) return false;
        if (view.getClass().getName().contains(CLIPS_SWIPE_REFRESH_CLASS)) {
            return true;
        }
        if (isInsideRootClipsLayout(view) || containsRootClipsLayout(view)) {
            return true;
        }
        return hasClipsResourceHint(view);
    }

    private static boolean isInsideRootClipsLayout(View view) {
        int rootClipsId = resolveRootClipsLayoutId(view.getContext());
        if (rootClipsId == 0) return false;
        View current = view;
        while (current != null) {
            if (current.getId() == rootClipsId) {
                return true;
            }
            ViewParent parent = current.getParent();
            current = parent instanceof View ? (View) parent : null;
        }
        return false;
    }

    private static boolean containsRootClipsLayout(View view) {
        if (!(view instanceof ViewGroup)) return false;
        int rootClipsId = resolveRootClipsLayoutId(view.getContext());
        if (rootClipsId == 0) return false;
        return view.findViewById(rootClipsId) != null;
    }

    private static boolean hasClipsResourceHint(View view) {
        View current = view;
        int depth = 0;
        while (current != null && depth < 6) {
            int id = current.getId();
            if (id != View.NO_ID && id != 0) {
                try {
                    String entry = current.getResources().getResourceEntryName(id);
                    if (entry != null) {
                        String lower = entry.toLowerCase(Locale.ROOT);
                        if (lower.contains("comment") || lower.contains("profile")
                                || lower.contains("story") || lower.contains("direct")
                                || lower.contains("sheet") || lower.contains("dialog")) {
                            return false;
                        }
                        if (lower.contains("clips") || lower.contains("reel")) {
                            return true;
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
            ViewParent parent = current.getParent();
            current = parent instanceof View ? (View) parent : null;
            depth++;
        }
        return false;
    }

    static boolean isReelsTabView(View view) {
        int clipsTabId = resolveClipsTabId(view.getContext());
        if (clipsTabId != 0 && view.getId() == clipsTabId) {
            return true;
        }
        CharSequence cd = view.getContentDescription();
        return cd != null && cd.toString().toLowerCase().contains("reel");
    }

    static boolean isHomeTabView(View view) {
        int feedTabId = resolveFeedTabId(view.getContext());
        if (feedTabId != 0 && view.getId() == feedTabId) {
            return true;
        }
        CharSequence cd = view.getContentDescription();
        return cd != null && cd.toString().toLowerCase().contains("home");
    }

    private static boolean isPointInsideView(View view, float x, float y) {
        return x >= 0f && y >= 0f && x <= view.getWidth() && y <= view.getHeight();
    }

    private static void sendSyntheticCancel(View view, MotionEvent sourceEvent) {
        dispatchingSynthetic = true;
        try {
            MotionEvent cancel = MotionEvent.obtain(sourceEvent);
            cancel.setAction(MotionEvent.ACTION_CANCEL);
            try {
                view.dispatchTouchEvent(cancel);
            } finally {
                cancel.recycle();
            }
        } finally {
            dispatchingSynthetic = false;
        }
    }

    private static void replayTabTap(View view) {
        bypassingTabGuard = true;
        try {
            long now = SystemClock.uptimeMillis();
            float cx = Math.max(1f, view.getWidth() * 0.5f);
            float cy = Math.max(1f, view.getHeight() * 0.5f);
            MotionEvent down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, cx, cy, 0);
            MotionEvent up = MotionEvent.obtain(now, now + 20L, MotionEvent.ACTION_UP, cx, cy, 0);
            try {
                view.dispatchTouchEvent(down);
                view.dispatchTouchEvent(up);
            } finally {
                down.recycle();
                up.recycle();
            }
        } finally {
            bypassingTabGuard = false;
        }
    }

    private static void clearTabTouchState() {
        tabDownWasSelectedReels = false;
        tabDownWasSelectedHome = false;
        tabTouchMoved = false;
        tabDownViewRef = null;
    }

    private static void stopSpinnerAsync(View refreshView) {
        refreshView.post(() -> setRefreshingSafe(refreshView, false));
    }

    private static void setRefreshingSafe(View refreshView, boolean refreshing) {
        try {
            Method m = refreshView.getClass().getMethod("setRefreshing", boolean.class);
            m.invoke(refreshView, refreshing);
        } catch (Throwable ignored) {
        }
    }

    @Nullable
    private static ViewGroup findOverlayHost(@Nullable Activity activity, @Nullable View fallbackView) {
        if (activity != null) {
            View content = activity.findViewById(android.R.id.content);
            if (content instanceof ViewGroup) {
                return (ViewGroup) content;
            }
        }
        if (fallbackView != null) {
            View root = fallbackView.getRootView();
            if (root != null) {
                View content = root.findViewById(android.R.id.content);
                if (content instanceof ViewGroup) return (ViewGroup) content;
                if (root instanceof ViewGroup) return (ViewGroup) root;
            }
        }
        return null;
    }

    @Nullable
    private static Activity unwrapActivity(@Nullable Context context) {
        Context current = context;
        int depth = 0;
        while (current instanceof ContextWrapper && depth < 12) {
            if (current instanceof Activity) {
                return (Activity) current;
            }
            current = ((ContextWrapper) current).getBaseContext();
            depth++;
        }
        return null;
    }

    private static boolean isNightMode(Context context) {
        int mask = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mask == Configuration.UI_MODE_NIGHT_YES;
    }

    private static String safeStr(String key, String fallback) {
        try {
            String value = str(key);
            return (value != null && !value.isEmpty() && !value.equals(key)) ? value : fallback;
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    private static int resolveId(Context context, String name) {
        try {
            int direct = context.getResources().getIdentifier(name, "id", context.getPackageName());
            if (direct != 0) return direct;
        } catch (Throwable ignored) {
        }
        try {
            return ResourceUtils.getIdentifier(ResourceType.ID, name);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static int resolveFeedTabId(Context context) {
        if (cachedFeedTabId == -1) {
            cachedFeedTabId = resolveId(context, FEED_TAB_ID_NAME);
        }
        return cachedFeedTabId;
    }

    private static int resolveClipsTabId(Context context) {
        if (cachedClipsTabId == -1) {
            cachedClipsTabId = resolveId(context, CLIPS_TAB_ID_NAME);
        }
        return cachedClipsTabId;
    }

    private static int resolveRootClipsLayoutId(Context context) {
        if (cachedRootClipsLayoutId == -1) {
            cachedRootClipsLayoutId = resolveId(context, ROOT_CLIPS_LAYOUT_ID_NAME);
        }
        return cachedRootClipsLayoutId;
    }

    // -------------------------------------------------------------------------
    // Liquid Glass rendering (matches LiquidGlassDock AGSL shader, frost & rim)
    // -------------------------------------------------------------------------

    static final class UndoDropletButton extends View {
        private final float density;
        private final boolean dark;
        private final LiquidGlassSurfaceDrawable glassDrawable;
        private float progress = 1f;

        private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint iconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF arcBounds = new RectF();
        private final Path arrowPath = new Path();

        UndoDropletButton(@Nullable Activity activity, Context context, boolean dark) {
            super(context);
            this.density = context.getResources().getDisplayMetrics().density;
            this.dark = dark;
            this.glassDrawable = new LiquidGlassSurfaceDrawable(activity, this, this, dark, -1f);
            setClickable(true);
            setFocusable(true);
            setBackground(glassDrawable);

            trackPaint.setStyle(Paint.Style.STROKE);
            trackPaint.setStrokeWidth(2.4f * density);
            trackPaint.setColor(dark ? 0x33FFFFFF : 0x240F172A);

            arcPaint.setStyle(Paint.Style.STROKE);
            arcPaint.setStrokeWidth(2.6f * density);
            arcPaint.setStrokeCap(Paint.Cap.ROUND);
            arcPaint.setColor(dark ? 0xFFFFFFFF : 0xFF111114);

            iconPaint.setStyle(Paint.Style.STROKE);
            iconPaint.setStrokeWidth(2.1f * density);
            iconPaint.setStrokeCap(Paint.Cap.ROUND);
            iconPaint.setStrokeJoin(Paint.Join.ROUND);
            iconPaint.setColor(dark ? 0xFFFFFFFF : 0xFF111114);
        }

        void setProgress(float progress) {
            this.progress = Math.max(0f, Math.min(1f, progress));
            invalidate();
        }

        float getProgress() {
            return progress;
        }

        @Override
        protected void onDraw(@NonNull Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            float cx = w * 0.5f;
            float cy = h * 0.5f;
            float ringRadius = Math.min(w, h) * 0.5f - 4.2f * density;

            arcBounds.set(cx - ringRadius, cy - ringRadius, cx + ringRadius, cy + ringRadius);
            canvas.drawCircle(cx, cy, ringRadius, trackPaint);
            if (progress > 0f) {
                canvas.drawArc(arcBounds, -90f, -360f * progress, false, arcPaint);
            }

            // Crisp undo arc arrow centered inside the glass droplet
            float r = ringRadius * 0.46f;
            arrowPath.reset();
            arrowPath.addArc(cx - r, cy - r + 0.6f * density, cx + r, cy + r + 0.6f * density, -165f, 225f);
            canvas.drawPath(arrowPath, iconPaint);

            float tipX = cx - r * 0.96f;
            float tipY = cy - r * 0.14f + 0.6f * density;
            canvas.drawLine(tipX, tipY, tipX - 0.3f * density, tipY - 4.3f * density, iconPaint);
            canvas.drawLine(tipX, tipY, tipX + 4.3f * density, tipY + 0.5f * density, iconPaint);
        }
    }

    static final class LiquidGlassSurfaceDrawable extends Drawable {
        @Nullable
        private final WeakReference<Activity> activityRef;
        private final WeakReference<View> targetViewRef;
        private final WeakReference<View> skipViewRef;
        private final float density;
        private final boolean dark;
        private final float fixedRadiusPx;
        private float dynamicRadiusPx = -1f;
        private final boolean elevatedFrost;

        private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint bodyFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF surfaceRect = new RectF();
        private final Path surfacePath = new Path();

        private int lastRimW = -1;
        private int lastRimH = -1;
        private float lastRimVal = -1f;
        private int lastSheenH = -1;

        @Nullable
        private final Object renderBridge;

        LiquidGlassSurfaceDrawable(
                @Nullable Activity activity,
                View targetView,
                View skipView,
                boolean dark,
                float fixedRadiusPx
        ) {
            this(activity, targetView, skipView, dark, fixedRadiusPx, false);
        }

        LiquidGlassSurfaceDrawable(
                @Nullable Activity activity,
                View targetView,
                View skipView,
                boolean dark,
                float fixedRadiusPx,
                boolean elevatedFrost
        ) {
            this.activityRef = new WeakReference<>(activity);
            this.targetViewRef = new WeakReference<>(targetView);
            this.skipViewRef = new WeakReference<>(skipView);
            this.density = targetView.getResources().getDisplayMetrics().density;
            this.dark = dark;
            this.fixedRadiusPx = fixedRadiusPx;
            this.elevatedFrost = elevatedFrost;

            this.shadowPaint.setColor(Color.TRANSPARENT);
            this.rimStrokePaint.setStyle(Paint.Style.STROKE);
            this.rimStrokePaint.setStrokeWidth((elevatedFrost ? 1.15f : 1f) * density);
            this.renderBridge = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                    ? new Api29SurfaceGlassBridge(density, elevatedFrost)
                    : null;
        }

        void setDynamicRadiusPx(float radiusPx) {
            this.dynamicRadiusPx = radiusPx;
            invalidateSelf();
        }

        float getEffectiveRimForTest() {
            float rim = Pref.liquidGlassDockRimPercent() / 100f;
            return elevatedFrost ? 0f : rim;
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            Rect bounds = getBounds();
            if (bounds.isEmpty()) return;

            float baseRadius = dynamicRadiusPx > 0f ? dynamicRadiusPx : fixedRadiusPx;
            float radius = baseRadius > 0f
                    ? Math.min(baseRadius, bounds.height() * 0.5f)
                    : bounds.height() * 0.5f;
            float frost = Pref.liquidGlassDockFrostPercent() / 100f;
            float effectiveFrost = elevatedFrost ? Math.max(0.75f, frost) : frost;
            float rim = Pref.liquidGlassDockRimPercent() / 100f;
            // Reels popup menu MUST have rim brightness = 0 (no white border/bevel outline)
            float effectiveRim = elevatedFrost ? 0f : rim;

            surfaceRect.set(bounds);
            surfacePath.reset();
            surfacePath.addRoundRect(surfaceRect, radius, radius, Path.Direction.CW);

            // Note: Do NOT draw shadowPaint.setShadowLayer inside a View's own clipped bounds —
            // HWUI chops outer shadow blur strictly to width×height, creating square artifacts!
            // Live refracted / Gaussian-blurred glass strictly INSIDE this surface (0 blur outside!)
            boolean drewHardwareGlass = false;
            View targetView = targetViewRef.get();
            int clipSave = canvas.save();
            canvas.clipPath(surfacePath);
            // On elevatedFrost surfaces below API 31 (no RenderEffect Gaussian blur), skip raw
            // unblurred backdrop capture so high-opacity frosted tint keeps text razor sharp.
            boolean allowHardwareGlass = !elevatedFrost || Build.VERSION.SDK_INT >= Build.VERSION_CODES.S;
            if (targetView != null
                    && allowHardwareGlass
                    && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                    && canvas.isHardwareAccelerated()
                    && renderBridge instanceof Api29SurfaceGlassBridge) {
                Api29SurfaceGlassBridge bridge = (Api29SurfaceGlassBridge) renderBridge;
                drewHardwareGlass = bridge.drawGlass(
                        canvas,
                        activityRef.get(),
                        targetView,
                        skipViewRef.get(),
                        bounds,
                        radius,
                        effectiveFrost,
                        effectiveRim,
                        dark,
                        true
                );
            }

            if (elevatedFrost) {
                // High-contrast frosted tint so white/dark popup text stays razor sharp over captions
                boolean premium = LiquidGlassDock.isPremiumGlassEnabled();
                bodyFillPaint.setShader(null);
                int alpha = dark
                        ? Math.round((drewHardwareGlass
                                ? ((premium ? 0.50f : 0.60f) + 0.16f * frost)
                                : (0.86f + 0.08f * frost)) * 255f)
                        : Math.round((drewHardwareGlass
                                ? ((premium ? 0.62f : 0.72f) + 0.14f * frost)
                                : (0.90f + 0.06f * frost)) * 255f);
                bodyFillPaint.setColor(dark
                        ? Color.argb(Math.min(242, alpha), 14, 16, 22)
                        : Color.argb(Math.min(245, alpha), 245, 247, 251));
                canvas.drawRect(surfaceRect, bodyFillPaint);

                ensureSheenShader(bounds);
                canvas.drawRect(surfaceRect, sheenPaint);
            } else if (!drewHardwareGlass) {
                bodyFillPaint.setShader(null);
                int alpha = Math.round((0.58f + 0.30f * frost) * 215f);
                bodyFillPaint.setColor(dark
                        ? Color.argb(alpha, 18, 21, 26)
                        : Color.argb(alpha, 244, 247, 251));
                canvas.drawRect(surfaceRect, bodyFillPaint);
            } else {
                bodyFillPaint.setShader(null);
                bodyFillPaint.setColor(LiquidGlassDock.computeDockWashColor(
                        dark, frost, LiquidGlassDock.isPremiumGlassEnabled()
                ));
                canvas.drawRect(surfaceRect, bodyFillPaint);
            }
            canvas.restoreToCount(clipSave);

            // Matching specular outer rim (skipped for Reels popup menu where rim = 0)
            if (!elevatedFrost && effectiveRim > 0.005f) {
                ensureRimShader(bounds, effectiveRim);
                canvas.drawRoundRect(surfaceRect, radius, radius, rimStrokePaint);
            }
        }

        @Override
        public void getOutline(@NonNull Outline outline) {
            Rect bounds = getBounds();
            if (!bounds.isEmpty()) {
                float baseRadius = dynamicRadiusPx > 0f ? dynamicRadiusPx : fixedRadiusPx;
                float r = baseRadius > 0f
                        ? Math.min(baseRadius, bounds.height() * 0.5f)
                        : bounds.height() * 0.5f;
                if (fixedRadiusPx <= 0f && bounds.width() == bounds.height()) {
                    outline.setOval(bounds);
                } else {
                    outline.setRoundRect(bounds, r);
                }
            }
        }

        private void ensureSheenShader(Rect bounds) {
            int h = bounds.height();
            if (h == lastSheenH) return;
            lastSheenH = h;
            int top = dark ? 0x1EFFFFFF : 0x66FFFFFF;
            int mid = dark ? 0x06FFFFFF : 0x1EFFFFFF;
            int bot = dark ? 0x00FFFFFF : 0x08FFFFFF;
            sheenPaint.setShader(new LinearGradient(
                    0f, bounds.top, 0f, bounds.bottom,
                    new int[]{top, mid, bot},
                    new float[]{0f, 0.45f, 1f},
                    Shader.TileMode.CLAMP
            ));
        }

        private void ensureRimShader(Rect bounds, float rim) {
            int w = bounds.width();
            int h = bounds.height();
            if (w == lastRimW && h == lastRimH && Math.abs(rim - lastRimVal) < 0.001f) {
                return;
            }
            lastRimW = w;
            lastRimH = h;
            lastRimVal = rim;

            int topRim = Color.argb(Math.round(rim * 255f), 255, 255, 255);
            int midRim = Color.argb(Math.round(rim * 0.28f * 255f), 255, 255, 255);
            int botRim = Color.argb(Math.round(rim * 0.62f * 255f), 255, 255, 255);
            rimStrokePaint.setShader(new LinearGradient(
                    0f, bounds.top, 0f, bounds.bottom,
                    new int[]{topRim, midRim, botRim},
                    new float[]{0f, 0.48f, 1f},
                    Shader.TileMode.CLAMP
            ));
        }

        @Override
        public void setAlpha(int alpha) {
            bodyFillPaint.setAlpha(alpha);
            rimStrokePaint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(@Nullable ColorFilter colorFilter) {
            bodyFillPaint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        @SuppressWarnings("deprecation")
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private static final class Api29SurfaceGlassBridge {
        private final float density;
        private final boolean elevatedFrost;
        private final RenderNode backdropNode = new RenderNode("JellyGlassSurfaceBackdrop");
        private final RenderNode glassNode = new RenderNode("JellyGlassSurfaceOut");
        private final int[] targetLoc = new int[2];
        private final int[] rootLoc = new int[2];
        private final Matrix matrixCache = new Matrix();

        @Nullable
        private final Object shaderBridge = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                ? new Api33SurfaceShaderBridge()
                : null;

        Api29SurfaceGlassBridge(float density, boolean elevatedFrost) {
            this.density = density;
            this.elevatedFrost = elevatedFrost;
        }

        boolean drawGlass(
                Canvas canvas,
                @Nullable Activity activity,
                View targetView,
                @Nullable View skipView,
                Rect bounds,
                float radiusPx,
                float frost,
                float rim,
                boolean darkMode,
                boolean applyRoundRectShader
        ) {
            int w = bounds.width();
            int h = bounds.height();
            if (w <= 1 || h <= 1) return false;

            ViewGroup contentRoot = findOverlayHost(activity, targetView);
            if (contentRoot == null) return false;

            int pad = Math.round((elevatedFrost ? 32f : 18f) * density);
            int capW = w + pad * 2;
            int capH = h + pad * 2;

            targetView.getLocationInWindow(targetLoc);
            contentRoot.getLocationInWindow(rootLoc);
            int capWinX = targetLoc[0] + bounds.left - pad;
            int capWinY = targetLoc[1] + bounds.top - pad;
            int baseDx = rootLoc[0] - capWinX;
            int baseDy = rootLoc[1] - capWinY;

            backdropNode.setPosition(0, 0, capW, capH);
            backdropNode.setClipToBounds(true);
            Canvas rc = backdropNode.beginRecording(capW, capH);
            try {
                if (contentRoot.getBackground() != null) {
                    rc.save();
                    rc.translate(baseDx, baseDy);
                    contentRoot.getBackground().draw(rc);
                    rc.restore();
                }

                int gradientId = LiquidGlassDock.getGradientViewId();
                int shadowId = LiquidGlassDock.getShadowViewId();
                int childCount = contentRoot.getChildCount();
                for (int i = 0; i < childCount; i++) {
                    View child = contentRoot.getChildAt(i);
                    if (child == null || child == skipView || child == targetView) continue;
                    if (child.getVisibility() != View.VISIBLE || child.getAlpha() <= 0.01f) continue;
                    Object tag = child.getTag();
                    if (UNDO_BUTTON_TAG.equals(tag)
                            || UNDO_BLOB_TAG.equals(tag)
                            || REELS_OVERLAY_TAG.equals(tag)
                            || REELS_BLOB_TAG.equals(tag)) {
                        continue;
                    }
                    int cid = child.getId();
                    if ((gradientId != 0 && cid == gradientId)
                            || (shadowId != 0 && cid == shadowId)) {
                        continue;
                    }
                    rc.save();
                    rc.translate(
                            baseDx + child.getLeft() - contentRoot.getScrollX(),
                            baseDy + child.getTop() - contentRoot.getScrollY()
                    );
                    Matrix m = child.getMatrix();
                    if (!m.isIdentity()) {
                        matrixCache.set(m);
                        rc.concat(matrixCache);
                    }
                    rc.clipRect(0, 0, child.getWidth(), child.getHeight());
                    child.draw(rc);
                    rc.restore();
                }
            } catch (Throwable ignored) {
                return false;
            } finally {
                backdropNode.endRecording();
            }

            // Apply real Gaussian blur to the PADDED backdropNode first so captions behind
            // the popup dissolve smoothly with zero edge clamp artifacts and ZERO blur outside!
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                boolean premium = LiquidGlassDock.isPremiumGlassEnabled();
                float blurPx = elevatedFrost
                        ? Math.min(pad * 0.9f, ((premium ? 10f : 13f) + (premium ? 8f : 9f) * frost) * density)
                        : (premium ? (4f + 10f * frost) : (6f + 14f * frost));
                backdropNode.setRenderEffect(Api31SurfaceBlurBridge.createBlur(blurPx));
            }

            glassNode.setPosition(0, 0, w, h);
            glassNode.setClipToBounds(true);
            if (applyRoundRectShader && radiusPx > 0f) {
                Outline outline = new Outline();
                if (w == h && radiusPx >= w * 0.49f) {
                    outline.setOval(0, 0, w, h);
                } else {
                    outline.setRoundRect(0, 0, w, h, radiusPx);
                }
                glassNode.setOutline(outline);
                glassNode.setClipToOutline(true);
            } else {
                glassNode.setOutline(null);
                glassNode.setClipToOutline(false);
            }

            Canvas gc = glassNode.beginRecording(w, h);
            try {
                gc.translate(-pad, -pad);
                gc.drawRenderNode(backdropNode);
            } finally {
                glassNode.endRecording();
            }

            if (applyRoundRectShader
                    && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                    && shaderBridge instanceof Api33SurfaceShaderBridge) {
                RenderEffect effect = ((Api33SurfaceShaderBridge) shaderBridge).createEffect(
                        w, h, radiusPx, frost, rim, darkMode, LiquidGlassDock.isPremiumGlassEnabled(), density
                );
                if (effect != null) {
                    glassNode.setRenderEffect(effect);
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                glassNode.setRenderEffect(null);
            }

            int save = canvas.save();
            canvas.translate(bounds.left, bounds.top);
            canvas.drawRenderNode(glassNode);
            canvas.restoreToCount(save);
            return true;
        }
    }

    @RequiresApi(Build.VERSION_CODES.S)
    private static final class Api31SurfaceBlurBridge {
        static RenderEffect createBlur(float radiusPx) {
            return RenderEffect.createBlurEffect(radiusPx, radiusPx, Shader.TileMode.CLAMP);
        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private static final class Api33SurfaceShaderBridge {
        @Nullable
        private final RuntimeShader shader = compile(LiquidGlassDock.LIQUID_GLASS_REFRACTION_AGSL);
        @Nullable
        private RuntimeShader premiumShader;

        @Nullable
        private static RuntimeShader compile(String source) {
            try {
                return new RuntimeShader(source);
            } catch (Throwable t) {
                Logger.printException(() -> "RefreshPullGuard: failed compiling AGSL shader", t);
                return null;
            }
        }

        @Nullable
        RenderEffect createEffect(
                int width,
                int height,
                float radiusPx,
                float frost,
                float rim,
                boolean darkMode,
                boolean premiumGlass,
                float density
        ) {
            float clampedFrost = Math.max(0f, Math.min(1f, frost));
            float clampedRim = Math.max(0f, Math.min(1f, rim));
            if (premiumGlass) {
                if (premiumShader == null) {
                    premiumShader = compile(LiquidGlassDock.LIQUID_GLASS_PREMIUM_REFRACTION_AGSL);
                }
                if (premiumShader != null) {
                    float d = Math.max(1f, density);
                    premiumShader.setFloatUniform("uSize", (float) width, (float) height);
                    premiumShader.setFloatUniform("uRadius", radiusPx);
                    premiumShader.setFloatUniform("uExpand", 0f);
                    premiumShader.setFloatUniform("uFrost", clampedFrost);
                    premiumShader.setFloatUniform("uRim", clampedRim);
                    premiumShader.setFloatUniform("uFlat", 0f);
                    premiumShader.setFloatUniform("uLensHeight", (11f + 9f * clampedFrost) * d);
                    premiumShader.setFloatUniform("uLensAmount", (22f + 14f * clampedFrost) * d);
                    premiumShader.setFloatUniform("uDispersion", 1.65f);
                    if (darkMode) {
                        premiumShader.setFloatUniform("uInk", 1f, 1f, 1f, 1f);
                    } else {
                        premiumShader.setFloatUniform("uInk", 0.12f, 0.15f, 0.21f, 1f);
                    }
                    return RenderEffect.createRuntimeShaderEffect(premiumShader, "contents");
                }
            }
            if (shader == null) return null;
            shader.setFloatUniform("uSize", (float) width, (float) height);
            shader.setFloatUniform("uRadius", radiusPx);
            shader.setFloatUniform("uAccent", 1f, 1f, 1f, 1f);
            shader.setFloatUniform("uExpand", 0f);
            shader.setFloatUniform("uFrost", clampedFrost);
            shader.setFloatUniform("uRim", clampedRim);
            shader.setFloatUniform("uFlat", 0f);
            if (darkMode) {
                shader.setFloatUniform("uInk", 1f, 1f, 1f, 1f);
            } else {
                shader.setFloatUniform("uInk", 0.12f, 0.15f, 0.21f, 1f);
            }
            return RenderEffect.createRuntimeShaderEffect(shader, "contents");
        }
    }

    // -------------------------------------------------------------------------
    // Test helpers
    // -------------------------------------------------------------------------

    static void setTestBridge(@Nullable TestBridge bridge) {
        testBridge = bridge;
    }

    static void setResourceIdsForTest(int feedTabId, int clipsTabId, int rootClipsLayoutId) {
        cachedFeedTabId = feedTabId;
        cachedClipsTabId = clipsTabId;
        cachedRootClipsLayoutId = rootClipsLayoutId;
    }

    static boolean hasPendingHomeRefreshForTest() {
        return pendingHomeRefresh != null;
    }

    @Nullable
    static View getUndoButtonForTest() {
        return pendingHomeRefresh != null ? pendingHomeRefresh.buttonRef.get() : null;
    }

    @Nullable
    static ViewGroup getActiveReelsOverlayForTest() {
        return activeReelsOverlayRef != null ? activeReelsOverlayRef.get() : null;
    }

    @Nullable
    static View getActiveReelsCardForTest() {
        return activeReelsCardRef != null ? activeReelsCardRef.get() : null;
    }

    static float springResponseForTest(float elapsedSec, float omega, float zeta) {
        return springResponse(elapsedSec, omega, zeta);
    }

    static void resetForTest() {
        cancelPendingHomeRefresh(false);
        if (activeReelsSpringAnimator != null) {
            activeReelsSpringAnimator.cancel();
            activeReelsSpringAnimator = null;
        }
        ViewGroup overlay = getActiveReelsOverlayForTest();
        if (overlay != null && overlay.getParent() instanceof ViewGroup) {
            ((ViewGroup) overlay.getParent()).removeView(overlay);
        }
        activeReelsOverlayRef = null;
        activeReelsCardRef = null;
        dismissingReelsOverlay = false;
        SWIPE_LISTENERS.clear();
        SWIPE_ON_REFRESH_METHODS.clear();
        REFRESHABLE_LISTENERS.clear();
        clearTabTouchState();
        dispatchingSynthetic = false;
        bypassingTabGuard = false;
        testBridge = null;
        cachedFeedTabId = -1;
        cachedClipsTabId = -1;
        cachedRootClipsLayoutId = -1;
    }
}
