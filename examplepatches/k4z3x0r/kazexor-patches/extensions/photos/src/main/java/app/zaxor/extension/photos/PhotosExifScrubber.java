/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosExifScrubber.java
// Java / Android API 26+ / Lossless ITU-T T.81 JPEG EXIF/GPS/XMP/IPTC/Motion-Trailer Inspector & Scrubber

package app.zaxor.extension.photos;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("unused")
public final class PhotosExifScrubber {

    public static final int MAX_JPEG_BYTES = 32 * 1024 * 1024;

    public static final class InspectionReport {
        public final boolean validJpeg;
        public final boolean hasExif;
        public final boolean hasXmp;
        public final boolean hasIptc;
        public final boolean hasGpsTag;
        public final boolean hasComment;
        public final boolean hasPostEoiTrailer;
        public final int inputBytes;
        public final int strippedSegments;
        public final List<String> segmentNames;

        public InspectionReport(
                boolean validJpeg,
                boolean hasExif,
                boolean hasXmp,
                boolean hasIptc,
                boolean hasGpsTag,
                boolean hasComment,
                boolean hasPostEoiTrailer,
                int inputBytes,
                int strippedSegments,
                List<String> segmentNames
        ) {
            this.validJpeg = validJpeg;
            this.hasExif = hasExif;
            this.hasXmp = hasXmp;
            this.hasIptc = hasIptc;
            this.hasGpsTag = hasGpsTag;
            this.hasComment = hasComment;
            this.hasPostEoiTrailer = hasPostEoiTrailer;
            this.inputBytes = inputBytes;
            this.strippedSegments = strippedSegments;
            this.segmentNames = segmentNames;
        }
    }

    public static final class ScrubResult {
        public final InspectionReport report;
        public final byte[] cleanedBytes;

        public ScrubResult(InspectionReport report, byte[] cleanedBytes) {
            this.report = report;
            this.cleanedBytes = cleanedBytes;
        }
    }

    private PhotosExifScrubber() {
    }

