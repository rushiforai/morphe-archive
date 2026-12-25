/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ImageFormat;
import android.graphics.RectF;
import android.media.Image;
import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaCodecList;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.net.Uri;
import android.os.SystemClock;
import java.io.File;
import java.io.IOException;
import java.io.InterruptedIOException;
import java.nio.ByteBuffer;

/** Hardware AVC encoding for short clips made from local still images. */
final class LocketPhotoReel {
    private static final int SIDE = 720;
    private static final int FPS = 24;
    private static final int HOLD_FRAMES = 16;
    private static final int FLEXIBLE = MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible;
    private static final String MIME = MediaFormat.MIMETYPE_VIDEO_AVC;
    private static final long MAX_FILE = 128L << 20;
    static final int MAX_PHOTOS = 8;

    private LocketPhotoReel() {}

    interface Loader { Bitmap load(Uri source) throws IOException; }

    static int[] order(int photos, boolean reverse) {
        if (photos < 2 || photos > MAX_PHOTOS) throw new IllegalArgumentException("Choose 2–8 photos");
        int[] order = new int[reverse ? 2 * photos - 1 : photos];
        for (int i = 0; i < order.length; i++) order[i] = i < photos ? i : 2 * photos - 2 - i;
        return order;
    }

    static long timestamp(int frameIndex) { return frameIndex * 1_000_000L / FPS; }

    static final class Frame {
        final byte[] y, u, v;
        Frame(int width, int height) {
            y = new byte[width * height];
            u = new byte[width * height / 4];
            v = new byte[width * height / 4];
        }
    }

    static Frame yuv(int[] colors, int width, int height) throws InterruptedIOException {
        if (width <= 0 || height <= 0 || (width & 1) != 0 || (height & 1) != 0
                || (long) width * height != colors.length) throw new IllegalArgumentException("Invalid YUV dimensions");
        Frame frame = new Frame(width, height);
        for (int row = 0; row < height; row += 2) {
            checkInterrupted();
            for (int col = 0; col < width; col += 2) {
                int red = 0, green = 0, blue = 0;
                for (int down = 0; down < 2; down++) for (int across = 0; across < 2; across++) {
                    int index = (row + down) * width + col + across;
                    int pixel = colors[index];
                    int r = Color.red(pixel), g = Color.green(pixel), b = Color.blue(pixel);
                    frame.y[index] = (byte) ((66 * r + 129 * g + 25 * b + 128 >> 8) + 16);
                    red += r;
                    green += g;
                    blue += b;
                }
                int uv = (row / 2) * (width / 2) + col / 2;
                frame.u[uv] = (byte) ((-38 * red - 74 * green + 112 * blue + 512 >> 10) + 128);
                frame.v[uv] = (byte) ((112 * red - 94 * green - 18 * blue + 512 >> 10) + 128);
            }
        }
        return frame;
    }

    static File prepare(Context context, Uri[] photos, boolean reverse, Loader loader) throws IOException {
        int[] sequence = order(photos.length, reverse);
        String encoder = hardwareEncoder();
        if (encoder == null) throw new IOException("No compatible hardware H.264 encoder");
        Frame[] frames = new Frame[photos.length];
        int[] colors = new int[SIDE * SIDE];
        Bitmap square = Bitmap.createBitmap(SIDE, SIDE, Bitmap.Config.ARGB_8888);
        try {
            Canvas canvas = new Canvas(square);
            RectF bounds = new RectF(0, 0, SIDE, SIDE);
            for (int i = 0; i < photos.length; i++) {
                checkInterrupted();
                Bitmap source = loader.load(photos[i]);
                try {
                    canvas.drawColor(Color.BLACK);
                    LocketStudioEffects.fit(canvas, source, bounds);
                    square.getPixels(colors, 0, SIDE, 0, 0, SIDE, SIDE);
                    frames[i] = yuv(colors, SIDE, SIDE);
                } finally {
                    source.recycle();
                }
            }
        } finally {
            square.recycle();
        }
        File cache = context.getCacheDir();
        LocketMotionPhoto.clearExpiredStages(cache);
        File staged = File.createTempFile("lk-reel-clip-", ".mp4", cache);
        boolean complete = false;
        try {
            encode(encoder, staged, frames, sequence);
            if (staged.length() <= 0 || staged.length() > MAX_FILE) throw new IOException("Invalid output clip size");
            complete = true;
            return staged;
        } finally {
            if (!complete) staged.delete();
        }
    }

    private static String hardwareEncoder() {
        if (android.os.Build.VERSION.SDK_INT < 29) return null;
        return Api29.findHardwareEncoder();
    }

    @android.annotation.TargetApi(29)
    private static final class Api29 {
        static String findHardwareEncoder() {
            for (MediaCodecInfo info : new MediaCodecList(MediaCodecList.REGULAR_CODECS).getCodecInfos()) {
                if (!info.isEncoder() || !info.isHardwareAccelerated() || info.isAlias()) continue;
                try {
                    MediaCodecInfo.CodecCapabilities caps = info.getCapabilitiesForType(MIME);
                    if (!caps.getVideoCapabilities().areSizeAndRateSupported(SIDE, SIDE, FPS)) continue;
                    for (int supported : caps.colorFormats) if (supported == FLEXIBLE) return info.getName();
                } catch (IllegalArgumentException unsupportedMime) {
                    // This encoder does not offer AVC.
                }
            }
            return null;
        }
    }

