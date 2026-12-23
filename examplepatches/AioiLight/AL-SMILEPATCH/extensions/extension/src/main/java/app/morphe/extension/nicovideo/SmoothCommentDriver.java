package app.morphe.extension.nicovideo;

import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.Choreographer;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.WeakHashMap;

/**
 * Runtime driver for the "Smooth comment rendering" patch (v3).
 *
 * Addresses three independent sources of judder that remain even after
 * removing the stock 8 ms post-draw pacer delay:
 *
 * 1. Vsync-locked scheduling (Choreographer):
 *    The stock loop posts the next comment tick on a Handler from
 *    OnDrawFinish, so each tick samples playback time at an arbitrary
 *    offset after the previous draw (vsync_N + drawElapsed_N). Any
 *    frame-to-frame variation in draw time injects velocity jitter into
 *    every comment. Scheduling via Choreographer.postFrameCallback runs
 *    each tick at the exact vsync timestamp (frameTimeNanos), and
 *    flushing Compose's global snapshot synchronously before
 *    CALLBACK_TRAVERSAL ensures CommentCanvas redraws in the SAME vsync
 *    (preventing half-rate ping-pong).
 *
 *    Cancellation compatibility: the host app stops the loop by calling
 *    handler.removeCallbacks(runnable). Keeping a long-delayed sentinel
 *    of the same runnable on that Handler and checking
 *    Handler.hasCallbacks(runnable) in doFrame detects cancellation
 *    without hooking any removeCallbacks call site.
 *
 * 2. Monotonic sub-millisecond PLL comment clock:
 *    The stock clock (z4a.a) advances with System.currentTimeMillis(),
 *    truncates (dt * playbackSpeed) to integer ms every frame, hard-snaps
 *    to ExoPlayer.getCurrentPosition() whenever the interpolated clock
 *    falls 1 ms behind (which happens constantly at fractional speeds
 *    like 1.25x/1.5x or on short frames), and returns an integer ms
 *    (producing a 40 Hz 8/8/9 ms beat on 120 Hz displays). Replacing it
 *    with a Choreographer-timestamped double-precision PLL clock keeps a
 *    12 ms deadband to absorb AudioTrack quantization jitter, smoothly
 *    converges drift outside the deadband, snaps immediately on seeks
 *    or external resets, and publishes sub-millisecond double time.
 *
 * 3. Subpixel float X coordinates:
 *    The stock renderer truncates each scrolling comment's X coordinate
 *    to int (ts1.b -> ss1.n) even though its Paint already enables
 *    subpixel text rendering. At 120 Hz comments move ~1.5-4 px/frame,
 *    so integer truncation causes visible 1px/2px or 2px/3px velocity
 *    oscillation every frame. We compute the exact double relative X
 *    from the sub-millisecond clock and store per-comment float X values
 *    in a zero-allocation identity table read during canvas drawing,
 *    while keeping the integer ss1.n field valid for any unpatched reader.
 */
public final class SmoothCommentDriver {

    // Sentinel timeout on the host Handler; long enough never to fire during
    // normal playback, short enough to act as a safety net if vsync stalls.
    private static final long SENTINEL_DELAY_MS = 5000L;

    // PLL clock tuning.
    private static final double MAX_FRAME_DT_MS = 100.0;
    private static final double SNAP_THRESHOLD_MS = 250.0;
    private static final double RESUME_SNAP_THRESHOLD_MS = 150.0;
    private static final double JITTER_DEADBAND_MS = 12.0;
    private static final double PLL_TAU_MS = 180.0;
    private static final double PLL_MAX_ALPHA = 0.25;

    // Zero-allocation identity table for active scrolling comments' float X.
    // The comment renderer caps active comments per layer at 40, so 256 slots
    // keeps load factor low (~15%) with O(1) lookup and zero Float boxing.
    private static final int X_TABLE_SIZE = 256;
    private static final int X_TABLE_MASK = X_TABLE_SIZE - 1;
    private static final int X_TABLE_MAX_LOAD = 192;
    private static final Object X_TABLE_LOCK = new Object();
    private static final Object[] xKeys = new Object[X_TABLE_SIZE];
    private static final float[] xVals = new float[X_TABLE_SIZE];
    private static int xCount = 0;

    // Main-thread state shared between Choreographer doFrame -> clock -> layout -> draw.
    private static final WeakHashMap<Handler, FrameDriver> DRIVERS =
            new WeakHashMap<Handler, FrameDriver>();
    private static final WeakHashMap<Object, ClockState> CLOCKS =
            new WeakHashMap<Object, ClockState>();

