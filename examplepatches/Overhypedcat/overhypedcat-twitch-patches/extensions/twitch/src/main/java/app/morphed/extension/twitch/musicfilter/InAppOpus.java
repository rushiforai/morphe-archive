package app.morphed.extension.twitch.musicfilter;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import io.github.jaredmdobson.concentus.OpusDecoder;

/**
 * Decodes a song's Opus packets in the app itself (Concentus, a Java port of libopus), in parts at once on the
 * app's own threads. Android's decoder runs in another process and takes the song 20 ms at a time, one round trip
 * after another, and its parts don't run at once (measured: 10-15 s for 4 minutes in 1 part or 4); this takes the
 * same song in about a second or two.
 * <p>
 * A part after the first starts decoding {@link AndroidDecoder#PREROLL_US} early and drops what that gives, so its
 * decoder has settled at its first kept packet (RFC 7845); the parts then meet packet for packet.
 */
final class InAppOpus {
    /** Opus sound is always decoded at 48 kHz. */
    static final int RATE = 48000;
    /** The longest Opus packet: 120 ms at 48 kHz. */
    private static final int MAX_PACKET_FRAMES = 5760;
    /** A part is at least this many packets (30 s of 20 ms packets): a shorter one gains less than its thread costs. */
    static final int MIN_PART_PACKETS = 1500;

    private InAppOpus() {
    }

    /** A file this can't decode (more than two channels, or not an Opus head): Android's decoder takes it. */
    static final class Unsupported extends Exception {
        Unsupported(String why) {
            super(why, null, false, false);
        }
    }

    /** What the song's Opus head says (RFC 7845, section 5.1). */
    static final class Head {
        final int channels;
        /** Frames at the start that only settle the decoder: not part of the song. */
        final int preSkip;
        /** Gain to apply, in 1/256 dB. */
        final int gainQ8;

        Head(int channels, int preSkip, int gainQ8) {
            this.channels = channels;
            this.preSkip = preSkip;
            this.gainQ8 = gainQ8;
        }

        static Head parse(ByteBuffer csd) throws Unsupported {
            if (csd == null) throw new Unsupported("the file has no Opus head");
            ByteBuffer b = csd.duplicate().order(ByteOrder.LITTLE_ENDIAN);
            b.position(0);
            if (b.remaining() < 19) throw new Unsupported("its Opus head is too short");
            byte[] magic = new byte[8];
            b.get(magic);
            if (!"OpusHead".equals(new String(magic, java.nio.charset.StandardCharsets.US_ASCII))) {
                throw new Unsupported("its Opus head isn't one");
            }
            b.get(); // version
            int channels = b.get() & 0xFF;
            int preSkip = b.getShort() & 0xFFFF;
            b.getInt(); // the rate it was made from: Opus is decoded at 48 kHz all the same
            int gain = b.getShort();
            int mapping = b.get() & 0xFF;
            if (mapping != 0 || channels < 1 || channels > 2) {
                throw new Unsupported(channels + " channels (mapping " + mapping + ")");
            }
            return new Head(channels, preSkip, gain);
        }
    }

    /** Which packet each part starts at (the first at 0), for this many packets. */
    static int[] partStarts(int packets, int maxParts) {
        int count = Math.max(1, Math.min(maxParts, packets / MIN_PART_PACKETS));
        int[] starts = new int[count];
        for (int i = 1; i < count; i++) starts[i] = (int) ((long) packets * i / count);
        return starts;
    }

    /** The packet a part starting at {@code start} begins decoding at: far enough back for its decoder to settle. */
    static int warmUpFrom(long[] timesUs, int start) {
        int from = start;
        while (from > 0 && timesUs[start] - timesUs[from] < AndroidDecoder.PREROLL_US) from--;
        return from;
    }

