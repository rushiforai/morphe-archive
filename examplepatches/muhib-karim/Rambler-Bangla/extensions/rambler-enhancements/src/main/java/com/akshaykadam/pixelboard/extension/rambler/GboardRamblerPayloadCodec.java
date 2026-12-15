/*
 * Shared streaming Base64+GZIP payload codec and low-level UTF-8/binary helpers
 * for Rambler Bangla's embedded offline NLP tables.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package com.akshaykadam.pixelboard.extension.rambler;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.zip.GZIPInputStream;

/**
 * Streams chunked Base64+GZIP payloads straight into {@link GZIPInputStream} without allocating
 * intermediate compressed {@code byte[]} buffers during cold start.
 */
public final class GboardRamblerPayloadCodec {
    private static final String[] EMPTY_CHUNKS = new String[0];
    private static final byte[] B64_LUT = buildB64Lut();

    private GboardRamblerPayloadCodec() {}

    private static byte[] buildB64Lut() {
        byte[] t = new byte[128];
        Arrays.fill(t, (byte) -1);
        for (int i = 'A'; i <= 'Z'; i++) t[i] = (byte) (i - 'A');
        for (int i = 'a'; i <= 'z'; i++) t[i] = (byte) (i - 'a' + 26);
        for (int i = '0'; i <= '9'; i++) t[i] = (byte) (i - '0' + 52);
        t['+'] = 62;
        t['/'] = 63;
        return t;
    }

    /** Opens a zero-copy streaming Base64 decoder over chunked strings. */
    public static InputStream openBase64(String[] chunks) {
        return new ChunkedBase64InputStream(chunks);
    }

    /** Opens a streaming GZIP reader directly over chunked Base64 strings. */
    public static GZIPInputStream openGzip(String[] chunks, int bufferBytes) throws IOException {
        return new GZIPInputStream(new ChunkedBase64InputStream(chunks), Math.max(512, bufferBytes));
    }

