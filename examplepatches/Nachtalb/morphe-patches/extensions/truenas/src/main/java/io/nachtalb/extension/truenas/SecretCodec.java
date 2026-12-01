package io.nachtalb.extension.truenas;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.Arrays;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/** AES-GCM text codec. Stored form: PREFIX + base64(iv || ciphertext). */
final class SecretCodec {
    static final String PREFIX = "enc1:";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int IV_BYTES = 12;
    private static final int TAG_BITS = 128;

    private SecretCodec() {
    }

    static boolean isEncrypted(String stored) {
        return stored.startsWith(PREFIX);
    }

    static String encrypt(SecretKey key, String plain) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        // The Android Keystore refuses caller-supplied IVs, so the cipher makes its own.
        cipher.init(Cipher.ENCRYPT_MODE, key);
        byte[] iv = cipher.getIV();
        if (iv.length != IV_BYTES) throw new GeneralSecurityException("Unexpected IV length " + iv.length);
        byte[] encrypted = cipher.doFinal(plain.getBytes(StandardCharsets.UTF_8));
        byte[] out = Arrays.copyOf(iv, iv.length + encrypted.length);
        System.arraycopy(encrypted, 0, out, iv.length, encrypted.length);
        return PREFIX + Base64.getEncoder().encodeToString(out);
    }

    static String decrypt(SecretKey key, String stored) throws GeneralSecurityException {
        byte[] in;
        try {
            in = Base64.getDecoder().decode(stored.substring(PREFIX.length()));
        } catch (IllegalArgumentException e) {
            throw new GeneralSecurityException(e);
        }
        if (in.length < IV_BYTES) throw new GeneralSecurityException("Truncated value");
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, in, 0, IV_BYTES));
        return new String(cipher.doFinal(in, IV_BYTES, in.length - IV_BYTES), StandardCharsets.UTF_8);
    }
}
