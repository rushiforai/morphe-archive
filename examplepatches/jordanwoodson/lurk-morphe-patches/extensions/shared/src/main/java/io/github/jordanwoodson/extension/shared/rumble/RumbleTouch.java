package io.github.jordanwoodson.extension.shared.rumble;

import android.app.Activity;
import android.view.MotionEvent;

/** Hands the main activity's touches to the features that use them, before Rumble's views see them. */
@SuppressWarnings("unused")
public final class RumbleTouch {
    private RumbleTouch() {
    }

    /**
     * Injection point: the start of the main activity's dispatchTouchEvent. True consumes the event; false lets
     * the activity dispatch it as usual.
     */
    public static boolean dispatch(Activity activity, MotionEvent event) {
        if (activity == null || event == null) return false;
        RumblePausedInfo.onTouch(activity, event);
        // A hold needs a finger that stays still, a gesture one that moves: only one of them can take a touch.
        return RumbleHoldSpeed.dispatch(activity, event) || RumbleGestures.dispatch(activity, event);
    }
}
