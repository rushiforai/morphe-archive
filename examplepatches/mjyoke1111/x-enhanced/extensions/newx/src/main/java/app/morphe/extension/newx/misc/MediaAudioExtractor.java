package app.morphe.extension.newx.misc;

import android.content.Context;
import android.media.MediaCodec;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.net.Uri;

import androidx.annotation.Nullable;

import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CancellationException;
import java.util.function.BooleanSupplier;

import app.morphe.extension.crimera.downloader.engine.Reservation;
import app.morphe.extension.crimera.downloader.engine.TransferObserver;
import app.morphe.extension.crimera.downloader.engine.TransferOutcome;
import app.morphe.extension.crimera.internal.media3.common.C;
import app.morphe.extension.crimera.internal.media3.common.DataReader;
import app.morphe.extension.crimera.internal.media3.common.Format;
import app.morphe.extension.crimera.internal.media3.common.MediaLibraryInfo;
import app.morphe.extension.crimera.internal.media3.common.util.MediaFormatUtil;
import app.morphe.extension.crimera.internal.media3.common.util.ParsableByteArray;
import app.morphe.extension.crimera.internal.media3.common.util.UnstableApi;
import app.morphe.extension.crimera.internal.media3.extractor.DefaultExtractorInput;
import app.morphe.extension.crimera.internal.media3.extractor.DiscardingTrackOutput;
import app.morphe.extension.crimera.internal.media3.extractor.Extractor;
import app.morphe.extension.crimera.internal.media3.extractor.ExtractorOutput;
import app.morphe.extension.crimera.internal.media3.extractor.PositionHolder;
import app.morphe.extension.crimera.internal.media3.extractor.SeekMap;
import app.morphe.extension.crimera.internal.media3.extractor.TrackOutput;
import app.morphe.extension.crimera.internal.media3.extractor.mp4.Mp4Extractor;
import app.morphe.extension.newx.settings.NewXLogger;
import app.morphe.extension.newx.utils.NewXUtils;

/**
 * Losslessly extracts the audio track ({@link C#TRACK_TYPE_AUDIO}) from an MP4 video into an
 * {@code .m4a} ({@code audio/mp4}) container using the bundled relocated Media3
 * {@link Mp4Extractor} and Android's {@link MediaMuxer} with zero transcoding.
 */
@UnstableApi
final class MediaAudioExtractor {
    private static final int MAX_SAMPLE_BYTES = 16 * 1024 * 1024;

    static final class NoAudioTrackException extends IOException {
        NoAudioTrackException(String message) {
            super(message);
        }
    }

    interface SampleSink {
        void format(int trackId, Format format);
        void start();
        void sample(int trackId, long timeUs, int flags, ByteBuffer data);
    }

    private MediaAudioExtractor() {
    }

    static boolean isAudioExtractTarget(@Nullable String fileName, @Nullable String mimeType) {
        return "audio/mp4".equalsIgnoreCase(mimeType)
                || (fileName != null && fileName.toLowerCase(Locale.ROOT).endsWith(".m4a"));
    }

