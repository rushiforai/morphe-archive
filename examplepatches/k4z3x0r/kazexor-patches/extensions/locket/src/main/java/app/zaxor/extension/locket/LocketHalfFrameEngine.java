/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketHalfFrameEngine.java
// Java / Android API 26+ / 35mm Half-Frame 2-in-1 Diptych Camera Pipeline & Studio Compositor

package app.zaxor.extension.locket;

import android.content.ContentValues;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.SystemClock;
import android.provider.MediaStore;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Authentic Olympus Pen F 35mm Half-Frame Diptych engine combining 2 sequential camera shots
 * (or 2 Gallery photos via Studio) into a side-by-side vertical half-frame film strip ({@code 1080x1080})
 * with authentic black divider gutter, frame indices ({@code 17A | 18A}), and optional Kodak sprockets.
 */
@SuppressWarnings("unused")
public final class LocketHalfFrameEngine {

    public static final String STYLE_CLASSIC_BLACK = "classic_black";
    public static final String STYLE_KODAK_SPROCKET = "kodak_sprocket";
    public static final String STYLE_MINIMAL_WHITE = "minimal_white";

    static final int STATE_NONE = 0;
    static final int STATE_BUFFERED = 1;
    static final int STATE_COMPOSITED = 2;

    private static final long STAGE_ONE_TTL_MS = 60_000L;
    private static final Object LOCK = LocketPhotoProcessor.CAMERA_MODE_LOCK;
    private static final ThreadLocal<Integer> LAST_SHOT_STATE = new ThreadLocal<>();

    private static volatile boolean armed;
    private static Bitmap stageOneBitmap;
    private static long stageOneCapturedMs;

    static int consumeLastShotState() {
        Integer v = LAST_SHOT_STATE.get();
        LAST_SHOT_STATE.remove();
        return v != null ? v : STATE_NONE;
    }

    private LocketHalfFrameEngine() {
    }

