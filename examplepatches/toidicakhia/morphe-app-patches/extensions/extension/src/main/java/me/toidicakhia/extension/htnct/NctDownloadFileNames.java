package me.toidicakhia.extension.htnct;

import android.content.Context;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * Builds a readable on-disk filename for downloaded NCT songs.
 */
public final class NctDownloadFileNames {
    private static final int MAX_PART_LENGTH = 80;
    private static final int MAX_EXTENSION_LENGTH = 8;
    private static final int MAX_FILENAME_BYTES = 255;
    private static final String ILLEGAL_CHARS = "\\/:*?\"<>|";

    private NctDownloadFileNames() {}

    /** The song in shared storage, or the copy in the app's private folder when only that one exists. */
    public static File existing(Context context, String folder, File shared) {
        File original = new File(new File(context.getFilesDir(), folder), shared.getName());
        return !shared.isFile() && original.isFile() ? original : shared;
    }

    /** {@code id} keeps songs with the same title, artist and quality apart. */
    public static String forSong(String originalName, String title, String artist, String quality, String id) {
        String fallback = originalName == null ? "" : originalName;
        String cleanTitle = sanitizePart(title);
        if (cleanTitle.isEmpty()) {
            return fallback;
        }

        String extension = extensionOf(fallback);
        if (!extension.isEmpty() && cleanTitle.toLowerCase(Locale.ROOT).endsWith(extension.toLowerCase(Locale.ROOT))) {
            cleanTitle = cleanTitle.substring(0, cleanTitle.length() - extension.length()).trim();
        }
        if (cleanTitle.isEmpty()) {
            return fallback;
        }

        StringBuilder name = new StringBuilder(cleanTitle);
        appendPart(name, artist);
        String cleanQuality = formatQuality(quality);
        String cleanId = sanitizePart(id);
        String suffix = (cleanQuality.isEmpty() ? "" : " - " + cleanQuality)
                + (cleanId.isEmpty() ? "" : " [" + cleanId + "]") + extension;
        int stemBudget = MAX_FILENAME_BYTES - utf8Length(suffix);
        return stemBudget < 4 ? fallback : trimToMaxBytes(name.toString(), stemBudget) + suffix;
    }

    private static int utf8Length(String value) {
        return value.getBytes(StandardCharsets.UTF_8).length;
    }

    private static String trimToMaxBytes(String value, int maxBytes) {
        if (maxBytes <= 0) {
            return "";
        }
        if (utf8Length(value) <= maxBytes) {
            return value;
        }
        int bytes = 0;
        int end = 0;
        int length = value.length();
        while (end < length) {
            int codePoint = value.codePointAt(end);
            int charCount = Character.charCount(codePoint);
            int cpBytes = utf8ByteCount(codePoint);
            if (bytes + cpBytes > maxBytes) {
                break;
            }
            bytes += cpBytes;
            end += charCount;
        }
        String trimmed = stripTrailingSeparators(value.substring(0, end));
        int cleanEnd = trimmed.length();
        while (cleanEnd > 0 && (trimmed.charAt(cleanEnd - 1) == ' ' || trimmed.charAt(cleanEnd - 1) == '.')) {
            cleanEnd--;
        }
        return stripTrailingSeparators(trimmed.substring(0, cleanEnd)).trim();
    }

    private static int utf8ByteCount(int codePoint) {
        if (codePoint <= 0x7F) {
            return 1;
        }
        if (codePoint <= 0x7FF) {
            return 2;
        }
        if (codePoint <= 0xFFFF) {
            return 3;
        }
        return 4;
    }

    private static String formatQuality(String quality) {
        String clean = sanitizePart(quality);
        if (clean.isEmpty()) {
            return clean;
        }
        String lower = clean.toLowerCase(Locale.ROOT);
        if (lower.endsWith("kbps") || lower.equals("lossless")) {
            return clean;
        }
        boolean numeric = true;
        for (int i = 0; i < clean.length(); i++) {
            char c = clean.charAt(i);
            if (c < '0' || c > '9') {
                numeric = false;
                break;
            }
        }
        return numeric ? clean + "kbps" : clean;
    }

    private static void appendPart(StringBuilder name, String value) {
        String part = sanitizePart(value);
        if (!part.isEmpty()) {
            name.append(" - ").append(part);
        }
    }

    private static String stripTrailingSeparators(String value) {
        int end = value.length();
        while (end >= 3 && value.substring(end - 3, end).equals(" - ")) {
            end -= 3;
        }
        return value.substring(0, end);
    }

    private static String extensionOf(String name) {
        int dot = name.lastIndexOf('.');
        if (dot <= 0 || dot == name.length() - 1) {
            return "";
        }
        String extension = name.substring(dot + 1);
        if (extension.length() > MAX_EXTENSION_LENGTH) {
            return "";
        }
        for (int i = 0; i < extension.length(); i++) {
            char c = extension.charAt(i);
            if (!((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9'))) {
                return "";
            }
        }
        return "." + extension;
    }

    private static String sanitizePart(String value) {
        if (value == null) {
            return "";
        }
        String trimmed = value.trim();
        StringBuilder out = new StringBuilder(Math.min(trimmed.length(), MAX_PART_LENGTH));
        boolean lastWasSpace = false;
        for (int i = 0; i < trimmed.length() && out.length() < MAX_PART_LENGTH; ) {
            int codePoint = trimmed.codePointAt(i);
            int charCount = Character.charCount(codePoint);
            boolean illegal = codePoint < 0x20 || ILLEGAL_CHARS.indexOf(codePoint) >= 0;
            if (illegal || Character.isWhitespace(codePoint)) {
                if (!lastWasSpace && out.length() > 0) {
                    out.append(' ');
                    lastWasSpace = true;
                }
            } else {
                if (out.length() + charCount > MAX_PART_LENGTH) {
                    break;
                }
                out.appendCodePoint(codePoint);
                lastWasSpace = false;
            }
            i += charCount;
        }
        int end = out.length();
        while (end > 0 && (out.charAt(end - 1) == ' ' || out.charAt(end - 1) == '.')) {
            end--;
        }
        String clean = out.substring(0, end).trim();
        if (clean.isEmpty() || clean.equals(".") || clean.equals("..")) {
            return "";
        }
        return clean;
    }
}
