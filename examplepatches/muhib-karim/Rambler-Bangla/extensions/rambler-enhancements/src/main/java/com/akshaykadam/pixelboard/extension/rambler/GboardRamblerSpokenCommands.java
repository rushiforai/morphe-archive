/*
 * Precision-guarded spoken formatting & inline edit commands for Rambler Bangla.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package com.akshaykadam.pixelboard.extension.rambler;

import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Opt-in, precision-guarded spoken formatting and inline edit commands:
 * <ul>
 *   <li><b>New Paragraph ({@code "\n\n"}):</b> {@code new paragraph}, {@code next paragraph}, and
 *       (when Bangla aliases enabled) {@code নতুন প্যারাগ্রাফ}, {@code নেক্সট প্যারাগ্রাফ},
 *       {@code নিউ প্যারাগ্রাফ}, {@code নতুন অনুচ্ছেদ}.</li>
 *   <li><b>New Line ({@code "\n"}):</b> {@code new line}, {@code next line}, and (when Bangla
 *       aliases enabled) {@code নতুন লাইন}, {@code নেক্সট লাইন}, {@code নিউ লাইন}.</li>
 *   <li><b>Inline Delete Last Word:</b> {@code delete last word} and (when Bangla aliases enabled)
 *       {@code শেষ শব্দ মুছো}, {@code শেষ শব্দটা মুছো}, {@code আগের শব্দ মুছো} &mdash; removes
 *       the single word immediately preceding the command.</li>
 * </ul>
 *
 * <p>Strictly bounded and prose-guarded so everyday utterances (e.g. {@code "দাড়ি কাটতে যাবো"},
 * {@code "একটা নতুন লাইন লিখব"}, {@code "add a new line here"}) are NEVER falsely altered.</p>
 */
public final class GboardRamblerSpokenCommands {

    private static final Pattern EN_NEW_PARAGRAPH = Pattern.compile(
            "(?i)(?:^|(?<=[\\s,;:.!?\\-\\u2014\\u0964]))(?:new|next)\\s+paragraph(?=$|[\\s.!?,;:\\u0964])");

    private static final Pattern BN_NEW_PARAGRAPH = Pattern.compile(
            "(?:^|(?<=[\\s,;:.!?\\-\\u2014\\u0964]))(?:নতুন\\s+প্যারাগ্রাফ|নেক্সট\\s+প্যারাগ্রাফ|নিউ\\s+প্যারাগ্রাফ|নতুন\\s+অনুচ্ছেদ)(?=$|[\\s.!?,;:\\u0964])");

    private static final Pattern EN_NEW_LINE = Pattern.compile(
            "(?i)(?:^|(?<=[\\s,;:.!?\\-\\u2014\\u0964]))(?:new|next)\\s+line(?=$|[\\s.!?,;:\\u0964])");

    private static final Pattern BN_NEW_LINE = Pattern.compile(
            "(?:^|(?<=[\\s,;:.!?\\-\\u2014\\u0964]))(?:নতুন\\s+লাইন|নেক্সট\\s+লাইন|নিউ\\s+লাইন)(?=$|[\\s.!?,;:\\u0964])");

    private static final Pattern EN_DELETE_LAST_WORD = Pattern.compile(
            "(?i)(?:^|(?<=[\\s,;:.!?\\-\\u2014\\u0964]))delete\\s+last\\s+word(?=$|[\\s.!?,;:\\u0964])");

    private static final Pattern BN_DELETE_LAST_WORD = Pattern.compile(
            "(?:^|(?<=[\\s,;:.!?\\-\\u2014\\u0964]))(?:শেষ\\s+শব্দ(?:টা)?\\s+মুছো|আগের\\s+শব্দ(?:টা)?\\s+মুছো|ডিলিট\\s+লাস্ট\\s+ওয়ার্ড)(?=$|[\\s.!?,;:\\u0964])");

    private static final Set<String> EN_PROSE_DETERMINERS = buildSet(
            "a", "an", "the", "this", "that", "my", "your", "his", "her", "our", "their",
            "one", "each", "every", "another", "first", "second", "third", "last", "same",
            "add", "write", "read", "start", "insert", "in", "on", "of", "for", "with", "into");

    private static final Set<String> EN_PROSE_FOLLOWERS = buildSet(
            "has", "is", "was", "will", "shows", "contains", "needs", "starts",
            "ends", "says", "gives", "takes", "means");

