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
import android.text.Spanned;
import android.text.style.ImageSpan;
import android.view.View;
import android.widget.TextView;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Retry;

import java.lang.ref.WeakReference;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * An emote in a chat message: [height] tall, as wide as its image allows once the image has come; until
 * then an empty square. One image is shared by every message showing the emote, and an animated one moves
 * in each of their views while [moving] (Twitch's Animated Emotes), else shows its first frame.
 */
final class EmoteDrawable extends Drawable {
    private static final int FEATURE = Features.EMOTES_THIRD_PARTY;
    static final int KEPT = 300;
    static final long MAX_BYTES = 32L * 1024 * 1024;
    static final long MAX_SINGLE_BYTES = 4L * 1024 * 1024;
    /**
     * By address, under one lock: the images come (the least used let go first within [KEPT] and [MAX_BYTES]), and the
     * emotes waiting for one (an emote whose message is gone is let go with it). Taking the waiting emotes off and
     * putting the image in are one step, so an emote asking meanwhile either waits for the read or takes the image (QA 1.1.0, Q13c).
     */
    static final Map<String, Image> IMAGES = new LinkedHashMap<>(64, 0.75f, true);
    static long imageBytes;
    static final Map<String, Map<EmoteDrawable, Boolean>> WAITING = kept();
    static final Set<TextView> RELAYOUT_PENDING = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    /**
     * Which address is being read, one at a time however many messages show it before it comes (QA 1.1.0, Q6-R2-44),
     * on two threads of their own, so a burst of images never pushes a list out of its line (Q13d); asked again after
     * a failure that may pass, never one refused (gone, too big, an image that can't be decoded).
     */
    static final Retry NETWORK = new Retry(2);

    private final int height;
    /** The image's address, which feature E10 shows when the emote is tapped. */
    final String url;
    private final WeakReference<TextView> view;
    private final boolean moving;
    private volatile Image image;
    private int width;

    private static <V> Map<String, V> kept() {
        return new LinkedHashMap<String, V>(64, 0.75f, true) {
            @Override protected boolean removeEldestEntry(Map.Entry<String, V> eldest) {
                return size() > KEPT;
            }
        };
    }

    /** Estimates decoded memory cost of [drawable], capped at [MAX_SINGLE_BYTES] so one huge image cannot flush the cache. */
    static long estimateBytes(Drawable drawable) {
        long raw;
        if (drawable instanceof BitmapDrawable) {
            Bitmap bmp = ((BitmapDrawable) drawable).getBitmap();
            int alloc = bmp == null ? 0 : bmp.getAllocationByteCount();
            raw = alloc > 0 ? alloc : Math.max(1L, drawable.getIntrinsicWidth()) * Math.max(1L, drawable.getIntrinsicHeight()) * 4L;
        } else {
            raw = Math.max(1L, drawable.getIntrinsicWidth()) * Math.max(1L, drawable.getIntrinsicHeight()) * 4L * 4L;
        }
        return Math.min(MAX_SINGLE_BYTES, raw);
    }

    /** Inserts [loaded] into [IMAGES] under the [IMAGES] lock, evicting least-recently-used entries past [KEPT] or [MAX_BYTES]. */
    static void cacheImage(String url, Image loaded) {
        Image previous = IMAGES.put(url, loaded);
        if (previous != null) imageBytes -= previous.bytes;
        imageBytes += loaded.bytes;
        Iterator<Map.Entry<String, Image>> it = IMAGES.entrySet().iterator();
        while (it.hasNext() && (IMAGES.size() > KEPT || imageBytes > MAX_BYTES)) {
            Map.Entry<String, Image> eldest = it.next();
            imageBytes -= eldest.getValue().bytes;
            it.remove();
        }
    }

    /** An image, its estimated byte size, and the views that show it. */
    static final class Image implements Drawable.Callback {
        final Drawable drawable;
        final long bytes;
        final Set<View> views = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

        Image(Drawable drawable) {
            this.drawable = drawable;
            this.bytes = estimateBytes(drawable);
            drawable.setCallback(this);
        }

        /** From Android's drawing of an animation, as each of the three below: an error stops the feature (QA 1.1.0, Q13d). */
        @Override
        public void invalidateDrawable(Drawable who) {
            try {
                synchronized (views) {
                    for (View view : views) if (showing(view)) view.invalidate();
                }
            } catch (Throwable error) {
                Guard.failed(FEATURE, error);
            }
        }

        /**
         * Whether [view] is on screen now: attached, in a window that shows. The next frame is asked of such a view
         * only, so an animation stops when the chat is left or the app goes to the background (no view would draw
         * it), and starts again when a view showing it draws (an animated drawable asks for its next frame as it is
         * drawn). On the main thread only.
         */
        static boolean showing(View view) {
            return view.isAttachedToWindow() && view.getWindowVisibility() == View.VISIBLE;
        }

        @Override
        public void scheduleDrawable(Drawable who, Runnable what, long when) {
            try {
                synchronized (views) {
                    for (View view : views) {
                        if (!showing(view)) continue;
                        view.postDelayed(what, Math.max(0, when - android.os.SystemClock.uptimeMillis()));
                        return;
                    }
                }
            } catch (Throwable error) {
                Guard.failed(FEATURE, error);
            }
        }

        @Override
        public void unscheduleDrawable(Drawable who, Runnable what) {
            try {
                synchronized (views) {
                    for (View view : views) view.removeCallbacks(what);
                }
            } catch (Throwable error) {
                Guard.failed(FEATURE, error);
            }
        }
    }

    EmoteDrawable(String url, int height, TextView view, boolean moving) {
        this.url = url;
        this.height = height;
        this.view = new WeakReference<>(view);
        this.moving = moving;
        width = height;
        ask(false);
        setBounds(0, 0, width, height);
    }

    /**
     * Takes the image when it came ([relayout]: the row is laid out again around it), else waits for it and asks for
     * it, unless it is being read, it was refused, or its wait after a failure did not go by: then the next time this
     * is drawn asks again. Its read is let go when no emote waits for it any more ([Retry]).
     */
    private void ask(boolean relayout) {
        Image known;
        synchronized (IMAGES) {
            known = IMAGES.get(url);
            if (known == null) {
                Map<EmoteDrawable, Boolean> waiting = WAITING.get(url);
                if (waiting == null) WAITING.put(url, waiting = new WeakHashMap<>());
                waiting.put(this, Boolean.TRUE);
            }
        }
        TextView in = view.get();
        if (known == null) {
            NETWORK.read(url, FEATURE, () -> waits(url), () -> read(url));
        } else if (in != null) {
            int before = width;
            show(known, in);
            if (relayout) {
                if (width != before) requestRelayout(in);
                else in.invalidate();
            }
        }
    }

    /** Whether an emote waits for the image at [url]. */
    static boolean waits(String url) {
        synchronized (IMAGES) {
            Map<EmoteDrawable, Boolean> waiting = WAITING.get(url);
            if (waiting != null && waiting.isEmpty()) WAITING.remove(url);
            return waiting != null && !waiting.isEmpty();
        }
    }

    /**
     * Reads the image at [url] (off the main thread, where no view is touched) and hands it to the emotes waiting for
     * it, by their rows: the main thread shows it in each. An image that can't be decoded is refused alone; an answer
     * that is no image (a Wi-Fi's login page) may pass.
     */
    static void read(String url) throws java.io.IOException {
        byte[] read = Emotes.fetch(url);
        Image loaded;
        try {
            loaded = new Image(decode(read));
        } catch (java.io.IOException notAnImage) {
            throw new Retry.Unexpected(url + " is no image");
        } catch (RuntimeException broken) {
            throw new Retry.Refused(url + " can't be decoded: " + broken);
        }
        List<EmoteDrawable> waiting;
        synchronized (IMAGES) {
            cacheImage(url, loaded);
            Map<EmoteDrawable, Boolean> left = WAITING.remove(url);
            waiting = left == null ? Collections.emptyList() : new ArrayList<>(left.keySet());
        }
        Map<TextView, List<EmoteDrawable>> byView = new HashMap<>();
        for (EmoteDrawable emote : waiting) {
            TextView shown = emote.view.get();
            if (shown == null) continue;
            List<EmoteDrawable> emotes = byView.get(shown);
            if (emotes == null) byView.put(shown, emotes = new ArrayList<>());
            emotes.add(emote);
        }
        for (Map.Entry<TextView, List<EmoteDrawable>> each : byView.entrySet()) {
            TextView shown = each.getKey();
            shown.post(() -> loaded(loaded, shown, each.getValue()));
        }
    }

    /**
     * On the main thread: the image came for [emotes] of [shown], shown in those its text still holds (a row bound
     * again meanwhile shows another message), and the row laid out again around them at most once per frame.
     */
    static void loaded(Image loaded, TextView shown, List<EmoteDrawable> emotes) {
        try {
            if (!shown.isAttachedToWindow()) return;
            CharSequence text = shown.getText();
            boolean any = false;
            boolean resized = false;
            for (EmoteDrawable emote : emotes) {
                if (!holds(text, emote)) continue;
                int before = emote.width;
                emote.show(loaded, shown);
                any = true;
                if (emote.width != before) resized = true;
            }
            if (resized) requestRelayout(shown);
            else if (any) shown.invalidate();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /** Schedules at most one [relayout] per frame for [shown] when multiple non-square emotes finish together. */
    static void requestRelayout(TextView shown) {
        if (RELAYOUT_PENDING.add(shown) && !shown.post(() -> relayout(shown))) {
            RELAYOUT_PENDING.remove(shown);
        }
    }

    /** Lays [shown]'s text out again around arrived non-square emotes. */
    static void relayout(TextView shown) {
        RELAYOUT_PENDING.remove(shown);
        try {
            if (shown.isAttachedToWindow()) shown.setText(shown.getText());
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /** Whether [text] shows [emote] (as an image, or over the emote before it). */
    static boolean holds(CharSequence text, EmoteDrawable emote) {
        if (!(text instanceof Spanned)) return false;
        Spanned spanned = (Spanned) text;
        for (ImageSpan span : spanned.getSpans(0, spanned.length(), ImageSpan.class)) if (span.getDrawable() == emote) return true;
        for (Overlay over : spanned.getSpans(0, spanned.length(), Overlay.class)) if (over.image == emote) return true;
        return false;
    }

    void show(Image loaded, TextView shown) {
        image = loaded;
        loaded.views.add(shown);
        if (loaded.drawable instanceof Animatable) {
            Animatable animation = (Animatable) loaded.drawable;
            if (moving && !animation.isRunning()) animation.start();
            else if (!moving && animation.isRunning()) animation.stop();
        }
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

    /**
     * Draws the image; while it hasn't come, the emote is an empty square that asks for it again (its row is on screen
     * now), or takes it when another message's read brought it meanwhile.
     */
    @Override
    public void draw(Canvas canvas) {
        try {
            Image shown = image;
            if (shown == null) {
                // Not while the switch is off: each frame would ask again for a read that is let go.
                if (Emotes.on()) ask(true);
                return;
            }
            shown.drawable.setBounds(getBounds());
            shown.drawable.draw(canvas);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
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
