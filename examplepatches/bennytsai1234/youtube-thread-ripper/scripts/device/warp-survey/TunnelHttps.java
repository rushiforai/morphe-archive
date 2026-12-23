package app.threadripper.extension.youtube;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.ConnectException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.SSLEngineResult;
import javax.net.ssl.SSLParameters;

/**
 * One HTTPS request through the tunnel without the VPN interface: a TCP client just big enough for
 * a short request and the first line of its response.
 *
 * Used by one thread; {@link #receive} is called by the tunnel's inbound thread.
 */
final class TunnelHttps {
    /** Sends an IP packet. */
    interface Out {
        void send(byte[] packet);
    }

    private static final int TCP = 6;
    private static final int FIN = 1, SYN = 2, RST = 4, PSH = 8, ACK = 16;
    /** Fits MTU 1280 with IPv6 and TCP headers. */
    private static final int MSS = 1200;
    private static final int WINDOW = 65535;
    private static final long FIRST_RETRY_MS = 500;

    private final Out out;
    private final byte[] local;
    private final byte[] remote;
    private final int localPort;
    private final BlockingQueue<Segment> arrived = new LinkedBlockingQueue<>();

    // The request's thread only.
    private final ArrayDeque<Segment> unacked = new ArrayDeque<>();
    private final Map<Integer, byte[]> early = new TreeMap<>((a, b) -> Integer.compare(a - b, 0));
    private int sendNext;
    private int receiveNext;
    private boolean ended;
    private long deadline;
    private long retryAt;
    private long retryMs;

    TunnelHttps(Out out, byte[] local, byte[] remote, Random random) {
        if (local.length != remote.length) throw new IllegalArgumentException("address families differ");
        this.out = out;
        this.local = local;
        this.remote = remote;
        localPort = 49152 | random.nextInt(16384);
        sendNext = random.nextInt();
    }

    /** Takes a packet from the tunnel if it belongs to this connection. */
    boolean receive(byte[] p, int len) {
        int ip = local.length == 4 ? 20 : 40;
        if (len < ip + 20) return false;
        if (local.length == 4) {
            if (p[0] != 0x45 || p[9] != TCP || !equal(p, 12, remote) || !equal(p, 16, local)) return false;
        } else if ((p[0] & 0xf0) != 0x60 || p[6] != TCP || !equal(p, 8, remote) || !equal(p, 24, local)) {
            return false;
        }
        if (getShort(p, ip) != 443 || getShort(p, ip + 2) != localPort) return false;
        int data = ip + ((p[ip + 12] & 0xf0) >>> 2);
        if (data > len) return true;
        arrived.add(new Segment(getInt(p, ip + 4), getInt(p, ip + 8), p[ip + 13] & 0xff,
                Arrays.copyOfRange(p, data, len)));
        return true;
    }

    /** Status code of the response to an HTTP/1.1 request, or an IOException without one in time. */
    int request(String host, byte[] request, long timeoutMs) throws Exception {
        deadline = System.nanoTime() + timeoutMs * 1_000_000L;
        try {
            return exchange(host, request);
        } finally {
            transmit(new Segment(sendNext, 0, RST | ACK, new byte[0]));
        }
    }

