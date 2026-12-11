/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/test/java/app/zaxor/extension/photos/PhotosUniversalMetadataEngineTest.java

package app.zaxor.extension.photos;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.List;
import java.util.zip.CRC32;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public final class PhotosUniversalMetadataEngineTest {

    private static final long TEST_EPOCH_MS = 1796950466000L; // 2026-12-11T00:54:26Z

    private static PhotosUniversalMetadataEngine.CaptureGeoMetadata sampleHanoiMeta() {
        return new PhotosUniversalMetadataEngine.CaptureGeoMetadata(
                21.028511, 105.854165, true, 14.5,
                TEST_EPOCH_MS, "+07:00",
                "Xiaomi", "22081212G",
                "Hoan Kiem, Hanoi, Vietnam", "Hanoi", "Hanoi", "Vietnam", "VN"
        );
    }

    private static PhotosUniversalMetadataEngine.CaptureGeoMetadata sampleSouthernWestMeta() {
        return new PhotosUniversalMetadataEngine.CaptureGeoMetadata(
                -34.603722, -58.381592, true, -12.0,
                TEST_EPOCH_MS, "-03:00",
                "Google", "Pixel 10 Pro XL",
                "Obelisco, Buenos Aires, Argentina", "Buenos Aires", "CABA", "Argentina", "AR"
        );
    }

    // ---- 1. Format Detection & Coordinate Parsers ----

    @Test
    public void detectFormatRecognizesAllFiveContainers() {
        assertEquals(PhotosUniversalMetadataEngine.FMT_JPEG,
                PhotosUniversalMetadataEngine.detectFormat(buildMinimalJpeg()));
        assertEquals(PhotosUniversalMetadataEngine.FMT_PNG,
                PhotosUniversalMetadataEngine.detectFormat(buildMinimalPng()));
        assertEquals(PhotosUniversalMetadataEngine.FMT_GIF,
                PhotosUniversalMetadataEngine.detectFormat(buildSampleGif89a()));
        assertEquals(PhotosUniversalMetadataEngine.FMT_WEBP,
                PhotosUniversalMetadataEngine.detectFormat(buildMinimalVp8Webp(640, 480)));
        assertEquals(PhotosUniversalMetadataEngine.FMT_MP4,
                PhotosUniversalMetadataEngine.detectFormat(buildSyntheticMp4(true, false)));
        assertEquals(PhotosUniversalMetadataEngine.FMT_UNKNOWN,
                PhotosUniversalMetadataEngine.detectFormat(new byte[]{1, 2, 3}));
        assertEquals(PhotosUniversalMetadataEngine.FMT_UNKNOWN,
                PhotosUniversalMetadataEngine.detectFormat(null));
    }

    @Test
    public void iso6709AndXmpGpsFormatParseRoundTripAllHemispheres() {
        String isoHanoi = PhotosUniversalMetadataEngine.formatIso6709(21.0285, 105.8542, true, 14.5);
        assertTrue(isoHanoi.startsWith("+21.0285+105.8542+014.500/"));
        PhotosTakeoutAndGpsEngine.GpsCoord parsedHanoi = PhotosUniversalMetadataEngine.parseIso6709(isoHanoi);
        assertNotNull(parsedHanoi);
        assertEquals(21.0285, parsedHanoi.latitude, 0.0005);
        assertEquals(105.8542, parsedHanoi.longitude, 0.0005);

        String isoSw = PhotosUniversalMetadataEngine.formatIso6709(-34.6037, -58.3816, true, -12.0);
        PhotosTakeoutAndGpsEngine.GpsCoord parsedSw = PhotosUniversalMetadataEngine.parseIso6709(isoSw);
        assertNotNull(parsedSw);
        assertEquals(-34.6037, parsedSw.latitude, 0.0005);
        assertEquals(-58.3816, parsedSw.longitude, 0.0005);

        String xmpLat = PhotosUniversalMetadataEngine.formatXmpGpsCoord(-34.603722, true);
        String xmpLon = PhotosUniversalMetadataEngine.formatXmpGpsCoord(-58.381592, false);
        assertTrue(xmpLat.endsWith("S"));
        assertTrue(xmpLon.endsWith("W"));
        assertEquals(-34.603722, PhotosUniversalMetadataEngine.parseXmpGpsCoord(xmpLat), 0.0002);
        assertEquals(-58.381592, PhotosUniversalMetadataEngine.parseXmpGpsCoord(xmpLon), 0.0002);
    }

    // ---- 2. JPEG Lossless Injection (Bare + Existing EXIF + Ultra HDR XMP Preservation) ----

    @Test
    public void jpegBareInjectsFullExifGpsAndXmpCleanly() {
        byte[] bare = buildMinimalJpeg();
        PhotosUniversalMetadataEngine.CaptureGeoMetadata meta = sampleHanoiMeta();
        byte[] stamped = PhotosUniversalMetadataEngine.injectMetadataLossless(bare, meta);
        assertNotNull(stamped);
        assertEquals(0xFF, stamped[0] & 0xFF);
        assertEquals(0xD8, stamped[1] & 0xFF);

        PhotosUniversalMetadataEngine.ExtractedMetadata ex = PhotosUniversalMetadataEngine.extractMetadata(stamped);
        assertEquals(PhotosUniversalMetadataEngine.FMT_JPEG, ex.format);
        assertTrue(ex.hasGps);
        assertTrue(ex.isCloudLocationReady());
        assertTrue(ex.hasExifOrAtom);
        assertTrue(ex.hasXmp);
        assertEquals(21.028511, ex.latitude, 0.0005);
        assertEquals(105.854165, ex.longitude, 0.0005);
        assertEquals("Xiaomi", ex.cameraMake);
        assertEquals("22081212G", ex.cameraModel);
        assertTrue(ex.placeLabel.contains("Hanoi"));

        // Verify PhotosExifScrubber + PhotosTakeoutAndGpsEngine also decode it identically
        PhotosTakeoutAndGpsEngine.GpsCoord gps = PhotosTakeoutAndGpsEngine.extractGpsCoordinates(stamped);
        assertNotNull(gps);
        assertEquals(21.028511, gps.latitude, 0.0005);
        assertEquals(105.854165, gps.longitude, 0.0005);
        PhotosExifScrubber.CameraMetadata cam = PhotosExifScrubber.extractCameraMetadata(stamped);
        assertTrue(cam.validJpeg);
        assertTrue(cam.hasExif);
        assertTrue(cam.hasGps);
        assertEquals("Xiaomi", cam.make);
        assertEquals("22081212G", cam.model);
    }

    @Test
    public void jpegPreservesExistingBigEndianExifAndUltraHdrGainMapXmp() {
        byte[] withExifAndHdr = buildJpegWithExistingBigEndianExifAndUltraHdrXmp();
        byte[] stamped = PhotosUniversalMetadataEngine.injectJpegMetadataLossless(withExifAndHdr, sampleSouthernWestMeta());
        assertNotNull(stamped);

        PhotosUniversalMetadataEngine.ExtractedMetadata ex = PhotosUniversalMetadataEngine.extractMetadata(stamped);
        assertTrue(ex.hasGps);
        assertEquals(-34.603722, ex.latitude, 0.0005);
        assertEquals(-58.381592, ex.longitude, 0.0005);

        // Existing camera Make/Model inside original Big-Endian TIFF must be preserved!
        PhotosExifScrubber.CameraMetadata cam = PhotosExifScrubber.extractCameraMetadata(stamped);
        assertEquals("LeicaCam", cam.make);
        assertEquals("M11-Monochrom", cam.model);
        assertTrue(cam.hasGps);

        // Ultra HDR GainMap XMP segment must NOT be stripped or corrupted!
        String ascii = new String(stamped, StandardCharsets.ISO_8859_1);
        assertTrue("Ultra HDR GainMap XMP must survive GPS injection", ascii.contains("hdrgm:Version=\"1.0\""));
        assertEquals("Only single main XMP APP1 packet should exist alongside Ultra HDR",
                1, countAsciiOccurrences(stamped, "http://ns.adobe.com/xap/1.0/"));

        // Re-stamping with Hanoi coordinates must replace cleanly without duplicating GPS
        byte[] restamped = PhotosUniversalMetadataEngine.injectJpegMetadataLossless(stamped, sampleHanoiMeta());
        assertNotNull(restamped);
        PhotosUniversalMetadataEngine.ExtractedMetadata ex2 = PhotosUniversalMetadataEngine.extractMetadata(restamped);
        assertEquals(21.028511, ex2.latitude, 0.0005);
        assertEquals(105.854165, ex2.longitude, 0.0005);
    }

    // ---- 3. MP4 / MOV Lossless ISO BMFF Rewriter (moov-before-mdat + moov-after-mdat + streaming) ----

    @Test
    public void mp4MoovBeforeMdatShiftsStcoAndCo64AndPreservesMdatBytes() {
        byte[] orig = buildSyntheticMp4(true, true);
        int origMdatStart = indexOfAscii(orig, "mdat");
        assertTrue(origMdatStart > 4);
        byte[] origMdatPayload = Arrays.copyOfRange(orig, origMdatStart + 4, orig.length);

        byte[] stamped = PhotosUniversalMetadataEngine.injectMp4MetadataLossless(orig, sampleHanoiMeta());
        assertNotNull(stamped);

        // Verify mdat payload is 100% untouched byte-for-byte
        int newMdatStart = indexOfAscii(stamped, "mdat");
        assertTrue(newMdatStart > origMdatStart);
        byte[] newMdatPayload = Arrays.copyOfRange(stamped, newMdatStart + 4, stamped.length);
        assertArrayEquals("MP4 mdat video bitstream must be untouched", origMdatPayload, newMdatPayload);

        int delta = newMdatStart - origMdatStart;
        // Verify stco (32-bit chunk offset) shifted by exact delta
        int stcoPos = indexOfAscii(stamped, "stco");
        assertTrue(stcoPos > 0);
        int shiftedStcoOffset = readBE32(stamped, stcoPos + 12);
        assertEquals("stco offset must shift by exact moov growth delta", (origMdatStart + 4) + delta, shiftedStcoOffset);

        // Verify co64 (64-bit chunk offset) shifted by exact delta
        int co64Pos = indexOfAscii(stamped, "co64");
        assertTrue(co64Pos > 0);
        long shiftedCo64Offset = readBE64(stamped, co64Pos + 12);
        assertEquals("co64 offset must shift by exact moov growth delta", (origMdatStart + 4L) + delta, shiftedCo64Offset);

        // Verify round-trip extraction reads ©xyz + QuickTime keys/ilst + make/model/place
        PhotosUniversalMetadataEngine.ExtractedMetadata ex = PhotosUniversalMetadataEngine.extractMetadata(stamped);
        assertEquals(PhotosUniversalMetadataEngine.FMT_MP4, ex.format);
        assertTrue(ex.hasGps);
        assertTrue(ex.hasExifOrAtom);
        assertEquals(21.028511, ex.latitude, 0.0005);
        assertEquals(105.854165, ex.longitude, 0.0005);
        assertEquals("Xiaomi", ex.cameraMake);
        assertEquals("22081212G", ex.cameraModel);
        assertTrue(ex.placeLabel.contains("Hanoi"));
    }

    @Test
    public void mp4MoovAfterMdatKeepsStcoUnchangedAndStreamsIdentically() throws Exception {
        byte[] orig = buildSyntheticMp4(false, false);
        int origMdatStart = indexOfAscii(orig, "mdat");
        int origStcoPos = indexOfAscii(orig, "stco");
        int origStcoVal = readBE32(orig, origStcoPos + 12);

        PhotosUniversalMetadataEngine.CaptureGeoMetadata meta = sampleSouthernWestMeta();
        byte[] inMem = PhotosUniversalMetadataEngine.injectMp4MetadataLossless(orig, meta);
        assertNotNull(inMem);

        // mdat did not move -> stco offset must remain identical!
        int newMdatStart = indexOfAscii(inMem, "mdat");
        assertEquals(origMdatStart, newMdatStart);
        int newStcoPos = indexOfAscii(inMem, "stco");
        assertEquals(origStcoVal, readBE32(inMem, newStcoPos + 12));

        // Streaming file API must produce byte-for-byte identical output
        File src = File.createTempFile("kz_mp4_src_", ".mp4");
        File dst = File.createTempFile("kz_mp4_dst_", ".mp4");
        try {
            try (FileOutputStream fos = new FileOutputStream(src)) {
                fos.write(orig);
            }
            assertTrue(PhotosUniversalMetadataEngine.injectMp4MetadataFileLossless(src, dst, meta));
            byte[] streamed = Files.readAllBytes(dst.toPath());
            assertArrayEquals(inMem, streamed);

            PhotosUniversalMetadataEngine.ExtractedMetadata ex = PhotosUniversalMetadataEngine.extractMetadata(streamed);
            assertTrue(ex.hasGps);
            assertEquals(-34.603722, ex.latitude, 0.0005);
            assertEquals(-58.381592, ex.longitude, 0.0005);
            assertEquals("Google", ex.cameraMake);
            assertEquals("Pixel 10 Pro XL", ex.cameraModel);
        } finally {
            src.delete();
            dst.delete();
        }
    }

    // ---- 4. GIF89a Lossless Adobe XMP Application Extension + Magic Trailer ----

    @Test
    public void gif89aInjectsValidXmpMagicTrailerPreservingFramesAndIsIdempotent() {
        byte[] origGif = buildSampleGif89a();
        byte[] stamped = PhotosUniversalMetadataEngine.injectGifMetadataLossless(origGif, sampleHanoiMeta());
        assertNotNull(stamped);
        assertEquals("GIF89a", new String(stamped, 0, 6, StandardCharsets.ISO_8859_1));
        assertEquals("GIF must end with 0x3B trailer", 0x3B, stamped[stamped.length - 1] & 0xFF);

        // Verify XMP DataXMP header & 258-byte Magic Trailer
        int xmpIdx = indexOfAscii(stamped, "XMP DataXMP");
        assertTrue("GIF must contain XMP DataXMP extension", xmpIdx > 13);
        int endPacket = indexOfAscii(stamped, "<?xpacket end=\"w\"?>");
        assertTrue(endPacket > xmpIdx);
        int trailerStart = endPacket + "<?xpacket end=\"w\"?>".length();
        assertEquals(0x01, stamped[trailerStart] & 0xFF);
        assertEquals(0xFF, stamped[trailerStart + 1] & 0xFF);
        assertEquals(0x01, stamped[trailerStart + 255] & 0xFF);
        assertEquals(0x00, stamped[trailerStart + 256] & 0xFF);
        assertEquals(0x00, stamped[trailerStart + 257] & 0xFF);

        // Verify extracted metadata
        PhotosUniversalMetadataEngine.ExtractedMetadata ex = PhotosUniversalMetadataEngine.extractMetadata(stamped);
        assertEquals(PhotosUniversalMetadataEngine.FMT_GIF, ex.format);
        assertTrue(ex.hasGps);
        assertTrue(ex.hasXmp);
        assertEquals(21.028511, ex.latitude, 0.0005);
        assertEquals(105.854165, ex.longitude, 0.0005);
        assertEquals("Xiaomi", ex.cameraMake);
        assertEquals("22081212G", ex.cameraModel);
        assertTrue(ex.placeLabel.contains("Hanoi"));

        // Re-stamping must replace old XMP cleanly (only 1 XMP DataXMP block!)
        byte[] restamped = PhotosUniversalMetadataEngine.injectGifMetadataLossless(stamped, sampleSouthernWestMeta());
        assertNotNull(restamped);
        assertEquals(1, countAsciiOccurrences(restamped, "XMP DataXMP"));
        PhotosUniversalMetadataEngine.ExtractedMetadata ex2 = PhotosUniversalMetadataEngine.extractMetadata(restamped);
        assertEquals(-34.603722, ex2.latitude, 0.0005);
        assertEquals(-58.381592, ex2.longitude, 0.0005);
    }

    // ---- 5. PNG Lossless eXIf + iTXt XMP with Valid IEEE CRC-32 ----

    @Test
    public void pngInjectsValidCrcExifAndItxtXmpPreservingIdat() {
        byte[] origPng = buildMinimalPng();
        byte[] stamped = PhotosUniversalMetadataEngine.injectPngMetadataLossless(origPng, sampleHanoiMeta());
        assertNotNull(stamped);
        assertTrue(verifyAllPngChunkCrcs(stamped));

        assertEquals(1, countAsciiOccurrences(stamped, "eXIf"));
        assertEquals(1, countAsciiOccurrences(stamped, "XML:com.adobe.xmp"));

        PhotosUniversalMetadataEngine.ExtractedMetadata ex = PhotosUniversalMetadataEngine.extractMetadata(stamped);
        assertEquals(PhotosUniversalMetadataEngine.FMT_PNG, ex.format);
        assertTrue(ex.hasGps);
        assertTrue(ex.hasExifOrAtom);
        assertTrue(ex.hasXmp);
        assertEquals(21.028511, ex.latitude, 0.0005);
        assertEquals(105.854165, ex.longitude, 0.0005);
        assertEquals("Xiaomi", ex.cameraMake);
        assertEquals("22081212G", ex.cameraModel);

        // Idempotent re-stamp
        byte[] restamped = PhotosUniversalMetadataEngine.injectPngMetadataLossless(stamped, sampleSouthernWestMeta());
        assertNotNull(restamped);
        assertTrue(verifyAllPngChunkCrcs(restamped));
        assertEquals(1, countAsciiOccurrences(restamped, "eXIf"));
        assertEquals(1, countAsciiOccurrences(restamped, "XML:com.adobe.xmp"));
        PhotosUniversalMetadataEngine.ExtractedMetadata ex2 = PhotosUniversalMetadataEngine.extractMetadata(restamped);
        assertEquals(-34.603722, ex2.latitude, 0.0005);
        assertEquals(-58.381592, ex2.longitude, 0.0005);
    }

    // ---- 6. WebP Lossless VP8/VP8L -> VP8X + EXIF + XMP ----

    @Test
    public void webpUpgradesVp8AndVp8lToVp8xWithExactCanvasDimsAndGps() {
        // Test lossy VP8 (640x480)
        byte[] vp8 = buildMinimalVp8Webp(640, 480);
        byte[] stampedVp8 = PhotosUniversalMetadataEngine.injectWebpMetadataLossless(vp8, sampleHanoiMeta());
        assertNotNull(stampedVp8);
        assertEquals(stampedVp8.length - 8, readLE32(stampedVp8, 4));
        assertEquals("VP8X", new String(stampedVp8, 12, 4, StandardCharsets.ISO_8859_1));
        int flags = stampedVp8[20] & 0xFF;
        assertTrue("VP8X EXIF flag must be set", (flags & 0x08) != 0);
        assertTrue("VP8X XMP flag must be set", (flags & 0x04) != 0);
        int wMinus1 = (stampedVp8[24] & 0xFF) | ((stampedVp8[25] & 0xFF) << 8) | ((stampedVp8[26] & 0xFF) << 16);
        int hMinus1 = (stampedVp8[27] & 0xFF) | ((stampedVp8[28] & 0xFF) << 8) | ((stampedVp8[29] & 0xFF) << 16);
        assertEquals(640, wMinus1 + 1);
        assertEquals(480, hMinus1 + 1);

        PhotosUniversalMetadataEngine.ExtractedMetadata ex1 = PhotosUniversalMetadataEngine.extractMetadata(stampedVp8);
        assertEquals(PhotosUniversalMetadataEngine.FMT_WEBP, ex1.format);
        assertTrue(ex1.hasGps);
        assertTrue(ex1.hasExifOrAtom);
        assertTrue(ex1.hasXmp);
        assertEquals(21.028511, ex1.latitude, 0.0005);
        assertEquals(105.854165, ex1.longitude, 0.0005);

        // Test lossless VP8L (320x240)
        byte[] vp8l = buildMinimalVp8lWebp(320, 240);
        byte[] stampedVp8l = PhotosUniversalMetadataEngine.injectWebpMetadataLossless(vp8l, sampleSouthernWestMeta());
        assertNotNull(stampedVp8l);
        assertEquals(stampedVp8l.length - 8, readLE32(stampedVp8l, 4));
        int lw = ((stampedVp8l[24] & 0xFF) | ((stampedVp8l[25] & 0xFF) << 8) | ((stampedVp8l[26] & 0xFF) << 16)) + 1;
        int lh = ((stampedVp8l[27] & 0xFF) | ((stampedVp8l[28] & 0xFF) << 8) | ((stampedVp8l[29] & 0xFF) << 16)) + 1;
        assertEquals(320, lw);
        assertEquals(240, lh);

        PhotosUniversalMetadataEngine.ExtractedMetadata ex2 = PhotosUniversalMetadataEngine.extractMetadata(stampedVp8l);
        assertTrue(ex2.hasGps);
        assertEquals(-34.603722, ex2.latitude, 0.0005);
        assertEquals(-58.381592, ex2.longitude, 0.0005);
    }

    @Test
    public void animatedWebpMuxerCreatesValidVp8xAnimAnmfWithCloudReadyGps() {
        byte[] f1 = buildMinimalVp8Webp(320, 240);
        byte[] f2 = buildMinimalVp8Webp(320, 240);
        byte[] anim = PhotosGifAndZipEngine.encodeAnimatedWebpFromSingleFrames(
                Arrays.asList(f1, f2), 320, 240, 125, sampleHanoiMeta());
        assertNotNull(anim);
        assertEquals(anim.length - 8, readLE32(anim, 4));
        assertEquals("VP8X", new String(anim, 12, 4, StandardCharsets.ISO_8859_1));
        int flags = anim[20] & 0xFF;
        assertTrue("ANIM flag must be set", (flags & 0x02) != 0);
        assertTrue("EXIF flag must be set", (flags & 0x08) != 0);
        assertTrue("XMP flag must be set", (flags & 0x04) != 0);
        assertEquals(1, countAsciiOccurrences(anim, "ANIM"));
        assertEquals(2, countAsciiOccurrences(anim, "ANMF"));

        PhotosUniversalMetadataEngine.ExtractedMetadata ex = PhotosUniversalMetadataEngine.extractMetadata(anim);
        assertEquals(PhotosUniversalMetadataEngine.FMT_WEBP, ex.format);
        assertTrue(ex.hasGps);
        assertTrue(ex.hasExifOrAtom);
        assertTrue(ex.hasXmp);
        assertEquals(21.028511, ex.latitude, 0.0005);
        assertEquals(105.854165, ex.longitude, 0.0005);
        assertEquals("Xiaomi", ex.cameraMake);
        assertEquals("22081212G", ex.cameraModel);
    }

    // ---- 7. Guardian JSON & Date Parsing ----

    @Test
    public void guardianPlaceJsonAndVideoDateParsersRoundTripCleanly() {
        PhotosGeoCaptureGuardian.ResolvedPlace orig = new PhotosGeoCaptureGuardian.ResolvedPlace(
                10.7769, 106.7009, true, 9.2,
                "District 1, Ho Chi Minh City, Vietnam", "Ho Chi Minh City",
                "Ho Chi Minh", "Vietnam", "VN", TEST_EPOCH_MS, "live_gps");
        String json = PhotosGeoCaptureGuardian.serializeResolvedPlaceJson(orig);
        assertFalse(json.isEmpty());
        PhotosGeoCaptureGuardian.ResolvedPlace parsed = PhotosGeoCaptureGuardian.parseResolvedPlaceJson(json);
        assertNotNull(parsed);
        assertTrue(parsed.isValid());
        assertEquals(10.7769, parsed.latitude, 0.00001);
        assertEquals(106.7009, parsed.longitude, 0.00001);
        assertEquals("Ho Chi Minh City", parsed.city);
        assertEquals("VN", parsed.countryCode);

        assertNull(PhotosGeoCaptureGuardian.parseResolvedPlaceJson(""));
        assertNull(PhotosGeoCaptureGuardian.parseResolvedPlaceJson("{\"lat\":0,\"lon\":0}"));

        assertTrue(PhotosGeoCaptureGuardian.parseVideoDateEpochMs("20261211T071426.000Z") > 1700000000000L);
        assertTrue(PhotosGeoCaptureGuardian.parseVideoDateEpochMs("2026:12:11 14:14:26") > 1700000000000L);
        assertEquals(0L, PhotosGeoCaptureGuardian.parseVideoDateEpochMs("not-a-date"));
    }

    @Test
    public void hardwareVideoCompressorPlansAlignedDimensionsAndClampedBitrate() {
        PhotosHardwareVideoCompressor.CompressionPlan p15 =
                PhotosHardwareVideoCompressor.computePlan(3840, 2160, 60_000L, 15, 1280);
        assertEquals(0, p15.outWidth % 16);
        assertEquals(0, p15.outHeight % 16);
        assertTrue(p15.outWidth <= 1280);
        assertTrue(p15.videoBitrateBps >= PhotosHardwareVideoCompressor.MIN_VIDEO_BITRATE_BPS);
        assertTrue(p15.videoBitrateBps <= PhotosHardwareVideoCompressor.MAX_VIDEO_BITRATE_BPS);
        assertTrue("Estimated output must stay under target MB budget",
                p15.estimatedBytes <= 15L * 1024L * 1024L);

        PhotosHardwareVideoCompressor.CompressionPlan longClip =
                PhotosHardwareVideoCompressor.computePlan(1920, 1080, 3_600_000L, 15, 1280);
        assertEquals(PhotosHardwareVideoCompressor.MIN_VIDEO_BITRATE_BPS, longClip.videoBitrateBps);
    }

    // ---- Synthetic Binary Fixture Builders ----

    private static byte[] buildMinimalJpeg() {
        return new byte[]{
                (byte) 0xFF, (byte) 0xD8,
                (byte) 0xFF, (byte) 0xE0, 0x00, 0x10,
                'J', 'F', 'I', 'F', 0x00, 0x01, 0x01, 0x00, 0x00, 0x01, 0x00, 0x01, 0x00, 0x00,
                (byte) 0xFF, (byte) 0xDA, 0x00, 0x08, 0x01, 0x01, 0x00, 0x00, 0x3F, 0x00,
                0x55, 0x22, 0x11,
                (byte) 0xFF, (byte) 0xD9
        };
    }

    private static byte[] buildJpegWithExistingBigEndianExifAndUltraHdrXmp() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(0xFF); out.write(0xD8);

        // Big-endian TIFF (MM) with Make="LeicaCam", Model="M11-Monochrom", Orientation=6
        ByteArrayOutputStream tiff = new ByteArrayOutputStream();
        tiff.write('M'); tiff.write('M');
        tiff.write(0x00); tiff.write(0x2A);
        writeBE32(tiff, 8);
        // IFD0: 3 entries -> 2 + 36 + 4 = 42 bytes -> heap starts at offset 50
        tiff.write(0x00); tiff.write(0x03);
        byte[] make = "LeicaCam\0".getBytes(StandardCharsets.US_ASCII); // 9 bytes -> pad to 10
        byte[] model = "M11-Monochrom\0".getBytes(StandardCharsets.US_ASCII); // 14 bytes
        int makeOff = 50;
        int modelOff = 60;
        // 0x010F Make
        writeBE16(tiff, 0x010F); writeBE16(tiff, 2); writeBE32(tiff, make.length); writeBE32(tiff, makeOff);
        // 0x0110 Model
        writeBE16(tiff, 0x0110); writeBE16(tiff, 2); writeBE32(tiff, model.length); writeBE32(tiff, modelOff);
        // 0x0112 Orientation = 6
        writeBE16(tiff, 0x0112); writeBE16(tiff, 3); writeBE32(tiff, 1); writeBE16(tiff, 6); writeBE16(tiff, 0);
        writeBE32(tiff, 0); // next IFD
        tiff.write(make, 0, make.length);
        tiff.write(0); // pad to offset 60
        tiff.write(model, 0, model.length);

        byte[] tiffBytes = tiff.toByteArray();
        byte[] exifPayload = new byte[6 + tiffBytes.length];
        System.arraycopy("Exif\0\0".getBytes(StandardCharsets.ISO_8859_1), 0, exifPayload, 0, 6);
        System.arraycopy(tiffBytes, 0, exifPayload, 6, tiffBytes.length);
        writeJpegSeg(out, 0xE1, exifPayload);

        // Ultra HDR GainMap XMP segment
        byte[] hdrXmp = ("http://ns.adobe.com/xap/1.0/\0<x:xmpmeta xmlns:hdrgm=\"http://ns.adobe.com/hdr-gain-map/1.0/\" hdrgm:Version=\"1.0\"/>")
                .getBytes(StandardCharsets.UTF_8);
        writeJpegSeg(out, 0xE1, hdrXmp);

        out.write(0xFF); out.write(0xDA); out.write(0x00); out.write(0x08);
        out.write(0x01); out.write(0x01); out.write(0x00); out.write(0x00); out.write(0x3F); out.write(0x00);
        out.write(0x77); out.write(0x88);
        out.write(0xFF); out.write(0xD9);
        return out.toByteArray();
    }

    private static byte[] buildSyntheticMp4(boolean moovBeforeMdat, boolean includeCo64) {
        byte[] ftypPayload = "isom\0\0\2\0isommp42".getBytes(StandardCharsets.ISO_8859_1);
        byte[] ftyp = wrapBox("ftyp", ftypPayload);
        byte[] mdatPayload = "FAKE_4K_HEVC_VIDEO_BITSTREAM_BYTES_0123456789ABCDEF".getBytes(StandardCharsets.ISO_8859_1);
        byte[] mdat = wrapBox("mdat", mdatPayload);

        // Build mvhd (version 0, 100 bytes payload)
        byte[] mvhdPayload = new byte[100];
        writeBE32Arr(mvhdPayload, 4, 1000);
        writeBE32Arr(mvhdPayload, 8, 1000);
        writeBE32Arr(mvhdPayload, 12, 1000); // timescale
        writeBE32Arr(mvhdPayload, 16, 3000); // duration
        byte[] mvhd = wrapBox("mvhd", mvhdPayload);

        // Build stco + optional co64 inside trak/mdia/minf/stbl with exact mdat payload offset
        int mdatDataOffset;
        if (!moovBeforeMdat) {
            mdatDataOffset = ftyp.length + 8;
        } else {
            // Compute moov size first with placeholder offsets
            byte[] dummyMoov = buildMoovWithOffsets(mvhd, 0, includeCo64);
            mdatDataOffset = ftyp.length + dummyMoov.length + 8;
        }
        byte[] moov = buildMoovWithOffsets(mvhd, mdatDataOffset, includeCo64);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(ftyp, 0, ftyp.length);
        if (moovBeforeMdat) {
            out.write(moov, 0, moov.length);
            out.write(mdat, 0, mdat.length);
        } else {
            out.write(mdat, 0, mdat.length);
            out.write(moov, 0, moov.length);
        }
        return out.toByteArray();
    }

    private static byte[] buildMoovWithOffsets(byte[] mvhd, int mdatDataOffset, boolean includeCo64) {
        ByteArrayOutputStream stcoP = new ByteArrayOutputStream();
        writeBE32(stcoP, 0); // version/flags
        writeBE32(stcoP, 1); // count
        writeBE32(stcoP, mdatDataOffset);
        byte[] stco = wrapBox("stco", stcoP.toByteArray());

        ByteArrayOutputStream stblP = new ByteArrayOutputStream();
        stblP.write(stco, 0, stco.length);
        if (includeCo64) {
            ByteArrayOutputStream co64P = new ByteArrayOutputStream();
            writeBE32(co64P, 0);
            writeBE32(co64P, 1);
            writeBE32(co64P, 0);
            writeBE32(co64P, mdatDataOffset);
            byte[] co64 = wrapBox("co64", co64P.toByteArray());
            stblP.write(co64, 0, co64.length);
        }
        byte[] stbl = wrapBox("stbl", stblP.toByteArray());
        byte[] minf = wrapBox("minf", stbl);
        byte[] mdia = wrapBox("mdia", minf);
        byte[] trak = wrapBox("trak", mdia);

        ByteArrayOutputStream moovP = new ByteArrayOutputStream();
        moovP.write(mvhd, 0, mvhd.length);
        moovP.write(trak, 0, trak.length);
        return wrapBox("moov", moovP.toByteArray());
    }

    private static byte[] buildSampleGif89a() {
        int[] f1 = new int[16 * 16];
        int[] f2 = new int[16 * 16];
        Arrays.fill(f1, 0xFFCC3333);
        Arrays.fill(f2, 0xFF3399FF);
        List<int[]> frames = Arrays.asList(f1, f2);
        return PhotosGifAndZipEngine.encodeGif89a(frames, 16, 16, 10, true);
    }

    private static byte[] buildMinimalPng() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A}, 0, 8);
        byte[] ihdr = new byte[]{0, 0, 0, 1, 0, 0, 0, 1, 8, 2, 0, 0, 0};
        writePngChunk(out, "IHDR", ihdr);
        byte[] idat = new byte[]{0x78, (byte) 0x9C, 0x63, 0x60, 0x00, 0x00, 0x00, 0x04, 0x00, 0x01};
        writePngChunk(out, "IDAT", idat);
        writePngChunk(out, "IEND", new byte[0]);
        return out.toByteArray();
    }

    private static byte[] buildMinimalVp8Webp(int width, int height) {
        // Minimal VP8 keyframe header (10 bytes): frame tag (3B) + 0x9D 0x01 0x2A + LE16 width + LE16 height
        byte[] vp8 = new byte[]{
                0x10, 0x00, 0x00,
                (byte) 0x9D, 0x01, 0x2A,
                (byte) (width & 0xFF), (byte) ((width >>> 8) & 0x3F),
                (byte) (height & 0xFF), (byte) ((height >>> 8) & 0x3F),
                0x00, 0x00
        };
        return wrapRiffWebp("VP8 ", vp8);
    }

    private static byte[] buildMinimalVp8lWebp(int width, int height) {
        int bits = ((width - 1) & 0x3FFF) | (((height - 1) & 0x3FFF) << 14);
        byte[] vp8l = new byte[]{
                0x2F,
                (byte) (bits & 0xFF),
                (byte) ((bits >>> 8) & 0xFF),
                (byte) ((bits >>> 16) & 0xFF),
                (byte) ((bits >>> 24) & 0xFF),
                0x00
        };
        return wrapRiffWebp("VP8L", vp8l);
    }

    private static byte[] wrapRiffWebp(String fourCc, byte[] payload) {
        int pad = payload.length & 1;
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        body.write("WEBP".getBytes(StandardCharsets.ISO_8859_1), 0, 4);
        body.write(fourCc.getBytes(StandardCharsets.ISO_8859_1), 0, 4);
        writeLE32(body, payload.length);
        body.write(payload, 0, payload.length);
        if (pad != 0) body.write(0);
        byte[] inner = body.toByteArray();
        ByteArrayOutputStream riff = new ByteArrayOutputStream();
        riff.write("RIFF".getBytes(StandardCharsets.ISO_8859_1), 0, 4);
        writeLE32(riff, inner.length);
        riff.write(inner, 0, inner.length);
        return riff.toByteArray();
    }

    private static boolean verifyAllPngChunkCrcs(byte[] png) {
        int pos = 8;
        int chunks = 0;
        while (pos + 12 <= png.length) {
            int len = readBE32(png, pos);
            if (len < 0 || pos + 12 + len > png.length) return false;
            CRC32 crc = new CRC32();
            crc.update(png, pos + 4, 4 + len);
            int expected = readBE32(png, pos + 8 + len);
            if ((int) crc.getValue() != expected) return false;
            chunks++;
            String type = new String(png, pos + 4, 4, StandardCharsets.ISO_8859_1);
            pos += 12 + len;
            if ("IEND".equals(type)) return chunks >= 5;
        }
        return false;
    }

    private static void writePngChunk(ByteArrayOutputStream out, String type, byte[] data) {
        byte[] t = type.getBytes(StandardCharsets.ISO_8859_1);
        writeBE32(out, data.length);
        out.write(t, 0, 4);
        out.write(data, 0, data.length);
        CRC32 crc = new CRC32();
        crc.update(t, 0, 4);
        crc.update(data, 0, data.length);
        writeBE32(out, (int) crc.getValue());
    }

    private static byte[] wrapBox(String fourCc, byte[] payload) {
        ByteArrayOutputStream out = new ByteArrayOutputStream(8 + payload.length);
        writeBE32(out, 8 + payload.length);
        out.write(fourCc.getBytes(StandardCharsets.ISO_8859_1), 0, 4);
        out.write(payload, 0, payload.length);
        return out.toByteArray();
    }

    private static void writeJpegSeg(ByteArrayOutputStream out, int marker, byte[] payload) {
        int segLen = payload.length + 2;
        out.write(0xFF); out.write(marker);
        out.write((segLen >>> 8) & 0xFF); out.write(segLen & 0xFF);
        out.write(payload, 0, payload.length);
    }

    private static int indexOfAscii(byte[] data, String needle) {
        byte[] n = needle.getBytes(StandardCharsets.ISO_8859_1);
        for (int i = 0; i <= data.length - n.length; i++) {
            boolean ok = true;
            for (int j = 0; j < n.length; j++) {
                if (data[i + j] != n[j]) {
                    ok = false;
                    break;
                }
            }
            if (ok) return i;
        }
        return -1;
    }

    private static int countAsciiOccurrences(byte[] data, String needle) {
        byte[] n = needle.getBytes(StandardCharsets.ISO_8859_1);
        int count = 0;
        for (int i = 0; i <= data.length - n.length; i++) {
            boolean ok = true;
            for (int j = 0; j < n.length; j++) {
                if (data[i + j] != n[j]) {
                    ok = false;
                    break;
                }
            }
            if (ok) {
                count++;
                i += n.length - 1;
            }
        }
        return count;
    }

    private static void writeBE16(ByteArrayOutputStream out, int v) {
        out.write((v >>> 8) & 0xFF); out.write(v & 0xFF);
    }

    private static void writeBE32(ByteArrayOutputStream out, int v) {
        out.write((v >>> 24) & 0xFF); out.write((v >>> 16) & 0xFF);
        out.write((v >>> 8) & 0xFF); out.write(v & 0xFF);
    }

    private static void writeBE32Arr(byte[] b, int off, int v) {
        b[off] = (byte) ((v >>> 24) & 0xFF); b[off + 1] = (byte) ((v >>> 16) & 0xFF);
        b[off + 2] = (byte) ((v >>> 8) & 0xFF); b[off + 3] = (byte) (v & 0xFF);
    }

    private static void writeLE32(ByteArrayOutputStream out, int v) {
        out.write(v & 0xFF); out.write((v >>> 8) & 0xFF);
        out.write((v >>> 16) & 0xFF); out.write((v >>> 24) & 0xFF);
    }

    private static int readBE32(byte[] b, int off) {
        return ((b[off] & 0xFF) << 24) | ((b[off + 1] & 0xFF) << 16)
                | ((b[off + 2] & 0xFF) << 8) | (b[off + 3] & 0xFF);
    }

    private static long readBE64(byte[] b, int off) {
        return ((readBE32(b, off) & 0xFFFFFFFFL) << 32) | (readBE32(b, off + 4) & 0xFFFFFFFFL);
    }

    private static int readLE32(byte[] b, int off) {
        return (b[off] & 0xFF) | ((b[off + 1] & 0xFF) << 8)
                | ((b[off + 2] & 0xFF) << 16) | ((b[off + 3] & 0xFF) << 24);
    }
}
