package twitchster.extension.twitch;

import android.view.Choreographer;
import android.view.MotionEvent;

/**
 * For the report: what happens while a finger is on the screen and for a second after. Counts
 * how often the Following page refilled its list then, and how many frames took too long
 * (over 25 ms, where 16 ms is smooth), with the longest.
 */
final class DragWatch implements Choreographer.FrameCallback {
    private static final long AFTER_MS = 1000;
    private static final DragWatch INSTANCE = new DragWatch();

    static volatile int drags, fillsDuring, frames, slowFrames;
    static volatile long longestMs;
    private static volatile boolean touching;
    private static volatile long releasedAt;
    private long lastFrameNanos;
    private boolean running;

    static void touch(MotionEvent event) {
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            touching = true;
            drags++;
            INSTANCE.start();
        } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            touching = false;
            releasedAt = android.os.SystemClock.uptimeMillis();
        }
    }

    static boolean active() {
        return touching || android.os.SystemClock.uptimeMillis() - releasedAt < AFTER_MS;
    }

    static void filled() {
        if (active()) fillsDuring++;
    }

    private void start() {
        if (running) return;
        running = true;
        lastFrameNanos = 0;
        Choreographer.getInstance().postFrameCallback(this);
    }

    @Override
    public void doFrame(long frameTimeNanos) {
        if (lastFrameNanos != 0) {
            long ms = (frameTimeNanos - lastFrameNanos) / 1_000_000;
            frames++;
            if (ms > 25) slowFrames++;
            if (ms > longestMs) longestMs = ms;
        }
        lastFrameNanos = frameTimeNanos;
        if (active()) {
            Choreographer.getInstance().postFrameCallback(this);
        } else {
            running = false;
        }
    }

    static String describe() {
        return "touches " + drags + ", list refilled during them " + fillsDuring + " times, frames " + frames
                + ", slow frames (over 25 ms) " + slowFrames + ", longest " + longestMs + " ms";
    }
}
