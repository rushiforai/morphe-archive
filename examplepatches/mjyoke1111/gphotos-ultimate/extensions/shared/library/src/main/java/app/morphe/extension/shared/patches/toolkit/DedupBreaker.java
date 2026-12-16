package app.morphe.extension.shared.patches.toolkit;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.zip.CRC32;

/** Appends lossless container-safe dedup-breaker tags for Storage Rescue / exporter workflows. */
public final class DedupBreaker {
    private static final byte[] PNG_SIG = {(byte) 137, 80, 78, 71, 13, 10, 26, 10};
    private static final byte[] PNG_IEND = {0, 0, 0, 0, 73, 69, 78, 68, (byte) 174, 66, 96, (byte) 130};

    private DedupBreaker() {}

    private static long be32(byte[] b, int o) {
        return ((b[o] & 0xFFL) << 24) | ((b[o + 1] & 0xFFL) << 16) | ((b[o + 2] & 0xFFL) << 8) | (b[o + 3] & 0xFFL);
    }

    private static long le32(byte[] b, int o) {
        return (b[o] & 0xFFL) | ((b[o + 1] & 0xFFL) << 8) | ((b[o + 2] & 0xFFL) << 16) | ((b[o + 3] & 0xFFL) << 24);
    }

    private static byte[] le32Bytes(long v) {
        return new byte[]{(byte) v, (byte) (v >>> 8), (byte) (v >>> 16), (byte) (v >>> 24)};
    }

    private static byte[] be32Bytes(long v) {
        return new byte[]{(byte) (v >>> 24), (byte) (v >>> 16), (byte) (v >>> 8), (byte) v};
    }

    public static boolean tag(File file, String token) throws IOException {
        byte[] hdr = new byte[12];
        int n;
        try (RandomAccessFile r = new RandomAccessFile(file, "r")) { n = r.read(hdr); }
        if (n >= 2 && (hdr[0] & 0xFF) == 0xFF && (hdr[1] & 0xFF) == 0xD8) return tagJpeg(file, token);
        if (n >= 6) {
            String s6 = new String(hdr, 0, 6, StandardCharsets.US_ASCII);
            if ("GIF87a".equals(s6) || "GIF89a".equals(s6)) return tagGif(file, token);
        }
        if (n < 8) return false;
        if (hdr[4] == 'f' && hdr[5] == 't' && hdr[6] == 'y' && hdr[7] == 'p') return tagIsoBmff(file, token);
        if (matches(hdr, PNG_SIG)) return tagPng(file, token);
        if (n >= 12 && hdr[0] == 'R' && hdr[1] == 'I' && hdr[2] == 'F' && hdr[3] == 'F'
                && hdr[8] == 'W' && hdr[9] == 'E' && hdr[10] == 'B' && hdr[11] == 'P') return tagWebp(file, token);
        if ((hdr[0] & 0xFF) == 0x1A && (hdr[1] & 0xFF) == 0x45 && (hdr[2] & 0xFF) == 0xDF && (hdr[3] & 0xFF) == 0xA3) {
            return tagEbml(file, token);
        }
        return false;
    }

    private static boolean matches(byte[] buf, byte[] prefix) {
        for (int i = 0; i < prefix.length; i++) if (buf[i] != prefix[i]) return false;
        return true;
    }

    private static boolean tagJpeg(File file, String token) throws IOException {
        long ins = 2;
        try (RandomAccessFile raf = new RandomAccessFile(file, "rw")) {
            while (true) {
                raf.seek(ins);
                if (raf.read() != 0xFF) return false;
                int marker;
                do { marker = raf.read(); } while (marker == 0xFF);
                if (marker < 0xC0 || marker == 0xD8 || marker == 0xD9 || (marker >= 0xD0 && marker <= 0xD7)) return false;
                if (raf.length() - raf.getFilePointer() < 2) return false;
                int len = raf.readUnsignedShort();
                if (len < 2 || len - 2 > raf.length() - raf.getFilePointer()) return false;
                if (marker < 0xE0 || marker > 0xEF) break;
                ins = raf.getFilePointer() + len - 2;
            }
            byte[] payload = token.getBytes(StandardCharsets.UTF_8);
            int pLen = Math.min(payload.length, 65533), segLen = pLen + 4;
            byte[] buf = new byte[65536];
            long origLen = raf.length(), pos = origLen;
            raf.setLength(origLen + segLen);
            while (pos > ins) {
                int sz = (int) Math.min(buf.length, pos - ins);
                pos -= sz;
                raf.seek(pos); raf.readFully(buf, 0, sz);
                raf.seek(pos + segLen); raf.write(buf, 0, sz);
            }
            raf.seek(ins);
            raf.write(0xFF); raf.write(0xFE); raf.writeShort(pLen + 2);
            raf.write(payload, 0, pLen);
            return true;
        }
    }

