package dev.jason.gboardpatches.extension.customtheme;

import android.content.*;
import android.content.res.*;
import android.os.Build;
import android.view.inputmethod.EditorInfo;
import java.io.File;
import java.lang.reflect.Method;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/** Resolves System Day/Night and per-app custom theme overrides for Gboard 18.5.4. */
public final class GboardCustomThemeDayNightRuntime {
    private static final String STOCK_GBOARD_PACKAGE = "com.google.android.inputmethod.latin";
    private static final String FILES_PREFIX = "files:", ASSETS_METADATA_PREFIX = "assets:theme_package_metadata_", DIRTY_STATE_KEY = "__dirty__";
    private static volatile boolean lastObservedDarkMode;
    private static volatile String lastObservedPackage = "", lastLoadedStateKey;
    private static volatile int lastObservedEditorHint, lastObservedOverrideMode;

    private GboardCustomThemeDayNightRuntime() {}
    public static boolean isDayNightOverrideActive(Context context) { return activePrefs(context) != null; }

    public static String resolveSpecForEditor(Context context, EditorInfo editorInfo) {
        SharedPreferences prefs = activePrefs(context);
        if (prefs == null) { lastObservedOverrideMode = 0; return null; }
        boolean dark = resolveDarkMode(context, prefs, editorInfo);
        String spec = resolveValidatedSlotSpec(context, prefs, dark);
        lastLoadedStateKey = buildStateKey(spec, dark, GboardCustomThemeSettings.readSlotKeyBorder(prefs, dark));
        return spec;
    }

    /** Current slot spec for Gboard's theme listing; null lets stock marking stand. */
    public static String resolvePickerThemeSpec(Context context) {
        if (context == null) return null;
        SharedPreferences prefs = activePrefs(context);
        if (prefs == null) return null;
        int[] decision = decide(context, prefs, lastObservedPackage, lastObservedEditorHint);
        String spec = resolveValidatedSlotSpec(context, prefs, decision[0] != 0);
        return spec == null || GboardCustomThemeSettings.isStockSentinel(spec) ? null : spec;
    }

    /** Gboard ThemeItemSpec for the active slot so the theme picker marks the theme that is actually drawn. */
    public static Object resolvePickerThemeItem(Context context) {
        String spec = resolvePickerThemeSpec(context);
        if (spec == null) return null;
        try {
            ClassLoader loader = context.getClassLoader();
            if (loader == null) return null;
            Class<?> specClass = Class.forName("rmu", false, loader);
            Object themeSpec = specClass.getConstructor(String.class).newInstance(spec);
            Class<?> itemClass = Class.forName("kij", false, loader);
            Method resolver = itemClass.getMethod("e", Context.class, specClass);
            return resolver.invoke(null, context, themeSpec);
        } catch (Throwable ignored) { return null; }
    }

    public static int shouldResetInputViewOnEditorChange(Context context, EditorInfo editorInfo) {
        SharedPreferences prefs = activePrefs(context);
        if (prefs == null) {
            lastObservedOverrideMode = 0;
            if (lastLoadedStateKey != null) { lastLoadedStateKey = null; return 1; }
            return -1;
        }
        boolean dark = resolveDarkMode(context, prefs, editorInfo);
        String desired = buildStateKey(resolveValidatedSlotSpec(context, prefs, dark), dark, GboardCustomThemeSettings.readSlotKeyBorder(prefs, dark));
        return (lastLoadedStateKey != null && !lastLoadedStateKey.equals(desired)) ? 1 : 0;
    }

    public static int resolveKeyBorderOverride(Context context) {
        SharedPreferences prefs = activePrefs(context); if (prefs == null) return -1;
        String m = GboardCustomThemeSettings.readSlotKeyBorder(prefs, isEffectiveDarkMode(context));
        return GboardCustomThemeSettings.KEY_BORDER_ON.equals(m) ? 1 : (GboardCustomThemeSettings.KEY_BORDER_OFF.equals(m) ? 0 : -1);
    }

    public static boolean isEffectiveDarkModeForDraw(Context context) {
        if (context == null) return false;
        int o = lastObservedOverrideMode;
        return o != 1 && (o == 2 || isSystemNightMode(context));
    }

    public static boolean isEffectiveDarkMode(Context context) {
        if (context == null) return false;
        SharedPreferences prefs = activePrefs(context);
        if (prefs == null) { lastObservedOverrideMode = 0; return isSystemNightMode(context); }
        int[] d = decide(context, prefs, lastObservedPackage, lastObservedEditorHint);
        lastObservedOverrideMode = d[1];
        return d[0] != 0;
    }

    public static boolean isEffectiveDarkMode(Context context, EditorInfo editorInfo) {
        if (context == null) return false;
        SharedPreferences prefs = GboardPatchesSettings.isUserUnlocked(context) ? GboardPatchesSettings.preferencesOrNull(context) : null;
        return decide(context, prefs, packageOf(editorInfo), extractEditorThemeHint(context, editorInfo))[0] != 0;
    }

