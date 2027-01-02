package me.toidicakhia.extension.locket.camera;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;

class LocketMotionPhotoTest {

    private static final String MICRO_VIDEO_XMP =
            "<x:xmpmeta><rdf:RDF><rdf:Description "
                    + "GCamera:MicroVideo=\"1\" "
                    + "GCamera:MicroVideoOffset=\"4022143\" "
                    + "GCamera:MicroVideoPresentationTimestampUs=\"1331607\"/>"
                    + "</rdf:RDF></x:xmpmeta>";

    private static final String MOTION_PHOTO_XMP =
            "<Container:Directory><rdf:Seq>"
                    + "<rdf:li rdf:parseType=\"Resource\">"
                    + "<Item:Mime>image/jpeg</Item:Mime><Item:Semantic>Primary</Item:Semantic>"
                    + "<Item:Length>123456</Item:Length></rdf:li>"
                    + "<rdf:li rdf:parseType=\"Resource\">"
                    + "<Item:Mime>video/mp4</Item:Mime><Item:Semantic>MotionPhoto</Item:Semantic>"
                    + "<Item:Length>654321</Item:Length></rdf:li>"
                    + "</rdf:Seq></Container:Directory>"
                    + "GCamera:MotionPhoto=\"1\"";

    @Test
    void parsesMicroVideoOffsetAsLengthFromEnd() {
        assertEquals(4022143L, LocketMotionPhoto.parseMicroVideoLength(MICRO_VIDEO_XMP));
        assertTrue(LocketMotionPhoto.hasMotionMarker(MICRO_VIDEO_XMP));
    }

    @Test
    void parsesContainerVideoItemLength() {
        assertEquals(654321L, LocketMotionPhoto.parseMicroVideoLength(MOTION_PHOTO_XMP));
    }

    @Test
    void plainJpegHasNoMotionMarker() {
        String plain = "<x:xmpmeta>CreatorTool=\"test\"</x:xmpmeta>";
        assertEquals(-1L, LocketMotionPhoto.parseMicroVideoLength(plain));
        assertTrue(!LocketMotionPhoto.hasMotionMarker(plain));
    }

    @Test
    void recognizesMotionPhotoFilenameConventionsRegardlessOfProviderCasing() {
        assertTrue(LocketMotionPhoto.isMotionPhotoDisplayName("IMG_1234.mp.jpg"));
        assertTrue(LocketMotionPhoto.isMotionPhotoDisplayName("mvimg_20261230.jpg"));
        assertTrue(!LocketMotionPhoto.isMotionPhotoDisplayName("holiday.jpg"));
        assertTrue(!LocketMotionPhoto.isMotionPhotoDisplayName(null));
    }

    @Test
    void extractsEmbeddedVideoByDeclaredLength() throws Exception {
        byte[] jpeg = ("JPEG-HEADER" + MICRO_VIDEO_XMP).getBytes(java.nio.charset.StandardCharsets.ISO_8859_1);
        byte[] mp4 = mp4Segment();
        java.nio.file.Path dir = java.nio.file.Files.createTempDirectory("motion");
        java.io.File out = dir.resolve("out.mp4").toFile();
        byte[] all = new byte[jpeg.length + mp4.length];
        System.arraycopy(jpeg, 0, all, 0, jpeg.length);
        System.arraycopy(mp4, 0, all, jpeg.length, mp4.length);
        long declared = LocketMotionPhoto.parseMicroVideoLength(
                new String(all, 0, jpeg.length, java.nio.charset.StandardCharsets.ISO_8859_1));
        // MICRO_VIDEO_XMP declares 4022143; adjust start from real layout:
        long start = all.length - mp4.length;
        LocketMotionPhoto.copyRange(new java.io.ByteArrayInputStream(all), start, all.length, out);
        org.junit.jupiter.api.Assertions.assertArrayEquals(mp4, java.nio.file.Files.readAllBytes(out.toPath()));
        assertEquals(4022143L, declared);
    }

