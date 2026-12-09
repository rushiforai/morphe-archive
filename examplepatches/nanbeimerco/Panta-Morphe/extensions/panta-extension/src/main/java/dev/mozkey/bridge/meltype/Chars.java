// SPDX-License-Identifier: GPL-3.0-or-later
// Derived from Meltype (https://github.com/yksr-melt/Meltype)
// Copyright (C) 2026 Meltype Contributors
package dev.mozkey.bridge.meltype;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Character classification, kana utilities, and editor surrounding-text context rules
 * ported from Meltype's KanaChars, MentionChars, TextChars, and CompositionContext.
 */
public final class Chars {
    private static final int KATAKANA_OFFSET = 0x60;

    private static final Set<String> SENTENCE_OPENERS = new HashSet<>(Arrays.asList(
        "hey", "hi", "hello", "oh", "wow", "yeah", "yes", "well", "so", "hmm",
        "ah", "ooh", "oops", "thanks", "sorry", "please", "dear", "yay", "whoa", "nope", "yep"
    ));

    private static final Set<String> INTERJECTIONS = new HashSet<>(Arrays.asList(
        "oh", "wow", "yeah", "ooh", "oops", "whoa", "woah", "yay", "hmm", "hey"
    ));

    private static final Pattern CONTRACTION_OPENER =
        Pattern.compile("^[A-Za-z]+['\u2019][A-Za-z]{1,2}$");

    private Chars() {}

    // ---- ASCII helpers ----

    public static boolean isAsciiLetter(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z');
    }

    public static boolean isAsciiLower(char c) {
        return c >= 'a' && c <= 'z';
    }

    public static boolean isAsciiUpper(char c) {
        return c >= 'A' && c <= 'Z';
    }

    public static boolean isAsciiDigit(char c) {
        return c >= '0' && c <= '9';
    }

    public static boolean isAsciiLetterOrDigit(char c) {
        return isAsciiLetter(c) || isAsciiDigit(c);
    }

    public static boolean isAsciiHexDigit(char c) {
        return isAsciiDigit(c) || (c >= 'a' && c <= 'f') || (c >= 'A' && c <= 'F');
    }

    public static char toAsciiLower(char c) {
        return (c >= 'A' && c <= 'Z') ? (char) (c + 32) : c;
    }

    public static String toLowerAscii(String s) {
        return s.toLowerCase(Locale.ROOT);
    }

    public static boolean allAsciiLetters(String s) {
        if (s.isEmpty()) return false;
        for (int i = 0; i < s.length(); i++) {
            if (!isAsciiLetter(s.charAt(i))) return false;
        }
        return true;
    }

    public static boolean allAsciiLower(String s) {
        for (int i = 0; i < s.length(); i++) {
            if (!isAsciiLower(s.charAt(i))) return false;
        }
        return true;
    }

    public static boolean allAsciiUpper(String s) {
        for (int i = 0; i < s.length(); i++) {
            if (!isAsciiUpper(s.charAt(i))) return false;
        }
        return true;
    }

    public static boolean anyAsciiLetter(String s) {
        for (int i = 0; i < s.length(); i++) {
            if (isAsciiLetter(s.charAt(i))) return true;
        }
        return false;
    }

    public static boolean anyAsciiUpper(String s) {
        for (int i = 0; i < s.length(); i++) {
            if (isAsciiUpper(s.charAt(i))) return true;
        }
        return false;
    }

    public static boolean allAsciiDigits(String s) {
        if (s.isEmpty()) return false;
        for (int i = 0; i < s.length(); i++) {
            if (!isAsciiDigit(s.charAt(i))) return false;
        }
        return true;
    }

    // ---- KanaChars ----

    public static boolean isHiragana(char c) {
        return c >= '\u3041' && c <= '\u3096'; // ぁ..ゖ
    }

    public static boolean isHiraganaOrLongMark(char c) {
        return isHiragana(c) || c == '\u30fc'; // ー
    }

    public static boolean isKatakana(char c) {
        return c >= '\u30a1' && c <= '\u30f6'; // ァ..ヶ
    }

    public static boolean isKana(char c) {
        return isHiragana(c) || (c >= '\u30a1' && c <= '\u30fa') || c == '\u30fc';
    }

    public static boolean isSmallKana(char c) {
        switch (c) {
            case 'ぁ': case 'ぃ': case 'ぅ': case 'ぇ': case 'ぉ':
            case 'ゃ': case 'ゅ': case 'ょ': case 'ゎ':
            case 'ァ': case 'ィ': case 'ゥ': case 'ェ': case 'ォ':
            case 'ャ': case 'ュ': case 'ョ': case 'ヮ':
                return true;
            default:
                return false;
        }
    }

    public static boolean allHiragana(String s) {
        for (int i = 0; i < s.length(); i++) {
            if (!isHiragana(s.charAt(i))) return false;
        }
        return true;
    }

