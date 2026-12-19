/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.misc;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PushbackInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * Copies a JPEG without what it says about where, when and with what it was taken.
 *
 * <p>A JPEG is a run of marker segments, then the compressed picture. The copy keeps every segment
 * the picture needs to decode and look the same: the quantization and Huffman tables, the frame and
 * scan headers, restart intervals, the JFIF header, an ICC color profile and Adobe's color
 * transform segment. The compressed data goes across byte for byte. Everything else is left out:
 * Exif (GPS position, camera make, model and serial, lens, dates, the maker's notes and the
 * thumbnail), XMP, Photoshop's IPTC block, comments, the multi-picture index and any other
 * application segment, and whatever follows the end of the picture (the extra pictures that
 * multi-picture index points at, a motion photo's video).
 *
 * <p>The Exif orientation is the one tag kept: a phone often stores a photo sideways and says so
 * there, and without it the photo would show rotated. When the photo has one, the copy carries a
 * new Exif segment holding that tag alone, in the original's byte order, where the old one was.
 *
 * <p>Nothing here touches Android, so it runs the same in a unit test.
 */
final class JpegScrubber {
    /** What a pass over a file found, and so whether what it wrote is worth using. */
    enum Result {
        /** The file doesn't start like a JPEG. What was written is nothing to use. */
        NOT_JPEG,
        /** A JPEG with nothing to take out. The copy is the same file, so the original will do. */
        NOTHING_TO_STRIP,
        /** A JPEG with something taken out. The copy is the one to use. */
        STRIPPED,
        /** It starts like a JPEG, but its segments don't add up. What was written must not be used. */
        UNREADABLE
    }

    static final int ORIENTATION_TAG = 0x0112;

    private static final int SOI = 0xD8;
    private static final int EOI = 0xD9;
    private static final int SOS = 0xDA;
    private static final int APP0 = 0xE0;
    private static final int APP1 = 0xE1;
    private static final int APP2 = 0xE2;
    private static final int APP14 = 0xEE;
    private static final int APP15 = 0xEF;
    private static final int COM = 0xFE;
    private static final int TEM = 0x01;

    private static final byte[] EXIF = ascii("Exif\0\0");
    private static final byte[] JFXX = ascii("JFXX\0");
    private static final byte[] ICC_PROFILE = ascii("ICC_PROFILE\0");
    private static final byte[] ADOBE = ascii("Adobe");

    private JpegScrubber() {
    }

    /**
     * Reads a JPEG from [in] and writes it to [out] without its metadata. On anything but
     * {@link Result#STRIPPED} the caller throws away what was written.
     *
     * @throws IOException when [in] or [out] fails. A file that ends early or doesn't add up isn't
     *         an exception: it's {@link Result#UNREADABLE}.
     */
    static Result scrub(InputStream source, OutputStream out) throws IOException {
        // The scan copy reads ahead in chunks and hands back what follows the marker it stops at.
        PushbackInputStream in = new PushbackInputStream(source, SCAN_CHUNK);
        int first = in.read();
        int second = first < 0 ? -1 : in.read();
        if (first != 0xFF || second != SOI) return Result.NOT_JPEG;
        out.write(0xFF);
        out.write(SOI);
        boolean stripped = false;
        boolean exifSeen = false;
        boolean scanned = false;
        int marker = -1;
        try {
            while (true) {
                if (marker < 0) marker = nextMarker(in);
                if (marker == EOI) {
                    if (!scanned) return Result.UNREADABLE;
                    out.write(0xFF);
                    out.write(EOI);
                    // Anything after the end of the picture is another picture or a video. One byte
                    // says it's there; it's left out either way.
                    if (in.read() >= 0) stripped = true;
                    return stripped ? Result.STRIPPED : Result.NOTHING_TO_STRIP;
                }
                if (marker == SOI) return Result.UNREADABLE;
                if (marker == TEM || (marker >= 0xD0 && marker <= 0xD7)) {
                    out.write(0xFF);
                    out.write(marker);
                    marker = -1;
                    continue;
                }
                int length = readByte(in) << 8 | readByte(in);
                if (length < 2) return Result.UNREADABLE;
                byte[] payload = new byte[length - 2];
                readFully(in, payload);
                if (marker == APP1 && startsWith(payload, EXIF)) {
                    // The first Exif segment gives the orientation; a second one is dropped whole.
                    byte[] kept = exifSeen ? null : orientationOnly(payload);
                    exifSeen = true;
                    if (kept == null) {
                        stripped = true;
                    } else {
                        if (!Arrays.equals(kept, payload)) stripped = true;
                        writeSegment(out, APP1, kept);
                    }
                    marker = -1;
                    continue;
                }
                if (keeps(marker, payload)) {
                    writeSegment(out, marker, payload);
                } else {
                    stripped = true;
                }
                if (marker == SOS) {
                    scanned = true;
                    marker = copyScan(in, out);
                    if (marker < 0) {
                        // The file ends inside the picture data, as the original does. The
                        // metadata was all before it, so the copy is as good as the original.
                        return stripped ? Result.STRIPPED : Result.NOTHING_TO_STRIP;
                    }
                } else {
                    marker = -1;
                }
            }
        } catch (EOFException | Unreadable broken) {
            return Result.UNREADABLE;
        }
    }

    /** Segments that don't add up. Kept apart from a stream that fails, which the caller hears of. */
    private static final class Unreadable extends IOException {
        Unreadable(String what) {
            super(what);
        }
    }

    /** Whether a segment other than Exif goes into the copy. */
    private static boolean keeps(int marker, byte[] payload) {
        if (marker == APP0) return !startsWith(payload, JFXX);
        if (marker == APP2) return startsWith(payload, ICC_PROFILE);
        if (marker == APP14) return startsWith(payload, ADOBE);
        if (marker >= APP1 && marker <= APP15) return false;
        return marker != COM;
    }

    /** How much of a scan is read at once. Also the most the scan copy hands back after a marker. */
    static final int SCAN_CHUNK = 16 * 1024;

    /**
     * Copies a scan's compressed data, restart markers and stuffed bytes included, up to the next
     * marker. Returns that marker, or -1 when the file ends first. Fill bytes before a stuffed
     * byte, a restart marker or the marker it stops at are dropped, as they are before any marker.
     *
     * <p>The scan is most of a photo's bytes, so it's read a chunk at a time and every run without
     * a 0xFF is written in one call. A byte at a time, a 12 MP photo was millions of calls each
     * way. What follows the marker in the last chunk goes back to [in] for the next segment, and a
     * 0xFF at the end of a chunk is decided by the first byte of the next one.
     */
    private static int copyScan(PushbackInputStream in, OutputStream out) throws IOException {
        byte[] chunk = new byte[SCAN_CHUNK];
        // A 0xFF (and any fill bytes after it) read but not yet written: the next byte says what it is.
        boolean afterFF = false;
        while (true) {
            int count = in.read(chunk, 0, chunk.length);
            if (count < 0) {
                if (afterFF) out.write(0xFF);
                return -1;
            }
            int run = 0;
            for (int at = 0; at < count; at++) {
                int b = chunk[at] & 0xFF;
                if (afterFF) {
                    if (b == 0xFF) continue;
                    afterFF = false;
                    if (b == 0x00 || (b >= 0xD0 && b <= 0xD7)) {
                        out.write(0xFF);
                        out.write(b);
                        run = at + 1;
                        continue;
                    }
                    if (at + 1 < count) in.unread(chunk, at + 1, count - at - 1);
                    return b;
                }
                if (b == 0xFF) {
                    if (at > run) out.write(chunk, run, at - run);
                    afterFF = true;
                }
            }
            if (!afterFF && count > run) out.write(chunk, run, count - run);
        }
    }

    /** The marker after the 0xFF (and any fill bytes) the stream is at. */
    private static int nextMarker(InputStream in) throws IOException {
        if (readByte(in) != 0xFF) throw new Unreadable("no marker where one belongs");
        int marker = readByte(in);
        while (marker == 0xFF) marker = readByte(in);
        if (marker == 0x00) throw new Unreadable("a stuffed byte where a marker belongs");
        return marker;
    }

    /**
     * A new Exif payload holding only the orientation of [exif], in its byte order, or null when
     * it has no orientation this can read (then the photo shows as stored, as it would anyway).
     */
    static byte[] orientationOnly(byte[] exif) {
        int tiff = EXIF.length;
        if (exif.length < tiff + 8) return null;
        boolean little;
        if (exif[tiff] == 'I' && exif[tiff + 1] == 'I') little = true;
        else if (exif[tiff] == 'M' && exif[tiff + 1] == 'M') little = false;
        else return null;
        if (u16(exif, tiff + 2, little) != 42) return null;
        long ifd = u32(exif, tiff + 4, little);
        if (ifd < 8 || tiff + ifd + 2 > exif.length) return null;
        int start = tiff + (int) ifd;
        int count = u16(exif, start, little);
        int orientation = 0;
        for (int i = 0; i < count; i++) {
            int entry = start + 2 + 12 * i;
            if (entry + 12 > exif.length) return null;
            if (u16(exif, entry, little) != ORIENTATION_TAG) continue;
            int type = u16(exif, entry + 2, little);
            long values = u32(exif, entry + 4, little);
            if (values < 1) return null;
            if (type == 3) orientation = u16(exif, entry + 8, little);
            else if (type == 4) orientation = (int) Math.min(u32(exif, entry + 8, little), Integer.MAX_VALUE);
            break;
        }
        if (orientation < 1 || orientation > 8) return null;
        byte[] out = new byte[tiff + 8 + 2 + 12 + 4];
        System.arraycopy(EXIF, 0, out, 0, tiff);
        out[tiff] = out[tiff + 1] = (byte) (little ? 'I' : 'M');
        put16(out, tiff + 2, 42, little);
        put32(out, tiff + 4, 8, little);
        put16(out, tiff + 8, 1, little);
        put16(out, tiff + 10, ORIENTATION_TAG, little);
        put16(out, tiff + 12, 3, little);
        put32(out, tiff + 14, 1, little);
        put16(out, tiff + 18, orientation, little);
        // Two bytes of padding fill the value field, then a next-IFD offset of zero ends the list.
        return out;
    }

    private static void writeSegment(OutputStream out, int marker, byte[] payload) throws IOException {
        int length = payload.length + 2;
        out.write(0xFF);
        out.write(marker);
        out.write(length >> 8);
        out.write(length & 0xFF);
        out.write(payload);
    }

    private static int readByte(InputStream in) throws IOException {
        int b = in.read();
        if (b < 0) throw new EOFException();
        return b;
    }

    private static void readFully(InputStream in, byte[] into) throws IOException {
        int done = 0;
        while (done < into.length) {
            int got = in.read(into, done, into.length - done);
            if (got < 0) throw new EOFException();
            done += got;
        }
    }

    private static boolean startsWith(byte[] data, byte[] prefix) {
        if (data.length < prefix.length) return false;
        for (int i = 0; i < prefix.length; i++) {
            if (data[i] != prefix[i]) return false;
        }
        return true;
    }

    private static int u16(byte[] data, int at, boolean little) {
        int a = data[at] & 0xFF;
        int b = data[at + 1] & 0xFF;
        return little ? b << 8 | a : a << 8 | b;
    }

    private static long u32(byte[] data, int at, boolean little) {
        long high = u16(data, little ? at + 2 : at, little);
        long low = u16(data, little ? at : at + 2, little);
        return high << 16 | low;
    }

    private static void put16(byte[] data, int at, int value, boolean little) {
        byte high = (byte) (value >> 8);
        byte low = (byte) value;
        data[at] = little ? low : high;
        data[at + 1] = little ? high : low;
    }

    private static void put32(byte[] data, int at, long value, boolean little) {
        put16(data, little ? at + 2 : at, (int) (value >> 16) & 0xFFFF, little);
        put16(data, little ? at : at + 2, (int) value & 0xFFFF, little);
    }

    private static byte[] ascii(String text) {
        return text.getBytes(StandardCharsets.US_ASCII);
    }
}
