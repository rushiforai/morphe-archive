/*
 * NeuQuant Neural-Net Quantization Algorithm (Anthony Dekker, 1994; public domain algorithm).
 * Adapted for animated GIF export in NewX downloads.
 */

package app.morphe.extension.newx.misc;

/**
 * 256-color neural-net color quantizer producing a compact RGB palette and nearest-color lookup
 * for GIF89a encoding.
 */
final class NeuQuant {
    private static final int NET_SIZE = 256;
    private static final int PRIME_1 = 499;
    private static final int PRIME_2 = 491;
    private static final int PRIME_3 = 487;
    private static final int PRIME_4 = 503;
    private static final int MIN_PICTURE_BYTES = 3 * PRIME_4;

    private static final int MAX_NET_POS = NET_SIZE - 1;
    private static final int NET_BIAS_SHIFT = 4;
    private static final int N_CYCLES = 100;

    private static final int INT_BIAS_SHIFT = 16;
    private static final int INT_BIAS = 1 << INT_BIAS_SHIFT;
    private static final int GAMMA_SHIFT = 10;
    private static final int BETA_SHIFT = 10;
    private static final int BETA = INT_BIAS >> BETA_SHIFT;
    private static final int BETA_GAMMA = INT_BIAS << (GAMMA_SHIFT - BETA_SHIFT);

    private static final int INIT_RAD = NET_SIZE >> 3;
    private static final int RADIUS_BIAS_SHIFT = 6;
    private static final int RADIUS_BIAS = 1 << RADIUS_BIAS_SHIFT;
    private static final int INIT_RADIUS = INIT_RAD * RADIUS_BIAS;
    private static final int RADIUS_DEC = 30;

    private static final int ALPHA_BIAS_SHIFT = 10;
    private static final int INIT_ALPHA = 1 << ALPHA_BIAS_SHIFT;

    private static final int RAD_BIAS_SHIFT = 8;
    private static final int RAD_BIAS = 1 << RAD_BIAS_SHIFT;
    private static final int ALPHA_RAD_B_SHIFT = ALPHA_BIAS_SHIFT + RAD_BIAS_SHIFT;
    private static final int ALPHA_RAD_BIAS = 1 << ALPHA_RAD_B_SHIFT;

    private byte[] picture;
    private int lengthCount;
    private int sampleFactor;

    private final int[][] network = new int[NET_SIZE][4];
    private final int[] netIndex = new int[256];
    private final int[] bias = new int[NET_SIZE];
    private final int[] freq = new int[NET_SIZE];
    private final int[] radPower = new int[INIT_RAD];
    private final byte[] colorMapBuf = new byte[3 * NET_SIZE];
    private final int[] indexBuf = new int[NET_SIZE];

    NeuQuant() {
    }

    NeuQuant(byte[] bgrPixels, int length, int sample) {
        reset(bgrPixels, length, sample);
    }

    void reset(byte[] bgrPixels, int length, int sample) {
        picture = bgrPixels;
        lengthCount = length;
        sampleFactor = Math.max(1, Math.min(30, sample));
        for (int i = 0; i < NET_SIZE; i++) {
            int[] p = network[i];
            int init = (i << (NET_BIAS_SHIFT + 8)) / NET_SIZE;
            p[0] = init;
            p[1] = init;
            p[2] = init;
            freq[i] = INT_BIAS / NET_SIZE;
            bias[i] = 0;
        }
    }

    /** Returns the Manhattan RGB distance between (b, g, r) and the quantized palette entry. */
    int colorDistance(int b, int g, int r, int paletteIndex) {
        int off = (paletteIndex & 0xFF) * 3;
        int pr = colorMapBuf[off] & 0xFF;
        int pg = colorMapBuf[off + 1] & 0xFF;
        int pb = colorMapBuf[off + 2] & 0xFF;
        return Math.abs(pr - r) + Math.abs(pg - g) + Math.abs(pb - b);
    }

