package dev.materialtidal.extension.tidal.jam;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Pure-Java ISO/IEC 18004 Byte-Mode QR Code generator (Versions 1–10, Error Correction Level M).
 * Zero Android or third-party dependencies. Produces a square {@code N × N} boolean matrix where
 * {@code true} represents a dark module.
 */
public final class JamQrCodeGenerator {

    // Pure-Java expressive primitive decomposition constants (shared with ExpressiveQrCodeView).
    public static final int PRIM_SINGLE_CIRCLE = 0;
    public static final int PRIM_SINGLE_SQUIRCLE = 1;
    public static final int PRIM_SINGLE_TEARDROP = 2;
    public static final int PRIM_PILL_H = 3;
    public static final int PRIM_PILL_V = 4;
    public static final int PRIM_BLOCK_COOKIE_8 = 5;
    public static final int PRIM_BLOCK_COOKIE_6 = 6;
    public static final int PRIM_BLOCK_CLOVER_4 = 7;
    public static final int PRIM_BLOCK_CIRCLE = 8;

    // Curated QR-safe Material 3 Expressive outer shapes (cycle order on tap).
    public static final int SHAPE_M3_COOKIE_12 = 0;
    public static final int SHAPE_M3_COOKIE_8 = 1;
    public static final int SHAPE_M3_SQUIRCLE = 2;
    public static final int SHAPE_M3_CLOVER_4 = 3;
    public static final int SHAPE_M3_COUNT = 4;

    /**
     * Normalized polar radius ({@code r(theta) <= 1.0}) for the 4 curated QR-safe M3 Expressive
     * silhouettes. Every shape is phase-aligned so lobes peak at 45°/135°/225°/315° directly
     * behind the QR code's square corners for maximum quiet-zone clearance.
     */
    public static float m3ShapeRadiusNorm(int shapeKind, double thetaRad) {
        int kind = ((shapeKind % SHAPE_M3_COUNT) + SHAPE_M3_COUNT) % SHAPE_M3_COUNT;
        double r;
        switch (kind) {
            case SHAPE_M3_COOKIE_12:
                // 12-petal M3 Expressive Soft Burst / Cookie; peaks align at 15/45/75/105/... deg
                r = 0.948 - 0.048 * Math.cos(12.0 * thetaRad) - 0.004 * Math.cos(24.0 * thetaRad);
                break;
            case SHAPE_M3_COOKIE_8:
                // 8-petal M3 Expressive Cookie; peaks align at 0/45/90/135/... deg
                r = 0.935 + 0.056 * Math.cos(8.0 * thetaRad) - 0.009 * Math.cos(16.0 * thetaRad);
                break;
            case SHAPE_M3_SQUIRCLE: {
                // Continuous M3 superellipse (p = 3.8), normalized so 45 deg corners hit 1.00
                double c = Math.abs(Math.cos(thetaRad));
                double s = Math.abs(Math.sin(thetaRad));
                double p = 3.8;
                double superR = Math.pow(Math.pow(c, p) + Math.pow(s, p), -1.0 / p);
                double superNorm = Math.pow(2.0, 0.5 - 1.0 / p);
                r = superR / superNorm;
                break;
            }
            case SHAPE_M3_CLOVER_4:
            default:
                // 4-leaf M3 Expressive Clover; plump lobes at 45/135/225/315 deg
                r = 0.915 - 0.072 * Math.cos(4.0 * thetaRad) - 0.012 * Math.cos(8.0 * thetaRad);
                break;
        }
        return (float) Math.max(0.78, Math.min(1.0, r));
    }

