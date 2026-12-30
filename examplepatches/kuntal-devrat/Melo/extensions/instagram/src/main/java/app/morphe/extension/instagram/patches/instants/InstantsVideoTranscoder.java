/*
 * Copyright (C) 2026 Melo
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

package app.morphe.extension.instagram.patches.instants;

import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.view.Surface;

import app.morphe.extension.instagram.patches.uploadQuality.UploadQuality;

import java.io.File;
import java.nio.ByteBuffer;

final class InstantsVideoTranscoder {
    private static final int TIMEOUT_US = 10_000;

    // Fail when the encoder makes no progress this long after decoder EOS.
    private static final long ENCODER_STALL_TIMEOUT_NS = 15_000_000_000L;

    private InstantsVideoTranscoder() {
    }

    static boolean transcode(File source, File target, int rotationDegrees) {
        MediaExtractor extractor = new MediaExtractor();
        MediaCodec decoder = null;
        MediaCodec encoder = null;
        MediaMuxer muxer = null;
        Surface surface = null;
        boolean muxerStarted = false;
        boolean muxerStopped = false;
        boolean success = false;
        try {
            extractor.setDataSource(source.getAbsolutePath());

            int videoTrack = -1;
            int audioTrack = -1;
            MediaFormat videoFormat = null;
            MediaFormat audioFormat = null;
            for (int i = 0; i < extractor.getTrackCount(); i++) {
                MediaFormat format = extractor.getTrackFormat(i);
                String mime = format.getString(MediaFormat.KEY_MIME);
                if (mime == null) continue;
                if (videoTrack < 0 && mime.startsWith("video/")) {
                    videoTrack = i;
                    videoFormat = format;
                } else if (audioTrack < 0 && mime.startsWith("audio/")) {
                    audioTrack = i;
                    audioFormat = format;
                }
            }
            if (videoTrack < 0 || videoFormat == null) return false;

            // Audio is copied through; only AAC fits the MP4 muxer.
            if (audioFormat != null) {
                String audioMime = audioFormat.getString(MediaFormat.KEY_MIME);
                if (!MediaFormat.MIMETYPE_AUDIO_AAC.equals(audioMime)) {
                    return false;
                }
            }

            int width = videoFormat.getInteger(MediaFormat.KEY_WIDTH);
            int height = videoFormat.getInteger(MediaFormat.KEY_HEIGHT);

            int encWidth = (width / 2) * 2;
            int encHeight = (height / 2) * 2;

            MediaFormat encoderFormat = MediaFormat.createVideoFormat(
                    MediaFormat.MIMETYPE_VIDEO_AVC, encWidth, encHeight);
            encoderFormat.setInteger(MediaFormat.KEY_COLOR_FORMAT,
                    MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface);
            encoderFormat.setInteger(MediaFormat.KEY_BIT_RATE, UploadQuality.instantsTranscodeBitrate());
            encoderFormat.setInteger(MediaFormat.KEY_FRAME_RATE, UploadQuality.instantsTranscodeFrameRate(encWidth, encHeight));
            encoderFormat.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1);

            encoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC);
            encoder.configure(encoderFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
            surface = encoder.createInputSurface();
            encoder.start();

            decoder = MediaCodec.createDecoderByType(videoFormat.getString(MediaFormat.KEY_MIME));
            decoder.configure(videoFormat, surface, null, 0);
            decoder.start();

            muxer = new MediaMuxer(target.getAbsolutePath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
            if (rotationDegrees != 0) muxer.setOrientationHint(rotationDegrees);

            extractor.selectTrack(videoTrack);

            boolean inputDone = false;
            boolean outputDone = false;
            boolean encoderDone = false;
            int videoTrackIndex = -1;
            int audioTrackIndex = -1;
            long lastEncoderProgressNs = System.nanoTime();

            MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();

            while (!encoderDone) {

                if (!inputDone) {
                    int inIndex = decoder.dequeueInputBuffer(TIMEOUT_US);
                    if (inIndex >= 0) {
                        ByteBuffer buffer = decoder.getInputBuffer(inIndex);
                        int size = extractor.readSampleData(buffer, 0);
                        if (size < 0) {
                            decoder.queueInputBuffer(inIndex, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                            inputDone = true;
                        } else {
                            decoder.queueInputBuffer(inIndex, 0, size, extractor.getSampleTime(), 0);
                            extractor.advance();
                        }
                    }
                }

                if (!outputDone) {
                    int outIndex = decoder.dequeueOutputBuffer(info, TIMEOUT_US);
                    if (outIndex >= 0) {
                        boolean endOfStream =
                                (info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0;

                        decoder.releaseOutputBuffer(outIndex, info.presentationTimeUs * 1000L);
                        if (endOfStream) {
                            outputDone = true;
                            encoder.signalEndOfInputStream();
                        }
                    } else if (outIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {

                    }
                }

                int encIndex = encoder.dequeueOutputBuffer(info, TIMEOUT_US);
                if (encIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                    lastEncoderProgressNs = System.nanoTime();
                    videoTrackIndex = muxer.addTrack(encoder.getOutputFormat());
                    if (videoTrackIndex < 0) {
                        throw new IllegalStateException("muxer rejected the video track");
                    }
                    if (audioFormat != null) {
                        audioTrackIndex = muxer.addTrack(audioFormat);
                        if (audioTrackIndex < 0) {
                            throw new IllegalStateException("muxer rejected the audio track");
                        }
                    }
                    muxer.start();
                    muxerStarted = true;
                } else if (encIndex >= 0) {
                    lastEncoderProgressNs = System.nanoTime();
                    ByteBuffer encoded = encoder.getOutputBuffer(encIndex);
                    if (encoded != null && info.size > 0 && muxerStarted
                            && (info.flags & MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0) {
                        muxer.writeSampleData(videoTrackIndex, encoded, info);
                    }
                    encoder.releaseOutputBuffer(encIndex, false);
                    if ((info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                        encoderDone = true;
                    }
                } else if (outputDone && encIndex == MediaCodec.INFO_TRY_AGAIN_LATER
                        && System.nanoTime() - lastEncoderProgressNs > ENCODER_STALL_TIMEOUT_NS) {

                    throw new IllegalStateException("encoder stalled after decoder EOS");
                }
            }

            if (audioFormat != null && muxerStarted) {
                MediaExtractor audioExtractor = new MediaExtractor();
                try {
                    audioExtractor.setDataSource(source.getAbsolutePath());
                    audioExtractor.selectTrack(audioTrack);
                    ByteBuffer buffer = ByteBuffer.allocate(256 * 1024);
                    while (true) {
                        int size = audioExtractor.readSampleData(buffer, 0);
                        if (size < 0) break;
                        MediaCodec.BufferInfo audioInfo = new MediaCodec.BufferInfo();
                        audioInfo.offset = 0;
                        audioInfo.size = size;
                        audioInfo.presentationTimeUs = audioExtractor.getSampleTime();
                        audioInfo.flags = 0;
                        muxer.writeSampleData(audioTrackIndex, buffer, audioInfo);
                        audioExtractor.advance();
                    }
                } finally {
                    audioExtractor.release();
                }
            }

            if (!muxerStarted) {
                throw new IllegalStateException("muxer never started");
            }
            // Finalize the container before reporting success.
            muxer.stop();
            muxerStopped = true;
            success = true;
            return true;
        } catch (Throwable t) {
            return false;
        } finally {
            try {
                if (muxer != null && muxerStarted && !muxerStopped) {
                    muxer.stop();
                }
            } catch (Throwable ignored) {
            }
            try {
                if (muxer != null) muxer.release();
            } catch (Throwable ignored) {
            }
            try {
                if (decoder != null) decoder.stop();
            } catch (Throwable ignored) {
            }
            try {
                if (decoder != null) decoder.release();
            } catch (Throwable ignored) {
            }
            try {
                if (encoder != null) encoder.stop();
            } catch (Throwable ignored) {
            }
            try {
                if (encoder != null) encoder.release();
            } catch (Throwable ignored) {
            }
            try {
                if (surface != null) surface.release();
            } catch (Throwable ignored) {
            }
            try {
                extractor.release();
            } catch (Throwable ignored) {
            }
            if (!success) {

                try {

                    target.delete();
                } catch (Throwable ignored) {
                }
            }
        }
    }
}
