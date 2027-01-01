package io.github.jibrilfr.truequeue.extension.search;

import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

import androidx.annotation.Nullable;

import io.github.jibrilfr.truequeue.extension.app.Log;
import io.github.jibrilfr.truequeue.extension.settings.Feature;

/**
 * Keeps the keyboard of the search inside a playlist until the user is done with it.
 *
 * <p>The app closes it as soon as the results are touched, even at the start of a back gesture. The gesture then closes the
 * search, since there is no keyboard left to close.
 */
@SuppressWarnings("unused")
public final class SearchKeyboard {

    private static final float SCROLL_DISTANCE_DP = 48;

    /** The present touch. */
    @Nullable
    private static ListTouch touch;

    private SearchKeyboard() {
    }

    /**
     * Hook: the user touches the results, and the app looks at what the finger does. It closes the keyboard when the finger
     * goes down.
     *
     * @return What the app has to see: down to close the keyboard, or something else to keep it.
     */
    public static int action(View list, MotionEvent event) {
        if (!Feature.KEEP_SEARCH_KEYBOARD.isOn()) return event.getAction();
        try {
            if (touch == null || event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                touch = new ListTouch(ViewConfiguration.get(list.getContext()).getScaledTouchSlop(),
                        SCROLL_DISTANCE_DP * list.getResources().getDisplayMetrics().density);
            }
            final boolean closes = touch.endsTyping(event.getActionMasked(), event.getX(), event.getY());
            return closes ? MotionEvent.ACTION_DOWN : MotionEvent.ACTION_CANCEL;
        } catch (Exception ex) {
            Log.error("action failed", ex);
            return event.getAction();
        }
    }
}
