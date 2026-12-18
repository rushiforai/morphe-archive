package app.morphe.extension.instants;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Outline;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaMetadataRetriever;
import android.os.Handler;
import android.os.SystemClock;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.ImageButton;

import java.io.File;
import java.lang.ref.WeakReference;

/**
 * Native bridge used by the Instants Morphe patch.
 *
 * Adds a small native gallery button over the camera (visible only on the Home route),
 * lets the user pick an image, and substitutes it for the camera bitmaps on the next
 * shutter press.
 */
public final class InstantsGalleryHelper {
    private static final int BUTTON_ID = 0x57414747;
    private static final int GEAR_ID = 0x57414748;
    private static final int PICKER_REQUEST = 0x5741;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static WeakReference<Activity> activityRef = new WeakReference<>(null);
    private static volatile Bitmap pendingBitmap;
    /** Thumbnail ("peek") of the gallery video that was just sent, for the header animation. */
    private static Bitmap videoPeek;
    private static long videoPeekAt;
    /** Last thumbnail built from the gallery photo, so a second call keeps the same bitmap. */
    private static Bitmap peekCache;
    /** 457: the HQ still render is expected for the capture in progress (gate passed with a gallery photo). */
    private static boolean hqExpected;
    /** 457: the gallery photo was already posted without filter; kept for the HQ render to filter it. */
    private static boolean lateServed;
    private static long lateServedAt;

    // A video picked from the gallery: the file (a private copy), its thumbnail and its stored size.
    private static File pendingVideoFile;
    private static Bitmap pendingVideoThumbnail;
    private static int pendingVideoWidth;
    private static int pendingVideoHeight;
    // Size to report for the video that replaced the recording, see substituteVideo.
    private static boolean videoSizeApplied;
    private static int videoSizeA;
    private static int videoSizeB;
    // True while the capture being posted is the gallery's, so the app's "save to photos" leaves the
    // camera roll alone (the picked photo or video is already on the device). Set by every
    // substitution, so the next real capture clears it again.
    private static boolean galleryCapture;
    // 457: true when the still renderer (HQ pipeline) already received the gallery image, so the
    // late hook in the camera view model must not replace the filtered result again.
    private static boolean stillSubstituted;
    /** When the latest gallery capture was made (uptime ms); its save to Photos is skipped for a while. */
    private static long galleryCaptureAt;
    /** The HQ renderer is about to draw a gallery photo: its camera-alignment transform must be skipped. */
    private static boolean identityAlign;
    // False while a screen other than the camera (Home) is on top of the navigation stack.
    private static volatile boolean cameraRoute = true;
    /** The unified screen shows the camera (true) or the friends' viewer (false). */
    private static volatile boolean cameraContent = true;
    private static volatile ImageButton button;
    private static volatile View gear;

    private InstantsGalleryHelper() {}

    public static void setActivity(Activity activity) {
        activityRef = new WeakReference<>(activity);
    }

    static Activity getActivity() {
        return activityRef.get();
    }

    /**
     * Called by the patched navigator whenever the top route changes (forward or back).
     * The gallery button belongs to the camera, which is the Home route; every other
     * route (settings, archive, ...) draws on top of it and must hide the button.
     */
    public static void onRoute(Object route) {
        boolean home = route == null || route.getClass().getName().endsWith("MoonshotRoute$Home");
        boolean changed = home != cameraRoute;
        cameraRoute = home;
        if (changed) MAIN.post(InstantsGalleryHelper::applyVisibility);
        InstantsGoBack.onRoute();
    }

    /**
     * Called whenever the unified Home screen is composed with its current content (CAMERA or
     * CONSUMPTION). It is the app's own state, so it is a reliable signal that the camera is not the
     * thing on screen.
     */
    public static void onContent(Object state) {
        boolean camera = !(state instanceof Enum) || "CAMERA".equals(((Enum<?>) state).name());
        if (camera != cameraContent) {
            cameraContent = camera;
            MAIN.post(InstantsGalleryHelper::applyVisibility);
        }
    }

    /** True while the Home route (camera and friends' viewer) is on top of the navigation stack. */
    static boolean isHomeRoute() {
        return cameraRoute;
    }

