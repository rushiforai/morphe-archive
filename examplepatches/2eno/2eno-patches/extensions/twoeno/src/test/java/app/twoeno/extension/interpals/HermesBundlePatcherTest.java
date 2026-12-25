package app.twoeno.extension.interpals;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.security.MessageDigest;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class HermesBundlePatcherTest {
    private static final byte[] HERMES_MAGIC = {(byte) 0xC6, 0x1F, (byte) 0xBC, 0x03, (byte) 0xC1, 0x03, 0x19, 0x1F};
    private static final byte[] SWIPER_DEFAULT = {0x11, 0x72, 0x03, 0x00, 0x00, 0x00, 0x05, 0x00, 0x00, 0x00};
    private static final int CACHE_TTL_MS = 6 * 60 * 60 * 1000;
    private static final int HEADER_SIZE = HERMES_MAGIC.length + 4;
    private static final byte[] AD_MARKER = "album_swiper_ad".getBytes();

    @Test
    void rejectsNonHermesInput() throws Exception {
        HermesBundlePatcher.Result result = HermesBundlePatcher.patch("plain old dex file".getBytes());
        assertNull(result.bundle);
        assertEquals("not a Hermes bundle", result.description);
    }

    @Test
    void rejectsBundleShorterThanHeaderAndFooter() throws Exception {
        HermesBundlePatcher.Result result = HermesBundlePatcher.patch(new byte[20]);
        assertNull(result.bundle);
        assertEquals("not a Hermes bundle", result.description);
    }

    @Test
    void rejectsUnsupportedBytecodeVersion() throws Exception {
        byte[] bundle = hermesBundle(97, concat(AD_MARKER, SWIPER_DEFAULT));
        HermesBundlePatcher.Result result = HermesBundlePatcher.patch(bundle);
        assertNull(result.bundle);
        assertEquals("Hermes bytecode version 97", result.description);
    }

    @Test
    void rejectsBundleWithoutAdMarker() throws Exception {
        byte[] bundle = hermesBundle(98, SWIPER_DEFAULT);
        HermesBundlePatcher.Result result = HermesBundlePatcher.patch(bundle);
        assertNull(result.bundle);
        assertEquals("no album_swiper_ad", result.description);
    }

    @Test
    void rejectsBundleWhereNothingIsFoundOnce() throws Exception {
        byte[] bundle = hermesBundle(98, AD_MARKER);
        HermesBundlePatcher.Result result = HermesBundlePatcher.patch(bundle);
        assertNull(result.bundle);
        assertEquals("swiper default found 0x, cache ttl 0x, expected once", result.description);
    }

    @Test
    void rejectsBundleWhereSwiperDefaultIsFoundTwice() throws Exception {
        byte[] bundle = hermesBundle(98, concat(AD_MARKER, SWIPER_DEFAULT, new byte[]{'f', 'i', 'l', 'l'}, SWIPER_DEFAULT));
        HermesBundlePatcher.Result result = HermesBundlePatcher.patch(bundle);
        assertNull(result.bundle);
        assertEquals("swiper default found 2x, cache ttl 0x, expected once", result.description);
    }

    @Test
    void patchesSwiperDefaultAndRecomputesFooterHash() throws Exception {
        byte[] body = concat(AD_MARKER, SWIPER_DEFAULT);
        byte[] bundle = hermesBundle(98, body);
        int swiperIndex = HEADER_SIZE + indexOf(body, SWIPER_DEFAULT);

        HermesBundlePatcher.Result result = HermesBundlePatcher.patch(bundle);

        assertNotNull(result.bundle);
        byte[] patched = result.bundle;
        assertEquals((byte) 0x21, patched[swiperIndex]);
        for (int i = 0; i < patched.length - 20; i++) {
            if (i == swiperIndex) continue;
            assertEquals(bundle[i], patched[i], "byte " + i);
        }
        assertFooterHashIsValid(patched);
        assertTrue(result.description.contains("swiper default @" + swiperIndex));
    }

    @Test
    void patchesCacheTtlAndRecomputesFooterHash() throws Exception {
        // LoadConstInt r0 <6h>
        byte[] ttlInstruction = concat(new byte[]{(byte) 0x8C, 0x00}, int32(CACHE_TTL_MS));
        byte[] body = concat(AD_MARKER, ttlInstruction);
        byte[] bundle = hermesBundle(98, body);
        int ttlIndex = HEADER_SIZE + indexOf(body, int32(CACHE_TTL_MS));

        HermesBundlePatcher.Result result = HermesBundlePatcher.patch(bundle);

        assertNotNull(result.bundle);
        byte[] patched = result.bundle;
        assertArrayEquals(int32(60 * 1000), Arrays.copyOfRange(patched, ttlIndex, ttlIndex + 4));
        assertFooterHashIsValid(patched);
        assertTrue(result.description.contains("cache ttl @" + ttlIndex));
    }

    /**
     * The bundle footer is the SHA-1 hash of everything before it.
     */
    private static void assertFooterHashIsValid(byte[] bundle) throws Exception {
        int hashOffset = bundle.length - 20;
        byte[] expected = MessageDigest.getInstance("SHA-1").digest(Arrays.copyOfRange(bundle, 0, hashOffset));
        assertArrayEquals(expected, Arrays.copyOfRange(bundle, hashOffset, bundle.length));
    }

    private static byte[] hermesBundle(int version, byte... body) {
        byte[] bundle = new byte[HEADER_SIZE + body.length + 20];
        System.arraycopy(HERMES_MAGIC, 0, bundle, 0, HERMES_MAGIC.length);
        System.arraycopy(int32(version), 0, bundle, HERMES_MAGIC.length, 4);
        System.arraycopy(body, 0, bundle, HEADER_SIZE, body.length);
        return bundle;
    }

    private static byte[] int32(int value) {
        return new byte[]{(byte) value, (byte) (value >> 8), (byte) (value >> 16), (byte) (value >> 24)};
    }

    private static int indexOf(byte[] haystack, byte[] needle) {
        for (int i = 0; i <= haystack.length - needle.length; i++) {
            if (Arrays.equals(Arrays.copyOfRange(haystack, i, i + needle.length), needle)) return i;
        }
        throw new AssertionError("pattern not found");
    }

    private static byte[] concat(byte[]... parts) {
        int length = 0;
        for (byte[] part : parts) length += part.length;
        byte[] out = new byte[length];
        int offset = 0;
        for (byte[] part : parts) {
            System.arraycopy(part, 0, out, offset, part.length);
            offset += part.length;
        }
        return out;
    }
}
