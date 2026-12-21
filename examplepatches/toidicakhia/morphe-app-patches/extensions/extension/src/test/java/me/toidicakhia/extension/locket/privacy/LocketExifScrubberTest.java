package me.toidicakhia.extension.locket.privacy;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.nio.file.Files;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.io.ByteArrayOutputStream;

class LocketExifScrubberTest {
    @TempDir
    Path directory;

    private static byte[] bytes(int... values) {
        byte[] result = new byte[values.length];
        for (int i = 0; i < values.length; i++) result[i] = (byte) values[i];
        return result;
    }

    @Test
    void removesMetadataWithoutChangingScanBytes() throws Exception {
        Path file = directory.resolve("photo.jpg");
        byte[] scan = bytes(255, 218, 0, 2, 1, 255, 0, 2, 255, 217);
        ByteArrayOutputStream input = new ByteArrayOutputStream();
        input.write(bytes(255, 216, 255, 225, 0, 5, 1, 2, 3));
        input.write(scan);
        Files.write(file, input.toByteArray());
        assertTrue(LocketExifScrubber.scrubJpegFile(file.toFile(), 6));
        ByteArrayOutputStream expected = new ByteArrayOutputStream();
        expected.write(bytes(255, 216));
        expected.write(LocketExifScrubber.buildMinimalExifApp1(6));
        expected.write(scan);
        assertArrayEquals(expected.toByteArray(), Files.readAllBytes(file));
    }

    @Test
    void truncatedJpegDoesNotReplaceOriginal() throws Exception {
        Path file = directory.resolve("broken.jpg");
        byte[] original = bytes(255, 216, 255, 225, 0, 5, 1, 2, 3);
        Files.write(file, original);
        assertFalse(LocketExifScrubber.scrubJpegFile(file.toFile(), 1));
        assertArrayEquals(original, Files.readAllBytes(file));
        try (var files = Files.list(directory)) {
            assertEquals(1, files.count());
        }
    }

    @Test
    void mp4LocationRemovalPreservesOffsetsAndMedia() throws Exception {
        Path file = directory.resolve("video.mp4");
        byte[] original = ByteBuffer.allocate(36)
                .putInt(24).putInt(0x6d6f6f76)
                .putInt(16).putInt(0xa978797a).putLong(12345678)
                .putInt(12).putInt(0x6d646174).putInt(0x12345678).array();
        Files.write(file, original);
        assertTrue(LocketExifScrubber.scrubMp4LocationAtoms(file.toFile()));
        byte[] expected = original.clone();
        ByteBuffer.wrap(expected).putInt(12, 0x66726565).putLong(16, 0);
        assertArrayEquals(expected, Files.readAllBytes(file));
        assertFalse(LocketExifScrubber.scrubMp4LocationAtoms(file.toFile()));
    }

    private static byte[] box(int type, byte[] payload) {
        return ByteBuffer.allocate(8 + payload.length)
                .putInt(8 + payload.length)
                .putInt(type)
                .put(payload)
                .array();
    }

    private static byte[] concat(byte[]... parts) {
        int total = 0;
        for (byte[] p : parts) total += p.length;
        byte[] out = new byte[total];
        int offset = 0;
        for (byte[] p : parts) {
            System.arraycopy(p, 0, out, offset, p.length);
            offset += p.length;
        }
        return out;
    }

    private static byte[] jpegSegment(int marker, byte[] payload) {
        int segLen = 2 + payload.length;
        byte[] out = new byte[4 + payload.length];
        out[0] = (byte) 0xFF;
        out[1] = (byte) marker;
        out[2] = (byte) ((segLen >>> 8) & 0xFF);
        out[3] = (byte) (segLen & 0xFF);
        System.arraycopy(payload, 0, out, 4, payload.length);
        return out;
    }

