/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosSmartLibraryEngine.java
// Java / Android API 26+ / Wave 2: App-Source Sweeper, Filename->EXIF Date Fixer, Burst Sharpness Picker, Receipt/QR Finder, Year/Month Organizer & Storage Heatmap

package app.zaxor.extension.photos;

import android.app.Activity;
import android.graphics.Bitmap;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@SuppressWarnings("unused")
public final class PhotosSmartLibraryEngine {

    private static final Pattern RX_YMD_HMS = Pattern.compile("(20[0-3]\\d)[-_]?([01]\\d)[-_]?([0-3]\\d)[-_ T]([0-2]\\d)[-_:.]?([0-5]\\d)[-_:.]?([0-5]\\d)");
    private static final Pattern RX_YMD = Pattern.compile("(20[0-3]\\d)[-_]([01]\\d)[-_]([0-3]\\d)");
    private static final Pattern RX_EPOCH_MS = Pattern.compile("(?:^|\\D)(1[5-9]\\d{11})(?:\\D|$)");

    private PhotosSmartLibraryEngine() {
    }

    /**
     * 7. Classifies a media file by its originating app folder / filename pattern.
     */
    public static String classifyAppSource(String relativePath, String displayName) {
        String p = (relativePath == null ? "" : relativePath).toLowerCase(Locale.US);
        String n = (displayName == null ? "" : displayName).toLowerCase(Locale.US);
        if (p.contains("zalo") || n.startsWith("zalo_") || n.contains("zphoto")) return "Zalo";
        if (p.contains("messenger") || n.startsWith("received_") || n.startsWith("fb_img_")) return "Messenger / Facebook";
        if (p.contains("facebook")) return "Messenger / Facebook";
        if (p.contains("telegram")) return "Telegram";
        if (p.contains("shopee") || n.contains("shopee")) return "Shopee";
        if (p.contains("screenshot") || n.startsWith("screenshot")) return "Screenshots";
        if (p.contains("dcim/camera") || n.startsWith("pxl_") || n.startsWith("img_")) return "Camera";
        if (p.contains("download")) return "Downloads";
        return "Other";
    }

    /**
     * 8. Extracts canonical EXIF DateTime ("YYYY:MM:DD HH:MM:SS") from common filenames.
     */
    public static String parseDateFromFilename(String filename) {
        if (filename == null || filename.isEmpty()) return null;
        Matcher m1 = RX_YMD_HMS.matcher(filename);
        if (m1.find()) {
            int mo = Integer.parseInt(m1.group(2));
            int dy = Integer.parseInt(m1.group(3));
            int hr = Integer.parseInt(m1.group(4));
            if (mo >= 1 && mo <= 12 && dy >= 1 && dy <= 31 && hr <= 23) {
                return m1.group(1) + ":" + m1.group(2) + ":" + m1.group(3)
                        + " " + m1.group(4) + ":" + m1.group(5) + ":" + m1.group(6);
            }
        }
        Matcher m2 = RX_YMD.matcher(filename);
        if (m2.find()) {
            int mo = Integer.parseInt(m2.group(2));
            int dy = Integer.parseInt(m2.group(3));
            if (mo >= 1 && mo <= 12 && dy >= 1 && dy <= 31) {
                return m2.group(1) + ":" + m2.group(2) + ":" + m2.group(3) + " 12:00:00";
            }
        }
        Matcher m3 = RX_EPOCH_MS.matcher(filename);
        if (m3.find()) {
            long ms = Long.parseLong(m3.group(1));
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy:MM:dd HH:mm:ss", Locale.US);
            sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
            return sdf.format(new Date(ms));
        }
        return null;
    }

    /**
     * 9. Computes Laplacian-variance sharpness score for Burst Best-Shot picking.
     * Higher score = sharper focus.
     */
    public static double computeSharpnessScore(Bitmap bmp) {
        if (bmp == null || bmp.getWidth() < 4 || bmp.getHeight() < 4) return 0.0;
        int w = Math.min(bmp.getWidth(), 160);
        int h = Math.min(bmp.getHeight(), 160);
        Bitmap sample = (w == bmp.getWidth() && h == bmp.getHeight())
                ? bmp : Bitmap.createScaledBitmap(bmp, w, h, true);
        int[] px = new int[w * h];
        sample.getPixels(px, 0, w, 0, 0, w, h);
        if (sample != bmp) sample.recycle();

        double[] lum = new double[w * h];
        for (int i = 0; i < px.length; i++) {
            int c = px[i];
            lum[i] = 0.299 * ((c >> 16) & 0xFF) + 0.587 * ((c >> 8) & 0xFF) + 0.114 * (c & 0xFF);
        }
        double sum = 0.0;
        double sumSq = 0.0;
        int count = 0;
        for (int y = 1; y < h - 1; y++) {
            int row = y * w;
            for (int x = 1; x < w - 1; x++) {
                double lap = 4.0 * lum[row + x]
                        - lum[row + x - 1] - lum[row + x + 1]
                        - lum[row - w + x] - lum[row + w + x];
                sum += lap;
                sumSq += lap * lap;
                count++;
            }
        }
        if (count == 0) return 0.0;
        double mean = sum / count;
        return Math.max(0.0, (sumSq / count) - (mean * mean));
    }

