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
import android.graphics.Paint;
import android.graphics.RectF;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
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
 * Exclusive KazeXor Offline Privacy Mosaic, Blackout & CCCD Watermark Studio for Zalo.
 *
 * <p>Protects Vietnamese citizen IDs (CCCD), bank statements, and sensitive documents before
 * sharing on Zalo: draws irreversible pixelation mosaic or blackout boxes, stamps a diagonal
 * purpose-bound watermark with date, and re-encodes to clean EXIF/GPS-free JPEG saved directly
 * to {@code Pictures/ZaloX0R}.</p>
 */
public final class ZaloPrivacyMosaicStudio {
    private static final String TAG = "ZaloPrivacyMosaic";
    private static final int MAX_SIDE_PX = 2048;

    private ZaloPrivacyMosaicStudio() { }

    public static final class RedactRegion {
        public final float left;
        public final float top;
        public final float right;
        public final float bottom;
        public final boolean blackout;

        public RedactRegion(float left, float top, float right, float bottom, boolean blackout) {
            this.left = Math.max(0f, Math.min(1f, Math.min(left, right)));
            this.top = Math.max(0f, Math.min(1f, Math.min(top, bottom)));
            this.right = Math.max(0f, Math.min(1f, Math.max(left, right)));
            this.bottom = Math.max(0f, Math.min(1f, Math.max(top, bottom)));
            this.blackout = blackout;
        }
    }

    public static final int WM_COLOR_ALERT_RED = 0x58FF3B30;
    public static final int WM_COLOR_SOFT_WHITE = 0x70FFFFFF;
    public static final int WM_COLOR_STEALTH_DARK = 0x580F172A;

    /** Built-in Vietnamese/English anti-scam document watermark purpose presets. */
    public static String[] purposePresets(boolean vi) {
        return vi
            ? new String[] {
                "CH\u1ec8 D\u00d9NG X\u00c1C MINH \u2022 KH\u00d4NG SAO CH\u00c9P",
                "CH\u1ec8 D\u00d9NG M\u1ede T\u00c0I KHO\u1ea2N NG\u00c2N H\u00c0NG",
                "CH\u1ec8 D\u00d9NG \u0110\u1ed0I CHI\u1ebeU H\u1ee2P \u0110\u1ed2NG",
                "CH\u1ec8 D\u00d9NG \u0110\u0102NG K\u00dd D\u1ecaCH V\u1ee4"
            }
            : new String[] {
                "VERIFICATION ONLY \u2022 DO NOT COPY",
                "BANK ACCOUNT VERIFICATION ONLY",
                "CONTRACT REFERENCE ONLY",
                "SERVICE REGISTRATION ONLY"
            };
    }

    /** Formats an anti-leak Vietnamese/English CCCD purpose watermark with current date. */
    public static String formatCccdStamp(String purpose, boolean vi, long epochMs) {
        String date = new SimpleDateFormat("dd/MM/yyyy", Locale.US).format(new Date(epochMs));
        String clean = purpose == null ? "" : purpose.trim();
        if (clean.isEmpty()) {
            clean = vi ? "CH\u1ec8 D\u00d9NG X\u00c1C MINH \u2022 KH\u00d4NG SAO CH\u00c9P"
                : "VERIFICATION ONLY \u2022 DO NOT COPY";
        }
        return clean + " \u2022 " + date;
    }

