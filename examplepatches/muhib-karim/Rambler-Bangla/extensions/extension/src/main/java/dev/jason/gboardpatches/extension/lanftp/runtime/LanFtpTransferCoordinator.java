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

final class LanFtpTransferCoordinator implements AutoCloseable {
    private static final Logger LOG = Logger.getLogger(LanFtpTransferCoordinator.class.getName());
    private static final long PROGRESS_PUBLISH_NANOS = 500_000_000L;
    private final Map<UUID, ActiveTransfer> active = new ConcurrentHashMap<>();
    private final LanFtpActivityObserver observer;
    private final ThreadPoolExecutor executor;
    private volatile boolean closed;

    @FunctionalInterface interface TransferTask { TransferReply run() throws Throwable; }

    static final class TransferReply {
        final int code; final String message;
        TransferReply(int code, String message) { this.code = code; this.message = message; }
    }

    LanFtpTransferCoordinator(LanFtpActivityObserver observer, int maxTransfers) {
        this.observer = observer == null ? LanFtpActivityObserver.NONE : observer;
        int lanes = Math.max(1, maxTransfers);
        executor = new ThreadPoolExecutor(lanes, lanes, 0L, TimeUnit.MILLISECONDS, new SynchronousQueue<>(),
                r -> { Thread t = new Thread(r, "LanFtpTransfer"); t.setDaemon(true); return t; }, new ThreadPoolExecutor.AbortPolicy());
    }

    boolean submit(LanFtpSession s, String cmd, String path, String dir, long totalBytes, TransferTask task) {
        ActiveTransfer state = new ActiveTransfer(s);
        if (active.putIfAbsent(s.getSessionId(), state) != null) return false;
        try { s.beginTransferState(cmd, path, dir, totalBytes, new ProgressPublisher(s)); } catch (Throwable ignored) {}
        notifyCount();
        try {
            executor.execute(() -> {
                TransferReply reply = null;
                try { reply = task.run(); }
                catch (Throwable t) { LOG.log(Level.WARNING, "Contained LAN FTP transfer failure", t); reply = new TransferReply(451, "Transfer task failed safely."); }
                finally {
                    try { LanFtpDataCommandSupport.finish(s); }
                    finally {
                        try { s.markIdleState(); } catch (Throwable ignored) {}
                        finally {
                            active.remove(s.getSessionId(), state); notifyCount(); notifyActivity();
                            if (reply != null) try { LanFtpDataCommandSupport.reply(s, reply.code, reply.message); } catch (Throwable ignored) {}
                            state.completed.countDown();
                        }
                    }
                }
            });
            return true;
        } catch (RejectedExecutionException rejected) {
            try { s.markIdleState(); } catch (Throwable ignored) {}
            finally { active.remove(s.getSessionId(), state); state.completed.countDown(); notifyCount(); }
            return false;
        }
    }

    boolean hasActiveTransfer(UUID id) { return id != null && active.containsKey(id); }
    boolean cancelAndAwait(LanFtpSession s, long ms) { return cancelAndAwait(s.getSessionId(), ms); }

    boolean cancelAndAwait(UUID id, long ms) {
        ActiveTransfer st = active.get(id);
        if (st == null) return true;
        st.cancelRequested = true; st.cancelSignal.countDown();
        try { st.session.closeDataConnection(); } catch (Throwable ignored) {}
        try { return st.completed.await(Math.max(1L, ms), TimeUnit.MILLISECONDS); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); return false; }
    }

    boolean isCancellationRequested(LanFtpSession s) { ActiveTransfer st = active.get(s.getSessionId()); return st != null && st.cancelRequested; }

    boolean awaitCancellationRequest(LanFtpSession s, long ms) {
        ActiveTransfer st = active.get(s.getSessionId());
        if (st == null || st.cancelRequested) return st != null && st.cancelRequested;
        try { st.cancelSignal.await(Math.max(1L, ms), TimeUnit.MILLISECONDS); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        return st.cancelRequested;
    }

    @Override public void close() {
        quiesce();
        try { executor.awaitTermination(5L, TimeUnit.SECONDS); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        notifyCount();
    }

    void quiesce() {
        closed = true;
        for (ActiveTransfer st : active.values()) {
            st.cancelRequested = true; st.cancelSignal.countDown();
            try { st.session.closeDataConnection(); } catch (Throwable ignored) {}
        }
        executor.shutdownNow();
    }

    private void notifyCount() { if (!closed) try { observer.onTransferCountChanged(active.size()); } catch (Throwable ignored) {} }
    private void notifyActivity() { if (!closed) try { observer.onSessionActivityChanged(); } catch (Throwable ignored) {} }
    static boolean shouldPublishProgress(long last, long now) { return now - last >= PROGRESS_PUBLISH_NANOS; }

    private static final class ActiveTransfer {
        final LanFtpSession session;
        final CountDownLatch cancelSignal = new CountDownLatch(1), completed = new CountDownLatch(1);
        volatile boolean cancelRequested;
        ActiveTransfer(LanFtpSession s) { session = s; }
    }

    private final class ProgressPublisher implements java.util.function.LongConsumer {
        final LanFtpSession session;
        final LanFtpTransferSpeedSampler sampler = new LanFtpTransferSpeedSampler(System.nanoTime());
        long lastProgressNanos = System.nanoTime();
        ProgressPublisher(LanFtpSession s) { session = s; }

        @Override public void accept(long bytes) {
            try {
                long now = System.nanoTime(); if (!shouldPublishProgress(lastProgressNanos, now)) return;
                long bps = sampler.sample(bytes, now); if (bps != LanFtpTransferSpeedSampler.NO_SAMPLE) session.publishSpeed(bps, now);
                lastProgressNanos = now; notifyActivity();
            } catch (Throwable ignored) {}
        }
    }
}