    /**
     * Inspects and losslessly scrubs metadata segments from a JPEG image using a strict ITU-T T.81 allowlist.
     * Preserves SOI, APP0 (JFIF), APP2 (ICC_PROFILE), APP14 (Adobe color), DQT, DHT, DRI, SOF*, and SOS..EOI.
     * Strips APP1 (EXIF/XMP), APP13 (IPTC/Photoshop), COM, unknown APPn, and trailing Motion Photo/UltraHDR bytes.
     */
    public static ScrubResult inspectAndScrub(byte[] data) {
        List<String> segs = new ArrayList<>();
        if (data == null || data.length < 4 || data.length > MAX_JPEG_BYTES
                || (data[0] & 0xFF) != 0xFF || (data[1] & 0xFF) != 0xD8) {
            return new ScrubResult(
                    new InspectionReport(false, false, false, false, false, false, false,
                            data != null ? data.length : 0, 0, segs),
                    null
            );
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream(data.length);
        out.write(0xFF);
        out.write(0xD8); // SOI

        boolean hasExif = false;
        boolean hasXmp = false;
        boolean hasIptc = false;
        boolean hasGpsTag = false;
        boolean hasComment = false;
        boolean hasPostEoi = false;
        boolean sawSos = false;
        boolean sawEoi = false;
        int stripped = 0;

        int pos = 2;
        int len = data.length;
        while (pos < len) {
            if ((data[pos] & 0xFF) != 0xFF) {
                return new ScrubResult(
                        new InspectionReport(false, hasExif, hasXmp, hasIptc, hasGpsTag, hasComment, false,
                                len, stripped, segs),
                        null
                );
            }
            while (pos < len && (data[pos] & 0xFF) == 0xFF) {
                pos++;
            }
            if (pos >= len) {
                return new ScrubResult(
                        new InspectionReport(false, hasExif, hasXmp, hasIptc, hasGpsTag, hasComment, false,
                                len, stripped, segs),
                        null
                );
            }
            int marker = data[pos++] & 0xFF;

            // 0x00 is byte-stuffing only valid inside entropy-coded scans, never as a marker
            if (marker == 0x00) {
                return new ScrubResult(
                        new InspectionReport(false, hasExif, hasXmp, hasIptc, hasGpsTag, hasComment, false,
                                len, stripped, segs),
                        null
                );
            }

            // EOI
            if (marker == 0xD9) {
                out.write(0xFF);
                out.write(0xD9);
                sawEoi = true;
                if (pos < len) {
                    hasPostEoi = true;
                    stripped++;
                    segs.add("POST_EOI_TRAILER(" + (len - pos) + "B)");
                }
                break;
            }

            // Standalone markers (RST0..RST7, TEM, SOI)
            if (marker == 0x01 || (marker >= 0xD0 && marker <= 0xD8)) {
                out.write(0xFF);
                out.write(marker);
                continue;
            }

            if (pos + 2 > len) {
                return new ScrubResult(
                        new InspectionReport(false, hasExif, hasXmp, hasIptc, hasGpsTag, hasComment, false,
                                len, stripped, segs),
                        null
                );
            }
            int segLen = ((data[pos] & 0xFF) << 8) | (data[pos + 1] & 0xFF);
            if (segLen < 2 || pos + segLen > len) {
                return new ScrubResult(
                        new InspectionReport(false, hasExif, hasXmp, hasIptc, hasGpsTag, hasComment, false,
                                len, stripped, segs),
                        null
                );
            }

            // SOS: copy header + entropy-coded scan up to the next real marker so progressive/multi-scan
            // JPEGs preserve subsequent DHT/DRI/SOS scans while still stripping any post-SOS APPn/COM!
            if (marker == 0xDA) {
                sawSos = true;
                out.write(0xFF);
                out.write(marker);
                out.write(data, pos, segLen);
                int scanStart = pos + segLen;
                int nextMarkerPos = findNextMarkerAfterScan(data, scanStart);
                if (nextMarkerPos < 0) {
                    return new ScrubResult(
                            new InspectionReport(false, hasExif, hasXmp, hasIptc, hasGpsTag, hasComment, false,
                                    len, stripped, segs),
                            null
                    );
                }
                out.write(data, scanStart, nextMarkerPos - scanStart);
                pos = nextMarkerPos;
                continue;
            }

            int payloadStart = pos + 2;
            int payloadLen = segLen - 2;
            boolean keep = shouldKeepSegment(marker, data, payloadStart, payloadLen);

            int preservedOrientation = 1;
            if (marker == 0xE1) { // APP1
                if (startsWithAscii(data, payloadStart, payloadLen, "Exif\u0000\u0000")) {
                    hasExif = true;
                    segs.add("APP1:EXIF");
                    int[] meta = inspectTiffIfd0(data, payloadStart + 6, payloadLen - 6);
                    if (meta[0] == 1) hasGpsTag = true;
                    if (meta[1] >= 2 && meta[1] <= 8) preservedOrientation = meta[1];
                } else if (startsWithAscii(data, payloadStart, payloadLen, "http://ns.adobe.com/xap/")) {
                    hasXmp = true;
                    segs.add("APP1:XMP");
                } else {
                    segs.add("APP1");
                }
            } else if (marker == 0xED) {
                hasIptc = true;
                segs.add("APP13:IPTC");
            } else if (marker == 0xFE) {
                hasComment = true;
                segs.add("COM");
            } else if (marker >= 0xE0 && marker <= 0xEF && !keep) {
                segs.add("APP" + (marker - 0xE0));
            }

            if (marker == 0xE1 && preservedOrientation >= 2 && preservedOrientation <= 8) {
                // Emit a minimal 1-tag sanitized EXIF Orientation header so portrait photos never rotate sideways.
                writeMinimalOrientationExif(out, preservedOrientation);
                stripped++;
            } else if (marker == 0xE0 && keep && payloadLen > 14) {
                // JFIF with embedded thumbnail: strip thumbnail bytes and zero Xthumb/Ythumb cleanly.
                out.write(0xFF);
                out.write(0xE0);
                out.write(0x00);
                out.write(16); // length = 2 + 14
                out.write(data, payloadStart, 12);
                out.write(0x00); // Xthumbnail = 0
                out.write(0x00); // Ythumbnail = 0
                stripped++;
                segs.add("APP0:JFIF_THUMB");
            } else if (keep) {
                out.write(0xFF);
                out.write(marker);
                out.write(data, pos, segLen);
            } else {
                stripped++;
            }
            pos += segLen;
        }

        boolean valid = sawSos && sawEoi;
        InspectionReport report = new InspectionReport(
                valid, hasExif, hasXmp, hasIptc, hasGpsTag, hasComment, hasPostEoi,
                len, stripped, segs
        );
        return new ScrubResult(report, valid ? out.toByteArray() : null);
    }

    private static boolean shouldKeepSegment(int marker, byte[] data, int payloadStart, int payloadLen) {
        // Essential JPEG coding tables and frame headers: SOF*, DHT, DQT, DRI, DNL, DHP, EXP
        if (marker == 0xC4 || marker == 0xDB || marker == 0xDD || marker == 0xDC || marker == 0xDE || marker == 0xDF) {
            return true;
        }
        if (marker >= 0xC0 && marker <= 0xCF && marker != 0xC8) {
            return true;
        }
        // APP0: strict JFIF\0 header only (reject JFXX / non-JFIF vendor APP0)
        if (marker == 0xE0) {
            return payloadLen >= 14 && startsWithAscii(data, payloadStart, payloadLen, "JFIF\u0000");
        }
        // APP2 only if ICC_PROFILE (preserve wide-gamut Display P3 / sRGB color accuracy)
        if (marker == 0xE2) {
            return startsWithAscii(data, payloadStart, payloadLen, "ICC_PROFILE\u0000");
        }
        // APP14 Adobe color transform
        if (marker == 0xEE) {
            return startsWithAscii(data, payloadStart, payloadLen, "Adobe");
        }
        return false;
    }

    private static int findNextMarkerAfterScan(byte[] data, int start) {
        int i = start;
        int len = data.length;
        while (i < len - 1) {
            if ((data[i] & 0xFF) == 0xFF) {
                int j = i + 1;
                while (j < len && (data[j] & 0xFF) == 0xFF) {
                    j++;
                }
                if (j >= len) return -1;
                int next = data[j] & 0xFF;
                if (next == 0x00 || (next >= 0xD0 && next <= 0xD7)) {
                    i = j + 1; // byte stuffing or restart marker inside entropy scan
                    continue;
                }
                return i; // real marker (EOI, DHT, DRI, SOS, APPn, etc.)
            }
            i++;
        }
        return -1;
    }

    private static boolean startsWithAscii(byte[] data, int offset, int len, String prefix) {
        byte[] p = prefix.getBytes(StandardCharsets.ISO_8859_1);
        if (len < p.length || offset + p.length > data.length) return false;
        for (int i = 0; i < p.length; i++) {
            if (data[offset + i] != p[i]) return false;
        }
        return true;
    }

    /** Emits a minimal sanitized APP1:EXIF carrying ONLY tag 0x0112 (Orientation, value 2..8). */
    private static void writeMinimalOrientationExif(ByteArrayOutputStream out, int orientation) {
        // 6B ("Exif\0\0") + 8B TIFF hdr (MM 002A 00000008) + 2B count(1) + 12B entry(0112 SHORT 1 val) + 4B nextIFD(0) = 32B payload -> segLen=34
        byte[] seg = new byte[]{
                (byte) 0xFF, (byte) 0xE1, 0x00, 34,
                'E', 'x', 'i', 'f', 0x00, 0x00,
                'M', 'M', 0x00, 0x2A, 0x00, 0x00, 0x00, 0x08,
                0x00, 0x01,
                0x01, 0x12, 0x00, 0x03, 0x00, 0x00, 0x00, 0x01,
                0x00, (byte) orientation, 0x00, 0x00,
                0x00, 0x00, 0x00, 0x00
        };
        out.write(seg, 0, seg.length);
    }

    /** Returns {hasGps (0/1), orientation (1..8)} with unsigned-long overflow-safe bounds checks and TIFF magic 0x002A check. */
    private static int[] inspectTiffIfd0(byte[] data, int tiffStart, int tiffLen) {
        int[] out = new int[]{0, 1};
        if (tiffStart < 0 || tiffLen < 14 || tiffStart > data.length - tiffLen) return out;
        boolean little = data[tiffStart] == 'I' && data[tiffStart + 1] == 'I';
        boolean big = data[tiffStart] == 'M' && data[tiffStart + 1] == 'M';
        if (!little && !big) return out;
        if (readU16(data, tiffStart + 2, little) != 0x002A) return out;
        long ifdOffset = readU32(data, tiffStart + 4, little) & 0xFFFFFFFFL;
        if (ifdOffset < 8L || ifdOffset > (long) tiffLen - 2L) return out;
        int pos = tiffStart + (int) ifdOffset;
        int tiffEnd = tiffStart + tiffLen;
        int entryCount = readU16(data, pos, little);
        pos += 2;
        for (int i = 0; i < entryCount && pos <= tiffEnd - 12; i++, pos += 12) {
            int tag = readU16(data, pos, little);
            if (tag == 0x8825) {
                out[0] = 1;
            } else if (tag == 0x0112) {
                int type = readU16(data, pos + 2, little);
                if (type == 3) { // TIFF SHORT
                    int val = readU16(data, pos + 8, little);
                    if (val >= 1 && val <= 8) out[1] = val;
                }
            }
        }
        return out;
    }

    private static int readU16(byte[] b, int off, boolean little) {
        int b0 = b[off] & 0xFF;
        int b1 = b[off + 1] & 0xFF;
        return little ? (b0 | (b1 << 8)) : ((b0 << 8) | b1);
    }

    private static int readU32(byte[] b, int off, boolean little) {
        int b0 = b[off] & 0xFF;
        int b1 = b[off + 1] & 0xFF;
        int b2 = b[off + 2] & 0xFF;
        int b3 = b[off + 3] & 0xFF;
        return little
                ? (b0 | (b1 << 8) | (b2 << 16) | (b3 << 24))
                : ((b0 << 24) | (b1 << 16) | (b2 << 8) | b3);
    }
}
