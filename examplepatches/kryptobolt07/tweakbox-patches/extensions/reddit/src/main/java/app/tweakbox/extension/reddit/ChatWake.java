package app.tweakbox.extension.reddit;

import java.util.WeakHashMap;

/** One SDK sync loop per thread. Never cancel a job that is applying a response or guess between sessions. */
final class ChatWake {
    private static final class Cycle {
        Object job;
        boolean wake;
        boolean cancelled;
    }

    private final WeakHashMap<Thread, Cycle> loops = new WeakHashMap<>();
    private int polls;

    synchronized long begin(Thread owner, long original, int seconds) {
        Cycle cycle = loops.computeIfAbsent(owner, key -> new Cycle());
        boolean immediate = cycle.wake;
        cycle.wake = false;
        cycle.cancelled = false;
        if (immediate) return 0;
        return original > 0 && seconds >= 10 && seconds <= 30 && seconds % 5 == 0
                ? seconds * 1000L : original;
    }

    synchronized void started(Thread owner, Object job) {
        Cycle cycle = loops.get(owner);
        if (cycle != null) cycle.job = job;
    }

    synchronized void finished(Thread owner) {
        Cycle cycle = loops.get(owner);
        if (cycle == null) return;
        cycle.job = null;
        if (!cycle.wake) loops.remove(owner);
    }

    synchronized void polling(boolean active) { polls += active ? 1 : -1; }

    synchronized Object wake() {
        if (loops.size() != 1) return null;
        Cycle cycle = loops.values().iterator().next();
        cycle.wake = true;
        if (polls != 1 || cycle.cancelled || cycle.job == null) return null;
        cycle.cancelled = true;
        return cycle.job;
    }
}