    private static final Set<String> BN_PROSE_DETERMINERS = buildSet(
            "একটা", "একটি", "এই", "ওই", "সেই", "কোনো", "কোন", "আমার", "তোমার",
            "তার", "আমাদের", "প্রতিটি", "প্রথম", "দ্বিতীয়", "তৃতীয়", "শেষের", "আরেকটা");

    private static final Set<String> BN_PROSE_FOLLOWERS = buildSet(
            "লিখছি", "লিখব", "লিখবো", "লিখেছি", "লিখো", "লিখতে", "পড়ছি", "পড়ো", "পড়ব",
            "দেখছি", "দেখো", "বানাচ্ছি", "আসছে", "হয়েছে", "হবে", "ভালো", "খারাপ",
            "সুন্দর", "যোগ", "শুরু", "শেষ", "দরকার", "আছে", "নেই");

    private GboardRamblerSpokenCommands() {
    }

    /** Applies spoken formatting &amp; inline edit commands with Bangla aliases and line breaks enabled. */
    public static String apply(String text) {
        return apply(text, true, true);
    }

    /**
     * Applies precision-guarded spoken formatting and inline edit commands with line breaks enabled.
     *
     * @param text                 dictated text
     * @param banglaAliasesEnabled whether Bengali command phrases ({@code নতুন লাইন},
     *                             {@code নেক্সট লাইন}, {@code নতুন প্যারাগ্রাফ},
     *                             {@code শেষ শব্দ মুছো}) are active alongside English commands
     */
    public static String apply(String text, boolean banglaAliasesEnabled) {
        return apply(text, banglaAliasesEnabled, true);
    }

    /**
     * Applies precision-guarded spoken formatting and inline edit commands.
     *
     * @param text                 dictated text
     * @param banglaAliasesEnabled whether Bengali command phrases ({@code নতুন লাইন},
     *                             {@code নেক্সট লাইন}, {@code নতুন প্যারাগ্রাফ},
     *                             {@code শেষ শব্দ মুছো}) are active alongside English commands
     * @param allowLineBreaks      whether {@code new line} / {@code new paragraph} breaks are
     *                             permitted (pass {@code false} for search bars / single-line inputs;
     *                             inline {@code delete last word} remains active)
     */
    public static String apply(String text, boolean banglaAliasesEnabled, boolean allowLineBreaks) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        String out = text;

        // 1. Inline "delete last word" / "শেষ শব্দ মুছো" first in natural left-to-right document order
        //    so deleted words never affect layout and mixed EN+BN delete commands never interfere.
        boolean hasEnDel = containsIgnoreCase(out, "delete");
        boolean hasBnDel = banglaAliasesEnabled && (out.contains("মুছো") || out.contains("ডিলিট"));
        if (hasEnDel || hasBnDel) {
            out = applyDeleteLastWord(out, banglaAliasesEnabled);
        }

        if (!allowLineBreaks) {
            return out;
        }

        // 2. New paragraph ("\n\n") before new line ("\n")
        if (containsIgnoreCase(out, "paragraph")) {
            out = applyBreakCommand(out, EN_NEW_PARAGRAPH, "\n\n", false);
        }
        if (banglaAliasesEnabled && (out.contains("প্যারাগ্রাফ") || out.contains("অনুচ্ছেদ"))) {
            out = applyBreakCommand(out, BN_NEW_PARAGRAPH, "\n\n", true);
        }

        // 3. New line ("\n")
        if (containsIgnoreCase(out, "line")) {
            out = applyBreakCommand(out, EN_NEW_LINE, "\n", false);
        }
        if (banglaAliasesEnabled && out.contains("লাইন")) {
            out = applyBreakCommand(out, BN_NEW_LINE, "\n", true);
        }

