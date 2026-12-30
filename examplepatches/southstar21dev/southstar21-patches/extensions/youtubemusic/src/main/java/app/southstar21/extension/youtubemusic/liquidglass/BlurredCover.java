package app.southstar21.extension.youtubemusic.liquidglass;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.graphics.HardwareRenderer;
import android.graphics.PixelFormat;
import android.graphics.RecordingCanvas;
import android.graphics.RenderNode;
import android.hardware.HardwareBuffer;
import android.media.Image;
import android.media.ImageReader;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.util.concurrent.Executor;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * Turns a small recorded cover into a finished bitmap, once. The full player's glass and its page
 * all show the blurred cover; a RenderEffect node drawn from several places is rendered again at
 * each of them, a bitmap is just drawn.
 */
@SuppressLint("NewApi")
final class BlurredCover {
    private static final String TAG = LiquidGlassNavBarPatch.TAG;

    /** Gets the finished picture and how bright each of its rows is, on the UI thread; nulls if it failed. */
    interface Done {
        void picture(Bitmap bitmap, float[] rows);
    }

    private static final Handler UI = new Handler(Looper.getMainLooper());
    private static final Executor WORKER = worker();

    private static Executor worker() {
        ThreadPoolExecutor one = new ThreadPoolExecutor(1, 1, 10, TimeUnit.SECONDS, new LinkedBlockingQueue<>(),
                job -> new Thread(job, "FullPlayerCover"));
        one.allowCoreThreadTimeOut(true);
        return one;
    }

    private BlurredCover() {
    }

    /** Whether {@link #render} can work on this device (the public renderer arrived with Android 14). */
    static boolean supported() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE;
    }

    /**
     * Renders {@code blurred} (a node of {@code w} x {@code h} with its blur effect set) into a
     * bitmap of that size, on a thread of its own: starting a renderer, waiting for its picture and
     * reading it back held up a frame when the UI thread did it. {@code blurred} belongs to this
     * until it's done; it must not be recorded again, nor be on screen. Its rows are as bright
     * as what's in them without {@code beside} pixels on each side.
     */
    static void render(RenderNode blurred, int w, int h, int beside, Done done) {
        WORKER.execute(() -> {
            Bitmap bitmap = null;
            float[] rows = null;
            try {
                bitmap = render(blurred, w, h);
                if (bitmap != null) {
                    int[] pixels = new int[w * h];
                    bitmap.getPixels(pixels, 0, w, 0, 0, w, h);
                    rows = CoverBlend.rows(pixels, w, beside);
                }
            } catch (Throwable t) {
                Log.w(TAG, "Rendering the cover failed", t);
                bitmap = null;
            }
            Bitmap picture = bitmap;
            float[] brightness = rows;
            UI.post(() -> {
                try {
                    done.picture(picture, brightness);
                } catch (Throwable t) {
                    Log.e(TAG, "Showing the cover failed", t);
                }
            });
        });
    }

    /** Null if anything fails, so the caller can draw the node itself. */
    private static Bitmap render(RenderNode blurred, int w, int h) {
        ImageReader reader = null;
        HardwareRenderer renderer = null;
        RenderNode root = null;
        Image image = null;
        try {
            reader = ImageReader.newInstance(w, h, PixelFormat.RGBA_8888, 2,
                    HardwareBuffer.USAGE_GPU_COLOR_OUTPUT | HardwareBuffer.USAGE_GPU_SAMPLED_IMAGE);
            root = new RenderNode("FullPlayerCoverRoot");
            root.setPosition(0, 0, w, h);
            RecordingCanvas rc = root.beginRecording(w, h);
            try {
                rc.drawRenderNode(blurred);
            } finally {
                root.endRecording();
            }
            renderer = new HardwareRenderer();
            renderer.setContentRoot(root);
            renderer.setSurface(reader.getSurface());
            HardwareRenderer.FrameRenderRequest request = renderer.createRenderRequest();
            request.setWaitForPresent(true);
            request.syncAndDraw();
            image = reader.acquireLatestImage();
            if (image == null) return null;
            HardwareBuffer buffer = image.getHardwareBuffer();
            if (buffer == null) return null;
            try {
                Bitmap wrapped = Bitmap.wrapHardwareBuffer(buffer, null);
                if (wrapped == null) return null;
                // A copy of its own: the buffer goes back to the reader.
                Bitmap copy = wrapped.copy(Bitmap.Config.ARGB_8888, false);
                wrapped.recycle();
                return copy;
            } finally {
                buffer.close();
            }
        } catch (RuntimeException e) {
            Log.w(TAG, "Rendering the cover failed", e);
            return null;
        } finally {
            if (image != null) image.close();
            if (renderer != null) renderer.destroy();
            if (root != null) root.discardDisplayList();
            if (reader != null) reader.close();
        }
    }
}
