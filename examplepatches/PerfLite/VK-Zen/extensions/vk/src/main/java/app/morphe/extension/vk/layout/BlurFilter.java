package app.morphe.extension.vk.layout;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

public final class BlurFilter {

    private static final String TAG = "MorpheBlurFilter";
    public static final String KEY_DISABLE_MODAL_BLUR = "pref_disable_modal_blur";
    public static final String KEY_BLUR_DOWNSCALE = "pref_blur_downscale";

    private BlurFilter() {}

    public static boolean isDisableModalBlurEnabled() {
        try {
            SharedPreferences prefs = NavigationFilter.getPrefs(null);
            return prefs != null && prefs.getBoolean(KEY_DISABLE_MODAL_BLUR, false);
        } catch (Throwable t) {
            Log.e(TAG, "Error reading disable-modal-blur preference", t);
            return false;
        }
    }

    public static void setDisableModalBlurEnabled(Context context, boolean enabled) {
        try {
            SharedPreferences prefs = NavigationFilter.getPrefs(context);
            if (prefs != null) {
                prefs.edit().putBoolean(KEY_DISABLE_MODAL_BLUR, enabled).commit();
            }
        } catch (Throwable t) {
            Log.e(TAG, "Error saving disable-modal-blur preference", t);
        }
    }

    public static boolean isBlurDownscaleEnabled() {
        try {
            SharedPreferences prefs = NavigationFilter.getPrefs(null);
            return prefs != null && prefs.getBoolean(KEY_BLUR_DOWNSCALE, false);
        } catch (Throwable t) {
            Log.e(TAG, "Error reading blur-downscale preference", t);
            return false;
        }
    }

    public static void setBlurDownscaleEnabled(Context context, boolean enabled) {
        try {
            SharedPreferences prefs = NavigationFilter.getPrefs(context);
            if (prefs != null) {
                prefs.edit().putBoolean(KEY_BLUR_DOWNSCALE, enabled).commit();
            }
        } catch (Throwable t) {
            Log.e(TAG, "Error saving blur-downscale preference", t);
        }
    }

    /**
     * Returns true when blur should be suppressed for the given DesignBlurSurface
     * (BACKDROP or MODAL), leaving top/bottom BAR surfaces intact.
     */
    public static boolean shouldBlockSurface(Object surface) {
        if (surface == null || !isDisableModalBlurEnabled()) {
            return false;
        }
        String name = (surface instanceof Enum) ? ((Enum<?>) surface).name() : surface.toString();
        return "BACKDROP".equals(name) || "MODAL".equals(name);
    }

    /**
     * Raises VK's blur downscale divisor (higher = smaller GPU buffer = faster).
     */
    public static float adjustScaleFactor(float original) {
        if (!isBlurDownscaleEnabled()) {
            return original;
        }
        return Math.max(original, 2.0f);
    }
}