    private static boolean tagIsoBmff(File file, String token) throws IOException {
        long length;
        try (RandomAccessFile raf = new RandomAccessFile(file, "r")) {
            length = raf.length();
            for (long pos = 0; pos < length; ) {
                if (length - pos < 8) return false;
                raf.seek(pos);
                long sz = raf.readInt() & 0xFFFFFFFFL;
                raf.skipBytes(4);
                int hdr = 8;
                if (sz == 0) return false;
                if (sz == 1) {
                    if (length - pos < 16) return false;
                    sz = raf.readLong();
                    hdr = 16;
                }
                if (sz < hdr || sz > length - pos) return false;
                pos += sz;
            }
        }
        byte[] payload = token.getBytes(StandardCharsets.UTF_8);
        try (FileOutputStream out = new FileOutputStream(file, true)) {
            out.write(be32Bytes(8L + payload.length));
            out.write(new byte[]{'f', 'r', 'e', 'e'});
            out.write(payload);
        } catch (IOException e) {
            try (RandomAccessFile raf = new RandomAccessFile(file, "rw")) { raf.setLength(length); }
            throw e;
        }
        return true;
    }

    private static boolean tagPng(File file, String token) throws IOException {
        byte[] text = ("Comment\0" + token).getBytes(StandardCharsets.ISO_8859_1);
        byte[] type = {'t', 'E', 'X', 't'};
        CRC32 crc = new CRC32(); crc.update(type); crc.update(text);
        try (RandomAccessFile raf = new RandomAccessFile(file, "rw")) {
            long len = raf.length();
            if (len < PNG_SIG.length + PNG_IEND.length) return false;
            byte[] end = new byte[PNG_IEND.length];
            raf.seek(len - PNG_IEND.length); raf.readFully(end);
            if (!Arrays.equals(end, PNG_IEND)) return false;
            try {
                raf.setLength(len - PNG_IEND.length);
                raf.seek(len - PNG_IEND.length);
                raf.writeInt(text.length); raf.write(type); raf.write(text);
                raf.writeInt((int) crc.getValue()); raf.write(PNG_IEND);
            } catch (IOException e) {
                raf.setLength(len - PNG_IEND.length);
                raf.seek(len - PNG_IEND.length); raf.write(PNG_IEND);
                throw e;
            }
        }
        return true;
    }

    private static boolean tagGif(File file, String token) throws IOException {
        byte[] payload = token.getBytes(StandardCharsets.UTF_8);
        int subLen = Math.min(payload.length, 255);
        if (subLen <= 0) return false;
        try (RandomAccessFile raf = new RandomAccessFile(file, "rw")) {
            long len = raf.length();
            if (len < 14) return false;
            raf.seek(len - 1);
            if (raf.readUnsignedByte() != 0x3B) return false;
            try {
                raf.seek(len - 1);
                raf.write(0x21); raf.write(0xFE); raf.write(subLen);
                raf.write(payload, 0, subLen); raf.write(0x00); raf.write(0x3B);
            } catch (IOException e) {
                raf.setLength(len); raf.seek(len - 1); raf.write(0x3B);
                throw e;
            }
        }
        return true;
    }

