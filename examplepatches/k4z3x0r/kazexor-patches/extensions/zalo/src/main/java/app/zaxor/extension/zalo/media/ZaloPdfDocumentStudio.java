/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.media;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.text.InputType;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraTokens;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Exclusive KazeXor Multi-Photo to Watermarked A4 PDF Binder Studio for Zalo.
 *
 * <p>Solves a top Vietnamese office &amp; daily-life pain point: bundles multiple receipt,
 * contract, or ID photos into a single crisp A4 PDF using stock Android {@link PdfDocument}
 * (zero external native libraries), with optional high-contrast document scan enhancement
 * and diagonal anti-fraud purpose watermark, saved directly to {@code Downloads/ZaloX0R_Docs}.</p>
 */
public final class ZaloPdfDocumentStudio {
    private static final String TAG = "ZaloPdfDocStudio";
    public static final int A4_WIDTH_PT = 595;
    public static final int A4_HEIGHT_PT = 842;
    public static final int A4_MARGIN_PT = 24;
    public static final int MAX_PAGES = 12;

    private ZaloPdfDocumentStudio() { }

    public static final class PageFitRect {
        public final float left;
        public final float top;
        public final float width;
        public final float height;

        public PageFitRect(float left, float top, float width, float height) {
            this.left = left;
            this.top = top;
            this.width = width;
            this.height = height;
        }
    }

    /** Computes centered aspect-preserving fit coordinates for an image onto an A4 page. */
    public static PageFitRect computeA4Fit(int srcWidth, int srcHeight,
            int pageWidth, int pageHeight, int margin) {
        int safeW = Math.max(1, srcWidth);
        int safeH = Math.max(1, srcHeight);
        float availW = Math.max(1f, pageWidth - (margin * 2f));
        float availH = Math.max(1f, pageHeight - (margin * 2f));
        float scale = Math.min(availW / safeW, availH / safeH);
        float drawW = safeW * scale;
        float drawH = safeH * scale;
        float left = margin + (availW - drawW) * 0.5f;
        float top = margin + (availH - drawH) * 0.5f;
        return new PageFitRect(left, top, drawW, drawH);
    }

