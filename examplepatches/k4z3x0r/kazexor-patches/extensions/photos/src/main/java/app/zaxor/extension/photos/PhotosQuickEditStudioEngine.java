/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosQuickEditStudioEngine.java
// Java / Android API 26+ / Offline Quick Crop (1:1, 4:5, 3:4, 16:9, Free), 90° Rotate & Mirror Flip Studio

package app.zaxor.extension.photos;

import android.app.Activity;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

/**
 * 100% offline Quick Crop, 90° Rotate &amp; Horizontal/Vertical Mirror Flip Studio (#7) for
 * Google Photos X0R — zero server upload, zero AI bloat, instant EXIF-clean save or Clean Share.
 */
@SuppressWarnings("unused")
public final class PhotosQuickEditStudioEngine {

    private static final int MAX_EDIT_SIDE = 2400;

    public static final class CropBox {
        public final int left;
        public final int top;
        public final int right;
        public final int bottom;

        public CropBox(int left, int top, int right, int bottom) {
            this.left = left;
            this.top = top;
            this.right = right;
            this.bottom = bottom;
        }

        public int width() {
            return Math.max(0, right - left);
        }

        public int height() {
            return Math.max(0, bottom - top);
        }
    }

    public static final class TransformResult {
        public final int[] pixels;
        public final int width;
        public final int height;

        public TransformResult(int[] pixels, int width, int height) {
            this.pixels = pixels;
            this.width = width;
            this.height = height;
        }
    }

    private PhotosQuickEditStudioEngine() {
    }

    /**
     * Pure deterministic centered aspect-ratio crop rectangle calculator.
     * Pass {@code aspectW <= 0 || aspectH <= 0} for Free (full-frame) crop.
     */
    public static CropBox computeCenteredAspectCrop(int srcW, int srcH, int aspectW, int aspectH) {
        if (srcW <= 0 || srcH <= 0) return new CropBox(0, 0, 0, 0);
        if (aspectW <= 0 || aspectH <= 0) return new CropBox(0, 0, srcW, srcH);

        double target = (double) aspectW / (double) aspectH;
        double current = (double) srcW / (double) srcH;
        int cw;
        int ch;
        if (current > target) {
            ch = srcH;
            cw = Math.max(1, (int) Math.round(srcH * target));
        } else {
            cw = srcW;
            ch = Math.max(1, (int) Math.round(srcW / target));
        }
        int left = Math.max(0, (srcW - cw) / 2);
        int top = Math.max(0, (srcH - ch) / 2);
        return new CropBox(left, top, Math.min(srcW, left + cw), Math.min(srcH, top + ch));
    }

    /**
     * Pure deterministic ARGB pixel crop + 90° CW rotation + horizontal/vertical mirror flip.
     * Works identically in JVM unit tests and Android runtime.
     */
    public static TransformResult transformArgbPixels(
            int[] argb, int srcW, int srcH,
            CropBox crop, int rotationCwDeg, boolean flipH, boolean flipV) {
        if (argb == null || srcW <= 0 || srcH <= 0 || argb.length < srcW * srcH) {
            return new TransformResult(new int[0], 0, 0);
        }
        int l = crop != null ? Math.max(0, Math.min(srcW - 1, crop.left)) : 0;
        int t = crop != null ? Math.max(0, Math.min(srcH - 1, crop.top)) : 0;
        int r = crop != null ? Math.max(l + 1, Math.min(srcW, crop.right)) : srcW;
        int b = crop != null ? Math.max(t + 1, Math.min(srcH, crop.bottom)) : srcH;
        int cw = r - l;
        int ch = b - t;

        // 1. Crop
        int[] cropped = new int[cw * ch];
        for (int y = 0; y < ch; y++) {
            System.arraycopy(argb, (t + y) * srcW + l, cropped, y * cw, cw);
        }

        // 2. Normalize rotation to {0, 90, 180, 270}
        int rot = ((rotationCwDeg % 360) + 360) % 360;
        if (rot % 90 != 0) rot = ((rot + 45) / 90 * 90) % 360;

        int outW = (rot == 90 || rot == 270) ? ch : cw;
        int outH = (rot == 90 || rot == 270) ? cw : ch;
        int[] rotated = new int[outW * outH];

        for (int y = 0; y < ch; y++) {
            for (int x = 0; x < cw; x++) {
                int px = cropped[y * cw + x];
                int nx;
                int ny;
                if (rot == 90) {
                    nx = ch - 1 - y;
                    ny = x;
                } else if (rot == 180) {
                    nx = cw - 1 - x;
                    ny = ch - 1 - y;
                } else if (rot == 270) {
                    nx = y;
                    ny = cw - 1 - x;
                } else {
                    nx = x;
                    ny = y;
                }
                rotated[ny * outW + nx] = px;
            }
        }

        // 3. Apply horizontal and/or vertical mirror flips on the rotated frame
        if (!flipH && !flipV) {
            return new TransformResult(rotated, outW, outH);
        }
        int[] out = new int[outW * outH];
        for (int y = 0; y < outH; y++) {
            int dy = flipV ? (outH - 1 - y) : y;
            for (int x = 0; x < outW; x++) {
                int dx = flipH ? (outW - 1 - x) : x;
                out[dy * outW + dx] = rotated[y * outW + x];
            }
        }
        return new TransformResult(out, outW, outH);
    }

