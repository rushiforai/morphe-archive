/*
 * Copyright 2026 anddea contributors.
 * Adapted from https://github.com/anddea/revanced-patches/pull/1957.
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.shared.requests;

import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.CookieHandler;
import java.net.HttpURLConnection;
import java.net.ProtocolException;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.TimeUnit;

import rvx.http.okhttp3.Call;
import rvx.http.okhttp3.ConnectionSpec;
import rvx.http.okhttp3.Headers;
import rvx.http.okhttp3.HttpUrl;
import rvx.http.okhttp3.Interceptor;
import rvx.http.okhttp3.MediaType;
import rvx.http.okhttp3.OkHttpClient;
import rvx.http.okhttp3.Protocol;
import rvx.http.okhttp3.Request;
import rvx.http.okhttp3.RequestBody;
import rvx.http.okhttp3.Response;
import rvx.http.okio.BufferedSink;

/** Races TCP routes, not HTTP requests. Response bodies are streamed; extension request bodies are small. */
final class FastFallbackHttpURLConnection extends HttpURLConnection implements Requester.GuardedConnection {
    private static final Set<String> METHODS = Set.of(
            "OPTIONS", "GET", "HEAD", "POST", "PUT", "DELETE", "TRACE", "PATCH");
    private static final Set<String> BODY_METHODS = Set.of("POST", "PUT", "PATCH", "DELETE");
    private static final Set<String> PUBLIC_HEADERS = Set.of(
            "accept", "accept-encoding", "accept-language", "range", "user-agent");

    private static final class ClientHolder {
        static final OkHttpClient CLIENT = new OkHttpClient.Builder()
                .fastFallback(true)
                .retryOnConnectionFailure(false)
                .followSslRedirects(false)
                .protocols(Collections.singletonList(Protocol.HTTP_1_1))
                .connectionSpecs(Arrays.asList(
                        new ConnectionSpec.Builder(ConnectionSpec.MODERN_TLS)
                                .allEnabledCipherSuites()
                                .allEnabledTlsVersions()
                                .build(),
                        ConnectionSpec.CLEARTEXT))
                .writeTimeout(0, TimeUnit.MILLISECONDS)
                .addNetworkInterceptor(FastFallbackHttpURLConnection::exchange)
                .build();
    }

    private final OkHttpClient baseClient;
    private final Headers.Builder requestHeaders = new Headers.Builder();
    private BufferedBody requestBody;
    private Runnable requestGuard;
    private volatile Call call;
    // Published with response. The thread executing the call owns its response body.
    private Thread responseOwner;
    private volatile Response response;
    private volatile boolean disconnected;
    private IOException failure;

    FastFallbackHttpURLConnection(URL url) {
        this(url, ClientHolder.CLIENT);
    }

    FastFallbackHttpURLConnection(URL url, OkHttpClient client) {
        super(url);
        baseClient = client;
    }

    @Override
    public void setRequestGuard(Runnable guard) {
        requestGuard = guard;
    }

    static OkHttpClient.Builder newClientBuilder() {
        return ClientHolder.CLIENT.newBuilder();
    }

    @Override
    public void connect() throws IOException {
        // Callers with a body method can still write after connect(); do not send a partial body.
        if (doOutput || BODY_METHODS.contains(method)) connected = true;
        else execute();
    }

    @Override
    public void disconnect() {
        disconnected = true;
        Call sent = call;
        if (sent != null) sent.cancel();
        Response received = response;
        // Closing an unread body may drain it. A concurrent disconnect only cancels the call to unblock its reader.
        if (received != null && Thread.currentThread() == responseOwner) received.close();
    }

    @Override
    public boolean usingProxy() {
        Response received = response;
        ExchangePolicy policy = received == null ? null : received.request().tag(ExchangePolicy.class);
        if (policy != null) return policy.usingProxy;
        Proxy proxy = baseClient.proxy();
        return proxy != null && proxy.type() != Proxy.Type.DIRECT;
    }

