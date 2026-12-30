package app.southstar21.extension.instagram.mascot;

import app.southstar21.extension.shared.settings.Tr;
import static app.southstar21.extension.instagram.mascot.MascotOverlay.DOCK_AFTER_MS;
import static app.southstar21.extension.instagram.mascot.MascotOverlay.TAG;
import static app.southstar21.extension.instagram.mascot.MascotOverlay.SECRET_TAPS;
import static app.southstar21.extension.instagram.mascot.MascotOverlay.THEN_NOTHING;
import static app.southstar21.extension.instagram.mascot.MascotOverlay.DEFAULT_BUBBLE_Y;
import static app.southstar21.extension.instagram.mascot.MascotOverlay.THEN_SETTLE;
import static app.southstar21.extension.instagram.mascot.MascotOverlay.THEN_WALK_ON;
import static app.southstar21.extension.instagram.mascot.MascotOverlay.THEN_HOME;

import android.app.Activity;
import android.os.Bundle;
import android.util.Log;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.accessibility.AccessibilityNodeInfo;

/** The mascot's own touches: tap, long press for its menu, drag and throw, and TalkBack's actions. */
final class OverlayTouch {
    private final MascotOverlay overlay;

    OverlayTouch(MascotOverlay overlay) {
        this.overlay = overlay;
    }

    boolean onOwnTouch(View v, MotionEvent event) {
        try {
            if (overlay.destroyed) return false;
            int action = event.getActionMasked();
            if (action != MotionEvent.ACTION_DOWN && !overlay.grabbing) return false;
            overlay.decor.getLocationOnScreen(overlay.decorOnScreen);
            float x = event.getRawX() - overlay.decorOnScreen[0], y = event.getRawY() - overlay.decorOnScreen[1];
            switch (action) {
                case MotionEvent.ACTION_DOWN:
                    // Only the mascot itself: the room around it lets touches through.
                    if (!overlay.shown() || overlay.alpha < 0.3f || !overlay.onBody(event.getX(), event.getY())) return false;
                    // Tucked into its edge, the bubble lets a touch on one of Instagram's buttons
                    // under it through: that one was never meant for the mascot.
                    if (overlay.home == Mascot.Home.BUBBLE && !overlay.bubbleOut && overlay.bubbleControl.buttonAt(x, y)) return false;
                    // On the bar the same for the part of it standing in front of the content: a
                    // touch on a button there (a post's like count) is Instagram's.
                    if (overlay.home == Mascot.Home.BAR && overlay.hasBar && y < overlay.bar.top && overlay.bubbleControl.buttonAt(x, y)) return false;
                    overlay.handler.removeCallbacks(overlay.bubbleControl.dockLater);
                    // Woken by this touch on its way through the window, or asleep still.
                    overlay.wokeOnDown = overlay.wokeDownTime == event.getDownTime() || overlay.body.isAsleep();
                    if (overlay.body.isAsleep()) overlay.wake();
                    overlay.grabbing = true;
                    overlay.dragging = false;
                    overlay.longPressed = false;
                    overlay.pressX = overlay.fingerX = x;
                    overlay.pressY = overlay.fingerY = y;
                    overlay.flingX = overlay.flingY = 0;
                    overlay.lastMoveTime = event.getEventTime();
                    overlay.grabDx = overlay.motion.x - x;
                    overlay.grabDy = overlay.motion.y - y;
                    overlay.handler.postDelayed(longPress, ViewConfiguration.getLongPressTimeout());
                    return true;
                case MotionEvent.ACTION_MOVE: {
                    long time = event.getEventTime();
                    long dt = time - overlay.lastMoveTime;
                    if (dt > 0) {
                        // A smoothed finger speed, in px/s.
                        float vx = (x - overlay.fingerX) * 1000f / dt, vy = (y - overlay.fingerY) * 1000f / dt;
                        overlay.flingX = overlay.flingX * 0.4f + vx * 0.6f;
                        overlay.flingY = overlay.flingY * 0.4f + vy * 0.6f;
                        overlay.lastMoveTime = time;
                    }
                    overlay.fingerX = x;
                    overlay.fingerY = y;
                    if (!overlay.dragging && !overlay.longPressed && Math.hypot(x - overlay.pressX, y - overlay.pressY) > overlay.touchSlop) startDrag();
                    if (overlay.dragging) {
                        overlay.motion.drag(x + overlay.grabDx, y + overlay.grabDy);
                        if (overlay.home == Mascot.Home.BUBBLE) overlay.bubbleControl.followClose();
                        overlay.loop();
                    }
                    return true;
                }
                case MotionEvent.ACTION_UP:
                    overlay.grabbing = false;
                    overlay.handler.removeCallbacks(longPress);
                    if (overlay.longPressed) return true;
                    if (overlay.dragging) {
                        if (event.getEventTime() - overlay.lastMoveTime > 80) overlay.flingX = overlay.flingY = 0;
                        release(overlay.flingX, overlay.flingY);
                    } else {
                        tapped();
                    }
                    if (overlay.home == Mascot.Home.BUBBLE && overlay.bubbleOut) overlay.bubbleControl.scheduleDock(DOCK_AFTER_MS);
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    overlay.grabbing = false;
                    overlay.handler.removeCallbacks(longPress);
                    if (overlay.dragging) release(0f, 0f);
                    if (overlay.home == Mascot.Home.BUBBLE && overlay.bubbleOut) overlay.bubbleControl.scheduleDock(DOCK_AFTER_MS);
                    return true;
                default:
                    return true;
            }
        } catch (Throwable t) {
            Log.e(TAG, "Mascot failed to handle its touch", t);
            overlay.grabbing = false;
            overlay.dragging = false;
            return false;
        }
    }

