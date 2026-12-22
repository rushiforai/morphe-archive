package android.os;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Config reads this in-memory fixture through reflection. No real system properties are touched. */
public final class SystemProperties {
    public static final Map<String, String> settings = new ConcurrentHashMap<>();

    private SystemProperties() {
    }

    public static String get(String name) {
        return settings.getOrDefault(name.substring(name.lastIndexOf('.') + 1), "");
    }
}
