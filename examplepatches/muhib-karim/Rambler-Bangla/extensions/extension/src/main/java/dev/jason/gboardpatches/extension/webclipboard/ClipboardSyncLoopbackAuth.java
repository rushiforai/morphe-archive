package dev.jason.gboardpatches.extension.webclipboard;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

final class ClipboardSyncLoopbackAuth {
    static final String CHALLENGE_QUERY = "loopbackChallenge";
    static final String PROOF_FIELD = "loopbackProof";
    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final int MIN_TOKEN_LENGTH = 32;
    private static final int MAX_CHALLENGE_LENGTH = 128;

    private ClipboardSyncLoopbackAuth() {}

    static String proof(String token, String challenge) {
        if (!isUsableToken(token) || !isPrintableAscii(challenge, 1, MAX_CHALLENGE_LENGTH)) return "";
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(token.getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM));
            return hex(mac.doFinal(challenge.getBytes(StandardCharsets.UTF_8)));
        } catch (Throwable ignored) { return ""; }
    }

    static boolean proofMatches(String token, String challenge, String suppliedProof) {
        String expected = proof(token, challenge);
        return !expected.isEmpty() && suppliedProof != null && !suppliedProof.isEmpty()
                && MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8), suppliedProof.getBytes(StandardCharsets.UTF_8));
    }

    static boolean tokenMatches(String expectedToken, String suppliedToken) {
        return isUsableToken(expectedToken) && isUsableToken(suppliedToken)
                && MessageDigest.isEqual(expectedToken.getBytes(StandardCharsets.UTF_8), suppliedToken.getBytes(StandardCharsets.UTF_8));
    }

    static boolean isUsableToken(String token) {
        return isPrintableAscii(token, MIN_TOKEN_LENGTH, Integer.MAX_VALUE);
    }

    private static boolean isPrintableAscii(String value, int minLen, int maxLen) {
        if (value == null || value.length() < minLen || value.length() > maxLen) return false;
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c <= ' ' || c == '\u007f') return false;
        }
        return true;
    }

    static String hex(byte[] bytes) {
        StringBuilder b = new StringBuilder(bytes.length * 2);
        for (byte cur : bytes) {
            b.append(Character.forDigit((cur >> 4) & 0xF, 16)).append(Character.forDigit(cur & 0xF, 16));
        }
        return b.toString();
    }
}