    // The button belongs to the camera: it is hidden on other routes and while the friends' viewer
    // is what the Home route shows (the viewer has its reply bar where the button sits).
    private static void applyVisibility() {
        ImageButton b = button;
        if (b != null) {
            b.setVisibility(onCameraScreen() && Wagg13Settings.isGalleryEnabled() ? View.VISIBLE : View.GONE);
        }
        View g = gear;
        if (g != null) {
            g.setVisibility(onCameraScreen() ? View.VISIBLE : View.GONE);
        }
    }

    /**
     * True only while the camera really is what the user sees: Home route on top, camera content (not
     * the friends' viewer) and the app's window focused (no permission prompt or system dialog above).
     */
    private static boolean onCameraScreen() {
        if (!cameraRoute || !cameraContent || InstantsGoBack.isViewerOnScreen()) return false;
        Activity activity = activityRef.get();
        return activity != null && activity.hasWindowFocus();
    }

    /** Re-applies the visibility, for when the screen shown by the Home route changes. */
    static void refreshVisibility() {
        applyVisibility();
    }

    /** Called every time the camera's control buttons are composed. */
    public static void onCameraComposed() {
        InstantsGoBack.onCameraComposed();
        ensureGalleryButton();
    }

    /**
     * Called by the patched "photo captured" callback with the camera's bitmap. When an image
     * was picked from the gallery it is returned instead, and released: it is used for one
     * capture only. A private mutable copy is handed out because the app draws on and recycles
     * the bitmaps it receives.
     */
    public static synchronized Bitmap substituteCaptured(Bitmap original) {
        Bitmap source = pendingBitmap;
        galleryCapture = source != null;
        if (galleryCapture) galleryCaptureAt = android.os.SystemClock.uptimeMillis();
        if (source == null) {
            // Um vídeo da galeria estava pendente, mas o usuário tirou uma foto: descarta o
            // vídeo (e avisa) para que ele não seja enviado de surpresa na próxima gravação.
            if (pendingVideoFile != null) discardPendingWithNotice(null, takePendingVideo(true));
            return original;
        }
        Bitmap copy;
        try {
            copy = copyForCapture(source);
        } catch (Throwable t) {
            Log.w(GalleryPickerFragment.TAG, "gallery photo copy failed", t);
            copy = null;
        }
        if (copy == null) {
            // Último recurso: sem memória nem para uma cópia reduzida. Trava de segurança: a foto
            // da câmera NUNCA segue no lugar da escolhida; vai uma foto preta (ou, com a trava
            // desligada, a da câmera como antes).
            return safetyFallback(original, source);
        }
        pendingBitmap = null;
        refreshButton(source);
        return copy;
    }

    /**
     * 457: called right before the native still renderer (HQ pipeline), which then applies the
     * camera's selected filter to the gallery image like it does to a camera shot.
     */
    public static synchronized Bitmap substituteStill(Bitmap original) {
        Bitmap result = substituteCaptured(original);
        if (result != original) result = letterboxTo(result, original);
        stillSubstituted = result != original;
        identityAlign = stillSubstituted;
        lateServed = false;
        hqExpected = false;
        Log.i(GalleryPickerFragment.TAG, "hq renderer input substituted=" + stillSubstituted + " "
                + describe(result) + " (camera " + describe(original) + ")");
        return result;
    }

    /**
     * 457: encode stage of the HQ pipeline. With no filter selected the renderer is skipped and the
     * camera's still would be encoded as is, so the pending gallery photo takes its place here.
     */
    public static synchronized Bitmap substituteEncoded(Bitmap original) {
        Bitmap source = pendingBitmap;
        if (stillSubstituted || source == null || original == null) {
            Log.i(GalleryPickerFragment.TAG, "hq encode input kept (renderer substituted=" + stillSubstituted
                    + ", pending=" + (source != null) + ")");
            return original;
        }
        Bitmap copy = null;
        try {
            copy = copyForCapture(source);
        } catch (Throwable t) {
            Log.w(GalleryPickerFragment.TAG, "gallery photo copy failed (encode)", t);
        }
        if (copy == null) {
            Bitmap black = safetyFallback(original, source);
            if (black != original) stillSubstituted = true;
            return black;
        }
        Bitmap result = fitTo(copy, original);
        galleryCapture = true;
        galleryCaptureAt = android.os.SystemClock.uptimeMillis();
        pendingBitmap = null;
        lateServed = false;
        hqExpected = false;
        stillSubstituted = true; // the view model must not substitute this result again
        refreshButton(source);
        Log.i(GalleryPickerFragment.TAG, "hq encode input substituted " + describe(result)
                + " (camera " + describe(original) + ")");
        return result;
    }

