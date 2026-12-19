package app.template.extension.shared.settings;

import android.content.SharedPreferences;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/** Synchronous store over a dedicated Morphe SharedPreferences file. */
public final class SharedPreferencesSettingsStore implements SettingsStore {
    private final SharedPreferences preferences;

    public SharedPreferencesSettingsStore(SharedPreferences preferences) {
        this.preferences = Objects.requireNonNull(preferences, "preferences");
    }

    @Override
    public Map<String, Object> snapshot() {
        return new HashMap<>(preferences.getAll());
    }

    @Override
    public void replaceAll(Map<String, Object> values) {
        SharedPreferences.Editor editor = preferences.edit().clear();
        for (Map.Entry<String, Object> entry : values.entrySet()) {
            Object value = entry.getValue();
            String key = entry.getKey();
            if (value instanceof Boolean) editor.putBoolean(key, (Boolean) value);
            else if (value instanceof String) editor.putString(key, (String) value);
            else if (value instanceof Integer) editor.putInt(key, (Integer) value);
            else if (value instanceof Long) editor.putLong(key, (Long) value);
            else if (value instanceof Float) editor.putFloat(key, (Float) value);
            else throw new IllegalArgumentException("Unsupported persisted type for " + key + ": " + value);
        }
        if (!editor.commit()) {
            throw new IllegalStateException("Morphe settings commit failed");
        }
    }
}
