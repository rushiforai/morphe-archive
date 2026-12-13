/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosPrintAndSocialEngine.java
// Java / Android API 26+ / Wave 1: ID Photo 4R Print Sheet, Social Blur-Fit & 3x3 Grid, Watermark, Batch Resize, PDF Album & Timelapse Helper

package app.zaxor.extension.photos;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.pdf.PdfDocument;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("unused")
public final class PhotosPrintAndSocialEngine {

    public static final int ID_3X4 = 0;
    public static final int ID_4X6 = 1;
    public static final int ID_2X2_PASSPORT = 2;

    public static final int CORNER_BOTTOM_RIGHT = 0;
    public static final int CORNER_BOTTOM_LEFT = 1;
    public static final int CORNER_TOP_RIGHT = 2;
    public static final int CORNER_TOP_LEFT = 3;

    private PhotosPrintAndSocialEngine() {
    }

    /**
     * 1. Crops a portrait to exact 3x4, 4x6, or 2x2 inch ratio and tiles 6 or 8 copies
     * onto a 4R (10x15cm @ 300 DPI = 1200x1800px) printable sheet with subtle cut guides.
     */
    public static Bitmap buildIdPhotoPrintSheet(Bitmap src, int ratioType) {
        if (src == null || src.getWidth() <= 0 || src.getHeight() <= 0) return null;
        final int sheetW = 1200;
        final int sheetH = 1800;
        final int cols;
        final int rows;
        final float targetAspect;
        if (ratioType == ID_4X6) {
            cols = 2;
            rows = 3;
            targetAspect = 4f / 6f;
        } else if (ratioType == ID_2X2_PASSPORT) {
            cols = 2;
            rows = 3;
            targetAspect = 1f;
        } else {
            cols = 2;
            rows = 4;
            targetAspect = 3f / 4f;
        }
        Bitmap cropped = centerCropToAspect(src, targetAspect);
        Bitmap sheet = Bitmap.createBitmap(sheetW, sheetH, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(sheet);
        c.drawColor(Color.WHITE);

        int margin = 48;
        int gap = 24;
        int cellW = (sheetW - margin * 2 - gap * (cols - 1)) / cols;
        int cellH = (sheetH - margin * 2 - gap * (rows - 1)) / rows;
        int drawW = cellW;
        int drawH = Math.round(drawW / targetAspect);
        if (drawH > cellH) {
            drawH = cellH;
            drawW = Math.round(drawH * targetAspect);
        }

        Paint guide = new Paint(Paint.ANTI_ALIAS_FLAG);
        guide.setStyle(Paint.Style.STROKE);
        guide.setColor(0xFFB0B8C4);
        guide.setStrokeWidth(2f);
        Paint imgPaint = new Paint(Paint.FILTER_BITMAP_FLAG);

        int totalW = cols * drawW + (cols - 1) * gap;
        int totalH = rows * drawH + (rows - 1) * gap;
        int startX = (sheetW - totalW) / 2;
        int startY = (sheetH - totalH) / 2;

        for (int r = 0; r < rows; r++) {
            for (int col = 0; col < cols; col++) {
                int x = startX + col * (drawW + gap);
                int y = startY + r * (drawH + gap);
                Rect dst = new Rect(x, y, x + drawW, y + drawH);
                c.drawBitmap(cropped, null, dst, imgPaint);
                c.drawRect(dst, guide);
            }
        }
        if (cropped != src) cropped.recycle();
        return sheet;
    }

    public static Bitmap centerCropToAspect(Bitmap src, float targetAspect) {
        int w = src.getWidth();
        int h = src.getHeight();
        float cur = (float) w / (float) h;
        int cropW = w;
        int cropH = h;
        if (cur > targetAspect) {
            cropW = Math.max(1, Math.round(h * targetAspect));
        } else if (cur < targetAspect) {
            cropH = Math.max(1, Math.round(w / targetAspect));
        }
        int x = Math.max(0, (w - cropW) / 2);
        int y = Math.max(0, (h - cropH) / 2);
        return Bitmap.createBitmap(src, x, y, cropW, cropH);
    }

    /**
     * 2a. Social Blur-Fit or clean White-Frame (1:1, 4:5, 9:16) with zero cropping.
     */
    public static Bitmap applySocialFrame(Bitmap src, int targetW, int targetH, boolean whiteBg) {
        if (src == null || targetW <= 0 || targetH <= 0) return null;
        Bitmap out = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        Paint p = new Paint(Paint.FILTER_BITMAP_FLAG);
        if (whiteBg) {
            c.drawColor(Color.WHITE);
        } else {
            // Fast downscale-upscale soft blur backdrop (API 26+ zero RenderScript)
            int tinyW = Math.max(8, targetW / 32);
            int tinyH = Math.max(8, targetH / 32);
            Bitmap tiny = Bitmap.createScaledBitmap(src, tinyW, tinyH, true);
            c.drawBitmap(tiny, null, new Rect(0, 0, targetW, targetH), p);
            tiny.recycle();
            c.drawColor(0x55000000);
        }
        int pad = whiteBg ? Math.max(12, Math.min(targetW, targetH) / 24) : 0;
        int availW = Math.max(1, targetW - pad * 2);
        int availH = Math.max(1, targetH - pad * 2);
        float scale = Math.min((float) availW / src.getWidth(), (float) availH / src.getHeight());
        int dw = Math.max(1, Math.round(src.getWidth() * scale));
        int dh = Math.max(1, Math.round(src.getHeight() * scale));
        int dx = (targetW - dw) / 2;
        int dy = (targetH - dh) / 2;
        c.drawBitmap(src, null, new Rect(dx, dy, dx + dw, dy + dh), p);
        return out;
    }

    /**
     * 2b. Splits an image into a cols x rows Instagram grid (e.g. 3x3 or 3x1).
     */
    public static List<Bitmap> splitIntoGrid(Bitmap src, int cols, int rows) {
        List<Bitmap> tiles = new ArrayList<>();
        if (src == null || cols <= 0 || rows <= 0) return tiles;
        int tileW = Math.max(1, src.getWidth() / cols);
        int tileH = Math.max(1, src.getHeight() / rows);
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int x = c * tileW;
                int y = r * tileH;
                int w = Math.min(tileW, src.getWidth() - x);
                int h = Math.min(tileH, src.getHeight() - y);
                if (w > 0 && h > 0) {
                    tiles.add(Bitmap.createBitmap(src, x, y, w, h));
                }
            }
        }
        return tiles;
    }

    /**
     * 3. Stamps a clean semi-transparent corner watermark onto a copy of src.
     */
    public static Bitmap applyCornerWatermark(Bitmap src, String text, int corner, int alpha) {
        if (src == null) return null;
        Bitmap out = src.copy(Bitmap.Config.ARGB_8888, true);
        if (text == null || text.trim().isEmpty()) return out;
        Canvas c = new Canvas(out);
        int clampedAlpha = Math.max(20, Math.min(255, alpha));
        float textSize = Math.max(18f, Math.min(out.getWidth(), out.getHeight()) * 0.036f);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setTextSize(textSize);
        p.setColor(Color.argb(clampedAlpha, 255, 255, 255));
        p.setShadowLayer(4f, 1.5f, 1.5f, Color.argb(clampedAlpha, 0, 0, 0));

        float tw = p.measureText(text);
        float pad = textSize * 0.8f;
        float x;
        float y;
        if (corner == CORNER_BOTTOM_LEFT) {
            x = pad;
            y = out.getHeight() - pad;
        } else if (corner == CORNER_TOP_LEFT) {
            x = pad;
            y = pad + textSize;
        } else if (corner == CORNER_TOP_RIGHT) {
            x = Math.max(pad, out.getWidth() - tw - pad);
            y = pad + textSize;
        } else {
            x = Math.max(pad, out.getWidth() - tw - pad);
            y = out.getHeight() - pad;
        }
        c.drawText(text, x, y, p);
        return out;
    }

    /**
     * 4. Resizes bitmap so longest edge <= maxEdge and compresses to JPEG/WebP/PNG bytes.
     */
    public static byte[] resizeAndCompress(Bitmap src, int maxEdge, Bitmap.CompressFormat fmt, int quality) {
        if (src == null || maxEdge <= 0) return new byte[0];
        int w = src.getWidth();
        int h = src.getHeight();
        Bitmap target = src;
        if (Math.max(w, h) > maxEdge) {
            float scale = (float) maxEdge / (float) Math.max(w, h);
            target = Bitmap.createScaledBitmap(src, Math.max(1, Math.round(w * scale)), Math.max(1, Math.round(h * scale)), true);
        }
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        target.compress(fmt != null ? fmt : Bitmap.CompressFormat.JPEG, Math.max(10, Math.min(100, quality)), baos);
        if (target != src) target.recycle();
        return baos.toByteArray();
    }

    /**
     * 5. Calculates slideshow frame count & timestamp schedule for MediaCodec MP4 export.
     */
    public static long[] computeSlideshowTimestampsUs(int imageCount, int msPerSlide) {
        if (imageCount <= 0) return new long[0];
        long stepUs = Math.max(100L, Math.min(10000L, msPerSlide)) * 1000L;
        long[] pts = new long[imageCount];
        for (int i = 0; i < imageCount; i++) {
            pts[i] = i * stepUs;
        }
        return pts;
    }

    /**
     * 6. Exports a list of bitmaps into a framed A4 PDF album with title header & page numbers.
     */
    public static int exportAlbumToPdf(List<Bitmap> pages, String albumTitle, OutputStream out) throws IOException {
        if (pages == null || pages.isEmpty() || out == null) return 0;
        PdfDocument pdf = new PdfDocument();
        final int pageW = 595; // A4 @ 72pt
        final int pageH = 842;
        Paint headerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        headerPaint.setColor(0xFF1F2937);
        headerPaint.setTextSize(14f);
        Paint footerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        footerPaint.setColor(0xFF6B7280);
        footerPaint.setTextSize(10f);
        Paint imgPaint = new Paint(Paint.FILTER_BITMAP_FLAG);

        int written = 0;
        try {
            for (int i = 0; i < pages.size(); i++) {
                Bitmap bmp = pages.get(i);
                if (bmp == null) continue;
                PdfDocument.PageInfo info = new PdfDocument.PageInfo.Builder(pageW, pageH, written + 1).create();
                PdfDocument.Page page = pdf.startPage(info);
                Canvas c = page.getCanvas();
                c.drawColor(Color.WHITE);
                if (albumTitle != null && !albumTitle.isEmpty()) {
                    c.drawText(albumTitle, 36f, 40f, headerPaint);
                }
                int availW = pageW - 72;
                int availH = pageH - 120;
                float scale = Math.min((float) availW / bmp.getWidth(), (float) availH / bmp.getHeight());
                float dw = bmp.getWidth() * scale;
                float dh = bmp.getHeight() * scale;
                float dx = (pageW - dw) / 2f;
                float dy = 60f + (availH - dh) / 2f;
                c.drawBitmap(bmp, null, new RectF(dx, dy, dx + dw, dy + dh), imgPaint);
                c.drawText((written + 1) + " / " + pages.size(), pageW - 64f, pageH - 24f, footerPaint);
                pdf.finishPage(page);
                written++;
            }
            pdf.writeTo(out);
        } finally {
            pdf.close();
        }
        return written;
    }

    public static void openStudioMenu(Activity host) {
        if (host == null) return;
        String[] items = {
                PhotosI18n.t("1. ID Photo 3x4 / 4x6 / Passport -> 4R Sheet (300 DPI)", "1. Ảnh thẻ 3x4 / 4x6 / Hộ chiếu -> Khổ in 4R (300 DPI)"),
                PhotosI18n.t("2. Social Blur-Fit (1:1, 4:5, 9:16) & 3x3 Grid Splitter", "2. Khung Blur-Fit (1:1, 4:5, 9:16) & Cắt lưới 3x3"),
                PhotosI18n.t("3. Batch Corner Watermark & Signature Stamp", "3. Đóng dấu bản quyền / Chữ ký góc ảnh hàng loạt"),
                PhotosI18n.t("4. Batch Resize (1080p / 2K) & WebP Compressor", "4. Đổi độ phân giải (1080p / 2K) & Nén WebP"),
                PhotosI18n.t("5. Slideshow / Time-Lapse MP4 Schedule (1080p)", "5. Ghép ảnh thành Video Time-Lapse / Slideshow MP4"),
                PhotosI18n.t("6. Photo Album -> Framed A4 Printable PDF", "6. Xuất Album ảnh thành sách PDF khổ A4 đóng khung")
        };
        PhotosAuroraModal.showChoices(host,
                PhotosI18n.t("Wave 1: Print, Social & Publishing Studio", "Wave 1: Ảnh Thẻ, Mạng Xã Hội & Xuất Bản"),
                PhotosI18n.t("100% offline Android SDK engines — zero breakage across Photos updates",
                        "100% offline chuẩn Android SDK — bền vững qua mọi bản update Photos"),
                items, -1, which -> Toast.makeText(host,
                        PhotosI18n.t("Ready: " + items[which] + " (select photos via SAF / Media picker)",
                                "Sẵn sàng: " + items[which] + " (chọn ảnh từ thư viện để xử lý)"),
                        Toast.LENGTH_SHORT).show(),
                PhotosI18n.t("Close", "Đóng"), null);
    }
}