    private final Runnable longPress = this::openMenu;

    private void openMenu() {
        if (overlay.destroyed || !overlay.grabbing || overlay.dragging) return;
        overlay.longPressed = true;
        showMenu();
    }

    /** Its menu, from a long press or from TalkBack. */
    private void showMenu() {
        try {
            if (overlay.destroyed) return;
            overlay.view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            overlay.body.express(Mascot.Expression.HAPPY, 800);
            overlay.view.wakeFrames();
            Activity activity = this.overlay.activity.get();
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
            // Its own menu taking focus isn't something covering the app.
            if (overlay.signals != null) overlay.signals.setOwnWindowShowing(true);
            MascotSheets.showMenu(activity, overlay);
        } catch (Throwable t) {
            Log.e(TAG, "Mascot menu failed", t);
            // No menu: left set, the next real dialog wouldn't count as covering the app.
            try {
                if (overlay.signals != null) overlay.signals.setOwnWindowShowing(false);
            } catch (Throwable ignored) {
            }
        }
    }

    /**
     * Its view isn't clickable (the room round it lets touches through), so TalkBack gets its
     * tap and long press as actions: a pet, and its menu.
     */
    final View.AccessibilityDelegate accessibility = new View.AccessibilityDelegate() {
        @Override
        public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
            super.onInitializeAccessibilityNodeInfo(host, info);
            if (overlay.destroyed || !overlay.shown()) return;
            info.setClickable(true);
            info.setLongClickable(true);
            info.addAction(new AccessibilityNodeInfo.AccessibilityAction(AccessibilityNodeInfo.ACTION_CLICK, Tr.t("Pet")));
            info.addAction(new AccessibilityNodeInfo.AccessibilityAction(AccessibilityNodeInfo.ACTION_LONG_CLICK,
                    Tr.t("Open its menu")));
        }

