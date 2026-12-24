package app.morphe.extension.shared.patches.privacy;

import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Lossless binary JPEG metadata scrubber for Clean Share.
 * Removes EXIF (GPS, device model, serials, timestamps, thumbnails), XMP, IPTC/APP13,
 * COM comments, non-ICC APP2 blobs (MPF), and trailing Motion Photo MP4 data after EOI,
 * while optionally preserving a minimal single-tag EXIF Orientation segment (2..8).
 */
public final class CleanShareScrubber {
    private static final int MAX_SEGMENT_BYTES = 16 * 1024 * 1024;

    private CleanShareScrubber() {}

    public static boolean isJpegHeader(byte[] header, int len) {
        return header != null && len >= 3
                && (header[0] & 0xFF) == 0xFF
                && (header[1] & 0xFF) == 0xD8
                && (header[2] & 0xFF) == 0xFF;
    }

    /**
     * Losslessly scrubs metadata segments from a JPEG stream into {@code out}.
     *
     * @return {@code true} if valid JPEG markers up to EOI were scrubbed; {@code false} if input was not JPEG.
     */
    public static boolean scrubJpeg(InputStream in, OutputStream out) throws IOException {
        if (in == null || out == null) return false;
        int b0 = in.read();
        int b1 = in.read();
        if (b0 != 0xFF || b1 != 0xD8) {
            return false;
        }
        out.write(0xFF);
        out.write(0xD8);

        boolean orientationEmitted = false;
        while (true) {
            int markerPrefix = in.read();
            if (markerPrefix == -1) {
                throw new EOFException("Unexpected EOF before SOS");
            }
            while (markerPrefix != 0xFF) {
                markerPrefix = in.read();
                if (markerPrefix == -1) throw new EOFException("Unexpected EOF skipping padding");
            }
            int marker;
            do {
                marker = in.read();
                if (marker == -1) throw new EOFException("Unexpected EOF reading marker");
            } while (marker == 0xFF);

            if (marker == 0xD9) { // EOI before SOS
                out.write(0xFF);
                out.write(0xD9);
                return true;
            }
            if (marker == 0x00 || (marker >= 0xD0 && marker <= 0xD7)) {
                out.write(0xFF);
                out.write(marker);
                continue;
            }

            int lenHi = in.read();
            int lenLo = in.read();
            if (lenHi == -1 || lenLo == -1) {
                throw new EOFException("Truncated JPEG segment length");
            }
            int segLen = (lenHi << 8) | lenLo;
            if (segLen < 2 || segLen > MAX_SEGMENT_BYTES) {
                throw new IOException("Invalid JPEG segment length: " + segLen);
            }
            byte[] payload = readExact(in, segLen - 2);

            if (marker == 0xDA) {
                // Start of Scan: emit SOS header, then copy entropy scan up to primary EOI (FF D9),
                // discarding any trailing Motion Photo / embedded video data appended after EOI.
                out.write(0xFF);
                out.write(0xDA);
                out.write(lenHi);
                out.write(lenLo);
                out.write(payload);
                copyScanUntilEoi(in, out);
                out.flush();
                return true;
            }

            if (marker == 0xE1) { // APP1: Exif or XMP
                if (!orientationEmitted && isExifPayload(payload)) {
                    int orientation = extractExifOrientation(payload);
                    if (orientation >= 2 && orientation <= 8) {
                        writeMinimalOrientationApp1(out, orientation);
                        orientationEmitted = true;
                    }
                }
                continue;
            }

            if (marker == 0xED || marker == 0xFE) { // APP13 (IPTC) or COM
                continue;
            }

            if (marker >= 0xE2 && marker <= 0xEF) {
                // Keep ICC color profile in APP2; strip XMP extensions, Adobe APP14? Keep Adobe APP14 (0xEE)
                // if present so CMYK/YCCK transforms stay accurate; drop MPF/GDepth/Samsung/Motion APP markers.
                boolean keep = (marker == 0xE2 && isIccProfilePayload(payload)) || marker == 0xEE;
                if (!keep) continue;
            }

            out.write(0xFF);
            out.write(marker);
            out.write(lenHi);
            out.write(lenLo);
            out.write(payload);
        }
    }

    private static void copyScanUntilEoi(InputStream in, OutputStream out) throws IOException {
        byte[] buf = new byte[16384];
        boolean pendingFf = false;
        int n;
        while ((n = in.read(buf)) != -1) {
            for (int i = 0; i < n; i++) {
                int v = buf[i] & 0xFF;
                if (pendingFf) {
                    if (v == 0xFF) {
                        out.write(0xFF);
                        // Keep pendingFf = true for fill bytes
                        continue;
                    }
                    if (v == 0xD9) {
                        out.write(0xFF);
                        out.write(0xD9);
                        return; // Stop cleanly right after EOI (strips Motion Photo MP4 trailer).
                    }
                    out.write(0xFF);
                    out.write(v);
                    pendingFf = false;
                } else {
                    if (v == 0xFF) {
                        pendingFf = true;
                    } else {
                        out.write(v);
                    }
                }
            }
        }
        if (pendingFf) {
            out.write(0xFF);
        }
    }

