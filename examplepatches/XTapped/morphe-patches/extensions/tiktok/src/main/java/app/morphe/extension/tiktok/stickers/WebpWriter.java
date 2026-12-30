package app.morphe.extension.tiktok.stickers;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads/writes animated WebP containers using only the framework.
 *
 * <p>Portions adapted from Sticker Search's WebpWriter (MIT License, Copyright (c) 2026 Kris Garg).
 */
final class WebpWriter {
    static final int SIDE = 512;
    static final int MAX_ANIMATED_BYTES = 500_000;
    static final int MIN_FRAME_MS = 8;
    static final int MAX_TOTAL_MS = 10_000;

    static final int FLAG_ANIMATION = 0x02;
    static final int FLAG_EXIF = 0x08;
    static final int FLAG_ALPHA = 0x10;

    private WebpWriter() {}

    static final class Frame {
        final byte[] data;
        int durationMs;

        Frame(byte[] data, int durationMs) {
            this.data = data;
            this.durationMs = durationMs;
        }
    }

    static final class Verdict {
        final int width;
        final int height;
        final int frames;
        final int bytes;
        final List<String> problems;

        Verdict(int width, int height, int frames, int bytes, List<String> problems) {
            this.width = width;
            this.height = height;
            this.frames = frames;
            this.bytes = bytes;
            this.problems = problems;
        }

        boolean ok() {
            return problems.isEmpty();
        }

        boolean moving() {
            return frames > 1;
        }
    }

    static Verdict check(byte[] b) {
        List<String> problems = new ArrayList<>();
        WebpFrames.Parsed parsed = WebpFrames.parse(b);
        int[] size = parsed != null ? new int[]{parsed.width, parsed.height} : stillSize(b);
        int frames = parsed != null ? parsed.frames.size() : 1;
        if (size == null) {
            problems.add("not a WebP");
            return new Verdict(0, 0, 0, b == null ? 0 : b.length, problems);
        }
        if (size[0] != SIDE || size[1] != SIDE) {
            problems.add(size[0] + "x" + size[1] + ", not " + SIDE + "x" + SIDE);
        }
        if (frames > 1) {
            if (b.length > MAX_ANIMATED_BYTES) problems.add("over animated size limit");
            if (parsed == null) {
                problems.add("animation could not be parsed");
            } else {
                if (!parsed.hasAnim || !parsed.loopPresent) problems.add("animation header is missing");
                else if (parsed.loopCount != 0) problems.add("animation does not loop forever");
                int shortest = Integer.MAX_VALUE;
                int total = 0;
                for (WebpFrames.FrameInfo frame : parsed.frames) {
                    shortest = Math.min(shortest, frame.durationMs);
                    total += frame.durationMs;
                }
                if (shortest < MIN_FRAME_MS) problems.add("a frame shorter than " + MIN_FRAME_MS + " ms");
                if (total > MAX_TOTAL_MS) problems.add("animation is longer than " + MAX_TOTAL_MS + " ms");
            }
        }
        return new Verdict(size[0], size[1], frames, b == null ? 0 : b.length, problems);
    }

    /** The canvas of a still WebP in any of its three layouts. */
    static int[] stillSize(byte[] b) {
        if (b == null || b.length < 30 || !isTag(b, 0, "RIFF") || !isTag(b, 8, "WEBP")) return null;
        if (isTag(b, 12, "VP8X")) return new int[]{1 + u24(b, 24), 1 + u24(b, 27)};
        if (isTag(b, 12, "VP8 ")) return new int[]{u16(b, 26) & 0x3fff, u16(b, 28) & 0x3fff};
        if (isTag(b, 12, "VP8L")) {
            long bits = u32(b, 21) & 0xffffffffL;
            return new int[]{(int) ((bits & 0x3fff) + 1), (int) (((bits >>> 14) & 0x3fff) + 1)};
        }
        return null;
    }

