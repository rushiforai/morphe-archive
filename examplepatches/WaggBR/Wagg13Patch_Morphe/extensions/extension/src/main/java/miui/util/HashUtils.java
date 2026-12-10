package miui.util;

import java.security.MessageDigest;

public final class HashUtils {
    private HashUtils() {}

    // Used only by MAML scripts. Argument order (text, algorithm) was not confirmed against the
    // real framework class, so any failure yields null rather than a wrong hash.
    public static String getHash(String text, String algorithm) {
        try {
            byte[] digest = MessageDigest.getInstance(algorithm).digest(text.getBytes("UTF-8"));
            StringBuilder hex = new StringBuilder(digest.length * 2);
            for (byte b : digest) hex.append(String.format("%02x", b));
            return hex.toString();
        } catch (Exception e) {
            return null;
        }
    }
}
