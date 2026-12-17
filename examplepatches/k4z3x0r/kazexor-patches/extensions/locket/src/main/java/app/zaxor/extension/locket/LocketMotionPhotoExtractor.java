/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketMotionPhotoExtractor.java
// Java / Android API 26+ / Clean-room Motion Photo (JPEG + embedded MP4) extractor

package app.zaxor.extension.locket;

import android.content.ContentResolver;
import android.content.Context;
import android.net.Uri;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Clean-room parser and extractor for Android Motion Photos (Google Camera, Samsung Motion Photo,
 * Xiaomi/HyperOS Live Photo). Scans both XMP {@code GCamera:MicroVideoOffset} / {@code Item:Length}
 * metadata and ISO BMFF {@code ftyp} box boundaries without loading unbounded files into memory.
 */
@SuppressWarnings("unused")
public final class LocketMotionPhotoExtractor {

    /** Safety cap: 64 MiB maximum input stream read to prevent OOM on malformed files. */
    static final int MAX_INPUT_BYTES = 64 * 1024 * 1024;
    /** Minimum plausible MP4 container size (ftyp + moov/mdat). */
    static final int MIN_MP4_BYTES = 1024;

    private static final int HEADER_SCAN_LIMIT = 256 * 1024;
    private static final Pattern XMP_MICRO_VIDEO_OFFSET =
            Pattern.compile("GCamera:MicroVideoOffset\\s*=\\s*\"(\\d+)\"");
    private static final Pattern XMP_MOTION_PHOTO_LEN =
            Pattern.compile("Item:Mime=\"video/mp4\"[^>]*Item:Length=\"(\\d+)\"");
    private static final Pattern XMP_MOTION_PHOTO_LEN_ALT =
            Pattern.compile("Item:Length=\"(\\d+)\"[^>]*Item:Mime=\"video/mp4\"");

    private LocketMotionPhotoExtractor() {
    }

    /**
     * Locates the byte offset where an embedded MP4 container begins inside a Motion Photo JPEG.
     *
     * @param jpegBytes complete Motion Photo bytes
     * @return non-negative start offset of the MP4 payload, or {@code -1} if not a Motion Photo
     */
    public static int findEmbeddedMp4Offset(byte[] jpegBytes) {
        if (jpegBytes == null || jpegBytes.length < MIN_MP4_BYTES + 4) {
            return -1;
        }
        // Must start with JPEG SOI (0xFF 0xD8).
        if ((jpegBytes[0] & 0xFF) != 0xFF || (jpegBytes[1] & 0xFF) != 0xD8) {
            return -1;
        }

        // 1. Fast XMP header check (GCamera:MicroVideoOffset or Container:Item video/mp4 length).
        int scanLen = Math.min(jpegBytes.length, HEADER_SCAN_LIMIT);
        String header = new String(jpegBytes, 0, scanLen, StandardCharsets.ISO_8859_1);
        int xmpTailLength = parseTailLengthFromXmp(header);
        if (xmpTailLength >= MIN_MP4_BYTES && xmpTailLength < jpegBytes.length - 4) {
            int candidate = jpegBytes.length - xmpTailLength;
            if (isIsoBmffFtypAt(jpegBytes, candidate)) {
                return candidate;
            }
        }

        // 2. Fallback structural scan: locate 'ftyp' box header (size[4] + "ftyp") after JPEG EOI (0xFF 0xD9).
        int searchStart = Math.max(4, findFirstJpegEoi(jpegBytes));
        for (int i = searchStart; i <= jpegBytes.length - 12; i++) {
            if (jpegBytes[i] == 'f' && jpegBytes[i + 1] == 't'
                    && jpegBytes[i + 2] == 'y' && jpegBytes[i + 3] == 'p') {
                int boxStart = i - 4;
                if (boxStart >= 2 && isValidFtypBox(jpegBytes, boxStart)) {
                    return boxStart;
                }
            }
        }
        return -1;
    }

    static int parseTailLengthFromXmp(String header) {
        if (header == null || header.isEmpty()) {
            return -1;
        }
        for (Pattern p : new Pattern[]{XMP_MICRO_VIDEO_OFFSET, XMP_MOTION_PHOTO_LEN, XMP_MOTION_PHOTO_LEN_ALT}) {
            Matcher m = p.matcher(header);
            if (m.find()) {
                try {
                    long val = Long.parseLong(m.group(1));
                    if (val >= MIN_MP4_BYTES && val <= MAX_INPUT_BYTES) {
                        return (int) val;
                    }
                } catch (NumberFormatException ignored) {
                    // Continue to next pattern.
                }
            }
        }
        return -1;
    }

