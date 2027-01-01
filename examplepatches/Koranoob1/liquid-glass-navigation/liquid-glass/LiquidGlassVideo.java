/*
 * Unofficial Liquid Glass overlay for Morphe Patches. GPLv3, see LICENSE and NOTICE. 2026-12-25.
 */
package app.morphe.extension.youtube.patches;

import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.media.MediaCodec;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Process;
import android.os.SystemClock;
import android.util.Log;
import android.view.Choreographer;
import android.view.PixelCopy;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;

import androidx.annotation.RequiresApi;

import java.lang.ref.WeakReference;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import app.morphe.extension.youtube.settings.Settings;

/**
 * V12.37: the picture of the video behind the glass of the player, which changes together with the video. The official
 * copy is made every 66ms plus the time it takes, about 13 a second, while the video next to the glass has 24 to 60
 * pictures a second.
 * <p>
 * The player gives a frame to the screen some time before it is seen, together with the time at which it is seen. The
 * frame is copied in that time, and the glass is drawn with it in the frame of the window that is seen at the same time.
 * This only happens while the glass is shown. A video that does not come from a codec of the system is copied at times.
 */
public final class LiquidGlassVideo {
    /**
     * V12.45: the longer side of the copy, for a video that fills the screen in landscape and for a smaller one. It was 960
     * for both. Each copy is read back from the GPU and given to it again, so this is most of what the glass costs. Compared
     * through the blur of the lens: small text keeps its edges and flickers no more than before, but breaks at 540 and 480.
     */
    private static final int SIZE = 768, SMALL_SIZE = 640, SMALL_VIDEO = 1600;
    /** V12.45: at least this long from one copied frame to the next: all of a video with 30 a second, every second of 60. */
    private static final long GAP = 25;
    /** V12.45: a video that did not change in as many copies is looked at 10 times a second, until it does. */
    private static final int STILL = 15;
    private static final long STILL_GAP = 100;
    /** The codec queues a frame a moment after it was told to show it, as found by the official ambient mode. */
    private static final long QUEUE_MS = 6;
    /** A frame is given to the screen less than this before it is seen. */
    private static final long MAX_AHEAD_NS = 250_000_000;
    /** One is drawn, up to three wait for their time and one is copied to. */
    private static final int BITMAPS = 5;
    private static final int FAILURES = 3;

    private static final Handler main = new Handler(Looper.getMainLooper());
    private static final Runnable tick = LiquidGlassVideo::tick;
    private static final Runnable trim = LiquidGlassVideo::trim;
    private static final Runnable copyFrame = () -> copy(true);
    private static final Runnable copyNow = () -> copy(false);

    // Any thread.
    private static volatile Handler worker;
    /** If the glass is shown, and the frames of the video are followed. */
    private static volatile boolean wanted;
    private static volatile WeakReference<View> videoRef = new WeakReference<>(null);
    private static volatile int copyWidth, copyHeight;
    /** Counts the times the pictures so far became useless, as when the glass was hidden. */
    private static volatile int generation;
    /** When the last frame is seen, on the clock of System.nanoTime(), and when it was given to the screen. */
    private static volatile long frameSeenAt, lastFrame;
    /** The time from one copied frame to the next, at least, and when the last one was given to the screen. */
    private static volatile long gap = GAP;
    private static volatile boolean still;
    private static volatile long lastCopied;
    /** At least this long from one copied frame to the next while less work is done: 12 to 17 a second. */
    private static final long SLOW_GAP = 60;
    /** If about 15 pictures a second have to do: the device is warm, or V12.48: the render quality is set to save power. */
    private static volatile boolean slow;
    /** When the picture last changed without a frame of a codec. */
    private static volatile long lastChange;
    private static volatile int failures;
    /** The bitmaps with no picture in use, and how many there are in all. Guarded by the list. */
    private static final ArrayDeque<Bitmap> unused = new ArrayDeque<>();
    private static int bitmaps;

