package dev.cliplink.extension.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import org.junit.Test;

public class EncodingTest {
    @Test
    public void base32MatchesRfc4648Vectors() {
        assertEquals("", Base32.encodeLower(new byte[0]));
        assertEquals("my", Base32.encodeLower("f".getBytes(StandardCharsets.US_ASCII)));
        assertEquals("mzxq", Base32.encodeLower("fo".getBytes(StandardCharsets.US_ASCII)));
        assertEquals("mzxw6", Base32.encodeLower("foo".getBytes(StandardCharsets.US_ASCII)));
        assertEquals("mzxw6yq", Base32.encodeLower("foob".getBytes(StandardCharsets.US_ASCII)));
        assertEquals("mzxw6ytb", Base32.encodeLower("fooba".getBytes(StandardCharsets.US_ASCII)));
        assertEquals("mzxw6ytboi", Base32.encodeLower("foobar".getBytes(StandardCharsets.US_ASCII)));
    }

    @Test
    public void base32OfSixteenBytesHasTwentySixCharacters() {
        assertEquals(26, Base32.encodeLower(new byte[16]).length());
        assertEquals("aaaaaaaaaaaaaaaaaaaaaaaaaa", Base32.encodeLower(new byte[16]));
    }

    @Test
    public void generatedDeviceIdsAreValidAndDifferent() {
        SecureRandom random = new SecureRandom();
        String a = DeviceIds.generate(random);
        String b = DeviceIds.generate(random);
        assertTrue(DeviceIds.isValid(a));
        assertTrue(DeviceIds.isValid(b));
        assertFalse(a.equals(b));
    }

    @Test
    public void deviceIdValidationMatchesTheRule() {
        assertTrue(DeviceIds.isValid("mfrggzdfmztwq2lknnwg23tpoa"));
        assertFalse(DeviceIds.isValid(null));
        assertFalse(DeviceIds.isValid(""));
        assertFalse(DeviceIds.isValid("mfrggzdfmztwq2lknnwg23tpo")); // 25
        assertFalse(DeviceIds.isValid("mfrggzdfmztwq2lknnwg23tpoaa")); // 27
        assertFalse(DeviceIds.isValid("MFRGGZDFMZTWQ2LKNNWG23TPOA")); // upper case
        assertFalse(DeviceIds.isValid("mfrggzdfmztwq1lknnwg23tpoa")); // digit 1
        assertFalse(DeviceIds.isValid("mfrggzdfmztwq8lknnwg23tpoa")); // digit 8
    }

    @Test
    public void b64uRoundTripsWithoutPadding() {
        byte[] data = "0123456789abcdef".getBytes(StandardCharsets.US_ASCII);
        assertEquals("MDEyMzQ1Njc4OWFiY2RlZg", B64U.encode(data));
        assertEquals(16, B64U.decode("MDEyMzQ1Njc4OWFiY2RlZg").length);
    }

    @Test
    public void b64uDecoderIsStrict() {
        assertNull(B64U.decodeOrNull("MDEyMzQ1Njc4OWFiY2RlZg==")); // padding
        assertNull(B64U.decodeOrNull("MDEyMzQ1Njc4OWFiY2RlZh")); // non-canonical trailing bits
        assertNull(B64U.decodeOrNull("MDEy+zQ1Njc4OWFiY2RlZg")); // standard alphabet
        assertNull(B64U.decodeOrNull("MDEy zQ1Njc4OWFiY2RlZg")); // space
        try {
            B64U.decode("a");
            fail();
        } catch (IllegalArgumentException expected) {
            // ok
        }
    }

    @Test
    public void hexHelpers() {
        assertEquals("00ff10", Hex.encode(new byte[] {0, (byte) 0xff, 0x10}));
        assertEquals("e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
                Hex.sha256Hex(new byte[0]));
        assertEquals(Hex.sha256Hex("abc".getBytes(StandardCharsets.UTF_8)), Hex.sha256HexOfText("abc"));
        assertTrue(Hex.isValid256(Hex.sha256Hex(new byte[0])));
        assertFalse(Hex.isValid256(Hex.sha256Hex(new byte[0]).toUpperCase()));
        assertFalse(Hex.isValid256("abc"));
        assertFalse(Hex.isValid256(null));
        assertFalse(Hex.isValid256("g" + Hex.sha256Hex(new byte[0]).substring(1)));
    }

    @Test
    public void percentCodecEncodesEverythingExceptUnreserved() {
        assertEquals("My%20PC", PercentCodec.encode("My PC"));
        assertEquals("A-z_0.9~", PercentCodec.encode("A-z_0.9~"));
        assertEquals("%C3%A9", PercentCodec.encode("\u00e9"));
        assertEquals("%F0%9F%99%82", PercentCodec.encode("\uD83D\uDE42"));
        assertEquals("%26%3D%25", PercentCodec.encode("&=%"));
    }

    @Test
    public void percentCodecDecodes() {
        assertEquals("My PC", PercentCodec.decode("My%20PC"));
        assertEquals("My PC", PercentCodec.decode("My%20pc".replace("pc", "PC")));
        assertEquals("\u00e9", PercentCodec.decode("%c3%A9"));
        assertEquals("\uD83D\uDE42", PercentCodec.decode("%F0%9F%99%82"));
        assertEquals("", PercentCodec.decode(""));
    }

    @Test
    public void percentCodecRejectsBadInput() {
        String[] bad = {"%", "%2", "%zz", "abc%2", "%C3", "%FF", "caf\u00e9"};
        for (String text : bad) {
            try {
                PercentCodec.decode(text);
                fail("accepted: " + text);
            } catch (IllegalArgumentException expected) {
                // ok
            }
        }
    }

    @Test
    public void percentCodecRoundTripsText() {
        String name = "Dhiraj's PC \u00fc \uD83D\uDE42 & 100%";
        assertEquals(name, PercentCodec.decode(PercentCodec.encode(name)));
    }
}
