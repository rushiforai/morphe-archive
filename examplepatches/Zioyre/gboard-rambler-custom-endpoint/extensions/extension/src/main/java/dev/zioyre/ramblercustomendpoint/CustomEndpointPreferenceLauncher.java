package dev.zioyre.ramblercustomendpoint;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;

import java.lang.reflect.Field;

/**
 * Hooked at index 0 of {@code androidx.preference.Preference.performClick()}.
 *
 * <p>Returns {@code true} ONLY for preferences whose intent action is exactly
 * {@link #ACTION_OPEN_SETTINGS}; every other click (stock Gboard, GboardWu, Rambler
 * Enhancements' own {@code OPEN_SETTINGS} rows) falls straight through to the next hook / stock
 * code. Android 14+ refuses implicit intents to {@code exported="false"} activities, so the intent
 * is made explicit against {@code context.getPackageName()} at click time, which also survives
 * GboardWu's Package Rename in any patch order.</p>
 */
public final class CustomEndpointPreferenceLauncher {
    public static final String ACTION_OPEN_SETTINGS = "dev.zioyre.ramblercustomendpoint.OPEN_SETTINGS";

    private static volatile Field cachedIntentField;
    private static volatile Field cachedContextField;
    private static volatile Class<?> cachedOwner;

    private CustomEndpointPreferenceLauncher() {
    }

    public static boolean maybeLaunch(Object preference) {
        if (preference == null) {
            return false;
        }
        try {
            if (!resolve(preference.getClass())) {
                return false;
            }
            Object rawIntent = cachedIntentField.get(preference);
            if (!(rawIntent instanceof Intent)) {
                return false;
            }
            Intent intent = (Intent) rawIntent;
            if (!ACTION_OPEN_SETTINGS.equals(intent.getAction())) {
                return false;
            }
            Object rawContext = cachedContextField.get(preference);
            if (!(rawContext instanceof Context)) {
                return false;
            }
            Context context = (Context) rawContext;
            context.startActivity(buildExplicitIntent(context, intent));
            return true;
        } catch (Throwable t) {
            CustomEndpointRuntime.logWarning("Failed to open Custom Endpoint settings", t);
            return false;
        }
    }

    static Intent buildExplicitIntent(Context context, Intent source) {
        Intent explicit = new Intent(source);
        explicit.setClassName(context.getPackageName(), CustomEndpointSettingsActivity.class.getName());
        if (!(context instanceof Activity)) {
            explicit.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        }
        return explicit;
    }

    private static boolean resolve(Class<?> prefClass) {
        Class<?> owner = cachedOwner;
        if (owner != null && owner.isAssignableFrom(prefClass)) {
            return true;
        }
        Field ctx = findField(prefClass, CustomEndpointConfig.PREF_CONTEXT_FIELD, Context.class);
        Field intent = findField(prefClass, CustomEndpointConfig.PREF_INTENT_FIELD, Intent.class);
        if (ctx == null || intent == null) {
            return false;
        }
        cachedContextField = ctx;
        cachedIntentField = intent;
        cachedOwner = ctx.getDeclaringClass();
        return true;
    }

    private static Field findField(Class<?> start, String preferred, Class<?> type) {
        for (Class<?> c = start; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(preferred);
                if (type.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    return f;
                }
            } catch (Throwable ignored) {
                // keep searching
            }
        }
        for (Class<?> c = start; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (f.getType() == type) {
                    f.setAccessible(true);
                    return f;
                }
            }
        }
        return null;
    }

    static void clearForTesting() {
        cachedOwner = null;
        cachedContextField = null;
        cachedIntentField = null;
    }
}
