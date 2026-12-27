package io.github.wunderwungiel.patches.eduvulcan.runtime;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.Arrays;
import javax.crypto.AEADBadTagException;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/** AES-GCM with the IV chosen by the provider, as Android Keystore requires. There is no unencrypted fallback. */
public final class SecretBox {
    private static final int IV = 12;
    private static final int TAG_BITS = 128;

    private SecretBox() { }

    public static byte[] seal(SecretKey key, String text) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, key);
        byte[] iv = cipher.getIV();
        if (iv == null || iv.length != IV) throw new GeneralSecurityException("Unexpected IV");
        byte[] encrypted = cipher.doFinal(text.getBytes(StandardCharsets.UTF_8));
        byte[] sealed = Arrays.copyOf(iv, IV + encrypted.length);
        System.arraycopy(encrypted, 0, sealed, IV, encrypted.length);
        return sealed;
    }

    /** True when the secret is lost for good, as with another key. A Keystore that is merely busy is no reason to give up. */
    public static boolean unreadable(Exception ex) {
        return ex instanceof AEADBadTagException || ex instanceof TruncatedException ||
            ex.getClass().getSimpleName().equals("KeyPermanentlyInvalidatedException");
    }

    private static final class TruncatedException extends GeneralSecurityException {
        TruncatedException() {
            super("Truncated secret");
        }
    }

    public static String open(SecretKey key, byte[] sealed) throws GeneralSecurityException {
        if (sealed.length < IV + TAG_BITS / 8) throw new TruncatedException();
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, sealed, 0, IV));
        return new String(cipher.doFinal(sealed, IV, sealed.length - IV), StandardCharsets.UTF_8);
    }
}