    // Worker thread.
    private static boolean copying, copyAgain, retried;
    /** How many copies in a row had the same picture. */
    private static int same;
    private static long started;
    /** The last picture that was copied, which the next one is compared with, and what it was copied for. */
    private static Bitmap newest;
    private static int newestOf;
    private static long newestAt;
    /** How long a copy takes. */
    private static float cost;

    // Main thread.
    private static final Set<Drawable> glasses = Collections.newSetFromMap(new WeakHashMap<>());
    private static final ArrayDeque<Picture> waiting = new ArrayDeque<>();
    private static Bitmap shown;
    private static int pictures, behind, reports, failureReports;
    private static long firstPicture;

    private static final class Picture {
        final Bitmap bitmap;
        /** When the frame of the video is seen, or 0 if that is not known. */
        final long seenAt;

        Picture(Bitmap bitmap, long seenAt) {
            this.bitmap = bitmap;
            this.seenAt = seenAt;
        }
    }

    private LiquidGlassVideo() {
    }

    /**
     * Injection point. Thread of the player. A frame of a video was given to the screen, to be seen at {@code seenAt}.
     */
    public static void onFrame(MediaCodec codec, int index, long seenAt) {
        // A video that cannot be copied is tried again once a second.
        if (!wanted || failures >= FAILURES) return;
        final long now = SystemClock.uptimeMillis();
        frameSeenAt = seenAt;
        lastFrame = now;
        Handler handler = worker;
        if (handler == null || now - lastCopied < (still ? STILL_GAP : slow ? SLOW_GAP : gap)) return;
        lastCopied = now;
        handler.removeCallbacks(copyFrame);
        handler.postDelayed(copyFrame, QUEUE_MS);
    }

    /**
     * Main thread. Called when the glass is drawn, and before each frame while it is shown.
     *
     * @return The picture to draw now, or null until the video is copied.
     */
    static Bitmap picture(Drawable glass, View video) {
        glasses.add(glass);
        if (videoRef.get() != video) {
            stop();
            videoRef = new WeakReference<>(video);
        }
        if (!wanted && !LiquidGlassPlayer.isWorthACopy(glass, glasses)) return null;
        final int width = video.getWidth(), height = video.getHeight();
        if (width <= 0 || height <= 0) return shown;
        final int longer = Math.max(width, height);
        final float scale = Math.min(1f, (float) (longer < SMALL_VIDEO ? SMALL_SIZE : SIZE) / longer);
        copyWidth = Math.max(1, Math.round(width * scale));
        copyHeight = Math.max(1, Math.round(height * scale));
        if (!wanted) {
            if (worker == null) {
                HandlerThread thread = new HandlerThread("LiquidGlassVideo", Process.THREAD_PRIORITY_DISPLAY);
                thread.start();
                worker = new Handler(thread.getLooper());
            }
            main.removeCallbacks(trim);
            gap = GAP;
            still = false;
            slow = isSlow();
            failures = 0;
            lastChange = SystemClock.uptimeMillis();
            wanted = true;
            main.post(() -> LiquidGlassPlayer.onShown(video));
            // Those drawn before this have the black shape of the app.
            main.post(LiquidGlassVideo::redraw);
            copyWithoutFrame(video);
            main.removeCallbacks(tick);
            main.postDelayed(tick, 50);
        }
        return shown;
    }

    private static boolean isSlow() {
        return LiquidGlassPlayer.isWarm() || Settings.LIQUID_GLASS_QUALITY.get() == Settings.LiquidGlassQuality.ECONOMY;
    }

    static boolean isWanted() {
        return wanted;
    }

    /** If the first picture is on its way, since the glass was shown a moment ago. */
    static boolean isStarting() {
        return wanted && shown == null && failures == 0;
    }

