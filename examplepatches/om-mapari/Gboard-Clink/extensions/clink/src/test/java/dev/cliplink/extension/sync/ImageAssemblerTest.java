package dev.cliplink.extension.sync;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Base64;
import org.junit.Test;

public final class ImageAssemblerTest {
    private static final String ID = "clip-1";

    /** A PNG header padded with a repeating pattern up to {@code total} bytes. */
    private static byte[] pngOfSize(int width, int height, int total) {
        byte[] bytes = TestImages.padTo(TestImages.png(width, height), total);
        for (int i = 33; i < total; i++) {
            bytes[i] = (byte) (i * 31 + 7);
        }
        return bytes;
    }

    private static ImageSender.Prepared prepare(byte[] image, String id) throws Exception {
        return ImageSender.prepare(image, id, TestImages.DEVICE_A, 1767000000000L);
    }

    /** Sends all chunks. Returns the result of the last call. */
    private static ImageAssembler.Result sendAll(ImageAssembler assembler, ImageSender.Prepared p) {
        ImageAssembler.Result result = assembler.begin(p.meta);
        assertEquals(ImageAssembler.Result.Kind.IN_PROGRESS, result.kind);
        for (int i = 0; i < p.meta.chunks; i++) {
            result = assembler.chunk(p.meta.id, i, p.chunk(i));
            if (i < p.meta.chunks - 1) {
                assertEquals("chunk " + i, ImageAssembler.Result.Kind.IN_PROGRESS, result.kind);
                assertTrue(assembler.bufferCapacity() <= p.meta.size);
            }
        }
        return result;
    }

    private static ImageMeta metaWith(ImageMeta m, String hash, String mime, long size, int width,
            int height, int chunks) {
        return new ImageMeta(m.id, m.origin, hash, m.ts, mime, size, width, height, chunks);
    }

    private static void assertFailed(ImageAssembler.Result r, ImageAssembler.Failure expected) {
        assertTrue("expected failure " + expected + " but got " + r.kind, r.isFailed());
        assertEquals(expected, r.failure);
    }

    // ---- happy path and round trips ----

    @Test
    public void roundTripForManySizes() throws Exception {
        int[] sizes = {33, 1000, 196608, 196609, 2 * 196608, 5 * 1024 * 1024 + 123};
        for (int size : sizes) {
            byte[] image = pngOfSize(100, 100, size);
            ImageSender.Prepared prepared = prepare(image, "clip-" + size);
            assertEquals(ChunkSplitter.chunkCount(size), prepared.meta.chunks);
            ImageAssembler assembler = new ImageAssembler();
            ImageAssembler.Result result = sendAll(assembler, prepared);
            assertTrue("size " + size, result.isComplete());
            assertArrayEquals(image, result.bytes);
            assertEquals(prepared.meta.hash, result.meta.hash);
            assertFalse(assembler.isActive());
        }
    }

    @Test
    public void roundTripOfTheLargestImage() throws Exception {
        byte[] image = pngOfSize(4096, 4096, ImageLimits.MAX_IMAGE_BYTES);
        ImageSender.Prepared prepared = prepare(image, "big");
        assertEquals(86, prepared.meta.chunks); // 16 MiB needs 86 chunks of 192 KiB.
        ImageAssembler.Result result = sendAll(new ImageAssembler(), prepared);
        assertTrue(result.isComplete());
        assertArrayEquals(image, result.bytes);
    }

