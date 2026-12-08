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

/**
 * Intercepts clicks on our injected {@code <Preference><intent ... /></Preference>} rows inside
 * {@code androidx.preference.Preference.performClick()} and converts the internal action into an
 * explicit {@link Intent} targeting {@code context.getPackageName()} +
 * {@link RamblerEnhancementsActivity}.
 *
 * <p>Android 14+ (API 34–37) blocks implicit intents from matching {@code android:exported="false"}
 * activities ("No application found to handle the action"). Resolving {@code context.getPackageName()}
 * at click time satisfies Android 14+ explicit-intent rules while staying 100% immune to GboardWu's
 * {@code Package Rename} regardless of patch order.</p>
 */
public final class RamblerPreferenceLauncher {
    private static final String TAG = "RamblerEnhancements";
    public static final String ACTION_OPEN_SETTINGS =
            "dev.abotmaker.ramblerenhancements.OPEN_SETTINGS";
    private static final String PREFERENCE_GROUP_CLASS = "androidx.preference.PreferenceGroup";
    private static final String OVERRIDE_FLAG_PREFERENCE_CLASS =
            "com.google.android.apps.inputmethod.latin.preference.OverrideFlagPreference";

    private static volatile PrefFieldHandles cachedHandles;
    private static volatile WeakReference<Object> activeBiasingOverridePrefRef;

    private RamblerPreferenceLauncher() {
    }

    static void clearForTesting() {
        cachedHandles = null;
        activeBiasingOverridePrefRef = null;
    }

    /**
     * Called at the top of {@code androidx.preference.Preference.performClick()}.
     *
     * @return {@code true} if the preference belonged to Rambler Enhancements and was launched
     *         explicitly; {@code false} to let Gboard handle the click normally.
     */
    public static boolean maybeLaunch(Object preference) {
        if (preference == null) {
            return false;
        }
        try {
            PrefFieldHandles handles = resolveHandles(preference.getClass());
            if (handles == null || handles.intentField == null || handles.contextField == null) {
                return false;
            }
            Object rawIntent = handles.intentField.get(preference);
            if (!(rawIntent instanceof Intent intent)) {
                return false;
            }
            if (!ACTION_OPEN_SETTINGS.equals(intent.getAction())) {
                return false;
            }
            Object rawContext = handles.contextField.get(preference);
            if (!(rawContext instanceof Context context)) {
                return false;
            }
            captureSiblingBiasingSwitch(preference);
            Intent explicit = buildExplicitIntent(context, intent);
            context.startActivity(explicit);
            return true;
        } catch (Throwable throwable) {
            logWarningSafely("Failed to launch Rambler Enhancements settings", throwable);
            return false;
        }
    }

    static Intent buildExplicitIntent(Context context, Intent sourceIntent) {
        Intent explicit = new Intent(sourceIntent);
        explicit.setClassName(
                context.getPackageName(),
                RamblerEnhancementsActivity.class.getName());
        if (!(context instanceof Activity)) {
            explicit.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        }
        return explicit;
    }

    /**
     * Immediately updates the live Gboard {@code OverrideFlagPreference} ("Remember corrected
     * words") switch inside an open {@code JetsonVoiceSettingsFragment} so pressing Back from
     * {@link RamblerEnhancementsActivity} displays the updated state without needing to reopen the
     * screen.
     */
    static void syncLiveBiasingSwitchUi(boolean enabled) {
        WeakReference<Object> ref = activeBiasingOverridePrefRef;
        Object pref = ref != null ? ref.get() : null;
        if (pref == null) {
            return;
        }
        Runnable apply = () -> {
            try {
                Method setChecked = findSingleBooleanSetter(pref.getClass());
                if (setChecked == null) {
                    return;
                }
                RamblerFlagRuntime.runWhileSyncingNativeOverride(() -> {
                    try {
                        setChecked.invoke(pref, Boolean.valueOf(enabled));
                    } catch (Throwable ignored) {
                        // Best-effort live UI sync.
                    }
                });
            } catch (Throwable ignored) {
                // Best-effort live UI sync.
            }
        };
        try {
            Looper mainLooper = Looper.getMainLooper();
            if (mainLooper == null || Looper.myLooper() == mainLooper) {
                apply.run();
            } else {
                new Handler(mainLooper).post(apply);
            }
        } catch (Throwable ignored) {
            apply.run();
        }
    }

    static void captureSiblingBiasingSwitch(Object preference) {
        if (preference == null) {
            return;
        }
        try {
            Object root = walkToPreferenceRoot(preference);
            if (root == null) {
                return;
            }
            Object match = findBiasingOverridePreference(root, 0);
            if (match != null) {
                activeBiasingOverridePrefRef = new WeakReference<Object>(match);
            }
        } catch (Throwable ignored) {
            // Never interfere with launching settings.
        }
    }

    private static Object walkToPreferenceRoot(Object preference) throws Exception {
        Object current = preference;
        for (int depth = 0; depth < 12 && current != null; depth++) {
            Field parentField = findParentGroupField(current.getClass());
            if (parentField == null) {
                break;
            }
            Object parent = parentField.get(current);
            if (parent == null || parent == current) {
                break;
            }
            current = parent;
        }
        return current;
    }

