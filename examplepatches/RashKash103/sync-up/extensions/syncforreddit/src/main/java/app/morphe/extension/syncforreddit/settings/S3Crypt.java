package app.morphe.extension.syncforreddit.settings;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;

import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * Encrypts a backup with a passphrase before it leaves the device, and decrypts one on the way
 * back.
 *
 * <p>The layout is a four-byte marker, a 16-byte salt, a 12-byte nonce, and AES-256-GCM over the
 * backup's JSON with the marker as associated data. The key is PBKDF2-HMAC-SHA256 over the
 * passphrase. The marker is what tells an encrypted backup from Sync's plain JSON, so a bucket
 * holding both restores either.
 *
 * <p><b>PBKDF2 is written out over {@code Mac}</b> rather than asked of {@code SecretKeyFactory},
 * because {@code PBKDF2WithHmacSHA256} is only in Android from API 26 and this app is offered
 * from 23. Lint cannot see that — an algorithm is a string — so it would throw
 * {@code NoSuchAlgorithmException} on exactly the devices nobody tests on. {@code HmacSHA256} and
 * {@code AES/GCM/NoPadding} are both there throughout the range.
 */
public final class S3Crypt {
    private static final byte[] MARKER = {'S', 'U', 'E', '1'};

    private static final int SALT = 16;
    private static final int NONCE = 12;
    private static final int TAG_BITS = 128;

    /**
     * Enough to make guessing slow while a restore on an old phone still takes about a second.
     * Changing it changes every key, so it is part of the format, not a tuning knob.
     */
    private static final int ROUNDS = 100_000;

    /** Thrown where the passphrase is not the one the backup was encrypted with. */
    public static final class WrongPassphrase extends Exception {
        WrongPassphrase() {
            super("The passphrase does not match the one this backup was encrypted with.");
        }
    }

    private S3Crypt() {}

    /** @return Whether these bytes are a backup this encrypted, rather than plain JSON. */
    public static boolean isEncrypted(byte[] data) {
        return data != null && data.length >= MARKER.length
                && Arrays.equals(Arrays.copyOf(data, MARKER.length), MARKER);
    }

    public static byte[] encrypt(byte[] plain, String passphrase) throws GeneralSecurityException {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[SALT];
        byte[] nonce = new byte[NONCE];
        random.nextBytes(salt);
        random.nextBytes(nonce);

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key(passphrase, salt), "AES"),
                new GCMParameterSpec(TAG_BITS, nonce));
        cipher.updateAAD(MARKER);
        byte[] sealed = cipher.doFinal(plain);

        byte[] out = new byte[MARKER.length + SALT + NONCE + sealed.length];
        System.arraycopy(MARKER, 0, out, 0, MARKER.length);
        System.arraycopy(salt, 0, out, MARKER.length, SALT);
        System.arraycopy(nonce, 0, out, MARKER.length + SALT, NONCE);
        System.arraycopy(sealed, 0, out, MARKER.length + SALT + NONCE, sealed.length);
        return out;
    }

    public static byte[] decrypt(byte[] data, String passphrase)
            throws GeneralSecurityException, WrongPassphrase {
        int header = MARKER.length + SALT + NONCE;
        if (!isEncrypted(data) || data.length < header + TAG_BITS / 8) {
            throw new GeneralSecurityException("Not an encrypted backup");
        }
        byte[] salt = Arrays.copyOfRange(data, MARKER.length, MARKER.length + SALT);
        byte[] nonce = Arrays.copyOfRange(data, MARKER.length + SALT, header);

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key(passphrase, salt), "AES"),
                new GCMParameterSpec(TAG_BITS, nonce));
        cipher.updateAAD(MARKER);
        try {
            return cipher.doFinal(data, header, data.length - header);
        } catch (javax.crypto.AEADBadTagException ex) {
            // The tag is the only thing that can say the key is wrong, and a wrong key is all
            // but always a wrong passphrase.
            throw new WrongPassphrase();
        }
    }

    /** PBKDF2-HMAC-SHA256 for a single 32-byte block, which is all AES-256 needs. */
    static byte[] key(String passphrase, byte[] salt) throws GeneralSecurityException {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(passphrase.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));

        mac.update(salt);
        mac.update(new byte[]{0, 0, 0, 1});
        byte[] u = mac.doFinal();
        byte[] out = u.clone();
        for (int round = 1; round < ROUNDS; round++) {
            u = mac.doFinal(u);
            for (int at = 0; at < out.length; at++) {
                out[at] ^= u[at];
            }
        }
        return out;
    }
}
