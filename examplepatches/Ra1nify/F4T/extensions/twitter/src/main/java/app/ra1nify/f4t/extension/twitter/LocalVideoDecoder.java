package app.ra1nify.f4t.extension.twitter;

import android.media.MediaCodec;
import android.media.MediaDataSource;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Surface;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

/** In-process local video decoder using MediaExtractor and MediaCodec. */
final class LocalVideoDecoder {

    interface Listener {
        void onPrepared(long durationMs, int width, int height);

        void onFirstFrame();

        void onError();

        void onCompletion();

        void onStateChanged(boolean playing);
    }

    private interface SampleSource {
        String mime();

        MediaFormat codecFormat();

        long durationUs();

        int width();

        int height();

        /** Copies next sample into buffer; returns size or -1 at end. */
        int readSample(ByteBuffer buffer);

        int sampleFlags();

        long sampleTimeUs();

        void advance();

        void seekToUs(long timeUs);

        void release();
    }

    static final class Handle {
        volatile boolean stopped;
        volatile boolean paused;
        volatile long pendingSeekUs = -1L;
        volatile long durationMs = -1L;
        volatile long positionMs;
        volatile boolean playing;
        SampleSource source;
        MediaCodec codec;
        Thread thread;
        Listener listener;
        boolean loop;
        boolean preparedFired;
        boolean firstFrameFired;
        boolean errorFired;
        boolean completionFired;
    }

    private static final String TAG = "F4THarpy";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private LocalVideoDecoder() {
    }

    static Handle start(final File file, final Surface surface, final boolean loop,
                        final boolean autoPlay, final Listener listener) {
        if (file == null || surface == null || !file.isFile() || file.length() <= 0L) {
            postError(listener);
            return null;
        }
        final Handle handle = new Handle();
        handle.listener = listener;
        handle.loop = loop;
        handle.paused = !autoPlay;
        handle.playing = autoPlay;
        final Surface codecSurface = surface;
        try {
            Thread thread = new Thread(new Runnable() {
                @Override
                public void run() {
                    // Decode video off the UI thread.
                    SampleSource source = null;
                    try {
                        source = ExtractorSource.open(file);
                        if (source == null) {
                            source = Mp4FileSource.open(file);
                        }
                        if (source == null) {
                            Log.w(TAG, "LocalVideoDecoder: no playable source for " + file.getName());
                            fireError(handle);
                            return;
                        }
                        if (handle.stopped) {
                            source.release();
                            return;
                        }
                        handle.source = source;
                        handle.durationMs = source.durationUs() >= 0L ? source.durationUs() / 1000L : -1L;
                        int width = source.width();
                        int height = source.height();
                        MediaCodec created = MediaCodec.createDecoderByType(source.mime());
                        created.configure(source.codecFormat(), codecSurface, null, 0);
                        created.start();
                        handle.codec = created;
                        Log.i(TAG, "LocalVideoDecoder codec=" + created.getName()
                                + " mime=" + source.mime());
                        postPrepared(handle, width, height);
                        decodeLoop(handle);
                    } catch (Throwable t) {
                        Log.w(TAG, "LocalVideoDecoder start failed", t);
                        if (handle.source == null && source != null) {
                            try {
                                source.release();
                            } catch (Throwable ignored) {
                            }
                        }
                        releaseQuietly(handle);
                        fireError(handle);
                    }
                }
            }, "harpy-local-video");
            handle.thread = thread;
            thread.start();
            postState(handle, autoPlay);
            return handle;
        } catch (Throwable t) {
            Log.w(TAG, "LocalVideoDecoder thread start failed", t);
            releaseQuietly(handle);
            postError(listener);
            return null;
        }
    }

    static void play(Object handleObj) {
        Handle handle = asHandle(handleObj);
        if (handle == null || handle.stopped) return;
        handle.paused = false;
        handle.playing = true;
        postState(handle, true);
    }

    static void pause(Object handleObj) {
        Handle handle = asHandle(handleObj);
        if (handle == null || handle.stopped) return;
        handle.paused = true;
        handle.playing = false;
        postState(handle, false);
    }

    static void seekTo(Object handleObj, long positionMs) {
        Handle handle = asHandle(handleObj);
        if (handle == null || handle.stopped) return;
        handle.pendingSeekUs = Math.max(0L, positionMs) * 1000L;
    }

    static long getPositionMs(Object handleObj) {
        Handle handle = asHandle(handleObj);
        return handle != null && !handle.stopped ? handle.positionMs : 0L;
    }

    static long getDurationMs(Object handleObj) {
        Handle handle = asHandle(handleObj);
        return handle != null && !handle.stopped ? handle.durationMs : 0L;
    }

    static boolean isPlaying(Object handleObj) {
        Handle handle = asHandle(handleObj);
        return handle != null && !handle.stopped && handle.playing;
    }

