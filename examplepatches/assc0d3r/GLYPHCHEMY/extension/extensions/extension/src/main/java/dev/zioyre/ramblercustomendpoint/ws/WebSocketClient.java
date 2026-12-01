package dev.zioyre.ramblercustomendpoint.ws;

import dev.zioyre.ramblercustomendpoint.EndpointUrl;
import dev.zioyre.ramblercustomendpoint.net.HttpGet;
import dev.zioyre.ramblercustomendpoint.net.SocketConnector;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ProtocolException;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Minimal, dependency-free RFC 6455 WebSocket client.
 *
 * <ul>
 *   <li>{@code ws://} and {@code wss://} (TLS with hostname verification via {@link SocketConnector})</li>
 *   <li>Custom upgrade headers (e.g. {@code Authorization: Bearer <token>})</li>
 *   <li>Text + binary messages, fragmented messages, strict UTF-8 validation</li>
 *   <li>Client-side masking with a {@link SecureRandom} key per frame</li>
 *   <li>Automatic pong replies, idle keep-alive pings, close handshake with timeout</li>
 * </ul>
 *
 * <p>Exactly one of {@link Listener#onClosed} / {@link Listener#onFailure} is delivered per
 * connection, always from the reader thread (or the caller of {@link #abort()}).</p>
 */
public final class WebSocketClient {
    public static final String ACCEPT_GUID = "258EAFA5-E914-47DA-95CA-C5AB0DC85B11";

    public static final int OP_CONTINUATION = 0x0;
    public static final int OP_TEXT = 0x1;
    public static final int OP_BINARY = 0x2;
    public static final int OP_CLOSE = 0x8;
    public static final int OP_PING = 0x9;
    public static final int OP_PONG = 0xA;

    public static final int CLOSE_NORMAL = 1000;
    public static final int CLOSE_GOING_AWAY = 1001;
    public static final int CLOSE_PROTOCOL_ERROR = 1002;
    public static final int CLOSE_NO_STATUS = 1005;
    public static final int CLOSE_ABNORMAL = 1006;
    public static final int CLOSE_INVALID_PAYLOAD = 1007;
    public static final int CLOSE_TOO_BIG = 1009;

    public interface Listener {
        void onText(WebSocketClient ws, String text);

        void onBinary(WebSocketClient ws, byte[] data);

        void onClosed(WebSocketClient ws, int code, String reason);

        void onFailure(WebSocketClient ws, Throwable error);
    }

    public static final class Options {
        public int connectTimeoutMs = 8000;
        /** Read idle interval; after each idle interval a keep-alive ping is sent. */
        public int idlePingIntervalMs = 10000;
        /** Fail the connection after this many consecutive idle intervals without any frame. */
        public int maxIdleIntervals = 3;
        public int closeTimeoutMs = 2000;
        public int maxMessageBytes = 4 * 1024 * 1024;
        public final Map<String, String> headers = new LinkedHashMap<>();
    }

    private static final SecureRandom RANDOM = new SecureRandom();

    private final EndpointUrl endpoint;
    private final Options options;
    private final Listener listener;
    private final Object writeLock = new Object();

    /** Test seam: observes the thread of every socket write (main-thread I/O regression tests). */
    public interface IoObserver {
        void onSocketWrite(int opcode);
    }

    private static volatile IoObserver ioObserver;

    public static void setIoObserverForTesting(IoObserver observer) {
        ioObserver = observer;
    }
    private final AtomicBoolean finished = new AtomicBoolean(false);

    private volatile Socket socket;
    private volatile OutputStream out;
    private volatile boolean closeSent;
    private volatile long closeSentAtMs;
    private Thread readerThread;

    public WebSocketClient(EndpointUrl endpoint, Options options, Listener listener) {
        this.endpoint = endpoint;
        this.options = options == null ? new Options() : options;
        this.listener = listener;
    }

    /**
     * Blocking connect + HTTP upgrade. On success the reader thread is started and this returns;
     * on failure an {@link IOException} is thrown and no listener callback is delivered.
     */
    public void connect() throws IOException {
        Socket s = SocketConnector.open(
                endpoint.host,
                endpoint.port,
                endpoint.secure,
                options.connectTimeoutMs,
                Math.max(options.connectTimeoutMs, 1000));
        try {
            String key = newSecWebSocketKey();
            StringBuilder req = new StringBuilder();
            req.append("GET ").append(endpoint.streamPathAndQuery()).append(" HTTP/1.1\r\n");
            req.append("Host: ").append(endpoint.hostHeader()).append("\r\n");
            req.append("Upgrade: websocket\r\n");
            req.append("Connection: Upgrade\r\n");
            req.append("Sec-WebSocket-Key: ").append(key).append("\r\n");
            req.append("Sec-WebSocket-Version: 13\r\n");
            req.append("User-Agent: RamblerCustomEndpoint/1\r\n");
            for (Map.Entry<String, String> h : options.headers.entrySet()) {
                String name = h.getKey();
                String value = h.getValue();
                if (name == null || value == null || containsCrLf(name) || containsCrLf(value)) {
                    throw new IOException("Illegal header " + name);
                }
                req.append(name).append(": ").append(value).append("\r\n");
            }
            req.append("\r\n");
            OutputStream o = s.getOutputStream();
            o.write(req.toString().getBytes(StandardCharsets.ISO_8859_1));
            o.flush();

            BufferedInputStream in = new BufferedInputStream(s.getInputStream(), 16 * 1024);
            String status = HttpGet.readLine(in);
            if (status == null) {
                throw new IOException("Gateway closed the connection during the WebSocket upgrade");
            }
            String[] parts = status.split(" ", 3);
            Map<String, String> headers = HttpGet.readHeaders(in);
            if (parts.length < 2 || !"101".equals(parts[1])) {
                String code = parts.length >= 2 ? parts[1] : "?";
                throw new HandshakeException(
                        parseIntOr(code, -1), "WebSocket upgrade rejected: " + status);
            }
            String upgrade = headers.get("upgrade");
            String connection = headers.get("connection");
            if (upgrade == null || !"websocket".equalsIgnoreCase(upgrade.trim())) {
                throw new HandshakeException(101, "Missing 'Upgrade: websocket' header");
            }
            if (connection == null
                    || !connection.toLowerCase(Locale.ROOT).contains("upgrade")) {
                throw new HandshakeException(101, "Missing 'Connection: Upgrade' header");
            }
            String accept = headers.get("sec-websocket-accept");
            if (accept == null || !accept.trim().equals(computeAccept(key))) {
                throw new HandshakeException(101, "Invalid Sec-WebSocket-Accept");
            }
            s.setSoTimeout(Math.max(250, options.idlePingIntervalMs));
            this.socket = s;
            this.out = o;
            final InputStream frameIn = in;
            readerThread = new Thread(() -> readLoop(frameIn), "rce-ws-reader");
            readerThread.setDaemon(true);
            readerThread.start();
        } catch (IOException | RuntimeException e) {
            SocketConnector.closeQuietly(s);
            throw e;
        }
    }

    public boolean isOpen() {
        return socket != null && !finished.get() && !closeSent;
    }

    public boolean sendText(String text) {
        return sendFrame(OP_TEXT, text.getBytes(StandardCharsets.UTF_8), 0, -1);
    }

    public boolean sendBinary(byte[] data, int offset, int length) {
        return sendFrame(OP_BINARY, data, offset, length);
    }

    public boolean sendPing(byte[] payload) {
        return sendFrame(OP_PING, payload == null ? new byte[0] : payload, 0, -1);
    }

    /** Starts the close handshake. The reader thread finishes once the server echoes the close. */
    public void close(int code, String reason) {
        if (closeSent || finished.get()) {
            return;
        }
        byte[] reasonBytes = reason == null ? new byte[0] : reason.getBytes(StandardCharsets.UTF_8);
        int reasonLen = Math.min(reasonBytes.length, 123);
        byte[] payload = new byte[2 + reasonLen];
        payload[0] = (byte) ((code >> 8) & 0xFF);
        payload[1] = (byte) (code & 0xFF);
        System.arraycopy(reasonBytes, 0, payload, 2, reasonLen);
        synchronized (writeLock) {
            if (closeSent) {
                return;
            }
            writeFrameLocked(OP_CLOSE, payload, 0, payload.length, false);
            closeSent = true;
            closeSentAtMs = System.currentTimeMillis();
        }
        try {
            Socket s = socket;
            if (s != null) {
                s.setSoTimeout(Math.max(100, Math.min(options.closeTimeoutMs, 1000)));
            }
        } catch (Throwable ignored) {
            // Reader still enforces the close timeout.
        }
    }

    /** Hard-closes the socket immediately. Delivers {@code onClosed(1006, reason)} if not finished. */
    public void abort(String reason) {
        SocketConnector.closeQuietly(socket);
        finish(CLOSE_ABNORMAL, reason == null ? "aborted" : reason, null);
    }

    private boolean sendFrame(int opcode, byte[] payload, int offset, int length) {
        if (finished.get() || closeSent || out == null) {
            return false;
        }
        int len = length < 0 ? payload.length - offset : length;
        synchronized (writeLock) {
            if (closeSent) {
                return false;
            }
            return writeFrameLocked(opcode, payload, offset, len, true);
        }
    }

    private boolean writeFrameLocked(
            int opcode, byte[] payload, int offset, int len, boolean failOnError) {
        OutputStream o = out;
        if (o == null) {
            return false;
        }
        IoObserver obs = ioObserver;
        if (obs != null) {
            obs.onSocketWrite(opcode);
        }
        try {
            byte[] mask = new byte[4];
            RANDOM.nextBytes(mask);
            o.write(encodeFrame(true, opcode, payload, offset, len, mask));
            o.flush();
            return true;
        } catch (Throwable e) {
            SocketConnector.closeQuietly(socket);
            if (failOnError) {
                finish(CLOSE_ABNORMAL, null, e);
            }
            return false;
        }
    }

    private void readLoop(InputStream in) {
        ByteArrayOutputStream message = null;
        int messageOpcode = -1;
        int idleIntervals = 0;
        try {
            while (!finished.get()) {
                int b0;
                try {
                    b0 = in.read();
                } catch (SocketTimeoutException timeout) {
                    if (closeSent) {
                        if (System.currentTimeMillis() - closeSentAtMs >= options.closeTimeoutMs) {
                            SocketConnector.closeQuietly(socket);
                            finish(CLOSE_ABNORMAL, "close handshake timed out", null);
                            return;
                        }
                        continue;
                    }
                    idleIntervals++;
                    if (idleIntervals > options.maxIdleIntervals) {
                        throw new SocketTimeoutException("WebSocket idle timeout");
                    }
                    sendPing(new byte[] {'r', 'c', 'e'});
                    continue;
                }
                if (b0 < 0) {
                    throw new IOException("Gateway closed the connection without a close frame");
                }
                idleIntervals = 0;
                int b1 = readByteBlocking(in);
                boolean fin = (b0 & 0x80) != 0;
                if ((b0 & 0x70) != 0) {
                    throw new ProtocolException("RSV bits set without negotiated extension");
                }
                int opcode = b0 & 0x0F;
                boolean masked = (b1 & 0x80) != 0;
                if (masked) {
                    throw new ProtocolException("Server frames must not be masked");
                }
                long len = b1 & 0x7F;
                if (len == 126) {
                    len = ((long) readByteBlocking(in) << 8) | readByteBlocking(in);
                } else if (len == 127) {
                    len = 0;
                    for (int i = 0; i < 8; i++) {
                        len = (len << 8) | readByteBlocking(in);
                    }
                    if (len < 0) {
                        throw new ProtocolException("Invalid 64-bit frame length");
                    }
                }
                boolean control = (opcode & 0x08) != 0;
                if (control) {
                    if (!fin || len > 125) {
                        throw new ProtocolException("Invalid control frame");
                    }
                } else if (len > options.maxMessageBytes) {
                    throw new MessageTooBigException();
                }
                byte[] payload = readFullyBlocking(in, (int) len);
                switch (opcode) {
                    case OP_PING:
                        sendFrame(OP_PONG, payload, 0, payload.length);
                        break;
                    case OP_PONG:
                        break;
                    case OP_CLOSE: {
                        int code = CLOSE_NO_STATUS;
                        String reason = "";
                        if (payload.length == 1) {
                            throw new ProtocolException("Invalid close payload");
                        }
                        if (payload.length >= 2) {
                            code = ((payload[0] & 0xFF) << 8) | (payload[1] & 0xFF);
                            reason = decodeUtf8(payload, 2, payload.length - 2);
                        }
                        if (!closeSent) {
                            close(code == CLOSE_NO_STATUS ? CLOSE_NORMAL : code, "");
                        }
                        SocketConnector.closeQuietly(socket);
                        finish(code, reason, null);
                        return;
                    }
                    case OP_TEXT:
                    case OP_BINARY:
                        if (message != null) {
                            throw new ProtocolException("New data frame inside fragmented message");
                        }
                        if (fin) {
                            deliver(opcode, payload);
                        } else {
                            message = new ByteArrayOutputStream(Math.max(64, payload.length * 2));
                            message.write(payload);
                            messageOpcode = opcode;
                        }
                        break;
                    case OP_CONTINUATION:
                        if (message == null) {
                            throw new ProtocolException("Continuation without a message");
                        }
                        if (message.size() + payload.length > options.maxMessageBytes) {
                            throw new MessageTooBigException();
                        }
                        message.write(payload);
                        if (fin) {
                            byte[] all = message.toByteArray();
                            message = null;
                            deliver(messageOpcode, all);
                        }
                        break;
                    default:
                        throw new ProtocolException("Unknown opcode " + opcode);
                }
            }
        } catch (ProtocolException e) {
            failWithClose(CLOSE_PROTOCOL_ERROR, e);
        } catch (CharacterCodingException e) {
            failWithClose(CLOSE_INVALID_PAYLOAD, e);
        } catch (MessageTooBigException e) {
            failWithClose(CLOSE_TOO_BIG, e);
        } catch (Throwable t) {
            SocketConnector.closeQuietly(socket);
            if (closeSent) {
                finish(CLOSE_ABNORMAL, "connection closed during close handshake", null);
            } else {
                finish(CLOSE_ABNORMAL, null, t);
            }
        }
    }

    private void deliver(int opcode, byte[] payload) throws CharacterCodingException {
        if (opcode == OP_TEXT) {
            String text = decodeUtf8(payload, 0, payload.length);
            listener.onText(this, text);
        } else {
            listener.onBinary(this, payload);
        }
    }

    private void failWithClose(int code, Throwable error) {
        try {
            close(code, error.getMessage());
        } catch (Throwable ignored) {
            // Socket might already be gone.
        }
        SocketConnector.closeQuietly(socket);
        finish(code, null, error);
    }

    private void finish(int code, String reason, Throwable error) {
        if (!finished.compareAndSet(false, true)) {
            return;
        }
        try {
            if (error != null) {
                listener.onFailure(this, error);
            } else {
                listener.onClosed(this, code, reason == null ? "" : reason);
            }
        } catch (Throwable ignored) {
            // Listener bugs must not crash the reader thread.
        }
    }

    private int readByteBlocking(InputStream in) throws IOException {
        long deadline = System.currentTimeMillis() + frameDeadlineMs();
        while (true) {
            try {
                int b = in.read();
                if (b < 0) {
                    throw new IOException("Unexpected EOF inside a WebSocket frame");
                }
                return b;
            } catch (SocketTimeoutException e) {
                if (System.currentTimeMillis() > deadline) {
                    throw e;
                }
            }
        }
    }

    private byte[] readFullyBlocking(InputStream in, int len) throws IOException {
        byte[] buf = new byte[len];
        int off = 0;
        long deadline = System.currentTimeMillis() + frameDeadlineMs();
        while (off < len) {
            try {
                int n = in.read(buf, off, len - off);
                if (n < 0) {
                    throw new IOException("Unexpected EOF inside a WebSocket frame");
                }
                off += n;
            } catch (SocketTimeoutException e) {
                if (System.currentTimeMillis() > deadline) {
                    throw e;
                }
            }
        }
        return buf;
    }

    private long frameDeadlineMs() {
        return Math.max(5000L, (long) options.idlePingIntervalMs * Math.max(1, options.maxIdleIntervals));
    }

    // --- Static helpers (unit-tested) ---------------------------------------------------------

    public static String newSecWebSocketKey() {
        byte[] nonce = new byte[16];
        RANDOM.nextBytes(nonce);
        return Base64.getEncoder().encodeToString(nonce);
    }

    public static String computeAccept(String key) {
        try {
            MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
            byte[] digest = sha1.digest((key + ACCEPT_GUID).getBytes(StandardCharsets.ISO_8859_1));
            return Base64.getEncoder().encodeToString(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-1 unavailable", e);
        }
    }

    /** Encodes one client frame. {@code maskKey} must be 4 bytes (clients always mask). */
    public static byte[] encodeFrame(
            boolean fin, int opcode, byte[] payload, int offset, int len, byte[] maskKey) {
        int headerLen = 2 + (len < 126 ? 0 : (len <= 0xFFFF ? 2 : 8)) + 4;
        byte[] frame = new byte[headerLen + len];
        int p = 0;
        frame[p++] = (byte) ((fin ? 0x80 : 0) | (opcode & 0x0F));
        if (len < 126) {
            frame[p++] = (byte) (0x80 | len);
        } else if (len <= 0xFFFF) {
            frame[p++] = (byte) (0x80 | 126);
            frame[p++] = (byte) ((len >> 8) & 0xFF);
            frame[p++] = (byte) (len & 0xFF);
        } else {
            frame[p++] = (byte) (0x80 | 127);
            long l = len;
            for (int i = 7; i >= 0; i--) {
                frame[p++] = (byte) ((l >> (8 * i)) & 0xFF);
            }
        }
        System.arraycopy(maskKey, 0, frame, p, 4);
        p += 4;
        for (int i = 0; i < len; i++) {
            frame[p + i] = (byte) (payload[offset + i] ^ maskKey[i & 3]);
        }
        return frame;
    }

    static String decodeUtf8(byte[] data, int off, int len) throws CharacterCodingException {
        return StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT)
                .decode(ByteBuffer.wrap(data, off, len))
                .toString();
    }

    private static boolean containsCrLf(String s) {
        return s.indexOf('\r') >= 0 || s.indexOf('\n') >= 0;
    }

    private static int parseIntOr(String s, int fallback) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    /** Upgrade refused (e.g. HTTP 401 for a bad token, 404 for a wrong path). */
    public static final class HandshakeException extends IOException {
        public final int httpStatus;

        public HandshakeException(int httpStatus, String message) {
            super(message);
            this.httpStatus = httpStatus;
        }
    }

    private static final class MessageTooBigException extends IOException {
        MessageTooBigException() {
            super("WebSocket message exceeds limit");
        }
    }
}
