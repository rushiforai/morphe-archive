package dev.cliplink.extension.sync;

/**
 * Mime type and size of an encoded image, read from its header bytes.
 *
 * <p>The parser never decodes pixels. It supports PNG, JPEG, GIF and WebP (VP8, VP8L and VP8X).
 * It reads only inside the given array. A truncated or unknown header gives an error.
 */
public final class ImageHeader {
    /** The header is unknown, truncated, or has sizes outside the limits. */
    public static final class FormatException extends Exception {
        private static final long serialVersionUID = 1L;

        public FormatException(String message) {
            super(message);
        }
    }

    public final String mime;
    public final int width;
    public final int height;

    private ImageHeader(String mime, int width, int height) {
        this.mime = mime;
        this.width = width;
        this.height = height;
    }

    public static ImageHeader parse(byte[] data) throws FormatException {
        return parse(data, data == null ? 0 : data.length);
    }

    /** Reads the header from the first {@code length} bytes of {@code data}. */
    public static ImageHeader parse(byte[] data, int length) throws FormatException {
        if (data == null || length < 0 || length > data.length) {
            throw new FormatException("no data");
        }
        ImageHeader header;
        if (isPng(data, length)) {
            header = parsePng(data, length);
        } else if (isJpeg(data, length)) {
            header = parseJpeg(data, length);
        } else if (isGif(data, length)) {
            header = parseGif(data, length);
        } else if (isWebp(data, length)) {
            header = parseWebp(data, length);
        } else {
            throw new FormatException("unknown image format");
        }
        if (!ImageLimits.isValidDimensions(header.width, header.height)) {
            throw new FormatException("image size outside the limits");
        }
        return header;
    }

    // ---- PNG ----

    private static boolean isPng(byte[] d, int n) {
        return n >= 8 && (d[0] & 0xFF) == 0x89 && d[1] == 'P' && d[2] == 'N' && d[3] == 'G'
                && d[4] == 0x0D && d[5] == 0x0A && d[6] == 0x1A && d[7] == 0x0A;
    }

    private static ImageHeader parsePng(byte[] d, int n) throws FormatException {
        // 8 bytes signature, 4 bytes length, 4 bytes "IHDR", 4 bytes width, 4 bytes height.
        if (n < 24) {
            throw new FormatException("truncated PNG header");
        }
        if (be32(d, 8) != 13 || d[12] != 'I' || d[13] != 'H' || d[14] != 'D' || d[15] != 'R') {
            throw new FormatException("PNG has no IHDR chunk first");
        }
        long width = be32u(d, 16);
        long height = be32u(d, 20);
        return build(ImageLimits.MIME_PNG, width, height);
    }

    // ---- JPEG ----

    private static boolean isJpeg(byte[] d, int n) {
        return n >= 3 && (d[0] & 0xFF) == 0xFF && (d[1] & 0xFF) == 0xD8 && (d[2] & 0xFF) == 0xFF;
    }

    private static ImageHeader parseJpeg(byte[] d, int n) throws FormatException {
        int pos = 2;
        while (true) {
            // Find the next marker: 0xFF followed by a non-0xFF byte. 0xFF bytes can pad.
            while (pos < n && (d[pos] & 0xFF) != 0xFF) {
                pos++;
            }
            while (pos < n && (d[pos] & 0xFF) == 0xFF) {
                pos++;
            }
            if (pos >= n) {
                throw new FormatException("JPEG has no frame header");
            }
            int marker = d[pos] & 0xFF;
            pos++;
            if (marker == 0x00 || marker == 0x01 || (marker >= 0xD0 && marker <= 0xD8)) {
                continue; // Stuffed byte or a marker without a length.
            }
            if (marker == 0xD9 || marker == 0xDA) {
                throw new FormatException("JPEG has no frame header before the scan");
            }
            if (pos + 2 > n) {
                throw new FormatException("truncated JPEG segment");
            }
            int segmentLength = ((d[pos] & 0xFF) << 8) | (d[pos + 1] & 0xFF);
            if (segmentLength < 2) {
                throw new FormatException("bad JPEG segment length");
            }
            boolean isFrame = marker >= 0xC0 && marker <= 0xCF
                    && marker != 0xC4 && marker != 0xC8 && marker != 0xCC;
            if (isFrame) {
                // length(2) precision(1) height(2) width(2)
                if (segmentLength < 8 || pos + 7 > n) {
                    throw new FormatException("truncated JPEG frame header");
                }
                long height = ((d[pos + 3] & 0xFF) << 8) | (d[pos + 4] & 0xFF);
                long width = ((d[pos + 5] & 0xFF) << 8) | (d[pos + 6] & 0xFF);
                return build(ImageLimits.MIME_JPEG, width, height);
            }
            pos += segmentLength;
        }
    }

