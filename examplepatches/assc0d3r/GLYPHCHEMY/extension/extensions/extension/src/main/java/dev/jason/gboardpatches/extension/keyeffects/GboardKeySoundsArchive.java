package dev.jason.gboardpatches.extension.keyeffects;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/** Bounded parser for user-provided key-sound archives. */
public final class GboardKeySoundsArchive {
    public static final int MAX_ARCHIVE_BYTES = 12 * 1024 * 1024;
    public static final int MAX_ENTRY_COUNT = 128;
    public static final int MAX_AUDIO_FILE_BYTES = 512 * 1024;
    public static final int MAX_TOTAL_AUDIO_BYTES = 8 * 1024 * 1024;

    private GboardKeySoundsArchive() {
    }

    static Map<String, Map<String, byte[]>> read(byte[] archive, String displayName)
            throws IOException {
        if (archive == null || archive.length < 22 || archive.length > MAX_ARCHIVE_BYTES) {
            throw new IOException("Sound archive has an invalid size");
        }

        String fallbackPack = sanitizePackName(displayName);
        Map<String, Map<String, byte[]>> packs = new LinkedHashMap<>();
        int entriesRead = 0;
        int audioBytesRead = 0;
        try (ZipInputStream input = new ZipInputStream(new ByteArrayInputStream(archive))) {
            ZipEntry entry;
            while ((entry = input.getNextEntry()) != null) {
                if (++entriesRead > MAX_ENTRY_COUNT) {
                    throw new IOException("Sound archive contains too many entries");
                }
                String[] segments = safeSegments(entry.getName());
                if (entry.isDirectory()) {
                    continue;
                }
                if (segments.length == 0 || segments[0].equals("__MACOSX")) {
                    continue;
                }

                String fileName = segments[segments.length - 1];
                if (!GboardKeySoundsEngine.isSupportedAudioName(fileName)) {
                    continue;
                }
                String packName = segments.length > 1
                        ? sanitizePackName(segments[0])
                        : fallbackPack;
                String targetName = GboardKeySoundsEngine.normalizeRoleFilename(fileName);
                ByteArrayOutputStream output = new ByteArrayOutputStream();
                byte[] buffer = new byte[8192];
                int fileBytes = 0;
                int count;
                while ((count = input.read(buffer)) != -1) {
                    if (count == 0) {
                        continue;
                    }
                    fileBytes += count;
                    audioBytesRead += count;
                    if (fileBytes > MAX_AUDIO_FILE_BYTES
                            || audioBytesRead > MAX_TOTAL_AUDIO_BYTES) {
                        throw new IOException("Sound archive expands beyond the allowed size");
                    }
                    output.write(buffer, 0, count);
                }
                if (fileBytes == 0) {
                    continue;
                }

                Map<String, byte[]> files = packs.computeIfAbsent(
                        packName, ignored -> new LinkedHashMap<>());
                String roleName = roleName(targetName);
                for (String existingName : files.keySet()) {
                    if (roleName.equals(roleName(existingName))) {
                        throw new IOException("Sound archive contains duplicate key-role files");
                    }
                }
                if (files.putIfAbsent(targetName, output.toByteArray()) != null) {
                    throw new IOException("Sound archive contains duplicate key-role files");
                }
            }
        }
        return packs;
    }

    private static String roleName(String fileName) {
        int dot = fileName.lastIndexOf('.');
        return dot >= 0 ? fileName.substring(0, dot) : fileName;
    }

    private static String[] safeSegments(String rawName) throws IOException {
        if (rawName == null || rawName.isEmpty() || rawName.length() > 240) {
            throw new IOException("Sound archive contains an invalid entry path");
        }
        String normalized = rawName.replace('\\', '/');
        if (normalized.startsWith("/") || normalized.matches("^[A-Za-z]:.*")
                || normalized.indexOf('\0') >= 0) {
            throw new IOException("Sound archive contains an unsafe entry path");
        }
        String trimmed = normalized.endsWith("/")
                ? normalized.substring(0, normalized.length() - 1)
                : normalized;
        if (trimmed.isEmpty()) {
            throw new IOException("Sound archive contains an invalid entry path");
        }
        String[] segments = trimmed.split("/", -1);
        for (String segment : segments) {
            if (segment.isEmpty() || ".".equals(segment) || "..".equals(segment)) {
                throw new IOException("Sound archive contains an unsafe entry path");
            }
        }
        return segments;
    }

    private static String sanitizePackName(String raw) {
        if (raw == null) {
            return "Custom";
        }
        String cleaned = raw.trim();
        int dot = cleaned.lastIndexOf('.');
        if (dot > 0 && cleaned.toLowerCase(Locale.ROOT).endsWith(".zip")) {
            cleaned = cleaned.substring(0, dot);
        }
        cleaned = cleaned.replaceAll("[^a-zA-Z0-9а-яА-ЯёЁ _-]", "").trim();
        return cleaned.isEmpty() ? "Custom" : cleaned;
    }
}
