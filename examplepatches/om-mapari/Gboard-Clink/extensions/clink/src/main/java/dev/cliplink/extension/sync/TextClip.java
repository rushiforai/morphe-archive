package dev.cliplink.extension.sync;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

/** Rules for text clips and for the ids in clip frames (spec sections 2 and 7.1). */
public final class TextClip {
    /** Largest text: 128 KiB in UTF-8. */
    public static final int MAX_TEXT_BYTES = 131072;
    public static final int MAX_CLIP_ID_CHARS = 64;
    public static final int DEVICE_ID_CHARS = 26;

    private TextClip() {
    }

    public static String sha256Hex(String text) {
        return Hashes.sha256Hex(text);
    }

    /** Number of bytes of the text in UTF-8. Counts without building the byte array. */
    public static int utf8Length(String text) {
        int bytes = 0;
        int length = text.length();
        for (int i = 0; i < length; i++) {
            char c = text.charAt(i);
            if (c < 0x80) {
                bytes += 1;
            } else if (c < 0x800) {
                bytes += 2;
            } else if (Character.isHighSurrogate(c) && i + 1 < length
                    && Character.isLowSurrogate(text.charAt(i + 1))) {
                bytes += 4;
                i++;
            } else if (Character.isSurrogate(c)) {
                bytes += 1; // A lone surrogate: the Java UTF-8 encoder writes '?'.
            } else {
                bytes += 3;
            }
        }
        return bytes;
    }

    /** True when the text is not empty and fits in 128 KiB of UTF-8. */
    public static boolean isSendable(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        // Each char gives at most 3 bytes, so a long string cannot pass. Check the length first.
        if ((long) text.length() * 3L < MAX_TEXT_BYTES) {
            return true;
        }
        return text.getBytes(StandardCharsets.UTF_8).length <= MAX_TEXT_BYTES;
    }

    /** A new clip id: UUID v4 in text form (36 characters). */
    public static String newClipId() {
        return UUID.randomUUID().toString();
    }

    public static boolean isValidClipId(String id) {
        return id != null && id.length() >= 1 && id.length() <= MAX_CLIP_ID_CHARS;
    }

    /** A device id has exactly 26 characters from the lowercase base32 alphabet a-z and 2-7. */
    public static boolean isValidDeviceId(String id) {
        if (id == null || id.length() != DEVICE_ID_CHARS) {
            return false;
        }
        for (int i = 0; i < id.length(); i++) {
            char c = id.charAt(i);
            boolean letter = c >= 'a' && c <= 'z';
            boolean digit = c >= '2' && c <= '7';
            if (!letter && !digit) {
                return false;
            }
        }
        return true;
    }
}
