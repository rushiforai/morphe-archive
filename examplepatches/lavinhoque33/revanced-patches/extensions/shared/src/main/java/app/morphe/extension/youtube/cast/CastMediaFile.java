/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5484
 *
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.cast;

import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.os.Build;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;

import app.morphe.extension.shared.utils.Logger;

/**
 * Last resort for receivers that cannot play a fragmented file: downloads the video and audio stream,
 * and copies them into a regular MP4 file without decoding. Playback starts only once the whole video
 * is downloaded.
 */
final class CastMediaFile {

    interface Cancel {
        /**
         * @return If the file is no longer needed.
         */
        boolean isCancelled();
    }

    /**
     * Thrown when the file is no longer needed.
     */
    static final class CancelledException extends IOException {
        CancelledException() {
            super("Cancelled");
        }
    }

    interface Progress {
        /**
         * @param fraction From 0 to 1, over the download and the mux.
         */
        void onProgress(float fraction);
    }

    private static final float DOWNLOAD_PROGRESS_SHARE = 0.9f;
    private static final int MUX_PROGRESS_SAMPLES = 500;
    private static final int SAMPLE_BUFFER_BYTES = 4 * 1024 * 1024;
    /**
     * Video and audio samples per second of video, about, to estimate the mux progress.
     */
    private static final int SAMPLES_PER_SECOND = 75;

    private CastMediaFile() {
    }

    /**
     * Blocks the calling thread.
     *
     * @param folder Folder for the file. Any previous files in it are deleted.
     */
    static File create(CastStreams streams, CastStreams.Stream video, CastStreams.Stream audio,
                       File folder, Progress progress, Cancel cancel) throws IOException {
        deleteFiles(folder);
        if (!folder.isDirectory() && !folder.mkdirs()) {
            throw new IOException("Could not create folder: " + folder);
        }
        File videoFile = new File(folder, streams.videoId + ".video");
        File audioFile = new File(folder, streams.videoId + ".audio");
        File output = new File(folder, streams.videoId + ".mp4");

        final long total = Math.max(1, video.contentLength + audio.contentLength);
        boolean completed = false;
        try {
            download(streams, video, videoFile, 0, total, progress, cancel);
            download(streams, audio, audioFile, video.contentLength, total, progress, cancel);
            mux(videoFile, audioFile, output, streams.durationSeconds, progress, cancel);
            completed = true;
            return output;
        } finally {
            deleteFile(videoFile);
            deleteFile(audioFile);
            if (!completed) deleteFile(output);
        }
    }

    private static void download(CastStreams streams, CastStreams.Stream stream, File destination,
                                 long done, long total, Progress progress, Cancel cancel) throws IOException {
        try (OutputStream file = new FileOutputStream(destination)) {
            OutputStream counting = new OutputStream() {
                long written = done;

                @Override
                public void write(int value) throws IOException {
                    checkCancelled(cancel);
                    file.write(value);
                    trackProgress(1);
                }

                @Override
                public void write(byte[] buffer, int offset, int length) throws IOException {
                    checkCancelled(cancel);
                    file.write(buffer, offset, length);
                    trackProgress(length);
                }

                private void trackProgress(int length) {
                    written += length;
                    progress.onProgress(DOWNLOAD_PROGRESS_SHARE * written / total);
                }
            };
            CastStreamServer.copyUpstream(stream.url, streams.userAgent, 0, stream.contentLength, counting, null);
        }
    }

