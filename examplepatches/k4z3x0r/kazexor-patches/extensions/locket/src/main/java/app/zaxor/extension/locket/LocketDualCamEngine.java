/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketDualCamEngine.java
// Java / Android API 26+ / BeReal-style 2-Shot Dual-Camera PiP compositor & gallery exporter

package app.zaxor.extension.locket;

import android.content.ContentValues;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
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
 * 100% Non-Root BeReal-style Dual-Camera Picture-in-Picture (PiP) engine.
 *
 * <p>Operates via two complementary flows:
 * <ol>
 *   <li><b>Live 2-Shot Camera Pipeline</b>: When armed via the viewfinder {@code DUAL} drawer button,
 *       Shot #1 is buffered cleanly in memory (with a 60 s auto-expiry timeout) and Shot #2 is
 *       composited automatically into a crisp rounded-corner PiP overlay directly before upload.</li>
 *   <li><b>Interactive 2-Photo Gallery Studio</b>: Combine any two photos from the device gallery
 *       into a 1080x1080 BeReal-style Dual-Cam Moment exported to {@code DCIM/Locket/}.</li>
 * </ol>
 */
@SuppressWarnings("unused")
public final class LocketDualCamEngine {

    public static final String CORNER_TOP_LEFT = "top_left";
    public static final String CORNER_TOP_RIGHT = "top_right";
    public static final String CORNER_BOTTOM_LEFT = "bottom_left";
    public static final String CORNER_BOTTOM_RIGHT = "bottom_right";

    public static final String BORDER_GOLD_GLOW = "gold_glow";
    public static final String BORDER_WHITE = "white";
    public static final String BORDER_POLAROID = "polaroid";
    public static final String BORDER_DARK = "dark";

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

    private LocketDualCamEngine() {
    }

