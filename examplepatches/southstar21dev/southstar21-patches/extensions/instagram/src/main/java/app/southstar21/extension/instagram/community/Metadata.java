package app.southstar21.extension.instagram.community;

import java.io.ByteArrayOutputStream;

/**
 * Takes what a picture says about itself out of a screenshot before it's sent: EXIF (where and
 * when it was taken, the phone), XMP, IPTC, comments and text chunks. The pixels aren't touched,
 * so nothing is lost the way saving it again would. PNG, JPEG and WebP, the kinds sent as they are.
 */
final class Metadata {
    private Metadata() {
    }

    /** {@code bytes} without its metadata, or null if it isn't a picture of {@code mime} this can read. */
    static byte[] strip(byte[] bytes, String mime) {
        try {
            if ("image/png".equals(mime)) return png(bytes);
            if ("image/jpeg".equals(mime)) return jpeg(bytes);
            if ("image/webp".equals(mime)) return webp(bytes);
        } catch (RuntimeException e) {
            // Cut short or malformed: not ours to guess at.
        }
        return null;
    }

    // region PNG

    private static final byte[] PNG_SIGNATURE = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1a, '\n'};
    /**
     * The chunks kept: the image itself, and what's needed to draw it right (transparency, color,
     * pixel size, animation). Text, EXIF, the time and anything unknown go.
     */
    private static final String[] PNG_KEPT = {"IHDR", "PLTE", "IDAT", "IEND", "tRNS", "gAMA", "cHRM", "sRGB",
            "iCCP", "sBIT", "bKGD", "pHYs", "acTL", "fcTL", "fdAT"};

    private static byte[] png(byte[] b) {
        for (int i = 0; i < PNG_SIGNATURE.length; i++) if (b[i] != PNG_SIGNATURE[i]) return null;
        ByteArrayOutputStream out = new ByteArrayOutputStream(b.length);
        out.write(b, 0, 8);
        int at = 8;
        while (true) {
            long length = u32(b, at);
            String type = new String(b, at + 4, 4, java.nio.charset.StandardCharsets.ISO_8859_1);
            long end = at + 12 + length;
            if (length > Integer.MAX_VALUE || end > b.length) return null;
            if (kept(type)) out.write(b, at, (int) (end - at));
            at = (int) end;
            if ("IEND".equals(type)) return out.toByteArray();
        }
    }

    private static boolean kept(String type) {
        for (String k : PNG_KEPT) if (k.equals(type)) return true;
        return false;
    }

    private static long u32(byte[] b, int at) {
        return ((b[at] & 0xffL) << 24) | ((b[at + 1] & 0xffL) << 16) | ((b[at + 2] & 0xffL) << 8) | (b[at + 3] & 0xffL);
    }

    // endregion

    // region JPEG

    private static byte[] jpeg(byte[] b) {
        if ((b[0] & 0xff) != 0xff || (b[1] & 0xff) != 0xd8) return null;
        ByteArrayOutputStream out = new ByteArrayOutputStream(b.length);
        out.write(b, 0, 2);
        int at = 2;
        while (true) {
            if ((b[at] & 0xff) != 0xff) return null;
            int marker = b[at + 1] & 0xff;
            if (marker == 0xff) {
                // Fill before a marker.
                at++;
                continue;
            }
            if (marker == 0xd9) {
                // The end. Anything after it (a second picture some cameras add) stays out.
                out.write(b, at, 2);
                return out.toByteArray();
            }
            if (marker == 0x01 || (marker >= 0xd0 && marker <= 0xd7)) {
                out.write(b, at, 2);
                at += 2;
                continue;
            }
            int length = ((b[at + 2] & 0xff) << 8) | (b[at + 3] & 0xff);
            int end = at + 2 + length;
            if (length < 2 || end > b.length) return null;
            if (keptSegment(b, at, marker, length)) out.write(b, at, end - at);
            at = end;
            if (marker == 0xda) {
                // The picture's data, up to the next marker that isn't part of it.
                int from = at;
                while (true) {
                    if ((b[at] & 0xff) == 0xff) {
                        int next = b[at + 1] & 0xff;
                        if (next != 0x00 && !(next >= 0xd0 && next <= 0xd7) && next != 0xff) break;
                    }
                    at++;
                }
                out.write(b, from, at - from);
            }
        }
    }

    /**
     * Whether a segment stays: everything but the APPn ones and comments, apart from JFIF (APP0),
     * the color profile (APP2 "ICC_PROFILE") and Adobe's color transform (APP14).
     */
    private static boolean keptSegment(byte[] b, int at, int marker, int length) {
        if (marker == 0xfe) return false;
        if (marker < 0xe0 || marker > 0xef) return true;
        if (marker == 0xe0 || marker == 0xee) return true;
        return marker == 0xe2 && length >= 14 && "ICC_PROFILE".equals(
                new String(b, at + 4, 11, java.nio.charset.StandardCharsets.ISO_8859_1));
    }

    // endregion

    // region WebP

    private static byte[] webp(byte[] b) {
        if (!"RIFF".equals(fourCc(b, 0)) || !"WEBP".equals(fourCc(b, 8))) return null;
        long riff = u32le(b, 4);
        int end = (int) Math.min(b.length, 8 + riff);
        ByteArrayOutputStream chunks = new ByteArrayOutputStream(b.length);
        int at = 12;
        while (at + 8 <= end) {
            String id = fourCc(b, at);
            long size = u32le(b, at + 4);
            long next = at + 8 + size + (size & 1);
            if (size > Integer.MAX_VALUE || at + 8 + size > end) return null;
            if (!"EXIF".equals(id) && !"XMP ".equals(id)) {
                byte[] chunk = java.util.Arrays.copyOfRange(b, at, (int) Math.min(next, end));
                // The header says which extra chunks follow: no EXIF (bit 3) or XMP (bit 2) any more.
                if ("VP8X".equals(id) && size >= 1) chunk[8] &= (byte) ~0x0c;
                chunks.write(chunk, 0, chunk.length);
            }
            at = (int) next;
        }
        byte[] body = chunks.toByteArray();
        ByteArrayOutputStream out = new ByteArrayOutputStream(body.length + 12);
        out.write('R');
        out.write('I');
        out.write('F');
        out.write('F');
        int size = body.length + 4;
        out.write(size & 0xff);
        out.write((size >> 8) & 0xff);
        out.write((size >> 16) & 0xff);
        out.write((size >> 24) & 0xff);
        out.write(b, 8, 4);
        out.write(body, 0, body.length);
        return out.toByteArray();
    }

    private static String fourCc(byte[] b, int at) {
        return new String(b, at, 4, java.nio.charset.StandardCharsets.ISO_8859_1);
    }

    private static long u32le(byte[] b, int at) {
        return (b[at] & 0xffL) | ((b[at + 1] & 0xffL) << 8) | ((b[at + 2] & 0xffL) << 16) | ((b[at + 3] & 0xffL) << 24);
    }

    // endregion
}
