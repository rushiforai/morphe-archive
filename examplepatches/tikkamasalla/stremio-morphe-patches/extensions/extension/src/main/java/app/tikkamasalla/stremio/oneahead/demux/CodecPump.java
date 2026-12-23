package app.tikkamasalla.stremio.oneahead.demux;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * The feed and drain loop of the synchronous codec, on a small port so a test can stand in for MediaCodec.
 * Every call on the port is a round trip to the codec's own thread, and one access unit used to cost five of them:
 * wait for an input buffer, queue it, then look for output after every single unit. Now a unit is queued without
 * looking at the output, and the output is collected in one sweep (every buffer that is ready, then one more
 * call that finds none) after {@link #DRAIN_EVERY} units, or at once when the codec has no free input buffer, so
 * the codec's thread keeps decoding the units already queued while this thread feeds the next ones. The order of
 * the units and of the decoded buffers, and every timestamp, are the same as with the one-by-one loop.
 * Blocking is sliced: when no input buffer is free and a drain collected nothing, the loop blocks for at
 * most {@link #WAIT_SLICE_US} at a time and drains again between slices, so output collection never sits
 * behind one long input wait while the codec could hand over finished buffers. Several access units are
 * never packed into one input buffer: MediaCodec stamps one presentation time per buffer and an audio
 * decoder treats a buffer as one access unit, so packing would corrupt timestamps and is not attempted.
 * The pump counts where its time went (blocked on input space, blocked on output, units fed, port calls)
 * for the per-file timing line; counting adds two nanoTime calls per blocking dequeue only.
 */
final class CodecPump {
    /** Same values as MediaCodec.INFO_TRY_AGAIN_LATER, INFO_OUTPUT_FORMAT_CHANGED and BUFFER_FLAG_END_OF_STREAM. */
    static final int TRY_AGAIN = -1, FORMAT_CHANGED = -2, END_OF_STREAM = 4;
    /** Access units queued between two sweeps of the output when the codec keeps accepting them. */
    static final int DRAIN_EVERY = 8;
    /** Longest single block while waiting for an input buffer; output is re-drained between slices. */
    static final long WAIT_SLICE_US = 2_000;

    interface Port {
        /** Index of a free input buffer, or a negative value when none came free within the timeout. */
        int dequeueInput(long timeoutUs);

        ByteBuffer inputBuffer(int index);

        void queueInput(int index, int size, long ptsUs, int flags);

        /** Fills info and returns an output buffer index, TRY_AGAIN or FORMAT_CHANGED. */
        int dequeueOutput(Info info, long timeoutUs);

        ByteBuffer outputBuffer(int index);

        void releaseOutput(int index);

        /** After FORMAT_CHANGED: {channels, sampleRate, pcmEncoding}, a value below 0 where the format does not say. */
        int[] outputFormat();
    }

    static final class Info {
        int offset, size, flags;
        long ptsUs;
    }

    private final Port port;
    private final AudioDecoder.Output output;
    private final long waitUs, stuckMs;
    private final Info info = new Info();
    private int channels, rate, encoding = AudioDecoder.PCM_16BIT;
    private int sinceDrain;
    private long waitInNs, waitOutNs, framesFed, ioCalls;

    CodecPump(Port port, AudioDecoder.Output output, int channels, int rate, long waitUs, long stuckMs) {
        this.port = port;
        this.output = output;
        this.channels = channels;
        this.rate = rate;
        this.waitUs = waitUs;
        this.stuckMs = stuckMs;
    }

    /** Queues one access unit. Output that is ready by the time it returns may still be waiting in the codec. */
    void queue(byte[] data, int off, int len, long ptsUs) throws DemuxException {
        long deadline = System.currentTimeMillis() + stuckMs;
        while (true) {
            int in = dequeueIn(0);
            if (in < 0) {
                // No free input buffer: the codec is behind or its output buffers are full. Collect output first;
                // block only in short slices while neither side can move, re-draining between slices.
                int got = drain(false);
                if (got == 0) in = dequeueIn(Math.min(waitUs, WAIT_SLICE_US));
            }
            if (in >= 0) {
                ioCalls++;
                ByteBuffer buffer = port.inputBuffer(in);
                buffer.clear();
                if (len > buffer.remaining()) {
                    throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "frame " + len + " over input buffer");
                }
                buffer.put(data, off, len);
                ioCalls++;
                port.queueInput(in, len, ptsUs, 0);
                framesFed++;
                if (++sinceDrain >= DRAIN_EVERY) drain(false);
                return;
            }
            if (System.currentTimeMillis() > deadline) throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "input stuck");
        }
    }

    /** Ends the stream and delivers everything still inside the codec. */
    void drainToEnd() throws DemuxException {
        long deadline = System.currentTimeMillis() + stuckMs;
        int in;
        while ((in = dequeueIn(waitUs)) < 0) {
            drain(false);
            if (System.currentTimeMillis() > deadline) throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "input stuck");
        }
        ioCalls++;
        port.queueInput(in, 0, 0, END_OF_STREAM);
        drain(true);
    }

    /** One input dequeue; blocking calls are timed as input wait and every call counts as a round trip. */
    private int dequeueIn(long timeoutUs) {
        ioCalls++;
        if (timeoutUs <= 0) return port.dequeueInput(timeoutUs);
        long t0 = System.nanoTime();
        try {
            return port.dequeueInput(timeoutUs);
        } finally {
            waitInNs += System.nanoTime() - t0;
        }
    }

    /** One output dequeue; blocking calls are timed as output wait and every call counts as a round trip. */
    private int dequeueOut(Info info, long timeoutUs) {
        ioCalls++;
        if (timeoutUs <= 0) return port.dequeueOutput(info, timeoutUs);
        long t0 = System.nanoTime();
        try {
            return port.dequeueOutput(info, timeoutUs);
        } finally {
            waitOutNs += System.nanoTime() - t0;
        }
    }

    long waitInMs() {
        return waitInNs / 1_000_000L;
    }

    long waitOutMs() {
        return waitOutNs / 1_000_000L;
    }

    long framesFed() {
        return framesFed;
    }

    long ioCalls() {
        return ioCalls;
    }

    /** After the codec was flushed. */
    void flushed() {
        sinceDrain = 0;
    }

    /** Hands every ready output buffer to the sink; false waits for the end-of-stream buffer. Returns how many it handed over. */
    private int drain(boolean toEnd) throws DemuxException {
        sinceDrain = 0;
        int handed = 0;
        long deadline = System.currentTimeMillis() + stuckMs;
        while (true) {
            int out = dequeueOut(info, toEnd ? waitUs : 0);
            if (out == TRY_AGAIN) {
                if (!toEnd) return handed;
                if (System.currentTimeMillis() > deadline) throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "output stuck");
            } else if (out == FORMAT_CHANGED) {
                ioCalls++;
                int[] f = port.outputFormat();
                if (f[0] >= 0) channels = f[0];
                if (f[1] >= 0) rate = f[1];
                if (f[2] >= 0) encoding = f[2];
            } else if (out >= 0) {
                boolean end = (info.flags & END_OF_STREAM) != 0;
                if (info.size > 0) {
                    ioCalls++;
                    ByteBuffer pcm = port.outputBuffer(out);
                    pcm.position(info.offset);
                    pcm.limit(info.offset + info.size);
                    pcm.order(ByteOrder.nativeOrder());
                    output.onDecoded(pcm, encoding, channels, rate, info.ptsUs);
                }
                ioCalls++;
                port.releaseOutput(out);
                handed++;
                deadline = System.currentTimeMillis() + stuckMs;
                if (end) return handed;
            }
        }
    }
}