    private static void encode(String encoder, File target, Frame[] photos, int[] sequence) throws IOException {
        MediaFormat format = MediaFormat.createVideoFormat(MIME, SIDE, SIDE);
        format.setInteger(MediaFormat.KEY_COLOR_FORMAT, FLEXIBLE);
        format.setInteger(MediaFormat.KEY_COLOR_STANDARD, MediaFormat.COLOR_STANDARD_BT601_NTSC);
        format.setInteger(MediaFormat.KEY_COLOR_RANGE, MediaFormat.COLOR_RANGE_LIMITED);
        format.setInteger(MediaFormat.KEY_BIT_RATE, 2_500_000);
        format.setInteger(MediaFormat.KEY_FRAME_RATE, FPS);
        format.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1);
        MediaCodec codec = MediaCodec.createByCodecName(encoder);
        try {
            codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
            codec.start();
            MediaMuxer output = new MediaMuxer(target.getPath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
            try {
                drain(codec, output, photos, sequence);
                output.stop();
            } finally {
                output.release();
            }
        } finally {
            codec.release();
        }
    }

    private static void drain(MediaCodec codec, MediaMuxer output, Frame[] photos, int[] sequence) throws IOException {
        int frame = 0, total = sequence.length * HOLD_FRAMES, track = -1, written = 0;
        boolean sentEnd = false;
        MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
        long lastActivity = SystemClock.elapsedRealtime();
        long deadline = lastActivity + 90_000;
        while (true) {
            checkInterrupted();
            long now = SystemClock.elapsedRealtime();
            if (now > deadline || now - lastActivity > 8_000) throw new IOException("H.264 encoder timed out");
            if (!sentEnd) {
                int slot = codec.dequeueInputBuffer(4_000);
                if (slot >= 0) {
                    if (frame == total) {
                        codec.queueInputBuffer(slot, 0, 0, timestamp(frame), MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                        sentEnd = true;
                    } else {
                        Frame data = photos[sequence[frame / HOLD_FRAMES]];
                        writeImage(codec, slot, data);
                        codec.queueInputBuffer(slot, 0, SIDE * SIDE * 3 / 2, timestamp(frame), 0);
                        frame++;
                    }
                    lastActivity = now;
                }
            }
            int slot = codec.dequeueOutputBuffer(info, 4_000);
            if (slot == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                if (track >= 0) throw new IOException("Unexpected encoder format change");
                track = output.addTrack(codec.getOutputFormat());
                output.start();
                lastActivity = now;
            } else if (slot >= 0) {
                boolean end = (info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0;
                try {
                    if (info.size > 0 && (info.flags & MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0) {
                        ByteBuffer bytes = codec.getOutputBuffer(slot);
                        if (bytes == null || track < 0 || (info.flags & MediaCodec.BUFFER_FLAG_PARTIAL_FRAME) != 0
                                || (written == 0 && (info.flags & MediaCodec.BUFFER_FLAG_KEY_FRAME) == 0)) {
                            throw new IOException("Incomplete AVC output frame");
                        }
                        output.writeSampleData(track, bytes, info);
                        written++;
                    }
                } finally {
                    codec.releaseOutputBuffer(slot, false);
                }
                if (end) {
                    if (!sentEnd || written != total) throw new IOException("Reel lost encoded frames");
                    return;
                }
                lastActivity = now;
            }
        }
    }

    private static void writeImage(MediaCodec codec, int slot, Frame data) throws IOException {
        Image image = codec.getInputImage(slot);
        if (image == null || image.getFormat() != ImageFormat.YUV_420_888 || image.getWidth() != SIDE || image.getHeight() != SIDE) {
            throw new IOException("Encoder did not provide a flexible YUV420 image");
        }
        Image.Plane[] planes = image.getPlanes();
        if (planes.length != 3) throw new IOException("Encoder did not provide three YUV planes");
        writePlane(data.y, SIDE, SIDE, planes[0].getBuffer(), planes[0].getRowStride(), planes[0].getPixelStride());
        writePlane(data.u, SIDE / 2, SIDE / 2, planes[1].getBuffer(), planes[1].getRowStride(), planes[1].getPixelStride());
        writePlane(data.v, SIDE / 2, SIDE / 2, planes[2].getBuffer(), planes[2].getRowStride(), planes[2].getPixelStride());
        // MediaCodec owns the input Image and invalidates it when the input slot is queued.
    }

    static void writePlane(byte[] pixels, int width, int height, ByteBuffer target, int rowStride, int pixelStride) throws IOException {
        if (width < 1 || height < 1 || (long) width * height != pixels.length || rowStride <= 0 || pixelStride <= 0) {
            throw new IOException("Invalid encoder plane");
        }
        int start = target.position();
        long rowWidth = (long) (width - 1) * pixelStride + 1;
        if (rowWidth > rowStride || (long) start + (height - 1L) * rowStride + rowWidth > target.limit()) {
            throw new IOException("Encoder image plane is too small");
        }
        try {
            for (int row = 0; row < height; row++) {
                checkInterrupted();
                int at = start + row * rowStride;
                if (pixelStride == 1) {
                    target.position(at);
                    target.put(pixels, row * width, width);
                } else {
                    for (int col = 0; col < width; col++) target.put(at + col * pixelStride, pixels[row * width + col]);
                }
            }
        } finally {
            target.position(start);
        }
    }

    private static void checkInterrupted() throws InterruptedIOException {
        if (Thread.currentThread().isInterrupted()) throw new InterruptedIOException("Reel canceled");
    }
}