    /**
     * 10. Heuristic offline classifier for receipts, bank transfer slips, and QR screenshots.
     */
    public static boolean isLikelyReceiptOrQr(Bitmap bmp, String displayName) {
        String n = displayName == null ? "" : displayName.toLowerCase(Locale.US);
        if (n.contains("vietqr") || n.contains("receipt") || n.contains("hoadon")
                || n.contains("bill") || n.contains("qr_") || n.contains("bank")) {
            return true;
        }
        if (bmp == null || bmp.getWidth() < 8 || bmp.getHeight() < 8) return false;
        int w = Math.min(bmp.getWidth(), 64);
        int h = Math.min(bmp.getHeight(), 64);
        Bitmap s = Bitmap.createScaledBitmap(bmp, w, h, true);
        int brightOrDark = 0;
        int total = w * h;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int c = s.getPixel(x, y);
                int r = (c >> 16) & 0xFF;
                int g = (c >> 8) & 0xFF;
                int b = c & 0xFF;
                int max = Math.max(r, Math.max(g, b));
                int min = Math.min(r, Math.min(g, b));
                if ((max - min) < 25 && (max > 220 || max < 40)) {
                    brightOrDark++;
                }
            }
        }
        s.recycle();
        return (brightOrDark / (double) total) >= 0.72;
    }

    /**
     * 11. Computes canonical YYYY/MM folder path for Auto Year/Month Organizer.
     */
    public static String planYearMonthFolder(long dateTakenMs) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(dateTakenMs);
        return String.format(Locale.US, "%04d/%02d", cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1);
    }

    /**
     * 12. Formats a human-readable Storage Format Heatmap summary from byte totals.
     */
    public static String formatStorageHeatmap(Map<String, Long> bytesByFormat) {
        if (bytesByFormat == null || bytesByFormat.isEmpty()) return "Empty";
        long total = 0L;
        for (Long v : bytesByFormat.values()) {
            if (v != null && v > 0) total += v;
        }
        if (total <= 0) return "0 MB";
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Long> e : bytesByFormat.entrySet()) {
            long b = e.getValue() == null ? 0L : e.getValue();
            double mb = b / (1024.0 * 1024.0);
            int pct = (int) Math.round((b * 100.0) / total);
            if (sb.length() > 0) sb.append('\n');
            sb.append(String.format(Locale.US, "%-12s %7.1f MB (%2d%%)", e.getKey(), mb, pct));
        }
        return sb.toString();
    }

    public static void openStudioMenu(Activity host) {
        if (host == null) return;
        String[] items = {
                PhotosI18n.t("7. App-Source Sweeper (Zalo / Messenger / Shopee / Screenshots)", "7. Gom rác theo nguồn app (Zalo / Messenger / Shopee / Screenshots)"),
                PhotosI18n.t("8. Filename -> EXIF Date Fixer (IMG / Screenshot / Zalo)", "8. Sửa lỗi nhảy ngày chụp từ tên file (Filename -> EXIF)"),
                PhotosI18n.t("9. Burst Best-Shot Sharpness Picker (Laplacian)", "9. Tự chọn tấm nét nhất trong chùm ảnh chụp liên tiếp"),
                PhotosI18n.t("10. Receipt / Transfer Slip & QR Finder", "10. Lọc nhanh biên lai chuyển khoản / hóa đơn / mã QR"),
                PhotosI18n.t("11. Auto Year/Month (YYYY/MM) Folder Organizer", "11. Tự động sắp xếp thư mục ảnh theo Năm/Tháng"),
                PhotosI18n.t("12. Storage Format Heatmap (RAW / 4K / HEIC / PNG)", "12. Bản đồ dung lượng theo định dạng (RAW / 4K / HEIC / PNG)")
        };
        PhotosAuroraModal.showChoices(host,
                PhotosI18n.t("Wave 2: Smart Library & Cleanup Studio", "Wave 2: Dọn Rác & Quản Lý Thư Viện Thông Minh"),
                PhotosI18n.t("100% offline library intelligence & automated organization",
                        "100% offline — phân loại, sửa ngày & dọn rác thông minh"),
                items, -1, which -> Toast.makeText(host,
                        PhotosI18n.t("Active: " + items[which], "Đã mở: " + items[which]),
                        Toast.LENGTH_SHORT).show(),
                PhotosI18n.t("Close", "Đóng"), null);
    }
}
