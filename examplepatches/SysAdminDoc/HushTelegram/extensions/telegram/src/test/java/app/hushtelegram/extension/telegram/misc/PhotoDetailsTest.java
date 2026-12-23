/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.zip.CRC32;

/**
 * What's left of a photo once its details are out. The photos here are laid out by hand, part for
 * part, so the picture's own bytes can be told from everything else.
 */
public class PhotoDetailsTest {
    @Rule public final TemporaryFolder folder = new TemporaryFolder();

    /** Stands in every detail of a sample, so none of them can get through unnoticed. */
    static final String SECRET = "GPS 52.5163 SM-S901B R5CT";
    private static final byte[] NOTE = ascii(SECRET);
    private static final byte[] EMPTY_FREE = {0, 0, 0, 8, 'f', 'r', 'e', 'e'};

    // ---- JPEG ------------------------------------------------------------------------------------

    private static final byte[] SOI = {(byte) 0xFF, (byte) 0xD8};
    private static final byte[] EOI = {(byte) 0xFF, (byte) 0xD9};
    private static final byte[] JFIF = segment(0xE0, ascii("JFIF\0"), bytes(1, 2, 0, 0, 1, 0, 1, 0, 0));
    private static final byte[] ICC = segment(0xE2, ascii("ICC_PROFILE\0"), bytes(1, 1), ascii("a color profile"));
    private static final byte[] ADOBE = segment(0xEE, ascii("Adobe"), bytes(0, 100, 0, 0, 0, 0, 1));
    private static final byte[] TABLES = join(segment(0xDB, new byte[65]), segment(0xC4, new byte[20]));
    /** A scan with a stuffed byte, a restart mark and a fill byte in its data, none of which end it. */
    private static final byte[] SCAN = join(segment(0xDA, new byte[10]),
            bytes(1, 2, 0xFF, 0, 3, 0xFF, 0xD3, 4, 0xFF, 0xFF, 0xD4, 5));
    private static final byte[] PICTURE = join(TABLES, segment(0xC2, new byte[15]), SCAN, segment(0xC4, new byte[9]), SCAN);

    @Test public void aJpegKeepsItsPictureAndColorsAndTheWayUp() throws Exception {
        byte[] cleaned = clean(join(SOI, JFIF,
                segment(0xE1, ascii("Exif\0\0"), exif(6, true)),
                segment(0xE1, ascii("http://ns.adobe.com/xap/1.0/\0"), NOTE),
                ICC, segment(0xE2, ascii("MPF\0"), NOTE), segment(0xED, ascii("Photoshop 3.0\0"), NOTE),
                ADOBE, segment(0xFE, NOTE), segment(0xE5, NOTE),
                PICTURE, EOI,
                // An HDR photo's second image, and a motion photo's clip with the maker's notes around it.
                SOI, segment(0xE1, NOTE), PICTURE, EOI, ascii("MotionPhoto_Data"), NOTE));
        assertArrayEquals(join(SOI, JFIF, segment(0xE1, ascii("Exif\0\0"), upright(6)), ICC, ADOBE, PICTURE, EOI), cleaned);
    }

    @Test public void aPhotoThatIsTheRightWayUpNeedsNoWordOnIt() throws Exception {
        for (int orientation : new int[]{0, 1, 9}) {
            byte[] cleaned = clean(join(SOI, segment(0xE1, ascii("Exif\0\0"), exif(orientation, false)), PICTURE, EOI));
            assertArrayEquals("orientation " + orientation, join(SOI, PICTURE, EOI), cleaned);
        }
        for (int orientation = 2; orientation <= 8; orientation++) {
            byte[] cleaned = clean(join(SOI, segment(0xE1, ascii("Exif\0\0"), exif(orientation, false)), PICTURE, EOI));
            assertArrayEquals("orientation " + orientation,
                    join(SOI, segment(0xE1, ascii("Exif\0\0"), upright(orientation)), PICTURE, EOI), cleaned);
        }
    }

    /** The small preview in the first segment can show what was cropped away since. */
    @Test public void aJpegLosesTheSmallPreviewInItsFirstSegment() throws Exception {
        byte[] preview = segment(0xE0, ascii("JFIF\0"), bytes(1, 2, 0, 0, 1, 0, 1, 1, 1, 10, 20, 30));
        assertArrayEquals(join(SOI, JFIF, PICTURE, EOI), clean(join(SOI, preview, PICTURE, EOI)));
        byte[] extension = segment(0xE0, ascii("JFXX\0"), NOTE);
        assertArrayEquals(join(SOI, JFIF, PICTURE, EOI), clean(join(SOI, JFIF, extension, PICTURE, EOI)));
    }

