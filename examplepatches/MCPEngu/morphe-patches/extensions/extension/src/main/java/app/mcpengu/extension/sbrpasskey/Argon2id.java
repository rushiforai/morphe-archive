package app.mcpengu.extension.sbrpasskey;

import java.util.Arrays;

/**
 * Self-contained pure-Java implementation of RFC 9106 Argon2id (with RFC 7693 BLAKE2b).
 *
 * <p>Zero external dependencies so it can be embedded directly in the extension bundle and
 * verified byte-for-byte against RFC 9106 test vectors on JVM and Android ART.
 */
public final class Argon2id {
    private static final int ARGON2_VERSION = 0x13;
    private static final int ARGON2_TYPE_ID = 2;
    private static final int SYNC_POINTS = 4;
    private static final int BLOCK_QWORDS = 128;
    private static final int BLOCK_BYTES = 1024;

    private static final long[] BLAKE2B_IV = {
        0x6a09e667f3bcc908L, 0xbb67ae8584caa73bL,
        0x3c6ef372fe94f82bL, 0xa54ff53a5f1d36f1L,
        0x510e527fade682d1L, 0x9b05688c2b3e6c1fL,
        0x1f83d9abfb41bd6bL, 0x5be0cd19137e2179L
    };

    private static final int[][] BLAKE2B_SIGMA = {
        { 0,  1,  2,  3,  4,  5,  6,  7,  8,  9, 10, 11, 12, 13, 14, 15},
        {14, 10,  4,  8,  9, 15, 13,  6,  1, 12,  0,  2, 11,  7,  5,  3},
        {11,  8, 12,  0,  5,  2, 15, 13, 10, 14,  3,  6,  7,  1,  9,  4},
        { 7,  9,  3,  1, 13, 12, 11, 14,  2,  6,  5, 10,  4,  0, 15,  8},
        { 9,  0,  5,  7,  2,  4, 10, 15, 14,  1, 11, 12,  6,  8,  3, 13},
        { 2, 12,  6, 10,  0, 11,  8,  3,  4, 13,  7,  5, 15, 14,  1,  9},
        {12,  5,  1, 15, 14, 13,  4, 10,  0,  7,  6,  3,  9,  2,  8, 11},
        {13, 11,  7, 14, 12,  1,  3,  9,  5,  0, 15,  4,  8,  6,  2, 10},
        { 6, 15, 14,  9, 11,  3,  0,  8, 12,  2, 13,  7,  1,  4, 10,  5},
        {10,  2,  8,  4,  7,  6,  1,  5, 15, 11,  9, 14,  3, 12, 13,  0},
        { 0,  1,  2,  3,  4,  5,  6,  7,  8,  9, 10, 11, 12, 13, 14, 15},
        {14, 10,  4,  8,  9, 15, 13,  6,  1, 12,  0,  2, 11,  7,  5,  3}
    };

    private Argon2id() {}

    public static byte[] deriveKey(
            byte[] password,
            byte[] salt,
            int memoryKiB,
            int iterations,
            int parallelism,
            int hashLength) {
        return deriveKey(password, salt, null, null, memoryKiB, iterations, parallelism, hashLength);
    }

