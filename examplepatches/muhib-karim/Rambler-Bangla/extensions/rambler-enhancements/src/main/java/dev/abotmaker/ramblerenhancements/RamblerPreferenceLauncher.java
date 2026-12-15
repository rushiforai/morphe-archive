package dev.abotmaker.ramblerenhancements;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.function.Predicate;

/**
 * Intercepts clicks on injected {@code <Preference>} rows inside {@code Preference.performClick()}
 * and converts the internal action into an explicit {@link Intent} targeting
 * {@code context.getPackageName()} + {@link RamblerEnhancementsActivity} (Android 14+ safe).
 */
public final class RamblerPreferenceLauncher {
    private static final String TAG = "RamblerEnhancements";
    public static final String ACTION_OPEN_SETTINGS = "dev.abotmaker.ramblerenhancements.OPEN_SETTINGS";
    private static final String PREFERENCE_GROUP_CLASS = "androidx.preference.PreferenceGroup";
    private static final String OVERRIDE_FLAG_PREFERENCE_CLASS =
            "com.google.android.apps.inputmethod.latin.preference.OverrideFlagPreference";

    private static volatile PrefFieldHandles cachedHandles;
    private static volatile WeakReference<Object> activeBiasingOverridePrefRef;

    private RamblerPreferenceLauncher() {}

    static void clearForTesting() {
        cachedHandles = null;
        activeBiasingOverridePrefRef = null;
    }

    /** Hook at entry of {@code androidx.preference.Preference.performClick()}. */
    public static boolean maybeLaunch(Object preference) {
        if (preference == null) return false;
        try {
            PrefFieldHandles handles = resolveHandles(preference.getClass());
            if (handles == null) return false;
            if (!(handles.intentField.get(preference) instanceof Intent intent)
                    || !ACTION_OPEN_SETTINGS.equals(intent.getAction())
                    || !(handles.contextField.get(preference) instanceof Context context)) {
                return false;
            }
            captureSiblingBiasingSwitch(preference);
            context.startActivity(buildExplicitIntent(context, intent));
            return true;
        } catch (Throwable t) {
            try { Log.w(TAG, "Failed to launch Rambler Enhancements settings", t); } catch (Throwable ignored) {}
            return false;
        }
    }

    static Intent buildExplicitIntent(Context context, Intent sourceIntent) {
        Intent explicit = new Intent(sourceIntent)
                .setClassName(context.getPackageName(), RamblerEnhancementsActivity.class.getName());
        if (!(context instanceof Activity)) explicit.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return explicit;
    }

    /** Immediately updates the live Gboard "Remember corrected words" switch if open. */
    static void syncLiveBiasingSwitchUi(boolean enabled) {
        WeakReference<Object> ref = activeBiasingOverridePrefRef;
        Object pref = ref != null ? ref.get() : null;
        if (pref == null) return;
        Runnable apply = () -> {
            try {
                Method setChecked = findSingleBooleanSetter(pref.getClass());
                if (setChecked == null) return;
                RamblerFlagRuntime.runWhileSyncingNativeOverride(() -> {
                    try { setChecked.invoke(pref, enabled); } catch (Throwable ignored) {}
                });
            } catch (Throwable ignored) {}
        };
        try {
            Looper mainLooper = Looper.getMainLooper();
            if (mainLooper == null || Looper.myLooper() == mainLooper) apply.run();
            else new Handler(mainLooper).post(apply);
        } catch (Throwable ignored) {
            apply.run();
        }
    }

    static void captureSiblingBiasingSwitch(Object preference) {
        if (preference == null) return;
        try {
            Object root = walkToPreferenceRoot(preference);
            Object match = root == null ? null : findBiasingOverridePreference(root, 0);
            if (match != null) activeBiasingOverridePrefRef = new WeakReference<>(match);
        } catch (Throwable ignored) {}
    }

    private static Object walkToPreferenceRoot(Object preference) throws Exception {
        Object current = preference;
        for (int depth = 0; depth < 12 && current != null; depth++) {
            Field parentField = findInstanceField(current.getClass(), c -> true,
                    f -> isPreferenceGroupSubclass(f.getType()));
            Object parent = parentField == null ? null : parentField.get(current);
            if (parent == null || parent == current) break;
            current = parent;
        }
        return current;
    }

