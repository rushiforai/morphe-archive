package dev.materialtidal.extension.tidal.navbar;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;

import dev.materialtidal.extension.tidal.theme.MaterialYouColorEngine;

/**
 * Lightweight root-mounted Canvas overlay rendered strictly during the ~300ms spring morph
 * between the expanded two-row dock and the Apple Music–style single-row compact dock.
 *
 * <p>Stays {@code GONE} whenever the dock is settled at either end (zero idle cost), and passes
 * all touch events straight through so scrolling remains uninterrupted mid-animation.
 */
final class ExpressiveDockMorphOverlayView extends View {

    private final float density;

    private final int[] locOverlay = new int[2];
    private final int[] locNav = new int[2];
    private final int[] locMini = new int[2];

    private final RectF expandedMiniRect = new RectF();
    private final RectF expandedCapsuleRect = new RectF();
    private final RectF expandedSearchRect = new RectF();

    private final RectF compactHomeRect = new RectF();
    private final RectF compactMiniRect = new RectF();
    private final RectF compactSearchRect = new RectF();

    private final RectF drawHomeRect = new RectF();
    private final RectF drawMiniRect = new RectF();
    private final RectF drawSearchRect = new RectF();

    private ExpressiveDockMorphOverlayView(Context context) {
        super(context);
        MaterialYouColorEngine.requestHighFrameRate(this);
        this.density = context.getResources().getDisplayMetrics().density;
        setWillNotDraw(false);
        setForceDarkAllowed(false);
        setClickable(false);
        setFocusable(false);
        setFocusableInTouchMode(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        // Above @id/appScaffold, strictly below ExpressiveMiniPlayerExpandOverlayView (24dp).
        setElevation(16f * density);
        setTranslationZ(16f * density);
        setVisibility(GONE);
    }

    static ExpressiveDockMorphOverlayView ensureAttachedFromNavbar(ExpressiveNavbarView navbar) {
        if (navbar == null) {
            return null;
        }
        try {
            Context ctx = navbar.getContext();
            Resources res = ctx.getResources();
            String pkg = ctx.getPackageName();
            int scaffoldId = res.getIdentifier("appScaffold", "id", pkg);

            View cursor = navbar;
            View appScaffold = null;
            ViewGroup fallbackRoot = null;
            while (cursor != null) {
                if (scaffoldId != 0 && cursor.getId() == scaffoldId) {
                    appScaffold = cursor;
                    break;
                }
                if (cursor.getId() == android.R.id.content && cursor instanceof ViewGroup) {
                    fallbackRoot = (ViewGroup) cursor;
                }
                ViewParent p = cursor.getParent();
                cursor = p instanceof View ? (View) p : null;
            }

            ViewGroup root = null;
            if (appScaffold != null && appScaffold.getParent() instanceof ViewGroup) {
                root = (ViewGroup) appScaffold.getParent();
            } else if (fallbackRoot != null) {
                root = fallbackRoot;
            }
            if (root == null) {
                return null;
            }

            ExpressiveDockMorphOverlayView existing = null;
            for (int i = 0; i < root.getChildCount(); i++) {
                View child = root.getChildAt(i);
                if (child instanceof ExpressiveDockMorphOverlayView) {
                    existing = (ExpressiveDockMorphOverlayView) child;
                    break;
                }
            }
            if (existing == null) {
                existing = new ExpressiveDockMorphOverlayView(root.getContext());
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT);
                int insertIdx = appScaffold != null
                        ? Math.min(root.getChildCount(), root.indexOfChild(appScaffold) + 1)
                        : root.getChildCount();
                root.addView(existing, insertIdx, lp);
            }
            CompactDockController.registerOverlay(existing);
            return existing;
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (!CompactDockController.isMorphOverlayActive()
                || ExpressiveMiniPlayerExpandOverlayView.isOverlayActive()) {
            return;
        }

        ExpressiveNavbarView nav = ExpressiveScaffoldBridge.getActiveNavbarView();
        ExpressiveMiniPlayerView mp = ExpressiveScaffoldBridge.getActiveMiniPlayerView();
        if (nav == null || mp == null || !mp.hasActiveMedia()) {
            return;
        }
        if (nav.getWidth() <= 0 || mp.getWidth() <= 0) {
            return;
        }

        getLocationInWindow(locOverlay);
        nav.getLocationInWindow(locNav);
        mp.getLocationInWindow(locMini);

        float navOffX = locNav[0] - locOverlay[0];
        float navOffY = locNav[1] - locOverlay[1];
        float miniOffX = locMini[0] - locOverlay[0];
        float miniOffY = locMini[1] - locOverlay[1];

        mp.getBaseCardRect(expandedMiniRect);
        expandedMiniRect.offset(miniOffX, miniOffY);

        nav.getExpandedCapsuleRect(expandedCapsuleRect);
        nav.getExpandedSearchRect(expandedSearchRect);
        nav.computeCompactRowRects(
                nav.getWidth(),
                expandedCapsuleRect.top,
                expandedCapsuleRect.bottom,
                compactHomeRect,
                compactMiniRect,
                compactSearchRect);

        expandedCapsuleRect.offset(navOffX, navOffY);
        expandedSearchRect.offset(navOffX, navOffY);
        compactHomeRect.offset(navOffX, navOffY);
        compactMiniRect.offset(navOffX, navOffY);
        compactSearchRect.offset(navOffX, navOffY);

        float leftSpring = CompactDockController.getLeftPillProgress();
        float miniWSpring = CompactDockController.getMiniWidthProgress();
        float miniYSpring = CompactDockController.getMiniDropProgress();
        float miniYVel = CompactDockController.getMiniDropVelocity();
        float searchSpring = CompactDockController.getSearchProgress();

        // Keep the Menu button strictly circular even during spring overshoot, turning excess
        // overshoot into a crisp uniform tactile bounce instead of squashing its width below height.
        float leftRectT = Math.max(-0.03f, Math.min(1.0f, leftSpring));
        float leftOvershoot = Math.max(0f, leftSpring - 1f);
        float leftUndershoot = Math.max(0f, -leftSpring);
        float searchRectT = Math.max(-0.025f, Math.min(1.0f, searchSpring));
        float searchOvershoot = Math.max(0f, searchSpring - 1f);

        // Magnetic glass recoil: when the Mini-Player lands with momentum between Menu & Search,
        // both circles pop gently outward (~5.5dp max, well inside the 11dp outer edge margin).
        float landingImpact = Math.max(0f, Math.min(0.14f, miniYSpring - 1f));
        float liftRelease = Math.max(0f, Math.min(0.12f, -miniYSpring));
        float marbleNudgePx = (landingImpact - liftRelease * 0.45f) * 44f * density;

        lerpRect(expandedCapsuleRect, compactHomeRect, leftRectT, drawHomeRect);
        drawHomeRect.offset(-marbleNudgePx, 0f);
        lerpRect(expandedSearchRect, compactSearchRect, searchRectT, drawSearchRect);
        drawSearchRect.offset(marbleNudgePx, 0f);

        // Strictly monotonic center-aligned horizontal interpolation with natural spring overshoot
        // (zero conditional collision clamping!).
        drawMiniRect.set(
                lerp(expandedMiniRect.left, compactMiniRect.left, miniWSpring),
                lerp(expandedMiniRect.top, compactMiniRect.top, miniYSpring),
                lerp(expandedMiniRect.right, compactMiniRect.right, miniWSpring),
                lerp(expandedMiniRect.bottom, compactMiniRect.bottom, miniYSpring));

        // Tactile lift hop + pronounced vertical stretch while diving + trampoline cushion on landing.
        float clampedDrop = Math.max(0f, Math.min(1f, miniYSpring));
        float liftPop = 0.044f * (float) Math.sin(Math.PI * clampedDrop);
        float flightStretch = Math.min(0.072f, Math.abs(miniYVel) * 0.0115f);
        float miniScaleX = 1f + liftPop - flightStretch * 0.48f + landingImpact * 0.56f + liftRelease * 0.34f;
        float miniScaleY = 1f + liftPop + flightStretch - landingImpact * 0.68f + liftRelease * 0.32f;

        float leftCircleScale = 1f - leftOvershoot * 0.78f + leftUndershoot * 0.40f + landingImpact * 0.78f;
        float searchCircleScale = 1f - searchOvershoot * 0.72f + landingImpact * 0.85f;
        float searchTiltDeg = Math.max(-18f, Math.min(18f, -miniYVel * 2.15f * clampedDrop));

        // Draw Menu pill and Search circle first, then glide the expressive Mini-Player smoothly on top.
        nav.drawLeftPillAt(canvas, drawHomeRect, Math.max(0f, Math.min(1.12f, leftSpring)), leftCircleScale);
        nav.drawSearchCircleAt(canvas, drawSearchRect, Math.max(0f, Math.min(1f, searchSpring)), searchCircleScale, searchTiltDeg);

        canvas.save();
        if (Math.abs(miniScaleX - 1f) > 0.001f || Math.abs(miniScaleY - 1f) > 0.001f) {
            canvas.scale(miniScaleX, miniScaleY, drawMiniRect.centerX(), drawMiniRect.centerY());
        }
        mp.drawMiniPlayerPillAt(canvas, drawMiniRect, Math.max(0f, Math.min(1f, miniWSpring)), 1f, 1f, 0f, null, null);
        canvas.restore();
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private static void lerpRect(RectF from, RectF to, float t, RectF out) {
        out.set(
                from.left + (to.left - from.left) * t,
                from.top + (to.top - from.top) * t,
                from.right + (to.right - from.right) * t,
                from.bottom + (to.bottom - from.bottom) * t);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        return false;
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        return false;
    }

    @Override
    protected void onDetachedFromWindow() {
        setVisibility(GONE);
        super.onDetachedFromWindow();
    }
}
