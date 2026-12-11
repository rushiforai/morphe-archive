/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/test/java/app/zaxor/extension/photos/PhotosWave22FeaturesTest.java
// Java / JUnit 4 / Exhaustive deterministic verification of ALL 22 clean-room Google Photos X0R features

package app.zaxor.extension.photos;

import android.content.SharedPreferences;

import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import static org.junit.Assert.*;

/**
 * Verifies every single one of the 22 clean-room Google Photos features (#1–#22) deterministically
 * on the JVM with real binary protocols (ISO/IEC 18004 QR + GF(256) Reed-Solomon, EMVCo VietQR
 * CRC-16, GIF89a LZW, ITU-T T.81 JPEG COM + GPS IFD, ZIP round-trip, Median-Cut, PBKDF2 Guest PIN).
 */
public class PhotosWave22FeaturesTest {

    @Before
    public void setUp() {
        PhotosSettings.resetForTesting(new InMemoryPrefs());
        for (PhotosPatchFeature f : PhotosPatchFeature.values()) {
            PhotosSettings.markApplied(f.id);
        }
    }

    // ---- #1, #2, #12, #13: Viewer & Window Guards (Ultra HDR, Memories, Cast, Safe Delete) ----

    @Test
    public void testFeature01_02_12_13_WindowGuardsAndTwoTapSafety() {
        // #1 Disable Ultra HDR Flashbang Boost defaults OFF (Smart Recommended) and toggles live
        assertFalse(PhotosPatchFeature.DISABLE_ULTRA_HDR_BOOST.defaultEnabled);
        assertTrue(PhotosPatchFeature.DISABLE_ULTRA_HDR_BOOST.liveToggle);
        assertFalse(PhotosSettings.isFeatureActive(PhotosPatchFeature.DISABLE_ULTRA_HDR_BOOST));
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.DISABLE_ULTRA_HDR_BOOST, true);
        assertTrue(PhotosSettings.isFeatureActive(PhotosPatchFeature.DISABLE_ULTRA_HDR_BOOST));

        // #2 Hide Memories / Spotlight Carousel classifier
        assertTrue(PhotosWindowController.isMemoriesCarouselCandidate(
                "photos_memories_carousel_container", null, "RecyclerView"));
        assertTrue(PhotosWindowController.isMemoriesCarouselCandidate(
                "container", "Memories spotlight", "FrameLayout"));
        assertTrue(PhotosWindowController.isMemoriesCarouselCandidate(
                "row", "Kỷ niệm nổi bật", "LinearLayout"));
        assertFalse(PhotosWindowController.isMemoriesCarouselCandidate(
                "photo_grid_recycler", "Photo taken on May 1", "RecyclerView"));

        // #12 Hide / 2-Tap Confirm Cast Button Guard
        assertTrue(PhotosWindowController.isCastButtonCandidate("media_route_button", null, "MediaRouteButton"));
        assertTrue(PhotosWindowController.isCastButtonCandidate("action_btn", "Cast to TV", "ImageButton"));
        assertTrue(PhotosWindowController.isCastButtonCandidate("action_btn", "Truyền lên màn hình", "ImageButton"));
        assertFalse(PhotosWindowController.isCastButtonCandidate("share_btn", "Share photo", "ImageButton"));
        assertEquals(1, PhotosSettings.getCastGuardMode());
        PhotosSettings.setCastGuardMode(0);
        assertEquals(0, PhotosSettings.getCastGuardMode());

        // #13 Safe Delete & Cloud-Sync Warning Guard
        assertTrue(PhotosWindowController.isDeleteButtonCandidate("trash_button", "Delete"));
        assertTrue(PhotosWindowController.isDeleteButtonCandidate("action_btn", "Move to trash"));
        assertTrue(PhotosWindowController.isDeleteButtonCandidate("action_btn", "Chuyển vào thùng rác"));
        assertFalse(PhotosWindowController.isDeleteButtonCandidate("edit_button", "Edit photo"));

