// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.net.http;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Plain HTTP requests on the calling thread, outside the apps' own clients: no certificate pins, no cache, no cookies
 * the app set, and only the headers given. Every request reads at most the bytes its caller allows.
 */
public final class Http {
    /** The User-Agent for a system that names none. */
    static final String FALLBACK_AGENT = "Dalvik/2.1.0 (Linux; Android)";

    /** One request's answer. */
    public static final class Reply {
        public final int status;
        /** Empty when there was none, or it wasn't read. */
        public final byte[] body;
        /** The first value of each header, by case-insensitive name. */
        public final Map<String, String> headers = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        // Every value of each header as received, for those that may repeat; empty for a reply made by hand.
        private final Map<String, List<String>> fields = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

        /** A reply made by hand; a null body is an empty one. */
        public Reply(int status, byte[] body, Map<String, String> headers) {
            this.status = status;
            this.body = body == null ? new byte[0] : body;
            this.headers.putAll(headers);
        }

        /** A reply with every value of each header, {@code fields}, as the HTTP client lists them. */
        public static Reply received(int status, byte[] body, Map<String, List<String>> fields) {
            Reply reply = new Reply(status, body, Collections.emptyMap());
            for (Map.Entry<String, List<String>> field : fields.entrySet()) {
                String name = field.getKey();
                // HttpURLConnection lists the status line under a null name.
                if (name == null || field.getValue().isEmpty()) continue;
                if (!reply.headers.containsKey(name)) reply.headers.put(name, field.getValue().get(0));
                // The JDK keeps a name sent in two casings apart: one header all the same.
                List<String> values = reply.fields.get(name);
                if (values == null) reply.fields.put(name, values = new ArrayList<>());
                values.addAll(field.getValue());
            }
            return reply;
        }

        /** The header's first value, or null. */
        public String header(String name) {
            return headers.get(name);
        }

        /** Every value of the header, in order: {@link #headers} holds only the first. */
        public List<String> headers(String name) {
            List<String> values = fields.get(name);
            if (values != null) return values;
            String value = headers.get(name);
            return value == null ? Collections.<String>emptyList() : Collections.singletonList(value);
        }
    }

    /** A body larger than its request allows. */
    public static final class TooLarge extends IOException {
        TooLarge(int maxBytes) {
            super("The answer exceeded the size limit of " + maxBytes + " bytes");
        }
    }

    /** Sends one request: {@link #NETWORK} or an app's own client on the phone, a fake in tests. */
    public interface Transport {
        /**
         * The reply, whatever its status. A redirect that isn't followed and names a Location comes back as the reply,
         * without its body, and so does any reply when {@code maxBytes} is 0. Throws IOException when there is none,
         * such as a lost connection, and {@link TooLarge} for a body over {@code maxBytes}.
         */
        Reply send(String method, String url, Map<String, String> headers, byte[] body, boolean followRedirects,
                int timeoutMs, int maxBytes) throws IOException;
    }

    /** The network, through {@link HttpURLConnection} and the system's proxy. */
    public static final Transport NETWORK = new Transport() {
        @Override
        public Reply send(String method, String url, Map<String, String> headers, byte[] body,
                boolean followRedirects, int timeoutMs, int maxBytes) throws IOException {
            return Http.send(method, url, headers, body, followRedirects, timeoutMs, maxBytes);
        }
    };

    private Http() {}

    /**
     * Sends one request over the network. A null body sends none. {@code timeoutMs} applies to the connection and to
     * each read; a body over {@code maxBytes} throws {@link TooLarge}, and with 0 none is read. A redirect that isn't
     * followed and names a Location is never read past its headers.
     */
    public static Reply send(String method, String url, Map<String, String> headers, byte[] body,
            boolean followRedirects, int timeoutMs, int maxBytes) throws IOException {
        return send(method, url, headers, body, followRedirects, timeoutMs, maxBytes, false);
    }

    /**
     * As {@link #send(String, String, Map, byte[], boolean, int, int)}; with {@code okBodyOnly}, a reply whose status
     * isn't 200 is never read past its headers and comes back without its body, so a slow error page can't hold the
     * caller.
     */
    public static Reply send(String method, String url, Map<String, String> headers, byte[] body,
            boolean followRedirects, int timeoutMs, int maxBytes, boolean okBodyOnly) throws IOException {
        return send(method, url, headers, body, followRedirects, timeoutMs, maxBytes, maxBytes > 0, maxBytes > 0 && !okBodyOnly);
    }

