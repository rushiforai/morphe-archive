package io.github.supsugam.extension;

import java.nio.charset.StandardCharsets;

/** Parses SFNT headers and name tables to identify TTF/OTF font format and display names. */
final class FontSfntParser {
    private static final int SFNT_HEADER_SIZE = 12;
    private static final int TABLE_RECORD_SIZE = 16;
    private static final int NAME_RECORD_SIZE = 12;

    private FontSfntParser() {
    }

    static FontFileUtils.FontData parseFont(byte[] bytes, String fallbackName) {
        if (bytes == null || bytes.length < SFNT_HEADER_SIZE) {
            return null;
        }
        String extension;
        String mimeType;
        String formatLabel;
        if (bytes[0] == 'O' && bytes[1] == 'T' && bytes[2] == 'T' && bytes[3] == 'O') {
            extension = "otf";
            mimeType = "font/otf";
            formatLabel = "OTF";
        } else if ((bytes[0] == 0x00 && bytes[1] == 0x01 && bytes[2] == 0x00 && bytes[3] == 0x00)
            || (bytes[0] == 't' && bytes[1] == 'r' && bytes[2] == 'u' && bytes[3] == 'e')) {
            extension = "ttf";
            mimeType = "font/ttf";
            formatLabel = "TTF";
        } else {
            return null;
        }

        String sfntName = extractSfntName(bytes);
        String chosen = (sfntName != null && !sfntName.isEmpty()) ? sfntName : fallbackName;
        return new FontFileUtils.FontData(bytes, sanitizeFileName(chosen), extension, mimeType, formatLabel);
    }

    private static String extractSfntName(byte[] data) {
        int numTables = readU16(data, 4);
        int nameOffset = -1;
        int nameLength = 0;
        for (int i = 0; i < numTables && SFNT_HEADER_SIZE + (i + 1) * TABLE_RECORD_SIZE <= data.length; i++) {
            int entry = SFNT_HEADER_SIZE + i * TABLE_RECORD_SIZE;
            if (data[entry] == 'n' && data[entry + 1] == 'a' && data[entry + 2] == 'm' && data[entry + 3] == 'e') {
                nameOffset = readI32(data, entry + 8);
                nameLength = readI32(data, entry + 12);
                break;
            }
        }
        if (nameOffset < 0 || nameOffset + 6 > data.length || nameOffset + nameLength > data.length) {
            return null;
        }
        int count = readU16(data, nameOffset + 2);
        int stringStorage = nameOffset + readU16(data, nameOffset + 4);
        String familyFallback = null;
        for (int i = 0; i < count && nameOffset + 6 + (i + 1) * NAME_RECORD_SIZE <= data.length; i++) {
            int rec = nameOffset + 6 + i * NAME_RECORD_SIZE;
            int platformId = readU16(data, rec);
            int nameId = readU16(data, rec + 6);
            int len = readU16(data, rec + 8);
            int strOff = stringStorage + readU16(data, rec + 10);
            if ((nameId != 4 && nameId != 1) || strOff < 0 || strOff + len > data.length || len <= 0) {
                continue;
            }
            String decoded = new String(
                data,
                strOff,
                len,
                (platformId == 0 || platformId == 3) ? StandardCharsets.UTF_16BE : StandardCharsets.ISO_8859_1
            ).trim();
            if (nameId == 4 && !decoded.isEmpty()) {
                return decoded;
            }
            if (familyFallback == null && !decoded.isEmpty()) {
                familyFallback = decoded;
            }
        }
        return familyFallback;
    }

    private static int readU16(byte[] b, int off) {
        return ((b[off] & 0xFF) << 8) | (b[off + 1] & 0xFF);
    }

    private static int readI32(byte[] b, int off) {
        return ((b[off] & 0xFF) << 24) | ((b[off + 1] & 0xFF) << 16)
            | ((b[off + 2] & 0xFF) << 8) | (b[off + 3] & 0xFF);
    }

    private static String sanitizeFileName(String raw) {
        String cleaned = raw == null ? "edits_font" : raw.replaceAll("[\\\\/:*?\"<>|]", "_").trim();
        return cleaned.isEmpty() ? "edits_font" : cleaned;
    }
}
