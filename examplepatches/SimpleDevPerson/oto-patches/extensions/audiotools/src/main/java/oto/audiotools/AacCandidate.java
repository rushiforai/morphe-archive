package oto.audiotools;

import android.media.AudioFormat;
import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaFormat;
import android.media.MediaMuxer;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;

final class AacCandidate implements PcmDecoder.Output, AutoCloseable {
    private static final long TIMEOUT_US = 10_000;
    private final File destination;
    private final int bitrate;
    private final MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
    private MediaCodec encoder;
    private MediaMuxer muxer;
    private int rate, channels, track = -1;
    private long frames;
    private boolean ended;

    private AacCandidate(File destination, int bitrate) {
        this.destination = destination;
        this.bitrate = bitrate;
    }

    static void encode(File source, File destination, int bitrate) throws IOException {
        try (AacCandidate candidate = new AacCandidate(destination, bitrate)) {
            PcmDecoder.decode(source, candidate, false);
            if (candidate.frames == 0) throw new IOException("Traccia audio vuota");
            candidate.finish();
        }
    }

    @Override public void format(int sampleRate, int channelCount) throws IOException {
        if (encoder != null) {
            if (rate == sampleRate && channels == channelCount) return;
            throw new IOException("Il formato audio cambia durante il brano");
        }
        if (channelCount < 1 || channelCount > 2) throw new IOException("Audio mono o stereo richiesto");
        rate = sampleRate;
        channels = channelCount;
        MediaFormat target = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, rate, channels);
        target.setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC);
        target.setInteger(MediaFormat.KEY_BIT_RATE, bitrate);
        target.setInteger(MediaFormat.KEY_PCM_ENCODING, AudioFormat.ENCODING_PCM_16BIT);
        encoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC);
        try {
            encoder.configure(target, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
            encoder.start();
        } catch (IllegalArgumentException | IllegalStateException error) {
            throw new IOException("Il codificatore AAC non supporta " + rate + " Hz a " + bitrate / 1000 + " kbps", error);
        }
        muxer = new MediaMuxer(destination.getAbsolutePath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
    }

    @Override public void samples(ByteBuffer data, boolean floating) throws IOException {
        int sourceFrame = channels * (floating ? 4 : 2);
        int outputFrame = channels * 2;
        if (data.remaining() % sourceFrame != 0) throw new IOException("Frame audio incompleto");
        while (data.hasRemaining()) {
            int index = inputBuffer();
            ByteBuffer input = encoder.getInputBuffer(index).order(data.order());
            int count = Math.min(input.remaining() / outputFrame, data.remaining() / sourceFrame);
            if (count < 1) throw new IOException("Buffer AAC troppo piccolo");
            if (floating) {
                for (int i = 0; i < count * channels; i++) {
                    int sample = Math.round(data.getFloat() * 32768);
                    input.putShort((short) Math.max(-32768, Math.min(32767, sample)));
                }
            } else {
                ByteBuffer chunk = data.duplicate();
                chunk.limit(data.position() + count * sourceFrame);
                input.put(chunk);
                data.position(chunk.limit());
            }
            encoder.queueInputBuffer(index, 0, count * outputFrame, timeUs(), 0);
            frames += count;
            while (drain(0)) PcmDecoder.checkCancelled();
        }
    }

    private long timeUs() {
        return frames * 1_000_000L / rate;
    }

    private int inputBuffer() throws IOException {
        for (int wait = 0; wait < 1_000; wait++) {
            PcmDecoder.checkCancelled();
            int index = encoder.dequeueInputBuffer(TIMEOUT_US);
            if (index >= 0) return index;
            while (drain(0)) PcmDecoder.checkCancelled();
        }
        throw new IOException("Il codificatore AAC non risponde");
    }

    private boolean drain(long timeout) throws IOException {
        int index = encoder.dequeueOutputBuffer(info, timeout);
        if (index == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
            if (track >= 0) throw new IOException("Il formato AAC cambia durante la codifica");
            track = muxer.addTrack(encoder.getOutputFormat());
            muxer.start();
        } else if (index >= 0) {
            try {
                if (info.size > 0 && (info.flags & MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0) {
                    if (track < 0) throw new IOException("Formato AAC mancante");
                    muxer.writeSampleData(track, encoder.getOutputBuffer(index), info);
                }
                ended = (info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0;
            } finally {
                encoder.releaseOutputBuffer(index, false);
            }
        } else {
            return false;
        }
        return true;
    }

    private void finish() throws IOException {
        encoder.queueInputBuffer(inputBuffer(), 0, 0, timeUs(), MediaCodec.BUFFER_FLAG_END_OF_STREAM);
        for (int idle = 0; !ended; idle = drain(TIMEOUT_US) ? 0 : idle + 1) {
            PcmDecoder.checkCancelled();
            if (idle >= 1_000) throw new IOException("Il codificatore AAC non ha terminato la traccia");
        }
        if (track < 0) throw new IOException("Nessuna traccia AAC prodotta");
        muxer.stop();
    }

    @Override public void close() {
        try {
            if (muxer != null) muxer.release();
        } finally {
            if (encoder != null) encoder.release();
        }
    }
}
