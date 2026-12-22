/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.content.Context;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import java.io.IOException;
import java.io.InterruptedIOException;
import java.nio.ByteBuffer;

final class LocketVideo {
    static void mute(Context context, Uri source, Uri destination) throws IOException {
        MediaExtractor extractor = new MediaExtractor();
        try {
            extractor.setDataSource(context, source, null);
            for (int i = 0; i < extractor.getTrackCount(); i++) {
                MediaFormat format = extractor.getTrackFormat(i);
                String mime = format.getString(MediaFormat.KEY_MIME);
                if (mime == null || !mime.startsWith("video/")) continue;
                extractor.selectTrack(i);
                try (ParcelFileDescriptor fd = context.getContentResolver().openFileDescriptor(destination, "rw")) {
                    if (fd == null) throw new IOException();
                    MediaMuxer muxer = new MediaMuxer(fd.getFileDescriptor(), MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
                    try {
                        if (format.containsKey(MediaFormat.KEY_ROTATION)) {
                            muxer.setOrientationHint(format.getInteger(MediaFormat.KEY_ROTATION));
                        }
                        int track = muxer.addTrack(format);
                        muxer.start();
                        ByteBuffer buffer = ByteBuffer.allocateDirect(16 << 20);
                        MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
                        int frames = 0;
                        do {
                            if (Thread.currentThread().isInterrupted()) throw new InterruptedIOException();
                            buffer.clear();
                            int size = extractor.readSampleData(buffer, 0);
                            if (size < 0) break;
                            int flags = extractor.getSampleFlags();
                            if ((flags & MediaExtractor.SAMPLE_FLAG_ENCRYPTED) != 0) throw new IOException();
                            info.set(0, size, extractor.getSampleTime(), (flags & MediaExtractor.SAMPLE_FLAG_SYNC) != 0
                                    ? MediaCodec.BUFFER_FLAG_KEY_FRAME : 0);
                            muxer.writeSampleData(track, buffer, info);
                            frames++;
                        } while (extractor.advance());
                        if (frames == 0) throw new IOException();
                        muxer.stop();
                    } finally {
                        muxer.release();
                    }
                }
                return;
            }
            throw new IOException();
        } finally {
            extractor.release();
        }
    }
}
