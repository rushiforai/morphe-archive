package app.pvlang.extension.primevideo;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Matches language names from the detail page (e.g. "Polski", "English [Audio Description]",
 * "Deutsch (Deutschland)") against a language code ("pl").
 * <p>
 * The name format has not been confirmed live – hence the lenient comparison
 * (native name, English name, name in the device language, and the bare code / BCP-47 tag).
 */
final class LanguageMatcher {

    private LanguageMatcher() {
    }

    static boolean containsLanguage(Collection<?> names, String languageCode, boolean skipAudioDescription) {
        Set<String> candidates = candidates(languageCode);
        for (Object name : names) {
            if (name == null) continue;
            String raw = name.toString();
            if (skipAudioDescription && isAudioDescription(raw)) continue;
            if (matches(normalize(raw), languageCode.toLowerCase(Locale.ROOT), candidates)) {
                return true;
            }
        }
        return false;
    }

    static boolean matches(String normalized, String code, Set<String> candidates) {
        if (normalized.isEmpty()) return false;
        // Code or tag: "pl", "pl-PL", "pl_pl".
        if (normalized.equals(code) || normalized.startsWith(code + "-") || normalized.startsWith(code + "_")) {
            return true;
        }
        for (String candidate : candidates) {
            if (normalized.equals(candidate) || normalized.startsWith(candidate + " ")) {
                return true;
            }
        }
        return false;
    }

    /** Lowercase, without suffixes in brackets or after a comma ("polski [lektor]" -> "polski"). */
    static String normalize(String name) {
        String s = name.toLowerCase(Locale.ROOT);
        int cut = s.length();
        for (char c : new char[]{'[', '(', ','}) {
            int i = s.indexOf(c);
            if (i >= 0 && i < cut) cut = i;
        }
        return s.substring(0, cut).trim();
    }

    static boolean isAudioDescription(String name) {
        String s = name.toLowerCase(Locale.ROOT);
        return s.contains("audio description")
                || s.contains("audiodeskrypcja")
                || s.contains("audiodescri")
                || s.contains("audiodeskri")
                || s.contains("[ad]");
    }

    static Set<String> candidates(String languageCode) {
        Set<String> result = new LinkedHashSet<>();
        Locale language = new Locale(languageCode);
        add(result, language.getDisplayLanguage(language));
        add(result, language.getDisplayLanguage(Locale.ENGLISH));
        add(result, language.getDisplayLanguage(Locale.getDefault()));
        return result;
    }

    private static void add(Set<String> set, String value) {
        if (value != null && !value.isEmpty()) {
            set.add(value.toLowerCase(Locale.ROOT));
        }
    }
}
