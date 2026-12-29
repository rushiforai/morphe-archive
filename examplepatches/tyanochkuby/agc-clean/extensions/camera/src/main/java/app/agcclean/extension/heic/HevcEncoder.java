package app.agcclean.extension.heic;

import android.media.Image;
import android.media.MediaCodec;
import android.media.MediaCodecInfo.CodecCapabilities;
import android.media.MediaFormat;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;

/** The phone's video encoder, compressing every picture on its own. One size per encoder. */
final class HevcEncoder implements AutoCloseable {
    /** Lower is better and larger. At 10, a photo is closer to the original than in the camera's JPEG at quality 95. */
    private static final int COMPRESSION = 10;
    private static final long TIMEOUT_US = 3_000_000;

    final int width, height;
    private final MediaCodec codec;
    private byte[] parameters;
    private long pictures;

    HevcEncoder(int width, int height) throws IOException {
        this.width = width;
        this.height = height;
        MediaFormat format = MediaFormat.createVideoFormat("video/hevc", width, height);
        format.setInteger(MediaFormat.KEY_COLOR_FORMAT, CodecCapabilities.COLOR_FormatYUV420Flexible);
        format.setInteger(MediaFormat.KEY_BIT_RATE, 240_000_000);
        format.setInteger(MediaFormat.KEY_FRAME_RATE, 30);
        format.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 0);
        format.setInteger(MediaFormat.KEY_COLOR_RANGE, MediaFormat.COLOR_RANGE_FULL);
        format.setInteger(MediaFormat.KEY_COLOR_STANDARD, MediaFormat.COLOR_STANDARD_BT601_PAL);
        format.setInteger(MediaFormat.KEY_COLOR_TRANSFER, MediaFormat.COLOR_TRANSFER_SDR_VIDEO);
        for (String limit : new String[] {"video-qp-min", "video-qp-max", "video-qp-i-min", "video-qp-i-max"}) format.setInteger(limit, COMPRESSION);
        codec = MediaCodec.createEncoderByType("video/hevc");
        try {
            codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
            codec.start();
        } catch (RuntimeException e) {
            codec.release();
            throw e;
        }
    }

    HevcPicture encode(YuvPhoto photo) {
        int slot = codec.dequeueInputBuffer(TIMEOUT_US);
        Image input = codec.getInputImage(slot);
        Image.Plane luma = input.getPlanes()[0], chroma = input.getPlanes()[1];
        if (luma.getPixelStride() != 1 || chroma.getPixelStride() != 2) throw new IllegalStateException("unfamiliar picture layout");
        copyRows(photo.luma(), luma);
        copyRows(photo.chroma(), chroma);
        // The buffer of the blue plane ends before the very last red difference, which only the red plane reaches.
        ByteBuffer red = input.getPlanes()[2].getBuffer(), last = photo.chroma();
        red.put(red.capacity() - 1, last.get(last.capacity() - 1));
        codec.queueInputBuffer(slot, 0, width * height * 3 / 2, pictures++ * 33_333, 0);
        byte[] picture = read();
        return new HevcPicture(parameters, picture);
    }

    private void copyRows(ByteBuffer from, Image.Plane to) {
        ByteBuffer target = to.getBuffer();
        for (int row = 0; row < from.capacity() / width; row++) {
            target.position(row * to.getRowStride());
            from.limit(row * width + Math.min(width, target.remaining())).position(row * width);
            target.put(from);
        }
    }

    private byte[] read() {
        ByteArrayOutputStream picture = new ByteArrayOutputStream();
        MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
        while (true) {
            int slot = codec.dequeueOutputBuffer(info, TIMEOUT_US);
            if (slot == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) continue;
            byte[] part = new byte[info.size];
            codec.getOutputBuffer(slot).get(part);
            codec.releaseOutputBuffer(slot, false);
            if ((info.flags & MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0) { parameters = part; continue; }
            picture.write(part, 0, part.length);
            if ((info.flags & MediaCodec.BUFFER_FLAG_PARTIAL_FRAME) != 0) continue;
            if ((info.flags & MediaCodec.BUFFER_FLAG_KEY_FRAME) == 0) throw new IllegalStateException("picture depends on another one");
            return picture.toByteArray();
        }
    }

    @Override public void close() { codec.release(); }
}
