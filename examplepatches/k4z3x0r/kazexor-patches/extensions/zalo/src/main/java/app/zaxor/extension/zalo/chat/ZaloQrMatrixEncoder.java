/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/ZaloQrMatrixEncoder.java
// Java / Android API 26+ / 100% clean-room pure-Java ISO/IEC 18004 QR Code encoder (Byte mode, ECC Level M, V1–V10)

package app.zaxor.extension.zalo.chat;

import java.nio.charset.StandardCharsets;

/**
 * 100% clean-room pure-Java ISO/IEC 18004 QR Code matrix encoder (Byte Mode, Error Correction
 * Level M = 15% recovery, Versions 1–10 supporting up to 213 UTF-8 bytes).
 *
 * <p>Designed specifically for offline EMVCo VietQR (NAPAS247) payment cards with zero third-party
 * dependencies, zero reflection, and zero network calls.</p>
 */
public final class ZaloQrMatrixEncoder {

    private static final int MAX_VERSION = 10;
    private static final int GF_POLY = 0x11D; // x^8 + x^4 + x^3 + x^2 + 1
    private static final int[] GF_EXP = new int[512];
    private static final int[] GF_LOG = new int[256];

    static {
        int x = 1;
        for (int i = 0; i < 255; i++) {
            GF_EXP[i] = x;
            GF_LOG[x] = i;
            x <<= 1;
            if ((x & 0x100) != 0) {
                x ^= GF_POLY;
            }
        }
        for (int i = 255; i < 512; i++) {
            GF_EXP[i] = GF_EXP[i - 255];
        }
    }

    // ISO/IEC 18004 Table 9 — Error Correction Level M parameters indexed by version (1..10):
    // { totalDataCodewords, ecPerBlock, group1Blocks, group1Data, group2Blocks, group2Data }
    private static final int[][] LEVEL_M_SPEC = {
        null, // index 0 unused
        {  16, 10, 1, 16, 0,  0 }, // V1  (21x21, max 14 bytes)
        {  28, 16, 1, 28, 0,  0 }, // V2  (25x25, max 26 bytes)
        {  44, 26, 1, 44, 0,  0 }, // V3  (29x29, max 42 bytes)
        {  64, 18, 2, 32, 0,  0 }, // V4  (33x33, max 62 bytes)
        {  86, 24, 2, 43, 0,  0 }, // V5  (37x37, max 84 bytes)
        { 108, 16, 4, 27, 0,  0 }, // V6  (41x41, max 106 bytes)
        { 124, 18, 4, 31, 0,  0 }, // V7  (45x45, max 122 bytes)
        { 154, 22, 2, 38, 2, 39 }, // V8  (49x49, max 152 bytes)
        { 182, 22, 3, 36, 2, 37 }, // V9  (53x53, max 180 bytes)
        { 216, 26, 4, 43, 1, 44 }, // V10 (57x57, max 213 bytes)
    };

    // ISO/IEC 18004 Annex E — Alignment pattern center coordinates per version (1..10).
    private static final int[][] ALIGNMENT_CENTERS = {
        null,
        {},
        { 6, 18 },
        { 6, 22 },
        { 6, 26 },
        { 6, 30 },
        { 6, 34 },
        { 6, 22, 38 },
        { 6, 24, 42 },
        { 6, 26, 46 },
        { 6, 28, 50 },
    };

    private ZaloQrMatrixEncoder() { }

    /** Immutable encoded QR matrix. */
    public static final class QrMatrix {
        public final int version;
        public final int size;
        public final int mask;
        private final boolean[] modules;

        QrMatrix(int version, int size, int mask, boolean[] modules) {
            this.version = version;
            this.size = size;
            this.mask = mask;
            this.modules = modules;
        }

        public boolean isDark(int x, int y) {
            if (x < 0 || y < 0 || x >= size || y >= size) return false;
            return modules[y * size + x];
        }
    }

