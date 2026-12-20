package dev.jason.gboardpatches.extension.settingshomepage;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public final class GboardSettingsHomepageRuntime {
    private static final String TAG = "GboardPatches", POLICY_CLASS = "dto", POLICY_FIELD = "a";
    private static final int STATE_AUTO = 1, STATE_NEW = 2, STATE_LEGACY = 3, LOG_LIMIT = 6;
    private static final WeakHashMap<ClassLoader, WeakReference<Field>> POLICY_FIELDS_BY_CLASS_LOADER = new WeakHashMap<>();
    private static final AtomicInteger SUCCESS_LOGS = new AtomicInteger(), FAILURE_LOGS = new AtomicInteger();

    private GboardSettingsHomepageRuntime() { }

    public static void applySettingsHomepagePolicy(Object receiver) {
        if (!(receiver instanceof Context context)) {
            logFailure("Settings homepage receiver is not an Android Context", null);
            return;
        }
        Field policyField;
        try {
            ClassLoader cl = context.getClassLoader();
            if (cl == null) throw new IllegalStateException("Settings homepage Context has no ClassLoader");
            policyField = resolvePolicyField(cl);
        } catch (Throwable t) {
            logFailure("Failed to bind exact dto.a settings homepage policy field", t);
            return;
        }
        SharedPreferences prefs = null;
        try {
            prefs = GboardSettingsHomepageSettings.preferences(context);
            String mode = GboardSettingsHomepageSettings.readModeAndEnsureDefaults(prefs);
            int state = GboardSettingsHomepageSettings.MODE_FORCE_NEW.equals(mode)
                    ? (GboardSettingsHomepageSettings.resolveForceNewSettingsStyle(context, prefs) ? STATE_NEW : STATE_LEGACY)
                    : (GboardSettingsHomepageSettings.MODE_FORCE_LEGACY.equals(mode) ? STATE_LEGACY : STATE_AUTO);
            boolean changed = writePolicyStateIfNeeded(policyField, state);
            if (SUCCESS_LOGS.getAndIncrement() < LOG_LIMIT) {
                try { Log.i(TAG, "[gboard-settings-homepage-18.5.4] policy state=" + state + " changed=" + changed); }
                catch (Throwable ignored) { }
            }
        } catch (Throwable t) {
            GboardSettingsHomepageSettings.recoverForceNewPolicyFailure(context, prefs,
                    "Failed to apply settings homepage policy; falling back to legacy", t);
            try { writePolicyStateIfNeeded(policyField, STATE_LEGACY); }
            catch (Throwable wf) { logFailure("Failed to write Legacy recovery policy state", wf); }
            logFailure("Recovered settings homepage policy failure to Legacy when possible", t);
        }
    }

    private static Field resolvePolicyField(ClassLoader cl) throws Throwable {
        synchronized (POLICY_FIELDS_BY_CLASS_LOADER) {
            WeakReference<Field> ref = POLICY_FIELDS_BY_CLASS_LOADER.get(cl);
            Field cached = ref != null ? ref.get() : null;
            if (cached != null) { validatePolicyField(cached.getDeclaringClass(), cached, cl); return cached; }
        }
        Class<?> cls = Class.forName(POLICY_CLASS, false, cl);
        Field field = cls.getDeclaredField(POLICY_FIELD);
        validatePolicyField(cls, field, cl);
        field.setAccessible(true);
        synchronized (POLICY_FIELDS_BY_CLASS_LOADER) { POLICY_FIELDS_BY_CLASS_LOADER.put(cl, new WeakReference<>(field)); }
        return field;
    }

    private static void validatePolicyField(Class<?> cls, Field f, ClassLoader cl) {
        if (!POLICY_CLASS.equals(cls.getName()) || cls.getClassLoader() != cl || cls.getModifiers() != (Modifier.PUBLIC | Modifier.FINAL))
            throw new IllegalStateException("dto must be the exact public final class from the receiver ClassLoader");
        if (f.getDeclaringClass() != cls || !POLICY_FIELD.equals(f.getName()) || f.getType() != Integer.TYPE
                || f.getModifiers() != (Modifier.PRIVATE | Modifier.STATIC))
            throw new IllegalStateException("dto.a must be the exact declared private static primitive-int field");
    }

    private static boolean writePolicyStateIfNeeded(Field policyField, int desiredState) throws IllegalAccessException {
        if (desiredState != STATE_AUTO && desiredState != STATE_NEW && desiredState != STATE_LEGACY)
            throw new IllegalArgumentException("Unexpected settings homepage policy state");
        if (policyField.getInt(null) == desiredState) return false;
        policyField.setInt(null, desiredState);
        return true;
    }

    private static void logFailure(String message, Throwable throwable) {
        if (FAILURE_LOGS.getAndIncrement() >= LOG_LIMIT) return;
        String tagged = "[gboard-settings-homepage-18.5.4] " + message;
        try { if (throwable != null) Log.w(TAG, tagged, throwable); else Log.w(TAG, tagged); } catch (Throwable ignored) { }
    }
}
