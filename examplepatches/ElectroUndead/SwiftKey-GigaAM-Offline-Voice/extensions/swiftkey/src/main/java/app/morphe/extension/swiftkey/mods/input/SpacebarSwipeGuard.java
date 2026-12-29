package app.morphe.extension.swiftkey.mods.input;

import android.inputmethodservice.InputMethodService;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import app.morphe.extension.swiftkey.mods.settings.ModSettings;

/**
 * Guards horizontal spacebar swipes against accidental diagonal upward drags and
 * applies a configurable horizontal travel threshold before SwiftKey sees the drag.
 */
@SuppressWarnings("unused")
public final class SpacebarSwipeGuard {
    private static final float SPACEBAR_TOP_RATIO = 0.78f;
    private static final float SPACEBAR_LEFT_RATIO = 0.22f;
    private static final float SPACEBAR_RIGHT_RATIO = 0.78f;
    private static final float SLOP_DP = 10f;

    private static boolean trackingSpacebar;
    private static int activePointerId = MotionEvent.INVALID_POINTER_ID;
    private static float downX;
    private static float downY;
    private static float spaceWidth;
    private static boolean verticalLocked;
    private static boolean angleHorizontalLocked;
    private static boolean horizontalUnlocked;
    private static final int[] locBuf = new int[2];

    private SpacebarSwipeGuard() {
    }

    /**
     * Returns {@code true} when the motion event should be filtered out before SwiftKey
     * processes it (e.g. diagonal upward drag with angle-lock enabled, or horizontal drag
     * below the configured spacebar swipe threshold).
     */
    public static boolean shouldFilterTouch(InputMethodService ims, Window win, MotionEvent ev) {
        if (ev == null || win == null) return false;

        boolean angleLock = ModSettings.spaceSwipeAngleLock();
        int thresholdPct = ModSettings.spaceSwipeThresholdPercent();
        if (!angleLock && thresholdPct == ModSettings.SPACE_SWIPE_THRESHOLD_DEFAULT) {
            if (trackingSpacebar) reset();
            return false;
        }

        int action = ev.getActionMasked();
        switch (action) {
            case MotionEvent.ACTION_DOWN: {
                reset();
                View inputArea = win.findViewById(android.R.id.inputArea);
                if (inputArea == null) inputArea = win.getDecorView();
                if (inputArea == null) return false;
                int w = inputArea.getWidth();
                int h = inputArea.getHeight();
                if (w <= 0 || h <= 0) return false;

                inputArea.getLocationOnScreen(locBuf);
                float relX = ev.getRawX() - locBuf[0];
                float relY = ev.getRawY() - locBuf[1];
                boolean inBottom = relY >= h * SPACEBAR_TOP_RATIO && relY <= h;
                boolean inCenter = relX >= w * SPACEBAR_LEFT_RATIO && relX <= w * SPACEBAR_RIGHT_RATIO;
                if (inBottom && inCenter) {
                    trackingSpacebar = true;
                    activePointerId = ev.getPointerId(0);
                    downX = ev.getRawX();
                    downY = ev.getRawY();
                    spaceWidth = Math.max(1f, w * (SPACEBAR_RIGHT_RATIO - SPACEBAR_LEFT_RATIO));
                }
                return false;
            }

            case MotionEvent.ACTION_MOVE: {
                if (!trackingSpacebar) return false;
                int pointerIndex = ev.findPointerIndex(activePointerId);
                if (pointerIndex < 0) {
                    reset();
                    return false;
                }

                float dx = ev.getRawX() - downX;
                float dy = ev.getRawY() - downY;
                float absDx = Math.abs(dx);
                float absDy = Math.abs(dy);
                float density = ims != null ? ims.getResources().getDisplayMetrics().density : 2.75f;
                float slopPx = SLOP_DP * density;

                if (angleLock) {
                    if (!angleHorizontalLocked && !verticalLocked && (absDx > slopPx || absDy > slopPx)) {
                        if (absDy > absDx) {
                            verticalLocked = true;
                        } else {
                            angleHorizontalLocked = true;
                        }
                    }
                    if (verticalLocked) {
                        return true;
                    }
                }

                if (thresholdPct != ModSettings.SPACE_SWIPE_THRESHOLD_DEFAULT && !horizontalUnlocked) {
                    float requiredDx = spaceWidth * (thresholdPct / 100f);
                    if (absDx >= requiredDx) {
                        horizontalUnlocked = true;
                    } else if (absDx > slopPx) {
                        return true;
                    }
                }
                return false;
            }

            case MotionEvent.ACTION_POINTER_UP: {
                if (trackingSpacebar && ev.getPointerId(ev.getActionIndex()) == activePointerId) {
                    reset();
                }
                return false;
            }

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL: {
                if (trackingSpacebar) reset();
                return false;
            }

            default:
                return false;
        }
    }

    private static void reset() {
        trackingSpacebar = false;
        activePointerId = MotionEvent.INVALID_POINTER_ID;
        verticalLocked = false;
        angleHorizontalLocked = false;
        horizontalUnlocked = false;
    }
}
