package app.threadripper.extension.youtube;

import static org.junit.Assert.assertNotNull;

import org.chromium.net.CronetEngine;
import org.chromium.net.UrlRequest;
import org.chromium.net.UrlResponseInfo;

import java.nio.ByteBuffer;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/** Tests drive the callbacks in wire order, including callbacks queued before cancellation. */
final class FakeCronet extends CronetEngine {
    static final String URL = "https://test.googlevideo.com/videoplayback?itag=313";
    final BlockingQueue<Request> sent = new LinkedBlockingQueue<>();

    Request next() throws InterruptedException {
        Request request = sent.poll(2, TimeUnit.SECONDS);
        assertNotNull("expected a Cronet request", request);
        return request;
    }

    @Override
    public UrlRequest.Builder newUrlRequestBuilder(String url, UrlRequest.Callback callback, Executor executor) {
        return new UrlRequest.Builder() {
            int priority;

            @Override public UrlRequest.Builder addHeader(String name, String value) { return this; }
            @Override public UrlRequest.Builder allowDirectExecutor() { return this; }
            @Override public UrlRequest.Builder setHttpMethod(String method) { return this; }
            @Override public UrlRequest.Builder setPriority(int value) { priority = value; return this; }
            @Override public UrlRequest build() { return new Request(url, callback, priority); }
        };
    }

    final class Request extends UrlRequest {
        final Callback callback;
        final long from;
        final long to;
        final int priority;
        volatile boolean cancelled;
        ByteBuffer buffer;
        UrlResponseInfo info;

        Request(String url, Callback callback, int priority) {
            String[] range = url.substring(url.lastIndexOf("&range=") + 7).split("-");
            from = Long.parseLong(range[0]);
            to = Long.parseLong(range[1]);
            this.callback = callback;
            this.priority = priority;
        }

        @Override public void start() { sent.add(this); }
        @Override public void cancel() { cancelled = true; }
        @Override public void followRedirect() { }
        @Override public void read(ByteBuffer buffer) { this.buffer = buffer; }

        void respond(int status) throws Exception {
            info = new UrlResponseInfo() {
                @Override public int getHttpStatusCode() { return status; }
                @Override public String getNegotiatedProtocol() { return "h3"; }
                @Override public Map<String, List<String>> getAllHeaders() {
                    return Collections.singletonMap("Content-Length",
                            Collections.singletonList(Long.toString(to - from + 1)));
                }
            };
            callback.onResponseStarted(this, info);
        }

        void send(byte[] data) throws Exception {
            buffer.put(data);
            callback.onReadCompleted(this, info, buffer);
        }

        void finish(byte[] data) throws Exception {
            send(data);
            callback.onSucceeded(this, info);
        }
    }
}
