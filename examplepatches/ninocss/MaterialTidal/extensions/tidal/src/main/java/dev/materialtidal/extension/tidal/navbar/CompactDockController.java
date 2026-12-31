package dev.materialtidal.extension.tidal.navbar;

import android.animation.ValueAnimator;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Choreographer;
import android.view.HapticFeedbackConstants;
import android.view.View;

import java.lang.ref.WeakReference;

import dev.materialtidal.extension.tidal.theme.MaterialYouConfig;

/**
 * Coordinates Apple Music–style compact dock morphing for {@link ExpressiveNavbarView} and
 * {@link ExpressiveMiniPlayerView}.
 *
 * <p>Scroll hooks feed vertical consumed/unconsumed pixel deltas from Jetpack Compose
 * {@code ScrollingLogic}, {@code RecyclerView}, and {@code NestedScrollView}. When scrolling down,
 * the mini-player smoothly springs down between the circular Home and Search buttons; scrolling
 * back up, reaching the top of a list, or pressing the Home button springs it cleanly back to its
 * original expanded position with subtle haptic feedback.
 */
@SuppressWarnings("unused")
public final class CompactDockController {

    private static final int COMPOSE_SOURCE_USER_INPUT = 1;
    private static final int COMPOSE_SOURCE_FLING = 2;

    private static final long IDLE_RESET_MS = 280L;
    private static final long SAME_DIR_COOLDOWN_MS = 240L;
    private static final float MIN_VIEW_HEIGHT_DP = 120f;
    private static final float MIN_FLING_DELTA_DP = 2.5f;
    private static final float TOP_OVERSCROLL_DP = 8f;

    // Expressive M3 spring physics tuned for a lively, weighty collapse into the dock:
    // - Collapse launches eagerly with initial velocity impulses, dives with vertical stretch,
    //   cushions deeply (~12-13% overshoot) and pushes Menu & Search outward like magnetic glass.
    // - Expand lifts buoyantly and blooms smoothly back out to the full tab bar.
    private static final float LEFT_COLLAPSE_STIFF = 480f;
    private static final float LEFT_COLLAPSE_DAMP = 0.58f;
    private static final float LEFT_EXPAND_STIFF = 350f;
    private static final float LEFT_EXPAND_DAMP = 0.62f;

    private static final float MINI_W_COLLAPSE_STIFF = 340f;
    private static final float MINI_W_COLLAPSE_DAMP = 0.56f;
    private static final float MINI_W_EXPAND_STIFF = 290f;
    private static final float MINI_W_EXPAND_DAMP = 0.62f;

    private static final float MINI_Y_COLLAPSE_STIFF = 285f;
    private static final float MINI_Y_COLLAPSE_DAMP = 0.54f;
    private static final float MINI_Y_EXPAND_STIFF = 380f;
    private static final float MINI_Y_EXPAND_DAMP = 0.60f;

    private static final float SEARCH_COLLAPSE_STIFF = 360f;
    private static final float SEARCH_COLLAPSE_DAMP = 0.54f;
    private static final float SEARCH_EXPAND_STIFF = 340f;
    private static final float SEARCH_EXPAND_DAMP = 0.62f;

    private static final float MAX_SUB_STEP_SEC = 0.004f;

    private static boolean compactTarget;
    private static float compactProgress;
    private static float leftPillPos;
    private static float leftPillVel;
    private static float miniWidthPos;
    private static float miniWidthVel;
    private static float miniDropPos;
    private static float miniDropVel;
    private static float searchPos;
    private static float searchVel;
    private static boolean isLoopRunning;
    private static long lastFrameNanos;

    private static float accumulatedDyPx;
    private static long lastScrollUptimeMs;
    private static long lastTransitionUptimeMs;

    private static WeakReference<ExpressiveDockMorphOverlayView> activeOverlayRef =
            new WeakReference<>(null);

    private static final Choreographer.FrameCallback CHOREO_CALLBACK =
            CompactDockController::onChoreographerFrame;

    private CompactDockController() {
    }

    // ---- Patch-time scroll hooks ----