    @Test
    void quickTimeMetaKeysIlstZeroesLocationDataAndPreservesOtherKeys() throws Exception {
        Path file = directory.resolve("qt_gps.mov");

        byte[] key1 = box(0x6D647461, "com.apple.quicktime.make".getBytes(StandardCharsets.US_ASCII));
        byte[] key2 = box(0x6D647461, "com.apple.quicktime.location.ISO6709".getBytes(StandardCharsets.US_ASCII));
        byte[] keysPayload = concat(
                ByteBuffer.allocate(8).putInt(0).putInt(2).array(),
                key1,
                key2
        );
        byte[] keysBox = box(0x6B657973, keysPayload);

        byte[] makeValue = "Google".getBytes(StandardCharsets.US_ASCII);
        byte[] makeDataBox = box(0x64617461, concat(ByteBuffer.allocate(8).putInt(1).putInt(0).array(), makeValue));
        byte[] ilstItem1 = box(1, makeDataBox);

        byte[] gpsValue = "+37.7749-122.4194/".getBytes(StandardCharsets.US_ASCII);
        byte[] gpsDataBox = box(0x64617461, concat(ByteBuffer.allocate(8).putInt(1).putInt(0).array(), gpsValue));
        byte[] ilstItem2 = box(2, gpsDataBox);

        byte[] ilstBox = box(0x696C7374, concat(ilstItem1, ilstItem2));
        byte[] metaBox = box(0x6D657461, concat(new byte[4], keysBox, ilstBox));
        byte[] moovBox = box(0x6D6F6F76, metaBox);
        byte[] mdatBox = box(0x6D646174, new byte[]{0x11, 0x22, 0x33, 0x44});

        byte[] original = concat(moovBox, mdatBox);
        Files.write(file, original);

        assertTrue(LocketExifScrubber.scrubMp4LocationAtoms(file.toFile()));
        byte[] scrubbed = Files.readAllBytes(file);
        assertEquals(original.length, scrubbed.length);

        byte[] expectedGpsDataBox = box(0x64617461, concat(
                ByteBuffer.allocate(8).putInt(1).putInt(0).array(),
                new byte[gpsValue.length]
        ));
        byte[] expected = concat(
                box(0x6D6F6F76, box(0x6D657461, concat(
                        new byte[4],
                        keysBox,
                        box(0x696C7374, concat(ilstItem1, box(2, expectedGpsDataBox)))
                ))),
                mdatBox
        );
        assertArrayEquals(expected, scrubbed);
    }

    @Test
    void lociBoxIsZeroedAndRenamedToFree() throws Exception {
        Path file = directory.resolve("loci.mp4");
        byte[] lociPayload = "37.7749N 122.4194W".getBytes(StandardCharsets.US_ASCII);
        byte[] lociBox = box(0x6C6F6369, lociPayload);
        byte[] udtaBox = box(0x75647461, lociBox);
        byte[] moovBox = box(0x6D6F6F76, udtaBox);
        byte[] mdatBox = box(0x6D646174, new byte[]{0x55, 0x66, 0x77, (byte) 0x88});

        byte[] original = concat(moovBox, mdatBox);
        Files.write(file, original);

        assertTrue(LocketExifScrubber.scrubMp4LocationAtoms(file.toFile()));
        byte[] scrubbed = Files.readAllBytes(file);
        byte[] expected = concat(
                box(0x6D6F6F76, box(0x75647461, box(0x66726565, new byte[lociPayload.length]))),
                mdatBox
        );
        assertArrayEquals(expected, scrubbed);
        assertFalse(LocketExifScrubber.scrubMp4LocationAtoms(file.toFile()));
    }

    @Test
    void extendedSize64BitMp4BoxIsHandledCorrectly() throws Exception {
        Path file = directory.resolve("ext64.mp4");
        byte[] coordsPayload = "+37.7749-122.4194/".getBytes(StandardCharsets.US_ASCII);
        byte[] extCxyzBox = ByteBuffer.allocate(16 + coordsPayload.length)
                .putInt(1)
                .putInt(0xA978797A)
                .putLong(16L + coordsPayload.length)
                .put(coordsPayload)
                .array();
        byte[] extMoovBox = ByteBuffer.allocate(16 + extCxyzBox.length)
                .putInt(1)
                .putInt(0x6D6F6F76)
                .putLong(16L + extCxyzBox.length)
                .put(extCxyzBox)
                .array();
        byte[] mdatBox = box(0x6D646174, new byte[]{0x01, 0x02, 0x03, 0x04});

        byte[] original = concat(extMoovBox, mdatBox);
        Files.write(file, original);

        assertTrue(LocketExifScrubber.scrubMp4LocationAtoms(file.toFile()));
        byte[] scrubbed = Files.readAllBytes(file);

        byte[] expectedExtFree = ByteBuffer.allocate(16 + coordsPayload.length)
                .putInt(1)
                .putInt(0x66726565)
                .putLong(16L + coordsPayload.length)
                .put(new byte[coordsPayload.length])
                .array();
        byte[] expectedExtMoov = ByteBuffer.allocate(16 + expectedExtFree.length)
                .putInt(1)
                .putInt(0x6D6F6F76)
                .putLong(16L + expectedExtFree.length)
                .put(expectedExtFree)
                .array();
        byte[] expected = concat(expectedExtMoov, mdatBox);
        assertArrayEquals(expected, scrubbed);
        assertFalse(LocketExifScrubber.scrubMp4LocationAtoms(file.toFile()));
    }

