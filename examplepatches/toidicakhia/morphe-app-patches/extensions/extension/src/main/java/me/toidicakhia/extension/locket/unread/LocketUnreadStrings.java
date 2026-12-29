package me.toidicakhia.extension.locket.unread;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import me.toidicakhia.extension.locket.LocketStrings;

/** Unread-owned classpath resources: no edits or load failures in shared i18n or settings registries. */
final class LocketUnreadStrings {
    private static final String RESOURCE_DIR = "/locket/unread/i18n/";
    private static final Map<String, String> ENGLISH = load("strings_en.properties");
    private static final Map<String, String> VIETNAMESE = load("strings_vi.properties");

    private LocketUnreadStrings() {
    }

    static String text(String key) {
        String english = ENGLISH.get(key);
        String value = LocketStrings.isVietnamese() ? VIETNAMESE.get(key) : null;
        if (value != null) return value;
        return english != null ? english : key;
    }

    static String text(String key, Object argument) {
        return String.format(java.util.Locale.US, text(key), argument);
    }

    private static Map<String, String> load(String resourceName) {
        Properties properties = new Properties();
        try (InputStream stream = LocketUnreadStrings.class.getClassLoader().getResourceAsStream(
                RESOURCE_DIR.substring(1) + resourceName)) {
            if (stream == null) return Collections.emptyMap();
            try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                properties.load(reader);
            }
        } catch (IOException ignored) {
            return Collections.emptyMap();
        }
        Map<String, String> result = new HashMap<>();
        for (String key : properties.stringPropertyNames()) {
            result.put(key, properties.getProperty(key));
        }
        return Collections.unmodifiableMap(result);
    }
}