    /**
     * 457: the HQ pipeline aligns the camera still to the preview (a small shift/zoom) before
     * rendering. A gallery photo has nothing to align with, and the shift would push it off the
     * frame (black strip at the top), so the renderer is told to use no transform for it.
     * Returns true once per substituted render.
     */
    public static synchronized boolean takeIdentityAlignment() {
        boolean use = identityAlign;
        identityAlign = false;
        if (use) Log.i(GalleryPickerFragment.TAG, "hq alignment skipped for gallery photo");
        return use;
    }

    private static String describe(Bitmap bitmap) {
        return bitmap == null ? "null" : bitmap.getWidth() + "x" + bitmap.getHeight();
    }

    /**
     * The HQ renderer receives the full camera frame (portrait) and the pipeline then crops the
     * centered square out of the rendered result. So the square gallery photo is placed, uncropped,
     * in the middle of a canvas of the camera frame size, with its side equal to the frame's short
     * side: that centered square is exactly what survives the later crop (no zoom).
     */
    private static Bitmap letterboxTo(Bitmap photo, Bitmap reference) {
        if (photo == null || reference == null || reference.isRecycled()) return photo;
        int w = reference.getWidth(), h = reference.getHeight();
        if (w <= 0 || h <= 0 || (photo.getWidth() == w && photo.getHeight() == h)) return photo;
        try {
            int pw = photo.getWidth(), ph = photo.getHeight();
            float scale = Math.min((float) w / pw, (float) h / ph);
            int dw = Math.max(1, Math.round(pw * scale)), dh = Math.max(1, Math.round(ph * scale));
            Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(out);
            canvas.drawColor(0xFF000000);
            Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
            int left = (w - dw) / 2, top = (h - dh) / 2;
            canvas.drawBitmap(photo, null, new Rect(left, top, left + dw, top + dh), paint);
            Log.i(GalleryPickerFragment.TAG, "letterbox " + pw + "x" + ph + " -> " + dw + "x" + dh
                    + " in " + w + "x" + h);
            photo.recycle();
            return out;
        } catch (OutOfMemoryError e) {
            return photo;
        }
    }

    /**
     * The HQ stages work on bitmaps of the output size: a gallery photo of another size or aspect
     * would be cropped (zoomed) or stretched by them. Returns the photo scaled to the reference's
     * size, center-cropped first when the aspect differs. Releases the input when it is replaced.
     */
    private static Bitmap fitTo(Bitmap photo, Bitmap reference) {
        if (photo == null || reference == null || reference.isRecycled()) return photo;
        int w = reference.getWidth(), h = reference.getHeight();
        if (w <= 0 || h <= 0 || (photo.getWidth() == w && photo.getHeight() == h)) return photo;
        try {
            int sw = photo.getWidth(), sh = photo.getHeight();
            int cw = sw, ch = sh;
            if ((long) sw * h > (long) sh * w) cw = Math.max(1, (int) ((long) sh * w / h));
            else ch = Math.max(1, (int) ((long) sw * h / w));
            Bitmap cropped = (cw == sw && ch == sh) ? photo
                    : Bitmap.createBitmap(photo, (sw - cw) / 2, (sh - ch) / 2, cw, ch);
            Bitmap scaled = Bitmap.createScaledBitmap(cropped, w, h, true);
            if (cropped != photo && cropped != scaled) cropped.recycle();
            Bitmap mutable = scaled.isMutable() && scaled.getConfig() == Bitmap.Config.ARGB_8888
                    ? scaled : scaled.copy(Bitmap.Config.ARGB_8888, true);
            if (mutable != scaled && scaled != photo) scaled.recycle();
            if (mutable == null) return photo;
            if (mutable != photo) photo.recycle();
            return mutable;
        } catch (OutOfMemoryError e) {
            return photo;
        }
    }

