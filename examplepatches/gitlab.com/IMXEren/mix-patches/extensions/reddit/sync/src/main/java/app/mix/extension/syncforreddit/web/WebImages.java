/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.web;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.LruCache;
import android.widget.ImageView;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Loads small public pictures, such as a post's thumbnail, without cookies. */
public final class WebImages {
    private static final int CACHE_KB = 4 * 1024;
    private static final ExecutorService LOADER = Executors.newFixedThreadPool(3);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final LruCache<String, Bitmap> CACHE = new LruCache<String, Bitmap>(CACHE_KB) {
        @Override
        protected int sizeOf(String key, Bitmap value) {
            return Math.max(1, value.getByteCount() / 1024);
        }
    };

    private WebImages() {
    }

    /** Shows the picture in the view, at least sizePx on its shorter side when the original is that large. */
    public static void load(String url, int sizePx, ImageView view) {
        String key = url + "\n" + sizePx;
        Bitmap cached = CACHE.get(key);
        if (cached != null) {
            view.setImageBitmap(cached);
            return;
        }
        LOADER.execute(() -> {
            try {
                byte[] bytes = WebPages.staticFile(url);
                Bitmap picture = bytes == null ? null : decode(bytes, sizePx);
                if (picture == null) return;
                CACHE.put(key, picture);
                MAIN.post(() -> view.setImageBitmap(picture));
            } catch (IOException | RuntimeException error) {
                Log.w("MixWebImages", "Picture unavailable: " + error.getClass().getSimpleName());
            }
        });
    }

    private static Bitmap decode(byte[] bytes, int sizePx) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(bytes, 0, bytes.length, options);
        int shorter = Math.min(options.outWidth, options.outHeight);
        options.inJustDecodeBounds = false;
        options.inSampleSize = 1;
        while (shorter / (options.inSampleSize * 2) >= sizePx) options.inSampleSize *= 2;
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.length, options);
    }
}
