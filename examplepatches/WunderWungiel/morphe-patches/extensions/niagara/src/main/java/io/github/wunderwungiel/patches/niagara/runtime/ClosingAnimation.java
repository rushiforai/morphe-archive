package io.github.wunderwungiel.patches.niagara.runtime;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Process;
import android.provider.Settings;
import android.util.Log;

/**
 * Ends One UI's closing animation by setting the system's animator scale to 0 for a moment.
 *
 * <p>An app started during that animation stays hidden until it ends. This needs WRITE_SECURE_SETTINGS, which
 * only adb or Shizuku can grant, see {@link TouchSetup}; without it nothing happens. The normal scale is saved
 * first, so that it can be restored after a crash.
 */
final class ClosingAnimation {
    private static final String TAG = "NiagaraClosingAnimation";
    private static final String PERMISSION = "android.permission.WRITE_SECURE_SETTINGS";
    private static final String SCALE = Settings.Global.ANIMATOR_DURATION_SCALE;
    private static final String PREFERENCES = "wunder_closing_animation";

    private ClosingAnimation() {
    }

    /** Returns false when the animation cannot be ended. After true, {@link #restore} must follow. */
    static boolean end(Context context) {
        try {
            if (context.checkPermission(PERMISSION, Process.myPid(), Process.myUid())
                    != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
            float scale = getScale(context);
            return scale > 0f
                    && preferences(context).edit().putFloat(SCALE, scale).commit()
                    && putScale(context, 0f);
        } catch (Throwable error) {
            Log.w(TAG, "Cannot end the animation", error);
            return false;
        }
    }

    /** Puts the saved scale back, unless it was changed in the meantime. Does nothing when none is saved. */
    static void restore(Context context) {
        try {
            SharedPreferences preferences = preferences(context);
            float scale = preferences.getFloat(SCALE, 0f);
            if (scale <= 0f) {
                return;
            }
            if (getScale(context) != 0f || putScale(context, scale)) {
                preferences.edit().remove(SCALE).apply();
            }
        } catch (Throwable error) {
            // The saved scale stays, so the next call tries again.
            Log.w(TAG, "Cannot restore the animator scale", error);
        }
    }

    private static float getScale(Context context) {
        return Settings.Global.getFloat(context.getContentResolver(), SCALE, 1f);
    }

    private static boolean putScale(Context context, float scale) {
        return Settings.Global.putFloat(context.getContentResolver(), SCALE, scale);
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }
}
