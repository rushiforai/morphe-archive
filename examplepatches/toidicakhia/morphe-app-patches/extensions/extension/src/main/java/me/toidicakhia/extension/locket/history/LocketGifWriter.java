/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket.history;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/** Streams full, opaque GIF89a frames using a global RGB palette and GIF LZW sub-blocks. */
final class LocketGifWriter {
    private static final int CLEAR = 256;
    private static final int END = 257;
    private static final int DICTIONARY_LIMIT = 4096;

    private final OutputStream out;
    private final int width;
    private final int height;
    private final int[] keys = new int[8192];
    private final int[] codes = new int[keys.length];
    private final byte[] block = new byte[255];
    private int codeWidth;
    private int bits;
    private int bitCount;
    private int blockSize;

    LocketGifWriter(OutputStream out, int width, int height) throws IOException {
        this.out = out;
        this.width = width;
        this.height = height;
        out.write("GIF89a".getBytes(StandardCharsets.US_ASCII));
        writeShort(width);
        writeShort(height);
        out.write(0xf7); // Global 256-color table, 8 bits per primary color in the source.
        out.write(0); // Background index.
        out.write(0); // Square pixels.
        for (int i = 0; i < 256; i++) {
            out.write((i >>> 5) * 255 / 7);
            out.write(((i >>> 2) & 7) * 255 / 7);
            out.write((i & 3) * 255 / 3);
        }
        out.write(new byte[] {0x21, (byte) 0xff, 11});
        out.write("NETSCAPE2.0".getBytes(StandardCharsets.US_ASCII));
        out.write(new byte[] {3, 1, 0, 0, 0}); // Loop indefinitely.
    }

    void writeFrame(int[] pixels, int delayCs) throws IOException {
        out.write(new byte[] {0x21, (byte) 0xf9, 4, 4}); // Keep each frame until replaced.
        writeShort(delayCs);
        out.write(new byte[] {0, 0, 0x2c});
        writeShort(0);
        writeShort(0);
        writeShort(width);
        writeShort(height);
        out.write(0); // Use global palette.
        out.write(8); // LZW minimum code size.

        Arrays.fill(codes, 0);
        int nextCode = END + 1;
        codeWidth = 9;
        writeCode(CLEAR);
        int prefix = paletteIndex(pixels[0]);
        for (int i = 1; i < pixels.length; i++) {
            int color = paletteIndex(pixels[i]);
            int key = (prefix << 8) | color;
            int slot = (key * 0x9e3779b9) >>> 19;
            while (codes[slot] != 0 && keys[slot] != key) {
                slot = (slot + 1) & (keys.length - 1);
            }
            if (codes[slot] != 0) {
                prefix = codes[slot];
                continue;
            }

            writeCode(prefix);
            growCodeWidth(nextCode);
            if (nextCode == DICTIONARY_LIMIT) {
                writeCode(CLEAR);
                Arrays.fill(codes, 0);
                nextCode = END + 1;
                codeWidth = 9;
            } else {
                keys[slot] = key;
                codes[slot] = nextCode++;
            }
            prefix = color;
        }
        writeCode(prefix);
        growCodeWidth(nextCode);
        writeCode(END);
        if (bitCount > 0) {
            appendByte(bits);
        }
        bits = 0;
        bitCount = 0;
        flushBlock();
        out.write(0); // End of image data.
    }

    void finish() throws IOException {
        out.write(0x3b);
    }

    private static int paletteIndex(int argb) {
        int red = (((argb >>> 16) & 255) * 7 + 127) / 255;
        int green = (((argb >>> 8) & 255) * 7 + 127) / 255;
        int blue = ((argb & 255) * 3 + 127) / 255;
        return (red << 5) | (green << 2) | blue;
    }

    // The decoder adds a dictionary entry after reading the preceding code.
    private void growCodeWidth(int nextCode) {
        if (codeWidth < 12 && nextCode == (1 << codeWidth)) {
            codeWidth++;
        }
    }

    private void writeCode(int code) throws IOException {
        bits |= code << bitCount;
        bitCount += codeWidth;
        while (bitCount >= 8) {
            appendByte(bits);
            bits >>>= 8;
            bitCount -= 8;
        }
    }

    private void appendByte(int value) throws IOException {
        block[blockSize++] = (byte) value;
        if (blockSize == block.length) {
            flushBlock();
        }
    }

    private void flushBlock() throws IOException {
        if (blockSize > 0) {
            out.write(blockSize);
            out.write(block, 0, blockSize);
            blockSize = 0;
        }
    }

    private void writeShort(int value) throws IOException {
        out.write(value & 255);
        out.write((value >>> 8) & 255);
    }
}