    public static byte[] deriveKey(
            byte[] password,
            byte[] salt,
            byte[] secret,
            byte[] associatedData,
            int memoryKiB,
            int iterations,
            int parallelism,
            int hashLength) {
        if (parallelism < 1) throw new IllegalArgumentException("parallelism must be >= 1");
        if (iterations < 1) throw new IllegalArgumentException("iterations must be >= 1");
        if (hashLength < 4) throw new IllegalArgumentException("hashLength must be >= 4");
        if (memoryKiB < 8L * parallelism) {
            throw new IllegalArgumentException("memoryKiB must be >= 8 * parallelism");
        }

        byte[] p = password != null ? password : new byte[0];
        byte[] s = salt != null ? salt : new byte[0];
        byte[] k = secret != null ? secret : new byte[0];
        byte[] x = associatedData != null ? associatedData : new byte[0];

        int segmentLength = memoryKiB / (SYNC_POINTS * parallelism);
        int laneLength = segmentLength * SYNC_POINTS;
        int memoryBlocks = laneLength * parallelism;
        if ((long) memoryBlocks * BLOCK_QWORDS > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("memoryKiB too large");
        }

        byte[] h0 = computeH0(p, s, k, x, parallelism, hashLength, memoryKiB, iterations);
        long[] memory = new long[memoryBlocks * BLOCK_QWORDS];
        long[] rBlock = new long[BLOCK_QWORDS];
        long[] zBlock = new long[BLOCK_QWORDS];
        long[] addrInput = new long[BLOCK_QWORDS];
        long[] addrBlock = new long[BLOCK_QWORDS];
        byte[] hPrimeInput = new byte[64 + 8];
        byte[] blockBytes = new byte[BLOCK_BYTES];

        try {
            System.arraycopy(h0, 0, hPrimeInput, 0, 64);
            for (int lane = 0; lane < parallelism; lane++) {
                writeLe32(hPrimeInput, 64, 0);
                writeLe32(hPrimeInput, 68, lane);
                hPrime(hPrimeInput, 72, blockBytes, BLOCK_BYTES);
                bytesToLongs(blockBytes, 0, memory, (lane * laneLength) * BLOCK_QWORDS, BLOCK_QWORDS);

                writeLe32(hPrimeInput, 64, 1);
                writeLe32(hPrimeInput, 68, lane);
                hPrime(hPrimeInput, 72, blockBytes, BLOCK_BYTES);
                bytesToLongs(blockBytes, 0, memory, (lane * laneLength + 1) * BLOCK_QWORDS, BLOCK_QWORDS);
            }

            for (int pass = 0; pass < iterations; pass++) {
                for (int slice = 0; slice < SYNC_POINTS; slice++) {
                    for (int lane = 0; lane < parallelism; lane++) {
                        boolean dataIndependent = (pass == 0 && slice < 2);
                        int startIndex = (pass == 0 && slice == 0) ? 2 : 0;
                        int addrCounter = 0;
                        if (dataIndependent && startIndex > 0) {
                            addrCounter = 1;
                            generateAddressBlock(
                                    pass, lane, slice, memoryBlocks, iterations,
                                    addrCounter, addrInput, addrBlock, rBlock, zBlock);
                        }

                        for (int index = startIndex; index < segmentLength; index++) {
                            int currIndex = slice * segmentLength + index;
                            int prevIndex = (currIndex == 0) ? (laneLength - 1) : (currIndex - 1);
                            int currOffset = (lane * laneLength + currIndex) * BLOCK_QWORDS;
                            int prevOffset = (lane * laneLength + prevIndex) * BLOCK_QWORDS;

                            long pseudoRand;
                            if (dataIndependent) {
                                int mod = index & (BLOCK_QWORDS - 1);
                                if (mod == 0) {
                                    addrCounter++;
                                    generateAddressBlock(
                                            pass, lane, slice, memoryBlocks, iterations,
                                            addrCounter, addrInput, addrBlock, rBlock, zBlock);
                                }
                                pseudoRand = addrBlock[mod];
                            } else {
                                pseudoRand = memory[prevOffset];
                            }

                            long j1 = pseudoRand & 0xFFFFFFFFL;
                            long j2 = (pseudoRand >>> 32) & 0xFFFFFFFFL;
                            int refLane = (pass == 0 && slice == 0)
                                    ? lane
                                    : (parallelism == 1 ? 0 : (int) (j2 % parallelism));

                            long refAreaSize;
                            if (pass == 0) {
                                if (refLane == lane) {
                                    refAreaSize = (long) slice * segmentLength + index - 1L;
                                } else {
                                    refAreaSize = (long) slice * segmentLength + (index == 0 ? -1L : 0L);
                                }
                            } else {
                                if (refLane == lane) {
                                    refAreaSize = (long) laneLength - segmentLength + index - 1L;
                                } else {
                                    refAreaSize = (long) laneLength - segmentLength + (index == 0 ? -1L : 0L);
                                }
                            }

                            long relPos = (j1 * j1) >>> 32;
                            relPos = refAreaSize - 1L - ((refAreaSize * relPos) >>> 32);
                            long startPos = (pass == 0 || slice == SYNC_POINTS - 1)
                                    ? 0L
                                    : (long) (slice + 1) * segmentLength;
                            long sum = startPos + relPos;
                            int refIndex = (int) (sum >= laneLength ? sum - laneLength : sum);
                            int refOffset = (refLane * laneLength + refIndex) * BLOCK_QWORDS;

                            fillBlock(
                                    memory, prevOffset, refOffset, currOffset,
                                    pass > 0, rBlock, zBlock);
                        }
                    }
                }
            }

            long[] finalBlock = rBlock;
            int firstLastOffset = (laneLength - 1) * BLOCK_QWORDS;
            System.arraycopy(memory, firstLastOffset, finalBlock, 0, BLOCK_QWORDS);
            for (int lane = 1; lane < parallelism; lane++) {
                int lastOffset = (lane * laneLength + laneLength - 1) * BLOCK_QWORDS;
                for (int i = 0; i < BLOCK_QWORDS; i++) {
                    finalBlock[i] ^= memory[lastOffset + i];
                }
            }
            longsToBytes(finalBlock, 0, blockBytes, 0, BLOCK_QWORDS);
            byte[] out = new byte[hashLength];
            hPrime(blockBytes, BLOCK_BYTES, out, hashLength);
            return out;
        } finally {
            Arrays.fill(h0, (byte) 0);
            Arrays.fill(memory, 0L);
            Arrays.fill(rBlock, 0L);
            Arrays.fill(zBlock, 0L);
            Arrays.fill(addrInput, 0L);
            Arrays.fill(addrBlock, 0L);
            Arrays.fill(hPrimeInput, (byte) 0);
            Arrays.fill(blockBytes, (byte) 0);
        }
    }

    private static void generateAddressBlock(
            int pass,
            int lane,
            int slice,
            int memoryBlocks,
            int iterations,
            int counter,
            long[] addrInput,
            long[] addrBlock,
            long[] rBlock,
            long[] zBlock) {
        Arrays.fill(addrInput, 0L);
        addrInput[0] = pass & 0xFFFFFFFFL;
        addrInput[1] = lane & 0xFFFFFFFFL;
        addrInput[2] = slice & 0xFFFFFFFFL;
        addrInput[3] = memoryBlocks & 0xFFFFFFFFL;
        addrInput[4] = iterations & 0xFFFFFFFFL;
        addrInput[5] = ARGON2_TYPE_ID;
        addrInput[6] = counter & 0xFFFFFFFFL;
        compressZeroBlock(addrInput, addrBlock, zBlock);
        compressZeroBlock(addrBlock, rBlock, zBlock);
        System.arraycopy(rBlock, 0, addrBlock, 0, BLOCK_QWORDS);
    }

    private static void compressZeroBlock(long[] y, long[] out, long[] z) {
        System.arraycopy(y, 0, z, 0, BLOCK_QWORDS);
        applyPermutation(z);
        for (int i = 0; i < BLOCK_QWORDS; i++) {
            out[i] = z[i] ^ y[i];
        }
    }