    static TransferOutcome remuxAudio(
            Context context,
            Reservation reservation,
            @Nullable File stagedSource,
            BooleanSupplier cancelled,
            @Nullable TransferObserver observer
    ) {
        Uri documentUri = reservation.documentUri();
        if (documentUri == null) return TransferOutcome.saved();

        File temporary = null;
        File fallbackSource = null;
        try {
            checkCancelled(cancelled);
            NewXUtils.runOnUiThread(() -> NewXInAppNotification.tryShow("Extracting audio\u2026"));

            File sourceFile = stagedSource;
            if (sourceFile == null) {
                fallbackSource = File.createTempFile("piko-audio-src-", ".mp4", context.getCacheDir());
                try (InputStream in = context.getContentResolver().openInputStream(documentUri);
                     OutputStream out = new FileOutputStream(fallbackSource)) {
                    if (in == null) throw new FileNotFoundException("Cannot read video source");
                    DownloadRemuxer.copyIntoDocument(in, out, -1L, cancelled);
                }
                sourceFile = fallbackSource;
            }

            temporary = File.createTempFile("piko-audio-", ".m4a", context.getCacheDir());
            extractAudio(sourceFile, temporary, null, cancelled, observer);

            long outputBytes = temporary.length();
            if (outputBytes <= 0L) {
                throw new IOException("Extracted audio file is empty");
            }

            checkCancelled(cancelled);
            try (InputStream input = new FileInputStream(temporary);
                 OutputStream output = DownloadRemuxer.openForRewrite(
                         context.getContentResolver(), documentUri)) {
                DownloadRemuxer.copyIntoDocument(input, output, outputBytes, cancelled);
            }
            return TransferOutcome.saved();
        } catch (CancellationException exception) {
            return TransferOutcome.cancelled();
        } catch (NoAudioTrackException exception) {
            NewXLogger.printInfo(() -> "Audio extraction skipped: " + exception.getMessage());
            NewXUtils.runOnUiThread(() -> NewXInAppNotification.show("This video has no audio track"));
            return TransferOutcome.failed(exception);
        } catch (IOException | RuntimeException | OutOfMemoryError throwable) {
            NewXLogger.printException(() -> "Audio extraction failed", throwable);
            return TransferOutcome.failed(throwable);
        } finally {
            if (temporary != null && !temporary.delete()) {
                NewXLogger.printInfo(() -> "Could not delete audio extraction temp file");
            }
            if (fallbackSource != null && !fallbackSource.delete()) {
                NewXLogger.printInfo(() -> "Could not delete audio extraction source file");
            }
        }
    }

    static void extractAudio(
            File source,
            File destination,
            @Nullable StringBuilder report,
            BooleanSupplier cancelled
    ) throws IOException {
        extractAudio(source, destination, report, cancelled, null);
    }

    static void extractAudio(
            File source,
            File destination,
            @Nullable StringBuilder report,
            BooleanSupplier cancelled,
            @Nullable TransferObserver observer
    ) throws IOException {
        MediaMuxer muxer = new MediaMuxer(
                destination.getAbsolutePath(),
                MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4
        );
        boolean started = false;
        try {
            FrameworkSink sink = new FrameworkSink(muxer);
            extract(source, sink, report, cancelled, observer);
            started = sink.started;
            checkCancelled(cancelled);
            if (started) {
                muxer.stop();
            }
        } finally {
            muxer.release();
        }
    }

    /** Shared production/test entry point: no platform extractor or host-app Media3 calls. */
    static void extract(
            File source,
            SampleSink sink,
            @Nullable StringBuilder report,
            BooleanSupplier cancelled
    ) throws IOException {
        extract(source, sink, report, cancelled, null);
    }

    static void extract(
            File source,
            SampleSink sink,
            @Nullable StringBuilder report,
            BooleanSupplier cancelled,
            @Nullable TransferObserver observer
    ) throws IOException {
        checkCancelled(cancelled);
        if (report != null) {
            report.append("audio-extract[media3]: bundled Mp4Extractor ")
                    .append(MediaLibraryInfo.VERSION)
                    .append(", source bytes=").append(source.length()).append('\n');
        }
        Mp4Extractor extractor = new Mp4Extractor();
        BridgeOutput output = new BridgeOutput(sink, report, cancelled, observer);
        try (RandomAccessFile inputFile = new RandomAccessFile(source, "r")) {
            long sourceBytes = inputFile.length();
            DataReader reader = (data, offset, length) -> {
                checkCancelled(cancelled);
                return inputFile.read(data, offset, length);
            };
            DefaultExtractorInput input = new DefaultExtractorInput(reader, 0, sourceBytes);
            extractor.init(output);
            PositionHolder position = new PositionHolder();
            while (true) {
                checkCancelled(cancelled);
                int result = extractor.read(input, position);
                if (result == Extractor.RESULT_END_OF_INPUT) break;
                if (result == Extractor.RESULT_SEEK) {
                    if (position.position < 0 || position.position > sourceBytes) {
                        throw new IOException("Extractor requested an out-of-file seek: " + position.position);
                    }
                    inputFile.seek(position.position);
                    input = new DefaultExtractorInput(reader, position.position, sourceBytes);
                }
            }
            output.finish();
        } finally {
            extractor.release();
        }
    }

