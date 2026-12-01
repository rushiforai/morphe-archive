package dev.zioyre.ramblercustomendpoint.text;

/**
 * Smart spacing for appended dictation: inserts a leading space after a word and a trailing space
 * before a following word, never around attaching punctuation, opening/closing delimiters, or
 * between CJK characters (which do not use spaces).
 */
public final class AppendSpacing {
    private AppendSpacing() {
    }

    public static String adjust(CharSequence before, CharSequence after, String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        boolean prepend = false;
        if (before != null && before.length() > 0) {
            char prev = before.charAt(before.length() - 1);
            char first = text.charAt(0);
            prepend = !Character.isWhitespace(prev)
                    && !isOpeningDelimiter(prev)
                    && !Character.isWhitespace(first)
                    && !isClosingOrAttachingPunctuation(first)
                    && !(isCjk(prev) && isCjk(first));
        }
        boolean append = false;
        if (after != null && after.length() > 0) {
            char last = text.charAt(text.length() - 1);
            char next = after.charAt(0);
            append = !Character.isWhitespace(last)
                    && !isOpeningDelimiter(last)
                    && !Character.isWhitespace(next)
                    && !isClosingOrAttachingPunctuation(next)
                    && !(isCjk(last) && isCjk(next));
        }
        if (!prepend && !append) {
            return text;
        }
        StringBuilder sb = new StringBuilder(text.length() + 2);
        if (prepend) {
            sb.append(' ');
        }
        sb.append(text);
        if (append) {
            sb.append(' ');
        }
        return sb.toString();
    }

    static boolean isOpeningDelimiter(char c) {
        return c == '(' || c == '[' || c == '{' || c == '"' || c == '\'' || c == '“' || c == '‘'
                || c == '«' || c == '¿' || c == '¡' || c == '/' || c == '@' || c == '#'
                || c == '（' || c == '「' || c == '『' || c == '【';
    }

    static boolean isClosingOrAttachingPunctuation(char c) {
        return c == '.' || c == ',' || c == '!' || c == '?' || c == ';' || c == ':' || c == ')'
                || c == ']' || c == '}' || c == '”' || c == '’' || c == '»' || c == '…'
                || c == '%' || c == '\'' || c == '"'
                || c == '。' || c == '，' || c == '！' || c == '？' || c == '；' || c == '：'
                || c == '）' || c == '」' || c == '』' || c == '】' || c == '、';
    }

    static boolean isCjk(char c) {
        Character.UnicodeBlock block = Character.UnicodeBlock.of(c);
        return block == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS
                || block == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS_EXTENSION_A
                || block == Character.UnicodeBlock.CJK_COMPATIBILITY_IDEOGRAPHS
                || block == Character.UnicodeBlock.CJK_SYMBOLS_AND_PUNCTUATION
                || block == Character.UnicodeBlock.HIRAGANA
                || block == Character.UnicodeBlock.KATAKANA
                || block == Character.UnicodeBlock.HANGUL_SYLLABLES
                || block == Character.UnicodeBlock.HALFWIDTH_AND_FULLWIDTH_FORMS
                || block == Character.UnicodeBlock.BOPOMOFO;
    }
}