    @Test
    public void splitterRoundTripForRawSizes() {
        int[] sizes = {1, 196608, 196609, 5 * 1024 * 1024};
        for (int size : sizes) {
            byte[] data = new byte[size];
            for (int i = 0; i < size; i++) {
                data[i] = (byte) (i * 7 + 3);
            }
            int count = ChunkSplitter.chunkCount(size);
            byte[] joined = new byte[size];
            int at = 0;
            for (int i = 0; i < count; i++) {
                String text = ChunkSplitter.chunkB64u(data, i);
                assertTrue(text.length() <= ImageLimits.MAX_CHUNK_CHARS);
                assertFalse(text.contains("=") || text.contains("+") || text.contains("/"));
                byte[] part = Base64.getUrlDecoder().decode(text);
                assertTrue(part.length <= ImageLimits.MAX_CHUNK_BYTES);
                System.arraycopy(part, 0, joined, at, part.length);
                at += part.length;
            }
            assertEquals(size, at);
            assertArrayEquals(data, joined);
        }
        assertEquals(0, ChunkSplitter.chunkCount(0));
        assertEquals(1, ChunkSplitter.chunkCount(1));
        assertEquals(1, ChunkSplitter.chunkCount(196608));
        assertEquals(2, ChunkSplitter.chunkCount(196609));
        assertEquals(86, ChunkSplitter.chunkCount(16L * 1024 * 1024));
    }

    @Test
    public void senderRejectsBadInput() throws Exception {
        try {
            ImageSender.prepare(new byte[1], "id", TestImages.DEVICE_A, 0L);
            org.junit.Assert.fail("A one-byte image has no valid header");
        } catch (ImageSender.RejectedException expected) {
            // Expected.
        }
        try {
            ImageSender.prepare(new byte[0], "id", TestImages.DEVICE_A, 0L);
            org.junit.Assert.fail("Empty image");
        } catch (ImageSender.RejectedException expected) {
            // Expected.
        }
        try {
            ImageSender.prepare(pngOfSize(10, 10, ImageLimits.MAX_IMAGE_BYTES + 1), "id",
                    TestImages.DEVICE_A, 0L);
            org.junit.Assert.fail("Image above 16 MiB");
        } catch (ImageSender.RejectedException expected) {
            // Expected.
        }
        try {
            ImageSender.prepare(pngOfSize(10, 10, 100), "", TestImages.DEVICE_A, 0L);
            org.junit.Assert.fail("Bad id");
        } catch (ImageSender.RejectedException expected) {
            // Expected.
        }
    }

    // ---- rejections in begin() ----

    @Test
    public void rejectsBadMeta() throws Exception {
        ImageMeta m = prepare(pngOfSize(10, 10, 100), ID).meta;
        ImageAssembler a = new ImageAssembler();

        assertFailed(a.begin(metaWith(m, m.hash, "image/bmp", 100, 10, 10, 1)),
                ImageAssembler.Failure.UNSUPPORTED);
        assertFailed(a.begin(metaWith(m, m.hash, "image/png", 0, 10, 10, 1)),
                ImageAssembler.Failure.BAD_REQUEST);
        assertFailed(a.begin(metaWith(m, m.hash, "image/png", ImageLimits.MAX_IMAGE_BYTES + 1L, 10, 10, 86)),
                ImageAssembler.Failure.TOO_LARGE);
        assertFailed(a.begin(metaWith(m, m.hash, "image/png", 100, 0, 10, 1)),
                ImageAssembler.Failure.BAD_REQUEST);
        assertFailed(a.begin(metaWith(m, m.hash, "image/png", 100, 16385, 10, 1)),
                ImageAssembler.Failure.TOO_LARGE);
        assertFailed(a.begin(metaWith(m, m.hash, "image/png", 100, 10000, 10000, 1)),
                ImageAssembler.Failure.TOO_LARGE);
        assertFailed(a.begin(metaWith(m, m.hash, "image/png", 100, 10, 10, 0)),
                ImageAssembler.Failure.BAD_REQUEST);
        assertFailed(a.begin(metaWith(m, m.hash, "image/png", 100, 10, 10, 257)),
                ImageAssembler.Failure.BAD_REQUEST);
        // Too few chunks for the size: 5 MiB cannot fit in 2 chunks of 192 KiB.
        assertFailed(a.begin(metaWith(m, m.hash, "image/png", 5 * 1024 * 1024, 10, 10, 2)),
                ImageAssembler.Failure.BAD_REQUEST);
        // More chunks than bytes.
        assertFailed(a.begin(metaWith(m, m.hash, "image/png", 5, 10, 10, 6)),
                ImageAssembler.Failure.BAD_REQUEST);
        assertFailed(a.begin(metaWith(m, m.hash.toUpperCase(), "image/png", 100, 10, 10, 1)),
                ImageAssembler.Failure.BAD_REQUEST);
        assertFailed(a.begin(metaWith(m, "abc", "image/png", 100, 10, 10, 1)),
                ImageAssembler.Failure.BAD_REQUEST);
        assertFailed(a.begin(new ImageMeta("", m.origin, m.hash, 0, "image/png", 100, 10, 10, 1)),
                ImageAssembler.Failure.BAD_REQUEST);
        assertFailed(a.begin(new ImageMeta(ID, "short", m.hash, 0, "image/png", 100, 10, 10, 1)),
                ImageAssembler.Failure.BAD_REQUEST);
        assertFailed(a.begin(null), ImageAssembler.Failure.BAD_REQUEST);
        assertFalse(a.isActive());
        assertEquals(0, a.bufferCapacity());
    }