    public static void onThemePreferenceUpdated() { lastObservedOverrideMode = 0; if (lastLoadedStateKey != null) lastLoadedStateKey = DIRTY_STATE_KEY; }

    static boolean isSystemNightMode(Context context) {
        Resources res = context == null ? null : context.getResources();
        Configuration cfg = res == null ? null : res.getConfiguration();
        return cfg != null && (cfg.uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    static boolean isValidUsableSpec(Context context, String spec) {
        if (spec == null || spec.isEmpty()) return false;
        if (GboardCustomThemeSettings.isStockSentinel(spec)) return true;
        if (spec.startsWith(FILES_PREFIX)) {
            String f = spec.substring(FILES_PREFIX.length());
            if (f.isEmpty() || f.indexOf('/') >= 0 || f.indexOf('\\') >= 0 || f.contains("..") || f.indexOf('\0') >= 0) return false;
            File filesDir = context.getFilesDir();
            return filesDir != null && new File(filesDir, f).isFile();
        }
        return spec.startsWith(ASSETS_METADATA_PREFIX) && !spec.contains("..") && spec.indexOf('\\') < 0 && spec.indexOf('\0') < 0;
    }

    public static void resetForTesting() {
        lastObservedDarkMode = false; lastObservedPackage = ""; lastObservedEditorHint = 0;
        lastObservedOverrideMode = 0; lastLoadedStateKey = null;
    }

    private static SharedPreferences activePrefs(Context ctx) {
        if (ctx == null || !GboardPatchesSettings.isUserUnlocked(ctx)) return null;
        SharedPreferences p = GboardPatchesSettings.preferencesOrNull(ctx);
        return (p != null && GboardCustomThemeSettings.readEnabled(p) && GboardCustomThemeSettings.readDayNightEnabled(p)) ? p : null;
    }

    private static boolean resolveDarkMode(Context ctx, SharedPreferences prefs, EditorInfo ed) {
        String pkg = ed == null ? lastObservedPackage : packageOf(ed);
        int hint = ed == null ? lastObservedEditorHint : extractEditorThemeHint(ctx, ed);
        int[] d = decide(ctx, prefs, pkg, hint);
        lastObservedDarkMode = d[0] != 0; lastObservedOverrideMode = d[1];
        if (ed != null) { lastObservedPackage = pkg; lastObservedEditorHint = hint; }
        return lastObservedDarkMode;
    }

    private static int[] decide(Context ctx, SharedPreferences prefs, String pkg, int hint) {
        if (prefs != null && pkg != null && !pkg.isEmpty()) {
            if (GboardCustomThemeSettings.readForceDayApps(prefs).contains(pkg)) return new int[]{0, 1};
            if (GboardCustomThemeSettings.readForceNightApps(prefs).contains(pkg)) return new int[]{1, 2};
        }
        if (hint == 1) return new int[]{0, 1};
        if (hint == 2) return new int[]{1, 2};
        return new int[]{isSystemNightMode(ctx) ? 1 : 0, 0};
    }

    private static int extractEditorThemeHint(Context ctx, EditorInfo ed) {
        if (ed == null || ed.privateImeOptions == null || ed.privateImeOptions.isEmpty()) return 0;
        String pkg = ctx == null ? "" : ctx.getPackageName();
        String ownLight = pkg.isEmpty() ? null : pkg + ".lightMode", ownDark = pkg.isEmpty() ? null : pkg + ".darkMode";
        boolean sawDark = false;
        for (String raw : ed.privateImeOptions.split(",")) {
            String t = raw.trim(); if (t.isEmpty()) continue;
            if ((ownLight != null && ownLight.equals(t)) || (STOCK_GBOARD_PACKAGE + ".lightMode").equals(t)) return 1;
            if ((ownDark != null && ownDark.equals(t)) || (STOCK_GBOARD_PACKAGE + ".darkMode").equals(t)) sawDark = true;
        }
        return sawDark ? 2 : 0;
    }

    private static String resolveValidatedSlotSpec(Context ctx, SharedPreferences prefs, boolean dark) {
        String raw = GboardCustomThemeSettings.readSlotSpec(prefs, dark);
        if (!isValidUsableSpec(ctx, raw)) return null;
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            if (GboardCustomThemeSettings.SPEC_STOCK_DYNAMIC_LIGHT.equals(raw)) return GboardCustomThemeSettings.SPEC_STOCK_SYSTEM_LIGHT;
            if (GboardCustomThemeSettings.SPEC_STOCK_DYNAMIC_DARK.equals(raw)) return GboardCustomThemeSettings.SPEC_STOCK_SYSTEM_DARK;
        }
        return raw;
    }

    private static String buildStateKey(String spec, boolean dark, String borderMode) {
        return (dark ? "N|" : "D|") + (spec == null ? "" : spec) + "|" + (borderMode == null ? GboardCustomThemeSettings.KEY_BORDER_DEFAULT : borderMode);
    }

    private static String packageOf(EditorInfo ed) { return (ed == null || ed.packageName == null) ? "" : ed.packageName.trim(); }
}
