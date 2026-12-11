/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosPrivacyStudioEngine.java
// Java / Android API 26+ / Offline Irreversible Pixel Mosaic, Solid Blackout & CCCD Purpose Watermark Studio

package app.zaxor.extension.photos;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.net.Uri;
import android.text.InputType;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * 100% offline privacy redaction &amp; anti-fraud watermark studio for Google Photos X0R:
 * <ul>
 *   <li><b>Irreversible Pixel Mosaic:</b> Averages exact RGB values per {@code NxN} block directly
 *       into the pixel buffer (zero Gaussian blur deconvolution risk) to redact IDs, plates,
 *       bank numbers, QR codes, or faces.</li>
 *   <li><b>Solid Blackout Brush:</b> Replaces selected regions with opaque {@code #000000} blocks.</li>
 *   <li><b>CCCD / Anti-Fraud Diagonal Purpose Watermark:</b> Stamps angled tiled text (e.g.
 *       "CHỈ DÙNG XÁC MINH NGÂN HÀNG — KHÔNG DÙNG VAY TÍN DỤNG • YYYY-MM-DD").</li>
 *   <li><b>Zero-EXIF Export &amp; 1-Tap Clean Share:</b> Scrubs output via {@link PhotosExifScrubber}
 *       and optionally shares directly through {@link PhotosCleanShareProvider}.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class PhotosPrivacyStudioEngine {

    public static final int MODE_MOSAIC = 0;
    public static final int MODE_BLACKOUT = 1;
    public static final int DEFAULT_BLOCK_SIZE_PX = 20;
    public static final int MAX_EDIT_SIDE_PX = 2048;

    public static final class RedactStroke {
        public final float normLeft;
        public final float normTop;
        public final float normRight;
        public final float normBottom;
        public final int mode;
        public final int blockSizePx;

        public RedactStroke(float normLeft, float normTop, float normRight, float normBottom, int mode, int blockSizePx) {
            float l = clamp01(Math.min(normLeft, normRight));
            float r = clamp01(Math.max(normLeft, normRight));
            float t = clamp01(Math.min(normTop, normBottom));
            float b = clamp01(Math.max(normTop, normBottom));
            this.normLeft = l;
            this.normTop = t;
            this.normRight = r;
            this.normBottom = b;
            this.mode = (mode == MODE_BLACKOUT) ? MODE_BLACKOUT : MODE_MOSAIC;
            this.blockSizePx = Math.max(6, Math.min(96, blockSizePx));
        }

        public boolean isNonEmpty() {
            return (normRight - normLeft) >= 0.004f && (normBottom - normTop) >= 0.004f;
        }
    }

    private PhotosPrivacyStudioEngine() {
    }

    /**
     * Pure deterministic integer pixel-buffer redaction (works identically in JVM unit tests and
     * Android runtime). Replaces each region with either block-averaged mosaic cells or solid black.
     */
    public static int[] redactArgbPixels(int[] argb, int width, int height, List<RedactStroke> strokes) {
        if (argb == null || width <= 0 || height <= 0 || argb.length < width * height) {
            return argb;
        }
        int[] out = new int[width * height];
        System.arraycopy(argb, 0, out, 0, width * height);
        if (strokes == null || strokes.isEmpty()) return out;

        for (RedactStroke s : strokes) {
            if (s == null || !s.isNonEmpty()) continue;
            int x0 = Math.max(0, Math.min(width - 1, Math.round(s.normLeft * width)));
            int y0 = Math.max(0, Math.min(height - 1, Math.round(s.normTop * height)));
            int x1 = Math.max(x0 + 1, Math.min(width, Math.round(s.normRight * width)));
            int y1 = Math.max(y0 + 1, Math.min(height, Math.round(s.normBottom * height)));

            if (s.mode == MODE_BLACKOUT) {
                for (int y = y0; y < y1; y++) {
                    int row = y * width;
                    for (int x = x0; x < x1; x++) {
                        out[row + x] = 0xFF000000;
                    }
                }
            } else {
                int step = Math.max(4, s.blockSizePx);
                for (int by = y0; by < y1; by += step) {
                    int byEnd = Math.min(y1, by + step);
                    for (int bx = x0; bx < x1; bx += step) {
                        int bxEnd = Math.min(x1, bx + step);
                        long sumR = 0L;
                        long sumG = 0L;
                        long sumB = 0L;
                        int count = 0;
                        for (int y = by; y < byEnd; y++) {
                            int row = y * width;
                            for (int x = bx; x < bxEnd; x++) {
                                int px = out[row + x];
                                sumR += (px >> 16) & 0xFF;
                                sumG += (px >> 8) & 0xFF;
                                sumB += px & 0xFF;
                                count++;
                            }
                        }
                        if (count <= 0) continue;
                        int avg = 0xFF000000
                                | (((int) (sumR / count)) << 16)
                                | (((int) (sumG / count)) << 8)
                                | ((int) (sumB / count));
                        for (int y = by; y < byEnd; y++) {
                            int row = y * width;
                            for (int x = bx; x < bxEnd; x++) {
                                out[row + x] = avg;
                            }
                        }
                    }
                }
            }
        }
        return out;
    }

    /**
     * Applies irreversible redactions and optional diagonal anti-fraud purpose watermark onto a copy
     * of {@code src}.
     */
    public static Bitmap renderRedactedBitmap(
            Bitmap src,
            List<RedactStroke> strokes,
            String watermarkText,
            int watermarkAlphaPct
    ) {
        if (src == null || src.getWidth() <= 0 || src.getHeight() <= 0) return null;
        int w = src.getWidth();
        int h = src.getHeight();
        int[] pixels = new int[w * h];
        src.getPixels(pixels, 0, w, 0, 0, w, h);
        int[] redacted = redactArgbPixels(pixels, w, h, strokes);

        Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        out.setPixels(redacted, 0, w, 0, 0, w, h);

        if (watermarkText != null && !watermarkText.trim().isEmpty()) {
            drawDiagonalWatermark(out, watermarkText.trim(), watermarkAlphaPct);
        }
        PhotosHooks.recordHit("privacy_mosaic_rendered");
        return out;
    }

    public static void drawDiagonalWatermark(Bitmap target, String text, int alphaPct) {
        if (target == null || text == null || text.trim().isEmpty()) return;
        int w = target.getWidth();
        int h = target.getHeight();
        int clampedPct = Math.max(10, Math.min(85, alphaPct));
        int alpha = Math.round(clampedPct * 2.55f);

        Canvas canvas = new Canvas(target);
        Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        strokePaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        float textSize = Math.max(18f, Math.min(w, h) * 0.036f);
        strokePaint.setTextSize(textSize);
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeWidth(Math.max(2f, textSize * 0.08f));
        strokePaint.setColor(Color.argb(Math.min(220, alpha + 35), 0, 0, 0));

        Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        fillPaint.setTypeface(strokePaint.getTypeface());
        fillPaint.setTextSize(textSize);
        fillPaint.setStyle(Paint.Style.FILL);
        fillPaint.setColor(Color.argb(alpha, 255, 72, 72));

        float textW = Math.max(120f, fillPaint.measureText(text));
        float stepX = textW + textSize * 2.6f;
        float stepY = textSize * 4.2f;
        int diag = (int) Math.ceil(Math.hypot(w, h));

        canvas.save();
        canvas.rotate(-30f, w / 2f, h / 2f);
        for (float y = -diag * 0.35f; y < diag * 1.25f; y += stepY) {
            float offset = (((int) (y / stepY)) % 2 == 0) ? 0f : (stepX * 0.5f);
            for (float x = -diag * 0.45f + offset; x < diag * 1.35f; x += stepX) {
                canvas.drawText(text, x, y, strokePaint);
                canvas.drawText(text, x, y, fillPaint);
            }
        }
        canvas.restore();
    }

    public static String defaultIdWatermarkPreset(boolean vi) {
        String date = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        return vi
                ? ("CHỈ DÙNG XÁC MINH — KHÔNG DÙNG VAY TÍN DỤNG · " + date)
                : ("VERIFICATION ONLY — DO NOT REUSE · " + date);
    }

    public static byte[] compressAndScrubCleanJpeg(Bitmap edited, int quality) {
        if (edited == null) return null;
        int q = Math.max(60, Math.min(98, quality));
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        edited.compress(Bitmap.CompressFormat.JPEG, q, bos);
        byte[] raw = bos.toByteArray();
        PhotosExifScrubber.ScrubResult scrubbed = PhotosExifScrubber.inspectAndScrub(raw);
        return (scrubbed != null && scrubbed.cleanedBytes != null) ? scrubbed.cleanedBytes : raw;
    }

    public static void openStudioMenu(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        String[] items = {
                PhotosI18n.t("1. Privacy Mosaic, Blackout & CCCD Watermark Studio",
                        "1. Bút che mờ Mosaic, tô đen & đóng dấu CCCD"),
                PhotosI18n.t("2. Quick CCCD Anti-Fraud Watermark Only",
                        "2. Đóng dấu chéo chống lừa đảo CCCD nhanh")
        };
        PhotosAuroraModal.showActions(activity,
                PhotosI18n.t("Privacy Mosaic & ID Watermark", "Che mờ riêng tư & Đóng dấu CCCD"),
                PhotosI18n.t("Irreversible pixel blur + clean EXIF export", "Che mờ điểm ảnh vĩnh viễn + tẩy sạch EXIF"),
                items, which -> {
                    if (activity instanceof PhotosSettingsActivity) {
                        ((PhotosSettingsActivity) activity).launchSafPickMosaicPhoto(which == 1);
                    }
                });
    }

    /**
     * Loads the selected photo (from SAF or Live EXIF HUD Quick-Action Bridge) and opens the
     * interactive finger-draw Privacy Mosaic / Blackout / Watermark editor dialog.
     */
    public static void launchEditorForUri(Activity activity, Uri uri, boolean quickWatermarkOnly) {
        if (activity == null || uri == null || activity.isFinishing() || activity.isDestroyed()) return;
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        Toast.makeText(activity,
                PhotosI18n.t("Loading image into Privacy Studio…", "Đang tải ảnh vào Studio Che Mờ…"),
                Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            Bitmap loaded = decodeBoundedBitmap(appCtx, uri, MAX_EDIT_SIDE_PX);
            activity.runOnUiThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) {
                    if (loaded != null) loaded.recycle();
                    return;
                }
                if (loaded == null) {
                    Toast.makeText(activity,
                            PhotosI18n.t("Unable to decode selected image", "Không thể giải mã ảnh đã chọn"),
                            Toast.LENGTH_LONG).show();
                    return;
                }
                if (quickWatermarkOnly) {
                    promptWatermarkText(activity, defaultIdWatermarkPreset(PhotosI18n.isVietnamese()), text -> {
                        exportResultAsync(activity, loaded, new ArrayList<>(), text, 38, false);
                    });
                } else {
                    showInteractiveMosaicDialog(activity, loaded);
                }
            });
        }, "PhotosX0R-MosaicLoad").start();
    }

    private static void showInteractiveMosaicDialog(Activity activity, Bitmap sourceBitmap) {
        DisplayMetrics dm = activity.getResources().getDisplayMetrics();
        int pad = Math.round(10 * dm.density);
        final int[] modeRef = {MODE_MOSAIC};
        final int[] blockRef = {DEFAULT_BLOCK_SIZE_PX};
        final String[] watermarkRef = {""};

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);
        root.setBackgroundColor(0xFF0A0F1A);

        TextView hint = new TextView(activity);
        hint.setText(PhotosI18n.t(
                "Drag finger over sensitive areas (ID, plate, QR, face) to redact irreversibly.",
                "Kéo ngón tay khoanh vùng nhạy cảm (CCCD, biển số, QR, mặt) để che mờ vĩnh viễn."));
        hint.setTextColor(0xFFCBD5E1);
        hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        hint.setPadding(0, 0, 0, Math.round(6 * dm.density));
        root.addView(hint);

        final MosaicCanvasView canvasView = new MosaicCanvasView(activity, sourceBitmap, modeRef, blockRef, watermarkRef);
        int canvasH = Math.max(Math.round(280 * dm.density), Math.min(Math.round(440 * dm.density), dm.heightPixels / 2));
        root.addView(canvasView, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, canvasH));

        LinearLayout toolbar = new LinearLayout(activity);
        toolbar.setOrientation(LinearLayout.HORIZONTAL);
        toolbar.setGravity(Gravity.CENTER);
        toolbar.setPadding(0, Math.round(8 * dm.density), 0, 0);

        final TextView modeBtn = makeMiniBtn(activity, PhotosI18n.t("Mosaic", "Ô Vuông"), 0xFF2563EB);
        modeBtn.setOnClickListener(v -> {
            modeRef[0] = (modeRef[0] == MODE_MOSAIC) ? MODE_BLACKOUT : MODE_MOSAIC;
            modeBtn.setText(modeRef[0] == MODE_MOSAIC
                    ? PhotosI18n.t("Mosaic", "Ô Vuông")
                    : PhotosI18n.t("Blackout", "Tô Đen"));
        });

        final TextView sizeBtn = makeMiniBtn(activity, "20px", 0xFF334155);
        sizeBtn.setOnClickListener(v -> {
            blockRef[0] = (blockRef[0] == 12) ? 20 : ((blockRef[0] == 20) ? 32 : 12);
            sizeBtn.setText(blockRef[0] + "px");
        });

        final TextView wmBtn = makeMiniBtn(activity, PhotosI18n.t("+ CCCD Stamp", "+ Dấu CCCD"), 0xFF7C3AED);
        wmBtn.setOnClickListener(v -> {
            String cur = watermarkRef[0].isEmpty() ? defaultIdWatermarkPreset(PhotosI18n.isVietnamese()) : watermarkRef[0];
            promptWatermarkText(activity, cur, text -> {
                watermarkRef[0] = text;
                wmBtn.setText(text.isEmpty()
                        ? PhotosI18n.t("+ CCCD Stamp", "+ Dấu CCCD")
                        : PhotosI18n.t("Stamp: ON", "Dấu: BẬT"));
                canvasView.invalidate();
            });
        });

        TextView undoBtn = makeMiniBtn(activity, PhotosI18n.t("Undo", "Hoàn tác"), 0xFF475569);
        undoBtn.setOnClickListener(v -> canvasView.undoLast());

        for (View b : new View[]{modeBtn, sizeBtn, wmBtn, undoBtn}) {
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            blp.setMargins(Math.round(3 * dm.density), 0, Math.round(3 * dm.density), 0);
            toolbar.addView(b, blp);
        }
        root.addView(toolbar);

        android.app.Dialog dlg = PhotosAuroraModal.showCustomView(activity,
                PhotosI18n.t("Privacy Mosaic & Redaction", "Che mờ Mosaic & Đóng dấu"),
                PhotosI18n.t("Drag over ID, plate, QR or face to redact", "Khoanh vùng nhạy cảm để che mờ vĩnh viễn"),
                root,
                PhotosI18n.t("Save Clean", "Lưu sạch EXIF"), () -> {
                    List<RedactStroke> copy = canvasView.snapshotStrokes();
                    exportResultAsync(activity, sourceBitmap, copy, watermarkRef[0], 38, false);
                },
                PhotosI18n.t("Cancel", "Hủy"), () -> {
                    if (!sourceBitmap.isRecycled()) sourceBitmap.recycle();
                },
                PhotosI18n.t("Share", "Chia sẻ"), () -> {
                    List<RedactStroke> copy = canvasView.snapshotStrokes();
                    exportResultAsync(activity, sourceBitmap, copy, watermarkRef[0], 38, true);
                });
        if (dlg != null) {
            dlg.setOnCancelListener(d -> {
                if (!sourceBitmap.isRecycled()) sourceBitmap.recycle();
            });
        }
    }

    private static void exportResultAsync(
            Activity activity,
            Bitmap sourceBitmap,
            List<RedactStroke> strokes,
            String watermarkText,
            int wmAlphaPct,
            boolean shareDirectly
    ) {
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        Toast.makeText(activity,
                PhotosI18n.t("Rendering clean redacted JPEG…", "Đang xuất ảnh che mờ sạch EXIF/GPS…"),
                Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            Bitmap rendered = null;
            try {
                rendered = renderRedactedBitmap(sourceBitmap, strokes, watermarkText, wmAlphaPct);
                byte[] cleanJpeg = compressAndScrubCleanJpeg(rendered, 93);
                if (cleanJpeg == null) return;
                if (shareDirectly) {
                    Uri shareUri = PhotosCleanShareProvider.publishCleanJpegBytes(appCtx, cleanJpeg);
                    activity.runOnUiThread(() -> {
                        if (activity.isFinishing() || activity.isDestroyed()) return;
                        if (shareUri == null) {
                            Toast.makeText(activity, PhotosI18n.t("Clean share failed", "Chia sẻ sạch thất bại"),
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }
                        Intent share = new Intent(Intent.ACTION_SEND);
                        share.setType("image/jpeg");
                        share.putExtra(Intent.EXTRA_STREAM, shareUri);
                        share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        try {
                            activity.startActivity(Intent.createChooser(share,
                                    PhotosI18n.t("Share Redacted Clean Photo", "Chia sẻ ảnh đã che mờ sạch EXIF")));
                        } catch (Throwable e) {
                            PhotosLogger.warn("Redacted clean share failed", e);
                        }
                    });
                } else {
                    String outName = "PhotosX0R_Redacted_" + System.currentTimeMillis() + ".jpg";
                    Uri saved = PhotosMotionPhotoEngine.saveToPublicMediaStore(
                            appCtx, cleanJpeg, "image/jpeg", outName, false);
                    activity.runOnUiThread(() -> {
                        if (!activity.isFinishing() && !activity.isDestroyed()) {
                            Toast.makeText(activity,
                                    saved != null
                                            ? PhotosI18n.t("Saved EXIF-free redacted photo: " + outName,
                                                    "Đã lưu ảnh che mờ sạch EXIF/GPS: " + outName)
                                            : PhotosI18n.t("Save failed", "Lưu ảnh thất bại"),
                                    Toast.LENGTH_LONG).show();
                        }
                    });
                }
            } catch (Throwable e) {
                PhotosLogger.warn("Privacy mosaic export failed", e);
            } finally {
                if (rendered != null && !rendered.isRecycled()) rendered.recycle();
                if (sourceBitmap != null && !sourceBitmap.isRecycled()) sourceBitmap.recycle();
            }
        }, "PhotosX0R-MosaicExport").start();
    }

    private interface TextCb {
        void onText(String text);
    }

    private static void promptWatermarkText(Activity activity, String initial, TextCb cb) {
        PhotosAuroraModal.showInput(activity,
                PhotosI18n.t("Anti-Fraud Watermark", "Nội dung đóng dấu chéo CCCD"),
                PhotosI18n.t("Leave empty to disable diagonal stamp", "Để trống để tắt dấu chéo"),
                PhotosI18n.t("e.g. Verification only - Do not reuse", "VD: Chỉ dùng xác minh - Cấm sao chép"),
                initial != null ? initial : "", InputType.TYPE_CLASS_TEXT, 140,
                PhotosI18n.t("Apply", "Áp dụng"), raw -> cb.onText(raw != null ? raw.trim() : ""));
    }

    private static TextView makeMiniBtn(Context ctx, String label, int bgColor) {
        DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
        TextView tv = new TextView(ctx);
        tv.setText(label);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setGravity(Gravity.CENTER);
        android.graphics.drawable.GradientDrawable gd = new android.graphics.drawable.GradientDrawable();
        gd.setColor(bgColor);
        gd.setCornerRadius(12f * dm.density);
        tv.setBackground(gd);
        tv.setPadding(Math.round(6 * dm.density), Math.round(9 * dm.density),
                Math.round(6 * dm.density), Math.round(9 * dm.density));
        tv.setClickable(true);
        tv.setFocusable(true);
        return tv;
    }

    static Bitmap decodeBoundedBitmap(Context ctx, Uri uri, int maxSidePx) {
        if (ctx == null || uri == null) return null;
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            try (InputStream in = ctx.getContentResolver().openInputStream(uri)) {
                if (in == null) return null;
                BitmapFactory.decodeStream(in, null, bounds);
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;
            int sample = 1;
            int maxDim = Math.max(bounds.outWidth, bounds.outHeight);
            while ((maxDim / (sample * 2)) >= maxSidePx) {
                sample *= 2;
            }
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
            try (InputStream in = ctx.getContentResolver().openInputStream(uri)) {
                if (in == null) return null;
                return BitmapFactory.decodeStream(in, null, opts);
            }
        } catch (Throwable e) {
            PhotosLogger.warn("Bounded bitmap decode failed", e);
            return null;
        }
    }

    private static float clamp01(float v) {
        if (Float.isNaN(v)) return 0f;
        return Math.max(0f, Math.min(1f, v));
    }

    private static final class MosaicCanvasView extends View {
        private final Bitmap bmp;
        private final int[] modeRef;
        private final int[] blockRef;
        private final String[] wmRef;
        private final List<RedactStroke> strokes = new ArrayList<>();
        private final RectF imgRect = new RectF();
        private final Paint boxPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint activePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint wmPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float dragStartX;
        private float dragStartY;
        private float dragCurX;
        private float dragCurY;
        private boolean dragging;

        MosaicCanvasView(Context ctx, Bitmap bmp, int[] modeRef, int[] blockRef, String[] wmRef) {
            super(ctx);
            this.bmp = bmp;
            this.modeRef = modeRef;
            this.blockRef = blockRef;
            this.wmRef = wmRef;
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(2f);
            borderPaint.setColor(0xFF38BDF8);
            activePaint.setStyle(Paint.Style.STROKE);
            activePaint.setStrokeWidth(3f);
            activePaint.setColor(0xFFF59E0B);
            wmPaint.setColor(0x88EF4444);
            wmPaint.setTypeface(Typeface.DEFAULT_BOLD);
            wmPaint.setTextSize(28f);
            wmPaint.setTextAlign(Paint.Align.CENTER);
        }

        void undoLast() {
            if (!strokes.isEmpty()) {
                strokes.remove(strokes.size() - 1);
                invalidate();
            }
        }

        List<RedactStroke> snapshotStrokes() {
            return new ArrayList<>(strokes);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            canvas.drawColor(0xFF000000);
            if (bmp == null || bmp.isRecycled() || getWidth() <= 0 || getHeight() <= 0) return;

            float scale = Math.min((float) getWidth() / bmp.getWidth(), (float) getHeight() / bmp.getHeight());
            float dw = bmp.getWidth() * scale;
            float dh = bmp.getHeight() * scale;
            float left = (getWidth() - dw) * 0.5f;
            float top = (getHeight() - dh) * 0.5f;
            imgRect.set(left, top, left + dw, top + dh);
            canvas.drawBitmap(bmp, null, imgRect, null);

            for (RedactStroke s : strokes) {
                float l = imgRect.left + s.normLeft * imgRect.width();
                float t = imgRect.top + s.normTop * imgRect.height();
                float r = imgRect.left + s.normRight * imgRect.width();
                float b = imgRect.top + s.normBottom * imgRect.height();
                boxPaint.setStyle(Paint.Style.FILL);
                boxPaint.setColor(s.mode == MODE_BLACKOUT ? 0xFF000000 : 0xD81E293B);
                canvas.drawRect(l, t, r, b, boxPaint);
                canvas.drawRect(l, t, r, b, borderPaint);
            }

            if (dragging) {
                canvas.drawRect(
                        Math.min(dragStartX, dragCurX),
                        Math.min(dragStartY, dragCurY),
                        Math.max(dragStartX, dragCurX),
                        Math.max(dragStartY, dragCurY),
                        activePaint
                );
            }

            if (wmRef[0] != null && !wmRef[0].isEmpty()) {
                canvas.save();
                canvas.rotate(-25f, imgRect.centerX(), imgRect.centerY());
                canvas.drawText(wmRef[0], imgRect.centerX(), imgRect.centerY(), wmPaint);
                canvas.restore();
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
                    dragStartX = x;
                    dragStartY = y;
                    dragCurX = x;
                    dragCurY = y;
                    dragging = true;
                    invalidate();
                    return true;
                case MotionEvent.ACTION_MOVE:
                    dragCurX = x;
                    dragCurY = y;
                    invalidate();
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    dragging = false;
                    float nl = (Math.min(dragStartX, x) - imgRect.left) / imgRect.width();
                    float nt = (Math.min(dragStartY, y) - imgRect.top) / imgRect.height();
                    float nr = (Math.max(dragStartX, x) - imgRect.left) / imgRect.width();
                    float nb = (Math.max(dragStartY, y) - imgRect.top) / imgRect.height();
                    RedactStroke st = new RedactStroke(nl, nt, nr, nb, modeRef[0], blockRef[0]);
                    if (st.isNonEmpty()) {
                        strokes.add(st);
                    }
                    invalidate();
                    return true;
                default:
                    return false;
            }
        }
    }
}