    public static boolean isFeatureActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.DUAL_CAMERA_PIP)
                && LocketPatchesSettings.isActive(LocketPatchFeature.DUAL_CAMERA_PIP);
    }

    public static boolean isArmed() {
        return isFeatureActive() && armed;
    }

    public static void setArmed(boolean enable) {
        synchronized (LOCK) {
            armed = enable;
            if (enable) {
                LocketHalfFrameEngine.disarmLocked();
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

    public static boolean toggleArmed() {
        boolean next = !isArmed();
        setArmed(next);
        return next;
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

    public static void cancelStageOne() {
        synchronized (LOCK) {
            clearStageOneLocked();
        }
        LocketGridDrawable.refreshAll();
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

    /**
     * Hooked inside {@link LocketPhotoProcessor#processCameraSnapshot(Bitmap, String)}.
     * When Dual-Cam mode is armed:
     * - Shot #1 buffers a clean copy and triggers the golden viewfinder Stage 1 banner.
     * - Shot #2 composites Shot #1 + Shot #2 into a single Dual-Cam PiP Moment and clears the buffer.
     */
    public static Bitmap interceptCameraSnapshot(Bitmap shot) {
        LAST_SHOT_STATE.set(STATE_NONE);
        if (shot == null || shot.isRecycled() || !isArmed()) {
            return shot;
        }
        boolean completed = false;
        Bitmap result = shot;
        synchronized (LOCK) {
            boolean expired = stageOneBitmap != null
                    && (SystemClock.uptimeMillis() - stageOneCapturedMs > STAGE_ONE_TTL_MS);
            if (expired) {
                clearStageOneLocked();
            }
            if (stageOneBitmap == null || stageOneBitmap.isRecycled()) {
                stageOneBitmap = shot.copy(Bitmap.Config.ARGB_8888, false);
                stageOneCapturedMs = SystemClock.uptimeMillis();
                LAST_SHOT_STATE.set(STATE_BUFFERED);
                LocketPatchesLogger.info("DualCam", "Buffered Stage 1 base shot (" + shot.getWidth() + "x" + shot.getHeight() + ")");
                LocketGridDrawable.showTransientHud(
                        LocketI18n.tr("Dual-Cam 1/2 — Chụp góc 2 để ghép PiP!", "Dual-Cam 1/2 — Snap 2nd lens for PiP!")
                );
                return shot;
            }
            Bitmap base = stageOneBitmap;
            stageOneBitmap = null;
            stageOneCapturedMs = 0L;
            try {
                String corner = LocketPatchesSettings.getOptionString(LocketPatchOption.DUAL_CAM_CORNER);
                String border = LocketPatchesSettings.getOptionString(LocketPatchOption.DUAL_CAM_BORDER_STYLE);
                int scalePct = LocketPatchesSettings.getOptionInt(LocketPatchOption.DUAL_CAM_PIP_SCALE_PCT);
                boolean swap = LocketPatchesSettings.getOptionBoolean(LocketPatchOption.DUAL_CAM_SWAP_MAIN_PIP);
                Bitmap merged = composeDualCam(base, shot, corner, border, scalePct, swap);
                if (merged != null) {
                    disarmLocked();
                    completed = true;
                    result = merged;
                    LAST_SHOT_STATE.set(STATE_COMPOSITED);
                    LocketPatchesLogger.info("DualCam",
                            "Composited Dual-Cam PiP (" + corner + ", " + border + ", " + scalePct + "%)");
                    LocketGridDrawable.showTransientHud(
                            LocketI18n.tr("✨ Đã ghép ảnh Dual-Cam PiP!", "✨ Dual-Cam PiP composed!")
                    );
                }
            } catch (Throwable t) {
                LocketPatchesLogger.warn("DualCam", "Composite failed, keeping single shot: " + t.getMessage());
            } finally {
                if (!base.isRecycled()) {
                    base.recycle();
                }
            }
        }
        if (completed) {
            LocketGridDrawable.refreshAll();
        }
        return result;
    }

    /** Composites {@code primary} (background) and {@code secondary} (rounded PiP inset) cleanly. */
    public static Bitmap composeDualCam(
            Bitmap primary,
            Bitmap secondary,
            String corner,
            String borderStyle,
            int scalePct,
            boolean swapMainPip
    ) {
        if (primary == null || primary.isRecycled() || secondary == null || secondary.isRecycled()) {
            return null;
        }
        Bitmap bgSrc = swapMainPip ? secondary : primary;
        Bitmap pipSrc = swapMainPip ? primary : secondary;
        Bitmap bgSw = toSoftwareBitmap(bgSrc);
        Bitmap pipSw = toSoftwareBitmap(pipSrc);
        if (bgSw == null || pipSw == null) {
            if (bgSw != null && bgSw != bgSrc && !bgSw.isRecycled()) bgSw.recycle();
            if (pipSw != null && pipSw != pipSrc && !pipSw.isRecycled()) pipSw.recycle();
            return null;
        }
        try {
            int outSize = Math.max(480, Math.min(1440, Math.max(bgSw.getWidth(), bgSw.getHeight())));
            Bitmap out = Bitmap.createBitmap(outSize, outSize, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(out);
            Paint imgPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);

            // 1. Draw center-cropped background photo.
            drawCenterCrop(canvas, bgSw, new RectF(0f, 0f, outSize, outSize), imgPaint);

            // 2. Compute safe PiP rectangle inside Locket's rounded squircle mask.
            float[] r = computePipRect(outSize, outSize, corner, scalePct);
            RectF pipRect = new RectF(r[0], r[1], r[2], r[3]);
            boolean polaroid = BORDER_POLAROID.equals(borderStyle);
            float radius = polaroid ? outSize * 0.018f : outSize * 0.036f;

            // Soft drop shadow behind PiP card.
            Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            shadowPaint.setColor(0x66000000);
            float shOff = outSize * 0.008f;
            RectF frameOuter = new RectF(
                    pipRect.left - (polaroid ? outSize * 0.012f : 0f),
                    pipRect.top - (polaroid ? outSize * 0.012f : 0f),
                    pipRect.right + (polaroid ? outSize * 0.012f : 0f),
                    pipRect.bottom + (polaroid ? outSize * 0.034f : 0f)
            );
            canvas.drawRoundRect(
                    new RectF(frameOuter.left, frameOuter.top + shOff, frameOuter.right, frameOuter.bottom + shOff),
                    radius, radius, shadowPaint
            );

            if (polaroid) {
                Paint paperPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                paperPaint.setColor(0xFFFAF8F4);
                canvas.drawRoundRect(frameOuter, radius, radius, paperPaint);
            }

            // 3. Draw clipped rounded PiP image.
            canvas.save();
            Path clip = new Path();
            float innerR = polaroid ? radius * 0.55f : radius;
            clip.addRoundRect(pipRect, innerR, innerR, Path.Direction.CW);
            canvas.clipPath(clip);
            drawCenterCrop(canvas, pipSw, pipRect, imgPaint);
            canvas.restore();

            // 4. Crisp border ring around PiP card.
            if (!polaroid) {
                Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
                stroke.setStyle(Paint.Style.STROKE);
                stroke.setStrokeWidth(Math.max(3f, outSize * 0.0055f));
                if (BORDER_GOLD_GLOW.equals(borderStyle)) {
                    int accent = LocketAccentColorEngine.getActiveAccentArgb();
                    stroke.setColor(accent);
                    stroke.setShadowLayer(outSize * 0.014f, 0f, 0f, accent);
                } else if (BORDER_DARK.equals(borderStyle)) {
                    stroke.setColor(0xE6141418);
                } else {
                    stroke.setColor(0xF5FFFFFF);
                }
                canvas.drawRoundRect(pipRect, innerR, innerR, stroke);
            }
            return out;
        } finally {
            if (bgSw != bgSrc && !bgSw.isRecycled()) bgSw.recycle();
            if (pipSw != pipSrc && !pipSw.isRecycled()) pipSw.recycle();
        }
    }

    private static Bitmap toSoftwareBitmap(Bitmap src) {
        if (src == null || src.isRecycled()) return null;
        if (Build.VERSION.SDK_INT >= 26 && src.getConfig() == Bitmap.Config.HARDWARE) {
            return src.copy(Bitmap.Config.ARGB_8888, false);
        }
        return src;
    }

    private static void drawCenterCrop(Canvas canvas, Bitmap src, RectF dst, Paint paint) {
        int sw = src.getWidth();
        int sh = src.getHeight();
        float dstAspect = dst.width() / Math.max(1f, dst.height());
        float srcAspect = (float) sw / Math.max(1f, (float) sh);
        Rect srcRect;
        if (srcAspect > dstAspect) {
            int newW = Math.max(1, Math.round(sh * dstAspect));
            int ox = (sw - newW) / 2;
            srcRect = new Rect(ox, 0, ox + newW, sh);
        } else {
            int newH = Math.max(1, Math.round(sw / dstAspect));
            int oy = (sh - newH) / 2;
            srcRect = new Rect(0, oy, sw, oy + newH);
        }
        canvas.drawBitmap(src, srcRect, dst, paint);
    }

    /** Saves a composed Dual-Cam JPEG cleanly to {@code DCIM/Locket/} using scoped storage on Android 10+. */
    public static Uri exportToGallery(Context context, Bitmap bmp) {
        if (context == null || bmp == null || bmp.isRecycled()) {
            return null;
        }
        String fileName = "Locket_DualCam_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date()) + ".jpg";
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                Uri uri = insertAndWriteDualCam(context, fileName, Environment.DIRECTORY_DCIM + "/Locket", bmp);
                if (uri == null) {
                    uri = insertAndWriteDualCam(context, fileName, Environment.DIRECTORY_PICTURES + "/Locket", bmp);
                }
                return uri;
            }
            File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM), "Locket");
            if (!dir.exists() && !dir.mkdirs()) {
                dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "Locket");
                if (!dir.exists() && !dir.mkdirs()) {
                    return null;
                }
            }
            File outFile = new File(dir, fileName);
            try (FileOutputStream fos = new FileOutputStream(outFile)) {
                if (!bmp.compress(Bitmap.CompressFormat.JPEG, 95, fos)) {
                    return null;
                }
            }
            MediaScannerConnection.scanFile(
                    context.getApplicationContext(),
                    new String[]{outFile.getAbsolutePath()},
                    new String[]{"image/jpeg"},
                    null
            );
            return Uri.fromFile(outFile);
        } catch (Throwable t) {
            LocketPatchesLogger.warn("DualCam", "Export failed: " + t.getMessage());
            return null;
        }
    }

    private static Uri insertAndWriteDualCam(Context context, String fileName, String relPath, Bitmap bmp) {
        Uri uri = null;
        try {
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
            cv.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
            cv.put(MediaStore.Images.Media.RELATIVE_PATH, relPath);
            cv.put(MediaStore.Images.Media.IS_PENDING, 1);
            uri = context.getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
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
            if (uri != null) {
                try {
                    context.getContentResolver().delete(uri, null, null);
                } catch (Throwable ignored) {
                }
            }
            return null;
        }
    }

    // =========================================================================
    // Pure-JVM geometry helpers (unit-tested without Android runtime)
    // =========================================================================

    public static String normalizeCorner(String raw) {
        if (CORNER_TOP_RIGHT.equals(raw) || CORNER_BOTTOM_LEFT.equals(raw) || CORNER_BOTTOM_RIGHT.equals(raw)) {
            return raw;
        }
        return CORNER_TOP_LEFT;
    }

    public static String normalizeBorderStyle(String raw) {
        if (BORDER_WHITE.equals(raw) || BORDER_POLAROID.equals(raw) || BORDER_DARK.equals(raw)) {
            return raw;
        }
        return BORDER_GOLD_GLOW;
    }

    /**
     * Computes PiP rectangle {@code [left, top, right, bottom]} in 3:4 portrait BeReal proportions,
     * inset safely from Locket's squircle corners and bottom caption bar.
     */
    public static float[] computePipRect(int canvasW, int canvasH, String corner, int scalePct) {
        int clampedPct = Math.max(22, Math.min(40, scalePct));
        float minDim = Math.min(canvasW, canvasH);
        float pipW = minDim * (clampedPct / 100.0f);
        float pipH = pipW * 1.24f;
        float marginX = minDim * 0.068f;
        float marginTop = minDim * 0.068f;
        // Keep bottom corners lifted slightly so Locket's bottom caption pill never covers the PiP.
        float marginBottom = minDim * 0.145f;

        String c = normalizeCorner(corner);
        boolean right = CORNER_TOP_RIGHT.equals(c) || CORNER_BOTTOM_RIGHT.equals(c);
        boolean bottom = CORNER_BOTTOM_LEFT.equals(c) || CORNER_BOTTOM_RIGHT.equals(c);
        float left = right ? (canvasW - marginX - pipW) : marginX;
        float top = bottom ? (canvasH - marginBottom - pipH) : marginTop;
        return new float[]{left, top, left + pipW, top + pipH};
    }
}
