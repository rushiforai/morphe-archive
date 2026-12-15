/*
 * Precision-guarded spoken formatting & inline edit commands for Rambler Bangla.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package com.akshaykadam.pixelboard.extension.rambler;

import java.util.HashSet;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Opt-in, precision-guarded spoken formatting and inline edit commands (new paragraph/line, delete last word). */
public final class GboardRamblerSpokenCommands {
    private static final String L_BOUND = "(?:^|(?<=[\\s,;:.!?\\-\\u2014\\u0964]))";
    private static final String R_BOUND = "(?=$|[\\s.!?,;:\\u0964])";

    private static final Pattern EN_NEW_PARAGRAPH = Pattern.compile("(?i)" + L_BOUND + "(?:new|next)[ \\t]+paragraph" + R_BOUND);
    private static final Pattern BN_NEW_PARAGRAPH = Pattern.compile(L_BOUND + "(?:নতুন[ \\t]+প্যারাগ্রাফ|নেক্সট[ \\t]+প্যারাগ্রাফ|নিউ[ \\t]+প্যারাগ্রাফ|নতুন[ \\t]+অনুচ্ছেদ)" + R_BOUND);
    private static final Pattern EN_NEW_LINE = Pattern.compile("(?i)" + L_BOUND + "(?:new|next)[ \\t]+line" + R_BOUND);
    private static final Pattern BN_NEW_LINE = Pattern.compile(L_BOUND + "(?:নতুন[ \\t]+লাইন|নেক্সট[ \\t]+লাইন|নিউ[ \\t]+লাইন)" + R_BOUND);
    private static final Pattern EN_DELETE_LAST_WORD = Pattern.compile("(?i)" + L_BOUND + "delete[ \\t]+last[ \\t]+word" + R_BOUND);
    private static final Pattern BN_DELETE_LAST_WORD = Pattern.compile(L_BOUND + "(?:শেষ[ \\t]+শব্দ(?:টা)?[ \\t]+মুছো|আগের[ \\t]+শব্দ(?:টা)?[ \\t]+মুছো|ডিলিট[ \\t]+লাস্ট[ \\t]+ওয়ার্ড)" + R_BOUND);

    private static final HashSet<String> EN_PROSE_DETERMINERS = GboardRamblerPayloadCodec.stringSet(
            "a", "an", "the", "this", "that", "my", "your", "his", "her", "our", "their",
            "one", "each", "every", "another", "first", "second", "third", "last", "same",
            "add", "write", "read", "start", "insert", "in", "on", "of", "for", "with", "into");
    private static final HashSet<String> EN_PROSE_FOLLOWERS = GboardRamblerPayloadCodec.stringSet(
            "has", "is", "was", "will", "shows", "contains", "needs", "starts",
            "ends", "says", "gives", "takes", "means");
    private static final HashSet<String> BN_PROSE_DETERMINERS = GboardRamblerPayloadCodec.stringSet(
            "একটা", "একটি", "এই", "ওই", "সেই", "কোনো", "কোন", "আমার", "তোমার",
            "তার", "আমাদের", "প্রতিটি", "প্রথম", "দ্বিতীয়", "তৃতীয়", "শেষের", "আরেকটা");
    private static final HashSet<String> BN_PROSE_FOLLOWERS = GboardRamblerPayloadCodec.stringSet(
            "লিখছি", "লিখব", "লিখবো", "লিখেছি", "লিখো", "লিখতে", "পড়ছি", "পড়ো", "পড়ব",
            "দেখছি", "দেখো", "বানাচ্ছি", "আসছে", "হয়েছে", "হবে", "ভালো", "খারাপ",
            "সুন্দর", "যোগ", "শুরু", "শেষ", "দরকার", "আছে", "নেই");

    private GboardRamblerSpokenCommands() {}

    public static String apply(String text) { return apply(text, true, true); }
    public static String apply(String text, boolean banglaAliasesEnabled) { return apply(text, banglaAliasesEnabled, true); }

