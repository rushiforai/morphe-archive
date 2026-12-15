package me.toidicakhia.extension.locket.privacy;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.nio.file.Files;
import java.nio.ByteBuffer;
import java.io.ByteArrayOutputStream;

class LocketExifScrubberTest {
    @TempDir Path directory;

    private static byte[] bytes(int... values) {
        byte[] result = new byte[values.length];
        for (int i = 0; i < values.length; i++) result[i] = (byte) values[i];
        return result;
    }

    @Test void removesMetadataWithoutChangingScanBytes() throws Exception {
        Path file = directory.resolve("photo.jpg");
        byte[] scan = bytes(255, 218, 0, 2, 1, 255, 0, 2, 255, 217);
        ByteArrayOutputStream input = new ByteArrayOutputStream();
        input.write(bytes(255, 216, 255, 225, 0, 5, 1, 2, 3));
        input.write(scan);
        Files.write(file, input.toByteArray());
        assertTrue(LocketExifScrubber.scrubJpegFile(file.toFile(), 6, null, null));
        ByteArrayOutputStream expected = new ByteArrayOutputStream();
        expected.write(bytes(255, 216));
        expected.write(LocketExifScrubber.buildMinimalExifApp1(6, null, null));
        expected.write(scan);
        assertArrayEquals(expected.toByteArray(), Files.readAllBytes(file));
    }

    @Test void truncatedJpegDoesNotReplaceOriginal() throws Exception {
        Path file = directory.resolve("broken.jpg");
        byte[] original = bytes(255, 216, 255, 225, 0, 5, 1, 2, 3);
        Files.write(file, original);
        assertFalse(LocketExifScrubber.scrubJpegFile(file.toFile(), 1, null, null));
        assertArrayEquals(original, Files.readAllBytes(file));
        try (var files = Files.list(directory)) { assertEquals(1, files.count()); }
    }

    @Test void mp4LocationRemovalPreservesOffsetsAndMedia() throws Exception {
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
}