    /** Encodes a UTF-8 string into an ISO/IEC 18004 QR Code matrix (ECC Level M). */
    public static QrMatrix encode(String text) {
        if (text == null || text.isEmpty()) {
            throw new IllegalArgumentException("QR payload must not be empty");
        }
        byte[] utf8 = text.getBytes(StandardCharsets.UTF_8);
        int version = pickVersion(utf8.length);
        if (version < 0) {
            throw new IllegalArgumentException("QR payload exceeds V10-M capacity (213 bytes): " + utf8.length);
        }

        int[] spec = LEVEL_M_SPEC[version];
        byte[] dataCodewords = encodeDataCodewords(utf8, version, spec[0]);
        byte[] finalCodewords = interleaveWithReedSolomon(dataCodewords, spec);

        int size = 17 + version * 4;
        boolean[] baseModules = new boolean[size * size];
        boolean[] isFunction = new boolean[size * size];

        placeFunctionPatterns(baseModules, isFunction, size, version);
        placeDataBits(baseModules, isFunction, size, finalCodewords);

        int bestMask = 0;
        int bestPenalty = Integer.MAX_VALUE;
        boolean[] bestModules = null;

        for (int mask = 0; mask < 8; mask++) {
            boolean[] candidate = baseModules.clone();
            applyMask(candidate, isFunction, size, mask);
            placeFormatBits(candidate, size, mask);
            if (version >= 7) {
                placeVersionBits(candidate, size, version);
            }
            int penalty = computePenaltyScore(candidate, size);
            if (penalty < bestPenalty) {
                bestPenalty = penalty;
                bestMask = mask;
                bestModules = candidate;
            }
        }
        return new QrMatrix(version, size, bestMask, bestModules);
    }

    /** Selects the smallest QR version (1..10) that fits {@code byteLen} bytes at ECC Level M. */
    public static int pickVersion(int byteLen) {
        for (int v = 1; v <= MAX_VERSION; v++) {
            int dataCap = LEVEL_M_SPEC[v][0];
            int countBits = v <= 9 ? 8 : 16;
            int totalBitsNeeded = 4 + countBits + byteLen * 8;
            if (totalBitsNeeded <= dataCap * 8) {
                return v;
            }
        }
        return -1;
    }

    /** Computes GF(256) Reed-Solomon parity bytes for {@code data} of length {@code ecCount}. */
    public static byte[] computeReedSolomon(byte[] data, int ecCount) {
        int[] gen = buildRsGenerator(ecCount);
        int[] rem = new int[ecCount];
        for (byte b : data) {
            int factor = (b & 0xFF) ^ rem[0];
            System.arraycopy(rem, 1, rem, 0, ecCount - 1);
            rem[ecCount - 1] = 0;
            if (factor != 0) {
                for (int j = 0; j < ecCount; j++) {
                    rem[j] ^= gfMul(gen[j], factor);
                }
            }
        }
        byte[] out = new byte[ecCount];
        for (int i = 0; i < ecCount; i++) {
            out[i] = (byte) rem[i];
        }
        return out;
    }

    /** Evaluates polynomial (data || ec) at generator roots alpha^0..alpha^(ecCount-1); 0 iff valid. */
    public static boolean verifyReedSolomonSyndrome(byte[] data, byte[] ec) {
        int ecCount = ec.length;
        for (int rootIdx = 0; rootIdx < ecCount; rootIdx++) {
            int alpha = GF_EXP[rootIdx];
            int acc = 0;
            for (byte b : data) {
                acc = gfMul(acc, alpha) ^ (b & 0xFF);
            }
            for (byte b : ec) {
                acc = gfMul(acc, alpha) ^ (b & 0xFF);
            }
            if (acc != 0) return false;
        }
        return true;
    }

    /** Computes ISO/IEC 18004 BCH(15,5) format bits for ECC Level M (ecBits = 0b00) and mask 0..7. */
    public static int computeFormatBitsLevelM(int mask) {
        int data = mask & 0x07; // Level M = 00 in bits 4..3
        int rem = data;
        for (int i = 0; i < 10; i++) {
            rem = (rem << 1) ^ (((rem >>> 9) & 1) * 0x537);
        }
        return ((data << 10) | rem) ^ 0x5412;
    }

    /** Computes ISO/IEC 18004 BCH(18,6) version bits for version 7..40. */
    public static int computeVersionBits(int version) {
        int rem = version;
        for (int i = 0; i < 12; i++) {
            rem = (rem << 1) ^ (((rem >>> 11) & 1) * 0x1F25);
        }
        return (version << 12) | rem;
    }

    private static int gfMul(int a, int b) {
        if (a == 0 || b == 0) return 0;
        return GF_EXP[GF_LOG[a] + GF_LOG[b]];
    }

