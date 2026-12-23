package app.tikkamasalla.stremio.oneahead.demux;

import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaCodecList;
import android.media.MediaFormat;
import android.os.Build;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Locale;

/**
 * The Android side: one synchronous MediaCodec. Software decoders first by name, so a Dolby
 * hardware instance the player is using is never contended; a busy or missing decoder is a clean
 * failure, never a wait. The feed and drain loop is {@link CodecPump}.
 */
public final class MediaCodecAudioDecoder implements AudioDecoder {
    private static final long WAIT_US = 10_000;
    private static final long STUCK_MS = 5_000;

    /** Lowers the calling thread: background cgroup, below the player's threads. */
    public static void lowerThreadPriority() {
        android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND
                + android.os.Process.THREAD_PRIORITY_LESS_FAVORABLE);
    }

    public static final class Factory implements AudioDecoder.Factory {
        private final boolean allowHardware;

        /** @param allowHardware false keeps away from every vendor decoder, for instance while Dolby audio plays */
        public Factory(boolean allowHardware) {
            this.allowHardware = allowHardware;
        }

        @Override
        public boolean canDecode(String mime) {
            return find(mime, allowHardware) != null;
        }

        @Override
        public boolean isSoftware(String mime) {
            return find(mime, false) != null;
        }

        @Override
        public AudioDecoder create(TrackInfo track, Output output) throws DemuxException {
            String name = find(track.mime, allowHardware);
            if (name == null) throw new DemuxException(DemuxException.Kind.DECODER_MISSING, track.mime);
            byte[][] csd = CodecConfig.csd(track);
            if (csd == null) throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "bad codec data");
            MediaFormat format = MediaFormat.createAudioFormat(track.mime, track.sampleRate, Math.max(1, track.channels));
            for (int i = 0; i < csd.length; i++) format.setByteBuffer("csd-" + i, ByteBuffer.wrap(csd[i]));
            format.setInteger(MediaFormat.KEY_PRIORITY, 1); // Not real time.
            format.setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 256 * 1024);
            format.setInteger(MediaFormat.KEY_PCM_ENCODING, PCM_16BIT);
            MediaCodec codec = null;
            try {
                codec = MediaCodec.createByCodecName(name);
                codec.configure(format, null, null, 0);
                codec.start();
                return new MediaCodecAudioDecoder(codec, output, track, name);
            } catch (IOException | RuntimeException busy) {
                if (codec != null) codec.release();
                throw new DemuxException(DemuxException.Kind.DECODER_BUSY, name + " " + busy.getClass().getSimpleName());
            }
        }

        private static String find(String mime, boolean allowHardware) {
            if (mime == null) return null;
            String hardware = null;
            for (MediaCodecInfo info : new MediaCodecList(MediaCodecList.REGULAR_CODECS).getCodecInfos()) {
                if (info.isEncoder()) continue;
                for (String type : info.getSupportedTypes()) {
                    if (!type.equalsIgnoreCase(mime)) continue;
                    String n = info.getName().toLowerCase(Locale.ROOT);
                    boolean software = n.startsWith("c2.android.") || n.startsWith("omx.google.")
                            || (Build.VERSION.SDK_INT >= 29 && info.isSoftwareOnly() && !info.isVendor());
                    if (software) return info.getName();
                    if (hardware == null) hardware = info.getName();
                }
            }
            return allowHardware ? hardware : null;
        }
    }

    private final MediaCodec codec;
    private final CodecPump pump;
    private final boolean vorbis;
    private final String codecName;

    private MediaCodecAudioDecoder(MediaCodec codec, Output output, TrackInfo track, String codecName) {
        this.codec = codec;
        this.pump = new CodecPump(new McPort(codec), output, Math.max(1, track.channels), track.sampleRate, WAIT_US, STUCK_MS);
        this.vorbis = "audio/vorbis".equals(track.mime);
        this.codecName = codecName;
    }

    /** MediaCodec behind the pump's port. */
    private static final class McPort implements CodecPump.Port {
        private final MediaCodec codec;
        private final MediaCodec.BufferInfo bi = new MediaCodec.BufferInfo();

        McPort(MediaCodec codec) {
            this.codec = codec;
        }

        @Override
        public int dequeueInput(long timeoutUs) {
            return codec.dequeueInputBuffer(timeoutUs);
        }

        @Override
        public ByteBuffer inputBuffer(int index) {
            return codec.getInputBuffer(index);
        }

        @Override
        public void queueInput(int index, int size, long ptsUs, int flags) {
            codec.queueInputBuffer(index, 0, size, ptsUs, flags);
        }

        @Override
        public int dequeueOutput(CodecPump.Info info, long timeoutUs) {
            int out = codec.dequeueOutputBuffer(bi, timeoutUs);
            if (out >= 0) {
                info.offset = bi.offset;
                info.size = bi.size;
                info.flags = bi.flags;
                info.ptsUs = bi.presentationTimeUs;
            }
            return out;
        }

        @Override
        public ByteBuffer outputBuffer(int index) {
            return codec.getOutputBuffer(index);
        }

        @Override
        public void releaseOutput(int index) {
            codec.releaseOutputBuffer(index, false);
        }

        @Override
        public int[] outputFormat() {
            MediaFormat f = codec.getOutputFormat();
            return new int[] {
                    f.containsKey(MediaFormat.KEY_CHANNEL_COUNT) ? f.getInteger(MediaFormat.KEY_CHANNEL_COUNT) : -1,
                    f.containsKey(MediaFormat.KEY_SAMPLE_RATE) ? f.getInteger(MediaFormat.KEY_SAMPLE_RATE) : -1,
                    f.containsKey(MediaFormat.KEY_PCM_ENCODING) ? f.getInteger(MediaFormat.KEY_PCM_ENCODING) : -1 };
        }
    }

    @Override
    public String decoderName() {
        return codecName;
    }

    @Override
    public long waitInMs() {
        return pump.waitInMs();
    }

    @Override
    public long waitOutMs() {
        return pump.waitOutMs();
    }

    @Override
    public long framesFed() {
        return pump.framesFed();
    }

    @Override
    public long ioCalls() {
        return pump.ioCalls();
    }

    @Override
    public void queue(byte[] data, int off, int len, long ptsUs) throws DemuxException {
        // The software Vorbis decoder fails on a packet under 4 bytes; ffmpeg ends its files with one.
        if (vorbis && len < 4) return;
        try {
            pump.queue(data, off, len, ptsUs);
        } catch (IllegalStateException failed) {
            throw new DemuxException(DemuxException.Kind.DECODER_FAILED, failed.getClass().getSimpleName());
        }
    }

    @Override
    public void drainToEnd() throws DemuxException {
        try {
            pump.drainToEnd();
        } catch (IllegalStateException failed) {
            throw new DemuxException(DemuxException.Kind.DECODER_FAILED, failed.getClass().getSimpleName());
        }
    }

    @Override
    public void flush() throws DemuxException {
        try {
            codec.flush();
            pump.flushed();
        } catch (IllegalStateException failed) {
            throw new DemuxException(DemuxException.Kind.DECODER_FAILED, failed.getClass().getSimpleName());
        }
    }

    @Override
    public void release() {
        try {
            codec.stop();
        } catch (RuntimeException ignored) {
            // Releasing is what matters.
        }
        codec.release();
    }
}