        return out;
    }

    private static String applyBreakCommand(
            String text, Pattern pattern, String replacement, boolean isBangla) {
        Matcher m = pattern.matcher(text);
        StringBuilder sb = null;
        int lastCopied = 0;
        while (m.find()) {
            int start = m.start();
            int end = m.end();
            if (isProseMention(text, start, end, isBangla)) {
                continue;
            }
            // Trim horizontal spaces and soft separators (",", ";", "-", "—") immediately before command,
            // while keeping genuine sentence-end punctuation (".", "।", "?", "!").
            int leftCut = start;
            while (leftCut > lastCopied && isHorizontalSpace(text.charAt(leftCut - 1))) {
                leftCut--;
            }
            if (leftCut > lastCopied && isSoftSeparator(text.charAt(leftCut - 1))) {
                leftCut--;
                while (leftCut > lastCopied && isHorizontalSpace(text.charAt(leftCut - 1))) {
                    leftCut--;
                }
            }

            // Consume optional command-attached trailing period/dari/comma and horizontal spaces after command
            int rightCut = end;
            if (rightCut < text.length() && isCommandTrailingPunct(text.charAt(rightCut))) {
                // Only consume trailing '.' / '।' / ',' if there wasn't already sentence punctuation before command
                // OR if it's a period/comma attached right to the spoken command phrase.
                rightCut++;
            }
            while (rightCut < text.length() && isHorizontalSpace(text.charAt(rightCut))) {
                rightCut++;
            }

            if (sb == null) {
                sb = new StringBuilder(text.length());
            }
            sb.append(text, lastCopied, leftCut);
            sb.append(replacement);
            lastCopied = rightCut;
        }
        if (sb == null) {
            return text;
        }
        sb.append(text, lastCopied, text.length());
        return sb.toString();
    }

    private static String applyDeleteLastWord(String text, boolean banglaAliasesEnabled) {
        String current = text;
        // Guard iteration count to avoid any pathological loop; scan EN + BN triggers left-to-right.
        for (int guard = 0; guard < 16; guard++) {
            int cmdStart = -1;
            int cmdEnd = -1;
            if (containsIgnoreCase(current, "delete")) {
                Matcher en = EN_DELETE_LAST_WORD.matcher(current);
                if (en.find()) {
                    cmdStart = en.start();
                    cmdEnd = en.end();
                }
            }
            if (banglaAliasesEnabled && (current.contains("মুছো") || current.contains("ডিলিট"))) {
                Matcher bn = BN_DELETE_LAST_WORD.matcher(current);
                if (bn.find() && (cmdStart < 0 || bn.start() < cmdStart)) {
                    cmdStart = bn.start();
                    cmdEnd = bn.end();
                }
            }
            if (cmdStart < 0) {
                break;
            }

            // Check optional trailing punctuation right after the command ("শেষ শব্দ মুছো।" -> preserve '.')
            char trailingSentPunct = 0;
            int afterCmd = cmdEnd;
            if (afterCmd < current.length()
                    && (current.charAt(afterCmd) == '.' || current.charAt(afterCmd) == '\u0964')) {
                trailingSentPunct = current.charAt(afterCmd);
                afterCmd++;
            }

            // Walk backwards from cmdStart skipping horizontal whitespace and soft separators (",", ";", ":")
            int cut = cmdStart;
            while (cut > 0 && (isHorizontalSpace(current.charAt(cut - 1))
                    || isSoftSeparator(current.charAt(cut - 1)))) {
                cut--;
            }
            // If ASR placed sentence-ending punctuation (., ।, ?, !) directly after a word
            // (e.g. "Hello world. Delete last word" or "আমি ভাত খাই। শেষ শব্দ মুছো"), step past it
            // so the preceding word is deleted cleanly.
            if (cut >= 2
                    && isSentenceEndPunct(current.charAt(cut - 1))
                    && isWordChar(current.charAt(cut - 2))) {
                cut--;
            }
            // Delete exactly ONE preceding word (and any punctuation directly glued to its end, e.g. comma)
            if (cut > 0 && isWordChar(current.charAt(cut - 1))) {
                while (cut > 0 && isWordChar(current.charAt(cut - 1))) {
                    cut--;
                }
            }
            // Trim horizontal spaces left behind right before the deleted word
            while (cut > 0 && isHorizontalSpace(current.charAt(cut - 1))) {
                cut--;
            }

            // Skip horizontal spaces after the command
            int tailStart = afterCmd;
            while (tailStart < current.length() && isHorizontalSpace(current.charAt(tailStart))) {
                tailStart++;
            }

            String prefix = current.substring(0, cut);
            String tail = current.substring(tailStart);

            StringBuilder rebuilt = new StringBuilder(prefix.length() + tail.length() + 4);
            rebuilt.append(prefix);
            if (trailingSentPunct != 0
                    && !prefix.isEmpty()
                    && isWordChar(prefix.charAt(prefix.length() - 1))
                    && (tail.isEmpty() || !isClosingOrPunct(tail.charAt(0)))) {
                rebuilt.append(trailingSentPunct);
            }
            if (!tail.isEmpty()) {
                if (rebuilt.length() > 0
                        && !isWhitespaceChar(rebuilt.charAt(rebuilt.length() - 1))
                        && !isClosingOrPunct(tail.charAt(0))) {
                    rebuilt.append(' ');
                }
                rebuilt.append(tail);
            }
            current = rebuilt.toString();
        }
        return current;
    }

    /**
     * Guards prose mentions like {@code "একটা নতুন লাইন লিখব"} or {@code "add a new line here"}
     * where the phrase is a noun phrase in a sentence rather than a formatting command.
     */
    private static boolean isProseMention(String text, int start, int end, boolean isBangla) {
        // Check immediate preceding word (only if separated solely by horizontal spaces, NOT sentence/clause punct!)
        int p = start;
        while (p > 0 && isHorizontalSpace(text.charAt(p - 1))) {
            p--;
        }
        boolean precededBySoftSep = p > 0 && isSoftSeparator(text.charAt(p - 1));
        if (p > 0 && isWordChar(text.charAt(p - 1))) {
            int wEnd = p;
            while (p > 0 && isWordChar(text.charAt(p - 1))) {
                p--;
            }
            String prevWord = text.substring(p, wEnd);
            if (isBangla) {
                if (BN_PROSE_DETERMINERS.contains(prevWord)) {
                    return true;
                }
            } else {
                if (EN_PROSE_DETERMINERS.contains(prevWord.toLowerCase(Locale.US))) {
                    return true;
                }
            }
        }
        // Check immediate following word (only if separated solely by horizontal spaces, NOT punct!)
        // Guards Bangla object-taking verbs ("নতুন লাইন লিখছি") and clause-initial English prose
        // ("Next line has a bug").
        int q = end;
        while (q < text.length() && isHorizontalSpace(text.charAt(q))) {
            q++;
        }
        if (q < text.length() && isWordChar(text.charAt(q))) {
            int wStart = q;
            while (q < text.length() && isWordChar(text.charAt(q))) {
                q++;
            }
            String nextWord = text.substring(wStart, q);
            if (isBangla) {
                if (BN_PROSE_FOLLOWERS.contains(nextWord)
                        && !(precededBySoftSep && "ভালো".equals(nextWord))) {
                    return true;
                }
            } else {
                if (EN_PROSE_FOLLOWERS.contains(nextWord.toLowerCase(Locale.US))) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isSentenceEndPunct(char c) {
        return c == '.' || c == '\u0964' || c == '?' || c == '!';
    }

    private static boolean isHorizontalSpace(char c) {
        return c == ' ' || c == '\t';
    }

    private static boolean isWhitespaceChar(char c) {
        return c == ' ' || c == '\t' || c == '\n' || c == '\r';
    }

    private static boolean isSoftSeparator(char c) {
        return c == ',' || c == ';' || c == ':' || c == '-' || c == '\u2014' || c == '\uFF0C';
    }

    private static boolean isCommandTrailingPunct(char c) {
        return c == '.' || c == '\u0964' || c == ',' || c == ';';
    }

    private static boolean isClosingOrPunct(char c) {
        return c == '.' || c == ',' || c == ';' || c == ':' || c == '?' || c == '!'
                || c == '\u0964' || c == ')' || c == ']' || c == '"' || c == '\u201d';
    }

    private static boolean isWordChar(char c) {
        return Character.isLetterOrDigit(c)
                || (c >= '\u0980' && c <= '\u09ff' && c != '\u0964' && c != '\u0965' && c != '\u09f7')
                || c == '\u200c'
                || c == '\u200d'
                || c == '\''
                || c == '\u2019';
    }

    private static boolean containsIgnoreCase(String haystack, String lowerNeedle) {
        int nLen = lowerNeedle.length();
        int limit = haystack.length() - nLen;
        for (int i = 0; i <= limit; i++) {
            if (haystack.regionMatches(true, i, lowerNeedle, 0, nLen)) {
                return true;
            }
        }
        return false;
    }

    private static Set<String> buildSet(String... items) {
        HashSet<String> s = new HashSet<>(items.length * 2);
        Collections.addAll(s, items);
        return Collections.unmodifiableSet(s);
    }
}
