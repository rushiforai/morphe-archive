package dev.roa.extension.github;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Arrays;
import java.util.List;

import app.morphe.extension.shared.Utils;

/**
 * Preferencias de Roa's Patches almacenadas directamente en "settings_preferences"
 * (el mismo archivo que usa SettingsFragment nativo de GitHub Mobile).
 * Nunca depende de Utils.getContext() en &lt;clinit&gt; para evitar NPE / ExceptionInInitializerError.
 */
@SuppressWarnings("unused")
public final class RoaSettings {
    public static final String PREFS_NAME = "settings_preferences";

    private static volatile Context appContext;

    // Claves de parches que se inyectan en getIncludedSettings() durante finalize.
    public static final String FEATURE_DOCK = "roa_dock_enabled";
    public static final String FEATURE_TRENDING = "roa_trending_enabled";
    public static final String FEATURE_WEB_BRIDGE = "roa_web_bridge_enabled";
    public static final String FEATURE_DEVTOOLS = "roa_devtools_enabled";
    public static final String FEATURE_PRIVACY = "roa_disable_analytics";

    // Dock flotante TUI (opcional, desactivado por defecto)
    public static final BoolPref DOCK_ENABLED = new BoolPref(FEATURE_DOCK, true);
    public static final BoolPref DOCK_COMPACT = new BoolPref("roa_dock_compact", true);
    public static final StringPref DOCK_POSITION = new StringPref("roa_dock_position", "bottom_right");

    // Feed Trending & Discovery integrado en Explore -> Trending
    public static final BoolPref TRENDING_ENABLED = new BoolPref(FEATURE_TRENDING, true);
    public static final StringPref TRENDING_SOURCE = new StringPref("roa_trending_source", "github_trending");
    public static final StringPref TRENDING_PERIOD = new StringPref("roa_trending_period", "daily");
    public static final StringPref TRENDING_LANGUAGE = new StringPref("roa_trending_language", "all");

    // Puente a funciones web en menús nativos y WebViewActivity
    public static final BoolPref WEB_BRIDGE_ENABLED = new BoolPref(FEATURE_WEB_BRIDGE, true);
    public static final BoolPref REPO_MENU_ENABLED = new BoolPref("roa_repo_menu_enabled", true);
    public static final BoolPref WEB_MOCHA_CSS = new BoolPref("roa_web_mocha_css", true);
    public static final BoolPref WEB_DESKTOP_UA = new BoolPref("roa_web_desktop_ua", false);
    public static final StringPref LAST_REPO = new StringPref("roa_last_repo", "torvalds/linux");

    // Privacidad / bloqueo de telemetría interna de GitHub Mobile
    public static final BoolPref DISABLE_ANALYTICS = new BoolPref(FEATURE_PRIVACY, true);

    // Acceso rápido a Developer / Testing Settings internos
    public static final BoolPref DEVTOOLS_ENABLED = new BoolPref(FEATURE_DEVTOOLS, false);

    public static void init(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        appContext = app != null ? app : context;
    }

    public static boolean shouldBlockAnalytics(Context context) {
        try {
            if (context != null) {
                init(context);
            }
            return isFeaturePatched(FEATURE_PRIVACY) && DISABLE_ANALYTICS.get();
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static SharedPreferences prefs() {
        Context ctx = appContext;
        if (ctx == null) {
            try {
                ctx = Utils.getContext();
                if (ctx != null) {
                    appContext = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
                    ctx = appContext;
                }
            } catch (Throwable ignored) {
                return null;
            }
        }
        if (ctx == null) return null;
        try {
            return ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static final class BoolPref {
        public final String key;
        public final boolean defaultValue;

        BoolPref(String key, boolean defaultValue) {
            this.key = key;
            this.defaultValue = defaultValue;
        }

        public boolean get() {
            SharedPreferences sp = prefs();
            if (sp == null) return defaultValue;
            try {
                return sp.getBoolean(key, defaultValue);
            } catch (Throwable ignored) {
                return defaultValue;
            }
        }

        public void save(boolean value) {
            SharedPreferences sp = prefs();
            if (sp == null) return;
            try {
                sp.edit().putBoolean(key, value).apply();
            } catch (Throwable ignored) {
            }
        }
    }

    public static final class StringPref {
        public final String key;
        public final String defaultValue;

        StringPref(String key, String defaultValue) {
            this.key = key;
            this.defaultValue = defaultValue;
        }

        public String get() {
            SharedPreferences sp = prefs();
            if (sp == null) return defaultValue;
            try {
                String value = sp.getString(key, defaultValue);
                return value != null ? value : defaultValue;
            } catch (Throwable ignored) {
                return defaultValue;
            }
        }

        public void save(String value) {
            SharedPreferences sp = prefs();
            if (sp == null || value == null) return;
            try {
                sp.edit().putString(key, value).apply();
            } catch (Throwable ignored) {
            }
        }
    }

    /**
     * Reescrito en tiempo de parcheo (finalize) con la lista separada por comas de
     * las claves de los parches realmente aplicados.
     */
    private static String getIncludedSettings() {
        return "";
    }

    public static boolean isFeaturePatched(String featureKey) {
        String raw = getIncludedSettings();
        if (raw == null || raw.isEmpty()) {
            return false;
        }
        List<String> keys = Arrays.asList(raw.split(","));
        return keys.contains(featureKey);
    }

    public static String nextValue(String current, String[] options) {
        for (int i = 0; i < options.length; i++) {
            if (options[i].equals(current)) {
                return options[(i + 1) % options.length];
            }
        }
        return options[0];
    }

    private RoaSettings() {
    }
}