    private static long activeFrameTimeNanos = 0L;
    private static boolean hasLastClockTime = false;
    private static double lastClockTimeMs = 0.0;
    private static int lastClockIntMs = 0;
    private static double lastRelativeX = 0.0;

    // Cached reflective lookup for Handler.hasCallbacks(Runnable) (API 29+).
    private static boolean hasCallbacksResolved = false;
    private static Method hasCallbacksMethod = null;

    // Cached reflective lookup for Snapshot.Companion.sendApplyNotifications().
    private static boolean snapshotFlushResolved = false;
    private static Object snapshotCompanion = null;
    private static Method sendApplyNotificationsMethod = null;

    private SmoothCommentDriver() {
    }

    // ------------------------------------------------------------------
    // 1. Choreographer vsync frame scheduler
    // ------------------------------------------------------------------

    /**
     * Replaces Handler.post / Handler.postDelayed(runnable, 8 - elapsed)
     * in the comment canvas's OnDrawFinish callback.
     */
    public static void scheduleNextFrame(Handler handler, Runnable runnable) {
        if (handler == null || runnable == null) {
            return;
        }
        // Only use Choreographer on the main thread when Handler.hasCallbacks
        // is available (API 29+) so host removeCallbacks() cancellation stays
        // 100% honored. Fall back to immediate Handler.post otherwise.
        if (Build.VERSION.SDK_INT < 29
                || Looper.myLooper() != Looper.getMainLooper()
                || getHasCallbacksMethod() == null) {
            handler.post(runnable);
            return;
        }
        try {
            FrameDriver driver = DRIVERS.get(handler);
            if (driver == null) {
                driver = new FrameDriver(handler);
                DRIVERS.put(handler, driver);
            }
            driver.schedule(runnable);
        } catch (Throwable ignored) {
            handler.post(runnable);
        }
    }

    private static final class FrameDriver implements Choreographer.FrameCallback {
        private final WeakReference<Handler> handlerRef;
        private Runnable pendingRunnable;
        private boolean pending;

        FrameDriver(Handler handler) {
            this.handlerRef = new WeakReference<Handler>(handler);
        }

        void schedule(Runnable runnable) {
            Handler handler = handlerRef.get();
            if (handler == null) {
                return;
            }
            if (pending && pendingRunnable == runnable) {
                if (!handlerHasCallbacks(handler, runnable)) {
                    handler.postDelayed(runnable, SENTINEL_DELAY_MS);
                }
                return;
            }
            Choreographer choreographer = Choreographer.getInstance();
            if (pending) {
                choreographer.removeFrameCallback(this);
            }
            pendingRunnable = runnable;
            pending = true;
            handler.removeCallbacks(runnable);
            handler.postDelayed(runnable, SENTINEL_DELAY_MS);
            choreographer.postFrameCallback(this);
        }

        @Override
        public void doFrame(long frameTimeNanos) {
            Runnable runnable = pendingRunnable;
            pending = false;
            pendingRunnable = null;
            if (runnable == null) {
                return;
            }
            Handler handler = handlerRef.get();
            if (handler == null || !handlerHasCallbacks(handler, runnable)) {
                // Host called handler.removeCallbacks(runnable); stop cleanly.
                return;
            }
            // Clear sentinel before running the tick.
            handler.removeCallbacks(runnable);

            activeFrameTimeNanos = frameTimeNanos;
            try {
                runnable.run();
            } finally {
                activeFrameTimeNanos = 0L;
            }
            // Apply Compose state write (commentDrawRequestCount++) immediately
            // during CALLBACK_ANIMATION so CALLBACK_TRAVERSAL draws in this
            // exact same vsync instead of deferring to the next vsync.
            flushComposeSnapshots();
        }
    }

    private static Method getHasCallbacksMethod() {
        if (!hasCallbacksResolved) {
            hasCallbacksResolved = true;
            try {
                hasCallbacksMethod = Handler.class.getMethod("hasCallbacks", Runnable.class);
            } catch (Throwable ignored) {
                hasCallbacksMethod = null;
            }
        }
        return hasCallbacksMethod;
    }

    private static boolean handlerHasCallbacks(Handler handler, Runnable runnable) {
        Method m = getHasCallbacksMethod();
        if (m == null) {
            return true;
        }
        try {
            return Boolean.TRUE.equals(m.invoke(handler, runnable));
        } catch (Throwable ignored) {
            return true;
        }
    }

