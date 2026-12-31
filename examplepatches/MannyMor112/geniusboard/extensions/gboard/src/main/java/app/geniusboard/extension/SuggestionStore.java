package app.geniusboard.extension;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Keeps the AI's recent predictions as whole-message texts, so they stay usable while the user keeps typing
 * towards them, and so the rest of a phrase is ready the moment its first part is tapped.
 * No Android dependencies.
 */
final class SuggestionStore {
    private static final int MAX_SETS = 6;
    private static final int MAX_ECHO_WORDS = 6;
    /** Roughly what fits across the suggestion bar at normal text size. */
    static final int BAR_CHARS = 33;
    private static final int CHIP_CHARS = 18;
    /** Value of the words setting that means "as much as fits". */
    static final int WHOLE_PHRASE = 9;

    private static final String HEBREW_PREFIX_LETTERS = "ובהלמשכ";
    private static final Set<String> HEBREW_PREFIX_PAIRS =
            new HashSet<>(java.util.Arrays.asList("וה", "שה", "כש", "ול", "וב", "ומ", "וש"));

    /** One suggestion to show. Accepting it makes the text before the cursor equal {@code result}. */
    static final class Pick {
        final String display;
        final String result;

        Pick(String display, String result) {
            this.display = display;
            this.result = result;
        }
    }

    private static final class Prediction {
        final String base;
        final List<String> targets;

        Prediction(String base, List<String> targets) {
            this.base = base;
            this.targets = targets;
        }
    }

    private final Deque<Prediction> recent = new ArrayDeque<>();

    void clear() {
        recent.clear();
    }

    void add(String base, List<String> phrases) {
        List<String> targets = new ArrayList<>();
        for (String phrase : phrases) {
            String target = target(base, phrase);
            if (target != null) targets.add(target);
        }
        for (Iterator<Prediction> it = recent.iterator(); it.hasNext(); ) {
            if (it.next().base.equals(base)) it.remove();
        }
        if (targets.isEmpty()) return;
        recent.addFirst(new Prediction(base, targets));
        while (recent.size() > MAX_SETS) recent.removeLast();
    }

    /**
     * Suggestions that still fit {@code live}, newest first, each at most {@code maxWords} long.
     * {@code extraPerChip} is the width of any badge.
     */
    List<Pick> match(String live, int extraPerChip, int maxWords) {
        List<Pick> picks = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        int used = 0;
        for (Prediction p : recent) {
            for (String target : p.targets) {
                Pick pick = pick(p.base, target, live, maxWords);
                if (pick == null || !seen.add(pick.display.toLowerCase(Locale.ROOT))) continue;
                int width = pick.display.length() + extraPerChip;
                if (!picks.isEmpty() && used + width > BAR_CHARS) continue;
                picks.add(pick);
                used += width;
                if (picks.size() == 3) return picks;
            }
        }
        return picks;
    }

    private static Pick pick(String base, String target, String live, int maxWords) {
        int from;
        if (target.length() > live.length() && target.regionMatches(true, 0, live, 0, live.length())) {
            from = live.length();
            if (!Character.isWhitespace(target.charAt(from))) from -= trailingWord(live).length();
        } else if (live.equals(base)) {
            // A corrected spelling of the word being typed.
            from = live.length() - trailingWord(live).length();
        } else {
            return null;
        }
        while (from < target.length() && Character.isWhitespace(target.charAt(from))) from++;
        if (from >= target.length()) return null;
        int to = chunkEnd(target, from, maxWords);
        return new Pick(target.substring(from, to), target.substring(0, to));
    }

    /** As many whole words as fit in one chip and are allowed, and at least one. */
    private static int chunkEnd(String text, int from, int maxWords) {
        int end = wordEnd(text, from);
        for (int words = 1; end < text.length() && words < maxWords; words++) {
            // The next words belong to a new sentence.
            if (maxWords < WHOLE_PHRASE && ".!?".indexOf(text.charAt(end - 1)) >= 0) break;
            int next = wordEnd(text, end + 1);
            if (next - from > CHIP_CHARS) break;
            end = next;
        }
        return end;
    }

    private static int wordEnd(String text, int from) {
        int i = from;
        while (i < text.length() && !Character.isWhitespace(text.charAt(i))) i++;
        return i;
    }

