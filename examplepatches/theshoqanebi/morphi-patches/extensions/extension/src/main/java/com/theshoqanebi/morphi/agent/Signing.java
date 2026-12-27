package com.theshoqanebi.morphi.agent;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Locale;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/** Mirrors Data Explorer's lib/protocol/signing.dart. */
final class Signing {
    private static final SecureRandom RANDOM = new SecureRandom();

    private Signing() {}

    static String nonce() {
        byte[] bytes = new byte[16];
        RANDOM.nextBytes(bytes);
        return hex(bytes);
    }

    static String request(
            String secret, String method, String target, String time, String nonce, byte[] body) {
        return hex(
                hmac(
                        secret,
                        "request\n" + method + "\n" + target + "\n" + time + "\n" + nonce + "\n"
                                + sha256(body)));
    }

    static String response(String secret, String nonce, int status, byte[] body) {
        return hex(hmac(secret, "response\n" + nonce + "\n" + status + "\n" + sha256(body)));
    }

    static String pairingCode(String secret) {
        byte[] d = hmac(secret, "pairing-code");
        long number =
                ((d[0] & 0xffL) << 24 | (d[1] & 0xffL) << 16 | (d[2] & 0xffL) << 8 | d[3] & 0xffL)
                        % 1000000;
        String digits = String.format(Locale.ROOT, "%06d", number);
        return digits.substring(0, 3) + " " + digits.substring(3);
    }

    static boolean matches(String expected, String actual) {
        return actual != null
                && MessageDigest.isEqual(
                        expected.getBytes(StandardCharsets.UTF_8),
                        actual.getBytes(StandardCharsets.UTF_8));
    }

    private static byte[] hmac(String secret, String message) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return mac.doFinal(message.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String sha256(byte[] data) {
        try {
            return hex(MessageDigest.getInstance("SHA-256").digest(data));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String hex(byte[] bytes) {
        StringBuilder text = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            text.append(Character.forDigit(b >> 4 & 15, 16)).append(Character.forDigit(b & 15, 16));
        }
        return text.toString();
    }
}