    private static final class FrameworkSink implements SampleSink {
        private final MediaMuxer muxer;
        private final Map<Integer, Integer> outputTracks = new LinkedHashMap<>();
        private final MediaCodec.BufferInfo sampleInfo = new MediaCodec.BufferInfo();
        boolean started;

        FrameworkSink(MediaMuxer muxer) {
            this.muxer = muxer;
        }

        @Override
        public void format(int trackId, Format format) {
            MediaFormat platformFormat = MediaFormatUtil.createMediaFormatFromFormat(format);
            outputTracks.put(trackId, muxer.addTrack(platformFormat));
        }

        @Override
        public void start() {
            muxer.start();
            started = true;
        }

        @Override
        public void sample(int trackId, long timeUs, int flags, ByteBuffer data) {
            Integer outputTrack = outputTracks.get(trackId);
            if (outputTrack == null) throw new IllegalStateException("Unknown muxer track " + trackId);
            int platformFlags = (flags & C.BUFFER_FLAG_KEY_FRAME) != 0 ? MediaCodec.BUFFER_FLAG_KEY_FRAME : 0;
            sampleInfo.set(data.position(), data.remaining(), timeUs, platformFlags);
            muxer.writeSampleData(outputTrack, data, sampleInfo);
        }
    }

    private static final class BridgeOutput implements ExtractorOutput {
        private final SampleSink sink;
        @Nullable private final StringBuilder report;
        private final BooleanSupplier cancelled;
        @Nullable private final TransferObserver observer;
        private final Map<Integer, BridgeTrack> tracks = new LinkedHashMap<>();
        private boolean started;
        private long durationUs = C.TIME_UNSET;

        BridgeOutput(
                SampleSink sink,
                @Nullable StringBuilder report,
                BooleanSupplier cancelled,
                @Nullable TransferObserver observer
        ) {
            this.sink = sink;
            this.report = report;
            this.cancelled = cancelled;
            this.observer = observer;
        }

        @Override
        public TrackOutput track(int id, int type) {
            if (started) throw new IllegalStateException("Track appeared after muxer start");
            if (type != C.TRACK_TYPE_AUDIO) {
                return new DiscardingTrackOutput();
            }
            BridgeTrack previous = tracks.get(id);
            if (previous != null) return previous;
            BridgeTrack track = new BridgeTrack(id, this);
            tracks.put(id, track);
            return track;
        }

        @Override
        public void endTracks() {
            if (started) throw new IllegalStateException("Duplicate endTracks");
            if (tracks.isEmpty()) {
                return;
            }
            for (BridgeTrack track : tracks.values()) {
                if (track.format == null) {
                    throw new IllegalStateException("Audio track format missing: " + track.id);
                }
            }
            sink.start();
            started = true;
        }

        @Override
        public void seekMap(SeekMap seekMap) {
            durationUs = seekMap.getDurationUs();
        }

        void finish() throws IOException {
            if (tracks.isEmpty() || !started) {
                throw new NoAudioTrackException("Video has no audio track");
            }
            for (BridgeTrack track : tracks.values()) {
                if (track.samples == 0 || track.pendingBytes != 0) {
                    throw new IOException("Incomplete audio track " + track.id
                            + ": samples=" + track.samples + ", pending=" + track.pendingBytes);
                }
                if (report != null) {
                    report.append("audio-extract: track ").append(track.id)
                            .append(" (").append(track.format.sampleMimeType).append("): ")
                            .append(track.samples).append(" samples, ")
                            .append(track.bytes).append(" bytes\n");
                }
            }
        }

