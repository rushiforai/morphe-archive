// SPDX-License-Identifier: GPL-3.0-only
package app.lensenhanced;

import android.graphics.*;
import android.os.*;
import com.google.zxing.*;
import com.google.zxing.common.HybridBinarizer;
import java.util.*;
import java.util.concurrent.*;

/** One local decoder per screen. Drop stale work when the camera, image or activity changes. */
final class CodeReader {
    interface Callback { void result(String decoded); }
    private final Handler main = new Handler(Looper.getMainLooper());
    private final ExecutorService decoder = Executors.newSingleThreadExecutor();
    private int generation;
    private Future<?> pending;

    void stop() {
        generation++;
        if (pending != null) pending.cancel(true);
        pending = null;
    }

    void close() {
        stop();
        decoder.shutdownNow();
    }

    void still(Bitmap image, Callback callback) {
        submit(() -> {
            Bitmap clean = Pixels.crop(image, new Rect(0,0,image.getWidth(),image.getHeight()), 2048);
            try {
                try { return Pixels.scan(clean); }
                catch (NotFoundException miss) {
                    Matrix rotate = new Matrix();
                    rotate.setRotate(90);
                    Bitmap other = Bitmap.createBitmap(clean, 0, 0, clean.getWidth(), clean.getHeight(), rotate, false);
                    try { return Pixels.scan(other); }
                    finally { if (other != clean) other.recycle(); }
                }
            } finally { clean.recycle(); }
        }, callback);
    }

    void live(CameraFrame frame, byte[] nv21, Callback callback) {
        submit(() -> decode(frame, nv21), callback);
    }

    static String decode(CameraFrame frame, byte[] data) throws NotFoundException {
        int w = frame.displayWidth, h = frame.displayHeight;
        byte[] pixels = frame.luma(data);
        LuminanceSource source = new PlanarYUVLuminanceSource(pixels, w, h, 0, 0, w, h, false);
        MultiFormatReader reader = new MultiFormatReader();
        try { return reader.decode(new BinaryBitmap(new HybridBinarizer(source))).getText(); }
        catch (NotFoundException none) {
            reader.reset();
            return reader.decode(new BinaryBitmap(new HybridBinarizer(source.invert()))).getText();
        } finally { Arrays.fill(pixels, (byte) 0); }
    }

    private void submit(Callable<String> work, Callback callback) {
        stop();
        int token = generation;
        pending = decoder.submit(() -> {
            String value = null;
            try { value = work.call(); }
            catch (Exception | OutOfMemoryError absent) { /* A missing code must not block capture or search. */ }
            String result = value;
            main.post(() -> {
                if (token == generation) {
                    pending = null;
                    callback.result(result);
                }
            });
        });
    }
}