    public static boolean allHiraganaOrLongMark(String s) {
        for (int i = 0; i < s.length(); i++) {
            if (!isHiraganaOrLongMark(s.charAt(i))) return false;
        }
        return true;
    }

    public static String toKatakana(String text) {
        char[] out = text.toCharArray();
        for (int i = 0; i < out.length; i++) {
            if (isHiragana(out[i])) out[i] = (char) (out[i] + KATAKANA_OFFSET);
        }
        return new String(out);
    }

    // ---- MentionChars ----

    public static boolean isMentionNameChar(char c) {
        return isAsciiLetterOrDigit(c) || c == '_' || c == '-';
    }

    public static boolean mentionStartsAfter(int before) {
        return before < 0 || !isMentionNameChar((char) before);
    }

    // ---- TextChars & CompositionContext ----

    public static boolean isJapaneseText(String text) {
        if (text == null) return false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if ((c >= '\u3040' && c <= '\u30ff')
                || (c >= '\u3400' && c <= '\u4dbf')
                || (c >= '\u4e00' && c <= '\u9fff')) {
                return true;
            }
        }
        return false;
    }

    private static Boolean classify(char c) {
        if (isAsciiLetter(c)) return Boolean.TRUE;
        if (c >= '\u2000' && !Character.isWhitespace(c) && c != '\u3000') return Boolean.FALSE;
        return null;
    }

    public static Boolean languageOf(String text) {
        if (text == null || text.isEmpty()) return null;
        for (int i = text.length() - 1; i >= 0; i--) {
            char c = text.charAt(i);
            if (c == '\r' || c == '\n') return null;
            Boolean english = classify(c);
            if (english != null) return english;
            if (c >= 0x80 && !Character.isWhitespace(c) && c != '\u3000') return null;
        }
        return null;
    }

    public static Boolean languageOfStart(String text) {
        if (text == null || text.isEmpty()) return null;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\r' || c == '\n') return null;
            Boolean english = classify(c);
            if (english != null) return english;
            if (c >= 0x80 && !Character.isWhitespace(c) && c != '\u3000') return null;
        }
        return null;
    }

    public static Boolean languageBefore(String before) {
        if (before != null && !before.isEmpty()) {
            char last = before.charAt(before.length() - 1);
            if (last > ' ' && last < 0x7F) {
                int nl = Math.max(before.lastIndexOf('\n'), before.lastIndexOf('\r'));
                if (isJapaneseText(before.substring(nl + 1))) return null;
            }
        }
        return languageOf(before);
    }

    public static boolean isEnglishSentence(String text) {
        if (text == null || text.isEmpty() || text.charAt(text.length() - 1) != ' ') return false;
        int start = text.length();
        while (start > 0) {
            char prev = text.charAt(start - 1);
            if (prev >= 0x80 || prev == '\n' || prev == '\r') break;
            start--;
        }
        String tail = text.substring(start).trim();
        if (tail.isEmpty()) return false;
        String[] words = tail.split(" +");
        boolean lineStart = start == 0 || text.charAt(start - 1) == '\n' || text.charAt(start - 1) == '\r';
        if (lineStart && words.length == 1) {
            String first = trimTrailingPunct(words[0]).toLowerCase(Locale.ROOT);
            if (SENTENCE_OPENERS.contains(first)) return true;
            if (CONTRACTION_OPENER.matcher(words[0]).matches()) return true;
        }
        if (words.length == 1) {
            String inter = trimTrailingPunct(words[0]).toLowerCase(Locale.ROOT);
            if (INTERJECTIONS.contains(inter)) return true;
            return false;
        }
        for (String w : words) {
            boolean hasLetter = false;
            for (int i = 0; i < w.length(); i++) {
                char c = w.charAt(i);
                if (isAsciiLetter(c)) {
                    hasLetter = true;
                } else if (!isAsciiDigit(c) && c != ',' && c != '.' && c != '\'' && c != '-'
                    && c != '!' && c != '?' && c != ':' && c != ';') {
                    return false;
                }
            }
            if (!hasLetter) return false;
        }
        return true;
    }

    public static boolean isEnglishNameContext(String text) {
        if (!isEnglishSentence(text)) return false;
        String[] words = text.trim().split(" +");
        if (words.length == 0) return false;
        String last = words[words.length - 1].toLowerCase(Locale.ROOT);
        if ("called".equals(last) || "named".equals(last)) return true;
        if (words.length >= 2 && "is".equals(last)) {
            String prev = words[words.length - 2].toLowerCase(Locale.ROOT);
            return "name".equals(prev) || "surname".equals(prev) || "nickname".equals(prev);
        }
        return false;
    }

    private static String trimTrailingPunct(String s) {
        int end = s.length();
        while (end > 0) {
            char c = s.charAt(end - 1);
            if (c == ',' || c == '!' || c == '.') end--;
            else break;
        }
        return s.substring(0, end);
    }
}
