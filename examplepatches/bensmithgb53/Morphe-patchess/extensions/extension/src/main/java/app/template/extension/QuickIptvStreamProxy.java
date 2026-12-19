package app.template.extension;

import android.util.Log;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Localhost MPEG-TS stitching proxy that keeps ExoPlayer's local HTTP socket open
 * across upstream ~40s EOF disconnects or stalls, preventing SurfaceView black-outs.
 */
final class QuickIptvStreamProxy {

    private static final String TAG = "QuickIptvMorphe";
    private static final String DEFAULT_UA = "QuickIPTVPlayer/1.0";
    private static final int CONNECT_TIMEOUT_MS = 10000;
    private static final int READ_TIMEOUT_MS = 5000;
    private static final int TS_PACKET_SIZE = 188;
    private static final int MAX_REDIRECTS = 5;
    private static final int MAX_CONSECUTIVE_RECONNECTS = 5;
    private static final long[] RECONNECT_DELAYS_MS = {0L, 250L, 750L, 1500L, 3000L};
    private static final long OVERLAP_WINDOW_90K = 60L * 90000L; // max 60s ring-buffer overlap to skip
    private static final int MAX_SKIP_OVERLAP_PACKETS = 262144; // ~49.2 MB safety cap for HD bursts

    private static final Object START_LOCK = new Object();
    private static volatile ServerSocket serverSocket;
    private static volatile int serverPort = -1;

    private static final AtomicLong NEXT_SID = new AtomicLong(1L);
    private static final ConcurrentHashMap<String, ProxySession> SESSIONS = new ConcurrentHashMap<>();
    private static volatile ProxySession currentSession;

    private static final class ProxySession {
        final String sid;
        final String originalUrl;
        volatile boolean cancelled = false;
        volatile HttpURLConnection activeConn;
        long maxOutAudioPts90k = -1L;
        long maxRawAudioPts90k = -1L;
        long lastAudioStep90k = 2880L; // measured audio PES step (default 32ms)
        long ptsOffset90k = 0L;
        int videoPid = -1;
        int audioPid = -1;
        boolean skipOverlap = false;
        int skipOverlapPackets = 0;
        long lastAttemptForwardedBytes = 0L;
        boolean needCalibration = false;
        boolean waitForVideoPusi = false;
        final List<byte[]> preCalibPackets = new ArrayList<>();

        ProxySession(String sid, String originalUrl) {
            this.sid = sid;
            this.originalUrl = originalUrl;
        }

