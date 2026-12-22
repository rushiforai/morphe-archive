package app.threadripper.extension.youtube;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import android.os.SystemProperties;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

public class StallTest {
    private static final int SIZE = 64 * 1024;
    private final FakeCronet net = new FakeCronet();
    private Session session;
    private FutureTask<Boolean> opening;
    private FakeCronet.Request first;
    private FakeCronet.Request second;

    @Before public void configure() {
        SystemProperties.settings.put("chunk_kib", "64");
        SystemProperties.settings.put("early_retry_ms", "500");
    }

    @After public void close() {
        if (session != null) session.close();
        SystemProperties.settings.clear();
        android.util.Log.lines.clear();
    }

    private void start() throws Exception {
        session = new Session(net, FakeCronet.URL, Collections.emptyMap(), 0, 2 * SIZE, Config.get());
        opening = new FutureTask<>(session::open);
        new Thread(opening).start();
        first = net.next();
        second = net.next();
    }

    private void open() throws Exception {
        start();
        first.respond(200);
        assertTrue(opening.get(2, TimeUnit.SECONDS));
    }

    private FutureTask<byte[]> read(int length) {
        FutureTask<byte[]> task = new FutureTask<>(() -> {
            byte[] result = new byte[length];
            int count = 0;
            while (count < length) {
                int n = session.read(result, count, length - count);
                if (n < 0) break;
                count += n;
            }
            return Arrays.copyOf(result, count);
        });
        new Thread(task).start();
        return task;
    }

    @Test(timeout = 6000)
    public void waitingForFirstHeadersCanRetryButOnlyTheNewFirstResponseCounts() throws Exception {
        start();
        second.respond(200);
        second.finish(new byte[SIZE]);
        FakeCronet.Request retry = net.next();
        assertTrue(first.cancelled);
        assertEquals(0, retry.from);
        assertEquals(4, retry.priority);
        first.respond(200);
        assertFalse(opening.isDone());
        retry.respond(403);
        assertFalse(opening.get(2, TimeUnit.SECONDS));
    }

    @Test(timeout = 7000)
    public void retriesOnlyMissingBytesOnceAndIgnoresALateCancelledRead() throws Exception {
        SystemProperties.settings.put("log", "true");
        open();
        byte[] prefix = {1, 2, 3};
        first.send(prefix);
        assertArrayEquals(prefix, read(3).get(2, TimeUnit.SECONDS));
        byte[] tail = new byte[SIZE];
        Arrays.fill(tail, (byte) 9);
        second.respond(200);
        second.finish(tail);
        FutureTask<byte[]> waiting = read(2 * SIZE - 3);
        FakeCronet.Request retry = net.next();
        assertTrue(first.cancelled);
        assertEquals(3, retry.from);
        assertEquals(SIZE - 1, retry.to);
        assertEquals(4, retry.priority);
        first.send(new byte[]{99, 99});
        first.callback.onSucceeded(first, first.info);
        retry.respond(200);
        assertNull("a second early retry", net.sent.poll(1100, TimeUnit.MILLISECONDS));
        byte[] rest = new byte[SIZE - 3];
        Arrays.fill(rest, (byte) 7);
        retry.finish(rest);
        byte[] expected = Arrays.copyOf(rest, 2 * SIZE - 3);
        System.arraycopy(tail, 0, expected, rest.length, SIZE);
        assertArrayEquals(expected, waiting.get(2, TimeUnit.SECONDS));
        assertEquals(-1, session.read(new byte[1], 0, 1));
        assertTrue(net.sent.isEmpty());
        session.close();
        String summary = android.util.Log.lines.stream().filter(s -> s.startsWith("Closed ")).findFirst().get();
        assertTrue(summary, summary.contains("delivered 131072 B in "));
        assertTrue(summary, summary.contains("outcome=complete"));
        assertTrue(summary, summary.contains("peak=2"));
        assertTrue(summary, summary.contains("early=1"));
        assertTrue(summary, summary.matches(".*earlyWaitMs=[1-9][0-9]+, resumed=1, resumeMs=[1-9][0-9]+.*"));
    }

