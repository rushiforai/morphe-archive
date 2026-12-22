package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ActivityFilters.str;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * "Contains" choices of the name pickers. One is kept among the chosen names as {@code *part*}, which no community,
 * author or site can be called, so exact names and parts mix freely and every filter stores just one set.
 */
final class NamePart {
    private static final String MARK = "*";

    private NamePart() {}

    /** Pure: the choice for what is written in a picker's search field, or null when no name could hold it. */
    static String of(String raw) {
        String part = plain(raw).toLowerCase(Locale.ROOT);
        return part.matches("[a-z0-9_.-]{2,30}") ? MARK + part + MARK : null;
    }

    /** What was written, without the r/ or u/ people put in front of a name. */
    static String plain(String raw) { return raw.trim().replaceFirst("(?i)^/?[ru]/\\s*", ""); }

    static boolean is(String choice) { return choice != null && choice.startsWith(MARK); }

    static boolean any(Collection<String> choices) {
        for (String choice : choices) if (is(choice)) return true;
        return false;
    }

    /** Pure: whether the choices take in this name, by itself or by a part of it. */
    static boolean covers(Set<String> choices, String name) {
        if (choices.contains(name)) return true;
        String lower = null;
        for (String choice : choices) {
            if (!is(choice)) continue;
            if (lower == null) lower = name.toLowerCase(Locale.ROOT);
            if (lower.contains(choice.substring(1, choice.length() - 1))) return true;
        }
        return false;
    }

    static String quoted(String choice) { return "\u201c" + choice.substring(1, choice.length() - 1) + "\u201d"; }

    static String label(String choice) {
        return String.format(Locale.getDefault(), str("filter_contains", "Contains %s"), quoted(choice));
    }

    /** "3 subreddits", or "3 selected" when some of them are parts, which stand for any number of names. */
    static String count(List<String> choices, String key, String fallback) {
        return String.format(Locale.getDefault(), any(choices) ? str("filter_n_selected", "%d selected")
                : str(key, fallback), choices.size());
    }
}