    /**
     * Computes the largest QR matrix side fraction (relative to the square view width) that keeps
     * a clean high-contrast quiet zone around the entire QR matrix inside the chosen M3 shape.
     */
    public static float computeSafeMatrixScale(int shapeKind, int moduleCount) {
        int n = Math.max(21, moduleCount);
        float blobRadiusFrac = 0.474f; // Leaves space for subtle outer tonal aura inside 0.50
        float quietModules = 2.0f;
        float cornerR = m3ShapeRadiusNorm(shapeKind, Math.PI * 0.25) * blobRadiusFrac;
        float cornerScale = cornerR / (float) (Math.sqrt(2.0) * (0.5 + quietModules / n));

        // Also check the tightest angle (worst-case along the quiet-zone square perimeter).
        float minEdgeScale = Float.MAX_VALUE;
        double half = 0.5 + (quietModules * 0.85) / n;
        for (int i = 0; i <= 16; i++) {
            double t = -1.0 + (2.0 * i) / 16.0;
            double x = half;
            double y = t * half;
            double theta = Math.atan2(y, x);
            double dist = Math.hypot(x, y);
            float allowedH = (m3ShapeRadiusNorm(shapeKind, theta) * blobRadiusFrac) / (float) dist;
            double thetaV = Math.atan2(x, y);
            float allowedV = (m3ShapeRadiusNorm(shapeKind, thetaV) * blobRadiusFrac) / (float) dist;
            minEdgeScale = Math.min(minEdgeScale, Math.min(allowedH, allowedV));
        }

        float safe = Math.min(cornerScale, minEdgeScale);
        return Math.max(0.48f, Math.min(0.62f, safe));
    }

    public static final class QrPrimitive {
        public final int kind;
        public final int x;
        public final int y;
        public final int w;
        public final int h;
        public final int colorSlot;
        public final int cornerVariant;

        public QrPrimitive(int kind, int x, int y, int w, int h, int colorSlot, int cornerVariant) {
            this.kind = kind;
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.colorSlot = colorSlot;
            this.cornerVariant = cornerVariant;
        }
    }

    public static final class QrLayout {
        public final int size;
        public final List<QrPrimitive> primitives;

        public QrLayout(int size, List<QrPrimitive> primitives) {
            this.size = size;
            this.primitives = primitives;
        }
    }

    public static boolean isInFinderArea(int x, int y, int n) {
        return (x <= 7 && y <= 7)
                || (x >= n - 8 && y <= 7)
                || (x <= 7 && y >= n - 8);
    }

