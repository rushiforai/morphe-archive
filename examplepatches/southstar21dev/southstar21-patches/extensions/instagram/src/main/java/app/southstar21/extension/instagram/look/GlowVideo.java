package app.southstar21.extension.instagram.look;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.util.Log;
import android.view.TextureView;

import app.southstar21.extension.shared.settings.ColorMath;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import app.southstar21.extension.instagram.Health;

/**
 * "Follows the video": once a second, the glow of the one most visible playing video (in the feed,
 * and on Reels) is made again from a frame of it. The frame is read with TextureView.getBitmap
 * into one small reused bitmap, which is the only screen copy Look makes. The old colors ease into
 * the new ones in four short steps, so a second passes with a handful of redraws, not a stream.
 *
 * It runs only while a video plays in view: it stops when nothing is playing (paused, scrolled
 * away, the app in the background) or the frames stop changing, and when Battery Saver is on. A
 * new row or reel coming in starts it again.
 */
final class GlowVideo {
    private GlowVideo() {
    }

    private static final String TAG = "southstar21/Look";
    /** Where it records that it stopped working. */
    private static final Health.Feature FEATURE = Health.feature("Look", "Glow following videos");
    private static final long TICK_MS = 1000;
    private static final long FIRST_MS = 250;
    private static final long STEP_MS = 100;
    private static final int STEPS = 4;
    /** Ticks without a playing video, or with frames that don't change, after which it stops. */
    private static final int IDLE_STOP = 3;
    /** The frame is read at this size, then sampled at 16 points. */
    private static final int FRAME = 24;
    /** A frame whose colors move less than this (per channel, any of the 16 points) didn't change. */
    private static final int CHANGE = 6;
    /** Part of a video that must show for it to count as the one in view. */
    private static final float VISIBLE = 0.5f;
    private static final int MAX_FAILURES = 5;

    /** One kind of video: where its views are, what colors it shows now and how it shows new ones. */
    interface Target {
        ArrayList<TextureView> views();

        boolean colorsOf(TextureView tv, int[] out);

        void apply(TextureView tv, int[] colors);
    }

    private static final class Channel implements Runnable {
        final Target target;
        final int[] last = new int[PostGlow.GRID * PostGlow.GRID];
        final int[] from = new int[last.length];
        final int[] to = new int[last.length];
        final int[] now = new int[last.length];
        WeakReference<TextureView> view = new WeakReference<>(null);
        boolean haveLast;
        int same;
        int step;

        Channel(Target target) {
            this.target = target;
        }

        @Override
        public void run() {
            TextureView tv = view.get();
            if (tv == null || off) return;
            try {
                step++;
                float t = smooth(step / (float) STEPS);
                for (int i = 0; i < now.length; i++) now[i] = ColorMath.mix(from[i], to[i], t);
                target.apply(tv, now);
                if (step < STEPS) handler().postDelayed(this, STEP_MS);
            } catch (Throwable e) {
                failed(e);
            }
        }
    }

    private static Handler handler;
    private static PowerManager power;
    private static boolean running;
    private static boolean off;
    private static int failures;
    private static int idle;
    private static Bitmap frame;
    private static final Rect RECT = new Rect();
    private static final int[] SAMPLE = new int[PostGlow.GRID * PostGlow.GRID];
    private static final Channel FEED = new Channel(new Target() {
        @Override
        public ArrayList<TextureView> views() {
            return PostGlow.videoMode() ? PostGlow.videoViews() : new ArrayList<TextureView>(0);
        }

        @Override
        public boolean colorsOf(TextureView tv, int[] out) {
            return PostGlow.colorsOf(tv, out);
        }

        @Override
        public void apply(TextureView tv, int[] colors) {
            try {
                PostGlow.setLive(tv, colors);
            } catch (Throwable t) {
                PostGlow.liveFailed(t);
            }
        }
    });
    private static final Channel REEL = new Channel(new Target() {
        @Override
        public ArrayList<TextureView> views() {
            return ReelGlow.follows() ? ReelGlow.videoViews() : new ArrayList<TextureView>(0);
        }

        @Override
        public boolean colorsOf(TextureView tv, int[] out) {
            return ReelGlow.colorsOf(tv, out);
        }

        @Override
        public void apply(TextureView tv, int[] colors) {
            ReelGlow.setColors(tv, colors);
        }
    });