    byte[] process() {
        learn();
        unbiasNet();
        inxBuild();
        return colorMap();
    }

    int map(int b, int g, int r) {
        int bestD = 1000;
        int best = -1;
        int i = netIndex[g];
        int j = i - 1;
        while (i < NET_SIZE || j >= 0) {
            if (i < NET_SIZE) {
                int[] p = network[i];
                int dist = p[1] - g;
                if (dist >= bestD) {
                    i = NET_SIZE;
                } else {
                    i++;
                    if (dist < 0) dist = -dist;
                    int a = p[0] - b;
                    if (a < 0) a = -a;
                    dist += a;
                    if (dist < bestD) {
                        a = p[2] - r;
                        if (a < 0) a = -a;
                        dist += a;
                        if (dist < bestD) {
                            bestD = dist;
                            best = p[3];
                        }
                    }
                }
            }
            if (j >= 0) {
                int[] p = network[j];
                int dist = g - p[1];
                if (dist >= bestD) {
                    j = -1;
                } else {
                    j--;
                    if (dist < 0) dist = -dist;
                    int a = p[0] - b;
                    if (a < 0) a = -a;
                    dist += a;
                    if (dist < bestD) {
                        a = p[2] - r;
                        if (a < 0) a = -a;
                        dist += a;
                        if (dist < bestD) {
                            bestD = dist;
                            best = p[3];
                        }
                    }
                }
            }
        }
        return best;
    }

    private byte[] colorMap() {
        for (int i = 0; i < NET_SIZE; i++) {
            indexBuf[network[i][3]] = i;
        }
        int k = 0;
        for (int i = 0; i < NET_SIZE; i++) {
            int j = indexBuf[i];
            colorMapBuf[k++] = (byte) network[j][2];
            colorMapBuf[k++] = (byte) network[j][1];
            colorMapBuf[k++] = (byte) network[j][0];
        }
        return colorMapBuf;
    }

    private void inxBuild() {
        int previousCol = 0;
        int startPos = 0;
        for (int i = 0; i < NET_SIZE; i++) {
            int[] p = network[i];
            int smallPos = i;
            int smallVal = p[1];
            for (int j = i + 1; j < NET_SIZE; j++) {
                int[] q = network[j];
                if (q[1] < smallVal) {
                    smallPos = j;
                    smallVal = q[1];
                }
            }
            int[] q = network[smallPos];
            if (i != smallPos) {
                for (int c = 0; c < 4; c++) {
                    int tmp = q[c];
                    q[c] = p[c];
                    p[c] = tmp;
                }
            }
            if (smallVal != previousCol) {
                netIndex[previousCol] = (startPos + i) >> 1;
                for (int j = previousCol + 1; j < smallVal; j++) {
                    netIndex[j] = i;
                }
                previousCol = smallVal;
                startPos = i;
            }
        }
        netIndex[previousCol] = (startPos + MAX_NET_POS) >> 1;
        for (int j = previousCol + 1; j < 256; j++) {
            netIndex[j] = MAX_NET_POS;
        }
    }

