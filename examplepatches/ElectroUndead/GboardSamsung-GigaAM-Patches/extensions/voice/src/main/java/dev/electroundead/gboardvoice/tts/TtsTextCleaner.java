package dev.electroundead.gboardvoice.tts;

import java.util.regex.Pattern;

/**
 * Cleans text for natural TTS playback by removing URLs, Markdown syntax, and emoji symbols
 * while preserving letters, numbers, punctuation, and stress marks.
 */
public final class TtsTextCleaner {
    private static final Pattern MD_LINK = Pattern.compile("\\[([^\\]]+)\\]\\((https?://[^\\s)]+|www\\.[^\\s)]+)\\)");
    private static final Pattern URL_PATTERN = Pattern.compile("(?i)(?:https?://|www\\.)\\S+");
    private static final Pattern CODE_FENCE = Pattern.compile("```[\\s\\S]*?```");
    private static final Pattern INLINE_CODE = Pattern.compile("`([^`]+)`");
    private static final Pattern MD_EMPHASIS = Pattern.compile("(\\*\\*|__|~~|\\*)");
    private static final Pattern MD_LINE_PREFIX = Pattern.compile("(?m)^\\s*(?:#{1,6}\\s+|>+\\s*|[-*\u2022]\\s+)");
    private static final Pattern MULTI_SPACE = Pattern.compile("[ \\t]{2,}");
    private static final Pattern MULTI_NEWLINE = Pattern.compile("\\n{3,}");

    private TtsTextCleaner() {}

    /**
     * Cleans raw text for speech. Falls back to the original trimmed text if cleaning
     * would leave nothing to speak (e.g. a URL-only or emoji-only snippet).
     */
    public static String cleanForSpeech(String raw) {
        if (raw == null) return "";
        String original = raw.trim();
        if (original.isEmpty()) return "";

        String s = original;
        s = MD_LINK.matcher(s).replaceAll("$1");
        s = URL_PATTERN.matcher(s).replaceAll(" ");
        s = CODE_FENCE.matcher(s).replaceAll(" ");
        s = INLINE_CODE.matcher(s).replaceAll("$1");
        s = MD_LINE_PREFIX.matcher(s).replaceAll("");
        s = MD_EMPHASIS.matcher(s).replaceAll("");
        s = stripEmojis(s);
        s = MULTI_SPACE.matcher(s).replaceAll(" ");
        s = MULTI_NEWLINE.matcher(s).replaceAll("\n\n");
        s = s.trim();

        return s.isEmpty() ? original : s;
    }

    private static String stripEmojis(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        int len = s.length();
        int i = 0;
        while (i < len) {
            int cp = s.codePointAt(i);
            int charCount = Character.charCount(cp);
            if (!isEmojiCodePoint(cp)) {
                sb.appendCodePoint(cp);
            }
            i += charCount;
        }
        return sb.toString();
    }

    private static boolean isEmojiCodePoint(int cp) {
        if (cp == 0xFE0E || cp == 0xFE0F || cp == 0x200D || cp == 0x20E3) return true;
        if (cp >= 0x1F000 && cp <= 0x1FAFF) return true;
        if (cp >= 0x1F1E6 && cp <= 0x1F1FF) return true;
        if (cp >= 0x1F3FB && cp <= 0x1F3FF) return true;
        if (cp >= 0x2600 && cp <= 0x27BF) return true;
        if (cp >= 0x23E9 && cp <= 0x23FA) return true;
        return false;
    }
}