    // ---- rejections in chunk() ----

    @Test
    public void rejectsAGap() throws Exception {
        ImageSender.Prepared p = prepare(pngOfSize(50, 50, 600_000), ID);
        ImageAssembler a = new ImageAssembler();
        a.begin(p.meta);
        assertEquals(ImageAssembler.Result.Kind.IN_PROGRESS, a.chunk(ID, 0, p.chunk(0)).kind);
        assertFailed(a.chunk(ID, 2, p.chunk(2)), ImageAssembler.Failure.BAD_REQUEST);
        assertFalse("A failure drops the transfer", a.isActive());
        assertEquals(0, a.bufferCapacity());
    }

    @Test
    public void rejectsARepeat() throws Exception {
        ImageSender.Prepared p = prepare(pngOfSize(50, 50, 600_000), ID);
        ImageAssembler a = new ImageAssembler();
        a.begin(p.meta);
        a.chunk(ID, 0, p.chunk(0));
        assertFailed(a.chunk(ID, 0, p.chunk(0)), ImageAssembler.Failure.BAD_REQUEST);
    }

    @Test
    public void rejectsAWrongIdAndAChunkWithoutTransfer() throws Exception {
        ImageSender.Prepared p = prepare(pngOfSize(50, 50, 600_000), ID);
        ImageAssembler a = new ImageAssembler();
        assertFailed(a.chunk(ID, 0, p.chunk(0)), ImageAssembler.Failure.BAD_REQUEST); // no begin
        a.begin(p.meta);
        assertFailed(a.chunk("other", 0, p.chunk(0)), ImageAssembler.Failure.BAD_REQUEST);
        assertFalse(a.isActive());
    }

    @Test
    public void rejectsAChunkAfterTheEnd() throws Exception {
        ImageSender.Prepared p = prepare(pngOfSize(50, 50, 1000), ID);
        ImageAssembler a = new ImageAssembler();
        assertTrue(sendAll(a, p).isComplete());
        assertFailed(a.chunk(ID, 1, p.chunk(0)), ImageAssembler.Failure.BAD_REQUEST);
    }

    @Test
    public void rejectsBadChunkText() throws Exception {
        ImageSender.Prepared p = prepare(pngOfSize(50, 50, 1000), ID);
        ImageAssembler a = new ImageAssembler();

        a.begin(p.meta);
        assertFailed(a.chunk(ID, 0, ""), ImageAssembler.Failure.BAD_REQUEST);
        a.begin(p.meta);
        assertFailed(a.chunk(ID, 0, null), ImageAssembler.Failure.BAD_REQUEST);
        a.begin(p.meta);
        assertFailed(a.chunk(ID, 0, "not base64 !!!"), ImageAssembler.Failure.BAD_REQUEST);
        a.begin(p.meta);
        assertFailed(a.chunk(ID, 0, "AAAA+/=="), ImageAssembler.Failure.BAD_REQUEST); // standard alphabet
        a.begin(p.meta);
        StringBuilder huge = new StringBuilder();
        for (int i = 0; i < ImageLimits.MAX_CHUNK_CHARS + 1; i++) {
            huge.append('A');
        }
        assertFailed(a.chunk(ID, 0, huge.toString()), ImageAssembler.Failure.BAD_REQUEST);
    }

