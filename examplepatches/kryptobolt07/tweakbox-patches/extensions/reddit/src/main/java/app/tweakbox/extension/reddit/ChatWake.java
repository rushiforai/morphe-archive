package app.tweakbox.extension.reddit;

import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.WeakHashMap;

/** One SDK sync loop per thread. Never cancel a job that is applying a response or guess between sessions. */
final class ChatWake {
    private static final class Cycle {
        Object job;
        boolean longPoll;
        boolean wake;
        boolean cancelled;
    }

    private final WeakHashMap<Thread, Cycle> loops = new WeakHashMap<>();
    private final IdentityHashMap<Object, Boolean> activePolls = new IdentityHashMap<>();

    private void prune() {
        Iterator<Thread> it = loops.keySet().iterator();
        while (it.hasNext()) {
            Thread thread = it.next();
            if (thread == null || thread.getState() == Thread.State.TERMINATED) it.remove();
        }
    }

    synchronized long begin(Thread owner, long original, int seconds) {
        prune();
        Cycle cycle = loops.computeIfAbsent(owner, key -> new Cycle());
        boolean immediate = cycle.wake;
        cycle.wake = false;
        cycle.cancelled = false;
        cycle.job = null;
        long value = immediate ? 0
                : original > 0 && seconds >= 10 && seconds <= 30 && seconds % 5 == 0
                        ? seconds * 1000L : original;
        cycle.longPoll = value > 0;
        return value;
    }

    /** Records the launched job; returns it for immediate cancellation if a wake already landed before launch. */
    synchronized Object started(Thread owner, Object job) {
        prune();
        Cycle cycle = loops.get(owner);
        if (cycle == null) return null;
        cycle.job = job;
        if (cycle.longPoll && cycle.wake && !cycle.cancelled && job != null) {
            cycle.cancelled = true;
            return job;
        }
        return null;
    }

    synchronized void finished(Thread owner) {
        Cycle cycle = loops.get(owner);
        if (cycle != null) {
            cycle.job = null;
            cycle.longPoll = false;
            cycle.cancelled = false;
            if (owner != null && owner.getState() == Thread.State.TERMINATED) loops.remove(owner);
        }
        prune();
    }

    /**
     * Registers an outgoing foreground long-poll call, or returns the sync job to cancel right away if a write
     * succeeded between {@link #begin} and network entry.
     */
    synchronized Object pollStarted(Object token) {
        prune();
        if (loops.size() == 1) {
            Cycle cycle = loops.values().iterator().next();
            if (cycle.longPoll && cycle.wake && !cycle.cancelled && cycle.job != null) {
                cycle.cancelled = true;
                return cycle.job;
            }
        }
        if (token != null) activePolls.put(token, Boolean.TRUE);
        return null;
    }

    synchronized void pollEnded(Object token) {
        if (token != null) activePolls.remove(token);
    }

    synchronized Object wake() {
        prune();
        if (loops.size() != 1) return null;
        Cycle cycle = loops.values().iterator().next();
        cycle.wake = true;
        if (!cycle.longPoll || cycle.cancelled || cycle.job == null || activePolls.size() != 1) return null;
        cycle.cancelled = true;
        activePolls.clear();
        return cycle.job;
    }
}
