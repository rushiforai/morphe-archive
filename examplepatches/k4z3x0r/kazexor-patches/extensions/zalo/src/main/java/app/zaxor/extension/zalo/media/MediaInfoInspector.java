/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.media;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaMetadataRetriever;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.PersistableBundle;
import android.util.Size;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Locale;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.chat.MessageMenuRegistry;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Inspects real on-disk media metadata (exact file size, pixel resolution, megapixels, video
 * duration/bitrate, JPEG EXIF/GPS status, and Original/HD/Standard quality verdict) from both
 * the message long-press menu and a sleek live badge inside Zalo's full-screen media viewer.
 */
public final class MediaInfoInspector {
    private static final String TAG = "MediaInfoInspector";
    public static final int MENU_ITEM_ID = 0x5A584D49; // "ZXMI"
    private static final String BADGE_TAG = "zaxor-media-info-badge";
    public static final int EXIF_NOT_JPEG = 0;
    public static final int EXIF_CLEAN = 1;
    public static final int EXIF_NO_GPS = 2;
    public static final int EXIF_HAS_GPS = 3;

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-media-info");
        t.setDaemon(true);
        return t;
    });

    private static final Object VIEWER_LOCK = new Object();
    private static final WeakHashMap<Object, ViewerBadgeHost> VIEWER_HOSTS = new WeakHashMap<>();

    private MediaInfoInspector() { }

    public static String bakedViewerItemField() { return "f2"; }
    public static String bakedItemSizeField() { return "R"; }
    public static String bakedItemLocalPathField() { return "l"; }
    public static String bakedItemMediaStoreField() { return "s1"; }
    public static String bakedMediaStorePathField() { return "n"; }
    public static String bakedMessageAttachField() { return "F1"; }

    public static boolean isEnabled(Context context) {
        return context != null && !ZaxorPrefs.isMasterPaused(context)
            && ZaxorPrefs.bool(context, ZaxorPrefs.MEDIA_INFO_ENABLED, false);
    }

    public static boolean isViewerBadgeEnabled(Context context) {
        return isEnabled(context) && ZaxorPrefs.bool(context, ZaxorPrefs.MEDIA_INFO_VIEWER_BADGE, false);
    }

    public static final class MediaReport {
        public final String mediaKind;
        public final String fileName;
        public final long sizeBytes;
        public final int width;
        public final int height;
        public final long durationMs;
        public final long bitrateBps;
        public final String mimeType;
        public final int exifStatus;

        public MediaReport(String mediaKind, String fileName, long sizeBytes, int width, int height,
                long durationMs, long bitrateBps, String mimeType, int exifStatus) {
            this.mediaKind = mediaKind == null ? "" : mediaKind;
            this.fileName = fileName == null ? "" : fileName;
            this.sizeBytes = sizeBytes;
            this.width = width;
            this.height = height;
            this.durationMs = durationMs;
            this.bitrateBps = bitrateBps;
            this.mimeType = mimeType == null ? "" : mimeType;
            this.exifStatus = exifStatus;
        }
    }

    /** Strips ISO control and Unicode Bidi format characters from untrusted attachment filenames. */
    public static String sanitizeDisplayName(String raw, int maxLen) {
        if (raw == null) return "";
        StringBuilder sb = new StringBuilder(Math.min(raw.length(), maxLen));
        for (int i = 0; i < raw.length() && sb.length() < maxLen; i++) {
            char c = raw.charAt(i);
            if (!Character.isISOControl(c) && Character.getType(c) != Character.FORMAT) {
                sb.append(c);
            }
        }
        return sb.toString().trim();
    }

    /** Pure human-readable byte size formatter (unit-tested). */
    public static String formatByteSize(long bytes) {
        if (bytes < 0L) return "—";
        if (bytes < 1024L) return bytes + " B";
        if (bytes < 1024L * 1024L) {
            return String.format(Locale.US, "%.1f KB", bytes / 1024.0);
        }
        if (bytes < 1024L * 1024L * 1024L) {
            return String.format(Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0));
        }
        return String.format(Locale.US, "%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0));
    }

    /** Pure megapixels formatter (unit-tested). */
    public static String formatMegapixels(int width, int height) {
        if (width <= 0 || height <= 0) return "";
        double mp = ((double) width * (double) height) / 1_000_000.0;
        if (mp < 0.1) return "";
        return String.format(Locale.US, "%.1f MP", mp);
    }

    /** Pure duration formatter (unit-tested). */
    public static String formatDuration(long durationMs) {
        if (durationMs <= 0L) return "";
        long totalSec = durationMs / 1000L;
        long hrs = totalSec / 3600L;
        long mins = (totalSec % 3600L) / 60L;
        long secs = totalSec % 60L;
        if (hrs > 0L) return String.format(Locale.US, "%d:%02d:%02d", hrs, mins, secs);
        return String.format(Locale.US, "%d:%02d", mins, secs);
    }

    /** Pure photo/video quality classifier (unit-tested). */
    public static String classifyQuality(int width, int height, long sizeBytes, boolean isVideo, boolean vi) {
        int maxSide = Math.max(width, height);
        int minSide = Math.min(width, height);
        if (isVideo) {
            if (minSide >= 2160 || maxSide >= 3840) return "4K Ultra HD";
            if (minSide >= 1080 || maxSide >= 1920) return "Full HD 1080p";
            if (minSide >= 720 || maxSide >= 1280) return "HD 720p";
            return maxSide > 0 ? (vi ? "Nén tiêu chuẩn (" + minSide + "p)" : "Standard (" + minSide + "p)") : "";
        }
        if (maxSide >= 2400 || sizeBytes >= 1_500_000L) {
            return vi ? "Gốc / Siêu nét (Original)" : "Original / Full-Res";
        }
        if (maxSide >= 1280 || sizeBytes >= 350_000L) {
            return vi ? "Chất lượng cao (HD)" : "High Definition (HD)";
        }
        if (maxSide > 0 || sizeBytes > 0L) {
            return vi ? "Đã nén chuẩn (Standard)" : "Compressed (Standard)";
        }
        return "";
    }

    /**
     * Pure O(1)-RAM JPEG APP1 Exif & GPSInfo IFD tag (0x8825) header scanner (unit-tested).
     * Uses 64-bit unsigned offset arithmetic so malformed/adversarial TIFF headers can never overflow.
     */
    public static int inspectJpegExifStatus(byte[] header) {
        if (header == null || header.length < 4) return EXIF_NOT_JPEG;
        if ((header[0] & 0xFF) != 0xFF || (header[1] & 0xFF) != 0xD8) return EXIF_NOT_JPEG;
        int pos = 2;
        boolean foundExif = false;
        while (pos + 4 <= header.length) {
            if ((header[pos] & 0xFF) != 0xFF) break;
            while (pos < header.length && (header[pos] & 0xFF) == 0xFF) pos++;
            if (pos >= header.length) break;
            int marker = header[pos++] & 0xFF;
            if (marker == 0xDA || marker == 0xD9) break; // SOS / EOI
            if (marker == 0x01 || (marker >= 0xD0 && marker <= 0xD7)) continue;
            if (pos + 2 > header.length) break;
            int segLen = ((header[pos] & 0xFF) << 8) | (header[pos + 1] & 0xFF);
            if (segLen < 2) break;
            int dataStart = pos + 2;
            long segEndLong = (long) pos + (long) segLen;
            int dataEnd = (int) Math.min(header.length, segEndLong);
            if (marker == 0xE1 && dataStart + 14 <= dataEnd
                    && header[dataStart] == 'E' && header[dataStart + 1] == 'x'
                    && header[dataStart + 2] == 'i' && header[dataStart + 3] == 'f'
                    && header[dataStart + 4] == 0 && header[dataStart + 5] == 0) {
                foundExif = true;
                if (tiffContainsGpsTag(header, dataStart + 6, dataEnd)) {
                    return EXIF_HAS_GPS;
                }
            }
            if (segEndLong > header.length) break;
            pos = (int) segEndLong;
        }
        return foundExif ? EXIF_NO_GPS : EXIF_CLEAN;
    }

    private static boolean tiffContainsGpsTag(byte[] buf, int tiffStart, int limit) {
        if (buf == null || tiffStart < 0 || limit > buf.length || (long) tiffStart + 8L > limit) return false;
        boolean littleEndian;
        if (buf[tiffStart] == 'I' && buf[tiffStart + 1] == 'I') littleEndian = true;
        else if (buf[tiffStart] == 'M' && buf[tiffStart + 1] == 'M') littleEndian = false;
        else return false;
        long ifdOffset = readU32Unsigned(buf, tiffStart + 4, littleEndian);
        long avail = (long) limit - (long) tiffStart;
        if (ifdOffset < 8L || ifdOffset > avail - 2L) return false;
        int ifdPos = tiffStart + (int) ifdOffset;
        int entries = readU16(buf, ifdPos, littleEndian);
        long cur = (long) ifdPos + 2L;
        int capped = Math.min(entries, 128);
        for (int i = 0; i < capped && cur + 12L <= limit; i++, cur += 12L) {
            int tag = readU16(buf, (int) cur, littleEndian);
            if (tag == 0x8825) return true; // GPSInfo IFD Pointer
        }
        return false;
    }

    private static int readU16(byte[] b, int off, boolean le) {
        return le
            ? ((b[off] & 0xFF) | ((b[off + 1] & 0xFF) << 8))
            : (((b[off] & 0xFF) << 8) | (b[off + 1] & 0xFF));
    }

    private static long readU32Unsigned(byte[] b, int off, boolean le) {
        int raw = le
            ? ((b[off] & 0xFF) | ((b[off + 1] & 0xFF) << 8) | ((b[off + 2] & 0xFF) << 16) | ((b[off + 3] & 0xFF) << 24))
            : (((b[off] & 0xFF) << 24) | ((b[off + 1] & 0xFF) << 16) | ((b[off + 2] & 0xFF) << 8) | (b[off + 3] & 0xFF));
        return raw & 0xFFFFFFFFL;
    }

    /** Pure compact badge formatter for the full-screen viewer overlay. */
    public static String formatBadgeText(int width, int height, long sizeBytes, boolean isVideo, boolean vi) {
        StringBuilder sb = new StringBuilder();
        if (width > 0 && height > 0) {
            sb.append(width).append("×").append(height);
        }
        if (sizeBytes > 0L) {
            if (sb.length() > 0) sb.append(" • ");
            sb.append(formatByteSize(sizeBytes));
        }
        int maxSide = Math.max(width, height);
        if (!isVideo && (maxSide >= 2400 || sizeBytes >= 1_500_000L)) {
            if (sb.length() > 0) sb.append(" • ");
            sb.append(vi ? "Gốc" : "ORIG");
        } else if (!isVideo && (maxSide >= 1280 || sizeBytes >= 350_000L)) {
            if (sb.length() > 0) sb.append(" • ");
            sb.append("HD");
        }
        return sb.toString();
    }

    /** Fast O(1) UI-thread check for media/file/voice messages eligible for Media Info. */
    public static boolean isInspectableMediaMessage(Object message) {
        if (message == null) return false;
        int type = MessageMenuRegistry.extractMessageType(message);
        if (type == 2 || type == 3 || type == 4 || type == 5 || type == 6 || type == 7
                || type == 8 || type == 9 || type == 11 || type == 12 || type == 13
                || type == 14 || type == 15 || type == 19 || type == 21 || type == 33 || type == 44) {
            return true;
        }
        try {
            Field f1 = findField(message.getClass(), bakedMessageAttachField());
            if (f1 != null && f1.get(message) != null) return true;
        } catch (Throwable ignored) { }
        return false;
    }

    public static void registerMessageMenu() {
        MessageMenuRegistry.register(new MessageMenuRegistry.Contributor() {
            @Override
            public void appendItems(List<Object> items, Object menuView, Context context, Object message, Object chatSession) {
                if (!isEnabled(context)) return;
                if (!isInspectableMediaMessage(message)) return;
                try {
                    boolean vi = ZaloEnv.isVietnamese(Patch.MEDIA_INFO, context);
                    int icon = MessageMenuRegistry.resolveDrawableId(context,
                        "zds_ic_info_circle_line_24", "zds_ic_photo_line_24");
                    items.add(MessageMenuRegistry.createItem(menuView, MENU_ITEM_ID,
                        vi ? "Thông tin media (KT / dung lượng)" : "Media info (size & resolution)", icon));
                } catch (Exception failure) {
                    ZaxorLog.swallowedOnce(Patch.MEDIA_INFO, TAG, "append media info menu item failed", failure);
                }
            }

            @Override
            public boolean handleClick(int itemId, Object menuView, Context context, Object message, Object chatSession) {
                if (itemId != MENU_ITEM_ID) return false;
                if (context != null && message != null) {
                    String conversation = MessageMenuRegistry.extractConvId(message, chatSession);
                    if (conversation != null && !conversation.isEmpty()) inspectMessageAsync(context, message, conversation);
                }
                return true;
            }
        });
    }

    private static void inspectMessageAsync(Context context, Object message, String conversation) {
        ReportScope scope = new ReportScope(context, conversation);
        if (!scope.current()) return;
        Context appContext = scope.appContext;
        final String localPath = MessageMenuRegistry.extractLocalMediaPath(message);
        final int msgType = MessageMenuRegistry.extractMessageType(message);
        EXECUTOR.execute(() -> {
            try {
                if (!scope.accountAllowed()) return;
                MediaReport report = inspectLocalFile(appContext, localPath, msgType, 0, 0);
                new Handler(Looper.getMainLooper()).post(() -> {
                    Activity activity = scope.activity.get();
                    if (activity != null && scope.current()) {
                        Hits.mediaInfo();
                        showReportDialog(activity, report, scope::current);
                    }
                });
            } catch (Throwable failure) {
                ZaxorLog.swallowedOnce(Patch.MEDIA_INFO, TAG, "inspectMessageAsync failed", failure);
            }
        });
    }

    private static boolean isGenericDocumentExt(String lowerName) {
        return lowerName.endsWith(".pdf") || lowerName.endsWith(".zip") || lowerName.endsWith(".rar")
            || lowerName.endsWith(".7z") || lowerName.endsWith(".doc") || lowerName.endsWith(".docx")
            || lowerName.endsWith(".xls") || lowerName.endsWith(".xlsx") || lowerName.endsWith(".ppt")
            || lowerName.endsWith(".pptx") || lowerName.endsWith(".apk") || lowerName.endsWith(".txt")
            || lowerName.endsWith(".csv") || lowerName.endsWith(".json");
    }

    private static MediaReport inspectLocalFile(Context appContext, String rawPath, int msgType,
            int fallbackW, int fallbackH) {
        String safeName = "";
        long size = -1L;
        int width = fallbackW;
        int height = fallbackH;
        long durationMs = 0L;
        long bitrate = 0L;
        String mime = "";
        int exifStatus = EXIF_NOT_JPEG;
        String kind = (msgType == 6 || msgType == 9) ? "video"
            : (msgType == 3 || msgType == 4) ? "audio"
            : (msgType == 8 || msgType == 19) ? "file" : "image";

        File file = resolveSafeLocalFile(appContext, rawPath);
        if (file != null) {
            safeName = sanitizeDisplayName(file.getName(), 80);
            size = file.length();
            String lower = file.getName().toLowerCase(Locale.ROOT);
            boolean looksDoc = "file".equals(kind) || isGenericDocumentExt(lower);
            boolean looksVideo = "video".equals(kind) || lower.endsWith(".mp4") || lower.endsWith(".mov")
                || lower.endsWith(".mkv") || lower.endsWith(".webm") || lower.endsWith(".3gp");
            boolean looksAudio = "audio".equals(kind) || lower.endsWith(".m4a") || lower.endsWith(".aac")
                || lower.endsWith(".mp3") || lower.endsWith(".ogg") || lower.endsWith(".wav") || lower.endsWith(".amr");

            if (looksDoc && !looksVideo && !looksAudio) {
                kind = "file";
                return new MediaReport(kind, safeName, size, width, height, 0L, 0L, mime, EXIF_NOT_JPEG);
            }

            // 1. Zero-RAM BitmapFactory bounds probe for images.
            if (!looksVideo && !looksAudio) {
                try {
                    BitmapFactory.Options opts = new BitmapFactory.Options();
                    opts.inJustDecodeBounds = true;
                    BitmapFactory.decodeFile(file.getPath(), opts);
                    if (opts.outWidth > 0 && opts.outHeight > 0) {
                        width = opts.outWidth;
                        height = opts.outHeight;
                        if (opts.outMimeType != null) mime = opts.outMimeType;
                        kind = "image";
                    }
                } catch (Throwable ignored) { }

                // Scan JPEG EXIF/GPS only when the file starts with JPEG SOI magic bytes (FF D8).
                byte[] header = readHeaderPrefix(file, 65536);
                if (header != null && header.length >= 2
                        && (header[0] & 0xFF) == 0xFF && (header[1] & 0xFF) == 0xD8) {
                    exifStatus = inspectJpegExifStatus(header);
                }
            }

            // 2. MediaMetadataRetriever probe for videos / audio.
            if (looksVideo || looksAudio || (width <= 0 && !mime.startsWith("image/"))) {
                MediaMetadataRetriever mmr = new MediaMetadataRetriever();
                try {
                    mmr.setDataSource(file.getPath());
                    String dur = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
                    String br = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE);
                    String w = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH);
                    String h = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT);
                    String rot = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION);
                    String m = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_MIMETYPE);
                    if (dur != null) durationMs = parseLongSafe(dur);
                    if (br != null) bitrate = parseLongSafe(br);
                    int vw = (int) parseLongSafe(w);
                    int vh = (int) parseLongSafe(h);
                    int r = (int) parseLongSafe(rot);
                    if (vw > 0 && vh > 0) {
                        if (r == 90 || r == 270) {
                            width = vh;
                            height = vw;
                        } else {
                            width = vw;
                            height = vh;
                        }
                        kind = "video";
                    } else if (durationMs > 0L) {
                        kind = "audio";
                    }
                    if (m != null && !m.isEmpty()) mime = m;
                } catch (Throwable ignored) {
                } finally {
                    try { mmr.release(); } catch (Throwable ignored) { }
                }
            }
        }
        return new MediaReport(kind, safeName, size, width, height, durationMs, bitrate, mime, exifStatus);
    }

    private static File resolveSafeLocalFile(Context context, String rawPath) {
        if (rawPath == null || rawPath.trim().isEmpty()) return null;
        String trimmed = rawPath.trim();
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) return null;
        try {
            File canonical = new File(trimmed).getCanonicalFile();
            if (!canonical.isFile() || canonical.length() <= 0L) return null;
            String path = canonical.getPath();
            if (!StickerSaver.isSafeCanonicalLocalPath(path)) return null;
            String norm = path.replace('\\', '/');
            if (norm.startsWith("/storage/") || norm.startsWith("/sdcard/")) return canonical;
            if (context != null) {
                File[] roots = new File[] {
                    context.getCacheDir(),
                    context.getExternalCacheDir(),
                    context.getExternalFilesDir(null),
                    context.getFilesDir(),
                };
                for (File root : roots) {
                    if (root == null) continue;
                    String rc = root.getCanonicalPath();
                    if (path.startsWith(rc + File.separator)) return canonical;
                }
            }
            return null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static byte[] readHeaderPrefix(File file, int maxBytes) {
        try (FileInputStream in = new FileInputStream(file)) {
            byte[] buf = new byte[(int) Math.min(file.length(), maxBytes)];
            int off = 0;
            while (off < buf.length) {
                int n = in.read(buf, off, buf.length - off);
                if (n < 0) break;
                off += n;
            }
            if (off == buf.length) return buf;
            byte[] trimmed = new byte[off];
            System.arraycopy(buf, 0, trimmed, 0, off);
            return trimmed;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static long parseLongSafe(String s) {
        if (s == null || s.trim().isEmpty()) return 0L;
        try { return Long.parseLong(s.trim()); } catch (NumberFormatException ignored) { return 0L; }
    }

    private static void showReportDialog(Activity activity, MediaReport r, java.util.function.BooleanSupplier canCopy) {
        boolean darkMode = ZaloUi.isDarkMode(activity,
            activity.getWindow() == null ? null : activity.getWindow().getDecorView());
        boolean vi = ZaloEnv.isVietnamese(Patch.MEDIA_INFO, activity);

        StringBuilder summary = new StringBuilder();
        boolean isVideo = "video".equals(r.mediaKind);
        String cleanFileName = sanitizeDisplayName(r.fileName, 80);
        if (!cleanFileName.isEmpty()) {
            appendLine(summary, vi ? "Tên tệp" : "File", cleanFileName);
        }
        if (r.sizeBytes >= 0L) {
            appendLine(summary, vi ? "Dung lượng" : "Size",
                formatByteSize(r.sizeBytes) + " (" + String.format(Locale.US, "%,d B", r.sizeBytes) + ")");
        }
        if (r.width > 0 && r.height > 0) {
            String mp = formatMegapixels(r.width, r.height);
            String res = r.width + " × " + r.height + " px" + (mp.isEmpty() ? "" : " (" + mp + ")");
            appendLine(summary, vi ? "Độ phân giải" : "Resolution", res);
        }
        String qual = classifyQuality(r.width, r.height, r.sizeBytes, isVideo, vi);
        if (!qual.isEmpty()) {
            appendLine(summary, vi ? "Chất lượng" : "Quality", qual);
        }
        if (r.durationMs > 0L) {
            appendLine(summary, vi ? "Thời lượng" : "Duration", formatDuration(r.durationMs));
        }
        if (r.bitrateBps > 0L) {
            String brStr = r.bitrateBps >= 1_000_000L
                ? String.format(Locale.US, "%.2f Mbps", r.bitrateBps / 1_000_000.0)
                : (r.bitrateBps / 1000L) + " kbps";
            appendLine(summary, "Bitrate", brStr);
        }
        if (!r.mimeType.isEmpty()) {
            appendLine(summary, vi ? "Định dạng" : "Format", sanitizeDisplayName(r.mimeType, 48));
        }
        if (r.exifStatus != EXIF_NOT_JPEG) {
            String exifLabel = r.exifStatus == EXIF_HAS_GPS
                ? (vi ? "Có thẻ EXIF + GPS vị trí" : "Contains EXIF + GPS coordinates")
                : (r.exifStatus == EXIF_NO_GPS
                    ? (vi ? "Có EXIF cơ bản (không có GPS)" : "Basic EXIF (no GPS)")
                    : (vi ? "Sạch hoàn toàn (đã lọc EXIF/GPS)" : "Clean (EXIF/GPS stripped)"));
            appendLine(summary, "EXIF / GPS", exifLabel);
        }
        if (summary.length() == 0) {
            summary.append(vi
                ? "Tệp media này chưa được tải về bộ nhớ đệm của máy.\nHãy chạm mở ảnh/video trước rồi xem lại thông tin."
                : "Media file is not cached locally yet.\nTap to open/download it first, then inspect again.");
        }

        Dialog d = new Dialog(activity);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(ZaloUi.px(activity, 20), ZaloUi.px(activity, 18),
            ZaloUi.px(activity, 20), ZaloUi.px(activity, 14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(ZaloUi.dialogColor(activity, darkMode));
        bg.setCornerRadius(ZaloUi.px(activity, 16));
        box.setBackground(bg);

        TextView title = ZaloUi.text(activity,
            vi ? "📊 Thông tin chi tiết Media" : "📊 Media Info Details", darkMode);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView(title);

        final String finalSummary = summary.toString().trim();
        TextView body = ZaloUi.text(activity, finalSummary, darkMode);
        body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        body.setTextColor(ZaloUi.secondaryText(darkMode));
        body.setLineSpacing(ZaloUi.px(activity, 3), 1f);
        body.setPadding(0, ZaloUi.px(activity, 10), 0, ZaloUi.px(activity, 14));
        box.addView(body);

        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.END);

        TextView copy = ZaloUi.text(activity, vi ? "Sao chép" : "Copy", darkMode);
        copy.setTextColor(ZaloUi.accentColor(darkMode));
        copy.setTypeface(Typeface.DEFAULT_BOLD);
        copy.setPadding(ZaloUi.px(activity, 14), ZaloUi.px(activity, 8), ZaloUi.px(activity, 14), ZaloUi.px(activity, 8));
        copy.setOnClickListener(v -> {
            if (!canCopy.getAsBoolean()) { d.dismiss(); return; }
            ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                ClipData clip = ClipData.newPlainText("Media info", finalSummary);
                if (Build.VERSION.SDK_INT >= 24) {
                    PersistableBundle extras = new PersistableBundle();
                    extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                    clip.getDescription().setExtras(extras);
                }
                cm.setPrimaryClip(clip);
                Toast.makeText(activity, vi ? "Đã sao chép thông tin media" : "Media info copied", Toast.LENGTH_SHORT).show();
            }
            d.dismiss();
        });
        row.addView(copy);

        TextView close = ZaloUi.text(activity, vi ? "Đóng" : "Close", darkMode);
        close.setTextColor(ZaloUi.secondaryText(darkMode));
        close.setPadding(ZaloUi.px(activity, 14), ZaloUi.px(activity, 8), ZaloUi.px(activity, 8), ZaloUi.px(activity, 8));
        close.setOnClickListener(v -> d.dismiss());
        row.addView(close);

        box.addView(row);
        d.setContentView(box);
        if (d.getWindow() != null) {
            d.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            d.getWindow().setLayout((int) (activity.getResources().getDisplayMetrics().widthPixels * 0.88f),
                ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        d.show();
    }

    private static void appendLine(StringBuilder sb, String key, String value) {
        if (sb.length() > 0) sb.append('\n');
        sb.append(key).append(": ").append(value);
    }

    // ---- Full-screen Image/Video Viewer Live Badge (BaseImageViewer) ----

    private static final class ReportScope {
        final WeakReference<Activity> activity;
        final Context appContext;
        final android.os.IBinder window;
        final String account, conversation;

        ReportScope(Context context, String conversation) {
            Activity host = ZaloEnv.activityOf(context);
            activity = new WeakReference<>(host);
            appContext = host == null ? null : host.getApplicationContext();
            window = host == null || host.getWindow() == null ? null
                : host.getWindow().getDecorView().getWindowToken();
            account = ZaloEnv.currentAccount(Patch.MEDIA_INFO);
            this.conversation = conversation;
        }

        boolean accountAllowed() {
            return isEnabled(appContext) && ImageOcrTool.sameOcrAccount(account, ZaloEnv.currentAccount(Patch.MEDIA_INFO))
                && !app.zaxor.extension.zalo.passcode.BiometricLock.isChatCurrentlyLocked(appContext, account, conversation);
        }

        boolean current() {
            Activity host = activity.get();
            return host != null && window != null && accountAllowed() && host == ZaloEnv.resumedActivity(appContext)
                && host.getWindow() != null && window == host.getWindow().getDecorView().getWindowToken()
                && (host.getWindow().getAttributes().flags & android.view.WindowManager.LayoutParams.FLAG_SECURE) == 0;
        }
    }

    private static final class BadgeResult {
        final MediaReport report;
        final java.util.function.BooleanSupplier current;
        BadgeResult(MediaReport report, java.util.function.BooleanSupplier current) {
            this.report = report;
            this.current = current;
        }
    }

    private static final class ViewerBadgeHost {
        final WeakReference<Object> viewerRef;
        final WeakReference<ViewGroup> rootRef;
        final WeakReference<TextView> badgeRef;
        BadgeResult result;
        final AtomicInteger generation = new AtomicInteger(0);
        boolean listenerAttached;

        ViewerBadgeHost(Object viewer, ViewGroup root, TextView badge) {
            this.viewerRef = new WeakReference<>(viewer);
            this.rootRef = new WeakReference<>(root);
            this.badgeRef = new WeakReference<>(badge);
        }
    }

    /** Hooked right after {@code super.I5(View, Bundle)} in {@code BaseImageViewer.I5}. */
    public static void attachImageViewer(Object viewer, View root) {
        if (viewer == null || !(root instanceof ViewGroup)) return;
        Context ctx = root.getContext();
        if (ctx == null || !isViewerBadgeEnabled(ctx)) return;
        root.post(() -> {
            try {
                attachViewerBadgeOnMain(viewer, (ViewGroup) root);
                updateViewerBadge(viewer);
            } catch (Throwable failure) {
                ZaxorLog.swallowedOnce(Patch.MEDIA_INFO, TAG, "attachImageViewer failed", failure);
            }
        });
    }

    /** Hooked at entry of {@code BaseImageViewer.C7()V} (called on initial open and every page swipe). */
    public static void onImageViewerPageChanged(Object viewer) {
        if (viewer == null) return;
        try {
            // This hook runs on entry. Read the selected item after the host refresh returns.
            new Handler(Looper.getMainLooper()).post(() -> updateViewerBadge(viewer));
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.MEDIA_INFO, TAG, "onImageViewerPageChanged failed", failure);
        }
    }

    private static void attachViewerBadgeOnMain(Object viewer, ViewGroup root) {
        Context context = root.getContext();
        if (context == null) return;
        View existing = root.findViewWithTag(BADGE_TAG);
        TextView badge;
        if (existing instanceof TextView) {
            badge = (TextView) existing;
        } else {
            badge = new TextView(context);
            badge.setTag(BADGE_TAG);
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            badge.setTypeface(Typeface.DEFAULT_BOLD);
            badge.setTextColor(0xF0FFFFFF);
            badge.setPadding(ZaloUi.px(context, 10), ZaloUi.px(context, 5),
                ZaloUi.px(context, 10), ZaloUi.px(context, 5));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0x9912161E);
            bg.setCornerRadius(ZaloUi.px(context, 12));
            bg.setStroke(ZaloUi.px(context, 1), 0x33FFFFFF);
            badge.setBackground(bg);
            badge.setVisibility(View.GONE);
            badge.setElevation(ZaloUi.px(context, 6));

            int statusH = 0;
            int resId = context.getResources().getIdentifier("status_bar_height", "dimen", "android");
            if (resId > 0) statusH = context.getResources().getDimensionPixelSize(resId);
            int topMargin = statusH + ZaloUi.px(context, 58);
            int endMargin = ZaloUi.px(context, 14);

            ViewGroup.LayoutParams lp;
            if (root instanceof FrameLayout) {
                FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.END);
                flp.topMargin = topMargin;
                flp.setMarginEnd(endMargin);
                lp = flp;
            } else if (root instanceof RelativeLayout) {
                RelativeLayout.LayoutParams rlp = new RelativeLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rlp.addRule(RelativeLayout.ALIGN_PARENT_TOP);
                rlp.addRule(RelativeLayout.ALIGN_PARENT_END);
                rlp.topMargin = topMargin;
                rlp.setMarginEnd(endMargin);
                lp = rlp;
            } else {
                ViewGroup.MarginLayoutParams mlp = new ViewGroup.MarginLayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                mlp.topMargin = topMargin;
                mlp.setMarginEnd(endMargin);
                lp = mlp;
            }
            root.addView(badge, lp);
        }

        final ViewerBadgeHost host;
        boolean attachListener = false;
        synchronized (VIEWER_LOCK) {
            ViewerBadgeHost prev = VIEWER_HOSTS.get(viewer);
            if (prev != null && prev.badgeRef.get() == badge) {
                host = prev;
            } else {
                host = new ViewerBadgeHost(viewer, root, badge);
                VIEWER_HOSTS.put(viewer, host);
                attachListener = true;
            }
        }
        badge.setOnClickListener(v -> {
            BadgeResult result = host.result;
            Activity act = ZaloEnv.activityOf(context);
            if (result != null && act != null && result.current.getAsBoolean()) {
                Hits.mediaInfo();
                showReportDialog(act, result.report, result.current);
            }
        });
        if (attachListener && !host.listenerAttached) {
            host.listenerAttached = true;
            final WeakReference<Object> weakViewer = new WeakReference<>(viewer);
            root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View v) {
                    Object vw = weakViewer.get();
                    if (vw != null) {
                        synchronized (VIEWER_LOCK) {
                            if (!VIEWER_HOSTS.containsKey(vw)) VIEWER_HOSTS.put(vw, host);
                        }
                        onImageViewerPageChanged(vw);
                    }
                }
                @Override public void onViewDetachedFromWindow(View v) {
                    invalidateBadge(host, host.badgeRef.get());
                    Object vw = weakViewer.get();
                    if (vw != null) {
                        synchronized (VIEWER_LOCK) {
                            if (VIEWER_HOSTS.get(vw) == host) VIEWER_HOSTS.remove(vw);
                        }
                    }
                }
            });
        }
    }

    private static int invalidateBadge(ViewerBadgeHost host, TextView badge) {
        int next = host.generation.incrementAndGet();
        host.result = null;
        if (badge != null) badge.setVisibility(View.GONE);
        return next;
    }

    static boolean sameBadgeTarget(int generation, int currentGeneration, Object item, Object currentItem,
            String path, String currentPath) {
        return generation == currentGeneration && item != null && item == currentItem
            && java.util.Objects.equals(path, currentPath);
    }

    private static void updateViewerBadge(Object viewer) {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            new Handler(Looper.getMainLooper()).post(() -> updateViewerBadge(viewer));
            return;
        }
        final ViewerBadgeHost host;
        synchronized (VIEWER_LOCK) {
            host = VIEWER_HOSTS.get(viewer);
        }
        if (host == null) return;
        final TextView badge = host.badgeRef.get();
        if (badge == null) return;
        int gen = invalidateBadge(host, badge);
        final Context ctx = badge.getContext();
        if (!isViewerBadgeEnabled(ctx)) return;
        ReportScope scope = new ReportScope(ctx, null);
        if (!scope.current()) return;
        Object item = readFieldObject(viewer, bakedViewerItemField());
        if (item == null) return;
        int initW = 0;
        int initH = 0;
        Object sizeObj = readFieldObject(item, bakedItemSizeField());
        if (sizeObj instanceof Size) {
            initW = ((Size) sizeObj).getWidth();
            initH = ((Size) sizeObj).getHeight();
        }
        String localPath = extractItemLocalPath(item);
        final int w0 = initW;
        final int h0 = initH;
        final Context appCtx = scope.appContext;
        WeakReference<Object> expectedItem = new WeakReference<>(item);
        java.util.function.BooleanSupplier current = () -> {
            TextView currentBadge = host.badgeRef.get();
            Object currentViewer = host.viewerRef.get();
            if (currentBadge == null || currentViewer == null || !scope.current()
                    || !isViewerBadgeEnabled(appCtx) || !currentBadge.isAttachedToWindow()) return false;
            synchronized (VIEWER_LOCK) {
                if (VIEWER_HOSTS.get(currentViewer) != host) return false;
            }
            Object shown = readFieldObject(currentViewer, bakedViewerItemField());
            return sameBadgeTarget(gen, host.generation.get(), expectedItem.get(), shown, localPath, extractItemLocalPath(shown));
        };
        final boolean vi = ZaloEnv.isVietnamese(Patch.MEDIA_INFO, appCtx);
        EXECUTOR.execute(() -> {
            try {
                if (host.generation.get() != gen || !scope.accountAllowed()) return;
                MediaReport report = inspectLocalFile(appCtx, localPath, -1, w0, h0);
                if (host.generation.get() != gen) return;
                String label = formatBadgeText(report.width, report.height, report.sizeBytes,
                    "video".equals(report.mediaKind), vi);
                new Handler(Looper.getMainLooper()).post(() -> {
                    TextView b = host.badgeRef.get();
                    if (b == null || !current.getAsBoolean()) return;
                    if (label.isEmpty()) {
                        b.setVisibility(View.GONE);
                    } else {
                        host.result = new BadgeResult(report, current);
                        Hits.mediaInfo();
                        b.setText(label);
                        b.setVisibility(View.VISIBLE);
                        b.bringToFront();
                    }
                });
            } catch (Throwable failure) {
                ZaxorLog.swallowedOnce(Patch.MEDIA_INFO, TAG, "updateViewerBadge worker failed", failure);
            }
        });
    }

    private static String extractItemLocalPath(Object item) {
        if (item == null) return null;
        // 1. Structurally baked MediaStoreItem.local_sharable_path (s1.n in 26.12.01).
        Object mediaStoreItem = readFieldObject(item, bakedItemMediaStoreField());
        if (mediaStoreItem != null) {
            Object p = readFieldObject(mediaStoreItem, bakedMediaStorePathField());
            if (isNonRemotePathString(p)) return ((String) p).trim();
        }
        // 2. Structurally baked ItemAlbumMobile local path field (l in 26.12.01).
        Object pLocal = readFieldObject(item, bakedItemLocalPathField());
        if (isNonRemotePathString(pLocal)) return ((String) pLocal).trim();
        return null;
    }

    private static boolean isNonRemotePathString(Object obj) {
        if (!(obj instanceof String)) return false;
        String s = ((String) obj).trim();
        if (s.isEmpty() || s.startsWith("http://") || s.startsWith("https://")) return false;
        return s.startsWith("/");
    }

    private static Object readFieldObject(Object obj, String fieldName) {
        if (obj == null || fieldName == null) return null;
        try {
            Field f = findField(obj.getClass(), fieldName);
            return f == null ? null : f.get(obj);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Field findField(Class<?> cls, String name) {
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) { }
        }
        return null;
    }
}
