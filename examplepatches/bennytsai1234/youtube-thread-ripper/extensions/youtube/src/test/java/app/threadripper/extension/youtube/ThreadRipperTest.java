package app.threadripper.extension.youtube;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import android.net.Uri;
import android.os.SystemProperties;

import org.chromium.net.CronetException;
import org.junit.After;
import org.junit.Test;

import java.io.InterruptedIOException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

public class ThreadRipperTest {
    private static final int MIB = 1 << 20;
    private final Source video = new Source();
    private final Source audio = new Source();

    // Same fields and DataSpec string format as the app's data source.
    static final class Source {
        final FakeCronet engine = new FakeCronet();
    }

    static final class Spec {
        final Uri uri;
        final long start;
        final long length;

        Spec(String url, long start, long length) {
            this.uri = Uri.parse(url);
            this.start = start;
            this.length = length;
        }

        @Override public String toString() {
            return "DataSpec[GET " + uri + ", " + start + ", " + length + ", null, 0]";
        }
    }

    @After public void close() {
        ThreadRipper.close(video);
        ThreadRipper.close(audio);
        SystemProperties.settings.clear();
        android.util.Log.lines.clear();
    }

    private static FutureTask<Long> open(Source source, long start) {
        FutureTask<Long> opening = new FutureTask<>(() ->
                ThreadRipper.open(source, new Spec(FakeCronet.URL, start, MIB)));
        new Thread(opening).start();
        return opening;
    }

    private static void assertInterrupted(FutureTask<?> operation) {
        ExecutionException error = assertThrows(ExecutionException.class,
                () -> operation.get(2, TimeUnit.SECONDS));
        assertTrue(error.getCause().toString(), error.getCause() instanceof InterruptedIOException);
    }

    @Test(timeout = 5000)
    public void closingDuringOpenStopsTheRequestWithoutFallingBack() throws Exception {
        FutureTask<Long> opening = open(video, 0);
        FakeCronet.Request first = video.engine.next();
        ThreadRipper.close(video);
        assertInterrupted(opening);
        assertTrue(first.cancelled);
        first.respond(200);
        assertNull(first.buffer);
        assertTrue(video.engine.sent.isEmpty());
        assertEquals(ThreadRipper.NOT_HANDLED, ThreadRipper.read(video, new byte[1], 0, 1));
    }

    @Test(timeout = 7000)
    public void latestSeekOwnsTheSourceEvenWhenOldResponsesArriveLast() throws Exception {
        FutureTask<Long> one = open(video, 0);
        FakeCronet.Request old = video.engine.next();
        FutureTask<Long> two = open(video, 5L * MIB);
        FakeCronet.Request middle = video.engine.next();
        FutureTask<Long> three = open(video, 3L * MIB);
        FakeCronet.Request last = video.engine.next();
        assertEquals(3L * MIB, last.from);
        assertEquals(4, last.priority);
        last.respond(200);
        assertEquals(MIB, three.get(2, TimeUnit.SECONDS).longValue());
        middle.respond(403);
        old.respond(200);
        assertInterrupted(one);
        assertInterrupted(two);
        assertTrue(old.cancelled && middle.cancelled);
        assertNull(old.buffer);
        last.send(new byte[]{42});
        byte[] data = new byte[1];
        assertEquals(1, ThreadRipper.read(video, data, 0, 1));
        assertEquals(42, data[0]);
        ThreadRipper.close(video);
        assertTrue(last.cancelled);
    }

    @Test(timeout = 6000)
    public void replacingVideoDoesNotCancelAnotherSource() throws Exception {
        FutureTask<Long> old = open(video, 0);
        FakeCronet.Request first = video.engine.next();
        first.respond(200);
        old.get(2, TimeUnit.SECONDS);
        FutureTask<Long> sound = open(audio, 0);
        FakeCronet.Request other = audio.engine.next();
        FutureTask<Long> replacement = open(video, MIB);
        FakeCronet.Request next = video.engine.next();
        assertTrue(first.cancelled);
        other.respond(200);
        next.respond(200);
        assertEquals(MIB, sound.get(2, TimeUnit.SECONDS).longValue());
        assertEquals(MIB, replacement.get(2, TimeUnit.SECONDS).longValue());
        other.send(new byte[]{19});
        byte[] data = new byte[1];
        assertEquals(1, ThreadRipper.read(audio, data, 0, 1));
        assertEquals(19, data[0]);
    }

    @Test(timeout = 5000)
    public void interruptingOpenCancelsEveryChunk() throws Exception {
        FutureTask<Long> opening = new FutureTask<>(() ->
                ThreadRipper.open(video, new Spec(FakeCronet.URL, 0, 2 * MIB)));
        Thread loader = new Thread(opening);
        loader.start();
        FakeCronet.Request first = video.engine.next();
        FakeCronet.Request second = video.engine.next();
        loader.interrupt();
        assertInterrupted(opening);
        assertTrue(first.cancelled && second.cancelled);
        assertEquals(ThreadRipper.NOT_HANDLED, ThreadRipper.read(video, new byte[1], 0, 1));
    }

