/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketCameraStudioEngine.java
// Java / Android API 26+ / Independent JPEG EXIF scrubber, zoom-stop normalizer, reaction parser & accent validator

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
        if (jpeg == null || jpeg.length < 4) return jpeg;
        if ((jpeg[0] & 0xFF) != 0xFF || (jpeg[1] & 0xFF) != 0xD8) return jpeg;

        ByteArrayOutputStream out = new ByteArrayOutputStream(jpeg.length);
        out.write(0xFF);
        out.write(0xD8);

        int pos = 2;
        while (pos + 1 < jpeg.length) {
            if ((jpeg[pos] & 0xFF) != 0xFF) {
                out.write(jpeg, pos, jpeg.length - pos);
                break;
            }
            while (pos < jpeg.length && (jpeg[pos] & 0xFF) == 0xFF) {
                pos++;
            }
            if (pos >= jpeg.length) break;
            int marker = jpeg[pos] & 0xFF;
            pos++;

            if (marker == 0xDA || marker == 0xD9) {
                out.write(0xFF);
                out.write(marker);
                if (pos < jpeg.length) {
                    out.write(jpeg, pos, jpeg.length - pos);
                }
                break;
            }
            if ((marker >= 0xD0 && marker <= 0xD7) || marker == 0x01) {
                out.write(0xFF);
                out.write(marker);
                continue;
            }
            if (pos + 2 > jpeg.length) break;
            int segLen = ((jpeg[pos] & 0xFF) << 8) | (jpeg[pos + 1] & 0xFF);
            if (segLen < 2 || pos + segLen > jpeg.length) {
                out.write(0xFF);
                out.write(marker);
                out.write(jpeg, pos, jpeg.length - pos);
                break;
            }

            boolean strip = (marker == 0xE1 || marker == 0xED || marker == 0xFE);
            if (!strip) {
                out.write(0xFF);
                out.write(marker);
                out.write(jpeg, pos, segLen);
            }
            pos += segLen;
        }
        return out.toByteArray();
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
