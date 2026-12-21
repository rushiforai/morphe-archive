package app.southstar21.extension.instagram.mascot;

import static app.southstar21.extension.instagram.mascot.MascotOverlay.DOCK_AFTER_MS;
import static app.southstar21.extension.instagram.mascot.MascotOverlay.THEN_NOTHING;
import static app.southstar21.extension.instagram.mascot.MascotOverlay.THEN_SETTLE;
import static app.southstar21.extension.instagram.mascot.MascotOverlay.TAG;
import static app.southstar21.extension.instagram.mascot.MascotOverlay.BUBBLE_PEEK;
import static app.southstar21.extension.instagram.mascot.MascotOverlay.RIM_DP;
import static app.southstar21.extension.instagram.mascot.MascotOverlay.THEN_TUCK;

import android.util.Log;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.Motion;

/** The mascot as a bubble: docking at the edge, stepping aside for buttons, tucking away and the close target. */
final class OverlayBubble {
    private final MascotOverlay overlay;

    OverlayBubble(MascotOverlay overlay) {
        this.overlay = overlay;
    }

    /** The docked bubble comes all the way out (a tap on it); it tucks back in after a few quiet seconds. */
    void slideOut() {
        overlay.bubbleOut = true;
        scheduleDock(DOCK_AFTER_MS);
        if (!overlay.placed) return;
        if (!overlay.shown() || overlay.alpha < 0.05f) {
            overlay.places.placeHome();
            return;
        }
        if (overlay.walking) overlay.stopWalking();
        overlay.body.face(overlay.places.bubbleSide() < 0 ? 1 : -1);
        overlay.body.express(Mascot.Expression.HAPPY, 800);
        overlay.view.wakeFrames();
        overlay.motion.springTo(overlay.places.homeX(), overlay.places.homeY(), 260f, 0.72f);
        overlay.then = THEN_NOTHING;
        overlay.headingHome = true;
        overlay.loop();
    }

    void scheduleDock(long delay) {
        overlay.handler.removeCallbacks(dockLater);
        if (overlay.home == Mascot.Home.BUBBLE) overlay.handler.postDelayed(dockLater, delay);
    }

    /** Tucks the bubble back into its edge. */
    final Runnable dockLater = this::dock;

    private void dock() {
        try {
            if (overlay.destroyed || overlay.home != Mascot.Home.BUBBLE || !overlay.bubbleOut) return;
            // Held, moving, catching a heart or talking: a little later.
            if (overlay.grabbing || overlay.dragging || overlay.motion.mode != MascotMotion.REST || overlay.heartT >= 0f
                    || (overlay.speech != null && overlay.speech.getVisibility() == View.VISIBLE)) {
                scheduleDock(1500);
                return;
            }
            overlay.bubbleOut = false;
            if (!overlay.placed) return;
            if (!overlay.shown() || overlay.alpha < 0.05f) {
                overlay.places.placeHome();
                return;
            }
            overlay.body.face(overlay.places.bubbleSide() < 0 ? 1 : -1);
            overlay.view.wakeFrames();
            overlay.motion.springTo(overlay.places.homeX(), overlay.places.homeY(), 160f, 0.9f);
            overlay.then = THEN_SETTLE;
            overlay.headingHome = true;
            overlay.loop();
        } catch (Throwable t) {
            Log.e(TAG, "Mascot failed to tuck in", t);
        }
    }

    void requestDodge(long delay) {
        overlay.handler.removeCallbacks(dodge);
        if (overlay.home == Mascot.Home.BUBBLE || overlay.home == Mascot.Home.BAR) overlay.handler.postDelayed(dodge, delay);
    }

    /**
     * A finger lifted off Instagram: whatever it moved may have stopped under the mascot
     * without any scroll event to say so (the profile's header collapsing and its tab row
     * with it are only moved, never scrolled). A look once it has likely settled, and one
     * more after a fling's worth of time.
     */
    void dodgeAfterRelease() {
        if (overlay.home != Mascot.Home.BUBBLE && overlay.home != Mascot.Home.BAR) return;
        requestDodge(DODGE_AFTER_UP_MS);
        overlay.handler.removeCallbacks(dodgeLate);
        overlay.handler.postDelayed(dodgeLate, DODGE_LATE_MS);
    }

    /** After a finger lifts: a first look for buttons under it... */
    private static final long DODGE_AFTER_UP_MS = 400;
    /** ...and one more once a fling has surely ended. */
    private static final long DODGE_LATE_MS = 1600;