    @Test(timeout = 5000)
    public void interruptingAReadStopsAllDownloads() throws Exception {
        FutureTask<Long> opening = open(video, 0);
        FakeCronet.Request first = video.engine.next();
        first.respond(200);
        opening.get(2, TimeUnit.SECONDS);
        FutureTask<Integer> read = new FutureTask<>(() -> ThreadRipper.read(video, new byte[1], 0, 1));
        Thread thread = new Thread(read);
        thread.start();
        thread.interrupt();
        assertInterrupted(read);
        assertTrue(first.cancelled);
        first.send(new byte[]{1});
        assertTrue(video.engine.sent.isEmpty());
    }

    @Test(timeout = 5000)
    public void nativePlaybackAndBufferGrowthDoNotCountAsDelivery() throws Exception {
        SystemProperties.settings.put("log", "true");
        Spec nativeSpec = new Spec(FakeCronet.URL + "&sabr=1&sig=private", 0, MIB);
        assertEquals(ThreadRipper.NOT_HANDLED, ThreadRipper.open(video, nativeSpec));
        Preload.shouldContinueLoading(false, 1000, 2000, 100_000_000L, 1);
        assertTrue(android.util.Log.lines.stream().noneMatch(s -> s.startsWith("Closed ")));
        FutureTask<Long> opening = open(video, 0);
        FakeCronet.Request request = video.engine.next();
        request.respond(200);
        opening.get(2, TimeUnit.SECONDS);
        request.send(new byte[]{1, 2, 3});
        ThreadRipper.close(video);
        ThreadRipper.close(video);
        assertEquals(1, android.util.Log.lines.stream().filter(s -> s.startsWith("Closed ")).count());
        String summary = android.util.Log.lines.stream().filter(s -> s.startsWith("Closed ")).findFirst().get();
        assertTrue(summary, summary.contains("outcome=cancelled"));
        assertTrue(summary, summary.contains("no delivery (0 B)"));
        assertTrue(summary, !summary.contains("Mbps"));
        assertTrue(android.util.Log.lines.stream().noneMatch(s ->
                s.contains("delivered ") || s.contains("private") || s.contains("https://")));
    }

    @Test(timeout = 5000)
    public void aCronetFailureDoesNotLogASignedUrl() throws Exception {
        SystemProperties.settings.put("log", "true");
        FutureTask<Long> opening = open(video, 0);
        FakeCronet.Request request = video.engine.next();
        request.respond(200);
        opening.get(2, TimeUnit.SECONDS);
        CronetException error = new CronetException(FakeCronet.URL + "&sig=private", null) { };
        request.callback.onFailed(request, request.info, error);
        ThreadRipper.close(video);
        assertTrue(android.util.Log.lines.stream().anyMatch(s -> s.startsWith("Retry chunk")));
        assertTrue(android.util.Log.lines.stream().noneMatch(s -> s.contains("private") || s.contains("https://")));
    }

    @Test(timeout = 5000)
    public void noDetailedLogByDefault() throws Exception {
        FutureTask<Long> opening = open(video, 0);
        video.engine.next().respond(200);
        opening.get(2, TimeUnit.SECONDS);
        ThreadRipper.close(video);
        assertTrue(android.util.Log.lines.stream().noneMatch(s -> s.startsWith("Closed ") || s.startsWith("Open ")));
    }

    @Test(timeout = 5000)
    public void disabledAndIneligibleRequestsStayNative() throws Exception {
        for (Spec spec : new Spec[]{
                new Spec(FakeCronet.URL + "&sabr=1", 0, MIB),
                new Spec(FakeCronet.URL + "&live=1", 0, MIB),
                new Spec(FakeCronet.URL, 0, MIB - 1),
                new Spec(FakeCronet.URL, 0, -1)}) {
            assertEquals(ThreadRipper.NOT_HANDLED, ThreadRipper.open(video, spec));
        }
        SystemProperties.settings.put("enabled", "false");
        assertEquals(ThreadRipper.NOT_HANDLED, ThreadRipper.open(video, new Spec(FakeCronet.URL, 0, MIB)));
        assertTrue(video.engine.sent.isEmpty());
    }

    @Test(timeout = 5000)
    public void aRejectedFirstChunkReturnsTheWholeRangeToTheApp() throws Exception {
        FutureTask<Long> opening = new FutureTask<>(() ->
                ThreadRipper.open(video, new Spec(FakeCronet.URL, 0, 2 * MIB)));
        new Thread(opening).start();
        FakeCronet.Request first = video.engine.next();
        video.engine.next().respond(200);
        first.respond(403);
        assertEquals(ThreadRipper.NOT_HANDLED, opening.get(2, TimeUnit.SECONDS).longValue());
        assertEquals(ThreadRipper.NOT_HANDLED, ThreadRipper.read(video, new byte[1], 0, 1));
    }
}
