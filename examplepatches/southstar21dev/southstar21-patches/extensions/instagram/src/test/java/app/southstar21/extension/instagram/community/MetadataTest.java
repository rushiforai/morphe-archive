package app.southstar21.extension.instagram.community;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.zip.CRC32;

public class MetadataTest {
    private static final String SECRET = "GPS 59.3293N 18.0686E Pixel 9 Pro";

    private static boolean contains(byte[] bytes, String text) {
        return new String(bytes, StandardCharsets.ISO_8859_1).contains(text);
    }

    private static byte[] join(byte[]... parts) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (byte[] p : parts) out.write(p, 0, p.length);
        return out.toByteArray();
    }

    private static byte[] slice(byte[] b, int from, int to) {
        return java.util.Arrays.copyOfRange(b, from, to);
    }

    // region JPEG

    private static byte[] segment(int marker, byte[] data) {
        int length = data.length + 2;
        return join(new byte[]{(byte) 0xff, (byte) marker, (byte) (length >> 8), (byte) length}, data);
    }

    private static byte[] bytes(int... values) {
        byte[] b = new byte[values.length];
        for (int i = 0; i < values.length; i++) b[i] = (byte) values[i];
        return b;
    }

    /**
     * A JPEG as a camera writes one, without its metadata: JFIF, a table, the frame, two scans
     * (as a progressive one has) whose data holds stuffed 0xFF bytes and a restart marker.
     */
    private static byte[] cleanJpeg() {
        return join(bytes(0xff, 0xd8),
                segment(0xe0, "JFIF\0\1\1\0\0\1\0\1\0\0".getBytes(StandardCharsets.ISO_8859_1)),
                segment(0xdb, bytes(0, 1, 2, 3, 4)),
                segment(0xc2, bytes(8, 0, 16, 0, 24, 1, 1, 0x11, 0)),
                segment(0xc4, bytes(0, 1, 0, 0)),
                segment(0xda, bytes(1, 1, 0, 0, 63, 0)), bytes(0x12, 0xff, 0x00, 0x34, 0xff, 0xd0, 0x56),
                segment(0xc4, bytes(0x10, 2, 0, 0)),
                segment(0xda, bytes(1, 1, 0, 1, 63, 0)), bytes(0x78, 0xff, 0x00, 0x9a),
                bytes(0xff, 0xd9));
    }

    @Test
    public void jpegLosesExifXmpAndCommentsButNotAByteOfThePicture() {
        byte[] clean = cleanJpeg();
        byte[] exif = segment(0xe1, ("Exif\0\0" + SECRET).getBytes(StandardCharsets.ISO_8859_1));
        byte[] xmp = segment(0xe1, ("http://ns.adobe.com/xap/1.0/\0<x:xmpmeta>" + SECRET).getBytes(StandardCharsets.ISO_8859_1));
        byte[] iptc = segment(0xed, ("Photoshop 3.0\0" + SECRET).getBytes(StandardCharsets.ISO_8859_1));
        byte[] comment = segment(0xfe, SECRET.getBytes(StandardCharsets.ISO_8859_1));
        byte[] icc = segment(0xe2, "ICC_PROFILE\0\1\1profile".getBytes(StandardCharsets.ISO_8859_1));
        byte[] mpf = segment(0xe2, ("MPF\0" + SECRET).getBytes(StandardCharsets.ISO_8859_1));
        // A second picture after the end, as some cameras add.
        byte[] trailer = join(bytes(0xff, 0xd8), SECRET.getBytes(StandardCharsets.ISO_8859_1));
        int app0End = 2 + 18;
        byte[] tagged = join(slice(clean, 0, app0End), exif, xmp, icc, mpf, iptc, comment,
                slice(clean, app0End, clean.length), trailer);
        assertTrue(contains(tagged, SECRET));

        byte[] stripped = Metadata.strip(tagged, "image/jpeg");
        assertArrayEquals(join(slice(clean, 0, app0End), icc, slice(clean, app0End, clean.length)), stripped);
        assertFalse(contains(stripped, SECRET));
    }

    @Test
    public void aCleanJpegComesBackTheSame() {
        assertArrayEquals(cleanJpeg(), Metadata.strip(cleanJpeg(), "image/jpeg"));
    }

    // endregion

    // region PNG

    private static byte[] chunk(String type, byte[] data) {
        byte[] t = type.getBytes(StandardCharsets.ISO_8859_1);
        CRC32 crc = new CRC32();
        crc.update(t);
        crc.update(data);
        long c = crc.getValue();
        int n = data.length;
        return join(new byte[]{(byte) (n >> 24), (byte) (n >> 16), (byte) (n >> 8), (byte) n}, t, data,
                new byte[]{(byte) (c >> 24), (byte) (c >> 16), (byte) (c >> 8), (byte) c});
    }

    private static byte[] cleanPng() {
        return join(bytes(0x89, 'P', 'N', 'G', '\r', '\n', 0x1a, '\n'),
                chunk("IHDR", bytes(0, 0, 0, 1, 0, 0, 0, 1, 8, 2, 0, 0, 0)),
                chunk("sRGB", bytes(0)),
                chunk("pHYs", bytes(0, 0, 0x0b, 0x13, 0, 0, 0x0b, 0x13, 1)),
                chunk("IDAT", bytes(0x78, 0x9c, 0x63, 0x60, 0x60, 0x60, 0, 0, 0, 4, 0, 1)),
                chunk("IEND", new byte[0]));
    }

    @Test
    public void pngLosesTextExifAndTimeButNotAByteOfThePicture() {
        byte[] clean = cleanPng();
        int afterHeader = 8 + 25, beforeEnd = clean.length - 12;
        byte[] tagged = join(slice(clean, 0, afterHeader),
                chunk("tEXt", ("Location\0" + SECRET).getBytes(StandardCharsets.ISO_8859_1)),
                chunk("tIME", bytes(0x07, 0xea, 12, 10, 9, 30, 0)),
                slice(clean, afterHeader, beforeEnd),
                chunk("eXIf", ("MM\0*" + SECRET).getBytes(StandardCharsets.ISO_8859_1)),
                chunk("zTXt", ("Comment\0\0" + SECRET).getBytes(StandardCharsets.ISO_8859_1)),
                chunk("iTXt", ("Comment\0\0\0\0\0" + SECRET).getBytes(StandardCharsets.ISO_8859_1)),
                chunk("prVt", SECRET.getBytes(StandardCharsets.ISO_8859_1)),
                slice(clean, beforeEnd, clean.length),
                SECRET.getBytes(StandardCharsets.ISO_8859_1));

        assertArrayEquals(clean, Metadata.strip(tagged, "image/png"));
    }

    // endregion

    // region WebP

    private static byte[] riffChunk(String id, byte[] data) {
        int n = data.length;
        byte[] head = join(id.getBytes(StandardCharsets.ISO_8859_1), new byte[]{(byte) n, (byte) (n >> 8), (byte) (n >> 16), (byte) (n >> 24)});
        return (n & 1) == 1 ? join(head, data, new byte[1]) : join(head, data);
    }

    private static byte[] riff(byte[]... chunks) {
        byte[] body = join(chunks);
        int n = body.length + 4;
        return join("RIFF".getBytes(StandardCharsets.ISO_8859_1), new byte[]{(byte) n, (byte) (n >> 8), (byte) (n >> 16), (byte) (n >> 24)},
                "WEBP".getBytes(StandardCharsets.ISO_8859_1), body);
    }

    @Test
    public void webpLosesExifAndXmpChunksAndTheirFlags() {
        // VP8X flags: alpha (0x10), EXIF (0x08) and XMP (0x04) set; then the size of a 1 x 1 canvas.
        byte[] vp8x = {0x1c, 0, 0, 0, 0, 0, 0, 0, 0, 0};
        byte[] image = {1, 2, 3, 4, 5};
        byte[] tagged = riff(riffChunk("VP8X", vp8x), riffChunk("ALPH", new byte[]{9}), riffChunk("VP8L", image),
                riffChunk("EXIF", ("MM\0*" + SECRET).getBytes(StandardCharsets.ISO_8859_1)),
                riffChunk("XMP ", SECRET.getBytes(StandardCharsets.ISO_8859_1)));

        byte[] stripped = Metadata.strip(tagged, "image/webp");
        byte[] expected = riff(riffChunk("VP8X", new byte[]{0x10, 0, 0, 0, 0, 0, 0, 0, 0, 0}),
                riffChunk("ALPH", new byte[]{9}), riffChunk("VP8L", image));
        assertArrayEquals(expected, stripped);
    }

    // endregion

    @Test
    public void whatItCantReadIsNotGuessedAt() {
        assertNull(Metadata.strip("not a picture at all".getBytes(StandardCharsets.ISO_8859_1), "image/png"));
        assertNull(Metadata.strip(new byte[]{(byte) 0xff, (byte) 0xd8, (byte) 0xff, (byte) 0xe1, 0x7f}, "image/jpeg"));
        assertNull(Metadata.strip(new byte[4], "image/webp"));
        assertNull(Metadata.strip(new byte[16], "image/heic"));
    }

}