    /** Keeps every frame at least 8 ms and scales long loops down to fit 10 s. */
    static int[] legalDurations(int[] durations) {
        int n = durations.length;
        int[] out = new int[n];
        long sum = 0;
        for (int i = 0; i < n; i++) {
            out[i] = Math.max(durations[i], MIN_FRAME_MS);
            sum += out[i];
        }
        if (sum <= MAX_TOTAL_MS) return out;
        boolean[] held = new boolean[n];
        while (true) {
            int free = 0;
            long heldCount = 0;
            long freeSum = 0;
            for (int i = 0; i < n; i++) {
                if (held[i]) heldCount++;
                else {
                    free++;
                    freeSum += out[i];
                }
            }
            long room = MAX_TOTAL_MS - heldCount * MIN_FRAME_MS;
            if (free == 0 || room <= 0) break;
            boolean anyTooShort = false;
            for (int i = 0; i < n; i++) {
                if (held[i]) continue;
                if (freeSum > 0 && out[i] * room / freeSum < MIN_FRAME_MS) {
                    held[i] = true;
                    out[i] = MIN_FRAME_MS;
                    anyTooShort = true;
                }
            }
            if (anyTooShort) continue;
            for (int i = 0; i < n; i++) {
                if (!held[i] && freeSum > 0) out[i] = (int) (out[i] * room / freeSum);
            }
            break;
        }
        return out;
    }