    public static void onComposeVerticalScroll(
            long consumedOffset,
            long unconsumedOffset,
            int source
    ) {
        if (source != COMPOSE_SOURCE_USER_INPUT && source != COMPOSE_SOURCE_FLING) {
            return;
        }
        if (Looper.myLooper() != Looper.getMainLooper()) {
            return;
        }
        float consumedY = Float.intBitsToFloat((int) (consumedOffset & 0xFFFFFFFFL));
        float unconsumedY = Float.intBitsToFloat((int) (unconsumedOffset & 0xFFFFFFFFL));
        if (Float.isNaN(consumedY) || Float.isNaN(unconsumedY)
                || Float.isInfinite(consumedY) || Float.isInfinite(unconsumedY)) {
            return;
        }
        ExpressiveNavbarView nav = canAcceptScroll();
        if (nav == null) {
            return;
        }
        float density = nav.getResources().getDisplayMetrics().density;
        boolean userInput = source == COMPOSE_SOURCE_USER_INPUT;

        // In Compose Offset coordinates, dragging finger down (scrolling up toward top) has Y > 0.
        if (Math.abs(consumedY) < 0.5f) {
            if (unconsumedY > TOP_OVERSCROLL_DP * density && compactTarget) {
                accumulatedDyPx = 0f;
                setCompact(false, true, true, false);
            }
            return;
        }

        // Convert to content-space delta: positive = scrolling down, negative = scrolling up.
        float contentDeltaY = -consumedY;
        feedVerticalDelta(nav, contentDeltaY, density, userInput, false);
    }

    public static void onRecyclerViewScrolled(Object rvObj, int dx, int dy) {
        if (dy == 0 || Math.abs(dy) <= Math.abs(dx)) {
            return;
        }
        if (Looper.myLooper() != Looper.getMainLooper() || !(rvObj instanceof View)) {
            return;
        }
        ExpressiveNavbarView nav = canAcceptScroll();
        if (nav == null) {
            return;
        }
        View rv = (View) rvObj;
        float density = nav.getResources().getDisplayMetrics().density;
        if (!isValidScrollSourceView(rv, nav, density)) {
            return;
        }
        boolean atTop = !rv.canScrollVertically(-1);
        feedVerticalDelta(nav, dy, density, true, atTop);
    }

    public static void onNestedScrollViewChanged(Object nsvObj, int l, int t, int oldl, int oldt) {
        int dy = t - oldt;
        if (dy == 0 || Math.abs(dy) <= Math.abs(l - oldl)) {
            return;
        }
        if (Looper.myLooper() != Looper.getMainLooper() || !(nsvObj instanceof View)) {
            return;
        }
        ExpressiveNavbarView nav = canAcceptScroll();
        if (nav == null) {
            return;
        }
        View nsv = (View) nsvObj;
        float density = nav.getResources().getDisplayMetrics().density;
        if (!isValidScrollSourceView(nsv, nav, density)) {
            return;
        }
        boolean atTop = t <= Math.round(2f * density) || !nsv.canScrollVertically(-1);
        feedVerticalDelta(nav, dy, density, true, atTop);
    }

    // ---- Internal state queries ----

    static boolean isActive() {
        return MaterialYouConfig.isCompactDockPatchInstalled()
                && MaterialYouConfig.isCompactDockEnabled();
    }

    static boolean isCompactTarget() {
        return compactTarget;
    }

    static float getCompactProgress() {
        return compactProgress;
    }

    static float getLeftPillProgress() {
        return leftPillPos;
    }

    static float getMiniWidthProgress() {
        return miniWidthPos;
    }

    static float getMiniDropProgress() {
        return miniDropPos;
    }

    static float getMiniDropVelocity() {
        return miniDropVel;
    }

    static float getSearchProgress() {
        return searchPos;
    }

    static boolean isMorphOverlayActive() {
        return isLoopRunning || (compactProgress > 0.002f && compactProgress < 0.998f);
    }

    static boolean isSettledCompact() {
        return !isLoopRunning && compactTarget && compactProgress >= 0.998f
                && hasVisibleMiniPlayer();
    }

    static boolean isMiniPlayerSuppressed() {
        return (compactTarget || compactProgress > 0.002f || isLoopRunning)
                && hasVisibleMiniPlayer();
    }

    static float getBlurShrinkPx(float miniRowHeightPx) {
        if (!isActive() || !hasVisibleMiniPlayer()) {
            return 0f;
        }
        float clamped = Math.max(0f, Math.min(1f, miniDropPos));
        return clamped * miniRowHeightPx;
    }

