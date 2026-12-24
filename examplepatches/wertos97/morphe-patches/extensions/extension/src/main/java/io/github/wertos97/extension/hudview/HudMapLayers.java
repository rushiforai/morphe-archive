package io.github.wertos97.extension.hudview;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.lang.reflect.Method;
import java.util.Map;

/**
 * Temporarily overrides Waze map/config layers while HUD mode is active:
 * other Wazers, sponsored/ad pins, parking suggestion pins and approaching
 * permanent-hazard alert ripples. Original values are persisted in
 * hudview_runtime and restored on exit or after a crash (once Koin/config is ready).
 */
final class HudMapLayers {
    private static final String TAG = "HudView";
    private static final String PREFS = "hudview_runtime";
    private static final String KEY_ACTIVE = "maplayers_active_v2";

    private static final int TYPE_BOOL = 1;
    private static final int TYPE_LONG = 2;

    private static final class Override {
        final String name;
        final int type;
        final boolean boolValue;
        final long longValue;

        Override(String name, boolean value) {
            this.name = name;
            this.type = TYPE_BOOL;
            this.boolValue = value;
            this.longValue = 0L;
        }

        Override(String name, long value) {
            this.name = name;
            this.type = TYPE_LONG;
            this.boolValue = false;
            this.longValue = value;
        }
    }

    private static final Override[] OVERRIDES = {
            new Override("CONFIG_VALUE_MAP_SHOW_OTHER_WAZERS", false),
            // Sponsored / promoted map pins.
            new Override("CONFIG_VALUE_GOOGLE_ADS_FEATURE_ENABLED", false),
            new Override("CONFIG_VALUE_GOOGLE_ADS_FAKE_ADS_ENABLED", false),
            new Override("CONFIG_VALUE_GOOGLE_ADS_DISCOVERY_PINS_ENABLED", false),
            new Override("CONFIG_VALUE_GOOGLE_ADS_MAX_CONCURRENT_PINS", 0L),
            // Parking suggestion pins near the destination.
            new Override("CONFIG_VALUE_SUGGEST_PARKING_MAX_RESULTS", 0L),
            new Override("CONFIG_VALUE_SUGGEST_PARKING_PINS_APPROACH_METERS", 0L),
            new Override("CONFIG_VALUE_SUGGEST_PARKING_PINS_INNER_RADIUS_METERS", 0L),
            new Override("CONFIG_VALUE_SUGGEST_PARKING_PINS_INNER_MIN_RESULTS", 0L),
            // Approaching permanent-hazard alert glow/ripple in HUD view.
            new Override("CONFIG_VALUE_ALERTS_NEARING_TRIGGER_DISTANCE", 0L),
            new Override("CONFIG_VALUE_ALERTS_PERMANENT_HAZARD_ALERT_DISTANCE", 0L),
            new Override("CONFIG_VALUE_ALERTS_PERMANENT_HAZARD_ALERT_ACTIVATE_SILENTLY", true),
    };

    private HudMapLayers() {
    }

    static synchronized void enter(Context context) {
        try {
            SharedPreferences prefs = prefs(context);
            if (prefs == null) return;
            SharedPreferences.Editor edit = prefs.edit();
            boolean any = false;
            for (Override o : OVERRIDES) {
                try {
                    Object key = configKey(o.name);
                    if (key == null) continue;
                    String prefKey = prefKey(o.name);
                    if (o.type == TYPE_BOOL) {
                        if (!prefs.contains(prefKey)) {
                            edit.putBoolean(prefKey, (Boolean) readConfig(key));
                        }
                        if (writeConfig(key, Boolean.valueOf(o.boolValue), Boolean.class)) any = true;
                    } else {
                        if (!prefs.contains(prefKey)) {
                            edit.putLong(prefKey, (Long) readConfig(key));
                        }
                        if (writeConfig(key, Long.valueOf(o.longValue), Long.class)) any = true;
                    }
                } catch (Throwable t) {
                    Log.e(TAG, "map config override failed for " + o.name, t);
                }
            }
            if (any) edit.putBoolean(KEY_ACTIVE, true);
            edit.apply();
            Log.i(TAG, "map config overrides applied: " + any);
        } catch (Throwable t) {
            Log.e(TAG, "HudMapLayers.enter failed", t);
        }
    }

    static synchronized void restoreIfNeeded(Context context) {
        try {
            SharedPreferences prefs = prefs(context);
            if (prefs == null) return;
            Map<String, ?> all = prefs.getAll();
            if (all == null || all.isEmpty()) return;
            SharedPreferences.Editor edit = prefs.edit();
            int restored = 0;
            // Restore every persisted "mp2_" override, including keys left behind by
            // older builds whose override list changed between app updates.
            for (Map.Entry<String, ?> entry : all.entrySet()) {
                String prefKey = entry.getKey();
                if (prefKey == null || !prefKey.startsWith("mp2_")) continue;
                String name = prefKey.substring("mp2_".length());
                Object saved = entry.getValue();
                try {
                    Object key = configKey(name);
                    if (key == null) continue;
                    if (saved instanceof Boolean) {
                        if (writeConfig(key, saved, Boolean.class)) {
                            edit.remove(prefKey);
                            restored++;
                        }
                    } else if (saved instanceof Long) {
                        if (writeConfig(key, saved, Long.class)) {
                            edit.remove(prefKey);
                            restored++;
                        }
                    }
                } catch (Throwable t) {
                    Log.e(TAG, "map config restore failed for " + name, t);
                }
            }
            edit.remove(KEY_ACTIVE).apply();
            if (restored > 0 || all.containsKey(KEY_ACTIVE)) {
                Log.i(TAG, "map config overrides restored: " + restored);
            }
        } catch (Throwable t) {
            Log.e(TAG, "HudMapLayers.restore failed", t);
        }
    }

    private static String prefKey(String name) {
        return "mp2_" + name;
    }

    private static Object configKey(String name) throws Exception {
        Class<?> values = Class.forName("com.waze.config.ConfigValues");
        return values.getField(name).get(null);
    }

    private static Object readConfig(Object key) throws Exception {
        return key.getClass().getMethod("b").invoke(key);
    }

    private static boolean writeConfig(Object key, Object value, Class<?> paramType) {
        try {
            try {
                key.getClass().getMethod("d", paramType).invoke(key, value);
            } catch (NoSuchMethodException missing) {
                key.getClass().getMethod("d", Object.class).invoke(key, value);
            }
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "config write failed for " + key, t);
            return false;
        }
    }

    private static SharedPreferences prefs(Context context) {
        if (context == null) return null;
        try {
            return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        } catch (Throwable t) {
            return null;
        }
    }
}
