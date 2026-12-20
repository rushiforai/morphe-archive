package io.github.sabopura.violatv.playback;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.ArrayDeque;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Pattern;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SNIHostName;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLPeerUnverifiedException;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

import io.github.sabopura.violatv.core.Guard;

/**
 * Pure-Java cloud speech recognition clients for Deepgram Nova-3 (real-time RFC 6455 WSS streaming
 * plus pre-recorded WAV REST for 30s recap) and OpenAI gpt-4o-mini-transcribe (VAD-chunked HTTPS
 * multipart WAV plus 30s recap). Keeps zero third-party dependencies so ViolaTV's G0 namespace
 * stays clean, and enforces explicit timeouts on every socket and HTTP connection (gate SITES).
 */
final class CloudAsr {
    static final String DEEPGRAM_WSS = "wss://api.deepgram.com/v1/listen";
    static final String DEEPGRAM_HTTPS = "https://api.deepgram.com/v1/listen";
    static final String OPENAI_HTTPS = "https://api.openai.com/v1/audio/transcriptions";

    private static final int CONNECT_TIMEOUT_MS = 10_000;
    private static final int READ_TIMEOUT_MS = 25_000;
    private static final int WS_READ_TIMEOUT_MS = 15_000;
    private static final Pattern DNS_HOST = Pattern.compile("^(?=.*[A-Za-z])[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*$");
    static long keepAliveMs = 7_000L;
    static long initialBackoffMs = 2_000L;

    interface Callback {
        void onState(int state, String detail);
        void onCaption(String text, boolean isFinal, long seq);
        void onRecap(String text, long durationMs, String error);
    }

    private final Callback callback;
    private final String provider;
    private final String apiKey;
    private volatile String language;

    private final AudioChunker chunker = new AudioChunker(30);
    private final ArrayDeque<byte[]> wsQueue = new ArrayDeque<>(48);
    private final ArrayDeque<float[]> openaiQueue = new ArrayDeque<>(4);
    private final Object queueLock = new Object();
    private final AtomicLong seq = new AtomicLong(0L);

    private volatile boolean running;
    private volatile boolean recapRequested;
    private volatile Socket wsSocket;

    CloudAsr(String provider, String apiKey, String language, Callback callback) {
        this.provider = provider;
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.language = (language == null || language.isEmpty()) ? "auto" : language;
        this.callback = callback;
        this.chunker.setEmitPartials(false);
    }

    void start() {
        if (apiKey.isEmpty()) {
            callback.onState(LocalAsrService.STATE_ERROR, "API_KEY_MISSING");
            return;
        }
        running = true;
        if (AsrClient.SVC_DEEPGRAM.equals(provider)) {
            Thread t = new Thread(this::runDeepgramLoop, "ViolaTV deepgram-ws");
            t.setDaemon(true);
            t.start();
        } else {
            callback.onState(LocalAsrService.STATE_RUNNING, "openai");
            Thread t = new Thread(this::runOpenAiLoop, "ViolaTV openai-asr");
            t.setDaemon(true);
            t.start();
        }
    }

    void updateLanguage(String lang) {
        String next = (lang == null || lang.isEmpty()) ? "auto" : lang;
        if (!next.equals(this.language)) {
            this.language = next;
            closeSocketQuietly();
        }
    }

    void offerPcm(byte[] pcm) {
        if (!running || pcm == null || pcm.length == 0) return;
        List<AudioChunker.Chunk> chunks = chunker.feedPcm16Le(pcm, pcm.length);
        if (AsrClient.SVC_DEEPGRAM.equals(provider)) {
            synchronized (queueLock) {
                while (wsQueue.size() >= 48) wsQueue.removeFirst();
                wsQueue.addLast(pcm);
                queueLock.notifyAll();
            }
        } else if (!chunks.isEmpty()) {
            synchronized (queueLock) {
                for (AudioChunker.Chunk c : chunks) {
                    if (c.isFinal) {
                        while (openaiQueue.size() >= 3) openaiQueue.removeFirst();
                        openaiQueue.addLast(c.samples);
                    }
                }
                queueLock.notifyAll();
            }
        }
    }

    void resetStream() {
        chunker.reset();
        synchronized (queueLock) {
            wsQueue.clear();
            openaiQueue.clear();
        }
    }

    void requestRecap30s() {
        if (!running) return;
        if (AsrClient.SVC_DEEPGRAM.equals(provider)) {
            Thread t = new Thread(this::runDeepgramRecap, "ViolaTV deepgram-recap");
            t.setDaemon(true);
            t.start();
        } else {
            synchronized (queueLock) {
                recapRequested = true;
                queueLock.notifyAll();
            }
        }
    }

