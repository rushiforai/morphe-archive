/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.misc;

import static app.morphe.extension.hushthreads.misc.JpegBytes.APP0;
import static app.morphe.extension.hushthreads.misc.JpegBytes.APP1;
import static app.morphe.extension.hushthreads.misc.JpegBytes.APP13;
import static app.morphe.extension.hushthreads.misc.JpegBytes.APP14;
import static app.morphe.extension.hushthreads.misc.JpegBytes.APP2;
import static app.morphe.extension.hushthreads.misc.JpegBytes.COM;
import static app.morphe.extension.hushthreads.misc.JpegBytes.jpeg;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;

/** What the scrubber keeps of a JPEG and what it leaves out, on files laid out byte by byte. */
public class JpegScrubberTest {
    private byte[] written;

    private JpegScrubber.Result scrub(byte[] file) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JpegScrubber.Result result = JpegScrubber.scrub(new ByteArrayInputStream(file), out);
        written = out.toByteArray();
        return result;
    }

    /**
     * Location, camera, XMP, Photoshop's block, a comment, the multi-picture index, a thumbnail and
     * a second picture after the end all go. The JFIF header, the color profile, Adobe's segment,
     * an orientation-only Exif and the whole picture, both scans byte for byte, stay.
     */
    @Test
    public void aPhonePhotoLosesItsMetadataAndKeepsItsPicture() throws IOException {
        for (boolean little : new boolean[]{true, false}) {
            byte[] photo = jpeg().segment(APP0, JpegBytes.jfif()).segment(APP0, JpegBytes.jfxx())
                    .segment(APP1, JpegBytes.exif(little, 6, true, true)).segment(APP1, JpegBytes.xmp())
                    .segment(APP2, JpegBytes.icc()).segment(APP13, JpegBytes.iptc())
                    .segment(COM, JpegBytes.comment()).segment(APP2, JpegBytes.mpf())
                    .segment(APP14, JpegBytes.adobe()).picture().raw(JpegBytes.trailer()).bytes();
            byte[] clean = jpeg().segment(APP0, JpegBytes.jfif()).segment(APP1, JpegBytes.exif(little, 6, false, false))
                    .segment(APP2, JpegBytes.icc()).segment(APP14, JpegBytes.adobe()).picture().bytes();

            assertEquals(JpegScrubber.Result.STRIPPED, scrub(photo));
            assertArrayEquals(little ? "little-endian Exif" : "big-endian Exif", clean, written);
        }
    }

    @Test
    public void theTestPhotoWithGpsComesOutWithOnlyItsOrientation() throws IOException {
        assertEquals(JpegScrubber.Result.STRIPPED, scrub(JpegBytes.withGpsExif()));
        assertArrayEquals(jpeg().segment(APP0, JpegBytes.jfif()).segment(APP1, JpegBytes.exif(true, 6, false, false))
                .picture().bytes(), written);
    }

    @Test
    public void xmpAloneIsTakenOut() throws IOException {
        assertEquals(JpegScrubber.Result.STRIPPED, scrub(jpeg().segment(APP1, JpegBytes.xmp()).picture().bytes()));
        assertArrayEquals(jpeg().picture().bytes(), written);
    }

    /** Without an orientation there's nothing in Exif worth keeping, so no Exif segment is written. */
    @Test
    public void exifWithoutAnOrientationGoesWhole() throws IOException {
        byte[] photo = jpeg().segment(APP0, JpegBytes.jfif()).segment(APP1, JpegBytes.exif(true, 0, true, true))
                .picture().bytes();
        assertEquals(JpegScrubber.Result.STRIPPED, scrub(photo));
        assertArrayEquals(jpeg().segment(APP0, JpegBytes.jfif()).picture().bytes(), written);
    }

    @Test
    public void aSecondExifSegmentGoesWhole() throws IOException {
        byte[] photo = jpeg().segment(APP1, JpegBytes.exif(false, 3, false, false))
                .segment(APP1, JpegBytes.exif(false, 8, false, false)).picture().bytes();
        assertEquals(JpegScrubber.Result.STRIPPED, scrub(photo));
        assertArrayEquals(jpeg().segment(APP1, JpegBytes.exif(false, 3, false, false)).picture().bytes(), written);
    }

    /** A photo with only its orientation has nothing to take out, and the copy is the same file. */
    @Test
    public void anOrientationOnlyPhotoHasNothingToStrip() throws IOException {
        for (boolean little : new boolean[]{true, false}) {
            byte[] photo = jpeg().segment(APP0, JpegBytes.jfif()).segment(APP1, JpegBytes.exif(little, 6, false, false))
                    .segment(APP2, JpegBytes.icc()).picture().bytes();
            assertEquals(JpegScrubber.Result.NOTHING_TO_STRIP, scrub(photo));
            assertArrayEquals(photo, written);
        }
        byte[] bare = jpeg().picture().bytes();
        assertEquals(JpegScrubber.Result.NOTHING_TO_STRIP, scrub(bare));
        assertArrayEquals(bare, written);
    }

    @Test
    public void theOrientationKeepsItsValueAndByteOrder() {
        for (int orientation = 1; orientation <= 8; orientation++) {
            assertArrayEquals(JpegBytes.exif(true, orientation, false, false),
                    JpegScrubber.orientationOnly(JpegBytes.exif(true, orientation, true, true)));
            assertArrayEquals(JpegBytes.exif(false, orientation, false, false),
                    JpegScrubber.orientationOnly(JpegBytes.exif(false, orientation, true, true)));
        }
        assertNull(JpegScrubber.orientationOnly(JpegBytes.exif(true, 9, true, false)));
        assertNull(JpegScrubber.orientationOnly(JpegBytes.exif(true, 0, true, true)));
        assertNull(JpegScrubber.orientationOnly(JpegBytes.ascii("Exif\0\0XX")));
    }

    /** A file that stops inside its headers can't be copied whole, so nothing written is used. */
    @Test
    public void aPhotoCutShortInItsHeadersIsUnreadable() throws IOException {
        byte[] photo = JpegBytes.withGpsExif();
        for (int length : new int[]{2, 3, 5, 30, 120}) {
            assertEquals("cut at " + length, JpegScrubber.Result.UNREADABLE, scrub(Arrays.copyOf(photo, length)));
        }
        assertEquals("a segment shorter than its length field", JpegScrubber.Result.UNREADABLE,
                scrub(jpeg().raw(0xFF, APP1, 0, 1).picture().bytes()));
        assertEquals("the end before any picture", JpegScrubber.Result.UNREADABLE,
                scrub(jpeg().segment(APP0, JpegBytes.jfif()).raw(0xFF, 0xD9).bytes()));
        assertEquals("a second start", JpegScrubber.Result.UNREADABLE,
                scrub(jpeg().raw(0xFF, 0xD8).picture().bytes()));
        assertEquals("no marker after a segment", JpegScrubber.Result.UNREADABLE,
                scrub(jpeg().segment(APP0, JpegBytes.jfif()).raw(0x12, 0x34).picture().bytes()));
    }

    /**
     * A file that stops inside the compressed picture ends where the original does. Its metadata
     * was all ahead of it, so the copy still goes without it.
     */
    @Test
    public void aPhotoCutShortInItsPictureStillLosesItsMetadata() throws IOException {
        byte[] photo = JpegBytes.withGpsExif();
        byte[] clean = jpeg().segment(APP0, JpegBytes.jfif()).segment(APP1, JpegBytes.exif(true, 6, false, false))
                .picture().bytes();
        for (int cut : new int[]{3, 4}) {
            assertEquals(JpegScrubber.Result.STRIPPED, scrub(Arrays.copyOf(photo, photo.length - cut)));
            assertArrayEquals("cut " + cut, Arrays.copyOf(clean, clean.length - cut), written);
        }
    }

    @Test
    public void anythingButAJpegIsLeftAlone() throws IOException {
        byte[][] others = {
                new byte[0],
                new byte[]{(byte) 0xFF},
                new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A},
                JpegBytes.join(new byte[]{0, 0, 0, 0x18}, JpegBytes.ascii("ftypmp42")),
                new byte[]{(byte) 0xFF, (byte) 0xD9},
        };
        for (byte[] other : others) {
            assertEquals(JpegScrubber.Result.NOT_JPEG, scrub(other));
            assertEquals("nothing written", 0, written.length);
        }
    }

    /**
     * The scan is copied a chunk at a time, so a 0xFF can be the last byte of one chunk and what it
     * means the first of the next: a stuffed byte, a restart marker, fill bytes, or the marker the
     * scan ends at. Each comes through as it would a byte at a time, and so does the segment after it.
     */
    @Test
    public void aMarkerSplitAcrossTheScanChunksComesThrough() throws IOException {
        int edge = JpegScrubber.SCAN_CHUNK - 1;
        // After the 0xFF at the chunk's last byte, and what the copy writes for it.
        int[][] across = {{0x00}, {0xD3}, {0xFF, 0x00}, {0xFF, 0xFF, 0xD5}};
        int[][] copied = {{0xFF, 0x00}, {0xFF, 0xD3}, {0xFF, 0x00}, {0xFF, 0xD5}};
        for (int i = 0; i < across.length; i++) {
            byte[] photo = scan(jpeg().segment(APP1, JpegBytes.xmp()), edge).raw(0xFF).raw(across[i])
                    .raw(0x22, 0xFF, 0x00, 0x33).raw(0xFF, 0xD9).bytes();
            byte[] clean = scan(jpeg(), edge).raw(copied[i]).raw(0x22, 0xFF, 0x00, 0x33).raw(0xFF, 0xD9).bytes();
            assertEquals(JpegScrubber.Result.STRIPPED, scrub(photo));
            assertArrayEquals("case " + i, clean, written);
        }

        // The scan's end marker as the next chunk's first byte, with a table and a second scan after it.
        byte[] huffman = new byte[18];
        huffman[2] = 1;
        byte[] twoScans = scan(scan(jpeg().segment(APP1, JpegBytes.xmp()), edge).raw(0xFF).segment(0xC4, huffman), 3)
                .raw(0xFF, 0xD9).bytes();
        // segment() writes its own 0xFF, so the first scan ends 0xFF 0xFF 0xC4: a fill byte, dropped.
        byte[] twoClean = scan(scan(jpeg(), edge).segment(0xC4, huffman), 3).raw(0xFF, 0xD9).bytes();
        assertEquals(JpegScrubber.Result.STRIPPED, scrub(twoScans));
        assertArrayEquals(twoClean, written);

        // A file that ends on that 0xFF keeps it, as one that ends inside a scan always has.
        byte[] cut = scan(jpeg().segment(APP1, JpegBytes.xmp()), edge).raw(0xFF).bytes();
        assertEquals(JpegScrubber.Result.STRIPPED, scrub(cut));
        assertArrayEquals(scan(jpeg(), edge).raw(0xFF).bytes(), written);
    }

    /** A scan several chunks long, stuffed bytes and restart markers all through it, comes through byte for byte. */
    @Test
    public void aLongScanIsCopiedWhole() throws IOException {
        java.io.ByteArrayOutputStream data = new java.io.ByteArrayOutputStream();
        java.util.Random random = new java.util.Random(20261218L);
        int restart = 0;
        while (data.size() < 4 * JpegScrubber.SCAN_CHUNK + 777) {
            int b = random.nextInt(256);
            if (b != 0xFF) {
                data.write(b);
            } else if (random.nextBoolean()) {
                data.write(0xFF);
                data.write(0x00);
            } else {
                data.write(0xFF);
                data.write(0xD0 + (restart++ & 7));
            }
        }
        byte[] scanData = data.toByteArray();
        byte[] photo = jpeg().segment(APP1, JpegBytes.xmp()).segment(0xDA, new byte[]{1, 1, 0, 0, 63, 0})
                .raw(scanData).raw(0xFF, 0xD9).bytes();
        byte[] clean = jpeg().segment(0xDA, new byte[]{1, 1, 0, 0, 63, 0}).raw(scanData).raw(0xFF, 0xD9).bytes();
        assertEquals(JpegScrubber.Result.STRIPPED, scrub(photo));
        assertArrayEquals(clean, written);
    }

    /** [head], a start of scan, then [length] bytes of scan data with no 0xFF in them. */
    private static JpegBytes scan(JpegBytes head, int length) {
        byte[] data = new byte[length];
        Arrays.fill(data, (byte) 0x11);
        return head.segment(0xDA, new byte[]{1, 1, 0, 0, 63, 0}).raw(data);
    }

    /** Fill bytes before a marker are allowed and dropped; the marker itself goes across. */
    @Test
    public void fillBytesBeforeAMarkerAreSkipped() throws IOException {
        byte[] photo = jpeg().raw(0xFF, 0xFF).segment(APP0, JpegBytes.jfif()).segment(APP1, JpegBytes.xmp())
                .picture().bytes();
        assertEquals(JpegScrubber.Result.STRIPPED, scrub(photo));
        assertArrayEquals(jpeg().segment(APP0, JpegBytes.jfif()).picture().bytes(), written);
    }
}