    /**
     * The image chunks of a still WebP (as Android's encoder writes), ready to sit inside an ANMF.
     */
    static byte[] frameData(byte[] still) {
        if (still == null || still.length < 20 || !isTag(still, 0, "RIFF") || !isTag(still, 8, "WEBP")) {
            return null;
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream(still.length);
        int pos = 12;
        while (pos + 8 <= still.length) {
            String name = tag(still, pos);
            int length = u32(still, pos + 4);
            if (length < 0 || length > still.length - pos - 8) return null;
            if ("ALPH".equals(name) || "VP8 ".equals(name) || "VP8L".equals(name)) {
                out.write(still, pos, 8 + length);
                if ((length & 1) == 1) out.write(0);
            }
            pos += 8 + length + (length & 1);
        }
        byte[] data = out.toByteArray();
        return data.length == 0 ? null : data;
    }

    static int assembledSize(List<Frame> frames) {
        int size = 12 + 18 + 14;
        for (Frame frame : frames) {
            size += 24 + frame.data.length + (frame.data.length & 1);
        }
        return size;
    }

    /**
     * Builds an endlessly looping animated WebP. Every frame covers the whole canvas and replaces
     * the previous one (no blending), which also makes each frame independently decodable.
     */
    static byte[] assemble(int width, int height, List<Frame> frames, byte[] exif) {
        int size = assembledSize(frames) + (exif == null ? 0 : 8 + exif.length + (exif.length & 1));
        ByteArrayOutputStream out = new ByteArrayOutputStream(size);
        writeAscii(out, "RIFF");
        le32(out, size - 8);
        writeAscii(out, "WEBP");
        writeAscii(out, "VP8X");
        le32(out, 10);
        out.write(FLAG_ANIMATION | FLAG_ALPHA | (exif != null ? FLAG_EXIF : 0));
        le24(out, 0);
        le24(out, width - 1);
        le24(out, height - 1);
        writeAscii(out, "ANIM");
        le32(out, 6);
        le32(out, 0); // transparent background
        out.write(0);
        out.write(0); // loop forever
        for (Frame frame : frames) {
            writeAscii(out, "ANMF");
            le32(out, 16 + frame.data.length);
            le24(out, 0); // frame x
            le24(out, 0); // frame y
            le24(out, width - 1);
            le24(out, height - 1);
            le24(out, frame.durationMs);
            out.write(0x02); // replace, do not blend over previous frame
            out.write(frame.data, 0, frame.data.length);
            if ((frame.data.length & 1) == 1) out.write(0);
        }
        if (exif != null) {
            writeAscii(out, "EXIF");
            le32(out, exif.length);
            out.write(exif, 0, exif.length);
            if ((exif.length & 1) == 1) out.write(0);
        }
        return out.toByteArray();
    }

    /** The body of the first chunk called {@code name}, or null. */
    static byte[] chunk(byte[] b, String name) {
        if (b == null || b.length < 12 || !isTag(b, 0, "RIFF") || !isTag(b, 8, "WEBP")) return null;
        int pos = 12;
        while (pos + 8 <= b.length) {
            int length = u32(b, pos + 4);
            if (length < 0 || length > b.length - pos - 8) return null;
            if (name.equals(tag(b, pos))) {
                byte[] out = new byte[length];
                System.arraycopy(b, pos + 8, out, 0, length);
                return out;
            }
            pos += 8 + length + (length & 1);
        }
        return null;
    }

    /**
     * The same WebP with its EXIF block removed or replaced, still or animated. All other chunks
     * are copied byte for byte and the RIFF length / VP8X EXIF flag are updated.
     */
    static byte[] replaceExif(byte[] b, byte[] exif) {
        if (b == null || b.length < 20 || !isTag(b, 0, "RIFF") || !isTag(b, 8, "WEBP")) return b;
        if (!isTag(b, 12, "VP8X")) return b;
        ByteArrayOutputStream out = new ByteArrayOutputStream(b.length + (exif == null ? 0 : exif.length) + 16);
        writeAscii(out, "RIFF");
        le32(out, 0);
        writeAscii(out, "WEBP");
        int pos = 12;
        while (pos + 8 <= b.length) {
            String name = tag(b, pos);
            int length = u32(b, pos + 4);
            if (length < 0 || length > b.length - pos - 8) break;
            int padded = length + (length & 1);
            if ("VP8X".equals(name)) {
                out.write(b, pos, 8);
                int flags = b[pos + 8] & 0xff;
                out.write(exif != null ? (flags | FLAG_EXIF) : (flags & ~FLAG_EXIF));
                if (length > 0) out.write(b, pos + 9, Math.min(length - 1, padded - 1));
                if ((length & 1) == 1) out.write(0);
            } else if (!"EXIF".equals(name)) {
                int copy = Math.min(8 + padded, b.length - pos);
                out.write(b, pos, copy);
            }
            pos += 8 + padded;
        }
        if (exif != null) {
            writeAscii(out, "EXIF");
            le32(out, exif.length);
            out.write(exif, 0, exif.length);
            if ((exif.length & 1) == 1) out.write(0);
        }
        byte[] bytes = out.toByteArray();
        int riff = bytes.length - 8;
        bytes[4] = (byte) riff;
        bytes[5] = (byte) (riff >>> 8);
        bytes[6] = (byte) (riff >>> 16);
        bytes[7] = (byte) (riff >>> 24);
        return bytes;
    }

    /** Returns true when a frame chunk list carries an alpha-bearing chunk. */
    static boolean frameDataHasAlpha(byte[] data) {
        if (data == null || data.length < 8) return false;
        int pos = 0;
        while (pos + 8 <= data.length) {
            String name = tag(data, pos);
            int length = u32(data, pos + 4);
            if (length < 0 || length > data.length - pos - 8) return false;
            if ("ALPH".equals(name) || "VP8L".equals(name)) return true;
            pos += 8 + length + (length & 1);
        }
        return false;
    }

    private static boolean isTag(byte[] b, int at, String value) {
        return at >= 0 && at + 4 <= b.length && value.equals(tag(b, at));
    }

    private static String tag(byte[] b, int at) {
        return new String(b, at, 4, StandardCharsets.US_ASCII);
    }

    private static int u16(byte[] b, int at) {
        return (b[at] & 0xff) | ((b[at + 1] & 0xff) << 8);
    }

    private static int u24(byte[] b, int at) {
        return (b[at] & 0xff) | ((b[at + 1] & 0xff) << 8) | ((b[at + 2] & 0xff) << 16);
    }

    private static int u32(byte[] b, int at) {
        return u24(b, at) | ((b[at + 3] & 0xff) << 24);
    }

    private static void writeAscii(ByteArrayOutputStream out, String value) {
        byte[] bytes = value.getBytes(StandardCharsets.US_ASCII);
        out.write(bytes, 0, bytes.length);
    }

    private static void le24(ByteArrayOutputStream out, int value) {
        out.write(value & 0xff);
        out.write((value >>> 8) & 0xff);
        out.write((value >>> 16) & 0xff);
    }

    private static void le32(ByteArrayOutputStream out, int value) {
        le24(out, value);
        out.write((value >>> 24) & 0xff);
    }
}
