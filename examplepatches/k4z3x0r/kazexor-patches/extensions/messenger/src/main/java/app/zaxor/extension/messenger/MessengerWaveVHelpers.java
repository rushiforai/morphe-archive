/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.messenger;

import android.view.Gravity;
import android.view.ViewGroup;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;

/**
 * Verified Wave V runtime helpers for Messenger X0R:
 * <ul>
 *   <li>Mini Chat display-bounds rotation clamping & detach state safety</li>
 *   <li>Lossless pre-send JPEG GPS/EXIF/XMP/IPTC/COM metadata scrubber (preserving Orientation)</li>
 * </ul>
 * 100% Non-Root, Android API 26+ compile-clean, zero hardcoded Redex identifiers.
 */
@SuppressWarnings("unused")
public final class MessengerWaveVHelpers {
    private static final int MAX_EXIF_SCRUB_BYTES = 32 * 1024 * 1024;

    private MessengerWaveVHelpers() {}

    public static void resetCaches() {}

    static void clearTestState() {}

    // ── 1. Mini Chat Rotation & Detach Bounds Guard ─────────────────────────

    public static boolean isMiniChatBoundsGuardActive() {
        return MessengerSettings.isActive(MessengerPatchFeature.MINICHAT_BOUNDS_ROTATION_GUARD);
    }

    /**
     * Clamps floating Chat Head window coordinates into current display bounds using default
     * TOP|LEFT anchoring. Prefer {@link #clampChatHeadCoordinates(int, int, int, int, int, int, int, int)}
     * when {@code WindowManager.LayoutParams.gravity} is available.
     */
    public static int[] clampChatHeadCoordinates(
            int x,
            int y,
            int width,
            int height,
            int displayW,
            int displayH,
            int minVisiblePx
    ) {
        return clampChatHeadCoordinates(
                x, y, width, height, displayW, displayH, minVisiblePx, Gravity.TOP | Gravity.LEFT);
    }

    /**
     * Gravity-aware display-bounds clamping so portrait/landscape rotation or foldable hinge resizes
     * never strand floating Chat Heads off-screen without corrupting CENTER or RIGHT/END offsets.
     */
    public static int[] clampChatHeadCoordinates(
            int x,
            int y,
            int width,
            int height,
            int displayW,
            int displayH,
            int minVisiblePx,
            int gravity
    ) {
        if (displayW <= 0 || displayH <= 0) {
            return new int[]{x, y};
        }
        if (width == ViewGroup.LayoutParams.MATCH_PARENT || height == ViewGroup.LayoutParams.MATCH_PARENT) {
            return new int[]{x, y};
        }
        int visibleMin = Math.max(24, Math.min(minVisiblePx, Math.min(displayW, displayH) / 2));
        int effH = height > 0 ? height : visibleMin;

        int hGrav = gravity & Gravity.HORIZONTAL_GRAVITY_MASK;
        int clampedX = x;
        if (hGrav == 0 || hGrav == Gravity.LEFT) {
            int maxX = Math.max(0, displayW - visibleMin);
            clampedX = Math.max(0, Math.min(x, maxX));
        } else if (hGrav == Gravity.CENTER_HORIZONTAL) {
            int halfW = Math.max(0, displayW / 2);
            clampedX = Math.max(-halfW, Math.min(x, halfW));
        }

        int vGrav = gravity & Gravity.VERTICAL_GRAVITY_MASK;
        int clampedY = y;
        if (vGrav == 0 || vGrav == Gravity.TOP) {
            int maxY = Math.max(0, displayH - Math.min(effH, visibleMin));
            clampedY = Math.max(0, Math.min(y, maxY));
        } else if (vGrav == Gravity.CENTER_VERTICAL) {
            int halfH = Math.max(0, displayH / 2);
            clampedY = Math.max(-halfH, Math.min(y, halfH));
        }

        return new int[]{clampedX, clampedY};
    }

    // ── 2. Pre-Send Photo GPS & EXIF Metadata Scrubber (Strict ITU-T T.81 Allowlist) ──

    public static byte[] scrubJpegBytesIfEnabled(byte[] jpegBytes) {
        if (jpegBytes == null || jpegBytes.length < 4 || jpegBytes.length > MAX_EXIF_SCRUB_BYTES) {
            return jpegBytes;
        }
        if (!MessengerSettings.isActive(MessengerPatchFeature.PRE_SEND_EXIF_SCRUBBER)) {
            return jpegBytes;
        }
        if ((jpegBytes[0] & 0xFF) != 0xFF || (jpegBytes[1] & 0xFF) != 0xD8) {
            return jpegBytes;
        }
        byte[] cleaned = scrubJpegBytesLossless(jpegBytes);
        return cleaned != null ? cleaned : jpegBytes;
    }

    public static void scrubJpegFileIfEnabled(File file) {
        if (file == null) return;
        if (!MessengerSettings.isActive(MessengerPatchFeature.PRE_SEND_EXIF_SCRUBBER)) return;
        scrubJpegFileLossless(file);
    }