    /**
     * 457: called when the camera view model receives the captured bitmap. If the HQ pipeline was
     * skipped (flag off, flash, dual camera...) the gallery image is substituted here, without the
     * native filter; otherwise the already filtered result is left alone.
     */
    public static synchronized Bitmap substituteLateCaptured(Bitmap captured) {
        if (stillSubstituted) {
            stillSubstituted = false;
            Log.i(GalleryPickerFragment.TAG, "captured photo already rendered with the filter");
            return captured;
        }
        Bitmap source = pendingBitmap;
        if (hqExpected && source != null) {
            // The app posts the camera frame first and then replaces it with the HQ render, which is
            // where the filter is applied. Post the gallery photo now (no filter) but keep it pending,
            // so that the HQ render (substituteStill) still gets it; if that never happens it expires.
            Bitmap copy = copyForCapture(source);
            if (copy != null) {
                galleryCapture = true;
                galleryCaptureAt = android.os.SystemClock.uptimeMillis();
                lateServed = true;
                lateServedAt = android.os.SystemClock.uptimeMillis();
                MAIN.postDelayed(() -> expireLateServed(source), 20000);
                Log.i(GalleryPickerFragment.TAG, "late substitution (no filter, kept for the HQ render)");
                return copy;
            }
        }
        Bitmap result = substituteCaptured(captured);
        stillSubstituted = false;
        Log.i(GalleryPickerFragment.TAG, "late substitution (no filter) done=" + (result != captured));
        return result;
    }

    /**
     * 457: the HQ still pipeline is behind an experiment flag that is off on many accounts
     * ("QuickSnapHqStill: stage=skipped reason=gate_disabled"). A pending gallery photo turns it on,
     * because only that pipeline renders the selected filter onto a still image.
     */
    public static synchronized boolean forceHqGate(boolean enabled) {
        stillSubstituted = false;
        identityAlign = false;
        // Leftover of an earlier capture whose HQ render never ran. The gate can also be evaluated
        // twice for the same capture, so only photos served a few seconds ago count as stale.
        if (lateServed && android.os.SystemClock.uptimeMillis() - lateServedAt > 6000) dropStalePending(null);
        hqExpected = pendingBitmap != null && Wagg13Settings.isGalleryFiltersEnabled();
        boolean force = enabled || (pendingBitmap != null && Wagg13Settings.isGalleryFiltersEnabled());
        Log.i(GalleryPickerFragment.TAG, "hq gate enabled=" + enabled + " pending=" + (pendingBitmap != null)
                + " -> " + force);
        return force;
    }

    private static synchronized void expireLateServed(Bitmap source) {
        dropStalePending(source);
    }

    /** Drops the pending photo that was already posted unfiltered (only if it is still {@code only}, when given). */
    private static void dropStalePending(Bitmap only) {
        if (!lateServed || (only != null && pendingBitmap != only)) return;
        Bitmap old = pendingBitmap;
        pendingBitmap = null;
        lateServed = false;
        hqExpected = false;
        refreshButton(old);
    }

    /**
     * Cópia mutável da imagem escolhida (o app desenha nela e a recicla). Se faltar memória,
     * tenta de novo após o coletor de lixo e, por fim, com metade do tamanho, para nunca
     * trocar a imagem escolhida pela foto da câmera sem necessidade.
     */
    private static Bitmap copyForCapture(Bitmap source) {
        for (int attempt = 0; attempt < 2; attempt++) {
            try {
                Bitmap copy = source.copy(Bitmap.Config.ARGB_8888, true);
                if (copy != null) return copy;
            } catch (OutOfMemoryError ignored) {
                // Tenta de novo abaixo.
            }
            System.gc();
        }
        try {
            Bitmap scaled = Bitmap.createScaledBitmap(
                    source, Math.max(1, source.getWidth() / 2), Math.max(1, source.getHeight() / 2), true);
            if (scaled == source) return null;
            if (scaled.isMutable() && scaled.getConfig() == Bitmap.Config.ARGB_8888) return scaled;
            Bitmap mutable = scaled.copy(Bitmap.Config.ARGB_8888, true);
            scaled.recycle();
            return mutable;
        } catch (OutOfMemoryError e) {
            return null;
        }
    }

