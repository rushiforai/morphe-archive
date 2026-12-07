package io.github.luckylunch6727.twitch.extension.danmaku;

import android.util.Base64;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Locale;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

import io.github.luckylunch6727.twitch.extension.shared.Logger;

/**
 * Read-only, anonymous Twitch chat client over WebSocket (wss://irc-ws.chat.twitch.tv:443).
 * <p>
 * Implements only what is needed: the WebSocket handshake, text/ping/pong/close frames,
 * IRC PING/PONG, and PRIVMSG parsing. It never sends chat messages and needs no account.
 * Reconnects with an increasing delay until {@link #close()} is called.
 */
final class TwitchIrcClient {
    interface Listener {
        /** Called on the client thread for every chat message. */
        void onChatMessage(String text);
    }

    private static final String HOST = "irc-ws.chat.twitch.tv";
    private static final int PORT = 443;
    private static final int CONNECT_TIMEOUT_MS = 15_000;
    /** Twitch sends a PING about every 5 minutes, so no data for this long means the connection is dead. */
    private static final int READ_TIMEOUT_MS = 6 * 60_000;
    private static final long MIN_RETRY_MS = 2_000;
    private static final long MAX_RETRY_MS = 60_000;
    /** A connection that lasted this long resets the retry delay. */
    private static final long STABLE_CONNECTION_MS = 30_000;
    private static final int MAX_FRAME_BYTES = 1 << 20;

    private static final SecureRandom RANDOM = new SecureRandom();

    private final String channel;
    private final Listener listener;
    private final Thread thread;

    private volatile boolean closed;
    private volatile Socket socket;
    private OutputStream output;

    TwitchIrcClient(String channel, Listener listener) {
        this.channel = channel.toLowerCase(Locale.ROOT);
        this.listener = listener;
        this.thread = new Thread(this::run, "MorpheTwitch-Danmaku-" + this.channel);
        this.thread.setDaemon(true);
    }

    String getChannel() {
        return channel;
    }

    void start() {
        thread.start();
    }

    /**
     * Disconnects and stops reconnecting. Safe to call from any thread, more than once.
     * Closing a TLS socket sends data, which Android does not allow on the main thread,
     * so the socket is closed on a short-lived background thread.
     */
    void close() {
        closed = true;
        thread.interrupt();
        Thread closer = new Thread(this::closeSocket, "MorpheTwitch-Danmaku-close");
        closer.setDaemon(true);
        closer.start();
    }

    private void run() {
        long retryDelay = MIN_RETRY_MS;
        while (!closed) {
            long started = System.currentTimeMillis();
            try {
                session();
            } catch (Throwable t) {
                if (!closed) Logger.w("Danmaku chat disconnected from #" + channel + ": " + t);
            } finally {
                closeSocket();
            }
            if (closed) break;

            if (System.currentTimeMillis() - started > STABLE_CONNECTION_MS) retryDelay = MIN_RETRY_MS;
            try {
                Thread.sleep(retryDelay);
            } catch (InterruptedException e) {
                break;
            }
            retryDelay = Math.min(retryDelay * 2, MAX_RETRY_MS);
        }
    }

    private void session() throws IOException {
        Socket plain = new Socket();
        socket = plain;
        plain.connect(new InetSocketAddress(HOST, PORT), CONNECT_TIMEOUT_MS);
        SSLSocket ssl = (SSLSocket) ((SSLSocketFactory) SSLSocketFactory.getDefault())
                .createSocket(plain, HOST, PORT, true);
        socket = ssl;
        ssl.setSoTimeout(READ_TIMEOUT_MS);
        ssl.startHandshake();
        if (closed) return;

        InputStream rawInput = ssl.getInputStream();
        output = ssl.getOutputStream();

        handshake(rawInput);
        DataInputStream input = new DataInputStream(rawInput);

        // Anonymous login. Any "justinfan" + number nick is accepted with any password.
        sendText("PASS SCHMOOPIIE");
        sendText("NICK justinfan" + (10000 + RANDOM.nextInt(89999)));
        sendText("JOIN #" + channel);

        ByteArrayOutputStream message = new ByteArrayOutputStream();
        while (!closed) {
            int first = input.readUnsignedByte();
            int second = input.readUnsignedByte();
            boolean fin = (first & 0x80) != 0;
            int opcode = first & 0x0F;
            boolean masked = (second & 0x80) != 0;
            long length = second & 0x7F;
            if (length == 126) {
                length = input.readUnsignedShort();
            } else if (length == 127) {
                length = input.readLong();
            }
            if (length < 0 || length > MAX_FRAME_BYTES) throw new IOException("Frame too large: " + length);

            byte[] mask = null;
            if (masked) {
                mask = new byte[4];
                input.readFully(mask);
            }
            byte[] payload = new byte[(int) length];
            input.readFully(payload);
            if (mask != null) {
                for (int i = 0; i < payload.length; i++) payload[i] ^= mask[i % 4];
            }

            switch (opcode) {
                case 0x0: // Continuation.
                case 0x1: // Text.
                    message.write(payload, 0, payload.length);
                    if (message.size() > MAX_FRAME_BYTES) throw new IOException("Message too large");
                    if (fin) {
                        handleText(new String(message.toByteArray(), StandardCharsets.UTF_8));
                        message.reset();
                    }
                    break;
                case 0x8: // Close.
                    sendFrame(0x8, new byte[0]);
                    throw new EOFException("Closed by server");
                case 0x9: // Ping.
                    sendFrame(0xA, payload);
                    break;
                default: // Pong and binary frames are ignored.
                    break;
            }
        }
    }

