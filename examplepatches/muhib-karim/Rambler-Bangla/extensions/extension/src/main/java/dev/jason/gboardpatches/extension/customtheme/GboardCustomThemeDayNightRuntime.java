package dev.jason.gboardpatches.extension.customtheme;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.view.inputmethod.EditorInfo;

import java.io.File;
import java.util.Set;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/**
 * Resolves System Day/Night and per-app custom theme overrides for Gboard 18.5.4.
 * Every public ABI method fails closed (returns null / false / -1) when disabled or Direct-Boot locked.
 */
public final class GboardCustomThemeDayNightRuntime {
    private static final String STOCK_GBOARD_PACKAGE = "com.google.android.inputmethod.latin";
    private static final String FILES_PREFIX = "files:";
    private static final String ASSETS_METADATA_PREFIX = "assets:theme_package_metadata_";
    private static final String DIRTY_STATE_KEY = "__dirty__";

    private static volatile boolean lastObservedDarkMode;
    private static volatile String lastObservedPackage = "";
    private static volatile int lastObservedEditorHint; // 0 = none, 1 = light, 2 = dark
    private static volatile int lastObservedOverrideMode; // 0 = follow system, 1 = force light, 2 = force dark
    private static volatile String lastLoadedStateKey;

    private GboardCustomThemeDayNightRuntime() {
    }

    /** ABI target: returns true when Custom Themes + System Day/Night switching are enabled and unlocked. */
    public static boolean isDayNightOverrideActive(Context context) {
        if (context == null || !GboardPatchesSettings.isUserUnlocked(context)) {
            return false;
        }
        SharedPreferences prefs = GboardPatchesSettings.preferencesOrNull(context);
        return prefs != null
                && GboardCustomThemeSettings.readEnabled(prefs)
                && GboardCustomThemeSettings.readDayNightEnabled(prefs);
    }

    /**
     * ABI target hooked at entry to ThemeSpec.resolve(Context, EditorInfo).
     * Returns null to delegate cleanly to stock Gboard logic.
     */
    public static String resolveSpecForEditor(Context context, EditorInfo editorInfo) {
        if (context == null || !GboardPatchesSettings.isUserUnlocked(context)) {
            lastObservedOverrideMode = 0;
            return null;
        }
        SharedPreferences prefs = GboardPatchesSettings.preferencesOrNull(context);
        if (prefs == null
                || !GboardCustomThemeSettings.readEnabled(prefs)
                || !GboardCustomThemeSettings.readDayNightEnabled(prefs)) {
            lastObservedOverrideMode = 0;
            return null;
        }
        boolean isDark = editorInfo != null
                ? evaluateDarkModeAndRecord(context, prefs, editorInfo)
                : evaluateEffectiveDarkModeWithoutEditor(context, prefs);
        String spec = resolveValidatedSlotSpec(context, prefs, isDark);
        String borderMode = GboardCustomThemeSettings.readSlotKeyBorder(prefs, isDark);
        lastLoadedStateKey = buildStateKey(spec, isDark, borderMode);
        return spec;
    }

    /**
     * ABI target hooked inside ThemeRequestedByApp listener (Lpit.d) on editor start.
     * Returns -1 to delegate to stock Lpit.d, 0 when Day/Night handled the editor with no reset
     * needed, or 1 when ResetInputViewNotification should fire immediately.
     */
    public static int shouldResetInputViewOnEditorChange(Context context, EditorInfo editorInfo) {
        if (context == null || !GboardPatchesSettings.isUserUnlocked(context)) {
            lastObservedOverrideMode = 0;
            return -1;
        }
        SharedPreferences prefs = GboardPatchesSettings.preferencesOrNull(context);
        if (prefs == null
                || !GboardCustomThemeSettings.readEnabled(prefs)
                || !GboardCustomThemeSettings.readDayNightEnabled(prefs)) {
            lastObservedOverrideMode = 0;
            if (lastLoadedStateKey != null) {
                lastLoadedStateKey = null;
                return 1;
            }
            return -1;
        }
        boolean isDark = editorInfo != null
                ? evaluateDarkModeAndRecord(context, prefs, editorInfo)
                : evaluateEffectiveDarkModeWithoutEditor(context, prefs);
        String desiredSpec = resolveValidatedSlotSpec(context, prefs, isDark);
        String borderMode = GboardCustomThemeSettings.readSlotKeyBorder(prefs, isDark);
        String desiredKey = buildStateKey(desiredSpec, isDark, borderMode);
        return (lastLoadedStateKey != null && !lastLoadedStateKey.equals(desiredKey)) ? 1 : 0;
    }

