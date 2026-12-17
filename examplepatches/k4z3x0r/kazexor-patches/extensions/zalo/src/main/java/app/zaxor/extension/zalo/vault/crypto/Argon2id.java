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
 * Argon2id, version 0x13 (RFC 9106). Lanes are computed one after another on the calling thread,
 * which gives the same output as a parallel implementation. Memory use is {@code memoryKiB} KiB.
 * Checked against the RFC 9106 test vector in the unit tests.
 */
public final class Argon2id {
    private Argon2id() { }

    private static final int VERSION = 0x13;
    private static final int TYPE_ID = 2;
    private static final int SYNC_POINTS = 4;
    private static final int BLOCK_WORDS = 128;
    private static final int ADDRESSES_IN_BLOCK = 128;

    public static byte[] hash(byte[] password, byte[] salt, int iterations, int memoryKiB, int lanes, int tagLength) {
        return hash(password, salt, new byte[0], new byte[0], iterations, memoryKiB, lanes, tagLength);
    }

    public static byte[] hash(byte[] password, byte[] salt, byte[] secret, byte[] associated,
            int iterations, int memoryKiB, int lanes, int tagLength) {
        // Tham số khôi phục lấy từ tệp bên ngoài. Kiểm tra trước khi nhân hoặc cấp phát.
        if (lanes < 1 || lanes > 16 || iterations < 1 || iterations > 10
                || tagLength < 4 || tagLength > 64 || memoryKiB > 65536 || memoryKiB < 8 * lanes) {
            throw new IllegalArgumentException("invalid Argon2 parameters");
        }
        int blocks = memoryKiB - memoryKiB % (SYNC_POINTS * lanes);
        int laneLength = blocks / lanes;
        int segmentLength = laneLength / SYNC_POINTS;

        Blake2b h0Digest = new Blake2b(64);
        h0Digest.updateInt(lanes);
        h0Digest.updateInt(tagLength);
        h0Digest.updateInt(memoryKiB);
        h0Digest.updateInt(iterations);
        h0Digest.updateInt(VERSION);
        h0Digest.updateInt(TYPE_ID);
        h0Digest.updateInt(password.length);
        h0Digest.update(password);
        h0Digest.updateInt(salt.length);
        h0Digest.update(salt);
        h0Digest.updateInt(secret.length);
        h0Digest.update(secret);
        h0Digest.updateInt(associated.length);
        h0Digest.update(associated);
        byte[] h0 = h0Digest.digest();

        long[][] memory = new long[blocks][];
        byte[] seed = new byte[72];
        System.arraycopy(h0, 0, seed, 0, 64);
        for (int lane = 0; lane < lanes; lane++) {
            for (int column = 0; column < 2; column++) {
                writeInt(seed, 64, column);
                writeInt(seed, 68, lane);
                memory[lane * laneLength + column] = toWords(longHash(1024, seed));
            }
        }
        for (int index = 0; index < blocks; index++) {
            if (memory[index] == null) memory[index] = new long[BLOCK_WORDS];
        }

        long[] scratch = new long[BLOCK_WORDS];
        long[] scratchR = new long[BLOCK_WORDS];
        for (int pass = 0; pass < iterations; pass++) {
            for (int slice = 0; slice < SYNC_POINTS; slice++) {
                for (int lane = 0; lane < lanes; lane++) {
                    fillSegment(memory, pass, lane, slice, lanes, laneLength, segmentLength, blocks, iterations,
                        scratch, scratchR);
                }
            }
        }

        long[] last = memory[laneLength - 1].clone();
        for (int lane = 1; lane < lanes; lane++) {
            long[] block = memory[lane * laneLength + laneLength - 1];
            for (int word = 0; word < BLOCK_WORDS; word++) last[word] ^= block[word];
        }
        return longHash(tagLength, toBytes(last));
    }

    private static void fillSegment(long[][] memory, int pass, int lane, int slice, int lanes, int laneLength,
            int segmentLength, int blocks, int iterations, long[] scratch, long[] scratchR) {
        boolean independent = pass == 0 && slice < SYNC_POINTS / 2;
        long[] zero = null;
        long[] input = null;
        long[] address = null;
        if (independent) {
            zero = new long[BLOCK_WORDS];
            input = new long[BLOCK_WORDS];
            address = new long[BLOCK_WORDS];
            input[0] = pass;
            input[1] = lane;
            input[2] = slice;
            input[3] = blocks;
            input[4] = iterations;
            input[5] = TYPE_ID;
        }
        int start = 0;
        if (pass == 0 && slice == 0) {
            start = 2;
            if (independent) nextAddresses(zero, input, address, scratch, scratchR);
        }
        int current = lane * laneLength + slice * segmentLength + start;
        int previous = current % laneLength == 0 ? current + laneLength - 1 : current - 1;
        for (int index = start; index < segmentLength; index++, current++, previous++) {
            if (current % laneLength == 1) previous = current - 1;
            long pseudoRandom;
            if (independent) {
                if (index % ADDRESSES_IN_BLOCK == 0) nextAddresses(zero, input, address, scratch, scratchR);
                pseudoRandom = address[index % ADDRESSES_IN_BLOCK];
            } else {
                pseudoRandom = memory[previous][0];
            }
            int referenceLane = (int) ((pseudoRandom >>> 32) % lanes);
            if (pass == 0 && slice == 0) referenceLane = lane;
            int referenceIndex = indexAlpha(pass, slice, index, pseudoRandom & 0xFFFFFFFFL, referenceLane == lane,
                laneLength, segmentLength);
            long[] reference = memory[laneLength * referenceLane + referenceIndex];
            fillBlock(memory[previous], reference, memory[current], pass != 0, scratch, scratchR);
        }
    }

