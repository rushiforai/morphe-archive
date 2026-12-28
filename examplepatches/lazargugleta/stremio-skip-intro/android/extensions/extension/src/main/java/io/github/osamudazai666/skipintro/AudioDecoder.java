package io.github.osamudazai666.skipintro;

import android.media.AudioFormat;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;

import java.io.Closeable;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/** Decodes only the requested windows on a worker. The player's decoder stays untouched. */
final class AudioDecoder implements Closeable {
    private final AudioSource source;
    private final MediaExtractor extractor = new MediaExtractor();
    private MediaFormat audio;

    AudioDecoder(AudioSource source) {
        this.source = source;
    }

    boolean open(long durationMs) throws IOException {
        if (!source.supported()) return false;
        extractor.setDataSource(source);
        if (extractor.getDrmInitData() != null) return false;
        for (int i = 0; i < extractor.getTrackCount(); i++) {
            MediaFormat format = extractor.getTrackFormat(i);
            String mime = format.getString(MediaFormat.KEY_MIME);
            if (mime == null || !mime.startsWith("audio/")) continue;
            if (!format.containsKey(MediaFormat.KEY_DURATION)
                || Math.abs(format.getLong(MediaFormat.KEY_DURATION) / 1000 - durationMs) > 3000) return false;
            extractor.selectTrack(i);
            audio = format;
            return true;
        }
        return false;
    }

    AudioMatch.Window read(long fromMs, int lengthMs, boolean fingerprint) throws IOException {
        source.check();
        if (source.nearLimit()) throw new IOException();
        AudioMatch.Window window = new AudioMatch.Window(fromMs, lengthMs, fingerprint);
        extractor.seekTo(Math.max(0, fromMs - 750) * 1000, MediaExtractor.SEEK_TO_PREVIOUS_SYNC);
        long untilUs = (fromMs + lengthMs) * 1000;
        MediaCodec codec = MediaCodec.createDecoderByType(audio.getString(MediaFormat.KEY_MIME));
        try {
            codec.configure(audio, null, null, 0);
            codec.start();
            MediaCodec.BufferInfo out = new MediaCodec.BufferInfo();
            int rate = 0, channels = 0;
            short[] pcm = new short[0];
            boolean done = false;
            while (true) {
                source.check();
                int in = done ? -1 : codec.dequeueInputBuffer(2000);
                if (in >= 0) {
                    long us = extractor.getSampleTime();
                    if (us < 0 || us >= untilUs + 100000 || source.nearLimit()) {
                        codec.queueInputBuffer(in, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                        done = true;
                    } else {
                        if ((extractor.getSampleFlags() & MediaExtractor.SAMPLE_FLAG_ENCRYPTED) != 0)
                            throw new IOException();
                        ByteBuffer bytes = codec.getInputBuffer(in);
                        int size = extractor.readSampleData(bytes, 0);
                        if (size <= 0 || size > bytes.capacity()) throw new IOException();
                        codec.queueInputBuffer(in, 0, size, us, 0);
                        extractor.advance();
                    }
                }
                int index = codec.dequeueOutputBuffer(out, done ? 5000 : 1000);
                if (index == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                    MediaFormat output = codec.getOutputFormat();
                    rate = output.getInteger(MediaFormat.KEY_SAMPLE_RATE);
                    channels = output.getInteger(MediaFormat.KEY_CHANNEL_COUNT);
                    if (rate < 8000 || rate > 192000 || channels < 1 || channels > 8
                        || (output.containsKey(MediaFormat.KEY_PCM_ENCODING)
                        && output.getInteger(MediaFormat.KEY_PCM_ENCODING) != AudioFormat.ENCODING_PCM_16BIT))
                        throw new IOException();
                } else if (index >= 0) {
                    if (out.size > 0 && out.presentationTimeUs < untilUs) {
                        if (channels == 0 || out.size > 512 * 1024 || out.size % (channels * 2) != 0)
                            throw new IOException();
                        int size = out.size / 2;
                        if (pcm.length < size) pcm = new short[size];
                        ByteBuffer buffer = codec.getOutputBuffer(index);
                        buffer.position(out.offset);
                        buffer.limit(out.offset + out.size);
                        buffer.order(ByteOrder.nativeOrder()).asShortBuffer().get(pcm, 0, size);
                        window.add(pcm, size, out.presentationTimeUs, rate, channels);
                    }
                    codec.releaseOutputBuffer(index, false);
                    if ((out.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0 || out.presentationTimeUs >= untilUs) break;
                }
            }
            source.check();
            return window;
        } finally {
            codec.release();
        }
    }

    @Override public void close() {
        extractor.release();
    }
}