    /**
     * The song as left and right at 48 kHz: the packets decoded in up to maxParts parts at once, the head's
     * pre-skip dropped and its gain applied. Packets are in order, timesUs their start times.
     */
    static short[][] decode(byte[][] packets, long[] timesUs, Head head, int maxParts, int maxFrames, long limitS)
            throws SongProblem {
        int[] starts = partStarts(packets.length, maxParts);
        Part[] parts = new Part[starts.length];
        for (int i = 0; i < starts.length; i++) {
            int end = i + 1 < starts.length ? starts[i + 1] : packets.length;
            parts[i] = new Part(packets, i == 0 ? 0 : warmUpFrom(timesUs, starts[i]), starts[i], end, head.channels, maxFrames,
                    i == 0 ? Thread.currentThread() : null);
        }
        List<Thread> threads = new ArrayList<>();
        try {
            for (int i = 1; i < parts.length; i++) { // (the first part runs on this thread)
                Thread thread = new Thread(parts[i], "TwitchMorphed-opus-" + (i + 1));
                thread.setDaemon(true);
                threads.add(thread);
                thread.start();
            }
            parts[0].run();
            if (Thread.currentThread().isInterrupted()) throw new InterruptedException();
            long until = System.nanoTime() + TimeUnit.SECONDS.toNanos(limitS);
            for (Thread thread : threads) {
                long left = TimeUnit.NANOSECONDS.toMillis(until - System.nanoTime());
                if (left > 0) thread.join(left);
                if (thread.isAlive()) throw new SongProblem("decoding the download took over " + limitS / 60 + " minutes");
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new SongProblem("decoding the download was stopped");
        } finally {
            for (Part part : parts) part.stopped = true; // (a part still running, after a failure, stops at its next packet)
        }
        int frames = 0;
        for (int i = 0; i < parts.length; i++) {
            if (parts[i].failure != null) {
                Throwable failure = parts[i].failure;
                if (failure instanceof SongProblem) throw (SongProblem) failure;
                throw new SongProblem("packet " + parts[i].failedAt + " of the download couldn't be decoded: "
                        + Reasons.of(failure), failure);
            }
            frames += parts[i].left.size;
        }
        frames -= Math.min(head.preSkip, parts[0].left.size);
        if (frames <= 0) throw new SongProblem("the download has no sound in it");
        if (frames > maxFrames) throw new SongProblem(AndroidDecoder.TOO_LONG);
        short[] l = new short[frames], r = new short[frames];
        int at = 0;
        for (int i = 0; i < parts.length; i++) {
            int skip = i == 0 ? Math.min(head.preSkip, parts[0].left.size) : 0;
            int n = parts[i].left.size - skip;
            System.arraycopy(parts[i].left.data, skip, l, at, n);
            System.arraycopy(parts[i].right.data, skip, r, at, n);
            at += n;
        }
        if (head.gainQ8 != 0) {
            float gain = (float) Math.pow(10, head.gainQ8 / (20.0 * 256));
            applyGain(l, gain);
            applyGain(r, gain);
        }
        return new short[][]{l, r};
    }

    private static void applyGain(short[] samples, float gain) {
        for (int i = 0; i < samples.length; i++) {
            samples[i] = (short) Math.max(-32768, Math.min(32767, Math.round(samples[i] * gain)));
        }
    }

    /** Decodes packets from..end, keeping those from keepFrom on. */
    private static final class Part implements Runnable {
        final byte[][] packets;
        final int from, keepFrom, end, channels, maxFrames;
        final AndroidDecoder.ShortGrowable left, right;
        volatile boolean stopped;
        /** The thread whose interruption stops this part as well, when it runs on that thread. */
        final Thread caller;
        volatile Throwable failure;
        int failedAt = -1;

        Part(byte[][] packets, int from, int keepFrom, int end, int channels, int maxFrames, Thread caller) {
            this.caller = caller;
            this.packets = packets;
            this.from = from;
            this.keepFrom = keepFrom;
            this.end = end;
            this.channels = channels;
            this.maxFrames = maxFrames;
            int guess = (int) Math.min(maxFrames, (long) (end - keepFrom) * 960 + 48000);
            left = new AndroidDecoder.ShortGrowable(guess);
            right = new AndroidDecoder.ShortGrowable(guess);
        }

        @Override
        public void run() {
            try {
                OpusDecoder decoder = new OpusDecoder(RATE, channels);
                short[] pcm = new short[MAX_PACKET_FRAMES * channels];
                for (int i = from; i < end && !stopped && (caller == null || !caller.isInterrupted()); i++) {
                    failedAt = i;
                    byte[] packet = packets[i];
                    int frames = decoder.decode(packet, 0, packet.length, pcm, 0, MAX_PACKET_FRAMES, false);
                    if (i < keepFrom) continue;
                    if (left.size + frames > maxFrames) throw new SongProblem(AndroidDecoder.TOO_LONG);
                    left.reserve(frames);
                    right.reserve(frames);
                    for (int f = 0, s = 0; f < frames; f++, s += channels) {
                        left.data[left.size++] = pcm[s];
                        right.data[right.size++] = pcm[channels > 1 ? s + 1 : s];
                    }
                }
                failedAt = -1;
            } catch (Throwable error) { // (memory too: an error escaping a thread would end the app)
                failure = error;
            }
        }
    }
}
