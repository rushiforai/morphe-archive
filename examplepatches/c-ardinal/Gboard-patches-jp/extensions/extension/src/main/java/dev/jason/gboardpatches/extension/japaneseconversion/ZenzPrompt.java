package dev.jason.gboardpatches.extension.japaneseconversion;

/**
 * Builds zenz (v3) prompts: U+EE02, the committed text before the composition, U+EE00, the reading
 * in katakana, U+EE01. The model then writes the conversion and ends it with {@code </s>}.
 */
final class ZenzPrompt {
    static final char CONTEXT_TAG = '\uEE02';
    static final char INPUT_TAG = '\uEE00';
    static final char OUTPUT_TAG = '\uEE01';
    /** Characters of left context given to the model; more adds latency for little gain. */
    static final int MAX_CONTEXT = 40;

    private ZenzPrompt() {
    }

    static String build(String leftContext, String reading) {
        return CONTEXT_TAG + (leftContext == null ? "" : leftContext) + INPUT_TAG + toKatakana(reading)
                + OUTPUT_TAG;
    }

    /**
     * The committed text before the composition: {@code beforeCursor} without the composing text it
     * ends with, cut after the last line break and to the last {@link #MAX_CONTEXT} characters.
     */
    static String leftContext(String beforeCursor, String composing) {
        if (beforeCursor == null) {
            return "";
        }
        String text = beforeCursor;
        if (composing != null && !composing.isEmpty() && text.endsWith(composing)) {
            text = text.substring(0, text.length() - composing.length());
        }
        int lineBreak = Math.max(text.lastIndexOf('\n'), text.lastIndexOf('\r'));
        if (lineBreak >= 0) {
            text = text.substring(lineBreak + 1);
        }
        if (text.length() > MAX_CONTEXT) {
            int start = text.length() - MAX_CONTEXT;
            if (Character.isLowSurrogate(text.charAt(start))) {
                start++;
            }
            text = text.substring(start);
        }
        return text;
    }

    /** Katakana to hiragana; everything else unchanged. */
    static String toHiragana(String text) {
        if (text == null) {
            return "";
        }
        StringBuilder builder = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char value = text.charAt(i);
            builder.append(value >= '\u30A1' && value <= '\u30F6' ? (char) (value - 0x60) : value);
        }
        return builder.toString();
    }

    /** Hiragana to katakana; everything else unchanged. */
    static String toKatakana(String reading) {
        if (reading == null) {
            return "";
        }
        StringBuilder builder = new StringBuilder(reading.length());
        for (int i = 0; i < reading.length(); i++) {
            char value = reading.charAt(i);
            builder.append(value >= 'ぁ' && value <= 'ゖ' ? (char) (value + 0x60) : value);
        }
        return builder.toString();
    }

    /** True for a non-empty reading of hiragana and the long vowel mark, which Mozc is composing. */
    static boolean isReading(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        for (int i = 0; i < text.length(); i++) {
            char value = text.charAt(i);
            if (!((value >= 'ぁ' && value <= 'ゖ') || value == 'ー')) {
                return false;
            }
        }
        return true;
    }
}
