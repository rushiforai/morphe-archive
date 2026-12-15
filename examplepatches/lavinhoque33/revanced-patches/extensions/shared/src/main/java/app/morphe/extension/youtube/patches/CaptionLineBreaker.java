/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.patches;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

/**
 * Chooses natural line breaks for captions that do not fit on one line.
 * <p>
 * The line count is the minimum the width allows, so a break is never forced into a caption that fits.
 * Among the layouts with that line count, sentence ends beat clause punctuation and clause punctuation beats
 * a break between plain words. Balanced lines and the absence of tiny lines are the tie-breakers.
 * <p>
 * The class only reads text and measured widths. Existing line breaks of the author are kept, text that needs
 * a bidirectional layout is left to the platform and no character is ever removed except the whitespace at
 * a break.
 */
final class CaptionLineBreaker {
    /** Measures the width of a part of the text in the paint of the caption. */
    interface Measurer {
        float width(CharSequence text, int start, int end);
    }

    /**
     * A range of whitespace, or an empty range between two characters, that becomes a line break.
     */
    record Break(int start, int end) {}

    private static final int MAX_PARAGRAPH_CHARS = 1024;
    private static final int MAX_SEGMENTS = 400;
    private static final int MAX_LINES = 8;

    /** Text is measured per piece, so a line is kept a little shorter than the width to absorb kerning. */
    private static final double WIDTH_TOLERANCE = .995;

    private static final int NEUTRAL = 0, CLAUSE = 1, SENTENCE = 2;

    private static final double SENTENCE_BREAK_COST = 0;
    private static final double CLAUSE_BREAK_COST = 18;
    private static final double WORD_BREAK_COST = 55;
    private static final double FUNCTION_WORD_ENDING_COST = 20;
    private static final double CONJUNCTION_START_BONUS = 15;

    /** Cost of an empty line end, squared, so that lines of similar length are preferred. */
    private static final double SLACK_WEIGHT = 25;
    private static final double ORPHAN_FRACTION = .3;
    private static final double ORPHAN_COST = 30;
    private static final double ORPHAN_SENTENCE_COST = 10;

    private static final String CLOSERS = "\"'\u201d\u2019\u00bb\u203a\uff09\u300d\u300f\u3011\u3009\u300b\u3015)]}";
    private static final String NO_LINE_END =
            "\u201c\u2018\u00ab\u2039\uff08\u300c\u300e\u3010\u3008\u300a\u3014([{\u00bf\u00a1";
    private static final String OPENERS = "\"'" + NO_LINE_END;
    private static final String NO_LINE_START = CLOSERS
            + "\u3001\u3002\uff0c\uff0e\uff1a\uff1b\uff01\uff1f!?,.:;%\u2030\u2026\u2025\u30fc\u301c\uff5e\u30fb"
            + "\u3041\u3043\u3045\u3047\u3049\u3063\u3083\u3085\u3087\u308e\u3095\u3096"
            + "\u30a1\u30a3\u30a5\u30a7\u30a9\u30c3\u30e3\u30e5\u30e7\u30ee\u30f5\u30f6"
            + "\u309d\u309e\u30fd\u30fe\u3005\u303b\u309b\u309c";
    private static final String SENTENCE_MARKS = "!?\u3002\uff01\uff1f\uff0e\uff61\u203c\u2047\u2048\u2049";
    private static final String CLAUSE_MARKS = ",;:\uff0c\u3001\uff1b\uff1a\uff64\u2014\u2013\u2012\u2015";

    /**
     * Endings of Korean predicates that close a sentence in speech. Automatic captions often have no period, so
     * a word with one of these endings is a good place for a pause, though not a sure one.
     */
    private static final String[] KOREAN_SENTENCE_ENDINGS = {
            "\uB2C8\uB2E4", "\uB2C8\uAE4C", "\uC5B4\uC694", "\uC544\uC694", "\uD574\uC694", "\uC5D0\uC694",
            "\uC608\uC694", "\uB124\uC694", "\uAD70\uC694", "\uC138\uC694", "\uC8E0", "\uAE4C\uC694",
            "\uD588\uB2E4", "\uC600\uB2E4", "\uC774\uB2E4", "\uD55C\uB2E4", "\uB41C\uB2E4", "\uB294\uB2E4",
            "\uC5C8\uB2E4", "\uC558\uB2E4", "\uACA0\uB2E4"};