    private static void fillBlock(
            long[] memory,
            int prevOffset,
            int refOffset,
            int currOffset,
            boolean xorWithExisting,
            long[] r,
            long[] z) {
        // Pass 1 (fused): R = mem[prev] ^ mem[ref], then row-wise BlaMka P in 16 local registers.
        for (int row = 0; row < 8; row++) {
            int o = row << 4;
            long v0  = memory[prevOffset + o     ] ^ memory[refOffset + o     ]; r[o     ] = v0;
            long v1  = memory[prevOffset + o +  1] ^ memory[refOffset + o +  1]; r[o +  1] = v1;
            long v2  = memory[prevOffset + o +  2] ^ memory[refOffset + o +  2]; r[o +  2] = v2;
            long v3  = memory[prevOffset + o +  3] ^ memory[refOffset + o +  3]; r[o +  3] = v3;
            long v4  = memory[prevOffset + o +  4] ^ memory[refOffset + o +  4]; r[o +  4] = v4;
            long v5  = memory[prevOffset + o +  5] ^ memory[refOffset + o +  5]; r[o +  5] = v5;
            long v6  = memory[prevOffset + o +  6] ^ memory[refOffset + o +  6]; r[o +  6] = v6;
            long v7  = memory[prevOffset + o +  7] ^ memory[refOffset + o +  7]; r[o +  7] = v7;
            long v8  = memory[prevOffset + o +  8] ^ memory[refOffset + o +  8]; r[o +  8] = v8;
            long v9  = memory[prevOffset + o +  9] ^ memory[refOffset + o +  9]; r[o +  9] = v9;
            long v10 = memory[prevOffset + o + 10] ^ memory[refOffset + o + 10]; r[o + 10] = v10;
            long v11 = memory[prevOffset + o + 11] ^ memory[refOffset + o + 11]; r[o + 11] = v11;
            long v12 = memory[prevOffset + o + 12] ^ memory[refOffset + o + 12]; r[o + 12] = v12;
            long v13 = memory[prevOffset + o + 13] ^ memory[refOffset + o + 13]; r[o + 13] = v13;
            long v14 = memory[prevOffset + o + 14] ^ memory[refOffset + o + 14]; r[o + 14] = v14;
            long v15 = memory[prevOffset + o + 15] ^ memory[refOffset + o + 15]; r[o + 15] = v15;

            // Column step
            v0  += v4  + (((v0  & 0xFFFFFFFFL) * (v4  & 0xFFFFFFFFL)) << 1); v12 = Long.rotateRight(v12 ^ v0,  32);
            v8  += v12 + (((v8  & 0xFFFFFFFFL) * (v12 & 0xFFFFFFFFL)) << 1); v4  = Long.rotateRight(v4  ^ v8,  24);
            v0  += v4  + (((v0  & 0xFFFFFFFFL) * (v4  & 0xFFFFFFFFL)) << 1); v12 = Long.rotateRight(v12 ^ v0,  16);
            v8  += v12 + (((v8  & 0xFFFFFFFFL) * (v12 & 0xFFFFFFFFL)) << 1); v4  = Long.rotateRight(v4  ^ v8,  63);

            v1  += v5  + (((v1  & 0xFFFFFFFFL) * (v5  & 0xFFFFFFFFL)) << 1); v13 = Long.rotateRight(v13 ^ v1,  32);
            v9  += v13 + (((v9  & 0xFFFFFFFFL) * (v13 & 0xFFFFFFFFL)) << 1); v5  = Long.rotateRight(v5  ^ v9,  24);
            v1  += v5  + (((v1  & 0xFFFFFFFFL) * (v5  & 0xFFFFFFFFL)) << 1); v13 = Long.rotateRight(v13 ^ v1,  16);
            v9  += v13 + (((v9  & 0xFFFFFFFFL) * (v13 & 0xFFFFFFFFL)) << 1); v5  = Long.rotateRight(v5  ^ v9,  63);

            v2  += v6  + (((v2  & 0xFFFFFFFFL) * (v6  & 0xFFFFFFFFL)) << 1); v14 = Long.rotateRight(v14 ^ v2,  32);
            v10 += v14 + (((v10 & 0xFFFFFFFFL) * (v14 & 0xFFFFFFFFL)) << 1); v6  = Long.rotateRight(v6  ^ v10, 24);
            v2  += v6  + (((v2  & 0xFFFFFFFFL) * (v6  & 0xFFFFFFFFL)) << 1); v14 = Long.rotateRight(v14 ^ v2,  16);
            v10 += v14 + (((v10 & 0xFFFFFFFFL) * (v14 & 0xFFFFFFFFL)) << 1); v6  = Long.rotateRight(v6  ^ v10, 63);

            v3  += v7  + (((v3  & 0xFFFFFFFFL) * (v7  & 0xFFFFFFFFL)) << 1); v15 = Long.rotateRight(v15 ^ v3,  32);
            v11 += v15 + (((v11 & 0xFFFFFFFFL) * (v15 & 0xFFFFFFFFL)) << 1); v7  = Long.rotateRight(v7  ^ v11, 24);
            v3  += v7  + (((v3  & 0xFFFFFFFFL) * (v7  & 0xFFFFFFFFL)) << 1); v15 = Long.rotateRight(v15 ^ v3,  16);
            v11 += v15 + (((v11 & 0xFFFFFFFFL) * (v15 & 0xFFFFFFFFL)) << 1); v7  = Long.rotateRight(v7  ^ v11, 63);

            // Diagonal step
            v0  += v5  + (((v0  & 0xFFFFFFFFL) * (v5  & 0xFFFFFFFFL)) << 1); v15 = Long.rotateRight(v15 ^ v0,  32);
            v10 += v15 + (((v10 & 0xFFFFFFFFL) * (v15 & 0xFFFFFFFFL)) << 1); v5  = Long.rotateRight(v5  ^ v10, 24);
            v0  += v5  + (((v0  & 0xFFFFFFFFL) * (v5  & 0xFFFFFFFFL)) << 1); v15 = Long.rotateRight(v15 ^ v0,  16);
            v10 += v15 + (((v10 & 0xFFFFFFFFL) * (v15 & 0xFFFFFFFFL)) << 1); v5  = Long.rotateRight(v5  ^ v10, 63);

            v1  += v6  + (((v1  & 0xFFFFFFFFL) * (v6  & 0xFFFFFFFFL)) << 1); v12 = Long.rotateRight(v12 ^ v1,  32);
            v11 += v12 + (((v11 & 0xFFFFFFFFL) * (v12 & 0xFFFFFFFFL)) << 1); v6  = Long.rotateRight(v6  ^ v11, 24);
            v1  += v6  + (((v1  & 0xFFFFFFFFL) * (v6  & 0xFFFFFFFFL)) << 1); v12 = Long.rotateRight(v12 ^ v1,  16);
            v11 += v12 + (((v11 & 0xFFFFFFFFL) * (v12 & 0xFFFFFFFFL)) << 1); v6  = Long.rotateRight(v6  ^ v11, 63);

            v2  += v7  + (((v2  & 0xFFFFFFFFL) * (v7  & 0xFFFFFFFFL)) << 1); v13 = Long.rotateRight(v13 ^ v2,  32);
            v8  += v13 + (((v8  & 0xFFFFFFFFL) * (v13 & 0xFFFFFFFFL)) << 1); v7  = Long.rotateRight(v7  ^ v8,  24);
            v2  += v7  + (((v2  & 0xFFFFFFFFL) * (v7  & 0xFFFFFFFFL)) << 1); v13 = Long.rotateRight(v13 ^ v2,  16);
            v8  += v13 + (((v8  & 0xFFFFFFFFL) * (v13 & 0xFFFFFFFFL)) << 1); v7  = Long.rotateRight(v7  ^ v8,  63);

            v3  += v4  + (((v3  & 0xFFFFFFFFL) * (v4  & 0xFFFFFFFFL)) << 1); v14 = Long.rotateRight(v14 ^ v3,  32);
            v9  += v14 + (((v9  & 0xFFFFFFFFL) * (v14 & 0xFFFFFFFFL)) << 1); v4  = Long.rotateRight(v4  ^ v9,  24);
            v3  += v4  + (((v3  & 0xFFFFFFFFL) * (v4  & 0xFFFFFFFFL)) << 1); v14 = Long.rotateRight(v14 ^ v3,  16);
            v9  += v14 + (((v9  & 0xFFFFFFFFL) * (v14 & 0xFFFFFFFFL)) << 1); v4  = Long.rotateRight(v4  ^ v9,  63);

            z[o     ] = v0;  z[o +  1] = v1;  z[o +  2] = v2;  z[o +  3] = v3;
            z[o +  4] = v4;  z[o +  5] = v5;  z[o +  6] = v6;  z[o +  7] = v7;
            z[o +  8] = v8;  z[o +  9] = v9;  z[o + 10] = v10; z[o + 11] = v11;
            z[o + 12] = v12; z[o + 13] = v13; z[o + 14] = v14; z[o + 15] = v15;
        }

        // Pass 2 (fused): column-wise BlaMka P in 16 local registers + final XOR with R (and memory).
        for (int col = 0; col < 8; col++) {
            int o = col << 1;
            long v0  = z[o     ]; long v1  = z[o +   1];
            long v2  = z[o + 16]; long v3  = z[o +  17];
            long v4  = z[o + 32]; long v5  = z[o +  33];
            long v6  = z[o + 48]; long v7  = z[o +  49];
            long v8  = z[o + 64]; long v9  = z[o +  65];
            long v10 = z[o + 80]; long v11 = z[o +  81];
            long v12 = z[o + 96]; long v13 = z[o +  97];
            long v14 = z[o +112]; long v15 = z[o + 113];

            // Column step
            v0  += v4  + (((v0  & 0xFFFFFFFFL) * (v4  & 0xFFFFFFFFL)) << 1); v12 = Long.rotateRight(v12 ^ v0,  32);
            v8  += v12 + (((v8  & 0xFFFFFFFFL) * (v12 & 0xFFFFFFFFL)) << 1); v4  = Long.rotateRight(v4  ^ v8,  24);
            v0  += v4  + (((v0  & 0xFFFFFFFFL) * (v4  & 0xFFFFFFFFL)) << 1); v12 = Long.rotateRight(v12 ^ v0,  16);
            v8  += v12 + (((v8  & 0xFFFFFFFFL) * (v12 & 0xFFFFFFFFL)) << 1); v4  = Long.rotateRight(v4  ^ v8,  63);

            v1  += v5  + (((v1  & 0xFFFFFFFFL) * (v5  & 0xFFFFFFFFL)) << 1); v13 = Long.rotateRight(v13 ^ v1,  32);
            v9  += v13 + (((v9  & 0xFFFFFFFFL) * (v13 & 0xFFFFFFFFL)) << 1); v5  = Long.rotateRight(v5  ^ v9,  24);
            v1  += v5  + (((v1  & 0xFFFFFFFFL) * (v5  & 0xFFFFFFFFL)) << 1); v13 = Long.rotateRight(v13 ^ v1,  16);
            v9  += v13 + (((v9  & 0xFFFFFFFFL) * (v13 & 0xFFFFFFFFL)) << 1); v5  = Long.rotateRight(v5  ^ v9,  63);

            v2  += v6  + (((v2  & 0xFFFFFFFFL) * (v6  & 0xFFFFFFFFL)) << 1); v14 = Long.rotateRight(v14 ^ v2,  32);
            v10 += v14 + (((v10 & 0xFFFFFFFFL) * (v14 & 0xFFFFFFFFL)) << 1); v6  = Long.rotateRight(v6  ^ v10, 24);
            v2  += v6  + (((v2  & 0xFFFFFFFFL) * (v6  & 0xFFFFFFFFL)) << 1); v14 = Long.rotateRight(v14 ^ v2,  16);
            v10 += v14 + (((v10 & 0xFFFFFFFFL) * (v14 & 0xFFFFFFFFL)) << 1); v6  = Long.rotateRight(v6  ^ v10, 63);

            v3  += v7  + (((v3  & 0xFFFFFFFFL) * (v7  & 0xFFFFFFFFL)) << 1); v15 = Long.rotateRight(v15 ^ v3,  32);
            v11 += v15 + (((v11 & 0xFFFFFFFFL) * (v15 & 0xFFFFFFFFL)) << 1); v7  = Long.rotateRight(v7  ^ v11, 24);
            v3  += v7  + (((v3  & 0xFFFFFFFFL) * (v7  & 0xFFFFFFFFL)) << 1); v15 = Long.rotateRight(v15 ^ v3,  16);
            v11 += v15 + (((v11 & 0xFFFFFFFFL) * (v15 & 0xFFFFFFFFL)) << 1); v7  = Long.rotateRight(v7  ^ v11, 63);

            // Diagonal step
            v0  += v5  + (((v0  & 0xFFFFFFFFL) * (v5  & 0xFFFFFFFFL)) << 1); v15 = Long.rotateRight(v15 ^ v0,  32);
            v10 += v15 + (((v10 & 0xFFFFFFFFL) * (v15 & 0xFFFFFFFFL)) << 1); v5  = Long.rotateRight(v5  ^ v10, 24);
            v0  += v5  + (((v0  & 0xFFFFFFFFL) * (v5  & 0xFFFFFFFFL)) << 1); v15 = Long.rotateRight(v15 ^ v0,  16);
            v10 += v15 + (((v10 & 0xFFFFFFFFL) * (v15 & 0xFFFFFFFFL)) << 1); v5  = Long.rotateRight(v5  ^ v10, 63);

            v1  += v6  + (((v1  & 0xFFFFFFFFL) * (v6  & 0xFFFFFFFFL)) << 1); v12 = Long.rotateRight(v12 ^ v1,  32);
            v11 += v12 + (((v11 & 0xFFFFFFFFL) * (v12 & 0xFFFFFFFFL)) << 1); v6  = Long.rotateRight(v6  ^ v11, 24);
            v1  += v6  + (((v1  & 0xFFFFFFFFL) * (v6  & 0xFFFFFFFFL)) << 1); v12 = Long.rotateRight(v12 ^ v1,  16);
            v11 += v12 + (((v11 & 0xFFFFFFFFL) * (v12 & 0xFFFFFFFFL)) << 1); v6  = Long.rotateRight(v6  ^ v11, 63);

            v2  += v7  + (((v2  & 0xFFFFFFFFL) * (v7  & 0xFFFFFFFFL)) << 1); v13 = Long.rotateRight(v13 ^ v2,  32);
            v8  += v13 + (((v8  & 0xFFFFFFFFL) * (v13 & 0xFFFFFFFFL)) << 1); v7  = Long.rotateRight(v7  ^ v8,  24);
            v2  += v7  + (((v2  & 0xFFFFFFFFL) * (v7  & 0xFFFFFFFFL)) << 1); v13 = Long.rotateRight(v13 ^ v2,  16);
            v8  += v13 + (((v8  & 0xFFFFFFFFL) * (v13 & 0xFFFFFFFFL)) << 1); v7  = Long.rotateRight(v7  ^ v8,  63);

            v3  += v4  + (((v3  & 0xFFFFFFFFL) * (v4  & 0xFFFFFFFFL)) << 1); v14 = Long.rotateRight(v14 ^ v3,  32);
            v9  += v14 + (((v9  & 0xFFFFFFFFL) * (v14 & 0xFFFFFFFFL)) << 1); v4  = Long.rotateRight(v4  ^ v9,  24);
            v3  += v4  + (((v3  & 0xFFFFFFFFL) * (v4  & 0xFFFFFFFFL)) << 1); v14 = Long.rotateRight(v14 ^ v3,  16);
            v9  += v14 + (((v9  & 0xFFFFFFFFL) * (v14 & 0xFFFFFFFFL)) << 1); v4  = Long.rotateRight(v4  ^ v9,  63);

            if (xorWithExisting) {
                memory[currOffset + o     ] ^= v0  ^ r[o     ];
                memory[currOffset + o +  1] ^= v1  ^ r[o +  1];
                memory[currOffset + o + 16] ^= v2  ^ r[o + 16];
                memory[currOffset + o + 17] ^= v3  ^ r[o + 17];
                memory[currOffset + o + 32] ^= v4  ^ r[o + 32];
                memory[currOffset + o + 33] ^= v5  ^ r[o + 33];
                memory[currOffset + o + 48] ^= v6  ^ r[o + 48];
                memory[currOffset + o + 49] ^= v7  ^ r[o + 49];
                memory[currOffset + o + 64] ^= v8  ^ r[o + 64];
                memory[currOffset + o + 65] ^= v9  ^ r[o + 65];
                memory[currOffset + o + 80] ^= v10 ^ r[o + 80];
                memory[currOffset + o + 81] ^= v11 ^ r[o + 81];
                memory[currOffset + o + 96] ^= v12 ^ r[o + 96];
                memory[currOffset + o + 97] ^= v13 ^ r[o + 97];
                memory[currOffset + o +112] ^= v14 ^ r[o +112];
                memory[currOffset + o +113] ^= v15 ^ r[o +113];
            } else {
                memory[currOffset + o     ]  = v0  ^ r[o     ];
                memory[currOffset + o +  1]  = v1  ^ r[o +  1];
                memory[currOffset + o + 16]  = v2  ^ r[o + 16];
                memory[currOffset + o + 17]  = v3  ^ r[o + 17];
                memory[currOffset + o + 32]  = v4  ^ r[o + 32];
                memory[currOffset + o + 33]  = v5  ^ r[o + 33];
                memory[currOffset + o + 48]  = v6  ^ r[o + 48];
                memory[currOffset + o + 49]  = v7  ^ r[o + 49];
                memory[currOffset + o + 64]  = v8  ^ r[o + 64];
                memory[currOffset + o + 65]  = v9  ^ r[o + 65];
                memory[currOffset + o + 80]  = v10 ^ r[o + 80];
                memory[currOffset + o + 81]  = v11 ^ r[o + 81];
                memory[currOffset + o + 96]  = v12 ^ r[o + 96];
                memory[currOffset + o + 97]  = v13 ^ r[o + 97];
                memory[currOffset + o +112]  = v14 ^ r[o +112];
                memory[currOffset + o +113]  = v15 ^ r[o +113];
            }
        }
    }

