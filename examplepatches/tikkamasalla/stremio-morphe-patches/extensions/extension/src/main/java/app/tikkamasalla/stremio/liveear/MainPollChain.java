package app.tikkamasalla.stremio.liveear;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * The main-thread position refresher of the listener, as ONE chain.
 *
 * The worker asks for a refresh on every position/duration read (many times a second); each ask
 * used to post a fresh self-rescheduling runnable, and Handler.post does not merge duplicates, so
 * a new endless chain started about every second and the main thread ran thousands of refreshes
 * per second late in an episode. Here a single flag is the guard: a kick starts a chain only when
 * none is alive, the chain re-posts itself once per period while the gate says a target is active,
 * and it clears the flag when it stops (target gone, listener disabled, post refused) so the next
 * kick starts exactly one new chain.
 */
final class MainPollChain {
    /** Where the refresh runs: the main looper in production, a fake in tests. */
    interface Scheduler {
        boolean onMain();
        boolean post(Runnable r);
        boolean postDelayed(Runnable r, long delayMs);
    }

    /** True while a refresh is wanted (a target is active and the listener is not disabled). */
    interface Gate {
        boolean wanted();
    }

    static final long PERIOD_MS = 1000L;

    private final Scheduler sched;
    private final Runnable refresh;
    private final Gate gate;
    private final AtomicBoolean live = new AtomicBoolean();
    /** Refreshes run so far (written on the main thread only). */
    private volatile long runs;
    private long runsAtMark;

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            runs++;
            try {
                refresh.run();
            } catch (Throwable ignored) {
            }
            boolean again = false;
            try {
                if (gate.wanted()) again = sched.postDelayed(this, PERIOD_MS);
            } catch (Throwable ignored) {
            }
            if (!again) live.set(false);
        }
    };

    MainPollChain(Scheduler sched, Gate gate, Runnable refresh) {
        this.sched = sched;
        this.gate = gate;
        this.refresh = refresh;
    }

    /** Called from any thread on every read. Starts a chain only if none is alive; never waits. */
    void kick() {
        try {
            if (!gate.wanted()) return;
            if (!live.compareAndSet(false, true)) return;
            if (sched.onMain()) {
                tick.run();
                return;
            }
            if (!sched.post(tick)) live.set(false);
        } catch (Throwable ignored) {
            live.set(false);
        }
    }

    boolean alive() {
        return live.get();
    }

    long runs() {
        return runs;
    }

    /** Refreshes since the previous call (status line). */
    synchronized long runsSinceMark() {
        long r = runs;
        long d = r - runsAtMark;
        runsAtMark = r;
        return d;
    }
}