    /**
     * Safety lock: a gallery photo was picked but could not be handed to the app. Instead of letting
     * the camera's picture go out in its place, a black picture of the same size is posted. Only
     * called when a gallery photo was pending, so a normal camera shot never gets here.
     */
    private static Bitmap safetyFallback(Bitmap original, Bitmap source) {
        if (!Wagg13Settings.isSafetyLockEnabled() || original == null) {
            galleryCapture = false;
            toastOnMain(InstantsStrings.imageFailed(activityRef.get()));
            return original;
        }
        Bitmap black = null;
        int w = Math.max(1, original.getWidth()), h = Math.max(1, original.getHeight());
        for (int div = 1; div <= 8 && black == null; div *= 2) {
            try {
                black = Bitmap.createBitmap(Math.max(1, w / div), Math.max(1, h / div), Bitmap.Config.ARGB_8888);
                black.eraseColor(0xFF000000);
            } catch (Throwable t) {
                black = null;
                System.gc();
            }
        }
        if (black == null) {
            galleryCapture = false;
            return original; // not even a black picture fits in memory
        }
        galleryCapture = true; // black picture: nothing to save to Photos either
        galleryCaptureAt = android.os.SystemClock.uptimeMillis();
        pendingBitmap = null;
        lateServed = false;
        hqExpected = false;
        refreshButton(source);
        Log.w(GalleryPickerFragment.TAG, "safety lock: gallery photo failed, posting a black picture");
        toastOnMain(ModStrings.get(ModStrings.LOCK_TOAST));
        return black;
    }

    /** Descarta a seleção pendente do outro tipo de mídia e avisa o usuário. */
    private static void discardPendingWithNotice(Bitmap bitmap, Bitmap thumbnail) {
        refreshButton(bitmap, thumbnail);
        toastOnMain(InstantsStrings.selectionCleared(activityRef.get()));
    }

    private static void toastOnMain(String message) {
        final Activity activity = activityRef.get();
        if (activity == null || message == null) return;
        MAIN.post(() -> android.widget.Toast.makeText(activity, message, android.widget.Toast.LENGTH_SHORT).show());
    }

    /**
     * Called by the patched "save to photos" step before it writes the capture to the gallery.
     * True when the capture being saved came from the gallery. Not cleared here: one capture can
     * try more than one save (the JPEG path falls back to the Bitmap one), and all must be skipped.
     */
    public static synchronized boolean isGalleryCapture() {
        return galleryCapture;
    }

    /**
     * 457: asked by the media saver (photo, JPEG and video writers) before it writes to the user's
     * Photos. True for the capture just posted from the gallery (it is already there, so saving
     * would only duplicate it). Limited to a short window so later manual downloads are untouched.
     */
    public static synchronized boolean shouldSkipSave() {
        if (!galleryCapture || !Wagg13Settings.isSkipGallerySaveEnabled()) return false;
        boolean recent = android.os.SystemClock.uptimeMillis() - galleryCaptureAt < 90000;
        if (recent) Log.i(GalleryPickerFragment.TAG, "save to Photos skipped for gallery capture");
        return recent;
    }

    public static synchronized void setPendingBitmap(Bitmap bitmap) {
        Bitmap old = pendingBitmap;
        Bitmap oldThumbnail = takePendingVideo(true);
        lateServed = false;
        pendingBitmap = bitmap;
        refreshButton(old, oldThumbnail);
    }

    /** Long-pressing the gallery shortcut cancels the pending media selection. */
    public static synchronized void clearPendingMedia() {
        Bitmap old = pendingBitmap;
        pendingBitmap = null;
        lateServed = false;
        refreshButton(old, takePendingVideo(true));
    }

    public static synchronized void setPendingVideo(File file, Bitmap thumbnail, int width, int height) {
        Bitmap old = pendingBitmap;
        Bitmap oldThumbnail = takePendingVideo(true);
        pendingBitmap = null;
        pendingVideoFile = file;
        pendingVideoThumbnail = thumbnail;
        pendingVideoWidth = width;
        pendingVideoHeight = height;
        refreshButton(old, oldThumbnail);
    }

    /**
     * Limpa o vídeo pendente e devolve a miniatura (quem chama deve liberá-la depois). Com
     * [deleteFile] true o arquivo copiado no cache também é apagado; é false quando o arquivo
     * foi entregue ao app para envio, porque o envio pode ser assíncrono.
     */
    private static Bitmap takePendingVideo(boolean deleteFile) {
        File file = pendingVideoFile;
        pendingVideoFile = null;
        if (deleteFile && file != null) file.delete();
        Bitmap thumbnail = pendingVideoThumbnail;
        pendingVideoThumbnail = null;
        return thumbnail;
    }