    /**
     * Pure-Java greedy decomposition of non-finder dark QR modules into non-overlapping
     * 2x2 expressive motifs, horizontal/vertical capsule pills (length 2..4), and single dots.
     * Guarantees 100% dark module coverage with zero overlaps.
     */
    public static QrLayout decomposeDataPrimitives(boolean[][] matrix) {
        if (matrix == null || matrix.length == 0) {
            return new QrLayout(0, new ArrayList<>());
        }
        int n = matrix.length;
        boolean[][] used = new boolean[n][n];
        List<QrPrimitive> out = new ArrayList<>();

        for (int y = 0; y < n - 1; y++) {
            for (int x = 0; x < n - 1; x++) {
                if (!canUse(matrix, used, x, y, n)
                        || !canUse(matrix, used, x + 1, y, n)
                        || !canUse(matrix, used, x, y + 1, n)
                        || !canUse(matrix, used, x + 1, y + 1, n)) {
                    continue;
                }
                int h = cellHash(x, y, 17);
                int mod = h & 7;
                int kind;
                if (mod == 0 || mod == 1) {
                    kind = PRIM_BLOCK_COOKIE_8;
                } else if (mod == 2 || mod == 3) {
                    kind = PRIM_BLOCK_COOKIE_6;
                } else if (mod == 4 || mod == 5) {
                    kind = PRIM_BLOCK_CLOVER_4;
                } else {
                    kind = PRIM_BLOCK_CIRCLE;
                }
                int colorSlot = (h & 3) == 0 ? 0 : 1;
                out.add(new QrPrimitive(kind, x, y, 2, 2, colorSlot, 0));
                used[y][x] = true;
                used[y][x + 1] = true;
                used[y + 1][x] = true;
                used[y + 1][x + 1] = true;
            }
        }

        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                if (!canUse(matrix, used, x, y, n)) {
                    continue;
                }
                int hLen = 1;
                while (hLen < 4 && canUse(matrix, used, x + hLen, y, n)) {
                    hLen++;
                }
                int vLen = 1;
                while (vLen < 4 && canUse(matrix, used, x, y + vLen, n)) {
                    vLen++;
                }
                boolean preferVert = ((x + y) & 1) == 1;
                if (hLen >= 2 && vLen >= 2) {
                    boolean takeVert = preferVert ? (vLen >= hLen - 1) : (vLen > hLen);
                    if (takeVert) {
                        hLen = 1;
                    } else {
                        vLen = 1;
                    }
                }
                int h = cellHash(x, y, 53);
                if (hLen >= 2) {
                    int colorSlot = (h % 10 < 5) ? 0 : ((h % 10 < 9) ? 1 : 2);
                    out.add(new QrPrimitive(PRIM_PILL_H, x, y, hLen, 1, colorSlot, 0));
                    for (int dx = 0; dx < hLen; dx++) {
                        used[y][x + dx] = true;
                    }
                } else if (vLen >= 2) {
                    int colorSlot = (h % 10 < 5) ? 0 : ((h % 10 < 9) ? 1 : 2);
                    out.add(new QrPrimitive(PRIM_PILL_V, x, y, 1, vLen, colorSlot, 0));
                    for (int dy = 0; dy < vLen; dy++) {
                        used[y + dy][x] = true;
                    }
                }
            }
        }

        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                if (!canUse(matrix, used, x, y, n)) {
                    continue;
                }
                int h = cellHash(x, y, 97);
                int shapePick = h % 6;
                int kind;
                if (shapePick < 2) {
                    kind = PRIM_SINGLE_CIRCLE;
                } else if (shapePick < 4) {
                    kind = PRIM_SINGLE_SQUIRCLE;
                } else {
                    kind = PRIM_SINGLE_TEARDROP;
                }
                int cPick = (h >>> 4) % 10;
                int colorSlot = (cPick < 5) ? 0 : ((cPick < 8) ? 1 : 2);
                out.add(new QrPrimitive(kind, x, y, 1, 1, colorSlot, (h >>> 8) & 3));
                used[y][x] = true;
            }
        }

        return new QrLayout(n, out);
    }

    private static boolean canUse(boolean[][] matrix, boolean[][] used, int x, int y, int n) {
        return x >= 0 && y >= 0 && x < n && y < n
                && !isInFinderArea(x, y, n)
                && matrix[y][x]
                && !used[y][x];
    }

    static int cellHash(int x, int y, int salt) {
        int h = x * 374761393 + y * 668265263 + salt * 2147483647;
        h = (h ^ (h >>> 13)) * 1274126177;
        return (h ^ (h >>> 16)) & 0x7FFFFFFF;
    }

    // ECC Level M parameters for Versions 1..10 (index 1..10).
    // Total data codewords per version.
    private static final int[] TOTAL_DATA_CW = {
            0, 16, 28, 44, 64, 86, 108, 124, 154, 182, 216
    };
    // EC codewords per block.
    private static final int[] EC_CW_PER_BLOCK = {
            0, 10, 16, 26, 18, 24, 16, 18, 22, 22, 26
    };
    // Number of blocks in Group 1.
    private static final int[] G1_BLOCKS = {
            0, 1, 1, 1, 2, 2, 4, 4, 2, 3, 4
    };
    // Data codewords per block in Group 1.
    private static final int[] G1_DATA_CW = {
            0, 16, 28, 44, 32, 43, 27, 31, 38, 36, 43
    };
    // Number of blocks in Group 2.
    private static final int[] G2_BLOCKS = {
            0, 0, 0, 0, 0, 0, 0, 0, 2, 2, 1
    };
    // Data codewords per block in Group 2.
    private static final int[] G2_DATA_CW = {
            0, 0, 0, 0, 0, 0, 0, 0, 39, 37, 44
    };

    // Alignment pattern center positions per version (1..10).
    private static final int[][] ALIGNMENT_POS = {
            {},
            {},
            {6, 18},
            {6, 22},
            {6, 26},
            {6, 30},
            {6, 34},
            {6, 22, 38},
            {6, 24, 42},
            {6, 26, 46},
            {6, 28, 50},
    };

    // GF(256) exp/log tables with primitive polynomial 0x11D.
    private static final int[] GF_EXP = new int[512];
    private static final int[] GF_LOG = new int[256];

    static {
        int x = 1;
        for (int i = 0; i < 255; i++) {
            GF_EXP[i] = x;
            GF_LOG[x] = i;
            x <<= 1;
            if ((x & 0x100) != 0) {
                x ^= 0x11D;
            }
        }
        for (int i = 255; i < 512; i++) {
            GF_EXP[i] = GF_EXP[i - 255];
        }
    }

    private JamQrCodeGenerator() {
    }

    public static boolean[][] encode(String text) {
        byte[] data = (text != null ? text : "").getBytes(StandardCharsets.UTF_8);
        int version = chooseVersion(data.length);
        int size = 17 + version * 4;

        // 1. Build bit stream: Byte mode (0100) + char count + bytes + terminator + pad bytes.
        int dataCapCw = TOTAL_DATA_CW[version];
        int dataCapBits = dataCapCw * 8;
        int countBits = version <= 9 ? 8 : 16;

        BitBuffer bits = new BitBuffer(dataCapBits);
        bits.append(0b0100, 4);
        bits.append(data.length, countBits);
        for (byte b : data) {
            bits.append(b & 0xFF, 8);
        }
        int terminator = Math.min(4, dataCapBits - bits.length);
        bits.append(0, terminator);
        while ((bits.length % 8) != 0) {
            bits.append(0, 1);
        }
        int padIdx = 0;
        while (bits.length < dataCapBits) {
            bits.append((padIdx & 1) == 0 ? 0xEC : 0x11, 8);
            padIdx++;
        }
        byte[] rawData = bits.toByteArray(dataCapCw);

        // 2. Split into blocks, compute Reed-Solomon EC codewords, and interleave.
        byte[] interleaved = interleaveWithEcc(rawData, version);

        // 3. Build function modules matrix.
        boolean[][] baseModules = new boolean[size][size];
        boolean[][] isFunction = new boolean[size][size];

        drawFinderPattern(baseModules, isFunction, 3, 3);
        drawFinderPattern(baseModules, isFunction, size - 4, 3);
        drawFinderPattern(baseModules, isFunction, 3, size - 4);

        // Timing patterns
        for (int i = 8; i < size - 8; i++) {
            boolean dark = (i & 1) == 0;
            setFunction(baseModules, isFunction, i, 6, dark);
            setFunction(baseModules, isFunction, 6, i, dark);
        }

        // Alignment patterns
        int[] align = ALIGNMENT_POS[version];
        for (int cy : align) {
            for (int cx : align) {
                if ((cx == 6 && cy == 6)
                        || (cx == 6 && cy == size - 7)
                        || (cx == size - 7 && cy == 6)) {
                    continue;
                }
                drawAlignmentPattern(baseModules, isFunction, cx, cy);
            }
        }

        // Dark module
        setFunction(baseModules, isFunction, 8, 4 * version + 9, true);

        // Reserve format info areas
        drawFormatInfo(baseModules, isFunction, 0);
        // Version info (versions >= 7)
        if (version >= 7) {
            drawVersionInfo(baseModules, isFunction, version);
        }

        // 4. Place codeword bits in zigzag order.
        placeCodewords(baseModules, isFunction, interleaved);

        // 5. Evaluate all 8 mask patterns and pick lowest penalty score.
        boolean[][] best = null;
        int bestPenalty = Integer.MAX_VALUE;
        for (int mask = 0; mask < 8; mask++) {
            boolean[][] candidate = copyMatrix(baseModules);
            applyMask(candidate, isFunction, mask);
            drawFormatInfo(candidate, isFunction, mask);
            int penalty = computePenalty(candidate);
            if (penalty < bestPenalty) {
                bestPenalty = penalty;
                best = candidate;
            }
        }
        return best;
    }

    private static int chooseVersion(int byteLen) {
        for (int v = 1; v <= 10; v++) {
            int countBits = v <= 9 ? 8 : 16;
            int maxBytes = (TOTAL_DATA_CW[v] * 8 - 4 - countBits) / 8;
            if (byteLen <= maxBytes) {
                return v;
            }
        }
        throw new IllegalArgumentException("QR payload too long for Version 10-M: " + byteLen + " bytes");
    }

    private static byte[] interleaveWithEcc(byte[] rawData, int version) {
        int ecLen = EC_CW_PER_BLOCK[version];
        int g1Count = G1_BLOCKS[version];
        int g1Len = G1_DATA_CW[version];
        int g2Count = G2_BLOCKS[version];
        int g2Len = G2_DATA_CW[version];
        int totalBlocks = g1Count + g2Count;

        byte[][] dataBlocks = new byte[totalBlocks][];
        byte[][] eccBlocks = new byte[totalBlocks][];
        byte[] gen = rsGeneratorPoly(ecLen);

        int offset = 0;
        int maxDataLen = 0;
        for (int i = 0; i < totalBlocks; i++) {
            int blen = i < g1Count ? g1Len : g2Len;
            byte[] block = new byte[blen];
            System.arraycopy(rawData, offset, block, 0, blen);
            offset += blen;
            dataBlocks[i] = block;
            eccBlocks[i] = rsComputeRemainder(block, gen);
            if (blen > maxDataLen) {
                maxDataLen = blen;
            }
        }

        byte[] out = new byte[rawData.length + totalBlocks * ecLen];
        int outIdx = 0;
        for (int i = 0; i < maxDataLen; i++) {
            for (int b = 0; b < totalBlocks; b++) {
                if (i < dataBlocks[b].length) {
                    out[outIdx++] = dataBlocks[b][i];
                }
            }
        }
        for (int i = 0; i < ecLen; i++) {
            for (int b = 0; b < totalBlocks; b++) {
                out[outIdx++] = eccBlocks[b][i];
            }
        }
        return out;
    }

    private static byte[] rsGeneratorPoly(int degree) {
        byte[] result = new byte[degree];
        result[degree - 1] = 1;
        int root = 1;
        for (int i = 0; i < degree; i++) {
            for (int j = 0; j < degree; j++) {
                result[j] = (byte) gfMul(result[j] & 0xFF, root);
                if (j + 1 < degree) {
                    result[j] ^= result[j + 1];
                }
            }
            root = gfMul(root, 2);
        }
        return result;
    }

    private static byte[] rsComputeRemainder(byte[] data, byte[] gen) {
        byte[] rem = new byte[gen.length];
        for (byte b : data) {
            int factor = (b ^ rem[0]) & 0xFF;
            System.arraycopy(rem, 1, rem, 0, rem.length - 1);
            rem[rem.length - 1] = 0;
            for (int i = 0; i < gen.length; i++) {
                rem[i] ^= (byte) gfMul(gen[i] & 0xFF, factor);
            }
        }
        return rem;
    }

    private static int gfMul(int a, int b) {
        if (a == 0 || b == 0) {
            return 0;
        }
        return GF_EXP[GF_LOG[a] + GF_LOG[b]];
    }

    private static void setFunction(boolean[][] m, boolean[][] fn, int x, int y, boolean dark) {
        m[y][x] = dark;
        fn[y][x] = true;
    }

    private static void drawFinderPattern(boolean[][] m, boolean[][] fn, int cx, int cy) {
        int size = m.length;
        for (int dy = -4; dy <= 4; dy++) {
            for (int dx = -4; dx <= 4; dx++) {
                int xx = cx + dx;
                int yy = cy + dy;
                if (xx < 0 || yy < 0 || xx >= size || yy >= size) {
                    continue;
                }
                int dist = Math.max(Math.abs(dx), Math.abs(dy));
                boolean dark = (dist != 2 && dist != 4);
                setFunction(m, fn, xx, yy, dark);
            }
        }
    }

    private static void drawAlignmentPattern(boolean[][] m, boolean[][] fn, int cx, int cy) {
        for (int dy = -2; dy <= 2; dy++) {
            for (int dx = -2; dx <= 2; dx++) {
                int dist = Math.max(Math.abs(dx), Math.abs(dy));
                setFunction(m, fn, cx + dx, cy + dy, dist != 1);
            }
        }
    }

    private static void drawFormatInfo(boolean[][] m, boolean[][] fn, int mask) {
        int size = m.length;
        // EC Level M indicator bits = 00
        int data = (0b00 << 3) | (mask & 7);
        int rem = data;
        for (int i = 0; i < 10; i++) {
            rem = (rem << 1) ^ (((rem >>> 9) & 1) * 0x537);
        }
        int bits = ((data << 10) | rem) ^ 0x5412;

        // First copy (around top-left finder)
        for (int i = 0; i <= 5; i++) {
            setFunction(m, fn, 8, i, ((bits >>> i) & 1) != 0);
        }
        setFunction(m, fn, 8, 7, ((bits >>> 6) & 1) != 0);
        setFunction(m, fn, 8, 8, ((bits >>> 7) & 1) != 0);
        setFunction(m, fn, 7, 8, ((bits >>> 8) & 1) != 0);
        for (int i = 9; i < 15; i++) {
            setFunction(m, fn, 14 - i, 8, ((bits >>> i) & 1) != 0);
        }

        // Second copy (top-right and bottom-left)
        for (int i = 0; i < 8; i++) {
            setFunction(m, fn, size - 1 - i, 8, ((bits >>> i) & 1) != 0);
        }
        for (int i = 8; i < 15; i++) {
            setFunction(m, fn, 8, size - 15 + i, ((bits >>> i) & 1) != 0);
        }
    }

    private static void drawVersionInfo(boolean[][] m, boolean[][] fn, int version) {
        int size = m.length;
        int rem = version;
        for (int i = 0; i < 12; i++) {
            rem = (rem << 1) ^ (((rem >>> 11) & 1) * 0x1F25);
        }
        int bits = (version << 12) | rem;
        for (int i = 0; i < 18; i++) {
            boolean bit = ((bits >>> i) & 1) != 0;
            int a = size - 11 + (i % 3);
            int b = i / 3;
            setFunction(m, fn, a, b, bit);
            setFunction(m, fn, b, a, bit);
        }
    }

    private static void placeCodewords(boolean[][] m, boolean[][] fn, byte[] data) {
        int size = m.length;
        int bitIdx = 0;
        int totalBits = data.length * 8;
        for (int right = size - 1; right >= 1; right -= 2) {
            if (right == 6) {
                right = 5;
            }
            for (int vert = 0; vert < size; vert++) {
                for (int j = 0; j < 2; j++) {
                    int x = right - j;
                    boolean upward = ((right + 1) & 2) == 0;
                    int y = upward ? (size - 1 - vert) : vert;
                    if (!fn[y][x] && bitIdx < totalBits) {
                        int b = data[bitIdx >>> 3] & 0xFF;
                        m[y][x] = ((b >>> (7 - (bitIdx & 7))) & 1) != 0;
                        bitIdx++;
                    }
                }
            }
        }
    }

    private static void applyMask(boolean[][] m, boolean[][] fn, int mask) {
        int size = m.length;
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                if (fn[y][x]) {
                    continue;
                }
                boolean invert;
                switch (mask) {
                    case 0:
                        invert = ((x + y) & 1) == 0;
                        break;
                    case 1:
                        invert = (y & 1) == 0;
                        break;
                    case 2:
                        invert = (x % 3) == 0;
                        break;
                    case 3:
                        invert = ((x + y) % 3) == 0;
                        break;
                    case 4:
                        invert = (((x / 3) + (y / 2)) & 1) == 0;
                        break;
                    case 5:
                        invert = ((x * y) % 2) + ((x * y) % 3) == 0;
                        break;
                    case 6:
                        invert = ((((x * y) % 2) + ((x * y) % 3)) & 1) == 0;
                        break;
                    case 7:
                        invert = ((((x + y) % 2) + ((x * y) % 3)) & 1) == 0;
                        break;
                    default:
                        invert = false;
                        break;
                }
                if (invert) {
                    m[y][x] = !m[y][x];
                }
            }
        }
    }

    private static int computePenalty(boolean[][] m) {
        int size = m.length;
        int penalty = 0;

        // Rule 1: Runs of 5+ same-colored modules in rows and columns.
        for (int y = 0; y < size; y++) {
            int run = 1;
            for (int x = 1; x < size; x++) {
                if (m[y][x] == m[y][x - 1]) {
                    run++;
                    if (run == 5) penalty += 3;
                    else if (run > 5) penalty += 1;
                } else {
                    run = 1;
                }
            }
        }
        for (int x = 0; x < size; x++) {
            int run = 1;
            for (int y = 1; y < size; y++) {
                if (m[y][x] == m[y - 1][x]) {
                    run++;
                    if (run == 5) penalty += 3;
                    else if (run > 5) penalty += 1;
                } else {
                    run = 1;
                }
            }
        }

        // Rule 2: 2x2 blocks of same color.
        for (int y = 0; y < size - 1; y++) {
            for (int x = 0; x < size - 1; x++) {
                boolean c = m[y][x];
                if (c == m[y][x + 1] && c == m[y + 1][x] && c == m[y + 1][x + 1]) {
                    penalty += 3;
                }
            }
        }

        // Rule 3: Finder-like 1:1:3:1:1 patterns.
        for (int y = 0; y < size; y++) {
            for (int x = 0; x <= size - 11; x++) {
                if (matchesFinderLikeH(m, x, y)) {
                    penalty += 40;
                }
            }
        }
        for (int x = 0; x < size; x++) {
            for (int y = 0; y <= size - 11; y++) {
                if (matchesFinderLikeV(m, x, y)) {
                    penalty += 40;
                }
            }
        }

        // Rule 4: Dark/light balance.
        int dark = 0;
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                if (m[y][x]) dark++;
            }
        }
        int total = size * size;
        int k = Math.abs(dark * 20 - total * 10) / total;
        penalty += k * 10;

        return penalty;
    }

    private static boolean matchesFinderLikeH(boolean[][] m, int x, int y) {
        boolean a = m[y][x] && !m[y][x + 1] && m[y][x + 2] && m[y][x + 3] && m[y][x + 4]
                && !m[y][x + 5] && m[y][x + 6] && !m[y][x + 7] && !m[y][x + 8] && !m[y][x + 9] && !m[y][x + 10];
        boolean b = !m[y][x] && !m[y][x + 1] && !m[y][x + 2] && !m[y][x + 3] && m[y][x + 4]
                && !m[y][x + 5] && m[y][x + 6] && m[y][x + 7] && m[y][x + 8] && !m[y][x + 9] && m[y][x + 10];
        return a || b;
    }

    private static boolean matchesFinderLikeV(boolean[][] m, int x, int y) {
        boolean a = m[y][x] && !m[y + 1][x] && m[y + 2][x] && m[y + 3][x] && m[y + 4][x]
                && !m[y + 5][x] && m[y + 6][x] && !m[y + 7][x] && !m[y + 8][x] && !m[y + 9][x] && !m[y + 10][x];
        boolean b = !m[y][x] && !m[y + 1][x] && !m[y + 2][x] && !m[y + 3][x] && m[y + 4][x]
                && !m[y + 5][x] && m[y + 6][x] && m[y + 7][x] && m[y + 8][x] && !m[y + 9][x] && m[y + 10][x];
        return a || b;
    }

    private static boolean[][] copyMatrix(boolean[][] src) {
        int size = src.length;
        boolean[][] out = new boolean[size][size];
        for (int i = 0; i < size; i++) {
            System.arraycopy(src[i], 0, out[i], 0, size);
        }
        return out;
    }

    private static final class BitBuffer {
        final int[] data;
        int length;

        BitBuffer(int capacityBits) {
            this.data = new int[(capacityBits + 7) / 8];
        }

        void append(int val, int numBits) {
            for (int i = numBits - 1; i >= 0; i--) {
                int bit = (val >>> i) & 1;
                if (bit == 1) {
                    data[length >>> 3] |= (1 << (7 - (length & 7)));
                }
                length++;
            }
        }

        byte[] toByteArray(int byteLen) {
            byte[] out = new byte[byteLen];
            for (int i = 0; i < byteLen && i < data.length; i++) {
                out[i] = (byte) data[i];
            }
            return out;
        }
    }
}