    static boolean hasVisibleMiniPlayer() {
        ExpressiveMiniPlayerView mp = ExpressiveScaffoldBridge.getActiveMiniPlayerView();
        return mp != null && mp.hasActiveMedia();
    }

    static void registerOverlay(ExpressiveDockMorphOverlayView overlay) {
        activeOverlayRef = new WeakReference<>(overlay);
    }

    // ---- Events from navbar, mini-player, and settings ----

    /**
     * Animates the dock menu and mini-player back to their original expanded layout when pressing
     * the collapsed Menu button, without changing the active tab.
     *
     * @return {@code true} if a haptic confirmation was already performed for the expand transition.
     */
    static boolean onMenuButtonPressed(View hapticView) {
        return onHomeButtonPressed(hapticView);
    }

    /**
     * Animates the mini-player back to its original expanded position when pressing Home.
     *
     * @return {@code true} if a haptic confirmation was already performed for the expand transition.
     */
    static boolean onHomeButtonPressed(View hapticView) {
        if (!compactTarget && compactProgress <= 0.01f) {
            return false;
        }
        accumulatedDyPx = 0f;
        boolean playedHaptic = performMorphHaptic(hapticView, true);
        setCompact(false, false, true, true);
        return playedHaptic;
    }

    static void onSearchButtonPressed(View hapticView) {
        if (!compactTarget && compactProgress <= 0.01f) {
            return;
        }
        accumulatedDyPx = 0f;
        setCompact(false, false, true, false);
    }

    static void onMiniPlayerPresenceChanged(boolean hasMedia) {
        if (!hasMedia && (compactTarget || compactProgress > 0f || isLoopRunning)) {
            accumulatedDyPx = 0f;
            setCompact(false, false, false, false);
        }
    }

    static void onConfigChanged() {
        if (!isActive() && (compactTarget || compactProgress > 0f || isLoopRunning)) {
            accumulatedDyPx = 0f;
            setCompact(false, false, true, false);
        } else {
            invalidateVisualHosts();
        }
    }

    static void onMiniPlayerVisualUpdated() {
        if (isMorphOverlayActive()) {
            ExpressiveDockMorphOverlayView overlay = activeOverlayRef.get();
            if (overlay != null) {
                overlay.invalidate();
            }
        } else if (isSettledCompact()) {
            ExpressiveNavbarView nav = ExpressiveScaffoldBridge.getActiveNavbarView();
            if (nav != null) {
                nav.invalidate();
            }
        }
    }

    static void invalidateVisualHosts() {
        ExpressiveDockMorphOverlayView overlay = activeOverlayRef.get();
        if (overlay != null && overlay.getVisibility() == View.VISIBLE) {
            overlay.invalidate();
        }
        ExpressiveNavbarView nav = ExpressiveScaffoldBridge.getActiveNavbarView();
        if (nav != null) {
            nav.invalidate();
        }
        ExpressiveMiniPlayerView mp = ExpressiveScaffoldBridge.getActiveMiniPlayerView();
        if (mp != null) {
            mp.invalidate();
        }
        ExpressiveProgressiveBlurOverlayView.updateForCompactDock();
    }

    static void syncSourceViewAlphas() {
        ExpressiveNavbarView nav = ExpressiveScaffoldBridge.getActiveNavbarView();
        ExpressiveMiniPlayerView mp = ExpressiveScaffoldBridge.getActiveMiniPlayerView();
        if (ExpressiveMiniPlayerExpandOverlayView.isOverlayActive()) {
            return;
        }
        ExpressiveDockMorphOverlayView overlay = activeOverlayRef.get();
        boolean overlayReady = overlay != null && overlay.getVisibility() == View.VISIBLE;
        boolean morphing = isMorphOverlayActive() && overlayReady;
        boolean settledCompact = isSettledCompact();
        if (nav != null) {
            float targetNavAlpha = morphing ? 0f : 1f;
            if (Math.abs(nav.getAlpha() - targetNavAlpha) > 0.005f) {
                nav.setAlpha(targetNavAlpha);
            }
        }
        if (mp != null && mp.hasActiveMedia()) {
            float targetMpAlpha = (morphing || settledCompact) ? 0f : 1f;
            if (Math.abs(mp.getAlpha() - targetMpAlpha) > 0.005f) {
                mp.setAlpha(targetMpAlpha);
            }
        }
    }