    /**
     * Called with the bitmap the app uses to build the "peek" thumbnail of a new Instant: the one that
     * flies to the header after posting and ends up in the header's archive thumbnail. A camera capture
     * keeps its own bitmap; when a gallery photo (or video) is the one being sent, its picture is used
     * so the animation and the thumbnail show what was actually posted.
     */
    public static synchronized Bitmap substituteThumbnail(Bitmap original) {
        try {
            if (original == null || original == peekCache) return original;
            Bitmap source = pendingBitmap;
            if (source != null && !source.isRecycled()) {
                int max = 720;
                int w = source.getWidth(), h = source.getHeight();
                float scale = Math.min(1f, (float) max / Math.max(w, h));
                Bitmap thumb = scale < 1f
                        ? Bitmap.createScaledBitmap(source, Math.max(1, Math.round(w * scale)),
                                Math.max(1, Math.round(h * scale)), true)
                        : source.copy(Bitmap.Config.ARGB_8888, false);
                if (thumb != null) {
                    peekCache = thumb;
                    Log.i(GalleryPickerFragment.TAG, "peek thumbnail: gallery photo " + thumb.getWidth() + "x"
                            + thumb.getHeight() + " instead of the camera frame");
                    return thumb;
                }
            }
            Bitmap video = videoPeek;
            if (video != null && !video.isRecycled()
                    && SystemClock.uptimeMillis() - videoPeekAt < 15000) {
                videoPeek = null;
                peekCache = video;
                Log.i(GalleryPickerFragment.TAG, "peek thumbnail: gallery video frame");
                return video;
            }
        } catch (Throwable t) {
            Log.w(GalleryPickerFragment.TAG, "peek thumbnail not replaced", t);
        }
        return original;
    }

    /**
     * Called by the patched "video recorded" step with the recording and its two reported
     * dimensions. When a video was picked from the gallery its file is returned instead, and
     * released (one capture only). The recorded file is not touched.
     */
    public static synchronized File substituteVideo(File recording, int a, int b) {
        videoSizeApplied = false;
        File replacement = pendingVideoFile;
        galleryCapture = replacement != null && replacement.exists();
        if (galleryCapture) galleryCaptureAt = android.os.SystemClock.uptimeMillis();
        if (replacement == null && pendingBitmap != null) {
            // Uma foto da galeria estava pendente, mas o usuário gravou um vídeo: descarta a
            // foto (e avisa) para que ela não seja enviada de surpresa na próxima foto.
            Bitmap old = pendingBitmap;
            pendingBitmap = null;
            discardPendingWithNotice(old, null);
        }
        if (replacement == null || !replacement.exists()) return recording;

        // The step also receives the video's size, as the recorder reports it. Keep the same
        // convention: stored size (before rotation) or swapped, whichever the recording's size matches.
        int[] recorded = storedSize(recording);
        if (recorded != null && a == recorded[0] && b == recorded[1]) {
            videoSizeA = pendingVideoWidth;
            videoSizeB = pendingVideoHeight;
            videoSizeApplied = true;
        } else if (recorded != null && a == recorded[1] && b == recorded[0]) {
            videoSizeA = pendingVideoHeight;
            videoSizeB = pendingVideoWidth;
            videoSizeApplied = true;
        }
        Log.i(GalleryPickerFragment.TAG, "video replaced; reported size " + a + "x" + b
                + (videoSizeApplied ? " -> " + videoSizeA + "x" + videoSizeB : " kept"));
        try {
            Bitmap thumb = pendingVideoThumbnail;
            videoPeek = thumb != null && !thumb.isRecycled() ? thumb.copy(Bitmap.Config.ARGB_8888, false) : null;
            videoPeekAt = SystemClock.uptimeMillis();
        } catch (Throwable ignored) {
            videoPeek = null;
        }
        refreshButton(takePendingVideo(false));
        return replacement;
    }

    /** First reported dimension: the replacement's when the video was replaced, else [original]. */
    public static synchronized int videoSizeA(int original) {
        return videoSizeApplied ? videoSizeA : original;
    }

