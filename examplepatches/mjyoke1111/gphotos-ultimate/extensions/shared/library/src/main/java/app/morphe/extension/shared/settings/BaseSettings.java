package app.morphe.extension.shared.settings;

import android.content.Context;
import android.content.SharedPreferences;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;

/**
 * Runtime debug & diagnostic preferences stored in {@code morphe_prefs}.
 */
public final class BaseSettings {
    private static final String PREFS_NAME = "morphe_prefs";

    public static final BoolPref DEBUG = new BoolPref("morphe_debug", false);
    public static final BoolPref DEBUG_STACKTRACE = new BoolPref("morphe_debug_stacktrace", false);
    public static final BoolPref DEBUG_TOAST_ON_ERROR = new BoolPref("morphe_debug_toast_on_error", false);
    public static final LongPref FIRST_TIME_APP_LAUNCHED = new LongPref("morphe_last_time_app_was_launched", -1L);

    private BaseSettings() {}

    static SharedPreferences prefs() {
        Context ctx = Utils.getContext();
        return ctx == null ? null : ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    static {
        try {
            if (FIRST_TIME_APP_LAUNCHED.get() < 0) {
                Logger.printInfo(() -> "First launch of installation with no prior app data");
                FIRST_TIME_APP_LAUNCHED.save(System.currentTimeMillis());
            }
        } catch (Throwable ignored) {}
    }

    public static final class BoolPref {
        public final String key;
        public final boolean defaultValue;
        private volatile boolean value;
        private volatile boolean loaded;

        BoolPref(String key, boolean defaultValue) {
            this.key = key;
            this.defaultValue = defaultValue;
            this.value = defaultValue;
        }

        public boolean get() {
            if (!loaded) {
                SharedPreferences sp = prefs();
                if (sp != null) {
                    try {
                        value = sp.getBoolean(key, defaultValue);
                    } catch (ClassCastException ignored) {
                        value = defaultValue;
                    }
                    loaded = true;
                }
            }
            return value;
        }

        public void save(boolean newValue) {
            value = newValue;
            loaded = true;
            SharedPreferences sp = prefs();
            if (sp != null) {
                SharedPreferences.Editor ed = sp.edit();
                if (newValue == defaultValue) ed.remove(key);
                else ed.putBoolean(key, newValue);
                ed.apply();
            }
        }
    }

    public static final class LongPref {
        public final String key;
        public final long defaultValue;
        private volatile long value;
        private volatile boolean loaded;

        LongPref(String key, long defaultValue) {
            this.key = key;
            this.defaultValue = defaultValue;
            this.value = defaultValue;
        }

        public long get() {
            if (!loaded) {
                SharedPreferences sp = prefs();
                if (sp != null) {
                    try {
                        value = sp.getLong(key, defaultValue);
                    } catch (ClassCastException ex) {
                        try {
                            String raw = sp.getString(key, null);
                            value = raw != null ? Long.parseLong(raw) : defaultValue;
                        } catch (Throwable ignored) {
                            value = defaultValue;
                        }
                    }
                    loaded = true;
                }
            }
            return value;
        }

        public void save(long newValue) {
            value = newValue;
            loaded = true;
            SharedPreferences sp = prefs();
            if (sp != null) {
                SharedPreferences.Editor ed = sp.edit();
                if (newValue == defaultValue) ed.remove(key);
                else ed.putLong(key, newValue);
                ed.apply();
            }
        }
    }
}
