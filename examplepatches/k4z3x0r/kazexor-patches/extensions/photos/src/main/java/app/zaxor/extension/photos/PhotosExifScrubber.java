/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosExifScrubber.java
// Java / Android API 26+ / Lossless ITU-T T.81 JPEG EXIF/GPS/XMP/IPTC/Motion-Trailer Inspector & Scrubber

package app.zaxor.extension.photos;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@SuppressWarnings("unused")
public final class PhotosExifScrubber {

    public static final int MAX_JPEG_BYTES = 32 * 1024 * 1024;
    private static final int MAX_IFD_ENTRIES = 64;

    public static final class CameraMetadata {
        public final boolean validJpeg;
        public final int fileBytes;
        public final int width;
        public final int height;
        public final String make;
        public final String model;
        public final String dateTimeOriginal;
        public final String fNumber;
        public final String exposureTime;
        public final String iso;
        public final String focalLength;
        public final boolean hasExif;
        public final boolean hasGps;
        public final boolean hasXmp;
        public final boolean hasPostEoiTrailer;

        public CameraMetadata(
                boolean validJpeg,
                int fileBytes,
                int width,
                int height,
                String make,
                String model,
                String dateTimeOriginal,
                String fNumber,
                String exposureTime,
                String iso,
                String focalLength,
                boolean hasExif,
                boolean hasGps,
                boolean hasXmp,
                boolean hasPostEoiTrailer
        ) {
            this.validJpeg = validJpeg;
            this.fileBytes = fileBytes;
            this.width = width;
            this.height = height;
            this.make = make != null ? make : "";
            this.model = model != null ? model : "";
            this.dateTimeOriginal = dateTimeOriginal != null ? dateTimeOriginal : "";
            this.fNumber = fNumber != null ? fNumber : "";
            this.exposureTime = exposureTime != null ? exposureTime : "";
            this.iso = iso != null ? iso : "";
            this.focalLength = focalLength != null ? focalLength : "";
            this.hasExif = hasExif;
            this.hasGps = hasGps;
            this.hasXmp = hasXmp;
            this.hasPostEoiTrailer = hasPostEoiTrailer;
        }

        public String formatMegapixels() {
            if (width <= 0 || height <= 0) return "";
            double mp = ((long) width * (long) height) / 1_000_000.0;
            return String.format(Locale.US, "%.1f MP", mp);
        }

        public String cameraLabel() {
            if (make.isEmpty() && model.isEmpty()) return "";
            if (make.isEmpty()) return model;
            if (model.isEmpty()) return make;
            if (model.toLowerCase(Locale.ROOT).startsWith(make.toLowerCase(Locale.ROOT))) {
                return model;
            }
            return make + " " + model;
        }

        public String formatExposureSummary() {
            StringBuilder sb = new StringBuilder();
            if (!fNumber.isEmpty()) sb.append(fNumber);
            if (!exposureTime.isEmpty()) {
                if (sb.length() > 0) sb.append(" · ");
                sb.append(exposureTime);
            }
            if (!iso.isEmpty()) {
                if (sb.length() > 0) sb.append(" · ");
                sb.append(iso);
            }
            if (!focalLength.isEmpty()) {
                if (sb.length() > 0) sb.append(" · ");
                sb.append(focalLength);
            }
            return sb.toString();
        }
    }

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

    public static final class HeicResult {
        public final byte[] cleanedBytes;
        public final int strippedItems;

        HeicResult(byte[] cleanedBytes, int strippedItems) {
            this.cleanedBytes = cleanedBytes;
            this.strippedItems = strippedItems;
        }
    }

