package app.template.extension.hevalcontrols;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Rules on the names of competitions (2026-12-24): the user's own words ({@link Feature#KIND_WORDS}) and the
 * women's, youth, reserve and friendly competitions a sports app does not mark with a field of its own. An app that has such a
 * field reads that first and asks here only for the rest. Plain text matching without patterns: the match lists ask
 * once per competition while they load.
 */
@SuppressWarnings("unused")
public final class NameRules {
    /** At most this many own words, each at most {@value #MAX_WORD} characters. */
    public static final int MAX_WORDS = 50, MAX_WORD = 60;

    /** Parts of words that only women's competitions carry, in the languages of the big leagues. */
    private static final String[] WOMEN_PARTS = {"women", "femin", "f\u00e9min", "femenin", "femminil", "frauen", "vrouwen",
            "kvinn", "kvinde", "damallsvenskan", "kad\u0131nlar"};
    private static final String[] WOMEN_WORDS = {"(w)", "ladies", "female", "girls", "damen", "damer", "naisten", "kobiet",
            "wsl", "nwsl", "wta", "wnba", "liga f"};
    private static final String[] YOUTH_PARTS = {"youth", "junior", "juvenil", "jugend", "giovanil"};
    private static final String[] YOUTH_WORDS = {"primavera", "academy"};
    /** Words that name an age when a number follows: U19, U-19, Under 19, Sub-20. */
    private static final String[] AGE_WORDS = {"u", "under", "sub"};
    private static final String[] RESERVE_PARTS = {"reserve", "reserva", "r\u00e9serve"};
    private static final String[] RESERVE_WORDS = {"premier league 2", "development league"};
    private static final String[] FRIENDLY_WORDS = {"friendly", "friendlies", "amistoso", "amistosos", "amichevole", "amichevoli",
            "testspiel", "testspiele", "freundschaftsspiel", "freundschaftsspiele", "amical", "amicaux"};

    private NameRules() { }

    /** Whether {@code name} holds one of the user's words in {@code featureId}, as a whole word. Never throws. */
    public static boolean matches(String featureId, String name) {
        try {
            Set<String> words = HevalSettings.getHidden(featureId);
            if (words.isEmpty() || name == null || name.isEmpty()) return false;
            String text = name.toLowerCase(Locale.ROOT);
            for (String word : words) if (hasWord(text, word.toLowerCase(Locale.ROOT))) return true;
        } catch (Throwable failure) {
            HevalSettings.reportFailure(featureId, failure);
        }
        return false;
    }

    public static boolean isWomen(String name) {
        return has(name, WOMEN_PARTS, WOMEN_WORDS);
    }

    public static boolean isYouth(String name) {
        return has(name, YOUTH_PARTS, YOUTH_WORDS) || name != null && hasAge(name.toLowerCase(Locale.ROOT));
    }

    /** A team of an age group ("Spain U19"). "Boca Juniors" is none, so for a team's name only the age counts. */
    public static boolean isAgeTeam(String name) {
        return name != null && hasAge(name.toLowerCase(Locale.ROOT));
    }

    public static boolean isReserve(String name) {
        return has(name, RESERVE_PARTS, RESERVE_WORDS);
    }

    /** Friendly games by name. A pre-season cup with a name of its own is not caught. */
    public static boolean isFriendly(String name) {
        return has(name, new String[0], FRIENDLY_WORDS);
    }

    private static boolean has(String name, String[] parts, String[] words) {
        if (name == null || name.isEmpty()) return false;
        String text = name.toLowerCase(Locale.ROOT);
        for (String part : parts) if (text.contains(part)) return true;
        for (String word : words) if (hasWord(text, word)) return true;
        return false;
    }

    /** {@link #hasWord} for an app's own rules. */
    public static boolean isWord(String lowerCaseText, String word) {
        return hasWord(lowerCaseText, word);
    }

    /** {@code word} in {@code text} (both lower case) with no letter or digit right before or after it. */
    static boolean hasWord(String text, String word) {
        if (word.isEmpty()) return false;
        for (int at = text.indexOf(word); at >= 0; at = text.indexOf(word, at + 1)) {
            int end = at + word.length();
            boolean startsClean = at == 0 || !Character.isLetterOrDigit(text.charAt(at - 1)) || !Character.isLetterOrDigit(word.charAt(0));
            boolean endsClean = end == text.length() || !Character.isLetterOrDigit(text.charAt(end))
                    || !Character.isLetterOrDigit(word.charAt(word.length() - 1));
            if (startsClean && endsClean) return true;
        }
        return false;
    }

    /** U12 to U23, written U19, U-19, U 19, Under 19 or Sub-20. */
    private static boolean hasAge(String text) {
        for (String word : AGE_WORDS) {
            for (int at = text.indexOf(word); at >= 0; at = text.indexOf(word, at + 1)) {
                if (at > 0 && Character.isLetterOrDigit(text.charAt(at - 1))) continue;
                int i = at + word.length();
                if (i < text.length() && (text.charAt(i) == '-' || text.charAt(i) == ' ')) i++;
                if (i + 2 > text.length() || !digit(text.charAt(i)) || !digit(text.charAt(i + 1))) continue;
                if (i + 2 < text.length() && digit(text.charAt(i + 2))) continue;
                int age = (text.charAt(i) - '0') * 10 + text.charAt(i + 1) - '0';
                if (age >= 12 && age <= 23) return true;
            }
        }
        return false;
    }

    private static boolean digit(char c) {
        return c >= '0' && c <= '9';
    }

    /** What the user typed, as the words to keep: split at commas and line breaks, each once, too long ones dropped. */
    public static List<String> words(String typed) {
        Set<String> words = new LinkedHashSet<>();
        Set<String> seen = new LinkedHashSet<>();
        for (String part : typed.split("[,\\r\\n]")) {
            String word = part.replace('\t', ' ').trim();
            if (word.isEmpty() || word.length() > MAX_WORD || words.size() >= MAX_WORDS) continue;
            if (seen.add(word.toLowerCase(Locale.ROOT))) words.add(word);
        }
        return new ArrayList<>(words);
    }
}
