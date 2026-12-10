// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketEmojiParser.java
// Java / Android API 26+ / Grapheme-cluster emoji parser & normalizer mirroring Wave2FeaturesRewriter

package io.github.ryuuseiakira.locket.extension;

import java.text.BreakIterator;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Splits a user-supplied emoji string (e.g. {@code "❤️ 🔥 😂 😭 💀"} or {@code "❤️🔥😂"}) into
 * 1–9 grapheme-cluster emojis and normalizes them into {@code |}-separated storage format for
 * {@code RNFBConfigModule["default_reactions"]}.
 */
public final class LocketEmojiParser {

    public static final int MIN_EMOJIS = 1;
    public static final int MAX_EMOJIS = 9;
    public static final int MAX_SINGLE_EMOJI_CHARS = 16;
    public static final String WIRE_SEPARATOR = "|";

    private LocketEmojiParser() {
    }

    /**
     * Parses [raw] into 1..9 non-empty grapheme-cluster tokens, rejecting blank input, separator
     * characters inside tokens, or counts outside {@code 1..9}.
     */
    public static List<String> parse(String raw) {
        return parse(raw, MIN_EMOJIS, MAX_EMOJIS);
    }

    /**
     * Parses [raw] into {@code minCount..maxCount} non-empty grapheme-cluster tokens, rejecting
     * blank input, counts outside {@code minCount..maxCount}, or oversized single-emoji entries.
     */
    public static List<String> parse(String raw, int minCount, int maxCount) {
        int effMin = Math.max(MIN_EMOJIS, minCount);
        int effMax = Math.max(effMin, Math.min(MAX_EMOJIS, maxCount));
        if (raw == null) {
            throw new IllegalArgumentException(
                    effMax == 1 ? "Reaction emoji must not be empty." : "Quick-reaction emojis must not be empty."
            );
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(
                    effMax == 1 ? "Reaction emoji must not be empty." : "Quick-reaction emojis must not be empty."
            );
        }

        // Split on whitespace, commas, or wire pipe separator, then segment each chunk by grapheme clusters.
        String[] chunks = trimmed.split("[\\s,|]+");
        List<String> result = new ArrayList<>();
        for (String chunk : chunks) {
            if (chunk.isEmpty()) {
                continue;
            }
            List<String> clusters = splitGraphemeClusters(chunk);
            for (String cluster : clusters) {
                if (!cluster.isEmpty()) {
                    result.add(cluster);
                }
            }
        }

        if (result.size() < effMin || result.size() > effMax) {
            if (effMin == 1 && effMax == 1) {
                throw new IllegalArgumentException("Enter exactly 1 emoji (got " + result.size() + ").");
            }
            throw new IllegalArgumentException(
                    "Enter between " + effMin + " and " + effMax
                            + " emojis (got " + result.size() + ")."
            );
        }
        if (effMax == 1 && result.get(0).length() > MAX_SINGLE_EMOJI_CHARS) {
            throw new IllegalArgumentException(
                    "Emoji must be at most " + MAX_SINGLE_EMOJI_CHARS + " characters."
            );
        }
        return result;
    }

    /** Returns {@code "❤️|🔥|😂"} wire format suitable for JS {@code value.split("|")}. */
    public static String toWireString(String raw) {
        return toWireString(raw, MIN_EMOJIS, MAX_EMOJIS);
    }

    /** Returns {@code |}-separated wire format (or a single emoji when {@code maxCount == 1}). */
    public static String toWireString(String raw, int minCount, int maxCount) {
        return join(parse(raw, minCount, maxCount), WIRE_SEPARATOR);
    }

    /** Returns {@code "❤️ 🔥 😂"} display format for Settings rows and input fields. */
    public static String toDisplayString(String raw) {
        return toDisplayString(raw, MIN_EMOJIS, MAX_EMOJIS);
    }

    /** Returns space-separated display format bounded by {@code minCount..maxCount}. */
    public static String toDisplayString(String raw, int minCount, int maxCount) {
        return join(parse(raw, minCount, maxCount), " ");
    }

    /** Returns null if [raw] is valid, or a short user-facing validation message otherwise. */
    public static String validateMessage(String raw) {
        return validateMessage(raw, MIN_EMOJIS, MAX_EMOJIS);
    }

    /** Returns null if [raw] is valid within {@code minCount..maxCount}, or a short validation error. */
    public static String validateMessage(String raw, int minCount, int maxCount) {
        try {
            parse(raw, minCount, maxCount);
            return null;
        } catch (IllegalArgumentException ex) {
            return ex.getMessage();
        }
    }

    private static List<String> splitGraphemeClusters(String text) {
        BreakIterator iter = BreakIterator.getCharacterInstance(Locale.ROOT);
        iter.setText(text);
        List<String> rawClusters = new ArrayList<>();
        int start = iter.first();
        int end = iter.next();
        while (end != BreakIterator.DONE) {
            String sub = text.substring(start, end).trim();
            if (!sub.isEmpty()) {
                rawClusters.add(sub);
            }
            start = end;
            end = iter.next();
        }

        // Coalesce ZWJ (U+200D), variation selectors, keycap combiner, and Fitzpatrick skin-tone modifiers.
        List<String> merged = new ArrayList<>(rawClusters.size());
        for (String cluster : rawClusters) {
            int firstCp = Character.codePointAt(cluster, 0);
            boolean prevEndsZwj = !merged.isEmpty()
                    && Character.codePointBefore(merged.get(merged.size() - 1),
                    merged.get(merged.size() - 1).length()) == 0x200D;
            boolean isContinuation = firstCp == 0x200D
                    || (firstCp >= 0xFE0E && firstCp <= 0xFE0F)
                    || firstCp == 0x20E3
                    || (firstCp >= 0x1F3FB && firstCp <= 0x1F3FF);
            if (!merged.isEmpty() && (prevEndsZwj || isContinuation)) {
                int lastIdx = merged.size() - 1;
                merged.set(lastIdx, merged.get(lastIdx) + cluster);
            } else {
                merged.add(cluster);
            }
        }
        return merged;
    }

    private static String join(List<String> tokens, String sep) {
        StringBuilder sb = new StringBuilder(tokens.size() * 4);
        for (int i = 0; i < tokens.size(); i++) {
            if (i > 0) {
                sb.append(sep);
            }
            sb.append(tokens.get(i));
        }
        return sb.toString();
    }
}