    // ---- GIF ----

    private static boolean isGif(byte[] d, int n) {
        return n >= 6 && d[0] == 'G' && d[1] == 'I' && d[2] == 'F' && d[3] == '8'
                && (d[4] == '7' || d[4] == '9') && d[5] == 'a';
    }

    private static ImageHeader parseGif(byte[] d, int n) throws FormatException {
        if (n < 10) {
            throw new FormatException("truncated GIF header");
        }
        long width = le16(d, 6);
        long height = le16(d, 8);
        return build(ImageLimits.MIME_GIF, width, height);
    }

    // ---- WebP ----

    private static boolean isWebp(byte[] d, int n) {
        return n >= 12 && d[0] == 'R' && d[1] == 'I' && d[2] == 'F' && d[3] == 'F'
                && d[8] == 'W' && d[9] == 'E' && d[10] == 'B' && d[11] == 'P';
    }

    private static ImageHeader parseWebp(byte[] d, int n) throws FormatException {
        if (n < 20) {
            throw new FormatException("truncated WebP header");
        }
        String fourcc = "" + (char) d[12] + (char) d[13] + (char) d[14] + (char) d[15];
        // The payload of the first chunk starts at byte 20.
        if ("VP8 ".equals(fourcc)) {
            // frame tag(3) start code 9D 01 2A (3) width(2) height(2). Sizes use 14 bits.
            if (n < 30) {
                throw new FormatException("truncated WebP VP8 header");
            }
            if ((d[23] & 0xFF) != 0x9D || (d[24] & 0xFF) != 0x01 || (d[25] & 0xFF) != 0x2A) {
                throw new FormatException("bad WebP VP8 start code");
            }
            long width = le16(d, 26) & 0x3FFF;
            long height = le16(d, 28) & 0x3FFF;
            return build(ImageLimits.MIME_WEBP, width, height);
        }
        if ("VP8L".equals(fourcc)) {
            // signature 0x2F, then 14 bits (width - 1) and 14 bits (height - 1).
            if (n < 25) {
                throw new FormatException("truncated WebP VP8L header");
            }
            if ((d[20] & 0xFF) != 0x2F) {
                throw new FormatException("bad WebP VP8L signature");
            }
            long bits = (d[21] & 0xFFL) | ((d[22] & 0xFFL) << 8)
                    | ((d[23] & 0xFFL) << 16) | ((d[24] & 0xFFL) << 24);
            long width = (bits & 0x3FFF) + 1;
            long height = ((bits >>> 14) & 0x3FFF) + 1;
            return build(ImageLimits.MIME_WEBP, width, height);
        }
        if ("VP8X".equals(fourcc)) {
            // flags(1) reserved(3) canvas width - 1 (3 bytes) canvas height - 1 (3 bytes)
            if (n < 30) {
                throw new FormatException("truncated WebP VP8X header");
            }
            long width = le24(d, 24) + 1;
            long height = le24(d, 27) + 1;
            return build(ImageLimits.MIME_WEBP, width, height);
        }
        throw new FormatException("unknown WebP chunk");
    }

    // ---- helpers ----

    private static ImageHeader build(String mime, long width, long height) throws FormatException {
        if (!ImageLimits.isValidDimensions(width, height)) {
            throw new FormatException("image size outside the limits");
        }
        return new ImageHeader(mime, (int) width, (int) height);
    }

    private static int be32(byte[] d, int p) {
        return ((d[p] & 0xFF) << 24) | ((d[p + 1] & 0xFF) << 16)
                | ((d[p + 2] & 0xFF) << 8) | (d[p + 3] & 0xFF);
    }

    private static long be32u(byte[] d, int p) {
        return be32(d, p) & 0xFFFFFFFFL;
    }

    private static int le16(byte[] d, int p) {
        return (d[p] & 0xFF) | ((d[p + 1] & 0xFF) << 8);
    }

    private static int le24(byte[] d, int p) {
        return (d[p] & 0xFF) | ((d[p + 1] & 0xFF) << 8) | ((d[p + 2] & 0xFF) << 16);
    }
}