    /**
     * Zeroes Exif/XMP items and motion-photo/uuid boxes of a still HEIC in place, so no offset moves.
     * Returns null when the layout cannot be cleaned completely.
     */
    public static HeicResult scrubHeic(byte[] data) {
        if (data == null || data.length < 16 || data.length > MAX_JPEG_BYTES || !"ftyp".equals(fourCc(data, 4))) {
            return null;
        }
        try {
            String brands = new String(data, 8, Math.min(data.length, (int) be(data, 0, 4)) - 8,
                    StandardCharsets.ISO_8859_1);
            if (!brands.contains("heic") && !brands.contains("heix") && !brands.contains("mif1")) return null;
            byte[] out = data.clone();
            int stripped = 0;
            int[] meta = null;
            for (int[] box : boxes(data, 0, data.length)) {
                String type = fourCc(data, box[0] + 4);
                if ("meta".equals(type)) {
                    if (meta != null) return null;
                    meta = box;
                } else if ("mpvd".equals(type) || "uuid".equals(type)) {
                    Arrays.fill(out, box[1], box[2], (byte) 0);
                    stripped++;
                } else if (!"ftyp".equals(type) && !"mdat".equals(type) && !"free".equals(type)
                        && !"skip".equals(type)) {
                    return null;
                }
            }
            if (meta == null) return null;
            int[] iinf = null;
            int[] iloc = null;
            int[] idat = null;
            for (int[] box : boxes(data, meta[1] + 4, meta[2])) {
                String type = fourCc(data, box[0] + 4);
                if ("iinf".equals(type)) iinf = box;
                else if ("iloc".equals(type)) iloc = box;
                else if ("idat".equals(type)) idat = box;
            }
            if (iinf == null || iloc == null) return null;

            Set<Long> targets = new HashSet<>();
            int first = iinf[1] + 4 + (data[iinf[1]] == 0 ? 2 : 4);
            for (int[] infe : boxes(data, first, iinf[2])) {
                int version = data[infe[1]];
                if (version != 2 && version != 3) return null;
                int idSize = version == 2 ? 2 : 4;
                long id = be(data, infe[1] + 4, idSize);
                String type = fourCc(data, infe[1] + 4 + idSize + 2);
                if ("Exif".equals(type) || "mime".equals(type) || "uri ".equals(type)) targets.add(id);
            }

            int p = iloc[1];
            int version = data[p];
            if (version < 0 || version > 2) return null;
            int offsetSize = (data[p + 4] >> 4) & 0xF;
            int lengthSize = data[p + 4] & 0xF;
            int baseSize = (data[p + 5] >> 4) & 0xF;
            int indexSize = version == 0 ? 0 : data[p + 5] & 0xF;
            p += 6;
            int idSize = version < 2 ? 2 : 4;
            long count = be(data, p, idSize);
            p += idSize;
            Set<Long> located = new HashSet<>();
            for (long i = 0; i < count; i++) {
                long id = be(data, p, idSize);
                p += idSize;
                int method = 0;
                if (version > 0) {
                    method = (int) be(data, p, 2) & 0xF;
                    p += 2;
                }
                long dataRef = be(data, p, 2);
                long base = be(data, p + 2, baseSize);
                p += 2 + baseSize;
                int extents = (int) be(data, p, 2);
                p += 2;
                for (int e = 0; e < extents; e++) {
                    p += indexSize;
                    long offset = base + be(data, p, offsetSize);
                    long length = be(data, p + offsetSize, lengthSize);
                    p += offsetSize + lengthSize;
                    if (!targets.contains(id)) continue;
                    if (dataRef != 0 || method > 1 || length <= 0 || (method == 1 && idat == null)) return null;
                    long start = method == 1 ? idat[1] + offset : offset;
                    long limit = method == 1 ? idat[2] : data.length;
                    if (start < 0 || length > limit || start > limit - length) return null;
                    Arrays.fill(out, (int) start, (int) (start + length), (byte) 0);
                    located.add(id);
                }
                if (p > iloc[2]) return null;
            }
            if (!located.containsAll(targets)) return null;
            return new HeicResult(out, stripped + targets.size());
        } catch (RuntimeException malformed) {
            return null;
        }
    }

    /** Child boxes in [from, to) as {boxStart, payloadStart, boxEnd}; throws unless they cover the range exactly. */
    private static List<int[]> boxes(byte[] d, int from, int to) {
        List<int[]> found = new ArrayList<>();
        int pos = from;
        while (pos < to) {
            long size = be(d, pos, 4);
            int header = 8;
            if (size == 1) {
                size = be(d, pos + 8, 8);
                header = 16;
            } else if (size == 0) {
                size = to - pos;
            }
            if (size < header || size > to - pos) throw new IllegalArgumentException("bad box size");
            found.add(new int[]{pos, pos + header, (int) (pos + size)});
            pos += (int) size;
        }
        return found;
    }

    private static long be(byte[] d, int at, int width) {
        long v = 0;
        for (int i = 0; i < width; i++) v = (v << 8) | (d[at + i] & 0xFF);
        return v;
    }

