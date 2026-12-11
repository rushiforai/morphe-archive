/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/test/java/app/zaxor/extension/photos/PhotosFlagshipStudiosTest.java
// Java / JUnit 4 / Dedicated tests for all 6 modern clean-room Photos X0R flagship engines

package app.zaxor.extension.photos;

import android.content.SharedPreferences;

import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class PhotosFlagshipStudiosTest {

    @Before
    public void setUp() {
        PhotosSettings.resetForTesting(new InMemoryPrefs());
        PhotosDeviceProfileEngine.invalidateCache();
        for (PhotosPatchFeature f : PhotosPatchFeature.values()) {
            PhotosSettings.markApplied(f.id);
        }
    }

    @Test
    public void testMotionPhotoLosslessMp4ExtractionAndUltraHdrGainmapPreservation() throws Exception {
        // 1. Synthetic Pixel Motion Photo: primary JPEG + XMP MicroVideoOffset + valid ISO BMFF ftyp MP4
        byte[] fakeMp4 = new byte[36];
        fakeMp4[3] = 24; // ftyp box size = 24
        fakeMp4[4] = 'f'; fakeMp4[5] = 't'; fakeMp4[6] = 'y'; fakeMp4[7] = 'p';
        fakeMp4[8] = 'm'; fakeMp4[9] = 'p'; fakeMp4[10] = '4'; fakeMp4[11] = '2';
        fakeMp4[27] = 12; fakeMp4[28] = 'm'; fakeMp4[29] = 'd'; fakeMp4[30] = 'a'; fakeMp4[31] = 't';

        ByteArrayOutputStream motionJpeg = new ByteArrayOutputStream();
        motionJpeg.write(new byte[]{(byte) 0xFF, (byte) 0xD8});
        String xmp = "http://ns.adobe.com/xap/1.0/\u0000<x:xmpmeta GCamera:MicroVideoOffset=\"" + fakeMp4.length + "\"/>";
        writeSegment(motionJpeg, 0xE1, xmp.getBytes(StandardCharsets.ISO_8859_1));
        writeSegment(motionJpeg, 0xDA, new byte[]{0x01, 0x01, 0x00, 0x00, 0x3F, 0x00});
        motionJpeg.write(new byte[]{0x11, 0x22, 0x33, (byte) 0xFF, (byte) 0xD9});
        int primaryLen = motionJpeg.size();
        motionJpeg.write(fakeMp4);

        byte[] container = motionJpeg.toByteArray();
        PhotosMotionPhotoEngine.MotionAnalysis a = PhotosMotionPhotoEngine.analyze(container);
        assertTrue(a.validJpeg);
        assertEquals(primaryLen, a.primaryJpegEnd);
        assertTrue(a.hasMotionVideo);
        assertEquals(primaryLen, a.mp4StartOffset);
        assertEquals(fakeMp4.length, a.mp4Length);
        assertEquals("mp42", a.mp4Brand);
        assertFalse(a.hasUltraHdrGainmap);

        byte[] extractedMp4 = PhotosMotionPhotoEngine.extractMotionMp4(container);
        assertArrayEquals(fakeMp4, extractedMp4);

        byte[] stillOnly = PhotosMotionPhotoEngine.extractStillPhotoOnly(container);
        assertNotNull(stillOnly);
        assertEquals(primaryLen, stillOnly.length);
        assertFalse(PhotosMotionPhotoEngine.analyze(stillOnly).hasMotionVideo);

        // 2. Synthetic Android 14+ Ultra HDR JPEG (EXIF + GPS + hdrgm XMP + secondary Gainmap JPEG)
        ByteArrayOutputStream gainmap = new ByteArrayOutputStream();
        gainmap.write(new byte[]{(byte) 0xFF, (byte) 0xD8});
        writeSegment(gainmap, 0xDA, new byte[]{0x01, 0x01, 0x00, 0x00, 0x3F, 0x00});
        gainmap.write(new byte[72]);
        gainmap.write(new byte[]{(byte) 0xFF, (byte) 0xD9});
        byte[] gainmapBytes = gainmap.toByteArray();

        ByteArrayOutputStream ultraHdr = new ByteArrayOutputStream();
        ultraHdr.write(new byte[]{(byte) 0xFF, (byte) 0xD8});
        byte[] exifWithGps = new byte[]{
                'E', 'x', 'i', 'f', 0, 0,
                'I', 'I', 0x2A, 0x00, 0x08, 0x00, 0x00, 0x00,
                0x01, 0x00,
                0x25, (byte) 0x88, 0x04, 0x00, 0x01, 0x00, 0x00, 0x00, 0x1A, 0x00, 0x00, 0x00
        };
        writeSegment(ultraHdr, 0xE1, exifWithGps);
        writeSegment(ultraHdr, 0xE1, "http://ns.adobe.com/xap/1.0/\u0000<rdf hdrgm:Version=\"1.0\"/>".getBytes(StandardCharsets.ISO_8859_1));
        writeSegment(ultraHdr, 0xDA, new byte[]{0x01, 0x01, 0x00, 0x00, 0x3F, 0x00});
        ultraHdr.write(new byte[]{0x44, 0x55, (byte) 0xFF, (byte) 0xD9});
        ultraHdr.write(gainmapBytes);

        byte[] hdrContainer = ultraHdr.toByteArray();
        PhotosMotionPhotoEngine.MotionAnalysis hdrAnalysis = PhotosMotionPhotoEngine.analyze(hdrContainer);
        assertTrue(hdrAnalysis.validJpeg);
        assertTrue(hdrAnalysis.hasUltraHdrGainmap);
        assertEquals(gainmapBytes.length, hdrAnalysis.gainmapLength);
        assertFalse(hdrAnalysis.hasMotionVideo);

        byte[] scrubbedKeepHdr = PhotosMotionPhotoEngine.scrubPreservingUltraHdr(hdrContainer, true);
        assertNotNull(scrubbedKeepHdr);
        PhotosExifScrubber.CameraMetadata metaAfter = PhotosExifScrubber.extractCameraMetadata(scrubbedKeepHdr);
        assertFalse("GPS must be stripped", metaAfter.hasGps);
        assertFalse("EXIF must be stripped", metaAfter.hasExif);
        PhotosMotionPhotoEngine.MotionAnalysis afterHdr = PhotosMotionPhotoEngine.analyze(scrubbedKeepHdr);
        assertTrue("Secondary Ultra HDR gainmap must be preserved", afterHdr.hasUltraHdrGainmap);
        assertEquals(gainmapBytes.length, afterHdr.gainmapLength);
    }

    @Test
    public void testPerceptualDHashLaplacianSharpnessAndBurstClustering() {
        // Horizontal decreasing gradient -> every left > right => all 64 bits = 1
        int[] grad = new int[72];
        int[] inverted = new int[72];
        for (int y = 0; y < 8; y++) {
            for (int x = 0; x < 9; x++) {
                grad[y * 9 + x] = 240 - x * 25;
                inverted[y * 9 + x] = 15 + x * 25;
            }
        }
        long h1 = PhotosPerceptualHygieneEngine.computeDHash64(grad);
        long hInv = PhotosPerceptualHygieneEngine.computeDHash64(inverted);
        assertEquals(-1L, h1);
        assertEquals(0L, hInv);
        assertEquals(64, PhotosPerceptualHygieneEngine.hammingDistance(h1, hInv));
        assertEquals(0, PhotosPerceptualHygieneEngine.hammingDistance(h1, h1));

        // Sharp checkerboard vs uniform flat blur
        int[] sharp = new int[16 * 16];
        int[] blurry = new int[16 * 16];
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                sharp[y * 16 + x] = ((x + y) % 2 == 0) ? 240 : 20;
                blurry[y * 16 + x] = 128;
            }
        }
        double sharpVar = PhotosPerceptualHygieneEngine.computeLaplacianVariance(sharp, 16, 16);
        double blurVar = PhotosPerceptualHygieneEngine.computeLaplacianVariance(blurry, 16, 16);
        assertTrue("Checkerboard variance must be very high", sharpVar > 10000.0);
        assertEquals(0.0, blurVar, 0.001);

        // Cluster 3 similar burst shots (picking sharpest 420.0 as keeper) + 1 blurry + 1 dark + 1 unique sharp
        PhotosPerceptualHygieneEngine.VisualCandidate b1 = new PhotosPerceptualHygieneEngine.VisualCandidate(
                new PhotosStorageHygieneEngine.MediaCandidate(1L, null, "IMG_1.jpg", "Camera", 2_000_000L, 1000L, 0L, ""),
                0xFFFF0000FFFF0000L, 180.0, 110.0);
        PhotosPerceptualHygieneEngine.VisualCandidate b2Sharpest = new PhotosPerceptualHygieneEngine.VisualCandidate(
                new PhotosStorageHygieneEngine.MediaCandidate(2L, null, "IMG_2.jpg", "Camera", 2_100_000L, 1002L, 0L, ""),
                0xFFFF0000FFFF0001L, 420.0, 112.0); // hamming 1 -> same burst!
        PhotosPerceptualHygieneEngine.VisualCandidate b3Soft = new PhotosPerceptualHygieneEngine.VisualCandidate(
                new PhotosStorageHygieneEngine.MediaCandidate(3L, null, "IMG_3.jpg", "Camera", 1_900_000L, 1004L, 0L, ""),
                0xFFFF0000FFFF0003L, 95.0, 108.0); // hamming 2 -> same burst!
        PhotosPerceptualHygieneEngine.VisualCandidate uniqueSharp = new PhotosPerceptualHygieneEngine.VisualCandidate(
                new PhotosStorageHygieneEngine.MediaCandidate(4L, null, "IMG_4.jpg", "Camera", 3_000_000L, 1500L, 0L, ""),
                0x00FF00FF00FF00FFL, 350.0, 130.0);
        PhotosPerceptualHygieneEngine.VisualCandidate blurryShot = new PhotosPerceptualHygieneEngine.VisualCandidate(
                new PhotosStorageHygieneEngine.MediaCandidate(5L, null, "IMG_5.jpg", "Camera", 1_500_000L, 2000L, 0L, ""),
                0x123456789ABCDEF0L, 12.0, 100.0);
        PhotosPerceptualHygieneEngine.VisualCandidate pocketDark = new PhotosPerceptualHygieneEngine.VisualCandidate(
                new PhotosStorageHygieneEngine.MediaCandidate(6L, null, "IMG_6.jpg", "Camera", 500_000L, 2500L, 0L, ""),
                0x0F0F0F0F0F0F0F0FL, 80.0, 4.0);

        PhotosPerceptualHygieneEngine.SimilarAuditResult audit = PhotosPerceptualHygieneEngine.clusterSimilarAndBlurry(
                Arrays.asList(b1, b2Sharpest, b3Soft, uniqueSharp, blurryShot, pocketDark),
                8, 180L, 42.0
        );
        assertEquals(6, audit.totalScanned);
        assertEquals(1, audit.similarClusters.size());
        assertEquals(2L, audit.similarClusters.get(0).keeper.media.id);
        assertEquals(2, audit.similarClusters.get(0).redundant.size());
        assertEquals(2, audit.blurryShots.size());
        assertEquals(4, audit.actionableItems.size());
        assertEquals(2_000_000L + 1_900_000L + 1_500_000L + 500_000L, audit.reclaimableBytes);
    }

    @Test
    public void testBatchFilenameTimestampParserAndLosslessExifDateInjector() throws Exception {
        PhotosTimestampAndFrameEngine.ParsedTimestamp t1 =
                PhotosTimestampAndFrameEngine.parseTimestampFromFilename("IMG_20250814_193022.jpg");
        assertNotNull(t1);
        assertEquals("2025:08:14 19:30:22", t1.exifDateTime);

        PhotosTimestampAndFrameEngine.ParsedTimestamp t2 =
                PhotosTimestampAndFrameEngine.parseTimestampFromFilename("PXL_20260105_081544123.MP.jpg");
        assertNotNull(t2);
        assertEquals("2026:01:05 08:15:44", t2.exifDateTime);

        PhotosTimestampAndFrameEngine.ParsedTimestamp t3 =
                PhotosTimestampAndFrameEngine.parseTimestampFromFilename("Screenshot_2025-11-30-23-59-01-456.png");
        assertNotNull(t3);
        assertEquals("2025:11:30 23:59:01", t3.exifDateTime);

        PhotosTimestampAndFrameEngine.ParsedTimestamp t4 =
                PhotosTimestampAndFrameEngine.parseTimestampFromFilename("IMG-20240704-WA0019.jpg");
        assertNotNull(t4);
        assertEquals("2024:07:04 12:00:00", t4.exifDateTime);

        PhotosTimestampAndFrameEngine.ParsedTimestamp t5 =
                PhotosTimestampAndFrameEngine.parseTimestampFromFilename("zalo_1723638622000.jpg");
        assertNotNull(t5);
        assertEquals(2024, t5.year);
        assertEquals(8, t5.month);

        assertNull(PhotosTimestampAndFrameEngine.parseTimestampFromFilename("IMG_20250231_999999.jpg"));
        assertNull(PhotosTimestampAndFrameEngine.parseTimestampFromFilename("vacation_beach.jpg"));

        // Inject DateTimeOriginal into a bare EXIF-less JPEG and decode back via PhotosExifScrubber
        ByteArrayOutputStream bare = new ByteArrayOutputStream();
        bare.write(new byte[]{(byte) 0xFF, (byte) 0xD8});
        writeSegment(bare, 0xC0, new byte[]{0x08, 0x04, 0x38, 0x07, (byte) 0x80, 0x03}); // 1920x1080
        writeSegment(bare, 0xDA, new byte[]{0x01, 0x01, 0x00, 0x00, 0x3F, 0x00});
        bare.write(new byte[]{0x12, 0x34, 0x56, (byte) 0xFF, (byte) 0xD9});

        byte[] fixed = PhotosTimestampAndFrameEngine.injectExifDateTimeOriginal(bare.toByteArray(), t1.exifDateTime);
        assertNotNull(fixed);
        PhotosExifScrubber.CameraMetadata decoded = PhotosExifScrubber.extractCameraMetadata(fixed);
        assertTrue(decoded.validJpeg);
        assertTrue(decoded.hasExif);
        assertFalse(decoded.hasGps);
        assertEquals(1920, decoded.width);
        assertEquals(1080, decoded.height);
        assertEquals("2025:08:14 19:30:22", decoded.dateTimeOriginal);
    }

    @Test
    public void testPortableAes256GcmVaultRoundTripTamperAndWrongPassphraseRejection() throws Exception {
        byte[] secret = "PRIVATE_PASSPORT_PHOTO_BYTES_1234567890".getBytes(StandardCharsets.UTF_8);
        byte[] kxv1 = PhotosLocalVaultEngine.encryptToKxv(
                secret, "passport.jpg", "image/jpeg", "KazeXor#2026!".toCharArray(), 10_000);
        byte[] kxv2 = PhotosLocalVaultEngine.encryptToKxv(
                secret, "passport.jpg", "image/jpeg", "KazeXor#2026!".toCharArray(), 10_000);

        // Fresh random salt + IV must produce distinct ciphertexts
        assertFalse(Arrays.equals(kxv1, kxv2));
        assertEquals('K', kxv1[0]);
        assertEquals('X', kxv1[1]);
        assertEquals('V', kxv1[2]);
        assertEquals('1', kxv1[3]);

        // Valid decryption round-trip
        PhotosLocalVaultEngine.VaultPayload decrypted =
                PhotosLocalVaultEngine.decryptFromKxv(kxv1, "KazeXor#2026!".toCharArray());
        assertEquals("passport.jpg", decrypted.fileName);
        assertEquals("image/jpeg", decrypted.mimeType);
        assertArrayEquals(secret, decrypted.plaintext);

        // Wrong passphrase MUST fail closed
        try {
            PhotosLocalVaultEngine.decryptFromKxv(kxv1, "WrongPass!".toCharArray());
            fail("Wrong passphrase must fail GCM authentication");
        } catch (Exception expected) {
            // expected AEADBadTagException
        }

        // Single-bit header AAD tamper MUST fail closed
        byte[] tamperedHeader = Arrays.copyOf(kxv1, kxv1.length);
        tamperedHeader[45] ^= 0x01;
        try {
            PhotosLocalVaultEngine.decryptFromKxv(tamperedHeader, "KazeXor#2026!".toCharArray());
            fail("Tampered AAD header must fail GCM authentication");
        } catch (Exception expected) {
            // expected
        }

        // Single-bit ciphertext tamper MUST fail closed
        byte[] tamperedBody = Arrays.copyOf(kxv1, kxv1.length);
        tamperedBody[tamperedBody.length - 1] ^= 0x01;
        try {
            PhotosLocalVaultEngine.decryptFromKxv(tamperedBody, "KazeXor#2026!".toCharArray());
            fail("Tampered ciphertext must fail GCM authentication");
        } catch (Exception expected) {
            // expected
        }
    }

    @Test
    public void testMediaConverterTrimWindowAndBackupHealthIntegrityMonitor() {
        long[] w1 = PhotosMediaConverterEngine.normalizeTrimWindow(60_000L, 5_000L, 20_000L);
        assertEquals(5_000L, w1[0]);
        assertEquals(20_000L, w1[1]);

        long[] wShort = PhotosMediaConverterEngine.normalizeTrimWindow(60_000L, 10_000L, 10_100L);
        assertEquals(500L, wShort[1] - wShort[0]);

        long[] wZero = PhotosMediaConverterEngine.normalizeTrimWindow(0L, 0L, 5000L);
        assertEquals(0L, wZero[1]);

        assertEquals(50, PhotosMediaConverterEngine.clampJpegQuality(10));
        assertEquals(100, PhotosMediaConverterEngine.clampJpegQuality(140));
        assertEquals(16_000_000, PhotosMediaConverterEngine.recommendBitrateBps(2160, true));
        assertEquals(8_500_000, PhotosMediaConverterEngine.recommendBitrateBps(1080, false));

        // Backup Health Monitor: Auto Pixel XL 4K Unlimited should score 100/100 and pass integrity
        PhotosSettings.setDeviceProfile(PhotosDeviceProfileEngine.PROFILE_AUTO);
        PhotosBackupHealthMonitor.HealthSnapshot okSnap = PhotosBackupHealthMonitor.captureSnapshot(null);
        assertTrue(okSnap.isPixelXlUnlimitedVerified());
        assertTrue(okSnap.nexusPreloadGranted);
        assertTrue(okSnap.newerPixelSuppressed);
        assertTrue(okSnap.cap10GbActive);
        assertEquals(100, okSnap.computeHealthScore());
        assertTrue(PhotosBackupHealthMonitor.formatHealthReport(okSnap, false).contains("VERIFIED"));
        assertTrue(PhotosBackupHealthMonitor.formatHealthReport(okSnap, true).contains("CHUẨN"));

        // Master Pause must immediately flag warning & fail Pixel XL verification
        PhotosSettings.setMasterPaused(true);
        PhotosBackupHealthMonitor.HealthSnapshot pausedSnap = PhotosBackupHealthMonitor.captureSnapshot(null);
        assertFalse(pausedSnap.isPixelXlUnlimitedVerified());
        assertTrue(pausedSnap.computeHealthScore() < 50);
        assertTrue(PhotosBackupHealthMonitor.formatHealthReport(pausedSnap, false).contains("WARNING"));

        PhotosSettings.setMasterPaused(false);
        PhotosSettings.setDeviceProfile(PhotosDeviceProfileEngine.PROFILE_STOCK);
        PhotosBackupHealthMonitor.HealthSnapshot stockSnap = PhotosBackupHealthMonitor.captureSnapshot(null);
        assertFalse(stockSnap.isPixelXlUnlimitedVerified());
    }

    private static void writeSegment(ByteArrayOutputStream out, int marker, byte[] payload) throws Exception {
        int len = payload.length + 2;
        out.write(0xFF);
        out.write(marker);
        out.write((len >> 8) & 0xFF);
        out.write(len & 0xFF);
        out.write(payload);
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
