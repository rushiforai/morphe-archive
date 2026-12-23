/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import androidx.annotation.Nullable;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.zip.CRC32;

/**
 * Takes what a photo file says about where, when and with what it was taken out of it, without
 * decoding the picture: every byte of picture data in the cleaned copy is the original's.
 *
 * <p>JPEG, PNG and WebP keep only the parts a viewer needs to draw them, so a kind of detail nobody
 * has thought of is left out too. HEIC and AVIF files hold absolute offsets, so their details are
 * overwritten where they are. The one detail that's kept is which way up a photo goes, since
 * without it a portrait photo lies on its side.
 */
final class PhotoDetails {
    /** A photo whose parts can't be followed, so nobody can say what's in it. */
    static final class Unreadable extends IOException {
        Unreadable(String reason) {
            super(reason);
        }
    }

    /** What a cleaned copy is made of, in order. */
    private final List<Piece> pieces = new ArrayList<>();
    private final File photo;
    private final long length;

    private PhotoDetails(File photo, long length) {
        this.photo = photo;
        this.length = length;
    }

    /**
     * What's to be done to [photo], or null when it isn't one of the four kinds or has nothing to
     * take out. Told by the file's first bytes, never by its name.
     */
    @Nullable
    static PhotoDetails of(File photo) throws IOException {
        try (RandomAccessFile file = new RandomAccessFile(photo, "r")) {
            Source in = new Source(file);
            PhotoDetails cleaned = new PhotoDetails(photo, in.length);
            if (in.matches(0, new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF})) cleaned.jpeg(in);
            else if (in.matches(0, PNG)) cleaned.png(in);
            else if (in.matches(0, ascii("RIFF")) && in.matches(8, ascii("WEBP"))) cleaned.webp(in);
            else if (in.matches(4, ascii("ftyp")) && heifBrand(in)) cleaned.heif(in);
            else return null;
            return cleaned.same(in) ? null : cleaned;
        }
    }

    /** Writes the cleaned copy to [target], whose folder has to exist. */
    void writeTo(File target) throws IOException {
        try (RandomAccessFile from = new RandomAccessFile(photo, "r"); RandomAccessFile out = new RandomAccessFile(target, "rw")) {
            if (from.length() != length) throw new Unreadable("the photo changed while it was read");
            out.setLength(0);
            byte[] buffer = new byte[64 * 1024];
            for (Piece piece : pieces) piece.write(from, out, buffer);
        }
    }

    // ---- JPEG ------------------------------------------------------------------------------------

    private static final byte[] EXIF = {'E', 'x', 'i', 'f', 0, 0};
    /** The longest Exif block worth reading for the turn. JPEG can't hold a longer one. */
    private static final int EXIF_LIMIT = 65536;

    /**
     * Keeps the picture up to its end marker with its color profile. Exif, XMP, captions, comments and
     * makers' own segments go, and so does everything behind the picture: a motion photo's clip, an
     * HDR photo's second image, and the notes Samsung's camera leaves there.
     */
    private void jpeg(Source in) throws IOException {
        keep(0, 2);
        int slot = pieces.size();
        int orientation = 1;
        long at = 2;
        boolean picture = false;
        while (true) {
            long code = in.markerCode(at);
            if (code < 0) {
                // A file cut off inside its picture still draws, so it's cleaned as far as it goes.
                if (picture) break;
                throw new Unreadable("a JPEG without a picture");
            }
            int marker = in.u8(code);
            at = code + 1;
            if (marker == 0xD9) {
                if (!picture) throw new Unreadable("a JPEG without a picture");
                keep(code - 1, 2);
                break;
            }
            if (marker == 0xD8) throw new Unreadable("a JPEG inside a JPEG's headers");
            // Standing alone here, these carry nothing.
            if (marker == 0x01 || marker >= 0xD0 && marker <= 0xD7) continue;
            int size = in.u16(at);
            long end = at + size;
            if (size < 2 || end > in.length) throw new Unreadable("a JPEG segment runs past the file");
            if (marker == 0xDA) {
                picture = true;
                end = in.scanEnd(end);
                keep(code - 1, end - (code - 1));
            } else if (marker == 0xE0 && in.matches(at + 2, new byte[]{'J', 'F', 'I', 'F', 0}) && size >= 16) {
                boolean first = slot == pieces.size();
                // Without the small preview it may hold, which can show what was cropped away.
                byte[] plain = in.bytes(code - 1, 18);
                plain[2] = 0;
                plain[3] = 16;
                plain[16] = 0;
                plain[17] = 0;
                own(plain);
                if (first) slot = pieces.size();
            } else if (marker == 0xE1 && size >= 8 && in.matches(at + 2, EXIF)) {
                if (orientation == 1) orientation = orientation(in.bytes(at + 8, size - 8));
            } else if (marker == 0xE2 && in.matches(at + 2, ascii("ICC_PROFILE")) || marker == 0xEE && in.matches(at + 2, ascii("Adobe"))) {
                keep(code - 1, end - (code - 1));
            } else if (marker != 0xFE && (marker < 0xE0 || marker > 0xEF)) {
                keep(code - 1, end - (code - 1));
            }
            at = end;
        }
        if (orientation != 1) {
            byte[] tiff = onlyOrientation(orientation);
            byte[] segment = new byte[4 + EXIF.length + tiff.length];
            segment[0] = (byte) 0xFF;
            segment[1] = (byte) 0xE1;
            segment[3] = (byte) (segment.length - 2);
            System.arraycopy(EXIF, 0, segment, 4, EXIF.length);
            System.arraycopy(tiff, 0, segment, 4 + EXIF.length, tiff.length);
            pieces.add(slot, Piece.of(segment));
        }
    }

    // ---- PNG -------------------------------------------------------------------------------------

    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n'};

    /** The chunks that say how a PNG looks, moves or is laid out. Ones needed to draw it start with a capital. */
    private static final Set<String> PNG_LOOKS = new HashSet<>(Arrays.asList("tRNS", "gAMA", "cHRM", "sRGB", "iCCP", "sBIT",
            "bKGD", "hIST", "pHYs", "sPLT", "cICP", "mDCV", "mDCv", "cLLI", "cLLi", "acTL", "fcTL", "fdAT", "npTc", "npLb", "npOl"));

    private void png(Source in) throws IOException {
        keep(0, PNG.length);
        int slot = pieces.size();
        int orientation = 1;
        long at = PNG.length;
        boolean picture = false;
        while (at < in.length) {
            long size = in.u32(at);
            String type = in.ascii(at + 4, 4);
            long end = at + 12 + size;
            if (end > in.length) throw new Unreadable("a PNG chunk runs past the file");
            if (type.equals("eXIf")) {
                if (orientation == 1 && size <= EXIF_LIMIT) orientation = orientation(in.bytes(at + 8, (int) size));
            } else if (type.charAt(0) >= 'A' && type.charAt(0) <= 'Z' || PNG_LOOKS.contains(type)) {
                keep(at, end - at);
                if (type.equals("IHDR")) slot = pieces.size();
                if (type.equals("IDAT")) picture = true;
            }
            at = end;
            if (type.equals("IEND")) break;
        }
        if (!picture) throw new Unreadable("a PNG without a picture");
        if (orientation != 1) {
            byte[] tiff = onlyOrientation(orientation);
            byte[] chunk = new byte[12 + tiff.length];
            chunk[3] = (byte) tiff.length;
            System.arraycopy(ascii("eXIf"), 0, chunk, 4, 4);
            System.arraycopy(tiff, 0, chunk, 8, tiff.length);
            CRC32 sum = new CRC32();
            sum.update(chunk, 4, 4 + tiff.length);
            for (int i = 0; i < 4; i++) chunk[8 + tiff.length + i] = (byte) (sum.getValue() >> 24 - 8 * i);
            pieces.add(slot, Piece.of(chunk));
        }
    }

    // ---- WebP ------------------------------------------------------------------------------------

    private static final Set<String> WEBP_LOOKS = new HashSet<>(Arrays.asList("VP8 ", "VP8L", "ALPH", "ANIM", "ANMF", "ICCP"));
    private static final int WEBP_EXIF = 0x08;
    private static final int WEBP_XMP = 0x04;

    private void webp(Source in) throws IOException {
        long stop = Math.min(in.length, 8 + in.u32le(4));
        // The file's own header comes first and holds the length of what follows, known at the end.
        long total = 4;
        long extended = -1;
        int extendedAt = 0;
        int orientation = 1;
        boolean picture = false;
        for (long at = 12; at + 8 <= stop; ) {
            String type = in.ascii(at, 4);
            long size = in.u32le(at + 4);
            long end = at + 8 + size + (size & 1);
            // The last chunk's padding is sometimes left off.
            if (end == in.length + 1) end--;
            if (end > in.length) throw new Unreadable("a WebP chunk runs past the file");
            if (type.equals("EXIF")) {
                // Some writers put JPEG's own Exif mark in front.
                int skip = size > 6 && in.matches(at + 8, EXIF) ? 6 : 0;
                if (orientation == 1 && size <= EXIF_LIMIT) orientation = orientation(in.bytes(at + 8 + skip, (int) size - skip));
            } else if (type.equals("VP8X") && size >= 10 && extended < 0) {
                extended = at;
                extendedAt = pieces.size();
                keep(at, end - at);
                total += end - at;
            } else if (WEBP_LOOKS.contains(type)) {
                if (type.startsWith("VP8") || type.equals("ANMF")) picture = true;
                keep(at, end - at);
                total += end - at;
                if (((end - at) & 1) != 0) {
                    own(new byte[1]);
                    total++;
                }
            }
            at = end;
        }
        if (!picture) throw new Unreadable("a WebP without a picture");
        // Only the extended kind has a place for the turn, and the plain kind never said it.
        boolean turned = orientation != 1 && extended >= 0;
        if (turned) {
            byte[] tiff = onlyOrientation(orientation);
            byte[] chunk = new byte[8 + tiff.length];
            System.arraycopy(ascii("EXIF"), 0, chunk, 0, 4);
            chunk[4] = (byte) tiff.length;
            System.arraycopy(tiff, 0, chunk, 8, tiff.length);
            own(chunk);
            total += chunk.length;
        }
        if (extended >= 0) {
            byte[] flags = in.bytes(extended + 8, 1);
            flags[0] = (byte) (flags[0] & ~(WEBP_EXIF | WEBP_XMP) | (turned ? WEBP_EXIF : 0));
            Piece whole = pieces.set(extendedAt, Piece.of(extended, 8));
            pieces.add(extendedAt + 1, Piece.of(flags));
            pieces.add(extendedAt + 2, Piece.of(extended + 9, whole.length - 9));
        }
        byte[] header = in.bytes(0, 12);
        for (int i = 0; i < 4; i++) header[4 + i] = (byte) (total >> 8 * i);
        pieces.add(0, Piece.of(header));
    }

    // ---- HEIC and AVIF ---------------------------------------------------------------------------

    private static final Set<String> HEIF_BRANDS = new HashSet<>(Arrays.asList("heic", "heix", "heim", "heis", "hevc", "hevx",
            "hevm", "hevs", "mif1", "mif2", "msf1", "avif", "avis"));
    /** Boxes that hold or lay out the picture. Any other one beside them is a maker's or an editor's own. */
    private static final Set<String> HEIF_LOOKS = new HashSet<>(Arrays.asList("ftyp", "styp", "meta", "mdat", "idat", "moov", "moof",
            "mfra", "sidx", "free", "skip", "wide"));
    /** An Exif block with nothing in it: where its header starts, the header, no entries, no next list. */
    private static final byte[] NO_EXIF = {0, 0, 0, 0, 'M', 'M', 0, 42, 0, 0, 0, 8, 0, 0, 0, 0, 0, 0};

    private static boolean heifBrand(Source in) throws IOException {
        long end = Math.min(in.u32(0), Math.min(in.length, 4096));
        for (long at = 8; at + 4 <= end; at += 4) {
            // The four bytes after the main brand are its version.
            if (at != 12 && HEIF_BRANDS.contains(in.ascii(at, 4))) return true;
        }
        return false;
    }

    /** What's written over a stretch of a HEIC file. */
    private static final class Blank {
        final long at;
        final Piece piece;

        Blank(long at, Piece piece) {
            this.at = at;
            this.piece = piece;
        }
    }

    private void heif(Source in) throws IOException {
        List<Blank> blanks = new ArrayList<>();
        long stop = 0;
        long keepTo = 0;
        boolean picture = false;
        while (stop < in.length) {
            Box box = in.box(stop, in.length);
            if (box == null) {
                // What follows the last whole box is a camera's own trailer, or a file cut short.
                if (in.length - stop >= 8 && HEIF_LOOKS.contains(in.ascii(stop + 4, 4))) throw new Unreadable("a HEIC file is cut short");
                break;
            }
            if (HEIF_LOOKS.contains(box.type)) {
                keepTo = box.end;
                if (box.type.equals("meta") || box.type.equals("moov")) picture = true;
                if (box.type.equals("meta")) items(in, box, blanks);
                else if (box.type.equals("moov")) film(in, box, blanks);
            } else {
                blank(box, blanks);
            }
            stop = box.end;
        }
        if (!picture) throw new Unreadable("a HEIC file without a picture");
        // Boxes at the end can go altogether. Ones in between keep their place, since offsets count on it.
        List<Blank> inside = new ArrayList<>();
        for (Blank each : blanks) if (each.at < keepTo) inside.add(each);
        inside.sort((one, other) -> Long.compare(one.at, other.at));
        long at = 0;
        for (Blank each : inside) {
            if (each.at < at || each.at + each.piece.length > keepTo) throw new Unreadable("a HEIC file's details overlap");
            keep(at, each.at - at);
            pieces.add(each.piece);
            at = each.at + each.piece.length;
        }
        keep(at, keepTo - at);
        // An empty box at the end, so the cleaned copy never has the original's length: Telegram knows
        // a file it has sent before by its path and length, and would send the uncleaned one again.
        if (keepTo == in.length && !same(in)) own(new byte[]{0, 0, 0, 8, 'f', 'r', 'e', 'e'});
    }

    /** Turns [box] into free space with nothing in it. */
    private static void blank(Box box, List<Blank> blanks) {
        blanks.add(new Blank(box.at + 4, Piece.of(ascii("free"))));
        if (box.end > box.body) blanks.add(new Blank(box.body, Piece.fill((byte) 0, box.end - box.body)));
    }

    /** A picture sequence's film: the notes beside its tracks and inside each one. */
    private static void film(Source in, Box film, List<Blank> blanks) throws IOException {
        for (Box box : in.boxes(film.body, film.end)) {
            if (box.type.equals("trak")) film(in, box, blanks);
            else if (box.type.equals("udta") || box.type.equals("meta") || box.type.equals("uuid")) blank(box, blanks);
        }
    }

    /** The Exif and XMP items a HEIC file lists in [meta], each overwritten where the list says it is. */
    private static void items(Source in, Box meta, List<Blank> blanks) throws IOException {
        Box names = null;
        Box places = null;
        Box data = null;
        for (Box box : in.boxes(meta.body + 4, meta.end)) {
            if (box.type.equals("iinf")) names = box;
            else if (box.type.equals("iloc")) places = box;
            else if (box.type.equals("idat")) data = box;
            else if (box.type.equals("uuid") || box.type.equals("udta") || box.type.equals("xml ")) blank(box, blanks);
        }
        if (names == null) return;
        Set<Long> exif = new HashSet<>();
        Set<Long> texts = new HashSet<>();
        for (Box entry : in.boxes(names.body + (in.u8(names.body) == 0 ? 6 : 8), names.end)) {
            if (!entry.type.equals("infe")) continue;
            int version = in.u8(entry.body);
            if (version < 2) throw new Unreadable("a HEIC file lists its parts the old way");
            long id = version == 2 ? in.u16(entry.body + 4) : in.u32(entry.body + 4);
            String type = in.ascii(entry.body + (version == 2 ? 8 : 10), 4);
            if (type.equals("Exif")) exif.add(id);
            else if (type.equals("mime") || type.equals("uri ")) texts.add(id);
        }
        if (exif.isEmpty() && texts.isEmpty()) return;
        if (places == null) throw new Unreadable("a HEIC file doesn't say where its parts are");
        int found = 0;
        int version = in.u8(places.body);
        int sizes = in.u16(places.body + 4);
        int offsetSize = sizes >> 12;
        int lengthSize = sizes >> 8 & 15;
        int baseSize = sizes >> 4 & 15;
        int indexSize = version == 0 ? 0 : sizes & 15;
        long at = places.body + 6;
        long count = version < 2 ? in.u16(at) : in.u32(at);
        at += version < 2 ? 2 : 4;
        for (long item = 0; item < count; item++) {
            long id = version < 2 ? in.u16(at) : in.u32(at);
            at += version < 2 ? 2 : 4;
            int method = 0;
            if (version > 0) {
                method = in.u16(at) & 15;
                at += 2;
            }
            at += 2;
            long base = in.number(at, baseSize);
            at += baseSize;
            int extents = in.u16(at);
            at += 2;
            boolean wanted = exif.contains(id) || texts.contains(id);
            if (wanted) found++;
            byte[] empty = exif.contains(id) ? NO_EXIF : new byte[0];
            int used = 0;
            for (int extent = 0; extent < extents; extent++) {
                at += indexSize;
                long offset = base + in.number(at, offsetSize);
                at += offsetSize;
                long size = in.number(at, lengthSize);
                at += lengthSize;
                if (at > places.end) throw new Unreadable("a HEIC file's list of places runs past its end");
                if (!wanted) continue;
                if (method > 1 || method == 1 && data == null) throw new Unreadable("a HEIC file's details are kept in another part");
                if (method == 1) offset += data.body;
                if (size <= 0 || offset < 0 || offset > in.length || size > in.length - offset) throw new Unreadable("a HEIC file's details aren't where it says");
                // A piece too short for the empty Exif block is only cleared.
                if (used == 0 && size >= empty.length && empty.length > 0) {
                    blanks.add(new Blank(offset, Piece.of(empty)));
                    used = empty.length;
                    if (size > used) blanks.add(new Blank(offset + used, Piece.fill((byte) 0, size - used)));
                } else {
                    blanks.add(new Blank(offset, Piece.fill(exif.contains(id) ? 0 : (byte) ' ', size)));
                    used = Math.max(used, 1);
                }
            }
        }
        if (found < exif.size() + texts.size()) throw new Unreadable("a HEIC file doesn't say where its details are");
    }

    // ---- The turn --------------------------------------------------------------------------------

    /** The orientation an Exif block gives, 1 (upright) for one that's broken or doesn't say. */
    static int orientation(byte[] tiff) {
        if (tiff.length < 14) return 1;
        boolean little = tiff[0] == 'I' && tiff[1] == 'I';
        if (!little && !(tiff[0] == 'M' && tiff[1] == 'M')) return 1;
        long start = number(tiff, 4, 4, little);
        if (start < 8 || start + 2 > tiff.length) return 1;
        int entries = (int) number(tiff, (int) start, 2, little);
        for (int i = 0; i < entries; i++) {
            long at = start + 2 + 12L * i;
            if (at + 12 > tiff.length) return 1;
            if (number(tiff, (int) at, 2, little) != 0x0112) continue;
            long value = number(tiff, (int) at + 2, 2, little) == 3 ? number(tiff, (int) at + 8, 2, little) : 1;
            return value >= 1 && value <= 8 ? (int) value : 1;
        }
        return 1;
    }

    private static long number(byte[] bytes, int at, int size, boolean little) {
        long value = 0;
        for (int i = 0; i < size; i++) value = value << 8 | bytes[little ? at + size - 1 - i : at + i] & 0xFF;
        return value;
    }

    /** An Exif block that says which way up the photo goes and nothing else. */
    private static byte[] onlyOrientation(int orientation) {
        return new byte[]{'M', 'M', 0, 42, 0, 0, 0, 8, 0, 1, 0x01, 0x12, 0, 3, 0, 0, 0, 1, 0, (byte) orientation, 0, 0, 0, 0, 0, 0};
    }

    // ---- Pieces ----------------------------------------------------------------------------------

    private static byte[] ascii(String text) {
        return text.getBytes(StandardCharsets.US_ASCII);
    }

    /** A stretch of the original, bytes of our own, or one byte over and over. */
    private static final class Piece {
        final long from;
        final long length;
        @Nullable final byte[] own;
        final byte fill;

        private Piece(long from, long length, @Nullable byte[] own, byte fill) {
            this.from = from;
            this.length = length;
            this.own = own;
            this.fill = fill;
        }

        static Piece of(long from, long length) {
            return new Piece(from, length, null, (byte) 0);
        }

        static Piece of(byte[] own) {
            return new Piece(-1, own.length, own, (byte) 0);
        }

        static Piece fill(byte value, long length) {
            return new Piece(-1, length, null, value);
        }

        void write(RandomAccessFile in, RandomAccessFile out, byte[] buffer) throws IOException {
            if (own != null) {
                out.write(own);
                return;
            }
            if (from >= 0) in.seek(from);
            else Arrays.fill(buffer, fill);
            for (long left = length; left > 0; ) {
                int part = (int) Math.min(left, buffer.length);
                if (from >= 0) in.readFully(buffer, 0, part);
                out.write(buffer, 0, part);
                left -= part;
            }
        }
    }

    private void keep(long from, long length) {
        if (length > 0) pieces.add(Piece.of(from, length));
    }

    private void own(byte[] bytes) {
        pieces.add(Piece.of(bytes));
    }

    /** Whether the pieces put together are the original again, so there's nothing to clean. */
    private boolean same(Source in) throws IOException {
        long at = 0;
        for (Piece piece : pieces) {
            if (piece.own != null) {
                if (!in.matches(at, piece.own)) return false;
            } else if (piece.from >= 0) {
                if (piece.from != at) return false;
            } else {
                for (long i = 0; i < piece.length; i++) if (at + i >= in.length || in.u8(at + i) != (piece.fill & 0xFF)) return false;
            }
            at += piece.length;
        }
        return at == in.length;
    }

    // ---- Reading ---------------------------------------------------------------------------------

    /** One box of a HEIC file: where it starts, where what it holds starts, and where it ends. */
    private static final class Box {
        final String type;
        final long at;
        final long body;
        final long end;

        Box(String type, long at, long body, long end) {
            this.type = type;
            this.at = at;
            this.body = body;
            this.end = end;
        }
    }

    /** The original, read by place. Reading past its end means the file isn't what it says. */
    private static final class Source {
        final long length;
        private final RandomAccessFile file;
        private final byte[] window = new byte[64 * 1024];
        private long windowAt;
        private int windowSize;

        Source(RandomAccessFile file) throws IOException {
            this.file = file;
            length = file.length();
        }

        int u8(long at) throws IOException {
            if (at < 0 || at >= length) throw new Unreadable("a photo ends too early");
            if (at < windowAt || at >= windowAt + windowSize) {
                file.seek(at);
                int size = (int) Math.min(window.length, length - at);
                windowSize = 0;
                file.readFully(window, 0, size);
                windowAt = at;
                windowSize = size;
            }
            return window[(int) (at - windowAt)] & 0xFF;
        }

        int u16(long at) throws IOException {
            return u8(at) << 8 | u8(at + 1);
        }

        long u32(long at) throws IOException {
            return number(at, 4);
        }

        long u32le(long at) throws IOException {
            return u8(at) | (long) u8(at + 1) << 8 | (long) u8(at + 2) << 16 | (long) u8(at + 3) << 24;
        }

        /** A number of [size] bytes, 0 for none. One too big to be a place in a file is refused. */
        long number(long at, int size) throws IOException {
            if (size > 8) throw new Unreadable("a number is too long");
            long value = 0;
            for (int i = 0; i < size; i++) value = value << 8 | u8(at + i);
            if (value < 0) throw new Unreadable("a place is past any file");
            return value;
        }

        byte[] bytes(long at, int size) throws IOException {
            if (at + size > length) throw new Unreadable("a photo ends too early");
            byte[] read = new byte[size];
            for (int i = 0; i < size; i++) read[i] = (byte) u8(at + i);
            return read;
        }

        String ascii(long at, int size) throws IOException {
            return new String(bytes(at, size), StandardCharsets.ISO_8859_1);
        }

        boolean matches(long at, byte[] expected) throws IOException {
            if (at + expected.length > length) return false;
            for (int i = 0; i < expected.length; i++) if (u8(at + i) != (expected[i] & 0xFF)) return false;
            return true;
        }

        /** Where the next JPEG marker's second byte is, from [at] on, or -1 when none is left. */
        long markerCode(long at) throws IOException {
            for (long i = at; i + 1 < length; i++) {
                if (u8(i) == 0xFF && u8(i + 1) != 0xFF && u8(i + 1) != 0) return i + 1;
            }
            return -1;
        }

        /** Where a JPEG scan's data that starts at [at] ends: at the next marker that isn't a restart. */
        long scanEnd(long at) throws IOException {
            for (long i = at; i + 1 < length; i++) {
                if (u8(i) != 0xFF) continue;
                int next = u8(i + 1);
                if (next != 0 && next != 0xFF && (next < 0xD0 || next > 0xD7)) return i;
            }
            return length;
        }

        /** The box at [at], or null when there isn't a whole one before [limit]. */
        @Nullable
        Box box(long at, long limit) throws IOException {
            if (limit - at < 8) return null;
            long size = u32(at);
            long body = at + 8;
            if (size == 1) {
                if (limit - at < 16) return null;
                size = number(at + 8, 8);
                body = at + 16;
            }
            long end = size == 0 ? limit : at + size;
            return end < body || end > limit ? null : new Box(ascii(at + 4, 4), at, body, end);
        }

        List<Box> boxes(long from, long to) throws IOException {
            List<Box> boxes = new ArrayList<>();
            for (long at = from; to - at >= 8; ) {
                Box box = box(at, to);
                if (box == null) throw new Unreadable("a HEIC box runs past the one around it");
                boxes.add(box);
                at = box.end;
            }
            return boxes;
        }
    }
}