    private void learn() {
        if (lengthCount < MIN_PICTURE_BYTES) sampleFactor = 1;
        int alphaDec = 30 + ((sampleFactor - 1) / 3);
        int pix = 0;
        int lim = lengthCount;
        int samplePixels = lengthCount / (3 * sampleFactor);
        int delta = Math.max(1, samplePixels / N_CYCLES);
        int alpha = INIT_ALPHA;
        int radius = INIT_RADIUS;

        int rad = radius >> RADIUS_BIAS_SHIFT;
        if (rad <= 1) rad = 0;
        for (int i = 0; i < rad; i++) {
            radPower[i] = alpha * (((rad * rad - i * i) * RAD_BIAS) / (rad * rad));
        }

        int step;
        if (lengthCount < MIN_PICTURE_BYTES) {
            step = 3;
        } else if (lengthCount % PRIME_1 != 0) {
            step = 3 * PRIME_1;
        } else if (lengthCount % PRIME_2 != 0) {
            step = 3 * PRIME_2;
        } else if (lengthCount % PRIME_3 != 0) {
            step = 3 * PRIME_3;
        } else {
            step = 3 * PRIME_4;
        }

        for (int i = 0; i < samplePixels; ) {
            int b = (picture[pix] & 0xFF) << NET_BIAS_SHIFT;
            int g = (picture[pix + 1] & 0xFF) << NET_BIAS_SHIFT;
            int r = (picture[pix + 2] & 0xFF) << NET_BIAS_SHIFT;
            int j = contest(b, g, r);

            alterSingle(alpha, j, b, g, r);
            if (rad != 0) alterNeighbors(rad, j, b, g, r);

            pix += step;
            if (pix >= lim) pix -= lengthCount;

            i++;
            if (i % delta == 0) {
                alpha -= alpha / alphaDec;
                radius -= radius / RADIUS_DEC;
                rad = radius >> RADIUS_BIAS_SHIFT;
                if (rad <= 1) rad = 0;
                for (int k = 0; k < rad; k++) {
                    radPower[k] = alpha * (((rad * rad - k * k) * RAD_BIAS) / (rad * rad));
                }
            }
        }
    }

    private void unbiasNet() {
        for (int i = 0; i < NET_SIZE; i++) {
            network[i][0] >>= NET_BIAS_SHIFT;
            network[i][1] >>= NET_BIAS_SHIFT;
            network[i][2] >>= NET_BIAS_SHIFT;
            network[i][3] = i;
        }
    }

    private void alterNeighbors(int rad, int i, int b, int g, int r) {
        int lo = Math.max(i - rad, -1);
        int hi = Math.min(i + rad, NET_SIZE);
        int j = i + 1;
        int k = i - 1;
        int m = 1;
        while (j < hi || k > lo) {
            int a = radPower[m++];
            if (j < hi) {
                int[] p = network[j++];
                p[0] -= (a * (p[0] - b)) / ALPHA_RAD_BIAS;
                p[1] -= (a * (p[1] - g)) / ALPHA_RAD_BIAS;
                p[2] -= (a * (p[2] - r)) / ALPHA_RAD_BIAS;
            }
            if (k > lo) {
                int[] p = network[k--];
                p[0] -= (a * (p[0] - b)) / ALPHA_RAD_BIAS;
                p[1] -= (a * (p[1] - g)) / ALPHA_RAD_BIAS;
                p[2] -= (a * (p[2] - r)) / ALPHA_RAD_BIAS;
            }
        }
    }

    private void alterSingle(int alpha, int i, int b, int g, int r) {
        int[] n = network[i];
        n[0] -= (alpha * (n[0] - b)) / INIT_ALPHA;
        n[1] -= (alpha * (n[1] - g)) / INIT_ALPHA;
        n[2] -= (alpha * (n[2] - r)) / INIT_ALPHA;
    }

    private int contest(int b, int g, int r) {
        int bestD = Integer.MAX_VALUE;
        int bestBiasD = bestD;
        int bestPos = -1;
        int bestBiasPos = bestPos;

        for (int i = 0; i < NET_SIZE; i++) {
            int[] n = network[i];
            int dist = Math.abs(n[0] - b) + Math.abs(n[1] - g) + Math.abs(n[2] - r);
            if (dist < bestD) {
                bestD = dist;
                bestPos = i;
            }
            int biasDist = dist - (bias[i] >> (INT_BIAS_SHIFT - NET_BIAS_SHIFT));
            if (biasDist < bestBiasD) {
                bestBiasD = biasDist;
                bestBiasPos = i;
            }
            int betaFreq = freq[i] >> BETA_SHIFT;
            freq[i] -= betaFreq;
            bias[i] += betaFreq << GAMMA_SHIFT;
        }
        freq[bestPos] += BETA;
        bias[bestPos] -= BETA_GAMMA;
        return bestBiasPos;
    }
}