    static void setCompact(
            boolean compact,
            boolean withHaptic,
            boolean animate,
            boolean homeActionHaptic
    ) {
        if (compact && (!isActive() || !hasVisibleMiniPlayer())) {
            return;
        }
        boolean targetChanged = compactTarget != compact;
        compactTarget = compact;
        long now = SystemClock.uptimeMillis();
        if (targetChanged) {
            lastTransitionUptimeMs = now;
            // Give the collapse a crisp launch impulse so the pill detaches eagerly with real weight.
            if (compact) {
                leftPillVel = Math.max(leftPillVel, 1.45f);
                miniDropVel = Math.max(miniDropVel, 1.65f);
                miniWidthVel = Math.max(miniWidthVel, 0.85f);
            } else {
                miniDropVel = Math.min(miniDropVel, -1.15f);
                leftPillVel = Math.min(leftPillVel, -0.95f);
            }
            android.util.Log.d("MaterialTidalNav", "CompactDock target=" + compact + " haptic=" + withHaptic);
        }

        ExpressiveNavbarView nav = ExpressiveScaffoldBridge.getActiveNavbarView();
        ExpressiveMiniPlayerView mp = ExpressiveScaffoldBridge.getActiveMiniPlayerView();

        if (withHaptic && targetChanged && nav != null) {
            performMorphHaptic(nav, homeActionHaptic);
        }

        boolean canAnimate = animate
                && ValueAnimator.areAnimatorsEnabled()
                && nav != null
                && mp != null
                && mp.hasActiveMedia()
                && nav.isAttachedToWindow()
                && mp.isAttachedToWindow()
                && nav.getWidth() > 0
                && mp.getWidth() > 0;

        if (!canAnimate) {
            stopLoop();
            snapAllSprings(compact ? 1f : 0f);
            ExpressiveDockMorphOverlayView overlay = activeOverlayRef.get();
            if (overlay != null) {
                overlay.setVisibility(View.GONE);
            }
            syncSourceViewAlphas();
            invalidateVisualHosts();
            return;
        }

        float target = compact ? 1f : 0f;
        if (!isLoopRunning && Math.abs(compactProgress - target) < 0.002f) {
            snapAllSprings(target);
            ExpressiveDockMorphOverlayView overlay = activeOverlayRef.get();
            if (overlay != null) {
                overlay.setVisibility(View.GONE);
            }
            syncSourceViewAlphas();
            invalidateVisualHosts();
            return;
        }

        ExpressiveDockMorphOverlayView overlay =
                ExpressiveDockMorphOverlayView.ensureAttachedFromNavbar(nav);
        if (overlay != null) {
            activeOverlayRef = new WeakReference<>(overlay);
            if (overlay.getVisibility() != View.VISIBLE) {
                overlay.setVisibility(View.VISIBLE);
            }
            overlay.invalidate();
        }
        startLoop();
        syncSourceViewAlphas();
        if (nav != null) {
            nav.invalidate();
        }
        if (mp != null) {
            mp.invalidate();
        }
    }

    // ---- Internal scroll filtering & spring loop ----

    private static ExpressiveNavbarView canAcceptScroll() {
        if (!isActive() || ExpressiveMiniPlayerExpandOverlayView.isOverlayActive()) {
            return null;
        }
        ExpressiveNavbarView nav = ExpressiveScaffoldBridge.getActiveNavbarView();
        ExpressiveMiniPlayerView mp = ExpressiveScaffoldBridge.getActiveMiniPlayerView();
        if (nav == null || mp == null || !mp.hasActiveMedia()) {
            return null;
        }
        if (!nav.isAttachedToWindow() || nav.getVisibility() != View.VISIBLE || !nav.hasWindowFocus()) {
            return null;
        }
        return nav;
    }

    private static boolean isValidScrollSourceView(View view, ExpressiveNavbarView nav, float density) {
        if (view.getVisibility() != View.VISIBLE || view.getRootView() != nav.getRootView()) {
            return false;
        }
        return view.getHeight() >= MIN_VIEW_HEIGHT_DP * density;
    }

