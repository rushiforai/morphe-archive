package dev.cliplink.extension.core;

import java.util.Base64;

/** Base64url without padding (RFC 4648 section 5). The decoder is strict. */
public final class B64U {
    private B64U() {
    }

    public static String encode(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /**
     * Decodes {@code text}. Padding, other alphabets, and non-canonical trailing bits are errors.
     *
     * @throws IllegalArgumentException if the text is not canonical base64url
     */
    public static byte[] decode(String text) {
        if (text.indexOf('=') >= 0) {
            throw new IllegalArgumentException("padding is not allowed");
        }
        byte[] decoded = Base64.getUrlDecoder().decode(text);
        if (!encode(decoded).equals(text)) {
            throw new IllegalArgumentException("not canonical");
        }
        return decoded;
    }

    /** Decodes {@code text} or returns null when it is not valid. */
    public static byte[] decodeOrNull(String text) {
        try {
            return decode(text);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
