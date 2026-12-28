package app.zaxor.extension.photos;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.junit.Assert.*;

public class PhotosHeicScrubTest {

    private static final byte[] PIXELS = ascii("PIXELDATA-KEEP");
    private static final byte[] EXIF = ascii("\0\0\0\6Exif\0\0MM\0*GPS-SECRET");
    private static final byte[] XMP = ascii("<x:xmpmeta>XMP-SECRET</x:xmpmeta>");

    private static byte[] ascii(String s) {
        return s.getBytes(StandardCharsets.ISO_8859_1);
    }

    private static byte[] cat(byte[]... parts) {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        for (byte[] p : parts) o.write(p, 0, p.length);
        return o.toByteArray();
    }

    private static byte[] num(long v, int width) {
        byte[] b = new byte[width];
        for (int i = 0; i < width; i++) b[i] = (byte) (v >>> (8 * (width - 1 - i)));
        return b;
    }

    private static byte[] box(String type, byte[]... body) {
        byte[] b = cat(body);
        return cat(num(8 + b.length, 4), ascii(type), b);
    }

    private static byte[] infe(int id, String type, String contentType) {
        return box("infe", num(0x02000000L, 4), num(id, 2), num(0, 2), ascii(type), ascii("\0"),
                contentType == null ? new byte[0] : ascii(contentType + "\0"));
    }

    /** Still HEIC: items 1=image, 2=Exif, 3=XMP stored in mdat (method 0) or idat (method 1). */
    private static byte[] heic(int method, int dataRef, byte[] trailer) {
        byte[] ftyp = box("ftyp", ascii("heic"), num(0, 4), ascii("mif1heic"));
        byte[] payload = cat(PIXELS, EXIF, XMP);
        byte[] iinf = box("iinf", num(0, 4), num(3, 2),
                infe(1, "hvc1", null), infe(2, "Exif", null), infe(3, "mime", "application/rdf+xml"));
        byte[] meta = new byte[0];
        long base = 0;
        // Two passes: iloc offsets depend on the meta box size, which does not depend on their values.
        for (int pass = 0; pass < 2; pass++) {
            byte[][] items = new byte[3][];
            long at = base;
            int[] lengths = {PIXELS.length, EXIF.length, XMP.length};
            for (int i = 0; i < 3; i++) {
                items[i] = cat(num(i + 1, 2), num(method, 2), num(dataRef, 2), num(1, 2), num(at, 4), num(lengths[i], 4));
                at += lengths[i];
            }
            byte[] iloc = box("iloc", num(0x01000000L, 4), num(0x4400, 2), num(3, 2), cat(items));
            meta = box("meta", num(0, 4), iinf, iloc, method == 1 ? box("idat", payload) : new byte[0]);
            base = method == 1 ? 0 : ftyp.length + meta.length + 8;
        }
        return cat(ftyp, meta, method == 1 ? new byte[0] : box("mdat", payload), trailer);
    }

    private static String text(byte[] b) {
        return new String(b, StandardCharsets.ISO_8859_1);
    }

    private static void assertCleaned(byte[] in) {
        PhotosExifScrubber.HeicResult r = PhotosExifScrubber.scrubHeic(in);
        assertNotNull(r);
        assertEquals(in.length, r.cleanedBytes.length);
        assertFalse(text(r.cleanedBytes).contains("SECRET"));
        assertTrue(text(r.cleanedBytes).contains("PIXELDATA-KEEP"));
        assertTrue(r.strippedItems >= 2);
    }

    @Test
    public void zeroesExifAndXmpItemsInMdat() {
        assertCleaned(heic(0, 0, new byte[0]));
    }

    @Test
    public void zeroesExifAndXmpItemsInIdat() {
        assertCleaned(heic(1, 0, new byte[0]));
    }

    @Test
    public void zeroesMotionPhotoAndUuidTrailers() {
        assertCleaned(heic(0, 0, cat(box("mpvd", ascii("GPS-SECRET")), box("uuid", ascii("XMP-SECRET")))));
    }

    @Test
    public void inputArrayIsNotModified() {
        byte[] in = heic(0, 0, new byte[0]);
        byte[] copy = in.clone();
        PhotosExifScrubber.scrubHeic(in);
        assertArrayEquals(copy, in);
    }

    @Test
    public void refusesWhatItCannotCleanFully() {
        assertNull(PhotosExifScrubber.scrubHeic(heic(0, 1, new byte[0])));          // external data reference
        assertNull(PhotosExifScrubber.scrubHeic(heic(2, 0, new byte[0])));          // item-relative offsets
        assertNull(PhotosExifScrubber.scrubHeic(heic(0, 0, box("moov", ascii("x"))))); // image sequence
        byte[] whole = heic(0, 0, new byte[0]);
        assertNull(PhotosExifScrubber.scrubHeic(Arrays.copyOf(whole, whole.length - 10))); // truncated
        assertNull(PhotosExifScrubber.scrubHeic(ascii("not a heic file at all")));
    }

    @Test
    public void shareCacheAcceptsHeicTokens() {
        assertTrue(PhotosCleanShareProvider.isValidFileToken("0123456789abcdef.heic"));
        assertFalse(PhotosCleanShareProvider.isValidFileToken("0123456789abcdef.png"));
    }
}