    private static int[] buildRsGenerator(int degree) {
        // Stores coefficients of prod_{i=0}^{degree-1} (x - alpha^i), omitting leading x^degree=1.
        int[] poly = new int[degree];
        poly[degree - 1] = 1;
        int root = 1;
        for (int i = 0; i < degree; i++) {
            for (int j = 0; j < degree; j++) {
                poly[j] = gfMul(poly[j], root);
                if (j + 1 < degree) {
                    poly[j] ^= poly[j + 1];
                }
            }
            root = gfMul(root, 2);
        }
        return poly;
    }

    private static byte[] encodeDataCodewords(byte[] utf8, int version, int dataCap) {
        BitBuffer buf = new BitBuffer(dataCap * 8);
        buf.append(0x04, 4); // Byte mode indicator
        buf.append(utf8.length, version <= 9 ? 8 : 16);
        for (byte b : utf8) {
            buf.append(b & 0xFF, 8);
        }
        int capacityBits = dataCap * 8;
        int terminator = Math.min(4, capacityBits - buf.bitLength);
        if (terminator > 0) {
            buf.append(0, terminator);
        }
        int padBits = (8 - (buf.bitLength % 8)) % 8;
        if (padBits > 0) {
            buf.append(0, padBits);
        }
        int padIdx = 0;
        while (buf.bitLength < capacityBits) {
            buf.append((padIdx & 1) == 0 ? 0xEC : 0x11, 8);
            padIdx++;
        }
        return buf.bytes;
    }

    private static byte[] interleaveWithReedSolomon(byte[] dataCodewords, int[] spec) {
        int ecPerBlock = spec[1];
        int g1Blocks = spec[2];
        int g1Data = spec[3];
        int g2Blocks = spec[4];
        int g2Data = spec[5];
        int totalBlocks = g1Blocks + g2Blocks;

        byte[][] dataBlocks = new byte[totalBlocks][];
        byte[][] ecBlocks = new byte[totalBlocks][];
        int offset = 0;
        for (int i = 0; i < totalBlocks; i++) {
            int len = i < g1Blocks ? g1Data : g2Data;
            byte[] blk = new byte[len];
            System.arraycopy(dataCodewords, offset, blk, 0, len);
            offset += len;
            dataBlocks[i] = blk;
            ecBlocks[i] = computeReedSolomon(blk, ecPerBlock);
        }

        int maxDataLen = Math.max(g1Data, g2Data);
        byte[] result = new byte[dataCodewords.length + totalBlocks * ecPerBlock];
        int pos = 0;
        for (int col = 0; col < maxDataLen; col++) {
            for (int b = 0; b < totalBlocks; b++) {
                if (col < dataBlocks[b].length) {
                    result[pos++] = dataBlocks[b][col];
                }
            }
        }
        for (int col = 0; col < ecPerBlock; col++) {
            for (int b = 0; b < totalBlocks; b++) {
                result[pos++] = ecBlocks[b][col];
            }
        }
        return result;
    }

    private static void placeFunctionPatterns(boolean[] m, boolean[] fn, int size, int version) {
        // Timing patterns
        for (int i = 0; i < size; i++) {
            setFn(m, fn, size, 6, i, (i & 1) == 0);
            setFn(m, fn, size, i, 6, (i & 1) == 0);
        }
        // Three finder patterns + white separators
        placeFinder(m, fn, size, 3, 3);
        placeFinder(m, fn, size, size - 4, 3);
        placeFinder(m, fn, size, 3, size - 4);

        // Alignment patterns
        int[] centers = ALIGNMENT_CENTERS[version];
        for (int cy : centers) {
            for (int cx : centers) {
                if ((cx == 6 && cy == 6)
                        || (cx == 6 && cy == centers[centers.length - 1])
                        || (cy == 6 && cx == centers[centers.length - 1])) {
                    continue;
                }
                placeAlignment(m, fn, size, cx, cy);
            }
        }

        // Reserve format info areas (filled per mask later)
        for (int i = 0; i <= 5; i++) {
            setFn(m, fn, size, 8, i, false);
            setFn(m, fn, size, i, 8, false);
        }
        setFn(m, fn, size, 8, 7, false);
        setFn(m, fn, size, 8, 8, false);
        setFn(m, fn, size, 7, 8, false);
        for (int i = 0; i < 8; i++) {
            setFn(m, fn, size, size - 1 - i, 8, false);
        }
        for (int i = 0; i < 7; i++) {
            setFn(m, fn, size, 8, size - 1 - i, false);
        }
        // Fixed dark module at (8, size - 8)
        setFn(m, fn, size, 8, size - 8, true);

        // Reserve version info areas for V7+
        if (version >= 7) {
            for (int i = 0; i < 6; i++) {
                for (int j = 0; j < 3; j++) {
                    setFn(m, fn, size, size - 11 + j, i, false);
                    setFn(m, fn, size, i, size - 11 + j, false);
                }
            }
        }
    }

