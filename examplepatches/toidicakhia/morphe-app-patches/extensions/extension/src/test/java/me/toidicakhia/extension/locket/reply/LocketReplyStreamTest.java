/*
 * Copyright (C) 2026 toidicakhia
 * This file is part of morphe-app-patches, under GPLv3 or later.
 */
package me.toidicakhia.extension.locket.reply;

import static org.junit.jupiter.api.Assertions.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

final class LocketReplyStreamTest {
    @TempDir Path temporary;

    @Test
    void boundedReadClosesAndPreservesExactPayload() throws Exception {
        class Stream extends ByteArrayInputStream {
            boolean closed;
            Stream(byte[] bytes) { super(bytes); }
            @Override public void close() throws IOException { closed = true; super.close(); }
        }
        byte[] bytes = "local-original".getBytes(StandardCharsets.UTF_8);
        Stream stream = new Stream(bytes);
        assertArrayEquals(bytes, LocketReplyImageStore.readBounded(stream));
        assertTrue(stream.closed);
    }

    @Test
    void maximumAcceptedAndNextByteRejected() throws Exception {
        byte[] bytes = new byte[] {1, 2, 3, 4};
        assertArrayEquals(bytes, LocketReplyImageStore.readBounded(new ByteArrayInputStream(bytes), 4));
        IOException error = assertThrows(IOException.class,
                () -> LocketReplyImageStore.readBounded(new ByteArrayInputStream(new byte[5]), 4));
        assertTrue(error.getMessage().contains("limit"));
    }

    @Test
    void failedBoundedCopyClosesAndNeverLeavesPartialPhoto() throws Exception {
        class Broken extends InputStream {
            boolean closed;
            int count;
            @Override public int read() { return count++; }
            @Override public int read(byte[] bytes, int start, int length) throws IOException {
                if (count > 0) throw new IOException("broken source");
                count++;
                bytes[start] = 12;
                return 1;
            }
            @Override public void close() { closed = true; }
        }
        Broken source = new Broken();
        File output = temporary.resolve("photo.image").toFile();
        assertThrows(IOException.class, () -> LocketReplyImageStore.copyBounded(source, output));
        assertTrue(source.closed);
        assertFalse(output.exists());
        assertFalse(new File(output.getPath() + ".part").exists());
    }

    @Test
    void exactAtomicCopyReplacesExistingFile() throws Exception {
        File output = temporary.resolve("original.image").toFile();
        Files.write(output.toPath(), new byte[] {99});
        byte[] original = new byte[] {(byte) 0xff, (byte) 0xd8, (byte) 0xff, 55};
        LocketReplyImageStore.copyBounded(new ByteArrayInputStream(original), output);
        assertArrayEquals(original, Files.readAllBytes(output.toPath()));
        assertFalse(new File(output.getPath() + ".part").exists());
    }

    @Test
    void imageSniffRequiresCompleteSignatures() throws Exception {
        assertEquals("image/jpeg", LocketReplyImageStore.sniffMime(new byte[] {(byte) 0xff, (byte) 0xd8, (byte) 0xff}));
        assertEquals("image/jpeg", LocketReplyImageStore.sniffMime(new byte[] {(byte) 0xff, (byte) 0xd8, (byte) 0xff, (byte) 0xdb}));
        assertEquals("image/png", LocketReplyImageStore.sniffMime(new byte[] {(byte) 137, 80, 78, 71, 13, 10, 26, 10}));
        assertEquals("image/webp", LocketReplyImageStore.sniffMime(
                "RIFFxxxxWEBP".getBytes(StandardCharsets.US_ASCII)));
        assertEquals("image/unknown", LocketReplyImageStore.sniffMime(new byte[] {(byte) 0xff, (byte) 0xd8}));
        assertEquals("image/unknown", LocketReplyImageStore.sniffMime(new byte[0]));
        assertEquals("image/unknown", LocketReplyImageStore.sniffMime(null));
        assertThrows(IOException.class, () -> LocketReplyImageStore.validateImageHeader(
                new ByteArrayInputStream(new byte[0])));
        assertThrows(IOException.class, () -> LocketReplyImageStore.validateImageHeader(
                new ByteArrayInputStream("not a JPEG".getBytes(StandardCharsets.US_ASCII))));
    }
}
