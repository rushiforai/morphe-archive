package app.aqua.extension.zalo.shared;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Locale;

/** Reflection helpers for Zalo's runtime: app context, signed-in account, language. */
public final class ZaloEnv {
    private static final String TAG = "AquaEnv";

    private ZaloEnv() { }

    /** The signed-in Zalo uid. */
    public static String currentAccount() {
        try {
            Object account = Class.forName("com.zing.zalocore.CoreUtility").getField("i").get(null);
            return account instanceof String ? (String) account : null;
        } catch (ReflectiveOperationException | RuntimeException failure) {
            Log.w(TAG, "Current account unavailable", failure);
            return null;
        }
    }

    /** Zalo's application context. */
    public static Context appContext() {
        try {
            return (Context) Class.forName("com.zing.zalo.MainApplication")
                .getMethod("getAppContext").invoke(null);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            Log.w(TAG, "App context unavailable", failure);
            return null;
        }
    }

    public static Activity activityOf(Context context) {
        Context current = context;
        while (current instanceof ContextWrapper) {
            if (current instanceof Activity) return (Activity) current;
            Context base = ((ContextWrapper) current).getBaseContext();
            if (base == current) break;
            current = base;
        }
        return current instanceof Activity ? (Activity) current : null;
    }

    // Populated by AquaSettingsCore from SettingLanguageView so obfuscated renames never break.
    private static String languageClass() {
        return "";
    }

    private static String languageField() {
        return "";
    }

    public static boolean isVietnamese(Context context) {
        String className = languageClass();
        String fieldName = languageField();
        if (!className.isEmpty() && !fieldName.isEmpty()) {
            try {
                Field field = Class.forName(className).getField(fieldName);
                if (Modifier.isStatic(field.getModifiers())) {
                    Object language = field.get(null);
                    if ("vi".equals(language)) return true;
                    if ("en".equals(language)) return false;
                }
            } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
                // Fall back to system locale.
            }
        }
        if (context == null) return false;
        Locale locale = context.getResources().getConfiguration().locale;
        return locale != null && "vi".equals(locale.getLanguage());
    }
}
