package app.template.extension.phaseai;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Map;
import java.util.Set;

/** Android-backed Phase AI settings stored separately from the host app's own preferences. */
public final class SharedPreferencesStore implements SettingStore {
    private static final String FILE = "phase_ai_settings";
    private final SharedPreferences preferences;

    public SharedPreferencesStore(Context context) {
        preferences = context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    @Override public boolean getBoolean(String key, boolean fallback) {
        return preferences.getBoolean(key, fallback);
    }

    @Override public String getString(String key, String fallback) {
        return preferences.getString(key, fallback);
    }

    @Override public void putBoolean(String key, boolean value) {
        preferences.edit().putBoolean(key, value).apply();
    }

    @Override public void putString(String key, String value) {
        preferences.edit().putString(key, value).apply();
    }

    @Override public void putAll(Map<String, Boolean> booleanValues, Map<String, String> stringValues) {
        SharedPreferences.Editor editor = preferences.edit();
        for (Map.Entry<String, Boolean> entry : booleanValues.entrySet()) {
            editor.putBoolean(entry.getKey(), entry.getValue());
        }
        for (Map.Entry<String, String> entry : stringValues.entrySet()) {
            editor.putString(entry.getKey(), entry.getValue());
        }
        editor.apply();
    }

    @Override public void remove(String key) {
        preferences.edit().remove(key).apply();
    }

    @Override public Set<String> keys() {
        return preferences.getAll().keySet();
    }

    @Override public void clear() {
        preferences.edit().clear().apply();
    }
}