    @Test public void aJpegCutOffInsideItsPictureIsCleanedAsFarAsItGoes() throws Exception {
        assertArrayEquals(join(SOI, PICTURE), clean(join(SOI, segment(0xFE, NOTE), PICTURE)));
    }

    @Test public void aJpegWithNothingToTakeOutIsLeftAlone() throws Exception {
        assertNull(clean(join(SOI, JFIF, ICC, PICTURE, EOI)));
        assertNull(clean(join(SOI, segment(0xE1, ascii("Exif\0\0"), upright(6)), PICTURE, EOI)));
    }

    @Test public void aBrokenJpegIsRefused() throws Exception {
        refused(join(SOI, JFIF, EOI));
        refused(join(SOI, JFIF, segment(0xFE, NOTE)));
        // A segment that says it's longer than the file, and one shorter than its own length.
        refused(join(SOI, bytes(0xFF, 0xE1, 0x7F, 0xFF), NOTE));
        refused(join(SOI, bytes(0xFF, 0xE1, 0, 1), NOTE, PICTURE, EOI));
        refused(join(SOI, SOI, PICTURE, EOI));
        refused(bytes(0xFF, 0xD8, 0xFF));
        refused(bytes(0xFF, 0xD8, 0xFF, 0xE1, 0));
    }

    // ---- PNG -------------------------------------------------------------------------------------

