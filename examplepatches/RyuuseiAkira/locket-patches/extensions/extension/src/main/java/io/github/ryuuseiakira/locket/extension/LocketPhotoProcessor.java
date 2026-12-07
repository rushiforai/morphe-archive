// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketPhotoProcessor.java
// Java / Android API 26+ / No-Crop gallery photo blur fit & Polaroid/Cinema frame compositor

package io.github.ryuuseiakira.locket.extension;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Looper;
import android.os.SystemClock;

import java.lang.reflect.Method;
import java.util.Calendar;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Native photo processing helper powering {@link LocketPatchFeature#NO_CROP_GALLERY_FIT}
 * (No-Crop photos &amp; videos): replaces Locket's destructive 1:1 center-crop on non-square
 * gallery photo imports with a full uncropped photo over a fast Gaussian-blurred background,
 * archival Polaroid frame (white, darkroom black, or Polaroid + auto date), or Cinema Matte
 * border while tracking camera snapshots so live camera captures pass through untouched.
 *
 * <p>Adapted from {@code k4z3x0r/kazexor-patches} (GPL-3.0).
 */
@SuppressWarnings("unused")
public final class LocketPhotoProcessor {

    public static final String FIT_BLUR = "blur_fit";
    public static final String FIT_POLAROID_WHITE = "polaroid_white";
    public static final String FIT_POLAROID_BLACK = "polaroid_black";
    public static final String FIT_POLAROID_DATE = "polaroid_date";
    public static final String FIT_CINEMA_MATTE = "cinema_matte";

    private static final int MAX_PROCESSED_PATHS = 32;
    private static final int MAX_NO_CROP_CANVAS_PX = 2048;
    private static final int MAX_AVATAR_CROP_PX = 512;
    private static final long CAMERA_SOURCE_TTL_MS = 15_000L;

    private static final Object PATH_LOCK = new Object();
    private static final LinkedHashSet<String> PROCESSED_CAMERA_NAMES = new LinkedHashSet<>();

    // Guarded by PATH_LOCK.
    private static boolean lastManipulatorIsProcessedCamera;
    private static long lastManipulatorRecordedMs;

    private static volatile Method chatScreenCheckMethod;
    private static volatile boolean chatScreenMethodProbed;

    private LocketPhotoProcessor() {
    }

    // =========================================================================
    // Pure-JVM helpers (unit-tested without Android runtime)
    // =========================================================================

    /** Formats the clean Polaroid chin date label ({@code YYYY.MM.DD}) deterministically. */
    public static String formatPolaroidDate(long epochMillis, TimeZone tz) {
        Calendar cal = Calendar.getInstance(tz != null ? tz : TimeZone.getDefault(), Locale.US);
        cal.setTimeInMillis(epochMillis);
        int yearFull = cal.get(Calendar.YEAR);
        int month = cal.get(Calendar.MONTH) + 1;
        int day = cal.get(Calendar.DAY_OF_MONTH);
        return String.format(Locale.US, "%04d.%02d.%02d", yearFull, month, day);
    }

    /**
     * Returns {@code true} when a non-square image is about to be center-cropped into a 1:1 square
     * (Locket's gallery Moment import path). Already-square images and non-square crops pass
     * through untouched.
     */
    public static boolean shouldApplyNoCropSquareFit(int srcW, int srcH, double cropW, double cropH) {
        if (srcW <= 0 || srcH <= 0 || cropW <= 0.0 || cropH <= 0.0) {
            return false;
        }
        int minDim = Math.min(srcW, srcH);
        int aspectDiff = Math.abs(srcW - srcH);
        if (aspectDiff <= Math.max(4, Math.round(minDim * 0.04f))) {
            return false;
        }
        double cropMin = Math.min(cropW, cropH);
        boolean isSquareCrop = Math.abs(cropW - cropH) <= Math.max(4.0, cropMin * 0.03);
        if (!isSquareCrop) {
            return false;
        }
        return cropW < (srcW - 4.0) || cropH < (srcH - 4.0);
    }

    /**
     * Computes foreground destination rect {@code [left, top, right, bottom]} for placing a
     * {@code srcW x srcH} image uncropped inside a {@code canvasSize x canvasSize} square.
     */
    public static float[] computeNoCropForegroundRect(int srcW, int srcH, int canvasSize, String style) {
        if (srcW <= 0 || srcH <= 0 || canvasSize <= 0) {
            return new float[]{0f, 0f, 0f, 0f};
        }
        boolean polaroid = FIT_POLAROID_WHITE.equals(style)
                || FIT_POLAROID_BLACK.equals(style)
                || FIT_POLAROID_DATE.equals(style);
        boolean cinema = FIT_CINEMA_MATTE.equals(style);
        float padSide = polaroid ? canvasSize * 0.055f : (cinema ? canvasSize * 0.032f : 0f);
        float padTop = polaroid ? canvasSize * 0.055f : (cinema ? canvasSize * 0.032f : 0f);
        float padBottom = polaroid ? canvasSize * 0.135f : (cinema ? canvasSize * 0.032f : 0f);

        float availW = Math.max(1f, canvasSize - padSide * 2f);
        float availH = Math.max(1f, canvasSize - padTop - padBottom);
        float scale = Math.min(availW / (float) srcW, availH / (float) srcH);
        float drawW = srcW * scale;
        float drawH = srcH * scale;
        float left = padSide + (availW - drawW) * 0.5f;
        float top = padTop + (availH - drawH) * 0.5f;
        return new float[]{left, top, left + drawW, top + drawH};
    }

    static String extractFileNameKey(String pathOrUri) {
        if (pathOrUri == null || pathOrUri.isEmpty()) {
            return "";
        }
        String s = pathOrUri;
        int q = s.indexOf('?');
        if (q >= 0) {
            s = s.substring(0, q);
        }
        int slash = s.lastIndexOf('/');
        return slash >= 0 && slash + 1 < s.length() ? s.substring(slash + 1) : s;
    }

    // =========================================================================
    // Native Photo Capture Tracking & Gallery No-Crop Hooks
    // =========================================================================

    /**
     * Hooked from Nitro Image's {@code saveToFile(Bitmap, String, ImageFormat, int)}.
     * Records the camera temp filename so downstream {@code expo-image-manipulator} skips gallery
     * No-Crop framing on live camera captures, returning {@code src} untouched.
     */
    public static Bitmap processCameraSnapshot(Bitmap src, String outputPath) {
        if (src == null || src.isRecycled()) {
            return src;
        }
        String key = extractFileNameKey(outputPath);
        if (!key.isEmpty()) {
            synchronized (PATH_LOCK) {
                if (PROCESSED_CAMERA_NAMES.size() >= MAX_PROCESSED_PATHS) {
                    String oldest = PROCESSED_CAMERA_NAMES.iterator().next();
                    PROCESSED_CAMERA_NAMES.remove(oldest);
                }
                PROCESSED_CAMERA_NAMES.add(key);
            }
        }
        return src;
    }

    /**
     * Hooked from {@code expo-image-manipulator}'s URI context loader.
     * Flags whether the incoming image is a Nitro Camera temp file rather than a gallery import.
     */
    public static void recordManipulatorSourceUri(Uri uri) {
        String key = uri != null ? extractFileNameKey(uri.toString()) : "";
        long now = safeUptimeMillis();
        synchronized (PATH_LOCK) {
            lastManipulatorIsProcessedCamera = !key.isEmpty() && PROCESSED_CAMERA_NAMES.contains(key);
            lastManipulatorRecordedMs = now;
        }
    }

    static boolean consumeRecentProcessedCameraSource() {
        long now = safeUptimeMillis();
        synchronized (PATH_LOCK) {
            if (!lastManipulatorIsProcessedCamera) {
                return false;
            }
            lastManipulatorIsProcessedCamera = false;
            return (now - lastManipulatorRecordedMs) <= CAMERA_SOURCE_TTL_MS;
        }
    }

    /**
     * Hooked at the entry of {@code expo-image-manipulator}'s {@code CropTransformer.transform(Bitmap)}.
     * When No-Crop photos &amp; videos (and its {@link LocketPatchOption#NO_CROP_PHOTO_FIT} option)
     * is active on a non-square gallery photo, returns the full uncropped 1:1 framed image so the
     * caller bypasses the destructive square crop. Returns {@code null} to let stock cropping proceed.
     */
    public static Bitmap interceptCropAndProcess(Bitmap src, double cropW, double cropH) {
        if (src == null || src.isRecycled()) {
            return null;
        }
        if (consumeRecentProcessedCameraSource()) {
            return null;
        }
        if (cropW > 0.0 && cropH > 0.0 && Math.max(cropW, cropH) <= MAX_AVATAR_CROP_PX) {
            return null;
        }
        if (shouldSkipNonMomentCrop()) {
            return null;
        }
        if (!LocketPatchesSettings.isApplied(LocketPatchFeature.NO_CROP_GALLERY_FIT)
                || !LocketPatchesSettings.isActive(LocketPatchFeature.NO_CROP_GALLERY_FIT)
                || !LocketPatchesSettings.getOptionBoolean(LocketPatchOption.NO_CROP_PHOTO_FIT)) {
            return null;
        }
        int origW = src.getWidth();
        int origH = src.getHeight();
        if (!shouldApplyNoCropSquareFit(origW, origH, cropW, cropH)) {
            return null;
        }
        Bitmap bounded = null;
        Bitmap result = null;
        try {
            bounded = ensureSoftwareReadableBounded(src, MAX_NO_CROP_CANVAS_PX);
            if (bounded == null || bounded.isRecycled()) {
                return null;
            }
            String style = LocketPatchesSettings.getOptionString(LocketPatchOption.NO_CROP_FIT_STYLE);
            result = buildNoCropSquareBitmap(bounded, style);
            if (result == null) {
                return null;
            }
            LocketPatchesLogger.info("PhotoProcessor",
                    "Applied No-Crop (" + style + ") to " + origW + "x" + origH
                            + " -> " + result.getWidth() + "x" + result.getHeight());
            return result;
        } catch (Throwable t) {
            if (result != null && result != src && result != bounded && !result.isRecycled()) {
                result.recycle();
            }
            result = null;
            LocketPatchesLogger.warn("PhotoProcessor", "No-Crop fit fallback to stock crop: " + t.getMessage());
            return null;
        } finally {
            if (bounded != null && bounded != src && bounded != result && !bounded.isRecycled()) {
                bounded.recycle();
            }
        }
    }

    private static final long PREVIEW_DETACH_GRACE_MS = 10_000L;

    private static boolean shouldSkipNonMomentCrop() {
        if (isInChatScreenSafe()) {
            return true;
        }
        return hasAndroidMainLooper()
                && !(LocketGridDrawable.hasAnyAttachedPreview()
                || LocketGridDrawable.hasRecentlyAttachedPreview(PREVIEW_DETACH_GRACE_MS));
    }

    private static boolean hasAndroidMainLooper() {
        try {
            return Looper.getMainLooper() != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isInChatScreenSafe() {
        try {
            Method m = chatScreenCheckMethod;
            if (!chatScreenMethodProbed) {
                try {
                    m = LocketAppLock.class.getMethod("isInChatScreen");
                } catch (NoSuchMethodException fallback) {
                    m = LocketAppLock.class.getDeclaredMethod("isInChatArea");
                    m.setAccessible(true);
                }
                chatScreenCheckMethod = m;
                chatScreenMethodProbed = true;
            }
            if (m == null) {
                return false;
            }
            Object res = m.invoke(null);
            return res instanceof Boolean && ((Boolean) res).booleanValue();
        } catch (Throwable ignored) {
            chatScreenMethodProbed = true;
            return false;
        }
    }

    private static Bitmap ensureSoftwareReadable(Bitmap src) {
        if (src == null || src.isRecycled()) {
            return src;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && src.getConfig() == Bitmap.Config.HARDWARE) {
            Bitmap copy = src.copy(Bitmap.Config.ARGB_8888, false);
            return copy != null ? copy : src;
        }
        return src;
    }

    static Bitmap ensureSoftwareReadableBounded(Bitmap src, int maxEdgePx) {
        if (src == null || src.isRecycled()) {
            return src;
        }
        Bitmap readable = ensureSoftwareReadable(src);
        if (readable == null || readable.isRecycled() || maxEdgePx <= 0) {
            return readable;
        }
        int w = readable.getWidth();
        int h = readable.getHeight();
        int longest = Math.max(w, h);
        if (longest <= maxEdgePx || w <= 0 || h <= 0) {
            return readable;
        }
        float scale = (float) maxEdgePx / (float) longest;
        int targetW = Math.max(1, Math.round(w * scale));
        int targetH = Math.max(1, Math.round(h * scale));
        Bitmap scaled = Bitmap.createScaledBitmap(readable, targetW, targetH, true);
        if (scaled != null && scaled != readable && readable != src && !readable.isRecycled()) {
            readable.recycle();
        }
        return scaled != null ? scaled : readable;
    }

    // =========================================================================
    // No-Crop Blur Fit & Polaroid Frame Compositor
    // =========================================================================

    private static Bitmap buildNoCropSquareBitmap(Bitmap src, String style) {
        Bitmap readable = ensureSoftwareReadable(src);
        Bitmap out = null;
        try {
            int srcW = readable.getWidth();
            int srcH = readable.getHeight();
            int canvasSize = Math.min(MAX_NO_CROP_CANVAS_PX, Math.max(srcW, srcH));
            if (canvasSize <= 0) {
                return null;
            }

            out = Bitmap.createBitmap(canvasSize, canvasSize, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(out);

            boolean polaroidWhite = FIT_POLAROID_WHITE.equals(style) || FIT_POLAROID_DATE.equals(style);
            boolean polaroidBlack = FIT_POLAROID_BLACK.equals(style);
            boolean cinemaMatte = FIT_CINEMA_MATTE.equals(style);

            if (polaroidWhite) {
                canvas.drawColor(0xFFF7F5F0);
            } else if (polaroidBlack || cinemaMatte) {
                canvas.drawColor(cinemaMatte ? 0xFF0A0A0C : 0xFF111114);
            } else {
                Bitmap blurBg = createBlurredBackground(readable, 96, 6);
                if (blurBg != null) {
                    try {
                        Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
                        canvas.drawBitmap(blurBg, null, new Rect(0, 0, canvasSize, canvasSize), bgPaint);
                    } finally {
                        if (!blurBg.isRecycled()) {
                            blurBg.recycle();
                        }
                    }
                } else {
                    canvas.drawColor(0xFF141416);
                }
                canvas.drawColor(0x36000000);
            }

            float[] fg = computeNoCropForegroundRect(srcW, srcH, canvasSize, style);
            RectF dstRect = new RectF(fg[0], fg[1], fg[2], fg[3]);

            if (polaroidWhite || polaroidBlack || cinemaMatte) {
                Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                borderPaint.setStyle(Paint.Style.STROKE);
                borderPaint.setStrokeWidth(Math.max(1.5f, canvasSize * (cinemaMatte ? 0.0025f : 0.002f)));
                borderPaint.setColor(polaroidWhite ? 0x22000000 : (cinemaMatte ? 0x44FFFFFF : 0x2AFFFFFF));
                canvas.drawRect(dstRect, borderPaint);
            } else {
                Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                shadowPaint.setColor(0x40000000);
                float pad = Math.max(2f, canvasSize * 0.004f);
                canvas.drawRect(dstRect.left - pad, dstRect.top - pad, dstRect.right + pad, dstRect.bottom + pad, shadowPaint);
            }

            Paint fgPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            canvas.drawBitmap(readable, null, dstRect, fgPaint);

            if (FIT_POLAROID_DATE.equals(style)) {
                Paint chinPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                chinPaint.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
                chinPaint.setColor(0xB8332E2A);
                chinPaint.setTextAlign(Paint.Align.CENTER);
                float chinSize = Math.max(14f, canvasSize * 0.030f);
                chinPaint.setTextSize(chinSize);
                chinPaint.setLetterSpacing(0.14f);
                String dateLabel = formatPolaroidDate(System.currentTimeMillis(), TimeZone.getDefault());
                canvas.drawText(dateLabel, canvasSize * 0.5f, canvasSize * 0.945f, chinPaint);
            }
            return out;
        } catch (Throwable t) {
            if (out != null && !out.isRecycled()) {
                out.recycle();
            }
            throw t;
        } finally {
            if (readable != src && readable != null && !readable.isRecycled()) {
                readable.recycle();
            }
        }
    }

    /**
     * Generates a smooth center-cropped blurred square bitmap using a 2-pass separable box blur
     * (pure Java, API 26–35 compatible, zero RenderScript deprecation).
     */
    private static Bitmap createBlurredBackground(Bitmap src, int size, int radius) {
        int sw = src.getWidth();
        int sh = src.getHeight();
        int crop = Math.min(sw, sh);
        int ox = (sw - crop) / 2;
        int oy = (sh - crop) / 2;

        Bitmap small = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        try {
            Canvas c = new Canvas(small);
            Paint p = new Paint(Paint.FILTER_BITMAP_FLAG);
            c.drawBitmap(src, new Rect(ox, oy, ox + crop, oy + crop), new Rect(0, 0, size, size), p);

            int[] pixels = new int[size * size];
            int[] temp = new int[size * size];
            small.getPixels(pixels, 0, size, 0, 0, size, size);

            for (int pass = 0; pass < 2; pass++) {
                boxBlurHorizontal(pixels, temp, size, size, radius);
                boxBlurVertical(temp, pixels, size, size, radius);
            }
            small.setPixels(pixels, 0, size, 0, 0, size, size);
            return small;
        } catch (Throwable t) {
            if (!small.isRecycled()) {
                small.recycle();
            }
            throw t;
        }
    }

    private static void boxBlurHorizontal(int[] src, int[] dst, int w, int h, int r) {
        int div = r * 2 + 1;
        for (int y = 0; y < h; y++) {
            int row = y * w;
            int sr = 0;
            int sg = 0;
            int sb = 0;
            for (int i = -r; i <= r; i++) {
                int px = src[row + clamp(i, 0, w - 1)];
                sr += (px >> 16) & 0xff;
                sg += (px >> 8) & 0xff;
                sb += px & 0xff;
            }
            for (int x = 0; x < w; x++) {
                dst[row + x] = 0xFF000000 | ((sr / div) << 16) | ((sg / div) << 8) | (sb / div);
                int removePx = src[row + clamp(x - r, 0, w - 1)];
                int addPx = src[row + clamp(x + r + 1, 0, w - 1)];
                sr += ((addPx >> 16) & 0xff) - ((removePx >> 16) & 0xff);
                sg += ((addPx >> 8) & 0xff) - ((removePx >> 8) & 0xff);
                sb += (addPx & 0xff) - (removePx & 0xff);
            }
        }
    }

    private static void boxBlurVertical(int[] src, int[] dst, int w, int h, int r) {
        int div = r * 2 + 1;
        for (int x = 0; x < w; x++) {
            int sr = 0;
            int sg = 0;
            int sb = 0;
            for (int i = -r; i <= r; i++) {
                int px = src[clamp(i, 0, h - 1) * w + x];
                sr += (px >> 16) & 0xff;
                sg += (px >> 8) & 0xff;
                sb += px & 0xff;
            }
            for (int y = 0; y < h; y++) {
                dst[y * w + x] = 0xFF000000 | ((sr / div) << 16) | ((sg / div) << 8) | (sb / div);
                int removePx = src[clamp(y - r, 0, h - 1) * w + x];
                int addPx = src[clamp(y + r + 1, 0, h - 1) * w + x];
                sr += ((addPx >> 16) & 0xff) - ((removePx >> 16) & 0xff);
                sg += ((addPx >> 8) & 0xff) - ((removePx >> 8) & 0xff);
                sb += (addPx & 0xff) - (removePx & 0xff);
            }
        }
    }

    private static long safeUptimeMillis() {
        try {
            return SystemClock.uptimeMillis();
        } catch (Throwable ignored) {
            return System.currentTimeMillis();
        }
    }

    private static int clamp(int val, int min, int max) {
        return val < min ? min : Math.min(val, max);
    }
}