        void reportProgress(long timeUs) {
            if (observer != null && durationUs > 0 && timeUs >= 0) {
                observer.onProgress(Math.min(timeUs, durationUs), durationUs);
            }
        }
    }

    private static final class BridgeTrack implements TrackOutput {
        final int id;
        final BridgeOutput output;
        Format format;
        byte[] pending = new byte[32 * 1024];
        int pendingBytes;
        long samples;
        long bytes;

        BridgeTrack(int id, BridgeOutput output) {
            this.id = id;
            this.output = output;
        }

        @Override
        public void format(Format format) {
            checkCancelled(output.cancelled);
            if (this.format != null) {
                if (!this.format.equals(format)) throw new IllegalStateException("Audio track format changed: " + id);
                return;
            }
            if (output.started || format.sampleMimeType == null || format.drmInitData != null) {
                throw new IllegalStateException("Unsupported or encrypted audio format: " + id);
            }
            this.format = format;
            output.sink.format(id, format);
        }

        @Override
        public int sampleData(DataReader input, int length, boolean allowEndOfInput, int sampleDataPart)
                throws IOException {
            checkCancelled(output.cancelled);
            reserve(length, sampleDataPart);
            int read = input.read(pending, pendingBytes, length);
            if (read == C.RESULT_END_OF_INPUT) {
                if (allowEndOfInput) return C.RESULT_END_OF_INPUT;
                throw new EOFException("Truncated MP4 audio sample");
            }
            if (read == 0 && length > 0) throw new IOException("Audio sample read made no progress");
            pendingBytes += read;
            return read;
        }

        @Override
        public void sampleData(ParsableByteArray data, int length, int sampleDataPart) {
            checkCancelled(output.cancelled);
            reserve(length, sampleDataPart);
            data.readBytes(pending, pendingBytes, length);
            pendingBytes += length;
        }

        @Override
        public void sampleMetadata(long timeUs, int flags, int size, int offset, CryptoData cryptoData) {
            checkCancelled(output.cancelled);
            if (!output.started || format == null || cryptoData != null || (flags & C.BUFFER_FLAG_ENCRYPTED) != 0) {
                throw new IllegalStateException("Unprepared or encrypted audio sample on track " + id);
            }
            if (size <= 0 || offset < 0 || offset > pendingBytes || size > pendingBytes - offset) {
                throw new IllegalStateException("Invalid audio sample geometry on track " + id);
            }
            int start = pendingBytes - offset - size;
            if (start != 0) throw new IllegalStateException("Unconsumed audio sample bytes on track " + id);
            output.sink.sample(id, timeUs, flags, ByteBuffer.wrap(pending, start, size));
            samples++;
            bytes += size;
            if ((samples & 0x1F) == 0) {
                output.reportProgress(timeUs);
            }
            System.arraycopy(pending, pendingBytes - offset, pending, 0, offset);
            pendingBytes = offset;
        }

        private void reserve(int extraBytes, int sampleDataPart) {
            if (sampleDataPart != SAMPLE_DATA_PART_MAIN || extraBytes < 0
                    || extraBytes > MAX_SAMPLE_BYTES - pendingBytes) {
                throw new IllegalStateException("Unsupported or oversized audio sample on track " + id);
            }
            int required = pendingBytes + extraBytes;
            if (required > pending.length) {
                pending = Arrays.copyOf(pending, Math.max(required, Math.min(MAX_SAMPLE_BYTES, pending.length * 2)));
            }
        }
    }

    private static void checkCancelled(BooleanSupplier cancelled) {
        if (cancelled.getAsBoolean()) throw new CancellationException("Audio extraction cancelled");
    }
}