    private static void placeFinder(boolean[] m, boolean[] fn, int size, int cx, int cy) {
        for (int dy = -4; dy <= 4; dy++) {
            for (int dx = -4; dx <= 4; dx++) {
                int x = cx + dx;
                int y = cy + dy;
                if (x < 0 || y < 0 || x >= size || y >= size) continue;
                int dist = Math.max(Math.abs(dx), Math.abs(dy));
                boolean dark = dist != 2 && dist != 4;
                setFn(m, fn, size, x, y, dark);
            }
        }
    }

    private static void placeAlignment(boolean[] m, boolean[] fn, int size, int cx, int cy) {
        for (int dy = -2; dy <= 2; dy++) {
            for (int dx = -2; dx <= 2; dx++) {
                int dist = Math.max(Math.abs(dx), Math.abs(dy));
                setFn(m, fn, size, cx + dx, cy + dy, dist != 1);
            }
        }
    }

    private static void placeDataBits(boolean[] m, boolean[] fn, int size, byte[] codewords) {
        int bitIdx = 0;
        int totalBits = codewords.length * 8;
        boolean upward = true;
        for (int right = size - 1; right >= 1; right -= 2) {
            if (right == 6) right = 5; // Skip vertical timing column
            for (int step = 0; step < size; step++) {
                int y = upward ? (size - 1 - step) : step;
                for (int j = 0; j < 2; j++) {
                    int x = right - j;
                    int idx = y * size + x;
                    if (!fn[idx]) {
                        boolean dark = false;
                        if (bitIdx < totalBits) {
                            dark = ((codewords[bitIdx >>> 3] >>> (7 - (bitIdx & 7))) & 1) != 0;
                            bitIdx++;
                        }
                        m[idx] = dark;
                    }
                }
            }
            upward = !upward;
        }
    }

