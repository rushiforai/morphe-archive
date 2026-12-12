import app.morphe.extension.shared.patches.toolkit.DownloadAuth;
import app.morphe.extension.shared.patches.toolkit.DownloadLink;
import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.Entry;
import app.morphe.extension.shared.patches.toolkit.MediaResponse;
import app.morphe.extension.shared.patches.toolkit.RemoteDownload;
import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem;
import app.morphe.extension.shared.requests.TrustedGoogleMedia;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class RemoteDownloadTest {
    private static int checks;

    private static void check(boolean ok, String message) {
        checks++;
        if (!ok) throw new AssertionError(message);
    }

    /** A response whose body can drop the connection after some bytes. */
    private static final class Response implements MediaResponse {
        final int code;
        final byte[] body;
        final int dropAfter;
        final Map<String, String> headers = new HashMap<>();

        Response(int code, byte[] body, int dropAfter) {
            this.code = code;
            this.body = body;
            this.dropAfter = dropAfter;
        }

        Response header(String name, String value) {
            headers.put(name, value);
            return this;
        }

        @Override public int getCode() { return code; }
        @Override public long getContentLength() { return code < 300 ? body.length : -1L; }
        @Override public String header(String name) { return headers.get(name); }
        @Override public void disconnect() {}

        @Override
        public InputStream body() {
            return new ByteArrayInputStream(body) {
                private int sent;

                @Override
                public synchronized int read(byte[] b, int off, int len) {
                    if (dropAfter >= 0 && sent >= dropAfter) throw new UncheckedDrop();
                    // Small reads, like a slow network, so a stop can land between them.
                    int n = super.read(b, off, Math.min(3, dropAfter >= 0 ? Math.min(len, dropAfter - sent) : len));
                    if (n > 0) sent += n;
                    return n;
                }
            };
        }
    }

    private static final class UncheckedDrop extends RuntimeException {}

    private static final class Link implements DownloadLink {
        final Deque<Response> responses = new ArrayDeque<>();
        final List<DownloadAuth> auths = new ArrayList<>();
        final List<Long> offsets = new ArrayList<>();
        boolean preAuthDropped;
        String throttledWith;
        boolean stop;
        int stopAfterBytes = -1;
        long received;

        @Override public boolean getStopRequested() { return stop || (stopAfterBytes >= 0 && received >= stopAfterBytes); }
        @Override public boolean getHasToken() { return true; }
        @Override public void dropPreAuth() { preAuthDropped = true; }
        @Override public void throttled(String retryAfter) { throttledWith = retryAfter; }
        @Override public void succeeded() {}
        @Override public void received(int bytes) { received += bytes; }
        @Override public void steady() {}
        @Override public void pause(long millis) {}

        @Override
        public MediaResponse open(String url, long offset, DownloadAuth auth) throws IOException {
            auths.add(auth);
            offsets.add(offset);
            Response next = responses.removeFirst();
            if (next.dropAfter >= 0) {
                // Surface the drop as the IOException HttpURLConnection would throw.
                return new Dropping(next);
            }
            return next;
        }
    }

    /** Turns the body's drop into "Connection reset", which NetworkErrors treats as transient. */
    private static final class Dropping implements MediaResponse {
        final Response inner;

        Dropping(Response inner) { this.inner = inner; }

        @Override public int getCode() { return inner.code; }
        @Override public long getContentLength() { return inner.getContentLength(); }
        @Override public String header(String name) { return inner.header(name); }
        @Override public void disconnect() {}

        @Override
        public InputStream body() {
            InputStream in = inner.body();
            return new InputStream() {
                @Override
                public int read() throws IOException {
                    byte[] one = new byte[1];
                    return read(one, 0, 1) < 0 ? -1 : one[0] & 0xFF;
                }

                @Override
                public int read(byte[] b, int off, int len) throws IOException {
                    try {
                        return in.read(b, off, len);
                    } catch (UncheckedDrop e) {
                        throw new IOException("Connection reset");
                    }
                }
            };
        }
    }

    private static Entry entry(long size, boolean video) {
        MediaItem item = new MediaItem("dk", "mk", video ? "clip.mp4" : "photo.jpg", size, size, 0L,
                "https://lh3.googleusercontent.com/abc=w100-h100", 0L, 0, 0, 0L, false, false, false,
                video ? "video/mp4" : "image/jpeg", 0.0, 0.0, "");
        return new Entry(item, "dk");
    }

    private static byte[] bytes(int n) {
        byte[] b = new byte[n];
        for (int i = 0; i < n; i++) b[i] = (byte) i;
        return b;
    }

    private static byte[] slice(byte[] b, int from) {
        byte[] out = new byte[b.length - from];
        System.arraycopy(b, from, out, 0, out.length);
        return out;
    }

    public static void main(String[] args) throws Exception {
        check(RemoteDownload.downloadUrl("https://h/abc=w100-h100", false).equals("https://h/abc=d")
                        && RemoteDownload.downloadUrl("https://h/abc", true).equals("https://h/abc=dv"),
                "Original-quality URL replaces any size suffix");

        File dir = Files.createTempDirectory("morphe-download-test").toFile();
        byte[] whole = bytes(10);

        File fresh = new File(dir, "fresh.part");
        Link plain = new Link();
        plain.responses.add(new Response(200, whole, -1));
        Entry plainEntry = entry(0L, false);
        check(new RemoteDownload(plain, plainEntry, fresh).run() && Files.readAllBytes(fresh.toPath()).length == 10
                        && Long.valueOf(10L).equals(plainEntry.getExpectedBytes()) && plain.offsets.get(0) == 0L,
                "A plain download fills the stage and learns the size");

        File resumed = new File(dir, "resumed.part");
        Link dropping = new Link();
        dropping.responses.add(new Response(200, whole, 4));
        dropping.responses.add(new Response(206, slice(whole, 4), -1).header("Content-Range", "bytes 4-9/10"));
        check(new RemoteDownload(dropping, entry(0L, false), resumed).run()
                        && java.util.Arrays.equals(Files.readAllBytes(resumed.toPath()), whole)
                        && dropping.offsets.get(1) == 4L,
                "A dropped connection resumes from the bytes already staged: " + dropping.offsets);

        File refreshed = new File(dir, "refreshed.part");
        Link expired = new Link();
        expired.responses.add(new Response(401, new byte[0], -1));
        expired.responses.add(new Response(200, whole, -1));
        check(new RemoteDownload(expired, entry(0L, false), refreshed).run()
                        && expired.auths.equals(List.of(DownloadAuth.USUAL, DownloadAuth.REFRESHED)),
                "An expired token is refreshed once: " + expired.auths);

        File anonymous = new File(dir, "anonymous.part");
        Link rejecting = new Link();
        rejecting.responses.add(new Response(403, new byte[0], -1));
        rejecting.responses.add(new Response(403, new byte[0], -1));
        rejecting.responses.add(new Response(200, whole, -1));
        check(new RemoteDownload(rejecting, entry(0L, false), anonymous).run()
                        && rejecting.auths.equals(List.of(DownloadAuth.USUAL, DownloadAuth.REFRESHED, DownloadAuth.NONE))
                        && rejecting.preAuthDropped,
                "A rejected token falls back to no token and stops sending it up front: " + rejecting.auths);

        Link throttling = new Link();
        throttling.responses.add(new Response(429, new byte[0], -1).header("Retry-After", "30"));
        try {
            new RemoteDownload(throttling, entry(0L, false), new File(dir, "throttled.part")).run();
            check(false, "Throttling must fail the attempt");
        } catch (TrustedGoogleMedia.DownloadException e) {
            check(e.reason == TrustedGoogleMedia.Reason.RATE_LIMITED && "30".equals(throttling.throttledWith),
                    "Throttling reports Retry-After and fails as rate limited");
        }

        File staged = new File(dir, "staged.part");
        Files.write(staged.toPath(), whole);
        Link idle = new Link();
        check(new RemoteDownload(idle, entry(10L, false), staged).run() && idle.auths.isEmpty(),
                "A stage that already holds the whole item makes no request");

        File stopped = new File(dir, "stopped.part");
        Link stopping = new Link();
        stopping.stopAfterBytes = 1;
        stopping.responses.add(new Response(200, whole, -1));
        check(!new RemoteDownload(stopping, entry(0L, false), stopped).run(), "A stop ends the download unfinished");

        File restarted = new File(dir, "restarted.part");
        Files.write(restarted.toPath(), slice(whole, 6));
        Link noRanges = new Link();
        noRanges.responses.add(new Response(200, whole, -1));
        check(new RemoteDownload(noRanges, entry(0L, false), restarted).run()
                        && java.util.Arrays.equals(Files.readAllBytes(restarted.toPath()), whole),
                "A server that ignores the range restarts the file from zero");

        System.out.println("Passed " + checks + " remote download checks.");
    }
}
