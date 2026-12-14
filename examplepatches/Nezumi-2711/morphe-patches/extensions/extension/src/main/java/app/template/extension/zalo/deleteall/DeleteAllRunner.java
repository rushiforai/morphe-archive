package app.template.extension.zalo.deleteall;

import java.util.ArrayList;
import java.util.List;

/**
 * The batching loop of Delete all media: deletes {@code items} in batches of {@link #BATCH_SIZE}, pausing
 * {@link #BATCH_DELAY_MS} between batches, and stops at the first failure or when cancelled. Knows nothing about
 * Zalo or Android (the deletion itself is a {@link Backend}), so it is unit tested.
 */
final class DeleteAllRunner {
    /** Items deleted per batch. */
    static final int BATCH_SIZE = 50;
    /** Pause between two batches. */
    static final long BATCH_DELAY_MS = 1000;

    enum State { COMPLETED, CANCELLED, FAILED }

    static final class Result {
        final int done;
        final int total;
        final State state;
        final Throwable failure;

        Result(int done, int total, State state, Throwable failure) {
            this.done = done;
            this.total = total;
            this.state = state;
            this.failure = failure;
        }
    }

    interface Backend {
        /** Deletes [batch] and returns how many items were actually deleted; fewer than the batch size is a failure. */
        int deleteBatch(List<Object> batch) throws Exception;
    }

    interface Listener {
        /** Called from the running thread with the total deleted so far, before the first batch and after each. */
        void onProgress(int done, int total);
    }

    private final int batchSize;
    private final long delayMs;
    private final Object lock = new Object();
    private boolean cancelled;

    DeleteAllRunner() {
        this(BATCH_SIZE, BATCH_DELAY_MS);
    }

    DeleteAllRunner(int batchSize, long delayMs) {
        this.batchSize = batchSize;
        this.delayMs = delayMs;
    }

    /** Stops after the batch in flight; any thread. */
    void cancel() {
        synchronized (lock) {
            cancelled = true;
            lock.notifyAll();
        }
    }

    private boolean isCancelled() {
        synchronized (lock) {
            return cancelled;
        }
    }

    /** Splits [items] into consecutive batches of at most [size]. */
    static <T> List<List<T>> split(List<T> items, int size) {
        List<List<T>> batches = new ArrayList<>();
        for (int from = 0; from < items.size(); from += size) {
            batches.add(new ArrayList<>(items.subList(from, Math.min(items.size(), from + size))));
        }
        return batches;
    }

    /** Waits up to the delay, returning early when cancelled. */
    private void pause() {
        long deadline = System.nanoTime() + delayMs * 1_000_000L;
        synchronized (lock) {
            while (!cancelled) {
                long left = (deadline - System.nanoTime()) / 1_000_000L;
                if (left <= 0) return;
                try {
                    lock.wait(left);
                } catch (InterruptedException interrupted) {
                    cancelled = true;
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    Result run(List<Object> items, Backend backend, Listener listener) {
        int total = items.size();
        int done = 0;
        listener.onProgress(0, total);
        List<List<Object>> batches = split(items, batchSize);
        for (int index = 0; index < batches.size(); index++) {
            if (isCancelled()) return new Result(done, total, State.CANCELLED, null);
            List<Object> batch = batches.get(index);
            int deleted;
            try {
                deleted = backend.deleteBatch(batch);
            } catch (Exception | LinkageError failure) {
                return new Result(done, total, State.FAILED, failure);
            }
            done += Math.max(0, Math.min(deleted, batch.size()));
            listener.onProgress(done, total);
            if (deleted < batch.size()) return new Result(done, total, State.FAILED, null);
            if (index < batches.size() - 1) {
                pause();
            }
        }
        return new Result(done, total, State.COMPLETED, null);
    }
}
