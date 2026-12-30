package app.southstar21.extension.shared.bar;

import android.view.Choreographer;

import java.util.ArrayDeque;

/** Previews waiting to be built, one a frame so a page of them doesn't stall. */
final class BuildQueue {
    private static final ArrayDeque<Runnable> queue = new ArrayDeque<>();
    private static boolean draining;

    private BuildQueue() {
    }

    static void enqueue(Runnable build) {
        queue.add(build);
        if (draining) return;
        draining = true;
        Choreographer.getInstance().postFrameCallback(new Choreographer.FrameCallback() {
            @Override
            public void doFrame(long frameTimeNanos) {
                Runnable next = queue.poll();
                if (next != null) next.run();
                if (queue.isEmpty()) {
                    draining = false;
                } else {
                    Choreographer.getInstance().postFrameCallback(this);
                }
            }
        });
    }
}