    /**
     * The status and headers of one GET that doesn't follow redirects. No reply is read past its headers, whatever its
     * status, so each comes back without its body.
     */
    public static Reply headersOnly(String url, Map<String, String> headers, int timeoutMs) throws IOException {
        return send("GET", url, headers, null, false, timeoutMs, 0);
    }

    /** One request that reads a 200's body only with {@code okBody}, and any other's only with {@code otherBody}. */
    private static Reply send(String method, String url, Map<String, String> headers, byte[] body,
            boolean followRedirects, int timeoutMs, int maxBytes, boolean okBody, boolean otherBody)
            throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        try {
            connection.setRequestMethod(method);
            connection.setInstanceFollowRedirects(followRedirects);
            connection.setConnectTimeout(timeoutMs);
            connection.setReadTimeout(timeoutMs);
            connection.setUseCaches(false);
            for (Map.Entry<String, String> header : headers.entrySet()) {
                connection.setRequestProperty(header.getKey(), header.getValue());
            }
            if (body != null) {
                connection.setDoOutput(true);
                try (OutputStream out = connection.getOutputStream()) {
                    out.write(body);
                }
            }
            int status = connection.getResponseCode();
            // Before the body, which may end in trailers.
            Map<String, List<String>> fields = connection.getHeaderFields();
            byte[] content = null;
            if (!(status == HttpURLConnection.HTTP_OK ? okBody : otherBody)
                    || (!followRedirects && Redirects.isRedirect(status) && connection.getHeaderField("Location") != null)) {
                // Its body is never used: closed unread, so a gzip stream's inflater goes with it.
                closeUnread(connection, status);
            } else {
                InputStream in = status >= 400 ? connection.getErrorStream() : connection.getInputStream();
                if (in != null) content = read(in, maxBytes);
            }
            return Reply.received(status, content, fields);
        } finally {
            connection.disconnect();
        }
    }

    /**
     * Sends one request without a body over {@code transport}, for callers that take IOException to mean there was no
     * answer, such as a lost connection, and so would try again: a body over {@code maxBytes} is the server's answer,
     * an IllegalStateException caused by {@link TooLarge}.
     */
    public static Reply answer(Transport transport, String method, String url, Map<String, String> headers,
            boolean followRedirects, int timeoutMs, int maxBytes) throws IOException {
        try {
            return transport.send(method, url, headers, null, followRedirects, timeoutMs, maxBytes);
        } catch (TooLarge tooLarge) {
            throw new IllegalStateException(tooLarge.getMessage(), tooLarge);
        }
    }

    private static void closeUnread(HttpURLConnection connection, int status) {
        try {
            // An error's body is only in the error stream: the other throws.
            InputStream in = status >= 400 ? connection.getErrorStream() : connection.getInputStream();
            if (in != null) in.close();
        } catch (IOException ignored) {
            // Nothing to close: disconnect() drops the connection.
        }
    }

    /** The whole stream, which it closes. One over {@code maxBytes} throws {@link TooLarge}. */
    public static byte[] read(InputStream input, int maxBytes) throws IOException {
        try (InputStream stream = input) {
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] chunk = new byte[16 * 1024];
            for (int count; (count = stream.read(chunk)) >= 0; ) {
                if (count > maxBytes - buffer.size()) throw new TooLarge(maxBytes);
                buffer.write(chunk, 0, count);
            }
            return buffer.toByteArray();
        }
    }

    /**
     * The system's own User-Agent, for services other than Reddit, which must never get the one the app sends Reddit.
     */
    public static String systemUserAgent() {
        return headerSafe(System.getProperty("http.agent"));
    }

    /**
     * The value with every character a header can't hold replaced by '?', or a generic User-Agent for none. The
     * system's agent holds the device's model name, which on some phones has characters such as '™', and OkHttp
     * refuses those.
     */
    public static String headerSafe(String value) {
        if (value == null || value.isEmpty()) return FALLBACK_AGENT;
        StringBuilder safe = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            safe.append(c == '\t' || (c >= ' ' && c <= '~') ? c : '?');
        }
        return safe.toString();
    }
}
