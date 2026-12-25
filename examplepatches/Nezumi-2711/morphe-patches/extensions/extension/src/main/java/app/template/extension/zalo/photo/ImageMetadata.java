package app.template.extension.zalo.photo;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.zip.CRC32;

/**
 * Removes metadata from an encoded image without touching its pixels: EXIF, XMP, comments and whatever follows the
 * image (the video of a motion photo). Orientation and the color profile stay, as they change how the image looks.
 */
final class ImageMetadata {
    private ImageMetadata() { }

    /** The cleaned file, or null when there is nothing to remove or the format is not supported. */
    static byte[] strip(byte[] file) {
        byte[] clean;
        if (u8(file, 0) == 0xFF && u8(file, 1) == 0xD8) clean = jpeg(file);
        else if (tag(file, 1, "PNG\r\n")) clean = png(file);
        else if (tag(file, 0, "RIFF") && tag(file, 8, "WEBP")) clean = webp(file);
        else if (tag(file, 4, "JXL ")) clean = jxl(file);
        else if (tag(file, 4, "ftyp")) clean = heif(file);
        else return null;
        return Arrays.equals(clean, file) ? null : clean;
    }

    private static byte[] jpeg(byte[] file) {
        List<int[]> kept = new ArrayList<>();
        int orientation = 1;
        int at = 2;
        while (true) {
            if (u8(file, at) != 0xFF) throw new IllegalArgumentException("no JPEG marker at " + at);
            int marker = u8(file, at + 1);
            if (marker == 0xFF) { // fill byte
                at++;
                continue;
            }
            if (marker == 0xD9) {
                kept.add(new int[] {at, at + 2});
                break;
            }
            int end = at + 2 + u16(file, at + 2);
            if (end > file.length || end < at + 4) throw new IllegalArgumentException("bad JPEG segment at " + at);
            boolean application = marker >= 0xE0 && marker <= 0xEF;
            if (marker == 0xE1 && tag(file, at + 4, "Exif\0\0")) {
                orientation = orientation(file, at + 10, end);
            }
            if (marker == 0xDA) { // the compressed data runs until the next real marker
                while (end + 1 < file.length && !(u8(file, end) == 0xFF && isMarker(u8(file, end + 1)))) end++;
                if (end + 1 >= file.length) { // cut off file: keep what is there
                    kept.add(new int[] {at, file.length});
                    break;
                }
            }
            if (!application && marker != 0xFE
                || marker == 0xE0 && tag(file, at + 4, "JFIF\0")
                || marker == 0xE2 && tag(file, at + 4, "ICC_PROFILE\0")
                || marker == 0xEE && tag(file, at + 4, "Adobe")) {
                kept.add(new int[] {at, end});
            }
            at = end;
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream(file.length);
        out.write(file, 0, 2);
        boolean jfif = u8(file, kept.get(0)[0] + 1) == 0xE0;
        if (jfif) write(out, file, kept.remove(0));
        if (orientation != 1) {
            byte[] tiff = orientationTiff(orientation);
            out.write(0xFF);
            out.write(0xE1);
            out.write(0);
            out.write(2 + 6 + tiff.length);
            out.write(ascii("Exif\0\0"), 0, 6);
            out.write(tiff, 0, tiff.length);
        }
        for (int[] part : kept) write(out, file, part);
        return out.toByteArray();
    }

    /** False for a stuffed 0xFF, a restart marker and a fill byte, which all belong to the compressed data. */
    private static boolean isMarker(int code) {
        return code != 0 && code != 0xFF && !(code >= 0xD0 && code <= 0xD7);
    }

    private static byte[] png(byte[] file) {
        ByteArrayOutputStream out = new ByteArrayOutputStream(file.length);
        out.write(file, 0, 8);
        int at = 8;
        while (true) {
            long end = at + 12 + u32(file, at);
            if (end > file.length) throw new IllegalArgumentException("bad PNG chunk at " + at);
            if (tag(file, at + 4, "eXIf")) {
                int orientation = orientation(file, at + 8, (int) end - 4);
                if (orientation != 1) {
                    byte[] tiff = orientationTiff(orientation);
                    byte[] chunk = new byte[12 + tiff.length];
                    put32(chunk, 0, tiff.length);
                    System.arraycopy(ascii("eXIf"), 0, chunk, 4, 4);
                    System.arraycopy(tiff, 0, chunk, 8, tiff.length);
                    CRC32 crc = new CRC32();
                    crc.update(chunk, 4, 4 + tiff.length);
                    put32(chunk, 8 + tiff.length, crc.getValue());
                    out.write(chunk, 0, chunk.length);
                }
            } else if (!tag(file, at + 4, "tEXt") && !tag(file, at + 4, "zTXt") && !tag(file, at + 4, "iTXt")
                && !tag(file, at + 4, "tIME")) {
                write(out, file, new int[] {at, (int) end});
            }
            if (tag(file, at + 4, "IEND")) return out.toByteArray();
            at = (int) end;
        }
    }

    private static byte[] webp(byte[] file) {
        ByteArrayOutputStream out = new ByteArrayOutputStream(file.length);
        out.write(file, 0, 12);
        int orientation = 1;
        long riffEnd = Math.min(file.length, 8 + u32le(file, 4));
        int at = 12;
        while (at + 8 <= riffEnd) {
            long size = u32le(file, at + 4);
            long end = at + 8 + size + (size & 1);
            if (at + 8 + size > file.length) throw new IllegalArgumentException("bad WebP chunk at " + at);
            if (tag(file, at, "EXIF")) {
                int tiff = tag(file, at + 8, "Exif\0\0") ? at + 14 : at + 8;
                orientation = orientation(file, tiff, (int) (at + 8 + size));
            } else if (!tag(file, at, "XMP ")) {
                write(out, file, new int[] {at, (int) Math.min(end, file.length)});
            }
            at = (int) Math.min(end, file.length);
        }
        if (orientation != 1) {
            byte[] tiff = orientationTiff(orientation);
            out.write(ascii("EXIF"), 0, 4);
            out.write(tiff.length);
            out.write(0);
            out.write(0);
            out.write(0);
            out.write(tiff, 0, tiff.length);
        }
        byte[] clean = out.toByteArray();
        int riffSize = clean.length - 8;
        for (int index = 0; index < 4; index++) clean[4 + index] = (byte) (riffSize >>> (8 * index));
        if (tag(clean, 12, "VP8X")) clean[20] = (byte) (clean[20] & ~0x0C | (orientation != 1 ? 0x08 : 0));
        return clean;
    }

    /** The orientation is also in the image data itself. "jbrd" rebuilds the source JPEG, metadata included. */
    private static byte[] jxl(byte[] file) {
        ByteArrayOutputStream out = new ByteArrayOutputStream(file.length);
        for (int[] box : boxes(file, 0, file.length)) {
            if (!tag(file, box[0] + 4, "Exif") && !tag(file, box[0] + 4, "xml ") && !tag(file, box[0] + 4, "brob")
                && !tag(file, box[0] + 4, "jbrd")) {
                write(out, file, new int[] {box[0], box[2]});
            }
        }
        return out.toByteArray();
    }

    /**
     * HEIC and AVIF point into the file by offset, so metadata is overwritten in place instead of cut out. Their
     * orientation is an image property, not EXIF.
     */
    private static byte[] heif(byte[] file) {
        byte[] clean = file.clone();
        int end = 0;
        for (int[] box : boxes(file, 0, file.length)) {
            boolean image = false;
            for (String type : new String[] {"ftyp", "meta", "mdat", "idat", "moov", "moof", "free", "skip"}) {
                image |= tag(file, box[0] + 4, type);
            }
            if (image) end = box[2];
            else Arrays.fill(clean, box[1], box[2], (byte) 0);
            if (tag(file, box[0] + 4, "meta")) blankItems(file, clean, box);
        }
        return Arrays.copyOf(clean, end);
    }

    private static void blankItems(byte[] file, byte[] clean, int[] meta) {
        Set<Long> metadata = new HashSet<>();
        int[] locations = null;
        int data = 0;
        for (int[] box : boxes(file, meta[1] + 4, meta[2])) {
            int type = box[0] + 4;
            if (tag(file, type, "iloc")) locations = box;
            if (tag(file, type, "idat")) data = box[1];
            if (!tag(file, type, "iinf")) continue;
            int entries = box[1] + (u8(file, box[1]) == 0 ? 6 : 8);
            for (int[] entry : boxes(file, entries, box[2])) {
                boolean longId = u8(file, entry[1]) >= 3;
                int itemType = entry[1] + 4 + (longId ? 4 : 2) + 2;
                if (tag(file, itemType, "Exif") || tag(file, itemType, "mime")) {
                    metadata.add(number(file, entry[1] + 4, longId ? 4 : 2));
                }
            }
        }
        if (metadata.isEmpty()) return;
        if (locations == null) throw new IllegalArgumentException("HEIF metadata without iloc");
        int at = locations[1];
        int version = u8(file, at);
        int offsetSize = u8(file, at + 4) >> 4;
        int lengthSize = u8(file, at + 4) & 15;
        int baseSize = u8(file, at + 5) >> 4;
        int indexSize = version == 0 ? 0 : u8(file, at + 5) & 15;
        int idSize = version < 2 ? 2 : 4;
        long count = number(file, at + 6, idSize);
        at += 6 + idSize;
        for (long item = 0; item < count; item++) {
            boolean blank = metadata.contains(number(file, at, idSize));
            at += idSize;
            int method = 0;
            if (version > 0) {
                method = u16(file, at) & 15;
                at += 2;
            }
            long base = number(file, at + 2, baseSize) + (method == 1 ? data : 0);
            at += 2 + baseSize;
            int extents = u16(file, at);
            at += 2;
            for (int extent = 0; extent < extents; extent++) {
                at += indexSize;
                long from = base + number(file, at, offsetSize);
                long length = number(file, at + offsetSize, lengthSize);
                at += offsetSize + lengthSize;
                if (!blank) continue;
                if (method > 1 || from < 0 || length < 0 || from + length > file.length) {
                    throw new IllegalArgumentException("unsupported HEIF metadata location");
                }
                Arrays.fill(clean, (int) from, (int) (from + length), (byte) 0);
            }
        }
    }

    /** {start, content start, end} of each ISO media box between two offsets. */
    private static List<int[]> boxes(byte[] file, int from, int to) {
        List<int[]> boxes = new ArrayList<>();
        int at = from;
        while (at + 8 <= to) {
            long size = u32(file, at);
            int header = 8;
            if (size == 1) {
                size = number(file, at + 8, 8);
                header = 16;
            } else if (size == 0) {
                size = to - at;
            }
            if (size < header || size > to - at) throw new IllegalArgumentException("bad box at " + at);
            boxes.add(new int[] {at, at + header, (int) (at + size)});
            at += (int) size;
        }
        return boxes;
    }

    private static int orientation(byte[] file, int tiff, int end) {
        if (end - tiff < 14) return 1;
        boolean little = tag(file, tiff, "II");
        long directory = tiff + (little ? u32le(file, tiff + 4) : u32(file, tiff + 4));
        if (directory + 2 > end) return 1;
        int at = (int) directory;
        int count = little ? u16le(file, at) : u16(file, at);
        for (int entry = at + 2; count > 0 && entry + 12 <= end; entry += 12, count--) {
            if ((little ? u16le(file, entry) : u16(file, entry)) != 0x0112) continue;
            int value = little ? u16le(file, entry + 8) : u16(file, entry + 8);
            return value >= 1 && value <= 8 ? value : 1;
        }
        return 1;
    }

    /** A TIFF block whose only entry is the orientation. */
    private static byte[] orientationTiff(int orientation) {
        return new byte[] {'M', 'M', 0, 42, 0, 0, 0, 8, 0, 1, 1, 0x12, 0, 3, 0, 0, 0, 1, 0, (byte) orientation, 0, 0,
            0, 0, 0, 0};
    }

    private static void write(ByteArrayOutputStream out, byte[] file, int[] part) {
        out.write(file, part[0], part[1] - part[0]);
    }

    private static byte[] ascii(String text) {
        return text.getBytes(StandardCharsets.ISO_8859_1);
    }

    private static boolean tag(byte[] file, int at, String text) {
        if (at < 0 || at + text.length() > file.length) return false;
        for (int index = 0; index < text.length(); index++) {
            if (file[at + index] != text.charAt(index)) return false;
        }
        return true;
    }

    private static int u8(byte[] file, int at) {
        return file[at] & 0xFF;
    }

    private static int u16(byte[] file, int at) {
        return u8(file, at) << 8 | u8(file, at + 1);
    }

    private static int u16le(byte[] file, int at) {
        return u8(file, at + 1) << 8 | u8(file, at);
    }

    private static long u32(byte[] file, int at) {
        return number(file, at, 4);
    }

    private static long u32le(byte[] file, int at) {
        return (long) u16le(file, at + 2) << 16 | u16le(file, at);
    }

    private static long number(byte[] file, int at, int size) {
        long value = 0;
        for (int index = 0; index < size; index++) value = value << 8 | u8(file, at + index);
        return value;
    }

    private static void put32(byte[] file, int at, long value) {
        for (int index = 0; index < 4; index++) file[at + index] = (byte) (value >>> (24 - 8 * index));
    }
}
