package app.template.extension.learnwords;

import java.util.Locale;

/**
 * Pure text helpers (no Android classes): splitting the text before the cursor into
 * head / word / trailing separators, and normalising words for Arabic and Latin.
 */
final class WordText {
    static final int MAX_WORD_LETTERS = 32;
    static final int MIN_WORD_LETTERS = 2;

    private WordText() {
    }

    /** Letters, combining marks (Arabic tashkeel) and apostrophes belong to a word. */
    static boolean isWordChar(int cp) {
        if (Character.isLetter(cp)) {
            return true;
        }
        int type = Character.getType(cp);
        if (type == Character.NON_SPACING_MARK
                || type == Character.COMBINING_SPACING_MARK
                || type == Character.ENCLOSING_MARK) {
            return true;
        }
        return cp == '\'' || cp == 0x2019;
    }

    private static boolean isTokenChar(int cp) {
        return isWordChar(cp) || Character.isDigit(cp);
    }

    /** True when the text starts with a separator (space, punctuation), i.e. not with a word character. */
    static boolean startsWithSeparator(String s) {
        return s != null && !s.isEmpty() && !isTokenChar(s.codePointAt(0));
    }

    static final class Tail {
        final String head;
        final String token;
        final String seps;

        Tail(String head, String token, String seps) {
            this.head = head;
            this.token = token;
            this.seps = seps;
        }
    }

    /** text = head + token + seps, where seps are the trailing non-token characters. */
    static Tail splitTail(CharSequence text) {
        String s = text == null ? "" : text.toString();
        int i = s.length();
        while (i > 0) {
            int cp = s.codePointBefore(i);
            if (isTokenChar(cp)) {
                break;
            }
            i -= Character.charCount(cp);
        }
        int sepStart = i;
        while (i > 0) {
            int cp = s.codePointBefore(i);
            if (!isTokenChar(cp)) {
                break;
            }
            i -= Character.charCount(cp);
        }
        return new Tail(s.substring(0, i), s.substring(i, sepStart), s.substring(sepStart));
    }

    private static boolean hasDigit(String s) {
        for (int i = 0; i < s.length(); ) {
            int cp = s.codePointAt(i);
            if (Character.isDigit(cp)) {
                return true;
            }
            i += Character.charCount(cp);
        }
        return false;
    }

    static int letterCount(String s) {
        int n = 0;
        for (int i = 0; i < s.length(); ) {
            int cp = s.codePointAt(i);
            if (Character.isLetter(cp)) {
                n++;
            }
            i += Character.charCount(cp);
        }
        return n;
    }

    private static String trimApostrophes(String s) {
        int start = 0;
        int end = s.length();
        while (start < end && (s.charAt(start) == '\'' || s.charAt(start) == 0x2019)) {
            start++;
        }
        while (end > start && (s.charAt(end - 1) == '\'' || s.charAt(end - 1) == 0x2019)) {
            end--;
        }
        return s.substring(start, end);
    }

    /** The word being typed right before the cursor (no separator after it), or null. */
    static String currentPrefix(CharSequence beforeCursor) {
        Tail tail = splitTail(beforeCursor);
        if (!tail.seps.isEmpty() || tail.token.isEmpty() || hasDigit(tail.token)) {
            return null;
        }
        int start = 0;
        while (start < tail.token.length()
                && (tail.token.charAt(start) == '\'' || tail.token.charAt(start) == 0x2019)) {
            start++;
        }
        String prefix = tail.token.substring(start);
        return prefix.isEmpty() ? null : prefix;
    }

    /** The form to remember for a finished word, or null when it should not be learned. */
    static String learnable(String token) {
        String word = trimApostrophes(token);
        if (word.isEmpty() || hasDigit(word)) {
            return null;
        }
        int letters = letterCount(word);
        if (letters < MIN_WORD_LETTERS || letters > MAX_WORD_LETTERS) {
            return null;
        }
        return displayForm(word);
    }

    static boolean hasArabic(String s) {
        for (int i = 0; i < s.length(); ) {
            int cp = s.codePointAt(i);
            if (isArabicLetter(cp)) {
                return true;
            }
            i += Character.charCount(cp);
        }
        return false;
    }

    private static boolean isArabicLetter(int cp) {
        if (!Character.isLetter(cp)) {
            return false;
        }
        Character.UnicodeBlock block = Character.UnicodeBlock.of(cp);
        return block == Character.UnicodeBlock.ARABIC
                || block == Character.UnicodeBlock.ARABIC_SUPPLEMENT
                || block == Character.UnicodeBlock.ARABIC_EXTENDED_A
                || block == Character.UnicodeBlock.ARABIC_PRESENTATION_FORMS_A
                || block == Character.UnicodeBlock.ARABIC_PRESENTATION_FORMS_B;
    }

    static boolean hasInternalUppercase(String s) {
        boolean first = true;
        for (int i = 0; i < s.length(); ) {
            int cp = s.codePointAt(i);
            if (!first && Character.isUpperCase(cp)) {
                return true;
            }
            first = false;
            i += Character.charCount(cp);
        }
        return false;
    }

    /** Arabic: as typed (minus tatweel). Latin: lower case, unless it has inner capitals (iPhone, NASA). */
    static String displayForm(String word) {
        if (hasArabic(word)) {
            StringBuilder sb = new StringBuilder(word.length());
            for (int i = 0; i < word.length(); ) {
                int cp = word.codePointAt(i);
                if (cp != 0x0640) {
                    sb.appendCodePoint(cp);
                }
                i += Character.charCount(cp);
            }
            return sb.toString();
        }
        return hasInternalUppercase(word) ? word : word.toLowerCase(Locale.ROOT);
    }

    /**
     * Matching key: drops tashkeel and tatweel, unifies alef forms, alef maqsura / yeh and
     * teh marbuta / heh, Persian yeh / kaf, and lower-cases Latin. Used for prefix lookup.
     */
    static String key(String word) {
        StringBuilder sb = new StringBuilder(word.length());
        for (int i = 0; i < word.length(); ) {
            int cp = word.codePointAt(i);
            i += Character.charCount(cp);
            int type = Character.getType(cp);
            if (type == Character.NON_SPACING_MARK || type == Character.ENCLOSING_MARK
                    || type == Character.COMBINING_SPACING_MARK || cp == 0x0640) {
                continue;
            }
            switch (cp) {
                case 0x0622: // آ
                case 0x0623: // أ
                case 0x0625: // إ
                case 0x0671: // ٱ
                    cp = 0x0627; // ا
                    break;
                case 0x0649: // ى
                case 0x06CC: // ی
                    cp = 0x064A; // ي
                    break;
                case 0x0629: // ة
                    cp = 0x0647; // ه
                    break;
                case 0x06A9: // ک
                    cp = 0x0643; // ك
                    break;
                case 0x2019:
                    cp = '\'';
                    break;
                default:
                    cp = Character.toLowerCase(cp);
                    break;
            }
            sb.appendCodePoint(cp);
        }
        return sb.toString();
    }

    /** Capital first letter of what was typed carries over to the suggestion. */
    static String applyCase(String typedPrefix, String display) {
        if (typedPrefix.isEmpty() || display.isEmpty()) {
            return display;
        }
        int typedFirst = typedPrefix.codePointAt(0);
        int displayFirst = display.codePointAt(0);
        if (Character.isUpperCase(typedFirst) && Character.isLowerCase(displayFirst)
                && !hasInternalUppercase(display)) {
            int len = Character.charCount(displayFirst);
            return new String(Character.toChars(Character.toUpperCase(displayFirst)))
                    + display.substring(len);
        }
        return display;
    }
}