    /**
     * The muxer writes the sample index at the end of the file. The Default Media Receiver reads
     * it from there with a range request, so the file is not rewritten to move the index first.
     */
    private static void mux(File videoFile, File audioFile, File output, double durationSeconds,
                            Progress progress, Cancel cancel) throws IOException {
        MediaExtractor video = new MediaExtractor();
        MediaExtractor audio = new MediaExtractor();
        try {
            MediaFormat videoFormat = selectTrack(video, videoFile, "video/");
            MediaFormat audioFormat = selectTrack(audio, audioFile, "audio/");
            MediaMuxer muxer = new MediaMuxer(output.getAbsolutePath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
            try {
                if (videoFormat.containsKey(MediaFormat.KEY_ROTATION)) {
                    muxer.setOrientationHint(videoFormat.getInteger(MediaFormat.KEY_ROTATION));
                }
                int videoTrack = muxer.addTrack(videoFormat);
                int audioTrack = muxer.addTrack(audioFormat);
                muxer.start();
                copySamples(video, audio, muxer, videoTrack, audioTrack,
                        Math.max(maxInputSize(videoFormat), maxInputSize(audioFormat)),
                        durationSeconds, progress, cancel);
                muxer.stop();
                progress.onProgress(1);
            } finally {
                muxer.release();
            }
        } finally {
            video.release();
            audio.release();
        }
    }

    private static MediaFormat selectTrack(MediaExtractor extractor, File file, String mimePrefix)
            throws IOException {
        extractor.setDataSource(file.getAbsolutePath());
        for (int index = 0; index < extractor.getTrackCount(); index++) {
            MediaFormat format = extractor.getTrackFormat(index);
            String mimeType = format.getString(MediaFormat.KEY_MIME);
            if (mimeType != null && mimeType.startsWith(mimePrefix)) {
                extractor.selectTrack(index);
                return format;
            }
        }
        throw new IOException("Missing " + mimePrefix + "track");
    }

    private static int maxInputSize(MediaFormat format) {
        return format.containsKey(MediaFormat.KEY_MAX_INPUT_SIZE)
                ? format.getInteger(MediaFormat.KEY_MAX_INPUT_SIZE) : 0;
    }

    private static void copySamples(MediaExtractor video, MediaExtractor audio, MediaMuxer muxer,
                                    int videoTrack, int audioTrack, int maxInputSize, double durationSeconds,
                                    Progress progress, Cancel cancel) throws IOException {
        final double expectedSamples = Math.max(1, durationSeconds * SAMPLES_PER_SECOND);
        ByteBuffer buffer = ByteBuffer.allocateDirect(Math.max(SAMPLE_BUFFER_BYTES, maxInputSize));
        MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
        int samples = 0;
        long videoTime = video.getSampleTime();
        long audioTime = audio.getSampleTime();
        while (videoTime >= 0 || audioTime >= 0) {
            checkCancelled(cancel);
            boolean useVideo = videoTime >= 0 && (audioTime < 0 || videoTime <= audioTime);
            MediaExtractor extractor = useVideo ? video : audio;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                long sampleSize = extractor.getSampleSize();
                if (sampleSize > Integer.MAX_VALUE) throw new IOException("MP4 sample too large");
                if (sampleSize > buffer.capacity()) buffer = ByteBuffer.allocateDirect((int) sampleSize);
            }

            int size = extractor.readSampleData(buffer, 0);
            if (size < 0 || size > buffer.capacity()) throw new IOException("Could not read MP4 sample");
            int flags = (extractor.getSampleFlags() & MediaExtractor.SAMPLE_FLAG_SYNC) != 0
                    ? MediaCodec.BUFFER_FLAG_KEY_FRAME : 0;
            info.set(0, size, useVideo ? videoTime : audioTime, flags);
            muxer.writeSampleData(useVideo ? videoTrack : audioTrack, buffer, info);
            extractor.advance();
            if (useVideo) videoTime = extractor.getSampleTime();
            else audioTime = extractor.getSampleTime();

            if (++samples % MUX_PROGRESS_SAMPLES == 0) {
                progress.onProgress(DOWNLOAD_PROGRESS_SHARE + (1 - DOWNLOAD_PROGRESS_SHARE)
                        * (float) Math.min(1, samples / expectedSamples));
            }
        }
    }

    private static void checkCancelled(Cancel cancel) throws CancelledException {
        if (Thread.currentThread().isInterrupted() || cancel.isCancelled()) throw new CancelledException();
    }

    static void deleteFiles(File folder) {
        File[] files = folder.listFiles();
        if (files != null) {
            for (File file : files) {
                deleteFile(file);
            }
        }
    }

    private static void deleteFile(File file) {
        if (file.exists() && !file.delete()) {
            Logger.printInfo(() -> "Could not delete: " + file);
        }
    }
}
