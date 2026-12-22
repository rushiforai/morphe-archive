package app.template.extension.phaseai;

import java.util.Map;
import java.util.Set;

/** Storage-neutral typed preferences, implemented by SharedPreferences on Android and fakes on JVM. */
public interface SettingStore {
    boolean getBoolean(String key, boolean fallback);

    String getString(String key, String fallback);

    void putBoolean(String key, boolean value);

    void putString(String key, String value);

    /** Applies a fully validated import as one store transaction. */
    void putAll(Map<String, Boolean> booleanValues, Map<String, String> stringValues);

    void remove(String key);

    Set<String> keys();

    void clear();
}