    private static void feedVerticalDelta(
            ExpressiveNavbarView nav,
            float dyPx,
            float density,
            boolean userInput,
            boolean hitTop
    ) {
        long now = SystemClock.uptimeMillis();
        if (hitTop && compactTarget) {
            accumulatedDyPx = 0f;
            setCompact(false, true, true, false);
            return;
        }

        if (!userInput && Math.abs(dyPx) < MIN_FLING_DELTA_DP * density) {
            return;
        }

        if (now - lastScrollUptimeMs > IDLE_RESET_MS) {
            accumulatedDyPx = 0f;
        }
        lastScrollUptimeMs = now;

        if ((accumulatedDyPx > 0f && dyPx < 0f) || (accumulatedDyPx < 0f && dyPx > 0f)) {
            accumulatedDyPx = 0f;
        }
        accumulatedDyPx += dyPx;

        float downThresholdPx = getDownThresholdDp() * density;
        float upThresholdPx = getUpThresholdDp() * density;

        long sinceTransition = now - lastTransitionUptimeMs;
        if (accumulatedDyPx >= downThresholdPx) {
            if (!compactTarget && (userInput || sinceTransition >= SAME_DIR_COOLDOWN_MS)) {
                accumulatedDyPx = 0f;
                setCompact(true, true, true, false);
            }
        } else if (accumulatedDyPx <= -upThresholdPx) {
            if (compactTarget && (userInput || sinceTransition >= SAME_DIR_COOLDOWN_MS)) {
                accumulatedDyPx = 0f;
                setCompact(false, true, true, false);
            }
        }
    }

    private static float getDownThresholdDp() {
        switch (MaterialYouConfig.getCompactDockSensitivity()) {
            case MaterialYouConfig.COMPACT_DOCK_SENS_RESPONSIVE:
                return 28f;
            case MaterialYouConfig.COMPACT_DOCK_SENS_CALM:
                return 68f;
            case MaterialYouConfig.COMPACT_DOCK_SENS_BALANCED:
            default:
                return 44f;
        }
    }

    private static float getUpThresholdDp() {
        switch (MaterialYouConfig.getCompactDockSensitivity()) {
            case MaterialYouConfig.COMPACT_DOCK_SENS_RESPONSIVE:
                return 20f;
            case MaterialYouConfig.COMPACT_DOCK_SENS_CALM:
                return 42f;
            case MaterialYouConfig.COMPACT_DOCK_SENS_BALANCED:
            default:
                return 28f;
        }
    }

