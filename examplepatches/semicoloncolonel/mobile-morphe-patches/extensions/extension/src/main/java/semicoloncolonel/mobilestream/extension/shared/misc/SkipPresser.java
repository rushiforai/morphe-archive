package semicoloncolonel.mobilestream.extension.shared.misc;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * Presses an app's own Skip Intro or Skip Recap button for the user.
 *
 * Each app's patch hands over what a tap would run: the button's onClick
 * lambda (a Kotlin Function0) or the button view itself. The press is posted
 * to the main thread after a short delay, so it never lands inside the frame
 * that is building the button, and goes through the same code a tap does.
 *
 * The apps rebuild a visible button many times while it is on screen, so each
 * skippable window is pressed once: a key that names the window (its type and,
 * where the app has one, its end time) is remembered for a while after the
 * press.
 */
@SuppressWarnings("unused")
public final class SkipPresser {
    private static final String TAG = "MSP-SKIP";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final long POST_DELAY_MS = 300;
    // Long enough for one window's repeated rebuilds, short enough that the
    // next episode's intro is pressed again.
    private static final long SAME_WINDOW_MS = 20_000;

    private static final Map<String, Long> PRESSED = new HashMap<>();

    private SkipPresser() {
    }

    /** Returns true the first time [key] is seen within the same-window period. */
    public static boolean firstPress(String key) {
        long now = SystemClock.uptimeMillis();
        synchronized (PRESSED) {
            Long last = PRESSED.get(key);
            if (last != null && now - last < SAME_WINDOW_MS) return false;
            PRESSED.put(key, now);
            return true;
        }
    }

    /** Invokes a Kotlin Function0 (or any object with a no-argument invoke()) on the main thread. */
    public static void invokeLater(final Object function, final String label) {
        if (function == null) return;
        MAIN.postDelayed(() -> {
            try {
                Method invoke = null;
                for (Class<?> type = function.getClass(); type != null && invoke == null; type = type.getSuperclass()) {
                    for (Method method : type.getDeclaredMethods()) {
                        if (method.getName().equals("invoke") && method.getParameterTypes().length == 0) {
                            invoke = method;
                            break;
                        }
                    }
                }
                if (invoke == null) {
                    Log.w(TAG, label + ": no invoke() on " + function.getClass());
                    return;
                }
                invoke.setAccessible(true);
                invoke.invoke(function);
                Log.i(TAG, label + ": pressed");
            } catch (Throwable t) {
                Log.w(TAG, label + ": press failed", t);
            }
        }, POST_DELAY_MS);
    }

    /** Clicks a view on the main thread, if it is still shown. */
    public static void clickLater(final View view, final String label) {
        clickLater(view, null, label);
    }

    /**
     * Runs a view's click listener for it on the main thread, if the view is still shown. With
     * no listener, the view's own performClick() is used.
     */
    public static void clickLater(final View view, final View.OnClickListener listener, final String label) {
        if (view == null) return;
        MAIN.postDelayed(() -> {
            try {
                if (!view.isShown()) {
                    Log.i(TAG, label + ": button gone before the press");
                    return;
                }
                if (listener != null) {
                    listener.onClick(view);
                } else {
                    view.performClick();
                }
                Log.i(TAG, label + ": pressed");
            } catch (Throwable t) {
                Log.w(TAG, label + ": press failed", t);
            }
        }, POST_DELAY_MS);
    }
}
