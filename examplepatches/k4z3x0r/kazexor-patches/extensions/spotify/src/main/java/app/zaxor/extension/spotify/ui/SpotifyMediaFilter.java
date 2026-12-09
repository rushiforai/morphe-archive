// extensions/spotify/src/main/java/app/zaxor/extension/spotify/ui/SpotifyMediaFilter.java
// Java / Android API 26+ / Independent live-toggleable Audio-Only Mode (video codecs) & Minimal Data Saver (cover images)
// Derived from menipdf-svg/Spotify-patch (GPL-3.0), upgraded from always-on to independent live switches (default OFF).

package app.zaxor.extension.spotify.ui;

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

import app.zaxor.extension.spotify.SpotifySettings;

@SuppressWarnings("unused")
public final class SpotifyMediaFilter {

    private static final String VIDEO_PREFIX = "video/";
    private static volatile Set<String> videoDecoderNames;

    private SpotifyMediaFilter() {
    }

    private static boolean blockImages() {
        return SpotifySettings.isActive("block_cover_images");
    }

    private static boolean audioOnly() {
        return SpotifySettings.isActive("audio_only_mode")
                || SpotifyWaveVHelpers.shouldBlockMeteredCanvas(SpotifySettings.getAppContext());
    }

    // ---- BitmapFactory ----

    public static Bitmap decodeStream(InputStream is) {
        if (blockImages()) return null;
        BitmapFactory.Options metered = SpotifyWaveVHelpers.buildMeteredOptionsIfNeeded(SpotifySettings.getAppContext());
        return metered != null ? BitmapFactory.decodeStream(is, null, metered) : BitmapFactory.decodeStream(is);
    }

    public static Bitmap decodeStream(InputStream is, Rect outPadding, BitmapFactory.Options opts) {
        if (blockImages() && (opts == null || !opts.inJustDecodeBounds)) {
            return null;
        }
        SpotifyWaveVHelpers.applyMeteredDecodeOptions(opts, SpotifySettings.getAppContext());
        return BitmapFactory.decodeStream(is, outPadding, opts);
    }

    public static Bitmap decodeByteArray(byte[] data, int offset, int length) {
        if (blockImages()) return null;
        BitmapFactory.Options metered = SpotifyWaveVHelpers.buildMeteredOptionsIfNeeded(SpotifySettings.getAppContext());
        return metered != null
                ? BitmapFactory.decodeByteArray(data, offset, length, metered)
                : BitmapFactory.decodeByteArray(data, offset, length);
    }

    public static Bitmap decodeByteArray(byte[] data, int offset, int length, BitmapFactory.Options opts) {
        if (blockImages() && (opts == null || !opts.inJustDecodeBounds)) {
            return null;
        }
        SpotifyWaveVHelpers.applyMeteredDecodeOptions(opts, SpotifySettings.getAppContext());
        return BitmapFactory.decodeByteArray(data, offset, length, opts);
    }

    public static Bitmap decodeFile(String pathName) {
        if (blockImages()) return null;
        BitmapFactory.Options metered = SpotifyWaveVHelpers.buildMeteredOptionsIfNeeded(SpotifySettings.getAppContext());
        return metered != null ? BitmapFactory.decodeFile(pathName, metered) : BitmapFactory.decodeFile(pathName);
    }

    public static Bitmap decodeFile(String pathName, BitmapFactory.Options opts) {
        if (blockImages() && (opts == null || !opts.inJustDecodeBounds)) {
            return null;
        }
        SpotifyWaveVHelpers.applyMeteredDecodeOptions(opts, SpotifySettings.getAppContext());
        return BitmapFactory.decodeFile(pathName, opts);
    }

    public static Bitmap decodeFileDescriptor(FileDescriptor fd) {
        if (blockImages()) return null;
        BitmapFactory.Options metered = SpotifyWaveVHelpers.buildMeteredOptionsIfNeeded(SpotifySettings.getAppContext());
        return metered != null ? BitmapFactory.decodeFileDescriptor(fd, null, metered) : BitmapFactory.decodeFileDescriptor(fd);
    }

