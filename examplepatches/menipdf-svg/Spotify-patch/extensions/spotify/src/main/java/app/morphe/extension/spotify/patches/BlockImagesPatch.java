package app.morphe.extension.spotify.patches;

import android.annotation.TargetApi;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.ImageDecoder;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaCodecList;
import android.media.MediaFormat;

import java.io.FileDescriptor;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Makes every image and video fail to load, as if the app had no access to them.
 * <p>
 * The patch redirects the app's calls to {@link BitmapFactory}, {@link ImageDecoder}
 * and {@link Drawable} here. Reading only the image size is still allowed, but the pixels are never
 * decoded, so the app shows its own fallback instead of the image.
 * <p>
 * Video decoders are hidden from the app and can't be created. A player that finds no video decoder
 * plays only the audio track, which is what happens on a device without a video codec.
 */
@SuppressWarnings("unused")
public final class BlockImagesPatch {

    private BlockImagesPatch() {
    }

    // region BitmapFactory

    public static Bitmap decodeStream(InputStream is) {
        return null;
    }

    public static Bitmap decodeStream(InputStream is, Rect outPadding, BitmapFactory.Options opts) {
        if (opts != null && opts.inJustDecodeBounds) {
            return BitmapFactory.decodeStream(is, outPadding, opts);
        }
        return null;
    }

    public static Bitmap decodeByteArray(byte[] data, int offset, int length) {
        return null;
    }

    public static Bitmap decodeByteArray(byte[] data, int offset, int length, BitmapFactory.Options opts) {
        if (opts != null && opts.inJustDecodeBounds) {
            return BitmapFactory.decodeByteArray(data, offset, length, opts);
        }
        return null;
    }

    public static Bitmap decodeFile(String pathName) {
        return null;
    }

    public static Bitmap decodeFile(String pathName, BitmapFactory.Options opts) {
        if (opts != null && opts.inJustDecodeBounds) {
            return BitmapFactory.decodeFile(pathName, opts);
        }
        return null;
    }

    public static Bitmap decodeFileDescriptor(FileDescriptor fd) {
        return null;
    }

    public static Bitmap decodeFileDescriptor(FileDescriptor fd, Rect outPadding, BitmapFactory.Options opts) {
        if (opts != null && opts.inJustDecodeBounds) {
            return BitmapFactory.decodeFileDescriptor(fd, outPadding, opts);
        }
        return null;
    }

    // endregion

    // region ImageDecoder

    @TargetApi(28)
    public static Bitmap decodeBitmap(ImageDecoder.Source source) throws IOException {
        throw new IOException("Images are blocked");
    }

    @TargetApi(28)
    public static Bitmap decodeBitmap(ImageDecoder.Source source,
                                      ImageDecoder.OnHeaderDecodedListener listener) throws IOException {
        throw new IOException("Images are blocked");
    }

    @TargetApi(28)
    public static Drawable decodeDrawable(ImageDecoder.Source source) throws IOException {
        throw new IOException("Images are blocked");
    }

    @TargetApi(28)
    public static Drawable decodeDrawable(ImageDecoder.Source source,
                                          ImageDecoder.OnHeaderDecodedListener listener) throws IOException {
        throw new IOException("Images are blocked");
    }

    // endregion

    // region Drawable

    public static Drawable createFromStream(InputStream is, String srcName) {
        return null;
    }

    public static Drawable createFromPath(String pathName) {
        return null;
    }

    // endregion

    // region Video

    private static final String VIDEO_PREFIX = "video/";

    private static volatile Set<String> videoDecoderNames;

    private static boolean isVideoDecoder(MediaCodecInfo info) {
        if (info.isEncoder()) return false;

        for (String type : info.getSupportedTypes()) {
            if (isVideoType(type)) return true;
        }
        return false;
    }

    private static boolean isVideoType(String type) {
        return type != null && type.regionMatches(true, 0, VIDEO_PREFIX, 0, VIDEO_PREFIX.length());
    }

    private static Set<String> getVideoDecoderNames() {
        Set<String> names = videoDecoderNames;
        if (names == null) {
            names = new HashSet<>();
            try {
                for (MediaCodecInfo info : new MediaCodecList(MediaCodecList.ALL_CODECS).getCodecInfos()) {
                    if (isVideoDecoder(info)) names.add(info.getName());
                }
            } catch (Throwable ignored) {
            }
            videoDecoderNames = names;
        }
        return names;
    }

    public static MediaCodecInfo[] getCodecInfos(MediaCodecList list) {
        MediaCodecInfo[] all = list.getCodecInfos();
        try {
            List<MediaCodecInfo> filtered = new ArrayList<>(all.length);
            for (MediaCodecInfo info : all) {
                if (!isVideoDecoder(info)) filtered.add(info);
            }
            return filtered.toArray(new MediaCodecInfo[0]);
        } catch (Throwable ex) {
            return all;
        }
    }

    public static String findDecoderForFormat(MediaCodecList list, MediaFormat format) {
        if (format != null && isVideoType(format.getString(MediaFormat.KEY_MIME))) return null;
        return list.findDecoderForFormat(format);
    }

    public static MediaCodec createDecoderByType(String type) throws IOException {
        if (isVideoType(type)) throw new IOException("Video is blocked");
        return MediaCodec.createDecoderByType(type);
    }

    public static MediaCodec createByCodecName(String name) throws IOException {
        if (name != null && getVideoDecoderNames().contains(name)) throw new IOException("Video is blocked");
        return MediaCodec.createByCodecName(name);
    }

    // endregion
}