    void stop() {
        running = false;
        closeSocketQuietly();
        synchronized (queueLock) {
            wsQueue.clear();
            openaiQueue.clear();
            queueLock.notifyAll();
        }
    }

    private void closeSocketQuietly() {
        Socket s = wsSocket;
        wsSocket = null;
        closeQuietly(s);
    }

    static void closeQuietly(Socket s) {
        if (s != null) {
            try {
                s.close();
            } catch (IOException ignored) {
                // Closing a failed or retiring socket must not mask the caller's exception.
            }
        }
    }

    // ---- Deepgram Nova-3 real-time WebSocket ----

    private void runDeepgramLoop() {
        long backoff = initialBackoffMs;
        while (running) {
            Socket sock = null;
            try {
                String path = deepgramQuery(true);
                sock = openWebSocket("api.deepgram.com", 443, path, "Token " + apiKey);
                wsSocket = sock;
                backoff = initialBackoffMs;
                callback.onState(LocalAsrService.STATE_RUNNING, "deepgram");

                final Socket activeSock = sock;
                final OutputStream out = activeSock.getOutputStream();
                Thread writer = new Thread(() -> writeDeepgramFrames(activeSock, out), "ViolaTV deepgram-tx");
                writer.setDaemon(true);
                writer.start();

                readWebSocketMessages(activeSock.getInputStream());
            } catch (Throwable error) {
                if (running) {
                    String msg = error.getMessage() != null ? error.getMessage() : error.getClass().getSimpleName();
                    Log.w(Guard.TAG, "Deepgram WS error: " + msg);
                    if (msg.contains("401") || msg.contains("403")) {
                        callback.onState(LocalAsrService.STATE_ERROR, "AUTH_ERROR");
                        return;
                    }
                }
            } finally {
                closeQuietly(sock);
                if (wsSocket == sock) wsSocket = null;
            }
            if (!running) break;
            if (!sleepQuietly(backoff)) break;
            backoff = Math.min(20_000L, backoff * 2L);
        }
    }

    static boolean sleepQuietly(long ms) {
        try {
            Thread.sleep(ms);
            return true;
        } catch (InterruptedException e) {
            return false;
        }
    }

    private void writeDeepgramFrames(Socket sock, OutputStream out) {
        SecureRandom rng = new SecureRandom();
        long lastSend = System.nanoTime() / 1_000_000L;
        try {
            while (running && wsSocket == sock && !sock.isClosed()) {
                byte[] pcm;
                synchronized (queueLock) {
                    while (running && wsSocket == sock && wsQueue.isEmpty()) {
                        long wait = keepAliveMs - ((System.nanoTime() / 1_000_000L) - lastSend);
                        if (wait <= 0L) break;
                        if (!AsrClient.waitLocked(queueLock, Math.min(wait, 500L))) return;
                    }
                    if (!running || wsSocket != sock) break;
                    pcm = wsQueue.pollFirst();
                }
                if (pcm != null && pcm.length > 0) {
                    writeWsFrame(out, 0x2, pcm, rng);
                    lastSend = System.nanoTime() / 1_000_000L;
                } else if ((System.nanoTime() / 1_000_000L) - lastSend >= keepAliveMs) {
                    writeWsFrame(out, 0x1, "{\"type\":\"KeepAlive\"}".getBytes(StandardCharsets.UTF_8), rng);
                    lastSend = System.nanoTime() / 1_000_000L;
                }
            }
        } catch (IOException ignored) {
        }
    }

    void readWebSocketMessages(InputStream rawIn) throws IOException {
        DataInputStream in = new DataInputStream(new BufferedInputStream(rawIn));
        while (running) {
            int b0 = in.read();
            if (b0 < 0) break;
            int b1 = in.read();
            if (b1 < 0) break;
            int opcode = b0 & 0x0F;
            boolean masked = (b1 & 0x80) != 0;
            long len = b1 & 0x7F;
            if (len == 126) {
                len = in.readUnsignedShort();
            } else if (len == 127) {
                len = in.readLong();
            }
            if (len < 0 || len > 4 * 1024 * 1024) throw new IOException("WS frame too large");
            byte[] mask = null;
            if (masked) {
                mask = new byte[4];
                in.readFully(mask);
            }
            byte[] payload = new byte[(int) len];
            in.readFully(payload);
            if (masked) {
                for (int i = 0; i < payload.length; i++) payload[i] ^= mask[i & 3];
            }
            if (opcode == 0x8) break; // Close
            if (opcode == 0x1) {
                String json = new String(payload, StandardCharsets.UTF_8);
                String text = parseDeepgramFinal(json);
                if (!text.isEmpty()) {
                    callback.onCaption(text, true, seq.incrementAndGet());
                }
            }
        }
    }

