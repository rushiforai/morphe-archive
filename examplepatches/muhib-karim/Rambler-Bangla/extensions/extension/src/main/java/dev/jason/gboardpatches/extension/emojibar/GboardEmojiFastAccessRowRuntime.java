package dev.jason.gboardpatches.extension.emojibar;

import android.content.Context;
import android.preference.PreferenceManager;
import android.view.View;
import java.lang.ref.SoftReference;
import java.lang.reflect.Method;
import java.util.*;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

public final class GboardEmojiFastAccessRowRuntime {
    public static final String ALL_APPS_PREFERENCE_KEY = "rambler_emoji_row_all_apps";
    private static final String GBOARD_PREFERENCES_CLASS = "qvt";
    private static final Map<ClassLoader, SoftReference<PreferencesHandles>> HANDLES_BY_LOADER = new WeakHashMap<>();

    private static final class PreferencesHandles {
        static final PreferencesHandles MISSING = new PreferencesHandles(null, null);
        static final SoftReference<PreferencesHandles> MISSING_REF = new SoftReference<>(MISSING);
        final Method getInstance, getBoolean;
        PreferencesHandles(Method gi, Method gb) { getInstance = gi; getBoolean = gb; }
    }

    private GboardEmojiFastAccessRowRuntime() {}

    public static void closeUnlessKeyboardVisible(Object rowController, View keyboardView) {
        if (rowController instanceof AutoCloseable && !isKeyboardShown(keyboardView)) {
            try { ((AutoCloseable) rowController).close(); } catch (Throwable ignored) {}
        }
    }

    public static boolean isKeyboardShown(View keyboardView) {
        return keyboardView != null && keyboardView.isAttachedToWindow()
                && keyboardView.getWindowVisibility() == View.VISIBLE && keyboardView.isShown();
    }

    public static boolean whitelistOrAllApps(boolean stockWhitelisted, Context context) { return stockWhitelisted || isAllAppsEnabled(context); }

    @SuppressWarnings("deprecation")
    public static boolean isAllAppsEnabled(Context context) {
        if (context == null) return false;
        Boolean stored = readFromGboardPreferences(context);
        if (stored != null) return stored;
        if (!GboardPatchesSettings.isUserUnlocked(context)) return false;
        try { return PreferenceManager.getDefaultSharedPreferences(context).getBoolean(ALL_APPS_PREFERENCE_KEY, false); }
        catch (Throwable ignored) { return false; }
    }

    static void resetCacheForTest() { synchronized (HANDLES_BY_LOADER) { HANDLES_BY_LOADER.clear(); } }

    private static PreferencesHandles resolveHandles(Context context) {
        ClassLoader loader = null; try { loader = context.getClassLoader(); } catch (Throwable ignored) {}
        synchronized (HANDLES_BY_LOADER) {
            SoftReference<PreferencesHandles> ref = HANDLES_BY_LOADER.get(loader);
            PreferencesHandles c = ref != null ? ref.get() : null; if (c != null) return c;
        }
        PreferencesHandles resolved = lookupHandles(loader);
        SoftReference<PreferencesHandles> ref = resolved == PreferencesHandles.MISSING ? PreferencesHandles.MISSING_REF : new SoftReference<>(resolved);
        synchronized (HANDLES_BY_LOADER) {
            SoftReference<PreferencesHandles> cur = HANDLES_BY_LOADER.get(loader);
            PreferencesHandles existing = cur != null ? cur.get() : null; if (existing != null) return existing;
            HANDLES_BY_LOADER.put(loader, ref); return resolved;
        }
    }

    private static PreferencesHandles lookupHandles(ClassLoader loader) {
        try {
            Class<?> cls = loader != null ? Class.forName(GBOARD_PREFERENCES_CLASS, false, loader) : Class.forName(GBOARD_PREFERENCES_CLASS);
            Method gi = cls.getMethod("I", Context.class), gb = cls.getMethod("k", String.class, boolean.class);
            gi.setAccessible(true); gb.setAccessible(true); return new PreferencesHandles(gi, gb);
        } catch (Throwable ignored) { return PreferencesHandles.MISSING; }
    }

    private static Boolean readFromGboardPreferences(Context context) {
        PreferencesHandles h = resolveHandles(context); if (h.getInstance == null || h.getBoolean == null) return null;
        try {
            Object p = h.getInstance.invoke(null, context);
            Object val = p == null ? null : h.getBoolean.invoke(p, ALL_APPS_PREFERENCE_KEY, false);
            return val instanceof Boolean b ? b : null;
        } catch (Throwable ignored) { return null; }
    }
}