    private static int indexAlpha(int pass, int slice, int index, long pseudoRandom, boolean sameLane,
            int laneLength, int segmentLength) {
        long areaSize;
        if (pass == 0) {
            if (slice == 0) {
                areaSize = index - 1;
            } else if (sameLane) {
                areaSize = (long) slice * segmentLength + index - 1;
            } else {
                areaSize = (long) slice * segmentLength + (index == 0 ? -1 : 0);
            }
        } else if (sameLane) {
            areaSize = laneLength - segmentLength + index - 1;
        } else {
            areaSize = laneLength - segmentLength + (index == 0 ? -1 : 0);
        }
        long relative = (pseudoRandom * pseudoRandom) >>> 32;
        relative = areaSize - 1 - ((areaSize * relative) >>> 32);
        long startPosition = 0;
        if (pass != 0) startPosition = slice == SYNC_POINTS - 1 ? 0 : (long) (slice + 1) * segmentLength;
        return (int) ((startPosition + relative) % laneLength);
    }

    private static void nextAddresses(long[] zero, long[] input, long[] address, long[] scratch, long[] scratchR) {
        input[6]++;
        fillBlock(zero, input, address, false, scratch, scratchR);
        fillBlock(zero, address, address, false, scratch, scratchR);
    }

    /** next = G(prev, ref) (xor next when {@code withXor}). {@code next} may alias {@code ref}. */
    private static void fillBlock(long[] previous, long[] reference, long[] next, boolean withXor,
            long[] tmp, long[] r) {
        for (int word = 0; word < BLOCK_WORDS; word++) r[word] = previous[word] ^ reference[word];
        System.arraycopy(r, 0, tmp, 0, BLOCK_WORDS);
        if (withXor) {
            for (int word = 0; word < BLOCK_WORDS; word++) tmp[word] ^= next[word];
        }
        for (int row = 0; row < 8; row++) {
            int base = 16 * row;
            round(r, base, base + 1, base + 2, base + 3, base + 4, base + 5, base + 6, base + 7,
                base + 8, base + 9, base + 10, base + 11, base + 12, base + 13, base + 14, base + 15);
        }
        for (int column = 0; column < 8; column++) {
            int base = 2 * column;
            round(r, base, base + 1, base + 16, base + 17, base + 32, base + 33, base + 48, base + 49,
                base + 64, base + 65, base + 80, base + 81, base + 96, base + 97, base + 112, base + 113);
        }
        for (int word = 0; word < BLOCK_WORDS; word++) next[word] = tmp[word] ^ r[word];
    }

    private static void round(long[] v, int v0, int v1, int v2, int v3, int v4, int v5, int v6, int v7,
            int v8, int v9, int v10, int v11, int v12, int v13, int v14, int v15) {
        gb(v, v0, v4, v8, v12);
        gb(v, v1, v5, v9, v13);
        gb(v, v2, v6, v10, v14);
        gb(v, v3, v7, v11, v15);
        gb(v, v0, v5, v10, v15);
        gb(v, v1, v6, v11, v12);
        gb(v, v2, v7, v8, v13);
        gb(v, v3, v4, v9, v14);
    }

    private static void gb(long[] v, int a, int b, int c, int d) {
        v[a] = v[a] + v[b] + 2 * (v[a] & 0xFFFFFFFFL) * (v[b] & 0xFFFFFFFFL);
        v[d] = Long.rotateRight(v[d] ^ v[a], 32);
        v[c] = v[c] + v[d] + 2 * (v[c] & 0xFFFFFFFFL) * (v[d] & 0xFFFFFFFFL);
        v[b] = Long.rotateRight(v[b] ^ v[c], 24);
        v[a] = v[a] + v[b] + 2 * (v[a] & 0xFFFFFFFFL) * (v[b] & 0xFFFFFFFFL);
        v[d] = Long.rotateRight(v[d] ^ v[a], 16);
        v[c] = v[c] + v[d] + 2 * (v[c] & 0xFFFFFFFFL) * (v[d] & 0xFFFFFFFFL);
        v[b] = Long.rotateRight(v[b] ^ v[c], 63);
    }

    /** H' of RFC 9106 section 3.3. */
    static byte[] longHash(int length, byte[] input) {
        byte[] prefix = new byte[4];
        writeInt(prefix, 0, length);
        if (length <= 64) return Blake2b.hash(length, prefix, input);
        byte[] out = new byte[length];
        byte[] v = Blake2b.hash(64, prefix, input);
        System.arraycopy(v, 0, out, 0, 32);
        int written = 32;
        int r = (length + 31) / 32 - 2;
        for (int index = 2; index <= r; index++) {
            v = Blake2b.hash(64, v);
            System.arraycopy(v, 0, out, written, 32);
            written += 32;
        }
        v = Blake2b.hash(length - 32 * r, v);
        System.arraycopy(v, 0, out, written, v.length);
        return out;
    }

    private static long[] toWords(byte[] bytes) {
        long[] words = new long[BLOCK_WORDS];
        for (int word = 0; word < BLOCK_WORDS; word++) words[word] = Blake2b.readLong(bytes, word * 8);
        return words;
    }

    private static byte[] toBytes(long[] words) {
        byte[] bytes = new byte[words.length * 8];
        for (int word = 0; word < words.length; word++) {
            long value = words[word];
            for (int shift = 0; shift < 8; shift++) bytes[word * 8 + shift] = (byte) (value >>> (8 * shift));
        }
        return bytes;
    }

    private static void writeInt(byte[] target, int offset, int value) {
        target[offset] = (byte) value;
        target[offset + 1] = (byte) (value >>> 8);
        target[offset + 2] = (byte) (value >>> 16);
        target[offset + 3] = (byte) (value >>> 24);
    }
}
