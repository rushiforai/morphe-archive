package dev.jason.gboardpatches.extension.lanftp.runtime;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Two-lane transfer executor whose active data socket can be cancelled by ABOR. */
final class LanFtpTransferCoordinator implements AutoCloseable {
    private static final Logger LOG = Logger.getLogger(LanFtpTransferCoordinator.class.getName());
    private static final long PROGRESS_PUBLISH_NANOS = 500_000_000L;
    private final Map<UUID, ActiveTransfer> active = new ConcurrentHashMap<>();
    private final LanFtpActivityObserver observer;
    private final ThreadPoolExecutor executor;
    private volatile boolean closed;

    @FunctionalInterface
    interface TransferTask {
        TransferReply run() throws Throwable;
    }

    static final class TransferReply {
        final int code;
        final String message;

        TransferReply(int code, String message) {
            this.code = code;
            this.message = message;
        }
    }

    LanFtpTransferCoordinator(LanFtpActivityObserver observer, int maxTransfers) {
        this.observer = observer == null ? LanFtpActivityObserver.NONE : observer;
        int lanes = Math.max(1, maxTransfers);
        executor = new ThreadPoolExecutor(
                lanes,
                lanes,
                0L,
                TimeUnit.MILLISECONDS,
                new SynchronousQueue<>(),
                runnable -> {
                    Thread thread = new Thread(runnable, "LanFtpTransfer");
                    thread.setDaemon(true);
                    return thread;
                },
                new ThreadPoolExecutor.AbortPolicy());
    }

    boolean submit(LanFtpSession session, String command, String path, String direction,
            long totalBytes, TransferTask transfer) {
        ActiveTransfer state = new ActiveTransfer(session);
        if (active.putIfAbsent(session.getSessionId(), state) != null) {
            return false;
        }
        markTransfer(session, command, path, direction, totalBytes);
        notifyTransferCount();
        try {
            executor.execute(() -> {
                TransferReply reply = null;
                try {
                    reply = transfer.run();
                } catch (Throwable throwable) {
                    LOG.log(Level.WARNING,
                            "Contained unexpected LAN FTP transfer task failure", throwable);
                    reply = new TransferReply(451, "Transfer task failed safely.");
                } finally {
                    try {
                        LanFtpDataCommandSupport.finish(session);
                    } finally {
                        try {
                            markIdle(session);
                        } finally {
                            active.remove(session.getSessionId(), state);
                            notifyTransferCount();
                            notifySessionActivity();
                            if (reply != null) {
                                try {
                                    LanFtpDataCommandSupport.reply(
                                            session, reply.code, reply.message);
                                } catch (Throwable replyFailure) {
                                    LOG.log(Level.FINE,
                                            "Could not publish transfer reply", replyFailure);
                                }
                            }
                            state.completed.countDown();
                        }
                    }
                }
            });
            return true;
        } catch (RejectedExecutionException rejected) {
            try {
                markIdle(session);
            } finally {
                active.remove(session.getSessionId(), state);
                state.completed.countDown();
                notifyTransferCount();
            }
            return false;
        }
    }

    boolean hasActiveTransfer(UUID sessionId) {
        return sessionId != null && active.containsKey(sessionId);
    }

    boolean cancelAndAwait(LanFtpSession session, long timeoutMillis) {
        return cancelAndAwait(session.getSessionId(), timeoutMillis);
    }

    boolean cancelAndAwait(UUID sessionId, long timeoutMillis) {
        ActiveTransfer state = active.get(sessionId);
        if (state == null) {
            return true;
        }
        state.cancelRequested = true;
        state.cancelSignal.countDown();
        closeDataConnection(state.session);
        try {
            return state.completed.await(
                    Math.max(1L, timeoutMillis), TimeUnit.MILLISECONDS);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    boolean isCancellationRequested(LanFtpSession session) {
        ActiveTransfer state = active.get(session.getSessionId());
        return state != null && state.cancelRequested;
    }

    boolean awaitCancellationRequest(LanFtpSession session, long timeoutMillis) {
        ActiveTransfer state = active.get(session.getSessionId());
        if (state == null || state.cancelRequested) {
            return state != null && state.cancelRequested;
        }
        try {
            state.cancelSignal.await(Math.max(1L, timeoutMillis), TimeUnit.MILLISECONDS);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
        return state.cancelRequested;
    }

    @Override
    public void close() {
        quiesce();
        try {
            executor.awaitTermination(5L, TimeUnit.SECONDS);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
        notifyTransferCount();
    }

    void quiesce() {
        closed = true;
        for (ActiveTransfer state : active.values()) {
            state.cancelRequested = true;
            state.cancelSignal.countDown();
            closeDataConnection(state.session);
        }
        executor.shutdownNow();
    }

    private void markTransfer(LanFtpSession session, String command, String path,
            String direction, long totalBytes) {
        try {
            session.beginTransferState(
                    command, path, direction, totalBytes, new ProgressPublisher(session));
        } catch (Throwable throwable) {
            LOG.log(Level.FINE, "Could not publish initial FTP transfer state", throwable);
        }
    }

    private static void markIdle(LanFtpSession session) {
        try {
            session.markIdleState();
        } catch (Throwable throwable) {
            LOG.log(Level.FINE, "Could not publish idle FTP transfer state", throwable);
        }
    }

    private void notifyTransferCount() {
        if (closed) {
            return;
        }
        try {
            observer.onTransferCountChanged(active.size());
        } catch (Throwable ignored) {
            // Management observers cannot break a data task.
        }
    }

    private void notifySessionActivity() {
        if (closed) {
            return;
        }
        try {
            observer.onSessionActivityChanged();
        } catch (Throwable ignored) {
            // Management observers cannot break a data task.
        }
    }

    private static void closeDataConnection(LanFtpSession session) {
        try {
            session.closeDataConnection();
        } catch (Throwable ignored) {
            // The transfer worker also closes its descriptor and stream in finally paths.
        }
    }

    static boolean shouldPublishProgress(long lastProgressNanos, long nowNanos) {
        return nowNanos - lastProgressNanos >= PROGRESS_PUBLISH_NANOS;
    }

    private static final class ActiveTransfer {
        private final LanFtpSession session;
        private final CountDownLatch cancelSignal = new CountDownLatch(1);
        private final CountDownLatch completed = new CountDownLatch(1);
        private volatile boolean cancelRequested;

        private ActiveTransfer(LanFtpSession session) {
            this.session = session;
        }
    }

    private final class ProgressPublisher implements java.util.function.LongConsumer {
        private final LanFtpSession session;
        private final long startedNanos = System.nanoTime();
        private final LanFtpTransferSpeedSampler speedSampler =
                new LanFtpTransferSpeedSampler(startedNanos);
        private long lastProgressNanos = startedNanos;

        private ProgressPublisher(LanFtpSession session) {
            this.session = session;
        }

        @Override
        public void accept(long bytes) {
            try {
                long now = System.nanoTime();
                if (!shouldPublishProgress(lastProgressNanos, now)) {
                    return;
                }
                long bytesPerSecond = speedSampler.sample(bytes, now);
                if (bytesPerSecond != LanFtpTransferSpeedSampler.NO_SAMPLE) {
                    session.publishSpeed(bytesPerSecond, now);
                }
                lastProgressNanos = now;
                notifySessionActivity();
            } catch (Throwable throwable) {
                LOG.log(Level.FINE, "Could not publish FTP transfer speed", throwable);
            }
        }
    }
}
