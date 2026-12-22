package oto.audiotools;

import android.media.AudioFormat;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;

import java.io.File;
import java.io.IOException;
import java.io.InterruptedIOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

final class PcmDecoder {
    private static final int TIMEOUT_US = 10_000;
    private static final int MAX_IDLE = 1_000;

    interface Output {
        void format(int sampleRate, int channels) throws IOException;
        void samples(ByteBuffer pcm, boolean floating) throws IOException;
    }

    private PcmDecoder() {}

    static void decode(File file, Output output, boolean preferFloat) throws IOException {
        MediaExtractor extractor = new MediaExtractor();
        MediaCodec decoder = null;
        try {
            extractor.setDataSource(file.getAbsolutePath());
            MediaFormat source = audioTrack(extractor);
            decoder = MediaCodec.createDecoderByType(source.getString(MediaFormat.KEY_MIME));
            if (preferFloat) source.setInteger(MediaFormat.KEY_PCM_ENCODING, AudioFormat.ENCODING_PCM_FLOAT);
            decoder.configure(source, null, null, 0);
            decoder.start();
            decode(extractor, decoder, output);
        } finally {
            try {
                if (decoder != null) decoder.release();
            } finally {
                extractor.release();
            }
        }
    }

    private static MediaFormat audioTrack(MediaExtractor extractor) throws IOException {
        for (int index = 0; index < extractor.getTrackCount(); index++) {
            MediaFormat track = extractor.getTrackFormat(index);
            String mime = track.getString(MediaFormat.KEY_MIME);
            if (mime != null && mime.startsWith("audio/")) {
                extractor.selectTrack(index);
                return track;
            }
        }
        throw new IOException("Nessuna traccia audio riconosciuta");
    }

    private static void decode(MediaExtractor extractor, MediaCodec decoder, Output sink) throws IOException {
        boolean inputDone = false;
        MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
        MediaFormat format = null;
        int idle = 0;
        while (true) {
            checkCancelled();
            boolean progress = false;
            if (!inputDone) {
                int input = decoder.dequeueInputBuffer(0);
                if (input >= 0) {
                    ByteBuffer buffer = decoder.getInputBuffer(input);
                    int count = extractor.readSampleData(buffer, 0);
                    inputDone = count < 0;
                    if (!inputDone && (extractor.getSampleFlags() & MediaExtractor.SAMPLE_FLAG_ENCRYPTED) != 0) {
                        throw new IOException("Traccia audio protetta");
                    }
                    decoder.queueInputBuffer(input, 0, Math.max(count, 0),
                            inputDone ? 0 : extractor.getSampleTime(),
                            inputDone ? MediaCodec.BUFFER_FLAG_END_OF_STREAM : 0);
                    if (!inputDone) extractor.advance();
                    progress = true;
                }
            }
            int index = decoder.dequeueOutputBuffer(info, TIMEOUT_US);
            if (index == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                format = decoder.getOutputFormat();
                sink.format(format.getInteger(MediaFormat.KEY_SAMPLE_RATE), format.getInteger(MediaFormat.KEY_CHANNEL_COUNT));
                progress = true;
            } else if (index >= 0) {
                try {
                    if (info.size != 0 && (info.flags & MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0) {
                        if (format == null) throw new IOException("Formato PCM mancante");
                        int encoding = format.containsKey(MediaFormat.KEY_PCM_ENCODING)
                                ? format.getInteger(MediaFormat.KEY_PCM_ENCODING) : AudioFormat.ENCODING_PCM_16BIT;
                        if (encoding != AudioFormat.ENCODING_PCM_16BIT && encoding != AudioFormat.ENCODING_PCM_FLOAT) {
                            throw new IOException("Formato PCM non supportato");
                        }
                        ByteBuffer data = decoder.getOutputBuffer(index);
                        data.position(info.offset).limit(info.offset + info.size);
                        sink.samples(data.slice().order(ByteOrder.nativeOrder()), encoding == AudioFormat.ENCODING_PCM_FLOAT);
                    }
                } finally {
                    decoder.releaseOutputBuffer(index, false);
                }
                if ((info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) return;
                progress = true;
            }
            idle = progress ? 0 : idle + 1;
            if (idle >= MAX_IDLE) throw new IOException("Il decoder audio non risponde");
        }
    }

    static void checkCancelled() throws InterruptedIOException {
        if (Thread.currentThread().isInterrupted()) throw new InterruptedIOException("Operazione annullata");
    }
}
