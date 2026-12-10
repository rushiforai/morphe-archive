package app.morphe.extension.cpuz.lang;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Registry of the bundled catalogs.
 *
 * To add a language: create a class like {@link PtBr} (same keys, translated values), add its tag to
 * {@link #TAGS}, map it in {@link #pairs(String)} and, if the locale does not match by language code
 * alone, in {@link #match(Locale)}.
 */
public final class Languages {
    private Languages() {}

    /** Tags the patch accepts for the "language" option (besides "auto"). */
    public static final String[] TAGS = { "pt-BR", "es", "ru", "de", "hi", "fr", "it", "tr", "ja", "ko", "zh-CN", "ar" };

    /** Returns the {English, translation, ...} pairs for a supported tag, or null. */
    public static String[] pairs(String tag) {
        if (tag == null) return null;
        switch (tag) {
            case "pt-BR": return PtBr.PAIRS;
            case "es": return Es.PAIRS;
            case "ru": return Ru.PAIRS;
            case "de": return De.PAIRS;
            case "hi": return Hi.PAIRS;
            case "fr": return Fr.PAIRS;
            case "it": return It.PAIRS;
            case "tr": return Tr.PAIRS;
            case "ja": return Ja.PAIRS;
            case "ko": return Ko.PAIRS;
            case "zh-CN": return ZhCn.PAIRS;
            case "ar": return Ar.PAIRS;
            default: return null;
        }
    }

    /** Builds the lookup table for a supported tag, or null when the tag is not supported. */
    public static Map<String, String> load(String tag) {
        String[] pairs = pairs(tag);
        if (pairs == null) return null;
        Map<String, String> map = new HashMap<>(pairs.length);
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            map.put(pairs[i], pairs[i + 1]);
        }
        return map;
    }

    /** Canonical supported tag for a user supplied tag such as "pt_br", "PT-br" or "zh-Hans"; null if none. */
    public static String canonical(String requested) {
        if (requested == null) return null;
        return match(Locale.forLanguageTag(requested.trim().replace('_', '-')));
    }

    /** Best supported tag for a locale, or null (= keep the original English text). */
    public static String match(Locale locale) {
        if (locale == null) return null;
        String lang = locale.getLanguage();
        if ("zh".equals(lang)) {
            String script = locale.getScript();
            String country = locale.getCountry();
            boolean simplified = "Hans".equals(script)
                    || (script.isEmpty() && ("CN".equals(country) || "SG".equals(country) || country.isEmpty()));
            return simplified ? "zh-CN" : null; // Traditional Chinese is not bundled
        }
        if ("pt".equals(lang)) return "pt-BR"; // also used for pt-PT: same terms, only spelling differs
        for (String tag : TAGS) {
            if (tag.equals(lang)) return tag;
        }
        return null;
    }
}
