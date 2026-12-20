package dev.jason.gboardpatches.extension.keyboard;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import java.lang.ref.WeakReference;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public final class GboardLatinGlobeKeyIgnoreIntervalRuntime {
    private static final String TAG = "GboardPatches", LOG_PREFIX = "[gboard-latin-globe-18.5.4] ";
    private static final String TARGET_CLASS_NAME = "yrt", TARGET_FIELD_NAME = "h";
    private static final int MAX_FAILURE_LOGS = 3;
    private static final Map<ClassLoader, WeakReference<Handles>> HANDLES_BY_LOADER = new WeakHashMap<>();
    private static final AtomicInteger FAILURE_LOGS = new AtomicInteger();
    private static final SettingsSnapshot DISABLED_SETTINGS = new SettingsSnapshot(false, GboardLatinGlobeKeyIgnoreIntervalSettings.DEFAULT_INTERVAL_MS);
    private static volatile Context applicationContext;

    private GboardLatinGlobeKeyIgnoreIntervalRuntime() { }

    public static Object applyOverride(Object runtimeParams) { return applyOverride(runtimeParams, resolveContext()); }

    static Object applyOverride(Object runtimeParams, Context context) {
        if (runtimeParams == null || context == null) return runtimeParams;
        try {
            SettingsSnapshot settings = loadSettingsFailClosed(context); if (!settings.enabled) return runtimeParams;
            ClassLoader loader = context.getClassLoader(); if (loader == null) return runtimeParams;
            Handles h = handles(loader); if (runtimeParams.getClass() != h.targetClass) return runtimeParams;
            float configured = (float) settings.intervalMs;
            if (Float.compare(h.globeKeyIgnoreIntervalField.getFloat(runtimeParams), configured) == 0) return runtimeParams;
            h.globeKeyIgnoreIntervalField.setFloat(runtimeParams, configured);
            Log.i(TAG, LOG_PREFIX + "forced LatinIme.N() yrt.h globe key ignore interval to " + settings.intervalMs + "ms");
            return runtimeParams;
        } catch (Throwable failure) { logFailure("failed to override Latin globe key ignore interval", failure); return runtimeParams; }
    }

    private static SettingsSnapshot loadSettingsFailClosed(Context context) {
        try {
            SharedPreferences prefs = GboardLatinGlobeKeyIgnoreIntervalSettings.preferences(context); if (prefs == null) return DISABLED_SETTINGS;
            GboardLatinGlobeKeyIgnoreIntervalSettings.ensureDefaults(prefs);
            Map<String, ?> values = prefs.getAll();
            Object en = values.get(GboardLatinGlobeKeyIgnoreIntervalSettings.PREF_KEY_ENABLED);
            Object iv = values.get(GboardLatinGlobeKeyIgnoreIntervalSettings.PREF_KEY_INTERVAL_MS);
            if (!(en instanceof Boolean b)) { logFailure("invalid enabled setting type; using disabled/500", null); return DISABLED_SETTINGS; }
            if (!b) return DISABLED_SETTINGS;
            if (!(iv instanceof Integer i)) { logFailure("invalid interval setting type; using disabled/500", null); return DISABLED_SETTINGS; }
            return new SettingsSnapshot(true, GboardLatinGlobeKeyIgnoreIntervalSettings.sanitizeIntervalMs(i));
        } catch (Throwable failure) { logFailure("failed to read settings; using disabled/500", failure); return DISABLED_SETTINGS; }
    }

    private static Handles handles(ClassLoader loader) throws Exception {
        synchronized (HANDLES_BY_LOADER) {
            WeakReference<Handles> ref = HANDLES_BY_LOADER.get(loader); Handles cached = ref != null ? ref.get() : null;
            if (cached != null) return cached;
            Handles created = new Handles(loader); HANDLES_BY_LOADER.put(loader, new WeakReference<>(created)); return created;
        }
    }

    private static Context resolveContext() {
        Context cached = applicationContext; if (cached != null) return cached;
        Throwable first = null;
        for (String[] t : new String[][] { {"android.app.ActivityThread", "currentApplication"}, {"android.app.AppGlobals", "getInitialApplication"} }) {
            try {
                if (Class.forName(t[0]).getMethod(t[1]).invoke(null) instanceof Context ctx) {
                    Context app = ctx.getApplicationContext(), res = app != null ? app : ctx;
                    applicationContext = res; return res;
                }
            } catch (Throwable f) {
                if (first == null) first = f; else f.addSuppressed(first);
                if (t[0].endsWith("AppGlobals")) { logFailure("failed to resolve target application context", f); return null; }
            }
        }
        if (first != null) logFailure("failed to resolve target application context", first);
        return null;
    }

    private static void logFailure(String msg, Throwable failure) {
        int c = FAILURE_LOGS.incrementAndGet();
        if (c <= MAX_FAILURE_LOGS) { if (failure != null) Log.w(TAG, LOG_PREFIX + msg, failure); else Log.w(TAG, LOG_PREFIX + msg); }
        else if (c == MAX_FAILURE_LOGS + 1) Log.w(TAG, LOG_PREFIX + "further runtime failures suppressed");
    }

    private static final class Handles {
        final Class<?> targetClass; final Field globeKeyIgnoreIntervalField;
        Handles(ClassLoader loader) throws Exception {
            targetClass = Class.forName(TARGET_CLASS_NAME, false, loader); int cm = targetClass.getModifiers();
            if (cm != (Modifier.PUBLIC | Modifier.FINAL)) throw new IllegalStateException("Expected exact public final yrt, modifiers=" + cm);
            globeKeyIgnoreIntervalField = targetClass.getDeclaredField(TARGET_FIELD_NAME); int fm = globeKeyIgnoreIntervalField.getModifiers();
            if (globeKeyIgnoreIntervalField.getDeclaringClass() != targetClass || globeKeyIgnoreIntervalField.getType() != Float.TYPE || fm != Modifier.PUBLIC) {
                throw new IllegalStateException("Expected exact declared public primitive-float yrt.h, modifiers=" + fm + ", type=" + globeKeyIgnoreIntervalField.getType().getName());
            }
        }
    }

    private static final class SettingsSnapshot {
        final boolean enabled; final int intervalMs;
        SettingsSnapshot(boolean enabled, int intervalMs) { this.enabled = enabled; this.intervalMs = intervalMs; }
    }
}
