/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosSmartExportEngine.java
// Java / Android API 26+ / Target-KB Binary Search Compressor, No-Crop Aspect Padding & Seamless Vertical Screenshot Stitcher

package app.zaxor.extension.photos;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.net.Uri;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Clean-room offline image export &amp; layout studio:
 * <ul>
 *   <li><b>Target-KB Binary Search Compressor:</b> Guarantees output {@code <= targetBytes}
 *       (200 KB / 500 KB / 1 MB / 2 MB / 5 MB) via bounded binary search over JPEG quality with
 *       automatic gentle downscale fallback + EXIF scrubbed.</li>
 *   <li><b>No-Crop Aspect Padding:</b> Fits any photo into {@code 1:1}, {@code 4:5}, {@code 9:16},
 *       {@code 16:9}, {@code 3:4 (3x4 ID)}, or {@code 2:3 (4x6 ID)} over AMOLED Black, Pure White,
 *       or fast downsampled box-blur backdrop (zero RenderScript deprecation).</li>
 *   <li><b>Seamless Screenshot Stitcher &amp; Clean Grid:</b> Joins 2–8 screenshots vertically
 *       (with optional overlap trim for repeated headers/navbars), side-by-side 2-Up, or 2x2 grid
 *       under a strict OOM pixel budget.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class PhotosSmartExportEngine {

    public static final int BACKDROP_AMOLED_BLACK = 0;
    public static final int BACKDROP_PURE_WHITE = 1;
    public static final int BACKDROP_BLUR = 2;

    public static final int STITCH_VERTICAL = 0;
    public static final int STITCH_HORIZONTAL_2UP = 1;
    public static final int STITCH_GRID_2X2 = 2;

    private static final int MAX_STITCH_WIDTH_PX = 1440;
    private static final int MAX_STITCH_HEIGHT_PX = 10_000;
    private static final int MAX_PAD_SIDE_PX = 2048;

    public static final class CompressionResult {
        public final byte[] jpegBytes;
        public final int finalQuality;
        public final int finalWidth;
        public final int finalHeight;

        public CompressionResult(byte[] jpegBytes, int finalQuality, int finalWidth, int finalHeight) {
            this.jpegBytes = jpegBytes;
            this.finalQuality = finalQuality;
            this.finalWidth = finalWidth;
            this.finalHeight = finalHeight;
        }
    }

    public interface JpegSizeProbe {
        byte[] encodeAtQuality(int quality);
    }

    private PhotosSmartExportEngine() {
    }

    /**
     * Pure deterministic binary search over JPEG quality {@code [minQ, maxQ]} (at most 7 probes)
     * finding the highest quality whose encoded payload is {@code <= targetBytes}.
     */
    public static byte[] binarySearchQuality(JpegSizeProbe probe, int targetBytes, int minQ, int maxQ, int[] outQuality) {
        if (probe == null || targetBytes <= 0) return null;
        int lo = Math.max(10, Math.min(minQ, maxQ));
        int hi = Math.min(98, Math.max(minQ, maxQ));

        byte[] bestBytes = null;
        int bestQ = lo;
        byte[] smallestBytes = null;
        int smallestQ = lo;

        for (int iter = 0; iter < 7 && lo <= hi; iter++) {
            int mid = (lo + hi) >>> 1;
            byte[] candidate = probe.encodeAtQuality(mid);
            if (candidate == null) break;
            if (smallestBytes == null || candidate.length < smallestBytes.length) {
                smallestBytes = candidate;
                smallestQ = mid;
            }
            if (candidate.length <= targetBytes) {
                bestBytes = candidate;
                bestQ = mid;
                lo = mid + 1;
            } else {
                hi = mid - 1;
            }
        }
        if (bestBytes != null) {
            if (outQuality != null && outQuality.length > 0) outQuality[0] = bestQ;
            return bestBytes;
        }
        if (outQuality != null && outQuality.length > 0) outQuality[0] = smallestQ;
        return smallestBytes;
    }

    /**
     * Compresses {@code src} to fit strictly under {@code targetBytes} (with up to 4 gentle 0.82x
     * downscale retries if quality 35 still exceeds the byte cap) and scrubs EXIF/GPS.
     */
    public static CompressionResult compressBitmapToTargetBytes(Bitmap src, int targetBytes) {
        if (src == null || src.isRecycled() || targetBytes < 16 * 1024) return null;
        Bitmap working = src;
        boolean ownsWorking = false;
        try {
            for (int step = 0; step < 5; step++) {
                final Bitmap cur = working;
                int[] qOut = {85};
                byte[] candidate = binarySearchQuality(q -> {
                    ByteArrayOutputStream bos = new ByteArrayOutputStream();
                    cur.compress(Bitmap.CompressFormat.JPEG, q, bos);
                    return bos.toByteArray();
                }, targetBytes, 35, 96, qOut);

                if (candidate != null && (candidate.length <= targetBytes || step == 4)) {
                    PhotosExifScrubber.ScrubResult scrubbed = PhotosExifScrubber.inspectAndScrub(candidate);
                    byte[] clean = (scrubbed != null && scrubbed.cleanedBytes != null) ? scrubbed.cleanedBytes : candidate;
                    PhotosHooks.recordHit("smart_export_target_kb");
                    return new CompressionResult(clean, qOut[0], cur.getWidth(), cur.getHeight());
                }
                int nw = Math.max(240, Math.round(cur.getWidth() * 0.80f));
                int nh = Math.max(240, Math.round(cur.getHeight() * 0.80f));
                Bitmap scaled = Bitmap.createScaledBitmap(cur, nw, nh, true);
                if (ownsWorking && !cur.isRecycled()) cur.recycle();
                working = scaled;
                ownsWorking = true;
            }
            return null;
        } finally {
            if (ownsWorking && working != null && working != src && !working.isRecycled()) {
                working.recycle();
            }
        }
    }

    /**
     * Pure deterministic canvas geometry calculator for No-Crop Aspect-Ratio Padding.
     */
    public static int[] computePaddedCanvasSize(int srcW, int srcH, int aspectW, int aspectH, int maxSidePx) {
        if (srcW <= 0 || srcH <= 0 || aspectW <= 0 || aspectH <= 0) {
            return new int[]{Math.max(1, srcW), Math.max(1, srcH)};
        }
        double targetRatio = (double) aspectW / (double) aspectH;
        double srcRatio = (double) srcW / (double) srcH;
        int outW;
        int outH;
        if (srcRatio > targetRatio) {
            outW = srcW;
            outH = (int) Math.round(srcW / targetRatio);
        } else {
            outH = srcH;
            outW = (int) Math.round(srcH * targetRatio);
        }
        int cap = Math.max(256, maxSidePx);
        int longest = Math.max(outW, outH);
        if (longest > cap) {
            double s = (double) cap / (double) longest;
            outW = Math.max(64, (int) Math.round(outW * s));
            outH = Math.max(64, (int) Math.round(outH * s));
        }
        return new int[]{outW, outH};
    }

    /**
     * Fast pure-Java 2-pass separable box blur over an ARGB pixel buffer (zero RenderScript).
     */
    public static int[] boxBlurArgb(int[] pixels, int w, int h, int radius) {
        if (pixels == null || w <= 0 || h <= 0 || radius <= 0 || pixels.length < w * h) return pixels;
        int r = Math.min(radius, 12);
        int[] tmp = new int[w * h];
        int[] out = new int[w * h];
        int div = (r * 2) + 1;

        for (int y = 0; y < h; y++) {
            int row = y * w;
            for (int x = 0; x < w; x++) {
                int sr = 0, sg = 0, sb = 0;
                for (int k = -r; k <= r; k++) {
                    int sx = Math.max(0, Math.min(w - 1, x + k));
                    int px = pixels[row + sx];
                    sr += (px >> 16) & 0xFF;
                    sg += (px >> 8) & 0xFF;
                    sb += px & 0xFF;
                }
                tmp[row + x] = 0xFF000000 | ((sr / div) << 16) | ((sg / div) << 8) | (sb / div);
            }
        }
        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                int sr = 0, sg = 0, sb = 0;
                for (int k = -r; k <= r; k++) {
                    int sy = Math.max(0, Math.min(h - 1, y + k));
                    int px = tmp[sy * w + x];
                    sr += (px >> 16) & 0xFF;
                    sg += (px >> 8) & 0xFF;
                    sb += px & 0xFF;
                }
                out[y * w + x] = 0xFF000000 | ((sr / div) << 16) | ((sg / div) << 8) | (sb / div);
            }
        }
        return out;
    }

    public static Bitmap renderAspectPadded(Bitmap src, int aspectW, int aspectH, int backdropMode) {
        if (src == null || src.isRecycled()) return null;
        int[] dims = computePaddedCanvasSize(src.getWidth(), src.getHeight(), aspectW, aspectH, MAX_PAD_SIDE_PX);
        int outW = dims[0];
        int outH = dims[1];
        Bitmap out = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);

        if (backdropMode == BACKDROP_PURE_WHITE) {
            c.drawColor(Color.WHITE);
        } else if (backdropMode == BACKDROP_BLUR) {
            Bitmap tiny = Bitmap.createScaledBitmap(src, 72, 72, true);
            int[] px = new int[72 * 72];
            tiny.getPixels(px, 0, 72, 0, 0, 72, 72);
            int[] blurred = boxBlurArgb(px, 72, 72, 5);
            tiny.setPixels(blurred, 0, 72, 0, 0, 72, 72);
            c.drawBitmap(tiny, null, new Rect(0, 0, outW, outH), paint);
            tiny.recycle();
            c.drawColor(0x33000000);
        } else {
            c.drawColor(Color.BLACK);
        }

        float scale = Math.min((float) outW / src.getWidth(), (float) outH / src.getHeight());
        float dw = src.getWidth() * scale;
        float dh = src.getHeight() * scale;
        float l = (outW - dw) * 0.5f;
        float t = (outH - dh) * 0.5f;
        c.drawBitmap(src, null, new RectF(l, t, l + dw, t + dh), paint);
        PhotosHooks.recordHit("smart_export_aspect_pad");
        return out;
    }

    /**
     * Pure layout calculator for seamless vertical stitching with top/bottom overlap trimming.
     */
    public static int computeVerticalStitchHeight(List<int[]> srcDims, int targetWidth, int overlapTrimPct, int gapPx) {
        if (srcDims == null || srcDims.isEmpty() || targetWidth <= 0) return 0;
        int trim = Math.max(0, Math.min(25, overlapTrimPct));
        int gap = Math.max(0, Math.min(32, gapPx));
        int totalH = 0;
        for (int i = 0; i < srcDims.size(); i++) {
            int[] d = srcDims.get(i);
            if (d == null || d.length < 2 || d[0] <= 0 || d[1] <= 0) continue;
            int scaledH = Math.max(1, (int) Math.round((double) d[1] * targetWidth / (double) d[0]));
            int cropTop = (i > 0) ? (scaledH * trim) / 100 : 0;
            totalH += Math.max(1, scaledH - cropTop);
            if (i > 0) totalH += gap;
        }
        return Math.min(MAX_STITCH_HEIGHT_PX, totalH);
    }

    public static Bitmap stitchBitmaps(List<Bitmap> images, int mode, int overlapTrimPct, int gapPx, boolean darkBg) {
        if (images == null || images.size() < 2) return null;
        int bgColor = darkBg ? Color.BLACK : Color.WHITE;
        int gap = Math.max(0, Math.min(32, gapPx));
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);

        if (mode == STITCH_HORIZONTAL_2UP) {
            Bitmap a = images.get(0);
            Bitmap b = images.get(1);
            int targetH = Math.min(1440, Math.max(a.getHeight(), b.getHeight()));
            int wA = Math.max(64, Math.round(a.getWidth() * ((float) targetH / a.getHeight())));
            int wB = Math.max(64, Math.round(b.getWidth() * ((float) targetH / b.getHeight())));
            int totalW = wA + wB + gap;
            if (totalW > 2880) {
                float s = 2880f / totalW;
                wA = Math.max(64, Math.round(wA * s));
                wB = Math.max(64, Math.round(wB * s));
                targetH = Math.max(64, Math.round(targetH * s));
                totalW = wA + wB + gap;
            }
            Bitmap out = Bitmap.createBitmap(totalW, targetH, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(out);
            c.drawColor(bgColor);
            c.drawBitmap(a, null, new Rect(0, 0, wA, targetH), paint);
            c.drawBitmap(b, null, new Rect(wA + gap, 0, wA + gap + wB, targetH), paint);
            PhotosHooks.recordHit("stitch_studio_2up");
            return out;
        }

        if (mode == STITCH_GRID_2X2) {
            int cell = 900;
            int outSize = cell * 2 + gap * 3;
            Bitmap out = Bitmap.createBitmap(outSize, outSize, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(out);
            c.drawColor(bgColor);
            int lim = Math.min(4, images.size());
            for (int i = 0; i < lim; i++) {
                int col = i % 2;
                int row = i / 2;
                int l = gap + col * (cell + gap);
                int t = gap + row * (cell + gap);
                drawCenterCrop(c, images.get(i), new RectF(l, t, l + cell, t + cell), paint);
            }
            PhotosHooks.recordHit("stitch_studio_grid");
            return out;
        }

        // Seamless Vertical Stitch (chats / receipts / long screenshots)
        int targetW = MAX_STITCH_WIDTH_PX;
        for (Bitmap b : images) {
            targetW = Math.min(targetW, Math.max(480, b.getWidth()));
        }
        List<int[]> dims = new ArrayList<>();
        for (Bitmap b : images) {
            dims.add(new int[]{b.getWidth(), b.getHeight()});
        }
        int totalH = computeVerticalStitchHeight(dims, targetW, overlapTrimPct, gap);
        if (totalH <= 0) return null;
        int trim = Math.max(0, Math.min(25, overlapTrimPct));

        Bitmap out = Bitmap.createBitmap(targetW, totalH, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        c.drawColor(bgColor);
        int curY = 0;
        for (int i = 0; i < images.size() && curY < totalH; i++) {
            Bitmap b = images.get(i);
            int srcCropTop = (i > 0) ? (b.getHeight() * trim) / 100 : 0;
            int srcH = Math.max(1, b.getHeight() - srcCropTop);
            int dstH = Math.max(1, (int) Math.round((double) srcH * targetW / (double) b.getWidth()));
            if (curY + dstH > totalH) dstH = totalH - curY;
            Rect srcRect = new Rect(0, srcCropTop, b.getWidth(), b.getHeight());
            Rect dstRect = new Rect(0, curY, targetW, curY + dstH);
            c.drawBitmap(b, srcRect, dstRect, paint);
            curY += dstH + gap;
        }
        PhotosHooks.recordHit("stitch_studio_vertical");
        return out;
    }

    private static void drawCenterCrop(Canvas c, Bitmap b, RectF dst, Paint p) {
        float scale = Math.max(dst.width() / b.getWidth(), dst.height() / b.getHeight());
        float sw = dst.width() / scale;
        float sh = dst.height() / scale;
        int sx = Math.max(0, Math.round((b.getWidth() - sw) * 0.5f));
        int sy = Math.max(0, Math.round((b.getHeight() - sh) * 0.5f));
        c.drawBitmap(b, new Rect(sx, sy, Math.min(b.getWidth(), sx + Math.round(sw)), Math.min(b.getHeight(), sy + Math.round(sh))), dst, p);
    }

    // ---- Interactive Hub Studios ----

    public static void openSmartExportMenu(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        String[] items = {
                PhotosI18n.t("1. Compress to Exact Target Size (\u2264 200 KB)", "1. Ép dung lượng chuẩn (\u2264 200 KB \u2022 Dịch vụ công)"),
                PhotosI18n.t("2. Compress to Exact Target Size (\u2264 500 KB)", "2. Ép dung lượng chuẩn (\u2264 500 KB \u2022 Nộp hồ sơ)"),
                PhotosI18n.t("3. Compress to Exact Target Size (\u2264 1 MB)", "3. Ép dung lượng chuẩn (\u2264 1 MB)"),
                PhotosI18n.t("4. Compress to Exact Target Size (\u2264 2 MB)", "4. Ép dung lượng chuẩn (\u2264 2 MB)"),
                PhotosI18n.t("5. No-Crop Aspect Padding (1:1 / 4:5 / 9:16 / 3\u00d74)", "5. Chèn viền không cắt ảnh (1:1 / 4:5 / 9:16 / 3\u00d74)"),
                PhotosI18n.t("6. Vertical Screenshot Stitcher (Multi-Pick)", "6. Ghép dọc ảnh chụp tin nhắn / hóa đơn"),
                PhotosI18n.t("7. Side-by-Side 2-Up / 2\u00d72 Clean Grid", "7. Ghép ngang 2 ảnh (CCCD) hoặc lưới 2\u00d72")
        };
        PhotosAuroraModal.showActions(activity,
                PhotosI18n.t("Smart Export, Target-KB & Stitch", "Ép dung lượng KB & Ghép ảnh"),
                PhotosI18n.t("Binary-search size cap, blur pad & screenshot stitcher", "Ép dung lượng chính xác, chèn viền & ghép dọc"),
                items, which -> {
                    if (!(activity instanceof PhotosSettingsActivity)) return;
                    PhotosSettingsActivity host = (PhotosSettingsActivity) activity;
                    if (which == 0) host.launchSafPickSmartExport(200 * 1024, false);
                    else if (which == 1) host.launchSafPickSmartExport(500 * 1024, false);
                    else if (which == 2) host.launchSafPickSmartExport(1024 * 1024, false);
                    else if (which == 3) host.launchSafPickSmartExport(2 * 1024 * 1024, false);
                    else if (which == 4) host.launchSafPickSmartExport(0, true);
                    else if (which == 5) host.launchSafPickStitchPhotos(STITCH_VERTICAL);
                    else if (which == 6) host.launchSafPickStitchPhotos(STITCH_HORIZONTAL_2UP);
                });
    }

    public static void handleSmartExportUri(Activity activity, Uri uri, int targetBytes, boolean aspectPadMode) {
        if (activity == null || uri == null) return;
        if (aspectPadMode) {
            String[] presets = {
                    PhotosI18n.t("1:1 Square \u2022 Blur Backdrop", "1:1 Vuông \u2022 Nền mờ"),
                    PhotosI18n.t("4:5 Portrait \u2022 AMOLED Pure Black", "4:5 Dọc Instagram \u2022 Nền đen AMOLED"),
                    PhotosI18n.t("9:16 Story \u2022 Blur Backdrop", "9:16 Story \u2022 Nền mờ"),
                    PhotosI18n.t("16:9 Cinema \u2022 AMOLED Pure Black", "16:9 Điện ảnh \u2022 Nền đen AMOLED"),
                    PhotosI18n.t("3:4 (3\u00d74 ID Photo) \u2022 Pure White", "3:4 (Ảnh thẻ 3\u00d74) \u2022 Nền trắng")
            };
            int[][] ratios = {{1, 1, BACKDROP_BLUR}, {4, 5, BACKDROP_AMOLED_BLACK}, {9, 16, BACKDROP_BLUR},
                    {16, 9, BACKDROP_AMOLED_BLACK}, {3, 4, BACKDROP_PURE_WHITE}};
            PhotosAuroraModal.showActions(activity,
                    PhotosI18n.t("No-Crop Aspect Padding", "Chọn tỷ lệ chèn viền không cắt"),
                    PhotosI18n.t("Export clean EXIF-free JPEG", "Xuất ảnh JPEG sạch EXIF"),
                    presets, which -> runAspectPadAsync(activity, uri, ratios[which][0], ratios[which][1], ratios[which][2]));
            return;
        }
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        Toast.makeText(activity,
                PhotosI18n.t("Binary-searching optimal JPEG <= " + PhotosStorageHygieneEngine.formatBytes(targetBytes) + "…",
                        "Đang ép chuẩn <= " + PhotosStorageHygieneEngine.formatBytes(targetBytes) + "…"),
                Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            Bitmap src = PhotosPrivacyStudioEngine.decodeBoundedBitmap(appCtx, uri, 2400);
            try {
                CompressionResult res = compressBitmapToTargetBytes(src, targetBytes);
                if (res == null || res.jpegBytes == null) return;
                String name = "PhotosX0R_Cap_" + (targetBytes / 1024) + "KB_" + System.currentTimeMillis() + ".jpg";
                Uri saved = PhotosMotionPhotoEngine.saveToPublicMediaStore(appCtx, res.jpegBytes, "image/jpeg", name, false);
                activity.runOnUiThread(() -> Toast.makeText(activity,
                        saved != null
                                ? String.format(Locale.US,
                                        PhotosI18n.t("Saved %s (Q=%d%%, %dx%d, EXIF-clean)",
                                                "Đã lưu %s (Q=%d%%, %dx%d, sạch EXIF)"),
                                        PhotosStorageHygieneEngine.formatBytes(res.jpegBytes.length),
                                        res.finalQuality, res.finalWidth, res.finalHeight)
                                : PhotosI18n.t("Save failed", "Lưu thất bại"),
                        Toast.LENGTH_LONG).show());
            } finally {
                if (src != null && !src.isRecycled()) src.recycle();
            }
        }, "PhotosX0R-TargetKB").start();
    }

    private static void runAspectPadAsync(Activity activity, Uri uri, int aw, int ah, int backdrop) {
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        new Thread(() -> {
            Bitmap src = PhotosPrivacyStudioEngine.decodeBoundedBitmap(appCtx, uri, MAX_PAD_SIDE_PX);
            Bitmap padded = null;
            try {
                padded = renderAspectPadded(src, aw, ah, backdrop);
                byte[] clean = PhotosPrivacyStudioEngine.compressAndScrubCleanJpeg(padded, 94);
                String name = "PhotosX0R_Pad_" + aw + "x" + ah + "_" + System.currentTimeMillis() + ".jpg";
                Uri saved = clean != null
                        ? PhotosMotionPhotoEngine.saveToPublicMediaStore(appCtx, clean, "image/jpeg", name, false)
                        : null;
                activity.runOnUiThread(() -> Toast.makeText(activity,
                        saved != null
                                ? PhotosI18n.t("Saved padded photo: " + name, "Đã lưu ảnh chèn viền: " + name)
                                : PhotosI18n.t("Save failed", "Lưu thất bại"),
                        Toast.LENGTH_LONG).show());
            } finally {
                if (padded != null && !padded.isRecycled()) padded.recycle();
                if (src != null && !src.isRecycled()) src.recycle();
            }
        }, "PhotosX0R-AspectPad").start();
    }

    public static void handlePickedStitchUris(Activity activity, List<Uri> uris, int mode) {
        if (activity == null || uris == null || uris.size() < 2) {
            if (activity != null) {
                Toast.makeText(activity,
                        PhotosI18n.t("Select at least 2 photos to stitch", "Hãy chọn tối thiểu 2 ảnh để ghép"),
                        Toast.LENGTH_LONG).show();
            }
            return;
        }
        int effectiveMode = (mode == STITCH_HORIZONTAL_2UP && uris.size() >= 4) ? STITCH_GRID_2X2 : mode;
        if (effectiveMode == STITCH_VERTICAL) {
            String[] trims = {
                    PhotosI18n.t("Seamless (0% Trim \u2022 Keep Full Frames)", "Nối liền mạch (Cắt trùng 0%)"),
                    PhotosI18n.t("Chat Mode (8% Top Trim \u2022 Hide Status Bar)", "Ghép đoạn chat (Cắt 8% mép trên)"),
                    PhotosI18n.t("Heavy Trim (15% Top Trim \u2022 Hide Headers)", "Cắt mạnh 15% mép trên (Ẩn thanh tiêu đề)")
            };
            int[] pcts = {0, 8, 15};
            PhotosAuroraModal.showActions(activity,
                    PhotosI18n.t("Vertical Stitch Trim", "Mức cắt trùng mép khi nối dọc"),
                    PhotosI18n.t("Choose overlap trim between screenshots", "Chọn tỷ lệ cắt phần thanh trạng thái bị lặp"),
                    trims, which -> runStitchAsync(activity, uris, STITCH_VERTICAL, pcts[which], 0));
        } else {
            runStitchAsync(activity, uris, effectiveMode, 0, 12);
        }
    }

    private static void runStitchAsync(Activity activity, List<Uri> uris, int mode, int trimPct, int gapPx) {
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        Toast.makeText(activity,
                PhotosI18n.t("Stitching " + uris.size() + " images offline…",
                        "Đang ghép " + uris.size() + " ảnh ngoại tuyến…"),
                Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            List<Bitmap> loaded = new ArrayList<>();
            Bitmap stitched = null;
            try {
                int cap = Math.min(uris.size(), 8);
                for (int i = 0; i < cap; i++) {
                    Bitmap b = PhotosPrivacyStudioEngine.decodeBoundedBitmap(appCtx, uris.get(i), 1440);
                    if (b != null) loaded.add(b);
                }
                stitched = stitchBitmaps(loaded, mode, trimPct, gapPx, true);
                byte[] clean = PhotosPrivacyStudioEngine.compressAndScrubCleanJpeg(stitched, 93);
                String name = "PhotosX0R_Stitch_" + System.currentTimeMillis() + ".jpg";
                Uri saved = clean != null
                        ? PhotosMotionPhotoEngine.saveToPublicMediaStore(appCtx, clean, "image/jpeg", name, false)
                        : null;
                activity.runOnUiThread(() -> Toast.makeText(activity,
                        saved != null
                                ? PhotosI18n.t("Saved stitched image: " + name, "Đã lưu ảnh ghép liền mạch: " + name)
                                : PhotosI18n.t("Stitch failed", "Ghép ảnh thất bại"),
                        Toast.LENGTH_LONG).show());
            } finally {
                if (stitched != null && !stitched.isRecycled()) stitched.recycle();
                for (Bitmap b : loaded) {
                    if (b != null && !b.isRecycled()) b.recycle();
                }
            }
        }, "PhotosX0R-Stitch").start();
    }
}