    private static void applyPermutation(long[] z) {
        for (int row = 0; row < 8; row++) {
            int o = row << 4;
            long v0  = z[o     ]; long v1  = z[o +  1]; long v2  = z[o +  2]; long v3  = z[o +  3];
            long v4  = z[o +  4]; long v5  = z[o +  5]; long v6  = z[o +  6]; long v7  = z[o +  7];
            long v8  = z[o +  8]; long v9  = z[o +  9]; long v10 = z[o + 10]; long v11 = z[o + 11];
            long v12 = z[o + 12]; long v13 = z[o + 13]; long v14 = z[o + 14]; long v15 = z[o + 15];

            v0  += v4  + (((v0  & 0xFFFFFFFFL) * (v4  & 0xFFFFFFFFL)) << 1); v12 = Long.rotateRight(v12 ^ v0,  32);
            v8  += v12 + (((v8  & 0xFFFFFFFFL) * (v12 & 0xFFFFFFFFL)) << 1); v4  = Long.rotateRight(v4  ^ v8,  24);
            v0  += v4  + (((v0  & 0xFFFFFFFFL) * (v4  & 0xFFFFFFFFL)) << 1); v12 = Long.rotateRight(v12 ^ v0,  16);
            v8  += v12 + (((v8  & 0xFFFFFFFFL) * (v12 & 0xFFFFFFFFL)) << 1); v4  = Long.rotateRight(v4  ^ v8,  63);

            v1  += v5  + (((v1  & 0xFFFFFFFFL) * (v5  & 0xFFFFFFFFL)) << 1); v13 = Long.rotateRight(v13 ^ v1,  32);
            v9  += v13 + (((v9  & 0xFFFFFFFFL) * (v13 & 0xFFFFFFFFL)) << 1); v5  = Long.rotateRight(v5  ^ v9,  24);
            v1  += v5  + (((v1  & 0xFFFFFFFFL) * (v5  & 0xFFFFFFFFL)) << 1); v13 = Long.rotateRight(v13 ^ v1,  16);
            v9  += v13 + (((v9  & 0xFFFFFFFFL) * (v13 & 0xFFFFFFFFL)) << 1); v5  = Long.rotateRight(v5  ^ v9,  63);

            v2  += v6  + (((v2  & 0xFFFFFFFFL) * (v6  & 0xFFFFFFFFL)) << 1); v14 = Long.rotateRight(v14 ^ v2,  32);
            v10 += v14 + (((v10 & 0xFFFFFFFFL) * (v14 & 0xFFFFFFFFL)) << 1); v6  = Long.rotateRight(v6  ^ v10, 24);
            v2  += v6  + (((v2  & 0xFFFFFFFFL) * (v6  & 0xFFFFFFFFL)) << 1); v14 = Long.rotateRight(v14 ^ v2,  16);
            v10 += v14 + (((v10 & 0xFFFFFFFFL) * (v14 & 0xFFFFFFFFL)) << 1); v6  = Long.rotateRight(v6  ^ v10, 63);

            v3  += v7  + (((v3  & 0xFFFFFFFFL) * (v7  & 0xFFFFFFFFL)) << 1); v15 = Long.rotateRight(v15 ^ v3,  32);
            v11 += v15 + (((v11 & 0xFFFFFFFFL) * (v15 & 0xFFFFFFFFL)) << 1); v7  = Long.rotateRight(v7  ^ v11, 24);
            v3  += v7  + (((v3  & 0xFFFFFFFFL) * (v7  & 0xFFFFFFFFL)) << 1); v15 = Long.rotateRight(v15 ^ v3,  16);
            v11 += v15 + (((v11 & 0xFFFFFFFFL) * (v15 & 0xFFFFFFFFL)) << 1); v7  = Long.rotateRight(v7  ^ v11, 63);

            v0  += v5  + (((v0  & 0xFFFFFFFFL) * (v5  & 0xFFFFFFFFL)) << 1); v15 = Long.rotateRight(v15 ^ v0,  32);
            v10 += v15 + (((v10 & 0xFFFFFFFFL) * (v15 & 0xFFFFFFFFL)) << 1); v5  = Long.rotateRight(v5  ^ v10, 24);
            v0  += v5  + (((v0  & 0xFFFFFFFFL) * (v5  & 0xFFFFFFFFL)) << 1); v15 = Long.rotateRight(v15 ^ v0,  16);
            v10 += v15 + (((v10 & 0xFFFFFFFFL) * (v15 & 0xFFFFFFFFL)) << 1); v5  = Long.rotateRight(v5  ^ v10, 63);

            v1  += v6  + (((v1  & 0xFFFFFFFFL) * (v6  & 0xFFFFFFFFL)) << 1); v12 = Long.rotateRight(v12 ^ v1,  32);
            v11 += v12 + (((v11 & 0xFFFFFFFFL) * (v12 & 0xFFFFFFFFL)) << 1); v6  = Long.rotateRight(v6  ^ v11, 24);
            v1  += v6  + (((v1  & 0xFFFFFFFFL) * (v6  & 0xFFFFFFFFL)) << 1); v12 = Long.rotateRight(v12 ^ v1,  16);
            v11 += v12 + (((v11 & 0xFFFFFFFFL) * (v12 & 0xFFFFFFFFL)) << 1); v6  = Long.rotateRight(v6  ^ v11, 63);

            v2  += v7  + (((v2  & 0xFFFFFFFFL) * (v7  & 0xFFFFFFFFL)) << 1); v13 = Long.rotateRight(v13 ^ v2,  32);
            v8  += v13 + (((v8  & 0xFFFFFFFFL) * (v13 & 0xFFFFFFFFL)) << 1); v7  = Long.rotateRight(v7  ^ v8,  24);
            v2  += v7  + (((v2  & 0xFFFFFFFFL) * (v7  & 0xFFFFFFFFL)) << 1); v13 = Long.rotateRight(v13 ^ v2,  16);
            v8  += v13 + (((v8  & 0xFFFFFFFFL) * (v13 & 0xFFFFFFFFL)) << 1); v7  = Long.rotateRight(v7  ^ v8,  63);

            v3  += v4  + (((v3  & 0xFFFFFFFFL) * (v4  & 0xFFFFFFFFL)) << 1); v14 = Long.rotateRight(v14 ^ v3,  32);
            v9  += v14 + (((v9  & 0xFFFFFFFFL) * (v14 & 0xFFFFFFFFL)) << 1); v4  = Long.rotateRight(v4  ^ v9,  24);
            v3  += v4  + (((v3  & 0xFFFFFFFFL) * (v4  & 0xFFFFFFFFL)) << 1); v14 = Long.rotateRight(v14 ^ v3,  16);
            v9  += v14 + (((v9  & 0xFFFFFFFFL) * (v14 & 0xFFFFFFFFL)) << 1); v4  = Long.rotateRight(v4  ^ v9,  63);

            z[o     ] = v0;  z[o +  1] = v1;  z[o +  2] = v2;  z[o +  3] = v3;
            z[o +  4] = v4;  z[o +  5] = v5;  z[o +  6] = v6;  z[o +  7] = v7;
            z[o +  8] = v8;  z[o +  9] = v9;  z[o + 10] = v10; z[o + 11] = v11;
            z[o + 12] = v12; z[o + 13] = v13; z[o + 14] = v14; z[o + 15] = v15;
        }
        for (int col = 0; col < 8; col++) {
            int o = col << 1;
            long v0  = z[o     ]; long v1  = z[o +   1];
            long v2  = z[o + 16]; long v3  = z[o +  17];
            long v4  = z[o + 32]; long v5  = z[o +  33];
            long v6  = z[o + 48]; long v7  = z[o +  49];
            long v8  = z[o + 64]; long v9  = z[o +  65];
            long v10 = z[o + 80]; long v11 = z[o +  81];
            long v12 = z[o + 96]; long v13 = z[o +  97];
            long v14 = z[o +112]; long v15 = z[o + 113];

            v0  += v4  + (((v0  & 0xFFFFFFFFL) * (v4  & 0xFFFFFFFFL)) << 1); v12 = Long.rotateRight(v12 ^ v0,  32);
            v8  += v12 + (((v8  & 0xFFFFFFFFL) * (v12 & 0xFFFFFFFFL)) << 1); v4  = Long.rotateRight(v4  ^ v8,  24);
            v0  += v4  + (((v0  & 0xFFFFFFFFL) * (v4  & 0xFFFFFFFFL)) << 1); v12 = Long.rotateRight(v12 ^ v0,  16);
            v8  += v12 + (((v8  & 0xFFFFFFFFL) * (v12 & 0xFFFFFFFFL)) << 1); v4  = Long.rotateRight(v4  ^ v8,  63);

            v1  += v5  + (((v1  & 0xFFFFFFFFL) * (v5  & 0xFFFFFFFFL)) << 1); v13 = Long.rotateRight(v13 ^ v1,  32);
            v9  += v13 + (((v9  & 0xFFFFFFFFL) * (v13 & 0xFFFFFFFFL)) << 1); v5  = Long.rotateRight(v5  ^ v9,  24);
            v1  += v5  + (((v1  & 0xFFFFFFFFL) * (v5  & 0xFFFFFFFFL)) << 1); v13 = Long.rotateRight(v13 ^ v1,  16);
            v9  += v13 + (((v9  & 0xFFFFFFFFL) * (v13 & 0xFFFFFFFFL)) << 1); v5  = Long.rotateRight(v5  ^ v9,  63);

            v2  += v6  + (((v2  & 0xFFFFFFFFL) * (v6  & 0xFFFFFFFFL)) << 1); v14 = Long.rotateRight(v14 ^ v2,  32);
            v10 += v14 + (((v10 & 0xFFFFFFFFL) * (v14 & 0xFFFFFFFFL)) << 1); v6  = Long.rotateRight(v6  ^ v10, 24);
            v2  += v6  + (((v2  & 0xFFFFFFFFL) * (v6  & 0xFFFFFFFFL)) << 1); v14 = Long.rotateRight(v14 ^ v2,  16);
            v10 += v14 + (((v10 & 0xFFFFFFFFL) * (v14 & 0xFFFFFFFFL)) << 1); v6  = Long.rotateRight(v6  ^ v10, 63);

            v3  += v7  + (((v3  & 0xFFFFFFFFL) * (v7  & 0xFFFFFFFFL)) << 1); v15 = Long.rotateRight(v15 ^ v3,  32);
            v11 += v15 + (((v11 & 0xFFFFFFFFL) * (v15 & 0xFFFFFFFFL)) << 1); v7  = Long.rotateRight(v7  ^ v11, 24);
            v3  += v7  + (((v3  & 0xFFFFFFFFL) * (v7  & 0xFFFFFFFFL)) << 1); v15 = Long.rotateRight(v15 ^ v3,  16);
            v11 += v15 + (((v11 & 0xFFFFFFFFL) * (v15 & 0xFFFFFFFFL)) << 1); v7  = Long.rotateRight(v7  ^ v11, 63);

            v0  += v5  + (((v0  & 0xFFFFFFFFL) * (v5  & 0xFFFFFFFFL)) << 1); v15 = Long.rotateRight(v15 ^ v0,  32);
            v10 += v15 + (((v10 & 0xFFFFFFFFL) * (v15 & 0xFFFFFFFFL)) << 1); v5  = Long.rotateRight(v5  ^ v10, 24);
            v0  += v5  + (((v0  & 0xFFFFFFFFL) * (v5  & 0xFFFFFFFFL)) << 1); v15 = Long.rotateRight(v15 ^ v0,  16);
            v10 += v15 + (((v10 & 0xFFFFFFFFL) * (v15 & 0xFFFFFFFFL)) << 1); v5  = Long.rotateRight(v5  ^ v10, 63);

            v1  += v6  + (((v1  & 0xFFFFFFFFL) * (v6  & 0xFFFFFFFFL)) << 1); v12 = Long.rotateRight(v12 ^ v1,  32);
            v11 += v12 + (((v11 & 0xFFFFFFFFL) * (v12 & 0xFFFFFFFFL)) << 1); v6  = Long.rotateRight(v6  ^ v11, 24);
            v1  += v6  + (((v1  & 0xFFFFFFFFL) * (v6  & 0xFFFFFFFFL)) << 1); v12 = Long.rotateRight(v12 ^ v1,  16);
            v11 += v12 + (((v11 & 0xFFFFFFFFL) * (v12 & 0xFFFFFFFFL)) << 1); v6  = Long.rotateRight(v6  ^ v11, 63);

            v2  += v7  + (((v2  & 0xFFFFFFFFL) * (v7  & 0xFFFFFFFFL)) << 1); v13 = Long.rotateRight(v13 ^ v2,  32);
            v8  += v13 + (((v8  & 0xFFFFFFFFL) * (v13 & 0xFFFFFFFFL)) << 1); v7  = Long.rotateRight(v7  ^ v8,  24);
            v2  += v7  + (((v2  & 0xFFFFFFFFL) * (v7  & 0xFFFFFFFFL)) << 1); v13 = Long.rotateRight(v13 ^ v2,  16);
            v8  += v13 + (((v8  & 0xFFFFFFFFL) * (v13 & 0xFFFFFFFFL)) << 1); v7  = Long.rotateRight(v7  ^ v8,  63);

            v3  += v4  + (((v3  & 0xFFFFFFFFL) * (v4  & 0xFFFFFFFFL)) << 1); v14 = Long.rotateRight(v14 ^ v3,  32);
            v9  += v14 + (((v9  & 0xFFFFFFFFL) * (v14 & 0xFFFFFFFFL)) << 1); v4  = Long.rotateRight(v4  ^ v9,  24);
            v3  += v4  + (((v3  & 0xFFFFFFFFL) * (v4  & 0xFFFFFFFFL)) << 1); v14 = Long.rotateRight(v14 ^ v3,  16);
            v9  += v14 + (((v9  & 0xFFFFFFFFL) * (v14 & 0xFFFFFFFFL)) << 1); v4  = Long.rotateRight(v4  ^ v9,  63);

            z[o     ] = v0;  z[o +   1] = v1;  z[o +  16] = v2;  z[o +  17] = v3;
            z[o + 32] = v4;  z[o +  33] = v5;  z[o +  48] = v6;  z[o +  49] = v7;
            z[o + 64] = v8;  z[o +  65] = v9;  z[o +  80] = v10; z[o +  81] = v11;
            z[o + 96] = v12; z[o +  97] = v13; z[o + 112] = v14; z[o + 113] = v15;
        }
    }