    private static final Runnable TICK = new Runnable() {
        @Override
        public void run() {
            try {
                if (off || powerSave(FEED.view.get())) {
                    running = false;
                    return;
                }
                boolean playing = follow(FEED);
                playing |= follow(REEL);
                if (playing) idle = 0;
                else if (++idle >= IDLE_STOP) {
                    running = false;
                    return;
                }
                handler().postDelayed(this, TICK_MS);
            } catch (Throwable t) {
                running = false;
                failed(t);
            }
        }
    };

    private static Handler handler() {
        if (handler == null) handler = new Handler(Looper.getMainLooper());
        return handler;
    }

    /** A video may have come into view: start looking, if the glow follows videos and it isn't already. */
    static void kick() {
        if (running || off) return;
        if (!PostGlow.videoMode() && !ReelGlow.follows()) return;
        running = true;
        idle = 0;
        handler().postDelayed(TICK, FIRST_MS);
    }

    private static void failed(Throwable t) {
        failures++;
        if (failures == 1) Log.w(TAG, "Glow video skipped a frame: " + t);
        if (failures >= MAX_FAILURES) {
            off = true;
            Health.report(FEATURE, t);
        }
    }

    private static boolean powerSave(TextureView any) {
        if (power == null) {
            if (any == null) return false;
            // The application context: a static field must not hold an activity.
            power = (PowerManager) any.getContext().getApplicationContext()
                    .getSystemService(android.content.Context.POWER_SERVICE);
        }
        return power != null && power.isPowerSaveMode();
    }

    /**
     * Reads a frame of the most visible playing video of [ch] and starts the move to its colors.
     * False when nothing is playing in view or its frames have stopped changing.
     */
    private static boolean follow(Channel ch) {
        TextureView best = null;
        float bestShown = 0;
        ArrayList<TextureView> views = ch.target.views();
        for (int i = 0; i < views.size(); i++) {
            float shown = shown(views.get(i));
            if (shown >= VISIBLE && shown > bestShown) {
                bestShown = shown;
                best = views.get(i);
            }
        }
        if (best == null || !read(best, SAMPLE)) {
            ch.view.clear();
            ch.haveLast = false;
            return false;
        }
        if (powerSave(best)) return false;
        if (ch.view.get() != best) {
            ch.view = new WeakReference<>(best);
            ch.haveLast = false;
            ch.same = 0;
        }
        boolean changed = !ch.haveLast || differs(SAMPLE, ch.last);
        System.arraycopy(SAMPLE, 0, ch.last, 0, SAMPLE.length);
        ch.haveLast = true;
        if (!changed) return ++ch.same < IDLE_STOP;
        ch.same = 0;
        if (!ch.target.colorsOf(best, ch.from)) System.arraycopy(SAMPLE, 0, ch.from, 0, SAMPLE.length);
        System.arraycopy(SAMPLE, 0, ch.to, 0, SAMPLE.length);
        ch.step = 0;
        handler().removeCallbacks(ch);
        handler().postDelayed(ch, STEP_MS);
        return true;
    }

    /** The part of the view that shows on screen, 0 to 1; 0 when its window has no focus. */
    private static float shown(TextureView tv) {
        int w = tv.getWidth(), h = tv.getHeight();
        if (w <= 0 || h <= 0 || !tv.isShown() || !tv.hasWindowFocus() || !tv.isAvailable()) return 0;
        if (!tv.getGlobalVisibleRect(RECT)) return 0;
        return Math.min(1f, RECT.width() * (float) RECT.height() / (w * (float) h));
    }

    /** 16 colors from the player's current frame into [out], through one small reused bitmap. */
    static boolean read(TextureView tv, int[] out) {
        if (!tv.isAvailable()) return false;
        if (frame == null) frame = Bitmap.createBitmap(FRAME, FRAME, Bitmap.Config.ARGB_8888);
        // Cleared first, so a read that fails can't hand back the last video's pixels.
        frame.eraseColor(0);
        Bitmap b = tv.getBitmap(frame);
        // Nothing drawn yet: the bitmap stays transparent.
        if (b == null || Color.alpha(b.getPixel(FRAME / 2, FRAME / 2)) == 0) return false;
        return PostGlow.sample(b, out);
    }

    private static boolean differs(int[] a, int[] b) {
        for (int i = 0; i < a.length; i++) {
            if (Math.abs(Color.red(a[i]) - Color.red(b[i])) > CHANGE
                    || Math.abs(Color.green(a[i]) - Color.green(b[i])) > CHANGE
                    || Math.abs(Color.blue(a[i]) - Color.blue(b[i])) > CHANGE) return true;
        }
        return false;
    }

    private static float smooth(float x) {
        float t = Math.max(0, Math.min(1, x));
        return t * t * (3 - 2 * t);
    }
}
