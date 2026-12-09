package dev.zioyre.ramblercustomendpoint.testing;

import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Loopback Protocol v1 gateway (real TCP + real RFC 6455 server framing) for integration tests.
 * Server frames are unmasked; every client frame is verified to be masked.
 */
public final class MockGateway implements Closeable {
    public static final class Behavior {
        public String token = null; // when set, require "Authorization: Bearer <token>"
        public long readyDelayMs = 0;
        public int partialEveryFrames = 3;
        public String[] partials = {"I was", "I was thinking", "I was thinking we should"};
        public String finalText = "I was thinking we should ship it tomorrow.";
        public String rawTranscript = "uh I was thinking we should ship it tomorrow";
        public String mode = "stt_llm";
        public int errorAfterFrames = -1;
        public String errorCode = "backend_error";
        public boolean errorRetryable = true;
        /** Close the socket (1011) right after the error frame, like the real gateway's fatal path. */
        public boolean closeAfterError = false;
        /** Only the first N connections send the {@code errorAfterFrames} error. */
        public int errorOnConnections = Integer.MAX_VALUE;
        /** Abruptly drop the TCP connection after this many audio frames (first N connections). */
        public int dropAfterFrames = -1;
        public int dropOnConnections = 0;
        /** The first N connections answer `stop` with `processing` but never a `final`. */
        public int noFinalOnConnections = 0;
        /** The first N connections drop the TCP connection when `stop` arrives. */
        public int dropOnStopConnections = 0;
        /** Sends a non-fatal `error` (bad_request, socket stays open) after this many frames. */
        public int nonFatalErrorAfterFrames = -1;
        /** LLM partials sent during processing (before the final), spaced by the interval. */
        public int processingPartials = 0;
        public long processingPartialIntervalMs = 0;
        public boolean pingAfterReady = false;
        public long processingDelayMs = 20;
        public String healthBody = "{\"status\":\"ok\",\"protocol_version\":1,\"active_mode\":\"stt_llm\","
                + "\"available_modes\":[\"stt_llm\",\"voxtral\"],\"stt_backend\":\"parakeet\","
                + "\"llm_backend\":\"openai_compatible\",\"voxtral_backend\":\"llama_cpp\"}";
        public boolean healthChunked = false;
    }

    public final Behavior behavior;
    private final ServerSocket server;
    private final Thread acceptThread;

    public final List<String> receivedText = new CopyOnWriteArrayList<>();
    public final List<Integer> receivedBinarySizes = new CopyOnWriteArrayList<>();
    public final List<String> events = new CopyOnWriteArrayList<>();
    public final List<String> violations = new CopyOnWriteArrayList<>();
    public volatile Map<String, String> lastRequestHeaders = Collections.emptyMap();
    public volatile String lastRequestPath;
    public volatile boolean pongReceived;
    public final java.util.concurrent.atomic.AtomicInteger connections =
            new java.util.concurrent.atomic.AtomicInteger();
    /** Audio frames received per WebSocket connection (index = connection - 1). */
    public final List<Integer> framesPerConnection = new CopyOnWriteArrayList<>();
    /** Parsed `start` frames, in connection order. */
    public final List<JSONObject> starts = new CopyOnWriteArrayList<>();
    public final CountDownLatch sessionDone = new CountDownLatch(1);

    public MockGateway(Behavior behavior) throws IOException {
        this.behavior = behavior;
        this.server = new ServerSocket(0, 16, InetAddress.getLoopbackAddress());
        acceptThread = new Thread(this::acceptLoop, "mock-gateway");
        acceptThread.setDaemon(true);
        acceptThread.start();
    }

    public int port() {
        return server.getLocalPort();
    }

    public String wsUrl() {
        return "ws://127.0.0.1:" + port() + "/v1/rambler/stream";
    }

    public boolean awaitSession(long ms) throws InterruptedException {
        return sessionDone.await(ms, TimeUnit.MILLISECONDS);
    }

    @Override
    public void close() throws IOException {
        server.close();
    }

    private void acceptLoop() {
        while (!server.isClosed()) {
            try {
                Socket s = server.accept();
                Thread t = new Thread(() -> handle(s), "mock-gateway-conn");
                t.setDaemon(true);
                t.start();
            } catch (IOException e) {
                return;
            }
        }
    }

