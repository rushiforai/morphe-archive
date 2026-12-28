package dev.jason.gboardpatches.extension.longpressquickactions;

import android.content.Context;
import android.content.SharedPreferences;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

public final class GboardLongPressQuickActionsSettings {
    public static final String PREF_KEY_DISABLE_ENTER_ONE_HANDED =
            "pref_long_press_quick_actions_disable_enter_one_handed";
    public static final String PREF_KEY_WHATSAPP_ENTER_KEY =
            "pref_long_press_quick_actions_whatsapp_enter_key";
    public static final String PREF_KEY_CIRCLE_TO_SEARCH_ENTER_KEY =
            "pref_long_press_quick_actions_circle_to_search_enter_key";
    public static final boolean DEFAULT_WHATSAPP_ENTER_KEY = false;
    public static final String PREF_KEY_STRIP_SPACE_BEFORE_PUNCT =
            "pref_long_press_quick_actions_strip_space_before_punct";
    public static final boolean DEFAULT_STRIP_SPACE_BEFORE_PUNCT = true;
    public static final boolean DEFAULT_DISABLE_ENTER_ONE_HANDED = false;
    public static final String PREF_KEY_ALL_LAYOUTS =
            "pref_long_press_quick_actions_all_layouts";
    public static final boolean DEFAULT_ALL_LAYOUTS = true;

    public static final String PREF_KEY_ENABLED =
            "pref_long_press_quick_actions_enabled";
    public static final String PREF_KEY_GLOBE_DRAG_ENABLED =
            "pref_long_press_quick_actions_globe_drag_enabled";
    public static final String PREF_KEY_SELECT_ALL_WHEN_UNSELECTED =
            "pref_long_press_quick_actions_select_all_when_unselected";
    public static final String PREF_KEY_SHORTCUT_PLACEMENT =
            "pref_long_press_quick_actions_shortcut_placement";
    public static final boolean DEFAULT_ENABLED = true;
    public static final boolean DEFAULT_GLOBE_DRAG_ENABLED = false;
    public static final boolean DEFAULT_SELECT_ALL_WHEN_UNSELECTED = false;
    public static final String DEFAULT_SHORTCUT_PLACEMENT =
            GboardLongPressShortcutPlacement.DEFAULT;

    private GboardLongPressQuickActionsSettings() {
    }

    public static boolean readEnabled(Context context) {
        SharedPreferences preferences = GboardPatchesSettings.preferences(context);
        ensureDefault(preferences);
        return readEnabled(preferences);
    }

    public static boolean readEnabled(SharedPreferences preferences) {
        return readBoolean(preferences, PREF_KEY_ENABLED, DEFAULT_ENABLED);
    }

    public static boolean readGlobeDragEnabled(Context context) {
        SharedPreferences preferences = GboardPatchesSettings.preferences(context);
        ensureDefault(preferences);
        return readGlobeDragEnabled(preferences);
    }

    public static boolean readGlobeDragEnabled(SharedPreferences preferences) {
        return readBoolean(preferences, PREF_KEY_GLOBE_DRAG_ENABLED,
                DEFAULT_GLOBE_DRAG_ENABLED);
    }

    public static boolean readSelectAllWhenUnselected(SharedPreferences preferences) {
        return readBoolean(preferences, PREF_KEY_SELECT_ALL_WHEN_UNSELECTED,
                DEFAULT_SELECT_ALL_WHEN_UNSELECTED);
    }

    /** Returns {@code first} or {@code last}; see {@link GboardLongPressShortcutPlacement}. */
    public static String readShortcutPlacement(SharedPreferences preferences) {
        return GboardLongPressShortcutPlacement.normalize(preferences == null
                ? null : preferences.getAll().get(PREF_KEY_SHORTCUT_PLACEMENT));
    }

    private static boolean readBoolean(SharedPreferences preferences, String key,
            boolean defaultValue) {
        if (preferences == null) {
            return defaultValue;
        }
        Object raw = preferences.getAll().get(key);
        if (raw instanceof Boolean value) {
            return value.booleanValue();
        }
        if (raw instanceof String value) {
            if ("true".equalsIgnoreCase(value)) {
                return true;
            }
            if ("false".equalsIgnoreCase(value)) {
                return false;
            }
        }
        return defaultValue;
    }

    public static void ensureDefault(SharedPreferences preferences) {
        if (preferences == null) {
            return;
        }
        SharedPreferences.Editor editor = preferences.edit();
        boolean changed = false;
        if (!preferences.contains(PREF_KEY_ENABLED)) {
            editor.putBoolean(PREF_KEY_ENABLED, DEFAULT_ENABLED);
            changed = true;
        }
        if (!preferences.contains(PREF_KEY_GLOBE_DRAG_ENABLED)) {
            editor.putBoolean(PREF_KEY_GLOBE_DRAG_ENABLED, DEFAULT_GLOBE_DRAG_ENABLED);
            changed = true;
        }
        if (!preferences.contains(PREF_KEY_SELECT_ALL_WHEN_UNSELECTED)) {
            editor.putBoolean(PREF_KEY_SELECT_ALL_WHEN_UNSELECTED,
                    DEFAULT_SELECT_ALL_WHEN_UNSELECTED);
            changed = true;
        }
        if (!preferences.contains(PREF_KEY_SHORTCUT_PLACEMENT)) {
            editor.putString(PREF_KEY_SHORTCUT_PLACEMENT, DEFAULT_SHORTCUT_PLACEMENT);
            changed = true;
        }
        if (changed) {
            editor.commit();
        }
    }

    public static boolean writeEnabled(Context context, boolean enabled) {
        return writeBoolean(context, PREF_KEY_ENABLED, enabled);
    }