    private static final Set<String> ABBREVIATIONS = Set.of(
            "mr", "mrs", "ms", "mx", "dr", "prof", "sr", "jr", "mt", "vs", "fig", "figs", "inc", "ltd",
            "corp", "gen", "col", "lt", "capt", "sgt", "cmdr", "rev", "hon", "gov", "sen", "rep", "dept",
            "approx", "est", "vol", "cf", "jan", "feb", "mar", "apr", "jun", "jul", "aug", "sep", "sept",
            "oct", "nov", "dec");

    /** Words a line should not end with, because they belong to what follows. */
    private static final Set<String> FUNCTION_WORDS = Set.of(
            "the", "a", "an", "to", "of", "in", "on", "at", "for", "with", "by", "from", "as", "and", "or",
            "but", "if", "than", "that", "which", "who", "my", "your", "his", "her", "its", "our", "their",
            "this", "these", "those", "into", "onto", "about", "over", "under");

    /** Words that are a good start of a new line. */
    private static final Set<String> CONJUNCTIONS = Set.of(
            "and", "but", "or", "nor", "so", "yet", "because", "that", "which", "who", "whom", "when", "while",
            "if", "then", "although", "though", "until", "unless", "where", "whereas", "with", "without");

    private CaptionLineBreaker() {}

    /**
     * @param maxWidth Width of a line in the unit of the measurer.
     * @return The breaks to apply, sorted by position. Empty if the text needs no change.
     */
    static List<Break> plan(CharSequence text, float maxWidth, Measurer measurer) {
        final int length = text.length();
        if (length == 0 || maxWidth <= 0 || needsBidirectionalLayout(text)) return List.of();

        final double limit = maxWidth * WIDTH_TOLERANCE;
        List<Break> breaks = new ArrayList<>(2);
        int start = 0;
        while (start <= length) {
            int end = start;
            while (end < length && text.charAt(end) != '\n') end++;
            planParagraph(text, start, end, limit, measurer, breaks);
            start = end + 1;
        }
        return breaks;
    }

    /**
     * @param next The text that follows, or null if nothing follows.
     * @return True if the text ends a sentence. A period only counts if it is not part of an abbreviation, an
     * initial or an ellipsis that continues in lower case.
     */
    static boolean endsSentence(CharSequence text, @Nullable CharSequence next) {
        int end = trimEnd(text, 0, text.length());
        while (end > 0 && isTrailingCloser(Character.codePointBefore(text, end))) {
            end -= Character.charCount(Character.codePointBefore(text, end));
        }
        if (end <= 0) return false;

        int last = Character.codePointBefore(text, end);
        if (SENTENCE_MARKS.indexOf(last) >= 0) return true;
        if (last != '.' && last != '\u2026') return false;

        int wordStart = end;
        while (wordStart > 0 && !Character.isWhitespace(Character.codePointBefore(text, wordStart))) {
            wordStart -= Character.charCount(Character.codePointBefore(text, wordStart));
        }
        if (last == '.' && !isEllipsis(text, wordStart, end) && isAbbreviation(text, wordStart, end - 1)) {
            return false;
        }

        int following = next == null ? -1 : firstVisible(next, skipSpaces(next, 0, next.length()), next.length());
        return following < 0 || !Character.isLowerCase(following);
    }