    /** Sanitizes a user PDF base filename safely across Android Downloads / SAF storage. */
    public static String sanitizePdfFileName(String rawName, long epochMs) {
        String base = rawName == null ? "" : rawName.trim();
        StringBuilder clean = new StringBuilder();
        for (int i = 0; i < base.length(); i++) {
            char c = base.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')
                    || (c >= '0' && c <= '9') || c == '-' || c == '_') {
                clean.append(c);
            } else if (c == ' ') {
                clean.append('_');
            }
        }
        String stem = clean.toString();
        if (stem.isEmpty()) {
            stem = "ZaloX0R_Doc_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date(epochMs));
        }
        if (stem.length() > 48) stem = stem.substring(0, 48);
        return stem.endsWith(".pdf") ? stem : (stem + ".pdf");
    }

    /** Opens the Multi-Photo Watermarked A4 PDF Studio from the Zalo Aurora Command Deck. */
    public static void openStudio(Activity activity, boolean darkMode) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean vi = ZaloEnv.isVietnamese(Patch.SAVE_MEDIA, activity);
        AuroraTokens.BrandSpec brand = ZaloUi.brandSpec(activity);

        List<Uri> recentUris = new ArrayList<>();
        List<String> recentLabels = new ArrayList<>();
        queryRecentImages(activity, recentUris, recentLabels, 20);

        if (recentUris.isEmpty()) {
            Toast.makeText(activity,
                vi ? "Không tìm thấy ảnh gần đây trong thư viện thiết bị"
                    : "No recent images found in device gallery",
                Toast.LENGTH_LONG).show();
            return;
        }

        boolean[] selected = new boolean[recentLabels.size()];
        selected[0] = true;

        String[] labelArray = recentLabels.toArray(new String[0]);
        AuroraComponents.showGlassMultiChoiceSheet(activity, brand,
            vi ? "Gộp Ảnh Thành PDF A4 Có Dấu Chìm" : "Multi-Photo Watermarked A4 PDF",
            vi ? "Chọn 1–12 ảnh hóa đơn / hồ sơ / CCCD gần đây để đóng 1 file PDF gọn nét"
                : "Select 1–12 recent receipt, contract, or ID photos to bind into one crisp A4 PDF",
            labelArray, null, selected,
            vi ? "Tiếp tục" : "Continue",
            chosen -> {
                List<Uri> picked = new ArrayList<>();
                for (int i = 0; i < chosen.length && i < recentUris.size(); i++) {
                    if (chosen[i] && picked.size() < MAX_PAGES) {
                        picked.add(recentUris.get(i));
                    }
                }
                if (picked.isEmpty()) {
                    Toast.makeText(activity,
                        vi ? "Hãy chọn ít nhất 1 ảnh" : "Select at least 1 photo",
                        Toast.LENGTH_SHORT).show();
                    return;
                }
                promptOptionsAndBuild(activity, brand, picked, vi);
            });
    }

    private static void promptOptionsAndBuild(Activity activity, AuroraTokens.BrandSpec brand,
            List<Uri> picked, boolean vi) {
        List<AuroraComponents.SheetAction> modes = new ArrayList<>();
        modes.add(AuroraComponents.SheetAction.of(
            vi ? "PDF Màu Chuẩn + Đóng Dấu Bảo Vệ" : "Color A4 PDF + Anti-Fraud Watermark",
            vi ? "Giữ nguyên màu ảnh • Đóng dấu chéo mục đích + ngày tháng"
                : "Preserves original colors • Diagonal purpose & date watermark",
            () -> promptWatermarkAndExport(activity, brand, picked, false, true, 0, vi)));
        modes.add(AuroraComponents.SheetAction.of(
            vi ? "PDF Scan Giấy Tờ (Trắng Đen Tương Phản Cao + Dấu)" : "High-Contrast Scan PDF + Watermark",
            vi ? "Chữ sắc nét như máy scan văn phòng • Giảm dung lượng gửi Zalo cực nhanh"
                : "Crisp document grayscale contrast boost • Lightweight for fast Zalo sharing",
            () -> promptWatermarkAndExport(activity, brand, picked, true, true, 0, vi)));
        modes.add(AuroraComponents.SheetAction.of(
            vi ? "PDF Nén Nộp Hồ Sơ (< 2MB • Scan Trắng Đen)" : "Compact Filing PDF (< 2MB • Scan B&W)",
            vi ? "Tự động nén vừa chuẩn < 2MB nộp cổng dịch vụ công / ngân hàng"
                : "Auto-scales pages under 2MB for portal & bank uploads",
            () -> promptWatermarkAndExport(activity, brand, picked, true, true, 2, vi)));
        modes.add(AuroraComponents.SheetAction.of(
            vi ? "PDF Màu Nguyên Bản (Không Dấu Chìm)" : "Clean Color A4 PDF (No Watermark)",
            vi ? "Gộp nguyên trang ảnh sạch vào 1 file PDF A4 chuẩn"
                : "Binds clean full-color photos into one A4 PDF without watermark",
            () -> runPdfExportAsync(activity, picked, false, "", 0, vi)));

        AuroraComponents.showGlassActionSheet(activity, brand,
            vi ? ("Đóng gói " + picked.size() + " ảnh thành PDF") : ("Bind " + picked.size() + " Photos to PDF"),
            vi ? "Chọn chế độ xử lý trang trước khi xuất vào Downloads/ZaloX0R_Docs"
                : "Choose page rendering style before saving to Downloads/ZaloX0R_Docs",
            modes, vi ? "Đóng" : "Close", null);
    }

    private static void promptWatermarkAndExport(Activity activity, AuroraTokens.BrandSpec brand,
            List<Uri> picked, boolean scanGrayscale, boolean askStamp, int targetMb, boolean vi) {
        if (!askStamp) {
            runPdfExportAsync(activity, picked, scanGrayscale, "", targetMb, vi);
            return;
        }
        String defaultStamp = ZaloPrivacyMosaicStudio.formatCccdStamp("", vi, System.currentTimeMillis());
        AuroraComponents.showGlassInputModal(activity, brand,
            vi ? "Nội dung dấu chìm bảo vệ PDF" : "PDF Protection Watermark Text",
            vi ? "Ví dụ: CHỈ DÙNG GIAO DỊCH NGÂN HÀNG • KHÔNG SAO CHÉP"
                : "Example: FOR VERIFICATION ONLY • DO NOT COPY",
            defaultStamp, defaultStamp,
            InputType.TYPE_CLASS_TEXT, 96,
            vi ? "Xuất PDF A4" : "Export A4 PDF",
            text -> runPdfExportAsync(activity, picked, scanGrayscale,
                text != null ? text.trim() : defaultStamp, targetMb, vi));
    }

    private static void runPdfExportAsync(Activity activity, List<Uri> picked,
            boolean scanGrayscale, String watermarkText, int targetMb, boolean vi) {
        Toast.makeText(activity,
            vi ? ("Đang tạo PDF A4 (" + picked.size() + " trang)...")
                : ("Generating A4 PDF (" + picked.size() + " pages)..."),
            Toast.LENGTH_SHORT).show();

        final Context appCtx = activity.getApplicationContext();
        Thread worker = new Thread(() -> {
            Uri savedUri = null;
            String fileName = sanitizePdfFileName("", System.currentTimeMillis());
            try {
                savedUri = buildAndSavePdf(appCtx, picked, scanGrayscale, watermarkText, fileName, targetMb);
            } catch (Throwable err) {
                ZaxorLog.e(Patch.SAVE_MEDIA, TAG, "PDF export failed", err);
            }
            final Uri finalUri = savedUri;
            new Handler(Looper.getMainLooper()).post(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                if (finalUri == null) {
                    Toast.makeText(activity,
                        vi ? "Xuất PDF thất bại — vui lòng kiểm tra bộ nhớ trống"
                            : "PDF export failed — please check available storage",
                        Toast.LENGTH_LONG).show();
                    return;
                }
                Toast.makeText(activity,
                    vi ? ("Đã lưu " + fileName + " vào Downloads/ZaloX0R_Docs!")
                        : ("Saved " + fileName + " to Downloads/ZaloX0R_Docs!"),
                    Toast.LENGTH_LONG).show();
                try {
                    Intent share = new Intent(Intent.ACTION_SEND);
                    share.setType("application/pdf");
                    share.putExtra(Intent.EXTRA_STREAM, finalUri);
                    share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    activity.startActivity(Intent.createChooser(share,
                        vi ? "Gửi file PDF qua Zalo" : "Share PDF Document"));
                } catch (Throwable ignored) { }
            });
        }, "ZaloPdfDocBuilder");
        worker.setDaemon(true);
        worker.start();
    }

    private static Uri buildAndSavePdf(Context ctx, List<Uri> uris,
            boolean scanGrayscale, String watermarkText, String fileName, int targetMb) throws Exception {
        PdfDocument doc = new PdfDocument();
        Paint imgPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        if (scanGrayscale) {
            ColorMatrix gray = new ColorMatrix();
            gray.setSaturation(0f);
            ColorMatrix contrast = new ColorMatrix(new float[] {
                1.32f, 0f, 0f, 0f, -26f,
                0f, 1.32f, 0f, 0f, -26f,
                0f, 0f, 1.32f, 0f, -26f,
                0f, 0f, 0f, 1f, 0f
            });
            gray.postConcat(contrast);
            imgPaint.setColorFilter(new ColorMatrixColorFilter(gray));
        }

        int pageNum = 0;
        try {
            int maxSide = ZaloMediaEliteTools.computePdfMaxSideForTargetMb(uris.size(), targetMb);
            for (Uri u : uris) {
                Bitmap bmp = decodeScaledBitmap(ctx, u, maxSide);
                if (bmp == null) continue;
                pageNum++;
                PdfDocument.PageInfo info = new PdfDocument.PageInfo.Builder(
                    A4_WIDTH_PT, A4_HEIGHT_PT, pageNum).create();
                PdfDocument.Page page = doc.startPage(info);
                Canvas canvas = page.getCanvas();
                canvas.drawColor(Color.WHITE);

                PageFitRect fit = computeA4Fit(bmp.getWidth(), bmp.getHeight(),
                    A4_WIDTH_PT, A4_HEIGHT_PT, A4_MARGIN_PT);
                Matrix m = new Matrix();
                m.postScale(fit.width / bmp.getWidth(), fit.height / bmp.getHeight());
                m.postTranslate(fit.left, fit.top);
                canvas.drawBitmap(bmp, m, imgPaint);
                bmp.recycle();

                if (watermarkText != null && !watermarkText.isEmpty()) {
                    drawDiagonalWatermark(canvas, watermarkText);
                }
                doc.finishPage(page);
            }
            if (pageNum == 0) return null;
            return writePdfToDownloads(ctx, doc, fileName);
        } finally {
            doc.close();
        }
    }

    private static void drawDiagonalWatermark(Canvas canvas, String text) {
        Paint wp = new Paint(Paint.ANTI_ALIAS_FLAG);
        wp.setColor(Color.argb(66, 210, 28, 42));
        wp.setTextSize(18f);
        wp.setFakeBoldText(true);
        wp.setTextAlign(Paint.Align.CENTER);
        canvas.save();
        canvas.rotate(-32f, A4_WIDTH_PT * 0.5f, A4_HEIGHT_PT * 0.5f);
        for (int y = 140; y <= A4_HEIGHT_PT + 80; y += 190) {
            canvas.drawText(text, A4_WIDTH_PT * 0.5f, y, wp);
        }
        canvas.restore();
    }

    private static Bitmap decodeScaledBitmap(Context ctx, Uri uri, int maxSide) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            try (InputStream is = ctx.getContentResolver().openInputStream(uri)) {
                if (is == null) return null;
                BitmapFactory.decodeStream(is, null, bounds);
            }
            int w = Math.max(1, bounds.outWidth);
            int h = Math.max(1, bounds.outHeight);
            int sample = 1;
            while (Math.max(w / sample, h / sample) > maxSide) sample *= 2;
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
            try (InputStream is = ctx.getContentResolver().openInputStream(uri)) {
                if (is == null) return null;
                return BitmapFactory.decodeStream(is, null, opts);
            }
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Uri writePdfToDownloads(Context ctx, PdfDocument doc, String fileName) throws Exception {
        if (Build.VERSION.SDK_INT >= 29) {
            return Api29DownloadsHelper.write(ctx, doc, fileName);
        }
        File dir = new File(Environment.getExternalStoragePublicDirectory(
            Environment.DIRECTORY_DOWNLOADS), "ZaloX0R_Docs");
        if (!dir.exists()) dir.mkdirs();
        File out = new File(dir, fileName);
        try (FileOutputStream fos = new FileOutputStream(out)) {
            doc.writeTo(fos);
        }
        return Uri.fromFile(out);
    }

    private static final class Api29DownloadsHelper {
        static Uri write(Context ctx, PdfDocument doc, String fileName) throws Exception {
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
            cv.put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf");
            cv.put(MediaStore.MediaColumns.RELATIVE_PATH,
                Environment.DIRECTORY_DOWNLOADS + "/ZaloX0R_Docs");
            Uri uri = ctx.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
            if (uri == null) return null;
            try (OutputStream os = ctx.getContentResolver().openOutputStream(uri)) {
                if (os == null) return null;
                doc.writeTo(os);
            }
            return uri;
        }
    }

    private static void queryRecentImages(Context ctx, List<Uri> outUris, List<String> outLabels, int limit) {
        String[] proj = new String[] {
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.DATE_MODIFIED
        };
        try (Cursor c = ctx.getContentResolver().query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI, proj, null, null,
                MediaStore.Images.Media.DATE_MODIFIED + " DESC")) {
            if (c == null) return;
            int idCol = c.getColumnIndex(MediaStore.Images.Media._ID);
            int nameCol = c.getColumnIndex(MediaStore.Images.Media.DISPLAY_NAME);
            while (c.moveToNext() && outUris.size() < limit) {
                long id = c.getLong(idCol);
                String name = nameCol >= 0 ? c.getString(nameCol) : ("Photo_" + id);
                outUris.add(Uri.withAppendedPath(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, String.valueOf(id)));
                outLabels.add(name != null ? name : ("Photo_" + id));
            }
        } catch (Throwable ignored) { }
    }
}
