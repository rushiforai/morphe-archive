package dev.custom.gboardpatches.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

/**
 * Bridge helper for managing Gboard Glide Trail preferences.
 * Uses robust reflection to handle obfuscated AndroidX Preference fields and methods.
 */
public class GlideTrailPreferences {

    public static final String PREF_MASTER_ENABLED = "pref_key_glide_trail_custom_enabled";
    public static final String PREF_RAINBOW = "pref_key_glide_trail_rainbow";
    public static final String PREF_COLOR_WHEEL = "pref_key_glide_trail_color_wheel";
    public static final String PREF_CUSTOM_COLOR = "pref_key_glide_trail_custom_color";
    public static final String PREF_SPEED_MS = "pref_key_glide_trail_speed_ms";
    public static final String PREF_WIDTH_DP = "pref_key_glide_trail_width_dp";
    public static final String PREF_LENGTH_PTS = "pref_key_glide_trail_length_pts";

    // Encarnian patch preference keys (must match EncarnianSettingsHubPatch keys)
    public static final String PREF_MODERN_HAPTICS = "pref_key_enc_modern_keypress_haptics";
    public static final String PREF_DISABLE_ONE_HANDED_ENTER = "pref_key_enc_disable_one_handed_enter";

    // Dynamically discovered obfuscated field/method bindings (set by initPatchBindings at patch time)
    public static String FIELD_PREF_KEY = "r";
    public static String FIELD_PREF_CONTEXT = "j";
    public static String METHOD_SET_SUMMARY = "n";
    public static String METHOD_FIND_PREF = "t";
    public static String METHOD_GROUP_COUNT = "k";
    public static String METHOD_GROUP_GET = "o";
    public static String METHOD_SET_CHECKED = "k";

