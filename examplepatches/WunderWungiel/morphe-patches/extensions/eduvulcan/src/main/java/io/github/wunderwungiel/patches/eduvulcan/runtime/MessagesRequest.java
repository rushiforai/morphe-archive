package io.github.wunderwungiel.patches.eduvulcan.runtime;

import androidx.annotation.Nullable;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.chromium.net.UploadDataProvider;
import org.chromium.net.UploadDataSink;
import org.chromium.net.UrlRequest;
import org.chromium.net.UrlResponseInfo;

/** One locally answered request that follows Cronet's callback order and finishes exactly once. */
final class MessagesRequest extends UrlRequest {
    private static final int MAX_UPLOAD = 4 * 1024 * 1024;
    private static final ThreadFactory THREADS = task -> {
        Thread thread = new Thread(task, "eduvulcan-messages");
        thread.setDaemon(true);
        return thread;
    };
    private static final ExecutorService WORKERS = Executors.newCachedThreadPool(THREADS);
    private static final ScheduledExecutorService TIMER = Executors.newSingleThreadScheduledExecutor(THREADS);

    private enum State { NEW, WORKING, RESPONDED, AWAITING_READ, READING, DONE }

    private interface Step { void run() throws Exception; }

    private final String url;
    private final String method;
    private final UploadDataProvider upload;
    private final Callback callback;
    private final Executor executor;
    private final MessagesBackend backend;
    private final long timeoutMs;
    private State state = State.NEW;
    private byte[] answer;
    private int offset;
    private Info info;

    MessagesRequest(String url, String method, UploadDataProvider upload, Callback callback, Executor executor,
        MessagesBackend backend, long timeoutMs) {
        this.url = url;
        this.method = method;
        this.upload = upload;
        this.callback = callback;
        this.executor = executor;
        this.backend = backend;
        this.timeoutMs = timeoutMs;
    }

    @Override public void start() {
        advance(State.NEW, State.WORKING);
        long started = System.currentTimeMillis();
        TIMER.schedule(() -> respond(MessagesProtocol.failure()), timeoutMs, TimeUnit.MILLISECONDS);
        WORKERS.execute(() -> respond(work(started)));
    }

    private String work(long started) {
        MessagesProtocol.Operation operation = null;
        try {
            byte[] sent = readUpload();
            operation = MessagesProtocol.operation(method, url);
            if (operation == null) return MessagesProtocol.failure();
            JsonElement body = sent == null ? null : JsonParser.parseString(new String(sent, StandardCharsets.UTF_8));
            return MessagesProtocol.success(backend.handle(new MessagesBackend.Call(operation, MessagesProtocol.query(url), body, started)));
        } catch (Throwable ex) {
            ErrorLog.log((operation == null ? "Request" : operation) + " failed", ex);
            // Details can contain account data, so the app only receives a fixed message.
            return MessagesProtocol.failure();
        }
    }

    /** The first answer wins: the backend's or the timeout's. */
    private void respond(String text) {
        synchronized (this) {
            if (state != State.WORKING) return;
            state = State.RESPONDED;
            answer = text.getBytes(StandardCharsets.UTF_8);
            info = new Info(url, answer.length);
        }
        post(State.RESPONDED, State.AWAITING_READ, () -> callback.onResponseStarted(this, info));
    }

    @Override public void read(ByteBuffer buffer) {
        if (!buffer.hasRemaining() || !buffer.isDirect()) throw new IllegalArgumentException("Unusable buffer");
        advance(State.AWAITING_READ, State.READING);
        if (offset == answer.length) {
            post(State.READING, State.DONE, () -> callback.onSucceeded(this, info));
            return;
        }
        post(State.READING, State.AWAITING_READ, () -> {
            int count = Math.min(buffer.remaining(), answer.length - offset);
            buffer.put(answer, offset, count);
            offset += count;
            callback.onReadCompleted(this, info, buffer);
        });
    }

