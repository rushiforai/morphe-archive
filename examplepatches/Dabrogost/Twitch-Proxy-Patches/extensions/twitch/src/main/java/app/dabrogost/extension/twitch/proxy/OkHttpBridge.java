package app.dabrogost.extension.twitch.proxy;

import android.util.Log;

import java.io.IOException;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Reflection-free bridge between clean extension code and Twitch's R8-obfuscated OkHttp 4.12.0.
 *
 * <p>All {@code raw*} methods throw {@link UnsupportedOperationException} by default and have their
 * bytecode bodies replaced at patch time using dynamically resolved descriptors.
 */
public final class OkHttpBridge {
    private OkHttpBridge() {
    }

    // -------------------------------------------------------------------------
    // High-level safe wrappers (used by Java extension code)
    // -------------------------------------------------------------------------

    public static String getRequestUrl(Object request) {
        return rawGetRequestUrl(request);
    }

    public static String getRequestMethod(Object request) {
        return rawGetRequestMethod(request);
    }

    public static String getRequestHeader(Object request, String name) {
        return rawGetRequestHeader(request, name);
    }

    public static byte[] readRequestBodyBytes(Object request) throws IOException {
        Object body = rawGetRequestBody(request);
        if (body == null) {
            return null;
        }
        return rawReadRequestBodyBytes(body);
    }

    public static Object getRequestBodyContentType(Object request) {
        Object body = rawGetRequestBody(request);
        return body == null ? null : rawGetRequestBodyContentType(body);
    }

    public static Object rebuildRequest(
            Object request,
            byte[] newBodyBytes,
            Object contentType,
            boolean stripAuth,
            boolean addStripMarker,
            boolean removeStripMarker,
            boolean removeAcceptEncoding
    ) {
        Object builder = rawNewRequestBuilder(request);
        Object headersBuilder = rawGetRequestBuilderHeaders(builder);
        if (stripAuth) {
            rawRemoveHeader(headersBuilder, "Authorization");
            rawRemoveHeader(headersBuilder, "Trusted-Twitch-Session");
        }
        if (removeStripMarker) {
            rawRemoveHeader(headersBuilder, GqlPlaybackProcessor.MARKER_STRIP_AUTH);
        }
        if (removeAcceptEncoding) {
            rawRemoveHeader(headersBuilder, "Accept-Encoding");
        }
        if (addStripMarker) {
            rawSetRequestBuilderHeader(builder, GqlPlaybackProcessor.MARKER_STRIP_AUTH, "1");
        }
        if (newBodyBytes != null) {
            Object newBody = rawCreateByteArrayRequestBody(contentType, newBodyBytes);
            rawSetRequestBuilderMethodAndBody(builder, rawGetRequestMethod(request), newBody);
        }
        return rawBuildRequest(builder);
    }

    public static void setRequestBuilderHeader(Object requestBuilder, String name, String value) {
        rawSetRequestBuilderHeader(requestBuilder, name, value);
    }

    public static Object chainRequest(Object chain) {
        return rawChainRequest(chain);
    }

    public static Object chainProceed(Object chain, Object request) throws IOException {
        return rawChainProceed(chain, request);
    }

