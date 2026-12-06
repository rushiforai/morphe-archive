/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.chat.data;

import android.graphics.BitmapFactory;
import android.graphics.ImageDecoder;
import android.graphics.drawable.AnimatedImageDrawable;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.mix.extension.syncforreddit.CurrentAccount;
import app.morphe.extension.shared.Utils;

/** Loads chat images, reactions and stickers, animating GIFs where Android can (9+). */
public final class ChatImages {
    public interface Callback {
        void complete(Drawable drawable);
    }

    private static final int CACHE_KB = 12 * 1024;
    // Encoded bytes are cached, as an animated drawable can only be shown by one view at a time.
    private static final LruCache<String, byte[]> CACHE = new LruCache<String, byte[]>(CACHE_KB) {
        @Override
        protected int sizeOf(String key, byte[] value) {
            return Math.max(1, value.length / 1024);
        }
    };
    // Still pictures decoded at the size shown, so a row bound again shows them at once.
    private static final LruCache<String, android.graphics.Bitmap> STILLS =
            new LruCache<String, android.graphics.Bitmap>(CACHE_KB) {
                @Override
                protected int sizeOf(String key, android.graphics.Bitmap value) {
                    return Math.max(1, value.getByteCount() / 1024);
                }
            };
    private static final ExecutorService IO = Executors.newFixedThreadPool(3);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private ChatImages() {}

    /** Loads [url] scaled to fit [maxPx] on its longer side. */
    public static void load(String url, int maxPx, Callback callback) {
        String account = CurrentAccount.name();
        if (url == null || account == null) {
            callback.complete(null);
            return;
        }
        String key = account + '\u0000' + url;
        String still = key + '\u0000' + maxPx;
        android.graphics.Bitmap decoded = STILLS.get(still);
        if (decoded != null) {
            callback.complete(new BitmapDrawable(Utils.getContext().getResources(), decoded));
            return;
        }
        IO.execute(() -> {
            byte[] bytes = CACHE.get(key);
            if (bytes == null) {
                bytes = ChatAvatars.bytes(url);
                if (bytes != null) CACHE.put(key, bytes);
            }
            Drawable drawable = bytes == null ? null : decode(bytes, maxPx);
            if (drawable instanceof BitmapDrawable) STILLS.put(still, ((BitmapDrawable) drawable).getBitmap());
            MAIN.post(() -> callback.complete(account.equalsIgnoreCase(CurrentAccount.name())
                    ? drawable : null));
        });
    }

    private static Drawable decode(byte[] bytes, int maxPx) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                Drawable drawable = ImageDecoder.decodeDrawable(
                        ImageDecoder.createSource(ByteBuffer.wrap(bytes)), (decoder, info, source) -> {
                            int longer = Math.max(info.getSize().getWidth(), info.getSize().getHeight());
                            if (longer > maxPx) {
                                float scale = maxPx / (float) longer;
                                decoder.setTargetSize(Math.max(1, Math.round(info.getSize().getWidth() * scale)),
                                        Math.max(1, Math.round(info.getSize().getHeight() * scale)));
                            }
                        });
                if (drawable instanceof AnimatedImageDrawable) ((AnimatedImageDrawable) drawable).start();
                return drawable;
            } catch (IOException | RuntimeException unreadable) {
                return null;
            }
        }
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(bytes, 0, bytes.length, bounds);
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = 1;
        while (Math.max(bounds.outWidth, bounds.outHeight) / (options.inSampleSize * 2) >= maxPx)
            options.inSampleSize *= 2;
        android.graphics.Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length, options);
        return bitmap == null ? null : new BitmapDrawable(Utils.getContext().getResources(), bitmap);
    }
}