    @Override public void cancel() {
        synchronized (this) {
            if (state == State.NEW || state == State.DONE) return;
            state = State.DONE;
        }
        execute(() -> callback.onCanceled(this, info));
    }

    @Override public void followRedirect() { throw new IllegalStateException("No redirect"); }

    @Override public synchronized boolean isDone() { return state == State.DONE; }

    @Override public void getStatus(StatusListener listener) {
        execute(() -> listener.onStatus(Status.INVALID));
    }

    private synchronized void advance(State from, State to) {
        if (state != from) throw new IllegalStateException("Unexpected request state");
        state = to;
    }

    /** Runs the step only if the request was not canceled in the meantime. */
    private void post(State from, State to, Step step) {
        execute(() -> {
            synchronized (this) {
                if (state != from) return;
                state = to;
            }
            step.run();
        });
    }

    private void execute(Step step) {
        try {
            executor.execute(() -> {
                try {
                    step.run();
                } catch (Throwable ex) {
                    ErrorLog.log("Cannot deliver an answer", ex);
                    finish();
                }
            });
        } catch (RejectedExecutionException ex) {
            // The Flutter engine that asked is gone.
            finish();
        }
    }

    private synchronized void finish() { state = State.DONE; }

    @Nullable
    private byte[] readUpload() throws Exception {
        if (upload == null) return null;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try {
            long length = upload.getLength();
            ByteBuffer buffer = ByteBuffer.allocateDirect(16384);
            boolean last = length == 0;
            while (!last) {
                Sink sink = new Sink();
                buffer.clear();
                upload.read(sink, buffer);
                last = sink.await(timeoutMs);
                buffer.flip();
                byte[] chunk = new byte[buffer.remaining()];
                buffer.get(chunk);
                output.write(chunk);
                if (output.size() > MAX_UPLOAD) throw new IOException("Upload too large");
                last |= length > 0 && output.size() >= length;
            }
            return output.toByteArray();
        } finally {
            upload.close();
        }
    }

    private static final class Sink extends UploadDataSink {
        private final CountDownLatch done = new CountDownLatch(1);
        private final AtomicReference<Exception> error = new AtomicReference<>();
        private volatile boolean last;

        boolean await(long timeoutMs) throws Exception {
            if (!done.await(timeoutMs, TimeUnit.MILLISECONDS)) throw new IOException("Upload timed out");
            if (error.get() != null) throw error.get();
            return last;
        }

        @Override public void onReadSucceeded(boolean finalChunk) {
            last = finalChunk;
            done.countDown();
        }

        @Override public void onReadError(Exception ex) {
            error.set(ex);
            done.countDown();
        }

        @Override public void onRewindSucceeded() { }
        @Override public void onRewindError(Exception ex) { }
    }

    private static final class Info extends UrlResponseInfo {
        private final String url;
        private final Map<String, List<String>> headers = new LinkedHashMap<>();

        Info(String url, int length) {
            this.url = url;
            headers.put("content-type", Collections.singletonList("application/json; charset=utf-8"));
            headers.put("content-length", Collections.singletonList(Integer.toString(length)));
        }

        @Override public String getUrl() { return url; }
        @Override public List<String> getUrlChain() { return Collections.singletonList(url); }
        @Override public int getHttpStatusCode() { return 200; }
        @Override public String getHttpStatusText() { return "OK"; }
        @Override public Map<String, List<String>> getAllHeaders() { return Collections.unmodifiableMap(headers); }

        @Override public List<Map.Entry<String, String>> getAllHeadersAsList() {
            List<Map.Entry<String, String>> list = new ArrayList<>();
            for (Map.Entry<String, List<String>> header : headers.entrySet()) {
                list.add(new AbstractMap.SimpleImmutableEntry<>(header.getKey(), header.getValue().get(0)));
            }
            return Collections.unmodifiableList(list);
        }

        @Override public boolean wasCached() { return false; }
        @Override public String getNegotiatedProtocol() { return "http/1.1"; }
        @Override public String getProxyServer() { return ""; }
        @Override public long getReceivedByteCount() { return 0; }
    }
}
