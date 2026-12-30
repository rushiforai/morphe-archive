/*
 * Pure-Java GIF89a animated encoder with NeuQuant palette quantization, reusable frame buffers,
 * dirty-rectangle / transparent-delta optimization, and LZW compression.
 * Inspired by standard GIF89a encoders and Piel-M/piko-gif-patch (GPL-3.0).
 */

package app.morphe.extension.newx.misc;

import android.graphics.Bitmap;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/** Encodes a sequence of frames into a looping GIF89a stream with minimal heap churn. */
final class AnimatedGifEncoder {
    private static final int COLOR_DEPTH = 8;
    private static final int PALETTE_SIZE = 7; // 2^(7+1) = 256 colors
    /** Maximum per-pixel Manhattan RGB delta still treated as unchanged across video frames. */
    private static final int PIXEL_DELTA_THRESHOLD = 8;
    /** Maximum average Manhattan RGB error allowed to reuse the global color table. */
    private static final int GLOBAL_PALETTE_MAX_AVG_ERROR = 24;

    private OutputStream out;
    private int width;
    private int height;
    private int delayCs = 7; // 70ms default
    private int repeat = 0; // infinite loop
    private int sampleFactor = 10;
    private boolean started;
    private boolean firstFrame = true;

    // Reusable per-encoder scratch buffers to eliminate per-frame heap allocations.
    private int[] argbBuf;
    private int[] prevArgbBuf;
    private byte[] bgrBuf;
    private byte[] indexedBuf;
    private final boolean[] usedPaletteIndices = new boolean[256];
    private final NeuQuant globalQuant = new NeuQuant();
    private final NeuQuant localQuant = new NeuQuant();
    private final LzwEncoder lzwEncoder = new LzwEncoder();

    void setDelay(int millis) {
        delayCs = Math.max(2, Math.round(millis / 10f));
    }

    void setDelayCs(int centiseconds) {
        delayCs = Math.max(2, centiseconds);
    }

    void setRepeat(int count) {
        repeat = Math.max(0, count);
    }

    void setQuality(int quality) {
        sampleFactor = Math.max(1, Math.min(30, quality));
    }

    void start(OutputStream output) throws IOException {
        if (output == null) throw new IOException("GIF output stream is null");
        out = output;
        started = true;
        firstFrame = true;
        width = 0;
        height = 0;
        out.write("GIF89a".getBytes(StandardCharsets.US_ASCII));
    }

    void addFrame(Bitmap bitmap) throws IOException {
        if (!started || bitmap == null) throw new IOException("GIF encoder is not ready");
        int w = bitmap.getWidth();
        int h = bitmap.getHeight();
        int pixelCount = w * h;
        if (argbBuf == null || argbBuf.length < pixelCount) {
            argbBuf = new int[pixelCount];
        }
        bitmap.getPixels(argbBuf, 0, w, 0, 0, w, h);
        addFramePixels(argbBuf, w, h);
    }

    void addFramePixels(int[] argb, int frameWidth, int frameHeight) throws IOException {
        if (!started) throw new IOException("GIF encoder not started");
        if (frameWidth <= 0 || frameHeight <= 0 || argb == null || argb.length < frameWidth * frameHeight) {
            throw new IOException("Invalid GIF frame dimensions");
        }
        if (firstFrame) {
            width = frameWidth;
            height = frameHeight;
            ensureFrameBuffers(frameWidth * frameHeight);
            encodeFirstFrame(argb, frameWidth, frameHeight);
            System.arraycopy(argb, 0, prevArgbBuf, 0, frameWidth * frameHeight);
            firstFrame = false;
            return;
        }
        if (frameWidth != width || frameHeight != height) {
            throw new IOException("GIF frame dimensions " + frameWidth + "x" + frameHeight
                    + " exceed logical screen " + width + "x" + height);
        }
        encodeDeltaFrame(argb, frameWidth, frameHeight);
    }

    private void ensureFrameBuffers(int pixelCount) {
        if (prevArgbBuf == null || prevArgbBuf.length < pixelCount) {
            prevArgbBuf = new int[pixelCount];
        }
        int bgrSize = pixelCount * 3;
        if (bgrBuf == null || bgrBuf.length < bgrSize) {
            bgrBuf = new byte[bgrSize];
        }
        if (indexedBuf == null || indexedBuf.length < pixelCount) {
            indexedBuf = new byte[pixelCount];
        }
    }

