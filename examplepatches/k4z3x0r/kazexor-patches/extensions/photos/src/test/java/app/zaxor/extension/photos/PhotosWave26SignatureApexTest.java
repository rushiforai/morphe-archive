/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/photos/src/test/java/app/zaxor/extension/photos/PhotosWave26SignatureApexTest.java
// Java / JUnit 4 / Unit tests for Wave 26 Signature Exclusive Photos Engines

package app.zaxor.extension.photos;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class PhotosWave26SignatureApexTest {

    @Before
    public void setUp() {
        PhotosSettings.resetForTesting(null);
    }

    @After
    public void tearDown() {
        PhotosSettings.resetForTesting(null);
    }

    @Test
    public void graceWindowDefersOnlyRecentCaptures() {
        long now = 1_797_200_000_000L;
        assertTrue(PhotosWave26SignatureEngine.shouldDeferByGraceWindow(now - 10 * 60_000L, now, 60));
        assertFalse(PhotosWave26SignatureEngine.shouldDeferByGraceWindow(now - 90 * 60_000L, now, 60));
        assertFalse(PhotosWave26SignatureEngine.shouldDeferByGraceWindow(now - 5 * 60_000L, now, 0));
    }

    @Test
    public void shareProfileNormalizationIsSafe() {
        assertEquals("privacy_scrub", PhotosWave26SignatureEngine.normalizeShareProfile("privacy_scrub"));
        assertEquals("compact_2mb", PhotosWave26SignatureEngine.normalizeShareProfile("compact_2mb"));
        assertEquals("copyright_stamp", PhotosWave26SignatureEngine.normalizeShareProfile("copyright_stamp"));
        assertEquals("original", PhotosWave26SignatureEngine.normalizeShareProfile("unknown_value"));
        assertEquals("original", PhotosWave26SignatureEngine.normalizeShareProfile(null));
    }

    @Test
    public void filenameExifDateRestorerParsesPixelScreenshotAndZalo() {
        assertEquals("2026:12:14 05:30:22",
                PhotosWave26SignatureEngine.parseExifDateFromFilename("PXL_20261214_053022.jpg"));
        assertEquals("2025:08:19 14:22:09",
                PhotosWave26SignatureEngine.parseExifDateFromFilename("Screenshot_2025-08-19-14-22-09.png"));
        assertEquals("2024:02:29 10:15:00",
                PhotosWave26SignatureEngine.parseExifDateFromFilename("IMG_20240229_101500.jpg"));
        assertNull(PhotosWave26SignatureEngine.parseExifDateFromFilename("IMG_20250229_101500.jpg"));
        assertNull(PhotosWave26SignatureEngine.parseExifDateFromFilename("IMG_20260431_101500.jpg"));
        assertNotNull(PhotosWave26SignatureEngine.parseExifDateFromFilename("zalo_1723456789000.jpg"));
        assertNull(PhotosWave26SignatureEngine.parseExifDateFromFilename("random_meme.jpg"));
    }

    @Test
    public void nasBridgeAllowsOnlyHttpsOrPrivateLanEndpoints() {
        assertTrue(PhotosWave26SignatureEngine.isAllowedLanOrHttpsEndpoint("https://photos.mydomain.com/api"));
        assertTrue(PhotosWave26SignatureEngine.isAllowedLanOrHttpsEndpoint("http://192.168.1.50:2283/api"));
        assertTrue(PhotosWave26SignatureEngine.isAllowedLanOrHttpsEndpoint("http://10.0.0.10:8080/dav"));
        assertTrue(PhotosWave26SignatureEngine.isAllowedLanOrHttpsEndpoint("http://nas.local:5005/photos"));
        assertFalse(PhotosWave26SignatureEngine.isAllowedLanOrHttpsEndpoint("http://evil-public.example.com/api"));
        assertFalse(PhotosWave26SignatureEngine.isAllowedLanOrHttpsEndpoint("ftp://192.168.1.50/photos"));
        assertFalse(PhotosWave26SignatureEngine.isAllowedLanOrHttpsEndpoint(""));
        assertEquals("https://photos.mydomain.com/api/server/ping",
                PhotosWave26SignatureEngine.buildNasPingUrl("https://photos.mydomain.com/", "immich"));
        assertEquals("http://192.168.1.50:8080/dav/",
                PhotosWave26SignatureEngine.buildNasPingUrl("http://192.168.1.50:8080/dav/", "webdav"));
        assertNull(PhotosWave26SignatureEngine.buildNasPingUrl("http://evil-public.example.com/api", "immich"));
        PhotosWave26SignatureEngine.NasProbeResult rejected =
                PhotosWave26SignatureEngine.probeNasEndpoint("http://evil-public.example.com/api", "immich");
        assertFalse(rejected.reachable);
        assertEquals(-1, rejected.httpCode);
    }

    @Test
    public void screenshotAutoExpiryProtectsDcimCameraAndRespectsDays() {
        assertFalse(PhotosWave26SignatureEngine.isScreenshotOrReceiptCandidate("Screenshot_2025.png", "DCIM/Camera/"));
        assertTrue(PhotosWave26SignatureEngine.isScreenshotOrReceiptCandidate("Screenshot_2025.png", "Pictures/Screenshots/"));
        assertTrue(PhotosWave26SignatureEngine.isScreenshotOrReceiptCandidate("hoa_don_dien.jpg", "Download/"));
        assertFalse(PhotosWave26SignatureEngine.isScreenshotOrReceiptCandidate("IMG_2026.jpg", "DCIM/Camera/"));

        long now = 1_797_200_000_000L;
        long oldSec = (now - 45L * 86_400_000L) / 1000L;
        long freshSec = (now - 3L * 86_400_000L) / 1000L;
        assertTrue(PhotosWave26SignatureEngine.isOlderThanDays(oldSec, now, 30));
        assertFalse(PhotosWave26SignatureEngine.isOlderThanDays(freshSec, now, 30));
    }

    @Test
    public void wave26StudioTilesRespectZeroDeadHubControls() {
        String[] tiles = {"x0r_grace_window", "x0r_share_profiles", "x0r_exif_restorer", "x0r_nas_bridge", "x0r_screenshot_expiry"};
        for (String t : tiles) {
            assertFalse("Must hide when patch not applied: " + t, PhotosSettingsDialog.isQuickStudioVisible(t));
        }
        PhotosSettings.markApplied(PhotosPatchFeature.SMART_BACKUP_GRACE_WINDOW.id);
        PhotosSettings.markApplied(PhotosPatchFeature.QUICK_SHARE_PROFILES.id);
        PhotosSettings.markApplied(PhotosPatchFeature.FILENAME_EXIF_DATE_GPS_RESTORER.id);
        PhotosSettings.markApplied(PhotosPatchFeature.IMMICH_WEBDAV_NAS_BRIDGE.id);
        PhotosSettings.markApplied(PhotosPatchFeature.SMART_SCREENSHOT_AUTO_EXPIRY.id);
        for (String t : tiles) {
            assertTrue("Must show when patch applied: " + t, PhotosSettingsDialog.isQuickStudioVisible(t));
        }
    }

    @Test
    public void playProtectUncertifiedIntentDetectionIsAccurate() {
        assertFalse(PhotosHooks.isUncertifiedDeviceIntent(null));
    }
}