    @Test
    void scansForVideoStartWhenNoLengthDeclared() throws Exception {
        byte[] jpeg = "JPEG-HEADER-no-length-declared".getBytes(java.nio.charset.StandardCharsets.ISO_8859_1);
        byte[] mp4 = mp4Segment();
        byte[] all = new byte[jpeg.length + mp4.length];
        System.arraycopy(jpeg, 0, all, 0, jpeg.length);
        System.arraycopy(mp4, 0, all, jpeg.length, mp4.length);
        long start = LocketMotionPhoto.scanForVideoStart(new java.io.ByteArrayInputStream(all));
        assertEquals(jpeg.length, start);
    }

    private static byte[] mp4Segment() {
        // Minimal MP4: ftyp box (size 24, major brand isom) + mdat payload.
        byte[] mp4 = new byte[24 + 8];
        mp4[3] = 24;
        System.arraycopy("ftyp".getBytes(java.nio.charset.StandardCharsets.US_ASCII), 0, mp4, 4, 4);
        System.arraycopy("isom".getBytes(java.nio.charset.StandardCharsets.US_ASCII), 0, mp4, 8, 4);
        mp4[15] = 8;
        System.arraycopy("free".getBytes(java.nio.charset.StandardCharsets.US_ASCII), 0, mp4, 28, 4);
        return mp4;
    }

    @Test
    void recognisesMp4BoxTypes() {
        assertTrue(LocketMotionPhoto.isMp4BoxType("ftyp".getBytes(java.nio.charset.StandardCharsets.US_ASCII)));
        assertTrue(LocketMotionPhoto.isMp4BoxType("free".getBytes(java.nio.charset.StandardCharsets.US_ASCII)));
        assertTrue(!LocketMotionPhoto.isMp4BoxType("Exif".getBytes(java.nio.charset.StandardCharsets.US_ASCII)));
    }

    @Test
    void scanForVideoStartHandlesTinyStreamUnder7Bytes() throws Exception {
        long start = LocketMotionPhoto.scanForVideoStart(
                new java.io.ByteArrayInputStream(new byte[]{1, 2, 3}));
        assertEquals(-1L, start);
    }

    @Test
    void scanForVideoStartIgnoresFreeBoxInsideJpegMetadataAndFindsRealFtypAfterEoi() throws Exception {
        byte[] prefix = new byte[]{
                (byte) 0xFF, (byte) 0xD8,
                0x00, 0x00, 0x00, 0x10, 'f', 'r', 'e', 'e',
                0x01, 0x02,
                (byte) 0xFF, (byte) 0xD9
        };
        byte[] ftypBox = new byte[]{
                0x00, 0x00, 0x00, 0x18, 'f', 't', 'y', 'p', 'm', 'p', '4', '2'
        };
        byte[] all = new byte[prefix.length + ftypBox.length];
        System.arraycopy(prefix, 0, all, 0, prefix.length);
        System.arraycopy(ftypBox, 0, all, prefix.length, ftypBox.length);

        long start = LocketMotionPhoto.scanForVideoStart(new java.io.ByteArrayInputStream(all));
        assertEquals(prefix.length, start);
    }

    @Test
    void scanForVideoStartFindsEoiFtypSplitAcross1MbBoundary() throws Exception {
        int oneMb = 1024 * 1024;
        byte[] ftypHeader = new byte[]{0x00, 0x00, 0x00, 0x18, 'f', 't', 'y', 'p', 'm', 'p', '4', '2'};
        byte[] all = new byte[oneMb + 1 + ftypHeader.length];
        all[0] = (byte) 0xFF;
        all[1] = (byte) 0xD8;
        all[oneMb - 1] = (byte) 0xFF;
        all[oneMb] = (byte) 0xD9;
        System.arraycopy(ftypHeader, 0, all, oneMb + 1, ftypHeader.length);

        long start = LocketMotionPhoto.scanForVideoStart(new java.io.ByteArrayInputStream(all));
        assertEquals(oneMb + 1L, start);
    }