    private static byte[] computeH0(
            byte[] p,
            byte[] s,
            byte[] k,
            byte[] x,
            int parallelism,
            int hashLength,
            int memoryKiB,
            int iterations) {
        int totalLen = 40 + p.length + s.length + k.length + x.length;
        byte[] msg = new byte[totalLen];
        try {
            int pos = 0;
            writeLe32(msg, pos, parallelism); pos += 4;
            writeLe32(msg, pos, hashLength); pos += 4;
            writeLe32(msg, pos, memoryKiB); pos += 4;
            writeLe32(msg, pos, iterations); pos += 4;
            writeLe32(msg, pos, ARGON2_VERSION); pos += 4;
            writeLe32(msg, pos, ARGON2_TYPE_ID); pos += 4;

            writeLe32(msg, pos, p.length); pos += 4;
            System.arraycopy(p, 0, msg, pos, p.length); pos += p.length;

            writeLe32(msg, pos, s.length); pos += 4;
            System.arraycopy(s, 0, msg, pos, s.length); pos += s.length;

            writeLe32(msg, pos, k.length); pos += 4;
            System.arraycopy(k, 0, msg, pos, k.length); pos += k.length;

            writeLe32(msg, pos, x.length); pos += 4;
            System.arraycopy(x, 0, msg, pos, x.length);

            return blake2b(msg, 0, totalLen, 64);
        } finally {
            Arrays.fill(msg, (byte) 0);
        }
    }

