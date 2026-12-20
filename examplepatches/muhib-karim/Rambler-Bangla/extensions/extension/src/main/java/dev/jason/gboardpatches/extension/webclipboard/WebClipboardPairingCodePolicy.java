package dev.jason.gboardpatches.extension.webclipboard;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Locale;

/** Format rules for the Web Clipboard pairing code. */
public final class WebClipboardPairingCodePolicy {
    public static final int MIN_LENGTH = 4;
    public static final int MAX_LENGTH = 20;
    public static final int GENERATED_LENGTH = 4;
    private static final int GENERATED_CODE_BOUND = 10_000;
    private static final String OVERSIZED_ATTEMPT = "#oversized";

    private WebClipboardPairingCodePolicy() {}

    public static boolean isValid(String code) {
        if (code == null || code.length() < MIN_LENGTH || code.length() > MAX_LENGTH) return false;
        for (int i = 0; i < code.length(); i++) {
            char c = code.charAt(i);
            if (!((c >= '0' && c <= '9') || (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z'))) return false;
        }
        return true;
    }

    public static boolean isGeneratedFormat(String code) {
        if (code == null || code.length() != GENERATED_LENGTH) return false;
        for (int i = 0; i < GENERATED_LENGTH; i++) {
            if (code.charAt(i) < '0' || code.charAt(i) > '9') return false;
        }
        return true;
    }

    public static int advertisedLength(String code) { return isGeneratedFormat(code) ? GENERATED_LENGTH : 0; }

    public static String generate(SecureRandom random) {
        return String.format(Locale.US, "%04d", (random == null ? new SecureRandom() : random).nextInt(GENERATED_CODE_BOUND));
    }

    public static boolean matches(String expectedCode, String suppliedCode) {
        return isValid(expectedCode) && isValid(suppliedCode)
                && MessageDigest.isEqual(digest(expectedCode), digest(suppliedCode));
    }

    public static String attemptIdentity(String suppliedCode) {
        if (suppliedCode == null) return "";
        return suppliedCode.length() > MAX_LENGTH ? OVERSIZED_ATTEMPT : suppliedCode;
    }

    private static byte[] digest(String value) {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        try {
            return MessageDigest.getInstance("SHA-256").digest(bytes);
        } catch (Exception ignored) {
            byte[] padded = new byte[MAX_LENGTH + 1];
            System.arraycopy(bytes, 0, padded, 0, bytes.length);
            padded[MAX_LENGTH] = (byte) bytes.length;
            return padded;
        }
    }
}