    static void release(Object handleObj) {
        Handle handle = asHandle(handleObj);
        if (handle == null) return;
        handle.stopped = true;
        handle.playing = false;
    }

    // ---- decode loop (shared by both sources) ----

    private static void decodeLoop(Handle handle) {
        MediaCodec codec = handle.codec;
        SampleSource source = handle.source;
        MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
        boolean inputEos = false;
        boolean sampleLogged = false;
        boolean clockAnchored = false;
        long clockBasePtsUs = 0L;
        long clockBaseNs = 0L;
        long lastPtsUs = -1L;
        long lastDeltaUs = 33_333L;
        try {
            while (!handle.stopped) {
                if (handle.paused) {
                    // Re-anchor clock on resume.
                    clockAnchored = false;
                    sleepQuiet(20L);
                    continue;
                }
                long pendingSeek = handle.pendingSeekUs;
                if (pendingSeek >= 0L) {
                    handle.pendingSeekUs = -1L;
                    clockAnchored = false;
                    lastPtsUs = -1L;
                    try {
                        source.seekToUs(pendingSeek);
                        codec.flush();
                        inputEos = false;
                    } catch (Throwable t) {
                        fireError(handle);
                        break;
                    }
                }
                if (!inputEos) {
                    int inIndex = codec.dequeueInputBuffer(10000L);
                    if (inIndex >= 0) {
                        ByteBuffer inBuf = codec.getInputBuffer(inIndex);
                        int size = inBuf != null ? source.readSample(inBuf) : -1;
                        if (size == -2) {
                            Log.w(TAG, "LocalVideoDecoder sample exceeds input buffer,"
                                    + " cannot feed source=" + source.getClass().getSimpleName());
                            fireError(handle);
                            break;
                        }
                        if (!sampleLogged) {
                            sampleLogged = true;
                            Log.i(TAG, "LocalVideoDecoder first feed size=" + size
                                    + " cap=" + (inBuf != null ? inBuf.capacity() : -1)
                                    + " pts=" + source.sampleTimeUs());
                        }
                        if (size >= 0 && inBuf != null) {
                            long pts = Math.max(source.sampleTimeUs(), 0L);
                            int flags = source.sampleFlags();
                            codec.queueInputBuffer(inIndex, 0, size, pts, flags);
                            source.advance();
                        } else {
                            codec.queueInputBuffer(inIndex, 0, 0, 0L,
                                    MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                            inputEos = true;
                        }
                    }
                }
                int outIndex = codec.dequeueOutputBuffer(info, 10000L);
                if (outIndex >= 0) {
                    boolean isConfig = (info.flags
                            & MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0;
                    boolean isEos = (info.flags
                            & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0;
                    boolean hasFrame = !isConfig && !(isEos && info.size <= 0
                            && handle.firstFrameFired);
                    if (hasFrame) {
                        long ptsUs = Math.max(0L, info.presentationTimeUs);
                        long nowNs = System.nanoTime();
                        if (!clockAnchored || ptsUs < clockBasePtsUs) {
                            clockAnchored = true;
                            clockBasePtsUs = ptsUs;
                            clockBaseNs = nowNs;
                        } else {
                            long targetNs = clockBaseNs + (ptsUs - clockBasePtsUs) * 1000L;
                            long waitNs = targetNs - nowNs;
                            // Wait in short slices.
                            while (waitNs > 2_000_000L && !handle.stopped
                                    && handle.pendingSeekUs < 0L) {
                                if (handle.paused) {
                                    clockAnchored = false;
                                    sleepQuiet(20L);
                                    if (!handle.paused) {
                                        clockAnchored = true;
                                        clockBasePtsUs = ptsUs;
                                        clockBaseNs = System.nanoTime();
                                        targetNs = clockBaseNs;
                                    }
                                    waitNs = targetNs - System.nanoTime();
                                    continue;
                                }
                                long sleepMs = Math.min(15L, waitNs / 1_000_000L);
                                if (sleepMs > 0L) {
                                    sleepQuiet(sleepMs);
                                } else {
                                    break;
                                }
                                waitNs = targetNs - System.nanoTime();
                            }
                            // Re-anchor when behind wall clock.
                            if (waitNs < -250_000_000L && clockAnchored) {
                                clockBasePtsUs = ptsUs;
                                clockBaseNs = System.nanoTime();
                            }
                        }
                        if (lastPtsUs >= 0L && ptsUs > lastPtsUs) {
                            long delta = ptsUs - lastPtsUs;
                            if (delta >= 8_000L && delta <= 250_000L) {
                                lastDeltaUs = delta;
                            }
                        }
                        lastPtsUs = ptsUs;
                    }
                    boolean render = hasFrame && !handle.stopped && handle.pendingSeekUs < 0L;
                    codec.releaseOutputBuffer(outIndex, render);
                    if (render) {
                        handle.positionMs = Math.max(0L, info.presentationTimeUs / 1000L);
                        if (!handle.firstFrameFired) {
                            handle.firstFrameFired = true;
                            Log.i(TAG, "LocalVideoDecoder first frame ptsUs="
                                    + info.presentationTimeUs);
                            postFirstFrame(handle);
                        }
                    }
                    if (isEos) {
                        if (handle.loop) {
                            if (clockAnchored && lastPtsUs >= clockBasePtsUs) {
                                long loopEndNs = clockBaseNs
                                        + (lastPtsUs + lastDeltaUs - clockBasePtsUs) * 1000L;
                                long waitNs = loopEndNs - System.nanoTime();
                                while (waitNs > 2_000_000L && !handle.stopped
                                        && !handle.paused && handle.pendingSeekUs < 0L) {
                                    long sleepMs = Math.min(15L, waitNs / 1_000_000L);
                                    if (sleepMs <= 0L) break;
                                    sleepQuiet(sleepMs);
                                    waitNs = loopEndNs - System.nanoTime();
                                }
                            }
                            clockAnchored = false;
                            lastPtsUs = -1L;
                            try {
                                source.seekToUs(0L);
                                codec.flush();
                                inputEos = false;
                            } catch (Throwable t) {
                                fireError(handle);
                                break;
                            }
                        } else {
                            fireCompletionOnce(handle);
                            break;
                        }
                    }
                }
            }
        } catch (Throwable t) {
            if (!handle.stopped) {
                Log.w(TAG, "LocalVideoDecoder loop failed", t);
                fireError(handle);
            }
        } finally {
            releaseQuietly(handle);
        }
    }

    private static void releaseQuietly(Handle handle) {
        if (handle.codec != null) {
            try {
                handle.codec.stop();
            } catch (Throwable ignored) {
            }
            try {
                handle.codec.release();
            } catch (Throwable ignored) {
            }
            handle.codec = null;
        }
        if (handle.source != null) {
            try {
                handle.source.release();
            } catch (Throwable ignored) {
            }
            handle.source = null;
        }
    }

    // ---- source 1: MediaExtractor over an in-memory MediaDataSource ----

    private static final class ExtractorSource implements SampleSource {
        private final MediaExtractor extractor;
        private final MediaDataSource dataSource;
        private final MediaFormat format;
        private final int track;

        private ExtractorSource(MediaExtractor extractor, MediaDataSource dataSource,
                                MediaFormat format, int track) {
            this.extractor = extractor;
            this.dataSource = dataSource;
            this.format = format;
            this.track = track;
        }

        static SampleSource open(final File file) {
            MediaExtractor extractor = null;
            try {
                final RandomAccessFile raf = new RandomAccessFile(file, "r");
                MediaDataSource dataSource = new MediaDataSource() {
                    @Override
                    public int readAt(long position, byte[] buffer, int offset, int size)
                            throws IOException {
                        if (size <= 0) return 0;
                        synchronized (raf) {
                            raf.seek(position);
                            int n = raf.read(buffer, offset, size);
                            return Math.max(n, -1);
                        }
                    }

                    @Override
                    public long getSize() throws IOException {
                        return raf.length();
                    }

                    @Override
                    public void close() throws IOException {
                        raf.close();
                    }
                };
                extractor = new MediaExtractor();
                extractor.setDataSource(dataSource);
                StringBuilder trackInfo = new StringBuilder();
                for (int i = 0; i < extractor.getTrackCount(); i++) {
                    MediaFormat candidate = extractor.getTrackFormat(i);
                    String mime = candidate.getString(MediaFormat.KEY_MIME);
                    if (trackInfo.length() > 0) trackInfo.append(',');
                    trackInfo.append(mime);
                    if (mime != null && mime.startsWith("video/")) {
                        extractor.selectTrack(i);
                        Log.i(TAG, "LocalVideoDecoder extractor tracks="
                                + extractor.getTrackCount() + " mimes=" + trackInfo);
                        return new ExtractorSource(extractor, dataSource, candidate, i);
                    }
                }
                Log.w(TAG, "LocalVideoDecoder extractor found no video track, tracks="
                        + extractor.getTrackCount() + " mimes=" + trackInfo);
                try {
                    extractor.release();
                } catch (Throwable ignored) {
                }
                try {
                    dataSource.close();
                } catch (Throwable ignored) {
                }
                return null;
            } catch (Throwable t) {
                Log.w(TAG, "LocalVideoDecoder extractor open failed", t);
                if (extractor != null) {
                    try {
                        extractor.release();
                    } catch (Throwable ignored) {
                    }
                }
                return null;
            }
        }

        @Override
        public String mime() {
            return format.getString(MediaFormat.KEY_MIME);
        }

        @Override
        public MediaFormat codecFormat() {
            return format;
        }

        @Override
        public long durationUs() {
            return format.containsKey(MediaFormat.KEY_DURATION)
                    ? format.getLong(MediaFormat.KEY_DURATION) : -1L;
        }

        @Override
        public int width() {
            return format.containsKey(MediaFormat.KEY_WIDTH)
                    ? format.getInteger(MediaFormat.KEY_WIDTH) : 0;
        }

        @Override
        public int height() {
            return format.containsKey(MediaFormat.KEY_HEIGHT)
                    ? format.getInteger(MediaFormat.KEY_HEIGHT) : 0;
        }

        @Override
        public int readSample(ByteBuffer buffer) {
            return extractor.readSampleData(buffer, 0);
        }

        @Override
        public int sampleFlags() {
            int f = extractor.getSampleFlags();
            return (f & MediaExtractor.SAMPLE_FLAG_SYNC) != 0
                    ? MediaCodec.BUFFER_FLAG_KEY_FRAME : 0;
        }

        @Override
        public long sampleTimeUs() {
            return extractor.getSampleTime();
        }

        @Override
        public void advance() {
            extractor.advance();
        }

        @Override
        public void seekToUs(long timeUs) {
            extractor.seekTo(timeUs, MediaExtractor.SEEK_TO_CLOSEST_SYNC);
        }

        @Override
        public void release() {
            try {
                extractor.release();
            } catch (Throwable ignored) {
            }
            try {
                dataSource.close();
            } catch (Throwable ignored) {
            }
        }
    }

    // ---- source 2: minimal built-in MP4 demuxer over an in-memory byte[] ----

    private static final class Mp4FileSource implements SampleSource {
        private static final long MAX_DEMUX_BYTES = 48L * 1024L * 1024L;

        private final byte[] data;
        private final MediaFormat format;
        private final long[] sampleOffsets;
        private final int[] sampleSizes;
        private final long[] samplePtsUs;
        private final boolean[] sampleSync;
        private final int nalLengthSize;
        private final long durationUs;
        private int index;

        private Mp4FileSource(byte[] data, MediaFormat format,
                              long[] sampleOffsets, int[] sampleSizes,
                              long[] samplePtsUs, boolean[] sampleSync,
                              int nalLengthSize, long durationUs) {
            this.data = data;
            this.format = format;
            this.sampleOffsets = sampleOffsets;
            this.sampleSizes = sampleSizes;
            this.samplePtsUs = samplePtsUs;
            this.sampleSync = sampleSync;
            this.nalLengthSize = nalLengthSize;
            this.durationUs = durationUs;
        }

        static SampleSource open(File file) {
            try {
                if (file.length() > MAX_DEMUX_BYTES) {
                    Log.w(TAG, "LocalVideoDecoder demuxer skipped: file too large");
                    return null;
                }
                byte[] data = readAll(file);
                if (data == null || data.length < 16) return null;

                long moovPos = -1L;
                long moovEnd = -1L;
                long pos = 0L;
                while (pos + 8 <= data.length) {
                    long size = u32(data, (int) pos);
                    String type = typeAt(data, (int) pos + 4);
                    long header = 8L;
                    if (size == 1L) {
                        size = u64(data, (int) pos + 8);
                        header = 16L;
                    } else if (size == 0L) {
                        size = data.length - pos;
                    }
                    if (size < header) break;
                    if ("moov".equals(type)) {
                        moovPos = pos + header;
                        moovEnd = pos + size;
                        break;
                    }
                    pos += size;
                }
                if (moovPos < 0L) return null;
                long mdiaPos = -1L;
                long mdiaEnd = -1L;
                long scanPos = moovPos;
                while (scanPos + 8 <= moovEnd) {
                    long tSize = u32(data, (int) scanPos);
                    String tType = typeAt(data, (int) scanPos + 4);
                    long tHeader = 8L;
                    if (tSize == 1L) {
                        tSize = u64(data, (int) scanPos + 8);
                        tHeader = 16L;
                    } else if (tSize == 0L) {
                        tSize = moovEnd - scanPos;
                    }
                    if (tSize < tHeader || scanPos + tSize > moovEnd) break;
                    if ("trak".equals(tType)) {
                        long tEnd = scanPos + tSize;
                        long candMdia = findBox(data, "mdia", (int) (scanPos + tHeader), (int) tEnd);
                        if (candMdia >= 0L) {
                            long candMdiaEnd = boxEnd(data, (int) candMdia);
                            long candHdlr = findBox(data, "hdlr", (int) candMdia + 8, (int) candMdiaEnd);
                            if (candHdlr >= 0L && "vide".equals(typeAt(data, (int) candHdlr + 16))) {
                                mdiaPos = candMdia;
                                mdiaEnd = candMdiaEnd;
                                break;
                            }
                        }
                    }
                    scanPos += tSize;
                }
                if (mdiaPos < 0L) return null;
                long minfPos = findBox(data, "minf", (int) mdiaPos + 8, (int) mdiaEnd);
                if (minfPos < 0L) return null;
                long stblPos = findBox(data, "stbl", (int) minfPos + 8,
                        (int) boxEnd(data, (int) minfPos));
                if (stblPos < 0L) return null;
                long stblEnd = boxEnd(data, (int) stblPos);

                long timescale = 1L;
                long mdhdPos = findBox(data, "mdhd", (int) mdiaPos + 8, (int) mdiaEnd);
                if (mdhdPos >= 0L) {
                    int version = u8(data, (int) mdhdPos + 8);
                    long tsOff = version == 1 ? mdhdPos + 8 + 4 + 16 : mdhdPos + 8 + 4 + 8;
                    timescale = u32(data, (int) tsOff);
                    if (timescale <= 0L) timescale = 1L;
                }

                long stsdPos = findBox(data, "stsd", (int) stblPos + 8, (int) stblEnd);
                if (stsdPos < 0L) return null;
                long entryCount = u32(data, (int) stsdPos + 12);
                if (entryCount <= 0L) return null;
                long entryPos = stsdPos + 16;
                long entrySize = u32(data, (int) entryPos);
                if (entrySize < 86L || entryPos + entrySize > data.length) return null;
                String codecType = typeAt(data, (int) entryPos + 4);
                if (!"avc1".equals(codecType) && !"hvc1".equals(codecType)
                        && !"hev1".equals(codecType)) {
                    Log.w(TAG, "LocalVideoDecoder demuxer unsupported codec " + codecType);
                    return null;
                }
                int width = u16(data, (int) entryPos + 32);
                int height = u16(data, (int) entryPos + 34);
                byte[] csd0 = null;
                byte[] csd1 = null;
                int nalLengthSize = 4;
                long avcCPos = findBox(data, "avcC", (int) entryPos + 86,
                        (int) (entryPos + entrySize));
                long hvcCPos = findBox(data, "hvcC", (int) entryPos + 86,
                        (int) (entryPos + entrySize));
                if (avcCPos >= 0L) {
                    long avcEnd = boxEnd(data, (int) avcCPos);
                    byte[] avc = copyRange(data, (int) avcCPos + 8,
                            (int) (avcEnd - (avcCPos + 8)));
                    if (avc.length > 4) {
                        nalLengthSize = (avc[4] & 0x03) + 1;
                    }
                    byte[][] spsPps = parseAvcC(avc);
                    csd0 = spsPps[0] != null ? annexB(spsPps[0]) : null;
                    csd1 = spsPps[1] != null ? annexB(spsPps[1]) : null;
                } else if (hvcCPos >= 0L) {
                    long hvcEnd = boxEnd(data, (int) hvcCPos);
                    byte[] hvc = copyRange(data, (int) hvcCPos + 8,
                            (int) (hvcEnd - (hvcCPos + 8)));
                    if (hvc.length > 21) {
                        nalLengthSize = (hvc[21] & 0x03) + 1;
                    }
                    byte[][] csd = parseHvcC(hvc);
                    csd0 = csd[0];
                    csd1 = csd[1];
                }
                if (csd0 == null) return null;
                MediaFormat format = new MediaFormat();
                format.setString(MediaFormat.KEY_MIME,
                        "hvc1".equals(codecType) || "hev1".equals(codecType)
                                ? "video/hevc" : "video/avc");
                format.setInteger(MediaFormat.KEY_WIDTH, width);
                format.setInteger(MediaFormat.KEY_HEIGHT, height);
                format.setByteBuffer("csd-0", ByteBuffer.wrap(csd0));
                if (csd1 != null && csd1.length > 0) {
                    format.setByteBuffer("csd-1", ByteBuffer.wrap(csd1));
                }

                long[] dts = readStts(data, (int) stblPos + 8, (int) stblEnd);
                if (dts == null || dts.length == 0) return null;
                long[] ctts = readCtts(data, (int) stblPos + 8, (int) stblEnd, dts.length);
                long[] ptsUs = new long[dts.length];
                long durationTicks = 0L;
                for (int i = 0; i < dts.length; i++) {
                    long ptsTicks = dts[i] + (ctts != null ? ctts[i] : 0L);
                    ptsUs[i] = ptsTicks * 1000000L / timescale;
                    durationTicks = Math.max(durationTicks, ptsTicks);
                }
                int sampleCount = dts.length;

                long stszPos = findBox(data, "stsz", (int) stblPos + 8, (int) stblEnd);
                if (stszPos < 0L) return null;
                long uniformSize = u32(data, (int) stszPos + 12);
                long stszCount = u32(data, (int) stszPos + 16);
                if (stszCount != sampleCount) return null;
                int[] sizes = new int[sampleCount];
                if (uniformSize > 0L) {
                    for (int i = 0; i < sampleCount; i++) sizes[i] = (int) uniformSize;
                } else {
                    for (int i = 0; i < sampleCount; i++) {
                        sizes[i] = (int) u32(data, (int) (stszPos + 20 + (long) i * 4L));
                    }
                }

                long[] chunkOffsets = readChunkOffsets(data, (int) stblPos + 8, (int) stblEnd);
                if (chunkOffsets == null || chunkOffsets.length == 0) return null;
                long stscPos = findBox(data, "stsc", (int) stblPos + 8, (int) stblEnd);
                if (stscPos < 0L) return null;
                int entryCountStsc = (int) u32(data, (int) stscPos + 12);
                int[] firstChunkOfRun = new int[entryCountStsc];
                int[] samplesPerChunk = new int[entryCountStsc];
                for (int i = 0; i < entryCountStsc; i++) {
                    long at = stscPos + 16 + (long) i * 12L;
                    firstChunkOfRun[i] = (int) u32(data, (int) at);
                    samplesPerChunk[i] = (int) u32(data, (int) at + 4);
                }
                long[] offsets = new long[sampleCount];
                int sampleIdx = 0;
                for (int chunk = 1; chunk <= chunkOffsets.length && sampleIdx < sampleCount; chunk++) {
                    int run = 0;
                    for (int r = 0; r < entryCountStsc; r++) {
                        if (firstChunkOfRun[r] <= chunk) run = r;
                    }
                    int perChunk = samplesPerChunk[run];
                    long offset = chunkOffsets[chunk - 1];
                    for (int k = 0; k < perChunk && sampleIdx < sampleCount; k++) {
                        offsets[sampleIdx] = offset;
                        offset += sizes[sampleIdx];
                        sampleIdx++;
                    }
                }
                if (sampleIdx != sampleCount) return null;
                long durationUs = durationTicks * 1000000L / timescale;
                int maxSampleSize = 0;
                for (int sz : sizes) {
                    if (sz > maxSampleSize) maxSampleSize = sz;
                }
                if (maxSampleSize > 0) {
                    format.setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, maxSampleSize + 1024);
                }
                boolean[] syncFlags = readStss(data, (int) stblPos + 8, (int) stblEnd, sampleCount);
                format.setLong(MediaFormat.KEY_DURATION, durationUs);
                Log.i(TAG, "LocalVideoDecoder demuxed codec=" + codecType
                        + " samples=" + sampleCount + " " + width + "x" + height
                        + " durUs=" + durationUs + " nalLen=" + nalLengthSize);
                return new Mp4FileSource(data, format, offsets, sizes, ptsUs,
                        syncFlags, nalLengthSize, durationUs);
            } catch (Throwable t) {
                Log.w(TAG, "LocalVideoDecoder demuxer open failed", t);
                return null;
            }
        }

        private static byte[] readAll(File file) throws IOException {
            FileInputStream fis = new FileInputStream(file);
            try {
                java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
                byte[] buf = new byte[65536];
                int n;
                while ((n = fis.read(buf)) != -1) {
                    out.write(buf, 0, n);
                }
                return out.toByteArray();
            } finally {
                try {
                    fis.close();
                } catch (Throwable ignored) {
                }
            }
        }

        private static byte[][] parseAvcC(byte[] avc) {
            int numSps = avc.length > 5 ? avc[5] & 0x1f : 0;
            int p = 6;
            byte[] sps = null;
            byte[] pps = null;
            if (p + 2 <= avc.length) {
                int spsLen = ((avc[p] & 0xff) << 8) | (avc[p + 1] & 0xff);
                p += 2;
                if (numSps > 0 && p + spsLen <= avc.length) {
                    sps = copyRange(avc, p, spsLen);
                    p += spsLen;
                }
            }
            if (p < avc.length) {
                int numPps = avc[p] & 0xff;
                p++;
                if (p + 2 <= avc.length) {
                    int ppsLen = ((avc[p] & 0xff) << 8) | (avc[p + 1] & 0xff);
                    p += 2;
                    if (numPps > 0 && p + ppsLen <= avc.length) {
                        pps = copyRange(avc, p, ppsLen);
                    }
                }
            }
            return new byte[][]{sps, pps};
        }

        private static byte[][] parseHvcC(byte[] hvc) {
            byte[] sps = null;
            byte[] pps = null;
            if (hvc.length < 23) return new byte[][]{null, null};
            int p = 22;
            int numArrays = hvc[p++] & 0xff;
            for (int a = 0; a < numArrays && p + 3 <= hvc.length; a++) {
                int type = hvc[p++] & 0x3f;
                int count = ((hvc[p] & 0xff) << 8) | (hvc[p + 1] & 0xff);
                p += 2;
                for (int n = 0; n < count && p + 2 <= hvc.length; n++) {
                    int len = ((hvc[p] & 0xff) << 8) | (hvc[p + 1] & 0xff);
                    p += 2;
                    if (p + len > hvc.length) break;
                    if (type == 33 && sps == null) sps = annexB(copyRange(hvc, p, len));
                    if (type == 34 && pps == null) pps = annexB(copyRange(hvc, p, len));
                    p += len;
                }
            }
            return new byte[][]{sps, pps};
        }

        private static byte[] copyRange(byte[] src, int off, int len) {
            byte[] out = new byte[len];
            System.arraycopy(src, off, out, 0, len);
            return out;
        }

        private static byte[] annexB(byte[] nal) {
            if (nal == null) return null;
            byte[] out = new byte[nal.length + 4];
            out[0] = 0;
            out[1] = 0;
            out[2] = 0;
            out[3] = 1;
            System.arraycopy(nal, 0, out, 4, nal.length);
            return out;
        }

        private static long[] readStts(byte[] data, int start, int end) {
            long pos = findBox(data, "stts", start, end);
            if (pos < 0L) return null;
            int entryCount = (int) u32(data, (int) pos + 12);
            List<Long> counts = new ArrayList<>();
            List<Long> deltas = new ArrayList<>();
            long total = 0L;
            long at = pos + 16;
            for (int i = 0; i < entryCount; i++) {
                long runCount = u32(data, (int) at);
                long delta = u32(data, (int) at + 4);
                at += 8;
                counts.add(runCount);
                deltas.add(delta);
                total += runCount;
            }
            if (total <= 0L || total > 1000000L) return null;
            long[] dts = new long[(int) total];
            long cur = 0L;
            int idx = 0;
            for (int i = 0; i < counts.size(); i++) {
                long runCount = counts.get(i);
                long delta = deltas.get(i);
                for (long k = 0; k < runCount; k++) {
                    dts[idx++] = cur;
                    cur += delta;
                }
            }
            return dts;
        }

        private static long[] readCtts(byte[] data, int start, int end, int sampleCount) {
            long pos = findBox(data, "ctts", start, end);
            if (pos < 0L) return null;
            int version = u8(data, (int) pos + 8);
            int count = (int) u32(data, (int) pos + 12);
            long[] offsetArr = new long[sampleCount];
            long at = pos + 16;
            int idx = 0;
            for (int i = 0; i < count && at + 8 <= end; i++) {
                long runCount = u32(data, (int) at);
                // ctts v0/v1 entries are 8 bytes each.
                long off = version == 1 ? i32(data, (int) at + 4) : u32(data, (int) at + 4);
                at += 8;
                for (long k = 0; k < runCount && idx < sampleCount; k++) {
                    offsetArr[idx++] = off;
                }
            }
            return offsetArr;
        }

        private static long[] readChunkOffsets(byte[] data, int start, int end) {
            long pos = findBox(data, "stco", start, end);
            boolean wide = false;
            if (pos < 0L) {
                pos = findBox(data, "co64", start, end);
                wide = true;
            }
            if (pos < 0L) return null;
            int count = (int) u32(data, (int) pos + 12);
            long[] offsets = new long[count];
            long at = pos + 16;
            for (int i = 0; i < count; i++) {
                offsets[i] = wide ? u64(data, (int) at) : u32(data, (int) at);
                at += wide ? 8 : 4;
            }
            return offsets;
        }

        private static long findBox(byte[] data, String type, int start, int end) {
            long pos = start;
            long limit = Math.min((long) end, (long) data.length);
            while (pos + 8 <= limit) {
                long size = u32(data, (int) pos);
                String t = typeAt(data, (int) pos + 4);
                if (size < 8L) return -1L;
                if (type.equals(t)) return pos;
                pos += size;
            }
            return -1L;
        }

        private static long boxEnd(byte[] data, int boxPos) {
            long size = u32(data, boxPos);
            if (size == 1L) return boxPos + u64(data, boxPos + 8);
            if (size == 0L) return data.length;
            return boxPos + size;
        }

        private static long u32(byte[] data, int pos) {
            return ((long) (data[pos] & 0xff) << 24)
                    | ((long) (data[pos + 1] & 0xff) << 16)
                    | ((long) (data[pos + 2] & 0xff) << 8)
                    | ((long) (data[pos + 3] & 0xff));
        }

        private static long u64(byte[] data, int pos) {
            return (u32(data, pos) << 32) | u32(data, pos + 4);
        }

        private static boolean[] readStss(byte[] data, int start, int end, int sampleCount) {
            long pos = findBox(data, "stss", start, end);
            boolean[] sync = new boolean[sampleCount];
            if (pos < 0L) {
                for (int i = 0; i < sampleCount; i++) sync[i] = true;
                return sync;
            }
            int count = (int) u32(data, (int) pos + 12);
            long at = pos + 16;
            for (int i = 0; i < count && at + 4 <= end; i++) {
                int sampleNum = (int) u32(data, (int) at);
                at += 4;
                int idx = sampleNum - 1;
                if (idx >= 0 && idx < sampleCount) sync[idx] = true;
            }
            if (sampleCount > 0) sync[0] = true;
            return sync;
        }

        private static int i32(byte[] data, int pos) {
            return ((data[pos] & 0xff) << 24)
                    | ((data[pos + 1] & 0xff) << 16)
                    | ((data[pos + 2] & 0xff) << 8)
                    | (data[pos + 3] & 0xff);
        }

        private static long u64Signed(byte[] data, int pos) {
            return u64(data, pos);
        }

        private static int u16(byte[] data, int pos) {
            return ((data[pos] & 0xff) << 8) | (data[pos + 1] & 0xff);
        }

        private static int u8(byte[] data, int pos) {
            return data[pos] & 0xff;
        }

        private static String typeAt(byte[] data, int pos) {
            return new String(data, pos, 4, java.nio.charset.StandardCharsets.US_ASCII);
        }

        @Override
        public String mime() {
            return format.getString(MediaFormat.KEY_MIME);
        }

        @Override
        public MediaFormat codecFormat() {
            return format;
        }

        @Override
        public long durationUs() {
            return durationUs;
        }

        @Override
        public int width() {
            return format.getInteger(MediaFormat.KEY_WIDTH);
        }

        @Override
        public int height() {
            return format.getInteger(MediaFormat.KEY_HEIGHT);
        }

        @Override
        public int readSample(ByteBuffer buffer) {
            if (index >= sampleSizes.length) return -1;
            int offset = (int) sampleOffsets[index];
            int size = sampleSizes[index];
            if (offset < 0 || size <= 0 || offset + size > data.length) return -1;
            // Convert length-prefixed AVCC/HVCC NAL units into Annex-B start codes for MediaCodec.
            int p = offset;
            int end = offset + size;
            int startPos = buffer.position();
            int written = 0;
            boolean validAvcc = true;
            while (p < end) {
                if (p + nalLengthSize > end) {
                    validAvcc = false;
                    break;
                }
                int nalLen = 0;
                for (int k = 0; k < nalLengthSize; k++) {
                    nalLen = (nalLen << 8) | (data[p + k] & 0xff);
                }
                p += nalLengthSize;
                if (nalLen <= 0 || p + nalLen > end) {
                    validAvcc = false;
                    break;
                }
                if (buffer.remaining() < 4 + nalLen) {
                    buffer.position(startPos);
                    return -2;
                }
                buffer.put((byte) 0).put((byte) 0).put((byte) 0).put((byte) 1);
                buffer.put(data, p, nalLen);
                written += 4 + nalLen;
                p += nalLen;
            }
            if (validAvcc && written > 0) {
                return written;
            }
            buffer.position(startPos);
            if (buffer.remaining() < size) return -2;
            buffer.put(data, offset, size);
            return size;
        }

        @Override
        public int sampleFlags() {
            if (index >= 0 && index < sampleSync.length && sampleSync[index]) {
                return MediaCodec.BUFFER_FLAG_KEY_FRAME;
            }
            return 0;
        }

        @Override
        public long sampleTimeUs() {
            return index < samplePtsUs.length ? samplePtsUs[index] : -1L;
        }

        @Override
        public void advance() {
            index++;
        }

        @Override
        public void seekToUs(long timeUs) {
            int best = 0;
            for (int i = 0; i < samplePtsUs.length; i++) {
                if (samplePtsUs[i] <= timeUs && sampleSync[i]) {
                    best = i;
                }
            }
            index = best;
        }

        @Override
        public void release() {
            // byte[] source: nothing to close.
        }
    }

    // ---- listener dispatch helpers ----

    private static void postPrepared(final Handle handle, final int width, final int height) {
        if (handle.preparedFired || handle.listener == null) return;
        handle.preparedFired = true;
        final long duration = handle.durationMs;
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                if (!handle.stopped && handle.listener != null) {
                    handle.listener.onPrepared(duration, width, height);
                }
            }
        });
    }

    private static void postFirstFrame(final Handle handle) {
        if (handle.listener == null) return;
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                if (!handle.stopped && handle.listener != null) {
                    handle.listener.onFirstFrame();
                }
            }
        });
    }

    private static void postState(final Handle handle, final boolean playing) {
        if (handle.listener == null) return;
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                if (handle.listener != null) handle.listener.onStateChanged(playing);
            }
        });
    }

    private static void fireError(final Handle handle) {
        if (handle.errorFired) return;
        handle.errorFired = true;
        handle.playing = false;
        if (handle.listener == null) return;
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                if (handle.listener != null) handle.listener.onError();
            }
        });
    }

    private static void fireCompletionOnce(final Handle handle) {
        if (handle.completionFired) return;
        handle.completionFired = true;
        handle.playing = false;
        if (handle.listener == null) return;
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                if (handle.listener != null) handle.listener.onCompletion();
            }
        });
    }

    private static void postError(final Listener listener) {
        if (listener == null) return;
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                listener.onError();
            }
        });
    }

    private static Handle asHandle(Object handleObj) {
        return handleObj instanceof Handle ? (Handle) handleObj : null;
    }

    private static void sleepQuiet(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }
}