    private static int findFirstJpegEoi(byte[] data) {
        for (int i = 2; i < data.length - 1; i++) {
            if ((data[i] & 0xFF) == 0xFF && (data[i + 1] & 0xFF) == 0xD9) {
                return i + 2;
            }
        }
        return 2;
    }

    private static boolean isIsoBmffFtypAt(byte[] data, int offset) {
        if (offset < 0 || offset + 12 > data.length) {
            return false;
        }
        return data[offset + 4] == 'f'
                && data[offset + 5] == 't'
                && data[offset + 6] == 'y'
                && data[offset + 7] == 'p'
                && isValidFtypBox(data, offset);
    }

    private static boolean isValidFtypBox(byte[] data, int boxStart) {
        if (boxStart < 0 || boxStart + 12 > data.length) {
            return false;
        }
        int boxSize = ((data[boxStart] & 0xFF) << 24)
                | ((data[boxStart + 1] & 0xFF) << 16)
                | ((data[boxStart + 2] & 0xFF) << 8)
                | (data[boxStart + 3] & 0xFF);
        return boxSize >= 16 && boxSize <= 128 && (data.length - boxStart) >= MIN_MP4_BYTES;
    }

    /**
     * Reads a picked {@link Uri} and extracts its embedded Motion Photo MP4 into app cache if present.
     *
     * @return extracted {@code .mp4} {@link File} in cache, or {@code null} if the file is a regular still image
     */
    public static File extractEmbeddedMp4ToCache(Context context, Uri uri) {
        if (context == null || uri == null) {
            return null;
        }
        ContentResolver resolver = context.getContentResolver();
        if (resolver == null) {
            return null;
        }
        byte[] raw;
        try (InputStream in = resolver.openInputStream(uri)) {
            if (in == null) {
                return null;
            }
            raw = readBounded(in, MAX_INPUT_BYTES);
        } catch (IOException | SecurityException e) {
            LocketPatchesLogger.warn("MotionPhoto", "Failed reading URI for motion check: " + e.getMessage());
            return null;
        }
        if (raw == null) {
            return null;
        }
        int mp4Offset = findEmbeddedMp4Offset(raw);
        if (mp4Offset < 0) {
            return null;
        }
        int mp4Len = raw.length - mp4Offset;
        if (mp4Len < MIN_MP4_BYTES) {
            return null;
        }
        File cacheDir = context.getCacheDir();
        if (cacheDir == null) {
            return null;
        }
        File outDir = new File(cacheDir, "kazexor_motion");
        if (!outDir.exists() && !outDir.mkdirs()) {
            return null;
        }
        cleanupOldMotionCache(outDir);
        File outFile = new File(outDir, String.format(Locale.US, "motion_%d.mp4", System.currentTimeMillis()));
        try (FileOutputStream fos = new FileOutputStream(outFile)) {
            fos.write(raw, mp4Offset, mp4Len);
            fos.flush();
            LocketPatchesLogger.info("MotionPhoto", "Extracted embedded MP4 (" + mp4Len + " bytes) -> " + outFile.getName());
            return outFile;
        } catch (IOException e) {
            LocketPatchesLogger.warn("MotionPhoto", "Failed writing extracted MP4: " + e.getMessage());
            return null;
        }
    }

    private static byte[] readBounded(InputStream in, int maxBytes) throws IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream(Math.min(65536, maxBytes));
        byte[] buf = new byte[16384];
        int total = 0;
        int n;
        while ((n = in.read(buf)) != -1) {
            total += n;
            if (total > maxBytes) {
                return null;
            }
            bos.write(buf, 0, n);
        }
        return bos.toByteArray();
    }

    private static void cleanupOldMotionCache(File dir) {
        File[] files = dir.listFiles();
        if (files == null || files.length <= 4) {
            return;
        }
        long cutoff = System.currentTimeMillis() - 600_000L;
        for (File f : files) {
            if (f.lastModified() < cutoff) {
                //noinspection ResultOfMethodCallIgnored
                f.delete();
            }
        }
    }
}
