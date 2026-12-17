package app.zaxor.extension.zalo.vault.crypto;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.Arrays;
import java.util.Random;

import org.junit.Test;

public class VaultCryptoTest {
    private static byte[] hex(String value) {
        String clean = value.replace(" ", "");
        byte[] out = new byte[clean.length() / 2];
        for (int index = 0; index < out.length; index++) {
            out[index] = (byte) Integer.parseInt(clean.substring(2 * index, 2 * index + 2), 16);
        }
        return out;
    }

    private static byte[] filled(int length, int value) {
        byte[] out = new byte[length];
        Arrays.fill(out, (byte) value);
        return out;
    }

    @Test
    public void blake2bAbc() {
        assertArrayEquals(hex("ba80a53f981c4d0d6a2797b69f12f6e94c212f14685ac4b74b12bb6fdbffa2d1"
                + "7d87c5392aab792dc252d5de4533cc9518d38aa8dbf1925ab92386edd4009923"),
            Blake2b.hash(64, "abc".getBytes(StandardCharsets.US_ASCII)));
    }

    @Test
    public void blake2bEmpty() {
        assertArrayEquals(hex("786a02f742015903c6c6fd852552d272912f4740e15847618a86e217f71f5419"
                + "d25e1031afee585313896444934eb04b903a685b1448b755d56f701afe9be2ce"),
            Blake2b.hash(64, new byte[0]));
    }

    /** RFC 9106 section 5.3. */
    @Test
    public void argon2idRfcVector() {
        byte[] tag = Argon2id.hash(filled(32, 1), filled(16, 2), filled(8, 3), filled(12, 4), 3, 32, 4, 32);
        assertArrayEquals(hex("0d640df58d78766c08c037a34a8b53c9d01ef0452d75b65eb52520e96b01e659"), tag);
    }

    @Test
    public void streamRoundTripAtSegmentEdges() throws Exception {
        byte[] key = filled(32, 7);
        byte[] aad = "object-key".getBytes(StandardCharsets.UTF_8);
        int first = StreamingAead.FIRST_PLAINTEXT_SEGMENT;
        int full = StreamingAead.PLAINTEXT_SEGMENT;
        int[] sizes = { 0, 1, first - 1, first, first + 1, first + full, first + full + 5 };
        Random random = new Random(42);
        for (int size : sizes) {
            byte[] plain = new byte[size];
            random.nextBytes(plain);
            ByteArrayOutputStream sealed = new ByteArrayOutputStream();
            assertEquals(size, StreamingAead.encrypt(key, aad, new ByteArrayInputStream(plain), sealed));
            assertEquals("length for " + size, StreamingAead.ciphertextLength(size), sealed.size());
            ByteArrayOutputStream opened = new ByteArrayOutputStream();
            StreamingAead.decrypt(key, aad, new ByteArrayInputStream(sealed.toByteArray()), opened);
            assertArrayEquals(plain, opened.toByteArray());
        }
    }

    @Test
    public void streamRejectsWrongAadAndTruncation() throws Exception {
        byte[] key = filled(32, 9);
        byte[] plain = new byte[StreamingAead.FIRST_PLAINTEXT_SEGMENT + 100];
        ByteArrayOutputStream sealed = new ByteArrayOutputStream();
        StreamingAead.encrypt(key, "a".getBytes(StandardCharsets.UTF_8), new ByteArrayInputStream(plain), sealed);
        try {
            StreamingAead.decrypt(key, "b".getBytes(StandardCharsets.UTF_8),
                new ByteArrayInputStream(sealed.toByteArray()), new ByteArrayOutputStream());
            fail("wrong associated data accepted");
        } catch (GeneralSecurityException expected) {
            // expected
        }
        byte[] truncated = Arrays.copyOf(sealed.toByteArray(), StreamingAead.CIPHERTEXT_SEGMENT - StreamingAead.HEADER_SIZE
            + StreamingAead.HEADER_SIZE);
        try {
            StreamingAead.decrypt(key, "a".getBytes(StandardCharsets.UTF_8),
                new ByteArrayInputStream(truncated), new ByteArrayOutputStream());
            fail("truncated object accepted");
        } catch (GeneralSecurityException expected) {
            // expected: the remaining first segment is not flagged last, so its tag fails
        }
    }

    @Test
    public void hkdfRfc5869Case1() throws Exception {
        byte[] okm = StreamingAead.hkdf(filled(22, 0x0b), hex("000102030405060708090a0b0c"),
            hex("f0f1f2f3f4f5f6f7f8f9"), 42);
        assertArrayEquals(hex("3cb25f25faacd57a90434f64d0362f2a2d2d0a90cf1a5a4c5db02d56ecc4c5bf"
            + "34007208d5b887185865"), okm);
    }

    @Test
    public void rejectsInvalidWorkFactorsBeforeAllocatingMemory() {
        for (int[] params : new int[][]{{1, 32, Integer.MAX_VALUE, 32}, {1, 32, 1, 65},
                {11, 32, 1, 32}, {1, 65537, 1, 32}, {1, 7, 1, 32}}) {
            try {
                Argon2id.hash(new byte[16], new byte[16], params[0], params[1], params[2], params[3]);
                fail("Unbounded work factor");
            } catch (IllegalArgumentException expected) {
                assertEquals("invalid Argon2 parameters", expected.getMessage());
            }
        }
    }
}
