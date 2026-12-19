/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/photos/src/test/java/app/zaxor/extension/photos/PhotosWave30ProEnginesTest.java

package app.zaxor.extension.photos;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class PhotosWave30ProEnginesTest {

    @Test
    public void wave1_slideshowTimestampsAndVisibility() {
        long[] pts = PhotosPrintAndSocialEngine.computeSlideshowTimestampsUs(4, 500);
        assertEquals(4, pts.length);
        assertEquals(0L, pts[0]);
        assertEquals(500_000L, pts[1]);
        assertEquals(1_500_000L, pts[3]);
        assertTrue(PhotosSettingsDialog.isQuickStudioVisible("wave1_print_social"));
    }

    @Test
    public void wave2_appSourceDateParserFolderAndHeatmap() {
        assertEquals("Zalo", PhotosSmartLibraryEngine.classifyAppSource("Pictures/Zalo/", "zphoto_123.jpg"));
        assertEquals("Messenger / Facebook", PhotosSmartLibraryEngine.classifyAppSource("Pictures/Messenger/", "received_1.jpg"));
        assertEquals("Telegram", PhotosSmartLibraryEngine.classifyAppSource("Pictures/Telegram/", "img.jpg"));
        assertEquals("Shopee", PhotosSmartLibraryEngine.classifyAppSource("Pictures/Shopee/", "item.jpg"));
        assertEquals("Screenshots", PhotosSmartLibraryEngine.classifyAppSource("DCIM/Screenshots/", "Screenshot_2026.png"));

        assertEquals("2026:12:13 08:30:45", PhotosSmartLibraryEngine.parseDateFromFilename("IMG_20261213_083045.jpg"));
        assertEquals("2025:04:09 12:00:00", PhotosSmartLibraryEngine.parseDateFromFilename("Screenshot_2025-04-09.png"));
        assertNotNull(PhotosSmartLibraryEngine.parseDateFromFilename("zalo_1700000000000.jpg"));
        assertNull(PhotosSmartLibraryEngine.parseDateFromFilename("random_pic.jpg"));

        assertTrue(PhotosSmartLibraryEngine.isLikelyReceiptOrQr(null, "VietQR_transfer_123.png"));
        assertEquals("2026/12", PhotosSmartLibraryEngine.planYearMonthFolder(1797120000000L));

        Map<String, Long> map = new LinkedHashMap<>();
        map.put("RAW/DNG", 500L * 1024 * 1024);
        map.put("4K MP4", 500L * 1024 * 1024);
        String heatmap = PhotosSmartLibraryEngine.formatStorageHeatmap(map);
        assertTrue(heatmap.contains("RAW/DNG"));
        assertTrue(heatmap.contains("50%"));
        assertTrue(PhotosSettingsDialog.isQuickStudioVisible("wave2_smart_lib"));
    }

    @Test
    public void wave3_storySplitJoinMotionExtractAndSpeed() {
        List<long[]> segs = PhotosLosslessVideoEngine.planStorySplitSegments(95_000_000L, 30_000_000L);
        assertEquals(4, segs.size());
        assertEquals(0L, segs.get(0)[0]);
        assertEquals(30_000_000L, segs.get(0)[1]);
        assertEquals(95_000_000L, segs.get(3)[1]);

        long[] offsets = PhotosLosslessVideoEngine.planJoinOffsetsUs(new long[]{10_000_000L, 25_000_000L, 5_000_000L});
        assertArrayEquals(new long[]{0L, 10_000_000L, 35_000_000L}, offsets);

        // Synthetic JPEG + embedded MP4 ftyp box
        byte[] fakeMotion = new byte[]{
                (byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xD9,
                0x00, 0x00, 0x00, 0x14, 'f', 't', 'y', 'p', 'i', 's', 'o', 'm',
                0x00, 0x00, 0x02, 0x00, 'm', 'p', '4', '1'
        };
        byte[] mp4 = PhotosLosslessVideoEngine.extractMotionPhotoMp4(fakeMotion);
        assertNotNull(mp4);
        assertEquals(20, mp4.length);
        assertEquals('f', mp4[4]);

        assertEquals(500_000L, PhotosLosslessVideoEngine.computeScaledTimestampUs(1_000_000L, 2.0f));
        assertEquals(2_000_000L, PhotosLosslessVideoEngine.computeScaledTimestampUs(1_000_000L, 0.5f));
        assertTrue(PhotosSettingsDialog.isQuickStudioVisible("wave3_lossless_vid"));
    }

    @Test
    public void wave4_aiProvenanceStripGeofenceAesAndAudit() throws Exception {
        byte[] sampleXmp = "c2pa trainedAlgorithmicMedia hdrgm:Version Adobe Photoshop".getBytes(StandardCharsets.ISO_8859_1);
        PhotosForensicPrivacyEngine.ProvenanceReport rep = PhotosForensicPrivacyEngine.inspectAiProvenance(sampleXmp);
        assertTrue(rep.aiDetected);
        assertTrue(rep.hasC2pa);
        assertTrue(rep.hasGainMap);
        assertTrue(rep.markers.contains("Adobe Photoshop"));

        // Synthetic JPEG with APP1 (0xE1) metadata segment + SOS (0xDA)
        ByteArrayOutputStream jpeg = new ByteArrayOutputStream();
        jpeg.write(new byte[]{(byte) 0xFF, (byte) 0xD8}); // SOI
        jpeg.write(new byte[]{(byte) 0xFF, (byte) 0xE1, 0x00, 0x06, 'E', 'x', 'i', 'f'}); // APP1 to strip
        jpeg.write(new byte[]{(byte) 0xFF, (byte) 0xDA, 0x01, 0x02, (byte) 0xFF, (byte) 0xD9}); // SOS..EOI
        byte[] stripped = PhotosForensicPrivacyEngine.stripAiAndMetadataJpeg(jpeg.toByteArray());
        assertEquals(8, stripped.length);
        assertEquals((byte) 0xDA, stripped[3]);

        assertTrue(PhotosForensicPrivacyEngine.isInsideHomeGeofence(21.0285, 105.8542, 21.0290, 105.8545, 500.0));
        assertFalse(PhotosForensicPrivacyEngine.isInsideHomeGeofence(10.7769, 106.7009, 21.0285, 105.8542, 500.0));

        Map<String, byte[]> files = new LinkedHashMap<>();
        files.put("a.txt", "secret-photo-bytes".getBytes(StandardCharsets.UTF_8));
        char[] pass = "KazeXor2026!".toCharArray();
        byte[] enc = PhotosForensicPrivacyEngine.exportEncryptedAlbumArchive(files, pass);
        byte[] decZip = PhotosForensicPrivacyEngine.decryptAlbumArchive(enc, pass);
        assertTrue(decZip.length > 20);
        assertEquals('P', decZip[0]);
        assertEquals('K', decZip[1]);

        List<String> audit = PhotosForensicPrivacyEngine.auditExifConsistency(1000000000L, 0L, 300, 300);
        assertTrue(audit.contains("EXIF_DATE_MISSING"));
        assertTrue(audit.contains("LOW_RES_RECOMPRESSED"));
        assertTrue(PhotosSettingsDialog.isQuickStudioVisible("wave4_forensic_priv"));
    }

    @Test
    public void wave5_cubeLutGpsCityAndQrAction() {
        String tinyLut = "TITLE \"Test\"\nLUT_3D_SIZE 2\n"
                + "0.0 0.0 0.0\n1.0 0.0 0.0\n0.0 1.0 0.0\n1.0 1.0 0.0\n"
                + "0.0 0.0 1.0\n1.0 0.0 1.0\n0.0 1.0 1.0\n1.0 1.0 1.0\n";
        PhotosProPhotographyEngine.CubeLut lut = PhotosProPhotographyEngine.parseCubeLut(tinyLut);
        assertNotNull(lut);
        assertEquals(2, lut.size);
        assertEquals(24, lut.rgb.length);

        assertEquals("Ha Noi", PhotosProPhotographyEngine.bucketByGpsCityRegion(21.0285, 105.8542));
        assertEquals("Ho Chi Minh City", PhotosProPhotographyEngine.bucketByGpsCityRegion(10.7769, 106.7009));
        assertEquals("Da Nang", PhotosProPhotographyEngine.bucketByGpsCityRegion(16.0544, 108.2022));

        assertEquals("WIFI:KazeLab5G", PhotosProPhotographyEngine.parseQrPayloadAction("WIFI:T:WPA;S:KazeLab5G;P:12345678;;"));
        assertEquals("VIETQR_BANK_TRANSFER", PhotosProPhotographyEngine.parseQrPayloadAction("00020101021238570010A00000072701270006970436"));
        assertEquals("URL:https://github.com/k4z3x0r/kazexor-patches",
                PhotosProPhotographyEngine.parseQrPayloadAction("https://github.com/k4z3x0r/kazexor-patches"));
        assertTrue(PhotosSettingsDialog.isQuickStudioVisible("wave5_pro_photo"));
    }

    @Test
    public void recoveryAndCloudBackupCounter_workCorrectly() {
        assertTrue(PhotosWindowController.isStockPhotosSettingsClass("com.google.android.apps.photos.settings.SettingsActivity"));
        assertTrue(PhotosWindowController.isStockPhotosSettingsClass("com.google.android.apps.photos.settings.SettingsActivityV2"));
        assertFalse(PhotosWindowController.isStockPhotosSettingsClass("com.google.android.apps.photos.backup.settings.FolderBackupSettingsActivity"));
        assertFalse(PhotosWindowController.isStockPhotosSettingsClass("com.google.android.apps.photos.backup.settings.BackupSettingsActivity"));
        assertFalse(PhotosWindowController.isStockPhotosSettingsClass("com.google.android.apps.photos.settings.AutoBackupSettingsActivity"));
        assertFalse(PhotosWindowController.isStockPhotosSettingsClass("com.google.android.apps.photos.settings.DeviceFoldersActivity"));
        assertFalse(PhotosWindowController.isStockPhotosSettingsClass("app.zaxor.extension.photos.PhotosSettingsActivity"));
        assertFalse(PhotosWindowController.isStockPhotosSettingsClass("com.google.android.apps.photos.home.HomeActivity"));

        PhotosBackupHealthMonitor.CloudBackupCount c = new PhotosBackupHealthMonitor.CloudBackupCount(1240, 85, true);
        assertEquals(1325, c.totalBackedUp());
        assertTrue(c.formatLine(true).contains("1325 mục (1240 ảnh · 85 video)"));
        assertTrue(c.formatLine(false).contains("1325 items (1240 photos · 85 videos)"));
        assertEquals("1325 đã sao lưu", c.formatShortBadge(true));
        assertEquals("\u2601\uFE0F Tổng 1325 (1240 ảnh · 85 video)", c.formatCompactCloudSummary(true));
        assertEquals("\u2601\uFE0F Total 1325 (1240 photos · 85 videos)", c.formatCompactCloudSummary(false));
        assertEquals("\u2601\uFE0F 1240 ảnh · 85 video đã lưu", c.formatSavedCountsOnly(true));
        assertEquals("\u2601\uFE0F 1240 photos · 85 videos saved", c.formatSavedCountsOnly(false));
        assertEquals(
                "\u2601\uFE0F Tổng 1325 (1240 ảnh · 85 video) • 35 tính năng",
                PhotosWindowController.buildSettingsEntrySubtitle(true, 35, false, c)
        );
        assertEquals(
                "\u2601\uFE0F Total 1325 (1240 photos · 85 videos) • 35 active",
                PhotosWindowController.buildSettingsEntrySubtitle(false, 35, false, c)
        );
    }

    @Test
    public void walAwareDbSelection_exactLocalCloudDelta_andAnalyticsTotals() throws Exception {
        // 1. WAL-aware active DB selection
        File dir = Files.createTempDirectory("photos-wal-test").toFile();
        try {
            File db0 = new File(dir, "gphotos0.db");
            File db1 = new File(dir, "gphotos1.db");
            File wal1 = new File(dir, "gphotos1.db-wal");
            assertTrue(db0.createNewFile());
            assertTrue(db1.createNewFile());
            assertTrue(wal1.createNewFile());
            assertTrue(db0.setLastModified(2_000_000L));
            assertTrue(db1.setLastModified(1_000_000L));
            assertTrue(wal1.setLastModified(3_000_000L));

            // Logical size (db + wal) selects the primary library so a small secondary account sync
            // never hijacks the main library total.
            Files.write(db0.toPath(), new byte[1024]);
            Files.write(db1.toPath(), new byte[128]);
            Files.write(wal1.toPath(), new byte[64]);
            assertTrue(db0.setLastModified(2_000_000L));
            assertTrue(db1.setLastModified(1_000_000L));
            assertTrue(wal1.setLastModified(3_000_000L));
            assertEquals(3_000_000L, PhotosBackupHealthMonitor.effectiveSqliteLastModified(db1));
            assertEquals(192L, PhotosBackupHealthMonitor.effectiveSqliteLogicalSize(db1));
            File chosen = PhotosBackupHealthMonitor.selectActiveGPhotosDb(
                    new File[]{db0, db1},
                    new String[]{"gphotos0.db", "gphotos1.db"}
            );
            assertEquals(db0.getAbsolutePath(), chosen.getAbsolutePath());

            // Tie-break prefers gphotos0.db when logical size and mtime match
            Files.write(db1.toPath(), new byte[1024]);
            Files.write(wal1.toPath(), new byte[0]);
            assertTrue(db0.setLastModified(2_000_000L));
            assertTrue(db1.setLastModified(2_000_000L));
            assertTrue(wal1.setLastModified(2_000_000L));
            File tied = PhotosBackupHealthMonitor.selectActiveGPhotosDb(
                    new File[]{db1, db0},
                    new String[]{"gphotos1.db", "gphotos0.db"}
            );
            assertEquals(db0.getAbsolutePath(), tied.getAbsolutePath());
        } finally {
            File[] list = dir.listFiles();
            if (list != null) {
                for (File f : list) f.delete();
            }
            dir.delete();
        }

        // 2. Exact dedup-key LocalCloudDeltaReport vs fallback estimate
        PhotosBackupHealthMonitor.LocalCloudDeltaReport exact =
                new PhotosBackupHealthMonitor.LocalCloudDeltaReport(500, 2000, 400, true);
        assertTrue(exact.exactMatch);
        assertEquals(400, exact.matchedLocalKeys);
        assertEquals(100, exact.estimatedUnbacked);
        assertTrue(exact.formatDeltaLine(true).contains("100 chưa sao lưu"));
        assertFalse(exact.formatDeltaLine(true).contains("~100"));

        PhotosBackupHealthMonitor.LocalCloudDeltaReport fallback =
                new PhotosBackupHealthMonitor.LocalCloudDeltaReport(500, 2000);
        assertFalse(fallback.exactMatch);
        assertEquals(0, fallback.estimatedUnbacked);
        assertTrue(fallback.formatDeltaLine(true).contains("~0 chưa sao lưu"));

        // 3. Analytics totalPhotoCount sums regular photos + screenshots + RAW
        List<PhotosRawAndAnalyticsEngine.AnalyticsEntry> entries = Arrays.asList(
                new PhotosRawAndAnalyticsEngine.AnalyticsEntry("Camera", "IMG_001.jpg", "image/jpeg", 1024L, 1700000000000L, false),
                new PhotosRawAndAnalyticsEngine.AnalyticsEntry("Screenshots", "Screenshot_001.png", "image/png", 512L, 1700000000000L, false),
                new PhotosRawAndAnalyticsEngine.AnalyticsEntry("Camera", "RAW_001.dng", "image/x-adobe-dng", 4096L, 1700000000000L, false),
                new PhotosRawAndAnalyticsEngine.AnalyticsEntry("Camera", "VID_001.mp4", "video/mp4", 8192L, 1700000000000L, true)
        );
        PhotosRawAndAnalyticsEngine.GalleryAnalyticsReport report =
                PhotosRawAndAnalyticsEngine.computeGalleryAnalytics(entries, Collections.<PhotosExifScrubber.CameraMetadata>emptyList());
        assertEquals(4, report.totalItems);
        assertEquals(1, report.photoCount);
        assertEquals(1, report.screenshotCount);
        assertEquals(1, report.rawCount);
        assertEquals(3, report.totalPhotoCount());
        assertEquals(1, report.videoCount);
        String viSummary = PhotosRawAndAnalyticsEngine.formatAnalyticsReport(report, true);
        assertTrue(viSummary.contains("4 tệp (3 ảnh · 1 video)"));
        String enSummary = PhotosRawAndAnalyticsEngine.formatAnalyticsReport(report, false);
        assertTrue(enSummary.contains("4 items (3 photos · 1 videos)"));
    }
}
