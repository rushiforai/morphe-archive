package dev.jason.gboardpatches.extension.longpressquickactions;

import android.content.Context;
import android.content.SharedPreferences;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

public final class GboardLongPressQuickActionsSettings {
    public static final String PREF_KEY_ENABLED = "pref_long_press_quick_actions_enabled",
            PREF_KEY_GLOBE_DRAG_ENABLED = "pref_long_press_quick_actions_globe_drag_enabled",
            PREF_KEY_SELECT_ALL_WHEN_UNSELECTED = "pref_long_press_quick_actions_select_all_when_unselected",
            PREF_KEY_SHORTCUT_PLACEMENT = "pref_long_press_quick_actions_shortcut_placement",
            DEFAULT_SHORTCUT_PLACEMENT = GboardLongPressShortcutPlacement.DEFAULT;
    public static final boolean DEFAULT_ENABLED = true, DEFAULT_GLOBE_DRAG_ENABLED = false, DEFAULT_SELECT_ALL_WHEN_UNSELECTED = false;

    private GboardLongPressQuickActionsSettings() {}

    public static boolean readEnabled(Context ctx) { SharedPreferences p = GboardPatchesSettings.preferences(ctx); ensureDefault(p); return readEnabled(p); }
    public static boolean readEnabled(SharedPreferences p) { return readBoolean(p, PREF_KEY_ENABLED, DEFAULT_ENABLED); }
    public static boolean readGlobeDragEnabled(Context ctx) { SharedPreferences p = GboardPatchesSettings.preferences(ctx); ensureDefault(p); return readGlobeDragEnabled(p); }
    public static boolean readGlobeDragEnabled(SharedPreferences p) { return readBoolean(p, PREF_KEY_GLOBE_DRAG_ENABLED, DEFAULT_GLOBE_DRAG_ENABLED); }
    public static boolean readSelectAllWhenUnselected(SharedPreferences p) { return readBoolean(p, PREF_KEY_SELECT_ALL_WHEN_UNSELECTED, DEFAULT_SELECT_ALL_WHEN_UNSELECTED); }
    public static String readShortcutPlacement(SharedPreferences p) {
        return GboardLongPressShortcutPlacement.normalize(p == null ? null : p.getAll().get(PREF_KEY_SHORTCUT_PLACEMENT));
    }

    private static boolean readBoolean(SharedPreferences p, String key, boolean def) {
        if (p == null) return def;
        Object raw = p.getAll().get(key);
        if (raw instanceof Boolean b) return b;
        if (raw instanceof String s) return "true".equalsIgnoreCase(s) || (!"false".equalsIgnoreCase(s) && def);
        return def;
    }

    public static void ensureDefault(SharedPreferences p) {
        if (p == null) return;
        SharedPreferences.Editor ed = p.edit();
        boolean changed = false;
        if (!p.contains(PREF_KEY_ENABLED)) { ed.putBoolean(PREF_KEY_ENABLED, DEFAULT_ENABLED); changed = true; }
        if (!p.contains(PREF_KEY_GLOBE_DRAG_ENABLED)) { ed.putBoolean(PREF_KEY_GLOBE_DRAG_ENABLED, DEFAULT_GLOBE_DRAG_ENABLED); changed = true; }
        if (!p.contains(PREF_KEY_SELECT_ALL_WHEN_UNSELECTED)) { ed.putBoolean(PREF_KEY_SELECT_ALL_WHEN_UNSELECTED, DEFAULT_SELECT_ALL_WHEN_UNSELECTED); changed = true; }
        if (!p.contains(PREF_KEY_SHORTCUT_PLACEMENT)) { ed.putString(PREF_KEY_SHORTCUT_PLACEMENT, DEFAULT_SHORTCUT_PLACEMENT); changed = true; }
        if (changed) ed.commit();
    }

    public static boolean writeEnabled(Context ctx, boolean v) { return writeBoolean(ctx, PREF_KEY_ENABLED, v); }
    public static boolean writeEnabled(SharedPreferences p, boolean v) { return p != null && p.edit().putBoolean(PREF_KEY_ENABLED, v).commit(); }
    public static boolean writeGlobeDragEnabled(Context ctx, boolean v) { return writeBoolean(ctx, PREF_KEY_GLOBE_DRAG_ENABLED, v); }
    public static boolean writeGlobeDragEnabled(SharedPreferences p, boolean v) { return p != null && p.edit().putBoolean(PREF_KEY_GLOBE_DRAG_ENABLED, v).commit(); }
    public static boolean writeSelectAllWhenUnselected(Context ctx, boolean v) { return writeBoolean(ctx, PREF_KEY_SELECT_ALL_WHEN_UNSELECTED, v); }
    public static boolean writeSelectAllWhenUnselected(SharedPreferences p, boolean v) { return p != null && p.edit().putBoolean(PREF_KEY_SELECT_ALL_WHEN_UNSELECTED, v).commit(); }
    public static boolean writeShortcutPlacement(Context ctx, String v) { return ctx != null && writeShortcutPlacement(GboardPatchesSettings.preferences(ctx), v); }
    public static boolean writeShortcutPlacement(SharedPreferences p, String v) {
        return p != null && p.edit().putString(PREF_KEY_SHORTCUT_PLACEMENT, GboardLongPressShortcutPlacement.normalize(v)).commit();
    }

    private static boolean writeBoolean(Context ctx, String key, boolean v) {
        return ctx != null && GboardPatchesSettings.preferences(ctx).edit().putBoolean(key, v).commit();
    }
}
