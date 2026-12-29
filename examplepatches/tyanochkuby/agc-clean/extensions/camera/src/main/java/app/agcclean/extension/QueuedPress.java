package app.agcclean.extension;

import android.os.SystemClock;
import android.view.MotionEvent;
import com.google.android.apps.camera.ui.shutterbutton.ShutterButton;
import java.util.ArrayDeque;
import java.util.Queue;

/**
 * Remembers presses of the shutter made while the app can't take a photo, and repeats them one by one once the button is ready again.
 * ShutterButton calls `onTouch` for every touch, `remember` for a click it can't take, and `onReady` when it is switched on.
 * Only in photo mode. Old presses are dropped, so no photo is taken unexpectedly.
 */
public final class QueuedPress {
    private static final long LONGEST_TAP_MS = 400;
    private static final long LONGEST_WAIT_MS = 2000;

    private static final Queue<Long> pressTimes = new ArrayDeque<>();
    private static boolean readyAtTouch;

    /** A tap that was not ready at its start or its end is one that Android drops. Long presses and taps that slide off don't count. */
    public static void onTouch(ShutterButton button, MotionEvent event) {
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) readyAtTouch = button.p();
        if (action != MotionEvent.ACTION_UP || (readyAtTouch && button.p())) return;
        boolean inside = event.getX() >= 0 && event.getX() < button.getWidth() && event.getY() >= 0 && event.getY() < button.getHeight();
        if (inside && event.getEventTime() - event.getDownTime() <= LONGEST_TAP_MS) remember(button);
    }

    public static void remember(ShutterButton button) {
        if (!inPhotoMode(button)) return;
        pressTimes.add(SystemClock.uptimeMillis());
        onReady(button);
    }

    public static void onReady(ShutterButton button) {
        if (!pressTimes.isEmpty()) button.post(() -> repeat(button));
    }

    private static void repeat(ShutterButton button) {
        long oldest = SystemClock.uptimeMillis() - LONGEST_WAIT_MS;
        while (!pressTimes.isEmpty() && pressTimes.peek() < oldest) pressTimes.remove();
        if (pressTimes.isEmpty() || !button.p()) return;
        pressTimes.remove();
        if (button.hasWindowFocus() && inPhotoMode(button)) button.performClick();
        onReady(button);
    }

    private static boolean inPhotoMode(ShutterButton button) {
        String mode = mode(button).name();
        return mode.equals("PHOTO_IDLE") || mode.equals("PHOTO_PRESSED");
    }

    /** The patch fills this in, because the app's method has an obfuscated return type. */
    private static Enum<?> mode(ShutterButton button) { throw new IllegalStateException("not patched"); }
}
