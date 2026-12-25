package app.template.extension.zalo.photo;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import org.junit.Test;

public class ImageMetadataTest {
    private static final String SECRET = "SECRET";
    /** Little-endian TIFF: orientation 6, then a value nobody should see. */
    private static final byte[] TIFF = bytes("II*\0", 8, 0, 0, 0, 1, 0, 0x12, 1, 3, 0, 1, 0, 0, 0, 6, 0, 0, 0, 0, 0, 0, 0, SECRET);

    @Test
    public void jpegKeepsImageColorAndOrientation() {
        byte[] scan = bytes(0xFF, 0xDA, 0, 4, 1, 2, 9, 0xFF, 0, 8, 0xFF, 0xD0, 7);
        byte[] icc = segment(0xE2, bytes("ICC_PROFILE\0", 1, 1, 5));
        byte[] file = bytes(0xFF, 0xD8, segment(0xE1, bytes("Exif\0\0", TIFF)), segment(0xE1, bytes("http://ns.adobe.com/xap/1.0/\0", SECRET)),
            icc, segment(0xE2, bytes("MPF\0", SECRET)), segment(0xFE, bytes(SECRET)), segment(0xDB, bytes(3)), scan,
            segment(0xC4, bytes(4)), scan, 0xFF, 0xD9, "ftypmp42", SECRET);
        byte[] clean = ImageMetadata.strip(file);
        byte[] orientation = segment(0xE1, bytes("Exif\0\0MM", 0, 42, 0, 0, 0, 8, 0, 1, 1, 0x12, 0, 3, 0, 0, 0, 1, 0, 6, 0, 0, 0, 0, 0, 0));
        assertArrayEquals(bytes(0xFF, 0xD8, orientation, icc, segment(0xDB, bytes(3)), scan, segment(0xC4, bytes(4)), scan, 0xFF, 0xD9), clean);
        assertNull("already clean", ImageMetadata.strip(clean));
    }

    @Test
    public void brokenJpegIsReported() {
        assertThrows(RuntimeException.class, () -> ImageMetadata.strip(bytes(0xFF, 0xD8, 0xFF, 0xE1, 0x7F, 0xFF, 1)));
    }

    @Test
    public void pngDropsTextAndTrailer() {
        byte[] header = bytes(0x89, "PNG\r\n", 0x1A, "\n");
        byte[] end = bytes(0, 0, 0, 0, "IEND", 1, 2, 3, 4);
        byte[] data = bytes(0, 0, 0, 1, "IDAT", 5, 1, 2, 3, 4);
        byte[] text = bytes(0, 0, 0, SECRET.length(), "tEXt", SECRET, 1, 2, 3, 4);
        assertArrayEquals(bytes(header, data, end), ImageMetadata.strip(bytes(header, text, data, end, SECRET)));
    }

    @Test
    public void webpDropsXmpAndClearsItsFlag() {
        byte[] extended = bytes("VP8X", 10, 0, 0, 0, 0x04, 0, 0, 0, 0, 0, 0, 0, 0, 0);
        byte[] image = bytes("VP8L", 2, 0, 0, 0, 7, 7);
        byte[] xmp = bytes("XMP ", SECRET.length(), 0, 0, 0, SECRET);
        byte[] file = bytes("RIFF", 4 + extended.length + image.length + xmp.length, 0, 0, 0, "WEBP", extended, image, xmp);
        byte[] clean = ImageMetadata.strip(file);
        extended[8] = 0;
        assertArrayEquals(bytes("RIFF", 4 + extended.length + image.length, 0, 0, 0, "WEBP", extended, image), clean);
    }

    @Test
    public void jxlDropsMetadataBoxes() {
        byte[] signature = box("JXL ", bytes(0x0D, 0x0A, 0x87, 0x0A));
        byte[] image = box("jxlc", bytes(0xFF, 0x0A, 1));
        assertArrayEquals(bytes(signature, image), ImageMetadata.strip(bytes(signature, box("Exif", bytes(SECRET)), image, box("jbrd", bytes(SECRET)))));
    }

    @Test
    public void heifBlanksMetadataInPlaceAndCutsTheVideo() {
        byte[] type = box("ftyp", bytes("heic", 0, 0, 0, 0));
        byte[] items = box("iinf", bytes(0, 0, 0, 0, 0, 2, box("infe", bytes(2, 0, 0, 0, 0, 1, 0, 0, "hvc1", 0)),
            box("infe", bytes(2, 0, 0, 0, 0, 2, 0, 0, "Exif", 0))));
        int locationSize = 8 + 8 + 2 * 14;
        int data = type.length + 8 + 4 + items.length + locationSize + 8;
        byte[] locations = box("iloc", bytes(0, 0, 0, 0, 0x44, 0, 0, 2,
            0, 1, 0, 0, 0, 1, 0, 0, 0, data, 0, 0, 0, 3,
            0, 2, 0, 0, 0, 1, 0, 0, 0, data + 3, 0, 0, 0, SECRET.length()));
        assertEquals(locationSize, locations.length);
        byte[] file = bytes(type, box("meta", bytes(0, 0, 0, 0, items, locations)), box("mdat", bytes("PIX", SECRET)));
        byte[] clean = ImageMetadata.strip(bytes(file, box("mpvd", bytes(SECRET))));
        assertEquals(file.length, clean.length);
        String text = new String(clean, StandardCharsets.ISO_8859_1);
        assertTrue(text.contains("PIX"));
        assertFalse(text.contains(SECRET));
    }

    @Test
    public void otherFormatsAreLeftAlone() {
        assertNull(ImageMetadata.strip(bytes("GIF89a", SECRET)));
        assertNull(ImageMetadata.strip(new byte[] {0, 0}));
    }

    private static byte[] segment(int marker, byte[] content) {
        return bytes(0xFF, marker, 0, content.length + 2, content);
    }

    private static byte[] box(String type, byte[] content) {
        return bytes(0, 0, 0, content.length + 8, type, content);
    }

    private static byte[] bytes(Object... parts) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (Object part : parts) {
            if (part instanceof Integer) {
                out.write((Integer) part);
            } else {
                byte[] content = part instanceof String ? ((String) part).getBytes(StandardCharsets.ISO_8859_1) : (byte[]) part;
                out.write(content, 0, content.length);
            }
        }
        return out.toByteArray();
    }
}
