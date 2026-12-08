package app.onlynazril.extension.tiktok.flags;

import android.content.Context;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import app.onlynazril.extension.tiktok.internal.AppContext;
import app.onlynazril.extension.tiktok.internal.Debug;
import app.onlynazril.extension.tiktok.settings.FeatureFlagSettings;

/**
 * AB feature-flag overrides, set in Tweaks and read by every getter of TikTok's AB class.
 * <p>
 * TikTok reads its flags through one class with a getter per type. Each getter is hooked at its
 * {@code return}, so the value the app computed arrives here, the override (if any) replaces it,
 * and the key is recorded for the picker. Without an override the app's own value is returned
 * unchanged, which is the default state: no override is set until one is added in Tweaks.
 * <p>
 * Every read is also recorded, so the picker can list the flags TikTok actually asks for. The
 * recording is a map update; the disk write is throttled inside
 * {@link FeatureFlagSettings#recordSeen}.
 * <p>
 * These methods are hooked on getters that TikTok calls while it draws, so none of them is
 * {@code synchronized} any more. The two pieces of shared state are a {@link ConcurrentHashMap} and
 * the settings class, and the latter synchronises itself: a monitor on this class only made every
 * attribute read on every thread wait behind the slowest one. The value is also only stringified
 * when there is an override to compare it against, and a flag that is not overridden leaves the
 * map alone after its first read.
 */
public final class FeatureFlags {
    /** One line per key and answer, so a getter read every frame does not flood the log. */
    private static final Map<String, String> LOGGED = new ConcurrentHashMap<>();

    /** The last value each key answered, so an unchanged repeat skips the settings write. */
    private static final Map<String, String> LAST_VALUE = new ConcurrentHashMap<>();

    private FeatureFlags() {}

    public static boolean overrideBoolean(String key, boolean appValue) {
        String override = record("b", key, appValue);
        Boolean parsed = parseBoolean(override);
        return parsed != null ? parsed : appValue;
    }

    public static int overrideInt(String key, int appValue) {
        String override = record("i", key, appValue);
        if (override == null) return appValue;
        try {
            return Integer.parseInt(override.trim());
        } catch (NumberFormatException ignored) {
            return appValue;
        }
    }

    public static long overrideLong(String key, long appValue) {
        String override = record("j", key, appValue);
        if (override == null) return appValue;
        try {
            return Long.parseLong(override.trim());
        } catch (NumberFormatException ignored) {
            return appValue;
        }
    }

    public static float overrideFloat(String key, float appValue) {
        String override = record("f", key, appValue);
        if (override == null) return appValue;
        try {
            return Float.parseFloat(override.trim());
        } catch (NumberFormatException ignored) {
            return appValue;
        }
    }

    public static double overrideDouble(String key, double appValue) {
        String override = record("d", key, appValue);
        if (override == null) return appValue;
        try {
            return Double.parseDouble(override.trim());
        } catch (NumberFormatException ignored) {
            return appValue;
        }
    }

    public static String overrideString(String key, String appValue) {
        String override = record("s", key, appValue);
        return override != null ? override : appValue;
    }

    /**
     * One of the raw getters, which return the parsed value as an {@code Object}. The runtime class
     * says which typed override applies, so the answer keeps the type the caller expects. A value
     * that is not a supported scalar is listed but never replaced.
     */
    public static Object overrideObject(String key, Object appValue) {
        String type = objectType(appValue);
        if (type == null) {
            record("o", key, appValue);
            return appValue;
        }
        String override = record(type, key, appValue);
        if (override == null) return appValue;
        try {
            switch (type) {
                case "b":
                    Boolean flag = parseBoolean(override);
                    return flag != null ? flag : appValue;
                case "i":
                    return Integer.parseInt(override.trim());
                case "j":
                    return Long.parseLong(override.trim());
                case "f":
                    return Float.parseFloat(override.trim());
                case "d":
                    return Double.parseDouble(override.trim());
                default:
                    return override;
            }
        } catch (NumberFormatException ignored) {
            return appValue;
        }
    }

    /** The stored type of a boxed value, or null for anything that is not a scalar. */
    private static String objectType(Object value) {
        if (value instanceof Boolean) return "b";
        if (value instanceof Integer) return "i";
        if (value instanceof Long) return "j";
        if (value instanceof Float) return "f";
        if (value instanceof Double) return "d";
        if (value instanceof String) return "s";
        return null;
    }

    /** Records the read and returns the override text, or null when the app's value stands. */
    private static String record(String type, String key, Object value) {
        if (key == null || key.isEmpty()) return null;
        Context ctx = AppContext.get();
        if (ctx != null) {
            // The picker wants the last value the app asked for, so a changed value is still
            // written. What this skips is the repeat: a getter read every frame with the same answer
            // used to build a string and take the settings monitor on every read.
            String text = String.valueOf(value);
            if (!text.equals(LAST_VALUE.put(key, text))) {
                FeatureFlagSettings.recordSeen(ctx, type, key, text);
            }
        }
        String override = FeatureFlagSettings.override(key);
        if (override == null) return null;
        String stamp = value + " -> " + override;
        if (!stamp.equals(LOGGED.put(key, stamp))) {
            Debug.print("flags: " + type + " " + key + " = " + stamp);
        }
        return override;
    }

    private static Boolean parseBoolean(String value) {
        if (value == null) return null;
        String text = value.trim().toLowerCase();
        if (text.equals("true") || text.equals("1") || text.equals("on") || text.equals("yes")) {
            return Boolean.TRUE;
        }
        if (text.equals("false") || text.equals("0") || text.equals("off") || text.equals("no")) {
            return Boolean.FALSE;
        }
        return null;
    }
}
