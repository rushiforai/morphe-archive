/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketCameraStudioEngine.java
// Java / Android API 26+ / JPEG EXIF scrubber, zoom-stop normalizer, reaction parser & accent validator

package app.zaxor.extension.locket;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class LocketCameraStudioEngine {

    private LocketCameraStudioEngine() {}

    /**
     * Losslessly removes APP1 (EXIF/XMP) and APP13 (IPTC) metadata segments from a JPEG byte stream
     * while preserving SOS image entropy data and quantization tables intact.
     */
    public static byte[] stripJpegMetadata(byte[] jpeg) {
        if (jpeg == null) return null;
        byte[] copy = jpeg.clone();
        int size = cleanHeader(copy, copy.length);
        return size < 0 ? null : java.util.Arrays.copyOf(copy, size);
    }

    // Only used with the single-scan JPEG produced by Bitmap.compress. Compact the
    // owned buffer before writing anything to a caller-owned stream.
    static final class PrivateJpeg extends ByteArrayOutputStream {
        boolean deliver(java.io.OutputStream destination) {
            int size = cleanHeader(buf, count);
            if (size < 0) return false;
            try {
                destination.write(buf, 0, size);
                return true;
            } catch (java.io.IOException | RuntimeException failure) {
                // A short write cannot be rolled back. Never append an unfiltered retry.
                return false;
            }
        }
    }

    private static int cleanHeader(byte[] bytes, int size) {
        if (size < 6 || bytes[0] != -1 || (bytes[1] & 255) != 0xd8
                || bytes[size - 2] != -1 || (bytes[size - 1] & 255) != 0xd9) return -1;
        int read = 2, write = 2;
        while (read < size - 2) {
            int start = read;
            if (bytes[read] != -1) return -1;
            while (read < size && bytes[read] == -1) read++;
            if (read >= size - 2) return -1;
            int marker = bytes[read++] & 255;
            if (marker == 0 || marker == 1 || (marker >= 0xd0 && marker <= 0xd9)) return -1;
            int length = ((bytes[read] & 255) << 8) | (bytes[read + 1] & 255);
            if (length < 2 || length > size - 2 - read) return -1;
            read += length;
            if (marker == 0xda) {
                if (write != start) System.arraycopy(bytes, start, bytes, write, size - start);
                return write + (size - start);
            }
            if (marker == 0xe1 || marker == 0xed || marker == 0xfe) continue;
            if (write != start) System.arraycopy(bytes, start, bytes, write, read - start);
            write += read - start;
        }
        return -1;
    }

    public static List<Float> parseZoomStops(String csv) {
        List<Float> out = new ArrayList<>();
        if (csv != null) {
            for (String token : csv.split("[,;\\s]+")) {
                if (token.isEmpty()) continue;
                try {
                    float val = Float.parseFloat(token.replace("x", "").replace("X", ""));
                    if (val >= 0.5f && val <= 10.0f && !out.contains(val)) {
                        out.add(val);
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        if (out.isEmpty()) {
            out.add(0.5f);
            out.add(1.0f);
            out.add(2.0f);
            out.add(3.0f);
            out.add(5.0f);
        }
        return out;
    }

    public static List<String> parseQuickReactions(String csv) {
        List<String> out = new ArrayList<>();
        if (csv != null) {
            for (String token : csv.split(",")) {
                String trimmed = token.trim();
                if (!trimmed.isEmpty() && out.size() < 8) {
                    out.add(trimmed);
                }
            }
        }
        if (out.isEmpty()) {
            out.add("❤️");
            out.add("🔥");
            out.add("😂");
            out.add("😍");
        }
        return out;
    }

    public static String normalizeAccentHex(String raw) {
        if (raw == null) return "#FFB800";
        String clean = raw.trim().toUpperCase(Locale.ROOT);
        if (!clean.startsWith("#")) clean = "#" + clean;
        return clean.matches("^#[0-9A-F]{6}$") ? clean : "#FFB800";
    }
}
