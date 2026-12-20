package dev.jason.gboardpatches.extension.lanftp.android;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.junit.*;
import static org.junit.Assert.*;
public final class LanFtpLifecycleExecutorTest {
    @Test public void saturationRejectsThirdApplyAndShutdownReplacesQueuedApply() throws Exception {
        LanFtpLifecycleExecutor executor = new LanFtpLifecycleExecutor(runnable -> {
            Thread thread = new Thread(runnable, "LanFtpLifecycleTest"); thread.setDaemon(true); return thread;
        });
        CountDownLatch running = new CountDownLatch(1); CountDownLatch release = new CountDownLatch(1);
        CountDownLatch queuedApplyRan = new CountDownLatch(1); CountDownLatch shutdownRan = new CountDownLatch(1);
        try {
            assertTrue(executor.submit(() -> {
                running.countDown(); await(release);
            }));
            assertTrue(running.await(1, TimeUnit.SECONDS)); assertTrue(executor.submit(queuedApplyRan::countDown));
            assertFalse(executor.submit(() -> { }));
            executor.replaceQueueWithShutdown(shutdownRan::countDown); release.countDown(); assertTrue(shutdownRan.await(1, TimeUnit.SECONDS));
            assertEquals(1L, queuedApplyRan.getCount());
        } finally { release.countDown(); executor.shutdown(); }
    }
    @Test public void shutdownStillRunsAfterExecutorHasRejectedWork() throws Exception {
        LanFtpLifecycleExecutor executor = new LanFtpLifecycleExecutor(Thread::new); executor.shutdown(); CountDownLatch cleanup = new CountDownLatch(1);
        executor.replaceQueueWithShutdown(cleanup::countDown); assertTrue(cleanup.await(1, TimeUnit.SECONDS));
    }
    @Test public void latestApplyReplacesQueuedWorkDuringRapidToggle() throws Exception {
        LanFtpLifecycleExecutor executor = new LanFtpLifecycleExecutor(Thread::new); CountDownLatch running = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1); CountDownLatch staleApply = new CountDownLatch(1);
        CountDownLatch latestApply = new CountDownLatch(1);
        try {
            assertTrue(executor.submit(() -> {
                running.countDown(); await(release);
            }));
            assertTrue(running.await(1, TimeUnit.SECONDS)); assertTrue(executor.submit(staleApply::countDown));
            assertTrue(executor.replaceQueuedTask(latestApply::countDown)); release.countDown(); assertTrue(latestApply.await(1, TimeUnit.SECONDS));
            assertEquals(1L, staleApply.getCount());
        } finally { release.countDown(); executor.shutdown(); }
    }
    private static void await(CountDownLatch latch) {
        try { latch.await(); } catch (InterruptedException interrupted) { Thread.currentThread().interrupt(); }
    }
}
