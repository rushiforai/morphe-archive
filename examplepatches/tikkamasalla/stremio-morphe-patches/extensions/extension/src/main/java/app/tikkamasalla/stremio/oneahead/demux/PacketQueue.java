package app.tikkamasalla.stremio.oneahead.demux;

import java.util.ArrayDeque;
import java.util.Arrays;

/**
 * Bounded hand-over of compressed audio packets from the fetch thread (HTTP and container walking) to
 * the decode thread. Memory is capped twice: by bytes and by count; a single packet larger than the byte
 * cap is still let through when the queue is empty, so the producer can never wait forever on it. Each
 * packet is one private copy (the demuxer reuses its array), so at most the cap plus the packet the
 * producer is about to add is alive here.
 */
public final class PacketQueue {
    /** One access unit with its timestamp. */
    public static final class Packet {
        public final byte[] data;
        public final long ptsUs;

        Packet(byte[] data, long ptsUs) {
            this.data = data;
            this.ptsUs = ptsUs;
        }
    }

    private final ArrayDeque<Packet> items = new ArrayDeque<>();
    private final int maxBytes, maxPackets;
    private int bytes, peakBytes, peakPackets;
    private boolean finished, closed;
    private long blockedNs, starvedNs;

    public PacketQueue(int maxBytes, int maxPackets) {
        this.maxBytes = maxBytes;
        this.maxPackets = maxPackets;
    }

    /** Copies and adds one packet; blocks while the queue is full. False when the queue was closed. */
    public boolean put(byte[] src, int off, int len, long ptsUs) {
        return put(src, off, len, ptsUs, null);
    }

    /** SPEED-1: as above; onStall runs once (on this thread) when the wait for room passes half a second. */
    boolean put(byte[] src, int off, int len, long ptsUs, Runnable onStall) {
        Packet p = new Packet(Arrays.copyOfRange(src, off, off + len), ptsUs);
        synchronized (this) {
            long t0 = 0;
            while (!closed && (items.size() >= maxPackets || (bytes + len > maxBytes && !items.isEmpty()))) {
                if (t0 == 0) t0 = System.nanoTime();
                else if (onStall != null && System.nanoTime() - t0 > 500_000_000L) {
                    onStall.run();
                    onStall = null;
                }
                try {
                    wait(250);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    blockedNs += System.nanoTime() - t0;
                    return false;
                }
            }
            if (t0 != 0) blockedNs += System.nanoTime() - t0;
            if (closed) return false;
            items.add(p);
            bytes += len;
            if (bytes > peakBytes) peakBytes = bytes;
            if (items.size() > peakPackets) peakPackets = items.size();
            notifyAll();
            return true;
        }
    }

    /** Returned by {@link #take(long)} when nothing arrived in time, so the caller can poll its guard. */
    public static final Packet TIMEOUT = new Packet(new byte[0], 0);

    /**
     * The next packet in order. Waits up to waitMs while empty and then returns {@link #TIMEOUT}; null once the
     * producer has finished (or the queue was closed) and nothing is left.
     */
    public synchronized Packet take(long waitMs) throws InterruptedException {
        if (items.isEmpty() && !finished && !closed) {
            long t0 = System.nanoTime();
            try {
                wait(waitMs);
            } finally {
                starvedNs += System.nanoTime() - t0;
            }
            if (items.isEmpty() && !finished && !closed) return TIMEOUT;
        }
        Packet p = items.poll();
        if (p != null) {
            bytes -= p.data.length;
            notifyAll();
        }
        return p;
    }

    /** The producer has no more packets (also called when it failed). */
    public synchronized void finish() {
        finished = true;
        notifyAll();
    }

    /** The consumer is leaving: drops what is queued and releases a blocked producer. */
    public synchronized void close() {
        closed = true;
        items.clear();
        bytes = 0;
        notifyAll();
    }

    public synchronized int peakBytes() {
        return peakBytes;
    }

    public synchronized int peakPackets() {
        return peakPackets;
    }

    public synchronized int queuedBytes() {
        return bytes;
    }

    /** Nanoseconds the producer waited for room (the consumer was the slower side). */
    public synchronized long blockedNanos() {
        return blockedNs;
    }

    /** Nanoseconds the consumer waited for a packet (the producer was the slower side). */
    public synchronized long starvedNanos() {
        return starvedNs;
    }
}
