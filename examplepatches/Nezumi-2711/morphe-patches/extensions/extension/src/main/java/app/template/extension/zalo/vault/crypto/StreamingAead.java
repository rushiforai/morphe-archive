package app.template.extension.zalo.vault.crypto;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;

import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * Segmented AES-256-GCM with an HKDF-SHA256 derived per-object key, using the wire format of Tink's
 * {@code AES256_GCM_HKDF_1MB} streaming AEAD (so objects can also be read with Tink):
 * <pre>
 * header  = 0x28 || salt(32) || noncePrefix(7)
 * key     = HKDF-SHA256(ikm = master key, salt = salt, info = associated data, 32)
 * segment = AES-GCM(key, nonce = noncePrefix || int32be(index) || lastFlag, plaintext) incl. 16-byte tag
 * </pre>
 * Ciphertext segments are 1 MiB; the first one is shorter by the 40-byte header. Built on the
 * platform's own javax.crypto, so the extension needs no crypto library.
 */
public final class StreamingAead {
    private StreamingAead() { }

    static final int KEY_SIZE = 32;
    static final int NONCE_PREFIX = 7;
    static final int TAG_SIZE = 16;
    static final int HEADER_SIZE = 1 + KEY_SIZE + NONCE_PREFIX;
    public static final int CIPHERTEXT_SEGMENT = 1 << 20;
    static final int PLAINTEXT_SEGMENT = CIPHERTEXT_SEGMENT - TAG_SIZE;
    static final int FIRST_PLAINTEXT_SEGMENT = PLAINTEXT_SEGMENT - HEADER_SIZE;

    private static final SecureRandom RANDOM = new SecureRandom();

    /** Exact ciphertext size for a plaintext of {@code plaintextLength} bytes. */
    public static long ciphertextLength(long plaintextLength) {
        long segments = 1;
        if (plaintextLength > FIRST_PLAINTEXT_SEGMENT) {
            segments += (plaintextLength - FIRST_PLAINTEXT_SEGMENT + PLAINTEXT_SEGMENT - 1) / PLAINTEXT_SEGMENT;
        }
        return HEADER_SIZE + plaintextLength + segments * TAG_SIZE;
    }