    /** The whole text once {@code phrase} is accepted after {@code before}, or null when it does not fit. */
    static String target(String before, String phrase) {
        String p = phrase == null ? "" : phrase.trim().replaceAll("\\s+", " ");
        // Keyboards type a straight apostrophe; a curly one would never match what the user types next.
        if (before.indexOf('\u2019') < 0) p = p.replace('\u2019', '\'');
        String partial = trailingWord(before);
        String head = before.substring(0, before.length() - partial.length());
        p = dropEcho(head, p);
        if (p.isEmpty()) return null;

        if (partial.isEmpty()) {
            boolean needsSpace = !before.isEmpty() && !Character.isWhitespace(before.charAt(before.length() - 1));
            return before + (needsSpace ? " " : "") + p;
        }
        String first = trailingBoundaryTrimmed(p.substring(0, wordEnd(p, 0)));
        if (p.regionMatches(true, 0, partial, 0, partial.length())) {
            if (first.equalsIgnoreCase(partial) && first.length() == p.length()) return null;
            return head + p;
        }
        if (isTypoOf(partial, first)) return head + p;
        if (isHebrewPrefix(partial)) return before + p;
        if (partial.length() == 1 && !"iIaA".contains(partial) && !Character.isDigit(partial.charAt(0))) return null;
        return before + " " + p;
    }

    /** Models sometimes start by repeating the words just written; those would be typed twice. */
    private static String dropEcho(String head, String phrase) {
        String[] written = head.trim().toLowerCase(Locale.ROOT).split("\\s+");
        String[] words = phrase.split(" ");
        for (int n = Math.min(MAX_ECHO_WORDS, Math.min(written.length, words.length)); n > 0; n--) {
            boolean same = true;
            for (int i = 0; i < n && same; i++) {
                same = written[written.length - n + i].equals(words[i].toLowerCase(Locale.ROOT));
            }
            if (same) return String.join(" ", java.util.Arrays.asList(words).subList(n, words.length));
        }
        return phrase;
    }

    private static boolean isHebrewPrefix(String s) {
        return s.length() == 1 ? HEBREW_PREFIX_LETTERS.contains(s) : HEBREW_PREFIX_PAIRS.contains(s);
    }

    /** True for one slip (two in long words): a wrong, missing, extra or swapped letter. */
    static boolean isTypoOf(String typed, String word) {
        int limit = typed.length() >= 7 ? 2 : 1;
        if (typed.length() < 4 || Math.abs(typed.length() - word.length()) > limit) return false;
        String a = typed.toLowerCase(Locale.ROOT);
        String b = word.toLowerCase(Locale.ROOT);
        int[][] d = new int[a.length() + 1][b.length() + 1];
        for (int i = 0; i <= a.length(); i++) d[i][0] = i;
        for (int j = 0; j <= b.length(); j++) d[0][j] = j;
        for (int i = 1; i <= a.length(); i++) {
            for (int j = 1; j <= b.length(); j++) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                d[i][j] = Math.min(Math.min(d[i - 1][j] + 1, d[i][j - 1] + 1), d[i - 1][j - 1] + cost);
                if (i > 1 && j > 1 && a.charAt(i - 1) == b.charAt(j - 2) && a.charAt(i - 2) == b.charAt(j - 1)) {
                    d[i][j] = Math.min(d[i][j], d[i - 2][j - 2] + 1);
                }
            }
        }
        return d[a.length()][b.length()] <= limit;
    }

    private static String trailingBoundaryTrimmed(String s) {
        int end = s.length();
        while (end > 0 && isBoundary(s.charAt(end - 1))) end--;
        return s.substring(0, end);
    }

    static boolean isBoundary(char c) {
        return Character.isWhitespace(c) || c == '.' || c == ',' || c == '!' || c == '?' || c == ';' || c == ':';
    }

    static boolean endsAtBoundary(String text) {
        return !text.isEmpty() && isBoundary(text.charAt(text.length() - 1));
    }

    static String trailingWord(String text) {
        int i = text.length();
        while (i > 0 && !isBoundary(text.charAt(i - 1))) i--;
        return text.substring(i);
    }
}