    @Override
    public void setRequestMethod(String method) throws ProtocolException {
        if (connected) throw new ProtocolException("Cannot change request method after connecting");
        if (!METHODS.contains(method)) throw new ProtocolException("Unsupported HTTP method: " + method);
        this.method = method;
    }

    @Override
    public void setIfModifiedSince(long time) {
        super.setIfModifiedSince(time);
        if (time == 0) requestHeaders.removeAll("If-Modified-Since");
        else requestHeaders.set("If-Modified-Since", new Date(time));
    }

    @Override
    public void setRequestProperty(String name, String value) {
        checkNotConnected();
        Objects.requireNonNull(name);
        if (value != null) requestHeaders.set(name, value);
    }

    @Override
    public void addRequestProperty(String name, String value) {
        checkNotConnected();
        Objects.requireNonNull(name);
        if (value != null) requestHeaders.add(name, value);
    }

    @Override
    public String getRequestProperty(String name) {
        return name == null ? null : requestHeaders.get(name);
    }

    @Override
    public Map<String, List<String>> getRequestProperties() {
        checkNotConnected();
        return headerMap(requestHeaders.build(), null);
    }

    private void checkNotConnected() {
        if (connected) throw new IllegalStateException("Already connected");
    }

    @Override
    public OutputStream getOutputStream() throws IOException {
        if (call != null || failure != null) {
            throw new ProtocolException("Cannot write a body for this request");
        }
        if (doOutput && "GET".equals(method)) method = "POST";
        if (!BODY_METHODS.contains(method)) throw new ProtocolException(method + " does not support output");

        doOutput = true;
        connected = true;
        if (requestBody == null) requestBody = new BufferedBody();
        return requestBody;
    }

    @Override
    public InputStream getInputStream() throws IOException {
        if (!doInput) throw new ProtocolException("Input is disabled");
        Response received = execute();
        if (received.code() == HTTP_NOT_FOUND || received.code() == HTTP_GONE) {
            throw new FileNotFoundException(url.toString());
        }
        if (received.code() >= HTTP_BAD_REQUEST) {
            throw new IOException("HTTP " + received.code() + " for " + url);
        }
        return received.body().byteStream();
    }

    @Override
    public InputStream getErrorStream() {
        Response received = response;
        return received != null && received.code() >= HTTP_BAD_REQUEST
                && !"HEAD".equals(method) && received.body().contentLength() != 0
                ? received.body().byteStream() : null;
    }

    @Override
    public int getResponseCode() throws IOException {
        return execute().code();
    }

    @Override
    public String getResponseMessage() throws IOException {
        return execute().message();
    }

    @Override
    public String getHeaderField(String name) {
        try {
            Response received = execute();
            return name == null ? statusLine(received) : received.header(name);
        } catch (IOException ignored) {
            return null;
        }
    }

    @Override
    public String getHeaderField(int index) {
        try {
            Response received = execute();
            if (index == 0) return statusLine(received);
            return index > 0 && index <= received.headers().size() ? received.headers().value(index - 1) : null;
        } catch (IOException ignored) {
            return null;
        }
    }

    @Override
    public String getHeaderFieldKey(int index) {
        try {
            Headers headers = execute().headers();
            return index > 0 && index <= headers.size() ? headers.name(index - 1) : null;
        } catch (IOException ignored) {
            return null;
        }
    }

    @Override
    public Map<String, List<String>> getHeaderFields() {
        try {
            Response received = execute();
            return headerMap(received.headers(), statusLine(received));
        } catch (IOException ignored) {
            return Collections.emptyMap();
        }
    }