    /** Main thread. While the glass is shown: ends it when it no longer is, and copies a video whose frames are not followed. */
    private static void tick() {
        View video = videoRef.get();
        if (video == null || !video.isAttachedToWindow() || !LiquidGlassPlayer.isShown(glasses)) {
            stop();
            // What is left at the top is drawn without the last picture, which no longer moves with the video. Only that: a
            // button that the app made transparent would start the copies again when it is drawn.
            for (Drawable glass : glasses) if (LiquidGlassPlayer.isAtTheTop(glass)) glass.invalidateSelf();
            return;
        }
        if (LiquidGlassPlayer.isPaused(video)) {
            // Drawn again without the picture, which would no longer change.
            stop();
            redraw();
            return;
        }
        slow = isSlow();
        // The app fades its dark layers in over a paused video too.
        if (LiquidGlassPlayer.isShadeChanged()) redraw();
        final long now = SystemClock.uptimeMillis();
        final boolean onSurface = video instanceof SurfaceView;
        long next = 250;
        if (!onSurface || now - lastFrame > 200) {
            copyWithoutFrame(video);
            final long still = now - lastChange;
            next = failures >= FAILURES ? 1000 : still < 500 ? onSurface && !slow ? 33 : 66 : still < 3000 ? 250 : 1000;
        }
        main.postDelayed(tick, next);
    }

    private static void copyWithoutFrame(View video) {
        if (video instanceof SurfaceView) {
            worker.post(copyNow);
        } else if (video instanceof TextureView texture) {
            Bitmap bitmap = take();
            if (bitmap == null) return;
            final boolean copied = texture.isAvailable() && texture.getBitmap(bitmap) != null;
            final int of = generation;
            worker.post(() -> onCopied(copied, bitmap, 0, of));
        }
    }

    /** Main thread. The glass is hidden, or shows another video. */
    private static void stop() {
        main.removeCallbacks(tick);
        wanted = false;
        generation++;
        lastFrame = lastChange = 0;
        pictures = behind = 0;
        for (Picture picture : waiting) give(picture.bitmap);
        waiting.clear();
        if (shown != null) give(shown);
        shown = null;
        main.removeCallbacks(trim);
        main.postDelayed(trim, 20_000);
    }

    /** Main thread. The buttons were hidden for a while, so the bitmaps are not kept. */
    private static void trim() {
        synchronized (unused) {
            bitmaps -= unused.size();
            unused.clear();
        }
    }

    private static Bitmap take() {
        final int width = copyWidth, height = copyHeight;
        synchronized (unused) {
            for (Bitmap bitmap; (bitmap = unused.poll()) != null; ) {
                if (bitmap.getWidth() == width && bitmap.getHeight() == height) return bitmap;
                bitmaps--;
            }
            if (bitmaps >= BITMAPS) return null;
            bitmaps++;
        }
        return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
    }

    private static void give(Bitmap bitmap) {
        synchronized (unused) {
            unused.add(bitmap);
        }
    }

    /** Worker thread. */
    private static void copy(boolean ofFrame) {
        final long now = SystemClock.uptimeMillis();
        if (copying && now - started < 1000) {
            copyAgain |= ofFrame;
            return;
        }
        if (!wanted || !(videoRef.get() instanceof SurfaceView video)) return;
        Bitmap bitmap = take();
        // All are waiting, as while the main thread is busy.
        if (bitmap == null) return;
        copying = true;
        final int of = generation;
        final long seenAt = ofFrame ? frameSeenAt : 0;
        started = now;
        try {
            if (video.getHolder().getSurface().isValid()) {
                PixelCopy.request(video, bitmap, result -> {
                    cost += (Math.min(50, SystemClock.uptimeMillis() - now) - cost) * 0.1f;
                    if (cost > 16) gap = 60;
                    else if (cost < 12) gap = GAP;
                    onCopied(result == PixelCopy.SUCCESS, bitmap, seenAt, of);
                }, worker);
                return;
            }
        } catch (IllegalArgumentException ex) {
            // The surface went away.
        }
        onCopied(false, bitmap, seenAt, of);
    }

