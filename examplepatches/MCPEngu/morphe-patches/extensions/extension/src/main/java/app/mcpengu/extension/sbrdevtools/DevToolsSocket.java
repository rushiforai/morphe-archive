package app.mcpengu.extension.sbrdevtools;

import android.net.Credentials;
import android.net.LocalSocket;
import android.net.LocalSocketAddress;
import android.os.Process;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The browser's own DevTools server: the abstract socket {@code Terrace_devtools_remote}
 * that Samsung's Terrace (Chromium) opens. Any process of the app's uid may connect.
 *
 * Only what the DevTools window needs: the target list, the frontend revision, and a
 * one-shot Runtime.evaluate used to tell apart tabs that show the same URL.
 */
final class DevToolsSocket {
    /** The socket the patch renames libterrace.so's listener to (preferred, ours per uid). */
    private static final String SOCKET_OURS = "ssbrows_devtools_remote";
    /** The stock browser's socket name; only tried when ours is absent (un-patched lib). */
    private static final String SOCKET_STOCK = "Terrace_devtools_remote";
    /** The revision of Samsung Internet 31.0.2.63 (Chromium 148.0.0.55). */
    static final String DEFAULT_REVISION = "e9960085cadcaa4fe8c614659fda3cb90717843d";
    private static final Pattern REVISION = Pattern.compile("@([0-9a-f]{40})");
    private static final Pattern TARGET_ID_PATTERN = Pattern.compile("^[A-Za-z0-9_-]{1,128}$");
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int MAX_HTTP_LINE = 8192;
    private static final int MAX_HEADER_LINES = 64;
    private static final int MAX_HTTP_BODY_BYTES = 4 * 1024 * 1024;
    private static final int MAX_WS_MESSAGE_BYTES = 16 * 1024 * 1024;
    private static volatile String cachedSocketName;

    private DevToolsSocket() { }

    static boolean isValidTargetId(String targetId) {
        return targetId != null && TARGET_ID_PATTERN.matcher(targetId).matches();
    }

    private static void verifyPeerUid(LocalSocket socket) throws IOException {
        Credentials creds = socket.getPeerCredentials();
        if (creds == null || creds.getUid() != Process.myUid()) {
            throw new IOException("DevTools socket peer UID mismatch");
        }
    }

    /**
     * The abstract socket the browser's DevTools server is listening on, or null.
     *
     * The patch renames the listener to {@link #SOCKET_OURS} so a clone never fights the
     * stock browser for the global name. Abstract socket names are netns-wide but SELinux
     * only allows connecting to a socket of the SAME uid, so trying candidates in order
     * cannot reach another browser's server: ours connects, everything else fails with
     * EACCES and the next candidate is tried.
     *
     * The preferred candidates are always PROBED DIRECTLY - never gated on a
     * {@code /proc/net/unix} pre-check, which some devices/domains cannot read (a Samsung
     * app domain on an RTL S25 Edge got EACCES and the probe was never reached).
     */
    private static String socketName() {
        for (String preferred : new String[]{SOCKET_OURS, SOCKET_STOCK}) {
            if (canConnect(preferred, 1000)) return preferred;
        }
        // Anything else listening on a devtools socket (future Samsung renames, dev builds).
        try (java.io.BufferedReader r = new java.io.BufferedReader(
                new java.io.FileReader("/proc/net/unix"))) {
            String line;
            java.util.LinkedHashSet<String> names = new java.util.LinkedHashSet<>();
            while ((line = r.readLine()) != null) {
                int at = line.lastIndexOf('@');
                if (at < 0 || !line.endsWith("_devtools_remote")) continue;
                String name = line.substring(at + 1);
                if (!name.equals(SOCKET_OURS) && !name.equals(SOCKET_STOCK)) names.add(name);
            }
            for (String name : names) {
                if (canConnect(name, 1000)) return name;
            }
        } catch (IOException ignored) {
        }
        return null;
    }

    /** A one-shot HTTP {@code /json/version} probe: true when the socket answers ours. */
    private static boolean canConnect(String name, int timeoutMs) {
        try (LocalSocket socket = new LocalSocket()) {
            socket.connect(new LocalSocketAddress(name, LocalSocketAddress.Namespace.ABSTRACT));
            verifyPeerUid(socket);
            socket.setSoTimeout(timeoutMs);
            OutputStream out = socket.getOutputStream();
            out.write(("GET /json/version HTTP/1.1\r\nHost: 127.0.0.1\r\nConnection: close\r\n\r\n")
                    .getBytes(StandardCharsets.US_ASCII));
            out.flush();
            InputStream in = new BufferedInputStream(socket.getInputStream());
            return readLine(in).contains(" 200");
        } catch (IOException e) {
            return false;
        }
    }