    static boolean scrubJpegFileLossless(File file) {
        if (file == null) return false;
        Path path = file.toPath();
        if (Files.isSymbolicLink(path)) {
            MessengerLogger.w("scrubJpegFileLossless rejected symlink");
            return false;
        }
        if (!file.isFile() || !file.canRead() || !file.canWrite()) return false;
        long len = file.length();
        if (len < 4L || len > MAX_EXIF_SCRUB_BYTES) return false;
        File tmp = null;
        try {
            byte[] raw = readFileBytes(file, MAX_EXIF_SCRUB_BYTES);
            if (raw == null || raw.length < 4) return false;
            if ((raw[0] & 0xFF) != 0xFF || (raw[1] & 0xFF) != 0xD8) return false;
            byte[] cleaned = scrubJpegBytesLossless(raw);
            if (cleaned == null || cleaned == raw || Arrays.equals(cleaned, raw)) return false;
            if (Files.isSymbolicLink(path)) return false;
            File parent = file.getParentFile();
            tmp = File.createTempFile(".zaxor_exif_", ".tmp", parent);
            try (FileOutputStream fos = new FileOutputStream(tmp)) {
                fos.write(cleaned);
                fos.flush();
                try {
                    fos.getFD().sync();
                } catch (Throwable ignored) {}
            }
            try {
                Files.move(tmp.toPath(), path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                tmp = null;
                return true;
            } catch (Throwable atomicUnsupported) {
                try {
                    Files.move(tmp.toPath(), path, StandardCopyOption.REPLACE_EXISTING);
                    tmp = null;
                    return true;
                } catch (Throwable moveErr) {
                    if (tmp.renameTo(file)) {
                        tmp = null;
                        return true;
                    }
                    throw moveErr;
                }
            }
        } catch (Throwable t) {
            MessengerLogger.w("scrubJpegFileIfEnabled skipped: " + t.getClass().getSimpleName());
            return false;
        } finally {
            if (tmp != null && tmp.exists()) {
                //noinspection ResultOfMethodCallIgnored
                tmp.delete();
            }
        }
    }

    static byte[] scrubJpegBytesLossless(byte[] data) {
        if (data == null || data.length < 4 || data.length > MAX_EXIF_SCRUB_BYTES) return null;
        if ((data[0] & 0xFF) != 0xFF || (data[1] & 0xFF) != 0xD8) {
            return null;
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream(data.length);
        out.write(0xFF);
        out.write(0xD8);

        boolean sawSos = false;
        boolean sawEoi = false;
        boolean orientationEmitted = false;
        int stripped = 0;

        int pos = 2;
        int len = data.length;
        while (pos < len) {
            if ((data[pos] & 0xFF) != 0xFF) {
                return null;
            }
            while (pos < len && (data[pos] & 0xFF) == 0xFF) {
                pos++;
            }
            if (pos >= len) {
                return null;
            }
            int marker = data[pos++] & 0xFF;

            if (marker == 0x00) {
                return null;
            }

            if (marker == 0xD9) {
                out.write(0xFF);
                out.write(0xD9);
                sawEoi = true;
                if (pos < len) {
                    stripped++;
                }
                break;
            }

            if (marker == 0x01 || (marker >= 0xD0 && marker <= 0xD8)) {
                out.write(0xFF);
                out.write(marker);
                continue;
            }

            if (pos + 2 > len) {
                return null;
            }
            int segLen = ((data[pos] & 0xFF) << 8) | (data[pos + 1] & 0xFF);
            if (segLen < 2 || pos + segLen > len) {
                return null;
            }

            if (marker == 0xDA) {
                sawSos = true;
                out.write(0xFF);
                out.write(marker);
                out.write(data, pos, segLen);
                int scanStart = pos + segLen;
                int nextMarkerPos = findNextMarkerAfterScan(data, scanStart);
                if (nextMarkerPos < 0) {
                    return null;
                }
                out.write(data, scanStart, nextMarkerPos - scanStart);
                pos = nextMarkerPos;
                continue;
            }

            int payloadStart = pos + 2;
            int payloadLen = segLen - 2;
            boolean keep = shouldKeepJpegSegment(marker, data, payloadStart, payloadLen);

            int preservedOrientation = 1;
            if (marker == 0xE1 && !orientationEmitted
                    && startsWithAscii(data, payloadStart, payloadLen, "Exif\u0000\u0000")) {
                preservedOrientation = extractExifOrientation(data, payloadStart + 6, payloadLen - 6);
            }

            if (marker == 0xE1 && preservedOrientation >= 2 && preservedOrientation <= 8 && !orientationEmitted) {
                writeMinimalOrientationApp1(out, preservedOrientation);
                orientationEmitted = true;
                stripped++;
            } else if (marker == 0xE0 && keep
                    && (payloadLen > 14 || data[payloadStart + 12] != 0 || data[payloadStart + 13] != 0)) {
                out.write(0xFF);
                out.write(0xE0);
                out.write(0x00);
                out.write(16);
                out.write(data, payloadStart, 12);
                out.write(0x00);
                out.write(0x00);
                stripped++;
            } else if (keep) {
                out.write(0xFF);
                out.write(marker);
                out.write(data, pos, segLen);
            } else {
                stripped++;
            }
            pos += segLen;
        }

        if (!sawSos || !sawEoi) {
            return null;
        }
        return stripped > 0 ? out.toByteArray() : data;
    }

    private static boolean shouldKeepJpegSegment(int marker, byte[] data, int payloadStart, int payloadLen) {
        if (marker == 0xC4 || marker == 0xDB || marker == 0xDD
                || marker == 0xDC || marker == 0xDE || marker == 0xDF) {
            return true;
        }
        if (marker >= 0xC0 && marker <= 0xCF && marker != 0xC8) {
            return true;
        }
        if (marker == 0xE0) {
            return payloadLen >= 14 && startsWithAscii(data, payloadStart, payloadLen, "JFIF\u0000");
        }
        if (marker == 0xE2) {
            return startsWithAscii(data, payloadStart, payloadLen, "ICC_PROFILE\u0000");
        }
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
                    i = j + 1;
                    continue;
                }
                return i;
            }
            i++;
        }
        return -1;
    }

    private static boolean startsWithAscii(byte[] data, int offset, int len, String prefix) {
        byte[] p = prefix.getBytes(StandardCharsets.ISO_8859_1);
        if (len < p.length || offset < 0 || offset > data.length - p.length) return false;
        for (int i = 0; i < p.length; i++) {
            if (data[offset + i] != p[i]) return false;
        }
        return true;
    }

    private static int extractExifOrientation(byte[] data, int tiffStart, int tiffLen) {
        try {
            if (tiffStart < 0 || tiffLen < 14 || tiffStart > data.length - tiffLen) return 1;
            boolean littleEndian;
            if (data[tiffStart] == 'I' && data[tiffStart + 1] == 'I') {
                littleEndian = true;
            } else if (data[tiffStart] == 'M' && data[tiffStart + 1] == 'M') {
                littleEndian = false;
            } else {
                return 1;
            }
            if (readU16(data, tiffStart + 2, littleEndian) != 0x002A) return 1;
            long ifdOffset = readU32(data, tiffStart + 4, littleEndian) & 0xFFFFFFFFL;
            if (ifdOffset < 8L || ifdOffset > (long) tiffLen - 2L) return 1;
            int pos = tiffStart + (int) ifdOffset;
            int tiffEnd = tiffStart + tiffLen;
            int entryCount = readU16(data, pos, littleEndian);
            pos += 2;
            for (int i = 0; i < entryCount && pos <= tiffEnd - 12; i++, pos += 12) {
                int tag = readU16(data, pos, littleEndian);
                if (tag == 0x0112) {
                    int type = readU16(data, pos + 2, littleEndian);
                    if (type == 3) {
                        int val = readU16(data, pos + 8, littleEndian);
                        if (val >= 2 && val <= 8) return val;
                    }
                }
            }
            return 1;
        } catch (Throwable ignored) {
            return 1;
        }
    }

    private static void writeMinimalOrientationApp1(ByteArrayOutputStream out, int orientation) {
        byte[] app1 = new byte[]{
                (byte) 0xFF, (byte) 0xE1,
                0x00, 0x22,
                'E', 'x', 'i', 'f', 0x00, 0x00,
                'M', 'M', 0x00, 0x2A, 0x00, 0x00, 0x00, 0x08,
                0x00, 0x01,
                0x01, 0x12,
                0x00, 0x03,
                0x00, 0x00, 0x00, 0x01,
                0x00, (byte) (orientation & 0xFF), 0x00, 0x00,
                0x00, 0x00, 0x00, 0x00
        };
        out.write(app1, 0, app1.length);
    }

    private static int readU16(byte[] b, int off, boolean le) {
        if (le) {
            return (b[off] & 0xFF) | ((b[off + 1] & 0xFF) << 8);
        }
        return ((b[off] & 0xFF) << 8) | (b[off + 1] & 0xFF);
    }

    private static int readU32(byte[] b, int off, boolean le) {
        if (le) {
            return (b[off] & 0xFF)
                    | ((b[off + 1] & 0xFF) << 8)
                    | ((b[off + 2] & 0xFF) << 16)
                    | ((b[off + 3] & 0xFF) << 24);
        }
        return ((b[off] & 0xFF) << 24)
                | ((b[off + 1] & 0xFF) << 16)
                | ((b[off + 2] & 0xFF) << 8)
                | (b[off + 3] & 0xFF);
    }

    private static byte[] readFileBytes(File f, int maxBytes) throws IOException {
        long len = f.length();
        if (len <= 0 || len > maxBytes) return null;
        try (FileInputStream fis = new FileInputStream(f);
             ByteArrayOutputStream baos = new ByteArrayOutputStream((int) len)) {
            byte[] buf = new byte[8192];
            int n;
            int total = 0;
            while ((n = fis.read(buf)) != -1) {
                total += n;
                if (total > maxBytes) return null;
                baos.write(buf, 0, n);
            }
            return baos.toByteArray();
        }
    }
}