    private static Object findBiasingOverridePreference(Object node, int depth) throws Exception {
        if (node == null || depth > 8) {
            return null;
        }
        if (isBiasingOverridePreference(node)) {
            return node;
        }
        Field childrenField = findGroupChildrenListField(node.getClass());
        if (childrenField == null) {
            return null;
        }
        Object rawList = childrenField.get(node);
        if (!(rawList instanceof List<?> children)) {
            return null;
        }
        for (Object child : children) {
            Object match = findBiasingOverridePreference(child, depth + 1);
            if (match != null) {
                return match;
            }
        }
        return null;
    }

    private static boolean isBiasingOverridePreference(Object candidate) throws Exception {
        if (candidate == null) {
            return false;
        }
        String className = candidate.getClass().getName();
        boolean isGboardOverridePref = OVERRIDE_FLAG_PREFERENCE_CLASS.equals(className);
        if (!isGboardOverridePref && findSingleBooleanSetter(candidate.getClass()) == null) {
            return false;
        }
        for (Class<?> cls = candidate.getClass(); cls != null && cls != Object.class; cls = cls.getSuperclass()) {
            for (Field field : cls.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getType() != String.class) {
                    continue;
                }
                field.setAccessible(true);
                Object val = field.get(candidate);
                if (val instanceof String key
                        && (RamblerFlagRuntime.SEND_WORDS_FLAG.equals(key)
                        || key.startsWith(RamblerFlagRuntime.SEND_WORDS_FLAG + "="))) {
                    return true;
                }
            }
        }
        return false;
    }

    private static Field findParentGroupField(Class<?> startClass) {
        for (Class<?> cls = startClass; cls != null && cls != Object.class; cls = cls.getSuperclass()) {
            for (Field field : cls.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                Class<?> fieldType = field.getType();
                if (PREFERENCE_GROUP_CLASS.equals(fieldType.getName())
                        || isPreferenceGroupSubclass(fieldType)) {
                    field.setAccessible(true);
                    return field;
                }
            }
        }
        return null;
    }

    private static Field findGroupChildrenListField(Class<?> startClass) {
        for (Class<?> cls = startClass; cls != null && cls != Object.class; cls = cls.getSuperclass()) {
            if (!PREFERENCE_GROUP_CLASS.equals(cls.getName()) && !isFakePreferenceGroupClass(cls)) {
                continue;
            }
            for (Field field : cls.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers())
                        && List.class.isAssignableFrom(field.getType())) {
                    field.setAccessible(true);
                    return field;
                }
            }
        }
        return null;
    }

    private static boolean isPreferenceGroupSubclass(Class<?> cls) {
        for (Class<?> cur = cls; cur != null && cur != Object.class; cur = cur.getSuperclass()) {
            if (PREFERENCE_GROUP_CLASS.equals(cur.getName()) || isFakePreferenceGroupClass(cur)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isFakePreferenceGroupClass(Class<?> cls) {
        return cls.getSimpleName().contains("PreferenceGroup");
    }

    private static Method findSingleBooleanSetter(Class<?> startClass) {
        for (Class<?> cls = startClass; cls != null && cls != Object.class; cls = cls.getSuperclass()) {
            Method found = null;
            int matches = 0;
            for (Method method : cls.getDeclaredMethods()) {
                int mods = method.getModifiers();
                if (Modifier.isStatic(mods) || !Modifier.isPublic(mods)) {
                    continue;
                }
                Class<?>[] params = method.getParameterTypes();
                if (params.length == 1
                        && params[0] == boolean.class
                        && method.getReturnType() == void.class) {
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
        if (existing != null && existing.ownerClass.isAssignableFrom(preferenceClass)) {
            return existing;
        }
        PrefFieldHandles resolved = PrefFieldHandles.find(preferenceClass);
        if (resolved != null) {
            cachedHandles = resolved;
        }
        return resolved;
    }

    private static void logWarningSafely(String message, Throwable throwable) {
        try {
            Log.w(TAG, message, throwable);
        } catch (Throwable ignored) {
            // Hooks must never throw into Gboard.
        }
    }

    private static final class PrefFieldHandles {
        final Class<?> ownerClass;
        final Field contextField;
        final Field intentField;

        private PrefFieldHandles(Class<?> ownerClass, Field contextField, Field intentField) {
            this.ownerClass = ownerClass;
            this.contextField = contextField;
            this.intentField = intentField;
        }

        static PrefFieldHandles find(Class<?> startClass) {
            Field contextField = findField(
                    startClass, RamblerDynamicConfig.PREF_CONTEXT_FIELD, Context.class);
            Field intentField = findField(
                    startClass, RamblerDynamicConfig.PREF_INTENT_FIELD, Intent.class);
            if (contextField == null || intentField == null) {
                return null;
            }
            Class<?> owner = contextField.getDeclaringClass();
            return new PrefFieldHandles(owner, contextField, intentField);
        }

        private static Field findField(
                Class<?> startClass, String preferredName, Class<?> expectedType) {
            for (Class<?> cls = startClass; cls != null && cls != Object.class; cls = cls.getSuperclass()) {
                if (preferredName != null && !preferredName.isEmpty()) {
                    try {
                        Field f = cls.getDeclaredField(preferredName);
                        if (expectedType.isAssignableFrom(f.getType())) {
                            f.setAccessible(true);
                            return f;
                        }
                    } catch (Throwable ignored) {
                        // Continue searching superclasses / scanning by type.
                    }
                }
            }
            for (Class<?> cls = startClass; cls != null && cls != Object.class; cls = cls.getSuperclass()) {
                for (Field candidate : cls.getDeclaredFields()) {
                    if (candidate.getType() == expectedType) {
                        candidate.setAccessible(true);
                        return candidate;
                    }
                }
            }
            return null;
        }
    }
}