    static LocalSocket connect(int timeoutMs) throws IOException {
        String cached = cachedSocketName;
        if (cached != null) {
            LocalSocket socket = new LocalSocket();
            try {
                socket.connect(new LocalSocketAddress(cached, LocalSocketAddress.Namespace.ABSTRACT));
                verifyPeerUid(socket);
                socket.setSoTimeout(timeoutMs);
                return socket;
            } catch (IOException ignored) {
                try { socket.close(); } catch (IOException ignored2) { }
                cachedSocketName = null;
            }
        }
        String name = socketName();
        if (name == null) throw new IOException("the browser's DevTools server is not running");
        cachedSocketName = name;
        LocalSocket socket = new LocalSocket();
        try {
            socket.connect(new LocalSocketAddress(name, LocalSocketAddress.Namespace.ABSTRACT));
            verifyPeerUid(socket);
            socket.setSoTimeout(timeoutMs);
            return socket;
        } catch (IOException e) {
            try { socket.close(); } catch (IOException ignored2) { }
            throw e;
        }
    }

    /** {@code /json/list}: every inspectable target. */
    static JSONArray list() throws IOException {
        try {
            return new JSONArray(get("/json/list"));
        } catch (JSONException e) {
            throw new IOException("DevTools: bad target list");
        }
    }

    /** The Chromium revision the frontend must match, from {@code /json/version}. */
    static String revision() {
        try {
            JSONObject version = new JSONObject(get("/json/version"));
            Matcher m = REVISION.matcher(version.optString("WebKit-Version", ""));
            if (m.find()) return m.group(1);
        } catch (Throwable ignored) {
        }
        return DEFAULT_REVISION;
    }

    private static String get(String path) throws IOException {
        try (LocalSocket socket = connect(3000)) {
            OutputStream out = socket.getOutputStream();
            out.write(("GET " + path + " HTTP/1.1\r\nHost: 127.0.0.1\r\nConnection: close\r\n\r\n")
                    .getBytes(StandardCharsets.US_ASCII));
            out.flush();
            InputStream in = new BufferedInputStream(socket.getInputStream());
            String status = readLine(in);
            if (!status.contains(" 200")) throw new IOException("DevTools: " + status);
            int length = -1;
            int hdrCount = 0;
            String line;
            while (!(line = readLine(in)).isEmpty()) {
                if (++hdrCount > MAX_HEADER_LINES) {
                    throw new IOException("too many headers");
                }
                if (line.toLowerCase(Locale.ROOT).startsWith("content-length:")) {
                    try {
                        length = Integer.parseInt(line.substring(15).trim());
                    } catch (NumberFormatException e) {
                        throw new IOException("invalid content-length");
                    }
                    if (length < 0 || length > MAX_HTTP_BODY_BYTES) {
                        throw new IOException("content-length out of bounds");
                    }
                }
            }
            ByteArrayOutputStream body = new ByteArrayOutputStream(length > 0 ? length : 1024);
            byte[] buf = new byte[8192];
            int n;
            while ((length < 0 || body.size() < length) && (n = in.read(buf)) > 0) {
                if (body.size() + n > MAX_HTTP_BODY_BYTES) {
                    throw new IOException("HTTP body exceeds 4 MB cap");
                }
                body.write(buf, 0, n);
            }
            return body.toString("UTF-8");
        }
    }

    static String readLine(InputStream in) throws IOException {
        byte[] buf = new byte[256];
        int len = 0;
        int c;
        while ((c = in.read()) >= 0) {
            if (c == '\n') break;
            if (c != '\r') {
                if (len >= MAX_HTTP_LINE) {
                    throw new IOException("HTTP line too long");
                }
                if (len == buf.length) {
                    buf = Arrays.copyOf(buf, Math.min(buf.length << 1, MAX_HTTP_LINE));
                }
                buf[len++] = (byte) c;
            }
        }
        if (c < 0 && len == 0) throw new IOException("connection closed");
        return new String(buf, 0, len, StandardCharsets.ISO_8859_1);
    }