    public static boolean isFeatureActive() {
        return !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.HALF_FRAME_DIPTYCH)
                && LocketPatchesSettings.isActive(LocketPatchFeature.HALF_FRAME_DIPTYCH);
    }

    public static boolean isArmed() {
        return isFeatureActive() && armed;
    }

    public static void setArmed(boolean enable) {
        synchronized (LOCK) {
            armed = enable;
            if (enable) {
                // Mutually exclusive with Dual-Cam and Burst Photobooth capture so shots never clash.
                LocketDualCamEngine.disarmLocked();
                LocketBurstPhotoboothEngine.disarmLocked();
            } else {
                clearStageOneLocked();
            }
        }
        LocketGridDrawable.refreshAll();
    }

    /** Caller must hold {@link LocketPhotoProcessor#CAMERA_MODE_LOCK}. */
    static void disarmLocked() {
        armed = false;
        clearStageOneLocked();
    }

    public static boolean hasPendingStageOne() {
        synchronized (LOCK) {
            if (stageOneBitmap == null || stageOneBitmap.isRecycled()) {
                return false;
            }
            if (SystemClock.uptimeMillis() - stageOneCapturedMs > STAGE_ONE_TTL_MS) {
                clearStageOneLocked();
                return false;
            }
            return true;
        }
    }

    private static void clearStageOneLocked() {
        if (stageOneBitmap != null) {
            if (!stageOneBitmap.isRecycled()) {
                stageOneBitmap.recycle();
            }
            stageOneBitmap = null;
        }
        stageOneCapturedMs = 0L;
    }

    /** Hooked in {@link LocketPhotoProcessor}: Shot #1 buffers Left frame, Shot #2 builds complete Half-Frame Diptych. */
    public static Bitmap interceptCameraSnapshot(Bitmap shot) {
        LAST_SHOT_STATE.set(STATE_NONE);
        if (shot == null || shot.isRecycled() || !isArmed()) {
            return shot;
        }
        boolean completed = false;
        Bitmap result = shot;
        synchronized (LOCK) {
            if (stageOneBitmap != null && (SystemClock.uptimeMillis() - stageOneCapturedMs > STAGE_ONE_TTL_MS)) {
                clearStageOneLocked();
            }
            if (stageOneBitmap == null || stageOneBitmap.isRecycled()) {
                stageOneBitmap = shot.copy(Bitmap.Config.ARGB_8888, false);
                stageOneCapturedMs = SystemClock.uptimeMillis();
                LAST_SHOT_STATE.set(STATE_BUFFERED);
                LocketPatchesLogger.info("HalfFrame", "Buffered Frame 17A (" + shot.getWidth() + "x" + shot.getHeight() + ")");
                LocketGridDrawable.showTransientHud(
                        LocketI18n.tr("Half-Frame 1/2 (17A) — Chụp khung 18A!", "Half-Frame 1/2 (17A) — Snap frame 18A!")
                );
                return shot;
            }
            Bitmap leftShot = stageOneBitmap;
            stageOneBitmap = null;
            stageOneCapturedMs = 0L;
            try {
                String style = LocketPatchesSettings.getOptionString(LocketPatchOption.HALF_FRAME_STYLE);
                boolean swap = LocketPatchesSettings.getOptionBoolean(LocketPatchOption.HALF_FRAME_SWAP_SIDES);
                Bitmap merged = composeHalfFrame(leftShot, shot, style, swap, Math.max(1080, Math.min(1440, shot.getWidth())));
                if (merged != null) {
                    disarmLocked();
                    completed = true;
                    result = merged;
                    LAST_SHOT_STATE.set(STATE_COMPOSITED);
                    LocketGridDrawable.showTransientHud(
                            LocketI18n.tr("Đã ghép phim Half-Frame 17A | 18A!", "Half-Frame 17A | 18A merged!")
                    );
                }
            } catch (Throwable t) {
                LocketPatchesLogger.warn("HalfFrame", "Compose failed: " + t.getMessage());
            } finally {
                if (!leftShot.isRecycled()) {
                    leftShot.recycle();
                }
            }
        }
        if (completed) {
            LocketGridDrawable.refreshAll();
        }
        return result;
    }

    public static Bitmap composeHalfFrame(Bitmap leftImg, Bitmap rightImg, String styleRaw, boolean swap, int outSize) {
        if (leftImg == null || rightImg == null || leftImg.isRecycled() || rightImg.isRecycled()) {
            return null;
        }
        int size = Math.max(480, Math.min(2160, outSize));
        String style = normalizeStyle(styleRaw);
        Bitmap aRaw = swap ? rightImg : leftImg;
        Bitmap bRaw = swap ? leftImg : rightImg;
        Bitmap a = toSoftwareBitmap(aRaw);
        Bitmap b = toSoftwareBitmap(bRaw);
        if (a == null || b == null) {
            if (a != null && a != aRaw && !a.isRecycled()) a.recycle();
            if (b != null && b != bRaw && !b.isRecycled()) b.recycle();
            return null;
        }
        try {
            Bitmap out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(out);
            boolean light = STYLE_MINIMAL_WHITE.equals(style);
            c.drawColor(light ? 0xFFF5F3EE : 0xFF0A0A0C);

            float[][] rects = computeHalfFrameRects(size, style);
            Paint imgPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            drawCenterCropped(c, a, new RectF(rects[0][0], rects[0][1], rects[0][2], rects[0][3]), imgPaint);
            drawCenterCropped(c, b, new RectF(rects[1][0], rects[1][1], rects[1][2], rects[1][3]), imgPaint);

            if (STYLE_KODAK_SPROCKET.equals(style)) {
                drawSprocketBand(c, size, rects[0][1]);
            } else if (!light) {
                Paint txt = new Paint(Paint.ANTI_ALIAS_FLAG);
                txt.setColor(0xCCFFB800);
                txt.setTypeface(Typeface.MONOSPACE);
                txt.setTextSize(size * 0.022f);
                txt.setTextAlign(Paint.Align.CENTER);
                c.drawText("17A", (rects[0][0] + rects[0][2]) * 0.5f, size * 0.048f, txt);
                c.drawText("18A", (rects[1][0] + rects[1][2]) * 0.5f, size * 0.048f, txt);
            }
            return out;
        } finally {
            if (a != aRaw && !a.isRecycled()) a.recycle();
            if (b != bRaw && !b.isRecycled()) b.recycle();
        }
    }

    private static Bitmap toSoftwareBitmap(Bitmap src) {
        if (src == null || src.isRecycled()) return null;
        if (Build.VERSION.SDK_INT >= 26 && src.getConfig() == Bitmap.Config.HARDWARE) {
            return src.copy(Bitmap.Config.ARGB_8888, false);
        }
        return src;
    }

    private static void drawSprocketBand(Canvas c, int size, float frameTop) {
        Paint holePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        holePaint.setColor(0xFF26262C);
        float holeW = size * 0.048f;
        float holeH = size * 0.032f;
        float holeR = size * 0.008f;
        float topY = (frameTop - holeH) * 0.5f;
        float botY = size - frameTop + (frameTop - holeH) * 0.5f;
        for (int i = 0; i < 6; i++) {
            float cx = size * (0.145f + i * 0.142f);
            c.drawRoundRect(new RectF(cx - holeW * 0.5f, topY, cx + holeW * 0.5f, topY + holeH), holeR, holeR, holePaint);
            c.drawRoundRect(new RectF(cx - holeW * 0.5f, botY, cx + holeW * 0.5f, botY + holeH), holeR, holeR, holePaint);
        }
        Paint txt = new Paint(Paint.ANTI_ALIAS_FLAG);
        txt.setColor(0xE0FFB84D);
        txt.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        txt.setTextSize(size * 0.021f);
        txt.setTextAlign(Paint.Align.CENTER);
        c.drawText("KODAK HALF-FRAME  •  17A  |  18A", size * 0.5f, frameTop - size * 0.014f, txt);
    }

    private static void drawCenterCropped(Canvas canvas, Bitmap bmp, RectF dst, Paint paint) {
        int bw = bmp.getWidth();
        int bh = bmp.getHeight();
        float dstW = dst.width();
        float dstH = dst.height();
        if (bw <= 0 || bh <= 0 || dstW <= 0f || dstH <= 0f) return;
        float srcAspect = (float) bw / (float) bh;
        float dstAspect = dstW / dstH;
        Rect src;
        if (srcAspect > dstAspect) {
            int cropW = Math.max(1, Math.round(bh * dstAspect));
            int x = (bw - cropW) / 2;
            src = new Rect(x, 0, x + cropW, bh);
        } else {
            int cropH = Math.max(1, Math.round(bw / dstAspect));
            int y = (bh - cropH) / 2;
            src = new Rect(0, y, bw, y + cropH);
        }
        canvas.drawBitmap(bmp, src, dst, paint);
    }

    public static Uri exportToGallery(Context context, Bitmap bmp) {
        if (context == null || bmp == null || bmp.isRecycled()) {
            return null;
        }
        String ts = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        String fileName = "Locket_HalfFrame_" + ts + ".jpg";
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                Uri uri = insertAndWriteMediaStore(
                        context, fileName, Environment.DIRECTORY_DCIM + "/Locket", bmp);
                if (uri == null) {
                    uri = insertAndWriteMediaStore(
                            context, fileName, Environment.DIRECTORY_PICTURES + "/Locket", bmp);
                }
                if (uri != null) {
                    LocketPatchesLogger.info("HalfFrame", "Exported Half-Frame Diptych -> " + uri);
                }
                return uri;
            }
            File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM), "Locket");
            if (!dir.exists() && !dir.mkdirs()) {
                dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "Locket");
                if (!dir.exists() && !dir.mkdirs()) return null;
            }
            File outFile = new File(dir, fileName);
            try (FileOutputStream fos = new FileOutputStream(outFile)) {
                if (!bmp.compress(Bitmap.CompressFormat.JPEG, 95, fos)) return null;
            }
            MediaScannerConnection.scanFile(
                    context.getApplicationContext(),
                    new String[]{outFile.getAbsolutePath()},
                    new String[]{"image/jpeg"},
                    null
            );
            return Uri.fromFile(outFile);
        } catch (Throwable t) {
            LocketPatchesLogger.warn("HalfFrame", "Export failed: " + t.getMessage());
            return null;
        }
    }

    private static Uri insertAndWriteMediaStore(Context context, String fileName, String relPath, Bitmap bmp) {
        try {
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
            cv.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
            cv.put(MediaStore.Images.Media.RELATIVE_PATH, relPath);
            cv.put(MediaStore.Images.Media.IS_PENDING, 1);
            Uri uri = context.getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
            if (uri == null) {
                return null;
            }
            try (OutputStream os = context.getContentResolver().openOutputStream(uri)) {
                if (os == null || !bmp.compress(Bitmap.CompressFormat.JPEG, 95, os)) {
                    context.getContentResolver().delete(uri, null, null);
                    return null;
                }
            }
            ContentValues done = new ContentValues();
            done.put(MediaStore.Images.Media.IS_PENDING, 0);
            context.getContentResolver().update(uri, done, null, null);
            return uri;
        } catch (Throwable t) {
            LocketPatchesLogger.debug("HalfFrame", "MediaStore insert failed for " + relPath + ": " + t.getMessage());
            return null;
        }
    }

    // =========================================================================
    // Pure-JVM layout helpers (unit-tested without Android runtime)
    // =========================================================================

    public static String normalizeStyle(String raw) {
        if (STYLE_CLASSIC_BLACK.equals(raw) || STYLE_MINIMAL_WHITE.equals(raw)) {
            return raw;
        }
        return STYLE_KODAK_SPROCKET;
    }

    /** Returns {@code {leftRect[4], rightRect[4]}} for a square half-frame canvas. */
    public static float[][] computeHalfFrameRects(int size, String styleRaw) {
        String style = normalizeStyle(styleRaw);
        float padX = size * (STYLE_MINIMAL_WHITE.equals(style) ? 0.045f : 0.036f);
        float padY = size * (STYLE_KODAK_SPROCKET.equals(style) ? 0.115f : 0.072f);
        float gutter = size * 0.024f;
        float halfW = (size - padX * 2f - gutter) * 0.5f;
        float[] left = new float[]{padX, padY, padX + halfW, size - padY};
        float[] right = new float[]{padX + halfW + gutter, padY, size - padX, size - padY};
        return new float[][]{left, right};
    }
}
