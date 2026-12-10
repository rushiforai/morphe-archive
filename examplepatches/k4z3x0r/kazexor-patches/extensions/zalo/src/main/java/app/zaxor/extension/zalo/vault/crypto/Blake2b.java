/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.vault.crypto;

/**
 * Unkeyed BLAKE2b (RFC 7693) with a variable digest length of 1..64 bytes. Only what Argon2 needs;
 * no salt or personalization.
 */
final class Blake2b {
    private static final long[] IV = {
        0x6a09e667f3bcc908L, 0xbb67ae8584caa73bL, 0x3c6ef372fe94f82bL, 0xa54ff53a5f1d36f1L,
        0x510e527fade682d1L, 0x9b05688c2b3e6c1fL, 0x1f83d9abfb41bd6bL, 0x5be0cd19137e2179L,
    };

    private static final byte[][] SIGMA = {
        { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15 },
        { 14, 10, 4, 8, 9, 15, 13, 6, 1, 12, 0, 2, 11, 7, 5, 3 },
        { 11, 8, 12, 0, 5, 2, 15, 13, 10, 14, 3, 6, 7, 1, 9, 4 },
        { 7, 9, 3, 1, 13, 12, 11, 14, 2, 6, 5, 10, 4, 0, 15, 8 },
        { 9, 0, 5, 7, 2, 4, 10, 15, 14, 1, 11, 12, 6, 8, 3, 13 },
        { 2, 12, 6, 10, 0, 11, 8, 3, 4, 13, 7, 5, 15, 14, 1, 9 },
        { 12, 5, 1, 15, 14, 13, 4, 10, 0, 7, 6, 3, 9, 2, 8, 11 },
        { 13, 11, 7, 14, 12, 1, 3, 9, 5, 0, 15, 4, 8, 6, 2, 10 },
        { 6, 15, 14, 9, 11, 3, 0, 8, 12, 2, 13, 7, 1, 4, 10, 5 },
        { 10, 2, 8, 4, 7, 6, 1, 5, 15, 11, 9, 14, 3, 12, 13, 0 },
    };

    private final long[] h = new long[8];
    private final long[] m = new long[16];
    private final long[] v = new long[16];
    private final byte[] buffer = new byte[128];
    private final int outLength;
    private int bufferLength;
    private long counter;

    Blake2b(int outLength) {
        if (outLength < 1 || outLength > 64) throw new IllegalArgumentException("BLAKE2b length " + outLength);
        this.outLength = outLength;
        System.arraycopy(IV, 0, h, 0, 8);
        h[0] ^= 0x01010000L ^ outLength;
    }

    void update(byte[] data) {
        update(data, 0, data.length);
    }

    void update(byte[] data, int offset, int length) {
        while (length > 0) {
            if (bufferLength == 128) {
                counter += 128;
                compress(buffer, 0, false);
                bufferLength = 0;
            }
            int take = Math.min(128 - bufferLength, length);
            System.arraycopy(data, offset, buffer, bufferLength, take);
            bufferLength += take;
            offset += take;
            length -= take;
        }
    }

    void updateInt(int value) {
        update(new byte[] { (byte) value, (byte) (value >>> 8), (byte) (value >>> 16), (byte) (value >>> 24) });
    }

    byte[] digest() {
        counter += bufferLength;
        for (int index = bufferLength; index < 128; index++) buffer[index] = 0;
        compress(buffer, 0, true);
        byte[] out = new byte[outLength];
        for (int index = 0; index < outLength; index++) {
            out[index] = (byte) (h[index >>> 3] >>> (8 * (index & 7)));
        }
        return out;
    }

    static byte[] hash(int outLength, byte[]... parts) {
        Blake2b digest = new Blake2b(outLength);
        for (byte[] part : parts) digest.update(part);
        return digest.digest();
    }

    private void compress(byte[] block, int offset, boolean last) {
        for (int index = 0; index < 16; index++) m[index] = readLong(block, offset + index * 8);
        System.arraycopy(h, 0, v, 0, 8);
        System.arraycopy(IV, 0, v, 8, 8);
        v[12] ^= counter;
        // Messages never exceed 2^64 bytes here, so the high counter word stays zero.
        if (last) v[14] = ~v[14];
        for (int round = 0; round < 12; round++) {
            byte[] s = SIGMA[round % 10];
            g(0, 4, 8, 12, m[s[0]], m[s[1]]);
            g(1, 5, 9, 13, m[s[2]], m[s[3]]);
            g(2, 6, 10, 14, m[s[4]], m[s[5]]);
            g(3, 7, 11, 15, m[s[6]], m[s[7]]);
            g(0, 5, 10, 15, m[s[8]], m[s[9]]);
            g(1, 6, 11, 12, m[s[10]], m[s[11]]);
            g(2, 7, 8, 13, m[s[12]], m[s[13]]);
            g(3, 4, 9, 14, m[s[14]], m[s[15]]);
        }
        for (int index = 0; index < 8; index++) h[index] ^= v[index] ^ v[index + 8];
    }

    private void g(int a, int b, int c, int d, long x, long y) {
        v[a] = v[a] + v[b] + x;
        v[d] = Long.rotateRight(v[d] ^ v[a], 32);
        v[c] = v[c] + v[d];
        v[b] = Long.rotateRight(v[b] ^ v[c], 24);
        v[a] = v[a] + v[b] + y;
        v[d] = Long.rotateRight(v[d] ^ v[a], 16);
        v[c] = v[c] + v[d];
        v[b] = Long.rotateRight(v[b] ^ v[c], 63);
    }

    static long readLong(byte[] data, int offset) {
        return (data[offset] & 0xFFL)
            | (data[offset + 1] & 0xFFL) << 8
            | (data[offset + 2] & 0xFFL) << 16
            | (data[offset + 3] & 0xFFL) << 24
            | (data[offset + 4] & 0xFFL) << 32
            | (data[offset + 5] & 0xFFL) << 40
            | (data[offset + 6] & 0xFFL) << 48
            | (data[offset + 7] & 0xFFL) << 56;
    }
}