    /**
     * @return True if a block of captions ends where a reader would not expect a pause: after a word such as
     * "the", an abbreviation such as "Dr." or an opening quote.
     */
    static boolean endsAwkwardly(CharSequence text) {
        int end = trimEnd(text, 0, text.length());
        if (end <= 0) return false;

        int last = Character.codePointBefore(text, end);
        if (OPENERS.indexOf(last) >= 0 && last != '"' && last != '\'') return true;

        int wordStart = end;
        while (wordStart > 0 && !Character.isWhitespace(Character.codePointBefore(text, wordStart))) {
            wordStart -= Character.charCount(Character.codePointBefore(text, wordStart));
        }

        if (last == '.') return !isEllipsis(text, wordStart, end) && isAbbreviation(text, wordStart, end - 1);
        if (wordStart == 0 || !Character.isLetter(last)) return false;

        String word = lowerWord(text, wordStart, end);
        return word != null && FUNCTION_WORDS.contains(word);
    }

    /** Removes spaces before detached closing marks from generated text only. */
    static String attachClosingMarks(String text) {
        StringBuilder fixed = null;
        int copied = 0;
        for (int i = 0; i < text.length(); ) {
            int cp = text.codePointAt(i);
            if (!Character.isWhitespace(cp)) {
                i += Character.charCount(cp);
                continue;
            }
            int end = skipSpaces(text, i, text.length());
            if (i > 0 && closingPrefix(text, end, false) > end) {
                if (fixed == null) fixed = new StringBuilder(text.length());
                fixed.append(text, copied, i);
                copied = end;
            }
            i = end;
        }
        return fixed == null ? text : fixed.append(text, copied, text.length()).toString();
    }

    private static boolean isTrailingCloser(int cp) {
        int type = Character.getType(cp);
        return CLOSERS.indexOf(cp) >= 0 || type == Character.END_PUNCTUATION
                || type == Character.FINAL_QUOTE_PUNCTUATION;
    }

    private static boolean isClosingMark(int cp) {
        return isTrailingCloser(cp) || SENTENCE_MARKS.indexOf(cp) >= 0
                || ",.;:%\u2026\u2025\u2030\uff05".indexOf(cp) >= 0
                || CLAUSE_MARKS.indexOf(cp) >= 0 && isFullWidth(cp);
    }

    /** Straight quotes followed by a word can be opening quotes, not detached closers. */
    private static boolean closesAfterSpace(CharSequence text, int start) {
        if (start >= text.length()) return false;
        int cp = Character.codePointAt(text, start);
        if (!isClosingMark(cp)) return false;
        int next = start + Character.charCount(cp);
        return (cp != '"' && cp != '\'') || next == text.length()
                || !Character.isLetterOrDigit(Character.codePointAt(text, next));
    }

    private static boolean startsDecimal(CharSequence text, int start) {
        return start + 1 < text.length() && text.charAt(start) == '.'
                && Character.isDigit(Character.codePointAt(text, start + 1));
    }

    /** Returns the detached prefix length, leaving a leading ellipsis and decimal notation intact. */
    static int closingPrefix(String text) {
        return closingPrefix(text, 0, true);
    }

    private static int closingPrefix(String text, int start, boolean preserveEllipsis) {
        int end = start;
        while (closesAfterSpace(text, end)) {
            int cp = text.codePointAt(end);
            int next = end + Character.charCount(cp);
            if (startsDecimal(text, end)) break;
            end = next;
        }
        if (preserveEllipsis && end > start
                && (text.charAt(start) == '\u2026' || text.charAt(start) == '\u2025' || text.startsWith("...", start))
                && skipSpaces(text, end, text.length()) < text.length()) return start;

        return end;
    }

    static boolean compact(String language) {
        return language.equals("ko") || language.startsWith("ko-")
                || language.equals("ja") || language.startsWith("ja-")
                || language.equals("zh") || language.startsWith("zh-");
    }

    static float weightedWidth(CharSequence text, int start, int end) {
        int units = 0;
        for (int i = start; i < end; ) {
            int cp = Character.codePointAt(text, i);
            Character.UnicodeScript script = Character.UnicodeScript.of(cp);
            units += Character.isLetter(cp) && (script == Character.UnicodeScript.HANGUL
                    || script == Character.UnicodeScript.HAN || script == Character.UnicodeScript.HIRAGANA
                    || script == Character.UnicodeScript.KATAKANA) ? 2 : 1;
            i += Character.charCount(cp);
        }
        return units * .5f;
    }

