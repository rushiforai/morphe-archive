/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.os.Build;
import android.view.Surface;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;

/**
 * The phone's H.264 encoder writing a call's pictures to an .mp4 with no sound in it, for
 * {@link CallFilm}. The pictures are drawn on the encoder's own input surface by {@link CallVideoGl},
 * so they never leave the graphics memory. Every wait is bounded, as in {@link CallAac}.
 */
final class CallVideoEncoder implements CallFilm.Encoder {
    private static final String CODEC = MediaFormat.MIMETYPE_VIDEO_AVC;
    private static final int RATE = 30;
    /** Bits for each pixel of each picture: enough for faces and slides, which hardly move. */
    private static final float BITS = 0.07f;
    private static final int LEAST_BITS = 400_000;
    private static final int MOST_BITS = 4_000_000;
    private static final long WAIT_US = 10_000;
    /** About five seconds of waits before the encoder counts as stuck. */
    private static final int PATIENCE = 500;

    /** Whether the phone can encode a picture of this size. */
    interface Sizes {
        boolean can(int width, int height);
    }

    private final int width;
    private final int height;
    private final File file;
    private final MediaCodec codec;
    private final Surface surface;
    private final CallVideoGl gl;
    private final MediaMuxer muxer;
    private final MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
    private int track = -1;
    private boolean muxing;
    private boolean wrote;

    /** [shared] is the graphics context the call's frames are drawn in, which this one's has to share. */
    CallVideoEncoder(File file, int width, int height, Object shared) throws IOException, ReflectiveOperationException {
        this.file = file;
        codec = MediaCodec.createEncoderByType(CODEC);
        Surface input = null;
        CallVideoGl drawing = null;
        MediaMuxer into;
        int[] size;
        try {
            MediaCodecInfo.VideoCapabilities able = codec.getCodecInfo().getCapabilitiesForType(CODEC).getVideoCapabilities();
            size = fit(width, height, able.getWidthAlignment(), able.getHeightAlignment(), able::isSizeSupported);
            codec.configure(format(size[0], size[1], able.getBitrateRange().clamp(bits(size[0], size[1]))),
                    null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
            input = codec.createInputSurface();
            drawing = new CallVideoGl(input, shared);
            codec.start();
            into = new MediaMuxer(file.getPath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
        } catch (IOException | ReflectiveOperationException | RuntimeException failure) {
            if (drawing != null) drawing.release();
            codec.release();
            if (input != null) input.release();
            throw failure;
        }
        this.width = size[0];
        this.height = size[1];
        surface = input;
        gl = drawing;
        muxer = into;
    }

    static MediaFormat format(int width, int height, int bits) {
        MediaFormat format = MediaFormat.createVideoFormat(CODEC, width, height);
        format.setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface);
        format.setInteger(MediaFormat.KEY_BIT_RATE, bits);
        format.setInteger(MediaFormat.KEY_FRAME_RATE, RATE);
        format.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 2);
        // Pictures are written in the order they're shown, which keeps joining them with the sound simple.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) format.setInteger(MediaFormat.KEY_MAX_B_FRAMES, 0);
        return format;
    }

    static int bits(int width, int height) {
        return Math.max(LEAST_BITS, Math.min(MOST_BITS, Math.round(width * height * RATE * BITS)));
    }

    /**
     * The size to encode at: the video's own, on the pixels the encoder can start at, or the biggest
     * one of the same shape it takes. It's never bigger than the video.
     */
    static int[] fit(int width, int height, int across, int down, Sizes sizes) throws IOException {
        for (int percent = 100; percent >= 10; percent -= 5) {
            int wide = aligned(width * percent / 100, across);
            int high = aligned(height * percent / 100, down);
            if (wide > 0 && high > 0 && sizes.can(wide, high)) return new int[]{wide, high};
        }
        throw new IOException("The phone can't encode video of " + width + " by " + height);
    }

    private static int aligned(int side, int step) {
        int even = Math.max(2, step);
        return side / even * even;
    }

    @Override public int width() {
        return width;
    }

    @Override public int height() {
        return height;
    }

    @Override public void frame(Object frame, int[] box, long us, Runnable drawn) throws Exception {
        gl.black();
        gl.draw(frame, box);
        // The frame goes back to the call before the encoder is asked for anything, which can take a while.
        drawn.run();
        gl.show(us * 1000);
        drain(false);
    }

    @Override public void black(long us) throws Exception {
        gl.black();
        gl.show(us * 1000);
        drain(false);
    }

    @Override public boolean finish() throws IOException {
        try {
            codec.signalEndOfInputStream();
            drain(true);
            if (!wrote) return false;
            muxer.stop();
            muxing = false;
            return true;
        } finally {
            release();
        }
    }

    @Override public void abandon() {
        release();
    }

    private void release() {
        gl.release();
        try {
            codec.release();
        } catch (RuntimeException ignored) {
            // It died earlier, and there's nothing left to free.
        }
        surface.release();
        try {
            // A muxer that never got a picture can't be stopped, only released.
            if (muxing && wrote) muxer.stop();
        } catch (RuntimeException ignored) {
            // The file is going anyway.
        }
        muxing = false;
        try {
            muxer.release();
        } catch (RuntimeException ignored) {
            // Released twice.
        }
    }

    /** Moves encoded pictures into the file: whatever is ready, or with [end] everything up to the end flag. */
    private void drain(boolean end) throws IOException {
        for (int waits = 0; waits <= PATIENCE; ) {
            int index = codec.dequeueOutputBuffer(info, end ? WAIT_US : 0);
            if (index == MediaCodec.INFO_TRY_AGAIN_LATER) {
                if (!end) return;
                waits++;
                continue;
            }
            if (index == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                if (muxing) throw new IOException("The video encoder changed format mid-call");
                track = muxer.addTrack(codec.getOutputFormat());
                muxer.start();
                muxing = true;
                continue;
            }
            if (index < 0) {
                waits++;
                continue;
            }
            ByteBuffer output = codec.getOutputBuffer(index);
            boolean last = (info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0;
            if ((info.flags & MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0 && info.size > 0 && output != null) {
                if (!muxing) throw new IOException("The video encoder sent a picture before its format");
                output.position(info.offset);
                output.limit(info.offset + info.size);
                muxer.writeSampleData(track, output, info);
                wrote = true;
            }
            codec.releaseOutputBuffer(index, false);
            if (last) return;
        }
        if (end) throw new IOException("The video encoder never finished");
    }
}
