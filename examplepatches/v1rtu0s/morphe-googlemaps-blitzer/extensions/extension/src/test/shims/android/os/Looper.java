package android.os;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Deterministic JVM fake Looper with controllable message queue and clock stepping.
 */
public final class Looper {
    static final class QueuedTask {
        final Runnable callback;
        final Object token;
        final long dueElapsedMs;
        final long seq;

        QueuedTask(Runnable callback, Object token, long dueElapsedMs, long seq) {
            this.callback = callback;
            this.token = token;
            this.dueElapsedMs = dueElapsedMs;
            this.seq = seq;
        }
    }

    private static final Looper MAIN = new Looper();
    private static long nextSeq = 1L;
    private final List<QueuedTask> queue = new ArrayList<>();

    private Looper() {}

    public static void prepare() {}

    public static void prepareMainLooper() {}

    public static Looper getMainLooper() {
        return MAIN;
    }

    public static Looper myLooper() {
        return MAIN;
    }

    public static void loop() {}

    synchronized boolean enqueue(Runnable r, Object token, long dueElapsedMs) {
        if (r == null) return false;
        queue.add(new QueuedTask(r, token, dueElapsedMs, nextSeq++));
        return true;
    }

    synchronized void remove(Runnable r, Object token) {
        Iterator<QueuedTask> it = queue.iterator();
        while (it.hasNext()) {
            QueuedTask t = it.next();
            boolean matchRunnable = (r == null || t.callback == r);
            boolean matchToken = (token == null || t.token == token);
            if (matchRunnable && matchToken) {
                it.remove();
            }
        }
    }

    synchronized QueuedTask pollDueTask(long nowMs) {
        int bestIdx = -1;
        QueuedTask best = null;
        for (int i = 0; i < queue.size(); i++) {
            QueuedTask cand = queue.get(i);
            if (cand.dueElapsedMs > nowMs) continue;
            if (best == null || cand.dueElapsedMs < best.dueElapsedMs
                    || (cand.dueElapsedMs == best.dueElapsedMs && cand.seq < best.seq)) {
                best = cand;
                bestIdx = i;
            }
        }
        if (bestIdx >= 0) {
            queue.remove(bestIdx);
            return best;
        }
        return null;
    }

    /** Executes all due tasks (dueElapsedMs <= current SystemClock.elapsedRealtime()). */
    public static int drainMainLooper() {
        int ran = 0;
        for (int guard = 0; guard < 1000; guard++) {
            QueuedTask next = MAIN.pollDueTask(SystemClock.elapsedRealtime());
            if (next == null) break;
            ran++;
            next.callback.run();
        }
        return ran;
    }

    /** Advances clock incrementally and runs scheduled main-looper tasks as their due times arrive. */
    public static int advanceAndDrainMainLooper(long totalAdvanceMs) {
        long target = SystemClock.elapsedRealtime() + Math.max(0L, totalAdvanceMs);
        int ran = drainMainLooper();
        for (int guard = 0; guard < 1000; guard++) {
            long nextDue = Long.MAX_VALUE;
            synchronized (MAIN) {
                for (int i = 0; i < MAIN.queue.size(); i++) {
                    long d = MAIN.queue.get(i).dueElapsedMs;
                    if (d < nextDue) nextDue = d;
                }
            }
            if (nextDue > target) break;
            if (nextDue > SystemClock.elapsedRealtime()) {
                SystemClock.setTestNowMs(nextDue);
            }
            ran += drainMainLooper();
        }
        if (SystemClock.elapsedRealtime() < target) {
            SystemClock.setTestNowMs(target);
        }
        ran += drainMainLooper();
        return ran;
    }

    public static synchronized void clearMainLooper() {
        MAIN.queue.clear();
    }

    public static synchronized int pendingTaskCount() {
        return MAIN.queue.size();
    }
}