    private static void hPrime(byte[] input, int inputLen, byte[] out, int outLen) {
        byte[] buf = new byte[4 + inputLen];
        byte[] v = null;
        try {
            writeLe32(buf, 0, outLen);
            System.arraycopy(input, 0, buf, 4, inputLen);
            if (outLen <= 64) {
                v = blake2b(buf, 0, buf.length, outLen);
                System.arraycopy(v, 0, out, 0, outLen);
                return;
            }
            v = blake2b(buf, 0, buf.length, 64);
            System.arraycopy(v, 0, out, 0, 32);
            int written = 32;
            int remaining = outLen - 32;
            while (remaining > 64) {
                byte[] next = blake2b(v, 0, 64, 64);
                Arrays.fill(v, (byte) 0);
                v = next;
                System.arraycopy(v, 0, out, written, 32);
                written += 32;
                remaining -= 32;
            }
            byte[] last = blake2b(v, 0, 64, remaining);
            System.arraycopy(last, 0, out, written, remaining);
            Arrays.fill(last, (byte) 0);
        } finally {
            Arrays.fill(buf, (byte) 0);
            if (v != null) Arrays.fill(v, (byte) 0);
        }
    }

    private static byte[] blake2b(byte[] data, int offset, int len, int outLen) {
        long[] h = new long[8];
        System.arraycopy(BLAKE2B_IV, 0, h, 0, 8);
        h[0] ^= 0x01010000L | (outLen & 0xFFL);

        long[] v = new long[16];
        long[] m = new long[16];
        byte[] block = new byte[128];

        int pos = offset;
        int remaining = len;
        while (remaining > 128) {
            bytesToLongs(data, pos, m, 0, 16);
            pos += 128;
            remaining -= 128;
            blake2bCompress(h, m, v, pos - offset, false);
        }

        Arrays.fill(block, (byte) 0);
        if (remaining > 0) {
            System.arraycopy(data, pos, block, 0, remaining);
        }
        bytesToLongs(block, 0, m, 0, 16);
        blake2bCompress(h, m, v, len, true);

        byte[] full = new byte[64];
        longsToBytes(h, 0, full, 0, 8);
        byte[] out = Arrays.copyOf(full, outLen);

        Arrays.fill(h, 0L);
        Arrays.fill(v, 0L);
        Arrays.fill(m, 0L);
        Arrays.fill(block, (byte) 0);
        Arrays.fill(full, (byte) 0);
        return out;
    }