    private static void flushComposeSnapshots() {
        if (!snapshotFlushResolved) {
            snapshotFlushResolved = true;
            try {
                Class<?> snapshotClass = Class.forName(
                        "androidx.compose.runtime.snapshots.Snapshot");
                Object companion = snapshotClass.getField("Companion").get(null);
                if (companion != null) {
                    sendApplyNotificationsMethod =
                            companion.getClass().getMethod("sendApplyNotifications");
                    snapshotCompanion = companion;
                }
            } catch (Throwable ignored) {
                snapshotCompanion = null;
                sendApplyNotificationsMethod = null;
            }
        }
        if (sendApplyNotificationsMethod != null && snapshotCompanion != null) {
            try {
                sendApplyNotificationsMethod.invoke(snapshotCompanion);
            } catch (Throwable ignored) {
            }
        }
    }

    // ------------------------------------------------------------------
    // 2. Monotonic sub-millisecond PLL comment clock
    // ------------------------------------------------------------------

    private static final class ClockState {
        boolean initialized;
        double smoothPosMs;
        long lastNanos;
        boolean wasPlaying;
        long lastWrittenPosMs;
        long lastWrittenWallMs;
    }

    /**
     * Computes the smoothed comment playback timestamp in ms (returned as long
     * for storing into the host clock's position field) and records the exact
     * sub-millisecond double timestamp for subpixel X layout.
     */
    public static long advanceClock(
            Object clockInstance,
            float playbackSpeed,
            int playerPositionMs,
            boolean isPlaying,
            long storedPosMs,
            long storedWallMs,
            long nowWallMs
    ) {
        // Choreographer frameTimeNanos is in System.nanoTime() (CLOCK_MONOTONIC) timebase.
        long nowNanos = activeFrameTimeNanos != 0L
                ? activeFrameTimeNanos
                : System.nanoTime();

        float speed = (playbackSpeed > 0.0f
                && !Float.isNaN(playbackSpeed)
                && !Float.isInfinite(playbackSpeed))
                ? playbackSpeed
                : 1.0f;

        ClockState state = CLOCKS.get(clockInstance);
        if (state == null) {
            state = new ClockState();
            CLOCKS.put(clockInstance, state);
        }

        boolean externallyModified = state.initialized
                && (storedPosMs != state.lastWrittenPosMs
                || storedWallMs != state.lastWrittenWallMs);

        if (!state.initialized) {
            state.smoothPosMs = (!isPlaying && storedPosMs > 0L)
                    ? (double) storedPosMs
                    : (double) playerPositionMs;
            state.initialized = true;
            state.lastNanos = nowNanos;
            state.wasPlaying = isPlaying;
        } else if (externallyModified) {
            // Host explicitly reset clock fields (e.g. seek or clip start).
            state.smoothPosMs = (double) storedPosMs;
            state.lastNanos = nowNanos;
            state.wasPlaying = isPlaying;
        } else if (isPlaying) {
            double dtMs = (double) (nowNanos - state.lastNanos) * 1.0e-6;
            state.lastNanos = nowNanos;
            if (!state.wasPlaying) {
                state.wasPlaying = true;
                if (Math.abs((double) playerPositionMs - state.smoothPosMs)
                        > RESUME_SNAP_THRESHOLD_MS) {
                    state.smoothPosMs = (double) playerPositionMs;
                }
            } else if (dtMs > MAX_FRAME_DT_MS) {
                state.smoothPosMs = (double) playerPositionMs;
            } else {
                if (dtMs < 0.0) {
                    dtMs = 0.0;
                }
                double prevPos = state.smoothPosMs;
                double advanced = prevPos + dtMs * (double) speed;
                double error = (double) playerPositionMs - advanced;
                double snapThreshold = SNAP_THRESHOLD_MS * Math.max(1.0, (double) speed);
                if (Math.abs(error) > snapThreshold) {
                    // Genuine seek, loop, or large stall.
                    state.smoothPosMs = (double) playerPositionMs;
                } else {
                    double nextPos = advanced;
                    if (Math.abs(error) > JITTER_DEADBAND_MS) {
                        double excess = error > 0.0
                                ? (error - JITTER_DEADBAND_MS)
                                : (error + JITTER_DEADBAND_MS);
                        double alpha = Math.min(PLL_MAX_ALPHA, dtMs / PLL_TAU_MS);
                        nextPos = advanced + excess * alpha;
                    }
                    // Keep forward playback strictly monotonic so comments never
                    // jitter backwards by a fraction of a pixel.
                    if (nextPos < prevPos) {
                        nextPos = prevPos;
                    }
                    state.smoothPosMs = nextPos;
                }
            }
            if (state.smoothPosMs < 0.0) {
                state.smoothPosMs = 0.0;
            }
        } else {
            // Paused: preserve stock behavior (hold position steady).
            state.lastNanos = nowNanos;
            state.wasPlaying = false;
        }

        long writtenPosMs = (long) state.smoothPosMs;
        state.lastWrittenPosMs = writtenPosMs;
        state.lastWrittenWallMs = nowWallMs;

        // Publish exact sub-millisecond timestamp and clear previous frame's
        // subpixel X entries right before the renderer updates all active items.
        lastClockTimeMs = state.smoothPosMs;
        lastClockIntMs = (int) writtenPosMs;
        hasLastClockTime = true;
        clearCommentXs();

        return writtenPosMs;
    }

