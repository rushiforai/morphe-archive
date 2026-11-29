package io.github.sabopura.violatv.emotes;

import android.annotation.TargetApi;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.ImageDecoder;
import android.graphics.PixelFormat;
import android.graphics.drawable.Animatable;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.View;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.nio.ByteBuffer;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * An emote in a chat message: [height] tall, as wide as its image allows once the image has come; until
 * then an empty square. One image is shared by every message showing the emote, and an animated one moves
 * in each of their views.
 */
final class EmoteDrawable extends Drawable {
    private static final int KEPT = 300;
    /** Loaded images by address, the least used ones let go first. */
    static final Map<String, Image> IMAGES = Collections.synchronizedMap(new LinkedHashMap<String, Image>(64, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, Image> eldest) {
            return size() > KEPT;
        }
    });

    /** Addresses whose image couldn't be had this time the app runs. */
    static final Set<String> FAILED = Collections.synchronizedSet(new java.util.HashSet<>());

    private final int height;
    /** The image's address, which feature E10 shows when the emote is tapped. */
    final String url;
    private final WeakReference<TextView> view;
    private volatile Image image;
    private int width;

    /** An image, and the views that show it. */
    static final class Image implements Drawable.Callback {
        final Drawable drawable;
        final Set<View> views = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

        Image(Drawable drawable) {
            this.drawable = drawable;
            drawable.setCallback(this);
        }

        @Override
        public void invalidateDrawable(Drawable who) {
            synchronized (views) {
                for (View view : views) view.invalidate();
            }
        }

        @Override
        public void scheduleDrawable(Drawable who, Runnable what, long when) {
            synchronized (views) {
                for (View view : views) {
                    view.postDelayed(what, Math.max(0, when - android.os.SystemClock.uptimeMillis()));
                    return;
                }
            }
        }

        @Override
        public void unscheduleDrawable(Drawable who, Runnable what) {
            synchronized (views) {
                for (View view : views) view.removeCallbacks(what);
            }
        }
    }

    EmoteDrawable(String url, int height, TextView view) {
        this.url = url;
        this.height = height;
        this.view = new WeakReference<>(view);
        width = height;
        Image known = IMAGES.get(url);
        if (known != null) {
            show(known, view);
        } else if (!FAILED.contains(url)) {
            Emotes.run(() -> {
                Image loaded = load(url);
                if (loaded == null) return;
                IMAGES.put(url, loaded);
                TextView shown = this.view.get();
                if (shown != null) shown.post(() -> {
                    show(loaded, shown);
                    // The width changed: lay the text out again around it.
                    shown.setText(shown.getText());
                });
            });
        }
        setBounds(0, 0, width, height);
    }

    /** The image at [url], or null when it can't be had (no network, gone, not an image): then it stays an empty square, and isn't asked for again. */
    static Image load(String url) {
        try {
            return new Image(decode(Emotes.fetch(url)));
        } catch (java.io.IOException failed) {
            FAILED.add(url);
            return null;
        }
    }

    private void show(Image loaded, TextView shown) {
        image = loaded;
        loaded.views.add(shown);
        if (loaded.drawable instanceof Animatable && !((Animatable) loaded.drawable).isRunning()) ((Animatable) loaded.drawable).start();
        int w = loaded.drawable.getIntrinsicWidth(), h = loaded.drawable.getIntrinsicHeight();
        width = widthFor(w, h, height);
        setBounds(0, 0, width, height);
    }

    /** The width an image [w] by [h] takes at [height]; a square when its size is unknown. */
    static int widthFor(int w, int h, int height) {
        return w > 0 && h > 0 ? Math.max(1, Math.round(height * (float) w / h)) : height;
    }

    /** The image in [bytes]: animated where Android can play it (9 and later), its first frame before. */
    static Drawable decode(byte[] bytes) throws java.io.IOException {
        if (sdk() >= Build.VERSION_CODES.P) return animated(bytes);
        Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
        if (bitmap == null) throw new java.io.IOException("not an image");
        return new BitmapDrawable(null, bitmap);
    }

    @TargetApi(Build.VERSION_CODES.P)
    static Drawable animated(byte[] bytes) throws java.io.IOException {
        return ImageDecoder.decodeDrawable(ImageDecoder.createSource(ByteBuffer.wrap(bytes)));
    }

    static int sdk() {
        return Build.VERSION.SDK_INT;
    }

    @Override
    public void draw(Canvas canvas) {
        Image shown = image;
        if (shown == null) return;
        shown.drawable.setBounds(getBounds());
        shown.drawable.draw(canvas);
    }

    @Override
    public int getIntrinsicWidth() {
        return width;
    }

    @Override
    public int getIntrinsicHeight() {
        return height;
    }

    @Override
    public void setAlpha(int alpha) {
    }

    @Override
    public void setColorFilter(ColorFilter filter) {
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
