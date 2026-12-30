package app.template.extension.guardian;

import java.text.Normalizer;
import java.util.regex.Pattern;

/** Finds any of a list of words or phrases in a text: whole words only, capitals ignored. The words are prepared once. */
final class WordMatcher {
    /** What makes a word longer: a letter, an accent on one, or a digit. */
    private static final String IN_WORD = "[\\p{L}\\p{M}\\p{N}]";
    private static final Pattern SEPARATOR = Pattern.compile("[,;\\r\\n]+");
    private static final Pattern SPACE = Pattern.compile("[\\s\\p{Z}]+");
    /** A trail text holds a little HTML: a tag or an entity is not a word. */
    private static final Pattern MARKUP = Pattern.compile("<[^<>]*>|&#?[A-Za-z0-9]+;");

    /** Null when there is no word to look for. */
    private final Pattern words;

    /** @param list words or phrases separated by commas, semicolons or line breaks */
    WordMatcher(String list) {
        StringBuilder any = new StringBuilder();
        for (String entry : SEPARATOR.split(normal(list))) {
            String word = SPACE.matcher(entry).replaceAll(" ").trim();
            if (!hasLetterOrDigit(word)) continue;
            if (any.length() > 0) any.append('|');
            String[] parts = word.split(" ");
            for (int i = 0; i < parts.length; i++) {
                if (i > 0) any.append(SPACE.pattern());
                any.append(Pattern.quote(parts[i]));
            }
        }
        words = any.length() == 0 ? null : Pattern.compile(
                "(?<!" + IN_WORD + ")(?:" + any + ")(?!" + IN_WORD + ")", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    }

    boolean isEmpty() {
        return words == null;
    }

    boolean matches(String text) {
        if (words == null || text == null || text.isEmpty()) return false;
        if (text.indexOf('<') >= 0 || text.indexOf('&') >= 0) text = MARKUP.matcher(text).replaceAll(" ");
        return words.matcher(normal(text)).find();
    }

    /** One spelling for a letter with an accent, and one apostrophe. */
    private static String normal(String text) {
        if (text == null) return "";
        return Normalizer.normalize(text, Normalizer.Form.NFC).replace('\u2019', '\'').replace('\u2018', '\'');
    }

    private static boolean hasLetterOrDigit(String word) {
        for (int i = 0; i < word.length(); i += Character.charCount(word.codePointAt(i))) {
            if (Character.isLetterOrDigit(word.codePointAt(i))) return true;
        }
        return false;
    }
}
