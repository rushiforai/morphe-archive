package e.e.a;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.CheckBoxPreference;
import android.preference.PreferenceManager;

import java.util.Map;

final class PlayerSettings {
    private static final String INERTIA = "floating_player_inertia";
    private static final String DOUBLE_TAP_SEEK = "popup_double_tap_seek";
    private static final boolean INERTIA_DEFAULT = true;

    private PlayerSettings() {}

    static void registerBackupTypes(Map<String, String> types) {
        types.put(INERTIA, "boolean");
        types.put(DOUBLE_TAP_SEEK, "boolean");
    }

    static void configureInertia(CheckBoxPreference preference) {
        preference.setKey(INERTIA);
        preference.setDefaultValue(INERTIA_DEFAULT);
    }

    static String inertiaKey() {
        return INERTIA;
    }

    static boolean inertiaEnabled(Context context) {
        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(context);
        try {
            return preferences.getBoolean(INERTIA, INERTIA_DEFAULT);
        } catch (ClassCastException mismatch) {
            Object stored = preferences.getAll().get(INERTIA);
            if (stored instanceof Boolean) return (Boolean) stored;
            if ("true".equals(stored) || "false".equals(stored)) {
                // Interpret legacy values without an asynchronous write competing with settings import.
                return Boolean.parseBoolean((String) stored);
            }
            return INERTIA_DEFAULT;
        }
    }
}
