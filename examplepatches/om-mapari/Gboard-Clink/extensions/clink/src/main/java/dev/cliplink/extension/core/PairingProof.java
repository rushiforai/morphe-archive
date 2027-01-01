package dev.cliplink.extension.core;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/** The two pairing proofs (section 6.4 of the protocol spec). The HMAC key is the secret S. */
public final class PairingProof {
    private PairingProof() {
    }

    /** {@code B64U(HMAC-SHA256(S, "clink-pair-v1|desktop|" + fpP + "|" + fpD + "|" + nonceD))} */
    public static String proofDesktop(byte[] secret, String fpPhone, String fpDesktop, String nonceD) {
        return mac(secret, "clink-pair-v1|desktop|" + fpPhone + "|" + fpDesktop + "|" + nonceD);
    }

    /** {@code B64U(HMAC-SHA256(S, "clink-pair-v1|phone|" + fpP + "|" + fpD + "|" + nonceD + "|" + nonceP))} */
    public static String proofPhone(byte[] secret, String fpPhone, String fpDesktop, String nonceD,
            String nonceP) {
        return mac(secret, "clink-pair-v1|phone|" + fpPhone + "|" + fpDesktop + "|" + nonceD + "|" + nonceP);
    }

    /** Compares two proofs in constant time for equal lengths. */
    public static boolean equal(String expected, String received) {
        return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                received.getBytes(StandardCharsets.UTF_8));
    }

    private static String mac(byte[] secret, String text) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret, "HmacSHA256"));
            return B64U.encode(mac.doFinal(text.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("HmacSHA256 is not available", e);
        }
    }
}
