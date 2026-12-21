/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex Music patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 *
 * Discord status. Written for Nyandex from Discord's gateway protocol; the reconnect rules and the
 * presence rate limit follow what Kizzy (https://github.com/dead8309/Kizzy, GPL-3.0), Metrolist
 * (https://github.com/mostafaalagamy/Metrolist, GPL-3.0) and Morphe (https://github.com/MorpheApp/morphe-patches,
 * GPL-3.0) do. The OAuth identify is adapted from Morphe; see NOTICE.
 */

package app.nyandex.extension.yandexmusic.discord;

import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

/**
 * A minimal WebSocket client (RFC 6455) for the Discord gateway: TLS with host name
 * verification, text and binary messages, ping/pong and close. {@link #run} blocks, so it runs on
 * its own thread; {@link #send} and {@link #close} may be called from any thread. Plain Java,
 * so the unit tests can drive it against a local server.
 */
final class DiscordWebSocket {
    interface Listener {
        void onOpen();

        void onText(String text);

        void onBinary(byte[] data);

        /** Called once, when the connection ends for any reason; 1006 when it just broke. */
        void onClosed(int code, String reason);
    }

    static final int OPCODE_CONTINUATION = 0x0;
    static final int OPCODE_TEXT = 0x1;
    static final int OPCODE_BINARY = 0x2;
    static final int OPCODE_CLOSE = 0x8;
    static final int OPCODE_PING = 0x9;
    static final int OPCODE_PONG = 0xA;
    static final int CLOSE_ABNORMAL = 1006;
    /** A READY of a large account, uncompressed, stays well below this. */
    static final int MAX_MESSAGE_BYTES = 64 * 1024 * 1024;
    private static final int CONNECT_TIMEOUT_MS = 15_000;
    private static final String GUID = "258EAFA5-E914-47DA-95CA-C5AB0DC85B11";

    private final String url;
    private final Listener listener;
    private final SecureRandom random = new SecureRandom();
    private final AtomicBoolean reported = new AtomicBoolean();
    private final Object writeLock = new Object();
    private volatile Socket socket;
    private volatile OutputStream output;
    private volatile boolean closing;
    private int closeCode = CLOSE_ABNORMAL;
    private String closeReason = "";

    DiscordWebSocket(String url, Listener listener) {
        this.url = url;
        this.listener = listener;
    }

    /** Connect, then read until the connection ends. Always ends with one onClosed. */
    void run() {
        try {
            URI uri = new URI(url);
            boolean tls = "wss".equalsIgnoreCase(uri.getScheme());
            String host = uri.getHost();
            int port = uri.getPort() > 0 ? uri.getPort() : (tls ? 443 : 80);
            Socket connected = open(host, port, tls);
            socket = connected;
            if (closing) throw new IOException("closed");
            InputStream input = connected.getInputStream();
            output = connected.getOutputStream();
            handshake(uri, host, port, tls, input);
            connected.setSoTimeout(0);
            listener.onOpen();
            readLoop(input);
        } catch (Throwable throwable) {
            if (!closing) {
                closeCode = CLOSE_ABNORMAL;
                closeReason = throwable.getClass().getSimpleName();
            }
        } finally {
            closeSocket();
            report();
        }
    }

    /** A connected socket; TLS sockets are verified against the host name. */
    Socket open(String host, int port, boolean tls) throws IOException {
        Socket plain = new Socket();
        plain.connect(new InetSocketAddress(host, port), CONNECT_TIMEOUT_MS);
        plain.setSoTimeout(CONNECT_TIMEOUT_MS);
        if (!tls) return plain;
        SSLSocketFactory factory = (SSLSocketFactory) SSLSocketFactory.getDefault();
        SSLSocket secure = (SSLSocket) factory.createSocket(plain, host, port, true);
        try {
            SSLParameters parameters = secure.getSSLParameters();
            parameters.setEndpointIdentificationAlgorithm("HTTPS");
            secure.setSSLParameters(parameters);
        } catch (Throwable ignored) {
            // Older Android: the explicit check below still runs.
        }
        secure.startHandshake();
        if (!HttpsURLConnection.getDefaultHostnameVerifier().verify(host, secure.getSession())) {
            secure.close();
            throw new IOException("TLS certificate does not match " + host);
        }
        return secure;
    }

    private void handshake(URI uri, String host, int port, boolean tls, InputStream input) throws Exception {
        byte[] nonce = new byte[16];
        random.nextBytes(nonce);
        String key = DiscordCore.base64(nonce);
        String path = uri.getRawPath() == null || uri.getRawPath().isEmpty() ? "/" : uri.getRawPath();
        if (uri.getRawQuery() != null) path += "?" + uri.getRawQuery();
        boolean defaultPort = port == (tls ? 443 : 80);
        String request = "GET " + path + " HTTP/1.1\r\n"
                + "Host: " + host + (defaultPort ? "" : ":" + port) + "\r\n"
                + "Upgrade: websocket\r\n"
                + "Connection: Upgrade\r\n"
                + "Sec-WebSocket-Key: " + key + "\r\n"
                + "Sec-WebSocket-Version: 13\r\n"
                + "User-Agent: " + DiscordCore.CLIENT_NAME + "\r\n"
                + "\r\n";
        synchronized (writeLock) {
            output.write(request.getBytes(StandardCharsets.US_ASCII));
            output.flush();
        }

        String status = readLine(input);
        if (!status.startsWith("HTTP/1.1 101")) throw new IOException("Handshake refused: " + status);
        String accept = null;
        while (true) {
            String line = readLine(input);
            if (line.isEmpty()) break;
            int colon = line.indexOf(':');
            if (colon > 0 && line.substring(0, colon).trim().toLowerCase(Locale.ROOT).equals("sec-websocket-accept")) {
                accept = line.substring(colon + 1).trim();
            }
        }
        if (!acceptKey(key).equals(accept)) throw new IOException("Bad Sec-WebSocket-Accept");
    }

    static String acceptKey(String key) throws Exception {
        MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
        return DiscordCore.base64(sha1.digest((key + GUID).getBytes(StandardCharsets.US_ASCII)));
    }

    private static String readLine(InputStream input) throws IOException {
        StringBuilder line = new StringBuilder();
        while (true) {
            int c = input.read();
            if (c < 0) throw new EOFException("end of stream in headers");
            if (c == '\n') break;
            if (c != '\r') line.append((char) c);
            if (line.length() > 8192) throw new IOException("header line too long");
        }
        return line.toString();
    }

    private void readLoop(InputStream input) throws IOException {
        ByteArrayOutputStream message = new ByteArrayOutputStream();
        int messageOpcode = -1;
        while (true) {
            int b0 = input.read();
            if (b0 < 0) throw new EOFException("end of stream");
            int b1 = readByte(input);
            boolean fin = (b0 & 0x80) != 0;
            int opcode = b0 & 0x0F;
            boolean masked = (b1 & 0x80) != 0;
            long length = b1 & 0x7F;
            if (length == 126) {
                length = ((long) readByte(input) << 8) | readByte(input);
            } else if (length == 127) {
                length = 0;
                for (int i = 0; i < 8; i++) length = (length << 8) | readByte(input);
            }
            if (length < 0 || length > MAX_MESSAGE_BYTES) throw new IOException("frame too large");
            byte[] mask = masked ? readFully(input, 4) : null;
            byte[] payload = readFully(input, (int) length);
            if (mask != null) {
                for (int i = 0; i < payload.length; i++) payload[i] ^= mask[i & 3];
            }

            switch (opcode) {
                case OPCODE_PING:
                    sendFrame(OPCODE_PONG, payload);
                    break;
                case OPCODE_PONG:
                    break;
                case OPCODE_CLOSE: {
                    int code = payload.length >= 2 ? ((payload[0] & 0xFF) << 8) | (payload[1] & 0xFF) : 1005;
                    String reason = payload.length > 2
                            ? new String(payload, 2, payload.length - 2, StandardCharsets.UTF_8) : "";
                    if (!closing) {
                        closeCode = code;
                        closeReason = reason;
                        closing = true;
                        try {
                            sendFrame(OPCODE_CLOSE, closePayload(code));
                        } catch (IOException ignored) {
                        }
                    }
                    return;
                }
                case OPCODE_TEXT:
                case OPCODE_BINARY:
                    message.reset();
                    messageOpcode = opcode;
                    // fall through
                case OPCODE_CONTINUATION:
                    if (messageOpcode < 0) throw new IOException("continuation without a message");
                    if (message.size() + payload.length > MAX_MESSAGE_BYTES) throw new IOException("message too large");
                    message.write(payload, 0, payload.length);
                    if (fin) {
                        byte[] data = message.toByteArray();
                        message.reset();
                        if (messageOpcode == OPCODE_TEXT) {
                            listener.onText(new String(data, StandardCharsets.UTF_8));
                        } else {
                            listener.onBinary(data);
                        }
                        messageOpcode = -1;
                    }
                    break;
                default:
                    throw new IOException("unknown opcode " + opcode);
            }
        }
    }

    private static int readByte(InputStream input) throws IOException {
        int b = input.read();
        if (b < 0) throw new EOFException("end of stream in frame");
        return b;
    }

    private static byte[] readFully(InputStream input, int length) throws IOException {
        byte[] data = new byte[length];
        int offset = 0;
        while (offset < length) {
            int count = input.read(data, offset, length - offset);
            if (count < 0) throw new EOFException("end of stream in frame");
            offset += count;
        }
        return data;
    }

    /** Send a text message. Returns false when the connection is not open. */
    boolean send(String text) {
        try {
            sendFrame(OPCODE_TEXT, text.getBytes(StandardCharsets.UTF_8));
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    /** Close with a code; onClosed reports this code. */
    void close(int code, String reason) {
        if (closing) return;
        closeCode = code;
        closeReason = reason == null ? "" : reason;
        closing = true;
        try {
            sendFrame(OPCODE_CLOSE, closePayload(code));
        } catch (IOException ignored) {
        }
        closeSocket();
    }

    private static byte[] closePayload(int code) {
        return new byte[]{(byte) (code >> 8), (byte) code};
    }

    private void sendFrame(int opcode, byte[] payload) throws IOException {
        OutputStream out = output;
        if (out == null) throw new IOException("not connected");
        byte[] frame = encodeFrame(opcode, payload, random);
        synchronized (writeLock) {
            out.write(frame);
            out.flush();
        }
    }

    /** A single final frame, masked as a client must. */
    static byte[] encodeFrame(int opcode, byte[] payload, SecureRandom random) {
        int length = payload.length;
        int header = length < 126 ? 2 : (length <= 0xFFFF ? 4 : 10);
        byte[] frame = new byte[header + 4 + length];
        frame[0] = (byte) (0x80 | opcode);
        if (length < 126) {
            frame[1] = (byte) (0x80 | length);
        } else if (length <= 0xFFFF) {
            frame[1] = (byte) (0x80 | 126);
            frame[2] = (byte) (length >> 8);
            frame[3] = (byte) length;
        } else {
            frame[1] = (byte) (0x80 | 127);
            for (int i = 0; i < 8; i++) frame[2 + i] = (byte) ((long) length >> (56 - 8 * i));
        }
        byte[] mask = new byte[4];
        random.nextBytes(mask);
        System.arraycopy(mask, 0, frame, header, 4);
        for (int i = 0; i < length; i++) frame[header + 4 + i] = (byte) (payload[i] ^ mask[i & 3]);
        return frame;
    }

    private void closeSocket() {
        Socket current = socket;
        if (current != null) {
            try {
                current.close();
            } catch (IOException ignored) {
            }
        }
    }

    private void report() {
        if (reported.compareAndSet(false, true)) listener.onClosed(closeCode, closeReason);
    }
}
