/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/test/java/app/zaxor/extension/photos/PhotosUltimateStudiosTest.java
// Java / JUnit 4 / Comprehensive tests for all 13 integrated Photos X0R offline studios & upgrades

package app.zaxor.extension.photos;

import android.content.SharedPreferences;

import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class PhotosUltimateStudiosTest {

    @Before
    public void setUp() {
        PhotosSettings.resetForTesting(new InMemoryPrefs());
        PhotosVideoPlaybackController.resetForTesting();
        PhotosAppLock.setDecoySessionActive(false);
        for (PhotosPatchFeature f : PhotosPatchFeature.values()) {
            PhotosSettings.markApplied(f.id);
        }
    }

    @Test
    public void testPrivacyMosaicIrreversibleBlockAveragingAndSolidBlackout() {
        int w = 16;
        int h = 16;
        int[] src = new int[w * h];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                // High-contrast alternating red/blue checkerboard
                src[y * w + x] = ((x + y) % 2 == 0) ? 0xFFFF0000 : 0xFF0000FF;
            }
        }
        // Mosaic top-left quadrant (8x8) with block size 8, blackout bottom-right quadrant (8x8)
        List<PhotosPrivacyStudioEngine.RedactStroke> strokes = Arrays.asList(
                new PhotosPrivacyStudioEngine.RedactStroke(0.0f, 0.0f, 0.5f, 0.5f, PhotosPrivacyStudioEngine.MODE_MOSAIC, 8),
                new PhotosPrivacyStudioEngine.RedactStroke(0.5f, 0.5f, 1.0f, 1.0f, PhotosPrivacyStudioEngine.MODE_BLACKOUT, 8)
        );
        int[] out = PhotosPrivacyStudioEngine.redactArgbPixels(src, w, h, strokes);

        // Top-left 8x8 block must collapse completely to uniform averaged purple (~127, 0, 127)
        int cellColor = out[0];
        for (int y = 0; y < 8; y++) {
            for (int x = 0; x < 8; x++) {
                assertEquals("All pixels inside 8x8 mosaic cell must match identically", cellColor, out[y * w + x]);
            }
        }
        int r = (cellColor >> 16) & 0xFF;
        int b = cellColor & 0xFF;
        assertTrue("Average R expected ~127, got " + r, r >= 120 && r <= 135);
        assertTrue("Average B expected ~127, got " + b, b >= 120 && b <= 135);

        // Bottom-right 8x8 must be pure solid black 0xFF000000
        for (int y = 8; y < 16; y++) {
            for (int x = 8; x < 16; x++) {
                assertEquals(0xFF000000, out[y * w + x]);
            }
        }

        // Top-right untouched quadrant must remain bit-for-bit identical
        assertEquals(src[12], out[12]);
        assertEquals(src[13], out[13]);

        assertTrue(PhotosPrivacyStudioEngine.defaultIdWatermarkPreset(true).contains("CHỈ DÙNG XÁC MINH"));
        assertTrue(PhotosPrivacyStudioEngine.defaultIdWatermarkPreset(false).contains("VERIFICATION ONLY"));
    }

    @Test
    public void testRawDngSidecarPairingAndOrphanRawGuard() {
        List<PhotosRawAndAnalyticsEngine.RawFileItem> raws = Arrays.asList(
                new PhotosRawAndAnalyticsEngine.RawFileItem(1L, null, "PXL_20260510_140000.RAW-02.ORIGINAL.dng", "Camera", 38_000_000L, false),
                new PhotosRawAndAnalyticsEngine.RawFileItem(2L, null, "IMG_20260510_150000.dng", "Camera", 42_000_000L, false),
                new PhotosRawAndAnalyticsEngine.RawFileItem(3L, null, "IMG_20260510_150000.dng", "ProRAW", 45_000_000L, false)
        );
        Set<String> siblings = new HashSet<>(Arrays.asList(
                PhotosRawAndAnalyticsEngine.normalizePairKey("Camera", "PXL_20260510_140000.MP.jpg"),
                PhotosRawAndAnalyticsEngine.normalizePairKey("Camera", "IMG_20260510_150000.jpg")
        ));

        PhotosRawAndAnalyticsEngine.RawSidecarAudit audit = PhotosRawAndAnalyticsEngine.pairRawSidecars(raws, siblings);
        assertEquals(2, audit.pairedRedundant.size());
        assertEquals(1, audit.orphanMasters.size());
        // ProRAW/IMG_20260510_150000.dng has NO sibling in ProRAW -> MUST be protected as orphan!
        assertEquals(3L, audit.orphanMasters.get(0).id);
        assertFalse(audit.orphanMasters.get(0).hasPairedJpg);
        assertEquals(125_000_000L, audit.totalRawBytes);
        assertEquals(80_000_000L, audit.reclaimablePairedBytes);

        assertTrue(PhotosRawAndAnalyticsEngine.isRawDngFile("photo.DNG", "application/octet-stream"));
        assertTrue(PhotosRawAndAnalyticsEngine.isRawDngFile("raw_item", "image/x-adobe-dng"));
        assertFalse(PhotosRawAndAnalyticsEngine.isRawDngFile("photo.jpg", "image/jpeg"));
    }

    @Test
    public void testOfflineGalleryAnalyticsPhotosWrappedAndFastHeaderPadding() throws Exception {
        long y2026 = 1777680000000L; // 2026
        long y2025 = 1746144000000L; // 2025
        List<PhotosRawAndAnalyticsEngine.AnalyticsEntry> entries = Arrays.asList(
                new PhotosRawAndAnalyticsEngine.AnalyticsEntry("Camera", "IMG_1.jpg", "image/jpeg", 4_000_000L, y2026, false),
                new PhotosRawAndAnalyticsEngine.AnalyticsEntry("Camera", "IMG_1.dng", "image/x-adobe-dng", 35_000_000L, y2026, false),
                new PhotosRawAndAnalyticsEngine.AnalyticsEntry("Screenshots", "Screenshot_2026.png", "image/png", 1_200_000L, y2026, false),
                new PhotosRawAndAnalyticsEngine.AnalyticsEntry("Camera", "VID_4K.mp4", "video/mp4", 120_000_000L, y2025, true)
        );
        List<PhotosExifScrubber.CameraMetadata> exif = Arrays.asList(
                new PhotosExifScrubber.CameraMetadata(true, 4000000, 4000, 3000, "Xiaomi", "22081212G", "2026:05:01 10:00:00", "f/1.7", "1/100s", "ISO 100", "24mm", true, false, false, false),
                new PhotosExifScrubber.CameraMetadata(true, 4000000, 4000, 3000, "Xiaomi", "22081212G", "2026:05:02 10:00:00", "f/1.7", "1/200s", "ISO 50", "24mm", true, false, false, false),
                new PhotosExifScrubber.CameraMetadata(true, 3000000, 4000, 3000, "Google", "Pixel 9 Pro", "2025:05:02 10:00:00", "f/2.8", "1/500s", "ISO 64", "77mm", true, false, false, false)
        );

        PhotosRawAndAnalyticsEngine.GalleryAnalyticsReport rep = PhotosRawAndAnalyticsEngine.computeGalleryAnalytics(entries, exif);
        assertEquals(4, rep.totalItems);
        assertEquals(160_200_000L, rep.totalBytes);
        assertEquals(1, rep.photoCount);
        assertEquals(1, rep.videoCount);
        assertEquals(1, rep.screenshotCount);
        assertEquals(1, rep.rawCount);
        assertEquals("Camera", rep.topFoldersByBytes.get(0).label);
        assertEquals("Xiaomi 22081212G", rep.topCameraModels.get(0).label);
        assertEquals(2, rep.topCameraModels.get(0).count);
        assertEquals("24mm", rep.topFocalLengths.get(0).label);
        assertTrue(PhotosRawAndAnalyticsEngine.formatAnalyticsReport(rep, true).contains("PHOTOS WRAPPED"));

        // Verify truncated head padding allows fast EXIF parsing
        byte[] fullWithDate = PhotosTimestampAndFrameEngine.injectExifDateTimeOriginal(buildMinimalBareJpeg(), "2026:05:01 12:30:00");
        assertNotNull(fullWithDate);
        byte[] truncatedHead = Arrays.copyOf(fullWithDate, fullWithDate.length - 4); // drop EOI
        byte[] padded = PhotosRawAndAnalyticsEngine.padHeaderForFastExifParse(truncatedHead);
        PhotosExifScrubber.CameraMetadata parsed = PhotosExifScrubber.extractCameraMetadata(padded);
        assertTrue(parsed.hasExif);
        assertEquals("2026:05:01 12:30:00", parsed.dateTimeOriginal);
    }

    @Test
    public void testDocumentPerspectiveDimensionsAndColorMatrices() {
        float[] quad = {0.1f, 0.1f, 0.9f, 0.15f, 0.95f, 0.85f, 0.05f, 0.9f};
        int[] dims = PhotosDocumentPdfEngine.computeRectifiedDimensions(4000, 3000, quad, 1800);
        assertEquals(1800, Math.max(dims[0], dims[1]));
        assertTrue(dims[0] >= 64 && dims[1] >= 64);

        float[] orig = PhotosDocumentPdfEngine.buildDocumentColorMatrix(PhotosDocumentPdfEngine.FILTER_ORIGINAL);
        assertEquals(20, orig.length);
        assertEquals(1.0f, orig[0], 0.001f);

        float[] crisp = PhotosDocumentPdfEngine.buildDocumentColorMatrix(PhotosDocumentPdfEngine.FILTER_CRISP_DOC);
        assertTrue("Crisp doc contrast should exceed 1.0", crisp[0] > 1.2f);

        float[] bw = PhotosDocumentPdfEngine.buildDocumentColorMatrix(PhotosDocumentPdfEngine.FILTER_BW_CONTRAST);
        assertEquals(bw[0], bw[5], 0.0001f); // uniform grayscale row weights
        assertEquals(bw[1], bw[6], 0.0001f);
    }

    @Test
    public void testCompareLoupeGeometryAndSharpnessVerdict() {
        assertEquals(1.0f, PhotosCompareLoupeEngine.clampZoom(0.2f), 0.001f);
        assertEquals(8.0f, PhotosCompareLoupeEngine.clampZoom(15.0f), 0.001f);
        assertEquals(1.0f, PhotosCompareLoupeEngine.clampZoom(Float.NaN), 0.001f);
        assertEquals(0.08f, PhotosCompareLoupeEngine.clampDivider(-1f), 0.001f);
        assertEquals(0.92f, PhotosCompareLoupeEngine.clampDivider(2f), 0.001f);

        PhotosCompareLoupeEngine.CompareMetrics sharp =
                new PhotosCompareLoupeEngine.CompareMetrics(null, "A", 4000, 3000, 3_500_000L, 480.0, "f/1.7 · ISO 100");
        PhotosCompareLoupeEngine.CompareMetrics soft =
                new PhotosCompareLoupeEngine.CompareMetrics(null, "B", 4000, 3000, 3_900_000L, 95.0, "f/1.7 · ISO 400");
        assertEquals(0, PhotosCompareLoupeEngine.pickSharperIndex(sharp, soft));
        assertEquals(1, PhotosCompareLoupeEngine.pickSharperIndex(soft, sharp));
        assertTrue(PhotosCompareLoupeEngine.formatVerdictBanner(sharp, soft, true).contains("Ảnh A sắc nét hơn"));
    }

    @Test
    public void testSmartExportBinarySearchPaddingBlurAndVerticalStitchMath() {
        // Simulated monotonic JPEG size curve: size(q) = q * 10_000 bytes
        int[] chosenQ = {0};
        byte[] res = PhotosSmartExportEngine.binarySearchQuality(
                q -> new byte[q * 10_000], 500_000, 35, 96, chosenQ);
        assertNotNull(res);
        assertTrue("Encoded size must be <= 500KB", res.length <= 500_000);
        assertEquals(50, chosenQ[0]);

        int[] padSquare = PhotosSmartExportEngine.computePaddedCanvasSize(1920, 1080, 1, 1, 2048);
        assertEquals(1920, padSquare[0]);
        assertEquals(1920, padSquare[1]);

        int[] padId34 = PhotosSmartExportEngine.computePaddedCanvasSize(1000, 2000, 3, 4, 2048);
        assertEquals(1500, padId34[0]);
        assertEquals(2000, padId34[1]);

        // Box blur diffuses a bright center pixel into neighbors
        int[] impulse = new int[9 * 9];
        Arrays.fill(impulse, 0xFF000000);
        impulse[4 * 9 + 4] = 0xFFFFFFFF;
        int[] blurred = PhotosSmartExportEngine.boxBlurArgb(impulse, 9, 9, 1);
        assertTrue(((blurred[4 * 9 + 3] >> 16) & 0xFF) > 0);

        // Vertical stitch height with 10% top trim on 2nd image
        List<int[]> dims = Arrays.asList(new int[]{1080, 2000}, new int[]{1080, 2000});
        assertEquals(4000, PhotosSmartExportEngine.computeVerticalStitchHeight(dims, 1080, 0, 0));
        assertEquals(3800, PhotosSmartExportEngine.computeVerticalStitchHeight(dims, 1080, 10, 0));
    }

    @Test
    public void testGoogleTakeoutJsonParserGpsInjectionLosslessGpsOnlyStripAndClustering() throws Exception {
        String takeoutJson = "{\n"
                + "  \"title\": \"IMG_20251120_180000.jpg\",\n"
                + "  \"photoTakenTime\": {\"timestamp\": \"1763661600\"},\n"
                + "  \"geoData\": {\"latitude\": 21.028511, \"longitude\": 105.854444, \"altitude\": 12.0}\n"
                + "}";
        PhotosTakeoutAndGpsEngine.TakeoutMetadata tm = PhotosTakeoutAndGpsEngine.parseTakeoutSidecarJson(takeoutJson);
        assertNotNull(tm);
        assertEquals(1763661600L, tm.photoTakenEpochSec);
        assertEquals("2025:11:20 18:00:00", tm.exifDateTime);
        assertTrue(tm.hasValidGps);
        assertEquals(21.028511, tm.latitude, 0.0001);
        assertEquals(105.854444, tm.longitude, 0.0001);

        // Filename matching including 46-char truncation & supplemental-metadata.json
        String longPhoto = "IMG_20251120_180000_VERY_LONG_CAMERA_NAME_EXPORT_001.jpg";
        Set<String> jsons = new HashSet<>(Arrays.asList(
                "IMG_1.jpg.supplemental-metadata.json",
                "IMG_2.jpg.json",
                longPhoto.substring(0, 46) + ".json"
        ));
        assertEquals("IMG_1.jpg.supplemental-metadata.json",
                PhotosTakeoutAndGpsEngine.matchTakeoutJsonForPhoto("IMG_1.jpg", jsons));
        assertEquals("IMG_2.jpg.json",
                PhotosTakeoutAndGpsEngine.matchTakeoutJsonForPhoto("IMG_2.jpg", jsons));
        assertEquals(longPhoto.substring(0, 46) + ".json",
                PhotosTakeoutAndGpsEngine.matchTakeoutJsonForPhoto(longPhoto, jsons));

        // Lossless injection of DateTimeOriginal + GPS -> verify decode -> Strip GPS-Only -> verify DateTimeOriginal preserved!
        byte[] bare = buildMinimalBareJpeg();
        byte[] withGps = PhotosTakeoutAndGpsEngine.injectExifDateAndOptionalGps(
                bare, tm.exifDateTime, tm.latitude, tm.longitude);
        assertNotNull(withGps);

        PhotosExifScrubber.CameraMetadata beforeMeta = PhotosExifScrubber.extractCameraMetadata(withGps);
        assertTrue(beforeMeta.validJpeg);
        assertTrue(beforeMeta.hasExif);
        assertTrue(beforeMeta.hasGps);
        assertEquals("2025:11:20 18:00:00", beforeMeta.dateTimeOriginal);

        PhotosTakeoutAndGpsEngine.GpsCoord decodedGps = PhotosTakeoutAndGpsEngine.extractGpsCoordinates(withGps);
        assertNotNull(decodedGps);
        assertEquals(21.0285, decodedGps.latitude, 0.001);
        assertEquals(105.8544, decodedGps.longitude, 0.001);

        // Lossless GPS-ONLY strip MUST remove GPS while keeping DateTimeOriginal & EXIF intact!
        byte[] noGps = PhotosTakeoutAndGpsEngine.stripGpsOnlyLossless(withGps);
        assertNotNull(noGps);
        assertNull("GPS coordinates must be removed", PhotosTakeoutAndGpsEngine.extractGpsCoordinates(noGps));
        PhotosExifScrubber.CameraMetadata afterMeta = PhotosExifScrubber.extractCameraMetadata(noGps);
        assertTrue(afterMeta.validJpeg);
        assertTrue("Non-GPS EXIF must be preserved", afterMeta.hasExif);
        assertFalse("GPS flag must be false after GPS-only strip", afterMeta.hasGps);
        assertEquals("DateTimeOriginal must remain untouched", "2025:11:20 18:00:00", afterMeta.dateTimeOriginal);

        // Home Leak spatial clustering & GPX/GeoJSON export
        List<PhotosTakeoutAndGpsEngine.GpsPhotoPoint> pts = Arrays.asList(
                new PhotosTakeoutAndGpsEngine.GpsPhotoPoint(null, "home1.jpg", 21.0285, 105.8544, 1763661600000L),
                new PhotosTakeoutAndGpsEngine.GpsPhotoPoint(null, "home2.jpg", 21.0286, 105.8545, 1763661700000L),
                new PhotosTakeoutAndGpsEngine.GpsPhotoPoint(null, "home3.jpg", 21.0287, 105.8546, 1763661800000L),
                new PhotosTakeoutAndGpsEngine.GpsPhotoPoint(null, "trip.jpg", 16.0544, 108.2022, 1763669900000L)
        );
        List<PhotosTakeoutAndGpsEngine.GpsLocationCluster> clusters =
                PhotosTakeoutAndGpsEngine.clusterGpsLocations(pts, 0.0045);
        assertEquals(2, clusters.size());
        assertEquals(3, clusters.get(0).points.size());

        String gpx = PhotosTakeoutAndGpsEngine.exportGpxXml(pts);
        assertTrue(gpx.contains("<gpx ") && gpx.contains("lat=\"21.028500\""));
        JSONObject geoJson = new JSONObject(PhotosTakeoutAndGpsEngine.exportGeoJson(pts));
        assertEquals("FeatureCollection", geoJson.getString("type"));
        assertEquals(4, geoJson.getJSONArray("features").length());
    }

    @Test
    public void testFolderOrganizerRenameMediaUpgradesHistogramDryRunAndDecoyPin() throws Exception {
        // 1. Folder Organizer deterministic naming & messy filename detection
        Set<String> used = new HashSet<>();
        String n1 = PhotosFolderOrganizerEngine.buildStandardizedFilename("zalo_1763661600000.jpg", 1763661600000L, "Zalo Chat!", used);
        String n2 = PhotosFolderOrganizerEngine.buildStandardizedFilename("zalo_1763661600000.jpg", 1763661600000L, "Zalo Chat!", used);
        assertEquals("20251120_180000_ZaloChat.jpg", n1);
        assertEquals("20251120_180000_ZaloChat_1.jpg", n2);
        assertTrue(PhotosFolderOrganizerEngine.isMessyFilename("FB_IMG_1723638622000.jpg"));
        assertTrue(PhotosFolderOrganizerEngine.isMessyFilename("zalo_9988776655443.jpg"));
        assertFalse(PhotosFolderOrganizerEngine.isMessyFilename("20251120_180000_Camera.jpg"));

        // 2. MediaConverter Mute / Audio Extract / Exact Frame Nudge
        assertTrue(PhotosMediaConverterEngine.shouldIncludeTrackMime("video/avc", PhotosMediaConverterEngine.TRACKS_VIDEO_ONLY));
        assertFalse(PhotosMediaConverterEngine.shouldIncludeTrackMime("audio/mp4a-latm", PhotosMediaConverterEngine.TRACKS_VIDEO_ONLY));
        assertTrue(PhotosMediaConverterEngine.shouldIncludeTrackMime("audio/mp4a-latm", PhotosMediaConverterEngine.TRACKS_AUDIO_ONLY));
        assertFalse(PhotosMediaConverterEngine.shouldIncludeTrackMime("video/hevc", PhotosMediaConverterEngine.TRACKS_AUDIO_ONLY));
        assertEquals(1033L, PhotosMediaConverterEngine.nudgeFrameTimestampMs(1000L, 5000L, 1));
        assertEquals(0L, PhotosMediaConverterEngine.nudgeFrameTimestampMs(10L, 5000L, -5));

        // 3. Corrupt Media Forensic Sweeper validators
        assertFalse(PhotosStorageHygieneEngine.isCorruptJpegHeadTail(
                new byte[]{(byte) 0xFF, (byte) 0xD8, 0, 0},
                new byte[]{0x11, 0x22, (byte) 0xFF, (byte) 0xD9}));
        assertTrue(PhotosStorageHygieneEngine.isCorruptJpegHeadTail(
                new byte[]{(byte) 0xFF, (byte) 0xD8, 0, 0},
                new byte[]{0x11, 0x22, 0x33, 0x44}));
        assertFalse(PhotosStorageHygieneEngine.isCorruptMp4Head(
                new byte[]{0, 0, 0, 24, 'f', 't', 'y', 'p', 'm', 'p', '4', '2'}));
        assertTrue(PhotosStorageHygieneEngine.isCorruptMp4Head(new byte[12]));

        // 4. Live EXIF HUD RGB/Luma Histogram
        int[] px = {0xFFFFFFFF, 0xFF000000, 0xFF808080, 0xFF808080};
        PhotosExifHudController.HistogramStats hist = PhotosExifHudController.computeRgbLumaHistogram(px);
        assertEquals(4, hist.pixelCount);
        assertEquals(25.0, hist.clippedHighlightPct, 0.01);
        assertEquals(25.0, hist.crushedShadowPct, 0.01);

        // 5. Backup Quota Dry-Run Estimator
        List<PhotosBackupHealthMonitor.DryRunMediaItem> items = Arrays.asList(
                new PhotosBackupHealthMonitor.DryRunMediaItem("Camera", "IMG_1.jpg", 5_000_000L, false),
                new PhotosBackupHealthMonitor.DryRunMediaItem("Camera", "VID_4K.mp4", 400_000_000L, true),
                new PhotosBackupHealthMonitor.DryRunMediaItem("Screenshots", "Shot.png", 2_000_000L, false)
        );
        PhotosBackupHealthMonitor.BackupDryRunEstimate est = PhotosBackupHealthMonitor.computeBackupDryRun(
                items, true, true, 200, false, PhotosTimelineFilter.MODE_BLOCKLIST, Collections.<String>emptySet());
        assertEquals(1, est.projectedUploadCount);
        assertEquals(5_000_000L, est.projectedUploadBytes);
        assertEquals(1, est.blockedVideoCount);
        assertEquals(1, est.blockedFolderCount);
        assertEquals(402_000_000L, est.totalSavedBytes());

        // 6. Auto-Landscape setting + Decoy Panic Vault PIN & Offline Audit Log (strictly excluded from JSON)
        PhotosSettings.setVideoAutoLandscapeEnabled(true);
        assertTrue(PhotosSettings.isVideoAutoLandscapeEnabled());
        assertTrue(PhotosAppLock.setCustomPin("2468"));
        assertFalse("Decoy PIN must not match primary PIN", PhotosAppLock.setDecoyPin("2468"));
        assertTrue(PhotosAppLock.setDecoyPin("1357"));
        assertEquals(PhotosAppLock.PIN_MATCH_REAL, PhotosAppLock.verifyPinMode("2468"));
        assertEquals(PhotosAppLock.PIN_MATCH_DECOY, PhotosAppLock.verifyPinMode("1357"));
        assertEquals(PhotosAppLock.PIN_MATCH_NONE, PhotosAppLock.verifyPinMode("9999"));
        PhotosAppLock.recordOfflineFailedAttempt("TEST_FAIL");
        assertTrue(PhotosAppLock.getOfflineFailedAttemptLog().contains("TEST_FAIL"));

        String exported = PhotosSettings.exportJson();
        assertTrue("Auto-landscape boolean must export in JSON", exported.contains(PhotosSettings.KEY_VIDEO_AUTO_LANDSCAPE));
        assertFalse("Decoy PIN hash must NEVER be exported in JSON", exported.contains(PhotosSettings.KEY_DECOY_PIN_HASH));
        assertFalse("PIN audit log must NEVER be exported in JSON", exported.contains(PhotosSettings.KEY_PIN_AUDIT_LOG));
    }

    @Test
    public void testQuickStudioVisibilityHidesUnappliedPatchesAndShowsHubTools() {
        // Fresh state with ZERO patches applied -> all patch-gated studios MUST be hidden
        PhotosSettings.resetForTesting(new InMemoryPrefs());
        assertFalse("Launcher Icons must stay hidden when Custom app name & icons is unchecked",
                PhotosSettingsDialog.isQuickStudioVisible("icon_studio"));
        assertFalse(PhotosSettingsDialog.isQuickStudioVisible("applock"));
        assertFalse(PhotosSettingsDialog.isQuickStudioVisible("timeline"));
        assertFalse(PhotosSettingsDialog.isQuickStudioVisible("bottom_nav"));
        assertFalse(PhotosSettingsDialog.isQuickStudioVisible("device_profile"));
        assertFalse(PhotosSettingsDialog.isQuickStudioVisible("viewer"));
        assertFalse(PhotosSettingsDialog.isQuickStudioVisible("dcim_mode"));
        assertFalse(PhotosSettingsDialog.isQuickStudioVisible("exif"));
        assertFalse(PhotosSettingsDialog.isQuickStudioVisible("hygiene"));
        assertFalse(PhotosSettingsDialog.isQuickStudioVisible("swipe_cleaner"));
        assertFalse(PhotosSettingsDialog.isQuickStudioVisible("cache"));
        // Hub-native offline studios remain available whenever PhotosSettingsMenuPatch is loaded
        assertTrue(PhotosSettingsDialog.isQuickStudioVisible("privacy_mosaic"));
        assertTrue(PhotosSettingsDialog.isQuickStudioVisible("raw_sidecar"));
        assertTrue(PhotosSettingsDialog.isQuickStudioVisible("photos_wrapped"));
        assertTrue(PhotosSettingsDialog.isQuickStudioVisible("doc_pdf"));
        assertTrue(PhotosSettingsDialog.isQuickStudioVisible("compare_loupe"));
        assertTrue(PhotosSettingsDialog.isQuickStudioVisible("smart_export"));
        assertTrue(PhotosSettingsDialog.isQuickStudioVisible("gps_takeout"));
        assertTrue(PhotosSettingsDialog.isQuickStudioVisible("folder_org"));
        assertTrue(PhotosSettingsDialog.isQuickStudioVisible("offline_search"));
        assertTrue(PhotosSettingsDialog.isQuickStudioVisible("qr_palette"));
        assertTrue(PhotosSettingsDialog.isQuickStudioVisible("quick_crop"));
        assertTrue(PhotosSettingsDialog.isQuickStudioVisible("guest_ambient"));
        assertTrue(PhotosSettingsDialog.isQuickStudioVisible("tags_zip"));

        // Applying specific patches reveals ONLY their corresponding studios
        PhotosSettings.markApplied(PhotosPatchFeature.BIOMETRIC_APP_LOCK.id);
        PhotosSettings.markApplied(PhotosPatchFeature.TIMELINE_FOLDER_FILTER.id);
        PhotosSettings.markApplied(PhotosPatchFeature.VIDEO_PLAYBACK_CONTROLS.id);
        PhotosSettings.markApplied(PhotosPatchFeature.STORAGE_HYGIENE_CLEANER.id);
        assertTrue(PhotosSettingsDialog.isQuickStudioVisible("applock"));
        assertTrue(PhotosSettingsDialog.isQuickStudioVisible("timeline"));
        assertTrue(PhotosSettingsDialog.isQuickStudioVisible("viewer"));
        assertTrue(PhotosSettingsDialog.isQuickStudioVisible("hygiene"));
        assertTrue(PhotosSettingsDialog.isQuickStudioVisible("swipe_cleaner"));
        assertFalse("Unapplied icon_studio must still remain hidden",
                PhotosSettingsDialog.isQuickStudioVisible("icon_studio"));

        PhotosSettings.markApplied(PhotosPatchFeature.CUSTOM_APP_NAME.id);
        assertTrue(PhotosSettingsDialog.isQuickStudioVisible("icon_studio"));
    }

    private static byte[] buildMinimalBareJpeg() throws Exception {
        ByteArrayOutputStream bare = new ByteArrayOutputStream();
        bare.write(new byte[]{(byte) 0xFF, (byte) 0xD8});
        byte[] sof = new byte[]{0x08, 0x04, 0x38, 0x07, (byte) 0x80, 0x03};
        bare.write(new byte[]{(byte) 0xFF, (byte) 0xC0, 0x00, (byte) (sof.length + 2)});
        bare.write(sof);
        byte[] sos = new byte[]{0x01, 0x01, 0x00, 0x00, 0x3F, 0x00};
        bare.write(new byte[]{(byte) 0xFF, (byte) 0xDA, 0x00, (byte) (sos.length + 2)});
        bare.write(sos);
        bare.write(new byte[]{0x12, 0x34, 0x56, (byte) 0xFF, (byte) 0xD9});
        return bare.toByteArray();
    }

    private static final class InMemoryPrefs implements SharedPreferences {
        private final Map<String, Object> data = new HashMap<>();

        @Override public Map<String, ?> getAll() { return new HashMap<>(data); }
        @Override public String getString(String key, String def) { Object v = data.get(key); return v instanceof String ? (String) v : def; }
        @Override public Set<String> getStringSet(String key, Set<String> def) { return def; }
        @Override public int getInt(String key, int def) { Object v = data.get(key); return v instanceof Integer ? (Integer) v : def; }
        @Override public long getLong(String key, long def) { Object v = data.get(key); return v instanceof Long ? (Long) v : def; }
        @Override public float getFloat(String key, float def) { Object v = data.get(key); return v instanceof Float ? (Float) v : def; }
        @Override public boolean getBoolean(String key, boolean def) { Object v = data.get(key); return v instanceof Boolean ? (Boolean) v : def; }
        @Override public boolean contains(String key) { return data.containsKey(key); }
        @Override public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}
        @Override public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}
        @Override public Editor edit() {
            return new Editor() {
                private final Map<String, Object> staged = new HashMap<>();
                private final Set<String> removed = new HashSet<>();
                private boolean cleared;
                @Override public Editor putString(String k, String v) { staged.put(k, v); return this; }
                @Override public Editor putStringSet(String k, Set<String> v) { staged.put(k, v); return this; }
                @Override public Editor putInt(String k, int v) { staged.put(k, v); return this; }
                @Override public Editor putLong(String k, long v) { staged.put(k, v); return this; }
                @Override public Editor putFloat(String k, float v) { staged.put(k, v); return this; }
                @Override public Editor putBoolean(String k, boolean v) { staged.put(k, v); return this; }
                @Override public Editor remove(String k) { removed.add(k); return this; }
                @Override public Editor clear() { cleared = true; return this; }
                @Override public boolean commit() { apply(); return true; }
                @Override public void apply() {
                    if (cleared) data.clear();
                    for (String k : removed) data.remove(k);
                    data.putAll(staged);
                }
            };
        }
    }
}
