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

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class LocketAnimationWritersTest {

    @Test
    void gifDecodesAcrossDictionaryResetsAndFrameBoundaries() throws IOException {
        int width = 160;
        int height = 160;
        int[] noisy = new int[width * height];
        int[] solid = new int[noisy.length];
        Random random = new Random(19);
        for (int i = 0; i < noisy.length; i++) {
            int red = random.nextInt(8) * 255 / 7;
            int green = random.nextInt(8) * 255 / 7;
            int blue = random.nextInt(4) * 255 / 3;
            noisy[i] = 0xff000000 | (red << 16) | (green << 8) | blue;
        }
        Arrays.fill(solid, 0xff0000ff);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        LocketGifWriter writer = new LocketGifWriter(output, width, height);
        writer.writeFrame(noisy, 7);
        writer.writeFrame(solid, 13);
        writer.finish();

        byte[] gif = output.toByteArray();
        List<int[]> frames = new ArrayList<>();
        List<Integer> delays = new ArrayList<>();
        decodeGifFrames(gif, width, height, frames, delays);
        assertEquals(2, frames.size());
        assertEquals(List.of(7, 13), delays);
        assertArrayEquals(noisy, frames.get(0));
        assertArrayEquals(solid, frames.get(1));
    }

    private static void decodeGifFrames(byte[] gif, int expectedWidth, int expectedHeight,
            List<int[]> frames, List<Integer> delays) {
        assertEquals("GIF89a", new String(gif, 0, 6, StandardCharsets.US_ASCII));
        int pos = 6;
        assertEquals(expectedWidth, u16le(gif, pos));
        assertEquals(expectedHeight, u16le(gif, pos + 2));
        assertEquals(0xf7, gif[pos + 4] & 0xff);
        pos += 7;
        int[] palette = new int[256];
        for (int i = 0; i < 256; i++) {
            int r = gif[pos++] & 0xff;
            int g = gif[pos++] & 0xff;
            int b = gif[pos++] & 0xff;
            palette[i] = 0xff000000 | (r << 16) | (g << 8) | b;
        }
        int pendingDelay = -1;
        while (pos < gif.length) {
            int marker = gif[pos++] & 0xff;
            if (marker == 0x21) {
                int label = gif[pos++] & 0xff;
                if (label == 0xf9) {
                    assertEquals(4, gif[pos++] & 0xff);
                    pendingDelay = u16le(gif, pos + 1);
                    pos += 4;
                    assertEquals(0, gif[pos++] & 0xff);
                } else {
                    int blockLen;
                    while ((blockLen = gif[pos++] & 0xff) != 0) {
                        pos += blockLen;
                    }
                }
            } else if (marker == 0x2c) {
                assertEquals(0, u16le(gif, pos));
                assertEquals(0, u16le(gif, pos + 2));
                int w = u16le(gif, pos + 4);
                int h = u16le(gif, pos + 6);
                assertEquals(expectedWidth, w);
                assertEquals(expectedHeight, h);
                assertEquals(0, gif[pos + 8] & 0xff);
                pos += 9;
                int minCodeSize = gif[pos++] & 0xff;
                assertEquals(8, minCodeSize);
                ByteArrayOutputStream lzwData = new ByteArrayOutputStream();
                int blockLen;
                while ((blockLen = gif[pos++] & 0xff) != 0) {
                    lzwData.write(gif, pos, blockLen);
                    pos += blockLen;
                }
                int[] indices = decodeLzw(lzwData.toByteArray(), minCodeSize, w * h);
                int[] pixels = new int[w * h];
                for (int i = 0; i < pixels.length; i++) {
                    pixels[i] = palette[indices[i]];
                }
                frames.add(pixels);
                delays.add(pendingDelay);
                pendingDelay = -1;
            } else if (marker == 0x3b) {
                assertEquals(gif.length, pos);
                return;
            } else {
                throw new AssertionError("Unexpected GIF block marker: 0x" + Integer.toHexString(marker));
            }
        }
        throw new AssertionError("Missing GIF trailer byte 0x3b");
    }

    private static int u16le(byte[] data, int offset) {
        return (data[offset] & 0xff) | ((data[offset + 1] & 0xff) << 8);
    }

    private static int[] decodeLzw(byte[] data, int minCodeSize, int pixelCount) {
        int clearCode = 1 << minCodeSize;
        int endCode = clearCode + 1;
        int[] prefix = new int[4096];
        int[] suffix = new int[4096];
        int[] stack = new int[4096];
        int[] out = new int[pixelCount];
        int outPos = 0;
        int codeSize = minCodeSize + 1;
        int nextCode = endCode + 1;
        int oldCode = -1;
        int firstByte = 0;
        int bitBuf = 0;
        int bitCount = 0;
        int bytePos = 0;
        while (true) {
            while (bitCount < codeSize) {
                if (bytePos >= data.length) {
                    throw new AssertionError("Unexpected end of LZW stream at pixel " + outPos);
                }
                bitBuf |= (data[bytePos++] & 0xff) << bitCount;
                bitCount += 8;
            }
            int code = bitBuf & ((1 << codeSize) - 1);
            bitBuf >>>= codeSize;
            bitCount -= codeSize;
            if (code == clearCode) {
                codeSize = minCodeSize + 1;
                nextCode = endCode + 1;
                oldCode = -1;
                continue;
            }
            if (code == endCode) {
                assertEquals(pixelCount, outPos);
                return out;
            }
            int stackPos = 0;
            int cur = code;
            if (oldCode == -1) {
                out[outPos++] = code;
                oldCode = code;
                firstByte = code;
                continue;
            }
            if (code == nextCode) {
                stack[stackPos++] = firstByte;
                cur = oldCode;
            } else if (code > nextCode) {
                throw new AssertionError("Invalid LZW code " + code + " > " + nextCode);
            }
            while (cur >= clearCode) {
                stack[stackPos++] = suffix[cur];
                cur = prefix[cur];
            }
            firstByte = cur;
            out[outPos++] = cur;
            while (stackPos > 0) {
                out[outPos++] = stack[--stackPos];
            }
            if (nextCode < 4096) {
                prefix[nextCode] = oldCode;
                suffix[nextCode] = firstByte;
                nextCode++;
                if (nextCode == (1 << codeSize) && codeSize < 12) {
                    codeSize++;
                }
            }
            oldCode = code;
        }
    }

    @Test
    void animatedWebpPreservesPaddedFrameChunksAndDurations() throws IOException {
        // Synthetic opaque image chunk with odd length to exercise RIFF padding.
        byte[] chunk = {'V', 'P', '8', ' ', 3, 0, 0, 0, 1, 2, 3, 0};
        byte[] still = ByteBuffer.allocate(12 + chunk.length).order(ByteOrder.LITTLE_ENDIAN)
                .put("RIFF".getBytes(StandardCharsets.US_ASCII)).putInt(4 + chunk.length)
                .put("WEBP".getBytes(StandardCharsets.US_ASCII)).put(chunk).array();

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        LocketAnimatedWebpWriter writer = new LocketAnimatedWebpWriter(output, 37, 21);
        writer.writeFrame(still, 71);
        assertThrows(IOException.class, () -> writer.writeFrame(Arrays.copyOf(still, still.length - 1), 83));
        writer.writeFrame(still, 83);

        byte[] animation = output.toByteArray();
        assertEquals(animation.length - 8, writer.riffSize());
        ByteBuffer reader = ByteBuffer.wrap(animation).order(ByteOrder.LITTLE_ENDIAN);
        reader.position(44); // RIFF, VP8X and ANIM headers.
        for (int duration : new int[] {71, 83}) {
            byte[] frameTag = new byte[4];
            reader.get(frameTag);
            assertEquals("ANMF", new String(frameTag, StandardCharsets.US_ASCII));
            assertEquals(16 + chunk.length, reader.getInt());
            reader.position(reader.position() + 12);
            // Three duration bytes followed by flag 2 (replace the canvas).
            assertEquals(duration | (2 << 24), reader.getInt());
            byte[] payload = new byte[chunk.length];
            reader.get(payload);
            assertArrayEquals(chunk, payload);
        }
        assertEquals(0, reader.remaining());
    }
}
