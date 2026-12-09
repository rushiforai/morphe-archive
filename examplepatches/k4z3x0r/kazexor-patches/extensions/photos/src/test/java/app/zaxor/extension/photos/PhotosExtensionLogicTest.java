// extensions/photos/src/test/java/app/zaxor/extension/photos/PhotosExtensionLogicTest.java
// Java / JUnit 4 / Comprehensive logic, EXIF scrubber, URL sanitizer, DCIM, promo, backup & PBKDF2 security tests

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
        assertEquals(59, PhotosPatchFeature.values().length);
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
        assertEquals(1, PhotosHooks.cameraFolderDecision("/storage/emulated/0/DCIM/Camera/IMG_001.jpg"));
        assertEquals(0, PhotosHooks.cameraFolderDecision("/storage/emulated/0/DCIM/Screenshots/shot.png"));
        assertEquals(0, PhotosHooks.cameraFolderDecision("/storage/emulated/0/DCIM/Restored/old.jpg"));
        assertEquals(0, PhotosHooks.cameraFolderDecision("/storage/emulated/0/DCIM/Camera/mars_files/secret.jpg"));

        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.ONLY_REAL_CAMERA_DCIM, false);
        assertEquals(-1, PhotosHooks.cameraFolderDecision("/storage/emulated/0/DCIM/Screenshots/shot.png"));
    }

    @Test
    public void testPromoSuppressionPreservesLegalAndBrokenState() {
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
        // SOI
        jpeg.write(new byte[]{(byte) 0xFF, (byte) 0xD8});
        // APP0 JFIF (KEEP)
        byte[] app0 = "JFIF\u0000\u0001\u0001\u0000\u0000\u0001\u0000\u0001\u0000\u0000".getBytes(StandardCharsets.ISO_8859_1);
        writeSegment(jpeg, 0xE0, app0);
        // APP1 EXIF with little-endian TIFF IFD0 containing tag 0x8825 (GPS) (STRIP)
        byte[] exif = new byte[]{
                'E', 'x', 'i', 'f', 0, 0,
                'I', 'I', 0x2A, 0x00, 0x08, 0x00, 0x00, 0x00,
                0x01, 0x00, // 1 IFD entry
                0x25, (byte) 0x88, 0x04, 0x00, 0x01, 0x00, 0x00, 0x00, 0x1A, 0x00, 0x00, 0x00
        };
        writeSegment(jpeg, 0xE1, exif);
        // APP1 XMP (STRIP)
        writeSegment(jpeg, 0xE1, "http://ns.adobe.com/xap/1.0/\u0000<x:xmpmeta/>".getBytes(StandardCharsets.ISO_8859_1));
        // APP2 ICC_PROFILE (KEEP)
        writeSegment(jpeg, 0xE2, "ICC_PROFILE\u0000\u0001\u0001XYZ".getBytes(StandardCharsets.ISO_8859_1));
        // COM comment (STRIP)
        writeSegment(jpeg, 0xFE, "Camera Serial 99999".getBytes(StandardCharsets.ISO_8859_1));
        // SOS + entropy + EOI
        writeSegment(jpeg, 0xDA, new byte[]{0x01, 0x01, 0x00, 0x00, 0x3F, 0x00});
        jpeg.write(new byte[]{0x11, 0x22, 0x33, (byte) 0xFF, 0x00, 0x44, (byte) 0xFF, (byte) 0xD9});
        // Post-EOI Motion Photo trailer (STRIP)
        jpeg.write("ftypmp42FAKEVIDEO".getBytes(StandardCharsets.ISO_8859_1));

        PhotosExifScrubber.ScrubResult res = PhotosExifScrubber.inspectAndScrub(jpeg.toByteArray());
        assertTrue(res.report.validJpeg);
        assertTrue(res.report.hasExif);
        assertTrue(res.report.hasGpsTag);
        assertTrue(res.report.hasXmp);
        assertTrue(res.report.hasComment);
        assertTrue(res.report.hasPostEoiTrailer);
        assertNotNull(res.cleanedBytes);

        // Re-inspect scrubbed output: zero EXIF/GPS/XMP/COM/trailer, ICC preserved!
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

        // Attempt malicious injection of security key & out-of-range int via import
        String tampered = "{\"schema\":\"kazexor-photos-x0r-v1\",\"booleans\":{\"feat_biometric_app_lock\":false,\"feat_amoled_dark_theme\":false},\"integers\":{\"photos_viewer_brightness_pct\":999}}";
        assertTrue(PhotosSettings.importJson(tampered));
        assertTrue(PhotosSettings.isFeatureToggledOn(PhotosPatchFeature.BIOMETRIC_APP_LOCK));
        assertEquals(100, PhotosSettings.getViewerBrightnessPct()); // clamped to 100
        assertFalse(PhotosSettings.isFeatureToggledOn(PhotosPatchFeature.AMOLED_DARK_THEME));

        // Reset must preserve AppLock & PIN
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
        // 1. Crafted TIFF ifdOffset = 0x7FFFFFFF must NEVER throw ArrayIndexOutOfBoundsException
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

        // 2. Post-SOS EXIF/COM in progressive/multi-scan JPEG MUST be detected and stripped!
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

        // 3. Truncated JPEG (no SOS/EOI) must be rejected as invalid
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
    public void testPhenotypeManagerPresetsAndOverrides() {
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.PHENOTYPE_FLAG_MANAGER, true);
        PhotosPhenotypeManager.applyPreset(PhotosPhenotypeManager.PRESET_ULTRA_PIXEL);
        assertEquals(PhotosPhenotypeManager.PRESET_ULTRA_PIXEL, PhotosPhenotypeManager.getActivePreset());
        assertTrue(PhotosHooks.filterPhenotypeBool("PhotosEditor__enable_hdr_gainmap_editing", false));

        PhotosPhenotypeManager.setBooleanOverride("Custom__flag", true);
        PhotosPhenotypeManager.setLongOverride("Custom__limit", 42L);
        PhotosPhenotypeManager.setStringOverride("Custom__mode", "pro");
        assertTrue(PhotosHooks.filterPhenotypeBool("Custom__flag", false));
        assertEquals(42L, PhotosHooks.filterPhenotypeLong("Custom__limit", 0L));
        assertEquals("pro", PhotosHooks.filterPhenotypeString("Custom__mode", "stock"));

        PhotosPhenotypeManager.clearOverrides();
        assertEquals(0, PhotosPhenotypeManager.getOverrideCount());
        assertFalse(PhotosHooks.filterPhenotypeBool("Custom__flag", false));
    }

    @Test
    public void testTimelineFolderFilterAllowlistAndBlocklist() {
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.TIMELINE_FOLDER_FILTER, true);
        PhotosTimelineFilter.setMode(PhotosTimelineFilter.MODE_BLOCKLIST);
        PhotosTimelineFilter.addFolder("Screenshots");
        assertFalse(PhotosHooks.shouldShowFolderInTimeline("/storage/emulated/0/DCIM/Screenshots/shot.png"));
        assertTrue(PhotosHooks.shouldShowFolderInTimeline("/storage/emulated/0/DCIM/Camera/IMG_01.jpg"));

        PhotosTimelineFilter.setMode(PhotosTimelineFilter.MODE_ALLOWLIST);
        assertTrue(PhotosHooks.shouldShowFolderInTimeline("Screenshots"));
        assertFalse(PhotosHooks.shouldShowFolderInTimeline("WhatsApp Images"));
    }

    @Test
    public void testTimelineSqlRewriterV83Hardening() {
        // 1. Folder, item, memory, and upload-queue queries must NEVER be rewritten
        String folderSql = "SELECT * FROM media JOIN local_media ON media.dedup_key = local_media.dedup_key WHERE local_media.bucket_id = 12345";
        assertTrue(PhotosTimelineSqlRewriter.isFolderQuery(folderSql));
        assertEquals(folderSql, PhotosTimelineSqlRewriter.rewriteTimelineSqlQuery(folderSql, java.util.Collections.singleton("999")));
        assertTrue(PhotosTimelineSqlRewriter.isFolderQuery("SELECT * FROM memories WHERE state = 0"));
        assertTrue(PhotosTimelineSqlRewriter.isFolderQuery("SELECT * FROM edits WHERE status = 1"));

        // 2. Google Photos v8.3 qualified media.owner_package_name IN(...) neutralized while NOT owner_package_name IN(...) stays intact
        String v83Timeline = "SELECT * FROM media WHERE media.is_deleted = 0 AND burst_media.bucket_id IS NULL "
                + "AND (media.owner_package_name IN('com.android.systemui') OR media.has_local = 1) "
                + "AND NOT owner_package_name IN('com.hidden.app') AND local_media.in_camera_folder = 1";
        Set<String> customOnly = new HashSet<>(java.util.Arrays.asList("123456"));
        String rewritten = PhotosTimelineSqlRewriter.rewriteTimelineSqlQuery(v83Timeline, customOnly);
        assertTrue(rewritten.contains("0=1 AND media.owner_package_name IN("));
        assertTrue(rewritten.contains("NOT owner_package_name IN("));
        assertFalse(rewritten.contains(" OR media.has_local = 1"));
        assertTrue(rewritten.contains("local_media.bucket_id IN (123456)"));
        // Pure cloud-only syncing media (media.has_local = 0) preserved
        assertTrue(rewritten.contains("media.has_local = 0"));

        // 3. Rejects SQL-injection tokens in bucket IDs & verifies AOSP MediaStore bucket ID formula
        assertFalse(PhotosTimelineSqlRewriter.isSafeBucketId("123; DROP TABLE media"));
        assertTrue(PhotosTimelineSqlRewriter.isSafeBucketId("-1739773001"));
        assertEquals(
                PhotosTimelineSqlRewriter.DEFAULT_CAMERA_BUCKET_ID,
                PhotosTimelineSqlRewriter.computeMediaStoreBucketId("/storage/emulated/0/DCIM/Camera")
        );

        // 4. Review regressions: NOT (owner_package_name IN(...)), unspaced in_camera_folder=1,
        //    +local_in_camera_folder = 1, unspaced bucket_id=, and outer media.is_deleted = 0 anchoring
        assertTrue(PhotosTimelineSqlRewriter.isFolderQuery("SELECT * FROM media WHERE bucket_id=99"));
        assertTrue(PhotosTimelineSqlRewriter.isFolderQuery("SELECT * FROM media WHERE local_media.bucket_id IN(1,2)"));
        String notParenSql = "SELECT * FROM media WHERE media.is_deleted = 0 AND is_hidden = 0 "
                + "AND NOT (media.owner_package_name IN('com.hidden')) "
                + "AND local_media.in_camera_folder=1 AND +local_in_camera_folder = 1";
        String notParenOut = PhotosTimelineSqlRewriter.rewriteTimelineSqlQuery(notParenSql, customOnly);
        assertTrue("NOT (owner_package_name IN(...)) must NOT be inverted",
                notParenOut.contains("NOT (media.owner_package_name IN('com.hidden'))"));
        assertTrue("Unspaced local_media.in_camera_folder=1 must rewrite to custom buckets",
                notParenOut.contains("local_media.bucket_id IN (123456)"));
        assertTrue("+local_in_camera_folder = 1 must rewrite when camera is hidden",
                notParenOut.contains("+local_in_camera_folder = -1"));
        // Verify outer WHERE anchor ran before nested customMatch insertion
        int firstDeletedIdx = notParenOut.indexOf("media.is_deleted = 0");
        assertTrue(firstDeletedIdx >= 0 && notParenOut.substring(firstDeletedIdx).startsWith("media.is_deleted = 0 AND ((((media.canonical_media_key"));

        // 5. End-to-end live hook via PhotosHooks.rewriteTimelineSql (both numeric IDs and named UI folders)
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.TIMELINE_FOLDER_FILTER, true);
        PhotosTimelineFilter.setMode(PhotosTimelineFilter.MODE_ALLOWLIST);
        PhotosTimelineFilter.setConfiguredFolders(customOnly);
        String hookOut = PhotosHooks.rewriteTimelineSql(v83Timeline);
        assertTrue(hookOut.contains("local_media.bucket_id IN (123456)"));
        PhotosTimelineFilter.setConfiguredFolders(java.util.Collections.singleton("Screenshots"));
        String namedHookOut = PhotosHooks.rewriteTimelineSql(v83Timeline);
        assertTrue("Named UI folder allowlist must bridge to MediaStore bucket IDs",
                namedHookOut.contains("local_media.bucket_id IN ("));
    }

    @Test
    public void testToolkitQueueAndHooks() {
        PhotosToolkit.ExportItem item = PhotosToolkit.enqueueExport("content://media/1", "photo.jpg", 4096L);
        assertNotNull(item);
        assertEquals(1, PhotosToolkit.countByStatus(PhotosToolkit.STATUS_PENDING));

        PhotosToolkit.pauseQueue();
        assertTrue(PhotosToolkit.isQueuePaused());
        assertEquals(1, PhotosToolkit.countByStatus(PhotosToolkit.STATUS_PAUSED));

        PhotosToolkit.resumeQueue();
        assertFalse(PhotosToolkit.isQueuePaused());
        assertEquals(1, PhotosToolkit.countByStatus(PhotosToolkit.STATUS_PENDING));

        assertTrue(PhotosToolkit.markItemProgress(item.id, 4096L, PhotosToolkit.STATUS_COMPLETED, ""));
        assertEquals(1, PhotosToolkit.clearCompleted());
        assertEquals(0, PhotosToolkit.getQueueSnapshot().size());

        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.UPLOAD_PHOTOS_ONLY, true);
        assertTrue(PhotosHooks.shouldSkipVideoBackup("video/mp4"));
        assertTrue(PhotosHooks.shouldSkipVideoBackup("/DCIM/Camera/VID_001.mp4"));
        assertFalse(PhotosHooks.shouldSkipVideoBackup("image/jpeg"));

        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.FLOATING_TAB_BAR, true);
        PhotosSettings.setFloatingTabBarStyle("minimal");
        assertEquals(2, PhotosHooks.getFloatingTabBarStyleCode());

        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.AUTO_DOWNLOAD_AI_MODELS, true);
        assertTrue(PhotosHooks.shouldAutoSeedAiModels());
        assertTrue(PhotosHooks.shouldBypassMddWait());

        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.RESTORE_MADE_FOR_YOU, true);
        assertTrue(PhotosHooks.shouldRestoreMadeForYou());
        assertFalse(PhotosHooks.shouldSuppressPromo(FakeCategory.GTM, "made_for_you_carousel", FakeSurface.ALL_PHOTOS_GRID));

        assertTrue(PhotosHooks.isExynosEncoderName("OMX.Exynos.avc.encoder"));
        assertFalse(PhotosHooks.isExynosEncoderName("OMX.qcom.video.encoder.avc"));
    }

    @Test
    public void testSpoofFeaturesProfilesAndSystemFeatures() {
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.SPOOF_FEATURES, true);
        PhotosSettings.setSpoofProfile("auto");
        assertEquals("Pixel XL", PhotosHooks.spoofBuildField("MODEL", "Galaxy S24"));
        assertEquals("marlin", PhotosHooks.spoofBuildField("DEVICE", "e3q"));
        assertEquals(Boolean.TRUE, PhotosHooks.checkSpoofedSystemFeature("com.google.android.apps.photos.NEXUS_PRELOAD"));
        assertEquals(Boolean.TRUE, PhotosHooks.checkSpoofedSystemFeature("com.google.android.apps.photos.PIXEL_2016_PRELOAD"));

        PhotosSettings.setSpoofProfile("pixel_5");
        assertEquals("Pixel 5", PhotosHooks.spoofBuildField("MODEL", "Galaxy S24"));
        assertEquals("redfin", PhotosHooks.spoofBuildField("PRODUCT", "e3q"));
        assertEquals(Boolean.TRUE, PhotosHooks.checkSpoofedSystemFeature("com.google.android.apps.photos.PIXEL_2020_MIDYEAR_EXPERIENCE"));
        assertEquals(Boolean.FALSE, PhotosHooks.checkSpoofedSystemFeature("com.google.android.apps.photos.PIXEL_2024_EXPERIENCE"));

        PhotosSettings.setSpoofProfile("pixel_9_pro_xl");
        assertEquals("Pixel 9 Pro XL", PhotosHooks.spoofBuildField("MODEL", "Galaxy S24"));
        assertEquals(Boolean.TRUE, PhotosHooks.checkSpoofedSystemFeature("com.google.android.apps.photos.PIXEL_2024_EXPERIENCE"));
    }

    @Test
    public void testWavePNotesVaultSessionTimerAndGlobalLocaleImport() {
        assertFalse(PhotosNotesVault.addNote("   ", "empty title"));
        assertTrue(PhotosNotesVault.addNote("Kyoto\u202ETrip\u0007", "Golden pavilion\u2066 sunset"));
        assertEquals(1, PhotosNotesVault.listNotes().size());
        assertEquals("KyotoTrip", PhotosNotesVault.listNotes().get(0).title);
        assertEquals("Golden pavilion sunset", PhotosNotesVault.listNotes().get(0).body);
        assertTrue(PhotosNotesVault.exportJson().contains("KyotoTrip"));
        assertTrue(PhotosNotesVault.deleteNote(PhotosNotesVault.listNotes().get(0).id));
        assertTrue(PhotosNotesVault.listNotes().isEmpty());

        PhotosSettings.setViewerOrientationMode(99);
        assertEquals(3, PhotosSettings.getViewerOrientationMode());
        PhotosSettings.setVideoLoudnessMb(1200);
        assertEquals(800, PhotosSettings.getVideoLoudnessMb());
        PhotosSettings.setSessionReminderMinutes(5);
        assertEquals(15, PhotosSettings.getSessionReminderMinutes());
        assertFalse(PhotosWindowController.shouldTriggerViewingSessionBreak(14 * 60_000L, 15));
        assertTrue(PhotosWindowController.shouldTriggerViewingSessionBreak(15 * 60_000L, 15));

        String backup = "{\"schema\":\"kazexor-photos-x0r-v1\",\"integers\":{\"photos_video_loudness_mb\":500,\"photos_viewer_orientation\":2},\"strings\":{\"photos_language\":\"ckb\"}}";
        assertTrue(PhotosSettings.importJson(backup));
        assertEquals("ckb", PhotosSettings.getLanguage());
        assertEquals(500, PhotosSettings.getVideoLoudnessMb());
        assertEquals(2, PhotosSettings.getViewerOrientationMode());
    }

    @Test
    public void testWaveRJournalVaultProxyAndDisplaySettings() throws Exception {
        // 1. Offline Photo Journal Vault
        assertTrue(PhotosJournalVault.addNote("Kyoto Sunrise", "35mm f/1.8 golden hour"));
        assertTrue(PhotosJournalVault.addNote("Da Lat Pine Forest", "50mm foggy morning"));
        assertEquals(2, PhotosJournalVault.listNotes().size());
        assertEquals(1, PhotosJournalVault.searchNotes("kyoto").size());
        String exported = PhotosJournalVault.exportPlainText();
        assertTrue(exported.contains("Kyoto Sunrise"));
        assertTrue(exported.contains("Da Lat Pine Forest"));
        long firstId = PhotosJournalVault.listNotes().get(0).id;
        assertTrue(PhotosJournalVault.deleteNote(firstId));
        assertEquals(1, PhotosJournalVault.listNotes().size());

        // 2. Per-App Proxy Router (strict localhost bypass & valid endpoint routing)
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.PER_APP_PROXY_ROUTER, true);
        PhotosProxyRouter.configure("socks", "10.0.0.5", 1080);
        java.util.List<java.net.Proxy> extProxies = PhotosProxyRouter.resolveForUri(new java.net.URI("https://photos.google.com/"), null);
        assertEquals(1, extProxies.size());
        assertEquals(java.net.Proxy.Type.SOCKS, extProxies.get(0).type());
        java.util.List<java.net.Proxy> localProxies = PhotosProxyRouter.resolveForUri(new java.net.URI("http://127.0.0.1:8080/"), null);
        assertEquals(java.net.Proxy.NO_PROXY, localProxies.get(0));

        // 3. Orientation Lock, Font Scale & Session Guard clamping
        PhotosSettings.setOrientationMode("sensor_landscape");
        assertEquals("sensor_landscape", PhotosSettings.getOrientationMode());
        PhotosSettings.setOrientationMode("invalid_mode");
        assertEquals("auto", PhotosSettings.getOrientationMode());
        PhotosSettings.setFontScalePct(150);
        assertEquals(130, PhotosSettings.getFontScalePct());
        PhotosSettings.setFontScalePct(50);
        assertEquals(85, PhotosSettings.getFontScalePct());
        PhotosSessionGuard.setReminderMinutes(45);
        assertEquals(45, PhotosSessionGuard.getReminderMinutes());
    }

    @Test
    public void testWaveVFiveOriginalNonRootFeaturesOnAndOff() throws Exception {
        PhotosWaveVController.resetForTesting();

        // 1. PHOTOS_DUPLICATE_HASH_SCANNER (ON groups exact size+hash duplicates; OFF returns empty)
        String h1 = PhotosWaveVController.sha256Hex("photo-payload-A".getBytes(StandardCharsets.UTF_8));
        String h2 = PhotosWaveVController.sha256Hex("photo-payload-B".getBytes(StandardCharsets.UTF_8));
        java.util.List<PhotosWaveVController.MediaItem> items = java.util.Arrays.asList(
                new PhotosWaveVController.MediaItem(1L, "IMG_1.jpg", 204800L, h1),
                new PhotosWaveVController.MediaItem(2L, "IMG_1_copy.jpg", 204800L, h1),
                new PhotosWaveVController.MediaItem(3L, "IMG_2.jpg", 204800L, h2),
                new PhotosWaveVController.MediaItem(4L, "IMG_3.jpg", 99999L, h1)
        );
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.PHOTOS_DUPLICATE_HASH_SCANNER, true);
        PhotosWaveVController.DuplicateScanResult dupOn = PhotosWaveVController.scanDuplicateCandidates(items);
        assertTrue(dupOn.featureActive);
        assertEquals(1, dupOn.groups.size());
        assertEquals(204800L, dupOn.totalReclaimableBytes);
        String dupReport = PhotosWaveVController.formatDuplicateScanReport(dupOn, false);
        assertTrue(dupReport.contains("IMG_1.jpg"));
        assertTrue(dupReport.contains("200.0 KB"));

        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.PHOTOS_DUPLICATE_HASH_SCANNER, false);
        PhotosWaveVController.DuplicateScanResult dupOff = PhotosWaveVController.scanDuplicateCandidates(items);
        assertFalse(dupOff.featureActive);
        assertTrue(dupOff.groups.isEmpty());
        assertEquals(0L, dupOff.totalReclaimableBytes);

        // 2. PHOTOS_EXIF_PRIVACY_PREVIEW (ON detects GPS+EXIF risk; OFF inactive)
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

        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.PHOTOS_EXIF_PRIVACY_PREVIEW, true);
        PhotosWaveVController.PrivacyAuditSummary auditOn = PhotosWaveVController.auditJpegPrivacy(jpeg.toByteArray());
        assertTrue(auditOn.featureActive);
        assertTrue(auditOn.hasRisk);
        assertTrue(auditOn.hasGps);
        assertTrue(auditOn.hasExif);
        assertTrue(auditOn.badgeLabelEn.contains("GPS"));
        PhotosExifScrubber.ScrubResult scrubPreview = PhotosExifScrubber.inspectAndScrub(jpeg.toByteArray());
        String exifReport = PhotosWaveVController.formatExifAuditReport("IMG_TEST.jpg", scrubPreview.report, false);
        assertTrue(exifReport.contains("IMG_TEST.jpg"));
        assertTrue(exifReport.contains("GPS Tag: PRESENT"));
        assertTrue(exifReport.contains("EXIF (APP1): PRESENT"));
        assertTrue(exifReport.contains("IPTC (APP13): Clean"));

        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.PHOTOS_EXIF_PRIVACY_PREVIEW, false);
        PhotosWaveVController.PrivacyAuditSummary auditOff = PhotosWaveVController.auditJpegPrivacy(jpeg.toByteArray());
        assertFalse(auditOff.featureActive);
        assertFalse(auditOff.hasRisk);

        // 3. PHOTOS_OLED_VIEWER_DIMMER (ON dims at night/always; OFF returns 0)
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.PHOTOS_OLED_VIEWER_DIMMER, true);
        assertTrue(PhotosWaveVController.resolveViewerDimmerAlpha(40, 22, true) > 80);
        assertEquals(0, PhotosWaveVController.resolveViewerDimmerAlpha(40, 14, true));
        assertTrue(PhotosWaveVController.resolveViewerDimmerAlpha(40, 14, false) > 80);

        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.PHOTOS_OLED_VIEWER_DIMMER, false);
        assertEquals(0, PhotosWaveVController.resolveViewerDimmerAlpha(40, 22, false));

        // 4. PHOTOS_HIGH_CONTRAST_DATES (WCAG AA >= 4.5:1 ratio, date matching, ON vs OFF)
        assertTrue(PhotosWaveVController.isDateHeaderCandidate("Today"));
        assertTrue(PhotosWaveVController.isDateHeaderCandidate("Mon, May 12"));
        assertTrue(PhotosWaveVController.isDateHeaderCandidate("Hôm qua"));
        assertFalse(PhotosWaveVController.isDateHeaderCandidate("Settings & Backup"));
        assertTrue(PhotosWaveVController.computeContrastRatio(
                PhotosWaveVController.HC_DARK_TEXT_ARGB, PhotosWaveVController.HC_DARK_BG_ARGB) >= 10.0);
        assertTrue(PhotosWaveVController.computeContrastRatio(
                PhotosWaveVController.HC_LIGHT_TEXT_ARGB, PhotosWaveVController.HC_LIGHT_BG_ARGB) >= 10.0);

        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.PHOTOS_HIGH_CONTRAST_DATES, true);
        assertEquals(PhotosWaveVController.HC_DARK_TEXT_ARGB, PhotosWaveVController.resolveHighContrastHeaderTextColor(true));
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.PHOTOS_HIGH_CONTRAST_DATES, false);
        assertEquals(0, PhotosWaveVController.resolveHighContrastHeaderTextColor(true));

        // 5. PHOTOS_THUMBNAIL_MEM_GUARD (ON trims expired thumbnail cache only; OFF is no-op)
        java.nio.file.Path tmpCache = java.nio.file.Files.createTempDirectory("photos_thumb_guard_test");
        try {
            java.io.File thumbDir = new java.io.File(tmpCache.toFile(), "glide_thumb_cache");
            assertTrue(thumbDir.mkdirs());
            java.io.File oldThumb = new java.io.File(thumbDir, "old.jpg");
            java.nio.file.Files.write(oldThumb.toPath(), new byte[1024]);
            assertTrue(oldThumb.setLastModified(System.currentTimeMillis() - 48L * 60L * 60L * 1000L));

            PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.PHOTOS_THUMBNAIL_MEM_GUARD, false);
            assertFalse(PhotosWaveVController.shouldTrimAtLevel(android.content.ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW));
            assertEquals(0L, PhotosWaveVController.trimExpiredThumbnails(tmpCache.toFile(), System.currentTimeMillis(), 3600_000L));
            assertTrue(oldThumb.exists());

            PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.PHOTOS_THUMBNAIL_MEM_GUARD, true);
            assertTrue(PhotosWaveVController.shouldTrimAtLevel(android.content.ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW));
            assertFalse(PhotosWaveVController.onMemoryTrimAsync(null, android.content.ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW));
            assertFalse(PhotosWaveVController.isTrimInFlight());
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
