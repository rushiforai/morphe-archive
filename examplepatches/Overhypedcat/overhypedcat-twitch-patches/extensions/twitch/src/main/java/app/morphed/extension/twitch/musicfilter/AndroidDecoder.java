package app.morphed.extension.twitch.musicfilter;

import android.media.AudioFormat;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Process;

import java.io.File;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import app.morphed.extension.twitch.patches.DebugLog;

/**
 * Reads a downloaded song (Opus or AAC) into 16-bit stereo at 48 kHz. Opus is decoded in the app itself
 * ({@link InAppOpus}); AAC, and an Opus file that can't be decoded that way, with Android's own decoders.
 * <p>
 * Android's decoder runs in another process and gets the song 20 ms at a time: a song is about 12,000 round trips,
 * one after another, which is what takes the time (measured: 10-15 s for 4 minutes, both sides idle two thirds of
 * it). An Opus song is therefore cut into parts decoded at once, each by its own decoder. A part after the first
 * starts {@link #PREROLL_US} early, for its decoder to settle, and keeps the decoded packets from its start on; the
 * part before stops at the first packet at or after that start. Both read the same packets, with the same times,
 * so the parts meet exactly. Anything else (AAC, a file that can't seek) is decoded in one part.
 */
public final class AndroidDecoder implements SongLibrary.Decoder {
    /** A decode that takes longer has hung (a song takes seconds; a slow phone well under a minute). */
    private static final long DECODE_LIMIT_S = 5 * 60;
    /** A song's copy is at most this long (at the file's own rate): longer won't fit in memory. */
    private static final int MAX_FRAMES = 11 * 60 * 48000;
    static final String TOO_LONG = "the download is too long for a song's copy";
    /** Decoders at once: each is one more of Android's decoder threads. */
    static final int MAX_PARTS = 4;
    /** A part is at least this long: a shorter one gains less than its decoder costs to start. */
    static final long MIN_PART_US = 30_000_000L;
    /** What Opus needs after a jump to decode as it would have from the start (RFC 7845: 80 ms). */
    static final long PREROLL_US = 80_000L;
    /** A part's input goes this far past its end, so that the packet at its end is decoded and seen. */
    private static final long PAST_END_US = 200_000L;
    /**
     * How far before a part's pre-roll it seeks, tried in turn: Android's WebM reader lands on the first packet at
     * or after the time asked (an audio-only file has no video cue to land before), so it is asked for earlier.
     */
    static final long[] SEEK_MARGINS_US = {1_000_000L, 5_000_000L};
    /** A seek that lands further back than this ignored the time asked: no gain from a part decoding all that. */
    static final long SEEK_SLACK_US = 10_000_000L;
    /** What a part's callbacks find once it is being let go: they do nothing more. */
    private static final SongProblem RELEASED = new SongProblem("decoding was stopped");

