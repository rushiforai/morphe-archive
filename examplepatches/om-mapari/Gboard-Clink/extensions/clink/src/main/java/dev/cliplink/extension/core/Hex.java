package dev.cliplink.extension.core;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/** Hex and SHA-256 helpers. All hex text is lowercase. */
public final class Hex {
    private static final char[] DIGITS = "0123456789abcdef".toCharArray();

    private Hex() {
    }

    public static String encode(byte[] bytes) {
        char[] out = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            out[i * 2] = DIGITS[(bytes[i] >> 4) & 0x0f];
            out[i * 2 + 1] = DIGITS[bytes[i] & 0x0f];
        }
        return new String(out);
    }

    /** True when {@code text} is 64 lowercase hex characters (a SHA-256 value). */
    public static boolean isValid256(String text) {
        if (text == null || text.length() != 64) {
            return false;
        }
        for (int i = 0; i < 64; i++) {
            char c = text.charAt(i);
            boolean digit = c >= '0' && c <= '9';
            boolean lower = c >= 'a' && c <= 'f';
            if (!digit && !lower) {
                return false;
            }
        }
        return true;
    }

    public static byte[] sha256(byte[] data) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(data);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }

    /** SHA-256 of {@code data} as 64 lowercase hex characters. */
    public static String sha256Hex(byte[] data) {
        return encode(sha256(data));
    }

    /** SHA-256 of the UTF-8 bytes of {@code text}. This is the clip hash of a text clip. */
    public static String sha256HexOfText(String text) {
        return sha256Hex(text.getBytes(StandardCharsets.UTF_8));
    }
}