    /**
     * ABI target hooked at entry to Gboard's key-border preference reader (Lvec.bX).
     * Returns 1 (force ON), 0 (force OFF), or -1 (follow stock Gboard preference).
     */
    public static int resolveKeyBorderOverride(Context context) {
        if (context == null || !GboardPatchesSettings.isUserUnlocked(context)) {
            return -1;
        }
        SharedPreferences prefs = GboardPatchesSettings.preferencesOrNull(context);
        if (prefs == null
                || !GboardCustomThemeSettings.readEnabled(prefs)
                || !GboardCustomThemeSettings.readDayNightEnabled(prefs)) {
            return -1;
        }
        boolean isDark = isEffectiveDarkMode(context);
        String borderMode = GboardCustomThemeSettings.readSlotKeyBorder(prefs, isDark);
        if (GboardCustomThemeSettings.KEY_BORDER_ON.equals(borderMode)) {
            return 1;
        }
        if (GboardCustomThemeSettings.KEY_BORDER_OFF.equals(borderMode)) {
            return 0;
        }
        return -1;
    }

    /** Lock-free dark-mode check safe for Frosted Glass per-frame pre-draw callbacks. */
    public static boolean isEffectiveDarkModeForDraw(Context context) {
        if (context == null) return false;
        int override = lastObservedOverrideMode;
        if (override == 1) return false;
        if (override == 2) return true;
        return isSystemNightMode(context);
    }

    /**
     * Effective dark-mode state for Frosted Glass and key-border lookups without an EditorInfo.
     * Priority: active per-app override -> last EditorInfo dark/light hint -> live system uiMode.
     */
    public static boolean isEffectiveDarkMode(Context context) {
        if (context == null) return false;
        if (!GboardPatchesSettings.isUserUnlocked(context)) {
            lastObservedOverrideMode = 0;
            return isSystemNightMode(context);
        }
        SharedPreferences prefs = GboardPatchesSettings.preferencesOrNull(context);
        if (prefs == null
                || !GboardCustomThemeSettings.readEnabled(prefs)
                || !GboardCustomThemeSettings.readDayNightEnabled(prefs)) {
            lastObservedOverrideMode = 0;
            return isSystemNightMode(context);
        }
        DarkModeDecision decision = decideWithoutEditor(context, prefs);
        lastObservedOverrideMode = decision.overrideMode;
        return decision.isDark;
    }

    /** Evaluates dark mode with explicit EditorInfo priority: Per-App rule -> privateImeOptions -> system uiMode. */
    public static boolean isEffectiveDarkMode(Context context, EditorInfo editorInfo) {
        if (context == null) return false;
        SharedPreferences prefs = GboardPatchesSettings.isUserUnlocked(context)
                ? GboardPatchesSettings.preferencesOrNull(context) : null;
        return evaluateDarkModeOnly(context, prefs, editorInfo).isDark;
    }

    /** Marks the active theme state dirty so the next input start reloads immediately after settings edits. */
    public static void onThemePreferenceUpdated() {
        lastObservedOverrideMode = 0;
        if (lastLoadedStateKey != null) {
            lastLoadedStateKey = DIRTY_STATE_KEY;
        }
    }