    private static String fourCc(byte[] d, int at) {
        return new String(d, at, 4, StandardCharsets.ISO_8859_1);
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

    /**
     * Pure ITU-T T.81 + TIFF IFD0/ExifIFD/GPS binary metadata decoder for {@link PhotosExifHudController}.
     * Strictly bounded (no heap explosion on crafted JPEGs, max 64 entries per IFD).
     */
    public static CameraMetadata extractCameraMetadata(byte[] data) {
        if (data == null || data.length < 4 || data.length > MAX_JPEG_BYTES
                || (data[0] & 0xFF) != 0xFF || (data[1] & 0xFF) != 0xD8) {
            return new CameraMetadata(false, data != null ? data.length : 0, 0, 0,
                    "", "", "", "", "", "", "", false, false, false, false);
        }
        int width = 0;
        int height = 0;
        String make = "";
        String model = "";
        String dateOriginal = "";
        String fNumber = "";
        String exposureTime = "";
        String iso = "";
        String focalLength = "";
        boolean hasExif = false;
        boolean hasGps = false;
        boolean hasXmp = false;
        boolean hasPostEoi = false;
        boolean sawSos = false;
        boolean sawEoi = false;

        int pos = 2;
        int len = data.length;
        while (pos < len) {
            if ((data[pos] & 0xFF) != 0xFF) break;
            while (pos < len && (data[pos] & 0xFF) == 0xFF) pos++;
            if (pos >= len) break;
            int marker = data[pos++] & 0xFF;
            if (marker == 0x00) break;
            if (marker == 0xD9) {
                sawEoi = true;
                hasPostEoi = pos < len;
                break;
            }
            if (marker == 0x01 || (marker >= 0xD0 && marker <= 0xD8)) continue;
            if (pos + 2 > len) break;
            int segLen = ((data[pos] & 0xFF) << 8) | (data[pos + 1] & 0xFF);
            if (segLen < 2 || pos + segLen > len) break;

            if (marker == 0xDA) {
                sawSos = true;
                int nextPos = findNextMarkerAfterScan(data, pos + segLen);
                if (nextPos < 0) break;
                pos = nextPos;
                continue;
            }

            int payloadStart = pos + 2;
            int payloadLen = segLen - 2;
            // SOF0..SOF3, SOF5..SOF7, SOF9..SOF11, SOF13..SOF15 encode image height/width at payload+1..+4
            if (width == 0 && payloadLen >= 5 && isSofMarker(marker)) {
                height = ((data[payloadStart + 1] & 0xFF) << 8) | (data[payloadStart + 2] & 0xFF);
                width = ((data[payloadStart + 3] & 0xFF) << 8) | (data[payloadStart + 4] & 0xFF);
            } else if (marker == 0xE1) {
                if (startsWithAscii(data, payloadStart, payloadLen, "Exif\u0000\u0000")) {
                    hasExif = true;
                    String[] parsed = new String[]{"", "", "", "", "", "", ""}; // make,model,dt,fnum,exp,iso,focal
                    boolean[] flags = new boolean[]{false}; // hasGps
                    parseCameraTiff(data, payloadStart + 6, payloadLen - 6, parsed, flags);
                    if (!parsed[0].isEmpty()) make = parsed[0];
                    if (!parsed[1].isEmpty()) model = parsed[1];
                    if (!parsed[2].isEmpty()) dateOriginal = parsed[2];
                    if (!parsed[3].isEmpty()) fNumber = parsed[3];
                    if (!parsed[4].isEmpty()) exposureTime = parsed[4];
                    if (!parsed[5].isEmpty()) iso = parsed[5];
                    if (!parsed[6].isEmpty()) focalLength = parsed[6];
                    if (flags[0]) hasGps = true;
                } else if (startsWithAscii(data, payloadStart, payloadLen, "http://ns.adobe.com/xap/")) {
                    hasXmp = true;
                }
            }
            pos += segLen;
        }

        boolean valid = sawSos && sawEoi;
        return new CameraMetadata(valid, len, width, height, make, model, dateOriginal,
                fNumber, exposureTime, iso, focalLength, hasExif, hasGps, hasXmp, hasPostEoi);
    }

    private static boolean isSofMarker(int m) {
        return (m >= 0xC0 && m <= 0xC3) || (m >= 0xC5 && m <= 0xC7)
                || (m >= 0xC9 && m <= 0xCB) || (m >= 0xCD && m <= 0xCF);
    }

    private static void parseCameraTiff(byte[] data, int tiffStart, int tiffLen, String[] out, boolean[] flags) {
        if (tiffStart < 0 || tiffLen < 14 || tiffStart > data.length - tiffLen) return;
        boolean little = data[tiffStart] == 'I' && data[tiffStart + 1] == 'I';
        boolean big = data[tiffStart] == 'M' && data[tiffStart + 1] == 'M';
        if (!little && !big) return;
        if (readU16(data, tiffStart + 2, little) != 0x002A) return;
        long ifd0Off = readU32(data, tiffStart + 4, little) & 0xFFFFFFFFL;
        if (ifd0Off < 8L || ifd0Off > (long) tiffLen - 2L) return;

        int tiffEnd = tiffStart + tiffLen;
        int pos = tiffStart + (int) ifd0Off;
        int count = Math.min(MAX_IFD_ENTRIES, readU16(data, pos, little));
        pos += 2;
        long exifIfdOff = -1L;

        for (int i = 0; i < count && pos <= tiffEnd - 12; i++, pos += 12) {
            int tag = readU16(data, pos, little);
            int type = readU16(data, pos + 2, little);
            long cnt = readU32(data, pos + 4, little) & 0xFFFFFFFFL;
            if (tag == 0x8825) {
                flags[0] = true;
            } else if (tag == 0x8769 && (type == 4 || type == 3)) {
                exifIfdOff = type == 4
                        ? (readU32(data, pos + 8, little) & 0xFFFFFFFFL)
                        : (readU16(data, pos + 8, little) & 0xFFFFL);
            } else if (tag == 0x010F && type == 2) {
                out[0] = readTiffAscii(data, tiffStart, tiffEnd, pos + 8, cnt, little);
            } else if (tag == 0x0110 && type == 2) {
                out[1] = readTiffAscii(data, tiffStart, tiffEnd, pos + 8, cnt, little);
            }
        }

        if (exifIfdOff >= 8L && exifIfdOff <= (long) tiffLen - 2L) {
            int ePos = tiffStart + (int) exifIfdOff;
            int eCount = Math.min(MAX_IFD_ENTRIES, readU16(data, ePos, little));
            ePos += 2;
            for (int i = 0; i < eCount && ePos <= tiffEnd - 12; i++, ePos += 12) {
                int tag = readU16(data, ePos, little);
                int type = readU16(data, ePos + 2, little);
                long cnt = readU32(data, ePos + 4, little) & 0xFFFFFFFFL;
                if (tag == 0x9003 && type == 2) {
                    out[2] = readTiffAscii(data, tiffStart, tiffEnd, ePos + 8, cnt, little);
                } else if (tag == 0x829D && type == 5) {
                    long[] r = readTiffRational(data, tiffStart, tiffEnd, ePos + 8, little);
                    if (r != null && r[1] > 0L) {
                        double f = (double) r[0] / (double) r[1];
                        out[3] = String.format(Locale.US, "f/%.1f", f);
                    }
                } else if (tag == 0x829A && type == 5) {
                    long[] r = readTiffRational(data, tiffStart, tiffEnd, ePos + 8, little);
                    if (r != null && r[1] > 0L && r[0] > 0L) {
                        if (r[0] < r[1]) {
                            long denom = Math.max(1L, Math.round((double) r[1] / (double) r[0]));
                            out[4] = "1/" + denom + "s";
                        } else {
                            double sec = (double) r[0] / (double) r[1];
                            out[4] = String.format(Locale.US, "%.1fs", sec);
                        }
                    }
                } else if (tag == 0x8827 && (type == 3 || type == 4)) {
                    long isoVal = type == 3
                            ? (readU16(data, ePos + 8, little) & 0xFFFFL)
                            : (readU32(data, ePos + 8, little) & 0xFFFFFFFFL);
                    if (isoVal > 0L && isoVal <= 1_000_000L) {
                        out[5] = "ISO " + isoVal;
                    }
                } else if (tag == 0x920A && type == 5) {
                    long[] r = readTiffRational(data, tiffStart, tiffEnd, ePos + 8, little);
                    if (r != null && r[1] > 0L) {
                        double mm = (double) r[0] / (double) r[1];
                        out[6] = Math.abs(mm - Math.round(mm)) < 0.05
                                ? (Math.round(mm) + "mm")
                                : String.format(Locale.US, "%.1fmm", mm);
                    }
                }
            }
        }
    }

    private static String readTiffAscii(byte[] data, int tiffStart, int tiffEnd, int valFieldPos, long count, boolean little) {
        if (count <= 0L || count > 128L) return "";
        int n = (int) count;
        int start;
        if (n <= 4) {
            start = valFieldPos;
        } else {
            long off = readU32(data, valFieldPos, little) & 0xFFFFFFFFL;
            if (off < 8L || tiffStart + off + n > tiffEnd) return "";
            start = tiffStart + (int) off;
        }
        int end = start + n;
        if (end > tiffEnd) return "";
        while (end > start && data[end - 1] == 0) end--;
        return new String(data, start, end - start, StandardCharsets.UTF_8).trim();
    }

    private static long[] readTiffRational(byte[] data, int tiffStart, int tiffEnd, int valFieldPos, boolean little) {
        long off = readU32(data, valFieldPos, little) & 0xFFFFFFFFL;
        if (off < 8L || tiffStart + off + 8L > tiffEnd) return null;
        int p = tiffStart + (int) off;
        long num = readU32(data, p, little) & 0xFFFFFFFFL;
        long den = readU32(data, p + 4, little) & 0xFFFFFFFFL;
        return new long[]{num, den};
    }
    static boolean supportedStill(String mime) {
        return "image/jpeg".equals(mime) || "image/png".equals(mime) || "image/webp".equals(mime)
                || "image/gif".equals(mime) || "image/heic".equals(mime) || "image/heif".equals(mime)
                || "image/avif".equals(mime);
    }

    // Parse every scan, including progressive JPEG inter-scan markers. Only coding segments survive.
    static void streamPrivateJpeg(java.io.InputStream source, java.io.OutputStream out) throws java.io.IOException {
        java.io.DataInputStream in = new java.io.DataInputStream(source);
        if (in.readUnsignedShort() != 0xffd8) throw new java.io.IOException("Invalid JPEG");
        out.write(255); out.write(216);
        boolean scan = false, seenScan = false, frame = false, oriented = false;
        byte[] segment = new byte[65535];
        while (true) {
            int next = in.readUnsignedByte();
            if (next != 255) {
                if (!scan) throw new java.io.IOException("Expected marker");
                out.write(next);
                continue;
            }
            int marker;
            do { marker = in.readUnsignedByte(); } while (marker == 255);
            if (scan && (marker == 0 || (marker >= 208 && marker <= 215))) {
                out.write(255); out.write(marker);
                continue;
            }
            if (marker == 217 && seenScan) { out.write(255); out.write(217); return; }
            scan = false;
            int length = in.readUnsignedShort() - 2;
            if (length < 0) throw new java.io.IOException("Invalid segment");
            in.readFully(segment, 0, length);
            if ((marker >= 224 && marker <= 239) || marker == 254) {
                if (!oriented && !seenScan && marker == 225 && startsWithAscii(segment, 0, length, "Exif\u0000\u0000")) {
                    int value = inspectTiffIfd0(segment, 6, length - 6)[1];
                    if (value >= 2 && value <= 8) {
                        ByteArrayOutputStream minimal = new ByteArrayOutputStream(36);
                        writeMinimalOrientationExif(minimal, value);
                        minimal.writeTo(out);
                        oriented = true;
                    }
                }
                continue;
            }
            if (marker == 192 || marker == 193 || marker == 194) {
                if (length < 9 || length != 6 + 3 * (segment[5] & 255)) throw new java.io.IOException("Invalid frame");
                frame = true;
            } else if (marker == 218) {
                if (!frame || length < 6 || length != 4 + 2 * (segment[0] & 255)) throw new java.io.IOException("Invalid scan");
                scan = seenScan = true;
            } else if (marker != 196 && marker != 219 && marker != 221) throw new java.io.IOException("Unsupported marker");
            out.write(255); out.write(marker); out.write((length + 2) >>> 8); out.write(length + 2);
            out.write(segment, 0, length);
        }
    }
}