    private static void applyMask(boolean[] m, boolean[] fn, int size, int mask) {
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                int idx = y * size + x;
                if (fn[idx]) continue;
                boolean invert;
                switch (mask) {
                    case 0: invert = ((x + y) % 2) == 0; break;
                    case 1: invert = (y % 2) == 0; break;
                    case 2: invert = (x % 3) == 0; break;
                    case 3: invert = ((x + y) % 3) == 0; break;
                    case 4: invert = (((y / 2) + (x / 3)) % 2) == 0; break;
                    case 5: invert = ((x * y) % 2 + (x * y) % 3) == 0; break;
                    case 6: invert = ((((x * y) % 2) + ((x * y) % 3)) % 2) == 0; break;
                    case 7: invert = ((((x + y) % 2) + ((x * y) % 3)) % 2) == 0; break;
                    default: invert = false; break;
                }
                if (invert) {
                    m[idx] = !m[idx];
                }
            }
        }
    }

    private static void placeFormatBits(boolean[] m, int size, int mask) {
        int bits = computeFormatBitsLevelM(mask);
        // Copy 1: around top-left finder
        for (int i = 0; i <= 5; i++) {
            m[i * size + 8] = ((bits >>> i) & 1) != 0;
        }
        m[7 * size + 8] = ((bits >>> 6) & 1) != 0;
        m[8 * size + 8] = ((bits >>> 7) & 1) != 0;
        m[8 * size + 7] = ((bits >>> 8) & 1) != 0;
        for (int i = 9; i < 15; i++) {
            m[8 * size + (14 - i)] = ((bits >>> i) & 1) != 0;
        }
        // Copy 2: bottom-left and top-right
        for (int i = 0; i < 8; i++) {
            m[8 * size + (size - 1 - i)] = ((bits >>> i) & 1) != 0;
        }
        for (int i = 8; i < 15; i++) {
            m[(size - 15 + i) * size + 8] = ((bits >>> i) & 1) != 0;
        }
        m[(size - 8) * size + 8] = true;
    }

    private static void placeVersionBits(boolean[] m, int size, int version) {
        int bits = computeVersionBits(version);
        for (int i = 0; i < 18; i++) {
            boolean dark = ((bits >>> i) & 1) != 0;
            int a = size - 11 + (i % 3);
            int b = i / 3;
            m[a * size + b] = dark;
            m[b * size + a] = dark;
        }
    }

    private static int computePenaltyScore(boolean[] m, int size) {
        int penalty = 0;
        // N1: adjacent same-color runs >= 5 in rows and columns
        for (int y = 0; y < size; y++) {
            boolean runColor = m[y * size];
            int runLen = 1;
            for (int x = 1; x < size; x++) {
                boolean cur = m[y * size + x];
                if (cur == runColor) {
                    runLen++;
                } else {
                    if (runLen >= 5) penalty += 3 + (runLen - 5);
                    runColor = cur;
                    runLen = 1;
                }
            }
            if (runLen >= 5) penalty += 3 + (runLen - 5);
        }
        for (int x = 0; x < size; x++) {
            boolean runColor = m[x];
            int runLen = 1;
            for (int y = 1; y < size; y++) {
                boolean cur = m[y * size + x];
                if (cur == runColor) {
                    runLen++;
                } else {
                    if (runLen >= 5) penalty += 3 + (runLen - 5);
                    runColor = cur;
                    runLen = 1;
                }
            }
            if (runLen >= 5) penalty += 3 + (runLen - 5);
        }
        // N2: 2x2 same-color blocks
        for (int y = 0; y < size - 1; y++) {
            for (int x = 0; x < size - 1; x++) {
                boolean c = m[y * size + x];
                if (c == m[y * size + x + 1]
                        && c == m[(y + 1) * size + x]
                        && c == m[(y + 1) * size + x + 1]) {
                    penalty += 3;
                }
            }
        }
        // N3: finder-like 1:1:3:1:1 patterns with 4 light modules on either side
        for (int y = 0; y < size; y++) {
            for (int x = 0; x <= size - 11; x++) {
                if (matchesFinderLikeRow(m, size, y, x)) penalty += 40;
            }
        }
        for (int x = 0; x < size; x++) {
            for (int y = 0; y <= size - 11; y++) {
                if (matchesFinderLikeCol(m, size, x, y)) penalty += 40;
            }
        }
        // N4: dark/light balance
        int darkCount = 0;
        for (boolean b : m) {
            if (b) darkCount++;
        }
        int total = size * size;
        int k = Math.abs(darkCount * 20 - total * 10) / total;
        penalty += k * 10;
        return penalty;
    }

    private static boolean matchesFinderLikeRow(boolean[] m, int size, int y, int x) {
        int base = y * size + x;
        boolean patA = m[base] && !m[base + 1] && m[base + 2] && m[base + 3] && m[base + 4]
            && !m[base + 5] && m[base + 6] && !m[base + 7] && !m[base + 8] && !m[base + 9] && !m[base + 10];
        boolean patB = !m[base] && !m[base + 1] && !m[base + 2] && !m[base + 3] && m[base + 4]
            && !m[base + 5] && m[base + 6] && m[base + 7] && m[base + 8] && !m[base + 9] && m[base + 10];
        return patA || patB;
    }

    private static boolean matchesFinderLikeCol(boolean[] m, int size, int x, int y) {
        boolean patA = m[y * size + x] && !m[(y + 1) * size + x] && m[(y + 2) * size + x]
            && m[(y + 3) * size + x] && m[(y + 4) * size + x] && !m[(y + 5) * size + x]
            && m[(y + 6) * size + x] && !m[(y + 7) * size + x] && !m[(y + 8) * size + x]
            && !m[(y + 9) * size + x] && !m[(y + 10) * size + x];
        boolean patB = !m[y * size + x] && !m[(y + 1) * size + x] && !m[(y + 2) * size + x]
            && !m[(y + 3) * size + x] && m[(y + 4) * size + x] && !m[(y + 5) * size + x]
            && m[(y + 6) * size + x] && m[(y + 7) * size + x] && m[(y + 8) * size + x]
            && !m[(y + 9) * size + x] && m[(y + 10) * size + x];
        return patA || patB;
    }

    private static void setFn(boolean[] m, boolean[] fn, int size, int x, int y, boolean dark) {
        int idx = y * size + x;
        m[idx] = dark;
        fn[idx] = true;
    }

    private static final class BitBuffer {
        final byte[] bytes;
        int bitLength;

        BitBuffer(int capacityBits) {
            this.bytes = new byte[(capacityBits + 7) / 8];
        }

        void append(int value, int count) {
            for (int i = count - 1; i >= 0; i--) {
                if (((value >>> i) & 1) != 0) {
                    bytes[bitLength >>> 3] |= (byte) (1 << (7 - (bitLength & 7)));
                }
                bitLength++;
            }
        }
    }
}