    private static boolean performMorphHaptic(View view, boolean strongConfirm) {
        if (view == null || !MaterialYouConfig.isCompactDockHapticsEnabled()) {
            return false;
        }
        try {
            int constant = strongConfirm
                    ? HapticFeedbackConstants.CONFIRM
                    : HapticFeedbackConstants.CLOCK_TICK;
            return view.performHapticFeedback(constant);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void startLoop() {
        if (!isLoopRunning) {
            isLoopRunning = true;
            lastFrameNanos = 0L;
            Choreographer.getInstance().postFrameCallback(CHOREO_CALLBACK);
        }
    }

    private static void stopLoop() {
        if (isLoopRunning) {
            isLoopRunning = false;
            lastFrameNanos = 0L;
            Choreographer.getInstance().removeFrameCallback(CHOREO_CALLBACK);
        }
    }

    private static void snapAllSprings(float value) {
        compactProgress = value;
        leftPillPos = value;
        leftPillVel = 0f;
        miniWidthPos = value;
        miniWidthVel = 0f;
        miniDropPos = value;
        miniDropVel = 0f;
        searchPos = value;
        searchVel = 0f;
    }

    private static float[] stepSpringSubstepped(
            float pos,
            float vel,
            float target,
            float stiffness,
            float dampingRatio,
            float dt
    ) {
        int steps = Math.max(1, (int) Math.ceil(dt / MAX_SUB_STEP_SEC));
        float subDt = dt / steps;
        float damping = 2f * dampingRatio * (float) Math.sqrt(stiffness);
        for (int i = 0; i < steps; i++) {
            float force = -stiffness * (pos - target) - damping * vel;
            vel += force * subDt;
            pos += vel * subDt;
        }
        return new float[]{pos, vel};
    }

    private static boolean isSpringSettled(float pos, float vel, float target) {
        return Math.abs(pos - target) < 0.002f && Math.abs(vel) < 0.015f;
    }

    private static void onChoreographerFrame(long frameTimeNanos) {
        if (!isLoopRunning) {
            return;
        }

        float dt = lastFrameNanos > 0L
                ? Math.min(0.032f, Math.max(0.001f, (frameTimeNanos - lastFrameNanos) / 1_000_000_000f))
                : 0.016f;
        lastFrameNanos = frameTimeNanos;

        float target = compactTarget ? 1f : 0f;

        float[] lp = stepSpringSubstepped(
                leftPillPos, leftPillVel, target,
                compactTarget ? LEFT_COLLAPSE_STIFF : LEFT_EXPAND_STIFF,
                compactTarget ? LEFT_COLLAPSE_DAMP : LEFT_EXPAND_DAMP,
                dt);
        leftPillPos = Math.max(-0.12f, Math.min(1.13f, lp[0]));
        leftPillVel = lp[1];

        float[] mw = stepSpringSubstepped(
                miniWidthPos, miniWidthVel, target,
                compactTarget ? MINI_W_COLLAPSE_STIFF : MINI_W_EXPAND_STIFF,
                compactTarget ? MINI_W_COLLAPSE_DAMP : MINI_W_EXPAND_DAMP,
                dt);
        miniWidthPos = Math.max(-0.12f, Math.min(1.13f, mw[0]));
        miniWidthVel = mw[1];

        float[] my = stepSpringSubstepped(
                miniDropPos, miniDropVel, target,
                compactTarget ? MINI_Y_COLLAPSE_STIFF : MINI_Y_EXPAND_STIFF,
                compactTarget ? MINI_Y_COLLAPSE_DAMP : MINI_Y_EXPAND_DAMP,
                dt);
        miniDropPos = Math.max(-0.13f, Math.min(1.14f, my[0]));
        miniDropVel = my[1];

        float[] sp = stepSpringSubstepped(
                searchPos, searchVel, target,
                compactTarget ? SEARCH_COLLAPSE_STIFF : SEARCH_EXPAND_STIFF,
                compactTarget ? SEARCH_COLLAPSE_DAMP : SEARCH_EXPAND_DAMP,
                dt);
        searchPos = Math.max(-0.12f, Math.min(1.13f, sp[0]));
        searchVel = sp[1];

        compactProgress = Math.max(0f, Math.min(1f, (leftPillPos + miniWidthPos + miniDropPos + searchPos) * 0.25f));

        ExpressiveNavbarView nav = ExpressiveScaffoldBridge.getActiveNavbarView();
        ExpressiveMiniPlayerView mp = ExpressiveScaffoldBridge.getActiveMiniPlayerView();
        ExpressiveDockMorphOverlayView overlay = activeOverlayRef.get();

        if (nav == null || mp == null || !mp.hasActiveMedia()) {
            stopLoop();
            compactTarget = false;
            snapAllSprings(0f);
            if (overlay != null) {
                overlay.setVisibility(View.GONE);
            }
            syncSourceViewAlphas();
            ExpressiveProgressiveBlurOverlayView.updateForCompactDock();
            return;
        }

        boolean settled = isSpringSettled(leftPillPos, leftPillVel, target)
                && isSpringSettled(miniWidthPos, miniWidthVel, target)
                && isSpringSettled(miniDropPos, miniDropVel, target)
                && isSpringSettled(searchPos, searchVel, target);
        if (settled) {
            stopLoop();
            snapAllSprings(target);
            if (overlay != null) {
                overlay.setVisibility(View.GONE);
            }
            syncSourceViewAlphas();
            nav.invalidate();
            mp.invalidate();
            ExpressiveProgressiveBlurOverlayView.updateForCompactDock();
            return;
        }

        if (overlay == null || !overlay.isAttachedToWindow()) {
            overlay = ExpressiveDockMorphOverlayView.ensureAttachedFromNavbar(nav);
            if (overlay != null) {
                activeOverlayRef = new WeakReference<>(overlay);
            }
        }
        if (overlay != null) {
            if (overlay.getVisibility() != View.VISIBLE) {
                overlay.setVisibility(View.VISIBLE);
            }
            overlay.invalidate();
        }
        syncSourceViewAlphas();
        ExpressiveProgressiveBlurOverlayView.updateForCompactDock();
        Choreographer.getInstance().postFrameCallback(CHOREO_CALLBACK);
    }
}
