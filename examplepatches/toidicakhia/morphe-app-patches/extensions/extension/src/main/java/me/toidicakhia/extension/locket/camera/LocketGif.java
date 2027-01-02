/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Converts a gallery GIF into an MP4 video and sends it through Locket's video pipeline.

package me.toidicakhia.extension.locket.camera;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Movie;
import android.graphics.Paint;
import android.media.Image;
import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaCodecList;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.net.Uri;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;

@SuppressWarnings("unused")
public final class LocketGif {

    private static final String TAG = "LocketGif";
    private static final int MAX_EDGE = 720;
    private static final int FPS = 15;
    private static final long FRAME_INTERVAL_MS = 1000L / FPS;
    private static final int MAX_FRAMES = 225; // 15 seconds at 15 fps
    private static final int FRAME_TIMEOUT_US = 20_000;

    private LocketGif() {}

    static boolean isGifName(String name) {
        return name != null && name.toLowerCase(Locale.ROOT).endsWith(".gif");
    }

    static boolean isGifHeader(byte[] header) {
        if (header == null || header.length < 6) {
            return false;
        }
        String magic = new String(header, 0, 6, StandardCharsets.US_ASCII);
        return "GIF87a".equals(magic) || "GIF89a".equals(magic);
    }

    public static boolean isGif(Context context, Uri uri, String type) {
        if (type != null && type.equalsIgnoreCase("image/gif")) {
            return true;
        }
        try {
            String name = displayName(context, uri);
            if (isGifName(name)) {
                return true;
            }
        } catch (Throwable ignored) {
        }
        // Providers sometimes return a generic image/* or octet-stream MIME; only then probe magic.
        if (type != null && !type.startsWith("image/") && !type.equalsIgnoreCase("application/octet-stream")) {
            return false;
        }
        if (type != null && type.startsWith("image/") && !type.equalsIgnoreCase("image/*")) {
            return false;
        }
        try (InputStream in = context.getContentResolver().openInputStream(uri)) {
            byte[] header = new byte[6];
            return in != null && in.read(header) == 6 && isGifHeader(header);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static String displayName(Context context, Uri uri) {
        try (android.database.Cursor cursor = context.getContentResolver()
                .query(uri, new String[] {android.provider.OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getString(0);
            }
        }
        String path = uri.getLastPathSegment();
        return path == null ? null : path;
    }

    /** Returns {width, height} scaled to fit maxEdge and rounded down to even dimensions. */
    static int[] scaledSize(int width, int height, int maxEdge) {
        if (width <= 0 || height <= 0 || maxEdge <= 0) {
            return new int[] {0, 0};
        }
        float scale = Math.min(1f, (float) maxEdge / Math.max(width, height));
        int w = Math.max(2, Math.round(width * scale));
        int h = Math.max(2, Math.round(height * scale));
        return new int[] {w & ~1, h & ~1};
    }

    /** Converts on a background thread and installs the video draft. */
    static boolean convertAndSubmit(Context context, Uri uri, Object captureVm, Object[] before, Object pick) {
        if (!LocketSettings.GIF_TO_VIDEO.isActive()) {
            return false;
        }
        File dir = new File(context.getCacheDir(), "locket_gif");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        long stamp = System.currentTimeMillis();
        File gif = new File(dir, "gif_" + stamp + ".gif");
        File mp4 = new File(dir, "gif_" + stamp + ".mp4");
        try {
            copyUri(context, uri, gif);
            if (!convertToMp4(gif, mp4)) {
                throw new IllegalStateException("GIF decode/encode produced no video");
            }
            LocketLogger.i(TAG, "Converted GIF to " + mp4.length() + "-byte MP4");
            return LocketVideoUpload.buildDraft(context, Uri.fromFile(mp4), captureVm, before, pick, null, null);
        } catch (Throwable error) {
            LocketLogger.w(TAG, "GIF to video conversion failed", error);
            return false;
        } finally {
            deleteQuietly(gif);
            deleteQuietly(mp4);
        }
    }

    private static void copyUri(Context context, Uri uri, File target) throws Exception {
        try (InputStream in = context.getContentResolver().openInputStream(uri);
                OutputStream out = new FileOutputStream(target)) {
            if (in == null) {
                throw new IllegalStateException("Could not open GIF");
            }
            byte[] buffer = new byte[64 * 1024];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
        }
    }

    static boolean convertToMp4(File gifFile, File mp4File) throws Exception {
        Movie movie = Movie.decodeFile(gifFile.getAbsolutePath());
        if (movie == null || movie.width() <= 0 || movie.height() <= 0) {
            return false;
        }
        int[] size = scaledSize(movie.width(), movie.height(), MAX_EDGE);
        int width = size[0];
        int height = size[1];
        long durationMs = movie.duration();
        if (durationMs <= 0L) {
            durationMs = FRAME_INTERVAL_MS;
        }
        int frameCount = (int) Math.min(MAX_FRAMES, Math.max(1L, durationMs / FRAME_INTERVAL_MS));
        int colorFormat = chooseColorFormat();
        if (colorFormat == 0) {
            return false;
        }
        MediaFormat format = MediaFormat.createVideoFormat("video/avc", width, height);
        format.setInteger(MediaFormat.KEY_COLOR_FORMAT, colorFormat);
        format.setInteger(MediaFormat.KEY_BIT_RATE, 1_500_000);
        format.setInteger(MediaFormat.KEY_FRAME_RATE, FPS);
        format.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1);

        MediaCodec codec = MediaCodec.createEncoderByType("video/avc");
        MediaMuxer muxer = null;
        MuxState state = new MuxState();
        try {
            codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
            codec.start();
            muxer = new MediaMuxer(mp4File.getAbsolutePath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
            MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            for (int frame = 0; frame < frameCount; frame++) {
                Bitmap bitmap = renderFrame(movie, width, height, frame * FRAME_INTERVAL_MS, paint);
                boolean eos = frame == frameCount - 1;
                long ptsUs = (frame * FRAME_INTERVAL_MS) * 1000L;
                encodeFrame(codec, bitmap, width, height, colorFormat, ptsUs, eos);
                bitmap.recycle();
                drain(codec, muxer, info, state, 0);
            }
            for (int attempt = 0; attempt < 500 && !state.eos; attempt++) {
                drain(codec, muxer, info, state, FRAME_TIMEOUT_US);
            }
            if (!state.started || !state.eos) {
                throw new IllegalStateException("GIF encoder did not finalize the video");
            }
        } finally {
            try {
                codec.stop();
            } catch (Throwable ignored) {
            }
            codec.release();
            if (muxer != null) {
                try {
                    if (state.started) {
                        muxer.stop();
                    }
                } catch (Throwable ignored) {
                }
                muxer.release();
            }
        }
        return mp4File.isFile() && mp4File.length() > 0L;
    }

    private static final class MuxState {
        int track = -1;
        boolean started;
        boolean eos;
    }

    private static Bitmap renderFrame(Movie movie, int width, int height, long timeMs, Paint paint) {
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(Color.BLACK);
        float scaleX = (float) width / movie.width();
        float scaleY = (float) height / movie.height();
        canvas.save();
        canvas.scale(scaleX, scaleY);
        movie.setTime((int) Math.min(Integer.MAX_VALUE, timeMs));
        movie.draw(canvas, 0f, 0f, paint);
        canvas.restore();
        return bitmap;
    }

    private static void encodeFrame(MediaCodec codec, Bitmap bitmap, int width, int height, int colorFormat,
            long ptsUs, boolean eos) throws Exception {
        int inputIndex = -1;
        for (int attempt = 0; attempt < 100; attempt++) {
            inputIndex = codec.dequeueInputBuffer(FRAME_TIMEOUT_US);
            if (inputIndex >= 0) {
                break;
            }
        }
        if (inputIndex < 0) {
            throw new IllegalStateException("No encoder input buffer");
        }
        int[] pixels = new int[width * height];
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height);
        if (colorFormat == MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible) {
            Image image = codec.getInputImage(inputIndex);
            if (image == null || !fillImage(image, pixels, width, height)) {
                ByteBuffer input = codec.getInputBuffer(inputIndex);
                if (input == null) {
                    throw new IllegalStateException("No encoder input buffer");
                }
                byte[] yuv = toI420(pixels, width, height);
                input.clear();
                input.put(yuv);
                input.position(0);
                input.limit(yuv.length);
            }
        } else {
            ByteBuffer input = codec.getInputBuffer(inputIndex);
            if (input == null) {
                throw new IllegalStateException("No encoder input buffer");
            }
            byte[] yuv = colorFormat == MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar
                    ? toNv12(pixels, width, height) : toI420(pixels, width, height);
            input.clear();
            input.put(yuv);
            input.position(0);
            input.limit(yuv.length);
        }
        int flags = eos ? MediaCodec.BUFFER_FLAG_END_OF_STREAM : 0;
        codec.queueInputBuffer(inputIndex, 0, yuvSize(width, height, colorFormat), ptsUs, flags);
    }

    private static int yuvSize(int width, int height, int colorFormat) {
        return width * height + (width * height) / 2;
    }

    private static boolean fillImage(Image image, int[] pixels, int width, int height) {
        try {
            Image.Plane[] planes = image.getPlanes();
            if (planes.length < 3) {
                return false;
            }
            fillYPlane(planes[0], pixels, width, height);
            fillChromaPlane(planes[1], pixels, width, height, true);
            fillChromaPlane(planes[2], pixels, width, height, false);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void fillYPlane(Image.Plane plane, int[] pixels, int width, int height) {
        ByteBuffer buffer = plane.getBuffer();
        int rowStride = plane.getRowStride();
        int pixelStride = plane.getPixelStride();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int p = pixels[y * width + x];
                int r = (p >> 16) & 0xff;
                int g = (p >> 8) & 0xff;
                int b = p & 0xff;
                int value = ((66 * r + 129 * g + 25 * b + 128) >> 8) + 16;
                int offset = y * rowStride + x * pixelStride;
                if (offset < buffer.limit()) {
                    buffer.put(offset, (byte) Math.max(0, Math.min(255, value)));
                }
            }
        }
    }

    private static void fillChromaPlane(Image.Plane plane, int[] pixels, int width, int height, boolean uPlane) {
        ByteBuffer buffer = plane.getBuffer();
        int rowStride = plane.getRowStride();
        int pixelStride = plane.getPixelStride();
        int cw = width / 2;
        int ch = height / 2;
        for (int y = 0; y < ch; y++) {
            for (int x = 0; x < cw; x++) {
                int r = 0, g = 0, b = 0;
                for (int dy = 0; dy < 2; dy++) {
                    int py = Math.min(height - 1, y * 2 + dy);
                    for (int dx = 0; dx < 2; dx++) {
                        int px = Math.min(width - 1, x * 2 + dx);
                        int p = pixels[py * width + px];
                        r += (p >> 16) & 0xff;
                        g += (p >> 8) & 0xff;
                        b += p & 0xff;
                    }
                }
                r /= 4;
                g /= 4;
                b /= 4;
                int value = uPlane
                        ? ((-38 * r - 74 * g + 112 * b + 128) >> 8) + 128
                        : ((112 * r - 94 * g - 18 * b + 128) >> 8) + 128;
                int offset = y * rowStride + x * pixelStride;
                if (offset < buffer.limit()) {
                    buffer.put(offset, (byte) Math.max(0, Math.min(255, value)));
                }
            }
        }
    }

    private static byte[] toI420(int[] pixels, int width, int height) {
        int ySize = width * height;
        int uvSize = ySize / 4;
        byte[] out = new byte[ySize + uvSize * 2];
        int uOffset = ySize;
        int vOffset = ySize + uvSize;
        int cw = width / 2;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int p = pixels[y * width + x];
                int r = (p >> 16) & 0xff;
                int g = (p >> 8) & 0xff;
                int b = p & 0xff;
                out[y * width + x] = (byte) (((66 * r + 129 * g + 25 * b + 128) >> 8) + 16);
                if ((x & 1) == 0 && (y & 1) == 0) {
                    int p1 = pixels[y * width + Math.min(width - 1, x + 1)];
                    int p2 = pixels[Math.min(height - 1, y + 1) * width + x];
                    int p3 = pixels[Math.min(height - 1, y + 1) * width + Math.min(width - 1, x + 1)];
                    int rAvg = (r + ((p1 >> 16) & 0xff) + ((p2 >> 16) & 0xff) + ((p3 >> 16) & 0xff)) / 4;
                    int gAvg = (g + ((p1 >> 8) & 0xff) + ((p2 >> 8) & 0xff) + ((p3 >> 8) & 0xff)) / 4;
                    int bAvg = (b + (p1 & 0xff) + (p2 & 0xff) + (p3 & 0xff)) / 4;
                    int u = ((-38 * rAvg - 74 * gAvg + 112 * bAvg + 128) >> 8) + 128;
                    int v = ((112 * rAvg - 94 * gAvg - 18 * bAvg + 128) >> 8) + 128;
                    int idx = (y / 2) * cw + (x / 2);
                    out[uOffset + idx] = (byte) Math.max(0, Math.min(255, u));
                    out[vOffset + idx] = (byte) Math.max(0, Math.min(255, v));
                }
            }
        }
        return out;
    }

