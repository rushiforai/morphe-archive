/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.videocodec;

import android.media.MediaCodecInfo;
import android.media.MediaCodecList;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.VideoFormat.FormatInterface;
import app.morphe.extension.youtube.patches.video.AvailableVideoResolutions;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.PlayerType;
import app.morphe.extension.youtube.shared.VideoInformation;
import app.morphe.extension.youtube.videoplayer.VideoCodecFlyoutButton;

/**
 * Lets the video codec of the video that plays be chosen. The choice is for that video only: the streams of
 * the other codecs are removed from the formats of the video, so the player can only play the wanted codec.
 */
@SuppressWarnings("unused")
public final class VideoCodecPatch {

    /**
     * Added during patching to the stream that plays, so its itag can be read.
     */
    public interface PlayingFormat {
        int patch_getPlayingItag();
    }

    /**
     * What a video offers.
     */
    public record OfferedCodecs(Map<VideoCodec, Integer> maxHeights, Map<Integer, VideoCodec> itagCodecs) {
    }

    private static final int MAX_REMEMBERED_VIDEOS = 8;

    /**
     * Time the chosen codec has to start playing, from when the formats of the video are filtered.
     */
    private static final long CODEC_START_TIMEOUT_MILLIS = 12_000;

    /**
     * Formats are requested for the videos that are queued as well as for the one that plays.
     */
    private static final Map<String, OfferedCodecs> offeredByVideoId = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, OfferedCodecs> eldest) {
            return size() > MAX_REMEMBERED_VIDEOS;
        }
    };

    private static final Map<VideoCodec, Boolean> decoderSupported = new EnumMap<>(VideoCodec.class);

    private static final VideoCodecWatchdog watchdog = new VideoCodecWatchdog();

    @Nullable
    private static volatile String overrideVideoId;
    @Nullable
    private static volatile VideoCodec overrideCodec;
    private static volatile long overridePositionSeconds;
    private static final PlayingItag playingItag = new PlayingItag();

    static {
        VideoInformation.addOnVideoChangeListener(VideoCodecPatch::onVideoChanged);
    }

    private VideoCodecPatch() {
    }

    public static boolean isPatchIncluded() {
        return false; // Modified during patching.
    }

    /**
     * Injection point. Called with the adaptive formats of a video before the player uses them.
     */
    public static List<FormatInterface> filterFormats(@NonNull String videoId,
                                                      @NonNull List<FormatInterface> formats) {
        try {
            rememberOffered(videoId, formats);

            VideoCodec wanted = getOverrideCodec(videoId);
            if (wanted == null) {
                return formats;
            }

            List<FormatInterface> kept = VideoCodecs.keepCodec(formats, wanted,
                    FormatInterface::patch_getMimeType, FormatInterface::patch_getItag);
            Logger.printDebug(() -> "Video " + videoId + " limited to " + wanted + ": " + kept.size()
                    + " of " + formats.size() + " formats kept");
            rememberAvailableResolutions(videoId, kept);
            startWatchdog(videoId);
            return kept;
        } catch (Exception ex) {
            Logger.printException(() -> "filterFormats failure", ex);
            return formats;
        }
    }

    /**
     * Injection point. Called with the video stream the player uses, which is null when there is only audio.
     */
    public static void onPlayingVideoFormat(@Nullable Object format) {
        int reported = format instanceof PlayingFormat playing ? playing.patch_getPlayingItag() : 0;
        Logger.printDebug(() -> "Playing video itag: " + reported);

        // A report without a video format is not a codec, it does not change what plays.
        if (playingItag.onReported(reported)) {
            watchdog.onPlayingCodec(getPlayingCodec(VideoInformation.getVideoId()));
        }
    }

    /**
     * The default quality is fitted to what the video offers, which is only the chosen codec now.
     */
    private static void rememberAvailableResolutions(String videoId, List<FormatInterface> kept) {
        AvailableVideoResolutions.remember(videoId, AvailableVideoResolutions.collect(kept,
                FormatInterface::patch_getMimeType, format -> null, FormatInterface::patch_getWidth,
                FormatInterface::patch_getHeight, VideoCodecPatch::isSelectable));
    }

    private static void startWatchdog(String videoId) {
        int generation = watchdog.start(videoId);
        if (generation != 0) {
            Utils.runOnMainThreadDelayed(() -> onWatchdogExpired(generation), CODEC_START_TIMEOUT_MILLIS);
        }
    }

    /**
     * The chosen codec did not start in time: the choice is given up and the video loads again without it.
     */
    private static void onWatchdogExpired(int generation) {
        try {
            boolean expired = watchdog.expire(generation, VideoInformation.getVideoId());
            if (!expired || PlayerType.getCurrent().isNoneOrHidden()) {
                return;
            }

            VideoCodec failedCodec = overrideCodec;
            long position = overridePositionSeconds;
            clearOverride();
            Logger.printDebug(() -> "Video codec " + failedCodec + " did not play, loading the video again without it");
            if (failedCodec != null) {
                VideoCodecFlyoutButton.onChoiceFailed(failedCodec, position);
            }
        } catch (Exception ex) {
            Logger.printException(() -> "onWatchdogExpired failure", ex);
        }
    }

    private static void rememberOffered(String videoId, List<FormatInterface> formats) {
        Map<VideoCodec, Integer> maxHeights = VideoCodecs.summarize(formats, FormatInterface::patch_getMimeType,
                FormatInterface::patch_getItag, FormatInterface::patch_getHeight);

        Map<Integer, VideoCodec> itagCodecs = new HashMap<>();
        for (FormatInterface format : formats) {
            int itag = format.patch_getItag();
            VideoCodec codec = VideoCodecs.classify(format.patch_getMimeType(), itag);
            if (codec != null) {
                itagCodecs.put(itag, codec);
            }
        }

        synchronized (offeredByVideoId) {
            offeredByVideoId.put(videoId, new OfferedCodecs(maxHeights, itagCodecs));
        }
    }

    private static void onVideoChanged() {
        playingItag.reset();

        String id = overrideVideoId;
        if (id != null && !id.equals(VideoInformation.getVideoId())) {
            clearOverride();
        }
    }

    @Nullable
    public static OfferedCodecs getOffered(String videoId) {
        synchronized (offeredByVideoId) {
            return offeredByVideoId.get(videoId);
        }
    }

    /**
     * @return The codec the video plays with, or null if it is not known.
     */
    @Nullable
    public static VideoCodec getPlayingCodec(String videoId) {
        OfferedCodecs offered = getOffered(videoId);
        return offered == null ? null : offered.itagCodecs().get(playingItag.get());
    }

    @Nullable
    public static VideoCodec getOverrideCodec(String videoId) {
        return videoId.equals(overrideVideoId) ? overrideCodec : null;
    }

    /**
     * @param positionSeconds Position the video is at, which it is loaded from again if the codec does not play.
     */
    public static void setOverride(String videoId, VideoCodec codec, long positionSeconds) {
        // The video loads again, so what plays now is not what will play.
        playingItag.reset();
        overridePositionSeconds = positionSeconds;
        overrideCodec = codec;
        overrideVideoId = videoId;
        watchdog.request(videoId, codec);
    }

    public static void clearOverride() {
        watchdog.cancel();
        playingItag.reset();
        overrideVideoId = null;
        overrideCodec = null;
    }

    /**
     * @return If a codec can be chosen: the device decodes it and the settings of the app do not block it.
     */
    public static boolean isSelectable(VideoCodec codec) {
        if (codec.hdr && Settings.DISABLE_HDR_VIDEO.get()) {
            return false;
        }
        if (codec == VideoCodec.VP9 || codec == VideoCodec.VP9_HDR) {
            if (Settings.DISABLE_VP9_CODEC.get()) {
                return false;
            }
        }
        return isDecoderAvailable(codec);
    }

    private static boolean isDecoderAvailable(VideoCodec codec) {
        synchronized (decoderSupported) {
            Boolean supported = decoderSupported.get(codec);
            if (supported == null) {
                String mimeType = getDecoderMimeType(codec);
                supported = VideoCodecs.isSupportedByApp(
                        codec, hasDecoder(mimeType, false), hasDecoder(mimeType, true));
                decoderSupported.put(codec, supported);
            }
            return supported;
        }
    }

    private static String getDecoderMimeType(VideoCodec codec) {
        return switch (codec) {
            case AVC -> "video/avc";
            case VP9, VP9_HDR -> "video/x-vnd.on2.vp9";
            case AV1, AV1_HDR -> "video/av01";
        };
    }

    /**
     * @param hardwareOnly If only decoders that are hardware accelerated count.
     */
    private static boolean hasDecoder(String mimeType, boolean hardwareOnly) {
        try {
            for (MediaCodecInfo info : new MediaCodecList(MediaCodecList.REGULAR_CODECS).getCodecInfos()) {
                if (info.isEncoder() || (hardwareOnly && !isHardwareAccelerated(info))) continue;
                for (String type : info.getSupportedTypes()) {
                    if (type.equalsIgnoreCase(mimeType)) {
                        return true;
                    }
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "Could not list the decoders", ex);
        }
        return false;
    }

    private static boolean isHardwareAccelerated(MediaCodecInfo info) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            return info.isHardwareAccelerated() && !info.isSoftwareOnly();
        }
        String name = info.getName();
        return !name.startsWith("OMX.google.") && !name.startsWith("c2.android.");
    }
}