    static boolean endsThought(String text, boolean compact) {
        return endsSentence(text, null) || compact && endsKoreanPredicate(text, 0, text.length());
    }

    static boolean shortFragment(String text, boolean compact) {
        if (endsThought(text, compact)) return false;
        if (compact && weightedWidth(text, 0, text.length()) <= 4) return true;

        int words = 1;
        boolean unspacedScript = false;
        for (int i = 0; i < text.length(); ) {
            int cp = text.codePointAt(i);
            if (Character.isWhitespace(cp) && i > 0 && !Character.isWhitespace(text.charAt(i - 1))
                    && ++words > 2) return false;
            if (compact && Character.isLetter(cp) && isIdeographic(cp)) unspacedScript = true;
            i += Character.charCount(cp);
        }
        // An unspaced Chinese/Japanese clause is not a single word for this purpose.
        return words != 1 || !unspacedScript;
    }

    static boolean fitsTwoLines(CharSequence text, float width, Measurer measure) {
        if (text.length() > MAX_PARAGRAPH_CHARS) return false;
        for (int i = 0; i < text.length(); i++) if (text.charAt(i) == '\n') return false;
        if (measure.width(text, 0, text.length()) <= width) return true;
        if (needsBidirectionalLayout(text)) return false;
        Segments segments = Segments.split(text, 0, text.length(), width, measure);
        return segments != null && greedyLineCount(segments, width) <= 2;
    }

    /**
     * Greedily wraps a generated paragraph without a line-count cap. If one indivisible piece is wider
     * than the viewport, it needs horizontal compression, not an emergency split or a smaller text size.
     */
    static List<Break> overflow(CharSequence text, float maxWidth, Measurer measure) {
        int first = skipSpaces(text, 0, text.length());
        int last = trimEnd(text, first, text.length());
        if (first >= last) return List.of();

        Segments segments = Segments.split(text, first, last, Double.POSITIVE_INFINITY, measure);
        double limit = maxWidth * WIDTH_TOLERANCE;
        for (int i = 0; i < segments.count; i++) limit = Math.max(limit, segments.content[i]);

        List<Break> breaks = new ArrayList<>();
        int start = 0;
        for (int i = 1; i < segments.count; i++) {
            if (segments.width(start, i) > limit) {
                breaks.add(new Break(segments.end[i - 1], segments.start[i]));
                start = i;
            }
        }
        return breaks;
    }

    private static void planParagraph(CharSequence text, int from, int to, double limit, Measurer measurer,
                                      List<Break> out) {
        if (to - from > MAX_PARAGRAPH_CHARS) return;

        int first = skipSpaces(text, from, to);
        int last = trimEnd(text, first, to);
        if (first >= last || measurer.width(text, first, last) <= limit) return;

        Segments segments = Segments.split(text, first, last, limit, measurer);
        if (segments == null) return;

        int lines = greedyLineCount(segments, limit);
        if (lines < 2 || lines > MAX_LINES) return;

        int[] cuts = bestCuts(text, segments, lines, limit);
        if (cuts == null) return;
        for (int cut : cuts) out.add(new Break(segments.end[cut - 1], segments.start[cut]));
    }

    /**
     * Pieces of a paragraph between two places where a line may end. A piece is a word, or a character of a
     * language that is written without spaces, with the whitespace that follows it.
     */
    private static final class Segments {
        final int[] start, end;
        private final double[] content, gap, prefix;
        int count;

        private Segments(int capacity) {
            start = new int[capacity];
            end = new int[capacity];
            content = new double[capacity];
            gap = new double[capacity];
            prefix = new double[capacity + 1];
        }

