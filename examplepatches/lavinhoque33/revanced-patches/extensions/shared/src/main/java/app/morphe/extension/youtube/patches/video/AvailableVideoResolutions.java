/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.video;

import androidx.annotation.Nullable;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.morphe.extension.youtube.patches.videocodec.VideoCodec;
import app.morphe.extension.youtube.patches.videocodec.VideoCodecs;

/**
 * The video qualities a video offers, read from its video formats. The player lists the qualities only after
 * it chose the first formats, and the default quality is applied before that, so this is how the default quality
 * can be fitted to a video that does not have it (such as 1440p on a video that has 1080p at most).
 * Nothing here depends on Android, so it can be tested on the JVM.
 */
public final class AvailableVideoResolutions {

    /**
     * Qualities of the video formats, smallest first.
     */
    private static final int[] QUALITY_TIERS = {144, 240, 360, 480, 720, 1080, 1440, 2160, 4320};

    /**
     * Encoders pad the height up to a multiple of 8 or 16 (1088 for 1080p).
     */
    private static final int TIER_PADDING = 8;

    private static final Pattern QUALITY_LABEL_PATTERN = Pattern.compile("^(\\d+)[ps]");

    /**
     * Formats are requested for the videos that are queued as well as for the one that plays.
     */
    private static final int MAX_REMEMBERED_VIDEOS = 8;

    private static final Map<String, int[]> resolutionsByVideoId = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, int[]> eldest) {
            return size() > MAX_REMEMBERED_VIDEOS;
        }
    };

    private AvailableVideoResolutions() {
    }

    /**
     * @param qualityLabel Label of the format, such as "1080p60" or "2160p HDR". May be null or empty.
     * @return The quality of the video format as the quality list names it. Wide videos are named by their width
     *         (2160p for 3840 by 1608) and tall videos by their short side. Or -1 if it is not known.
     */
    public static int resolutionOf(@Nullable String qualityLabel, int width, int height) {
        if (qualityLabel != null) {
            Matcher matcher = QUALITY_LABEL_PATTERN.matcher(qualityLabel);
            if (matcher.find()) {
                return Integer.parseInt(matcher.group(1));
            }
        }

        final int shortSide = width > 0 && height > 0 ? Math.min(width, height) : height;
        if (shortSide <= 0) {
            return -1;
        }
        for (int tier : QUALITY_TIERS) {
            if (shortSide <= tier + TIER_PADDING) {
                return tier;
            }
        }
        return shortSide;
    }

    /**
     * @param selectable If the player plays a video codec, so the formats of other codecs are not offered.
     * @return The qualities of the video formats the player can use, largest first, without repeats.
     */
    public static <T> int[] collect(List<T> formats, Function<T, String> mimeType,
                                    Function<T, String> qualityLabel, ToIntFunction<T> width,
                                    ToIntFunction<T> height, Predicate<VideoCodec> selectable) {
        int[] found = new int[formats.size()];
        int count = 0;

        for (T format : formats) {
            String mime = mimeType.apply(format);
            if (mime == null || !mime.startsWith("video")) {
                continue;
            }

            VideoCodec codec = VideoCodecs.classify(mime, 0);
            if (codec != null && !selectable.test(codec)) {
                continue;
            }

            int resolution = resolutionOf(qualityLabel.apply(format), width.applyAsInt(format),
                    height.applyAsInt(format));
            if (resolution > 0) {
                found[count++] = resolution;
            }
        }

        int[] resolutions = Arrays.copyOf(found, count);
        Arrays.sort(resolutions);
        int unique = 0;
        for (int i = 0; i < count; i++) {
            if (i == 0 || resolutions[i] != resolutions[i - 1]) {
                resolutions[unique++] = resolutions[i];
            }
        }

        int[] descending = new int[unique];
        for (int i = 0; i < unique; i++) {
            descending[i] = resolutions[unique - 1 - i];
        }
        return descending;
    }

    /**
     * @param descending Qualities of a video, largest first.
     * @return The highest quality that is not above the preferred quality, or the preferred quality if there is
     *         none (the player then uses the lowest quality).
     */
    public static int fit(int[] descending, int preferredQuality) {
        for (int resolution : descending) {
            if (resolution <= preferredQuality) {
                return resolution;
            }
        }
        return preferredQuality;
    }

    /**
     * Keeps what a video offers. Nothing is kept if no format of the video can be played.
     */
    public static void remember(String videoId, int[] resolutions) {
        synchronized (resolutionsByVideoId) {
            if (resolutions.length == 0) {
                resolutionsByVideoId.remove(videoId);
            } else {
                resolutionsByVideoId.put(videoId, resolutions);
            }
        }
    }

    /**
     * @return The qualities the video offers, largest first, or null if its formats were not seen.
     */
    @Nullable
    public static int[] get(String videoId) {
        synchronized (resolutionsByVideoId) {
            return resolutionsByVideoId.get(videoId);
        }
    }
}