    private static byte[] toNv12(int[] pixels, int width, int height) {
        int ySize = width * height;
        byte[] out = new byte[ySize + ySize / 2];
        int uvOffset = ySize;
        int cw = width / 2;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int p = pixels[y * width + x];
                int r = (p >> 16) & 0xff;
                int g = (p >> 8) & 0xff;
                int b = p & 0xff;
                out[y * width + x] = (byte) (((66 * r + 129 * g + 25 * b + 128) >> 8) + 16);
                if ((x & 1) == 0 && (y & 1) == 0) {
                    int p1 = pixels[y * width + Math.min(width - 1, x + 1)];
                    int p2 = pixels[Math.min(height - 1, y + 1) * width + x];
                    int p3 = pixels[Math.min(height - 1, y + 1) * width + Math.min(width - 1, x + 1)];
                    int rAvg = (r + ((p1 >> 16) & 0xff) + ((p2 >> 16) & 0xff) + ((p3 >> 16) & 0xff)) / 4;
                    int gAvg = (g + ((p1 >> 8) & 0xff) + ((p2 >> 8) & 0xff) + ((p3 >> 8) & 0xff)) / 4;
                    int bAvg = (b + (p1 & 0xff) + (p2 & 0xff) + (p3 & 0xff)) / 4;
                    int u = ((-38 * rAvg - 74 * gAvg + 112 * bAvg + 128) >> 8) + 128;
                    int v = ((112 * rAvg - 94 * gAvg - 18 * bAvg + 128) >> 8) + 128;
                    int idx = uvOffset + (y / 2) * cw * 2 + (x / 2) * 2;
                    out[idx] = (byte) Math.max(0, Math.min(255, u));
                    out[idx + 1] = (byte) Math.max(0, Math.min(255, v));
                }
            }
        }
        return out;
    }

    private static int chooseColorFormat() {
        try {
            MediaCodecList list = new MediaCodecList(MediaCodecList.REGULAR_CODECS);
            for (MediaCodecInfo info : list.getCodecInfos()) {
                if (!info.isEncoder()) {
                    continue;
                }
                for (String type : info.getSupportedTypes()) {
                    if (!"video/avc".equalsIgnoreCase(type)) {
                        continue;
                    }
                    MediaCodecInfo.CodecCapabilities caps = info.getCapabilitiesForType(type);
                    for (int format : caps.colorFormats) {
                        if (format == MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible) {
                            return format;
                        }
                    }
                    for (int format : caps.colorFormats) {
                        if (format == MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar) {
                            return format;
                        }
                    }
                    for (int format : caps.colorFormats) {
                        if (format == MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Planar) {
                            return format;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar;
    }

    private static void drain(MediaCodec codec, MediaMuxer muxer, MediaCodec.BufferInfo info,
            MuxState state, long timeoutUs) {
        for (int attempt = 0; attempt < 64; attempt++) {
            int outIndex = codec.dequeueOutputBuffer(info, timeoutUs);
            if (outIndex == MediaCodec.INFO_TRY_AGAIN_LATER) {
                break;
            }
            if (outIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                if (!state.started) {
                    state.track = muxer.addTrack(codec.getOutputFormat());
                    muxer.start();
                    state.started = true;
                }
                continue;
            }
            if (outIndex < 0) {
                continue;
            }
            ByteBuffer output = codec.getOutputBuffer(outIndex);
            if (output != null && info.size > 0 && state.started && state.track >= 0) {
                output.position(info.offset);
                output.limit(info.offset + info.size);
                muxer.writeSampleData(state.track, output, info);
            }
            codec.releaseOutputBuffer(outIndex, false);
            if ((info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                state.eos = true;
                break;
            }
        }
    }

    private static void deleteQuietly(File file) {
        if (file != null && file.exists()) {
            file.delete();
        }
    }
}
