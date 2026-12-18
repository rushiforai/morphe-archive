/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketGalleryPhotoUploader.java
// Java / Android API 26+ / Clean-room still-photo gallery uploader with optional Flash-button swap & auto-shutter

package app.zaxor.extension.locket;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.widget.Toast;

import java.io.InputStream;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Clean-room local still-photo uploader for Locket Widget.
 *
 * <p>Opens Android's privacy-preserving system Photo Picker ({@code ACTION_PICK_IMAGES} on API 33+,
 * falling back to {@code ACTION_OPEN_DOCUMENT} on API 26–32) restricted strictly to still images
 * ({@code image/*}) without requesting any storage permissions or altering any paid/Gold
 * entitlements. Decodes with OOM-safe power-of-2 subsampling and EXIF orientation correction,
 * applies the user's active No-Crop / Film Filter / LUT / Date Stamp pipeline via
 * {@link LocketPhotoProcessor#prepareGalleryUploadBitmap(Bitmap, int)}, stages the finished square
 * bitmap for Locket's review screen, and optionally triggers the camera shutter automatically once
 * the viewfinder returns to the foreground.
 */
@SuppressWarnings("unused")
public final class LocketGalleryPhotoUploader {

    public static final String BRIDGE_ACTION_PICK = "pick";
    public static final int MIN_UPLOAD_DIM_PX = 1020;
    public static final int MAX_UPLOAD_DIM_PX = 2160;
    public static final int DEFAULT_UPLOAD_DIM_PX = 1440;

    private static final String ACTION_PICK_IMAGES = "android.provider.action.PICK_IMAGES";
    private static final long PICKER_DEBOUNCE_MS = 550L;
    private static final long[] AUTO_SHUTTER_RETRY_DELAYS_MS = {200L, 260L, 340L, 450L, 600L};

    private static final ExecutorService DECODE_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "KazeXor-LocketGalleryDecode");
        t.setDaemon(true);
        return t;
    });
    private static volatile Handler mainHandler;
    private static volatile long lastLaunchUptimeMs;

    private LocketGalleryPhotoUploader() {
    }

    /** Returns {@code true} when Gallery Photo Upload is applied, enabled, and not paused. */
    public static boolean isFeatureActive() {
        return !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.GALLERY_PHOTO_UPLOAD)
                && LocketPatchesSettings.isActive(LocketPatchFeature.GALLERY_PHOTO_UPLOAD);
    }

    /** Returns {@code true} when tapping the Flash button is mapped to Gallery Photo Upload. */
    public static boolean isSwapFlashEnabled() {
        return isFeatureActive()
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.SWAP_FLASH_TO_GALLERY);
    }

    /** Returns {@code true} when a picked photo should automatically trigger the camera review screen. */
    public static boolean isAutoShutterEnabled() {
        return isFeatureActive()
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.GALLERY_UPLOAD_AUTO_SHUTTER);
    }

    /** Entry point invoked by {@link LocketBridgeDispatcher} on {@code "locket:gallery:pick"}. */
    public static void onFlashButtonGallerySignal() {
        if (!isFeatureActive()) {
            return;
        }
        postMain(() -> {
            if (!isFeatureActive() || LocketAppLock.isLocked() || LocketPanicShield.isShieldActive()) {
                return;
            }
            Activity host = LocketPatchesEntry.getCurrentActivity();
            if (host == null || host.isFinishing() || host.isDestroyed()) {
                LocketPatchesLogger.warn("GalleryUpload", "No resumed Activity available for gallery picker");
                return;
            }
            openPhotoPicker(host);
        });
    }

    /** Opens the system still-image picker via {@link LocketResultActivity} with zero storage permissions. */
    public static void openPhotoPicker(Activity host) {
        if (host == null || host.isFinishing() || host.isDestroyed()) {
            return;
        }
        if (!isFeatureActive()) {
            return;
        }
        long now = safeUptimeMs();
        if (now > 0L && (now - lastLaunchUptimeMs) < PICKER_DEBOUNCE_MS) {
            return;
        }
        lastLaunchUptimeMs = now;

        Intent pickerIntent = buildStillImagePickerIntent(host);
        final Context appCtx = host.getApplicationContext() != null ? host.getApplicationContext() : host;
        LocketPatchesLogger.info("GalleryUpload", "Launching system still-photo picker");

        LocketResultActivity.launch(host, pickerIntent, (resultCode, data) -> {
            if (resultCode != Activity.RESULT_OK || data == null) {
                LocketPatchesLogger.debug("GalleryUpload", "Photo selection cancelled");
                return;
            }
            Uri uri = data.getData();
            if (uri == null) {
                LocketPatchesLogger.warn("GalleryUpload", "Picker returned RESULT_OK with null URI");
                return;
            }
            processPickedUriAsync(appCtx, uri);
        });
    }

    private static Intent buildStillImagePickerIntent(Context context) {
        boolean allowVideo = LocketWave15NativeEngine.isCameraRollVideoUploadActive();
        if (Build.VERSION.SDK_INT >= 33) {
            Intent photoPicker = new Intent(ACTION_PICK_IMAGES);
            photoPicker.setType(allowVideo ? "*/*" : "image/*");
            if (allowVideo) {
                photoPicker.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"image/*", "video/*"});
            }
            try {
                if (context.getPackageManager() != null
                        && photoPicker.resolveActivity(context.getPackageManager()) != null) {
                    return photoPicker;
                }
            } catch (RuntimeException ignored) {
                // Fall back to SAF document picker.
            }
        }
        Intent openDoc = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        openDoc.addCategory(Intent.CATEGORY_OPENABLE);
        openDoc.setType(allowVideo ? "*/*" : "image/*");
        if (allowVideo) {
            openDoc.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"image/*", "video/*"});
        }
        openDoc.putExtra(Intent.EXTRA_LOCAL_ONLY, true);
        return openDoc;
    }

    private static void processPickedUriAsync(final Context appCtx, final Uri uri) {
        DECODE_EXECUTOR.execute(() -> {
            Bitmap decoded = null;
            Bitmap oriented = null;
            Bitmap prepared = null;
            try {
                ContentResolver resolver = appCtx.getContentResolver();
                if (resolver == null) {
                    showToastOnMain(appCtx, LocketI18n.tr(
                            "Không thể đọc ảnh từ thư viện.",
                            "Unable to read selected gallery photo."
                    ));
                    return;
                }
                String mime = null;
                try {
                    mime = resolver.getType(uri);
                } catch (RuntimeException ignored) {
                    // Some OEM pickers omit MIME type; decode validates still-image header below.
                }
                if (mime != null && mime.toLowerCase(Locale.US).startsWith("video/")) {
                    if (LocketWave15NativeEngine.isCameraRollVideoUploadActive()) {
                        LocketWave15NativeEngine.handlePickedVideoUriAsync(appCtx, uri);
                        return;
                    }
                    showToastOnMain(appCtx, LocketI18n.tr(
                            "Chỉ hỗ trợ chọn ảnh tĩnh từ thư viện.",
                            "Only still images are supported for gallery upload."
                    ));
                    return;
                }
                if (mime != null && !isStillImageMimeType(mime)) {
                    showToastOnMain(appCtx, LocketI18n.tr(
                            "Chỉ hỗ trợ chọn ảnh tĩnh từ thư viện.",
                            "Only still images are supported for gallery upload."
                    ));
                    return;
                }

                if (LocketWave15NativeEngine.isMotionPhotoExtractorActive()) {
                    java.io.File extractedMp4 = LocketMotionPhotoExtractor.extractEmbeddedMp4ToCache(appCtx, uri);
                    if (extractedMp4 != null) {
                        LocketWave15NativeEngine.stageLocalVideoFile(appCtx, extractedMp4);
                        return;
                    }
                }

                // Capture real EXIF metadata for Leica/EXIF signature if user enabled it.
                LocketExifMetadata.captureFromUri(appCtx, uri);

                boolean hqActive = LocketPatchesSettings.isApplied(LocketPatchFeature.HIGH_QUALITY_MEDIA)
                        && LocketPatchesSettings.isActive(LocketPatchFeature.HIGH_QUALITY_MEDIA);
                int configuredPx = LocketPatchesSettings.getOptionInt(LocketPatchOption.HQ_IMAGE_SIZE_PX);
                int targetDim = resolveTargetUploadDim(hqActive, configuredPx);

                decoded = decodeSampledBitmap(resolver, uri, targetDim);
                if (decoded == null || decoded.isRecycled()) {
                    showToastOnMain(appCtx, LocketI18n.tr(
                            "Không giải mã được tệp ảnh này. Hãy thử ảnh khác.",
                            "Could not decode this image file. Please try another photo."
                    ));
                    return;
                }

                int exifOrientation = readExifOrientation(resolver, uri);
                oriented = applyExifOrientation(decoded, exifOrientation);
                if (oriented != decoded && !decoded.isRecycled()) {
                    decoded.recycle();
                }
                decoded = null;

                prepared = LocketPhotoProcessor.prepareGalleryUploadBitmap(oriented, targetDim);
                if (prepared == null || prepared.isRecycled()) {
                    prepared = oriented;
                    oriented = null;
                }

                LocketTextStatusRenderer.stageNextCameraReview(prepared);
                LocketPatchesLogger.info("GalleryUpload",
                        "Staged gallery photo (" + prepared.getWidth() + "x" + prepared.getHeight() + ")");

                postMain(() -> onGalleryPhotoStagedOnMain(appCtx));
            } catch (Throwable t) {
                LocketPatchesLogger.warn("GalleryUpload", "Failed to prepare gallery photo: " + t.getMessage());
                showToastOnMain(appCtx, LocketI18n.tr(
                        "Lỗi nạp ảnh thư viện: " + (t.getMessage() != null ? t.getMessage() : "không xác định"),
                        "Failed to load gallery photo."
                ));
            } finally {
                if (prepared != null && !prepared.isRecycled()) {
                    prepared.recycle();
                }
                if (oriented != null && oriented != prepared && !oriented.isRecycled()) {
                    oriented.recycle();
                }
                if (decoded != null && !decoded.isRecycled()) {
                    decoded.recycle();
                }
            }
        });
    }

    private static void onGalleryPhotoStagedOnMain(final Context appCtx) {
        if (!LocketTextStatusRenderer.hasStagedNextReview()) {
            return;
        }
        if (isAutoShutterEnabled()) {
            scheduleAutoShutterAttempt(appCtx, 0);
        } else {
            showToastOnMain(appCtx, LocketI18n.tr(
                    "Đã nạp ảnh từ thư viện! Bấm nút chụp để xem trước & gửi.",
                    "Gallery photo ready! Tap shutter to preview & send."
            ));
        }
    }

    private static void scheduleAutoShutterAttempt(final Context appCtx, final int attempt) {
        if (attempt >= AUTO_SHUTTER_RETRY_DELAYS_MS.length) {
            if (LocketTextStatusRenderer.hasStagedNextReview()) {
                Activity act = LocketPatchesEntry.getCurrentActivity();
                Object mod = LocketJsChannel.getAttachedModule();
                LocketPatchesLogger.warn("GalleryUpload",
                        "Auto-shutter timed out waiting for viewfinder (activityReady="
                                + (act != null && !act.isFinishing() && !act.isDestroyed())
                                + ", vfVisible=" + LocketGridDrawable.hasVisibleCameraViewfinder()
                                + ", jsModule=" + (mod != null) + ")");
                showToastOnMain(appCtx, LocketI18n.tr(
                        "Đã nạp ảnh! Quay lại tab Camera và bấm nút chụp để gửi.",
                        "Photo staged! Return to Camera and tap shutter to preview & send."
                ));
            }
            return;
        }
        Handler h = resolveMainHandler();
        if (h == null) {
            return;
        }
        h.postDelayed(() -> {
            if (!LocketTextStatusRenderer.hasStagedNextReview()) {
                return;
            }
            Activity act = LocketPatchesEntry.getCurrentActivity();
            Object mod = LocketJsChannel.getAttachedModule();
            boolean viewfinderReady = act != null
                    && !act.isFinishing()
                    && !act.isDestroyed()
                    && !LocketResultActivity.isInFlight()
                    && LocketGridDrawable.hasVisibleCameraViewfinder();
            if (viewfinderReady && mod != null) {
                boolean emitted = LocketJsChannel.emit(mod, "timer", "fire", 0.0d);
                if (emitted) {
                    LocketGridDrawable.showCustomHud(LocketI18n.tr("🖼️ Đã nạp ảnh thư viện", "🖼️ Gallery Photo"));
                    LocketPatchesLogger.info("GalleryUpload", "Triggered auto-shutter for staged gallery photo");
                    return;
                }
            }
            scheduleAutoShutterAttempt(appCtx, attempt + 1);
        }, AUTO_SHUTTER_RETRY_DELAYS_MS[attempt]);
    }

    private static Bitmap decodeSampledBitmap(ContentResolver resolver, Uri uri, int targetDim) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream in = resolver.openInputStream(uri)) {
            if (in == null) {
                return null;
            }
            BitmapFactory.decodeStream(in, null, bounds);
        } catch (Exception ex) {
            LocketPatchesLogger.warn("GalleryUpload", "Bounds decode failed: " + ex.getMessage());
            return null;
        }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            LocketPatchesLogger.warn("GalleryUpload",
                    "Invalid image bounds (" + bounds.outWidth + "x" + bounds.outHeight + ") for URI: " + uri);
            return null;
        }
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = computeSampleSize(bounds.outWidth, bounds.outHeight, targetDim);
        opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
        opts.inMutable = false;
        try (InputStream in = resolver.openInputStream(uri)) {
            if (in == null) {
                return null;
            }
            return BitmapFactory.decodeStream(in, null, opts);
        } catch (OutOfMemoryError oom) {
            opts.inSampleSize = Math.max(2, opts.inSampleSize * 2);
            try (InputStream retry = resolver.openInputStream(uri)) {
                return retry != null ? BitmapFactory.decodeStream(retry, null, opts) : null;
            } catch (Exception ignored) {
                return null;
            }
        } catch (Exception ex) {
            LocketPatchesLogger.warn("GalleryUpload", "Bitmap decode failed: " + ex.getMessage());
            return null;
        }
    }

    private static int readExifOrientation(ContentResolver resolver, Uri uri) {
        try (InputStream in = resolver.openInputStream(uri)) {
            if (in == null) {
                return ExifInterface.ORIENTATION_NORMAL;
            }
            ExifInterface exif = new ExifInterface(in);
            return exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
        } catch (Exception ignored) {
            return ExifInterface.ORIENTATION_NORMAL;
        }
    }

    private static Bitmap applyExifOrientation(Bitmap src, int orientation) {
        int degrees = exifRotationDegrees(orientation);
        boolean flipH = exifNeedsHorizontalFlip(orientation);
        if (degrees == 0 && !flipH) {
            return src;
        }
        Matrix m = new Matrix();
        if (flipH) {
            m.postScale(-1f, 1f);
        }
        if (degrees != 0) {
            m.postRotate(degrees);
        }
        try {
            Bitmap transformed = Bitmap.createBitmap(src, 0, 0, src.getWidth(), src.getHeight(), m, true);
            return transformed != null ? transformed : src;
        } catch (OutOfMemoryError | RuntimeException ex) {
            LocketPatchesLogger.warn("GalleryUpload", "EXIF transform skipped: " + ex.getMessage());
            return src;
        }
    }

    // =========================================================================
    // Pure-JVM Unit-Testable Helpers
    // =========================================================================

    /**
     * Computes a power-of-2 {@code BitmapFactory.Options.inSampleSize} that preserves crisp detail
     * at or above {@code targetDim} on the shorter edge while capping 50–200 MP photos safely.
     */
    public static int computeSampleSize(int srcW, int srcH, int targetDim) {
        if (srcW <= 0 || srcH <= 0) {
            return 1;
        }
        int clampedTarget = Math.max(MIN_UPLOAD_DIM_PX, Math.min(MAX_UPLOAD_DIM_PX, targetDim));
        int minEdge = Math.min(srcW, srcH);
        int maxEdge = Math.max(srcW, srcH);
        int sample = 1;
        while ((minEdge / (sample * 2)) >= clampedTarget || (maxEdge / sample) > (clampedTarget * 3)) {
            sample *= 2;
            if (sample >= 32) {
                break;
            }
        }
        return sample;
    }

    /** Resolves target square export edge length (1020–2160 px) honoring High-Quality Media config. */
    public static int resolveTargetUploadDim(boolean hqActive, int configuredPx) {
        if (!hqActive) {
            return DEFAULT_UPLOAD_DIM_PX;
        }
        if (configuredPx < MIN_UPLOAD_DIM_PX) {
            return MIN_UPLOAD_DIM_PX;
        }
        if (configuredPx > MAX_UPLOAD_DIM_PX) {
            return MAX_UPLOAD_DIM_PX;
        }
        return configuredPx;
    }

    /** Maps Android EXIF orientation constants (1..8) to clockwise rotation degrees. */
    public static int exifRotationDegrees(int orientation) {
        switch (orientation) {
            case 6: // ORIENTATION_ROTATE_90
            case 7: // ORIENTATION_TRANSVERSE
                return 90;
            case 3: // ORIENTATION_ROTATE_180
            case 4: // ORIENTATION_FLIP_VERTICAL
                return 180;
            case 8: // ORIENTATION_ROTATE_270
            case 5: // ORIENTATION_TRANSPOSE
                return 270;
            default:
                return 0;
        }
    }

    /** Returns {@code true} for mirrored EXIF orientation tags (2, 4, 5, 7). */
    public static boolean exifNeedsHorizontalFlip(int orientation) {
        return orientation == 2 || orientation == 4 || orientation == 5 || orientation == 7;
    }

    /** Strictly restricts uploads to still images ({@code image/*}), rejecting videos cleanly. */
    public static boolean isStillImageMimeType(String mimeType) {
        if (mimeType == null) {
            return false;
        }
        String norm = mimeType.trim().toLowerCase(Locale.ROOT);
        return norm.startsWith("image/");
    }

    private static long safeUptimeMs() {
        try {
            return SystemClock.uptimeMillis();
        } catch (RuntimeException ignored) {
            return 0L;
        }
    }

    private static Handler resolveMainHandler() {
        Handler h = mainHandler;
        if (h == null) {
            Looper looper = Looper.getMainLooper();
            if (looper == null) {
                return null;
            }
            h = new Handler(looper);
            mainHandler = h;
        }
        return h;
    }

    private static void postMain(Runnable action) {
        Handler h = resolveMainHandler();
        if (h != null) {
            h.post(action);
        }
    }

    private static void showToastOnMain(final Context ctx, final String text) {
        if (ctx == null || text == null || text.isEmpty()) {
            return;
        }
        postMain(() -> {
            try {
                Toast.makeText(ctx, text, Toast.LENGTH_LONG).show();
            } catch (RuntimeException ignored) {
                // Ignore if context cannot display a Toast.
            }
        });
    }
}