    final Runnable dodgeLate = this::dodgeNow;

    /**
     * Steps aside from Instagram's buttons: the docked bubble slides along its edge, the
     * mascot on the bar along the rim, to the nearest spot with no button under it, and back
     * to its own spot once that's free again. Runs when it settles, when scrolling stops and
     * when the screen changes: a few looks down the view tree, never per frame, and nothing
     * while asleep or out of sight.
     */
    final Runnable dodge = this::dodgeNow;

    private void dodgeNow() {
        try {
            if (overlay.destroyed || !overlay.placed || overlay.away || !overlay.windowShown || !overlay.shown() || overlay.alpha < 0.5f || overlay.dragging
                    || overlay.grabbing || overlay.motion.mode != MascotMotion.REST || overlay.body.isAsleep() || overlay.tucked != 0) {
                return;
            }
            // Still moving: the scroll stopping asks again.
            if (overlay.signals != null && overlay.signals.scrollingNow()) return;
            if (overlay.home == Mascot.Home.BUBBLE) dodgeOnEdge();
            else if (overlay.home == Mascot.Home.BAR) dodgeOnRim();
        } catch (Throwable t) {
            Log.e(TAG, "Mascot failed to dodge a button", t);
        }
    }

    private void dodgeOnEdge() {
        if (overlay.bubbleOut) return;
        float step = 56 * overlay.density;
        float chosen = Float.NaN;
        // Its own spot first, then where it stepped to last, then the nearest free one.
        if (edgeFree(0f)) {
            chosen = 0f;
        } else if (overlay.dodgeY != 0f && edgeFree(overlay.dodgeY)) {
            chosen = overlay.dodgeY;
        } else {
            for (int i = 1; i <= 3 && Float.isNaN(chosen); i++) {
                if (edgeFree(-i * step)) chosen = -i * step;
                else if (edgeFree(i * step)) chosen = i * step;
            }
        }
        // Nowhere free: it stays, and a touch on a button under it still goes through.
        if (Float.isNaN(chosen) || chosen == overlay.dodgeY) return;
        overlay.dodgeY = chosen;
        float y = overlay.places.homeY();
        if (Math.abs(y - overlay.motion.y) < overlay.density) return;
        overlay.motion.springTo(overlay.places.homeX(), y, 140f, 1f);
        overlay.then = THEN_NOTHING;
        overlay.headingHome = true;
        overlay.loop();
    }

    /** Whether the docked bubble's slice, with its spot moved by {@code offset}, is clear of buttons. */
    private boolean edgeFree(float offset) {
        float cy = overlay.places.bubbleCenterY(offset);
        float r = overlay.bubbleRadius * overlay.scaleTarget;
        float peek = 2 * r * BUBBLE_PEEK;
        float x = overlay.places.bubbleSide() < 0 ? peek / 2f : overlay.width - peek / 2f;
        float dy = r * 0.6f;
        return !buttonAt(x, cy - dy) && !buttonAt(x, cy) && !buttonAt(x, cy + dy);
    }

    private void dodgeOnRim() {
        // In Reels it sits down in the bar, under everything; away looking at a tap it goes home first.
        if (overlay.screen == Mascot.Screen.REELS || !overlay.hasBar || !Float.isNaN(overlay.awayX)) return;
        float base = overlay.places.clampToBar(Float.isNaN(overlay.tabX) ? overlay.bar.centerX() : overlay.tabX);
        float chosen = Float.NaN;
        if (rimFree(base)) {
            chosen = base;
        } else if (!Float.isNaN(overlay.dodgeX) && rimFree(overlay.places.clampToBar(overlay.dodgeX))) {
            chosen = overlay.places.clampToBar(overlay.dodgeX);
        } else {
            // The nearest free spot anywhere along the rim it can stand on. A post's like row
            // spans most of the width (like, comment, repost and share with their counts, the
            // save button at the far end): the gap is often well away from its tab, and its tab
            // is usually near one end, where one side has no room at all.
            float step = Math.max(overlay.size * 0.5f, 8 * overlay.density);
            float lo = overlay.places.clampToBar(0f), hi = overlay.places.clampToBar(overlay.width);
            float left = base, right = base;
            while (Float.isNaN(chosen) && (left > lo || right < hi)) {
                float l = Math.max(lo, left - step), r = Math.min(hi, right + step);
                // Never a shuffle smaller than half of itself: that's no way out from a button.
                if (l < left - 1f && base - l > overlay.size * 0.45f && rimFree(l)) chosen = l;
                else if (r > right + 1f && r - base > overlay.size * 0.45f && rimFree(r)) chosen = r;
                left = l;
                right = r;
            }
        }
        if (Float.isNaN(chosen)) {
            // Buttons just above the bar wherever it could stand (a post's like row): it sits
            // down into the bar's top edge at its tab, showing as little as it can.
            overlay.rimSunk = true;
            overlay.dodgeX = Float.NaN;
        } else {
            overlay.rimSunk = false;
            overlay.dodgeX = Math.abs(chosen - base) < 1f ? Float.NaN : chosen;
        }
        float x = overlay.places.homeX(), y = overlay.places.homeY();
        if (Math.abs(x - overlay.motion.x) < 2 * overlay.density && Math.abs(y - overlay.motion.y) < overlay.density) return;
        if (Math.abs(x - overlay.motion.x) < 2 * overlay.density) {
            // Only up or down: it settles rather than walks.
            overlay.motion.slideTo(x, y, 0.25f);
            overlay.then = THEN_NOTHING;
            overlay.headingHome = true;
            overlay.loop();
            return;
        }
        overlay.walkTo(x, y, THEN_NOTHING, true);
    }

