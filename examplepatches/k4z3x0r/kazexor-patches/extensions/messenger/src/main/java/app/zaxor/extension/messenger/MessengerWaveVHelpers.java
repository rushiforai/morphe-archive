package app.zaxor.extension.messenger;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.net.ConnectivityManager;
import android.os.Build;
import android.os.PowerManager;
import android.os.SystemClock;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Toast;

import app.zaxor.aurora.AuroraPerformanceGovernor;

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
import java.util.Collections;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.regex.Pattern;

/**
 * Wave V runtime helpers for Messenger X0R:
 * <ul>
 *   <li>Mini Chat display-bounds rotation clamping & detach state safety</li>
 *   <li>Lossless pre-send JPEG GPS/EXIF/XMP/IPTC/COM metadata scrubber (preserving Orientation)</li>
 *   <li>Voice message playback speed persistence</li>
 *   <li>Metered cellular heavy media prefetch guard</li>
 *   <li>Compact quoted reply previews (reversible 2-line clamp)</li>
 *   <li>High-contrast WCAG AA chat timestamps (reversible)</li>
 *   <li>Double-back exit confirmation guard on MainActivity</li>
 *   <li>Adaptive thermal & battery scroll governor powered by AuroraPerformanceGovernor</li>
 * </ul>
 * 100% Non-Root, Android API 26+ compile-clean, zero hardcoded Redex identifiers.
 */
@SuppressWarnings("unused")
public final class MessengerWaveVHelpers {
    private static final long DOUBLE_BACK_WINDOW_MS = 2_000L;
    private static final long VOICE_PLAYBACK_ARM_WINDOW_MS = 30_000L;
    private static final int MAX_EXIF_SCRUB_BYTES = 32 * 1024 * 1024;
    private static final int MAX_SWEEP_NODES = 180;
    private static final Pattern TIMESTAMP_PATTERN = Pattern.compile(
            "^(?:\\d{1,2}:\\d{2}(?:\\s?[AaPp][Mm])?|(?:Mon|Tue|Wed|Thu|Fri|Sat|Sun|T2|T3|T4|T5|T6|T7|CN)\\s+\\d{1,2}:\\d{2})$"
    );

    private static volatile long lastMainBackPressMs;
    private static volatile float lastAppliedVoiceSpeed = 1.0f;
    private static volatile boolean voiceNotePlaybackArmed;
    private static volatile long voiceNotePlaybackArmedUntilMs;

    private static final class SavedQuoteStyle {
        final int maxLines;
        final TextUtils.TruncateAt ellipsize;

        SavedQuoteStyle(int maxLines, TextUtils.TruncateAt ellipsize) {
            this.maxLines = maxLines;
            this.ellipsize = ellipsize;
        }
    }

    private static final class SavedTimestampStyle {
        final int textColor;
        final float alpha;

        SavedTimestampStyle(int textColor, float alpha) {
            this.textColor = textColor;
            this.alpha = alpha;
        }
    }

    private static final Map<TextView, SavedQuoteStyle> SAVED_QUOTE_STYLES =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<TextView, SavedTimestampStyle> SAVED_TIMESTAMP_STYLES =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Activity, Float> SAVED_THERMAL_REFRESH =
            Collections.synchronizedMap(new WeakHashMap<>());

    private MessengerWaveVHelpers() {}

    public static void resetCaches() {
        lastMainBackPressMs = 0L;
        lastAppliedVoiceSpeed = MessengerSettings.getVoiceSpeedX100() / 100.0f;
        voiceNotePlaybackArmed = false;
        voiceNotePlaybackArmedUntilMs = 0L;
    }

    static void clearTestState() {
        lastMainBackPressMs = 0L;
        lastAppliedVoiceSpeed = 1.0f;
        voiceNotePlaybackArmed = false;
        voiceNotePlaybackArmedUntilMs = 0L;
        SAVED_QUOTE_STYLES.clear();
        SAVED_TIMESTAMP_STYLES.clear();
        SAVED_THERMAL_REFRESH.clear();
    }