    @Test
    public void rejectsMoreBytesThanTheDeclaredSizeBeforeCopying() throws Exception {
        byte[] image = pngOfSize(50, 50, 1000);
        ImageSender.Prepared p = prepare(image, ID);
        ImageMeta lie = metaWith(p.meta, p.meta.hash, "image/png", 600, 50, 50, 1);
        ImageAssembler a = new ImageAssembler();
        a.begin(lie);
        assertTrue(a.bufferCapacity() <= 600);
        assertFailed(a.chunk(ID, 0, p.chunk(0)), ImageAssembler.Failure.BAD_REQUEST);
        assertEquals(0, a.bufferCapacity());
    }

    @Test
    public void rejectsAWrongTotalSizeAtTheEnd() throws Exception {
        byte[] image = pngOfSize(50, 50, 1000);
        ImageSender.Prepared p = prepare(image, ID);
        ImageMeta lie = metaWith(p.meta, p.meta.hash, "image/png", 1200, 50, 50, 1);
        ImageAssembler a = new ImageAssembler();
        a.begin(lie);
        assertFailed(a.chunk(ID, 0, p.chunk(0)), ImageAssembler.Failure.BAD_REQUEST);
    }

    @Test
    public void rejectsABadHash() throws Exception {
        byte[] image = pngOfSize(50, 50, 400_000);
        ImageSender.Prepared p = prepare(image, ID);
        String wrong = Hashes.sha256Hex(new byte[] {9});
        ImageAssembler a = new ImageAssembler();
        a.begin(metaWith(p.meta, wrong, "image/png", p.meta.size, 50, 50, p.meta.chunks));
        ImageAssembler.Result r = null;
        for (int i = 0; i < p.meta.chunks; i++) {
            r = a.chunk(ID, i, p.chunk(i));
        }
        assertFailed(r, ImageAssembler.Failure.BAD_HASH);
        assertNull(r.bytes);
    }

    @Test
    public void rejectsABadHashEvenWhenOnlyOneByteChanged() throws Exception {
        byte[] image = pngOfSize(50, 50, 400_000);
        ImageSender.Prepared p = prepare(image, ID);
        byte[] changed = image.clone();
        changed[300_000] ^= 1;
        ImageSender.Prepared other = prepare(changed, ID);
        ImageAssembler a = new ImageAssembler();
        a.begin(p.meta);
        ImageAssembler.Result r = null;
        for (int i = 0; i < other.meta.chunks; i++) {
            r = a.chunk(ID, i, other.chunk(i));
        }
        assertFailed(r, ImageAssembler.Failure.BAD_HASH);
    }

    @Test
    public void rejectsADeclaredSizeThatDiffersFromTheHeader() throws Exception {
        byte[] image = pngOfSize(50, 50, 1000);
        ImageSender.Prepared p = prepare(image, ID);

        ImageAssembler a = new ImageAssembler();
        a.begin(metaWith(p.meta, p.meta.hash, "image/png", 1000, 51, 50, 1));
        assertFailed(a.chunk(ID, 0, p.chunk(0)), ImageAssembler.Failure.BAD_REQUEST);

        a.begin(metaWith(p.meta, p.meta.hash, "image/png", 1000, 50, 49, 1));
        assertFailed(a.chunk(ID, 0, p.chunk(0)), ImageAssembler.Failure.BAD_REQUEST);
    }