    private synchronized Response execute() throws IOException {
        if (response != null) return response;
        if (failure != null) throw failure;
        if (disconnected) throw new IOException("HTTP request was disconnected");

        connected = true;
        try {
            Request request = buildRequest();
            OkHttpClient.Builder builder = baseClient.newBuilder()
                    .connectTimeout(getConnectTimeout(), TimeUnit.MILLISECONDS)
                    .readTimeout(getReadTimeout(), TimeUnit.MILLISECONDS)
                    .followRedirects(getInstanceFollowRedirects());
            if (baseClient == ClientHolder.CLIENT) {
                // Android can replace the system selector when PAC or network proxy settings change.
                ProxySelector selector = ProxySelector.getDefault();
                if (selector == null) builder.proxy(Proxy.NO_PROXY);
                else builder.proxySelector(selector);
            }
            Call sending = builder.build().newCall(request);
            call = sending;
            // The call and disconnect flag are both published before reading the other.
            if (disconnected) sending.cancel();
            Response received = sending.execute();
            responseOwner = Thread.currentThread();
            response = received;
            if (disconnected) {
                received.close();
                throw new IOException("HTTP request was disconnected");
            }
            url = received.request().url().url();
            return received;
        } catch (IOException ex) {
            failure = ex;
            throw ex;
        }
    }

    private Request buildRequest() throws IOException {
        if (doOutput && "GET".equals(method)) method = "POST";
        if (doOutput && !BODY_METHODS.contains(method)) throw new ProtocolException(method + " does not support output");

        long fixedLength = fixedContentLengthLong >= 0 ? fixedContentLengthLong : fixedContentLength;
        requestHeaders.removeAll("Content-Length");
        int lengthPosition = fixedLength >= 0 && BODY_METHODS.contains(method)
                ? requestHeaders.build().size() : Integer.MAX_VALUE;
        RequestBody body = null;
        if (BODY_METHODS.contains(method)) {
            BufferedBody bytes = requestBody == null ? new BufferedBody() : requestBody;
            if (fixedLength >= 0 && fixedLength != bytes.size()) {
                throw new ProtocolException("Expected " + fixedLength + " request bytes but received " + bytes.size());
            }
            body = bytes.asRequestBody(chunkLength > 0);
            if (requestHeaders.get("Content-Type") == null && (doOutput || !"DELETE".equals(method))) {
                requestHeaders.set("Content-Type", "application/x-www-form-urlencoded");
            }
        }
        if (requestHeaders.get("User-Agent") == null) {
            String agent = System.getProperty("http.agent");
            if (agent != null) requestHeaders.set("User-Agent", agent);
        }

        Headers headers = requestHeaders.build();
        boolean publicRead = ("GET".equals(method) || "HEAD".equals(method)) && publicHeadersOnly(headers);
        ExchangePolicy policy = new ExchangePolicy(
                getInstanceFollowRedirects(), publicRead, lengthPosition, requestGuard);
        try {
            return new Request.Builder().url(url).headers(headers).method(method, body)
                    .tag(ExchangePolicy.class, policy).build();
        } catch (IllegalArgumentException ex) {
            throw new IOException(ex);
        }
    }

    private static boolean publicHeadersOnly(Headers headers) {
        for (int index = 0; index < headers.size(); index++) {
            if (!PUBLIC_HEADERS.contains(headers.name(index).toLowerCase(Locale.ROOT))) return false;
        }
        return true;
    }

    private static Response exchange(Interceptor.Chain chain) throws IOException {
        Request request = chain.request();
        ExchangePolicy policy = request.tag(ExchangePolicy.class);
        policy.usingProxy = chain.connection().route().proxy().type() != Proxy.Type.DIRECT;
        CookieHandler handler = CookieHandler.getDefault();
        URI uri = handler == null ? null : request.url().uri();
        if (handler != null) request = addCookies(request, handler.get(uri, request.headers().toMultimap()));

        request = orderLengthHeader(request, policy.lengthPosition);
        // A route can take seconds to establish. Recheck before sending headers or a buffered body.
        if (policy.guard != null) policy.guard.run();
        Response received = chain.proceed(request);
        try {
            if (handler != null) handler.put(uri, received.headers().toMultimap());
            if (policy.followRedirects) checkRedirect(received, policy.publicRead);
            return received;
        } catch (IOException | RuntimeException ex) {
            received.close();
            throw ex;
        }
    }

