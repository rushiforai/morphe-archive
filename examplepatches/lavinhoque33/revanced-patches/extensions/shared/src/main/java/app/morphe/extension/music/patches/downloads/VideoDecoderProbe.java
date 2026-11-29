/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-28.
 */
package app.morphe.extension.music.patches.downloads;

import android.media.MediaCodecInfo;
import android.media.MediaCodecInfo.CodecCapabilities;
import android.media.MediaCodecInfo.CodecProfileLevel;
import android.media.MediaCodecList;
import android.os.Build;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

/**
 * What this device decodes, read from the platform's codec list: the regular (non-secure) decoders of each codec the
 * copies may hold, with whether each has its own hardware and the sizes and frame rates it takes. Hardware is
 * only known from Android 10 ({@link MediaCodecInfo#isHardwareAccelerated}); before that, and when the list cannot be
 * read, the answer is {@link Support#UNKNOWN}, which keeps AVC and nothing else. The list is read once and every
 * answer is kept, so repeated questions cost nothing. Reading the list is slow: ask from a worker thread.
 */
final class VideoDecoderProbe implements VideoDecoders {
    static final VideoDecoderProbe INSTANCE = new VideoDecoderProbe();

    /** One decoder: its platform name, whether it has hardware of its own, and what it takes. */
    private record Decoder(String name, boolean hardware, MediaCodecInfo.VideoCapabilities capabilities) {}

    private final Map<String, Support> answers = new ConcurrentHashMap<>();
    private Map<VideoFormats.Codec, List<Decoder>> decoders;

    private VideoDecoderProbe() {}

    @Override
    public Support support(VideoFormats.Codec codec, int width, int height, int fps) {
        Utils.verifyOffMainThread();
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return Support.UNKNOWN;

        String key = codec + ":" + width + "x" + height + "@" + fps;
        Support known = answers.get(key);
        if (known != null) return known;

        Support support = probe(codec, width, height, fps);
        answers.put(key, support);
        return support;
    }

    private Support probe(VideoFormats.Codec codec, int width, int height, int fps) {
        try {
            List<Decoder> candidates = decodersOf(codec);
            // A list without a single AVC decoder is a list that failed, not a device that cannot play video.
            if (candidates.isEmpty()) return codec == VideoFormats.Codec.AVC ? Support.UNKNOWN : Support.NONE;

            boolean software = false;
            for (Decoder decoder : candidates) {
                if (!takes(decoder, width, height, fps)) continue;
                if (decoder.hardware()) return Support.HARDWARE;

                software = true;
            }
            return software ? Support.SOFTWARE : Support.NONE;
        } catch (Exception ex) {
            Logger.printInfo(() -> "VideoCopy: could not read the " + codec + " decoders", ex);
            return Support.UNKNOWN;
        }
    }

    private static boolean takes(Decoder decoder, int width, int height, int fps) {
        try {
            return decoder.capabilities().areSizeAndRateSupported(width, height, Math.max(fps, 1));
        } catch (Exception ex) {
            Logger.printDebug(() -> "VideoCopy: " + decoder.name() + " capability query failed", ex);
            return false;
        }
    }

    private synchronized List<Decoder> decodersOf(VideoFormats.Codec codec) {
        if (decoders == null) decoders = load();
        return decoders.get(codec);
    }

    private static Map<VideoFormats.Codec, List<Decoder>> load() {
        Map<VideoFormats.Codec, List<Decoder>> loaded = new EnumMap<>(VideoFormats.Codec.class);
        for (VideoFormats.Codec codec : VideoFormats.Codec.values()) loaded.put(codec, new ArrayList<>());

        for (MediaCodecInfo info : new MediaCodecList(MediaCodecList.REGULAR_CODECS).getCodecInfos()) {
            if (info.isEncoder()) continue;

            for (String type : info.getSupportedTypes()) {
                for (VideoFormats.Codec codec : VideoFormats.Codec.values()) {
                    if (codec.decoderMime.equalsIgnoreCase(type)) add(loaded.get(codec), codec, info, type);
                }
            }
        }
        for (Map.Entry<VideoFormats.Codec, List<Decoder>> entry : loaded.entrySet()) {
            Logger.printInfo(() -> "VideoCopy: " + entry.getKey() + " decoders " + names(entry.getValue()));
        }
        return loaded;
    }

    private static void add(List<Decoder> decoders, VideoFormats.Codec codec, MediaCodecInfo info, String type) {
        CodecCapabilities capabilities = info.getCapabilitiesForType(type);
        MediaCodecInfo.VideoCapabilities video = capabilities.getVideoCapabilities();
        if (video == null || capabilities.isFeatureRequired(CodecCapabilities.FEATURE_SecurePlayback)
                || !takesStandardRange(capabilities, codec)) return;

        boolean hardware = info.isHardwareAccelerated() && !info.isSoftwareOnly();
        decoders.add(new Decoder(info.getName(), hardware, video));
    }

    /** VP9 profile 0 and AV1 main at 8 bit are the streams a copy holds; AVC needs no check. */
    private static boolean takesStandardRange(CodecCapabilities capabilities, VideoFormats.Codec codec) {
        if (codec == VideoFormats.Codec.AVC) return true;

        int wanted = codec == VideoFormats.Codec.VP9
                ? CodecProfileLevel.VP9Profile0 : CodecProfileLevel.AV1ProfileMain8;
        for (CodecProfileLevel level : capabilities.profileLevels) {
            if (level.profile == wanted) return true;
        }
        return false;
    }

    private static String names(List<Decoder> decoders) {
        StringBuilder names = new StringBuilder("[");
        for (Decoder decoder : decoders) {
            if (names.length() > 1) names.append(", ");
            names.append(decoder.name()).append(decoder.hardware() ? " (hardware)" : " (software)");
        }
        return names.append("]").toString();
    }
}
