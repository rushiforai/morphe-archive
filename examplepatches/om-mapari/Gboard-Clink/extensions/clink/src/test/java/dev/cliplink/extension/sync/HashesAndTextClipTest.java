package dev.cliplink.extension.sync;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import org.junit.Test;

public final class HashesAndTextClipTest {
    @Test
    public void sha256MatchesKnownValue() {
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
                Hashes.sha256Hex("abc".getBytes(StandardCharsets.UTF_8)));
        assertEquals(Hashes.sha256Hex("abc".getBytes(StandardCharsets.UTF_8)),
                TextClip.sha256Hex("abc"));
        byte[] data = {1, 2, 3, 4, 5};
        assertEquals(Hashes.sha256Hex(new byte[] {2, 3, 4}), Hashes.sha256Hex(data, 1, 3));
    }

    @Test
    public void hashValidation() {
        String good = Hashes.sha256Hex("x".getBytes(StandardCharsets.UTF_8));
        assertTrue(Hashes.isValidHash(good));
        assertFalse(Hashes.isValidHash(good.toUpperCase()));
        assertFalse(Hashes.isValidHash(good.substring(1)));
        assertFalse(Hashes.isValidHash(good + "0"));
        assertFalse(Hashes.isValidHash("g" + good.substring(1)));
        assertFalse(Hashes.isValidHash(null));
    }

    @Test
    public void prefixHasEightCharacters() {
        assertEquals("ba7816bf", Hashes.prefix8(Hashes.sha256Hex("abc".getBytes(StandardCharsets.UTF_8))));
        assertEquals("abc", Hashes.prefix8("abc"));
        assertEquals("none", Hashes.prefix8(null));
    }

    @Test
    public void utf8LengthMatchesTheEncoder() {
        String[] samples = {
            "", "plain", "caf\u00e9", "\u20ac uro", "emoji \uD83D\uDE00 end", "tab\there",
            "lone high \uD83D end", "lone low \uDE00 end", "\u4e2d\u6587",
        };
        for (String s : samples) {
            assertEquals(s, s.getBytes(StandardCharsets.UTF_8).length, TextClip.utf8Length(s));
        }
    }

    private static String repeat(String unit, int times) {
        char[] out = new char[unit.length() * times];
        for (int i = 0; i < times; i++) {
            unit.getChars(0, unit.length(), out, i * unit.length());
        }
        return new String(out);
    }

    @Test
    public void textSizeLimitIs128KiBOfUtf8() {
        assertFalse(TextClip.isSendable(null));
        assertFalse(TextClip.isSendable(""));
        assertTrue(TextClip.isSendable("a"));
        assertTrue(TextClip.isSendable(repeat("a", 131072)));
        assertFalse(TextClip.isSendable(repeat("a", 131073)));
        // The euro sign has 3 bytes. 43690 * 3 = 131070 bytes. 43691 * 3 = 131073 bytes.
        assertTrue(TextClip.isSendable(repeat("\u20ac", 43690)));
        assertFalse(TextClip.isSendable(repeat("\u20ac", 43691)));
        // Emoji have 4 bytes. 32768 * 4 = 131072 bytes.
        assertTrue(TextClip.isSendable(repeat("\uD83D\uDE00", 32768)));
        assertFalse(TextClip.isSendable(repeat("\uD83D\uDE00", 32769)));
    }

    @Test
    public void clipIdsAreUniqueAndValid() {
        String a = TextClip.newClipId();
        String b = TextClip.newClipId();
        assertNotEquals(a, b);
        assertTrue(TextClip.isValidClipId(a));
        assertEquals(36, a.length());
        assertEquals('4', a.charAt(14)); // UUID version 4
    }

    @Test
    public void clipIdLengthIsOneToSixtyFour() {
        assertFalse(TextClip.isValidClipId(null));
        assertFalse(TextClip.isValidClipId(""));
        assertTrue(TextClip.isValidClipId("x"));
        char[] sixtyFour = new char[64];
        Arrays.fill(sixtyFour, 'x');
        assertTrue(TextClip.isValidClipId(new String(sixtyFour)));
        assertFalse(TextClip.isValidClipId(new String(sixtyFour) + "x"));
    }

    @Test
    public void deviceIdIs26CharactersOfLowercaseBase32() {
        assertTrue(TextClip.isValidDeviceId(TestImages.DEVICE_A));
        assertTrue(TextClip.isValidDeviceId(TestImages.DEVICE_B));
        assertFalse(TextClip.isValidDeviceId(null));
        assertFalse(TextClip.isValidDeviceId(TestImages.DEVICE_A.substring(1)));
        assertFalse(TextClip.isValidDeviceId(TestImages.DEVICE_A.toUpperCase()));
        assertFalse(TextClip.isValidDeviceId("1" + TestImages.DEVICE_A.substring(1))); // 1 is not base32
        assertFalse(TextClip.isValidDeviceId("8" + TestImages.DEVICE_A.substring(1)));
    }
}