    @Test(timeout = 6000)
    public void silentNetworkDoesNotTriggerAnEarlyRetry() throws Exception {
        open();
        second.respond(200);
        FutureTask<byte[]> waiting = read(1);
        assertNull(net.sent.poll(1100, TimeUnit.MILLISECONDS));
        first.send(new byte[]{8});
        assertArrayEquals(new byte[]{8}, waiting.get(2, TimeUnit.SECONDS));
    }

    @Test(timeout = 6000)
    public void progressAtTheReadPositionResetsTheWait() throws Exception {
        open();
        second.respond(200);
        second.finish(new byte[SIZE]);
        FutureTask<byte[]> waiting = read(8);
        for (int i = 0; i < 8; i++) {
            assertNull(net.sent.poll(120, TimeUnit.MILLISECONDS));
            first.send(new byte[]{5});
        }
        assertEquals(8, waiting.get(2, TimeUnit.SECONDS).length);
        assertFalse(first.cancelled);
    }

    @Test(timeout = 6000)
    public void noRetryUntilThePlayerActuallyNeedsTheBytes() throws Exception {
        open();
        second.respond(200);
        second.finish(new byte[SIZE]);
        assertNull(net.sent.poll(1100, TimeUnit.MILLISECONDS));
        assertFalse(first.cancelled);
    }

    @Test(timeout = 6000)
    public void zeroDisablesEarlyRetries() throws Exception {
        SystemProperties.settings.put("early_retry_ms", "0");
        open();
        second.respond(200);
        second.finish(new byte[SIZE]);
        FutureTask<byte[]> waiting = read(1);
        assertNull(net.sent.poll(1100, TimeUnit.MILLISECONDS));
        first.send(new byte[]{2});
        assertEquals(1, waiting.get(2, TimeUnit.SECONDS).length);
    }

    @Test(timeout = 6000)
    public void aLaterChunkGetsHighestPriorityOnlyWhenTheReaderReachesIt() throws Exception {
        session = new Session(net, FakeCronet.URL, Collections.emptyMap(), 0, 3 * SIZE, Config.get());
        opening = new FutureTask<>(session::open);
        new Thread(opening).start();
        first = net.next();
        second = net.next();
        FakeCronet.Request third = net.next();
        first.respond(200);
        assertTrue(opening.get(2, TimeUnit.SECONDS));
        first.finish(new byte[SIZE]);
        second.respond(200);
        third.respond(200);
        assertTrue(second.priority < 4);
        assertEquals(SIZE, read(SIZE).get(2, TimeUnit.SECONDS).length);
        FutureTask<byte[]> waiting = read(1);
        // The third chunk is progressing, but has not finished yet.
        for (int i = 0; i < 12 && net.sent.isEmpty(); i++) {
            third.send(new byte[]{1});
            Thread.sleep(100);
        }
        FakeCronet.Request retry = net.next();
        assertEquals(SIZE, retry.from);
        assertEquals(4, retry.priority);
        assertTrue(second.cancelled);
        assertFalse(third.cancelled);
        retry.respond(200);
        retry.send(new byte[]{17});
        assertArrayEquals(new byte[]{17}, waiting.get(2, TimeUnit.SECONDS));
    }

    @Test(timeout = 6000)
    public void earlyRetryConsumesOneOfFourAttempts() throws Exception {
        open();
        second.respond(200);
        second.finish(new byte[SIZE]);
        FutureTask<byte[]> waiting = read(1);
        for (int i = 2; i <= 4; i++) net.next().respond(503);
        ExecutionException error = assertThrows(ExecutionException.class,
                () -> waiting.get(2, TimeUnit.SECONDS));
        assertTrue(error.getCause() instanceof IOException);
        assertTrue(net.sent.isEmpty());
    }
}
