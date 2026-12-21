package dev.jason.gboardpatches.extension.settings;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Build;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class GboardSettingsLocaleManager {
    public static final String LANGUAGE_SYSTEM = "system";
    public static final String LANGUAGE_ENGLISH = "en";
    public static final String LANGUAGE_RUSSIAN = "ru";

    public static final List<String> SUPPORTED_LANGUAGES = Collections.unmodifiableList(Arrays.asList(
            "en", "ru", "uk", "es", "pt", "de", "fr", "it", "pl", "tr",
            "ar", "fa", "hi", "zh", "ja", "ko", "id", "vi", "nl", "sw"));

    private static final Map<String, String> NATIVE_LABELS = createNativeLabels();

    private GboardSettingsLocaleManager() {
    }

    private static Map<String, String> createNativeLabels() {
        Map<String, String> map = new LinkedHashMap<String, String>();
        map.put("en", "English");
        map.put("ru", "Русский");
        map.put("uk", "Українська");
        map.put("es", "Español");
        map.put("pt", "Português");
        map.put("de", "Deutsch");
        map.put("fr", "Français");
        map.put("it", "Italiano");
        map.put("pl", "Polski");
        map.put("tr", "Türkçe");
        map.put("ar", "العربية");
        map.put("fa", "فارسی");
        map.put("hi", "हिन्दी");
        map.put("zh", "中文");
        map.put("ja", "日本語");
        map.put("ko", "한국어");
        map.put("id", "Bahasa Indonesia");
        map.put("vi", "Tiếng Việt");
        map.put("nl", "Nederlands");
        map.put("sw", "Kiswahili");
        return Collections.unmodifiableMap(map);
    }

    public static String nativeLabel(String languageTag) {
        String label = NATIVE_LABELS.get(languageTag);
        return label != null ? label : "English";
    }

    public static boolean isSupportedLanguageTag(String tag) {
        return tag != null && NATIVE_LABELS.containsKey(tag);
    }

    public static String readLanguagePreference(SharedPreferences preferences) {
        if (preferences == null) {
            return LANGUAGE_SYSTEM;
        }
        return normalizePreferenceValue(
                preferences.getString(
                        GboardPatchesSettings.PREF_KEY_SETTINGS_UI_LANGUAGE,
                        GboardSettingsLocaleManager.LANGUAGE_SYSTEM));
    }

    public static void writeLanguagePreference(Context context, String value) {
        if (context == null) {
            return;
        }
        GboardPatchesSettings.preferences(context)
                .edit()
                .putString(
                        GboardPatchesSettings.PREF_KEY_SETTINGS_UI_LANGUAGE,
                        normalizePreferenceValue(value))
                .apply();
    }

    public static String resolveEffectiveLanguageTag(String preferenceValue, Locale deviceLocale) {
        String normalizedPreference = normalizePreferenceValue(preferenceValue);
        if (!LANGUAGE_SYSTEM.equals(normalizedPreference)) {
            return normalizedPreference;
        }
        Locale locale = deviceLocale != null ? deviceLocale : Locale.getDefault();
        return matchSupportedLocale(locale);
    }

    public static String matchSupportedLocale(Locale locale) {
        if (locale == null) {
            return LANGUAGE_ENGLISH;
        }
        String lang = locale.getLanguage();
        if (lang == null || lang.isEmpty()) {
            return LANGUAGE_ENGLISH;
        }
        String lower = lang.toLowerCase(Locale.ROOT);
        if ("in".equals(lower)) {
            return "id";
        }
        if (NATIVE_LABELS.containsKey(lower)) {
            return lower;
        }
        return LANGUAGE_ENGLISH;
    }

    public static Context wrapContext(Context base) {
        if (base == null) {
            return null;
        }
        try {
            SharedPreferences preferences = GboardPatchesSettings.preferences(base);
            Locale locale = toLocale(resolveEffectiveLanguageTag(
                    readLanguagePreference(preferences),
                    extractDeviceLocale(base)));
            Configuration configuration = new Configuration(base.getResources().getConfiguration());
            configuration.setLocale(locale);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                configuration.setLocales(new android.os.LocaleList(locale));
            }
            return base.createConfigurationContext(configuration);
        } catch (Throwable ignored) {
            return base;
        }
    }

    private static Locale extractDeviceLocale(Context context) {
        if (context == null || context.getResources() == null) {
            return Locale.getDefault();
        }
        Configuration configuration = context.getResources().getConfiguration();
        if (configuration == null) {
            return Locale.getDefault();
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N
                && configuration.getLocales() != null
                && !configuration.getLocales().isEmpty()) {
            return configuration.getLocales().get(0);
        }
        Locale locale = configuration.locale;
        return locale != null ? locale : Locale.getDefault();
    }

    private static Locale toLocale(String languageTag) {
        if (languageTag != null && NATIVE_LABELS.containsKey(languageTag)) {
            return Locale.forLanguageTag(languageTag);
        }
        return Locale.ENGLISH;
    }

    static String normalizePreferenceValue(String value) {
        if (value == null || value.isEmpty() || LANGUAGE_SYSTEM.equals(value)) {
            return LANGUAGE_SYSTEM;
        }
        if ("in".equals(value)) {
            return "id";
        }
        if (NATIVE_LABELS.containsKey(value)) {
            return value;
        }
        return LANGUAGE_SYSTEM;
    }
}
