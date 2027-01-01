package dev.cliplink.extension.sync;

import java.io.ByteArrayOutputStream;
import java.util.Arrays;

/** Builds tiny image headers by hand. The bytes are not full images. Only headers are valid. */
final class TestImages {
    static final String DEVICE_A = "mfrggzdfmztwq2lknnwg23tpoa";
    static final String DEVICE_B = "nbswy3dpeb3w64tmmqqq2ylsnu";

    private TestImages() {
    }

    static byte[] png(int width, int height) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        write(out, 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A);
        be32(out, 13);
        write(out, 'I', 'H', 'D', 'R');
        be32(out, width);
        be32(out, height);
        write(out, 8, 6, 0, 0, 0); // depth, color type, compression, filter, interlace
        be32(out, 0); // CRC is not checked by the header parser.
        return out.toByteArray();
    }

    static byte[] jpeg(int width, int height, int sofMarker) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        write(out, 0xFF, 0xD8);
        // APP0 segment with 14 bytes of data (length 16).
        write(out, 0xFF, 0xE0, 0x00, 0x10, 'J', 'F', 'I', 'F', 0, 1, 1, 0, 0, 1, 0, 1, 0, 0);
        // A DHT segment before the frame header. 0xC4 is not a frame marker.
        write(out, 0xFF, 0xC4, 0x00, 0x04, 0x00, 0x00);
        write(out, 0xFF, sofMarker, 0x00, 0x11, 8);
        write(out, height >> 8, height & 0xFF, width >> 8, width & 0xFF);
        write(out, 3, 1, 0x22, 0, 2, 0x11, 1, 3, 0x11, 1);
        write(out, 0xFF, 0xD9);
        return out.toByteArray();
    }

    static byte[] gif(int width, int height) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        write(out, 'G', 'I', 'F', '8', '9', 'a');
        write(out, width & 0xFF, width >> 8, height & 0xFF, height >> 8);
        write(out, 0, 0, 0);
        return out.toByteArray();
    }

    static byte[] webpLossy(int width, int height) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        riff(out, 4 + 8 + 10);
        write(out, 'V', 'P', '8', ' ');
        le32(out, 10);
        write(out, 0x10, 0x02, 0x00, 0x9D, 0x01, 0x2A);
        write(out, width & 0xFF, (width >> 8) & 0x3F, height & 0xFF, (height >> 8) & 0x3F);
        return out.toByteArray();
    }

    static byte[] webpLossless(int width, int height) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        riff(out, 4 + 8 + 5);
        write(out, 'V', 'P', '8', 'L');
        le32(out, 5);
        long bits = (width - 1) | ((long) (height - 1) << 14);
        write(out, 0x2F, (int) (bits & 0xFF), (int) ((bits >> 8) & 0xFF),
                (int) ((bits >> 16) & 0xFF), (int) ((bits >> 24) & 0xFF));
        return out.toByteArray();
    }

    static byte[] webpExtended(int width, int height) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        riff(out, 4 + 8 + 10);
        write(out, 'V', 'P', '8', 'X');
        le32(out, 10);
        write(out, 0x10, 0, 0, 0);
        le24(out, width - 1);
        le24(out, height - 1);
        return out.toByteArray();
    }

    /** The same bytes padded with zero bytes up to {@code total} length. */
    static byte[] padTo(byte[] header, int total) {
        if (total < header.length) {
            throw new IllegalArgumentException("total is smaller than the header");
        }
        return Arrays.copyOf(header, total);
    }

    static byte[] cut(byte[] data, int length) {
        return Arrays.copyOf(data, length);
    }

    private static void riff(ByteArrayOutputStream out, int size) {
        write(out, 'R', 'I', 'F', 'F');
        le32(out, size);
        write(out, 'W', 'E', 'B', 'P');
    }

    private static void write(ByteArrayOutputStream out, int... bytes) {
        for (int b : bytes) {
            out.write(b);
        }
    }

    private static void be32(ByteArrayOutputStream out, int v) {
        write(out, v >>> 24, (v >>> 16) & 0xFF, (v >>> 8) & 0xFF, v & 0xFF);
    }

    private static void le32(ByteArrayOutputStream out, int v) {
        write(out, v & 0xFF, (v >>> 8) & 0xFF, (v >>> 16) & 0xFF, (v >>> 24) & 0xFF);
    }

    private static void le24(ByteArrayOutputStream out, int v) {
        write(out, v & 0xFF, (v >>> 8) & 0xFF, (v >>> 16) & 0xFF);
    }
}