        @Override
        public boolean performAccessibilityAction(View host, int action, Bundle args) {
            try {
                if (!overlay.destroyed && overlay.shown()) {
                    if (action == AccessibilityNodeInfo.ACTION_CLICK) {
                        // As a touch: one that wakes it is the whole tap.
                        overlay.wokeOnDown = overlay.body.isAsleep();
                        if (overlay.wokeOnDown) overlay.wake();
                        tapped();
                        return true;
                    }
                    if (action == AccessibilityNodeInfo.ACTION_LONG_CLICK) {
                        showMenu();
                        return true;
                    }
                }
            } catch (Throwable t) {
                Log.e(TAG, "Mascot failed an accessibility action", t);
            }
            return super.performAccessibilityAction(host, action, args);
        }
    };

    /** A tap on it: a pet, and a quick run of them unlocks the secret form for the day. */
    private void tapped() {
        // Tucked into its edge, a tap brings the bubble out (and wakes it), it isn't a pet yet.
        if (overlay.home == Mascot.Home.BUBBLE && !overlay.bubbleOut) {
            overlay.view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            if (overlay.body.isAsleep()) overlay.wake();
            overlay.bubbleControl.slideOut();
            return;
        }
        // The window saw this touch go down first and already woke it: that was the whole tap.
        if (overlay.wokeOnDown) {
            overlay.view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            return;
        }
        boolean wasAsleep = overlay.body.isAsleep();
        overlay.pet();
        if (wasAsleep || overlay.body.petStreak() < SECRET_TAPS || MascotPatch.secretToday()) return;
        MascotPatch.unlockSecretToday();
        overlay.body.setLook(MascotPatch.character(), MascotPatch.HUE.get(), MascotPatch.wear(), true);
        overlay.body.express(Mascot.Expression.HAPPY, 1600);
        overlay.body.hop(0.25f);
        overlay.view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        overlay.view.wakeFrames();
        overlay.speak("A secret look, just for today.", 3000);
    }

    /** Picked up: stretches and follows the finger. */
    private void startDrag() {
        overlay.dragging = true;
        overlay.handler.removeCallbacks(longPress);
        overlay.handler.removeCallbacks(overlay.drift);
        overlay.handler.removeCallbacks(overlay.goHome);
        overlay.handler.removeCallbacks(overlay.edgeWalks.bout);
        overlay.handler.removeCallbacks(overlay.edgeWalks.climb);
        overlay.handler.removeCallbacks(overlay.bubbleControl.dockLater);
        overlay.handler.removeCallbacks(overlay.bubbleControl.dodge);
        overlay.handler.removeCallbacks(overlay.bubbleControl.dodgeLate);
        overlay.hideSpeech();
        overlay.stopScrollRun();
        if (overlay.walking) overlay.stopWalking();
        overlay.then = THEN_NOTHING;
        overlay.headingHome = false;
        overlay.awayX = Float.NaN;
        overlay.rotationTarget = 0f;
        if (overlay.home == Mascot.Home.BUBBLE && !overlay.bubbleOut) {
            // Pulled from its edge: it glides all the way out under the finger.
            overlay.bubbleOut = true;
            float r = overlay.bubbleRadius * overlay.scale, pad = 8 * overlay.density;
            if (overlay.places.bubbleSide() > 0) overlay.grabDx = Math.min(overlay.grabDx, overlay.width - pad - r - overlay.fingerX);
            else overlay.grabDx = Math.max(overlay.grabDx, pad + r - overlay.fingerX);
        }
        overlay.body.stretch(0.5f);
        overlay.body.lookAt(Float.NaN, Float.NaN);
        overlay.view.wakeFrames();
        overlay.motion.drag(overlay.fingerX + overlay.grabDx, overlay.fingerY + overlay.grabDy);
        overlay.loop();
    }

    /** Let go: thrown, drifted home, snapped to a side, tucked away or closed, by where and how fast. */
    private void release(float vx, float vy) {
        overlay.dragging = false;
        float x = overlay.motion.targetX, y = overlay.motion.targetY;
        boolean fast = Math.hypot(vx, vy) > 700 * overlay.density && !overlay.reducedMotion;
        switch (overlay.home) {
            case BUBBLE: {
                boolean hot = overlay.closeHot;
                overlay.bubbleControl.showClose(false);
                if (hot) {
                    overlay.hideForAnHour();
                    return;
                }
                // Snaps to the side it was heading for, like a chat bubble. In Reels it stays on
                // the left (the reel's buttons are on the right): only its height is kept.
                float projected = x + vx * 0.12f;
                if (overlay.screen != Mascot.Screen.REELS) overlay.bubbleSideNow = projected < overlay.width / 2f ? -1 : 1;
                float cy = (y - overlay.bodyHeight / 2f) + vy * 0.08f;
                overlay.bubbleYNow = overlay.height > 0 ? MascotMotion.clamp(cy / overlay.height, 0f, 1f) : DEFAULT_BUBBLE_Y;
                MascotPatch.setBubble((int) overlay.bubbleSideNow, overlay.bubbleYNow);
                // Out where it was dropped for a moment, then it tucks into the edge there.
                overlay.dodgeY = 0f;
                overlay.bubbleOut = true;
                overlay.bubbleControl.scheduleDock(DOCK_AFTER_MS);
                overlay.motion.springTo(overlay.places.homeX(), overlay.places.homeY(), 260f, 0.72f);
                if (!overlay.reducedMotion) {
                    overlay.motion.vx = vx * 0.5f;
                    overlay.motion.vy = vy * 0.5f;
                }
                overlay.then = THEN_SETTLE;
                overlay.headingHome = true;
                break;
            }
            case EDGES:
                if (fast) {
                    overlay.edgeOnBar = true;
                    throwWith(vx, vy);
                } else {
                    overlay.edgeOnBar = false;
                    overlay.edgeSide = x < overlay.width / 2f ? -1 : 1;
                    overlay.edgeY = MascotMotion.clamp(y, overlay.places.edgeTop(), overlay.places.edgeBottom());
                    overlay.rotationTarget = overlay.places.wallRotation();
                    overlay.motion.springTo(overlay.places.homeX(), overlay.places.homeY(), 120f, 0.9f);
                    overlay.then = THEN_WALK_ON;
                    overlay.headingHome = true;
                }
                break;
            default:
                overlay.dodgeX = Float.NaN;
                overlay.rimSunk = false;
                // Pushed past an end of the bar at the bar's height, not just let go somewhere
                // beside it higher up the screen.
                if (overlay.hasBar && (x < overlay.bar.left || x > overlay.bar.right)
                        && y > overlay.bar.top - overlay.bodyHeight * 1.5f && y < overlay.bar.bottom + overlay.size * 0.5f) {
                    overlay.bubbleControl.tuck(x < overlay.bar.centerX() ? -1 : 1);
                    return;
                }
                if (fast) {
                    throwWith(vx, vy);
                } else {
                    // Let go gently: it drifts home.
                    overlay.motion.springTo(overlay.places.homeX(), overlay.places.homeY(), 90f, 0.85f);
                    overlay.then = THEN_SETTLE;
                    overlay.headingHome = true;
                }
                break;
        }
        overlay.loop();
    }

    void setThrowLimits() {
        overlay.motion.minX = overlay.size * 0.6f;
        overlay.motion.maxX = Math.max(overlay.motion.minX, overlay.width - overlay.size * 0.6f);
        overlay.motion.minY = overlay.topInset + overlay.bodyHeight;
        overlay.motion.floorY = overlay.places.floorY();
    }

    private void throwWith(float vx, float vy) {
        setThrowLimits();
        overlay.motion.x = MascotMotion.clamp(overlay.motion.x, overlay.motion.minX, overlay.motion.maxX);
        overlay.motion.y = Math.min(overlay.motion.y, overlay.motion.floorY);
        overlay.body.express(Mascot.Expression.SURPRISED, 700);
        overlay.view.wakeFrames();
        overlay.motion.throwWith(vx, vy);
        overlay.then = THEN_HOME;
        overlay.headingHome = false;
    }
}