    static boolean isSystemNightMode(Context context) {
        if (context == null) return false;
        Resources res = context.getResources();
        Configuration cfg = res == null ? null : res.getConfiguration();
        return cfg != null
                && (cfg.uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    static boolean isValidUsableSpec(Context context, String spec) {
        if (spec == null || spec.isEmpty()) return false;
        if (GboardCustomThemeSettings.isStockSentinel(spec)) {
            return true;
        }
        if (spec.startsWith(FILES_PREFIX)) {
            String fileName = spec.substring(FILES_PREFIX.length());
            if (fileName.isEmpty() || fileName.indexOf('/') >= 0 || fileName.indexOf('\\') >= 0
                    || fileName.contains("..") || fileName.indexOf('\0') >= 0) {
                return false;
            }
            File filesDir = context.getFilesDir();
            return filesDir != null && new File(filesDir, fileName).isFile();
        }
        if (spec.startsWith(ASSETS_METADATA_PREFIX)) {
            return !spec.contains("..") && spec.indexOf('\\') < 0 && spec.indexOf('\0') < 0;
        }
        return false;
    }

    public static void resetForTesting() {
        lastObservedDarkMode = false;
        lastObservedPackage = "";
        lastObservedEditorHint = 0;
        lastObservedOverrideMode = 0;
        lastLoadedStateKey = null;
    }

    private static boolean evaluateEffectiveDarkModeWithoutEditor(
            Context context, SharedPreferences prefs) {
        DarkModeDecision decision = decideWithoutEditor(context, prefs);
        lastObservedDarkMode = decision.isDark;
        lastObservedOverrideMode = decision.overrideMode;
        return decision.isDark;
    }

    private static DarkModeDecision decideWithoutEditor(
            Context context, SharedPreferences prefs) {
        String pkg = lastObservedPackage;
        if (prefs != null && pkg != null && !pkg.isEmpty()) {
            if (GboardCustomThemeSettings.readForceDayApps(prefs).contains(pkg)) {
                return new DarkModeDecision(false, lastObservedEditorHint, 1);
            }
            if (GboardCustomThemeSettings.readForceNightApps(prefs).contains(pkg)) {
                return new DarkModeDecision(true, lastObservedEditorHint, 2);
            }
        }
        int hint = lastObservedEditorHint;
        if (hint == 1) return new DarkModeDecision(false, hint, 1);
        if (hint == 2) return new DarkModeDecision(true, hint, 2);
        return new DarkModeDecision(isSystemNightMode(context), hint, 0);
    }

    private static boolean evaluateDarkModeAndRecord(
            Context context, SharedPreferences prefs, EditorInfo editorInfo) {
        DarkModeDecision decision = evaluateDarkModeOnly(context, prefs, editorInfo);
        lastObservedDarkMode = decision.isDark;
        lastObservedOverrideMode = decision.overrideMode;
        if (editorInfo != null) {
            lastObservedPackage = packageOf(editorInfo);
            lastObservedEditorHint = decision.editorHint;
        } else {
            lastObservedEditorHint = 0;
        }
        return decision.isDark;
    }

    private static DarkModeDecision evaluateDarkModeOnly(
            Context context, SharedPreferences prefs, EditorInfo editorInfo) {
        int hint = extractEditorThemeHint(context, editorInfo);
        String pkg = packageOf(editorInfo);
        if (prefs != null && !pkg.isEmpty()) {
            Set<String> forceDay = GboardCustomThemeSettings.readForceDayApps(prefs);
            if (forceDay.contains(pkg)) {
                return new DarkModeDecision(false, hint, 1);
            }
            Set<String> forceNight = GboardCustomThemeSettings.readForceNightApps(prefs);
            if (forceNight.contains(pkg)) {
                return new DarkModeDecision(true, hint, 2);
            }
        }
        if (hint == 1) return new DarkModeDecision(false, hint, 1);
        if (hint == 2) return new DarkModeDecision(true, hint, 2);
        return new DarkModeDecision(isSystemNightMode(context), hint, 0);
    }

    private static int extractEditorThemeHint(Context context, EditorInfo editorInfo) {
        if (editorInfo == null || editorInfo.privateImeOptions == null
                || editorInfo.privateImeOptions.isEmpty()) {
            return 0;
        }
        String pkg = context == null ? "" : context.getPackageName();
        String ownLight = pkg.isEmpty() ? null : pkg + ".lightMode";
        String ownDark = pkg.isEmpty() ? null : pkg + ".darkMode";
        boolean sawDark = false;
        for (String rawToken : editorInfo.privateImeOptions.split(",")) {
            String token = rawToken.trim();
            if (token.isEmpty()) continue;
            if ((ownLight != null && ownLight.equals(token))
                    || (STOCK_GBOARD_PACKAGE + ".lightMode").equals(token)) {
                return 1; // lightMode takes precedence over darkMode (matches stock Lrmu.v)
            }
            if ((ownDark != null && ownDark.equals(token))
                    || (STOCK_GBOARD_PACKAGE + ".darkMode").equals(token)) {
                sawDark = true;
            }
        }
        return sawDark ? 2 : 0;
    }

    private static String resolveValidatedSlotSpec(
            Context context, SharedPreferences prefs, boolean isDark) {
        String raw = GboardCustomThemeSettings.readSlotSpec(prefs, isDark);
        if (!isValidUsableSpec(context, raw)) {
            return null;
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            if (GboardCustomThemeSettings.SPEC_STOCK_DYNAMIC_LIGHT.equals(raw)) {
                return GboardCustomThemeSettings.SPEC_STOCK_SYSTEM_LIGHT;
            }
            if (GboardCustomThemeSettings.SPEC_STOCK_DYNAMIC_DARK.equals(raw)) {
                return GboardCustomThemeSettings.SPEC_STOCK_SYSTEM_DARK;
            }
        }
        return raw;
    }

    private static String buildStateKey(String spec, boolean isDark, String borderMode) {
        return (isDark ? "N" : "D") + "|" + (spec == null ? "" : spec) + "|"
                + (borderMode == null ? GboardCustomThemeSettings.KEY_BORDER_DEFAULT : borderMode);
    }

    private static String packageOf(EditorInfo editorInfo) {
        if (editorInfo == null || editorInfo.packageName == null) return "";
        return editorInfo.packageName.trim();
    }

    private static final class DarkModeDecision {
        final boolean isDark;
        final int editorHint;
        final int overrideMode;

        DarkModeDecision(boolean isDark, int editorHint, int overrideMode) {
            this.isDark = isDark;
            this.editorHint = editorHint;
            this.overrideMode = overrideMode;
        }
    }
}