    private static long nowElapsedMs() {
        try {
            long elapsed = SystemClock.elapsedRealtime();
            if (elapsed > 0L) return elapsed;
        } catch (Throwable ignored) {}
        return System.currentTimeMillis();
    }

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
        // Gravity.RIGHT / Gravity.END / FILL_HORIZONTAL: leave horizontal offset untouched.

        int vGrav = gravity & Gravity.VERTICAL_GRAVITY_MASK;
        int clampedY = y;
        if (vGrav == 0 || vGrav == Gravity.TOP) {
            int maxY = Math.max(0, displayH - Math.min(effH, visibleMin));
            clampedY = Math.max(0, Math.min(y, maxY));
        } else if (vGrav == Gravity.CENTER_VERTICAL) {
            int halfH = Math.max(0, displayH / 2);
            clampedY = Math.max(-halfH, Math.min(y, halfH));
        }
        // Gravity.BOTTOM / FILL_VERTICAL: leave vertical offset untouched.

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
            return jpegBytes; // Non-JPEG image bytes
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

    /**
     * Strict ITU-T T.81 JPEG allowlist metadata scrubber (aligned with PhotosExifScrubber):
     * preserves SOI, JFIF APP0 (stripping embedded thumbnails and zeroing Xthumb/Ythumb),
     * ICC_PROFILE (APP2), Adobe (APP14), coding tables/frame headers (SOF*, DHT, DQT, DRI, DNL, DHP, EXP),
     * progressive multi-scan SOS..EOI data, and sanitized 1-tag Orientation (0x0112, 2..8).
     * Strips APP1 EXIF/XMP, APP13 IPTC, COM, unknown APPn, and post-EOI trailers.
     * Returns {@code null} on structurally invalid JPEGs (never fails open on malformed EXIF).
     */
    static byte[] scrubJpegBytesLossless(byte[] data) {
        if (data == null || data.length < 4 || data.length > MAX_EXIF_SCRUB_BYTES) return null;
        if ((data[0] & 0xFF) != 0xFF || (data[1] & 0xFF) != 0xD8) {
            return null;
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream(data.length);
        out.write(0xFF);
        out.write(0xD8); // SOI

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

            // 0x00 is byte-stuffing only valid inside entropy-coded scans, never as a marker
            if (marker == 0x00) {
                return null;
            }

            // EOI
            if (marker == 0xD9) {
                out.write(0xFF);
                out.write(0xD9);
                sawEoi = true;
                if (pos < len) {
                    stripped++;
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
                return null;
            }
            int segLen = ((data[pos] & 0xFF) << 8) | (data[pos + 1] & 0xFF);
            if (segLen < 2 || pos + segLen > len) {
                return null;
            }

            // SOS: copy header + entropy scan up to next real marker so progressive multi-scan JPEGs
            // preserve subsequent DHT/DRI/SOS scans while still stripping post-SOS APPn/COM/trailers.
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
                // JFIF with embedded thumbnail: strip thumbnail bytes and zero Xthumb/Ythumb cleanly.
                out.write(0xFF);
                out.write(0xE0);
                out.write(0x00);
                out.write(16); // length = 2 + 14
                out.write(data, payloadStart, 12);
                out.write(0x00); // Xthumbnail = 0
                out.write(0x00); // Ythumbnail = 0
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
        // Essential JPEG coding tables and frame headers: SOF*, DHT, DQT, DRI, DNL, DHP, EXP
        if (marker == 0xC4 || marker == 0xDB || marker == 0xDD
                || marker == 0xDC || marker == 0xDE || marker == 0xDF) {
            return true;
        }
        if (marker >= 0xC0 && marker <= 0xCF && marker != 0xC8) {
            return true;
        }
        // APP0: strict JFIF\0 header only (reject JFXX / vendor APP0)
        if (marker == 0xE0) {
            return payloadLen >= 14 && startsWithAscii(data, payloadStart, payloadLen, "JFIF\u0000");
        }
        // APP2: ICC_PROFILE only
        if (marker == 0xE2) {
            return startsWithAscii(data, payloadStart, payloadLen, "ICC_PROFILE\u0000");
        }
        // APP14: Adobe color transform only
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
        if (len < p.length || offset < 0 || offset > data.length - p.length) return false;
        for (int i = 0; i < p.length; i++) {
            if (data[offset + i] != p[i]) return false;
        }
        return true;
    }

    /**
     * Reads EXIF IFD0 Orientation (tag 0x0112, value 2..8) with unsigned-long overflow-safe bounds checks
     * and TIFF magic 0x002A verification inside an isolated try/catch so malformed EXIF never causes
     * the outer JPEG scrubber to abort or fail open.
     */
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
                if (tag == 0x0112) { // Orientation tag
                    int type = readU16(data, pos + 2, littleEndian);
                    if (type == 3) { // TIFF SHORT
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
        // Minimal 32-byte Exif APP1 holding ONLY IFD0 tag 0x0112 (Orientation), zero GPS/camera/serial tags
        byte[] app1 = new byte[]{
                (byte) 0xFF, (byte) 0xE1,
                0x00, 0x22, // length = 34 bytes (2 length + 6 Exif\0\0 + 8 TIFF header + 2 count + 12 entry + 4 nextIFD)
                'E', 'x', 'i', 'f', 0x00, 0x00,
                'M', 'M', 0x00, 0x2A, 0x00, 0x00, 0x00, 0x08, // Big-endian TIFF, IFD0 at offset 8
                0x00, 0x01, // 1 IFD entry
                0x01, 0x12, // Tag: Orientation (0x0112)
                0x00, 0x03, // Type: SHORT
                0x00, 0x00, 0x00, 0x01, // Count: 1
                0x00, (byte) (orientation & 0xFF), 0x00, 0x00, // Value
                0x00, 0x00, 0x00, 0x00 // Next IFD offset = 0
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

    // ── 3. Voice Message Playback Speed Memory ──────────────────────────────

    /** Arms bounded voice-note playback context so PlaybackParameters only applies to voice messages. */
    public static void markVoiceNotePlaybackActive() {
        markVoiceNotePlaybackActiveAt(nowElapsedMs());
    }

    static void markVoiceNotePlaybackActiveAt(long nowMs) {
        voiceNotePlaybackArmed = true;
        voiceNotePlaybackArmedUntilMs = Math.max(0L, nowMs) + VOICE_PLAYBACK_ARM_WINDOW_MS;
    }

    /** Clears voice-note playback context on stop/release or non-voice video/Reels/Stories start. */
    public static void clearVoiceNotePlaybackActive() {
        voiceNotePlaybackArmed = false;
        voiceNotePlaybackArmedUntilMs = 0L;
    }

    public static boolean isVoiceNotePlaybackContextActive() {
        return isVoiceNotePlaybackContextActiveAt(nowElapsedMs());
    }

    static boolean isVoiceNotePlaybackContextActiveAt(long nowMs) {
        return voiceNotePlaybackArmed
                && voiceNotePlaybackArmedUntilMs > 0L
                && nowMs <= voiceNotePlaybackArmedUntilMs;
    }

    public static float clampVoiceSpeed(float speed) {
        if (Float.isNaN(speed) || Float.isInfinite(speed) || speed <= 0.0f) return 1.0f;
        return Math.max(0.5f, Math.min(2.5f, speed));
    }

    /**
     * Remembers non-default user speed selections (e.g. 1.25x, 1.5x, 2.0x) and reapplies the saved
     * speed strictly while an active voice-note playback context is armed; normal videos, Reels,
     * and Stories are never altered.
     */
    public static float resolvePlaybackSpeed(float requestedSpeed) {
        return resolvePlaybackSpeedAt(requestedSpeed, nowElapsedMs());
    }

    static float resolvePlaybackSpeedAt(float requestedSpeed, long nowMs) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.VOICE_SPEED_MEMORY)) {
            return requestedSpeed;
        }
        if (!isVoiceNotePlaybackContextActiveAt(nowMs)) {
            return requestedSpeed;
        }
        float clean = clampVoiceSpeed(requestedSpeed);
        if (Math.abs(clean - 1.0f) > 0.04f) {
            int pct = Math.round(clean * 100.0f);
            MessengerSettings.setVoiceSpeedX100(pct);
            lastAppliedVoiceSpeed = pct / 100.0f;
            return clean;
        }
        float saved = clampVoiceSpeed(MessengerSettings.getVoiceSpeedX100() / 100.0f);
        lastAppliedVoiceSpeed = saved;
        return saved;
    }

    public static void setRememberedVoiceSpeed(float speed) {
        float clean = clampVoiceSpeed(speed);
        int pct = Math.round(clean * 100.0f);
        MessengerSettings.setVoiceSpeedX100(pct);
        lastAppliedVoiceSpeed = pct / 100.0f;
    }

    public static float getRememberedVoiceSpeed() {
        return clampVoiceSpeed(MessengerSettings.getVoiceSpeedX100() / 100.0f);
    }

    // ── 4. Metered Cellular Media Preload Guard ─────────────────────────────

    public static boolean shouldThrottleMeteredPrefetch(Context ctx, boolean isUserInitiated) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.METERED_MEDIA_PRELOAD_GUARD)) {
            return false;
        }
        return shouldThrottleMeteredPrefetch(true, isActiveNetworkMetered(ctx), isUserInitiated);
    }

    public static boolean shouldThrottleMeteredPrefetch(
            boolean featureActive,
            boolean isMetered,
            boolean isUserInitiated
    ) {
        return featureActive && isMetered && !isUserInitiated;
    }

    public static boolean overridePrefetchAllowed(boolean stockAllowed) {
        if (!stockAllowed) return false;
        Context ctx = MessengerSettings.getAppContext();
        return !shouldThrottleMeteredPrefetch(ctx, false);
    }

    private static boolean isActiveNetworkMetered(Context ctx) {
        if (ctx == null) return false;
        try {
            ConnectivityManager cm = (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
            return cm != null && cm.isActiveNetworkMetered();
        } catch (Throwable ignored) {
            return false;
        }
    }

    // ── 5 & 6. Compact Quoted Reply Previews & High-Contrast Chat Timestamps ──

    public static void onActivityResumed(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (activity instanceof MessengerSettingsActivity
                || activity instanceof MessengerCameraActivity
                || activity instanceof MessengerGalleryActivity
                || activity instanceof MessengerLocalSearchActivity) {
            return;
        }
        applyThermalGovernor(activity);

        boolean compactQuotes = MessengerSettings.isActive(MessengerPatchFeature.COMPACT_REPLY_QUOTE_PREVIEW);
        boolean hiContrastTs = MessengerSettings.isActive(MessengerPatchFeature.HIGH_CONTRAST_CHAT_TIMESTAMPS);
        if (!compactQuotes && !hiContrastTs && SAVED_QUOTE_STYLES.isEmpty() && SAVED_TIMESTAMP_STYLES.isEmpty()) {
            return;
        }
        Window window = activity.getWindow();
        if (window == null) return;
        final View decor = window.getDecorView();
        if (decor == null) return;
        final boolean darkMode = (activity.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        decor.post(() -> {
            try {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                sweepChatDecorViews(decor, compactQuotes, hiContrastTs, darkMode, new int[]{0});
            } catch (Throwable ignored) {}
        });
    }

    public static void onActivityDestroyed(Activity activity) {
        if (activity == null) return;
        SAVED_THERMAL_REFRESH.remove(activity);
    }

    private static void sweepChatDecorViews(
            View node,
            boolean compactQuotes,
            boolean hiContrastTs,
            boolean darkMode,
            int[] visited
    ) {
        if (node == null || visited[0] >= MAX_SWEEP_NODES) return;
        visited[0]++;

        if (node instanceof TextView) {
            TextView tv = (TextView) node;
            String resName = safeResourceEntryName(tv);
            if (isReplyQuotePreview(resName, tv)) {
                if (compactQuotes) {
                    if (!SAVED_QUOTE_STYLES.containsKey(tv)) {
                        SAVED_QUOTE_STYLES.put(tv, new SavedQuoteStyle(tv.getMaxLines(), tv.getEllipsize()));
                    }
                    tv.setMaxLines(2);
                    tv.setEllipsize(TextUtils.TruncateAt.END);
                } else {
                    SavedQuoteStyle saved = SAVED_QUOTE_STYLES.remove(tv);
                    if (saved != null) {
                        tv.setMaxLines(saved.maxLines);
                        tv.setEllipsize(saved.ellipsize);
                    }
                }
            }
            if (isChatTimestampView(resName, tv)) {
                if (hiContrastTs) {
                    if (!SAVED_TIMESTAMP_STYLES.containsKey(tv)) {
                        SAVED_TIMESTAMP_STYLES.put(tv, new SavedTimestampStyle(tv.getCurrentTextColor(), tv.getAlpha()));
                    }
                    tv.setAlpha(1.0f);
                    tv.setTextColor(darkMode ? 0xFFE2E8F0 : 0xFF1E293B);
                } else {
                    SavedTimestampStyle saved = SAVED_TIMESTAMP_STYLES.remove(tv);
                    if (saved != null) {
                        tv.setTextColor(saved.textColor);
                        tv.setAlpha(saved.alpha);
                    }
                }
            }
        }

        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            int count = vg.getChildCount();
            for (int i = 0; i < count && visited[0] < MAX_SWEEP_NODES; i++) {
                sweepChatDecorViews(vg.getChildAt(i), compactQuotes, hiContrastTs, darkMode, visited);
            }
        }
    }

    private static String safeResourceEntryName(View view) {
        int id = view.getId();
        if (id == View.NO_ID || id <= 0) return "";
        try {
            return view.getResources().getResourceEntryName(id).toLowerCase(Locale.ROOT);
        } catch (Throwable ignored) {
            return "";
        }
    }

    static boolean isReplyQuoteResName(String resName) {
        if (resName == null || resName.isEmpty()) return false;
        return (resName.contains("reply") && (resName.contains("quote") || resName.contains("snippet") || resName.contains("preview")))
                || resName.contains("quoted_message");
    }

    private static boolean isReplyQuotePreview(String resName, TextView tv) {
        if (SAVED_QUOTE_STYLES.containsKey(tv)) return true;
        return isReplyQuoteResName(resName);
    }

    static boolean isTimestampCandidateText(String resName, CharSequence text) {
        if (resName != null && (resName.contains("timestamp") || resName.contains("time_divider")
                || resName.contains("date_divider") || resName.contains("message_time"))) {
            return true;
        }
        if (text == null) return false;
        String s = text.toString().trim();
        return s.length() >= 4 && s.length() <= 16 && TIMESTAMP_PATTERN.matcher(s).matches();
    }

    private static boolean isChatTimestampView(String resName, TextView tv) {
        if (SAVED_TIMESTAMP_STYLES.containsKey(tv)) return true;
        return isTimestampCandidateText(resName, tv.getText());
    }

    // ── 7. Double-Back Exit Confirmation Guard ──────────────────────────────

    public static boolean shouldInterceptMainBackPress(Activity activity) {
        if (activity == null) return false;
        boolean active = MessengerSettings.isActive(MessengerPatchFeature.DOUBLE_BACK_EXIT_GUARD);
        boolean isMain = activity.getClass().getName().endsWith(".MainActivity");
        boolean isRoot = activity.isTaskRoot();
        boolean intercept = shouldInterceptBackPressAt(active, isMain, isRoot, SystemClock.elapsedRealtime());
        if (intercept) {
            try {
                Toast.makeText(
                        activity,
                        MessengerI18n.t(
                                "Nhấn quay lại lần nữa để thoát Messenger",
                                "Press back again to exit Messenger"
                        ),
                        Toast.LENGTH_SHORT
                ).show();
            } catch (Throwable ignored) {}
        }
        return intercept;
    }

    static boolean shouldInterceptBackPressAt(
            boolean featureActive,
            boolean isMainActivity,
            boolean isTaskRoot,
            long nowElapsedMs
    ) {
        if (!featureActive || !isMainActivity || !isTaskRoot) {
            return false;
        }
        long prev = lastMainBackPressMs;
        if (prev > 0L && nowElapsedMs >= prev && (nowElapsedMs - prev) <= DOUBLE_BACK_WINDOW_MS) {
            lastMainBackPressMs = 0L;
            return false; // Second press within window: allow normal exit
        }
        lastMainBackPressMs = nowElapsedMs;
        return true;
    }

    // ── 8. Adaptive Thermal & Battery Scroll Governor ───────────────────────

    public static int evaluateThermalThrottleTier(boolean featureActive, boolean powerSave, int thermalStatus) {
        if (!featureActive) return 0;
        if (thermalStatus >= 3) return 2; // SEVERE+
        if (powerSave || thermalStatus >= 2) return 1; // MODERATE or Battery Saver
        return 0;
    }

    public static void applyThermalGovernor(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Window window = activity.getWindow();
        if (window == null) return;
        boolean active = MessengerSettings.isActive(MessengerPatchFeature.THERMAL_SCROLL_GOVERNOR);
        try {
            if (!active) {
                Float savedRate = SAVED_THERMAL_REFRESH.remove(activity);
                if (savedRate != null) {
                    WindowManager.LayoutParams lp = window.getAttributes();
                    if (lp != null) {
                        lp.preferredRefreshRate = savedRate;
                        window.setAttributes(lp);
                    }
                }
                return;
            }
            boolean powerSave = false;
            int thermal = 0;
            PowerManager pm = (PowerManager) activity.getSystemService(Context.POWER_SERVICE);
            if (pm != null) {
                powerSave = pm.isPowerSaveMode();
                if (Build.VERSION.SDK_INT >= 29) {
                    thermal = Api29ThermalReader.readThermalStatus(pm);
                }
            }
            // Also consult AuroraPerformanceGovernor for unified visual-budget tracking (non-destructive)
            AuroraPerformanceGovernor.adapt(
                    activity,
                    app.zaxor.aurora.AuroraConfig.load(activity)
            );
            int govTier = AuroraPerformanceGovernor.getLastResolvedTier();
            int tier = Math.max(evaluateThermalThrottleTier(true, powerSave, thermal), govTier);
            if (tier > 0) {
                WindowManager.LayoutParams lp = window.getAttributes();
                if (lp != null) {
                    if (!SAVED_THERMAL_REFRESH.containsKey(activity)) {
                        SAVED_THERMAL_REFRESH.put(activity, lp.preferredRefreshRate);
                    }
                    float targetHz = tier >= 2 ? 60.0f : 60.0f;
                    if (lp.preferredRefreshRate != targetHz) {
                        lp.preferredRefreshRate = targetHz;
                        window.setAttributes(lp);
                    }
                }
            } else {
                Float savedRate = SAVED_THERMAL_REFRESH.remove(activity);
                if (savedRate != null) {
                    WindowManager.LayoutParams lp = window.getAttributes();
                    if (lp != null) {
                        lp.preferredRefreshRate = savedRate;
                        window.setAttributes(lp);
                    }
                }
            }
        } catch (Throwable ignored) {}
    }

    private static final class Api29ThermalReader {
        static int readThermalStatus(PowerManager pm) {
            return pm.getCurrentThermalStatus();
        }
    }
}
