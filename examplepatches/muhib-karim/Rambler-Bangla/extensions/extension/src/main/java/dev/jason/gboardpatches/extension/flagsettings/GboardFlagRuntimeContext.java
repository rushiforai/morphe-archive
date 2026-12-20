package dev.jason.gboardpatches.extension.flagsettings;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;

import dev.jason.gboardpatches.extension.core.GboardReflect;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

public final class GboardFlagRuntimeContext {
    private static volatile Context applicationContext;

    private GboardFlagRuntimeContext() { }

    public static SharedPreferences preferencesOrNull() { return preferencesOrNull(resolveContext()); }
    public static SharedPreferences preferencesOrNull(Context context) { return GboardPatchesSettings.preferencesOrNull(context); }
    public static boolean isUserUnlocked(Context context) { return GboardPatchesSettings.isUserUnlocked(context); }

    public static Context resolveContext() {
        Context cached = applicationContext;
        if (cached != null) return cached;
        Context reflected = reflectedApplicationContext("android.app.ActivityThread", "currentApplication");
        if (reflected == null) reflected = reflectedApplicationContext("android.app.AppGlobals", "getInitialApplication");
        if (reflected != null && Build.FINGERPRINT != null && !"robolectric".equals(Build.FINGERPRINT)) applicationContext = reflected;
        return reflected;
    }

    private static Context reflectedApplicationContext(String className, String methodName) {
        Object app = GboardReflect.invoke(GboardReflect.classOrNull(className), null, methodName);
        if (!(app instanceof Context context)) return null;
        Context resolved = context.getApplicationContext();
        return resolved == null ? context : resolved;
    }
}