    @Test
    void jpegPreservesIccProfileAndAdobeApp14WhileStrippingApp1AndCom() throws Exception {
        Path file = directory.resolve("icc_adobe.jpg");
        byte[] soi = bytes(0xFF, 0xD8);
        byte[] app1Gps = jpegSegment(0xE1, "Exif\0\0GPS_LAT_LON".getBytes(StandardCharsets.US_ASCII));
        byte[] app2Icc = jpegSegment(0xE2, concat("ICC_PROFILE\0".getBytes(StandardCharsets.US_ASCII), new byte[]{1, 1, 9, 8}));
        byte[] app14Adobe = jpegSegment(0xEE, concat("Adobe".getBytes(StandardCharsets.US_ASCII), new byte[]{0, 100, 0, 0, 0, 0, 1}));
        byte[] comSeg = jpegSegment(0xFE, "secret camera comment".getBytes(StandardCharsets.US_ASCII));
        byte[] scan = bytes(0xFF, 0xDA, 0x00, 0x02, 0x12, 0x34, 0xFF, 0xD9);

        Files.write(file, concat(soi, app1Gps, app2Icc, app14Adobe, comSeg, scan));

        assertTrue(LocketExifScrubber.scrubJpegFile(file.toFile(), 1));
        byte[] expected = concat(soi, app2Icc, app14Adobe, scan);
        assertArrayEquals(expected, Files.readAllBytes(file));
    }

    @Test
    void motionPhotoAppendedMp4GpsAtomsAreStrippedAfterJpegEoi() throws Exception {
        Path file = directory.resolve("motion_photo.jpg");
        byte[] soi = bytes(0xFF, 0xD8);
        byte[] app0 = jpegSegment(0xE0, "JFIF\0\1\1\0\0\1\0\1\0\0".getBytes(StandardCharsets.US_ASCII));
        byte[] scan = bytes(0xFF, 0xDA, 0x00, 0x02, 0x11, 0xFF, 0x00, 0x22, 0xFF, 0xFF, 0xD9);
        byte[] cxyzBox = box(0xA978797A, "+37.7749-122.4194/".getBytes(StandardCharsets.US_ASCII));
        byte[] lociBox = box(0x6C6F6369, "37.7749N 122.4194W".getBytes(StandardCharsets.US_ASCII));
        byte[] mp4Tail = concat(box(0x66747970, "mp42\0\0\0\0".getBytes(StandardCharsets.US_ASCII)),
                box(0x6D6F6F76, concat(cxyzBox, lociBox)));

        Files.write(file, concat(soi, app0, scan, mp4Tail));

        assertTrue(LocketExifScrubber.scrubJpegFile(file.toFile(), 1));
        byte[] expected = concat(soi, app0, scan);
        byte[] actual = Files.readAllBytes(file);
        assertArrayEquals(expected, actual);
        String actualAscii = new String(actual, StandardCharsets.ISO_8859_1);
        assertFalse(actualAscii.contains("37.7749"));
        assertFalse(actualAscii.contains("loci"));
    }

    @Test
    void replaceViaBackupReplacesFileAndPreservesOriginalOnFailure() throws Exception {
        Path original = directory.resolve("orig.jpg");
        Path replacement = directory.resolve("new.tmp");
        byte[] origBytes = "original-photo-bytes".getBytes(StandardCharsets.US_ASCII);
        byte[] newBytes = "scrubbed-photo-bytes".getBytes(StandardCharsets.US_ASCII);
        Files.write(original, origBytes);
        Files.write(replacement, newBytes);

        // Missing temp file must fail without deleting or altering original
        Path missingTmp = directory.resolve("does_not_exist.tmp");
        assertFalse(LocketExifScrubber.replaceViaBackup(missingTmp.toFile(), original.toFile()));
        assertTrue(Files.exists(original));
        assertArrayEquals(origBytes, Files.readAllBytes(original));

        // Valid replacement swaps contents and cleans up backup file
        assertTrue(LocketExifScrubber.replaceViaBackup(replacement.toFile(), original.toFile()));
        assertTrue(Files.exists(original));
        assertFalse(Files.exists(replacement));
        assertArrayEquals(newBytes, Files.readAllBytes(original));
        try (var files = Files.list(directory)) {
            assertEquals(1, files.count(), "No leftover backup file should remain");
        }
    }
}
