package app.agcclean.extension.photos;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.Image;
import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaCodecList;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.os.Build;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.concurrent.Semaphore;
import java.util.zip.CRC32;

/** Decodes a HEIC photo that is stored as one HEVC picture. Throws when the photo needs Android's own decoder. */
final class HeicPhoto {

    private static final String HEIC_TRACK = "image/vnd.android.heic";
    private static final long TIMEOUT_US = 1_000_000;

    /** The video decoder is shared with the rest of the phone, so only a few photos use it at a time. */
    private static final Semaphore DECODERS = new Semaphore(2);

    static boolean isWanted(BitmapFactory.Options options) {
        return Build.VERSION.SDK_INT >= 29
                && options != null
                && !options.inJustDecodeBounds
                && ("image/heic".equals(options.outMimeType) || "image/heif".equals(options.outMimeType))
                && (options.inPreferredConfig == Bitmap.Config.ARGB_8888 || options.inPreferredConfig == Bitmap.Config.HARDWARE)
                && options.outColorSpace != null
                && (options.inPreferredColorSpace == null || options.inPreferredColorSpace.equals(options.outColorSpace));
    }

    /** Returns the photo as BitmapFactory would, so not turned upright, and fills in its size in the options. */
    static Bitmap decode(MediaExtractor extractor, BitmapFactory.Options options) throws IOException {
        MediaFormat format = selectPhoto(extractor);
        ByteBuffer compressed = ByteBuffer.allocateDirect((int) extractor.getSampleSize());
        compressed.limit(extractor.readSampleData(compressed, 0));
        CRC32 checksum = new CRC32();
        checksum.update(compressed.duplicate());

        String key = checksum.getValue() + "/" + compressed.limit();
        Bitmap photo = finish(toBitmap(RecentPictures.get(key, () -> decodePicture(compressed, format)), options), options);
        options.outWidth = photo.getWidth();
        options.outHeight = photo.getHeight();
        return photo;
    }

    private static MediaFormat selectPhoto(MediaExtractor extractor) throws IOException {
        for (int track = 0; track < extractor.getTrackCount(); track++) {
            MediaFormat format = extractor.getTrackFormat(track);
            if (!HEIC_TRACK.equals(format.getString(MediaFormat.KEY_MIME))) continue;
            if (format.containsKey(MediaFormat.KEY_GRID_COLUMNS)) throw new IOException("Photo is stored in tiles");
            extractor.selectTrack(track);
            // A HEIC track has no data until it is told which picture to read, time 0 is the full-size one.
            extractor.seekTo(0, MediaExtractor.SEEK_TO_PREVIOUS_SYNC);
            return format;
        }
        throw new IOException("No photo found");
    }

    private static Picture decodePicture(ByteBuffer compressed, MediaFormat format) throws IOException {
        MediaFormat video = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_HEVC,
                format.getInteger(MediaFormat.KEY_WIDTH), format.getInteger(MediaFormat.KEY_HEIGHT));
        video.setByteBuffer("csd-0", format.getByteBuffer("csd-0"));
        video.setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, compressed.limit());
        video.setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible);

        DECODERS.acquireUninterruptibly();
        MediaCodec codec = null;
        try {
            codec = MediaCodec.createByCodecName(hardwareDecoderFor(video));
            codec.configure(video, null, null, 0);
            codec.start();
            int input = codec.dequeueInputBuffer(TIMEOUT_US);
            if (input < 0) throw new IOException("Decoder is busy");
            codec.getInputBuffer(input).put(compressed.duplicate());
            codec.queueInputBuffer(input, 0, compressed.limit(), 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM);
            try (Image image = codec.getOutputImage(awaitOutput(codec))) {
                return new Picture(image, YuvToRgb.of(codec.getOutputFormat()));
            }
        } finally {
            if (codec != null) codec.release();
            DECODERS.release();
        }
    }

    private static String hardwareDecoderFor(MediaFormat video) throws IOException {
        for (MediaCodecInfo codec : new MediaCodecList(MediaCodecList.REGULAR_CODECS).getCodecInfos()) {
            if (codec.isEncoder() || !codec.isHardwareAccelerated()) continue;
            for (String type : codec.getSupportedTypes()) {
                if (type.equalsIgnoreCase(MediaFormat.MIMETYPE_VIDEO_HEVC) && codec.getCapabilitiesForType(type).getVideoCapabilities()
                        .isSizeSupported(video.getInteger(MediaFormat.KEY_WIDTH), video.getInteger(MediaFormat.KEY_HEIGHT))) {
                    return codec.getName();
                }
            }
        }
        throw new IOException("No video decoder for this size");
    }

    private static int awaitOutput(MediaCodec codec) throws IOException {
        MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
        while (true) {
            int output = codec.dequeueOutputBuffer(info, TIMEOUT_US);
            if (output >= 0) return output;
            if (output == MediaCodec.INFO_TRY_AGAIN_LATER) throw new IOException("Decoder returned no picture");
        }
    }

    /** Keeps every n-th pixel for a sample size of n, as BitmapFactory does for HEIC. */
    private static Bitmap toBitmap(Picture picture, BitmapFactory.Options options) {
        int sample = Math.max(1, Integer.highestOneBit(options.inSampleSize));
        int width = picture.visible.width() / sample;
        int height = picture.visible.height() / sample;

        int[] pixels = new int[width * height];
        picture.colors.convert(picture, sample, width, height, pixels);
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888, false, options.outColorSpace);
        bitmap.copyPixelsFromBuffer(IntBuffer.wrap(pixels));
        return bitmap;
    }

    private static Bitmap finish(Bitmap photo, BitmapFactory.Options options) {
        Bitmap finished = photo;
        if (options.inScaled && options.inDensity != 0 && options.inTargetDensity != 0 && options.inDensity != options.inTargetDensity) {
            float scale = (float) options.inTargetDensity / options.inDensity;
            finished = Bitmap.createScaledBitmap(photo, (int) (photo.getWidth() * scale + 0.5f), (int) (photo.getHeight() * scale + 0.5f), true);
            finished.setDensity(options.inTargetDensity);
        }
        return options.inPreferredConfig == Bitmap.Config.HARDWARE ? finished.copy(Bitmap.Config.HARDWARE, false) : finished;
    }
}
