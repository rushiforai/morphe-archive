/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMuxer;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;

/**
 * Puts a recorded call's picture and sound together in one .mp4, as they were encoded, so nothing
 * loses quality and an hour's call takes seconds.
 */
final class CallVideoFile {
    private CallVideoFile() {}

    private static final int ROOM = 2 << 20;

    /** One finished file's samples, in order. */
    interface Samples {
        /** The next sample's time in microseconds, or -1 past the last. */
        long at();

        void read(ByteBuffer into, MediaCodec.BufferInfo info) throws IOException;

        void next();
    }

    /** The new file. */
    interface Out {
        void picture(ByteBuffer sample, MediaCodec.BufferInfo info);

        void sound(ByteBuffer sample, MediaCodec.BufferInfo info);
    }

    static void join(File picture, File sound, File out) throws IOException {
        MediaExtractor pictures = new MediaExtractor();
        MediaExtractor sounds = new MediaExtractor();
        MediaMuxer muxer = null;
        try {
            MediaFormat pictured = open(pictures, picture, "video/");
            MediaFormat sounded = open(sounds, sound, "audio/");
            muxer = new MediaMuxer(out.getPath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
            int pictureTrack = muxer.addTrack(pictured);
            int soundTrack = muxer.addTrack(sounded);
            muxer.start();
            MediaMuxer into = muxer;
            interleave(samples(pictures), samples(sounds), new Out() {
                @Override public void picture(ByteBuffer sample, MediaCodec.BufferInfo info) {
                    into.writeSampleData(pictureTrack, sample, info);
                }

                @Override public void sound(ByteBuffer sample, MediaCodec.BufferInfo info) {
                    into.writeSampleData(soundTrack, sample, info);
                }
            });
            muxer.stop();
        } catch (IllegalStateException | IllegalArgumentException failure) {
            throw new IOException("The call's picture and sound couldn't be put together", failure);
        } finally {
            pictures.release();
            sounds.release();
            if (muxer != null) muxer.release();
        }
    }

    /**
     * Writes both in the order of their times, which is how a player reads them. The film ends with
     * its sound: pictures after that are left out, and the last one stays up until then.
     */
    static void interleave(Samples pictures, Samples sounds, Out out) throws IOException {
        ByteBuffer buffer = ByteBuffer.allocateDirect(ROOM);
        MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
        long end = 0;
        while (sounds.at() >= 0) {
            long sound = sounds.at();
            while (pictures.at() >= 0 && pictures.at() <= sound) {
                pictures.read(buffer, info);
                out.picture(buffer, info);
                pictures.next();
            }
            sounds.read(buffer, info);
            out.sound(buffer, info);
            end = sound;
            sounds.next();
        }
        // An empty sample at the end says how long the last picture is shown.
        buffer.clear().limit(0);
        info.set(0, 0, end, MediaCodec.BUFFER_FLAG_END_OF_STREAM);
        out.picture(buffer, info);
    }

    private static MediaFormat open(MediaExtractor extractor, File file, String kind) throws IOException {
        extractor.setDataSource(file.getPath());
        for (int track = 0; track < extractor.getTrackCount(); track++) {
            MediaFormat format = extractor.getTrackFormat(track);
            String mime = format.getString(MediaFormat.KEY_MIME);
            if (mime == null || !mime.startsWith(kind)) continue;
            extractor.selectTrack(track);
            return format;
        }
        throw new IOException("No " + kind + " in the recorded call");
    }

    private static Samples samples(MediaExtractor extractor) {
        return new Samples() {
            @Override public long at() {
                return extractor.getSampleTime();
            }

            @Override public void read(ByteBuffer into, MediaCodec.BufferInfo info) throws IOException {
                into.clear();
                int size = extractor.readSampleData(into, 0);
                if (size < 0) throw new IOException("The recorded call ended early");
                boolean key = (extractor.getSampleFlags() & MediaExtractor.SAMPLE_FLAG_SYNC) != 0;
                info.set(0, size, extractor.getSampleTime(), key ? MediaCodec.BUFFER_FLAG_KEY_FRAME : 0);
                into.position(0);
                into.limit(size);
            }

            @Override public void next() {
                extractor.advance();
            }
        };
    }
}
