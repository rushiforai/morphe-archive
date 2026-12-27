package com.theshoqanebi.morphi.agent;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * A minimal HTTP client for 127.0.0.1. A plain socket is used because the
 * host app's network security configuration and proxy settings apply to
 * HttpURLConnection, and neither should have to be changed.
 */
final class LocalHttp {
    private static final int CONNECT_TIMEOUT_MS = 2000;
    private static final int READ_TIMEOUT_MS = 35000;
    private static final int MAX_BODY = 16 * 1024 * 1024;
    private static final int MAX_LINE = 8 * 1024;

    private final int port;
    private boolean cancelled;
    private Socket waiting;

    LocalHttp(int port) {
        this.port = port;
    }

    /** Ends a request made with [postCancellable], and later ones until [allow]. */
    void cancel() {
        Socket open;
        synchronized (this) {
            cancelled = true;
            open = waiting;
        }
        if (open == null) return;
        try {
            open.close();
        } catch (IOException e) {
            // It is closed either way.
        }
    }

    synchronized void allow() {
        cancelled = false;
    }

    private synchronized void setWaiting(Socket socket) throws IOException {
        if (socket != null && cancelled) throw new IOException("Cancelled");
        waiting = socket;
    }

    /** Sends an unsigned request. */
    JSONObject post(String path, JSONObject json) throws IOException, JSONException {
        return send(path, json, null, null, false);
    }

    /** Signs the request, and requires an answer signed with the same secret. */
    JSONObject post(String path, JSONObject json, String clientId, String secret)
            throws IOException, JSONException {
        return send(path, json, clientId, secret, false);
    }

    JSONObject postCancellable(String path, JSONObject json, String clientId, String secret)
            throws IOException, JSONException {
        return send(path, json, clientId, secret, true);
    }

    private JSONObject send(
            String path, JSONObject json, String clientId, String secret, boolean cancellable)
            throws IOException, JSONException {
        byte[] body = json.toString().getBytes(StandardCharsets.UTF_8);
        StringBuilder head = new StringBuilder();
        head.append("POST ").append(path).append(" HTTP/1.1\r\n");
        head.append("Host: 127.0.0.1:").append(port).append("\r\n");
        head.append("Connection: close\r\nContent-Type: application/json\r\n");
        head.append("Content-Length: ").append(body.length).append("\r\n");
        String nonce = null;
        if (secret != null) {
            nonce = Signing.nonce();
            String time = Long.toString(System.currentTimeMillis());
            if (clientId != null) {
                head.append("x-morphi-client: ").append(clientId).append("\r\n");
            }
            head.append("x-morphi-timestamp: ").append(time).append("\r\n");
            head.append("x-morphi-nonce: ").append(nonce).append("\r\n");
            head.append("x-morphi-signature: ")
                    .append(Signing.request(secret, "POST", path, time, nonce, body))
                    .append("\r\n");
        }
        head.append("\r\n");

        Socket socket = new Socket();
        try {
            if (cancellable) setWaiting(socket);
            InetAddress loopback = InetAddress.getByAddress(new byte[] {127, 0, 0, 1});
            socket.connect(new InetSocketAddress(loopback, port), CONNECT_TIMEOUT_MS);
            socket.setSoTimeout(READ_TIMEOUT_MS);
            OutputStream out = socket.getOutputStream();
            out.write(head.toString().getBytes(StandardCharsets.UTF_8));
            out.write(body);
            out.flush();
            return read(new BufferedInputStream(socket.getInputStream()), secret, nonce);
        } finally {
            if (cancellable) setWaiting(null);
            socket.close();
        }
    }

    private static JSONObject read(InputStream in, String secret, String nonce)
            throws IOException, JSONException {
        String[] status = line(in).split(" ", 3);
        if (status.length < 2 || !status[0].startsWith("HTTP/1.")) {
            throw new IOException("Not an HTTP answer");
        }
        int code;
        int length;
        Map<String, String> headers = new HashMap<>();
        try {
            code = Integer.parseInt(status[1]);
            for (String line = line(in); !line.isEmpty(); line = line(in)) {
                int colon = line.indexOf(':');
                if (colon > 0 && headers.size() < 64) {
                    headers.put(
                            line.substring(0, colon).toLowerCase(Locale.ROOT),
                            line.substring(colon + 1).trim());
                }
            }
            length = Integer.parseInt(String.valueOf(headers.get("content-length")));
        } catch (NumberFormatException e) {
            throw new IOException("Malformed answer");
        }
        if (length < 0 || length > MAX_BODY) throw new IOException("Answer is too large");
        byte[] body = new byte[length];
        for (int done = 0; done < length; ) {
            int n = in.read(body, done, length - done);
            if (n < 0) throw new EOFException();
            done += n;
        }
        JSONObject json;
        try {
            json = new JSONObject(new String(body, StandardCharsets.UTF_8));
        } catch (JSONException e) {
            throw new IOException("Malformed answer");
        }
        if (code >= 400) throw new HttpFailure(json.optString("error", "http_" + code));
        if (secret != null
                && !Signing.matches(
                        Signing.response(secret, nonce, code, body),
                        headers.get("x-morphi-signature"))) {
            throw new HttpFailure("untrusted_server");
        }
        return json;
    }

    private static String line(InputStream in) throws IOException {
        ByteArrayOutputStream line = new ByteArrayOutputStream();
        for (int c = in.read(); c != '\n'; c = in.read()) {
            if (c < 0) throw new EOFException();
            if (line.size() > MAX_LINE) throw new IOException("Header is too long");
            if (c != '\r') line.write(c);
        }
        return new String(line.toByteArray(), StandardCharsets.UTF_8);
    }
}
