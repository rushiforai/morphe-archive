// extensions/photos/src/test/java/app/zaxor/extension/photos/PhotosExtensionLogicTest.java
// Java / JUnit 4 / Comprehensive logic, EXIF scrubber, URL sanitizer, DCIM, promo, SQLite tokenizer, duplicate hash & PBKDF2 security tests

package app.zaxor.extension.photos;

import android.content.SharedPreferences;

import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class PhotosExtensionLogicTest {

    private InMemoryPrefs mockPrefs;

    private enum FakeCategory { MONETIZATION, GTM, FREE_FEATURES, BACKUP, GNP_IN_APP, URGENT_PRIVACY_LEGAL, BROKEN_STATE }
    private enum FakeSurface { ALL_PHOTOS_GRID, ASK_PHOTOS, MY_FITS }

    @Before
    public void setUp() {
        mockPrefs = new InMemoryPrefs();
        PhotosSettings.resetForTesting(mockPrefs);
        for (PhotosPatchFeature f : PhotosPatchFeature.values()) {
            PhotosSettings.markApplied(f.id);
        }
    }

    @Test
    public void testFeatureCountAndUniqueIds() {
        assertEquals(61, PhotosPatchFeature.values().length);
        Set<String> ids = new HashSet<>();
        for (PhotosPatchFeature f : PhotosPatchFeature.values()) {
            assertTrue("Duplicate id: " + f.id, ids.add(f.id));
            assertEquals(f, PhotosPatchFeature.fromId(f.id));
            assertFalse(f.titleEn.isEmpty());
            assertFalse(f.titleVi.isEmpty());
        }
    }

    @Test
    public void testDcimCameraFolderSeparation() {
        assertEquals(-1, PhotosHooks.cameraFolderDecision("/storage/emulated/0/DCIM/Camera/IMG_001.jpg"));
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.ONLY_REAL_CAMERA_DCIM, true);
        assertEquals(1, PhotosHooks.cameraFolderDecision("/storage/emulated/0/DCIM/Camera/IMG_001.jpg"));
        assertEquals(0, PhotosHooks.cameraFolderDecision("/storage/emulated/0/DCIM/Screenshots/shot.png"));
        assertEquals(0, PhotosHooks.cameraFolderDecision("/storage/emulated/0/DCIM/Restored/old.jpg"));
        assertEquals(0, PhotosHooks.cameraFolderDecision("/storage/emulated/0/DCIM/Camera/mars_files/secret.jpg"));

        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.ONLY_REAL_CAMERA_DCIM, false);
        assertEquals(-1, PhotosHooks.cameraFolderDecision("/storage/emulated/0/DCIM/Screenshots/shot.png"));
    }

    @Test
    public void testPromoSuppressionPreservesLegalAndBrokenState() {
        assertFalse(PhotosHooks.shouldSuppressPromo(FakeCategory.MONETIZATION, "google_one_upsell", FakeSurface.ALL_PHOTOS_GRID));
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.HIDE_STORAGE_PROMOS, true);
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.HIDE_PRINT_SHOP_OFFERS, true);
        assertFalse(PhotosHooks.shouldSuppressPromo(FakeCategory.URGENT_PRIVACY_LEGAL, "privacy_notice", FakeSurface.ALL_PHOTOS_GRID));
        assertFalse(PhotosHooks.shouldSuppressPromo(FakeCategory.BROKEN_STATE, "storage_full_warning", FakeSurface.ALL_PHOTOS_GRID));
        assertTrue(PhotosHooks.shouldSuppressPromo(FakeCategory.MONETIZATION, "google_one_upsell", FakeSurface.ALL_PHOTOS_GRID));
        assertTrue(PhotosHooks.shouldSuppressPromo(FakeCategory.GTM, "ask_photos_banner", FakeSurface.ASK_PHOTOS));
        assertTrue(PhotosHooks.shouldSuppressPromo(FakeCategory.FREE_FEATURES, "print_photobook_offer", FakeSurface.ALL_PHOTOS_GRID));

        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.HIDE_STORAGE_PROMOS, false);
        assertFalse(PhotosHooks.shouldSuppressPromo(FakeCategory.MONETIZATION, "google_one_upsell", FakeSurface.ALL_PHOTOS_GRID));
    }

    @Test
    public void testShareUrlSanitizer() {
        String dirty = "Check out (https://photos.app.goo.gl/abc123?utm_source=android&si=xyz99&key=keepMe#top) and HTTPS://example.com/#/album?utm_source=x.";
        String clean = PhotosHooks.sanitizeTextUrls(dirty);
        assertEquals("Check out (https://photos.app.goo.gl/abc123?key=keepMe#top) and HTTPS://example.com/#/album?utm_source=x.", clean);

        assertEquals("https://photos.google.com/share/AF1Qip",
                PhotosHooks.sanitizeSingleUrl("https://photos.google.com/share/AF1Qip?fbclid=123&gclid=456&utm_campaign=x"));
        assertEquals("https://github.com/org/repo?ref=main",
                PhotosHooks.sanitizeSingleUrl("https://github.com/org/repo?ref=main"));
    }

    @Test
    public void testExifScrubberStripsExifGpsXmpAndPostEoiWhilePreservingIccAndScan() throws Exception {
        ByteArrayOutputStream jpeg = new ByteArrayOutputStream();
        jpeg.write(new byte[]{(byte) 0xFF, (byte) 0xD8});
        byte[] app0 = "JFIF\u0000\u0001\u0001\u0000\u0000\u0001\u0000\u0001\u0000\u0000".getBytes(StandardCharsets.ISO_8859_1);
        writeSegment(jpeg, 0xE0, app0);
        byte[] exif = new byte[]{
                'E', 'x', 'i', 'f', 0, 0,
                'I', 'I', 0x2A, 0x00, 0x08, 0x00, 0x00, 0x00,
                0x01, 0x00,
                0x25, (byte) 0x88, 0x04, 0x00, 0x01, 0x00, 0x00, 0x00, 0x1A, 0x00, 0x00, 0x00
        };
        writeSegment(jpeg, 0xE1, exif);
        writeSegment(jpeg, 0xE1, "http://ns.adobe.com/xap/1.0/\u0000<x:xmpmeta/>".getBytes(StandardCharsets.ISO_8859_1));
        writeSegment(jpeg, 0xE2, "ICC_PROFILE\u0000\u0001\u0001XYZ".getBytes(StandardCharsets.ISO_8859_1));
        writeSegment(jpeg, 0xFE, "Camera Serial 99999".getBytes(StandardCharsets.ISO_8859_1));
        writeSegment(jpeg, 0xDA, new byte[]{0x01, 0x01, 0x00, 0x00, 0x3F, 0x00});
        jpeg.write(new byte[]{0x11, 0x22, 0x33, (byte) 0xFF, 0x00, 0x44, (byte) 0xFF, (byte) 0xD9});
        jpeg.write("ftypmp42FAKEVIDEO".getBytes(StandardCharsets.ISO_8859_1));

        PhotosExifScrubber.ScrubResult res = PhotosExifScrubber.inspectAndScrub(jpeg.toByteArray());
        assertTrue(res.report.validJpeg);
        assertTrue(res.report.hasExif);
        assertTrue(res.report.hasGpsTag);
        assertTrue(res.report.hasXmp);
        assertTrue(res.report.hasComment);
        assertTrue(res.report.hasPostEoiTrailer);
        assertNotNull(res.cleanedBytes);

        PhotosExifScrubber.ScrubResult verify = PhotosExifScrubber.inspectAndScrub(res.cleanedBytes);
        assertTrue(verify.report.validJpeg);
        assertFalse(verify.report.hasExif);
        assertFalse(verify.report.hasGpsTag);
        assertFalse(verify.report.hasXmp);
        assertFalse(verify.report.hasComment);
        assertFalse(verify.report.hasPostEoiTrailer);
        String cleanedAscii = new String(res.cleanedBytes, StandardCharsets.ISO_8859_1);
        assertTrue(cleanedAscii.contains("ICC_PROFILE"));
        assertFalse(cleanedAscii.contains("Camera Serial"));
        assertFalse(cleanedAscii.contains("ftypmp42"));
    }

    private static void writeSegment(ByteArrayOutputStream out, int marker, byte[] payload) throws Exception {
        int len = payload.length + 2;
        out.write(0xFF);
        out.write(marker);
        out.write((len >> 8) & 0xFF);
        out.write(len & 0xFF);
        out.write(payload);
    }

    @Test
    public void testAmoledAndSanitizeSharedLinksDefaultOn() {
        for (PhotosPatchFeature feature : new PhotosPatchFeature[]{
                PhotosPatchFeature.AMOLED_DARK_THEME,
                PhotosPatchFeature.SANITIZE_SHARED_LINKS
        }) {
            PhotosSettings.resetForTesting(mockPrefs);
            assertTrue(PhotosSettings.isFeatureToggledOn(feature));
            assertFalse(PhotosSettings.isFeatureActive(feature));

            PhotosSettings.markApplied(feature.id);
            assertTrue(PhotosSettings.isFeatureActive(feature));
            PhotosSettings.setFeatureToggledOn(feature, false);
            assertFalse(PhotosSettings.isFeatureToggledOn(feature));
            assertFalse(PhotosSettings.isFeatureActive(feature));

            PhotosSettings.resetForTesting(mockPrefs);
            PhotosSettings.markApplied(feature.id);
            assertFalse(PhotosSettings.isFeatureToggledOn(feature));
            PhotosSettings.resetNonSecurityDefaults();
            assertTrue(PhotosSettings.isFeatureToggledOn(feature));
            assertTrue(PhotosSettings.isFeatureActive(feature));
        }
    }

    @Test
    public void testJsonBackupExcludesSecurityKeysAndPreservesAppLockOnReset() {
        assertTrue(PhotosAppLock.setCustomPin("2468"));
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.BIOMETRIC_APP_LOCK, true);
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.PRIVACY_RECENTS_SHIELD, true);
        PhotosSettings.setViewerBrightnessPct(95);
        PhotosSettings.setLanguage("vi");

        String json = PhotosSettings.exportJson();
        assertFalse(json.contains(PhotosSettings.KEY_PIN_HASH));
        assertFalse(json.contains("biometric_app_lock"));
        assertFalse(json.contains("privacy_recents_shield"));
        assertTrue(json.contains("95"));

        String tampered = "{\"schema\":\"kazexor-photos-x0r-v1\",\"booleans\":{\"feat_biometric_app_lock\":false,\"feat_amoled_dark_theme\":false},\"integers\":{\"photos_viewer_brightness_pct\":999},\"strings\":{\"photos_language\":\"ckb\"}}";
        assertTrue(PhotosSettings.importJson(tampered));
        assertTrue(PhotosSettings.isFeatureToggledOn(PhotosPatchFeature.BIOMETRIC_APP_LOCK));
        assertEquals(100, PhotosSettings.getViewerBrightnessPct());
        assertFalse(PhotosSettings.isFeatureToggledOn(PhotosPatchFeature.AMOLED_DARK_THEME));
        assertEquals("ckb", PhotosSettings.getLanguage());

        PhotosSettings.resetNonSecurityDefaults();
        assertTrue(PhotosAppLock.hasCustomPin());
        assertTrue(PhotosSettings.isFeatureToggledOn(PhotosPatchFeature.BIOMETRIC_APP_LOCK));
        assertTrue(PhotosSettings.isFeatureToggledOn(PhotosPatchFeature.AMOLED_DARK_THEME));
    }

    @Test
    public void testMasterPauseImmunityAndPbkdf2Verification() {
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.BIOMETRIC_APP_LOCK, true);
        PhotosSettings.setMasterPaused(true);
        assertTrue(PhotosSettings.isFeatureActive(PhotosPatchFeature.BIOMETRIC_APP_LOCK));
        assertFalse(PhotosSettings.isFeatureActive(PhotosPatchFeature.HIDE_STORAGE_PROMOS));

        String hash = PhotosAppLock.hashPinPbkdf2("135790");
        assertNotNull(hash);
        assertTrue(PhotosAppLock.verifyPinHash("135790", hash));
        assertFalse(PhotosAppLock.verifyPinHash("135791", hash));
    }

    @Test
    public void testExifScrubberOverflowProgressiveAndTruncatedJpegSecurity() throws Exception {
        ByteArrayOutputStream crafted = new ByteArrayOutputStream();
        crafted.write(new byte[]{(byte) 0xFF, (byte) 0xD8});
        byte[] badExif = new byte[]{
                'E', 'x', 'i', 'f', 0, 0,
                'I', 'I', 0x2A, 0x00, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, 0x7F,
                0x00, 0x00
        };
        writeSegment(crafted, 0xE1, badExif);
        writeSegment(crafted, 0xDA, new byte[]{0x01, 0x01, 0x00, 0x00, 0x3F, 0x00});
        crafted.write(new byte[]{0x11, 0x22, (byte) 0xFF, (byte) 0xD9});
        PhotosExifScrubber.ScrubResult r1 = PhotosExifScrubber.inspectAndScrub(crafted.toByteArray());
        assertTrue(r1.report.validJpeg);
        assertTrue(r1.report.hasExif);
        assertFalse(r1.report.hasGpsTag);

        ByteArrayOutputStream prog = new ByteArrayOutputStream();
        prog.write(new byte[]{(byte) 0xFF, (byte) 0xD8});
        writeSegment(prog, 0xDA, new byte[]{0x01, 0x01, 0x00, 0x00, 0x3F, 0x00});
        prog.write(new byte[]{0x10, 0x20});
        writeSegment(prog, 0xFE, "HiddenAfterSos".getBytes(StandardCharsets.ISO_8859_1));
        writeSegment(prog, 0xDA, new byte[]{0x01, 0x01, 0x00, 0x00, 0x3F, 0x00});
        prog.write(new byte[]{0x30, 0x40, (byte) 0xFF, (byte) 0xD9});
        PhotosExifScrubber.ScrubResult r2 = PhotosExifScrubber.inspectAndScrub(prog.toByteArray());
        assertTrue(r2.report.validJpeg);
        assertTrue(r2.report.hasComment);
        assertFalse(new String(r2.cleanedBytes, StandardCharsets.ISO_8859_1).contains("HiddenAfterSos"));

        PhotosExifScrubber.ScrubResult r3 = PhotosExifScrubber.inspectAndScrub(new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xFF});
        assertFalse(r3.report.validJpeg);
        assertNull(r3.cleanedBytes);
    }

    @Test
    public void testLoggerRedactionAndDiacriticSearch() {
        String raw = "Auth failed for user@example.com with Bearer ya29.secret_token_12345\n"
                + "Cookie: SID=abc111; HSID=def222; SAPISID=ghi333\n"
                + "Failed reading /storage/emulated/0/DCIM/Camera/passport.jpg";
        String red = PhotosLogger.redact(raw);
        assertFalse(red.contains("user@example.com"));
        assertFalse(red.contains("secret_token"));
        assertFalse(red.contains("SID=abc111"));
        assertFalse(red.contains("SAPISID=ghi333"));
        assertFalse(red.contains("passport.jpg"));

        assertEquals("xoa exif & toa do gps", PhotosI18n.normalizeSearch("Xóa EXIF & tọa độ GPS"));
    }

    @Test
    public void testTimelineFolderFilterAndUploadPhotosOnlyGuard() {
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.TIMELINE_FOLDER_FILTER, true);
        PhotosTimelineFilter.setMode(PhotosTimelineFilter.MODE_BLOCKLIST);
        PhotosTimelineFilter.addFolder("Screenshots");
        assertFalse(PhotosHooks.shouldShowFolderInTimeline("/storage/emulated/0/DCIM/Screenshots/shot.png"));
        assertTrue(PhotosHooks.shouldShowFolderInTimeline("/storage/emulated/0/DCIM/Camera/IMG_01.jpg"));

        PhotosTimelineFilter.setMode(PhotosTimelineFilter.MODE_ALLOWLIST);
        assertTrue(PhotosHooks.shouldShowFolderInTimeline("Screenshots"));
        assertFalse(PhotosHooks.shouldShowFolderInTimeline("WhatsApp Images"));

        // Smart video backup cap is OFF by default so 4K video uploads are never blocked
        assertFalse(PhotosHooks.shouldSkipVideoBackup("video/mp4"));
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.SMART_VIDEO_BACKUP_CAP, true);
        PhotosSettings.setVideoBackupCapMb(0);
        assertTrue(PhotosHooks.shouldUploadPhotosOnly());
        assertTrue(PhotosHooks.shouldSkipVideoBackup("video/mp4"));
        assertTrue(PhotosHooks.shouldSkipVideoBackup("/DCIM/Camera/VID_4K_60FPS.mp4"));
        assertFalse(PhotosHooks.shouldSkipVideoBackup("image/jpeg"));

        // Size threshold modes: <50 MB cap allows 40 MB, skips 60 MB, never blocks images
        PhotosSettings.setVideoBackupCapMb(50);
        assertFalse(PhotosHooks.shouldUploadPhotosOnly());
        assertFalse(PhotosHooks.shouldSkipVideoBackupWithSize("video/mp4", 40L * 1024L * 1024L));
        assertTrue(PhotosHooks.shouldSkipVideoBackupWithSize("video/mp4", 60L * 1024L * 1024L));
        assertFalse(PhotosHooks.shouldSkipVideoBackupWithSize("image/jpeg", 120L * 1024L * 1024L));

        // Unlimited (-1) allows huge 4K videos
        PhotosSettings.setVideoBackupCapMb(-1);
        assertFalse(PhotosHooks.shouldSkipVideoBackupWithSize("video/mp4", 4L * 1024L * 1024L * 1024L));
    }

    @Test
    public void testTimelineSqlRewriterV83Hardening() {
        String folderSql = "SELECT * FROM media JOIN local_media ON media.dedup_key = local_media.dedup_key WHERE local_media.bucket_id = 12345";
        assertTrue(PhotosTimelineSqlRewriter.isFolderQuery(folderSql));
        assertEquals(folderSql, PhotosTimelineSqlRewriter.rewriteTimelineSqlQuery(folderSql, java.util.Collections.singleton("999")));
        assertTrue(PhotosTimelineSqlRewriter.isFolderQuery("SELECT * FROM memories WHERE state = 0"));
        assertTrue(PhotosTimelineSqlRewriter.isFolderQuery("SELECT * FROM edits WHERE status = 1"));

        String v83Timeline = "SELECT * FROM media WHERE media.is_deleted = 0 AND burst_media.bucket_id IS NULL "
                + "AND (media.owner_package_name IN('com.android.systemui') OR media.has_local = 1) "
                + "AND NOT owner_package_name IN('com.hidden.app') AND local_media.in_camera_folder = 1";
        Set<String> customOnly = new HashSet<>(java.util.Arrays.asList("123456"));
        String rewritten = PhotosTimelineSqlRewriter.rewriteTimelineSqlQuery(v83Timeline, customOnly);
        assertTrue(rewritten.contains("0=1 AND media.owner_package_name IN("));
        assertTrue(rewritten.contains("NOT owner_package_name IN("));
        assertFalse(rewritten.contains(" OR media.has_local = 1"));
        assertTrue(rewritten.contains("local_media.bucket_id IN (123456)"));
        assertTrue(rewritten.contains("media.has_local = 0"));

        assertFalse(PhotosTimelineSqlRewriter.isSafeBucketId("123; DROP TABLE media"));
        assertTrue(PhotosTimelineSqlRewriter.isSafeBucketId("-1739773001"));
        assertEquals(
                PhotosTimelineSqlRewriter.DEFAULT_CAMERA_BUCKET_ID,
                PhotosTimelineSqlRewriter.computeMediaStoreBucketId("/storage/emulated/0/DCIM/Camera")
        );

        assertTrue(PhotosTimelineSqlRewriter.isFolderQuery("SELECT * FROM media WHERE bucket_id=99"));
        assertTrue(PhotosTimelineSqlRewriter.isFolderQuery("SELECT * FROM media WHERE local_media.bucket_id IN(1,2)"));
        String notParenSql = "SELECT * FROM media WHERE media.is_deleted = 0 AND is_hidden = 0 "
                + "AND NOT (media.owner_package_name IN('com.hidden')) "
                + "AND local_media.in_camera_folder=1 AND +local_in_camera_folder = 1";
        String notParenOut = PhotosTimelineSqlRewriter.rewriteTimelineSqlQuery(notParenSql, customOnly);
        assertTrue(notParenOut.contains("NOT (media.owner_package_name IN('com.hidden'))"));
        assertTrue(notParenOut.contains("local_media.bucket_id IN (123456)"));
        assertTrue(notParenOut.contains("+local_in_camera_folder = -1"));

        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.TIMELINE_FOLDER_FILTER, true);
        PhotosTimelineFilter.setMode(PhotosTimelineFilter.MODE_ALLOWLIST);
        PhotosTimelineFilter.setConfiguredFolders(customOnly);
        String hookOut = PhotosHooks.rewriteTimelineSql(v83Timeline);
        assertTrue(hookOut.contains("local_media.bucket_id IN (123456)"));
        PhotosTimelineFilter.setConfiguredFolders(java.util.Collections.singleton("Screenshots"));
        String namedHookOut = PhotosHooks.rewriteTimelineSql(v83Timeline);
        assertTrue(namedHookOut.contains("local_media.bucket_id IN ("));
    }

    @Test
    public void testDuplicateInspectorExifPreviewDimmerAndCacheMemTrim() throws Exception {
        PhotosWaveVController.resetForTesting();

        // 1. Local Duplicate Photo SHA-256 Inspector
        String h1 = PhotosWaveVController.sha256Hex("photo-payload-A".getBytes(StandardCharsets.UTF_8));
        String h2 = PhotosWaveVController.sha256Hex("photo-payload-B".getBytes(StandardCharsets.UTF_8));
        java.util.List<PhotosWaveVController.MediaItem> items = java.util.Arrays.asList(
                new PhotosWaveVController.MediaItem(1L, "IMG_1.jpg", 204800L, h1),
                new PhotosWaveVController.MediaItem(2L, "IMG_1_copy.jpg", 204800L, h1),
                new PhotosWaveVController.MediaItem(3L, "IMG_2.jpg", 204800L, h2),
                new PhotosWaveVController.MediaItem(4L, "IMG_3.jpg", 99999L, h1)
        );
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.STORAGE_HYGIENE_CLEANER, true);
        PhotosWaveVController.DuplicateScanResult dupOn = PhotosWaveVController.scanDuplicateCandidates(items);
        assertTrue(dupOn.featureActive);
        assertEquals(1, dupOn.groups.size());
        assertEquals(204800L, dupOn.totalReclaimableBytes);
        String dupReport = PhotosWaveVController.formatDuplicateScanReport(dupOn, false);
        assertTrue(dupReport.contains("IMG_1.jpg"));
        assertTrue(dupReport.contains("200.0 KB"));

        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.STORAGE_HYGIENE_CLEANER, false);
        PhotosWaveVController.DuplicateScanResult dupOff = PhotosWaveVController.scanDuplicateCandidates(items);
        assertFalse(dupOff.featureActive);
        assertTrue(dupOff.groups.isEmpty());

        // 2. EXIF Privacy Preview (owned by EXIF_PRIVACY_SCRUBBER)
        ByteArrayOutputStream jpeg = new ByteArrayOutputStream();
        jpeg.write(new byte[]{(byte) 0xFF, (byte) 0xD8});
        byte[] exifWithGps = new byte[]{
                'E', 'x', 'i', 'f', 0, 0,
                'I', 'I', 0x2A, 0x00, 0x08, 0x00, 0x00, 0x00,
                0x01, 0x00,
                0x25, (byte) 0x88, 0x04, 0x00, 0x01, 0x00, 0x00, 0x00, 0x1A, 0x00, 0x00, 0x00
        };
        writeSegment(jpeg, 0xE1, exifWithGps);
        writeSegment(jpeg, 0xDA, new byte[]{0x01, 0x01, 0x00, 0x00, 0x3F, 0x00});
        jpeg.write(new byte[]{0x11, 0x22, (byte) 0xFF, (byte) 0xD9});

        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.EXIF_PRIVACY_SCRUBBER, true);
        PhotosWaveVController.PrivacyAuditSummary auditOn = PhotosWaveVController.auditJpegPrivacy(jpeg.toByteArray());
        assertTrue(auditOn.featureActive);
        assertTrue(auditOn.hasRisk);
        assertTrue(auditOn.hasGps);
        assertTrue(auditOn.hasExif);
        assertTrue(auditOn.badgeLabelEn.contains("GPS"));

        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.EXIF_PRIVACY_SCRUBBER, false);
        PhotosWaveVController.PrivacyAuditSummary auditOff = PhotosWaveVController.auditJpegPrivacy(jpeg.toByteArray());
        assertFalse(auditOff.featureActive);

        // 3. OLED Night Dimmer helper
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.OLED_NIGHT_DIMMER, true);
        assertTrue(PhotosWaveVController.resolveViewerDimmerAlpha(40, 22, true) > 80);
        assertEquals(0, PhotosWaveVController.resolveViewerDimmerAlpha(40, 14, true));
        assertTrue(PhotosWaveVController.resolveViewerDimmerAlpha(40, 14, false) > 80);
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.OLED_NIGHT_DIMMER, false);
        assertEquals(0, PhotosWaveVController.resolveViewerDimmerAlpha(40, 22, false));

        // 4. Low-Memory Expired Thumbnail Cache Trim (owned by CACHE_DIAGNOSTICS_CLEANER)
        java.nio.file.Path tmpCache = java.nio.file.Files.createTempDirectory("photos_thumb_guard_test");
        try {
            java.io.File thumbDir = new java.io.File(tmpCache.toFile(), "glide_thumb_cache");
            assertTrue(thumbDir.mkdirs());
            java.io.File oldThumb = new java.io.File(thumbDir, "old.jpg");
            java.nio.file.Files.write(oldThumb.toPath(), new byte[1024]);
            assertTrue(oldThumb.setLastModified(System.currentTimeMillis() - 48L * 60L * 60L * 1000L));

            PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.CACHE_DIAGNOSTICS_CLEANER, false);
            assertFalse(PhotosWaveVController.shouldTrimAtLevel(android.content.ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW));
            assertEquals(0L, PhotosWaveVController.trimExpiredThumbnails(tmpCache.toFile(), System.currentTimeMillis(), 3600_000L));
            assertTrue(oldThumb.exists());

            PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.CACHE_DIAGNOSTICS_CLEANER, true);
            assertTrue(PhotosWaveVController.shouldTrimAtLevel(android.content.ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW));
            long reclaimed = PhotosWaveVController.trimExpiredThumbnails(tmpCache.toFile(), System.currentTimeMillis(), 3600_000L);
            assertEquals(1024L, reclaimed);
            assertFalse(oldThumb.exists());
            assertTrue(PhotosWaveVController.getTotalTrimmedBytes() >= 1024L);
        } finally {
            java.io.File td = new java.io.File(tmpCache.toFile(), "glide_thumb_cache");
            java.io.File f = new java.io.File(td, "old.jpg");
            f.delete();
            td.delete();
            tmpCache.toFile().delete();
        }
    }

    @Test
    public void testCleanShareTokenValidationAndCameraMetadataParser() throws Exception {
        assertTrue(PhotosCleanShareProvider.isValidFileToken("0123456789abcdef0123456789abcdef.jpg"));
        assertTrue(PhotosCleanShareProvider.isValidFileToken("0123456789abcdef.jpg"));
        assertTrue(PhotosCleanShareProvider.isValidFileToken("0123456789abcdef.mp4"));
        assertEquals("image/jpeg", PhotosCleanShareProvider.shareType(0, 2));
        assertEquals("video/mp4", PhotosCleanShareProvider.shareType(2, 2));
        assertEquals("*/*", PhotosCleanShareProvider.shareType(1, 2));
        assertFalse(PhotosCleanShareProvider.isValidFileToken("../secret.jpg"));
        assertFalse(PhotosCleanShareProvider.isValidFileToken("short.jpg"));
        assertFalse(PhotosCleanShareProvider.isValidFileToken("0123456789abcdef.png"));
        assertFalse(PhotosCleanShareProvider.isValidFileToken(""));

        // Construct valid JPEG with SOF0 (4000x3000 = 12.0 MP), IFD0 (Make/Model/GPS/ExifIFD) + ExifIFD
        ByteArrayOutputStream jpeg = new ByteArrayOutputStream();
        jpeg.write(new byte[]{(byte) 0xFF, (byte) 0xD8});

        // SOF0 payload: precision=8, height=3000 (0x0BB8), width=4000 (0x0FA0), components=3
        byte[] sof0 = new byte[]{0x08, 0x0B, (byte) 0xB8, 0x0F, (byte) 0xA0, 0x03};
        writeSegment(jpeg, 0xC0, sof0);

        // Little-endian TIFF layout inside Exif APP1:
        // 0..7:   Header ("II", 0x002A, ifd0Off=8)
        // 8..61:  IFD0: count=4 (2B) + 4*12B=48B + nextIfd=0 (4B) => ends at 62
        // 62..68: Make "Google\0" (7B)
        // 70..81: Model "Pixel 9 Pro\0" (12B)
        // 82..147: ExifIFD: count=5 (2B) + 5*12B=60B + next=0 (4B) => ends at 148
        // 148..167: DateTimeOriginal "2026:12:11 10:20:30\0" (20B)
        // 168..175: FNumber 17/10 = f/1.7 (8B)
        // 176..183: ExposureTime 1/1000 = 1/1000s (8B)
        // 184..191: FocalLength 69/10 = 6.9mm (8B)
        byte[] tiff = new byte[192];
        tiff[0] = 'I'; tiff[1] = 'I';
        putU16LE(tiff, 2, 0x002A);
        putU32LE(tiff, 4, 8);
        // IFD0 count = 4
        putU16LE(tiff, 8, 4);
        putIfdEntryLE(tiff, 10, 0x010F, 2, 7, 62);   // Make
        putIfdEntryLE(tiff, 22, 0x0110, 2, 12, 70);  // Model
        putIfdEntryLE(tiff, 34, 0x8769, 4, 1, 82);   // ExifIFD pointer
        putIfdEntryLE(tiff, 46, 0x8825, 4, 1, 180);  // GPS IFD marker
        putAscii(tiff, 62, "Google\0");
        putAscii(tiff, 70, "Pixel 9 Pro\0");
        // ExifIFD count = 5
        putU16LE(tiff, 82, 5);
        putIfdEntryLE(tiff, 84, 0x9003, 2, 20, 148);  // DateTimeOriginal
        putIfdEntryLE(tiff, 96, 0x829D, 5, 1, 168);   // FNumber
        putIfdEntryLE(tiff, 108, 0x829A, 5, 1, 176);  // ExposureTime
        putIfdEntryLE(tiff, 120, 0x8827, 3, 1, 100);  // ISO 100 (inline SHORT)
        putIfdEntryLE(tiff, 132, 0x920A, 5, 1, 184);  // FocalLength
        putAscii(tiff, 148, "2026:12:11 10:20:30\0");
        putU32LE(tiff, 168, 17); putU32LE(tiff, 172, 10);
        putU32LE(tiff, 176, 1);  putU32LE(tiff, 180, 1000);
        putU32LE(tiff, 184, 69); putU32LE(tiff, 188, 10);

        ByteArrayOutputStream exifPayload = new ByteArrayOutputStream();
        exifPayload.write("Exif\u0000\u0000".getBytes(StandardCharsets.ISO_8859_1));
        exifPayload.write(tiff);
        writeSegment(jpeg, 0xE1, exifPayload.toByteArray());
        writeSegment(jpeg, 0xDA, new byte[]{0x01, 0x01, 0x00, 0x00, 0x3F, 0x00});
        jpeg.write(new byte[]{0x11, 0x22, (byte) 0xFF, (byte) 0xD9});

        PhotosExifScrubber.CameraMetadata meta = PhotosExifScrubber.extractCameraMetadata(jpeg.toByteArray());
        assertTrue(meta.validJpeg);
        assertEquals(4000, meta.width);
        assertEquals(3000, meta.height);
        assertEquals("12.0 MP", meta.formatMegapixels());
        assertEquals("Google Pixel 9 Pro", meta.cameraLabel());
        assertEquals("2026:12:11 10:20:30", meta.dateTimeOriginal);
        assertEquals("f/1.7", meta.fNumber);
        assertEquals("1/1000s", meta.exposureTime);
        assertEquals("ISO 100", meta.iso);
        assertEquals("6.9mm", meta.focalLength);
        assertTrue(meta.hasExif);
        assertTrue(meta.hasGps);
        assertEquals("f/1.7 · 1/1000s · ISO 100 · 6.9mm", meta.formatExposureSummary());
    }

    @Test
    public void trashRequestSaysHowManyItemsDidNotFit() {
        assertEquals(0, PhotosStorageHygieneEngine.leftOutOfTrashBatch(80));
        assertEquals(120, PhotosStorageHygieneEngine.leftOutOfTrashBatch(200));
    }

    @Test
    public void testStorageHygieneThreeZoneHashAndClustering() {
        PhotosStorageHygieneEngine.resetForTesting();
        byte[] a = new byte[24_000];
        byte[] b = new byte[24_000];
        for (int i = 0; i < a.length; i++) {
            a[i] = (byte) (i & 0xFF);
            b[i] = (byte) (i & 0xFF);
        }
        String hashA1 = PhotosStorageHygieneEngine.computeThreeZoneSha256(a);
        assertEquals(64, hashA1.length());
        assertEquals(hashA1, PhotosStorageHygieneEngine.computeThreeZoneSha256(b));

        // Flip 1 byte in the exact middle zone (head 4KB & tail 4KB stay identical!)
        b[12_000] ^= 0x5A;
        String hashB = PhotosStorageHygieneEngine.computeThreeZoneSha256(b);
        assertNotEquals("3-zone SHA-256 must detect mid-file differences", hashA1, hashB);

        PhotosStorageHygieneEngine.MediaCandidate older = new PhotosStorageHygieneEngine.MediaCandidate(
                10L, null, "IMG_001.jpg", "Camera", 500_000L, 1_700_000_000L, 0L, hashA1);
        PhotosStorageHygieneEngine.MediaCandidate copy1 = new PhotosStorageHygieneEngine.MediaCandidate(
                11L, null, "IMG_001 (1).jpg", "Downloads", 500_000L, 1_700_000_500L, 0L, hashA1);
        PhotosStorageHygieneEngine.MediaCandidate unique = new PhotosStorageHygieneEngine.MediaCandidate(
                12L, null, "IMG_002.jpg", "Camera", 500_000L, 1_700_000_100L, 0L, hashB);

        PhotosStorageHygieneEngine.HygieneAuditResult res = PhotosStorageHygieneEngine.clusterExactDuplicates(
                java.util.Arrays.asList(copy1, unique, older), 3);
        assertEquals(1, res.duplicateClusters.size());
        assertEquals(10L, res.duplicateClusters.get(0).keeper.id);
        assertEquals(1, res.actionableItems.size());
        assertEquals(11L, res.actionableItems.get(0).id);
        assertEquals(500_000L, res.reclaimableBytes);

        assertTrue(PhotosStorageHygieneEngine.isScreenshotMatch("Screenshots", "IMG_1.png"));
        assertTrue(PhotosStorageHygieneEngine.isScreenshotMatch("Pictures", "Screenshot_2026.png"));
        assertFalse(PhotosStorageHygieneEngine.isScreenshotMatch("Camera", "IMG_2026.jpg"));
        assertEquals("02:05", PhotosStorageHygieneEngine.formatDuration(125_000L));
        assertTrue(PhotosStorageHygieneEngine.formatBytes(1048576L).contains("MB"));
    }

    @Test
    public void testTimelineFilterBlocklistAndDiscoveredBuckets() {
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.TIMELINE_FOLDER_FILTER, true);
        Map<String, Set<String>> discovered = new HashMap<>();
        discovered.put("xiaomi gallery", java.util.Collections.singleton("-888999"));
        PhotosTimelineFilter.saveDiscoveredBuckets(discovered);
        Map<String, Set<String>> loaded = PhotosTimelineFilter.loadDiscoveredBuckets();
        assertTrue(loaded.containsKey("xiaomi gallery"));
        assertTrue(loaded.get("xiaomi gallery").contains("-888999"));

        PhotosTimelineFilter.setMode(PhotosTimelineFilter.MODE_BLOCKLIST);
        PhotosTimelineFilter.setConfiguredFolders(java.util.Collections.singleton("Xiaomi Gallery"));
        String sql = "SELECT * FROM media WHERE media.is_deleted = 0 AND burst_media.bucket_id IS NULL "
                + "AND (media.owner_package_name IN('com.android.systemui') OR media.has_local = 1) "
                + "AND local_media.in_camera_folder = 1";
        String out = PhotosHooks.rewriteTimelineSql(sql);
        assertTrue("Blocklist SQL must emit the folder gate for discovered bucket",
                out.contains("NOT EXISTS (SELECT 1 FROM local_media lm WHERE lm.dedup_key = media.dedup_key AND lm.bucket_id IN (-888999)"));
        assertTrue("Blocklist SQL must neutralize positive owner_package_name bypass",
                out.contains("0=1 AND media.owner_package_name IN("));
    }

    @Test
    public void testViewerGesturesVideoControlsBottomNavAndIconManager() {
        // 1. MX-style viewer edge zones & dominance guard
        assertEquals(-1, PhotosViewerGesturesController.classifyEdgeZone(100f, 1080));
        assertEquals(0, PhotosViewerGesturesController.classifyEdgeZone(540f, 1080));
        assertEquals(1, PhotosViewerGesturesController.classifyEdgeZone(980f, 1080));
        assertTrue(PhotosViewerGesturesController.isVerticalEdgeSwipe(10f, 80f, 24f));
        assertFalse(PhotosViewerGesturesController.isVerticalEdgeSwipe(90f, 40f, 24f));

        // 2. Video playback speed clamp, cycling & toggle guard
        assertEquals(0.5f, PhotosVideoPlaybackController.clampSpeed(0.1f), 0.001f);
        assertEquals(2.0f, PhotosVideoPlaybackController.clampSpeed(5.0f), 0.001f);
        assertEquals(1.0f, PhotosVideoPlaybackController.clampSpeed(Float.NaN), 0.001f);
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.VIDEO_PLAYBACK_CONTROLS, false);
        PhotosSettings.setVideoSpeedX100(150);
        assertEquals(1.0f, PhotosVideoPlaybackController.resolveEffectiveSpeed(), 0.001f);
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.VIDEO_PLAYBACK_CONTROLS, true);
        assertEquals(1.5f, PhotosVideoPlaybackController.resolveEffectiveSpeed(), 0.001f);
        assertEquals(2.0f, PhotosVideoPlaybackController.cycleNextSpeed(), 0.001f);
        assertEquals(200, PhotosSettings.getVideoSpeedX100());

        // 3. Bottom Nav classifier protects Photos tab & identifies removable tabs
        assertNull(PhotosBottomNavController.classifyTabKey("tab_photos", "Photos", 1, null));
        assertNull(PhotosBottomNavController.classifyTabKey("nav_photos", "Ảnh", 2, null));
        assertEquals(PhotosBottomNavController.TAB_ASK,
                PhotosBottomNavController.classifyTabKey("ask_photos_tab", "Ask", 3, null));
        assertEquals(PhotosBottomNavController.TAB_CREATE,
                PhotosBottomNavController.classifyTabKey("tab_create", "Tạo", 4, null));
        assertEquals(PhotosBottomNavController.TAB_UPDATES,
                PhotosBottomNavController.classifyTabKey("tab_sharing_updates", "Updates", 5, null));
        assertEquals(PhotosBottomNavController.TAB_COLLECTIONS,
                PhotosBottomNavController.classifyTabKey("tab_collections", "Bộ sưu tập", 6, null));
        assertEquals(PhotosBottomNavController.TAB_SEARCH,
                PhotosBottomNavController.classifyTabKey("tab_search", "Tìm kiếm", 7, null));

        // 4. Adaptive launcher icon preset registry (6 presets)
        assertEquals(6, PhotosIconManager.KEYS.length);
        assertEquals("prism", PhotosIconManager.normalizePresetKey("PRISM"));
        assertEquals("stock", PhotosIconManager.normalizePresetKey("unknown_xyz"));
        assertEquals(2, PhotosIconManager.indexOfKey("amoled"));
        assertFalse(PhotosIconManager.displayName(1, false).isEmpty());
        assertFalse(PhotosIconManager.displayName(1, true).isEmpty());

        // 5. Typed JSON export/import preserves new non-security settings
        PhotosSettings.setIconPreset("emerald");
        PhotosSettings.setVideoBackupCapMb(200);
        PhotosSettings.setVideoSpeedX100(125);
        PhotosSettings.setVideoLoopEnabled(true);
        PhotosSettings.setHiddenNavTabs(new HashSet<>(java.util.Arrays.asList("ask", "create")));
        String exported = PhotosSettings.exportJson();
        assertTrue(exported.contains("emerald"));
        assertTrue(exported.contains("200"));
        assertTrue(exported.contains("125"));
        assertTrue(exported.contains("ask"));
    }

    @Test
    public void testAll38FeaturesProvideDistinctWhenOnAndWhenOffExplanations() {
        assertEquals(61, PhotosPatchFeature.values().length);
        for (PhotosPatchFeature f : PhotosPatchFeature.values()) {
            assertNotNull("Missing descEn for " + f.id, f.descEn);
            assertNotNull("Missing descVi for " + f.id, f.descVi);
            assertNotNull("Missing offDescEn for " + f.id, f.offDescEn);
            assertNotNull("Missing offDescVi for " + f.id, f.offDescVi);
            assertTrue("Too short descEn for " + f.id, f.descEn.trim().length() >= 20);
            assertTrue("Too short descVi for " + f.id, f.descVi.trim().length() >= 20);
            assertTrue("Too short offDescEn for " + f.id, f.offDescEn.trim().length() >= 20);
            assertTrue("Too short offDescVi for " + f.id, f.offDescVi.trim().length() >= 20);
            assertNotEquals("ON and OFF EN must differ for " + f.id, f.descEn.trim(), f.offDescEn.trim());
            assertNotEquals("ON and OFF VI must differ for " + f.id, f.descVi.trim(), f.offDescVi.trim());

            PhotosSettings.setLanguage("en");
            assertEquals(f.descEn, f.getWhenOnDescription());
            assertEquals(f.offDescEn, f.getWhenOffDescription());
            PhotosSettings.setLanguage("vi");
            assertEquals(f.descVi, f.getWhenOnDescription());
            assertEquals(f.offDescVi, f.getWhenOffDescription());
        }
        PhotosSettings.setLanguage("auto");
    }

    private static void putU16LE(byte[] buf, int off, int v) {
        buf[off] = (byte) (v & 0xFF);
        buf[off + 1] = (byte) ((v >>> 8) & 0xFF);
    }

    private static void putU32LE(byte[] buf, int off, int v) {
        buf[off] = (byte) (v & 0xFF);
        buf[off + 1] = (byte) ((v >>> 8) & 0xFF);
        buf[off + 2] = (byte) ((v >>> 16) & 0xFF);
        buf[off + 3] = (byte) ((v >>> 24) & 0xFF);
    }

    private static void putIfdEntryLE(byte[] buf, int off, int tag, int type, int count, int valOrOff) {
        putU16LE(buf, off, tag);
        putU16LE(buf, off + 2, type);
        putU32LE(buf, off + 4, count);
        putU32LE(buf, off + 8, valOrOff);
    }

    @Test
    public void testViewerQuickStudioVisibleForSwipeGesturesAlone() {
        PhotosSettings.resetForTesting(new InMemoryPrefs());
        assertFalse(PhotosSettingsDialog.isQuickStudioVisible("viewer"));
        PhotosSettings.markApplied(PhotosPatchFeature.VIEWER_SWIPE_GESTURES.id);
        assertTrue(PhotosSettingsDialog.isQuickStudioVisible("viewer"));

        PhotosSettings.resetForTesting(new InMemoryPrefs());
        assertFalse(PhotosSettingsDialog.isQuickStudioVisible("viewer"));
        PhotosSettings.markApplied(PhotosPatchFeature.DISABLE_ULTRA_HDR_BOOST.id);
        assertTrue(PhotosSettingsDialog.isQuickStudioVisible("viewer"));
    }

    @Test
    public void testHighRefreshNeedsApplyChecksBothModeIdAndRefreshRate() {
        assertTrue(PhotosWindowController.needsHighRefreshApply(0, 60.0f, 2, 120.0f));
        assertTrue(PhotosWindowController.needsHighRefreshApply(2, 60.0f, 2, 120.0f));
        assertTrue(PhotosWindowController.needsHighRefreshApply(0, 120.0f, 2, 120.0f));
        assertFalse(PhotosWindowController.needsHighRefreshApply(2, 120.0f, 2, 120.0f));
        assertFalse(PhotosWindowController.needsHighRefreshApply(0, 0f, 0, 120.0f));
    }

    private static void putAscii(byte[] buf, int off, String s) {
        byte[] b = s.getBytes(StandardCharsets.ISO_8859_1);
        System.arraycopy(b, 0, buf, off, b.length);
    }

    static final class InMemoryPrefs implements SharedPreferences {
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