    private void handle(Socket socket) {
        try (Socket s = socket) {
            s.setSoTimeout(10000);
            InputStream in = new BufferedInputStream(s.getInputStream());
            OutputStream out = s.getOutputStream();
            String requestLine = readLine(in);
            Map<String, String> headers = new LinkedHashMap<>();
            String line;
            while ((line = readLine(in)) != null && !line.isEmpty()) {
                int c = line.indexOf(':');
                headers.put(line.substring(0, c).trim().toLowerCase(Locale.ROOT), line.substring(c + 1).trim());
            }
            lastRequestHeaders = headers;
            String path = requestLine.split(" ")[1];
            lastRequestPath = path;
            boolean authOk = behavior.token == null
                    || ("Bearer " + behavior.token).equals(headers.get("authorization"));
            if (path.startsWith("/v1/rambler/health")) {
                if (!authOk) {
                    writeHttp(out, 401, "{\"error\":\"unauthorized\"}", false);
                } else {
                    writeHttp(out, 200, behavior.healthBody, behavior.healthChunked);
                }
                return;
            }
            if (!path.startsWith("/v1/rambler/stream")) {
                writeHttp(out, 404, "not found", false);
                return;
            }
            if (!authOk) {
                writeHttp(out, 401, "unauthorized", false);
                return;
            }
            String key = headers.get("sec-websocket-key");
            String accept = Base64.getEncoder().encodeToString(MessageDigest.getInstance("SHA-1")
                    .digest((key + "258EAFA5-E914-47DA-95CA-C5AB0DC85B11").getBytes(StandardCharsets.ISO_8859_1)));
            out.write(("HTTP/1.1 101 Switching Protocols\r\nUpgrade: websocket\r\nConnection: Upgrade\r\n"
                    + "Sec-WebSocket-Accept: " + accept + "\r\n\r\n").getBytes(StandardCharsets.ISO_8859_1));
            out.flush();
            runSession(in, out, s, connections.incrementAndGet());
        } catch (Throwable t) {
            violations.add("server exception: " + t);
        } finally {
            sessionDone.countDown();
        }
    }

    private void runSession(InputStream in, OutputStream out, Socket socket, int conn)
            throws Exception {
        String sessionId = null;
        int frames = 0;
        int partialIdx = 0;
        int slot = framesPerConnection.size();
        framesPerConnection.add(0);
        while (true) {
            Frame f = readFrame(in);
            if (f == null) {
                events.add("eof");
                return;
            }
            if (f.opcode == 0x8) {
                events.add("close");
                sendFrame(out, 0x8, new byte[] {0x03, (byte) 0xE8});
                return;
            }
            if (f.opcode == 0xA) {
                pongReceived = true;
                events.add("pong");
                continue;
            }
            if (f.opcode == 0x9) {
                sendFrame(out, 0xA, f.payload);
                continue;
            }
            if (f.opcode == 0x2) {
                frames++;
                framesPerConnection.set(slot, frames);
                receivedBinarySizes.add(f.payload.length);
                if (behavior.dropAfterFrames > 0 && frames == behavior.dropAfterFrames
                        && conn <= behavior.dropOnConnections) {
                    events.add("dropped");
                    socket.close();
                    return;
                }
                if (behavior.nonFatalErrorAfterFrames > 0 && frames == behavior.nonFatalErrorAfterFrames) {
                    sendText(out, new JSONObject().put("type", "error").put("session_id", sessionId)
                            .put("code", "bad_request").put("message", "unknown frame type")
                            .put("retryable", false));
                    events.add("nonfatal-error-sent");
                }
                if (behavior.errorAfterFrames > 0 && frames == behavior.errorAfterFrames
                        && conn <= behavior.errorOnConnections) {
                    sendText(out, new JSONObject().put("type", "error").put("session_id", sessionId)
                            .put("code", behavior.errorCode).put("message", "STT backend crashed")
                            .put("retryable", behavior.errorRetryable));
                    events.add("error-sent");
                    if (behavior.closeAfterError) {
                        sendFrame(out, 0x8, new byte[] {0x03, (byte) 0xF3});
                        events.add("server-close");
                        return;
                    }
                    continue;
                }
                if (behavior.partialEveryFrames > 0 && frames % behavior.partialEveryFrames == 0
                        && partialIdx < behavior.partials.length) {
                    String text = behavior.partials[partialIdx++];
                    sendText(out, new JSONObject().put("type", "partial").put("session_id", sessionId)
                            .put("stage", "stt").put("text", text).put("is_stable", false));
                }
                continue;
            }
            if (f.opcode != 0x1) {
                violations.add("unexpected opcode " + f.opcode);
                continue;
            }
            String text = new String(f.payload, StandardCharsets.UTF_8);
            receivedText.add(text);
            JSONObject msg = new JSONObject(text);
            String type = msg.getString("type");
            events.add(type);
            switch (type) {
                case "start":
                    sessionId = msg.getString("session_id");
                    starts.add(msg);
                    if (behavior.readyDelayMs > 0) {
                        Thread.sleep(behavior.readyDelayMs);
                    }
                    sendText(out, new JSONObject().put("type", "ready").put("session_id", sessionId)
                            .put("mode", behavior.mode));
                    if (behavior.pingAfterReady) {
                        sendFrame(out, 0x9, "hi".getBytes(StandardCharsets.UTF_8));
                    }
                    break;
                case "stop":
                    if (conn <= behavior.dropOnStopConnections) {
                        events.add("dropped-on-stop");
                        socket.close();
                        return;
                    }
                    sendText(out, new JSONObject().put("type", "processing").put("session_id", sessionId)
                            .put("mode", behavior.mode));
                    Thread.sleep(behavior.processingDelayMs);
                    if (conn <= behavior.noFinalOnConnections) {
                        events.add("final-withheld");
                        break;
                    }
                    for (int i = 0; i < behavior.processingPartials; i++) {
                        Thread.sleep(behavior.processingPartialIntervalMs);
                        sendText(out, new JSONObject().put("type", "partial").put("session_id", sessionId)
                                .put("stage", "llm").put("text", "cleaning " + i).put("is_stable", false));
                    }
                    sendText(out, new JSONObject().put("type", "partial").put("session_id", sessionId)
                            .put("stage", "llm").put("text", "I was thinking we should ship").put("is_stable", false));
                    JSONObject fin = new JSONObject().put("type", "final").put("session_id", sessionId)
                            .put("mode", behavior.mode).put("raw_transcript", behavior.rawTranscript)
                            .put("text", behavior.finalText)
                            .put("metrics", new JSONObject().put("audio_duration_ms", frames * 80));
                    sendText(out, fin);
                    break;
                case "cancel":
                    break;
                default:
                    violations.add("unknown client message " + type);
            }
        }
    }