    public static Bitmap decodeFileDescriptor(FileDescriptor fd, Rect outPadding, BitmapFactory.Options opts) {
        if (blockImages() && (opts == null || !opts.inJustDecodeBounds)) {
            return null;
        }
        SpotifyWaveVHelpers.applyMeteredDecodeOptions(opts, SpotifySettings.getAppContext());
        return BitmapFactory.decodeFileDescriptor(fd, outPadding, opts);
    }

    // ---- ImageDecoder (API 28+) ----

    @TargetApi(28)
    public static Bitmap decodeBitmap(ImageDecoder.Source source) throws IOException {
        if (blockImages()) throw new IOException("Cover images blocked by Spotify X0R");
        return ImageDecoder.decodeBitmap(source);
    }

    @TargetApi(28)
    public static Bitmap decodeBitmap(ImageDecoder.Source source, ImageDecoder.OnHeaderDecodedListener listener) throws IOException {
        if (blockImages()) throw new IOException("Cover images blocked by Spotify X0R");
        return ImageDecoder.decodeBitmap(source, listener);
    }

    @TargetApi(28)
    public static Drawable decodeDrawable(ImageDecoder.Source source) throws IOException {
        if (blockImages()) throw new IOException("Cover images blocked by Spotify X0R");
        return ImageDecoder.decodeDrawable(source);
    }

    @TargetApi(28)
    public static Drawable decodeDrawable(ImageDecoder.Source source, ImageDecoder.OnHeaderDecodedListener listener) throws IOException {
        if (blockImages()) throw new IOException("Cover images blocked by Spotify X0R");
        return ImageDecoder.decodeDrawable(source, listener);
    }

    // ---- Drawable ----

    public static Drawable createFromStream(InputStream is, String srcName) {
        return blockImages() ? null : Drawable.createFromStream(is, srcName);
    }

    public static Drawable createFromPath(String pathName) {
        return blockImages() ? null : Drawable.createFromPath(pathName);
    }

    // ---- MediaCodec (Audio-Only Mode: Canvas, music videos & video podcasts) ----

    public static boolean isVideoMime(String mime) {
        return mime != null && mime.regionMatches(true, 0, VIDEO_PREFIX, 0, VIDEO_PREFIX.length());
    }

    private static boolean isVideoDecoder(MediaCodecInfo info) {
        if (info == null || info.isEncoder()) return false;
        for (String type : info.getSupportedTypes()) {
            if (isVideoMime(type)) return true;
        }
        return false;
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
        if (!audioOnly()) return all;
        try {
            List<MediaCodecInfo> filtered = new ArrayList<>(all.length);
            for (MediaCodecInfo info : all) {
                if (!isVideoDecoder(info)) filtered.add(info);
            }
            return filtered.toArray(new MediaCodecInfo[0]);
        } catch (Throwable ignored) {
            return all;
        }
    }

    public static String findDecoderForFormat(MediaCodecList list, MediaFormat format) {
        if (audioOnly() && format != null && isVideoMime(format.getString(MediaFormat.KEY_MIME))) {
            return null;
        }
        return list.findDecoderForFormat(format);
    }

    public static MediaCodec createDecoderByType(String type) throws IOException {
        if (audioOnly() && isVideoMime(type)) {
            throw new IOException("Video decoder disabled by Spotify X0R Audio-Only Mode");
        }
        return MediaCodec.createDecoderByType(type);
    }

    public static MediaCodec createByCodecName(String name) throws IOException {
        if (audioOnly() && name != null && getVideoDecoderNames().contains(name)) {
            throw new IOException("Video decoder disabled by Spotify X0R Audio-Only Mode");
        }
        return MediaCodec.createByCodecName(name);
    }
}