    /** Worker thread. */
    private static void onCopied(boolean copied, Bitmap bitmap, long seenAt, int of) {
        copying = false;
        final boolean again = copyAgain;
        copyAgain = false;
        if (of != generation) {
            give(bitmap);
        } else if (!copied) {
            give(bitmap);
            if (++failures == FAILURES) {
                newest = null;
                main.post(() -> onFailed(of));
            }
        } else {
            failures = 0;
            final Bitmap last = newestOf == of ? newest : null;
            final long now = SystemClock.uptimeMillis();
            if (last != null && bitmap.sameAs(last)) {
                // The glass over a still video is not drawn again. In a moving one, the frame was queued later than usual.
                give(bitmap);
                if (seenAt != 0 && ++same >= STILL) still = true;
                if (seenAt != 0 && !retried && !again && now - newestAt < 100) {
                    retried = true;
                    worker.postDelayed(copyFrame, QUEUE_MS);
                }
            } else {
                if (seenAt == 0 && last != null) lastChange = now;
                newest = bitmap;
                newestOf = of;
                newestAt = now;
                retried = still = false;
                same = 0;
                bitmap.prepareToDraw();
                main.post(() -> onPicture(bitmap, seenAt, of));
            }
        }
        if (again) copy(true);
    }

    /** Main thread. Such as a video with DRM: the glass has only its rim, and no old picture. */
    private static void onFailed(int of) {
        if (of != generation) return;
        if (shown != null) give(shown);
        shown = null;
        redraw();
        if (failureReports++ < 3) Log.i("LiquidGlassNavigation", "v12.41 player video not copied");
    }

    /** Main thread. */
    private static void onPicture(Bitmap bitmap, long seenAt, int of) {
        if (of != generation) {
            give(bitmap);
            return;
        }
        waiting.add(new Picture(bitmap, seenAt));
        final long ahead = seenAt - System.nanoTime();
        if (ahead <= 0 || ahead > MAX_AHEAD_NS || shown == null) {
            if (seenAt != 0) behind++;
            show(Long.MAX_VALUE);
        } else {
            Vsync.watch();
        }
    }

    /** Main thread. Shows the last picture whose time has come. */
    private static void show(long at) {
        Picture next = null;
        for (Picture first; (first = waiting.peek()) != null && first.seenAt <= at; ) {
            if (next != null) give(next.bitmap);
            next = waiting.poll();
        }
        if (next == null) return;
        if (shown != null) give(shown);
        shown = next.bitmap;
        redraw();
        report(next.seenAt != 0);
    }

    static void redraw() {
        for (Drawable glass : glasses) glass.invalidateSelf();
    }

    /** Logs how well the glass follows the video, once after a second or two of it, up to 3 times. */
    private static void report(boolean ofFrame) {
        final long now = SystemClock.uptimeMillis();
        if (++pictures == 1) {
            firstPicture = now;
            behind = 0;
        }
        if (pictures != 49 || reports >= 3) return;
        reports++;
        Log.i("LiquidGlassNavigation", "v12.48 player glass follows the video; pictures/s="
                + Math.round(480_000f / Math.max(1, now - firstPicture)) / 10f + " copy=" + Math.round(cost) + "ms "
                + (ofFrame ? "behind=" + behind + "/48" : "timed") + (slow ? " slow" : ""));
    }

    /** Only loaded while the glass is shown, as there is no such callback before Android 13. */
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private static final class Vsync implements Choreographer.VsyncCallback {
        private static final Vsync callback = new Vsync();
        private static boolean watched;

        static void watch() {
            if (watched) return;
            watched = true;
            Choreographer.getInstance().postVsyncCallback(callback);
        }

        @Override
        public void onVsync(Choreographer.FrameData data) {
            watched = false;
            show(data.getPreferredFrameTimeline().getExpectedPresentationTimeNanos());
            if (!waiting.isEmpty()) watch();
        }
    }
}
