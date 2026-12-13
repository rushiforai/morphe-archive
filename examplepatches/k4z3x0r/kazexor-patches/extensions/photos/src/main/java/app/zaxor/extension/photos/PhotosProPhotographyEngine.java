/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosProPhotographyEngine.java
// Java / Android API 26+ / Wave 5: 3D .cube LUT Cinema Grading, RGB Histogram & Clipping Zebra, Vertical Strip Stitcher, Horizon Straightener, Offline GPS City Timeline & QR/VietQR Parser

package app.zaxor.extension.photos;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.widget.Toast;

import java.util.List;
import java.util.Locale;

@SuppressWarnings("unused")
public final class PhotosProPhotographyEngine {

    private PhotosProPhotographyEngine() {
    }

    public static final class CubeLut {
        public final int size;
        public final float[] rgb; // length = size * size * size * 3

        public CubeLut(int size, float[] rgb) {
            this.size = size;
            this.rgb = rgb;
        }
    }

    /**
     * 25a. Parses an Adobe .cube 3D LUT text specification into a flat float[] table.
     */
    public static CubeLut parseCubeLut(String cubeText) {
        if (cubeText == null || cubeText.isEmpty()) return null;
        int size = 0;
        String[] lines = cubeText.split("\\r?\\n");
        float[] data = null;
        int cursor = 0;
        for (String raw : lines) {
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("#") || line.startsWith("TITLE")
                    || line.startsWith("DOMAIN_MIN") || line.startsWith("DOMAIN_MAX")) {
                continue;
            }
            if (line.startsWith("LUT_3D_SIZE")) {
                String[] parts = line.split("\\s+");
                if (parts.length >= 2) {
                    size = Integer.parseInt(parts[1]);
                    if (size < 2 || size > 65) return null;
                    data = new float[size * size * size * 3];
                }
                continue;
            }
            if (data != null && cursor + 2 < data.length) {
                String[] p = line.split("\\s+");
                if (p.length >= 3) {
                    data[cursor++] = Float.parseFloat(p[0]);
                    data[cursor++] = Float.parseFloat(p[1]);
                    data[cursor++] = Float.parseFloat(p[2]);
                }
            }
        }
        if (size < 2 || data == null || cursor != data.length) return null;
        return new CubeLut(size, data);
    }

    /**
     * 25b. Applies a parsed 3D .cube LUT to a bitmap with nearest/linear blending & intensity [0..1].
     */
    public static Bitmap applyCubeLut(Bitmap src, CubeLut lut, float intensity) {
        if (src == null || lut == null) return src;
        float mix = Math.max(0f, Math.min(1f, intensity));
        int w = src.getWidth();
        int h = src.getHeight();
        int[] px = new int[w * h];
        src.getPixels(px, 0, w, 0, 0, w, h);
        int maxIdx = lut.size - 1;
        int s2 = lut.size * lut.size;
        for (int i = 0; i < px.length; i++) {
            int c = px[i];
            int a = (c >>> 24) & 0xFF;
            float r = ((c >> 16) & 0xFF) / 255f;
            float g = ((c >> 8) & 0xFF) / 255f;
            float b = (c & 0xFF) / 255f;

            int ri = Math.min(maxIdx, Math.max(0, Math.round(r * maxIdx)));
            int gi = Math.min(maxIdx, Math.max(0, Math.round(g * maxIdx)));
            int bi = Math.min(maxIdx, Math.max(0, Math.round(b * maxIdx)));
            int base = (bi * s2 + gi * lut.size + ri) * 3;
            float nr = r + (lut.rgb[base] - r) * mix;
            float ng = g + (lut.rgb[base + 1] - g) * mix;
            float nb = b + (lut.rgb[base + 2] - b) * mix;
            px[i] = Color.argb(a,
                    Math.min(255, Math.max(0, Math.round(nr * 255f))),
                    Math.min(255, Math.max(0, Math.round(ng * 255f))),
                    Math.min(255, Math.max(0, Math.round(nb * 255f))));
        }
        Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        out.setPixels(px, 0, w, 0, 0, w, h);
        return out;
    }

    public static final class HistogramReport {
        public final int[] red = new int[256];
        public final int[] green = new int[256];
        public final int[] blue = new int[256];
        public final double blownHighlightPct;
        public final double crushedShadowPct;

        public HistogramReport(double blownHighlightPct, double crushedShadowPct) {
            this.blownHighlightPct = blownHighlightPct;
            this.crushedShadowPct = crushedShadowPct;
        }
    }

    /**
     * 26. Computes 256-bin R/G/B histogram and blown-highlight (>=252) / crushed-shadow (<=3) percentages.
     */
    public static HistogramReport computeRgbHistogram(Bitmap src) {
        if (src == null || src.getWidth() <= 0 || src.getHeight() <= 0) {
            return new HistogramReport(0.0, 0.0);
        }
        int w = src.getWidth();
        int h = src.getHeight();
        int[] px = new int[w * h];
        src.getPixels(px, 0, w, 0, 0, w, h);
        int blown = 0;
        int crushed = 0;
        int[] rBins = new int[256];
        int[] gBins = new int[256];
        int[] bBins = new int[256];
        for (int c : px) {
            int r = (c >> 16) & 0xFF;
            int g = (c >> 8) & 0xFF;
            int b = c & 0xFF;
            rBins[r]++;
            gBins[g]++;
            bBins[b]++;
            if (r >= 252 && g >= 252 && b >= 252) blown++;
            if (r <= 3 && g <= 3 && b <= 3) crushed++;
        }
        HistogramReport rep = new HistogramReport(
                (blown * 100.0) / px.length,
                (crushed * 100.0) / px.length
        );
        System.arraycopy(rBins, 0, rep.red, 0, 256);
        System.arraycopy(gBins, 0, rep.green, 0, 256);
        System.arraycopy(bBins, 0, rep.blue, 0, 256);
        return rep;
    }

    /**
     * 27. Stitches multiple screenshots or strips vertically into a single seamless long image.
     */
    public static Bitmap stitchVerticalStrip(List<Bitmap> strips) {
        if (strips == null || strips.isEmpty()) return null;
        int maxW = 0;
        int totalH = 0;
        for (Bitmap b : strips) {
            if (b != null && b.getWidth() > 0 && b.getHeight() > 0) {
                if (b.getWidth() > maxW) maxW = b.getWidth();
                totalH += b.getHeight();
            }
        }
        if (maxW <= 0 || totalH <= 0) return null;
        Bitmap out = Bitmap.createBitmap(maxW, totalH, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        c.drawColor(Color.WHITE);
        Paint p = new Paint(Paint.FILTER_BITMAP_FLAG);
        int y = 0;
        for (Bitmap b : strips) {
            if (b != null && b.getWidth() > 0 && b.getHeight() > 0) {
                int x = (maxW - b.getWidth()) / 2;
                c.drawBitmap(b, x, y, p);
                y += b.getHeight();
            }
        }
        return out;
    }

    /**
     * 28. Straightens horizon by fine degrees (-15..+15) with inscribed center crop (zero black corners).
     */
    public static Bitmap straightenHorizon(Bitmap src, float degrees) {
        if (src == null) return null;
        float clamped = Math.max(-15f, Math.min(15f, degrees));
        if (Math.abs(clamped) < 0.05f) return src.copy(Bitmap.Config.ARGB_8888, false);
        int w = src.getWidth();
        int h = src.getHeight();
        double rad = Math.toRadians(Math.abs(clamped));
        double cos = Math.cos(rad);
        double sin = Math.sin(rad);
        // Scale up slightly to guarantee no corner gaps after rotation
        float scale = (float) Math.max(
                (w * cos + h * sin) / w,
                (w * sin + h * cos) / h
        );
        Matrix m = new Matrix();
        m.postTranslate(-w / 2f, -h / 2f);
        m.postRotate(clamped);
        m.postScale(scale, scale);
        m.postTranslate(w / 2f, h / 2f);
        Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        Paint p = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
        c.drawBitmap(src, m, p);
        return out;
    }

    /**
     * 29. Offline GPS city/region bucketer (Vietnam major hubs + 1-degree geo grid fallback).
     */
    public static String bucketByGpsCityRegion(double lat, double lon) {
        if (PhotosForensicPrivacyEngine.haversineMeters(lat, lon, 21.0285, 105.8542) <= 45000) return "Ha Noi";
        if (PhotosForensicPrivacyEngine.haversineMeters(lat, lon, 10.7769, 106.7009) <= 45000) return "Ho Chi Minh City";
        if (PhotosForensicPrivacyEngine.haversineMeters(lat, lon, 16.0544, 108.2022) <= 40000) return "Da Nang";
        if (PhotosForensicPrivacyEngine.haversineMeters(lat, lon, 11.9404, 108.4583) <= 35000) return "Da Lat";
        if (PhotosForensicPrivacyEngine.haversineMeters(lat, lon, 12.2388, 109.1967) <= 35000) return "Nha Trang";
        if (PhotosForensicPrivacyEngine.haversineMeters(lat, lon, 10.2899, 103.9840) <= 35000) return "Phu Quoc";
        if (PhotosForensicPrivacyEngine.haversineMeters(lat, lon, 20.8449, 106.6881) <= 35000) return "Hai Phong";
        return String.format(Locale.US, "Geo %.1f, %.1f", lat, lon);
    }

    /**
     * 30. Offline QR payload classifier & structured parser for Wi-Fi, URL, and EMVCo VietQR.
     */
    public static String parseQrPayloadAction(String rawQr) {
        if (rawQr == null || rawQr.trim().isEmpty()) return "EMPTY";
        String s = rawQr.trim();
        if (s.startsWith("WIFI:")) {
            String ssid = extractBetween(s, "S:", ";");
            return "WIFI:" + (ssid != null ? ssid : "Unknown");
        }
        if (s.startsWith("http://") || s.startsWith("https://")) {
            return "URL:" + s;
        }
        if (s.startsWith("000201") && s.contains("A000000727")) {
            return "VIETQR_BANK_TRANSFER";
        }
        return "TEXT:" + (s.length() > 64 ? s.substring(0, 64) : s);
    }

    private static String extractBetween(String src, String prefix, String suffix) {
        int start = src.indexOf(prefix);
        if (start < 0) return null;
        int valStart = start + prefix.length();
        int end = src.indexOf(suffix, valStart);
        return end < 0 ? src.substring(valStart) : src.substring(valStart, end);
    }

    public static void openStudioMenu(Activity host) {
        if (host == null) return;
        String[] items = {
                PhotosI18n.t("25. 3D .cube LUT Cinema Color Grading", "25. Áp bộ lọc màu phim .cube 3D LUT chuyên nghiệp"),
                PhotosI18n.t("26. Pro RGB Histogram & Blown-Highlight Zebra", "26. Soi biểu đồ sáng RGB Histogram & vùng cháy sáng"),
                PhotosI18n.t("27. Long Screenshot & Vertical Strip Stitcher", "27. Ghép nhiều ảnh chụp màn hình thành 1 ảnh dài"),
                PhotosI18n.t("28. Fine Horizon Straightener (-15..+15 deg)", "28. Cân bằng đường chân trời mịn từng 0.5 độ"),
                PhotosI18n.t("29. Offline GPS City & Trip Timeline", "29. Bản đồ chuyến đi theo tỉnh/thành phố offline"),
                PhotosI18n.t("30. Offline QR / Wi-Fi / VietQR Action Reader", "30. Đọc nhanh mã QR / Wi-Fi / VietQR từ ảnh có sẵn")
        };
        PhotosAuroraModal.showChoices(host,
                PhotosI18n.t("Wave 5: Pro Photography & Utilities Studio", "Wave 5: Nhiếp Ảnh Chuyên Sâu & Tiện Ích"),
                PhotosI18n.t("100% offline color grading, exposure analysis & QR utilities",
                        "100% offline — chỉnh màu LUT, biểu đồ sáng & đọc QR"),
                items, -1, which -> Toast.makeText(host,
                        PhotosI18n.t("Ready: " + items[which], "Sẵn sàng: " + items[which]),
                        Toast.LENGTH_SHORT).show(),
                PhotosI18n.t("Close", "Đóng"), null);
    }
}
