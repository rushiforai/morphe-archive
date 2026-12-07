package app.aapam.extension.cred;

import android.util.Log;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.chromium.net.UrlRequest;
import org.chromium.net.UrlResponseInfo;

/**
 * Buffers and filters JSON responses delivered through Flutter's {@code cronet_http}
 * {@code UrlRequestCallbackProxy} before replaying them back to Dart.
 */
public final class CredProtectCronetHelper {
    private static final String TAG = "CRED_CP_FILTER";
    private static final int MAX_BUFFER_BYTES = 8 * 1024 * 1024;
    private static final ConcurrentHashMap<UrlRequest, BufferState> STATES = new ConcurrentHashMap<>();
    private static final ExecutorService REPLAY_EXECUTOR = Executors.newCachedThreadPool();

    private static volatile Method onReadCompletedMethod;
    private static volatile Method onSucceededMethod;

    private CredProtectCronetHelper() {
    }

    public static void onResponseStarted(UrlRequest request, UrlResponseInfo info, Object callback) {
        if (request == null || info == null || callback == null) {
            return;
        }
        int code = info.getHttpStatusCode();
        if (code < 200 || code >= 300) {
            return;
        }
        if (!isJsonResponse(info)) {
            return;
        }
        STATES.put(request, new BufferState(callback, info));
    }

    public static boolean onReadCompleted(UrlRequest request, UrlResponseInfo info, ByteBuffer byteBuffer) {
        if (request == null || byteBuffer == null) {
            return false;
        }
        BufferState state = STATES.get(request);
        if (state == null) {
            return false;
        }
        try {
            if (state.firstBuffer == null) {
                state.firstBuffer = byteBuffer;
            }
            ByteBuffer dup = byteBuffer.duplicate();
            dup.flip();
            int len = dup.remaining();
            if (len > 0 && state.baos.size() + len <= MAX_BUFFER_BYTES) {
                byte[] chunk = new byte[len];
                dup.get(chunk);
                state.baos.write(chunk);
            }
            byteBuffer.clear();
            request.read(byteBuffer);
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "Cronet onReadCompleted buffer error", t);
            STATES.remove(request);
            return false;
        }
    }

    public static boolean onSucceeded(UrlRequest request, UrlResponseInfo info) {
        if (request == null) {
            return false;
        }
        BufferState state = STATES.remove(request);
        if (state == null) {
            return false;
        }
        try {
            byte[] rawBytes = state.baos.toByteArray();
            byte[] outBytes = rawBytes;
            if (rawBytes.length > 0) {
                String json = new String(rawBytes, StandardCharsets.UTF_8);
                String filtered = CredProtectFilterHelper.filterJson(json);
                if (!filtered.equals(json)) {
                    outBytes = filtered.getBytes(StandardCharsets.UTF_8);
                }
            }

            UrlResponseInfo finalInfo = info != null ? info : state.info;
            if (state.firstBuffer == null) {
                invokeOnSucceeded(state.callback, request, finalInfo);
                return true;
            }

            ReplayUrlRequest replay = new ReplayUrlRequest(request, state.callback, finalInfo, outBytes);
            final ByteBuffer firstBuf = state.firstBuffer;
            REPLAY_EXECUTOR.execute(() -> replay.deliverNext(firstBuf));
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "Cronet onSucceeded replay error", t);
            try {
                invokeOnSucceeded(state.callback, request, info != null ? info : state.info);
            } catch (Throwable ignored) {
            }
            return true;
        }
    }

    public static void onFailed(UrlRequest request) {
        if (request != null) {
            STATES.remove(request);
        }
    }

    private static boolean isJsonResponse(UrlResponseInfo info) {
        Map<String, List<String>> headers = info.getAllHeaders();
        if (headers != null) {
            for (Map.Entry<String, List<String>> entry : headers.entrySet()) {
                if ("content-type".equalsIgnoreCase(entry.getKey()) && entry.getValue() != null) {
                    for (String val : entry.getValue()) {
                        if (val != null && val.toLowerCase().contains("json")) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private static void invokeOnReadCompleted(
            Object callback,
            UrlRequest request,
            UrlResponseInfo info,
            ByteBuffer buffer
    ) throws Exception {
        Method m = onReadCompletedMethod;
        if (m == null) {
            m = callback.getClass().getMethod(
                    "onReadCompleted",
                    UrlRequest.class,
                    UrlResponseInfo.class,
                    ByteBuffer.class
            );
            m.setAccessible(true);
            onReadCompletedMethod = m;
        }
        m.invoke(callback, request, info, buffer);
    }

    private static void invokeOnSucceeded(
            Object callback,
            UrlRequest request,
            UrlResponseInfo info
    ) throws Exception {
        Method m = onSucceededMethod;
        if (m == null) {
            m = callback.getClass().getMethod(
                    "onSucceeded",
                    UrlRequest.class,
                    UrlResponseInfo.class
            );
            m.setAccessible(true);
            onSucceededMethod = m;
        }
        m.invoke(callback, request, info);
    }

    private static final class BufferState {
        final Object callback;
        final UrlResponseInfo info;
        final ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ByteBuffer firstBuffer;

        BufferState(Object callback, UrlResponseInfo info) {
            this.callback = callback;
            this.info = info;
        }
    }

    private static final class ReplayUrlRequest extends UrlRequest {
        private final UrlRequest delegate;
        private final Object callback;
        private final UrlResponseInfo info;
        private final byte[] data;
        private int offset = 0;
        private volatile boolean done = false;

        ReplayUrlRequest(UrlRequest delegate, Object callback, UrlResponseInfo info, byte[] data) {
            this.delegate = delegate;
            this.callback = callback;
            this.info = info;
            this.data = data;
        }

        void deliverNext(ByteBuffer buf) {
            try {
                if (offset >= data.length) {
                    done = true;
                    invokeOnSucceeded(callback, this, info);
                    return;
                }
                buf.clear();
                int count = Math.min(buf.remaining(), data.length - offset);
                buf.put(data, offset, count);
                offset += count;
                invokeOnReadCompleted(callback, this, info, buf);
            } catch (Throwable t) {
                Log.w(TAG, "Cronet replay deliverNext error", t);
                done = true;
                try {
                    invokeOnSucceeded(callback, this, info);
                } catch (Throwable ignored) {
                }
            }
        }

        @Override
        public void start() {
            delegate.start();
        }

        @Override
        public void followRedirect() {
            delegate.followRedirect();
        }

        @Override
        public void read(ByteBuffer buffer) {
            REPLAY_EXECUTOR.execute(() -> deliverNext(buffer));
        }

        @Override
        public void cancel() {
            done = true;
            delegate.cancel();
        }

        @Override
        public boolean isDone() {
            return done || delegate.isDone();
        }

        @Override
        public void getStatus(StatusListener listener) {
            delegate.getStatus(listener);
        }
    }
}
