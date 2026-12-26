package app.nogoogle.gboard;

import android.content.res.Resources;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

/** "Swipe down to close the keyboard" (No-Google settings → Keyboard): a quick swipe down that starts on the toolbar. */
@SuppressWarnings("unused")
public final class ToolbarSwipe {
    private static final int WAY = 48; // dp

    private static float x;
    private static float y; // where the finger came down, NaN when that was not on the toolbar
    private static boolean closed;

    private ToolbarSwipe() {
    }

    /** Called with every touch on the toolbar or the keys, before Gboard's own code: true keeps it from Gboard. */
    public static boolean touch(View part, MotionEvent touch) {
        int action = touch.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            closed = false;
            x = touch.getRawX();
            y = NoGoogleSettings.bool(NoGoogleSettings.SWIPE_CLOSES) && isToolbar(part) ? touch.getRawY() : Float.NaN;
        } else if (action == MotionEvent.ACTION_MOVE && !closed) {
            float down = touch.getRawY() - y;
            if (down > WAY * part.getResources().getDisplayMetrics().density && down > 2 * Math.abs(touch.getRawX() - x)
                    // after a longer touch the finger drags a button or a suggestion
                    && touch.getEventTime() - touch.getDownTime() < ViewConfiguration.getLongPressTimeout()) {
                MotionEvent cancel = MotionEvent.obtain(touch);
                cancel.setAction(MotionEvent.ACTION_CANCEL);
                part.dispatchTouchEvent(cancel); // so that the button under the finger does nothing
                cancel.recycle();
                closed = true;
                KeyboardNote.closeKeyboard();
            }
        }
        return closed;
    }

    private static boolean isToolbar(View part) {
        try {
            return part.getResources().getResourceEntryName(part.getId()).equals("keyboard_header_view_holder");
        } catch (Resources.NotFoundException e) { // a part without an id
            return false;
        }
    }
}