    private int exchange(String host, byte[] request) throws Exception {
        send(SYN, new byte[0]);
        while (!unacked.isEmpty()) pump();

        SSLEngine tls = SSLContext.getDefault().createSSLEngine(host, 443);
        tls.setUseClientMode(true);
        SSLParameters parameters = tls.getSSLParameters();
        parameters.setEndpointIdentificationAlgorithm("HTTPS");
        tls.setSSLParameters(parameters);
        ByteBuffer empty = ByteBuffer.allocate(0);
        ByteBuffer wire = ByteBuffer.allocate(tls.getSession().getPacketBufferSize() + 4096);
        ByteBuffer plain = ByteBuffer.allocate(tls.getSession().getApplicationBufferSize() + 4096);
        ByteBuffer in = ByteBuffer.allocate(1 << 18);
        in.flip();
        ByteArrayOutputStream response = new ByteArrayOutputStream();
        boolean asked = false;
        tls.beginHandshake();
        while (true) {
            SSLEngineResult.HandshakeStatus status = tls.getHandshakeStatus();
            if (status == SSLEngineResult.HandshakeStatus.NEED_TASK) {
                for (Runnable task; (task = tls.getDelegatedTask()) != null; ) task.run();
                continue;
            }
            boolean open = status == SSLEngineResult.HandshakeStatus.NOT_HANDSHAKING
                    || status == SSLEngineResult.HandshakeStatus.FINISHED;
            if (status == SSLEngineResult.HandshakeStatus.NEED_WRAP || open && !asked) {
                wire.clear();
                tls.wrap(open ? ByteBuffer.wrap(request) : empty, wire);
                asked |= open;
                write(Arrays.copyOf(wire.array(), wire.position()));
                continue;
            }
            plain.clear();
            SSLEngineResult result = tls.unwrap(in, plain);
            response.write(plain.array(), 0, plain.position());
            // "HTTP/1.1 200"
            if (response.size() >= 12) {
                return Integer.parseInt(new String(response.toByteArray(), 9, 3, StandardCharsets.US_ASCII));
            }
            if (result.getStatus() == SSLEngineResult.Status.CLOSED) throw new ConnectException("TLS closed");
            if (result.getStatus() == SSLEngineResult.Status.BUFFER_UNDERFLOW) {
                byte[] more = pump();
                in.compact();
                in.put(more);
                in.flip();
            }
        }
    }

    // ---- TCP ----

    private void write(byte[] data) throws Exception {
        for (int at = 0; at < data.length; at += MSS) {
            send(ACK | PSH, Arrays.copyOfRange(data, at, Math.min(data.length, at + MSS)));
        }
    }

    private void send(int flags, byte[] data) throws Exception {
        Segment s = new Segment(sendNext, 0, flags, data);
        sendNext = s.end();
        if (unacked.isEmpty()) restartRetry();
        unacked.add(s);
        transmit(s);
    }

    private void restartRetry() {
        retryMs = FIRST_RETRY_MS;
        retryAt = System.nanoTime() + retryMs * 1_000_000L;
    }

    /** Handles the next segment or retry; returns the bytes that are now next in order, if any. */
    private byte[] pump() throws Exception {
        long now = System.nanoTime();
        if (now - deadline >= 0) throw new InterruptedIOException("no answer in time");
        long until = unacked.isEmpty() || deadline - retryAt < 0 ? deadline : retryAt;
        Segment s = arrived.poll(Math.max(0, until - now), TimeUnit.NANOSECONDS);
        ByteArrayOutputStream ready = new ByteArrayOutputStream();
        if (s == null) {
            if (!unacked.isEmpty() && System.nanoTime() - retryAt >= 0) {
                for (Segment again : unacked) transmit(again);
                retryMs *= 2;
                retryAt = System.nanoTime() + retryMs * 1_000_000L;
            }
            return ready.toByteArray();
        }
        if ((s.flags & RST) != 0) throw new ConnectException("connection reset");
        if ((s.flags & SYN) != 0) receiveNext = s.seq + 1;
        if ((s.flags & ACK) != 0) {
            boolean progress = false;
            while (!unacked.isEmpty() && s.ack - unacked.peek().end() >= 0) {
                unacked.remove();
                progress = true;
            }
            if (progress) restartRetry();
        }
        if (s.data.length > 0) early.put(s.seq, s.data);
        while (!early.isEmpty()) {
            Map.Entry<Integer, byte[]> next = ((TreeMap<Integer, byte[]>) early).firstEntry();
            int skip = receiveNext - next.getKey();
            if (skip < 0) break;
            early.remove(next.getKey());
            byte[] data = next.getValue();
            if (skip >= data.length) continue;
            ready.write(data, skip, data.length - skip);
            receiveNext += data.length - skip;
        }
        if ((s.flags & FIN) != 0 && s.seq + s.data.length == receiveNext) {
            receiveNext++;
            ended = true;
        } else if (ended && ready.size() == 0) {
            throw new ConnectException("connection closed");
        }
        if (s.data.length > 0 || (s.flags & (SYN | FIN)) != 0) transmit(new Segment(sendNext, 0, ACK, new byte[0]));
        return ready.toByteArray();
    }

