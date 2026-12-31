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

/** Wraps Android's opaque lossy WebP frames in a looping RIFF WebP animation. */
final class LocketAnimatedWebpWriter {
    private final OutputStream out;
    private final int width;
    private final int height;
    private int riffSize = 36; // WEBP signature, VP8X chunk and ANIM chunk, excluding the RIFF header.

    LocketAnimatedWebpWriter(OutputStream out, int width, int height) throws IOException {
        this.out = out;
        this.width = width;
        this.height = height;
        writeFourCc("RIFF");
        writeLittleEndian(out, 0, 4); // Patched once all frame sizes are known.
        writeFourCc("WEBP");
        writeFourCc("VP8X");
        writeLittleEndian(out, 10, 4);
        writeLittleEndian(out, 2, 4); // Animation flag and three reserved bytes.
        writeLittleEndian(out, width - 1, 3);
        writeLittleEndian(out, height - 1, 3);
        writeFourCc("ANIM");
        writeLittleEndian(out, 6, 4);
        writeLittleEndian(out, 0, 4); // Background color.
        writeLittleEndian(out, 0, 2); // Loop indefinitely.
    }

    void writeFrame(byte[] webp, int durationMs) throws IOException {
        if (!hasFourCc(webp, 0, "RIFF") || !hasFourCc(webp, 8, "WEBP")) {
            throw new IOException("Invalid WebP frame container");
        }
        // An ANMF contains the image sub-chunk (and its padding), without the standalone RIFF header.
        for (int offset = 12; offset <= webp.length - 8;) {
            int size = (webp[offset + 4] & 255) | ((webp[offset + 5] & 255) << 8)
                    | ((webp[offset + 6] & 255) << 16) | ((webp[offset + 7] & 255) << 24);
            if (size < 0 || (long) size + (size & 1) > webp.length - offset - 8) {
                throw new IOException("Truncated WebP frame chunk");
            }
            int chunkLength = 8 + size + (size & 1);
            if (hasFourCc(webp, offset, "VP8 ") && size > 0) {
                writeFourCc("ANMF");
                writeLittleEndian(out, 16 + chunkLength, 4);
                writeLittleEndian(out, 0, 6); // Frame x and y.
                writeLittleEndian(out, width - 1, 3);
                writeLittleEndian(out, height - 1, 3);
                writeLittleEndian(out, durationMs, 3);
                out.write(2); // Replace the whole canvas, with no disposal.
                out.write(webp, offset, chunkLength);
                riffSize += 24 + chunkLength;
                return;
            }
            offset += chunkLength;
        }
        throw new IOException("Missing lossy WebP frame image");
    }

    int riffSize() {
        return riffSize;
    }

    private void writeFourCc(String value) throws IOException {
        for (int i = 0; i < 4; i++) {
            out.write(value.charAt(i));
        }
    }

    private static boolean hasFourCc(byte[] data, int offset, String value) {
        return offset <= data.length - 4 && data[offset] == value.charAt(0)
                && data[offset + 1] == value.charAt(1) && data[offset + 2] == value.charAt(2)
                && data[offset + 3] == value.charAt(3);
    }

    private static void writeLittleEndian(OutputStream out, int value, int byteCount) throws IOException {
        for (int i = 0; i < byteCount; i++) {
            out.write(value & 255);
            value >>>= 8;
        }
    }
}
