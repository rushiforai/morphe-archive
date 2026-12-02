package io.github.liongalahad.nuviotv.extension.shared.playback;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.MissingResourceException;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Language identifiers commonly used in external subtitle filenames. */
public final class SidecarLanguage {
    private static final Map<String, String> LANGUAGES = languages();
    private static final Set<String> COUNTRIES = new HashSet<>(Arrays.asList(Locale.getISOCountries()));
    private static final Pattern TAG = Pattern.compile(
            "([a-z]{2,3})(?:-([a-z]{4}))?(?:-([a-z]{2}|[0-9]{3}))?");

    private SidecarLanguage() {}

    public static String languageTag(String token) {
        if (token == null) return null;
        String key = token.trim().toLowerCase(Locale.ROOT).replace('_', '-');
        // These are filename accessibility markers, including the ISO code for Southern Kurdish.
        if (key.equals("sdh") || key.equals("cc")) return null;
        String language = LANGUAGES.get(key);
        if (language != null) return language;
        Matcher tag = TAG.matcher(key);
        if (!tag.matches()) return null;
        language = LANGUAGES.get(tag.group(1));
        if (language == null) return null;
        String script = tag.group(2);
        String region = tag.group(3);
        if (script != null) language += "-" + Character.toUpperCase(script.charAt(0)) + script.substring(1);
        // "eng-hi" conventionally denotes an English hearing-impaired subtitle.
        if (region != null && !region.equals("hi") && !region.equals("cc")) {
            String upper = region.toUpperCase(Locale.ROOT);
            if (upper.length() == 2 && !COUNTRIES.contains(upper)) return null;
            language += "-" + upper;
        }
        return language;
    }

    private static Map<String, String> languages() {
        Map<String, String> languages = new HashMap<>();
        for (String code : Locale.getISOLanguages()) {
            Locale locale = Locale.forLanguageTag(code);
            String canonical = locale.getLanguage();
            languages.put(code, canonical);
            languages.put(locale.getDisplayLanguage(Locale.ENGLISH).toLowerCase(Locale.ROOT), canonical);
            languages.put(locale.getDisplayLanguage(locale).toLowerCase(Locale.ROOT), canonical);
            try {
                languages.put(locale.getISO3Language(), canonical);
            } catch (MissingResourceException ignored) {
                // Some Android images omit ISO-639-2 data for individual languages.
            }
        }
        languages.put("fre", "fr");
        languages.put("ger", "de");
        languages.put("dut", "nl");
        languages.put("chi", "zh");
        languages.put("cze", "cs");
        languages.put("gre", "el");
        languages.put("rum", "ro");
        languages.put("brazilian portuguese", "pt-BR");
        languages.put("latin american spanish", "es-419");
        languages.put("simplified chinese", "zh-Hans");
        languages.put("traditional chinese", "zh-Hant");
        return languages;
    }
}