    /** Encrypts all of {@code in} to {@code out}; returns the plaintext byte count. Does not close either stream. */
    public static long encrypt(byte[] masterKey, byte[] associatedData, InputStream in, OutputStream out)
            throws IOException, GeneralSecurityException {
        byte[] salt = new byte[KEY_SIZE];
        byte[] prefix = new byte[NONCE_PREFIX];
        RANDOM.nextBytes(salt);
        RANDOM.nextBytes(prefix);
        SecretKeySpec key = new SecretKeySpec(hkdf(masterKey, salt, associatedData, KEY_SIZE), "AES");
        out.write(HEADER_SIZE);
        out.write(salt);
        out.write(prefix);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        byte[] current = new byte[PLAINTEXT_SEGMENT];
        byte[] next = new byte[PLAINTEXT_SEGMENT];
        byte[] sealed = new byte[CIPHERTEXT_SEGMENT];
        int currentLength = readFully(in, current, FIRST_PLAINTEXT_SEGMENT);
        long total = currentLength;
        int index = 0;
        while (true) {
            int nextLength = currentLength < (index == 0 ? FIRST_PLAINTEXT_SEGMENT : PLAINTEXT_SEGMENT)
                ? 0 : readFully(in, next, PLAINTEXT_SEGMENT);
            boolean last = nextLength == 0;
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_SIZE * 8, nonce(prefix, index, last)));
            int sealedLength = cipher.doFinal(current, 0, currentLength, sealed, 0);
            out.write(sealed, 0, sealedLength);
            if (last) return total;
            byte[] swap = current;
            current = next;
            next = swap;
            currentLength = nextLength;
            total += nextLength;
            index++;
        }
    }

    /**
     * Decrypts {@code in} to {@code out}; returns the plaintext byte count. Throws on a wrong key,
     * tampering or truncation (a missing last segment fails the final tag check).
     */
    public static long decrypt(byte[] masterKey, byte[] associatedData, InputStream in, OutputStream out)
            throws IOException, GeneralSecurityException {
        byte[] header = new byte[HEADER_SIZE];
        if (readFully(in, header, HEADER_SIZE) != HEADER_SIZE || (header[0] & 0xFF) != HEADER_SIZE) {
            throw new GeneralSecurityException("bad ZVault object header");
        }
        byte[] salt = new byte[KEY_SIZE];
        byte[] prefix = new byte[NONCE_PREFIX];
        System.arraycopy(header, 1, salt, 0, KEY_SIZE);
        System.arraycopy(header, 1 + KEY_SIZE, prefix, 0, NONCE_PREFIX);
        SecretKeySpec key = new SecretKeySpec(hkdf(masterKey, salt, associatedData, KEY_SIZE), "AES");
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        byte[] current = new byte[CIPHERTEXT_SEGMENT];
        byte[] next = new byte[CIPHERTEXT_SEGMENT];
        byte[] plain = new byte[CIPHERTEXT_SEGMENT];
        int firstSize = CIPHERTEXT_SEGMENT - HEADER_SIZE;
        int currentLength = readFully(in, current, firstSize);
        long total = 0;
        int index = 0;
        while (true) {
            if (currentLength < TAG_SIZE) throw new GeneralSecurityException("truncated ZVault object");
            int nextLength = currentLength < (index == 0 ? firstSize : CIPHERTEXT_SEGMENT)
                ? 0 : readFully(in, next, CIPHERTEXT_SEGMENT);
            boolean last = nextLength == 0;
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_SIZE * 8, nonce(prefix, index, last)));
            int plainLength = cipher.doFinal(current, 0, currentLength, plain, 0);
            out.write(plain, 0, plainLength);
            total += plainLength;
            if (last) return total;
            byte[] swap = current;
            current = next;
            next = swap;
            currentLength = nextLength;
            index++;
        }
    }

    /**
     * The plaintext of the first segment only: {@code start} is the first {@link #CIPHERTEXT_SEGMENT} bytes of an
     * object, or all of it ({@code whole}) when it is not longer. Authenticated like {@link #decrypt}.
     */
    public static byte[] decryptStart(byte[] masterKey, byte[] associatedData, byte[] start, boolean whole)
            throws GeneralSecurityException {
        if (start.length < HEADER_SIZE + TAG_SIZE || (start[0] & 0xFF) != HEADER_SIZE) {
            throw new GeneralSecurityException("bad ZVault object header");
        }
        byte[] salt = Arrays.copyOfRange(start, 1, 1 + KEY_SIZE);
        byte[] prefix = Arrays.copyOfRange(start, 1 + KEY_SIZE, HEADER_SIZE);
        SecretKeySpec key = new SecretKeySpec(hkdf(masterKey, salt, associatedData, KEY_SIZE), "AES");
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_SIZE * 8, nonce(prefix, 0, whole)));
        return cipher.doFinal(start, HEADER_SIZE, start.length - HEADER_SIZE);
    }

    private static byte[] nonce(byte[] prefix, int index, boolean last) {
        byte[] nonce = new byte[NONCE_PREFIX + 5];
        System.arraycopy(prefix, 0, nonce, 0, NONCE_PREFIX);
        nonce[NONCE_PREFIX] = (byte) (index >>> 24);
        nonce[NONCE_PREFIX + 1] = (byte) (index >>> 16);
        nonce[NONCE_PREFIX + 2] = (byte) (index >>> 8);
        nonce[NONCE_PREFIX + 3] = (byte) index;
        nonce[NONCE_PREFIX + 4] = (byte) (last ? 1 : 0);
        return nonce;
    }

    /** RFC 5869 HKDF with HMAC-SHA256. */
    public static byte[] hkdf(byte[] ikm, byte[] salt, byte[] info, int length) throws GeneralSecurityException {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(salt == null || salt.length == 0 ? new byte[32] : salt, "HmacSHA256"));
        byte[] prk = mac.doFinal(ikm);
        mac.init(new SecretKeySpec(prk, "HmacSHA256"));
        byte[] out = new byte[length];
        byte[] block = new byte[0];
        int written = 0;
        for (int counter = 1; written < length; counter++) {
            mac.update(block);
            mac.update(info == null ? new byte[0] : info);
            mac.update((byte) counter);
            block = mac.doFinal();
            int take = Math.min(block.length, length - written);
            System.arraycopy(block, 0, out, written, take);
            written += take;
        }
        return out;
    }

    /** Reads until {@code length} bytes or end of stream; returns the count read. */
    public static int readFully(InputStream in, byte[] buffer, int length) throws IOException {
        int read = 0;
        while (read < length) {
            int count = in.read(buffer, read, length - read);
            if (count < 0) break;
            read += count;
        }
        return read;
    }
}
