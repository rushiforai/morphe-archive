package io.github.matthewriley05.machu.extension.snowmountain;

import android.os.Handler;

/**
 * Delays the AOD zoom-out transition on screen-off for non-Unity Super
 * Wallpapers whose engine inlines {@code goToAodState} into {@code onCommand}.
 *
 * <p>Only one transition can be pending at a time. The pending transition is
 * cancelled when the display wakes or the engine is destroyed.</p>
 */
@SuppressWarnings("unused")
public final class DelayedAodTransition implements Runnable {

    public interface Target {
        void runDelayedAodTransition();
    }

    private static DelayedAodTransition sPending;

    private final Handler handler;
    private final Target target;

    private DelayedAodTransition(Handler handler, Target target) {
        this.handler = handler;
        this.target = target;
    }

    public static void post(Handler handler, Target target, long delayMs) {
        cancel();
        DelayedAodTransition task = new DelayedAodTransition(handler, target);
        sPending = task;
        handler.postDelayed(task, delayMs);
    }

    public static void cancel() {
        DelayedAodTransition pending = sPending;
        if (pending != null) {
            pending.handler.removeCallbacks(pending);
            sPending = null;
        }
    }

    @Override
    public void run() {
        sPending = null;
        target.runDelayedAodTransition();
    }
}
