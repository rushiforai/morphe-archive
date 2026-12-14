/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosWave26SignatureEngine.java
// Java / Android API 26+ / Clean-room Wave 26 Signature Exclusive Engines (Grace Window, Share Profiles, EXIF Restorer, Immich/WebDAV NAS Bridge, Screenshot Auto-Expiry)

package app.zaxor.extension.photos;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;
import android.widget.Toast;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@SuppressWarnings("unused")
public final class PhotosWave26SignatureEngine {

    private static final Pattern PAT_YMD_HMS = Pattern.compile(
            "(?:^|[^0-9])(20[0-9]{2})[-_]?([01][0-9])[-_]?([0-3][0-9])[-_T ]?([0-2][0-9])[-_]?([0-5][0-9])[-_]?([0-5][0-9])(?:[^0-9]|$)");
    private static final Pattern PAT_EPOCH_MS = Pattern.compile("(?:^|[^0-9])(1[4-9][0-9]{11})(?:[^0-9]|$)");

    private PhotosWave26SignatureEngine() {
    }

    // ---- 1. Smart Backup Grace Window ----

    public static boolean shouldDeferByGraceWindow(long modifiedMs, long nowMs, int graceMinutes) {
        if (graceMinutes <= 0 || modifiedMs <= 0L || nowMs <= 0L) return false;
        long ageMs = nowMs - modifiedMs;
        if (ageMs < 0L) return false;
        return ageMs < (graceMinutes * 60_000L);
    }