    /**
     * Pure deterministic ARGB pixelation mosaic engine (100% JVM unit-testable, irreversible
     * average-block replacement over the normalized region).
     */
    public static void applyMosaicRegion(int[] argb, int width, int height,
            RedactRegion region, int blockPx) {
        if (argb == null || width <= 0 || height <= 0 || region == null) return;
        if (argb.length < width * height) return;
        int bs = Math.max(4, Math.min(64, blockPx));
        int x0 = Math.max(0, Math.min(width - 1, Math.round(region.left * width)));
        int y0 = Math.max(0, Math.min(height - 1, Math.round(region.top * height)));
        int x1 = Math.max(x0, Math.min(width, Math.round(region.right * width)));
        int y1 = Math.max(y0, Math.min(height, Math.round(region.bottom * height)));

        for (int by = y0; by < y1; by += bs) {
            int ye = Math.min(y1, by + bs);
            for (int bx = x0; bx < x1; bx += bs) {
                int xe = Math.min(x1, bx + bs);
                long sumR = 0, sumG = 0, sumB = 0;
                int count = 0;
                for (int y = by; y < ye; y++) {
                    int rowOff = y * width;
                    for (int x = bx; x < xe; x++) {
                        int c = argb[rowOff + x];
                        sumR += (c >> 16) & 0xFF;
                        sumG += (c >> 8) & 0xFF;
                        sumB += c & 0xFF;
                        count++;
                    }
                }
                if (count == 0) continue;
                int avg = 0xFF000000
                    | (((int) (sumR / count) & 0xFF) << 16)
                    | (((int) (sumG / count) & 0xFF) << 8)
                    | ((int) (sumB / count) & 0xFF);
                for (int y = by; y < ye; y++) {
                    int rowOff = y * width;
                    for (int x = bx; x < xe; x++) {
                        argb[rowOff + x] = avg;
                    }
                }
            }
        }
    }

    /** Pure deterministic ARGB solid-black blackout redaction (100% irreversible). */
    public static void applyBlackoutRegion(int[] argb, int width, int height, RedactRegion region) {
        if (argb == null || width <= 0 || height <= 0 || region == null) return;
        if (argb.length < width * height) return;
        int x0 = Math.max(0, Math.min(width - 1, Math.round(region.left * width)));
        int y0 = Math.max(0, Math.min(height - 1, Math.round(region.top * height)));
        int x1 = Math.max(x0, Math.min(width, Math.round(region.right * width)));
        int y1 = Math.max(y0, Math.min(height, Math.round(region.bottom * height)));
        for (int y = y0; y < y1; y++) {
            int rowOff = y * width;
            for (int x = x0; x < x1; x++) {
                argb[rowOff + x] = 0xFF000000;
            }
        }
    }

    /** Applies all regions + optional diagonal anti-leak watermark onto a fresh mutable Bitmap. */
    public static Bitmap renderRedactedBitmap(Bitmap src, List<RedactRegion> regions, String watermarkText) {
        return renderRedactedBitmap(src, regions, watermarkText, WM_COLOR_ALERT_RED);
    }

    /** Applies all regions + optional diagonal anti-leak watermark with custom color onto a fresh mutable Bitmap. */
    public static Bitmap renderRedactedBitmap(Bitmap src, List<RedactRegion> regions, String watermarkText, int watermarkColor) {
        if (src == null || src.isRecycled()) return null;
        int w = src.getWidth();
        int h = src.getHeight();
        int[] px = new int[w * h];
        src.getPixels(px, 0, w, 0, 0, w, h);
        int blockPx = Math.max(12, Math.min(48, Math.min(w, h) / 36));
        if (regions != null) {
            for (RedactRegion r : regions) {
                if (r.blackout) applyBlackoutRegion(px, w, h, r);
                else applyMosaicRegion(px, w, h, r, blockPx);
            }
        }
        Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        out.setPixels(px, 0, w, 0, 0, w, h);
        if (watermarkText != null && !watermarkText.trim().isEmpty()) {
            Canvas c = new Canvas(out);
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setColor(watermarkColor != 0 ? watermarkColor : WM_COLOR_ALERT_RED);
            p.setTextSize(Math.max(22f, Math.min(w, h) * 0.042f));
            p.setFakeBoldText(true);
            c.save();
            c.rotate(-28f, w * 0.5f, h * 0.5f);
            float stepY = Math.max(120f, h * 0.22f);
            float tw = p.measureText(watermarkText) + 90f;
            for (float y = -h * 0.4f; y < h * 1.4f; y += stepY) {
                for (float x = -w * 0.5f; x < w * 1.5f; x += tw) {
                    c.drawText(watermarkText, x, y, p);
                }
            }
            c.restore();
        }
        return out;
    }