    private static Object findBiasingOverridePreference(Object node, int depth) throws Exception {
        if (node == null || depth > 8) return null;
        if (isBiasingOverridePreference(node)) return node;
        Field childrenField = findInstanceField(node.getClass(),
                RamblerPreferenceLauncher::isPreferenceGroupClass,
                f -> List.class.isAssignableFrom(f.getType()));
        if (childrenField == null || !(childrenField.get(node) instanceof List<?> children)) return null;
        for (Object child : children) {
            Object match = findBiasingOverridePreference(child, depth + 1);
            if (match != null) return match;
        }
        return null;
    }

    private static boolean isBiasingOverridePreference(Object candidate) throws Exception {
        if (candidate == null) return false;
        Class<?> cls = candidate.getClass();
        if (!OVERRIDE_FLAG_PREFERENCE_CLASS.equals(cls.getName()) && findSingleBooleanSetter(cls) == null) {
            return false;
        }
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field field : c.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getType() != String.class) continue;
                field.setAccessible(true);
                if (field.get(candidate) instanceof String key
                        && (RamblerFlagRuntime.SEND_WORDS_FLAG.equals(key)
                                || key.startsWith(RamblerFlagRuntime.SEND_WORDS_FLAG + "="))) {
                    return true;
                }
            }
        }
        return false;
    }

    private static Field findInstanceField(
            Class<?> startClass, Predicate<Class<?>> ownerFilter, Predicate<Field> fieldFilter) {
        for (Class<?> cls = startClass; cls != null && cls != Object.class; cls = cls.getSuperclass()) {
            if (!ownerFilter.test(cls)) continue;
            for (Field field : cls.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers()) && fieldFilter.test(field)) {
                    field.setAccessible(true);
                    return field;
                }
            }
        }
        return null;
    }

    private static boolean isPreferenceGroupSubclass(Class<?> cls) {
        for (Class<?> cur = cls; cur != null && cur != Object.class; cur = cur.getSuperclass()) {
            if (isPreferenceGroupClass(cur)) return true;
        }
        return false;
    }

    private static boolean isPreferenceGroupClass(Class<?> cls) {
        return PREFERENCE_GROUP_CLASS.equals(cls.getName())
                || cls.getSimpleName().contains("PreferenceGroup");
    }

    private static Method findSingleBooleanSetter(Class<?> startClass) {
        for (Class<?> cls = startClass; cls != null && cls != Object.class; cls = cls.getSuperclass()) {
            Method found = null;
            int matches = 0;
            for (Method method : cls.getDeclaredMethods()) {
                int mods = method.getModifiers();
                if (Modifier.isStatic(mods) || !Modifier.isPublic(mods)) continue;
                Class<?>[] params = method.getParameterTypes();
                if (params.length == 1 && params[0] == boolean.class && method.getReturnType() == void.class) {
                    found = method;
                    matches++;
                }
            }
            if (matches == 1 && found != null) {
                found.setAccessible(true);
                return found;
            }
        }
        return null;
    }

    private static PrefFieldHandles resolveHandles(Class<?> preferenceClass) {
        PrefFieldHandles existing = cachedHandles;
        if (existing != null && existing.ownerClass.isAssignableFrom(preferenceClass)) return existing;
        Field ctx = findPrefField(preferenceClass, RamblerDynamicConfig.PREF_CONTEXT_FIELD, Context.class);
        Field intent = findPrefField(preferenceClass, RamblerDynamicConfig.PREF_INTENT_FIELD, Intent.class);
        if (ctx == null || intent == null) return null;
        return cachedHandles = new PrefFieldHandles(ctx.getDeclaringClass(), ctx, intent);
    }

    private static Field findPrefField(Class<?> startClass, String preferredName, Class<?> expectedType) {
        Field fallback = null;
        for (Class<?> cls = startClass; cls != null && cls != Object.class; cls = cls.getSuperclass()) {
            if (preferredName != null && !preferredName.isEmpty()) {
                try {
                    Field f = cls.getDeclaredField(preferredName);
                    if (expectedType.isAssignableFrom(f.getType())) { f.setAccessible(true); return f; }
                } catch (Throwable ignored) {}
            }
            if (fallback == null) {
                for (Field candidate : cls.getDeclaredFields()) {
                    if (candidate.getType() == expectedType) {
                        candidate.setAccessible(true);
                        fallback = candidate;
                        break;
                    }
                }
            }
        }
        return fallback;
    }

    private static final class PrefFieldHandles {
        final Class<?> ownerClass;
        final Field contextField, intentField;
        PrefFieldHandles(Class<?> owner, Field ctx, Field intent) {
            ownerClass = owner; contextField = ctx; intentField = intent;
        }
    }
}