    private static boolean tagWebp(File file, String token) throws IOException {
        byte[] payload = token.getBytes(StandardCharsets.UTF_8);
        if (payload.length == 0) return false;
        int pad = payload.length & 1;
        long chunkTotal = 8L + payload.length + pad;
        try (RandomAccessFile raf = new RandomAccessFile(file, "rw")) {
            long len = raf.length();
            if (len < 12) return false;
            byte[] hdr = new byte[12]; raf.seek(0); raf.readFully(hdr);
            long riff = le32(hdr, 4);
            if (riff + 8L != len) return false;
            byte[] ch = new byte[8];
            for (long pos = 12L; pos < len; ) {
                if (len - pos < 8L) return false;
                raf.seek(pos); raf.readFully(ch);
                long padded = le32(ch, 4) + (le32(ch, 4) & 1L);
                if (padded > len - (pos + 8L)) return false;
                pos += 8L + padded;
            }
            long newRiff = riff + chunkTotal;
            if (newRiff >= 0xFFFFFFFFL) return false;
            try {
                raf.seek(len);
                raf.write(new byte[]{'J', 'U', 'N', 'K'});
                raf.write(le32Bytes(payload.length));
                raf.write(payload);
                if (pad != 0) raf.write(0);
                raf.seek(4); raf.write(le32Bytes(newRiff));
            } catch (IOException e) {
                raf.setLength(len); raf.seek(4); raf.write(hdr, 4, 4);
                throw e;
            }
        }
        return true;
    }

    private static boolean tagEbml(File file, String token) throws IOException {
        byte[] payload = token.getBytes(StandardCharsets.UTF_8);
        int len = Math.min(payload.length, 126);
        if (len <= 0) return false;
        try (RandomAccessFile raf = new RandomAccessFile(file, "rw")) {
            long orig = raf.length();
            if (orig < 16) return false;
            try {
                raf.seek(orig); raf.write(0xEC); raf.write(0x80 | len); raf.write(payload, 0, len);
            } catch (IOException e) { raf.setLength(orig); throw e; }
        }
        return true;
    }

    /** Zero-copy streaming wrapper for ISO-BMFF media appending a trailing 'free' box if valid. */
    public static final class IsoBmffTaggingStream extends FilterOutputStream {
        private long pos, nextBoxStart;
        private final byte[] headerBuf = new byte[16];
        private int headerFilled;
        private boolean waitingForLargeSize, isIsoBmff, validBoxes = true;

        public IsoBmffTaggingStream(OutputStream out) { super(out); }

        @Override public void write(int b) throws IOException { write(new byte[]{(byte) b}, 0, 1); }

        @Override public void write(byte[] b, int off, int len) throws IOException {
            if (len <= 0) return;
            out.write(b, off, len);
            if (validBoxes) inspectRange(b, off, len);
            pos += len;
        }

        private void inspectRange(byte[] b, int off, int len) {
            long chunkStart = pos, chunkEnd = pos + len;
            while (validBoxes && nextBoxStart < chunkEnd) {
                int needed = waitingForLargeSize ? 16 : 8;
                long captureStart = nextBoxStart + headerFilled;
                if (captureStart >= chunkEnd) break;
                int avail = (int) Math.min(needed - headerFilled, chunkEnd - captureStart);
                System.arraycopy(b, off + (int) (captureStart - chunkStart), headerBuf, headerFilled, avail);
                headerFilled += avail;
                if (headerFilled < needed) break;

                if (nextBoxStart == 0L && !waitingForLargeSize) {
                    isIsoBmff = headerBuf[4] == 'f' && headerBuf[5] == 't' && headerBuf[6] == 'y' && headerBuf[7] == 'p';
                    if (!isIsoBmff) { validBoxes = false; break; }
                }
                if (!waitingForLargeSize) {
                    long sz32 = be32(headerBuf, 0);
                    if (sz32 == 0L || (sz32 != 1L && sz32 < 8L)) { validBoxes = false; break; }
                    if (sz32 == 1L) { waitingForLargeSize = true; continue; }
                    nextBoxStart += sz32; headerFilled = 0;
                } else {
                    long sz64 = (be32(headerBuf, 8) << 32) | be32(headerBuf, 12);
                    if (sz64 < 16L || sz64 > Long.MAX_VALUE - nextBoxStart) { validBoxes = false; break; }
                    nextBoxStart += sz64; headerFilled = 0; waitingForLargeSize = false;
                }
            }
        }

        public boolean appendTagIfValid(String token) throws IOException {
            if (!isIsoBmff || !validBoxes || waitingForLargeSize || headerFilled != 0 || nextBoxStart != pos || pos <= 0L) return false;
            byte[] payload = token.getBytes(StandardCharsets.UTF_8);
            out.write(be32Bytes(8L + payload.length));
            out.write(new byte[]{'f', 'r', 'e', 'e'});
            out.write(payload);
            pos += 8L + payload.length;
            return true;
        }
    }
}
