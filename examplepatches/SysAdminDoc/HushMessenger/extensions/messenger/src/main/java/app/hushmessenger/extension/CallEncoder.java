package app.hushmessenger.extension;

import android.annotation.TargetApi;
import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaCodecList;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.os.Build;
import java.io.FileDescriptor;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * Writes a call through one of the phone's own encoders: Opus in an OGG file (#193), or AAC in an M4A (#432). A WAV of
 * an hour-long call runs to about 115 MB, and the same call as Opus is nearer 10, which is the difference between a
 * recording you keep and one you delete to get the space back. M4A is a little bigger and plays in anything. The sound
 * is the same mix as the WAV: the encoder takes it 20 milliseconds at a time and Android's muxer writes it out. A phone
 * with no encoder for the pick isn't offered it, so nothing here has to stand in for one.
 */
@TargetApi(29)
final class CallEncoder implements CallMix.Sink {
    /** What a recording can be encoded as, and the bits a second one track takes when no quality was picked. */
    enum Codec {
        /** Speech at 16 kHz holds up well this low in Opus, and it's about a tenth of what the WAV takes. */
        OPUS("Opus", "audio/opus", MediaMuxer.OutputFormat.MUXER_OUTPUT_OGG, 24_000),
        /** AAC needs a little more than Opus for the same voices. */
        AAC("M4A", MediaFormat.MIMETYPE_AUDIO_AAC, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4, 64_000);

        final String label, mime;
        final int muxer, automatic;

        Codec(String label, String mime, int muxer, int automatic) {
            this.label = label;
            this.mime = mime;
            this.muxer = muxer;
            this.automatic = automatic;
        }
    }

    /** Opus works in 20 millisecond frames, which at {@link CallMix#RATE} is this many of them. AAC takes them too. */
    private static final int FRAME = CallMix.RATE / 50;
    private static final int WAIT_MICROS = 20_000;

    /** Whether this phone can encode Opus at all. Android 10 is the first that can, and not every build does. */
    static boolean available() {
        return available(Codec.OPUS, 1);
    }

    /** The same question for [codec] and a recording with a side on each channel, which not every encoder takes. */
    static boolean available(Codec codec, int channels) {
        if (Build.VERSION.SDK_INT < 29) return false;
        try {
            return new MediaCodecList(MediaCodecList.REGULAR_CODECS).findEncoderForFormat(wanted(codec, channels, codec.automatic)) != null;
        } catch (RuntimeException unknown) {
            return false;
        }
    }

    /** The bits a second a recording in [codec] asks for: the quality picked for one track, times the tracks. */
    static int bitsPerSecond(Codec codec, int channels) {
        return CallRecordings.bitsPerSecond(codec.automatic) * channels;
    }

    private static MediaFormat wanted(Codec codec, int channels, int bitsPerSecond) {
        MediaFormat format = MediaFormat.createAudioFormat(codec.mime, CallMix.RATE, channels);
        format.setInteger(MediaFormat.KEY_BIT_RATE, bitsPerSecond);
        return format;
    }

    private final Codec codec;
    private final MediaCodec encoder;
    private final MediaMuxer muxer;
    private final int channels;
    private final MediaCodec.BufferInfo out = new MediaCodec.BufferInfo();
    // Android is little endian everywhere it runs, and so is the mix handed over, so the bytes go straight across.
    private final ByteBuffer frame;
    private int track = -1;
    private boolean muxing;
    private boolean ended;
    private boolean done;
    /** Frames handed to the encoder, which is what every buffer's timestamp is worked out from. */
    private long queued;

    CallEncoder(FileDescriptor file, int channels, Codec codec) throws IOException {
        this.codec = codec;
        this.channels = channels == 2 ? 2 : 1;
        frame = ByteBuffer.allocate(FRAME * 2 * this.channels).order(ByteOrder.nativeOrder());
        encoder = MediaCodec.createEncoderByType(codec.mime);
        try {
            int bits = bitsPerSecond(codec, this.channels);
            // At 16 kHz an AAC encoder takes no more than about 96 kbps a channel, so a pick past what it takes is cut down to it.
            MediaCodecInfo.AudioCapabilities can = encoder.getCodecInfo().getCapabilitiesForType(codec.mime).getAudioCapabilities();
            if (can != null) bits = can.getBitrateRange().clamp(bits);
            MediaFormat format = wanted(codec, this.channels, bits);
            if (codec == Codec.AAC) format.setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC);
            encoder.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
            encoder.start();
            muxer = new MediaMuxer(file, codec.muxer);
        } catch (IOException | RuntimeException unusable) {
            encoder.release();
            throw unusable;
        }
    }

    @Override public void write(long at, ByteBuffer samples) throws IOException {
        while (samples.hasRemaining()) {
            int taking = Math.min(samples.remaining(), frame.remaining());
            int wasAt = samples.limit();
            samples.limit(samples.position() + taking);
            frame.put(samples);
            samples.limit(wasAt);
            if (!frame.hasRemaining()) hand(false);
        }
    }

    @Override public void finish() throws IOException {
        if (done) return;
        // The last frame is filled out with silence, since the encoder takes whole frames.
        while (frame.position() > 0 && frame.hasRemaining()) frame.putShort((short) 0);
        hand(true);
        drain(true);
        release();
    }

    /** Lets go of the encoder and the muxer. Safe to call twice, and safe on a recording that went wrong. */
    @Override public void release() {
        if (done) return;
        done = true;
        try {
            encoder.stop();
        } catch (RuntimeException alreadyGone) {
            // Nothing to stop, which is where this was headed.
        }
        encoder.release();
        try {
            if (muxing) muxer.stop();
        } catch (RuntimeException unfinished) {
            // A muxer with no sound in it refuses to stop, and there's nothing to write in that case anyway.
        }
        muxer.release();
    }

    /** Hands the frame over, and takes whatever the encoder has ready. */
    private void hand(boolean last) throws IOException {
        int index = encoder.dequeueInputBuffer(WAIT_MICROS);
        if (index < 0) {
            drain(false);
            index = encoder.dequeueInputBuffer(WAIT_MICROS);
        }
        if (index < 0) throw new IOException("The " + codec.label + " encoder took nothing");
        frame.flip();
        int bytes = frame.remaining();
        ByteBuffer input = encoder.getInputBuffer(index);
        if (input == null) throw new IOException("The " + codec.label + " encoder gave no buffer");
        input.clear();
        input.put(frame);
        frame.clear();
        encoder.queueInputBuffer(index, 0, bytes, queued * 1_000_000L / CallMix.RATE,
            last ? MediaCodec.BUFFER_FLAG_END_OF_STREAM : 0);
        queued += bytes / (2 * channels);
        drain(false);
    }

    /** Writes out everything the encoder has ready, and waits for the end of it when [untilEnded]. */
    private void drain(boolean untilEnded) throws IOException {
        while (!ended) {
            int index = encoder.dequeueOutputBuffer(out, untilEnded ? WAIT_MICROS : 0);
            if (index == MediaCodec.INFO_TRY_AGAIN_LATER) {
                if (untilEnded) continue;
                return;
            }
            if (index == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                track = muxer.addTrack(encoder.getOutputFormat());
                muxer.start();
                muxing = true;
                continue;
            }
            if (index < 0) continue;
            ByteBuffer written = encoder.getOutputBuffer(index);
            boolean setup = (out.flags & MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0;
            if (!setup && out.size > 0 && muxing && written != null) muxer.writeSampleData(track, written, out);
            encoder.releaseOutputBuffer(index, false);
            if ((out.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) ended = true;
        }
    }
}
