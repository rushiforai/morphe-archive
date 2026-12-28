/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosWave26SignatureEngine.java
// Java / Android API 26+ / Wave 26 Signature Exclusive Engines (Grace Window, Share Profiles, EXIF Restorer, Immich/WebDAV NAS Bridge, Screenshot Auto-Expiry)

package app.zaxor.extension.photos;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.ParcelFileDescriptor;
import android.provider.MediaStore;
import android.text.InputType;
import android.widget.Toast;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.time.YearMonth;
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

    static boolean requiresCleanCopy(String profile) {
        return !"original".equals(normalizeShareProfile(profile));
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
            int year = parseIntSafe(m.group(1));
            int month = parseIntSafe(m.group(2));
            int day = parseIntSafe(m.group(3));
            int hour = parseIntSafe(m.group(4));
            int min = parseIntSafe(m.group(5));
            int sec = parseIntSafe(m.group(6));
            if (year >= 2000 && month >= 1 && month <= 12 && hour >= 0 && hour <= 23 && min >= 0 && min <= 59 && sec >= 0 && sec <= 59) {
                int maxDay = YearMonth.of(year, month).lengthOfMonth();
                if (day >= 1 && day <= maxDay) {
                    return m.group(1) + ":" + m.group(2) + ":" + m.group(3) + " "
                            + m.group(4) + ":" + m.group(5) + ":" + m.group(6);
                }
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

    private static final class RestorableItem {
        final Uri uri;
        final String displayName;
        final String mimeType;
        final String exifDate;

        RestorableItem(Uri uri, String displayName, String mimeType, String exifDate) {
            this.uri = uri;
            this.displayName = displayName;
            this.mimeType = mimeType;
            this.exifDate = exifDate;
        }
    }

    private static final class RestorableScanResult {
        final List<RestorableItem> items = new ArrayList<>();
        boolean queryFailed;
    }

    public static void openFilenameExifRestorerDialog(Activity host) {
        if (host == null) return;
        new Thread(() -> {
            RestorableScanResult scan = scanRestorableMedia(host.getApplicationContext(), 120);
            host.runOnUiThread(() -> {
                if (!host.isFinishing() && !host.isDestroyed()) showRestorable(host, scan);
            });
        }, "Photos-MediaSummary").start();
    }

    private static void showRestorable(Activity host, RestorableScanResult scan) {
        if (scan.queryFailed) {
            PhotosAuroraModal.showMessage(host,
                    PhotosI18n.t("Filename-to-EXIF Date Restorer", "Khôi Phục Ngày Chụp EXIF"),
                    PhotosI18n.t("MediaStore query failed", "Không thể truy vấn thư viện ảnh"),
                    PhotosI18n.t("Could not read MediaStore images. Check Photos storage permissions and retry.",
                            "Không đọc được dữ liệu MediaStore. Kiểm tra quyền truy cập ảnh và thử lại."),
                    false,
                    PhotosI18n.t("Retry", "Thử lại"), () -> openFilenameExifRestorerDialog(host),
                    PhotosI18n.t("Close", "Đóng"), null, null, null);
            return;
        }
        StringBuilder preview = new StringBuilder();
        int previewCap = Math.min(4, scan.items.size());
        for (int i = 0; i < previewCap; i++) {
            RestorableItem it = scan.items.get(i);
            preview.append("\n  • ").append(it.displayName).append(" → ").append(it.exifDate);
        }
        String body = PhotosI18n.isVietnamese()
                ? String.format(Locale.US,
                        "• Ảnh có dấu thời gian trong tên (Zalo/FB/Pixel/Screenshot): %d tệp\n"
                                + "• Cơ chế an toàn: Tạo bản sao mới trong Pictures/PhotosX0R_Restored, ghi DateTimeOriginal và đọc kiểm chứng lại (giữ nguyên 100%% ảnh gốc).%s",
                        scan.items.size(), preview.toString())
                : String.format(Locale.US,
                        "• Media with parseable timestamps in filename: %d items\n"
                                + "• Safe mode: Creates new copies in Pictures/PhotosX0R_Restored, writes DateTimeOriginal, and verifies readback (originals untouched).%s",
                        scan.items.size(), preview.toString());
        if (scan.items.isEmpty()) {
            PhotosAuroraModal.showMessage(host,
                    PhotosI18n.t("Filename-to-EXIF Date Restorer", "Khôi Phục Ngày Chụp EXIF"),
                    PhotosI18n.t("No restorable filenames found in recent 120 items",
                            "Không thấy ảnh nào có ngày trong tên (120 ảnh gần nhất)"),
                    body, false,
                    PhotosI18n.t("Close", "Đóng"), null, null, null, null, null);
            return;
        }
        PhotosAuroraModal.showMessage(host,
                PhotosI18n.t("Filename-to-EXIF Date Restorer", "Khôi Phục Ngày Chụp EXIF"),
                PhotosI18n.t("Fix wrong dates on Zalo / Messenger / Telegram downloads",
                        "Sửa lỗi nhảy ngày cho ảnh tải từ Zalo / Messenger / Telegram"),
                body, false,
                PhotosI18n.t("Restore to Copies", "Ghi EXIF (Bản sao)"), () -> showRestorePicker(host, scan.items),
                PhotosI18n.t("Close", "Đóng"), null, null, null);
    }

    private static void showRestorePicker(Activity host, List<RestorableItem> items) {
        int cap = Math.min(items.size(), 50);
        String[] labels = new String[cap];
        boolean[] checked = new boolean[cap];
        for (int i = 0; i < cap; i++) {
            RestorableItem it = items.get(i);
            labels[i] = it.displayName + " (" + it.exifDate + ")";
            checked[i] = i < 20;
        }
        PhotosAuroraModal.showMultiChoice(host,
                PhotosI18n.t("Select items to restore", "Chọn ảnh để ghi EXIF bản sao"),
                PhotosI18n.t("Originals are never modified or deleted", "Ảnh gốc được giữ nguyên 100%"),
                labels, checked,
                PhotosI18n.t("Write EXIF Copies", "Ghi bản sao"), selected -> {
                    List<RestorableItem> chosen = new ArrayList<>();
                    for (int i = 0; i < cap; i++) {
                        if (selected[i]) chosen.add(items.get(i));
                    }
                    if (chosen.isEmpty()) return;
                    Toast.makeText(host,
                            PhotosI18n.t("Restoring EXIF to " + chosen.size() + " copies...",
                                    "Đang ghi EXIF cho " + chosen.size() + " bản sao..."),
                            Toast.LENGTH_SHORT).show();
                    new Thread(() -> {
                        int[] counts = writeExifCopies(host.getApplicationContext(), chosen);
                        host.runOnUiThread(() -> {
                            if (host.isFinishing() || host.isDestroyed()) return;
                            String msg = PhotosI18n.isVietnamese()
                                    ? String.format(Locale.US,
                                            "• Thành công (đã kiểm chứng DateTimeOriginal): %d\n• Thất bại / Định dạng không hỗ trợ ghi EXIF: %d\n• Thư mục lưu: Pictures/PhotosX0R_Restored",
                                            counts[0], counts[1])
                                    : String.format(Locale.US,
                                            "• Succeeded (DateTimeOriginal verified): %d\n• Failed / Unsupported EXIF format: %d\n• Output folder: Pictures/PhotosX0R_Restored",
                                            counts[0], counts[1]);
                            PhotosAuroraModal.showMessage(host,
                                    PhotosI18n.t("EXIF Restore Complete", "Hoàn Tất Khôi Phục EXIF"),
                                    PhotosI18n.t("Original files remain untouched", "Ảnh gốc vẫn còn nguyên vẹn"),
                                    msg, false,
                                    PhotosI18n.t("Done", "Xong"), null, null, null, null, null);
                        });
                    }, "PhotosX0R-ExifRestore").start();
                });
    }

    private static int[] writeExifCopies(Context ctx, List<RestorableItem> items) {
        int ok = 0;
        int fail = 0;
        ContentResolver cr = ctx.getContentResolver();
        for (RestorableItem item : items) {
            Uri outUri = null;
            try {
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.MediaColumns.DISPLAY_NAME, "EXIF_" + item.displayName);
                cv.put(MediaStore.MediaColumns.MIME_TYPE, item.mimeType != null ? item.mimeType : "image/jpeg");
                if (Build.VERSION.SDK_INT >= 29) {
                    cv.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/PhotosX0R_Restored");
                    cv.put(MediaStore.MediaColumns.IS_PENDING, 1);
                }
                outUri = cr.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
                if (outUri == null) {
                    fail++;
                    continue;
                }
                try (InputStream in = cr.openInputStream(item.uri);
                     OutputStream out = cr.openOutputStream(outUri)) {
                    if (in == null || out == null) {
                        throw new IllegalStateException("Stream unavailable");
                    }
                    byte[] buf = new byte[16384];
                    int n;
                    while ((n = in.read(buf)) != -1) {
                        out.write(buf, 0, n);
                    }
                }
                try (ParcelFileDescriptor pfd = cr.openFileDescriptor(outUri, "rw")) {
                    if (pfd == null) throw new IllegalStateException("FD unavailable");
                    ExifInterface exif = new ExifInterface(pfd.getFileDescriptor());
                    exif.setAttribute(ExifInterface.TAG_DATETIME_ORIGINAL, item.exifDate);
                    exif.setAttribute(ExifInterface.TAG_DATETIME_DIGITIZED, item.exifDate);
                    exif.setAttribute(ExifInterface.TAG_DATETIME, item.exifDate);
                    exif.saveAttributes();
                }
                String verified = null;
                try (ParcelFileDescriptor pfdCheck = cr.openFileDescriptor(outUri, "r")) {
                    if (pfdCheck != null) {
                        verified = new ExifInterface(pfdCheck.getFileDescriptor())
                                .getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL);
                    }
                }
                if (!item.exifDate.equals(verified)) {
                    throw new IllegalStateException("EXIF readback mismatch");
                }
                if (Build.VERSION.SDK_INT >= 29) {
                    ContentValues done = new ContentValues();
                    done.put(MediaStore.MediaColumns.IS_PENDING, 0);
                    cr.update(outUri, done, null, null);
                }
                PhotosHooks.recordHit("filename_exif_restored");
                ok++;
            } catch (Throwable ignored) {
                fail++;
                if (outUri != null) {
                    try {
                        cr.delete(outUri, null, null);
                    } catch (Throwable ignoredDel) {
                    }
                }
            }
        }
        return new int[]{ok, fail};
    }

    private static RestorableScanResult scanRestorableMedia(Context ctx, int limit) {
        RestorableScanResult res = new RestorableScanResult();
        if (ctx == null) {
            res.queryFailed = true;
            return res;
        }
        try (Cursor c = ctx.getContentResolver().query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                new String[]{MediaStore.MediaColumns._ID, MediaStore.MediaColumns.DISPLAY_NAME, MediaStore.MediaColumns.MIME_TYPE},
                null, null, MediaStore.MediaColumns.DATE_MODIFIED + " DESC")) {
            if (c == null) {
                res.queryFailed = true;
                return res;
            }
            int scanned = 0;
            while (c.moveToNext() && scanned < limit) {
                scanned++;
                long id = c.getLong(0);
                String name = c.getString(1);
                String mime = c.getString(2);
                String parsed = parseExifDateFromFilename(name);
                if (parsed != null) {
                    Uri uri = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id);
                    res.items.add(new RestorableItem(uri, name != null ? name : ("img_" + id), mime, parsed));
                }
            }
        } catch (Throwable ignored) {
            res.queryFailed = true;
        }
        return res;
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

    public static String buildNasPingUrl(String rawUrl, String mode) {
        if (!isAllowedLanOrHttpsEndpoint(rawUrl)) return null;
        String base = rawUrl.trim();
        while (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        if ("immich".equals(mode)) {
            return base.endsWith("/ping") ? base : (base + "/api/server/ping");
        }
        return base + "/";
    }

    public static final class NasProbeResult {
        public final boolean reachable;
        public final int httpCode;
        public final long latencyMs;
        public final String message;

        NasProbeResult(boolean reachable, int httpCode, long latencyMs, String message) {
            this.reachable = reachable;
            this.httpCode = httpCode;
            this.latencyMs = latencyMs;
            this.message = message;
        }
    }

    public static NasProbeResult probeNasEndpoint(String rawUrl, String mode) {
        String pingUrl = buildNasPingUrl(rawUrl, mode);
        if (pingUrl == null) {
            return new NasProbeResult(false, -1, 0L, "Invalid or disallowed endpoint (HTTPS or private LAN only)");
        }
        long start = System.currentTimeMillis();
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(pingUrl).openConnection();
            conn.setRequestMethod("webdav".equals(mode) ? "OPTIONS" : "GET");
            conn.setConnectTimeout(4000);
            conn.setReadTimeout(4000);
            conn.setInstanceFollowRedirects(false);
            int code = conn.getResponseCode();
            long elapsed = Math.max(0L, System.currentTimeMillis() - start);
            boolean ok = code >= 200 && code < 400 || ("webdav".equals(mode) && code == 401);
            return new NasProbeResult(ok, code, elapsed, "HTTP " + code + " (" + elapsed + " ms)");
        } catch (Throwable t) {
            long elapsed = Math.max(0L, System.currentTimeMillis() - start);
            return new NasProbeResult(false, -1, elapsed, t.getClass().getSimpleName() + ": " + (t.getMessage() != null ? t.getMessage() : "unreachable"));
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    public static void openNasBridgeDialog(Activity host) {
        if (host == null) return;
        String endpoint = PhotosSettings.getNasEndpointUrl();
        String mode = PhotosSettings.getNasMode();
        boolean valid = isAllowedLanOrHttpsEndpoint(endpoint);
        String body = PhotosI18n.t(
                "Protocol: " + mode + "\nEndpoint: " + (endpoint.isEmpty() ? "(not set)" : endpoint)
                        + "\nValidation: " + (valid ? "valid HTTPS / private LAN" : "missing or disallowed")
                        + "\nTap 'Test Connection' to ping your server (no automatic upload).",
                "Giao thức: " + mode + "\nĐịa chỉ: " + (endpoint.isEmpty() ? "(chưa nhập)" : endpoint)
                        + "\nKiểm tra: " + (valid ? "hợp lệ (HTTPS / LAN nội bộ)" : "thiếu hoặc không hợp lệ")
                        + "\nBấm 'Kiểm tra kết nối' để ping máy chủ (không tự động tải ảnh).");
        PhotosAuroraModal.showMessage(host,
                PhotosI18n.t("Immich & WebDAV Bridge", "Cầu Nối Immich & WebDAV"),
                PhotosI18n.t("Configure & ping your private NAS", "Cấu hình & kiểm tra kết nối NAS riêng"),
                body, false,
                PhotosI18n.t("Edit URL", "Nhập địa chỉ"),
                () -> PhotosAuroraModal.showInput(host,
                        PhotosI18n.t("NAS Endpoint URL", "Địa chỉ máy chủ NAS"),
                        PhotosI18n.t("HTTPS or private LAN (192.168.x.x / 10.x.x.x / .local)",
                                "Chỉ nhận HTTPS hoặc LAN nội bộ (192.168.x.x / 10.x.x.x / .local)"),
                        "https://photos.example.com", endpoint,
                        InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI, 256,
                        PhotosI18n.t("Save", "Lưu"), val -> {
                            String trimmed = val != null ? val.trim() : "";
                            if (!trimmed.isEmpty() && !isAllowedLanOrHttpsEndpoint(trimmed)) {
                                Toast.makeText(host,
                                        PhotosI18n.t("Blocked: use HTTPS or private LAN IP",
                                                "Từ chối: chỉ cho phép HTTPS hoặc IP LAN nội bộ"),
                                        Toast.LENGTH_SHORT).show();
                            } else {
                                PhotosSettings.setNasEndpointUrl(trimmed);
                            }
                            openNasBridgeDialog(host);
                        }),
                valid ? PhotosI18n.t("Test Connection", "Kiểm tra kết nối") : PhotosI18n.t("Switch Mode", "Đổi giao thức"),
                () -> {
                    if (!valid) {
                        PhotosSettings.setNasMode("immich".equals(mode) ? "webdav" : "immich");
                        openNasBridgeDialog(host);
                        return;
                    }
                    Toast.makeText(host, PhotosI18n.t("Pinging server...", "Đang kiểm tra kết nối..."), Toast.LENGTH_SHORT).show();
                    new Thread(() -> {
                        NasProbeResult res = probeNasEndpoint(endpoint, mode);
                        host.runOnUiThread(() -> {
                            if (host.isFinishing() || host.isDestroyed()) return;
                            PhotosAuroraModal.showMessage(host,
                                    PhotosI18n.t(res.reachable ? "Server Reachable" : "Connection Failed",
                                            res.reachable ? "Kết Nối Thành Công" : "Kết Nối Thất Bại"),
                                    mode.toUpperCase(Locale.US) + " • " + endpoint,
                                    res.message, false,
                                    PhotosI18n.t("Back", "Quay lại"), () -> openNasBridgeDialog(host),
                                    PhotosI18n.t("Close", "Đóng"), null, null, null);
                        });
                    }, "PhotosX0R-NasPing").start();
                },
                valid ? PhotosI18n.t("Switch Mode", "Đổi giao thức") : PhotosI18n.t("Close", "Đóng"),
                valid ? () -> {
                    PhotosSettings.setNasMode("immich".equals(mode) ? "webdav" : "immich");
                    openNasBridgeDialog(host);
                } : null);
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

    private static final class ExpiryScanResult {
        final List<Uri> uris = new ArrayList<>();
        final List<String> names = new ArrayList<>();
        long totalBytes;
        boolean queryFailed;
    }

    public static void openScreenshotExpiryDialog(Activity host) {
        if (host == null) return;
        int days = PhotosSettings.getScreenshotExpiryDays();
        new Thread(() -> {
            ExpiryScanResult scan = scanExpiredScreenshots(host.getApplicationContext(), days, 200);
            host.runOnUiThread(() -> {
                if (!host.isFinishing() && !host.isDestroyed()) showExpiry(host, days, scan);
            });
        }, "Photos-MediaSummary").start();
    }

    private static void showExpiry(Activity host, int days, ExpiryScanResult scan) {
        if (scan.queryFailed) {
            PhotosAuroraModal.showMessage(host,
                    PhotosI18n.t("Smart Screenshot & Receipt Expiry", "Dọn Ảnh Chụp Màn Hình Quá Hạn"),
                    PhotosI18n.t("MediaStore query failed", "Không thể truy vấn thư viện ảnh"),
                    PhotosI18n.t("Could not scan MediaStore for expired screenshots. Check permissions and retry.",
                            "Không đọc được MediaStore để lọc ảnh chụp màn hình. Kiểm tra quyền và thử lại."),
                    false,
                    PhotosI18n.t("Retry", "Thử lại"), () -> openScreenshotExpiryDialog(host),
                    PhotosI18n.t("Close", "Đóng"), null, null, null);
            return;
        }
        double mb = scan.totalBytes / (1024.0 * 1024.0);
        String body = PhotosI18n.isVietnamese()
                ? String.format(Locale.US,
                        "• Ngưỡng tự động lọc: Ảnh chụp màn hình / Hóa đơn cũ hơn %d ngày\n"
                                + "• Phát hiện quá hạn: %d tệp (%.1f MB có thể dọn)\n"
                                + "• An toàn tuyệt đối: Không bao giờ chạm vào DCIM/Camera; xóa qua Thùng rác hệ thống.",
                        days, scan.uris.size(), mb)
                : String.format(Locale.US,
                        "• Retention threshold: Screenshots / Receipts older than %d days\n"
                                + "• Expired items detected: %d items (%.1f MB reclaimable)\n"
                                + "• Safety guard: Never touches DCIM/Camera; moves safely to Android System Trash.",
                        days, scan.uris.size(), mb);
        if (scan.uris.isEmpty()) {
            PhotosAuroraModal.showMessage(host,
                    PhotosI18n.t("Smart Screenshot & Receipt Expiry", "Dọn Ảnh Chụp Màn Hình Quá Hạn"),
                    PhotosI18n.t("No expired screenshots or receipts found",
                            "Không có ảnh chụp màn hình hay hóa đơn quá hạn"),
                    body, false,
                    PhotosI18n.t("Cycle Days (7/14/30/90)", "Đổi số ngày (7/14/30/90)"),
                    () -> {
                        int next = days == 7 ? 14 : (days == 14 ? 30 : (days == 30 ? 90 : 7));
                        PhotosSettings.setScreenshotExpiryDays(next);
                        openScreenshotExpiryDialog(host);
                    },
                    PhotosI18n.t("Close", "Đóng"), null, null, null);
            return;
        }
        PhotosAuroraModal.showMessage(host,
                PhotosI18n.t("Smart Screenshot & Receipt Expiry", "Dọn Ảnh Chụp Màn Hình Quá Hạn"),
                PhotosI18n.t("Keep your gallery clean without touching Camera photos",
                        "Giữ thư viện gọn sạch, không đụng ảnh chụp Camera"),
                body, false,
                PhotosI18n.t("Review & Trash", "Duyệt & Xóa tạm"), () -> {
                    int cap = Math.min(scan.uris.size(), 100);
                    String[] labels = new String[cap];
                    boolean[] checked = new boolean[cap];
                    for (int i = 0; i < cap; i++) {
                        labels[i] = scan.names.get(i);
                        checked[i] = true;
                    }
                    PhotosAuroraModal.showMultiChoice(host,
                            PhotosI18n.t("Expired Screenshots & Receipts", "Ảnh Chụp Màn Hình & Hóa Đơn Quá Hạn"),
                            PhotosI18n.t("Selected items will move to 30-day System Trash",
                                    "Các mục đã chọn sẽ chuyển vào Thùng rác hệ thống 30 ngày"),
                            labels, checked,
                            PhotosI18n.t("Move to Trash", "Đưa vào Thùng rác"), selected -> {
                                List<Uri> toTrash = new ArrayList<>();
                                for (int i = 0; i < cap; i++) {
                                    if (selected[i]) toTrash.add(scan.uris.get(i));
                                }
                                if (!toTrash.isEmpty()) {
                                    PhotosStorageHygieneEngine.requestSystemTrash(host, toTrash);
                                }
                            });
                },
                PhotosI18n.t("Cycle Days (7/14/30/90)", "Đổi số ngày (7/14/30/90)"),
                () -> {
                    int next = days == 7 ? 14 : (days == 14 ? 30 : (days == 30 ? 90 : 7));
                    PhotosSettings.setScreenshotExpiryDays(next);
                    openScreenshotExpiryDialog(host);
                },
                PhotosI18n.t("Close", "Đóng"), null);
    }

    private static ExpiryScanResult scanExpiredScreenshots(Context ctx, int days, int limit) {
        ExpiryScanResult res = new ExpiryScanResult();
        if (ctx == null) {
            res.queryFailed = true;
            return res;
        }
        long now = System.currentTimeMillis();
        String[] proj = Build.VERSION.SDK_INT >= 29
                ? new String[]{MediaStore.MediaColumns._ID, MediaStore.MediaColumns.DISPLAY_NAME, MediaStore.MediaColumns.DATE_MODIFIED, MediaStore.MediaColumns.SIZE, MediaStore.MediaColumns.RELATIVE_PATH}
                : new String[]{MediaStore.MediaColumns._ID, MediaStore.MediaColumns.DISPLAY_NAME, MediaStore.MediaColumns.DATE_MODIFIED, MediaStore.MediaColumns.SIZE};
        try (Cursor c = ctx.getContentResolver().query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI, proj, null, null, MediaStore.MediaColumns.DATE_MODIFIED + " ASC")) {
            if (c == null) {
                res.queryFailed = true;
                return res;
            }
            int scanned = 0;
            while (c.moveToNext() && scanned < limit) {
                scanned++;
                long id = c.getLong(0);
                String name = c.getString(1);
                long modSec = c.getLong(2);
                long sz = c.getLong(3);
                String rel = Build.VERSION.SDK_INT >= 29 ? c.getString(4) : "";
                if (isScreenshotOrReceiptCandidate(name, rel) && isOlderThanDays(modSec, now, days)) {
                    res.uris.add(ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id));
                    res.names.add(name != null ? name : ("item_" + id));
                    res.totalBytes += Math.max(0L, sz);
                }
            }
        } catch (Throwable ignored) {
            res.queryFailed = true;
        }
        return res;
    }
}