    @Test
    public void rejectsADeclaredMimeThatDiffersFromTheHeader() throws Exception {
        byte[] image = pngOfSize(50, 50, 1000);
        ImageSender.Prepared p = prepare(image, ID);
        ImageAssembler a = new ImageAssembler();
        a.begin(metaWith(p.meta, p.meta.hash, "image/jpeg", 1000, 50, 50, 1));
        assertFailed(a.chunk(ID, 0, p.chunk(0)), ImageAssembler.Failure.BAD_REQUEST);
    }

    @Test
    public void rejectsBytesThatAreNotAnImage() throws Exception {
        byte[] junk = new byte[500];
        for (int i = 0; i < junk.length; i++) {
            junk[i] = (byte) i;
        }
        String hash = Hashes.sha256Hex(junk);
        ImageMeta meta = new ImageMeta(ID, TestImages.DEVICE_A, hash, 1L, "image/png", 500, 10, 10, 1);
        ImageAssembler a = new ImageAssembler();
        a.begin(meta);
        String text = Base64.getUrlEncoder().withoutPadding().encodeToString(junk);
        assertFailed(a.chunk(ID, 0, text), ImageAssembler.Failure.UNSUPPORTED);
    }

    // ---- one transfer at a time, memory ----

    @Test
    public void aNewMetaDropsTheOldTransfer() throws Exception {
        ImageSender.Prepared first = prepare(pngOfSize(50, 50, 600_000), "first");
        ImageSender.Prepared second = prepare(pngOfSize(60, 60, 2000), "second");
        ImageAssembler a = new ImageAssembler();
        a.begin(first.meta);
        a.chunk("first", 0, first.chunk(0));
        assertTrue(a.bufferCapacity() > 0);

        assertEquals(ImageAssembler.Result.Kind.IN_PROGRESS, a.begin(second.meta).kind);
        assertTrue(a.isActive());
        // The first transfer is gone.
        assertFailed(a.chunk("first", 1, first.chunk(1)), ImageAssembler.Failure.BAD_REQUEST);

        a.begin(second.meta);
        ImageAssembler.Result done = a.chunk("second", 0, second.chunk(0));
        assertTrue(done.isComplete());
        assertEquals("second", done.meta.id);
    }

    @Test
    public void aBadNewMetaStillDropsTheOldTransfer() throws Exception {
        ImageSender.Prepared first = prepare(pngOfSize(50, 50, 600_000), "first");
        ImageAssembler a = new ImageAssembler();
        a.begin(first.meta);
        a.chunk("first", 0, first.chunk(0));
        assertFailed(a.begin(null), ImageAssembler.Failure.BAD_REQUEST);
        assertFalse(a.isActive());
        assertEquals(0, a.bufferCapacity());
    }

    @Test
    public void resetDropsTheTransfer() throws Exception {
        ImageSender.Prepared p = prepare(pngOfSize(50, 50, 600_000), ID);
        ImageAssembler a = new ImageAssembler();
        a.begin(p.meta);
        a.chunk(ID, 0, p.chunk(0));
        a.reset();
        assertFalse(a.isActive());
        assertEquals(0, a.bufferCapacity());
    }

    @Test
    public void memoryNeverExceedsTheDeclaredSize() throws Exception {
        int[] sizes = {33, 100, 196608, 196609, 700_000, 3 * 1024 * 1024 + 5};
        for (int size : sizes) {
            ImageSender.Prepared p = prepare(pngOfSize(80, 80, size), "m" + size);
            ImageAssembler a = new ImageAssembler();
            a.begin(p.meta);
            assertTrue("after begin, size " + size, a.bufferCapacity() <= size);
            for (int i = 0; i < p.meta.chunks - 1; i++) {
                a.chunk(p.meta.id, i, p.chunk(i));
                assertTrue("size " + size + " chunk " + i, a.bufferCapacity() <= size);
            }
        }
    }
}