    public static String apply(String text, boolean banglaAliasesEnabled, boolean allowLineBreaks) {
        if (text == null || text.isEmpty()) return text;
        String out = text;

        if (containsIgnoreCase(out, "delete")
                || (banglaAliasesEnabled && (out.contains("মুছো") || out.contains("ডিলিট")))) {
            out = applyDeleteLastWord(out, banglaAliasesEnabled);
        }
        if (!allowLineBreaks) return out;

        if (containsIgnoreCase(out, "paragraph")) out = applyBreakCommand(out, EN_NEW_PARAGRAPH, "\n\n", false);
        if (banglaAliasesEnabled && (out.contains("প্যারাগ্রাফ") || out.contains("অনুচ্ছেদ"))) {
            out = applyBreakCommand(out, BN_NEW_PARAGRAPH, "\n\n", true);
        }
        if (containsIgnoreCase(out, "line")) out = applyBreakCommand(out, EN_NEW_LINE, "\n", false);
        if (banglaAliasesEnabled && out.contains("লাইন")) out = applyBreakCommand(out, BN_NEW_LINE, "\n", true);
        return out;
    }

    private static String applyBreakCommand(String text, Pattern pattern, String replacement, boolean isBangla) {
        Matcher m = pattern.matcher(text);
        StringBuilder sb = null;
        int lastCopied = 0;
        while (m.find()) {
            int start = m.start(), end = m.end();
            if (isProseMention(text, start, end, isBangla)) continue;
            int leftCut = start;
            while (leftCut > lastCopied && isHorizontalSpace(text.charAt(leftCut - 1))) leftCut--;
            if (leftCut > lastCopied && isSoftSeparator(text.charAt(leftCut - 1))) {
                leftCut--;
                while (leftCut > lastCopied && isHorizontalSpace(text.charAt(leftCut - 1))) leftCut--;
            }
            int rightCut = end;
            if (rightCut < text.length() && isCommandTrailingPunct(text.charAt(rightCut))) rightCut++;
            while (rightCut < text.length() && isHorizontalSpace(text.charAt(rightCut))) rightCut++;
            if (sb == null) sb = new StringBuilder(text.length());
            sb.append(text, lastCopied, leftCut).append(replacement);
            lastCopied = rightCut;
        }
        return sb == null ? text : sb.append(text, lastCopied, text.length()).toString();
    }

    private static String applyDeleteLastWord(String text, boolean banglaAliasesEnabled) {
        String current = text;
        for (int guard = 0; guard < 16; guard++) {
            int cmdStart = -1, cmdEnd = -1;
            if (containsIgnoreCase(current, "delete")) {
                Matcher en = EN_DELETE_LAST_WORD.matcher(current);
                if (en.find()) { cmdStart = en.start(); cmdEnd = en.end(); }
            }
            if (banglaAliasesEnabled && (current.contains("মুছো") || current.contains("ডিলিট"))) {
                Matcher bn = BN_DELETE_LAST_WORD.matcher(current);
                if (bn.find() && (cmdStart < 0 || bn.start() < cmdStart)) { cmdStart = bn.start(); cmdEnd = bn.end(); }
            }
            if (cmdStart < 0) break;

            char trailingSentPunct = 0;
            int afterCmd = cmdEnd;
            if (afterCmd < current.length()
                    && (current.charAt(afterCmd) == '.' || current.charAt(afterCmd) == '\u0964')) {
                trailingSentPunct = current.charAt(afterCmd++);
            }
            int cut = cmdStart;
            while (cut > 0 && (isHorizontalSpace(current.charAt(cut - 1)) || isSoftSeparator(current.charAt(cut - 1)))) {
                cut--;
            }
            if (cut >= 2 && isSentenceEndPunct(current.charAt(cut - 1)) && isWordChar(current.charAt(cut - 2))) cut--;
            while (cut > 0 && isWordChar(current.charAt(cut - 1))) cut--;
            while (cut > 0 && isHorizontalSpace(current.charAt(cut - 1))) cut--;

            int tailStart = afterCmd;
            while (tailStart < current.length() && isHorizontalSpace(current.charAt(tailStart))) tailStart++;

            String prefix = current.substring(0, cut), tail = current.substring(tailStart);
            StringBuilder rebuilt = new StringBuilder(prefix.length() + tail.length() + 4).append(prefix);
            if (trailingSentPunct != 0 && !prefix.isEmpty() && isWordChar(prefix.charAt(prefix.length() - 1))
                    && (tail.isEmpty() || !isClosingOrPunct(tail.charAt(0)))) {
                rebuilt.append(trailingSentPunct);
            }
            if (!tail.isEmpty()) {
                if (rebuilt.length() > 0 && !isWhitespaceChar(rebuilt.charAt(rebuilt.length() - 1))
                        && !isClosingOrPunct(tail.charAt(0))) {
                    rebuilt.append(' ');
                }
                rebuilt.append(tail);
            }
            current = rebuilt.toString();
        }
        return current;
    }

