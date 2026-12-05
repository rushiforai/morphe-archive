package org.ungoogled.vietmap;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.LruCache;

import java.util.Arrays;

public final class FloatingAlertIcons {
    private static final int CACHE_BYTES = 1024 * 1024;
    private static final int MAX_IMAGE_BYTES = 64 * 1024;
    private static final LruCache<Icon, Bitmap> CACHE = new LruCache<Icon, Bitmap>(CACHE_BYTES) {
        @Override protected int sizeOf(Icon key, Bitmap value) {
            return key.data.length + value.getAllocationByteCount();
        }
    };

    private FloatingAlertIcons() { }

    private static final class Icon {
        // The five callers pass a fresh Base64 result and do not modify its bytes.
        final byte[] data;
        final int hash;

        Icon(byte[] data) {
            this.data = data;
            this.hash = Arrays.hashCode(data);
        }

        @Override public int hashCode() {
            return hash;
        }

        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (!(other instanceof Icon)) return false;
            Icon icon = (Icon) other;
            return hash == icon.hash && Arrays.equals(data, icon.data);
        }
    }

    public static Bitmap decode(byte[] data, int offset, int length) {
        return decode(data, offset, length, null);
    }

    /** The patched callers pass either no options or a fresh Options instance and discard it afterwards. */
    public static Bitmap decode(byte[] data, int offset, int length, BitmapFactory.Options options) {
        if (data == null || offset != 0 || length != data.length || length > MAX_IMAGE_BYTES) {
            return BitmapFactory.decodeByteArray(data, offset, length, options);
        }
        Icon key = new Icon(data);
        Bitmap cached = CACHE.get(key);
        if (cached != null && !cached.isRecycled()) return cached;

        Bitmap bitmap = BitmapFactory.decodeByteArray(data, offset, length, options);
        if (bitmap != null && bitmap.getAllocationByteCount() <= CACHE_BYTES - length) CACHE.put(key, bitmap);
        return bitmap;
    }
}
