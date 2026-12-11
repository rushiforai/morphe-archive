/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosDocumentPdfEngine.java
// Java / Android API 26+ / Offline 4-Corner Perspective Rectifier (Matrix.setPolyToPoly) & Multi-Page PDF Studio

package app.zaxor.extension.photos;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Pure Android SDK offline Document / CCCD Scanner &amp; Multi-Page PDF Studio (zero OpenCV bloat):
 * <ul>
 *   <li>4-corner interactive perspective rectification via {@link Matrix#setPolyToPoly}.</li>
 *   <li>Document cleanup {@link ColorMatrix} modes: Original, Crisp Whiteboard, High-Contrast B&amp;W.</li>
 *   <li>Multi-page A4 PDF assembly and 2-Up Front+Back ID Card on single A4 page via built-in
 *       {@link PdfDocument}, saved cleanly to {@code Downloads/PhotosX0R}.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class PhotosDocumentPdfEngine {

    public static final int FILTER_ORIGINAL = 0;
    public static final int FILTER_CRISP_DOC = 1;
    public static final int FILTER_BW_CONTRAST = 2;

    public static final int A4_WIDTH_PT = 595;
    public static final int A4_HEIGHT_PT = 842;
    private static final int MAX_DOC_SIDE_PX = 1800;

    private PhotosDocumentPdfEngine() {
    }

    /**
     * Pure deterministic destination dimension estimator from a 4-corner normalized quad
     * {@code [tlX, tlY, trX, trY, brX, brY, blX, blY]} and source image dimensions.
     */
    public static int[] computeRectifiedDimensions(int srcW, int srcH, float[] normQuad8, int maxSidePx) {
        if (srcW <= 0 || srcH <= 0 || normQuad8 == null || normQuad8.length < 8) {
            return new int[]{Math.max(1, srcW), Math.max(1, srcH)};
        }
        double topW = Math.hypot((normQuad8[2] - normQuad8[0]) * srcW, (normQuad8[3] - normQuad8[1]) * srcH);
        double botW = Math.hypot((normQuad8[4] - normQuad8[6]) * srcW, (normQuad8[5] - normQuad8[7]) * srcH);
        double leftH = Math.hypot((normQuad8[6] - normQuad8[0]) * srcW, (normQuad8[7] - normQuad8[1]) * srcH);
        double rightH = Math.hypot((normQuad8[4] - normQuad8[2]) * srcW, (normQuad8[5] - normQuad8[3]) * srcH);
        int w = Math.max(64, (int) Math.round(Math.max(topW, botW)));
        int h = Math.max(64, (int) Math.round(Math.max(leftH, rightH)));
        int cap = Math.max(256, maxSidePx);
        int longest = Math.max(w, h);
        if (longest > cap) {
            double s = (double) cap / (double) longest;
            w = Math.max(64, (int) Math.round(w * s));
            h = Math.max(64, (int) Math.round(h * s));
        }
        return new int[]{w, h};
    }

    /**
     * Builds the {@link ColorMatrix} float[20] coefficients for document readability enhancement.
     */
    public static float[] buildDocumentColorMatrix(int filterMode) {
        if (filterMode == FILTER_CRISP_DOC) {
            float c = 1.38f;
            float t = (-0.5f * c + 0.5f) * 255f + 16f;
            return new float[]{
                    c, 0f, 0f, 0f, t,
                    0f, c, 0f, 0f, t,
                    0f, 0f, c, 0f, t,
                    0f, 0f, 0f, 1f, 0f
            };
        }
        if (filterMode == FILTER_BW_CONTRAST) {
            float c = 1.85f;
            float t = (-0.5f * c + 0.5f) * 255f + 22f;
            return new float[]{
                    0.299f * c, 0.587f * c, 0.114f * c, 0f, t,
                    0.299f * c, 0.587f * c, 0.114f * c, 0f, t,
                    0.299f * c, 0.587f * c, 0.114f * c, 0f, t,
                    0f, 0f, 0f, 1f, 0f
            };
        }
        return new float[]{
                1f, 0f, 0f, 0f, 0f,
                0f, 1f, 0f, 0f, 0f,
                0f, 0f, 1f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
        };
    }

    /**
     * Applies 4-corner perspective rectification via {@link Matrix#setPolyToPoly} + document filter.
     */
    public static Bitmap rectifyDocument(Bitmap src, float[] normQuad8, int filterMode) {
        if (src == null || src.getWidth() <= 0 || src.getHeight() <= 0) return null;
        float[] q = (normQuad8 != null && normQuad8.length >= 8)
                ? normQuad8
                : new float[]{0f, 0f, 1f, 0f, 1f, 1f, 0f, 1f};
        int srcW = src.getWidth();
        int srcH = src.getHeight();
        int[] dims = computeRectifiedDimensions(srcW, srcH, q, MAX_DOC_SIDE_PX);
        int outW = dims[0];
        int outH = dims[1];

        float[] srcPts = {
                q[0] * srcW, q[1] * srcH,
                q[2] * srcW, q[3] * srcH,
                q[4] * srcW, q[5] * srcH,
                q[6] * srcW, q[7] * srcH
        };
        float[] dstPts = {
                0f, 0f,
                outW, 0f,
                outW, outH,
                0f, outH
        };

        Matrix m = new Matrix();
        if (!m.setPolyToPoly(srcPts, 0, dstPts, 0, 4)) {
            return Bitmap.createScaledBitmap(src, outW, outH, true);
        }
        Bitmap out = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        canvas.drawColor(Color.WHITE);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        if (filterMode != FILTER_ORIGINAL) {
            paint.setColorFilter(new ColorMatrixColorFilter(new ColorMatrix(buildDocumentColorMatrix(filterMode))));
        }
        canvas.drawBitmap(src, m, paint);
        PhotosHooks.recordHit("doc_perspective_rectified");
        return out;
    }

    /**
     * Assembles 1..N bitmaps into a clean metadata-free A4 PDF byte array using {@link PdfDocument}.
     * When {@code twoUpIdCardSheet} is true, places 2 images vertically per A4 sheet (ideal for
     * front &amp; back CCCD / ID card scans).
     */
    public static byte[] buildPdfBytes(List<Bitmap> pages, boolean twoUpIdCardSheet) {
        if (pages == null || pages.isEmpty()) return null;
        PdfDocument pdf = new PdfDocument();
        try {
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            int margin = 28;
            if (twoUpIdCardSheet) {
                int pageNum = 1;
                for (int i = 0; i < pages.size(); i += 2) {
                    PdfDocument.PageInfo info = new PdfDocument.PageInfo.Builder(A4_WIDTH_PT, A4_HEIGHT_PT, pageNum++).create();
                    PdfDocument.Page page = pdf.startPage(info);
                    Canvas c = page.getCanvas();
                    c.drawColor(Color.WHITE);
                    int slotH = (A4_HEIGHT_PT - margin * 3) / 2;
                    drawBitmapFit(c, pages.get(i), new RectF(margin, margin, A4_WIDTH_PT - margin, margin + slotH), paint);
                    if (i + 1 < pages.size()) {
                        drawBitmapFit(c, pages.get(i + 1),
                                new RectF(margin, margin * 2 + slotH, A4_WIDTH_PT - margin, A4_HEIGHT_PT - margin), paint);
                    }
                    pdf.finishPage(page);
                }
            } else {
                int pageNum = 1;
                for (Bitmap b : pages) {
                    if (b == null || b.isRecycled()) continue;
                    PdfDocument.PageInfo info = new PdfDocument.PageInfo.Builder(A4_WIDTH_PT, A4_HEIGHT_PT, pageNum++).create();
                    PdfDocument.Page page = pdf.startPage(info);
                    Canvas c = page.getCanvas();
                    c.drawColor(Color.WHITE);
                    drawBitmapFit(c, b, new RectF(margin, margin, A4_WIDTH_PT - margin, A4_HEIGHT_PT - margin), paint);
                    pdf.finishPage(page);
                }
            }
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            pdf.writeTo(bos);
            PhotosHooks.recordHit("doc_pdf_generated");
            return bos.toByteArray();
        } catch (Throwable e) {
            PhotosLogger.warn("PDF generation failed", e);
            return null;
        } finally {
            try {
                pdf.close();
            } catch (Throwable ignored) {
            }
        }
    }

    private static void drawBitmapFit(Canvas c, Bitmap b, RectF bounds, Paint p) {
        if (b == null || b.isRecycled()) return;
        float scale = Math.min(bounds.width() / b.getWidth(), bounds.height() / b.getHeight());
        float dw = b.getWidth() * scale;
        float dh = b.getHeight() * scale;
        float l = bounds.left + (bounds.width() - dw) * 0.5f;
        float t = bounds.top + (bounds.height() - dh) * 0.5f;
        c.drawBitmap(b, null, new RectF(l, t, l + dw, t + dh), p);
    }

    public static Uri saveDocumentToDownloads(Context ctx, byte[] bytes, String mime, String fileName) {
        if (ctx == null || bytes == null || bytes.length == 0) return null;
        if (Build.VERSION.SDK_INT >= 29) {
            return Api29DownloadsWriter.write(ctx, bytes, mime, fileName);
        }
        try {
            File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "PhotosX0R");
            if (!dir.exists() && !dir.mkdirs()) return null;
            File f = new File(dir, fileName);
            try (FileOutputStream fos = new FileOutputStream(f)) {
                fos.write(bytes);
            }
            return Uri.fromFile(f);
        } catch (Throwable e) {
            PhotosLogger.warn("Legacy Downloads write failed", e);
            return null;
        }
    }

    private static final class Api29DownloadsWriter {
        static Uri write(Context ctx, byte[] bytes, String mime, String fileName) {
            ContentResolver cr = ctx.getContentResolver();
            if (cr == null) return null;
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
            cv.put(MediaStore.MediaColumns.MIME_TYPE, mime);
            cv.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/PhotosX0R");
            cv.put(MediaStore.MediaColumns.IS_PENDING, 1);
            Uri uri = null;
            try {
                uri = cr.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
                if (uri == null) return null;
                try (OutputStream os = cr.openOutputStream(uri)) {
                    if (os == null) return null;
                    os.write(bytes);
                }
                ContentValues done = new ContentValues();
                done.put(MediaStore.MediaColumns.IS_PENDING, 0);
                cr.update(uri, done, null, null);
                return uri;
            } catch (Throwable e) {
                PhotosLogger.warn("API 29 Downloads write failed", e);
                if (uri != null) {
                    try {
                        cr.delete(uri, null, null);
                    } catch (Throwable ignored) {
                    }
                }
                return null;
            }
        }
    }

    public static void openDocumentScannerStudio(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        String[] items = {
                PhotosI18n.t("1. 4-Corner Perspective Scan \u2192 Flat JPEG / A4 PDF",
                        "1. Quét nắn 4 góc tài liệu \u2192 Ảnh phẳng / PDF A4"),
                PhotosI18n.t("2. Multi-Page Photos \u2192 Clean A4 PDF",
                        "2. Gom nhiều ảnh thành 1 tệp PDF A4 sạch"),
                PhotosI18n.t("3. 2-Up CCCD / ID Card (Front + Back on 1 A4 PDF)",
                        "3. Ghép 2 mặt CCCD / giấy tờ lên 1 trang PDF A4")
        };
        PhotosAuroraModal.showActions(activity,
                PhotosI18n.t("Document Scanner & PDF", "Quét tài liệu & Xuất PDF A4"),
                PhotosI18n.t("100% offline perspective warp & A4 PDF builder", "Nắn phẳng 4 góc & đóng gói PDF ngoại tuyến"),
                items, which -> {
                    if (activity instanceof PhotosSettingsActivity) {
                        ((PhotosSettingsActivity) activity).launchSafPickDocPhotos(which);
                    }
                });
    }

    public static void handlePickedDocumentUris(Activity activity, List<Uri> uris, int mode) {
        if (activity == null || uris == null || uris.isEmpty()) return;
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        if (mode == 0) {
            new Thread(() -> {
                Bitmap bmp = PhotosPrivacyStudioEngine.decodeBoundedBitmap(appCtx, uris.get(0), MAX_DOC_SIDE_PX);
                activity.runOnUiThread(() -> {
                    if (activity.isFinishing() || activity.isDestroyed()) {
                        if (bmp != null) bmp.recycle();
                        return;
                    }
                    if (bmp == null) {
                        Toast.makeText(activity, PhotosI18n.t("Unable to decode image", "Không giải mã được ảnh"),
                                Toast.LENGTH_LONG).show();
                        return;
                    }
                    showInteractivePerspectiveDialog(activity, bmp);
                });
            }, "PhotosX0R-DocLoad").start();
            return;
        }

        final boolean twoUp = (mode == 2);
        Toast.makeText(activity,
                PhotosI18n.t("Building clean A4 PDF (" + uris.size() + " pages)…",
                        "Đang dựng tệp PDF A4 sạch (" + uris.size() + " trang)…"),
                Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            List<Bitmap> loaded = new ArrayList<>();
            try {
                int cap = Math.min(uris.size(), 20);
                for (int i = 0; i < cap; i++) {
                    Bitmap b = PhotosPrivacyStudioEngine.decodeBoundedBitmap(appCtx, uris.get(i), 1600);
                    if (b != null) loaded.add(b);
                }
                byte[] pdf = buildPdfBytes(loaded, twoUp);
                String name = (twoUp ? "PhotosX0R_CCCD_2Up_" : "PhotosX0R_Scan_") + System.currentTimeMillis() + ".pdf";
                Uri saved = pdf != null ? saveDocumentToDownloads(appCtx, pdf, "application/pdf", name) : null;
                activity.runOnUiThread(() -> {
                    if (!activity.isFinishing() && !activity.isDestroyed()) {
                        Toast.makeText(activity,
                                saved != null
                                        ? PhotosI18n.t("Saved PDF to Downloads/PhotosX0R: " + name,
                                                "Đã lưu PDF vào Downloads/PhotosX0R: " + name)
                                        : PhotosI18n.t("PDF export failed", "Xuất PDF thất bại"),
                                Toast.LENGTH_LONG).show();
                    }
                });
            } finally {
                for (Bitmap b : loaded) {
                    if (b != null && !b.isRecycled()) b.recycle();
                }
            }
        }, "PhotosX0R-MultiPdf").start();
    }

    private static void showInteractivePerspectiveDialog(Activity activity, Bitmap source) {
        DisplayMetrics dm = activity.getResources().getDisplayMetrics();
        int pad = Math.round(10 * dm.density);
        final int[] filterRef = {FILTER_CRISP_DOC};

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);
        root.setBackgroundColor(0xFF0A0F1A);

        TextView hint = new TextView(activity);
        hint.setText(PhotosI18n.t(
                "Drag the 4 corner handles onto the document edges to rectify perspective.",
                "Kéo 4 chấm góc khớp 4 mép giấy tờ / CCCD để nắn thẳng phẳng lì."));
        hint.setTextColor(0xFFCBD5E1);
        hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        hint.setPadding(0, 0, 0, Math.round(6 * dm.density));
        root.addView(hint);

        final PerspectiveQuadView quadView = new PerspectiveQuadView(activity, source);
        int h = Math.max(Math.round(280 * dm.density), Math.min(Math.round(440 * dm.density), dm.heightPixels / 2));
        root.addView(quadView, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, h));

        final TextView filterBtn = new TextView(activity);
        filterBtn.setText(PhotosI18n.t("Filter: Crisp Document (Tap to switch)", "Bộ lọc: Tài Liệu Sắc Nét (Chạm đổi)"));
        filterBtn.setTextColor(Color.WHITE);
        filterBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        filterBtn.setTypeface(Typeface.DEFAULT_BOLD);
        filterBtn.setGravity(Gravity.CENTER);
        android.graphics.drawable.GradientDrawable fBg = new android.graphics.drawable.GradientDrawable();
        fBg.setColor(0xFF2563EB);
        fBg.setCornerRadius(12f * dm.density);
        filterBtn.setBackground(fBg);
        filterBtn.setPadding(pad, pad, pad, pad);
        filterBtn.setOnClickListener(v -> {
            filterRef[0] = (filterRef[0] + 1) % 3;
            String label;
            if (filterRef[0] == FILTER_ORIGINAL) {
                label = PhotosI18n.t("Filter: Original Color", "Bộ lọc: Màu gốc");
            } else if (filterRef[0] == FILTER_CRISP_DOC) {
                label = PhotosI18n.t("Filter: Crisp Document", "Bộ lọc: Tài liệu sắc nét");
            } else {
                label = PhotosI18n.t("Filter: High-Contrast B&W", "Bộ lọc: Đen trắng tương phản cao");
            }
            filterBtn.setText(label);
        });
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flp.topMargin = Math.round(8 * dm.density);
        root.addView(filterBtn, flp);

        android.app.Dialog dlg = PhotosAuroraModal.showCustomView(activity,
                PhotosI18n.t("4-Corner Perspective Scanner", "Nắn phẳng 4 góc tài liệu"),
                PhotosI18n.t("Drag corners to match document edges", "Kéo 4 chấm góc khớp 4 mép giấy tờ"),
                root,
                PhotosI18n.t("Export PDF", "Xuất PDF A4"), () -> {
                    float[] quad = quadView.copyQuad();
                    exportRectifiedAsync(activity, source, quad, filterRef[0], true);
                },
                PhotosI18n.t("Cancel", "Hủy"), () -> {
                    if (!source.isRecycled()) source.recycle();
                },
                PhotosI18n.t("Save JPG", "Lưu ảnh"), () -> {
                    float[] quad = quadView.copyQuad();
                    exportRectifiedAsync(activity, source, quad, filterRef[0], false);
                });
        if (dlg != null) {
            dlg.setOnCancelListener(d -> {
                if (!source.isRecycled()) source.recycle();
            });
        }
    }

    private static void exportRectifiedAsync(Activity activity, Bitmap source, float[] quad, int filterMode, boolean asPdf) {
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        new Thread(() -> {
            Bitmap rect = null;
            try {
                rect = rectifyDocument(source, quad, filterMode);
                if (rect == null) return;
                if (asPdf) {
                    List<Bitmap> single = new ArrayList<>();
                    single.add(rect);
                    byte[] pdf = buildPdfBytes(single, false);
                    String name = "PhotosX0R_Doc_" + System.currentTimeMillis() + ".pdf";
                    Uri saved = pdf != null ? saveDocumentToDownloads(appCtx, pdf, "application/pdf", name) : null;
                    activity.runOnUiThread(() -> Toast.makeText(activity,
                            saved != null
                                    ? PhotosI18n.t("Saved PDF: Downloads/PhotosX0R/" + name,
                                            "Đã lưu PDF: Downloads/PhotosX0R/" + name)
                                    : PhotosI18n.t("PDF save failed", "Lưu PDF thất bại"),
                            Toast.LENGTH_LONG).show());
                } else {
                    byte[] clean = PhotosPrivacyStudioEngine.compressAndScrubCleanJpeg(rect, 94);
                    String name = "PhotosX0R_Doc_" + System.currentTimeMillis() + ".jpg";
                    Uri saved = clean != null
                            ? PhotosMotionPhotoEngine.saveToPublicMediaStore(appCtx, clean, "image/jpeg", name, false)
                            : null;
                    activity.runOnUiThread(() -> Toast.makeText(activity,
                            saved != null
                                    ? PhotosI18n.t("Saved scanned image: " + name, "Đã lưu ảnh tài liệu phẳng: " + name)
                                    : PhotosI18n.t("Save failed", "Lưu thất bại"),
                            Toast.LENGTH_LONG).show());
                }
            } finally {
                if (rect != null && !rect.isRecycled()) rect.recycle();
                if (source != null && !source.isRecycled()) source.recycle();
            }
        }, "PhotosX0R-DocExport").start();
    }

    private static final class PerspectiveQuadView extends View {
        private final Bitmap bmp;
        private final float[] quad = {0.08f, 0.08f, 0.92f, 0.08f, 0.92f, 0.92f, 0.08f, 0.92f};
        private final RectF imgRect = new RectF();
        private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint handlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private int activeCorner = -1;

        PerspectiveQuadView(Context ctx, Bitmap bmp) {
            super(ctx);
            this.bmp = bmp;
            linePaint.setStyle(Paint.Style.STROKE);
            linePaint.setStrokeWidth(4f);
            linePaint.setColor(0xFF38BDF8);
            handlePaint.setStyle(Paint.Style.FILL);
            handlePaint.setColor(0xFFF59E0B);
        }

        float[] copyQuad() {
            float[] out = new float[8];
            System.arraycopy(quad, 0, out, 0, 8);
            return out;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            canvas.drawColor(0xFF000000);
            if (bmp == null || bmp.isRecycled() || getWidth() <= 0 || getHeight() <= 0) return;
            float scale = Math.min((float) getWidth() / bmp.getWidth(), (float) getHeight() / bmp.getHeight());
            float dw = bmp.getWidth() * scale;
            float dh = bmp.getHeight() * scale;
            float l = (getWidth() - dw) * 0.5f;
            float t = (getHeight() - dh) * 0.5f;
            imgRect.set(l, t, l + dw, t + dh);
            canvas.drawBitmap(bmp, null, imgRect, null);

            Path path = new Path();
            path.moveTo(imgRect.left + quad[0] * dw, imgRect.top + quad[1] * dh);
            path.lineTo(imgRect.left + quad[2] * dw, imgRect.top + quad[3] * dh);
            path.lineTo(imgRect.left + quad[4] * dw, imgRect.top + quad[5] * dh);
            path.lineTo(imgRect.left + quad[6] * dw, imgRect.top + quad[7] * dh);
            path.close();
            canvas.drawPath(path, linePaint);

            float r = 18f;
            for (int i = 0; i < 4; i++) {
                float cx = imgRect.left + quad[i * 2] * dw;
                float cy = imgRect.top + quad[i * 2 + 1] * dh;
                canvas.drawCircle(cx, cy, r, handlePaint);
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent ev) {
            if (imgRect.width() <= 1f || imgRect.height() <= 1f) return false;
            float x = Math.max(imgRect.left, Math.min(imgRect.right, ev.getX()));
            float y = Math.max(imgRect.top, Math.min(imgRect.bottom, ev.getY()));
            switch (ev.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                    activeCorner = findNearestCorner(x, y);
                    return activeCorner >= 0;
                case MotionEvent.ACTION_MOVE:
                    if (activeCorner >= 0) {
                        quad[activeCorner * 2] = (x - imgRect.left) / imgRect.width();
                        quad[activeCorner * 2 + 1] = (y - imgRect.top) / imgRect.height();
                        invalidate();
                        return true;
                    }
                    return false;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    activeCorner = -1;
                    return true;
                default:
                    return false;
            }
        }

        private int findNearestCorner(float x, float y) {
            int best = -1;
            double bestDist = 110.0;
            for (int i = 0; i < 4; i++) {
                float cx = imgRect.left + quad[i * 2] * imgRect.width();
                float cy = imgRect.top + quad[i * 2 + 1] * imgRect.height();
                double d = Math.hypot(x - cx, y - cy);
                if (d < bestDist) {
                    bestDist = d;
                    best = i;
                }
            }
            return best;
        }
    }
}
