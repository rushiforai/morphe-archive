package io.github.wertos97.extension.mapads;

import android.content.Context;
import android.util.Log;

import java.lang.reflect.Method;

/**
 * Permanently disables Waze's sponsored/advertising map pins for the whole application.
 * Used by the standalone HideMapAds patch; does not touch HUD UI or routing.
 */
public final class HideMapAds {
    private static final String TAG = "HideMapAds";

    private static final String[] BOOL_KEYS = {
            "CONFIG_VALUE_GOOGLE_ADS_FEATURE_ENABLED",
            "CONFIG_VALUE_GOOGLE_ADS_FAKE_ADS_ENABLED",
            "CONFIG_VALUE_GOOGLE_ADS_DISCOVERY_PINS_ENABLED",
            "CONFIG_VALUE_GOOGLE_ADS_IN_CAR_ENABLED",
    };

    private static final String[] LONG_KEYS = {
            "CONFIG_VALUE_GOOGLE_ADS_MAX_CONCURRENT_PINS",
            "CONFIG_VALUE_GOOGLE_ADS_IN_CAR_MAX_CONCURRENT_PINS",
    };

    private HideMapAds() {
    }

    public static void install(Context context) {
        try {
            int changed = 0;
            for (String name : BOOL_KEYS) {
                if (setBool(name, false)) changed++;
            }
            for (String name : LONG_KEYS) {
                if (setLong(name, 0L)) changed++;
            }
            Log.i(TAG, "map ads disabled (config changes=" + changed + ")");
        } catch (Throwable t) {
            Log.e(TAG, "HideMapAds.install failed", t);
        }
    }

    private static Object configKey(String name) throws Exception {
        Class<?> values = Class.forName("com.waze.config.ConfigValues");
        return values.getField(name).get(null);
    }

    private static Object readConfig(Object key) throws Exception {
        return key.getClass().getMethod("b").invoke(key);
    }

    private static void writeConfig(Object key, Object value, Class<?> paramType) throws Exception {
        try {
            key.getClass().getMethod("d", paramType).invoke(key, value);
        } catch (NoSuchMethodException missing) {
            key.getClass().getMethod("d", Object.class).invoke(key, value);
        }
    }

    private static boolean setBool(String name, boolean desired) {
        try {
            Object key = configKey(name);
            Object before = readConfig(key);
            if (before instanceof Boolean && ((Boolean) before).booleanValue() == desired) return false;
            writeConfig(key, Boolean.valueOf(desired), Boolean.class);
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "failed to set " + name + "=" + desired, t);
            return false;
        }
    }

    private static boolean setLong(String name, long desired) {
        try {
            Object key = configKey(name);
            Object before = readConfig(key);
            if (before instanceof Number && ((Number) before).longValue() == desired) return false;
            writeConfig(key, Long.valueOf(desired), Long.class);
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "failed to set " + name + "=" + desired, t);
            return false;
        }
    }
}
