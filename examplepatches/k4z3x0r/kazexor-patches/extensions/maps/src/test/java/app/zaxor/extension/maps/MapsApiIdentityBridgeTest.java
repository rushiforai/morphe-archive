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
import static org.junit.Assert.assertTrue;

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
        MapsApiIdentityBridge.clearSuppressedFinishForTest();
        MapsApiIdentityBridge.resetLocationRouterForTest(null);
        MapsApiIdentityBridge.resetAuthCompatForTest();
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

    @Test
    public void detectsUncertifiedDeviceActivityClassAndBoundsFollowUpFinishSuppression() {
        assertTrue(MapsApiIdentityBridge.isUncertifiedDeviceClassName(
                "com.google.android.gms.gmscompliance.ui.UncertifiedDeviceActivity"));
        assertTrue(MapsApiIdentityBridge.isUncertifiedDeviceClassName("UncertifiedDeviceActivity"));
        assertFalse(MapsApiIdentityBridge.isUncertifiedDeviceClassName("com.google.android.maps.MapsActivity"));
        assertFalse(MapsApiIdentityBridge.isUncertifiedDeviceClassName(null));
        assertFalse(MapsApiIdentityBridge.isUncertifiedDeviceIntent(null));

        // Non-Activity callers do not arm finish suppression; null activity never suppresses
        MapsApiIdentityBridge.recordBlockedUncertifiedLaunch("not-an-activity", 1_000L);
        assertFalse(MapsApiIdentityBridge.shouldSuppressFollowUpFinish(null, 1_100L));
    }

    @Test
    public void resolvesMicroGLocationActionsBackToOfficialGmsWithoutAffectingAuthOrOtherServices() {
        assertEquals(
                MapsApiIdentityBridge.OFFICIAL_LOCATION_SERVICE_ACTION,
                MapsApiIdentityBridge.resolveStockGmsLocationAction(
                        "app.revanced.android.location.internal.GoogleLocationManagerService.START"));
        assertEquals(
                MapsApiIdentityBridge.OFFICIAL_LOCATION_SERVICE_ACTION,
                MapsApiIdentityBridge.resolveStockGmsLocationAction(
                        "app.morphe.android.location.internal.GoogleLocationManagerService.START"));
        assertEquals(
                MapsApiIdentityBridge.OFFICIAL_LOCATION_SETTINGS_ACTION,
                MapsApiIdentityBridge.resolveStockGmsLocationAction(
                        "app.revanced.android.gms.location.settings.CHECK_SETTINGS"));

        // Official GMS action, auth/phenotype actions, and nulls must return null (no rewrite)
        assertEquals(null, MapsApiIdentityBridge.resolveStockGmsLocationAction(
                MapsApiIdentityBridge.OFFICIAL_LOCATION_SERVICE_ACTION));
        assertEquals(null, MapsApiIdentityBridge.resolveStockGmsLocationAction(
                "app.revanced.android.gms.auth.service.START"));
        assertEquals(null, MapsApiIdentityBridge.resolveStockGmsLocationAction(
                "app.revanced.android.gms.phenotype.service.START"));
        assertEquals(null, MapsApiIdentityBridge.resolveStockGmsLocationAction(null));
        assertEquals(null, MapsApiIdentityBridge.resolveStockGmsLocationAction(""));
    }

    @Test
    public void classifiesMaterial3AmoledTokensAndPreservesColoredAccents() {
        assertEquals(MapsThemeAndShapeEngine.TIER_PURE_BLACK,
                MapsThemeAndShapeEngine.classifyMaterial3ColorToken("geo_sys_color_surface"));
        assertEquals(MapsThemeAndShapeEngine.TIER_PURE_BLACK,
                MapsThemeAndShapeEngine.classifyMaterial3ColorToken("geo_sys_color_aqua_surface"));
        assertEquals(MapsThemeAndShapeEngine.TIER_PURE_BLACK,
                MapsThemeAndShapeEngine.classifyMaterial3ColorToken("gm3_sys_color_dark_background"));
        assertEquals(MapsThemeAndShapeEngine.TIER_CONTAINER,
                MapsThemeAndShapeEngine.classifyMaterial3ColorToken("geo_sys_color_surface_container"));
        assertEquals(MapsThemeAndShapeEngine.TIER_CONTAINER_HIGH,
                MapsThemeAndShapeEngine.classifyMaterial3ColorToken("gm3_sys_color_dark_surface_container_high"));
        assertEquals(MapsThemeAndShapeEngine.TIER_NONE,
                MapsThemeAndShapeEngine.classifyMaterial3ColorToken("gm3_ref_palette_primary40"));

        // Dark charcoal M3 grays (#131314, #1F1F1F) -> pure #FF000000
        assertEquals(0xFF000000, MapsThemeAndShapeEngine.remapDarkGreySurfaceColor(0xFF131314));
        assertEquals(0xFF000000, MapsThemeAndShapeEngine.remapDarkGreySurfaceColor(0xFF1F1F1F));
        // Elevated charcoal container (#282A2C) -> dark OLED container (non-zero, very dark)
        int elev = MapsThemeAndShapeEngine.remapDarkGreySurfaceColor(0xFF282A2C);
        assertTrue((elev & 0xFF) <= 0x20 && elev != 0);
        // Colorful buttons/pins/white surfaces MUST NOT be remapped
        assertEquals(0, MapsThemeAndShapeEngine.remapDarkGreySurfaceColor(0xFF14B8A6));
        assertEquals(0, MapsThemeAndShapeEngine.remapDarkGreySurfaceColor(0xFF1B6EF3));
        assertEquals(0, MapsThemeAndShapeEngine.remapDarkGreySurfaceColor(0xFFFFFFFF));

        // Material You dynamic tonal blending stays bounded and opaque
        int blended = MapsThemeAndShapeEngine.blendDynamicTonalSurface(0xFF0A0D10, 0xFF38BDF8, 0.06f);
        assertEquals(0xFF000000, blended & 0xFF000000);
        assertTrue((blended & 0xFF) > 0x10);
    }

    @Test
    public void recognizesOfflineMapStorageNamesAcrossDirectories() {
        assertTrue(MapsCommunityAlertsAndOfflineEngine.isOfflineStorageName("gmm_offline.db"));
        assertTrue(MapsCommunityAlertsAndOfflineEngine.isOfflineStorageName("offline_regions"));
        assertTrue(MapsCommunityAlertsAndOfflineEngine.isOfflineStorageName("rasta_tiles"));
        assertTrue(MapsCommunityAlertsAndOfflineEngine.isOfflineStorageName("geoxp_cache"));
        assertFalse(MapsCommunityAlertsAndOfflineEngine.isOfflineStorageName("shared_prefs"));
        assertFalse(MapsCommunityAlertsAndOfflineEngine.isOfflineStorageName(null));
    }

    @Test
    public void normalizesGenericHeaderStringPreservingExactReturnType() {
        Object pkgKey = new Object();
        Object certKey = new Object();
        MapsApiIdentityBridge.registerGrpcKeys(pkgKey, certKey);
        try {
            assertEquals(
                    MapsApiIdentityBridge.OFFICIAL_PACKAGE,
                    MapsApiIdentityBridge.normalizeGenericHeaderString(pkgKey, "com.google.android.apps.maps.x0r"));
            assertEquals(
                    MapsApiIdentityBridge.OFFICIAL_SHA1_UPPER,
                    MapsApiIdentityBridge.normalizeGenericHeaderString(certKey, "AABBCCDDEEFF00112233445566778899AABBCCDD"));
            assertEquals(
                    "untouched-value",
                    MapsApiIdentityBridge.normalizeGenericHeaderString("X-Other-Header", "untouched-value"));
        } finally {
            MapsApiIdentityBridge.clearSuppressedFinishForTest();
        }
    }

    @Test
    public void autoHealsMicrogProjectMismatchBySwappingPoisonedAuthToCachedMapsApiKey() {
        Object initStream = new Object();
        Object searchStream = new Object();
        Object surveyStream = new Object();
        Object gellerStream = new Object();

        String mapsUrl = "https://mobilemaps-pa-gz.googleapis.com:443/google.internal.mothership.maps.mobilemaps.search.v1.MobileMapsSearchService/Search";
        String surveyUrl = "https://feedback-pa.googleapis.com:443/google.internal.feedback.v1.SurveyService/Trigger";
        String gellerUrl = "https://geller-pa.googleapis.com:443/geller.oneplatform.GellerService/BatchSync";

        MapsApiIdentityBridge.registerCronetStreamBuilder(initStream, mapsUrl);
        MapsApiIdentityBridge.registerCronetStreamBuilder(searchStream, mapsUrl);
        MapsApiIdentityBridge.registerCronetStreamBuilder(surveyStream, surveyUrl);
        MapsApiIdentityBridge.registerCronetStreamBuilder(gellerStream, gellerUrl);

        // 1. Before any MicroG project-mismatch rejection, Authorization passes through untouched (normal GmsCore).
        assertFalse(MapsApiIdentityBridge.isMobileMapsOAuthFallbackActiveForTest());
        assertEquals("Bearer good_token",
                MapsApiIdentityBridge.rewriteCronetHeaderValue(searchStream, "authorization", "Bearer good_token"));
        assertEquals("authorization",
                MapsApiIdentityBridge.rewriteCronetHeaderName(searchStream, "authorization"));

        // 2. ClientParameters teaches Maps' official API key dynamically.
        String fakeMapsKey = "AIzaSyTestMapsOfficialKey0123456789";
        assertEquals(fakeMapsKey,
                MapsApiIdentityBridge.rewriteCronetHeaderValue(initStream, "x-goog-api-key", fakeMapsKey));

        // 3. Observing MicroG-RE v7.5.0 project-745476177629 rejection arms auto-healing fallback.
        MapsApiIdentityBridge.observeGrpcStatusDescription(
                "Mobile Maps Private API has not been used in project 745476177629 before or it is disabled.");
        assertTrue(MapsApiIdentityBridge.isMobileMapsOAuthFallbackActiveForTest());

        // 4. Subsequent mobilemaps-pa Search stream swaps poisoned Authorization -> x-goog-api-key.
        assertEquals(fakeMapsKey,
                MapsApiIdentityBridge.rewriteCronetHeaderValue(searchStream, "authorization", "Bearer poisoned_745476177629"));
        assertEquals("x-goog-api-key",
                MapsApiIdentityBridge.rewriteCronetHeaderName(searchStream, "authorization"));

        // 5. Survey stream that already sent x-goog-api-key neutralizes poisoned Authorization without duplicate key.
        assertEquals(fakeMapsKey,
                MapsApiIdentityBridge.rewriteCronetHeaderValue(surveyStream, "x-goog-api-key", fakeMapsKey));
        assertEquals("1",
                MapsApiIdentityBridge.rewriteCronetHeaderValue(surveyStream, "authorization", "Bearer poisoned_745476177629"));
        assertEquals("x-goog-maps-compat",
                MapsApiIdentityBridge.rewriteCronetHeaderName(surveyStream, "authorization"));

        // 6. Unrelated Google services (geller-pa) keep their OAuth Bearer token untouched.
        assertEquals("Bearer geller_token",
                MapsApiIdentityBridge.rewriteCronetHeaderValue(gellerStream, "authorization", "Bearer geller_token"));
        assertEquals("authorization",
                MapsApiIdentityBridge.rewriteCronetHeaderName(gellerStream, "authorization"));
    }
}