    private static final byte[] SIGNATURE = bytes(0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n');
    private static final byte[] IHDR = chunk("IHDR", new byte[13]);
    private static final byte[] COLORS = join(chunk("iCCP", ascii("a color profile")), chunk("pHYs", new byte[9]));
    private static final byte[] IDAT = join(chunk("IDAT", bytes(1, 2, 3)), chunk("IDAT", bytes(4, 5)));
    private static final byte[] IEND = chunk("IEND", new byte[0]);

    @Test public void aPngKeepsItsPictureAndColorsAndTheWayUp() throws Exception {
        byte[] cleaned = clean(join(SIGNATURE, IHDR, COLORS, chunk("tEXt", NOTE), chunk("iTXt", NOTE), chunk("zTXt", NOTE),
                chunk("tIME", new byte[7]), chunk("eXIf", exif(8, false)), chunk("caBX", NOTE), IDAT, chunk("tEXt", NOTE), IEND, NOTE));
        assertArrayEquals(join(SIGNATURE, IHDR, chunk("eXIf", upright(8)), COLORS, IDAT, IEND), cleaned);
    }

    @Test public void aMovingPngStillMoves() throws Exception {
        byte[] frames = join(chunk("acTL", new byte[8]), chunk("fcTL", new byte[26]), IDAT, chunk("fcTL", new byte[26]), chunk("fdAT", bytes(0, 0, 0, 2, 9)));
        assertArrayEquals(join(SIGNATURE, IHDR, frames, IEND), clean(join(SIGNATURE, IHDR, chunk("tEXt", NOTE), frames, IEND)));
    }

    @Test public void aPngWithNothingToTakeOutIsLeftAloneAndABrokenOneIsRefused() throws Exception {
        assertNull(clean(join(SIGNATURE, IHDR, COLORS, IDAT, IEND)));
        refused(join(SIGNATURE, IHDR, chunk("tEXt", NOTE), IEND));
        refused(join(SIGNATURE, IHDR, IDAT, bytes(0x7F, 0xFF, 0xFF, 0xFF), ascii("tEXt"), NOTE));
        refused(join(SIGNATURE, IHDR, IDAT, bytes(0, 0)));
    }

    // ---- WebP ------------------------------------------------------------------------------------

    @Test public void aWebpKeepsItsPictureAndColorsAndTheWayUp() throws Exception {
        byte[] picture = join(riff("ALPH", bytes(1, 2, 3)), riff("VP8 ", bytes(4, 5, 6, 7)));
        byte[] cleaned = clean(webp(
                // Alpha, a color profile, Exif and XMP.
                riff("VP8X", bytes(0x3C, 0, 0, 0, 9, 0, 0, 9, 0, 0)), riff("ICCP", ascii("colors")), picture,
                riff("EXIF", exif(3, true)), riff("XMP ", NOTE), riff("NOTE", NOTE)));
        assertArrayEquals(webp(riff("VP8X", bytes(0x38, 0, 0, 0, 9, 0, 0, 9, 0, 0)), riff("ICCP", ascii("colors")), picture,
                riff("EXIF", upright(3))), cleaned);
    }

    @Test public void aWebpThatIsTheRightWayUpSaysItHasNoDetails() throws Exception {
        byte[] picture = riff("VP8L", bytes(1, 2, 3));
        byte[] cleaned = clean(join(webp(riff("VP8X", bytes(0x0C, 0, 0, 0, 9, 0, 0, 9, 0, 0)), picture,
                // Some writers put JPEG's Exif mark in front.
                riff("EXIF", ascii("Exif\0\0"), exif(1, false)), riff("XMP ", NOTE)), NOTE));
        assertArrayEquals(webp(riff("VP8X", bytes(0, 0, 0, 0, 9, 0, 0, 9, 0, 0)), picture), cleaned);
    }

    @Test public void aPlainWebpLosesWhatHangsBehindIt() throws Exception {
        byte[] picture = riff("VP8 ", bytes(1, 2));
        assertArrayEquals(webp(picture), clean(join(webp(picture), NOTE)));
        assertNull(clean(webp(picture)));
        // The last part's odd byte is sometimes left off.
        byte[] odd = webp(riff("VP8 ", bytes(1, 2, 3)));
        assertArrayEquals(odd, clean(Arrays.copyOf(odd, odd.length - 1)));
    }

    @Test public void aBrokenWebpIsRefused() throws Exception {
        refused(webp(riff("EXIF", NOTE)));
        refused(webp(riff("VP8 ", bytes(1, 2)), ascii("EXIF"), bytes(0, 0, 1, 0), NOTE));
    }

    // ---- HEIC ------------------------------------------------------------------------------------

    private static final byte[] HEIC_PICTURE = ascii("the picture's own bytes");

    /** A HEIC photo with an Exif and an XMP part behind the picture, the way phones write them. */
    private static byte[] heic(byte[] exif, byte[] xmp, byte[] insideMeta, byte[]... behind) {
        byte[] ftyp = box("ftyp", ascii("heic"), new byte[4], ascii("mif1heic"));
        byte[] meta = new byte[0];
        // The list of places holds places in the file, which its own length moves: once to measure, once for real.
        for (int pass = 0; pass < 2; pass++) {
            int start = ftyp.length + meta.length + 8;
            meta = box("meta", new byte[4],
                    box("hdlr", new byte[4], ascii("\0\0\0\0pict")),
                    box("iinf", new byte[4], bytes(0, 3), part(1, "hvc1"), part(2, "Exif"), part(3, "mime")),
                    box("iloc", new byte[4], bytes(0x44, 0, 0, 3),
                            place(1, start, HEIC_PICTURE.length),
                            place(2, start + HEIC_PICTURE.length, exif.length),
                            place(3, start + HEIC_PICTURE.length + exif.length, xmp.length)),
                    insideMeta);
        }
        return join(ftyp, meta, box("mdat", HEIC_PICTURE, exif, xmp), join(behind));
    }

    @Test public void aHeicKeepsItsPictureWhereItWas() throws Exception {
        byte[] exif = join(bytes(0, 0, 0, 6), ascii("Exif\0\0"), exif(6, true));
        byte[] makers = box("uuid", ascii("0123456789abcdef"), NOTE);
        byte[] original = heic(exif, NOTE, makers, box("mpvd", NOTE), box("sefd", NOTE));
        byte[] cleaned = clean(original);

        byte[] noExif = join(bytes(0, 0, 0, 0), ascii("MM"), bytes(0, 42, 0, 0, 0, 8, 0, 0, 0, 0, 0, 0));
        byte[] spaces = new byte[NOTE.length];
        Arrays.fill(spaces, (byte) ' ');
        assertArrayEquals(heic(Arrays.copyOf(noExif, exif.length), spaces, box("free", new byte[makers.length - 8])), cleaned);
    }

    /** Telegram takes a file it sent before for the same one when its path and length are the same. */
    @Test public void aCleanedHeicNeverHasTheOriginalsLength() throws Exception {
        byte[] original = heic(join(bytes(0, 0, 0, 0), exif(1, false)), NOTE, new byte[0]);
        byte[] cleaned = clean(original);
        assertEquals(original.length + EMPTY_FREE.length, cleaned.length);
        assertArrayEquals(EMPTY_FREE, Arrays.copyOfRange(cleaned, original.length, cleaned.length));
    }

    @Test public void aHeicWithATrailerThatIsNoBoxLosesIt() throws Exception {
        byte[] clean = clean(heic(bytes(1), bytes(2), new byte[0]));
        assertArrayEquals(clean, clean(join(clean, NOTE)));
    }

    @Test public void aHeicWithDetailsInItsListIsCleanedThere() throws Exception {
        byte[] ftyp = box("ftyp", ascii("mif1"), new byte[4], ascii("avif"));
        byte[] list = join(new byte[4], box("iinf", new byte[4], bytes(0, 1), part(7, "mime")),
                // Version 1, with the part kept in the list's own data box.
                box("iloc", bytes(1, 0, 0, 0), bytes(0x44, 0, 0, 1, 0, 7, 0, 1, 0, 0, 0, 1), word(0), word(NOTE.length)));
        byte[] spaces = new byte[NOTE.length];
        Arrays.fill(spaces, (byte) ' ');
        byte[] mdat = box("mdat", HEIC_PICTURE);
        assertArrayEquals(join(ftyp, box("meta", list, box("idat", spaces)), mdat, EMPTY_FREE),
                clean(join(ftyp, box("meta", list, box("idat", NOTE)), mdat)));

        // Built from another part (2): nobody could say what's in it.
        byte[] built = join(ftyp, box("meta", new byte[4], box("iinf", new byte[4], bytes(0, 1), part(7, "mime")),
                box("iloc", bytes(1, 0, 0, 0), bytes(0x44, 0, 0, 1, 0, 7, 0, 2, 0, 0, 0, 1), word(0), word(NOTE.length)),
                box("idat", NOTE)), mdat);
        refused(built);
    }

    @Test public void aHeicSequenceLosesTheNotesInItsFilm() throws Exception {
        byte[] ftyp = box("ftyp", ascii("heic"), new byte[4], ascii("msf1"));
        byte[] track = box("tkhd", new byte[20]);
        byte[] udta = box("udta", NOTE);
        byte[] cleaned = clean(join(ftyp, box("moov", udta, box("trak", track, udta)), box("mdat", HEIC_PICTURE)));
        byte[] blank = box("free", new byte[NOTE.length]);
        assertArrayEquals(join(ftyp, box("moov", blank, box("trak", track, blank)), box("mdat", HEIC_PICTURE), EMPTY_FREE), cleaned);
    }

    @Test public void aBrokenHeicIsRefused() throws Exception {
        byte[] whole = heic(exif(6, true), NOTE, new byte[0]);
        refused(Arrays.copyOf(whole, whole.length - 5));
        byte[] ftyp = box("ftyp", ascii("heic"), new byte[4]);
        refused(join(ftyp, box("mdat", HEIC_PICTURE)));
        // An Exif part with no place given, and one whose place is past the file's end.
        byte[] names = box("iinf", new byte[4], bytes(0, 1), part(2, "Exif"));
        refused(join(ftyp, box("meta", new byte[4], names), box("mdat", NOTE)));
        refused(join(ftyp, box("meta", new byte[4], names, box("iloc", new byte[4], bytes(0x44, 0, 0, 0))), box("mdat", NOTE)));
        refused(join(ftyp, box("meta", new byte[4], names, box("iloc", new byte[4], bytes(0x44, 0, 0, 1), place(2, 100000, 20))), box("mdat", NOTE)));
    }

    // ---- What isn't touched ----------------------------------------------------------------------

    @Test public void otherFilesAreLeftAlone() throws Exception {
        assertNull(clean(new byte[0]));
        assertNull(clean(bytes(0xFF)));
        assertNull(clean(ascii("%PDF-1.7 " + SECRET)));
        assertNull(clean(ascii("GIF89a" + SECRET)));
        assertNull(clean(join(ascii("RIFF"), bytes(4, 0, 0, 0), ascii("WAVE"), NOTE)));
        // An MP4 is laid out like a HEIC file and isn't one.
        assertNull(clean(join(box("ftyp", ascii("isom"), new byte[4], ascii("mp42")), box("moov", box("udta", NOTE)))));
    }

    @Test public void theWayUpIsReadFromWhatACameraWrites() {
        assertEquals(6, PhotoDetails.orientation(exif(6, true)));
        assertEquals(6, PhotoDetails.orientation(exif(6, false)));
        assertEquals(1, PhotoDetails.orientation(new byte[0]));
        assertEquals(1, PhotoDetails.orientation(NOTE));
        // A list that says it's longer than the block.
        byte[] cut = exif(6, true);
        assertEquals(1, PhotoDetails.orientation(Arrays.copyOf(cut, 20)));
        byte[] far = exif(6, false);
        far[4] = 0x7F;
        assertEquals(1, PhotoDetails.orientation(far));
    }

    // ---- Samples ---------------------------------------------------------------------------------

    /** The cleaned photo, null when there was nothing to do. Checks what holds for every one of them. */
    private byte[] clean(byte[] original) throws IOException {
        File photo = folder.newFile();
        Files.write(photo.toPath(), original);
        PhotoDetails details = PhotoDetails.of(photo);
        if (details == null) return null;
        File copy = folder.newFile();
        details.writeTo(copy);
        byte[] cleaned = Files.readAllBytes(copy.toPath());
        assertArrayEquals("the photo on the phone isn't touched", original, Files.readAllBytes(photo.toPath()));
        assertFalse("a detail got through", new String(cleaned, StandardCharsets.ISO_8859_1).contains(SECRET));
        assertNull("cleaning it again has nothing to do", PhotoDetails.of(copy));
        return cleaned;
    }

    private void refused(byte[] original) throws IOException {
        File photo = folder.newFile();
        Files.write(photo.toPath(), original);
        assertNotNull(assertThrows(PhotoDetails.Unreadable.class, () -> PhotoDetails.of(photo)).getMessage());
    }

    /** A camera's Exif block: its model, the way up and where it was taken. */
    static byte[] exif(int orientation, boolean little) {
        byte[] block = join(ascii(little ? "II" : "MM"), number(42, 2, little), number(8, 4, little), number(3, 2, little),
                number(0x0110, 2, little), number(2, 2, little), number(NOTE.length, 4, little), number(50, 4, little),
                number(0x0112, 2, little), number(3, 2, little), number(1, 4, little), number(orientation, 2, little), new byte[2],
                number(0x8825, 2, little), number(4, 2, little), number(1, 4, little), number(50, 4, little),
                number(0, 4, little), NOTE);
        assertTrue(block.length == 50 + NOTE.length);
        return block;
    }

    /** An Exif block with the way up and nothing else. */
    private static byte[] upright(int orientation) {
        return join(ascii("MM"), bytes(0, 42, 0, 0, 0, 8, 0, 1, 0x01, 0x12, 0, 3, 0, 0, 0, 1, 0, orientation, 0, 0, 0, 0, 0, 0));
    }

    /** A JPEG with a camera's details in it, for the tests of the send. */
    static byte[] jpegWithDetails() {
        return join(SOI, JFIF, segment(0xE1, ascii("Exif\0\0"), exif(6, true)), PICTURE, EOI);
    }

    static byte[] jpegWithout() {
        return join(SOI, JFIF, PICTURE, EOI);
    }

    static byte[] brokenJpeg() {
        return join(SOI, JFIF, segment(0xFE, NOTE));
    }

    private static byte[] segment(int marker, byte[]... body) {
        byte[] all = join(body);
        return join(bytes(0xFF, marker), number(all.length + 2, 2, false), all);
    }

    private static byte[] chunk(String type, byte[] body) {
        byte[] named = join(ascii(type), body);
        CRC32 sum = new CRC32();
        sum.update(named, 0, named.length);
        return join(word(body.length), named, word((int) sum.getValue()));
    }

    private static byte[] riff(String type, byte[]... body) {
        byte[] all = join(body);
        return join(ascii(type), number(all.length, 4, true), all, new byte[all.length & 1]);
    }

    private static byte[] webp(byte[]... chunks) {
        byte[] all = join(chunks);
        return join(ascii("RIFF"), number(all.length + 4, 4, true), ascii("WEBP"), all);
    }

    private static byte[] box(String type, byte[]... body) {
        byte[] all = join(body);
        return join(word(all.length + 8), ascii(type), all);
    }

    /** A HEIC part's name. */
    private static byte[] part(int id, String type) {
        return box("infe", bytes(2, 0, 0, 0, 0, id, 0, 0), ascii(type), new byte[1]);
    }

    /** Where a HEIC part is, in the list's first version with four byte places. */
    private static byte[] place(int id, int at, int length) {
        return join(bytes(0, id, 0, 0, 0, 1), word(at), word(length));
    }

    private static byte[] word(int value) {
        return number(value, 4, false);
    }

    private static byte[] number(int value, int size, boolean little) {
        byte[] made = new byte[size];
        for (int i = 0; i < size; i++) made[little ? i : size - 1 - i] = (byte) (value >>> 8 * i);
        return made;
    }

    private static byte[] ascii(String text) {
        return text.getBytes(StandardCharsets.US_ASCII);
    }

    private static byte[] bytes(int... values) {
        byte[] made = new byte[values.length];
        for (int i = 0; i < values.length; i++) made[i] = (byte) values[i];
        return made;
    }

    private static byte[] join(byte[]... parts) {
        ByteArrayOutputStream all = new ByteArrayOutputStream();
        for (byte[] part : parts) all.write(part, 0, part.length);
        return all.toByteArray();
    }
}