    private void handshake(InputStream input) throws IOException {
        byte[] keyBytes = new byte[16];
        RANDOM.nextBytes(keyBytes);
        String key = Base64.encodeToString(keyBytes, Base64.NO_WRAP);
        String request = "GET / HTTP/1.1\r\n"
                + "Host: " + HOST + "\r\n"
                + "Upgrade: websocket\r\n"
                + "Connection: Upgrade\r\n"
                + "Sec-WebSocket-Key: " + key + "\r\n"
                + "Sec-WebSocket-Version: 13\r\n"
                + "Sec-WebSocket-Protocol: irc\r\n"
                + "\r\n";
        synchronized (this) {
            output.write(request.getBytes(StandardCharsets.US_ASCII));
            output.flush();
        }

        // Read the response headers, up to the empty line.
        ByteArrayOutputStream headers = new ByteArrayOutputStream();
        int matched = 0;
        while (matched < 4) {
            int b = input.read();
            if (b < 0) throw new EOFException("Handshake ended early");
            headers.write(b);
            if (headers.size() > 16 * 1024) throw new IOException("Handshake response too large");
            matched = (b == (matched % 2 == 0 ? '\r' : '\n')) ? matched + 1 : (b == '\r' ? 1 : 0);
        }
        String statusLine = headers.toString("US-ASCII").split("\r\n", 2)[0];
        if (!statusLine.contains(" 101")) throw new IOException("Handshake failed: " + statusLine);
    }

    private void handleText(String text) throws IOException {
        for (String line : text.split("\r\n")) {
            if (line.isEmpty()) continue;
            if (line.startsWith("PING")) {
                sendText("PONG" + line.substring(4));
                continue;
            }
            if (line.startsWith(":tmi.twitch.tv RECONNECT")) {
                throw new EOFException("Server asked to reconnect");
            }
            String chatMessage = parsePrivmsg(line);
            if (chatMessage != null && !chatMessage.isEmpty()) {
                try {
                    listener.onChatMessage(chatMessage);
                } catch (Throwable t) {
                    Logger.e("Danmaku listener failed", t);
                }
            }
        }
    }

    /**
     * @return The text of a chat message line, such as
     * {@code :nick!nick@nick.tmi.twitch.tv PRIVMSG #channel :hello}, or null for other lines.
     */
    static String parsePrivmsg(String line) {
        int start = 0;
        if (line.startsWith("@")) { // Tags, only present if requested.
            start = line.indexOf(' ');
            if (start < 0) return null;
            start++;
        }
        int command = line.indexOf(" PRIVMSG ", start);
        if (command < 0) return null;
        int text = line.indexOf(" :", command + 9);
        if (text < 0) return null;
        String message = line.substring(text + 2);

        // "/me" messages: \u0001ACTION text\u0001
        if (message.startsWith("\u0001ACTION ")) {
            message = message.substring(8);
            if (message.endsWith("\u0001")) message = message.substring(0, message.length() - 1);
        }
        return message.trim();
    }

    private void sendText(String text) throws IOException {
        sendFrame(0x1, (text + "\r\n").getBytes(StandardCharsets.UTF_8));
    }

    /** Client frames must be masked. */
    private synchronized void sendFrame(int opcode, byte[] payload) throws IOException {
        OutputStream out = output;
        if (out == null) return;
        ByteArrayOutputStream frame = new ByteArrayOutputStream(payload.length + 14);
        frame.write(0x80 | opcode);
        if (payload.length < 126) {
            frame.write(0x80 | payload.length);
        } else if (payload.length <= 0xFFFF) {
            frame.write(0x80 | 126);
            frame.write(payload.length >>> 8);
            frame.write(payload.length & 0xFF);
        } else {
            frame.write(0x80 | 127);
            long length = payload.length;
            for (int i = 7; i >= 0; i--) frame.write((int) (length >>> (8 * i)) & 0xFF);
        }
        byte[] mask = new byte[4];
        RANDOM.nextBytes(mask);
        frame.write(mask, 0, 4);
        for (int i = 0; i < payload.length; i++) frame.write(payload[i] ^ mask[i % 4]);
        out.write(frame.toByteArray());
        out.flush();
    }

    private void closeSocket() {
        Socket s = socket;
        socket = null;
        if (s != null) {
            try {
                s.close();
            } catch (IOException ignored) {
            }
        }
    }
}