    /** Android Bitmap pipeline applying normalized crop + rotation + mirror flip. */
    public static Bitmap renderEditedBitmap(Bitmap src, RectF normCrop, int rotDeg, boolean flipH, boolean flipV) {
        if (src == null || src.isRecycled()) return null;
        int sw = src.getWidth();
        int sh = src.getHeight();
        int l = Math.max(0, Math.min(sw - 1, Math.round(normCrop.left * sw)));
        int t = Math.max(0, Math.min(sh - 1, Math.round(normCrop.top * sh)));
        int r = Math.max(l + 1, Math.min(sw, Math.round(normCrop.right * sw)));
        int b = Math.max(t + 1, Math.min(sh, Math.round(normCrop.bottom * sh)));

        Matrix m = new Matrix();
        int rot = ((rotDeg % 360) + 360) % 360;
        if (rot != 0) m.postRotate(rot);
        if (flipH || flipV) m.postScale(flipH ? -1f : 1f, flipV ? -1f : 1f);
        PhotosHooks.recordHit("quick_edit_crop_transform");
        return Bitmap.createBitmap(src, l, t, r - l, b - t, m, true);
    }

    // -------------------------------------------------------------------------
    // Interactive Aurora Glass Studio UI
    // -------------------------------------------------------------------------

    public static void openStudioMenu(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (activity instanceof PhotosSettingsActivity) {
            ((PhotosSettingsActivity) activity).launchSafPickQuickCropPhoto();
        }
    }