    private static void blake2bCompress(long[] h, long[] m, long[] v, long t0, boolean last) {
        System.arraycopy(h, 0, v, 0, 8);
        System.arraycopy(BLAKE2B_IV, 0, v, 8, 8);
        v[12] ^= t0;
        if (last) {
            v[14] = ~v[14];
        }

        for (int r = 0; r < 12; r++) {
            int[] sig = BLAKE2B_SIGMA[r];
            blake2bG(v, 0, 4,  8, 12, m[sig[0]],  m[sig[1]]);
            blake2bG(v, 1, 5,  9, 13, m[sig[2]],  m[sig[3]]);
            blake2bG(v, 2, 6, 10, 14, m[sig[4]],  m[sig[5]]);
            blake2bG(v, 3, 7, 11, 15, m[sig[6]],  m[sig[7]]);
            blake2bG(v, 0, 5, 10, 15, m[sig[8]],  m[sig[9]]);
            blake2bG(v, 1, 6, 11, 12, m[sig[10]], m[sig[11]]);
            blake2bG(v, 2, 7,  8, 13, m[sig[12]], m[sig[13]]);
            blake2bG(v, 3, 4,  9, 14, m[sig[14]], m[sig[15]]);
        }

        for (int i = 0; i < 8; i++) {
            h[i] ^= v[i] ^ v[i + 8];
        }
    }