    /**
     * Whether standing on the rim at {@code x} (as it stands normally, not sat down) it would be
     * in front of one of Instagram's buttons: looks low, at the middle and at the top of its
     * head, where a button just ending above the rim (a header's Follow) still meets it.
     */
    boolean rimFree(float x) {
        float tall = overlay.bodyHeight * overlay.scaleTarget, half = overlay.size * 0.4f * overlay.scaleTarget, floor = overlay.bar.top + RIM_DP * overlay.density;
        for (int row = 0; row < 3; row++) {
            float y = floor - tall * (row == 0 ? 0.25f : row == 1 ? 0.6f : 0.95f);
            if (buttonAt(x - half, y) || buttonAt(x, y) || buttonAt(x + half, y)) return false;
        }
        return true;
    }

    /** One of Instagram's buttons (not a row, a tile or a page) is at (x, y) in window px. */
    boolean buttonAt(float x, float y) {
        return MascotSignals.buttonAt(overlay.decor, x, y, overlay.density) != null;
    }

    // endregion
    // region Tucked away

    /** Slides off the end of the bar into the side, leaving a handle. */
    void tuck(int side) {
        overlay.handler.removeCallbacks(overlay.goHome);
        float x = side < 0 ? -overlay.size * 1.2f : overlay.width + overlay.size * 1.2f;
        overlay.then = THEN_TUCK;
        overlay.headingHome = false;
        overlay.motion.walkTo(x, overlay.places.floorY(), 0.28f);
        overlay.startWalking(side, 0.6f);
        overlay.loop();
    }

    void finishTuck() {
        int side = overlay.motion.x < overlay.width / 2f ? -1 : 1;
        overlay.tucked = side;
        MascotPatch.setTucked(side);
        overlay.alpha = 0f;
        overlay.view.setAlpha(0f);
        overlay.updatePresence();
        overlay.hiddenFully();
        updateHandle();
    }

    void updateHandle() {
        // Like the mascot on the bar: gone with the bar (a chat's composer, the camera) and
        // while something covers the app, so it never sits over someone else's button.
        showHandle(overlay.tucked != 0 && overlay.placed && overlay.home == Mascot.Home.BAR && overlay.hiddenUntil == 0 && overlay.hasBar && !overlay.covered);
    }

    void showHandle(boolean show) {
        if (!show) {
            if (overlay.handle != null && overlay.handle.getVisibility() != View.GONE) overlay.handle.setVisibility(View.GONE);
            return;
        }
        float w = 28 * overlay.density, h = 64 * overlay.density;
        if (overlay.handle == null) {
            overlay.handle = new MascotBits.Handle(overlay.view.getContext(), overlay.density);
            overlay.handle.setTag(MascotSignals.OURS);
            overlay.handle.setOutlineProvider(null);
            overlay.handle.setElevation(2 * overlay.density);
            overlay.handle.setOnTouchListener(this::onHandleTouch);
            // Touches go through the listener above; this is TalkBack's double tap.
            overlay.handle.setOnClickListener(v -> overlay.comeBack());
            overlay.handle.setVisibility(View.GONE);
            overlay.decor.addView(overlay.handle, new FrameLayout.LayoutParams(Math.round(w), Math.round(h),
                    Gravity.TOP | Gravity.START));
        }
        overlay.handle.setSide(overlay.tucked);
        float cy = overlay.hasBar ? overlay.bar.centerY() : overlay.height * 0.8f;
        float tx = (overlay.tucked < 0 ? 0 : overlay.width - w) - overlay.handle.getLeft(), ty = cy - h / 2f - overlay.handle.getTop();
        if (overlay.handle.getTranslationX() != tx) overlay.handle.setTranslationX(tx);
        if (overlay.handle.getTranslationY() != ty) overlay.handle.setTranslationY(ty);
        if (overlay.handle.getVisibility() != View.VISIBLE) {
            overlay.handle.setAlpha(0f);
            overlay.handle.setVisibility(View.VISIBLE);
            overlay.handle.animate().alpha(1f).setDuration(200).start();
        }
    }