    public static void openEditorForUriAsync(Activity activity, Uri uri) {
        if (activity == null || uri == null) return;
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        Toast.makeText(activity,
                PhotosI18n.t("Opening Quick Crop & Rotate Studio…", "Đang mở xưởng cắt khung & xoay nhanh…"),
                Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            Bitmap src = PhotosPrivacyStudioEngine.decodeBoundedBitmap(appCtx, uri, MAX_EDIT_SIDE);
            activity.runOnUiThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) {
                    if (src != null) src.recycle();
                    return;
                }
                if (src == null) {
                    Toast.makeText(activity,
                            PhotosI18n.t("Could not decode photo", "Không thể mở ảnh"),
                            Toast.LENGTH_SHORT).show();
                    return;
                }
                showCropEditorSheet(activity, src);
            });
        }, "PhotosX0R-QuickCrop").start();
    }

    private static void showCropEditorSheet(Activity activity, Bitmap src) {
        final int[] rotRef = {0};
        final boolean[] flipHRef = {false};
        final boolean[] flipVRef = {false};

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);

        final TextView status = new TextView(activity);
        status.setTextColor(0xFF94A3B8);
        status.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        status.setPadding(0, 0, 0, dp(activity, 6));
        root.addView(status);

        final CropCanvasView canvasView = new CropCanvasView(activity, src, rotRef, flipHRef, flipVRef,
                () -> status.setText(String.format(Locale.US, "%dx%d  •  %d°  •  FlipH=%s  FlipV=%s",
                        src.getWidth(), src.getHeight(), rotRef[0],
                        flipHRef[0] ? "ON" : "OFF", flipVRef[0] ? "ON" : "OFF")));
        LinearLayout.LayoutParams canvasLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 280));
        root.addView(canvasView, canvasLp);

        // Aspect Ratio row
        LinearLayout aspectRow = new LinearLayout(activity);
        aspectRow.setOrientation(LinearLayout.HORIZONTAL);
        aspectRow.setPadding(0, dp(activity, 8), 0, dp(activity, 6));
        String[] labels = {"Free", "1:1", "4:5", "3:4", "16:9"};
        int[][] ratios = {{0, 0}, {1, 1}, {4, 5}, {3, 4}, {16, 9}};
        for (int i = 0; i < labels.length; i++) {
            final int aw = ratios[i][0];
            final int ah = ratios[i][1];
            TextView pill = makeChip(activity, labels[i], 0xFF1E293B);
            pill.setOnClickListener(v -> canvasView.applyAspect(aw, ah));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i < labels.length - 1) lp.setMarginEnd(dp(activity, 5));
            aspectRow.addView(pill, lp);
        }
        root.addView(aspectRow);

        // Transform controls row
        LinearLayout txRow = new LinearLayout(activity);
        txRow.setOrientation(LinearLayout.HORIZONTAL);
        txRow.setPadding(0, 0, 0, dp(activity, 6));

        TextView rotBtn = makeChip(activity, PhotosI18n.t("Rotate 90°", "Xoay 90°"), 0xFF0F3D5E);
        rotBtn.setOnClickListener(v -> {
            rotRef[0] = (rotRef[0] + 90) % 360;
            canvasView.notifyTransformChanged();
        });
        TextView fhBtn = makeChip(activity, PhotosI18n.t("Flip H", "Lật ngang"), 0xFF0F3D5E);
        fhBtn.setOnClickListener(v -> {
            flipHRef[0] = !flipHRef[0];
            canvasView.notifyTransformChanged();
        });
        TextView fvBtn = makeChip(activity, PhotosI18n.t("Flip V", "Lật dọc"), 0xFF0F3D5E);
        fvBtn.setOnClickListener(v -> {
            flipVRef[0] = !flipVRef[0];
            canvasView.notifyTransformChanged();
        });
        TextView resetBtn = makeChip(activity, PhotosI18n.t("Reset", "Đặt lại"), 0xFF334155);
        resetBtn.setOnClickListener(v -> {
            rotRef[0] = 0;
            flipHRef[0] = false;
            flipVRef[0] = false;
            canvasView.applyAspect(0, 0);
            canvasView.notifyTransformChanged();
        });

        LinearLayout.LayoutParams tLp1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tLp1.setMarginEnd(dp(activity, 5));
        LinearLayout.LayoutParams tLp2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tLp2.setMarginEnd(dp(activity, 5));
        LinearLayout.LayoutParams tLp3 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tLp3.setMarginEnd(dp(activity, 5));
        LinearLayout.LayoutParams tLp4 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.85f);
        txRow.addView(rotBtn, tLp1);
        txRow.addView(fhBtn, tLp2);
        txRow.addView(fvBtn, tLp3);
        txRow.addView(resetBtn, tLp4);
        root.addView(txRow);

        canvasView.notifyTransformChanged();

        PhotosAuroraModal.showCustomView(activity,
                PhotosI18n.t("Quick Crop & Rotate", "Cắt khung & Xoay nhanh"),
                PhotosI18n.t("Drag inside frame or corners • Exports EXIF-clean JPEG",
                        "Kéo góc hoặc khung cắt • Xuất ảnh sạch 100% EXIF"),
                root,
                PhotosI18n.t("Save Clean", "Lưu sạch EXIF"),
                () -> exportResultAsync(activity, src, canvasView.getNormCrop(), rotRef[0], flipHRef[0], flipVRef[0], false),
                PhotosI18n.t("Clean Share", "Chia sẻ sạch"),
                () -> exportResultAsync(activity, src, canvasView.getNormCrop(), rotRef[0], flipHRef[0], flipVRef[0], true),
                PhotosI18n.t("Cancel", "Hủy"),
                () -> {
                    if (!src.isRecycled()) src.recycle();
                });
    }

    private static void exportResultAsync(Activity activity, Bitmap src, RectF normCrop,
            int rotDeg, boolean flipH, boolean flipV, boolean shareAfter) {
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        new Thread(() -> {
            Bitmap edited = null;
            try {
                edited = renderEditedBitmap(src, normCrop, rotDeg, flipH, flipV);
                byte[] clean = PhotosPrivacyStudioEngine.compressAndScrubCleanJpeg(edited, 94);
                if (clean == null) return;
                if (shareAfter) {
                    Uri shareUri = PhotosCleanShareProvider.publishCleanJpegBytes(appCtx, clean);
                    activity.runOnUiThread(() -> {
                        if (shareUri == null) {
                            Toast.makeText(activity, PhotosI18n.t("Share failed", "Chia sẻ thất bại"), Toast.LENGTH_SHORT).show();
                            return;
                        }
                        Intent send = new Intent(Intent.ACTION_SEND);
                        send.setType("image/jpeg");
                        send.putExtra(Intent.EXTRA_STREAM, shareUri);
                        send.setClipData(ClipData.newRawUri("Photos Aurora Quick Crop", shareUri));
                        send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        activity.startActivity(Intent.createChooser(send,
                                PhotosI18n.t("Clean Share", "Chia sẻ sạch EXIF")));
                    });
                } else {
                    String name = "PhotosX0R_Crop_" + System.currentTimeMillis() + ".jpg";
                    Uri saved = PhotosMotionPhotoEngine.saveToPublicMediaStore(appCtx, clean, "image/jpeg", name, false);
                    activity.runOnUiThread(() -> Toast.makeText(activity,
                            saved != null
                                    ? PhotosI18n.t("Saved: " + name, "Đã lưu ảnh cắt/xoay: " + name)
                                    : PhotosI18n.t("Save failed", "Lưu thất bại"),
                            Toast.LENGTH_LONG).show());
                }
            } finally {
                if (edited != null && edited != src && !edited.isRecycled()) edited.recycle();
                if (!src.isRecycled()) src.recycle();
            }
        }, "PhotosX0R-QuickCropExport").start();
    }

    private static TextView makeChip(Context ctx, String text, int bgColor) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setGravity(Gravity.CENTER);
        tv.setTextColor(0xFFF8FAFC);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        tv.setPadding(dp(ctx, 6), dp(ctx, 8), dp(ctx, 6), dp(ctx, 8));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(dp(ctx, 10));
        tv.setBackground(bg);
        return tv;
    }

    private static int dp(Context ctx, int v) {
        return Math.round(v * ctx.getResources().getDisplayMetrics().density);
    }

    private static final class CropCanvasView extends View {
        private final Bitmap bmp;
        private final int[] rotRef;
        private final boolean[] flipHRef;
        private final boolean[] flipVRef;
        private final Runnable onUpdate;
        private final RectF imgRect = new RectF();
        private final RectF normCrop = new RectF(0.05f, 0.05f, 0.95f, 0.95f);
        private final Paint dimPaint = new Paint();
        private final Paint framePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint handlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private int dragMode; // 0=none, 1=TL, 2=TR, 3=BL, 4=BR, 5=move
        private float lastX;
        private float lastY;

        CropCanvasView(Context ctx, Bitmap bmp, int[] rotRef, boolean[] flipHRef,
                boolean[] flipVRef, Runnable onUpdate) {
            super(ctx);
            this.bmp = bmp;
            this.rotRef = rotRef;
            this.flipHRef = flipHRef;
            this.flipVRef = flipVRef;
            this.onUpdate = onUpdate;
            dimPaint.setColor(0x99000000);
            framePaint.setStyle(Paint.Style.STROKE);
            framePaint.setStrokeWidth(3f);
            framePaint.setColor(0xFF38BDF8);
            gridPaint.setStyle(Paint.Style.STROKE);
            gridPaint.setStrokeWidth(1.2f);
            gridPaint.setColor(0x88FFFFFF);
            handlePaint.setColor(0xFFF8FAFC);
        }

        RectF getNormCrop() {
            return new RectF(normCrop);
        }

        void applyAspect(int aw, int ah) {
            CropBox box = computeCenteredAspectCrop(bmp.getWidth(), bmp.getHeight(), aw, ah);
            normCrop.set(
                    (float) box.left / bmp.getWidth(),
                    (float) box.top / bmp.getHeight(),
                    (float) box.right / bmp.getWidth(),
                    (float) box.bottom / bmp.getHeight());
            invalidate();
        }

        void notifyTransformChanged() {
            if (onUpdate != null) onUpdate.run();
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            canvas.drawColor(0xFF090D14);
            if (bmp == null || bmp.isRecycled() || getWidth() <= 0 || getHeight() <= 0) return;

            float scale = Math.min((float) getWidth() / bmp.getWidth(), (float) getHeight() / bmp.getHeight());
            float dw = bmp.getWidth() * scale;
            float dh = bmp.getHeight() * scale;
            float l = (getWidth() - dw) * 0.5f;
            float t = (getHeight() - dh) * 0.5f;
            imgRect.set(l, t, l + dw, t + dh);

            canvas.save();
            canvas.rotate(rotRef[0], imgRect.centerX(), imgRect.centerY());
            canvas.scale(flipHRef[0] ? -1f : 1f, flipVRef[0] ? -1f : 1f, imgRect.centerX(), imgRect.centerY());
            canvas.drawBitmap(bmp, null, imgRect, null);
            canvas.restore();

            float cl = imgRect.left + normCrop.left * imgRect.width();
            float ct = imgRect.top + normCrop.top * imgRect.height();
            float cr = imgRect.left + normCrop.right * imgRect.width();
            float cb = imgRect.top + normCrop.bottom * imgRect.height();

            // Dim outside crop
            canvas.drawRect(imgRect.left, imgRect.top, imgRect.right, ct, dimPaint);
            canvas.drawRect(imgRect.left, cb, imgRect.right, imgRect.bottom, dimPaint);
            canvas.drawRect(imgRect.left, ct, cl, cb, dimPaint);
            canvas.drawRect(cr, ct, imgRect.right, cb, dimPaint);

            // Rule of thirds
            float thirdW = (cr - cl) / 3f;
            float thirdH = (cb - ct) / 3f;
            canvas.drawLine(cl + thirdW, ct, cl + thirdW, cb, gridPaint);
            canvas.drawLine(cl + thirdW * 2f, ct, cl + thirdW * 2f, cb, gridPaint);
            canvas.drawLine(cl, ct + thirdH, cr, ct + thirdH, gridPaint);
            canvas.drawLine(cl, ct + thirdH * 2f, cr, ct + thirdH * 2f, gridPaint);

            // Border & corner dots
            canvas.drawRect(cl, ct, cr, cb, framePaint);
            float rad = 10f;
            canvas.drawCircle(cl, ct, rad, handlePaint);
            canvas.drawCircle(cr, ct, rad, handlePaint);
            canvas.drawCircle(cl, cb, rad, handlePaint);
            canvas.drawCircle(cr, cb, rad, handlePaint);
        }

        @Override
        public boolean onTouchEvent(MotionEvent ev) {
            if (imgRect.width() <= 1f || imgRect.height() <= 1f) return false;
            float x = ev.getX();
            float y = ev.getY();
            float cl = imgRect.left + normCrop.left * imgRect.width();
            float ct = imgRect.top + normCrop.top * imgRect.height();
            float cr = imgRect.left + normCrop.right * imgRect.width();
            float cb = imgRect.top + normCrop.bottom * imgRect.height();

            switch (ev.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                    float hit = 48f;
                    if (Math.hypot(x - cl, y - ct) <= hit) dragMode = 1;
                    else if (Math.hypot(x - cr, y - ct) <= hit) dragMode = 2;
                    else if (Math.hypot(x - cl, y - cb) <= hit) dragMode = 3;
                    else if (Math.hypot(x - cr, y - cb) <= hit) dragMode = 4;
                    else if (x >= cl && x <= cr && y >= ct && y <= cb) dragMode = 5;
                    else dragMode = 0;
                    lastX = x;
                    lastY = y;
                    return dragMode != 0;
                case MotionEvent.ACTION_MOVE:
                    float dx = (x - lastX) / imgRect.width();
                    float dy = (y - lastY) / imgRect.height();
                    lastX = x;
                    lastY = y;
                    float minSpan = 0.12f;
                    if (dragMode == 1) {
                        normCrop.left = Math.max(0f, Math.min(normCrop.right - minSpan, normCrop.left + dx));
                        normCrop.top = Math.max(0f, Math.min(normCrop.bottom - minSpan, normCrop.top + dy));
                    } else if (dragMode == 2) {
                        normCrop.right = Math.min(1f, Math.max(normCrop.left + minSpan, normCrop.right + dx));
                        normCrop.top = Math.max(0f, Math.min(normCrop.bottom - minSpan, normCrop.top + dy));
                    } else if (dragMode == 3) {
                        normCrop.left = Math.max(0f, Math.min(normCrop.right - minSpan, normCrop.left + dx));
                        normCrop.bottom = Math.min(1f, Math.max(normCrop.top + minSpan, normCrop.bottom + dy));
                    } else if (dragMode == 4) {
                        normCrop.right = Math.min(1f, Math.max(normCrop.left + minSpan, normCrop.right + dx));
                        normCrop.bottom = Math.min(1f, Math.max(normCrop.top + minSpan, normCrop.bottom + dy));
                    } else if (dragMode == 5) {
                        float w = normCrop.width();
                        float h = normCrop.height();
                        float nl = Math.max(0f, Math.min(1f - w, normCrop.left + dx));
                        float nt = Math.max(0f, Math.min(1f - h, normCrop.top + dy));
                        normCrop.set(nl, nt, nl + w, nt + h);
                    }
                    invalidate();
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    dragMode = 0;
                    return true;
                default:
                    return false;
            }
        }
    }
}