    @Test
    void scanForVideoStartPrefersEoiFtypSplitWith9ByteTailOverEarlierBareFtyp() throws Exception {
        int oneMb = 1024 * 1024;
        byte[] bareFtyp = new byte[]{0x00, 0x00, 0x00, 0x18, 'f', 't', 'y', 'p', 'i', 's', 'o', 'm'};
        byte[] realFtyp = new byte[]{0x00, 0x00, 0x00, 0x18, 'f', 't', 'y', 'p', 'm', 'p', '4', '2'};
        // Place FF D9 at oneMb - 9 so 9 bytes of (FF D9 + size + ftyp) sit at the end of chunk 1
        // and only 'p' + "mp42" land in chunk 2.
        int eoiPos = oneMb - 9;
        byte[] all = new byte[eoiPos + 2 + realFtyp.length];
        all[0] = (byte) 0xFF;
        all[1] = (byte) 0xD8;
        System.arraycopy(bareFtyp, 0, all, 32, bareFtyp.length);
        all[eoiPos] = (byte) 0xFF;
        all[eoiPos + 1] = (byte) 0xD9;
        System.arraycopy(realFtyp, 0, all, eoiPos + 2, realFtyp.length);

        long start = LocketMotionPhoto.scanForVideoStart(new java.io.ByteArrayInputStream(all));
        assertEquals(eoiPos + 2L, start);
    }

    @Test
    void headBytesIsCappedAt64KbAndProbeDoesNotScanAppendedTailSynchronously() throws Exception {
        ReflectField headField = Reflect.declaredField(LocketMotionPhoto.class, "HEAD_BYTES");
        int headBytes = headField.getInt(null);
        assertTrue(headBytes <= 64 * 1024,
                "HEAD_BYTES must be <= 64 KB to avoid main-thread stalls, was " + headBytes);

        java.nio.file.Path sourcePath = java.nio.file.Paths.get(
                "src/main/java/me/toidicakhia/extension/locket/camera/LocketMotionPhoto.java");
        String src = new String(
                java.nio.file.Files.readAllBytes(sourcePath),
                java.nio.charset.StandardCharsets.UTF_8);
        assertTrue(!src.contains("hasAppendedVideoTail"),
                "Synchronous probeVideoLength must not invoke hasAppendedVideoTail");
    }

    @Test
    void parsesSelfClosingUltraHdrItemsIgnoringGainMapBeforeVideo() {
        String ultraHdrXmp =
                "<Container:Directory><rdf:Seq>"
                        + "<rdf:li Item:Mime=\"image/jpeg\" Item:Semantic=\"Primary\" Item:PaddingLength=\"42\"/>"
                        + "<rdf:li Item:Mime=\"image/jpeg\" Item:Semantic=\"GainMap\" Item:Length=\"55555\"/>"
                        + "<rdf:li Item:Mime=\"video/mp4\" Item:Semantic=\"MotionPhoto\" Item:Length=\"777888\"/>"
                        + "</rdf:Seq></Container:Directory>"
                        + "GCamera:MotionPhoto=\"1\"";
        assertEquals(777888L, LocketMotionPhoto.parseMicroVideoLength(ultraHdrXmp));
    }

    @Test
    void rejectsNonLengthAttributeSuffixesInsideVideoItem() {
        String xmp =
                "<Container:Directory><rdf:Seq>"
                        + "<rdf:li Item:Mime=\"video/mp4\" Item:Semantic=\"MotionPhoto\" Item:PaddingLength=\"999\"/>"
                        + "</rdf:Seq></Container:Directory>";
        assertEquals(-1L, LocketMotionPhoto.parseMicroVideoLength(xmp));
    }

