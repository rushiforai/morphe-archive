package app.southstar21.extension.shared.bar;

import android.graphics.Canvas;

import java.util.function.Consumer;

/**
 * Between the bar's own code and the app it runs in: Android calls most of that code (listeners, drawing,
 * measuring, touches), and an error thrown back there closes the app. The first one ends the bar instead:
 * from then on its views do and draw nothing, and whoever put it up is told, once.
 */
final class Guard {
    private final Consumer<Throwable> stopped;
    private boolean broken;

    Guard(Consumer<Throwable> stopped) {
        this.stopped = stopped;
    }

    /** Whether the bar has ended, by an error or by being taken away. */
    boolean broken() {
        return broken;
    }

    /** Taken away as it should be: nothing to tell. */
    void close() {
        broken = true;
    }

    /** What the bar does before each frame. */
    interface Frame {
        /** Whether the bar is in the app's window at all. */
        boolean there();

        /** False to skip the frame. */
        boolean beforeFrame();
    }

    /**
     * Runs {@code frame}, not for a bar that has ended or gone: taken away by another listener of this very
     * frame, Android still tells it of that one.
     */
    boolean frame(Frame frame) {
        if (broken || !frame.there()) return true;
        try {
            return frame.beforeFrame();
        } catch (Throwable t) {
            caught(t);
            return true;
        }
    }

    void caught(Throwable error) {
        if (broken) return;
        broken = true;
        stopped.accept(error);
    }

    /** The same while drawing: what was saved on {@code canvas} since {@code depth} goes with it. */
    void caught(Throwable error, Canvas canvas, int depth) {
        if (canvas.getSaveCount() > depth) canvas.restoreToCount(depth);
        caught(error);
    }
}
