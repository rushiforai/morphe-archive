package dev.jason.gboardpatches.extension.advisor;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

import dev.jason.gboardpatches.extension.frostedglass.GboardFrostedGlassSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/** Dismissals, display flags, and the one reversible quick fix. */
public final class GboardPatchAdvisorSettings {
    public static final String PREF_DISMISSED_RULES =
            "pref_patch_advisor_dismissed_rules";
    public static final String PREF_SHOW_DISMISSED =
            "pref_patch_advisor_show_dismissed";

    private static final String PREF_UNDO_GLASS_MODE =
            "pref_patch_advisor_undo_glass_mode";
    private static final String PREF_UNDO_GLASS_OPACITY =
            "pref_patch_advisor_undo_glass_opacity";
    private static final int FIXED_GLASS_OPACITY = 65;

    private GboardPatchAdvisorSettings() {
    }

    public static Set<String> readDismissed(Context context) {
        SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(context);
        if (preferences == null) {
            return Collections.emptySet();
        }
        try {
            Set<String> stored = preferences.getStringSet(PREF_DISMISSED_RULES, null);
            return stored == null
                    ? Collections.<String>emptySet()
                    : new LinkedHashSet<String>(stored);
        } catch (Throwable ignored) {
            return Collections.emptySet();
        }
    }

    public static boolean dismiss(Context context, String ruleId) {
        if (ruleId == null || ruleId.isEmpty()) {
            return false;
        }
        Set<String> dismissed = new LinkedHashSet<String>(readDismissed(context));
        if (!dismissed.add(ruleId)) {
            return true;
        }
        return writeDismissed(context, dismissed);
    }

    public static boolean restore(Context context, String ruleId) {
        if (ruleId == null || ruleId.isEmpty()) {
            return false;
        }
        Set<String> dismissed = new LinkedHashSet<String>(readDismissed(context));
        if (!dismissed.remove(ruleId)) {
            return true;
        }
        return writeDismissed(context, dismissed);
    }

    public static boolean resetDismissed(Context context) {
        SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(context);
        if (preferences == null) {
            return false;
        }
        try {
            return preferences.edit().remove(PREF_DISMISSED_RULES).commit();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean readShowDismissed(Context context) {
        SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(context);
        return preferences != null
                && preferences.getBoolean(PREF_SHOW_DISMISSED, false);
    }

    public static boolean writeShowDismissed(Context context, boolean show) {
        SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(context);
        return preferences != null
                && preferences.edit().putBoolean(PREF_SHOW_DISMISSED, show).commit();
    }

    public static boolean hasGlassQuickFixUndo(Context context) {
        SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(context);
        return preferences != null
                && preferences.contains(PREF_UNDO_GLASS_MODE)
                && preferences.contains(PREF_UNDO_GLASS_OPACITY);
    }

    /**
     * Remembers the current Frosted Glass transparency, then lowers it to 65%. The remembered
     * values are only preference snapshots, never user content.
     */
    public static boolean applyGlassQuickFix(Context context) {
        SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(context);
        if (preferences == null) {
            return false;
        }
        try {
            String mode = GboardFrostedGlassSettings.readTransparencyMode(preferences);
            int opacity = GboardFrostedGlassSettings.readCustomOpacity(preferences);
            if (!preferences.edit()
                    .putString(PREF_UNDO_GLASS_MODE, mode)
                    .putInt(PREF_UNDO_GLASS_OPACITY, opacity)
                    .commit()) {
                return false;
            }
            return GboardFrostedGlassSettings.writeTransparencyMode(
                            context, GboardFrostedGlassSettings.TRANSPARENCY_MODE_CUSTOM)
                    && GboardFrostedGlassSettings.writeCustomOpacity(
                            context, FIXED_GLASS_OPACITY);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean undoGlassQuickFix(Context context) {
        SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(context);
        if (preferences == null || !hasGlassQuickFixUndo(context)) {
            return false;
        }
        try {
            String mode = preferences.getString(
                    PREF_UNDO_GLASS_MODE,
                    GboardFrostedGlassSettings.TRANSPARENCY_MODE_THEME);
            int opacity = preferences.getInt(
                    PREF_UNDO_GLASS_OPACITY,
                    GboardFrostedGlassSettings.DEFAULT_CUSTOM_OPACITY);
            boolean restored = GboardFrostedGlassSettings.writeTransparencyMode(context, mode)
                    && GboardFrostedGlassSettings.writeCustomOpacity(context, opacity);
            if (restored) {
                preferences.edit()
                        .remove(PREF_UNDO_GLASS_MODE)
                        .remove(PREF_UNDO_GLASS_OPACITY)
                        .commit();
            }
            return restored;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean writeDismissed(Context context, Set<String> dismissed) {
        SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(context);
        if (preferences == null) {
            return false;
        }
        try {
            return preferences.edit()
                    .putStringSet(PREF_DISMISSED_RULES,
                            dismissed == null
                                    ? Collections.<String>emptySet()
                                    : new LinkedHashSet<String>(dismissed))
                    .commit();
        } catch (Throwable ignored) {
            return false;
        }
    }
}
