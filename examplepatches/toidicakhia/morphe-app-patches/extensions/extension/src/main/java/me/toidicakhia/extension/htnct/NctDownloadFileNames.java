package me.toidicakhia.extension.htnct;

import java.util.Locale;

/**
 * Builds a readable on-disk filename for downloaded NCT songs.
 */
public final class NctDownloadFileNames {
    private static final int MAX_PART_LENGTH = 80;
    private static final int MAX_EXTENSION_LENGTH = 8;
    private static final String ILLEGAL_CHARS = "\\/:*?\"<>|";

    private NctDownloadFileNames() {}

    public static String forSong(String originalName, String title, String artist, String quality) {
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
        appendPart(name, formatQuality(quality));
        return stripTrailingSeparators(name.toString()) + extension;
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
        for (int i = 0; i < trimmed.length() && out.length() < MAX_PART_LENGTH; i++) {
            char c = trimmed.charAt(i);
            boolean illegal = c < 0x20 || ILLEGAL_CHARS.indexOf(c) >= 0;
            if (illegal || Character.isWhitespace(c)) {
                if (!lastWasSpace && out.length() > 0) {
                    out.append(' ');
                    lastWasSpace = true;
                }
            } else {
                out.append(c);
                lastWasSpace = false;
            }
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
