/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;

import org.junit.After;
import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;

/**
 * Pure deterministic unit tests for {@link MapsApiIdentityBridge} (fixes #84 &amp; #85).
 */
public final class MapsApiIdentityBridgeTest {

    @After
    public void tearDown() {
        MapsApiIdentityBridge.setSelfCertsForTest();
        ZaxorMapsPrefs.MASTER_PAUSED = false;
    }

    @Test
    public void normalizesAndroidPackageAndCertHeadersAcrossCasesAndEvenWhenMasterPaused() {
        ZaxorMapsPrefs.MASTER_PAUSED = true;

        assertEquals(
                "com.google.android.apps.maps",
                MapsApiIdentityBridge.normalizeHeaderValue("X-Android-Package", "com.google.android.apps.maps.x0r"));
        assertEquals(
                "com.google.android.apps.maps",
                MapsApiIdentityBridge.normalizeHeaderValue("x-android-package", "com.google.android.apps.maps.x0r"));

        // Uppercase, lowercase, colon-separated SHA-1 and SHA-256
        assertEquals(
                MapsApiIdentityBridge.OFFICIAL_SHA1_UPPER,
                MapsApiIdentityBridge.normalizeHeaderValue("X-Android-Cert", "AABBCCDDEEFF00112233445566778899AABBCCDD"));
        assertEquals(
                MapsApiIdentityBridge.OFFICIAL_SHA1_LOWER,
                MapsApiIdentityBridge.normalizeHeaderValue("x-android-cert", "aabbccddeeff00112233445566778899aabbccdd"));
        assertEquals(
                MapsApiIdentityBridge.OFFICIAL_SHA1_COLON_UPPER,
                MapsApiIdentityBridge.normalizeHeaderValue("X-Android-Cert", "AA:BB:CC:DD:EE:FF:00:11:22:33:44:55:66:77:88:99:AA:BB:CC:DD"));
        assertEquals(
                MapsApiIdentityBridge.OFFICIAL_SHA256_LOWER,
                MapsApiIdentityBridge.normalizeHeaderValue("x-android-cert",
                        "00112233445566778899aabbccddeeff00112233445566778899aabbccddeeff"));
        assertEquals(
                MapsApiIdentityBridge.OFFICIAL_SHA1_UPPER,
                MapsApiIdentityBridge.normalizeHeaderValue("X-Android-Cert", null));

        // Non-auth headers must pass through untouched (exact same reference)
        String ua = "GoogleMaps/26.49";
        assertSame(ua, MapsApiIdentityBridge.normalizeHeaderValue("User-Agent", ua));
        assertSame(ua, MapsApiIdentityBridge.normalizeHeaderValue("X-Goog-Api-Client", ua));
        assertSame(ua, MapsApiIdentityBridge.normalizeHeaderValue(null, ua));
    }

    @Test
    public void selfCertMessageDigestReturnsOfficialMapsFingerprintsWithoutTouchingUnrelatedHashes() throws Exception {
        byte[] fakeSelfCertDer = "FAKE_RESIGNED_MAPS_CERT_DER_BYTES_0123456789".getBytes(StandardCharsets.UTF_8);
        byte[] unrelatedPayload = "normal-tile-cache-key".getBytes(StandardCharsets.UTF_8);
        MapsApiIdentityBridge.setSelfCertsForTest(fakeSelfCertDer);

        byte[] expectedSha1 = MapsApiIdentityBridge.decodeHex(MapsApiIdentityBridge.OFFICIAL_SHA1_LOWER);
        byte[] expectedSha256 = MapsApiIdentityBridge.decodeHex(MapsApiIdentityBridge.OFFICIAL_SHA256_LOWER);

        // 1. One-shot digest(byte[]) for SHA-1 and SHA-256
        MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
        assertArrayEquals(expectedSha1, MapsApiIdentityBridge.interceptDigestBytes(sha1, fakeSelfCertDer));

        MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
        assertArrayEquals(expectedSha256, MapsApiIdentityBridge.interceptDigestBytes(sha256, fakeSelfCertDer));

        // 2. Streaming update(byte[]) + digest()
        MessageDigest sha1Stream = MessageDigest.getInstance("SHA1");
        MapsApiIdentityBridge.interceptUpdateBytes(sha1Stream, fakeSelfCertDer);
        assertArrayEquals(expectedSha1, MapsApiIdentityBridge.interceptDigestFinal(sha1Stream));

        // 3. Slice update(byte[], off, len) + digest()
        byte[] padded = new byte[fakeSelfCertDer.length + 6];
        System.arraycopy(fakeSelfCertDer, 0, padded, 3, fakeSelfCertDer.length);
        MessageDigest sha1Slice = MessageDigest.getInstance("SHA-1");
        MapsApiIdentityBridge.interceptUpdateSlice(sha1Slice, padded, 3, fakeSelfCertDer.length);
        assertArrayEquals(expectedSha1, MapsApiIdentityBridge.interceptDigestFinal(sha1Slice));

        // 4. Multi-part stream starting with self cert + extra data MUST NOT be spoofed
        MessageDigest multiPart = MessageDigest.getInstance("SHA-1");
        MapsApiIdentityBridge.interceptUpdateBytes(multiPart, fakeSelfCertDer);
        MapsApiIdentityBridge.interceptUpdateBytes(multiPart, unrelatedPayload);
        byte[] multiResult = MapsApiIdentityBridge.interceptDigestFinal(multiPart);
        MessageDigest refMulti = MessageDigest.getInstance("SHA-1");
        refMulti.update(fakeSelfCertDer);
        refMulti.update(unrelatedPayload);
        assertArrayEquals(refMulti.digest(), multiResult);
        assertFalse(Arrays.equals(expectedSha1, multiResult));

        // 5. Unrelated data & reset() behave identically to stock MessageDigest
        MessageDigest normal = MessageDigest.getInstance("SHA-1");
        MapsApiIdentityBridge.interceptUpdateBytes(normal, fakeSelfCertDer);
        MapsApiIdentityBridge.interceptReset(normal);
        byte[] normalResult = MapsApiIdentityBridge.interceptDigestBytes(normal, unrelatedPayload);
        assertArrayEquals(MessageDigest.getInstance("SHA-1").digest(unrelatedPayload), normalResult);
    }
}
