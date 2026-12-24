package app.morphe.extension.shared.patches.developer;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import app.morphe.extension.shared.patches.PhenotypeFlagManager;

/**
 * Reads and writes the preference files for a settings export or import. Runs only when the user
 * taps Export or Import in Morphe Settings; nothing here is scheduled or run in the background.
 */
public final class SettingsBackupManager {
    private SettingsBackupManager() {}

    public static String exportText(Context context) {
        if (context == null) return null;
        Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        Map<String, Map<String, ?>> sections = new LinkedHashMap<>();
        for (String store : SettingsBackupCodec.SETTINGS_STORES) {
            try { sections.put(store, app.getSharedPreferences(store, Context.MODE_PRIVATE).getAll()); } catch (Throwable ignored) {}
        }
        try {
            SharedPreferences flags = PhenotypeFlagManager.getPrefs(app);
            sections.put(SettingsBackupCodec.SECTION_FLAGS, flags.getAll());
            Map<String, Object> ids = new LinkedHashMap<>();
            Set<String> custom = flags.getStringSet(PhenotypeFlagManager.CUSTOM_FLAGS_KEY, null);
            if (custom != null) for (String id : custom) ids.put(id, Boolean.TRUE);
            sections.put(SettingsBackupCodec.SECTION_CUSTOM_FLAG_IDS, ids);
        } catch (Throwable ignored) {}
        return SettingsBackupCodec.encode(System.currentTimeMillis(), sections);
    }

    /** Number of values a decoded export would write, per kind: [settings, flags]. */
    public static int[] count(SettingsBackupCodec.Backup backup) {
        int settings = 0, flags = 0;
        if (backup != null) {
            for (Map.Entry<String, Map<String, Object>> e : backup.sections.entrySet()) {
                if (SettingsBackupCodec.SETTINGS_STORES.contains(e.getKey())) settings += e.getValue().size();
                else if (SettingsBackupCodec.SECTION_FLAGS.equals(e.getKey())) flags += e.getValue().size();
            }
        }
        return new int[]{settings, flags};
    }

    /** Merges the export into the current settings (existing keys not in the export are kept). */
    public static int apply(Context context, SettingsBackupCodec.Backup backup) {
        if (context == null || backup == null) return 0;
        Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        int applied = 0;
        for (Map.Entry<String, Map<String, Object>> e : backup.sections.entrySet()) {
            String section = e.getKey();
            try {
                if (SettingsBackupCodec.SETTINGS_STORES.contains(section)) {
                    SharedPreferences.Editor ed = app.getSharedPreferences(section, Context.MODE_PRIVATE).edit();
                    applied += putAll(ed, e.getValue());
                    ed.commit();
                } else if (SettingsBackupCodec.SECTION_FLAGS.equals(section)) {
                    SharedPreferences.Editor ed = PhenotypeFlagManager.getPrefs(app).edit();
                    applied += putAll(ed, e.getValue());
                    ed.commit();
                } else if (SettingsBackupCodec.SECTION_CUSTOM_FLAG_IDS.equals(section)) {
                    SharedPreferences flags = PhenotypeFlagManager.getPrefs(app);
                    Set<String> ids = new HashSet<>();
                    Set<String> current = flags.getStringSet(PhenotypeFlagManager.CUSTOM_FLAGS_KEY, null);
                    if (current != null) ids.addAll(current);
                    ids.addAll(e.getValue().keySet());
                    flags.edit().putStringSet(PhenotypeFlagManager.CUSTOM_FLAGS_KEY, ids).commit();
                }
            } catch (Throwable ignored) {}
        }
        return applied;
    }

    private static int putAll(SharedPreferences.Editor ed, Map<String, Object> values) {
        int n = 0;
        for (Map.Entry<String, Object> v : values.entrySet()) {
            Object o = v.getValue();
            if (o instanceof Boolean) ed.putBoolean(v.getKey(), (Boolean) o);
            else if (o instanceof Long) ed.putLong(v.getKey(), (Long) o);
            else if (o instanceof Integer) ed.putInt(v.getKey(), (Integer) o);
            else if (o instanceof Float) ed.putFloat(v.getKey(), (Float) o);
            else if (o instanceof String) ed.putString(v.getKey(), (String) o);
            else continue;
            n++;
        }
        return n;
    }
}