    private static void blake2bG(long[] v, int a, int b, int c, int d, long x, long y) {
        v[a] = v[a] + v[b] + x;
        v[d] = Long.rotateRight(v[d] ^ v[a], 32);
        v[c] = v[c] + v[d];
        v[b] = Long.rotateRight(v[b] ^ v[c], 24);

        v[a] = v[a] + v[b] + y;
        v[d] = Long.rotateRight(v[d] ^ v[a], 16);
        v[c] = v[c] + v[d];
        v[b] = Long.rotateRight(v[b] ^ v[c], 63);
    }

    private static void writeLe32(byte[] dst, int offset, int value) {
        dst[offset]     = (byte) (value);
        dst[offset + 1] = (byte) (value >>> 8);
        dst[offset + 2] = (byte) (value >>> 16);
        dst[offset + 3] = (byte) (value >>> 24);
    }

    private static void bytesToLongs(byte[] src, int srcOffset, long[] dst, int dstOffset, int count) {
        for (int i = 0; i < count; i++) {
            int j = srcOffset + i * 8;
            dst[dstOffset + i] =
                    (src[j] & 0xFFL)
                    | ((src[j + 1] & 0xFFL) << 8)
                    | ((src[j + 2] & 0xFFL) << 16)
                    | ((src[j + 3] & 0xFFL) << 24)
                    | ((src[j + 4] & 0xFFL) << 32)
                    | ((src[j + 5] & 0xFFL) << 40)
                    | ((src[j + 6] & 0xFFL) << 48)
                    | ((src[j + 7] & 0xFFL) << 56);
        }
    }

    private static void longsToBytes(long[] src, int srcOffset, byte[] dst, int dstOffset, int count) {
        for (int i = 0; i < count; i++) {
            long v = src[srcOffset + i];
            int j = dstOffset + i * 8;
            dst[j]     = (byte) (v);
            dst[j + 1] = (byte) (v >>> 8);
            dst[j + 2] = (byte) (v >>> 16);
            dst[j + 3] = (byte) (v >>> 24);
            dst[j + 4] = (byte) (v >>> 32);
            dst[j + 5] = (byte) (v >>> 40);
            dst[j + 6] = (byte) (v >>> 48);
            dst[j + 7] = (byte) (v >>> 56);
        }
    }
}
