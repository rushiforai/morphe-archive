package dev.jason.gboardpatches.extension.vietnamesetone;

import java.text.Normalizer;

/**
 * Moves the tone mark in words ending in oa, oe or uy: the old style puts it on the first
 * vowel (hòa, thủy), the new style on the second (hoà, thuỷ). Every other word is left alone.
 */
public final class GboardVietnameseToneStyle {
    public static final String OFF = "off";
    public static final String OLD = "old";
    public static final String NEW = "new";

    private GboardVietnameseToneStyle() { }

    /** The text with every matching word in {@code style}; the same object when nothing moves. */
    public static CharSequence apply(CharSequence text, String style) {
        if (text == null || text.length() == 0 || !(OLD.equals(style) || NEW.equals(style))) {
            return text;
        }
        String original = text.toString();
        String decomposed = Normalizer.normalize(original, Normalizer.Form.NFD);
        StringBuilder out = new StringBuilder(decomposed.length());
        boolean changed = false;
        int index = 0;
        while (index < decomposed.length()) {
            if (!Character.isLetter(decomposed.charAt(index))) {
                out.append(decomposed.charAt(index++));
                continue;
            }
            int end = index;
            while (end < decomposed.length() && (Character.isLetter(decomposed.charAt(end))
                    || isMark(decomposed.charAt(end)))) {
                end++;
            }
            String word = decomposed.substring(index, end);
            String moved = moveTone(word, OLD.equals(style));
            changed |= !moved.equals(word);
            out.append(moved);
            index = end;
        }
        return changed ? Normalizer.normalize(out, Normalizer.Form.NFC) : text;
    }

    /** {@code word} is NFD: base letters, each followed by its combining marks. */
    private static String moveTone(String word, boolean onFirst) {
        // Split the word into letters, each with its marks.
        int[] starts = new int[word.length() + 1];
        int letters = 0;
        for (int i = 0; i < word.length(); i++) {
            if (!isMark(word.charAt(i))) starts[letters++] = i;
        }
        starts[letters] = word.length();
        if (letters < 2) return word;
        int first = letters - 2;
        String pair = ("" + word.charAt(starts[first]) + word.charAt(starts[first + 1]))
                .toLowerCase(java.util.Locale.ROOT);
        if (!pair.equals("oa") && !pair.equals("oe") && !pair.equals("uy")) return word;
        if (first > 0) {
            char before = Character.toLowerCase(word.charAt(starts[first - 1]));
            // "qu" is a consonant (quả, quý), and a third vowel means a different syllable shape.
            if (before == 'q' || "aeiouy".indexOf(before) >= 0) return word;
        }
        String firstMarks = word.substring(starts[first] + 1, starts[first + 1]);
        String secondMarks = word.substring(starts[first + 1] + 1, starts[first + 2]);
        String marks = firstMarks + secondMarks;
        if (marks.length() != 1 || !isTone(marks.charAt(0))) return word;
        return word.substring(0, starts[first] + 1)
                + (onFirst ? marks : "")
                + word.charAt(starts[first + 1])
                + (onFirst ? "" : marks);
    }

    private static boolean isMark(char c) {
        return Character.getType(c) == Character.NON_SPACING_MARK;
    }

    private static boolean isTone(char c) {
        return c == '̀' || c == '́' || c == '̃' || c == '̉' || c == '̣';
    }
}
