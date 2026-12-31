package io.github.jibrilfr.truequeue.extension.swipe;

import android.app.Activity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

import androidx.annotation.Nullable;

import io.github.jibrilfr.truequeue.extension.app.Log;
import io.github.jibrilfr.truequeue.extension.app.Messages;
import io.github.jibrilfr.truequeue.extension.settings.Feature;

/** Adds a song to the queue when the user swipes its row to the right. */
@SuppressWarnings("unused")
public final class SwipeGesture {

    /** The gesture is horizontal if it goes this much further to the side than up or down. */
    private static final float HORIZONTAL_RATIO = 2;
    /** How far to swipe, as a part of the width of the row. */
    private static final float DISTANCE_RATIO = 0.3f;

    /** The row under the finger, until it is known that this is not a swipe. */
    @Nullable
    private static View candidate;
    @Nullable
    private static SwipedSong song;
    @Nullable
    private static SwipedRow swipedRow;
    private static float startX;
    private static float startY;
    private static boolean isFarEnough;

    private SwipeGesture() {
    }

    /**
     * Hook: the user touches the main screen of the app.
     *
     * @return If the app must not receive the touch.
     */
    public static boolean onTouch(Activity activity, MotionEvent event) {
        if (!Feature.SWIPE_TO_QUEUE.isOn()) return false;
        try {
            return switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN -> {
                    cancel();
                    startX = event.getRawX();
                    startY = event.getRawY();
                    // The views know their place in the window, which is not the one on the screen when it is split.
                    candidate = SongRowFinder.find(
                            activity.getWindow().getDecorView(), event.getX(), event.getY());
                    yield false;
                }
                case MotionEvent.ACTION_MOVE -> onMove(activity, event);
                case MotionEvent.ACTION_UP -> onUp();
                case MotionEvent.ACTION_CANCEL, MotionEvent.ACTION_POINTER_DOWN -> {
                    final boolean wasSwiping = swipedRow != null;
                    cancel();
                    yield wasSwiping;
                }
                default -> swipedRow != null;
            };
        } catch (Exception ex) {
            Log.error("onTouch failed", ex);
            cancel();
            return false;
        }
    }

    private static boolean onMove(Activity activity, MotionEvent event) {
        final float x = event.getRawX() - startX;
        if (swipedRow != null) {
            swipedRow.move(x);
            final boolean isFar = x >= swipedRow.width() * DISTANCE_RATIO;
            if (isFar != isFarEnough) {
                isFarEnough = isFar;
                swipedRow.setReady(isFar);
                if (isFar) swipedRow.vibrate(HapticFeedbackConstants.CONTEXT_CLICK);
            }
            return true;
        }
        if (candidate == null) return false;

        final float y = Math.abs(event.getRawY() - startY);
        final int slop = ViewConfiguration.get(activity).getScaledTouchSlop();
        if (Math.abs(x) <= slop && y <= slop) return false;

        View row = candidate;
        candidate = null;
        if (x <= slop || x < y * HORIZONTAL_RATIO) return false;
        song = SwipedSong.of(row);
        if (song == null) return false;

        // The app must not see the end of the gesture as a tap or a long press.
        MotionEvent cancel = MotionEvent.obtain(event);
        cancel.setAction(MotionEvent.ACTION_CANCEL);
        activity.getWindow().superDispatchTouchEvent(cancel);
        cancel.recycle();

        swipedRow = new SwipedRow(row);
        swipedRow.move(x);
        return true;
    }

    private static boolean onUp() {
        SwipedRow row = swipedRow;
        SwipedSong swiped = song;
        final boolean add = isFarEnough;
        reset();
        if (row == null) return false;

        row.release();
        if (add && swiped != null) {
            swiped.addToQueue();
            Messages.show("added");
        }
        return true;
    }

    private static void cancel() {
        if (swipedRow != null) swipedRow.release();
        reset();
    }

    private static void reset() {
        candidate = null;
        song = null;
        swipedRow = null;
        isFarEnough = false;
    }
}
