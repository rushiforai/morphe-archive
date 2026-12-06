package app.hoitruyenchu.extension.itruyenchu.patches.shared;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * JVM test double of HtcSettings, loaded before the real class (see scripts/cd/unit_tests.py).
 * The app's AsyncStorage is a map the tests fill: {@code HtcSettings.STORAGE.put("htc_sync_deleted", ...)}.
 * Only the members the tested code calls exist here; add more when a test needs them.
 */
public final class HtcSettings {
    public static final Map<String, String> STORAGE = new ConcurrentHashMap<>();
    public static final Map<String, Object> VALUES = new ConcurrentHashMap<>();

    private HtcSettings() {
    }

    public static String readStorage(String key) {
        return STORAGE.get(key);
    }

    public static boolean writeStorage(String key, String value) {
        if (value == null) STORAGE.remove(key);
        else STORAGE.put(key, value);
        return true;
    }

    public static boolean getBool(String key, boolean def) {
        Object v = VALUES.get(key);
        return v instanceof Boolean ? (Boolean) v : def;
    }

    public static int getInt(String key, int def) {
        Object v = VALUES.get(key);
        return v instanceof Number ? ((Number) v).intValue() : def;
    }

    public static String getString(String key, String def) {
        Object v = VALUES.get(key);
        return v instanceof String ? (String) v : def;
    }

    /** No Android application on the JVM. */
    public static android.content.Context context() {
        return null;
    }

    /** Clears storage and settings between tests. */
    public static void reset() {
        STORAGE.clear();
        VALUES.clear();
    }
}