    private static boolean isProseMention(String text, int start, int end, boolean isBangla) {
        int p = start;
        while (p > 0 && isHorizontalSpace(text.charAt(p - 1))) p--;
        boolean precededBySoftSep = p > 0 && isSoftSeparator(text.charAt(p - 1));
        if (p > 0 && isWordChar(text.charAt(p - 1))) {
            int wEnd = p;
            while (p > 0 && isWordChar(text.charAt(p - 1))) p--;
            String prevWord = text.substring(p, wEnd);
            if (isBangla ? BN_PROSE_DETERMINERS.contains(prevWord)
                    : EN_PROSE_DETERMINERS.contains(prevWord.toLowerCase(Locale.US))) return true;
        }
        int q = end;
        while (q < text.length() && isHorizontalSpace(text.charAt(q))) q++;
        if (q < text.length() && isWordChar(text.charAt(q))) {
            int wStart = q;
            while (q < text.length() && isWordChar(text.charAt(q))) q++;
            String nextWord = text.substring(wStart, q);
            if (isBangla) {
                if (BN_PROSE_FOLLOWERS.contains(nextWord) && !(precededBySoftSep && "ভালো".equals(nextWord))) return true;
            } else if (EN_PROSE_FOLLOWERS.contains(nextWord.toLowerCase(Locale.US))) {
                return true;
            }
        }
        return false;
    }

    private static boolean isSentenceEndPunct(char c) { return c == '.' || c == '\u0964' || c == '?' || c == '!'; }
    private static boolean isHorizontalSpace(char c) { return c == ' ' || c == '\t'; }
    private static boolean isWhitespaceChar(char c) { return c == ' ' || c == '\t' || c == '\n' || c == '\r'; }
    private static boolean isSoftSeparator(char c) { return c == ',' || c == ';' || c == ':' || c == '-' || c == '\u2014' || c == '\uFF0C'; }
    private static boolean isCommandTrailingPunct(char c) { return c == '.' || c == '\u0964' || c == ',' || c == ';'; }
    private static boolean isClosingOrPunct(char c) {
        return c == '.' || c == ',' || c == ';' || c == ':' || c == '?' || c == '!'
                || c == '\u0964' || c == ')' || c == ']' || c == '"' || c == '\u201d';
    }

    private static boolean isWordChar(char c) {
        return Character.isLetterOrDigit(c)
                || (GboardRamblerPayloadCodec.isBengali(c) && c != '\u0964' && c != '\u0965' && c != '\u09f7')
                || c == '\u200c' || c == '\u200d' || c == '\'' || c == '\u2019';
    }

    private static boolean containsIgnoreCase(String haystack, String lowerNeedle) {
        int nLen = lowerNeedle.length();
        for (int i = 0, limit = haystack.length() - nLen; i <= limit; i++) {
            if (haystack.regionMatches(true, i, lowerNeedle, 0, nLen)) return true;
        }
        return false;
    }
}