    boolean onHandle(float x, float y) {
        if (overlay.handle == null || overlay.handle.getVisibility() != View.VISIBLE) return false;
        float left = overlay.handle.getLeft() + overlay.handle.getTranslationX(), top = overlay.handle.getTop() + overlay.handle.getTranslationY();
        return x >= left && x <= left + overlay.handle.getWidth() && y >= top && y <= top + overlay.handle.getHeight();
    }

    /** Tap the handle, or pull it out, to bring the mascot back. */
    private boolean onHandleTouch(View v, MotionEvent event) {
        try {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    overlay.handleDownX = event.getRawX();
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if (overlay.tucked != 0 && (event.getRawX() - overlay.handleDownX) * -overlay.tucked > overlay.touchSlop) {
                        v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                        overlay.comeBack();
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                    if (overlay.tucked != 0) {
                        v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                        overlay.comeBack();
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
    final Runnable hiddenCheck = new Runnable() {
        @Override
        public void run() {
            try {
                if (overlay.destroyed || overlay.hiddenUntil == 0) return;
                long left = overlay.hiddenUntil - System.currentTimeMillis();
                if (left > 0) {
                    overlay.handler.postDelayed(this, left);
                    return;
                }
                overlay.comeBack();
            } catch (Throwable t) {
                Log.e(TAG, "Mascot failed to come back", t);
            }
        }
    };

    // endregion

    // region The bubble's close target

    void showClose(boolean show) {
        if (show == overlay.closeShown) return;
        overlay.closeShown = show;
        if (!show) {
            overlay.closeHot = false;
            if (overlay.close != null) {
                overlay.close.animate().cancel();
                overlay.close.animate().alpha(0f).scaleX(0.6f).scaleY(0.6f).setDuration(160)
                        .withEndAction(() -> overlay.close.setVisibility(View.GONE)).start();
            }
            return;
        }
        int d = Dims.dp(overlay.density, 56);
        if (overlay.close == null) {
            overlay.close = new MascotBits.Close(overlay.view.getContext(), overlay.density);
            MascotBits.quiet(overlay.close, 2 * overlay.density);
            overlay.close.setAlpha(0f);
            overlay.decor.addView(overlay.close, new FrameLayout.LayoutParams(d, d, Gravity.TOP | Gravity.START));
        }
        overlay.close.setTranslationX(overlay.width / 2f - d / 2f - overlay.close.getLeft());
        overlay.close.setTranslationY(closeCenterY() - d / 2f - overlay.close.getTop());
        overlay.close.animate().cancel();
        overlay.close.setVisibility(View.VISIBLE);
        overlay.close.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(Motion.SHORT).start();
    }

    private float closeCenterY() {
        return overlay.height - overlay.bottomInset - 88 * overlay.density;
    }

    /** While the bubble is dragged: the "x" shows near the bottom and lights up when it's over it. */
    void followClose() {
        float cy = overlay.motion.targetY - overlay.bodyHeight / 2f;
        if (cy < overlay.height * 0.55f) {
            showClose(false);
            return;
        }
        showClose(true);
        float dx = overlay.motion.targetX - overlay.width / 2f, dy = cy - closeCenterY();
        float reach = 64 * overlay.density;
        boolean hot = dx * dx + dy * dy < reach * reach;
        if (hot != overlay.closeHot) {
            overlay.closeHot = hot;
            if (hot) overlay.view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            overlay.close.animate().cancel();
            overlay.close.animate().alpha(1f).scaleX(hot ? 1.2f : 1f).scaleY(hot ? 1.2f : 1f).setDuration(Motion.FAST).start();
        }
    }
}