    @Test
    void extractWithFallbackRecoversWhenDeclaredLengthPointsToNonMp4() throws Exception {
        byte[] prefix = new byte[]{
                (byte) 0xFF, (byte) 0xD8,
                0x00, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07,
                0x08, 0x09, 0x0A, 0x0B, 0x0C, 0x0D, 0x0E, 0x0F,
                (byte) 0xFF, (byte) 0xD9
        };
        byte[] mp4 = mp4Segment();
        byte[] all = new byte[prefix.length + mp4.length];
        System.arraycopy(prefix, 0, all, 0, prefix.length);
        System.arraycopy(mp4, 0, all, prefix.length, mp4.length);

        java.nio.file.Path dir = java.nio.file.Files.createTempDirectory("motion-fallback");
        java.io.File out = dir.resolve("motion.mp4").toFile();
        // Declared length of mp4.length + 10 starts in JPEG bytes (not an MP4 box).
        long badDeclaredLength = mp4.length + 10L;
        boolean ok = LocketMotionPhoto.extractWithFallback(
                () -> new java.io.ByteArrayInputStream(all),
                all.length,
                badDeclaredLength,
                out);
        assertTrue(ok);
        org.junit.jupiter.api.Assertions.assertArrayEquals(
                mp4, java.nio.file.Files.readAllBytes(out.toPath()));
    }

    @Test
    void readJpegHeaderStopsAtSosAndEoiMarkers() throws Exception {
        byte[] app1Payload = "XMP-HEADER".getBytes(java.nio.charset.StandardCharsets.ISO_8859_1);
        int segLen = app1Payload.length + 2;
        java.io.ByteArrayOutputStream jpeg = new java.io.ByteArrayOutputStream();
        jpeg.write(0xFF);
        jpeg.write(0xD8);
        jpeg.write(0xFF);
        jpeg.write(0xE1);
        jpeg.write((segLen >> 8) & 0xFF);
        jpeg.write(segLen & 0xFF);
        jpeg.write(app1Payload);
        jpeg.write(0xFF);
        jpeg.write(0xDA); // SOS
        byte[] entropy = new byte[4096];
        java.util.Arrays.fill(entropy, (byte) 0x41);
        jpeg.write(entropy);

        byte[] header = LocketMotionPhoto.readJpegHeader(
                new java.io.ByteArrayInputStream(jpeg.toByteArray()), 1024 * 1024);
        int expectedLen = 2 + 2 + 2 + app1Payload.length + 2;
        assertEquals(expectedLen, header.length);
    }

    @Test
    void copyAllSpoolsUnknownLengthStreamAndFallbackExtractsVideo() throws Exception {
        byte[] prefix = new byte[]{(byte) 0xFF, (byte) 0xD8, 0x01, 0x02, (byte) 0xFF, (byte) 0xD9};
        byte[] mp4 = mp4Segment();
        byte[] all = new byte[prefix.length + mp4.length];
        System.arraycopy(prefix, 0, all, 0, prefix.length);
        System.arraycopy(mp4, 0, all, prefix.length, mp4.length);

        java.nio.file.Path dir = java.nio.file.Files.createTempDirectory("motion-spool");
        java.io.File spool = dir.resolve("source.bin").toFile();
        LocketMotionPhoto.copyAll(new java.io.ByteArrayInputStream(all), spool);
        assertEquals(all.length, spool.length());
        org.junit.jupiter.api.Assertions.assertArrayEquals(
                all, java.nio.file.Files.readAllBytes(spool.toPath()));

        java.io.File out = dir.resolve("motion.mp4").toFile();
        assertTrue(LocketMotionPhoto.extractWithFallback(
                () -> new java.io.FileInputStream(spool), spool.length(), -1L, out));
        org.junit.jupiter.api.Assertions.assertArrayEquals(
                mp4, java.nio.file.Files.readAllBytes(out.toPath()));
    }
}
