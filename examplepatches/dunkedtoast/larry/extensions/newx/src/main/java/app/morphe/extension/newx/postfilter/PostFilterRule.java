package app.morphe.extension.newx.postfilter;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import androidx.annotation.Nullable;

/** A literal phrase, or a regular expression when the phrase is written as {@code /pattern/}. */
public final class PostFilterRule {
    private final String id;
    private final String phrase;
    private final String normalizedPhrase;
    private final boolean matchContent;
    private final boolean matchUsernames;
    private final boolean enabled;
    @Nullable private final Pattern pattern;

    public PostFilterRule(
            String id,
            String phrase,
            boolean matchContent,
            boolean matchUsernames,
            boolean enabled
    ) {
        this.id = Objects.requireNonNull(id);
        this.phrase = Objects.requireNonNull(phrase);
        // Lowercasing a regular expression would turn "S" classes into "s" ones.
        this.normalizedPhrase = isRegex() ? phrase : normalize(phrase);
        this.pattern = isRegex() ? compile(phrase) : null;
        this.matchContent = matchContent;
        this.matchUsernames = matchUsernames;
        this.enabled = enabled;
    }

    public String getId() {
        return id;
    }

    public boolean isRegex() {
        return phrase.length() > 2 && phrase.startsWith("/") && phrase.endsWith("/");
    }

    /** The compiled expression, or null for literal phrases and expressions that do not compile. */
    @Nullable
    Pattern getPattern() {
        return pattern;
    }

    boolean hasInvalidRegex() {
        return isRegex() && pattern == null;
    }

    @Nullable
    private static Pattern compile(String phrase) {
        try {
            return Pattern.compile(
                    phrase.substring(1, phrase.length() - 1),
                    Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE | Pattern.MULTILINE
            );
        } catch (PatternSyntaxException exception) {
            return null;
        }
    }

    public String getPhrase() {
        return phrase;
    }

    public String getNormalizedPhrase() {
        return normalizedPhrase;
    }

    public boolean matchesContent() {
        return matchContent;
    }

    public boolean matchesUsernames() {
        return matchUsernames;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public PostFilterRule withEnabled(boolean newEnabled) {
        return new PostFilterRule(id, phrase, matchContent, matchUsernames, newEnabled);
    }

    static String normalize(String value) {
        if (value == null) return "";
        // NFKC is the identity on pure-ASCII input, so skip the Normalizer there.
        if (isAscii(value)) return value.trim().toLowerCase(Locale.ROOT);
        return Normalizer.normalize(value, Normalizer.Form.NFKC)
                .trim()
                .toLowerCase(Locale.ROOT);
    }

    private static boolean isAscii(String value) {
        for (int index = 0; index < value.length(); index++) {
            if (value.charAt(index) > 127) return false;
        }
        return true;
    }
}