    /**
     * Evaluates {@code expression} in a page target and returns the string result, or null.
     * A second CDP session next to the frontend's is fine; this one closes right away.
     */
    static String evaluate(String targetId, String expression) {
        try {
            JSONObject result = call(targetId, "Runtime.evaluate", new JSONObject()
                    .put("expression", expression).put("returnByValue", true));
            JSONObject value = result == null ? null : result.optJSONObject("result");
            return value == null ? null : value.optString("value", null);
        } catch (org.json.JSONException e) {
            return null;
        }
    }

    /** Sends one CDP command to a page target; its result, or null on any failure. */
    static JSONObject call(String targetId, String method, JSONObject params) {
        if (!isValidTargetId(targetId)) return null;
        try (LocalSocket socket = connect(3000)) {
            InputStream in = new BufferedInputStream(socket.getInputStream());
            OutputStream out = socket.getOutputStream();
            byte[] nonce = new byte[16];
            RANDOM.nextBytes(nonce);
            // No Origin header: the DevTools server rejects browser origins (HTTP 403).
            out.write(("GET /devtools/page/" + targetId + " HTTP/1.1\r\n"
                    + "Host: 127.0.0.1\r\nUpgrade: websocket\r\nConnection: Upgrade\r\n"
                    + "Sec-WebSocket-Key: " + android.util.Base64.encodeToString(nonce,
                    android.util.Base64.NO_WRAP) + "\r\nSec-WebSocket-Version: 13\r\n\r\n")
                    .getBytes(StandardCharsets.US_ASCII));
            out.flush();
            if (!readLine(in).contains(" 101")) return null;
            int hdrCount = 0;
            while (!readLine(in).isEmpty()) {
                if (++hdrCount > MAX_HEADER_LINES) return null;
            }

            JSONObject request = new JSONObject().put("id", 1).put("method", method)
                    .put("params", params);
            sendText(out, request.toString());
            for (int i = 0; i < 50; i++) {
                JSONObject message = new JSONObject(recvText(in, out));
                if (message.optInt("id", -1) != 1) continue;
                return message.optJSONObject("result");
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static void sendText(OutputStream out, String text) throws IOException {
        byte[] payload = text.getBytes(StandardCharsets.UTF_8);
        ByteArrayOutputStream f = new ByteArrayOutputStream(payload.length + 14);
        f.write(0x81);
        int n = payload.length;
        if (n < 126) {
            f.write(0x80 | n);
        } else if (n <= 65535) {
            f.write(0x80 | 126);
            f.write(n >>> 8);
            f.write(n);
        } else {
            f.write(0x80 | 127);
            long ln = n & 0xFFFFFFFFL;
            for (int shift = 56; shift >= 0; shift -= 8) {
                f.write((int) (ln >>> shift));
            }
        }
        byte[] mask = new byte[4];
        RANDOM.nextBytes(mask);
        f.write(mask, 0, 4);
        for (int i = 0; i < n; i++) f.write(payload[i] ^ mask[i & 3]);
        out.write(f.toByteArray());
        out.flush();
    }

    /** The next text message; answers pings, skips pongs. */
    private static String recvText(InputStream in, OutputStream out) throws IOException {
        ByteArrayOutputStream message = new ByteArrayOutputStream();
        while (true) {
            int b0 = readByte(in);
            int b1 = readByte(in);
            int opcode = b0 & 0x0f;
            long len = b1 & 0x7f;
            if (len == 126) {
                len = (readByte(in) << 8) | readByte(in);
            } else if (len == 127) {
                len = 0;
                for (int i = 0; i < 8; i++) len = (len << 8) | readByte(in);
            }
            if (len < 0 || len > MAX_WS_MESSAGE_BYTES || message.size() + len > MAX_WS_MESSAGE_BYTES) {
                throw new IOException("frame too large");
            }
            byte[] payload = new byte[(int) len];
            int off = 0;
            while (off < payload.length) {
                int n = in.read(payload, off, payload.length - off);
                if (n < 0) throw new IOException("connection closed");
                off += n;
            }
            if (opcode == 0x8) throw new IOException("closed by the browser");
            if (opcode == 0x9) {
                out.write(new byte[]{(byte) 0x8A, (byte) 0x80, 0, 0, 0, 0});
                out.flush();
                continue;
            }
            if (opcode == 0xA) continue;
            message.write(payload, 0, payload.length);
            if ((b0 & 0x80) != 0) return message.toString("UTF-8");
        }
    }

    private static int readByte(InputStream in) throws IOException {
        int b = in.read();
        if (b < 0) throw new IOException("connection closed");
        return b;
    }
}