    /** Opens the Aurora X0R v5.0 Glass Privacy Mosaic & CCCD Watermark Studio. */
    public static void openStudio(Activity activity, boolean darkMode) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean vi = ZaloEnv.isVietnamese(Patch.STRIP_PHOTO_EXIF, activity);
        AuroraTokens.BrandSpec brand = ZaloUi.brandSpec(activity);
        List<Uri> recent = queryRecentPhotos(activity, 8);
        if (recent.isEmpty()) {
            AuroraComponents.showGlassMessageModal(activity, brand,
                vi ? "Che mờ & Đóng dấu CCCD" : "Privacy Mosaic & ID Stamp",
                vi ? "Chưa đọc được ảnh gần đây (cần quyền Thư viện ảnh)" : "No recent gallery photos readable",
                vi ? "Hãy cấp quyền truy cập Ảnh cho Zalo trước, sau đó quay lại chọn ảnh CCCD/hóa đơn để che mờ Mosaic, tô đen và đóng dấu chống lạm dụng 100% ngoại tuyến."
                    : "Grant Zalo media permission first, then open this studio to redact IDs/receipts with irreversible mosaic, blackout, and anti-leak watermarks.",
                false, vi ? "Đóng" : "Close", null, null, null, null, null);
            return;
        }
        String[] labels = new String[recent.size()];
        for (int i = 0; i < recent.size(); i++) {
            labels[i] = (i + 1) + ". " + resolveName(activity, recent.get(i));
        }
        ZaloUi.showGlassSingleChoice(activity,
            vi ? "Chọn ảnh cần che mờ / đóng dấu CCCD" : "Pick Recent Photo to Redact",
            vi ? "Tự tẩy EXIF/GPS & xuất ảnh sạch vào Pictures/ZaloX0R"
                : "Strips EXIF/GPS & saves clean redacted copy to Pictures/ZaloX0R",
            labels, -1, which -> openEditorForUri(activity, recent.get(which), darkMode, vi));
    }

    private static void openEditorForUri(Activity activity, Uri uri, boolean darkMode, boolean vi) {
        Toast.makeText(activity, vi ? "Đang nạp ảnh vào Xưởng Che mờ…" : "Loading photo into Privacy Studio…", Toast.LENGTH_SHORT).show();
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        new Thread(() -> {
            Bitmap bmp = decodeBounded(appCtx, uri, MAX_SIDE_PX);
            activity.runOnUiThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) {
                    if (bmp != null) bmp.recycle();
                    return;
                }
                if (bmp == null) {
                    Toast.makeText(activity, vi ? "Không đọc được tệp ảnh" : "Could not decode image", Toast.LENGTH_LONG).show();
                    return;
                }
                showInteractiveSheet(activity, bmp, darkMode, vi);
            });
        }, "ZaloX0R-MosaicLoad").start();
    }

    private static void showInteractiveSheet(Activity activity, Bitmap src, boolean darkMode, boolean vi) {
        final List<RedactRegion> regions = new ArrayList<>();
        final boolean[] blackoutMode = { false };
        final String[] stampRef = { "" };
        final int[] stampPresetIdx = { -1 };
        final int[] stampColorIdx = { 0 };
        final int[] wmColors = { WM_COLOR_ALERT_RED, WM_COLOR_SOFT_WHITE, WM_COLOR_STEALTH_DARK };
        final String[] presets = purposePresets(vi);

        AuroraTokens.BrandSpec brand = ZaloUi.brandSpec(activity);
        AuroraTokens.AuroraPalette pal = ZaloUi.auroraPalette(activity, darkMode);
        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);

        final TextView info = new TextView(activity);
        info.setTextColor(pal.textSecondary);
        info.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        info.setPadding(0, 0, 0, ZaloUi.px(activity, 8));
        body.addView(info);

        final RedactCanvasView canvasView = new RedactCanvasView(activity, src, regions, blackoutMode,
            () -> info.setText(vi
                ? ("Kéo ngón tay lên ảnh để che • Vùng che: " + regions.size()
                    + " • Chế độ: " + (blackoutMode[0] ? "Tô đen" : "Mosaic")
                    + (stampRef[0].isEmpty() ? "" : " • Có dấu CCCD"))
                : ("Drag across photo to redact • Masks: " + regions.size()
                    + " • Mode: " + (blackoutMode[0] ? "Blackout" : "Mosaic")
                    + (stampRef[0].isEmpty() ? "" : " • Watermark ON"))));
        body.addView(canvasView, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ZaloUi.px(activity, 270)));

        LinearLayout tools = new LinearLayout(activity);
        tools.setOrientation(LinearLayout.HORIZONTAL);
        tools.setGravity(Gravity.CENTER_VERTICAL);
        tools.setPadding(0, ZaloUi.px(activity, 10), 0, ZaloUi.px(activity, 6));

        TextView modeBtn = AuroraComponents.makeButton(activity, pal, vi ? "Đổi: Mosaic / Đen" : "Mode: Mosaic/Black", 1, v -> {
            blackoutMode[0] = !blackoutMode[0];
            canvasView.notifyChanged();
        });
        TextView stampBtn = AuroraComponents.makeButton(activity, pal, vi ? "Dấu CCCD" : "CCCD Stamp", 1, v -> {
            stampPresetIdx[0] = (stampPresetIdx[0] + 1) % (presets.length + 1);
            if (stampPresetIdx[0] == presets.length) {
                stampRef[0] = "";
            } else {
                stampRef[0] = formatCccdStamp(presets[stampPresetIdx[0]], vi, System.currentTimeMillis());
            }
            canvasView.setWatermarkPreview(stampRef[0], wmColors[stampColorIdx[0]]);
            canvasView.notifyChanged();
        });
        TextView colorBtn = AuroraComponents.makeButton(activity, pal, vi ? "Màu dấu" : "Color", 1, v -> {
            stampColorIdx[0] = (stampColorIdx[0] + 1) % wmColors.length;
            if (stampRef[0].isEmpty()) {
                stampPresetIdx[0] = 0;
                stampRef[0] = formatCccdStamp(presets[0], vi, System.currentTimeMillis());
            }
            canvasView.setWatermarkPreview(stampRef[0], wmColors[stampColorIdx[0]]);
            canvasView.notifyChanged();
        });
        TextView undoBtn = AuroraComponents.makeButton(activity, pal, vi ? "Hoàn tác" : "Undo", 1, v -> {
            if (!regions.isEmpty()) regions.remove(regions.size() - 1);
            canvasView.invalidate();
            canvasView.notifyChanged();
        });
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        bLp.setMarginEnd(ZaloUi.px(activity, 5));
        tools.addView(modeBtn, bLp);
        tools.addView(stampBtn, bLp);
        tools.addView(colorBtn, bLp);
        tools.addView(undoBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        body.addView(tools);

        final android.app.Dialog[] sheetHolder = new android.app.Dialog[1];
        TextView saveBtn = AuroraComponents.makeButton(activity, pal,
            vi ? "Lưu ảnh sạch EXIF vào Thư viện" : "Save Clean EXIF-Free Copy", 0, v -> {
                Bitmap rendered = renderRedactedBitmap(src, new ArrayList<>(regions), stampRef[0], wmColors[stampColorIdx[0]]);
                if (rendered == null) return;
                Uri saved = saveCleanJpeg(activity, rendered);
                rendered.recycle();
                Toast.makeText(activity, saved != null
                    ? (vi ? "Đã lưu ảnh che mờ sạch EXIF vào Pictures/ZaloX0R!" : "Saved clean redacted JPEG to Pictures/ZaloX0R!")
                    : (vi ? "Lưu ảnh thất bại" : "Failed to save redacted image"), Toast.LENGTH_LONG).show();
                if (sheetHolder[0] != null) sheetHolder[0].dismiss();
            });
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sLp.topMargin = ZaloUi.px(activity, 8);
        body.addView(saveBtn, sLp);

        android.app.Dialog sheet = AuroraComponents.createGlassBottomSheet(activity, pal,
            app.zaxor.aurora.AuroraConfig.load(activity),
            vi ? "Xưởng Che mờ & Đóng dấu CCCD" : "Privacy Mosaic & ID Studio",
            vi ? "100% ngoại tuyến • Tẩy sạch GPS/EXIF trước khi gửi Zalo" : "100% offline • Strips EXIF/GPS before sharing",
            body, null);
        sheetHolder[0] = sheet;
        sheet.setOnDismissListener(d -> {
            if (!src.isRecycled()) src.recycle();
        });
        sheet.show();
    }

    private static final class RedactCanvasView extends View {
        private final Bitmap bmp;
        private final List<RedactRegion> regions;
        private final boolean[] blackoutMode;
        private final Runnable onChange;
        private final Paint boxPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint wmPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF dstRect = new RectF();
        private float startX, startY, curX, curY;
        private boolean dragging;
        private String watermark = "";

        RedactCanvasView(Context ctx, Bitmap bmp, List<RedactRegion> regions, boolean[] blackoutMode, Runnable onChange) {
            super(ctx);
            this.bmp = bmp;
            this.regions = regions;
            this.blackoutMode = blackoutMode;
            this.onChange = onChange;
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(3f);
            borderPaint.setColor(0xFF38BDF8);
            wmPaint.setColor(0x88FF3B30);
            wmPaint.setTextSize(26f);
            wmPaint.setFakeBoldText(true);
            notifyChanged();
        }

        void setWatermarkPreview(String wm, int color) {
            this.watermark = wm != null ? wm : "";
            wmPaint.setColor((color & 0x00FFFFFF) | 0x99000000);
            invalidate();
        }

        void notifyChanged() {
            if (onChange != null) onChange.run();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            canvas.drawColor(0xFF0E1420);
            if (bmp == null || bmp.isRecycled()) return;
            float vw = getWidth();
            float vh = getHeight();
            float scale = Math.min(vw / bmp.getWidth(), vh / bmp.getHeight());
            float dw = bmp.getWidth() * scale;
            float dh = bmp.getHeight() * scale;
            dstRect.set((vw - dw) * 0.5f, (vh - dh) * 0.5f, (vw + dw) * 0.5f, (vh + dh) * 0.5f);
            canvas.drawBitmap(bmp, null, dstRect, null);
            for (RedactRegion r : regions) {
                float l = dstRect.left + r.left * dstRect.width();
                float t = dstRect.top + r.top * dstRect.height();
                float ri = dstRect.left + r.right * dstRect.width();
                float b = dstRect.top + r.bottom * dstRect.height();
                boxPaint.setColor(r.blackout ? 0xEE000000 : 0xCC1E293B);
                canvas.drawRect(l, t, ri, b, boxPaint);
                canvas.drawRect(l, t, ri, b, borderPaint);
            }
            if (dragging) {
                boxPaint.setColor(blackoutMode[0] ? 0xAA000000 : 0x8838BDF8);
                canvas.drawRect(Math.min(startX, curX), Math.min(startY, curY),
                    Math.max(startX, curX), Math.max(startY, curY), boxPaint);
            }
            if (!watermark.isEmpty()) {
                canvas.save();
                canvas.rotate(-25f, vw * 0.5f, vh * 0.5f);
                canvas.drawText(watermark, dstRect.left + 12f, vh * 0.52f, wmPaint);
                canvas.restore();
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (dstRect.width() <= 1f || dstRect.height() <= 1f) return false;
            getParent().requestDisallowInterceptTouchEvent(true);
            float x = Math.max(dstRect.left, Math.min(dstRect.right, event.getX()));
            float y = Math.max(dstRect.top, Math.min(dstRect.bottom, event.getY()));
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                startX = curX = x;
                startY = curY = y;
                dragging = true;
                invalidate();
                return true;
            } else if (event.getAction() == MotionEvent.ACTION_MOVE && dragging) {
                curX = x;
                curY = y;
                invalidate();
                return true;
            } else if ((event.getAction() == MotionEvent.ACTION_UP || event.getAction() == MotionEvent.ACTION_CANCEL) && dragging) {
                dragging = false;
                if (Math.abs(curX - startX) > 10f && Math.abs(curY - startY) > 10f) {
                    float l = (Math.min(startX, curX) - dstRect.left) / dstRect.width();
                    float t = (Math.min(startY, curY) - dstRect.top) / dstRect.height();
                    float r = (Math.max(startX, curX) - dstRect.left) / dstRect.width();
                    float b = (Math.max(startY, curY) - dstRect.top) / dstRect.height();
                    regions.add(new RedactRegion(l, t, r, b, blackoutMode[0]));
                    notifyChanged();
                }
                invalidate();
                return true;
            }
            return super.onTouchEvent(event);
        }
    }

    private static List<Uri> queryRecentPhotos(Context ctx, int limit) {
        List<Uri> out = new ArrayList<>();
        try (Cursor c = ctx.getContentResolver().query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                new String[] { MediaStore.Images.Media._ID },
                null, null, MediaStore.Images.Media.DATE_MODIFIED + " DESC")) {
            if (c != null) {
                while (c.moveToNext() && out.size() < limit) {
                    out.add(android.content.ContentUris.withAppendedId(
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI, c.getLong(0)));
                }
            }
        } catch (Throwable ignored) { }
        return out;
    }

    private static String resolveName(Context ctx, Uri uri) {
        try (Cursor c = ctx.getContentResolver().query(uri,
                new String[] { android.provider.OpenableColumns.DISPLAY_NAME }, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                String n = c.getString(0);
                if (n != null && !n.trim().isEmpty()) return n.trim();
            }
        } catch (Throwable ignored) { }
        return "photo.jpg";
    }

    private static Bitmap decodeBounded(Context ctx, Uri uri, int maxSide) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            try (InputStream in = ctx.getContentResolver().openInputStream(uri)) {
                if (in == null) return null;
                BitmapFactory.decodeStream(in, null, bounds);
            }
            int sample = 1;
            int maxDim = Math.max(bounds.outWidth, bounds.outHeight);
            while (maxDim / (sample * 2) >= maxSide) sample *= 2;
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            try (InputStream in = ctx.getContentResolver().openInputStream(uri)) {
                if (in == null) return null;
                return BitmapFactory.decodeStream(in, null, opts);
            }
        } catch (Throwable e) {
            ZaxorLog.swallowedOnce(Patch.STRIP_PHOTO_EXIF, TAG, "decode failed", e);
            return null;
        }
    }

    private static Uri saveCleanJpeg(Context ctx, Bitmap bmp) {
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream(65536);
            bmp.compress(Bitmap.CompressFormat.JPEG, 92, bos);
            byte[] jpeg = bos.toByteArray();
            String fileName = "ZaloX0R_Redacted_" + System.currentTimeMillis() + ".jpg";
            if (Build.VERSION.SDK_INT >= 29) {
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
                cv.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
                cv.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/ZaloX0R");
                Uri uri = ctx.getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
                if (uri != null) {
                    try (OutputStream out = ctx.getContentResolver().openOutputStream(uri)) {
                        if (out != null) out.write(jpeg);
                    }
                    return uri;
                }
            } else {
                File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "ZaloX0R");
                if (!dir.exists()) dir.mkdirs();
                File f = new File(dir, fileName);
                try (FileOutputStream fos = new FileOutputStream(f)) {
                    fos.write(jpeg);
                }
                return Uri.fromFile(f);
            }
        } catch (Throwable e) {
            ZaxorLog.swallowedOnce(Patch.STRIP_PHOTO_EXIF, TAG, "save failed", e);
        }
        return null;
    }
}
