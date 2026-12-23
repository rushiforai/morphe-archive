package org.local.x2;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.security.GeneralSecurityException;
import java.util.Arrays;
import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

/** Standalone host tests; no assertion flags or testing libraries required. */
public final class ArchiveTest {
    private static final char[] PASSWORD = " p\u00e4ss\u2603 ".toCharArray();
    private static final byte[] PAYLOAD = {0, 1, 2, -1, -128, 127, 0};
    private static final int HEADER = 37;
    private static final int TAG = 16;

    public static void main(String[] args) throws Exception {
        byte[] archive = encode(PAYLOAD);
        check(Arrays.equals(PAYLOAD, decode(archive)), "binary round trip");
        check(decode(encode(new byte[0])).length == 0, "empty payload");
        checkFormat(archive);
        checkMalformed(archive);
        checkPasswords(archive);
        checkLimits();
    }

    private static byte[] encode(byte[] payload) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream() {
            @Override public void close() {
                throw new AssertionError("closed caller output");
            }
        };
        char[] password = PASSWORD.clone();
        byte[] plaintext = payload.clone();
        Archive.write(out, password, plaintext);
        check(Arrays.equals(password, PASSWORD), "modified write password");
        check(Arrays.equals(plaintext, payload), "modified plaintext");
        return out.toByteArray();
    }

    private static byte[] decode(byte[] archive) throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(archive) {
            @Override public int read(byte[] bytes, int offset, int length) {
                return super.read(bytes, offset, Math.min(3, length));
            }

            @Override public void close() {
                throw new AssertionError("closed caller input");
            }
        };
        char[] password = PASSWORD.clone();
        try {
            return Archive.read(in, password);
        } finally {
            check(Arrays.equals(password, PASSWORD), "modified read password");
        }
    }

    private static void checkFormat(byte[] archive) throws Exception {
        check(archive.length == HEADER + PAYLOAD.length + TAG, "record size");
        ByteBuffer fields = ByteBuffer.wrap(archive);
        check(fields.getInt() == 0x58324152 && fields.get() == 1, "X2AR version 1");
        check(fields.getInt() == PAYLOAD.length, "length field");
        byte[] salt = new byte[16];
        byte[] nonce = new byte[12];
        fields.get(salt).get(nonce);
        byte[] second = encode(PAYLOAD);
        check(!Arrays.equals(salt, Arrays.copyOfRange(second, 9, 25)), "salt reuse");
        check(!Arrays.equals(nonce, Arrays.copyOfRange(second, 25, HEADER)), "nonce reuse");

        // Check wire compatibility independently of Archive.read, including all header AAD.
        PBEKeySpec spec = new PBEKeySpec(PASSWORD, salt, 600_000, 256);
        byte[] key = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec).getEncoded();
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key, "AES"), new GCMParameterSpec(128, nonce));
        cipher.updateAAD(archive, 0, HEADER);
        check(Arrays.equals(PAYLOAD, cipher.doFinal(archive, HEADER, archive.length - HEADER)),
                "independent v1 decryption");
    }

    private static void checkMalformed(byte[] archive) throws Exception {
        for (int size = 0; size < archive.length; size++) {
            byte[] truncated = Arrays.copyOf(archive, size);
            expect(IOException.class, () -> decode(truncated));
        }
        expect(IOException.class, () -> decode(Arrays.copyOf(archive, archive.length + 1)));
        for (int offset : new int[] {0, 4, 8, 9, 25, HEADER, archive.length - 1}) {
            byte[] changed = archive.clone();
            changed[offset] ^= 1; // magic, version, length, salt, nonce, ciphertext, tag
            expect(offset < 9 ? IOException.class : GeneralSecurityException.class,
                    () -> decode(changed));
        }
        for (int length : new int[] {-1, Archive.MAX_BYTES + 1, Integer.MAX_VALUE}) {
            byte[] changed = archive.clone();
            ByteBuffer.wrap(changed).putInt(5, length);
            ByteArrayInputStream in = new ByteArrayInputStream(changed);
            expect(IOException.class, () -> Archive.read(in, PASSWORD));
            check(in.available() == changed.length - HEADER, "read body despite invalid length");
        }
    }

    private static void checkPasswords(byte[] archive) throws Exception {
        expect(GeneralSecurityException.class,
                () -> Archive.read(new ByteArrayInputStream(archive), "wrong".toCharArray()));
        for (char[] password : new char[][] {null, new char[0]}) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            expect(GeneralSecurityException.class, () -> Archive.write(out, password, PAYLOAD));
            check(out.size() == 0, "wrote data with invalid password");
            expect(GeneralSecurityException.class,
                    () -> Archive.read(new ByteArrayInputStream(archive), password));
        }
    }

    private static void checkLimits() throws Exception {
        check(Archive.MAX_BYTES == 16 * 1024 * 1024, "16 MiB limit");
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        expect(IOException.class, () -> Archive.write(out, PASSWORD, new byte[Archive.MAX_BYTES + 1]));
        check(out.size() == 0, "wrote oversized payload");
        byte[] maximum = new byte[Archive.MAX_BYTES];
        maximum[maximum.length - 1] = 42;
        Archive.write(out, PASSWORD, maximum);
        byte[] result = Archive.read(new ByteArrayInputStream(out.toByteArray()), PASSWORD);
        check(Arrays.equals(maximum, result), "maximum payload round trip");
    }

    private interface Operation {
        void run() throws Exception;
    }

    private static void expect(Class<? extends Exception> type, Operation operation) throws Exception {
        try {
            operation.run();
        } catch (Exception e) {
            if (type.isInstance(e)) return;
            throw e;
        }
        throw new AssertionError("Expected " + type.getName());
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
