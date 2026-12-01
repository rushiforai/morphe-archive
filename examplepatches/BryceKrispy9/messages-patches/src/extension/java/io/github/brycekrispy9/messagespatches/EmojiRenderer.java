package io.github.brycekrispy9.messagespatches;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.net.Uri;
import android.util.LruCache;

/** Supplies a local image model for a custom emoji in the Messages reaction row. */
public final class EmojiRenderer {
    private static final String PREFIX = "messages-patches-emoji:";
    private static final LruCache<String, Bitmap> CACHE = new LruCache<>(16);

    private EmojiRenderer() {}

    public static String modelKey(String emoji) {
        return PREFIX + emoji;
    }

    public static Object imageModel(String value, int pixels) {
        if (!value.startsWith(PREFIX)) {
            return Uri.parse(value);
        }

        int size = Math.max(1, Math.min(pixels, 256));
        String key = size + ":" + value;
        Bitmap cached = CACHE.get(key);
        if (cached != null) {
            return cached;
        }

        String emoji = value.substring(PREFIX.length());
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setTextSize(size * 0.9f);
        Rect bounds = new Rect();
        paint.getTextBounds(emoji, 0, emoji.length(), bounds);
        int extent = Math.max(bounds.width(), bounds.height());
        if (extent > size) {
            paint.setTextSize(paint.getTextSize() * size / extent);
            paint.getTextBounds(emoji, 0, emoji.length(), bounds);
        }

        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawText(emoji, size / 2f - bounds.exactCenterX(), size / 2f - bounds.exactCenterY(), paint);
        CACHE.put(key, bitmap);
        return bitmap;
    }
}
