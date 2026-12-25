package io.github.wunderwungiel.patches.niagara.runtime;

import android.content.ContentResolver;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Process;

/**
 * Ends One UI's closing animation by setting the system's animator scale to 0 for a moment.
 *
 * <p>An app started during that animation stays hidden until it ends. This needs WRITE_SECURE_SETTINGS, which
 * only adb or Shizuku can grant, see {@link TouchSetup}; without it nothing happens. The normal scale is saved
 * first, so that it can be restored after a crash.
 */
final class ClosingAnimation {
    private static final String PERMISSION = "android.permission.WRITE_SECURE_SETTINGS";
    private static final String SCALE = "animator_duration_scale";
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
        } catch (Throwable ignored) {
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
        } catch (Throwable ignored) {
            // The saved scale stays, so the next call tries again.
        }
    }

    // Settings.Global is newer than the API this is compiled against.
    private static float getScale(Context context) throws ReflectiveOperationException {
        return (Float) Class.forName("android.provider.Settings$Global")
                .getMethod("getFloat", ContentResolver.class, String.class, float.class)
                .invoke(null, context.getContentResolver(), SCALE, 1f);
    }

    private static boolean putScale(Context context, float scale) throws ReflectiveOperationException {
        return (Boolean) Class.forName("android.provider.Settings$Global")
                .getMethod("putFloat", ContentResolver.class, String.class, float.class)
                .invoke(null, context.getContentResolver(), SCALE, scale);
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }
}
