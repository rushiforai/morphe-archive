package org.local.x2;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.security.GeneralSecurityException;
import java.security.InvalidKeyException;
import java.security.SecureRandom;
import java.util.Arrays;
import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * One encrypted record per stream. The v1 header is ASCII "X2AR", version byte 1,
 * big-endian 32-bit plaintext length, 16-byte salt and 12-byte nonce. The entire
 * header is GCM associated data, followed on disk by ciphertext and a 16-byte tag.
 * The version fixes the algorithms and work factor; no parameters come from the file.
 */
public final class Archive {
    public static final int MAX_BYTES = 16 * 1024 * 1024;

    private static final int MAGIC = 0x58324152; // X2AR
    private static final byte VERSION = 1;
    private static final int SALT_BYTES = 16;
    private static final int NONCE_BYTES = 12;
    private static final int TAG_BYTES = 16;
    private static final int HEADER_BYTES = 4 + 1 + 4 + SALT_BYTES + NONCE_BYTES;
    private static final int ITERATIONS = 600_000;

    private Archive() {}

    /** Writes a complete archive without flushing or closing the caller's stream. */
    public static void write(OutputStream out, char[] passphrase, byte[] plaintext)
            throws IOException, GeneralSecurityException {
        checkPassphrase(passphrase);
        checkLength(plaintext.length);
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[SALT_BYTES];
        byte[] nonce = new byte[NONCE_BYTES];
        random.nextBytes(salt);
        random.nextBytes(nonce);
        byte[] header = ByteBuffer.allocate(HEADER_BYTES)
                .putInt(MAGIC).put(VERSION).putInt(plaintext.length)
                .put(salt).put(nonce).array();
        byte[] encrypted = crypt(Cipher.ENCRYPT_MODE, passphrase, salt, nonce, header, plaintext);
        out.write(header);
        out.write(encrypted);
    }

    /** Requires EOF after the tag and returns plaintext only after authentication. */
    public static byte[] read(InputStream in, char[] passphrase)
            throws IOException, GeneralSecurityException {
        checkPassphrase(passphrase);
        DataInputStream data = new DataInputStream(in);
        byte[] header = new byte[HEADER_BYTES];
        data.readFully(header);
        ByteBuffer fields = ByteBuffer.wrap(header);
        if (fields.getInt() != MAGIC || fields.get() != VERSION) {
            throw new IOException("Invalid or unsupported archive");
        }
        int length = fields.getInt();
        checkLength(length);
        byte[] salt = new byte[SALT_BYTES];
        byte[] nonce = new byte[NONCE_BYTES];
        fields.get(salt).get(nonce);

        byte[] encrypted = new byte[length + TAG_BYTES];
        data.readFully(encrypted);
        if (data.read() != -1) {
            throw new IOException("Trailing archive data");
        }
        return crypt(Cipher.DECRYPT_MODE, passphrase, salt, nonce, header, encrypted);
    }

    private static void checkPassphrase(char[] passphrase) throws InvalidKeyException {
        if (passphrase == null || passphrase.length == 0) {
            throw new InvalidKeyException("A nonempty passphrase is required");
        }
    }

    private static void checkLength(int length) throws IOException {
        if (length < 0 || length > MAX_BYTES) {
            throw new IOException("Invalid archive payload length");
        }
    }

    private static byte[] crypt(int mode, char[] passphrase, byte[] salt, byte[] nonce,
                                byte[] header, byte[] input) throws GeneralSecurityException {
        PBEKeySpec spec = new PBEKeySpec(passphrase, salt, ITERATIONS, 256);
        byte[] key = null;
        try {
            key = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(mode, new SecretKeySpec(key, "AES"), new GCMParameterSpec(TAG_BYTES * 8, nonce));
            cipher.updateAAD(header);
            return cipher.doFinal(input);
        } finally {
            spec.clearPassword();
            if (key != null) {
                Arrays.fill(key, (byte) 0);
            }
        }
    }
}
