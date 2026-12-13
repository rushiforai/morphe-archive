package io.github.sabopura.violatv.danmaku;

import java.util.regex.Pattern;

/**
 * Filters danmaku lines by whether they contain text, emotes/emojis, or both (modeled on PR #6129).
 * Custom emotes (Twitch, BetterTTV, FrankerFaceZ, 7TV) are identified by non-null piece URLs on [Line],
 * and Unicode emojis (including keycap sequences, U+FE0F presentation symbols, ZWJ sequences, modifiers,
 * and private-use code points) are detected in text pieces.
 */
public final class CommentFilter {
    public static final String ALL = "all";
    public static final String TEXT_ONLY = "text_only";
    public static final String EMOJI_ONLY = "emoji_only";
    private static final Pattern WHITESPACE_RUN = Pattern.compile("\\s+");

    private CommentFilter() {
    }

    /** Applies [mode] to [line]; returns the line to fly, or null when the filter drops it. */
    static Line apply(Line line, String mode) {
        if (line == null || mode == null || ALL.equals(mode)) return line;
        if (TEXT_ONLY.equals(mode)) {
            String text = stripUnicodeEmojis(textOf(line));
            if (text.isEmpty()) return null;
            Line only = new Line(false);
            only.piece(text, null);
            return only;
        }
        if (EMOJI_ONLY.equals(mode)) {
            return isEmojiOnly(line) ? line : null;
        }
        return line;
    }

    /** Applies [mode] to a plain preview sample [text] (for DanmakuPreview); returns null if dropped. */
    public static String preview(String text, String mode) {
        if (text == null || mode == null || ALL.equals(mode)) return text;
        if (TEXT_ONLY.equals(mode)) {
            String stripped = stripUnicodeEmojis(text);
            return stripped.isEmpty() ? null : stripped;
        }
        if (EMOJI_ONLY.equals(mode)) {
            boolean[] found = new boolean[1];
            return removeEmojis(text, found).isEmpty() && found[0] ? text : null;
        }
        return text;
    }

    /** Plain text of [line] with custom emotes replaced by spaces and whitespace collapsed. */
    static String textOf(Line line) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < line.texts.size(); i++) {
            out.append(line.urls.get(i) != null ? " " : line.texts.get(i));
        }
        return collapseWhitespace(out);
    }

    /** Whether [line] has at least one custom emote or Unicode emoji and no visible non-emoji text. */
    static boolean isEmojiOnly(Line line) {
        boolean hasEmoji = false;
        boolean[] found = new boolean[1];
        for (int i = 0; i < line.texts.size(); i++) {
            if (line.urls.get(i) != null) {
                hasEmoji = true;
            } else if (removeEmojis(line.texts.get(i), found).isEmpty()) {
                hasEmoji |= found[0];
            } else {
                return false;
            }
        }
        return hasEmoji;
    }

    /** Strips Unicode emojis and their modifiers/joiners from [text] and collapses whitespace. */
    static String stripUnicodeEmojis(String text) {
        return removeEmojis(text, null);
    }

    private static String removeEmojis(String text, boolean[] foundEmoji) {
        boolean hasEmoji = false;
        int length = text.length();
        StringBuilder out = new StringBuilder(length);
        for (int i = 0; i < length; ) {
            int keycapEnd = keycapSequenceEnd(text, i);
            if (keycapEnd > i) {
                hasEmoji = true;
                out.append(' ');
                i = keycapEnd;
                continue;
            }
            int cp = text.codePointAt(i);
            int next = i + Character.charCount(cp);
            if (isEmojiPresentationSymbol(cp, text, next)) {
                hasEmoji = true;
                out.append(' ');
                i = next + 1;
            } else if (isEmojiModifierOrJoiner(cp)) {
                i = next;
            } else if (isBaseEmoji(cp)) {
                hasEmoji = true;
                out.append(' ');
                i = next;
            } else {
                out.appendCodePoint(cp);
                i = next;
            }
        }
        if (foundEmoji != null) foundEmoji[0] = hasEmoji;
        return collapseWhitespace(out);
    }

    private static String collapseWhitespace(CharSequence text) {
        return WHITESPACE_RUN.matcher(text).replaceAll(" ").trim();
    }

    /** Matches keycap emoji sequences: [0-9#*] + optional U+FE0F + U+20E3. */
    private static int keycapSequenceEnd(String text, int start) {
        int length = text.length();
        char c = text.charAt(start);
        if (!((c >= '0' && c <= '9') || c == '#' || c == '*')) return -1;
        int pos = start + 1;
        if (pos < length && text.charAt(pos) == 0xFE0F) pos++;
        return pos < length && text.charAt(pos) == 0x20E3 ? pos + 1 : -1;
    }

    /** Matches text-default symbols explicitly given emoji presentation via U+FE0F. */
    private static boolean isEmojiPresentationSymbol(int cp, String text, int nextIndex) {
        if (nextIndex >= text.length() || text.charAt(nextIndex) != 0xFE0F) return false;
        return cp == 0x00A9 || cp == 0x00AE || cp == 0x2122 || cp == 0x2139
                || (cp >= 0x2194 && cp <= 0x2199)
                || cp == 0x21A9 || cp == 0x21AA
                || cp == 0x24C2
                || Character.getType(cp) == Character.OTHER_SYMBOL;
    }

    private static boolean isEmojiModifierOrJoiner(int cp) {
        return cp == 0x200D
                || cp == 0x20E3
                || (cp >= 0xFE00 && cp <= 0xFE0F)
                || (cp >= 0x1F3FB && cp <= 0x1F3FF)
                || (cp >= 0xE0020 && cp <= 0xE007F);
    }

    private static boolean isBaseEmoji(int cp) {
        return (cp >= 0x1F000 && cp <= 0x1FAFF)
                || (cp >= 0x2600 && cp <= 0x27BF)
                || (cp >= 0x231A && cp <= 0x231B)
                || cp == 0x2328 || cp == 0x23CF
                || (cp >= 0x23E9 && cp <= 0x23F3)
                || (cp >= 0x23F8 && cp <= 0x23FA)
                || (cp >= 0x25AA && cp <= 0x25AB)
                || cp == 0x25B6 || cp == 0x25C0
                || (cp >= 0x25FB && cp <= 0x25FE)
                || (cp >= 0x2934 && cp <= 0x2935)
                || (cp >= 0x2B05 && cp <= 0x2B07)
                || (cp >= 0x2B1B && cp <= 0x2B1C)
                || cp == 0x2B50 || cp == 0x2B55
                || cp == 0x203C || cp == 0x2049
                || cp == 0x3030 || cp == 0x303D
                || cp == 0x3297 || cp == 0x3299
                || Character.getType(cp) == Character.PRIVATE_USE;
    }
}