    /** Streams and decompresses chunked Base64+GZIP payload directly into an uncompressed byte[]. */
    public static byte[] gunzipAll(String[] chunks, int initialCapacity) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream(Math.max(1024, initialCapacity));
        byte[] buf = new byte[8192];
        try (GZIPInputStream gis = openGzip(chunks, 8192)) {
            int n;
            while ((n = gis.read(buf)) >= 0) {
                if (n > 0) out.write(buf, 0, n);
            }
        }
        return out.toByteArray();
    }

    /** Fast pure-Java Base64 decoder returning raw bytes (zero Android API-level dependencies). */
    public static byte[] decodeBase64Chunks(String[] chunks) {
        if (chunks == null || chunks.length == 0) return new byte[0];
        int totalLen = 0;
        for (String c : chunks) {
            if (c != null) totalLen += c.length();
        }
        byte[] out = new byte[(totalLen * 3) / 4 + 4];
        int outPos = 0, bitBuf = 0, bits = 0;
        for (String chunk : chunks) {
            if (chunk == null) continue;
            int clen = chunk.length();
            for (int i = 0; i < clen; i++) {
                char ch = chunk.charAt(i);
                if (ch >= 128) continue;
                int v = B64_LUT[ch];
                if (v < 0) continue;
                bitBuf = (bitBuf << 6) | v;
                bits += 6;
                if (bits >= 8) {
                    bits -= 8;
                    out[outPos++] = (byte) (bitBuf >>> bits);
                }
            }
        }
        return Arrays.copyOf(out, outPos);
    }

    static int u16(byte[] b, int off) {
        return ((b[off] & 0xFF) << 8) | (b[off + 1] & 0xFF);
    }

    static int s32(byte[] b, int off) {
        return ((b[off] & 0xFF) << 24)
                | ((b[off + 1] & 0xFF) << 16)
                | ((b[off + 2] & 0xFF) << 8)
                | (b[off + 3] & 0xFF);
    }

    static float f32(byte[] b, int off) {
        return Float.intBitsToFloat(s32(b, off));
    }

    /** Encodes a Java String directly into a UTF-8 byte buffer starting at {@code pos}. */
    static int appendUtf8(byte[] buf, int pos, String s) {
        int n = s.length();
        for (int i = 0; i < n; i++) {
            char c = s.charAt(i);
            if (c < 0x80) {
                buf[pos++] = (byte) c;
            } else if (c < 0x800) {
                buf[pos++] = (byte) (0xC0 | (c >>> 6));
                buf[pos++] = (byte) (0x80 | (c & 0x3F));
            } else if (Character.isHighSurrogate(c)) {
                if (i + 1 < n && Character.isLowSurrogate(s.charAt(i + 1))) {
                    int cp = Character.toCodePoint(c, s.charAt(++i));
                    buf[pos++] = (byte) (0xF0 | (cp >>> 18));
                    buf[pos++] = (byte) (0x80 | ((cp >>> 12) & 0x3F));
                    buf[pos++] = (byte) (0x80 | ((cp >>> 6) & 0x3F));
                    buf[pos++] = (byte) (0x80 | (cp & 0x3F));
                } else {
                    buf[pos++] = 0x3F;
                }
            } else if (Character.isLowSurrogate(c)) {
                buf[pos++] = 0x3F;
            } else {
                buf[pos++] = (byte) (0xE0 | (c >>> 12));
                buf[pos++] = (byte) (0x80 | ((c >>> 6) & 0x3F));
                buf[pos++] = (byte) (0x80 | (c & 0x3F));
            }
        }
        return pos;
    }

    static HashSet<String> stringSet(String... items) {
        return new HashSet<>(Arrays.asList(items));
    }

    static HashMap<String, String> stringMap(String... kv) {
        HashMap<String, String> m = new HashMap<>(kv.length);
        for (int i = 0; i + 1 < kv.length; i += 2) m.put(kv[i], kv[i + 1]);
        return m;
    }

    static boolean isBengali(char c) {
        return c >= '\u0980' && c <= '\u09FF';
    }

    static boolean isBengaliDigit(char c) {
        return c >= '\u09E6' && c <= '\u09EF';
    }

    static boolean isBengaliWordChar(char c) {
        return (c >= '\u0980' && c <= '\u09FF'
                && !(c >= '\u09E6' && c <= '\u09EF')
                && c != '\u0964' && c != '\u0965' && c != '\u09F7')
                || c == '\u200C' || c == '\u200D';
    }

    static boolean isHyphen(char c) {
        return c == '-' || c == '\u2010' || c == '\u2011' || c == '\u2012'
                || c == '\u2013' || c == '\u2014' || c == '\u2212';
    }

    static boolean containsBengali(CharSequence s) {
        if (s == null) return false;
        for (int i = 0, n = s.length(); i < n; i++) {
            if (isBengali(s.charAt(i))) return true;
        }
        return false;
    }

    static boolean isAsciiLatin(char c) {
        return (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z');
    }

    private static final class ChunkedBase64InputStream extends InputStream {
        private final String[] chunks;
        private final byte[] one = new byte[1];
        private int chunkIdx;
        private int charIdx;
        private int bitBuf;
        private int bits;

        ChunkedBase64InputStream(String[] chunks) {
            this.chunks = chunks == null ? EMPTY_CHUNKS : chunks;
        }

        @Override
        public int read() {
            int n = read(one, 0, 1);
            return n < 0 ? -1 : (one[0] & 0xFF);
        }

        @Override
        public int read(byte[] dst, int off, int len) {
            if (dst == null) throw new NullPointerException();
            if (off < 0 || len < 0 || len > dst.length - off) throw new IndexOutOfBoundsException();
            if (len == 0) return 0;

            int written = 0;
            while (bits >= 8 && written < len) {
                bits -= 8;
                dst[off + written++] = (byte) (bitBuf >>> bits);
            }
            while (written < len && chunkIdx < chunks.length) {
                String chunk = chunks[chunkIdx];
                int clen = chunk == null ? 0 : chunk.length();
                while (charIdx < clen && written < len) {
                    char ch = chunk.charAt(charIdx++);
                    if (ch >= 128) continue;
                    int v = B64_LUT[ch];
                    if (v < 0) continue;
                    bitBuf = (bitBuf << 6) | v;
                    bits += 6;
                    if (bits >= 8) {
                        bits -= 8;
                        dst[off + written++] = (byte) (bitBuf >>> bits);
                    }
                }
                if (charIdx >= clen) {
                    chunkIdx++;
                    charIdx = 0;
                }
            }
            return written == 0 ? -1 : written;
        }
    }
}
