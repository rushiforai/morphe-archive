package dev.cliplink.extension.core;

import java.security.SecureRandom;

/** Device ID: 128 random bits as 26 lowercase base32 characters. */
public final class DeviceIds {
    private DeviceIds() {
    }

    public static String generate(SecureRandom random) {
        byte[] bytes = new byte[16];
        random.nextBytes(bytes);
        return Base32.encodeLower(bytes);
    }

    /** Same rule as the Rust reference: 26 characters, each a-z or 2-7. */
    public static boolean isValid(String id) {
        if (id == null || id.length() != Limits.DEVICE_ID_CHARS) {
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
