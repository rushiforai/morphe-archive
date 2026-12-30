package app.southstar21.extension.shared.liquidglass;

import android.animation.ValueAnimator;
import android.content.Context;
import android.os.Build;
import android.os.PowerManager;
import android.provider.Settings;
import android.util.Log;

/**
 * Whether the glass may melt (Jelly mode), asked as a motion starts rather than on every frame:
 * not on Android versions without what it needs, with Android's animations removed, in battery
 * saver, or once something in it failed. Without it the glass moves and draws as it always has.
 */
public final class Jelly {
    /** Something threw: the ordinary drawing for as long as the app runs. */
    private static volatile boolean failed;

    private Jelly() {
    }

    /** The Android version has what it takes: views fading by a second alpha, not the app's own (10). */
    public static boolean supported() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q;
    }

    public static boolean failed() {
        return failed;
    }

    public static void fail(String tag, Throwable t) {
        failed = true;
        Log.e(tag, "Jelly mode failed, the glass goes on without it", t);
    }

    /** Whether a motion starting now may melt, with the setting {@code on}. */
    public static boolean allowed(Context context, boolean on) {
        return on && !failed && supported() && animates(context) && !saving(context);
    }

    /** Android's "Remove animations" is off. */
    public static boolean animates(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !ValueAnimator.areAnimatorsEnabled()) return false;
        try {
            return context == null || Settings.Global.getFloat(context.getContentResolver(),
                    Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f;
        } catch (RuntimeException e) {
            return true;
        }
    }

    public static boolean saving(Context context) {
        try {
            PowerManager power = context == null ? null
                    : (PowerManager) context.getSystemService(Context.POWER_SERVICE);
            return power != null && power.isPowerSaveMode();
        } catch (RuntimeException e) {
            return false;
        }
    }
}