    private void runDeepgramRecap() {
        float[] samples = chunker.snapshotRecap(30);
        if (samples.length == 0) {
            callback.onRecap("", 0L, "NO_AUDIO");
            return;
        }
        long audioMs = (samples.length * 1000L) / AudioChunker.SAMPLE_RATE;
        try {
            byte[] wav = encodeWav16k(samples);
            String query = deepgramQuery(false);
            HttpURLConnection conn = httpOpener.open(DEEPGRAM_HTTPS + query.substring("/v1/listen".length()));
            try {
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setRequestProperty("Authorization", "Token " + apiKey);
                conn.setRequestProperty("Content-Type", "audio/wav");
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(wav);
                }
                int code = conn.getResponseCode();
                if (code < 200 || code >= 300) {
                    callback.onRecap("", audioMs, "HTTP_" + code);
                    return;
                }
                String body = readStream(conn.getInputStream());
                String text = parseDeepgramPreRecorded(body);
                callback.onRecap(text, audioMs, "");
            } finally {
                conn.disconnect();
            }
        } catch (Throwable error) {
            callback.onRecap("", audioMs, "NETWORK");
        }
    }

    private String deepgramQuery(boolean streaming) throws IOException {
        String lang = language;
        String langParam = ("auto".equals(lang) || lang.isEmpty())
                ? "language=multi"
                : "language=" + URLEncoder.encode(lang, "UTF-8");
        if (streaming) {
            return "/v1/listen?model=nova-3&encoding=linear16&sample_rate=16000&channels=1&smart_format=true&endpointing=300&interim_results=false&" + langParam;
        }
        return "/v1/listen?model=nova-3&smart_format=true&" + langParam;
    }

    // ---- OpenAI gpt-4o-mini-transcribe HTTPS multipart ----

    private void runOpenAiLoop() {
        while (running) {
            boolean doRecap = false;
            float[] pcm = null;
            synchronized (queueLock) {
                while (running && !recapRequested && openaiQueue.isEmpty()) {
                    if (!AsrClient.waitLocked(queueLock, 250L)) return;
                }
                if (!running) return;
                if (recapRequested) {
                    doRecap = true;
                    recapRequested = false;
                } else {
                    pcm = openaiQueue.pollFirst();
                }
            }
            if (doRecap) {
                float[] samples = chunker.snapshotRecap(30);
                if (samples.length == 0) {
                    callback.onRecap("", 0L, "NO_AUDIO");
                } else {
                    long audioMs = (samples.length * 1000L) / AudioChunker.SAMPLE_RATE;
                    try {
                        String text = callOpenAi(samples);
                        callback.onRecap(text, audioMs, "");
                    } catch (Throwable error) {
                        callback.onRecap("", audioMs, "NETWORK");
                    }
                }
            } else if (pcm != null) {
                try {
                    String text = callOpenAi(pcm);
                    if (!text.isEmpty()) {
                        callback.onCaption(text, true, seq.incrementAndGet());
                    }
                } catch (Throwable error) {
                    String msg = error.getMessage() != null ? error.getMessage() : "";
                    if (msg.contains("401") || msg.contains("403")) {
                        callback.onState(LocalAsrService.STATE_ERROR, "AUTH_ERROR");
                        return;
                    }
                }
            }
        }
    }

    private String callOpenAi(float[] samples) throws IOException {
        byte[] wav = encodeWav16k(samples);
        String boundary = "----ViolaTVAsrBoundary" + System.nanoTime();
        HttpURLConnection conn = httpOpener.open(OPENAI_HTTPS);
        try {
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setRequestProperty("Authorization", "Bearer " + apiKey);
            conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);

            ByteArrayOutputStream body = new ByteArrayOutputStream(wav.length + 512);
            writeFormField(body, boundary, "model", "gpt-4o-mini-transcribe");
            writeFormField(body, boundary, "response_format", "json");
            String lang = language;
            if (lang != null && !lang.isEmpty() && !"auto".equals(lang)) {
                writeFormField(body, boundary, "language", lang);
            }
            body.write(("--" + boundary + "\r\n").getBytes(StandardCharsets.UTF_8));
            body.write("Content-Disposition: form-data; name=\"file\"; filename=\"audio.wav\"\r\n".getBytes(StandardCharsets.UTF_8));
            body.write("Content-Type: audio/wav\r\n\r\n".getBytes(StandardCharsets.UTF_8));
            body.write(wav);
            body.write(("\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));

            byte[] payload = body.toByteArray();
            conn.setFixedLengthStreamingMode(payload.length);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(payload);
            }
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                throw new IOException("HTTP " + code);
            }
            return parseOpenAiText(readStream(conn.getInputStream()));
        } finally {
            conn.disconnect();
        }
    }

    private static void writeFormField(OutputStream out, String boundary, String name, String value) throws IOException {
        String part = "--" + boundary + "\r\n"
                + "Content-Disposition: form-data; name=\"" + name + "\"\r\n\r\n"
                + value + "\r\n";
        out.write(part.getBytes(StandardCharsets.UTF_8));
    }

    // ---- Helpers (RFC 6455, WAV, JSON parsing) ----

    interface HttpOpener {
        HttpURLConnection open(String url) throws IOException;
    }

    interface SocketOpener {
        Socket open(String host, int port) throws IOException;
    }

    static HttpOpener httpOpener = CloudAsr::openHttp;
    static SocketOpener socketOpener = CloudAsr::openTlsSocket;

    static HttpURLConnection openHttp(String urlStr) throws IOException {
        HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
        conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
        conn.setReadTimeout(READ_TIMEOUT_MS);
        return conn;
    }

    static Socket openTlsSocket(String host, int port) throws IOException {
        SSLSocketFactory factory = (SSLSocketFactory) SSLSocketFactory.getDefault();
        SSLSocket sock = (SSLSocket) factory.createSocket();
        boolean verified = false;
        try {
            sock.connect(new InetSocketAddress(host, port), CONNECT_TIMEOUT_MS);
            sock.setSoTimeout(WS_READ_TIMEOUT_MS);
            SSLParameters params = sock.getSSLParameters();
            if (params == null) params = new SSLParameters();
            params.setEndpointIdentificationAlgorithm("HTTPS");
            if (DNS_HOST.matcher(host).matches()) {
                params.setServerNames(Collections.singletonList(new SNIHostName(host)));
            }
            sock.setSSLParameters(params);
            sock.startHandshake();
            if (!HttpsURLConnection.getDefaultHostnameVerifier().verify(host, sock.getSession())) {
                throw new SSLPeerUnverifiedException("Hostname verification failed for " + host);
            }
            verified = true;
            return sock;
        } finally {
            if (!verified) closeQuietly(sock);
        }
    }

    static Socket openWebSocket(String host, int port, String path, String authHeader) throws IOException {
        Socket sock = socketOpener.open(host, port);
        boolean upgraded = false;
        try {
            byte[] nonce = new byte[16];
            new SecureRandom().nextBytes(nonce);
            String key = Base64.getEncoder().encodeToString(nonce);

            String req = "GET " + path + " HTTP/1.1\r\n"
                    + "Host: " + host + "\r\n"
                    + "Upgrade: websocket\r\n"
                    + "Connection: Upgrade\r\n"
                    + "Sec-WebSocket-Key: " + key + "\r\n"
                    + "Sec-WebSocket-Version: 13\r\n"
                    + "Authorization: " + authHeader + "\r\n\r\n";
            OutputStream out = sock.getOutputStream();
            out.write(req.getBytes(StandardCharsets.UTF_8));
            out.flush();

            InputStream in = sock.getInputStream();
            String statusLine = readHttpHeaderBlock(in);
            if (!statusLine.contains(" 101 ")) {
                throw new IOException("WS handshake failed: " + statusLine);
            }
            upgraded = true;
            return sock;
        } finally {
            if (!upgraded) closeQuietly(sock);
        }
    }

    private static String readHttpHeaderBlock(InputStream in) throws IOException {
        ByteArrayOutputStream buf = new ByteArrayOutputStream(256);
        int state = 0;
        int c;
        while ((c = in.read()) >= 0) {
            buf.write(c);
            if (c == '\r' && (state == 0 || state == 2)) state++;
            else if (c == '\n' && (state == 1 || state == 3)) state++;
            else state = 0;
            if (state == 4) break;
            if (buf.size() > 16_384) throw new IOException("Header too large");
        }
        String all = new String(buf.toByteArray(), StandardCharsets.UTF_8);
        int nl = all.indexOf("\r\n");
        return nl > 0 ? all.substring(0, nl) : all;
    }

    static synchronized void writeWsFrame(OutputStream out, int opcode, byte[] payload, SecureRandom rng) throws IOException {
        byte[] mask = new byte[4];
        rng.nextBytes(mask);
        int len = payload.length;
        ByteArrayOutputStream frame = new ByteArrayOutputStream(len + 14);
        frame.write(0x80 | (opcode & 0x0F));
        if (len <= 125) {
            frame.write(0x80 | len);
        } else if (len <= 65535) {
            frame.write(0x80 | 126);
            frame.write((len >> 8) & 0xFF);
            frame.write(len & 0xFF);
        } else {
            frame.write(0x80 | 127);
            for (int shift = 56; shift >= 0; shift -= 8) {
                frame.write((int) (((long) len >> shift) & 0xFF));
            }
        }
        frame.write(mask);
        for (int i = 0; i < len; i++) {
            frame.write((payload[i] ^ mask[i & 3]) & 0xFF);
        }
        out.write(frame.toByteArray());
        out.flush();
    }

    static byte[] encodeWav16k(float[] samples) {
        int dataBytes = samples.length * 2;
        byte[] out = new byte[44 + dataBytes];
        // RIFF header
        out[0] = 'R'; out[1] = 'I'; out[2] = 'F'; out[3] = 'F';
        putLe32(out, 4, 36 + dataBytes);
        out[8] = 'W'; out[9] = 'A'; out[10] = 'V'; out[11] = 'E';
        out[12] = 'f'; out[13] = 'm'; out[14] = 't'; out[15] = ' ';
        putLe32(out, 16, 16);
        putLe16(out, 20, 1); // PCM
        putLe16(out, 22, 1); // mono
        putLe32(out, 24, AudioChunker.SAMPLE_RATE);
        putLe32(out, 28, AudioChunker.SAMPLE_RATE * 2);
        putLe16(out, 32, 2);
        putLe16(out, 34, 16);
        out[36] = 'd'; out[37] = 'a'; out[38] = 't'; out[39] = 'a';
        putLe32(out, 40, dataBytes);
        int pos = 44;
        for (float f : samples) {
            int s = Math.max(-32768, Math.min(32767, Math.round(f * 32767f)));
            out[pos++] = (byte) (s & 0xFF);
            out[pos++] = (byte) ((s >> 8) & 0xFF);
        }
        return out;
    }

    private static void putLe16(byte[] b, int off, int v) {
        b[off] = (byte) (v & 0xFF);
        b[off + 1] = (byte) ((v >> 8) & 0xFF);
    }

    private static void putLe32(byte[] b, int off, int v) {
        b[off] = (byte) (v & 0xFF);
        b[off + 1] = (byte) ((v >> 8) & 0xFF);
        b[off + 2] = (byte) ((v >> 16) & 0xFF);
        b[off + 3] = (byte) ((v >> 24) & 0xFF);
    }

    static String parseDeepgramFinal(String json) {
        try {
            JSONObject obj = new JSONObject(json);
            if (!"Results".equals(obj.optString("type"))) return "";
            if (!obj.optBoolean("is_final", false)) return "";
            JSONObject ch = obj.optJSONObject("channel");
            if (ch == null) return "";
            JSONArray alts = ch.optJSONArray("alternatives");
            if (alts == null || alts.length() == 0) return "";
            return AudioChunker.sanitizeText(alts.getJSONObject(0).optString("transcript", ""));
        } catch (Throwable ignored) {
            return "";
        }
    }

    static String parseDeepgramPreRecorded(String json) {
        try {
            JSONObject obj = new JSONObject(json);
            JSONObject res = obj.optJSONObject("results");
            if (res == null) return "";
            JSONArray channels = res.optJSONArray("channels");
            if (channels == null || channels.length() == 0) return "";
            JSONArray alts = channels.getJSONObject(0).optJSONArray("alternatives");
            if (alts == null || alts.length() == 0) return "";
            return AudioChunker.sanitizeText(alts.getJSONObject(0).optString("transcript", ""));
        } catch (Throwable ignored) {
            return "";
        }
    }

    static String parseOpenAiText(String json) {
        try {
            return AudioChunker.sanitizeText(new JSONObject(json).optString("text", ""));
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static String readStream(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream(1024);
        byte[] buf = new byte[4096];
        int n;
        while ((n = in.read(buf)) >= 0) {
            if (n > 0) out.write(buf, 0, n);
        }
        return new String(out.toByteArray(), StandardCharsets.UTF_8);
    }
}