        static Segments split(CharSequence text, int first, int last, double limit, Measurer measurer) {
            int capacity = Double.isInfinite(limit) ? last - first : Math.min(MAX_SEGMENTS, last - first);
            Segments segments = new Segments(capacity);
            int segmentStart = first;
            int position = first;
            while (position < last) {
                int cp = Character.codePointAt(text, position);
                int next = position + Character.charCount(cp);
                if (Character.isWhitespace(cp)) {
                    int runEnd = next;
                    while (runEnd < last && Character.isWhitespace(Character.codePointAt(text, runEnd))) runEnd++;
                    if (!closesAfterSpace(text, runEnd) || startsDecimal(text, runEnd)) {
                        if (!segments.add(text, segmentStart, position, runEnd, limit, measurer)) return null;
                        segmentStart = runEnd;
                    }
                    position = runEnd;
                    continue;
                }
                if (next < last && opportunityBetween(text, position, cp, first, next)) {
                    if (!segments.add(text, segmentStart, next, next, limit, measurer)) return null;
                    segmentStart = next;
                }
                position = next;
            }
            if (!segments.add(text, segmentStart, last, last, limit, measurer)) return null;
            segments.finish();
            return segments;
        }

        private boolean add(CharSequence text, int from, int to, int resume, double limit, Measurer measurer) {
            if (count == start.length) return false;
            double width = measurer.width(text, from, to);
            // A piece wider than the line is wrapped inside by the platform.
            if (width > limit) return false;
            start[count] = from;
            end[count] = to;
            content[count] = width;
            gap[count] = resume > to ? measurer.width(text, to, resume) : 0;
            count++;
            return true;
        }

        private void finish() {
            for (int i = 0; i < count; i++) prefix[i + 1] = prefix[i] + content[i] + gap[i];
        }

        /** Width of the segments from..to, both included, without the whitespace after the last one. */
        double width(int from, int to) {
            return prefix[to + 1] - prefix[from] - gap[to];
        }
    }

    /** Whether a line may end between the characters at position and next, with no whitespace between. */
    private static boolean opportunityBetween(CharSequence text, int position, int cp, int first, int next) {
        int nextCp = Character.codePointAt(text, next);
        if (Character.isWhitespace(nextCp)) return false;
        if (NO_LINE_START.indexOf(nextCp) >= 0 || isClosingMark(nextCp)) return false;
        // Latin, Greek and Cyrillic text only breaks at whitespace.
        if (cp < 0x2014) return false;

        if (SENTENCE_MARKS.indexOf(cp) >= 0 && isFullWidth(cp)) return true;
        if (CLAUSE_MARKS.indexOf(cp) >= 0 && isFullWidth(cp)) return true;
        if (cp == '\u2026' && isIdeographic(nextCp)) return true;
        if (cp == '\u2014' && position > first && Character.isLetter(nextCp)) {
            return Character.isLetterOrDigit(Character.codePointBefore(text, position));
        }
        return isIdeographic(cp) && isIdeographic(nextCp) && NO_LINE_END.indexOf(cp) < 0;
    }

    private static boolean isFullWidth(int cp) {
        return cp >= 0x3000;
    }

    private static boolean isIdeographic(int cp) {
        Character.UnicodeScript script = Character.UnicodeScript.of(cp);
        if (script == Character.UnicodeScript.HAN
                || script == Character.UnicodeScript.HIRAGANA
                || script == Character.UnicodeScript.KATAKANA) return true;
        Character.UnicodeBlock block = Character.UnicodeBlock.of(cp);
        return block == Character.UnicodeBlock.CJK_SYMBOLS_AND_PUNCTUATION
                || block == Character.UnicodeBlock.HALFWIDTH_AND_FULLWIDTH_FORMS
                || block == Character.UnicodeBlock.KATAKANA
                || block == Character.UnicodeBlock.KATAKANA_PHONETIC_EXTENSIONS
                || block == Character.UnicodeBlock.HIRAGANA;
    }

    private static int greedyLineCount(Segments segments, double limit) {
        int lines = 1;
        int lineStart = 0;
        for (int i = 0; i < segments.count; i++) {
            if (segments.width(lineStart, i) > limit) {
                lines++;
                lineStart = i;
            }
        }
        return lines;
    }