    private void encodeFirstFrame(int[] argb, int w, int h) throws IOException {
        int pixelCount = w * h;
        int bgrLen = pixelCount * 3;
        for (int i = 0, j = 0; i < pixelCount; i++) {
            int c = argb[i];
            bgrBuf[j++] = (byte) (c & 0xFF);
            bgrBuf[j++] = (byte) ((c >> 8) & 0xFF);
            bgrBuf[j++] = (byte) ((c >> 16) & 0xFF);
        }
        globalQuant.reset(bgrBuf, bgrLen, sampleFactor);
        byte[] colorTab = globalQuant.process();
        for (int i = 0, j = 0; i < pixelCount; i++) {
            int b = bgrBuf[j++] & 0xFF;
            int g = bgrBuf[j++] & 0xFF;
            int r = bgrBuf[j++] & 0xFF;
            indexedBuf[i] = (byte) globalQuant.map(b, g, r);
        }

        writeLogicalScreenDescriptor();
        writePalette(colorTab);
        writeNetscapeExtension();
        writeGraphicControlExtension(1, -1);
        writeImageDescriptor(0, 0, w, h, false);
        lzwEncoder.encode(w, h, indexedBuf, COLOR_DEPTH, out);
    }

    private void encodeDeltaFrame(int[] argb, int w, int h) throws IOException {
        int minX = w;
        int minY = h;
        int maxX = -1;
        int maxY = -1;

        for (int y = 0; y < h; y++) {
            int row = y * w;
            for (int x = 0; x < w; x++) {
                int idx = row + x;
                if (pixelsDiffer(argb[idx], prevArgbBuf[idx])) {
                    if (x < minX) minX = x;
                    if (x > maxX) maxX = x;
                    if (y < minY) minY = y;
                    if (y > maxY) maxY = y;
                }
            }
        }

        // Duplicate/static frame: emit a minimal 1x1 patch keeping the previous canvas intact.
        if (maxX < minX || maxY < minY) {
            int c = argb[0];
            indexedBuf[0] = (byte) globalQuant.map(c & 0xFF, (c >> 8) & 0xFF, (c >> 16) & 0xFF);
            writeGraphicControlExtension(1, -1);
            writeImageDescriptor(0, 0, 1, 1, false);
            lzwEncoder.encode(1, 1, indexedBuf, COLOR_DEPTH, out);
            return;
        }

        int dirtyW = maxX - minX + 1;
        int dirtyH = maxY - minY + 1;
        int dirtyPixels = dirtyW * dirtyH;

        boolean reuseGlobal = fitsGlobalPalette(argb, w, minX, minY, dirtyW, dirtyH);
        NeuQuant activeQuant;
        byte[] localColorTab = null;

        if (reuseGlobal) {
            activeQuant = globalQuant;
        } else {
            int bgrPos = 0;
            for (int y = minY; y <= maxY; y++) {
                int row = y * w;
                for (int x = minX; x <= maxX; x++) {
                    int c = argb[row + x];
                    bgrBuf[bgrPos++] = (byte) (c & 0xFF);
                    bgrBuf[bgrPos++] = (byte) ((c >> 8) & 0xFF);
                    bgrBuf[bgrPos++] = (byte) ((c >> 16) & 0xFF);
                }
            }
            localQuant.reset(bgrBuf, bgrPos, sampleFactor);
            localColorTab = localQuant.process();
            activeQuant = localQuant;
        }

        Arrays.fill(usedPaletteIndices, false);
        int outPos = 0;
        int unchangedCount = 0;
        for (int y = minY; y <= maxY; y++) {
            int row = y * w;
            for (int x = minX; x <= maxX; x++) {
                int srcIdx = row + x;
                int c = argb[srcIdx];
                if (pixelsDiffer(c, prevArgbBuf[srcIdx])) {
                    int mapped = activeQuant.map(c & 0xFF, (c >> 8) & 0xFF, (c >> 16) & 0xFF);
                    indexedBuf[outPos++] = (byte) mapped;
                    usedPaletteIndices[mapped & 0xFF] = true;
                } else {
                    indexedBuf[outPos++] = 0;
                    unchangedCount++;
                }
            }
        }

        int transparentIdx = -1;
        if (unchangedCount > 0) {
            for (int i = 0; i < 256; i++) {
                if (!usedPaletteIndices[i]) {
                    transparentIdx = i;
                    break;
                }
            }
            outPos = 0;
            if (transparentIdx >= 0) {
                // Fill unchanged pixels with the free transparent index for stronger LZW runs.
                for (int y = minY; y <= maxY; y++) {
                    int row = y * w;
                    for (int x = minX; x <= maxX; x++) {
                        int srcIdx = row + x;
                        if (!pixelsDiffer(argb[srcIdx], prevArgbBuf[srcIdx])) {
                            indexedBuf[outPos] = (byte) transparentIdx;
                        }
                        outPos++;
                    }
                }
            } else {
                // All 256 palette entries were used; map unchanged pixels normally without transparency.
                for (int y = minY; y <= maxY; y++) {
                    int row = y * w;
                    for (int x = minX; x <= maxX; x++) {
                        int srcIdx = row + x;
                        int c = argb[srcIdx];
                        if (!pixelsDiffer(c, prevArgbBuf[srcIdx])) {
                            indexedBuf[outPos] = (byte) activeQuant.map(
                                    c & 0xFF, (c >> 8) & 0xFF, (c >> 16) & 0xFF);
                        }
                        outPos++;
                    }
                }
            }
        }

        // Update previous-frame reference only for changed pixels so sub-threshold noise does not
        // accumulate into visible drift across consecutive frames.
        for (int y = minY; y <= maxY; y++) {
            int row = y * w;
            for (int x = minX; x <= maxX; x++) {
                int srcIdx = row + x;
                int c = argb[srcIdx];
                if (pixelsDiffer(c, prevArgbBuf[srcIdx])) {
                    prevArgbBuf[srcIdx] = c;
                }
            }
        }

        writeGraphicControlExtension(1, transparentIdx);
        writeImageDescriptor(minX, minY, dirtyW, dirtyH, localColorTab != null);
        if (localColorTab != null) {
            writePalette(localColorTab);
        }
        lzwEncoder.encode(dirtyW, dirtyH, indexedBuf, COLOR_DEPTH, out);
    }

