package semicoloncolonel.mobilestream.extension.shared.misc;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Shared helpers for the "Auto-skip" patches. Each patch finds the moment an
 * app offers its Skip Intro or Skip Recap button and hands over the app's own
 * skip action: the button view, or the callback the button runs. This class
 * runs that action on the main thread, the same way a tap would.
 *
 * {@link #skipIntros} and {@link #skipRecaps} return the patch options; the
 * patch overwrites them. An app only ever carries one Auto-skip patch, so the
 * shared stubs are enough.
 */
@SuppressWarnings("unused")
public final class AutoSkip {
    private static final String TAG = "MSP-AutoSkip";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    // Lets the button's show animation finish, so the press lands on a
    // visible, enabled button.
    private static final long PRESS_DELAY_MS = 600;

    // The last segment pressed for each owner (a view, a view model), so a
    // button that is offered again for the same segment is pressed only once.
    // A user who rewinds into an intro can then watch it.
    private static final Map<Object, Object> PRESSED = new WeakHashMap<>();

    private static final long CLICK_COOLDOWN_MS = 3000;
    private static final Map<View, Long> CLICKED = new WeakHashMap<>();

    private AutoSkip() {
    }

    // The patch overwrites these two.
    public static boolean skipIntros() {
        return false;
    }

    public static boolean skipRecaps() {
        return false;
    }

    public static boolean wants(boolean recap) {
        return recap ? skipRecaps() : skipIntros();
    }

    /**
     * True the first time {@code owner} offers {@code segment}, false after
     * that. A null owner is never remembered.
     */
    public static boolean claim(Object owner, Object segment) {
        if (owner == null) return true;
        synchronized (PRESSED) {
            Object last = PRESSED.get(owner);
            if (last != null && last.equals(segment)) return false;
            PRESSED.put(owner, segment);
            return true;
        }
    }

    /** Presses the app's Skip Intro button. */
    public static void clickIntro(Object view) {
        click(false, view);
    }

    /** Presses the app's Skip Recap button. */
    public static void clickRecap(Object view) {
        click(true, view);
    }

    public static void click(boolean recap, Object view) {
        if (!wants(recap) || !(view instanceof View)) return;
        final View button = (View) view;
        // A button offered twice in a row is pressed once.
        long now = SystemClock.uptimeMillis();
        synchronized (CLICKED) {
            Long last = CLICKED.get(button);
            if (last != null && now - last < CLICK_COOLDOWN_MS) return;
            CLICKED.put(button, now);
        }
        MAIN.postDelayed(() -> {
            try {
                if (button.isShown() && button.isEnabled()) {
                    button.performClick();
                    Log.i(TAG, "pressed skip " + (recap ? "recap" : "intro"));
                }
            } catch (Throwable t) {
                Log.w(TAG, "press failed", t);
            }
        }, PRESS_DELAY_MS);
    }

    /** Runs the app's own skip callback (a Kotlin Function0 or a Runnable). */
    public static void invoke(boolean recap, Object callback) {
        if (!wants(recap) || callback == null) return;
        MAIN.postDelayed(() -> run(callback), PRESS_DELAY_MS);
    }

    /** Runs {@code action} on the main thread after the show delay. */
    public static void post(Runnable action) {
        MAIN.postDelayed(() -> {
            try {
                action.run();
            } catch (Throwable t) {
                Log.w(TAG, "skip failed", t);
            }
        }, PRESS_DELAY_MS);
    }

    static void run(Object callback) {
        try {
            if (callback instanceof Runnable) {
                ((Runnable) callback).run();
                return;
            }
            Method invoke = callback.getClass().getMethod("invoke");
            invoke.setAccessible(true);
            invoke.invoke(callback);
            Log.i(TAG, "ran skip callback");
        } catch (Throwable t) {
            Log.w(TAG, "skip callback failed", t);
        }
    }
}