        void cancel() {
            cancelled = true;
            HttpURLConnection conn = activeConn;
            if (conn != null) {
                try {
                    conn.disconnect();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private QuickIptvStreamProxy() {
    }

    static boolean shouldProxy(String url) {
        if (url == null || url.isEmpty()) {
            return false;
        }
        String lower = url.toLowerCase(Locale.ROOT);
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) {
            return false;
        }
        if (lower.startsWith("http://127.0.0.1") || lower.startsWith("http://localhost")) {
            return false;
        }
        if (lower.contains(".m3u8") || lower.contains("extension=m3u8")
            || lower.contains(".mp4") || lower.contains(".mkv") || lower.contains(".avi")) {
            return false;
        }
        return lower.contains("extension=ts")
            || lower.endsWith(".ts")
            || lower.contains(".ts?")
            || lower.contains("/live.php");
    }

    static String maybeProxyUrl(String originalUrl) {
        if (!shouldProxy(originalUrl)) {
            return originalUrl;
        }
        int port = ensureServerStarted();
        if (port <= 0) {
            return originalUrl;
        }

        ProxySession prev = currentSession;
        if (prev != null) {
            prev.cancel();
            SESSIONS.remove(prev.sid);
        }

        String sid = Long.toString(NEXT_SID.getAndIncrement());
        ProxySession session = new ProxySession(sid, originalUrl);
        currentSession = session;
        SESSIONS.put(sid, session);

        String localUrl = "http://127.0.0.1:" + port + "/stream?sid=" + sid;
        Log.i(TAG, "Routing TS stream via localhost stitching proxy (sid=" + sid + ")");
        return localUrl;
    }

    static void cancelActiveSession() {
        ProxySession prev = currentSession;
        if (prev != null) {
            prev.cancel();
            SESSIONS.remove(prev.sid);
            currentSession = null;
        }
    }

    private static int ensureServerStarted() {
        if (serverPort > 0 && serverSocket != null && !serverSocket.isClosed()) {
            return serverPort;
        }
        synchronized (START_LOCK) {
            if (serverPort > 0 && serverSocket != null && !serverSocket.isClosed()) {
                return serverPort;
            }
            try {
                final ServerSocket ss = new ServerSocket(0, 16, InetAddress.getByName("127.0.0.1"));
                serverSocket = ss;
                serverPort = ss.getLocalPort();
                Thread acceptThread = new Thread(new Runnable() {
                    @Override
                    public void run() {
                        acceptLoop(ss);
                    }
                }, "QuickIptvStreamProxy-Accept");
                acceptThread.setDaemon(true);
                acceptThread.start();
                Log.i(TAG, "Localhost TS stitching proxy listening on 127.0.0.1:" + serverPort);
                return serverPort;
            } catch (Throwable t) {
                Log.w(TAG, "Failed to start localhost proxy: " + t.getMessage());
                return -1;
            }
        }
    }

    private static void acceptLoop(ServerSocket ss) {
        while (!ss.isClosed()) {
            try {
                final Socket client = ss.accept();
                Thread worker = new Thread(new Runnable() {
                    @Override
                    public void run() {
                        handleClient(client);
                    }
                }, "QuickIptvStreamProxy-Client");
                worker.setDaemon(true);
                worker.start();
            } catch (Throwable t) {
                if (!ss.isClosed()) {
                    Log.w(TAG, "Proxy accept error: " + t.getMessage());
                }
            }
        }
    }

    private static void handleClient(Socket client) {
        ProxySession session = null;
        try {
            client.setTcpNoDelay(true);
            InputStream clientIn = client.getInputStream();
            OutputStream clientOut = new BufferedOutputStream(client.getOutputStream(), 32768);

            String requestLine = readHttpRequestLine(clientIn);
            String sid = extractSid(requestLine);
            if (sid == null) {
                writeErrorAndClose(clientOut, "400 Bad Request");
                return;
            }
            session = SESSIONS.get(sid);
            if (session == null || session.cancelled) {
                writeErrorAndClose(clientOut, "404 Not Found");
                return;
            }

            boolean headersSent = false;
            int consecutiveFailures = 0;
            boolean lastErrorWasRateLimit = false;

            while (!session.cancelled && consecutiveFailures <= MAX_CONSECUTIVE_RECONNECTS) {
                if (consecutiveFailures > 0) {
                    long delay = lastErrorWasRateLimit
                        ? Math.min(5000L, 1500L * consecutiveFailures)
                        : RECONNECT_DELAYS_MS[Math.min(consecutiveFailures - 1, RECONNECT_DELAYS_MS.length - 1)];
                    if (delay > 0L) {
                        try {
                            Thread.sleep(delay);
                        } catch (InterruptedException ignored) {
                            break;
                        }
                    }
                    if (session.cancelled) {
                        break;
                    }
                }
                lastErrorWasRateLimit = false;

                HttpURLConnection conn = null;
                session.lastAttemptForwardedBytes = 0L;
                try {
                    conn = openUpstream(session.originalUrl);
                    session.activeConn = conn;

                    int code = conn.getResponseCode();
                    if (code < 200 || code >= 300) {
                        throw new IOException("HTTP " + code);
                    }

                    if (!headersSent) {
                        String respHeaders = "HTTP/1.1 200 OK\r\n"
                            + "Content-Type: video/mp2t\r\n"
                            + "Cache-Control: no-cache\r\n"
                            + "Connection: close\r\n\r\n";
                        clientOut.write(respHeaders.getBytes(StandardCharsets.US_ASCII));
                        clientOut.flush();
                        headersSent = true;
                    }

                    if (headersSent) {
                        session.skipOverlap = (session.maxRawAudioPts90k >= 0L);
                        session.skipOverlapPackets = 0;
                        session.needCalibration = (session.maxOutAudioPts90k >= 0L);
                        session.waitForVideoPusi = true;
                        session.preCalibPackets.clear();
                    }
                    long streamedBytes = pumpTsStream(conn.getInputStream(), clientOut, session);
                    if (streamedBytes >= 65536L) {
                        consecutiveFailures = 0;
                    } else {
                        consecutiveFailures++;
                    }
                    if (!session.cancelled) {
                        Log.i(TAG, "Proxy upstream EOF after " + streamedBytes + "B -> seamless stitch #" + (consecutiveFailures + 1));
                    }
                } catch (ClientDisconnectedException e) {
                    break;
                } catch (Throwable t) {
                    if (session.cancelled) {
                        break;
                    }
                    String errMsg = t.getMessage();
                    if (session.lastAttemptForwardedBytes >= 65536L) {
                        consecutiveFailures = 0;
                        lastErrorWasRateLimit = false;
                        Log.w(TAG, "Proxy upstream stalled after " + session.lastAttemptForwardedBytes + "B (" + errMsg + ") -> seamless stitch #1");
                    } else {
                        consecutiveFailures++;
                        lastErrorWasRateLimit = errMsg != null && (errMsg.contains("407")
                            || errMsg.contains("HTTP_PROXY_AUTH")
                            || errMsg.contains("429")
                            || errMsg.contains("503"));
                        Log.w(TAG, "Proxy upstream error (" + consecutiveFailures + "/" + MAX_CONSECUTIVE_RECONNECTS + "): " + errMsg);
                        if (!headersSent && consecutiveFailures > 2) {
                            writeErrorAndClose(clientOut, "502 Bad Gateway");
                            break;
                        }
                    }
                } finally {
                    session.activeConn = null;
                    if (conn != null) {
                        try {
                            conn.disconnect();
                        } catch (Throwable ignored) {
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        } finally {
            try {
                client.close();
            } catch (Throwable ignored) {
            }
        }
    }

    private static final class ClientDisconnectedException extends IOException {
        ClientDisconnectedException(Throwable cause) {
            super(cause);
        }
    }

    private static long pumpTsStream(InputStream rawIn, OutputStream clientOut, ProxySession session) throws IOException {
        BufferedInputStream in = new BufferedInputStream(rawIn, 32768);
        byte[] buf = new byte[16384];
        byte[] packet = new byte[TS_PACKET_SIZE];
        int packetFill = 0;
        boolean synced = false;
        long totalForwarded = 0L;

        while (!session.cancelled) {
            int n = in.read(buf);
            if (n < 0) {
                break;
            }
            if (n == 0) {
                continue;
            }

            int offset = 0;
            if (!synced) {
                int syncIdx = findTsSync(buf, n);
                if (syncIdx < 0) {
                    continue;
                }
                offset = syncIdx;
                synced = true;
            }

            while (offset < n) {
                int copy = Math.min(TS_PACKET_SIZE - packetFill, n - offset);
                System.arraycopy(buf, offset, packet, packetFill, copy);
                packetFill += copy;
                offset += copy;

                if (packetFill == TS_PACKET_SIZE) {
                    if (packet[0] != 0x47) {
                        // Lost sync mid-stream; re-sync on next buffer
                        packetFill = 0;
                        synced = false;
                        break;
                    }
                    if (session.skipOverlap) {
                        long audioRawPts = findAudioPesPts(packet, session);
                        if (audioRawPts >= 0L) {
                            boolean isBehind = isNewer33Bit(session.maxRawAudioPts90k, audioRawPts);
                            long behind90k = (session.maxRawAudioPts90k - audioRawPts) & TS_33BIT_MASK;
                            long ahead90k = (audioRawPts - session.maxRawAudioPts90k) & TS_33BIT_MASK;
                            if (isBehind && behind90k <= OVERLAP_WINDOW_90K) {
                                session.skipOverlapPackets++;
                                packetFill = 0;
                                continue;
                            }
                            session.skipOverlap = false;
                            if (isBehind || ahead90k > OVERLAP_WINDOW_90K) {
                                // Upstream PTS clock reset; track new clock from here.
                                session.maxRawAudioPts90k = audioRawPts;
                            }
                            if (session.skipOverlapPackets > 0) {
                                Log.i(TAG, "Skipped " + session.skipOverlapPackets + " overlap TS packets on stitch");
                            }
                        } else if (session.skipOverlapPackets < MAX_SKIP_OVERLAP_PACKETS) {
                            session.skipOverlapPackets++;
                            packetFill = 0;
                            continue;
                        } else {
                            session.skipOverlap = false;
                            Log.w(TAG, "Overlap skip cap reached (" + session.skipOverlapPackets + " packets), resuming");
                        }
                    }
                    if (session.needCalibration) {
                        long audioRawPts = findAudioPesPts(packet, session);
                        if (audioRawPts >= 0L) {
                            session.ptsOffset90k = (session.maxOutAudioPts90k + session.lastAudioStep90k - audioRawPts) & TS_33BIT_MASK;
                            session.needCalibration = false;
                            for (int p = 0; p < session.preCalibPackets.size(); p++) {
                                byte[] queued = session.preCalibPackets.get(p);
                                if (shouldForwardPacket(queued, session)) {
                                    rewriteTsTimestamps(queued, session);
                                    writePacket(clientOut, queued);
                                    totalForwarded += TS_PACKET_SIZE;
                                    session.lastAttemptForwardedBytes = totalForwarded;
                                }
                            }
                            session.preCalibPackets.clear();
                        } else if (session.preCalibPackets.size() < 4096) {
                            byte[] copyPkt = new byte[TS_PACKET_SIZE];
                            System.arraycopy(packet, 0, copyPkt, 0, TS_PACKET_SIZE);
                            session.preCalibPackets.add(copyPkt);
                            packetFill = 0;
                            continue;
                        } else {
                            // Fallback if stream has no audio in first 4096 packets: calibrate on first video/PCR PTS
                            long anyPts = findAnyPesPts(packet);
                            if (anyPts >= 0L) {
                                session.ptsOffset90k = (session.maxOutAudioPts90k + session.lastAudioStep90k - anyPts) & TS_33BIT_MASK;
                            }
                            session.needCalibration = false;
                            for (int p = 0; p < session.preCalibPackets.size(); p++) {
                                byte[] queued = session.preCalibPackets.get(p);
                                if (shouldForwardPacket(queued, session)) {
                                    rewriteTsTimestamps(queued, session);
                                    writePacket(clientOut, queued);
                                    totalForwarded += TS_PACKET_SIZE;
                                    session.lastAttemptForwardedBytes = totalForwarded;
                                }
                            }
                            session.preCalibPackets.clear();
                        }
                    }
                    if (shouldForwardPacket(packet, session)) {
                        rewriteTsTimestamps(packet, session);
                        writePacket(clientOut, packet);
                        totalForwarded += TS_PACKET_SIZE;
                        session.lastAttemptForwardedBytes = totalForwarded;
                    }
                    packetFill = 0;
                }
            }

            try {
                clientOut.flush();
            } catch (IOException e) {
                throw new ClientDisconnectedException(e);
            }
        }
        return totalForwarded;
    }

    private static final long TS_33BIT_MASK = 0x1FFFFFFFFL;

    private static void writePacket(OutputStream clientOut, byte[] packet) throws ClientDisconnectedException {
        try {
            clientOut.write(packet, 0, TS_PACKET_SIZE);
        } catch (IOException e) {
            throw new ClientDisconnectedException(e);
        }
    }

    private static long findAudioPesPts(byte[] pkt, ProxySession session) {
        int pid = ((pkt[1] & 0x1F) << 8) | (pkt[2] & 0xFF);
        if (session.audioPid >= 0 && pid != session.audioPid) {
            return -1L;
        }
        int afc = (pkt[3] & 0x30) >>> 4;
        int payloadStart = 4;
        if ((afc & 0x02) != 0) {
            payloadStart = 5 + (pkt[4] & 0xFF);
        }
        if ((afc & 0x01) == 0 || (pkt[1] & 0x40) == 0 || payloadStart + 14 > TS_PACKET_SIZE) {
            return -1L;
        }
        if (pkt[payloadStart] != 0x00 || pkt[payloadStart + 1] != 0x00 || pkt[payloadStart + 2] != 0x01) {
            return -1L;
        }
        int streamId = pkt[payloadStart + 3] & 0xFF;
        if (streamId != 0xBD && (streamId < 0xC0 || streamId > 0xDF)) {
            return -1L;
        }
        int ptsDtsFlags = (pkt[payloadStart + 7] & 0xC0) >>> 6;
        if ((ptsDtsFlags & 0x02) == 0) {
            return -1L;
        }
        return readPesTs(pkt, payloadStart + 9);
    }

    private static long findAnyPesPts(byte[] pkt) {
        int afc = (pkt[3] & 0x30) >>> 4;
        int payloadStart = 4;
        if ((afc & 0x02) != 0) {
            payloadStart = 5 + (pkt[4] & 0xFF);
        }
        if ((afc & 0x01) == 0 || (pkt[1] & 0x40) == 0 || payloadStart + 14 > TS_PACKET_SIZE) {
            return -1L;
        }
        if (pkt[payloadStart] != 0x00 || pkt[payloadStart + 1] != 0x00 || pkt[payloadStart + 2] != 0x01) {
            return -1L;
        }
        int streamId = pkt[payloadStart + 3] & 0xFF;
        if (streamId != 0xBD && (streamId < 0xC0 || streamId > 0xEF)) {
            return -1L;
        }
        int ptsDtsFlags = (pkt[payloadStart + 7] & 0xC0) >>> 6;
        if ((ptsDtsFlags & 0x02) == 0) {
            return -1L;
        }
        return readPesTs(pkt, payloadStart + 9);
    }

    private static void rewriteTsTimestamps(byte[] pkt, ProxySession session) {
        int afc = (pkt[3] & 0x30) >>> 4;
        int payloadStart = 4;

        if ((afc & 0x02) != 0) {
            int afLen = pkt[4] & 0xFF;
            payloadStart = 5 + afLen;
            if (afLen >= 7 && (pkt[5] & 0x10) != 0 && 11 < TS_PACKET_SIZE && session.ptsOffset90k != 0L) {
                long rawPcr = readPcrBase(pkt, 6);
                writePcrBase(pkt, 6, (rawPcr + session.ptsOffset90k) & TS_33BIT_MASK);
            }
        }

        if ((afc & 0x01) == 0 || (pkt[1] & 0x40) == 0) {
            return;
        }
        if (payloadStart + 14 > TS_PACKET_SIZE) {
            return;
        }
        if (pkt[payloadStart] != 0x00 || pkt[payloadStart + 1] != 0x00 || pkt[payloadStart + 2] != 0x01) {
            return;
        }
        int streamId = pkt[payloadStart + 3] & 0xFF;
        boolean isAudio = (streamId == 0xBD || (streamId >= 0xC0 && streamId <= 0xDF));
        boolean isVideo = (streamId >= 0xE0 && streamId <= 0xEF);
        if (!isAudio && !isVideo) {
            return;
        }
        int pid = ((pkt[1] & 0x1F) << 8) | (pkt[2] & 0xFF);
        if (isVideo && session.videoPid < 0) {
            session.videoPid = pid;
        }
        if (isAudio && session.audioPid < 0) {
            session.audioPid = pid;
        }
        int ptsDtsFlags = (pkt[payloadStart + 7] & 0xC0) >>> 6;
        if ((ptsDtsFlags & 0x02) != 0 && payloadStart + 14 <= TS_PACKET_SIZE) {
            long rawPts = readPesTs(pkt, payloadStart + 9);
            long outPts = (rawPts + session.ptsOffset90k) & TS_33BIT_MASK;
            if (session.ptsOffset90k != 0L) {
                writePesTs(pkt, payloadStart + 9, outPts);
            }
            if (isAudio && pid == session.audioPid) {
                if (session.maxRawAudioPts90k < 0L || isNewer33Bit(rawPts, session.maxRawAudioPts90k)) {
                    session.maxRawAudioPts90k = rawPts;
                }
                if (session.maxOutAudioPts90k < 0L) {
                    session.maxOutAudioPts90k = outPts;
                } else if (isNewer33Bit(outPts, session.maxOutAudioPts90k)) {
                    long step = (outPts - session.maxOutAudioPts90k) & TS_33BIT_MASK;
                    if (step >= 1800L && step <= 45000L) {
                        session.lastAudioStep90k = step;
                    }
                    session.maxOutAudioPts90k = outPts;
                }
            }
            if (ptsDtsFlags == 3 && payloadStart + 19 <= TS_PACKET_SIZE && session.ptsOffset90k != 0L) {
                long rawDts = readPesTs(pkt, payloadStart + 14);
                writePesTs(pkt, payloadStart + 14, (rawDts + session.ptsOffset90k) & TS_33BIT_MASK);
            }
        }
    }

    private static boolean isNewer33Bit(long a, long b) {
        long diff = (a - b) & TS_33BIT_MASK;
        return diff > 0L && diff < 0x100000000L;
    }

    private static long readPcrBase(byte[] pkt, int off) {
        return ((pkt[off] & 0xFFL) << 25)
            | ((pkt[off + 1] & 0xFFL) << 17)
            | ((pkt[off + 2] & 0xFFL) << 9)
            | ((pkt[off + 3] & 0xFFL) << 1)
            | ((pkt[off + 4] & 0x80L) >>> 7);
    }

    private static void writePcrBase(byte[] pkt, int off, long val) {
        pkt[off] = (byte) ((val >>> 25) & 0xFFL);
        pkt[off + 1] = (byte) ((val >>> 17) & 0xFFL);
        pkt[off + 2] = (byte) ((val >>> 9) & 0xFFL);
        pkt[off + 3] = (byte) ((val >>> 1) & 0xFFL);
        pkt[off + 4] = (byte) ((pkt[off + 4] & 0x7F) | ((val & 0x01L) << 7));
    }

    private static long readPesTs(byte[] pkt, int off) {
        return ((pkt[off] & 0x0EL) << 29)
            | ((pkt[off + 1] & 0xFFL) << 22)
            | ((pkt[off + 2] & 0xFEL) << 14)
            | ((pkt[off + 3] & 0xFFL) << 7)
            | ((pkt[off + 4] & 0xFEL) >>> 1);
    }

    private static void writePesTs(byte[] pkt, int off, long val) {
        pkt[off] = (byte) ((pkt[off] & 0xF1) | ((val >>> 29) & 0x0EL));
        pkt[off + 1] = (byte) ((val >>> 22) & 0xFFL);
        pkt[off + 2] = (byte) ((pkt[off + 2] & 0x01) | ((val >>> 14) & 0xFEL));
        pkt[off + 3] = (byte) ((val >>> 7) & 0xFFL);
        pkt[off + 4] = (byte) ((pkt[off + 4] & 0x01) | ((val << 1) & 0xFEL));
    }

    private static int findTsSync(byte[] buf, int len) {
        int limit = len - TS_PACKET_SIZE;
        for (int i = 0; i < limit; i++) {
            if (buf[i] == 0x47 && buf[i + TS_PACKET_SIZE] == 0x47) {
                return i;
            }
        }
        return -1;
    }

    private static boolean shouldForwardPacket(byte[] pkt, ProxySession session) {
        if (!session.waitForVideoPusi) {
            return true;
        }
        int pid = ((pkt[1] & 0x1F) << 8) | (pkt[2] & 0xFF);
        if (pid == 0 || pid == 0x1FFF) {
            return true;
        }
        boolean hasPusi = (pkt[1] & 0x40) != 0;
        if (!hasPusi) {
            return session.videoPid < 0 || pid != session.videoPid;
        }
        int afc = (pkt[3] & 0x30) >>> 4;
        int payloadStart = ((afc & 0x02) != 0) ? (5 + (pkt[4] & 0xFF)) : 4;
        if ((afc & 0x01) != 0 && payloadStart + 4 <= TS_PACKET_SIZE
            && pkt[payloadStart] == 0x00 && pkt[payloadStart + 1] == 0x00 && pkt[payloadStart + 2] == 0x01) {
            int streamId = pkt[payloadStart + 3] & 0xFF;
            if (streamId >= 0xE0 && streamId <= 0xEF) {
                session.videoPid = pid;
                session.waitForVideoPusi = false;
            }
        }
        return true;
    }

    private static HttpURLConnection openUpstream(String startUrl) throws IOException {
        String currentUrl = startUrl;
        String[] extHeaders = QuickIptvPlaybackResilience.getStreamHeaders(startUrl);
        String ua = (extHeaders != null && extHeaders[0] != null) ? extHeaders[0] : DEFAULT_UA;
        String cookie = (extHeaders != null) ? extHeaders[1] : null;

        for (int hop = 0; hop <= MAX_REDIRECTS; hop++) {
            URL url = new URL(currentUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setRequestProperty("User-Agent", ua);
            conn.setRequestProperty("Accept-Encoding", "identity");
            conn.setRequestProperty("Connection", "close");
            if (cookie != null && !cookie.isEmpty()) {
                conn.setRequestProperty("Cookie", cookie);
            }

            int code = conn.getResponseCode();
            if (code == HttpURLConnection.HTTP_MOVED_PERM
                || code == HttpURLConnection.HTTP_MOVED_TEMP
                || code == HttpURLConnection.HTTP_SEE_OTHER
                || code == 307
                || code == 308) {
                String loc = conn.getHeaderField("Location");
                conn.disconnect();
                if (loc == null || loc.isEmpty()) {
                    throw new IOException("Redirect without Location (" + code + ")");
                }
                currentUrl = new URL(url, loc).toString();
                continue;
            }
            return conn;
        }
        throw new IOException("Too many redirects");
    }

    private static String readHttpRequestLine(InputStream in) throws IOException {
        ByteArrayOutputStream lineBuf = new ByteArrayOutputStream();
        int prev = -1;
        int b;
        int headerBytes = 0;
        String firstLine = null;
        while (headerBytes < 8192 && (b = in.read()) != -1) {
            headerBytes++;
            if (b == '\n') {
                if (firstLine == null) {
                    firstLine = lineBuf.toString("US-ASCII").trim();
                    lineBuf.reset();
                } else if (lineBuf.size() == 0 || (lineBuf.size() == 1 && prev == '\r')) {
                    break;
                } else {
                    lineBuf.reset();
                }
            } else if (b != '\r') {
                lineBuf.write(b);
            }
            prev = b;
        }
        return firstLine;
    }

    private static String extractSid(String requestLine) {
        if (requestLine == null) {
            return null;
        }
        int sp1 = requestLine.indexOf(' ');
        if (sp1 < 0) {
            return null;
        }
        int sp2 = requestLine.indexOf(' ', sp1 + 1);
        String target = sp2 > sp1 ? requestLine.substring(sp1 + 1, sp2) : requestLine.substring(sp1 + 1);
        int idx = target.indexOf("sid=");
        if (idx < 0) {
            return null;
        }
        int start = idx + 4;
        int end = target.indexOf('&', start);
        return end > start ? target.substring(start, end) : target.substring(start);
    }

    private static void writeErrorAndClose(OutputStream out, String status) {
        try {
            String msg = "HTTP/1.1 " + status + "\r\nConnection: close\r\n\r\n";
            out.write(msg.getBytes(StandardCharsets.US_ASCII));
            out.flush();
        } catch (Throwable ignored) {
        }
    }
}