    public static boolean writeEnabled(SharedPreferences preferences, boolean enabled) {
        if (preferences == null) {
            return false;
        }
        return preferences.edit()
                .putBoolean(PREF_KEY_ENABLED, enabled)
                .commit();
    }

    public static boolean writeGlobeDragEnabled(Context context, boolean enabled) {
        return writeBoolean(context, PREF_KEY_GLOBE_DRAG_ENABLED, enabled);
    }

    public static boolean writeGlobeDragEnabled(SharedPreferences preferences,
            boolean enabled) {
        if (preferences == null) {
            return false;
        }
        return preferences.edit()
                .putBoolean(PREF_KEY_GLOBE_DRAG_ENABLED, enabled)
                .commit();
    }

    public static boolean writeSelectAllWhenUnselected(Context context, boolean enabled) {
        return writeBoolean(context, PREF_KEY_SELECT_ALL_WHEN_UNSELECTED, enabled);
    }

    // Settings UI writes share the same owner; runtime reads use the guarded settings snapshot.
    private static boolean writeBoolean(Context context, String key, boolean enabled) {
        return context != null && GboardPatchesSettings.preferences(context).edit()
                .putBoolean(key, enabled).commit();
    }

    public static boolean writeSelectAllWhenUnselected(SharedPreferences preferences,
            boolean enabled) {
        return preferences != null && preferences.edit()
                .putBoolean(PREF_KEY_SELECT_ALL_WHEN_UNSELECTED, enabled)
                .commit();
    }

    public static boolean writeShortcutPlacement(Context context, String placement) {
        return context != null && writeShortcutPlacement(
                GboardPatchesSettings.preferences(context), placement);
    }

    public static boolean writeShortcutPlacement(SharedPreferences preferences,
            String placement) {
        return preferences != null && preferences.edit()
                .putString(PREF_KEY_SHORTCUT_PLACEMENT,
                        GboardLongPressShortcutPlacement.normalize(placement))
                .commit();
    }
    public static boolean readDisableEnterOneHanded(SharedPreferences preferences) {
        return readBoolean(preferences, PREF_KEY_DISABLE_ENTER_ONE_HANDED,
                DEFAULT_DISABLE_ENTER_ONE_HANDED);
    }

    public static boolean writeDisableEnterOneHanded(Context context, boolean disabled) {
        return writeBoolean(context, PREF_KEY_DISABLE_ENTER_ONE_HANDED, disabled);
    }

    public static boolean writeDisableEnterOneHanded(SharedPreferences preferences,
            boolean disabled) {
        return preferences != null && preferences.edit()
                .putBoolean(PREF_KEY_DISABLE_ENTER_ONE_HANDED, disabled)
                .commit();
    }

    public static boolean readWhatsAppEnterKey(SharedPreferences preferences) {
        return preferences != null
                && preferences.getBoolean(PREF_KEY_WHATSAPP_ENTER_KEY, DEFAULT_WHATSAPP_ENTER_KEY);
    }

    public static boolean isWhatsAppEnterKeyEnabled(Context context) {
        return GboardPatchesSettings.readRuntimeSetting(
                context,
                GboardLongPressQuickActionsSettings::readWhatsAppEnterKey,
                DEFAULT_WHATSAPP_ENTER_KEY);
    }

    public static boolean writeWhatsAppEnterKey(Context context, boolean enabled) {
        if (context == null) {
            return false;
        }
        return writeWhatsAppEnterKey(GboardPatchesSettings.preferencesOrNull(context), enabled);
    }

    public static boolean writeWhatsAppEnterKey(SharedPreferences preferences, boolean enabled) {
        if (preferences == null) {
            return false;
        }
        return preferences.edit().putBoolean(PREF_KEY_WHATSAPP_ENTER_KEY, enabled).commit();
    }

    public static boolean isStripSpaceBeforePunctuationEnabled(Context context) {
        return GboardPatchesSettings.readRuntimeSetting(
                context,
                preferences -> readBoolean(preferences, PREF_KEY_STRIP_SPACE_BEFORE_PUNCT,
                        DEFAULT_STRIP_SPACE_BEFORE_PUNCT),
                DEFAULT_STRIP_SPACE_BEFORE_PUNCT);
    }

    public static boolean writeStripSpaceBeforePunctuation(Context context, boolean enabled) {
        return writeBoolean(context, PREF_KEY_STRIP_SPACE_BEFORE_PUNCT, enabled);
    }

    public static boolean isCircleToSearchEnterKeyEnabled(Context context) {
        if (context == null || !dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability
                .hasFeature(context, dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability.FEATURE_CIRCLE_TO_SEARCH_ENTER_KEY)) {
            return false;
        }
        android.content.SharedPreferences preferences = dev.jason.gboardpatches.extension.settings.GboardPatchesSettings.preferencesOrNull(context);
        if (preferences == null) {
            return true;
        }
        try {
            return preferences.getBoolean(PREF_KEY_CIRCLE_TO_SEARCH_ENTER_KEY, true);
        } catch (ClassCastException ignored) {
            return true;
        }
    }

    public static boolean writeCircleToSearchEnterKey(Context context, boolean enabled) {
        if (context == null) {
            return false;
        }
        android.content.SharedPreferences preferences = dev.jason.gboardpatches.extension.settings.GboardPatchesSettings.preferencesOrNull(context);
        if (preferences == null) {
            return false;
        }
        try {
            return preferences.edit().putBoolean(PREF_KEY_CIRCLE_TO_SEARCH_ENTER_KEY, enabled).commit();
        } catch (RuntimeException unavailable) {
            return false;
        }
    }
}