    /**
     * @return The segments that start the second and every following line, or null if no layout fits.
     */
    private static int[] bestCuts(CharSequence text, Segments segments, int lines, double limit) {
        final int count = segments.count;
        int[] kinds = new int[count];
        double[] breakCosts = new double[count];
        for (int i = 0; i < count; i++) {
            kinds[i] = kindOfEnd(text, segments, i);
            breakCosts[i] = breakCost(text, segments, i, kinds[i]);
        }

        double[][] best = new double[lines + 1][count + 1];
        int[][] previous = new int[lines + 1][count + 1];
        for (double[] row : best) Arrays.fill(row, Double.POSITIVE_INFINITY);
        best[0][0] = 0;

        for (int line = 1; line <= lines; line++) {
            for (int consumed = line; consumed <= count; consumed++) {
                for (int from = consumed - 1; from >= line - 1; from--) {
                    double width = segments.width(from, consumed - 1);
                    // Lines only get wider as they start earlier.
                    if (width > limit) break;
                    double before = best[line - 1][from];
                    if (before == Double.POSITIVE_INFINITY) continue;

                    double cost = before
                            + lineCost(width, limit, kinds[consumed - 1])
                            + (from > 0 ? breakCosts[from - 1] : 0);
                    if (cost < best[line][consumed]) {
                        best[line][consumed] = cost;
                        previous[line][consumed] = from;
                    }
                }
            }
        }
        if (best[lines][count] == Double.POSITIVE_INFINITY) return null;

        int[] cuts = new int[lines - 1];
        int consumed = count;
        for (int line = lines; line >= 2; line--) {
            int from = previous[line][consumed];
            cuts[line - 2] = from;
            consumed = from;
        }
        return cuts;
    }

    private static double lineCost(double width, double limit, int endKind) {
        double empty = (limit - width) / limit;
        double cost = SLACK_WEIGHT * empty * empty;
        if (width < ORPHAN_FRACTION * limit) cost += endKind == SENTENCE ? ORPHAN_SENTENCE_COST : ORPHAN_COST;
        return cost;
    }

    private static double breakCost(CharSequence text, Segments segments, int index, int kind) {
        if (kind == SENTENCE) return SENTENCE_BREAK_COST;
        if (kind == CLAUSE) return CLAUSE_BREAK_COST;

        double cost = WORD_BREAK_COST;
        String ending = lowerWord(text, segments.start[index], segments.end[index]);
        if (ending != null && FUNCTION_WORDS.contains(ending)) cost += FUNCTION_WORD_ENDING_COST;
        if (index + 1 < segments.count) {
            String starting = lowerWord(text, segments.start[index + 1], segments.end[index + 1]);
            if (starting != null && CONJUNCTIONS.contains(starting)) cost -= CONJUNCTION_START_BONUS;
        }
        return cost;
    }

    /**
     * What the text at the end of a segment is. A period only ends a sentence if it is not part of an
     * abbreviation, an initial or an ellipsis that continues in lower case.
     */
    private static int kindOfEnd(CharSequence text, Segments segments, int index) {
        final int start = segments.start[index];
        int end = segments.end[index];
        while (end > start && isTrailingCloser(Character.codePointBefore(text, end))) {
            end -= Character.charCount(Character.codePointBefore(text, end));
        }
        if (end <= start) return NEUTRAL;

        int cp = Character.codePointBefore(text, end);
        if (SENTENCE_MARKS.indexOf(cp) >= 0) return SENTENCE;
        if (cp == '.' || cp == '\u2026') {
            boolean ellipsis = isEllipsis(text, start, end);
            if (cp == '.' && !ellipsis && isAbbreviation(text, start, end - 1)) return NEUTRAL;
            int next = firstVisible(text, segments, index + 1);
            if (next >= 0 && Character.isLowerCase(next)) return ellipsis ? CLAUSE : NEUTRAL;
            return SENTENCE;
        }
        return CLAUSE_MARKS.indexOf(cp) >= 0 || endsKoreanPredicate(text, start, end) ? CLAUSE : NEUTRAL;
    }

