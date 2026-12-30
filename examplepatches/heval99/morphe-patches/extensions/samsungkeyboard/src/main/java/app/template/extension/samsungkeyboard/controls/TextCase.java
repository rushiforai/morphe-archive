package app.template.extension.samsungkeyboard.controls;

import java.util.Locale;

/** "Change case" of the text editing buttons: small letters, then Capitals At Each Word, then ALL CAPITALS, and around again. */
final class TextCase {
    /** The next form of [text] in the rules of [locale]; mixed letters become small ones first. Null when nothing changes. */
    static String next(String text, Locale locale) {
        String lower = text.toLowerCase(locale), title = title(lower, locale), upper = text.toUpperCase(locale);
        String next;
        if (text.equals(lower)) next = text.equals(title) ? upper : title;
        else if (text.equals(upper)) next = lower;
        else next = text.equals(title) ? upper : lower;
        return next.equals(text) ? null : next;
    }

    /** [lower] with a capital at the start of each word. An apostrophe, an accent or a digit does not end a word. */
    private static String title(String lower, Locale locale) {
        StringBuilder title = new StringBuilder(lower.length());
        boolean inWord = false;
        for (int i = 0, point; i < lower.length(); i += Character.charCount(point)) {
            point = lower.codePointAt(i);
            boolean letter = Character.isLetterOrDigit(point);
            title.appendCodePoint(letter && !inWord ? capital(point, locale) : point);
            inWord = letter || inWord && joins(point);
        }
        return title.toString();
    }

    private static int capital(int point, Locale locale) {
        // Turkish and Azerbaijani: the dot of the i stays.
        if (point == 'i' && (locale.getLanguage().equals("tr") || locale.getLanguage().equals("az"))) return 'İ';
        return Character.toTitleCase(point);
    }

    private static boolean joins(int point) {
        int type = Character.getType(point);
        return point == '\'' || point == '’' || type == Character.NON_SPACING_MARK || type == Character.COMBINING_SPACING_MARK
                || type == Character.ENCLOSING_MARK;
    }

    private TextCase() { }
}