    public static boolean isChainCallCanceled(Object chain) {
        if (chain == null) {
            return false;
        }
        try {
            return rawIsChainCallCanceled(chain);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static Object chainWithBoundedTimeouts(
            Object chain,
            int maxConnectMs,
            int maxReadMs,
            int maxWriteMs
    ) {
        if (chain == null) {
            return null;
        }
        try {
            int curConnect = rawGetChainConnectTimeout(chain);
            int curRead = rawGetChainReadTimeout(chain);
            int curWrite = rawGetChainWriteTimeout(chain);
            int newConnect = clampTimeoutMs(curConnect, maxConnectMs);
            int newRead = clampTimeoutMs(curRead, maxReadMs);
            int newWrite = clampTimeoutMs(curWrite, maxWriteMs);
            if (newConnect == curConnect && newRead == curRead && newWrite == curWrite) {
                return chain;
            }
            return rawChainWithTimeouts(chain, newConnect, newRead, newWrite);
        } catch (Throwable ignored) {
            return chain;
        }
    }

    static int clampTimeoutMs(int currentMs, int maxMs) {
        if (maxMs <= 0) {
            return currentMs;
        }
        if (currentMs <= 0 || currentMs > maxMs) {
            return maxMs;
        }
        return currentMs;
    }

    public static int getResponseCode(Object response) {
        return rawGetResponseCode(response);
    }

    public static String getResponseHeader(Object response, String name) {
        return rawGetResponseHeader(response, name);
    }

    public static byte[] readResponseBodyBytes(Object response) throws IOException {
        Object body = rawGetResponseBody(response);
        return body == null ? null : rawReadResponseBodyBytes(body);
    }

    public static Object getResponseBodyContentType(Object response) {
        Object body = rawGetResponseBody(response);
        return body == null ? null : rawGetResponseBodyContentType(body);
    }

    public static Object rebuildResponseWithBody(
            Object response,
            byte[] newBytes,
            Object contentType
    ) {
        Object builder = rawNewResponseBuilder(response);
        Object headersBuilder = rawGetResponseBuilderHeaders(builder);
        rawRemoveHeader(headersBuilder, "Content-Encoding");
        rawRemoveHeader(headersBuilder, "Content-Length");
        Object newBody = rawCreateResponseBody(newBytes, contentType);
        rawSetResponseBuilderBody(builder, newBody);
        return rawBuildResponse(builder);
    }

    public static void closeResponse(Object response) {
        if (response == null) {
            return;
        }
        try {
            rawCloseResponse(response);
        } catch (Throwable ignored) {
        }
    }

    public static Object unwrapRealConnectionPool(Object poolWrapper) {
        if (poolWrapper == null) {
            return null;
        }
        Object delegate = rawGetConnectionPoolDelegate(poolWrapper);
        return delegate != null && rawIsRealConnectionPool(delegate) ? delegate : null;
    }

    public static void evictConnectionPool(Object realConnectionPool) {
        if (realConnectionPool == null || !rawIsRealConnectionPool(realConnectionPool)) {
            return;
        }
        ConcurrentLinkedQueue<?> connections = rawGetPoolConnections(realConnectionPool);
        if (connections == null || connections.isEmpty()) {
            return;
        }

        final List<Socket> idleSocketsToClose = new ArrayList<>();
        for (Object conn : connections) {
            if (conn == null) {
                continue;
            }
            try {
                // Match OkHttp 4.12.0 RealConnectionPool.evictAll() locking protocol:
                // synchronize on the RealConnection before mutating noNewExchanges, inspecting
                // active calls, removing it from the pool, and capturing sockets to close.
                synchronized (conn) {
                    rawMarkNoNewExchanges(conn);
                    ArrayList<?> calls = rawGetConnectionCalls(conn);
                    if (calls == null || calls.isEmpty()) {
                        if (connections.remove(conn)) {
                            Socket s1 = rawGetConnectionSocket(conn);
                            Socket s2 = rawGetConnectionRawSocket(conn);
                            if (s1 != null) {
                                idleSocketsToClose.add(s1);
                            }
                            if (s2 != null && s2 != s1) {
                                idleSocketsToClose.add(s2);
                            }
                        }
                    }
                }
            } catch (Throwable t) {
                Log.w(ProxyConfig.TAG, "Error marking pooled connection for eviction", t);
            }
        }

        if (!idleSocketsToClose.isEmpty()) {
            Thread closer = new Thread(() -> {
                for (Socket s : idleSocketsToClose) {
                    try {
                        s.close();
                    } catch (Throwable ignored) {
                    }
                }
            }, "morphe-pool-evict");
            closer.setDaemon(true);
            closer.start();
        }
    }

    // -------------------------------------------------------------------------
    // Patch-time bytecode-replaced primitives (all branchless)
    // -------------------------------------------------------------------------

    private static String rawGetRequestUrl(Object request) {
        throw new UnsupportedOperationException("Not patched");
    }

    private static String rawGetRequestMethod(Object request) {
        throw new UnsupportedOperationException("Not patched");
    }

    private static String rawGetRequestHeader(Object request, String name) {
        throw new UnsupportedOperationException("Not patched");
    }

    private static Object rawGetRequestBody(Object request) {
        throw new UnsupportedOperationException("Not patched");
    }

    private static Object rawGetRequestBodyContentType(Object requestBody) {
        throw new UnsupportedOperationException("Not patched");
    }

    private static byte[] rawReadRequestBodyBytes(Object requestBody) throws IOException {
        throw new UnsupportedOperationException("Not patched");
    }

    private static Object rawCreateByteArrayRequestBody(Object mediaType, byte[] bytes) {
        throw new UnsupportedOperationException("Not patched");
    }

    private static Object rawNewRequestBuilder(Object request) {
        throw new UnsupportedOperationException("Not patched");
    }

    private static Object rawGetRequestBuilderHeaders(Object requestBuilder) {
        throw new UnsupportedOperationException("Not patched");
    }

    private static void rawRemoveHeader(Object headersBuilder, String name) {
        throw new UnsupportedOperationException("Not patched");
    }

    private static void rawSetRequestBuilderHeader(
            Object requestBuilder,
            String name,
            String value
    ) {
        throw new UnsupportedOperationException("Not patched");
    }

    private static void rawSetRequestBuilderMethodAndBody(
            Object requestBuilder,
            String method,
            Object body
    ) {
        throw new UnsupportedOperationException("Not patched");
    }

    private static Object rawBuildRequest(Object requestBuilder) {
        throw new UnsupportedOperationException("Not patched");
    }

    private static Object rawChainRequest(Object chain) {
        throw new UnsupportedOperationException("Not patched");
    }

    private static Object rawChainProceed(Object chain, Object request) throws IOException {
        throw new UnsupportedOperationException("Not patched");
    }

    private static boolean rawIsChainCallCanceled(Object chain) {
        throw new UnsupportedOperationException("Not patched");
    }

    private static int rawGetChainConnectTimeout(Object chain) {
        throw new UnsupportedOperationException("Not patched");
    }

    private static int rawGetChainReadTimeout(Object chain) {
        throw new UnsupportedOperationException("Not patched");
    }

    private static int rawGetChainWriteTimeout(Object chain) {
        throw new UnsupportedOperationException("Not patched");
    }

    private static Object rawChainWithTimeouts(
            Object chain,
            int connectMs,
            int readMs,
            int writeMs
    ) {
        throw new UnsupportedOperationException("Not patched");
    }

    private static int rawGetResponseCode(Object response) {
        throw new UnsupportedOperationException("Not patched");
    }

    private static String rawGetResponseHeader(Object response, String name) {
        throw new UnsupportedOperationException("Not patched");
    }

    private static Object rawGetResponseBody(Object response) {
        throw new UnsupportedOperationException("Not patched");
    }

    private static byte[] rawReadResponseBodyBytes(Object responseBody) throws IOException {
        throw new UnsupportedOperationException("Not patched");
    }

    private static Object rawGetResponseBodyContentType(Object responseBody) {
        throw new UnsupportedOperationException("Not patched");
    }

    private static Object rawCreateResponseBody(byte[] bytes, Object mediaType) {
        throw new UnsupportedOperationException("Not patched");
    }

    private static Object rawNewResponseBuilder(Object response) {
        throw new UnsupportedOperationException("Not patched");
    }

    private static Object rawGetResponseBuilderHeaders(Object responseBuilder) {
        throw new UnsupportedOperationException("Not patched");
    }

    private static void rawSetResponseBuilderBody(Object responseBuilder, Object responseBody) {
        throw new UnsupportedOperationException("Not patched");
    }

    private static Object rawBuildResponse(Object responseBuilder) {
        throw new UnsupportedOperationException("Not patched");
    }

    private static void rawCloseResponse(Object response) {
        throw new UnsupportedOperationException("Not patched");
    }

    private static boolean rawIsRealConnectionPool(Object obj) {
        throw new UnsupportedOperationException("Not patched");
    }

    private static Object rawGetConnectionPoolDelegate(Object poolWrapper) {
        throw new UnsupportedOperationException("Not patched");
    }

    private static ConcurrentLinkedQueue<?> rawGetPoolConnections(Object realConnectionPool) {
        throw new UnsupportedOperationException("Not patched");
    }

    private static void rawMarkNoNewExchanges(Object realConnection) {
        throw new UnsupportedOperationException("Not patched");
    }

    private static ArrayList<?> rawGetConnectionCalls(Object realConnection) {
        throw new UnsupportedOperationException("Not patched");
    }

    private static Socket rawGetConnectionSocket(Object realConnection) {
        throw new UnsupportedOperationException("Not patched");
    }

    private static Socket rawGetConnectionRawSocket(Object realConnection) {
        throw new UnsupportedOperationException("Not patched");
    }
}
