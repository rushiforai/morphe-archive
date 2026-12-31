package app.mapsvoice.extension.maps.byd;

import android.media.AudioFormat;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.os.SystemClock;

import java.io.ByteArrayOutputStream;
import java.io.FileDescriptor;
import java.io.IOException;
import java.nio.ByteBuffer;

/** A short sound file, read whole: 16-bit samples for {@link BydVoicePlayer}. */
final class VoiceSound {
    private static final int LONGEST_BYTES = 12_000_000;
    private static final long PATIENCE_MS = 5000;

    final byte[] pcm;
    final int rate, channels;

    private VoiceSound(byte[] pcm, int rate, int channels) {
        this.pcm = pcm;
        this.rate = rate;
        this.channels = channels;
    }

    int milliseconds() {
        return (int) (1000L * (pcm.length / (2 * channels)) / rate);
    }

    static VoiceSound read(FileDescriptor file, long offset, long length) throws IOException {
        MediaExtractor extractor = new MediaExtractor();
        try {
            extractor.setDataSource(file, offset, length);
            for (int i = 0; i < extractor.getTrackCount(); i++) {
                MediaFormat format = extractor.getTrackFormat(i);
                String type = format.getString(MediaFormat.KEY_MIME);
                if (type == null || !type.startsWith("audio/")) continue;
                extractor.selectTrack(i);
                return type.equals(MediaFormat.MIMETYPE_AUDIO_RAW) ? copied(extractor, format) : decoded(extractor, format, type);
            }
            throw new IOException("no sound in it");
        } finally {
            extractor.release();
        }
    }

    private static VoiceSound copied(MediaExtractor extractor, MediaFormat format) throws IOException {
        ByteArrayOutputStream all = new ByteArrayOutputStream();
        int size = format.containsKey(MediaFormat.KEY_MAX_INPUT_SIZE) ? format.getInteger(MediaFormat.KEY_MAX_INPUT_SIZE) : 0;
        ByteBuffer piece = ByteBuffer.allocateDirect(Math.max(size, 1 << 16));
        for (int read; (read = extractor.readSampleData(piece, 0)) >= 0; extractor.advance()) add(all, piece, 0, read);
        return finished(all, format);
    }

    private static VoiceSound decoded(MediaExtractor extractor, MediaFormat format, String type) throws IOException {
        ByteArrayOutputStream all = new ByteArrayOutputStream();
        MediaCodec codec = MediaCodec.createDecoderByType(type);
        try {
            codec.configure(format, null, null, 0);
            codec.start();
            MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
            boolean allIn = false;
            long until = SystemClock.elapsedRealtime() + PATIENCE_MS;
            while (SystemClock.elapsedRealtime() < until) {
                int in = allIn ? -1 : codec.dequeueInputBuffer(5000);
                if (in >= 0) {
                    int read = extractor.readSampleData(codec.getInputBuffer(in), 0);
                    allIn = read < 0;
                    codec.queueInputBuffer(in, 0, Math.max(read, 0), Math.max(extractor.getSampleTime(), 0),
                            allIn ? MediaCodec.BUFFER_FLAG_END_OF_STREAM : 0);
                    if (!allIn) extractor.advance();
                }
                int out = codec.dequeueOutputBuffer(info, 5000);
                if (out < 0) continue;
                add(all, codec.getOutputBuffer(out), info.offset, info.size);
                codec.releaseOutputBuffer(out, false);
                if ((info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) return finished(all, codec.getOutputFormat());
            }
            throw new IOException("decoding took too long");
        } finally {
            codec.release();
        }
    }

    private static void add(ByteArrayOutputStream all, ByteBuffer from, int offset, int size) throws IOException {
        if (all.size() + size > LONGEST_BYTES) throw new IOException("too long");
        byte[] bytes = new byte[size];
        ByteBuffer view = from.duplicate();
        view.clear();
        view.position(offset);
        view.get(bytes);
        all.write(bytes, 0, size);
    }

    private static VoiceSound finished(ByteArrayOutputStream all, MediaFormat format) throws IOException {
        int channels = format.getInteger(MediaFormat.KEY_CHANNEL_COUNT);
        int encoding = format.containsKey(MediaFormat.KEY_PCM_ENCODING) ? format.getInteger(MediaFormat.KEY_PCM_ENCODING)
                : AudioFormat.ENCODING_PCM_16BIT;
        if (encoding != AudioFormat.ENCODING_PCM_16BIT || channels < 1 || channels > 2 || all.size() < 2 * channels) {
            throw new IOException("format " + encoding + ", " + channels + " channels, " + all.size() + " bytes");
        }
        return new VoiceSound(all.toByteArray(), format.getInteger(MediaFormat.KEY_SAMPLE_RATE), channels);
    }
}