    private static Request addCookies(Request request, Map<String, List<String>> cookies) {
        Request.Builder withCookies = null;
        for (Map.Entry<String, List<String>> header : cookies.entrySet()) {
            String name = header.getKey();
            if (("Cookie".equalsIgnoreCase(name) || "Cookie2".equalsIgnoreCase(name)) && !header.getValue().isEmpty()) {
                if (withCookies == null) withCookies = request.newBuilder();
                withCookies.addHeader(name, String.join("; ", header.getValue()));
            }
        }
        return withCookies == null ? request : withCookies.build();
    }

    private static Request orderLengthHeader(Request request, int position) {
        String contentLength = request.header("Content-Length");
        if (contentLength == null) return request;

        Headers headers = request.headers();
        Headers.Builder ordered = new Headers.Builder();
        int index = 0;
        for (int header = 0; header < headers.size(); header++) {
            String name = headers.name(header);
            if ("Content-Length".equalsIgnoreCase(name)) continue;
            if (index++ == position) ordered.add("Content-Length", contentLength);
            ordered.add(name, headers.value(header));
        }
        if (index <= position) ordered.add("Content-Length", contentLength);
        return request.newBuilder().headers(ordered.build()).build();
    }

    private static void checkRedirect(Response response, boolean publicRead) throws ProtocolException {
        int code = response.code();
        if (code != 300 && code != 301 && code != 302 && code != 303 && code != 307 && code != 308) return;
        String location = response.header("Location");
        if (location == null) return;

        Request request = response.request();
        HttpUrl from = request.url();
        HttpUrl to = from.resolve(location);
        if (to == null || !from.scheme().equals(to.scheme())) return;
        if ((code == 307 || code == 308) && request.body() != null) {
            throw new ProtocolException("Redirect would replay an HTTP request body");
        }
        if (!publicRead && (!from.host().equals(to.host()) || from.port() != to.port())) {
            throw new ProtocolException("Cross-origin redirect blocked for a private HTTP request");
        }
    }

    private static String statusLine(Response response) {
        String protocol = response.protocol() == Protocol.HTTP_1_0 ? "HTTP/1.0" : "HTTP/1.1";
        return protocol + ' ' + response.code() + ' ' + response.message();
    }

    private static Map<String, List<String>> headerMap(Headers headers, String statusLine) {
        Map<String, List<String>> result = new TreeMap<>(
                java.util.Comparator.nullsFirst(String.CASE_INSENSITIVE_ORDER));
        for (int index = headers.size() - 1; index >= 0; index--) {
            result.computeIfAbsent(headers.name(index), unused -> new ArrayList<>(1)).add(headers.value(index));
        }
        result.replaceAll((name, values) -> Collections.unmodifiableList(values));
        if (statusLine != null) result.put(null, Collections.singletonList(statusLine));
        return Collections.unmodifiableMap(result);
    }

    private static final class ExchangePolicy {
        final boolean followRedirects;
        final boolean publicRead;
        final int lengthPosition;
        final Runnable guard;
        boolean usingProxy;

        ExchangePolicy(boolean followRedirects, boolean publicRead, int lengthPosition, Runnable guard) {
            this.followRedirects = followRedirects;
            this.publicRead = publicRead;
            this.lengthPosition = lengthPosition;
            this.guard = guard;
        }
    }

    private static final class BufferedBody extends ByteArrayOutputStream {
        RequestBody asRequestBody(boolean chunked) {
            return new RequestBody() {
                @Override
                public MediaType contentType() {
                    return null;
                }

                @Override
                public long contentLength() {
                    return chunked ? -1 : count;
                }

                @Override
                public boolean isOneShot() {
                    return true;
                }

                @Override
                public void writeTo(BufferedSink sink) throws IOException {
                    sink.write(buf, 0, count);
                }
            };
        }
    }
}