    private void transmit(Segment s) throws Exception {
        boolean syn = (s.flags & SYN) != 0;
        int ip = local.length == 4 ? 20 : 40;
        int tcp = syn ? 24 : 20;
        int length = tcp + s.data.length;
        byte[] p = new byte[ip + length];
        if (local.length == 4) {
            p[0] = 0x45;
            putShort(p, 2, ip + length);
            p[6] = 0x40; // don't fragment
            p[8] = 64;
            p[9] = TCP;
            System.arraycopy(local, 0, p, 12, 4);
            System.arraycopy(remote, 0, p, 16, 4);
            putShort(p, 10, checksum(p, 0, 20, 0));
        } else {
            p[0] = 0x60;
            putShort(p, 4, length);
            p[6] = TCP;
            p[7] = 64;
            System.arraycopy(local, 0, p, 8, 16);
            System.arraycopy(remote, 0, p, 24, 16);
        }
        putShort(p, ip, localPort);
        putShort(p, ip + 2, 443);
        putInt(p, ip + 4, s.seq);
        if (!syn) putInt(p, ip + 8, receiveNext);
        p[ip + 12] = (byte) (tcp << 2);
        p[ip + 13] = (byte) s.flags;
        putShort(p, ip + 14, WINDOW);
        if (syn) {
            p[ip + 20] = 2; // maximum segment size
            p[ip + 21] = 4;
            putShort(p, ip + 22, MSS);
        }
        System.arraycopy(s.data, 0, p, ip + tcp, s.data.length);
        int addresses = local.length == 4 ? 12 : 8;
        putShort(p, ip + 16, checksum(p, ip, length, sum(p, addresses, 2 * local.length) + TCP + length));
        out.send(p);
    }

    private static final class Segment {
        final int seq;
        final int ack;
        final int flags;
        final byte[] data;

        Segment(int seq, int ack, int flags, byte[] data) {
            this.seq = seq;
            this.ack = ack;
            this.flags = flags;
            this.data = data;
        }

        int end() {
            return seq + data.length + ((flags & SYN) != 0 ? 1 : 0);
        }
    }

    private static int sum(byte[] b, int off, int len) {
        int s = 0;
        for (int i = 0; i + 1 < len; i += 2) s += getShort(b, off + i);
        if ((len & 1) != 0) s += (b[off + len - 1] & 0xff) << 8;
        return s;
    }

    private static int checksum(byte[] b, int off, int len, int initial) {
        int s = initial + sum(b, off, len);
        while (s >>> 16 != 0) s = (s & 0xffff) + (s >>> 16);
        return ~s & 0xffff;
    }

    private static boolean equal(byte[] p, int off, byte[] a) {
        for (int i = 0; i < a.length; i++) if (p[off + i] != a[i]) return false;
        return true;
    }

    private static int getShort(byte[] b, int off) {
        return (b[off] & 0xff) << 8 | (b[off + 1] & 0xff);
    }

    private static int getInt(byte[] b, int off) {
        return getShort(b, off) << 16 | getShort(b, off + 2);
    }

    private static void putShort(byte[] b, int off, int v) {
        b[off] = (byte) (v >>> 8);
        b[off + 1] = (byte) v;
    }

    private static void putInt(byte[] b, int off, int v) {
        putShort(b, off, v >>> 16);
        putShort(b, off + 2, v);
    }
}