        // Deterministic 2-tap guard timing window
        assertTrue("First tap must be intercepted",
                PhotosWindowController.shouldInterceptTwoTapGuard(10_000L, 0L, 3_000L));
        assertFalse("Second tap inside 3s window must pass",
                PhotosWindowController.shouldInterceptTwoTapGuard(12_500L, 10_000L, 3_000L));
        assertTrue("Tap after window expires must be intercepted again",
                PhotosWindowController.shouldInterceptTwoTapGuard(14_500L, 10_000L, 3_000L));
    }

    // ---- #3, #14, #18: Offline Search, Full Sort-By-Size Explorer & Missing-Metadata Auditor ----

    @Test
    public void testFeature03_14_18_OfflineSearchSortBySizeAndMissingMetadataAudit() {
        long y2026 = 1778000000000L; // 2026
        long y2024 = 1715000000000L; // 2024
        List<PhotosSearchAndFilterEngine.IndexedMedia> items = Arrays.asList(
                new PhotosSearchAndFilterEngine.IndexedMedia(
                        1L, null, "PXL_20260501_100000.jpg", "Camera", "image/jpeg",
                        4_500_000L, y2026, 4032, 3024, false, "Pixel 9 Pro · 24mm", true, true),
                new PhotosSearchAndFilterEngine.IndexedMedia(
                        2L, null, "VID_4K_Trip.mp4", "Camera", "video/mp4",
                        280_000_000L, y2026, 3840, 2160, true, "", true, false),
                new PhotosSearchAndFilterEngine.IndexedMedia(
                        3L, null, "zalo_receipt_01.jpg", "Zalo", "image/jpeg",
                        350_000L, y2024, 600, 400, false, "", false, false),
                new PhotosSearchAndFilterEngine.IndexedMedia(
                        4L, null, "RAW_SHOT.dng", "Camera", "image/x-adobe-dng",
                        42_000_000L, y2026, 4000, 3000, false, "Xiaomi 12T Pro", true, false),
                new PhotosSearchAndFilterEngine.IndexedMedia(
                        5L, null, "Screenshot_2026.png", "Screenshots", "image/png",
                        1_800_000L, y2026, 1220, 2712, false, "", false, false)
        );

        // #3 Multi-operator offline search
        assertEquals(1, PhotosSearchAndFilterEngine.filterByQuery(items, "folder:camera ext:dng", y2026).size());
        assertEquals(1, PhotosSearchAndFilterEngine.filterByQuery(items, "type:video minmb:100", y2026).size());
        assertEquals(1, PhotosSearchAndFilterEngine.filterByQuery(items, "year:2024 folder:zalo", y2026).size());
        assertEquals(1, PhotosSearchAndFilterEngine.filterByQuery(items, "camera:pixel", y2026).size());
        assertEquals(1, PhotosSearchAndFilterEngine.filterByQuery(items, "type:screenshot", y2026).size());
        assertEquals(2, PhotosSearchAndFilterEngine.filterByQuery(items, "missing:date", y2026).size());

        // #14 Sort-By-Size descending across mixed Photos + Videos
        List<PhotosSearchAndFilterEngine.IndexedMedia> sorted =
                PhotosSearchAndFilterEngine.sortBySizeDescending(items, 0L);
        assertEquals(5, sorted.size());
        assertEquals("VID_4K_Trip.mp4", sorted.get(0).displayName);
        assertEquals("RAW_SHOT.dng", sorted.get(1).displayName);
        assertEquals("PXL_20260501_100000.jpg", sorted.get(2).displayName);
        assertEquals("zalo_receipt_01.jpg", sorted.get(4).displayName);

        List<PhotosSearchAndFilterEngine.IndexedMedia> over10Mb =
                PhotosSearchAndFilterEngine.sortBySizeDescending(items, 10L * 1024L * 1024L);
        assertEquals(2, over10Mb.size());

        // #18 Boolean Missing-Metadata Auditor (all 4 modes; photos only for EXIF date/GPS)
        assertEquals(2, PhotosSearchAndFilterEngine.auditMissingMetadata(
                items, PhotosSearchAndFilterEngine.AUDIT_MISSING_DATE).size());
        assertEquals(3, PhotosSearchAndFilterEngine.auditMissingMetadata(
                items, PhotosSearchAndFilterEngine.AUDIT_MISSING_GPS).size());
        assertEquals(1, PhotosSearchAndFilterEngine.auditMissingMetadata(
                items, PhotosSearchAndFilterEngine.AUDIT_LOW_RES).size());
        assertEquals(2, PhotosSearchAndFilterEngine.auditMissingMetadata(
                items, PhotosSearchAndFilterEngine.AUDIT_NON_CAMERA).size());
    }

    // ---- #4: Clone & MicroG Authority / Font Resilience Diagnostics ----

    @Test
    public void testFeature04_CloneMicroGResilienceReportAndFontGuard() {
        PhotosBackupHealthMonitor.CloneResilienceReport healthy =
                new PhotosBackupHealthMonitor.CloneResilienceReport(
                        "com.google.android.apps.photos.x0r", true, true, true, true, true, true);
        assertEquals(5, healthy.passCount());
        assertTrue(healthy.isClonePackage);

        PhotosBackupHealthMonitor.CloneResilienceReport degraded =
                new PhotosBackupHealthMonitor.CloneResilienceReport(
                        "com.google.android.apps.photos.x0r", true, true, false, false, true, true);
        assertEquals(3, degraded.passCount());
        String formatted = PhotosBackupHealthMonitor.formatCloneResilienceReport(degraded, false);
        assertTrue(formatted.contains("com.google.android.apps.photos.x0r"));
        assertTrue(formatted.contains("3/5"));

        // Safe typeface guard returns fallback (never throws on null)
        assertNull(PhotosHooks.safeFallbackTypeface(null));
    }

    // ---- #5: Tinder-Style Swipe Photo Cleaner ----

    @Test
    public void testFeature05_SwipeCleanerDeckUndoAndGrouping() {
        long jan2026 = 1768478400000L; // 2026-01-15 UTC
        long feb2026 = 1771156800000L; // 2026-02-15 UTC
        List<PhotosSwipeCleanerEngine.SwipeItem> deck = Arrays.asList(
                new PhotosSwipeCleanerEngine.SwipeItem(1L, null, "A.jpg", "Camera", 3_000_000L, jan2026),
                new PhotosSwipeCleanerEngine.SwipeItem(2L, null, "B.jpg", "Camera", 5_500_000L, jan2026),
                new PhotosSwipeCleanerEngine.SwipeItem(3L, null, "C.jpg", "Zalo", 1_200_000L, feb2026)
        );
        Map<String, List<PhotosSwipeCleanerEngine.SwipeItem>> byMonth =
                PhotosSwipeCleanerEngine.groupByMonth(deck);
        assertEquals(2, byMonth.size());
        assertEquals(2, PhotosSwipeCleanerEngine.groupByFolder(deck).get("Camera").size());

        PhotosSwipeCleanerEngine.SwipeSession session = new PhotosSwipeCleanerEngine.SwipeSession(deck);
        assertEquals(3, session.totalCount());
        assertEquals("A.jpg", session.current().displayName);

        assertTrue(session.decide(PhotosSwipeCleanerEngine.ACTION_KEEP));
        assertTrue(session.decide(PhotosSwipeCleanerEngine.ACTION_TRASH));
        assertTrue(session.decide(PhotosSwipeCleanerEngine.ACTION_VAULT));
        assertFalse(session.hasCurrent());
        assertEquals(1, session.getKeepQueue().size());
        assertEquals(1, session.getTrashQueue().size());
        assertEquals(1, session.getVaultQueue().size());
        assertEquals(5_500_000L, session.getQueuedTrashBytes());

        // Undo vault -> back to C.jpg; Undo trash -> back to B.jpg and trash bytes drop to 0
        PhotosSwipeCleanerEngine.ActionRecord u1 = session.undo();
        assertNotNull(u1);
        assertEquals("C.jpg", u1.item.displayName);
        assertEquals(0, session.getVaultQueue().size());
        assertEquals("C.jpg", session.current().displayName);

        PhotosSwipeCleanerEngine.ActionRecord u2 = session.undo();
        assertNotNull(u2);
        assertEquals("B.jpg", u2.item.displayName);
        assertEquals(0, session.getTrashQueue().size());
        assertEquals(0L, session.getQueuedTrashBytes());
    }

    // ---- #6 & #8: Pure-Java ISO QR + GF(256) Reed-Solomon + VietQR EMVCo + Phishing + Median-Cut 6-Color Palette ----

    @Test
    public void testFeature06_PureJavaQrDecoderReedSolomonVietQrWifiAndPhishing() {
        // 1. Build a real EMVCo VietQR string with valid CRC-16/CCITT-FALSE
        String ben = tlv("00", "970436") + tlv("01", "0011004567890");
        String tag38 = tlv("00", "A000000727") + tlv("01", ben) + tlv("02", "QRIBFTTA");
        String tag62 = tlv("08", "CAFE X0R");
        String bodyNoCrc = "000201010212" + tlv("38", tag38)
                + tlv("53", "704") + tlv("54", "250000") + tlv("58", "VN")
                + tlv("62", tag62) + "6304";
        byte[] bodyBytes = bodyNoCrc.getBytes(StandardCharsets.UTF_8);
        String crcHex = String.format(Locale.US, "%04X",
                PhotosQrAndPaletteEngine.computeCrc16CcittFalse(bodyBytes, 0, bodyBytes.length));
        String vietQrPayload = bodyNoCrc + crcHex;

        // 2. Encode into a real ISO/IEC 18004 QR matrix (Version 6 EC-L -> 136 data bytes, 18 EC bytes/block),
        //    render to synthetic ARGB pixels, AND corrupt 2 data modules to prove GF(256) RS heals it!
        boolean[][] qrMat = TestQrEncoder.encodeByteMode(vietQrPayload, 6, true);
        // Flip 2 non-function data modules in the middle of the symbol to verify Reed-Solomon healing
        qrMat[22][22] = !qrMat[22][22];
        qrMat[25][27] = !qrMat[25][27];
        assertEquals("Direct matrix decode with 2-module RS healing must recover VietQR",
                vietQrPayload, PhotosQrAndPaletteEngine.decodeQrMatrix(qrMat));

        int[] qrPixels = TestQrEncoder.renderToArgb(qrMat, 8, 24);
        int imgSide = qrMat.length * 8 + 48;
        String decodedFromBitmap = PhotosQrAndPaletteEngine.decodeQrFromArgb(qrPixels, imgSide, imgSide);
        assertEquals("Full image binarizer + finder detector + affine sampler + RS must decode VietQR",
                vietQrPayload, decodedFromBitmap);

        // 3. Verify VietQR EMVCo TLV + 45+ Bank BIN directory + CRC validation
        PhotosQrAndPaletteEngine.QrAnalysis vietAnalysis = PhotosQrAndPaletteEngine.analyzePayload(decodedFromBitmap);
        assertNotNull(vietAnalysis);
        assertEquals("VIETQR", vietAnalysis.kind);
        assertNotNull(vietAnalysis.vietQr);
        assertTrue("EMVCo CRC-16 must validate", vietAnalysis.vietQr.validCrc);
        assertEquals("970436", vietAnalysis.vietQr.bankBin);
        assertEquals("Vietcombank (VCB)", vietAnalysis.vietQr.bankName);
        assertEquals("0011004567890", vietAnalysis.vietQr.accountNumber);
        assertEquals("250000", vietAnalysis.vietQr.amountVnd);
        assertEquals("CAFE X0R", vietAnalysis.vietQr.transferMemo);
        assertTrue(vietAnalysis.phishingWarnings.isEmpty());
        assertEquals("Techcombank (TCB)", PhotosQrAndPaletteEngine.lookupVietnamBankName("970407"));
        assertEquals("MBBank (MB)", PhotosQrAndPaletteEngine.lookupVietnamBankName("970422"));

        // 4. Encode & decode a Version 3 Wi-Fi QR code (EC-M) end-to-end from ARGB pixels
        String wifiStr = "WIFI:T:WPA;S:KazeLAB_5G;P:MatKhau99;;";
        boolean[][] wifiMat = TestQrEncoder.encodeByteMode(wifiStr, 3, false);
        int[] wifiPx = TestQrEncoder.renderToArgb(wifiMat, 8, 24);
        int wifiSide = wifiMat.length * 8 + 48;
        String wifiDecoded = PhotosQrAndPaletteEngine.decodeQrFromArgb(wifiPx, wifiSide, wifiSide);
        assertEquals(wifiStr, wifiDecoded);
        PhotosQrAndPaletteEngine.QrAnalysis wifiAnalysis = PhotosQrAndPaletteEngine.analyzePayload(wifiDecoded);
        assertEquals("WIFI", wifiAnalysis.kind);
        assertEquals("KazeLAB_5G", wifiAnalysis.wifi.ssid);
        assertEquals("MatKhau99", wifiAnalysis.wifi.password);
        assertEquals("WPA", wifiAnalysis.wifi.security);

        // 5. Verify Phishing URL red-flag auditor
        PhotosQrAndPaletteEngine.QrAnalysis phish = PhotosQrAndPaletteEngine.analyzePayload(
                "http://google.com@xn--pple-43d.com/update.apk");
        assertEquals("URL", phish.kind);
        assertTrue("Must flag HTTP, @ spoof, Punycode & APK download", phish.phishingWarnings.size() >= 4);
        PhotosQrAndPaletteEngine.QrAnalysis ipPhish = PhotosQrAndPaletteEngine.analyzePayload(
                "https://192.168.1.99/login");
        assertEquals(1, ipPhish.phishingWarnings.size());
    }

    @Test
    public void testFeature08_MedianCut6ColorPaletteExtraction() {
        int w = 120;
        int h = 60;
        int[] img = new int[w * h];
        int[] sixColors = {0xFFE11D48, 0xFF16A34A, 0xFF2563EB, 0xFFFACC15, 0xFF06B6D4, 0xFF9333EA};
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                img[y * w + x] = sixColors[x / 20];
            }
        }
        List<PhotosQrAndPaletteEngine.PaletteSwatch> swatches =
                PhotosQrAndPaletteEngine.extractMedianCutPalette(img, w, h, 6);
        assertEquals(6, swatches.size());
        Set<String> hexSet = new HashSet<>();
        float sumPct = 0f;
        for (PhotosQrAndPaletteEngine.PaletteSwatch sw : swatches) {
            hexSet.add(sw.hex);
            sumPct += sw.percent;
        }
        assertEquals("All 6 distinct color bands must produce 6 unique #HEX values", 6, hexSet.size());
        assertEquals(100.0f, sumPct, 1.5f);
        assertTrue(hexSet.contains("#E11D48"));
        assertTrue(hexSet.contains("#2563EB"));
    }

    // ---- #7: Quick Crop, 90° Rotate & Mirror Flip ----

    @Test
    public void testFeature07_QuickCropAspectAndPixelRotateFlip() {
        PhotosQuickEditStudioEngine.CropBox sq =
                PhotosQuickEditStudioEngine.computeCenteredAspectCrop(1920, 1080, 1, 1);
        assertEquals(1080, sq.width());
        assertEquals(1080, sq.height());
        assertEquals(420, sq.left);
        assertEquals(0, sq.top);

        PhotosQuickEditStudioEngine.CropBox wide =
                PhotosQuickEditStudioEngine.computeCenteredAspectCrop(1080, 1920, 16, 9);
        assertEquals(1080, wide.width());
        assertEquals(608, wide.height());

        // 2x3 image -> rotate 90° CW -> 3x2, verify top-left pixel moves to top-right
        int[] src = {
                0xFFAA0000, 0xFF00BB00,
                0xFF0000CC, 0xFFDDDD00,
                0xFF00EEEE, 0xFFFF00FF
        };
        PhotosQuickEditStudioEngine.TransformResult r90 =
                PhotosQuickEditStudioEngine.transformArgbPixels(src, 2, 3, null, 90, false, false);
        assertEquals(3, r90.width);
        assertEquals(2, r90.height);
        assertEquals(0xFFAA0000, r90.pixels[0 * 3 + 2]); // (0,0) -> (2,0)
        assertEquals(0xFF00EEEE, r90.pixels[0 * 3 + 0]); // (0,2) -> (0,0)

        // Flip horizontal on 2x3 -> swaps columns
        PhotosQuickEditStudioEngine.TransformResult fh =
                PhotosQuickEditStudioEngine.transformArgbPixels(src, 2, 3, null, 0, true, false);
        assertEquals(0xFF00BB00, fh.pixels[0]);
        assertEquals(0xFFAA0000, fh.pixels[1]);
    }

    // ---- #9 & #15: Ambient OLED Photo Frame & Guest Photo Showcase Lock ----

    @Test
    public void testFeature09_15_AmbientOledPixelShiftAndGuestShowcaseLock() {
        // #9 Burn-in pixel shift stays strictly inside [-8, +8] and actually shifts across ticks
        Set<String> visited = new HashSet<>();
        for (long tick = 0; tick < 60; tick++) {
            int[] offset = PhotosAmbientAndGuestEngine.computePixelShiftOffset(tick, 8);
            assertTrue(offset[0] >= -8 && offset[0] <= 8);
            assertTrue(offset[1] >= -8 && offset[1] <= 8);
            visited.add(offset[0] + "," + offset[1]);
        }
        assertTrue("Anti-burn-in pixel shift must cover distinct offsets", visited.size() > 15);
        assertTrue(PhotosAmbientAndGuestEngine.shouldAutoStopForLowBattery(14, false, 15));
        assertFalse(PhotosAmbientAndGuestEngine.shouldAutoStopForLowBattery(14, true, 15));
        assertFalse(PhotosAmbientAndGuestEngine.shouldAutoStopForLowBattery(40, false, 15));

        // #15 Guest Showcase Lock strictly clamps allowed photos and requires PIN unlock
        PhotosAmbientAndGuestEngine.GuestSessionState guest =
                new PhotosAmbientAndGuestEngine.GuestSessionState(
                        Arrays.asList("uri://1", "uri://2", "uri://3"), "4321");
        assertTrue(guest.isLocked());
        assertFalse(guest.canDismiss());
        assertEquals("uri://1", guest.currentItem());
        assertFalse("Cannot move before first photo", guest.prev());
        assertTrue(guest.next());
        assertEquals("uri://2", guest.currentItem());
        assertTrue(guest.next());
        assertEquals("uri://3", guest.currentItem());
        assertFalse("Cannot move past last allowed photo", guest.next());
        guest.jumpTo(999);
        assertEquals("uri://3", guest.currentItem());

        assertFalse(guest.attemptUnlock("0000"));
        assertEquals(1, guest.getFailedAttempts());
        assertTrue(guest.isLocked());
        assertTrue(guest.attemptUnlock("4321"));
        assertFalse(guest.isLocked());
        assertTrue(guest.canDismiss());
    }

    // ---- #10 & #21: Pure-Java GIF89a LZW Encoder, Storyboard Geometry & Clean-EXIF Album ZIP ----

    @Test
    public void testFeature10_21_Gif89aLzwStoryboardAndCleanExifZip() throws Exception {
        // #10A Pure-Java GIF89a with 3 frames
        int w = 32;
        int h = 24;
        List<int[]> frames = new ArrayList<>();
        for (int f = 0; f < 3; f++) {
            int[] px = new int[w * h];
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    px[y * w + x] = 0xFF000000 | (((x * 8 + f * 40) & 0xFF) << 16)
                            | (((y * 10) & 0xFF) << 8) | ((f * 80) & 0xFF);
                }
            }
            frames.add(px);
        }
        byte[] gif = PhotosGifAndZipEngine.encodeGif89a(frames, w, h, 10, true);
        assertNotNull(gif);
        assertEquals("GIF89a", new String(gif, 0, 6, StandardCharsets.US_ASCII));
        assertEquals(w, (gif[6] & 0xFF) | ((gif[7] & 0xFF) << 8));
        assertEquals(h, (gif[8] & 0xFF) | ((gif[9] & 0xFF) << 8));
        assertEquals("GIF trailer must be 0x3B", 0x3B, gif[gif.length - 1] & 0xFF);
        assertTrue("Netscape 2.0 loop block must be embedded",
                new String(gif, StandardCharsets.ISO_8859_1).contains("NETSCAPE2.0"));

        // #10B Storyboard layout
        PhotosGifAndZipEngine.StoryboardGeometry geom =
                PhotosGifAndZipEngine.computeStoryboardGeometry(3, 3, 360, 220, 86, 12);
        assertEquals(12 + 3 * 372, geom.canvasW);
        assertEquals(86 + 12 + 3 * 232, geom.canvasH);
        assertEquals("02:05", PhotosGifAndZipEngine.formatTimestampMmSs(125_000L));

        // #21 Clean-EXIF Album .ZIP Packager: inject GPS+EXIF into 3 JPEGs, pack into ZIP,
        //     unzip and assert ALL 3 entries are sequential, sanitized, valid JPEG, and 100% GPS/EXIF-free!
        byte[] dirtyJpeg = PhotosTakeoutAndGpsEngine.injectExifDateAndOptionalGps(
                buildMinimalBareJpeg(), "2026:05:10 14:20:00", 21.0285, 105.8542);
        assertNotNull(dirtyJpeg);
        assertTrue(PhotosExifScrubber.extractCameraMetadata(dirtyJpeg).hasGps);

        List<PhotosGifAndZipEngine.ZipItem> zipItems = Arrays.asList(
                new PhotosGifAndZipEngine.ZipItem("../secret/hanoi 1.jpg", dirtyJpeg),
                new PhotosGifAndZipEngine.ZipItem("photo two.jpg", dirtyJpeg),
                new PhotosGifAndZipEngine.ZipItem("third", dirtyJpeg)
        );
        byte[] zipBytes = PhotosGifAndZipEngine.buildCleanAlbumZipBytes(zipItems);
        assertTrue(zipBytes.length > 64);

        List<String> entryNames = new ArrayList<>();
        try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(zipBytes))) {
            ZipEntry ze;
            while ((ze = zis.getNextEntry()) != null) {
                entryNames.add(ze.getName());
                ByteArrayOutputStream entryBuf = new ByteArrayOutputStream();
                byte[] buf = new byte[4096];
                int n;
                while ((n = zis.read(buf)) != -1) entryBuf.write(buf, 0, n);
                PhotosExifScrubber.CameraMetadata meta =
                        PhotosExifScrubber.extractCameraMetadata(entryBuf.toByteArray());
                assertTrue("Zipped JPEG must remain valid", meta.validJpeg);
                assertFalse("Zipped JPEG must have ZERO EXIF", meta.hasExif);
                assertFalse("Zipped JPEG must have ZERO GPS", meta.hasGps);
            }
        }
        assertEquals(Arrays.asList("01_hanoi_1.jpg", "02_photo_two.jpg", "03_third.jpg"), entryNames);
    }

    // ---- #11: Smart Power & Network Backup Gate ----

    @Test
    public void testFeature11_SmartPowerAndNetworkBackupGate() {
        assertNull("Disabled feature must allow upload",
                PhotosHooks.evaluateBackupPowerNetworkGate(false, true, 50, true, false, 10, true, true));
        assertEquals("not_charging",
                PhotosHooks.evaluateBackupPowerNetworkGate(true, true, 0, false, false, 95, false, false));
        assertEquals("low_battery",
                PhotosHooks.evaluateBackupPowerNetworkGate(true, false, 40, false, false, 35, false, false));
        assertNull("Charging overrides low battery gate",
                PhotosHooks.evaluateBackupPowerNetworkGate(true, false, 40, false, true, 20, false, false));
        assertEquals("roaming",
                PhotosHooks.evaluateBackupPowerNetworkGate(true, false, 0, true, true, 90, true, true));
        assertEquals("metered",
                PhotosHooks.evaluateBackupPowerNetworkGate(true, false, 0, true, true, 90, true, false));
        assertNull("Charging + unmetered Wi-Fi passes gate cleanly",
                PhotosHooks.evaluateBackupPowerNetworkGate(true, true, 50, true, true, 85, false, false));

        // JSON persistence round-trip
        PhotosSettings.setBackupChargingOnly(true);
        PhotosSettings.setBackupMinBatteryPct(50);
        PhotosSettings.setBackupBlockMeteredOrRoaming(true);
        String json = PhotosSettings.exportJson();
        assertTrue(json.contains(PhotosSettings.KEY_BACKUP_CHARGING_ONLY));
        assertTrue(json.contains(PhotosSettings.KEY_BACKUP_MIN_BATTERY_PCT));
        assertTrue(json.contains(PhotosSettings.KEY_BACKUP_BLOCK_METERED_ROAMING));
    }

    // ---- #16: Auto Filename -> EXIF Date Recovery (All 8 Patterns) ----

    @Test
    public void testFeature16_All8FilenameDatePatterns() {
        String[][] cases = {
                {"PXL_20250814_193022456.jpg", "2025:08:14 19:30:22", "CAMERA_COMPACT"},
                {"Screenshot_2025-08-14-19-30-22-123.png", "2025:08:14 19:30:22", "SCREENSHOT_DASHED"},
                {"IMG-20250814-WA0042.jpg", "2025:08:14 12:00:00", "WHATSAPP_WA"},
                {"zalo_1723663822000.jpg", "2024:08:14 19:30:22", "ZALO_OR_EPOCH_MS"},
                {"FB_IMG_1723663822000.jpg", "2024:08:14 19:30:22", "FACEBOOK_EPOCH"},
                {"photo_2025-08-14_19-30-22.jpg", "2025:08:14 19:30:22", "TELEGRAM"},
                {"signal-2025-08-14-193022.jpg", "2025:08:14 19:30:22", "SIGNAL"},
                {"mmexport1723663822000.jpg", "2024:08:14 19:30:22", "WECHAT_EPOCH"},
                {"wx_camera_1723663822.jpg", "2024:08:14 19:30:22", "MESSENGER_EPOCH_SEC"}
        };
        for (String[] tc : cases) {
            PhotosTimestampAndFrameEngine.ParsedTimestamp ts =
                    PhotosTimestampAndFrameEngine.parseTimestampFromFilename(tc[0]);
            assertNotNull("Must parse filename: " + tc[0], ts);
            assertEquals("EXIF timestamp mismatch for " + tc[0], tc[1], ts.exifDateTime);
            assertEquals("Pattern classification mismatch for " + tc[0],
                    tc[2], PhotosTimestampAndFrameEngine.detectFilenameDatePattern(tc[0]));
        }
        assertNull(PhotosTimestampAndFrameEngine.parseTimestampFromFilename("random_wallpaper.jpg"));
    }

    // ---- #17: Batch GPS Location Tagger ----

    @Test
    public void testFeature17_BatchGpsPresetsParserAndLosslessInjection() throws Exception {
        assertEquals(12, PhotosTakeoutAndGpsEngine.CURATED_GPS_PRESETS.length);
        PhotosTakeoutAndGpsEngine.GpsCoord hn = PhotosTakeoutAndGpsEngine.parseLatLonInput("21.0285, 105.8542");
        assertNotNull(hn);
        assertEquals(21.0285, hn.latitude, 0.0001);
        assertEquals(105.8542, hn.longitude, 0.0001);

        PhotosTakeoutAndGpsEngine.GpsCoord sydney = PhotosTakeoutAndGpsEngine.parseLatLonInput("-33.8688 151.2093");
        assertNotNull(sydney);
        assertEquals(-33.8688, sydney.latitude, 0.0001);

        assertNull(PhotosTakeoutAndGpsEngine.parseLatLonInput("0, 0"));
        assertNull(PhotosTakeoutAndGpsEngine.parseLatLonInput("95.0, 10.0"));
        assertNull(PhotosTakeoutAndGpsEngine.parseLatLonInput("not_a_coord"));

        byte[] tagged = PhotosTakeoutAndGpsEngine.injectExifDateAndOptionalGps(
                buildMinimalBareJpeg(), "2026:05:12 09:15:00", sydney.latitude, sydney.longitude);
        assertNotNull(tagged);
        PhotosTakeoutAndGpsEngine.GpsCoord decoded = PhotosTakeoutAndGpsEngine.extractGpsCoordinates(tagged);
        assertNotNull(decoded);
        assertEquals(-33.8688, decoded.latitude, 0.001);
        assertEquals(151.2093, decoded.longitude, 0.001);
    }

    // ---- #19 & #22: Edit-Clone ~2.jpg Sweeper & Auto-Expire Screenshots ----

    @Test
    public void testFeature19_22_EditCloneSweeperAndAutoExpireScreenshots() {
        long nowSec = 1780000000L;
        long oldSec = nowSec - (45L * 86400L);
        long freshSec = nowSec - (2L * 86400L);

        List<PhotosStorageHygieneEngine.MediaCandidate> list = Arrays.asList(
                new PhotosStorageHygieneEngine.MediaCandidate(1L, null, "PXL_20260501.jpg", "Camera", 4_000_000L, oldSec, 0L, ""),
                new PhotosStorageHygieneEngine.MediaCandidate(2L, null, "PXL_20260501~2.jpg", "Camera", 4_200_000L, oldSec, 0L, ""),
                new PhotosStorageHygieneEngine.MediaCandidate(3L, null, "IMG_0099.jpg", "Camera", 3_000_000L, oldSec, 0L, ""),
                new PhotosStorageHygieneEngine.MediaCandidate(4L, null, "IMG_0099_EDIT.jpg", "Camera", 3_100_000L, oldSec, 0L, ""),
                new PhotosStorageHygieneEngine.MediaCandidate(5L, null, "ORPHAN~2.jpg", "Camera", 1_000_000L, oldSec, 0L, ""),
                new PhotosStorageHygieneEngine.MediaCandidate(6L, null, "Screenshot_old.png", "Screenshots", 900_000L, oldSec, 0L, ""),
                new PhotosStorageHygieneEngine.MediaCandidate(7L, null, "Screenshot_new.png", "Screenshots", 900_000L, freshSec, 0L, "")
        );

        // #19 Edit-Clone Sweeper pairs ONLY copies whose original exists!
        assertEquals("~2", PhotosStorageHygieneEngine.detectEditCloneSuffix("PXL_20260501~2.jpg"));
        assertEquals("_EDIT", PhotosStorageHygieneEngine.detectEditCloneSuffix("IMG_0099_EDIT.jpg"));
        assertEquals(".PORTRAIT.COVER", PhotosStorageHygieneEngine.detectEditCloneSuffix("PXL_1.PORTRAIT.COVER.jpg"));
        assertNull(PhotosStorageHygieneEngine.detectEditCloneSuffix("PXL_20260501.jpg"));

        List<PhotosStorageHygieneEngine.EditClonePair> pairs =
                PhotosStorageHygieneEngine.findEditClonePairs(list);
        assertEquals(2, pairs.size());
        assertEquals("PXL_20260501~2.jpg", pairs.get(0).editedCopy.displayName);
        assertEquals("PXL_20260501.jpg", pairs.get(0).original.displayName);
        assertEquals("IMG_0099_EDIT.jpg", pairs.get(1).editedCopy.displayName);

        // #22 Auto-Expire Screenshots strictly selects old screenshots ONLY
        List<PhotosStorageHygieneEngine.MediaCandidate> expired =
                PhotosStorageHygieneEngine.filterExpiredScreenshots(list, 30, nowSec);
        assertEquals(1, expired.size());
        assertEquals("Screenshot_old.png", expired.get(0).displayName);

        PhotosSettings.setScreenshotExpireDays(14);
        assertEquals(14, PhotosSettings.getScreenshotExpireDays());
        assertTrue(PhotosSettings.exportJson().contains(PhotosSettings.KEY_SCREENSHOT_EXPIRE_DAYS));
    }

    // ---- #20: Offline Photo #Tags & Notes Vault + Lossless JPEG COM (0xFFFE) ----

    @Test
    public void testFeature20_OfflinePhotoTagsVaultAndLosslessJpegComMarker() throws Exception {
        assertEquals("#hoadon", PhotosTagsAndNotesEngine.normalizeTag("HoaDon!!"));
        List<String> parsed = PhotosTagsAndNotesEngine.parseTagInput("#hoadon, baohanh #cccd");
        assertEquals(Arrays.asList("#hoadon", "#baohanh", "#cccd"), parsed);

        PhotosTagsAndNotesEngine.upsertEntry("bill_01.jpg", "content://media/1",
                Arrays.asList("#hoadon", "#baohanh"), "Laptop Dell XPS");
        PhotosTagsAndNotesEngine.upsertEntry("id_card.jpg", "content://media/2",
                Collections.singletonList("#cccd"), "Ban scan 2026");

        assertEquals(1, PhotosTagsAndNotesEngine.searchEntries("#hoadon").size());
        assertEquals(1, PhotosTagsAndNotesEngine.searchEntries("dell").size());
        assertEquals(2, PhotosTagsAndNotesEngine.searchEntries("").size());
        assertEquals(Integer.valueOf(1), PhotosTagsAndNotesEngine.computeTagCounts().get("#baohanh"));

        // JSON backup/restore persistence
        String exported = PhotosSettings.exportJson();
        assertTrue(exported.contains(PhotosSettings.KEY_PHOTO_TAGS_JSON));
        PhotosSettings.resetForTesting(new InMemoryPrefs());
        assertTrue(PhotosTagsAndNotesEngine.loadAllEntries().isEmpty());
        assertTrue(PhotosSettings.importJson(exported));
        assertEquals(2, PhotosTagsAndNotesEngine.loadAllEntries().size());

        // Lossless ITU-T T.81 JPEG COM (0xFFFE) round-trip
        byte[] bare = buildMinimalBareJpeg();
        String comment = "PhotosX0R #hoadon #baohanh | Bảo hành 24 tháng";
        byte[] withCom = PhotosTagsAndNotesEngine.embedLosslessJpegComment(bare, comment);
        assertNotNull(withCom);
        assertEquals(comment, PhotosTagsAndNotesEngine.extractJpegComment(withCom));
        assertTrue(PhotosExifScrubber.extractCameraMetadata(withCom).validJpeg);
    }

    // ---- Helpers ----

    private static String tlv(String tag, String value) {
        return tag + String.format(Locale.US, "%02d", value.length()) + value;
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

    /**
     * Minimal clean-room ISO/IEC 18004 Byte-mode QR Encoder (EC Level M, Mask 0) used strictly in
     * unit tests to produce genuine real-world QR bitmaps for testing {@link PhotosQrAndPaletteEngine}.
     */
    private static final class TestQrEncoder {
        private static final int[] EXP = new int[512];
        private static final int[] LOG = new int[256];
        // EC-L and EC-M specs for V1..V6: {ecPerBlock, blocks, dataPerBlock}
        private static final int[][] EC_L = {
                {},
                {7, 1, 19},
                {10, 1, 34},
                {15, 1, 55},
                {20, 1, 80},
                {26, 1, 108},
                {18, 2, 68}
        };
        private static final int[][] EC_M = {
                {},
                {10, 1, 16},
                {16, 1, 28},
                {26, 1, 44},
                {18, 2, 32},
                {24, 2, 43},
                {16, 4, 27}
        };
        private static final int[][] ALIGN = {{}, {}, {6, 18}, {6, 22}, {6, 26}, {6, 30}, {6, 34}};

        static {
            int x = 1;
            for (int i = 0; i < 255; i++) {
                EXP[i] = x;
                LOG[x] = i;
                x <<= 1;
                if ((x & 0x100) != 0) x ^= 0x11D;
            }
            for (int i = 255; i < 512; i++) EXP[i] = EXP[i - 255];
        }

        static boolean[][] encodeByteMode(String text, int version, boolean useEcL) {
            int dim = version * 4 + 17;
            int[] spec = (useEcL ? EC_L : EC_M)[version];
            int ecLen = spec[0];
            int blocks = spec[1];
            int dataPerBlock = spec[2];
            int totalData = blocks * dataPerBlock;

            byte[] payload = text.getBytes(StandardCharsets.UTF_8);
            int[] bits = new int[totalData * 8];
            int bp = 0;
            // Mode 0100 (Byte)
            bp = pushBits(bits, bp, 0x4, 4);
            // Length (8 bits for V1..V9)
            bp = pushBits(bits, bp, payload.length, 8);
            for (byte b : payload) bp = pushBits(bits, bp, b & 0xFF, 8);
            // Terminator up to 4 zeros
            int term = Math.min(4, totalData * 8 - bp);
            bp = pushBits(bits, bp, 0, term);
            while ((bp & 7) != 0) bp++;

            byte[] dataBytes = new byte[totalData];
            for (int i = 0; i < bp / 8; i++) {
                int v = 0;
                for (int k = 0; k < 8; k++) v = (v << 1) | bits[i * 8 + k];
                dataBytes[i] = (byte) v;
            }
            int[] pad = {0xEC, 0x11};
            for (int i = bp / 8, pi = 0; i < totalData; i++, pi++) {
                dataBytes[i] = (byte) pad[pi & 1];
            }

            byte[][] dBlocks = new byte[blocks][dataPerBlock];
            byte[][] eBlocks = new byte[blocks][ecLen];
            for (int b = 0; b < blocks; b++) {
                System.arraycopy(dataBytes, b * dataPerBlock, dBlocks[b], 0, dataPerBlock);
                eBlocks[b] = rsRemainder(dBlocks[b], ecLen);
            }

            byte[] stream = new byte[blocks * (dataPerBlock + ecLen)];
            int sp = 0;
            for (int i = 0; i < dataPerBlock; i++) {
                for (int b = 0; b < blocks; b++) stream[sp++] = dBlocks[b][i];
            }
            for (int i = 0; i < ecLen; i++) {
                for (int b = 0; b < blocks; b++) stream[sp++] = eBlocks[b][i];
            }

            boolean[][] m = new boolean[dim][dim];
            boolean[][] func = new boolean[dim][dim];
            placeFinder(m, func, 0, 0);
            placeFinder(m, func, 0, dim - 7);
            placeFinder(m, func, dim - 7, 0);
            for (int i = 8; i < dim - 8; i++) {
                func[6][i] = true; m[6][i] = (i % 2 == 0);
                func[i][6] = true; m[i][6] = (i % 2 == 0);
            }
            func[version * 4 + 9][8] = true; m[version * 4 + 9][8] = true;
            for (int r : ALIGN[version]) {
                for (int c : ALIGN[version]) {
                    if ((r == 6 && c == 6) || (r == 6 && c == dim - 7) || (r == dim - 7 && c == 6)) continue;
                    for (int dr = -2; dr <= 2; dr++) {
                        for (int dc = -2; dc <= 2; dc++) {
                            func[r + dr][c + dc] = true;
                            m[r + dr][c + dc] = Math.max(Math.abs(dr), Math.abs(dc)) != 1;
                        }
                    }
                }
            }
            // Reserve format info strips
            for (int i = 0; i <= 8; i++) {
                func[8][i] = true; func[i][8] = true;
            }
            for (int i = 0; i < 8; i++) func[8][dim - 1 - i] = true;
            for (int i = 0; i < 7; i++) func[dim - 1 - i][8] = true;

            // Place data zigzag with mask 0: (r + c) % 2 == 0
            int bitIdx = 0;
            int totalBits = stream.length * 8;
            boolean up = true;
            for (int right = dim - 1; right >= 1; right -= 2) {
                if (right == 6) right = 5;
                for (int step = 0; step < dim; step++) {
                    int r = up ? (dim - 1 - step) : step;
                    for (int dx = 0; dx < 2; dx++) {
                        int c = right - dx;
                        if (func[r][c]) continue;
                        boolean bit = false;
                        if (bitIdx < totalBits) {
                            bit = (((stream[bitIdx >>> 3] & 0xFF) >>> (7 - (bitIdx & 7))) & 1) != 0;
                            bitIdx++;
                        }
                        m[r][c] = bit ^ (((r + c) & 1) == 0);
                    }
                }
                up = !up;
            }

            // Write format info for Mask 0: EC=L (01->data=8) = 0x77C4, EC=M (00->data=0) = 0x5412
            int fmt = useEcL ? 0x77C4 : 0x5412;
            int[] r1 = {8, 8, 8, 8, 8, 8, 8, 8, 7, 5, 4, 3, 2, 1, 0};
            int[] c1 = {0, 1, 2, 3, 4, 5, 7, 8, 8, 8, 8, 8, 8, 8, 8};
            for (int i = 0; i < 15; i++) {
                boolean b = ((fmt >>> (14 - i)) & 1) != 0;
                m[r1[i]][c1[i]] = b;
            }
            for (int i = 0; i < 7; i++) m[dim - 1 - i][8] = ((fmt >>> (14 - i)) & 1) != 0;
            for (int i = 0; i < 8; i++) m[8][dim - 8 + i] = ((fmt >>> (7 - i)) & 1) != 0;
            return m;
        }

        static int[] renderToArgb(boolean[][] mat, int scale, int quietPx) {
            int dim = mat.length;
            int side = dim * scale + quietPx * 2;
            int[] px = new int[side * side];
            Arrays.fill(px, 0xFFFFFFFF);
            for (int r = 0; r < dim; r++) {
                for (int c = 0; c < dim; c++) {
                    if (!mat[r][c]) continue;
                    for (int dy = 0; dy < scale; dy++) {
                        int row = (quietPx + r * scale + dy) * side;
                        for (int dx = 0; dx < scale; dx++) {
                            px[row + quietPx + c * scale + dx] = 0xFF000000;
                        }
                    }
                }
            }
            return px;
        }

        private static void placeFinder(boolean[][] m, boolean[][] f, int r0, int c0) {
            int dim = m.length;
            for (int dr = -1; dr <= 7; dr++) {
                for (int dc = -1; dc <= 7; dc++) {
                    int r = r0 + dr;
                    int c = c0 + dc;
                    if (r < 0 || r >= dim || c < 0 || c >= dim) continue;
                    f[r][c] = true;
                    boolean inside = dr >= 0 && dr <= 6 && dc >= 0 && dc <= 6;
                    m[r][c] = inside && (dr == 0 || dr == 6 || dc == 0 || dc == 6
                            || (dr >= 2 && dr <= 4 && dc >= 2 && dc <= 4));
                }
            }
        }

        private static int pushBits(int[] dst, int pos, int val, int n) {
            for (int i = n - 1; i >= 0; i--) dst[pos++] = (val >>> i) & 1;
            return pos;
        }

        private static byte[] rsRemainder(byte[] data, int ecLen) {
            int[] gen = {1};
            for (int i = 0; i < ecLen; i++) {
                int[] next = new int[gen.length + 1];
                int root = EXP[i];
                for (int j = 0; j < gen.length; j++) {
                    next[j] ^= gen[j];
                    next[j + 1] ^= mul(gen[j], root);
                }
                gen = next;
            }
            int[] rem = new int[ecLen];
            for (byte b : data) {
                int factor = (b & 0xFF) ^ rem[0];
                System.arraycopy(rem, 1, rem, 0, ecLen - 1);
                rem[ecLen - 1] = 0;
                for (int j = 0; j < ecLen; j++) {
                    rem[j] ^= mul(gen[j + 1], factor);
                }
            }
            byte[] out = new byte[ecLen];
            for (int i = 0; i < ecLen; i++) out[i] = (byte) rem[i];
            return out;
        }

        private static int mul(int a, int b) {
            if (a == 0 || b == 0) return 0;
            return EXP[LOG[a] + LOG[b]];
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
