package dev.jason.gboardpatches.extension.lanftp.runtime;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/** Bounded session executor whose submission and shutdown signals are strictly ordered. */
final class LanFtpSessionExecutor extends ThreadPoolExecutor {
    private static final AtomicInteger THREAD_ID = new AtomicInteger();

    LanFtpSessionExecutor(int maxThreads) {
        this(maxThreads, runnable -> {
            Thread thread = new Thread(
                    runnable, "LanFtpSession-" + THREAD_ID.incrementAndGet());
            thread.setDaemon(true);
            return thread;
        });
    }

    LanFtpSessionExecutor(int maxThreads, ThreadFactory threadFactory) {
        super(
                0,
                Math.max(1, maxThreads),
                30L,
                TimeUnit.SECONDS,
                new SynchronousQueue<>(),
                Objects.requireNonNull(threadFactory, "threadFactory"),
                new AbortPolicy());
    }

    @Override
    public synchronized void execute(Runnable command) {
        super.execute(command);
    }

    @Override
    public synchronized void shutdown() {
        super.shutdown();
    }

    @Override
    public synchronized List<Runnable> shutdownNow() {
        return super.shutdownNow();
    }
}