    private static boolean endsKoreanPredicate(CharSequence text, int start, int end) {
        for (String ending : KOREAN_SENTENCE_ENDINGS) {
            int from = end - ending.length();
            if (from < start) continue;

            boolean matches = true;
            for (int i = 0; i < ending.length() && matches; i++) matches = text.charAt(from + i) == ending.charAt(i);
            if (matches) return true;
        }
        return false;
    }

    /** @return The first character of a segment that is not an opening quote or bracket, or -1. */
    private static int firstVisible(CharSequence text, Segments segments, int index) {
        if (index >= segments.count) return -1;
        return firstVisible(text, segments.start[index], segments.end[index]);
    }

    private static int firstVisible(CharSequence text, int from, int to) {
        for (int i = from; i < to; ) {
            int cp = Character.codePointAt(text, i);
            if (OPENERS.indexOf(cp) < 0) return cp;
            i += Character.charCount(cp);
        }
        return -1;
    }

    private static boolean isEllipsis(CharSequence text, int start, int end) {
        return text.charAt(end - 1) == '\u2026' || end - 2 >= start && text.charAt(end - 1) == '.'
                && text.charAt(end - 2) == '.';
    }

    /**
     * @param end End of the word, excluding its period.
     */
    private static boolean isAbbreviation(CharSequence text, int start, int end) {
        while (start < end && OPENERS.indexOf(Character.codePointAt(text, start)) >= 0) start++;
        if (end <= start) return false;

        boolean dotted = false, letters = true;
        for (int i = start; i < end; i++) {
            char c = text.charAt(i);
            if (c == '.') dotted = true;
            else if (!Character.isLetter(c)) letters = false;
        }
        if (!letters) return false;
        if (dotted) return true;

        int length = end - start;
        if (length == 1) return Character.isUpperCase(text.charAt(start)) && text.charAt(start) != 'I';
        return length <= 6 && ABBREVIATIONS.contains(lowerWord(text, start, end));
    }

    /**
     * @return The word in lower case, or null if the range has more than letters and apostrophes.
     */
    private static String lowerWord(CharSequence text, int start, int end) {
        while (start < end && OPENERS.indexOf(Character.codePointAt(text, start)) >= 0) start++;
        if (end - start <= 0 || end - start > 12) return null;

        StringBuilder word = new StringBuilder(end - start);
        for (int i = start; i < end; i++) {
            char c = text.charAt(i);
            if (!Character.isLetter(c) && c != '\'' && c != '\u2019') return null;
            word.append(Character.toLowerCase(c));
        }
        return word.toString();
    }

    private static int skipSpaces(CharSequence text, int from, int to) {
        while (from < to && Character.isWhitespace(text.charAt(from))) from++;
        return from;
    }

    private static int trimEnd(CharSequence text, int from, int to) {
        while (to > from && Character.isWhitespace(text.charAt(to - 1))) to--;
        return to;
    }

    /**
     * Each line is a separate paragraph for the bidirectional algorithm, so a break could reorder the runs
     * of right-to-left text. Such captions keep the layout of the platform.
     */
    static boolean needsBidirectionalLayout(CharSequence text) {
        for (int i = 0; i < text.length(); ) {
            int cp = Character.codePointAt(text, i);
            switch (Character.getDirectionality(cp)) {
                case Character.DIRECTIONALITY_RIGHT_TO_LEFT:
                case Character.DIRECTIONALITY_RIGHT_TO_LEFT_ARABIC:
                case Character.DIRECTIONALITY_RIGHT_TO_LEFT_EMBEDDING:
                case Character.DIRECTIONALITY_RIGHT_TO_LEFT_OVERRIDE:
                case Character.DIRECTIONALITY_RIGHT_TO_LEFT_ISOLATE:
                    return true;
                default:
                    i += Character.charCount(cp);
            }
        }
        return false;
    }
}
