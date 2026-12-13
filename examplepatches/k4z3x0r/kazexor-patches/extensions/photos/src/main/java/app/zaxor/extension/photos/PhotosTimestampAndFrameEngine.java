/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosTimestampAndFrameEngine.java
// Java / Android API 26+ / Clean-room Batch EXIF Timestamp Fixer & Leica/AMOLED EXIF Camera Film Frame Studio

package app.zaxor.extension.photos;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Dual-purpose clean-room photo timeline &amp; presentation engine:
 * <ol>
 *   <li><b>Batch Timestamp Fixer:</b> Parses real capture timestamps from camera/messenger/screenshot
 *       filenames (IMG, PXL, VID, Screenshot, Samsung, WhatsApp, Zalo/FB epoch ms), injects a valid
 *       lossless ITU-T T.81 EXIF {@code DateTimeOriginal} (tag {@code 0x9003}) without re-encoding
 *       pixels, and sets accurate {@code MediaStore.DATE_TAKEN} so Google Photos sorts history properly.</li>
 *   <li><b>EXIF Film Frame Studio:</b> Renders minimalist Museum White, AMOLED Pure Black, or Warm
 *       Film borders displaying real camera hardware &amp; exposure optics decoded by
 *       {@link PhotosExifScrubber#extractCameraMetadata(byte[])} with GPS automatically stripped.</li>
 * </ol>
 */
@SuppressWarnings("unused")
public final class PhotosTimestampAndFrameEngine {

    public static final int STYLE_MUSEUM_WHITE = 0;
    public static final int STYLE_AMOLED_BLACK = 1;
    public static final int STYLE_WARM_FILM = 2;
    private static final int MAX_FRAME_SIDE_PX = 2400;
    private static final long MISMATCH_THRESHOLD_MS = 24L * 60L * 60L * 1000L; // > 24 hours

    // Matches YYYYMMDD[_-]HHMMSS[mmm] (IMG_20250814_193022, PXL_20250814_193022456, 20250814_193022)
    private static final Pattern PAT_COMPACT_YMD_HMS = Pattern.compile(
            "(?<!\\d)(20\\d{2})(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])[_\\-T]([01]\\d|2[0-3])([0-5]\\d)([0-5]\\d)(?:\\d{1,3})?(?!\\d)");
    // Matches YYYY-MM-DD[-_ ]HH-MM-SS (Screenshot_2025-08-14-19-30-22-123, Telegram photo_2025-08-14_19-30-22)
    private static final Pattern PAT_DASHED_YMD_HMS = Pattern.compile(
            "(?<!\\d)(20\\d{2})-(0[1-9]|1[0-2])-(0[1-9]|[12]\\d|3[01])[_\\- ]([01]\\d|2[0-3])[-_]([0-5]\\d)[-_]([0-5]\\d)(?!\\d)");
    // Matches Signal / hybrid YYYY-MM-DD[-_]HHMMSS (signal-2025-08-14-193022, IMG_2025-08-14_193022)
    private static final Pattern PAT_HYBRID_YMD_HMS = Pattern.compile(
            "(?<!\\d)(20\\d{2})-(0[1-9]|1[0-2])-(0[1-9]|[12]\\d|3[01])[_\\- ]([01]\\d|2[0-3])([0-5]\\d)([0-5]\\d)(?!\\d)");
    // Matches date-only WhatsApp / archive naming (IMG-20250814-WA0001)
    private static final Pattern PAT_DATE_ONLY = Pattern.compile(
            "(?<!\\d)(20\\d{2})[-_]?(0[1-9]|1[0-2])[-_]?(0[1-9]|[12]\\d|3[01])(?!\\d)");
    // Matches 13-digit Unix epoch ms (zalo_1723638622000.jpg, FB_IMG_1723638622000.jpg, mmexport1723638622000.jpg)
    private static final Pattern PAT_EPOCH_MS = Pattern.compile("(?<!\\d)(1\\d{12}|2\\d{12}|3\\d{12})(?!\\d)");
    // Matches 10-digit Unix epoch seconds in messenger exports (mmexport1723638622, wx_camera_1723638622, zalo_1723638622)
    private static final Pattern PAT_EPOCH_SEC_MESSENGER = Pattern.compile(
            "(?i)(?:mmexport|wx_camera_|zalo[_-]?|fb_img[_-]?|wechat[_-]?)(1\\d{9}|2\\d{9})(?!\\d)");

    public static final class ParsedTimestamp {
        public final int year;
        public final int month;
        public final int day;
        public final int hour;
        public final int minute;
        public final int second;
        public final long epochMillisUtc;
        public final String exifDateTime;

        public ParsedTimestamp(int year, int month, int day, int hour, int minute, int second, long epochMillisUtc) {
            this.year = year;
            this.month = month;
            this.day = day;
            this.hour = hour;
            this.minute = minute;
            this.second = second;
            this.epochMillisUtc = epochMillisUtc;
            this.exifDateTime = String.format(Locale.US, "%04d:%02d:%02d %02d:%02d:%02d",
                    year, month, day, hour, minute, second);
        }
    }

    public static final class TimestampMismatchItem {
        public final long id;
        public final Uri uri;
        public final String displayName;
        public final long currentDateTakenMs;
        public final ParsedTimestamp parsed;

        public TimestampMismatchItem(long id, Uri uri, String displayName, long currentDateTakenMs, ParsedTimestamp parsed) {
            this.id = id;
            this.uri = uri;
            this.displayName = displayName != null ? displayName : "";
            this.currentDateTakenMs = currentDateTakenMs;
            this.parsed = parsed;
        }
    }

    private PhotosTimestampAndFrameEngine() {
    }

    /**
     * Classifies which of the 8 supported filename date patterns matched {@code displayName}.
     */
    public static String detectFilenameDatePattern(String displayName) {
        if (displayName == null || displayName.trim().isEmpty()) return "NONE";
        String name = displayName.trim();
        String lower = name.toLowerCase(Locale.ROOT);
        if (PAT_COMPACT_YMD_HMS.matcher(name).find()) return "CAMERA_COMPACT";
        if (PAT_DASHED_YMD_HMS.matcher(name).find()) {
            if (lower.startsWith("photo_") || lower.contains("telegram")) return "TELEGRAM";
            if (lower.startsWith("signal")) return "SIGNAL";
            return "SCREENSHOT_DASHED";
        }
        if (PAT_HYBRID_YMD_HMS.matcher(name).find()) {
            return lower.startsWith("signal") ? "SIGNAL" : "HYBRID_DASHED";
        }
        if (PAT_EPOCH_MS.matcher(name).find()) {
            if (lower.contains("mmexport") || lower.contains("wx_camera")) return "WECHAT_EPOCH";
            if (lower.contains("fb_img")) return "FACEBOOK_EPOCH";
            return "ZALO_OR_EPOCH_MS";
        }
        if (PAT_EPOCH_SEC_MESSENGER.matcher(name).find()) return "MESSENGER_EPOCH_SEC";
        if (PAT_DATE_ONLY.matcher(name).find()) {
            return lower.contains("-wa") ? "WHATSAPP_WA" : "DATE_ONLY";
        }
        return "NONE";
    }

    /**
     * Deterministically extracts a validated calendar timestamp from a media filename across 8
     * real-world patterns (Camera PXL/IMG, Screenshot, WhatsApp WA, Zalo/FB/WeChat epoch ms &amp; s,
     * Telegram, Signal), or null if no valid date between 2000-01-01 and 2099-12-31 is encoded.
     */
    public static ParsedTimestamp parseTimestampFromFilename(String displayName) {
        if (displayName == null || displayName.trim().isEmpty()) return null;
        String name = displayName.trim();

        Matcher m = PAT_COMPACT_YMD_HMS.matcher(name);
        if (m.find()) {
            return buildValidated(
                    parseInt(m.group(1)), parseInt(m.group(2)), parseInt(m.group(3)),
                    parseInt(m.group(4)), parseInt(m.group(5)), parseInt(m.group(6))
            );
        }
        m = PAT_DASHED_YMD_HMS.matcher(name);
        if (m.find()) {
            return buildValidated(
                    parseInt(m.group(1)), parseInt(m.group(2)), parseInt(m.group(3)),
                    parseInt(m.group(4)), parseInt(m.group(5)), parseInt(m.group(6))
            );
        }
        m = PAT_HYBRID_YMD_HMS.matcher(name);
        if (m.find()) {
            return buildValidated(
                    parseInt(m.group(1)), parseInt(m.group(2)), parseInt(m.group(3)),
                    parseInt(m.group(4)), parseInt(m.group(5)), parseInt(m.group(6))
            );
        }
        m = PAT_EPOCH_MS.matcher(name);
        if (m.find()) {
            ParsedTimestamp ts = buildFromEpochMillis(m.group(1));
            if (ts != null) return ts;
        }
        m = PAT_EPOCH_SEC_MESSENGER.matcher(name);
        if (m.find()) {
            try {
                long sec = Long.parseLong(m.group(1));
                ParsedTimestamp ts = buildFromEpochMillis(Long.toString(sec * 1000L));
                if (ts != null) return ts;
            } catch (NumberFormatException ignored) {
            }
        }
        m = PAT_DATE_ONLY.matcher(name);
        if (m.find()) {
            return buildValidated(
                    parseInt(m.group(1)), parseInt(m.group(2)), parseInt(m.group(3)),
                    12, 0, 0
            );
        }
        return null;
    }

    private static ParsedTimestamp buildFromEpochMillis(String rawMs) {
        try {
            long ms = Long.parseLong(rawMs);
            if (ms >= 978307200000L && ms <= 4102444799000L) {
                Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
                cal.setTimeInMillis(ms);
                return new ParsedTimestamp(
                        cal.get(Calendar.YEAR),
                        cal.get(Calendar.MONTH) + 1,
                        cal.get(Calendar.DAY_OF_MONTH),
                        cal.get(Calendar.HOUR_OF_DAY),
                        cal.get(Calendar.MINUTE),
                        cal.get(Calendar.SECOND),
                        ms
                );
            }
        } catch (NumberFormatException ignored) {
        }
        return null;
    }

    private static ParsedTimestamp buildValidated(int y, int mo, int d, int h, int mi, int s) {
        if (y < 2000 || y > 2099 || mo < 1 || mo > 12 || d < 1 || d > 31
                || h < 0 || h > 23 || mi < 0 || mi > 59 || s < 0 || s > 59) {
            return null;
        }
        try {
            Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
            cal.setLenient(false);
            cal.clear();
            cal.set(y, mo - 1, d, h, mi, s);
            long ms = cal.getTimeInMillis();
            return new ParsedTimestamp(y, mo, d, h, mi, s, ms);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int parseInt(String s) {
        try {
            return Integer.parseInt(s);
        } catch (Throwable ignored) {
            return -1;
        }
    }

    /**
     * Losslessly injects a clean minimal ITU-T T.81 APP1 Exif header carrying {@code DateTime}
     * ({@code 0x0132}), {@code DateTimeOriginal} ({@code 0x9003}), and {@code DateTimeDigitized}
     * ({@code 0x9004}) without re-encoding a single JPEG pixel. Strips stale APP1 Exif if present.
     */
    public static byte[] injectExifDateTimeOriginal(byte[] jpegBytes, String exifDateTime) {
        if (jpegBytes == null || jpegBytes.length < 4 || exifDateTime == null
                || !exifDateTime.matches("\\d{4}:\\d{2}:\\d{2} \\d{2}:\\d{2}:\\d{2}")) {
            return null;
        }
        if ((jpegBytes[0] & 0xFF) != 0xFF || (jpegBytes[1] & 0xFF) != 0xD8) {
            return null;
        }
        byte[] app1Payload = buildMinimalDateTimeExifPayload(exifDateTime);

        ByteArrayOutputStream out = new ByteArrayOutputStream(jpegBytes.length + app1Payload.length + 16);
        out.write(0xFF);
        out.write(0xD8);

        // Insert APP1 Exif immediately after SOI (or after APP0 if present)
        int pos = 2;
        int len = jpegBytes.length;
        boolean inserted = false;
        while (pos < len) {
            if ((jpegBytes[pos] & 0xFF) != 0xFF) {
                return null;
            }
            int markerStart = pos;
            while (pos < len && (jpegBytes[pos] & 0xFF) == 0xFF) pos++;
            if (pos >= len) return null;
            int marker = jpegBytes[pos++] & 0xFF;
            if (marker == 0x00) return null;

            if (marker == 0xDA) {
                if (!inserted) {
                    writeSegment(out, 0xE1, app1Payload);
                    inserted = true;
                }
                // Copy SOS and remainder verbatim (pixel-identical)
                out.write(jpegBytes, markerStart, len - markerStart);
                return out.toByteArray();
            }
            if (marker == 0xD9) {
                if (!inserted) {
                    writeSegment(out, 0xE1, app1Payload);
                    inserted = true;
                }
                out.write(0xFF);
                out.write(0xD9);
                return out.toByteArray();
            }
            if (marker == 0x01 || (marker >= 0xD0 && marker <= 0xD8)) {
                out.write(0xFF);
                out.write(marker);
                continue;
            }
            if (pos + 2 > len) return null;
            int segLen = ((jpegBytes[pos] & 0xFF) << 8) | (jpegBytes[pos + 1] & 0xFF);
            if (segLen < 2 || pos + segLen > len) return null;

            if (marker == 0xE0) {
                out.write(0xFF);
                out.write(marker);
                out.write(jpegBytes, pos, segLen);
                if (!inserted) {
                    writeSegment(out, 0xE1, app1Payload);
                    inserted = true;
                }
            } else if (marker == 0xE1 && segLen >= 8
                    && jpegBytes[pos + 2] == 'E' && jpegBytes[pos + 3] == 'x'
                    && jpegBytes[pos + 4] == 'i' && jpegBytes[pos + 5] == 'f'
                    && jpegBytes[pos + 6] == 0 && jpegBytes[pos + 7] == 0) {
                // Replace existing Exif APP1 cleanly with our timestamped APP1
                if (!inserted) {
                    writeSegment(out, 0xE1, app1Payload);
                    inserted = true;
                }
            } else {
                if (!inserted) {
                    writeSegment(out, 0xE1, app1Payload);
                    inserted = true;
                }
                out.write(0xFF);
                out.write(marker);
                out.write(jpegBytes, pos, segLen);
            }
            pos += segLen;
        }
        return null;
    }

    private static byte[] buildMinimalDateTimeExifPayload(String dt) {
        // Little-endian TIFF layout:
        // 0..7:   TIFF header ("II", 0x002A, ifd0Off=8)
        // 8..37:  IFD0: count=2 (2B) + 2*12B (24B) + nextIfd=0 (4B) => ends at 38
        // 38..67: ExifIFD: count=2 (2B) + 2*12B (24B) + nextIfd=0 (4B) => ends at 68
        // 68..87: ASCII "YYYY:MM:DD HH:MM:SS\0" (20B)
        byte[] tiff = new byte[88];
        tiff[0] = 'I';
        tiff[1] = 'I';
        putU16LE(tiff, 2, 0x002A);
        putU32LE(tiff, 4, 8);

        // IFD0
        putU16LE(tiff, 8, 2);
        putIfdLE(tiff, 10, 0x0132, 2, 20, 68);  // DateTime
        putIfdLE(tiff, 22, 0x8769, 4, 1, 38);   // ExifIFD pointer
        putU32LE(tiff, 34, 0);

        // ExifIFD
        putU16LE(tiff, 38, 2);
        putIfdLE(tiff, 40, 0x9003, 2, 20, 68);  // DateTimeOriginal
        putIfdLE(tiff, 52, 0x9004, 2, 20, 68);  // DateTimeDigitized
        putU32LE(tiff, 64, 0);

        byte[] dtBytes = (dt + "\0").getBytes(StandardCharsets.ISO_8859_1);
        System.arraycopy(dtBytes, 0, tiff, 68, Math.min(20, dtBytes.length));

        byte[] payload = new byte[6 + tiff.length];
        payload[0] = 'E';
        payload[1] = 'x';
        payload[2] = 'i';
        payload[3] = 'f';
        payload[4] = 0;
        payload[5] = 0;
        System.arraycopy(tiff, 0, payload, 6, tiff.length);
        return payload;
    }

    private static void writeSegment(ByteArrayOutputStream out, int marker, byte[] payload) {
        int segLen = payload.length + 2;
        out.write(0xFF);
        out.write(marker);
        out.write((segLen >> 8) & 0xFF);
        out.write(segLen & 0xFF);
        out.write(payload, 0, payload.length);
    }

    private static void putU16LE(byte[] b, int off, int v) {
        b[off] = (byte) (v & 0xFF);
        b[off + 1] = (byte) ((v >>> 8) & 0xFF);
    }

    private static void putU32LE(byte[] b, int off, int v) {
        b[off] = (byte) (v & 0xFF);
        b[off + 1] = (byte) ((v >>> 8) & 0xFF);
        b[off + 2] = (byte) ((v >>> 16) & 0xFF);
        b[off + 3] = (byte) ((v >>> 24) & 0xFF);
    }

    private static void putIfdLE(byte[] b, int off, int tag, int type, int count, int valOrOff) {
        putU16LE(b, off, tag);
        putU16LE(b, off + 2, type);
        putU32LE(b, off + 4, count);
        putU32LE(b, off + 8, valOrOff);
    }

    /**
     * Scans MediaStore JPEGs whose filename encodes a valid capture timestamp differing by
     * {@code > 24 hours} from their stored {@code MediaStore.DATE_TAKEN} / {@code DATE_MODIFIED}.
     */
    public static List<TimestampMismatchItem> scanMismatchedGalleryTimestamps(Context ctx) {
        if (ctx == null) return Collections.emptyList();
        ContentResolver cr = ctx.getContentResolver();
        if (cr == null) return Collections.emptyList();
        List<TimestampMismatchItem> out = new ArrayList<>();
        String[] proj = {
                MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DISPLAY_NAME,
                MediaStore.Images.Media.DATE_TAKEN,
                MediaStore.Images.Media.DATE_MODIFIED
        };
        try (Cursor c = cr.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                proj,
                MediaStore.Images.Media.MIME_TYPE + "=?",
                new String[]{"image/jpeg"},
                MediaStore.Images.Media.DATE_MODIFIED + " DESC"
        )) {
            if (c != null) {
                int idCol = c.getColumnIndex(MediaStore.Images.Media._ID);
                int nameCol = c.getColumnIndex(MediaStore.Images.Media.DISPLAY_NAME);
                int takenCol = c.getColumnIndex(MediaStore.Images.Media.DATE_TAKEN);
                int modCol = c.getColumnIndex(MediaStore.Images.Media.DATE_MODIFIED);
                int scanned = 0;
                while (c.moveToNext() && scanned < 8000 && out.size() < 200) {
                    if (idCol < 0 || nameCol < 0) break;
                    scanned++;
                    String name = c.getString(nameCol);
                    ParsedTimestamp parsed = parseTimestampFromFilename(name);
                    if (parsed == null) continue;
                    long takenMs = takenCol >= 0 ? c.getLong(takenCol) : 0L;
                    long modMs = modCol >= 0 ? c.getLong(modCol) * 1000L : 0L;
                    long curMs = takenMs > 0L ? takenMs : modMs;
                    if (Math.abs(curMs - parsed.epochMillisUtc) > MISMATCH_THRESHOLD_MS) {
                        long id = c.getLong(idCol);
                        Uri uri = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id);
                        out.add(new TimestampMismatchItem(id, uri, name, curMs, parsed));
                    }
                }
            }
        } catch (Throwable e) {
            PhotosLogger.warn("Timestamp mismatch scan failed", e);
        }
        PhotosHooks.recordHit("timestamp_mismatch_scan");
        return out;
    }

    /**
     * Renders a minimalist Leica / AMOLED / Warm Film EXIF Camera Metadata Frame around {@code src}.
     */
    public static Bitmap renderExifFilmFrame(
            Bitmap src,
            PhotosExifScrubber.CameraMetadata meta,
            int style
    ) {
        if (src == null || src.getWidth() <= 0 || src.getHeight() <= 0) return null;

        int srcW = src.getWidth();
        int srcH = src.getHeight();
        float scale = 1.0f;
        int maxDim = Math.max(srcW, srcH);
        if (maxDim > MAX_FRAME_SIDE_PX) {
            scale = (float) MAX_FRAME_SIDE_PX / (float) maxDim;
        }
        int drawW = Math.max(64, Math.round(srcW * scale));
        int drawH = Math.max(64, Math.round(srcH * scale));

        int pad = Math.max(24, Math.round(Math.min(drawW, drawH) * 0.045f));
        int footerH = Math.max(88, Math.round(Math.min(drawW, drawH) * 0.14f));
        int outW = drawW + pad * 2;
        int outH = drawH + pad + footerH;

        int bgColor;
        int primaryText;
        int secondaryText;
        int accentColor;
        if (style == STYLE_AMOLED_BLACK) {
            bgColor = 0xFF000000;
            primaryText = 0xFFF8FAFC;
            secondaryText = 0xFF94A3B8;
            accentColor = 0xFF38BDF8;
        } else if (style == STYLE_WARM_FILM) {
            bgColor = 0xFFF7F2E8;
            primaryText = 0xFF1F1D1A;
            secondaryText = 0xFF6B655B;
            accentColor = 0xFFC2410C;
        } else {
            bgColor = 0xFFFFFFFF;
            primaryText = 0xFF0F172A;
            secondaryText = 0xFF64748B;
            accentColor = 0xFFDC2626;
        }

        Bitmap out = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        canvas.drawColor(bgColor);

        Paint imgPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        Rect dstRect = new Rect(pad, pad, pad + drawW, pad + drawH);
        canvas.drawBitmap(src, null, dstRect, imgPaint);

        // Hairline border around photograph
        Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(Math.max(1f, drawW * 0.0012f));
        borderPaint.setColor(style == STYLE_AMOLED_BLACK ? 0x33FFFFFF : 0x1F000000);
        canvas.drawRect(dstRect, borderPaint);

        String cameraText = (meta != null && !meta.cameraLabel().isEmpty())
                ? meta.cameraLabel()
                : "PHOTOS Aurora CAMERA";
        String opticsText = (meta != null && !meta.formatExposureSummary().isEmpty())
                ? meta.formatExposureSummary()
                : (srcW + "×" + srcH);
        String dateText = (meta != null && !meta.dateTimeOriginal.isEmpty())
                ? meta.dateTimeOriginal
                : "";

        float baseText = Math.max(16f, footerH * 0.24f);
        float subText = Math.max(12f, footerH * 0.165f);
        float centerY = pad + drawH + (footerH * 0.5f);

        // Left side: red/accent camera badge dot + Camera model
        Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        dotPaint.setColor(accentColor);
        float dotR = Math.max(4f, baseText * 0.22f);
        canvas.drawCircle(pad + dotR, centerY - (dateText.isEmpty() ? 0f : subText * 0.45f), dotR, dotPaint);

        Paint titlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        titlePaint.setColor(primaryText);
        titlePaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        titlePaint.setTextSize(baseText);
        canvas.drawText(cameraText, pad + dotR * 3.2f, centerY + baseText * 0.15f - (dateText.isEmpty() ? 0f : subText * 0.4f), titlePaint);

        if (!dateText.isEmpty()) {
            Paint datePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            datePaint.setColor(secondaryText);
            datePaint.setTypeface(Typeface.MONOSPACE);
            datePaint.setTextSize(subText * 0.92f);
            canvas.drawText(dateText, pad + dotR * 3.2f, centerY + baseText * 0.15f + subText * 0.95f, datePaint);
        }

        // Right side: optics telemetry
        Paint rightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        rightPaint.setColor(primaryText);
        rightPaint.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        rightPaint.setTextSize(subText);
        rightPaint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText(opticsText, outW - pad, centerY + subText * 0.35f, rightPaint);

        PhotosHooks.recordHit("exif_film_frame_rendered");
        return out;
    }

    public static void openStudioMenu(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        String[] actions = {
                PhotosI18n.t("1. Auto-Recover EXIF Dates From Filenames (8 Patterns)",
                        "1. Tự khôi phục ngày EXIF từ tên tệp (8 định dạng: Zalo/WA/FB/Tele/Signal)"),
                PhotosI18n.t("2. EXIF Camera Film Frame (Leica / AMOLED / Warm)",
                        "2. Đóng khung thông số máy ảnh (Leica / AMOLED / Phim)")
        };
        PhotosAuroraModal.showActions(activity,
                PhotosI18n.t("Date Fixer & EXIF Frame", "Sửa ngày chụp & Khung ảnh EXIF"),
                PhotosI18n.t("Lossless timestamp repair & camera border studio", "Sửa lệch ngày chụp & tạo khung máy ảnh chuyên nghiệp"),
                actions, which -> {
                    if (which == 0) {
                        runTimestampMismatchScanAsync(activity);
                    } else if (activity instanceof PhotosSettingsActivity) {
                        ((PhotosSettingsActivity) activity).launchSafPickExifFramePhoto();
                    }
                });
    }

    private static void runTimestampMismatchScanAsync(Activity activity) {
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        Toast.makeText(activity,
                PhotosI18n.t("Scanning gallery for mismatched filename dates…",
                        "Đang quét ảnh bị lệch ngày chụp so với tên tệp…"),
                Toast.LENGTH_SHORT).show();
        Thread worker = new Thread(() -> {
            List<TimestampMismatchItem> found = scanMismatchedGalleryTimestamps(appCtx);
            activity.runOnUiThread(() -> showTimestampMismatchDialog(activity, found));
        }, "PhotosX0R-TimestampScan");
        worker.setDaemon(true);
        worker.start();
    }

    private static void showTimestampMismatchDialog(Activity activity, List<TimestampMismatchItem> items) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (items.isEmpty()) {
            PhotosAuroraModal.showMessage(activity,
                    PhotosI18n.t("Timeline Timestamps Clean", "Ngày chụp dòng thời gian chuẩn"),
                    PhotosI18n.t("0 timestamp mismatches detected", "Không phát hiện ảnh bị lệch ngày chụp"),
                    PhotosI18n.t("No JPEG photos with mismatched filename dates (>24h drift) were found.",
                            "Không phát hiện ảnh JPEG nào bị lệch ngày chụp quá 24 giờ so với tên tệp."),
                    false, PhotosI18n.t("Close", "Đóng"), null, null, null, null, null);
            return;
        }
        int limit = Math.min(items.size(), 40);
        String[] labels = new String[limit];
        boolean[] checked = new boolean[limit];
        for (int i = 0; i < limit; i++) {
            TimestampMismatchItem it = items.get(i);
            labels[i] = it.displayName + " \u2192 " + it.parsed.exifDateTime;
            checked[i] = true;
        }
        PhotosAuroraModal.showMultiChoice(activity,
                PhotosI18n.t("Found " + items.size() + " Timestamp Mismatches",
                        "Phát hiện " + items.size() + " ảnh bị lệch ngày chụp"),
                PhotosI18n.t("Toggle items to export lossless EXIF-fixed copies", "Chọn ảnh cần xuất bản đã sửa chuẩn ngày EXIF"),
                labels, checked, PhotosI18n.t("Export Fixed", "Xuất bản sửa"), result -> {
                    List<TimestampMismatchItem> selected = new ArrayList<>();
                    for (int i = 0; i < limit; i++) {
                        if (result[i]) selected.add(items.get(i));
                    }
                    exportFixedTimestampBatchAsync(activity, selected);
                });
    }

    private static void exportFixedTimestampBatchAsync(Activity activity, List<TimestampMismatchItem> selected) {
        if (selected.isEmpty()) return;
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        Toast.makeText(activity,
                PhotosI18n.t("Fixing EXIF timestamps losslessly…", "Đang ghi lại ngày EXIF không suy hao…"),
                Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            int ok = 0;
            ContentResolver cr = appCtx.getContentResolver();
            for (TimestampMismatchItem it : selected) {
                try (InputStream in = cr.openInputStream(it.uri);
                     ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
                    if (in == null) continue;
                    byte[] buf = new byte[16384];
                    int n;
                    int total = 0;
                    boolean tooBig = false;
                    while ((n = in.read(buf)) != -1) {
                        total += n;
                        if (total > PhotosExifScrubber.MAX_JPEG_BYTES) {
                            tooBig = true;
                            break;
                        }
                        bos.write(buf, 0, n);
                    }
                    if (tooBig) continue;
                    byte[] fixed = injectExifDateTimeOriginal(bos.toByteArray(), it.parsed.exifDateTime);
                    if (fixed != null && saveTimestampedJpeg(appCtx, fixed, "Fixed_" + it.displayName, it.parsed.epochMillisUtc)) {
                        ok++;
                    }
                } catch (Throwable ignored) {
                }
            }
            final int fixedCount = ok;
            PhotosHooks.recordHit("timestamp_batch_fixed");
            activity.runOnUiThread(() -> {
                if (!activity.isFinishing() && !activity.isDestroyed()) {
                    Toast.makeText(activity,
                            PhotosI18n.t("Exported " + fixedCount + " photos with restored dates to Pictures/PhotosX0R",
                                    "Đã xuất " + fixedCount + " ảnh chuẩn ngày chụp vào Pictures/PhotosX0R"),
                            Toast.LENGTH_LONG).show();
                }
            });
        }, "PhotosX0R-TimestampFix").start();
    }

    public static void generateExifFrameFromUri(Activity activity, Uri uri, int style) {
        if (activity == null || uri == null || activity.isFinishing() || activity.isDestroyed()) return;
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        Toast.makeText(activity,
                PhotosI18n.t("Rendering EXIF Film Frame…", "Đang dựng khung thông số máy ảnh EXIF…"),
                Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            Bitmap src = null;
            Bitmap framed = null;
            try {
                byte[] rawBytes;
                try (InputStream in = appCtx.getContentResolver().openInputStream(uri);
                     ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
                    if (in == null) return;
                    byte[] buf = new byte[16384];
                    int n;
                    int total = 0;
                    while ((n = in.read(buf)) != -1) {
                        total += n;
                        if (total > PhotosExifScrubber.MAX_JPEG_BYTES) return;
                        bos.write(buf, 0, n);
                    }
                    rawBytes = bos.toByteArray();
                }
                PhotosExifScrubber.CameraMetadata meta = PhotosExifScrubber.extractCameraMetadata(rawBytes);
                src = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.length);
                if (src == null) return;
                framed = renderExifFilmFrame(src, meta, style);
                if (framed == null) return;
                ByteArrayOutputStream jpegOut = new ByteArrayOutputStream();
                framed.compress(Bitmap.CompressFormat.JPEG, 95, jpegOut);
                String outName = "PhotosX0R_Frame_" + System.currentTimeMillis() + ".jpg";
                Uri saved = PhotosMotionPhotoEngine.saveToPublicMediaStore(
                        appCtx, jpegOut.toByteArray(), "image/jpeg", outName, false);
                activity.runOnUiThread(() -> {
                    if (!activity.isFinishing() && !activity.isDestroyed()) {
                        Toast.makeText(activity,
                                saved != null
                                        ? PhotosI18n.t("EXIF Frame saved (GPS stripped): " + outName,
                                                "Đã lưu khung EXIF (đã xóa GPS): " + outName)
                                        : PhotosI18n.t("Failed to save frame", "Lưu khung ảnh thất bại"),
                                Toast.LENGTH_LONG).show();
                    }
                });
            } catch (Throwable e) {
                PhotosLogger.warn("EXIF frame render failed", e);
            } finally {
                if (framed != null) framed.recycle();
                if (src != null) src.recycle();
            }
        }, "PhotosX0R-ExifFrame").start();
    }

    private static boolean saveTimestampedJpeg(Context ctx, byte[] jpeg, String name, long epochMs) {
        if (Build.VERSION.SDK_INT >= 29) {
            return Api29TimestampWriter.write(ctx, jpeg, name, epochMs);
        }
        return PhotosMotionPhotoEngine.saveToPublicMediaStore(ctx, jpeg, "image/jpeg", name, false) != null;
    }

    private static final class Api29TimestampWriter {
        static boolean write(Context ctx, byte[] jpeg, String name, long epochMs) {
            ContentResolver cr = ctx.getContentResolver();
            if (cr == null) return false;
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.Images.Media.DISPLAY_NAME, name);
            cv.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
            cv.put(MediaStore.Images.Media.DATE_TAKEN, epochMs);
            cv.put(MediaStore.Images.Media.DATE_MODIFIED, epochMs / 1000L);
            cv.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/PhotosX0R");
            cv.put(MediaStore.MediaColumns.IS_PENDING, 1);
            Uri uri = null;
            try {
                uri = cr.insert(MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY), cv);
                if (uri == null) return false;
                try (OutputStream os = cr.openOutputStream(uri)) {
                    if (os == null) return false;
                    os.write(jpeg);
                }
                ContentValues done = new ContentValues();
                done.put(MediaStore.MediaColumns.IS_PENDING, 0);
                done.put(MediaStore.Images.Media.DATE_TAKEN, epochMs);
                cr.update(uri, done, null, null);
                return true;
            } catch (Throwable ignored) {
                if (uri != null) {
                    try {
                        cr.delete(uri, null, null);
                    } catch (Throwable ignore2) {
                    }
                }
                return false;
            }
        }
    }
}
