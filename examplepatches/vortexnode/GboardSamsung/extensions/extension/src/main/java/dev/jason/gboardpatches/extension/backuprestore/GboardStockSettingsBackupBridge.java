package dev.jason.gboardpatches.extension.backuprestore;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/**
 * Safely bridges Gboard's stock user preferences (keyboard height, number row, haptics,
 * sound, glide typing, theme, access points order, etc.) into GboardPatchesBackupManager
 * while strictly filtering out internal migration, account, cache, and token keys.
 */
public final class GboardStockSettingsBackupBridge {
    private static final String TAG = "GboardPatches";
    public static final String MIRROR_PREF_FILE = "gboard_stock_settings_backup_mirror";

    private static final String[] EXCLUDED_FRAGMENTS = {
            "migration", "account", "token", "cookie", "oauth", "auth",
            "timestamp", "last_", "_last", "shown_", "_shown", "promo",
            "tooltip", "hint_", "onboarding", "cache", "federated",
            "phenotype", "superpacks", "debug", "version_code", "first_run",
            "install_", "session_", "crash", "metric", "telemetry", "sync_"
    };

    private GboardStockSettingsBackupBridge() {
    }

    public static boolean isSafeUserPreferenceKey(String key) {
        if (key == null || key.isEmpty() || key.length() > 120) {
            return false;
        }
        String lower = key.toLowerCase(Locale.ROOT);
        for (String bad : EXCLUDED_FRAGMENTS) {
            if (lower.contains(bad)) {
                return false;
            }
        }
        return true;
    }

    public static void snapshotToMirror(Context context, SharedPreferences targetMirror) {
        if (context == null || targetMirror == null) {
            return;
        }
        try {
            SharedPreferences stock = openStockPreferences(context);
            if (stock == null) {
                return;
            }
            SharedPreferences.Editor editor = targetMirror.edit().clear();
            for (Map.Entry<String, ?> entry : stock.getAll().entrySet()) {
                String key = entry.getKey();
                if (!isSafeUserPreferenceKey(key)) {
                    continue;
                }
                putTyped(editor, key, entry.getValue());
            }
            editor.commit();
        } catch (Throwable failure) {
            Log.w(TAG, "Failed to snapshot stock Gboard preferences", failure);
        }
    }

    public static boolean restoreFromMirror(Context context) {
        if (context == null) {
            return false;
        }
        try {
            SharedPreferences mirror = GboardPatchesSettings.openPreferences(context, MIRROR_PREF_FILE);
            SharedPreferences stock = openStockPreferences(context);
            if (mirror == null || stock == null) {
                return false;
            }
            SharedPreferences.Editor editor = stock.edit();
            for (Map.Entry<String, ?> entry : mirror.getAll().entrySet()) {
                String key = entry.getKey();
                if (!isSafeUserPreferenceKey(key)) {
                    continue;
                }
                putTyped(editor, key, entry.getValue());
            }
            return editor.commit();
        } catch (Throwable failure) {
            Log.w(TAG, "Failed to restore stock Gboard preferences", failure);
            return false;
        }
    }

    private static SharedPreferences openStockPreferences(Context context) {
        String pkg = context.getPackageName();
        if (pkg == null || pkg.isEmpty()) {
            return null;
        }
        return GboardPatchesSettings.openPreferences(context, pkg + "_preferences");
    }

    @SuppressWarnings("unchecked")
    private static void putTyped(SharedPreferences.Editor editor, String key, Object value) {
        if (value instanceof Boolean b) {
            editor.putBoolean(key, b);
        } else if (value instanceof Integer i) {
            editor.putInt(key, i);
        } else if (value instanceof Long l) {
            editor.putLong(key, l);
        } else if (value instanceof Float f) {
            editor.putFloat(key, f);
        } else if (value instanceof String s) {
            editor.putString(key, s);
        } else if (value instanceof Set<?> set) {
            Set<String> copy = new HashSet<>();
            for (Object item : set) {
                if (item instanceof String str) {
                    copy.add(str);
                }
            }
            editor.putStringSet(key, copy);
        }
    }
}
