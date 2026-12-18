package me.toidicakhia.extension.shared;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class CertSpoofTest {
    private static final byte[] EXPECTED_SHA1 = new byte[]{
            (byte) 0xa2, (byte) 0xfc, (byte) 0x9d, (byte) 0xb5,
            (byte) 0xa6, (byte) 0xa9, (byte) 0xfe, (byte) 0x2e,
            (byte) 0x36, (byte) 0x94, (byte) 0xa3, (byte) 0x3c,
            (byte) 0xf3, (byte) 0x2a, (byte) 0xaa, (byte) 0x99,
            (byte) 0x41, (byte) 0xfd, (byte) 0x5a, (byte) 0x1d,
    };

    @Test
    void sha1FromHexDecodesLowercaseAndUppercaseHex() {
        assertArrayEquals(
                EXPECTED_SHA1,
                CertSpoof.sha1FromHex("a2fc9db5a6a9fe2e3694a33cf32aaa9941fd5a1d")
        );
        assertArrayEquals(
                EXPECTED_SHA1,
                CertSpoof.sha1FromHex("A2FC9DB5A6A9FE2E3694A33CF32AAA9941FD5A1D")
        );
    }

    @Test
    void sha1FromHexRejectsNullAndInvalidLength() {
        assertThrows(IllegalArgumentException.class, () -> CertSpoof.sha1FromHex(null));
        assertThrows(IllegalArgumentException.class, () -> CertSpoof.sha1FromHex(""));
        assertThrows(IllegalArgumentException.class, () -> CertSpoof.sha1FromHex("a2fc9db5a6a9fe2e"));
        assertThrows(
                IllegalArgumentException.class,
                () -> CertSpoof.sha1FromHex("a2fc9db5a6a9fe2e3694a33cf32aaa9941fd5a1d00")
        );
    }

    @Test
    void sha1FromHexRejectsNonHexCharacters() {
        assertThrows(
                IllegalArgumentException.class,
                () -> CertSpoof.sha1FromHex("zzfc9db5a6a9fe2e3694a33cf32aaa9941fd5a1d")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> CertSpoof.sha1FromHex("a2fc9db5a6a9fe2e3694a33cf32aaa9941fd5a1g")
        );
    }
}