    private boolean fitsGlobalPalette(
            int[] argb,
            int stride,
            int minX,
            int minY,
            int dirtyW,
            int dirtyH
    ) {
        int total = dirtyW * dirtyH;
        int step = Math.max(1, total / 256);
        long errorSum = 0L;
        int samples = 0;
        for (int i = 0; i < total; i += step) {
            int x = minX + (i % dirtyW);
            int y = minY + (i / dirtyW);
            int c = argb[y * stride + x];
            int b = c & 0xFF;
            int g = (c >> 8) & 0xFF;
            int r = (c >> 16) & 0xFF;
            int idx = globalQuant.map(b, g, r);
            errorSum += globalQuant.colorDistance(b, g, r, idx);
            samples++;
        }
        return samples > 0 && (errorSum / samples) <= GLOBAL_PALETTE_MAX_AVG_ERROR;
    }

    private static boolean pixelsDiffer(int a, int b) {
        if (a == b) return false;
        int db = (a & 0xFF) - (b & 0xFF);
        int dg = ((a >> 8) & 0xFF) - ((b >> 8) & 0xFF);
        int dr = ((a >> 16) & 0xFF) - ((b >> 16) & 0xFF);
        return Math.abs(db) + Math.abs(dg) + Math.abs(dr) > PIXEL_DELTA_THRESHOLD;
    }

    void finish() throws IOException {
        if (!started) return;
        started = false;
        out.write(0x3B); // GIF trailer
        out.flush();
    }

    private void writeLogicalScreenDescriptor() throws IOException {
        writeShort(width);
        writeShort(height);
        out.write(0x80 | 0x70 | PALETTE_SIZE); // Global color table, 8-bit color res, 256 colors
        out.write(0); // background color index
        out.write(0); // pixel aspect ratio
    }

    private void writePalette(byte[] colorTab) throws IOException {
        out.write(colorTab, 0, colorTab.length);
        int pad = (3 * 256) - colorTab.length;
        for (int i = 0; i < pad; i++) out.write(0);
    }

    private void writeNetscapeExtension() throws IOException {
        out.write(0x21); // extension introducer
        out.write(0xFF); // application extension label
        out.write(11); // block size
        out.write("NETSCAPE2.0".getBytes(StandardCharsets.US_ASCII));
        out.write(3); // sub-block size
        out.write(1); // loop sub-block id
        writeShort(repeat);
        out.write(0); // block terminator
    }

    private void writeGraphicControlExtension(int disposalMethod, int transparentIndex)
            throws IOException {
        out.write(0x21); // extension introducer
        out.write(0xF9); // graphic control label
        out.write(4); // block size
        int flags = (disposalMethod & 0x07) << 2;
        if (transparentIndex >= 0) {
            flags |= 0x01;
        }
        out.write(flags);
        writeShort(delayCs);
        out.write(transparentIndex >= 0 ? (transparentIndex & 0xFF) : 0);
        out.write(0); // block terminator
    }

    private void writeImageDescriptor(
            int left,
            int top,
            int frameWidth,
            int frameHeight,
            boolean localPalette
    ) throws IOException {
        out.write(0x2C); // image separator
        writeShort(left);
        writeShort(top);
        writeShort(frameWidth);
        writeShort(frameHeight);
        out.write(localPalette ? (0x80 | PALETTE_SIZE) : 0);
    }

