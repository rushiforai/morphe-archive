package dev.zioyre.ramblercustomendpoint.text;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Text processing utilities for transcription results.
 */
public final class TextProcessor {
    private static final Pattern MULTIPLE_SPACES = Pattern.compile("\\s+");
    private static final Pattern TRAILING_PUNCTUATION = Pattern.compile("[.!?]+$");

    private TextProcessor() {}

    public static @NonNull String normalize(@NonNull String text) {
        String normalized = text.trim();
        normalized = MULTIPLE_SPACES.matcher(normalized).replaceAll(" ");
        return normalized;
    }

    public static @NonNull String capitalizeFirst(@NonNull String text) {
        if (text.isEmpty()) return text;
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }

    public static @NonNull String ensurePunctuation(@NonNull String text) {
        String normalized = normalize(text);
        if (!TRAILING_PUNCTUATION.matcher(normalized).find()) {
            return normalized + ".";
        }
        return normalized;
    }

    public static @NonNull String formatForInsertion(@NonNull String text, boolean capitalize, boolean punctuate) {
        String result = text;
        if (capitalize) result = capitalizeFirst(result);
        if (punctuate) result = ensurePunctuation(result);
        return result;
    }

    public static @NonNull String detectLanguage(@NonNull String text) {
        // Simple heuristic - in production use ML Kit or similar
        if (text.matches(".*[\\u4e00-\\u9fff].*")) return "zh";
        if (text.matches(".*[\\u3040-\\u309f\\u30a0-\\u30ff].*")) return "ja";
        if (text.matches(".*[\\uac00-\\ud7af].*")) return "ko";
        if (text.matches(".*[\\u0400-\\u04ff].*")) return "ru";
        if (text.matches(".*[\\u0600-\\u06ff].*")) return "ar";
        return "en";
    }

    public static boolean isEmpty(@Nullable String text) {
        return text == null || text.trim().isEmpty();
    }

    public static @NonNull String joinWithSpace(@Nullable String a, @Nullable String b) {
        if (isEmpty(a)) return b != null ? b : "";
        if (isEmpty(b)) return a;
        return a + " " + b;
    }
}