    /** Second reported dimension, see [videoSizeA]. */
    public static synchronized int videoSizeB(int original) {
        return videoSizeApplied ? videoSizeB : original;
    }

    private static int[] storedSize(File video) {
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        try {
            retriever.setDataSource(video.getAbsolutePath());
            return new int[]{
                    Integer.parseInt(retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)),
                    Integer.parseInt(retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)),
            };
        } catch (Throwable t) {
            return null;
        } finally {
            try {
                retriever.release();
            } catch (Throwable ignored) {
                // Nothing to release.
            }
        }
    }

    /**
     * Updates the button on the main thread and only then releases bitmaps that are no longer
     * pending. The button can be showing one of them; recycling it before the image is replaced
     * would make the next frame draw a recycled bitmap and crash.
     */
    private static void refreshButton(Bitmap... release) {
        MAIN.post(() -> {
            showGalleryIcon();
            for (Bitmap bitmap : release) {
                if (bitmap != null && bitmap != pendingBitmap && bitmap != pendingVideoThumbnail
                        && !bitmap.isRecycled()) {
                    bitmap.recycle();
                }
            }
        });
    }

    // While a gallery image is waiting to be sent, the button shows its thumbnail so it is obvious
    // that the next shutter press will send that image instead of the camera.
    private static void showGalleryIcon() {
        ImageButton b = button;
        Bitmap pending = pendingBitmap != null ? pendingBitmap : pendingVideoThumbnail;
        if (b == null) return;
        if (pending != null) {
            b.setPadding(0, 0, 0, 0);
            b.setScaleType(ImageButton.ScaleType.CENTER_CROP);
            b.setImageBitmap(pending);
            b.setClipToOutline(true);
        } else {
            int pad = dp(b.getContext(), 12);
            b.setPadding(pad, pad, pad, pad);
            b.setScaleType(ImageButton.ScaleType.CENTER_INSIDE);
            b.setImageResource(android.R.drawable.ic_menu_gallery);
        }
    }

    public static void ensureGalleryButton() {
        // Fast path: on 457 this runs on every recomposition of the camera screen.
        ImageButton attached = button;
        if (attached != null && attached.isAttachedToWindow()) return;
        final Activity activity = activityRef.get();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;

        MAIN.post(() -> {
            Activity current = activityRef.get();
            if (current == null || current.isFinishing() || current.isDestroyed()) return;
            View content = current.findViewById(android.R.id.content);
            if (!(content instanceof FrameLayout)) return;
            FrameLayout root = (FrameLayout) content;

            ensureGear(current, root);
            if (root.getTag(GEAR_ID) == null) {
                root.setTag(GEAR_ID, Boolean.TRUE);
                root.getViewTreeObserver().addOnWindowFocusChangeListener(focus -> applyVisibility());
            }
            View existing = root.findViewById(BUTTON_ID);
            if (existing instanceof ImageButton) {
                button = (ImageButton) existing;
                applyVisibility();
                return;
            }

            ImageButton gallery = new ImageButton(current);
            gallery.setId(BUTTON_ID);
            gallery.setContentDescription(InstantsStrings.openGallery(current));
            gallery.setImageResource(android.R.drawable.ic_menu_gallery);
            gallery.setScaleType(ImageButton.ScaleType.CENTER_INSIDE);
            gallery.setPadding(dp(current, 12), dp(current, 12), dp(current, 12), dp(current, 12));

            GradientDrawable background = new GradientDrawable();
            background.setShape(GradientDrawable.OVAL);
            background.setColor(0xCC202124);
            gallery.setBackground(background);
            gallery.setElevation(dp(current, 6));
            gallery.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setOval(0, 0, view.getWidth(), view.getHeight());
                }
            });
            gallery.setOnClickListener(v -> openGallery(current));
            gallery.setOnLongClickListener(v -> {
                clearPendingMedia();
                android.widget.Toast.makeText(current, InstantsStrings.selectionCleared(current), android.widget.Toast.LENGTH_SHORT).show();
                return true;
            });

            // Same height as the audience pill ("AMIGOS"), vertically centered with it.
            // Anchored to the left screen edge instead of the screen center: the pill's
            // width changes with the selected audience ("AMIGOS PRÓXIMOS" is much wider),
            // so a center-relative offset would overlap it.
            int size = dp(current, 48);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(size, size);
            lp.gravity = Gravity.BOTTOM | Gravity.LEFT;
            lp.bottomMargin = dp(current, 32);
            lp.leftMargin = dp(current, 16);
            root.addView(gallery, lp);
            button = gallery;
            showGalleryIcon();
            applyVisibility();
        });
    }

    /**
     * Gear that opens "Mod Settings", in the camera header next to the grid ("Your Instants") icon.
     * The header is Compose, so the gear is a native overlay placed by dp offsets: right of the
     * status bar, to the left of the grid icon. Adjust GEAR_RIGHT_DP / GEAR_TOP_DP to move it.
     */
    private static final int GEAR_SIZE_DP = 40;
    private static final int GEAR_RIGHT_DP = 109;
    private static final int GEAR_TOP_DP = 6;

    private static void ensureGear(Activity current, FrameLayout root) {
        View existing = root.findViewById(GEAR_ID);
        if (existing != null) {
            gear = existing;
            return;
        }
        View view = new GearView(current);
        view.setId(GEAR_ID);
        view.setContentDescription("Mod Settings");
        view.setOnClickListener(v -> Wagg13Settings.open());
        int size = dp(current, GEAR_SIZE_DP);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(size, size);
        lp.gravity = Gravity.TOP | Gravity.RIGHT;
        lp.rightMargin = dp(current, GEAR_RIGHT_DP);
        lp.topMargin = statusBarHeight(current) + dp(current, GEAR_TOP_DP);
        root.addView(view, lp);
        gear = view;
    }

    private static int statusBarHeight(Context context) {
        try {
            int id = context.getResources().getIdentifier("status_bar_height", "dimen", "android");
            if (id != 0) return context.getResources().getDimensionPixelSize(id);
        } catch (Throwable ignored) {
        }
        return dp(context, 24);
    }

    /** White gear icon (8 teeth, hole in the middle) drawn with a Path, no resources needed. */
    private static final class GearView extends View {
        private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Path path = new android.graphics.Path();

        GearView(Context context) {
            super(context);
            paint.setColor(0xFFFFFFFF);
            paint.setStyle(android.graphics.Paint.Style.FILL);
            setPadding(dp(context, 9), dp(context, 9), dp(context, 9), dp(context, 9));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float cx = getWidth() / 2f, cy = getHeight() / 2f;
            float r = Math.min(getWidth() - getPaddingLeft() - getPaddingRight(),
                    getHeight() - getPaddingTop() - getPaddingBottom()) / 2f;
            float body = r * 0.78f, tooth = r, hole = r * 0.34f;
            path.reset();
            path.setFillType(android.graphics.Path.FillType.EVEN_ODD);
            int teeth = 8;
            for (int i = 0; i < teeth; i++) {
                double a = Math.PI * 2 * i / teeth;
                double w = Math.PI / teeth * 0.55;
                double[] angles = {a - w * 1.35, a - w, a + w, a + w * 1.35};
                float[] radii = {body, tooth, tooth, body};
                for (int k = 0; k < 4; k++) {
                    float x = cx + (float) Math.cos(angles[k]) * radii[k];
                    float y = cy + (float) Math.sin(angles[k]) * radii[k];
                    if (i == 0 && k == 0) path.moveTo(x, y); else path.lineTo(x, y);
                }
                // arc of the body between this tooth and the next
                double next = a + Math.PI * 2 / teeth - w * 1.35;
                double from = a + w * 1.35;
                for (int step = 1; step <= 3; step++) {
                    double t = from + (next - from) * step / 4.0;
                    path.lineTo(cx + (float) Math.cos(t) * body, cy + (float) Math.sin(t) * body);
                }
            }
            path.close();
            path.addCircle(cx, cy, hole, android.graphics.Path.Direction.CW);
            canvas.drawPath(path, paint);
        }
    }

    private static void openGallery(Activity activity) {
        try {
            // A headless fragment receives the picker result without requiring an
            // <activity> entry in the target app's manifest.
            activity.getFragmentManager()
                    .beginTransaction()
                    .add(new GalleryPickerFragment(), GalleryPickerFragment.TAG)
                    .commitAllowingStateLoss();
        } catch (Throwable t) {
            Log.e(GalleryPickerFragment.TAG, "Unable to open gallery", t);
        }
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