    private void writeShort(int value) throws IOException {
        out.write(value & 0xFF);
        out.write((value >> 8) & 0xFF);
    }

    /** Reusable variable-length GIF LZW compressor (up to 12-bit codes). */
    private static final class LzwEncoder {
        private static final int EOF = -1;
        private static final int BITS = 12;
        private static final int HSIZE = 5003;
        private static final int[] MASKS = {
                0x0000, 0x0001, 0x0003, 0x0007, 0x000F, 0x001F, 0x003F, 0x007F, 0x00FF,
                0x01FF, 0x03FF, 0x07FF, 0x0FFF, 0x1FFF, 0x3FFF, 0x7FFF, 0xFFFF
        };

        private byte[] pixArray;
        private int remaining;
        private int curPixel;

        private int nBits;
        private int maxCode;
        private final int[] htab = new int[HSIZE];
        private final int[] codetab = new int[HSIZE];
        private int freeEnt;
        private boolean clearFlag;
        private int gInitBits;
        private int clearCode;
        private int eofCode;

        private int curAccum;
        private int curBits;
        private int aCount;
        private final byte[] accum = new byte[256];

        void encode(int width, int height, byte[] pixels, int colorDepth, OutputStream out)
                throws IOException {
            int initCodeSize = Math.max(2, colorDepth);
            pixArray = pixels;
            remaining = width * height;
            curPixel = 0;
            curAccum = 0;
            curBits = 0;
            aCount = 0;

            out.write(initCodeSize);
            compress(initCodeSize + 1, out);
            out.write(0); // zero-length sub-block terminator
        }

        private void compress(int initBits, OutputStream out) throws IOException {
            gInitBits = initBits;
            clearFlag = false;
            nBits = gInitBits;
            maxCode = (1 << nBits) - 1;

            clearCode = 1 << (initBits - 1);
            eofCode = clearCode + 1;
            freeEnt = clearCode + 2;
            aCount = 0;

            int ent = nextPixel();
            int hshift = 0;
            for (int fcode = HSIZE; fcode < 65536; fcode *= 2) hshift++;
            hshift = 8 - hshift;

            Arrays.fill(htab, -1);
            output(clearCode, out);

            int c;
            outer:
            while ((c = nextPixel()) != EOF) {
                int fcode = (c << BITS) + ent;
                int i = (c << hshift) ^ ent;
                if (htab[i] == fcode) {
                    ent = codetab[i];
                    continue;
                }
                if (htab[i] >= 0) {
                    int disp = HSIZE - i;
                    if (i == 0) disp = 1;
                    do {
                        if ((i -= disp) < 0) i += HSIZE;
                        if (htab[i] == fcode) {
                            ent = codetab[i];
                            continue outer;
                        }
                    } while (htab[i] >= 0);
                }
                output(ent, out);
                ent = c;
                if (freeEnt < (1 << BITS)) {
                    codetab[i] = freeEnt++;
                    htab[i] = fcode;
                } else {
                    Arrays.fill(htab, -1);
                    freeEnt = clearCode + 2;
                    clearFlag = true;
                    output(clearCode, out);
                }
            }
            output(ent, out);
            output(eofCode, out);
        }

        private int nextPixel() {
            if (remaining == 0) return EOF;
            remaining--;
            return pixArray[curPixel++] & 0xFF;
        }

        private void output(int code, OutputStream out) throws IOException {
            curAccum &= MASKS[curBits];
            if (curBits > 0) {
                curAccum |= (code << curBits);
            } else {
                curAccum = code;
            }
            curBits += nBits;

            while (curBits >= 8) {
                charOut((byte) (curAccum & 0xFF), out);
                curAccum >>= 8;
                curBits -= 8;
            }

            if (freeEnt > maxCode || clearFlag) {
                if (clearFlag) {
                    nBits = gInitBits;
                    maxCode = (1 << nBits) - 1;
                    clearFlag = false;
                } else {
                    nBits++;
                    maxCode = nBits == BITS ? (1 << BITS) : (1 << nBits) - 1;
                }
            }

            if (code == eofCode) {
                while (curBits > 0) {
                    charOut((byte) (curAccum & 0xFF), out);
                    curAccum >>= 8;
                    curBits -= 8;
                }
                flushChar(out);
            }
        }

        private void charOut(byte c, OutputStream out) throws IOException {
            accum[aCount++] = c;
            if (aCount >= 254) flushChar(out);
        }

        private void flushChar(OutputStream out) throws IOException {
            if (aCount > 0) {
                out.write(aCount);
                out.write(accum, 0, aCount);
                aCount = 0;
            }
        }
    }
}