    private static byte[] readExact(InputStream in, int len) throws IOException {
        byte[] data = new byte[len];
        int off = 0;
        while (off < len) {
            int r = in.read(data, off, len - off);
            if (r < 0) throw new EOFException("Unexpected EOF reading JPEG segment");
            off += r;
        }
        return data;
    }

    private static boolean isExifPayload(byte[] payload) {
        return payload.length >= 6
                && payload[0] == 'E' && payload[1] == 'x' && payload[2] == 'i'
                && payload[3] == 'f' && payload[4] == 0 && payload[5] == 0;
    }

    private static boolean isIccProfilePayload(byte[] payload) {
        if (payload.length < 12) return false;
        String hdr = new String(payload, 0, 11, StandardCharsets.US_ASCII);
        return "ICC_PROFILE".equals(hdr);
    }

    static int extractExifOrientation(byte[] payload) {
        if (!isExifPayload(payload) || payload.length < 14) return 1;
        int tiffStart = 6;
        boolean littleEndian;
        if (payload[tiffStart] == 'I' && payload[tiffStart + 1] == 'I') {
            littleEndian = true;
        } else if (payload[tiffStart] == 'M' && payload[tiffStart + 1] == 'M') {
            littleEndian = false;
        } else {
            return 1;
        }
        if (readU16(payload, tiffStart + 2, littleEndian) != 0x002A) return 1;
        long ifd0Off = readU32(payload, tiffStart + 4, littleEndian);
        if (ifd0Off < 8 || tiffStart + ifd0Off + 2 > payload.length) return 1;
        int ifdStart = (int) (tiffStart + ifd0Off);
        int entryCount = readU16(payload, ifdStart, littleEndian);
        int pos = ifdStart + 2;
        for (int i = 0; i < entryCount && pos + 12 <= payload.length; i++, pos += 12) {
            int tag = readU16(payload, pos, littleEndian);
            if (tag == 0x0112) {
                int type = readU16(payload, pos + 2, littleEndian);
                long count = readU32(payload, pos + 4, littleEndian);
                if (type == 3 && count == 1) {
                    int val = readU16(payload, pos + 8, littleEndian);
                    return (val >= 1 && val <= 8) ? val : 1;
                }
            }
        }
        return 1;
    }

    private static void writeMinimalOrientationApp1(OutputStream out, int orientation) throws IOException {
        ByteArrayOutputStream app1 = new ByteArrayOutputStream(32);
        // "Exif\0\0" + Big-Endian MM TIFF header + 1 IFD0 entry (Tag 0x0112 SHORT Orientation)
        app1.write(new byte[]{'E', 'x', 'i', 'f', 0, 0});
        app1.write(new byte[]{'M', 'M', 0, 0x2A, 0, 0, 0, 8}); // IFD0 at offset 8
        app1.write(new byte[]{0, 1});                             // 1 entry
        app1.write(new byte[]{0x01, 0x12});                       // Tag 0x0112 (Orientation)
        app1.write(new byte[]{0, 3});                             // Type SHORT (3)
        app1.write(new byte[]{0, 0, 0, 1});                       // Count 1
        app1.write(new byte[]{0, (byte) orientation, 0, 0});      // Value (left-aligned in 4 bytes)
        app1.write(new byte[]{0, 0, 0, 0});                       // Next IFD = 0
        byte[] body = app1.toByteArray();
        int segLen = body.length + 2;
        out.write(0xFF);
        out.write(0xE1);
        out.write((segLen >>> 8) & 0xFF);
        out.write(segLen & 0xFF);
        out.write(body);
    }

    private static int readU16(byte[] b, int off, boolean le) {
        int b0 = b[off] & 0xFF;
        int b1 = b[off + 1] & 0xFF;
        return le ? (b0 | (b1 << 8)) : ((b0 << 8) | b1);
    }

    private static long readU32(byte[] b, int off, boolean le) {
        long b0 = b[off] & 0xFFL;
        long b1 = b[off + 1] & 0xFFL;
        long b2 = b[off + 2] & 0xFFL;
        long b3 = b[off + 3] & 0xFFL;
        return le ? (b0 | (b1 << 8) | (b2 << 16) | (b3 << 24))
                  : ((b0 << 24) | (b1 << 16) | (b2 << 8) | b3);
    }
}