    // ------------------------------------------------------------------
    // 3. Subpixel float X calculation & zero-allocation lookup table
    // ------------------------------------------------------------------

    /**
     * Replaces the scrolling branch of ts1.b(comment, timeMs).
     * Uses the sub-millisecond double clock when called for the live frame
     * tick, and exact integer timeMs when called by collision layout (ts1.c).
     */
    public static int computeRelativeX(
            int timeMs,
            long startMs,
            long durationMs,
            int canvasWidth,
            int commentWidth
    ) {
        double exactTimeMs = (hasLastClockTime && timeMs == lastClockIntMs)
                ? lastClockTimeMs
                : (double) timeMs;
        double elapsed = exactTimeMs - (double) (startMs - 1000L);
        double denom = (double) (durationMs + 1000L);
        double relX = (denom != 0.0)
                ? (-elapsed) * ((double) (canvasWidth + commentWidth) / denom)
                : 0.0;
        lastRelativeX = relX;
        return (int) relX;
    }

    /**
     * Called right after ts1.b in the per-frame position updater for scrolling
     * comments, where widthSum = ts1.d + ts1.b.
     */
    public static void storeScrollingCommentX(Object comment, int widthSum) {
        if (comment == null) {
            return;
        }
        float exactX = (float) (lastRelativeX + (double) widthSum * 0.5);
        putCommentX(comment, exactX);
    }

    /**
     * Replaces int-to-float conversion of ss1.n during comment canvas drawing.
     * Falls back to fallbackIntX for fixed (ue/shita) comments or if the
     * integer field was updated through an unhooked code path.
     */
    public static float getCommentX(Object comment, int fallbackIntX) {
        if (comment == null) {
            return (float) fallbackIntX;
        }
        float cached = lookupCommentX(comment);
        if (!Float.isNaN(cached) && Math.abs(cached - (float) fallbackIntX) <= 2.0f) {
            return cached;
        }
        return (float) fallbackIntX;
    }

    private static void clearCommentXs() {
        synchronized (X_TABLE_LOCK) {
            if (xCount > 0) {
                Arrays.fill(xKeys, null);
                xCount = 0;
            }
        }
    }

    private static void putCommentX(Object comment, float x) {
        synchronized (X_TABLE_LOCK) {
            if (xCount >= X_TABLE_MAX_LOAD) {
                Arrays.fill(xKeys, null);
                xCount = 0;
            }
            int idx = System.identityHashCode(comment) & X_TABLE_MASK;
            for (int probe = 0; probe < X_TABLE_SIZE; probe++) {
                Object existing = xKeys[idx];
                if (existing == null) {
                    xKeys[idx] = comment;
                    xVals[idx] = x;
                    xCount++;
                    return;
                }
                if (existing == comment) {
                    xVals[idx] = x;
                    return;
                }
                idx = (idx + 1) & X_TABLE_MASK;
            }
        }
    }

    private static float lookupCommentX(Object comment) {
        synchronized (X_TABLE_LOCK) {
            if (xCount == 0) {
                return Float.NaN;
            }
            int idx = System.identityHashCode(comment) & X_TABLE_MASK;
            for (int probe = 0; probe < X_TABLE_SIZE; probe++) {
                Object existing = xKeys[idx];
                if (existing == null) {
                    return Float.NaN;
                }
                if (existing == comment) {
                    return xVals[idx];
                }
                idx = (idx + 1) & X_TABLE_MASK;
            }
            return Float.NaN;
        }
    }
}
