/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;

/**
 * Looks up localized Locket Extra UI text by string ID.
 *
 * <p>Messages live in the patches project at
 * {@code patches/src/main/resources/locket/i18n/} and are shipped into the
 * patched APK at the same classpath path by {@code locketExtraStringsPatch}
 * (the dex-only extension bundle cannot carry resources itself):
 * {@code strings_en.properties} is the source of truth and fallback, and
 * {@code strings_vi.properties} holds Vietnamese translations. Calls pass IDs such as
 * {@code locket.all}; missing Vietnamese entries fall back to English, and unknown IDs
 * fall back to the ID itself.
 */
public final class LocketStrings {
    public static final String LANG_EN = "en";
    public static final String LANG_VI = "vi";

    private static final String RESOURCE_DIR = "/locket/i18n/";
    private static final Map<String, String> ENGLISH = load("strings_en.properties");
    private static final Map<String, String> VIETNAMESE = load("strings_vi.properties");
    private static volatile String activeLanguage = LANG_EN;

    private LocketStrings() {
    }

    public static void setLanguage(String language) {
        activeLanguage = LANG_VI.equals(language) ? LANG_VI : LANG_EN;
    }

    public static String language() {
        return activeLanguage;
    }

    public static boolean isVietnamese() {
        return LANG_VI.equals(activeLanguage);
    }

    static void resetForTest() {
        activeLanguage = LANG_EN;
    }

    static int dictionarySizeForTest() {
        return ENGLISH.size();
    }

    static int vietnameseSizeForTest() {
        return VIETNAMESE.size();
    }

    static boolean hasTranslationForTest(String id) {
        return id != null && ENGLISH.containsKey(id) && VIETNAMESE.containsKey(id);
    }

    static boolean hasEnglishForTest(String id) {
        return id != null && ENGLISH.containsKey(id);
    }

    static String englishForTest(String id) {
        return ENGLISH.get(id);
    }

    public static String t(String id) {
        return t(id, (Object[]) null);
    }

    public static String t(String id, Object... args) {
        return tForLanguage(activeLanguage, id, args);
    }

    public static String tForLanguage(String language, String id, Object... args) {
        if (id == null) {
            return null;
        }
        if (id.isEmpty()) {
            return id;
        }
        String pattern = null;
        if (LANG_VI.equals(language)) {
            pattern = VIETNAMESE.get(id);
        }
        if (pattern == null) {
            pattern = ENGLISH.get(id);
        }
        if (pattern == null) {
            pattern = id;
        }
        if (args == null || args.length == 0) {
            return pattern;
        }
        try {
            return String.format(Locale.US, pattern, args);
        } catch (RuntimeException e) {
            return pattern;
        }
    }

    public static String languageLabel(String value) {
        if (LANG_VI.equals(value)) {
            return "Tiếng Việt";
        }
        if (LANG_EN.equals(value)) {
            return "English";
        }
        return t("locket.auto");
    }

    private static Map<String, String> load(String resourceName) {
        Properties properties = new Properties();
        try (InputStream stream = LocketStrings.class.getResourceAsStream(RESOURCE_DIR + resourceName)) {
            if (stream == null) {
                return Collections.emptyMap();
            }
            try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                properties.load(reader);
            }
        } catch (IOException e) {
            return Collections.emptyMap();
        }
        Map<String, String> result = new HashMap<>(properties.size());
        for (String name : properties.stringPropertyNames()) {
            result.put(name, properties.getProperty(name));
        }
        return Collections.unmodifiableMap(result);
    }
}