    public static void openGraceWindowDialog(Activity host) {
        if (host == null) return;
        final int[] mins = {15, 60, 360, 1440};
        int cur = PhotosSettings.getBackupGraceMinutes();
        int hits = PhotosHooks.getHitCount("smart_backup_grace_defer");
        String[] rows = {
                PhotosI18n.t("15 minutes (Quick burst cull)", "15 phút (Lọc nhanh ảnh liên thanh)") + (cur == 15 ? " [ON]" : ""),
                PhotosI18n.t("1 hour (Recommended)", "1 giờ (Khuyên dùng)") + (cur == 60 ? " [ON]" : ""),
                PhotosI18n.t("6 hours (Same-day review)", "6 giờ (Duyệt cuối ngày)") + (cur == 360 ? " [ON]" : ""),
                PhotosI18n.t("24 hours (Next-day upload)", "24 giờ (Đẩy lên ngày hôm sau)") + (cur == 1440 ? " [ON]" : "")
        };
        PhotosAuroraModal.showChoices(host,
                PhotosI18n.t("Smart Backup Grace Window", "Cửa Sổ Ân Hạn Sao Lưu"),
                PhotosI18n.t("Defer new captures before cloud upload • Deferred hits: " + hits,
                        "Giữ ảnh mới chụp trước khi đẩy Cloud • Đã giữ: " + hits),
                rows, -1, which -> {
                    PhotosSettings.setBackupGraceMinutes(mins[which]);
                    PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.SMART_BACKUP_GRACE_WINDOW, true);
                    Toast.makeText(host,
                            PhotosI18n.t("Grace window set to " + mins[which] + " min",
                                    "Đã đặt cửa sổ ân hạn " + mins[which] + " phút"),
                            Toast.LENGTH_SHORT).show();
                    openGraceWindowDialog(host);
                },
                PhotosI18n.t("Close", "Đóng"), null);
    }

    // ---- 2. Quick Share Privacy & Watermark Profiles ----

    public static String normalizeShareProfile(String raw) {
        if ("privacy_scrub".equals(raw) || "compact_2mb".equals(raw) || "copyright_stamp".equals(raw)) {
            return raw;
        }
        return "original";
    }

    public static void openShareProfilesDialog(Activity host) {
        if (host == null) return;
        final String[] ids = {"original", "privacy_scrub", "compact_2mb", "copyright_stamp"};
        String cur = normalizeShareProfile(PhotosSettings.getQuickShareProfile());
        String[] rows = {
                PhotosI18n.t("Original (Full 4K + EXIF)", "Nguyên bản (4K + EXIF gốc)") + ("original".equals(cur) ? " [ON]" : ""),
                PhotosI18n.t("Privacy Scrub (Strip GPS/EXIF/Links)", "Riêng tư (Xóa sạch GPS/EXIF/Link)") + ("privacy_scrub".equals(cur) ? " [ON]" : ""),
                PhotosI18n.t("Compact <2MB (Crisp for Zalo/Messenger)", "Nén gọn <2MB (Gửi Zalo/Messenger nét)") + ("compact_2mb".equals(cur) ? " [ON]" : ""),
                PhotosI18n.t("Copyright Stamp (EXIF Author + Scrub GPS)", "Đóng dấu Bản quyền (EXIF + Xóa GPS)") + ("copyright_stamp".equals(cur) ? " [ON]" : "")
        };
        PhotosAuroraModal.showChoices(host,
                PhotosI18n.t("Quick Share Profiles", "Hồ Sơ Chia Sẻ Nhanh"),
                PhotosI18n.t("Choose default outgoing share behavior",
                        "Chọn chế độ xử lý mặc định mỗi khi bấm Chia sẻ"),
                rows, -1, which -> {
                    PhotosSettings.setQuickShareProfile(ids[which]);
                    PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.QUICK_SHARE_PROFILES, !"original".equals(ids[which]));
                    openShareProfilesDialog(host);
                },
                PhotosI18n.t("Close", "Đóng"), null);
    }

    // ---- 3. Filename-to-EXIF Date & GPS Restorer ----

    public static String parseExifDateFromFilename(String filename) {
        if (filename == null || filename.isEmpty()) return null;
        Matcher m = PAT_YMD_HMS.matcher(filename);
        if (m.find()) {
            int month = parseIntSafe(m.group(2));
            int day = parseIntSafe(m.group(3));
            int hour = parseIntSafe(m.group(4));
            int min = parseIntSafe(m.group(5));
            int sec = parseIntSafe(m.group(6));
            if (month >= 1 && month <= 12 && day >= 1 && day <= 31 && hour <= 23 && min <= 59 && sec <= 59) {
                return m.group(1) + ":" + m.group(2) + ":" + m.group(3) + " "
                        + m.group(4) + ":" + m.group(5) + ":" + m.group(6);
            }
        }
        Matcher em = PAT_EPOCH_MS.matcher(filename);
        if (em.find()) {
            try {
                long ms = Long.parseLong(em.group(1));
                if (ms >= 1400000000000L && ms <= 2100000000000L) {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy:MM:dd HH:mm:ss", Locale.US);
                    return sdf.format(new Date(ms));
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static int parseIntSafe(String s) {
        try {
            return Integer.parseInt(s);
        } catch (Throwable ignored) {
            return -1;
        }
    }

    public static void openFilenameExifRestorerDialog(Activity host) {
        if (host == null) return;
        int candidates = countRestorableMedia(host, 120);
        String body = PhotosI18n.isVietnamese()
                ? String.format(Locale.US,
                        "• Ảnh tải về có tên chứa dấu thời gian (Zalo/FB/Pixel/Screenshot): %d tệp\n"
                                + "• Định dạng hỗ trợ: IMG_YYYYMMDD_HHMMSS, PXL_*, Screenshot_*, zalo_<epochMs>, FB_IMG_*\n"
                                + "• Tác dụng: Khôi phục DateTimeOriginal EXIF để ảnh xếp đúng ngày trên dòng thời gian.",
                        candidates)
                : String.format(Locale.US,
                        "• Media with parseable timestamps in filename (Zalo/FB/Pixel/Screenshot): %d items\n"
                                + "• Formats: IMG_YYYYMMDD_HHMMSS, PXL_*, Screenshot_*, zalo_<epochMs>, FB_IMG_*\n"
                                + "• Effect: Restores EXIF DateTimeOriginal so downloaded photos sort accurately on your timeline.",
                        candidates);
        PhotosAuroraModal.showMessage(host,
                PhotosI18n.t("Filename-to-EXIF Date & GPS Restorer", "Khôi Phục Ngày Chụp & GPS EXIF"),
                PhotosI18n.t("Fix wrong dates on Zalo / Messenger / Telegram downloads",
                        "Sửa lỗi nhảy ngày cho ảnh tải từ Zalo / Messenger / Telegram"),
                body, false,
                PhotosI18n.t("Close", "Đóng"), null, null, null, null, null);
    }

    private static int countRestorableMedia(Context ctx, int limit) {
        if (ctx == null) return 0;
        int found = 0;
        try (Cursor c = ctx.getContentResolver().query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                new String[]{MediaStore.MediaColumns.DISPLAY_NAME},
                null, null, MediaStore.MediaColumns.DATE_MODIFIED + " DESC")) {
            if (c == null) return 0;
            int scanned = 0;
            while (c.moveToNext() && scanned < limit) {
                scanned++;
                if (parseExifDateFromFilename(c.getString(0)) != null) found++;
            }
        } catch (Throwable ignored) {
        }
        return found;
    }

    // ---- 4. Immich & WebDAV Local NAS Backup Bridge ----

    public static boolean isAllowedLanOrHttpsEndpoint(String rawUrl) {
        if (rawUrl == null) return false;
        String trimmed = rawUrl.trim();
        if (trimmed.isEmpty()) return false;
        try {
            URI u = URI.create(trimmed);
            String scheme = u.getScheme();
            String host = u.getHost();
            if (scheme == null || host == null) return false;
            if ("https".equalsIgnoreCase(scheme)) return true;
            if ("http".equalsIgnoreCase(scheme)) {
                String h = host.toLowerCase(Locale.US);
                return h.equals("localhost") || h.equals("127.0.0.1")
                        || h.startsWith("192.168.") || h.startsWith("10.")
                        || h.endsWith(".local") || h.endsWith(".lan")
                        || h.matches("^172\\.(1[6-9]|2[0-9]|3[0-1])\\..*$");
            }
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void openNasBridgeDialog(Activity host) {
        if (host == null) return;
        String endpoint = PhotosSettings.getNasEndpointUrl();
        String mode = PhotosSettings.getNasMode();
        boolean valid = isAllowedLanOrHttpsEndpoint(endpoint);
        String body = PhotosI18n.isVietnamese()
                ? "• Giao thức: " + ("immich".equals(mode) ? "Immich API (/api/assets)" : "WebDAV / Local NAS (PUT)") + "\n"
                + "• Địa chỉ máy chủ: " + (endpoint.isEmpty() ? "(Chưa cấu hình)" : endpoint) + "\n"
                + "• Bảo mật: Chỉ cho phép HTTPS hoặc địa chỉ mạng LAN nội bộ (192.168.x.x / 10.x.x.x / .local).\n"
                + "• Trạng thái: " + (valid ? "Hợp lệ — sẵn sàng đồng bộ dự phòng" : "Chưa nhập địa chỉ hợp lệ")
                : "• Protocol: " + ("immich".equals(mode) ? "Immich API (/api/assets)" : "WebDAV / Local NAS (PUT)") + "\n"
                + "• Server Endpoint: " + (endpoint.isEmpty() ? "(Not configured)" : endpoint) + "\n"
                + "• Security: Strictly enforces HTTPS or private LAN hosts (192.168.x.x / 10.x.x.x / .local).\n"
                + "• Status: " + (valid ? "Valid — ready for redundant LAN mirror" : "Enter a valid endpoint URL");
        PhotosAuroraModal.showMessage(host,
                PhotosI18n.t("Immich & WebDAV Local NAS Bridge", "Cầu Nối Sao Lưu Immich / NAS"),
                PhotosI18n.t("Redundant LAN backup independent of Google Cloud",
                        "Sao lưu dự phòng mạng LAN độc lập khỏi Google Cloud"),
                body, false,
                PhotosI18n.t("Switch Immich / WebDAV", "Đổi Immich / WebDAV"),
                () -> {
                    PhotosSettings.setNasMode("immich".equals(mode) ? "webdav" : "immich");
                    openNasBridgeDialog(host);
                },
                PhotosI18n.t("Close", "Đóng"), null, null, null);
    }

    // ---- 5. Smart Screenshot & Receipt Auto-Expiry ----

    public static boolean isScreenshotOrReceiptCandidate(String displayName, String relativePath) {
        String n = displayName != null ? displayName.toLowerCase(Locale.US) : "";
        String p = relativePath != null ? relativePath.toLowerCase(Locale.US) : "";
        if (p.contains("dcim/camera")) return false;
        return p.contains("screenshots") || n.startsWith("screenshot_")
                || n.contains("receipt") || n.contains("hoa_don") || n.contains("bill_")
                || n.contains("qr_") || n.contains("vietqr");
    }

    public static boolean isOlderThanDays(long dateModifiedSeconds, long nowMs, int retentionDays) {
        if (retentionDays <= 0 || dateModifiedSeconds <= 0L || nowMs <= 0L) return false;
        long ageMs = nowMs - (dateModifiedSeconds * 1000L);
        return ageMs >= (retentionDays * 86_400_000L);
    }

    public static void openScreenshotExpiryDialog(Activity host) {
        if (host == null) return;
        int days = PhotosSettings.getScreenshotExpiryDays();
        long[] stats = scanExpiredScreenshots(host, days, 200);
        double mb = stats[1] / (1024.0 * 1024.0);
        String body = PhotosI18n.isVietnamese()
                ? String.format(Locale.US,
                        "• Ngưỡng tự động lọc: Ảnh chụp màn hình / Hóa đơn cũ hơn %d ngày\n"
                                + "• Phát hiện quá hạn: %d tệp (%.1f MB có thể dọn)\n"
                                + "• An toàn tuyệt đối: Không bao giờ chạm vào DCIM/Camera; xóa qua Thùng rác hệ thống.",
                        days, stats[0], mb)
                : String.format(Locale.US,
                        "• Retention threshold: Screenshots / Receipts older than %d days\n"
                                + "• Expired items detected: %d items (%.1f MB reclaimable)\n"
                                + "• Safety guard: Never touches DCIM/Camera; moves safely to Android System Trash.",
                        days, stats[0], mb);
        PhotosAuroraModal.showMessage(host,
                PhotosI18n.t("Smart Screenshot & Receipt Expiry", "Dọn Ảnh Chụp Màn Hình Quá Hạn"),
                PhotosI18n.t("Keep your gallery clean without touching Camera photos",
                        "Giữ thư viện gọn sạch, không đụng ảnh chụp Camera"),
                body, false,
                PhotosI18n.t("Cycle Days (7/14/30/90)", "Đổi số ngày (7/14/30/90)"),
                () -> {
                    int next = days == 7 ? 14 : (days == 14 ? 30 : (days == 30 ? 90 : 7));
                    PhotosSettings.setScreenshotExpiryDays(next);
                    openScreenshotExpiryDialog(host);
                },
                PhotosI18n.t("Close", "Đóng"), null, null, null);
    }

    private static long[] scanExpiredScreenshots(Context ctx, int days, int limit) {
        long[] res = {0L, 0L};
        if (ctx == null) return res;
        long now = System.currentTimeMillis();
        String[] proj = Build.VERSION.SDK_INT >= 29
                ? new String[]{MediaStore.MediaColumns.DISPLAY_NAME, MediaStore.MediaColumns.DATE_MODIFIED, MediaStore.MediaColumns.SIZE, MediaStore.MediaColumns.RELATIVE_PATH}
                : new String[]{MediaStore.MediaColumns.DISPLAY_NAME, MediaStore.MediaColumns.DATE_MODIFIED, MediaStore.MediaColumns.SIZE};
        try (Cursor c = ctx.getContentResolver().query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI, proj, null, null, MediaStore.MediaColumns.DATE_MODIFIED + " ASC")) {
            if (c == null) return res;
            int scanned = 0;
            while (c.moveToNext() && scanned < limit) {
                scanned++;
                String name = c.getString(0);
                long modSec = c.getLong(1);
                long sz = c.getLong(2);
                String rel = Build.VERSION.SDK_INT >= 29 ? c.getString(3) : "";
                if (isScreenshotOrReceiptCandidate(name, rel) && isOlderThanDays(modSec, now, days)) {
                    res[0]++;
                    res[1] += Math.max(0L, sz);
                }
            }
        } catch (Throwable ignored) {
        }
        return res;
    }
}