    // --- framing ------------------------------------------------------------------------------

    static final class Frame {
        int opcode;
        byte[] payload;
    }

    private Frame readFrame(InputStream in) throws IOException {
        int b0 = in.read();
        if (b0 < 0) {
            return null;
        }
        int b1 = in.read();
        if (b1 < 0) {
            return null;
        }
        if ((b1 & 0x80) == 0) {
            violations.add("client frame not masked");
        }
        long len = b1 & 0x7F;
        if (len == 126) {
            len = (in.read() << 8) | in.read();
        } else if (len == 127) {
            len = 0;
            for (int i = 0; i < 8; i++) {
                len = (len << 8) | in.read();
            }
        }
        byte[] mask = new byte[4];
        readFully(in, mask);
        byte[] payload = new byte[(int) len];
        readFully(in, payload);
        for (int i = 0; i < payload.length; i++) {
            payload[i] ^= mask[i & 3];
        }
        Frame f = new Frame();
        f.opcode = b0 & 0x0F;
        f.payload = payload;
        return f;
    }

    private static void readFully(InputStream in, byte[] buf) throws IOException {
        int off = 0;
        while (off < buf.length) {
            int n = in.read(buf, off, buf.length - off);
            if (n < 0) {
                throw new IOException("eof");
            }
            off += n;
        }
    }

    private void sendText(OutputStream out, JSONObject json) throws IOException {
        sendFrame(out, 0x1, json.toString().getBytes(StandardCharsets.UTF_8));
    }

    static synchronized void sendFrame(OutputStream out, int opcode, byte[] payload) throws IOException {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        b.write(0x80 | opcode);
        if (payload.length < 126) {
            b.write(payload.length);
        } else if (payload.length <= 0xFFFF) {
            b.write(126);
            b.write(payload.length >> 8);
            b.write(payload.length & 0xFF);
        } else {
            b.write(127);
            for (int i = 7; i >= 0; i--) {
                b.write((int) (((long) payload.length >> (8 * i)) & 0xFF));
            }
        }
        b.write(payload);
        out.write(b.toByteArray());
        out.flush();
    }

    private static void writeHttp(OutputStream out, int status, String body, boolean chunked) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        StringBuilder sb = new StringBuilder("HTTP/1.1 ").append(status).append(" X\r\n")
                .append("Content-Type: application/json\r\nConnection: close\r\n");
        if (chunked) {
            sb.append("Transfer-Encoding: chunked\r\n\r\n");
            out.write(sb.toString().getBytes(StandardCharsets.ISO_8859_1));
            int half = bytes.length / 2;
            writeChunk(out, bytes, 0, half);
            writeChunk(out, bytes, half, bytes.length - half);
            out.write("0\r\n\r\n".getBytes(StandardCharsets.ISO_8859_1));
        } else {
            sb.append("Content-Length: ").append(bytes.length).append("\r\n\r\n");
            out.write(sb.toString().getBytes(StandardCharsets.ISO_8859_1));
            out.write(bytes);
        }
        out.flush();
    }

    private static void writeChunk(OutputStream out, byte[] b, int off, int len) throws IOException {
        out.write((Integer.toHexString(len) + "\r\n").getBytes(StandardCharsets.ISO_8859_1));
        out.write(b, off, len);
        out.write("\r\n".getBytes(StandardCharsets.ISO_8859_1));
    }

    private static String readLine(InputStream in) throws IOException {
        StringBuilder sb = new StringBuilder();
        int c;
        while ((c = in.read()) != -1) {
            if (c == '\n') {
                int l = sb.length();
                if (l > 0 && sb.charAt(l - 1) == '\r') {
                    sb.setLength(l - 1);
                }
                return sb.toString();
            }
            sb.append((char) c);
        }
        return sb.length() == 0 ? null : sb.toString();
    }
}