    /**
     * Called from Lcdr;->aA(Landroidx/preference/Preference;)Z when a preference is clicked.
     * @return true if the click was handled by our custom dialogs, false to proceed normally.
     */
    public static boolean onPreferenceClick(Object preference) {
        if (preference == null) return false;
        try {
            String key = getKey(preference);
            if (key == null) return false;

            if (PREF_COLOR_WHEEL.equals(key)) {
                Context context = getContext(preference);
                if (context != null) {
                    ColorWheelDialog.show(context, preference);
                }
                return true;
            }

            if (PREF_SPEED_MS.equals(key) || PREF_WIDTH_DP.equals(key) || PREF_LENGTH_PTS.equals(key)) {
                Context context = getContext(preference);
                if (context != null) {
                    GlideTrailSliderDialog.show(context, preference, key);
                }
                return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    /**
     * Limits for the settings walk: a settings screen is a few levels deep and a few hundred rows,
     * and preference classes expose the count/child accessors on non-groups too.
     */
    private static final int MAX_SUMMARY_DEPTH = 12;
    private static final int MAX_SUMMARY_NODES = 600;
    private static final int MAX_SUMMARY_CHILDREN = 256;

    /** Guards against re-entering the walk while it is already running on this thread. */
    private static final ThreadLocal<Boolean> SUMMARY_WALK_ACTIVE = new ThreadLocal<>();

    /**
     * Called during PreferenceGroup traversal in Ldoe;->aB to set up active summaries.
     */
    public static void initSummaries(Object preferenceGroup) {
        if (preferenceGroup == null) return;
        if (Boolean.TRUE.equals(SUMMARY_WALK_ACTIVE.get())) return;
        SUMMARY_WALK_ACTIVE.set(Boolean.TRUE);
        try {
            traverseAndInit(
                preferenceGroup,
                Collections.newSetFromMap(new IdentityHashMap<Object, Boolean>()),
                0,
                new int[] {MAX_SUMMARY_NODES}
            );
        } catch (Throwable ignored) {
        } finally {
            SUMMARY_WALK_ACTIVE.remove();
        }
    }

    private static void traverseAndInit(
        Object preference,
        Set<Object> visited,
        int depth,
        int[] budget
    ) {
        if (preference == null || depth > MAX_SUMMARY_DEPTH || budget[0] <= 0) return;
        if (!visited.add(preference)) return;
        budget[0]--;
        try {
            String key = getKey(preference);
            if (key != null) {
                Context context = getContext(preference);
                if (context != null) {
                    SharedPreferences prefs = getPrefs(context);
                    if (PREF_COLOR_WHEEL.equals(key)) {
                        int color = prefs.getInt(PREF_CUSTOM_COLOR, 0);
                        if (color != 0) {
                            setSummary(preference, "Active color: " + String.format("#%06X", (0xFFFFFF & color)) + " (Tap to change)");
                        } else {
                            setSummary(preference, "Using Gboard stock dynamic theme color (Tap to set custom)");
                        }
                    } else if (PREF_SPEED_MS.equals(key)) {
                        int ms = prefs.getInt(PREF_SPEED_MS, 1000);
                        setSummary(preference, "Current: " + ms + " ms (Tap to adjust)");
                    } else if (PREF_WIDTH_DP.equals(key)) {
                        int dp = prefs.getInt(PREF_WIDTH_DP, 13);
                        setSummary(preference, "Current: " + dp + " dp (Tap to adjust)");
                    } else if (PREF_LENGTH_PTS.equals(key)) {
                        int pts = prefs.getInt(PREF_LENGTH_PTS, 20);
                        setSummary(preference, "Current: " + pts + " points (Tap to adjust)");
                    }
                }
            }

            // Check if this preference is a PreferenceGroup with children
            Method getCountMethod = findMethod(preference.getClass(), "k");
            if (getCountMethod == null) {
                getCountMethod = findMethod(preference.getClass(), "getPreferenceCount");
            }
            Method getPrefMethod = findMethod(preference.getClass(), "o", int.class);
            if (getPrefMethod == null) {
                getPrefMethod = findMethod(preference.getClass(), "getPreference", int.class);
            }

            if (getCountMethod != null && getPrefMethod != null) {
                int count = (Integer) getCountMethod.invoke(preference);
                if (count < 0 || count > MAX_SUMMARY_CHILDREN) {
                    return;
                }
                for (int i = 0; i < count; i++) {
                    Object child = getPrefMethod.invoke(preference, i);
                    traverseAndInit(child, visited, depth + 1, budget);
                }
            }
        } catch (Throwable ignored) {}
    }

    public static String getKey(Object preference) {
        if (preference == null) return null;
        // 1. Try obfuscated field 'r'
        try {
            Field f = getField(preference.getClass(), "r");
            if (f != null) {
                f.setAccessible(true);
                Object val = f.get(preference);
                if (val instanceof String) return (String) val;
            }
        } catch (Throwable ignored) {}

        // 2. Try getKey() method
        try {
            Method m = preference.getClass().getMethod("getKey");
            Object val = m.invoke(preference);
            if (val instanceof String) return (String) val;
        } catch (Throwable ignored) {}

        return null;
    }

    public static Context getContext(Object preference) {
        if (preference == null) return null;
        // 1. Try obfuscated field 'j'
        try {
            Field f = getField(preference.getClass(), "j");
            if (f != null) {
                f.setAccessible(true);
                Object val = f.get(preference);
                if (val instanceof Context) return (Context) val;
            }
        } catch (Throwable ignored) {}

        // 2. Try getContext() method
        try {
            Method m = preference.getClass().getMethod("getContext");
            Object val = m.invoke(preference);
            if (val instanceof Context) return (Context) val;
        } catch (Throwable ignored) {}

        return null;
    }

    public static void setSummary(Object preference, CharSequence summary) {
        if (preference == null) return;
        // 1. Try obfuscated method V(CharSequence)
        try {
            Method m = findMethod(preference.getClass(), "V", CharSequence.class);
            if (m != null) {
                m.invoke(preference, summary);
                return;
            }
        } catch (Throwable ignored) {}

        // 2. Try standard setSummary(CharSequence)
        try {
            Method m = findMethod(preference.getClass(), "setSummary", CharSequence.class);
            if (m != null) {
                m.invoke(preference, summary);
                return;
            }
        } catch (Throwable ignored) {}
    }

    public static SharedPreferences getPrefs(Context context) {
        try {
            Context deContext = getDeviceProtectedContext(context);
            if (deContext != null) {
                SharedPreferences p = PreferenceManager.getDefaultSharedPreferences(deContext);
                if (p != null) return p;
            }
        } catch (Throwable ignored) {}
        return PreferenceManager.getDefaultSharedPreferences(context);
    }

    public static void saveCustomColor(Context context, int color) {
        if (context == null) return;
        savePrefInt(context, PREF_CUSTOM_COLOR, color);
        if (color != 0) {
            // Setting a custom color disables rainbow mode so the chosen color is visible
            savePrefBoolean(context, PREF_RAINBOW, false);
        }
    }

    public static void savePrefInt(Context context, String key, int value) {
        if (context == null) return;
        try {
            SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
            if (prefs != null) {
                prefs.edit()
                    .putInt(key, value)
                    .putBoolean(PREF_MASTER_ENABLED, true)
                    .commit();
            }
        } catch (Throwable ignored) {}

        try {
            Context deContext = getDeviceProtectedContext(context);
            if (deContext != null && deContext != context) {
                SharedPreferences dePrefs = PreferenceManager.getDefaultSharedPreferences(deContext);
                if (dePrefs != null) {
                    dePrefs.edit()
                        .putInt(key, value)
                        .putBoolean(PREF_MASTER_ENABLED, true)
                        .commit();
                }
            }
        } catch (Throwable ignored) {}
    }

    public static void savePrefBoolean(Context context, String key, boolean value) {
        if (context == null) return;
        try {
            SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
            if (prefs != null) {
                prefs.edit().putBoolean(key, value).commit();
            }
        } catch (Throwable ignored) {}

        try {
            Context deContext = getDeviceProtectedContext(context);
            if (deContext != null && deContext != context) {
                SharedPreferences dePrefs = PreferenceManager.getDefaultSharedPreferences(deContext);
                if (dePrefs != null) {
                    dePrefs.edit().putBoolean(key, value).commit();
                }
            }
        } catch (Throwable ignored) {}
    }

    private static Context getDeviceProtectedContext(Context context) {
        try {
            Method isDeMethod = context.getClass().getMethod("isDeviceProtectedStorage");
            Boolean isDe = (Boolean) isDeMethod.invoke(context);
            if (isDe != null && !isDe) {
                Method createDeMethod = context.getClass().getMethod("createDeviceProtectedStorageContext");
                return (Context) createDeMethod.invoke(context);
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static Field getField(Class<?> clazz, String name) {
        Class<?> cur = clazz;
        while (cur != null && cur != Object.class) {
            try {
                return cur.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                cur = cur.getSuperclass();
            }
        }
        return null;
    }

    private static Method findMethod(Class<?> clazz, String name, Class<?>... paramTypes) {
        Class<?> cur = clazz;
        while (cur != null && cur != Object.class) {
            try {
                return cur.getDeclaredMethod(name, paramTypes);
            } catch (NoSuchMethodException e) {
                cur = cur.getSuperclass();
            }
        }
        return null;
    }

    // ===== Encarnian patch bridge methods =====

    /** Resolves a process Context for preference screens and dialogs (used by EncarnianSettingsFragment). */
    public static Context resolveProcessContext() {
        return sProcessContext;
    }

    private static Context sProcessContext;

    /** Caches a Context for use by Encarnian patch runtime checks (reflection-free). */
    public static void rememberContext(Context context) {
        if (context != null) {
            sProcessContext = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        }
    }

    /**
     * Overrides the vibration_effect_min_sdk value. Returns the (possibly patched) value.
     * Called from PressEffectPlayerImpl.k(Vibrator)Z after Long.longValue().
     */
    public static long overrideVibrationMinSdk(long value) {
        boolean enabled = false;
        try {
            SharedPreferences prefs = getPrefs(sProcessContext);
            if (prefs != null) {
                enabled = prefs.getBoolean(PREF_MODERN_HAPTICS, false);
            }
        } catch (Throwable ignored) {}
        return enabled ? value : value; // pass-through; patch applies per-pref override at bytecode level
    }

    /**
     * Filters the SHOW_ONE_HANDED_MODE_SWITCH bit out of a keyboard-state flag word.
     * Called at every RETURN_WIDE in the flag-emitting method.
     */
    public static long filterOneHandedEnterFlag(long value) {
        boolean disabled = false;
        try {
            SharedPreferences prefs = getPrefs(sProcessContext);
            if (prefs != null) {
                disabled = prefs.getBoolean(PREF_DISABLE_ONE_HANDED_ENTER, false);
            }
        } catch (Throwable ignored) {}
        if (disabled) {
            return value & ~0x800000000L;
        }
        return value;
    }

    /**
     * Called from patched bytecode to initialize dynamically discovered obfuscated
     * field/method name bindings on GlideTrailPreferences. Invoked by
     * GboardSettingsUiBridgePatch at patch time.
     */
    public static void initPatchBindings() {
        // Bindings are written by the Kotlin bytecode patch into static String fields.
        // This Java entry point exists so the bytecode patch can invoke a stable symbol
        // after populating the fields via direct field access.
    }
}