    @Override
    public SongCopy decode(String videoId, File file) throws SongProblem {
        long began = System.nanoTime();
        Source source = Source.of(file);
        if (source.opus) {
            try {
                SongCopy copy = decodeInApp(videoId, file, source);
                DebugLog.log("Song removal: decoded " + videoId + " in the app, "
                        + TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - began) + " ms");
                return copy;
            } catch (InAppOpus.Unsupported unsupported) {
                DebugLog.log("Song removal: decoding " + videoId + " with Android's decoder, the app's can't: "
                        + unsupported.getMessage());
            } catch (SongProblem problem) {
                // (too long would only fail again; stopped means the song is no longer wanted)
                if (TOO_LONG.equals(problem.getMessage()) || Thread.currentThread().isInterrupted()) throw problem;
                DebugLog.log("Song removal: decoding " + videoId + " with Android's decoder, the app's failed: "
                        + problem.getMessage());
            }
            began = System.nanoTime();
        }
        Collector[] parts = null;
        long[] starts = source.opus ? partStarts(source.durationUs) : new long[]{0};
        if (starts.length > 1) {
            try {
                parts = decodeParts(file, source, starts);
            } catch (SplitFailed failed) {
                // one part after all: slower, but the parts' trouble isn't the song's
                DebugLog.log("Song removal: decoding " + videoId + " in one part, " + failed.getMessage());
                parts = null;
            }
        }
        if (parts == null) {
            try {
                parts = decodeParts(file, source, new long[]{0});
            } catch (SplitFailed impossible) { // (one part starts at the file's start: nothing to seek)
                throw new SongProblem("the download couldn't be read: " + impossible.getMessage());
            }
        }
        SongCopy copy = join(videoId, parts);
        DebugLog.log("Song removal: decoded " + videoId + " in " + parts.length + (parts.length == 1 ? " part, " : " parts, ")
                + TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - began) + " ms");
        return copy;
    }

    /** The Opus song's packets, read in the app (quick: no decoding), then decoded in the app. */
    private static SongCopy decodeInApp(String videoId, File file, Source source) throws SongProblem, InAppOpus.Unsupported {
        InAppOpus.Head head = InAppOpus.Head.parse(source.format.getByteBuffer("csd-0"));
        List<byte[]> packets = new ArrayList<>();
        long[] times = new long[4096];
        MediaExtractor extractor = new MediaExtractor();
        try {
            extractor.setDataSource(file.getPath());
            extractor.selectTrack(source.track);
            ByteBuffer buffer = ByteBuffer.allocate(64 * 1024);
            long total = 0;
            while (true) {
                if (Thread.currentThread().isInterrupted()) throw new SongProblem("decoding the download was stopped");
                buffer.clear();
                int size = extractor.readSampleData(buffer, 0);
                if (size < 0) break;
                total += size;
                if (total > 64L * 1024 * 1024) throw new SongProblem(TOO_LONG); // (far past 11 minutes of Opus)
                byte[] packet = new byte[size];
                buffer.get(packet, 0, size);
                if (packets.size() == times.length) times = java.util.Arrays.copyOf(times, times.length * 2);
                times[packets.size()] = extractor.getSampleTime();
                packets.add(packet);
                extractor.advance();
            }
        } catch (SongProblem problem) {
            throw problem;
        } catch (Throwable error) {
            throw new SongProblem("the download couldn't be read: " + Reasons.of(error), error);
        } finally {
            extractor.release();
        }
        if (packets.isEmpty()) throw new SongProblem("the download has no sound in it");
        short[][] lr = InAppOpus.decode(packets.toArray(new byte[0][]), java.util.Arrays.copyOf(times, packets.size()),
                head, MAX_PARTS, MAX_FRAMES, DECODE_LIMIT_S);
        return new SongCopy(videoId, lr[0], lr[1]); // (48 kHz: the filter's rate)
    }

    /** Where each part starts (µs; the first at 0), for a song this long; one part when it's short or unknown. */
    static long[] partStarts(long durationUs) {
        int count = (int) Math.max(1, Math.min(MAX_PARTS, durationUs / MIN_PART_US));
        long[] starts = new long[count];
        for (int i = 1; i < count; i++) starts[i] = durationUs * i / count;
        return starts;
    }

    /**
     * Where a part's reading starts, as its seek landed (µs; -1: nowhere): the part can go ahead when it's at or
     * before its pre-roll, and not so far back that the seek was ignored.
     */
    static boolean landedWell(long landedUs, long preRollUs) {
        return landedUs >= 0 && landedUs <= preRollUs && preRollUs - landedUs <= SEEK_SLACK_US;
    }

    /** What a part does with a decoded packet: skip it (before its start), keep it, or end there (its end). */
    enum Take { SKIP, KEEP, END }

    static Take take(long packetUs, long startUs, long endUs) {
        if (packetUs >= endUs) return Take.END;
        return packetUs < startUs ? Take.SKIP : Take.KEEP;
    }

    /** The parts' sound one after another, at the filter's rate. */
    private static SongCopy join(String videoId, Collector[] parts) throws SongProblem {
        int frames = 0;
        for (Collector part : parts) frames += part.left.size;
        if (frames == 0) throw new SongProblem("the download has no sound in it");
        if (frames > MAX_FRAMES) throw new SongProblem(TOO_LONG);
        short[] l = new short[frames], r = new short[frames];
        int at = 0;
        for (Collector part : parts) {
            System.arraycopy(part.left.data, 0, l, at, part.left.size);
            System.arraycopy(part.right.data, 0, r, at, part.right.size);
            at += part.left.size;
        }
        int rate = parts[0].rate;
        for (Collector part : parts) {
            if (part.rate != rate) throw new SongProblem("the download's parts were decoded at different rates");
        }
        if (rate != Canceller.RATE) {
            l = Resampler.resample(l, rate, Canceller.RATE);
            r = Resampler.resample(r, rate, Canceller.RATE);
        }
        return new SongCopy(videoId, l, r);
    }

    /** A part couldn't be set up as asked (the file can't seek there): decode in one part instead. */
    private static final class SplitFailed extends Exception {
        SplitFailed(String why) {
            super(why, null, false, false);
        }
    }

    /** The file's sound track, read once before the parts. */
    private static final class Source {
        final int track;
        final MediaFormat format;
        final boolean opus;
        final long durationUs;

        private Source(int track, MediaFormat format) {
            this.track = track;
            this.format = format;
            String mime = format.getString(MediaFormat.KEY_MIME);
            opus = MediaFormat.MIMETYPE_AUDIO_OPUS.equals(mime);
            durationUs = format.containsKey(MediaFormat.KEY_DURATION) ? format.getLong(MediaFormat.KEY_DURATION) : 0;
        }

        static Source of(File file) throws SongProblem {
            MediaExtractor extractor = new MediaExtractor();
            try {
                extractor.setDataSource(file.getPath());
                for (int i = 0; i < extractor.getTrackCount(); i++) {
                    MediaFormat candidate = extractor.getTrackFormat(i);
                    String mime = candidate.getString(MediaFormat.KEY_MIME);
                    if (mime != null && mime.startsWith("audio/")) return new Source(i, candidate);
                }
                throw new SongProblem("the download has no sound in it");
            } catch (SongProblem problem) {
                throw problem;
            } catch (Throwable error) {
                throw new SongProblem("the download couldn't be read: " + Reasons.of(error), error);
            } finally {
                extractor.release();
            }
        }
    }

    /**
     * Decodes the parts starting at starts (the last to the song's end) at once, each with its own extractor,
     * decoder and thread. SplitFailed when a part can't start where asked.
     */
    private static Collector[] decodeParts(File file, Source source, long[] starts) throws SongProblem, SplitFailed {
        List<Part> parts = new ArrayList<>();
        try {
            for (int i = 0; i < starts.length; i++) {
                // (the first part keeps all from the file's start, a packet timed before 0 included)
                long start = i == 0 ? Long.MIN_VALUE : starts[i];
                long end = i + 1 < starts.length ? starts[i + 1] : Long.MAX_VALUE;
                try {
                    Part part = new Part(start, end, source);
                    parts.add(part);
                    part.open(file, source);
                } catch (SplitFailed failed) {
                    throw failed;
                } catch (Throwable error) {
                    // another decoder at once may be one too many (or its memory): one part may still do
                    if (i > 0) throw new SplitFailed("part " + (i + 1) + " couldn't start: " + Reasons.of(error));
                    throw error;
                }
            }
            for (int i = 0; i < parts.size(); i++) {
                try {
                    parts.get(i).start();
                } catch (Throwable error) { // (a decoder too many is refused here as often as when made)
                    if (parts.size() > 1) throw new SplitFailed("part " + (i + 1) + " couldn't start: " + Reasons.of(error));
                    throw error;
                }
            }
            long until = System.nanoTime() + TimeUnit.SECONDS.toNanos(DECODE_LIMIT_S);
            for (int i = 0; i < parts.size(); i++) {
                Part part = parts.get(i);
                long left = until - System.nanoTime();
                if (left <= 0 || !part.collected.done.await(left, TimeUnit.NANOSECONDS)) {
                    throw new SongProblem("decoding the download took over " + DECODE_LIMIT_S / 60 + " minutes");
                }
                Throwable failure = part.collected.failure;
                // Any part's failure while split (the first's too: they all run at once) is tried again in one
                // part: a fault in the file shows there again. Not a song too long: that would only fail again.
                boolean tooLong = failure instanceof SongProblem && TOO_LONG.equals(failure.getMessage());
                if (failure != null && parts.size() > 1 && !tooLong) {
                    throw new SplitFailed("part " + (i + 1) + " failed: " + Reasons.of(failure));
                }
                if (failure instanceof SongProblem) throw (SongProblem) failure;
                if (failure != null) throw failure;
            }
            Collector[] collected = new Collector[parts.size()];
            for (int i = 0; i < collected.length; i++) collected[i] = parts.get(i).collected;
            return collected;
        } catch (SongProblem | SplitFailed problem) {
            throw problem;
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new SongProblem("decoding the download was stopped");
        } catch (Throwable error) {
            throw new SongProblem("the download couldn't be read: " + Reasons.of(error), error);
        } finally {
            for (Part part : parts) part.release();
        }
    }

    /** One part of the song: its extractor, decoder, and the thread its callbacks run on. */
    private static final class Part {
        final long startUs, endUs;
        final Collector collected;
        MediaExtractor extractor;
        MediaCodec codec;
        HandlerThread thread;

        Part(long startUs, long endUs, Source source) {
            this.startUs = startUs;
            this.endUs = endUs;
            collected = new Collector(source.format, startUs, endUs);
        }

        void open(File file, Source source) throws Exception {
            extractor = new MediaExtractor();
            extractor.setDataSource(file.getPath());
            extractor.selectTrack(source.track);
            if (startUs > 0) {
                // the decoder must have settled before the part's first kept packet
                long preRoll = startUs - PREROLL_US;
                long landed = -1;
                for (long margin : SEEK_MARGINS_US) {
                    extractor.seekTo(Math.max(0, preRoll - margin), MediaExtractor.SEEK_TO_PREVIOUS_SYNC);
                    landed = extractor.getSampleTime();
                    if (landedWell(landed, preRoll)) break;
                }
                if (!landedWell(landed, preRoll)) {
                    throw new SplitFailed("seeking to " + preRoll / 1000 + " ms landed at " + landed / 1000 + " ms");
                }
            }
            codec = MediaCodec.createDecoderByType(source.format.getString(MediaFormat.KEY_MIME));
            // Normal priority, not background: every one of the song's round trips waits on this thread, and at
            // background priority a busy phone (the video, the chat) stretched the decode from seconds to a minute.
            thread = new HandlerThread("TwitchMorphed-decode", Process.THREAD_PRIORITY_DEFAULT);
            thread.start();
            // The codec's callbacks rather than asking it piece by piece: with callbacks its few buffers are all
            // in flight at once (measured: about twice as fast).
            codec.setCallback(new Feeder(extractor, collected, endUs), new Handler(thread.getLooper()));
            codec.configure(source.format, null, null, 0);
        }

        void start() {
            codec.start();
        }

        /**
         * Lets the part go, in the order that's safe while its callbacks may still run: they stop doing anything,
         * their thread ends, then the codec goes, and the extractor only once nothing can be reading it.
         */
        void release() {
            collected.finish(RELEASED); // (a part already done keeps how it ended)
            boolean interrupted = Thread.interrupted(); // (the wait below must happen even when stopped)
            boolean running = false;
            if (thread != null) {
                thread.quitSafely();
                long until = System.currentTimeMillis() + 1000;
                while (thread.isAlive() && System.currentTimeMillis() < until) {
                    try {
                        thread.join(Math.max(1, until - System.currentTimeMillis()));
                    } catch (InterruptedException again) {
                        interrupted = true;
                    }
                }
                running = thread.isAlive();
            }
            if (codec != null) {
                try {
                    codec.stop();
                } catch (Exception ignored) {
                    // never started, or already stopped by its failure
                }
                try {
                    codec.release();
                } catch (Exception ignored) {
                    // released with its failure
                }
            }
            if (extractor != null) {
                if (running) {
                    // released under a callback still reading it would crash the app: left to the garbage collector
                    DebugLog.log("Song removal: a decoder thread didn't end in time, its file reader is left open");
                } else {
                    extractor.release();
                }
            }
            if (interrupted) Thread.currentThread().interrupt();
        }
    }

    /** A part's decoded sound, gathered on its codec's thread; read once done counts down. */
    private static final class Collector {
        final CountDownLatch done = new CountDownLatch(1);
        final ShortGrowable left, right;
        final long startUs, endUs;
        int rate, channels;
        boolean floats;
        float[] floatChunk = new float[0];
        short[] shortChunk = new short[0];
        Throwable failure;

        Collector(MediaFormat format, long startUs, long endUs) {
            this.startUs = startUs;
            this.endUs = endUs;
            rate = format.getInteger(MediaFormat.KEY_SAMPLE_RATE);
            channels = format.getInteger(MediaFormat.KEY_CHANNEL_COUNT);
            long durationUs = format.containsKey(MediaFormat.KEY_DURATION) ? format.getLong(MediaFormat.KEY_DURATION) : 0;
            long partUs = Math.max(0, Math.min(durationUs, endUs) - Math.max(0, startUs));
            int guess = (int) Math.min(MAX_FRAMES, Math.max(48000L * 10, partUs * 48 / 1000 + 48000));
            left = new ShortGrowable(guess);
            right = new ShortGrowable(guess);
        }

        void format(MediaFormat outFormat) {
            rate = outFormat.getInteger(MediaFormat.KEY_SAMPLE_RATE);
            channels = outFormat.getInteger(MediaFormat.KEY_CHANNEL_COUNT);
            floats = outFormat.containsKey(MediaFormat.KEY_PCM_ENCODING)
                    && outFormat.getInteger(MediaFormat.KEY_PCM_ENCODING) == AudioFormat.ENCODING_PCM_FLOAT;
        }

        /** One decoded packet into left and right, in bulk (a song is millions of samples). */
        void add(ByteBuffer pcm) throws SongProblem {
            if (floats) {
                FloatBuffer samples = pcm.asFloatBuffer();
                int count = samples.remaining();
                int frames = count / channels;
                if (left.size + frames > MAX_FRAMES) throw new SongProblem(TOO_LONG);
                if (floatChunk.length < count) floatChunk = new float[count];
                samples.get(floatChunk, 0, count);
                left.reserve(frames);
                right.reserve(frames);
                for (int f = 0, i = 0; f < frames; f++, i += channels) {
                    left.data[left.size++] = toShort(floatChunk[i]);
                    right.data[right.size++] = toShort(floatChunk[channels > 1 ? i + 1 : i]);
                }
            } else {
                ShortBuffer samples = pcm.asShortBuffer();
                int count = samples.remaining();
                int frames = count / channels;
                if (left.size + frames > MAX_FRAMES) throw new SongProblem(TOO_LONG);
                if (shortChunk.length < count) shortChunk = new short[count];
                samples.get(shortChunk, 0, count);
                left.reserve(frames);
                right.reserve(frames);
                for (int f = 0, i = 0; f < frames; f++, i += channels) {
                    left.data[left.size++] = shortChunk[i];
                    right.data[right.size++] = shortChunk[channels > 1 ? i + 1 : i];
                }
            }
        }

        /** Ends the part: with why, or (null) because it's all here. Only the first end counts. */
        void finish(Throwable why) {
            if (done.getCount() == 0) return;
            failure = why;
            done.countDown();
        }
    }

    /** Hands the part's packets to the codec as it asks, and its sound to the collector. */
    private static final class Feeder extends MediaCodec.Callback {
        private final MediaExtractor extractor;
        private final Collector collected;
        private final long endUs;
        private boolean inputDone;

        Feeder(MediaExtractor extractor, Collector collected, long endUs) {
            this.extractor = extractor;
            this.collected = collected;
            this.endUs = endUs;
        }

        @Override
        public void onInputBufferAvailable(MediaCodec codec, int index) {
            if (inputDone || collected.done.getCount() == 0) return;
            try {
                ByteBuffer buffer = codec.getInputBuffer(index);
                long time = extractor.getSampleTime();
                boolean past = endUs != Long.MAX_VALUE && time >= endUs + PAST_END_US;
                int size = buffer == null || past ? -1 : extractor.readSampleData(buffer, 0);
                if (size < 0) {
                    codec.queueInputBuffer(index, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                    inputDone = true;
                } else {
                    codec.queueInputBuffer(index, 0, size, time, 0);
                    extractor.advance();
                }
            } catch (Throwable error) {
                collected.finish(error);
            }
        }

        @Override
        public void onOutputBufferAvailable(MediaCodec codec, int index, MediaCodec.BufferInfo info) {
            if (collected.done.getCount() == 0) return;
            try {
                ByteBuffer buffer = codec.getOutputBuffer(index);
                boolean end = (info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0;
                Take take = info.size > 0 ? take(info.presentationTimeUs, collected.startUs, collected.endUs) : Take.SKIP;
                if (take == Take.END) {
                    end = true;
                } else if (take == Take.KEEP && buffer != null) {
                    buffer.position(info.offset).limit(info.offset + info.size);
                    collected.add(buffer.slice().order(ByteOrder.nativeOrder()));
                }
                codec.releaseOutputBuffer(index, false);
                if (end) collected.finish(null);
            } catch (Throwable error) {
                collected.finish(error);
            }
        }

        @Override
        public void onOutputFormatChanged(MediaCodec codec, MediaFormat format) {
            try {
                collected.format(format);
            } catch (Throwable error) { // (a vendor codec without a key): never on the app's own thread
                collected.finish(error);
            }
        }

        @Override
        public void onError(MediaCodec codec, MediaCodec.CodecException error) {
            collected.finish(error);
        }
    }

    private static short toShort(float value) {
        return (short) Math.max(-32768, Math.min(32767, Math.round(value * 32768f)));
    }

    /** A growing array of samples (a song is millions of them: no boxing). */
    static final class ShortGrowable {
        short[] data;
        int size;

        ShortGrowable(int capacity) {
            data = new short[Math.max(capacity, 1024)];
        }

        void reserve(int more) {
            if (size + more > data.length) data = java.util.Arrays.copyOf(data, Math.max(size + more, data.length + data.length / 2));
        }
    }
}
