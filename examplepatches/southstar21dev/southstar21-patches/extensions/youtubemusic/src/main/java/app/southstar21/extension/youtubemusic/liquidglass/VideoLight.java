package app.southstar21.extension.youtubemusic.liquidglass;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.util.Log;
import android.view.PixelCopy;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

/**
 * The video across the full player's top, for the glass over it. It plays on a surface of its own,
 * behind the window, which no view can be drawn from: without this the glass over a bright video was
 * nearly black. A small, blurred picture of it is taken now and then instead, only while nothing is
 * being moved, and shows once it differs enough from the last one.
 */
final class VideoLight {
    private static final int SCALE = 8;
    private static final long EVERY_MS = 700, FADE_MS = 300, SHOW_MS = 200;

    private static final Handler UI = new Handler(Looper.getMainLooper());
    private static Handler worker;

    /** One look at the video. */
    private static final class Picture {
        final Bitmap bitmap;
        final int[] pixels;
        /** How bright each of its rows is. */
        final float[] rows;

        Picture(Bitmap bitmap, int[] pixels, float[] rows) {
            this.bitmap = bitmap;
            this.pixels = pixels;
            this.rows = rows;
        }
    }

    private final ViewGroup page;
    private final float density;
    private SurfaceView video;
    private Picture now, before;
    private long since, asked;
    private boolean busy, changed;
    /** Pictures asked for before this was cleared don't count. */
    private int round;
    /** How much of it shows. */
    private float alpha;
    private long step;
    private final RectF at = new RectF(), window = new RectF(), found = new RectF();
    private final Matrix way = new Matrix(), one = new Matrix();
    private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);

    VideoLight(ViewGroup page, float density) {
        this.page = page;
        this.density = density;
    }

    /**
     * Runs every frame with the full-screen look.
     *
     * @param playing the video shows, not a song's cover
     * @param still   nothing is being moved
     * @return whether what {@link #draw} shows changed
     */
    boolean update(boolean playing, boolean still, long time) {
        if (!playing && now == null) return false;
        boolean different = changed;
        changed = false;
        if (playing && (video == null || !video.isAttachedToWindow() || !within(video))) video = find(page);
        boolean shown = playing && video != null && video.isShown();
        if (shown && still && !busy && time - asked >= EVERY_MS) take(time);
        if (shown && place(video, found) && !found.equals(at)) {
            at.set(found);
            different = true;
        }
        if (shown && video.getParent() instanceof View && place((View) video.getParent(), found) && !found.equals(window)) {
            window.set(found);
            different = true;
        }
        float target = shown && now != null ? 1f : 0f;
        if (alpha != target) {
            float by = Math.min(50, time - step) / (float) SHOW_MS;
            alpha = alpha < target ? Math.min(target, alpha + by) : Math.max(target, alpha - by);
            different = true;
        }
        step = time;
        if (now != null && time - since < FADE_MS + 50) different = true;
        if (alpha == 0f && !shown) clear();
        if (different) page.postInvalidateOnAnimation();
        return different;
    }

    void clear() {
        now = before = null;
        alpha = 0f;
        asked = 0;
        round++;
    }

    /** How bright it is between two heights on the page, or 0 without it. */
    float brightest(float from, float to) {
        if (now == null || at.height() <= 0f) return 0f;
        float y0 = (from - at.top) / at.height(), y1 = (to - at.top) / at.height();
        float light = CoverBlend.brightest(now.rows, y0, y1), t = fade();
        if (before != null && t < 1f) {
            float old = CoverBlend.brightest(before.rows, y0, y1);
            light = old + (light - old) * t;
        }
        return light;
    }

    float alpha() {
        return alpha;
    }

    private float fade() {
        return CoverBlend.clamp((android.os.SystemClock.uptimeMillis() - since) / (float) FADE_MS);
    }

    /** The video as it was last seen, where it is on the page. */
    void draw(Canvas canvas, float strength) {
        float shown = alpha * strength;
        if (now == null || shown <= 0f) return;
        int save = canvas.save();
        canvas.clipRect(window);
        float t = before == null ? 1f : fade();
        if (t < 1f) draw(canvas, before, shown);
        draw(canvas, now, shown * t);
        canvas.restoreToCount(save);
    }

    private void draw(Canvas canvas, Picture picture, float strength) {
        paint.setAlpha(Math.round(255 * strength));
        canvas.drawBitmap(picture.bitmap, null, at, paint);
    }

    private void take(long time) {
        int w = video.getWidth() / SCALE, h = video.getHeight() / SCALE;
        if (w < 2 || h < 2 || !video.getHolder().getSurface().isValid()) return;
        asked = time;
        Bitmap small = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        // What's cut off its sides doesn't count for how bright it is.
        int beside = video.getParent() instanceof View
                ? Math.max(0, (video.getWidth() - ((View) video.getParent()).getWidth()) / 2 / SCALE) : 0;
        int radius = Math.max(1, Math.round(NavbarStyle.get().blurDp * density / SCALE));
        int asking = round;
        Picture last = now;
        try {
            busy = true;
            PixelCopy.request(video, small, result -> {
                Picture picture = null;
                try {
                    if (result == PixelCopy.SUCCESS) picture = blurred(small, radius, beside, last);
                } catch (Throwable t) {
                    Log.w(LiquidGlassNavBarPatch.TAG, "Looking at the video failed", t);
                }
                Picture seen = picture;
                UI.post(() -> {
                    busy = false;
                    if (seen == null || asking != round) return;
                    before = now;
                    now = seen;
                    since = android.os.SystemClock.uptimeMillis();
                    changed = true;
                    page.postInvalidateOnAnimation();
                    // It moves: looked at again soon. One that doesn't is with the page's own next frame.
                    page.postInvalidateDelayed(EVERY_MS);
                });
            }, worker());
        } catch (IllegalArgumentException e) {
            // The surface went away meanwhile.
            busy = false;
        }
    }

    /** Null if it looks like {@code last}. */
    private static Picture blurred(Bitmap small, int radius, int beside, Picture last) {
        int w = small.getWidth(), h = small.getHeight();
        int[] pixels = new int[w * h];
        small.getPixels(pixels, 0, w, 0, 0, w, h);
        SmallBlur.blur(pixels, w, h, radius);
        if (last != null && last.pixels.length == pixels.length && !SmallBlur.differ(pixels, last.pixels)) return null;
        small.setPixels(pixels, 0, w, 0, 0, w, h);
        return new Picture(small, pixels, CoverBlend.rows(pixels, w, Math.min(beside, (w - 1) / 2)));
    }

    private static Handler worker() {
        if (worker == null) {
            HandlerThread thread = new HandlerThread("FullPlayerVideo", android.os.Process.THREAD_PRIORITY_BACKGROUND);
            thread.start();
            worker = new Handler(thread.getLooper());
        }
        return worker;
    }

    private static SurfaceView find(ViewGroup group) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof SurfaceView) return (SurfaceView) child;
            SurfaceView inside = child instanceof ViewGroup ? find((ViewGroup) child) : null;
            if (inside != null) return inside;
        }
        return null;
    }

    private boolean within(View view) {
        for (ViewParent p = view.getParent(); p != null; p = p.getParent()) if (p == page) return true;
        return false;
    }

    /** Where {@code view} is on the page, into {@code into}. */
    private boolean place(View view, RectF into) {
        way.reset();
        for (View v = view; v != page; ) {
            one.set(v.getMatrix());
            one.postTranslate(v.getLeft(), v.getTop());
            way.postConcat(one);
            ViewParent p = v.getParent();
            if (!(p instanceof View)) return false;
            v = (View) p;
        }
        into.set(0, 0, view.getWidth(), view.getHeight());
        way.mapRect(into);
        return true;
    }
}
